package es.gob.ad.servicios.horizontales.trama.migracion.service;

import java.time.Year;
import java.util.List;
import java.util.stream.Collectors;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import es.gob.ad.servicios.horizontales.trama.migracion.dto.ambito.ViejoTramaAmbitosDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.calendarioFestivo.ViejoTramaCalenEdificioDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.calendarioFestivoEdificio.ViejoTramaCalenFestEdificio;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.edificio.ViejoTramaEdificiosDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoHora.ViejoTramaTipoHoraDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoPermisoIncidenciaAusencia.ViejoTramaListaIncidenciasDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoPermisoIncidenciaAusenciaAmbito.ViejoTramaIncidenciasEfectivosDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoPermisoIncidenciaAusenciaAmbito.ViejoTramaPresIncidenciasDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoPeticionAmbito.ViejoTramaTipoPeticionDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoUnidad.ViejoTramaTipoUnidadDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.turno.ViejoTramaTurnoDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.unidad.ViejoTramaUnidadDTO;

@Service
public class ViejoTramaReaderService {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public ViejoTramaReaderService(@Qualifier("viejoTramaDatasource") DataSource viejoTramaDataSource) {
    	this.jdbcTemplate = new JdbcTemplate(viejoTramaDataSource);
    }
	
	public List<ViejoTramaAmbitosDTO> leerAmbitos() {
		String sql = "SELECT a.*, a.ID_AMBITO AS idCodigoViejotrama FROM AMBITOS a";
		try {
			return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ViejoTramaAmbitosDTO.class));
		} catch (Exception e) {
			throw new RuntimeException("Error leyendo ambitos de viejo trama", e);
		}
	}
	
	public List<ViejoTramaCalenEdificioDTO> leerCalendariosFestivos() {
		String sql = "SELECT c.*, c.ID AS idCodigoViejotrama FROM PRES_CALENEDIFICIO c WHERE c.ANIO=?";
		String anio = Year.now().toString();
		try {
			return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ViejoTramaCalenEdificioDTO.class), anio);
		} catch (Exception e) {
			throw new RuntimeException("Error leyendo Calendarios festivos de viejo trama", e);
		}
	}	
	
