package com.example.androidpractice.feature.profile.profile

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.os.Environment
import android.webkit.URLUtil
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.core.net.toUri
import com.example.androidpractice.feature.profile.data.model.UserProfile
import com.example.androidpractice.feature.profile.domain.usecase.GetProfileUseCase
import com.example.androidpractice.feature.profile.domain.usecase.SaveProfileUseCase
import com.example.androidpractice.profile.ProfileReminderScheduler

data class ProfileUiState(
    val profile: UserProfile = UserProfile(),
    val isLoading: Boolean = true,
    val downloadMessage: String? = null
)

class ProfileViewModel(
    private val getProfileUseCase: GetProfileUseCase,
    private val saveProfileUseCase: SaveProfileUseCase,
    private val reminderScheduler: ProfileReminderScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private var currentDownloadId: Long = -1L

    init {
        viewModelScope.launch {
            getProfileUseCase().collect { profile ->
                _uiState.value = _uiState.value.copy(profile = profile, isLoading = false)
            }
        }
    }

    // Сохраняет профиль и планирует уведомление если время заполнено
    fun saveProfile(context: Context, profile: UserProfile, onDone: () -> Unit) {
        viewModelScope.launch {
            saveProfileUseCase(profile)

            // Планируем уведомление если время задано и валидно
            if (profile.classTime.isNotEmpty() && isValidTime(profile.classTime)) {
                val (hour, minute) = profile.classTime.split(":").map { it.toInt() }
                reminderScheduler.schedule(context, hour, minute, profile.name)
            } else {
                reminderScheduler.cancel(context)
            }

            onDone()
        }
    }

    fun clearDownloadMessage() {
        _uiState.value = _uiState.value.copy(downloadMessage = null)
    }

    fun downloadResume(context: Context) {
        val url = _uiState.value.profile.resumeUrl.trim()
        if (url.isEmpty() || !URLUtil.isValidUrl(url)) {
            _uiState.value = _uiState.value.copy(downloadMessage = "Некорректная ссылка")
            return
        }
        currentDownloadId = enqueueResumeDownload(context, url)
        _uiState.value = _uiState.value.copy(downloadMessage = "Скачивание...")
    }

    private fun enqueueResumeDownload(context: Context, url: String): Long {
        val fileName = URLUtil.guessFileName(url, null, "application/pdf")
        val request = DownloadManager.Request(url.toUri()).apply {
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

        try {
            context.startActivity(Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mime)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(downloadMessage = "Файл сохранён в Загрузки")
        }
    }

    companion object {
        fun isValidTime(time: String): Boolean {
            return time.matches(Regex("^([01]?\\d|2[0-3]):([0-5]\\d)$"))
        }
    }
}