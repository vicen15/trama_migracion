package es.gob.ad.servicios.horizontales.trama.migracion.service.turno;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import es.gob.ad.servicios.horizontales.trama.common.domain.turno.TurnoDTO;
import es.gob.ad.servicios.horizontales.trama.common.entity.turno.TurnoEntity;
import es.gob.ad.servicios.horizontales.trama.common.mapper.turno.TurnoMapper;
import es.gob.ad.servicios.horizontales.trama.common.persistance.turno.TurnoRepository;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.turno.ViejoTramaTurnoDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.entity.MigracionRegistroEntity;
import es.gob.ad.servicios.horizontales.trama.migracion.mapper.turno.ViejoTramaTurnoMapper;
import es.gob.ad.servicios.horizontales.trama.migracion.service.LogMigracionService;
import es.gob.ad.servicios.horizontales.trama.migracion.service.MigracionHelperService;
import es.gob.ad.servicios.horizontales.trama.migracion.service.TablasDestino;
import es.gob.ad.servicios.horizontales.trama.migracion.service.TablasOrigen;
import es.gob.ad.servicios.horizontales.trama.migracion.service.ViejoTramaReaderService;
import es.gob.ad.servicios.horizontales.trama.migracion.utils.Constants;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TurnoMigracionService {

	@Autowired
	private ViejoTramaReaderService viejoTramaReaderService;
	
	@Autowired
	private ViejoTramaTurnoMapper viejoTramaTurnoMapper;
	
	@Autowired
	private TurnoMapper turnoMapper;
	
	@Autowired
    private TurnoRepository turnoRepository;
	
	@Autowired
    private LogMigracionService logMigracionService;
	
	@Autowired
	private MigracionHelperService migracionHelperService;
	
	private List<ViejoTramaTurnoDTO> excluirPorVinculoConIdsAmbitosNoMigrados(List<ViejoTramaTurnoDTO> viejoTramaTurnoDTOList) {
		
		List<String> idsAmbitosNoMigrados = migracionHelperService.recuperarIdsNoMigrados(TablasOrigen.AMBITOS.getValor());
		
		List<ViejoTramaTurnoDTO> excluidosPorVinculoConIdsAmbitosNoMigrados = viejoTramaTurnoDTOList.stream()
				.filter(dto -> idsAmbitosNoMigrados.contains(String.valueOf(dto.getIdAmbito()))
						|| String.valueOf(dto.getIdAmbito()).equals(Constants.idCodigoAmbitoNoExistente))
				.collect(Collectors.toList());
		
        excluidosPorVinculoConIdsAmbitosNoMigrados.forEach(viejoTramaTurnoDTO -> {
            String mensaje;
            if (idsAmbitosNoMigrados.contains(String.valueOf(viejoTramaTurnoDTO.getIdAmbito()))) {
                mensaje = String.format(
                        "turno con id: %s y nombre '%s' excluido por estar vinculado al ambito con id en viejo trama: %s que no fue migrado",
                        viejoTramaTurnoDTO.getIdCodigoViejotrama(),
                        viejoTramaTurnoDTO.getDescripcion(),
                        viejoTramaTurnoDTO.getIdAmbito()
                );
            } else {
                mensaje = String.format(
                        "turno con id: %s y nombre '%s' excluido por estar vinculado al ambito con id en viejo trama: %s que no existe",
                        viejoTramaTurnoDTO.getIdCodigoViejotrama(),
                        viejoTramaTurnoDTO.getDescripcion(),
                        viejoTramaTurnoDTO.getIdAmbito()
                );
            }
            MigracionRegistroEntity migracionRegistroEntity = MigracionRegistroEntity.builder()
                    .tablaOrigen(TablasOrigen.PRES_TURNOS.getValor())
                    .idCodigoOrigen(String.valueOf(viejoTramaTurnoDTO.getIdCodigoViejotrama()))
                    .tablaDestino(TablasDestino.TURNO.getValor())
                    .estado("KO")
                    .fechaHora(LocalDateTime.now())
                    .mensaje(mensaje)
                    .build();
            log.info(mensaje);
            logMigracionService.registrar(migracionRegistroEntity);
        });		
		
		return viejoTramaTurnoDTOList = viejoTramaTurnoDTOList
				.parallelStream()
				.filter(viejoTramaTurnoDTO -> !excluidosPorVinculoConIdsAmbitosNoMigrados
						.contains(viejoTramaTurnoDTO))
				.collect(Collectors.toList());
	}		
		
	
    public void migrarTurno() {
        List<ViejoTramaTurnoDTO> viejoTramaTurnoDTOList = viejoTramaReaderService.leerTurnos();

        log.info("Número total de {} turnos leidos. ", viejoTramaTurnoDTOList.size());
        
        int totalTurno = viejoTramaTurnoDTOList.size();
        
        viejoTramaTurnoDTOList = excluirPorVinculoConIdsAmbitosNoMigrados(viejoTramaTurnoDTOList);
        
		log.info("Número de turno excluidos por estar vinculados a un ambito no migrado {}", totalTurno - viejoTramaTurnoDTOList.size());
		log.info("Iniciando migración de turno desde trama viejo. Numero total de registros a migrar {}", viejoTramaTurnoDTOList.size());
		
        List<TurnoEntity> listTurnoEntityGuardados = new ArrayList<TurnoEntity>();
        
        for (ViejoTramaTurnoDTO viejoTramaTurnoDTO : viejoTramaTurnoDTOList) {
        	
 //       	if(viejoTramaTurnoDTO.getIdAmbito() == 56L) {
        	
        	
	            MigracionRegistroEntity logEntity = MigracionRegistroEntity.builder()
	                    .tablaOrigen(TablasOrigen.PRES_TURNOS.getValor())
	                    .idCodigoOrigen(String.valueOf(viejoTramaTurnoDTO.getId()))
	                    .tablaDestino(TablasDestino.TURNO.getValor())
	                    .estado("OK")
	                    .fechaHora(LocalDateTime.now())
	                    .build();                          	
	        	
	            try {
	            	TurnoDTO destinoDTO = viejoTramaTurnoMapper.fromViejoTramaDomaintoNuevoTramaDomain(viejoTramaTurnoDTO);
	
	                String idAmbito = logMigracionService
	                        .recuperarEquivalenciaEntreIdAmbitoViejoTramaEIdAmbitoNuevoTrama(
	                                String.valueOf(viejoTramaTurnoDTO.getIdAmbito()));
	
	                destinoDTO.setIdAmbito(idAmbito);
	
	                TurnoEntity destinoEntity = turnoMapper.toEntity(destinoDTO);
	
	                TurnoEntity turnoEntityGuardado = turnoRepository.save(destinoEntity);
	
	                listTurnoEntityGuardados.add(turnoEntityGuardado);
	                
	                logEntity.setIdDestino(turnoEntityGuardado.getId().toString());
	
	            } catch (Exception e) {
	                logEntity.setEstado("KO");
	                logEntity.setMensaje(StringUtils.truncate(e.getMessage(), 1000));
					log.error("Error migrando {} con id en viejo trama: {} . Excepcion {}",
							TablasOrigen.PRES_TURNOS.getValor(), viejoTramaTurnoDTO.getIdCodigoViejotrama(), e.getMessage());
	            }
	            logMigracionService.registrar(logEntity);
	            
 //       	}
        }
        
        log.info("Migración de tipo hora completada. Total: {}, OK: {}, KO: {}",
        		viejoTramaTurnoDTOList.size(),
                listTurnoEntityGuardados.size(),
                viejoTramaTurnoDTOList.size() - listTurnoEntityGuardados.size());
    }
	
}
