package com.example.pdf

import android.graphics.Paint
import com.example.model.FormKeys
import com.example.model.JenisPinjaman
import com.example.util.IndoFormat

/**
 * Drawers calibrated to exact normalized coordinates of the user's uploaded PDFs:
 * 1. FO-PDL-001 Rev. 01 — APLIKASI PERMOHONAN PINJAMAN PENSIUN (2 pages)
 * 2. FO-BIS-PDV-042 Rev. 00 — PEMBUKAAN REKENING KEANGGOTAAN SIMPANAN & PINJAMAN (1 page)
 * 3. TTU — TANDA TERIMA UANG (1 page, Landscape A4)
 */
object FormDrawersPrimary {

    fun drawAplikasiPage1(ctx: PdfDrawContext) {
        // IDENTITAS PRIBADI
        ctx.drawText(ctx.get(FormKeys.NIK), 0.252f, 0.072f, sizePt = 8.2f, maxWidthN = 0.34f, bold = true)
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.252f, 0.091f, sizePt = 8.4f, maxWidthN = 0.65f, bold = true)
        ctx.drawText(ctx.ttlCombined(), 0.252f, 0.111f, sizePt = 8.0f, maxWidthN = 0.32f)

        // Jenis Kelamin: P / L
        val jk = ctx.upper(FormKeys.JENIS_KELAMIN)
        if (jk == "P") ctx.drawCheck(0.728f, 0.109f, 7.5f, true)
        if (jk == "L") ctx.drawCheck(0.749f, 0.109f, 7.5f, true)

        // Status Kawin checkboxes
        val status = ctx.get(FormKeys.STATUS_KAWIN)
        ctx.drawCheck(0.258f, 0.130f, 8.0f, status.equals("Kawin", true))
        ctx.drawCheck(0.364f, 0.130f, 8.0f, status.equals("Belum Kawin", true))
        ctx.drawCheck(0.484f, 0.130f, 8.0f, status.equals("Cerai Hidup", true))
        ctx.drawCheck(0.604f, 0.130f, 8.0f, status.equals("Cerai Mati", true))

        // Agama checkboxes
        val agama = ctx.get(FormKeys.AGAMA)
        ctx.drawCheck(0.258f, 0.150f, 8.0f, agama.equals("Islam", true))
        ctx.drawCheck(0.364f, 0.150f, 8.0f, agama.equals("Kristen", true))
        ctx.drawCheck(0.484f, 0.150f, 8.0f, agama.equals("Katolik", true))
        ctx.drawCheck(0.604f, 0.150f, 8.0f, agama.equals("Hindu", true))
        ctx.drawCheck(0.729f, 0.150f, 8.0f, agama.equals("Buddha", true) || agama.equals("Budha", true))
        ctx.drawCheck(0.838f, 0.150f, 8.0f, agama.equals("Konghucu", true))

        // Telepon
        ctx.drawText(ctx.get(FormKeys.TELP_RUMAH), 0.300f, 0.171f, sizePt = 7.8f, maxWidthN = 0.25f)
        ctx.drawText(ctx.get(FormKeys.NO_HP), 0.675f, 0.171f, sizePt = 8.0f, maxWidthN = 0.25f, bold = true)

        // Alamat sesuai KTP
        val addrKtp = listOf(
            ctx.get(FormKeys.ALAMAT_KTP),
            ctx.get(FormKeys.RT_RW_KTP).takeIf { it.isNotBlank() }?.let { "RT/RW $it" }.orEmpty(),
            ctx.get(FormKeys.KEL_KTP).takeIf { it.isNotBlank() }?.let { "Kel. $it" }.orEmpty()
        ).filter { it.isNotBlank() }.joinToString(", ")
        ctx.drawText(addrKtp, 0.252f, 0.191f, sizePt = 7.8f, maxWidthN = 0.66f)
        ctx.drawText(ctx.get(FormKeys.KEC_KTP), 0.360f, 0.210f, sizePt = 7.8f, maxWidthN = 0.21f)
        ctx.drawText(ctx.get(FormKeys.KOTA_KTP), 0.715f, 0.210f, sizePt = 7.8f, maxWidthN = 0.20f)
        ctx.drawText(ctx.get(FormKeys.KODE_POS_KTP), 0.360f, 0.228f, sizePt = 7.8f, maxWidthN = 0.21f)
        ctx.drawText(ctx.get(FormKeys.TINGGAL_SEJAK_KTP), 0.715f, 0.228f, sizePt = 7.8f, maxWidthN = 0.20f)

        // Status Tempat Tinggal
        val rumah = ctx.get(FormKeys.STATUS_RUMAH)
        ctx.drawCheck(0.258f, 0.256f, 8.0f, rumah.contains("Pribadi", true) || rumah.contains("Sendiri", true))
        ctx.drawCheck(0.440f, 0.256f, 8.0f, rumah.contains("Dinas", true))
        ctx.drawCheck(0.604f, 0.256f, 8.0f, rumah.contains("Kontrak", true) || rumah.contains("Sewa", true))

