package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Partida;

@Repository
public interface PartidaRepository extends JpaRepository<Partida, Long> {
    List<Partida> findByOrderByPuntuacionDesc();
    
    List<Partida> findByPuntuacionGreaterThanEqual(int puntos);
}