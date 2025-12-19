package es.gob.ad.servicios.horizontales.trama.migracion.api.rest.calendarioFestivo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import es.gob.ad.servicios.horizontales.trama.migracion.service.calendarioFestivo.CalendarioFestivoMigracionService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class CalendarioFestivoController implements CalendarioFestivoApi {

    @Autowired
    private final CalendarioFestivoMigracionService calendariosFestivosMigracionService;

	@SuppressWarnings("rawtypes")
	@Override
	public ResponseEntity migrarCalendarioFestivos() {
		calendariosFestivosMigracionService.migrarCalendariosFestivos();
		return ResponseEntity.ok().build();
	}
    
}