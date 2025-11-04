/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.clientesrcw;

import co.gov.rnec.srcw.fachadas.RCMFacade;
import co.gov.rnec.srcw.model.SircRCM;
import java.text.ParseException;
import java.util.Date;
import java.util.List;
import co.gov.rnec.srcw.modelos.RCMDatos;
import static co.gov.rnec.srcw.utilities.DateOperations.DATE_FORMAT_YYYY_MM_DD;
import static co.gov.rnec.srcw.utilities.DateOperations.getFechaFormateada;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import ws.consultas.vrcm.RegistroVRCM;

/**
 *
 * Clase para que los metodos en SRCW realicen las consultas al servicio web
 * VRCM
 *
 * @author Jose Polo
 */
public class ConsultarWebServiceRCM {

    private static final RCMFacade RCMFACADEINSTANCE = RCMFacade.getInstanceRCM();

    /**
     * Consulta los registros por serial
     *
     * @param serial del registro
     * @return lista de obejtos SircRCM con los resultados de la consulta
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     * @throws java.text.ParseException
     */
    public static List<SircRCM> buscarSerialSircRCM(String serial) throws WebServiceInvocationException, ParseException, NumberFormatException {
        RCMDatos rcmDatos = new RCMDatos(serial);
        List<RegistroVRCM> registroVRCM = RCMFACADEINSTANCE.consultarVRCMIDSYSTEMCaso8(rcmDatos);
        return Adaptador.adaptaListSircRCM(registroVRCM);
    }

