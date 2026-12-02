package org.nexusosint.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                var kind by remember { mutableStateOf(InvestigationType.DOMAIN) }
                var query by remember { mutableStateOf("") }
                var result by remember { mutableStateOf("Выберите тип проверки и введите значение. Запросы отправляются только выбранным публичным источникам.") }
                var busy by remember { mutableStateOf(false) }
                Scaffold(topBar = { TopAppBar(title = { Text("NEXUS OSINT") }) }) { pad ->
                    Column(Modifier.padding(pad).padding(16.dp).fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Единая панель публичной разведки", style = MaterialTheme.typography.titleMedium)
                        Text("MVP · локальная обработка · без скрытого отслеживания", style = MaterialTheme.typography.bodySmall)
                        InvestigationType.entries.forEach { type ->
                            FilterChip(selected = kind == type, onClick = { kind = type }, label = { Text(type.label) })
                        }
                        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), label = { Text(kind.hint) }, singleLine = true)
                        Button(onClick = {
                            busy = true
                            result = "Выполняется запрос…"
                            lifecycleScope.launch {
                                result = runCatching { PublicLookup.run(kind, query) }.getOrElse { "Ошибка: ${it.message ?: "не удалось выполнить запрос"}" }
                                busy = false
                            }
                        }, enabled = query.isNotBlank() && !busy, modifier = Modifier.fillMaxWidth()) { Text(if (busy) "Проверка…" else "Запустить проверку") }
                        HorizontalDivider()
                        Text("Результат", style = MaterialTheme.typography.titleMedium)
                        SelectionContainer { Text(result) }
                        Text("Важно: результаты являются подсказками из открытых источников, а не подтверждением личности или местоположения.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
