package com.sitasarl.sitaweb.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sitasarl.sitaweb.model.Produit;
import com.sitasarl.sitaweb.model.Stock;
import com.sitasarl.sitaweb.repository.ProduitRepository;
import com.sitasarl.sitaweb.repository.StockRepository;

import java.util.List;
import java.util.Optional;

@Service
public class StockService {

    private final StockRepository stockRepository;
    private final ProduitRepository produitRepository;

    public StockService(StockRepository stockRepository, ProduitRepository produitRepository) {
        this.stockRepository = stockRepository;
        this.produitRepository = produitRepository;
    }

    public Stock getByProduit(Integer produitId) {
        return stockRepository.findByProduit_Id(produitId)
            .orElse(null);
    }

    public List<Stock> findAll() { return stockRepository.findAll(); }

    public Optional<Stock> findById(Integer id) { return stockRepository.findById(id); }

    @Transactional
    public Stock create(Integer produitId, Integer quantiteInitiale, Integer quantiteDisponible) {
        if (produitId == null) throw new IllegalArgumentException("Produit requis");
        if (quantiteInitiale == null || quantiteInitiale < 0) throw new IllegalArgumentException("Quantité initiale invalide");
        if (quantiteDisponible == null) quantiteDisponible = quantiteInitiale;
        if (quantiteDisponible < 0) throw new IllegalArgumentException("Quantité disponible invalide");
        if (stockRepository.existsByProduit_Id(produitId)) throw new IllegalArgumentException("Stock déjà existant pour ce produit");
        Produit produit = produitRepository.findById(produitId)
            .orElseThrow(() -> new IllegalArgumentException("Produit introuvable"));
        Stock s = new Stock();
        s.setProduit(produit);
        s.setQuantiteInitiale(quantiteInitiale);
        s.setQuantiteDisponible(quantiteDisponible);
        return stockRepository.save(s);
    }

    @Transactional
    public Stock update(Integer id, Integer quantiteInitiale, Integer quantiteDisponible) {
        Stock s = stockRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Stock introuvable"));
        if (quantiteInitiale != null) {
            if (quantiteInitiale < 0) throw new IllegalArgumentException("Quantité initiale invalide");
            s.setQuantiteInitiale(quantiteInitiale);
        }
        if (quantiteDisponible != null) {
            if (quantiteDisponible < 0) throw new IllegalArgumentException("Quantité disponible invalide");
            s.setQuantiteDisponible(quantiteDisponible);
        }
        return stockRepository.save(s);
    }

    public void delete(Integer id) { stockRepository.deleteById(id); }

    @Transactional
    public Stock initOrUpdateInitial(Integer produitId, Integer quantiteInitiale) {
        if (quantiteInitiale == null || quantiteInitiale < 0) throw new IllegalArgumentException("Quantité initiale invalide");
        Produit produit = produitRepository.findById(produitId)
            .orElseThrow(() -> new IllegalArgumentException("Produit introuvable"));
        Stock stock = stockRepository.findByProduit_Id(produitId).orElse(null);
        if (stock == null) {
            stock = new Stock();
            stock.setProduit(produit);
            stock.setQuantiteInitiale(quantiteInitiale);
            stock.setQuantiteDisponible(quantiteInitiale);
        } else {
            // Met à jour l'initiale et recalcule la dispo si nécessaire
            int diff = quantiteInitiale - (stock.getQuantiteInitiale() == null ? 0 : stock.getQuantiteInitiale());
            stock.setQuantiteInitiale(quantiteInitiale);
            stock.setQuantiteDisponible(Math.max(0, (stock.getQuantiteDisponible() == null ? 0 : stock.getQuantiteDisponible()) + diff));
        }
        return stockRepository.save(stock);
    }

    @Transactional
    public Stock consommer(Integer produitId, Integer quantite) {
        if (quantite == null || quantite <= 0) throw new IllegalArgumentException("Quantité invalide");
        Stock stock = stockRepository.findByProduit_Id(produitId)
            .orElseThrow(() -> new IllegalArgumentException("Stock introuvable pour le produit"));
        int dispo = stock.getQuantiteDisponible() == null ? 0 : stock.getQuantiteDisponible();
        if (dispo < quantite) throw new IllegalArgumentException("Stock insuffisant");
        stock.setQuantiteDisponible(dispo - quantite);
        return stockRepository.save(stock);
    }
}
