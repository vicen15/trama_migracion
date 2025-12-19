package es.gob.ad.servicios.horizontales.trama.migracion.persistence;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import es.gob.ad.servicios.horizontales.trama.migracion.entity.MigracionDiccTiposPeticiones;

public interface MigracionDiccTiposPeticionesRepository extends JpaRepository<MigracionDiccTiposPeticiones, Long> {
	
	Optional<MigracionDiccTiposPeticiones> findByIdViejoTrama(Long idCodigoViejotrama);

}