        // Alamat sesuai Domisili
        val addrDom = if (ctx.get(FormKeys.DOMISILI_SAMA_KTP) != "false") addrKtp else listOf(
            ctx.get(FormKeys.ALAMAT_DOMISILI),
            ctx.get(FormKeys.RT_RW_DOMISILI).takeIf { it.isNotBlank() }?.let { "RT/RW $it" }.orEmpty(),
            ctx.get(FormKeys.KEL_DOMISILI).takeIf { it.isNotBlank() }?.let { "Kel. $it" }.orEmpty()
        ).filter { it.isNotBlank() }.joinToString(", ")
        ctx.drawText(addrDom, 0.252f, 0.276f, sizePt = 7.8f, maxWidthN = 0.66f)
        ctx.drawText(ctx.domisiliOrKtp(FormKeys.KEC_DOMISILI, FormKeys.KEC_KTP), 0.360f, 0.295f, sizePt = 7.8f, maxWidthN = 0.21f)
        ctx.drawText(ctx.domisiliOrKtp(FormKeys.KOTA_DOMISILI, FormKeys.KOTA_KTP), 0.715f, 0.295f, sizePt = 7.8f, maxWidthN = 0.20f)
        ctx.drawText(ctx.domisiliOrKtp(FormKeys.KODE_POS_DOMISILI, FormKeys.KODE_POS_KTP), 0.360f, 0.314f, sizePt = 7.8f, maxWidthN = 0.21f)
        ctx.drawText(ctx.domisiliOrKtp(FormKeys.TINGGAL_SEJAK_DOMISILI, FormKeys.TINGGAL_SEJAK_KTP), 0.715f, 0.314f, sizePt = 7.8f, maxWidthN = 0.20f)

        // INFORMASI DATA PENSIUN
        ctx.drawText(ctx.get(FormKeys.NOPEN), 0.252f, 0.365f, sizePt = 8.0f, maxWidthN = 0.31f, bold = true)
        ctx.drawText(ctx.get(FormKeys.MITRA_BAYAR), 0.715f, 0.365f, sizePt = 8.0f, maxWidthN = 0.21f, bold = true)
        ctx.drawText(ctx.get(FormKeys.NO_KTPA), 0.252f, 0.384f, sizePt = 7.8f, maxWidthN = 0.31f)
        val gaji = IndoFormat.parseLongSafe(ctx.get(FormKeys.GAJI_PENSIUN))
        if (gaji > 0L) ctx.drawText(IndoFormat.formatRupiah(gaji), 0.742f, 0.384f, sizePt = 7.9f, maxWidthN = 0.18f)
        ctx.drawText(ctx.get(FormKeys.NO_SK_PENSIUN), 0.252f, 0.402f, sizePt = 7.8f, maxWidthN = 0.31f)
        val penerima = ctx.get(FormKeys.NAMA_PENERIMA).ifBlank { ctx.get(FormKeys.NAMA_LENGKAP) }
        ctx.drawText(penerima.uppercase(), 0.715f, 0.402f, sizePt = 7.6f, maxWidthN = 0.21f)
        // Highlight chosen Jenis Pensiun next to line
        val jPens = ctx.get(FormKeys.JENIS_PENSIUN)
        if (jPens.isNotBlank()) {
            ctx.drawText("[$jPens]", 0.425f, 0.421f, sizePt = 7.4f, maxWidthN = 0.20f, bold = true)
        }

        // INFORMASI AHLI WARIS
        ctx.drawText(ctx.get(FormKeys.NIK_AHLI_WARIS), 0.252f, 0.456f, sizePt = 7.8f, maxWidthN = 0.65f)
        ctx.drawText(ctx.upper(FormKeys.NAMA_AHLI_WARIS), 0.252f, 0.475f, sizePt = 8.0f, maxWidthN = 0.65f, bold = true)
        val addrAw = listOf(
            ctx.get(FormKeys.ALAMAT_AHLI_WARIS),
            ctx.get(FormKeys.RT_RW_AW).takeIf { it.isNotBlank() }?.let { "RT/RW $it" }.orEmpty(),
            ctx.get(FormKeys.KEL_AW).takeIf { it.isNotBlank() }?.let { "Kel. $it" }.orEmpty()
        ).filter { it.isNotBlank() }.joinToString(", ")
        ctx.drawText(addrAw, 0.252f, 0.494f, sizePt = 7.7f, maxWidthN = 0.66f)
        ctx.drawText(ctx.get(FormKeys.KEC_AW), 0.360f, 0.513f, sizePt = 7.7f, maxWidthN = 0.21f)
        ctx.drawText(ctx.get(FormKeys.KOTA_AW), 0.715f, 0.513f, sizePt = 7.7f, maxWidthN = 0.20f)
        ctx.drawText(ctx.get(FormKeys.KODE_POS_AW), 0.360f, 0.531f, sizePt = 7.7f, maxWidthN = 0.21f)
        ctx.drawText(ctx.get(FormKeys.TINGGAL_SEJAK_AW), 0.715f, 0.531f, sizePt = 7.7f, maxWidthN = 0.20f)
        // Domisili Ahli Waris (mirrors KTP ahli waris if filled)
        ctx.drawText(addrAw, 0.252f, 0.550f, sizePt = 7.7f, maxWidthN = 0.66f)
        ctx.drawText(ctx.get(FormKeys.KEC_AW), 0.360f, 0.569f, sizePt = 7.7f, maxWidthN = 0.21f)
        ctx.drawText(ctx.get(FormKeys.KOTA_AW), 0.715f, 0.569f, sizePt = 7.7f, maxWidthN = 0.20f)
        ctx.drawText(ctx.get(FormKeys.KODE_POS_AW), 0.360f, 0.587f, sizePt = 7.7f, maxWidthN = 0.21f)
        ctx.drawText(ctx.get(FormKeys.TINGGAL_SEJAK_AW), 0.715f, 0.587f, sizePt = 7.7f, maxWidthN = 0.20f)
        ctx.drawText(ctx.get(FormKeys.TELP_AW), 0.300f, 0.606f, sizePt = 7.7f, maxWidthN = 0.25f)
        ctx.drawText(ctx.get(FormKeys.HP_AW), 0.675f, 0.606f, sizePt = 7.8f, maxWidthN = 0.25f)

