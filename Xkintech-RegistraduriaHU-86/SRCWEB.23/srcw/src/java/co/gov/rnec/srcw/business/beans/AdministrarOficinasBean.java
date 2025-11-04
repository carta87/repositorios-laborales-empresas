package co.gov.rnec.srcw.business.beans;

import co.gov.rnec.srcw.business.admin.AdministrarGrupos;
import co.gov.rnec.srcw.dataaccess.dao.MunicipioDao;
import co.gov.rnec.srcw.dataaccess.dao.OficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.TipoOficinaDao;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.TipoOficina;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import org.primefaces.context.RequestContext;

/**
 * Clase Bean encargado de la administración de oficinas 
 * desde la página Consultar Oficinas
 *
 * <p>
 * Fecha de Creación: 04/11/2022</p>
 *
 * @author Harold Andrés Alzate Betancur
 * 
 */
@ViewScoped
@ManagedBean
public class AdministrarOficinasBean extends AbstractCtrl {

    /** Oficinas a mostrar en la datatable
     resultado de consultas*/
    private List<Oficina> oficinas;
    /** Oficinas que autorizarán a otras */
    private List<Oficina> oficinasTodas;
    /** Oficinas para manejar que se agreguen o 
     quiten según la oficina que seleccionen o
     deseleccionen */
    private List<Oficina> oficinasQueAutorizan;
    /** Oficinas disponibles */
    private List<Oficina> oficinasHijas;
    /** Tipo de Oficinas disponibles */
    private List<TipoOficina> tipoDeOficina;
    /** Filtro de oficinas para la tabla 'oficinas' del formulario consultar */
    private List<Oficina> oficinasFiltroConsult;
    /** Filtro de oficinas para la tabla 'oficinas' */
    private List<Oficina> oficinasFiltro;
    /** Filtro de oficinas para la tabla 'oficinas' */
    private List<Oficina> oficinasFiltroConsulta;
     /** Filtro de oficinas para la tabla 'oficinas' en pag detalle */
    private List<Oficina> oficinasFiltroDetalle;
    /** Oficina Seleccionada de la lista */
    private Oficina oficinaSelect;
    /** Oficina que Autorizará */
    private Oficina oficinaQueAutorizara;
    /** Oficina que Autoriza manejada en el consultar */
    private Oficina oficinaQueAutorizaConsultar;
    /** Oficina que Autorizará manejada en el editar */
    private Oficina oficinaQueAutorizaraEditar;
    /** Datos diligenciados en formulario de consulta oficinas */
    private Oficina oficina;
    /** Atributo departamento de la oficina */
    private String deptoOficina;
     /** Atributo código de la oficina */
    private String codOficina;
     /** Atributo departamento de la oficina */
    private String mpioOficina;
     /** Atributo departamento de la oficina */
    private String paisOficina;
    /** Atributo para elegir si se consultan todas las oficinas, las padre o las hijas */
    private String consultarCuales;
    /** Atributo que permite consultar oficinas almacenadas en BD */
    private OficinaDao oficinasDao;
     /** Atributo que permite obtener todos los tipos de oficinas almacenados en BD */
    private TipoOficinaDao tipoOficinasDao;
    /** Busqueda de literales desde languages.Mensajes */
    private static final ResourceBundle rb = ResourceBundle.getBundle(AbstractCtrl.MENSAJES_GLOBALES);
    /** Busqueda de literales desde config.SrcwConfig */
    private static final ResourceBundle pb = ResourceBundle.getBundle("co.gov.rnec.srcw.config.SrcwConfig");
    
    /**
     * Atributo que permite visualizar la pagina de edicion
     */
    private boolean editarPage;
    /**
     * Atributo que permite visualizar la pagina de detalle
     */
    private boolean detallePage;
    /**
     * Atributo que permite visualizar la pagina principal
     */
    private boolean principalPage = true;

    /**
     * Creates a new instance of AdministrarOficinasBean
     */
    @PostConstruct
    public void init() {
        oficina = new Oficina();
        setConsultarCuales("T");
        oficinas = new ArrayList<>();
        oficinasDao = new OficinaDao();
        oficinaSelect = new Oficina();
        oficinaQueAutorizara = new Oficina();
        tipoOficinasDao = new TipoOficinaDao();
        oficinasTodas = oficinasDao.buscarTodos();
        tipoDeOficina = tipoOficinasDao.buscarTodos();
    }

