package id.petersam.dss.saw

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.petersam.dss.component.AlternativeRow
import id.petersam.dss.model.Alternative
import id.petersam.dss.model.Criteria
import id.petersam.dss.model.ValidationResult
import kotlin.time.Clock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputAlternativeScreen(
    mainViewModel: MainViewModel,
    onBack: () -> Unit
) {
    fun newAlternative(criteriaList: List<Criteria>): Alternative =
        Alternative(
            id = Clock.System.now().nanosecondsOfSecond,
            name = "",
            values = criteriaList.associate { it.name to "" }
        )

    val savedCriteria by mainViewModel.criteriaList.collectAsState()
    val savedAlternatives by mainViewModel.alternativeList.collectAsState()

    var draftAlternatives by remember {
        mutableStateOf<List<Alternative>>(emptyList())
    }

    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    LaunchedEffect(savedAlternatives, savedCriteria) {
        if (draftAlternatives.isEmpty()) {
            draftAlternatives =
                savedAlternatives.ifEmpty {
                    listOf(newAlternative(savedCriteria))
                }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Input Alternatif") },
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
                    when (val result =
                        mainViewModel.validateAlternatives(draftAlternatives, savedCriteria)) {
                        is ValidationResult.Success -> {
                            mainViewModel.updateAlternative(draftAlternatives)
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

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            items(
                draftAlternatives,
                key = { it.id }
            ) { alternative ->
                AlternativeRow(
                    alternative = alternative,
                    criteriaList = savedCriteria,
                    onChange = { updated ->
                        draftAlternatives = draftAlternatives.map {
                            if (it.id == updated.id) updated else it
                        }
                    },
                    onDelete = {
                        draftAlternatives = draftAlternatives.filterNot {
                            it.id == alternative.id
                        }
                    }
                )
            }
            item {
                SmallFloatingActionButton(
                    modifier = Modifier.padding(vertical = 8.dp),
                    onClick = {
                        when (
                            val result = mainViewModel.validateLastAlternative(
                                alternatives = draftAlternatives,
                                criteriaList = savedCriteria
                            )
                        ) {
                            is ValidationResult.Success -> {
                                draftAlternatives =
                                    draftAlternatives + newAlternative(savedCriteria)
                            }

                            is ValidationResult.Error -> {
                                errorMessage = result.message
                                showErrorDialog = true
                            }
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Icon(Icons.Filled.Add, "Small floating action button.")
                }
            }
        }
    }

    // ===== Dialog Error =====
    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            title = { Text("Perhatian") },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(onClick = { showErrorDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}
