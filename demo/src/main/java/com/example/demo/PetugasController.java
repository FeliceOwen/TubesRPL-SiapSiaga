package com.example.demo;

import com.example.demo.model.LaporanBencana;
import com.example.demo.model.LogPenanganan;
import com.example.demo.model.Pengumuman;
import com.example.demo.model.StatusLaporan;
import com.example.demo.model.UpdateBencana;
import com.example.demo.repo.LaporanBencanaRepository;
import com.example.demo.repo.LogPenangananRepository;
import com.example.demo.repo.Pengumuman.PengumumanRepository;
import com.example.demo.repo.StatusLaporanRepository;
import com.example.demo.repo.UpdateRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Controller
public class PetugasController {

    @Autowired
    private LaporanBencanaRepository laporanRepo;

    @Autowired
    private LogPenangananRepository logRepo;

    @Autowired
    private PengumumanRepository pengumumanRepo;

    @Autowired
    private StatusLaporanRepository statusRepo;

    @Autowired
    private UpdateRepository updateRepo;

    // 1. Daftar Laporan Warga
    @GetMapping("/laporan-warga")
    public String laporanWarga(Model model) {
        List<LaporanBencana> daftarLaporan = laporanRepo.findAll().stream()
            .filter(l -> l.getStatusHapus() == 0)
            .collect(java.util.stream.Collectors.toList());

        java.util.Map<String, Integer> prioritasStatus = java.util.Map.of(
                "ST1", 1, // Menunggu Verifikasi
                "ST2", 2, // Sedang Diproses / Ditangani
                "ST3", 3,
                "ST4", 4  // Selesai
        );

        daftarLaporan.sort((a, b) -> {
            String idStatusA = (a.getId_status() != null && a.getId_status().getId_status() != null)
                    ? a.getId_status().getId_status().trim()
                    : "";
            String idStatusB = (b.getId_status() != null && b.getId_status().getId_status() != null)
                    ? b.getId_status().getId_status().trim()
                    : "";

            int rankA = prioritasStatus.getOrDefault(idStatusA, 99);
            int rankB = prioritasStatus.getOrDefault(idStatusB, 99);

            if (rankA != rankB) {
                return Integer.compare(rankA, rankB);
            }

            String idA = a.getId_laporan() != null ? a.getId_laporan() : "";
            String idB = b.getId_laporan() != null ? b.getId_laporan() : "";
            return idA.compareTo(idB);
        });

        model.addAttribute("daftarLaporan", daftarLaporan);
        return "Petugas/LaporanWarga";
    }

    // 2. Detail Bencana
    @GetMapping("/laporan/detail/{id}")
    public String detailLaporan(@PathVariable("id") String id, Model model) {
        LaporanBencana laporan = laporanRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Laporan tidak ditemukan: " + id));

        if (laporan.getStatusHapus() != 0) {
        return "redirect:/laporan-warga";
        }

        List<LogPenanganan> penanganan = logRepo.findByIdLaporan(id);
        List<UpdateBencana> daftarUpdate = updateRepo.findByIdLaporan(id);

        model.addAttribute("penanganan", penanganan);
        model.addAttribute("daftarUpdate", daftarUpdate);
        model.addAttribute("laporan", laporan);
        return "Petugas/DetailBencana";
    }

    // 3. Update Status Verifikasi Laporan -> StatusLaporanBerhasil.html
    @PostMapping("/laporan/update-status/{id}")
    public String updateStatusLaporan(@PathVariable("id") String id,
            @RequestParam("status") String idStatusBaru,
            RedirectAttributes redirectAttributes) {
        LaporanBencana laporan = laporanRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID Laporan tidak ditemukan: " + id));

        StatusLaporan statusEntity = statusRepo.findById(idStatusBaru)
                .orElseThrow(() -> new IllegalArgumentException("Status tidak ditemukan: " + idStatusBaru));

        laporan.setId_status(statusEntity);
        laporanRepo.save(laporan);

        redirectAttributes.addFlashAttribute("judul", "Status Laporan Berhasil Diperbarui");
        redirectAttributes.addFlashAttribute("idLaporan", id);
        redirectAttributes.addFlashAttribute("templateBerhasil", "Petugas/StatusLaporanBerhasil");
        return "redirect:/petugas/berhasil";
    }

