package com.enzatech.habitos.ui.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.R
import com.enzatech.habitos.domain.RoutineTemplateSpec
import com.enzatech.habitos.domain.RoutineTemplates
import com.enzatech.habitos.ui.components.BigButton
import com.enzatech.habitos.ui.components.HabitOSCard
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme

@Composable
fun RoutineEmptyTemplatesState(
    onSelectTemplate: (RoutineTemplateSpec) -> Unit,
    onCreateCustom: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(vertical = HabitOSSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(HabitOSTheme.colors.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Repeat,
                contentDescription = null,
                tint = HabitOSTheme.colors.primary,
                modifier = Modifier.size(32.dp),
            )
        }
        Spacer(modifier = Modifier.height(HabitOSSpacing.md))
        Text(
            text = stringResource(id = R.string.routines_empty_headline),
            style = MaterialTheme.typography.titleLarge,
            color = HabitOSTheme.colors.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
        Text(
            text = stringResource(id = R.string.routines_empty_body),
            style = MaterialTheme.typography.bodyLarge,
            color = HabitOSTheme.colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.lg))
        TemplateOptionCard(
            title = stringResource(id = R.string.routines_template_morning),
            description = stringResource(id = R.string.routines_template_morning_desc),
            onClick = { onSelectTemplate(RoutineTemplates.morning) },
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        TemplateOptionCard(
            title = stringResource(id = R.string.routines_template_night),
            description = stringResource(id = R.string.routines_template_night_desc),
            onClick = { onSelectTemplate(RoutineTemplates.night) },
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.xl))
        BigButton(
            text = stringResource(id = R.string.routines_new_button),
            onClick = onCreateCustom,
        )
    }
}

@Composable
private fun TemplateOptionCard(
    title: String,
    description: String,
    onClick: () -> Unit,
) {
    HabitOSCard(
        onClick = onClick,
        contentDescription = stringResource(id = R.string.routines_template_use, title),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(HabitOSSpacing.xs)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = HabitOSTheme.colors.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = HabitOSTheme.colors.onSurfaceVariant,
            )
        }
    }
}
