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

package it.eng.parer.crypto.web.rest;

import static it.eng.parer.crypto.web.util.EndPointCostants.URL_UNSIGNEDP7M;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;

import javax.xml.bind.DatatypeConverter;

import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import it.eng.parer.crypto.model.CryptoSignedP7mUri;
import it.eng.parer.crypto.model.exceptions.CryptoParerException;
import it.eng.parer.crypto.model.exceptions.ParerError;

class P7mExtractorEndpointTest extends AbstractEndpointTest {

    @Test
    void testP7mExtractionMultipart() throws IOException {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        Resource resource = resourceLoader.getResource("classpath:firme/p7m_pem_sha256.pdf.p7m");
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        body.add("signed-p7m", resource);
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
        Resource actualValue = post(getBaseUrl() + URL_UNSIGNEDP7M,
                requestEntity, Resource.class);

        Resource resourceSbustato = resourceLoader
                .getResource("classpath:firme/p7m_pem_sha256_sbustato.pdf");
        byte[] readAllBytes = Files.readAllBytes(resourceSbustato.getFile().toPath());

        assertEquals(DatatypeConverter.printBase64Binary(readAllBytes), DatatypeConverter
                .printBase64Binary(IOUtils.toByteArray(actualValue.getInputStream())));

    }

    @Test
    void testP7mExtractionJson() throws IOException {

        CryptoSignedP7mUri data = new CryptoSignedP7mUri();
        data.setUri(URI.create(getBaseUrl() + "/" + "cades_T_1.pdf.p7m"));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<CryptoSignedP7mUri> requestEntity = new HttpEntity<>(data, headers);
        Resource actualValue = post(getBaseUrl() + URL_UNSIGNEDP7M,
                requestEntity, Resource.class);

        Resource resourceSbustato = resourceLoader
                .getResource("classpath:firme/cades_T_1_sbustato.pdf");
        byte[] readAllBytes = Files.readAllBytes(resourceSbustato.getFile().toPath());

        assertEquals(DatatypeConverter.printBase64Binary(readAllBytes), DatatypeConverter
                .printBase64Binary(IOUtils.toByteArray(actualValue.getInputStream())));

    }

    @Test
    void testP7mExtractionNotValidJson() {

        CryptoSignedP7mUri data = new CryptoSignedP7mUri();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<CryptoSignedP7mUri> requestEntity = new HttpEntity<>(data, headers);
        CryptoParerException ex = assertThrows(CryptoParerException.class, () -> {
            post(getBaseUrl() + URL_UNSIGNEDP7M, requestEntity,
                    Resource.class);
        });
        assertEquals(ParerError.ErrorCode.VALIDATION_ERROR, ex.getCode());
    }
}
