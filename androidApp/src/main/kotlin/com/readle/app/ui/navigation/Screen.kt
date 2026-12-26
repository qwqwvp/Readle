package com.readle.app.ui.navigation

sealed class Screen(val route: String) {
    object Library : Screen("library")
    object Reader : Screen("reader/{bookId}") {
        fun createRoute(bookId: String) = "reader/$bookId"
        fun bookId(route: String): String = route.split("/").last()
    }
    object Import : Screen("import")
    object Settings : Screen("settings")
    object Details : Screen("details/{bookId}") {
        fun createRoute(bookId: String) = "details/$bookId"
        fun bookId(route: String): String = route.split("/").last()
    }
}
