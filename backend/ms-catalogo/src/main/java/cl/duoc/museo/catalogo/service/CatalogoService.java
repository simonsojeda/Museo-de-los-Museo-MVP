package cl.duoc.museo.catalogo.service;

import cl.duoc.museo.catalogo.configuration.ProductosClient;
import cl.duoc.museo.catalogo.dto.CatalogoDto.*;
import cl.duoc.museo.catalogo.entity.Museo;
import cl.duoc.museo.catalogo.repository.FavoritoRepository;
import cl.duoc.museo.catalogo.repository.MuseoRepository;
import feign.FeignException;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CatalogoService {
    private final MuseoRepository museums;
    private final FavoritoRepository favorites;
    private final ProductosClient products;

    public CatalogoService(MuseoRepository museums, FavoritoRepository favorites, ProductosClient products) {
        this.museums = museums;
        this.favorites = favorites;
        this.products = products;
    }

    public List<Museum> museums() {
        return museums.findAllByOrderByNameAsc().stream().map(Museum::from).toList();
    }

    public Museum museum(int id) {
        return Museum.from(requireMuseum(id));
    }

    @Transactional
    public Museum save(Integer id, MuseumInput input) {
        Museo museum = id == null ? new Museo() : requireMuseum(id);
        museum.name = input.name().trim();
        if (museum.name.length() < 3) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre demasiado corto");
        museum.country = input.country().trim();
        museum.city = input.city().trim();
        museum.description = input.description().trim();
        museum.project = input.project().trim();
        museum.lat = input.lat();
        museum.lon = input.lon();
        museum.virtualUrl = input.virtualUrl();
        museum.featured = input.featured();
        return Museum.from(museums.save(museum));
    }

    @Transactional
    public void removeMuseum(int id) {
        museums.delete(requireMuseum(id));
    }

    public List<Favorite> favorites(int userId) {
        return favorites.findAllByUserIdOrderByMuseumId(userId).stream()
            .map(favorite -> new Favorite(userId, favorite.museumId)).toList();
    }

    @Transactional
    public void addFavorite(int userId, int museumId) {
        requireMuseum(museumId);
        try {
            favorites.insertIfMissing(userId, museumId);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La ficha cambió durante la operación", exception);
        }
    }

    @Transactional
    public void removeFavorite(int userId, int museumId) {
        favorites.deleteByUserIdAndMuseumId(userId, museumId);
    }

    public List<Product> catalog() {
        try {
            return products.published();
        } catch (FeignException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "El servicio de productos no está disponible", exception);
        }
    }

    private Museo requireMuseum(int id) {
        return museums.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Museo no encontrado"));
    }
}