    /**
     * Consulta los registros por serial, fecha in by estado
     *
     * @param serial del registro
     * @param fechaInscripcion fecha inscripción del registro
     * @param estados lista de estados
     * @return lista de obejtos SircRCM con los resultados de la consulta
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     * @throws java.text.ParseException
     */
    public static List<SircRCM> buscarSerialSircRCM(String serial, Date fechaInscripcion, List<String> estados)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        RCMDatos rcmDatos = new RCMDatos(serial, getFechaFormateada(fechaInscripcion, DATE_FORMAT_YYYY_MM_DD));
        rcmDatos.setEstados(estados);
        List<RegistroVRCM> registroVRCM = RCMFACADEINSTANCE.consultarVRCMIDSYSTEMCaso3(rcmDatos);
        return Adaptador.adaptaListSircRCM(registroVRCM);
    }

    /**
     * Consulta los rergistros por serial, fecha de inscripción y el estado
     *
     * @param serial del registro
     * @param fechaInscripcion inscripción del registro
     * @param estado
     * @return lista de obejtos SircRCM con los resultados de la consulta
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     * @throws java.text.ParseException
     */
    public static List<SircRCM> buscarSerialSircRCM(String serial, Date fechaInscripcion, String estado)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        RCMDatos rcmDatos = new RCMDatos(serial, getFechaFormateada(fechaInscripcion, DATE_FORMAT_YYYY_MM_DD));
        rcmDatos.setEstado(estado);
        List<RegistroVRCM> registroVRCM = RCMFACADEINSTANCE.consultarVRCMIDSYSTEMCaso1(rcmDatos);
        return Adaptador.adaptaListSircRCM(registroVRCM);
    }

    /**
     * Consulta los registros por serial y fecha de inscripción
     *
     * @param serial del registro
     * @param fechaInscripcion inscripción del registro
     * @return lista de obejtos SircRCM con los resultados de la consulta
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     * @throws java.text.ParseException
     */
    public static List<SircRCM> buscarSerialSircRCM(String serial, Date fechaInscripcion)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        RCMDatos rcmDatos = new RCMDatos(serial, getFechaFormateada(fechaInscripcion, DATE_FORMAT_YYYY_MM_DD));
        List<RegistroVRCM> registroVRCM = RCMFACADEINSTANCE.consultarVRCMIDSYSTEMCaso7(rcmDatos);
        return Adaptador.adaptaListSircRCM(registroVRCM);
    }

    /**
     * Consulta los registros por serial, fechaInscripcion, claseDocContrayente,
     * numDocContrayente, claseDocLaContrayente y numDocLaContrayente
     *
     * @param serial
     * @param fechaInscripcion
     * @param claseDocContrayente
     * @param numDocContrayente
     * @param claseDocLaContrayente
     * @param numDocLaContrayente
     * @return lista de obejtos SircRCM con los resultados de la consulta
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     * @throws java.text.ParseException
     */
    public static List<SircRCM> buscarSerialSircRCM(String serial, String fechaInscripcion, String claseDocContrayente,
            String numDocContrayente, String claseDocLaContrayente, String numDocLaContrayente)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        RCMDatos rcmDatos = new RCMDatos(serial, fechaInscripcion);
        rcmDatos.setClaseDocContrayente(claseDocContrayente);
        rcmDatos.setNumDocContrayente(numDocContrayente);
        rcmDatos.setClaseDocDeLaContrayente(claseDocLaContrayente);
        rcmDatos.setNumDocDeLaContrayente(numDocLaContrayente);
        List<RegistroVRCM> registroVRCM = RCMFACADEINSTANCE.consultarVRCMIDSYSTEMCaso19(rcmDatos);
        return Adaptador.adaptaListSircRCM(registroVRCM);
    }

    /**
     * Consulta los registros por serial y codigo de oficina y filtra por
     * estados
     *
     * @param serial del registro
     * @param codOficina codigo de la oficina de registro
     * @param estados
     * @return lista de obejtos SircRCM con los resultados de la consulta
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     * @throws java.text.ParseException
     */
    public static List<SircRCM> buscarSerialSircRCM(String serial, String codOficina, List<String> estados) throws WebServiceInvocationException, ParseException, NumberFormatException {
        RCMDatos rcmDatos = new RCMDatos(serial);
        rcmDatos.setCodOficina(codOficina);
        rcmDatos.setEstados(estados);
        List<RegistroVRCM> registroVRCM = RCMFACADEINSTANCE.consultarVRCMIDSYSTEMCaso4(rcmDatos);
        return Adaptador.adaptaListSircRCM(registroVRCM);
    }

    /**
     * Consulta los registros por serial, codigo de la oficina y la fecha de
     * inscripción
     *
     * @param serial del registro
     * @param CodOficina donde se realizo el registro
     * @param fechaInscripcion inscripción del registro
     * @return lista de obejtos SircRCM con los resultados de la consulta
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     * @throws java.text.ParseException
     */
    public static List<SircRCM> buscarSerialSircRCM(String serial, String CodOficina, Date fechaInscripcion) throws WebServiceInvocationException, ParseException, NumberFormatException {
        RCMDatos rcmDatos = new RCMDatos(serial, getFechaFormateada(fechaInscripcion, DATE_FORMAT_YYYY_MM_DD));
        rcmDatos.setCodOficina(CodOficina);
        List<RegistroVRCM> registroVRCM = RCMFACADEINSTANCE.consultarVRCMIDSYSTEMCaso2(rcmDatos);
        return Adaptador.adaptaListSircRCM(registroVRCM);
    }

    /**
     * Consulta los registros por serial, codigo de la oficina, la fecha de
     * inscripción y estados.
     *
     * @param serial del registro
     * @param CodOficina donde se realizo el registro
     * @param fechaInscripcion inscripción del registro
     * @param estados lista de estados a buscar
     * @return lista de obejtos SircRCM con los resultados de la consulta
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     * @throws java.text.ParseException
     */
    public static List<SircRCM> buscarSerialSircRCM(String serial, String CodOficina, 
            Date fechaInscripcion, List<String> estados) throws WebServiceInvocationException, ParseException, NumberFormatException {
        RCMDatos rcmDatos = new RCMDatos(serial, getFechaFormateada(fechaInscripcion, DATE_FORMAT_YYYY_MM_DD));
        rcmDatos.setCodOficina(CodOficina);
        rcmDatos.setEstados(estados);
        List<RegistroVRCM> registroVRCM = RCMFACADEINSTANCE.consultarVRCMIDSYSTEMCaso5(rcmDatos);
        return Adaptador.adaptaListSircRCM(registroVRCM);
    }
    
    /**
     * Consulta los registros usando los nombres y apellidos de uno de los
     * contrayentes junto con la fecha de celebración del matrimonio
     *
     *
     * @param primerApellidoContrayente
     * @param segundoApellidoContrayente Dato opcional
     * @param primerNombreContrayente
     * @param segundoNombreContrayente Dato opcional
     * @param fechaCelebracionMatrimonio
     * @return lista de obejtos SircRCM con los resultados de la consulta
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCM> buscarNAFSircRCM(
            String primerApellidoContrayente, String segundoApellidoContrayente,
            String primerNombreContrayente, String segundoNombreContrayente,
            Date fechaCelebracionMatrimonio)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        
        RCMDatos rcmDatos = new RCMDatos(primerNombreContrayente, segundoNombreContrayente,
                primerApellidoContrayente, segundoApellidoContrayente, getFechaFormateada(fechaCelebracionMatrimonio, DATE_FORMAT_YYYY_MM_DD));
        List<RegistroVRCM> registroVRCM = RCMFACADEINSTANCE.consultarVRCMIDSYSTEMCaso22(rcmDatos);
        return Adaptador.adaptaListSircRCM(registroVRCM);
    }

    /**
     * Consulta los registros usando los nombres y apellidos de uno de los
     * contrayentes junto con la fecha de celebración del matrimonio y los
     * filtra por estado
     *
     * @param primerApellidoContrayente
     * @param segundoApellidoContrayente Dato opcional
     * @param primerNombreContrayente
     * @param segundoNombreContrayente Dato opcional
     * @param fechaCelebracionMatrimonio
     * @param estados
     * @return lista de obejtos SircRCM con los resultados de la consulta
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCM> buscarNAFSircRCM(
            String primerApellidoContrayente, String segundoApellidoContrayente,
            String primerNombreContrayente, String segundoNombreContrayente,
            Date fechaCelebracionMatrimonio, List<String> estados)
            throws WebServiceInvocationException, ParseException, NumberFormatException {

        RCMDatos rcmDatos = new RCMDatos(primerNombreContrayente, segundoNombreContrayente,
                primerApellidoContrayente, segundoApellidoContrayente, getFechaFormateada(fechaCelebracionMatrimonio, DATE_FORMAT_YYYY_MM_DD));
        rcmDatos.setEstados(estados);
        List<RegistroVRCM> registroVRCM = RCMFACADEINSTANCE.consultarVRCMIDSYSTEMCaso23(rcmDatos);
        return Adaptador.adaptaListSircRCM(registroVRCM);
    }

    /**
     * Consulta los registros usando los nombres y apellidos de uno de los
     * contrayentes junto con la fecha de celebración del matrimonio, los filtra
     * por estado y el código de la oficina
     *
     * @param primerApellidoContrayente
     * @param segundoApellidoContrayente Dato opcional
     * @param primerNombreContrayente
     * @param segundoNombreContrayente Dato opcional
     * @param fechaCelebracionMatrimonio
     * @param estados
     * @param CodOficina Dato opcional
     * @return lista de obejtos SircRCM con los resultados de la consulta
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCM> buscarNAFSircRCM(
            String primerApellidoContrayente, String segundoApellidoContrayente,
            String primerNombreContrayente, String segundoNombreContrayente,
            Date fechaCelebracionMatrimonio, List<String> estados, String CodOficina)
            throws WebServiceInvocationException, ParseException, NumberFormatException {

        RCMDatos rcmDatos = new RCMDatos(primerNombreContrayente, segundoNombreContrayente,
                primerApellidoContrayente, segundoApellidoContrayente, getFechaFormateada(fechaCelebracionMatrimonio, DATE_FORMAT_YYYY_MM_DD));
        rcmDatos.setEstados(estados);
        rcmDatos.setCodOficina(CodOficina);
        List<RegistroVRCM> registroVRCM = RCMFACADEINSTANCE.consultarVRCMIDSYSTEMCaso21(rcmDatos);
        return  Adaptador.adaptaListSircRCM(registroVRCM);
    }

    /**
     * Consulta los registros usando el tipo y numero de documento de el
     * contrayente o la contrayente
     *
     * @param claseDocContrayente
     * @param numDocContrayente
     * @param claseDocLaContrayente
     * @param numDocLaContrayente
     * @return lista de obejtos SircRCM con los resultados de la consulta
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     * @throws java.text.ParseException
     */
    public static List<SircRCM> buscarClaseYNumDocSircRCM(String claseDocContrayente,
            String numDocContrayente, String claseDocLaContrayente, String numDocLaContrayente)
            throws WebServiceInvocationException, ParseException, NumberFormatException {

        RCMDatos rcmDatos = new RCMDatos();
        rcmDatos.setClaseDocContrayente(claseDocContrayente);
        rcmDatos.setNumDocContrayente(numDocContrayente);
        rcmDatos.setClaseDocDeLaContrayente(claseDocLaContrayente);
        rcmDatos.setNumDocDeLaContrayente(numDocLaContrayente);
        List<RegistroVRCM> registroVRCM = RCMFACADEINSTANCE.consultarVRCMIDSYSTEMCaso10(rcmDatos);
        return Adaptador.adaptaListSircRCM(registroVRCM);
    }

    /**
     *
     * @param claseDocContrayente
     * @param numDocContrayente
     * @param estados
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCM> buscarClaseYNumDocSircRCM(String claseDocContrayente, String numDocContrayente, List<String> estados)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        RCMDatos rcmDatos = new RCMDatos();
        rcmDatos.setClaseDocContrayente(claseDocContrayente);
        rcmDatos.setNumDocContrayente(numDocContrayente);
        rcmDatos.setEstados(estados);
        List<RegistroVRCM> registroVRCM = RCMFACADEINSTANCE.consultarVRCMIDSYSTEMCaso17(rcmDatos);
        return Adaptador.adaptaListSircRCM(registroVRCM);

    }

}
