package javavlsu.kb.esap.esapmobile.core.data

import javavlsu.kb.esap.esapmobile.presentation.data.CalendarUiModel
import javavlsu.kb.esap.esapmobile.presentation.util.CalendarDataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.time.Clock

class CalendarViewModel(
    private val dataSource: CalendarDataSource,
): BaseViewModel() {

    private val today: LocalDate
        get() = Clock.System.todayIn(TimeZone.currentSystemDefault())

    val calendarData = MutableStateFlow<CalendarUiModel?>(null)

    init {
        updateCalendarData()
    }

    fun selectDate(date: LocalDate) {
        val updatedData = calendarData.value?.copy(
            selectedDate = toItemUiModel(date, true),
            visibleDates = calendarData.value?.visibleDates?.map {
                it.copy(
                    isSelected = it.date == date
                )
            } ?: emptyList()
        )
        calendarData.value = updatedData!!
    }

    fun navigateToPreviousWeek() {
        val newStartDate = calendarData.value?.startDate?.date?.minus(7, DateTimeUnit.DAY)
        updateCalendarData(newStartDate)
    }

    fun navigateToNextWeek() {
        val newStartDate = calendarData.value?.endDate?.date?.plus(1, DateTimeUnit.DAY)
        updateCalendarData(newStartDate)
    }

    private fun updateCalendarData(startDate: LocalDate? = null) {
        val lastSelectedDate = calendarData.value?.selectedDate?.date ?: today
        val newStartDate = startDate ?: lastSelectedDate
        val data = dataSource.getData(startDate = newStartDate, lastSelectedDate = lastSelectedDate)
        calendarData.value = data
    }

    private fun toItemUiModel(date: LocalDate, isSelectedDate: Boolean) = CalendarUiModel.Date(
        isSelected = isSelectedDate,
        isToday = date == today,
        date = date
    )
}
