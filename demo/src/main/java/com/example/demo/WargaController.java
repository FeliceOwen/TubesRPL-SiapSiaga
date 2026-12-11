package com.example.demo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.dto.WilayahRequest;
import com.example.demo.model.Bencana;
import com.example.demo.model.Kecamatan;
import com.example.demo.model.Kelurahan;
import com.example.demo.model.KotaKabupaten;
import com.example.demo.model.LaporanBencana;
import com.example.demo.model.LogPenanganan;
import com.example.demo.model.Provinsi;
import com.example.demo.model.Sekolah;
import com.example.demo.model.StatusLaporan;
import com.example.demo.model.UpdateBencana;
import com.example.demo.model.Warga;
import com.example.demo.repo.Bencana.BencanaRepository;
import com.example.demo.repo.KecamatanRepository;
import com.example.demo.repo.KelurahanRepository;
import com.example.demo.repo.KotaKabupatenRepository;
import com.example.demo.repo.LaporanBencanaRepository;
import com.example.demo.repo.LogPenangananRepository;
import com.example.demo.repo.Pengumuman.PengumumanRepository;
import com.example.demo.repo.ProvinsiRepository;
import com.example.demo.repo.SekolahRepository;
import com.example.demo.repo.StatusLaporanRepository;
import com.example.demo.repo.UpdateRepository;
import com.example.demo.repo.WargaRepository;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/warga")

public class WargaController {

    @Autowired
    private WargaRepository wargaRepo;

    @Autowired
    private BencanaRepository bencanaRepo;

    @Autowired
    private PengumumanRepository pengumumanRepo;

    @Autowired
    private StatusLaporanRepository statusRepo;

    @Autowired
    private LaporanBencanaRepository laporanRepo;

    @Autowired
    private UpdateRepository updateRepo;

    @Autowired
    private ProvinsiRepository provinsiRepo;

    @Autowired
    private KotaKabupatenRepository kotakabRepo;

    @Autowired
    private KecamatanRepository kecamatanRepo;

    @Autowired
    private KelurahanRepository kelurahanRepo;

    @Autowired
    private SekolahRepository sekolahRepo;

    @Autowired
    private LogPenangananRepository logRepo;

    private final String UPLOAD_DIR = "uploads/";

    @GetMapping("/")
    public String home(HttpSession session, Model model) {
        int tahun_sekarang = LocalDate.now().getYear();
        model.addAttribute("name", session.getAttribute("nama"));
        model.addAttribute("daftarBencana", bencanaRepo.rekapBencana(tahun_sekarang));
        model.addAttribute("daftarPengumumanAktif", pengumumanRepo.pengumumanAktif());
        return "Warga/index";
    }
    
    @GetMapping("detailpengumuman/{idLaporan}/{idPengumuman}")
    public String detailBencana(@PathVariable("idPengumuman") String idPengumuman, 
                                @PathVariable("idLaporan") String idLaporan,
                                Model model) {
        model.addAttribute("pengumuman", pengumumanRepo.findDetailPengumuman(idPengumuman));

        //masukkan log penanganan
        List<LogPenanganan> penanganan = logRepo.findByIdLaporan(idLaporan);
        model.addAttribute("penanganan", penanganan);

        return "Warga/detail_pengumuman";
    }

    @GetMapping("instruksi/")
    public String instruksi() {
        return "Warga/instruksi";
    }

    @GetMapping("tambah/")
    public String tambahLaporan(Model model) {
        model.addAttribute("laporanBencana", new LaporanBencana());
        model.addAttribute("daftarBencana", bencanaRepo.findAll());
        return "Warga/tambah_laporan";
    }

