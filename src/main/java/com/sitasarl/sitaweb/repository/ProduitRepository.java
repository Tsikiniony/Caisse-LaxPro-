package com.sitasarl.sitaweb.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sitasarl.sitaweb.model.Produit;

@Repository
public interface ProduitRepository extends JpaRepository<Produit, Integer> {
}
