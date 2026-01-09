package com.firstapp.emptracker.data.model

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object LeaveStore {
    private val _leaveRequests = MutableStateFlow<List<LeaveRequest>>(emptyList())
    val leaveRequests = _leaveRequests.asStateFlow()

    fun addLeaveRequest(leaveRequest: LeaveRequest) {
        _leaveRequests.value = _leaveRequests.value + leaveRequest
    }

    fun updateLeaveRequest(leaveRequest: LeaveRequest) {
        val index = _leaveRequests.value.indexOfFirst { it.id == leaveRequest.id }
        if (index != -1) {
            _leaveRequests.value = _leaveRequests.value.toMutableList().apply {
                this[index] = leaveRequest
            }
        }
    }
}
