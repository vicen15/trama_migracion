package es.gob.ad.servicios.horizontales.trama.migracion.api.rest.tipoUnidad;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import es.gob.ad.servicios.horizontales.trama.migracion.service.edificio.EdificioMigracionService;
import es.gob.ad.servicios.horizontales.trama.migracion.service.tipoUnidad.TipoUnidadMigracionService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class TipoUnidadController implements TipoUnidadApi {

    @Autowired
    private final TipoUnidadMigracionService tipoUnidadMigracionService;

	@SuppressWarnings("rawtypes")
	@Override
	public ResponseEntity migrarTiposDeUnidad() {
		tipoUnidadMigracionService.migrarTipoUnidad();
		return ResponseEntity.ok().build();
	}
    
}