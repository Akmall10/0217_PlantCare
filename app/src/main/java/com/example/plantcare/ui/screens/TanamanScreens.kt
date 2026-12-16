package com.example.plantcare.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.plantcare.ui.components.*
import com.example.plantcare.ui.utils.toTanggal
import com.example.plantcare.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DetailTableCell(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TanamanListScreen(viewModel: MainViewModel, onNavigateDetail: (Int) -> Unit, onNavigateAdd: () -> Unit) {
    val tanamanList by viewModel.tanamanList.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(searchQuery) {
        viewModel.fetchTanaman(search = searchQuery.ifEmpty { null })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Tanaman") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            if (userRole != "admin") {
                FloatingActionButton(onClick = onNavigateAdd) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Tanaman")
                }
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
                placeholder = "Cari tanaman..."
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                LoadingSkeleton()
            } else if (tanamanList.isEmpty()) {
                EmptyState(
                    title = "Belum Ada Tanaman",
                    description = "Belum ada tanaman yang ditambahkan. Klik tombol + untuk menambah tanaman baru.",
                    icon = Icons.Default.Spa
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(tanamanList) { tan ->
                        PlantCareCard(
                            title = tan.nama + if (!tan.namaLatin.isNullOrEmpty()) " (${tan.namaLatin})" else "",
                            subtitle = "Kategori: ${tan.kategoriNama} | Jumlah: ${tan.jumlah}",
                            icon = Icons.Default.Spa,
                            onClick = { onNavigateDetail(tan.id) }
                        ) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Lokasi: ${tan.lokasi ?: "-"} | Ditanam: ${tan.tanggalTanam.toTanggal()}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (!tan.ownerNama.isNullOrEmpty()) {
                                Text("Pemilik: ${tan.ownerNama}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TanamanFormScreen(viewModel: MainViewModel, tanamanId: Int?, onBack: () -> Unit) {
    val kategoriList by viewModel.kategoriList.collectAsState()
    val selectedTanaman by viewModel.selectedTanaman.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var kategoriId by remember { mutableIntStateOf(0) }
    var expanded by remember { mutableStateOf(false) }
    var nama by remember { mutableStateOf("") }
    var namaLatin by remember { mutableStateOf("") }
    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    var tanggalTanam by remember { mutableStateOf(todayStr) }
    var lokasi by remember { mutableStateOf("") }
    var jumlah by remember { mutableStateOf("1") }
    var catatan by remember { mutableStateOf("") }

    var namaError by remember { mutableStateOf<String?>(null) }
    var tanggalError by remember { mutableStateOf<String?>(null) }
    var kategoriError by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        viewModel.fetchKategori()
        if (tanamanId != null && tanamanId != -1) {
            viewModel.fetchTanamanById(tanamanId)
        }
    }

    LaunchedEffect(selectedTanaman, kategoriList) {
        if (tanamanId != null && tanamanId != -1 && selectedTanaman != null && selectedTanaman!!.id == tanamanId) {
            val tan = selectedTanaman!!
            kategoriId = tan.kategoriId
            nama = tan.nama
            namaLatin = tan.namaLatin ?: ""
            tanggalTanam = tan.tanggalTanam.toTanggal()
            lokasi = tan.lokasi ?: ""
            jumlah = tan.jumlah.toString()
            catatan = tan.catatan ?: ""
        } else if (kategoriId == 0 && kategoriList.isNotEmpty()) {
            kategoriId = kategoriList.first().id
        }
    }

    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            snackbarHostState.showSnackbar(errorMessage!!)
            viewModel.clearError()
        }
    }

    val selectedKategoriName = kategoriList.find { it.id == kategoriId }?.nama ?: "Pilih Kategori"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (tanamanId == null || tanamanId == -1) "Tambah Tanaman Baru" else "Ubah Tanaman") },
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
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                }
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
                .imePadding()
        ) {
            // Category Dropdown
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedKategoriName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Kategori Tanaman") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    isError = kategoriError != null,
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    if (isLoading) {
                        DropdownMenuItem(
                            text = { Text("Memuat kategori...") },
                            onClick = {}
                        )
                    } else if (kategoriList.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("Belum ada kategori (Klik untuk Muat Ulang)") },
                            onClick = {
                                viewModel.fetchKategori()
                            }
                        )
                    } else {
                        kategoriList.forEach { kat ->
                            DropdownMenuItem(
                                text = { Text(kat.nama) },
                                onClick = {
                                    kategoriId = kat.id
                                    kategoriError = null
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
            if (kategoriError != null) {
                Text(kategoriError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(8.dp))

            FormTextField(
                value = nama,
                onValueChange = { nama = it; namaError = null },
                label = "Nama Tanaman",
                isError = namaError != null,
                errorMessage = namaError,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            Spacer(modifier = Modifier.height(8.dp))

            FormTextField(
                value = namaLatin,
                onValueChange = { namaLatin = it },
                label = "Nama Latin (Opsional)",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            Spacer(modifier = Modifier.height(8.dp))

            PlantCareDatePickerField(
                value = tanggalTanam,
                onValueChange = { tanggalTanam = it; tanggalError = null },
                label = "Tanggal Tanam"
            )
            if (tanggalError != null) {
                Text(tanggalError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(8.dp))

            FormTextField(
                value = lokasi,
                onValueChange = { lokasi = it },
                label = "Lokasi",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            Spacer(modifier = Modifier.height(8.dp))

            FormTextField(
                value = jumlah,
                onValueChange = { jumlah = it },
                label = "Jumlah",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next)
            )
            Spacer(modifier = Modifier.height(8.dp))

            FormTextField(
                value = catatan,
                onValueChange = { catatan = it },
                label = "Catatan (Opsional)",
                singleLine = false,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
            )
            Spacer(modifier = Modifier.height(24.dp))

            PrimaryButton(
                text = "Simpan Tanaman",
                isLoading = isLoading,
                onClick = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    var valid = true
                    if (nama.isBlank()) { namaError = "Nama tanaman wajib diisi"; valid = false }
                    if (tanggalTanam.isBlank()) { tanggalError = "Tanggal tanam wajib diisi"; valid = false }
                    if (kategoriId <= 0) { kategoriError = "Kategori wajib dipilih"; valid = false }

                    if (valid) {
                        val body = mapOf<String, Any?>(
                            "kategori_id" to kategoriId,
                            "nama" to nama,
                            "nama_latin" to namaLatin,
                            "tanggal_tanam" to tanggalTanam,
                            "lokasi" to lokasi,
                            "jumlah" to (jumlah.toIntOrNull() ?: 1),
                            "catatan" to catatan
                        )
                        if (tanamanId == null || tanamanId == -1) {
                            viewModel.createTanaman(body) { onBack() }
                        } else {
                            viewModel.updateTanaman(tanamanId, body) { onBack() }
                        }
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TanamanDetailScreen(viewModel: MainViewModel, tanamanId: Int, onBack: () -> Unit, onNavigateEdit: (Int) -> Unit) {
    val selectedTanaman by viewModel.selectedTanaman.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(tanamanId) {
        viewModel.fetchTanamanById(tanamanId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Tanaman") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    if (userRole != "admin") {
                        IconButton(onClick = { onNavigateEdit(tanamanId) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Ubah Tanaman")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        if (selectedTanaman == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            val tan = selectedTanaman!!
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                item {
                    // Unique Table Grid Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Spa,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tan.nama,
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (!tan.namaLatin.isNullOrEmpty()) {
                                        Text(
                                            text = "(${tan.namaLatin})",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    StatusChip(status = "${tan.kategoriNama} • Cahaya: ${tan.kebutuhanCahaya}")
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Spacer(modifier = Modifier.height(16.dp))

                            // 2-Column Unique Table Grid
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                DetailTableCell(
                                    icon = Icons.Default.CalendarToday,
                                    label = "Tanggal Tanam",
                                    value = tan.tanggalTanam.toTanggal(),
                                    modifier = Modifier.weight(1f)
                                )
                                DetailTableCell(
                                    icon = Icons.Default.Place,
                                    label = "Lokasi",
                                    value = if (!tan.lokasi.isNullOrBlank()) tan.lokasi!! else "-",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                DetailTableCell(
                                    icon = Icons.Default.Category,
                                    label = "Jumlah",
                                    value = "${tan.jumlah} tanaman",
                                    modifier = Modifier.weight(1f)
                                )
                                DetailTableCell(
                                    icon = Icons.Default.Person,
                                    label = "Pemilik",
                                    value = if (!tan.ownerNama.isNullOrBlank()) tan.ownerNama!! else "Saya",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            if (!tan.catatan.isNullOrEmpty()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Notes, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Catatan: ${tan.catatan}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    SectionHeader(title = "Jadwal Perawatan")
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (tan.jadwal.isNullOrEmpty()) {
                    item {
                        Text("Belum ada jadwal perawatan untuk tanaman ini.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    items(tan.jadwal ?: emptyList()) { jadwal ->
                        PlantCareCard(
                            title = jadwal.jenisPerawatanNama ?: "Perawatan",
                            subtitle = "Jadwal berikutnya: ${jadwal.tanggalBerikutnya.toTanggal()}",
                            icon = Icons.Default.WaterDrop,
                            actionSlot = { StatusChip(status = jadwal.status) }
                        ) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Interval: Setiap ${jadwal.intervalHari} hari", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionHeader(title = "Jurnal Pertumbuhan")
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (tan.jurnal.isNullOrEmpty()) {
                    item {
                        Text("Belum ada entri jurnal pertumbuhan untuk tanaman ini.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    items(tan.jurnal ?: emptyList()) { jurnal ->
                        PlantCareCard(
                            title = "Jurnal - ${jurnal.tanggal.toTanggal()}",
                            subtitle = "Tinggi: ${jurnal.tinggiCm ?: "-"} cm | Daun: ${jurnal.jumlahDaun ?: "-"}",
                            icon = Icons.Default.Book,
                            actionSlot = { StatusChip(status = jurnal.kondisi) }
                        ) {
                            if (!jurnal.catatan.isNullOrEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Catatan: ${jurnal.catatan}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                if (userRole != "admin") {
                    item {
                        Spacer(modifier = Modifier.height(28.dp))
                        PrimaryButton(
                            text = "Hapus Tanaman",
                            onClick = { showDeleteDialog = true },
                            containerColor = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        ConfirmDeleteDialog(
            title = "Hapus Tanaman",
            message = "Menghapus tanaman ini juga akan menghapus seluruh jadwal perawatan dan jurnal pertumbuhan terkait secara permanen (CASCADE). Yakin ingin menghapus?",
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteTanaman(tanamanId) { onBack() }
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}
