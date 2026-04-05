package com.example.space4rent.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.space4rent.model.Space

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RenterDashboardScreen(
    spaces: List<Space>,
    onSpaceClick: (Space) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Find a Space") })
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(spaces) { space ->
                SpaceListItem(space, onClick = { onSpaceClick(space) })
            }
        }
    }
}

@Composable
fun SpaceListItem(space: Space, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = space.title, style = MaterialTheme.typography.titleLarge)
            Text(text = "${space.type.name} - ${space.address}", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$${space.pricePerHour}/hour",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
