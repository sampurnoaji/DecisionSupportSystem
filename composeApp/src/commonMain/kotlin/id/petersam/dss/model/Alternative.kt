package id.petersam.dss.model

data class Alternative(
    val id: Int,
    val name: String,
    val values: Map<String, String>,
)
