/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.impresion;

import co.gov.rnec.srcw.config.AuditoriaCtrl;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.exceptions.NonexistentEntityException;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.NotaRCTemp;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.ani.Particula;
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
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.jdbc.Work;
import org.primefaces.context.RequestContext;

/**
 * <p>
 * Clase control usada para realizar el proceso de impresión de borrador de un
 * RCx desde los formularios de Expedición y Reemplazo de Serial.</p>
 *
 * <p>
 * Fecha Creación: 26/08/2013.</p>
 * 
 * <p>Modificacion</p>
 * <p>Se cambia el tipo del atributo {@link #usuario usuario} a {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}
 * </p>
 * 
 * <p>Jose Polo - 26/10/2018</p>
 *
 * <p>Modificacion</p>
 * <p>Se añade el atributo {@link #btnImprimirDisabled} con sus respectivos metedos get y set.
 * </p>
 * 
 * <p>Jose Polo - 13/06/2019</p>
 * 
 * @author IDSYSTEM
 */
@ManagedBean
@ViewScoped
public class CtrlImpresionBorradorER extends AbstractCtrl implements Serializable {

    private static final long serialVersionUID = 1001L;
    
    private static final Logger LOG = Logger.getLogger(CtrlImpresionBorradorER.class.getName());
    
    /** Estado RCx de borrador impreso. */
    private static final String ESTADO_BORRADOR_IMPRESO = PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO");
    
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
    
    /**
     * Tipo de registro civil que se está imprimiendo.
     */
    private String tipoRC;

    /**
     * Nombre del registro civil a imprimir.
     */
    private String tipoRCStr;

    /**
     * Identificador del registro civil a imprimir.
     */
    private Integer idRC;
    
    /**
     * Permite definir si se muestra el dialogo de firma digital
     */
    private boolean mostrarFirma = false;

    /**
     * Fecha de inscripción del registro civil.
     */
    private String fechaInscripcion;

    /**
     * Fecha del registro civil (fecha de defunción, fecha de celebración de
     * matrimonio o fecha de nacimiento).
     */
    private String fechaRC;

    /**
     * Nombre completo del primer inscrito, de pendiendo del tipo de RC puede
     * ser: Nombre del fallecido, nombre del nacimiento, o nombre del
     * contrayente.
     */
    private String inscrito1;

    /**
     * Nombre completo del segundo inscrito, usado en un registro civil de
     * matrimonio y corresponde al nombre de la contrayente.
     */
    private String inscrito2;

    /**
     * Objeto para la presentación de mensajes al usuario.
     */
    private ResourceBundle mensajes;

    /**
     * Objeto usado para la construcción de los mensajes mostrados al usuario.
     */
    private MessageFormat formatter;

    /**
     * Nombre de usuario que realiza el proceso de impresión.
     */
    private SgrUsuario usuario;

    /**
     * RCD para imprimir.
     */
    private Rcd borradorRCD;

    /**
     * RCM para imprimir.
     */
    private Rcm borradorRCM;

    /**
     * RCN para imprimir.
     */
    private Rcn borradorRCN;

    /**
     * Indica si el registro civil puede ser impreso o no.
     */
    private Boolean imprimirRC;

    /**
     * Indica si se ejecuto la impresión del registro civil.
     */
    private Boolean registroImpreso;

    /**
     * Indica si la impresión del borrador fue realizada de forma exitosa o no.
     */
    private String impresionExitoza;
    /**
     * Opcion seleccionada firma digital
     */
    private String opcionSelecionadaFirmaDigital;
    /**
     * Indica si el boton de imprimir se debe deshabilitar
     */
    private boolean btnImprimirDisabled;

    /**
     * <p>
     * Retorna el nombre del tipo de registro civil que se imprimirá.</p>
     *
     * @return {@link #tipoRCStr}.
     */
    public String getTipoRCStr() {
        return tipoRCStr;
    }

    /**
     * <p>
     * Retorna la fecha de inscripción del registro civil.</p>
     *
     * @return {@link #tipoRCStr}.
     */
    public String getFechaInscripcion() {
        return fechaInscripcion;
    }

