package es.gob.ad.servicios.horizontales.trama.migracion.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import es.gob.ad.servicios.horizontales.trama.migracion.entity.MigracionRegistroEntity;

@Repository
public interface MigracionRegistroRepository extends JpaRepository<MigracionRegistroEntity, String> {

	Optional<MigracionRegistroEntity> findByIdCodigoOrigenAndTablaOrigen(String idCodigoOrigen, String tablaOrigen);
	
	Optional<MigracionRegistroEntity> findByIdDestinoAndTablaOrigen(String idDestino, String tablaOrigen);
	
	Optional<MigracionRegistroEntity> findByIdCodigoOrigenAndTablaOrigenAndTablaDestino(String idCodigoOrigen, String tablaOrigen, String tablaDestino);
	
	List<MigracionRegistroEntity> findByEstadoAndTablaOrigen(String estado, String tablaOrigen);

	List<MigracionRegistroEntity> findByTablaOrigen(String tablaOrigen);

	Optional<MigracionRegistroEntity> findFirstByTablaOrigenAndIdCodigoOrigenInAndTablaDestinoAndEstado(
			String tablaOrigen, List<String> idCodigoOrigenList, String tablaDestino, String estado);

	Optional<MigracionRegistroEntity> findFirstByTablaOrigenAndIdCodigoOrigenInAndEstado(String tablaOrigen,
			List<String> idCodigoOrigenList, String estado);
	
}