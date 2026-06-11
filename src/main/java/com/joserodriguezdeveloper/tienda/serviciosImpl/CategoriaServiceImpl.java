package com.joserodriguezdeveloper.tienda.serviciosImpl;


import com.joserodriguezdeveloper.tienda.modelo.Categoria;
import com.joserodriguezdeveloper.tienda.repositorio.CategoriaRepository;
import com.joserodriguezdeveloper.tienda.servicios.CategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaServiceImpl implements CategoriaService {

    private CategoriaRepository categoriaRepository;

    @Autowired
    public CategoriaServiceImpl(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public List<Categoria> listarTodas(){
        return categoriaRepository.findAll();
    }

    @Override
    public void actualizarCategoria(Categoria dto) {
        // 1. Buscamos la entidad real en la base de datos
        Categoria categoria = categoriaRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));

        // 2. Aplicamos los cambios
        categoria.setNombreWeb(dto.getNombreWeb());

        // 3. Generamos el Slug (Lógica de negocio centralizada)
        categoria.setSlug(generarSlug(dto.getNombreWeb()));

        // 4. Guardamos
        categoriaRepository.save(categoria);
    }

    private String generarSlug(String nombre) {
        if (nombre == null) return null;
        return nombre.toLowerCase()
                .replace("á", "a").replace("é", "e").replace("í", "i")
                .replace("ó", "o").replace("ú", "u")
                .replaceAll("[^a-z0-9\\s]", "")
                .replaceAll("\\s+", "-")
                .trim();
    }
    @Override
    public void eliminarCategoria(Long id){

        if (categoriaRepository.existsById(id)){
            categoriaRepository.deleteById(id);
        } else {
        throw new RuntimeException("No se puede eliminar: Esta categoría tiene productos asociados.");
        }
    }
}
