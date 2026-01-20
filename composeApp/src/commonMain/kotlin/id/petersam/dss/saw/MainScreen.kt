package id.petersam.dss.saw

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import id.petersam.dss.component.StepperView
import id.petersam.dss.roundTo3

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    mainViewModel: MainViewModel,
    onEditCriteria: () -> Unit,
    onEditAlternative: () -> Unit,
) {
    val criteriaList by mainViewModel.criteriaList.collectAsState()
    val alternativeList by mainViewModel.alternativeList.collectAsState()
    val rankedAlternatives by mainViewModel.rankedAlternatives.collectAsState()
    val isAlternativeOutdated by mainViewModel.isAlternativeOutdated.collectAsState()

    var showCriteriaDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Decision Support System") },
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding)
        ) {
            item {
                StepperView(
                    stepLabel = "Step 1",
                    title = "Kriteria",
                    isCompleted = criteriaList.isNotEmpty(),
                    onEdit = onEditCriteria,
                ) {

                }
            }
            item {
                StepperView(
                    stepLabel = "Step 2",
                    title = "Alternatif",
                    isCompleted = alternativeList.isNotEmpty() && !isAlternativeOutdated,
                    onEdit = {
                        if (criteriaList.isEmpty()) {
                            showCriteriaDialog = true
                            return@StepperView
                        }
                        onEditAlternative()
                    },
                ) {}
            }
            item {
                StepperView(
                    stepLabel = "Ranking",
                    title = "Simple Additive Weighting",
                    isShowButton = false,
                    isCompleted = alternativeList.isNotEmpty() && !isAlternativeOutdated,
                    onEdit = {},
                ) {
                    if (!isAlternativeOutdated) {
                        Column {
                            rankedAlternatives.forEach { item ->
                                Row {
                                    Text(
                                        text = "${item.rank}. ${item.alternative.name}",
                                        modifier = Modifier.weight(0.5f),
                                    )
                                    Text(
                                        text = ": ${item.score.roundTo3()}",
                                        modifier = Modifier.weight(0.5f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item {
                StepperView(
                    stepLabel = "Ranking",
                    title = "Weighted Product",
                    isShowButton = false,
                    onEdit = {},
                ) {
                    Column {
                        Text(
                            text = "Coming Soon",
                            modifier = Modifier.weight(0.5f),
                        )
                    }
                }
            }
            item {
                StepperView(
                    stepLabel = "Ranking",
                    title = "TOPSIS",
                    isShowButton = false,
                    isShowVerticalLine = false,
                    onEdit = {},
                ) {
                    Column {
                        Text(
                            text = "Coming Soon",
                            modifier = Modifier.weight(0.5f),
                        )
                    }
                }
            }
        }
    }

    if (showCriteriaDialog) {
        AlertDialog(
            onDismissRequest = {
                showCriteriaDialog = false
            },
            title = {
                Text("Kriteria belum diisi")
            },
            text = {
                Text("Silakan isi minimal satu kriteria sebelum melanjutkan ke tahap Alternatif.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCriteriaDialog = false
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}