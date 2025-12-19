package es.gob.ad.servicios.horizontales.trama.migracion.service.tipoPermisoIncidenciaAusencia;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import es.gob.ad.servicios.horizontales.trama.common.domain.ausencia.tipo.TipoAusenciaDTO;
import es.gob.ad.servicios.horizontales.trama.common.domain.incidencia.tipo.TipoIncidenciaDTO;
import es.gob.ad.servicios.horizontales.trama.common.domain.permiso.tipo.TipoPermisoDTO;
import es.gob.ad.servicios.horizontales.trama.common.entity.ausencia.tipo.TipoAusenciaEntity;
import es.gob.ad.servicios.horizontales.trama.common.entity.incidencia.tipo.TipoIncidenciaEntity;
import es.gob.ad.servicios.horizontales.trama.common.entity.permiso.tipo.TipoPermisoEntity;
import es.gob.ad.servicios.horizontales.trama.common.mapper.ausencia.tipo.TipoAusenciaMapper;
import es.gob.ad.servicios.horizontales.trama.common.mapper.incidencia.tipo.TipoIncidenciaMapper;
import es.gob.ad.servicios.horizontales.trama.common.mapper.permiso.tipo.TipoPermisoMapper;
import es.gob.ad.servicios.horizontales.trama.common.persistance.ausencia.tipo.TipoAusenciaRepository;
import es.gob.ad.servicios.horizontales.trama.common.persistance.incidencia.tipo.TipoIncidenciaRepository;
import es.gob.ad.servicios.horizontales.trama.common.persistance.permiso.tipo.TipoPermisoRepository;
import es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoPermisoIncidenciaAusencia.ViejoTramaListaIncidenciasDTO;
import es.gob.ad.servicios.horizontales.trama.migracion.entity.MigracionRegistroEntity;
import es.gob.ad.servicios.horizontales.trama.migracion.mapper.tipoPermisoIncidenciaAusencia.ViejoTramaListaIncidenciasMapper;
import es.gob.ad.servicios.horizontales.trama.migracion.service.DiccionarioMigracionTiposSolicitudesService;
import es.gob.ad.servicios.horizontales.trama.migracion.service.LogMigracionService;
import es.gob.ad.servicios.horizontales.trama.migracion.service.MigracionHelperService;
import es.gob.ad.servicios.horizontales.trama.migracion.service.MigracionHelperService.EquivalenciasAusenciasGrupo;
import es.gob.ad.servicios.horizontales.trama.migracion.service.MigracionHelperService.EquivalenciasIncidenciasGrupo;
import es.gob.ad.servicios.horizontales.trama.migracion.service.MigracionHelperService.EquivalenciasPermisosGrupo;
import es.gob.ad.servicios.horizontales.trama.migracion.service.MigracionHelperService.TipoInfo;
import es.gob.ad.servicios.horizontales.trama.migracion.service.TablasDestino;
import es.gob.ad.servicios.horizontales.trama.migracion.service.TablasOrigen;
import es.gob.ad.servicios.horizontales.trama.migracion.service.ViejoTramaReaderService;
import es.gob.ad.servicios.horizontales.trama.migracion.utils.Constants;
import lombok.extern.slf4j.Slf4j;

/**
 * Servicio de migracion de LISTA_INCIDENCIAS => TIPO_PERMISO | TIPO_INCIDENCIA | TIPO_AUSENCIA
 */

@Service
@Slf4j
public class TipoPermisoIncidenciaAusenciaMigracionService {

    @Autowired
    private ViejoTramaReaderService viejoTramaReaderService;

    @Autowired
    private TipoPermisoMapper tipoPermisoMapper;

    @Autowired
    private ViejoTramaListaIncidenciasMapper viejoTramaListaIncidenciasMapper;

    @Autowired
    private TipoIncidenciaMapper tipoIncidenciaMapper;

    @Autowired
    private TipoAusenciaMapper tipoAusenciaMapper;

    @Autowired
    private TipoPermisoRepository tipoPermisoRepository;

    @Autowired
    private TipoIncidenciaRepository tipoIncidenciaRepository;

    @Autowired
    private TipoAusenciaRepository tipoAusenciaRepository;

    @Autowired
    private LogMigracionService logMigracionService;
    
    @Autowired
    private DiccionarioMigracionTiposSolicitudesService diccionarioMigracionTiposSolicitudesService;

    @Autowired
    private MigracionHelperService migracionHelperService;

