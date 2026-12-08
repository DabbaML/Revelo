package com.example.revelo.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.revelo.R
import com.example.revelo.data.model.UserDto
import com.example.revelo.ui.theme.ReveloTheme
import com.example.revelo.ui.viewmodels.SearchScreenViewModel
import androidx.core.net.toUri
import coil.compose.AsyncImage
import com.example.revelo.data.model.PostDto
import com.example.revelo.ui.viewmodels.FeedMode
import okhttp3.internal.format
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val RelicCardShape = CutCornerShape(10.dp)
private val RelicSmallShape = CutCornerShape(5.dp)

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
            viewModel.fetchUser(query)}
    )
}

@Composable
fun SearchPromptView(
    isSearching: Boolean = false,
    errorMessage: String?,
    onSearchClick: (String) -> Unit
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
            onSearchClick = onSearchClick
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
        }
    }
}

@Composable
fun SearchContainer(
    isSearching: Boolean = false,
    errorMessage: String?,
    onSearchClick: (String) -> Unit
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
                onValueChange = { query = it },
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
    val sortOrder by viewModel.sortOrder.collectAsState()

    val includeNsfw by viewModel.includeNsfw.collectAsState()
    val removedFilter by viewModel.removedFilter.collectAsState()

    val isFilterActive = keyword.isNotBlank() || subreddit.isNotBlank() || !includeNsfw || removedFilter != "ALL"

    LaunchedEffect(shouldLoadMore, canLoadMore, isLoadingMore) {
        if (shouldLoadMore && canLoadMore && !isLoadingMore) {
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
                    InputChip(
                        selected = true,
                        shape = RelicSmallShape,
                        onClick = { viewModel.onRemovedFilterChange("ALL"); viewModel.applyFilters() },
                        label = { Text(if (removedFilter == "ONLY_REMOVED") "Only Deleted" else "Hide Deleted", style = MaterialTheme.typography.labelSmall) },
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
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.clickable { viewModel.toggleSortOrder() }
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

                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(36.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = feedError ?: "Something went wrong",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))


                        Button(
                            onClick = { viewModel.retryFeed() },
                            shape = RoundedCornerShape(20.dp)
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
}

@Composable
fun MetricItem(label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text = value, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
    }
}

@Composable
fun RedditCard(
    subreddit: String?,
    score: Int?,
    title: String? = null,
    body: String? = null,
    numComments: Int? = null,
    permalink: String? = null,
    imageUrls: List<String> = emptyList(),
    isComment: Boolean = false,
    createdUtc: Long? = null,
    isNsfw: Boolean = false,
    onImageClick: (Int) -> Unit = {}
) {
    val context = LocalContext.current
    var isExpanded by remember { mutableStateOf(false) }
    val hasValidBody = !body.isNullOrBlank() && body != "[deleted]" && body != "[removed]"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RelicCardShape,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {

            // Voting Column
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(40.dp)
                    .padding(end = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = "Upvote",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = formatCount(score ?: 0),
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Downvote",
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(22.dp)
                )
            }

            VerticalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(end = 10.dp)
            )

            // Right side content
            Column(
                modifier = Modifier.weight(1f)
            ) {

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "r/$subreddit",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )

                    val timeAgo = formatRelativeTime(createdUtc)
                    if (timeAgo.isNotEmpty()) {
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                        Text(
                            text = timeAgo,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }

                    if (isNsfw) {
                        Text(
                            text = "NSFW",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier
                                .align(Alignment.CenterVertically)
                                .background(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RelicSmallShape
                                )
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }

                    val removalTag = when (body?.trim()) {
                        "[deleted]" -> "DELETED"
                        "[removed]" -> "REMOVED"
                        else -> null
                    }

                    if (removalTag != null) {
                        Text(
                            text = removalTag,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier
                                .align(Alignment.CenterVertically)
                                .background(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RelicSmallShape
                                )
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))


                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    if (!title.isNullOrBlank()) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Thumbnail on the right (shows first image; badge if gallery has multiple)
                    if (imageUrls.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RelicSmallShape)
                                .background(MaterialTheme.colorScheme.background)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RelicSmallShape)
                                .clickable { onImageClick(0) }
                        ) {
                            AsyncImage(
                                model = imageUrls.first(),
                                contentDescription = "Post thumbnail",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )

                            if (imageUrls.size > 1) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(4.dp)
                                        .background(
                                            color = Color.Black.copy(alpha = 0.7f),
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Collections,
                                        contentDescription = "Gallery",
                                        tint = Color.White,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Text(
                                        text = "${imageUrls.size}",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }


                }

                val shouldShowBody = hasValidBody && (isComment || isExpanded)

                if (shouldShowBody) {
                    Text(
                        text = body ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = MaterialTheme.colorScheme.background.copy(alpha = 0.75f),
                                shape = RelicSmallShape
                            )
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RelicSmallShape)
                            .padding(8.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }

                Row (
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    numComments?.let {
                        Text(
                            text = "💬 ${formatCount(it)} comments",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    } ?: Spacer(modifier = Modifier.width(1.dp))

                    if (hasValidBody && !isComment) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable { isExpanded = !isExpanded }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (isExpanded) "Hide body" else "Show body",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (isExpanded) "Collapse" else "Expand",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    if (!permalink.isNullOrBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable {
                                val url = "https://reddit.com$permalink"
                                context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
                            }
                        ) {
                            Text(
                                text = "Open",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(
                                imageVector = Icons.Default.OpenInBrowser,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

            }
        }

    }
}

@Composable
fun ImagePreviewDialog(
    imageUrls: List<String>,
    initialPage: Int = 0,
    onDismiss: () -> Unit
) {
    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, (imageUrls.size - 1).coerceAtLeast(0)),
        pageCount = { imageUrls.size }
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.92f))
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = imageUrls[page],
                        contentDescription = "Full preview ${page + 1}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                // Absorbs touch so tapping the image doesn't dismiss
                            }
                    )
                }
            }

            if (imageUrls.size > 1) {
                Text(
                    text = "${pagerState.currentPage + 1} / ${imageUrls.size}",
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 32.dp)
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(24.dp)
                    .background(Color.White.copy(alpha = 0.2f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close preview",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
fun FilterDialog(
    initialKeyword: String,
    initialSubreddit: String,
    isNsfw: Boolean,
    isRemoved: String,
    feedMode: FeedMode,
    onDismiss: () -> Unit,
    onApply: (keyword: String, subreddit: String, nsfw: Boolean, removed: String) -> Unit,
    onReset: () -> Unit
) {
    var tempKeyword by remember { mutableStateOf(initialKeyword) }
    var tempSubreddit by remember { mutableStateOf(initialSubreddit) }

    var tempNsfw by remember { mutableStateOf(isNsfw) }
    var tempRemoved by remember { mutableStateOf(isRemoved) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RelicCardShape,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Filter & Search Scope", style = MaterialTheme.typography.titleMedium)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (feedMode == FeedMode.POSTS) "Search title keywords" else "Search comment body",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = tempKeyword,
                        onValueChange = { tempKeyword = it },
                        placeholder = { Text("e.g. update, announcement...")},
                        singleLine = true,
                        shape = RelicSmallShape,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Subreddit Scope",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = tempSubreddit,
                        onValueChange = { tempSubreddit = it },
                        placeholder = { Text("all subreddits (e.g. technology)") },
                        prefix = { Text("r/") },
                        singleLine = true,
                        shape = RelicSmallShape,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Include NSFW (18+)", style = MaterialTheme.typography.bodyMedium)
                        Text("Show mature posts", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                    }
                    Switch(
                        checked = tempNsfw,
                        onCheckedChange = { tempNsfw = it }
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Deleted / Removed Content", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("ALL" to "All", "ONLY_REMOVED" to "Only Deleted", "HIDE_REMOVED" to "Hide Deleted").forEach { (key, label) ->
                            FilterChip(
                                selected = tempRemoved == key,
                                onClick = { tempRemoved = key },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onApply(tempKeyword, tempSubreddit, tempNsfw, tempRemoved)
                    onDismiss()
                }
            ) {
                Text("Apply")
            }
        },
        dismissButton = {
            Row {
                TextButton(
                    onClick = {
                        onReset()
                        onDismiss()
                    }
                ) {
                    Text("Reset", color = MaterialTheme.colorScheme.error)
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}


fun formatActiveSince(user: UserDto): String? {
    val epochSeconds = user.meta?.earliestPostAt
        ?: user.meta?.earliestCommentAt
        ?: user.createdUtc

    if (epochSeconds == null || epochSeconds <= 0) return null
    val date = Date(epochSeconds * 1000)
    val formatter = SimpleDateFormat("MMM yyyy", Locale.getDefault())
    return "Active since ${formatter.format(date)}"
}

fun formatCount(count: Long?): String {
    if (count == null) return "0"
    val absCount = kotlin.math.abs(count)
    val sign = if (count < 0) "-" else ""
    return when {
        absCount >= 1_000_000 -> String.format("%s%.1fM", sign, absCount / 1_000_000.0)
        absCount >= 1_000 -> String.format("%s%.1fk", sign, absCount / 1_000.0)
        else -> count.toString()
    }
}

fun formatCount(count: Int?): String = formatCount(count?.toLong())

fun formatRelativeTime(createdUtc: Long?): String {
    if (createdUtc == null || createdUtc <= 0) return ""
    val nowSeconds = System.currentTimeMillis() / 1000
    val diffSeconds = nowSeconds - createdUtc

    if (diffSeconds < 0) return "just now"

    val diffMinutes = diffSeconds / 60
    val diffHours = diffMinutes / 60
    val diffDays = diffHours / 24
    val diffWeeks = diffDays / 7
    val diffMonths = diffDays / 30
    val diffYears = diffDays / 365

    return when {
        diffYears >= 1 -> "${diffYears}y ago"
        diffMonths >= 1 -> "${diffMonths}mo ago"
        diffWeeks >= 1 -> "${diffWeeks}w ago"
        diffDays >= 1 -> "${diffDays}d ago"
        diffHours >= 1 -> "${diffHours}h ago"
        diffMinutes >= 1 -> "${diffMinutes}m ago"
        else -> "just now"
    }
}

fun getValidImageUrl(thumbnail: String?, url: String?): String? {
    if (!thumbnail.isNullOrBlank() && thumbnail.startsWith("http")) {
        return thumbnail
    }
    if (!url.isNullOrBlank()) {
        val lower = url.lowercase()
        if (lower.endsWith(".jpg") || lower.endsWith(".png") || lower.endsWith(".jpeg") || lower.endsWith(".webp") || url.contains("i.redd.it")) {
            return url
        }
    }
    return null
}

fun getFullImageUrl(thumbnail: String?, url: String?): String? {
    if (!url.isNullOrBlank()) {
        val lower = url.lowercase()
        if (lower.endsWith(".jpg") || lower.endsWith(".png") || lower.endsWith(".jpeg") || lower.endsWith(".webp") || url.contains("i.redd.it")) {
            return url // Full high-res image
        }
    }
    return getValidImageUrl(thumbnail, url)
}

fun getPostImageUrls(post: PostDto, preferThumbnail: Boolean = false): List<String> {
    if (post.isGallery == true && post.galleryData != null && post.mediaMetadata != null) {
        val galleryUrls = post.galleryData.items.mapNotNull { item ->
            val entry = post.mediaMetadata[item.mediaId] ?: return@mapNotNull null
            if (entry.status != null && entry.status != "valid") return@mapNotNull null

            val rawUrl = if (preferThumbnail && entry.p.isNotEmpty()) {
                // Pick a mid-size preview (e.g. ~320-640px) for cards, or full-res for dialog
                entry.p.getOrNull(2)?.u ?: entry.p.last().u ?: entry.s?.u ?: entry.s?.gif
            } else {
                entry.s?.u ?: entry.s?.gif
            }
            rawUrl?.replace("&amp;", "&")
        }
        if (galleryUrls.isNotEmpty()) return galleryUrls
    }

    val singleUrl = if (preferThumbnail) {
        getValidImageUrl(post.thumbnail, post.url)
    } else {
        getFullImageUrl(post.thumbnail, post.url)
    }
    return listOfNotNull(singleUrl?.replace("&amp;", "&"))
}

//@Preview(showBackground = true)
//@Composable
//fun SearchContainerPreview() {
//    ReveloTheme {
//        SearchScreen()
//    }
//}