package com.sitasarl.sitaweb.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.PathVariable;

import com.sitasarl.sitaweb.model.Commande;
import com.sitasarl.sitaweb.model.CommandeDetail;
import com.sitasarl.sitaweb.model.Produit;
import com.sitasarl.sitaweb.service.CommandeService;
import com.sitasarl.sitaweb.service.ProduitService;

@Controller
public class CommandeController {

    private final CommandeService commandeService;
    private final ProduitService produitService;

    public CommandeController(CommandeService commandeService, ProduitService produitService) {
        this.commandeService = commandeService;
        this.produitService = produitService;
    }

    // Pages
    @GetMapping("/commande/nouvelle")
    public String pageNouvelle() { return "commande_new"; }

    @GetMapping("/commandes")
    public String pageListe() { return "commandes"; }

    // API
    @GetMapping("/api/produits/simple")
    @ResponseBody
    public List<Produit> produits() { return produitService.findAll(); }

    @GetMapping("/api/commandes")
    @ResponseBody
    public List<Commande> commandes() { return commandeService.list(); }

    @GetMapping("/api/commandes/{id}/details")
    @ResponseBody
    public List<CommandeDetail> details(@PathVariable Integer id) {
        return commandeService.details(id);
    }

    @GetMapping("/api/commandes/{id}")
    @ResponseBody
    public Commande one(@PathVariable Integer id) {
        return commandeService.findOne(id);
    }

    @PostMapping("/api/commandes")
    public ResponseEntity<Commande> create(@RequestBody Map<String, Object> body) {
        Integer produitId = body.get("produitId") == null ? null : ((Number) body.get("produitId")).intValue();
        Integer quantite = body.get("quantite") == null ? null : ((Number) body.get("quantite")).intValue();
        java.math.BigDecimal montantPaye = null;
        Object mp = body.get("montantPaye");
        if (mp instanceof Number) {
            montantPaye = java.math.BigDecimal.valueOf(((Number) mp).doubleValue());
        } else if (mp instanceof String) {
            try { montantPaye = new java.math.BigDecimal((String) mp); } catch (Exception ignored) {}
        }
        Commande c = commandeService.createSimple(produitId, quantite, montantPaye);
        return new ResponseEntity<>(c, HttpStatus.CREATED);
    }

    @PostMapping("/api/commandes/bulk")
    @ResponseBody
    public ResponseEntity<Commande> createBulk(@RequestBody Map<String, Object> body) {
        java.math.BigDecimal montantPaye = null;
        Object mp = body.get("montantPaye");
        if (mp instanceof Number) {
            montantPaye = java.math.BigDecimal.valueOf(((Number) mp).doubleValue());
        } else if (mp instanceof String) {
            try { montantPaye = new java.math.BigDecimal((String) mp); } catch (Exception ignored) {}
        }
        Object itemsObj = body.get("items");
        if (!(itemsObj instanceof java.util.List)) {
            throw new IllegalArgumentException("'items' doit être une liste");
        }
        java.util.List<?> items = (java.util.List<?>) itemsObj;
        java.util.List<int[]> parsed = new java.util.ArrayList<>();
        for (Object it : items) {
            if (!(it instanceof java.util.Map)) continue;
            java.util.Map<?,?> m = (java.util.Map<?,?>) it;
            Integer produitId = m.get("produitId") == null ? null : ((Number) m.get("produitId")).intValue();
            Integer quantite = m.get("quantite") == null ? null : ((Number) m.get("quantite")).intValue();
            if (produitId == null || quantite == null || quantite <= 0) {
                throw new IllegalArgumentException("Chaque item doit contenir produitId et quantite > 0");
            }
            parsed.add(new int[]{ produitId, quantite });
        }
        Commande c = commandeService.createBulk(parsed, montantPaye);
        return new ResponseEntity<>(c, HttpStatus.CREATED);
    }

    @PostMapping("/api/commandes/{id}/valider")
    public ResponseEntity<Commande> valider(@PathVariable Integer id) {
        Commande c = commandeService.validate(id);
        return ResponseEntity.ok(c);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}
