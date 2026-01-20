package id.petersam.dss.saw

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.petersam.dss.component.CriteriaRow
import id.petersam.dss.model.Criteria
import id.petersam.dss.model.CriteriaType
import id.petersam.dss.model.ValidationResult
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.time.Clock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputCriteriaScreen(
    mainViewModel: MainViewModel,
    onBack: () -> Unit,
) {
    val savedCriteria by mainViewModel.criteriaList.collectAsState()
    var draftList by remember { mutableStateOf<List<Criteria>>(emptyList()) }

    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    LaunchedEffect(savedCriteria) {
        draftList = savedCriteria.ifEmpty {
            listOf(
                Criteria(
                    id = 0,
                    name = "C1",
                    type = CriteriaType.BENEFIT,
                )
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Input Kriteria") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            Button(
                onClick = {
                    when (val result = mainViewModel.validateCriteriaList(draftList)) {
                        is ValidationResult.Success -> {
                            mainViewModel.updateCriteria(draftList)
                            onBack()
                        }

                        is ValidationResult.Error -> {
                            errorMessage = result.message
                            showErrorDialog = true
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text("Simpan")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Kriteria",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "Tipe",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "Weight",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(0.6f)
                )
                Spacer(modifier = Modifier.width(24.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // List input
            draftList.forEach { criteria ->
                key(criteria.id) {
                    CriteriaRow(
                        criteria = criteria,
                        onChange = { updated ->
                            draftList = draftList.map {
                                if (it.id == updated.id) updated else it
                            }
                        },
                        onDelete = {
                            draftList = draftList.filterNot {
                                it.id == criteria.id
                            }
                        },
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            SmallFloatingActionButton(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                onClick = {
                    draftList = draftList + Criteria(
                        id = Clock.System.now().nanosecondsOfSecond,
                        name = "C${draftList.size + 1}",
                        type = CriteriaType.BENEFIT,
                    )
                },
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Icon(Icons.Filled.Add, "Small floating action button.")
            }
        }
    }

    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            title = { Text("Perhatian") },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(
                    onClick = { showErrorDialog = false }
                ) {
                    Text("OK")
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewInputKriteria() {
    MaterialTheme {
        InputCriteriaScreen(
            mainViewModel = MainViewModel(),
            onBack = {},
        )
    }
}