    public void migrarTiposSolicitudes() {

        List<ViejoTramaListaIncidenciasDTO> ViejoTramaListaIncidenciasDTOList = viejoTramaReaderService.leerListaIncidencias();
        
        // Se establecen setean las descripciones para nuevo trama y se ordena alfabeticamente por ellas 
		for (ViejoTramaListaIncidenciasDTO dto : ViejoTramaListaIncidenciasDTOList) {

			String codigo = dto.getIdCodigoViejotrama();
			TipoInfo info = migracionHelperService.resolveTipoInfo(codigo);

			if (info != null) {
				dto.setTipoIncidencia(info.descripcion());
			} else {
				dto.setTipoIncidencia("SIN CLASIFICAR");
			}
		}

		ViejoTramaListaIncidenciasDTOList.sort(Comparator.comparing(ViejoTramaListaIncidenciasDTO::getTipoIncidencia,
				Comparator.nullsLast(String::compareTo)));
        
        if (ViejoTramaListaIncidenciasDTOList == null || ViejoTramaListaIncidenciasDTOList.isEmpty()) {
            log.info("No hay registros en LISTA_INCIDENCIAS para migrar.");
            return;
        }

        log.info("Numero total de registros LISTA_INCIDENCIAS leídos: {}", ViejoTramaListaIncidenciasDTOList.size());

        List<TipoPermisoEntity> TiposPermisosGuardados = new ArrayList<TipoPermisoEntity>();
        List<TipoIncidenciaEntity> TiposIncidenciasGuardadas = new ArrayList<TipoIncidenciaEntity>();
        List<TipoAusenciaEntity> TiposAusenciasGuardadas = new ArrayList<TipoAusenciaEntity>();
        
        final Set<String> idsPermisosViejoTramaMigrados = new HashSet<>();
        final Set<String> idsIncidenciasViejoTramaMigradas = new HashSet<>();
        final Set<String> idsAusenciasViejoTramaMigradas = new HashSet<>();
        
        int tiposPermisosNoGuardadosPorEquivalentes = 0;
        int tiposIncidenciasNoGuardadasPorEquivalentes = 0;
        int tiposAusenciasNoGuardadasPorEquivalentes = 0;

        for (ViejoTramaListaIncidenciasDTO viejoTramaListaIncidenciasDTO : ViejoTramaListaIncidenciasDTOList) {

        	String codigoViejoTrama = viejoTramaListaIncidenciasDTO.getIdCodigoViejotrama();
        	String tipo = null;
        	
            MigracionRegistroEntity logEntity = MigracionRegistroEntity.builder()
                    .tablaOrigen(TablasOrigen.LISTA_INCIDENCIAS.getValor())
                    .idCodigoOrigen(codigoViejoTrama)
                    .fechaHora(LocalDateTime.now())
                    .estado("OK")
                    .build();

            try {
            	
                tipo = diccionarioMigracionTiposSolicitudesService.getTipoSolicitud(codigoViejoTrama);
                
                /* Hay que comprobar si ya se migro un registro con codigo de incidencia que sea equivalente.
                 * En nuevo trama hay codigos de tipo de permiso, tipo de incidencia o tipo de solicitud, que en viejo trama era dos o mas.
                 * Cuando se va a migrar uno de esos tipos cuyo codigo esta entre esos que en trama se unifican hay que comprobar que no se 
                 * haya migrado ninguno de sus codigos equivalentes y en caso de que sea asi no migrarlo pero guardar registro en MIGRACION_REGISTRO
                 * como si se hubiera migrado apuntando como codigo de destino al del equivalente ya migrado previamente. 
                 */                    	                
            	Optional<List<String>> grupoDeEquivalenciaOpt = grupoDeEquivalenciaParaCodigo(codigoViejoTrama);
				List<String> grupoDeEquivalencia = grupoDeEquivalenciaOpt.orElse(List.of());
                
                switch (tipo) {

                	case "P": {
                		
						Optional<MigracionRegistroEntity> migracionRegistroEntityMigradaDelGrupo = encontrarDestinoExistenteParaGrupo(
								grupoDeEquivalencia, TablasOrigen.LISTA_INCIDENCIAS.getValor(),
								TablasDestino.TIPO_PERMISO.getValor());
	
						Optional<MigracionRegistroEntity> existente = grupoDeEquivalencia.isEmpty() ? Optional.empty()
								: migracionRegistroEntityMigradaDelGrupo;
	
						if (existente.isPresent()) {
	
							String mensaje = String.format(
									"No se realizo la migracion de %s cod incidencia viejo trama %s por no ser necesaria, ya que se habia migrado anteriormente registro con cod incidencia viejo trama %s que es equivalente",
									TablasOrigen.LISTA_INCIDENCIAS.getValor(), codigoViejoTrama,
									migracionRegistroEntityMigradaDelGrupo.get().getIdCodigoOrigen());
							registrarEquivalencia(codigoViejoTrama, TablasOrigen.LISTA_INCIDENCIAS.getValor(),
									TablasDestino.TIPO_PERMISO.getValor(),
									migracionRegistroEntityMigradaDelGrupo.get().getIdDestino(), mensaje);
							log.info(mensaje);
							tiposPermisosNoGuardadosPorEquivalentes = tiposPermisosNoGuardadosPorEquivalentes + 1;
						} else {
							TipoPermisoDTO tipoPermisoDTO = viejoTramaListaIncidenciasMapper
									.fromViejoTramaDomainToNuevoTramaDomainPermiso(viejoTramaListaIncidenciasDTO);
							TipoInfo info = migracionHelperService.getInfo(codigoViejoTrama, TablasDestino.TIPO_PERMISO);
							tipoPermisoDTO.setIdTipoDuracion(info.tipoDuracion());
							TipoPermisoEntity tipoPermisoEntity = tipoPermisoMapper.toEntity(tipoPermisoDTO);
							tipoPermisoEntity.setCodigo(migracionHelperService
									.recuperarSiguienteCodigoParaTipo(Constants.PREFIJO_CODIGO_TIPO_PERMISO));
							tipoPermisoRepository.save(tipoPermisoEntity);
							TiposPermisosGuardados.add(tipoPermisoEntity);
							logEntity.setTablaDestino(TablasDestino.TIPO_PERMISO.getValor());
							logEntity.setIdDestino(String.valueOf(tipoPermisoEntity.getId()));
							idsPermisosViejoTramaMigrados.add(codigoViejoTrama);
							logMigracionService.registrar(logEntity);
						}
	
						break;
                	}

					case "I": {
						
						Optional<MigracionRegistroEntity> migracionRegistroEntityMigradaDelGrupo = encontrarDestinoExistenteParaGrupo(
								grupoDeEquivalencia, TablasOrigen.LISTA_INCIDENCIAS.getValor(),
								TablasDestino.TIPO_INCIDENCIA.getValor());

						Optional<MigracionRegistroEntity> existente = grupoDeEquivalencia.isEmpty() ? Optional.empty()
								: migracionRegistroEntityMigradaDelGrupo;

						if (existente.isPresent()) {
							String mensaje = String.format(
									"No se realizo la migracion de %s cod incidencia viejo trama %s por no ser necesaria, ya que se habia migrado anteriormente registro con cod incidencia viejo trama %s que es equivalente",
									TablasOrigen.LISTA_INCIDENCIAS.getValor(), codigoViejoTrama,
									migracionRegistroEntityMigradaDelGrupo.get().getIdCodigoOrigen());
							registrarEquivalencia(codigoViejoTrama, TablasOrigen.LISTA_INCIDENCIAS.getValor(),
									TablasDestino.TIPO_INCIDENCIA.getValor(),
									migracionRegistroEntityMigradaDelGrupo.get().getIdDestino(), mensaje);
							log.info(mensaje);
							tiposIncidenciasNoGuardadasPorEquivalentes = tiposIncidenciasNoGuardadasPorEquivalentes + 1;
						} else {
							TipoIncidenciaDTO tipoIncidenciaDTO = viejoTramaListaIncidenciasMapper
									.fromViejoTramaDomainToNuevoTramaDomainIncidencia(viejoTramaListaIncidenciasDTO);
							//Las incidencias son siempre horarias, no hay tipo de duracion en la tabla							
							TipoIncidenciaEntity tipoIncidenciaEntity = tipoIncidenciaMapper
									.toEntity(tipoIncidenciaDTO);
							tipoIncidenciaEntity.setCodigo(migracionHelperService
									.recuperarSiguienteCodigoParaTipo(Constants.PREFIJO_CODIGO_TIPO_INCIDENCIA));
							tipoIncidenciaRepository.save(tipoIncidenciaEntity);
							TiposIncidenciasGuardadas.add(tipoIncidenciaEntity);
							logEntity.setTablaDestino(TablasDestino.TIPO_INCIDENCIA.getValor());
							logEntity.setIdDestino(String.valueOf(tipoIncidenciaEntity.getId()));
							idsIncidenciasViejoTramaMigradas.add(codigoViejoTrama);
							logMigracionService.registrar(logEntity);
						}
						break;
					}

                    case "A": {
                    	
						Optional<MigracionRegistroEntity> migracionRegistroEntityMigradaDelGrupo = encontrarDestinoExistenteParaGrupo(
								grupoDeEquivalencia, TablasOrigen.LISTA_INCIDENCIAS.getValor(),
								TablasDestino.TIPO_AUSENCIA.getValor());

						Optional<MigracionRegistroEntity> existente = grupoDeEquivalencia.isEmpty() ? Optional.empty()
								: migracionRegistroEntityMigradaDelGrupo;

						if (existente.isPresent()) {

							String mensaje = String.format(
									"No se realizo la migracion de %s cod incidencia viejo trama %s por no ser necesaria, ya que se habia migrado anteriormente registro con cod incidencia viejo trama %s que es equivalente",
									TablasOrigen.LISTA_INCIDENCIAS.getValor(), codigoViejoTrama,
									migracionRegistroEntityMigradaDelGrupo.get().getIdCodigoOrigen());
							registrarEquivalencia(codigoViejoTrama, TablasOrigen.LISTA_INCIDENCIAS.getValor(),
									TablasDestino.TIPO_AUSENCIA.getValor(),
									migracionRegistroEntityMigradaDelGrupo.get().getIdDestino(), mensaje);
							log.info(mensaje);
							tiposAusenciasNoGuardadasPorEquivalentes = tiposAusenciasNoGuardadasPorEquivalentes + 1;

						} else {
							TipoAusenciaDTO tipoAusenciaDTO = viejoTramaListaIncidenciasMapper
									.fromViejoTramaDomainToNuevoTramaDomainAusencia(viejoTramaListaIncidenciasDTO);
							TipoInfo info = migracionHelperService.getInfo(codigoViejoTrama, TablasDestino.TIPO_AUSENCIA);
							tipoAusenciaDTO.setIdTipoDuracion(info.tipoDuracion());							
							TipoAusenciaEntity tipoAusenciaEntity = tipoAusenciaMapper.toEntity(tipoAusenciaDTO);
							tipoAusenciaEntity.setCodigo(migracionHelperService
									.recuperarSiguienteCodigoParaTipo(Constants.PREFIJO_CODIGO_TIPO_AUSENCIA));
							if(codigoViejoTrama.equals("212")) {
								tipoAusenciaEntity.setFechaBaja(LocalDate.now()); //se migra dado de baja
							}
							tipoAusenciaRepository.save(tipoAusenciaEntity);
							TiposAusenciasGuardadas.add(tipoAusenciaEntity);
							logEntity.setTablaDestino(TablasDestino.TIPO_AUSENCIA.getValor());
							logEntity.setIdDestino(String.valueOf(tipoAusenciaEntity.getId()));
							idsAusenciasViejoTramaMigradas.add(codigoViejoTrama);
							logMigracionService.registrar(logEntity);
						}
						break;
                    }
                    default:
                        throw new IllegalStateException("Tipo de destino desconocido devuelto por diccionario: " + tipo);
                }

            } catch (Exception e) {
                if (StringUtils.isBlank(tipo)) {
                	logEntity.setTablaDestino("NO SE PUDO DETERMINAR");
                }else {
                    switch (tipo) {
	                    case "P": {
	                    	logEntity.setTablaDestino(TablasDestino.TIPO_PERMISO.getValor());
	                    	 break;
	                    }
	                    case "I": {
	                    	logEntity.setTablaDestino(TablasDestino.TIPO_INCIDENCIA.getValor());
	                   	 break;
	                   }       
	                    case "A": {
	                    	logEntity.setTablaDestino(TablasDestino.TIPO_AUSENCIA.getValor());
	                     break;
	                   }                    
                    }
                }
                logEntity.setEstado("KO");
                logEntity.setMensaje(StringUtils.truncate(e.getMessage(), 1000));
                log.error("Error migrando {} con cod incidencia viejo trama {}. Excepcion: {}",
                TablasOrigen.LISTA_INCIDENCIAS.getValor(), viejoTramaListaIncidenciasDTO.getIdCodigoViejotrama(), e.getMessage());
                
                logMigracionService.registrar(logEntity);
            }
        }

        log.info("codigos en nuevo trama de tipos de permisos migrados. {},",
        		TiposPermisosGuardados.stream().map(TipoPermisoEntity::getId).collect(Collectors.toList()));
        log.info("codigos en nuevo trama de tipos de incidencias migradas. {},",
        		TiposIncidenciasGuardadas.stream().map(TipoIncidenciaEntity::getId).collect(Collectors.toList()));        
        log.info("codigos en nuevo trama de tipos de ausencias migradas. {},",
        		TiposAusenciasGuardadas.stream().map(TipoAusenciaEntity::getId).collect(Collectors.toList()));        
        
        log.info("Migración Tipos solicitudes completada. Total: {}, OK: {}, KO: {} , Descartados (equivalentes): {}",
        		ViejoTramaListaIncidenciasDTOList.size(),
        		(TiposPermisosGuardados.size()
						+ TiposIncidenciasGuardadas.size() + TiposAusenciasGuardadas.size()),
        		ViejoTramaListaIncidenciasDTOList.size() - (TiposPermisosGuardados.size()
						+ TiposIncidenciasGuardadas.size() + TiposAusenciasGuardadas.size()
						+ tiposPermisosNoGuardadosPorEquivalentes + tiposIncidenciasNoGuardadasPorEquivalentes
						+ tiposAusenciasNoGuardadasPorEquivalentes),        		
        		(tiposPermisosNoGuardadosPorEquivalentes + tiposIncidenciasNoGuardadasPorEquivalentes + tiposAusenciasNoGuardadasPorEquivalentes));
    }

