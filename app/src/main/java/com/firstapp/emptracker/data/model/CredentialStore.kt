package com.firstapp.emptracker.data.model

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Credentials(val email: String, val password: String, val user: User)

object CredentialStore {
    private val _users = MutableStateFlow<List<Credentials>>(emptyList())
    val users = _users.asStateFlow()

    fun addUser(credentials: Credentials) {
        _users.value = _users.value + credentials
    }

    fun findUser(email: String, password: String): User? {
        return _users.value.find { it.email == email && it.password == password }?.user
    }
}