//	public List<ViejoTramaCalenEdificioDTO> recuperarCalendariosFestivosByIds(List<String> idsCalendariosFestivos) {
//		String sql = "SELECT c.*, c.ID AS idCodigoViejotrama FROM PRES_CALENEDIFICIO c WHERE c.ID IN ?";
//		try {
//			return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ViejoTramaCalenEdificioDTO.class), idsCalendariosFestivos);
//		} catch (Exception e) {
//			throw new RuntimeException("Error leyendo Calendarios festivos de viejo trama", e);
//		}
//	}
	
	public List<ViejoTramaCalenEdificioDTO> recuperarCalendariosFestivosByIds(List<String> ids) {
	    String placeholders = ids.stream()
	            .map(id -> "?")
	            .collect(Collectors.joining(","));

	    String sql = "SELECT c.*, c.ID AS idCodigoViejotrama FROM PRES_CALENEDIFICIO c " +
	                 "WHERE c.ID IN (" + placeholders + ")";

	    try {
	        return jdbcTemplate.query(sql,
	                new BeanPropertyRowMapper<>(ViejoTramaCalenEdificioDTO.class),
	                ids.toArray());
	    } catch (Exception e) {
	        throw new RuntimeException("Error leyendo Calendarios festivos de viejo trama", e);
	    }
	}

	
	
	public List<ViejoTramaEdificiosDTO> leerEdificios() {
		String sql = "SELECT e.*, e.ID AS idCodigoViejotrama FROM PRES_EDIFICIOS e";
		try {
			return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ViejoTramaEdificiosDTO.class));
		} catch (Exception e) {
			throw new RuntimeException("Error leyendo edificios de viejo trama", e);
		}
	}
	
	public List<ViejoTramaCalenFestEdificio> buscarCalendarioFestivoPorEdificioId(Long idEdificio) {

	    String sql = "SELECT cfe.ID_CALENFESTIVOS AS idCalenFestivos, " +
	             "       cfe.ID_EDIFICIO AS idEdificio, " +
	             "       cfe.ID AS idCodigoViejotrama " +
	             "FROM PRES_CALENFESTEDIFICIO cfe " +
	             "WHERE cfe.ID_EDIFICIO = ?";
	    

	    try {
	        return jdbcTemplate.query(sql,new BeanPropertyRowMapper<>(ViejoTramaCalenFestEdificio.class),idEdificio);
	    } catch (EmptyResultDataAccessException e) {
	        return null;
	    } catch (Exception e) {
	        throw new RuntimeException(
	                "Error buscando calendario festivo para el edificio con ID " + idEdificio, e
	        );
	    }
	}
	
	public List<ViejoTramaTipoUnidadDTO> leerTiposUnidades() {
		String sql = "SELECT tu.*, tu.ID AS idCodigoViejotrama FROM PRES_TIPO_UNIDAD tu";
		try {
			return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ViejoTramaTipoUnidadDTO.class));
		} catch (Exception e) {
			throw new RuntimeException("Error leyendo tipos de unidades de viejo trama", e);
		}
	}
	

	public List<ViejoTramaUnidadDTO> leerUnidades() {
		String sql = "SELECT u.*, u.CODIGO AS idCodigoViejotrama FROM PRES_UNIDADES u";
		try {
			return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ViejoTramaUnidadDTO.class));
		} catch (Exception e) {
			throw new RuntimeException("Error leyendo unidades de viejo trama", e);
		}
	}
	
	public List<ViejoTramaTipoHoraDTO> leerTiposHora() {
		String sql = "SELECT th.*, th.ID AS idCodigoViejotrama FROM PRES_TIPO_HORAS th";
		try {
			return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ViejoTramaTipoHoraDTO.class));
		} catch (Exception e) {
			throw new RuntimeException("Error leyendo tipos de hora de viejo trama", e);
		}
	}
	
	public List<ViejoTramaTurnoDTO> leerTurnos() {
		String sql = "SELECT t.*, t.ID AS idCodigoViejotrama FROM PRES_TURNOS t";
		try {
			return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ViejoTramaTurnoDTO.class));
		} catch (Exception e) {
			throw new RuntimeException("Error leyendo turnos de viejo trama", e);
		}
	}

	public List<ViejoTramaPresIncidenciasDTO> leerPresIncidencias() {
	    String sql = "SELECT pi.ID AS idCodigoViejotrama, pi.ID_AMBITO, pi.DURACION, pi.COD_INCIDENCIA, pi.DESCRIPCION, pi.ABREVIATURA, " +
		        "pi.LG_EJERCICIO, pi.LG_EFECTIVA, pi.EDITABLE, pi.SOLICITABLE, pi.CREADA, pi.ADJUNTO, pi.DETALLE, pi.ID_COLUMNA_ABSENTISMO " +
		        "FROM PRES_INCIDENCIAS pi";
	    try {
	        //return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ViejoTramaPresIncidenciasDTO.class));
			return jdbcTemplate.query(sql, (rs, i) -> {
			    ViejoTramaPresIncidenciasDTO dto = new ViejoTramaPresIncidenciasDTO();
			    dto.setIdCodigoViejotrama(String.valueOf(rs.getLong("idCodigoViejotrama")));
			    dto.setIdAmbito(rs.getLong("ID_AMBITO"));
			    dto.setDuracion(rs.getLong("DURACION"));
			    dto.setCodIncidencia(rs.getString("COD_INCIDENCIA"));
			    dto.setDescripcion(rs.getString("DESCRIPCION"));
			    dto.setAbreviatura(rs.getString("ABREVIATURA"));
			    dto.setLgEjercicio(rs.getInt("LG_EJERCICIO"));
			    dto.setLgEfectiva(rs.getInt("LG_EFECTIVA"));
			    dto.setEditable(rs.getInt("EDITABLE"));
			    dto.setSolicitable(rs.getInt("SOLICITABLE"));
			    dto.setCreada(rs.getInt("CREADA"));
			    dto.setAdjunto(rs.getInt("ADJUNTO"));
			    dto.setDetalle(rs.getString("DETALLE"));
			    dto.setIdColumnaAbsentismo(rs.getLong("ID_COLUMNA_ABSENTISMO"));
			    return dto;
			});			    	
	    } catch (Exception e) {
	        throw new RuntimeException("Error leyendo Pres_incidencias de viejo trama", e);
	    }
		

	}	
	
	public List<ViejoTramaIncidenciasEfectivosDTO> leerIncidenciasEfectivos() {
	    String sql = "SELECT ie.*, ie.ID AS idCodigoViejotrama FROM INCIDENCIAS_EFECTIVOS ie";
	    try {
	        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ViejoTramaIncidenciasEfectivosDTO.class));
	    } catch (Exception e) {
	        throw new RuntimeException("Error leyendo incidencias_efectivos de viejo trama", e);
	    }
	}	

	public List<ViejoTramaListaIncidenciasDTO> leerListaIncidencias() {
	    String sql = "SELECT li.*, li.COD_INCIDENCIA AS idCodigoViejotrama FROM LISTA_INCIDENCIAS li";
	    try {
	        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ViejoTramaListaIncidenciasDTO.class));
	    } catch (Exception e) {
	        throw new RuntimeException("Error leyendo lista_incidencias de viejo trama", e);
	    }
	}

	public List<ViejoTramaTipoPeticionDTO> leerTiposPeticion() {
	    String sql = "SELECT tp.ID AS idCodigoViejotrama, tp.DESCRIPCION FROM TIPO_PETICION tp";

	    try {
	        return jdbcTemplate.query(
	            sql,
	            new BeanPropertyRowMapper<>(ViejoTramaTipoPeticionDTO.class)
	        );
	    } catch (Exception e) {
	        throw new RuntimeException("Error leyendo TIPO_PETICION de viejo trama", e);
	    }
	}

	
}
