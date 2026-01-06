package com.sitasarl.sitaweb.service;

import java.time.LocalDateTime;
import java.util.List;
import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sitasarl.sitaweb.model.Commande;
import com.sitasarl.sitaweb.model.CommandeDetail;
import com.sitasarl.sitaweb.model.Produit;
import com.sitasarl.sitaweb.repository.CommandeDetailRepository;
import com.sitasarl.sitaweb.repository.CommandeRepository;
import com.sitasarl.sitaweb.repository.ProduitRepository;

@Service
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final CommandeDetailRepository detailRepository;
    private final ProduitRepository produitRepository;
    private final StockService stockService;

    public CommandeService(CommandeRepository commandeRepository,
                           CommandeDetailRepository detailRepository,
                           ProduitRepository produitRepository,
                           StockService stockService) {
        this.commandeRepository = commandeRepository;
        this.detailRepository = detailRepository;
        this.produitRepository = produitRepository;
        this.stockService = stockService;
    }

    public List<Commande> list() { return commandeRepository.findAll(); }

    public List<CommandeDetail> details(Integer commandeId) {
        Commande cmd = commandeRepository.findById(commandeId)
            .orElseThrow(() -> new IllegalArgumentException("Commande introuvable"));
        return detailRepository.findByCommande(cmd);
    }

    public Commande findOne(Integer id) {
        return commandeRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Commande introuvable"));
    }

    @Transactional
    public Commande createBulk(java.util.List<int[]> items, BigDecimal montantPaye) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Items requis");
        }
        Commande cmd = new Commande();
        cmd.setDateCommande(LocalDateTime.now());
        cmd.setStatut("EN_ATTENTE");

        BigDecimal total = BigDecimal.ZERO;
        Commande saved = commandeRepository.save(cmd);

        for (int[] it : items) {
            Integer produitId = it[0];
            Integer quantite = it[1];
            if (produitId == null || quantite == null || quantite <= 0) {
                throw new IllegalArgumentException("Chaque item doit contenir produitId et quantite > 0");
            }
            Produit p = produitRepository.findById(produitId)
                .orElseThrow(() -> new IllegalArgumentException("Produit introuvable: " + produitId));
            BigDecimal line = p.getPrix().multiply(BigDecimal.valueOf(quantite));
            total = total.add(line);
            CommandeDetail d = new CommandeDetail();
            d.setCommande(saved);
            d.setProduit(p);
            d.setQuantite(quantite);
            detailRepository.save(d);
        }

        saved.setMontantTotal(total);
        saved.setMontantPaye(montantPaye);
        return commandeRepository.save(saved);
    }

    @Transactional
    public Commande createSimple(Integer produitId, Integer quantite, BigDecimal montantPaye) {
        if (produitId == null || quantite == null || quantite <= 0) {
            throw new IllegalArgumentException("Produit et quantité requis");
        }
        Produit p = produitRepository.findById(produitId)
            .orElseThrow(() -> new IllegalArgumentException("Produit introuvable"));
        Commande cmd = new Commande();
        cmd.setDateCommande(LocalDateTime.now());
        cmd.setStatut("EN_ATTENTE");
        BigDecimal total = p.getPrix().multiply(BigDecimal.valueOf(quantite));
        cmd.setMontantTotal(total);
        cmd.setMontantPaye(montantPaye);
        Commande saved = commandeRepository.save(cmd);

        CommandeDetail d = new CommandeDetail();
        d.setCommande(saved);
        d.setProduit(p);
        d.setQuantite(quantite);
        detailRepository.save(d);

        return saved;
    }

    @Transactional
    public Commande validate(Integer commandeId) {
        Commande cmd = commandeRepository.findById(commandeId)
            .orElseThrow(() -> new IllegalArgumentException("Commande introuvable"));
        if ("VALIDEE".equalsIgnoreCase(cmd.getStatut())) {
            throw new IllegalArgumentException("Commande déjà validée");
        }
        // consommer le stock pour chaque détail
        List<CommandeDetail> details = detailRepository.findByCommande(cmd);
        for (CommandeDetail d : details) {
            stockService.consommer(d.getProduit().getId(), d.getQuantite());
        }
        cmd.setStatut("VALIDEE");
        return commandeRepository.save(cmd);
    }
}
