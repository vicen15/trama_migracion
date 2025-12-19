package es.gob.ad.servicios.horizontales.trama.migracion.mapper.tipoHora;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import es.gob.ad.servicios.horizontales.trama.common.domain.tipoHora.TipoHoraDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoHora.ViejoTramaTipoHoraDTO;

/**
 * Mapeador entre {@link TipoHoraDTO} y {@link ViejoTramaTipoHoraDTO}.
 */
@Mapper(componentModel = "spring")
public interface ViejoTramaTipoHoraMapper {

	@Mapping(target = "id", ignore = true)
    @Mapping(source = "codigo", target = "codigo")
    @Mapping(source = "descripcion", target = "descripcion")
    @Mapping(source = "efectiva", target = "efectiva", qualifiedByName = "parseBoolean")
	@Mapping(target = "tiempoMin", ignore = true)
	@Mapping(target = "tiempoMax", ignore = true)
	@Mapping(target = "bloqueTiempo", ignore = true)
	@Mapping(target = "cambioRedondeo", ignore = true)
	@Mapping(target = "idAmbito", ignore = true)
//	@Mapping(target = "fechaBaja", ignore = true)
	@Mapping(target = "obligatorio", ignore = true)
    TipoHoraDTO fromViejoTramaDomaintoNuevoTramaDomain(ViejoTramaTipoHoraDTO viejoTramaTipoHoraDTO);
	
	@Named("parseBoolean")
    default Boolean parseBoolean(Long vble) {
		
		Boolean resultado = false;
		
        if (vble == null) return resultado;
        try {
        	if(vble == 1) {
        		resultado = true;
        	}        	
        } catch (Exception e) {
        	return resultado = false;
        }
        
        return resultado;
    }
}
