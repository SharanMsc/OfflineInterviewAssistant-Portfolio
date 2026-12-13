package com.nixelapps.offlineinterviewassistant.ui.navigation

sealed class Screen(val route: String, val title: String) {
    object Home : Screen("home", "Home")
    object Study : Screen("study", "Study")
    object Practice : Screen("practice", "Practice")
    object Progress : Screen("progress", "Progress")
    object Settings : Screen("settings", "Settings")
    object TopicDetail : Screen("topic_detail/{documentId}", "Topic Detail") {
        fun createRoute(documentId: Long) = "topic_detail/$documentId"
    }
}
