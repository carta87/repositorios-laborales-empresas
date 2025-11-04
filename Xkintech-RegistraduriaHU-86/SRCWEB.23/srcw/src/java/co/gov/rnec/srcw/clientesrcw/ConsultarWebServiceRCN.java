/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.clientesrcw;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.fachadas.RCNFacade;
import co.gov.rnec.srcw.model.SircRCNNuip;
import static co.gov.rnec.srcw.utilities.DateOperations.DATE_FORMAT_YYYY_MM_DD;
import static co.gov.rnec.srcw.utilities.DateOperations.getFechaFormateada;
import java.text.ParseException;
import java.util.Date;
import java.util.List;
import co.gov.rnec.srcw.modelos.RCNDatos;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.util.ArrayList;
import ws.consultas.vrcn.RegistroVRCN;

/**
 *
 * @author User
 */
public class ConsultarWebServiceRCN {

    private static final RCNFacade RCNFACADEINSTANCE = RCNFacade.getInstance();
    private static final int DIGITOS_NUIP = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_NUIP"));

    /**
     *
     * @param serial
     * @return 
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCNNuip> buscarSerialSircRCN(String serial)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        List<RegistroVRCN> registroVRCNList;
        List<SircRCNNuip> sircRCNList;
        RCNDatos rcnDatos = new RCNDatos(serial);
        registroVRCNList = RCNFACADEINSTANCE.consultarVRCNIDSYSTEMCaso8(rcnDatos);
        sircRCNList = Adaptador.adaptaListSircRCNNuip(registroVRCNList);
        return sircRCNList;
    }
    
    /**
     *
     * @param serial
     * @param fechaInscripcion
     * @param estados
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCNNuip> buscarSerialSircRCN(String serial, Date fechaInscripcion, List<String> estados)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        List<RegistroVRCN> registroVRCNList;
        List<SircRCNNuip> sircRCNList;
        RCNDatos rcnDatos = new RCNDatos(serial, getFechaFormateada(fechaInscripcion, DATE_FORMAT_YYYY_MM_DD));
        rcnDatos.setEstados(estados);
        registroVRCNList = RCNFACADEINSTANCE.consultarVRCNIDSYSTEMCaso3(rcnDatos);
        sircRCNList = Adaptador.adaptaListSircRCNNuip(registroVRCNList);
        return sircRCNList;
    }

    /**
     *
     * @param serial
     * @param fechaInscripcion
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCNNuip> buscarSerialSircRCN(String serial, Date fechaInscripcion) throws WebServiceInvocationException, ParseException, NumberFormatException {
        List<RegistroVRCN> registroVRCNList;
        List<SircRCNNuip> sircRCNList;
        RCNDatos rcnDatos = new RCNDatos(serial, getFechaFormateada(fechaInscripcion, DATE_FORMAT_YYYY_MM_DD));
        registroVRCNList = RCNFACADEINSTANCE.consultarVRCNIDSYSTEMCaso7(rcnDatos);
        sircRCNList = Adaptador.adaptaListSircRCNNuip(registroVRCNList);
        return sircRCNList;
    }

    /**
     *
     * @param serial
     * @param oficina
     * @param estados
     * @return
     */
    public static List<SircRCNNuip> buscarSerialSircRCN(String serial, String oficina, List<String> estados) throws WebServiceInvocationException, ParseException, NumberFormatException {
        List<RegistroVRCN> registroVRCNList;
        List<SircRCNNuip> sircRCNList;
        RCNDatos rcnDatos = new RCNDatos(serial);
        rcnDatos.setCodOficina(oficina);
        rcnDatos.setEstados(estados);
        registroVRCNList = RCNFACADEINSTANCE.consultarVRCNIDSYSTEMCaso4(rcnDatos);
        sircRCNList = Adaptador.adaptaListSircRCNNuip(registroVRCNList);
        return sircRCNList;
    }

