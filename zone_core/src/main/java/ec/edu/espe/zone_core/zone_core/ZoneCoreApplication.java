package ec.edu.espe.zone_core.zone_core;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ZoneCoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZoneCoreApplication.class, args);
    }

    @Bean
    CommandLineRunner inicio() {
        return args -> {
            System.out.println("\n");
            System.out.println("========================================");
            System.out.println("   PARKIN ZONE CORE API LISTA!        ");
            System.out.println("   http://localhost:8082               ");
            System.out.println("   PostgreSQL: db_parkin_zone          ");
            System.out.println("========================================");
            System.out.println("   POST   → /api/zones                 ");
            System.out.println("   POST   → /api/spaces                ");
            System.out.println("========================================");
        };
    }
}