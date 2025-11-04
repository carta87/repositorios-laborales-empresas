/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.clientesrcw;

import co.gov.rnec.srcw.model.SircRCNNip;
import static co.gov.rnec.srcw.utilities.DateOperations.DATE_FORMAT_YYYY_MM_DD;
import static co.gov.rnec.srcw.utilities.DateOperations.getFechaFormateada;
import co.gov.rnec.srcw.fachadas.VNIPRCNFacade;
import java.text.ParseException;
import java.util.Date;
import java.util.List;
import co.gov.rnec.srcw.modelos.VNIPRCNDatos;
import co.gov.rnec.srcw.util.WebServiceInvocationException;

/**
 *
 * @author José Polo
 */
public class ConsultarWebServiceRCNNIP {

    private static final VNIPRCNFacade VNIPRCNFACADEINSTANCE = VNIPRCNFacade.getInstance();
    
    /**
     *
     * @param serial serial del registro a buscar
     * @return Una lista de registros SircRCNNip
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCNNip> buscarSerialSircRCNNip(String serial)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        VNIPRCNDatos vniprcnDatos = new VNIPRCNDatos(serial, null);
        return Adaptador.adaptaListSircRCNNip(VNIPRCNFACADEINSTANCE.consultarVNIPRCNIDSYSTEMCaso8(vniprcnDatos));
    }
    
    /**
     *
     * @param serial del registro a buscar
     * @param fechaInscripcion del registro a buscar
     * @param estados tipos de estados a buscar
     * @return Una lista de registros SircRCNNip
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCNNip> buscarSerialSircRCNNip(String serial, Date fechaInscripcion, List<String> estados)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        VNIPRCNDatos vniprcnDatos = new VNIPRCNDatos(serial, getFechaFormateada(fechaInscripcion, DATE_FORMAT_YYYY_MM_DD));
        vniprcnDatos.setEstados(estados);
        return Adaptador.adaptaListSircRCNNip(VNIPRCNFACADEINSTANCE.consultarVNIPRCNIDSYSTEMCaso3(vniprcnDatos));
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
    public static List<SircRCNNip> buscarSerialSircRCNNip(String serial, Date fechaInscripcion)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        VNIPRCNDatos vniprcnDatos = new VNIPRCNDatos(serial, getFechaFormateada(fechaInscripcion, DATE_FORMAT_YYYY_MM_DD));
        return Adaptador.adaptaListSircRCNNip(VNIPRCNFACADEINSTANCE.consultarVNIPRCNIDSYSTEMCaso7(vniprcnDatos));
    }

    /**
     *
     * @param serial
     * @param codOficina
     * @param estados
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCNNip> buscarSerialSircRCNNip(String serial, String codOficina, List<String> estados)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        VNIPRCNDatos vniprcnDatos = new VNIPRCNDatos();
        vniprcnDatos.setSerial(serial);
        vniprcnDatos.setCodOficina(codOficina);
        vniprcnDatos.setEstados(estados);
        return Adaptador.adaptaListSircRCNNip(VNIPRCNFACADEINSTANCE.consultarVNIPRCNIDSYSTEMCaso4(vniprcnDatos));
    }

    /**
     *
     * @param serial
     * @param fechaInscripcion
     * @param codiOficina
     * @return
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     * @throws java.text.ParseException
     */
    public static List<SircRCNNip> buscarSerialSircRCNNip(String serial, Date fechaInscripcion, String codiOficina)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        VNIPRCNDatos vniprcnDatos = new VNIPRCNDatos(serial, getFechaFormateada(fechaInscripcion, DATE_FORMAT_YYYY_MM_DD), codiOficina);
        return Adaptador.adaptaListSircRCNNip(VNIPRCNFACADEINSTANCE.consultarVNIPRCNIDSYSTEMCaso2(vniprcnDatos));
    }

    /**
     *
     * @param serial
     * @param fechaInscripcion
     * @param codiOficina
     * @param estados
     * @return
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     * @throws java.text.ParseException
     */
    public static List<SircRCNNip> buscarSerialSircRCNNip(String serial, Date fechaInscripcion, 
            String codiOficina, List<String> estados)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        VNIPRCNDatos vniprcnDatos = new VNIPRCNDatos(serial, getFechaFormateada(fechaInscripcion, DATE_FORMAT_YYYY_MM_DD), codiOficina);
        vniprcnDatos.setEstados(estados);
        return Adaptador.adaptaListSircRCNNip(VNIPRCNFACADEINSTANCE.consultarVNIPRCNIDSYSTEMCaso5(vniprcnDatos));
    }
    
    /**
     *
     * @param serial
     * @param fechaInscripcion
     * @param nip
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCNNip> buscarSerialyNipSircRCNNip(String serial, Date fechaInscripcion, String nip)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        VNIPRCNDatos vniprcnDatos = new VNIPRCNDatos(serial, getFechaFormateada(fechaInscripcion, DATE_FORMAT_YYYY_MM_DD));
        vniprcnDatos.setNip(nip);
        return Adaptador.adaptaListSircRCNNip(VNIPRCNFACADEINSTANCE.consultarVNIPRCNIDSYSTEMCaso18(vniprcnDatos));
    }

    /**
     *
     * @param nip
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCNNip> buscarNipSircRCNNip(String nip)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        VNIPRCNDatos vniprcnDatos = new VNIPRCNDatos(nip);
        return Adaptador.adaptaListSircRCNNip(VNIPRCNFACADEINSTANCE.consultarVNIPRCNIDSYSTEMCaso16(vniprcnDatos));
    }

    /**
     *
     * @param nip
     * @param estados
     * @return
     * @throws WebServiceInvocationException
     * @throws ParseException
     * @throws NumberFormatException
     */
    public static List<SircRCNNip> buscarNipSircRCNNip(String nip, List<String> estados)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        VNIPRCNDatos vniprcnDatos = new VNIPRCNDatos(nip);
        vniprcnDatos.setEstados(estados);
        return Adaptador.adaptaListSircRCNNip(VNIPRCNFACADEINSTANCE.consultarVNIPRCNIDSYSTEMCaso19(vniprcnDatos));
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
    public static List<SircRCNNip> buscarNAFSircRCNNip(String nombre1, String nombre2, String apellido1, String apellido2,
            Date fechaNacimiento, String sexo) throws WebServiceInvocationException, ParseException, NumberFormatException {
        VNIPRCNDatos vniprcnDatos = new VNIPRCNDatos();
        vniprcnDatos.setNombre1(nombre1);
        vniprcnDatos.setNombre2(nombre2);
        vniprcnDatos.setApellido1(apellido1);
        vniprcnDatos.setApellido2(apellido2);
        vniprcnDatos.setFechaNacimiento(getFechaFormateada(fechaNacimiento, DATE_FORMAT_YYYY_MM_DD));
        vniprcnDatos.setGenero(sexo);
        return Adaptador.adaptaListSircRCNNip(VNIPRCNFACADEINSTANCE.consultarVNIPRCNIDSYSTEMCaso20(vniprcnDatos));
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
    public static List<SircRCNNip> buscarNAFSircRCNNip(String codOficina, String nombre1, String nombre2, String apellido1,
            String apellido2, Date fechaNacimiento, String sexo, List<String> estados)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        VNIPRCNDatos vniprcnDatos = new VNIPRCNDatos();
        vniprcnDatos.setCodOficina(codOficina);
        vniprcnDatos.setNombre1(nombre1);
        vniprcnDatos.setNombre2(nombre2);
        vniprcnDatos.setApellido1(apellido1);
        vniprcnDatos.setApellido2(apellido2);
        vniprcnDatos.setFechaNacimiento(getFechaFormateada(fechaNacimiento, DATE_FORMAT_YYYY_MM_DD));
        vniprcnDatos.setGenero(sexo);
        vniprcnDatos.setEstados(estados);
        return Adaptador.adaptaListSircRCNNip(VNIPRCNFACADEINSTANCE.consultarVNIPRCNIDSYSTEMCaso22(vniprcnDatos));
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
    public static List<SircRCNNip> buscarNAFSircRCNNip(String nombre1, String nombre2, String apellido1, String apellido2,
            Date fechaNacimiento, String sexo, List<String> estados)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        VNIPRCNDatos vniprcnDatos = new VNIPRCNDatos();
        vniprcnDatos.setNombre1(nombre1);
        vniprcnDatos.setNombre2(nombre2);
        vniprcnDatos.setApellido1(apellido1);
        vniprcnDatos.setApellido2(apellido2);
        vniprcnDatos.setFechaNacimiento(getFechaFormateada(fechaNacimiento, DATE_FORMAT_YYYY_MM_DD));
        vniprcnDatos.setGenero(sexo);
        vniprcnDatos.setEstados(estados);
        return Adaptador.adaptaListSircRCNNip(VNIPRCNFACADEINSTANCE.consultarVNIPRCNIDSYSTEMCaso21(vniprcnDatos));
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
    public static List<SircRCNNip> buscarNAFSircRCNNip(String codOficina, String nombre1, String nombre2, String apellido1,
            String apellido2, Date fechaNacimiento, String sexo)
            throws WebServiceInvocationException, ParseException, NumberFormatException {
        VNIPRCNDatos vniprcnDatos = new VNIPRCNDatos();
        vniprcnDatos.setCodOficina(codOficina);
        vniprcnDatos.setNombre1(nombre1);
        vniprcnDatos.setNombre2(nombre2);
        vniprcnDatos.setApellido1(apellido1);
        vniprcnDatos.setApellido2(apellido2);
        vniprcnDatos.setFechaNacimiento(getFechaFormateada(fechaNacimiento, DATE_FORMAT_YYYY_MM_DD));
        vniprcnDatos.setGenero(sexo);
        return Adaptador.adaptaListSircRCNNip(VNIPRCNFACADEINSTANCE.consultarVNIPRCNIDSYSTEMCaso12(vniprcnDatos));
    }

}
