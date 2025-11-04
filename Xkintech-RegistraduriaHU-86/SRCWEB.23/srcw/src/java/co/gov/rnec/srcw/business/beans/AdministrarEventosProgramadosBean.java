package co.gov.rnec.srcw.business.beans;

import co.gov.rnec.srcw.business.admin.AdministrarGrupos;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.AuditoriaDAO;
import co.gov.rnec.srcw.dataaccess.dao.EventoProgramadoDao;
import co.gov.rnec.srcw.dataaccess.dao.SgrUsuarioDao;
import co.gov.rnec.srcw.model.AudColumna;
import co.gov.rnec.srcw.model.AudTabla;
import co.gov.rnec.srcw.model.Auditoria;
import co.gov.rnec.srcw.model.EventosProgramados;
import co.gov.rnec.srcw.utilities.TareaProgramada;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import org.primefaces.context.RequestContext;

/**
 * Clase Bean encargado de la administracion de parametros 
 * desde la pagina Consultar parametros
 *
 * <p>Fecha de Creacion: 14/12/2022</p>
 *
 * @author Harold Andres Alzate Betancur
 * 
 */
@ViewScoped
@ManagedBean
public class AdministrarEventosProgramadosBean extends AbstractCtrl {

    /** Eventos programados a mostrar en la datatable resultado de consultas */
    private List<EventosProgramados> eventosProgramados;
    /** Atributo que contendrá todos los registros de la tabla 'eventosProgramados' */
    private List<EventosProgramados> eventosProgramadosTodos;
    /** Filtro de eventos programados para la tabla 'eventosProgramados' */
    private List<EventosProgramados> eventsProgsFiltroConsulta;
    /** Eventos programado Seleccionado de la lista */
    private EventosProgramados eventProgramadoSelect;
    /** Atributo para filtrar por nombre evento en la consulta */
    private String nombreEvento;
    /** Atributo para filtrar por expresion en la consulta */
    private String expresion;
    /** Atributo que permite consultar eventos programados almacenadas en BD */
    private EventoProgramadoDao eventosProgramadosDao;
    /** Busqueda de literales desde languages.Mensajes */
    private static final ResourceBundle rb = ResourceBundle.getBundle(AbstractCtrl.MENSAJES_GLOBALES);
    /** Busqueda de literales desde config.SrcwConfig */
    private static final ResourceBundle pb = ResourceBundle.getBundle("co.gov.rnec.srcw.config.SrcwConfig");
    
    /**
     * Atributo que permite visualizar la pagina de edicion
     */
    private boolean editarPage;
    /**
     * Atributo que permite visualizar la pagina principal
     */
    private boolean principalPage = true;
    /**
     * Fecha Actual
     */
    private Date fechaActual;
     /** Atributo que permite buscar, editar y crear nuevos usuarios en BD */
    private SgrUsuarioDao usuariosDao;
    /** Atributo que permite crear nuevas auditorias en BD */
    private AuditoriaDAO auditoriaDao;

    /**
     * Creates a new instance of AdministrarEventosProgramadoBean
     */
    @PostConstruct
    public void init() {
        fechaActual = new Date();
        auditoriaDao = new AuditoriaDAO();
        usuariosDao = new SgrUsuarioDao();
        eventProgramadoSelect = new EventosProgramados();
        eventosProgramadosDao = new EventoProgramadoDao();
        eventosProgramadosTodos = eventosProgramadosDao.buscarTodos();
        eventosProgramados = eventosProgramadosTodos;
    }
    
    /**
     * Metodo que realiza la busqueda de los eventos programados segun los filtros utilizados
     */
    public void consultarEventosProgramadosFiltro()  {
        RequestContext context = RequestContext.getCurrentInstance();
        if ((nombreEvento == null || nombreEvento.trim().isEmpty())
                && (expresion == null || expresion.trim().isEmpty())) {
            eventosProgramados = eventosProgramadosTodos;
        } else {
            // Se hace la consulta con los filtros ingresados
            eventosProgramados = eventosProgramadosDao.buscarEventosProgramadosFiltro(nombreEvento, expresion);
            context.execute("window.scrollBy(0,10000);");
            if (eventosProgramados == null || eventosProgramados.isEmpty()) {
                FacesContext.getCurrentInstance().addMessage("", 
                        new FacesMessage(FacesMessage.SEVERITY_ERROR,rb.getString("adminEventosProgamados.msg.notFoudEvents"), ""));
            } 
        }
    }

   /**
     * Metodo utilizado para que se muestre la confirmacion 
     * de actulización para el parámetro.
     * @throws java.lang.Exception
     */
    public void confirmarEdicion() throws Exception {
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('actualizar').show();");
    }

