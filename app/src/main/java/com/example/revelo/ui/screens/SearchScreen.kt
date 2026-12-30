package com.example.revelo.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.revelo.R
import com.example.revelo.data.model.UserDto
import com.example.revelo.ui.components.FilterDialog
import com.example.revelo.ui.components.ImagePreviewDialog
import com.example.revelo.ui.components.MetricItem
import com.example.revelo.ui.components.RedditCard
import com.example.revelo.ui.components.SortBottomSheet
import com.example.revelo.ui.theme.RelicCardShape
import com.example.revelo.ui.theme.RelicSmallShape
import com.example.revelo.ui.viewmodels.FeedMode
import com.example.revelo.ui.viewmodels.SearchScreenViewModel
import com.example.revelo.util.FormatUtils.formatActiveSince
import com.example.revelo.util.FormatUtils.formatCount
import com.example.revelo.util.MediaUtils.getPostImageUrls


@Composable
fun SearchScreen(
    viewModel: SearchScreenViewModel = viewModel(),
    savedUsers: List<UserDto> = emptyList(),
    onSaveUser: (UserDto) -> Unit = {}
) {
    val user by viewModel.user.collectAsState()
    val isSearching by viewModel.isSearchingUser.collectAsState()
    val searchError by viewModel.searchError.collectAsState()




    user?.let { currentUser ->

        val isSaved = savedUsers.any { it.author.equals(currentUser.author, ignoreCase = true) }

        UserDetailsView(
            user = currentUser,
            onSwitchUser =  { viewModel.clearUser() },
            isSaved = isSaved,
            viewModel = viewModel,
            onSaveUser =  { onSaveUser(currentUser) }
        )
    } ?: SearchPromptView(
        isSearching = isSearching,
        errorMessage = searchError,
        onSearchClick = { query ->
            viewModel.fetchUser(query)},
        onClearError = {
            viewModel.clearError()
        },
        onDemoClick = {
            viewModel.loadDemoUser()
        }
    )
}

@Composable
fun SearchPromptView(
    isSearching: Boolean = false,
    errorMessage: String?,
    onSearchClick: (String) -> Unit,
    onClearError: () -> Unit,
    onDemoClick: () -> Unit
) {

    val exampleUsers = listOf("spez", "AutoModerator", "PresidentObama", "GovSchwarzenegger")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RelicCardShape)
                .background(Color(0xFF1C1612))
                .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f), RelicCardShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                contentDescription = "Revelo Astrolabe Icon",
                modifier = Modifier.size(64.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            "REVELO",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 4.sp,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            "Search and investigate all historical posts & comments made by any Reddit account.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        SearchContainer(
            isSearching = isSearching,
            errorMessage = errorMessage,
            onSearchClick = onSearchClick,
            onClearError = onClearError
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "QUICK SEARCHES",
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.5.sp,
            color = MaterialTheme.colorScheme.outline
        )

        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            exampleUsers.forEach { example ->
                SuggestionChip(
                    onClick = { onSearchClick(example) },
                    shape = RelicSmallShape,
                    label = { Text("u/$example", style = MaterialTheme.typography.labelSmall) }
                )
            }

            SuggestionChip(
                onClick = onDemoClick,
                shape = RelicSmallShape,
                label = {
                    Text(
                        text = "Demo (Offline)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            )
        }
    }
}

