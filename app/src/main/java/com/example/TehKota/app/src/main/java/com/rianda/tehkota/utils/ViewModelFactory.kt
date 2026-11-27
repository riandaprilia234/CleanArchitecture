package com.rianda.tehkota.utils

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.rianda.tehkota.data.local.database.AppDatabase
import com.rianda.tehkota.data.repository.OrderFlowRepository
import com.rianda.tehkota.ui.auth.AuthViewModel
import com.rianda.tehkota.ui.kasir.KasirViewModel
import com.rianda.tehkota.ui.owner.OwnerViewModel

class ViewModelFactory(
    private val repository: OrderFlowRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(repository) as T
            }
            modelClass.isAssignableFrom(KasirViewModel::class.java) -> {
                KasirViewModel(repository) as T
            }
            modelClass.isAssignableFrom(OwnerViewModel::class.java) -> {
                OwnerViewModel(repository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: ViewModelFactory? = null

        fun getInstance(context: Context): ViewModelFactory {
            return INSTANCE ?: synchronized(this) {
                val database = AppDatabase.getDatabase(context)
                val repository = OrderFlowRepository(database)
                val instance = ViewModelFactory(repository)
                INSTANCE = instance
                instance
            }
        }
    }
}
