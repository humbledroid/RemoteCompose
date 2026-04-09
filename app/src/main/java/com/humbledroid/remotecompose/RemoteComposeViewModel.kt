package com.humbledroid.remotecompose

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.humbledroid.remotecompose.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RemoteComposeViewModel : ViewModel() {

    data class UiState(
        val isLoading: Boolean = false,
        val bytes: ByteArray? = null,
        val error: String? = null,
    ) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is UiState) return false
            return isLoading == other.isLoading &&
                (bytes == null && other.bytes == null || bytes != null && other.bytes != null && bytes.contentEquals(other.bytes)) &&
                error == other.error
        }

        override fun hashCode(): Int {
            var result = isLoading.hashCode()
            result = 31 * result + (bytes?.contentHashCode() ?: 0)
            result = 31 * result + (error?.hashCode() ?: 0)
            return result
        }
    }

    private val _uiState = MutableStateFlow(UiState(isLoading = true))
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        fetchDocument()
    }

    fun refresh() {
        fetchDocument()
    }

    fun onButtonClicked() {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    RetrofitClient.api.increment()
                }
                fetchDocument()
            } catch (e: Exception) {
                _uiState.value = UiState(error = e.message ?: "Unknown error")
            }
        }
    }

    private fun fetchDocument() {
        _uiState.value = UiState(isLoading = true)
        viewModelScope.launch {
            try {
                val bytes = withContext(Dispatchers.IO) {
                    RetrofitClient.api.getDocument().bytes()
                }
                _uiState.value = UiState(bytes = bytes)
            } catch (e: Exception) {
                _uiState.value = UiState(error = e.message ?: "Unknown error")
            }
        }
    }
}
