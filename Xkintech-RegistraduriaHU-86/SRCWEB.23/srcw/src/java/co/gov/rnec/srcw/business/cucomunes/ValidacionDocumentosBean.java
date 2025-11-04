/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.cucomunes;

import co.gov.rnec.srcw.business.postgrabacionrcm.PostgrabacionRCMConsultasBean;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.postgrabacionrcd.PostGrabacionRCDConsultasBean;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;

/**
 *
 * @author Sergio
 */
@ManagedBean
@ViewScoped
public class ValidacionDocumentosBean implements Serializable {

    @ManagedProperty(value = "#{postgrabacionRCMConsultasBean}")
    private PostgrabacionRCMConsultasBean postgrabacionRCMConsultasBean;

    //<editor-fold defaultstate="collapsed" desc="Validacion documentos">
    /**
     * Creates a new instance of ValidacionDocumentosBean
     */
    public ValidacionDocumentosBean() {
    }

    /**
     * Agrega ceros a la izquerda a un valor, la cantidad de ceros se determina
     * por el parámetro longitud
     *
     * @param valor El valor al cual se le desean agregar ceros a la izquierda
     * @param longitud La longitud total de la cual se desea obtener el
     * resultado
     * @return Un <code>String</code> con los ceros a la izquierda
     */
    public String agregarCerosAIzquierda(String valor, int longitud) {
        if (valor != null && valor.length() < longitud) {
            StringBuilder ceros = new StringBuilder();
            for (int i = valor.length(); i < longitud; i++) {
                ceros.append("0");
            }
            ceros.append(valor);
            return ceros.toString();
        } else {
            return valor;
        }
    }

