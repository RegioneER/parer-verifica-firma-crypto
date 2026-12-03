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

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SpringTikaSingletonTest {

    @TempDir
    Path tempDir;

    private final SpringTikaSingleton tika = new SpringTikaSingleton();

    @Test
    void wavOltre4GiB() throws IOException {
        for (String magic : new String[] {
                "RIFF", "RF64", "BW64"
        }) {
            Path file = tempDir.resolve(magic + ".bin");
            Files.write(file,
                    (magic + "\u00ff\u00ff\u00ff\u00ffWAVEds64")
                            .getBytes(StandardCharsets.ISO_8859_1));
            assertEquals("audio/vnd.wave", tika.detectMimeType(file.toFile()), magic);
        }
    }
}
