package es.gob.ad.servicios.horizontales.trama.migracion.api.rest.tipoPermisoIncidenciaAusencia;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import es.gob.ad.servicios.horizontales.trama.migracion.service.tipoPermisoIncidenciaAusencia.TipoPermisoIncidenciaAusenciaMigracionService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class TipoPermisoIncidenciaAusenciaController implements TipoPermisoIncidenciaAusenciaApi {

    @Autowired
    private final TipoPermisoIncidenciaAusenciaMigracionService tipoPermisoIncidenciaAusenciaMigracionService;

	@SuppressWarnings("rawtypes")
	@Override
	public ResponseEntity migrarTiposDeSolicitudes() {
		tipoPermisoIncidenciaAusenciaMigracionService.migrarTiposSolicitudes();
		return ResponseEntity.ok().build();
	}
    
}