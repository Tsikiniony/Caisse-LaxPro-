package com.sitasarl.sitaweb.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

import java.util.Map;
import java.util.List;

import com.sitasarl.sitaweb.model.Stock;
import com.sitasarl.sitaweb.service.StockService;

@Controller
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    // Page view
    @GetMapping("/stocks")
    public String stocksPage() { return "stocks"; }

    // Product-centric endpoints
    @GetMapping("/api/stock/{produitId}")
    @ResponseBody
    public Stock get(@PathVariable Integer produitId) {
        return stockService.getByProduit(produitId);
    }

    @PostMapping("/api/stock/{produitId}/init")
    public ResponseEntity<Stock> init(@PathVariable Integer produitId, @RequestBody Map<String, Object> body) {
        Integer qInit = body.get("quantiteInitiale") == null ? null : ((Number) body.get("quantiteInitiale")).intValue();
        Stock s = stockService.initOrUpdateInitial(produitId, qInit);
        return new ResponseEntity<>(s, HttpStatus.OK);
    }

    @PostMapping("/api/stock/{produitId}/consommer")
    public ResponseEntity<Stock> consommer(@PathVariable Integer produitId, @RequestBody Map<String, Object> body) {
        Integer q = body.get("quantite") == null ? null : ((Number) body.get("quantite")).intValue();
        Stock s = stockService.consommer(produitId, q);
        return ResponseEntity.ok(s);
    }

    // CRUD endpoints
    @GetMapping("/api/stocks")
    @ResponseBody
    public List<Stock> all() { return stockService.findAll(); }

    @GetMapping("/api/stocks/{id}")
    public ResponseEntity<Stock> one(@PathVariable Integer id) {
        return stockService.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/api/stocks")
    public ResponseEntity<Stock> create(@RequestBody Map<String, Object> body) {
        Integer produitId = body.get("produitId") == null ? null : ((Number) body.get("produitId")).intValue();
        Integer qInit = body.get("quantiteInitiale") == null ? null : ((Number) body.get("quantiteInitiale")).intValue();
        Integer qDisp = body.get("quantiteDisponible") == null ? null : ((Number) body.get("quantiteDisponible")).intValue();
        Stock s = stockService.create(produitId, qInit, qDisp);
        return new ResponseEntity<>(s, HttpStatus.CREATED);
    }

    @PutMapping("/api/stocks/{id}")
    public ResponseEntity<Stock> update(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        Integer qInit = body.get("quantiteInitiale") == null ? null : ((Number) body.get("quantiteInitiale")).intValue();
        Integer qDisp = body.get("quantiteDisponible") == null ? null : ((Number) body.get("quantiteDisponible")).intValue();
        Stock s = stockService.update(id, qInit, qDisp);
        return ResponseEntity.ok(s);
    }

    @DeleteMapping("/api/stocks/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        stockService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> handleConflict(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("Violation de contrainte");
    }
}
