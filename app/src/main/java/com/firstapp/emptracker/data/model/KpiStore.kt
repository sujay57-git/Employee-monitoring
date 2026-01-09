package com.firstapp.emptracker.data.model

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object KpiStore {
    private val _kpis = MutableStateFlow<List<KPI>>(emptyList())
    val kpis = _kpis.asStateFlow()

    fun addKpi(kpi: KPI) {
        val currentList = _kpis.value.toMutableList()
        val index = currentList.indexOfFirst { it.employeeId == kpi.employeeId }
        if (index != -1) {
            currentList[index] = kpi
        } else {
            currentList.add(kpi)
        }
        _kpis.value = currentList
    }

    fun getKpiForEmployee(employeeId: String): KPI? {
        return _kpis.value.find { it.employeeId == employeeId }
    }
}
