package com.joserodriguezdeveloper.tienda.servicios;



import com.joserodriguezdeveloper.tienda.modelo.Categoria;

import java.util.List;


public interface CategoriaService {
    List<Categoria> listarTodas();

    void actualizarCategoria(Categoria categoria);

    void eliminarCategoria(Long id);
}
