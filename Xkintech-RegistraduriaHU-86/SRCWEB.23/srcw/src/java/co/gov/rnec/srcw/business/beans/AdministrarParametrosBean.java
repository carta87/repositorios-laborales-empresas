package co.gov.rnec.srcw.business.beans;

import co.gov.rnec.srcw.business.admin.AdministrarGrupos;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.AuditoriaDAO;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.ParametroDao;
import co.gov.rnec.srcw.dataaccess.dao.SgrUsuarioDao;
import co.gov.rnec.srcw.model.AudColumna;
import co.gov.rnec.srcw.model.AudTabla;
import co.gov.rnec.srcw.model.Auditoria;
import co.gov.rnec.srcw.model.Parametro;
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
 * Clase Bean encargado de la administración de parámetros 
 * desde la página Consultar parámetros
 *
 * <p>Fecha de Creación: 14/12/2022</p>
 *
 * @author Harold Andrés Alzate Betancur
 * 
 */
@ViewScoped
@ManagedBean
public class AdministrarParametrosBean extends AbstractCtrl {

    /** Parámetros a mostrar en la datatable resultado de consultas */
    private List<Parametro> parametros;
    
    /** Atributo que contendrá todos los registros de la tabla 'SIRCANI_PARAMETRO' */
    private List<Parametro> parametrosTodos;
    /** Filtro de parametros para la tabla 'SIRCANI_PARAMETRO' */
    private List<Parametro> parametrosFiltroConsulta;
    /** Parametro Seleccionado de la lista */
    private Parametro parametroSelect;
    /** Atributo para filtrar por nombre en la consulta */
    private String nombre;
    /** Atributo para filtrar por valor en la consulta */
    private String valor;
    /** Atributo que permite consultar parametros almacenadas en BD */
    private ParametroDao parametrosDao;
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
     * Creates a new instance of AdministrarParametrosBean
     */
    @PostConstruct
    public void init() {
        fechaActual = new Date();
        auditoriaDao = new AuditoriaDAO();
        usuariosDao = new SgrUsuarioDao();
        parametroSelect = new Parametro();
        parametrosDao = new ParametroDao();
        parametrosTodos = parametrosDao.buscarTodos();
        parametros = parametrosTodos;
    }

   /**
     * Método que realiza la búsqueda de los parámetros según los filtros utilizados
     */
    public void consultarParametrosFiltro()  {
        RequestContext context = RequestContext.getCurrentInstance();
        if ((nombre == null || nombre.trim().isEmpty())
                && (valor == null || valor.trim().isEmpty())) {
            parametros = parametrosTodos;
        } else {
            // Se hace la consulta con los filtros ingresados
            parametros = parametrosDao.buscarParametrosFiltro(valor, nombre);
            context.execute("window.scrollBy(0,10000);");
            if (parametros == null || parametros.isEmpty()) {
                FacesContext.getCurrentInstance().addMessage("", 
                        new FacesMessage(FacesMessage.SEVERITY_ERROR,rb.getString("adminParametros.msg.notFoudParameters"), ""));
            } 
        }
    }

   /**
     * Método utilizado para que se muestre la confirmación 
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
                setParametroSelect(parametrosDao.obtenerParametroPorId(parametroSelect.getId()));
                principalPage = false;
                editarPage = true;
                break;
            case "regresar_a_consultar":
                consultarParametrosFiltro();
                principalPage = true;
                editarPage = false;
                break;
            case "cancelar": 
                try {
                    FacesContext.getCurrentInstance().getExternalContext().redirect("consultarParametros.xhtml");
                } catch (IOException ex) {
                    Logger.getLogger(AdministrarGrupos.class.getName()).log(Level.SEVERE, null, ex);
                }
                break;
        }
    }
    
    /**
    * Método que guarda los cambios realizados al parámetro y guarda la auditoría
    * de las modificaciones según el campo editado
    * @throws java.lang.Exception
    */
    public void editarParametro() throws Exception {
        Parametro compare = parametrosDao.obtenerParametroPorId(parametroSelect.getId());
        RequestContext context = RequestContext.getCurrentInstance();
        
        if (parametroSelect.getValor().equals(compare.getValor())) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                    rb.getString("adminParametros.msg.noCambiosEdit")+" "+ parametroSelect.getValor(), ""));
        } else {
            parametrosDao.edit(parametroSelect, parametroSelect.getId());
            generarAuditoria("TABLA_SIRCANI_PARAMETRO", "AUD_COLUMNA_PARAMETRO_VALOR", compare.getValor(), parametroSelect.getValor(), parametroSelect.getId());
            context.execute("PF('actualizado').show();");
        }
    }
    
    /**
     * Método que guarda en base de datos la auditoria del usuario generado
     * segun los parametros asignados
     *
     * @param tabla trae el nombre de la tabla que se audita
     * @param columna trae el tipo de dato que se modifico
     * @param anterior trae el valor que se encontraba almacenado previamente en
     * la base de datos
     * @param nuevo trae el nuevo valor que se asigno al dato en la base de
     * datos
     * @param idRegistroModificado, trae el id del registro que se modificará
     * @throws Exception
     */
    public void generarAuditoria(String tabla, String columna, String anterior, String nuevo, Integer idRegistroModificado) throws Exception {
        Auditoria edicionParametro = new Auditoria();
        edicionParametro.setFechaCambio(fechaActual);
        edicionParametro.setIdUsuario(usuariosDao.buscarUsuario(super.getUserLogin()));
        edicionParametro.setIdTabla(new AudTabla(new Long(PropertyGetter.getConfigProperty(tabla))));
        JpaGenericController<AudColumna> jpaAudColumna;
        jpaAudColumna = new JpaGenericController<>(AudColumna.class);
        List<AudColumna> audColumna = (List<AudColumna>) jpaAudColumna.findQuery("AudColumna.findByCodigo", new String[]{"codigo"}, PropertyGetter.getConfigProperty(columna));
        edicionParametro.setIdColumna(new AudColumna(audColumna.iterator().next().getId()));
        edicionParametro.setValorAnterior(anterior);
        edicionParametro.setValorNuevo(nuevo);
        edicionParametro.setIdRegistroModificado(idRegistroModificado.longValue());
        auditoriaDao.create(edicionParametro);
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

    public List<Parametro> getParametros() {
        return parametros;
    }

    public void setParametros(List<Parametro> parametros) {
        this.parametros = parametros;
    }

    public List<Parametro> getParametrosFiltroConsulta() {
        return parametrosFiltroConsulta;
    }

    public void setParametrosFiltroConsulta(List<Parametro> parametrosFiltroConsulta) {
        this.parametrosFiltroConsulta = parametrosFiltroConsulta;
    }

    public Parametro getParametroSelect() {
        return parametroSelect;
    }

    public void setParametroSelect(Parametro parametroSelect) {
        this.parametroSelect = parametroSelect;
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

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getValor() {
        return valor;
    }

    public void setValor(String valor) {
        this.valor = valor;
    }
}