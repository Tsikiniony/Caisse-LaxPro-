package com.sitasarl.sitaweb.controller;

import java.util.List;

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
import com.sitasarl.sitaweb.service.CategorieService;

@Controller
public class CategorieController {

    private final CategorieService service;

    public CategorieController(CategorieService service) {
        this.service = service;
    }

    // Page view
    @GetMapping({"/", "/categories"})
    public String categoriesPage() {
        return "categories"; // templates/categories.html
    }

    // REST API
    @GetMapping("/api/categories")
    @ResponseBody
    public List<Categorie> all() {
        return service.findAll();
    }

    @GetMapping("/api/categories/{id}")
    public ResponseEntity<Categorie> one(@PathVariable Integer id) {
        return service.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/api/categories")
    public ResponseEntity<Categorie> create(@RequestBody Categorie categorie) {
        Categorie created = service.create(categorie);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/api/categories/{id}")
    public ResponseEntity<Categorie> update(@PathVariable Integer id, @RequestBody Categorie payload) {
        Categorie updated = service.update(id, payload);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/api/categories/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> handleConflict(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("Categorie existe déjà ou violation contrainte");
    }
}
