package es.gob.ad.servicios.horizontales.trama.migracion.api.rest.ambito;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import es.gob.ad.servicios.horizontales.trama.migracion.service.ambito.AmbitoMigracionService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class AmbitoController implements AmbitoApi {

    @Autowired
    private final AmbitoMigracionService ambitosMigracionService;

	@SuppressWarnings("rawtypes")
	@Override
	public ResponseEntity migrarAmbitos() {
		ambitosMigracionService.migrarAmbitos();
		return ResponseEntity.ok().build();
	}
    
}