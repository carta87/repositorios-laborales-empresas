package co.gov.rnec.srcw.cargarconsultas.view;

import co.gov.rnec.srcw.cargarconsultas.services.CargarConsultasService;
import co.gov.rnec.srcw.model.ani.Convenio;
import co.gov.rnec.srcw.model.ani.Entidadconvenio;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import java.util.List;
import java.util.ResourceBundle;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;

/**
 * Controlador de faces que realiza validaciones de negocio
 *
 * @author sergio.morales
 */
@ManagedBean
@ViewScoped
public class CargarConsultasController implements Serializable {

    // Propiedades -------------------------------------------------------------
    /**
     * propiedades
     */
    private static final ResourceBundle properties = ResourceBundle.getBundle(AbstractCtrl.MENSAJES_GLOBALES);
    /**
     * modelo
     */
    @ManagedProperty(value = "#{cargarConsultasModel}")
    private CargarConsultasModel model;

    // Servicios ---------------------------------------------------------------
    /**
     * Servicio cargar consultas
     */
    private final CargarConsultasService service = new CargarConsultasService();

    // Navegación --------------------------------------------------------------
    /**
     * Página principal
     */
    public static final String CARGAR_CONSULTAS = "/cargarConsultas?faces-redirect=true";
    /**
     * Página de elegir formato de resultados
     */
    public static final String ELEGIR_FORMATO_RESULTADOS = "/cargarConsultas/elegirFormatoResultados?faces-redirect=true";
    /**
     * Página para cargar archivos
     */
    public static final String CARGAR_ARCHIVOS = "/cargarConsultas/cargarArchivos?faces-redirect=true";
    /**
     * Página con los resultados de las validaciones
     */
    public static final String RESULTADOS_VALIDACIONES = "/cargarConsultas/resultadosValidaciones?faces-redirect=true";
    /**
     * Página final de cargar consultas
     */
    public static final String CARGAR_CONSULTAS_FIN = "/cargarConsultas/cargarConsultasFin?faces-redirect=true";

    // Metodos Publicos --------------------------------------------------------  
    /**
     * Consulta convenios
     *
     * @return Lista de EntidadConvenio
     */
    public List<Entidadconvenio> consultarConvenios() {
        return service.consultarConvenios();
    }

    /**
     * Consulta convenios por usuario
     */
    public void consultarConveniosByUsuario() {
        this.limpiarModelo();
        ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
        String user = (String) externalContext.getSessionMap().get("login");
        model.setConveniosDeUsuario(service.consultarConveniosByUsuario(user));
    }

    /**
     * Valida convenio seleccionado
     *
     * @return Siguiente página
     */
    public String validarConvenioSeleccionado() {
        if ((model.getConvenioSeleccionado() == null) || (model.getConvenioSeleccionado().isEmpty())) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, properties.getString("cargarconsulta.error.seleccione.convenio"), ""));
            return null;
        }

        if (!determinarEntidadOrDependencia()) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, properties.getString("cargarconsulta.error.dependencia.indeterminada"), null));
            return null;
        }

        if (!service.existeEntidadOrDependencia(model.getENTCId(), model.getENTCTipoEntidad())) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, properties.getString("cargarconsulta.error.dependencia.inexistente"), null));
            return null;
        }

        if (!service.esConvenioVigente(Integer.valueOf(model.getConvenioSeleccionado()))) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, properties.getString("cargarconsulta.error.convenio.no.vigente"), null));
            return null;
        }

        if (!service.puedeCargarMasArchivos(Integer.valueOf(model.getENTCId()))) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, properties.getString("cargarconsulta.error.no.puede.cargar.archivos"), null));
            return null;
        }

        return ELEGIR_FORMATO_RESULTADOS;
    }

    /**
     * Valida formato del archivo
     *
     * @return Siguiente página
     */
    public String validarFormatoArchivo() {
        if (model.getTipoArchivoSeleccionado().isEmpty()) {
            model.setTipoArchivoSeleccionado("PLANO");
        }
        return CARGAR_ARCHIVOS;
    }

    /**
     * Cancela las acciones actuales y retorna a la primera página
     *
     * @return Página inicial
     */
    public String cancelar() {
        return CARGAR_CONSULTAS;
    }

    // Metodos Privados --------------------------------------------------------    
    /**
     * Limpia el modelo
     */
    private void limpiarModelo() {
        this.model.setConvenioSeleccionado(null);
        this.model.setTipoArchivoSeleccionado(null);
    }

    /**
     * Determina la entidad o dependencia del usuario
     *
     * @return true si es valido
     */
    /**
     * Determina la entidad o dependencia del usuario
     *
     * @return true si es valido
     */
    private boolean determinarEntidadOrDependencia() {
        Convenio convenio = service.determinarEntidadOrDependencia(Integer.valueOf(model.getConvenioSeleccionado()));
        if (convenio == null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, properties.getString("cargarconsulta.error.convenio.no.registrado"), ""));
            return false;
        }

        model.setENTCTipoEntidad(convenio.getENTCTipoEntidad());
        model.setENTCId(convenio.getENTCId());
        return (model.getENTCId() != null && model.getENTCTipoEntidad() != null && !model.getENTCTipoEntidad().trim().isEmpty());
    }

    // Getters / Setters -------------------------------------------------------
    /**
     * Get de la propiedad
     *
     * @return {@link #model}
     */
    public CargarConsultasModel getModel() {
        return model;
    }

    /**
     * Set de la propiedad
     *
     * @param model el modelo
     */
    public void setModel(CargarConsultasModel model) {
        this.model = model;
    }
}
