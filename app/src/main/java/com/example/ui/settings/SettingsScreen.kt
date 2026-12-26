package com.example.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.model.BranchDefaults
import com.example.model.PdfFontOption
import com.example.model.PdfInkColor
import com.example.ui.components.FormTextField
import com.example.ui.components.PdfFontPickerContent
import com.example.ui.components.SectionCard
import com.example.ui.components.SignatureSlotCard
import com.example.ui.theme.KopnusNavy
import com.example.ui.theme.KopnusNavyDark
import com.example.ui.theme.KopnusNavyMid
import com.example.ui.theme.PosOrange
import com.example.ui.theme.PosOrangeBright
import com.example.ui.theme.PosOrangeContainer
import com.example.ui.theme.PosOrangeDark

@Composable
fun SettingsScreen(
    defaults: BranchDefaults,
    selectedFont: PdfFontOption,
    selectedInk: PdfInkColor,
    onSelectFont: (PdfFontOption) -> Unit,
    onSelectInk: (PdfInkColor) -> Unit,
    onOpenAbout: () -> Unit,
    onSaveDefaults: (BranchDefaults) -> Unit
) {
    var kotaCabang by remember { mutableStateOf(defaults.kotaCabang) }
    var namaCabang by remember { mutableStateOf(defaults.namaCabang) }
    // 1. AO
    var aoNama by remember { mutableStateOf(defaults.petugasNama) }
    var aoNik by remember { mutableStateOf(defaults.petugasNik) }
    var aoSignature by remember { mutableStateOf(defaults.aoSignature) }
    // 2. Admin
    var adminNama by remember { mutableStateOf(defaults.diperiksaOleh) }
    var adminNik by remember { mutableStateOf(defaults.adminNik) }
    var adminSignature by remember { mutableStateOf(defaults.adminSignature) }
    // 3. CCO (Mutasi)
    var ccoNama by remember { mutableStateOf(defaults.ccoNama) }
    var ccoNik by remember { mutableStateOf(defaults.ccoNik) }
    // 4. Kepala Cabang
    var kacabNama by remember { mutableStateOf(defaults.mengetahuiNama.ifBlank { defaults.kacabNama }) }
    var kacabNik by remember { mutableStateOf(defaults.kacabNik) }
    var kacabJabatan by remember { mutableStateOf(defaults.mengetahuiJabatan.ifBlank { "Kepala Kantor Cabang" }) }
    var kacabNoRek by remember { mutableStateOf(defaults.kacabNoRek) }
    var kacabSignature by remember { mutableStateOf(defaults.kacabSignature) }

    LaunchedEffect(defaults) {
        kotaCabang = defaults.kotaCabang
        namaCabang = defaults.namaCabang
        aoNama = defaults.petugasNama
        aoNik = defaults.petugasNik
        aoSignature = defaults.aoSignature
        adminNama = defaults.diperiksaOleh
        adminNik = defaults.adminNik
        adminSignature = defaults.adminSignature
        ccoNama = defaults.ccoNama
        ccoNik = defaults.ccoNik
        kacabNama = defaults.mengetahuiNama.ifBlank { defaults.kacabNama }
        kacabNik = defaults.kacabNik
        kacabJabatan = defaults.mengetahuiJabatan.ifBlank { "Kepala Kantor Cabang" }
        kacabNoRek = defaults.kacabNoRek
        kacabSignature = defaults.kacabSignature
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Modern gradient Navy header matching HomeScreen
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    .background(Brush.linearGradient(listOf(KopnusNavyDark, KopnusNavy, KopnusNavyMid)))
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(PosOrange.copy(alpha = 0.28f), Color.Transparent),
                                center = Offset(size.width * 0.94f, size.height * 0.2f),
                                radius = size.width * 0.50f
                            ),
                            radius = size.width * 0.50f,
                            center = Offset(size.width * 0.94f, size.height * 0.2f)
                        )
                        drawRect(
                            brush = Brush.horizontalGradient(listOf(PosOrange, PosOrangeBright, Color.Transparent)),
                            topLeft = Offset(0f, size.height - 4.dp.toPx()),
                            size = Size(size.width, 4.dp.toPx())
                        )
                    }
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Pengaturan Cabang",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Atur identitas, NIP petugas, dan contoh tanda tangan bersih otomatis untuk semua berkas A4.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.80f)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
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
                        subtitle = "Tercetak di: Pembukaan Rekening (Petugas kolom 1), Blokir Pencairan hal. 2, & TTU (Yang Menyerahkan).",
                        icon = Icons.Rounded.Badge,
                        accentOrange = true
                    ) {
                        FormTextField(
                            label = "Nama AO",
                            value = aoNama,
                            onValueChange = { aoNama = it },
                            capitalization = KeyboardCapitalization.Words
                        )
                        FormTextField(
                            label = "NIP / NIK AO",
                            value = aoNik,
                            onValueChange = { aoNik = it },
                            mono = true
                        )
                        SignatureSlotCard(
                            label = "Tanda Tangan AO",
                            subtitle = "Pilih foto dari galeri untuk hapus latar otomatis atau gambar langsung.",
                            encoded = aoSignature,
                            onSave = { aoSignature = it },
                            testTagPrefix = "settings_ao_sig"
                        )
                    }
                }

                item {
                    SectionCard(
                        title = "2. Admin",
                        subtitle = "Tercetak di: Pembukaan Rek (Diperiksa), Beda Identitas (Mengetahui — tengah), & TTPJ (Yang Menerima — tengah).",
                        icon = Icons.Rounded.AdminPanelSettings
                    ) {
                        FormTextField(
                            label = "Nama Admin",
                            value = adminNama,
                            onValueChange = { adminNama = it },
                            capitalization = KeyboardCapitalization.Words
                        )
                        FormTextField(
                            label = "NIP / NIK Admin (opsional)",
                            value = adminNik,
                            onValueChange = { adminNik = it },
                            mono = true
                        )
                        SignatureSlotCard(
                            label = "Tanda Tangan Admin",
                            subtitle = "Pilih foto dari galeri untuk hapus latar otomatis atau gambar langsung.",
                            encoded = adminSignature,
                            onSave = { adminSignature = it },
                            testTagPrefix = "settings_admin_sig"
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
                            label = "NIP / NIK CCO (opsional)",
                            value = ccoNik,
                            onValueChange = { ccoNik = it },
                            mono = true
                        )
                    }
                }

                item {
                    SectionCard(
                        title = "4. Kepala Cabang",
                        subtitle = "Tercetak di: Aplikasi hal. 2 (KSP Nusantara + NIP), Pembukaan Rek (Disetujui), TTU (Mengetahui), SPM Dantal, Beda Identitas (Menyetujui — kanan), TTPJ (Mengetahui — kanan), & SPK hal. 3.",
                        icon = Icons.Rounded.ManageAccounts,
                        accentOrange = true
                    ) {
                        FormTextField(
                            label = "Nama Kepala Cabang",
                            value = kacabNama,
                            onValueChange = { kacabNama = it },
                            placeholder = "Nama Kepala Cabang aktif",
                            capitalization = KeyboardCapitalization.Characters
                        )
                        FormTextField(
                            label = "NIP / NIK Kepala Cabang",
                            value = kacabNik,
                            onValueChange = { kacabNik = it },
                            placeholder = "Contoh: 0893 25 07 08",
                            helperText = "Otomatis tercetak di bawah nama Kepala Cabang pada Aplikasi hal. 2.",
                            mono = true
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
                        SignatureSlotCard(
                            label = "Tanda Tangan Kepala Cabang",
                            subtitle = "Pilih foto dari galeri untuk hapus latar otomatis atau gambar langsung.",
                            encoded = kacabSignature,
                            onSave = { kacabSignature = it },
                            testTagPrefix = "settings_kacab_sig"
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
                                    kacabNik = kacabNik,
                                    kacabNoRek = kacabNoRek,
                                    aoSignature = aoSignature,
                                    adminSignature = adminSignature,
                                    kacabSignature = kacabSignature
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PosOrange, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("save_branch_defaults_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Simpan Pengaturan & TTD Cabang", fontWeight = FontWeight.Bold)
                    }
                }

                item {
                    SectionCard(
                        title = "Gaya Tulisan & Tinta PDF",
                        subtitle = "Pilih font resmi (Arial, Times New Roman) atau tulisan tangan rapi untuk mengisi formulir A4.",
                        icon = Icons.Rounded.TextFields,
                        accentOrange = true
                    ) {
                        PdfFontPickerContent(
                            selectedFont = selectedFont,
                            selectedInk = selectedInk,
                            onSelectFont = onSelectFont,
                            onSelectInk = onSelectInk
                        )
                    }
                }

                item {
                    SectionCard(
                        title = "Jika Ada Pergantian Petugas",
                        subtitle = "Cukup perbarui nama, NIP, dan tanda tangan di posisi yang berganti.",
                        icon = Icons.Rounded.Business
                    ) {
                        Text(
                            text = "Semua pengajuan baru otomatis memakai AO, Admin, CCO, Kepala Cabang, NIP, dan tanda tangan bersih terbaru. Untuk draf lama yang belum dicetak, tekan \"Gunakan Petugas & TTD Cabang Terbaru\" di langkah Tanda Tangan.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenAbout)
                            .testTag("open_about_app_button"),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, PosOrange.copy(alpha = 0.45f)),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = PosOrangeContainer,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = PosOrangeDark,
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Tentang Aplikasi",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = KopnusNavy
                                )
                                Text(
                                    text = "Cendra Gunawan • AO KopnusPos Muara Bungo",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Buka Tentang Aplikasi",
                                tint = PosOrangeDark
                            )
                        }
                    }
                }

                item {
                    SectionCard(
                        title = "Kompatibel & Penyimpanan Offline",
                        subtitle = "Berjalan 100% offline pada perangkat Android 32-bit & 64-bit.",
                        icon = Icons.Rounded.Storage
                    ) {
                        Text(
                            text = "Seluruh data pengajuan nasabah, contoh tanda tangan (termasuk hasil hapus latar otomatis), template 14 formulir PDF A4, dan kalibrasi printer tersimpan lokal secara privat di perangkat ini.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
