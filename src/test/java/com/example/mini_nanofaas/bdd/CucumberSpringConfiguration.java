package com.example.mini_nanofaas.bdd;

import io.cucumber.junit.platform.engine.Cucumber;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

// Quando annoti una classe di test con @SpringBootTest, Spring avvia l'ApplicationContext della
//  tua applicazione (cioè crea i bean @Service, @Repository, @RestController, il DB H2 in
//  memoria, ecc.) e ti permette di iniettarli nelle Step Definitions con @Autowired (o meglio
//  ancora, tramite costruttore).
@AutoConfigureMockMvc
@CucumberContextConfiguration
@SpringBootTest
public class CucumberSpringConfiguration {
    /*
    Step Definitions = traducono il COSA del Gherkin nel COME del codice Java

    Cucumber per default istanzia le Step Definitions da solo (usando un proprio ObjectFactory).
    Aggiungendo cucumber-spring, deleghiamo la creazione e la Dependency Injection delle
    Step Definitions a Spring, così da poter testare l'applicazione senza avviare browser
    o test end-to-end.
     */
}
