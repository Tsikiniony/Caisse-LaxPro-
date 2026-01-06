package com.sitasarl.sitaweb.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sitasarl.sitaweb.model.Categorie;
import com.sitasarl.sitaweb.model.Produit;
import com.sitasarl.sitaweb.repository.CategorieRepository;
import com.sitasarl.sitaweb.repository.ProduitRepository;

@Service
public class ProduitService {

    private final ProduitRepository produitRepository;
    private final CategorieRepository categorieRepository;
    private final StockService stockService;

    public ProduitService(ProduitRepository produitRepository, CategorieRepository categorieRepository, StockService stockService) {
        this.produitRepository = produitRepository;
        this.categorieRepository = categorieRepository;
        this.stockService = stockService;
    }

    public List<Produit> findAll() { return produitRepository.findAll(); }

    public Optional<Produit> findById(Integer id) { return produitRepository.findById(id); }

    @Transactional
    public Produit create(String nom, Integer categorieId, BigDecimal prix, Integer quantiteInitiale) {
        if (nom == null || nom.trim().isEmpty()) throw new IllegalArgumentException("Le nom du produit est requis");
        if (prix == null || prix.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Le prix doit être >= 0");
        Categorie cat = categorieRepository.findById(categorieId)
            .orElseThrow(() -> new IllegalArgumentException("Categorie introuvable"));
        Produit p = new Produit();
        p.setNom(nom.trim());
        p.setCategorie(cat);
        p.setPrix(prix);
        Produit saved = produitRepository.save(p);
        if (quantiteInitiale != null) {
            stockService.initOrUpdateInitial(saved.getId(), quantiteInitiale);
        }
        return saved;
    }

    @Transactional
    public Produit update(Integer id, String nom, Integer categorieId, BigDecimal prix) {
        Produit p = produitRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Produit introuvable"));
        if (nom != null) {
            String n = nom.trim();
            if (n.isEmpty()) throw new IllegalArgumentException("Le nom du produit est requis");
            p.setNom(n);
        }
        if (categorieId != null) {
            Categorie cat = categorieRepository.findById(categorieId)
                .orElseThrow(() -> new IllegalArgumentException("Categorie introuvable"));
            p.setCategorie(cat);
        }
        if (prix != null) {
            if (prix.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Le prix doit être >= 0");
            p.setPrix(prix);
        }
        return produitRepository.save(p);
    }

    public void delete(Integer id) { produitRepository.deleteById(id); }
}
