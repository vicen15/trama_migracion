package es.gob.ad.servicios.horizontales.trama.migracion.service.edificio;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import es.gob.ad.servicios.horizontales.trama.common.domain.edificio.EdificioDTO;
import es.gob.ad.servicios.horizontales.trama.common.entity.calendario.calendarioFestivo.CalendarioFestivoEntity;
import es.gob.ad.servicios.horizontales.trama.common.entity.edificio.EdificioEntity;
import es.gob.ad.servicios.horizontales.trama.common.exception.ItemNotFoundException;
import es.gob.ad.servicios.horizontales.trama.common.mapper.edificio.EdificioMapper;
import es.gob.ad.servicios.horizontales.trama.common.persistance.calendario.calendarioFestivo.CalendarioFestivoRepository;
import es.gob.ad.servicios.horizontales.trama.common.persistance.edificio.EdificioRepository;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.calendarioFestivo.ViejoTramaCalenEdificioDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.calendarioFestivoEdificio.ViejoTramaCalenFestEdificio;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.edificio.ViejoTramaEdificiosDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.entity.MigracionRegistroEntity;
import es.gob.ad.servicios.horizontales.trama.migracion.mapper.edificio.ViejoTramaEdificioMapper;
import es.gob.ad.servicios.horizontales.trama.migracion.service.LogMigracionService;
import es.gob.ad.servicios.horizontales.trama.migracion.service.MigracionHelperService;
import es.gob.ad.servicios.horizontales.trama.migracion.service.TablasDestino;
import es.gob.ad.servicios.horizontales.trama.migracion.service.TablasOrigen;
import es.gob.ad.servicios.horizontales.trama.migracion.service.ViejoTramaReaderService;
import es.gob.ad.servicios.horizontales.trama.migracion.utils.Constants;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class EdificioMigracionService {

	@Autowired
	private ViejoTramaReaderService viejoTramaReaderService;

	@Autowired
	private ViejoTramaEdificioMapper viejoTramaEdificioMapper;

	@Autowired
	private EdificioMapper edificioMapper;

	@Autowired
	private EdificioRepository edificioRepository;

	@Autowired
	private CalendarioFestivoRepository calendarioFestivoRepository;

	@Autowired
	private LogMigracionService logMigracionService;

	@Autowired
	private MigracionHelperService migracionHelperService;

	private final String EDIFICIO = "Edificio";

	private List<ViejoTramaEdificiosDTO> excluirPorVinculoConIdsAmbitosNoMigrados(List<ViejoTramaEdificiosDTO> viejoTramaEdificiosDTOList) {
		
		List<String> idsAmbitosNoMigrados = migracionHelperService.recuperarIdsNoMigrados(TablasOrigen.AMBITOS.getValor());
		
		List<ViejoTramaEdificiosDTO> excluidosPorVinculoConIdsAmbitosNoMigrados = viejoTramaEdificiosDTOList.stream()
				.filter(dto -> idsAmbitosNoMigrados.contains(String.valueOf(dto.getIdAmbito()))
						|| String.valueOf(dto.getIdAmbito()).equals(Constants.idCodigoAmbitoNoExistente))
				.collect(Collectors.toList());
		
        excluidosPorVinculoConIdsAmbitosNoMigrados.forEach(viejoTramaCalenEdificioDTO -> {
            String mensaje;
            if (idsAmbitosNoMigrados.contains(String.valueOf(viejoTramaCalenEdificioDTO.getIdAmbito()))) {
                mensaje = String.format(
                		"edificio con id: %s y descripcion '%s' excluido por estar vinculado al ambito con id en viejo trama: %s que no fue migrado",
                        viejoTramaCalenEdificioDTO.getIdCodigoViejotrama(),
                        viejoTramaCalenEdificioDTO.getDescripcion(),
                        viejoTramaCalenEdificioDTO.getIdAmbito()
                );
            } else {
                mensaje = String.format(
                		"edificio con id: %s y descripcion '%s' excluido por estar vinculado al ambito con id en viejo trama: %s que no existe",
                        viejoTramaCalenEdificioDTO.getIdCodigoViejotrama(),
                        viejoTramaCalenEdificioDTO.getDescripcion(),
                        viejoTramaCalenEdificioDTO.getIdAmbito()
                );
            }
            MigracionRegistroEntity migracionRegistroEntity = MigracionRegistroEntity.builder()
                    .tablaOrigen(TablasOrigen.PRES_EDIFICIOS.getValor())
                    .idCodigoOrigen(String.valueOf(viejoTramaCalenEdificioDTO.getIdCodigoViejotrama()))
                    .tablaDestino(TablasDestino.EDIFICIO.getValor())
                    .estado("KO")
                    .fechaHora(LocalDateTime.now())
                    .mensaje(mensaje)
                    .build();
            log.info(mensaje);
            logMigracionService.registrar(migracionRegistroEntity);
        });		
		
		return viejoTramaEdificiosDTOList = viejoTramaEdificiosDTOList
				.parallelStream()
				.filter(viejoTramaEdificiosDTO -> !excluidosPorVinculoConIdsAmbitosNoMigrados
						.contains(viejoTramaEdificiosDTO))
				.collect(Collectors.toList());
	}		
	
	
	public void migrarEdificios() {

	    List<ViejoTramaEdificiosDTO> viejoTramaEdificiosDTOList = viejoTramaReaderService.leerEdificios();

	    log.info("Numero total de {} edificios leídos. ", viejoTramaEdificiosDTOList.size());

	    int totalEdificios = viejoTramaEdificiosDTOList.size();

	    viejoTramaEdificiosDTOList = excluirPorVinculoConIdsAmbitosNoMigrados(viejoTramaEdificiosDTOList);
	    
	    log.info("{} edificios excluidos por estar vinculados a un ambito no migrado ",
	            totalEdificios - viejoTramaEdificiosDTOList.size());

	    log.info("Iniciando migración de edificios. Numero total de registros a migrar {}",
	            viejoTramaEdificiosDTOList.size());

	    List<EdificioEntity> guardados = new ArrayList<>();

	    for (ViejoTramaEdificiosDTO viejoTramaEdificiosDTO : viejoTramaEdificiosDTOList) {

	        StringBuilder mensajes = new StringBuilder();

	        MigracionRegistroEntity logEntity = MigracionRegistroEntity.builder()
	                .tablaOrigen(TablasOrigen.PRES_EDIFICIOS.getValor())
	                .idCodigoOrigen(String.valueOf(viejoTramaEdificiosDTO.getIdCodigoViejotrama()))
	                .tablaDestino(TablasDestino.EDIFICIO.getValor())
	                .estado("OK")
	                .fechaHora(LocalDateTime.now())
	                .build();
	        try {

	            EdificioDTO destinoDTO =
	                    viejoTramaEdificioMapper.fromViejoTramaDomainToNuevoTramaDomain(viejoTramaEdificiosDTO);

                //Acordado con Noelia que en caso de que haya en origen calendarios sin nombre se le establece como
                //nombre "Edificio"
	            if (StringUtils.isBlank(destinoDTO.getNombre())) {

	                destinoDTO.setNombre(EDIFICIO);

					String msg = String.format(
							"Edificio con id viejo trama %s. No tiene descripcion se establece como nombre en nuevo trama '%s'",
							viejoTramaEdificiosDTO.getIdCodigoViejotrama(), EDIFICIO);

	                log.info(msg);
	                mensajes.append(msg).append(" | ");
	            }

	            String idAmbitoNuevo = logMigracionService
	                    .recuperarEquivalenciaEntreIdAmbitoViejoTramaEIdAmbitoNuevoTrama(
	                            String.valueOf(viejoTramaEdificiosDTO.getIdAmbito()));

	            destinoDTO.setIdAmbito(idAmbitoNuevo);

	            // LOGICA PARA EL CAMPO ID_CALEN_FESTIVO
	            // 1. Recuperar los ids de calendarios festivos asociados a un edificio
	            List<ViejoTramaCalenFestEdificio> viejoTramaCalenFestEdificioList =
	                    viejoTramaReaderService.buscarCalendarioFestivoPorEdificioId(
	                            Long.valueOf(viejoTramaEdificiosDTO.getIdCodigoViejotrama()));

	            // 2. Recupero los ids de los calendarios festivos asociados al edificio
	            List<String> idsCalendariosFestivos = viejoTramaCalenFestEdificioList
	                    .parallelStream()
	                    .map(v -> String.valueOf(v.getIdCalenFestivos()))
	                    .collect(Collectors.toList());

	            CalendarioFestivoEntity calendarioFestivoEntity = null;

	            if (idsCalendariosFestivos.size() > 0) {

	                // 3. De los calendarios festivos asociados al edificio recupero el del año en curso
	                List<ViejoTramaCalenEdificioDTO> viejoTramaCalenEdificioDTOList =
	                        viejoTramaReaderService
	                                .recuperarCalendariosFestivosByIds(idsCalendariosFestivos)
	                                .stream()
	                                .filter(v -> v.getAnio() == Year.now().getValue())
	                                .collect(Collectors.toList());

	                if (viejoTramaCalenEdificioDTOList.size() != 1) {

	                    String msg;
	                    if (viejoTramaCalenEdificioDTOList.size() == 0) {
	                        msg = "No se encontro calendario del año actual asociado al edificio con id viejo trama: "
	                                .concat(viejoTramaEdificiosDTO.getIdCodigoViejotrama());
	                    } else {
	                        msg = "Se encontraron mas de un calendario del año actual asociados al edificio con id viejo trama: "
	                                .concat(viejoTramaEdificiosDTO.getIdCodigoViejotrama());
	                    }

	                    log.info("Error migrando id viejo trama {}. Error: {}",
	                            viejoTramaEdificiosDTO.getIdCodigoViejotrama(),
	                            msg);

	                    mensajes.append(msg).append(" | ");

	                } else {

	                    List<String> idsCalendariosFestivosNoMigrados =
	                            migracionHelperService.recuperarIdsNoMigrados(TablasOrigen.PRES_CALENEDIFICIO.getValor());

	                    String idViejoCal = String.valueOf(viejoTramaCalenEdificioDTOList.get(0).getId());

	                    if (idsCalendariosFestivosNoMigrados.contains(idViejoCal)) {

	                        String msg = String.format(
	                                "id viejo trama %s. Error: %s",
	                                TablasOrigen.PRES_EDIFICIOS.getValor(),
	                                viejoTramaEdificiosDTO.getIdCodigoViejotrama(),
	                                "El calendario festivo asociado al edificio es uno de los no migrados por tanto no se asociara al edificio");

	                        log.info(msg);
	                        mensajes.append(msg).append(" | ");

	                    } else {

	                        // 4. Buscar la relación entre ids viejo y nuevo en MIGRACION_REGISTRO
	                        String idNuevoCal = logMigracionService
	                                .recuperarEquivalenciaEntreIdCalendarioFestivoViejoTramaEIdCalendarioFestivoNuevoTrama(idViejoCal);

	                        calendarioFestivoEntity = calendarioFestivoRepository
	                                .findById(idNuevoCal)
	                                .orElseThrow(() -> new Exception(
	                                        "Calendario festivo no encontrado. ID: " + idNuevoCal));
	                    }
	                }

	            } else {

					String msg = String.format(
							"No se han encontrado calendarios festivos asociados al edificio con id viejo trama %s.",
							viejoTramaEdificiosDTO.getIdCodigoViejotrama());

	                log.info(msg);
	                mensajes.append(msg).append(" | ");
	            }

	            EdificioEntity destinoEntity = edificioMapper.toEntity(destinoDTO);

	            if (calendarioFestivoEntity != null) {
	                destinoEntity.setCalendarioFestivo(calendarioFestivoEntity);
	            }

	            EdificioEntity guardado = edificioRepository.save(destinoEntity);
	            guardados.add(guardado);

	            logEntity.setIdDestino(guardado.getId());

	            if (mensajes.length() > 0) {
	                // Quita el último " | " si está presente
	                int ultimoPipe = mensajes.lastIndexOf(" | ");
	                if (ultimoPipe == mensajes.length() - 3) {
	                    mensajes.delete(ultimoPipe, mensajes.length());
	                }

	                logEntity.setMensaje(mensajes.toString());
	            }	            

	        } catch (Exception e) {

	            logEntity.setEstado("KO");
	            logEntity.setMensaje(StringUtils.truncate(e.getMessage(), 1000));

	            log.error("Error migrando {} con id viejo trama {}. Excepcion: {}",
	                    TablasOrigen.PRES_EDIFICIOS.getValor(),
	                    viejoTramaEdificiosDTO.getIdCodigoViejotrama(),
	                    e.getMessage());
	        }

	        logMigracionService.registrar(logEntity);
	    }

	    log.info("Migración de edificios completada. Total: {}, OK: {}, KO: {}",
	            viejoTramaEdificiosDTOList.size(),
	            guardados.size(),
	            viejoTramaEdificiosDTOList.size() - guardados.size());
	}
}
