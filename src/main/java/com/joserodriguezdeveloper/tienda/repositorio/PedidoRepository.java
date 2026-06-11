package com.joserodriguezdeveloper.tienda.repositorio;


import com.joserodriguezdeveloper.tienda.modelo.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    // Para que el usuario vea su historial de compras
    List<Pedido> findByIdUsuarioOrderByFechaPedidoDesc(Long idUsuario);
}
