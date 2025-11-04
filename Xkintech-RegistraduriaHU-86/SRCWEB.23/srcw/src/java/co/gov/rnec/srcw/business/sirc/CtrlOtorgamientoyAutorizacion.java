/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.sirc;

import co.gov.rnec.srcw.config.AuditoriaCtrl;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;

import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import java.util.List;
import java.util.Date;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.application.FacesMessage;
import javax.persistence.EntityManager;

/**
 * Clase control usada para las funciones de autorizar y otorgar registros en
 *
 * <p>Fecha Creación: 20/11/2013.
 * Fecha Modificacion: 18/01/2016 Sergio Andres Reyes Lopez
 * </p>
 *
 * @author Leonardo Herrera Rojas
 */
@ManagedBean
@ViewScoped
public class CtrlOtorgamientoyAutorizacion extends AbstractCtrl implements Serializable {

    private static final Logger LOG = Logger.getLogger(CtrlOtorgamientoyAutorizacion.class.getName());
    
    /** Estado RCx autorizado. */
    private static final String ESTADO_AUTORIZADO = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");
    
    /** Estado RCx otorgado */
    private static final String ESTADO_OTORGADO = PropertyGetter.getConfigProperty("ESTADO_OTORGADO");
    
    /** Identificador de tabla RCD en el modelo {@code SIRCANI:AUD_TABLA}. */
    private static final long ID_TABLA_RCD = Long.parseLong(PropertyGetter.getConfigProperty("ID_TABLA_RCD"));
    
    /** Identificador de tabla RCM en el modelo {@code SIRCANI:AUD_TABLA}. */
    private static final long ID_TABLA_RCM = Long.parseLong(PropertyGetter.getConfigProperty("ID_TABLA_RCM"));
    
    /** Identificador de tabla RCN en el modelo {@code SIRCANI:AUD_TABLA}. */
    private static final long ID_TABLA_RCN = Long.parseLong(PropertyGetter.getConfigProperty("ID_TABLA_RCN"));
    
    /** Identificador de la columna estado RCD en el modelo {@code SIRCANI:AUD_COLUMNA}. */
    private static final long ID_COLUMNA_ESTADO_RCD = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_ESTADO_RCD"));
    
    /** Identificador de la columna estado RCM en el modelo {@code SIRCANI:AUD_COLUMNA}. */
    private static final long ID_COLUMNA_ESTADO_RCM = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_ESTADO_RCM"));
    
    /** Identificador de la columna estado RCN en el modelo {@code SIRCANI:AUD_COLUMNA}. */
    private static final long ID_COLUMNA_ESTADO_RCN = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_ESTADO_RCN"));
    
    //Variable para definir el estado del proceso
    private String proceso;
    //Tipo de registro
    private Integer tipoRegistro = 0;
    //Tipo de consulta
    private Integer tipoConsulta = 1;
    //registros disponibles
    private List<ConsultaOtorgamientoyAutorizacion> listaRegistros;
    // Listado de Oficinas para filtrar
    private List<Oficina> listadoOficinas;
    // Registro seleccionado del listado de oficinas
    private List<String> selectedOficina;
    // Registros Filtrados
    private List<ConsultaOtorgamientoyAutorizacion> listaFiltrado;
    // Flag Mostrar Data Table
    private boolean mostrarTabla;
    // FLAG Mostrar Filtrar
    private boolean mostrarFiltro;

    //otras variables de control interno
    /**
     * PostConstructor del Controlador en el cual se inicializan los atributos
     * necesarios para que el controlador funcione correctamente.
     */
    @PostConstruct
    public void init() {

        this.proceso = "VL-1";
    }

