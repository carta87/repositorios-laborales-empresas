/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.certificados;

import co.gov.rnec.srcw.business.imagen.InconsistenciaImagen;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.OficinaCertificacion;
import co.gov.rnec.srcw.model.ani.UsuarioEntidad;
import co.gov.rnec.srcw.model.ani.Usuario;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.faces.application.FacesMessage;
import javax.persistence.EntityManager;

/**
 * <p>
 * Clase control usada para las funciones de autorizar usuario en certificados
 * .</p>
 *
 * <p>
 * Fecha Creación: 22/10/2013.</p>
 * 
 * @author Leonardo Herrera Rojas
 * @deprecated
 */
@ManagedBean
@ViewScoped
public class AutorizarUsuarios extends AbstractCtrl implements Serializable {

    //Variable para definir el estado del proceso
    private String proceso;
    //variables de control
    //Determina si el usuario es administrador o no
    private boolean usuarioAdmin;
    //lista de oficinas a las que tienen acceso los usuarios de SIRC
    private List<Oficina> oficinaLista;
    //Ofifina seleccionada en el proceso
    private Oficina oficinaSelecionada;
    //Usuarios de la oficina seleccionada
    private List<Usuario> usuarioLista;
    //Usuarios que se van a actualizar
    private List<Usuario> usuarioSeleccionado;
    //Usuario que se esta actualizando
    private Usuario usuarioActual;
    //Oficinas disponibles para el usuario para el 
    private List<Oficina> oficinasDisponibles;
    //Oficinas para las que el usuario actual puede emitir certificados
    private List<Oficina> oficinasUsuario;
    //Oficinas no encontradas
    private String oficinaDesconocida;
    private List<Oficina> oficinasGuardadas;
    private List<Oficina> oficinasFiltradas;

    /**
     * PostConstructor del Controlador en el cual se inicializan los atributos
     * necesarios para que el controlador funcione correctamente.
     */
    @PostConstruct
    public void init() {

        this.oficinasGuardadas = new ArrayList<Oficina>();
        //this.oficinasFiltradas = new ArrayList<Oficina>();
        //Pocesos iniciales de la aplicacion

        //determinar si el usuario es administrador o no
        Integer tipoGrupo = (Integer) super.getFromSession("tipogrupo");
        if (tipoGrupo == 1) {
            this.usuarioAdmin = true;
            this.proceso = "VL-1";
        } else {
            this.usuarioAdmin = false;
            this.proceso = "VL-2";
        }

        this.oficinaDesconocida = "";
        //muestra la lista de oficinas de los usuarios que tienen acceso al sistema de Registro Civil
        if (this.proceso == "VL-1") {

            this.oficinaSelecionada = null;
            this.oficinaLista = new ArrayList<Oficina>();

            ANIGenericController<Usuario> usuarioDao = new ANIGenericController<Usuario>(Usuario.class);

            EntityManager em = usuarioDao.getEntityManager();

            List<String> usuariosSircList = (List<String>) em.createQuery("SELECT DISTINCT u.cLogin  FROM Usuario u WHERE u.usuarioSistema = 1")
                    .getResultList();

            StringBuilder usuariosSirc = new StringBuilder();
            if (!usuariosSircList.isEmpty()) {
                usuariosSirc.append("'").append(usuariosSircList.remove(0)).append("'");

                for (int i = 0; i < usuariosSircList.size(); i++) {
                    usuariosSirc.append(",");
                    usuariosSirc.append("'").append(usuariosSircList.get(i)).append("'");
                }
            }

            ANIGenericController<UsuarioEntidad> usuarioEntidadDao = new ANIGenericController<UsuarioEntidad>(UsuarioEntidad.class);

            em = usuarioEntidadDao.getEntityManager();

            List<String> codigoOficinas = (List<String>) em.createQuery("SELECT DISTINCT u.codEntidad  FROM UsuarioEntidad u WHERE u.login IN (" + usuariosSirc.toString() + ")")
                    .getResultList();
            for (int i = 0; i < codigoOficinas.size(); i++) {
                Oficina oficina = null;
                JpaGenericController<Oficina> oficinaDao = new JpaGenericController<Oficina>(Oficina.class);
                String[] paramOficina = {"codOficina"};
                oficina = oficinaDao.find("Oficina.findByCodOficina", paramOficina, codigoOficinas.get(i));
                if (oficina != null) {
                    if (oficina.getTipoOficina().getTipoOficina().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"))
                            || oficina.getTipoOficina().getTipoOficina().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"))
                            || oficina.getTipoOficina().getTipoOficina().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"))
                            || oficina.getTipoOficina().getTipoOficina().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"))
                            || oficina.getTipoOficina().getTipoOficina().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO"))) {
                        this.oficinaLista.add(oficina);
                    }
                } else {
                    this.oficinaDesconocida += " - " + codigoOficinas.get(i);
                }

            }

        }

        if (this.proceso == "VL-2") {
            this.oficinaSelecionada = (Oficina) super.getFromSession("oficina");
            listarUsuarios();
        }
    }

