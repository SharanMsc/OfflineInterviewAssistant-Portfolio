package com.nixelapps.offlineinterviewassistant.ui.study

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SearchBar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.SectionEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflineSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    activeSearchResults: List<SectionEntity>,
    onResultClick: (SectionEntity) -> Unit
) {
    SearchBar(
        query = query,
        onQueryChange = onQueryChange,
        onSearch = { /* IME action dismisses soft keyboard */ },
        active = query.isNotEmpty(),
        onActiveChange = {},
        placeholder = { Text("Search active study notes...") },
        modifier = Modifier.fillMaxWidth()
    ) {
        if (activeSearchResults.isEmpty()) {
            Text(
                text = "No matching content found for '$query'",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            LazyColumn(modifier = Modifier.padding(16.dp)) {
                items(activeSearchResults) { section ->
                    OutlinedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clickable { onResultClick(section) },
                        shape = MaterialTheme.shapes.large // DEC-007
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(section.headingTitle, style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = section.contentBody.take(120) + "...",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
