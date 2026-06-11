package com.joserodriguezdeveloper.tienda.dto;



import com.joserodriguezdeveloper.tienda.modelo.EstadoProducto;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductoDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private Integer stock;
    private String urlImagen;
    private EstadoProducto estado;
    // En lugar de enviar TODA la entidad categoría,
    // enviamos solo lo que el frontend necesita pintar.
    private String nombreCategoria;
    private Long categoriaId;
    private ProductoDetalleDTO detalle;
}