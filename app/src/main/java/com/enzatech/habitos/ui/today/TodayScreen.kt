package com.enzatech.habitos.ui.today

import android.content.res.Configuration
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.enzatech.habitos.R
import com.enzatech.habitos.ui.navigation.TabPlaceholderContent
import com.enzatech.habitos.ui.theme.HabitOSTheme

@Composable
fun TodayScreen(modifier: Modifier = Modifier) {
    TabPlaceholderContent(
        icon = Icons.Outlined.Today,
        title = stringResource(id = R.string.nav_today),
        subtitle = stringResource(id = R.string.placeholder_today_subtitle),
        isTodayHeadline = true,
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TodayScreenPreview() {
    HabitOSTheme {
        Surface(color = HabitOSTheme.colors.background) {
            TodayScreen()
        }
    }
}
