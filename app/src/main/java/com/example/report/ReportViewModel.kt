package com.example.report

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ReportStage {
    IDLE, CAPTURING, ANALYZING, REVIEWING, SUBMITTING, SUCCESS
}

data class ReportUiState(
    val stage: ReportStage = ReportStage.IDLE,
    val selectedMediaUri: String? = null,
    val category: String = "Road Damage",
    val severity: String = "High",
    val assignedDepartment: String = "Municipal Roads",
    val priority: String = "Urgent",
    val title: String = "Severe Deep Pothole on Main Street",
    val description: String = "A deep, sharp-edged pothole has formed in the middle lane, forcing vehicles to swerve abruptly. It presents a high puncture and accident hazard.",
    val citizenSummary: String = "A high-severity pothole reported on Main Street has been identified and auto-routed to the Municipal Roads department for urgent repair."
)

class ReportViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    fun resetState() {
        _uiState.value = ReportUiState()
    }

    fun setStage(stage: ReportStage) {
        _uiState.update { it.copy(stage = stage) }
    }

    fun selectMedia(uri: String) {
        _uiState.update { 
            it.copy(
                selectedMediaUri = uri,
                stage = ReportStage.CAPTURING
            ) 
        }
    }

    fun startAnalysis() {
        _uiState.update { it.copy(stage = ReportStage.ANALYZING) }
    }

    fun completeAnalysis() {
        _uiState.update { 
            it.copy(
                stage = ReportStage.REVIEWING
                // Under Phase 5, real Gemini API fields will be inserted here
            ) 
        }
    }

    fun updateTitle(title: String) {
        _uiState.update { it.copy(title = title) }
    }

    fun updateDescription(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun updateCategory(category: String) {
        _uiState.update { it.copy(category = category) }
    }

    fun updateSeverity(severity: String) {
        _uiState.update { it.copy(severity = severity) }
    }

    fun updateAssignedDepartment(department: String) {
        _uiState.update { it.copy(assignedDepartment = department) }
    }

    fun updatePriority(priority: String) {
        _uiState.update { it.copy(priority = priority) }
    }

    fun updateCitizenSummary(summary: String) {
        _uiState.update { it.copy(citizenSummary = summary) }
    }

    fun submitReport() {
        _uiState.update { it.copy(stage = ReportStage.SUCCESS) }
    }
}
