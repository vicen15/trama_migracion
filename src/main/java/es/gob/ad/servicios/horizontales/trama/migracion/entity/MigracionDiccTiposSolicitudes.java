package es.gob.ad.servicios.horizontales.trama.migracion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "MIGRACION_DICC_TIPOS_SOLICITUDES", schema = "TRAMA")
public class MigracionDiccTiposSolicitudes {

    @Id
    @Column(name = "CODIGO", nullable = false, length = 10)
    private String codigo;

    @Column(name = "TIPO", nullable = false, length = 1)
    private String tipo; // "P", "I", "A"


    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
}
