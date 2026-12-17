package com.enzatech.habitos.ui.plan

import android.content.res.Configuration
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.enzatech.habitos.R
import com.enzatech.habitos.ui.navigation.TabPlaceholderContent
import com.enzatech.habitos.ui.theme.HabitOSTheme

@Composable
fun PlanScreen(modifier: Modifier = Modifier) {
    TabPlaceholderContent(
        icon = Icons.Outlined.DateRange,
        title = stringResource(id = R.string.nav_plan),
        subtitle = stringResource(id = R.string.placeholder_plan_subtitle),
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PlanScreenPreview() {
    HabitOSTheme {
        Surface(color = HabitOSTheme.colors.background) {
            PlanScreen()
        }
    }
}
