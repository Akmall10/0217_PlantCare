package com.example.plantcare.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.example.plantcare.ui.components.ConfirmDeleteDialog
import com.example.plantcare.ui.components.FormTextField
import com.example.plantcare.ui.components.PlantCareDatePickerField
import com.example.plantcare.ui.components.PlantCareSearchBar
import com.example.plantcare.ui.components.PlantCareTimePickerField
import com.example.plantcare.ui.components.PrimaryButton
import com.example.plantcare.ui.utils.toTanggal
import com.example.plantcare.viewmodel.MainViewModel
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JadwalScreen(viewModel: MainViewModel, onNavigateAdd: () -> Unit, onNavigateEdit: (Int) -> Unit) {
    val jadwalList by viewModel.jadwalList.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("aktif") }
    var deleteJadwalId by remember { mutableStateOf<Int?>(null) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(searchQuery, statusFilter) {
        viewModel.fetchJadwal(search = searchQuery.ifEmpty { null }, status = statusFilter.ifEmpty { null })
    }

    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Jadwal Perawatan") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateAdd) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Jadwal")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                }
        ) {
            PlantCareSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Cari jadwal (tanaman / perawatan)..."
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = statusFilter == "aktif", onClick = { statusFilter = "aktif" }, label = { Text("Aktif") })
                FilterChip(selected = statusFilter == "nonaktif", onClick = { statusFilter = "nonaktif" }, label = { Text("Nonaktif") })
                FilterChip(selected = statusFilter.isEmpty(), onClick = { statusFilter = "" }, label = { Text("Semua") })
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (jadwalList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Tidak ada jadwal perawatan.")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(jadwalList) { jadwal ->
                        val isOverdue = jadwal.tanggalBerikutnya < todayStr && jadwal.status == "aktif"
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isOverdue) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("${jadwal.jenisPerawatanNama} - ${jadwal.tanamanNama}", style = MaterialTheme.typography.titleMedium)
                                        if (isOverdue) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Badge(containerColor = MaterialTheme.colorScheme.error) {
                                                Text("Terlambat", color = Color.White)
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Jadwal: ${jadwal.tanggalBerikutnya.toTanggal()} (${jadwal.jamPerawatan ?: "08:00"})", style = MaterialTheme.typography.bodyMedium)
                                    Text("Interval: Setiap ${jadwal.intervalHari} hari | Status: ${jadwal.status}", style = MaterialTheme.typography.bodySmall)
                                    if (!jadwal.catatan.isNullOrEmpty()) {
                                        Text("Catatan: ${jadwal.catatan}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    if (jadwal.status == "aktif") {
                                        Button(onClick = { viewModel.tandaiSelesaiJadwal(jadwal.id) }) {
                                            Text("Selesai")
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }
                                    Row {
                                        IconButton(onClick = { onNavigateEdit(jadwal.id) }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Ubah", tint = MaterialTheme.colorScheme.primary)
                                        }
                                        IconButton(onClick = { deleteJadwalId = jadwal.id }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (deleteJadwalId != null) {
        ConfirmDeleteDialog(
            title = "Hapus Jadwal Perawatan",
            message = "Yakin ingin menghapus jadwal perawatan ini?",
            onConfirm = {
                val id = deleteJadwalId!!
                deleteJadwalId = null
                viewModel.deleteJadwal(id)
            },
            onDismiss = { deleteJadwalId = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JadwalFormScreen(viewModel: MainViewModel, jadwalId: Int?, onBack: () -> Unit) {
    val tanamanList by viewModel.tanamanList.collectAsState()
    val jenisPerawatanList by viewModel.jenisPerawatanList.collectAsState()
    val jadwalList by viewModel.jadwalList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var tanamanId by remember { mutableIntStateOf(0) }
    var jenisPerawatanId by remember { mutableIntStateOf(0) }
    var intervalHari by remember { mutableStateOf("7") }
    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    var tanggalBerikutnya by remember { mutableStateOf(todayStr) }
    var jamPerawatan by remember { mutableStateOf("08:00") }
    var status by remember { mutableStateOf("aktif") }
    var catatan by remember { mutableStateOf("") }
    var tanamanError by remember { mutableStateOf<String?>(null) }
    var jenisPerawatanError by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.fetchTanaman()
        viewModel.fetchJenisPerawatan()
        viewModel.fetchJadwal()
    }

    LaunchedEffect(jadwalId, jadwalList) {
        if (jadwalId != null && jadwalId != -1) {
            val existing = jadwalList.find { it.id == jadwalId }
            if (existing != null) {
                tanamanId = existing.tanamanId
                jenisPerawatanId = existing.jenisPerawatanId
                intervalHari = existing.intervalHari.toString()
                tanggalBerikutnya = existing.tanggalBerikutnya.toTanggal()
                jamPerawatan = existing.jamPerawatan ?: "08:00"
                status = existing.status
                catatan = existing.catatan ?: ""
            }
        } else {
            if (tanamanList.isNotEmpty() && tanamanId == 0) tanamanId = tanamanList.first().id
            if (jenisPerawatanList.isNotEmpty() && jenisPerawatanId == 0) jenisPerawatanId = jenisPerawatanList.first().id
        }
    }

    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            snackbarHostState.showSnackbar(errorMessage!!)
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (jadwalId == null || jadwalId == -1) "Tambah Jadwal Perawatan" else "Ubah Jadwal Perawatan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
                .imePadding()
        ) {
            Text("Pilih Tanaman:", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            if (tanamanList.isEmpty()) {
                Text("Belum ada tanaman. Tambahkan tanaman terlebih dahulu.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = { viewModel.fetchTanaman() }) {
                    Text("Muat Ulang Tanaman")
                }
            } else {
                tanamanList.forEach { tan ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { tanamanId = tan.id; tanamanError = null }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(selected = tanamanId == tan.id, onClick = { tanamanId = tan.id; tanamanError = null })
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(tan.nama, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            if (tanamanError != null) {
                Text(tanamanError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(12.dp))

            Text("Pilih Jenis Perawatan:", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            if (jenisPerawatanList.isEmpty()) {
                Text("Belum ada jenis perawatan.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = { viewModel.fetchJenisPerawatan() }) {
                    Text("Muat Ulang Jenis Perawatan")
                }
            } else {
                jenisPerawatanList.forEach { jp ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { jenisPerawatanId = jp.id; jenisPerawatanError = null }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(selected = jenisPerawatanId == jp.id, onClick = { jenisPerawatanId = jp.id; jenisPerawatanError = null })
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(jp.nama, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            if (jenisPerawatanError != null) {
                Text(jenisPerawatanError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(12.dp))

            FormTextField(
                value = intervalHari,
                onValueChange = { intervalHari = it },
                label = "Interval (Hari)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next)
            )
            Spacer(modifier = Modifier.height(12.dp))
            PlantCareDatePickerField(
                value = tanggalBerikutnya,
                onValueChange = { tanggalBerikutnya = it },
                label = "Tanggal Berikutnya"
            )
            Spacer(modifier = Modifier.height(12.dp))
            PlantCareTimePickerField(
                value = jamPerawatan,
                onValueChange = { jamPerawatan = it },
                label = "Jam Perawatan"
            )
            Spacer(modifier = Modifier.height(16.dp))

            FormTextField(
                value = catatan,
                onValueChange = { catatan = it },
                label = "Catatan (Opsional)",
                singleLine = false,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
            )
            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = "Simpan Jadwal",
                isLoading = isLoading,
                onClick = {
                    var valid = true
                    if (tanamanId <= 0) {
                        tanamanError = "Tanaman wajib dipilih"
                        valid = false
                    }
                    if (jenisPerawatanId <= 0) {
                        jenisPerawatanError = "Jenis perawatan wajib dipilih"
                        valid = false
                    }
                    if (valid) {
                        val body = mapOf<String, Any?>(
                            "tanaman_id" to tanamanId,
                            "jenis_perawatan_id" to jenisPerawatanId,
                            "interval_hari" to (intervalHari.toIntOrNull() ?: 1),
                            "tanggal_berikutnya" to tanggalBerikutnya,
                            "jam_perawatan" to jamPerawatan,
                            "status" to status,
                            "catatan" to catatan
                        )
                        if (jadwalId == null || jadwalId == -1) {
                            viewModel.createJadwal(body) { onBack() }
                        } else {
                            viewModel.updateJadwal(jadwalId, body) { onBack() }
                        }
                    }
                }
            )
        }
    }
}
