package com.spamblocker.app.ui.allowlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.spamblocker.app.R

/** The text being typed belongs only to this dialog, so it stays here and not in the ViewModel. */
@Composable
fun AddNumberDialog(onAdd: (number: String, label: String) -> NumberError?, onClose: () -> Unit) {
    var number by rememberSaveable { mutableStateOf("") }
    var label by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<NumberError?>(null) }

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(R.string.add_number)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = number,
                    onValueChange = {
                        number = it
                        error = null
                    },
                    label = { Text(stringResource(R.string.number)) },
                    supportingText = {
                        Text(
                            stringResource(
                                when (error) {
                                    NumberError.INVALID -> R.string.number_invalid
                                    NumberError.MISSING_AREA_CODE -> R.string.number_missing_area_code
                                    null -> R.string.number_hint
                                },
                            ),
                        )
                    },
                    isError = error != null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                )
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text(stringResource(R.string.name_optional)) },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    error = onAdd(number, label)
                    if (error == null) onClose()
                },
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) }
        },
    )
}
