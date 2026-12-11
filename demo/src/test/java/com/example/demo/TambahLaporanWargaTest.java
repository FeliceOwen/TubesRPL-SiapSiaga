// package com.example.demo;

// import static org.junit.jupiter.api.Assertions.assertEquals;
// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.Mockito.*;

// import java.util.Collections;
// import java.util.Optional;

// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.InjectMocks;
// import org.mockito.Mock;
// import org.mockito.junit.jupiter.MockitoExtension;
// import org.springframework.mock.web.MockHttpSession;
// import org.springframework.mock.web.MockMultipartFile;
// import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// import com.example.demo.WargaController;
// import com.example.demo.dto.WilayahRequest;
// import com.example.demo.model.LaporanBencana;
// import com.example.demo.model.Provinsi;
// import com.example.demo.model.StatusLaporan;
// import com.example.demo.model.KotaKabupaten;
// import com.example.demo.model.Bencana;
// import com.example.demo.model.Kecamatan;
// import com.example.demo.model.Kelurahan;
// import com.example.demo.model.Warga;
// import com.example.demo.repo.LaporanBencanaRepository;
// import com.example.demo.repo.WargaRepository;
// import com.example.demo.repo.ProvinsiRepository;
// import com.example.demo.repo.KotaKabupatenRepository;
// import com.example.demo.repo.KecamatanRepository;
// import com.example.demo.repo.KelurahanRepository;
// import com.example.demo.repo.StatusLaporanRepository;
// import com.example.demo.repo.Bencana.BencanaRepository;

// @ExtendWith(MockitoExtension.class)
// public class TambahLaporanWargaTest {
//         @Mock 
//         private WargaRepository wargaRepo;

//         @Mock 
//         private LaporanBencanaRepository laporanRepo;

//         @Mock
//         private ProvinsiRepository provinsiRepo;

//         @Mock
//         private KotaKabupatenRepository kotakabRepo;

//         @Mock
//         private KecamatanRepository kecamatanRepo;

//         @Mock
//         private KelurahanRepository kelurahanRepo;

//         @Mock
//         private StatusLaporanRepository statusRepo;

//         @Mock
//         private BencanaRepository bencanaRepo;

//         @InjectMocks 
//         private WargaController wargaController;
        
//         @Test
//         public void belumLogin() throws Exception{
//             MockHttpSession session = new MockHttpSession();
//             MockMultipartFile foto = new MockMultipartFile("fotofile", "tes.jpg", "image/jpeg", "foto".getBytes());
//             RedirectAttributes redirectAttributes = mock(RedirectAttributes.class);

//             String kirimLaporan = wargaController.kirimLaporan(new LaporanBencana(), new WilayahRequest(), session, redirectAttributes, "123", foto);

//             assertEquals("redirect:/login", kirimLaporan);
//             verify(laporanRepo, never()).save(any());
//         }

//        @Test
//       public void sudahLogin() throws Exception {
//           MockHttpSession session = new MockHttpSession();
//           session.setAttribute("nik", "1234567800001111");

//           Warga wargaDummy = new Warga();
//           when(wargaRepo.findById("1234567800001111")).thenReturn(Optional.of(wargaDummy));

//           WilayahRequest wilayah = new WilayahRequest();
//           wilayah.setId_provinsi("32");
//           wilayah.setNama_provinsi("Jawa Barat");
//           wilayah.setId_kota_kab("3273");
//           wilayah.setNama_kota_kab("Kota Bandung");
//           wilayah.setId_kec("327301");
//           wilayah.setNama_kec("Sukasari");
//           wilayah.setId_kel("3273011001");
//           wilayah.setNama_kel("Gegerkalong");

//           Provinsi prov = new Provinsi("32", "Jawa Barat");
//           KotaKabupaten kab = new KotaKabupaten("3273", "Kota Bandung", prov);
//           Kecamatan kec = new Kecamatan("327301", "Sukasari", kab);
//           Kelurahan kel = new Kelurahan("3273011001", "Gegerkalong", kec);

//           when(provinsiRepo.findById("32")).thenReturn(Optional.of(prov));
//           when(kotakabRepo.findById("3273")).thenReturn(Optional.of(kab));
//           when(kecamatanRepo.findById("327301")).thenReturn(Optional.of(kec));
//           when(kelurahanRepo.findById("3273011001")).thenReturn(Optional.of(kel));

//           when(laporanRepo.count()).thenReturn(5L);
//           when(statusRepo.findByStatusVerifikasi("Menunggu Verifikasi")).thenReturn(Optional.of(new StatusLaporan()));
//           when(bencanaRepo.findById("B01")).thenReturn(Optional.of(new Bencana()));

//           LaporanBencana laporan = new LaporanBencana();

//           MockMultipartFile foto = new MockMultipartFile("fotofile", "tes.jpg", "image/jpeg", "foto".getBytes());
//           RedirectAttributes redirectAttributes = mock(RedirectAttributes.class);

//           String hasil = wargaController.kirimLaporan(
//               laporan, wilayah, session, redirectAttributes, "B01", foto
//           );

//           assertEquals("Warga/konfirmasi_laporan", hasil);
//           verify(laporanRepo, times(1)).save(any(LaporanBencana.class));
//       }
// }