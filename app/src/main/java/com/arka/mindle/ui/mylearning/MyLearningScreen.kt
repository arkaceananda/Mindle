package com.arka.mindle.ui.mylearning

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.arka.mindle.R
import com.arka.mindle.data.MockCourses
import com.arka.mindle.model.Course
import com.arka.mindle.ui.components.ProgressRing
import com.arka.mindle.ui.theme.LocalAppColors
import com.arka.mindle.ui.theme.NumM
import com.arka.mindle.ui.theme.Spacing

@Composable
fun MyLearningScreen(
    onCourseClick: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val app = LocalAppColors.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0 = In progress, 1 = Completed
    val inProgress = MockCourses.myLearningInProgress
    val completed = MockCourses.myLearningCompleted
    val activeCount = inProgress.size
    val completedCount = completed.size
    val streak = 5 // mock streak

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background),
    ) {
        // Header
        Column(
            modifier = Modifier.padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.lg),
        ) {
            Text(
                text = stringResource(R.string.my_learning_title),
                style = MaterialTheme.typography.displayMedium,
                color = scheme.onBackground,
            )
        }

        // Summary strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.screenHorizontal),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            SummaryBlock(label = "Aktif", value = "$activeCount", modifier = Modifier.weight(1f))
            SummaryBlock(label = "Selesai", value = "$completedCount", modifier = Modifier.weight(1f))
            SummaryBlock(label = "Streak", value = "$streak", modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(Spacing.lg))

        // Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.screenHorizontal),
        ) {
            TabText(
                text = "Sedang dipelajari",
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier.weight(1f),
            )
            TabText(
                text = "Selesai",
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier.weight(1f),
            )
        }
        HorizontalDivider(color = app.line, thickness = 1.dp)

        // Content
        val list = if (selectedTab == 0) inProgress else completed
        if (list.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Spacing.xl),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.empty_learning),
                    style = MaterialTheme.typography.bodyMedium,
                    color = app.textTertiary,
                )
            }
        } else {
            LazyColumn(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = Spacing.screenHorizontal,
                    vertical = Spacing.md,
                ),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                items(list, key = { it.id }) { course ->
                    MyLearningCard(course = course, onClick = { onCourseClick(course.id) })
                }
            }
        }
    }
}

@Composable
private fun SummaryBlock(label: String, value: String, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val app = LocalAppColors.current
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(scheme.surfaceVariant)
            .padding(Spacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = NumM,
            color = scheme.onSurface,
        )
        Spacer(Modifier.height(Spacing.xxs))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = app.textTertiary,
        )
    }
}

@Composable
private fun TabText(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val app = LocalAppColors.current
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = Spacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) scheme.onSurface else app.textTertiary,
        )
        Spacer(Modifier.height(Spacing.xs))
        Box(
            modifier = Modifier
                .height(2.dp)
                .width(24.dp)
                .clip(MaterialTheme.shapes.extraSmall)
                .background(if (selected) scheme.onSurface else androidx.compose.ui.graphics.Color.Transparent),
        )
    }
}

@Composable
private fun MyLearningCard(course: Course, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val app = LocalAppColors.current
    val progress = course.progressPercent ?: 0
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .border(1.dp, app.line, MaterialTheme.shapes.medium)
            .background(scheme.surface)
            .clickable(onClick = onClick)
            .padding(Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProgressRing(progress = progress, size = 40.dp)
        Spacer(Modifier.width(Spacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = course.title,
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onSurface,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(Spacing.xxs))
            Text(
                text = course.creatorName,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(Spacing.sm))
        Text(
            text = stringResource(R.string.cta_continue),
            style = MaterialTheme.typography.bodySmall,
            color = scheme.primary,
        )
    }
}
