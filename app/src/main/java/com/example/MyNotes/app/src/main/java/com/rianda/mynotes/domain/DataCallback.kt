package com.rianda.mynotes.domain

interface DataCallback<T> {
    fun onSuccess(data: T)
    fun onError(message: String)
}