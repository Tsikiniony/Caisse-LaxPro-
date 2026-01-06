package com.sitasarl.sitaweb.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sitasarl.sitaweb.model.Categorie;

@Repository
public interface CategorieRepository extends JpaRepository<Categorie, Integer> {
}
