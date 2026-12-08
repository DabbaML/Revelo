package com.example.revelo.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.revelo.data.model.CommentDto
import com.example.revelo.data.model.PostDto
import com.example.revelo.data.model.UserDto
import com.example.revelo.data.repository.RedditRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

enum class FeedMode { POSTS, COMMENTS }

class SearchScreenViewModel(private val redditRepository: RedditRepository): ViewModel() {
    private val _user = MutableStateFlow<UserDto?>(null)
    val user: StateFlow<UserDto?> = _user

    private val _feedMode = MutableStateFlow(FeedMode.POSTS)
    val feedMode: StateFlow<FeedMode> = _feedMode

    private val _posts = MutableStateFlow<List<PostDto>>(emptyList())
    val posts: StateFlow<List<PostDto>> = _posts

    private val _comments = MutableStateFlow<List<CommentDto>>(emptyList())
    val comments: StateFlow<List<CommentDto>> = _comments

    private val _isLoadingFeed = MutableStateFlow(false)
    val isLoadingFeed: StateFlow<Boolean> = _isLoadingFeed

    private val _isSearchingUser = MutableStateFlow(false)
    val isSearchingUser: StateFlow<Boolean> = _isSearchingUser

    private val _searchError = MutableStateFlow<String?>(null)
    val searchError: StateFlow<String?> = _searchError

    private val _keywordFilter = MutableStateFlow("")
    val keywordFilter: StateFlow<String> = _keywordFilter

    private val _subredditFilter = MutableStateFlow("")
    val subredditFilter: StateFlow<String> = _subredditFilter

    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore: StateFlow<Boolean> = _isLoadingMore

    private val _canLoadMore = MutableStateFlow(true)
    val canLoadMore: StateFlow<Boolean> = _canLoadMore

    private val _feedError = MutableStateFlow<String?>(null)
    val feedError: StateFlow<String?> = _feedError

    private val _sortOrder = MutableStateFlow("desc")
    val sortOrder: StateFlow<String> = _sortOrder

    private val _includeNsfw = MutableStateFlow(true)
    val includeNsfw: StateFlow<Boolean> = _includeNsfw

    private val _removedFilter = MutableStateFlow("ALL")
    val removedFilter: StateFlow<String> = _removedFilter

    private var lastCursorTimestamp: Long? = null

    fun onNsfwToggle(enabled: Boolean) {
        _includeNsfw.value = enabled
    }
    fun onRemovedFilterChange(mode: String) {
        _removedFilter.value = mode
    }


    fun toggleSortOrder() {
        _sortOrder.value = if (_sortOrder.value == "desc") "asc" else "desc"
        val author = _user.value?.author
        if (author != null) {
            fetchFeed(author, _feedMode.value)
        }
    }

    fun fetchUser(author: String) {
        val cleanUser = author.trim().removePrefix("u/").removePrefix("U/")
        if (cleanUser.isEmpty()) return

        _searchError.value = null

        viewModelScope.launch {
            _isSearchingUser.value = true
            _isLoadingFeed.value = true
            redditRepository.searchUser(cleanUser).onSuccess { user ->

                if (user == null) {
                    _searchError.value = "User 'u/$cleanUser does not exist in this archive."
                    _isSearchingUser.value = false
                    _isLoadingFeed.value = false
                } else {
                    _user.value = user
                    _sortOrder.value = "desc"
                    _isSearchingUser.value = false
                    fetchFeed(cleanUser, _feedMode.value)
                    println("✓ User found: u/${user?.author}")
                    println("  - ID: ${user?.id}")
                    println("  - Total Karma: ${user?.meta?.totalKarma}")
                    println("  - Total Posts: ${user?.meta?.numPosts}")
                    println("  - Total Comments: ${user?.meta?.numComments}")
                }
            }.onFailure { exception ->
                _isSearchingUser.value = false
                _isLoadingFeed.value = false

                _searchError.value = when (exception) {
                    is HttpException -> when (exception.code()) {
                        422 -> "Unprocessable query (422). The username contains invalid characters."
                        404 -> "User 'u/$cleanUser' not found (404)."
                        429 -> "Rate limit reached. Please wait a moment and try again."
                        else -> "Server error (${exception.code()}). Please try again."
                    }
                    is NoSuchElementException -> "User 'u/$cleanUser' not found in Reddit archive."
                    is IOException -> "Network error. Please check your internet connection."
                    else -> exception.message ?: "An unexpected error occurred. Please try again."
                }

            }
        }
    }

    fun onKeywordChange(newKeyword: String) {
        _keywordFilter.value = newKeyword
    }
    fun onSubredditChange(newSubreddit: String) {
        _subredditFilter.value = newSubreddit
    }
    fun applyFilters() {
        _user.value?.author?.let { author ->
            fetchFeed(author, _feedMode.value)
        }
    }
    fun clearFilters() {
        _keywordFilter.value = ""
        _subredditFilter.value = ""
        _includeNsfw.value = true
        _removedFilter.value = "ALL"
        _user.value?.author?.let { author ->
            fetchFeed(author, _feedMode.value)
        }
    }

    fun clearError() {
        _searchError.value = null
    }

    fun setFeedMode(mode: FeedMode) {
        _feedMode.value = mode
        _user.value?.author?.let { author ->
            fetchFeed(author, mode)
        }
    }

