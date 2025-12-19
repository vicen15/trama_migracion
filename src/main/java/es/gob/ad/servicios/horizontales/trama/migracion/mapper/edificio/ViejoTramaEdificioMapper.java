package es.gob.ad.servicios.horizontales.trama.migracion.mapper.edificio;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import es.gob.ad.servicios.horizontales.trama.common.domain.edificio.EdificioDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.edificio.ViejoTramaEdificiosDTO;

@Mapper(componentModel = "spring")
public interface ViejoTramaEdificioMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "idAmbito", ignore = true)
    @Mapping(target = "idCalendarioFestivo", ignore = true)
    @Mapping(target = "nombre", source = "descripcion")
    EdificioDTO fromViejoTramaDomainToNuevoTramaDomain(ViejoTramaEdificiosDTO dto);
    
}
