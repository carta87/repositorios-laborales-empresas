/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.asociararchivorcx.view;

import co.gov.rnec.srcw.model.DocumentoAntecedente;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.Utilidades;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpSession;
import org.primefaces.context.RequestContext;

/**
 * La clase <code>AsociarAntecedenteRcxView</code> representa y controla los componentes para realizar, deshacer y consultar
 * la vinculacion de un archivo documento antecedente a un registro civil segun el perfil del usuario logeado. 
 * <br>Fecha de creación: 09/12/2016
 * 
 * <p>Modificación:</p>
 * <ul>
 * <li>Se eliminaron lineas de código comentadas.</li>
 * </ul>
 * <p>José Polo - 2017-12-04.</p>
 * 
 * <p>Modificacion</p>
 * <ul>
 * <li>Se cambia el tipo del atributo {@link #grupoUsuario grupoUsuario} a {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}
 * junto con sus get y set</li>
 * <li>Se añade el atributo {@link #perfil perfil} junto con sus métodos get y set</li>
 * <li></li>
 * </ul>
 * <p>Jose Polo - 25/10/2018</p>
 * 
 * @author Jaime Aguilar
 */
@ManagedBean(name="asociarAntecedenteRcxView")
@ViewScoped
public class AsociarAntecedenteRcxView implements Serializable{
    
    private String tipoRcx;
    
    private String oficina;
    
    private String operacion;
    
    private String descDocAntecedente;
    
    private List<ArchivoAntecedenteRcxBean> docAntecedenteRcxList;
    
    private DocumentoAntecedente docAntecedente;
    
    private DocumentoAntecedente selectDocAntecedente;
    
    private ArchivoAntecedenteRcxBean selectedRcx;
    
    /**
     * Usuario logueado en el sistema.
     */
    private SgrUsuario grupoUsuario;
    
    /**
     * El perfil asociado a la opcion de menu (item).
     */
    private String perfil;
    
    @ManagedProperty("#{ctrlAsociarAntecedenteRcx}")
    private CtrlAsociarAntecedenteRcx antecedenteRcxService;

    private static final Logger log = Logger.getLogger(AsociarAntecedenteRcxView.class.getName());
    private static final ResourceBundle rb = ResourceBundle.getBundle(AbstractCtrl.MENSAJES_GLOBALES);
    
    /**
     * Método encargado de inicializar los componentes del ManagedBean
     * 
     * <p>Modificacion</p>
     * <ul>
     * <li>Ahora se obtiene la informacion del usuario desde la sesion.</li>
     * <li>Se carga el perfil asociado a la opcion de menu (item).</li>
     * </ul>
     * <p>Jose Polo - 25/10/2018</p>
     */
    @PostConstruct
    public void init() {
        if(log.isLoggable(Level.INFO)) log.info("*** Init AsociarAntecedenteRcxView *** ");
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
       
        oficina = (String) session.getAttribute("codoficina");    
        grupoUsuario = (SgrUsuario) session.getAttribute("usuario");
        String item = FacesContext.getCurrentInstance().getExternalContext()
                .getRequestParameterMap().get("item");
        perfil = Utilidades.getPerfil(grupoUsuario, item);
    }
    
    /**
     * Manejador de evento para el tipo de registro seleccionado
     * 
     * <p>Modificacion</p>
     * <p>Ahora se envia el perfil en ligar del grupo.</p>
     * <p>Jose Polo - 25/10/2018</p>
     * 
     */
    public void handleChangeTipoRcx(){
        if(log.isLoggable(Level.INFO)) log.info("*** handleChangeTipoRcx *** ");
        docAntecedenteRcxList = antecedenteRcxService.cargarTablaRegistroRcx(getTipoRcx(), Integer.valueOf(perfil), oficina);
        log.log(Level.INFO, "Size List: {0}", String.valueOf(docAntecedenteRcxList.size()));
    }
    
    /**
     * Busca el archivo documento antecedente que concuerde con el registro civil previamente seleccionado
     */
    public void buscarImagen(){
        setOperacion("AI");
        if(log.isLoggable(Level.INFO)) log.info("*** asociarImagen *** ");
        docAntecedente = null;
        docAntecedente =  antecedenteRcxService.cargarArchivoTransferido(getTipoRcx(), selectedRcx.getCodOficina(), selectedRcx.getTipoDocAntecedente().getCodTipoDocAntecedente());
        
        if(docAntecedente != null){
            descDocAntecedente = Utilidades.isEmptyOrNullable(docAntecedente.getTipoDocAntecedente().getDescripcion())? "---" : docAntecedente.getTipoDocAntecedente().getDescripcion();
            RequestContext.getCurrentInstance().execute("PF('dlgImgTransf').show();");
        }else{
            showErrorMessage(rb.getString("aimg.noEncontrada").concat(": ").concat(selectedRcx.getTipoDocAntecedente().getDescripcion()));
        }

    }
    
    /**
     * Asocia el archivo documento antecedente proporcionado por el metodo <code>buscarImagen</code> con el
     * registro civil previamente seleccionado, luego se actualiza el registro afectado
     * 
     * <p>Modificacion</p>
     * <p>Ahora se envia el perfil en ligar del grupo.</p>
     * <p>Jose Polo - 25/10/2018</p>
     * 
     */
    public void asociarImagen(){
        if(log.isLoggable(Level.INFO)) log.info("*** asociarImagen *** ");
        boolean success = Boolean.FALSE;
        if(docAntecedente != null){
            docAntecedente.setFechaDocVinculacion(new Date());
            docAntecedente.setIdRcx(selectedRcx.getIdRcx());
            success = antecedenteRcxService.asociarArchivoSeleccionado(docAntecedente);
            if(success){
                showInfoMessage(rb.getString("aimg.imgAsociada"));
                docAntecedenteRcxList.clear();
                selectedRcx.setImgAsociada(success);
                docAntecedenteRcxList = antecedenteRcxService.cargarTablaRegistroRcx(getTipoRcx(), Integer.valueOf(perfil), oficina);
            }
        }   
        if(log.isLoggable(Level.INFO)) log.log(Level.INFO, "Guardado? ={0}", success);
    }
    
