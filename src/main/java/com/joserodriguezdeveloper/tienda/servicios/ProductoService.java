package com.joserodriguezdeveloper.tienda.servicios;



import com.joserodriguezdeveloper.tienda.dto.ProductoDTO;

import java.util.List;

public interface ProductoService {
    void importarProductosDesdeAPI();


    List<ProductoDTO> listarProducto();


    void eliminarProducto(Long id);

    void guardarProducto(ProductoDTO dto);
}
