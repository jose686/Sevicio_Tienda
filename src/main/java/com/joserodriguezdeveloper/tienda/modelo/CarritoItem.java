package com.joserodriguezdeveloper.tienda.modelo;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "carrito_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CarritoItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // El ID del usuario que viene del Token JWT
    @Column(nullable = false)
    private Long idUsuario;

    // El producto que añade al carrito
    @ManyToOne
    @JoinColumn(name = "id_producto_fk", nullable = false)
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;

    private LocalDateTime fechaAgregado = LocalDateTime.now();
}
