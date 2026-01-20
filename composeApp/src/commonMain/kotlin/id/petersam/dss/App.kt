package id.petersam.dss

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import id.petersam.dss.saw.InputAlternativeScreen
import id.petersam.dss.saw.InputCriteriaScreen
import id.petersam.dss.saw.MainScreen
import id.petersam.dss.saw.MainViewModel

@Composable
fun App() {
    MaterialTheme {
        val navController = rememberNavController()
        val mainViewModel = viewModel<MainViewModel>()

        NavHost(
            navController = navController,
            startDestination = AppRoute.Main.route,
        ) {
            composable(AppRoute.Main.route) {
                MainScreen(
                    mainViewModel = mainViewModel,
                    onEditCriteria = { navController.navigateTo(AppRoute.Criteria) },
                    onEditAlternative = { navController.navigateTo(AppRoute.Alternative) },
                )
            }

            composable(AppRoute.Criteria.route) {
                InputCriteriaScreen(
                    mainViewModel = mainViewModel,
                    onBack = { navController.navigateUp() },
                )
            }

            composable(AppRoute.Alternative.route) {
                InputAlternativeScreen(
                    mainViewModel = mainViewModel,
                    onBack = { navController.navigateUp() }
                )
            }
        }
    }
}