package com.hardware.scanner.app.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.hardware.scanner.app.view.screen.CameraScreen
import com.hardware.scanner.app.view.screen.MenuScreen
import com.hardware.scanner.app.view.screen.MotherboardSpecs
import com.hardware.scanner.app.view.screen.MotherboardSpecsScreen
import com.hardware.scanner.app.view.screen.NfceReceiptDetails
import com.hardware.scanner.app.view.screen.NfceReceiptDetailsScreen
import com.hardware.scanner.app.view.screen.toRoute
import kotlinx.serialization.Serializable

@Serializable
internal data object Menu

@Serializable
internal data object Preview

fun NavGraphBuilder.cameraGraph(navController: NavController) {
  composable<Menu> {
    MenuScreen(
      onNavigateToPreview = { navController.navigate(Preview) },
      onNavigateToReceipt = { accessKey ->
        navController.navigate(NfceReceiptDetails(accessKey))
      }
    )
  }

  composable<Preview> {
    CameraScreen(
      onBackScreen = { navController.navigateBackToMenu() }
    )
  }

  composable<NfceReceiptDetails> {
    NfceReceiptDetailsScreen(onBackScreen = { navController.navigateBackToMenu() })
  }

  composable<MotherboardSpecs> {
    MotherboardSpecsScreen(onBackScreen = { navController.navigateBackToMenu() })
  }
}

private fun NavController.navigateBackToMenu() {
  if (!popBackStack()) {
    navigate(Menu) {
      launchSingleTop = true
    }
  }
}