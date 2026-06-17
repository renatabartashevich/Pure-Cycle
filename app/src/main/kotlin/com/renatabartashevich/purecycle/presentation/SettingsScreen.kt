@file:SuppressLint("NewApi")

package com.renatabartashevich.purecycle.presentation

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.renatabartashevich.purecycle.ui.theme.PureCycleTheme

@Composable
internal fun SettingsScreen(
    modifier: Modifier = Modifier,
    draft: SettingsDraft,
    onCycleLengthChanged: (String) -> Unit,
    onPeriodLengthChanged: (String) -> Unit,
) {
    Column(
        modifier = modifier.padding(top = 16.dp),
    ) {
        OutlinedTextField(
            value = draft.cycleLengthText,
            onValueChange = onCycleLengthChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Average cycle length") },
            suffix = { Text("days") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = monochromeTextFieldColors(),
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number)
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = draft.periodLengthText,
            onValueChange = onPeriodLengthChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Average period length") },
            suffix = { Text("days") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = monochromeTextFieldColors(),
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number)
        )

        Spacer(modifier = Modifier.weight(1f))

        DashedHorizontalDivider(modifier = Modifier.fillMaxWidth(), strokeWidth = 1.dp)
        Spacer(modifier = Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
        ) {
            Text(
                text = "Privacy",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "No account required.",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Normal
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "All data is stored locally on this device.",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Normal
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun SettingsScreenPreview() {
    PureCycleTheme {
        SettingsScreen(
            draft = PreviewData.uiState.settingsDraft,
            onCycleLengthChanged = {},
            onPeriodLengthChanged = {},
        )
    }
}


