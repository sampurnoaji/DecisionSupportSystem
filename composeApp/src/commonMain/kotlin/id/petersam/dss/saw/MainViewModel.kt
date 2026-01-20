package id.petersam.dss.saw

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.petersam.dss.model.Alternative
import id.petersam.dss.model.Criteria
import id.petersam.dss.model.CriteriaType
import id.petersam.dss.model.RankedAlternative
import id.petersam.dss.model.ValidationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

class MainViewModel : ViewModel() {

    private val _criteriaList = MutableStateFlow<List<Criteria>>(emptyList())
    val criteriaList: StateFlow<List<Criteria>> = _criteriaList.asStateFlow()

    private val _alternativeList = MutableStateFlow<List<Alternative>>(emptyList())
    val alternativeList: StateFlow<List<Alternative>> = _alternativeList.asStateFlow()

    private val _rankedAlternatives = MutableStateFlow<List<RankedAlternative>>(emptyList())
    val rankedAlternatives: StateFlow<List<RankedAlternative>> = _rankedAlternatives.asStateFlow()

    private val _isAlternativeOutdated = MutableStateFlow(false)
    val isAlternativeOutdated: StateFlow<Boolean> = _isAlternativeOutdated.asStateFlow()

    init {
        combine(
            criteriaList,
            alternativeList
        ) { criteria, alternatives ->
            calculateRanking(
                criteria = criteria,
                alternatives = alternatives
            )
        }.onEach { result ->
            _rankedAlternatives.value = result
        }.launchIn(viewModelScope)
    }

    private fun calculateRanking(
        criteria: List<Criteria>,
        alternatives: List<Alternative>
    ): List<RankedAlternative> {

        if (criteria.isEmpty() || alternatives.isEmpty()) {
            return emptyList()
        }

        // Normalisasi Bobot
        val weights: Map<String, Double> =
            criteria.associate { c ->
                c.name to (c.weight.toDoubleOrNull() ?: 1.0)
            }

        // Ambil Nilai Numerik
        val matrix: Map<String, List<Double>> =
            criteria.associate { c ->
                c.name to alternatives.map {
                    it.values[c.name]?.toDouble() ?: 0.0
                }
            }

        // Normalisasi
        val normalized: Map<String, List<Double>> =
            criteria.associate { c ->
                val values = matrix[c.name]!!

                val norm = when (c.type ?: CriteriaType.BENEFIT) {
                    CriteriaType.BENEFIT -> {
                        val max = values.maxOrNull()?.takeIf { it != 0.0 } ?: 1.0
                        values.map { it / max }
                    }

                    CriteriaType.COST -> {
                        val min = values.minOrNull()?.takeIf { it != 0.0 } ?: 1.0
                        values.map { min / it }
                    }
                }

                c.name to norm
            }

        // Hitung Skor
        val scored = alternatives.mapIndexed { index, alternative ->
            val score = criteria.sumOf { c ->
                val w = weights[c.name] ?: 1.0
                val r = normalized[c.name]!![index]
                w * r
            }

            RankedAlternative(
                alternative = alternative,
                score = score
            )
        }

        // Ranking
        return scored
            .sortedByDescending { it.score }
            .mapIndexed { index, item ->
                item.copy(rank = index + 1)
            }
    }

    fun updateCriteria(list: List<Criteria>) {
        val oldList = _criteriaList.value

        if (oldList != list) {
            _criteriaList.update { list }

            if (_alternativeList.value.isNotEmpty()) {
                _isAlternativeOutdated.update { true }
            }
        }
    }

    fun updateAlternative(list: List<Alternative>) {
        _alternativeList.update { list }
        _isAlternativeOutdated.update { false }
    }

    fun validateCriteriaList(
        list: List<Criteria>
    ): ValidationResult {

        if (list.isEmpty()) {
            return ValidationResult.Error("Kriteria tidak boleh kosong")
        }

        // ---- Validasi nama ----
        val names = list.map { it.name.trim() }

        if (names.any { it.isEmpty() }) {
            return ValidationResult.Error("Nama kriteria tidak boleh kosong")
        }

        if (names.distinctBy { it.lowercase() }.size != names.size) {
            return ValidationResult.Error("Nama kriteria tidak boleh sama")
        }

        // ---- Validasi weight ----
        list.forEach { criteria ->
            val weightText = criteria.weight.trim()

            if (weightText.isEmpty()) {
                return ValidationResult.Error(
                    "Bobot kriteria '${criteria.name}' tidak boleh kosong"
                )
            }

            val weightValue = weightText.toFloatOrNull()
                ?: return ValidationResult.Error(
                    "Bobot kriteria '${criteria.name}' harus berupa angka"
                )

            if (weightValue <= 0f) {
                return ValidationResult.Error(
                    "Bobot kriteria '${criteria.name}' harus lebih dari 0"
                )
            }
        }

        return ValidationResult.Success
    }

    fun validateLastAlternative(
        alternatives: List<Alternative>,
        criteriaList: List<Criteria>
    ): ValidationResult {
        if (alternatives.isEmpty()) {
            return ValidationResult.Success
        }

        val last = alternatives.last()

        if (last.name.isBlank()) {
            return ValidationResult.Error(
                "Nama alternatif tidak boleh kosong"
            )
        }

        criteriaList.forEach { criteria ->
            val value = last.values[criteria.name]

            if (value.isNullOrBlank()) {
                return ValidationResult.Error(
                    "Nilai kriteria '${criteria.name}' harus diisi"
                )
            }

            if (value.toDoubleOrNull() == null) {
                return ValidationResult.Error(
                    "Nilai kriteria '${criteria.name}' harus berupa angka"
                )
            }
        }
        return ValidationResult.Success
    }

    fun validateAlternatives(
        alternatives: List<Alternative>,
        criteriaList: List<Criteria>
    ): ValidationResult {

        if (alternatives.isEmpty()) {
            return ValidationResult.Error("Alternatif tidak boleh kosong")
        }

        val names = alternatives.map { it.name.trim() }

        if (names.any { it.isEmpty() }) {
            return ValidationResult.Error("Nama alternatif tidak boleh kosong")
        }

        if (names.distinctBy { it.lowercase() }.size != names.size) {
            return ValidationResult.Error("Nama alternatif tidak boleh sama")
        }

        alternatives.forEach { alternative ->
            criteriaList.forEach { criteria ->
                val value =
                    alternative.values[criteria.name]?.trim().orEmpty()

                if (value.isEmpty()) {
                    return ValidationResult.Error(
                        "Nilai ${criteria.name} pada ${alternative.name} tidak boleh kosong"
                    )
                }

                if (value.toFloatOrNull() == null) {
                    return ValidationResult.Error(
                        "Nilai ${criteria.name} pada ${alternative.name} harus berupa angka"
                    )
                }
            }
        }

        return ValidationResult.Success
    }
}