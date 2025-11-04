package co.gov.rnec.srcw.editarregistrocivil;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.TipoRC;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.Utilidades;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;

 /**
 * Clase control usada para realizar la edición de RCX.
 * <p>
 * Diseñado para manejar la lógica de negocio asociada con la edición de
 * registros RCX, en un contexto de gestión de registros
 * civiles.</p>
 * <p>
 * Creado para la HU-86 </p>
 *
 * @author Carlos Tafur - Nitolo - 2023/12/12
 */
@ViewScoped
@ManagedBean
public class EdicionSerialBean extends AbstractCtrl implements Serializable {

    private static final long serialVersionUID = 1002L;

    private static final Logger LOG = Logger.getLogger(EdicionSerialBean.class.getName());

    /**
     * Identificador del tipo de evento para inscripción.
     */
    private static final String TIPO_EVENTO_INSCRIPCION = PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION");

    /**
     * Identificador del tipo de evento para reemplazo.
     */
    private static final String TIPO_EVENTO_REEMPLAZO_SERIAL = PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL");
    
    /**
     * Identificador de estado grabado.
     */
    private static final String ESTADO_GRABADO = PropertyGetter.getConfigProperty("ESTADO_GRABADO");
    
    /**
     * Dao de RCN.
     */
    private JpaGenericController<Rcn> daoRcn;

    /**
     * Dao de RCM.
     */
    private JpaGenericController<Rcm> daoRcm;

    /**
     * Dao de RCD.
     */
    private JpaGenericController<Rcd> daoRcd;
    
    /**
     * Dao Estados
     */
    protected JpaGenericController<Estados> daoEstados;
    
    /**
     * Dao TipoDocRCx.
     */
    protected JpaGenericController<TipoEventoRCx> daoTipoEventoRcx;

    /**
     * Filtro de consulta seleccionado por el usuario.
     */
    private String filtro;

    /**
     * Tipo de registro civil seleccionado por el usuario para edición RCX.
     */
    private String tipoRC;

    /**
     * Listado de tipos de registros civiles a usar en el proceso.
     */
    private List<TipoRC> tiposRC;

    /**
     * Indica que se va a realizar la búsqueda de registros civiles.
     */
    private boolean fase1;

    /**
     * Indica si se debe redirigir el formulario para ir a la segunda fase del
     * proceso o no.
     */
    private boolean fase2;

    /**
     * Indica si se debe redirigir el formulario para ir a la tercera fase del
     * proceso o no.
     */
    private boolean fase3;

    /**
     * Indica que se debe presentar el listado de RCDs encontrados.
     */
    private boolean mostrarRCD;

    /**
     * Indica que se debe presentar el listado de RCMs encontrados.
     */
    private boolean mostrarRCM;

    /**
     * Indica que se debe presentar el listado de RCNs encontrados.
     */
    private boolean mostrarRCN;

    /**
     * Indica que se debe presentar el título de tabla.
     */
    private boolean mostrarTituloTabla;
    /**
     * Listado de RCD encontrados con el filtro seleccionado.
     */
    private List<Rcd> listadoRcd;

    /**
     * Listado de RCM encontrados con el filtro seleccionado.
     */
    private List<Rcm> listadoRcm;

    /**
     * Listado de RCN encontrados con el filtro seleccionado.
     */
    private List<Rcn> listadoRcn;

    /**
     * RCD seleccionado por el usuario para editar.
     */
    private Rcd rcdSeleccionado;

    /**
     * RCM seleccionado por el usuario para editar.
     */
    private Rcm rcmSeleccionado;

    /**
     * RCN seleccionado por el usuario para editar.
     */
    private Rcn rcnSeleccionado;

    /**
     * Objeto para la presentación de mensajes al usuario.
     */
    private ResourceBundle mensajes;

    /**
     * Objeto con la información de la oficinal a la cual pertenece el usuario.
     */
    private Oficina oficina;

    /**
     * Nombre de usuario que realiza el proceso de edición.
     */
    private SgrUsuario usuario;

    /**
     * Cantidad de registros civiles por página a mostrar al usuario.
     */
    private Integer cantidadDeFilasMostrar;
    
