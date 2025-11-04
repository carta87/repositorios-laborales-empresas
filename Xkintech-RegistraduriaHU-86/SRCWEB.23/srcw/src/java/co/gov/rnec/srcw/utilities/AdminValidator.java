/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.utilities;

import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import java.util.Locale;
import java.util.ResourceBundle;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpSession;

/**
 * Clase que permite identificar que tipo de usuario es:
 * 
 * <p>Administrador de nivel central, es decir ser usuario de la registraduría 
 * o Administrador Oficina.</p>
 * 
 * <p>Modificacion</p>
 * <ul>
 * <li>Se cambia el tipo de objeto del atributo {@link #usuario usuario} a {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}</li>
 * <li>Se cambia el tipo de los atributos {@link #ADMINISTRADOR_CENTRAL ADMINISTRADOR_CENTRAL} y 
 * {@link #ADMINISTRADOR_OFICINA ADMINISTRADOR_OFICINA} de int a String</li>
 * </ul>
 * <p>Jose Polo 25/10/2018</p>
 * 
 * @author Cristian Camilo Chaparro Africano. 
 */
public class AdminValidator 
{
    /**
     * Usuario actual en el sistema al cual se le va evaluar 
     * que tipo de administrador es. 
     */
    private SgrUsuario usuario;
    
    /**
     * Valor que identifica que es un administrador central de registraduría. 
     * El valor es cargado desde la configuración.
     */
    public static String ADMINISTRADOR_CENTRAL;
    
    /**
     * Valor que identifica que es un administrador de oficina, el valor 
     * es cargado desde la configuración.
     */
    public static String ADMINISTRADOR_OFICINA;
   
    /**
     * Constructor que se encarga de cargar los datos del usuario para 
     * evaluar que tipo de administrador es el usuario.
     */
    public AdminValidator()
    {
      this.cargarConfiguracion();
      this.usuario =  this.getUserFromSession();
    }
    
    /**
     * Carga los mensajes de configuración del sistema.
     */
    private void cargarConfiguracion(){
        Locale currentLocale = new Locale("ES");
        ResourceBundle configuracion =
                ResourceBundle.getBundle("co.gov.rnec.srcw.config.SrcwConfig",
                        currentLocale);
        String administradorCentral = 
                configuracion.getString("administrador.central");
               administradorCentral = administradorCentral.replace( " ", "" );
        String administradorOficina = 
                configuracion.getString("administrador.oficina");
        administradorOficina =  administradorOficina.replace(" ","");
        ADMINISTRADOR_CENTRAL = administradorCentral; 
        ADMINISTRADOR_OFICINA = administradorOficina; 
        
    }
    /**
     * Obtiene la información de usuario actual en el sistema.
     * 
     * <p>Modificacion</p>
     * 
     * <ul>
     * <li>Se elimina la consulta del usuario en la base de datos ya que la 
     * informacion del mismo se encuentra en la sesion.</li>
     * </ul>
     * 
     * <p>Jose Polo - 25/10/2018</p>
     * 
     * @return Usuario en el sistema. 
     */
    private SgrUsuario getUserFromSession(){
        return (SgrUsuario)FacesContext.getCurrentInstance().
                getExternalContext().getSessionMap().get("usuario");  
    }
    /**
     * Método que indíca que el usuario es una administrador central, sí es así
     * entonces retorna verdadero, en caso contrario retorna falso.
     * 
     * <p>Modificacion</p>
     * 
     * <ul>
     * <li>Ahora se valida el perfil asociado rol y no el grupo</li>
     * </ul>
     * 
     * <p>Jose Polo - 25/10/2018</p>
     * 
     * @return Estado booleano que indica si es o no administrador central. 
     */
    public boolean isAdministradorCentral(){
        String item = FacesContext.getCurrentInstance().getExternalContext()
                .getRequestParameterMap().get("item");
        return Utilidades.getPerfil(this.usuario, item).equals(ADMINISTRADOR_CENTRAL);
    }
     /**
     * Método que indíca que el usuario es una administrador de oficina, sí es así
     * entonces retorna verdadero, en caso contrario retorna falso.
     * 
     * <p>Modificacion</p>
     * 
     * <ul>
     * <li>Ahora se valida el perfil asociado rol y no el grupo</li>
     * </ul>
     * 
     * <p>Jose Polo - 25/10/2018</p>
     * 
     * @return Estado booleano que indica si es o no administrador central. 
     */
    public boolean isAdministradorOficina(){
        String item = FacesContext.getCurrentInstance().getExternalContext()
                .getRequestParameterMap().get("item");
        return Utilidades.getPerfil(this.usuario, item).equals(ADMINISTRADOR_OFICINA);  
    }

    /**
     * Obtiene la información referente  al usuario
     * @return {@link #usuario}
     */
    public SgrUsuario getUsuario() {
        return usuario;
    }

    /**
     * Establece el usuario para realizar la validación  en el sistema. 
     * @param usuario Usuario para realizar la verificación.
     */
    public void setUsuario(SgrUsuario usuario) {
        this.usuario = usuario;
    }
    
}
