package com.example.plantcare.ui.screens

import android.util.Patterns
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.plantcare.data.model.Kategori
import com.example.plantcare.ui.components.*
import com.example.plantcare.ui.utils.toTanggal
import com.example.plantcare.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(viewModel: MainViewModel, initialEmail: String = "", onNavigateToRegister: () -> Unit) {
    var email by remember { mutableStateOf(initialEmail) }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            if (errorMessage!!.contains("email", ignoreCase = true) || errorMessage == "Email atau password salah" || errorMessage == "Format email tidak valid") {
                emailError = errorMessage
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.clearSuccessMessage()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                focusManager.clearFocus()
                keyboardController?.hide()
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Spa, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))

            Text("PlantCare", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Masuk untuk mengelola dan merawat tanaman Anda", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    if (successMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                        ) {
                            Text(
                                successMessage!!,
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    FormTextField(
                        value = email,
                        onValueChange = { email = it; emailError = null; viewModel.clearError() },
                        label = "Email",
                        leadingIcon = Icons.Default.Email,
                        isError = emailError != null,
                        errorMessage = emailError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    FormTextField(
                        value = password,
                        onValueChange = { password = it; passwordError = null },
                        label = "Password",
                        leadingIcon = Icons.Default.Lock,
                        isError = passwordError != null,
                        errorMessage = passwordError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        }),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = if (passwordVisible) "Sembunyikan Password" else "Tampilkan Password"
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation()
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    if (errorMessage != null && emailError == null) {
                        Text(errorMessage!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 8.dp))
                    }

                    PrimaryButton(
                        text = "Masuk",
                        isLoading = isLoading,
                        onClick = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            var valid = true
                            val trimmedEmail = email.trim()
                            if (trimmedEmail.isBlank()) {
                                emailError = "Email wajib diisi"
                                valid = false
                            } else if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
                                emailError = "Format email tidak valid"
                                valid = false
                            }
                            if (password.isBlank()) {
                                passwordError = "Password wajib diisi"
                                valid = false
                            }
                            if (valid) {
                                viewModel.login(trimmedEmail, password) {}
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onNavigateToRegister) {
                Text("Belum punya akun? Daftar di sini", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(viewModel: MainViewModel, onNavigateToLogin: (String) -> Unit) {
    var nama by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var namaError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    val errorMessage by viewModel.errorMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            if (errorMessage!!.contains("email", ignoreCase = true) || errorMessage == "Email sudah terdaftar" || errorMessage == "Format email tidak valid") {
                emailError = errorMessage
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                focusManager.clearFocus()
                keyboardController?.hide()
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Spa, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))

            Text("Buat Akun Baru", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Daftar untuk mulai merawat dan memantau tanaman Anda", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    FormTextField(
                        value = nama,
                        onValueChange = { nama = it; namaError = null; viewModel.clearError() },
                        label = "Nama Lengkap",
                        leadingIcon = Icons.Default.Person,
                        isError = namaError != null,
                        errorMessage = namaError,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    FormTextField(
                        value = email,
                        onValueChange = { email = it; emailError = null; viewModel.clearError() },
                        label = "Email",
                        leadingIcon = Icons.Default.Email,
                        isError = emailError != null,
                        errorMessage = emailError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    FormTextField(
                        value = password,
                        onValueChange = { password = it; passwordError = null; viewModel.clearError() },
                        label = "Password (min 8 karakter)",
                        leadingIcon = Icons.Default.Lock,
                        isError = passwordError != null,
                        errorMessage = passwordError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        }),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = if (passwordVisible) "Sembunyikan Password" else "Tampilkan Password"
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation()
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    if (errorMessage != null && emailError == null) {
                        Text(errorMessage!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 8.dp))
                    }

                    PrimaryButton(
                        text = "Daftar",
                        isLoading = isLoading,
                        onClick = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            var valid = true
                            val trimmedNama = nama.trim()
                            val trimmedEmail = email.trim()
                            if (trimmedNama.isBlank()) {
                                namaError = "Nama wajib diisi"
                                valid = false
                            }
                            if (trimmedEmail.isBlank()) {
                                emailError = "Email wajib diisi"
                                valid = false
                            } else if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
                                emailError = "Format email tidak valid"
                                valid = false
                            }
                            if (password.isBlank()) {
                                passwordError = "Password wajib diisi"
                                valid = false
                            } else if (password.length < 8) {
                                passwordError = "Password minimal 8 karakter"
                                valid = false
                            }
                            if (valid) {
                                viewModel.register(trimmedNama, trimmedEmail, password) { registeredEmail ->
                                    onNavigateToLogin(registeredEmail)
                                }
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = { onNavigateToLogin("") }) {
                Text("Sudah punya akun? Masuk", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MasterDataScreen(viewModel: MainViewModel) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Kategori", "Jenis Perawatan")

    Column(modifier = Modifier.fillMaxSize()) {
        SecondaryTabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = { Text(title, style = MaterialTheme.typography.titleMedium) }
                )
            }
        }
        Box(modifier = Modifier.fillMaxSize()) {
            if (selectedTabIndex == 0) {
                KategoriScreen(viewModel = viewModel)
            } else {
                JenisPerawatanScreen(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: MainViewModel) {
    val userName by viewModel.userName.collectAsState()
    val jadwalList by viewModel.jadwalList.collectAsState()
    val tanamanList by viewModel.tanamanList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchJadwal(status = "aktif")
        viewModel.fetchTanaman()
    }

    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    val todaySchedules = jadwalList.filter { it.tanggalBerikutnya <= todayStr }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PlantCare - Beranda") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            item {
                // Greeting Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Halo, ${userName.ifEmpty { "Pencinta Tanaman" }}! 🌱",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Mari pantau dan rawat kebunmu hari ini",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Ringkasan Stats Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Spa, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("${tanamanList.size}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            Text("Total Tanaman", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (todaySchedules.isNotEmpty()) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = if (todaySchedules.isNotEmpty()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("${todaySchedules.size}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            Text("Jatuh Tempo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                SectionHeader(title = "Jadwal Perawatan Jatuh Tempo")
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (isLoading) {
                item { LoadingSkeleton() }
            } else if (todaySchedules.isEmpty()) {
                item {
                    EmptyState(
                        title = "Semua Perawatan Selesai! ✨",
                        description = "Tidak ada jadwal perawatan yang jatuh tempo hari ini. Tanaman Anda sehat dan terawat.",
                        icon = Icons.Default.CheckCircle
                    )
                }
            } else {
                items(todaySchedules) { jadwal ->
                    PlantCareCard(
                        title = "${jadwal.jenisPerawatanNama} - ${jadwal.tanamanNama}",
                        subtitle = "Jadwal: ${jadwal.tanggalBerikutnya.toTanggal()} (${jadwal.jamPerawatan ?: "08:00"})",
                        icon = Icons.Default.WaterDrop,
                        iconBgColor = MaterialTheme.colorScheme.errorContainer,
                        iconColor = MaterialTheme.colorScheme.error,
                        actionSlot = {
                            Button(
                                onClick = { viewModel.tandaiSelesaiJadwal(jadwal.id) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Selesai")
                            }
                        }
                    ) {
                        if (!jadwal.catatan.isNullOrEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Catatan: ${jadwal.catatan}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KategoriScreen(viewModel: MainViewModel) {
    val kategoriList by viewModel.kategoriList.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var editingKategori by remember { mutableStateOf<Kategori?>(null) }
    var deleteKategoriId by remember { mutableStateOf<Int?>(null) }

    var nama by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var kebutuhanCahaya by remember { mutableStateOf("sedang") }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(searchQuery) {
        viewModel.fetchKategori(searchQuery.ifEmpty { null })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kategori Tanaman") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            if (userRole == "admin") {
                FloatingActionButton(onClick = {
                    editingKategori = null
                    nama = ""
                    deskripsi = ""
                    kebutuhanCahaya = "sedang"
                    showDialog = true
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Kategori")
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
                placeholder = "Cari kategori..."
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                LoadingSkeleton()
            } else if (kategoriList.isEmpty()) {
                EmptyState(
                    title = "Belum Ada Kategori",
                    description = "Belum ada data kategori tanaman yang tersedia.",
                    icon = Icons.Default.Category
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(kategoriList) { kat ->
                        PlantCareCard(
                            title = kat.nama,
                            subtitle = kat.deskripsi ?: "Tanaman kategori ${kat.nama}",
                            icon = Icons.Default.Category,
                            actionSlot = {
                                if (userRole == "admin") {
                                    Row {
                                        IconButton(onClick = {
                                            editingKategori = kat
                                            nama = kat.nama
                                            deskripsi = kat.deskripsi ?: ""
                                            kebutuhanCahaya = kat.kebutuhanCahaya
                                            showDialog = true
                                        }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Ubah", tint = MaterialTheme.colorScheme.primary)
                                        }
                                        IconButton(onClick = { deleteKategoriId = kat.id }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        ) {
                            Spacer(modifier = Modifier.height(4.dp))
                            StatusChip(status = "Cahaya: ${kat.kebutuhanCahaya}")
                        }
                    }
                }
            }
        }
    }

    if (deleteKategoriId != null) {
        ConfirmDeleteDialog(
            title = "Hapus Kategori",
            message = "Yakin ingin menghapus kategori ini? (Jika masih terikat dengan tanaman, penghapusan akan ditolak).",
            onConfirm = {
                val id = deleteKategoriId!!
                deleteKategoriId = null
                viewModel.deleteKategori(id)
            },
            onDismiss = { deleteKategoriId = null }
        )
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (editingKategori == null) "Tambah Kategori" else "Ubah Kategori") },
            shape = RoundedCornerShape(28.dp),
            text = {
                Column {
                    FormTextField(value = nama, onValueChange = { nama = it }, label = "Nama Kategori")
                    Spacer(modifier = Modifier.height(8.dp))
                    FormTextField(value = deskripsi, onValueChange = { deskripsi = it }, label = "Deskripsi (Opsional)")
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Kebutuhan Cahaya:", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("rendah", "sedang", "tinggi").forEach { cahaya ->
                            FilterChip(
                                selected = kebutuhanCahaya == cahaya,
                                onClick = { kebutuhanCahaya = cahaya },
                                label = { Text(cahaya) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nama.isNotBlank()) {
                            if (editingKategori == null) {
                                viewModel.createKategori(nama, deskripsi, kebutuhanCahaya) { showDialog = false }
                            } else {
                                viewModel.updateKategori(editingKategori!!.id, nama, deskripsi, kebutuhanCahaya) { showDialog = false }
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Batal") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilScreen(viewModel: MainViewModel) {
    val userName by viewModel.userName.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profil Pengguna") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Profile Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = userName.ifEmpty { "Pengguna PlantCare" },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    StatusChip(status = if (userRole == "admin") "ADMINISTRATOR" else "PENGGUNA")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            SectionHeader(title = "Informasi Akun")
            Spacer(modifier = Modifier.height(8.dp))

            // Info Card 1: Nama
            PlantCareCard(
                title = "Nama Lengkap",
                subtitle = userName.ifEmpty { "-" },
                icon = Icons.Default.Person,
                iconBgColor = MaterialTheme.colorScheme.primaryContainer,
                iconColor = MaterialTheme.colorScheme.primary
            )

            // Info Card 2: Peran
            PlantCareCard(
                title = "Hak Akses (Role)",
                subtitle = if (userRole == "admin") "Administrator (Kelola Master Data & Lihat Tanaman)" else "Pengguna (Kelola Tanaman, Jadwal, & Jurnal)",
                icon = Icons.Default.Shield,
                iconBgColor = MaterialTheme.colorScheme.secondaryContainer,
                iconColor = MaterialTheme.colorScheme.secondary
            )

            // Info Card 3: Status
            PlantCareCard(
                title = "Status Akun",
                subtitle = "Aktif & Terautentikasi",
                icon = Icons.Default.CheckCircle,
                iconBgColor = MaterialTheme.colorScheme.primaryContainer,
                iconColor = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(28.dp))

            PrimaryButton(
                text = "Keluar (Logout)",
                onClick = { showLogoutDialog = true },
                containerColor = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Konfirmasi Keluar") },
            text = { Text("Apakah Anda yakin ingin keluar dari akun PlantCare?") },
            shape = RoundedCornerShape(28.dp),
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}
