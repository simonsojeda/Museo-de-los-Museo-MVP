package cl.duoc.museo.catalogo.service;

import cl.duoc.museo.catalogo.configuration.ProductosClient;
import cl.duoc.museo.catalogo.repository.FavoritoRepository;
import cl.duoc.museo.catalogo.repository.MuseoRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CatalogoServiceTest {
    @Test
    void noAgregaFavoritoCuandoLaFichaNoExiste() {
        MuseoRepository museums = mock(MuseoRepository.class);
        FavoritoRepository favorites = mock(FavoritoRepository.class);
        when(museums.findById(404)).thenReturn(Optional.empty());
        var service = new CatalogoService(museums, favorites, mock(ProductosClient.class));

        var error = assertThrows(ResponseStatusException.class, () -> service.addFavorite(1, 404));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verifyNoInteractions(favorites);
    }
}
