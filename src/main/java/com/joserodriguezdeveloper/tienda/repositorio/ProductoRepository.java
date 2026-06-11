package com.joserodriguezdeveloper.tienda.repositorio;


import com.joserodriguezdeveloper.tienda.modelo.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    // Para mostrar solo los que no están ocultos
    List<Producto> findByActivoTrue();

    // Para filtrar por categoría en la tienda
    List<Producto> findByCategoriaId(Long categoriaId);

    // Buscador simple para el frontend
    List<Producto> findByNombreContainingIgnoreCase(String nombre);
}
