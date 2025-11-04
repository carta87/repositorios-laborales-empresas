/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.ws;

import co.gov.rnec.srcw.business.administrator.BUsuario;
import co.gov.rnec.srcw.model.Ani;
import javax.annotation.Resource;
import javax.jws.WebService;
import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.servlet.ServletContext;
import javax.xml.ws.WebServiceContext;
import javax.xml.ws.handler.MessageContext;

/**
 *
 * @author luis.murcia
 */
@WebService(serviceName = "ServicioWeb")
public class ServicioWeb {
 @Resource
    private WebServiceContext context;
    /**
     * This is a sample web service operation
     */
    @WebMethod(operationName = "hello")
    public String hello(@WebParam(name = "name") String txt) {
        return "Hello " + txt + " !";
    }
    /**
     * Recibir los datos de acceso de los clientes del web service
     *
     * @param usuario Nombre de usuario
     * @param clave Contraseña
     *
     * @return Datos de la conexión
     *
     */
    @WebMethod(operationName = "login")
    public String login(@WebParam(name = "usuario") String usuario, @WebParam(name = "clave") String clave) {
        BUsuario validarUsuario = new BUsuario();
        if (validarUsuario.validaUsuarioClaveWs(usuario, clave)) {
            return "1|" + validarUsuario.getMensajeResultado();
        } else {
            return "0|" + validarUsuario.getMensajeResultado();
        }
    }

    /**
     * Buscar documento en Ani
     *
     * @param nomDoc Número dedocumento a buscar
     */
    @WebMethod(operationName = "buscarAni")
    public String buscarAni(@WebParam(name = "nomDoc") String nomDoc) {
        ServicioWebProceso proceso = new ServicioWebProceso();
        Ani ani = proceso.buscarDocumentoAni(nomDoc);
        if (ani != null) {
            if (ani.getANINombre2() == null ) {
                ani.setANINombre2("");
            }
            if (ani.getANIApellido2() == null ) {
                ani.setANIApellido2(""); 
            }
            return "1|" + ani.getANINombre1() + "|" + ani.getANINombre2() + "|" + ani.getANIApellido1() + "|" + ani.getANIApellido2();
        } else {
            return "0";
        }
    }

    /**
     * Recibe la petición del servicio web para guardar la firma del responsable
     * de la oficina
     *
     * <p>Modificaciones:</p>
     * <ul>
     *     <li>se agrega parámetro usuario en la recepción del soap. Cesar Cañas - 2019-12-20</li>
     * </ul>
     * @param oficina Código de la oficina
     * @param numDoc cédula del funcionario
     * @param cargo Tipo de cargo
     * @param firma Imagen de la firma
     * @param huella Imagen de la huella
     * @param usuario Usuario de la app que realiza la invocación al método
     * @return Resultado de la operación
     *
     * Leonardo Herrera Rojas 01-08-2017
     */
    @WebMethod(operationName = "guardarFirmaFuncionario")
    public String guardarFirmaFuncionario(@WebParam(name = "oficina") String oficina, @WebParam(name = "numDoc") String numDoc, @WebParam(name = "cargo") String cargo, @WebParam(name = "firma") byte[] firma, @WebParam(name = "huella") byte[] huella, @WebParam(name = "usuario") String usuario) {
        ServicioWebProceso proceso = new ServicioWebProceso();
        if (proceso.guardarFirmaFuncionario(oficina, numDoc, cargo, firma, huella, usuario)) {
            return "1|Información almacenada correctamente";
        } else {
            return "0|" + proceso.getMensaje();
        }
    }

    /**
     * Recibir la petición de consulta de registros civiles disponibles para
     * añadir imágenes de firmas
     *
     * @param oficina Oficina de consulta
     * @param tipoRcx tipo de registro
     * @param fechaInscripcion Fecha de inscripción
     * @return Lista de registros civiles
     *
     * Leonardo Herrera Rojas - 01-08-2017
     */
    @WebMethod(operationName = "consultaRcxImagen")
    public String consultaRcxImagen(@WebParam(name = "oficina") String oficina, @WebParam(name = "tipoRcx") String tipoRcx, @WebParam(name = "fechaInscripcion") String fechaInscripcion) {
        ServicioWebProceso proceso = new ServicioWebProceso();
        if (proceso.consultaRcxImagen(oficina, tipoRcx, fechaInscripcion)) {
            return "1|" + proceso.getMensaje();
        } else {
            return "0|" + proceso.getMensaje();
        }
    }

