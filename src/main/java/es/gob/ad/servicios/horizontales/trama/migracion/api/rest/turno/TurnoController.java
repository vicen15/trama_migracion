package es.gob.ad.servicios.horizontales.trama.migracion.api.rest.turno;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import es.gob.ad.servicios.horizontales.trama.migracion.service.turno.TurnoMigracionService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class TurnoController implements TurnoApi {

    @Autowired
    private final TurnoMigracionService turnoMigracionService;

	@SuppressWarnings("rawtypes")
	@Override
	public ResponseEntity migrarTurno() {
		turnoMigracionService.migrarTurno();
		return ResponseEntity.ok().build();
	}
    
}