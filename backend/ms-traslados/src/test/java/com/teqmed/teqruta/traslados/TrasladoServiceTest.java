package com.teqmed.teqruta.traslados;

import com.teqmed.teqruta.traslados.dto.TrasladoRequest;
import com.teqmed.teqruta.traslados.dto.ValidacionRequest;
import com.teqmed.teqruta.traslados.model.TrasladoEntity;
import com.teqmed.teqruta.traslados.repository.TrasladoRepository;
import com.teqmed.teqruta.traslados.service.TrasladoService;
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
class TrasladoServiceTest {

    @Mock
    private TrasladoRepository repository;

    @InjectMocks
    private TrasladoService service;

    @Test
    void calculaCostoCombustibleYDetectaDesviacionCorrectamente() {
        assertEquals(13200, TrasladoService.calcularCostoCombustible(150, 15.0, 1320));
        assertFalse(TrasladoService.detectarDesviacion(120, 100));
        assertTrue(TrasladoService.detectarDesviacion(121, 100));
    }

    @Test
    void registrarTrasladoCalculaTotalEnServidorYMarcaDesviacion() {
        when(repository.findByClienteLocalId(5001L)).thenReturn(Optional.empty());
        when(repository.save(any(TrasladoEntity.class))).thenAnswer(inv -> {
            TrasladoEntity e = inv.getArgument(0);
            e.setId(10L);
            return e;
        });

        TrasladoRequest req = new TrasladoRequest(
                5001L, "Nicolás Ruiz", "Citroën Berlingo", "Empresa",
                "Centro de Diálisis Chillán", "Chillán", "08:30", "13:00",
                204, 260, 5600, 1320, 13.0, null,
                "Lat: -36.6063, Lon: -72.1023", "", "Pendiente", ""
        );

        TrasladoEntity creado = service.registrar(req);

        assertEquals(10L, creado.getId());
        assertEquals(26400, creado.getCostoCombustible());
        assertEquals(32000, creado.getCostoTotal());
        assertTrue(creado.isTieneDesviacion());
    }

    @Test
    void validacionConEstadoInvalidoLanzaBadRequest() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                service.actualizarValidacion(1L, new ValidacionRequest("Desconocido", ""))
        );
        assertEquals(400, ex.getStatusCode().value());
    }
}
