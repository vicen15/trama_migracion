package es.gob.ad.servicios.horizontales.trama.migracion.mapper.unidad;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import es.gob.ad.servicios.horizontales.trama.common.domain.unidad.UnidadDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.unidad.ViejoTramaUnidadDTO;

@Mapper(componentModel = "spring")
public interface ViejoTramaUnidadMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "idUnidad", ignore = true)
    @Mapping(target = "idAmbito", ignore = true)
    @Mapping(source = "tipoUnidad", target = "idTipoUnidad")
    @Mapping(source = "nombre", target = "nombre")
    @Mapping(source = "codigo", target = "codigo")
    @Mapping(target = "fechaBaja", ignore = true)
    UnidadDTO fromViejoTramaDomainToNuevoTramaDomain(ViejoTramaUnidadDTO dto);
}