    /*
     * Listar los registros segun los criteros de busqueda
     */
    public void listarRegistros() {
        String login = (String) super.getFromSession("login");
        Oficina oficina = (Oficina) super.getFromSession("oficina");
        Integer totalRegistros = 0;
        String sql;
        String tipos = "";

        this.listaRegistros = new ArrayList<ConsultaOtorgamientoyAutorizacion>();
        this.listaFiltrado = new ArrayList<ConsultaOtorgamientoyAutorizacion>();
        this.listadoOficinas = new ArrayList<Oficina>();
        this.mostrarTabla = false;
        this.mostrarFiltro = false;

        if (this.tipoRegistro == 0 || this.tipoRegistro == 1) {
            tipos += PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION") + ",";
            JpaGenericController<Rcd> jpaRcd =
                    new JpaGenericController<Rcd>(Rcd.class);

            EntityManager em = jpaRcd.getEntityManager();

            if (this.tipoConsulta == 1) {
                mostrarTabla = true;
                sql = "t.usuario = '" + login + "'";
                sql += " AND t.codOficinaRCD.codOficina = '" + oficina.getCodOficina() + "'";
            } else {
                mostrarFiltro = true;
                sql = "(t.codOficinaRCD.codOficina = '" + oficina.getCodOficina() + "'";
                sql += " OR t.codOficinaAutorizaRCD.codOficina = '" + oficina.getCodOficina() + "')";
            }

            List<Rcd> registros = (List<Rcd>) em.createQuery("Select t from Rcd t WHERE  t.estadoProceso.codEstados = '" + PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO") + "' AND " + sql)
                    .getResultList();


            for (int i = 0; i < registros.size(); i++) {
                totalRegistros = totalRegistros + 1;
                this.listaRegistros.add(new ConsultaOtorgamientoyAutorizacion(
                        totalRegistros,
                        registros.get(i).getIdRCD(),
                        registros.get(i).getSerial(),
                        registros.get(i).getFechaInscripcion(),
                        registros.get(i).getNombre1Fallecido() + " " + registros.get(i).getApellido1Fallecido(),
                        PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"),
                        registros.get(i).getTipoEventoRCx().getDescripcion(),
                        false,
                        false,
                        registros.get(i).getCodOficinaRCD().getCodOficina()+ " "+registros.get(i).getCodOficinaRCD().getDescripcion(),
                        registros.get(i).getNumDocIdentidadFallecido(),
                        registros.get(i).getCodOficinaRCD().getCodOficina()));
                this.listadoOficinas.add(registros.get(i).getCodOficinaRCD());
            }
        }

        if (this.tipoRegistro == 0 || this.tipoRegistro == 2) {
            tipos += PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO") + ",";
            JpaGenericController<Rcm> jpaRcm =
                    new JpaGenericController<Rcm>(Rcm.class);

            EntityManager em = jpaRcm.getEntityManager();

            if (this.tipoConsulta == 1) {
                mostrarTabla = true;
                sql = "t.usuario = '" + login + "'";
                sql += " AND t.codOficinaRCM.codOficina = '" + oficina.getCodOficina() + "'";
            } else {
                mostrarFiltro = true;
                sql = "t.codOficinaRCM.codOficina = '" + oficina.getCodOficina() + "'";
            }

            List<Rcm> registros = (List<Rcm>) em.createQuery("Select t from Rcm t WHERE  t.estadoProceso.codEstados = '" + PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO") + "' AND " + sql)
                    .getResultList();


            for (int i = 0; i < registros.size(); i++) {
                totalRegistros = totalRegistros + 1;
                this.listaRegistros.add(new ConsultaOtorgamientoyAutorizacion(
                        totalRegistros,
                        registros.get(i).getIdRCM(),
                        registros.get(i).getSerial(),
                        registros.get(i).getFechaInscripcion(),
                        registros.get(i).getPrimerNombreContrayente() + " " + registros.get(i).getPrimerApellidoContrayente() + " - " +
                        registros.get(i).getPrimerNombreDeLaContrayente() + " " + registros.get(i).getPrimerApellidoDeLaContrayente(),
                        PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"),
                        registros.get(i).getTipoEventoRCx().getDescripcion(),
                        false,
                        false,
                        registros.get(i).getCodOficinaRCM().getCodOficina()+ " "+ registros.get(i).getCodOficinaRCM().getDescripcion(),
                        registros.get(i).getNumDocContrayente()+"-"+registros.get(i).getNumDocDeLaContrayente(),
                        registros.get(i).getCodOficinaRCM().getCodOficina()));
                this.listadoOficinas.add(registros.get(i).getCodOficinaRCM());
            }
        }

        if (this.tipoRegistro == 0 || this.tipoRegistro == 3) {
            tipos += PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO") + ",";
            JpaGenericController<Rcn> jpaRcn =
                    new JpaGenericController<Rcn>(Rcn.class);

            EntityManager em = jpaRcn.getEntityManager();

            if (this.tipoConsulta == 1) {
                mostrarTabla = true;
                sql = "t.usuario = '" + login + "'";
                sql += " AND t.codOficina.codOficina = '" + oficina.getCodOficina() + "'";
            } else {
                mostrarFiltro = true;
                sql = "(t.codOficina.codOficina = '" + oficina.getCodOficina() + "'";
                sql += " OR t.codOficinaAutoriza.codOficina = '" + oficina.getCodOficina() + "')";
            }

            List<Rcn> registros = (List<Rcn>) em.createQuery("Select t from Rcn t WHERE  t.estadoProceso.codEstados = '" + PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO") + "' AND  " + sql)
                    .getResultList();


            for (int i = 0; i < registros.size(); i++) {
                totalRegistros = totalRegistros + 1;
                this.listaRegistros.add(new ConsultaOtorgamientoyAutorizacion(
                        totalRegistros,
                        registros.get(i).getIdRCN(),
                        registros.get(i).getSerial(),
                        registros.get(i).getFechaInscripcion(),
                        registros.get(i).getPrimerNombreInscrito() + " " + registros.get(i).getPrimerApellidoInscrito(),
                        PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"),
                        registros.get(i).getTipoEventoRCx().getDescripcion(),
                        false,
                        false,
                        registros.get(i).getCodOficina().getCodOficina()+" "+registros.get(i).getCodOficina().getDescripcion(),
                        registros.get(i).getNumeroDocIdentidadInscrito(),
                        registros.get(i).getCodOficina().getCodOficina()));
                this.listadoOficinas.add(registros.get(i).getCodOficina());
            }
        }
        
        procesarListadoOficinas();
        
        if (this.listaRegistros.size() == 0) {
            if (this.tipoConsulta == 1) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "otoaut.error.sinregistrosusu", FacesMessage.SEVERITY_ERROR, tipos, login);
                return;
            } else {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "otoaut.error.sinregistrosofi", FacesMessage.SEVERITY_ERROR, tipos, oficina.getDescripcion());
                return;
            }

        }
        
        pasarDatos();
        this.proceso = "VL-2";

    }

