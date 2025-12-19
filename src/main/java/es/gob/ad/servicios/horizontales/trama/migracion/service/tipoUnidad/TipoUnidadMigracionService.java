package es.gob.ad.servicios.horizontales.trama.migracion.service.tipoUnidad;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import es.gob.ad.servicios.horizontales.trama.common.domain.unidad.TipoUnidadDTO;
import es.gob.ad.servicios.horizontales.trama.common.entity.unidad.TipoUnidadEntity;
import es.gob.ad.servicios.horizontales.trama.common.mapper.unidad.TipoUnidadMapper;
import es.gob.ad.servicios.horizontales.trama.common.persistance.unidad.TipoUnidadRepository;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoUnidad.ViejoTramaTipoUnidadDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.entity.MigracionRegistroEntity;
import es.gob.ad.servicios.horizontales.trama.migracion.mapper.tipoUnidad.ViejoTramaTipoUnidadMapper;
import es.gob.ad.servicios.horizontales.trama.migracion.service.LogMigracionService;
import es.gob.ad.servicios.horizontales.trama.migracion.service.TablasDestino;
import es.gob.ad.servicios.horizontales.trama.migracion.service.TablasOrigen;
import es.gob.ad.servicios.horizontales.trama.migracion.service.ViejoTramaReaderService;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TipoUnidadMigracionService {

    @Autowired
    private ViejoTramaReaderService viejoTramaReaderService;

    @Autowired
    private ViejoTramaTipoUnidadMapper viejoTramaTipoUnidadMapper;

    @Autowired
    private TipoUnidadMapper tipoUnidadMapper;

    @Autowired
    private TipoUnidadRepository tipoUnidadRepository;

    @Autowired
    private LogMigracionService logMigracionService;

    public void migrarTipoUnidad() {

        List<ViejoTramaTipoUnidadDTO> viejoTramaTipoUnidadDTOList = viejoTramaReaderService.leerTiposUnidades();

        log.info("Número total de {} tipos de unidad leídos.", viejoTramaTipoUnidadDTOList.size());

        List<TipoUnidadEntity> guardados = new ArrayList<>();

        for (ViejoTramaTipoUnidadDTO viejoTramaTipoUnidadDTO : viejoTramaTipoUnidadDTOList) {

            MigracionRegistroEntity logEntity = MigracionRegistroEntity.builder()
                    .tablaOrigen(TablasOrigen.PRES_TIPO_UNIDAD.getValor())
                    .idCodigoOrigen(String.valueOf(viejoTramaTipoUnidadDTO.getIdCodigoViejotrama()))
                    .tablaDestino(TablasDestino.TIPO_UNIDAD.getValor())
                    .estado("OK")
                    .fechaHora(LocalDateTime.now())
                    .build();

            try {
                TipoUnidadDTO destinoDTO = viejoTramaTipoUnidadMapper.fromViejoTramaDomainToNuevoTramaDomain(viejoTramaTipoUnidadDTO);

                TipoUnidadEntity entityDestino = tipoUnidadMapper.toEntity(destinoDTO);

                TipoUnidadEntity guardado = tipoUnidadRepository.save(entityDestino);

                guardados.add(guardado);

                logEntity.setIdDestino(String.valueOf(guardado.getId()));

            } catch (Exception e) {
                logEntity.setEstado("KO");
                logEntity.setMensaje(StringUtils.truncate(e.getMessage(), 1000));

                log.error("Error migrando {} con id viejo trama: {}. Excepción: {}",
                        TablasOrigen.PRES_TIPO_UNIDAD.getValor(),
                        viejoTramaTipoUnidadDTO.getIdCodigoViejotrama(),
                        e.getMessage());
            }

            logMigracionService.registrar(logEntity);
        }

        log.info("Migración de tipos de unidad completada. Total: {}, OK: {}, KO: {}",
                viejoTramaTipoUnidadDTOList.size(),
                guardados.size(),
                viejoTramaTipoUnidadDTOList.size() - guardados.size());
    }
}
