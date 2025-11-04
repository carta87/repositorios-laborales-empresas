/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.impresion;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Actacomplementaria;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.NotaRCTemp;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.OficinaMovilRcx;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.TipoRC;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.IOException;
import java.io.Serializable;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.persistence.EntityManager;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.query.JRJpaQueryExecuterFactory;
import org.hibernate.Session;
import org.hibernate.jdbc.Work;
import org.primefaces.context.RequestContext;

/**
 * 
 * Clase control usada para realizar el proceso de impresión de borrador de un
 * RCx.
 *
 * <p>
 * Fecha Creación: 25/07/2013.</p>
 *
 * <p>Modificacion</p>
 * <p>Se cambia el tipo del atributo {@link #usuario usuario} a {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}
 * </p>
 * 
 * <p>Jose Polo - 26/10/2018</p>
 * 
 * 
 * @author Leonardo Reyes D.
 */
@ManagedBean
@ViewScoped
public class CtrlImpresionBorrador extends AbstractCtrl implements Serializable {

    private static final long serialVersionUID = 1000L;

    /**
     * Filtro de impresión seleccionado por el usuario para imprimir.
     */
    private String filtro;

    /**
     * Tipo de registro civil seleccionado por el usuario para imprimir.
     */
    private String tipoRC;

    /**
     * Listado de tipos de registros civiles a usar en el proceso.
     */
    private List<TipoRC> tiposRC;

    /**
     * Indica si se debe redirigir el formulario para ir a la segunda fase del
     * proceso o no.
     */
    private Boolean fase2;

    /**
     * Indica que se debe presentar el listado de RCDs encontrados.
     */
    private Boolean mostrarRCD;

    /**
     * Indica que se debe presentar el listado de RCDs encontrados.
     */
    private Boolean mostrarRCM;

    /**
     * Indica que se debe presentar el listado de RCDs encontrados.
     */
    private Boolean mostrarRCN;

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
     * RCD seleccionado por el usuario para imprimir.
     */
    private Rcd rcdSeleccionado;

    /**
     * RCM seleccionado por el usuario para imprimir.
     */
    private Rcm rcmSeleccionado;

    /**
     * RCN seleccionado por el usuario para imprimir.
     */
    private Rcn rcnSeleccionado;

    /**
     * Indica si la impresión del borrador fue realizada de forma exitosa o no.
     */
    private String impresionExitoza;

    /**
     * Permite definir si se muestra el dialogo de firma digital
     */
    private boolean mostrarFirma = false;

    /**
     * Objeto para la presentación de mensajes al usuario.
     */
    private ResourceBundle mensajes;

    /**
     * Objeto usado para la construcción de los mensajes mostrados al usuario.
     */
    private MessageFormat formatter;

    /**
     * Objeto {@link co.gov.rnec.srcw.model.Oficina Oficina} con la información
     * de la oficinal a la cual pertenece el usuario.
     */
    private Oficina oficina;
    
    /**
     * Oficina original del usuario si esta asociado a una oficina marcada como movil.
     */
    private Oficina oficinaMovil;

    /**
     * Nombre de usuario que realiza el proceso de impresión.
     */
    private SgrUsuario usuario;

    /**
     * Cantidad de registros civiles por página a mostrar al usuario.
     */
    private Integer cantidadDeFilasMostrar;
    /**
     * Opcion seleccionada firma digital
     */
    private String opcionSelecionadaFirmaDigital;
    
    /** Indica si el usuario es de oficina movil. */
    private Boolean usuarioOficinaMovil;

    /**
     * <p>
     * Retorna el filtro de impresión a usar.</p>
     *
     * @return {@link #filtro}
     */
    public String getFiltro() {
        return filtro;
    }

    /**
     * <p>
     * Establece el filtro de impresión a usar</p>
     *
     * @param filtro filtro de impresión seleccionado por el usuario.
     */
    public void setFiltro(String filtro) {
        this.filtro = filtro;
    }

    /**
     * <p>
     * Retorna el tipo de registro civil a imprimir.</p>
     *
     * @return {@link #tipoRC}
     */
    public String getTipoRC() {
        return tipoRC;
    }

    /**
     * <p>
     * Establece el tipo de registro civil a imprimir.</p>
     *
     * @param tipoRC tipo de registro civil seleccionado por el usuario.
     */
    public void setTipoRC(String tipoRC) {
        this.tipoRC = tipoRC;
    }