    public Optional<List<String>> grupoDeEquivalenciaParaCodigo(String codigo) {
        // normaliza: asegúrate que codigo tiene formato "026" o "26" según uses
        String c = codigo;
        for (EquivalenciasPermisosGrupo g : EquivalenciasPermisosGrupo.values()) {
            if (g.getCodigos().contains(c)) return Optional.of(g.getCodigos());
        }
        for (EquivalenciasAusenciasGrupo g : EquivalenciasAusenciasGrupo.values()) {
            if (g.getCodigos().contains(c)) return Optional.of(g.getCodigos());
        }
        for (EquivalenciasIncidenciasGrupo g : EquivalenciasIncidenciasGrupo.values()) {
            if (g.getCodigos().contains(c)) return Optional.of(g.getCodigos());
        }
        return Optional.empty();
    }

    /**
     * Devuelve el registro de la migracion (si existe) buscando cualquier codigo del grupo en MIGRACION_REGISTRO.
     * tablaOrigen = "LISTA_INCIDENCIAS", tablaDestino = p.e. "TIPO_PERMISO" etc.
     */
	public Optional<MigracionRegistroEntity> encontrarDestinoExistenteParaGrupo(List<String> grupoCodigos, String tablaOrigen,String tablaDestino) {
		return logMigracionService.recuperarPorIdCodigoOrigenInAndTablaOrigenAndTablaDestinoAndEstado(grupoCodigos,
				tablaOrigen, tablaDestino, "OK");
	}

    /**
     * Registra en MIGRACION_REGISTRO la equivalencia (cuando se decide NO migrar un codigo porque ya existe uno en el grupo).
     */
    public void registrarEquivalencia(String idCodigoOrigen, String tablaOrigen, String tablaDestino, String idDestinoExistente, String mensaje) {
        MigracionRegistroEntity migracionRegistroEntity = MigracionRegistroEntity.builder()
                .idCodigoOrigen(idCodigoOrigen)
                .tablaOrigen(tablaOrigen)
                .tablaDestino(tablaDestino)
                .idDestino(idDestinoExistente)
                .fechaHora(LocalDateTime.now())
                .estado("OK")
                .mensaje(mensaje)
                .build();
        logMigracionService.registrar(migracionRegistroEntity);
    }

    private TablasDestino tablaDestinoSegunTipo(String tipo) {
        return switch (tipo) {
            case "P" -> TablasDestino.TIPO_PERMISO;
            case "I" -> TablasDestino.TIPO_INCIDENCIA;
            case "A" -> TablasDestino.TIPO_AUSENCIA;
            default -> throw new IllegalStateException("Tipo desconocido: " + tipo);
        };
    }
    

    
}
