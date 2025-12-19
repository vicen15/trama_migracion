package es.gob.ad.servicios.horizontales.trama.migracion.service.tipoPermisoIncidenciaAusenciaAmbito;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import es.gob.ad.servicios.horizontales.trama.common.domain.ausencia.ambito.tipo.TipoAusenciaAmbitoDTO;
import es.gob.ad.servicios.horizontales.trama.common.domain.incidencia.tipoIncidenciaAmbito.TipoIncidenciaAmbitoDTO;
import es.gob.ad.servicios.horizontales.trama.common.domain.permiso.ambito.tipo.TipoPermisoAmbitoDTO;
import es.gob.ad.servicios.horizontales.trama.common.entity.ausencia.tipo.TipoAusenciaEntity;
import es.gob.ad.servicios.horizontales.trama.common.entity.ausencia.tipo.ambito.TipoAusenciaAmbitoEntity;
import es.gob.ad.servicios.horizontales.trama.common.entity.incidencia.tipoIncidenciaAmbito.TipoIncidenciaAmbitoEntity;
import es.gob.ad.servicios.horizontales.trama.common.entity.permiso.tipo.ambito.TipoPermisoAmbitoEntity;
import es.gob.ad.servicios.horizontales.trama.common.mapper.ausencia.tipoAusenciaAmbito.TipoAusenciaAmbitoMapper;
import es.gob.ad.servicios.horizontales.trama.common.mapper.incidencia.tipoIncidenciaAmbito.TipoIncidenciaAmbitoMapper;
import es.gob.ad.servicios.horizontales.trama.common.mapper.permiso.tipoPermisoAmbito.TipoPermisoAmbitoMapper;
import es.gob.ad.servicios.horizontales.trama.common.persistance.ausencia.tipo.TipoAusenciaRepository;
import es.gob.ad.servicios.horizontales.trama.common.persistance.ausencia.tipo.ambito.TipoAusenciaAmbitoRepository;
import es.gob.ad.servicios.horizontales.trama.common.persistance.incidencia.tipo.TipoIncidenciaRepository;
import es.gob.ad.servicios.horizontales.trama.common.persistance.incidencia.tipoIncidenciaAmbito.TipoIncidenciaAmbitoRepository;
import es.gob.ad.servicios.horizontales.trama.common.persistance.permiso.ambito.tipo.TipoPermisoAmbitoRepository;
import es.gob.ad.servicios.horizontales.trama.common.persistance.permiso.tipo.TipoPermisoRepository;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoPermisoIncidenciaAusenciaAmbito.IncidenciaCompletaViejoTramaDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoPermisoIncidenciaAusenciaAmbito.ViejoTramaIncidenciasEfectivosDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoPermisoIncidenciaAusenciaAmbito.ViejoTramaPresIncidenciasDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.entity.MigracionRegistroEntity;
import es.gob.ad.servicios.horizontales.trama.migracion.mapper.tipoPermisoIncidenciaAusenciaAmbito.ViejoTramaPresIncidenciasMapper;
import es.gob.ad.servicios.horizontales.trama.migracion.service.DiccionarioMigracionTiposSolicitudesService;
import es.gob.ad.servicios.horizontales.trama.migracion.service.LogMigracionService;
import es.gob.ad.servicios.horizontales.trama.migracion.service.MigracionHelperService;
import es.gob.ad.servicios.horizontales.trama.migracion.service.TablasDestino;
import es.gob.ad.servicios.horizontales.trama.migracion.service.TablasOrigen;
import es.gob.ad.servicios.horizontales.trama.migracion.service.ViejoTramaReaderService;
import es.gob.ad.servicios.horizontales.trama.migracion.utils.Constants;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TipoPermisoIncidenciaAusenciaAmbitoMigracionService {
	
	@Autowired
	private ViejoTramaReaderService viejoTramaReaderService;
	
	@Autowired
	private TipoPermisoAmbitoRepository tipoPermisoAmbitoRepository;
	
	@Autowired
	private TipoPermisoRepository tipoPermisoRepository;
	
	@Autowired
	private TipoAusenciaRepository tipoAusenciaRepository;

	@Autowired
	private TipoIncidenciaRepository tipoIncidenciaRepository;	
	
	@Autowired
    private TipoAusenciaAmbitoRepository tipoAusenciaAmbitoRepository;
	
	@Autowired
    private TipoIncidenciaAmbitoRepository tipoIncidenciaAmbitoRepository;

	@Autowired
    private TipoPermisoAmbitoMapper tipoPermisoAmbitoMapper;
	
	@Autowired
    private TipoAusenciaAmbitoMapper tipoAusenciaAmbitoMapper;
	
	@Autowired
    private TipoIncidenciaAmbitoMapper tipoIncidenciaAmbitoMapper;
	
	@Autowired
    private LogMigracionService logMigracionService;
    
	@Autowired
	private DiccionarioMigracionTiposSolicitudesService diccionarioMigracionTiposSolicitudesService;
    
	@Autowired
	private MigracionHelperService migracionHelperService;
	
	@Autowired
    private ViejoTramaPresIncidenciasMapper viejoTramaPresIncidenciasMapper;
	
	private List<ViejoTramaPresIncidenciasDTO> excluirPorVinculoConIdsAmbitosNoMigrados(List<ViejoTramaPresIncidenciasDTO> viejoTramaPresIncidenciasDTOList) {
		
		List<String> idsAmbitosNoMigrados = migracionHelperService.recuperarIdsNoMigrados(TablasOrigen.AMBITOS.getValor());
		
		List<ViejoTramaPresIncidenciasDTO> excluidosPorVinculoConIdsAmbitosNoMigrados = viejoTramaPresIncidenciasDTOList.stream()
				.filter(dto -> idsAmbitosNoMigrados.contains(String.valueOf(dto.getIdAmbito()))
						|| String.valueOf(dto.getIdAmbito()).equals(Constants.idCodigoAmbitoNoExistente))
				.collect(Collectors.toList());
		
        excluidosPorVinculoConIdsAmbitosNoMigrados.forEach(viejoTramaPresIncidenciasDTO -> {
            String mensaje;
            if (idsAmbitosNoMigrados.contains(String.valueOf(viejoTramaPresIncidenciasDTO.getIdAmbito()))) {
                mensaje = String.format(
                		"registro de %s con id: %s y descripcion '%s' excluido por estar vinculado al ambito con id en viejo trama: %s que no fue migrado",
                		TablasOrigen.PRES_INCIDENCIAS.getValor(),
                        viejoTramaPresIncidenciasDTO.getIdCodigoViejotrama(),
                        viejoTramaPresIncidenciasDTO.getDescripcion(),
                        viejoTramaPresIncidenciasDTO.getIdAmbito()
                );
            } else {
                mensaje = String.format(
                		"registro de %s con id: %s y descripcion '%s' excluido por estar vinculado al ambito con id en viejo trama: %s que no existe",
                		TablasOrigen.PRES_INCIDENCIAS.getValor(),
                        viejoTramaPresIncidenciasDTO.getIdCodigoViejotrama(),
                        viejoTramaPresIncidenciasDTO.getDescripcion(),
                        viejoTramaPresIncidenciasDTO.getIdAmbito()
                );
            }
            MigracionRegistroEntity migracionRegistroEntity = MigracionRegistroEntity.builder()
                    .tablaOrigen(TablasOrigen.PRES_INCIDENCIAS.getValor())
                    .idCodigoOrigen(String.valueOf(viejoTramaPresIncidenciasDTO.getIdCodigoViejotrama()))
                    .tablaDestino("NO DETERMINADA")
                    .estado("KO")
                    .fechaHora(LocalDateTime.now())
                    .mensaje(mensaje)
                    .build();
            log.info(mensaje);
            logMigracionService.registrar(migracionRegistroEntity);
        });		
		
		return viejoTramaPresIncidenciasDTOList = viejoTramaPresIncidenciasDTOList
				.parallelStream()
				.filter(ViejoTramaPresIncidenciasDTO -> !excluidosPorVinculoConIdsAmbitosNoMigrados
						.contains(ViejoTramaPresIncidenciasDTO))
				.collect(Collectors.toList());
	}		
    
	private List<ViejoTramaPresIncidenciasDTO> excluirPorVinculoConIdsTipoSolicitudNoMigrados(List<ViejoTramaPresIncidenciasDTO> viejoTramaPresIncidenciasDTOList) {
		
		List<String> idsTiposSolicitudNoMigrados = migracionHelperService.recuperarIdsNoMigrados(TablasOrigen.LISTA_INCIDENCIAS.getValor());
		
		List<ViejoTramaPresIncidenciasDTO> excluidosPorVinculoConIdsTipoSolicitudNoMigrados = viejoTramaPresIncidenciasDTOList.stream()
				.filter(dto -> idsTiposSolicitudNoMigrados.contains(String.valueOf(dto.getCodIncidencia())))
				.collect(Collectors.toList());
		
		excluidosPorVinculoConIdsTipoSolicitudNoMigrados.forEach(viejoTramaPresIncidenciasDTO -> {
            String mensaje = String.format(
					"registro de %s con id: %s y descripcion '%s' excluido por estar vinculado al tipo de solicitud con id en viejo trama: %s que no fue migrado",
					TablasOrigen.PRES_INCIDENCIAS.getValor(), viejoTramaPresIncidenciasDTO.getIdCodigoViejotrama(),
					viejoTramaPresIncidenciasDTO.getDescripcion(), viejoTramaPresIncidenciasDTO.getCodIncidencia());
            
            MigracionRegistroEntity migracionRegistroEntity = MigracionRegistroEntity.builder()
                    .tablaOrigen(TablasOrigen.PRES_INCIDENCIAS.getValor())
                    .idCodigoOrigen(String.valueOf(viejoTramaPresIncidenciasDTO.getIdCodigoViejotrama()))
                    .tablaDestino("NO DETERMINADA")
                    .estado("KO")
                    .fechaHora(LocalDateTime.now())
                    .mensaje(mensaje)
                    .build();
            log.info(mensaje);
            logMigracionService.registrar(migracionRegistroEntity);
        });		
		
		return viejoTramaPresIncidenciasDTOList = viejoTramaPresIncidenciasDTOList
				.parallelStream()
				.filter(ViejoTramaPresIncidenciasDTO -> !excluidosPorVinculoConIdsTipoSolicitudNoMigrados
						.contains(ViejoTramaPresIncidenciasDTO))
				.collect(Collectors.toList());
	}	
	
	
	public Map<String, IncidenciaCompletaViejoTramaDTO> cargarIncidenciasCompletas() {

		List<ViejoTramaPresIncidenciasDTO> viejoTramaPresIncidenciasDTOList = viejoTramaReaderService.leerPresIncidencias();
		viejoTramaPresIncidenciasDTOList = excluirPorVinculoConIdsAmbitosNoMigrados(viejoTramaPresIncidenciasDTOList);
		viejoTramaPresIncidenciasDTOList = excluirPorVinculoConIdsTipoSolicitudNoMigrados(viejoTramaPresIncidenciasDTOList);

		List<ViejoTramaIncidenciasEfectivosDTO> viejoTramaIncidenciasEfectivosDTO = viejoTramaReaderService.leerIncidenciasEfectivos();

		// Indexación por clave compuesta
		Map<String, ViejoTramaIncidenciasEfectivosDTO> efectPorClave = viejoTramaIncidenciasEfectivosDTO.stream()
				.collect(Collectors.toMap(ef -> ef.getIdAmbito() + "_" + ef.getCodIncidencia(), ef -> ef));

		Map<String, IncidenciaCompletaViejoTramaDTO> result = new HashMap<>();

		for (ViejoTramaPresIncidenciasDTO viejoTramaPresIncidenciasDTO : viejoTramaPresIncidenciasDTOList) {

			String key = viejoTramaPresIncidenciasDTO.getIdAmbito() + "_"
					+ viejoTramaPresIncidenciasDTO.getCodIncidencia();

			result.put(key, new IncidenciaCompletaViejoTramaDTO(viejoTramaPresIncidenciasDTO, efectPorClave.get(key)));
		}

		return result;
	}
	
	
    public void migrarTiposSolicitudesAmbitos() {
    	
    	// 1) Leer PRES_INCIDENCIAS
        List<ViejoTramaPresIncidenciasDTO> viejoTramaPresIncidenciasDTOList = viejoTramaReaderService.leerPresIncidencias();
        if (viejoTramaPresIncidenciasDTOList == null || viejoTramaPresIncidenciasDTOList.isEmpty()) {
            log.info("No hay registros en {} para migrar.", TablasOrigen.PRES_INCIDENCIAS);
            return;
        }    	
    	
        log.info("Numero de registros en {} leídos: {}", TablasOrigen.PRES_INCIDENCIAS, viejoTramaPresIncidenciasDTOList.size());
        
		// 2) Excluir por ámbitos no migrados (registro KO en MIGRACION_REGISTRO)
		viejoTramaPresIncidenciasDTOList = excluirPorVinculoConIdsAmbitosNoMigrados(viejoTramaPresIncidenciasDTOList);
		log.info("Numero de registros en {} tras excluir ambitos no migrados: {}", TablasOrigen.PRES_INCIDENCIAS, viejoTramaPresIncidenciasDTOList.size());
		
		// 3) Excluir por tipo de solicitud(permiso ausencia, ambito) no migrados (registro KO en MIGRACION_REGISTRO)
		viejoTramaPresIncidenciasDTOList = excluirPorVinculoConIdsTipoSolicitudNoMigrados(viejoTramaPresIncidenciasDTOList);
		log.info("Numero de registros en {} tras excluir tipos de solicitud no migrados: {}", TablasOrigen.PRES_INCIDENCIAS, viejoTramaPresIncidenciasDTOList.size());

		Map<String, ViejoTramaIncidenciasEfectivosDTO> lookupEfectivos = cargarLookupIncidenciasEfectivos();
		
        List<TipoPermisoAmbitoEntity> TiposPermisosAmbitoGuardados = new ArrayList<TipoPermisoAmbitoEntity>();
        List<TipoIncidenciaAmbitoEntity> TiposIncidenciasAmbitoGuardadas = new ArrayList<TipoIncidenciaAmbitoEntity>();
        List<TipoAusenciaAmbitoEntity> TiposAusenciasAmbitoGuardadas = new ArrayList<TipoAusenciaAmbitoEntity>();

        for (ViejoTramaPresIncidenciasDTO viejoTramaPresIncidenciasDTO: viejoTramaPresIncidenciasDTOList){
            MigracionRegistroEntity logEntity = MigracionRegistroEntity.builder()
                    .tablaOrigen(TablasOrigen.PRES_INCIDENCIAS.getValor())
                    .idCodigoOrigen(viejoTramaPresIncidenciasDTO.getCodIncidencia() + "-" + viejoTramaPresIncidenciasDTO.getIdAmbito())
                    .fechaHora(LocalDateTime.now())
                    .estado("OK")
                    .build();
            
            String tipo = null;
            
            try {

            	tipo = diccionarioMigracionTiposSolicitudesService.getTipoSolicitud(viejoTramaPresIncidenciasDTO.getCodIncidencia());

                //Recuperamos del log de migracion el id del ambito en nuevo trama para el id de ambito en viejo trama
                //ya que los ambitos se han debido de migrar con anterioridad.                    	
				String idAmbitoNuevoTrama = logMigracionService
						.recuperarEquivalenciaEntreIdAmbitoViejoTramaEIdAmbitoNuevoTrama(
								viejoTramaPresIncidenciasDTO.getIdAmbito() + "");

                //Recuperamos del log de migracion el id del tipo de permiso en nuevo trama para el codigo de permiso en viejo trama
                //ya que los tipos de permisos se han debido de migrar con anterioridad.
				String idTipoNuevoTrama = logMigracionService
						.recuperarEquivalenciaEntreCodigoIncidenciaViejoTramaEIdTipoSolicitudNuevoTrama(
								viejoTramaPresIncidenciasDTO.getCodIncidencia());
				
				// Buscar información de INCIDENCIAS_EFECTIVOS por (idAmbito y codIncidencia)
                String key = viejoTramaPresIncidenciasDTO.getIdAmbito() + "|" + viejoTramaPresIncidenciasDTO.getCodIncidencia();
                ViejoTramaIncidenciasEfectivosDTO viejoTramaIncidenciasEfectivosDTO = lookupEfectivos.get(key);				

                switch (tipo) {

                    case "P": {
                    	TipoPermisoAmbitoDTO tipoPermisoAmbitoDTO = viejoTramaPresIncidenciasMapper.fromViejoTramaDomainToNuevoTramaDomainPermiso(viejoTramaPresIncidenciasDTO);
                        tipoPermisoAmbitoDTO.setIdAmbito(idAmbitoNuevoTrama);
        				tipoPermisoAmbitoDTO.setIdTipoPermiso(Long.valueOf(idTipoNuevoTrama));
        				tipoPermisoAmbitoDTO.setIdColumnaAbsentismo(viejoTramaPresIncidenciasDTO.getIdColumnaAbsentismo());
        				logEntity.setTablaDestino(TablasDestino.TIPO_PERMISO_AMBITO.getValor());
                        if (!existeEfectivos(viejoTramaIncidenciasEfectivosDTO, viejoTramaPresIncidenciasDTO, logEntity)) {
                        	tipoPermisoAmbitoDTO.setValidarAutorizarActivo(true);
                        	tipoPermisoAmbitoDTO.setGestorPersonalActivo(true);
                        	tipoPermisoAmbitoDTO.setAprobarEnAmbitoPadre(false);
                        }else {
                        	tipoPermisoAmbitoDTO.setValidarAutorizarActivo(viejoTramaIncidenciasEfectivosDTO.getLgValidacion() != null && viejoTramaIncidenciasEfectivosDTO.getLgValidacion() == 1);
                        	tipoPermisoAmbitoDTO.setGestorPersonalActivo(viejoTramaIncidenciasEfectivosDTO.getLgEfectivos() != null && viejoTramaIncidenciasEfectivosDTO.getLgEfectivos() == 1);
                        	tipoPermisoAmbitoDTO.setAprobarEnAmbitoPadre(viejoTramaIncidenciasEfectivosDTO.getLgAmbitoPadre() != null && viejoTramaIncidenciasEfectivosDTO.getLgAmbitoPadre() == 1);                        	
                        }
                        
                        
                        TipoPermisoAmbitoEntity tipoPermisoAmbitoEntity = tipoPermisoAmbitoMapper.toEntity(tipoPermisoAmbitoDTO);
                        tipoPermisoAmbitoRepository.save(tipoPermisoAmbitoEntity);
                        TiposPermisosAmbitoGuardados.add(tipoPermisoAmbitoEntity);
                        logEntity.setIdDestino(String.valueOf(tipoPermisoAmbitoEntity.getId()));
                        logMigracionService.registrar(logEntity);
                        break;
                    }

                    case "I": {
                    	TipoIncidenciaAmbitoDTO tipoIncidenciaAmbitoDTO = viejoTramaPresIncidenciasMapper.fromViejoTramaDomainToNuevoTramaDomainIncidencia(viejoTramaPresIncidenciasDTO);
                        tipoIncidenciaAmbitoDTO.setIdAmbito(idAmbitoNuevoTrama);
                        tipoIncidenciaAmbitoDTO.setIdTipoIncidencia(Long.valueOf(idTipoNuevoTrama));
                        logEntity.setTablaDestino(TablasDestino.TIPO_INCIDENCIA_AMBITO.getValor());
                        if (!existeEfectivos(viejoTramaIncidenciasEfectivosDTO, viejoTramaPresIncidenciasDTO, logEntity)) {
                        	tipoIncidenciaAmbitoDTO.setValidarAutorizarActivo(true);
                        	tipoIncidenciaAmbitoDTO.setGestorPersonalActivo(true);
                        	tipoIncidenciaAmbitoDTO.setAprobarEnAmbitoPadre(false);
                        }else {
                        	tipoIncidenciaAmbitoDTO.setValidarAutorizarActivo(viejoTramaIncidenciasEfectivosDTO.getLgValidacion() != null && viejoTramaIncidenciasEfectivosDTO.getLgValidacion() == 1);
                        	tipoIncidenciaAmbitoDTO.setGestorPersonalActivo(viejoTramaIncidenciasEfectivosDTO.getLgEfectivos() != null && viejoTramaIncidenciasEfectivosDTO.getLgEfectivos() == 1);
                        	tipoIncidenciaAmbitoDTO.setAprobarEnAmbitoPadre(viejoTramaIncidenciasEfectivosDTO.getLgAmbitoPadre() != null && viejoTramaIncidenciasEfectivosDTO.getLgAmbitoPadre() == 1);
                        }
                        TipoIncidenciaAmbitoEntity tipoIncidenciaAmbitoEntity = tipoIncidenciaAmbitoMapper.toEntity(tipoIncidenciaAmbitoDTO);
                        tipoIncidenciaAmbitoRepository.save(tipoIncidenciaAmbitoEntity);
                        TiposIncidenciasAmbitoGuardadas.add(tipoIncidenciaAmbitoEntity);
                        logEntity.setIdDestino(String.valueOf(tipoIncidenciaAmbitoEntity.getId()));
                        logMigracionService.registrar(logEntity);
                        break;
                    }

                    case "A": {
                    	TipoAusenciaAmbitoDTO tipoAusenciaAmbitoDTO = viejoTramaPresIncidenciasMapper.fromViejoTramaDomainToNuevoTramaDomainAusencia(viejoTramaPresIncidenciasDTO);
                        tipoAusenciaAmbitoDTO.setIdAmbito(idAmbitoNuevoTrama);
                        tipoAusenciaAmbitoDTO.setIdTipoAusencia(Long.valueOf(idTipoNuevoTrama));
                        tipoAusenciaAmbitoDTO.setIdColumnaAbsentismo(viejoTramaPresIncidenciasDTO.getIdColumnaAbsentismo());
                        TipoAusenciaEntity tipoAusenciaEntity = tipoAusenciaRepository.findById(Long.valueOf(idTipoNuevoTrama))
        						.orElseThrow(() -> new EntityNotFoundException(
        						"no se encontro registro para id: ".concat(idTipoNuevoTrama)
        								.concat(" en TABLA_ORIGEN: ").concat(TablasDestino.TIPO_AUSENCIA.getValor())));
        				tipoAusenciaAmbitoDTO.setComprobarPlazo(tipoAusenciaEntity.getComprobarPlazo());
        				logEntity.setTablaDestino(TablasDestino.TIPO_AUSENCIA_AMBITO.getValor());
        				if (!existeEfectivos(viejoTramaIncidenciasEfectivosDTO, viejoTramaPresIncidenciasDTO, logEntity)) {
        					tipoAusenciaAmbitoDTO.setValidarAutorizarActivo(true);
                        	tipoAusenciaAmbitoDTO.setGestorPersonalActivo(true);
                        	tipoAusenciaAmbitoDTO.setAprobarEnAmbitoPadre(false);
                        }else {
                        	tipoAusenciaAmbitoDTO.setValidarAutorizarActivo(viejoTramaIncidenciasEfectivosDTO.getLgValidacion() != null && viejoTramaIncidenciasEfectivosDTO.getLgValidacion() == 1);
                        	tipoAusenciaAmbitoDTO.setGestorPersonalActivo(viejoTramaIncidenciasEfectivosDTO.getLgEfectivos() != null && viejoTramaIncidenciasEfectivosDTO.getLgEfectivos() == 1);
                        	tipoAusenciaAmbitoDTO.setAprobarEnAmbitoPadre(viejoTramaIncidenciasEfectivosDTO.getLgAmbitoPadre() != null && viejoTramaIncidenciasEfectivosDTO.getLgAmbitoPadre() == 1);                        	
                        }
                        TipoAusenciaAmbitoEntity tipoAusenciaAmbitoEntity = tipoAusenciaAmbitoMapper.toEntity(tipoAusenciaAmbitoDTO);
                        tipoAusenciaAmbitoRepository.save(tipoAusenciaAmbitoEntity);
                        TiposAusenciasAmbitoGuardadas.add(tipoAusenciaAmbitoEntity);
                        logEntity.setIdDestino(String.valueOf(tipoAusenciaAmbitoEntity.getId()));
                        logMigracionService.registrar(logEntity);
                        break;
                    }
                }

            } catch (Exception e) {
                if (StringUtils.isBlank(tipo)) {
                	logEntity.setTablaDestino("NO SE PUDO DETERMINAR");
                }else {
                    switch (tipo) {
	                    case "P": {
	                    	logEntity.setTablaDestino(TablasDestino.TIPO_PERMISO.getValor());
	                    	 break;
	                    }
	                    case "I": {
	                    	logEntity.setTablaDestino(TablasDestino.TIPO_INCIDENCIA.getValor());
	                   	 break;
	                   }       
	                    case "A": {
	                    	logEntity.setTablaDestino(TablasDestino.TIPO_AUSENCIA.getValor());
	                     break;
	                   }                    
                    }
                }
                logEntity.setEstado("KO");
                logEntity.setMensaje(StringUtils.truncate(e.getMessage(), 1000));
                log.error("Error migrando {} con id viejo trama {}. Excepcion: {}",
                		TablasOrigen.PRES_INCIDENCIAS.getValor(), viejoTramaPresIncidenciasDTO.getIdCodigoViejotrama(), e.getMessage());
                logMigracionService.registrar(logEntity);
        	}
    	};
        
        log.info("ids en nuevo trama de tipos de permisos ambito migrados. {},",
        		TiposPermisosAmbitoGuardados.stream().map(TipoPermisoAmbitoEntity -> TipoPermisoAmbitoEntity.getId()).collect(Collectors.toList()));
        log.info("ids en nuevo trama de tipos de incidencias ambito migradas. {},",
        		TiposIncidenciasAmbitoGuardadas.stream().map(TipoIncidenciaAmbitoEntity -> TipoIncidenciaAmbitoEntity.getId()).collect(Collectors.toList()));        
        log.info("ids en nuevo trama de tipos de ausencias ambito migradas. {},",
        		TiposAusenciasAmbitoGuardadas.stream().map(TipoAusenciasAmbitoEntity -> TipoAusenciasAmbitoEntity.getId()).collect(Collectors.toList()));        
        
        log.info("Migración Tipos solicitudes completadas. Total: {}, OK: {}, KO: {}",
        		viejoTramaPresIncidenciasDTOList.size(),
        		TiposPermisosAmbitoGuardados.size() + TiposIncidenciasAmbitoGuardadas.size() + TiposAusenciasAmbitoGuardadas.size(),
        		viejoTramaPresIncidenciasDTOList.size() - (TiposPermisosAmbitoGuardados.size() + TiposIncidenciasAmbitoGuardadas.size() + TiposAusenciasAmbitoGuardadas.size()));
    }
    
     /**
     * Carga INCIDENCIAS_EFECTIVOS desde viejo trama y construye un map key => DTO donde
     * key = idAmbito + '|' + codIncidencia.
     */
    private Map<String, ViejoTramaIncidenciasEfectivosDTO> cargarLookupIncidenciasEfectivos() {
        List<ViejoTramaIncidenciasEfectivosDTO> list = viejoTramaReaderService.leerIncidenciasEfectivos();
        if (list == null) return Collections.emptyMap();
        return list.stream()
                .collect(Collectors.toMap(
                        e -> String.valueOf(e.getIdAmbito()) + "|" + e.getCodIncidencia(),
                        e -> e,
                        (e1, e2) -> e1 //Para evitar excepcion (Si existen duplicados que no deberia de pasar), se queda con la primera ocurrencia  
                ));
    }    
    
	private boolean existeEfectivos(ViejoTramaIncidenciasEfectivosDTO viejoTramaIncidenciasEfectivosDTO,
			ViejoTramaPresIncidenciasDTO viejoTramaPresIncidenciasDTO, MigracionRegistroEntity logEntity) {

		if (viejoTramaIncidenciasEfectivosDTO == null) {
			String mensaje = String.format(
					"Migrando %s con id viejo trama %s. No se encontro equivalencia en la tabla %s para id ambito: %s y codigo incidencia: %s, Se setean valores por defecto: ACTIVO_GESTOR_PERSONAL:TRUE, ACTIVO_VALIDAR_AUTORIZAR:TRUE, APROBAR_EN_AMBITO_PADRE:FALSE",
					TablasOrigen.PRES_INCIDENCIAS.getValor(), viejoTramaPresIncidenciasDTO.getIdCodigoViejotrama(),
					TablasOrigen.INCIDENCIAS_EFECTIVOS.getValor(), viejoTramaPresIncidenciasDTO.getIdAmbito(),
					viejoTramaPresIncidenciasDTO.getCodIncidencia());
			log.info(mensaje);
			logEntity.setMensaje(StringUtils.truncate(mensaje, 1000));
			return false;
		}
		return true;
	}
    
}
