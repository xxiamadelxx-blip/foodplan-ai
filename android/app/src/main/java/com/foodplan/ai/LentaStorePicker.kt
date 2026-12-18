package com.foodplan.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun LentaStorePicker(
    city: String,
    selectedStore: SelectedLentaStore?,
    onSelected: (SelectedLentaStore, (Boolean) -> Unit) -> Unit
) {
    val scope = rememberCoroutineScope()
    var query by remember(city) { mutableStateOf("") }
    var stores by remember(city) { mutableStateOf(emptyList<LentaStoreDirectoryEntry>()) }
    var status by remember(city) { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        Text("Конкретный магазин Ленты", style = MaterialTheme.typography.titleSmall)
        Text("Выберите точку из каталога Ленты, чтобы цены и остатки относились к этому адресу. Домашний адрес не нужен.",
            style = MaterialTheme.typography.bodySmall)
        if (selectedStore != null && selectedStore.city.equals(city.trim(), true)) {
            Text("Выбран: ${selectedStore.address}",
                modifier = Modifier.testTag("lenta-selected-store"),
                style = MaterialTheme.typography.bodyMedium)
        } else {
            Text("Для Ленты сначала выберите конкретную точку в этом городе.",
                modifier = Modifier.testTag("lenta-store-required"),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall)
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it.take(100) },
            label = { Text("Улица или адрес магазина (не домашний адрес)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("lenta-store-query")
        )
        Button(
            enabled = !loading && city.trim().length >= 2,
            onClick = {
                loading = true
                status = "Ищем магазины в каталоге Ленты…"
                stores = emptyList()
                scope.launch {
                    val result = runCatching {
                        withContext(Dispatchers.IO) {
                            LentaMcpPublicCatalogAdapter().listStores(city, query)
                        }
                    }.getOrDefault(emptyList())
                    stores = result
                    status = if (result.isEmpty()) "Подходящих магазинов не найдено. Проверьте город или улицу." else
                        "Выберите точку из найденных ${result.size}."
                    loading = false
                }
            },
            modifier = Modifier.fillMaxWidth().testTag("lenta-store-search")
        ) { Text(if (loading) "Ищем…" else "Найти магазины Ленты") }
        if (status.isNotBlank()) Text(status, style = MaterialTheme.typography.bodySmall)
        if (stores.isNotEmpty()) {
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 260.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(stores, key = { it.code }) { store ->
                    Button(
                        enabled = !loading,
                        onClick = {
                            loading = true
                            status = "Проверяем выбранную точку…"
                            scope.launch {
                                val resolved = runCatching {
                                    withContext(Dispatchers.IO) {
                                        LentaMcpPublicCatalogAdapter().resolveStore(store)
                                    }
                                }.getOrNull()
                                if (resolved == null) {
                                    status = "Не удалось однозначно связать адрес с каталогом магазина. Выберите другую точку."
                                } else {
                                    onSelected(resolved) { saved ->
                                        status = if (saved) {
                                            stores = emptyList()
                                            "Точка Ленты сохранена. Цены будут загружаться для неё."
                                        } else "Не удалось сохранить выбранную точку. Повторите попытку."
                                    }
                                }
                                loading = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("lenta-store-${store.code}")
                    ) { Text("${store.address} · ${store.type}") }
                }
            }
        }
    }
}
