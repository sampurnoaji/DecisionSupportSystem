package id.petersam.dss.model

data class Criteria(
    val id: Int,
    val name: String,
    val type: CriteriaType?,
    val weight: String = "1",
)
