package kkbe.kkbe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class KrautKontrollBeApplication {

    public static void main(String[] args) {
        SpringApplication.run(KrautKontrollBeApplication.class, args);}

}
