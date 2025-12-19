package es.gob.ad.servicios.horizontales.trama.migracion.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import es.gob.ad.servicios.horizontales.trama.migracion.entity.MigracionDiccTiposSolicitudes;

@Repository
public interface MigracionDiccTiposSolicitudesRepository 
        extends JpaRepository<MigracionDiccTiposSolicitudes, String> {

}
