package com.joserodriguezdeveloper.tienda.repositorio;


import com.joserodriguezdeveloper.tienda.modelo.ProductoDetalle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoDetalleRepository extends JpaRepository<ProductoDetalle, Long> {


}