    /**
     * <p>
     * Retorna la fecha reportada en el registro civil.</p>
     *
     * @return {@link #fechaRC}.
     */
    public String getFechaRC() {
        return fechaRC;
    }

    /**
     * <p>
     * Retorna el nombre del primer inscrito.</p>
     *
     * @return {@link #inscrito1}.
     */
    public String getInscrito1() {
        return inscrito1;
    }

    /**
     * <p>
     * Retorna el nombre del segundo inscrito.</p>
     *
     * @return {@link #inscrito2}.
     */
    public String getInscrito2() {
        return inscrito2;
    }

    /**
     * <p>
     * Retorna si se puede o no imprimir el registro civil.</p>
     *
     * @return {@link #imprimirRC}.
     */
    public Boolean getImprimirRC() {
        return imprimirRC;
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
     * 
     * Inicializa los atributos del control necesarios para la generación del
     * formulario de impresión.
     * 
     * <p>Modificacion</p>
     * 
     * <ul>
     * <li>Ahora se obtiene la informacion del usuario desde la sesion.</li>
     * </ul>
     * 
     * <p>Jose Polo - 26/10/2018</p>
     * 
     * <p>Modificacion</p>
     * <p>Se añade la inicializacion del el atributo {@link #btnImprimirDisabled}.</p>
     * <p>Jose Polo - 13/06/2019</p>
     * 
     */
    @PostConstruct
    private void buildCtrl() {
        String idioma = (String) super.getFromSession("language");

        if (idioma == null || idioma.isEmpty()) {
            idioma = PropertyGetter.getConfigProperty("IDIOMA_BASE");
        }

        LOG.log(Level.INFO, "ImpresionBorrador - {0} - CtrlImpresionBorradorER - Iniciando Preparaci\u00f3n Formulario.", super.getUserLogin());
        
        Locale currentLocale = new Locale(idioma);
        mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
        formatter = new MessageFormat("", currentLocale);

        usuario = (SgrUsuario)this.getFromSession("usuario");

        imprimirRC = Boolean.FALSE;
        registroImpreso = Boolean.FALSE;
        
        btnImprimirDisabled = Boolean.FALSE;

        tipoRC = (String) super.getFromSession("impresionBorradorTipoRC");
        idRC = (Integer) super.getFromSession("impresionBorradorRC");
        
        LOG.log(Level.INFO, "ImpresionBorrador - {0} - CtrlImpresionBorradorER - Proceso para {1}", new Object[]{super.getUserLogin(), tipoRC});

        String inscrito;

        if (idRC != null && idRC.intValue() > 0) {
            ANIGenericController<Particula> daoParticula = new ANIGenericController<Particula>(Particula.class);
            List<Particula> particulas = daoParticula.findEntities();

            if (Rcd.class.getSimpleName().toUpperCase().equals(tipoRC)) {
                //Tipo de registro civil
                formatter.applyPattern(mensajes.getString("impresion.info.tipoRC"));
                tipoRCStr = formatter.format(new Object[]{mensajes.getString("tiporc.label.rcd")});

                JpaGenericController<Rcd> dao = new JpaGenericController<Rcd>(Rcd.class);
                borradorRCD = dao.find(idRC);

                if (borradorRCD != null) {

                    String fechaFormateada;

                    //Fecha de inscripción
                    if (borradorRCD.getFechaInscripcion() != null) {
                        fechaFormateada = DateOperations.getFechaFormateada(
                                borradorRCD.getFechaInscripcion(),
                                DateOperations.DATE_FORMAT_DD_MM_YYYY);
                    } else {
                        fechaFormateada = borradorRCD.getFechaInscripcionINV();
                    }
                    if (fechaFormateada != null) {
                        formatter.applyPattern(mensajes.getString("fecha.inscripcion"));
                        fechaInscripcion = formatter.format(new Object[]{fechaFormateada});
                    }

                    //Fecha de defunción
                    if (borradorRCD.getFechaDefuncion() != null) {
                        fechaFormateada = DateOperations.getFechaFormateada(
                                borradorRCD.getFechaDefuncion(),
                                DateOperations.DATE_FORMAT_DD_MM_YYYY);
                    } else {
                        fechaFormateada = borradorRCD.getFechaDefuncionINV();
                    }
                    if (fechaFormateada != null) {
                        formatter.applyPattern(mensajes.getString("fecha.defuncion"));
                        fechaRC = formatter.format(new Object[]{fechaFormateada});
                    }

                    //Datos inscrito
                    inscrito = borradorRCD.getNombre1Fallecido();
                    inscrito += borradorRCD.getNombre2Fallecido() != null ? " " + borradorRCD.getNombre2Fallecido() : "";
                    inscrito += " " + borradorRCD.getApellido1Fallecido();

                    if (borradorRCD.getParticulaFallecido() != null) {
                        for (Particula p : particulas) {
                            if (p.getPARId().toString().equals(borradorRCD.getParticulaFallecido())) {
                                inscrito += " " + p.getPARDescr();
                                break;
                            }
                        }
                    }

                    inscrito += borradorRCD.getApellido2Fallecido() != null ? " " + borradorRCD.getApellido2Fallecido() : "";

                    formatter.applyPattern(mensajes.getString("impresion.info.inscrito"));
                    this.inscrito1 = formatter.format(new Object[]{inscrito});

                    imprimirRC = Boolean.TRUE;
                }
            } else if (Rcm.class.getSimpleName().toUpperCase().equals(tipoRC)) {
                formatter.applyPattern(mensajes.getString("impresion.info.tipoRC"));
                tipoRCStr = formatter.format(new Object[]{mensajes.getString("tiporc.label.rcm")});

                JpaGenericController<Rcm> dao = new JpaGenericController<Rcm>(Rcm.class);
                borradorRCM = dao.find(idRC);

                if (borradorRCM != null) {

                    String fechaFormateada;

                    //Fecha de inscripción                    
                    if (borradorRCM.getFechaInscripcion() != null) {
                        fechaFormateada = DateOperations.getFechaFormateada(
                                borradorRCM.getFechaInscripcion(),
                                DateOperations.DATE_FORMAT_DD_MM_YYYY);
                    } else {
                        fechaFormateada = borradorRCM.getFechaInscripcionINV();
                    }
                    if (fechaFormateada != null) {
                        formatter.applyPattern(mensajes.getString("fecha.inscripcion"));
                        fechaInscripcion = formatter.format(new Object[]{fechaFormateada});
                    }

                    //Fecha de celebración de matrimonio
                    if (borradorRCM.getFechaCelebracionMatrimonio() != null) {
                        fechaFormateada = DateOperations.getFechaFormateada(
                                borradorRCM.getFechaCelebracionMatrimonio(),
                                DateOperations.DATE_FORMAT_DD_MM_YYYY);
                    } else {
                        fechaFormateada = borradorRCM.getFechaCelebracionMatrimonioINV();
                    }
                    if (fechaFormateada != null) {
                        formatter.applyPattern(mensajes.getString("fecha.matrimonio"));
                        fechaRC = formatter.format(new Object[]{fechaFormateada});
                    }

                    //Datos del contrayente
                    inscrito = borradorRCM.getPrimerNombreContrayente();
                    inscrito += borradorRCM.getSegundoNombreContrayente() != null ? " " + borradorRCM.getSegundoNombreContrayente() : "";
                    inscrito += " " + borradorRCM.getPrimerApellidoContrayente();
                    inscrito += borradorRCM.getSegundoApellidoContrayente() != null ? " " + borradorRCM.getSegundoApellidoContrayente() : "";

                    formatter.applyPattern(mensajes.getString("impresion.info.contrayente.el"));
                    this.inscrito1 = formatter.format(new Object[]{inscrito});

                    //Datos de la contrayente
                    inscrito = borradorRCM.getPrimerNombreDeLaContrayente();
                    inscrito += borradorRCM.getSegundoNombreDeLaContrayente() != null ? " " + borradorRCM.getSegundoNombreDeLaContrayente() : "";
                    inscrito += " " + borradorRCM.getPrimerApellidoDeLaContrayente();
                    inscrito += borradorRCM.getSegundoApellidoDeLaContrayente() != null ? " " + borradorRCM.getSegundoApellidoDeLaContrayente() : "";

                    formatter.applyPattern(mensajes.getString("impresion.info.contrayente.la"));
                    this.inscrito2 = formatter.format(new Object[]{inscrito});

                    imprimirRC = Boolean.TRUE;
                }
            } else if (Rcn.class.getSimpleName().toUpperCase().equals(tipoRC)) {
                formatter.applyPattern(mensajes.getString("impresion.info.tipoRC"));
                tipoRCStr = formatter.format(new Object[]{mensajes.getString("tiporc.label.rcn")});

                JpaGenericController<Rcn> dao = new JpaGenericController<Rcn>(Rcn.class);
                borradorRCN = dao.find(idRC);

                if (borradorRCN != null) {

                    String fechaFormateada;

                    //Fecha de inscripción
                    if (borradorRCN.getFechaInscripcion() != null) {
                        fechaFormateada = DateOperations.getFechaFormateada(
                                borradorRCN.getFechaInscripcion(),
                                DateOperations.DATE_FORMAT_DD_MM_YYYY);
                    } else {
                        fechaFormateada = borradorRCN.getFechaInscripcionINV();
                    }
                    if (fechaFormateada != null) {
                        formatter.applyPattern(mensajes.getString("fecha.inscripcion"));
                        fechaInscripcion = formatter.format(new Object[]{fechaFormateada});
                    }

                    //Fecha de Nacimiento
                    if (borradorRCN.getFechaNacimientoInscrito() != null) {
                        fechaFormateada = DateOperations.getFechaFormateada(
                                borradorRCN.getFechaNacimientoInscrito(),
                                DateOperations.DATE_FORMAT_DD_MM_YYYY);
                    } else {
                        fechaFormateada = borradorRCN.getFechaNacimientoInscritoINV();
                    }
                    if (fechaFormateada != null) {
                        formatter.applyPattern(mensajes.getString("fecha.nacimiento"));
                        fechaRC = formatter.format(new Object[]{fechaFormateada});
                    }
                    //Datos inscrito
                    inscrito = borradorRCN.getPrimerNombreInscrito();
                    inscrito += borradorRCN.getSegundoNombreInscrito() != null ? " " + borradorRCN.getSegundoNombreInscrito() : "";
                    inscrito += " " + borradorRCN.getPrimerApellidoInscrito();

                    if (borradorRCN.getParticulaInscrito() != null) {
                        for (Particula p : particulas) {
                            if (p.getPARId().toString().equals(borradorRCN.getParticulaInscrito())) {
                                inscrito += " " + p.getPARDescr();
                                break;
                            }
                        }
                    }

                    inscrito += borradorRCN.getSegundoApellidoInscrito() != null ? " " + borradorRCN.getSegundoApellidoInscrito() : "";

                    formatter.applyPattern(mensajes.getString("impresion.info.inscrito"));
                    this.inscrito1 = formatter.format(new Object[]{inscrito});

                    imprimirRC = Boolean.TRUE;
                }
            }
            if (!imprimirRC) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.error.impresion.sindatos", FacesMessage.SEVERITY_ERROR);
            }
        }
        HttpSession sesion = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
        sesion.removeAttribute("impresionBorradorTipoRC");
        sesion.removeAttribute("impresionBorradorRC");
        
        LOG.log(Level.INFO, "ImpresionBorrador - {0} - CtrlImpresionBorradorER - Finaniza Preparaci\u00f3n Formulario.", super.getUserLogin());
    }

    /**
     * <p>
     * Genera el archivo borrador a imprimir del registro civil
     * seleccionado.</p>
     */
    public void imprimir() {
        List<NotaRCTemp> notasRC = new ArrayList<NotaRCTemp>();
        NotaRCTemp notaRC;

        LOG.log(Level.INFO, "ImpresionBorrador - {0} - CtrlImpresionBorradorER - Inicia progeso de generaci\u00f3n borrador.", super.getUserLogin());
        
        try {
            List<Notas> notas = null;

            final Integer idRegC;
            final String idParam;
            final String serialParam;
            final String reportPath;
            final String quienAutoriza;
            final String notasString;

            if (tipoRC != null) {
                //Se busca el registro al cual se imprimira para optener las notas.
                if (this.borradorRCD != null && tipoRC.equals(Rcd.class.getSimpleName().toUpperCase())) {
                    mostrarFirma = "IN".equals(borradorRCD.getTipoEventoRCx().getCodTipoEventoRCx()) 
                        || "RS".equals(borradorRCD.getTipoEventoRCx().getCodTipoEventoRCx());
                    idRegC = this.borradorRCD.getIdRCD();

                    if (this.borradorRCD != null && this.borradorRCD.getNotas() != null) {
                        notas = NotaParser.stringToNotas(this.borradorRCD.getNotas());
                    }
                    serialParam = borradorRCD.getSerial();
                    quienAutoriza = borradorRCD.getNombresFuncionarioAutoriza();
                    idParam = "idRC";
                    reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/BorradorRCD_PG.jasper");
                } else if (this.borradorRCM != null && tipoRC.equals(Rcm.class.getSimpleName().toUpperCase())) {
                    mostrarFirma = "IN".equals(borradorRCM.getTipoEventoRCx().getCodTipoEventoRCx()) 
                        || "RS".equals(borradorRCM.getTipoEventoRCx().getCodTipoEventoRCx());
                    idRegC = this.borradorRCM.getIdRCM();

                    if (this.borradorRCM != null && this.borradorRCM.getNotas() != null) {
                        notas = NotaParser.stringToNotas(this.borradorRCM.getNotas());
                    }
                    serialParam = borradorRCM.getSerial();
                    quienAutoriza = borradorRCM.getFuncionarioQueAutoriza();
                    idParam = "idRCM";
                    reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/BorradorRCM_PG.jasper");
                } else if (this.borradorRCN != null && tipoRC.equals(Rcn.class.getSimpleName().toUpperCase())) {
                    mostrarFirma = "IN".equals(borradorRCN.getTipoEventoRCx().getCodTipoEventoRCx()) 
                        || "RS".equals(borradorRCN.getTipoEventoRCx().getCodTipoEventoRCx());
                    idRegC = this.borradorRCN.getIdRCN();

                    if (this.borradorRCN != null && this.borradorRCN.getNotas() != null) {
                        notas = NotaParser.stringToNotas(this.borradorRCN.getNotas());
                    }
                    serialParam = borradorRCN.getSerial();
                    quienAutoriza = borradorRCN.getNombreFuncionarioAutoriza();
                    idParam = "idRCN";
                    reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/BorradorRCN_PG.jasper");
                } else {
                    idRegC = 0;
                    this.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "impresion.error.rc.indefinido",
                            FacesMessage.SEVERITY_ERROR);
                    return;
                }

                if (notas != null) {
                    for (Notas n : notas) {
                        notaRC = new NotaRCTemp();
                        notaRC.setIdRC(idRegC);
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
                            parameters.put(idParam, idRegC);
                            parameters.put("NOTAS_STRING", notasString);
                            parameters.put("PARAM_SERIAL", serialParam);
                            parameters.put("QUIEN_AUTORIZA", quienAutoriza);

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
                    params.put("idRC", idRegC);

                    daoNotaRCTemp.destroyElements("NotaRCTemp.delByRC", params);
                }

                registroImpreso = Boolean.TRUE;
            }

        } catch (NonexistentEntityException e) {
            registroImpreso = Boolean.FALSE;
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.error.impresion", FacesMessage.SEVERITY_ERROR, e.getMessage());
            Logger.getLogger(CtrlImpresionBorradorER.class.getName()).log(Level.SEVERE, "Imprimir borrador", e);
        } catch (HibernateException e) {
            registroImpreso = Boolean.FALSE;
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.error.impresion", FacesMessage.SEVERITY_ERROR, e.getMessage());
            Logger.getLogger(CtrlImpresionBorradorER.class.getName()).log(Level.SEVERE, "Imprimir borrador", e);
        }
        
        LOG.log(Level.INFO, "ImpresionBorrador - {0} - CtrlImpresionBorradorER - Finaliza progeso de generaci\u00f3n borrador.", super.getUserLogin());
    }

    /**
     * <p>
     * Actualiza el registro civil impreso cuando este se imprimió de forma
     * exitosa.</p>
     * 
     * <p>Modificacion</p>
     * <p>Cuando se imprime y actualiza exitosomanete el registro se deshabilita el boton imprimir</p>
     * <p>Jose Polo - 13/06/2019</p>
     * 
     */
    public void actualizarRegistro() {
        boolean redirigir = false;
        
        LOG.log(Level.INFO, "ImpresionBorrador - {0} - CtrlImpresionBorradorER - Inicia actualizaci\u00f3n tras impresi\u00f3n.", super.getUserLogin());
        
        try {
            if (this.impresionExitoza == null || this.impresionExitoza.isEmpty()
                    || (!this.impresionExitoza.equals("N") && !this.impresionExitoza.equals("S"))) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.requerido.imprimio", FacesMessage.SEVERITY_ERROR);
            } else if (registroImpreso) {
                if (this.impresionExitoza.equals("S")) {
                    AuditoriaCtrl auditoriaCtrl = new AuditoriaCtrl();
                    String valorAnterior = null;
                    
                    long idTabla = 0;
                    long idColumna = 0;
                    long idRCx = 0;
                    
                    LOG.log(Level.INFO, "ImpresionBorrador - {0} - CtrlImpresionBorradorER - Impresi\u00f3n Exitoza.", super.getUserLogin());
                    
                    try {
                        if (this.tipoRC.equals(Rcd.class.getSimpleName().toUpperCase())) {
                            JpaGenericController<Rcd> dao = new JpaGenericController<>(Rcd.class);
                            
                            try {
                                idTabla = ID_TABLA_RCD;
                                idColumna = ID_COLUMNA_ESTADO_RCD;
                                valorAnterior = this.borradorRCD.getEstadoProceso().getCodEstados();
                                idRCx = this.borradorRCD.getIdRCD();
                                
                                if (this.borradorRCD.getTipoEventoRCx().getCodTipoEventoRCx().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"))
                                        || this.borradorRCD.getTipoEventoRCx().getCodTipoEventoRCx().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"))) {
                                    this.borradorRCD.setEstadoProceso(new Estados(ESTADO_BORRADOR_IMPRESO));
                                }
                                
                                this.borradorRCD.setFechaYHoraGrabacion(new Date());
                                this.borradorRCD.setUsuario(super.getUserLogin());
                                this.borradorRCD.setIpUsuario(super.getIpClient());
                                
                                dao.update(
                                        borradorRCD, 
                                        new String[]{"estadoProceso", "fechaYHoraGrabacion", "usuario", "ipUsuario"},
                                        borradorRCD.getEstadoProceso(), 
                                        borradorRCD.getFechaYHoraGrabacion(), 
                                        borradorRCD.getUsuario(), 
                                        borradorRCD.getIpUsuario()
                                );
                            } finally {
                                dao = null;
                            }
                            redirigir = false;
                        } else if (this.tipoRC.equals(Rcm.class.getSimpleName().toUpperCase())) {
                            JpaGenericController<Rcm> dao = new JpaGenericController<>(Rcm.class);
                            
                            try {
                                idTabla = ID_TABLA_RCM;
                                idColumna = ID_COLUMNA_ESTADO_RCM;
                                valorAnterior = this.borradorRCM.getEstadoProceso().getCodEstados();
                                idRCx = this.borradorRCM.getIdRCM();
                                
                                if (this.borradorRCM.getTipoEventoRCx().getCodTipoEventoRCx().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"))
                                        || this.borradorRCM.getTipoEventoRCx().getCodTipoEventoRCx().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"))) {
                                    this.borradorRCM.setEstadoProceso(new Estados(ESTADO_BORRADOR_IMPRESO));
                                }
                                
                                this.borradorRCM.setFechaYHoraGrabacion(new Date());
                                this.borradorRCM.setUsuario(super.getUserLogin());
                                this.borradorRCM.setIpUsuario(super.getIpClient());
                                
                                dao.update(
                                        borradorRCM, 
                                        new String[]{"estadoProceso", "fechaYHoraGrabacion", "usuario", "ipUsuario"},
                                        borradorRCM.getEstadoProceso(), 
                                        borradorRCM.getFechaYHoraGrabacion(), 
                                        borradorRCM.getUsuario(), 
                                        borradorRCM.getIpUsuario()
                                );
                            } finally {
                                dao = null;
                            }
                            redirigir = false;
                        } else if (this.tipoRC.equals(Rcn.class.getSimpleName().toUpperCase())) {
                            JpaGenericController<Rcn> dao = new JpaGenericController<>(Rcn.class);
                            
                            try {
                                idTabla = ID_TABLA_RCN;
                                idColumna = ID_COLUMNA_ESTADO_RCN;
                                valorAnterior = this.borradorRCN.getEstadoProceso().getCodEstados();
                                idRCx = this.borradorRCN.getIdRCN();
                                
                                if (this.borradorRCN.getTipoEventoRCx().getCodTipoEventoRCx().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"))
                                        || this.borradorRCN.getTipoEventoRCx().getCodTipoEventoRCx().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"))) {
                                    this.borradorRCN.setEstadoProceso(new Estados(ESTADO_BORRADOR_IMPRESO));
                                }
                                
                                this.borradorRCN.setFechaYHoraGrabacion(new Date());
                                this.borradorRCN.setUsuario(super.getUserLogin());
                                this.borradorRCN.setIpUsuario(super.getIpClient());
                                
                                dao.edit(this.borradorRCN);
                            } finally {
                                dao = null;
                            }
                            redirigir = false;
                        }
                        
                        if (valorAnterior != null && idTabla > 0 && idColumna > 0 && idRCx > 0) {
                            auditoriaCtrl.crearAuditoria(
                                    (SgrUsuario) super.getFromSession("usuario"), 
                                    valorAnterior, 
                                    ESTADO_BORRADOR_IMPRESO, 
                                    idTabla, 
                                    idColumna, 
                                    idRCx
                            );
                        }
                    } finally {
                        valorAnterior = null;
                        auditoriaCtrl = null;
                    }
                    
                    btnImprimirDisabled = Boolean.TRUE;
                }
            } else {
                this.impresionExitoza = null;
                opcionSelecionadaFirmaDigital = "";

                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "impresion.sinimprimir", FacesMessage.SEVERITY_ERROR);
            }

            if (redirigir) {
                HttpSession sesion = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
                sesion.setAttribute("mensaje", this.mensajes.getString("impresion.finalizada"));
                
                LOG.log(Level.INFO, "ImpresionBorrador - {0} - CtrlImpresionBorradorER - Programa Redirecci\u00f3n.", super.getUserLogin());
                
                FacesContext.getCurrentInstance().getExternalContext().redirect("index.jsp");
            }
        } catch (Exception e) {
            btnImprimirDisabled = Boolean.FALSE;
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "impresion.error.actualizacion.estado",
                    FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
        
        LOG.log(Level.INFO, "ImpresionBorrador - {0} - CtrlImpresionBorradorER - Finaliza actualizaci\u00f3n tras impresi\u00f3n.", super.getUserLogin());
    }

    public void inicializarParaImprimir() {
        buildCtrl();
        imprimir();
    }

    /**
     * Si la opción seleccionada es NO, entonces sale al menú principal si la
     * opción es SI, entonces muestra un popuo
     */
    public void funcionFirmaDigital() {
        if (opcionSelecionadaFirmaDigital != null) {
            if (opcionSelecionadaFirmaDigital.equals("S")) {
                RequestContext.getCurrentInstance().execute("PF('dlgFirma').show();");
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
            session.setAttribute("objectorcm", borradorRCM);
            session.setAttribute("objectorcn", borradorRCN);
            session.setAttribute("objectorcd", borradorRCD);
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

    public boolean isMostrarFirma() {
        return mostrarFirma;
    }

    public void setMostrarFirma(boolean mostrarFirma) {
        this.mostrarFirma = mostrarFirma;
    }

    public boolean isBtnImprimirDisabled() {
        return btnImprimirDisabled;
    }

    public void setBtnImprimirDisabled(boolean btnImprimirDisabled) {
        this.btnImprimirDisabled = btnImprimirDisabled;
    }
    
    
}
