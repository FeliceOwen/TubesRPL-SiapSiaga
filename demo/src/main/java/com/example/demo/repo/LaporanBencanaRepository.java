package com.example.demo.repo;

import com.example.demo.model.LaporanBencana;
import com.example.demo.repo.RekapLaporanBencana;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LaporanBencanaRepository extends JpaRepository<LaporanBencana, String> {

    @Query("SELECT l FROM LaporanBencana l WHERE l.statusHapus = 0 ORDER BY l.tanggalKejadian DESC")
    List<LaporanBencana> findAllActiveLaporan();

    @Query("SELECT COUNT(l) FROM LaporanBencana l WHERE l.statusHapus = 0 AND LOWER(l.id_bencana.nama_bencana) = LOWER(:namaBencana)")
    long countByNamaBencana(@Param("namaBencana") String namaBencana);

    @Query("""
        SELECT
            laporan.id_laporan AS id,
            laporan.id_bencana.nama_bencana AS bencana,
            laporan.id_status.status_verifikasi AS status,
            CONCAT(
                laporan.id_kel.nama_kel,', ',
                laporan.id_kel.id_kec.nama_kec,', ',
                laporan.id_kel.id_kec.id_kota_kab.nama_kota_kab,', ',
                laporan.id_kel.id_kec.id_kota_kab.id_provinsi.nama_provinsi
            ) AS lokasi,
            laporan.tanggalKejadian AS tanggal,
            laporan.jamKejadian AS jam,
            laporan.catatan AS catatan,
            laporan.foto AS gambar
        FROM
            LaporanBencana AS laporan
        WHERE 
            laporan.id_laporan = :id_laporan
    """)
    RekapLaporanBencana findLaporanByIdWithLocation(@Param("id_laporan") String id_laporan);

    @Query(value="""
        SELECT *
        FROM 
            laporan_bencana AS laporan
        WHERE
            laporan.id_bencana = :id_bencana
        AND
            laporan.status_hapus = 0
        AND
            laporan.id_status != 'ST4'
        AND 
            laporan.id_kel = :id_kel
        AND 
            (laporan.id_sekolah = :id_sekolah
        OR
            laporan.id_sekolah IS NULL AND :id_sekolah IS NULL) OR (laporan.id_sekolah IS NULL AND :id_sekolah IS NULL)
    """, nativeQuery=true)
    List<LaporanBencana> cekLaporanSama(@Param("id_kel")String id_kel, @Param("id_bencana")String id_bencana, @Param("id_sekolah")String id_sekolah);

    @Query("""
        SELECT
            laporan.id_laporan AS id,
            laporan.id_bencana.nama_bencana AS bencana,
            laporan.id_status.id_status AS idStatus,
            laporan.id_status.status_verifikasi AS status,
            CONCAT(
                laporan.id_kel.nama_kel,', ',
                laporan.id_kel.id_kec.nama_kec,', ',
                laporan.id_kel.id_kec.id_kota_kab.nama_kota_kab,', ',
                laporan.id_kel.id_kec.id_kota_kab.id_provinsi.nama_provinsi
            ) AS lokasi,
            sekolah.nama_sekolah AS sekolah,
            laporan.tanggalKejadian AS tanggal,
            laporan.jamKejadian AS jam,
            laporan.catatan AS catatan,
            laporan.foto AS gambar
        FROM
            LaporanBencana AS laporan
        LEFT JOIN
            laporan.id_sekolah AS sekolah
        WHERE 
            laporan.id_warga.nik = :id_warga
        AND
            laporan.statusHapus=0
        ORDER BY laporan.tanggalKejadian DESC,
                 laporan.jamKejadian DESC
    """)
    List<RekapLaporanBencana> findLaporanSaya(@Param("id_warga") String id_warga);

    @Query(value = """
        SELECT
            laporan.id_laporan AS id,
            bencana.nama_bencana AS jenisBencana,
            CONCAT(
                kelurahan.nama_kel,', ',
                kecamatan.nama_kec,', ',
                kota_kabupaten.nama_kota_kab,', ',
                provinsi.nama_provinsi
            ) AS lokasi,
            laporan.tanggal_kejadian AS tanggal,
            laporan.jam_kejadian AS waktu,
            laporan.catatan AS catatan
        FROM laporan_bencana AS laporan
        JOIN bencana
            ON bencana.id_bencana = laporan.id_bencana
        JOIN kelurahan
            ON kelurahan.id_kel = laporan.id_kel
        JOIN kecamatan
            ON kecamatan.id_kec = kelurahan.id_kec
        JOIN kota_kabupaten
            ON kota_kabupaten.id_kota_kab = kecamatan.id_kota_kab
        JOIN provinsi
            ON provinsi.id_provinsi = kota_kabupaten.id_provinsi
        WHERE laporan.id_status = 'ST2'
          AND laporan.status_hapus = 0
        ORDER BY laporan.tanggal_kejadian DESC,
                 laporan.jam_kejadian DESC
        """, nativeQuery = true)
    List<RekapLaporanTerverifikasi> daftarLaporanTerverifikasi();
}
