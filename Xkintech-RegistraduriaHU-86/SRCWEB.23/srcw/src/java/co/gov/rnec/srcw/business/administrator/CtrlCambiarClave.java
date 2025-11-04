/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.administrator;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.SgrCatalogoDao;
import co.gov.rnec.srcw.dataaccess.dao.SgrUsuarioDao;
import co.gov.rnec.srcw.model.sgr.BanderaEnum;
import co.gov.rnec.srcw.model.sgr.SgrCatalogo;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 
 * Clase encargada de administrar el cambio de clave de un usuario en el
 * sistema.
 *
 * <p>
 * Fecha Creación: 28/11/2013.</p>
 *
 * <p>Modificacion</p>
 * <ul>
 * <li>Se añade la propiedad {@link #PARAMETROS_BUNDLE PARAMETROS}</li>
 * <li>Se añade la constante {@link #CAMBIO_CLAVE CAMBIO_CLAVE}</li>
 * </ul>
 * <p>Jose Polo - 17/10/2018</p>
 * 
 * @author Leonardo Reyes D.
 */
@ManagedBean
@ViewScoped
public class CtrlCambiarClave extends AbstractCtrl implements Serializable {

    private static final long serialVersionUID = 1004L;

    /**
     * Objeto ResourceBundle usado para obtener el valor de los parametros desde el
     * archivo de propiedades {@code co.gov.rnec.srcw.config.SrcwConfig}
     */
    private static final ResourceBundle PARAMETROS_BUNDLE = ResourceBundle.getBundle("co.gov.rnec.srcw.config.SrcwConfig");
    /**
     * Constante que indica que el tipo de cambio realizado es cambio de clave.
     */
    private static final String CAMBIO_CLAVE = PARAMETROS_BUNDLE.getString("CAMBIO_CLAVE");

    /**
     * Contraseña actual del usuario.
     */
    private String claveActual;

    /**
     * Nueva contraseña del usuario.
     */
    private String nuevaClave;

    /**
     * Nombre de usuario que realiza el proceso de impresión.
     */
    private SgrUsuario usuario;

    /**
     * <p>
     * Retorna la clave actual ingresada.</p>
     *
     * @return Una cadena vacía.
     */
    public String getClaveActual() {
        return "";
    }

    /**
     * <p>
     * Establece la clave actual ingresada por el usuario.</p>
     *
     * @param claveActual texto ingresado por el usuario.
     */
    public void setClaveActual(String claveActual) {
        this.claveActual = claveActual;
    }

    /**
     * <p>
     * Retorna la nueva clave ingresada.</p>
     *
     * @return Una cadena vacía.
     */
    public String getNuevaClave() {
        return "";
    }

    /**
     * <p>
     * Establece la nueva clave ingresada por el usuario.</p>
     *
     * @param nuevaClave texto ingresado por el usuario.
     */
    public void setNuevaClave(String nuevaClave) {
        this.nuevaClave = nuevaClave;
    }

    /**
     * 
     * Inicializa los atributos del control necesarios para la generación del
     * formulario de impresión.
     * 
     * <p>Modificacion</p>
     * <p>Se modifica la forma en la que se consulta la informacion del usuario.</p>
     * <p>Jose Polo - 17/10/2018</p>
     */
    @PostConstruct
    private void buildCtrl() {
        usuario = (SgrUsuario)super.getFromSession("usuario");
    }

    /**
     * 
     * Realiza el proceso de cambiar la clave de un usuario.
     * 
     * <p>Modificacion</p>
     * <ul>
     * <li>Se utiliza bcrypt para realizar el hash de la contraseña</li>
     * <li>Se modifica el valor de la bandera cambioClave cuando se realiza el
     * cambio de clave y la bandera es true.</li>
     * <li>El cambio de contraseña ahora se realiza a traves de la clase SgrUsuarioDao</li>
     * </ul>
     * <p>Jose Polo - 17/10/2018</p>
     */
    public void cambiarClave() {
        char cambioClave = usuario.getCambioClave();
        if (!this.nuevaClave.matches(PropertyGetter.getConfigProperty("PATTERN_PASSWORD"))) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "cc.error.val.patron",
                    FacesMessage.SEVERITY_ERROR);
        } else {            

            if (this.usuario == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "usuario.error.existe",
                        FacesMessage.SEVERITY_ERROR);
            } else {
                BCryptPasswordEncoder bcryptEncoder = new BCryptPasswordEncoder();
                if (bcryptEncoder.matches(nuevaClave, usuario.getPassword())) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "cc.error.val.clave.igual",
                            FacesMessage.SEVERITY_ERROR);

                    return;
                }

                if (!bcryptEncoder.matches(claveActual, usuario.getPassword())) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "cc.error.val.clave.anterior.invalida",
                            FacesMessage.SEVERITY_ERROR);
                } else {
                    try {
                        this.usuario.setPassword(bcryptEncoder.encode(this.nuevaClave));
                        SgrUsuarioDao usuarioDao = new SgrUsuarioDao();
                        SgrCatalogoDao catalogoDao = new SgrCatalogoDao();
                        SgrCatalogo tipoCambio = catalogoDao.buscarPorCodigo(CAMBIO_CLAVE);
                        if (usuarioDao.cambiarClave(usuario, usuario.getId(), tipoCambio)) {
                            FacesContext.getCurrentInstance()
                                    .getExternalContext().getSessionMap().put("cambiaclave", false);
                            usuario.setCambioClave(BanderaEnum.INACTIVO.getValue());
                            FacesContext.getCurrentInstance()
                                    .getExternalContext().getSessionMap().put("usuario", usuario);
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "cc.actualizacion.exitosa",
                                    FacesMessage.SEVERITY_INFO);
                        } else {
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "cc.error.actualizacion",
                                    FacesMessage.SEVERITY_ERROR);
                        }
                    } catch (Exception ex) {
                        Logger.getLogger(CtrlCambiarClave.class.getName()).log(Level.SEVERE, "cambiarClave", ex);
                        usuario.setPassword(bcryptEncoder.encode(this.claveActual));
                        FacesContext.getCurrentInstance()
                                    .getExternalContext().getSessionMap().put("cambiaclave", cambioClave == BanderaEnum.ACTIVO.getValue());
                        usuario.setCambioClave(cambioClave);
                            FacesContext.getCurrentInstance()
                                    .getExternalContext().getSessionMap().put("usuario", usuario);
                        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                "cc.error.actualizacion.param",
                                FacesMessage.SEVERITY_ERROR,
                                ex.getMessage());
                    }
                }
            }
        }
    }
}
