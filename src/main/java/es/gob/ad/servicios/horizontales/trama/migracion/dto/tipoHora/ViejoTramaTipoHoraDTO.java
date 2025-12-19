package es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoHora;

import es.gob.ad.servicios.horizontales.trama.migracion.dto.ambito.RegistroMigracionDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ViejoTramaTipoHoraDTO extends RegistroMigracionDTO {
    
    private Long id;
    private String codigo;
    private String descripcion;
    private Long efectiva;
    private String tiempoMin;
    private String tiempoMax;
    private String bloqueTiempo;
    private String cambioRedondeo;
    private Long idAmbito;
    private String fechaBaja;
    private Long obligatorio;
    
}
