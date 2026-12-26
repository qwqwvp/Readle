package com.readle.app.util

import kotlinx.coroutines.Dispatchers

/**
 * Application-level dispatchers for dependency injection.
 */
object AppDispatchers {
    val io = Dispatchers.IO
    val main = Dispatchers.Main
    val default = Dispatchers.Default
}
