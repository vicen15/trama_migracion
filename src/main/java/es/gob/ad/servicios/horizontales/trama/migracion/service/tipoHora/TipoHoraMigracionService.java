package es.gob.ad.servicios.horizontales.trama.migracion.service.tipoHora;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import es.gob.ad.servicios.horizontales.trama.common.domain.tipoHora.TipoHoraDTO;
import es.gob.ad.servicios.horizontales.trama.common.entity.tipoHora.TipoHoraEntity;
import es.gob.ad.servicios.horizontales.trama.common.mapper.tipoHora.TipoHoraMapper;
import es.gob.ad.servicios.horizontales.trama.common.persistance.tipoHora.TipoHoraRepository;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoHora.ViejoTramaTipoHoraDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.entity.MigracionRegistroEntity;
import es.gob.ad.servicios.horizontales.trama.migracion.mapper.tipoHora.ViejoTramaTipoHoraMapper;
import es.gob.ad.servicios.horizontales.trama.migracion.service.LogMigracionService;
import es.gob.ad.servicios.horizontales.trama.migracion.service.MigracionHelperService;
import es.gob.ad.servicios.horizontales.trama.migracion.service.TablasDestino;
import es.gob.ad.servicios.horizontales.trama.migracion.service.TablasOrigen;
import es.gob.ad.servicios.horizontales.trama.migracion.service.ViejoTramaReaderService;
import es.gob.ad.servicios.horizontales.trama.migracion.utils.Constants;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TipoHoraMigracionService {

	@Autowired
	private ViejoTramaReaderService viejoTramaReaderService;
	
	@Autowired
	private ViejoTramaTipoHoraMapper viejoTramaTipoHoraMapper;
	
	@Autowired
	private TipoHoraMapper tipoHoraMapper;
	
	@Autowired
    private TipoHoraRepository tipoHoraRepository;
	
	@Autowired
    private LogMigracionService logMigracionService;
	
	@Autowired
	private MigracionHelperService migracionHelperService;
	
	private List<ViejoTramaTipoHoraDTO> excluirPorVinculoConIdsAmbitosNoMigrados(List<ViejoTramaTipoHoraDTO> viejoTramaTipoHoraDTOList) {
		
		List<String> idsAmbitosNoMigrados = migracionHelperService.recuperarIdsNoMigrados(TablasOrigen.AMBITOS.getValor());
		
		List<ViejoTramaTipoHoraDTO> excluidosPorVinculoConIdsAmbitosNoMigrados = viejoTramaTipoHoraDTOList.stream()
				.filter(dto -> idsAmbitosNoMigrados.contains(String.valueOf(dto.getIdAmbito()))
						|| String.valueOf(dto.getIdAmbito()).equals(Constants.idCodigoAmbitoNoExistente))
				.collect(Collectors.toList());
		
        excluidosPorVinculoConIdsAmbitosNoMigrados.forEach(viejoTramaTipoHoraDTO -> {
            String mensaje;
            if (idsAmbitosNoMigrados.contains(String.valueOf(viejoTramaTipoHoraDTO.getIdAmbito()))) {
                mensaje = String.format(
                        "tipo hora con id: %s y nombre '%s' excluido por estar vinculado al ambito con id en viejo trama: %s que no fue migrado",
                        viejoTramaTipoHoraDTO.getIdCodigoViejotrama(),
                        viejoTramaTipoHoraDTO.getDescripcion(),
                        viejoTramaTipoHoraDTO.getIdAmbito()
                );
            } else {
                mensaje = String.format(
                        "tipo hora con id: %s y nombre '%s' excluido por estar vinculado al ambito con id en viejo trama: %s que no existe",
                        viejoTramaTipoHoraDTO.getIdCodigoViejotrama(),
                        viejoTramaTipoHoraDTO.getDescripcion(),
                        viejoTramaTipoHoraDTO.getIdAmbito()
                );
            }
            MigracionRegistroEntity migracionRegistroEntity = MigracionRegistroEntity.builder()
                    .tablaOrigen(TablasOrigen.PRES_TIPO_HORAS.getValor())
                    .idCodigoOrigen(String.valueOf(viejoTramaTipoHoraDTO.getIdCodigoViejotrama()))
                    .tablaDestino(TablasDestino.TIPO_HORA.getValor())
                    .estado("KO")
                    .fechaHora(LocalDateTime.now())
                    .mensaje(mensaje)
                    .build();
            log.info(mensaje);
            logMigracionService.registrar(migracionRegistroEntity);
        });		
		
		return viejoTramaTipoHoraDTOList = viejoTramaTipoHoraDTOList
				.parallelStream()
				.filter(viejoTramaTipoHoraDTO -> !excluidosPorVinculoConIdsAmbitosNoMigrados
						.contains(viejoTramaTipoHoraDTO))
				.collect(Collectors.toList());
	}		
		
	
    public void migrarTipoHora() {
        List<ViejoTramaTipoHoraDTO> viejoTramaTipoHoraDTOList = viejoTramaReaderService.leerTiposHora();

        log.info("Número total de {} tipo hora leidos. ", viejoTramaTipoHoraDTOList.size());
        
        int totalTipoHora = viejoTramaTipoHoraDTOList.size();
        
        viejoTramaTipoHoraDTOList = excluirPorVinculoConIdsAmbitosNoMigrados(viejoTramaTipoHoraDTOList);
        
		log.info("Número de tipo hora excluidos por estar vinculados a un ambito no migrado {}", totalTipoHora - viejoTramaTipoHoraDTOList.size());
		log.info("Iniciando migración de tipo hora desde trama viejo. Numero total de registros a migrar {}", viejoTramaTipoHoraDTOList.size());
		
        List<TipoHoraEntity> listTipoHoraEntityGuardados = new ArrayList<TipoHoraEntity>();
        
        for (ViejoTramaTipoHoraDTO viejoTramaTipoHoraDTO : viejoTramaTipoHoraDTOList) {
            MigracionRegistroEntity logEntity = MigracionRegistroEntity.builder()
                    .tablaOrigen(TablasOrigen.PRES_TIPO_HORAS.getValor())
                    .idCodigoOrigen(String.valueOf(viejoTramaTipoHoraDTO.getId()))
                    .tablaDestino(TablasDestino.TIPO_HORA.getValor())
                    .estado("OK")
                    .fechaHora(LocalDateTime.now())
                    .build();                          	
        	
            try {
            	TipoHoraDTO destinoDTO = viejoTramaTipoHoraMapper.fromViejoTramaDomaintoNuevoTramaDomain(viejoTramaTipoHoraDTO);

                String idAmbito = logMigracionService
                        .recuperarEquivalenciaEntreIdAmbitoViejoTramaEIdAmbitoNuevoTrama(
                                String.valueOf(viejoTramaTipoHoraDTO.getIdAmbito()));

                destinoDTO.setIdAmbito(idAmbito);
                destinoDTO.setObligatorio(false);

                TipoHoraEntity destinoEntity = tipoHoraMapper.toEntity(destinoDTO);

                TipoHoraEntity tipoHoraEntityGuardado = tipoHoraRepository.save(destinoEntity);

                listTipoHoraEntityGuardados.add(tipoHoraEntityGuardado);
                
                logEntity.setIdDestino(tipoHoraEntityGuardado.getId().toString());

            } catch (Exception e) {
                logEntity.setEstado("KO");
                logEntity.setMensaje(StringUtils.truncate(e.getMessage(), 1000));
				log.error("Error migrando {} con id en viejo trama: {} . Excepcion {}",
						TablasOrigen.PRES_TIPO_HORAS.getValor(), viejoTramaTipoHoraDTO.getIdCodigoViejotrama(), e.getMessage());
            }
            logMigracionService.registrar(logEntity);
        }
        
        log.info("Migración de tipo hora completada. Total: {}, OK: {}, KO: {}",
        		viejoTramaTipoHoraDTOList.size(),
                listTipoHoraEntityGuardados.size(),
                viejoTramaTipoHoraDTOList.size() - listTipoHoraEntityGuardados.size());
    }
	
	
	
	
	
	
	/*
	
    public void migrarTipoHora() {
        List<ViejoTramaTipoHoraDTO> viejoTramaTipoHoraDTOList = viejoTramaReaderService.leerTiposHora();

        log.info("Número total de {} tipos de hora leidos. ", viejoTramaTipoHoraDTOList.size());
    	
        List<TipoHoraEntity> listTipoHoraEntityGuardados = new ArrayList<TipoHoraEntity>();
        
        int i = 0;
        
        for (ViejoTramaTipoHoraDTO viejoTramaTipoHoraDTO : viejoTramaTipoHoraDTOList) {
        	
            MigracionRegistroEntity logEntity = MigracionRegistroEntity.builder()
                    .tablaOrigen(TablasOrigen.PRES_TIPO_HORAS.getValor())
                    .idCodigoOrigen(String.valueOf(viejoTramaTipoHoraDTO.getId()))
                    .tablaDestino(TablasDestino.TIPO_HORA.getValor())
                    .estado("OK")
                    .fechaHora(LocalDateTime.now())
                    .build();  

            String idAmbito = null;
            
            try {
            	idAmbito = logMigracionService
	                    .recuperarEquivalenciaEntreIdAmbitoViejoTramaEIdAmbitoNuevoTrama(
	                            String.valueOf(viejoTramaTipoHoraDTO.getIdAmbito()));
            	
            	TipoHoraDTO destinoDTO = viejoTramaTipoHoraMapper.fromViejoTramaDomaintoNuevoTramaDomain(viejoTramaTipoHoraDTO);

                destinoDTO.setIdAmbito(idAmbito);
                destinoDTO.setObligatorio(false);

                TipoHoraEntity destinoEntity = tipoHoraMapper.toEntity(destinoDTO);
                
                TipoHoraEntity tipoHoraEntityGuardado = tipoHoraRepository.save(destinoEntity);

                listTipoHoraEntityGuardados.add(tipoHoraEntityGuardado);
                
                logEntity.setIdDestino(tipoHoraEntityGuardado.getId().toString());

            } catch (EntityNotFoundException enfe) {
            	logEntity.setEstado("KO");
            	logEntity.setMensaje(enfe.getMessage());
            	log.error(enfe.getMessage());
            } catch (Exception e) {
            	logEntity.setEstado("KO");
                if(idAmbito == null && viejoTramaTipoHoraDTO.getIdAmbito() != null) {
                	String mensaje = "Excluído por que el Ámbito asociado comienza por la palabra 'baja' y estos Ámbitos están excluídos. Tipo de hora excluída número " + ++i + ".";
                	logEntity.setMensaje(mensaje);
                	log.error("Error migrando {} con id en viejo trama: {} . Excepcion {}",
    						TablasOrigen.PRES_TIPO_HORAS.getValor(), viejoTramaTipoHoraDTO.getIdCodigoViejotrama(), mensaje);
                }else {
                	logEntity.setMensaje(StringUtils.truncate(e.getMessage(), 1000));
                	log.error("Error migrando {} con id en viejo trama: {} . Excepcion {}",
    						TablasOrigen.PRES_TIPO_HORAS.getValor(), viejoTramaTipoHoraDTO.getIdCodigoViejotrama(), e.getMessage());
                }
            }
            logMigracionService.registrar(logEntity);
        }
        
        log.info("Migración de tipos de horas completada. Total: {}, OK: {}, KO: {}",
        		viejoTramaTipoHoraDTOList.size(),
                listTipoHoraEntityGuardados.size(),
                viejoTramaTipoHoraDTOList.size() - listTipoHoraEntityGuardados.size());
    }*/
}