    /**
     * Lista los usuarios de la oficina seleccionada
     */
    public void listarUsuarios() {

        if (this.oficinaSelecionada == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "certaut.label.faltaoficina", FacesMessage.SEVERITY_ERROR);
        } else {
            this.usuarioLista = new ArrayList<Usuario>();

            ANIGenericController<UsuarioEntidad> usuarioEntidadDao = new ANIGenericController<UsuarioEntidad>(UsuarioEntidad.class);

            EntityManager em = usuarioEntidadDao.getEntityManager();

            List<UsuarioEntidad> usuarioEntidad = (List<UsuarioEntidad>) em.createQuery("SELECT  u  FROM UsuarioEntidad u WHERE u.codEntidad = '" + this.oficinaSelecionada.getCodOficina() + "'")
                    .getResultList();

            for (int i = 0; i < usuarioEntidad.size(); i++) {
                if (usuarioEntidad.get(i).getUsuario().getUsuarioSistema() != null) {
                    if (usuarioEntidad.get(i).getUsuario().getUsuarioSistema() == 1) {
                        this.usuarioLista.add(usuarioEntidad.get(i).getUsuario());
                    }
                }
            }
            this.proceso = "VL-2";

        }

    }

    /**
     * Valida si fue seleccionado al menos un usuario para actualizar
     */
    public void validarUsuario() {
        if (this.usuarioSeleccionado.isEmpty() == true) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "certaut.label.faltausuario", FacesMessage.SEVERITY_ERROR);
        } else {
            presentarUsuario();
        }
    }

    /**
     * Presenta la información del usuario para actualizar
     */
    public void presentarUsuario() {
        this.usuarioActual = this.usuarioSeleccionado.get(0);
        this.usuarioSeleccionado.remove(0);
        this.proceso = "VL-3";
    }

    /**
     * Validar el tipo de permisos asignados al usuario
     */
    public void validarPermisos() {
        //validar si el usuario tiene acceso a otras ofcinas para presentar los datos
        if (this.usuarioActual.getCertificacionOtrasOficinas() == true) {
            this.usuarioActual.setCertificacionOficina(true);
            this.oficinasUsuario = new ArrayList<Oficina>();
            this.oficinasUsuario.clear();
            JpaGenericController<Oficina> oficinaDao = new JpaGenericController<Oficina>(Oficina.class);

            EntityManager em = oficinaDao.getEntityManager();

            this.oficinasDisponibles = (List<Oficina>) em.createQuery("SELECT t  FROM Oficina t WHERE t.codOficina <> '" + this.oficinaSelecionada.getCodOficina() + "'")
                    .getResultList();

            Iterator<Oficina> recorrer = this.oficinasDisponibles.iterator();
            while (recorrer.hasNext()) {
                Oficina elemento = recorrer.next();
                if (!(elemento.getTipoOficina().getTipoOficina().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"))
                        || elemento.getTipoOficina().getTipoOficina().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"))
                        || elemento.getTipoOficina().getTipoOficina().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"))
                        || elemento.getTipoOficina().getTipoOficina().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"))
                        || elemento.getTipoOficina().getTipoOficina().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO")))) {
                    recorrer.remove();
                }
            }

            this.proceso = "VL-4";

        } else {
            actualizarUsuario();
        }

    }

    /**
     * Grabar la información para el usuario actual
     */
    public void actualizarUsuario() {
        try {
            //si genera certificados de otras oficinas
            JpaGenericController jpaOficinaCertificacion = new JpaGenericController(OficinaCertificacion.class);

            Map<String, Object> params = new HashMap<String, Object>();
            params.put("login", this.usuarioActual.getLogin());
            jpaOficinaCertificacion.destroyElements("OficinaCertificacion.deleteByLogin", params);

            if (this.proceso == "VL-4") {
                if (this.oficinasUsuario.isEmpty() == true) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "certaut.label.faltaoficinasusuario", FacesMessage.SEVERITY_ERROR);
                    return;
                } else {

                    OficinaCertificacion oficinaCertificacion;
                    for (int i = 0; i < this.oficinasUsuario.size(); i++) {
                        oficinaCertificacion = new OficinaCertificacion();
                        oficinaCertificacion.setCodOficina(this.oficinasUsuario.get(i));
                        oficinaCertificacion.setLogin(this.usuarioActual.getLogin());
                        oficinaCertificacion.setUsuarioGrabacion((String) super.getFromSession("login"));
                        oficinaCertificacion.setFechaYHoraGrabacion(new Date());
                        jpaOficinaCertificacion.create(oficinaCertificacion);
                    }
                }

            }

            ANIGenericController jpaUsuario = new ANIGenericController(Usuario.class);

            Map<String, Object> param = new HashMap<String, Object>();
            param.put("certificacionOficina", this.usuarioActual.getCertificacionOficina());
            param.put("certificacionOtrasOficinas", this.usuarioActual.getCertificacionOtrasOficinas());
            param.put("idUsuario", this.usuarioActual.getIdUsuario());
            jpaUsuario.destroyElements("Usuario.updateBycertificacion", param);

            if (this.usuarioSeleccionado.isEmpty() == true) {
                this.proceso = "VL-5";
            } else {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "certaut.label.grabarcontinuar", FacesMessage.SEVERITY_INFO);
                presentarUsuario();
            }
        } catch (Exception ex) {
            System.out.println("Error al grabar el reporte: " + ex.getMessage());
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "certaut.label.errorgrabar", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }

    }

    /**
     * Setter de variable de clase
     *
     * @param proceso variable de clase
     */
    public void setProceso(String proceso) {
        this.proceso = proceso;
    }

    /**
     * Getter de variable de clase
     */
    public String getProceso() {
        return proceso;
    }

    /**
     * Getter de variable de clase
     */
    public List getOficinasGuardadas() {
        return oficinasGuardadas;
    }

    /**
     * Setter de variable de clase
     *
     * @param usuarioAdmin variable de clase
     */
    public void setUsuarioAdmin(boolean usuarioAdmin) {
        this.usuarioAdmin = usuarioAdmin;
    }

    /**
     * Setter de variable de clase
     *
     * @param oficinaLista listado de oficiona
     */
    public void setOficinaLista(List<Oficina> oficinaLista) {
        this.oficinaLista = oficinaLista;
    }

    /**
     * Getter de variable de clase
     */
    public boolean isUsuarioAdmin() {
        return usuarioAdmin;
    }

    /**
     * Getter de variable de clase
     */
    public List<Oficina> getOficinaLista() {
        return oficinaLista;
    }

    /**
     * Getter de variable de clase
     */
    public Oficina getOficinaSelecionada() {
        return oficinaSelecionada;
    }

    /**
     * Setter de variable de clase
     *
     * @param oficinaSelecionada variable de clase
     */
    public void setOficinaSelecionada(Oficina oficinaSelecionada) {
        this.oficinaSelecionada = oficinaSelecionada;
    }

    /**
     * Getter de variable de clase
     */
    public List<Usuario> getUsuarioLista() {
        return usuarioLista;
    }

    /**
     * Setter de variable de clase
     *
     * @param usuarioLista variable de clase
     */
    public void setUsuarioLista(List<Usuario> usuarioLista) {
        this.usuarioLista = usuarioLista;
    }

    /**
     * Getter de variable de clase
     */
    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    /**
     * Setter de variable de clase
     *
     * @param usuarioActual variable de clase
     */
    public void setUsuarioActual(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;
    }

    /**
     * Getter de variable de clase
     */
    public List<Usuario> getUsuarioSeleccionado() {
        return usuarioSeleccionado;
    }

    /**
     * Setter de variable de clase
     *
     * @param usuarioSeleccionado variable de clase
     */
    public void setUsuarioSeleccionado(List<Usuario> usuarioSeleccionado) {
        this.usuarioSeleccionado = usuarioSeleccionado;
    }

    /**
     * Getter de variable de clase
     */
    public List<Oficina> getOficinasUsuario() {
        return oficinasUsuario;
    }

    /**
     * Setter de variable de clase
     *
     * @param oficinasUsuario variable de clase
     */
    public void setOficinasUsuario(List<Oficina> oficinasUsuario) {
        Boolean existe;
        this.oficinasUsuario = oficinasUsuario;
        if (this.oficinasFiltradas != null) {
            for (int i = 0; i < this.oficinasGuardadas.size(); i++) {
                existe = false;

                for (int j = 0; j < this.oficinasFiltradas.size(); j++) {
                    if (this.oficinasGuardadas.get(i).getCodOficina().equals(this.oficinasFiltradas.get(j).getCodOficina())) {
                        existe = true;
                        break;
                    }
                }

                if (existe == false) {
                    this.oficinasUsuario.add(this.oficinasGuardadas.get(i));
                }
            }
        }

        this.oficinasGuardadas.clear();
        for (int i = 0; i < this.oficinasUsuario.size(); i++) {
            this.oficinasGuardadas.add(this.oficinasUsuario.get(i));
        }
    }

    /**
     * Getter de variable de clase
     */
    public List<Oficina> getOficinasDisponibles() {
        return oficinasDisponibles;
    }

    /**
     * Setter de variable de clase
     *
     * @param oficinasDisponibles variable de clase
     */
    public void setOficinasDisponibles(List<Oficina> oficinasDisponibles) {
        this.oficinasDisponibles = oficinasDisponibles;
    }

    /**
     * Getter de variable de clase
     */
    public String getOficinaDesconocida() {
        return oficinaDesconocida;
    }

    /**
     * Setter de variable de clase
     *
     * @param oficinaDesconocida variable de clase
     */
    public void setOficinaDesconocida(String oficinaDesconocida) {
        this.oficinaDesconocida = oficinaDesconocida;
    }

    /**
     * Setter de variable de clase
     *
     * @param oficinasGuardadas variable de clase
     */
    public void setOficinasGuardadas(List oficinasGuardadas) {
        this.oficinasGuardadas = oficinasGuardadas;
    }

    /**
     * Getter de variable de clase
     */
    public List<Oficina> getOficinasFiltradas() {
        return oficinasFiltradas;
    }

    /**
     * Setter de variable de clase
     *
     * @param oficinasFiltradas variable de clase
     */
    public void setOficinasFiltradas(List<Oficina> oficinasFiltradas) {
        this.oficinasFiltradas = oficinasFiltradas;
    }

}
