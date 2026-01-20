package id.petersam.dss

import androidx.navigation.NavController
import kotlin.math.round

fun NavController.navigateTo(route: AppRoute) {
    navigate(route.route)
}

fun String.toFloat(): Float {
    return try {
        this.toFloat()
    } catch (_: NumberFormatException) {
        0f
    }
}

fun Double.roundTo3(): String {
    val rounded = round(this * 1000) / 1000
    return rounded.toString()
}
