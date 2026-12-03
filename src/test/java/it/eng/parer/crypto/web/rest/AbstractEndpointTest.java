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

import java.io.IOException;

import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClient.RequestBodySpec;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import it.eng.parer.crypto.model.exceptions.CryptoParerException;
import it.eng.parer.crypto.service.CertificateService;
import it.eng.parer.crypto.service.CrlService;

/**
 * Base per i test di integrazione sugli endpoint REST: avvia l'applicazione, popola il database
 * delle CA/CRL e fornisce il client HTTP.
 *
 * @author Snidero_L
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "cron.ca.enable=false", "cron.crl.enable=false",
        "spring.datasource.url=jdbc:h2:mem:cryptodb-test;DB_CLOSE_DELAY=-1",
        "logging.level.root=DEBUG", "logging.level.it.eng.parer.crypto=INFO" })
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
abstract class AbstractEndpointTest {

    private RestClient restClient;

    @Value("${server.servlet.context-path:/}")
    private String contextPath;

    @LocalServerPort
    private int port;

    @Autowired
    protected ResourceLoader resourceLoader;

    @Autowired
    private CertificateService certificateService;

    @Autowired
    private CrlService crlService;

    protected String getBaseUrl() {
        return "http://localhost:" + port + contextPath;
    }

    @BeforeAll
    void init() {
        restClient = RestClient.builder()
                .defaultStatusHandler(HttpStatusCode::isError, new CryptoErrorHandler()).build();
    }

    protected <T> T post(String url, Object request, Class<T> responseType) {
        RequestBodySpec spec = restClient.post().uri(url);
        if (request instanceof HttpEntity<?> httpEntity) {
            spec.headers(h -> h.addAll(httpEntity.getHeaders()));
            if (httpEntity.getBody() != null) {
                spec.body(httpEntity.getBody());
            }
        } else if (request != null) {
            spec.body(request);
        }
        return spec.retrieve().body(responseType);
    }

    protected <T> ResponseEntity<T> get(String url, Class<T> responseType) {
        return restClient.get().uri(url).retrieve().toEntity(responseType);
    }

    /**
     * Aggiungo manualmente alcuni dei certificati CA/CRL che mi servono per verificare le firme. Il
     * database delle CA e CRL è vuoto inizialmente.
     *
     * @throws IOException nel caso non trovi il file
     */
    @BeforeEach
    void fillTrustedCADatabase() throws IOException {
        Resource resource = resourceLoader.getResource("classpath:ca-blob.cer");
        Resource tsaInfoCertResource = resourceLoader
                .getResource("classpath:tsa/inforcert-tsa-ca.cer");
        Resource actalisCaResource = resourceLoader
                .getResource("classpath:p7m_b64.xml.p7m.actalis-ca.cer");
        Resource actalisCRLResource = resourceLoader
                .getResource("classpath:p7m_b64.xml.p7m.actalis-crl.cer");
        Resource postecomCaResource = resourceLoader
                .getResource("classpath:firma.tsr.p7m.postecom-ca.cer");
        Resource postecomCRLResource = resourceLoader
                .getResource("classpath:firma.tsr.p7m.postecom-crl.cer");
        Resource arubaCaResource = resourceLoader
                .getResource("classpath:cadesBES_Controfirma_CadesT-ca.cer");
        Resource arubaTsaResource = resourceLoader
                .getResource("classpath:cadesBES_Controfirma_CadesT-tsa.cer");
        Resource telecomCaResource = resourceLoader
                .getResource("classpath:cades+cades_crl_non_conforme.pdf.p7m-arubapec-ca.cer");
        Resource arubapecCaResource = resourceLoader
                .getResource("classpath:cades+cades_crl_non_conforme.pdf.p7m-telecom-ca.cer");
        Resource actalisXadesCaResource = resourceLoader
                .getResource("classpath:xades_con_signeddataobjectproperties.xml-actalis-ca.cer");
        Resource postecertCaResource = resourceLoader
                .getResource("classpath:cades_bes.pdf.p7m-postecert-ca.cer");
        Resource infocertStranoCaResource = resourceLoader
                .getResource("classpath:pades-infocert-ca-strano.cer");
        Resource multicertifyActalisTsaResource = resourceLoader
                .getResource("classpath:tsa/test_non_firma.xml.tsa.cer");
        Resource multicertifyActalisCaResource = resourceLoader
                .getResource("classpath:test_non_firma.xml.ca.cer");
        Resource multicertifyActalisCRLResource = resourceLoader
                .getResource("classpath:test_non_firma.xml.crl.cer");
        Resource p7mmd5Resource = resourceLoader.getResource("classpath:p7m_md5.pdf.p7m.cer");
        Resource pdfFirmeMultipleErroreCrittoCRLResource = resourceLoader
                .getResource("classpath:testPdfFirmeMultipleErroreCritto-crl.crl");

        byte[] caBlob = IOUtils.toByteArray(resource.getURL());
        byte[] tsaInfoCertBlob = IOUtils.toByteArray(tsaInfoCertResource.getURL());
        byte[] actalisCaBlob = IOUtils.toByteArray(actalisCaResource.getURL());
        byte[] actalisCrlBlob = IOUtils.toByteArray(actalisCRLResource.getURL());
        byte[] postecomCaBlob = IOUtils.toByteArray(postecomCaResource.getURL());
        byte[] postecomCrlBlob = IOUtils.toByteArray(postecomCRLResource.getURL());
        byte[] arubaCaBlob = IOUtils.toByteArray(arubaCaResource.getURL());
        byte[] arubaTsaBlob = IOUtils.toByteArray(arubaTsaResource.getURL());
        byte[] telecomCaBlob = IOUtils.toByteArray(telecomCaResource.getURL());
        byte[] arubapecCaBlob = IOUtils.toByteArray(arubapecCaResource.getURL());
        byte[] actalisXadesCaBlob = IOUtils.toByteArray(actalisXadesCaResource.getURL());
        byte[] postecertCaBlob = IOUtils.toByteArray(postecertCaResource.getURL());
        byte[] infocertStranoCaBlob = IOUtils.toByteArray(infocertStranoCaResource.getURL());
        byte[] multicertifyActalisTsaResourceTsaBlob = IOUtils
                .toByteArray(multicertifyActalisTsaResource.getURL());
        byte[] multicertifyActalisTsaResourceCaBlob = IOUtils
                .toByteArray(multicertifyActalisCaResource.getURL());
        byte[] multicertifyActalisCRLResourceBlob = IOUtils
                .toByteArray(multicertifyActalisCRLResource.getURL());
        byte[] p7mmd5ResourceBlob = IOUtils.toByteArray(p7mmd5Resource.getURL());
        byte[] pdfFirmeMultipleErroreCrittoCRLBlob = IOUtils
                .toByteArray(pdfFirmeMultipleErroreCrittoCRLResource.getURL());

        certificateService.addCaCertificate(caBlob);
        certificateService.addCaCertificate(tsaInfoCertBlob);
        certificateService.addCaCertificate(actalisCaBlob);
        crlService.addCRL(actalisCrlBlob);
        certificateService.addCaCertificate(postecomCaBlob);
        crlService.addCRL(postecomCrlBlob);
        certificateService.addCaCertificate(arubaCaBlob);
        certificateService.addCaCertificate(arubaTsaBlob);
        certificateService.addCaCertificate(telecomCaBlob);
        certificateService.addCaCertificate(arubapecCaBlob);
        certificateService.addCaCertificate(actalisXadesCaBlob);
        certificateService.addCaCertificate(postecertCaBlob);
        certificateService.addCaCertificate(infocertStranoCaBlob);
        certificateService.addCaCertificate(multicertifyActalisTsaResourceTsaBlob);
        certificateService.addCaCertificate(multicertifyActalisTsaResourceCaBlob);
        certificateService.addCaCertificate(p7mmd5ResourceBlob);
        crlService.addCRL(multicertifyActalisCRLResourceBlob);
        crlService.addCRL(pdfFirmeMultipleErroreCrittoCRLBlob);
    }

    /**
     * Gestione degli errori della cryptolibrary.
     */
    private static class CryptoErrorHandler implements RestClient.ResponseSpec.ErrorHandler {

        private final ObjectMapper objectMapper = new ObjectMapper();

        @SuppressWarnings("resource")
        @Override
        public void handle(HttpRequest request, ClientHttpResponse response) throws IOException {
            // avoid unmapped field (see datetime on RestExceptionResponse)
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            throw objectMapper.readValue(response.getBody(), CryptoParerException.class);
        }
    }

}
