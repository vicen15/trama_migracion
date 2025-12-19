package es.gob.ad.servicios.horizontales.trama.migracion.api.rest.tipoHora;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import es.gob.ad.servicios.horizontales.trama.common.domain.error.ErrorLogDTO;
import es.gob.ad.servicios.horizontales.trama.common.utils.Constantes;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "TipoHoraApi", description = "Migracion de tipos de hora desde viejo trama a nuevo trama")
@RequestMapping(path = TipoHoraApi.PATH)
public interface TipoHoraApi {
	
	static final String PATH = "/api/migracion/tipoHora";
	
	static final String RESPUESTA_200_MIGRACION_TIPO_HORA = "migracion de tipos de hora terminada";
	
	
	@SuppressWarnings("rawtypes")
	@Operation(summary=  "Migracion de tipos de hora desde viejo trama a nuevo trama", description ="Migracion de tipos de hora desde viejo trama a nuevo trama")
	@ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = RESPUESTA_200_MIGRACION_TIPO_HORA,
                         content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "500", description = Constantes.RESPUESTA_500_INTERNO,
                         content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorLogDTO.class)))
    })
	@PostMapping
	public ResponseEntity migrarTipoHora();
	
}
