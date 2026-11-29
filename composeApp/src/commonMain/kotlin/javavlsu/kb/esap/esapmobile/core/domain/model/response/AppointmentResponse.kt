package javavlsu.kb.esap.esapmobile.core.domain.model.response

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class AppointmentResponse(
    val id: Long,
    val date: String,
    val startAppointments: String,
    val endAppointments: String,
    val doctor: DoctorResponse? = null,
    val patient: PatientResponse? = null,
    val status: AppointmentStatus
) {
    fun getDateTime(): LocalDateTime {
        return LocalDateTime.parse("${date}T$startAppointments")
    }
}