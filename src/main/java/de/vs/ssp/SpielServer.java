package de.vs.ssp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpielServer {

    public static void main(String[] args) {
        SpringApplication.run(SpielServer.class, args);
        System.out.println("Schere-Stein-Papier-Server laeuft auf Port 8080");
    }
}
