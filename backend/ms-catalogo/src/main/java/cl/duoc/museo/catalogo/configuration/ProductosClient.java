package cl.duoc.museo.catalogo.configuration;

import cl.duoc.museo.catalogo.dto.CatalogoDto.Product;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "ms-productos")
public interface ProductosClient {
    @GetMapping("/api/products")
    List<Product> published();
}
