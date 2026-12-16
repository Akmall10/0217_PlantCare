package com.example.plantcare.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.example.plantcare.ui.components.ConfirmDeleteDialog
import com.example.plantcare.ui.components.PlantCareSearchBar
import com.example.plantcare.data.model.JenisPerawatan
import com.example.plantcare.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JenisPerawatanScreen(viewModel: MainViewModel) {
    val jenisPerawatanList by viewModel.jenisPerawatanList.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var editingJenis by remember { mutableStateOf<JenisPerawatan?>(null) }
    var deleteJenisId by remember { mutableStateOf<Int?>(null) }

    var nama by remember { mutableStateOf("") }
    var satuan by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(searchQuery) {
        viewModel.fetchJenisPerawatan(searchQuery.ifEmpty { null })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Jenis Perawatan") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            if (userRole == "admin") {
                FloatingActionButton(onClick = {
                    editingJenis = null
                    nama = ""
                    satuan = ""
                    deskripsi = ""
                    showDialog = true
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Jenis Perawatan")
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
                placeholder = "Cari jenis perawatan..."
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (jenisPerawatanList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Belum ada jenis perawatan.")
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(jenisPerawatanList) { jp ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(jp.nama, style = MaterialTheme.typography.titleMedium)
                                    if (!jp.deskripsi.isNullOrEmpty()) {
                                        Text(jp.deskripsi, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    if (!jp.satuan.isNullOrEmpty()) {
                                        Text("Satuan: ${jp.satuan}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                if (userRole == "admin") {
                                    IconButton(onClick = {
                                        editingJenis = jp
                                        nama = jp.nama
                                        satuan = jp.satuan ?: ""
                                        deskripsi = jp.deskripsi ?: ""
                                        showDialog = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Ubah", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { deleteJenisId = jp.id }) {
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

    if (deleteJenisId != null) {
        ConfirmDeleteDialog(
            title = "Hapus Jenis Perawatan",
            message = "Yakin ingin menghapus jenis perawatan ini? (Jika masih terikat dengan jadwal, penghapusan akan ditolak).",
            onConfirm = {
                val id = deleteJenisId!!
                deleteJenisId = null
                viewModel.deleteJenisPerawatan(id)
            },
            onDismiss = { deleteJenisId = null }
        )
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (editingJenis == null) "Tambah Jenis Perawatan" else "Ubah Jenis Perawatan") },
            text = {
                Column {
                    OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Jenis Perawatan") })
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = satuan, onValueChange = { satuan = it }, label = { Text("Satuan (mis: ml, gram)") })
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = deskripsi, onValueChange = { deskripsi = it }, label = { Text("Deskripsi") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (nama.isNotBlank()) {
                        if (editingJenis == null) {
                            viewModel.createJenisPerawatan(nama, satuan, deskripsi) { showDialog = false }
                        } else {
                            viewModel.updateJenisPerawatan(editingJenis!!.id, nama, satuan, deskripsi) { showDialog = false }
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Batal") }
            }
        )
    }
}