    /**
     * Recibir la petición de consulta de la información de los implicados en un
     * registro civil
     *
     * @param tipoRcx Tipo de registro
     * @param idRcx ID del registro
     *
     * @return Información de los implicados
     *
     * Leonardo Herrera Rojas - 01-08-2017
     */
    @WebMethod(operationName = "cunsultarImplicadosRcx")
    public String cunsultarImplicadosRcx(@WebParam(name = "tipoRcx") String tipoRcx, @WebParam(name = "idRcx") String idRcx) {
        ServicioWebProceso proceso = new ServicioWebProceso();
        if (proceso.cunsultarImplicadosRcx(tipoRcx, idRcx)) {
            return "1|" + proceso.getMensaje();
        } else {
            return "0|" + proceso.getMensaje();
        }
    }

    /**
     * Recibir la petición de almacenar las imágenes de in implicado en el
     * registro
     *
     * @param tipoRcx Tipo de registro
     * @param idRcx ID del registro
     * @param implicado Clase de implicado
     * @param claseDoc Clase de documento de identidad
     * @param numDoc Número de documento
     * @param nombre1 Primer nombre
     * @param nombre2 Segundo Nombre
     * @param Apellido1 Primer apellido
     * @param Apellido2 Segundo apellido
     * @param firma imagen de firma
     * @param difFirma dificultad de firma
     * @param HuellaDer Huella derecha
     * @param difHuellaDer Dificultad huella
     * @param dedoDer Tipo de dedo en la mano derecha
     * @param HuellaIzq Huella izquierda
     * @param difHuellaIzq Dificultad huella
     * @param dedoIzq tipo de dedo en la mano izquierda
     * @param HuellaPlan Huella plantar
     * @param difHuellaPlan Dificultad huella
     * @param domicilio dirección de firma a ruego
     * @param usuario Ussuario
     * @param oficina Oficina
     * @return Resultado de la operación
     *
     * Leonardo Herrera Rojas - 01-08-2017
     *
     */
    @WebMethod(operationName = "guardarFirmaHuellaImplicado")
    public String guardarFirmaHuellaImplicado(@WebParam(name = "tipoRcx") String tipoRcx, 
            @WebParam(name = "idRcx") String idRcx, 
            @WebParam(name = "implicado") String implicado, 
            @WebParam(name = "claseDoc") String claseDoc, 
            @WebParam(name = "numDoc") String numDoc, 
            @WebParam(name = "nombre1") String nombre1, 
            @WebParam(name = "nombre2") String nombre2, 
            @WebParam(name = "Apellido1") String Apellido1, 
            @WebParam(name = "Apellido2") String Apellido2, 
            @WebParam(name = "firma") byte[] firma, 
            @WebParam(name = "difFirma") String difFirma, 
            @WebParam(name = "HuellaDer") byte[] HuellaDer, 
            @WebParam(name = "difHuellaDer") String difHuellaDer, 
            @WebParam(name = "dedoDer") String dedoDer, 
            @WebParam(name = "HuellaIzq") byte[] HuellaIzq, 
            @WebParam(name = "difHuellaIzq") String difHuellaIzq, 
            @WebParam(name = "dedoIzq") String dedoIzq,
            @WebParam(name = "HuellaPlan") byte[] HuellaPlan, 
            @WebParam(name = "difHuellaPlan") String difHuellaPlan, 
            @WebParam(name = "domicilio") String domicilio, 
            @WebParam(name = "usuario") String usuario, 
            @WebParam(name = "oficina") String oficina) {
        ServicioWebProceso proceso = new ServicioWebProceso();
        if (proceso.guardarFirmaHuellaImplicado(tipoRcx, idRcx, implicado, claseDoc, numDoc, nombre1, nombre2, Apellido1, Apellido2, firma, difFirma, HuellaDer, difHuellaDer, dedoDer, HuellaIzq, difHuellaIzq, dedoIzq, HuellaPlan, difHuellaPlan, domicilio, usuario, oficina)) {
            return "1|" + proceso.getMensaje();
        } else {
            return "0|" + proceso.getMensaje();
        }
    }