    @PostMapping("laporan/")
    public String kirimLaporan(
            @ModelAttribute LaporanBencana laporan,
            @ModelAttribute WilayahRequest wilayah,
            HttpSession session,
            RedirectAttributes redirectAttributes,
            @RequestParam("id_bencana") String idbencana,
            @RequestParam("fotofile") MultipartFile fileFoto) throws IOException {

       // input NIK sebagai id pelapor
        String nik = (String) session.getAttribute("nik");
        if (nik == null) {
           redirectAttributes.addFlashAttribute("error", "Sesi Anda telah habis. Lakukan login ulang");
           return "redirect:/login";
        } 
        Optional<Warga> warga_pelapor_opt = wargaRepo.findById(nik);
        if (warga_pelapor_opt.isEmpty()) {
            session.invalidate();
            redirectAttributes.addFlashAttribute("error", "Data akun tidak ditemukan. Lakukan login kembali");
            return "redirect:/login";
        }
        Warga warga_pelapor = warga_pelapor_opt.get();

        laporan.setId_warga(warga_pelapor);

        //cek apakah sudah ada laporan dengan bencana sama di kelurahan sama dan belum selesai
        List<LaporanBencana> cekSama = laporanRepo.cekLaporanSama(wilayah.getId_kel(), idbencana, wilayah.getId_sekolah());
        if (!cekSama.isEmpty()) {
            redirectAttributes.addFlashAttribute("warning", "Sudah ada laporan dengan bencana dan wilayah / sekolah sama");
            return "redirect:/warga/tambah/";
        }

        Provinsi prov = provinsiRepo.findById(wilayah.getId_provinsi()).orElseGet(()
                -> provinsiRepo.save(new Provinsi(wilayah.getId_provinsi(), wilayah.getNama_provinsi()))
        );
        KotaKabupaten kab = kotakabRepo.findById(wilayah.getId_kota_kab()).orElseGet(()
                -> kotakabRepo.save(new KotaKabupaten(wilayah.getId_kota_kab(), wilayah.getNama_kota_kab(), prov))
        );
        Kecamatan kec = kecamatanRepo.findById(wilayah.getId_kec()).orElseGet(()
                -> kecamatanRepo.save(new Kecamatan(wilayah.getId_kec(), wilayah.getNama_kec(), kab))
        );
        Kelurahan kel = kelurahanRepo.findById(wilayah.getId_kel()).orElseGet(()
                -> kelurahanRepo.save(new Kelurahan(wilayah.getId_kel(), wilayah.getNama_kel(), kec))
        );

        laporan.setId_kel(kel);

         // input id laporan
        long id_laporan = laporanRepo.count() + 1;
        laporan.setId_laporan(id_laporan + "");

        //input id bencana
        Bencana bencana = bencanaRepo.findById(idbencana.trim()).orElse(null);
        laporan.setId_bencana(bencana);


        //input id sekolah
        if (wilayah.getId_sekolah() != null && !wilayah.getId_sekolah().isBlank()) {
            Sekolah sekolah = sekolahRepo.findById(wilayah.getId_sekolah()).orElseGet(()
                    -> sekolahRepo.save(new Sekolah(wilayah.getId_sekolah(), wilayah.getNama_sekolah(), kel))
            );
            laporan.setId_sekolah(sekolah);
        } else {
            laporan.setId_sekolah(null);
        }
        
        // input status laporan
        StatusLaporan defaultStatus = statusRepo.findByStatusVerifikasi("Menunggu Verifikasi").orElse(null);
        laporan.setId_status(defaultStatus);

        

        // input file foto
        if (!fileFoto.isEmpty()) {
            if (fileFoto.getSize() > 10L * 1024 * 1024) {
                redirectAttributes.addFlashAttribute("warning", "Ukuran foto terlalu besar");
                return "redirect:/warga/tambah/";
            }
            Path uploadPath = Paths.get("images/");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            String nama_foto = UUID.randomUUID().toString() + "_" + fileFoto.getOriginalFilename();
            Path filePath = uploadPath.resolve(nama_foto);
            Files.copy(fileFoto.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            laporan.setFoto("/images/" + nama_foto);
        }

       

        laporanRepo.save(laporan);

        return "Warga/konfirmasi_laporan";
    }

     @GetMapping("laporansaya/")
    public String tampilkanLaporan(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        // input NIK sebagai id pelapor
        String nik = (String) session.getAttribute("nik");
        if (nik == null) {
           redirectAttributes.addFlashAttribute("error", "Sesi Anda telah habis. Lakukan login ulang");
           return "redirect:/login";
        } 

        model.addAttribute("laporanList", laporanRepo.findLaporanSaya(nik));
        Map<String, List<UpdateBencana>> pembaruanMapByLaporan = updateRepo.findAll().stream()
                                                                    .filter(u -> u.getId_laporan() != null && u.getId_laporan().getId_laporan() != null)
                                                      .collect(Collectors.groupingBy(u -> u.getId_laporan().getId_laporan().trim()));
        model.addAttribute("pembaruanMapByLaporan", pembaruanMapByLaporan);
        model.addAttribute("statusList", statusRepo.findAll());
        return "Warga/laporan";
    }

    @GetMapping("perbarui/{id}") 
    public String tampilkanPerbarui(Model model, @PathVariable("id") String id_laporan){
         List<UpdateBencana> pembaruanMapByLaporan = updateRepo.findAll().stream()
                                                                    .filter(u -> u.getId_laporan() != null
                                                                    && u.getId_laporan().getId_laporan().trim().equals(id_laporan.trim())).toList();
       
        model.addAttribute("pembaruanMapByLaporan", pembaruanMapByLaporan);                                                                   
        model.addAttribute("perbaruiLaporan", new UpdateBencana());
         //laporan berdasarkan id
        model.addAttribute("laporan", laporanRepo.findLaporanByIdWithLocation(id_laporan));
        return "Warga/perbarui_laporan";
    }

    @PostMapping("tambahperbarui/{id}")
    public String perbaruiLaporan(
            Model model,
            @ModelAttribute UpdateBencana update,
            RedirectAttributes redirectAttributes,
            HttpSession session,
            @PathVariable("id") String id_laporan,
            @RequestParam("fotofile") MultipartFile fileFoto) throws IOException  {

        long id_update = updateRepo.count() + 1;
        update.setId_update(id_laporan + "-" + id_update);

         Optional<LaporanBencana> laporanOpt = laporanRepo.findById(id_laporan);
        if (laporanOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("eror", "Laporan tidak ditemukan");
            return "redirect:/laporansaya/";
        }
        LaporanBencana laporan = laporanOpt.get();
        update.setId_laporan(laporan);

        // input NIK sebagai id pelapor
        String nik = (String) session.getAttribute("nik");
        if (nik == null) {
           redirectAttributes.addFlashAttribute("error", "Sesi Anda telah habis. Lakukan login ulang");
           return "redirect:/login";
        } 
        Optional<Warga> warga_pelapor_opt = wargaRepo.findById(nik);
        if (warga_pelapor_opt.isEmpty()) {
            session.invalidate();
            redirectAttributes.addFlashAttribute("error", "Data akun tidak ditemukan. Lakukan login kembali");
            return "redirect:/login";
        }
        Warga warga_pelapor = warga_pelapor_opt.get();
         // input file foto
        if (!fileFoto.isEmpty()) {
            Path uploadPath = Paths.get("images/");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            String nama_foto = UUID.randomUUID().toString() + "_" + fileFoto.getOriginalFilename();
            Path filePath = uploadPath.resolve(nama_foto);
            Files.copy(fileFoto.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            update.setFoto("/images/" + nama_foto);
        }

        updateRepo.save(update);
        return "Warga/konfirmasi_perbarui";
    }

    @GetMapping("hapuslaporan/{id}")
    public String hapusLaporan(@PathVariable("id") String id_laporan, RedirectAttributes redirectAttributes) {
        Optional<LaporanBencana> laporanOpt = laporanRepo.findById(id_laporan);

        if (laporanOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("eror", "Laporan tidak ditemukan");
            return "redirect:/laporansaya/";
        }

        LaporanBencana laporan = laporanOpt.get();

        laporan.setStatusHapus(1);

        laporanRepo.save(laporan);
        return "Warga/konfirmasi_hapus";
    }
}