package com.guizot.android_clean_architecture_boilerplate.presentation.github

import android.app.Activity
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.flowWithLifecycle
import coil3.compose.AsyncImage
import com.guizot.android_clean_architecture_boilerplate.core.presentation.composable.CommonItem
import com.guizot.android_clean_architecture_boilerplate.core.presentation.theme.Rose400
import com.guizot.android_clean_architecture_boilerplate.core.presentation.theme.Rose600
import com.guizot.android_clean_architecture_boilerplate.core.presentation.theme.Zinc400
import com.guizot.android_clean_architecture_boilerplate.core.presentation.theme.Zinc50
import com.guizot.android_clean_architecture_boilerplate.core.presentation.theme.Zinc900
import kotlinx.coroutines.flow.collectLatest

private val HeroExpandedHeight = 250.dp
private val ToolbarHeight = 56.dp

private val OpenInBrowserIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "OpenInBrowser",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(19f, 4f)
            horizontalLineTo(5f)
            curveTo(3.89f, 4f, 3f, 4.9f, 3f, 6f)
            verticalLineTo(18f)
            curveTo(3f, 19.1f, 3.89f, 20f, 5f, 20f)
            horizontalLineTo(9f)
            verticalLineTo(18f)
            horizontalLineTo(5f)
            verticalLineTo(8f)
            horizontalLineTo(19f)
            verticalLineTo(18f)
            horizontalLineTo(15f)
            verticalLineTo(20f)
            horizontalLineTo(19f)
            curveTo(20.1f, 20f, 21f, 19.1f, 21f, 18f)
            verticalLineTo(6f)
            curveTo(21f, 4.9f, 20.1f, 4f, 19f, 4f)
            close()
            moveTo(12f, 10f)
            lineTo(8f, 14f)
            horizontalLineTo(11f)
            verticalLineTo(20f)
            horizontalLineTo(13f)
            verticalLineTo(14f)
            horizontalLineTo(16f)
            lineTo(12f, 10f)
            close()
        }
    }.build()
}

