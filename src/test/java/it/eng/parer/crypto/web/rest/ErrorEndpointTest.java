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

import static it.eng.parer.crypto.web.util.EndPointCostants.URL_ERRORS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import it.eng.parer.crypto.model.exceptions.ParerError;
import it.eng.parer.crypto.model.exceptions.ParerErrorDoc;

class ErrorEndpointTest extends AbstractEndpointTest {

    @Test
    void testGetErrorDocument() {

        ResponseEntity<ParerErrorDoc> entity = get(
                getBaseUrl() + URL_ERRORS + "/unhandled-exception", ParerErrorDoc.class);
        ParerErrorDoc errorDocument = entity.getBody();
        assertNotNull(errorDocument.getDescription());
        assertEquals(ParerError.ErrorCode.GENERIC_ERROR.urlFriendly(), errorDocument.getCode());
    }
}
