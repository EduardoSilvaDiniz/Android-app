package com.hardware.scanner.app.navigation

import android.util.Log
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.hardware.scanner.app.view.screen.CameraScreen
import com.hardware.scanner.app.view.screen.MenuScreen
import com.hardware.scanner.app.view.screen.NfceReceiptDetails
import com.hardware.scanner.app.view.screen.NfceReceiptDetailsScreen
import kotlinx.serialization.Serializable

@Serializable
internal data object Menu

@Serializable
internal data object Preview

@Serializable
internal data object NfceReceiptDetails {
  var accessKey: Long = 0L
}

fun NavGraphBuilder.cameraGraph(navController: NavController) {
  composable<Menu> {
    Log.i("CameraNavigation", "Navigating to MenuScreen")
    MenuScreen(
      onNavigateToPreview = { navController.navigate(Preview) },
      onNavigateToReceipt = { id ->
        navController.navigate(NfceReceiptDetails(id))
      }
    )
  }

  composable<Preview> {
    Log.i("CameraNavigation", "Navigating to CameraScreen")
    CameraScreen(
      onBackScreen = { navController.navigateBackToMenu() }
    )
  }

  composable<NfceReceiptDetails> { navBackStackEntry ->
    val id = navBackStackEntry.toRoute<NfceReceiptDetails>().id
    Log.i("CameraNavigation", "Navigating to NfceReceiptDetails with id: $id")
    NfceReceiptDetailsScreen(id, onBackScreen = { navController.navigateBackToMenu() })
  }
}

private fun NavController.navigateBackToMenu() {
  Log.i("CameraNavigation", "Navigating back to MenuScreen")
  if (!popBackStack()) {
    navigate(Menu) {
      launchSingleTop = true
    }
  }
}