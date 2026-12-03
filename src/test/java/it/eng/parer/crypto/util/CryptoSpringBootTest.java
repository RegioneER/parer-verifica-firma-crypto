package it.eng.parer.crypto.util;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.boot.test.context.SpringBootTest;

import it.eng.parer.crypto.web.CryptoApplication;

/**
 * Configurazione comune dei test di integrazione sui servizi: indica esplicitamente l'applicazione
 * (che risiede nel package <code>web</code>) e disabilita i job schedulati.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@SpringBootTest(classes = CryptoApplication.class, properties = {
        "cron.ca.enable=false", "cron.crl.enable=false",
        "spring.datasource.url=jdbc:h2:mem:cryptodb-test;DB_CLOSE_DELAY=-1",
        "logging.level.root=INFO", "logging.level.it.eng.parer.crypto=INFO" })
public @interface CryptoSpringBootTest {
}
