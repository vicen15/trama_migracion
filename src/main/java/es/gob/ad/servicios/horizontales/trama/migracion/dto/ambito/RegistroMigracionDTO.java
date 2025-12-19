package es.gob.ad.servicios.horizontales.trama.migracion.dto.ambito;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class RegistroMigracionDTO {

	//En el viejo trama el campo que es PK de las tablas a migrar se llama id o codigo de ahi el nombre de este campo
	private String idCodigoViejotrama;

}
