package es.gob.ad.servicios.horizontales.trama.migracion.api.rest.tipoHora;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import es.gob.ad.servicios.horizontales.trama.migracion.service.tipoHora.TipoHoraMigracionService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class TipoHoraController implements TipoHoraApi {

    @Autowired
    private final TipoHoraMigracionService tipoHoraMigracionService;

	@SuppressWarnings("rawtypes")
	@Override
	public ResponseEntity migrarTipoHora() {
		tipoHoraMigracionService.migrarTipoHora();
		return ResponseEntity.ok().build();
	}
    
}