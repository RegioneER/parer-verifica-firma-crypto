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

package it.eng.parer.crypto.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

import com.fasterxml.jackson.databind.ObjectMapper;

import it.eng.crypto.data.type.SignerType;
import it.eng.crypto.exception.CryptoSignerException;
import it.eng.crypto.utils.VerificheEnums;
import it.eng.parer.crypto.model.CryptoEnums;
import it.eng.parer.crypto.model.verifica.CryptoAroCompDoc;
import it.eng.parer.crypto.model.verifica.CryptoAroContrMarcaComp;
import it.eng.parer.crypto.model.verifica.CryptoAroFirmaComp;
import it.eng.parer.crypto.model.verifica.CryptoAroMarcaComp;
import it.eng.parer.crypto.model.verifica.input.CryptoDataToValidate;
import it.eng.parer.crypto.model.verifica.input.CryptoDataToValidateMetadata;
import it.eng.parer.crypto.model.verifica.input.CryptoDocumentoVersato;
import it.eng.parer.crypto.model.verifica.input.CryptoProfiloVerifica;
import it.eng.parer.crypto.model.verifica.input.TipologiaDataRiferimento;
import it.eng.parer.crypto.service.model.CryptoDataToValidateData;
import it.eng.parer.crypto.service.model.CryptoDataToValidateFile;
import it.eng.parer.crypto.util.VerificaFirmaTestUtil;
import it.eng.parer.crypto.util.CryptoSpringBootTest;

/**
 *
 * @author Snidero_L
 */
@CryptoSpringBootTest
@TestInstance(Lifecycle.PER_CLASS)
class VerificaFirmaServiceTest {

    @Autowired
    private VerificaFirmaService verificaFirmaService;

    private final Date dataTest = new Date();

    @Autowired
    private ResourceLoader resourceLoader;

    @Autowired
    private CertificateService certificateService;

    @Autowired
    private CrlService crlService;

    /**
     * Aggiungo manualmente alcuni dei certificati CA/CRL che mi servono per verificare le firme. Il
     * database delle CA e CRL è vuoto inizialmente.
     *
     * @throws IOException nel caso non trovi il file
     */
    @BeforeAll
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
        Resource tsaArubaPECResource = resourceLoader.getResource("classpath:tsa/arubapec_tsa.cer");
        Resource crlArubaPECResource = resourceLoader.getResource("classpath:crl/arubapec.crl");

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
        byte[] tsaArubaPECBlob = IOUtils.toByteArray(tsaArubaPECResource.getURL());
        byte[] crlArubaPECBlob = IOUtils.toByteArray(crlArubaPECResource.getURL());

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

