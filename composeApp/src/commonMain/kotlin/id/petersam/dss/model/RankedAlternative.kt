package id.petersam.dss.model

data class RankedAlternative(
    val alternative: Alternative,
    val score: Double,
    val rank: Int = 0
)
