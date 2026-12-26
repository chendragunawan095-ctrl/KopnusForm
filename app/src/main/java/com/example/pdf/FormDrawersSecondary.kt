package com.example.pdf

import android.graphics.Paint
import com.example.model.FormKeys
import com.example.util.IndoFormat

/**
 * Drawers calibrated to exact normalized coordinates of the remaining 6 uploaded PDFs:
 * 4. BLOKIR INPUTAN — Surat Pernyataan (1 page)
 * 5. BLOKIR PENCAIRAN — Surat Pernyataan & Kuasa Pendebetan (2 pages)
 * 6. DANTAL ANGGOTA — FO-BIS-PDV-057 Rev. 00 (1 page)
 * 7. SPM DANTAL — FO-BIS-PDV-056 Rev. 00 (1 page)
 * 8. MUTASI ASABRI — Form Pengajuan & SP3R (2 pages)
 * 9. MUTASI TASPEN — Permohonan Mutasi (2 pages)
 */
object FormDrawersSecondary {

    fun drawBlokirInputan(ctx: PdfDrawContext) {
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.326f, 0.236f, 9.2f, 0.45f, bold = true)
        ctx.drawText(ctx.get(FormKeys.NOPEN), 0.326f, 0.268f, 9.0f, 0.45f)
        ctx.drawText(ctx.ttlCombined(), 0.326f, 0.300f, 9.0f, 0.45f)
        ctx.drawText(ctx.fullAlamatKtp(), 0.326f, 0.333f, 8.4f, 0.48f)
        ctx.drawText(ctx.get(FormKeys.NIK), 0.326f, 0.366f, 9.0f, 0.45f, bold = true)
        ctx.drawText(ctx.get(FormKeys.NO_REK_OREN), 0.326f, 0.399f, 9.0f, 0.45f, bold = true)

        // Point 1–4 hanya diisi jika benar ada kondisi TBO / nominal blokir
        val hasTboNominal = ctx.get(FormKeys.ADA_TBO) == "true" || FormKeys.computeTotalBlokir(ctx.payload) > 0L
        if (hasTboNominal) {
            val plafon = IndoFormat.parseLongSafe(ctx.get(FormKeys.PLAFON))
            if (plafon > 0L) {
                ctx.drawText(IndoFormat.formatRupiah(plafon), 0.336f, 0.485f, 8.2f, 0.14f, bold = true)
                ctx.drawText(IndoFormat.terbilang(plafon), 0.495f, 0.485f, 7.0f, 0.14f)
            }
            val tboDesc = listOf(ctx.get(FormKeys.TBO_SK_DESC), ctx.get(FormKeys.TBO_NONSK_DESC))
                .filter { it.isNotBlank() }.joinToString(", ")
            ctx.drawText(tboDesc, 0.205f, 0.528f, 7.8f, 0.50f)

            val (d, m, y) = IndoFormat.splitDate(ctx.get(FormKeys.TBO_BATAS_TGL))
            if (d.isNotBlank()) ctx.drawText(d, 0.654f, 0.548f, 8.0f, 0.04f, align = Paint.Align.CENTER)
            if (m.isNotBlank()) ctx.drawText(IndoFormat.monthNameIndo(m), 0.715f, 0.548f, 7.8f, 0.08f, align = Paint.Align.CENTER)
            if (y.isNotBlank()) ctx.drawText(y, 0.805f, 0.548f, 8.0f, 0.07f, align = Paint.Align.CENTER)

            val totalBlokir = FormKeys.computeTotalBlokir(ctx.payload)
            if (totalBlokir > 0L) {
                ctx.drawText(IndoFormat.formatRupiah(totalBlokir), 0.592f, 0.579f, 8.0f, 0.13f, bold = true)
                ctx.drawText(IndoFormat.terbilang(totalBlokir), 0.728f, 0.579f, 6.8f, 0.12f)
            }
        }

