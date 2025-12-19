package es.gob.ad.servicios.horizontales.trama.migracion.utils;

public class Constants {

    //En VIEJO_TRAMA.PRES_CALENEDIFICIO existe un registro con ID_AMBITO = 352
    //Sin embargo no existe en la tabla VIEJO_TRAMA.AMBITOS un registro con ID =352
    //por tanto no se migra ese registro.
	public final static String idCodigoAmbitoNoExistente = "352";
	
	public final static String OK = "OK";
	
	public final static String KO = "KO";
	
	public final static Long CODIGO_TIPO_UNIDAD_OTRAS_UNIDADES = Long.valueOf(1);
	
	public final static String PREFIJO_CODIGO_TIPO_PERMISO = "PER";
	public final static String PREFIJO_CODIGO_TIPO_INCIDENCIA = "INC";
	public final static String PREFIJO_CODIGO_TIPO_AUSENCIA = "AUS";
	
}
