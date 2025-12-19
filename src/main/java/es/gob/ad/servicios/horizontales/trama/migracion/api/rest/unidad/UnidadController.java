package es.gob.ad.servicios.horizontales.trama.migracion.api.rest.unidad;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import es.gob.ad.servicios.horizontales.trama.migracion.service.unidad.UnidadMigracionService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class UnidadController implements UnidadApi {

    @Autowired
    private final UnidadMigracionService unidadMigracionService;

	@SuppressWarnings("rawtypes")
	@Override
	public ResponseEntity migrarUnidad() {
		unidadMigracionService.migrarUnidades();
		return ResponseEntity.ok().build();
	}
    
}