package es.gob.ad.servicios.horizontales.trama.migracion.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.UuidGenerator;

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
@Table(name = "MIGRACION_REGISTRO", schema = "TRAMA")
public class MigracionRegistroEntity {
    @Id
    @UuidGenerator(style = UuidGenerator.Style.RANDOM)//v4 uuid
    private String id;

    //En el viejo trama el campo que es PK de las tablas a migrar se llama id o codigo de ahi el nombre de este campo
    @Column(name = "ID_CODIGO_ORIGEN", nullable = false)
    private String idCodigoOrigen;
    
    @Column(name = "ID_DESTINO")
    private String idDestino;
    
    @Column(name = "TABLA_ORIGEN", nullable = false)
    private String tablaOrigen;

    @Column(name = "TABLA_DESTINO", nullable = false)
    private String tablaDestino;    
    
    @Column(name = "FECHA_HORA", nullable = false)
    private LocalDateTime fechaHora;
    
    @Column(name = "ESTADO", nullable = false)
    private String estado;
    
    @Column(name = "MENSAJE")
    private String mensaje;
}