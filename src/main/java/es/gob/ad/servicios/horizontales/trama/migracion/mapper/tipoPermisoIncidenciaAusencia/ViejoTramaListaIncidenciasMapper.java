package es.gob.ad.servicios.horizontales.trama.migracion.mapper.tipoPermisoIncidenciaAusencia;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import es.gob.ad.servicios.horizontales.trama.common.domain.ausencia.tipo.TipoAusenciaDTO;
import es.gob.ad.servicios.horizontales.trama.common.domain.incidencia.tipo.TipoIncidenciaDTO;
import es.gob.ad.servicios.horizontales.trama.common.domain.permiso.tipo.TipoPermisoDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoPermisoIncidenciaAusencia.ViejoTramaListaIncidenciasDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Mapper(componentModel = "spring")
public interface ViejoTramaListaIncidenciasMapper {

	@Data
	@Builder
	@AllArgsConstructor
	@NoArgsConstructor
	class CommonFieldsDTO {

	    private String codigo;
	    private String descripcion;
	    private Boolean comprobarPlazo;
	    private Boolean esTiempoComputable;
	    private Boolean sePuedeSolicitar;
	    private Boolean debeTenerAdjunto;
	}	
	
    // ----------- CAMPOS COMUNES → DTO PARCIAL -----------
    @Mapping(target = "codigo", ignore = true)
    @Mapping(target = "descripcion", source = "tipoIncidencia")
    @Mapping(target = "comprobarPlazo", expression = "java(dto.getComprobarPlazo() != null && dto.getComprobarPlazo() == 1)")
    @Mapping(target = "esTiempoComputable", expression = "java(dto.getEfectiva() != null && dto.getEfectiva() == 1)")
    @Mapping(target = "sePuedeSolicitar", expression = "java(dto.getSolicitable() != null && dto.getSolicitable() == 1)")
    @Mapping(target = "debeTenerAdjunto", expression = "java(dto.getAdjunto() != null && dto.getAdjunto() == 1)")
    CommonFieldsDTO mapCommonFields(ViejoTramaListaIncidenciasDTO dto);


    // ----------- PERMISO -----------
    default TipoPermisoDTO fromViejoTramaDomainToNuevoTramaDomainPermiso(ViejoTramaListaIncidenciasDTO viejoTramaListaIncidenciasDTO) {
        CommonFieldsDTO commonFieldsDTO = mapCommonFields(viejoTramaListaIncidenciasDTO);

        return TipoPermisoDTO.builder()
                .comprobarPlazo(commonFieldsDTO.getComprobarPlazo())
                .esTiempoComputable(commonFieldsDTO.getEsTiempoComputable())
                .sePuedeSolicitar(commonFieldsDTO.getSePuedeSolicitar())
                .debeTenerAdjunto(commonFieldsDTO.getDebeTenerAdjunto())
                .descripcion(commonFieldsDTO.getDescripcion())
                //Acordado con Noelia que idAbsentismo se dejara a null y se rellenara manualmente despues de haber migrado
                .build();
    }


    // ----------- INCIDENCIA -----------
    default TipoIncidenciaDTO fromViejoTramaDomainToNuevoTramaDomainIncidencia(ViejoTramaListaIncidenciasDTO viejoTramaListaIncidenciasDTO) {
        CommonFieldsDTO commonFieldsDTO = mapCommonFields(viejoTramaListaIncidenciasDTO);

        return TipoIncidenciaDTO.builder()
                .comprobarPlazo(commonFieldsDTO.getComprobarPlazo())
                .esTiempoComputable(commonFieldsDTO.getEsTiempoComputable())
                .sePuedeSolicitar(commonFieldsDTO.getSePuedeSolicitar())
                .debeTenerAdjunto(commonFieldsDTO.getDebeTenerAdjunto())
                .descripcion(commonFieldsDTO.getDescripcion())
                .build();
    }


    // ----------- AUSENCIA -----------
    default TipoAusenciaDTO fromViejoTramaDomainToNuevoTramaDomainAusencia(ViejoTramaListaIncidenciasDTO viejoTramaListaIncidenciasDTO) {
        CommonFieldsDTO commonFieldsDTO = mapCommonFields(viejoTramaListaIncidenciasDTO);

        return TipoAusenciaDTO.builder()
                .comprobarPlazo(commonFieldsDTO.getComprobarPlazo())
                .esTiempoComputable(commonFieldsDTO.getEsTiempoComputable())
                .sePuedeSolicitar(commonFieldsDTO.getSePuedeSolicitar())
                .debeTenerAdjunto(commonFieldsDTO.getDebeTenerAdjunto())
                .creadaPorOrganismos(viejoTramaListaIncidenciasDTO.getCrearAmbito() != null && viejoTramaListaIncidenciasDTO.getCrearAmbito() == 1)
                .descripcion(commonFieldsDTO.getDescripcion())
                //Acordado con Noelia que idAbsentismo se dejara a null y se rellenara manualmente despues de haber migrado
                .build();
    }
}
