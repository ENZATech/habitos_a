package com.enzatech.habitos.ui.onboarding

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.enzatech.habitos.R
import com.enzatech.habitos.di.habitOSViewModelFactory
import com.enzatech.habitos.di.rememberAppContainer
import com.enzatech.habitos.ui.components.BigButton
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme
import com.enzatech.habitos.ui.theme.rememberShouldAnimate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private data class OnboardingPageSpec(
    val icon: ImageVector,
    @param:StringRes val titleRes: Int,
    @param:StringRes val bodyRes: Int,
)

private val ONBOARDING_PAGES = listOf(
    OnboardingPageSpec(
        icon = Icons.Outlined.Inbox,
        titleRes = R.string.onboarding_capture_title,
        bodyRes = R.string.onboarding_capture_body,
    ),
    OnboardingPageSpec(
        icon = Icons.Outlined.CalendarMonth,
        titleRes = R.string.onboarding_plan_title,
        bodyRes = R.string.onboarding_plan_body,
    ),
    OnboardingPageSpec(
        icon = Icons.Outlined.Timer,
        titleRes = R.string.onboarding_start_title,
        bodyRes = R.string.onboarding_start_body,
    ),
)

@Composable
fun OnboardingScreen(modifier: Modifier = Modifier) {
    val container = rememberAppContainer()
    val viewModel: OnboardingViewModel = viewModel(
        factory = habitOSViewModelFactory(container) {
            OnboardingViewModel(settingsStore = it.settingsStore)
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ ->
        viewModel.markFinished(askedNotifications = true)
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                OnboardingEvent.RequestNotificationPermissionThenFinish -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.markFinished(askedNotifications = false)
                    }
                }
                OnboardingEvent.FinishImmediately -> {
                    viewModel.markFinished(askedNotifications = false)
                }
            }
        }
    }

    val finishFlow: () -> Unit = {
        val shouldAsk = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        viewModel.requestFinish(shouldAskNotifications = shouldAsk)
    }

    OnboardingScreenContent(
        uiState = uiState,
        onPageSettled = viewModel::onPageSettled,
        onFinish = finishFlow,
        modifier = modifier,
    )
}

@Composable
fun OnboardingScreenContent(
    uiState: OnboardingUiState,
    onPageSettled: (Int) -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(
        initialPage = uiState.currentPage,
        pageCount = { uiState.pageCount },
    )
    val coroutineScope = rememberCoroutineScope()
    val shouldAnimate = rememberShouldAnimate()
    val skipCd = stringResource(id = R.string.onboarding_skip_cd)

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect(onPageSettled)
    }

    Surface(
        color = HabitOSTheme.colors.background,
        modifier = modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = HabitOSSpacing.lg, vertical = HabitOSSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = onFinish,
                    enabled = !uiState.isCompleting,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .semantics { this.contentDescription = skipCd },
                ) {
                    Text(
                        text = stringResource(id = R.string.onboarding_skip),
                        style = MaterialTheme.typography.labelLarge,
                        color = HabitOSTheme.colors.onSurfaceVariant,
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) { pageIndex ->
                OnboardingPageContent(spec = ONBOARDING_PAGES[pageIndex])
            }

            OnboardingPageDots(
                pageCount = uiState.pageCount,
                currentPage = pagerState.currentPage,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.lg))

            val isLastPage = pagerState.currentPage >= uiState.pageCount - 1
            BigButton(
                text = stringResource(
                    id = if (isLastPage) R.string.onboarding_get_started else R.string.onboarding_next,
                ),
                enabled = !uiState.isCompleting,
                onClick = {
                    if (isLastPage) {
                        onFinish()
                    } else {
                        val target = (pagerState.currentPage + 1).coerceAtMost(uiState.pageCount - 1)
                        coroutineScope.launch {
                            if (shouldAnimate) {
                                pagerState.animateScrollToPage(target)
                            } else {
                                pagerState.scrollToPage(target)
                            }
                        }
                    }
                },
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.md))
        }
    }
}

@Composable
private fun OnboardingPageContent(spec: OnboardingPageSpec) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = HabitOSSpacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(HabitOSTheme.colors.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = spec.icon,
                contentDescription = null,
                tint = HabitOSTheme.colors.primary,
                modifier = Modifier.size(40.dp),
            )
        }
        Spacer(modifier = Modifier.height(HabitOSSpacing.xl))
        Text(
            text = stringResource(id = spec.titleRes),
            style = MaterialTheme.typography.headlineLarge,
            color = HabitOSTheme.colors.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.md))
        Text(
            text = stringResource(id = spec.bodyRes),
            style = MaterialTheme.typography.bodyLarge,
            color = HabitOSTheme.colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun OnboardingPageDots(
    pageCount: Int,
    currentPage: Int,
) {
    val stepCd = stringResource(
        id = R.string.onboarding_page_indicator_cd,
        currentPage + 1,
        pageCount,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { this.contentDescription = stepCd },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val selected = index == currentPage
            Box(
                modifier = Modifier
                    .size(if (selected) 10.dp else 8.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) HabitOSTheme.colors.primary else HabitOSTheme.colors.track,
                    ),
            )
            if (index < pageCount - 1) {
                Spacer(modifier = Modifier.width(HabitOSSpacing.sm))
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun OnboardingScreenPreview() {
    HabitOSTheme {
        OnboardingScreenContent(
            uiState = OnboardingUiState(currentPage = 0),
            onPageSettled = {},
            onFinish = {},
        )
    }
}
