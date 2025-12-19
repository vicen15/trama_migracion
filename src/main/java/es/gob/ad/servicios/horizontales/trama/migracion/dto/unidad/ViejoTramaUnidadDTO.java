package es.gob.ad.servicios.horizontales.trama.migracion.dto.unidad;

import es.gob.ad.servicios.horizontales.trama.migracion.dto.ambito.RegistroMigracionDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class ViejoTramaUnidadDTO extends RegistroMigracionDTO {

    private String nombre;
    private String codigoUnidadSuperior;  // puede ser null
    private Long tipoUnidad;        // mapea a ID_UNIDAD_TIPO
    private Long idAmbito;
    private String codigo;
}
