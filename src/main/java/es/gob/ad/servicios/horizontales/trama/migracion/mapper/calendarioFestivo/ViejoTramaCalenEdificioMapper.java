package es.gob.ad.servicios.horizontales.trama.migracion.mapper.calendarioFestivo;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import es.gob.ad.servicios.horizontales.trama.common.domain.calendario.calendarioFestivo.CalendarioFestivoDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.calendarioFestivo.ViejoTramaCalenEdificioDTO;

@Mapper(componentModel = "spring")
public interface ViejoTramaCalenEdificioMapper {

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "nombre", source = "nombre")
	@Mapping(target = "descripcion", source = "descripcion")
	@Mapping(target = "idAmbito", ignore = true)
	@Mapping(target = "fechaBaja", ignore = true)
	CalendarioFestivoDTO fromViejoTramaDomainToNuevoTramaDomain(ViejoTramaCalenEdificioDTO dto);

}
