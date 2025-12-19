package es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoPermisoIncidenciaAusencia;

import es.gob.ad.servicios.horizontales.trama.migracion.dto.ambito.RegistroMigracionDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ViejoTramaListaIncidenciasDTO extends RegistroMigracionDTO{

    private String tipoIncidencia;
    private Integer codClaseIncidencia;
    private Integer numOrderIncidencia;
    private Integer comprobarPlazo;
    private String abreviatura;
    private Integer ejercicio;
    private Integer efectiva;
    private Integer editable;
    private Integer solicitable;
    private Integer adjunto;
    private Integer duracion;
    private Integer creada;
    private Integer crearAmbito;
    private Integer cargaAmbito;
}