@Composable
fun GithubDetailScreen(
    viewModel: GithubDetailViewModel,
    snackbarHostState: SnackbarHostState,
    onNavigateBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val view = LocalView.current
    val isLightSurface = MaterialTheme.colorScheme.surface.red > 0.5f

    // Keep status bar icons light over the dark hero / Zinc900 collapsing header
    DisposableEffect(view, isLightSurface) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val previousLightStatusBars = controller?.isAppearanceLightStatusBars
        controller?.isAppearanceLightStatusBars = false
        onDispose {
            if (previousLightStatusBars != null) {
                controller.isAppearanceLightStatusBars = previousLightStatusBars
            }
        }
    }

    LaunchedEffect(viewModel.effects) {
        viewModel.effects
            .flowWithLifecycle(lifecycleOwner.lifecycle)
            .collectLatest { effect ->
                when (effect) {
                    is GithubDetail.Effect.ShowSnackbar -> {
                        snackbarHostState.showSnackbar(effect.message)
                    }
                }
            }
    }

    val successState = uiState as? GithubDetail.UiState.Success
    val titleText = successState?.detail?.name
        ?: successState?.detail?.login
        ?: "GitHub Detail"
    val avatarUrl = successState?.detail?.avatarUrl

    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val expandedTotalHeight = statusBarHeight + HeroExpandedHeight
    val collapsedTotalHeight = statusBarHeight + ToolbarHeight
    val collapseRangePx = with(LocalDensity.current) { (HeroExpandedHeight - ToolbarHeight).toPx() }
    val listState = rememberLazyListState()

    val scrollOffsetPx by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex == 0) {
                listState.firstVisibleItemScrollOffset.toFloat()
            } else {
                collapseRangePx
            }
        }
    }
    val collapseFraction = (scrollOffsetPx / collapseRangePx).coerceIn(0f, 1f)
    val currentHeaderHeight = lerp(expandedTotalHeight, collapsedTotalHeight, collapseFraction)

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            when (val state = uiState) {
                GithubDetail.UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = expandedTotalHeight),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(text = "Loading...")
                        }
                    }
                }

                is GithubDetail.UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = expandedTotalHeight, start = 20.dp, end = 20.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CommonItem(
                            title = "Error",
                            child = {
                                Column {
                                    Text(text = state.message)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Button(
                                        onClick = { viewModel.onEvent(GithubDetail.Event.Retry) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Text(text = "Retry")
                                    }
                                }
                            },
                        )
                    }
                }

                is GithubDetail.UiState.Success -> {
                    val detail = state.detail
                    val profileUrl = detail.htmlUrl ?: detail.url.orEmpty()
                    val infoItems = buildList {
                        detail.company?.let { add("Company" to it) }
                        detail.location?.let { add("Location" to it) }
                        detail.blog?.let { add("Website" to it) }
                        detail.email?.let { add("Email" to it) }
                        detail.twitterUsername?.let { add("Twitter / X" to "@$it") }
                        detail.type?.let { add("Account Type" to it) }
                        detail.createdAt?.take(10)?.let { add("Joined" to it) }
                    }

                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 20.dp + bottomInset),
                    ) {
                        item(key = "hero_spacer") {
                            Spacer(modifier = Modifier.height(expandedTotalHeight))
                        }

                        item(key = "identity") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 20.dp, top = 20.dp, end = 20.dp),
                            ) {
                                Text(
                                    text = titleText,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "@${detail.login.orEmpty()}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                detail.bio?.let { bio ->
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = bio,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }

                        item(key = "stats") {
                            Box(
                                modifier = Modifier.padding(start = 20.dp, top = 16.dp, end = 20.dp),
                            ) {
                                CommonItem(
                                    child = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceEvenly,
                                        ) {
                                            StatColumn("Followers", detail.followers ?: 0)
                                            StatColumn("Following", detail.following ?: 0)
                                            StatColumn("Repos", detail.publicRepos ?: 0)
                                            StatColumn("Gists", detail.publicGists ?: 0)
                                        }
                                    },
                                )
                            }
                        }

                        if (profileUrl.isNotBlank()) {
                            item(key = "open_browser") {
                                Box(
                                    modifier = Modifier.padding(start = 20.dp, top = 12.dp, end = 20.dp),
                                ) {
                                    Button(
                                        onClick = {
                                            val normalized = if (profileUrl.startsWith("http")) {
                                                profileUrl
                                            } else {
                                                "https://$profileUrl"
                                            }
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, normalized.toUri()),
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 20.dp),
                                    ) {
                                        Icon(
                                            imageVector = OpenInBrowserIcon,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Open in Browser",
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
                        }

                        if (infoItems.isNotEmpty()) {
                            item(key = "details_card") {
                                Box(
                                    modifier = Modifier.padding(start = 20.dp, top = 16.dp, end = 20.dp),
                                ) {
                                    CommonItem(
                                        child = {
                                            Column {
                                                infoItems.forEachIndexed { index, (label, value) ->
                                                    Text(
                                                        text = label,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = value,
                                                        style = MaterialTheme.typography.bodyLarge,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                    )
                                                    if (index < infoItems.lastIndex) {
                                                        Spacer(modifier = Modifier.height(10.dp))
                                                        HorizontalDivider(
                                                            color = MaterialTheme.colorScheme.outlineVariant,
                                                        )
                                                        Spacer(modifier = Modifier.height(10.dp))
                                                    }
                                                }
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Collapsing Edge-to-Edge Hero Header (matches Flutter SliverAppBar)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(currentHeaderHeight)
                    .align(Alignment.TopStart)
                    .background(Zinc900)
                    .clipToBounds(),
            ) {
                val heroAlpha = (1f - collapseFraction).coerceIn(0f, 1f)
                if (!avatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = "$titleText avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = heroAlpha
                                translationY = -scrollOffsetPx * 0.25f
                            },
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = heroAlpha }
                            .background(
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color(0x8A09090B),
                                        0.45f to Color(0x1409090B),
                                        1.0f to Color(0xB309090B),
                                    ),
                                ),
                            ),
                    )
                } else if (successState != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = heroAlpha },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = Zinc400,
                            modifier = Modifier.size(72.dp),
                        )
                    }
                }

                // Bottom hairline divider
                HorizontalDivider(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )

                // Collapsing title (glides smoothly from bottom-left of hero into toolbar)
                val titleFontSize = lerp(26.sp, 20.sp, collapseFraction)
                val titleEndPadding = lerp(20.dp, 104.dp, collapseFraction)
                Text(
                    text = titleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Zinc50,
                    fontSize = titleFontSize,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(
                            start = 72.dp,
                            end = titleEndPadding,
                            bottom = 16.dp,
                        ),
                )

                // Pinned top toolbar actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = statusBarHeight)
                        .height(ToolbarHeight)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate back",
                            tint = Zinc50,
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (successState != null) {
                            val profileUrl = successState.detail.htmlUrl
                                ?: successState.detail.url.orEmpty()
                            IconButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "GITHUB: ${successState.detail.login.orEmpty()} - URL: $profileUrl",
                                        )
                                    }
                                    context.startActivity(
                                        Intent.createChooser(intent, "Share GitHub profile"),
                                    )
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = "Share profile",
                                    tint = Zinc50,
                                )
                            }
                            IconButton(
                                onClick = { viewModel.onEvent(GithubDetail.Event.ToggleFavorite) },
                            ) {
                                val favoriteTint = if (successState.isFavorite) {
                                    if (isLightSurface) Rose600 else Rose400
                                } else {
                                    Zinc50
                                }
                                Icon(
                                    imageVector = if (successState.isFavorite) {
                                        Icons.Filled.Favorite
                                    } else {
                                        Icons.Filled.FavoriteBorder
                                    },
                                    contentDescription = if (successState.isFavorite) {
                                        "Remove from favorites"
                                    } else {
                                        "Add to favorites"
                                    },
                                    tint = favoriteTint,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatColumn(label: String, value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
