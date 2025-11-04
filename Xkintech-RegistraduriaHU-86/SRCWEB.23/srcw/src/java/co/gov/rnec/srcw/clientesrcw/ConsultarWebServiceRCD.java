/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.clientesrcw;

import co.gov.rnec.srcw.fachadas.RCDFacade;
import co.gov.rnec.srcw.model.SircRCD;
import java.text.ParseException;
import java.util.Date;
import java.util.List;
import co.gov.rnec.srcw.modelos.RCDDatos;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.utilities.DateOperations.DATE_FORMAT_YYYY_MM_DD;
import static co.gov.rnec.srcw.utilities.DateOperations.getFechaFormateada;
import ws.consultas.vrcd.RegistroVRCD;

/**
 *
 * @author José Polo
 */
public class ConsultarWebServiceRCD {

    private static final RCDFacade RCDFACADEINSTANCE = RCDFacade.getInstanceRCD();

    /**
     * Consulta por serial
     *
     * @param serial
     * @return
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     * @throws java.text.ParseException
     */
    public static List<SircRCD> buscarSerialSircRCD(String serial) throws WebServiceInvocationException, ParseException, NumberFormatException {
        RCDDatos rcdDatos = new RCDDatos(serial);
        List<RegistroVRCD> registroVRCD = RCDFACADEINSTANCE.consultarVRCDIDSYSTEMCaso16(rcdDatos);
        List<SircRCD> sircRCDList = Adaptador.adaptaListSircRCD(registroVRCD);
        return sircRCDList;
    }

