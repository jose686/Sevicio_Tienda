package com.joserodriguezdeveloper.tienda.serviciosImpl;


import com.joserodriguezdeveloper.tienda.dto.FakeStoreProductoDTO;
import com.joserodriguezdeveloper.tienda.dto.ProductoDTO;
import com.joserodriguezdeveloper.tienda.dto.ProductoDetalleDTO;
import com.joserodriguezdeveloper.tienda.modelo.Categoria;
import com.joserodriguezdeveloper.tienda.modelo.EstadoProducto;
import com.joserodriguezdeveloper.tienda.modelo.Producto;
import com.joserodriguezdeveloper.tienda.repositorio.CategoriaRepository;
import com.joserodriguezdeveloper.tienda.repositorio.ProductoRepository;
import com.joserodriguezdeveloper.tienda.servicios.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductoServiceImpl implements ProductoService {

    private ProductoRepository productoRepository;
    private CategoriaRepository categoriaRepository;

    @Autowired
    public ProductoServiceImpl(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public void importarProductosDesdeAPI() {
        RestTemplate restTemplate = new RestTemplate();
        String url = "https://fakestoreapi.com/products";

        // Descargamos el JSON como un array de nuestro DTO
        FakeStoreProductoDTO[] response = restTemplate.getForObject(url, FakeStoreProductoDTO[].class);

        if (response != null) {
            for (FakeStoreProductoDTO dto : response) {
                // Buscamos o creamos la categoría para que no dé error de FK
                Categoria cat = categoriaRepository.findBynombreOriginal(dto.getCategory())
                        .orElseGet(() -> {
                            Categoria nueva = new Categoria();
                            nueva.setNombreOriginal(dto.getCategory());
                            nueva.setSlug(dto.getCategory().toLowerCase().replace(" ", "-"));
                            return categoriaRepository.save(nueva);
                        });

                Producto p = new Producto();
                p.setNombre(dto.getTitle());
                p.setDescripcion(dto.getDescription());
                p.setPrecio(BigDecimal.valueOf(dto.getPrice()));
                p.setStock(10); // Inventario inicial por defecto
                p.setCategoria(cat);
                p.setUrlImagen(dto.getImage());
                p.setEstado(EstadoProducto.DESCARGADO); // Tu Enum profesional

                productoRepository.save(p);
            }
        }
    }

    @Override
    public List<ProductoDTO> listarProducto() {
        List<Producto> productos = productoRepository.findAll();
        return productos.stream()
                .map(this::entidadADto)
                .collect(Collectors.toList());


    }

    public ProductoDTO entidadADto(Producto producto) {
        ProductoDTO dto = new ProductoDTO();
        dto.setId(producto.getId());
        dto.setNombre(producto.getNombre());
        dto.setPrecio(producto.getPrecio());
        dto.setDescripcion(producto.getDescripcion());
        dto.setStock(producto.getStock());
        dto.setUrlImagen(producto.getUrlImagen());
        dto.setEstado(producto.getEstado());

        // 1. Mapeo de Categoría (Lo que ya tenías y funciona)
        if (producto.getCategoria() != null) {
            String nombreAMostrar = (producto.getCategoria().getNombreWeb() != null)
                    ? producto.getCategoria().getNombreWeb()
                    : producto.getCategoria().getNombreOriginal();
            dto.setNombreCategoria(nombreAMostrar);
            dto.setCategoriaId(producto.getCategoria().getId());
        }

        // 2. LA PIEZA QUE FALTA: Llenar el objeto 'detalle'
        if (producto.getDetalle() != null) {
            ProductoDetalleDTO detalleDto = new ProductoDetalleDTO();
            detalleDto.setNombreComercial(producto.getDetalle().getNombreComercial());
            detalleDto.setSlug(producto.getDetalle().getSlug());
            detalleDto.setDescripcionCorta(producto.getDetalle().getDescripcionCorta());
            detalleDto.setDescripcionLarga(producto.getDetalle().getDescripcionLarga());

            dto.setDetalle(detalleDto); // <--- Aquí es donde deja de ser null en el JSON
        }

        return dto;
    }


    @Override
    public void eliminarProducto(Long id){

        if (productoRepository.existsById(id)){
            productoRepository.deleteById(id);
        } else {
            throw new RuntimeException("No se puede eliminar: Este producto.");
        }
    }


    @Override
    public void guardarProducto(ProductoDTO dto) {
        Producto producto;

        // Si tiene ID, es una actualización; si no, es uno nuevo
        if (dto.getId() != null) {
            producto = productoRepository.findById(dto.getId())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        } else {
            producto = new Producto();
        }

        // Actualizamos los campos básicos
        producto.setNombre(dto.getNombre());
        producto.setDescripcion(dto.getDescripcion());
        producto.setPrecio(dto.getPrecio());
        producto.setStock(dto.getStock());

        // IMPORTANTE: Buscamos la categoría por ID para mantener la relación [cite: 2025-08-22]
        if (dto.getCategoriaId() != null) {
            Categoria cat = categoriaRepository.findById(dto.getCategoriaId())
                    .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
            producto.setCategoria(cat);
        }

        productoRepository.save(producto);
    }

}
