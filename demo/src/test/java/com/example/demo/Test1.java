package com.example.demo;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Import semua model dan repo
import com.example.demo.dto.WilayahRequest;
import com.example.demo.model.*;
import com.example.demo.repo.Bencana.BencanaRepository;
import com.example.demo.repo.WargaRepository;
import com.example.demo.repo.ProvinsiRepository;
import com.example.demo.repo.KotaKabupatenRepository;
import com.example.demo.repo.KecamatanRepository;
import com.example.demo.repo.KelurahanRepository;
import com.example.demo.repo.SekolahRepository;
import com.example.demo.repo.StatusLaporanRepository;
import com.example.demo.repo.LaporanBencanaRepository;

import jakarta.servlet.http.HttpSession;

class WargaControllerTest {
    //Deklarasi duluu
    private WargaController wargaController;
    private WargaRepository wargaRepo;
    private ProvinsiRepository provinsiRepo;
    private KotaKabupatenRepository kotakabRepo;
    private KecamatanRepository kecamatanRepo;
    private KelurahanRepository kelurahanRepo;
    private SekolahRepository sekolahRepo;
    private StatusLaporanRepository statusRepo;
    private BencanaRepository bencanaRepo;
    private LaporanBencanaRepository laporanRepo;

    // Persiapan sebelum setiap pengujian
    @BeforeEach
    void setUp() {

        // Membuat objek controller
        wargaController = new WargaController();

        // Membuat mock untuk repository
        wargaRepo = mock(WargaRepository.class);
        provinsiRepo = mock(ProvinsiRepository.class);
        kotakabRepo = mock(KotaKabupatenRepository.class);
        kecamatanRepo = mock(KecamatanRepository.class);
        kelurahanRepo = mock(KelurahanRepository.class);
        sekolahRepo = mock(SekolahRepository.class);
        statusRepo = mock(StatusLaporanRepository.class);
        bencanaRepo = mock(BencanaRepository.class);
        laporanRepo = mock(LaporanBencanaRepository.class);

        // Memasukkan mock repository ke controller
        ReflectionTestUtils.setField(wargaController, "wargaRepo", wargaRepo);
        ReflectionTestUtils.setField(wargaController, "provinsiRepo", provinsiRepo);
        ReflectionTestUtils.setField(wargaController, "kotakabRepo", kotakabRepo);
        ReflectionTestUtils.setField(wargaController, "kecamatanRepo", kecamatanRepo);
        ReflectionTestUtils.setField(wargaController, "kelurahanRepo", kelurahanRepo);
        ReflectionTestUtils.setField(wargaController, "sekolahRepo", sekolahRepo);
        ReflectionTestUtils.setField(wargaController, "statusRepo", statusRepo);
        ReflectionTestUtils.setField(wargaController, "bencanaRepo", bencanaRepo);
        ReflectionTestUtils.setField(wargaController, "laporanRepo", laporanRepo);
    }

    //Test kirim laporan tanpa foto dan tanpa sekolah
    @Test
    void testKirimLaporanTanpaFotoDanSekolah() throws Exception {

        // Membuat objek laporan
        LaporanBencana laporan = new LaporanBencana();

        // Membuat objek wilayah
        WilayahRequest wilayah = new WilayahRequest();

        wilayah.setId_provinsi("P1");
        wilayah.setNama_provinsi("Jawa Barat");

        wilayah.setId_kota_kab("K1");
        wilayah.setNama_kota_kab("Bandung");

        wilayah.setId_kec("KC1");
        wilayah.setNama_kec("Coblong");

        wilayah.setId_kel("KL1");
        wilayah.setNama_kel("Dago");

        wilayah.setId_sekolah(null);

        // Membuat session dan redirect attributes
        HttpSession session = mock(HttpSession.class);
        RedirectAttributes redirectAttributes = mock(RedirectAttributes.class);

        when(session.getAttribute("nik")).thenReturn("123");

        // Data warga ditemukan
        Warga warga = mock(Warga.class);

        when(wargaRepo.findById("123"))
                .thenReturn(Optional.of(warga));

        // Data wilayah sudah tersedia
        Provinsi provinsi = mock(Provinsi.class);
        KotaKabupaten kota = mock(KotaKabupaten.class);
        Kecamatan kecamatan = mock(Kecamatan.class);
        Kelurahan kelurahan = mock(Kelurahan.class);

        when(provinsiRepo.findById("P1"))
                .thenReturn(Optional.of(provinsi));

        when(kotakabRepo.findById("K1"))
                .thenReturn(Optional.of(kota));

        when(kecamatanRepo.findById("KC1"))
                .thenReturn(Optional.of(kecamatan));

        when(kelurahanRepo.findById("KL1"))
                .thenReturn(Optional.of(kelurahan));

        // Data status laporan ditemukan
        StatusLaporan status = mock(StatusLaporan.class);

        when(statusRepo.findByStatusVerifikasi("Menunggu Verifikasi"))
                .thenReturn(Optional.of(status));

        // Data bencana ditemukan
        Bencana bencana = mock(Bencana.class);

        when(bencanaRepo.findById("B01"))
                .thenReturn(Optional.of(bencana));

        // Jumlah laporan sebelumnya adalah 0
        when(laporanRepo.count()).thenReturn(0L);

        // File foto kosong
        MockMultipartFile fileFoto = new MockMultipartFile(
                "fotofile",
                "",
                "image/png",
                new byte[0]
        );

        // Menjalankan method kirimLaporan()
        String hasil = wargaController.kirimLaporan(
                laporan,
                wilayah,
                session,
                redirectAttributes,
                "B01",
                fileFoto
        );

        // Memeriksa hasil pengujian
        assertEquals("Warga/konfirmasi_laporan", hasil);

        // Memeriksa data laporan
        assertEquals("1", laporan.getId_laporan());
        assertNull(laporan.getFoto());
        assertNull(laporan.getId_sekolah());

        assertSame(warga, laporan.getId_warga());
        assertSame(kelurahan, laporan.getId_kel());
        assertSame(status, laporan.getId_status());
        assertSame(bencana, laporan.getId_bencana());

        // Memastikan laporan disimpan
        verify(laporanRepo).save(laporan);

        // Memastikan pencarian sekolah tidak dilakukan
        verify(sekolahRepo, never()).findById(anyString());
    }
}