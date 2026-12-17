package com.enzatech.habitos.ui.routines

import android.content.res.Configuration
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.enzatech.habitos.R
import com.enzatech.habitos.ui.navigation.TabPlaceholderContent
import com.enzatech.habitos.ui.theme.HabitOSTheme

@Composable
fun RoutinesScreen(modifier: Modifier = Modifier) {
    TabPlaceholderContent(
        icon = Icons.Outlined.Repeat,
        title = stringResource(id = R.string.nav_routines),
        subtitle = stringResource(id = R.string.placeholder_routines_subtitle),
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoutinesScreenPreview() {
    HabitOSTheme {
        Surface(color = HabitOSTheme.colors.background) {
            RoutinesScreen()
        }
    }
}