        // Signature
        ctx.drawText(ctx.kotaDanTanggalSurat(), 0.095f, 0.692f, 8.6f, 0.24f)
        ctx.drawSignatureBox(FormKeys.SIG_NASABAH, 0.095f, 0.730f, 0.255f, 0.785f, strokePt = 1.4f)
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.095f, 0.800f, 8.6f, 0.26f, bold = true)
    }

    fun drawBlokirPencairanPage1(ctx: PdfDrawContext) {
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.365f, 0.172f, 8.6f, 0.45f, bold = true)
        ctx.drawText(ctx.get(FormKeys.NIK), 0.365f, 0.193f, 8.6f, 0.45f)
        ctx.drawWrapped(ctx.fullAlamatKtp(), 0.365f, 0.214f, 0.46f, lineHeightN = 0.019f, maxLines = 2, sizePt = 8.2f)
        val (bd, bm, by) = IndoFormat.splitDate(ctx.get(FormKeys.TGL_LAHIR))
        ctx.drawText(ctx.get(FormKeys.TEMPAT_LAHIR), 0.422f, 0.251f, 8.2f, 0.14f)
        if (bd.isNotBlank()) ctx.drawText("$bd / $bm / $by", 0.580f, 0.251f, 8.0f, 0.13f)
        ctx.drawText(ctx.get(FormKeys.NOPEN), 0.365f, 0.271f, 8.6f, 0.45f, bold = true)
        val mitraBank = ctx.get(FormKeys.KANTOR_BAYAR_MANFAAT)
        if (mitraBank.isNotBlank() && !mitraBank.contains("POS", true)) {
            ctx.drawText(mitraBank, 0.625f, 0.290f, 8.2f, 0.20f)
        }
        ctx.drawText(ctx.get(FormKeys.NO_HP), 0.365f, 0.310f, 8.6f, 0.45f)

        // Point 1a-e: Loan Details
        ctx.drawText(ctx.get(FormKeys.NO_PK), 0.425f, 0.421f, 8.0f, 0.35f)
        val plafon = IndoFormat.parseLongSafe(ctx.get(FormKeys.PLAFON))
        if (plafon > 0L) {
            ctx.drawText(IndoFormat.formatRupiah(plafon), 0.440f, 0.441f, 8.4f, 0.32f, bold = true)
            ctx.drawText(IndoFormat.terbilang(plafon), 0.440f, 0.460f, 7.6f, 0.36f)
        }
        ctx.drawText(ctx.get(FormKeys.JANGKA_WAKTU), 0.425f, 0.480f, 8.4f, 0.08f)
        ctx.drawText(ctx.get(FormKeys.TGL_MULAI), 0.425f, 0.500f, 8.0f, 0.11f)
        ctx.drawText(ctx.get(FormKeys.TGL_JATUH_TEMPO), 0.570f, 0.500f, 8.0f, 0.12f)
        val angs = IndoFormat.parseLongSafe(ctx.get(FormKeys.ANGSURAN))
        if (angs > 0L) {
            ctx.drawText(IndoFormat.formatRupiah(angs), 0.440f, 0.520f, 8.4f, 0.32f, bold = true)
            ctx.drawText(IndoFormat.terbilang(angs), 0.440f, 0.539f, 7.6f, 0.36f)
        }

        // Point 1f: TBO Docs
        val tboSkDesc = ctx.get(FormKeys.TBO_SK_DESC)
        val tboNonSkDesc = ctx.get(FormKeys.TBO_NONSK_DESC)
        ctx.drawCheck(0.180f, 0.579f, 8.0f, tboSkDesc.isNotBlank())
        ctx.drawText(tboSkDesc, 0.422f, 0.580f, 8.0f, 0.40f)
        ctx.drawCheck(0.180f, 0.598f, 8.0f, tboNonSkDesc.isNotBlank())
        ctx.drawText(tboNonSkDesc, 0.422f, 0.599f, 8.0f, 0.40f)

        // Point 1g: Blokir amounts
        val tboSkNom = IndoFormat.parseLongSafe(ctx.get(FormKeys.TBO_SK_NOMINAL))
        val tboNonSkNom = IndoFormat.parseLongSafe(ctx.get(FormKeys.TBO_NONSK_NOMINAL))
        ctx.drawCheck(0.180f, 0.638f, 8.0f, tboSkNom > 0L)
        if (tboSkNom > 0L) ctx.drawText(IndoFormat.formatRupiah(tboSkNom), 0.440f, 0.639f, 8.2f, 0.30f, bold = true)
        ctx.drawCheck(0.180f, 0.658f, 8.0f, tboNonSkNom > 0L)
        if (tboNonSkNom > 0L) ctx.drawText(IndoFormat.formatRupiah(tboNonSkNom), 0.440f, 0.659f, 8.2f, 0.30f, bold = true)

        // Point 2: Batas Tanggal TBO
        ctx.drawText(IndoFormat.formatDateLong(ctx.get(FormKeys.TBO_BATAS_TGL)), 0.255f, 0.720f, 8.2f, 0.30f, bold = true)
    }

    fun drawBlokirPencairanPage2(ctx: PdfDrawContext) {
        // Point 4: No Rek Oren & Atas Nama
        ctx.drawText(ctx.get(FormKeys.NO_REK_OREN), 0.460f, 0.088f, 8.4f, 0.22f, bold = true)
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.165f, 0.109f, 8.2f, 0.32f, bold = true)

        // Signatures
        ctx.drawSignatureBox(FormKeys.SIG_NASABAH, 0.135f, 0.388f, 0.310f, 0.442f, strokePt = 1.4f)
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.135f, 0.453f, 8.2f, 0.25f, bold = true)
        ctx.drawText(ctx.get(FormKeys.NOPEN), 0.195f, 0.471f, 8.2f, 0.20f)

        ctx.drawRoleSignatureBox(FormKeys.SIG_AO, 0.505f, 0.388f, 0.680f, 0.442f, strokePt = 1.4f)
        ctx.drawText(ctx.upper(FormKeys.PETUGAS_NAMA), 0.505f, 0.453f, 8.2f, 0.25f, bold = true)
        ctx.drawText(ctx.get(FormKeys.PETUGAS_NIK), 0.550f, 0.471f, 8.2f, 0.20f)
    }

    fun drawDantalAnggota(ctx: PdfDrawContext) {
        // Pemohon
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.275f, 0.168f, 8.4f, 0.60f, bold = true)
        ctx.drawText(ctx.ttlCombined(), 0.275f, 0.183f, 8.2f, 0.60f)
        ctx.drawText(ctx.fullAlamatKtp(), 0.275f, 0.198f, 7.8f, 0.62f)
        ctx.drawText(ctx.get(FormKeys.NIK), 0.275f, 0.213f, 8.2f, 0.45f, bold = true)
        ctx.drawText(ctx.get(FormKeys.NOPEN), 0.275f, 0.228f, 8.2f, 0.45f, bold = true)

        // Pasangan (if not Janda/Duda)
        ctx.drawText(ctx.upper(FormKeys.NAMA_PASANGAN), 0.285f, 0.270f, 8.2f, 0.58f)
        ctx.drawText(ctx.get(FormKeys.TTL_PASANGAN), 0.285f, 0.285f, 8.0f, 0.58f)
        ctx.drawText(ctx.get(FormKeys.ALAMAT_PASANGAN).ifBlank { ctx.fullAlamatKtp().takeIf { ctx.get(FormKeys.NAMA_PASANGAN).isNotBlank() }.orEmpty() }, 0.285f, 0.300f, 7.8f, 0.58f)
        ctx.drawText(ctx.get(FormKeys.NIK_PASANGAN), 0.285f, 0.315f, 8.0f, 0.45f)

        // Point 01: Take Over Dantal details
        val bankAsal = ctx.get(FormKeys.KREDITUR_ASAL)
        val nomDantal = IndoFormat.parseLongSafe(ctx.get(FormKeys.DANTAL_NOMINAL))
            .takeIf { it > 0L } ?: IndoFormat.parseLongSafe(ctx.get(FormKeys.TTU_PELUNASAN_BANK))
        ctx.drawText(bankAsal, 0.640f, 0.397f, 7.8f, 0.26f, bold = true)
        if (nomDantal > 0L) {
            ctx.drawText(IndoFormat.formatRupiah(nomDantal), 0.422f, 0.413f, 8.0f, 0.12f, bold = true)
            ctx.drawText(IndoFormat.terbilangRupiah(nomDantal), 0.548f, 0.413f, 6.2f, 0.25f)
        }
        ctx.drawText(IndoFormat.formatDateLong(ctx.get(FormKeys.DANTAL_TGL_PELUNASAN)), 0.318f, 0.428f, 7.8f, 0.16f)

        // Point 02: Rekening Oren
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.295f, 0.474f, 7.6f, 0.22f)
        ctx.drawText(ctx.get(FormKeys.NO_REK_OREN), 0.630f, 0.474f, 7.8f, 0.16f, bold = true)
        ctx.drawText(ctx.get(FormKeys.DANTAL_CABANG), 0.155f, 0.490f, 7.8f, 0.18f)

        // Point 03: Bank Cabang Pelunasan
        ctx.drawText(bankAsal, 0.150f, 0.520f, 7.8f, 0.30f)

        // Signatures
        ctx.drawText(ctx.kotaDanTanggalSurat(), 0.088f, 0.625f, 8.2f, 0.25f)
        ctx.drawSignatureBox(FormKeys.SIG_NASABAH, 0.088f, 0.680f, 0.260f, 0.742f, strokePt = 1.4f)
        ctx.drawText("${ctx.upper(FormKeys.NAMA_LENGKAP)} / ${ctx.get(FormKeys.NOPEN)}", 0.088f, 0.766f, 7.6f, 0.28f, bold = true)

        ctx.drawSignatureBox(FormKeys.SIG_PASANGAN, 0.398f, 0.680f, 0.570f, 0.742f, strokePt = 1.4f)
        ctx.drawText(ctx.upper(FormKeys.NAMA_PASANGAN), 0.400f, 0.766f, 7.6f, 0.24f, bold = true)
    }

    fun drawSpmDantal(ctx: PdfDrawContext) {
        val cabang = ctx.get(FormKeys.DANTAL_CABANG).ifBlank { ctx.get(FormKeys.KOTA_SURAT) }
        val bankAsal = ctx.get(FormKeys.KREDITUR_ASAL)
        val nomDantal = IndoFormat.parseLongSafe(ctx.get(FormKeys.DANTAL_NOMINAL))
            .takeIf { it > 0L } ?: IndoFormat.parseLongSafe(ctx.get(FormKeys.TTU_PELUNASAN_BANK))

        ctx.drawText(cabang, 0.545f, 0.253f, 7.8f, 0.12f)
        ctx.drawText(cabang, 0.506f, 0.292f, 7.8f, 0.11f)

        // Nasabah block
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.295f, 0.333f, 8.2f, 0.55f, bold = true)
        ctx.drawText(ctx.ttlCombined(), 0.295f, 0.348f, 8.0f, 0.55f)
        ctx.drawText(ctx.fullAlamatKtp(), 0.295f, 0.362f, 7.8f, 0.58f)
        ctx.drawText(ctx.get(FormKeys.NIK), 0.295f, 0.376f, 8.0f, 0.40f)
        ctx.drawText(ctx.get(FormKeys.NOPEN), 0.295f, 0.391f, 8.0f, 0.40f, bold = true)
        val plafon = IndoFormat.parseLongSafe(ctx.get(FormKeys.PLAFON))
        if (plafon > 0L) ctx.drawText("Rp ${IndoFormat.formatRupiah(plafon)}", 0.295f, 0.405f, 8.0f, 0.40f, bold = true)
        val tenor = ctx.get(FormKeys.JANGKA_WAKTU)
        if (tenor.isNotBlank()) ctx.drawText("$tenor Bulan", 0.295f, 0.419f, 8.0f, 0.30f)
        if (nomDantal > 0L) ctx.drawText("Rp ${IndoFormat.formatRupiah(nomDantal)}", 0.295f, 0.433f, 8.0f, 0.40f, bold = true)
        ctx.drawText(bankAsal, 0.295f, 0.448f, 8.0f, 0.50f, bold = true)
        ctx.drawText(IndoFormat.formatDateLong(ctx.get(FormKeys.DANTAL_TGL_PELUNASAN)), 0.295f, 0.462f, 8.0f, 0.40f)

        // Transfer rekening tujuan (Kepala Cabang)
        val kacabNama = ctx.upper(FormKeys.DANTAL_TRANSFER_NAMA).ifBlank { ctx.upper(FormKeys.MENGETAHUI_NAMA) }
        val kacabJab = ctx.get(FormKeys.DANTAL_TRANSFER_JABATAN)
            .ifBlank { ctx.get(FormKeys.MENGETAHUI_JABATAN).ifBlank { "Kepala Kantor Cabang" } }
        ctx.drawText(kacabNama, 0.295f, 0.551f, 8.0f, 0.50f, bold = true)
        ctx.drawText(kacabJab, 0.295f, 0.566f, 8.0f, 0.50f)
        ctx.drawText(ctx.get(FormKeys.DANTAL_TRANSFER_NOREK), 0.295f, 0.580f, 8.2f, 0.50f, bold = true)
        if (nomDantal > 0L) ctx.drawText("Rp ${IndoFormat.formatRupiah(nomDantal)}", 0.295f, 0.594f, 8.0f, 0.40f, bold = true)

        // Batas hari SK
        ctx.drawText(ctx.get(FormKeys.DANTAL_BATAS_HARI_SK).ifBlank { "30" }, 0.545f, 0.662f, 7.6f, 0.05f, align = Paint.Align.CENTER)

        // Signatures
        ctx.drawText(ctx.kotaDanTanggalSurat(), 0.118f, 0.805f, 8.0f, 0.24f)
        ctx.drawRoleSignatureBox(FormKeys.SIG_KACAB, 0.118f, 0.835f, 0.270f, 0.895f, strokePt = 1.3f)
        ctx.drawText("$kacabNama - $kacabJab", 0.118f, 0.916f, 7.4f, 0.34f, bold = true)
        ctx.drawRoleSignatureBox(FormKeys.SIG_KACAB, 0.648f, 0.835f, 0.805f, 0.895f, fallbackKey = "", strokePt = 1.3f)
        ctx.drawText("${ctx.upper(FormKeys.MENGETAHUI_NAMA)} - ${ctx.get(FormKeys.MENGETAHUI_JABATAN).ifBlank { "Kepala Kantor Cabang" }}", 0.648f, 0.916f, 7.4f, 0.32f, bold = true)
    }

    fun drawMutasiAsabriPage1(ctx: PdfDrawContext) {
        // A. Jenis Klaim
        val klaim = ctx.upper(FormKeys.ASABRI_JENIS_KLAIM)
        ctx.drawCheck(0.246f, 0.123f, 8.0f, klaim == "THT")
        ctx.drawCheck(0.371f, 0.123f, 8.0f, klaim == "JKK")
        ctx.drawCheck(0.495f, 0.123f, 8.0f, klaim == "JKM")
        ctx.drawCheck(0.610f, 0.123f, 8.0f, klaim == "PENSIUN" || klaim.isBlank())

        // B. Peserta ASABRI
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.340f, 0.249f, 8.2f, 0.48f, bold = true)
        ctx.drawText(ctx.upper(FormKeys.JENIS_KELAMIN), 0.870f, 0.249f, 8.2f, 0.04f, bold = true, align = Paint.Align.CENTER)
        val (bd, bm, by) = IndoFormat.splitDate(ctx.get(FormKeys.TGL_LAHIR))
        if (bd.isNotBlank()) ctx.drawSpacedChars(bd, 0.344f, 0.275f, 0.025f, 8.0f)
        if (bm.isNotBlank()) ctx.drawSpacedChars(bm, 0.422f, 0.275f, 0.025f, 8.0f)
        if (by.isNotBlank()) ctx.drawSpacedChars(by, 0.497f, 0.275f, 0.025f, 8.0f)
        ctx.drawText(ctx.get(FormKeys.NRP_NIP), 0.340f, 0.303f, 8.0f, 0.24f)
        ctx.drawText(ctx.get(FormKeys.NO_KTPA), 0.742f, 0.303f, 8.0f, 0.16f)
        ctx.drawText(ctx.get(FormKeys.KESATUAN), 0.340f, 0.329f, 8.0f, 0.24f)
        ctx.drawText(ctx.get(FormKeys.NO_KTA), 0.742f, 0.329f, 8.0f, 0.16f)

        // C. Pengaju
        ctx.drawText(ctx.upper(FormKeys.NAMA_PENERIMA).ifBlank { ctx.upper(FormKeys.NAMA_LENGKAP) }, 0.340f, 0.382f, 8.2f, 0.48f, bold = true)
        ctx.drawText(ctx.upper(FormKeys.JENIS_KELAMIN), 0.870f, 0.382f, 8.2f, 0.04f, bold = true, align = Paint.Align.CENTER)
        if (bd.isNotBlank()) ctx.drawSpacedChars(bd, 0.344f, 0.409f, 0.025f, 8.0f)
        if (bm.isNotBlank()) ctx.drawSpacedChars(bm, 0.422f, 0.409f, 0.025f, 8.0f)
        if (by.isNotBlank()) ctx.drawSpacedChars(by, 0.497f, 0.409f, 0.025f, 8.0f)
        ctx.drawText(ctx.get(FormKeys.HUBUNGAN_PENERIMA), 0.742f, 0.409f, 7.6f, 0.16f)
        ctx.drawText(ctx.get(FormKeys.ALAMAT_KTP), 0.340f, 0.436f, 7.8f, 0.54f)
        ctx.drawText(ctx.get(FormKeys.KEL_KTP), 0.340f, 0.464f, 7.8f, 0.20f)
        ctx.drawText(ctx.get(FormKeys.KEC_KTP), 0.700f, 0.464f, 7.8f, 0.20f)
        ctx.drawText(ctx.get(FormKeys.KOTA_KTP), 0.340f, 0.491f, 7.8f, 0.20f)
        ctx.drawText(ctx.get(FormKeys.PROV_KTP), 0.700f, 0.491f, 7.8f, 0.20f)
        ctx.drawText(ctx.get(FormKeys.NIK), 0.340f, 0.517f, 8.0f, 0.22f, bold = true)
        ctx.drawText(ctx.get(FormKeys.NO_HP), 0.700f, 0.517f, 8.0f, 0.20f)
        ctx.drawText(ctx.get(FormKeys.ASABRI_JENIS_PENGAJUAN), 0.340f, 0.545f, 7.8f, 0.54f)
        ctx.drawText(ctx.get(FormKeys.NOPEN), 0.700f, 0.594f, 8.0f, 0.20f, bold = true)

        // D. Kantor Bayar
        ctx.drawText(ctx.get(FormKeys.MUTASI_BAYAR_BARU).ifBlank { ctx.get(FormKeys.KANTOR_BAYAR_MANFAAT) }, 0.340f, 0.648f, 8.0f, 0.52f, bold = true)
        ctx.drawText("Simpanan Harian Oren", 0.340f, 0.674f, 7.8f, 0.20f)
        ctx.drawText(ctx.get(FormKeys.NO_REK_OREN), 0.700f, 0.674f, 8.0f, 0.20f, bold = true)

        // Signature
        val (sd, sm, sy) = IndoFormat.splitDate(ctx.get(FormKeys.TGL_SURAT))
        ctx.drawText(ctx.get(FormKeys.KOTA_SURAT), 0.695f, 0.742f, 7.8f, 0.12f)
        if (sd.isNotBlank()) ctx.drawText("$sd ${IndoFormat.monthNameIndo(sm)}", 0.805f, 0.742f, 7.0f, 0.06f)
        if (sy.length == 4) ctx.drawText(sy.takeLast(2), 0.870f, 0.742f, 7.8f, 0.04f)
        ctx.drawSignatureBox(FormKeys.SIG_NASABAH, 0.680f, 0.768f, 0.865f, 0.818f, strokePt = 1.3f)
    }

    fun drawMutasiAsabriPage2(ctx: PdfDrawContext) {
        // SP3R — Data Peserta
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.365f, 0.124f, 8.2f, 0.45f, bold = true)
        ctx.drawText(ctx.get(FormKeys.NRP_NIP), 0.365f, 0.143f, 8.0f, 0.45f)
        ctx.drawText(ctx.get(FormKeys.PANGKAT), 0.365f, 0.161f, 8.0f, 0.45f)
        ctx.drawText(ctx.get(FormKeys.NIK), 0.365f, 0.179f, 8.0f, 0.45f, bold = true)
        ctx.drawText(ctx.get(FormKeys.NOPEN), 0.365f, 0.197f, 8.0f, 0.45f, bold = true)

        // Yang bertanda tangan
        ctx.drawText(ctx.upper(FormKeys.NAMA_PENERIMA).ifBlank { ctx.upper(FormKeys.NAMA_LENGKAP) }, 0.365f, 0.241f, 8.2f, 0.45f, bold = true)
        ctx.drawText(ctx.get(FormKeys.NIK), 0.365f, 0.260f, 8.0f, 0.45f)
        ctx.drawText(ctx.get(FormKeys.NOPEN), 0.365f, 0.295f, 8.0f, 0.45f, bold = true)
        ctx.drawText(ctx.get(FormKeys.ALAMAT_KTP), 0.365f, 0.328f, 7.8f, 0.48f)
        ctx.drawText(ctx.get(FormKeys.RT_RW_KTP), 0.365f, 0.345f, 7.8f, 0.18f)
        ctx.drawText(ctx.get(FormKeys.KEL_KTP), 0.365f, 0.364f, 7.8f, 0.40f)
        ctx.drawText(ctx.get(FormKeys.KEC_KTP), 0.365f, 0.381f, 7.8f, 0.40f)
        ctx.drawText(ctx.get(FormKeys.KOTA_KTP), 0.365f, 0.399f, 7.8f, 0.16f)
        ctx.drawText(ctx.get(FormKeys.KODE_POS_KTP), 0.590f, 0.399f, 7.8f, 0.18f)
        ctx.drawText(ctx.get(FormKeys.PROV_KTP), 0.365f, 0.417f, 7.8f, 0.16f)
        ctx.drawText(ctx.get(FormKeys.NO_HP), 0.630f, 0.417f, 7.8f, 0.18f)
        ctx.drawText(ctx.get(FormKeys.MUTASI_BAYAR_BARU).ifBlank { "PT POS / KOPNUSPOS" }, 0.365f, 0.435f, 7.8f, 0.16f)
        ctx.drawText(ctx.get(FormKeys.NO_REK_OREN), 0.625f, 0.435f, 7.8f, 0.22f, bold = true)

        // Signature
        val (sd, sm, sy) = IndoFormat.splitDate(ctx.get(FormKeys.TGL_SURAT))
        ctx.drawText(ctx.get(FormKeys.KOTA_SURAT), 0.665f, 0.854f, 7.8f, 0.12f)
        if (sd.isNotBlank()) ctx.drawText("$sd/${sm}", 0.750f, 0.854f, 7.0f, 0.05f)
        if (sy.length == 4) ctx.drawText(sy.takeLast(2), 0.822f, 0.854f, 7.8f, 0.04f)
        ctx.drawSignatureBox(FormKeys.SIG_NASABAH, 0.680f, 0.870f, 0.865f, 0.905f, strokePt = 1.2f)
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.768f, 0.912f, 7.8f, 0.24f, bold = true, align = Paint.Align.CENTER)
    }

    fun drawMutasiTaspenPage1(ctx: PdfDrawContext) {
        // A. Jenis Mutasi checkboxes
        val selected = ctx.get(FormKeys.MUTASI_TASPEN_JENIS).split(",").map { it.trim().uppercase() }.toSet()
        ctx.drawCheck(0.354f, 0.175f, 9.0f, selected.contains("TUNJ_KEL"))
        ctx.drawCheck(0.631f, 0.175f, 9.0f, selected.contains("LAINNYA"))
        ctx.drawCheck(0.354f, 0.226f, 9.0f, selected.contains("KELUAR_CAB"))
        ctx.drawCheck(0.631f, 0.226f, 9.0f, selected.contains("KANTOR_BAYAR"))
        ctx.drawCheck(0.354f, 0.265f, 9.0f, selected.contains("ALAMAT"))
        ctx.drawCheck(0.631f, 0.265f, 9.0f, selected.contains("GANTI_REK"))

        // B. Identitas Pemohon / Peserta
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.332f, 0.363f, 9.0f, 0.52f, bold = true)
        ctx.drawText(ctx.get(FormKeys.NOPEN).ifBlank { ctx.get(FormKeys.NRP_NIP) }, 0.332f, 0.400f, 9.0f, 0.52f, bold = true)
        ctx.drawText(ctx.get(FormKeys.NIK), 0.332f, 0.436f, 9.0f, 0.52f, bold = true)
        ctx.drawText(ctx.get(FormKeys.NO_HP), 0.332f, 0.473f, 9.0f, 0.52f)

        // C. Mutasi Finansial (opsional)
        ctx.drawText(ctx.upper(FormKeys.MUTASI_ANAK_NAMA), 0.332f, 0.605f, 8.6f, 0.52f)
        ctx.drawText(ctx.get(FormKeys.MUTASI_ANAK_TTL), 0.332f, 0.642f, 8.6f, 0.52f)
        ctx.drawText(ctx.get(FormKeys.MUTASI_ANAK_AJARAN), 0.332f, 0.678f, 8.6f, 0.52f)
        ctx.drawWrapped(ctx.get(FormKeys.MUTASI_LAINNYA_NOTE), 0.332f, 0.742f, 0.52f, 0.020f, 3, 8.2f)
    }

    fun drawMutasiTaspenPage2(ctx: PdfDrawContext) {
        // D1. Data Lama
        ctx.drawText(ctx.get(FormKeys.MUTASI_CABANG_LAMA), 0.332f, 0.130f, 8.6f, 0.52f)
        val bayarLama = ctx.get(FormKeys.MUTASI_BAYAR_LAMA)
            .ifBlank {
                if (FormKeys.needsMutasiGaji(ctx.payload)) ctx.get(FormKeys.KANTOR_BAYAR_MANFAAT) else ""
            }
        ctx.drawText(bayarLama, 0.332f, 0.170f, 8.6f, 0.52f)
        ctx.drawWrapped(ctx.get(FormKeys.MUTASI_ALAMAT_LAMA), 0.332f, 0.214f, 0.52f, 0.020f, 3, 8.2f)
        ctx.drawText(ctx.get(FormKeys.MUTASI_NOREK_LAMA), 0.332f, 0.318f, 8.6f, 0.52f)

        // D2. Data Baru
        ctx.drawText(ctx.get(FormKeys.MUTASI_CABANG_BARU), 0.332f, 0.394f, 8.6f, 0.52f)
        ctx.drawText(ctx.get(FormKeys.MUTASI_BAYAR_BARU), 0.332f, 0.434f, 8.6f, 0.52f, bold = true)
        ctx.drawWrapped(ctx.get(FormKeys.MUTASI_ALAMAT_BARU).ifBlank { ctx.fullAlamatKtp().takeIf { ctx.get(FormKeys.MUTASI_TASPEN_JENIS).contains("ALAMAT") }.orEmpty() }, 0.332f, 0.478f, 0.52f, 0.020f, 3, 8.2f)
        ctx.drawText(ctx.get(FormKeys.MUTASI_NOREK_BARU).ifBlank { ctx.get(FormKeys.NO_REK_OREN) }, 0.332f, 0.578f, 8.8f, 0.52f, bold = true)

        // Signature
        val (sd, sm, sy) = IndoFormat.splitDate(ctx.get(FormKeys.TGL_SURAT))
        ctx.drawText(ctx.get(FormKeys.KOTA_SURAT), 0.675f, 0.692f, 8.2f, 0.14f)
        if (sy.length == 4) ctx.drawText(sy.takeLast(2), 0.848f, 0.692f, 8.2f, 0.05f)
        ctx.drawSignatureBox(FormKeys.SIG_NASABAH, 0.675f, 0.720f, 0.855f, 0.772f, strokePt = 1.4f)
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.768f, 0.782f, 8.0f, 0.22f, bold = true, align = Paint.Align.CENTER)
    }

    /** 10. FO-BIS-PDV-006 Rev. 00 — TANDA TERIMA PENYERAHAN JAMINAN (jika blanko 3-ply habis) */
    fun drawTtpj(ctx: PdfDrawContext) {
        ctx.drawText(ctx.get(FormKeys.TTPJ_NOMOR), 0.130f, 0.143f, 8.4f, 0.35f, bold = true)

        // Identitas Pemberi Jaminan
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.275f, 0.249f, 8.8f, 0.65f, bold = true)
        ctx.drawText(ctx.get(FormKeys.NOPEN).ifBlank { ctx.get(FormKeys.NRP_NIP) }, 0.275f, 0.281f, 8.4f, 0.65f)
        val instansi = ctx.get(FormKeys.MITRA_BAYAR).ifBlank { ctx.get(FormKeys.NAMA_INSTANSI) }
        ctx.drawText(instansi.uppercase(), 0.275f, 0.313f, 8.4f, 0.65f)
        ctx.drawText(ctx.fullAlamatKtp(), 0.275f, 0.344f, 8.0f, 0.66f)

        // Tabel Jaminan: baris 1 otomatis SK Pensiun + A/N Nasabah + KC. Kota; baris 2-3 hanya bila diisi manual
        val skNo = ctx.get(FormKeys.NO_SK_PENSIUN)
        val kotaCab = ctx.get(FormKeys.KOTA_SURAT)
        val row1Jenis = ctx.get(FormKeys.TTPJ_ITEM_1_JENIS).ifBlank { if (skNo.isNotBlank()) "SK PENSIUN" else "" }
        val row1NomorBase = ctx.get(FormKeys.TTPJ_ITEM_1_NOMOR).ifBlank { skNo }
        val row1Nomor = if (row1NomorBase.isNotBlank() && ctx.get(FormKeys.TTPJ_ITEM_1_NOMOR).isBlank()) {
            "$row1NomorBase\nA/N ${ctx.upper(FormKeys.NAMA_LENGKAP)}"
        } else {
            row1NomorBase
        }
        val row1Ket = ctx.get(FormKeys.TTPJ_ITEM_1_KET).ifBlank {
            if (row1Jenis.isNotBlank() && kotaCab.isNotBlank()) "KC. ${kotaCab.uppercase()}" else ""
        }

        val row2Jenis = ctx.get(FormKeys.TTPJ_ITEM_2_JENIS)
        val row2Nomor = ctx.get(FormKeys.TTPJ_ITEM_2_NOMOR)
        val row2Ket = ctx.get(FormKeys.TTPJ_ITEM_2_KET)

        val row3Jenis = ctx.get(FormKeys.TTPJ_ITEM_3_JENIS)
        val row3Nomor = ctx.get(FormKeys.TTPJ_ITEM_3_NOMOR)
        val row3Ket = ctx.get(FormKeys.TTPJ_ITEM_3_KET)

        val rows = listOf(
            Triple(row1Jenis, row1Nomor, row1Ket) to 0.440f,
            Triple(row2Jenis, row2Nomor, row2Ket) to 0.494f,
            Triple(row3Jenis, row3Nomor, row3Ket) to 0.521f
        )
        rows.forEachIndexed { idx, (triple, ny) ->
            val (jenis, nomor, ket) = triple
            ctx.drawText(jenis, 0.056f, ny, 8.2f, 0.285f, bold = true)
            if (idx == 0 && nomor.contains("\n")) {
                val lines = nomor.split("\n")
                ctx.drawText(lines.getOrNull(0).orEmpty(), 0.362f, ny, 7.8f, 0.288f)
                ctx.drawText(lines.getOrNull(1).orEmpty(), 0.362f, ny + 0.025f, 7.4f, 0.288f)
            } else {
                ctx.drawText(nomor, 0.362f, ny, 8.0f, 0.288f)
            }
            ctx.drawText(ket, 0.676f, ny, 8.0f, 0.272f)
        }

        // Diserahkan pada tanggal
        val (d, m, y) = IndoFormat.splitDate(ctx.get(FormKeys.TGL_SURAT))
        ctx.drawText(ctx.get(FormKeys.KOTA_SURAT), 0.355f, 0.638f, 8.2f, 0.24f)
        if (d.isNotBlank()) ctx.drawText(d, 0.655f, 0.638f, 8.0f, 0.038f, align = Paint.Align.CENTER)
        if (m.isNotBlank()) ctx.drawText(IndoFormat.monthNameIndo(m), 0.728f, 0.638f, 7.6f, 0.065f, align = Paint.Align.CENTER)
        if (y.isNotBlank()) ctx.drawText(y, 0.805f, 0.638f, 8.0f, 0.06f)

        // Blok tanda tangan penyerahan (Yang Menyerahkan = Nasabah, Yang Menerima = Admin/AO, Mengetahui = Kacab)
        ctx.drawSignatureBox(FormKeys.SIG_NASABAH, 0.085f, 0.692f, 0.310f, 0.742f, strokePt = 1.3f)
        ctx.drawText(ctx.upper(FormKeys.NAMA_LENGKAP), 0.200f, 0.758f, 7.6f, 0.28f, bold = true, align = Paint.Align.CENTER)

        val penerimaJaminan = ctx.upper(FormKeys.DIPERIKSA_OLEH).ifBlank { ctx.upper(FormKeys.PETUGAS_NAMA) }
        ctx.drawRoleSignatureBox(FormKeys.SIG_ADMIN, 0.395f, 0.692f, 0.615f, 0.742f, fallbackKey = "", strokePt = 1.3f)
        ctx.drawText(penerimaJaminan, 0.505f, 0.758f, 7.6f, 0.28f, bold = true, align = Paint.Align.CENTER)

        ctx.drawRoleSignatureBox(FormKeys.SIG_KACAB, 0.695f, 0.692f, 0.920f, 0.742f, fallbackKey = "", strokePt = 1.3f)
        ctx.drawText(ctx.upper(FormKeys.MENGETAHUI_NAMA), 0.810f, 0.758f, 7.6f, 0.27f, bold = true, align = Paint.Align.CENTER)
    }
}