@Composable
fun SearchContainer(
    isSearching: Boolean = false,
    errorMessage: String?,
    onSearchClick: (String) -> Unit,
    onClearError: () -> Unit
) {
    var query by remember { mutableStateOf("") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        shape = RelicCardShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        val keyboardController = LocalSoftwareKeyboardController.current

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "SEARCH REDDIT USER",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.5.sp,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    if (errorMessage != null) onClearError() },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(
                    text = "Enter username...",
                    color = MaterialTheme.colorScheme.outline
                )},
                prefix = {
                    Text(
                        text = "u/",
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                singleLine = true,
                shape = RelicSmallShape,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        if (!isSearching && query.isNotBlank()) {
                            keyboardController?.hide()
                            onSearchClick(query)
                        }
                    }
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                modifier = Modifier.fillMaxWidth(),
                shape = RelicSmallShape,
                onClick = {
                    keyboardController?.hide()
                    onSearchClick(query)
                },
                enabled = !isSearching && query.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                if (isSearching) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = "INVESTIGATE USER",
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun UserDetailsView(
    user: UserDto,
    viewModel: SearchScreenViewModel,
    isSaved: Boolean,
    onSwitchUser: () -> Unit,
    onSaveUser: (UserDto) -> Unit
) {
    val feedMode by viewModel.feedMode.collectAsState()
    val posts by viewModel.posts.collectAsState()
    val comments by viewModel.comments.collectAsState()
    val isLoading by viewModel.isLoadingFeed.collectAsState()

    val keyword by viewModel.keywordFilter.collectAsState()
    val subreddit by viewModel.subredditFilter.collectAsState()

    val isLoadingMore by viewModel.isLoadingMore.collectAsState()
    val canLoadMore by viewModel.canLoadMore.collectAsState()

    val feedError by viewModel.feedError.collectAsState()

    val listState = rememberLazyListState()

    var previewImages by remember { mutableStateOf<Pair<List<String>, Int>?>(null) }

    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalItems = listState.layoutInfo.totalItemsCount
            totalItems > 0 && lastVisibleIndex >= totalItems - 3
        }
    }

    var showFilterDialog by remember { mutableStateOf(false) }
    var showSortSheet by remember { mutableStateOf(false) }
    val sortOrder by viewModel.sortOrder.collectAsState()

    val includeNsfw by viewModel.includeNsfw.collectAsState()
    val removedFilter by viewModel.removedFilter.collectAsState()

    val isFilterActive = keyword.isNotBlank() || subreddit.isNotBlank() || !includeNsfw || removedFilter != "ALL"

    val loadMoreError by viewModel.loadMoreError.collectAsState()

    val discoveredSubreddits by viewModel.discoveredSubreddits.collectAsState()

    LaunchedEffect(shouldLoadMore, canLoadMore, isLoadingMore, loadMoreError) {
        if (shouldLoadMore && canLoadMore && !isLoadingMore && loadMoreError == null) {
            viewModel.loadMore()
        }
    }

    LaunchedEffect(feedMode, sortOrder) {
        listState.scrollToItem(0)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)

    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RelicCardShape
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    formatActiveSince(user)?.let { activeSince ->
                        Text(
                            text = activeSince.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = onSwitchUser,
                            modifier = Modifier
                                .size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Switch User",
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Text(
                            text = "u/${user.author}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = { onSaveUser(user) },
                            modifier = Modifier
                                .size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BookmarkBorder,
                                contentDescription = "Save Target",
                                tint = if (isSaved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MetricItem(label = "Karma", value = formatCount(user.meta?.totalKarma))
                    MetricItem(label = "Posts", value = formatCount(user.meta?.numPosts))
                    MetricItem(label = "Comments", value = formatCount(user.meta?.numComments))
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))


        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            TabRow(
                selectedTabIndex = feedMode.ordinal,
                modifier = Modifier.weight(1f)
            ) {
                Tab(
                    selected = feedMode == FeedMode.POSTS,
                    onClick = { viewModel.setFeedMode(FeedMode.POSTS) },
                    text = { Text("Posts (${formatCount(user.meta?.numPosts)})") }
                )

                Tab(
                    selected = feedMode == FeedMode.COMMENTS,
                    onClick = { viewModel.setFeedMode(FeedMode.COMMENTS) },
                    text = { Text("Comments (${formatCount(user.meta?.numComments)})") }
                )
            }

            FilledTonalButton(
                onClick = { showFilterDialog = true },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RelicSmallShape
            ) {
                Icon(Icons.Default.Search, contentDescription = "Filter", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Filter", style = MaterialTheme.typography.labelSmall)
                if (isFilterActive) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                    )
                }
            }
        }


        if (isFilterActive) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Filter:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)

                if (keyword.isNotBlank()) {
                    InputChip(
                        selected = true,
                        shape = RelicSmallShape,
                        onClick = { viewModel.onKeywordChange(""); viewModel.applyFilters() },
                        label = { Text("\"$keyword\"", style = MaterialTheme.typography.labelSmall) },
                        trailingIcon = { Icon(Icons.Default.Clear, contentDescription = "Remove", modifier = Modifier.size(14.dp)) }
                    )
                }

                if (subreddit.isNotBlank()) {
                    InputChip(
                        selected = true,
                        shape = RelicSmallShape,
                        onClick = { viewModel.onSubredditChange(""); viewModel.applyFilters() },
                        label = { Text("r/$subreddit", style = MaterialTheme.typography.labelSmall) },
                        trailingIcon = { Icon(Icons.Default.Clear, contentDescription = "Remove", modifier = Modifier.size(14.dp)) }
                    )
                }

                if (!includeNsfw) {
                    InputChip(
                        selected = true,
                        shape = RelicSmallShape,
                        onClick = { viewModel.onNsfwToggle(true); viewModel.applyFilters() },
                        label = { Text("No NSFW", style = MaterialTheme.typography.labelSmall) },
                        trailingIcon = { Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(14.dp)) }
                    )
                }
                if (removedFilter != "ALL") {
                    val removedLabel = when (removedFilter) {
                        "ACTIVE" -> "Active Only"
                        "DELETED" -> "Deleted"
                        "REMOVED" -> "Removed"
                        else -> removedFilter
                    }

                    InputChip(
                        selected = true,
                        shape = RelicSmallShape,
                        onClick = { viewModel.onRemovedFilterChange("ALL"); viewModel.applyFilters() },
                        label = { Text(removedLabel, style = MaterialTheme.typography.labelSmall) },
                        trailingIcon = { Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(14.dp)) }
                    )
                }

                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "Clear all",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.clickable { viewModel.clearFilters() }
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            val count = if (feedMode == FeedMode.POSTS) posts.size else comments.size
            Text(
                text = "$count ${feedMode.name.lowercase()} loaded",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )

            Surface(
                shape = RelicSmallShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.clickable { showSortSheet = true }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (sortOrder == "desc") Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (sortOrder == "desc") "Newest first" else "Oldest first",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }


        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (feedError != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {

                Card(
                    modifier = Modifier.padding(24.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = feedError ?: "Something went wrong",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))


                        Button(
                            onClick = { viewModel.retryFeed() },
                            shape = RelicSmallShape
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry")
                        }

                    }

                }
            }
        } else {
            val itemsCount = if (feedMode == FeedMode.POSTS) posts.size else comments.size

            if (itemsCount == 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No ${feedMode.name.lowercase()} found matching your filters.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    if (feedMode == FeedMode.POSTS) {
                        items(
                            items = posts,
                            key = { post -> post.id }
                        ) { post ->
                            val thumbImages = remember(post.id) { getPostImageUrls(post, preferThumbnail = true) }
                            val fullImages = remember(post.id) { getPostImageUrls(post, preferThumbnail = false) }

                            RedditCard(
                                subreddit = post.subreddit,
                                score = post.score,
                                title = post.title,
                                body = post.selftext,
                                numComments = post.numComments,
                                permalink = post.permalink,
                                imageUrls = thumbImages,
                                createdUtc = post.createdUtc,
                                isNsfw = post.over18 == true,
                                onImageClick = { index ->
                                    if (fullImages.isNotEmpty()) {
                                        previewImages = fullImages to index.coerceIn(0, fullImages.lastIndex)
                                    }
                                }
                            )
                        }
                    } else {
                        items(
                            items = comments,
                            key = { comment -> comment.id }
                        ) { comment ->
                            RedditCard(
                                subreddit = comment.subreddit,
                                score = comment.score,
                                body = comment.body,
                                permalink = comment.permalink,
                                isComment = true,
                                createdUtc = comment.createdUtc
                            )
                        }
                    }

                    item {
                        if (isLoadingMore) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                            }
                        } else if (loadMoreError != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.loadMore() }
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Retry",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$loadMoreError Tap to retry",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        } else if (!canLoadMore && (posts.isNotEmpty() || comments.isNotEmpty())) {
                            Text(
                                text = "— Reached the beginning of archive —",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Shows dialog whenever an image is tapped
    previewImages?.let { (urls, startIndex) ->
        ImagePreviewDialog(
            imageUrls = urls,
            initialPage = startIndex,
            onDismiss = { previewImages = null }
        )
    }

    if (showFilterDialog) {
        FilterDialog(
            isNsfw = includeNsfw,
            isRemoved = removedFilter,
            initialKeyword = keyword,
            initialSubreddit = subreddit,
            feedMode = feedMode,
            availableSubreddits = discoveredSubreddits,
            onDismiss = { showFilterDialog = false },
            onApply = { newKw, newSub, isNsfw, removed ->
                viewModel.onKeywordChange(newKw)
                viewModel.onSubredditChange(newSub)
                viewModel.onNsfwToggle(isNsfw)
                viewModel.onRemovedFilterChange(removed)
                viewModel.applyFilters()
            },
            onReset = {
                viewModel.clearFilters()
            }
        )
    }

    if (showSortSheet) {
        SortBottomSheet(
            currentSort = sortOrder,
            onSelectSort = { selected ->
                viewModel.setSortOrder(selected)
                showSortSheet = false
            },
            onDismiss = { showSortSheet = false }
        )
    }
}