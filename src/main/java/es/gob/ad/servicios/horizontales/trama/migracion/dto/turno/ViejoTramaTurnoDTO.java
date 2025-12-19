package es.gob.ad.servicios.horizontales.trama.migracion.dto.turno;

import es.gob.ad.servicios.horizontales.trama.migracion.dto.ambito.RegistroMigracionDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ViejoTramaTurnoDTO extends RegistroMigracionDTO {
    
    private Long id;
    private String codigo;
    private String descripcion;
    private Long turnoVeinticuatroHoras;
    private Long festivo;
    private String tiempo;
    private Long idAmbito;
    
}
