package com.joserodriguezdeveloper.tienda.controlador;



import com.joserodriguezdeveloper.tienda.modelo.Categoria;
import com.joserodriguezdeveloper.tienda.servicios.CategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private CategoriaService categoriaService;

    @Autowired
    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public ResponseEntity<List<Categoria>> getCategorias() {
        List<Categoria> lista = categoriaService.listarTodas();

        if (lista.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(lista);
    }

    @PostMapping("/guardar")
    public ResponseEntity<?> guardar(@RequestBody Categoria categoria) {
        categoriaService.actualizarCategoria(categoria);
        return ResponseEntity.ok().build();
    }


    private String generarSlug(String nombre) {
        return nombre.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", "") // Quita caracteres raros
                .replaceAll("\\s+", "-")         // Cambia espacios por guiones
                .trim();
    }

    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<?> eliminar (@PathVariable Long id){
        try{
            categoriaService.eliminarCategoria(id);
            return ResponseEntity.ok().build() ;
        }catch (Exception e){
            return ResponseEntity.internalServerError().build();
        }

    }

}
