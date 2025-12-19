package es.gob.ad.servicios.horizontales.trama.migracion.service.unidad;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import es.gob.ad.servicios.horizontales.trama.common.domain.unidad.UnidadDTO;
import es.gob.ad.servicios.horizontales.trama.common.entity.unidad.UnidadEntity;
import es.gob.ad.servicios.horizontales.trama.common.exception.ItemNotFoundException;
import es.gob.ad.servicios.horizontales.trama.common.mapper.unidad.UnidadMapper;
import es.gob.ad.servicios.horizontales.trama.common.persistance.ambito.AmbitoRepository;
import es.gob.ad.servicios.horizontales.trama.common.persistance.unidad.UnidadRepository;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.unidad.ViejoTramaUnidadDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.entity.MigracionRegistroEntity;
import es.gob.ad.servicios.horizontales.trama.migracion.mapper.unidad.ViejoTramaUnidadMapper;
import es.gob.ad.servicios.horizontales.trama.migracion.service.LogMigracionService;
import es.gob.ad.servicios.horizontales.trama.migracion.service.MigracionHelperService;
import es.gob.ad.servicios.horizontales.trama.migracion.service.TablasDestino;
import es.gob.ad.servicios.horizontales.trama.migracion.service.TablasOrigen;
import es.gob.ad.servicios.horizontales.trama.migracion.service.ViejoTramaReaderService;
import es.gob.ad.servicios.horizontales.trama.migracion.utils.Constants;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UnidadMigracionService {

    @Autowired
    private ViejoTramaReaderService viejoTramaReaderService;
    
    @Autowired
    private UnidadRepository unidadRepository;
    
    @Autowired
    private AmbitoRepository ambitoRepository;    
    
    @Autowired
    private ViejoTramaUnidadMapper viejoTramaUnidadMapper;
    
    @Autowired
    private UnidadMapper unidadMapper;

	@Autowired
    private LogMigracionService logMigracionService;
	
    @Autowired
    private MigracionHelperService migracionHelperService;
    
    @Autowired
    private EntityManager entityManager;
    
    private List<UnidadEntity> listaUnidadesEntityGuardadas;
    
    private List<UnidadEntity> listaUnidadesEntityActualizadas;    
    
    private Map<String, String> mapRelacionCodigoUnidadNuevoTramaConCodigoUnidadSuperiorViejoTrama;
    
	private List<ViejoTramaUnidadDTO> excluirPorVinculoConIdsAmbitosNoMigrados(List<ViejoTramaUnidadDTO> viejoTramaUnidadDTOList) {
		
		List<String> idsAmbitosNoMigrados = migracionHelperService.recuperarIdsNoMigrados(TablasOrigen.AMBITOS.getValor());
		
		List<ViejoTramaUnidadDTO> excluidosPorVinculoConIdsAmbitosNoMigrados = viejoTramaUnidadDTOList.stream()
				.filter(dto -> idsAmbitosNoMigrados.contains(String.valueOf(dto.getIdAmbito()))
						|| String.valueOf(dto.getIdAmbito()).equals(Constants.idCodigoAmbitoNoExistente))
				.collect(Collectors.toList());
		
        excluidosPorVinculoConIdsAmbitosNoMigrados.forEach(viejoTramaUnidadDTO -> {
            String mensaje;
            if (idsAmbitosNoMigrados.contains(String.valueOf(viejoTramaUnidadDTO.getIdAmbito()))) {
                mensaje = String.format(
                		"unidad con id: %s y nombre '%s' excluido por estar vinculado al ambito con id en viejo trama: %s que no fue migrado",
                        viejoTramaUnidadDTO.getIdCodigoViejotrama(),
                        viejoTramaUnidadDTO.getNombre(),
                        viejoTramaUnidadDTO.getIdAmbito()
                );
            } else {
                mensaje = String.format(
                		"unidad con id: %s y nombre: '%s' excluido por estar vinculado al ambito con id en viejo trama: %s que no existe",
                        viejoTramaUnidadDTO.getIdCodigoViejotrama(),
                        viejoTramaUnidadDTO.getNombre(),
                        viejoTramaUnidadDTO.getIdAmbito()
                );
            }
            MigracionRegistroEntity migracionRegistroEntity = MigracionRegistroEntity.builder()
                    .tablaOrigen(TablasOrigen.PRES_UNIDADES.getValor())
                    .idCodigoOrigen(viejoTramaUnidadDTO.getIdCodigoViejotrama())
                    .tablaDestino(TablasDestino.UNIDAD.getValor())
                    .estado("KO")
                    .fechaHora(LocalDateTime.now())
                    .mensaje(mensaje)
                    .build();
            log.info(mensaje);
            logMigracionService.registrar(migracionRegistroEntity);
        });		
		
		return viejoTramaUnidadDTOList.stream().filter(
				viejoTramaUnidadDTO -> !excluidosPorVinculoConIdsAmbitosNoMigrados.contains(viejoTramaUnidadDTO))
				.collect(Collectors.toList());
	}    
    
    private boolean validacionesDatosEntrada(ViejoTramaUnidadDTO viejoTramaUnidadDTO) {
    	if(viejoTramaUnidadDTO.getIdAmbito() == null){
    		String mensaje = String.format("Unidad con codigo en viejo trama %s sin idAmbito. No se migra.", viejoTramaUnidadDTO.getIdCodigoViejotrama());
    		MigracionRegistroEntity logEntity = MigracionRegistroEntity.builder()
                    .tablaOrigen(TablasOrigen.PRES_UNIDADES.getValor())
                    .idCodigoOrigen(viejoTramaUnidadDTO.getCodigo())
                    .tablaDestino(TablasDestino.UNIDAD.getValor())
                    .estado("KO")
                    .fechaHora(LocalDateTime.now())
                    .mensaje(mensaje)
                    .build();

    		log.info(mensaje);
    		logEntity.setMensaje(mensaje);  
            logMigracionService.registrar(logEntity);
            return false;
    	}
    	return true;
    }	
	
	
    /**
     * MIGRACIÓN COMPLETA:
     * 1. Migrar unidades SIN ID_UNIDAD_SUPERIOR
     * 2. Actualizar ID_UNIDAD_SUPERIOR con la relación viejo -> nuevo
     */
    public void migrarUnidades() {

    	listaUnidadesEntityGuardadas = new ArrayList<UnidadEntity>();
        mapRelacionCodigoUnidadNuevoTramaConCodigoUnidadSuperiorViejoTrama = new HashMap<String, String>();
        listaUnidadesEntityActualizadas = new ArrayList<UnidadEntity>();
    	
        List<ViejoTramaUnidadDTO> viejoTramaUnidadDTOList = viejoTramaReaderService.leerUnidades();
        
        log.info("Numero total de {} unidades leídas.", viejoTramaUnidadDTOList.size());

        int totalUnidades = viejoTramaUnidadDTOList.size();

        viejoTramaUnidadDTOList = excluirPorVinculoConIdsAmbitosNoMigrados(viejoTramaUnidadDTOList);
        
		log.info("Número total de unidades excluidas por estar vinculados a un ambito no migrado {}", totalUnidades - viejoTramaUnidadDTOList.size());
		log.info("Iniciando migración de unidades desde trama viejo. Numero total de registros a migrar {}", viejoTramaUnidadDTOList.size());
		
		viejoTramaUnidadDTOList.forEach(this::insertarUnidad);
		
	    log.info("Migración de unidades completada. Total: {}, OK: {}, KO: {}",
	    		viejoTramaUnidadDTOList.size(),
	    		listaUnidadesEntityGuardadas.size(),
	    		viejoTramaUnidadDTOList.size() - listaUnidadesEntityGuardadas.size());		
		
		actualizarUnidadesSuperiores();
	    log.info("Actualizacion de unidades superiores completadas. Total: {}, Actualizadas: {}, No actualizadas: {}",
	    		viejoTramaUnidadDTOList.size(),
	    		listaUnidadesEntityActualizadas.size(),
	    		viejoTramaUnidadDTOList.size() - listaUnidadesEntityActualizadas.size());		
		
		
		
    }
    
    private void insertarUnidad(ViejoTramaUnidadDTO viejoTramaUnidadDTO) {

    	if(validacionesDatosEntrada(viejoTramaUnidadDTO)) {
    		
    		if(viejoTramaUnidadDTO.getTipoUnidad() == null) {
                //Acordado con Noelia que en caso de que haya en origen tipo de unidad sea nulo se le asocia el tipod e unidad 
    			//con codigo 1 y descipcion; "Otras unidades"
    			viejoTramaUnidadDTO.setTipoUnidad(Constants.CODIGO_TIPO_UNIDAD_OTRAS_UNIDADES);
    		}
            MigracionRegistroEntity logEntity = MigracionRegistroEntity.builder()
                    .tablaOrigen(TablasOrigen.PRES_UNIDADES.getValor())
                    .idCodigoOrigen(viejoTramaUnidadDTO.getCodigo())
                    .tablaDestino(TablasDestino.UNIDAD.getValor())
                    .estado("OK")
                    .fechaHora(LocalDateTime.now())
                    .build();            	
        	
            try {

                UnidadDTO unidadDTO = viejoTramaUnidadMapper.fromViejoTramaDomainToNuevoTramaDomain(viejoTramaUnidadDTO);
                UnidadEntity unidadEntity = unidadMapper.toEntity(unidadDTO);

                String idAmbitoNuevo =
                        logMigracionService.recuperarEquivalenciaEntreIdAmbitoViejoTramaEIdAmbitoNuevoTrama(
                                viejoTramaUnidadDTO.getIdAmbito().toString());

                unidadEntity.setAmbito(
                        ambitoRepository.findById(idAmbitoNuevo)
                                .orElseThrow(() -> new Exception(String.format("Ambito con id en trama nuevo %s no encontrado", idAmbitoNuevo))));

                unidadEntity.setUnidad(null);
                unidadEntity = unidadRepository.save(unidadEntity);

                listaUnidadesEntityGuardadas.add(unidadEntity);
                
                // Aquí NO resolvemos la unidad superior.
                // Guardamos La relacion entre el codigo de la entidad en nuevo trama
                //con el codigo de la entidad superior en viejo trama
                // Luego fase 2 lo reemplaza.
                if (viejoTramaUnidadDTO.getCodigoUnidadSuperior() != null) {
                	mapRelacionCodigoUnidadNuevoTramaConCodigoUnidadSuperiorViejoTrama.put(unidadEntity.getId(), viejoTramaUnidadDTO.getCodigoUnidadSuperior());
                }            
                
                logEntity.setIdDestino(unidadEntity.getId());

            } catch (Exception e) {
            	log.error("Error migrando unidad con codigo de unidad en viejo trama {}. Excepcion: {}", viejoTramaUnidadDTO.getCodigo(), e.getMessage());
                logEntity.setEstado("KO");
                logEntity.setMensaje(StringUtils.truncate(e.getMessage(), 1000));
            }

            logMigracionService.registrar(logEntity);
    	}
    }
 
    private void actualizarUnidadesSuperiores() {

        log.info("Actualizando unidad superior...");
        
        // Configurar batch SOLO para este metodo
        Session session = entityManager.unwrap(Session.class);
        session.setJdbcBatchSize(50);        
        
        Map<String, String> mapEquivalencias = logMigracionService.recuperarEquivalencias(TablasOrigen.PRES_UNIDADES.getValor());
        
		Map<String, UnidadEntity> mapaUnidadesPorId = unidadRepository.findAll().stream()
				.collect(Collectors.toMap(UnidadEntity::getId, u -> u));
        
        for (UnidadEntity unidadEntity : listaUnidadesEntityGuardadas) {
        	String codigoUnidadViejoTrama = null;
            try {

            	codigoUnidadViejoTrama = mapRelacionCodigoUnidadNuevoTramaConCodigoUnidadSuperiorViejoTrama.get(unidadEntity.getId());
            	
                if (codigoUnidadViejoTrama == null) {
                	String mensaje = String.format("unidad con id en nuevo trama %s sin codigo de unidad superior.", unidadEntity.getId());
                	log.info(mensaje);
                	try {
						migracionHelperService.actualizarMensajeLogMigracionPorIdCodigoDestinoYTablaOrigen(
								unidadEntity.getId(), TablasOrigen.PRES_UNIDADES.getValor(), mensaje);
                	} catch(EntityNotFoundException entityNotFoundException) {
                		log.error("Error actualizando registro en MIGRACION_REGISTRO. no existe registro con ID_DESTINO {} y TABLA_ORIGEN {}", 
                				unidadEntity.getId(), TablasOrigen.PRES_UNIDADES.getValor());
                	}                	
                	continue;
                }
                    
                // 1. Buscar equivalencia cargada desde MIGRACION_REGISTRO
                String idNuevoSuperior = mapEquivalencias.get(codigoUnidadViejoTrama);

                // 2. Cargar la entidad Unidad superior
                UnidadEntity unidadSuperior = mapaUnidadesPorId.get(idNuevoSuperior);
                if(unidadSuperior == null) {
                	throw new EntityNotFoundException("Unidad superior no encontrada: ".concat(idNuevoSuperior));
                }

                // 3. Actualizar relacion
                unidadEntity.setUnidad(unidadSuperior);
                // Usar session y NO repository.save() para ejecutar en bath
                session.update(unidadEntity);
                listaUnidadesEntityActualizadas.add(unidadEntity);
                
            } catch (Exception e) {
            	String mensaje = String.format("Error actualizando unidad superior de unidad con codigo en nuevo trama %s y codigo de unidad superior en viejo trama %s Excepcion: %s", unidadEntity.getId(), codigoUnidadViejoTrama, e.getMessage());
            	log.error(mensaje);
            	try {
					migracionHelperService.actualizarMensajeLogMigracionPorIdCodigoDestinoYTablaOrigen(
							unidadEntity.getId(), TablasOrigen.PRES_UNIDADES.getValor(), mensaje);
            	} catch(EntityNotFoundException entityNotFoundException) {
            		log.error("Error ACTUALIZANDO registro en MIGRACION_REGISTRO. no existe registro con ID_DESTINO {} y TABLA_ORIGEN {}", 
            				unidadEntity.getId(), TablasOrigen.PRES_UNIDADES.getValor());
            	}
            }
        }
        unidadRepository.flush();
        log.info("Actualización de unidad superior completada.");
    }
}
