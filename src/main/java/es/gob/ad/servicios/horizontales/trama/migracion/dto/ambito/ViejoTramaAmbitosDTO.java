package es.gob.ad.servicios.horizontales.trama.migracion.dto.ambito;

import java.sql.Blob;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ViejoTramaAmbitosDTO extends RegistroMigracionDTO{
	
	private String nombre;
	private String feCreacion;
	private String codigo;
	private String password;
	private String firmaSolicitar;
	private String firmaAutorizar;
	private String firmaFichaje;
	private String fechaLimiteVacaciones;
	private String tiempoCortesia;
	private String tiempoCortesiaSalida;
	private String validacionPermisoIncidencia;
	private String validacionVacacAsuntpart;
	private String opcionLicenciaPropios;
	private String horaTarde;
	private String avisoAusencias;
	private String avisoMarcajesImpares;
	private Blob docConcilia;
	private String numPersonasBackground;
	private String observacion;	
}