    /**
     * Busca el documento archivo antecedente del registro civil seleccionado
     */
    public void consultarImagen(){
        setOperacion("CI");
        if(log.isLoggable(Level.INFO)) log.info("*** consultarImagen *** ");
        docAntecedente = null;
        System.out.println("selectedRcx.getIdRcx() = " +  selectedRcx.getIdRcx());
        docAntecedente =   antecedenteRcxService.cargarArchivoAsociado(selectedRcx.getIdRcx(),  tipoRcx);
        
        if(docAntecedente != null){
            descDocAntecedente = Utilidades.isEmptyOrNullable(docAntecedente.getTipoDocAntecedente().getDescripcion())? "---" : docAntecedente.getTipoDocAntecedente().getDescripcion();
            RequestContext.getCurrentInstance().execute("PF('dlgImgTransf').show();");
        }else{
            showErrorMessage(rb.getString("aimg.noEncontrada").concat(": ").concat(selectedRcx.getTipoDocAntecedente().getDescripcion()));
        }

    }
    
    /**
     * Elimina el documento archivo antecedente del registro civil seleccionado, posterior se actualiza el registro afectado
     * 
     * <p>Modificacion</p>
     * <p>Ahora se envia el perfil en ligar del grupo.</p>
     * <p>Jose Polo - 25/10/2018</p>
     * 
     */
    public void eliminarImagen() {
        setOperacion("EI");
        boolean success;

        success = antecedenteRcxService.eliminarArchivoAsociado(selectedRcx.getIdRcx(), tipoRcx);
        if (success) {
            showInfoMessage(rb.getString("aimg.imgEliminada"));
            docAntecedenteRcxList.clear();
            selectedRcx.setImgAsociada(Boolean.FALSE);
            docAntecedenteRcxList = antecedenteRcxService.cargarTablaRegistroRcx(getTipoRcx(), Integer.valueOf(perfil), oficina);
        }else{
            showErrorMessage("¡ERROR, Contacte con el administrador!");
        }
        if (log.isLoggable(Level.INFO)) {
            log.log(Level.INFO, "Eliminado? ={0}", success);
        }

    }
   
    
    /**
     * Muestra el popup con severidad error
     *
     * @param detail Detalle del error a mostrar
     */
    public void showErrorMessage(String detail) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, null, detail));
    }

    /**
     * Muestra el popup con severidad informacion
     *
     * @param detail Detalle del error a mostrar
     */
    public void showInfoMessage(String detail) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, null, detail));
    }

    /**
     * Muestra el popup con severidad advertencia
     *
     * @param detail Detalle del error a mostrar
     */
    public void showWarningMessage(String detail) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_WARN, null, detail));
    }

    public String getTipoRcx() {
        return tipoRcx;
    }

    public void setTipoRcx(String tipoRcx) {
        this.tipoRcx = tipoRcx;
    }

    public String getOficina() {
        return oficina;
    }

    public void setOficina(String oficina) {
        this.oficina = oficina;
    }

    public List<ArchivoAntecedenteRcxBean> getDocAntecedenteRcxList() {
        return docAntecedenteRcxList;
    }

    public void setDocAntecedenteRcxList(List<ArchivoAntecedenteRcxBean> docAntecedenteRcxList) {
        this.docAntecedenteRcxList = docAntecedenteRcxList;
    }

    public DocumentoAntecedente getDocAntecedente() {
        return docAntecedente;
    }

    public void setDocAntecedente(DocumentoAntecedente docAntecedente) {
        this.docAntecedente = docAntecedente;
    }

    public DocumentoAntecedente getSelectDocAntecedente() {
        return selectDocAntecedente;
    }

    public void setSelectDocAntecedente(DocumentoAntecedente selectDocAntecedente) {
        this.selectDocAntecedente = selectDocAntecedente;
    }

    public ArchivoAntecedenteRcxBean getSelectedRcx() {
        return selectedRcx;
    }

    public void setSelectedRcx(ArchivoAntecedenteRcxBean selectedRcx) {
        this.selectedRcx = selectedRcx;
    }

    public SgrUsuario getGrupoUsuario() {
        return grupoUsuario;
    }

    public void setGrupoUsuario(SgrUsuario grupoUsuario) {
        this.grupoUsuario = grupoUsuario;
    }

    public CtrlAsociarAntecedenteRcx getAntecedenteRcxService() {
        return antecedenteRcxService;
    }

    public void setAntecedenteRcxService(CtrlAsociarAntecedenteRcx antecedenteRcxService) {
        this.antecedenteRcxService = antecedenteRcxService;
    }

    public String getDescDocAntecedente() {
        return descDocAntecedente;
    }

    public void setDescDocAntecedente(String descDocAntecedente) {
        this.descDocAntecedente = descDocAntecedente;
    }

    public String getOperacion() {
        return operacion;
    }

    public void setOperacion(String operacion) {
        this.operacion = operacion;
    }

    public String getPerfil() {
        return perfil;
    }

    public void setPerfil(String perfil) {
        this.perfil = perfil;
    }

}
