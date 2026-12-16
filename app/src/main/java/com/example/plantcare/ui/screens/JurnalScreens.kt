package com.example.plantcare.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.plantcare.ui.components.ConfirmDeleteDialog
import com.example.plantcare.ui.components.PlantCareDatePickerField
import com.example.plantcare.ui.components.PlantCareSearchBar
import com.example.plantcare.ui.utils.toTanggal
import com.example.plantcare.ui.utils.PhotoUtils
import com.example.plantcare.viewmodel.MainViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JurnalScreen(viewModel: MainViewModel) {
    val jurnalList by viewModel.jurnalList.collectAsState()
    val tanamanList by viewModel.tanamanList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var kondisiFilter by remember { mutableStateOf("") }
    var selectedTanamanId by remember { mutableStateOf<Int?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var deleteJurnalId by remember { mutableStateOf<Int?>(null) }
    var deleteFotoPath by remember { mutableStateOf<String?>(null) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(searchQuery, kondisiFilter, selectedTanamanId) {
        viewModel.fetchJurnal(tanamanId = selectedTanamanId, search = searchQuery.ifEmpty { null }, kondisi = kondisiFilter.ifEmpty { null })
        viewModel.fetchTanaman()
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
                title = { Text("Jurnal Pertumbuhan") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Jurnal")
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
                placeholder = "Cari catatan jurnal..."
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = kondisiFilter.isEmpty(), onClick = { kondisiFilter = "" }, label = { Text("Semua") })
                FilterChip(selected = kondisiFilter == "sehat", onClick = { kondisiFilter = "sehat" }, label = { Text("Sehat") })
                FilterChip(selected = kondisiFilter == "perlu perhatian", onClick = { kondisiFilter = "perlu perhatian" }, label = { Text("Perhatian") })
                FilterChip(selected = kondisiFilter == "sakit", onClick = { kondisiFilter = "sakit" }, label = { Text("Sakit") })
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (jurnalList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Belum ada entri jurnal.")
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(jurnalList) { jurnal ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (!jurnal.fotoPath.isNullOrEmpty() && File(jurnal.fotoPath).exists()) {
                                    Image(
                                        painter = rememberAsyncImagePainter(File(jurnal.fotoPath)),
                                        contentDescription = null,
                                        modifier = Modifier.size(64.dp)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier.size(64.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(36.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${jurnal.tanamanNama} - ${jurnal.tanggal.toTanggal()}", style = MaterialTheme.typography.titleMedium)
                                    Text("Kondisi: ${jurnal.kondisi} | Tinggi: ${jurnal.tinggiCm ?: "-"} cm | Daun: ${jurnal.jumlahDaun ?: "-"}", style = MaterialTheme.typography.bodyMedium)
                                    if (!jurnal.catatan.isNullOrEmpty()) {
                                        Text("Catatan: ${jurnal.catatan}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                IconButton(onClick = {
                                    deleteJurnalId = jurnal.id
                                    deleteFotoPath = jurnal.fotoPath
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (deleteJurnalId != null) {
        ConfirmDeleteDialog(
            title = "Hapus Entri Jurnal",
            message = "Yakin ingin menghapus entri jurnal ini beserta foto terkait?",
            onConfirm = {
                val id = deleteJurnalId!!
                val path = deleteFotoPath
                deleteJurnalId = null
                deleteFotoPath = null
                PhotoUtils.deletePhotoFile(path)
                viewModel.deleteJurnal(id)
            },
            onDismiss = {
                deleteJurnalId = null
                deleteFotoPath = null
            }
        )
    }

    if (showAddDialog) {
        val context = LocalContext.current
        var tanamanId by remember { mutableIntStateOf(tanamanList.firstOrNull()?.id ?: 0) }
        var tanamanExpanded by remember { mutableStateOf(false) }

        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        var tanggal by remember { mutableStateOf(todayStr) }
        var tinggiCm by remember { mutableStateOf("") }
        var jumlahDaun by remember { mutableStateOf("") }
        var kondisi by remember { mutableStateOf("sehat") }
        var catatan by remember { mutableStateOf("") }
        var photoUri by remember { mutableStateOf<Uri?>(null) }
        var compressedPath by remember { mutableStateOf<String?>(null) }
        var tanamanError by remember { mutableStateOf<String?>(null) }

        val dialogFocusManager = LocalFocusManager.current
        val dialogKeyboardController = LocalSoftwareKeyboardController.current

        val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                photoUri = uri
                compressedPath = PhotoUtils.saveCompressedPhoto(context, uri)
            }
        }

        LaunchedEffect(tanamanList) {
            if (tanamanId == 0 && tanamanList.isNotEmpty()) {
                tanamanId = tanamanList.first().id
            }
        }

        val selectedTanamanNama = tanamanList.find { it.id == tanamanId }?.nama ?: "Pilih Tanaman"

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Tambah Entri Jurnal") },
            text = {
                val dialogFocusManager = LocalFocusManager.current
                val dialogKeyboardController = LocalSoftwareKeyboardController.current

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .pointerInput(Unit) {
                            detectTapGestures(onTap = {
                                dialogFocusManager.clearFocus()
                                dialogKeyboardController?.hide()
                            })
                        }
                ) {
                    // Plant Dropdown Selection
                    ExposedDropdownMenuBox(
                        expanded = tanamanExpanded,
                        onExpandedChange = { tanamanExpanded = !tanamanExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedTanamanNama,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Pilih Tanaman") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = tanamanExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            isError = tanamanError != null
                        )
                        ExposedDropdownMenu(
                            expanded = tanamanExpanded,
                            onDismissRequest = { tanamanExpanded = false }
                        ) {
                            if (tanamanList.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Belum ada tanaman. Klik untuk Muat Ulang.") },
                                    onClick = { viewModel.fetchTanaman() }
                                )
                            } else {
                                tanamanList.forEach { tan ->
                                    DropdownMenuItem(
                                        text = { Text(tan.nama) },
                                        onClick = {
                                            tanamanId = tan.id
                                            tanamanError = null
                                            tanamanExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    if (tanamanError != null) {
                        Text(tanamanError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    PlantCareDatePickerField(
                        value = tanggal,
                        onValueChange = { tanggal = it },
                        label = "Tanggal Jurnal"
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = tinggiCm,
                        onValueChange = { tinggiCm = it },
                        label = { Text("Tinggi (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = jumlahDaun,
                        onValueChange = { jumlahDaun = it },
                        label = { Text("Jumlah Daun") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Kondisi Tanaman:", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = kondisi == "sehat",
                            onClick = { kondisi = "sehat" },
                            label = { Text("Sehat") }
                        )
                        FilterChip(
                            selected = kondisi == "perlu perhatian",
                            onClick = { kondisi = "perlu perhatian" },
                            label = { Text("Perhatian") }
                        )
                        FilterChip(
                            selected = kondisi == "sakit",
                            onClick = { kondisi = "sakit" },
                            label = { Text("Sakit") }
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = catatan,
                        onValueChange = { catatan = it },
                        label = { Text("Catatan") },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            dialogFocusManager.clearFocus()
                            dialogKeyboardController?.hide()
                        }),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { galleryLauncher.launch("image/*") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (photoUri == null) "Pilih Foto (Opsional)" else "Foto Terpilih")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        dialogFocusManager.clearFocus()
                        dialogKeyboardController?.hide()
                        var valid = true
                        if (tanamanId <= 0) {
                            tanamanError = "Tanaman wajib dipilih"
                            valid = false
                        }
                        if (valid && tanggal.isNotBlank()) {
                            val body = mapOf<String, Any?>(
                                "tanaman_id" to tanamanId,
                                "tanggal" to tanggal,
                                "tinggi_cm" to tinggiCm.toFloatOrNull(),
                                "jumlah_daun" to jumlahDaun.toIntOrNull(),
                                "kondisi" to kondisi,
                                "catatan" to catatan,
                                "foto_path" to compressedPath
                            )
                            viewModel.createJurnal(body) { showAddDialog = false }
                        }
                    },
                    enabled = !isLoading
                ) {
                    if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    else Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    dialogFocusManager.clearFocus()
                    dialogKeyboardController?.hide()
                    showAddDialog = false
                }) { Text("Batal") }
            }
        )
    }
}
