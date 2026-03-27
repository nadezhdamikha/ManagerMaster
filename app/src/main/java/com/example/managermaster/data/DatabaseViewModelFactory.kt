package com.example.managermaster.data


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.managermaster.data.repository.ManagerRepository

class DatabaseViewModelFactory(private val repository: ManagerRepository) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DatabaseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DatabaseViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
