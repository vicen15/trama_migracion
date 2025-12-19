package es.gob.ad.servicios.horizontales.trama.migracion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;


@SpringBootApplication
@ComponentScan(basePackages = {
	    "es.gob.ad.servicios.horizontales.trama.migracion",
	    "es.gob.ad.servicios.horizontales.trama.common"
	},
	excludeFilters = @ComponentScan.Filter(
        type = FilterType.REGEX,
        pattern = {
            "es\\.gob\\.ad\\.servicios\\.horizontales\\.trama\\.common\\.api\\.rest\\.config\\.security\\..*",
            "es\\.gob\\.ad\\.servicios\\.horizontales\\.trama\\.common\\.service\\.authentica\\..*",
            "es\\.gob\\.ad\\.servicios\\.horizontales\\.trama\\.common\\.api\\.rest\\.config\\.AuthenticaConfig"	    		            
        }
    ))
public class MigracionApplication {
    public static void main(String[] args) {
        SpringApplication.run(MigracionApplication.class, args);
    }
}