    /**
     * Recibir la petición de almacenar el documento antecedente asociado al
     * registro
     *
     * @param tipoRcx Tipo de registro
     * @param idRcx ID del registro
     * @param oficina Oficina
     * @param tipoDoc Tipo documento antecedente
     * @param documento Imagen
     * @return Resuktado de la operación
     *
     * Leonardo Herrera Rojas - 01-08-2017
     */
    @WebMethod(operationName = "guardarDocAntecedente")
    public String guardarDocAntecedente(@WebParam(name = "tipoRcx") String tipoRcx, @WebParam(name = "idRcx") String idRcx, @WebParam(name = "oficina") String oficina, @WebParam(name = "tipoDoc") String tipoDoc, @WebParam(name = "documento") byte[] documento, @WebParam(name = "userLogin") String userLogin) {
        ServicioWebProceso proceso = new ServicioWebProceso();
        if (proceso.guardarDocAntecedente(tipoRcx, idRcx, oficina, tipoDoc, documento, userLogin)) {
            return "1|" + proceso.getMensaje();
        } else {
            return "0|" + proceso.getMensaje();
        }
    }

    /**
     * Recibir la petición de consulta de registros civiles disponibles para
     * añadir imágenes de firmas
     *
     * @param oficina Oficina de consulta
     * @param tipoRcx tipo de registro
     * @param fechaInscripcion Fecha de inscripción
     * @return Lista de registros civiles
     *
     * Leonardo Herrera Rojas - 01-08-2017
     */
    @WebMethod(operationName = "consultaRcxFirma")
    public String consultaRcxFirma(@WebParam(name = "oficina") String oficina, @WebParam(name = "tipoRcx") String tipoRcx, @WebParam(name = "fechaInscripcion") String fechaInscripcion) {
        ServicioWebProceso proceso = new ServicioWebProceso();
        if (proceso.consultaRcxFirma(oficina, tipoRcx, fechaInscripcion)) {
            return "1|" + proceso.getMensaje();
        } else {
            return "0|" + proceso.getMensaje();
        }
    }

    /**
     * Recibir la petición de descarga de PDF de registro para firma digital
     *
     * @param idRcx ID del regsitro
     * @param tipoRcx Tipo de registro
     * @return PDF para firma
     *
     * Leonardo Herrera Rojas - 01-08-2017
     */
    @WebMethod(operationName = "consultarPdf")
    public byte[] consultarPdf(@WebParam(name = "idRcx") String idRcx, @WebParam(name = "tipoRcx") String tipoRcx) {
        ServicioWebProceso proceso = new ServicioWebProceso();
        return proceso.consultarPdf(idRcx, tipoRcx);
    }

    /**
     * recibir la petición almacenar en el servidor el registro firmado
     * digitalmente
     *
     * @param pdfFirmado Archivo PDF
     * @param tipoRcx tipo de registro
     * @param idRcx ID del registro
     * @return Resultado del proceso
     *
     * Leonardo Herrera Rojas - 01-08-2017
     */
    @WebMethod(operationName = "guardarPdfFirmado")
    public String guardarPdfFirmado(@WebParam(name = "pdfFirmado") byte[] pdfFirmado, @WebParam(name = "tipoRcx") String tipoRcx, @WebParam(name = "idRcx") String idRcx) {
        ServletContext servletContext = (ServletContext) context.getMessageContext().get(MessageContext.SERVLET_CONTEXT);
        String profile = servletContext.getRealPath("/resources/icc/sRGB_IEC61966-2-1_black_scaled.icc");
        ServicioWebProceso proceso = new ServicioWebProceso();
        if (proceso.guardarPdfFirmado(pdfFirmado, profile, tipoRcx, idRcx)) {
            return "1|" + proceso.getMensaje();
        } else {
            return "0|" + proceso.getMensaje();
        }
    }

}
