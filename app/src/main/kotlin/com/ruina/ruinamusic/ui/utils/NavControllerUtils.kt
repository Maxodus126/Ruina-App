// NavControllerUtils.kt

package com.ruina.ruinamusic.ui.utils

import androidx.navigation.NavController
import com.ruina.ruinamusic.ui.screens.Screens

fun NavController.backToMain() {
    val mainRoutes = Screens.MainScreens.map { it.route }

    while (previousBackStackEntry != null &&
        currentBackStackEntry?.destination?.route !in mainRoutes
    ) {
        popBackStack()
    }
}
