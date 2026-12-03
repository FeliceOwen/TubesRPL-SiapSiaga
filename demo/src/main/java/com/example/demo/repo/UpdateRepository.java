package com.example.demo.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.UpdateBencana;

public interface UpdateRepository  extends JpaRepository<UpdateBencana, String>{
    
}
