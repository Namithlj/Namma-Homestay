package com.example.nammahomestay.data.repository

import android.content.Context
import android.net.Uri
import com.example.nammahomestay.data.model.Booking
import com.example.nammahomestay.data.model.Homestay
import com.example.nammahomestay.data.model.User
import com.example.nammahomestay.data.remote.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class HomestayRepository {

    private val auth = SupabaseClient.client.auth
    private val db = SupabaseClient.client.postgrest
    private val supabaseStorage = SupabaseClient.client.storage

    suspend fun uploadImages(context: Context, uris: List<Uri>): List<String> = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val uploadJobs = uris.map { uri ->
            async {
                val fileName = "homestay_${System.currentTimeMillis()}_${UUID.randomUUID()}.jpg"
                val inputStream = appContext.contentResolver.openInputStream(uri)
                    ?: throw Exception("Could not open input stream for URI: $uri")
                
                val bytes = inputStream.use { it.readBytes() }
                if (bytes.isEmpty()) throw Exception("Image is empty")

                val bucket = supabaseStorage.from("homestay-images")
                try {
                    bucket.upload(fileName, bytes) {
                        upsert = true
                    }
                    bucket.publicUrl(fileName)
                } catch (e: Exception) {
                    throw Exception("Supabase upload error: ${e.message}")
                }
            }
        }
        uploadJobs.awaitAll()
    }

    fun register(
        user: User,
        password: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = auth.signUpWith(Email) {
                    this.email = user.email
                    this.password = password
                }
                
                val userId = auth.currentUserOrNull()?.id ?: ""
                if (userId.isNotEmpty()) {
                    val profile = user.copy(uid = userId)
                    db.from("profiles").insert(profile)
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
                        io.github.jan.supabase.postgrest.query.filter.PostgrestFilterBuilder::eq.invoke(this, "id", id)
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
                val newHome = homestay.copy(
                    id = UUID.randomUUID().toString(),
                    ownerId = userId
                )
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
                val newBooking = booking.copy(
                    id = UUID.randomUUID().toString(),
                    userId = userId
                )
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

    suspend fun getUserProfile(userId: String): User? = withContext(Dispatchers.IO) {
        try {
            db.from("profiles").select {
                filter {
                    io.github.jan.supabase.postgrest.query.filter.PostgrestFilterBuilder::eq.invoke(this, "uid", userId)
                }
            }.decodeSingleOrNull<User>()
        } catch (e: Exception) {
            null
        }
    }

    fun getHomestaysByOwnerId(ownerId: String, onSuccess: (List<Homestay>) -> Unit, onFailure: (String) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val homestays = db.from("homestays").select {
                    filter {
                        io.github.jan.supabase.postgrest.query.filter.PostgrestFilterBuilder::eq.invoke(this, "ownerid", ownerId)
                    }
                }.decodeList<Homestay>()
                withContext(Dispatchers.Main) {
                    onSuccess(homestays)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onFailure(e.message ?: "Error fetching your homestays")
                }
            }
        }
    }

    fun getCurrentUser() = auth.currentUserOrNull()?.let {
        User(
            uid = it.id,
            email = it.email ?: ""
        )
    }
}
