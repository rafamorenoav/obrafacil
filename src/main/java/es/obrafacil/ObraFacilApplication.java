package es.obrafacil;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de ObraFácil.
 * Arranca el servidor Spring Boot, que expone la API REST en /api
 * y sirve la interfaz web desde src/main/resources/static.
 */
@SpringBootApplication
public class ObraFacilApplication {

    public static void main(String[] args) {
        SpringApplication.run(ObraFacilApplication.class, args);
    }
}
