package com.lmproduce.lmfamilycontrol.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lmproduce.lmfamilycontrol.data.FamilyViewModel
import com.lmproduce.lmfamilycontrol.ui.screens.ActivityScreen
import com.lmproduce.lmfamilycontrol.ui.screens.AppsScreen
import com.lmproduce.lmfamilycontrol.ui.screens.CameraConsentScreen
import com.lmproduce.lmfamilycontrol.ui.screens.CameraRequestScreen
import com.lmproduce.lmfamilycontrol.ui.screens.DevicesScreen
import com.lmproduce.lmfamilycontrol.ui.screens.GuardianHomeScreen
import com.lmproduce.lmfamilycontrol.ui.screens.LimitationsScreen
import com.lmproduce.lmfamilycontrol.ui.screens.LoginScreen
import com.lmproduce.lmfamilycontrol.ui.screens.PairingScreen
import com.lmproduce.lmfamilycontrol.ui.screens.RoleScreen
import com.lmproduce.lmfamilycontrol.ui.screens.RulesScreen
import com.lmproduce.lmfamilycontrol.ui.screens.SettingsScreen
import com.lmproduce.lmfamilycontrol.ui.screens.SupervisedHomeScreen
import com.lmproduce.lmfamilycontrol.ui.screens.WelcomeScreen

/** Rutas de navegación de LM Control Familiar. */
object Routes {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val ROLE = "role"
    const val PAIRING_GUARDIAN = "pairing_guardian"
    const val PAIRING_SUPERVISED = "pairing_supervised"
    const val GUARDIAN_HOME = "guardian_home"
    const val DEVICES = "devices"
    const val APPS = "apps"
    const val RULES = "rules"
    const val CAMERA_REQUEST = "camera_request"
    const val ACTIVITY = "activity"
    const val SUPERVISED_HOME = "supervised_home"
    const val CAMERA_CONSENT = "camera_consent"
    const val SETTINGS = "settings"
    const val LIMITATIONS = "limitations"
}

@Composable
fun AppNav(navController: NavHostController = rememberNavController()) {
    val familyViewModel: FamilyViewModel = viewModel()
    val currentUser by familyViewModel.user.collectAsState()

    NavHost(navController = navController, startDestination = Routes.WELCOME) {

        composable(Routes.WELCOME) {
            WelcomeScreen(
                onContinue = {
                    // Con sesión guardada se salta directo a elegir/seguir el rol.
                    if (currentUser != null) {
                        navController.navigate(Routes.ROLE)
                    } else {
                        navController.navigate(Routes.LOGIN)
                    }
                }
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = familyViewModel,
                onSignedIn = { navController.navigate(Routes.ROLE) },
                onExploreDemo = { navController.navigate(Routes.ROLE) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.ROLE) {
            RoleScreen(
                onGuardian = {
                    familyViewModel.setRole("padre")
                    navController.navigate(Routes.GUARDIAN_HOME)
                },
                onSupervised = {
                    familyViewModel.setRole("supervisado")
                    navController.navigate(Routes.SUPERVISED_HOME)
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.PAIRING_GUARDIAN) {
            PairingScreen(
                viewModel = familyViewModel,
                isGuardian = true,
                onDone = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.PAIRING_SUPERVISED) {
            PairingScreen(
                viewModel = familyViewModel,
                isGuardian = false,
                onDone = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.GUARDIAN_HOME) {
            GuardianHomeScreen(
                viewModel = familyViewModel,
                onPairing = { navController.navigate(Routes.PAIRING_GUARDIAN) },
                onDevices = { navController.navigate(Routes.DEVICES) },
                onApps = { navController.navigate(Routes.APPS) },
                onRules = { navController.navigate(Routes.RULES) },
                onCameraRequest = { navController.navigate(Routes.CAMERA_REQUEST) },
                onActivity = { navController.navigate(Routes.ACTIVITY) },
                onSettings = { navController.navigate(Routes.SETTINGS) },
                onLimitations = { navController.navigate(Routes.LIMITATIONS) }
            )
        }
        composable(Routes.DEVICES) {
            DevicesScreen(
                viewModel = familyViewModel,
                onBack = { navController.popBackStack() },
                onPairing = { navController.navigate(Routes.PAIRING_GUARDIAN) }
            )
        }
        composable(Routes.APPS) {
            AppsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.RULES) {
            RulesScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.CAMERA_REQUEST) {
            CameraRequestScreen(
                viewModel = familyViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.ACTIVITY) {
            ActivityScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SUPERVISED_HOME) {
            SupervisedHomeScreen(
                viewModel = familyViewModel,
                onPairing = { navController.navigate(Routes.PAIRING_SUPERVISED) },
                onCameraDemo = { navController.navigate(Routes.CAMERA_CONSENT) },
                onLimitations = { navController.navigate(Routes.LIMITATIONS) },
                onSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(Routes.CAMERA_CONSENT) {
            CameraConsentScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                viewModel = familyViewModel,
                onBack = { navController.popBackStack() },
                onLimitations = { navController.navigate(Routes.LIMITATIONS) },
                onSignedOut = {
                    navController.navigate(Routes.WELCOME) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.LIMITATIONS) {
            LimitationsScreen(onBack = { navController.popBackStack() })
        }
    }
}
