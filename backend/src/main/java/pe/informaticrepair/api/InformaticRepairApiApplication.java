package pe.informaticrepair.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class InformaticRepairApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(InformaticRepairApiApplication.class, args);
    }
}