    /**
     * Inicializa los atributos del control necesarios para la generación del
     * formulario de edición.
     */
    @PostConstruct
    private void buildCtrl() {

        //incializacion de DAO'S
        daoRcn = new JpaGenericController<>(Rcn.class);
        daoRcm = new JpaGenericController<>(Rcm.class);
        daoRcd = new JpaGenericController<>(Rcd.class);
        daoEstados = new JpaGenericController<>(Estados.class);
        daoTipoEventoRcx = new JpaGenericController<>(TipoEventoRCx.class);

        String idioma = (String) super.getFromSession("language");

        if (idioma == null || idioma.isEmpty()) {
            idioma = PropertyGetter.getConfigProperty("IDIOMA_BASE");
        }

        mensajes = ResourceBundle.getBundle(AbstractCtrl.MENSAJES_GLOBALES);

        oficina = (Oficina) this.getFromSession("oficina");
        usuario = (SgrUsuario) super.getFromSession("usuario");
        cantidadDeFilasMostrar = Integer.parseInt(PropertyGetter.getConfigProperty("tabla.filas"));

        iniciarVariables();

        //alista las opciones de seleccion de tipo de registro
        TipoRC t;
        tiposRC = new ArrayList<>();

        t = new TipoRC(Rcd.class.getSimpleName(), mensajes.getString("tiporc.label.rcd"));
        tiposRC.add(t);

        t = new TipoRC(Rcm.class.getSimpleName(), mensajes.getString("tiporc.label.rcm"));
        tiposRC.add(t);

        t = new TipoRC(Rcn.class.getSimpleName(), mensajes.getString("tiporc.label.rcn"));
        tiposRC.add(t);

    }

    /**
     * Inicializar variables necesarias para el formulario.
     */
    private void iniciarVariables() {
        tipoRC = "";
        filtro = "";
        fase1 = true;
        fase2 = false;
        fase3 = false;
        mostrarRCD = false;
        mostrarRCM = false;
        mostrarRCN = false;
        mostrarTituloTabla = false;
    }

