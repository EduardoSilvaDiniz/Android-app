package com.local.framework.app.navigation

import android.util.Log
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.local.framework.app.view.screen.CameraScreen
import com.local.framework.app.view.screen.LoanCalculatorScreen
import com.local.framework.app.view.screen.MenuScreen
import com.local.framework.app.view.screen.NfceReceiptDetails
import com.local.framework.app.view.screen.NfceReceiptDetailsScreen
import com.local.framework.app.view.screen.NfceReceiptsScreen
import kotlinx.serialization.Serializable

@Serializable
internal data object Menu

@Serializable
internal data object Preview

@Serializable
internal data object NfceReceipts

@Serializable
internal data object LoanCalculator

fun NavGraphBuilder.cameraGraph(navController: NavController) {
  composable<Menu> {
    Log.i("CameraNavigation", "Navigating to MenuScreen")
    MenuScreen(
      onNavigateToPreview = { navController.navigate(Preview) },
      onNavigateToReceipts = { navController.navigate(NfceReceipts) },
      onNavigateToLoanCalculator = { navController.navigate(LoanCalculator) }
    )
  }

  composable<Preview> {
    Log.i("CameraNavigation", "Navigating to CameraScreen")
    CameraScreen(
      onBackScreen = { navController.navigateBackToMenu() }
    )
  }

  composable<NfceReceipts> {
    NfceReceiptsScreen(
      onBack = { navController.navigateBackToMenu() },
      onNavigateToReceipt = { id ->
        navController.navigate(NfceReceiptDetails(id))
      }
    )
  }

  composable<LoanCalculator> {
    LoanCalculatorScreen(onBack = { navController.navigateBackToMenu() })
  }

  composable<NfceReceiptDetails> { navBackStackEntry ->
    val id = navBackStackEntry.toRoute<NfceReceiptDetails>().id
    Log.i("CameraNavigation", "Navigating to NfceReceiptDetails")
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