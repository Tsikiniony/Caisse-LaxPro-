package com.sitasarl.sitaweb.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.sitasarl.sitaweb.model.Categorie;
import com.sitasarl.sitaweb.repository.CategorieRepository;

@Service
public class CategorieService {
    private final CategorieRepository repository;

    public CategorieService(CategorieRepository repository) {
        this.repository = repository;
    }

    public List<Categorie> findAll() {
        return repository.findAll();
    }

    public Optional<Categorie> findById(Integer id) {
        return repository.findById(id);
    }

    public Categorie create(Categorie categorie) {
        // laisser JPA générer l'ID
        if (categorie.getNom() != null) {
            categorie.setNom(categorie.getNom().trim());
        }
        if (categorie.getNom() == null || categorie.getNom().isEmpty()) {
            throw new IllegalArgumentException("Le nom de la catégorie est requis");
        }
        return repository.save(categorie);
    }

    public Categorie update(Integer id, Categorie payload) {
        return repository.findById(id)
            .map(existing -> {
                String nom = payload.getNom() != null ? payload.getNom().trim() : null;
                if (nom == null || nom.isEmpty()) {
                    throw new IllegalArgumentException("Le nom de la catégorie est requis");
                }
                existing.setNom(nom);
                return repository.save(existing);
            }).orElseThrow(() -> new RuntimeException("Categorie introuvable"));
    }

    public void delete(Integer id) {
        repository.deleteById(id);
    }
}
