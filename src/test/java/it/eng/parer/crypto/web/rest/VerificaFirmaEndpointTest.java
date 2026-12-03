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

import static it.eng.parer.crypto.web.util.EndPointCostants.URL_REPORT_VERIFICA;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.ResourceUtils;

import it.eng.crypto.data.type.SignerType;
import it.eng.crypto.utils.VerificheEnums;
import it.eng.parer.crypto.model.CryptoEnums;
import it.eng.parer.crypto.model.exceptions.CryptoParerException;
import it.eng.parer.crypto.model.exceptions.ParerError;
import it.eng.parer.crypto.model.verifica.CryptoAroCompDoc;
import it.eng.parer.crypto.model.verifica.input.CryptoDataToValidate;
import it.eng.parer.crypto.model.verifica.input.CryptoDataToValidateBody;
import it.eng.parer.crypto.model.verifica.input.CryptoDataToValidateDataUri;
import it.eng.parer.crypto.model.verifica.input.CryptoDataToValidateMetadata;
import it.eng.parer.crypto.model.verifica.input.CryptoDataToValidateMetadataFile;
import it.eng.parer.crypto.model.verifica.input.CryptoDocumentoVersato;
import it.eng.parer.crypto.model.verifica.input.CryptoProfiloVerifica;
import it.eng.parer.crypto.model.verifica.input.TipologiaDataRiferimento;
import it.eng.parer.crypto.util.VerificaFirmaTestUtil;

class VerificaFirmaEndpointTest extends AbstractEndpointTest {

