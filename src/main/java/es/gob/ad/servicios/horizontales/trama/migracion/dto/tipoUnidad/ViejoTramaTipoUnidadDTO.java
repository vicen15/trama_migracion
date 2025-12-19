package es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoUnidad;

import es.gob.ad.servicios.horizontales.trama.migracion.dto.ambito.RegistroMigracionDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ViejoTramaTipoUnidadDTO extends RegistroMigracionDTO {

    private String descripcion;
}
