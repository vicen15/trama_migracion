package es.gob.ad.servicios.horizontales.trama.migracion.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import es.gob.ad.servicios.horizontales.trama.migracion.entity.MigracionDiccTiposPeticiones;
import es.gob.ad.servicios.horizontales.trama.migracion.persistence.MigracionDiccTiposPeticionesRepository;

@Service
public class DiccionarioMigracionTiposPeticionesService {
	@Autowired
    private MigracionDiccTiposPeticionesRepository migracionDiccTiposPeticionesRepository;
	
	public Long recuperarEquivalenciaEntreCodigoTipoPeticionViejoTramaYCodigoTipoPeticionNuevoTrama(Long codigoViejoTrama) throws Exception {
	    return migracionDiccTiposPeticionesRepository.findById(codigoViejoTrama)
	            .map(MigracionDiccTiposPeticiones::getIdNuevoTrama)
	            .orElseThrow(() ->
				new Exception("No existe equivalencia en MIGRACION_DICC_TIPO_PETICION para codigo viejo trama: "
						.concat(String.valueOf(codigoViejoTrama)))
	            );
	}
	
}
