package id.petersam.dss

sealed class AppRoute(val route: String) {
    data object Main : AppRoute("main")
    data object Criteria : AppRoute("criteria")
    data object Alternative : AppRoute("alternative")
}
