package com.example.demo.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.model.UpdateBencana;

import java.util.List;

public interface UpdateRepository  extends JpaRepository<UpdateBencana, String>{
    @Query("SELECT u FROM UpdateBencana u WHERE u.id_laporan.id_laporan = :idLaporan ORDER BY u.tanggal_update DESC, u.jam_update DESC")
    List<UpdateBencana> findByIdLaporan(@Param("idLaporan") String idLaporan);
}
