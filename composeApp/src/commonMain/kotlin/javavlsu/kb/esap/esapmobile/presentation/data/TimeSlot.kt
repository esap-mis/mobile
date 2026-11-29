package javavlsu.kb.esap.esapmobile.presentation.data

import javavlsu.kb.esap.esapmobile.core.domain.model.response.AppointmentResponse
import javavlsu.kb.esap.esapmobile.core.domain.model.response.ScheduleResponse
import kotlinx.datetime.LocalTime

private const val SLOT_DURATION_MINUTES = 30

data class TimeSlot(
    val startTime: LocalTime,
    val endTime: LocalTime
)

private fun LocalTime.toTotalMinutes(): Int = hour * 60 + minute

private fun Int.toLocalTime(): LocalTime = LocalTime(hour = this / 60, minute = this % 60)

fun calculateAvailableTimeSlots(
    doctorSchedules: List<ScheduleResponse>,
    doctorAppointments: List<AppointmentResponse>
): List<TimeSlot> {
    val timeSlots = mutableListOf<TimeSlot>()

    for (schedule in doctorSchedules) {
        val startMinutes = LocalTime.parse(schedule.startDoctorAppointment).toTotalMinutes()
        val endMinutes = LocalTime.parse(schedule.endDoctorAppointment).toTotalMinutes()

        var currentMinutes = startMinutes
        while (currentMinutes + SLOT_DURATION_MINUTES <= endMinutes) {
            val timeSlot = TimeSlot(
                startTime = currentMinutes.toLocalTime(),
                endTime = (currentMinutes + SLOT_DURATION_MINUTES).toLocalTime()
            )
            currentMinutes += SLOT_DURATION_MINUTES

            if (!isTimeSlotBooked(timeSlot, doctorAppointments)) {
                timeSlots.add(timeSlot)
            }
        }
    }

    return timeSlots
}

fun isTimeSlotBooked(timeSlot: TimeSlot, doctorAppointments: List<AppointmentResponse>): Boolean {
    val slotStart = timeSlot.startTime.toTotalMinutes()
    val slotEnd = timeSlot.endTime.toTotalMinutes()

    return doctorAppointments.any { appointment ->
        val appointmentStart = LocalTime.parse(appointment.startAppointments).toTotalMinutes()
        val appointmentEnd = LocalTime.parse(appointment.endAppointments).toTotalMinutes()
        appointmentStart < slotEnd && appointmentEnd > slotStart
    }
}