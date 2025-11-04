/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.firmadigital;

import co.com.certicamara.sign.exception.SignException;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.firmacertificadodigital.Certificado;
import co.gov.rnec.srcw.firmadigital.excepciones.FirmaDigitalException;
import co.gov.rnec.srcw.model.Parametro;
import java.io.IOException;
import java.io.Serializable;
import java.util.List;
import java.util.logging.Logger;

/**
 *
 * @author lj_le
 */
public class FirmaDigital implements Serializable {

    private static final Logger LOG = Logger.getLogger(FirmaDigital.class.getName());

    /** Código de operador de firma digital certicamara. */
    private final String FIRMA_DIGITAL_CERTICAMARA = PropertyGetter.getConfigProperty("FIRMA_DIGITAL_CERTICAMARA");
    /** Código de operador de firma digital gse. */
    private final String FIRMA_DIGITAL_GSE = PropertyGetter.getConfigProperty("FIRMA_DIGITAL_GSE");
    /** Código de operador de estampado cronológico certicamara. */
    private final String OPERADOR_ESTAMPA_CERTICAMARA = PropertyGetter.getConfigProperty("FIRMA_DIGITAL_OP_SC_CERTICAMARA");
    /** Código de operador de estampado cronológico gse. */
    private final String OPERADOR_ESTAMPA_GSE = PropertyGetter.getConfigProperty("FIRMA_DIGITAL_OP_SC_GSE");

    /**
     * Objeto con lógica de firma digital del proveedor Certicamara.
     */
    private final FirmaDigitalCerticamara firmaCerticamara;
    /**
     * Objeto con lógica de firma digital del proveedor GSE.
     */
    private final FirmaDigitalGSE firmaGSE;
    /**
     * Usuario para aplicar estampado cronológico.
     */
    private final String usuarioEstampa;
    /**
     * Clave de usuario para aplicar estampado cronológico.
     */
    private final String claveEstampa;
    
    /**
     * Operador estampa.
     */
    private String operadorEstampa;

    public FirmaDigital(String login, String ubicacionFirma, String motivoFirma) {
        JpaGenericController<Parametro> daoParametro = new JpaGenericController<>(Parametro.class);
        Parametro parametro = daoParametro.find(Integer.parseInt(PropertyGetter.getConfigProperty("PARAM_FD_TSA_AUTENTICACION")));
        String[] estampa = parametro.getValor().split("\\|");
        parametro = null;

        this.usuarioEstampa = estampa[0];
        this.claveEstampa = estampa[1];
        
        parametro = daoParametro.find(Integer.parseInt(PropertyGetter.getConfigProperty("PARAM_FD_GSE_USUARIO")));
        String usuarioGSE = parametro.getValor();
        parametro = null;

        parametro = daoParametro.find(Integer.parseInt(PropertyGetter.getConfigProperty("PARAM_FD_GSE_CLAVE")));
        String claveGSE = parametro.getValor();
        parametro = null;

        parametro = daoParametro.find(Integer.parseInt(PropertyGetter.getConfigProperty("PARAM_FD_GSE_URL_AUTENTICACION")));
        String urlAutenticacionGSE = parametro.getValor();
        parametro = null;

        parametro = daoParametro.find(Integer.parseInt(PropertyGetter.getConfigProperty("PARAM_FD_GSE_URL_FIRMA")));
        String urlFirmaGSE = parametro.getValor();
        parametro = null;

        firmaCerticamara = new FirmaDigitalCerticamara(login, ubicacionFirma, motivoFirma);
        firmaGSE = new FirmaDigitalGSE(urlAutenticacionGSE, urlFirmaGSE, usuarioGSE, claveGSE, login, ubicacionFirma, motivoFirma);

        urlAutenticacionGSE = null;
        urlFirmaGSE = null;
        usuarioGSE = null;
        claveGSE = null;
    }
    
