package com.example.nammahomestay.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nammahomestay.data.model.Homestay
import com.example.nammahomestay.data.repository.HomestayRepository
import com.example.nammahomestay.screens.home.HomestayCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController) {
    val repo = HomestayRepository()
    val user = repo.getCurrentUser()
    var userProfile by remember { mutableStateOf<com.example.nammahomestay.data.model.User?>(null) }
    var myHomestays by remember { mutableStateOf<List<Homestay>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(user) {
        user?.let {
            userProfile = repo.getUserProfile(it.uid)
            repo.getHomestaysByOwnerId(it.uid, { list ->
                myHomestays = list
                isLoading = false
            }, {
                isLoading = false
            })
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = null,
                    modifier = Modifier.size(100.dp),
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(text = userProfile?.name ?: user?.email ?: "Guest", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                if (userProfile != null) {
                    Text(text = user?.email ?: "", fontSize = 14.sp, color = androidx.compose.ui.graphics.Color.Gray)
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        repo.logout()
                        navController.navigate("login") {
                            popUpTo(0)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                ) {
                    Text("Logout")
                }

                Spacer(modifier = Modifier.height(40.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "My Homestay Listings",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (isLoading) {
                item {
                    CircularProgressIndicator(modifier = Modifier.padding(24.dp))
                }
            } else if (myHomestays.isEmpty()) {
                item {
                    Text(text = "You haven't listed any homestays yet.", color = androidx.compose.ui.graphics.Color.Gray)
                }
            } else {
                items(myHomestays) { homestay ->
                    HomestayCard(homestay = homestay) {
                        navController.navigate("details/${homestay.id}")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}
