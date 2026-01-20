package id.petersam.dss

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform