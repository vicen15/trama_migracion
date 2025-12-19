package es.gob.ad.servicios.horizontales.trama.migracion.mapper.tipoPeticionAmbito;

import java.util.UUID;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import es.gob.ad.servicios.horizontales.trama.common.entity.peticion.tipo.ambito.TipoPeticionAmbitoEntity;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoPeticionAmbito.ViejoTramaTipoPeticionDTO;

@Mapper(componentModel = "spring", imports = {UUID.class})
public interface ViejoTramaTipoPeticionAmbitoMapper {

		@Mapping(target = "id", expression = "java(UUID.randomUUID().toString())")
	    @Mapping(target = "tipoPeticion", ignore = true)
	    @Mapping(target = "ambito", ignore = true)
	    @Mapping(target = "sePuedeSolicitar", ignore = true)
	    @Mapping(target = "debeTenerAdjunto", ignore = true)
	    @Mapping(target = "validarAutorizarActivo", ignore = true)
	    @Mapping(target = "gestorPersonalActivo", ignore = true)
	    @Mapping(target = "informacion", ignore = true)
	    @Mapping(target = "fechaBaja", ignore = true)
    TipoPeticionAmbitoEntity toEntityBase(ViejoTramaTipoPeticionDTO dto);

	@Named("generateUUID")
	default String generateUuid() {
	    return UUID.randomUUID().toString();
	}		
		
}
