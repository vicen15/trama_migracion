package es.gob.ad.servicios.horizontales.trama.migracion.mapper.tipoPermisoIncidenciaAusenciaAmbito;

import java.time.LocalDate;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import es.gob.ad.servicios.horizontales.trama.common.domain.ausencia.ambito.tipo.TipoAusenciaAmbitoDTO;
import es.gob.ad.servicios.horizontales.trama.common.domain.incidencia.tipoIncidenciaAmbito.TipoIncidenciaAmbitoDTO;
import es.gob.ad.servicios.horizontales.trama.common.domain.permiso.ambito.tipo.TipoPermisoAmbitoDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoPermisoIncidenciaAusenciaAmbito.ViejoTramaPresIncidenciasDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Mapper(componentModel = "spring")
public interface ViejoTramaPresIncidenciasMapper {

	@Data
	@Builder
	@AllArgsConstructor
	@NoArgsConstructor
	class CommonFieldsDTO {
		private String descripcion;
		private Boolean esTiempoComputable;
		private Boolean sePuedeSolicitar;
		private Boolean debeTenerAdjunto;
		private String informacion;
		private LocalDate fechaBaja;
	}

	// ----------- CAMPOS COMUNES → DTO PARCIAL -----------
	@Mapping(target = "descripcion", source = "descripcion")
	@Mapping(target = "esTiempoComputable", source = "lgEfectiva", qualifiedByName = "integerToBoolean")
	@Mapping(target = "sePuedeSolicitar", source = "solicitable", qualifiedByName = "integerToBoolean")
	@Mapping(target = "debeTenerAdjunto", source = "adjunto", qualifiedByName = "integerToBoolean")
	@Mapping(target = "informacion", source = "detalle")
	@Mapping(target = "fechaBaja",expression = "java(dto.getCreada() != null && dto.getCreada() == 1 ? java.time.LocalDate.now() : null)")
	
	CommonFieldsDTO mapCommonFields(ViejoTramaPresIncidenciasDTO dto);
	
	// -------------------------------------------------------------
	// PERMISO
	// -------------------------------------------------------------
	default TipoPermisoAmbitoDTO fromViejoTramaDomainToNuevoTramaDomainPermiso(ViejoTramaPresIncidenciasDTO viejoTramaPresIncidenciasDTO) {

		CommonFieldsDTO commonFieldsDTO = mapCommonFields(viejoTramaPresIncidenciasDTO);

		return TipoPermisoAmbitoDTO.builder().descripcion(commonFieldsDTO.getDescripcion())
				.esTiempoComputable(commonFieldsDTO.getEsTiempoComputable()).sePuedeSolicitar(commonFieldsDTO.getSePuedeSolicitar())
				.debeTenerAdjunto(commonFieldsDTO.getDebeTenerAdjunto()).informacion(commonFieldsDTO.getInformacion())
				.fechaBaja(commonFieldsDTO.getFechaBaja())
				// Propios del tipo Permiso (relleno estándar)
				.build();
	}

	// -------------------------------------------------------------
	// INCIDENCIA
	// -------------------------------------------------------------
	default TipoIncidenciaAmbitoDTO fromViejoTramaDomainToNuevoTramaDomainIncidencia(ViejoTramaPresIncidenciasDTO viejoTramaPresIncidenciasDTO) {

		CommonFieldsDTO commonFieldsDTO = mapCommonFields(viejoTramaPresIncidenciasDTO);

		return TipoIncidenciaAmbitoDTO.builder().descripcion(commonFieldsDTO.getDescripcion())
				.esTiempoComputable(commonFieldsDTO.getEsTiempoComputable()).sePuedeSolicitar(commonFieldsDTO.getSePuedeSolicitar())
				.debeTenerAdjunto(commonFieldsDTO.getDebeTenerAdjunto()).informacion(commonFieldsDTO.getInformacion())
				.fechaBaja(commonFieldsDTO.getFechaBaja())
				.build();
	}

	// -------------------------------------------------------------
	// AUSENCIA
	// -------------------------------------------------------------
	default TipoAusenciaAmbitoDTO fromViejoTramaDomainToNuevoTramaDomainAusencia(ViejoTramaPresIncidenciasDTO viejoTramaPresIncidenciasDTO) {

		CommonFieldsDTO commonFieldsDTO = mapCommonFields(viejoTramaPresIncidenciasDTO);

		return TipoAusenciaAmbitoDTO.builder().descripcion(commonFieldsDTO.getDescripcion())
				.esTiempoComputable(commonFieldsDTO.getEsTiempoComputable()).sePuedeSolicitar(commonFieldsDTO.getSePuedeSolicitar())
				.debeTenerAdjunto(commonFieldsDTO.getDebeTenerAdjunto()).informacion(commonFieldsDTO.getInformacion())
				.creadaPorOrganismo(viejoTramaPresIncidenciasDTO.getCreada() != null && viejoTramaPresIncidenciasDTO.getCreada() == 1)
				.fechaBaja(commonFieldsDTO.getFechaBaja())
				.build();
	}
	
	@Named("integerToBoolean")
	default Boolean mapIntegerToBoolean(Integer value) {
	    return value != null && value == 1;
	}
}
