/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.cucomunes;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.IMpioDao;
import co.gov.rnec.srcw.dataaccess.dao.MpioDao;
import co.gov.rnec.srcw.dataaccess.dao.OficinaAntiguaDao;
import co.gov.rnec.srcw.dataaccess.dao.OficinaDao;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Oficinaantiguo;
import java.io.Serializable;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import org.primefaces.event.data.FilterEvent;
import org.primefaces.model.LazyDataModel;

/**
 *
 * @author SIE-DEV
 */
@ManagedBean(name = "especificarOficinaBean")
@ViewScoped
public class EspecificarOficinaBean implements Serializable {

    /**
     * La oficina de registro seleccionada
     */
    private Oficina oficinaDeRegistro;

    /**
     * DAO que realiza consultas sobre la tabla oficina
     */
    private OficinaDao oficinaDao;

    /**
     * DAO que realiza consultas sobre la tabla oficinaAntiguo
     */
    private OficinaAntiguaDao oficinaAntiguaDao;

    /**
     * DAO que realiza las consultas sobre la tabla Mpio
     */
    private IMpioDao municipioDao;

    /**
     * DataModel que se encarga de la paginacion de las oficinas
     */
    private LazyDataModel<Oficina> oficinaDataModel;

    /**
     * Municipio de la oficina seleccionada
     */
    private Mpio municipioOficinaSeleccionada;

    /**
     * Listado para alimentar las oficinas
     */
    private List<Oficina> oficinaList;

    /**
     * Listado de oficinas filtradas
     */
    private List<Oficina> oficinasFiltradas;

    /**
     * Listado con los tipos de oficina aplicables a RCx
     */
    private String[] tiposOficina;

    /**
     * Inicializa las variables del bean actual
     */
    @PostConstruct
    public void init() {
        oficinaDao = new OficinaDao();
        oficinaAntiguaDao = new OficinaAntiguaDao();
        municipioDao = new MpioDao();
        oficinasFiltradas = null;
        alimentarTiposDeOficina();
        alimentarDataModel();
    }

    /**
     * Alimenta los tipos de oficina empleados para RCx
     */
    public void alimentarTiposDeOficina() {
        String[] tiposOficinaString = {PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"),
            PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"),
            PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"),
            PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"),
            PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO"),
            PropertyGetter.getConfigProperty("TIPO_OFICINA_PARROQUIA_O_IGLESIA")};
        tiposOficina = tiposOficinaString.clone();
    }

    public void alimentarDataModel() {
        oficinaDataModel = new OficinaDataModel(oficinaDao, oficinaAntiguaDao, tiposOficina);
    }

    /**
     * Metodo que se llama cuando se selecciona una opción del SelectOneMenu
     * "somOficinaRegistro"
     */
    public void listenerSomOficina() {
        //Buscar si la oficina seleccionada tiene una oficina antigua equivalente
        Oficinaantiguo oficinaAntigua = oficinaAntiguaDao.obtenerOficinaAntiguaEquivalente(oficinaDeRegistro);
        //Si tiene oficina antigua equivalente
        if (oficinaAntigua != null) {
            //Mostrar en pantalla la descripción de la oficina equivalente
            lanzarMensaje(FacesMessage.SEVERITY_INFO, "Oficina Antigua Equivalente", oficinaAntigua.getDescripcion());

        }
    }

    /**
     * Se encarga de lanzar un mensaje en la pantalla
     *
     * @param tipo El tipo de mensaje a lanzar
     * @param titulo El titulo del mensaje
     * @param mensaje El contenido del mensaje
     */
    public void lanzarMensaje(FacesMessage.Severity tipo, String titulo, String mensaje) {
        FacesMessage msg = new FacesMessage(tipo, titulo, mensaje);
        FacesContext.getCurrentInstance().addMessage("dtOficinas", msg);
    }

    public void validarOficinasAntiguas(FilterEvent evt) {
        if (oficinaAntiguaDao != null) {
            List<Oficinaantiguo> antiguas = oficinaAntiguaDao.traerOficinasLazyDataModel(0, 10, null, null, evt.getFilters());
            if (antiguas != null && !antiguas.isEmpty()) {
                for (Oficinaantiguo oa : antiguas) {
                    if (oa.getCodOficinaE() != null) {
                        List<Oficina> nuevasCodigoAntiguas = oficinaDao.buscarOficinaPorId(oa.getCodOficinaE());
                        if (nuevasCodigoAntiguas != null && !nuevasCodigoAntiguas.isEmpty()) {
                            for (Oficina o : nuevasCodigoAntiguas) {
                                String mensaje = "Ha digitado un código antiguo de oficina: " + oa.getCodOficina()
                                        + "; La consulta ha retornado la oficina con su nuevo código: " + o.getCodOficina();
                                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Información", mensaje);
                            }
                        }
                    }
                }
            }
        }
    }

    //<editor-fold defaultstate="collapsed" desc="Accesores y mutadores">
    public Oficina getOficinaDeRegistro() {
        return oficinaDeRegistro;
    }

    public void setOficinaDeRegistro(Oficina oficinaDeRegistro) {
        this.oficinaDeRegistro = oficinaDeRegistro;
    }

    public List<Oficina> getOficinasFiltradas() {
        return oficinasFiltradas;
    }

    public void setOficinasFiltradas(List<Oficina> oficinasFiltradas) {
        this.oficinasFiltradas = oficinasFiltradas;
    }

    public LazyDataModel<Oficina> getOficinaDataModel() {
        return oficinaDataModel;
    }

    public void setOficinaDataModel(LazyDataModel<Oficina> oficinaDataModel) {
        this.oficinaDataModel = oficinaDataModel;
    }

    public List<Oficina> getOficinaList() {
        return oficinaList;
    }

    public void setOficinaList(List<Oficina> oficinaList) {
        this.oficinaList = oficinaList;
    }

    public Mpio getMunicipioOficinaSeleccionada(Oficina oficina) {
        if (oficina != null && oficina.getMpio() != null
                && oficina.getDepto() != null && oficina.getPais() != null) {
            List<Mpio> mList = municipioDao.traerMunicipiosPorPaisDeptoMpio(oficina.getPais(), oficina.getDepto(), oficina.getMpio());
            if (mList != null && !mList.isEmpty()) {
                municipioOficinaSeleccionada = mList.get(0);
            }
            return municipioOficinaSeleccionada;
        } else {
            return new Mpio();
        }
    }

    public void setMunicipioOficinaSeleccionada(Mpio municipioOficinaSeleccionada) {
        this.municipioOficinaSeleccionada = municipioOficinaSeleccionada;
    }

    public String[] getTiposOficina() {
        return tiposOficina;
    }

    public void setTiposOficina(String[] tiposOficina) {
        this.tiposOficina = tiposOficina;
    }
    //</editor-fold>
}