    /**
     * Busca los registros civiles existentes de acuerdo con la selección del
     * usuario según tipo RCX y filtro oficina o usuario.
     */
    public void buscarRegistrosRCx() {
        if (Utilidades.isEmptyOrNullable(tipoRC)) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "alert.registro.tipo", FacesMessage.SEVERITY_ERROR);
            return;
        }

        if (Utilidades.isEmptyOrNullable(filtro)) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "alert.filtro.seleccion", FacesMessage.SEVERITY_ERROR);
            return;
        }
        fase2 = false;

        try {
            boolean hayRegistros = true;
            listadoRcd = null;
            listadoRcm = null;
            listadoRcn = null;

            mostrarRCD = false;
            mostrarRCM = false;
            mostrarRCN = false;

            if (tipoRC.equals(Rcd.class.getSimpleName())) {

                if (filtro.equals("U")) {
                    listadoRcd = daoRcd.findQuery("Rcd.findByOficinaUsuarioEstadoEdicionSeriales",
                            new String[]{"oficina", "usuario", "estadoProceso", "evento"},
                            oficina, usuario.getLogin(), Arrays.asList(new Estados(ESTADO_GRABADO)),
                            Arrays.asList(TIPO_EVENTO_INSCRIPCION, TIPO_EVENTO_REEMPLAZO_SERIAL));
                } else {
                    listadoRcd = daoRcd.findQuery("Rcd.findByOficinaEstadoEdicionSeriales",
                            new String[]{"oficina", "estadoProceso", "evento"},
                            oficina, Arrays.asList(new Estados(ESTADO_GRABADO)),
                            Arrays.asList(TIPO_EVENTO_INSCRIPCION, TIPO_EVENTO_REEMPLAZO_SERIAL));
                }

                if (listadoRcd == null || listadoRcd.isEmpty()) {
                    hayRegistros = false;
                    mostrarTituloTabla = false;
                } else {
                    mostrarRCD = true;
                    mostrarTituloTabla = true;
                }
            } else if (tipoRC.equals(Rcm.class.getSimpleName())) {

                if (filtro.equals("U")) {
                    listadoRcm = daoRcm.findQuery("Rcm.findByOficinaUsuarioEstadoEdicionSeriales", 
                            new String[]{"oficina", "usuario", "estadoProceso", "evento"},
                            oficina, usuario.getLogin(), Arrays.asList(new Estados(ESTADO_GRABADO)),
                            Arrays.asList(TIPO_EVENTO_INSCRIPCION, TIPO_EVENTO_REEMPLAZO_SERIAL));
                } else {
                    listadoRcm = daoRcm.findQuery("Rcm.findByOficinaEstadoEdicionSeriales",
                            new String[]{"oficina", "estadoProceso", "evento"},
                            oficina, Arrays.asList(new Estados(ESTADO_GRABADO)),
                            Arrays.asList(TIPO_EVENTO_INSCRIPCION, TIPO_EVENTO_REEMPLAZO_SERIAL));
                }

                if (listadoRcm == null || listadoRcm.isEmpty()) {
                    hayRegistros = false;
                    mostrarTituloTabla = false;
                } else {
                    mostrarRCM = true;
                    mostrarTituloTabla = true;
                }
            } else if (tipoRC.equals(Rcn.class.getSimpleName())) {

                if (filtro.equals("U")) {
                    listadoRcn = daoRcn.findQuery("Rcn.findByOficinaUsuarioEstadoEdicionSeriales",
                            new String[]{"oficina", "usuario", "estadoProceso", "evento"},
                            oficina, usuario.getLogin(), Arrays.asList(new Estados(ESTADO_GRABADO)),
                            Arrays.asList(TIPO_EVENTO_INSCRIPCION, TIPO_EVENTO_REEMPLAZO_SERIAL));
                } else {
                    listadoRcn = daoRcn.findQuery("Rcn.findByOficinaEstadoEdicionSeriales",
                            new String[]{"oficina", "estadoProceso", "evento"},
                            oficina, Arrays.asList(new Estados(ESTADO_GRABADO)),
                            Arrays.asList(TIPO_EVENTO_INSCRIPCION, TIPO_EVENTO_REEMPLAZO_SERIAL));
                }

                if (listadoRcn == null || listadoRcn.isEmpty()) {
                    hayRegistros = false;
                    mostrarTituloTabla = false;
                } else {
                    mostrarRCN = true;
                    mostrarTituloTabla = true;
                }
            }

            if (!hayRegistros) {
                this.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "alert.registros.sin.resultados", FacesMessage.SEVERITY_ERROR);
            } else {
                fase2 = Boolean.TRUE;
                fase1 = Boolean.FALSE;
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "buscarRegistrosRCx", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    /**
     * Ejecutado al seleccionar un registro de la tabla de resultados y
     * utilizara las vistas principales de los formularios RCX según
     * corresponda.
     * @return String Valor para mostrar en la vista.
     */
    public String dirigirFormularioRCX() {
        if (tipoRC.equals(Rcd.class.getSimpleName())) {
            if (rcdSeleccionado == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "alert.seleccion.registro", FacesMessage.SEVERITY_ERROR);
                return "";
            }

            fase3 = true;
            fase2 = false;
            mostrarRCD = false;
            mostrarTituloTabla = false;

            if (rcdSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals(TIPO_EVENTO_INSCRIPCION)) {
                super.setObjectInSession("EdicionSerialRC", rcdSeleccionado);
                return "edicionSeriales/formulariosEdicion/rcd/expedirRCD.xhtml";
            } else if (rcdSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals(TIPO_EVENTO_REEMPLAZO_SERIAL)) {
                super.setObjectInSession("EdicionSerialRC", rcdSeleccionado);
                return "edicionSeriales/formulariosEdicion/rcd/reemplazoSerialRCD.xhtml";
            }

        } else if (tipoRC.equals(Rcm.class.getSimpleName())) {
            if (rcmSeleccionado == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "alert.seleccion.registro", FacesMessage.SEVERITY_ERROR);
                return "";
            }

            fase3 = true;
            fase2 = false;
            mostrarRCM = false;
            mostrarTituloTabla = false;

            if (rcmSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals(TIPO_EVENTO_INSCRIPCION)) {
                super.setObjectInSession("EdicionSerialRC", rcmSeleccionado);
                return "edicionSeriales/formulariosEdicion/rcm/expedirRCM.xhtml";
            } else if (rcmSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals(TIPO_EVENTO_REEMPLAZO_SERIAL)) {
                super.setObjectInSession("EdicionSerialRC", rcmSeleccionado);
                return "edicionSeriales/formulariosEdicion/rcm/reemplazoSerialRCM.xhtml";
            }

        } else if (tipoRC.equals(Rcn.class.getSimpleName())) {
            if (rcnSeleccionado == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "alert.seleccion.registro", FacesMessage.SEVERITY_ERROR);
                return "";
            }

            fase3 = true;
            fase2 = false;
            mostrarRCN = false;
            mostrarTituloTabla = false;

            if (rcnSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals(TIPO_EVENTO_INSCRIPCION)) {
                super.setObjectInSession("EdicionSerialRC", rcnSeleccionado);
                return "edicionSeriales/formulariosEdicion/rcn/generarrcn.xhtml";
            } else if (rcnSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals(TIPO_EVENTO_REEMPLAZO_SERIAL)) {
                super.setObjectInSession("EdicionSerialRC", rcnSeleccionado);
                return "edicionSeriales/formulariosEdicion/rcn/reemplazoSerialRCN.xhtml";
            }
        } else if (Utilidades.isEmptyOrNullable(tipoRC)) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "alert.seleccion.registro", FacesMessage.SEVERITY_ERROR);
        }
        return null;
    }

    /**
     * Redirige el aplicativo a la página inicial.
     */
    public void cancelarOperacion() {
        try {
            FacesContext.getCurrentInstance().getExternalContext().redirect("index.jsp");
        } catch (IOException ex) {
            LOG.log(Level.SEVERE, "cancelarOperacion", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }

    /**
     * @return filtro de búsqueda a usar.
     */
    public String getFiltro() {
        return filtro;
    }

    /**
     * @param filtro filtro de búsqueda seleccionado por el usuario.
     */
    public void setFiltro(String filtro) {
        this.filtro = filtro;
    }

    /**
     * @return tipoRC el tipo de registro civil a editar.
     */
    public String getTipoRC() {
        return tipoRC;
    }

    /**
     * @param tipoRC tipo de registro civil seleccionado por el usuario.
     */
    public void setTipoRC(String tipoRC) {
        this.tipoRC = tipoRC;
    }

    /**
     * @return tiposRC de registros civiles a usar.
     */
    public List<TipoRC> getTiposRC() {
        return tiposRC;
    }

    /**
     * @return fase1 Relación al proceso de búsqueda.
     */
    public boolean getFase1() {
        return fase1;
    }

    /**
     * @return fase2 Relación al proceso resultados de búsqueda.
     */
    public boolean getFase2() {
        return fase2;
    }

    /**
     * @return fase3 Relación si se debe redirigir el proceso de edicion.
     */
    public boolean getFase3() {
        return fase3;
    }

    /**
     * @return listadoRcd encontrados con el filtro seleccionado.
     */
    public List<Rcd> getListadoRcd() {
        return listadoRcd;
    }

    /**
     * @return listadoRcm encontrados con el filtro seleccionado.
     */
    public List<Rcm> getListadoRcm() {
        return listadoRcm;
    }

    /**
     * @return listadoRcn encontrados con el filtro seleccionado.
     */
    public List<Rcn> getListadoRcn() {
        return listadoRcn;
    }

    /**
     * @return rcdSeleccionado por el usuario.
     */
    public Rcd getRcdSeleccionado() {
        return rcdSeleccionado;
    }

    /**
     * @param rcdSeleccionado por el usuario.
     */
    public void setRcdSeleccionado(Rcd rcdSeleccionado) {
        this.rcdSeleccionado = rcdSeleccionado;
    }

    /**
     * @return rcmSeleccionad por el usuario.
     */
    public Rcm getRcmSeleccionado() {
        return rcmSeleccionado;
    }

    /**
     * @param rcmSeleccionado por el usuario.
     */
    public void setRcmSeleccionado(Rcm rcmSeleccionado) {
        this.rcmSeleccionado = rcmSeleccionado;
    }

    /**
     * @return rcnSeleccionado por el usuario.
     */
    public Rcn getRcnSeleccionado() {
        return rcnSeleccionado;
    }

    /**
     * @param rcnSeleccionado por el usuario.
     */
    public void setRcnSeleccionado(Rcn rcnSeleccionado) {
        this.rcnSeleccionado = rcnSeleccionado;
    }

    /**
     * @return mostrarRCD para activar tipo de tabla RCX.
     */
    public boolean getMostrarRCD() {
        return mostrarRCD;
    }

    /**
     * @return mostrarRCM para activar tipo de tabla RCX.
     */
    public boolean getMostrarRCM() {
        return mostrarRCM;
    }

    /**
     * @return mostrarRCN para activar tipo de tabla RCX.
     */
    public boolean getMostrarRCN() {
        return mostrarRCN;
    }

    /**
     * @return mostrarTituloTabla de resultados.
     */
    public boolean getMostrarTituloTabla() {
        return mostrarTituloTabla;
    }

    /**
     * @return cantidadDeFilasMostrar de tabla de resultados.
     */
    public Integer getCantidadDeFilasMostrar() {
        return cantidadDeFilasMostrar;
    }
}