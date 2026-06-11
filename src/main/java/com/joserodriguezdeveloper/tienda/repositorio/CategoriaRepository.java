package com.joserodriguezdeveloper.tienda.repositorio;


import com.joserodriguezdeveloper.tienda.modelo.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    Optional<Categoria> findBySlug(String slug);

    Optional<Categoria> findBynombreOriginal(String category);
}
