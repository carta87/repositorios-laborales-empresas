/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.tools.security;

import co.gov.rnec.srcw.utilities.DateOperations;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.http.*;

/**
 * Clase que se encarga de guardar un registro de los módulos, submódulos e ítems visitados por el usuario
 * dentro del sistema ANI y guarda un registro de inicio de sesión del usuario al sistema ANI.
 * 
 * <p>Modificacion</p>
 * <ul>
 * <li>Se eliminaron los metodos {@code rsValidaPermisoMenu} y {@code rsVectorOperacion}</li>
 * </ul>
 * <p>Jose Polo - 24/10/2018</p>
 * 
 * @author user
 */
public class AuditoriaANI {
    
    /**
     * Método constructor de la clase AuditoriaANI
     */
    public AuditoriaANI() {
    }
    
    /**
     * <p>
     * Método encargado de cerrar la sesión cuando el usuario sale del sistema Ani , removiendo los
     * elementos que este contiene sobre la sesión , como lo son el identificador del usuario, el nombre del usuario,
     * el apellido del usuario, nombre completo del usuario , identificación, cargo y otros datos más.
     * <p>
     * Es utilizado en <i>logout.jsp</i>
     * @param objHttpSession Variable tipo Session la cual captura los datos que el usuario ingresa sobre la sesión activa.
     * @throws java.lang.Exception
     */
    public static void logoutSession(HttpSession objHttpSession) throws Exception {
        try {
            if (objHttpSession.getAttribute("idusuario") != null) {
                objHttpSession.removeAttribute("idusuario");
            }
            
            if (objHttpSession.getAttribute("nombre") != null) {
                objHttpSession.removeAttribute("nombre");
            }
            
            if (objHttpSession.getAttribute("apellido") != null) {
                objHttpSession.removeAttribute("apellido");
            }
            
            if (objHttpSession.getAttribute("nombrecompleto") != null) {
                objHttpSession.removeAttribute("nombrecompleto");
            }
            
            if (objHttpSession.getAttribute("identificacion") != null) {
                objHttpSession.removeAttribute("identificacion");
            }
            
            if (objHttpSession.getAttribute("login") != null) {
                objHttpSession.removeAttribute("login");
            }
            
            if (objHttpSession.getAttribute("cargo") != null) {
                objHttpSession.removeAttribute("cargo");
            }
            
            if (objHttpSession.getAttribute("idgrupo") != null) {
                objHttpSession.removeAttribute("idgrupo");
            }
            
            if (objHttpSession.getAttribute("grupo") != null) {
                objHttpSession.removeAttribute("grupo");
            }
            
            if (objHttpSession.getAttribute("fechacreacion") != null) {
                objHttpSession.removeAttribute("fechacreacion");
            }
            
            if (objHttpSession.getAttribute("idestado") != null) {
                objHttpSession.removeAttribute("idestado");
            }
            
            if (objHttpSession.getAttribute("fechainicio") != null) {
                objHttpSession.removeAttribute("fechainicio");
            }
            
            if (objHttpSession.getAttribute("fechaexpira") != null) {
                objHttpSession.removeAttribute("fechaexpira");
            }
            
            if (objHttpSession.getAttribute("cambiaclave") != null) {
                objHttpSession.removeAttribute("cambiaclave");
            }
            
            if (objHttpSession.getAttribute("iniciales") != null) {
                objHttpSession.removeAttribute("iniciales");
            }
            
            if (objHttpSession.getAttribute("NombreCordinador") != null) {
                objHttpSession.removeAttribute("NombreCordinador");
            }
            
            if (objHttpSession.getAttribute("CargoCordinador") != null) {
                objHttpSession.removeAttribute("CargoCordinador");
            }
            
            if (objHttpSession.getAttribute("IdConvenio") != null) {
                objHttpSession.removeAttribute("IdConvenio");
            }
            
            if (objHttpSession.getAttribute("hoicodigo") != null) {
                objHttpSession.removeAttribute("hoicodigo");
            }
            
            if (objHttpSession.getAttribute("sessionid") != null) {
                objHttpSession.removeAttribute("sessionid");
            }
            
            if (objHttpSession.getAttribute("validado") != null) {
                objHttpSession.removeAttribute("validado");
            }
            
            if (objHttpSession.getAttribute("idMaxVisita") != null) {
                 objHttpSession.removeAttribute("idMaxVisita");
            }
            
            objHttpSession.invalidate();
       } catch (Exception e) {
            Logger.getLogger(AuditoriaANI.class.getName()).log(Level.SEVERE, 
                    DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS)
                    + " - logoutSession - Error al cerrar sesión", e);
            
            throw new Exception("Error al cerrar sesión: " + e.getMessage());
        }
    }
    
    /**
     * <p>Método que invalida la sesión en caso de que los parámetros necesarios para la sesión sean nulos esto quiere decir que
     * si el iditem es null, significa que el usuario no esta logueado y trata de ingresar a la aplicación sin ingresar los datos adecuados e
     * invalida la session.</p>
     * 
     * @param objHttpSession Variable de tipo session que captura los datos que el usuario ingrese sobre la sesión activa.
     * @param sIdItem Variable que contiene el identificador del Ítem al cual se quiere ingresar.
     * @return <i>validado</i> Variable tipo booleana que informa si los parámetros necesarios son validos o no.
     */
    public static boolean expiredSession(HttpSession objHttpSession, String sIdItem){
        boolean valido = false;
        
        try {
            if (objHttpSession.getAttribute("idusuario") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("nombre") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("apellido") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("nombrecompleto") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("identificacion") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("login") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("cargo") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("idgrupo") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("grupo") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("fechacreacion") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("idestado") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("fechainicio") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("fechaexpira") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("cambiaclave") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("iniciales") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("sessionid") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("validado") != null) {
                valido = true;
            }
            
            if (sIdItem != null) {
                objHttpSession.setAttribute("item", sIdItem);
            }
            
            
        } catch (Exception e) {
            Logger.getLogger(AuditoriaANI.class.getName()).log(Level.SEVERE, 
                    DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS)
                    + " - expiredSession - Error de expiración de sesión", e);
            valido = false;
        }
        
        return valido;
    }

   /**
     * <p>
     * Método para expirar la sesión y permite validar si la sesión o el módulo, submódulo e ítem
     * son validos para el acceso del usuario según sus permisos y recibe estos tres parámetros para guardar el registro en detalle visita.
     * </p>
     * <p><b>Autor: </b> Dember Benavides - ingeniero.benavides.da@gmail.com</p>
     * @param objHttpSession Variable de tipo session que captura los datos que el usuario ingrese sobre la sesión activa.
     * @param sIdModulo Variable que contiene el identificador del módulo al que el usuario ingreso.
     * @param sIdSubmodulo Variable que contiene el identificador del submódulo al que el usuario ingreso.
     * @param sIdItem Variable que contiene el identificador del ítem al que el usuario ingreso.
     * @return <i>valido</i> Variable tipo booleana que informa si  los parámetros necesarios son validos o no.
     * @throws java.lang.Exception
     */
    public static boolean expiredSession(HttpSession objHttpSession, String sIdModulo, String sIdSubmodulo, String sIdItem) throws Exception {
        boolean valido = false;
        
        try {
            if (objHttpSession.getAttribute("idusuario") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("nombre") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("apellido") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("nombrecompleto") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("identificacion") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("login") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("cargo") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("idgrupo") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("grupo") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("fechacreacion") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("idestado") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("fechainicio") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("fechaexpira") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("cambiaclave") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("iniciales") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("sessionid") != null) {
                valido = true;
            }
            
            if (objHttpSession.getAttribute("validado") != null) {
                valido = true;
            }
            
            if (sIdModulo != null) {
                objHttpSession.setAttribute("modulo", sIdModulo);
            }
            
            if (sIdSubmodulo != null) {
                objHttpSession.setAttribute("submodulo", sIdSubmodulo);
            }
            
            if (sIdItem != null) {
                objHttpSession.setAttribute("item", sIdItem);
            }
            
                        
            return valido;
        } catch (Exception e) {
            Logger.getLogger(AuditoriaANI.class.getName()).log(Level.SEVERE, 
                    DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS)
                    + " - expiredSession - Error de expiración de sesión", e);
            
            throw new Exception("ErrorError de expiración de sesión: " + e.getMessage());
        }
    }
    
       
    /**
     * <p>
     * Método encargado de validar el inicio de sesión de un usuario dentro del Sistema Ani.
     * Si el usuario es validado exitosamente se retorna true , si sucede lo contrario se retorna
     * false.
     * </p>
     * <p>Es utilizado en <i>cambiaclavepv.jsp</i> , <i>main.jsp</i> y <i>signin.jsp</i>.</p>
     * @param objHttpSession Variable tipo Session que captura los datos que el usuario ingrese sobre la sesión activa.
     * @return <i>valido</i> Variable tipo booleana que informa si el usuario ingreso correctamente o no.
     * @throws java.lang.Exception
     */
    public static boolean iniciadoSession(HttpSession objHttpSession) throws Exception {
        boolean valido = false;
        
        try {
            if ((objHttpSession.getAttribute("iniciado") == null)||(objHttpSession.getAttribute("iniciado").equals("OK"))) {
                valido = true;
            }
            
            return valido;
        } catch (Exception e) {
            Logger.getLogger(AuditoriaANI.class.getName()).log(Level.SEVERE, 
                    DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS)
                    + " - iniciadoSession - Error al iniciar sesión", e);
            throw new Exception("Error al iniciar sesión: " + e.getMessage());
        }
    }
    
    /**
     * <p>
     * Método que verifica si en el vector (VectorOperacion) en sesión se encuentra el código del ítem consultado.
     * con el fin de indicar si tiene permisos de modificación sobre este y así mostrar los botones u opciones
     * de inserción y modificación respectivos al usuario.
     * </p>
     * <p><b>Autor: </b> Dember Benavides - ingeniero.benavides.da@gmail.com</p>
     * 
     * @param objHttpSession Variable de tipo sesión que captura los datos que el usuario ingrese sobre la sesión activa.
     * @param sItem Variable que contiene el Ítem que el usuario está consultando.
     * @return <i>result</i> Variable tipo booleana que informa si el Ítem consultando se encuentra en el vector.
     * @throws java.lang.Exception
     */
    public static boolean verificarOperacion(HttpSession objHttpSession, String sItem) throws Exception {
        boolean result = false;
        List<Integer> vec = (List<Integer>) objHttpSession.getAttribute("vectorOperacion");
        
        for (int contador = 0; contador < vec.size(); contador++) {
            if (vec.get(contador).toString().equals(sItem)) {
                result = true;
            }
        }
        
        return result;
    }
}
