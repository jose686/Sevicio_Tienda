package com.joserodriguezdeveloper.tienda.serviciosImpl;

import com.joserodriguezdeveloper.tienda.modelo.Categoria;
import com.joserodriguezdeveloper.tienda.repositorio.CategoriaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceImplTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaServiceImpl categoriaService;

    @Test
    void listarTodas_DeberiaRetornarListaDeCategorias() {
        // Arrange
        Categoria cat1 = new Categoria(1L, "Original 1", "Web 1", "slug-1");
        Categoria cat2 = new Categoria(2L, "Original 2", "Web 2", "slug-2");
        when(categoriaRepository.findAll()).thenReturn(Arrays.asList(cat1, cat2));

        // Act
        List<Categoria> resultado = categoriaService.listarTodas();

        // Assert
        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertEquals("Original 1", resultado.get(0).getNombreOriginal());
        verify(categoriaRepository, times(1)).findAll();
    }

    @Test
    void actualizarCategoria_CuandoExiste_DeberiaActualizarYGuardar() {
        // Arrange
        Categoria dto = new Categoria();
        dto.setId(1L);
        dto.setNombreWeb("Electrónica y Hogar");

        Categoria categoriaExistente = new Categoria();
        categoriaExistente.setId(1L);
        categoriaExistente.setNombreOriginal("Electronics");
        categoriaExistente.setNombreWeb("Electro");
        categoriaExistente.setSlug("electro");

        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoriaExistente));
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        categoriaService.actualizarCategoria(dto);

        // Assert
        assertEquals("Electrónica y Hogar", categoriaExistente.getNombreWeb());
        assertEquals("electronica-y-hogar", categoriaExistente.getSlug());
        verify(categoriaRepository, times(1)).findById(1L);
        verify(categoriaRepository, times(1)).save(categoriaExistente);
    }

    @Test
    void actualizarCategoria_CuandoNoExiste_DeberiaLanzarException() {
        // Arrange
        Categoria dto = new Categoria();
        dto.setId(1L);
        dto.setNombreWeb("Nuevo Nombre");

        when(categoriaRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            categoriaService.actualizarCategoria(dto);
        });

        assertEquals("Categoría no encontrada", exception.getMessage());
        verify(categoriaRepository, times(1)).findById(1L);
        verify(categoriaRepository, never()).save(any(Categoria.class));
    }

    @Test
    void eliminarCategoria_CuandoExiste_DeberiaEliminar() {
        // Arrange
        Long id = 1L;
        when(categoriaRepository.existsById(id)).thenReturn(true);
        doNothing().when(categoriaRepository).deleteById(id);

        // Act
        categoriaService.eliminarCategoria(id);

        // Assert
        verify(categoriaRepository, times(1)).existsById(id);
        verify(categoriaRepository, times(1)).deleteById(id);
    }

    @Test
    void eliminarCategoria_CuandoNoExiste_DeberiaLanzarException() {
        // Arrange
        Long id = 1L;
        when(categoriaRepository.existsById(id)).thenReturn(false);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            categoriaService.eliminarCategoria(id);
        });

        assertEquals("No se puede eliminar: Esta categoría tiene productos asociados.", exception.getMessage());
        verify(categoriaRepository, times(1)).existsById(id);
        verify(categoriaRepository, never()).deleteById(id);
    }
}
