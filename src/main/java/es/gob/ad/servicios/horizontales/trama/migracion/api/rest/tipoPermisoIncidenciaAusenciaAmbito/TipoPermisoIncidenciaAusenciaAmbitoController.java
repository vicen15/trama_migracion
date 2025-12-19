package es.gob.ad.servicios.horizontales.trama.migracion.api.rest.tipoPermisoIncidenciaAusenciaAmbito;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import es.gob.ad.servicios.horizontales.trama.migracion.service.tipoPermisoIncidenciaAusenciaAmbito.TipoPermisoIncidenciaAusenciaAmbitoMigracionService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class TipoPermisoIncidenciaAusenciaAmbitoController implements TipoPermisoIncidenciaAusenciaAmbitoApi {

    @Autowired
    private final TipoPermisoIncidenciaAusenciaAmbitoMigracionService tipoPermisoIncidenciaAusenciaAmbitoMigracionService;

	@SuppressWarnings("rawtypes")
	@Override
	public ResponseEntity migrarTiposDeSolicitudesAmbito() {
		tipoPermisoIncidenciaAusenciaAmbitoMigracionService.migrarTiposSolicitudesAmbitos();
		return ResponseEntity.ok().build();
	}
    
}