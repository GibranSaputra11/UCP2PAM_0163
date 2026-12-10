package com.example.myapplication.view

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.R
import com.example.myapplication.modeldata.DetailHewan
import com.example.myapplication.modeldata.UIStateHewan
import com.example.myapplication.uicontroller.route.DestinasiEntry
import com.example.myapplication.viewmodel.EntryViewModel
import com.example.myapplication.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryHewanScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    Scaffold(
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiEntry.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        modifier = modifier
    ) { innerPadding ->
        EntryHewanBody(
            uiStateHewan = viewModel.uiStateHewan,
            errorMessage = viewModel.errorMessage,
            onHewanValueChange = viewModel::updateUiState,
            onSaveClick = {
                coroutineScope.launch {
                    val isSuccess = viewModel.addHewan()
                    if (isSuccess) {
                        navigateBack()
                    }
                }
            },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}

@Composable
fun EntryHewanBody(
    uiStateHewan: UIStateHewan,
    errorMessage: String?,
    onHewanValueChange: (DetailHewan) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
    isStatusLocked: Boolean = false
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium)),
        modifier = modifier.padding(dimensionResource(R.dimen.padding_medium))
    ) {
        FormTambahHewan(
            detailHewan = uiStateHewan.detailHewan,
            onValueChange = onHewanValueChange,
            isStatusLocked = isStatusLocked,
            modifier = Modifier.fillMaxWidth()
        )
        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                color = colorResource(R.color.error_red),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Button(
            onClick = onSaveClick,
            enabled = uiStateHewan.isEntryValid,
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(R.color.primary_green)
            ),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_submit))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormTambahHewan(
    detailHewan: DetailHewan,
    modifier: Modifier = Modifier,
    onValueChange: (DetailHewan) -> Unit = {},
    enabled: Boolean = true,
    isStatusLocked: Boolean = false
) {
    val statusTersedia = stringResource(R.string.status_tersedia)
    val statusTerjual = stringResource(R.string.status_terjual)

    var showDatePicker by remember { mutableStateOf(false) }
    val todayCalendar = remember { Calendar.getInstance() }
    val todayUtcMillis = remember {
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                todayCalendar.get(Calendar.YEAR),
                todayCalendar.get(Calendar.MONTH),
                todayCalendar.get(Calendar.DAY_OF_MONTH)
            )
        }.timeInMillis
    }

    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis <= todayUtcMillis
            }

            override fun isSelectableYear(year: Int): Boolean {
                return year <= todayCalendar.get(Calendar.YEAR)
            }
        }
    )
    val dateInteractionSource = remember { MutableInteractionSource() }

    val daftarJenis = stringArrayResource(R.array.daftar_jenis_hewan)
    var expandedJenis by remember { mutableStateOf(false) }

    LaunchedEffect(dateInteractionSource) {
        dateInteractionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release && enabled) {
                showDatePicker = true
            }
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        OutlinedTextField(
            value = detailHewan.nama,
            onValueChange = { onValueChange(detailHewan.copy(nama = it)) },
            label = { Text(stringResource(R.string.nama_hewan)) },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )
        ExposedDropdownMenuBox(
            expanded = expandedJenis,
            onExpandedChange = { if (enabled) expandedJenis = !expandedJenis }
        ) {
            OutlinedTextField(
                value = detailHewan.jenis,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.jenis_hewan)) },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedJenis)
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                enabled = enabled,
                singleLine = true
            )
            ExposedDropdownMenu(
                expanded = expandedJenis,
                onDismissRequest = { expandedJenis = false }
            ) {
                daftarJenis.forEach { pilihanJenis ->
                    DropdownMenuItem(
                        text = { Text(pilihanJenis) },
                        onClick = {
                            onValueChange(detailHewan.copy(jenis = pilihanJenis))
                            expandedJenis = false
                        }
                    )
                }
            }
        }
        OutlinedTextField(
            value = detailHewan.harga,
            onValueChange = { input ->
                if (input.all { it.isDigit() } && input.length <= 10) {
                    onValueChange(detailHewan.copy(harga = input))
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            label = { Text(stringResource(R.string.harga_hewan)) },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )
        OutlinedTextField(
            value = detailHewan.tanggalLahir,
            onValueChange = {},
            readOnly = true,
            interactionSource = dateInteractionSource,
            label = { Text(stringResource(R.string.tanggal_lahir)) },
            placeholder = { Text("2024-05-20") },
            trailingIcon = {
                IconButton(onClick = { if (enabled) showDatePicker = true }) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = stringResource(R.string.tanggal_lahir)
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )

        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            onValueChange(
                                detailHewan.copy(tanggalLahir = formatter.format(Date(selectedMillis)))
                            )
                        }
                        showDatePicker = false
                    }) {
                        Text(
                            text = stringResource(R.string.ok),
                            color = colorResource(R.color.primary_green)
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text(
                            text = stringResource(R.string.batal),
                            color = colorResource(R.color.primary_green)
                        )
                    }
                }
            ) {
                DatePicker(
                    state = datePickerState,
                    colors = DatePickerDefaults.colors(
                        selectedDayContainerColor = colorResource(R.color.primary_green),
                        todayDateBorderColor = colorResource(R.color.primary_green)
                    )
                )
            }
        }

        Text(
            text = stringResource(R.string.status_hewan),
            style = MaterialTheme.typography.labelLarge
        )
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.selectable(
                    selected = detailHewan.status == statusTersedia,
                    enabled = enabled && !isStatusLocked,
                    role = Role.RadioButton,
                    onClick = { onValueChange(detailHewan.copy(status = statusTersedia)) }
                )
            ) {
                RadioButton(
                    selected = detailHewan.status == statusTersedia,
                    onClick = null,
                    enabled = enabled && !isStatusLocked,
                    colors = RadioButtonDefaults.colors(
                        selectedColor = colorResource(R.color.primary_green)
                    )
                )
                Text(
                    text = statusTersedia,
                    modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_extra_small))
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.selectable(
                    selected = detailHewan.status == statusTerjual,
                    enabled = enabled,
                    role = Role.RadioButton,
                    onClick = { onValueChange(detailHewan.copy(status = statusTerjual)) }
                )
            ) {
                RadioButton(
                    selected = detailHewan.status == statusTerjual,
                    onClick = null,
                    enabled = enabled,
                    colors = RadioButtonDefaults.colors(
                        selectedColor = colorResource(R.color.primary_green)
                    )
                )
                Text(
                    text = statusTerjual,
                    modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_extra_small))
                )
            }
        }

        if (enabled) {
            Text(
                text = stringResource(R.string.required_field),
                color = colorResource(R.color.text_secondary),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}