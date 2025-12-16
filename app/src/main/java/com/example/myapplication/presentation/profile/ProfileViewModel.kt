package com.example.myapplication.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.UserProfile
import com.example.myapplication.data.repository.SignInRepository
import com.example.myapplication.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileState(
    val userProfile: UserProfile? = null,
    val isLoading: Boolean = false,
    val isUploading: Boolean = false,
    val errorMessage: String? = null
)

class ProfileViewModel(
    private val userRepository: UserRepository = UserRepository(),
    private val signInRepository: SignInRepository = SignInRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileState())
    val uiState: StateFlow<ProfileState> = _uiState.asStateFlow()

    init {
        loadUserProfile()
    }

    fun loadUserProfile() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            val user = userRepository.getCurrentUser()
            android.util.Log.d("ProfileViewModel", "Loaded user profile: $user")
            android.util.Log.d("ProfileViewModel", "Profile picture URL: ${user?.profilePictureUrl}")
            _uiState.value = _uiState.value.copy(
                userProfile = user,
                isLoading = false
            )
        }
    }

    fun signOut(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            signInRepository.signOut().fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    onSuccess()
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal logout"
                    )
                }
            )
        }
    }
    
    /**
     * Fix corrupted user metadata - call this ONCE from UI
     */
    fun fixUserMetadata(onComplete: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            userRepository.fixUserMetadata().fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    onComplete(true, "Metadata berhasil diperbaiki. Silakan coba upload lagi.")
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message
                    )
                    onComplete(false, error.message ?: "Gagal fix metadata")
                }
            )
        }
    }

    /**
     * Upload profile picture directly from file picker
     * No local storage - display from database URL after upload
     */
    fun uploadProfilePicture(file: java.io.File, onSuccess: () -> Unit) {
        android.util.Log.d("PROFILE_UPLOAD", "=== UPLOAD FUNCTION CALLED ===")
        
        viewModelScope.launch {
            android.util.Log.d("PROFILE_UPLOAD", "File: ${file.absolutePath}")
            
            if (!file.exists()) {
                android.util.Log.e("PROFILE_UPLOAD", "FILE NOT EXISTS")
                _uiState.value = _uiState.value.copy(
                    isUploading = false,
                    errorMessage = "File tidak ditemukan"
                )
                return@launch
            }

            _uiState.value = _uiState.value.copy(isUploading = true, errorMessage = null)

            // Upload ke Supabase Storage
            userRepository.uploadProfilePicture(file).fold(
                onSuccess = { url ->
                    android.util.Log.d("PROFILE_UPLOAD", "✓ Upload success: $url")
                    
                    // Update metadata di auth.users
                    viewModelScope.launch {
                        userRepository.updateProfilePicture(url).fold(
                            onSuccess = {
                                android.util.Log.d("PROFILE_UPLOAD", "✓ Metadata updated")
                                
                                // Reload user profile dari database
                                loadUserProfile()
                                
                                _uiState.value = _uiState.value.copy(
                                    isUploading = false,
                                    errorMessage = null
                                )
                                
                                onSuccess()
                            },
                            onFailure = { error ->
                                android.util.Log.e("PROFILE_UPLOAD", "❌ Metadata update failed: ${error.message}")
                                _uiState.value = _uiState.value.copy(
                                    isUploading = false,
                                    errorMessage = "Upload berhasil tapi gagal update profil: ${error.message}"
                                )
                            }
                        )
                    }
                },
                onFailure = { error ->
                    android.util.Log.e("PROFILE_UPLOAD", "❌ Upload failed: ${error.message}")
                    _uiState.value = _uiState.value.copy(
                        isUploading = false,
                        errorMessage = error.message ?: "Gagal mengupload foto profil"
                    )
                }
            )
        }
    }
}



