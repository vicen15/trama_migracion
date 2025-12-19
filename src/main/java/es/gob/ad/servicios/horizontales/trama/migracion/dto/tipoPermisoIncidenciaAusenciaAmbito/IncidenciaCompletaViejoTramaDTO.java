package es.gob.ad.servicios.horizontales.trama.migracion.dto.tipoPermisoIncidenciaAusenciaAmbito;

public record IncidenciaCompletaViejoTramaDTO(
        ViejoTramaPresIncidenciasDTO viejoTramaPresIncidenciasDTO,
        ViejoTramaIncidenciasEfectivosDTO viejoTramaIncidenciasEfectivosDTO
) {}
