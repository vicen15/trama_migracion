package es.gob.ad.servicios.horizontales.trama.migracion.service.ambito;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import es.gob.ad.servicios.horizontales.trama.common.domain.ambito.AmbitoDTO;
import es.gob.ad.servicios.horizontales.trama.common.entity.ambito.AmbitoEntity;
import es.gob.ad.servicios.horizontales.trama.common.mapper.ambito.AmbitoMapper;
import es.gob.ad.servicios.horizontales.trama.common.persistance.ambito.AmbitoRepository;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.ambito.ViejoTramaAmbitosDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.entity.MigracionRegistroEntity;
import es.gob.ad.servicios.horizontales.trama.migracion.mapper.ambito.AmbitosMapper;
import es.gob.ad.servicios.horizontales.trama.migracion.service.LogMigracionService;
import es.gob.ad.servicios.horizontales.trama.migracion.service.TablasDestino;
import es.gob.ad.servicios.horizontales.trama.migracion.service.TablasOrigen;
import es.gob.ad.servicios.horizontales.trama.migracion.service.ViejoTramaReaderService;
import es.gob.ad.servicios.horizontales.trama.migracion.utils.Constants;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AmbitoMigracionService {

	@Autowired
	private ViejoTramaReaderService viejoTramaReaderService;

	@Autowired
	private AmbitosMapper ambitosMapper;

	@Autowired
	private AmbitoMapper ambitoMapper;

	@Autowired
	private AmbitoRepository ambitoRepository;

	@Autowired
	private LogMigracionService logMigracionService;

    public void migrarAmbitos() {
		List<ViejoTramaAmbitosDTO> viejoTramaAmbitosDTOList = viejoTramaReaderService.leerAmbitos();
		
		int totalAmbitos = viejoTramaAmbitosDTOList.size();
		
        log.info("Numero total de {} ámbitos leidos. ", totalAmbitos);
        
        List<ViejoTramaAmbitosDTO> ambitosExcluidos = viejoTramaAmbitosDTOList.stream()
                .filter(a -> a.getNombre().toLowerCase().startsWith("baja"))
                .collect(Collectors.toList());

        ambitosExcluidos.forEach(ambitosExcluido -> {
            MigracionRegistroEntity logEntity = MigracionRegistroEntity.builder()
                    .tablaOrigen(TablasOrigen.AMBITOS.getValor())
                    .tablaDestino(TablasDestino.AMBITO.getValor())
                    .idCodigoOrigen(ambitosExcluido.getIdCodigoViejotrama())
                    .fechaHora(LocalDateTime.now())
                    .estado("KO")
                    .mensaje("Excluido por empezar por la palabra 'baja'")
                    .build();
            logMigracionService.registrar(logEntity);
			log.info("ámbito con id: {} y nombre:'{}' excluido por empezar por la palabra 'baja'",
					ambitosExcluido.getIdCodigoViejotrama(), ambitosExcluido.getNombre());
        });        
        
        viejoTramaAmbitosDTOList.removeAll(ambitosExcluidos);

		log.info("{} ámbitos excluidos por empezar por la palabra 'baja' ", totalAmbitos - viejoTramaAmbitosDTOList.size());
        log.info("Iniciando migración de ámbitos desde trama viejo. Numero total de registros a migrar {}", viejoTramaAmbitosDTOList.size());

        List<AmbitoDTO> ambitoDTOList = viejoTramaAmbitosDTOList.parallelStream()
        		.map(ambitosMapper::fromViejoTramaDomainToNuevoTramaDomain)
				.collect(Collectors.toList());
        
        List<AmbitoEntity> ambitoEntityList = new ArrayList<>(ambitoMapper.toEntities(ambitoDTOList));
        List<AmbitoEntity> ambitoEntityListGuardadas = new ArrayList<>();

        for (int i = 0; i < ambitoEntityList.size(); i++) {
            ViejoTramaAmbitosDTO origen = viejoTramaAmbitosDTOList.get(i);
            MigracionRegistroEntity migracionRegistroEntity = MigracionRegistroEntity.builder()
                    .tablaOrigen(TablasOrigen.AMBITOS.getValor())
                    .tablaDestino(TablasDestino.AMBITO.getValor())
                    .idCodigoOrigen(origen.getIdCodigoViejotrama())
                    .fechaHora(LocalDateTime.now())
                    .estado("OK")
                    .build();

            try {
                AmbitoEntity ambitoEntityGuardado = ambitoRepository.save(ambitoEntityList.get(i));
                ambitoEntityListGuardadas.add(ambitoEntityGuardado);
                migracionRegistroEntity.setIdDestino(ambitoEntityGuardado.getId());
            } catch (Exception e) {
                migracionRegistroEntity.setEstado("KO");
                migracionRegistroEntity.setMensaje(StringUtils.truncate(e.getMessage(), 1000));
				log.error("Error migrando {} con id en viejo trama: {} . Excepcion {}", TablasOrigen.AMBITOS.getValor(), origen.getIdCodigoViejotrama(), e.getMessage());
            }
            logMigracionService.registrar(migracionRegistroEntity);
        }

        log.info("Migración de ámbitos completada. Total: {}, OK: {}, KO: {}",
                viejoTramaAmbitosDTOList.size(),
                ambitoEntityListGuardadas.size(),
                ambitoEntityList.size() - ambitoEntityListGuardadas.size());
    }   
}