    /**
     * <p>
     * Retorna el listado de los tipos de registros civiles a usar en el
     * proceso.</p>
     *
     * @return {@link #tiposRC}.
     */
    public List<TipoRC> getTiposRC() {
        return tiposRC;
    }

    /**
     * <p>
     * Retorna si se debe redirigir el proceso a la segunda fase o no.</p>
     *
     * @return {@link #fase2}
     */
    public Boolean getFase2() {
        return fase2;
    }

    /**
     * <p>
     * Retorna el listado de registros civiles de nacimiento encontrados con el
     * filtro seleccionado por el usuario.</p>
     *
     * @return {@link #listadoRcd}.
     */
    public List<Rcd> getListadoRcd() {
        return listadoRcd;
    }

    /**
     * <p>
     * Retorna el listado de registros civiles de matrimonio encontrados con el
     * filtro seleccionado por el usuario.</p>
     *
     * @return {@link #listadoRcm}.
     */
    public List<Rcm> getListadoRcm() {
        return listadoRcm;
    }

    /**
     * <p>
     * Retorna el listado de registros civiles de nacimiento encontrados con el
     * filtro seleccionado por el usuario.</p>
     *
     * @return {@link #listadoRcn}.
     */
    public List<Rcn> getListadoRcn() {
        return listadoRcn;
    }

    /**
     * <p>
     * Retorna el RCD seleccionado por el usuario.</p>
     *
     * @return {@link #rcdSeleccionado}.
     */
    public Rcd getRcdSeleccionado() {
        return rcdSeleccionado;
    }

    /**
     * <p>
     * Establece el RCD seleccionado.</p>
     *
     * @param rcdSeleccionado RCD seleccionado por el usuario.
     */
    public void setRcdSeleccionado(Rcd rcdSeleccionado) {
        this.rcdSeleccionado = rcdSeleccionado;
    }

    /**
     * <p>
     * Retorna el RCM seleccionado por el usuario.</p>
     *
     * @return {@link #rcmSeleccionado}.
     */
    public Rcm getRcmSeleccionado() {
        return rcmSeleccionado;
    }

    /**
     * <p>
     * Establece el RCM seleccionado.</p>
     *
     * @param rcmSeleccionado RCM seleccionado por el usuario.
     */
    public void setRcmSeleccionado(Rcm rcmSeleccionado) {
        this.rcmSeleccionado = rcmSeleccionado;
    }

    /**
     * <p>
     * Retorna el RCN seleccionado por el usuario.</p>
     *
     * @return {@link #rcnSeleccionado}.
     */
    public Rcn getRcnSeleccionado() {
        return rcnSeleccionado;
    }

    /**
     * <p>
     * Establece el RCN seleccionado.</p>
     *
     * @param rcnSeleccionado RCN seleccionado por el usuario.
     */
    public void setRcnSeleccionado(Rcn rcnSeleccionado) {
        this.rcnSeleccionado = rcnSeleccionado;
    }

    /**
     * <p>
     * Retorna si se presenta o no el listado de RCDs.</p>
     *
     * @return {@link #mostrarRCD}.
     */
    public Boolean getMostrarRCD() {
        return mostrarRCD;
    }

    /**
     * <p>
     * Retorna si se presenta o no el listado de RCMs.</p>
     *
     * @return {@link #mostrarRCM}.
     */
    public Boolean getMostrarRCM() {
        return mostrarRCM;
    }

    /**
     * <p>
     * Retorna si se presenta o no el listado de RCNs.</p>
     *
     * @return {@link #mostrarRCN}.
     */
    public Boolean getMostrarRCN() {
        return mostrarRCN;
    }

    /**
     * <p>
     * Retorna si la impresión se realizo de forma exitosa o no.</p>
     *
     * @return {@link #impresionExitoza}.
     */
    public String getImpresionExitoza() {
        return impresionExitoza;
    }

    /**
     * <p>
     * Establece si la impresión se realizo de forma exitosa o no.</p>
     *
     * @param impresionExitoza S para indicar que la impresión fue exitosa, N en
     * caso contrario.
     */
    public void setImpresionExitoza(String impresionExitoza) {
        this.impresionExitoza = impresionExitoza;
    }

    /**
     * <p>
     * Retorna la cantidad de registros civiles a mostrar por página.</p>
     *
     * @return {@link #cantidadDeFilasMostrar}.
     */
    public Integer getCantidadDeFilasMostrar() {
        return cantidadDeFilasMostrar;
    }