    /**
     * Metodo que permite segun el String obtenido, visualizar las paginas
     * especificadas y ocultar las paginas que se dejan de utilizar
     * 
     * @param page Pagina donde se redirige
     */
    public void navegar(String page) {
        
        switch (page){
            case "editar":
                setEventProgramadoSelect(eventosProgramadosDao.obtenerEventoProgramadoPorCodigo(eventProgramadoSelect.getCodigo()));
                principalPage = false;
                editarPage = true;
                break;
            case "regresar_a_consultar":
                eventosProgramadosTodos = eventosProgramadosDao.buscarTodos();
                consultarEventosProgramadosFiltro();
                principalPage = true;
                editarPage = false;
                break;
            case "cancelar": 
                try {
                    FacesContext.getCurrentInstance().getExternalContext().redirect("consultarEventosProgramados.xhtml");
                } catch (IOException ex) {
                    Logger.getLogger(AdministrarGrupos.class.getName()).log(Level.SEVERE, null, ex);
                }
                break;
        }
    }
    
    /**
    * Metodo que guarda los cambios realizados en eventos programados según el campo editado
    * @throws java.lang.Exception
    */
    public void editarEventoProgramado() throws Exception {
        
        EventosProgramados compare = eventosProgramadosDao.obtenerEventoProgramadoPorCodigo(eventProgramadoSelect.getCodigo());
        RequestContext context = RequestContext.getCurrentInstance();
        
        if (eventProgramadoSelect.getExpresion().equals(compare.getExpresion())) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                    rb.getString("adminEventosProgamados.msg.noCambiosEdit")+" "+ eventProgramadoSelect.getExpresion(), ""));
        } else {
            if(TareaProgramada.estaQuartzEnEjecucion()){
                if(!TareaProgramada.verificarEjecucionTareasEvento(eventProgramadoSelect.getNombreEvento(), eventProgramadoSelect.getGrupoEvento())){
                    eventosProgramadosDao.edit(eventProgramadoSelect, eventProgramadoSelect.getCodigo());
                    TareaProgramada.reprogramarEvento(eventProgramadoSelect.getCodigo());
                    context.execute("PF('actualizado').show();");
                } else {
                    FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                        rb.getString("adminEventosProgamados.msg.noCambioPosible"), ""));
                }
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                    rb.getString("adminEventosProgamados.msg.noCambioPosible"), ""));
            }
            
        }
    }

    public boolean isEditarPage() {
        return editarPage;
    }

    public void setEditarPage(boolean editarPage) {
        this.editarPage = editarPage;
    }

    public boolean isPrincipalPage() {
        return principalPage;
    }

    public void setPrincipalPage(boolean principalPage) {
        this.principalPage = principalPage;
    }

    public Date getFechaActual() {
        return fechaActual;
    }

    public void setFechaActual(Date fechaActual) {
        this.fechaActual = fechaActual;
    }

    public SgrUsuarioDao getUsuariosDao() {
        return usuariosDao;
    }

    public void setUsuariosDao(SgrUsuarioDao usuariosDao) {
        this.usuariosDao = usuariosDao;
    }

    public AuditoriaDAO getAuditoriaDao() {
        return auditoriaDao;
    }

    public void setAuditoriaDao(AuditoriaDAO auditoriaDao) {
        this.auditoriaDao = auditoriaDao;
    }

    public String getNombreEvento() {
        return nombreEvento;
    }

    public void setNombreEvento(String nombreEvento) {
        this.nombreEvento = nombreEvento;
    }

    public String getExpresion() {
        return expresion;
    }

    public void setExpresion(String expresion) {
        this.expresion = expresion;
    }

    public List<EventosProgramados> getEventosProgramados() {
        return eventosProgramados;
    }

    public void setEventosProgramados(List<EventosProgramados> eventosProgramados) {
        this.eventosProgramados = eventosProgramados;
    }

    public List<EventosProgramados> getEventsProgsFiltroConsulta() {
        return eventsProgsFiltroConsulta;
    }

    public void setEventsProgsFiltroConsulta(List<EventosProgramados> eventsProgsFiltroConsulta) {
        this.eventsProgsFiltroConsulta = eventsProgsFiltroConsulta;
    }

    public EventosProgramados getEventProgramadoSelect() {
        return eventProgramadoSelect;
    }

    public void setEventProgramadoSelect(EventosProgramados eventProgramadoSelect) {
        this.eventProgramadoSelect = eventProgramadoSelect;
    }
}