        // DATA PERMOHONAN PINJAMAN
        val jenis = JenisPinjaman.safeParse(ctx.get(FormKeys.JENIS_PINJAMAN))
        ctx.drawCheck(0.258f, 0.644f, 8.0f, jenis == JenisPinjaman.NEW)
        ctx.drawCheck(0.364f, 0.644f, 8.0f, jenis == JenisPinjaman.TAKE_OVER)
        ctx.drawCheck(0.484f, 0.644f, 8.0f, jenis == JenisPinjaman.TOP_UP)
        ctx.drawCheck(0.604f, 0.644f, 8.0f, jenis == JenisPinjaman.MIKRO)

        val tujuan = ctx.get(FormKeys.TUJUAN_PINJAMAN)
        ctx.drawCheck(0.258f, 0.663f, 8.0f, tujuan.equals("Konsumsi", true))
        ctx.drawCheck(0.364f, 0.663f, 8.0f, tujuan.equals("Modal Kerja", true))
        val isOtherTujuan = tujuan.equals("Lainnya", true) || tujuan.equals("Investasi", true)
        ctx.drawCheck(0.484f, 0.663f, 8.0f, isOtherTujuan)
        if (isOtherTujuan) {
            ctx.drawText(ctx.get(FormKeys.TUJUAN_LAINNYA).ifBlank { tujuan }, 0.560f, 0.665f, sizePt = 7.5f, maxWidthN = 0.35f)
        }

        val plafon = IndoFormat.parseLongSafe(ctx.get(FormKeys.PLAFON))
        if (plafon > 0L) {
            ctx.drawText(IndoFormat.formatRupiah(plafon), 0.275f, 0.684f, sizePt = 8.4f, maxWidthN = 0.45f, bold = true)
            ctx.drawText(IndoFormat.terbilangRupiah(plafon), 0.252f, 0.703f, sizePt = 7.8f, maxWidthN = 0.66f)
        }
        ctx.drawText(ctx.get(FormKeys.JANGKA_WAKTU), 0.285f, 0.722f, sizePt = 8.2f, maxWidthN = 0.08f, bold = true, align = Paint.Align.CENTER)
        val angs = IndoFormat.parseLongSafe(ctx.get(FormKeys.ANGSURAN))
        if (angs > 0L) {
            ctx.drawText(IndoFormat.formatRupiah(angs), 0.275f, 0.740f, sizePt = 8.2f, maxWidthN = 0.30f, bold = true)
        }
        ctx.drawText(ctx.get(FormKeys.NO_REK_OREN), 0.252f, 0.759f, sizePt = 8.2f, maxWidthN = 0.45f, bold = true)
        if (jenis == JenisPinjaman.TAKE_OVER) {
            ctx.drawText(ctx.get(FormKeys.KREDITUR_ASAL), 0.370f, 0.778f, sizePt = 8.0f, maxWidthN = 0.52f, bold = true)
        }

