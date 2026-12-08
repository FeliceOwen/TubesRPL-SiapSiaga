package com.example.demo.repo;

import java.time.LocalDate;
import java.time.LocalTime;




public interface RekapLaporanBencana {

    String getId();

    String getBencana();

    String getIdStatus();

    String getStatus();

    String getLokasi();
    
    String getSekolah();

    LocalDate getTanggal();

    LocalTime getJam();

    String getCatatan();

    String getGambar();
}

