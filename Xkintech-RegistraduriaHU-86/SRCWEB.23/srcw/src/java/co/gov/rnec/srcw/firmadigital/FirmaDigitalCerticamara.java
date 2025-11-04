/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.firmadigital;

import co.com.certicamara.certitoken.CertiTokenConfiguration;
import co.com.certicamara.commons.ProcessResponseSign;
import co.com.certicamara.commons.response.MessageResponse;
import co.com.certicamara.kronos.TSAAuthentication;
import co.com.certicamara.kronos.TSAProperties;
import co.com.certicamara.kronos.authentications.TSAUserPassAuthentication;
import co.com.certicamara.kronos.utils.TimeStampConstants;
import co.com.certicamara.listCertificate.CertificateClient;
import co.com.certicamara.listCertificate.model.Certificate;
import co.com.certicamara.listCertificate.model.EntityRequest;
import co.com.certicamara.listCertificate.model.EntityResponse;
import co.com.certicamara.sign.Sign;
import co.com.certicamara.sign.SignFactory;
import co.com.certicamara.sign.SignatureParameters;
import co.com.certicamara.sign.certificate.CertificateConfiguration;
import co.com.certicamara.sign.certificate.CertificateFromCertiToken;
import co.com.certicamara.sign.exception.SignException;
import co.com.certicamara.sign.pdf.PdfParameters;
import co.com.certicamara.sign.utils.UtilsSign;
import co.com.certicamara.verify.certificates.revocation.RevocationVerify;
import co.com.certicamara.verify.certificates.revocation.VerifyType;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.firmacertificadodigital.Certificado;
import co.gov.rnec.srcw.firmadigital.excepciones.FirmaDigitalException;
import co.gov.rnec.srcw.utilities.Utilidades;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Métodos de firma digital con operador certicamara.
 *
 * @author ljreyes
 */
public class FirmaDigitalCerticamara {

    private static final Logger LOG = Logger.getLogger(FirmaDigitalCerticamara.class.getName());

    /**
     * Login del sistema del usuario que realiza la firma.
     */
    private final String loginUsuario;
    /**
     * Ubicanción desde donde se realiza la firma digital.
     */
    private final String ubicacionFirma;
    /**
     * Motivo de la firma digital.
     */
    private final String motivoFirma;

    /**
     *
     * @param loginUsuario
     * @param ubicacionFirma
     * @param motivoFirma
     */
    public FirmaDigitalCerticamara(String loginUsuario, String ubicacionFirma, String motivoFirma) {
        this.loginUsuario = loginUsuario;
        this.ubicacionFirma = ubicacionFirma;
        this.motivoFirma = motivoFirma;
    }

    /**
     * Validar los certificados disponibles para un usuario ingresado
     *
     * Leonardo Herrera Rojas - 11-02-2018
     *
     * @param usuario usuario de certificado de firma digital.
     *
     * @param clave clave de usuario de certificado de firma digital.
     *
     * @return listado de certificados encontrados.
     * @throws co.com.certicamara.sign.exception.SignException
     * @throws co.gov.rnec.srcw.firmadigital.excepciones.FirmaDigitalException
     */
    public List<Certificado> validarCertificado(String usuario, String clave) throws SignException, FirmaDigitalException {
        List<Certificado> listaCertificados = new ArrayList<>();

        CertificateClient obtenerCertificados;
        EntityRequest request;
        CertiTokenConfiguration certiTokenConf;
        EntityResponse respuesta;

        try {
            obtenerCertificados = new CertificateClient();
            request = new EntityRequest();
            request.setNuip(usuario);
            request.setPassword(clave);
            certiTokenConf = new CertiTokenConfiguration("", PropertyGetter.getConfigProperty("FD_CERTICAMARA_URL_LISTA_CERTIFICADOS"));
            respuesta = obtenerCertificados.getListCertificates(request, certiTokenConf);

            if (respuesta.isSuccess()) {
                Integer i = 0;
                for (Certificate rta : respuesta.getEntity().getCertificates()) {
                    i++;
                    Certificado cert = new Certificado();
                    cert.setId(String.valueOf(i));
                    cert.setAlias(rta.getCn() + " " + rta.getSerialNumber());
                    cert.setEditor(rta.getIssuer());
                    cert.setSerial(rta.getSerial());
                    cert.setUsuario(usuario);
                    cert.setClave(clave);

                    listaCertificados.add(cert);
                }
            } else {
                throw new FirmaDigitalException(
                        respuesta.getErrorResponse().getFaultString()
                        + " "
                        + respuesta.getErrorResponse().getErrorMessage()
                );
            }
        } finally {
            obtenerCertificados = null;
            request = null;
            certiTokenConf = null;
            respuesta = null;
        }

        return listaCertificados;
    }

