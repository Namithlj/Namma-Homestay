package com.example.nammahomestay.screens.home

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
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
                title = { Text("Homestay Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (homestay != null) {
            val h = homestay!!
            // Determine images list
            val allImages = if (h.imageUrls.isNotEmpty()) h.imageUrls else if (h.imageUrl.isNotEmpty()) listOf(h.imageUrl) else emptyList()
            val pagerState = rememberPagerState(pageCount = { allImages.size.coerceAtLeast(1) })

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
            ) {
                // Image Carousel using HorizontalPager
                Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
                    if (allImages.isNotEmpty()) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            AsyncImage(
                                model = allImages[page],
                                contentDescription = "Image $page",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        
                        // Page Indicator
                        if (allImages.size > 1) {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(16.dp),
                                color = Color.Black.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "${pagerState.currentPage + 1} / ${allImages.size}",
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    } else {
                        // Fallback image
                        AsyncImage(
                            model = "https://via.placeholder.com/800x600?text=No+Images+Available",
                            contentDescription = "No image",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = h.title, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                Text(text = h.location, fontSize = 16.sp, color = Color.Gray)
                            }
                        }
                        Text(
                            text = "₹${h.price}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                    // Owner Section
                    Text(text = "Hosted By", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(50.dp),
                                shape = RoundedCornerShape(25.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            ) {
                                Icon(
                                    Icons.Default.Person, 
                                    contentDescription = null, 
                                    modifier = Modifier.padding(10.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text(text = h.ownerName.ifEmpty { "Host" }, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                if (h.contactNo.isNotEmpty()) {
                                    Text(text = "Verified Contact", fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                            Spacer(Modifier.weight(1f))
                            if (h.contactNo.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${h.contactNo}"))
                                        context.startActivity(intent)
                                    },
                                    colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White)
                                ) {
                                    Icon(Icons.Default.Call, contentDescription = "Call")
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(text = "About this stay", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = h.description.ifEmpty { "No description available for this homestay." }, 
                        fontSize = 15.sp, 
                        lineHeight = 22.sp,
                        modifier = Modifier.padding(top = 8.dp),
                        color = Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(text = "Facilities", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.padding(top = 8.dp)) {
                        SuggestionChip(onClick = { }, label = { Text("Max ${h.guestLimit} Guests") })
                        Spacer(Modifier.width(8.dp))
                        SuggestionChip(onClick = { }, label = { Text("Free WiFi") })
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(text = "Location on Map", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .padding(top = 8.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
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

                    Spacer(modifier = Modifier.height(40.dp))

                    Button(
                        onClick = { navController.navigate("booking/${h.id}") },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Reserve Stay", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Oops! Details not found.", fontWeight = FontWeight.Bold)
                    TextButton(onClick = { navController.popBackStack() }) {
                        Text("Go Back")
                    }
                }
            }
        }
    }
}
