package es.gob.ad.servicios.horizontales.trama.migracion.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import es.gob.ad.servicios.horizontales.trama.migracion.entity.MigracionDiccTiposSolicitudes;
import es.gob.ad.servicios.horizontales.trama.migracion.persistence.MigracionDiccTiposSolicitudesRepository;
import jakarta.persistence.EntityNotFoundException;

@Service
public class DiccionarioMigracionTiposSolicitudesService {

	@Autowired
    private MigracionDiccTiposSolicitudesRepository migracionDiccTiposSolicitudesRepository;
	
	public String getTipoSolicitud(String codigo) throws Exception {
		return migracionDiccTiposSolicitudesRepository.findById(codigo).map(MigracionDiccTiposSolicitudes::getTipo)
				.orElseThrow(() -> new EntityNotFoundException("Tipo de solicitud no encontrado en MIGRACION_DICC_TIPOS_SOLICITUDES para codigo: " + codigo));
	}

	
}
