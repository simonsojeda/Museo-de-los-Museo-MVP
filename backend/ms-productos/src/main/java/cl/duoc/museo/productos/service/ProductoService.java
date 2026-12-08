package cl.duoc.museo.productos.service;

import cl.duoc.museo.productos.dto.ProductosDto.*;
import cl.duoc.museo.productos.entity.Producto;
import cl.duoc.museo.productos.repository.ProductoRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductoService {
    private final ProductoRepository products;

    public ProductoService(ProductoRepository products) {
        this.products = products;
    }

    public List<Product> list(boolean admin) {
        var result = admin ? products.findAllByDeletedFalseOrderByTitle() : products.findAllByActiveTrueAndDeletedFalseOrderByTitle();
        return result.stream().map(Product::from).toList();
    }

    public Product published(int id) {
        return Product.from(products.findByIdAndActiveTrueAndDeletedFalse(id).orElseThrow(ProductoService::notFound));
    }

    @Transactional
    public Product save(Integer id, ProductInput input) {
        Producto product = id == null ? new Producto() : lock(id);
        product.title = input.title().trim();
        if (product.title.length() < 3) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Título demasiado corto");
        product.category = input.category();
        product.description = input.description().trim();
        product.price = input.price();
        product.stock = input.stock();
        product.weightKg = input.category().equals("Cursos") ? 0 : input.weightKg();
        product.imageKind = input.imageKind();
        product.active = input.active();
        return Product.from(products.save(product));
    }

    @Transactional
    public void remove(int id) {
        Producto product = lock(id);
        product.deleted = true;
        product.active = false;
    }

    Producto lock(int id) {
        return products.lockProduct(id).orElseThrow(ProductoService::notFound);
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Artículo no encontrado");
    }
}