   /**
     * Método que realiza la búsqueda de las oficinas segun los filtros utilizados
     */
    public void consultarOficinasFiltro()  {
        oficinas = new ArrayList<>();
        RequestContext context = RequestContext.getCurrentInstance();
        // Se valida si el campo oficina que autoriza fue diligenciado por medio del 
        // componente de selección y se configura al código oficina que autoriza
        if(oficinaQueAutorizaConsultar != null 
                && oficinaQueAutorizaConsultar.getCodOficina() != null
                && !oficinaQueAutorizaConsultar.getCodOficina().trim().isEmpty()){
            oficina.setCodOficinaAutoriza(oficinaQueAutorizaConsultar.getCodOficina());
        } else {
            oficina.setCodOficinaAutoriza(null);
        }
        if ((codOficina == null || codOficina.trim().isEmpty())
                && (oficina.getDescripcion() == null || oficina.getDescripcion().trim().isEmpty())
                && (oficina.getCodOficinaAutoriza() == null ||  oficina.getCodOficinaAutoriza().trim().isEmpty())
                && (oficina.getFuncionarioResponsable() == null || oficina.getFuncionarioResponsable().trim().isEmpty())
                && (oficina.getCorreo() == null || oficina.getCorreo().trim().isEmpty())
                && (deptoOficina == null || deptoOficina.trim().isEmpty())
                && (mpioOficina == null || mpioOficina.trim().isEmpty())
                && (paisOficina == null || paisOficina.trim().isEmpty())
                && (oficina.getTipoOficina() == null || oficina.getTipoOficina().getDescripcion() == null 
                    || oficina.getTipoOficina().getDescripcion().isEmpty()) && consultarCuales.equals("T")) {
            oficinas = oficinasTodas;
        } else {
            // Se valida que cuando se intenta buscar con municipio el campo departamente sea requerido
            if (mpioOficina != null && !mpioOficina.trim().isEmpty()
                    && (deptoOficina == null || deptoOficina.trim().isEmpty())) {
                 FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                    rb.getString("adminOficinas.msg.deptoRequerido"), ""));
                 return;
            }
            // Se hace la consulta en la BD de SRCW
            oficinas = oficinasDao.buscarFiltroOficina(codOficina, oficina.getDescripcion(), 
                            oficina.getCodOficinaAutoriza(), oficina.getFuncionarioResponsable(), oficina.getCorreo(), 
                                    deptoOficina, mpioOficina, paisOficina, oficina.getTipoOficina(), consultarCuales);
            context.execute("window.scrollBy(0,10000);");
            if (oficinas.isEmpty()) {
                FacesContext.getCurrentInstance().addMessage(codOficina, 
                        new FacesMessage(FacesMessage.SEVERITY_ERROR,rb.getString("adminOficinas.msg.notFoudOfices"), ""));
            } else {
                if(consultarCuales.equals("P") || consultarCuales.equals("H")){
                    oficinasHijas = new ArrayList(oficinas);
                    if(consultarCuales.equals("P")){
                        oficinas = consultarOficinasPadres(oficinas);
                        verificarConsulta();
                    } else {
                        if(consultarCuales.equals("H")) {
                            oficinas = oficinasHijas;
                        }
                    }
                }
            }
        }
    }
    
     /**
     * Método utilizado para verificar que la consulta corresponda a lo 
     * consultado cuando se usan las filtros que incluyen Padres o Hijas
     * y código de oficina.
     */
    private void verificarConsulta(){
        if(codOficina != null && !codOficina.trim().isEmpty()){
            if(!oficinas.iterator().next().getCodOficina().equals(codOficina)){
                 FacesContext.getCurrentInstance().addMessage(codOficina, 
                        new FacesMessage(FacesMessage.SEVERITY_ERROR,rb.getString("adminOficinas.msg.notFoudOfices"), ""));
                 oficinas = new ArrayList<>();
            }
        }
    }
    
    /**
     * Método utilizado para consultar las oficinas padres.
     * 
     * @param oficinas, oficinas para obtener las oficinas padres
     * 
     * @return Las oficinas padres
     */
    public List<Oficina> consultarOficinasPadres(List<Oficina> oficinas){
        return oficinas.stream()
                .map(p -> oficinasDao.obtenerOficinaporId(p.getCodOficinaAutoriza()))
                .distinct()
                .collect(Collectors.toList());
    }
    
    /**
     * Método utilizado para consultar las oficinas hijas
     * desde la página detalle
     * 
     * @return Lista de oficinas hijas
     */
    public List<Oficina> consultarOficinasHijasDetalle(){
        if(oficinasHijas != null && !oficinasHijas.isEmpty()){
            return new ArrayList(oficinasHijas.stream()
                .filter(o -> o.getCodOficinaAutoriza() != null 
                        && !o.getCodOficinaAutoriza().trim().isEmpty() 
                        && o.getCodOficinaAutoriza().equals(oficinaSelect.getCodOficina()))
                .collect(Collectors.toList()));
        } else {
            return new ArrayList<>();
        }
        
    }

   /**
     * Método utilizado para que se muestre la confirmación 
     * de actulización para la oficina.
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
            case "detalle":
                setOficinaSelect(oficinasDao.obtenerOficinaporId(oficinaSelect.getCodOficina()));
                principalPage = false;
                detallePage = true;
                editarPage = false;
                break;
            case "editar":
                setOficinaSelect(oficinasDao.obtenerOficinaporId(oficinaSelect.getCodOficina()));
                oficinasQueAutorizan = new ArrayList(oficinasTodas.stream()
                        .filter(o -> !o.getCodOficina().equals(oficinaSelect.getCodOficina()))
                        .collect(Collectors.toList()));
                oficinaQueAutorizaraEditar = new Oficina();
                if(oficinaSelect != null 
                        && oficinaSelect.getCodOficinaAutoriza() != null 
                        && !oficinaSelect.getCodOficinaAutoriza().trim().isEmpty()){
                    oficinaQueAutorizaraEditar.setCodOficina(oficinaSelect.getCodOficinaAutoriza());
                    Oficina oficinaAutoriza = oficinasDao.obtenerOficinaporId(oficinaSelect.getCodOficinaAutoriza());
                    if(oficinaAutoriza != null){
                        oficinaQueAutorizaraEditar.setDescripcion(oficinaAutoriza.getDescripcion());
                        oficinaQueAutorizaraEditar.setTipoOficina(oficinaAutoriza.getTipoOficina());
                    }
                }
                detallePage = false;
                editarPage = true;
                break;
            case "regresar_a_consultar":
                consultarOficinasFiltro();
                principalPage = true;
                editarPage = false;
                detallePage = false;
                break;
            case "regresar_a_detalle":
                principalPage = false;
                editarPage = false;
                detallePage = true;
                break;
            case "cancelar": 
                try {
                    FacesContext.getCurrentInstance().getExternalContext().redirect("consultarOficinas.xhtml");
                } catch (IOException ex) {
                    Logger.getLogger(AdministrarGrupos.class.getName()).log(Level.SEVERE, null, ex);
                }
                break;
        }
    }
    
     /**
     * Metodo que guarda los cambios realizados a la oficina y guarda la auditoria
     * de las modificaciones segun el campo editado
     * @throws java.lang.Exception
     */
    public void editarOficina() throws Exception {
        Oficina compare = oficinasDao.obtenerOficinaporId(oficinaSelect.getCodOficina());
        RequestContext context = RequestContext.getCurrentInstance();
         if(oficinaQueAutorizaraEditar != null && oficinaQueAutorizaraEditar.getCodOficina() != null){
            oficinaSelect.setCodOficinaAutoriza(oficinaQueAutorizaraEditar.getCodOficina());
        } else {
             oficinaSelect.setCodOficinaAutoriza(null);
         }
        boolean noActualizar = false;
        if(oficinaSelect.getCodOficinaAutoriza() != null){
            if(oficinaSelect.getCodOficinaAutoriza().equals(compare.getCodOficinaAutoriza())){
                noActualizar = true;
            }
        } else {
            if(compare.getCodOficinaAutoriza() == null){
                noActualizar = true;
            }
        }
        // Patrón para validar el email
        Pattern pattern = Pattern
                .compile("^[_A-Za-z0-9-\\+]+(\\.[_A-Za-z0-9-]+)*@[A-Za-z0-9-]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$");
        
        // Validación del correo recaudo
        if(oficinaSelect.getCorreo() != null
                && !oficinaSelect.getCorreo().trim().isEmpty()){
            
            String [] parts = oficinaSelect.getCorreo().split(";");
            List<String> listCorreo = Arrays.asList(parts);
            boolean correoInvalido = false;
            String strCorreoInvalido = "";
            for (String str : listCorreo) {
                Matcher mather = pattern.matcher(str);
                 if (!mather.find()) {
                     correoInvalido = true;
                     strCorreoInvalido = str;
                     break;
                }
            }
            if (correoInvalido) {
                 FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                    rb.getString("adminOficinas.msg.correoRecaudoInvalido")+": '"+ strCorreoInvalido+"'", ""));
                 return;
            }
        }
        // Validación del correo operaciones
        if(oficinaSelect.getCorreoOperaciones()!= null
                && !oficinaSelect.getCorreoOperaciones().trim().isEmpty()){
            
            String [] parts = oficinaSelect.getCorreoOperaciones().split(";");
            List<String> listCorreo = Arrays.asList(parts);
            boolean correoInvalido = false;
            String strCorreoInvalido = "";
            for (String str : listCorreo) {
                Matcher mather = pattern.matcher(str);
                 if (!mather.find()) {
                     correoInvalido = true;
                     strCorreoInvalido = str;
                     break;
                }
            }
            if (correoInvalido) {
                 FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                    rb.getString("adminOficinas.msg.correoOperacionesInvalido")+": '"+ strCorreoInvalido+"'", ""));
                 return;
            }
        }
        if (oficinaSelect.getDescripcion().equals(compare.getDescripcion())
            && noActualizar
            && oficinaSelect.getFuncionarioResponsable().equals(compare.getFuncionarioResponsable())
            && oficinaSelect.getCorreo().equals(compare.getCorreo())
            && oficinaSelect.getCorreoOperaciones().equals(compare.getCorreoOperaciones())
            && oficinaSelect.getPais().equals(compare.getPais())
            && oficinaSelect.getDepto().equals(compare.getDepto())
            && oficinaSelect.getMpio().equals(compare.getMpio())
            && oficinaSelect.getTipoOficina().equals(compare.getTipoOficina())) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                    rb.getString("adminOficinas.msg.noCambiosEdit")+" "+ oficinaSelect.getCodOficina(), ""));
        } else {
            oficinasDao.edit(oficinaSelect, oficinaSelect.getId());
            context.execute("PF('actualizado').show();");
        }
    }
    
    public String obtNombreMunicipio(){
        MunicipioDao mpioDao = new MunicipioDao();
        return mpioDao.obtNombreMpio(oficinaSelect.getPais().getCodPais(), 
                oficinaSelect.getDepto().getCodDepto(), oficinaSelect.getMpio());
    }
    
    public void limpiar(){
        oficinaQueAutorizaraEditar = new Oficina();
    }
    
    public void limpiarConsultar(){
        oficinaQueAutorizaConsultar = new Oficina();
    }
    
     public Oficina getOficina() {
        return oficina;
    }

    public void setOficina(Oficina oficina) {
        this.oficina = oficina;
    }
    
     public List<TipoOficina> getTipoDeOficina() {
        return tipoDeOficina;
    }

    public void setTipoDeOficina(List<TipoOficina> tipoDeOficina) {
        this.tipoDeOficina = tipoDeOficina;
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

    public boolean isDetallePage() {
        return detallePage;
    }

    public void setDetallePage(boolean detallePage) {
        this.detallePage = detallePage;
    }

    public String getDeptoOficina() {
        return deptoOficina;
    }

    public void setDeptoOficina(String deptoOficina) {
        this.deptoOficina = deptoOficina;
    }

    public String getMpioOficina() {
        return mpioOficina;
    }

    public void setMpioOficina(String mpioOficina) {
        this.mpioOficina = mpioOficina;
    }

    public String getPaisOficina() {
        return paisOficina;
    }

    public void setPaisOficina(String paisOficina) {
        this.paisOficina = paisOficina;
    }

    public Oficina getOficinaSelect() {
        return oficinaSelect;
    }

    public void setOficinaSelect(Oficina oficinaSelect) {
        this.oficinaSelect = oficinaSelect;
    }

    public String getCodOficina() {
        return codOficina;
    }

    public void setCodOficina(String codOficina) {
        this.codOficina = codOficina;
    }

    public List<Oficina> getOficinasFiltro() {
        return oficinasFiltro;
    }

    public void setOficinasFiltro(List<Oficina> oficinasFiltro) {
        this.oficinasFiltro = oficinasFiltro;
    }

    public String getConsultarCuales() {
        return consultarCuales;
    }

    public void setConsultarCuales(String consultarCuales) {
        this.consultarCuales = consultarCuales;
    }

    public List<Oficina> getOficinasFiltroDetalle() {
        return oficinasFiltroDetalle;
    }

    public void setOficinasFiltroDetalle(List<Oficina> oficinasFiltroDetalle) {
        this.oficinasFiltroDetalle = oficinasFiltroDetalle;
    }

    public Oficina getOficinaQueAutorizara() {
        oficinaQueAutorizara = new Oficina();
        if(oficinaSelect != null 
                && oficinaSelect.getCodOficinaAutoriza() != null 
                && !oficinaSelect.getCodOficinaAutoriza().trim().isEmpty()){
            oficinaQueAutorizara.setCodOficina(oficinaSelect.getCodOficinaAutoriza());
            Oficina oficinaAutoriza = oficinasDao.obtenerOficinaporId(oficinaSelect.getCodOficinaAutoriza());
            if(oficinaAutoriza != null){
                oficinaQueAutorizara.setDescripcion(oficinaAutoriza.getDescripcion());
                oficinaQueAutorizara.setTipoOficina(oficinaAutoriza.getTipoOficina());
                oficinaQueAutorizara.setFuncionarioResponsable(oficinaAutoriza.getFuncionarioResponsable());
            }
        }
        return oficinaQueAutorizara;
    }

    public void setOficinaQueAutorizara(Oficina oficinaQueAutorizara) {
        this.oficinaQueAutorizara = oficinaQueAutorizara;
    }

    public List<Oficina> getOficinas() {
        return oficinas;
    }

    public void setOficinas(List<Oficina> oficinas) {
        this.oficinas = oficinas;
    }

    public List<Oficina> getOficinasFiltroConsulta() {
        return oficinasFiltroConsulta;
    }

    public void setOficinasFiltroConsulta(List<Oficina> oficinasFiltroConsulta) {
        this.oficinasFiltroConsulta = oficinasFiltroConsulta;
    }

    public List<Oficina> getOficinasQueAutorizan() {
        return oficinasQueAutorizan;
    }

    public void setOficinasQueAutorizan(List<Oficina> oficinasQueAutorizan) {
        this.oficinasQueAutorizan = oficinasQueAutorizan;
    }

    public Oficina getOficinaQueAutorizaraEditar() {
        return oficinaQueAutorizaraEditar;
    }

    public void setOficinaQueAutorizaraEditar(Oficina oficinaQueAutorizaraEditar) {
        this.oficinaQueAutorizaraEditar = oficinaQueAutorizaraEditar;
    }

    public List<Oficina> getOficinasTodas() {
        return oficinasTodas;
    }

    public void setOficinasTodas(List<Oficina> oficinasTodas) {
        this.oficinasTodas = oficinasTodas;
    }

    public Oficina getOficinaQueAutorizaConsultar() {
        return oficinaQueAutorizaConsultar;
    }

    public void setOficinaQueAutorizaConsultar(Oficina oficinaQueAutorizaConsultar) {
        this.oficinaQueAutorizaConsultar = oficinaQueAutorizaConsultar;
    }

    public List<Oficina> getOficinasFiltroConsult() {
        return oficinasFiltroConsult;
    }

    public void setOficinasFiltroConsult(List<Oficina> oficinasFiltroConsult) {
        this.oficinasFiltroConsult = oficinasFiltroConsult;
    }
}
