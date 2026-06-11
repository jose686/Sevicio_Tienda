package com.joserodriguezdeveloper.tienda.modelo;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "productos")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    // BigDecimal es obligatorio para temas de dinero (evita errores de redondeo)
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false)
    private Integer stock;

    private Boolean activo = true;

    // Relación con Categoría (Muchos productos pertenecen a una categoría)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_categoria_fk")
    private Categoria categoria;

    // Guardamos el ID de la imagen que gestiona tu otro microservicio
    // Así no duplicamos la lógica de ficheros, solo referenciamos
    @Enumerated(EnumType.STRING) // IMPORTANTE: Guarda el texto en la DB, no el número
    @Column(name = "estado")
    private EstadoProducto estado = EstadoProducto.DESCARGADO;

    // Cambiamos el Long idImagen por un String urlImagen
    @Column(name = "url_imagen")
    private String urlImagen;
    // Dentro de Producto.java
    @OneToOne(mappedBy = "producto", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private ProductoDetalle detalle;

}