package com.example.nammahomestay.screens.owner

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.nammahomestay.data.model.Homestay
import com.example.nammahomestay.data.model.User
import com.example.nammahomestay.data.repository.HomestayRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHomestayScreen(navController: NavController) {
    val repo = HomestayRepository()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentUser = repo.getCurrentUser()
    var ownerProfile by remember { mutableStateOf<User?>(null) }

    LaunchedEffect(currentUser) {
        currentUser?.let {
            ownerProfile = repo.getUserProfile(it.uid)
        }
    }

    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var guestLimit by remember { mutableStateOf("") }
    var contactNo by remember { mutableStateOf("") }
    var selectedImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var isUploading by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 6)
    ) { uris ->
        selectedImageUris = uris
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("List Your Homestay") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(text = "Property Photos (5-6 recommended)", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            
            // Multiple Image Picker
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                onClick = { 
                    if (!isUploading) {
                        launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                },
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                if (selectedImageUris.isNotEmpty()) {
                    LazyRow(modifier = Modifier.fillMaxSize()) {
                        items(selectedImageUris) { uri ->
                            Image(
                                painter = rememberAsyncImagePainter(uri),
                                contentDescription = null,
                                modifier = Modifier
                                    .width(200.dp)
                                    .fillMaxHeight(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Tap to select images")
                            Text("Selected: ${selectedImageUris.size}", fontSize = 12.sp, color = androidx.compose.ui.graphics.Color.Gray)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("City/Location") }, modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price per night (₹)") }, modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = guestLimit, onValueChange = { guestLimit = it }, label = { Text("Guest Capacity") }, modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = contactNo, onValueChange = { contactNo = it }, label = { Text("Contact Number") }, modifier = Modifier.fillMaxWidth(), shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("About your Homestay") }, modifier = Modifier.fillMaxWidth(), minLines = 4, shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp))

            Spacer(modifier = Modifier.height(32.dp))

            if (isUploading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(8.dp))
                        Text("Uploading images and listing your home...")
                    }
                }
            } else {
                Button(
                    onClick = {
                        if (title.isNotEmpty() && location.isNotEmpty() && price.isNotEmpty() && selectedImageUris.isNotEmpty()) {
                            isUploading = true
                            scope.launch {
                                try {
                                    val urls = repo.uploadImages(context, selectedImageUris)
                                    val newHome = Homestay(
                                        title = title,
                                        location = location,
                                        price = price,
                                        description = description,
                                        guestLimit = guestLimit,
                                        contactNo = contactNo,
                                        ownerName = ownerProfile?.name ?: "Host",
                                        imageUrls = urls
                                    )
                                    repo.addHomestay(newHome, {
                                        isUploading = false
                                        Toast.makeText(context, "Homestay Listed Successfully!", Toast.LENGTH_SHORT).show()
                                        navController.navigate("home") {
                                            popUpTo("role_selection")
                                        }
                                    }, {
                                        isUploading = false
                                        Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                                    })
                                } catch (e: Exception) {
                                    isUploading = false
                                    Toast.makeText(context, "Upload failed: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } else {
                            Toast.makeText(context, "Please fill required fields and select images", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                ) {
                    Text("List My Home", fontSize = 18.sp)
                }
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}
