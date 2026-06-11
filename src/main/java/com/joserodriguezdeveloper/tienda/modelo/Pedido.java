package com.joserodriguezdeveloper.tienda.modelo;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pedidos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long idUsuario; // Quién compró
    private LocalDateTime fechaPedido = LocalDateTime.now();
    private BigDecimal total; // Suma de todos los productos en ese momento
    private String estado; // PENDIENTE, PAGADO, ENVIADO
}