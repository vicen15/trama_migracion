package es.gob.ad.servicios.horizontales.trama.migracion.service;

public enum TablasDestino {
	AMBITO("AMBITO"),
	CALEN_FESTIVO("CALEN_FESTIVO"),
	EDIFICIO("EDIFICIO"),
	TIPO_UNIDAD("TIPO_UNIDAD"),
	UNIDAD("UNIDAD"),
	TIPO_HORA("TIPO_HORA"),
	TURNO("TURNO"),
	TIPO_PERMISO("TIPO_PERMISO"),
	TIPO_INCIDENCIA("TIPO_INCIDENCIA"),
	TIPO_AUSENCIA("TIPO_AUSENCIA"),
	TIPO_PERMISO_AMBITO("TIPO_PERMISO_AMBITO"),
	TIPO_INCIDENCIA_AMBITO("TIPO_INCIDENCIA_AMBITO"),
	TIPO_AUSENCIA_AMBITO("TIPO_AUSENCIA_AMBITO"),
	TIPO_PETICION_AMBITO("TIPO_PETICION_AMBITO");
	
    private final String valor;

    TablasDestino(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }
    
    public static TablasDestino fromValor(String valor) {
        for (TablasDestino opcion : values()) {
            if (opcion.getValor().equalsIgnoreCase(valor)) {
                return opcion;
            }
        }
        throw new IllegalArgumentException("Valor inválido: " + valor);
    }    
}
