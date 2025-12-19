package es.gob.ad.servicios.horizontales.trama.migracion.dto.calendarioFestivo;

import es.gob.ad.servicios.horizontales.trama.migracion.dto.ambito.RegistroMigracionDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ViejoTramaCalenEdificioDTO extends RegistroMigracionDTO{
    private Long id;
    private String nombre;
    private String descripcion;
    private Long idAmbito;
    private Long anio;
}
