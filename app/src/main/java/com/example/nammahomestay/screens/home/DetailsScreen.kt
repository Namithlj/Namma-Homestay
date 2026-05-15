package com.example.nammahomestay.screens.home

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.nammahomestay.data.model.Homestay
import com.example.nammahomestay.data.repository.HomestayRepository
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(navController: NavController, homestayId: String) {
    val repo = HomestayRepository()
    val context = LocalContext.current
    var homestay by remember { mutableStateOf<Homestay?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(homestayId) {
        repo.getHomestayById(homestayId, {
            homestay = it
            isLoading = false
        }, {
            isLoading = false
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
        })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (homestay != null) {
            val h = homestay!!

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
            ) {
                AsyncImage(
                    model = h.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentScale = ContentScale.Crop
                )

                Column(modifier = Modifier.padding(20.dp)) {
                    Text(text = h.title, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(text = h.location, fontSize = 16.sp, color = MaterialTheme.colorScheme.secondary)
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(text = "About this stay", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = h.description, fontSize = 15.sp, modifier = Modifier.padding(top = 8.dp))

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(text = "Location on Map", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Box(modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .padding(top = 8.dp)) {
                        AndroidView(
                            factory = { ctx ->
                                MapView(ctx).apply {
                                    setMultiTouchControls(true)
                                    controller.setZoom(15.0)
                                    val startPoint = GeoPoint(h.latitude, h.longitude)
                                    controller.setCenter(startPoint)
                                    
                                    val marker = Marker(this)
                                    marker.position = startPoint
                                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                    marker.title = h.title
                                    overlays.add(marker)
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "₹${h.price} / night", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text(text = "Up to ${h.guestLimit} guests", fontSize = 14.sp)
                            }
                            Button(onClick = { navController.navigate("booking/${h.id}") }) {
                                Text("Book Now")
                            }
                        }
                    }
                }
            }
        }
    }
}