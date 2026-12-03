package com.example.demo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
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

    private final KelurahanRepository kelurahanRepository;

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
    
<<<<<<< HEAD
    
=======
>>>>>>> 67a157ee8401597e1071659d2fd22c365d3ebbd3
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
}