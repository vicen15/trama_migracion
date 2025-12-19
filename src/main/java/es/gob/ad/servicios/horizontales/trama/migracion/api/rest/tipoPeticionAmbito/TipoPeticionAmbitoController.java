package es.gob.ad.servicios.horizontales.trama.migracion.api.rest.tipoPeticionAmbito;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import es.gob.ad.servicios.horizontales.trama.migracion.service.tipoPeticionAmbito.TipoPeticionAmbitoMigracionService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class TipoPeticionAmbitoController implements TipoPeticionAmbitoApi {

    @Autowired
    private final TipoPeticionAmbitoMigracionService tipoPeticionAmbitoMigracionService;

	@SuppressWarnings("rawtypes")
	@Override
	public ResponseEntity migrarTiposDePeticionesAmbito() {
		tipoPeticionAmbitoMigracionService.migrarTiposDePeticionPorAmbito();
		return ResponseEntity.ok().build();
	}
    
}