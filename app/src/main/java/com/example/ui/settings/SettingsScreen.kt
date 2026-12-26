package com.example.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.model.BranchDefaults
import com.example.ui.components.FormTextField
import com.example.ui.components.SectionCard
import com.example.ui.theme.KopnusNavy
import com.example.ui.theme.PosOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    defaults: BranchDefaults,
    onSaveDefaults: (BranchDefaults) -> Unit
) {
    var kotaCabang by remember { mutableStateOf(defaults.kotaCabang) }
    var namaCabang by remember { mutableStateOf(defaults.namaCabang) }
    // 1. AO
    var aoNama by remember { mutableStateOf(defaults.petugasNama) }
    var aoNik by remember { mutableStateOf(defaults.petugasNik) }
    // 2. Admin
    var adminNama by remember { mutableStateOf(defaults.diperiksaOleh) }
    var adminNik by remember { mutableStateOf(defaults.adminNik) }
    // 3. CCO (Mutasi)
    var ccoNama by remember { mutableStateOf(defaults.ccoNama) }
    var ccoNik by remember { mutableStateOf(defaults.ccoNik) }
    // 4. Kepala Cabang
    var kacabNama by remember { mutableStateOf(defaults.mengetahuiNama.ifBlank { defaults.kacabNama }) }
    var kacabJabatan by remember { mutableStateOf(defaults.mengetahuiJabatan.ifBlank { "Kepala Kantor Cabang" }) }
    var kacabNoRek by remember { mutableStateOf(defaults.kacabNoRek) }

    LaunchedEffect(defaults) {
        kotaCabang = defaults.kotaCabang
        namaCabang = defaults.namaCabang
        aoNama = defaults.petugasNama
        aoNik = defaults.petugasNik
        adminNama = defaults.diperiksaOleh
        adminNik = defaults.adminNik
        ccoNama = defaults.ccoNama
        ccoNik = defaults.ccoNik
        kacabNama = defaults.mengetahuiNama.ifBlank { defaults.kacabNama }
        kacabJabatan = defaults.mengetahuiJabatan.ifBlank { "Kepala Kantor Cabang" }
        kacabNoRek = defaults.kacabNoRek
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pengaturan Cabang") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = KopnusNavy,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionCard(
                    title = "Identitas Cabang",
                    subtitle = "Otomatis dipakai sebagai kota & cabang penandatanganan di semua berkas.",
                    icon = Icons.Rounded.Business
                ) {
                    FormTextField(
                        label = "Kota Penandatanganan",
                        value = kotaCabang,
                        onValueChange = { kotaCabang = it },
                        placeholder = "Contoh: Muara Bungo",
                        capitalization = KeyboardCapitalization.Words
                    )
                    FormTextField(
                        label = "Nama Cabang KSP Nusantara",
                        value = namaCabang,
                        onValueChange = { namaCabang = it },
                        placeholder = "Contoh: Muara Bungo",
                        capitalization = KeyboardCapitalization.Words
                    )
                }
            }

            item {
                SectionCard(
                    title = "1. AO (Account Officer)",
                    subtitle = "Tercetak di: Aplikasi hal. 2, Blokir Pencairan hal. 2, Pembukaan Rek, & TTU (Yang Menyerahkan).",
                    icon = Icons.Rounded.Badge
                ) {
                    FormTextField(
                        label = "Nama AO",
                        value = aoNama,
                        onValueChange = { aoNama = it },
                        capitalization = KeyboardCapitalization.Words
                    )
                    FormTextField(
                        label = "NIK / NIP AO",
                        value = aoNik,
                        onValueChange = { aoNik = it },
                        mono = true
                    )
                }
            }

            item {
                SectionCard(
                    title = "2. Admin",
                    subtitle = "Tercetak di: Kolom Diperiksa pada Formulir Pembukaan Rekening.",
                    icon = Icons.Rounded.AdminPanelSettings
                ) {
                    FormTextField(
                        label = "Nama Admin",
                        value = adminNama,
                        onValueChange = { adminNama = it },
                        capitalization = KeyboardCapitalization.Words
                    )
                    FormTextField(
                        label = "NIK / NIP Admin (opsional)",
                        value = adminNik,
                        onValueChange = { adminNik = it },
                        mono = true
                    )
                }
            }

            item {
                SectionCard(
                    title = "3. CCO (Petugas Mutasi)",
                    subtitle = "PIC khusus berkas yang memerlukan Mutasi Taspen atau Mutasi ASABRI (gaji belum di Kantor Pos).",
                    icon = Icons.Rounded.SwapHoriz
                ) {
                    FormTextField(
                        label = "Nama CCO",
                        value = ccoNama,
                        onValueChange = { ccoNama = it },
                        capitalization = KeyboardCapitalization.Words
                    )
                    FormTextField(
                        label = "NIK / NIP CCO (opsional)",
                        value = ccoNik,
                        onValueChange = { ccoNik = it },
                        mono = true
                    )
                }
            }

            item {
                SectionCard(
                    title = "4. Kepala Cabang",
                    subtitle = "Tercetak di: Pembukaan Rek (Disetujui), TTU (Mengetahui — otomatis mengganti nama tercetak), & SPM Dantal (tujuan transfer Take Over).",
                    icon = Icons.Rounded.ManageAccounts
                ) {
                    FormTextField(
                        label = "Nama Kepala Cabang",
                        value = kacabNama,
                        onValueChange = { kacabNama = it },
                        placeholder = "Nama Kepala Cabang aktif",
                        capitalization = KeyboardCapitalization.Characters
                    )
                    FormTextField(
                        label = "Jabatan",
                        value = kacabJabatan,
                        onValueChange = { kacabJabatan = it },
                        placeholder = "Kepala Kantor Cabang",
                        capitalization = KeyboardCapitalization.Words
                    )
                    FormTextField(
                        label = "No. Rekening Kacab (Transfer Dantal)",
                        value = kacabNoRek,
                        onValueChange = { kacabNoRek = it },
                        mono = true
                    )
                }
            }

            item {
                Button(
                    onClick = {
                        onSaveDefaults(
                            BranchDefaults(
                                kotaCabang = kotaCabang,
                                namaCabang = namaCabang,
                                petugasNama = aoNama,
                                petugasNik = aoNik,
                                diperiksaOleh = adminNama,
                                adminNik = adminNik,
                                ccoNama = ccoNama,
                                ccoNik = ccoNik,
                                mengetahuiNama = kacabNama,
                                mengetahuiJabatan = kacabJabatan.ifBlank { "Kepala Kantor Cabang" },
                                kacabNama = kacabNama,
                                kacabNoRek = kacabNoRek
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PosOrange),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_branch_defaults_button")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Simpan Pengaturan Cabang")
                }
            }

            item {
                SectionCard(
                    title = "Jika Ada Pergantian Petugas",
                    subtitle = "Cukup perbarui nama di posisi yang berganti.",
                    icon = Icons.Rounded.Business
                ) {
                    Text(
                        text = "Semua pengajuan baru otomatis memakai AO, Admin, CCO, dan Kepala Cabang terbaru. Berkas lama yang sudah dicetak tetap menyimpan nama petugas saat berkas itu dibuat. Untuk draf lama yang belum dicetak, tekan \"Gunakan Petugas Cabang Terbaru\" di langkah Tanda Tangan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                SectionCard(
                    title = "Penyimpanan Offline",
                    subtitle = "Aplikasi berjalan 100% tanpa internet dan tanpa login.",
                    icon = Icons.Rounded.Storage
                ) {
                    Text(
                        text = "Seluruh data pengajuan nasabah, tanda tangan digital, template 14 formulir PDF A4, dan kalibrasi printer tersimpan lokal secara privat di perangkat ini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
