package es.gob.ad.servicios.horizontales.trama.migracion.dto.edificio;

import es.gob.ad.servicios.horizontales.trama.migracion.dto.ambito.RegistroMigracionDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ViejoTramaEdificiosDTO extends RegistroMigracionDTO{
    private Long idAmbito;
    private String direccion;
    private String descripcion;
    private Long lgActivo;
    private String deProvincia;
    private String deLocalidad;
    private String codigo;
    private String idHusoHorario;
}