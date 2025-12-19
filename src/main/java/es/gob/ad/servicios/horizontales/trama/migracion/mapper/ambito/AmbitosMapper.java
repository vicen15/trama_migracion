package es.gob.ad.servicios.horizontales.trama.migracion.mapper.ambito;

import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.Named;

import es.gob.ad.servicios.horizontales.trama.common.domain.ambito.AmbitoDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.ambito.ViejoTramaAmbitosDTO;

/**
 * Mapeador entre {@link AmbitoDTO} y {@link ViejoTramaAmbitosDTO}.
 */
@Mapper(componentModel = "spring")
public interface AmbitosMapper {

    @Mappings({
        @Mapping(target = "nombre", source = "nombre"),
        @Mapping(target = "fechaAlta", source = "feCreacion", qualifiedByName = "parseFecha"),
        @Mapping(target = "usuarioWs", source = "codigo"),
        @Mapping(target = "contraseniaWs", source = "password"),
        @Mapping(target = "firmaSolicitar", source = "firmaSolicitar"),
        @Mapping(target = "firmaAutorizar", source = "firmaAutorizar"),
        @Mapping(target = "firmaFichaje", source = "firmaFichaje"),
        @Mapping(target = "fechaLimiteVacaciones", source = "fechaLimiteVacaciones", qualifiedByName = "parseFecha"),
        @Mapping(target = "cortesiaEntrada", source = "tiempoCortesia"),
        @Mapping(target = "cortesiaSalida", source = "tiempoCortesiaSalida"),
        @Mapping(target = "opcionValidarVacaIndependientes", source = "validacionPermisoIncidencia"),
        @Mapping(target = "opcionValidarVacaVerano", source = "validacionPermisoIncidencia"),
        @Mapping(target = "opcionValidarVacaAcumuladas", source = "validacionPermisoIncidencia"),
        @Mapping(target = "opcionValidarFechaLimiteVacaciones", source = "validacionVacacAsuntpart"),
        @Mapping(target = "opcionLicenciaAAPP", source = "opcionLicenciaPropios"),
        @Mapping(target = "horaEmpiezaTarde", source = "horaTarde", qualifiedByName = "parseFecha"),
        @Mapping(target = "avisarAusencias", source = "avisoAusencias"),
        @Mapping(target = "avisarMarcajesImpares", source = "avisoMarcajesImpares"),
        @Mapping(target = "plantillaBolsaConciliacion", source = "docConcilia"),
        @Mapping(target = "numeroPersonasInformeAsincrono", source = "numPersonasBackground"),
        @Mapping(target = "fechaBaja", ignore = true),
        @Mapping(target = "observacion", source = "observacion")
    })
    AmbitoDTO fromViejoTramaDomainToNuevoTramaDomain(ViejoTramaAmbitosDTO viejoTramaAmbitosDTO);

    List<AmbitoDTO> fromViejoTramaDomainToNuevoTramaDomainList(List<ViejoTramaAmbitosDTO> list);
	
    @Named("parseFecha")
    default Date parseFecha(String fecha) {
        if (fecha == null || fecha.trim().isEmpty()) return null;
        try {
        	SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        	return new java.sql.Date(sdf.parse(fecha).getTime());
        } catch (Exception e) {
            return null;
        }
    }
}
