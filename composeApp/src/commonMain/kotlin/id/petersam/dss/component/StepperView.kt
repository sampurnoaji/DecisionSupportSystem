package id.petersam.dss.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun StepperView(
    modifier: Modifier = Modifier,
    stepLabel: String = "STEP 1",
    title: String = "Basic Details",
    isCompleted: Boolean = false,
    isShowButton: Boolean = true,
    isShowVerticalLine: Boolean = true,
    onEdit: () -> Unit,
    content: @Composable () -> Unit,
) {
    Row(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        if (isCompleted) Color(0xFF2ECC71) else Color.LightGray
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector =
                        if (isCompleted) Icons.Filled.Check
                        else if (!isShowButton) Icons.Filled.Calculate
                        else Icons.Filled.FastForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            if (isShowVerticalLine) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(if (isCompleted) Color(0xFF2ECC71) else Color.LightGray)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = stepLabel,
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            content()
            Spacer(modifier = Modifier.height(16.dp))
        }
        if (isShowButton) {
            FilledTonalButton(onClick = onEdit) {
                Text("Edit")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StepperViewPreview() {
    StepperView(
        onEdit = {},
    ) {}
}

@Preview(showBackground = true)
@Composable
private fun StepperViewPreview2() {
    StepperView(
        isCompleted = true,
        onEdit = {},
    ) {
        Text("Content")
    }
}