package com.joserodriguezdeveloper.tienda.repositorio;

import com.joserodriguezdeveloper.tienda.modelo.CarritoItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarritoItemRepository extends JpaRepository<CarritoItem, Long> {

    // Fundamental para recuperar el carrito de un usuario específico
    List<CarritoItem> findByIdUsuario(Long idUsuario);

    // Para vaciar el carrito después de la compra
    void deleteByIdUsuario(Long idUsuario);
}
