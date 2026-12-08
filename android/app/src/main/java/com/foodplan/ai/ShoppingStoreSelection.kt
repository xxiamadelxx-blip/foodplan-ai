package com.foodplan.ai

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.foodplan.domain.GroceryStoreChoices

@Composable
internal fun ShoppingStoreSelection(
    selectedStores: Set<String>,
    maxStoreVisits: Int,
    priceEntryStore: String,
    onToggleStore: (String) -> Unit,
    onMaxStoreVisits: (Int) -> Unit,
    onPriceEntryStore: (String) -> Unit
) {
    Text("Магазин", style = MaterialTheme.typography.titleMedium)
    Text("Где обычно покупаете?", style = MaterialTheme.typography.bodySmall)
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        GroceryStoreChoices.stores.forEachIndexed { index, name ->
            FilterChip(selected = name in selectedStores,
                onClick = { onToggleStore(name) },
                modifier = Modifier.testTag("home-store-choice-$index"),
                label = { Text(name) })
        }
    }
    Text("Сколько магазинов готовы посетить за одну закупку?",
        style = MaterialTheme.typography.titleSmall)
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        (1..selectedStores.size.coerceAtLeast(1)).forEach { count ->
            val selected = maxStoreVisits == count
            OutlinedButton(
                onClick = { onMaxStoreVisits(count) },
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.surface,
                    contentColor = if (selected) MaterialTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.testTag("home-max-store-visits-$count"),
            ) { Text("$count") }
        }
    }
    Text("Выбрано ${selectedStores.size} магазинов · максимум $maxStoreVisits за одну закупку",
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.testTag("home-store-visit-summary"))
    if (selectedStores.size > 1) {
        Text("Магазин для ввода личных цен и показа каталога:",
            style = MaterialTheme.typography.bodySmall)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            selectedStores.sorted().forEach { name ->
                FilterChip(selected = priceEntryStore == name,
                    onClick = { onPriceEntryStore(name) },
                    modifier = Modifier.testTag("home-price-entry-store-$name"),
                    label = { Text(name) })
            }
        }
    }
}