    /**
     * Analogo al test precedente ma utilizzando il multipart (endpoint /api)
     *
     * @throws IOException
     */
    @Test
    void testVerificaFirmaMultipart() throws IOException {
        File fileFirmato = ResourceUtils
                .getFile("classpath:firme/xml_sig_controfirma_cert_rev.xml");

        FileSystemResource fileFirmatoRes = new FileSystemResource(fileFirmato);
        CryptoDataToValidateMetadata metadata = new CryptoDataToValidateMetadata();

        Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);
        metadata.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaAllaDataSpecifica(rifVersato.getTime()));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("metadati", metadata);
        body.add("contenuto", fileFirmatoRes);

        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);

        CryptoAroCompDoc componente = post(getBaseUrl() + URL_REPORT_VERIFICA,
                entity, CryptoAroCompDoc.class);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 2);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 0);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.XML_DSIG,
                VerificaFirmaTestUtil.XMLSHA256RSA, 1);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(1),
                SignerType.XML_DSIG,
                VerificaFirmaTestUtil.XMLSHA256RSA, 1);
        VerificaFirmaTestUtil.assertControlloFirmaKO(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CRL,
                VerificheEnums.EsitoControllo.CERTIFICATO_REVOCATO);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.RIF_TEMP_VERS, rifVersato);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(1),
                VerificheEnums.TipoRifTemporale.RIF_TEMP_VERS, rifVersato);

    }

    /**
     * Analogo al test precedente ma utilizzando il multipart (endpoint /api)
     *
     * @throws IOException
     */
    @Test
    void testVerificaFirmaMultipartP7m() throws IOException {
        File fileFirmato = ResourceUtils.getFile("classpath:firme/cades_bes.pdf.p7m");

        FileSystemResource fileFirmatoRes = new FileSystemResource(fileFirmato);
        CryptoDataToValidateMetadata metadata = new CryptoDataToValidateMetadata();

        Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);
        metadata.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaAllaDataSpecifica(rifVersato.getTime()));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("metadati", metadata);
        body.add("contenuto", fileFirmatoRes);

        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);

        CryptoAroCompDoc componente = post(getBaseUrl() + URL_REPORT_VERIFICA,
                entity, CryptoAroCompDoc.class);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 0);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.CADES_BES,
                VerificaFirmaTestUtil.SHA256RSA, 1);
        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.RIF_TEMP_VERS, rifVersato);

    }

    /**
     * Analogo al test precedente ma passando un file binario
     *
     * @throws IOException
     */
    @Test
    void testVerificaFirmaMultipartNoMetadata() throws IOException {

        File fileFirmato = ResourceUtils
                .getFile("classpath:firme/xml_sig_controfirma_cert_rev.xml");

        FileSystemResource fileFirmatoRes = new FileSystemResource(fileFirmato);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("contenuto", fileFirmatoRes);

        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);

        CryptoAroCompDoc componente = post(getBaseUrl() + URL_REPORT_VERIFICA,
                entity, CryptoAroCompDoc.class);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 2);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 0);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.XML_DSIG,
                VerificaFirmaTestUtil.XMLSHA256RSA, 1);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(1),
                SignerType.XML_DSIG,
                VerificaFirmaTestUtil.XMLSHA256RSA, 1);
        VerificaFirmaTestUtil.assertControlloFirmaKO(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CRL, VerificheEnums.EsitoControllo.NON_NECESSARIO);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);

    }

    @Test
    void testVerificaFirmaMultipartTimestampDetached() throws Exception {
        File fileFirmato = ResourceUtils.getFile("classpath:firme/cades_T_1.pdf.p7m");

        FileSystemResource fileFirmatoRes = new FileSystemResource(fileFirmato);

        File marcaDetached = ResourceUtils.getFile("classpath:firme/cades_T_1.pdf.p7m.tsr");

        FileSystemResource marcaDetachedRes = new FileSystemResource(marcaDetached);

        List<FileSystemResource> marcheDetachedList = new ArrayList<>();

        marcheDetachedList.add(marcaDetachedRes);

        CryptoDataToValidateMetadata metadata = new CryptoDataToValidateMetadata();
        metadata.setTipologiaDataRiferimento(TipologiaDataRiferimento.verificaAllaDataDiFirma());
        metadata.setComponentePrincipale(new CryptoDataToValidateMetadataFile("cades_t1.p7m"));
        metadata.setSottoComponentiMarca(Arrays.asList(new CryptoDataToValidateMetadataFile[] {
                new CryptoDataToValidateMetadataFile("cades_t1.tsr") }));
        metadata.setUuid("testVerificaFirmaMultipartTimestampDetached");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("metadati", metadata);
        body.add("contenuto", fileFirmatoRes);
        body.add("marche", marcaDetachedRes);

        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);
        CryptoAroCompDoc componente = post(getBaseUrl() + URL_REPORT_VERIFICA,
                entity, CryptoAroCompDoc.class);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 3);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 2);

        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 2);

        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.CADES_T,
                VerificaFirmaTestUtil.SHA256RSA, 1);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(1),
                SignerType.CADES_BES,
                VerificaFirmaTestUtil.SHA256RSA, 2);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(2),
                SignerType.CADES_BES,
                VerificaFirmaTestUtil.SHA256RSA, 2);
        VerificaFirmaTestUtil.assertFormatoMarcaOK(componente.getAroMarcaComps().get(0),
                SignerType.TSR,
                VerificaFirmaTestUtil.SHA1RSA, 1);
        VerificaFirmaTestUtil.assertFormatoMarcaOK(componente.getAroMarcaComps().get(1),
                SignerType.CADES_T,
                VerificaFirmaTestUtil.SHA256RSA, 1);

        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);
        VerificaFirmaTestUtil.assertControlliMarcaOK(componente.getAroMarcaComps().get(1));

        /*
         * Se non passo i metadati il valore predefinito è il seguente: - contenuto per il file
         * principale - firma_0 ... firma_n-1 per le firme detached - marca_0 ... marca_n-1 per le
         * marche detached
         */
        assertEquals("cades_t1.p7m", componente.getAroMarcaComps().get(1).getIdMarca());
        assertEquals("cades_t1.tsr", componente.getAroMarcaComps().get(0).getIdMarca());

        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.MT_VERS_NORMA,
                componente.getAroMarcaComps().get(1).getTmMarcaTemp());
    }

    @Test
    void testVerificaFirmaMultipartTimestampDetachedNoMetadata() throws Exception {

        File fileFirmato = ResourceUtils.getFile("classpath:firme/cades_T_1.pdf.p7m");

        FileSystemResource fileFirmatoRes = new FileSystemResource(fileFirmato);

        File marcaDetached = ResourceUtils.getFile("classpath:firme/cades_T_1.pdf.p7m.tsr");

        FileSystemResource marcaDetachedRes = new FileSystemResource(marcaDetached);

        List<FileSystemResource> marcheDetachedList = new ArrayList<>();

        marcheDetachedList.add(marcaDetachedRes);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        body.add("contenuto", fileFirmatoRes);
        body.add("marche", marcaDetachedRes);

        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);
        CryptoAroCompDoc componente = post(getBaseUrl() + URL_REPORT_VERIFICA,
                entity, CryptoAroCompDoc.class);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 3);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 2);

        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 2);

        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.CADES_T,
                VerificaFirmaTestUtil.SHA256RSA, 1);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(1),
                SignerType.CADES_BES,
                VerificaFirmaTestUtil.SHA256RSA, 2);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(2),
                SignerType.CADES_BES,
                VerificaFirmaTestUtil.SHA256RSA, 2);
        VerificaFirmaTestUtil.assertFormatoMarcaOK(componente.getAroMarcaComps().get(0),
                SignerType.TSR,
                VerificaFirmaTestUtil.SHA1RSA, 1);
        VerificaFirmaTestUtil.assertFormatoMarcaOK(componente.getAroMarcaComps().get(1),
                SignerType.CADES_T,
                VerificaFirmaTestUtil.SHA256RSA, 1);

        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);
        VerificaFirmaTestUtil.assertControlliMarcaOK(componente.getAroMarcaComps().get(1));

        /*
         * Se non passo i metadati il valore predefinito è il seguente: - contenuto per il file
         * principale - firma_0 ... firma_n-1 per le firme detached - marca_0 ... marca_n-1 per le
         * marche detached
         */
        assertEquals("contenuto", componente.getAroMarcaComps().get(1).getIdMarca());
        assertEquals("marca_0", componente.getAroMarcaComps().get(0).getIdMarca());

        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.MT_VERS_NORMA,
                componente.getAroMarcaComps().get(1).getTmMarcaTemp());

    }

    @Test
    void testInputIncoerente() throws FileNotFoundException {
        File fileFirmato = ResourceUtils.getFile("classpath:firme/cades_T_1.pdf.p7m");

        FileSystemResource fileFirmatoRes = new FileSystemResource(fileFirmato);

        File marcaDetached = ResourceUtils.getFile("classpath:firme/cades_T_1.pdf.p7m.tsr");

        FileSystemResource marcaDetachedRes = new FileSystemResource(marcaDetached);

        List<FileSystemResource> marcheDetachedList = new ArrayList<>();

        marcheDetachedList.add(marcaDetachedRes);

        CryptoDataToValidateMetadata metadata = new CryptoDataToValidateMetadata();
        metadata.setTipologiaDataRiferimento(TipologiaDataRiferimento.verificaAllaDataDiFirma());
        metadata.setComponentePrincipale(new CryptoDataToValidateMetadataFile("cades_t1.p7m"));
        metadata.setSottoComponentiMarca(Arrays.asList(new CryptoDataToValidateMetadataFile[] {
                new CryptoDataToValidateMetadataFile("cades_t1.tsr") }));
        metadata.setUuid("testInputIncoerente");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("metadati", metadata);
        body.add("contenuto", fileFirmatoRes);
        body.add("marche", marcaDetachedRes);
        body.add("marche", marcaDetachedRes);

        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);

        assertThrows(CryptoParerException.class, () -> {
            post(getBaseUrl() + URL_REPORT_VERIFICA, entity,
                    CryptoAroCompDoc.class);
        });
    }

    @Test
    void testVerificaFirmaJson() {

        CryptoDataToValidateDataUri data = new CryptoDataToValidateDataUri();
        data.setContenuto(URI.create(getBaseUrl() + "/" + "cades_T_1.pdf.p7m"));
        data.setMarche(Arrays.asList(URI.create(getBaseUrl() + "/" + "cades_T_1.pdf.p7m.tsr")));

        CryptoDataToValidateMetadata metadata = new CryptoDataToValidateMetadata();
        metadata.setTipologiaDataRiferimento(TipologiaDataRiferimento.verificaAllaDataDiFirma());
        metadata.setComponentePrincipale(new CryptoDataToValidateMetadataFile("cades_t1.p7m"));
        metadata.setSottoComponentiMarca(Arrays.asList(new CryptoDataToValidateMetadataFile[] {
                new CryptoDataToValidateMetadataFile("cades_t1.tsr") }));
        metadata.setUuid("testVerificaFirmaJson");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        CryptoDataToValidateBody body = new CryptoDataToValidateBody();
        body.setData(data);
        body.setMetadata(metadata);

        HttpEntity<CryptoDataToValidateBody> entity = new HttpEntity<>(body, headers);

        CryptoAroCompDoc componente = post(getBaseUrl() + URL_REPORT_VERIFICA,
                entity, CryptoAroCompDoc.class);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 3);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 2);

        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 2);

        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.CADES_T,
                VerificaFirmaTestUtil.SHA256RSA, 1);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(1),
                SignerType.CADES_BES,
                VerificaFirmaTestUtil.SHA256RSA, 2);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(2),
                SignerType.CADES_BES,
                VerificaFirmaTestUtil.SHA256RSA, 2);
        VerificaFirmaTestUtil.assertFormatoMarcaOK(componente.getAroMarcaComps().get(0),
                SignerType.TSR,
                VerificaFirmaTestUtil.SHA1RSA, 1);
        VerificaFirmaTestUtil.assertFormatoMarcaOK(componente.getAroMarcaComps().get(1),
                SignerType.CADES_T,
                VerificaFirmaTestUtil.SHA256RSA, 1);

        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);
        VerificaFirmaTestUtil.assertControlliMarcaOK(componente.getAroMarcaComps().get(1));

        /*
         * Se non passo i metadati il valore predefinito è il seguente: - contenuto per il file
         * principale - firma_0 ... firma_n-1 per le firme detached - marca_0 ... marca_n-1 per le
         * marche detached
         */
        assertEquals("cades_t1.p7m", componente.getAroMarcaComps().get(1).getIdMarca());
        assertEquals("cades_t1.tsr", componente.getAroMarcaComps().get(0).getIdMarca());

        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.MT_VERS_NORMA,
                componente.getAroMarcaComps().get(1).getTmMarcaTemp());
    }

    @Test
    void testConfigurazioneNonCoerente() throws IOException {
        Resource fileFirmato = resourceLoader.getResource("classpath:firme/p7m_pem_sha256.pdf.p7m");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(
                new CryptoDocumentoVersato("P7M_2", IOUtils.toByteArray(fileFirmato.getURL())));

        TipologiaDataRiferimento configurazioneNonCoerente = new TipologiaDataRiferimento(
                CryptoEnums.TipoRifTemporale.RIF_TEMP_VERS, true, 42L);

        input.setTipologiaDataRiferimento(configurazioneNonCoerente);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<CryptoDataToValidate> entity = new HttpEntity<>(input, headers);

        Assertions.assertThrows(CryptoParerException.class, () -> {
            post(getBaseUrl() + URL_REPORT_VERIFICA, entity,
                    CryptoAroCompDoc.class);
        });

    }

    @Test
    void testConfigurazioneNulla() throws IOException {
        Resource fileFirmato = resourceLoader.getResource("classpath:firme/p7m_pem_sha256.pdf.p7m");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(
                new CryptoDocumentoVersato("P7M_3", IOUtils.toByteArray(fileFirmato.getURL())));
        input.setTipologiaDataRiferimento(null);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<CryptoDataToValidate> entity = new HttpEntity<>(input, headers);
        assertThrows(CryptoParerException.class, () -> {
            post(getBaseUrl() + URL_REPORT_VERIFICA, entity,
                    CryptoAroCompDoc.class);
        });
    }

    @Test
    void testProfiloDefault() {

        CryptoDataToValidateDataUri data = new CryptoDataToValidateDataUri();
        data.setContenuto(URI.create(getBaseUrl() + "p7m_pem_sha256.pdf.p7m"));

        CryptoDataToValidateMetadata metadata = new CryptoDataToValidateMetadata();

        CryptoProfiloVerifica profiloVerifica = CryptoProfiloVerifica.profiloDefault();
        metadata.setProfiloVerifica(profiloVerifica);

        CryptoDataToValidateBody body = new CryptoDataToValidateBody();
        body.setData(data);
        body.setMetadata(metadata);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<CryptoDataToValidateBody> entity = new HttpEntity<>(body, headers);
        CryptoAroCompDoc postForObject = post(getBaseUrl() + URL_REPORT_VERIFICA, entity,
                CryptoAroCompDoc.class);
        assertEquals(profiloVerifica, postForObject.getProfiloValidazione());

    }

    @Test
    void testProfiloCustom() {

        CryptoDataToValidateDataUri data = new CryptoDataToValidateDataUri();
        data.setContenuto(URI.create(getBaseUrl() + "p7m_pem_sha256.pdf.p7m"));

        CryptoDataToValidateMetadata metadata = new CryptoDataToValidateMetadata();

        CryptoProfiloVerifica profiloVerificaCustom = new CryptoProfiloVerifica();
        profiloVerificaCustom.setControlloCatenaTrustAbilitato(false);
        profiloVerificaCustom.setControlloCertificatoAbilitato(false);
        profiloVerificaCustom.setControlloCrittograficoAbilitato(true);
        profiloVerificaCustom.setControlloCrlAbilitato(true);
        metadata.setProfiloVerifica(profiloVerificaCustom);

        CryptoDataToValidateBody body = new CryptoDataToValidateBody();
        body.setData(data);
        body.setMetadata(metadata);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<CryptoDataToValidateBody> entity = new HttpEntity<>(body, headers);
        CryptoAroCompDoc postForObject = post(getBaseUrl() + URL_REPORT_VERIFICA, entity,
                CryptoAroCompDoc.class);
        assertEquals(profiloVerificaCustom, postForObject.getProfiloValidazione());

    }

    @Test
    void configurazioneDataRiferimentoNonCoerente() throws IOException {
        Resource fileFirmato = resourceLoader.getResource("classpath:firme/p7m_pem_sha256.pdf.p7m");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(
                new CryptoDocumentoVersato("P7M_3", IOUtils.toByteArray(fileFirmato.getURL())));
        input.setTipologiaDataRiferimento(new TipologiaDataRiferimento(
                CryptoEnums.TipoRifTemporale.RIF_TEMP_VERS, true, 42L));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<CryptoDataToValidate> entity = new HttpEntity<>(input, headers);
        CryptoParerException ex = assertThrows(CryptoParerException.class, () -> {
            post(getBaseUrl() + URL_REPORT_VERIFICA, entity,
                    CryptoAroCompDoc.class);
        });
        assertEquals(ParerError.ErrorCode.VALIDATION_ERROR, ex.getCode());
    }

    @Test
    void testValidationError() {
        CryptoDataToValidate input = new CryptoDataToValidate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<CryptoDataToValidate> entity = new HttpEntity<>(input, headers);
        CryptoParerException ex = assertThrows(CryptoParerException.class, () -> {
            post(getBaseUrl() + URL_REPORT_VERIFICA, entity,
                    CryptoAroCompDoc.class);
        });
        assertEquals(ParerError.ErrorCode.VALIDATION_ERROR, ex.getCode());
    }
}
