package com.example.androidpractice.profile

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.webkit.URLUtil
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidpractice.AppModule
import com.example.androidpractice.data.model.UserProfile
import com.example.androidpractice.domain.usecase.GetProfileUseCase
import com.example.androidpractice.domain.usecase.SaveProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val profile: UserProfile = UserProfile(),
    val isLoading: Boolean = true,
    val downloadMessage: String? = null
)

class ProfileViewModel : ViewModel() {

    private val getProfileUseCase = GetProfileUseCase(AppModule.profileRepository)
    private val saveProfileUseCase = SaveProfileUseCase(AppModule.profileRepository)

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    // Храним ID текущей загрузки
    private var currentDownloadId: Long = -1L

    init {
        viewModelScope.launch {
            getProfileUseCase().collect { profile ->
                _uiState.value = _uiState.value.copy(
                    profile = profile,
                    isLoading = false
                )
            }
        }
    }

    fun saveProfile(profile: UserProfile, onDone: () -> Unit) {
        viewModelScope.launch {
            saveProfileUseCase(profile)
            onDone()
        }
    }

    fun clearDownloadMessage() {
        _uiState.value = _uiState.value.copy(downloadMessage = null)
    }

    fun downloadResume(context: Context, onDownloadComplete: (() -> Unit)? = null) {
        val url = _uiState.value.profile.resumeUrl.trim()
        if (url.isEmpty() || !URLUtil.isValidUrl(url)) {
            _uiState.value = _uiState.value.copy(downloadMessage = "Некорректная ссылка")
            return
        }

        // Запускаем загрузку и сохраняем ID
        currentDownloadId = enqueueResumeDownload(context, url)
        _uiState.value = _uiState.value.copy(downloadMessage = "Скачивание...")
    }

    private fun enqueueResumeDownload(context: Context, url: String): Long {
        val fileName = URLUtil.guessFileName(url, null, "application/pdf")

        val request = DownloadManager.Request(Uri.parse(url)).apply {
            setTitle("Резюме")
            setDescription("Загрузка резюме...")
            setMimeType("application/pdf")
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
        }

        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        return dm.enqueue(request)
    }

    fun onDownloadComplete(context: Context, downloadId: Long) {
        if (downloadId != currentDownloadId) return

        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

        val cursor = dm.query(DownloadManager.Query().setFilterById(downloadId))
        val status = if (cursor.moveToFirst()) {
            cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
        } else null
        cursor.close()

        if (status != DownloadManager.STATUS_SUCCESSFUL) {
            _uiState.value = _uiState.value.copy(downloadMessage = "Ошибка скачивания")
            return
        }

        val uri = dm.getUriForDownloadedFile(downloadId) ?: return
        val mime = dm.getMimeTypeForDownloadedFile(downloadId) ?: "application/pdf"

        val openIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(openIntent)
            _uiState.value = _uiState.value.copy(downloadMessage = "Файл открыт")
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(downloadMessage = "Файл сохранён в папке Загрузки")
        }
    }
}