    /**
     * Valida el número de documento según la clase y trae el registro que
     * encuentra en base de datos
     *
     * @param claseDocumento La clase de documento seleccionada
     * @param numeroDocumento El número de documento ingresado
     * @return El registro encontrado, el cual puede ser de las siguientes
     * clases: <br>
     * <code>Ani</code> para Cédula de ciudadanía<br>
     * <code>SircTI</code> para tarjeta de identidad<br>
     * <code>Rcn</code>, <code>SircRCNNuip</code> y <code>SircRCNNip</code> para
     * registro civil
     */
    public Object validarDocumento(String claseDocumento, String numeroDocumento) {
        if (claseDocumento == null || numeroDocumento == null) {
            return null;
        }
        //Si la clase de documento elegida es cédula
        if (claseDocumento.equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            System.out.println("El documento envido es" + PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"));
            return buscarYCargarDatosInscritoPorCC(numeroDocumento);
        }
        //Si la clase de documento elegida es tarjeta de identidad
        if (claseDocumento.equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"))) {
            System.out.println("El documento enviado es" + PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"));
            return buscarYCargarDatosInscritoPorTI(numeroDocumento);
        }
        //Si la clase de documento elegida es registro civil
        if (claseDocumento.equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_REGISTRO_CIVIL"))) {
            System.out.println("El documento enviado es" + PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_REGISTRO_CIVIL"));
            return buscarYCargarDatosInscritoPorRC(numeroDocumento);
        }
        return null;
    }
    
    public Object validarPorSexo(String claseDocumento,String numeroDocumento){
        if (claseDocumento == null || numeroDocumento == null) {
            return null;
        }
        //Si la clase de documento elegida es cédula
        if (claseDocumento.equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            System.out.println("El documento envido es" + PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"));
            return buscarYCargarDatosInscritoPorCC(numeroDocumento);
        }
        //Si la clase de documento elegida es tarjeta de identidad
        if (claseDocumento.equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"))) {
            System.out.println("El documento enviado es" + PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"));
            return buscarYCargarDatosInscritoPorTI(numeroDocumento);
        }
        //Si la clase de documento elegida es registro civil
        if (claseDocumento.equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_REGISTRO_CIVIL"))) {
            System.out.println("El documento enviado es" + PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_REGISTRO_CIVIL"));
            return buscarYCargarDatosInscritoPorRC(numeroDocumento);
        }
        return null;
    }
    
    
    //</editor-fold>

    //<editor-fold defaultstate="collapsed" desc="Busqueda en ani">
    /**
     * Busca registros en la tabla Ani
     *
     * @param documentoIdentidadInscrito El número de documento de identidad a
     * consultar
     * @return El registro encontrado o <i>null</i> si no se encuentran
     * registros
     */
    public Ani buscarYCargarDatosInscritoPorCC(String documentoIdentidadInscrito) {
        //Buscar el numero de documento en la tabla ANI y verificar
        //que la vigencia sea igual a 0, 12, 14, 21, 51 para
        //el caso del inscrito
        Pattern patronNumerico = Pattern.compile("^[0-9]*$");
        Matcher comparadorNumerico = patronNumerico.matcher(documentoIdentidadInscrito);
        if (comparadorNumerico.matches()) {
            Long nuip = new Long(documentoIdentidadInscrito);
            System.out.println("nuip long " + nuip);
            List<Integer> codigosVigencia = new ArrayList<Integer>();
            codigosVigencia.add(0);
            codigosVigencia.add(12);
//            codigosVigencia.add(14);
//            codigosVigencia.add(21);
//            codigosVigencia.add(51);
            Ani aniEncontrado = postgrabacionRCMConsultasBean.obtenerAniPorNuipYCodigosVigencia(nuip, codigosVigencia);
            //Si se encuentro el registro en ANI                
            if (aniEncontrado != null) {
            }
            System.out.println("EL documento encontrado en ani es----" + aniEncontrado);
            return aniEncontrado;
        }
        return null;
    }
//</editor-fold>

    //<editor-fold defaultstate="collapsed" desc="Busqueda en VTI">
    /**
     * Busca registros en la tabla VTI
     *
     * @param documentoIdentidadInscrito El número de documento a consultar
     * @return El registro encontrado o <i>null</i> si no se encuentran
     * registros
     */
    public SircTI buscarYCargarDatosInscritoPorTI(String documentoIdentidadInscrito) {
        //Buscar en VTI
        SircTI sircTIEncontrado = postgrabacionRCMConsultasBean.obtenerSircTiPorNumeroDocumento(documentoIdentidadInscrito);
        //Si se encontro el registro en VTI
        System.out.println("El documento encontrado en SircTi o VTI es" + sircTIEncontrado);
        return sircTIEncontrado;
    }
    //</editor-fold>

    //<editor-fold defaultstate="collapsed" desc="Busqueda en VRCN y VNIPRCN">
    /**
     * Busca registros en las tablas Rcn, VRCN y VNIPRCN en dicho orden
     *
     * @param documentoIdentidadInscrito El número de documento a consultar
     * @return El registro encontrado o <i>null</i> si no se encuentran
     * registros
     */
    public Object buscarYCargarDatosInscritoPorRC(String documentoIdentidadInscrito) {
        //Buscar en RCN si el estado es Autorizado o Grabado Confirmado
        List<String> estadosProceso = new ArrayList<String>();
        estadosProceso.add(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"));
        estadosProceso.add(PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO"));
        Rcn rcnEncontrado = postgrabacionRCMConsultasBean.buscarRegistroRCMPorNumDocInscritoYEstado(agregarCerosAIzquierda(documentoIdentidadInscrito, 10), estadosProceso);
        //Si se encontro el registro en RCN
        if (rcnEncontrado != null) {
            System.out.println("El documento encontrado en rcn es---" + rcnEncontrado);
            return rcnEncontrado;
        } else {
            //Buscar en VRNC por nuip numerico y estado con expresion valido
            SircRCNNuip sircRCNNuipNumericoEncontrado = postgrabacionRCMConsultasBean.obtenerSircRCNNuipPorNuipNumericoYEstadoValido(documentoIdentidadInscrito);
            //Si se encontro el registro en VRNC por nuip numerico
            if (sircRCNNuipNumericoEncontrado != null) {
                System.out.println("El documento encontrado en VRCN es--" + sircRCNNuipNumericoEncontrado);
                //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA del numero de documento del inscrito
                return sircRCNNuipNumericoEncontrado;
            } else {
                //Buscar en VRNC por nuip alfanumerico y estado con expresion valido
                SircRCNNuip sircRCNNuipAlfanumericoEncontrado = postgrabacionRCMConsultasBean.obtenerSircRCNNuipPorNuipAlfanumericoYEstadoValido(documentoIdentidadInscrito);
                //Si se encontro el registro en VRNC por nuip alfanumerico
                if (sircRCNNuipAlfanumericoEncontrado != null) {
                    System.out.println("El documento encontrado en VRNC es--" + sircRCNNuipAlfanumericoEncontrado);
                    //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA del numero de documento del inscrito
                    return sircRCNNuipAlfanumericoEncontrado;
                } else {
                    //Buscar en VNIPRNC por nip y estado con expresion valido
                    SircRCNNip sircRCNNipEncontrado = postgrabacionRCMConsultasBean.obtenerSircRCNNipPorNipYEstadoValido(documentoIdentidadInscrito);
                    //Si se encontro el registro en VNIPRNC
                    if (sircRCNNipEncontrado != null) {
                        System.out.println("El documento encontrado en VRNC es--" + sircRCNNipEncontrado);
                        //Eliminar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA del numero de documento del inscrito
                        return sircRCNNipEncontrado;
                    } else { //Si no se encontro nada
                        //Agregar la observacion OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA al numero de documento del inscrito
                        return null;
                    }
                }
            }
        }
    }
    //</editor-fold>

    //<editor-fold defaultstate="collapsed" desc="Metodos agregados">
    public PostgrabacionRCMConsultasBean getPostgrabacionRCMConsultasBean() {
        return postgrabacionRCMConsultasBean;
    }

    public void setPostgrabacionRCMConsultasBean(PostgrabacionRCMConsultasBean postgrabacionRCMConsultasBean) {
        this.postgrabacionRCMConsultasBean = postgrabacionRCMConsultasBean;
    }
    //</editor-fold>
}
