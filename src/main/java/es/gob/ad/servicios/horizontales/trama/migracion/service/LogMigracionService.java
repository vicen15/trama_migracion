package es.gob.ad.servicios.horizontales.trama.migracion.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import es.gob.ad.servicios.horizontales.trama.migracion.entity.MigracionRegistroEntity;
import es.gob.ad.servicios.horizontales.trama.migracion.persistence.MigracionRegistroRepository;
import es.gob.ad.servicios.horizontales.trama.migracion.utils.Constants;
import jakarta.persistence.EntityNotFoundException;

@Service
public class LogMigracionService {

	@Autowired
    private MigracionRegistroRepository migracionRegistroRepository;
	
	
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrar(MigracionRegistroEntity migracionRegistroEntity) {
    	migracionRegistroRepository.save(migracionRegistroEntity);
    }
    
    public Map<String, String> recuperarEquivalencias(String tablaOrigen) {
    	return  migracionRegistroRepository.findByEstadoAndTablaOrigen(Constants.OK, tablaOrigen)
    	        .stream()
    	        .collect(Collectors.toMap(
    	            MigracionRegistroEntity::getIdCodigoOrigen,
    	            MigracionRegistroEntity::getIdDestino
    	        ));  
    }
    
    
    public String recuperarEquivalenciaEntreCodigoIncidenciaViejoTramaEIdTipoSolicitudNuevoTrama(String CodigoIncidenciaViejoTrama) {
		return recuperarEquivalenciaEntreIds(CodigoIncidenciaViejoTrama, TablasOrigen.LISTA_INCIDENCIAS.getValor());
    }
    
    public String recuperarEquivalenciaEntreIdAmbitoViejoTramaEIdAmbitoNuevoTrama(String idAmbitoViejoTrama) {
		return recuperarEquivalenciaEntreIds(idAmbitoViejoTrama, TablasOrigen.AMBITOS.getValor());
    }
    
    public String recuperarEquivalenciaEntreIdCalendarioFestivoViejoTramaEIdCalendarioFestivoNuevoTrama(String idCalendarioFestivoViejoTrama) {
    	return recuperarEquivalenciaEntreIds(idCalendarioFestivoViejoTrama, TablasOrigen.PRES_CALENEDIFICIO.getValor());
    }    
    
    public String recuperarEquivalenciaEntreIdUnidadViejoTramaEIdUnidadNuevoTrama(String idUnidadViejoTrama) {
		return recuperarEquivalenciaEntreIds(idUnidadViejoTrama, TablasOrigen.PRES_UNIDADES.getValor());
    }
    
    public String recuperarEquivalenciaEntreIdPresTipoHorasViejoTramaEIdTipoHoraNuevoTrama(String idTipoHoraViejoTrama) {
		return recuperarEquivalenciaEntreIds(idTipoHoraViejoTrama, TablasOrigen.PRES_TIPO_HORAS.getValor());
    }
    
    public String recuperarEquivalenciaEntreIdPresTurnosViejoTramaEIdTurnoNuevoTrama(String idTurnoViejoTrama) {
		return recuperarEquivalenciaEntreIds(idTurnoViejoTrama, TablasOrigen.PRES_TURNOS.getValor());
    }
    
    public String recuperarEquivalenciaEntreCodigoUnidadViejoTramaEIdUnidadNuevoTrama(String codigoUnidadViejoTrama) {
		return recuperarEquivalenciaEntreIds(codigoUnidadViejoTrama, TablasOrigen.PRES_UNIDADES.getValor());
    }    
    
    private String recuperarEquivalenciaEntreIds(String idCodigoViejotrama, String tablaOrigen) {
    	MigracionRegistroEntity migracionRegistroEntity = migracionRegistroRepository
				.findByIdCodigoOrigenAndTablaOrigen(idCodigoViejotrama, tablaOrigen)
				.orElseThrow(() -> new EntityNotFoundException(
						"No se encontró equivalencia en la tabla de REGISTRO_MIGRACION para ID_CODIGO_ORIGEN: "
								.concat(idCodigoViejotrama).concat(" y TABLA_ORIGEN: ").concat(tablaOrigen)));
    	return migracionRegistroEntity.getIdDestino();
    }
    
    public List<MigracionRegistroEntity> recuperarMigracionPorEstadoYOrigen(String estado, String tablaOrigen) {
    	return migracionRegistroRepository.findByEstadoAndTablaOrigen(estado, tablaOrigen);
    }
    
    public MigracionRegistroEntity recuperarPorIdCodigoDestinoYTablaOrigen(String idNuevoTrama, String tablaOrigen) {
    	return migracionRegistroRepository.findByIdDestinoAndTablaOrigen(idNuevoTrama, tablaOrigen).orElseThrow(() -> new EntityNotFoundException(
				"No se encontró resitro en la tabla de REGISTRO_MIGRACION para ID_DESTINO: "
				.concat(idNuevoTrama).concat(" y TABLA_ORIGEN: ").concat(tablaOrigen)));
    }
    
    public MigracionRegistroEntity recuperarPorIdCodigoOrigenInAndTablaOrigenAndTablaDestino(String idCodigoViejoTrama, String tablaOrigen, String tablaDestino) {
    	
    	return migracionRegistroRepository.findByIdCodigoOrigenAndTablaOrigenAndTablaDestino(idCodigoViejoTrama, tablaOrigen, tablaDestino).orElseThrow(() -> new EntityNotFoundException(
				"No se encontró resitro en la tabla de REGISTRO_MIGRACION para ID_ORIGEN: "
				.concat(idCodigoViejoTrama).concat(" ,TABLA_ORIGEN: ").concat(tablaOrigen).concat(" y TABLA_destino: ").concat(tablaDestino)));
    }
    
    public Optional<MigracionRegistroEntity> recuperarPorIdCodigoOrigenInAndTablaOrigenAndTablaDestinoAndEstado(List<String> idCodigoViejoTramaList, String tablaOrigen, String tablaDestino, String estado) {
    	return migracionRegistroRepository.findFirstByTablaOrigenAndIdCodigoOrigenInAndTablaDestinoAndEstado(tablaOrigen, idCodigoViejoTramaList, tablaDestino, estado);
    }    
    
    
    
    
}