    // 4. Form & Simpan Log Penanganan -> PenangananBerhasil.html
    @GetMapping("/penanganan/tambah/{id}")
    public String formLogPenanganan(@PathVariable("id") String id, Model model) {
        LaporanBencana laporan = laporanRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID Laporan tidak ditemukan: " + id));

        model.addAttribute("laporan", laporan);
        return "Petugas/LogPenanganan";
    }

    @PostMapping("/penanganan/simpan/{id}")
    public String simpanLogPenanganan(@PathVariable("id") String id,
            @RequestParam("jumlahPersonel") int totalPersonel,
            @RequestParam("tanggal") LocalDate tanggal,
            @RequestParam("aktivitas") String aktivitas,
            @RequestParam(value = "fotoPenanganan", required = false) MultipartFile foto,
            RedirectAttributes redirectAttributes) throws IOException {

        LaporanBencana laporan = laporanRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID Laporan tidak ditemukan: " + id));

        LogPenanganan log = new LogPenanganan();
        log.setId_log(generateNextLogId());
        log.setId_laporan(laporan);
        log.setJumlah_personel(totalPersonel);
        log.setAktivitas(aktivitas);
        log.setTanggal_penanganan(tanggal);

        if (foto != null && !foto.isEmpty()) {
            Path uploadPath = Paths.get("images/");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            String namaFoto = UUID.randomUUID().toString() + "_" + foto.getOriginalFilename();
            Path filePath = uploadPath.resolve(namaFoto);
            Files.copy(foto.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            log.setFoto_penanganan("/images/" + namaFoto);
        }

        logRepo.save(log);

        redirectAttributes.addFlashAttribute("judul", "Log Penanganan Berhasil Ditambahkan");
        redirectAttributes.addFlashAttribute("idLaporan", id);
        redirectAttributes.addFlashAttribute("templateBerhasil", "Petugas/PenangananBerhasil");
        return "redirect:/petugas/berhasil";
    }

    // 5. Form & Simpan Pengumuman Baru -> PengumumanBerhasil.html
    @GetMapping("/pengumuman/tambah/{id}")
    public String formTambahPengumuman(@PathVariable("id") String id, Model model) {
        LaporanBencana laporan = laporanRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID Laporan tidak ditemukan: " + id));

        model.addAttribute("laporan", laporan);
        return "Petugas/TambahPengumuman";
    }

    @PostMapping("/pengumuman/simpan")
    public String simpanPengumuman(@RequestParam("idLaporan") String idLaporan,
            @RequestParam("detailLokasi") String detailLokasi,
            @RequestParam("catatanPetugas") String catatanPetugas,
            RedirectAttributes redirectAttributes) {
        LaporanBencana laporan = laporanRepo.findById(idLaporan)
                .orElseThrow(() -> new IllegalArgumentException("Laporan tidak ditemukan: " + idLaporan));

        // 1. Update status jadi ST2 & isi catatan agar terbaca query pengumumanAktif()
        statusRepo.findById("ST2").ifPresent(laporan::setId_status);
        laporan.setCatatan(catatanPetugas);
        laporanRepo.save(laporan);

        // 2. Simpan ke tabel pengumuman
        Pengumuman pengumuman = new Pengumuman();
        pengumuman.setId_pengumuman(generateNextPengumumanId());
        pengumuman.setId_laporan(laporan);
        pengumuman.setDetail_lokasi(detailLokasi);
        pengumuman.setIsi_pengumuman(catatanPetugas);

        pengumumanRepo.save(pengumuman);

        redirectAttributes.addFlashAttribute("judul", "Pengumuman Berhasil Dibuat");
        redirectAttributes.addFlashAttribute("idLaporan", idLaporan);
        redirectAttributes.addFlashAttribute("templateBerhasil", "Petugas/PengumumanBerhasil");
        return "redirect:/petugas/berhasil";
    }

    // 6. Form & Update Edit Pengumuman -> EditPengumumanBerhasil.html
    @GetMapping("/pengumuman/edit/{id}")
    public String formEditPengumuman(@PathVariable("id") String id, Model model) {
        Pengumuman pengumuman = pengumumanRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pengumuman tidak ditemukan: " + id));

        LaporanBencana laporan = pengumuman.getId_laporan();
        String namaProvinsi = "-";
        String namaKotaKab = "-";

        if (laporan != null && laporan.getId_kel() != null
                && laporan.getId_kel().getId_kec() != null
                && laporan.getId_kel().getId_kec().getId_kota_kab() != null) {
            namaKotaKab = laporan.getId_kel().getId_kec().getId_kota_kab().getNama_kota_kab();
            if (laporan.getId_kel().getId_kec().getId_kota_kab().getId_provinsi() != null) {
                namaProvinsi = laporan.getId_kel().getId_kec().getId_kota_kab().getId_provinsi().getNama_provinsi();
            }
        }

        model.addAttribute("pengumuman", pengumuman);
        model.addAttribute("laporan", laporan);
        model.addAttribute("namaProvinsi", namaProvinsi);
        model.addAttribute("namaKotaKab", namaKotaKab);
        return "Petugas/EditPengumuman";
    }

    @PostMapping("/pengumuman/update/{id}")
    public String updatePengumuman(@PathVariable("id") String id,
            @RequestParam("detailLokasi") String detailLokasi,
            @RequestParam("catatanPetugas") String catatanPetugas,
            RedirectAttributes redirectAttributes) {
        Pengumuman pengumuman = pengumumanRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pengumuman tidak ditemukan: " + id));

        pengumuman.setDetail_lokasi(detailLokasi);
        pengumuman.setIsi_pengumuman(catatanPetugas);
        pengumumanRepo.save(pengumuman);

        LaporanBencana laporan = pengumuman.getId_laporan();
        if (laporan != null) {
            laporan.setCatatan(catatanPetugas);
            laporanRepo.save(laporan);
            redirectAttributes.addFlashAttribute("idLaporan", laporan.getId_laporan());
        }

        redirectAttributes.addFlashAttribute("judul", "Pengumuman Berhasil Diedit");
        redirectAttributes.addFlashAttribute("templateBerhasil", "Petugas/EditPengumumanBerhasil");
        return "redirect:/petugas/berhasil";
    }

    // 7. Satu pintu /petugas/berhasil yang merender masing-masing file HTML berhasil
    @GetMapping("/petugas/berhasil")
    public String halamanBerhasil(Model model) {
        Object template = model.asMap().get("templateBerhasil");
        if (template == null) {
            return "redirect:/petugas/dashboard";
        }
        return template.toString();
    }

    // Menampilkan foto log penanganan dari folder images/
    @GetMapping("/penanganan/foto/{id}")
    @ResponseBody
    public ResponseEntity<byte[]> tampilkanFotoPenanganan(@PathVariable("id") String id) throws IOException {
        LogPenanganan log = logRepo.findById(id).orElse(null);
        if (log == null || log.getFoto_penanganan() == null || log.getFoto_penanganan().isBlank()) {
            return ResponseEntity.notFound().build();
        }

        String relativePath = log.getFoto_penanganan().startsWith("/")
                ? log.getFoto_penanganan().substring(1)
                : log.getFoto_penanganan();
        Path filePath = Paths.get(relativePath);

        if (!Files.exists(filePath)) {
            return ResponseEntity.notFound().build();
        }

        String contentType = Files.probeContentType(filePath);
        MediaType mediaType = (contentType != null)
                ? MediaType.parseMediaType(contentType)
                : MediaType.IMAGE_JPEG;

        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(Files.readAllBytes(filePath));
    }

    // Generator ID sesuai panjang kolom di database
    private String generateNextLogId() {
        long count = logRepo.count() + 1;
        return String.format("L%03d", count); // 4 karakter: L001, L002, dst.
    }

    private String generateNextPengumumanId() {
        long count = pengumumanRepo.count() + 1;
        return String.format("P%02d", count); // 3 karakter: P01, P02, dst.
    }
}