    /**
     * Consulta por serial, fechaInscripción y codOficina IN estados. Todos los 
     * datos son obligatorios.
     * @param serial
     * @param fechaInscripcion
     * @param codOficina
     * @param estados
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCNNuip> buscarSerialSircRCN(String serial, Date fechaInscripcion, String codOficina,
            List<String> estados) throws WebServiceInvocationException, ParseException, NumberFormatException {
        List<RegistroVRCN> registroVRCNList;
        List<SircRCNNuip> sircRCNList;
        RCNDatos rcnDatos = new RCNDatos(serial, getFechaFormateada(fechaInscripcion, DATE_FORMAT_YYYY_MM_DD));
        rcnDatos.setCodOficina(codOficina);
        rcnDatos.setEstados(estados);
        registroVRCNList = RCNFACADEINSTANCE.consultarVRCNIDSYSTEMCaso5(rcnDatos);
        sircRCNList = Adaptador.adaptaListSircRCNNuip(registroVRCNList);
        return sircRCNList;
    }

    /**
     *
     * @param serial
     * @param fechaInscripcion
     * @param nuip
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCNNuip> buscarSerialSircRCN(String serial, Date fechaInscripcion, String nuip)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        List<RegistroVRCN> registroVRCNList;
        List<SircRCNNuip> sircRCNList;
        RCNDatos rcnDatos = new RCNDatos(serial, getFechaFormateada(fechaInscripcion, DATE_FORMAT_YYYY_MM_DD));
        rcnDatos.setNuip(nuip);
        registroVRCNList = RCNFACADEINSTANCE.consultarVRCNIDSYSTEMCaso18(rcnDatos);
        sircRCNList = Adaptador.adaptaListSircRCNNuip(registroVRCNList);
        return sircRCNList;
    }

    /**
     * 
     * @param serial
     * @param codOficina
     * @param fechaInscripcion
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException 
     */
    public static List<SircRCNNuip> buscarSerialSircRCN(String serial, String codOficina, Date fechaInscripcion)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        List<RegistroVRCN> registroVRCNList;
        List<SircRCNNuip> sircRCNList;
        RCNDatos rcnDatos = new RCNDatos(serial, getFechaFormateada(fechaInscripcion, DATE_FORMAT_YYYY_MM_DD));
        rcnDatos.setCodOficina(codOficina);
        registroVRCNList = RCNFACADEINSTANCE.consultarVRCNIDSYSTEMCaso2(rcnDatos);
        sircRCNList = Adaptador.adaptaListSircRCNNuip(registroVRCNList);
        return sircRCNList;
    }

    /**
     *
     * @param nuip
     * @param estados
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCNNuip> buscarNuipSircRCN(String nuip, List<String> estados) throws WebServiceInvocationException, ParseException, NumberFormatException {
        if(nuip.length() > DIGITOS_NUIP){
            return new ArrayList<SircRCNNuip>();
        }
        List<RegistroVRCN> registroVRCNList;
        List<SircRCNNuip> sircRCNList;
        RCNDatos rcnDatos = new RCNDatos();
        rcnDatos.setNuip(nuip);
        rcnDatos.setEstados(estados);
        registroVRCNList = RCNFACADEINSTANCE.consultarVRCNIDSYSTEMCaso11(rcnDatos);
        sircRCNList = Adaptador.adaptaListSircRCNNuip(registroVRCNList);
        return sircRCNList;
    }

    /**
     *
     * @param nuip
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCNNuip> buscarNuipSircRCN(String nuip) throws WebServiceInvocationException, ParseException, NumberFormatException {
        if(nuip.length() > DIGITOS_NUIP){
            return new ArrayList<SircRCNNuip>();
        }
        List<RegistroVRCN> registroVRCNList;
        List<SircRCNNuip> sircRCNList;
        RCNDatos rcnDatos = new RCNDatos();
        rcnDatos.setNuip(nuip);
        registroVRCNList = RCNFACADEINSTANCE.consultarVRCNIDSYSTEMCasos14_15_16(rcnDatos);
        sircRCNList = Adaptador.adaptaListSircRCNNuip(registroVRCNList);
        return sircRCNList;
    }

    /**
     *
     * @param claseDoc
     * @param nuip
     * @param estados
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCNNuip> buscarNuipSircRCN(String claseDoc, String nuip, List<String> estados) throws WebServiceInvocationException,
            ParseException, NumberFormatException {
        if(nuip.length() > DIGITOS_NUIP){
            return new ArrayList<SircRCNNuip>();
        }
        List<RegistroVRCN> registroVRCNList;
        List<SircRCNNuip> sircRCNList;
        RCNDatos rcnDatos = new RCNDatos();
        rcnDatos.setClaseDoc(claseDoc);
        rcnDatos.setNuip(nuip);
        rcnDatos.setEstados(estados);
        registroVRCNList = RCNFACADEINSTANCE.consultarVRCNIDSYSTEMCaso20(rcnDatos);
        sircRCNList = Adaptador.adaptaListSircRCNNuip(registroVRCNList);
        return sircRCNList;
    }

    /**
     *
     * @param claseDoc
     * @param nuip
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCNNuip> buscarNuipSircRCN(String claseDoc, String nuip) throws WebServiceInvocationException,
            ParseException, NumberFormatException {
        if(nuip.length() > DIGITOS_NUIP){
            return new ArrayList<SircRCNNuip>();
        }
        List<RegistroVRCN> registroVRCNList;
        List<SircRCNNuip> sircRCNList;
        RCNDatos rcnDatos = new RCNDatos();
        rcnDatos.setClaseDoc(claseDoc);
        rcnDatos.setNuip(nuip);
        registroVRCNList = RCNFACADEINSTANCE.consultarVRCNIDSYSTEMCaso10(rcnDatos);
        sircRCNList = Adaptador.adaptaListSircRCNNuip(registroVRCNList);
        return sircRCNList;
    }

    /**
     *
     * @param nombre1
     * @param nombre2
     * @param apellido1
     * @param apellido2
     * @param fechaNacimiento
     * @param sexo
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCNNuip> buscarNAFSircRCNNuip(String nombre1, String nombre2, String apellido1,
            String apellido2, Date fechaNacimiento, String sexo) throws WebServiceInvocationException, ParseException, NumberFormatException {
        List<RegistroVRCN> registroVRCNList;
        List<SircRCNNuip> sircRCNList;
        RCNDatos rcnDatos = new RCNDatos(nombre1, nombre2, apellido1, apellido2, 
                sexo, getFechaFormateada(fechaNacimiento, DATE_FORMAT_YYYY_MM_DD));
        registroVRCNList = RCNFACADEINSTANCE.consultarVRCNIDSYSTEMCaso17(rcnDatos);
        sircRCNList = Adaptador.adaptaListSircRCNNuip(registroVRCNList);
        return sircRCNList;

    }

    /**
     *
     * @param nombre1
     * @param nombre2
     * @param apellido1
     * @param apellido2
     * @param fechaNacimiento
     * @param sexo
     * @param estados
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCNNuip> buscarNAFSircRCNNuip(String nombre1, String nombre2, String apellido1,
            String apellido2, Date fechaNacimiento, String sexo, List<String> estados) throws WebServiceInvocationException, ParseException, NumberFormatException {
        List<RegistroVRCN> registroVRCNList;
        List<SircRCNNuip> sircRCNList;
        RCNDatos rcnDatos = new RCNDatos(nombre1, nombre2, apellido1, apellido2, 
                sexo, getFechaFormateada(fechaNacimiento, DATE_FORMAT_YYYY_MM_DD));
        rcnDatos.setEstados(estados);
        registroVRCNList = RCNFACADEINSTANCE.consultarVRCNIDSYSTEMCaso21(rcnDatos);
        sircRCNList = Adaptador.adaptaListSircRCNNuip(registroVRCNList);
        return sircRCNList;

    }

    /**
     * 
     * @param codOficina
     * @param nombre1
     * @param nombre2
     * @param apellido1
     * @param apellido2
     * @param fechaNacimiento
     * @param sexo
     * @param estados
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException 
     */
    public static List<SircRCNNuip> buscarNAFSircRCNNuip(String codOficina, String nombre1, String nombre2, String apellido1,
            String apellido2, Date fechaNacimiento, String sexo, List<String> estados) throws WebServiceInvocationException, ParseException, NumberFormatException {
        List<RegistroVRCN> registroVRCNList;
        List<SircRCNNuip> sircRCNList;
        RCNDatos rcnDatos = new RCNDatos(nombre1, nombre2, apellido1, apellido2, 
                sexo, getFechaFormateada(fechaNacimiento, DATE_FORMAT_YYYY_MM_DD));
        rcnDatos.setCodOficina(codOficina);
        rcnDatos.setEstados(estados);
        registroVRCNList = RCNFACADEINSTANCE.consultarVRCNIDSYSTEMCaso12(rcnDatos);
        sircRCNList = Adaptador.adaptaListSircRCNNuip(registroVRCNList);
        return sircRCNList;
    }

    /**
     * 
     * @param codOficina
     * @param nombre1
     * @param nombre2
     * @param apellido1
     * @param apellido2
     * @param fechaNacimiento
     * @param sexo
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException 
     */
    public static List<SircRCNNuip> buscarNAFSircRCNNuip(String codOficina, String nombre1, String nombre2, String apellido1, String apellido2, 
            Date fechaNacimiento, String sexo) throws WebServiceInvocationException, ParseException, NumberFormatException {
        List<RegistroVRCN> registroVRCNList;
        List<SircRCNNuip> sircRCNList;
        RCNDatos rcnDatos = new RCNDatos(nombre1, nombre2, apellido1, apellido2, 
                sexo, getFechaFormateada(fechaNacimiento, DATE_FORMAT_YYYY_MM_DD));
        rcnDatos.setCodOficina(codOficina);
        registroVRCNList = RCNFACADEINSTANCE.consultarVRCNIDSYSTEMCaso22(rcnDatos);
        sircRCNList = Adaptador.adaptaListSircRCNNuip(registroVRCNList);
        return sircRCNList;
    }

}
