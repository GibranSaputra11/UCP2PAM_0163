package com.example.myapplication.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.repositori.AplikasiTernakKU
import com.example.myapplication.uicontroller.route.DestinasiDetail
import com.example.myapplication.uicontroller.route.DestinasiEdit
import com.example.myapplication.uicontroller.route.DestinasiEntry
import com.example.myapplication.uicontroller.route.DestinasiHome
import com.example.myapplication.uicontroller.route.DestinasiLogin
import com.example.myapplication.uicontroller.route.DestinasiRegister
import com.example.myapplication.view.DetailHewanScreen
import com.example.myapplication.view.EditHewanScreen
import com.example.myapplication.view.EntryHewanScreen
import com.example.myapplication.view.HomeScreen
import com.example.myapplication.view.LoginScreen
import com.example.myapplication.view.RegisterScreen

@Composable
fun TernakKUApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as AplikasiTernakKU
    val startDestination = remember {
        if (app.container.tokenManager.isLoggedIn()) {
            DestinasiHome.route
        } else {
            DestinasiLogin.route
        }
    }

    HostNavigasi(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    )
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                navigateToRegister = {
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }

        composable(DestinasiRegister.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                navigateBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(DestinasiHome.route) {
            HomeScreen(
                navigateToItemEntry = {
                    navController.navigate(DestinasiEntry.route)
                },
                navigateToItemDetail = { hewanId ->
                    navController.navigate("${DestinasiDetail.route}/$hewanId")
                },
                onLogout = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(DestinasiHome.route) { inclusive = true }
                    }
                }
            )
        }

        composable(DestinasiEntry.route) {
            EntryHewanScreen(
                navigateBack = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiHome.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            DetailHewanScreen(
                navigateToEditItem = { hewanId ->
                    navController.navigate("${DestinasiEdit.route}/$hewanId")
                },
                navigateBack = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiHome.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            EditHewanScreen(
                navigateBack = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiHome.route) { inclusive = true }
                    }
                },
                onNavigateUp = { navController.navigateUp() }
            )
        }
    }
}