        // Signature date & Anggota block
        val (d, m, y) = IndoFormat.splitDate(ctx.get(FormKeys.TGL_SURAT))
        ctx.drawText(ctx.get(FormKeys.KOTA_SURAT), 0.335f, 0.840f, sizePt = 8.0f, maxWidthN = 0.16f)
        if (d.isNotBlank()) {
            ctx.drawText("$d/$m/$y", 0.506f, 0.840f, sizePt = 7.8f, maxWidthN = 0.10f)
        }
        ctx.drawSignatureBox(FormKeys.SIG_NASABAH, 0.370f, 0.865f, 0.555f, 0.918f, strokePt = 1.3f)
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.382f, 0.924f, sizePt = 7.8f, maxWidthN = 0.22f, bold = true)
        ctx.drawText(ctx.get(FormKeys.NOPEN), 0.382f, 0.938f, sizePt = 7.8f, maxWidthN = 0.22f)
    }

    fun drawAplikasiPage2(ctx: PdfDrawContext) {
        // PERNYATAAN DAN PEMBERIAN KUASA
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.175f, 0.128f, sizePt = 8.4f, maxWidthN = 0.60f, bold = true)
        ctx.drawText(ctx.ttlCombined(), 0.175f, 0.146f, sizePt = 8.2f, maxWidthN = 0.60f)
        ctx.drawText(ctx.fullAlamatKtp(), 0.175f, 0.164f, sizePt = 8.0f, maxWidthN = 0.72f)
        ctx.drawText(ctx.get(FormKeys.NIK), 0.175f, 0.181f, sizePt = 8.2f, maxWidthN = 0.40f, bold = true)

        val (d, m, y) = IndoFormat.splitDate(ctx.get(FormKeys.TGL_SURAT))
        ctx.drawText(ctx.get(FormKeys.KOTA_SURAT), 0.145f, 0.440f, sizePt = 8.0f, maxWidthN = 0.17f)
        if (d.isNotBlank()) ctx.drawText("$d/$m/$y", 0.312f, 0.440f, sizePt = 8.0f, maxWidthN = 0.10f)

        // Anggota
        ctx.drawSignatureBox(FormKeys.SIG_NASABAH, 0.200f, 0.468f, 0.385f, 0.522f, strokePt = 1.3f)
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.185f, 0.533f, sizePt = 7.8f, maxWidthN = 0.26f, bold = true)
        ctx.drawText(ctx.get(FormKeys.NOPEN), 0.185f, 0.548f, sizePt = 7.8f, maxWidthN = 0.26f)

        // KSP Nusantara
        ctx.drawSignatureBox(FormKeys.SIG_PETUGAS, 0.595f, 0.468f, 0.775f, 0.522f, strokePt = 1.3f)
        ctx.drawText(ctx.upper(FormKeys.PETUGAS_NAMA), 0.578f, 0.533f, sizePt = 7.8f, maxWidthN = 0.26f, bold = true)
        ctx.drawText(ctx.get(FormKeys.PETUGAS_NIK), 0.578f, 0.548f, sizePt = 7.8f, maxWidthN = 0.26f)
    }

    fun drawPembukaanRekPage1(ctx: PdfDrawContext) {
        // Header box right corner
        ctx.drawText(ctx.get(FormKeys.TGL_PEMBUKAAN).ifBlank { ctx.get(FormKeys.TGL_SURAT) }, 0.835f, 0.015f, 6.2f, 0.14f)
        ctx.drawText(ctx.get(FormKeys.NO_REK_OREN), 0.835f, 0.024f, 6.2f, 0.14f)
        ctx.drawText(ctx.get(FormKeys.NO_REK_KREDIT), 0.835f, 0.032f, 6.2f, 0.14f)
        ctx.drawText(ctx.get(FormKeys.NO_ANGGOTA), 0.835f, 0.041f, 6.2f, 0.14f)
        ctx.drawText(ctx.get(FormKeys.NO_PK), 0.835f, 0.049f, 6.2f, 0.14f)

        // DATA ANGGOTA
        val layanan = ctx.get(FormKeys.JENIS_LAYANAN)
        ctx.drawCheck(0.184f, 0.075f, 6.5f, layanan.contains("Pensiun", true))
        ctx.drawCheck(0.292f, 0.075f, 6.5f, layanan.contains("Mikro", true))
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.175f, 0.091f, 6.8f, 0.44f, bold = true)
        ctx.drawText(ctx.upper(FormKeys.NAMA_PASANGAN), 0.752f, 0.091f, 6.6f, 0.20f)
        val nopenNik = listOf(ctx.get(FormKeys.NOPEN), ctx.get(FormKeys.NIK)).filter { it.isNotBlank() }.joinToString(" / ")
        ctx.drawText(nopenNik, 0.175f, 0.105f, 6.4f, 0.44f)
        ctx.drawText(ctx.upper(FormKeys.NAMA_IBU_KANDUNG), 0.752f, 0.105f, 6.4f, 0.16f)

        // Agama & JK
        val agama = ctx.get(FormKeys.AGAMA)
        ctx.drawCheck(0.184f, 0.120f, 6.2f, agama.equals("Islam", true))
        ctx.drawCheck(0.241f, 0.120f, 6.2f, agama.equals("Katolik", true))
        ctx.drawCheck(0.305f, 0.120f, 6.2f, agama.equals("Kristen", true))
        ctx.drawCheck(0.365f, 0.120f, 6.2f, agama.equals("Hindu", true))
        ctx.drawCheck(0.422f, 0.120f, 6.2f, agama.contains("Bud", true))
        val jk = ctx.upper(FormKeys.JENIS_KELAMIN)
        ctx.drawCheck(0.768f, 0.120f, 6.2f, jk == "L")
        ctx.drawCheck(0.824f, 0.120f, 6.2f, jk == "P")

        // TTL & Tanggungan
        ctx.drawText(ctx.get(FormKeys.TEMPAT_LAHIR), 0.175f, 0.135f, 6.4f, 0.18f)
        val (bd, bm, by) = IndoFormat.splitDate(ctx.get(FormKeys.TGL_LAHIR))
        if (bd.isNotBlank()) ctx.drawSpacedChars(bd, 0.370f, 0.135f, 0.014f, 6.2f)
        if (bm.isNotBlank()) ctx.drawSpacedChars(bm, 0.404f, 0.135f, 0.014f, 6.2f)
        if (by.isNotBlank()) ctx.drawSpacedChars(by, 0.436f, 0.135f, 0.014f, 6.2f)
        ctx.drawText(ctx.get(FormKeys.JUMLAH_TANGGUNGAN), 0.762f, 0.135f, 6.4f, 0.04f)

        // Identitas & No Kartu
        val jenisId = ctx.get(FormKeys.JENIS_IDENTITAS)
        ctx.drawCheck(0.184f, 0.148f, 6.2f, jenisId.equals("KTP", true))
        ctx.drawCheck(0.233f, 0.148f, 6.2f, jenisId.equals("SIM", true))
        ctx.drawCheck(0.281f, 0.148f, 6.2f, jenisId.equals("PASPOR", true))
        ctx.drawText(ctx.get(FormKeys.NIK), 0.752f, 0.149f, 6.4f, 0.21f, bold = true)

        // Status Kawin & Masa Berlaku
        val status = ctx.get(FormKeys.STATUS_KAWIN)
        ctx.drawCheck(0.184f, 0.160f, 6.2f, status.equals("Belum Kawin", true))
        ctx.drawCheck(0.281f, 0.160f, 6.2f, status.equals("Kawin", true))
        ctx.drawCheck(0.351f, 0.160f, 6.2f, status.contains("Cerai", true))
        ctx.drawText(ctx.get(FormKeys.MASA_BERLAKU_KTP), 0.752f, 0.160f, 6.0f, 0.15f)

        // Alamat KTP
        ctx.drawText(ctx.get(FormKeys.ALAMAT_KTP), 0.175f, 0.173f, 6.2f, 0.34f)
        ctx.drawText(ctx.get(FormKeys.RT_RW_KTP), 0.562f, 0.173f, 6.0f, 0.07f)
        ctx.drawText(ctx.get(FormKeys.KEL_KTP), 0.692f, 0.173f, 6.0f, 0.11f)
        ctx.drawText(ctx.get(FormKeys.KEC_KTP), 0.858f, 0.173f, 6.0f, 0.11f)
        ctx.drawText(ctx.get(FormKeys.KOTA_KTP), 0.692f, 0.184f, 6.0f, 0.12f)
        ctx.drawText(ctx.get(FormKeys.KODE_POS_KTP), 0.865f, 0.184f, 6.0f, 0.09f)

        // Pendidikan, Kewarganegaraan, NPWP
        val pend = ctx.get(FormKeys.PENDIDIKAN)
        ctx.drawCheck(0.184f, 0.197f, 6.0f, pend.equals("SD", true))
        ctx.drawCheck(0.233f, 0.197f, 6.0f, pend.equals("SMP", true))
        ctx.drawCheck(0.281f, 0.197f, 6.0f, pend.equals("SMU", true) || pend.equals("SMA", true))
        ctx.drawCheck(0.335f, 0.197f, 6.0f, pend.contains("D3", true) || pend.contains("Diploma", true))
        ctx.drawCheck(0.405f, 0.197f, 6.0f, pend.contains("S1", true) || pend.contains("S-1", true))
        ctx.drawCheck(0.752f, 0.197f, 6.0f, ctx.get(FormKeys.KEWARGANEGARAAN).equals("WNI", true))
        ctx.drawText(ctx.get(FormKeys.NPWP), 0.185f, 0.212f, 6.2f, 0.38f)

        // Alamat Domisili
        ctx.drawText(ctx.domisiliOrKtp(FormKeys.ALAMAT_DOMISILI, FormKeys.ALAMAT_KTP), 0.175f, 0.226f, 6.2f, 0.34f)
        ctx.drawText(ctx.domisiliOrKtp(FormKeys.RT_RW_DOMISILI, FormKeys.RT_RW_KTP), 0.562f, 0.226f, 6.0f, 0.07f)
        ctx.drawText(ctx.domisiliOrKtp(FormKeys.KEL_DOMISILI, FormKeys.KEL_KTP), 0.692f, 0.226f, 6.0f, 0.11f)
        ctx.drawText(ctx.domisiliOrKtp(FormKeys.KEC_DOMISILI, FormKeys.KEC_KTP), 0.858f, 0.226f, 6.0f, 0.11f)
        ctx.drawText(ctx.domisiliOrKtp(FormKeys.KOTA_DOMISILI, FormKeys.KOTA_KTP), 0.692f, 0.238f, 6.0f, 0.12f)
        ctx.drawText(ctx.domisiliOrKtp(FormKeys.KODE_POS_DOMISILI, FormKeys.KODE_POS_KTP), 0.865f, 0.238f, 6.0f, 0.09f)

        // Status Rumah, Telp, HP, Email
        val rumah = ctx.get(FormKeys.STATUS_RUMAH)
        ctx.drawCheck(0.184f, 0.251f, 6.0f, rumah.contains("Sendiri", true) || rumah.contains("Pribadi", true))
        ctx.drawCheck(0.346f, 0.251f, 6.0f, rumah.contains("Sewa", true) || rumah.contains("Kontrak", true))
        ctx.drawText(ctx.get(FormKeys.TELP_RUMAH), 0.515f, 0.251f, 6.2f, 0.12f)
        ctx.drawText(ctx.get(FormKeys.NO_HP), 0.690f, 0.251f, 6.2f, 0.22f)
        ctx.drawCheck(0.246f, 0.264f, 6.0f, ctx.get(FormKeys.ALAMAT_SURAT).contains("Identitas", true))
        ctx.drawCheck(0.376f, 0.264f, 6.0f, ctx.get(FormKeys.ALAMAT_SURAT).contains("Domisili", true))
        ctx.drawText(ctx.get(FormKeys.EMAIL), 0.690f, 0.264f, 6.0f, 0.25f)

        // Kontak Darurat / Ahli Waris
        ctx.drawText(ctx.upper(FormKeys.NAMA_AHLI_WARIS), 0.175f, 0.289f, 6.4f, 0.28f, bold = true)
        ctx.drawText(ctx.get(FormKeys.HUBUNGAN_AHLI_WARIS), 0.515f, 0.289f, 6.2f, 0.12f)
        ctx.drawText(ctx.get(FormKeys.HP_AW).ifBlank { ctx.get(FormKeys.TELP_AW) }, 0.720f, 0.289f, 6.2f, 0.22f)
        ctx.drawText(ctx.get(FormKeys.ALAMAT_AHLI_WARIS), 0.175f, 0.303f, 6.0f, 0.34f)
        ctx.drawText(ctx.get(FormKeys.RT_RW_AW), 0.562f, 0.303f, 5.8f, 0.07f)
        ctx.drawText(ctx.get(FormKeys.KEL_AW), 0.692f, 0.303f, 5.8f, 0.11f)
        ctx.drawText(ctx.get(FormKeys.KEC_AW), 0.858f, 0.303f, 5.8f, 0.11f)
        ctx.drawText(ctx.get(FormKeys.KOTA_AW), 0.692f, 0.315f, 5.8f, 0.12f)
        ctx.drawText(ctx.get(FormKeys.KODE_POS_AW), 0.865f, 0.315f, 5.8f, 0.09f)

        // DATA PEKERJAAN
        val pek = ctx.get(FormKeys.PEKERJAAN)
        ctx.drawCheck(0.184f, 0.343f, 6.0f, pek.contains("Negeri", true) || pek.contains("PNS", true) || pek.contains("Pensiun", true))
        ctx.drawCheck(0.292f, 0.343f, 6.0f, pek.contains("Karyawan", true))
        ctx.drawCheck(0.415f, 0.343f, 6.0f, pek.contains("ABRI", true) || pek.contains("TNI", true) || pek.contains("Polri", true))
        ctx.drawCheck(0.528f, 0.343f, 6.0f, pek.contains("Wiraswasta", true))
        val gajiPens = IndoFormat.parseLongSafe(ctx.get(FormKeys.GAJI_PENSIUN))
        val pengh = IndoFormat.parseLongSafe(ctx.get(FormKeys.PENGHASILAN_BULAN)).takeIf { it > 0L } ?: gajiPens
        if (pengh > 0L) ctx.drawText("Rp ${IndoFormat.formatRupiah(pengh)}", 0.175f, 0.358f, 6.2f, 0.25f)
        ctx.drawRupiahAmount(FormKeys.PENGELUARAN_BULAN, 0.545f, 0.358f, 6.2f, 0.22f)
        ctx.drawText(ctx.get(FormKeys.NAMA_INSTANSI), 0.175f, 0.371f, 6.0f, 0.25f)
        ctx.drawText(ctx.get(FormKeys.JENIS_USAHA), 0.545f, 0.371f, 6.0f, 0.28f)
        ctx.drawText(ctx.get(FormKeys.ALAMAT_KANTOR), 0.175f, 0.384f, 6.0f, 0.32f)
        ctx.drawText(ctx.get(FormKeys.JABATAN), 0.175f, 0.422f, 6.0f, 0.25f)

        val sd = ctx.get(FormKeys.SUMBER_DANA)
        ctx.drawCheck(0.205f, 0.435f, 6.0f, sd.contains("Usaha", true))
        ctx.drawCheck(0.440f, 0.435f, 6.0f, sd.contains("Gaji", true) || sd.isBlank())
        ctx.drawCheck(0.322f, 0.449f, 6.0f, ctx.get(FormKeys.TUJUAN_PINJAMAN).contains("Investasi", true))
        ctx.drawCheck(0.440f, 0.449f, 6.0f, ctx.get(FormKeys.TUJUAN_PINJAMAN).contains("Konsumsi", true))

        val gKotor = IndoFormat.parseLongSafe(ctx.get(FormKeys.GAJI_KOTOR)).takeIf { it > 0L } ?: gajiPens
        if (gKotor > 0L) ctx.drawText(IndoFormat.formatRupiah(gKotor), 0.245f, 0.502f, 6.2f, 0.18f)
        ctx.drawRupiahAmount(FormKeys.GAJI_BERSIH, 0.655f, 0.502f, 6.2f, 0.18f)
        ctx.drawRupiahAmount(FormKeys.TOTAL_POTONGAN_GAJI, 0.245f, 0.514f, 6.2f, 0.18f)
        ctx.drawText(ctx.get(FormKeys.NAMA_REFERENSI), 0.760f, 0.593f, 6.0f, 0.20f)

        // KHUSUS ANGGOTA PINJAMAN
        ctx.drawText(ctx.get(FormKeys.KANTOR_BAYAR_MANFAAT), 0.220f, 0.620f, 6.2f, 0.28f)
        ctx.drawText(ctx.get(FormKeys.MITRA_BAYAR), 0.760f, 0.620f, 6.2f, 0.20f)
        ctx.drawText(ctx.get(FormKeys.NO_SK_PENSIUN), 0.220f, 0.633f, 6.2f, 0.28f)
        ctx.drawText(ctx.get(FormKeys.NOPEN), 0.760f, 0.633f, 6.2f, 0.20f, bold = true)
        val jenis = JenisPinjaman.safeParse(ctx.get(FormKeys.JENIS_PINJAMAN))
        ctx.drawCheck(0.236f, 0.646f, 6.2f, jenis != JenisPinjaman.MIKRO)
        ctx.drawCheck(0.295f, 0.646f, 6.2f, jenis == JenisPinjaman.MIKRO)
        val plafon = IndoFormat.parseLongSafe(ctx.get(FormKeys.PLAFON))
        if (plafon > 0L) {
            ctx.drawText(IndoFormat.formatRupiah(plafon), 0.245f, 0.660f, 6.4f, 0.13f, bold = true)
            ctx.drawText(IndoFormat.terbilangRupiah(plafon), 0.432f, 0.660f, 5.8f, 0.30f)
        }
        ctx.drawText(ctx.get(FormKeys.JANGKA_WAKTU), 0.858f, 0.660f, 6.2f, 0.05f, align = Paint.Align.CENTER)

        // Kreditur lain (Take Over)
        if (ctx.get(FormKeys.KREDITUR_ASAL).isNotBlank()) {
            ctx.drawText(ctx.get(FormKeys.KREDITUR_ASAL), 0.155f, 0.686f, 6.0f, 0.12f)
            ctx.drawText(ctx.get(FormKeys.NO_REK_KREDITUR_ASAL), 0.345f, 0.686f, 6.0f, 0.14f)
            ctx.drawRupiahAmount(FormKeys.SISA_ANGSURAN_ASAL, 0.605f, 0.686f, 6.0f, 0.12f)
            ctx.drawText(ctx.get(FormKeys.SISA_TENOR_ASAL), 0.748f, 0.686f, 6.0f, 0.04f, align = Paint.Align.CENTER)
        }
        ctx.drawRupiahAmount(FormKeys.PENGHASILAN_PASANGAN, 0.245f, 0.713f, 6.2f, 0.18f)

        // Rekening pencairan
        val cara = ctx.get(FormKeys.CARA_PENCAIRAN)
        ctx.drawCheck(0.465f, 0.795f, 6.2f, cara.contains("Tunai", true))
        ctx.drawCheck(0.556f, 0.795f, 6.2f, cara.contains("Sendiri", true))
        ctx.drawCheck(0.678f, 0.795f, 6.2f, cara.contains("Pihak Lain", true))
        ctx.drawText(ctx.get(FormKeys.NO_REK_OREN), 0.238f, 0.835f, 6.0f, 0.11f)
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.462f, 0.835f, 5.8f, 0.18f)
        ctx.drawText(ctx.get(FormKeys.REK_PENCAIRAN_BANK).ifBlank { "KSP NUSANTARA" }, 0.770f, 0.835f, 5.8f, 0.18f)

        // Tanda Tangan Pemohon & Petugas + Nota Aplikasi
        val (d, m, y) = IndoFormat.splitDate(ctx.get(FormKeys.TGL_SURAT))
        if (d.isNotBlank()) ctx.drawText("$d / $m / $y", 0.165f, 0.867f, 6.0f, 0.08f)
        ctx.drawSignatureBox(FormKeys.SIG_NASABAH, 0.075f, 0.892f, 0.215f, 0.946f, strokePt = 1.1f)
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.085f, 0.959f, 6.0f, 0.16f, bold = true)

        ctx.drawSignatureBox(FormKeys.SIG_PETUGAS, 0.295f, 0.900f, 0.415f, 0.938f, strokePt = 1.0f)
        ctx.drawText(ctx.get(FormKeys.PETUGAS_NAMA), 0.295f, 0.948f, 5.8f, 0.11f)
        ctx.drawText(ctx.get(FormKeys.TGL_SURAT), 0.295f, 0.959f, 5.8f, 0.11f)
        ctx.drawText(ctx.get(FormKeys.DIPERIKSA_OLEH), 0.455f, 0.948f, 5.8f, 0.11f)
        ctx.drawText(ctx.get(FormKeys.MENGETAHUI_NAMA), 0.610f, 0.948f, 5.8f, 0.11f)

        // Right-side Nota Aplikasi Persetujuan Pinjaman
        if (plafon > 0L) ctx.drawText(IndoFormat.formatRupiah(plafon), 0.868f, 0.888f, 5.8f, 0.10f)
        ctx.drawRupiahAmount(FormKeys.ANGSURAN, 0.868f, 0.898f, 5.8f, 0.10f)
        ctx.drawText(ctx.get(FormKeys.TGL_MULAI), 0.868f, 0.927f, 5.8f, 0.10f)
        ctx.drawText(ctx.get(FormKeys.TGL_JATUH_TEMPO), 0.868f, 0.946f, 5.8f, 0.10f)
    }

    fun drawTtuLandscape(ctx: PdfDrawContext) {
        // A4 LANDSCAPE — TANDA TERIMA UANG
        val totalBersih = FormKeys.computeTotalBersihTtu(ctx.payload)
        if (totalBersih > 0L) {
            ctx.drawText(IndoFormat.formatRupiah(totalBersih), 0.238f, 0.123f, sizePt = 10.5f, maxWidthN = 0.14f, bold = true)
        }
        ctx.drawText(ctx.get(FormKeys.NO_PK), 0.155f, 0.165f, sizePt = 9.5f, maxWidthN = 0.30f, bold = true)

        val rows = listOf(
            FormKeys.PLAFON to 0.203f,
            FormKeys.TTU_ASURANSI to 0.238f,
            FormKeys.TTU_PROVISI to 0.273f,
            FormKeys.TTU_ANGSURAN_DIMUKA to 0.308f,
            FormKeys.TTU_SETORAN_POKOK to 0.343f,
            FormKeys.TTU_SMK to 0.378f,
            FormKeys.TTU_MATERAI to 0.413f,
            FormKeys.TTU_PELUNASAN_BANK to 0.448f,
            FormKeys.TTU_TOPUP_KOPNUS to 0.483f,
            FormKeys.TTU_BLOKIR_ANGSURAN to 0.518f
        )
        rows.forEach { (key, ny) ->
            val amt = IndoFormat.parseLongSafe(ctx.get(key))
            ctx.drawText(
                if (amt > 0L) IndoFormat.formatRupiah(amt) else "-",
                0.312f,
                ny,
                sizePt = 10.0f,
                maxWidthN = 0.20f,
                bold = key == FormKeys.PLAFON
            )
        }

        // Giant Total Bersih Penerimaan
        if (totalBersih > 0L) {
            ctx.drawText(
                "${IndoFormat.formatRupiah(totalBersih)},-",
                0.200f,
                0.652f,
                sizePt = 30.0f,
                maxWidthN = 0.60f,
                bold = true
            )
            ctx.drawText(
                IndoFormat.terbilangRupiah(totalBersih),
                0.175f,
                0.703f,
                sizePt = 10.2f,
                maxWidthN = 0.72f,
                bold = true
            )
        }

        // Kota & tanggal
        val kota = ctx.get(FormKeys.KOTA_SURAT)
        if (kota.isNotBlank() && !kota.equals("Muara Bungo", true)) {
            ctx.eraseRect(0.095f, 0.790f, 0.240f, 0.818f)
            ctx.drawText("$kota, ${IndoFormat.formatDateLong(ctx.get(FormKeys.TGL_SURAT))}", 0.100f, 0.808f, 9.2f, 0.26f)
        } else {
            ctx.drawText(IndoFormat.formatDateLong(ctx.get(FormKeys.TGL_SURAT)), 0.168f, 0.808f, 9.2f, 0.20f)
        }

        // Signatures
        ctx.drawSignatureBox(FormKeys.SIG_PETUGAS, 0.100f, 0.848f, 0.220f, 0.910f, strokePt = 1.4f)
        ctx.drawText(ctx.upper(FormKeys.PETUGAS_NAMA), 0.155f, 0.922f, 8.8f, 0.14f, bold = true, align = Paint.Align.CENTER)

        val mengetahui = ctx.upper(FormKeys.MENGETAHUI_NAMA)
        if (mengetahui.isNotBlank() && mengetahui != "JON EKA SAPUTRA") {
            ctx.eraseRect(0.305f, 0.902f, 0.455f, 0.930f)
            ctx.drawText("($mengetahui)", 0.378f, 0.922f, 8.8f, 0.16f, bold = true, align = Paint.Align.CENTER)
        }

        ctx.drawSignatureBox(FormKeys.SIG_NASABAH, 0.675f, 0.848f, 0.815f, 0.910f, strokePt = 1.4f)
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.742f, 0.922f, 8.8f, 0.18f, bold = true, align = Paint.Align.CENTER)
    }
}
