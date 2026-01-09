package com.firstapp.emptracker.data.model

import com.firstapp.emptracker.data.model.Report
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object ReportStore {
    private val _reports = MutableStateFlow<List<Report>>(emptyList())
    val reports = _reports.asStateFlow()

    fun addReport(report: Report) {
        _reports.value = _reports.value + report
    }

    fun updateReport(report: Report) {
        val index = _reports.value.indexOfFirst { it.id == report.id }
        if (index != -1) {
            _reports.value = _reports.value.toMutableList().apply {
                this[index] = report
            }
        }
    }
}
