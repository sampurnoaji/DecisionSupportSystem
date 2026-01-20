package id.petersam.dss.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import id.petersam.dss.model.Alternative
import id.petersam.dss.model.Criteria
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun AlternativeRow(
    alternative: Alternative,
    criteriaList: List<Criteria>,
    onChange: (Alternative) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            // ===== Nama Alternatif =====
            OutlinedTextField(
                value = alternative.name,
                onValueChange = {
                    onChange(alternative.copy(name = it))
                },
                label = { Text("Nama Alternatif") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // ===== Nilai per Kriteria =====
            criteriaList.forEach { criteria ->
                key(criteria.name) {
                    OutlinedTextField(
                        value = alternative.values[criteria.name].orEmpty(),
                        onValueChange = { newValue ->
                            onChange(
                                alternative.copy(
                                    values = alternative.values + (criteria.name to newValue)
                                )
                            )
                        },
                        label = { Text("Nilai ${criteria.name}") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                    )
                }
            }

            // ===== Hapus =====
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDelete) {
                    Text("Hapus Alternatif")
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun AlternativeRowPreview() {
    AlternativeRow(
        alternative = Alternative(
            id = 0,
            name = "Alternative 1",
            values = mapOf("C1" to "0.2"),
        ),
        criteriaList = emptyList(),
        onChange = {},
        onDelete = {},
    )
}