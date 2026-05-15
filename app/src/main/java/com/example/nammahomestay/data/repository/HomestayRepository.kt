package com.example.nammahomestay.data.repository

import android.content.Context
import android.net.Uri
import com.example.nammahomestay.data.model.Booking
import com.example.nammahomestay.data.model.Homestay
import com.example.nammahomestay.data.remote.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.filter.FilterBuilder
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomestayRepository {

    private val auth = SupabaseClient.client.auth
    private val db = SupabaseClient.client.postgrest
    private val supabaseStorage = SupabaseClient.client.storage

    fun uploadImage(context: Context, uri: Uri, onSuccess: (String) -> Unit, onFailure: (String) -> Unit) {
        val fileName = "homestay_${System.currentTimeMillis()}.jpg"
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes() ?: throw Exception("Could not read image")
                inputStream.close()

                val bucket = supabaseStorage.from("homestay-images")
                bucket.upload(fileName, bytes) {
                    upsert = true
                }
                
                val url = bucket.publicUrl(fileName)
                
                withContext(Dispatchers.Main) {
                    onSuccess(url)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onFailure(e.message ?: "Upload failed")
                }
            }
        }
    }

    fun register(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                auth.signUpWith(Email) {
                    this.email = email
                    this.password = password
                }
                withContext(Dispatchers.Main) {
                    onSuccess()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onFailure(e.message ?: "Registration failed")
                }
            }
        }
    }

    fun login(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                auth.signInWith(Email) {
                    this.email = email
                    this.password = password
                }
                withContext(Dispatchers.Main) {
                    onSuccess()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onFailure(e.message ?: "Login failed")
                }
            }
        }
    }

    fun getHomestays(onSuccess: (List<Homestay>) -> Unit, onFailure: (String) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val homestays = db.from("homestays").select().decodeList<Homestay>()
                withContext(Dispatchers.Main) {
                    onSuccess(homestays)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onFailure(e.message ?: "Error fetching homestays")
                }
            }
        }
    }

    fun getHomestayById(id: String, onSuccess: (Homestay?) -> Unit, onFailure: (String) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val homestay = db.from("homestays").select {
                    filter {
                        eq("id", id)
                    }
                }.decodeSingleOrNull<Homestay>()
                withContext(Dispatchers.Main) {
                    onSuccess(homestay)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onFailure(e.message ?: "Error fetching homestay")
                }
            }
        }
    }

    fun addHomestay(homestay: Homestay, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val userId = auth.currentUserOrNull()?.id ?: ""
                val newHome = homestay.copy(ownerId = userId)
                db.from("homestays").insert(newHome)
                withContext(Dispatchers.Main) {
                    onSuccess()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onFailure(e.message ?: "Error adding homestay")
                }
            }
        }
    }

    fun bookHomestay(booking: Booking, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val userId = auth.currentUserOrNull()?.id ?: ""
                val newBooking = booking.copy(userId = userId)
                db.from("bookings").insert(newBooking)
                withContext(Dispatchers.Main) {
                    onSuccess()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onFailure(e.message ?: "Error booking homestay")
                }
            }
        }
    }

    fun logout() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                auth.signOut()
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    fun getCurrentUser() = auth.currentUserOrNull()?.let {
        com.example.nammahomestay.data.model.User(
            uid = it.id,
            email = it.email ?: ""
        )
    }
}