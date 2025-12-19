package es.gob.ad.servicios.horizontales.trama.migracion.api.rest.edificio;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import es.gob.ad.servicios.horizontales.trama.migracion.service.edificio.EdificioMigracionService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class EdificioController implements EdificioApi {

    @Autowired
    private final EdificioMigracionService edificiosMigracionService;

	@SuppressWarnings("rawtypes")
	@Override
	public ResponseEntity migrarEdificios() {
		edificiosMigracionService.migrarEdificios();
		return ResponseEntity.ok().build();
	}
    
}