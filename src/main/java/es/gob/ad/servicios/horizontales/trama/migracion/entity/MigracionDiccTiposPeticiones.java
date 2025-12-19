package es.gob.ad.servicios.horizontales.trama.migracion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "MIGRACION_DICC_TIPO_PETICION", schema = "TRAMA")
public class MigracionDiccTiposPeticiones {

    @Id
    @Column(name = "ID_VIEJO_TRAMA")
    private Long idViejoTrama;

    @Column(name = "ID_NUEVO_TRAMA", nullable = false)
    private Long idNuevoTrama;

}
