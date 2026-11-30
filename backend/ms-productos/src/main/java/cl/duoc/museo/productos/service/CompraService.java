package cl.duoc.museo.productos.service;

import cl.duoc.museo.productos.dto.ProductosDto.*;
import cl.duoc.museo.productos.entity.Carrito;
import cl.duoc.museo.productos.entity.Producto;
import cl.duoc.museo.productos.entity.Solicitud;
import cl.duoc.museo.productos.repository.CarritoRepository;
import cl.duoc.museo.productos.repository.SolicitudRepository;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CompraService {
    private final CarritoRepository carts;
    private final SolicitudRepository requests;
    private final ProductoService products;

    public CompraService(CarritoRepository carts, SolicitudRepository requests, ProductoService products) {
        this.carts = carts;
        this.requests = requests;
        this.products = products;
    }

    @Transactional(readOnly = true)
    public List<CartLine> cart(int userId) {
        return carts.findById(userId).stream().flatMap(cart -> cart.lines.entrySet().stream())
            .sorted(Map.Entry.comparingByKey())
            .map(line -> new CartLine(userId, line.getKey(), line.getValue())).toList();
    }

    @Transactional
    public void setQuantity(int userId, int productId, int quantity) {
        Carrito cart = lockCart(userId);
        if (quantity == 0) {
            cart.lines.remove(productId);
            return;
        }
        available(productId, quantity, false);
        if (!cart.lines.containsKey(productId) && cart.lines.size() >= 20) {
            throw conflict("El carrito admite hasta 20 artículos distintos");
        }
        cart.lines.put(productId, quantity);
    }

    @Transactional
    public Request checkout(int userId, Checkout input) {
        Carrito cart = lockCart(userId);
        String operationId = input.operationId().toString();
        var prior = requests.findByUserIdAndOperationId(userId, operationId);
        if (prior.isPresent()) return existing(prior.get(), "Producto");
        if (cart.lines.isEmpty()) throw conflict("El carrito está vacío");

        Solicitud request = request(userId, operationId, "Producto");
        int subtotal = 0;
        double weight = 0;
        // Siempre se bloquean los artículos por ID ascendente.
        for (var line : cart.lines.entrySet().stream().sorted(Map.Entry.comparingByKey()).toList()) {
            int quantity = line.getValue();
            Producto product = available(line.getKey(), quantity, false);
            request.lines.add(reserve(product, quantity));
            subtotal += product.price * quantity;
            weight += product.weightKg * quantity;
        }
        Zone zone = input.zone();
        int shipping = zone.base + (int) Math.ceil(weight * zone.perKg);
        if (input.express()) shipping = (int) Math.ceil(shipping * 1.6);
        request.amount = subtotal + shipping;
        request.title = "Pedido de " + cart.lines.size() + " artículo(s) · " + zone.label;
        cart.lines.clear();
        return Request.from(requests.save(request));
    }

    @Transactional
    public Request enroll(int userId, Enrollment input) {
        // El carrito también serializa las solicitudes concurrentes de una misma cuenta.
        lockCart(userId);
        String operationId = input.operationId().toString();
        var prior = requests.findByUserIdAndOperationId(userId, operationId);
        if (prior.isPresent()) return existing(prior.get(), "Curso");
        Producto course = available(input.productId(), 1, true);
        Solicitud request = request(userId, operationId, "Curso");
        request.title = "Inscripción: " + course.title;
        request.amount = course.price;
        request.lines.add(reserve(course, 1));
        return Request.from(requests.save(request));
    }

    public List<Request> requests(int userId, boolean admin) {
        var result = admin ? requests.findAllByOrderByCreatedAtDesc() : requests.findAllByUserIdOrderByCreatedAtDesc(userId);
        return result.stream().map(Request::from).toList();
    }

    @Transactional
    public Request status(int id, Status input) {
        Solicitud request = requests.lockRequest(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Solicitud no encontrada"));
        if (!request.status.equals(input.status())) {
            request.status = input.status();
            request.updatedAt = System.currentTimeMillis();
        }
        return Request.from(request);
    }

    private Carrito lockCart(int userId) {
        carts.createIfMissing(userId);
        return carts.lockCart(userId);
    }

    private Producto available(int id, int quantity, boolean course) {
        Producto product = products.lock(id);
        if (!product.active || product.category.equals("Cursos") != course || product.stock < quantity) {
            throw conflict("Artículo o cantidad no disponible");
        }
        return product;
    }

    private static Solicitud.Linea reserve(Producto product, int quantity) {
        product.stock -= quantity;
        return new Solicitud.Linea(product.id, product.title, product.price, quantity);
    }

    private static Solicitud request(int userId, String id, String category) {
        Solicitud request = new Solicitud();
        request.userId = userId;
        request.operationId = id;
        request.category = category;
        return request;
    }

    private static Request existing(Solicitud prior, String category) {
        if (!prior.category.equals(category)) throw conflict("Identificador de operación ya utilizado");
        return Request.from(prior);
    }

    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