    /**
     * 
     * Inicializa los atributos del control necesarios para la generación del
     * formulario de impresión.
     * 
     * <p>
     * Modificacion</p>
     * <p>
     * La informacion del usuario ahora se obtiene desde la sesion</p>
     *
     * <p>
     * Jose Polo - 26/10/2018</p>
     */
    @PostConstruct
    private void buildCtrl() {
        this.fase2 = Boolean.FALSE;
        this.mostrarRCD = Boolean.FALSE;
        this.mostrarRCM = Boolean.FALSE;
        this.mostrarRCN = Boolean.FALSE;
        this.tipoRC = "";
        this.filtro = "";
        this.cantidadDeFilasMostrar = Integer.parseInt(PropertyGetter.getConfigProperty("tabla.filas"));

        String idioma = (String) super.getFromSession("language");

        if (idioma == null || idioma.isEmpty()) {
            idioma = PropertyGetter.getConfigProperty("IDIOMA_BASE");
        }

        Locale currentLocale = new Locale(idioma);
        mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
        formatter = new MessageFormat("", currentLocale);

        TipoRC t;
        tiposRC = new ArrayList<TipoRC>();

        t = new TipoRC(Rcd.class.getSimpleName(), mensajes.getString("tiporc.label.rcd"));
        tiposRC.add(t);

        t = new TipoRC(Rcm.class.getSimpleName(), mensajes.getString("tiporc.label.rcm"));
        tiposRC.add(t);

        t = new TipoRC(Rcn.class.getSimpleName(), mensajes.getString("tiporc.label.rcn"));
        tiposRC.add(t);

        oficina = (Oficina) this.getFromSession("oficina");
        
        if (this.getFromSession("oficinaMovilOriginal") != null) {
            usuarioOficinaMovil = true;
            oficinaMovil = (Oficina) this.getFromSession("oficinaMovilOriginal");
        } else {
            usuarioOficinaMovil = false;
            oficinaMovil = null;
        }
        
        usuario = (SgrUsuario)this.getFromSession("usuario");
    }

