package com.example.nammahomestay.screens.booking

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nammahomestay.data.model.Booking
import com.example.nammahomestay.data.repository.HomestayRepository
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(navController: NavController, homestayId: String) {
    val repo = HomestayRepository()
    val context = LocalContext.current
    var date by remember { mutableStateOf("") }
    val currentUser = repo.getCurrentUser()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Confirm Booking") },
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
        ) {
            Text(text = "When would you like to stay?", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            
            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text("Date (e.g. 25th May)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(30.dp))

            Button(
                onClick = {
                    if (date.isNotEmpty()) {
                        val booking = Booking(
                            homeId = homestayId,
                            username = currentUser?.email ?: "Guest",
                            bookingDate = date
                        )
                        repo.bookHomestay(booking, {
                            Toast.makeText(context, "Booking Successful!", Toast.LENGTH_LONG).show()
                            navController.navigate("home") {
                                popUpTo("home") { inclusive = true }
                            }
                        }, {
                            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                        })
                    } else {
                        Toast.makeText(context, "Please enter a date", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Confirm & Pay")
            }
        }
    }
}