    public void grabarDatos() {
        String login = (String) super.getFromSession("login");
        LOG.log(Level.INFO, "Otorgamiento - {0} - Inicia.", login);
        
        AuditoriaCtrl auditoriaCtrl;
        JpaGenericController<Rcd> jpaRcd;
        JpaGenericController<Rcm> jpaRcm;
        JpaGenericController<Rcn> jpaRcn;
        
        try {
            Boolean errores = false;
            for (int i = 0; i < this.listaRegistros.size(); i++) {
                if (this.listaRegistros.get(i).getAutorizado() == true && this.listaRegistros.get(i).getOtorgado() == false) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "otoaut.error.autorizacion", FacesMessage.SEVERITY_ERROR, this.listaRegistros.get(i).getSerial(), this.listaRegistros.get(i).getTipoRegistro());
                    errores = true;
                }
            }
            
            if (errores == true) {
                return;
            }
            
            jpaRcd = new JpaGenericController<>(Rcd.class);
            jpaRcm = new JpaGenericController<>(Rcm.class);
            jpaRcn = new JpaGenericController<>(Rcn.class);
            
            auditoriaCtrl = new AuditoriaCtrl();

            for (int i = 0; i < this.listaRegistros.size(); i++) {
                if (this.listaRegistros.get(i).getAutorizado() == true || this.listaRegistros.get(i).getOtorgado() == true) {
                    
                    String valorAnterior = null;
                    String valorNuevo = null;
                    
                    long idTabla = 0;
                    long idColumna = 0;
                    long idRCx = 0;
                    
                    LOG.log(Level.INFO, "Otorgamiento - {0} - Toma Registro.", login);
                    try {
                        //grabar los datos de los RCD
                        if (this.listaRegistros.get(i).getTipoRegistro().equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"))) {
                            Rcd rcd = jpaRcd.find("Rcd.findByIdRCD", new String[]{"idRCD"}, this.listaRegistros.get(i).getIdRegistro());
                            
                            idTabla = ID_TABLA_RCD;
                            idColumna = ID_COLUMNA_ESTADO_RCD;
                            valorAnterior = rcd.getEstadoProceso().getCodEstados();
                            idRCx = rcd.getIdRCD();
                            
                            if (this.listaRegistros.get(i).getAutorizado() == true) {
                                valorNuevo = ESTADO_AUTORIZADO;
                            } else {
                                valorNuevo = ESTADO_OTORGADO;
                            }
                            
                            rcd.setEstadoProceso(new Estados(valorNuevo));
                            rcd.setUsuario(login);
                            rcd.setFechaYHoraGrabacion(new Date());
                            rcd.setIpUsuario(super.getIpClient());
                            
                            jpaRcd.update(
                                    rcd, 
                                    new String[]{"estadoProceso", "fechaYHoraGrabacion", "usuario", "ipUsuario"},
                                    rcd.getEstadoProceso(), 
                                    rcd.getFechaYHoraGrabacion(), 
                                    rcd.getUsuario(), 
                                    rcd.getIpUsuario()
                            );
                            
                            rcd = null;
                        }

                        //grabar los datos de los RCM
                        else if (this.listaRegistros.get(i).getTipoRegistro().equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))) {
                            Rcm rcm = jpaRcm.find("Rcm.findByIdRCM", new String[]{"idRCM"}, this.listaRegistros.get(i).getIdRegistro());
                            
                            idTabla = ID_TABLA_RCM;
                            idColumna = ID_COLUMNA_ESTADO_RCM;
                            valorAnterior = rcm.getEstadoProceso().getCodEstados();
                            idRCx = rcm.getIdRCM();
                            
                            if (this.listaRegistros.get(i).getAutorizado() == true) {
                                valorNuevo = ESTADO_AUTORIZADO;
                            } else {
                                valorNuevo = ESTADO_OTORGADO;
                            }
                            
                            rcm.setEstadoProceso(new Estados(valorNuevo));
                            rcm.setUsuario(login);
                            rcm.setFechaYHoraGrabacion(new Date());
                            rcm.setIpUsuario(super.getIpClient());
                            
                            jpaRcm.update(
                                    rcm, 
                                    new String[]{"estadoProceso", "fechaYHoraGrabacion", "usuario", "ipUsuario"},
                                    rcm.getEstadoProceso(), 
                                    rcm.getFechaYHoraGrabacion(), 
                                    rcm.getUsuario(), 
                                    rcm.getIpUsuario()
                            );
                            
                            rcm = null;
                        }

                        //grabar los datos de los RCM
                        else if (this.listaRegistros.get(i).getTipoRegistro().equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"))) {
                            Rcn rcn = jpaRcn.find("Rcn.findByIdRCN", new String[]{"idRCN"}, this.listaRegistros.get(i).getIdRegistro());
                            
                            idTabla = ID_TABLA_RCN;
                            idColumna = ID_COLUMNA_ESTADO_RCN;
                            valorAnterior = rcn.getEstadoProceso().getCodEstados();
                            idRCx = rcn.getIdRCN();
                            
                            if (this.listaRegistros.get(i).getAutorizado() == true) {
                                valorNuevo = ESTADO_AUTORIZADO;
                            } else {
                                valorNuevo = ESTADO_OTORGADO;
                            }
                            
                            rcn.setEstadoProceso(new Estados(valorNuevo));
                            rcn.setUsuario(login);
                            rcn.setFechaYHoraGrabacion(new Date());
                            rcn.setIpUsuario(super.getIpClient());
                            
                            jpaRcn.update(
                                    rcn, 
                                    new String[]{"estadoProceso", "fechaYHoraGrabacion", "usuario", "ipUsuario"},
                                    rcn.getEstadoProceso(), 
                                    rcn.getFechaYHoraGrabacion(), 
                                    rcn.getUsuario(), 
                                    rcn.getIpUsuario()
                            );
                            
                            rcn = null;
                        }
                        
                        if (valorAnterior != null && idTabla > 0 && idColumna > 0 && idRCx > 0) {
                            auditoriaCtrl.crearAuditoria(
                                    (SgrUsuario) super.getFromSession("usuario"), 
                                    valorAnterior, 
                                    valorNuevo, 
                                    idTabla, 
                                    idColumna, 
                                    idRCx
                            );
                        }
                    } finally {
                        valorNuevo = null;
                        valorAnterior = null;
                    }
                    
