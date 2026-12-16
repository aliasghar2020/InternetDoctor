package com.ali.internetdoctor.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ali.internetdoctor.data.ModemPreferences
import com.ali.internetdoctor.diagnosis.DiagnosisResult
import com.ali.internetdoctor.diagnosis.ProblemAnalyzer
import com.ali.internetdoctor.network.NetworkInfoProvider
import com.ali.internetdoctor.network.SpeedTester
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UiState(
    val networkType: String = "—",
    val deviceIp: String = "",
    val gatewayIp: String = "",
    val hasInternet: Boolean = false,
    val isChecking: Boolean = false,
    val progressMessage: String = "",
    val pingMs: Long = -1,
    val downloadMbps: Double = 0.0,
    val uploadMbps: Double = 0.0,
    val diagnosis: DiagnosisResult? = null,
    val modemIp: String = "",
    val modemUsername: String = "admin",
    val modemPassword: String = ""
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val networkInfoProvider = NetworkInfoProvider(application)
    private val speedTester = SpeedTester()
    private val problemAnalyzer = ProblemAnalyzer()
    private val modemPrefs = ModemPreferences(application)

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        refreshNetworkInfo()
        loadModemSettings()
    }

    fun refreshNetworkInfo() {
        val info = networkInfoProvider.getNetworkInfo()
        _uiState.update {
            it.copy(
                networkType = info.networkType,
                deviceIp = info.deviceIp,
                gatewayIp = info.gatewayIp,
                hasInternet = info.hasInternet
            )
        }
    }

    private fun loadModemSettings() {
        viewModelScope.launch {
            modemPrefs.modemIp.collect { ip ->
                _uiState.update { it.copy(modemIp = ip) }
            }
        }
        viewModelScope.launch {
            modemPrefs.modemUsername.collect { user ->
                _uiState.update { it.copy(modemUsername = user) }
            }
        }
        viewModelScope.launch {
            modemPrefs.modemPassword.collect { pass ->
                _uiState.update { it.copy(modemPassword = pass) }
            }
        }
    }

    fun saveModemSettings(ip: String, username: String, password: String) {
        viewModelScope.launch {
            modemPrefs.save(ip, username, password)
            _uiState.update {
                it.copy(modemIp = ip, modemUsername = username, modemPassword = password)
            }
        }
    }

    fun startFullCheck() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isChecking = true, progressMessage = "در حال بررسی شبکه...", diagnosis = null)
            }

            refreshNetworkInfo()
            val current = _uiState.value

            val speedResult = speedTester.runTest { message ->
                _uiState.update { it.copy(progressMessage = message) }
            }

            val diagnosis = problemAnalyzer.analyze(
                hasInternet = current.hasInternet,
                networkType = current.networkType,
                pingMs = speedResult.pingMs,
                downloadMbps = speedResult.downloadMbps,
                gatewayIp = current.gatewayIp
            )

            _uiState.update {
                it.copy(
                    isChecking = false,
                    progressMessage = "",
                    pingMs = speedResult.pingMs,
                    downloadMbps = speedResult.downloadMbps,
                    uploadMbps = speedResult.uploadMbps,
                    diagnosis = diagnosis
                )
            }
        }
    }
}
