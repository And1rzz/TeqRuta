package com.teqmed.teqruta.catalogo;

import com.teqmed.teqruta.catalogo.dto.TarifaRequest;
import com.teqmed.teqruta.catalogo.model.TarifaCombustibleEntity;
import com.teqmed.teqruta.catalogo.repository.DestinoRepository;
import com.teqmed.teqruta.catalogo.repository.TarifaRepository;
import com.teqmed.teqruta.catalogo.repository.VehiculoRepository;
import com.teqmed.teqruta.catalogo.service.CatalogoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CatalogoServiceTest {

    @Mock
    private DestinoRepository destinoRepository;
    @Mock
    private VehiculoRepository vehiculoRepository;
    @Mock
    private TarifaRepository tarifaRepository;

    @InjectMocks
    private CatalogoService catalogoService;

    @Test
    void noPermiteEliminarUltimoDestinoDelCatastro() {
        when(destinoRepository.count()).thenReturn(1L);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                catalogoService.eliminarDestino(1L)
        );
        assertEquals(400, ex.getStatusCode().value());
    }

    @Test
    void actualizarTarifaActualizaPrecioYFuente() {
        TarifaCombustibleEntity actual = new TarifaCombustibleEntity(1L, 1320, "Base");
        when(tarifaRepository.findById(1L)).thenReturn(Optional.of(actual));
        when(tarifaRepository.save(any(TarifaCombustibleEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        TarifaCombustibleEntity nueva = catalogoService.actualizarTarifa(new TarifaRequest(1380, "Ajuste CNE"));

        assertEquals(1380, nueva.getPrecioLitro());
        assertEquals("Ajuste CNE", nueva.getFuente());
    }
}
