package com.example.mvvm.domain

/**
 * Generic callback interface for async data operations.
 */
interface DataCallback<T> {
    fun onSuccess(data: T)
    fun onError(message: String)
}
