/*
 * Engineering Ingegneria Informatica S.p.A.
 *
 * Copyright (C) 2023 Regione Emilia-Romagna <p/> This program is free software: you can
 * redistribute it and/or modify it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the License, or (at your option)
 * any later version. <p/> This program is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A
 * PARTICULAR PURPOSE. See the GNU Affero General Public License for more details. <p/> You should
 * have received a copy of the GNU Affero General Public License along with this program. If not,
 * see <https://www.gnu.org/licenses/>.
 */

package it.eng.parer.crypto.service.verifica;

import static org.apache.tika.metadata.TikaCoreProperties.RESOURCE_NAME_KEY;

import java.io.File;
import java.io.IOException;
import org.apache.tika.detect.DefaultDetector;
import org.apache.tika.detect.Detector;
import org.apache.tika.io.TikaInputStream;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.mime.MediaType;
import org.apache.tika.parser.ParseContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 *
 * @author Quaranta_M
 *
 *         Singleton per caricare deploy-time Spring e Tika
 */
@Component
public class SpringTikaSingleton {

    private static final Logger log = LoggerFactory.getLogger(SpringTikaSingleton.class);

    // Tika 4.x ha rimosso TikaConfig (config XML sostituita da JSON): il rilevamento del mimetype
    // non richiede configurazione custom, quindi si usa direttamente DefaultDetector che carica
    // via ServiceLoader tutti i Detector disponibili sul classpath (equivalente del precedente
    // TikaConfig.getDefaultConfig().getDetector()).
    private static final Detector TIKA_DETECTOR = new DefaultDetector();

    /**
     * Metodo rivisto e corretto a partire da quello esistente su sacerws.
     *
     * @param document file di input
     *
     * @return il mime type identificato o null
     */
    public String detectMimeType(File document) {
        String mimeType = null;

        if (document != null) {

            Metadata metadata = new Metadata();
            // Uso il TikaInputStream per riconoscere il mimetype application/msword (SUE #25694)
            try (TikaInputStream is = TikaInputStream.get(document.toURI().toURL(), metadata);) {

                metadata.set(RESOURCE_NAME_KEY, (String) null);
                MediaType mime = TIKA_DETECTOR.detect(is, metadata, new ParseContext());
                mimeType = mime.toString();

            } catch (IOException ex) {
                log.atWarn().log("Impossibile leggere il file durante il calcolo del MimeType", ex);
            }
        }
        return mimeType;
    }

}
