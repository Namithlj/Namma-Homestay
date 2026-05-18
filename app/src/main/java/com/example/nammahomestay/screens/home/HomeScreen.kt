package com.example.nammahomestay.screens.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.nammahomestay.data.model.Homestay
import com.example.nammahomestay.data.repository.HomestayRepository
import com.example.nammahomestay.ui.theme.NammaHomestayTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val repo = HomestayRepository()
    var homestays by remember { mutableStateOf(listOf<Homestay>()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        repo.getHomestays({
            if (it.isEmpty()) {
                homestays = getDemoData()
            } else {
                homestays = it
            }
            isLoading = false
        }, {
            homestays = getDemoData()
            isLoading = false
        })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Namma HomeStay", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { navController.navigate("profile") }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profile")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                contentPadding = paddingValues,
                modifier = Modifier.fillMaxSize().padding(16.dp)
            ) {
                items(homestays) { homestay ->
                    HomestayCard(homestay) {
                        navController.navigate("details/${homestay.id}")
                    }
                }
            }
        }
    }
}

@Composable
fun HomestayCard(homestay: Homestay, onClick: () -> Unit) {
    // Determine which image URL to show
    val displayImageUrl = homestay.imageUrls.firstOrNull() ?: homestay.imageUrl

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column {
            AsyncImage(
                model = displayImageUrl.ifEmpty { "https://via.placeholder.com/800x400?text=Homestay" },
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = homestay.title, style = MaterialTheme.typography.titleLarge)
                Text(text = homestay.location, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "₹${homestay.price} / night",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

fun getDemoData() = listOf(
    Homestay(id = "1", title = "Coorg Nature Stay", location = "Madikeri", price = "2500", imageUrls = listOf("https://images.unsplash.com/photo-1566073771259-6a8506099945?w=800")),
    Homestay(id = "2", title = "Chikmagalur Coffee Estate", location = "Chikmagalur", price = "3000", imageUrls = listOf("https://images.unsplash.com/photo-1542314831-068cd1dbfeeb?w=800")),
    Homestay(id = "3", title = "Gokarna Beach Shack", location = "Gokarna", price = "1800", imageUrls = listOf("https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?w=800"))
)

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    NammaHomestayTheme {
        HomeScreenContent(homestays = getDemoData())
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(homestays: List<Homestay>) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Namma HomeStay", fontWeight = FontWeight.Bold) })
        }
    ) { padding ->
        LazyColumn(contentPadding = padding, modifier = Modifier.padding(16.dp)) {
            items(homestays) { homestay ->
                HomestayCard(homestay) {}
            }
        }
    }
}