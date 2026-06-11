package com.joserodriguezdeveloper.tienda.modelo;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ProductoDetalle {
    @Id
    private Long id; // ID del producto

    @OneToOne
    @MapsId
    private Producto producto;

    private String nombreComercial; // El que verá el cliente en español
    private String slug;            // Para la URL y búsqueda interna [cite: 2025-08-22]

    @Column(columnDefinition = "TEXT")
    private String descripcionCorta; // Para la tarjeta (Card) de la tienda

    @Column(columnDefinition = "TEXT")
    private String descripcionLarga; // El detalle completo con especificaciones
}