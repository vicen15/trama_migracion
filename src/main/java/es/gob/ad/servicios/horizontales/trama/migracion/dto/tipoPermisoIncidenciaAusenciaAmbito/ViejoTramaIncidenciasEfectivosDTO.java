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
public class ViejoTramaIncidenciasEfectivosDTO extends RegistroMigracionDTO{

    private String codIncidencia;
    private Long idAmbito;
    private Integer lgEfectivos;
    private Integer lgValidacion;
    private Integer lgAmbitoPadre;

}
