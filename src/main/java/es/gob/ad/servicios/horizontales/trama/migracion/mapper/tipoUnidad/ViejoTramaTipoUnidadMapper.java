package es.gob.ad.servicios.horizontales.trama.migracion.mapper.tipoUnidad;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import es.gob.ad.servicios.horizontales.trama.common.domain.unidad.TipoUnidadDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoUnidad.ViejoTramaTipoUnidadDTO;

@Mapper(componentModel = "spring")
public interface ViejoTramaTipoUnidadMapper {

    @Mapping(source = "descripcion", target = "descripcion")
    TipoUnidadDTO fromViejoTramaDomainToNuevoTramaDomain(ViejoTramaTipoUnidadDTO source);
}