    /**
     * Firmar digitalmente un archivo con el certificado suministrado.
     *
     * @param ruta ruta de ubicación del archivo que sera firmado
     * digitalmente.
     *
     * @param archivoFirmar nombre del archivo que sera firmado digitalmente.
     *
     * @param archivoDestino nombre que tendra e archivo firmado.
     *
     * @param certificado datos del certificado con el cual se realizara la
     * firma digital.
     *
     * @param aplicarEstampa indica si se debe aplicar la estampa cronológica
     * junto con la firma digital.
     *
     * @param usuarioEstampa usuario de estampado cronológico.
     *
     * @param claveEstampa clave usuario de estampado cronológico.
     *
     * @return {@code true} si el registro fue firmado exitosamente.
     * @throws co.gov.rnec.srcw.firmadigital.excepciones.FirmaDigitalException
     * @throws java.io.IOException
     * @throws co.com.certicamara.sign.exception.SignException
     */
    public boolean firmar(String ruta, String archivoFirmar, String archivoDestino, Certificado certificado, boolean aplicarEstampa,
            String usuarioEstampa, String claveEstampa) throws FirmaDigitalException, IOException, SignException, Exception {
        CertificateConfiguration cert;
        RevocationVerify revocationVerify;
        TSAAuthentication autenticacion;
        TSAProperties tsaProperties = null;
        CertiTokenConfiguration certiTokenConf;
        ArrayList<SignatureParameters> lista;

        try {
            cert = new CertificateFromCertiToken(certificado.getUsuario(), certificado.getClave(), certificado.getSerial(), certificado.getEditor());
            revocationVerify = new RevocationVerify(VerifyType.CRL_OCSP, null, PropertyGetter.getConfigProperty("FD_CERTICAMARA_RUTA_CERTITOOL") + "crl", null);
            revocationVerify.setKeyStorePath(PropertyGetter.getConfigProperty("FD_CERTICAMARA_RUTA_CERTITOOL") + "/keystore/Keystore");
            certiTokenConf = new CertiTokenConfiguration(PropertyGetter.getConfigProperty("FD_CERTICAMARA_URL_FIRMA"), PropertyGetter.getConfigProperty("FD_CERTICAMARA_URL_LISTA_CERTIFICADOS"));

            //Credenciales de estampado cronologico
            if (aplicarEstampa) {
                autenticacion = new TSAUserPassAuthentication(usuarioEstampa, claveEstampa);
                tsaProperties = new TSAProperties(PropertyGetter.getConfigProperty("FD_CERTICAMARA_URL_TSA"), PropertyGetter.getConfigProperty("FD_CERTICAMARA_TSA_POLICY_OID"), TimeStampConstants.SHA_256, autenticacion);
            }

            lista = new ArrayList<>();

            for (int i = 0; i < 1; i++) {
                PdfParameters signParameters = new PdfParameters(UtilsSign.getBytesFromFile(ruta + "/" + archivoFirmar), revocationVerify, cert, certiTokenConf);
                signParameters.setInformation(this.motivoFirma, this.ubicacionFirma);

                //validación y adición de credenciales de estampado cronologico
                if (aplicarEstampa) {
                    signParameters.setTimeStampSettings(tsaProperties);
                    String tsaCertificates = PropertyGetter.getConfigProperty("FD_CERTICAMARA_RUTA_CERTITOOL") + "/TSAs/";
                    signParameters.setLtv(tsaCertificates, tsaProperties, revocationVerify);
                }

                signParameters.setVerifyDocument(true);
                signParameters.setCertiToken(true); //Probablemente con esta opción en false no firma o no estampa
                lista.add(signParameters);
            }

            Sign s = SignFactory.getSigner(SignFactory.PDFCertiToken, lista);
            List<ProcessResponseSign> listaR = s.signData();
            int i = -1;

            for (ProcessResponseSign pp : listaR) {
                i++;
                LOG.log(Level.INFO, "Firma digital - {0} - conexión certicamara {1}", new Object[]{loginUsuario, String.valueOf(pp.isExito())});

                if (pp.isExito()) {
                    File file = new File(ruta, archivoDestino);
                    LOG.log(Level.INFO, "Firma digital - {0} - archivo firmado {1}", new Object[]{loginUsuario, file.getAbsolutePath()});
                    UtilsSign.saveSignedFile(file.getAbsolutePath(), pp.getResultado());
                    Utilidades.establecerPermisosArchivo(file);
                    return true;
                } else {
                    String error = "";
                    for (MessageResponse mm : pp.getMessageResponse()) {
                        error = mm.getCodigo() + " " + mm.getMensaje();
                        break;
                    }

                    LOG.log(Level.SEVERE, "Firma digital - {0} - error en firma: {1}", new Object[]{loginUsuario, error});
                    throw new FirmaDigitalException(error);
                }
            }
            LOG.log(Level.INFO, "Firma digital - {0} - Termina firmardo certicamara", this.loginUsuario);
            return true;
        } finally {
            cert = null;
            revocationVerify = null;
            certiTokenConf = null;
            autenticacion = null;
            tsaProperties = null;
            certiTokenConf = null;
            lista = null;
        }
    }
    