    public void setOperadorEstampa() {
        JpaGenericController<Parametro> daoParametro = new JpaGenericController<>(Parametro.class);
        Parametro parametro = daoParametro.find(Integer.parseInt(PropertyGetter.getConfigProperty("PARAM_FD_TSA_PROVEEDOR")));
        this.operadorEstampa = parametro.getValor();
        parametro = null;
    }
    
    /**
     * Valida que el operador seleccionado este implementado en el sistema.
     *
     * @param proveedor código del proveedor con el cual se realizara la firma
     * digital.
     *
     * @return {@code true} si el operador esta implementado
     */
    public boolean operadorImplementado(String proveedor) {
        return FIRMA_DIGITAL_CERTICAMARA.equals(proveedor) || FIRMA_DIGITAL_GSE.equals(proveedor);
    }

    /**
     * Valida el certificado de firma digital de un usuario de acuerdo con el
     * proveedor.
     *
     * @param proveedor código del proveedor con el cual se realizara la firma
     * digital.
     *
     * @param usuarioFirma usuario de certificado digital de firma.
     *
     * @param claveFirma clave del usuario de certificado digital de firma.
     *
     * @return listado de certificados encontrados.
     * @throws co.com.certicamara.sign.exception.SignException
     * @throws co.gov.rnec.srcw.firmadigital.excepciones.FirmaDigitalException
     */
    public List<Certificado> validaruUsuarioFirmaDigital(String proveedor, String usuarioFirma, String claveFirma) throws SignException, FirmaDigitalException {
        if (FIRMA_DIGITAL_CERTICAMARA.equals(proveedor)) {
            return this.firmaCerticamara.validarCertificado(usuarioFirma, claveFirma);
        }

        return null;
    }

    /**
     * Ejecuta el proceso de firma firma digital.
     *
     * @param proveedor código del proveedor con el cual se realizara la firma
     * digital.
     *
     * @param rutaArchivo ruta de ubicación del archivo que sera firmado
     * digitalmente.
     *
     * @param archivoFirmar nombre del archivo que sera firmado
     * digitalmente.
     *
     * @param archivoDestino nombre que tendra e archivo firmado.
     *
     * @param certificado certificado con el cual se aplicara la firma digital
     *
     * @return
     * @throws co.gov.rnec.srcw.firmadigital.excepciones.FirmaDigitalException
     * @throws java.io.IOException
     * @throws co.com.certicamara.sign.exception.SignException
     *
     */
    public boolean firmarDocumento(String proveedor, String rutaArchivo, String archivoFirmar, 
            String archivoDestino, Certificado certificado)
            throws FirmaDigitalException, IOException, SignException, Exception {
        boolean firmado = false;
        boolean estampaAutomatica = false;

        if (FIRMA_DIGITAL_CERTICAMARA.equals(proveedor)) {
            estampaAutomatica = OPERADOR_ESTAMPA_CERTICAMARA.equals(this.operadorEstampa);

            firmado = firmaCerticamara.firmar(rutaArchivo, archivoFirmar, archivoDestino, certificado, estampaAutomatica, this.usuarioEstampa, this.claveEstampa);
        } else if (FIRMA_DIGITAL_GSE.equals(proveedor)) {
            estampaAutomatica = OPERADOR_ESTAMPA_GSE.equals(this.operadorEstampa);

            firmado = firmaGSE.firmar(rutaArchivo, archivoFirmar, archivoDestino, certificado.getUsuario(), certificado.getClave(), estampaAutomatica, this.usuarioEstampa, this.claveEstampa);
        }
        
        /*if (!estampaAutomatica) {
            if (OPERADOR_ESTAMPA_CERTICAMARA.equals(this.operadorEstampa)) {
                firmaCerticamara.estampar(rutaArchivo, archivoDestino, this.usuarioEstampa, this.claveEstampa);
            } else if (OPERADOR_ESTAMPA_GSE.equals(this.operadorEstampa)) {
                firmaGSE.estampar(rutaArchivo, archivoDestino, this.usuarioEstampa, this.claveEstampa);
            }
        }*/
        
        return firmado;
    }
}
