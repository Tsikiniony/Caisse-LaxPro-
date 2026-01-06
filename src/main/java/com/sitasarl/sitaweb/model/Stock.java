package com.sitasarl.sitaweb.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "stock")
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_stock")
    private Integer id;

    @OneToOne(optional = false)
    @JoinColumn(name = "id_produit", unique = true, nullable = false)
    private Produit produit;

    @Column(name = "quantite_disponible", nullable = false)
    private Integer quantiteDisponible;

    @Column(name = "quantite_initiale", nullable = false)
    private Integer quantiteInitiale;

    public Stock() {}

    public Stock(Integer id, Produit produit, Integer quantiteInitiale, Integer quantiteDisponible) {
        this.id = id;
        this.produit = produit;
        this.quantiteInitiale = quantiteInitiale;
        this.quantiteDisponible = quantiteDisponible;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Produit getProduit() { return produit; }
    public void setProduit(Produit produit) { this.produit = produit; }

    public Integer getQuantiteDisponible() { return quantiteDisponible; }
    public void setQuantiteDisponible(Integer quantiteDisponible) { this.quantiteDisponible = quantiteDisponible; }

    public Integer getQuantiteInitiale() { return quantiteInitiale; }
    public void setQuantiteInitiale(Integer quantiteInitiale) { this.quantiteInitiale = quantiteInitiale; }
}
