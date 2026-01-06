package com.sitasarl.sitaweb.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sitasarl.sitaweb.model.Commande;
import com.sitasarl.sitaweb.model.CommandeDetail;

@Repository
public interface CommandeDetailRepository extends JpaRepository<CommandeDetail, Integer> {
    List<CommandeDetail> findByCommande(Commande commande);
}
