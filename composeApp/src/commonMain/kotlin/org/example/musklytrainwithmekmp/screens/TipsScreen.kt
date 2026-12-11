package org.example.musklytrainwithmekmp.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.musklytrainwithmekmp.TipsViewModel

@Composable
fun TipsScreen(viewModel: TipsViewModel) {
    val categories by viewModel.categoriesWithTips.collectAsState()
    val expanded by viewModel.expandedIndex.collectAsState()
    Scaffold(containerColor = MaterialTheme.colorScheme.secondaryContainer) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Tips and Advice", style = MaterialTheme.typography.headlineMedium)
            categories.forEach { (category, tips) ->
                Text(category, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                tips.forEachIndexed { index, tip ->
                    val key = "$category-$index"
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(tip.short, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                                IconButton(onClick = { viewModel.toggleExpanded(key) }) {
                                    Icon(Icons.Default.Add, contentDescription = if (expanded == key) "Collapse tip" else "Expand tip")
                                }
                            }
                            if (expanded == key) {
                                Spacer(Modifier.height(4.dp))
                                Text(tip.details, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
