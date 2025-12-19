package es.gob.ad.servicios.horizontales.trama.migracion.mapper.turno;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import es.gob.ad.servicios.horizontales.trama.common.domain.turno.TurnoDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.turno.ViejoTramaTurnoDTO;

/**
 * Mapeador entre {@link TurnoDTO} y {@link ViejoTramaTurnoDTO}.
 */
@Mapper(componentModel = "spring")
public interface ViejoTramaTurnoMapper {

	@Mapping(target = "id", ignore = true)
    @Mapping(source = "codigo", target = "codigo")
    @Mapping(source = "descripcion", target = "descripcion")
    @Mapping(source = "turnoVeinticuatroHoras", target = "turnoVeinticuatroHoras", qualifiedByName = "parseBoolean")
	@Mapping(source = "festivo", target = "festivo", qualifiedByName = "parseBoolean")
	@Mapping(source = "tiempo", target = "tiempo", qualifiedByName = "parseTiempo")
	@Mapping(source = "idAmbito", target = "idAmbito", qualifiedByName = "parseLong")
	@Mapping(target = "fechaBaja", ignore = true)
    TurnoDTO fromViejoTramaDomaintoNuevoTramaDomain(ViejoTramaTurnoDTO viejoTramaTurnoDTO);
	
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
	
	
	@Named("parseTiempo")
	public static LocalTime parseTiempo(String tiempo) {
		
		LocalTime tiempoFormateado = null;

	    if (!(tiempo == null || tiempo.isBlank())) {
        
		    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
	
		    try {
		    	
		    	tiempoFormateado = LocalDateTime.parse(tiempo, fmt).toLocalTime();

		    } catch (Exception e) {
		    	tiempoFormateado = null;
		    }
	    }
	 
	    return tiempoFormateado; 

	}
	 
	
	@Named("parseLong")
    default String parseLong(Long id) {
		
		return id == null ? null : id.toString();
    }
}