    /**
     * <p>
     * Busca los registros civiles existentes de acuerdo a la selección del
     * usuario en el tipo de estos y el filtro.</p>
     *
     * Modificado: identificar los registros de nacimiento que deben tener acta
     * complementaria a fin de validar si existencia
     *
     * Leonardo Herrera Rojas - 28-01-2017
     *
     *
     * @return null.
     */
    public String buscarRegistrosRCx() {
        this.fase2 = Boolean.FALSE;
        String eventoInscripcion = "IN";
        String eventoReemplazo = "RS";
        try {
            boolean hayRegistros = true;
            String nombreTipoRC = "";
            listadoRcd = null;
            listadoRcm = null;
            listadoRcn = null;

            this.mostrarRCD = Boolean.FALSE;
            this.mostrarRCM = Boolean.FALSE;
            this.mostrarRCN = Boolean.FALSE;

            Estados estadoGrabado = new Estados(PropertyGetter.getConfigProperty("ESTADO_GRABADO"));

            if (tipoRC.equals(Rcd.class.getSimpleName())) {
                nombreTipoRC = mensajes.getString("tiporc.label.rcd");

                JpaGenericController<Rcd> dao = new JpaGenericController<Rcd>(Rcd.class);
                
                try {
                    if (filtro.equals("U")) {
                        listadoRcd = dao.findQuery("Rcd.findByOficinaUsuarioEstado",
                                new String[]{"oficina", "usuario", "estadoProceso", "eventos"},
                                oficina, usuario.getLogin(), estadoGrabado,
                                Arrays.asList(new String[]{PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO")}));
                    } else {
                        listadoRcd = dao.findQuery("Rcd.findByOficinaEstado",
                                new String[]{"oficina", "estadoProceso"},
                                oficina, estadoGrabado);
                    }
                } finally {
                    dao = null;
                }

                if (listadoRcd == null || listadoRcd.isEmpty()) {
                    hayRegistros = false;
                } else {
                    this.mostrarRCD = Boolean.TRUE;
                }
            } else if (tipoRC.equals(Rcm.class.getSimpleName())) {
                nombreTipoRC = mensajes.getString("tiporc.label.rcm");

                JpaGenericController<Rcm> dao = new JpaGenericController<Rcm>(Rcm.class);
                
                try {
                    if (filtro.equals("U")) {
                        listadoRcm = dao.findQuery("Rcm.findByOficinaUsuarioEstado",
                                new String[]{"oficina", "usuario", "estadoProceso", "eventos"},
                                oficina, usuario.getLogin(), estadoGrabado,
                                Arrays.asList(new String[]{PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO")}));
                    } else {
                        listadoRcm = dao.findQuery("Rcm.findByOficinaEstado",
                                new String[]{"oficina", "estadoProceso"},
                                oficina, estadoGrabado);
                    }
                } finally {
                    dao = null;
                }

                if (listadoRcm == null || listadoRcm.isEmpty()) {
                    hayRegistros = false;
                } else {
                    this.mostrarRCM = Boolean.TRUE;
                }
            } else if (tipoRC.equals(Rcn.class.getSimpleName())) {
                nombreTipoRC = mensajes.getString("tiporc.label.rcn");

                JpaGenericController<Rcn> dao = new JpaGenericController<>(Rcn.class);
                JpaGenericController<OficinaMovilRcx> daoMovil;
                
                try {
                    if (filtro.equals("U")) {
                        listadoRcn = dao.findQuery("Rcn.findByOficinaUsuarioEstado",
                                new String[]{"oficina", "usuario", "estadoProceso", "eventos"},
                                oficina, usuario.getLogin(), estadoGrabado,
                                Arrays.asList(new String[]{PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO")}));
                    } else {
                        listadoRcn = dao.findQuery("Rcn.findByOficinaEstado",
                                new String[]{"oficina", "estadoProceso"},
                                oficina, estadoGrabado);
                        
                        
                        //Si la oficina tiene moviles a cargo, no debe mostrar los creados desde las oficinas moviles
                        //Si el usuario es de oficina movil, se deben eliminar los registros no creados en la movil
                        if (oficina.isTieneMovil() || usuarioOficinaMovil) {
                            daoMovil = new JpaGenericController<>(OficinaMovilRcx.class);
                            Iterator<Rcn> i = listadoRcn.iterator();
                            List<OficinaMovilRcx> datos;
                            Rcn r;
                            
                            while(i.hasNext()) {
                                try {
                                    r = i.next();
                                    
                                    if (oficina.isTieneMovil() && !usuarioOficinaMovil) {
                                        datos = daoMovil.findQuery(
                                                "OficinaMovilRcx.findByRCX", 
                                                new String[] {"tipoRCX", "idRegistroCivil"}, 
                                                tipoRC, r.getIdRCN().longValue()
                                        );

                                        if (datos != null && !datos.isEmpty()) {
                                            i.remove();
                                        }
                                    } else if (usuarioOficinaMovil) {
                                        datos = daoMovil.findQuery(
                                                "OficinaMovilRcx.findByOficinaRCX", 
                                                new String[] {"codOficinaMovil", "tipoRCX", "idRegistroCivil"}, 
                                                oficinaMovil.getCodOficina(), tipoRC, r.getIdRCN().longValue()
                                        );
                                        
                                        if (datos == null || datos.isEmpty()) {
                                            i.remove();
                                        }
                                    }
                                    
                                } finally {
                                    r = null;
                                    datos = null;
                                }
                            }
                        }
                    }
                } finally {
                    dao = null;
                    daoMovil = null;
                }
                
                if (listadoRcn == null || listadoRcn.isEmpty()) {
                    hayRegistros = false;
                } else {
                    JpaGenericController jpaActa = new JpaGenericController<Actacomplementaria>(Actacomplementaria.class);
                    for (int i = 0; i < listadoRcn.size(); i++) {
                        if (listadoRcn.get(i).getTipoEventoRCx().getCodTipoEventoRCx().equals(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"))
                                && listadoRcn.get(i).getTipoFiliacion().getCodTipoFiliacion().toString().equals(PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_NO_RECONOCIDO"))) {
                            //verificar si requiere acta complementaria 
                            List<Actacomplementaria> listaActa = jpaActa.findQuery("Actacomplementaria.findByIdRCN",
                                    new String[]{"idRCN"},
                                    listadoRcn.get(i).getIdRCN());
                            if (listaActa == null || listaActa.isEmpty()) {
                                listadoRcn.get(i).setRequireActaComplementaria(Boolean.TRUE);
                            }
                        }
                    }
                    this.mostrarRCN = Boolean.TRUE;
                }
            } else {
                this.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "impresion.error.rc.indefinido",
                        FacesMessage.SEVERITY_ERROR);
            }

            if (!hayRegistros) {
                this.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        filtro.equals("U") ? "impresion.sindatos.usuario" : "impresion.sindatos.oficina",
                        FacesMessage.SEVERITY_ERROR, nombreTipoRC,
                        filtro.equals("U") ? usuario.getNombre() : oficina.getDescripcion());
                return null;
            } else {
                this.fase2 = Boolean.TRUE;
            }
        } catch (Exception e) {
            this.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "impresion.error.busqueda",
                    FacesMessage.SEVERITY_ERROR, e.getMessage());

            Logger.getLogger(CtrlImpresionBorrador.class.getName()).log(Level.SEVERE, "buscarRegistrosRCx", e);
        }

        return null;
    }

    /**
     * <p>
     * Genera el archivo borrador a imprimir del registro civil
     * seleccionado.</p>
     * 
     * <p>
     * Modificación</p>
     * <p>
     * HU-91 se retira la nota de corrección de sexo para la visualización del registro 
     * cuando el registro sea RCN</p>
     * <p>
     * Autor: David Santana - 28/11/2023.</p>
     */
    public void imprimir() {
        List<NotaRCTemp> notasRC = new ArrayList<NotaRCTemp>();
        NotaRCTemp notaRC;

        try {
            List<Notas> notas = null;

            final Integer idRC;
            final String idParam;
            final String reportPath;
            final String quienAutoriza;
            final String notasString;
            final String serialParameter;
            String serialTemp = "";
            //Se busca el registro al cual se imprimira para optener las notas.
            if (tipoRC.equals(Rcd.class.getSimpleName())) {

                idRC = this.rcdSeleccionado.getIdRCD();

                if (this.rcdSeleccionado != null && this.rcdSeleccionado.getNotas() != null) {
                    notas = NotaParser.stringToNotas(this.rcdSeleccionado.getNotas());
                }

                idParam = "idRC";

                if (PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION").equalsIgnoreCase(this.rcdSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx())
                        || PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL").equalsIgnoreCase(this.rcdSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx())) {
                    reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/BorradorRCD.jasper");
                    quienAutoriza = null;
                } else {
                    reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/BorradorRCD_PG.jasper");
                    quienAutoriza = this.rcdSeleccionado.getNombresFuncionarioAutoriza() != null
                            ? this.rcdSeleccionado.getNombresFuncionarioAutoriza()
                            : "";
                    serialTemp = this.rcdSeleccionado.getSerial() != null ? this.rcdSeleccionado.getSerial() : "";
                }
            } else if (tipoRC.equals(Rcm.class.getSimpleName())) {

                idRC = this.rcmSeleccionado.getIdRCM();

                if (this.rcmSeleccionado != null && this.rcmSeleccionado.getNotas() != null) {
                    notas = NotaParser.stringToNotas(this.rcmSeleccionado.getNotas());
                }

                idParam = "idRCM";

                if (PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION").equalsIgnoreCase(this.rcmSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx())
                        || PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL").equalsIgnoreCase(this.rcmSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx())) {
                    reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/BorradorRCM.jasper");
                    quienAutoriza = null;
                } else {
                    reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/BorradorRCM_PG.jasper");
                    quienAutoriza = this.rcmSeleccionado.getFuncionarioQueAutoriza() != null
                            ? this.rcmSeleccionado.getFuncionarioQueAutoriza()
                            : "";
                    serialTemp = this.rcmSeleccionado.getSerial() != null ? this.rcmSeleccionado.getSerial() : "";
                }
            } else if (tipoRC.equals(Rcn.class.getSimpleName())) {

                idRC = this.rcnSeleccionado.getIdRCN();

                if (this.rcnSeleccionado != null && this.rcnSeleccionado.getNotas() != null) {
                    notas = NotaParser.stringToNotas(this.rcnSeleccionado.getNotas());
                }

                idParam = "idRCN";

                if (PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION").equalsIgnoreCase(this.rcnSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx())
                        || PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL").equalsIgnoreCase(this.rcnSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx())) {
                    reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/BorradorRCN.jasper");
                    quienAutoriza = null;
                } else {
                    reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/BorradorRCN_PG.jasper");
                    quienAutoriza = this.rcnSeleccionado.getNombreFuncionarioAutoriza() != null
                            ? this.rcnSeleccionado.getNombreFuncionarioAutoriza()
                            : "";
                    serialTemp = this.rcnSeleccionado.getSerial() != null ? this.rcnSeleccionado.getSerial() : "";
                }
            } else {
                idRC = 0;

                this.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "impresion.error.rc.indefinido",
                        FacesMessage.SEVERITY_ERROR);

                return;
            }

            if (notas != null) {
                for (Notas n : notas) {
                    notaRC = new NotaRCTemp();
                    notaRC.setIdRC(idRC);
                    notaRC.setTipoRC(tipoRC.toUpperCase());
                    notaRC.setCodNota(n);
                    notaRC.setFechaRegistro(DateOperations.getFecha(n.getFechaDeRegistro(), DateOperations.DATE_FORMAT_DD_MM_YYYY));

                    if (PropertyGetter.getConfigProperty("NOTA_REEMPLAZO").equals(String.valueOf(n.getCodNota()))) {
                        String[] descr = n.getDescripcionUsuario().split(PropertyGetter.getConfigProperty("TEXTO_REEMPLAZO_SEPARADOR"));

                        String fecha = DateOperations.getConvertFechaYYYYMMDD(descr[3],
                                DateOperations.DATE_FORMAT_DDMMYYYY,
                                DateOperations.DATE_FORMAT_DD_MM_YYYY);

                        n.setDescripcionUsuario(n.getDescripcionUsuario().replace(descr[3], fecha));
                    }

                    notaRC.setDescripcionUsuario(n.getDescripcionUsuario());

                    notasRC.add(notaRC);
                }
            }
            //HU-91 Inicio
            if (notas != null && tipoRC.equals(Rcn.class.getSimpleName())) {
                Iterator<Notas> iterator = notas.iterator();
                while (iterator.hasNext()) {
                    Notas n = iterator.next();
                    if (n.getCodNota().equals(Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_CORRECCION_SEXO")))) {
                        iterator.remove();
                    }

                }
            }
            //HU-91 Fin
            if (notas != null) {

                Iterator<Notas> recorrer = notas.iterator();

                boolean notaRemovida = false;
                boolean notaRemovida2 = false;
                boolean notaRemovida3 = false;

                while (recorrer.hasNext()) {
                    Notas n = recorrer.next();
                    if (PropertyGetter.getConfigProperty("EXCLUIR_NOTAS_CERTIFICADOS").contains("," + n.getCodNota() + ",")) {
                        recorrer.remove();
                        notaRemovida = true;
                    }
                }

                recorrer = notas.iterator();
                while (recorrer.hasNext()) {
                    Notas n = recorrer.next();
                    if (notaRemovida && (PropertyGetter.getConfigProperty("EXCLUIR_NOTA_ADICIONAL").equals("" + n.getCodNota()))) {
                        recorrer.remove();
                        notaRemovida2 = true;
                    }
                }

                if (notaRemovida2 == false) {

                    recorrer = notas.iterator();
                    while (recorrer.hasNext()) {
                        Notas n = recorrer.next();
                        if (PropertyGetter.getConfigProperty("EXCLUIR_NOTA_ADICIONAL").equals("" + n.getCodNota())) {
                            notaRemovida3 = true;
                        }
                    }

                    recorrer = notas.iterator();
                    while (recorrer.hasNext()) {
                        Notas n = recorrer.next();
                        if (notaRemovida3 && (PropertyGetter.getConfigProperty("EXCLUIR_NOTAS_CERTIFICADOS_2").contains("," + n.getCodNota() + ","))) {
                            recorrer.remove();
                        }
                    }

                }
            }
            // Asignacion serial (Para el caso dePostGrabacion)
            serialParameter = serialTemp;
            // Notas que se mostraran en el reporte
            String cadenaNotas = NotaParser.obtenerNotasString(notas);

            Map<String, String> aReemplazar = new HashMap<String, String>();
            aReemplazar.put(mensajes.getString("rercd.label.otrocom"), "OTRO");
            aReemplazar.put(mensajes.getString("rercd.label.otrmotre"), "OTRO MR");
            notasString = NotaParser.reemplazarDescripcionNotas(cadenaNotas, aReemplazar);

            JpaGenericController<NotaRCTemp> daoNotaRCTemp = new JpaGenericController<NotaRCTemp>(NotaRCTemp.class);

            if (!notasRC.isEmpty()) {
                Map<String, Object> params = new HashMap<String, Object>();
                params.put("tipoRC", this.tipoRC);
                params.put("idRC", idRC);

                daoNotaRCTemp.destroyElements("NotaRCTemp.delByRC", params);
            }

            daoNotaRCTemp.create(notasRC);

            JpaGenericController dao = new JpaGenericController(null);
            final EntityManager em = dao.getEntityManager();

            Session hibernateSession = em.unwrap(Session.class);

            hibernateSession.doWork(new Work() {
                @Override
                public void execute(Connection c) throws SQLException {
                    try {
                        Map parameters = new HashMap();
                        parameters.put(JRJpaQueryExecuterFactory.PARAMETER_JPA_ENTITY_MANAGER, em);
                        parameters.put("NOTAS_STRING", notasString);
                        parameters.put(idParam, idRC);
                        parameters.put("PARAM_SERIAL", serialParameter);

                        if (quienAutoriza != null) {
                            parameters.put("QUIEN_AUTORIZA", quienAutoriza);
                        }
                            System.out.println(parameters);
                                        JasperPrint print = JasperFillManager.fillReport(reportPath, parameters, c);

                        HttpServletResponse httpServletResponse
                                = (HttpServletResponse) FacesContext.getCurrentInstance().getExternalContext().getResponse();

                        httpServletResponse.setContentType("application/pdf");
                        httpServletResponse.addHeader("Content-disposition", "attachment; filename=\"BorradorRC.pdf\"");

                        ServletOutputStream servletOutputStream = httpServletResponse.getOutputStream();

                        JasperExportManager.exportReportToPdfStream(print, servletOutputStream);

                        servletOutputStream.flush();
                        servletOutputStream.close();

                        FacesContext.getCurrentInstance().responseComplete();
                    } catch (JRException ex) {
                        Logger.getLogger(CtrlImpresionBorrador.class.getName()).log(Level.SEVERE, null, ex);
                    } catch (IOException ex) {
                        Logger.getLogger(CtrlImpresionBorrador.class.getName()).log(Level.SEVERE, null, ex);
                    }
                }
            });

            if (!notasRC.isEmpty()) {
                Map<String, Object> params = new HashMap<String, Object>();
                params.put("tipoRC", this.tipoRC);
                params.put("idRC", idRC);

                daoNotaRCTemp.destroyElements("NotaRCTemp.delByRC", params);
            }
        } catch (Exception e) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.error.impresion", FacesMessage.SEVERITY_ERROR, e.getMessage());
            Logger.getLogger(CtrlImpresionBorrador.class.getName()).log(Level.SEVERE, "Imprimir borrador", e);
        }
    }

    //Validsar acta complementaria
    public void validarActaComplementaria() {
        validarFirmaDigital();
        RequestContext context = RequestContext.getCurrentInstance();
        context.addCallbackParam("requiereActa", rcnSeleccionado.getRequireActaComplementaria());
    }

    public void validarFirmaDigital() {
        if (tipoRC.equals(Rcd.class.getSimpleName())) {
            mostrarFirma = "IN".equals(rcdSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx())
                    || "RS".equals(rcdSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx());
        } else if (tipoRC.equals(Rcm.class.getSimpleName())) {
            mostrarFirma = "IN".equals(rcmSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx())
                    || "RS".equals(rcmSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx());
        } else if (tipoRC.equals(Rcn.class.getSimpleName())) {
            mostrarFirma = "IN".equals(rcnSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx())
                    || "RS".equals(rcnSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx());
        }
    }

    /**
     * <p>
     * Actualiza el registro civil impreso cuando este se imprimió de forma
     * exitosa.</p>
     */
    public void actualizarRegistro() {
        try {
            RequestContext context = RequestContext.getCurrentInstance();

            FacesMessage msg = null;
            boolean actualizado = false;

            if (this.impresionExitoza == null || this.impresionExitoza.isEmpty()
                    || (!this.impresionExitoza.equals("N") && !this.impresionExitoza.equals("S"))) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.requerido.imprimio", FacesMessage.SEVERITY_ERROR);
            } else if (this.impresionExitoza.equals("S")) {
                if (this.tipoRC.equals(Rcd.class.getSimpleName())) {
                    JpaGenericController<Rcd> dao = new JpaGenericController<Rcd>(Rcd.class);

                    if (this.rcdSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"))
                            || this.rcdSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"))) {
                        this.rcdSeleccionado.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO")));
                    }
                    this.rcdSeleccionado.setFechaYHoraGrabacion(new Date());
                    this.rcdSeleccionado.setUsuario(super.getUserLogin());
                    this.rcdSeleccionado.setIpUsuario(super.getIpClient());

                    this.rcdSeleccionado = dao.edit(this.rcdSeleccionado);

                    actualizado = this.rcdSeleccionado != null ? true : false;

                    if (actualizado) {
                        this.listadoRcd.remove(this.rcdSeleccionado);

                        this.rcdSeleccionado = null;
                    }
                } else if (this.tipoRC.equals(Rcm.class.getSimpleName())) {
                    JpaGenericController<Rcm> dao = new JpaGenericController<Rcm>(Rcm.class);

                    if (this.rcmSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"))
                            || this.rcmSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"))) {
                        this.rcmSeleccionado.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO")));
                    }
                    this.rcmSeleccionado.setFechaYHoraGrabacion(new Date());
                    this.rcmSeleccionado.setUsuario(super.getUserLogin());
                    this.rcmSeleccionado.setIpUsuario(super.getIpClient());

                    this.rcmSeleccionado = dao.edit(this.rcmSeleccionado);

                    actualizado = this.rcmSeleccionado != null ? true : false;

                    if (actualizado) {
                        this.listadoRcm.remove(this.rcmSeleccionado);

                        this.rcmSeleccionado = null;
                    }
                } else if (this.tipoRC.equals(Rcn.class.getSimpleName())) {
                    JpaGenericController<Rcn> dao = new JpaGenericController<Rcn>(Rcn.class);

                    if (this.rcnSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"))
                            || this.rcnSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"))) {
                        this.rcnSeleccionado.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO")));
                    }
                    this.rcnSeleccionado.setFechaYHoraGrabacion(new Date());
                    this.rcnSeleccionado.setUsuario(super.getUserLogin());
                    this.rcnSeleccionado.setIpUsuario(super.getIpClient());

                    this.rcnSeleccionado = dao.edit(this.rcnSeleccionado);

                    actualizado = this.rcnSeleccionado != null ? true : false;

                    if (actualizado) {
                        this.listadoRcn.remove(this.rcnSeleccionado);

                        this.rcnSeleccionado = null;
                    }
                }

                if (actualizado) {
                    this.impresionExitoza = "";
                    opcionSelecionadaFirmaDigital = "";
                }

                context.addCallbackParam("actualizado", actualizado);
            } else {
                context.addCallbackParam("actualizado", true);
                this.impresionExitoza = "";
            }
        } catch (Exception e) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "impresion.error.actualizacion.estado",
                    FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * Si la opción seleccionada es NO, entonces sale al menú principal si la
     * opción es SI, entonces muestra un popuo
     */
    public void funcionFirmaDigital() {
        if (opcionSelecionadaFirmaDigital != null) {
            if (opcionSelecionadaFirmaDigital.equals("S")) {
                RequestContext.getCurrentInstance().execute("PF('dlgFirma').show();");
            } else {
                RequestContext.getCurrentInstance().execute("PF('impRC').hide();");
                actualizarRegistro();
            }
        }
    }

    /**
     * Inicia el caso de uso FAE-13
     */
    public void aceptarBotonPopup() {
        try {
            FacesContext context = FacesContext.getCurrentInstance();
            HttpSession session = (HttpSession) context.getExternalContext().getSession(false);
            session.setAttribute("tiporcx", tipoRC);
            session.setAttribute("objectorcm", rcmSeleccionado);
            session.setAttribute("objectorcn", rcnSeleccionado);
            session.setAttribute("objectorcd", rcdSeleccionado);
            actualizarRegistro();
            FacesContext.getCurrentInstance().getExternalContext().redirect("firmaDigitalRcx.xhtml");
        } catch (IOException ex) {
            Logger.getLogger(CtrlImpresionBorrador.class.getName()).log(Level.SEVERE, "Cancelar operación", ex);
        }
    }

    /**
     * Se debe prensentar el borrador antes de firmarse digitalmente
     */
    public void botonAceptarPresentarBorrador() {
        impresionExitoza = "";
        opcionSelecionadaFirmaDigital = "";
        RequestContext.getCurrentInstance().execute("PF('dlgAdvertenciaFirmaDigital').hide();");
        RequestContext.getCurrentInstance().execute("PF('dlgFirma').hide();");
    }

    /**
     * @return the opcionSelecionadaFirmaDigital
     */
    public String getOpcionSelecionadaFirmaDigital() {
        return opcionSelecionadaFirmaDigital;
    }

    /**
     * @param opcionSelecionadaFirmaDigital the opcionSelecionadaFirmaDigital to
     * set
     */
    public void setOpcionSelecionadaFirmaDigital(String opcionSelecionadaFirmaDigital) {
        this.opcionSelecionadaFirmaDigital = opcionSelecionadaFirmaDigital;
    }

    /**
     * Getter mostrarFirma
     *
     * @return mostrarFirma
     */
    public boolean getMostrarFirma() {
        return mostrarFirma;
    }

    /**
     * Setter mostrarFirma
     *
     * @param mostrarFirma
     */
    public void setMostrarFirma(boolean mostrarFirma) {
        this.mostrarFirma = mostrarFirma;
    }
}
