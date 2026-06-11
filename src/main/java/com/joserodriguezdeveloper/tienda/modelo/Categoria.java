package com.joserodriguezdeveloper.tienda.modelo;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Getter
@Setter
@Table(name = "categorias")
@NoArgsConstructor
@AllArgsConstructor
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombreOriginal;

    // El nombre que tú escribes para tus clientes (ej: "Tecnología y Gadgets")
    @Column(name = "nombre_web")
    private String nombreWeb;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;



}
