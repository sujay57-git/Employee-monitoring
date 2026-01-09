package com.firstapp.emptracker.data.model

import java.util.Date

enum class TaskStatus { PENDING, IN_PROGRESS, COMPLETED }
enum class ReportStatus { PENDING, REVIEWED }
enum class LeaveStatus { PENDING, APPROVED, REJECTED }
enum class AttendanceStatus { PRESENT, LATE, ABSENT }

data class Employee(
    val id: String,
    val name: String,
    val department: String,
    val kpiScore: Int,
    val taskCompletion: Int = 0,
    val attendanceRate: Int = 0,
    val avatarUrl: String? = null
)

data class Task(
    val id: String,
    val employeeId: String,
    val description: String,
    val dueDate: Date,
    val status: TaskStatus
)

data class Report(
    val id: String,
    val employeeName: String,
    val title: String,
    val content: String,
    val status: ReportStatus,
    val feedback: String? = null
)

data class LeaveRequest(
    val id: String,
    val employeeName: String,
    val type: String, // Sick, Vacation, Personal
    val dates: String,
    val reason: String,
    val status: LeaveStatus
)

data class AttendanceRecord(
    val id: String,
    val employeeName: String,
    val date: Date,
    val checkIn: Date,
    val checkOut: Date? = null,
    val status: AttendanceStatus
)

data class KPI(
    val employeeId: String,
    val score: Int,
    val taskCompletion: Int = 0,
    val attendanceRate: Int = 0
)
