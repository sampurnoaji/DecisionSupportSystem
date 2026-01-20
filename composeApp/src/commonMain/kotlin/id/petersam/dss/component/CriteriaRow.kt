package id.petersam.dss.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import id.petersam.dss.model.Criteria

@Composable
fun CriteriaRow(
    criteria: Criteria,
    onChange: (Criteria) -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        OutlinedTextField(
            value = criteria.name,
            onValueChange = {
                onChange(criteria.copy(name = it))
            },
            modifier = Modifier.weight(1f),
            singleLine = true
        )
        Spacer(modifier = Modifier.width(8.dp))
        DropdownView(
            modifier = Modifier.weight(1f),
            selected = criteria.type,
            onSelected = {
                onChange(criteria.copy(type = it))
            },
        )
        Spacer(modifier = Modifier.width(8.dp))
        OutlinedTextField(
            value = criteria.weight,
            onValueChange = {
                onChange(criteria.copy(weight = it))
            },
            modifier = Modifier.weight(0.5f),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            )
        )
        IconButton(onClick = onDelete) {
            Icon(
                Icons.Filled.Delete,
                contentDescription = "Hapus",
                tint = Color.Red
            )
        }
    }
}