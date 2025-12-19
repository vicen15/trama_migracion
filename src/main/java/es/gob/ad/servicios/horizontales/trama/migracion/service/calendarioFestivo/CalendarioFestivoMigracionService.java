package es.gob.ad.servicios.horizontales.trama.migracion.service.calendarioFestivo;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import es.gob.ad.servicios.horizontales.trama.common.domain.calendario.calendarioFestivo.CalendarioFestivoDTO;
import es.gob.ad.servicios.horizontales.trama.common.entity.calendario.calendarioFestivo.CalendarioFestivoEntity;
import es.gob.ad.servicios.horizontales.trama.common.mapper.calendario.calendarioFestivo.CalendarioFestivoMapper;
import es.gob.ad.servicios.horizontales.trama.common.persistance.calendario.calendarioFestivo.CalendarioFestivoRepository;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.calendarioFestivo.ViejoTramaCalenEdificioDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.entity.MigracionRegistroEntity;
import es.gob.ad.servicios.horizontales.trama.migracion.mapper.calendarioFestivo.ViejoTramaCalenEdificioMapper;
import es.gob.ad.servicios.horizontales.trama.migracion.service.LogMigracionService;
import es.gob.ad.servicios.horizontales.trama.migracion.service.MigracionHelperService;
import es.gob.ad.servicios.horizontales.trama.migracion.service.TablasDestino;
import es.gob.ad.servicios.horizontales.trama.migracion.service.TablasOrigen;
import es.gob.ad.servicios.horizontales.trama.migracion.service.ViejoTramaReaderService;
import es.gob.ad.servicios.horizontales.trama.migracion.utils.Constants;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CalendarioFestivoMigracionService {

	@Autowired
	private ViejoTramaReaderService viejoTramaReaderService;
	
	@Autowired
	private ViejoTramaCalenEdificioMapper viejoTramaCalenEdificioMapper;
	
	@Autowired
	private CalendarioFestivoMapper calendarioFestivoMapper;
	
	@Autowired
    private CalendarioFestivoRepository calendarioFestivoRepository;
	
	@Autowired
    private LogMigracionService logMigracionService;
	
	@Autowired
    private MigracionHelperService migracionHelperService;

	private List<ViejoTramaCalenEdificioDTO> excluirPorVinculoConIdsAmbitosNoMigrados(List<ViejoTramaCalenEdificioDTO> viejoTramaCalenEdificioDTOList) {
		
		List<String> idsAmbitosNoMigrados = migracionHelperService.recuperarIdsNoMigrados(TablasOrigen.AMBITOS.getValor());
		
		List<ViejoTramaCalenEdificioDTO> excluidosPorVinculoConIdsAmbitosNoMigrados = viejoTramaCalenEdificioDTOList.stream()
				.filter(dto -> idsAmbitosNoMigrados.contains(String.valueOf(dto.getIdAmbito()))
						|| String.valueOf(dto.getIdAmbito()).equals(Constants.idCodigoAmbitoNoExistente))
				.collect(Collectors.toList());
		
        excluidosPorVinculoConIdsAmbitosNoMigrados.forEach(viejoTramaCalenEdificioDTO -> {
            String mensaje;
            if (idsAmbitosNoMigrados.contains(String.valueOf(viejoTramaCalenEdificioDTO.getIdAmbito()))) {
                mensaje = String.format(
                        "calendario festivo con id: %s y nombre '%s' excluido por estar vinculado al ambito con id en viejo trama: %s que no fue migrado",
                        viejoTramaCalenEdificioDTO.getIdCodigoViejotrama(),
                        viejoTramaCalenEdificioDTO.getNombre(),
                        viejoTramaCalenEdificioDTO.getIdAmbito()
                );
            } else {
                mensaje = String.format(
                        "calendario festivo con id: %s y nombre '%s' excluido por estar vinculado al ambito con id en viejo trama: %s que no existe",
                        viejoTramaCalenEdificioDTO.getIdCodigoViejotrama(),
                        viejoTramaCalenEdificioDTO.getNombre(),
                        viejoTramaCalenEdificioDTO.getIdAmbito()
                );
            }
            MigracionRegistroEntity migracionRegistroEntity = MigracionRegistroEntity.builder()
                    .tablaOrigen(TablasOrigen.PRES_CALENEDIFICIO.getValor())
                    .idCodigoOrigen(String.valueOf(viejoTramaCalenEdificioDTO.getIdCodigoViejotrama()))
                    .tablaDestino(TablasDestino.CALEN_FESTIVO.getValor())
                    .estado("KO")
                    .fechaHora(LocalDateTime.now())
                    .mensaje(mensaje)
                    .build();
            log.info(mensaje);
            logMigracionService.registrar(migracionRegistroEntity);
        });		
		
		return viejoTramaCalenEdificioDTOList = viejoTramaCalenEdificioDTOList
				.parallelStream()
				.filter(viejoTramaCalenEdificioDTO -> !excluidosPorVinculoConIdsAmbitosNoMigrados
						.contains(viejoTramaCalenEdificioDTO))
				.collect(Collectors.toList());
	}		
		
	
    public void migrarCalendariosFestivos() {
        List<ViejoTramaCalenEdificioDTO> viejoTramaCalenEdificioDTOList = viejoTramaReaderService.leerCalendariosFestivos();

        log.info("Número total de {} calendarios festivos leidos. ", viejoTramaCalenEdificioDTOList.size());
        
        int totalCalendariosFestivos = viejoTramaCalenEdificioDTOList.size();
        
        viejoTramaCalenEdificioDTOList = excluirPorVinculoConIdsAmbitosNoMigrados(viejoTramaCalenEdificioDTOList);
        
		log.info("Número de calendarios festivos excluidos por estar vinculados a un ambito no migrado {}", totalCalendariosFestivos - viejoTramaCalenEdificioDTOList.size());
		log.info("Iniciando migración de calendarios festivos desde trama viejo. Numero total de registros a migrar {}", viejoTramaCalenEdificioDTOList.size());
		
        List<CalendarioFestivoEntity> listCalendarioFestivoEntityGuardados = new ArrayList<CalendarioFestivoEntity>();
        
        for (ViejoTramaCalenEdificioDTO viejoTramaCalenEdificioDTO : viejoTramaCalenEdificioDTOList) {
            MigracionRegistroEntity logEntity = MigracionRegistroEntity.builder()
                    .tablaOrigen(TablasOrigen.PRES_CALENEDIFICIO.getValor())
                    .idCodigoOrigen(String.valueOf(viejoTramaCalenEdificioDTO.getId()))
                    .tablaDestino(TablasDestino.CALEN_FESTIVO.getValor())
                    .estado("OK")
                    .fechaHora(LocalDateTime.now())
                    .build();                          	
        	
            try {
            	CalendarioFestivoDTO destinoDTO = viejoTramaCalenEdificioMapper.fromViejoTramaDomainToNuevoTramaDomain(viejoTramaCalenEdificioDTO);

                String idAmbito = logMigracionService
                        .recuperarEquivalenciaEntreIdAmbitoViejoTramaEIdAmbitoNuevoTrama(
                                String.valueOf(viejoTramaCalenEdificioDTO.getIdAmbito()));

                destinoDTO.setIdAmbito(idAmbito);

                CalendarioFestivoEntity destinoEntity = calendarioFestivoMapper.toEntity(destinoDTO);
                
                //Acordado con Noelia que en caso de que haya en origen calendarios sin nombre o descripcion se le establece como
                //nombre o descripcion "Calendario de festivos"
                destinoEntity.setNombre((destinoEntity.getNombre() == null) ? "Calendario de festivos": destinoEntity.getNombre());
                destinoEntity.setDescripcion((destinoEntity.getDescripcion() == null) ? "Calendario de festivos": destinoEntity.getDescripcion());

                CalendarioFestivoEntity calendarioFestivoEntityGuardado = calendarioFestivoRepository.save(destinoEntity);

                listCalendarioFestivoEntityGuardados.add(calendarioFestivoEntityGuardado);
                
                logEntity.setIdDestino(calendarioFestivoEntityGuardado.getId());

            } catch (Exception e) {
                logEntity.setEstado("KO");
                logEntity.setMensaje(StringUtils.truncate(e.getMessage(), 1000));
				log.error("Error migrando {} con id en viejo trama: {} . Excepcion {}",
						TablasOrigen.PRES_CALENEDIFICIO.getValor(), viejoTramaCalenEdificioDTO.getIdCodigoViejotrama(), e.getMessage());
            }
            logMigracionService.registrar(logEntity);
        }
        
        log.info("Migración de calendarios festivos completada. Total: {}, OK: {}, KO: {}",
        		viejoTramaCalenEdificioDTOList.size(),
                listCalendarioFestivoEntityGuardados.size(),
                viejoTramaCalenEdificioDTOList.size() - listCalendarioFestivoEntityGuardados.size());
    }
}
