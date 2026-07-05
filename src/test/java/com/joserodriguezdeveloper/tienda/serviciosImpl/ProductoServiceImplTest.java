package com.joserodriguezdeveloper.tienda.serviciosImpl;

import com.joserodriguezdeveloper.tienda.dto.FakeStoreProductoDTO;
import com.joserodriguezdeveloper.tienda.dto.ProductoDTO;
import com.joserodriguezdeveloper.tienda.modelo.Categoria;
import com.joserodriguezdeveloper.tienda.modelo.EstadoProducto;
import com.joserodriguezdeveloper.tienda.modelo.Producto;
import com.joserodriguezdeveloper.tienda.modelo.ProductoDetalle;
import com.joserodriguezdeveloper.tienda.repositorio.CategoriaRepository;
import com.joserodriguezdeveloper.tienda.repositorio.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceImplTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    @Test
    void importarProductosDesdeAPI_ConRespuestaValidaYCategoriaExistente_DeberiaImportarProductos() {
        // Arrange
        FakeStoreProductoDTO dto = new FakeStoreProductoDTO();
        dto.setTitle("Producto de Prueba");
        dto.setDescription("Descripción de Prueba");
        dto.setPrice(99.99);
        dto.setCategory("Electronics");
        dto.setImage("http://imagen.jpg");

        FakeStoreProductoDTO[] response = {dto};

        Categoria categoriaExistente = new Categoria(1L, "Electronics", "Electrónica", "electronics");

        when(categoriaRepository.findBynombreOriginal("Electronics")).thenReturn(Optional.of(categoriaExistente));
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        try (MockedConstruction<RestTemplate> mocked = mockConstruction(RestTemplate.class,
                (mock, context) -> {
                    when(mock.getForObject(anyString(), eq(FakeStoreProductoDTO[].class))).thenReturn(response);
                })) {
            
            // Act
            productoService.importarProductosDesdeAPI();

            // Assert
            verify(categoriaRepository, times(1)).findBynombreOriginal("Electronics");
            verify(categoriaRepository, never()).save(any(Categoria.class));
            verify(productoRepository, times(1)).save(any(Producto.class));
        }
    }

    @Test
    void importarProductosDesdeAPI_ConRespuestaValidaYCategoriaNueva_DeberiaCrearCategoriaYImportar() {
        // Arrange
        FakeStoreProductoDTO dto = new FakeStoreProductoDTO();
        dto.setTitle("Producto Nuevo");
        dto.setDescription("Descripción");
        dto.setPrice(10.0);
        dto.setCategory("Books");
        dto.setImage("http://books.jpg");

        FakeStoreProductoDTO[] response = {dto};

        when(categoriaRepository.findBynombreOriginal("Books")).thenReturn(Optional.empty());
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(invocation -> {
            Categoria c = invocation.getArgument(0);
            c.setId(10L);
            return c;
        });
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        try (MockedConstruction<RestTemplate> mocked = mockConstruction(RestTemplate.class,
                (mock, context) -> {
                    when(mock.getForObject(anyString(), eq(FakeStoreProductoDTO[].class))).thenReturn(response);
                })) {

            // Act
            productoService.importarProductosDesdeAPI();

            // Assert
            verify(categoriaRepository, times(1)).findBynombreOriginal("Books");
            verify(categoriaRepository, times(1)).save(any(Categoria.class));
            verify(productoRepository, times(1)).save(any(Producto.class));
        }
    }

    @Test
    void importarProductosDesdeAPI_ConRespuestaNula_NoDeberiaGuardarNada() {
        try (MockedConstruction<RestTemplate> mocked = mockConstruction(RestTemplate.class,
                (mock, context) -> {
                    when(mock.getForObject(anyString(), eq(FakeStoreProductoDTO[].class))).thenReturn(null);
                })) {

            // Act
            productoService.importarProductosDesdeAPI();

            // Assert
            verify(categoriaRepository, never()).findBynombreOriginal(anyString());
            verify(categoriaRepository, never()).save(any(Categoria.class));
            verify(productoRepository, never()).save(any(Producto.class));
        }
    }

    @Test
    void listarProducto_DeberiaRetornarListaDeDTOs() {
        // Arrange
        Categoria cat = new Categoria(1L, "Electronics", "Electrónica", "electronics");
        ProductoDetalle det = new ProductoDetalle(1L, null, "Nombre Comercial", "slug-comercial", "Desc corta", "Desc larga");
        
        Producto p1 = new Producto();
        p1.setId(1L);
        p1.setNombre("Prod 1");
        p1.setPrecio(BigDecimal.valueOf(100.0));
        p1.setDescripcion("Desc 1");
        p1.setStock(5);
        p1.setUrlImagen("http://img1.jpg");
        p1.setEstado(EstadoProducto.PUBLICADO);
        p1.setCategoria(cat);
        p1.setDetalle(det);
        det.setProducto(p1);

        when(productoRepository.findAll()).thenReturn(Collections.singletonList(p1));

        // Act
        List<ProductoDTO> dtos = productoService.listarProducto();

        // Assert
        assertNotNull(dtos);
        assertEquals(1, dtos.size());
        ProductoDTO dto = dtos.get(0);
        assertEquals(1L, dto.getId());
        assertEquals("Prod 1", dto.getNombre());
        assertEquals(BigDecimal.valueOf(100.0), dto.getPrecio());
        assertEquals("Electrónica", dto.getNombreCategoria());
        assertEquals(1L, dto.getCategoriaId());
        assertNotNull(dto.getDetalle());
        assertEquals("Nombre Comercial", dto.getDetalle().getNombreComercial());
        verify(productoRepository, times(1)).findAll();
    }

    @Test
    void entidadADto_ConCategoriaNombreWebNulo_DeberiaUsarNombreOriginal() {
        // Arrange
        Categoria cat = new Categoria(1L, "Electronics", null, "electronics");
        Producto p = new Producto();
        p.setCategoria(cat);

        // Act
        ProductoDTO dto = productoService.entidadADto(p);

        // Assert
        assertEquals("Electronics", dto.getNombreCategoria());
    }

    @Test
    void eliminarProducto_CuandoExiste_DeberiaEliminar() {
        // Arrange
        Long id = 1L;
        when(productoRepository.existsById(id)).thenReturn(true);
        doNothing().when(productoRepository).deleteById(id);

        // Act
        productoService.eliminarProducto(id);

        // Assert
        verify(productoRepository, times(1)).existsById(id);
        verify(productoRepository, times(1)).deleteById(id);
    }

    @Test
    void eliminarProducto_CuandoNoExiste_DeberiaLanzarException() {
        // Arrange
        Long id = 1L;
        when(productoRepository.existsById(id)).thenReturn(false);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            productoService.eliminarProducto(id);
        });

        assertEquals("No se puede eliminar: Este producto.", exception.getMessage());
        verify(productoRepository, times(1)).existsById(id);
        verify(productoRepository, never()).deleteById(anyLong());
    }

    @Test
    void guardarProducto_NuevoSinCategoria_DeberiaCrearYGuardar() {
        // Arrange
        ProductoDTO dto = new ProductoDTO();
        dto.setNombre("Nuevo");
        dto.setDescripcion("Desc");
        dto.setPrecio(BigDecimal.TEN);
        dto.setStock(10);

        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        productoService.guardarProducto(dto);

        // Assert
        verify(productoRepository, times(1)).save(any(Producto.class));
        verify(categoriaRepository, never()).findById(anyLong());
    }

    @Test
    void guardarProducto_NuevoConCategoriaExistente_DeberiaCrearYAsociar() {
        // Arrange
        ProductoDTO dto = new ProductoDTO();
        dto.setNombre("Nuevo");
        dto.setCategoriaId(2L);

        Categoria cat = new Categoria(2L, "Category Original", "Category Web", "slug");
        when(categoriaRepository.findById(2L)).thenReturn(Optional.of(cat));
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        productoService.guardarProducto(dto);

        // Assert
        verify(categoriaRepository, times(1)).findById(2L);
        verify(productoRepository, times(1)).save(argThat(producto -> producto.getCategoria().equals(cat)));
    }

    @Test
    void guardarProducto_NuevoConCategoriaInexistente_DeberiaLanzarException() {
        // Arrange
        ProductoDTO dto = new ProductoDTO();
        dto.setNombre("Nuevo");
        dto.setCategoriaId(2L);

        when(categoriaRepository.findById(2L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            productoService.guardarProducto(dto);
        });

        assertEquals("Categoría no encontrada", exception.getMessage());
        verify(categoriaRepository, times(1)).findById(2L);
        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    void guardarProducto_Existente_DeberiaActualizarYGuardar() {
        // Arrange
        ProductoDTO dto = new ProductoDTO();
        dto.setId(1L);
        dto.setNombre("Nombre Editado");
        dto.setPrecio(BigDecimal.valueOf(15.5));
        dto.setStock(20);

        Producto productoExistente = new Producto();
        productoExistente.setId(1L);
        productoExistente.setNombre("Nombre Original");

        when(productoRepository.findById(1L)).thenReturn(Optional.of(productoExistente));
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        productoService.guardarProducto(dto);

        // Assert
        assertEquals("Nombre Editado", productoExistente.getNombre());
        assertEquals(BigDecimal.valueOf(15.5), productoExistente.getPrecio());
        assertEquals(20, productoExistente.getStock());
        verify(productoRepository, times(1)).findById(1L);
        verify(productoRepository, times(1)).save(productoExistente);
    }

    @Test
    void guardarProducto_ExistenteNoEncontrado_DeberiaLanzarException() {
        // Arrange
        ProductoDTO dto = new ProductoDTO();
        dto.setId(1L);
        dto.setNombre("Nombre Editado");

        when(productoRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            productoService.guardarProducto(dto);
        });

        assertEquals("Producto no encontrado", exception.getMessage());
        verify(productoRepository, times(1)).findById(1L);
        verify(productoRepository, never()).save(any(Producto.class));
    }
}