        certificateService.addCaCertificate(tsaArubaPECBlob);
        crlService.addCRL(crlArubaPECBlob);
    }

    @Test
    void testVerificaCadesBesPadesT() throws Exception {
        Resource cadesBesPadesT = resourceLoader
                .getResource("classpath:firme/cades_bes+pades_t.pdf.p7m");
        CryptoDataToValidate input = new CryptoDataToValidate();

        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(cadesBesPadesT.getURL())));
        input.setTipologiaDataRiferimento(TipologiaDataRiferimento.verificaAllaDataDiFirma());

        CryptoAroCompDoc output = verificaFirmaService.verificaFirmaAndOrMimetype(input);
        assertNotNull(output);
        // FIXME assertEquals(2, output.getAroBustaCrittogs().size());
    }

    @Test
    void testXadesT_BES() throws Exception {

        // File fileWithSignature = new File(FILE_FOLDER + "/xades_T_1.xml");
        // VerificaFirmaTestUtil.useDataVers(versManager);
        // verificaFirme(componente, fileWithSignature, dataTest);
        Resource fileFirmato = resourceLoader.getResource("classpath:firme/xades_T_1.xml");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        input.setTipologiaDataRiferimento(TipologiaDataRiferimento.verificaAllaDataDiFirma());

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 3);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 2);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 2);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.XADES_T,
                VerificaFirmaTestUtil.XMLSHA256RSA, 1);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(1),
                SignerType.XADES_T,
                VerificaFirmaTestUtil.XMLSHA256RSA, 1);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(2),
                SignerType.XADES_BES,
                VerificaFirmaTestUtil.XMLSHA256RSA, 1);
        VerificaFirmaTestUtil.assertFormatoMarcaOK(componente.getAroMarcaComps().get(0),
                SignerType.XADES_T,
                VerificaFirmaTestUtil.SHA256RSA, 1);
        VerificaFirmaTestUtil.assertFormatoMarcaOK(componente.getAroMarcaComps().get(1),
                SignerType.XADES_T,
                VerificaFirmaTestUtil.SHA256RSA, 1);
        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.MT_VERS_NORMA,
                componente.getAroMarcaComps().get(0).getTmMarcaTemp());
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(1),
                VerificheEnums.TipoRifTemporale.MT_VERS_NORMA,
                componente.getAroMarcaComps().get(1).getTmMarcaTemp());
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(2),
                VerificheEnums.TipoRifTemporale.DATA_FIRMA,
                componente.getAroFirmaComps().get(2).getDtFirma());

    }

    @Test
    void testXML_SIG_CertRevocatoDataVersamento() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/xml_sig_controfirma_cert_rev.xml");
        // VerificaFirmaTestUtil.useDataVers(versManager);
        // versManager.setUseSigninTimeAsReferenceDate(false);
        // verificaFirme(componente, fileWithSignature, dataTest);

        Resource fileFirmato = resourceLoader
                .getResource("classpath:firme/xml_sig_controfirma_cert_rev.xml");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaDataVersamento(dataTest.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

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
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.DATA_VERS, dataTest);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(1),
                VerificheEnums.TipoRifTemporale.DATA_VERS, dataTest);

    }

    @Test
    void testXML_SIG_CertRevocatoDataRiferimento() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/xml_sig_controfirma_cert_rev.xml");
        // VerificaFirmaTestUtil.useRifTempVers(versManager);
        // Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);
        // versManager.setUseSigninTimeAsReferenceDate(false);
        // verificaFirme(componente, fileWithSignature, rifVersato);

        Resource fileFirmato = resourceLoader
                .getResource("classpath:firme/xml_sig_controfirma_cert_rev.xml");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);

        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaAllaDataSpecifica(rifVersato.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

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

    @Test
    void testP7M_PEM_SHA256() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/p7m_pem_sha256.pdf.p7m");
        // VerificaFirmaTestUtil.useDataVers(versManager);
        // verificaFirme(componente, fileWithSignature, dataTest);
        Resource fileFirmato = resourceLoader.getResource("classpath:firme/p7m_pem_sha256.pdf.p7m");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));

        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaDataVersamento(dataTest.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 0);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.P7M,
                VerificaFirmaTestUtil.SHA256RSA, 1);
        VerificaFirmaTestUtil.assertControlloConformitaFirma(componente.getAroFirmaComps().get(0),
                VerificheEnums.EsitoControllo.NON_AMMESSO_DELIB_45_CNIPA);
        VerificaFirmaTestUtil.assertControlloFirmaKO(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CERTIFICATO,
                VerificheEnums.EsitoControllo.CERTIFICATO_SCADUTO);
        VerificaFirmaTestUtil.assertControlloFirmaKO(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CRL, VerificheEnums.EsitoControllo.NON_NECESSARIO);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.DATA_VERS, dataTest);

    }

    /**
     * firma xml: il certificato risulta scaduta dopo il 11/03/2012, la firma non ha data di firma
     *
     * @throws CryptoSignerException
     */
    @Test
    void testXML_SIG() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/xml_sig_enveloping.xml");
        // VerificaFirmaTestUtil.useDataVers(versManager);
        // verificaFirme(componente, fileWithSignature, dataTest);
        Resource fileFirmato = resourceLoader.getResource("classpath:firme/xml_sig_enveloping.xml");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaDataVersamento(dataTest.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 0);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.XML_DSIG,
                VerificaFirmaTestUtil.XMLSHA256RSA, 1);
        VerificaFirmaTestUtil.assertControlloConformitaFirma(componente.getAroFirmaComps().get(0),
                VerificheEnums.EsitoControllo.NON_AMMESSO_DELIB_45_CNIPA);
        VerificaFirmaTestUtil.assertControlloFirmaKO(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CERTIFICATO,
                VerificheEnums.EsitoControllo.CERTIFICATO_SCADUTO);
        VerificaFirmaTestUtil.assertControlloFirmaKO(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CRL, VerificheEnums.EsitoControllo.NON_NECESSARIO);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.DATA_VERS, dataTest);

    }

    /**
     * 1 firme: CadesBES utilizzando il trasferimento multipart
     *
     * @throws Exception
     */
    @Test
    void testCadesBESMultipart() throws Exception {

        Resource fileFirmato = resourceLoader.getResource("classpath:firme/cades_bes.pdf.p7m");

        CryptoDataToValidateData data = new CryptoDataToValidateData();
        data.setContenuto(
                new CryptoDataToValidateFile("documento-principale", fileFirmato.getFile()));
        CryptoDataToValidateMetadata metadata = new CryptoDataToValidateMetadata();

        Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);
        metadata.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaAllaDataSpecifica(rifVersato.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(data,
                metadata);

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
     * 1 firme: CadesBES
     *
     * @throws CryptoSignerException
     */
    @Test
    void testCadesBES() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/cades_bes.pdf.p7m");
        // VerificaFirmaTestUtil.useRifTempVers(versManager);
        // Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);
        // verificaFirme(componente, fileWithSignature, rifVersato);

        Resource fileFirmato = resourceLoader.getResource("classpath:firme/cades_bes.pdf.p7m");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        // input.setReferenceDateType(CryptoEnums.TipoRifTemporale.RIF_TEMP_VERS);
        Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);
        // input.setReferenceDate(rifVersato.getTime());
        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaAllaDataSpecifica(rifVersato.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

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

    @Test
    void test2CadesBES_CRL_Telecom() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/cades+cades_crl_non_conforme.pdf.p7m");
        // VerificaFirmaTestUtil.useRifTempVers(versManager);
        // Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);
        // verificaFirme(componente, fileWithSignature, rifVersato);

        Resource fileFirmato = resourceLoader
                .getResource("classpath:firme/cades+cades_crl_non_conforme.pdf.p7m");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        // input.setReferenceDateType(CryptoEnums.TipoRifTemporale.RIF_TEMP_VERS);
        Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);
        // input.setReferenceDate(rifVersato.getTime());
        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaAllaDataSpecifica(rifVersato.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 2);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 0);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 2);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.CADES_BES,
                VerificaFirmaTestUtil.SHA256RSA, 1);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(1),
                SignerType.CADES_BES,
                VerificaFirmaTestUtil.SHA256RSA, 2);
        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.RIF_TEMP_VERS, rifVersato);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(1),
                VerificheEnums.TipoRifTemporale.RIF_TEMP_VERS, rifVersato);
    }

    /**
     * 1 firme: CadesBES
     *
     * @throws CryptoSignerException
     */
    @Test
    void testCadesBES_Controfirme() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/cades_bes_controfirma.doc.p7m");
        // VerificaFirmaTestUtil.useRifTempVers(versManager);
        // Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);
        // verificaFirme(componente, fileWithSignature, rifVersato);

        Resource fileFirmato = resourceLoader
                .getResource("classpath:firme/cades_bes_controfirma.doc.p7m");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        // input.setReferenceDateType(CryptoEnums.TipoRifTemporale.RIF_TEMP_VERS);
        Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);
        // input.setReferenceDate(rifVersato.getTime());
        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaAllaDataSpecifica(rifVersato.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 2);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 0);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.CADES_BES,
                VerificaFirmaTestUtil.SHA256RSA, 1);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(1),
                SignerType.CADES_BES,
                VerificaFirmaTestUtil.SHA256RSA, 1);
        CryptoAroFirmaComp aroFirmaFiglio = componente.getAroFirmaComps().get(0)
                .getAroControfirmaFirmaFiglios().get(0).getAroFirmaFiglio();
        assertEquals("IT:SSSGPP47D19G570I", aroFirmaFiglio.getCdFirmatario());

        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.RIF_TEMP_VERS, rifVersato);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(1),
                VerificheEnums.TipoRifTemporale.RIF_TEMP_VERS, rifVersato);
    }

    @Test
    void testCadesBES_Controfirma_CadesT() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER +
        // "/cades_bes_controfirma_cades_t.pdf.p7m");
        // VerificaFirmaTestUtil.useRifTempVers(versManager);
        // Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);
        // verificaFirme(componente, fileWithSignature, rifVersato);

        Resource fileFirmato = resourceLoader
                .getResource("classpath:firme/cades_bes_controfirma_cades_t.pdf.p7m");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);
        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaAllaDataSpecifica(rifVersato.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 2);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.CADES_BES,
                VerificaFirmaTestUtil.SHA256RSA, 1);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(1),
                SignerType.CADES_T,
                VerificaFirmaTestUtil.SHA256RSA, 1);
        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.RIF_TEMP_VERS, rifVersato);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(1),
                VerificheEnums.TipoRifTemporale.MT_VERS_NORMA,
                componente.getAroMarcaComps().get(0).getTmMarcaTemp());
    }

    /**
     * 1 firme: CadesBES
     *
     * @throws CryptoSignerException
     */
    @Test
    void testCadesBES_Pades_T() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/cades_bes+pades_t.pdf.p7m");
        // VerificaFirmaTestUtil.useRifTempVers(versManager);
        // Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);
        // verificaFirme(componente, fileWithSignature, rifVersato);

        Resource fileFirmato = resourceLoader
                .getResource("classpath:firme/cades_bes+pades_t.pdf.p7m");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);
        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaAllaDataSpecifica(rifVersato.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 2);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 2);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.CADES_BES,
                VerificaFirmaTestUtil.SHA256RSA, 1);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(1),
                SignerType.PADES,
                VerificaFirmaTestUtil.SHA256RSA, 2);
        VerificaFirmaTestUtil.assertFormatoMarcaOK(componente.getAroMarcaComps().get(0),
                SignerType.PADES,
                VerificaFirmaTestUtil.SHA256RSA, 2);
        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.RIF_TEMP_VERS, rifVersato);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(1),
                VerificheEnums.TipoRifTemporale.MT_VERS_NORMA,
                componente.getAroMarcaComps().get(0).getTmMarcaTemp());
    }

    @Test
    void testP7M_B64_DataFirma() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/p7m_b64.xml.p7m");
        // VerificaFirmaTestUtil.useDataVers(versManager);
        // verificaFirme(componente, fileWithSignature, dataTest);

        Resource fileFirmato = resourceLoader.getResource("classpath:firme/p7m_b64.xml.p7m");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        input.setTipologiaDataRiferimento(TipologiaDataRiferimento.verificaAllaDataDiFirma());

        input.setProfiloVerifica(new CryptoProfiloVerifica().setControlloCrlAbilitato(true));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 0);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.P7M,
                VerificaFirmaTestUtil.SHA1RSA, 1);
        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);

        VerificaFirmaTestUtil.assertControlloFirmaSpecificoOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CATENA_TRUSTED,
                VerificheEnums.EsitoControllo.POSITIVO);
        VerificaFirmaTestUtil.assertControlloFirmaSpecificoOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CATENA_TRUSTED_ABILITATO,
                VerificheEnums.EsitoControllo.POSITIVO);
        VerificaFirmaTestUtil.assertControlloFirmaSpecificoOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CERTIFICATO, VerificheEnums.EsitoControllo.POSITIVO);
        VerificaFirmaTestUtil.assertControlloFirmaSpecificoOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CRITTOGRAFICO, VerificheEnums.EsitoControllo.POSITIVO);
        VerificaFirmaTestUtil.assertControlloFirmaSpecificoOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CRITTOGRAFICO_ABILITATO,
                VerificheEnums.EsitoControllo.POSITIVO);
        VerificaFirmaTestUtil.assertControlloFirmaSpecificoOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CRL, VerificheEnums.EsitoControllo.POSITIVO);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.DATA_FIRMA,
                componente.getAroFirmaComps().get(0).getDtFirma());
    }

    @Test
    void testP7M_B64_RifTemp() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/p7m_b64.xml.p7m");
        // VerificaFirmaTestUtil.useRifTempVers(versManager);
        // Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);
        // verificaFirme(componente, fileWithSignature, rifVersato);

        Resource fileFirmato = resourceLoader.getResource("classpath:firme/p7m_b64.xml.p7m");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);

        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaAllaDataSpecifica(rifVersato.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 0);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.P7M,
                VerificaFirmaTestUtil.SHA1RSA, 1);
        VerificaFirmaTestUtil.assertControlloFirmaKO(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CATENA_TRUSTED,
                VerificheEnums.EsitoControllo.NEGATIVO);
        VerificaFirmaTestUtil.assertControlloFirmaKO(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CERTIFICATO,
                VerificheEnums.EsitoControllo.CERTIFICATO_SCADUTO);
        VerificaFirmaTestUtil.assertControlloFirmaKO(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CRL, VerificheEnums.EsitoControllo.NON_NECESSARIO);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.RIF_TEMP_VERS, rifVersato);
    }

    @Test
    void testAbilitazioni() throws Exception {

        Resource fileFirmato = resourceLoader.getResource("classpath:firme/p7m_b64.xml.p7m");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);

        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaAllaDataSpecifica(rifVersato.getTime()));
        input.setProfiloVerifica(new CryptoProfiloVerifica().setControlloCatenaTrustAbilitato(false)
                .setControlloCertificatoAbilitato(false));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 0);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.P7M,
                VerificaFirmaTestUtil.SHA1RSA, 1);
        VerificaFirmaTestUtil.assertControlloFirmaKO(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CATENA_TRUSTED,
                VerificheEnums.EsitoControllo.DISABILITATO);
        VerificaFirmaTestUtil.assertControlloFirmaKO(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CERTIFICATO,
                VerificheEnums.EsitoControllo.DISABILITATO);
        VerificaFirmaTestUtil.assertControlloFirmaKO(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CRL, VerificheEnums.EsitoControllo.NON_NECESSARIO);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.RIF_TEMP_VERS, rifVersato);
    }

    /**
     * 3 firme: CADES_T + 2 CadesBES
     *
     * @throws CryptoSignerException
     */
    @Test
    void testCadesT_BES() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/cades_T_1.pdf.p7m");
        // VerificaFirmaTestUtil.useDataVers(versManager);
        // verificaFirme(componente, fileWithSignature, dataTest);

        Resource fileFirmato = resourceLoader.getResource("classpath:firme/cades_T_1.pdf.p7m");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        input.setTipologiaDataRiferimento(TipologiaDataRiferimento.verificaAllaDataDiFirma());

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 3);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 1);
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
                SignerType.CADES_T,
                VerificaFirmaTestUtil.SHA256RSA, 1);
        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.MT_VERS_NORMA,
                componente.getAroMarcaComps().get(0).getTmMarcaTemp());
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(1),
                VerificheEnums.TipoRifTemporale.DATA_FIRMA,
                componente.getAroFirmaComps().get(1).getDtFirma());
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(2),
                VerificheEnums.TipoRifTemporale.DATA_FIRMA,
                componente.getAroFirmaComps().get(2).getDtFirma());
    }

    @Test
    void testCadesT_BES_TSR() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/cades_T_1.pdf.p7m");
        // File marcaDetached = new File(FILE_FOLDER + "/cades_T_1.pdf.p7m.tsr");
        // VerificaFirmaTestUtil.useDataVers(versManager);
        // verificaFirme(componente, fileWithSignature, sottoComponente, marcaDetached, dataTest);

        Resource fileFirmato = resourceLoader.getResource("classpath:firme/cades_T_1.pdf.p7m");
        Resource marcaDetached = resourceLoader
                .getResource("classpath:firme/cades_T_1.pdf.p7m.tsr");

        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        input.setSottoComponentiMarca(List.of(new CryptoDocumentoVersato("tsr-versato",
                IOUtils.toByteArray(marcaDetached.getURL()))));
        // input.setReferenceDateType(CryptoEnums.TipoRifTemporale.DATA_VERS);
        // input.setReferenceDate(dataTest.getTime());

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 3);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 2);
        // VerificaFirmaTestUtil.assertNumeroDiFirmeSottoComponenteOK(sottoComponente, 0);
        // VerificaFirmaTestUtil.assertNumeroDiMarcheSottoComponenteOK(sottoComponente, 1);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 2);
        // VerificaFirmaTestUtil.assertNumeroDiBusteSottoComponenteOK(sottoComponente, 1);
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
        // VerificaFirmaTestUtil.assertFormatoMarcaOK(sottoComponente.getAroBustaCrittogs().get(0).getAroMarcaComps().get(0),
        // SignerType.TSR, VerificaFirmaTestUtil.SHA1RSA, 1);
        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);
        VerificaFirmaTestUtil.assertControlliMarcaOK(componente.getAroMarcaComps().get(1));
        assertEquals("documento-principale", componente.getAroMarcaComps().get(1).getIdMarca());
        assertEquals("tsr-versato", componente.getAroMarcaComps().get(0).getIdMarca());

        // VerificaFirmaTestUtil.assertControlloMarcaKO(sottoComponente.getAroBustaCrittogs().get(0).getAroMarcaComps().get(0),
        // VerificheEnums.TipoControlli.CATENA_TRUSTED, VerificheEnums.EsitoControllo.NEGATIVO);
        // VerificaFirmaTestUtil.assertControlloMarcaKO(sottoComponente.getAroBustaCrittogs().get(0).getAroMarcaComps().get(0),
        // VerificheEnums.TipoControlli.CRL, VerificheEnums.EsitoControllo.NON_NECESSARIO);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.MT_VERS_NORMA,
                componente.getAroMarcaComps().get(1).getTmMarcaTemp());
        // VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(1),
        // VerificheEnums.TipoRifTemporale.MT_VERS_NORMA,
        // sottoComponente.getAroBustaCrittogs().get(0).getAroMarcaComps().get(0).getTmMarcaTemp());
        // VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(2),
        // VerificheEnums.TipoRifTemporale.MT_VERS_NORMA,
        // sottoComponente.getAroBustaCrittogs().get(0).getAroMarcaComps().get(0).getTmMarcaTemp());
    }

    @Test
    void testFileNonFirmato_TSR() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/test_non_firma.xml");
        // File marcaDetached = new File(FILE_FOLDER + "/test_non_firma.xml.tsr");
        // VerificaFirmaTestUtil.useDataVers(versManager);
        // verificaFirme(componente, fileWithSignature, sottoComponente, marcaDetached, dataTest);

        Resource fileFirmato = resourceLoader.getResource("classpath:firme/test_non_firma.xml");
        Resource marcaDetached = resourceLoader
                .getResource("classpath:firme/test_non_firma.xml.tsr");

        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        input.setSottoComponentiMarca(List.of(new CryptoDocumentoVersato("tsr-versato",
                IOUtils.toByteArray(marcaDetached.getURL()))));
        // input.setReferenceDateType(CryptoEnums.TipoRifTemporale.DATA_VERS);
        // input.setReferenceDate(dataTest.getTime());

        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaDataVersamento(dataTest.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 1);
        assertEquals("tsr-versato", componente.getAroMarcaComps().get(0).getIdMarca());
        // VerificaFirmaTestUtil.assertNumeroDiFirmeSottoComponenteOK(sottoComponente, 0);
        // VerificaFirmaTestUtil.assertNumeroDiMarcheSottoComponenteOK(sottoComponente, 1);
        // VerificaFirmaTestUtil.assertNumeroDiBusteSottoComponenteOK(sottoComponente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        // VerificaFirmaTestUtil.assertFormatoMarcaOK(sottoComponente.getAroBustaCrittogs().get(0).getAroMarcaComps().get(0),
        // SignerType.TSR, VerificaFirmaTestUtil.SHA1RSA, 1);
        VerificaFirmaTestUtil.assertFormatoMarcaOK(componente.getAroMarcaComps().get(0),
                SignerType.TSR,
                VerificaFirmaTestUtil.SHA1RSA, 1);

        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);
        // VerificaFirmaTestUtil.assertControlliMarcaOK(sottoComponente.getAroBustaCrittogs().get(0).getAroMarcaComps().get(0));
        VerificaFirmaTestUtil.assertControlliMarcaOK(componente.getAroMarcaComps().get(0));

    }

    @Test
    void testP7M_TSR() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/firma.tsr.p7m");
        // File marcaDetached = new File(FILE_FOLDER + "/firma.tsr.p7m.tsr");
        // VerificaFirmaTestUtil.useDataVers(versManager);
        // verificaFirme(componente, fileWithSignature, sottoComponente, marcaDetached, dataTest);
        //
        Resource fileFirmato = resourceLoader.getResource("classpath:firme/firma.tsr.p7m");
        Resource marcaDetached = resourceLoader.getResource("classpath:firme/firma.tsr.p7m.tsr");

        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        input.setSottoComponentiMarca(List.of(new CryptoDocumentoVersato("tsr-detached",
                IOUtils.toByteArray(marcaDetached.getURL()))));
        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaDataVersamento(dataTest.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 2);
        VerificaFirmaTestUtil.assertNumeroTotaleComponentiVersati(componente, 2);
        // VerificaFirmaTestUtil.assertNumeroDiFirmeSottoComponenteOK(sottoComponente, 0);
        // VerificaFirmaTestUtil.assertNumeroDiMarcheSottoComponenteOK(sottoComponente, 1);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 2);
        // VerificaFirmaTestUtil.assertNumeroDiBusteSottoComponenteOK(sottoComponente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.CADES_BES,
                VerificaFirmaTestUtil.SHA256RSA, 1);
        // VerificaFirmaTestUtil.assertFormatoMarcaOK(sottoComponente.getAroBustaCrittogs().get(0).getAroMarcaComps().get(0),
        // SignerType.TSR, VerificaFirmaTestUtil.SHA1RSA, 1);
        VerificaFirmaTestUtil.assertFormatoMarcaOK(componente.getAroMarcaComps().get(1),
                SignerType.TSR,
                VerificaFirmaTestUtil.SHA1RSA, 2);
        VerificaFirmaTestUtil.assertControlloConformitaMarca(componente.getAroMarcaComps().get(1),
                VerificheEnums.EsitoControllo.FORMATO_NON_CONOSCIUTO);
        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);

        VerificaFirmaTestUtil.assertControlloMarcaKO(componente.getAroMarcaComps().get(0),
                VerificheEnums.TipoControlli.CATENA_TRUSTED,
                VerificheEnums.EsitoControllo.NEGATIVO);
        VerificaFirmaTestUtil.assertControlloMarcaKO(componente.getAroMarcaComps().get(0),
                VerificheEnums.TipoControlli.CRL, VerificheEnums.EsitoControllo.NON_NECESSARIO);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.MT_VERS_NORMA,
                componente.getAroMarcaComps().get(0).getTmMarcaTemp());
    }

    @Test
    void testP7M_MD5() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/p7m_md5.pdf.p7m");
        // VerificaFirmaTestUtil.useDataVers(versManager);
        // versManager.setUseSigninTimeAsReferenceDate(false);
        // verificaFirme(componente, fileWithSignature, dataTest);

        Resource fileFirmato = resourceLoader.getResource("classpath:firme/p7m_md5.pdf.p7m");

        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaDataVersamento(dataTest.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 0);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.P7M, VerificaFirmaTestUtil.MD5RSA,
                1);
        VerificaFirmaTestUtil.assertControlloConformitaFirma(componente.getAroFirmaComps().get(0),
                VerificheEnums.EsitoControllo.NON_AMMESSO_DELIB_45_CNIPA);
        // VerificaFirmaTestUtil.assertControlloFirmaSpecificoOK(componente.getAroFirmaComps().get(0),
        // VerificheEnums.TipoControlli.CATENA_TRUSTED, VerificheEnums.EsitoControllo.POSITIVO);
        VerificaFirmaTestUtil.assertControlloFirmaKO(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CERTIFICATO,
                VerificheEnums.EsitoControllo.CERTIFICATO_ERRATO);
        VerificaFirmaTestUtil.assertControlloFirmaKO(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CRL, VerificheEnums.EsitoControllo.NON_NECESSARIO);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.DATA_VERS, dataTest);
    }

    @Test
    void testTSD_Cades_BES() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/tsd_cades_bes.p7m.tsd");
        // VerificaFirmaTestUtil.useRifTempVers(versManager);
        // Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);
        // verificaFirme(componente, fileWithSignature, rifVersato);

        Resource fileFirmato = resourceLoader.getResource("classpath:firme/tsd_cades_bes.p7m.tsd");

        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);

        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaAllaDataSpecifica(rifVersato.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 2);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.CADES_BES,
                VerificaFirmaTestUtil.SHA256RSA, 2);
        VerificaFirmaTestUtil.assertFormatoMarcaOK(componente.getAroMarcaComps().get(0),
                SignerType.TSD,
                VerificaFirmaTestUtil.SHA256RSA, 1);
        VerificaFirmaTestUtil.assertControlloConformitaFirma(componente.getAroFirmaComps().get(0),
                VerificheEnums.EsitoControllo.POSITIVO);
        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.MT_VERS_NORMA,
                componente.getAroMarcaComps().get(0).getTmMarcaTemp());
    }

    /**
     * TSD con marca temporale firmata ECDSA (Namirial): il controllo crittografico della marca non
     * deve fallire per algoritmo di firma non RSA e l'algoritmo deve essere riportato
     * correttamente. Le CA/CRL della TSA non sono caricate: non si verificano catena e CRL.
     */
    @Test
    void testTSD_Cades_BES_MarcaEcdsa() throws Exception {
        Resource fileFirmato = resourceLoader
                .getResource("classpath:firme/tsd_cades_bes_tsa_ecdsa.tsd");

        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        Date rifVersato = VerificaFirmaTestUtil.getDate(1, Calendar.DECEMBER, 2026);
        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaAllaDataSpecifica(rifVersato.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 2);
        CryptoAroMarcaComp marca = componente.getAroMarcaComps().get(0);
        VerificaFirmaTestUtil.assertFormatoMarcaOK(marca, SignerType.TSD,
                VerificaFirmaTestUtil.SHA256ECDSA, 1);
        VerificaFirmaTestUtil.assertControlloConformitaMarca(marca,
                VerificheEnums.EsitoControllo.POSITIVO);
        for (CryptoAroContrMarcaComp controllo : marca.getAroContrMarcaComps()) {
            if (VerificheEnums.TipoControlli.CRITTOGRAFICO.name().equals(controllo.getTiContr())) {
                assertEquals(VerificheEnums.EsitoControllo.POSITIVO.name(),
                        controllo.getTiEsitoContrMarca());
            }
        }
    }

    @Test
    void testTSR_VersatoComeComponente() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/cades_T_1.pdf.p7m.tsr");
        // VerificaFirmaTestUtil.useRifTempVers(versManager);
        // Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);
        // verificaFirme(componente, fileWithSignature, rifVersato);

        Resource fileFirmato = resourceLoader.getResource("classpath:firme/cades_T_1.pdf.p7m.tsr");

        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);
        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaAllaDataSpecifica(rifVersato.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoMarcaOK(componente.getAroMarcaComps().get(0),
                SignerType.TSR,
                VerificaFirmaTestUtil.SHA1RSA, 1);
        VerificaFirmaTestUtil.assertControlloConformitaMarca(componente.getAroMarcaComps().get(0),
                VerificheEnums.EsitoControllo.FORMATO_NON_CONOSCIUTO);
        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);
        VerificaFirmaTestUtil.assertControlloMarcaKO(componente.getAroMarcaComps().get(0),
                VerificheEnums.TipoControlli.CATENA_TRUSTED,
                VerificheEnums.EsitoControllo.NEGATIVO);
        VerificaFirmaTestUtil.assertControlloMarcaKO(componente.getAroMarcaComps().get(0),
                VerificheEnums.TipoControlli.CRL, VerificheEnums.EsitoControllo.NON_NECESSARIO);

    }

    @Test
    void testTSD_Cades_T() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/tsd_cades_T.pdf.p7m.tsd");
        // VerificaFirmaTestUtil.useDataVers(versManager);
        // verificaFirme(componente, fileWithSignature, dataTest);
        Resource fileFirmato = resourceLoader
                .getResource("classpath:firme/tsd_cades_T.pdf.p7m.tsd");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaDataVersamento(dataTest.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 3);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 2);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 3);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.CADES_T,
                VerificaFirmaTestUtil.SHA256RSA, 2);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(1),
                SignerType.CADES_BES,
                VerificaFirmaTestUtil.SHA256RSA, 3);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(2),
                SignerType.CADES_BES,
                VerificaFirmaTestUtil.SHA256RSA, 3);
        VerificaFirmaTestUtil.assertFormatoMarcaOK(componente.getAroMarcaComps().get(0),
                SignerType.TSD,
                VerificaFirmaTestUtil.SHA1RSA, 1);
        VerificaFirmaTestUtil.assertFormatoMarcaOK(componente.getAroMarcaComps().get(1),
                SignerType.CADES_T,
                VerificaFirmaTestUtil.SHA256RSA, 2);
        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);
        VerificaFirmaTestUtil.assertControlloMarcaKO(componente.getAroMarcaComps().get(0),
                VerificheEnums.TipoControlli.CATENA_TRUSTED,
                VerificheEnums.EsitoControllo.NEGATIVO);
        VerificaFirmaTestUtil.assertControlloMarcaKO(componente.getAroMarcaComps().get(0),
                VerificheEnums.TipoControlli.CRL, VerificheEnums.EsitoControllo.NON_NECESSARIO);
        VerificaFirmaTestUtil.assertControlliMarcaOK(componente.getAroMarcaComps().get(1));
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.MT_VERS_NORMA,
                componente.getAroMarcaComps().get(1).getTmMarcaTemp());
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(1),
                VerificheEnums.TipoRifTemporale.MT_VERS_NORMA,
                componente.getAroMarcaComps().get(0).getTmMarcaTemp());
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(2),
                VerificheEnums.TipoRifTemporale.MT_VERS_NORMA,
                componente.getAroMarcaComps().get(0).getTmMarcaTemp());
    }

    @Test
    void testTSD_Cades_T_TSR() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/tsd_cades_T.pdf.p7m.tsd");
        // File marcaDetached = new File(FILE_FOLDER + "/tsd_cades_T.pdf.p7m.tsd.tsr");
        // VerificaFirmaTestUtil.useDataVers(versManager);
        // verificaFirme(componente, fileWithSignature, sottoComponente, marcaDetached, dataTest);

        Resource fileFirmato = resourceLoader
                .getResource("classpath:firme/tsd_cades_T.pdf.p7m.tsd");
        Resource marcaDetached = resourceLoader
                .getResource("classpath:firme/tsd_cades_T.pdf.p7m.tsd.tsr");

        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        input.setSottoComponentiMarca(List.of(new CryptoDocumentoVersato("marca-detached",
                IOUtils.toByteArray(marcaDetached.getURL()))));

        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaDataVersamento(dataTest.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 3);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 3);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 3);
        // VerificaFirmaTestUtil.assertNumeroDiFirmeSottoComponenteOK(sottoComponente, 0);
        // VerificaFirmaTestUtil.assertNumeroDiMarcheSottoComponenteOK(sottoComponente, 1);
        // VerificaFirmaTestUtil.assertNumeroDiBusteSottoComponenteOK(sottoComponente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.CADES_T,
                VerificaFirmaTestUtil.SHA256RSA, 2);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(1),
                SignerType.CADES_BES,
                VerificaFirmaTestUtil.SHA256RSA, 3);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(2),
                SignerType.CADES_BES,
                VerificaFirmaTestUtil.SHA256RSA, 3);
        VerificaFirmaTestUtil.assertFormatoMarcaOK(componente.getAroMarcaComps().get(1),
                SignerType.TSD,
                VerificaFirmaTestUtil.SHA1RSA, 1);
        VerificaFirmaTestUtil.assertFormatoMarcaOK(componente.getAroMarcaComps().get(2),
                SignerType.CADES_T,
                VerificaFirmaTestUtil.SHA256RSA, 2);
        // VerificaFirmaTestUtil.assertFormatoMarcaOK(sottoComponente.getAroBustaCrittogs().get(0).getAroMarcaComps().get(0),
        // SignerType.TSR, VerificaFirmaTestUtil.SHA1RSA, 1);
        VerificaFirmaTestUtil.assertFormatoMarcaOK(componente.getMarche("marca-detached").get(0),
                SignerType.TSR,
                VerificaFirmaTestUtil.SHA1RSA, 1);
        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);
        VerificaFirmaTestUtil.assertControlloMarcaKO(componente.getAroMarcaComps().get(0),
                VerificheEnums.TipoControlli.CATENA_TRUSTED,
                VerificheEnums.EsitoControllo.NEGATIVO);
        VerificaFirmaTestUtil.assertControlloMarcaKO(componente.getAroMarcaComps().get(0),
                VerificheEnums.TipoControlli.CRL, VerificheEnums.EsitoControllo.NON_NECESSARIO);
        VerificaFirmaTestUtil.assertControlloMarcaKO(componente.getAroMarcaComps().get(1),
                VerificheEnums.TipoControlli.CATENA_TRUSTED,
                VerificheEnums.EsitoControllo.NEGATIVO);
        VerificaFirmaTestUtil.assertControlloMarcaKO(componente.getAroMarcaComps().get(1),
                VerificheEnums.TipoControlli.CRL, VerificheEnums.EsitoControllo.NON_NECESSARIO);
        VerificaFirmaTestUtil.assertControlliMarcaOK(componente.getAroMarcaComps().get(2));
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.MT_VERS_NORMA,
                componente.getAroMarcaComps().get(2).getTmMarcaTemp());
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(1),
                VerificheEnums.TipoRifTemporale.MT_VERS_NORMA,
                componente.getAroMarcaComps().get(1).getTmMarcaTemp());
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(2),
                VerificheEnums.TipoRifTemporale.MT_VERS_NORMA,
                componente.getAroMarcaComps().get(1).getTmMarcaTemp());
    }

    @Test
    void testMarcheMultiple() throws Exception {

        Resource fileFirmato = resourceLoader.getResource("classpath:firme/328730788_C3");
        Resource marcaDetached1 = resourceLoader.getResource("classpath:firme/328730788_C3_SC1");
        Resource marcaDetached2 = resourceLoader.getResource("classpath:firme/328730788_C3_SC2");

        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        input.setSottoComponentiMarca(List.of(
                new CryptoDocumentoVersato("marca-detached1",
                        IOUtils.toByteArray(marcaDetached1.getURL())),
                new CryptoDocumentoVersato("marca-detached2",
                        IOUtils.toByteArray(marcaDetached2.getURL()))));

        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaDataVersamento(dataTest.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 2);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 2);

        long expectedTimestamp = 1_545_058_728_000L;
        long actualTimestamp = componente.getAroMarcaComps().get(0).getTmMarcaTemp().getTime();
        assertEquals(expectedTimestamp, actualTimestamp);

        String expectedIdMarca = "marca-detached1";
        String actualIdMarca = componente.getAroMarcaComps().get(0).getIdMarca();
        assertEquals(expectedIdMarca, actualIdMarca);

    }

    /**
     * 3 firme: CADES_T + 2 CadesBES
     *
     * @throws CryptoSignerException
     */
    @Test
    void testPades() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/pades.pdf");
        // VerificaFirmaTestUtil.useDataVers(versManager);
        // verificaFirme(componente, fileWithSignature, dataTest);

        Resource fileFirmato = resourceLoader.getResource("classpath:firme/pades.pdf");

        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(
                new CryptoDocumentoVersato("pades", IOUtils.toByteArray(fileFirmato.getURL())));
        // input.setReferenceDateType(CryptoEnums.TipoRifTemporale.DATA_FIRMA);
        //// Date dataRiferimento = VerificaFirmaTestUtil.getDate(10, Calendar.JUNE, 2014);
        // input.setReferenceDate(dataTest.getTime());
        // input.setUseSigningDate(true);
        input.setTipologiaDataRiferimento(TipologiaDataRiferimento.verificaAllaDataDiFirma());

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 0);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.PADES,
                VerificaFirmaTestUtil.SHA256RSA, 1);
        VerificaFirmaTestUtil.assertControlloConformitaFirma(componente.getAroFirmaComps().get(0),
                VerificheEnums.EsitoControllo.POSITIVO);
        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.DATA_FIRMA,
                componente.getAroFirmaComps().get(0).getDtFirma());
    }

    /**
     * Valida alla data di firma
     *
     * @throws CryptoSignerException
     */
    @Test
    void testPDFSig() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/pdf_dsig.pdf");
        // VerificaFirmaTestUtil.useDataVers(versManager);
        // verificaFirme(componente, fileWithSignature, dataTest);
        Resource fileFirmato = resourceLoader.getResource("classpath:firme/pdf_dsig.pdf");

        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("test-pdf-dsig",
                IOUtils.toByteArray(fileFirmato.getURL())));
        // input.setReferenceDateType(CryptoEnums.TipoRifTemporale.DATA_FIRMA);
        // input.setReferenceDate(dataTest.getTime());
        // input.setUseSigningDate(true);
        input.setTipologiaDataRiferimento(TipologiaDataRiferimento.verificaAllaDataDiFirma());

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 0);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.PDF_DSIG,
                VerificaFirmaTestUtil.SHA1RSA, 1);
        VerificaFirmaTestUtil.assertControlloConformitaFirma(componente.getAroFirmaComps().get(0),
                VerificheEnums.EsitoControllo.POSITIVO);
        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.DATA_FIRMA,
                componente.getAroFirmaComps().get(0).getDtFirma());
    }

    @Test
    void testPDFSigScaduta() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/pdf_dsig_scaduta.pdf");
        // VerificaFirmaTestUtil.useDataVers(versManager);
        // verificaFirme(componente, fileWithSignature, dataTest);

        Resource fileFirmato = resourceLoader.getResource("classpath:firme/pdf_dsig_scaduta.pdf");

        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("test-pdf-dsig-scaduto",
                IOUtils.toByteArray(fileFirmato.getURL())));
        // input.setReferenceDateType(CryptoEnums.TipoRifTemporale.DATA_FIRMA);
        // input.setReferenceDate(dataTest.getTime());
        // input.setUseSigningDate(true);
        input.setTipologiaDataRiferimento(TipologiaDataRiferimento.verificaAllaDataDiFirma());

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 0);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.PDF_DSIG,
                VerificaFirmaTestUtil.SHA1RSA, 1);
        VerificaFirmaTestUtil.assertControlloConformitaFirma(componente.getAroFirmaComps().get(0),
                VerificheEnums.EsitoControllo.NON_AMMESSO_DELIB_45_CNIPA);
        VerificaFirmaTestUtil.assertControlloFirmaKO(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CATENA_TRUSTED,
                VerificheEnums.EsitoControllo.NEGATIVO);
        VerificaFirmaTestUtil.assertControlloFirmaKO(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CRL,
                VerificheEnums.EsitoControllo.CRL_NON_SCARICABILE);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.DATA_FIRMA,
                componente.getAroFirmaComps().get(0).getDtFirma());
    }

    /**
     * 3 firme: CADES_T + 2 CadesBES
     *
     * @throws CryptoSignerException
     */
    @Test
    void testCadesBES_ErroreCrittografico() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/cades_bes_errore_critto.p7m");
        // VerificaFirmaTestUtil.useDataVers(versManager);
        // verificaFirme(componente, fileWithSignature, dataTest);

        Resource fileFirmato = resourceLoader
                .getResource("classpath:firme/cades_bes_errore_critto.p7m");

        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(
                new CryptoDocumentoVersato("cades-bes", IOUtils.toByteArray(fileFirmato.getURL())));
        // input.setReferenceDateType(CryptoEnums.TipoRifTemporale.DATA_FIRMA);
        // input.setReferenceDate(dataTest.getTime());
        // input.setUseSigningDate(true);
        input.setTipologiaDataRiferimento(TipologiaDataRiferimento.verificaAllaDataDiFirma());

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 0);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.CADES_BES,
                VerificaFirmaTestUtil.SHA256RSA, 1);
        VerificaFirmaTestUtil.assertControlloFirmaKO(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CRITTOGRAFICO);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.DATA_FIRMA,
                componente.getAroFirmaComps().get(0).getDtFirma());
    }

    /**
     * 1 firme: M7M + 1 marca
     *
     * @throws CryptoSignerException
     */
    @Test
    void testM7M() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/m7m_ok.pdf.m7m");
        // VerificaFirmaTestUtil.useRifTempVers(versManager);
        // Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);
        // verificaFirme(componente, fileWithSignature, rifVersato);

        Resource fileFirmato = resourceLoader.getResource("classpath:firme/m7m_ok.pdf.m7m");

        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        // input.setReferenceDateType(CryptoEnums.TipoRifTemporale.MT_VERS_NORMA);
        Date rifVersato = VerificaFirmaTestUtil.getDate(8, Calendar.SEPTEMBER, 2013);
        // input.setReferenceDate(rifVersato.getTime());

        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaAllaDataSpecifica(rifVersato.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.M7M,
                VerificaFirmaTestUtil.SHA1RSA, 1);
        VerificaFirmaTestUtil.assertFormatoMarcaOK(componente.getAroMarcaComps().get(0),
                SignerType.M7M,
                VerificaFirmaTestUtil.SHA1RSA, 1);
        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
        VerificaFirmaTestUtil.assetRifTemporaleFirmaOK(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoRifTemporale.MT_VERS_NORMA,
                componente.getAroMarcaComps().get(0).getTmMarcaTemp());
    }

    @Test
    void testMarcaSconosciuta() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/test_non_firma.xml");
        // File marcaDetached = new File(FILE_FOLDER + "/test_non_firma.xml");
        // VerificaFirmaTestUtil.useDataVers(versManager);
        // verificaFirme(componente, fileWithSignature, sottoComponente, marcaDetached, dataTest);

        Resource fileFirmato = resourceLoader.getResource("classpath:firme/test_non_firma.xml");
        Resource marcaDetached = resourceLoader.getResource("classpath:firme/test_non_firma.xml");

        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        input.setSottoComponentiMarca(List.of(new CryptoDocumentoVersato("documento-secondario",
                IOUtils.toByteArray(marcaDetached.getURL()))));

        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaDataVersamento(dataTest.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 1);
        // VerificaFirmaTestUtil.assertNumeroDiFirmeSottoComponenteOK(sottoComponente, 0);
        // VerificaFirmaTestUtil.assertNumeroDiMarcheSottoComponenteOK(sottoComponente, 1);
        // VerificaFirmaTestUtil.assertNumeroDiBusteSottoComponenteOK(sottoComponente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);

        VerificaFirmaTestUtil.assertControlloConformitaMarca(
                componente.getMarche("documento-secondario").get(0),
                VerificheEnums.EsitoControllo.FORMATO_NON_CONOSCIUTO);
    }

    @Test
    void testFirmaSconosciuta() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/test_non_firma.xml");
        // File firmaDetached = new File(FILE_FOLDER + "/test_non_firma.xml");
        // VerificaFirmaTestUtil.useDataVers(versManager);
        // verificaFirmeDetached(componente, fileWithSignature, sottoComponente, firmaDetached,
        // dataTest);

        Resource fileFirmato = resourceLoader.getResource("classpath:firme/test_non_firma.xml");
        Resource fileDetached = resourceLoader.getResource("classpath:firme/test_non_firma.xml");

        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        input.setSottoComponentiFirma(List.of(new CryptoDocumentoVersato("sottocomponente",
                IOUtils.toByteArray(fileDetached.getURL()))));
        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaDataVersamento(dataTest.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        // FIXME!! ATTUALMENTE IL SOTTOCOMPONENTE MUORE DENTRO LA VERIFICA FIRMA!!!
        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 0);
        assertEquals(1, componente.getFirme("sottocomponente").size());
        assertEquals(0, componente.getMarche("sottocomponente").size());
        // VerificaFirmaTestUtil.assertNumeroDiFirmeSottoComponenteOK(sottoComponente, 1);
        // VerificaFirmaTestUtil.assertNumeroDiMarcheSottoComponenteOK(sottoComponente, 0);
        // VerificaFirmaTestUtil.assertNumeroDiBusteSottoComponenteOK(sottoComponente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        // VerificaFirmaTestUtil.assertControlloConformitaFirma(sottoComponente.getAroBustaCrittogs().get(0).getAroFirmaComps().get(0),
        // VerificheEnums.EsitoControllo.FORMATO_NON_CONOSCIUTO);
        VerificaFirmaTestUtil.assertControlloConformitaFirma(componente.getAroFirmaComps().get(0),
                VerificheEnums.EsitoControllo.FORMATO_NON_CONOSCIUTO);
    }

    /**
     * firma xml con tag SignedDataObjectProperties
     *
     * @throws CryptoSignerException
     */
    @Test
    void testXML_With_SignedDataObjectProperties() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER +
        // "/xades_con_signeddataobjectproperties.xml");
        // VerificaFirmaTestUtil.useDataVers(versManager);
        // verificaFirme(componente, fileWithSignature, dataTest);
        //
        Resource fileFirmato = resourceLoader
                .getResource("classpath:firme/xades_con_signeddataobjectproperties.xml");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        Date dataRif = VerificaFirmaTestUtil.getDate(20, Calendar.FEBRUARY, 2016);
        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaAllaDataSpecifica(dataRif.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 0);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.XADES_BES,
                VerificaFirmaTestUtil.XMLSHA256RSA, 1);
        VerificaFirmaTestUtil.assertControlloConformitaFirma(componente.getAroFirmaComps().get(0),
                VerificheEnums.EsitoControllo.POSITIVO);
        VerificaFirmaTestUtil.assertControlliFirmeOK(componente);
        // VerificaFirmaTestUtil.assertControlloFirmaKO(componente.getAroFirmaComps().get(0),
        // VerificheEnums.TipoControlli.CERTIFICATO,
        // VerificheEnums.EsitoControllo.CERTIFICATO_SCADUTO);
        // VerificaFirmaTestUtil.assertControlloFirmaKO(componente.getAroFirmaComps().get(0),
        // VerificheEnums.TipoControlli.CRL,
        // VerificheEnums.EsitoControllo.NON_NECESSARIO);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
    }

    /**
     * firma xml che noi la riconosciamo come xml dsig ma che il Laboratorio di Pievesestina
     * asserisce essere validamente una XADES
     *
     * @throws CryptoSignerException
     */
    @Test
    void testXML_SIG_conteso() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/xml_sig_conteso.xml");
        // VerificaFirmaTestUtil.useDataVers(versManager);
        // verificaFirme(componente, fileWithSignature, dataTest);

        Resource fileFirmato = resourceLoader.getResource("classpath:firme/xml_sig_conteso.xml");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaDataVersamento(dataTest.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 0);
        VerificaFirmaTestUtil.assertNumeroDiBusteOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        VerificaFirmaTestUtil.assertFormatoFirmaOK(componente.getAroFirmaComps().get(0),
                SignerType.XML_DSIG,
                VerificaFirmaTestUtil.XMLSHA256RSA, 1);
        VerificaFirmaTestUtil.assertControlloConformitaFirma(componente.getAroFirmaComps().get(0),
                VerificheEnums.EsitoControllo.NON_AMMESSO_DELIB_45_CNIPA);
        VerificaFirmaTestUtil.assertControlloFirmaKO(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CERTIFICATO,
                VerificheEnums.EsitoControllo.CERTIFICATO_SCADUTO);
        VerificaFirmaTestUtil.assertControlloFirmaKO(componente.getAroFirmaComps().get(0),
                VerificheEnums.TipoControlli.CRL, VerificheEnums.EsitoControllo.NON_NECESSARIO);
        VerificaFirmaTestUtil.assertControlliMarcheOK(componente);
    }

    /**
     * 2 firme e 2 marche. TSA non italiana. Firme solo su parte del documento
     */
    @Test
    void testPdfNullPointerEx_comunitaEuropea() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/pdfNullPointerEx_comunitaEuropea.pdf");
        // VerificaFirmaTestUtil.useDataVers(versManager);
        // verificaFirme(componente, fileWithSignature, dataTest);

        Resource fileFirmato = resourceLoader
                .getResource("classpath:firme/pdfNullPointerEx_comunitaEuropea.pdf");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaDataVersamento(dataTest.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);
        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 0);
        // VerificaFirmaTestUtil.assertControlloFirmaErrore(componente.getAroFirmaComps().get(0));

    }

    /**
     * PDF non conforme. Probabilmente è un cades. Questo è un caso di test che utilizza la stessa
     * procedura della verifica firma; esegue un versamento fittizio passando anche dalla
     * validazione EIDAS.
     */
    @Test
    void testPdfNonConforme() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER + "/pades_non_conforme.pdf");
        // final List<File> noDetached = Collections.emptyList();
        // VerificaFirmeFormatiDto verificaTest = verificaFirme(fileWithSignature, noDetached,
        // noDetached, dataTest,
        // true, dataTest, true, true);
        // ComponenteVers componenteVers = verificaTest.getComponenteVers();
        // AroCompDoc componente = componenteVers.getAcdEntity();

        Resource fileFirmato = resourceLoader.getResource("classpath:firme/pades_non_conforme.pdf");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        input.setTipologiaDataRiferimento(TipologiaDataRiferimento.verificaAllaDataDiFirma());

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 1);
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 0);
        VerificaFirmaTestUtil.assertNumeroDiControfirmeOK(componente, 0);
        // FIXME
        // VerificaFirmaTestUtil.assertControlloConformitaFirma(componente.getAroBustaCrittogs().get(0).getAroFirmaComps().get(0),
        // VerificheEnums.EsitoControllo.FORMATO_NON_CONFORME);
    }

    @Test
    void testPdfFirmeMultipleErroreCritto() throws Exception {
        // File fileWithSignature = new File(FILE_FOLDER +
        // "/pades_3_firme_errore_contr_crittografico.pdf");
        // Date dataRiferimento = new
        // SimpleDateFormat(Constants.DATE_FORMAT_DATE_TYPE).parse("12/12/2017");
        // verificaFirme(componente, fileWithSignature, dataRiferimento);

        Resource fileFirmato = resourceLoader
                .getResource("classpath:firme/pades_3_firme_errore_contr_crittografico.pdf");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        Date rifVersato = VerificaFirmaTestUtil.getDate(12, Calendar.DECEMBER, 2017);
        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaAllaDataSpecifica(rifVersato.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        // sono 3 firme
        VerificaFirmaTestUtil.assertNumeroDiFirmeOK(componente, 3);

        // la seconda viene valutata come negatica sul controllo crittografico.
        VerificaFirmaTestUtil.assertControlloFirmaOK(componente.getAroFirmaComps().get(1),
                VerificheEnums.TipoControlli.CRITTOGRAFICO);
        VerificaFirmaTestUtil.assertControlloFirmaOK(componente.getAroFirmaComps().get(1),
                VerificheEnums.TipoControlli.CRITTOGRAFICO_ABILITATO);
    }

    @Test
    void testMimeTypeOffice() throws IOException {
        Resource fileFirmato = resourceLoader.getResource("classpath:firme/office_non_firmato");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        input.setTipologiaDataRiferimento(TipologiaDataRiferimento.verificaAllaDataDiFirma());

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        String expetedMimeType = "application/msword";
        String actualMimeType = componente.getTikaMimeComponentePrincipale();
        assertEquals(expetedMimeType, actualMimeType);

    }

    @Test
    void testConfigurazioneNonCoerente() throws IOException {
        CryptoDataToValidate input = new CryptoDataToValidate();
        assertThrows(IllegalArgumentException.class, () -> {
            TipologiaDataRiferimento configurazioneNonCoerente = new TipologiaDataRiferimento(
                    CryptoEnums.TipoRifTemporale.RIF_TEMP_VERS, true, 0L);
            input.setTipologiaDataRiferimento(configurazioneNonCoerente);
        });
    }

    @Test
    void testInputParameters() throws IOException {
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setTipologiaDataRiferimento(TipologiaDataRiferimento.verificaAllaDataSpecifica(42L));
        input.setContenuto(new CryptoDocumentoVersato("id_42", "test".getBytes()));
        input.setUuid("TEST-UUID");
        ObjectMapper mapper = new ObjectMapper();
        String inputAsJsonString = mapper.writeValueAsString(input);
        final String expectedOutput = "{\"contenuto\":{\"nome\":\"id_42\",\"contenuto\":\"dGVzdA==\"},\"uuid\":\"TEST-UUID\",\"sottoComponentiFirma\":[],\"sottoComponentiMarca\":[],\"profiloVerifica\":{\"controlloCrittograficoAbilitato\":true,\"controlloCatenaTrustAbilitato\":true,\"controlloCertificatoAbilitato\":true,\"controlloCrlAbilitato\":true,\"includeCertificateAndRevocationValues\":true,\"skipDocumentSignVerification\":false},\"tipologiaDataRiferimento\":{\"referenceDateType\":\"RIF_TEMP_VERS\",\"useSigningDate\":false,\"dataRiferimento\":42}}";
        assertEquals(expectedOutput, inputAsJsonString);
    }

    @Test
    void testVersione() throws IOException {
        Resource fileFirmato = resourceLoader
                .getResource("classpath:firme/xades_con_signeddataobjectproperties.xml");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        Date dataRif = VerificaFirmaTestUtil.getDate(20, Calendar.FEBRUARY, 2016);
        input.setTipologiaDataRiferimento(
                TipologiaDataRiferimento.verificaAllaDataSpecifica(dataRif.getTime()));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);

        assertNotNull(componente.getValidatorVersion());
    }

    @Test
    void testMimeComponentePrincipale() throws IOException {
        Resource fileFirmato = resourceLoader.getResource("classpath:firme/cades_T_1.pdf.p7m");
        Resource marcaDetached = resourceLoader
                .getResource("classpath:firme/cades_T_1.pdf.p7m.tsr");

        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));
        input.setSottoComponentiMarca(List.of(new CryptoDocumentoVersato("tsr-versato",
                IOUtils.toByteArray(marcaDetached.getURL()))));
        // input.setReferenceDateType(CryptoEnums.TipoRifTemporale.DATA_VERS);
        // input.setReferenceDate(dataTest.getTime());

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);
        String tikaMimeComponentePrincipale = componente.getTikaMimeComponentePrincipale();
        assertEquals("application/pdf", tikaMimeComponentePrincipale);
    }

    @Test
    void testSubjectCA() throws IOException {
        Resource fileFirmato = resourceLoader.getResource("classpath:firme/cavor.xml.p7m");
        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("documento-principale",
                IOUtils.toByteArray(fileFirmato.getURL())));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);
        String expectedSubjectCA = "CN=ArubaPEC S.p.A. NG CA 3,OU=Certification AuthorityC,O=ArubaPEC S.p.A.,C=IT";
        String actualSubjectCA = componente.getAroFirmaComps().get(0).getFirCertifFirmatario()
                .getFirCertifCa().getFirIssuer().getDlDnSubjectCertifCa();
        assertEquals(expectedSubjectCA, actualSubjectCA);
    }

    @Test
    void testComponenteTsr() throws IOException {
        Resource componenteTsrResource = resourceLoader.getResource("classpath:componente.tsr");

        CryptoDataToValidate input = new CryptoDataToValidate();
        input.setContenuto(new CryptoDocumentoVersato("componente-tsr",
                IOUtils.toByteArray(componenteTsrResource.getURL())));

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(input);
        // sono 3 firme
        VerificaFirmaTestUtil.assertNumeroDiMarcheOK(componente, 1);

    }

    private CryptoProfiloVerifica buildSkipSignVerificationProfile() {
        CryptoProfiloVerifica profilo = new CryptoProfiloVerifica();
        profilo.setSkipDocumentSignVerification(true);
        return profilo;
    }

    /**
     * Verifica che con skipDocumentSignVerification=true su un file p7m (contenente un PDF) il
     * campo tikaMimeComponentePrincipale sia valorizzato con il mimetype del documento sbustato. Le
     * firme non vengono verificate (aroFirmaComps e aroMarcaComps devono essere vuote).
     */
    @Test
    void testSkipDocumentSignVerificationTikaMimeP7m() throws IOException {
        Resource fileFirmato = resourceLoader.getResource("classpath:firme/cades_T_1.pdf.p7m");

        CryptoDataToValidateData data = new CryptoDataToValidateData();
        data.setContenuto(new CryptoDataToValidateFile("documento-principale.pdf.p7m",
                fileFirmato.getFile()));

        CryptoDataToValidateMetadata metadata = new CryptoDataToValidateMetadata();
        metadata.setProfiloVerifica(buildSkipSignVerificationProfile());

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(data,
                metadata);

        assertNotNull(componente);
        assertNotNull(componente.getTikaMimeComponentePrincipale());
        assertEquals("application/pkcs7-signature", componente.getTikaMimeComponentePrincipale());
        assertTrue(componente.getAroFirmaComps().isEmpty());
        assertTrue(componente.getAroMarcaComps().isEmpty());
    }

    /**
     * Verifica che con skipDocumentSignVerification=true su un file PDF non firmato il campo
     * tikaMimeComponentePrincipale sia valorizzato correttamente.
     */
    @Test
    void testSkipDocumentSignVerificationTikaMimePdf() throws IOException {
        Resource filePdf = resourceLoader.getResource("classpath:firme/cades_T_1_sbustato.pdf");

        CryptoDataToValidateData data = new CryptoDataToValidateData();
        data.setContenuto(
                new CryptoDataToValidateFile("documento-principale.pdf", filePdf.getFile()));

        CryptoDataToValidateMetadata metadata = new CryptoDataToValidateMetadata();
        metadata.setProfiloVerifica(buildSkipSignVerificationProfile());

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(data,
                metadata);

        assertNotNull(componente);
        assertNotNull(componente.getTikaMimeComponentePrincipale());
        assertEquals("application/pdf", componente.getTikaMimeComponentePrincipale());
        assertTrue(componente.getAroFirmaComps().isEmpty());
        assertTrue(componente.getAroMarcaComps().isEmpty());
    }

    /**
     * Verifica che con skipDocumentSignVerification=true il profilo di verifica sia riportato
     * nell'esito con skipDocumentSignVerification=true.
     */
    @Test
    void testSkipDocumentSignVerificationProfiloNelRisultato() throws IOException {
        Resource fileFirmato = resourceLoader.getResource("classpath:firme/cades_T_1.pdf.p7m");

        CryptoDataToValidateData data = new CryptoDataToValidateData();
        data.setContenuto(new CryptoDataToValidateFile("documento-principale.pdf.p7m",
                fileFirmato.getFile()));

        CryptoDataToValidateMetadata metadata = new CryptoDataToValidateMetadata();
        metadata.setProfiloVerifica(buildSkipSignVerificationProfile());

        CryptoAroCompDoc componente = verificaFirmaService.verificaFirmaAndOrMimetype(data,
                metadata);

        assertNotNull(componente.getProfiloValidazione());
        assertTrue(componente.getProfiloValidazione().isSkipDocumentSignVerification());
        assertNotNull(componente.getTikaMimeComponentePrincipale());
    }

}