    /**
     * Coloca estampa cronol{ogica un archivo.
     *
     * @param ruta ruta de ubicación del archivo al cual se le colocara estampa cronológica.
     *
     * @param archivoEstampar nombre del archivo al cual se le colocara estampa cronológica.
     *
     * @param usuarioEstampa usuario de estampado cronológico.
     *
     * @param claveEstampa clave usuario de estampado cronológico.
     *
     * @return {@code true} si al registro se le coloco estampa cronológica.
     * @throws co.gov.rnec.srcw.firmadigital.excepciones.FirmaDigitalException
     * @throws java.io.IOException
     * @throws co.com.certicamara.sign.exception.SignException
     */
    public boolean estampar(String ruta, String archivoEstampar, String usuarioEstampa, 
            String claveEstampa) throws FirmaDigitalException, IOException, SignException, Exception {
        CertificateConfiguration cert;
        RevocationVerify revocationVerify;
        TSAAuthentication autenticacion;
        TSAProperties tsaProperties = null;
        CertiTokenConfiguration certiTokenConf;
        ArrayList<SignatureParameters> lista;

        try {
            cert = new CertificateFromCertiToken("", "", "", "");
            revocationVerify = new RevocationVerify(VerifyType.CRL_OCSP, null, PropertyGetter.getConfigProperty("FD_CERTICAMARA_RUTA_CERTITOOL") + "crl", null);
            revocationVerify.setKeyStorePath(PropertyGetter.getConfigProperty("FD_CERTICAMARA_RUTA_CERTITOOL") + "/keystore/Keystore");
            certiTokenConf = new CertiTokenConfiguration(PropertyGetter.getConfigProperty("FD_CERTICAMARA_URL_FIRMA"), PropertyGetter.getConfigProperty("FD_CERTICAMARA_URL_LISTA_CERTIFICADOS"));
            
            //Credenciales de estampado cronologico
            autenticacion = new TSAUserPassAuthentication(usuarioEstampa, claveEstampa);
            tsaProperties = new TSAProperties(PropertyGetter.getConfigProperty("FD_CERTICAMARA_URL_TSA"), PropertyGetter.getConfigProperty("FD_CERTICAMARA_TSA_POLICY_OID"), TimeStampConstants.SHA_256, autenticacion);
            
            lista = new ArrayList<>();

            for (int i = 0; i < 1; i++) {
                PdfParameters signParameters = new PdfParameters(UtilsSign.getBytesFromFile(ruta + "/" + archivoEstampar), revocationVerify, cert, certiTokenConf);
                
                signParameters.setTimeStampSettings(tsaProperties);
                String tsaCertificates = PropertyGetter.getConfigProperty("FD_CERTICAMARA_RUTA_CERTITOOL") + "/TSAs/";
                signParameters.setLtv(tsaCertificates, tsaProperties, revocationVerify);
                
                signParameters.setVerifyDocument(true);
                signParameters.setCertiToken(false);
                lista.add(signParameters);
            }

            Sign s = SignFactory.getSigner(SignFactory.PDFCertiToken, lista);
            List<ProcessResponseSign> listaR = s.signData();
            int i = -1;

            for (ProcessResponseSign pp : listaR) {
                i++;
                LOG.log(Level.INFO, "Firma digital - {0} - conexión certicamara estampado {1}", new Object[]{loginUsuario, String.valueOf(pp.isExito())});

                if (pp.isExito()) {
                    File file = new File(ruta, archivoEstampar);
                    LOG.log(Level.INFO, "Firma digital - {0} - archivo estampado {1}", new Object[]{loginUsuario, file.getAbsolutePath()});
                    UtilsSign.saveSignedFile(file.getAbsolutePath(), pp.getResultado());
                    Utilidades.establecerPermisosArchivo(file);
                    return true;
                } else {
                    String error = "";
                    for (MessageResponse mm : pp.getMessageResponse()) {
                        error = mm.getCodigo() + " " + mm.getMensaje();
                        break;
                    }

                    LOG.log(Level.SEVERE, "Firma digital - {0} - error en estampado: {1}", new Object[]{loginUsuario, error});
                    throw new FirmaDigitalException(error);
                }
            }
            LOG.log(Level.INFO, "Firma digital - {0} - Termina estampado certicamara", this.loginUsuario);
            return true;
        } finally {
            revocationVerify = null;
            certiTokenConf = null;
            autenticacion = null;
            tsaProperties = null;
            certiTokenConf = null;
            lista = null;
        }
    }
}
