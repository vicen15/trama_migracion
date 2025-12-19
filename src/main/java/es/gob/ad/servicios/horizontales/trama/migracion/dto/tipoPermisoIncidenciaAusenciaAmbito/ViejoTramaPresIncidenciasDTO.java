package es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoPermisoIncidenciaAusenciaAmbito;

import es.gob.ad.servicios.horizontales.trama.migracion.dto.ambito.RegistroMigracionDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ViejoTramaPresIncidenciasDTO extends RegistroMigracionDTO{

    private Long idAmbito;
    private Long duracion;
    private String codIncidencia;
    private String descripcion;
    private String abreviatura;
    private Integer lgEjercicio;
    private Integer lgEfectiva;
    private Integer editable;
    private Integer solicitable;
    private Integer creada;
    private Integer adjunto;
    private String detalle;
    private Long idColumnaAbsentismo;
}