                    LOG.log(Level.INFO, "Otorgamiento - {0} - Termina Registro.", login);
                }
            }
            
            this.proceso = "VL-3";
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "otoaut.label.errorgrabar", FacesMessage.SEVERITY_ERROR);
        } finally {
            jpaRcn = null;
            jpaRcm = null;
            jpaRcd = null;
            
            auditoriaCtrl = null;
        }
        
        LOG.log(Level.INFO, "Otorgamiento - {0} - Finaliza.", login);
    }
    
    public void procesarListadoOficinas(){
        try{
            Set<Oficina> set = new LinkedHashSet<Oficina>(listadoOficinas);
            List<Oficina> listOf = new ArrayList<Oficina>();
            if(listadoOficinas != null){
                Iterator i = set.iterator();
                while(i.hasNext()){
                    listOf.add((Oficina)i.next());
                }
                listadoOficinas = listOf;
            }
            else{
                listadoOficinas = new ArrayList<Oficina>();
            }
        }catch(Exception e){
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "otoaut.error.sinregistrosofi", FacesMessage.SEVERITY_ERROR);
        }
    }
    
    public void filtrarOficina(){
        try{
            listaFiltrado.clear();
            for(String oficina: selectedOficina){
                for(ConsultaOtorgamientoyAutorizacion co: listaRegistros){
                    if(oficina.equals(co.getCodOficina())){
                        listaFiltrado.add(co);
                    }
                }
            }
            mostrarTabla = true;
        }catch(Exception e){
            listaFiltrado.clear();
        }
    }
    
    public void pasarDatos(){
        try{
            for(ConsultaOtorgamientoyAutorizacion co: listaRegistros){
                listaFiltrado.add(co);
            }
        }catch(Exception e){
            listaFiltrado = new ArrayList<ConsultaOtorgamientoyAutorizacion>();
        }
    }

    public String getProceso() {
        return proceso;
    }

    public void setProceso(String proceso) {
        this.proceso = proceso;
    }

    public Integer getTipoRegistro() {
        return tipoRegistro;
    }

    public void setTipoRegistro(Integer tipoRegistro) {
        this.tipoRegistro = tipoRegistro;
    }

    public Integer getTipoConsulta() {
        return tipoConsulta;
    }

    public void setTipoConsulta(Integer tipoConsulta) {
        this.tipoConsulta = tipoConsulta;
    }

    public List<ConsultaOtorgamientoyAutorizacion> getListaRegistros() {
        return listaRegistros;
    }

    public void setListaRegistros(List<ConsultaOtorgamientoyAutorizacion> listaRegistros) {
        this.listaRegistros = listaRegistros;
    }

    public List<Oficina> getListadoOficinas() {
        return listadoOficinas;
    }

    public void setListadoOficinas(List<Oficina> listadoOficinas) {
        this.listadoOficinas = listadoOficinas;
    }

    public List<String> getSelectedOficina() {
        return selectedOficina;
    }

    public void setSelectedOficina(List<String> selectedOficina) {
        this.selectedOficina = selectedOficina;
    }

    public List<ConsultaOtorgamientoyAutorizacion> getListaFiltrado() {
        return listaFiltrado;
    }

    public void setListaFiltrado(List<ConsultaOtorgamientoyAutorizacion> listaFiltrado) {
        this.listaFiltrado = listaFiltrado;
    }

    public boolean isMostrarTabla() {
        return mostrarTabla;
    }

    public void setMostrarTabla(boolean mostrarTabla) {
        this.mostrarTabla = mostrarTabla;
    }

    public boolean isMostrarFiltro() {
        return mostrarFiltro;
    }

    public void setMostrarFiltro(boolean mostrarFiltro) {
        this.mostrarFiltro = mostrarFiltro;
    }
    
    
    
}
