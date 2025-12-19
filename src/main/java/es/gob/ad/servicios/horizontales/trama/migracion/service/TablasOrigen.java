package es.gob.ad.servicios.horizontales.trama.migracion.service;

public enum TablasOrigen {
	AMBITOS("AMBITOS"),
	PRES_CALENEDIFICIO("PRES_CALENEDIFICIO"),
	PRES_EDIFICIOS("PRES_EDIFICIOS"),
	PRES_TIPO_UNIDAD("PRES_TIPO_UNIDAD"),
	PRES_UNIDADES("PRES_UNIDADES"),
	PRES_TIPO_HORAS("PRES_TIPO_HORAS"),
	PRES_TURNOS("PRES_TURNOS"),
	LISTA_INCIDENCIAS("LISTA_INCIDENCIAS"),
	PRES_INCIDENCIAS("PRES_INCIDENCIAS"),
	INCIDENCIAS_EFECTIVOS("INCIDENCIAS_EFECTIVOS"),
	TIPO_PETICION("TIPO_PETICION");
	
    private final String valor;

    TablasOrigen(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }
    
    public static TablasOrigen fromValor(String valor) {
        for (TablasOrigen opcion : values()) {
            if (opcion.getValor().equalsIgnoreCase(valor)) {
                return opcion;
            }
        }
        throw new IllegalArgumentException("Valor inválido: " + valor);
    }    
}
