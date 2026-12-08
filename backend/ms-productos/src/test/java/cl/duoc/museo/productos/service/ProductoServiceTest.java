package cl.duoc.museo.productos.service;

import cl.duoc.museo.productos.dto.ProductosDto.ProductInput;
import cl.duoc.museo.productos.entity.Producto;
import cl.duoc.museo.productos.repository.ProductoRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProductoServiceTest {
    @Test
    void creaCursoSinPesoDeDespacho() {
        var products = mock(ProductoRepository.class);
        when(products.save(any(Producto.class))).thenAnswer(call -> {
            Producto product = call.getArgument(0);
            product.id = 12;
            return product;
        });
        var input = new ProductInput(" Curso de museo ", "Cursos", "Descripción", 1000, 2, 5.0, "course", true);

        var result = new ProductoService(products).save(null, input);
        assertEquals("Curso de museo", result.title());
        assertEquals(0.0, result.weightKg());
    }
}
