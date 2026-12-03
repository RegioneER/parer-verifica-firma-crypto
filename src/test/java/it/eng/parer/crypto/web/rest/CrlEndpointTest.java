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

import static it.eng.parer.crypto.web.util.EndPointCostants.URL_CRL;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.util.Base64;

import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;

import it.eng.parer.crypto.model.ParerCRL;

class CrlEndpointTest extends AbstractEndpointTest {

    /**
     * Effettuo un test sul recupero della CRL del firmatario. Partendo da un db vuoto ho la
     * necessità di inserire prima la CRL che sto cercando. Essendo un test di integrazione lo
     * effettuo tramite le API fornite.
     */
    @Disabled(value = "API da dismettere")
    @Test
    @Deprecated
    void testSearchCrl() throws IOException {
        // Fase 1: inserisco la CRL refernziata dal firmatario
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        ObjectMapper mapper = new ObjectMapper();
        ArrayNode createArrayNode = mapper.createArrayNode();
        createArrayNode.add(
                "ldap://ldap.crs.lombardia.it/cn%3DCDP2%2Cou%3DCRL%20CA%20Firma%20Digitale%202%2Co%3DLombardia%20Informatica%20S.p.A.%2Cc%3DIT?certificateRevocationList");
        createArrayNode.add("http://ca.lispa.it/CAFD2/CDP2");

        HttpEntity<String> requestEntity = new HttpEntity<String>(createArrayNode.toString(),
                headers);

        final ParerCRL expectedCrl = post(getBaseUrl() + URL_CRL,
                requestEntity, ParerCRL.class);

        // Fase 2: effettuo la ricerca utilizzando il certificato del firmatario.
        Resource resource = resourceLoader.getResource("classpath:firmatario-test.cer");

        byte[] blobFilePerFirma = IOUtils.toByteArray(resource.getURL());

        String certificatoFirmatarioBase64 = Base64.getUrlEncoder()
                .encodeToString(blobFilePerFirma);

        String url = getBaseUrl() + URL_CRL + "?certifFirmatarioBase64UrlEncoded="
                + certificatoFirmatarioBase64;

        ResponseEntity<ParerCRL> crlEntity = get(url, ParerCRL.class);
        ParerCRL parerCrl = crlEntity.getBody();
        assertEquals(expectedCrl.getSubjectDN(), parerCrl.getSubjectDN());
    }
}
