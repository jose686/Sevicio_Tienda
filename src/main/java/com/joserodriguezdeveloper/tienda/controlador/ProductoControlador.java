package com.joserodriguezdeveloper.tienda.controlador;




import com.joserodriguezdeveloper.tienda.dto.ProductoDTO;
import com.joserodriguezdeveloper.tienda.servicios.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/producto")
public class ProductoControlador {

    private final ProductoService productoService;

    @Autowired
    public ProductoControlador(ProductoService productoService) {
        this.productoService = productoService;
    }


    @PostMapping("/ejecutar")
    public ResponseEntity<String> ejecutarImportacion() {
        try {
            productoService.importarProductosDesdeAPI();
            return ResponseEntity.ok("Importación completada con éxito. Revisa tu base de datos.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<ProductoDTO>> listarProductos(){
        return ResponseEntity.ok(productoService.listarProducto());
    }

    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<?> eliminar (@PathVariable Long id){
        productoService.eliminarProducto(id);
        return ResponseEntity.ok().build() ;

    }

    @PostMapping("/guardar")
    public ResponseEntity<?> guardar(@RequestBody ProductoDTO dto) {
        try {
            productoService.guardarProducto(dto);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error al guardar: " + e.getMessage());
        }
    }

}
