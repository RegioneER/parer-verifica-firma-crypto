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

import static it.eng.parer.crypto.web.util.EndPointCostants.URL_TSD;
import static it.eng.parer.crypto.web.util.EndPointCostants.URL_TST;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import it.eng.parer.crypto.model.ParerTSD;
import it.eng.parer.crypto.model.ParerTST;

class TimestampEndpointTest extends AbstractEndpointTest {

    @Test
    @Deprecated
    @Disabled(value = "API da dismettere")
    void testTimestamp() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        byte[] fileVerSerie = {
                67, 105, 97, 111, 33 };

        Resource resource = new ByteArrayResource(fileVerSerie) {
            @Override
            public String getFilename() {
                return "testTst.txt";
            }
        };

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("description", "TEST-TEST");
        body.add("file", resource);
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        ParerTST postForObject = post(getBaseUrl() + URL_TST, requestEntity,
                ParerTST.class);

        assertNotNull(postForObject.getTimeStampInfo().getGenTime());

    }

    @Test
    @Deprecated
    @Disabled(value = "API da dismettere")
    void testTSD() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        byte[] fileVerSerie = {
                67, 105, 97, 111, 33 };

        Resource resource = new ByteArrayResource(fileVerSerie) {
            @Override
            public String getFilename() {
                return "testTsd.txt";
            }
        };

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("description", "TEST-TSD");
        body.add("file", resource);
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
        ParerTSD postForObject = post(getBaseUrl() + URL_TSD, requestEntity,
                ParerTSD.class);

        assertNotNull(postForObject.getTimeStampTokens()[0].getTimeStampInfo().getGenTime());

    }
}
