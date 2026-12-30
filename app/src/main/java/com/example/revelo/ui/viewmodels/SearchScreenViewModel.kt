package com.example.revelo.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.revelo.data.model.CommentDto
import com.example.revelo.data.model.PostDto
import com.example.revelo.data.model.UserDto
import com.example.revelo.data.model.UserMetaDto
import com.example.revelo.data.repository.RedditRepository
import com.example.revelo.util.DemoData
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

    private val _loadMoreError = MutableStateFlow<String?>(null)
    val loadMoreError: StateFlow<String?> = _loadMoreError

    private val _discoveredSubreddits = MutableStateFlow<List<Pair<String, Int>>>(emptyList())
    val discoveredSubreddits: StateFlow<List<Pair<String, Int>>> = _discoveredSubreddits

    private val seenSubredditItems = mutableMapOf<String, MutableSet<String>>()

    private var lastCursorTimestamp: Long? = null

    private var isDemoMode = false

    fun loadDemoUser() {
        isDemoMode = true
        _searchError.value = null
        _feedError.value = null
        _loadMoreError.value = null
        _sortOrder.value = "desc"
        seenSubredditItems.clear()
        _discoveredSubreddits.value = emptyList()

        _user.value = DemoData.createDemoUser()
        fetchFeed("RelicExplorer", _feedMode.value)
    }

    private fun recordSubreddits(items: List<Pair<String, String>>) {
        var changed = false
        for ((id, subreddit) in items) {
            if (subreddit.isBlank()) continue
            val ids = seenSubredditItems.getOrPut(subreddit) { mutableSetOf() }
            if (ids.add(id)) {
                changed = true
            }
        }
        if (changed) {
            _discoveredSubreddits.value = seenSubredditItems.entries
                .map { (sub, ids) -> sub to ids.size }
                .sortedByDescending { it.second }
        }
    }

    private fun formatErrorMessage(exception: Throwable, fallback: String): String {
        return when (exception) {
            is HttpException -> when (exception.code()) {
                422 -> "Too many user requests."
                404 -> "Not found in the Reddit archive."
                429 -> "Rate limit reached . Please wait a moment and try again."
                in 500..599 -> "Server error (${exception.code()}). Please try again later."
                else -> "Server error (${exception.code()}). Please try again later."
            }
            is IOException -> "Network error. Please check your internet connection."
            else -> exception.message ?: fallback
        }
    }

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

    fun setSortOrder(order: String) {
        if (_sortOrder.value == order) return
        _sortOrder.value = order
        _user.value?.author?.let { author ->
            fetchFeed(author, _feedMode.value)
        }
    }

    fun fetchUser(author: String) {
        isDemoMode = false
        val cleanUser = author.trim().removePrefix("u/").removePrefix("U/")
        if (cleanUser.isEmpty()) return

        _searchError.value = null

        viewModelScope.launch {
            _isSearchingUser.value = true
            _isLoadingFeed.value = true
            redditRepository.searchUser(cleanUser).onSuccess { user ->

                if (user == null) {
                    _searchError.value = "User 'u/$cleanUser' does not exist in this archive."
                    _isSearchingUser.value = false
                    _isLoadingFeed.value = false
                } else {
                    _user.value = user
                    _sortOrder.value = "desc"
                    _isSearchingUser.value = false
                    seenSubredditItems.clear()
                    _discoveredSubreddits.value = emptyList()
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

                _searchError.value = formatErrorMessage(exception, "Could not search user.")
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
            val text = post.selftext?.trim()
            val isRemoved = text == "[removed]"
            val isDeleted = text == "[deleted]"

            val nsfwMatch = _includeNsfw.value || post.over18 != true
            val removedMatch = when (_removedFilter.value) {
                "ACTIVE" -> !isRemoved && !isDeleted
                "REMOVED" -> isRemoved
                "DELETED" -> isDeleted
                else -> true
            }
            nsfwMatch && removedMatch
        }
    }

    private fun filterComments(list: List<CommentDto>): List<CommentDto> {
        return list.filter { comment ->
            val text = comment.body.trim()
            val isDeleted = text == "[deleted]"
            val isRemoved = text == "[removed]"
            when (_removedFilter.value) {
                "ACTIVE" -> !isDeleted && !isRemoved
                "DELETED" -> isDeleted
                "REMOVED" -> isRemoved
                else -> true
            }
        }
    }

    private fun fetchDemoData(mode: FeedMode, subreddit: String?, keyword: String?) {

        val demoPosts = DemoData.createDemoPosts()
        val demoComments = DemoData.createDemoComments()

        recordSubreddits(demoPosts.map { it.id to it.subreddit } + demoComments.map { it.id to it.subreddit })

        when (mode) {
            FeedMode.POSTS -> {
                val matching = demoPosts.filter { post ->
                    (subreddit == null || post.subreddit.equals(subreddit, ignoreCase = true)) &&
                        (keyword == null || post.title.contains(keyword, ignoreCase = true))
                }
                val sorted = if (_sortOrder.value == "asc") matching.sortedBy { it.createdUtc } else matching.sortedByDescending { it.createdUtc }
                _posts.value = filterPosts(sorted)
            }
            FeedMode.COMMENTS -> {
                val matching = demoComments.filter { comment ->
                    (subreddit == null || comment.subreddit.equals(subreddit, ignoreCase = true)) &&
                        (keyword == null || comment.body.contains(keyword, ignoreCase = true))
                }
                val sorted = if (_sortOrder.value == "asc") matching.sortedBy { it.createdUtc } else matching.sortedByDescending { it.createdUtc }
                _comments.value = filterComments(sorted)
            }
        }
        _canLoadMore.value = false
        _isLoadingFeed.value = false
    }

    private fun fetchFeed(author: String, mode: FeedMode) {
        val cleanSubreddit = _subredditFilter.value.trim().removePrefix("r/").removePrefix("R/").ifBlank { null }
        val cleanKeyword = _keywordFilter.value.trim().ifBlank { null }

        if (isDemoMode) {
            fetchDemoData(mode, cleanSubreddit, cleanKeyword)
            return
        }

        viewModelScope.launch {
            _isLoadingFeed.value = true
            _canLoadMore.value = true
            _feedError.value = null
            lastCursorTimestamp = null
            _loadMoreError.value = null

            when (mode) {
                FeedMode.POSTS -> {
                    redditRepository.searchPosts(
                        author = author,
                        subreddit = cleanSubreddit,
                        title = cleanKeyword,
                        sort = _sortOrder.value
                    ).onSuccess {
                        lastCursorTimestamp = it.lastOrNull()?.createdUtc
                        recordSubreddits(it.map { post -> post.id to post.subreddit })
                        _posts.value = filterPosts(it)
                        if (it.size < 20) _canLoadMore.value = false
                    }.onFailure { exception ->
                        _feedError.value = formatErrorMessage(exception, "Failed to load ${mode.name.lowercase()}.")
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
                        recordSubreddits(it.map { comment -> comment.id to comment.subreddit })
                        _comments.value = filterComments(it)
                        if (it.size < 20) _canLoadMore.value = false
                    }.onFailure { exception ->
                        _feedError.value = formatErrorMessage(exception, "Failed to load ${mode.name.lowercase()}.")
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
        _loadMoreError.value = null
        seenSubredditItems.clear()
        _discoveredSubreddits.value = emptyList()
        isDemoMode = false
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
            _loadMoreError.value = null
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
                            recordSubreddits(newPosts.map { post -> post.id to post.subreddit })
                            newPosts.lastOrNull()?.createdUtc?.let { lastCursorTimestamp = it }
                            val filteredPosts = filterPosts(newPosts)
                            _posts.value = (_posts.value + filteredPosts).distinctBy { it.id }
                        }.onFailure { exception ->  
                            _loadMoreError.value = formatErrorMessage(exception, "Could not load more items.")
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
                            recordSubreddits(newComments.map { comment -> comment.id to comment.subreddit })
                            newComments.lastOrNull()?.createdUtc?.let { lastCursorTimestamp = it }
                            val filteredComments = filterComments(newComments)
                            _comments.value = (_comments.value + filteredComments).distinctBy { it.id }
                        }.onFailure { exception ->
                            _loadMoreError.value = formatErrorMessage(exception, "Could not load more items.")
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
