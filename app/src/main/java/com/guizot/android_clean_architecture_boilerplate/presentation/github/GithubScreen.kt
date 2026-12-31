package com.guizot.android_clean_architecture_boilerplate.presentation.github

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import coil3.compose.AsyncImage
import com.guizot.android_clean_architecture_boilerplate.core.presentation.composable.CommonItem
import com.guizot.android_clean_architecture_boilerplate.core.presentation.composable.EmptyState
import com.guizot.android_clean_architecture_boilerplate.core.presentation.composable.ListSkeleton
import com.guizot.android_clean_architecture_boilerplate.presentation.github.model.UserUi
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GithubScreen(
    viewModel: GithubViewModel,
    onClickItem: (username: String?) -> Unit,
) {
    val userPagingItems: LazyPagingItems<UserUi> = viewModel.usersPagingState.collectAsLazyPagingItems()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isSearchActive by viewModel.isSearchActive.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current

    LaunchedEffect(viewModel.navigation) {
        viewModel.navigation
            .flowWithLifecycle(lifecycleOwner.lifecycle)
            .collectLatest { nav ->
                when (nav) {
                    is GithubList.Navigation.GoToDetail -> onClickItem(nav.username)
                }
            }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (isSearchActive) {
            val focusRequester = remember { FocusRequester() }
            LaunchedEffect(Unit) {
                focusRequester.requestFocus()
            }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onEvent(GithubList.Event.SearchQueryChanged(it)) },
                placeholder = {
                    Text(
                        text = "Search GitHub users...",
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onEvent(GithubList.Event.ClearSearch) }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 12.dp, end = 16.dp)
                    .focusRequester(focusRequester),
            )
        }

        val refreshState = userPagingItems.loadState.refresh
        val isInitialLoading = refreshState is LoadState.Loading && userPagingItems.itemCount == 0
        val isPullRefreshing = refreshState is LoadState.Loading && userPagingItems.itemCount > 0

        PullToRefreshBox(
            isRefreshing = isPullRefreshing,
            onRefresh = { userPagingItems.refresh() },
            modifier = Modifier.fillMaxSize(),
        ) {
            when {
                isInitialLoading -> {
                    ListSkeleton()
                }
                refreshState is LoadState.Error && userPagingItems.itemCount == 0 -> {
                    Box(modifier = Modifier.padding(16.dp)) {
                        ErrorRetryCard(
                            message = refreshState.error.message ?: "Failed to load GitHub users",
                            onRetry = { userPagingItems.retry() },
                        )
                    }
                }
                refreshState is LoadState.NotLoading && userPagingItems.itemCount == 0 -> {
                    EmptyState(
                        title = "No users found",
                        subtitle = "Try another username or pull down to refresh.",
                    )
                }
                else -> {
                    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            top = 12.dp,
                            end = 16.dp,
                            bottom = 12.dp + bottomInset,
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(
                            count = userPagingItems.itemCount,
                            key = { index -> userPagingItems.peek(index)?.id ?: index },
                        ) { index ->
                            val user = userPagingItems[index] ?: return@items
                            val displayUrl = user.htmlUrl ?: user.url.orEmpty()
                            val dismissState = rememberSwipeToDismissBoxState()

                            LaunchedEffect(dismissState.currentValue) {
                                if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "GITHUB: ${user.login.orEmpty()} - URL: $displayUrl",
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share GitHub user"))
                                    dismissState.reset()
                                }
                            }

                            SwipeToDismissBox(
                                state = dismissState,
                                enableDismissFromStartToEnd = false,
                                backgroundContent = {
                                    val isSwiping = dismissState.dismissDirection == SwipeToDismissBoxValue.EndToStart
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(
                                                if (isSwiping) MaterialTheme.colorScheme.primary
                                                else Color.Transparent
                                            )
                                            .padding(horizontal = 20.dp),
                                        contentAlignment = Alignment.CenterEnd,
                                    ) {
                                        if (isSwiping) {
                                            Icon(
                                                imageVector = Icons.Filled.Share,
                                                contentDescription = "Share user",
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                            )
                                        }
                                    }
                                },
                            ) {
                                CommonItem(
                                    title = user.login.orEmpty(),
                                    onClickItem = {
                                        viewModel.onEvent(GithubList.Event.GoToDetail(user.login))
                                    },
                                    leading = {
                                        AsyncImage(
                                            model = user.avatarUrl,
                                            contentDescription = "${user.login.orEmpty()} avatar",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(CircleShape),
                                        )
                                    },
                                    trailing = {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = "Open detail",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    },
                                    child = {
                                        Text(
                                            text = displayUrl,
                                            overflow = TextOverflow.Ellipsis,
                                            maxLines = 2,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    },
                                )
                            }
                        }

                        when (val appendState = userPagingItems.loadState.append) {
                            is LoadState.Loading -> {
                                item(key = "append_loading") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        CircularProgressIndicator()
                                    }
                                }
                            }
                            is LoadState.Error -> {
                                item(key = "append_error") {
                                    ErrorRetryCard(
                                        message = appendState.error.message ?: "Failed to load more users",
                                        onRetry = { userPagingItems.retry() },
                                    )
                                }
                            }
                            is LoadState.NotLoading -> Unit
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorRetryCard(
    message: String,
    onRetry: () -> Unit,
) {
    CommonItem(
        title = "Error",
        child = {
            Column {
                Text(text = message)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onRetry,
                ) {
                    Text(text = "Retry")
                }
            }
        },
    )
}
