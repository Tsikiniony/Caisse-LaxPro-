package com.sitasarl.sitaweb.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.dao.DataIntegrityViolationException;

import com.sitasarl.sitaweb.model.Categorie;
import com.sitasarl.sitaweb.model.Produit;
import com.sitasarl.sitaweb.service.CategorieService;
import com.sitasarl.sitaweb.service.ProduitService;

@Controller
public class ProduitController {

    private final ProduitService produitService;
    private final CategorieService categorieService;

    public ProduitController(ProduitService produitService, CategorieService categorieService) {
        this.produitService = produitService;
        this.categorieService = categorieService;
    }

    // Page view
    @GetMapping("/produits")
    public String produitsPage() { return "produits"; }

    // REST API Produits
    @GetMapping("/api/produits")
    @ResponseBody
    public List<Produit> all() { return produitService.findAll(); }

    @GetMapping("/api/produits/{id}")
    public ResponseEntity<Produit> one(@PathVariable Integer id) {
        return produitService.findById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/api/produits")
    public ResponseEntity<Produit> create(@RequestBody Map<String, Object> payload) {
        String nom = (String) payload.get("nom");
        Integer categorieId = payload.get("categorieId") == null ? null : ((Number) payload.get("categorieId")).intValue();
        BigDecimal prix = payload.get("prix") == null ? null : new BigDecimal(payload.get("prix").toString());
        Integer qInit = payload.get("quantiteInitiale") == null ? null : ((Number) payload.get("quantiteInitiale")).intValue();
        Produit created = produitService.create(nom, categorieId, prix, qInit);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/api/produits/{id}")
    public ResponseEntity<Produit> update(@PathVariable Integer id, @RequestBody Map<String, Object> payload) {
        String nom = (String) payload.get("nom");
        Integer categorieId = payload.get("categorieId") == null ? null : ((Number) payload.get("categorieId")).intValue();
        BigDecimal prix = payload.get("prix") == null ? null : new BigDecimal(payload.get("prix").toString());
        Produit updated = produitService.update(id, nom, categorieId, prix);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/api/produits/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        produitService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // Pour remplir le select catégories dans le front
    @GetMapping("/api/produits/categories")
    @ResponseBody
    public List<Categorie> categories() { return categorieService.findAll(); }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> handleConflict(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("Violation de contrainte");
    }
}