    fun retryFeed() {
        _user.value?.author?.let { author ->
            fetchFeed(author, _feedMode.value)
        }
    }

    private fun filterPosts(list: List<PostDto>): List<PostDto> {
        return list.filter { post ->
            val isRemoved = post.selftext == "[deleted]" || post.selftext == "[removed]"
            val nsfwMatch = _includeNsfw.value || post.over18 != true
            val removedMatch = when (_removedFilter.value) {
                "ONLY_REMOVED" -> isRemoved
                "HIDE_REMOVED" -> !isRemoved
                else -> true
            }
            nsfwMatch && removedMatch
        }
    }

    private fun filterComments(list: List<CommentDto>): List<CommentDto> {
        return list.filter { comment ->
            val isRemoved = comment.body == "[deleted]" || comment.body == "[removed]"
            when (_removedFilter.value) {
                "ONLY_REMOVED" -> isRemoved
                "HIDE_REMOVED" -> !isRemoved
                else -> true
            }
        }
    }

    private fun fetchFeed(author: String, mode: FeedMode) {

        val cleanSubreddit = _subredditFilter.value.trim().removePrefix("r/").removePrefix("R/").ifBlank { null }
        val cleanKeyword = _keywordFilter.value.trim().ifBlank { null }

        viewModelScope.launch {
            _isLoadingFeed.value = true
            _canLoadMore.value = true
            _feedError.value = null
            lastCursorTimestamp = null

            when (mode) {
                FeedMode.POSTS -> {
                    redditRepository.searchPosts(
                        author = author,
                        subreddit = cleanSubreddit,
                        title = cleanKeyword,
                        sort = _sortOrder.value
                    ).onSuccess {
                        lastCursorTimestamp = it.lastOrNull()?.createdUtc
                        _posts.value = filterPosts(it)
                        if (it.size < 20) _canLoadMore.value = false
                    }.onFailure {
                        _feedError.value = "Failed to load posts. Tap retry to try again."
                    }
                }
                FeedMode.COMMENTS -> {
                    redditRepository.searchComments(
                        author = author,
                        subreddit = cleanSubreddit,
                        body = cleanKeyword,
                        sort = _sortOrder.value
                    ).onSuccess {
                        lastCursorTimestamp = it.lastOrNull()?.createdUtc
                        _comments.value = filterComments(it)
                        if (it.size < 20) _canLoadMore.value = false
                    }.onFailure {
                        _feedError.value = "Failed to load comments. Tap retry to try again."
                    }
                }
            }
            _isLoadingFeed.value = false
        }
    }

    fun clearUser() {
        _user.value = null
        _posts.value = emptyList()
        _comments.value = emptyList()
        _keywordFilter.value = ""
        _subredditFilter.value = ""
        _sortOrder.value = "desc"
        _feedError.value = null
        lastCursorTimestamp = null
    }

    fun loadMore() {
        val author = _user.value?.author ?: return

        // Guard: don't load if already loading or reached the end
        if (_isLoadingMore.value || _isLoadingFeed.value || !_canLoadMore.value) return
        val cleanSubreddit = _subredditFilter.value.trim().removePrefix("r/").removePrefix("R/").ifBlank { null }
        val cleanKeyword = _keywordFilter.value.trim().ifBlank { null }
        val sort = _sortOrder.value

        viewModelScope.launch {
            _isLoadingMore.value = true

            when (_feedMode.value) {
                FeedMode.POSTS -> {
                    val cursor = lastCursorTimestamp ?: _posts.value.lastOrNull()?.createdUtc
                    if (cursor != null) {
                        redditRepository.searchPosts(
                            author = author,
                            subreddit = cleanSubreddit,
                            title = cleanKeyword,
                            before = if (sort == "desc") cursor else null,
                            after = if (sort == "asc") cursor else null,
                            sort = sort
                        ).onSuccess { newPosts ->
                            if (newPosts.isEmpty() || newPosts.size < 20) {
                                _canLoadMore.value = false
                            }
                            newPosts.lastOrNull()?.createdUtc?.let { lastCursorTimestamp = it }
                            val filteredPosts = filterPosts(newPosts)
                            _posts.value = (_posts.value + filteredPosts).distinctBy { it.id }
                        }
                    }
                }

                FeedMode.COMMENTS -> {
                    val cursor = lastCursorTimestamp ?: _comments.value.lastOrNull()?.createdUtc

                    if (cursor != null) {
                        redditRepository.searchComments(
                            author = author,
                            subreddit = cleanSubreddit,
                            body = cleanKeyword,
                            before = if (sort == "desc") cursor else null,
                            after = if (sort == "asc") cursor else null,
                            sort = sort
                        ).onSuccess { newComments ->
                            if (newComments.isEmpty() || newComments.size < 20) {
                                _canLoadMore.value = false
                            }
                            newComments.lastOrNull()?.createdUtc?.let { lastCursorTimestamp = it }
                            val filteredComments = filterComments(newComments)
                            _comments.value = (_comments.value + filteredComments).distinctBy { it.id }
                        }
                    }
                }
            }
            _isLoadingMore.value = false
        }
    }
}

class SearchScreenViewModelFactory(
    private val repository: RedditRepository
): ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SearchScreenViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SearchScreenViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
