package com.foodplan.ai

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.foodplan.domain.ModeledWeeklyCostRange

@Composable
internal fun ModeledWeeklyCostSummary(
    range: ModeledWeeklyCostRange,
    testTag: String
) {
    Text(
        modeledWeeklyCostSummaryText(range),
        modifier = Modifier.testTag(testTag),
        style = MaterialTheme.typography.bodySmall
    )
}
