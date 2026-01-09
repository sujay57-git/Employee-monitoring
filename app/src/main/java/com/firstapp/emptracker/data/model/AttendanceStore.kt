package com.firstapp.emptracker.data.model

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object AttendanceStore {
    private val _attendanceRecords = MutableStateFlow<List<AttendanceRecord>>(emptyList())
    val attendanceRecords = _attendanceRecords.asStateFlow()

    fun addAttendanceRecord(record: AttendanceRecord) {
        _attendanceRecords.value = _attendanceRecords.value + record
    }

    fun updateAttendanceRecord(updatedRecord: AttendanceRecord) {
        _attendanceRecords.value = _attendanceRecords.value.map {
            if (it.id == updatedRecord.id) updatedRecord else it
        }
    }

    fun getAttendanceForEmployee(employeeId: String): List<AttendanceRecord> {
        return _attendanceRecords.value.filter { it.employeeName == employeeId }
    }
}
