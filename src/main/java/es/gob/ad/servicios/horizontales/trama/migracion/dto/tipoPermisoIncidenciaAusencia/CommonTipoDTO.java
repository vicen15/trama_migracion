package es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoPermisoIncidenciaAusencia;

import java.time.LocalDate;

public interface CommonTipoDTO {

    void setDescripcion(String descripcion);
    void setComprobarPlazo(Boolean comprobarPlazo);
    void setEsTiempoComputable(Boolean esTiempoComputable);
    void setSePuedeSolicitar(Boolean sePuedeSolicitar);
    void setDebeTenerAdjunto(Boolean debeTenerAdjunto);
    void setFechaBaja(LocalDate fechaBaja);
    void setCodigo(String codigo);

    // getters opcionales si los quieres
}
