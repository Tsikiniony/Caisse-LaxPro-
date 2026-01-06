package com.sitasarl.sitaweb.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sitasarl.sitaweb.model.Stock;

@Repository
public interface StockRepository extends JpaRepository<Stock, Integer> {
    Optional<Stock> findByProduit_Id(Integer produitId);
    boolean existsByProduit_Id(Integer produitId);
}
