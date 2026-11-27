package com.example.MyNotes.domain

/**
 * Interface generic callback untuk operasi data asynchronous
 * Sesuai dengan UML Diagram: DataCallback<T>
 */
interface DataCallback<T> {
    fun onSuccess(data: T)
    fun onError(message: String)
}
