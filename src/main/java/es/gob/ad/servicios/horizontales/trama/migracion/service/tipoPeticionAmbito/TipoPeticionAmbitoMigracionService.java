package es.gob.ad.servicios.horizontales.trama.migracion.service.tipoPeticionAmbito;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import es.gob.ad.servicios.horizontales.trama.common.entity.ambito.AmbitoEntity;
import es.gob.ad.servicios.horizontales.trama.common.entity.peticion.tipo.TipoPeticionEntity;
import es.gob.ad.servicios.horizontales.trama.common.entity.peticion.tipo.ambito.TipoPeticionAmbitoEntity;
import es.gob.ad.servicios.horizontales.trama.common.persistance.ambito.AmbitoRepository;
import es.gob.ad.servicios.horizontales.trama.common.persistance.peticion.tipo.TipoPeticionRepository;
import es.gob.ad.servicios.horizontales.trama.common.persistance.peticion.tipoPeticionAmbito.TipoPeticionAmbitoRepository;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoPeticionAmbito.ViejoTramaTipoPeticionDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.entity.MigracionDiccTiposPeticiones;
import es.gob.ad.servicios.horizontales.trama.migracion.entity.MigracionRegistroEntity;
import es.gob.ad.servicios.horizontales.trama.migracion.mapper.tipoPeticionAmbito.ViejoTramaTipoPeticionAmbitoMapper;
import es.gob.ad.servicios.horizontales.trama.migracion.persistence.MigracionDiccTiposPeticionesRepository;
import es.gob.ad.servicios.horizontales.trama.migracion.service.LogMigracionService;
import es.gob.ad.servicios.horizontales.trama.migracion.service.TablasDestino;
import es.gob.ad.servicios.horizontales.trama.migracion.service.TablasOrigen;
import es.gob.ad.servicios.horizontales.trama.migracion.service.ViejoTramaReaderService;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TipoPeticionAmbitoMigracionService {

	@Autowired
	private ViejoTramaReaderService viejoTramaReaderService;

	@Autowired
	private LogMigracionService logMigracionService;
	
	@Autowired
	private MigracionDiccTiposPeticionesRepository MigracionDiccTiposPeticionesRepository;
    
    @Autowired
    private TipoPeticionAmbitoRepository tipoPeticionAmbitoRepository;
    
    @Autowired
    private TipoPeticionRepository tipoPeticionRepository;
    
    @Autowired
    private AmbitoRepository ambitoRepository;    
    
    @Autowired
    private ViejoTramaTipoPeticionAmbitoMapper ViejoTramaTipoPeticionAmbitoMapper;

    public void migrarTiposDePeticionPorAmbito() {

    	Map<String,String> equivalenciasIdAmbitoViejoTramaEIdAmbitoNuevoTrama = logMigracionService
				.recuperarEquivalencias(TablasOrigen.AMBITOS.getValor());

    	Integer totalAmbitosMigrados = equivalenciasIdAmbitoViejoTramaEIdAmbitoNuevoTrama.size();
    	
        List<ViejoTramaTipoPeticionDTO> ViejoTramaTipoPeticionDTOList = viejoTramaReaderService.leerTiposPeticion();
        
        List<TipoPeticionAmbitoEntity> TiposPeticionAmbitoGuardados = new ArrayList<TipoPeticionAmbitoEntity>();
        
        for (ViejoTramaTipoPeticionDTO viejoTramaTipoPeticionDTO : ViejoTramaTipoPeticionDTOList) {

            MigracionRegistroEntity logEntity = MigracionRegistroEntity.builder()
                    .tablaOrigen(TablasOrigen.TIPO_PETICION.getValor())
                    .tablaDestino(TablasDestino.TIPO_PETICION_AMBITO.getValor())
                    .idCodigoOrigen(viejoTramaTipoPeticionDTO.getIdCodigoViejotrama())
                    .fechaHora(LocalDateTime.now())
                    .estado("OK")
                    .build();        	
        	
        	try {
	        	MigracionDiccTiposPeticiones migracionDiccTiposPeticiones = MigracionDiccTiposPeticionesRepository
	                    .findByIdViejoTrama(Long.valueOf(viejoTramaTipoPeticionDTO.getIdCodigoViejotrama()))
	                    .orElseThrow(() -> new IllegalStateException(
	                            "No existe diccionario para TIPO_PETICION viejo id = " + viejoTramaTipoPeticionDTO.getIdCodigoViejotrama()
	                    ));
	    		

	            for (Entry<String, String> entry : equivalenciasIdAmbitoViejoTramaEIdAmbitoNuevoTrama.entrySet()) {
	    			
	    			String idAmbitoNuevoTrama = entry.getValue();
	    			Long idTipoPeticionNuevoTrama =  migracionDiccTiposPeticiones.getIdNuevoTrama();
	    			
					boolean existe = tipoPeticionAmbitoRepository
							.existsByTipoPeticionIdAndAmbitoId(idTipoPeticionNuevoTrama, idAmbitoNuevoTrama);
	    			
					if (existe) {
						log.info("TIPO_PETICION_AMBITO ya existe. idTipoPeticion={}, idAmbito={}", idTipoPeticionNuevoTrama,idAmbitoNuevoTrama);
						continue;
					}							
							
	    	        TipoPeticionEntity tipoPeticion = tipoPeticionRepository.getReferenceById(idTipoPeticionNuevoTrama);	    			
	    			
	    	        AmbitoEntity ambitoEntity = ambitoRepository.getReferenceById(idAmbitoNuevoTrama);
	    	        
	                TipoPeticionAmbitoEntity tipoPeticionAmbitoEntity =
	                        ViejoTramaTipoPeticionAmbitoMapper.toEntityBase(viejoTramaTipoPeticionDTO);
	
	                tipoPeticionAmbitoEntity.setAmbito(ambitoEntity);
	                tipoPeticionAmbitoEntity.setTipoPeticion(tipoPeticion);
	                
	                tipoPeticionAmbitoEntity.setSePuedeSolicitar(true);
	                tipoPeticionAmbitoEntity.setDebeTenerAdjunto(true);
	                tipoPeticionAmbitoEntity.setInformacion(null);
	                tipoPeticionAmbitoEntity.setValidarAutorizarActivo(true);
	                tipoPeticionAmbitoEntity.setGestorPersonalActivo(true);
	                tipoPeticionAmbitoEntity.setFechaBaja(null);	                
	                
	                tipoPeticionAmbitoRepository.save(tipoPeticionAmbitoEntity);
	                TiposPeticionAmbitoGuardados.add(tipoPeticionAmbitoEntity);
                    logEntity.setIdDestino(String.valueOf(tipoPeticionAmbitoEntity.getId()));
                    logMigracionService.registrar(logEntity);	                
	    		}
    		
        	}catch(Exception e) {
                logEntity.setEstado("KO");
                logEntity.setMensaje(StringUtils.truncate(e.getMessage(), 1000));
                log.error("Error migrando {} con id viejo trama {}. Excepcion: {}",
                		TablasOrigen.TIPO_PETICION.getValor(), viejoTramaTipoPeticionDTO.getIdCodigoViejotrama(), e.getMessage());
                logMigracionService.registrar(logEntity);
    		}
        }
        
        log.info("ids en nuevo trama de tipos de peticion ambito migrados. {},",
        		TiposPeticionAmbitoGuardados.stream().map(TipoPeticionAmbitoEntity -> TipoPeticionAmbitoEntity.getId()).collect(Collectors.toList()));
        
        log.info("Migración Tipos peticiones ambito completadas. Total tipos de peticion: {}, Total de Ambitos: {}, Total de peticiones ambito creadas: {}",
        		ViejoTramaTipoPeticionDTOList.size(), totalAmbitosMigrados, TiposPeticionAmbitoGuardados.size());
    }
}