    /**
     * Consulta por serial, fecha de inscripción IN estados
     *
     * @param serial
     * @param fechaInscripcion
     * @param estados
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCD> buscarSerialSircRCD(String serial, Date fechaInscripcion, List<String> estados)
            throws WebServiceInvocationException, ParseException, NumberFormatException {

        RCDDatos rcdDatos = new RCDDatos(serial, getFechaFormateada(fechaInscripcion, DATE_FORMAT_YYYY_MM_DD));
        rcdDatos.setEstados(estados);
        List<RegistroVRCD> registroVRCD = RCDFACADEINSTANCE.consultarVRCDIDSYSTEMCaso3(rcdDatos);
        return Adaptador.adaptaListSircRCD(registroVRCD);
    }

    /**
     * Consulta por serial y fecha de inscripción
     *
     * @param serial
     * @param fechaInscripcion
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCD> buscarSerialSircRCD(String serial, Date fechaInscripcion)
            throws WebServiceInvocationException, ParseException, NumberFormatException {

        RCDDatos rcdDatos = new RCDDatos(serial, getFechaFormateada(fechaInscripcion, DATE_FORMAT_YYYY_MM_DD));
        List<RegistroVRCD> registroVRCD = RCDFACADEINSTANCE.consultarVRCDIDSYSTEMCaso14(rcdDatos);
        return Adaptador.adaptaListSircRCD(registroVRCD);
    }

    /**
     * Consulta por serial, codigo de oficina IN estados
     *
     * @param serial
     * @param codOficina
     * @param estados
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCD> buscarSircRCDSerial(String serial, String codOficina, List<String> estados)
            throws WebServiceInvocationException, ParseException, NumberFormatException {

        RCDDatos rcdDatos = new RCDDatos(serial);
        rcdDatos.setCodOficina(codOficina);
        rcdDatos.setEstados(estados);
        List<RegistroVRCD> registroVRCD = RCDFACADEINSTANCE.consultarVRCDIDSYSTEMCaso4(rcdDatos);
        return Adaptador.adaptaListSircRCD(registroVRCD);
    }

    /**
     * Consulta por serial, codigo de oficina, fecha de inscripción IN estados
     *
     * @param serial
     * @param codOficina
     * @param fechaInscripcion
     * @param estados
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCD> buscarSerialSircRCD(String serial, String codOficina, 
            Date fechaInscripcion, List<String> estados)
            throws WebServiceInvocationException, ParseException, NumberFormatException {

        RCDDatos rcdDatos = new RCDDatos(serial);
        rcdDatos.setCodOficina(codOficina);
        rcdDatos.setFechaInscrip(getFechaFormateada(fechaInscripcion, DATE_FORMAT_YYYY_MM_DD));
        rcdDatos.setEstados(estados);
        List<RegistroVRCD> registroVRCD = RCDFACADEINSTANCE.consultarVRCDIDSYSTEMCaso4(rcdDatos);
        return Adaptador.adaptaListSircRCD(registroVRCD);
    }
    
    /**
     * Consulta por serial, fecha de defunción y código de oficina. Solo el
     * serial es obligatorio.
     *
     * @param serial
     * @param fechaDefuncion
     * @param codOficina
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCD> buscarSerialSircRCD(String serial, Date fechaDefuncion, String codOficina)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        RCDDatos rcdDatos = new RCDDatos(serial);
        rcdDatos.setFechaDefuncion(getFechaFormateada(fechaDefuncion, DATE_FORMAT_YYYY_MM_DD));
        rcdDatos.setCodOficina(codOficina);
        List<RegistroVRCD> registroVRCD = RCDFACADEINSTANCE.consultarVRCDIDSYSTEMCaso24(rcdDatos);
        return Adaptador.adaptaListSircRCD(registroVRCD);
    }

    /**
     * Consulta por clase y numero de documento del fallecido IN estados
     *
     * @param claseDocIdentidadFallecido
     * @param numDocIdentidadFallecido
     * @param estados
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCD> buscarSircRCDClaseDocYNumDocFallecido(String claseDocIdentidadFallecido, String numDocIdentidadFallecido,
            List<String> estados) throws WebServiceInvocationException, ParseException, NumberFormatException {

        RCDDatos rcdDatos = new RCDDatos();
        rcdDatos.setTipodoc(claseDocIdentidadFallecido);
        rcdDatos.setDoc(numDocIdentidadFallecido);
        rcdDatos.setEstados(estados);
        List<RegistroVRCD> registroVRCD = RCDFACADEINSTANCE.consultarVRCDIDSYSTEMCaso15(rcdDatos);
        return Adaptador.adaptaListSircRCD(registroVRCD);
    }

    /**
     * Consulta por clase y numero de documento del fallecido
     *
     * @param claseDocIdentidadFallecido
     * @param numDocIdentidadFallecido
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCD> buscarSircRCDClaseDocYNumDocFallecido(String claseDocIdentidadFallecido, String numDocIdentidadFallecido)
            throws WebServiceInvocationException, ParseException, NumberFormatException {

        RCDDatos rcdDatos = new RCDDatos();
        rcdDatos.setTipodoc(claseDocIdentidadFallecido);
        rcdDatos.setDoc(numDocIdentidadFallecido);
        List<RegistroVRCD> registroVRCD = RCDFACADEINSTANCE.consultarVRCDIDSYSTEMCaso9(rcdDatos);
        return Adaptador.adaptaListSircRCD(registroVRCD);
    }

    /**
     * Consulta por NAF y sexo del fallecido In estados
     *
     * @param apellido1Fallecido
     * @param apellido2Fallecido
     * @param nombre1Fallecido
     * @param nombre2Fallecido
     * @param sexo
     * @param fechaDefuncion
     * @param estados
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCD> buscarSircRCDNAF(String apellido1Fallecido, String apellido2Fallecido, String nombre1Fallecido,
            String nombre2Fallecido, String sexo, Date fechaDefuncion, List<String> estados)
            throws WebServiceInvocationException, ParseException, NumberFormatException {

        RCDDatos rcdDatos = new RCDDatos();
        rcdDatos.setApellido1(apellido1Fallecido);
        rcdDatos.setApellido2(apellido2Fallecido);
        rcdDatos.setNombre1(nombre1Fallecido);
        rcdDatos.setNombre2(nombre2Fallecido);
        rcdDatos.setGenero(sexo);
        rcdDatos.setFechaDefuncion(getFechaFormateada(fechaDefuncion, DATE_FORMAT_YYYY_MM_DD));
        rcdDatos.setEstados(estados);

        List<RegistroVRCD> registroVRCD = RCDFACADEINSTANCE.consultarVRCDIDSYSTEMCaso22(rcdDatos);
        return Adaptador.adaptaListSircRCD(registroVRCD);
    }

    /**
     * Consulta por NAF y sexo del fallecido
     *
     * @param apellido1Fallecido
     * @param apellido2Fallecido
     * @param nombre1Fallecido
     * @param nombre2Fallecido
     * @param sexo
     * @param fechaDefuncion
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCD> buscarSircRCDNAF(String apellido1Fallecido, String apellido2Fallecido,
            String nombre1Fallecido, String nombre2Fallecido, String sexo, Date fechaDefuncion)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        RCDDatos rcdDatos = new RCDDatos();
        rcdDatos.setApellido1(apellido1Fallecido);
        rcdDatos.setApellido2(apellido2Fallecido);
        rcdDatos.setNombre1(nombre1Fallecido);
        rcdDatos.setNombre2(nombre2Fallecido);
        rcdDatos.setGenero(sexo);
        rcdDatos.setFechaDefuncion(getFechaFormateada(fechaDefuncion, DATE_FORMAT_YYYY_MM_DD));
        List<RegistroVRCD> registroVRCD = RCDFACADEINSTANCE.consultarVRCDIDSYSTEMCaso17(rcdDatos);
        return Adaptador.adaptaListSircRCD(registroVRCD);
    }

    /**
     * Consulta por NAF, sexo del fallecido y codigo de oficina
     *
     * @param apellido1Fallecido
     * @param apellido2Fallecido
     * @param nombre1Fallecido
     * @param nombre2Fallecido
     * @param sexo
     * @param fechaDefuncion
     * @param codOficina
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCD> buscarSircRCDNAF(String apellido1Fallecido, String apellido2Fallecido,
            String nombre1Fallecido, String nombre2Fallecido, String sexo, Date fechaDefuncion, String codOficina)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        RCDDatos rcdDatos = new RCDDatos();
        rcdDatos.setApellido1(apellido1Fallecido);
        rcdDatos.setApellido2(apellido2Fallecido);
        rcdDatos.setNombre1(nombre1Fallecido);
        rcdDatos.setNombre2(nombre2Fallecido);
        rcdDatos.setGenero(sexo);
        rcdDatos.setFechaDefuncion(getFechaFormateada(fechaDefuncion, DATE_FORMAT_YYYY_MM_DD));
        rcdDatos.setCodOficina(codOficina);
        List<RegistroVRCD> registroVRCD = RCDFACADEINSTANCE.consultarVRCDIDSYSTEMCaso10(rcdDatos);
        return Adaptador.adaptaListSircRCD(registroVRCD);
    }

    /**
     * Consulta por NAF, sexo del fallecido, codigo de oficina IN estados
     *
     * @param apellido1Fallecido
     * @param apellido2Fallecido
     * @param nombre1Fallecido
     * @param nombre2Fallecido
     * @param sexo
     * @param fechaDefuncion
     * @param estados
     * @param codOficina
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCD> buscarSircRCDNAF(String apellido1Fallecido, String apellido2Fallecido, String nombre1Fallecido, String nombre2Fallecido,
            String sexo, Date fechaDefuncion, List<String> estados, String codOficina) throws WebServiceInvocationException, ParseException,
            NumberFormatException {

        RCDDatos rcdDatos = new RCDDatos();
        rcdDatos.setApellido1(apellido1Fallecido);
        rcdDatos.setApellido2(apellido2Fallecido);
        rcdDatos.setNombre1(nombre1Fallecido);
        rcdDatos.setNombre2(nombre2Fallecido);
        rcdDatos.setGenero(sexo);
        rcdDatos.setFechaDefuncion(getFechaFormateada(fechaDefuncion, DATE_FORMAT_YYYY_MM_DD));
        rcdDatos.setCodOficina(codOficina);
        rcdDatos.setEstados(estados);
        List<RegistroVRCD> registroVRCD = RCDFACADEINSTANCE.consultarVRCDIDSYSTEMCaso23(rcdDatos);
        return Adaptador.adaptaListSircRCD(registroVRCD);
    }

    /**
     * Consulta por el nuip de un fallecido. Este caso aun no esta soportado por
     * el webservice.
     *
     * @param nuip
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCD> buscarNuipSircRCD(String nuip) throws WebServiceInvocationException, ParseException, NumberFormatException {
        RCDDatos rcdDatos = new RCDDatos();
        rcdDatos.setDoc(nuip);
        List<RegistroVRCD> registroVRCD = RCDFACADEINSTANCE.consultarVRCDIDSYSTEMCaso8(rcdDatos);
        return Adaptador.adaptaListSircRCD(registroVRCD);
    }

    /**
     * Consulta por serial, fecha de inscripción, clase de documento y numero de
     * documento
     *
     * @param serial
     * @param fechaInscripcion
     * @param claseDoc
     * @param numDoc
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCD> buscarSircRCDSerialFechaInsClaseDocYNumDocFallecido(String serial, Date fechaInscripcion, String claseDoc,
            String numDoc) throws WebServiceInvocationException, ParseException, NumberFormatException {
        RCDDatos rcdDatos = new RCDDatos(serial, getFechaFormateada(fechaInscripcion, DATE_FORMAT_YYYY_MM_DD));
        rcdDatos.setTipodoc(claseDoc);
        rcdDatos.setDoc(numDoc);
        List<RegistroVRCD> registroVRCD = RCDFACADEINSTANCE.consultarVRCDIDSYSTEMCaso19(rcdDatos);
        return Adaptador.adaptaListSircRCD(registroVRCD);
    }

}
