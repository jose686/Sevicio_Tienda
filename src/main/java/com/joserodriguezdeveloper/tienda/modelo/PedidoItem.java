package com.joserodriguezdeveloper.tienda.modelo;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "pedido_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PedidoItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_pedido_fk")
    private Pedido pedido;

    @ManyToOne
    @JoinColumn(name = "id_producto_fk")
    private Producto producto;

    private Integer cantidad;
    private BigDecimal precioUnitario; // ¡IMPORTANTE! El precio al que se vendió ese día
}