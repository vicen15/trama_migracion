package es.gob.ad.servicios.horizontales.trama.migracion.service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import jakarta.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import es.gob.ad.servicios.horizontales.trama.common.persistance.ausencia.tipo.TipoAusenciaRepository;
import es.gob.ad.servicios.horizontales.trama.common.persistance.incidencia.tipo.TipoIncidenciaRepository;
import es.gob.ad.servicios.horizontales.trama.common.persistance.permiso.tipo.TipoPermisoRepository;
import es.gob.ad.servicios.horizontales.trama.migracion.entity.MigracionRegistroEntity;
import es.gob.ad.servicios.horizontales.trama.migracion.utils.Constants;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MigracionHelperService {

    private final LogMigracionService logMigracionService;

    private final TipoPermisoRepository tipoPermisoRepository;
    
    private final TipoIncidenciaRepository tipoIncidenciaRepository;
    
    private final TipoAusenciaRepository tipoAusenciaRepository;
    
    public static record TipoInfo(String descripcion, Long tipoDuracion) {}
    
    /**
     * Genera un nuevo código basado en el valor máximo existente
     * en la tabla correspondiente
     */
    public synchronized String recuperarSiguienteCodigoParaTipo(String tipo) {

        // Validación de tipo
        if (!tipo.equals(Constants.PREFIJO_CODIGO_TIPO_PERMISO)
                && !tipo.equals(Constants.PREFIJO_CODIGO_TIPO_INCIDENCIA)
                && !tipo.equals(Constants.PREFIJO_CODIGO_TIPO_AUSENCIA)) {
            throw new IllegalArgumentException("Tipo no soportado para generación de código: " + tipo);
        }

        Integer maxCodigo = obtenerMaxCodigoPorTipo(tipo);

        int siguiente = (maxCodigo == null) ? 1 : (maxCodigo + 1);
        return tipo + String.format("%04d", siguiente);

    }
    
    private Integer obtenerMaxCodigoPorTipo(String tipo) {

        return switch (tipo) {
            case Constants.PREFIJO_CODIGO_TIPO_PERMISO ->
            		tipoPermisoRepository.findMaxNumericSuffixByPrefix(Constants.PREFIJO_CODIGO_TIPO_PERMISO);

            case Constants.PREFIJO_CODIGO_TIPO_INCIDENCIA ->
            		tipoIncidenciaRepository.findMaxNumericSuffixByPrefix(Constants.PREFIJO_CODIGO_TIPO_INCIDENCIA);

            case Constants.PREFIJO_CODIGO_TIPO_AUSENCIA ->
                    tipoAusenciaRepository.findMaxNumericSuffixByPrefix(Constants.PREFIJO_CODIGO_TIPO_AUSENCIA);

            default -> null;
        };
    }
    
    /**
     * Devuelve la lista de IDs de registros NO migrados para una tabla origen.
     */
    public List<String> recuperarIdsNoMigrados(String tablaOrigen) {
        return logMigracionService
                .recuperarMigracionPorEstadoYOrigen(Constants.KO, tablaOrigen)
                .stream()
                .map(MigracionRegistroEntity::getIdCodigoOrigen)
                .collect(Collectors.toList());
    }

    /**
     * Devuelve la lista de IDs de registros migrados OK para una tabla origen.
     */
    public List<String> recuperarIdsMigradosOk(String tablaOrigen) {
        return logMigracionService
                .recuperarMigracionPorEstadoYOrigen(Constants.OK, tablaOrigen)
                .stream()
                .map(MigracionRegistroEntity::getIdCodigoOrigen)
                .collect(Collectors.toList());
    }

    /**
     * Version genérica para cualquier estado.
     */
    public List<String> recuperarIdsPorEstadoYOrigen(String estado, String tablaOrigen) {
        return logMigracionService
                .recuperarMigracionPorEstadoYOrigen(estado, tablaOrigen)
                .stream()
                .map(MigracionRegistroEntity::getIdCodigoOrigen)
                .collect(Collectors.toList());
    }
    
    public void actualizarMensajeLogMigracionPorIdCodigoDestinoYTablaOrigen(String idCodigoDestino, String tablaOrigen, String mensaje) {
		MigracionRegistroEntity migracionRegistroEntity = logMigracionService.recuperarPorIdCodigoDestinoYTablaOrigen(idCodigoDestino, tablaOrigen);
		migracionRegistroEntity.setMensaje(StringUtils.truncate(mensaje, 1000));
		logMigracionService.registrar(migracionRegistroEntity);
    }
    


    // -------------------------------
    // CÓDIGOS DE DURACIÓN
    // -----------------------------

    public static final Long ID_TIPO_DURACION_HORARIA = 1L;
    public static final Long ID_TIPO_DURACION_DIARIA = 2L;
    public static final Long ID_TIPO_DURACION_HORARIA_DIARIA = 3L;
    
	/*
	 * ========================================================= DESCRIPCIONES
	 * =========================================================
	 */
    
    
	public final Map<String, TipoInfo> TIPOS_PERMISOS_INFO = Map.ofEntries(
			Map.entry("026", new TipoInfo("Lactancia", ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("031", new TipoInfo("Deber inexcusable",ID_TIPO_DURACION_HORARIA_DIARIA)), 
			Map.entry("032", new TipoInfo("Licencia por asuntos propios (sin sueldo)",ID_TIPO_DURACION_HORARIA)),
			Map.entry("033", new TipoInfo("Examen final o prueba definitiva de aptitud",ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("034", new TipoInfo("Matrimonio o registro o pareja de hecho",ID_TIPO_DURACION_DIARIA)), 
			Map.entry("035", new TipoInfo("Traslado de domicilio",ID_TIPO_DURACION_DIARIA)),
			Map.entry("036", new TipoInfo("Fallecimiento",ID_TIPO_DURACION_DIARIA)),
			Map.entry("038", new TipoInfo("Progenitor diferente de la madre biológica por nacimiento, guarda con fines de adopción,…",ID_TIPO_DURACION_DIARIA)),
			Map.entry("040", new TipoInfo("Incorporación a otro Cuerpo o Escala",ID_TIPO_DURACION_DIARIA)),
			Map.entry("050", new TipoInfo("Hijo prematuro o neonato hospitalizado",ID_TIPO_DURACION_DIARIA)), 
			Map.entry("051", new TipoInfo("Actividad sindical",ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("058", new TipoInfo("Deber inexcusable",ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("064", new TipoInfo("Licencia por estudios sobre función pública (curso selectivo o período de prácticas)",ID_TIPO_DURACION_DIARIA)),
			Map.entry("075", new TipoInfo("Adopción, guarda con fines de adopción, o acogimiento",ID_TIPO_DURACION_DIARIA)),
			Map.entry("076", new TipoInfo("Cursos de perfeccionamiento profesional (no retribuido)",ID_TIPO_DURACION_DIARIA)),
			Map.entry("077", new TipoInfo("Cursos de perfeccionamiento profesional (40 horas/año)",ID_TIPO_DURACION_DIARIA)), 
			Map.entry("078", new TipoInfo("Lactancia",ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("079", new TipoInfo("Días por asuntos particulares",ID_TIPO_DURACION_DIARIA)), 
			Map.entry("080", new TipoInfo("Vacaciones",ID_TIPO_DURACION_DIARIA)),
			Map.entry("082", new TipoInfo("Actividad sindical",ID_TIPO_DURACION_HORARIA_DIARIA)), 
			Map.entry("084", new TipoInfo("Examen final o prueba definitiva de aptitud",ID_TIPO_DURACION_HORARIA_DIARIA)),
			//Map.entry("087", new TipoInfo("Accidente o enfermedad graves, hospitalización o intervención quirúrgica sin hospitalización",ID_TIPO_DURACION_DIARIA)),
			Map.entry("201", new TipoInfo("Permiso retribuido durante estado de gestación",ID_TIPO_DURACION_DIARIA)),
			Map.entry("207", new TipoInfo("Nacimiento madre biológica",ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("213", new TipoInfo("Exámenes prenatales, preparación al parto, trámites preceptivos para adopción",ID_TIPO_DURACION_DIARIA)),
			Map.entry("214", new TipoInfo("Permiso electoral",ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("220", new TipoInfo("Permiso electoral",ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("240", new TipoInfo("Formación de reservistas voluntarios",ID_TIPO_DURACION_DIARIA)),
			Map.entry("241", new TipoInfo("Violencia de género",ID_TIPO_DURACION_DIARIA)),
			Map.entry("243", new TipoInfo("Accidente o enfermedad graves, hospitalización o intervención quirúrgica sin hospitalización",ID_TIPO_DURACION_DIARIA)),
			Map.entry("244", new TipoInfo("Permiso parental",ID_TIPO_DURACION_DIARIA)),
			Map.entry("245", new TipoInfo("Permiso por causa de fuerza mayor",ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("246", new TipoInfo("Permiso por causa de fuerza mayor",ID_TIPO_DURACION_HORARIA_DIARIA)));

	public final Map<String, TipoInfo> TIPOS_AUSENCIAS_INFO = Map.ofEntries(
			Map.entry("004", new TipoInfo("Horas de compensación por trabajo extra",ID_TIPO_DURACION_HORARIA_DIARIA)), 
			Map.entry("007", new TipoInfo("Servicio oficial",ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("008", new TipoInfo("Servicio oficial",ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("009", new TipoInfo("Curso oficial",ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("021", new TipoInfo("Consulta, prueba o tratamientos médicos",ID_TIPO_DURACION_HORARIA)),
			Map.entry("022", new TipoInfo("Ausencia por causa de enfermedad sin incapacidad temporal",ID_TIPO_DURACION_DIARIA)),
			Map.entry("023", new TipoInfo("Incapacidad Temporal, riesgo durante el embarazo, riesgo durante la lactancia natural",ID_TIPO_DURACION_DIARIA)),
			Map.entry("024", new TipoInfo("Consulta, prueba o tratamientos médicos",ID_TIPO_DURACION_HORARIA)),
			Map.entry("039", new TipoInfo("Ausencia autorizada",ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("044", new TipoInfo("Consulta, prueba o tratamientos médicos",ID_TIPO_DURACION_HORARIA)),
			Map.entry("046", new TipoInfo("Curso oficial",ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("074", new TipoInfo("Reuniones/ausencias relac. atención hijos con discapacidad",ID_TIPO_DURACION_HORARIA)),
			Map.entry("081", new TipoInfo("Teletrabajo",ID_TIPO_DURACION_HORARIA_DIARIA)), 
			Map.entry("083", new TipoInfo("Teletrabajo",ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("085", new TipoInfo("Ausencia autorizada",ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("086", new TipoInfo("Ausencia por enfermedad (no remunerada)",ID_TIPO_DURACION_DIARIA)),
			Map.entry("087", new TipoInfo("Ausencia por enfermedad, situación excepcional",ID_TIPO_DURACION_HORARIA)),
			Map.entry("088", new TipoInfo("Servicio oficial",ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("203", new TipoInfo("Horas de ausencia de la bolsa de conciliación",ID_TIPO_DURACION_HORARIA)),
			Map.entry("204", new TipoInfo("Horas de recuperación de la bolsa de conciliación",ID_TIPO_DURACION_HORARIA)),
			Map.entry("205", new TipoInfo("Huelga",ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("206", new TipoInfo("Huelga",ID_TIPO_DURACION_HORARIA_DIARIA)), 
			Map.entry("208", new TipoInfo("Excedencia",ID_TIPO_DURACION_DIARIA)), 
			Map.entry("209", new TipoInfo("Excedencia",ID_TIPO_DURACION_DIARIA)),
			Map.entry("210", new TipoInfo("Excedencia",ID_TIPO_DURACION_DIARIA)), 
			Map.entry("211", new TipoInfo("Plazo posesorio",ID_TIPO_DURACION_DIARIA)),
			Map.entry("212", new TipoInfo("Suspensión de funciones o cese",ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("215", new TipoInfo("Comisión de servicios",ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("216", new TipoInfo("Comisión de servicios",ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("217", new TipoInfo("Horas a añadir a la bolsa de compensación por trabajo extra",ID_TIPO_DURACION_HORARIA_DIARIA)),
			Map.entry("306", new TipoInfo("Jubilación parcial",ID_TIPO_DURACION_DIARIA)));

	public final Map<String, TipoInfo> TIPOS_INCIDENCIAS_INFO = Map.ofEntries(
			Map.entry("005", new TipoInfo("Olvido de fichaje (solo hora que no fichó)",ID_TIPO_DURACION_HORARIA)),
			Map.entry("006", new TipoInfo("Olvido de fichaje (solo hora que no fichó)",ID_TIPO_DURACION_HORARIA)),
			Map.entry("020", new TipoInfo("Olvido de fichaje (solo hora que no fichó)",ID_TIPO_DURACION_HORARIA)),
			Map.entry("057", new TipoInfo("Imposibilidad de fichaje por causas ajenas al empleado",ID_TIPO_DURACION_HORARIA)),
			Map.entry("202", new TipoInfo("Eliminar fichaje",ID_TIPO_DURACION_HORARIA)));

	
	public TipoInfo getInfo(String codigo, TablasDestino tabla) {
	    return switch (tabla) {
	        case TIPO_PERMISO -> TIPOS_PERMISOS_INFO.get(codigo);
	        case TIPO_AUSENCIA -> TIPOS_AUSENCIAS_INFO.get(codigo);
	        case TIPO_INCIDENCIA -> TIPOS_INCIDENCIAS_INFO.get(codigo);
	        default -> throw new IllegalArgumentException("Unexpected tabla destino: " + tabla);
	    };
	}	
	
	public TipoInfo resolveTipoInfo(String codigo) {

	    if (TIPOS_PERMISOS_INFO.containsKey(codigo)) {
	        return TIPOS_PERMISOS_INFO.get(codigo);
	    }

	    if (TIPOS_AUSENCIAS_INFO.containsKey(codigo)) {
	        return TIPOS_AUSENCIAS_INFO.get(codigo);
	    }

	    if (TIPOS_INCIDENCIAS_INFO.containsKey(codigo)) {
	        return TIPOS_INCIDENCIAS_INFO.get(codigo);
	    }

	    return null;
	}

	
    // ==========================================================
    // ENUM: AUSENCIAS
    // ==========================================================

	@Getter
	public enum EquivalenciasAusenciasGrupo {
	    GRUPO_1(List.of("009", "046")),
	    GRUPO_2(List.of("007", "008", "088")),
	    GRUPO_3(List.of("021", "024", "044")),
	    GRUPO_4(List.of("039", "085")),
	    GRUPO_5(List.of("081", "083")),
	    GRUPO_6(List.of("205", "206")),
	    GRUPO_7(List.of("208", "209", "210")),
	    GRUPO_8(List.of("215", "216")),
	    GRUPO_9(List.of("087", "021"));

	    private final List<String> codigos;

	    EquivalenciasAusenciasGrupo(List<String> codigos) {
	        this.codigos = codigos;
	    }
	}	
    // ==========================================================
    // ENUM: PERMISOS
    // ==========================================================

	@Getter
	public enum EquivalenciasPermisosGrupo {
	    GRUPO_1(List.of("031", "058")),
	    GRUPO_2(List.of("033", "084")),
	    GRUPO_3(List.of("214", "220")),
	    GRUPO_4(List.of("245", "246")),
	    GRUPO_5(List.of("051", "082")),
	    GRUPO_6(List.of("078", "026"));

	    private final List<String> codigos;

	    EquivalenciasPermisosGrupo(List<String> codigos) {
	        this.codigos = codigos;
	    }
	}
    // ==========================================================
    // ENUM: INCIDENCIAS
    // ==========================================================

	@Getter
	public enum EquivalenciasIncidenciasGrupo {
	    GRUPO_1(List.of("005", "006", "020"));

	    private final List<String> codigos;

	    EquivalenciasIncidenciasGrupo(List<String> codigos) {
	        this.codigos = codigos;
	    }
	}

    // ==========================================================
    // MAPAS PARA LOOKUP RÁPIDO (O(1))
    // ==========================================================

    private final Map<String, EquivalenciasAusenciasGrupo> lookupAusencias = new HashMap<>();
    private final Map<String, EquivalenciasPermisosGrupo> lookupPermisos = new HashMap<>();
    private final Map<String, EquivalenciasIncidenciasGrupo> lookupIncidencias = new HashMap<>();

    // ==========================================================
    // INICIALIZACIÓN DE MAPAS
    // ==========================================================

    @PostConstruct
    public void init() {

        for (EquivalenciasAusenciasGrupo grupo : EquivalenciasAusenciasGrupo.values()) {
            grupo.getCodigos().forEach(c -> lookupAusencias.put(c, grupo));
        }

        for (EquivalenciasPermisosGrupo grupo : EquivalenciasPermisosGrupo.values()) {
            grupo.getCodigos().forEach(c -> lookupPermisos.put(c, grupo));
        }

        for (EquivalenciasIncidenciasGrupo grupo : EquivalenciasIncidenciasGrupo.values()) {
            grupo.getCodigos().forEach(c -> lookupIncidencias.put(c, grupo));
        }
    }

    // ==========================================================
    // MÉTODOS PÚBLICOS
    // ==========================================================

    public Optional<EquivalenciasAusenciasGrupo> getGrupoAusencia(String codigo) {
        return Optional.ofNullable(lookupAusencias.get(codigo));
    }

    public Optional<EquivalenciasPermisosGrupo> getGrupoPermiso(String codigo) {
        return Optional.ofNullable(lookupPermisos.get(codigo));
    }

    public Optional<EquivalenciasIncidenciasGrupo> getGrupoIncidencia(String codigo) {
        return Optional.ofNullable(lookupIncidencias.get(codigo));
    }

    public boolean perteneceAusencia(String codigo) {
        return lookupAusencias.containsKey(codigo);
    }

    public boolean pertenecePermiso(String codigo) {
        return lookupPermisos.containsKey(codigo);
    }

    public boolean perteneceIncidencia(String codigo) {
        return lookupIncidencias.containsKey(codigo);
    }

    // ==========================================================
    // COMPATIBILIDAD: PARA TU MÉTODO debeMigrarse()
    // ==========================================================

    public final List<List<String>> TIPOS_AUSENCIAS_EQUIVALENCIAS =
            Arrays.stream(EquivalenciasAusenciasGrupo.values())
                    .map(EquivalenciasAusenciasGrupo::getCodigos)
                    .toList();

    public final List<List<String>> TIPOS_PERMISOS_EQUIVALENCIAS =
            Arrays.stream(EquivalenciasPermisosGrupo.values())
                    .map(EquivalenciasPermisosGrupo::getCodigos)
                    .toList();

    public final List<List<String>> TIPOS_INCIDENCIAS_EQUIVALENCIAS =
            Arrays.stream(EquivalenciasIncidenciasGrupo.values())
                    .map(EquivalenciasIncidenciasGrupo::getCodigos)
                    .toList();
	
	
}

