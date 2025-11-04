/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.impresion;

import co.gov.rnec.srcw.business.ani.CtrlAsignarNUIP;
import co.gov.rnec.srcw.business.cucomunes.RegistrosImpresosBean;
import co.gov.rnec.srcw.business.sirc.CtrlAsignarSerial;
import co.gov.rnec.srcw.business.sirc.LibroVariosService;
import co.gov.rnec.srcw.config.AuditoriaCtrl;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.CodLibroVariosDao;
import co.gov.rnec.srcw.dataaccess.dao.ICodLibroVariosDao;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.CodLibroVarios;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.HijoLegitimo;
import co.gov.rnec.srcw.model.LibroVarios;
import co.gov.rnec.srcw.model.MotivoAnulacionSerial;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.NotaRCTemp;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.OficinaMovilRcx;
import co.gov.rnec.srcw.model.Parametro;
import co.gov.rnec.srcw.model.RangoSerialesAnulados;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.TipoRC;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigInteger;
import java.nio.file.Files;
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
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.persistence.EntityManager;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRPrintPage;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.query.JRJpaQueryExecuterFactory;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.hibernate.Session;
import org.hibernate.jdbc.Work;
import org.primefaces.context.RequestContext;

/**
 *
 * Clase control usada para realizar la impresión de un RCx.
 *
 * <p>
 * Fecha Creación: 29/08/2013.</p>
 *
 * <p>Modificacion</p>
 * <p>Se cambia el tipo del atributo {@link #usuario usuario} a {@see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}
 * </p>
 *
 * <p>Jose Polo - 26/10/2018</p>
 *
 * @author Leonardo Reyes D.
 */
@ManagedBean
@ViewScoped
public class CtrlImpresionRCx extends AbstractCtrl implements Serializable {

    private static final long serialVersionUID = 1002L;
    
    private static final Logger LOG = Logger.getLogger(CtrlImpresionRCx.class.getName());
    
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
     * ID del libro varios en la tabla SIRCANI.notas. NOTA_LIBRO_VARIOS = 232
     */
    private final static int LIBRO_VARIOS = Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_LIBRO_VARIOS"));
    
    /**
     * Texto para el tomo de Libro de varios. TEXTO_DESCR_TOMO_LIBRO_VARIOS = TOMO
     */
    private final static String TEXTO_DESCR_TOMO_LIBRO_VARIOS = PropertyGetter.getConfigProperty("TEXTO_DESCR_TOMO_LIBRO_VARIOS");

    /**
     * Texto de la nota cuando es tipo Libro de varios. TEXTO_DESCR_LIBRO_VARIOS = FOLIO
     */
    private final static String NOTA_LIBRO_VARIOS = PropertyGetter.getConfigProperty("TEXTO_DESCR_LIBRO_VARIOS");

    private static final String NOTA_DESCR_LIBRO_VARIOS = LIBRO_VARIOS + "=";

    /**
     * Bean para manejar en sesion los registros impresos
     */
    @ManagedProperty(value = "#{registrosImpresosBean}")
    private RegistrosImpresosBean registrosImpresosBean;

    /**
     * Idioma a usar en el formulario.
     */
    private Locale locale;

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
     * Indica que se va a realizar la búsqueda de registros civiles.
     */
    private Boolean fase1;

    /**
     * Indica si se debe redirigir el formulario para ir a la segunda fase del
     * proceso o no.
     */
    private Boolean fase2;

    /**
     * Indica si se debe redirigir el formulario para ir a la tercera fase del
     * proceso o no.
     */
    private Boolean fase3;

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
     * Indica si la impresión del fue realizada de forma exitosa o no.
     */
    private String impresionExitoza;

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
     * Serial a asignar al RCx.
     */
    private String serialAsignar;

    /**
     * RCx a imprimir
     */
    private Object objectRCx;

    /**
     * Indica si se ejecuto la impresión del registro civil.
     */
    private Boolean registroImpreso;

    /**
     * Indica si se repetirá la impresión.
     */
    private String repetirImpresion;

    /**
     * Indica si se reimprime el registro civil con el serial asignado.
     */
    private String reimprimirSerial;

    /**
     * Indica si el serial es anulado (A), corregido (C) o si se cancela el
     * proceso (F).
     */
    private String anularSerial;

    /**
     * Indica si se va imprimir con o sin argolla
     */
    private String argollado;

    /**
     * Indica si el usuario confirmo el argollado
     */
    private String conArgollado;
    
    /** Indica si el usuario es de oficina movil. */
    private Boolean usuarioOficinaMovil;
    
    /**
     * DAO para acceder a los datos de libro de varios
     */
    private ICodLibroVariosDao codLibroVariosDao = new CodLibroVariosDao();
    
     /**
     * Dao de libro de varios
     */
    JpaGenericController<LibroVarios> libroVariosCtrl = new JpaGenericController<LibroVarios>(LibroVarios.class);
    
    /**
     * Dao de RCN
     */
    JpaGenericController<Rcn> rcnCtrl = new JpaGenericController<Rcn>(Rcn.class);
    
    /**
     * Dao de RCM
     */
    JpaGenericController<Rcm> rcmCtrl = new JpaGenericController<Rcm>(Rcm.class);
    
    /**
     * Dao de RCD
     */
    JpaGenericController<Rcd> rcdCtrl = new JpaGenericController<Rcd>(Rcd.class);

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
     * Retorna si el aplicativo está en la primera fase, consulta.</p>
     *
     * @return {@link #fase1}
     */
    public Boolean getFase1() {
        return fase1;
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
     * Retorna si se debe redirigir el proceso a la tercera fase o no.</p>
     *
     * @return {@link #fase3}
     */
    public Boolean getFase3() {
        return fase3;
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
     * <p>
     * Retorna la fecha de inscripción del registro civil.</p>
     *
     * @return {@link #fechaInscripcion}.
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
     * Retorna el serial a asignar al RCx.</p>
     *
     * @return {@link #serialAsignar}.
     */
    public String getSerialAsignar() {
        return serialAsignar;
    }

    /**
     * <p>
     * Establece el serial a asignar al RCx.</p>
     *
     * @param serialAsignar
     */
    public void setSerialAsignar(String serialAsignar) {
        this.serialAsignar = serialAsignar;
    }

    /**
     * <p>
     * Indica si el registro seleccionado fue impreso o no.</p>
     *
     * @return {@link #registroImpreso}.
     */
    public Boolean getRegistroImpreso() {
        return this.registroImpreso;
    }

    /**
     * <p>
     * Retorna si se reimprime el serial</p>
     *
     * @return {@link #reimprimirSerial}.
     */
    public String getReimprimirSerial() {
        return reimprimirSerial;
    }

    /**
     * <p>
     * Establece si se reimprime el serial</p>
     *
     * @param reimprimirSerial {@code S} si el serial se reimprimira, {@code N}
     * en caso contrario.
     */
    public void setReimprimirSerial(String reimprimirSerial) {
        this.reimprimirSerial = reimprimirSerial;
    }

    /**
     * <p>
     * Retorna si se repetirá la impresión o no.</p>
     *
     * @return {@link #repetirImpresion}.
     */
    public String getRepetirImpresion() {
        return repetirImpresion;
    }

    /**
     * <p>
     * Establece si se repetira la impresión o no.</p>
     *
     * @param repetirImpresion {@code S} si repite la impresión, {@code N} en
     * caso contrario.
     */
    public void setRepetirImpresion(String repetirImpresion) {
        this.repetirImpresion = repetirImpresion;
    }

    /**
     * <p>
     * Retorna la operación a realizar con el serial asignado.</p>
     *
     * @return {@link #anularSerial}.
     */
    public String getAnularSerial() {
        return anularSerial;
    }

    /**
     * <p>
     * Establece la operación a realizar con el serial asignado.</p>
     *
     * @param anularSerial {@code A} se anula el serial, {@code C} se corrige la
     * impresión ó {@code F} se finaliza la impresión y continua con el
     * siguiente registro.
     */
    public void setAnularSerial(String anularSerial) {
        this.anularSerial = anularSerial;
    }

    /**
     * <p>
     * Retorna el valor sobre si se imprimira argollado o no.</p>
     *
     * @return {@link #argollado}.
     */
    public String getArgollado() {
        return argollado;
    }

    /**
     * <p>
     * Establece si se reimprime el serial</p>
     *
     * @param argollado {@code A} si argollado, {@code O} si no esta argollado
     */
    public void setArgollado(String argollado) {
        this.argollado = argollado;
    }

    /**
     * <p>
     * Retorna el valor sobre si el usuario confirmo el argollado.</p>
     *
     * @return {@link #conArgollado}.
     */
    public String getConArgollado() {
        return conArgollado;
    }

    /**
     * <p>
     * Establece si el usuario confirmo le argollado</p>
     *
     * @param conArgollado {@code S} SI confirmo, {@code N} si no confirmo
     */
    public void setConArgollado(String conArgollado) {
        this.conArgollado = conArgollado;
    }

    /**
     * <p>
     * Inicializa los atributos del control necesarios para la generación del
     * formulario de impresión.</p>
     *
     * <p>
     * Modificacion</p>
     * <p>
     * La informacion del usuario ahora se obtiene desde la sesion</p>
     *
     * <p>
     * Jose Polo - 26/10/2018</p>
     *
     */
    @PostConstruct
    private void buildCtrl() {
        this.fase1 = Boolean.TRUE;
        this.fase2 = Boolean.FALSE;
        this.fase3 = Boolean.FALSE;
        this.mostrarRCD = Boolean.FALSE;
        this.mostrarRCM = Boolean.FALSE;
        this.mostrarRCN = Boolean.FALSE;
        this.registroImpreso = Boolean.FALSE;
        this.tipoRC = "";
        this.filtro = "";
        this.cantidadDeFilasMostrar = Integer.parseInt(PropertyGetter.getConfigProperty("tabla.filas"));
        this.serialAsignar = null;

        String idioma = (String) super.getFromSession("language");

        if (idioma == null || idioma.isEmpty()) {
            idioma = PropertyGetter.getConfigProperty("IDIOMA_BASE");
        }

        locale = new Locale(idioma);
        mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
        formatter = new MessageFormat("", locale);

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
        
        usuario = (SgrUsuario) super.getFromSession("usuario");

        argollado = "";
        conArgollado = "";
    }

    /**
     * <p>
     * Ejecuta la operación de Continuar con una validación.</p>
     * <ul>
     * <li>Primera Validación: búsqueda de registros civiles.</li>
     * <li>Segunda Validación: cambia el formulario a la impresión de
     * serial.</li>
     * </ul>
     */
    public void validarPeticion() {
        if (this.fase1) {
            buscarRegistrosRCx();
        } else if (this.fase2) {
            validarImpresionSerialRC();
        } else if (this.fase3) {

        }
    }

    /**
     * <p>
     * Busca los registros civiles existentes de acuerdo a la selección del
     * usuario en el tipo de estos y el filtro.</p>
     *
     */
    public void buscarRegistrosRCx() {
        this.fase2 = Boolean.FALSE;
        this.serialAsignar = null;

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
            Estados estadoBorradorImpreso = new Estados(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO"));

            if (tipoRC.equals(Rcd.class.getSimpleName())) {
                nombreTipoRC = mensajes.getString("tiporc.label.rcd");
                
                JpaGenericController<Rcd> dao = new JpaGenericController<Rcd>(Rcd.class);
                
                try {
                    if (filtro.equals("U")) {
                        listadoRcd = dao.findQuery("Rcd.findByOficinaUsuarioEstadoSinSerial",
                                new String[]{"oficina", "usuario", "estadoProceso", "evento"},
                                oficina, usuario.getLogin(), Arrays.asList(estadoGrabado, estadoBorradorImpreso), Arrays.asList(eventoInscripcion, eventoReemplazo));
                    } else {
                        listadoRcd = dao.findQuery("Rcd.findByOficinaEstadoSinSerial",
                                new String[]{"oficina", "estadoProceso", "evento"},
                                oficina, Arrays.asList(estadoGrabado, estadoBorradorImpreso), Arrays.asList(eventoInscripcion, eventoReemplazo));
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
                        listadoRcm = dao.findQuery("Rcm.findByOficinaUsuarioEstadoSinSerial",
                                new String[]{"oficina", "usuario", "estadoProceso", "evento"},
                                oficina, usuario.getLogin(), Arrays.asList(estadoGrabado, estadoBorradorImpreso), Arrays.asList(eventoInscripcion, eventoReemplazo));
                    } else {
                        listadoRcm = dao.findQuery("Rcm.findByOficinaEstadoSinSerial",
                                new String[]{"oficina", "estadoProceso", "evento"},
                                oficina, Arrays.asList(estadoGrabado, estadoBorradorImpreso), Arrays.asList(eventoInscripcion, eventoReemplazo));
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
                        listadoRcn = dao.findQuery("Rcn.findByOficinaUsuarioEstadoSinSerial",
                                new String[]{"oficina", "usuario", "estadoProceso", "evento"},
                                oficina, usuario.getLogin(), Arrays.asList(estadoGrabado, estadoBorradorImpreso), Arrays.asList(eventoInscripcion, eventoReemplazo));
                    } else {
                        listadoRcn = dao.findQuery("Rcn.findByOficinaEstadoSinSerial",
                                new String[]{"oficina", "estadoProceso", "evento"},
                                oficina, Arrays.asList(estadoGrabado, estadoBorradorImpreso), Arrays.asList(eventoInscripcion, eventoReemplazo));
                        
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
                        FacesMessage.SEVERITY_INFO, nombreTipoRC,
                        filtro.equals("U") ? usuario.getNombre() : oficina.getDescripcion());
            } else {
                this.fase2 = Boolean.TRUE;
                this.fase1 = Boolean.FALSE;
                
                this.inscrito1 = null;
                this.inscrito2 = null;
                this.fechaInscripcion = null;
                this.fechaRC = null;
                this.objectRCx = null;
            }
        } catch (Exception e) {
            this.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "impresion.error.busqueda",
                    FacesMessage.SEVERITY_ERROR, e.getMessage());

            Logger.getLogger(CtrlImpresionRCx.class.getName()).log(Level.SEVERE, "buscarRegistrosRCx", e);
        }
    }

    /**
     * <p>
     * Ejecutado al seleccionar un RCx. Usado para seguir al segundo paso en la
     * impresión de serial.</p>
     */
    public void validarImpresionSerialRC() {
        String inscrito;
        this.objectRCx = null;

        ANIGenericController<Particula> daoParticula = new ANIGenericController<Particula>(Particula.class);
        List<Particula> particulas = daoParticula.findEntities();

        if (tipoRC.equals(Rcd.class.getSimpleName())) {
            if (this.rcdSeleccionado == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "impresion.error.rc.requerido", FacesMessage.SEVERITY_ERROR);

                return;
            }

            formatter.applyPattern(mensajes.getString("fecha.inscripcion"));
            fechaInscripcion = formatter.format(new Object[]{DateOperations.getFechaFormateada(this.rcdSeleccionado.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY)});

            formatter.applyPattern(mensajes.getString("fecha.defuncion"));
            fechaRC = formatter.format(new Object[]{DateOperations.getFechaFormateada(this.rcdSeleccionado.getFechaDefuncion(), DateOperations.DATE_FORMAT_DD_MM_YYYY)});

            //Datos inscrito
            inscrito = this.rcdSeleccionado.getNombre1Fallecido();
            inscrito += this.rcdSeleccionado.getNombre2Fallecido() != null ? " " + this.rcdSeleccionado.getNombre2Fallecido() : "";
            inscrito += " " + this.rcdSeleccionado.getApellido1Fallecido();

            if (this.rcdSeleccionado.getParticulaFallecido() != null) {
                for (Particula p : particulas) {
                    if (p.getPARId().toString().equals(this.rcdSeleccionado.getParticulaFallecido())) {
                        inscrito += " " + p.getPARDescr();
                        break;
                    }
                }
            }

            inscrito += this.rcdSeleccionado.getApellido2Fallecido() != null ? " " + this.rcdSeleccionado.getApellido2Fallecido() : "";

            formatter.applyPattern(mensajes.getString("impresion.info.inscrito"));
            this.inscrito1 = formatter.format(new Object[]{inscrito});

            this.fase3 = Boolean.TRUE;
            this.fase2 = Boolean.FALSE;
            this.mostrarRCD = Boolean.FALSE;

            this.objectRCx = this.rcdSeleccionado;
            this.registroImpreso = Boolean.FALSE;
            this.impresionExitoza = null;
            this.repetirImpresion = null;
            this.reimprimirSerial = null;
        } else if (tipoRC.equals(Rcm.class.getSimpleName())) {
            if (this.rcmSeleccionado == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "impresion.error.rc.requerido", FacesMessage.SEVERITY_ERROR);

                return;
            }

            //Fecha de inscripción
            formatter.applyPattern(mensajes.getString("fecha.inscripcion"));
            fechaInscripcion = formatter.format(new Object[]{DateOperations.getFechaFormateada(this.rcmSeleccionado.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY)});

            //Fecha de celebración de matrimonio
            formatter.applyPattern(mensajes.getString("fecha.matrimonio"));
            fechaRC = formatter.format(new Object[]{DateOperations.getFechaFormateada(this.rcmSeleccionado.getFechaCelebracionMatrimonio(), DateOperations.DATE_FORMAT_DD_MM_YYYY)});

            //Datos del contrayente
            inscrito = this.rcmSeleccionado.getPrimerNombreContrayente();
            inscrito += this.rcmSeleccionado.getSegundoNombreContrayente() != null ? " " + this.rcmSeleccionado.getSegundoNombreContrayente() : "";
            inscrito += " " + this.rcmSeleccionado.getPrimerApellidoContrayente();
            inscrito += this.rcmSeleccionado.getSegundoApellidoContrayente() != null ? " " + this.rcmSeleccionado.getSegundoApellidoContrayente() : "";

            formatter.applyPattern(mensajes.getString("impresion.info.contrayente.el"));
            this.inscrito1 = formatter.format(new Object[]{inscrito});

            //Datos de la contrayente
            inscrito = this.rcmSeleccionado.getPrimerNombreDeLaContrayente();
            inscrito += this.rcmSeleccionado.getSegundoNombreDeLaContrayente() != null ? " " + this.rcmSeleccionado.getSegundoNombreDeLaContrayente() : "";
            inscrito += " " + this.rcmSeleccionado.getPrimerApellidoDeLaContrayente();
            inscrito += this.rcmSeleccionado.getSegundoApellidoDeLaContrayente() != null ? " " + this.rcmSeleccionado.getSegundoApellidoDeLaContrayente() : "";

            formatter.applyPattern(mensajes.getString("impresion.info.contrayente.la"));
            this.inscrito2 = formatter.format(new Object[]{inscrito});

            this.fase3 = Boolean.TRUE;
            this.fase2 = Boolean.FALSE;
            this.mostrarRCM = Boolean.FALSE;

            this.objectRCx = this.rcmSeleccionado;
            this.registroImpreso = Boolean.FALSE;
            this.impresionExitoza = null;
            this.repetirImpresion = null;
            this.reimprimirSerial = null;
        } else if (tipoRC.equals(Rcn.class.getSimpleName())) {
            if (this.rcnSeleccionado == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "impresion.error.rc.requerido", FacesMessage.SEVERITY_ERROR);

                return;
            }

            //Fecha de inscripción
            formatter.applyPattern(mensajes.getString("fecha.inscripcion"));
            fechaInscripcion = formatter.format(new Object[]{DateOperations.getFechaFormateada(this.rcnSeleccionado.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY)});

            //Fecha de defunción
            formatter.applyPattern(mensajes.getString("fecha.nacimiento"));
            fechaRC = formatter.format(new Object[]{DateOperations.getFechaFormateada(this.rcnSeleccionado.getFechaNacimientoInscrito(), DateOperations.DATE_FORMAT_DD_MM_YYYY)});

            //Datos inscrito
            inscrito = this.rcnSeleccionado.getPrimerNombreInscrito();
            inscrito += this.rcnSeleccionado.getSegundoNombreInscrito() != null ? " " + this.rcnSeleccionado.getSegundoNombreInscrito() : "";
            inscrito += " " + this.rcnSeleccionado.getPrimerApellidoInscrito();

            if (this.rcnSeleccionado.getParticulaInscrito() != null) {
                for (Particula p : particulas) {
                    if (p.getPARId().toString().equals(this.rcnSeleccionado.getParticulaInscrito())) {
                        inscrito += " " + p.getPARDescr();
                        break;
                    }
                }
            }

            inscrito += this.rcnSeleccionado.getSegundoApellidoInscrito() != null ? " " + this.rcnSeleccionado.getSegundoApellidoInscrito() : "";

            formatter.applyPattern(mensajes.getString("impresion.info.inscrito"));
            this.inscrito1 = formatter.format(new Object[]{inscrito});

            this.fase3 = Boolean.TRUE;
            this.fase2 = Boolean.FALSE;
            this.mostrarRCN = Boolean.FALSE;

            this.objectRCx = this.rcnSeleccionado;
            this.registroImpreso = Boolean.FALSE;
            this.impresionExitoza = null;
            this.repetirImpresion = null;
            this.reimprimirSerial = null;
        } else {
            this.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "impresion.error.rc.indefinido",
                    FacesMessage.SEVERITY_ERROR);
        }
    }

    /**
     * <p>
     * Genera el comando de impresión.</p>
     * <p>
     * Realiza la asignación de serial y la asignación de NUIP (para un RCN con
     * clase de documento SIN INFORMACION y sin número de documento.</p>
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
        if (this.registroImpreso) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.realizada", FacesMessage.SEVERITY_INFO);
            return;
        }
        int retornoValidacion = verificacionImpresora();
        if (retornoValidacion != 0) {
            if (retornoValidacion == 1) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.warn.opciones.impresora", FacesMessage.SEVERITY_ERROR);
            } else if (retornoValidacion == 2) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.info.opciones.vacias", FacesMessage.SEVERITY_ERROR);
            }
            return;
        }

        List<NotaRCTemp> notasRC = new ArrayList<NotaRCTemp>();
        NotaRCTemp notaRC;

        boolean grabado = false;

        boolean asignarNuip = false;
        CtrlAsignarNUIP ctrlAsignarNUIP = null;
        CtrlAsignarSerial ctrlAsignarSerial = null;

        try {
            //Se realiza la asignación de serial cuando no se esta realizando una reimpresión
            if (this.reimprimirSerial == null || this.reimprimirSerial.isEmpty()) {
                LOG.log(Level.INFO, "Impresión serial - consultar serial inicio  {0}", super.getUserLogin());
                ctrlAsignarSerial = CtrlAsignarSerial.getAsignacionSerial(usuarioOficinaMovil ? oficinaMovil : this.oficina);
                BigInteger serial = ctrlAsignarSerial.asignarSerial(usuarioOficinaMovil ? oficinaMovil : oficina, tipoRC.toUpperCase(), new BigInteger(this.serialAsignar), locale, this.usuario.getLogin());
                LOG.log(Level.INFO, "Impresión serial - consultar serial fin  {0}", super.getUserLogin());
                if (serial == null) {
                    FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, ctrlAsignarSerial.getMsgResultado(), null);
                    FacesContext.getCurrentInstance().addMessage(null, facesMessage);
                    return;
                }
            }

            List<Notas> notas = null;

            final Integer idRC;
            final String idParam;
            final String reportPath;
            final String nombreArchivo;
            final String notasString;
            final boolean matrixPunto = !(this.argollado.equals("O") && this.conArgollado.equals("S"));
            final String rutaConversion = PropertyGetter.getConfigProperty("RUTA_SERIAL");
            final String archivoRcxDiligenciado;
            final String extension = PropertyGetter.getConfigProperty("PLANTILLA_SERIAL_EXTENSION");
            
            //Se busca el registro al cual se imprimira para optener las notas.
            if (tipoRC.equals(Rcd.class.getSimpleName())) {
                this.rcdSeleccionado = (Rcd) this.objectRCx;

                if (this.reimprimirSerial == null || this.reimprimirSerial.isEmpty()) {
                    this.rcdSeleccionado.setSerial(serialAsignar);
                    LOG.log(Level.INFO, "Impresión serial - actualizar serial RCD inicio  {0}", super.getUserLogin());
                    JpaGenericController<Rcd> dao = new JpaGenericController<Rcd>(Rcd.class);
                    dao.update(this.rcdSeleccionado, new String[] {"serial"}, rcdSeleccionado.getSerial());
                    LOG.log(Level.INFO, "Impresión serial - actualizar serial RCD fin {0}", super.getUserLogin());
                    

                    grabado = true;
                }

                //para la presentación de las notas en el reporte.
                idRC = this.rcdSeleccionado.getIdRCD();

                archivoRcxDiligenciado = this.rcdSeleccionado.getCodOficinaRCD().getCodOficina()
                        + "_" + this.rcdSeleccionado.getSerial() + "_"
                        + DateOperations.getFechaFormateada(this.rcdSeleccionado.getFechaInscripcion(), DateOperations.DATE_FORMAT_YYYY_MM_DD)
                        + "_" + this.usuario.getLogin() + "_"
                        + DateOperations.getFechaFormateada(new Date(), DateOperations.DATE_FORMAT_YYYYMMDDHHMMSS);

                if (this.rcdSeleccionado != null && this.rcdSeleccionado.getNotas() != null) {
                    notas = NotaParser.stringToNotas(this.rcdSeleccionado.getNotas());
                }

                idParam = "idRC";
                if (this.argollado.equals("O") && this.conArgollado.equals("S")) {
                    reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/SerialRCD-LS.jasper");
                } else {
                    reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/SerialRCD-MP.jasper");
                }
                nombreArchivo = "Defuncion";
            } else if (tipoRC.equals(Rcm.class.getSimpleName())) {
                this.rcmSeleccionado = (Rcm) this.objectRCx;

                if (this.reimprimirSerial == null || this.reimprimirSerial.isEmpty()) {
                    this.rcmSeleccionado.setSerial(serialAsignar);
                    LOG.log(Level.INFO, "Impresión serial - actualizar serial RCM inicio  {0}", super.getUserLogin());
                    JpaGenericController<Rcm> dao = new JpaGenericController<Rcm>(Rcm.class);
                    dao.update(this.rcmSeleccionado, new String[] {"serial"}, rcmSeleccionado.getSerial());
                    LOG.log(Level.INFO, "Impresión serial - actualizar serial RCM fin  {0}", super.getUserLogin());

                    grabado = true;
                }

                //para la presentación de las notas en el reporte.
                idRC = this.rcmSeleccionado.getIdRCM();

                archivoRcxDiligenciado = this.rcmSeleccionado.getCodOficinaRCM().getCodOficina()
                        + "_" + this.rcmSeleccionado.getSerial() + "_"
                        + DateOperations.getFechaFormateada(this.rcmSeleccionado.getFechaInscripcion(), DateOperations.DATE_FORMAT_YYYY_MM_DD)
                        + "_" + this.usuario.getLogin() + "_"
                        + DateOperations.getFechaFormateada(new Date(), DateOperations.DATE_FORMAT_YYYYMMDDHHMMSS);

                if (this.rcmSeleccionado != null && this.rcmSeleccionado.getNotas() != null) {
                    notas = NotaParser.stringToNotas(this.rcmSeleccionado.getNotas());
                }

                idParam = "idRCM";
                if (this.argollado.equals("O") && this.conArgollado.equals("S")) {
                    reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/SerialRCM-LS.jasper");
                } else {
                    reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/SerialRCM-MP.jasper");
                }
                nombreArchivo = "Matrimonio";
            } else if (tipoRC.equals(Rcn.class.getSimpleName())) {
                this.rcnSeleccionado = (Rcn) this.objectRCx;

                if (this.reimprimirSerial == null || this.reimprimirSerial.isEmpty()) {
                    //Se verifica si se asigna o no un Nuip.
                    if (tipoRC.equals(Rcn.class.getSimpleName())
                            && this.rcnSeleccionado.getClaseDocIdentidadInscrito() != null
                            && (this.rcnSeleccionado.getClaseDocIdentidadInscrito().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"))
                            || this.rcnSeleccionado.getClaseDocIdentidadInscrito().getClaseDoc().equals(PropertyGetter.getConfigProperty("PASAPORTE"))
                            || this.rcnSeleccionado.getClaseDocIdentidadInscrito().getClaseDoc().equals(PropertyGetter.getConfigProperty("DOCUMENTO_EXTRANJERO"))
                            || this.rcnSeleccionado.getClaseDocIdentidadInscrito().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))
                            || this.rcnSeleccionado.getClaseDocIdentidadInscrito().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"))
                            || this.rcnSeleccionado.getClaseDocIdentidadInscrito().getClaseDoc().equals(PropertyGetter.getConfigProperty("CEDULA_EXTRANJERA")))
                            && (this.rcnSeleccionado.getNumeroDocIdentidadInscrito() == null
                            || this.rcnSeleccionado.getNumeroDocIdentidadInscrito().isEmpty())) {
                        asignarNuip = true;
                        ctrlAsignarNUIP = CtrlAsignarNUIP.getAsignacionNuip();
                        LOG.log(Level.INFO, "Impresión serial - consultar NUIP inicio {0}. con rcn {1}.", new Object[]{super.getUserLogin(), this.rcnSeleccionado.getIdRCN()});
                        List<BigInteger> listaNuipSirc = new ArrayList<>();
                        BigInteger nuip = ctrlAsignarNUIP.asignarNuip(usuarioOficinaMovil ? oficinaMovil : oficina, locale, listaNuipSirc, super.getUserLogin());
                        LOG.log(Level.INFO, "Impresión serial - consuñtar NUIP fin {0}. con rcn {1} y nuip {2}.", 
                                new Object[]{super.getUserLogin(), this.rcnSeleccionado.getIdRCN(), this.rcnSeleccionado.getNumeroDocIdentidadInscrito() != null ? this.rcnSeleccionado.getNumeroDocIdentidadInscrito() : ""}
                        );
                        if (nuip == null) {
                            FacesMessage facesMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, ctrlAsignarSerial.getMsgResultado(), null);
                            FacesContext.getCurrentInstance().addMessage(null, facesMessage);
                            ctrlAsignarNUIP.terminar(false);
                            return;
                        } else {
                            this.rcnSeleccionado.setNumeroDocIdentidadInscrito(String.valueOf(nuip));
                        }
                    }

                    this.rcnSeleccionado.setSerial(serialAsignar);
                    LOG.log(Level.INFO, "Impresión serial - actualizar serial RCN inicio  {0}", super.getUserLogin());
                    JpaGenericController<Rcn> dao = new JpaGenericController<Rcn>(Rcn.class);
                    dao.update(this.rcnSeleccionado, new String[] { "numeroDocIdentidadInscrito", "serial"}, rcnSeleccionado.getNumeroDocIdentidadInscrito(), rcnSeleccionado.getSerial());
                    LOG.log(Level.INFO, "Impresión serial - actualizar serial RCN fin  {0}", super.getUserLogin());
                    

                    grabado = true;
                }

                if (this.reimprimirSerial == null || this.reimprimirSerial.isEmpty()) {
                    //se finaliza la asignación de serial si fue requerida.

                    if (ctrlAsignarSerial != null) {
                        LOG.log(Level.INFO, "Impresión serial - actualizar tabla rango serial inicio  {0}", super.getUserLogin());
                        ctrlAsignarSerial.terminar(grabado);
                        LOG.log(Level.INFO, "Impresión serial - actualizar tabla rango serial fin {0}", super.getUserLogin());
                    }

                    //Se finaliza la asignación si fue requerida.
                    if (asignarNuip && ctrlAsignarNUIP != null) {
                        LOG.log(Level.INFO, "Impresión serial - actualizar tabla rango NUIP inicio  {0}. con rcn {1} y nuip {2}", 
                                new Object[]{super.getUserLogin(), this.rcnSeleccionado.getIdRCN(), this.rcnSeleccionado.getNumeroDocIdentidadInscrito() != null ? this.rcnSeleccionado.getNumeroDocIdentidadInscrito() : ""}
                        );
                        ctrlAsignarNUIP.terminar(grabado);
                        LOG.log(Level.INFO, "Impresión serial - actualizar tabla rango NUIP fin {0}. con rcn {1} y nuip {2}", 
                                new Object[]{super.getUserLogin(), this.rcnSeleccionado.getIdRCN(), this.rcnSeleccionado.getNumeroDocIdentidadInscrito() != null ? this.rcnSeleccionado.getNumeroDocIdentidadInscrito() : ""}
                        );
                    }
                }

                //para la presentación de las notas en el reporte.
                if (this.rcnSeleccionado == null) {
                    return;
                }

                idRC = this.rcnSeleccionado.getIdRCN();

                archivoRcxDiligenciado = this.rcnSeleccionado.getCodOficina().getCodOficina()
                        + "_" + this.rcnSeleccionado.getSerial() + "_"
                        + DateOperations.getFechaFormateada(this.rcnSeleccionado.getFechaInscripcion(), DateOperations.DATE_FORMAT_YYYY_MM_DD)
                        + "_" + this.usuario.getLogin() + "_"
                        + DateOperations.getFechaFormateada(new Date(), DateOperations.DATE_FORMAT_YYYYMMDDHHMMSS);

                if (this.rcnSeleccionado != null && this.rcnSeleccionado.getNotas() != null) {
                    notas = NotaParser.stringToNotas(this.rcnSeleccionado.getNotas());
                }

                idParam = "idRCN";
                if (this.argollado.equals("O") && this.conArgollado.equals("S")) {
                    reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/SerialRCN-LS.jasper");
                } else {
                    reportPath = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/SerialRCN-MP.jasper");
                }
                nombreArchivo = "Nacimiento";
            } else {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "impresion.error.rc.indefinido",
                        FacesMessage.SEVERITY_ERROR);

                return;
            }
            /** 
			* Project: HU-47
			* DefHU: Mejoras al libro de varios
			* autor: Harold Alzate
			* Motivo: Regla de negocio que asigna tomo-folio a libro de varios inicia
			*/ 
            JpaGenericController<LibroVarios> jpaLibroVarios = new JpaGenericController<>(LibroVarios.class);
            List<LibroVarios> libroVars =  jpaLibroVarios.findQuery("LibroVarios.findByIdRcx", new String[] {"idRcx"}, idRC);
            if(libroVars != null && !libroVars.isEmpty()){
                LibroVarios libroVariosResult = libroVars.iterator().next();
                if(libroVariosResult.getTomo() == null){
                    LibroVariosService libroVService = new LibroVariosService();
                    List<Parametro> parametros = libroVService.consultarParametroNroDeFolios();
                    int NRO_FOLIOS_PARAM = Integer.parseInt(parametros.get(0).getValor());

                    CodLibroVarios response = this.codLibroVariosDao.consultarConsecutivo(oficina);
                    CodLibroVarios responseNew = new CodLibroVarios();
                    Integer periodo = Integer.parseInt(DateOperations.getFechaFormateada(new Date(), "yyyy"));
                    if (response != null) {
                        Integer numLibro = response.getNumLibro();
                        if(response.getNumLibro() + 1 <= NRO_FOLIOS_PARAM){
                            response.setNumLibro(response.getNumLibro() +1);
                        } else {
                            response.setTomo(response.getTomo() +1);
                            response.setNumLibro(1);
                        }
                        responseNew.setCodOficina(response.getCodOficina());
                        responseNew.setPeriodo(periodo);
                        responseNew.setTomo(response.getTomo());
                        responseNew.setNumLibro(response.getNumLibro());
                        responseNew.setComentario(response.getComentario());
                        responseNew.setUsuario(this.getUserLogin());
                        responseNew.setFechaYHoraGrabacion(new Date());
                        if(!response.getNumLibro().equals(1) || numLibro.equals(0)){
                            responseNew.setId(response.getId());
                        }
                        this.codLibroVariosDao.edit(responseNew);
                        libroVariosResult.setTomo(response.getTomo());
                        libroVariosResult.setNumLibro(response.getNumLibro());
                        libroVariosCtrl.edit(libroVariosResult);
                        String notasTemp = null;
                        switch (nombreArchivo){
                            case "Nacimiento":
                                notasTemp = this.rcnSeleccionado.getNotas();
                                notasTemp = notasTemp.replace(NOTA_LIBRO_VARIOS, "");
                                notasTemp = notasTemp.replace(NOTA_DESCR_LIBRO_VARIOS+"=", NOTA_DESCR_LIBRO_VARIOS + " " + TEXTO_DESCR_TOMO_LIBRO_VARIOS + " "+ response.getTomo() + "; " + NOTA_LIBRO_VARIOS + " " + response.getNumLibro() + "=");
                                this.rcnSeleccionado.setNotas(notasTemp);
                                rcnCtrl.edit(this.rcnSeleccionado);
                                JpaGenericController<Rcn> jpaRcn = new JpaGenericController<>(Rcn.class);
                                this.rcnSeleccionado =  jpaRcn.findQuery("Rcn.findByIdRCN", new String[] {"idRCN"}, idRC).iterator().next();
                                if (this.rcnSeleccionado != null && this.rcnSeleccionado.getNotas() != null) {
                                    notas = NotaParser.stringToNotas(this.rcnSeleccionado.getNotas());
                                }
                                break;
                            case "Matrimonio":
                                notasTemp = this.rcmSeleccionado.getNotas();
                                notasTemp = notasTemp.replace(NOTA_DESCR_LIBRO_VARIOS+""+NOTA_LIBRO_VARIOS, NOTA_DESCR_LIBRO_VARIOS + " " + TEXTO_DESCR_TOMO_LIBRO_VARIOS + " "+ response.getTomo() + "; " + NOTA_LIBRO_VARIOS + " " + response.getNumLibro());
                                this.rcmSeleccionado.setNotas(notasTemp);
                                rcmCtrl.edit(this.rcmSeleccionado);
                                JpaGenericController<Rcm> jpaRcm = new JpaGenericController<>(Rcm.class);
                                this.rcmSeleccionado =  jpaRcm.findQuery("Rcm.findByIdRCM", new String[] {"idRCM"}, idRC).iterator().next();
                                if (this.rcmSeleccionado != null && this.rcmSeleccionado.getNotas() != null) {
                                    notas = NotaParser.stringToNotas(this.rcmSeleccionado.getNotas());
                                }
                                break;
                            case "Defuncion":
                                notasTemp = this.rcdSeleccionado.getNotas();
                                notasTemp = notasTemp.replace(NOTA_LIBRO_VARIOS, "");
                                notasTemp = notasTemp.replace(NOTA_DESCR_LIBRO_VARIOS+"=", NOTA_DESCR_LIBRO_VARIOS + " " + TEXTO_DESCR_TOMO_LIBRO_VARIOS + " "+ response.getTomo() + "; " + NOTA_LIBRO_VARIOS + " " + response.getNumLibro() + "=");
                                this.rcdSeleccionado.setNotas(notasTemp);
                                rcdCtrl.edit(this.rcdSeleccionado);
                                JpaGenericController<Rcd> jpaRcd = new JpaGenericController<>(Rcd.class);
                                this.rcdSeleccionado =  jpaRcd.findQuery("Rcd.findByIdRCD", new String[] {"idRCD"}, idRC).iterator().next();
                                if (this.rcdSeleccionado != null && this.rcdSeleccionado.getNotas() != null) {
                                    notas = NotaParser.stringToNotas(this.rcdSeleccionado.getNotas());
                                }
                                break;
                        }
                    }
                }
            }   
            // Regla de negocio que asigna tomo-folio a libro de varios finaliza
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

            if (!matrixPunto) {
                LOG.log(Level.INFO, "Impresión serial - generar reporte PDF inicio  {0}", super.getUserLogin());
                JpaGenericController dao = new JpaGenericController(null);
                final EntityManager em = dao.getEntityManager();

                Session hibernateSession = em.unwrap(Session.class);

                hibernateSession.doWork(new Work() {
                    @Override
                    public void execute(Connection c) throws SQLException {
                        try {
                            String extension = matrixPunto ? "ps" : "pdf";

                            Map parameters = new HashMap();
                            parameters.put(JRJpaQueryExecuterFactory.PARAMETER_JPA_ENTITY_MANAGER, em);
                            parameters.put("NOTAS_STRING", notasString);
                            parameters.put(idParam, idRC);

                            JasperPrint print = JasperFillManager.fillReport(reportPath, parameters, c);

                            for (int i = print.getPages().size() - 1; i >= 0; i--) {
                                JRPrintPage page = print.getPages().get(i);

                                if (page.getElements() == null || page.getElements().isEmpty()) {
                                    print.getPages().remove(i);
                                }
                            }

                            HttpServletResponse httpServletResponse
                                    = (HttpServletResponse) FacesContext.getCurrentInstance().getExternalContext().getResponse();

                            httpServletResponse.setContentType("application/" + extension);
                            httpServletResponse.addHeader("Content-disposition", "attachment; filename=\"RegistroCivil" + nombreArchivo + "." + extension + "\"");

                            ServletOutputStream servletOutputStream = httpServletResponse.getOutputStream();

                            JasperExportManager.exportReportToPdfStream(print, servletOutputStream);

                            servletOutputStream.flush();
                            servletOutputStream.close();

                            FacesContext.getCurrentInstance().responseComplete();
                        } catch (JRException ex) {
                            Logger.getLogger(CtrlImpresionRCx.class.getName()).log(Level.SEVERE, null, ex);
                        } catch (IOException ex) {
                            Logger.getLogger(CtrlImpresionRCx.class.getName()).log(Level.SEVERE, null, ex);
                        }
                    }
                });
                LOG.log(Level.INFO, "Impresión serial - generar reporte PDF fin {0}", super.getUserLogin());
            } else {
                LOG.log(Level.INFO, "Impresión serial - generar reporte matriz inicio {0}", super.getUserLogin());
                if (tipoRC.equals(Rcd.class.getSimpleName())) {
                    llenarPlantillaRCD(archivoRcxDiligenciado + "." + extension, notasString);
                } else if (tipoRC.equals(Rcm.class.getSimpleName())) {
                    llenarPlantillaRCM(archivoRcxDiligenciado + "." + extension, notasString);
                } else if (tipoRC.equals(Rcn.class.getSimpleName())) {
                    llenarPlantillaRCN(archivoRcxDiligenciado + "." + extension, notasString);
                }

                File archivoPDF = new File(rutaConversion, archivoRcxDiligenciado + "." + extension);

                HttpServletResponse httpServletResponse
                        = (HttpServletResponse) FacesContext.getCurrentInstance().getExternalContext().getResponse();

                httpServletResponse.setContentType("application/" + extension);
                httpServletResponse.addHeader("Content-disposition", "attachment; filename=\"RegistroCivil" + nombreArchivo + "." + extension + "\"");

                ServletOutputStream servletOutputStream = httpServletResponse.getOutputStream();

                if (archivoPDF.exists()) {
                    Files.copy(archivoPDF.toPath(), servletOutputStream);
                }

                servletOutputStream.flush();
                servletOutputStream.close();

                FacesContext.getCurrentInstance().responseComplete();

                archivoPDF.delete();
                LOG.log(Level.INFO, "Impresión serial - generar reporte matriz fin {0}", super.getUserLogin());
            }

            if (!notasRC.isEmpty()) {
                Map<String, Object> params = new HashMap<String, Object>();
                params.put("tipoRC", this.tipoRC);
                params.put("idRC", idRC);

                daoNotaRCTemp.destroyElements("NotaRCTemp.delByRC", params);
            }

            this.registroImpreso = Boolean.TRUE;
        } catch (Exception e) {
            grabado = false;

            this.registroImpreso = Boolean.FALSE;
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.error.impresion", FacesMessage.SEVERITY_ERROR, e.getMessage());
            Logger.getLogger(CtrlImpresionRCx.class.getName()).log(Level.SEVERE, "Imprimir RCx", e);
        } finally {
            if (this.reimprimirSerial == null || this.reimprimirSerial.isEmpty()) {
                //se finaliza la asignación de serial si fue requerida.
                if (ctrlAsignarSerial != null) {
                    ctrlAsignarSerial.terminar(grabado);
                }

                //Se finaliza la asignación si fue requerida.
                if (asignarNuip && ctrlAsignarNUIP != null) {
                    ctrlAsignarNUIP.terminar(grabado);
                }
            }
        }
    }

    /**
     * <p>
     * Método encargado de llenar la plantilla de registros civiles de defunción
     * y crear un nuevo archivo para el registro seleccionado.</p>
     *
     * @param nombreRegistro nombre del archivo de impresión a generar.
     *
     * @param notasRegistro notas a ingresar en el archivo a generar.
     *
     * <p>
     * Leonardo Reyes - 2016-08-08.</p>
     */
    private void llenarPlantillaRCD(String nombreRegistro, String notasRegistro) throws FileNotFoundException, IOException {
        String rutaBase = PropertyGetter.getConfigProperty("RUTA_SERIAL");

        File origen = new File(rutaBase, PropertyGetter.getConfigProperty("PLANTILLA_SERIAL_RCD")
                + "." + PropertyGetter.getConfigProperty("PLANTILLA_SERIAL_EXTENSION"));
        File destino = new File(rutaBase, nombreRegistro);

        String tipoRegLabel = PropertyGetter.getConfigProperty("IMP_TIPO_REG");
        String tipoNotLabel = PropertyGetter.getConfigProperty("IMP_TIPO_NOT");
        String tipoCorLabel = PropertyGetter.getConfigProperty("IMP_TIPO_CON");
        String tipoConLabel = PropertyGetter.getConfigProperty("IMP_TIPO_COR");
        String tipoInsLabel = PropertyGetter.getConfigProperty("IMP_TIPO_INS");
        String codOf1Label = PropertyGetter.getConfigProperty("IMP_CODIGO_OFICINA_UNO");
        String codOf2Label = PropertyGetter.getConfigProperty("IMP_CODIGO_OFICINA_DOS");
        String codOf3Label = PropertyGetter.getConfigProperty("IMP_CODIGO_OFICINA_TRES");
        String lugarOficinaLabel = PropertyGetter.getConfigProperty("IMP_LUGAR_OFICINA");
        String nombresInscritoLabel = PropertyGetter.getConfigProperty("IMP_INSCRITO_NOMBRES");
        String docIdInsLabel = PropertyGetter.getConfigProperty("IMP_INSCRITO_DOC_ID");
        String sexoLabel = PropertyGetter.getConfigProperty("IMP_GENERO");
        String lugarDefLabel = PropertyGetter.getConfigProperty("IMP_LUGAR_DEFUNCION");
        String anoDef1Label = PropertyGetter.getConfigProperty("IMP_ANO_DEFUNCION_UNO");
        String anoDef2Label = PropertyGetter.getConfigProperty("IMP_ANO_DEFUNCION_DOS");
        String anoDef3Label = PropertyGetter.getConfigProperty("IMP_ANO_DEFUNCION_TRES");
        String anoDef4Label = PropertyGetter.getConfigProperty("IMP_ANO_DEFUNCION_CUATRO");
        String mesDef1Label = PropertyGetter.getConfigProperty("IMP_MES_DEFUNCION_UNO");
        String mesDef2Label = PropertyGetter.getConfigProperty("IMP_MES_DEFUNCION_DOS");
        String mesDef3Label = PropertyGetter.getConfigProperty("IMP_MES_DEFUNCION_TRES");
        String diaDef1Label = PropertyGetter.getConfigProperty("IMP_DIA_DEFUNCION_UNO");
        String diaDef2Label = PropertyGetter.getConfigProperty("IMP_DIA_DEFUNCION_DOS");
        String horaDefLabel = PropertyGetter.getConfigProperty("IMP_HORA_DEF");
        String numCertificadoLabel = PropertyGetter.getConfigProperty("IMP_NUMERO_RECTIFICADO");
        String juzgadoLabel = PropertyGetter.getConfigProperty("IMP_JUZGADO");
        String anoSen1Label = PropertyGetter.getConfigProperty("IMP_ANO_SENTENCIA_UNO");
        String anoSen2Label = PropertyGetter.getConfigProperty("IMP_ANO_SENTENCIA_DOS");
        String anoSen3Label = PropertyGetter.getConfigProperty("IMP_ANO_SENTENCIA_TRES");
        String anoSen4Label = PropertyGetter.getConfigProperty("IMP_ANO_SENTENCIA_CUATRO");
        String mesSen1Label = PropertyGetter.getConfigProperty("IMP_MES_SENTENCIA_UNO");
        String mesSen2Label = PropertyGetter.getConfigProperty("IMP_MES_SENTENCIA_DOS");
        String mesSen3Label = PropertyGetter.getConfigProperty("IMP_MES_SENTENCIA_TRES");
        String diaSen1Label = PropertyGetter.getConfigProperty("IMP_DIA_SENTENCIA_UNO");
        String diaSen2Label = PropertyGetter.getConfigProperty("IMP_DIA_SENTENCIA_DOS");
        String docAutorizacionLabel = PropertyGetter.getConfigProperty("IMP_DOCUMENTO_AUTORIZACION");
        String docCertificadoLabel = PropertyGetter.getConfigProperty("IMP_DOCUMENTO_CERTIFICADO");
        String funcionarioLabel = PropertyGetter.getConfigProperty("IMP_FUNCIONARIO");
        String cargoFuncionarioLabel = PropertyGetter.getConfigProperty("IMP_CARGO_FUNCIONARIO");
        String nombresDenuncianteLabel = PropertyGetter.getConfigProperty("IMP_DENUNCIANTE_NOMBRES");
        String docIdDenLabel = PropertyGetter.getConfigProperty("IMP_DENUNCIANTE_DOC_ID");
        String primerTestigoLabel = PropertyGetter.getConfigProperty("IMP_TESTIGO_UNO_NOMBRES");
        String docIdTes1Label = PropertyGetter.getConfigProperty("IMP_TESTIGO_UNO_DOC_ID");
        String firmaTes1Label = PropertyGetter.getConfigProperty("IMP_TESTIGO_UNO_FIRMA");
        String segundoTestigoLabel = PropertyGetter.getConfigProperty("IMP_TESTIGO_DOS_NOMBRES");
        String docIdTes2Label = PropertyGetter.getConfigProperty("IMP_TESTIGO_DOS_DOC_ID");
        String firmaTes2Label = PropertyGetter.getConfigProperty("IMP_TESTIGO_DOS_FIRMA");
        String anoIns1Label = PropertyGetter.getConfigProperty("IMP_ANO_INSCRIPCION_UNO");
        String anoIns2Label = PropertyGetter.getConfigProperty("IMP_ANO_INSCRIPCION_DOS");
        String anoIns3Label = PropertyGetter.getConfigProperty("IMP_ANO_INSCRIPCION_TRES");
        String anoIns4Label = PropertyGetter.getConfigProperty("IMP_ANO_INSCRIPCION_CUATRO");
        String mesIns1Label = PropertyGetter.getConfigProperty("IMP_MES_INSCRIPCION_UNO");
        String mesIns2Label = PropertyGetter.getConfigProperty("IMP_MES_INSCRIPCION_DOS");
        String mesIns3Label = PropertyGetter.getConfigProperty("IMP_MES_INSCRIPCION_TRES");
        String diaIns1Label = PropertyGetter.getConfigProperty("IMP_DIA_INSCRIPCION_UNO");
        String diaIns2Label = PropertyGetter.getConfigProperty("IMP_DIA_INSCRIPCION_DOS");
        String atorizaLabel = PropertyGetter.getConfigProperty("IMP_AUTORIZA");
        String notasLabel = PropertyGetter.getConfigProperty("IMP_NOTAS");

        //Para los municipios
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
        ANIGenericController<Particula> daoParticula = new ANIGenericController<Particula>(Particula.class);
        Mpio mpio;
        Particula part;

        String[] meses = PropertyGetter.getConfigProperty("PLANTILLA_MESES").split(",");

        //Se construye el nombre del lugar de la oficina, llenando con * el espacio vacío.
        mpio = daoMpio.find("Mpio.findByPaisMpioDepto",
                new String[]{"pais", "mpio", "depto"},
                this.rcdSeleccionado.getCodOficinaRCD().getPais().getCodPais(),
                this.rcdSeleccionado.getCodOficinaRCD().getMpio(),
                this.rcdSeleccionado.getCodOficinaRCD().getDepto().getCodDepto()
        );

        String lugarOficinaDescr = this.rcdSeleccionado.getCodOficinaRCD().getPais().getDescripcion().toUpperCase();
        if (this.rcdSeleccionado.getCodOficinaRCD().getDepto() != null) {
            if (this.rcdSeleccionado.getCodOficinaRCD().getDepto().getCodDepto() > 0) {
                lugarOficinaDescr += " - " + this.rcdSeleccionado.getCodOficinaRCD().getDepto().getDescripcion().toUpperCase();
            }
        }

        if (this.rcdSeleccionado.getCodOficinaRCD().getDepto() != null) {
            lugarOficinaDescr += " - " + mpio.getDescripcion().toUpperCase();
        }

        lugarOficinaDescr += " - " + this.rcdSeleccionado.getCodOficinaRCD().getDescripcion().toUpperCase();

        lugarOficinaDescr += " " + String.format("%" + (Math.abs(lugarOficinaDescr.length() - 68) + 1) + "s", "*").replace(" ", " *");

        //Se construye el nombre del inscrito, llenando con * el espacio vacío.
        part = this.rcdSeleccionado.getParticulaFallecido() != null && this.rcdSeleccionado.getParticulaFallecido().matches("\\d+")
                ? daoParticula.find(new Integer(this.rcdSeleccionado.getParticulaFallecido()))
                : null;

        String nombreInscrito = this.rcdSeleccionado.getApellido1Fallecido().toUpperCase()
                + (part == null ? "" : " " + part.getPARDescr().toUpperCase())
                + (this.rcdSeleccionado.getApellido2Fallecido() == null || this.rcdSeleccionado.getApellido2Fallecido().trim().isEmpty() ? "" : " " + this.rcdSeleccionado.getApellido2Fallecido().toUpperCase())
                + " " + this.rcdSeleccionado.getNombre1Fallecido().toUpperCase()
                + (this.rcdSeleccionado.getNombre2Fallecido() == null || this.rcdSeleccionado.getNombre2Fallecido().trim().isEmpty() ? "" : " " + this.rcdSeleccionado.getNombre2Fallecido().toUpperCase());

        nombreInscrito = nombreInscrito.trim();
        nombreInscrito += " " + String.format("%" + (Math.abs(nombreInscrito.length() - 68) + 1) + "s", "*").replace(" ", " *");

        //Se construye el texto del documento de identidad del inscrito, llenando con * el espacio vacío.
        String docIdInscrito = "";
        if (this.rcdSeleccionado.getClaseDocIdentidadFallecido() != null) {
            if (this.rcdSeleccionado.getClaseDocIdentidadFallecido().getClaseDoc().equalsIgnoreCase(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                docIdInscrito += this.rcdSeleccionado.getClaseDocIdentidadFallecido().getDescripcion().trim().toUpperCase();
            } else {
                docIdInscrito += this.rcdSeleccionado.getClaseDocIdentidadFallecido().getClaseDoc().trim().toUpperCase();
            }
        }
        if (this.rcdSeleccionado.getNumDocIdentidadFallecido() != null) {
            if (!this.rcdSeleccionado.getNumDocIdentidadFallecido().isEmpty()) {
                docIdInscrito += " No. ";
                docIdInscrito += convertirANumero(this.rcdSeleccionado.getNumDocIdentidadFallecido());
            }
        }

        docIdInscrito += " " + String.format("%" + (Math.abs(docIdInscrito.length() - 42) + 1) + "s", "*").replace(" ", " *");

        //Se construye el texto del sexo, llenando con * el espacio vacío.
        String genero = this.rcdSeleccionado.getSexo() != null ? this.rcdSeleccionado.getSexo().getDescripcion().trim().toUpperCase() : "";
        genero += " " + String.format("%" + (Math.abs(genero.length() - 24) + 1) + "s", "*").replace(" ", " *");

        //Se construye el texto del lugar de defunción, llenando con * el espacio vacío.
        String lugarDefuncionDesc
                = (this.rcdSeleccionado.getPaisDefuncion() != null ? this.rcdSeleccionado.getPaisDefuncion().getDescripcion().toUpperCase() : "")
                + (this.rcdSeleccionado.getDeptoDefuncion() != null
                ? this.rcdSeleccionado.getDeptoDefuncion().getCodDepto() > 0 ? " - " + this.rcdSeleccionado.getDeptoDefuncion().getDescripcion() : ""
                : "")
                + (this.rcdSeleccionado.getMpioDefuncion() == null ? "" : " - " + this.rcdSeleccionado.getMpioDefuncion().getDescripcion().toUpperCase())
                + (this.rcdSeleccionado.getCorregDefuncion() == null ? "" : " - " + this.rcdSeleccionado.getCorregDefuncion().getDescripcion().toUpperCase());

        lugarDefuncionDesc += " " + String.format("%" + (Math.abs(lugarDefuncionDesc.length() - 68) + 1) + "s", "*").replace(" ", " *");

        //Se formatea la fecha de defunción;
        String anoDefuncion = this.rcdSeleccionado.getFechaDefuncion() != null
                ? DateOperations.getFechaFormateada(this.rcdSeleccionado.getFechaDefuncion(), "yyyy")
                : null;
        String mesDefuncion = this.rcdSeleccionado.getFechaDefuncion() != null
                ? meses[new Integer(DateOperations.getFechaFormateada(this.rcdSeleccionado.getFechaDefuncion(), "MM")) - 1]
                : null;
        String diaDefuncion = this.rcdSeleccionado.getFechaDefuncion() != null
                ? DateOperations.getFechaFormateada(this.rcdSeleccionado.getFechaDefuncion(), "dd")
                : null;

        //Se construye el texto del número de certificado de defunción a mostrar.
        String numCertificadoDefuncion = this.rcdSeleccionado.getNumCertificadoDefuncion() != null
                ? this.rcdSeleccionado.getNumCertificadoDefuncion()
                : "";
        numCertificadoDefuncion += " " + String.format("%" + (Math.abs(numCertificadoDefuncion.length() - 21) + 1) + "s", "*").replace(" ", " *");

        //Se construye el texto del juzgago a mostrar.
        String juzgado = this.rcdSeleccionado.getJuzgado() != null ? this.rcdSeleccionado.getJuzgado() : "";
        juzgado += " " + String.format("%" + (Math.abs(juzgado.length() - 21) + 1) + "s", "*").replace(" ", " *");

        //Se formatea la fecha de sentencia;
        String anoSentencia = this.rcdSeleccionado.getFechaSentencia() != null
                ? DateOperations.getFechaFormateada(this.rcdSeleccionado.getFechaSentencia(), "yyyy")
                : null;
        String mesSentencia = this.rcdSeleccionado.getFechaSentencia() != null
                ? meses[new Integer(DateOperations.getFechaFormateada(this.rcdSeleccionado.getFechaSentencia(), "MM")) - 1]
                : null;
        String diaSentencia = this.rcdSeleccionado.getFechaSentencia() != null
                ? DateOperations.getFechaFormateada(this.rcdSeleccionado.getFechaSentencia(), "dd")
                : null;

        //Se construye el texto con los nombres y el cargo del funcionario a mostrar.
        String funcionario = this.rcdSeleccionado.getNombresFuncionario() != null ? this.rcdSeleccionado.getNombresFuncionario() : "";
        funcionario += " " + String.format("%" + (Math.abs(funcionario.length() - 30) + 1) + "s", "*").replace(" ", " *");

        String cargoFuncionario = this.rcdSeleccionado.getCargoFuncionario() != null ? this.rcdSeleccionado.getCargoFuncionario() : "";
        cargoFuncionario += " " + String.format("%" + (Math.abs(cargoFuncionario.length() - 30) + 1) + "s", "*").replace(" ", " *");

        //Se construye el nombre del denunciante, llenando con * el espacio vacío.
        part = this.rcdSeleccionado.getParticulaDenunciante() != null && this.rcdSeleccionado.getParticulaDenunciante().matches("\\d+")
                ? daoParticula.find(new Integer(this.rcdSeleccionado.getParticulaDenunciante()))
                : null;

        String nombreDenunciante
                = this.rcdSeleccionado.getTipoDeclarante() != null
                ? this.rcdSeleccionado.getTipoDeclarante().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO").charAt(0))
                ? (this.rcdSeleccionado.getTipoDeclaranteJuridico() != null
                ? this.rcdSeleccionado.getTipoDeclaranteJuridico().getDescripcion().trim().toUpperCase()
                : "")
                : ((this.rcdSeleccionado.getApellido1Denunciante() != null ? this.rcdSeleccionado.getApellido1Denunciante().toUpperCase() : "")
                + (part == null ? "" : " " + part.getPARDescr().toUpperCase())
                + (this.rcdSeleccionado.getApellido2Denunciante() == null || this.rcdSeleccionado.getApellido2Denunciante().trim().isEmpty() ? "" : " " + this.rcdSeleccionado.getApellido2Denunciante().toUpperCase())
                + " " + this.rcdSeleccionado.getNombre1Denunciante().toUpperCase()
                + (this.rcdSeleccionado.getNombre2Denunciante() == null || this.rcdSeleccionado.getNombre2Denunciante().trim().isEmpty() ? "" : " " + this.rcdSeleccionado.getNombre2Denunciante().toUpperCase()))
                : "";

        nombreDenunciante = nombreDenunciante.trim();
        nombreDenunciante += " " + String.format("%" + (Math.abs(nombreDenunciante.length() - 68) + 1) + "s", "*").replace(" ", " *");

        //Se construye el texto del documento de identidad del denunciante, llenando con * el espacio vacío.
        String docIdDenunciante = "";
        if (this.rcdSeleccionado.getClaseDocIdentidadDenunciante() != null) {
            if (this.rcdSeleccionado.getClaseDocIdentidadDenunciante().getClaseDoc().equalsIgnoreCase(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                docIdDenunciante += this.rcdSeleccionado.getClaseDocIdentidadDenunciante().getDescripcion().trim().toUpperCase();
            } else {
                docIdDenunciante += this.rcdSeleccionado.getClaseDocIdentidadDenunciante().getClaseDoc().trim().toUpperCase();
            }
        }
        if (this.rcdSeleccionado.getNumDocIdentidadDenunciante() != null) {
            if (!this.rcdSeleccionado.getNumDocIdentidadDenunciante().isEmpty()) {
                docIdDenunciante += " No. ";
                docIdDenunciante += convertirANumero(this.rcdSeleccionado.getNumDocIdentidadDenunciante());
            }
        }

        docIdDenunciante += " " + String.format("%" + (Math.abs(docIdDenunciante.length() - 42) + 1) + "s", "*").replace(" ", " *");

        //Se construye el nombre del primer testigo, llenando con * el espacio vacío.
        part = this.rcdSeleccionado.getParticulaTestigo1() != null && this.rcdSeleccionado.getParticulaTestigo1().matches("\\d+")
                ? daoParticula.find(new Integer(this.rcdSeleccionado.getParticulaTestigo1()))
                : null;

        String nombreTestigo1
                = (this.rcdSeleccionado.getApellido1Testigo1() != null ? this.rcdSeleccionado.getApellido1Testigo1().toUpperCase() : "")
                + (part == null ? "" : " " + part.getPARDescr().toUpperCase())
                + (this.rcdSeleccionado.getApellido2Testigo1() == null || this.rcdSeleccionado.getApellido2Testigo1().trim().isEmpty() ? "" : " " + this.rcdSeleccionado.getApellido2Testigo1().toUpperCase())
                + (this.rcdSeleccionado.getNombre1Testigo1() != null ? " " + this.rcdSeleccionado.getNombre1Testigo1().toUpperCase() : "")
                + (this.rcdSeleccionado.getNombre2Testigo1() == null || this.rcdSeleccionado.getNombre2Testigo1().trim().isEmpty() ? "" : " " + this.rcdSeleccionado.getNombre2Testigo1().toUpperCase());

        nombreTestigo1 = nombreTestigo1.trim();
        nombreTestigo1 += " " + String.format("%" + (Math.abs(nombreTestigo1.length() - 68) + 1) + "s", "*").replace(" ", " *");

        //Se construye el texto del documento de identidad del denunciante, llenando con * el espacio vacío.
        String docIdTestigo1 = "";
        if (this.rcdSeleccionado.getClaseDocIdentidadTestigo1() != null) {
            if (!this.rcdSeleccionado.getClaseDocIdentidadTestigo1().getClaseDoc().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                docIdTestigo1 += this.rcdSeleccionado.getClaseDocIdentidadTestigo1().getClaseDoc().trim().toUpperCase();
            }
        }
        if (this.rcdSeleccionado.getNumDocIdentidadTestigo1() != null) {
            if (!this.rcdSeleccionado.getNumDocIdentidadTestigo1().isEmpty()) {
                docIdTestigo1 += " No. ";
                docIdTestigo1 += convertirANumero(this.rcdSeleccionado.getNumDocIdentidadTestigo1());
            }
        }

        docIdTestigo1 += " " + String.format("%" + (Math.abs(docIdTestigo1.length() - 42) + 1) + "s", "*").replace(" ", " *");

        //Se construye el nombre del segundo testigo, llenando con * el espacio vacío.
        part = this.rcdSeleccionado.getParticulaTestigo2() != null && this.rcdSeleccionado.getParticulaTestigo2().matches("\\d+")
                ? daoParticula.find(new Integer(this.rcdSeleccionado.getParticulaTestigo2()))
                : null;

        String nombreTestigo2
                = (this.rcdSeleccionado.getApellido1Testigo2() != null ? this.rcdSeleccionado.getApellido1Testigo2().toUpperCase() : "")
                + (part == null ? "" : " " + part.getPARDescr().toUpperCase())
                + (this.rcdSeleccionado.getApellido2Testigo2() == null || this.rcdSeleccionado.getApellido2Testigo2().trim().isEmpty() ? "" : " " + this.rcdSeleccionado.getApellido2Testigo2().toUpperCase())
                + (this.rcdSeleccionado.getNombre1Testigo2() != null ? " " + this.rcdSeleccionado.getNombre1Testigo2().toUpperCase() : "")
                + (this.rcdSeleccionado.getNombre2Testigo2() == null || this.rcdSeleccionado.getNombre2Testigo2().trim().isEmpty() ? "" : " " + this.rcdSeleccionado.getNombre2Testigo2().toUpperCase());

        nombreTestigo2 = nombreTestigo2.trim();
        nombreTestigo2 += " " + String.format("%" + (Math.abs(nombreTestigo2.length() - 68) + 1) + "s", "*").replace(" ", " *");

        //Se construye el texto del documento de identidad del denunciante, llenando con * el espacio vacío.
        String docIdTestigo2 = "";
        if (this.rcdSeleccionado.getClaseDocIdentidadTestigo2() != null) {
            if (!this.rcdSeleccionado.getClaseDocIdentidadTestigo2().getClaseDoc().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                docIdTestigo2 += this.rcdSeleccionado.getClaseDocIdentidadTestigo2().getClaseDoc().trim().toUpperCase();
            }
        }
        if (this.rcdSeleccionado.getNumDocIdentidadTestigo2() != null) {
            if (!this.rcdSeleccionado.getNumDocIdentidadTestigo2().isEmpty()) {
                docIdTestigo2 += " No. ";
                docIdTestigo2 += convertirANumero(this.rcdSeleccionado.getNumDocIdentidadTestigo2());
            }
        }

        docIdTestigo2 += " " + String.format("%" + (Math.abs(docIdTestigo2.length() - 42) + 1) + "s", "*").replace(" ", " *");

        //Se formatea la fecha de inscripción;
        String anoInscripcion = this.rcdSeleccionado.getFechaInscripcion() != null
                ? DateOperations.getFechaFormateada(this.rcdSeleccionado.getFechaInscripcion(), "yyyy")
                : null;
        String mesInscripcion = this.rcdSeleccionado.getFechaInscripcion() != null
                ? meses[new Integer(DateOperations.getFechaFormateada(this.rcdSeleccionado.getFechaInscripcion(), "MM")) - 1]
                : null;
        String diaInscripcion = this.rcdSeleccionado.getFechaInscripcion() != null
                ? DateOperations.getFechaFormateada(this.rcdSeleccionado.getFechaInscripcion(), "dd")
                : null;

        //Se abre la plantilla.
        FileInputStream inputStream = new FileInputStream(origen);

        //Create Workbook instance holding reference to .xlsx file
        XSSFWorkbook workbook = new XSSFWorkbook(inputStream);

        inputStream.close();

        //Get first/desired sheet from the workbook
        XSSFSheet sheet = workbook.getSheetAt(0);

        //Iterate through each rows one by one
        Iterator<Row> rowIterator = sheet.iterator();

        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();

            //For each row, iterate through all the columns
            Iterator<Cell> cellIterator = row.cellIterator();

            while (cellIterator.hasNext()) {
                Cell cell = cellIterator.next();

                if (Cell.CELL_TYPE_FORMULA == cell.getCellType() || Cell.CELL_TYPE_STRING == cell.getCellType()) {
                    cell.setCellType(Cell.CELL_TYPE_STRING);

                    if (cell.getStringCellValue().equals(tipoRegLabel)) {
                        cell.setCellValue(
                                this.rcdSeleccionado.getCodOficinaRCD().getTipoOficina().getTipoOficina().trim().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"))
                                ? "X" : ""
                        );
                    } else if (cell.getStringCellValue().equals(tipoNotLabel)) {
                        cell.setCellValue(
                                this.rcdSeleccionado.getCodOficinaRCD().getTipoOficina().getTipoOficina().trim().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"))
                                ? "X" : ""
                        );
                    } else if (cell.getStringCellValue().equals(tipoCorLabel)) {
                        cell.setCellValue(
                                this.rcdSeleccionado.getCodOficinaRCD().getTipoOficina().getTipoOficina().trim().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO"))
                                ? "X" : ""
                        );
                    } else if (cell.getStringCellValue().equals(tipoConLabel)) {
                        cell.setCellValue(
                                this.rcdSeleccionado.getCodOficinaRCD().getTipoOficina().getTipoOficina().trim().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"))
                                ? "X" : ""
                        );
                    } else if (cell.getStringCellValue().equals(tipoInsLabel)) {
                        cell.setCellValue(
                                this.rcdSeleccionado.getCodOficinaRCD().getTipoOficina().getTipoOficina().trim().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"))
                                ? "X" : ""
                        );
                    } else if (cell.getStringCellValue().equals(codOf1Label)) {
                        cell.setCellValue("" + this.rcdSeleccionado.getCodOficinaRCD().getCodOficina().charAt(0));
                    } else if (cell.getStringCellValue().equals(codOf2Label)) {
                        cell.setCellValue("" + this.rcdSeleccionado.getCodOficinaRCD().getCodOficina().charAt(1));
                    } else if (cell.getStringCellValue().equals(codOf3Label)) {
                        cell.setCellValue("" + this.rcdSeleccionado.getCodOficinaRCD().getCodOficina().charAt(2));
                    } else if (cell.getStringCellValue().equals(lugarOficinaLabel)) {
                        cell.setCellValue(lugarOficinaDescr);
                    } else if (cell.getStringCellValue().equals(nombresInscritoLabel)) {
                        cell.setCellValue(nombreInscrito);
                    } else if (cell.getStringCellValue().equals(docIdInsLabel)) {
                        cell.setCellValue(docIdInscrito);
                    } else if (cell.getStringCellValue().equals(sexoLabel)) {
                        cell.setCellValue(genero);
                    } else if (cell.getStringCellValue().equals(lugarDefLabel)) {
                        cell.setCellValue(lugarDefuncionDesc);
                    } else if (cell.getStringCellValue().equals(anoDef1Label)) {
                        cell.setCellValue(anoDefuncion != null ? anoDefuncion.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoDef2Label)) {
                        cell.setCellValue(anoDefuncion != null ? anoDefuncion.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoDef3Label)) {
                        cell.setCellValue(anoDefuncion != null ? anoDefuncion.charAt(2) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoDef4Label)) {
                        cell.setCellValue(anoDefuncion != null ? anoDefuncion.charAt(3) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesDef1Label)) {
                        cell.setCellValue(mesDefuncion != null ? mesDefuncion.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesDef2Label)) {
                        cell.setCellValue(mesDefuncion != null ? mesDefuncion.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesDef3Label)) {
                        cell.setCellValue(mesDefuncion != null ? mesDefuncion.charAt(2) + "" : "");
                    } else if (cell.getStringCellValue().equals(diaDef1Label)) {
                        cell.setCellValue(diaDefuncion != null ? diaDefuncion.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(diaDef2Label)) {
                        cell.setCellValue(diaDefuncion != null ? diaDefuncion.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(horaDefLabel)) {
                        cell.setCellValue(this.rcdSeleccionado.getHoraDefuncion() != null
                                ? DateOperations.getFechaFormateada(this.rcdSeleccionado.getHoraDefuncion(), DateOperations.TIME_FORMAT_HH_MM)
                                : "");
                    } else if (cell.getStringCellValue().equals(numCertificadoLabel)) {
                        cell.setCellValue(numCertificadoDefuncion);
                    } else if (cell.getStringCellValue().equals(juzgadoLabel)) {
                        cell.setCellValue(juzgado);
                    } else if (cell.getStringCellValue().equals(anoSen1Label)) {
                        cell.setCellValue(anoSentencia != null ? anoSentencia.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoSen2Label)) {
                        cell.setCellValue(anoSentencia != null ? anoSentencia.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoSen3Label)) {
                        cell.setCellValue(anoSentencia != null ? anoSentencia.charAt(2) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoSen4Label)) {
                        cell.setCellValue(anoSentencia != null ? anoSentencia.charAt(3) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesSen1Label)) {
                        cell.setCellValue(mesSentencia != null ? mesSentencia.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesSen2Label)) {
                        cell.setCellValue(mesSentencia != null ? mesSentencia.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesSen3Label)) {
                        cell.setCellValue(mesSentencia != null ? mesSentencia.charAt(2) + "" : "");
                    } else if (cell.getStringCellValue().equals(diaSen1Label)) {
                        cell.setCellValue(diaSentencia != null ? diaSentencia.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(diaSen2Label)) {
                        cell.setCellValue(diaSentencia != null ? diaSentencia.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(docAutorizacionLabel)) {
                        cell.setCellValue(
                                this.rcdSeleccionado.getDocAntecedente() != null
                                && this.rcdSeleccionado.getDocAntecedente().getCodTipoDocAntecedente().trim().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_AUTORIZACION_JUDICIAL"))
                                ? "X"
                                : ""
                        );
                    } else if (cell.getStringCellValue().equals(docCertificadoLabel)) {
                        cell.setCellValue(
                                this.rcdSeleccionado.getDocAntecedente() != null
                                && this.rcdSeleccionado.getDocAntecedente().getCodTipoDocAntecedente().trim().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_CERTIFICADO_MEDICO"))
                                ? "X"
                                : ""
                        );
                    } else if (cell.getStringCellValue().equals(funcionarioLabel)) {
                        cell.setCellValue(funcionario + " - " + cargoFuncionario);
                        /* } else if (cell.getStringCellValue().equals(cargoFuncionarioLabel)) {
                        cell.setCellValue(cargoFuncionario); */
                    } else if (cell.getStringCellValue().equals(nombresDenuncianteLabel)) {
                        cell.setCellValue(nombreDenunciante);
                    } else if (cell.getStringCellValue().equals(docIdDenLabel)) {
                        cell.setCellValue(docIdDenunciante);
                    } else if (cell.getStringCellValue().equals(primerTestigoLabel) && this.rcdSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("RS")) {
                        cell.setCellValue(String.format("%68s", "*").replace(" ", " *"));
                    } else if (cell.getStringCellValue().equals(docIdTes1Label) && this.rcdSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("RS")) {
                        cell.setCellValue(String.format("%44s", "*").replace(" ", " *"));
                    } else if (cell.getStringCellValue().equals(firmaTes1Label) && this.rcdSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("RS")) {
                        cell.setCellValue(String.format("%44s", "*").replace(" ", " *"));
                    } else if (cell.getStringCellValue().equals(segundoTestigoLabel) && this.rcdSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("RS")) {
                        cell.setCellValue(String.format("%68s", "*").replace(" ", " *"));
                    } else if (cell.getStringCellValue().equals(docIdTes2Label) && this.rcdSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("RS")) {
                        cell.setCellValue(String.format("%44s", "*").replace(" ", " *"));
                    } else if (cell.getStringCellValue().equals(firmaTes2Label) && this.rcdSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("RS")) {
                        cell.setCellValue(String.format("%44s", "*").replace(" ", " *"));

                    } else if (cell.getStringCellValue().equals(primerTestigoLabel) && this.rcdSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("IN")) {
                        cell.setCellValue(nombreTestigo1);
                    } else if (cell.getStringCellValue().equals(docIdTes1Label) && this.rcdSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("IN")) {
                        cell.setCellValue(docIdTestigo1);
                    } else if (cell.getStringCellValue().equals(firmaTes1Label) && this.rcdSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("IN")) {
                        if (this.rcdSeleccionado.getClaseDocIdentidadTestigo1() != null) {
                            if (this.rcdSeleccionado.getClaseDocIdentidadTestigo1().getClaseDoc().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                                cell.setCellValue(String.format("%24s", "*").replace(" ", " *"));
                            } else {
                                cell.setCellValue(" ");
                            }
                        } else {
                            cell.setCellValue(String.format("%24s", "*").replace(" ", " *"));
                        }
                    } else if (cell.getStringCellValue().equals(segundoTestigoLabel) && this.rcdSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("IN")) {
                        cell.setCellValue(nombreTestigo2);
                    } else if (cell.getStringCellValue().equals(docIdTes2Label) && this.rcdSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("IN")) {
                        cell.setCellValue(docIdTestigo2);
                    } else if (cell.getStringCellValue().equals(firmaTes2Label) && this.rcdSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("IN")) {
                        if (this.rcdSeleccionado.getClaseDocIdentidadTestigo2() != null) {
                            if (this.rcdSeleccionado.getClaseDocIdentidadTestigo2().getClaseDoc().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                                cell.setCellValue(String.format("%24s", "*").replace(" ", " *"));
                            } else {
                                cell.setCellValue(" ");
                            }
                        } else {
                            cell.setCellValue(String.format("%24s", "*").replace(" ", " *"));
                        }

                    } else if (cell.getStringCellValue().equals(anoIns1Label)) {
                        cell.setCellValue(anoInscripcion != null ? anoInscripcion.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoIns2Label)) {
                        cell.setCellValue(anoInscripcion != null ? anoInscripcion.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoIns3Label)) {
                        cell.setCellValue(anoInscripcion != null ? anoInscripcion.charAt(2) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoIns4Label)) {
                        cell.setCellValue(anoInscripcion != null ? anoInscripcion.charAt(3) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesIns1Label)) {
                        cell.setCellValue(mesInscripcion != null ? mesInscripcion.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesIns2Label)) {
                        cell.setCellValue(mesInscripcion != null ? mesInscripcion.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesIns3Label)) {
                        cell.setCellValue(mesInscripcion != null ? mesInscripcion.charAt(2) + "" : "");
                    } else if (cell.getStringCellValue().equals(diaIns1Label)) {
                        cell.setCellValue(diaInscripcion != null ? diaInscripcion.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(diaIns2Label)) {
                        cell.setCellValue(diaInscripcion != null ? diaInscripcion.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(atorizaLabel)) {
                        cell.setCellValue(this.rcdSeleccionado.getNombresFuncionarioAutoriza() != null ? this.rcdSeleccionado.getNombresFuncionarioAutoriza() : "");
                    } else if (cell.getStringCellValue().contains(notasLabel)) {
                        cell.setCellValue(notasRegistro);
                    }
                }
            }
        }

        FileOutputStream fileOut = new FileOutputStream(destino);
        workbook.write(fileOut);
        fileOut.close();
    }

    /**
     * <p>
     * Método encargado de llenar la plantilla de registros civiles de
     * matrimonio y crear un nuevo archivo para el registro seleccionado.</p>
     *
     * @param nombreRegistro nombre del archivo de impresión a generar.
     *
     * @param notasRegistro notas a ingresar en el archivo a generar.
     *
     * <p>
     * Leonardo Reyes - 2016-08-08.</p>
     */
    private void llenarPlantillaRCM(String nombreRegistro, String notasRegistro) throws FileNotFoundException, IOException {
        String rutaBase = PropertyGetter.getConfigProperty("RUTA_SERIAL");

        File origen = new File(rutaBase, PropertyGetter.getConfigProperty("PLANTILLA_SERIAL_RCM")
                + "." + PropertyGetter.getConfigProperty("PLANTILLA_SERIAL_EXTENSION"));
        File destino = new File(rutaBase, nombreRegistro);

        String tipoRegLabel = PropertyGetter.getConfigProperty("IMP_TIPO_REG");
        String tipoNotLabel = PropertyGetter.getConfigProperty("IMP_TIPO_NOT");
        String tipoCorLabel = PropertyGetter.getConfigProperty("IMP_TIPO_CON");
        String tipoConLabel = PropertyGetter.getConfigProperty("IMP_TIPO_COR");
        String tipoInsLabel = PropertyGetter.getConfigProperty("IMP_TIPO_INS");
        String codOf1Label = PropertyGetter.getConfigProperty("IMP_CODIGO_OFICINA_UNO");
        String codOf2Label = PropertyGetter.getConfigProperty("IMP_CODIGO_OFICINA_DOS");
        String codOf3Label = PropertyGetter.getConfigProperty("IMP_CODIGO_OFICINA_TRES");
        String lugarOficinaLabel = PropertyGetter.getConfigProperty("IMP_LUGAR_OFICINA");
        String lugarMatrimonioLabel = PropertyGetter.getConfigProperty("IMP_LUGAR_CELEBRACION");
        String anoCel1Label = PropertyGetter.getConfigProperty("IMP_ANO_CELEBRACION_UNO");
        String anoCel2Label = PropertyGetter.getConfigProperty("IMP_ANO_CELEBRACION_DOS");
        String anoCel3Label = PropertyGetter.getConfigProperty("IMP_ANO_CELEBRACION_TRES");
        String anoCel4Label = PropertyGetter.getConfigProperty("IMP_ANO_CELEBRACION_CUATRO");
        String mesCel1Label = PropertyGetter.getConfigProperty("IMP_MES_CELEBRACION_UNO");
        String mesCel2Label = PropertyGetter.getConfigProperty("IMP_MES_CELEBRACION_DOS");
        String mesCel3Label = PropertyGetter.getConfigProperty("IMP_MES_CELEBRACION_TRES");
        String diaCel1Label = PropertyGetter.getConfigProperty("IMP_DIA_CELEBRACION_UNO");
        String diaCel2Label = PropertyGetter.getConfigProperty("IMP_DIA_CELEBRACION_DOS");
        String claseMatrimonioCivilLabel = PropertyGetter.getConfigProperty("IMP_MATRIMONIO_CIVIL");
        String claseMatrimonioReligiosoLabel = PropertyGetter.getConfigProperty("IMP_MATRIMONIO_RELIGIOSO");
        String tipoDocActaLabel = PropertyGetter.getConfigProperty("IMP_TIPO_DOC_ACTA");
        String tipoDocEscrituraLabel = PropertyGetter.getConfigProperty("IMP_TIPO_DOC_ESCRITURA");
        String numeroLabel = PropertyGetter.getConfigProperty("IMP_NUMERO");
        String juzgadoLabel = PropertyGetter.getConfigProperty("IMP_JUZGADO");
        String nombresContrayenteUnoLabel = PropertyGetter.getConfigProperty("IMP_CONTRAYENTE_UNO");
        String docIdContrayenteUnoLabel = PropertyGetter.getConfigProperty("IMP_CONTRAYENTE_UNO_DOC_ID");
        String nombresContrayenteDosLabel = PropertyGetter.getConfigProperty("IMP_CONTRAYENTE_DOS");
        String docIdContrayenteDosLabel = PropertyGetter.getConfigProperty("IMP_CONTRAYENTE_DOS_DOC_ID");
        String nombresDenuncianteLabel = PropertyGetter.getConfigProperty("IMP_DENUNCIANTE_NOMBRES");
        String docIdDenuncianteLabel = PropertyGetter.getConfigProperty("IMP_DENUNCIANTE_DOC_ID");
        String anoIns1Label = PropertyGetter.getConfigProperty("IMP_ANO_INSCRIPCION_UNO");
        String anoIns2Label = PropertyGetter.getConfigProperty("IMP_ANO_INSCRIPCION_DOS");
        String anoIns3Label = PropertyGetter.getConfigProperty("IMP_ANO_INSCRIPCION_TRES");
        String anoIns4Label = PropertyGetter.getConfigProperty("IMP_ANO_INSCRIPCION_CUATRO");
        String mesIns1Label = PropertyGetter.getConfigProperty("IMP_MES_INSCRIPCION_UNO");
        String mesIns2Label = PropertyGetter.getConfigProperty("IMP_MES_INSCRIPCION_DOS");
        String mesIns3Label = PropertyGetter.getConfigProperty("IMP_MES_INSCRIPCION_TRES");
        String diaIns1Label = PropertyGetter.getConfigProperty("IMP_DIA_INSCRIPCION_UNO");
        String diaIns2Label = PropertyGetter.getConfigProperty("IMP_DIA_INSCRIPCION_DOS");
        String atorizaLabel = PropertyGetter.getConfigProperty("IMP_AUTORIZA");
        String lugarOtorgamientoLabel = PropertyGetter.getConfigProperty("IMP_LUGAR_OTORGAMIENTO");
        String notariaOtorgamientoLabel = PropertyGetter.getConfigProperty("IMP_NOTARIA_OTORGAMIENTO");
        String escrituraOtorgamientoLabel = PropertyGetter.getConfigProperty("IMP_ESCRITURA_OTORGAMIENTO");
        String anoOtor1Label = PropertyGetter.getConfigProperty("IMP_ANO_OTORGAMIENTO_UNO");
        String anoOtor2Label = PropertyGetter.getConfigProperty("IMP_ANO_OTORGAMIENTO_DOS");
        String anoOtor3Label = PropertyGetter.getConfigProperty("IMP_ANO_OTORGAMIENTO_TRES");
        String anoOtor4Label = PropertyGetter.getConfigProperty("IMP_ANO_OTORGAMIENTO_CUATRO");
        String mesOtor1Label = PropertyGetter.getConfigProperty("IMP_MES_OTORGAMIENTO_UNO");
        String mesOtor2Label = PropertyGetter.getConfigProperty("IMP_MES_OTORGAMIENTO_DOS");
        String mesOtor3Label = PropertyGetter.getConfigProperty("IMP_MES_OTORGAMIENTO_TRES");
        String diaOtor1Label = PropertyGetter.getConfigProperty("IMP_DIA_OTORGAMIENTO_UNO");
        String diaOtor2Label = PropertyGetter.getConfigProperty("IMP_DIA_OTORGAMIENTO_DOS");
        String nombresHijo1Label = PropertyGetter.getConfigProperty("IMP_HIJO_UNO");
        String docIdHijo1Label = PropertyGetter.getConfigProperty("IMP_HIJO_UNO_DOC_ID");
        String serialHijo1Label = PropertyGetter.getConfigProperty("IMP_HIJO_UNO_SERIAL");
        String nombresHijo2Label = PropertyGetter.getConfigProperty("IMP_HIJO_DOS");
        String docIdHijo2Label = PropertyGetter.getConfigProperty("IMP_HIJO_DOS_DOC_ID");
        String serialHijo2Label = PropertyGetter.getConfigProperty("IMP_HIJO_DOS_SERIAL");
        String nombresHijo3Label = PropertyGetter.getConfigProperty("IMP_HIJO_TRES");
        String docIdHijo3Label = PropertyGetter.getConfigProperty("IMP_HIJO_TRES_DOC_ID");
        String serialHijo3Label = PropertyGetter.getConfigProperty("IMP_HIJO_TRES_SERIAL");
        String nombresHijo4Label = PropertyGetter.getConfigProperty("IMP_HIJO_CUATRO");
        String docIdHijo4Label = PropertyGetter.getConfigProperty("IMP_HIJO_CUATRO_DOC_ID");
        String serialHijo4Label = PropertyGetter.getConfigProperty("IMP_HIJO_CUATRO_SERIAL");
        String nombresHijo5Label = PropertyGetter.getConfigProperty("IMP_HIJO_CINCO");
        String docIdHijo5Label = PropertyGetter.getConfigProperty("IMP_HIJO_CINCO_DOC_ID");
        String serialHijo5Label = PropertyGetter.getConfigProperty("IMP_HIJO_CINCO_SERIAL");
        String notasLabel = PropertyGetter.getConfigProperty("IMP_NOTAS");

        //Para los municipios
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
        JpaGenericController<Oficina> daoOficina = new JpaGenericController<Oficina>(Oficina.class);
        Mpio mpio;
        Oficina o;

        String[] meses = PropertyGetter.getConfigProperty("PLANTILLA_MESES").split(",");

        //Se construye el nombre del lugar de la oficina, llenando con * el espacio vacío.
        mpio = daoMpio.find("Mpio.findByPaisMpioDepto",
                new String[]{"pais", "mpio", "depto"},
                this.rcmSeleccionado.getCodOficinaRCM().getPais().getCodPais(),
                this.rcmSeleccionado.getCodOficinaRCM().getMpio(),
                this.rcmSeleccionado.getCodOficinaRCM().getDepto().getCodDepto()
        );

        String lugarOficinaDescr = this.rcmSeleccionado.getCodOficinaRCM().getPais().getDescripcion().toUpperCase();
        if (this.rcmSeleccionado.getCodOficinaRCM().getDepto() != null) {
            if (this.rcmSeleccionado.getCodOficinaRCM().getDepto().getCodDepto() > 0) {
                lugarOficinaDescr += " - " + this.rcmSeleccionado.getCodOficinaRCM().getDepto().getDescripcion().toUpperCase();
            }
        }

        if (this.rcmSeleccionado.getCodOficinaRCM().getDepto() != null) {
            lugarOficinaDescr += " - " + mpio.getDescripcion().toUpperCase();
        }

        lugarOficinaDescr += " " + this.rcmSeleccionado.getCodOficinaRCM().getDescripcion().toUpperCase();

        lugarOficinaDescr += " " + String.format("%" + (Math.abs(lugarOficinaDescr.length() - 68) + 1) + "s", "*").replace(" ", " *");

        //Se construye el nombre del lugar del matrimonio, llenando con * el espacio vacío.
        String lugarMatrimonioDescr = this.rcmSeleccionado.getPaisCelebracion().getDescripcion().toUpperCase();
        if (this.rcmSeleccionado.getDeptoCelebracion() != null) {
            if (this.rcmSeleccionado.getDeptoCelebracion().getCodDepto() > 0) {
                lugarMatrimonioDescr += " - " + this.rcmSeleccionado.getDeptoCelebracion().getDescripcion().toUpperCase();
            }
        }

        if (this.rcmSeleccionado.getMpioCelebracion() != null) {
            lugarMatrimonioDescr += " - " + this.rcmSeleccionado.getMpioCelebracion().getDescripcion().toUpperCase();
        }

        lugarMatrimonioDescr += " " + String.format("%" + (Math.abs(lugarMatrimonioDescr.length() - 68) + 1) + "s", "*").replace(" ", " *");

        //Se formatea la fecha de celebración.
        String anoCelebracion = this.rcmSeleccionado.getFechaCelebracionMatrimonio() != null
                ? DateOperations.getFechaFormateada(this.rcmSeleccionado.getFechaCelebracionMatrimonio(), "yyyy")
                : null;
        String mesCelebracion = this.rcmSeleccionado.getFechaCelebracionMatrimonio() != null
                ? meses[new Integer(DateOperations.getFechaFormateada(this.rcmSeleccionado.getFechaCelebracionMatrimonio(), "MM")) - 1]
                : null;
        String diaCelebracion = this.rcmSeleccionado.getFechaCelebracionMatrimonio() != null
                ? DateOperations.getFechaFormateada(this.rcmSeleccionado.getFechaCelebracionMatrimonio(), "dd")
                : null;

        //Se construye el nombre del juzgado, etc.
        o = this.rcmSeleccionado.getEntidadQueAcredita() != null ? daoOficina.find(this.rcmSeleccionado.getEntidadQueAcredita()) : null;

        String juzgado = (o != null
                ? o.getDescripcion().trim().toUpperCase()
                : (this.rcmSeleccionado.getOtra() != null ? this.rcmSeleccionado.getOtra().trim().toUpperCase() : ""))
                + " * * * *";

        //Se construye el nombre del primer contrayente, llenando con * el espacio vacío.
        String nombresContrayente1 = this.rcmSeleccionado.getPrimerApellidoContrayente().toUpperCase()
                + (this.rcmSeleccionado.getSegundoApellidoContrayente() == null || this.rcmSeleccionado.getSegundoApellidoContrayente().trim().isEmpty() ? "" : " " + this.rcmSeleccionado.getSegundoApellidoContrayente().toUpperCase())
                + " " + this.rcmSeleccionado.getPrimerNombreContrayente().toUpperCase()
                + (this.rcmSeleccionado.getSegundoNombreContrayente() == null || this.rcmSeleccionado.getSegundoNombreContrayente().trim().isEmpty() ? "" : " " + this.rcmSeleccionado.getSegundoNombreContrayente().toUpperCase());

        nombresContrayente1 = nombresContrayente1.trim();
        nombresContrayente1 += " " + String.format("%" + (Math.abs(nombresContrayente1.length() - 68) + 1) + "s", "*").replace(" ", " *");

        //Se construye el texto del documento de identidad del primer contrayente, llenando con * el espacio vacío.
        String docIdContrayente1 = "";
        if (this.rcmSeleccionado.getClaseDocContrayente() != null) {
            if (this.rcmSeleccionado.getClaseDocContrayente().getClaseDoc().equalsIgnoreCase(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                docIdContrayente1 += this.rcmSeleccionado.getClaseDocContrayente().getDescripcion().trim().toUpperCase();
            } else {
                docIdContrayente1 += this.rcmSeleccionado.getClaseDocContrayente().getClaseDoc().trim().toUpperCase();
            }
        }
        if (this.rcmSeleccionado.getNumDocContrayente() != null) {
            if (!this.rcmSeleccionado.getNumDocContrayente().isEmpty()) {
                docIdContrayente1 += " No. ";
                docIdContrayente1 += convertirANumero(this.rcmSeleccionado.getNumDocContrayente());
            }
        }

        docIdContrayente1 += " " + String.format("%" + (Math.abs(docIdContrayente1.length() - 68) + 1) + "s", "*").replace(" ", " *");

        //Se construye el nombre del segundo contrayente, llenando con * el espacio vacío.
        String nombresContrayente2 = this.rcmSeleccionado.getPrimerApellidoDeLaContrayente().toUpperCase()
                + (this.rcmSeleccionado.getSegundoApellidoDeLaContrayente() == null || this.rcmSeleccionado.getSegundoApellidoDeLaContrayente().trim().isEmpty() ? "" : " " + this.rcmSeleccionado.getSegundoApellidoDeLaContrayente().toUpperCase())
                + " " + this.rcmSeleccionado.getPrimerNombreDeLaContrayente().toUpperCase()
                + (this.rcmSeleccionado.getSegundoNombreDeLaContrayente() == null || this.rcmSeleccionado.getSegundoNombreDeLaContrayente().trim().isEmpty() ? "" : " " + this.rcmSeleccionado.getSegundoNombreDeLaContrayente().toUpperCase());

        nombresContrayente2 = nombresContrayente2.trim();
        nombresContrayente2 += " " + String.format("%" + (Math.abs(nombresContrayente2.length() - 68) + 1) + "s", "*").replace(" ", " *");

        //Se construye el texto del documento de identidad del segundo contrayente, llenando con * el espacio vacío.
        String docIdContrayente2 = "";
        if (this.rcmSeleccionado.getClaseDocDeLaContrayente() != null) {
            if (this.rcmSeleccionado.getClaseDocDeLaContrayente().getClaseDoc().equalsIgnoreCase(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                docIdContrayente2 += this.rcmSeleccionado.getClaseDocDeLaContrayente().getDescripcion().trim().toUpperCase();
            } else {
                docIdContrayente2 += this.rcmSeleccionado.getClaseDocDeLaContrayente().getClaseDoc().trim().toUpperCase();
            }
        }
        if (this.rcmSeleccionado.getNumDocDeLaContrayente() != null) {
            if (!this.rcmSeleccionado.getNumDocDeLaContrayente().isEmpty()) {
                docIdContrayente2 += " No. ";
                docIdContrayente2 += convertirANumero(this.rcmSeleccionado.getNumDocDeLaContrayente());
            }
        }

        docIdContrayente2 += " " + String.format("%" + (Math.abs(docIdContrayente2.length() - 68) + 1) + "s", "*").replace(" ", " *");

        //Se construye el nombre del denunciante, llenando con * el espacio vacío.
        String nombresDenunciante
                = this.rcmSeleccionado.getTipoDeclarante() != null
                ? this.rcmSeleccionado.getTipoDeclarante().equals("" + PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO").charAt(0))
                ? (this.rcmSeleccionado.getTipoDeclaranteJuridico() != null
                ? this.rcmSeleccionado.getTipoDeclaranteJuridico().getDescripcion().trim().toUpperCase()
                : "")
                : ((this.rcmSeleccionado.getPrimerApellidoDenunciante() != null ? this.rcmSeleccionado.getPrimerApellidoDenunciante().toUpperCase() : "")
                + (this.rcmSeleccionado.getSegundoApellidoDenunciante() == null || this.rcmSeleccionado.getSegundoApellidoDenunciante().trim().isEmpty() ? "" : " " + this.rcmSeleccionado.getSegundoApellidoDenunciante().toUpperCase())
                + " " + this.rcmSeleccionado.getPrimerNombreDenunciante().toUpperCase()
                + (this.rcmSeleccionado.getSegundoNombreDenunciante() == null || this.rcmSeleccionado.getSegundoNombreDenunciante().trim().isEmpty() ? "" : " " + this.rcmSeleccionado.getSegundoNombreDenunciante().toUpperCase()))
                : "";

        nombresDenunciante = nombresDenunciante.trim();
        nombresDenunciante += " " + String.format("%" + (Math.abs(nombresDenunciante.length() - 68) + 1) + "s", "*").replace(" ", " *");

        //Se construye el texto del documento de identidad del denunciante, llenando con * el espacio vacío.
        String docIdDenunciante = "";
        if (this.rcmSeleccionado.getClaseDocDeclarante() != null) {
            if (this.rcmSeleccionado.getClaseDocDeclarante().getClaseDoc().equalsIgnoreCase(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                docIdDenunciante += this.rcmSeleccionado.getClaseDocDeclarante().getDescripcion().trim().toUpperCase();
            } else {
                docIdDenunciante += this.rcmSeleccionado.getClaseDocDeclarante().getClaseDoc().trim().toUpperCase();
            }
        }
        if (this.rcmSeleccionado.getNumDocDeclarante() != null) {
            if (!this.rcmSeleccionado.getNumDocDeclarante().isEmpty()) {
                docIdDenunciante += " No. ";
                docIdDenunciante += convertirANumero(this.rcmSeleccionado.getNumDocDeclarante());
            }
        }

        docIdDenunciante += " " + String.format("%" + (Math.abs(docIdDenunciante.length() - 42) + 1) + "s", "*").replace(" ", " *");

        //Se formatea la fecha de inscripción;
        String anoInscripcion = this.rcmSeleccionado.getFechaInscripcion() != null
                ? DateOperations.getFechaFormateada(this.rcmSeleccionado.getFechaInscripcion(), "yyyy")
                : null;
        String mesInscripcion = this.rcmSeleccionado.getFechaInscripcion() != null
                ? meses[new Integer(DateOperations.getFechaFormateada(this.rcmSeleccionado.getFechaInscripcion(), "MM")) - 1]
                : null;
        String diaInscripcion = this.rcmSeleccionado.getFechaInscripcion() != null
                ? DateOperations.getFechaFormateada(this.rcmSeleccionado.getFechaInscripcion(), "dd")
                : null;

        //Se construye el nombre del lugar capitulaciones, llenando con * el espacio vacío.
        mpio = this.rcmSeleccionado.getEntidadCapitulaciones() != null
                ? daoMpio.find("Mpio.findByPaisMpioDepto",
                        new String[]{"pais", "mpio", "depto"},
                        this.rcmSeleccionado.getEntidadCapitulaciones().getPais().getCodPais(),
                        this.rcmSeleccionado.getEntidadCapitulaciones().getMpio(),
                        this.rcmSeleccionado.getEntidadCapitulaciones().getDepto().getCodDepto())
                : null;

        String lugarCapitulacionesDescr = this.rcmSeleccionado.getEntidadCapitulaciones() != null
                ? this.rcmSeleccionado.getEntidadCapitulaciones().getPais().getDescripcion().toUpperCase()
                + (this.rcmSeleccionado.getEntidadCapitulaciones().getDepto().getCodDepto() < 0 ? "" : " - " + this.rcmSeleccionado.getEntidadCapitulaciones().getDepto().getDescripcion().toUpperCase())
                + (mpio == null ? "" : " - " + mpio.getDescripcion().toUpperCase())
                : (this.rcmSeleccionado.getEntidadCapitulacionesDescripcion() != null ? this.rcmSeleccionado.getEntidadCapitulacionesDescripcion().trim().toUpperCase() : "");

        lugarCapitulacionesDescr += " " + String.format("%" + (Math.abs(lugarCapitulacionesDescr.length() - 30) + 1) + "s", "*").replace(" ", " *");

        //Se construye el nombre de la notaria de capitulaciones, llenando con * el espacio vacío.
        String notariaCapitulaciones = this.rcmSeleccionado.getNumNotaria() != null && !this.rcmSeleccionado.getNumNotaria().trim().isEmpty() ? this.rcmSeleccionado.getNumNotaria() : "";
        notariaCapitulaciones += " " + String.format("%" + (Math.abs(notariaCapitulaciones.length() - 10) + 1) + "s", "*").replace(" ", " *");

        //Se construye el nombre de la notaria de capitulaciones, llenando con * el espacio vacío.
        String escrituraCapitulaciones = this.rcmSeleccionado.getNumEscritura() != null && !this.rcmSeleccionado.getNumEscritura().trim().isEmpty() ? this.rcmSeleccionado.getNumEscritura() : "";
        escrituraCapitulaciones += " " + String.format("%" + (Math.abs(escrituraCapitulaciones.length() - 10) + 1) + "s", "*").replace(" ", " *");

        //Se formatea la fecha de otorgamiento;
        String anoOtorgamiento = this.rcmSeleccionado.getFechaOtorgamientoEscritura() != null
                ? DateOperations.getFechaFormateada(this.rcmSeleccionado.getFechaOtorgamientoEscritura(), "yyyy")
                : null;
        String mesOtorgamiento = this.rcmSeleccionado.getFechaOtorgamientoEscritura() != null
                ? meses[new Integer(DateOperations.getFechaFormateada(this.rcmSeleccionado.getFechaOtorgamientoEscritura(), "MM")) - 1]
                : null;
        String diaOtorgamiento = this.rcmSeleccionado.getFechaOtorgamientoEscritura() != null
                ? DateOperations.getFechaFormateada(this.rcmSeleccionado.getFechaOtorgamientoEscritura(), "dd")
                : null;

        //Se construye el nombre de los hijos, llenando con * el espacio vacío.
        List<String> nombresHijos = new ArrayList<String>();
        List<String> docIdHijos = new ArrayList<String>();
        List<String> serialHijos = new ArrayList<String>();

        for (HijoLegitimo h : this.rcmSeleccionado.getHijosLegitimos()) {
            String nombresHijo
                    = (h.getPrimerNombre().toUpperCase()
                    + (h.getSegundoNombre() == null || h.getSegundoNombre().trim().isEmpty() ? "" : " " + h.getSegundoNombre().toUpperCase())
                    + " " + (h.getPrimerApellido() != null ? h.getPrimerApellido().toUpperCase() : "")
                    + (h.getSegundoApellido() == null || h.getSegundoApellido().trim().isEmpty() ? "" : " " + h.getSegundoApellido().toUpperCase()));

            nombresHijo += " " + String.format("%" + (Math.abs(nombresHijo.length() - 30) + 1) + "s", "*").replace(" ", " *");

            nombresHijos.add(nombresHijo);

            String docIdHijo = "";
            if (h.getClaseDocIdentidadInscrito() != null) {
                if (h.getClaseDocIdentidadInscrito().getClaseDoc().equalsIgnoreCase(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                    docIdHijo += "";
                } else {
                    docIdHijo += h.getClaseDocIdentidadInscrito().getClaseDoc().trim().toUpperCase();
                }
            }
            if (h.getNumeroDocIdentidadInscrito() != null) {
                docIdHijo += " No. " + h.getNumeroDocIdentidadInscrito().trim();
            }

            //docIdHijo += " " + String.format("%" + (Math.abs(docIdHijo.length() - 12) + 1) + "s", "*").replace(" ", " *");
            docIdHijos.add(docIdHijo);

            String serialHijo = h.getSerial().trim();
            //serialHijo += " " + String.format("%" + (Math.abs(serialHijo.length() - 12) + 1) + "s", "*").replace(" ", " *");

            serialHijos.add(serialHijo);
        }

        if (nombresHijos.size() < 5) {
            do {
                nombresHijos.add(String.format("%1$-50s", "").replace(" ", " *"));
                docIdHijos.add(String.format("%1$-12s", "").replace(" ", " *"));
                serialHijos.add(String.format("%1$-12s", "").replace(" ", " *"));
            } while (nombresHijos.size() < 5);
        }

        //Se abre la plantilla.
        FileInputStream inputStream = new FileInputStream(origen);

        //Create Workbook instance holding reference to .xlsx file
        XSSFWorkbook workbook = new XSSFWorkbook(inputStream);

        inputStream.close();

        //Get first/desired sheet from the workbook
        XSSFSheet sheet = workbook.getSheetAt(0);

        //Iterate through each rows one by one
        Iterator<Row> rowIterator = sheet.iterator();

        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();

            //For each row, iterate through all the columns
            Iterator<Cell> cellIterator = row.cellIterator();

            while (cellIterator.hasNext()) {
                Cell cell = cellIterator.next();

                if (Cell.CELL_TYPE_FORMULA == cell.getCellType() || Cell.CELL_TYPE_STRING == cell.getCellType()) {
                    cell.setCellType(Cell.CELL_TYPE_STRING);

                    if (cell.getStringCellValue().equals(tipoRegLabel)) {
                        cell.setCellValue(
                                this.rcmSeleccionado.getCodOficinaRCM().getTipoOficina().getTipoOficina().trim().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"))
                                ? "X" : ""
                        );
                    } else if (cell.getStringCellValue().equals(tipoNotLabel)) {
                        cell.setCellValue(
                                this.rcmSeleccionado.getCodOficinaRCM().getTipoOficina().getTipoOficina().trim().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"))
                                ? "X" : ""
                        );
                    } else if (cell.getStringCellValue().equals(tipoCorLabel)) {
                        cell.setCellValue(
                                this.rcmSeleccionado.getCodOficinaRCM().getTipoOficina().getTipoOficina().trim().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO"))
                                ? "X" : ""
                        );
                    } else if (cell.getStringCellValue().equals(tipoConLabel)) {
                        cell.setCellValue(
                                this.rcmSeleccionado.getCodOficinaRCM().getTipoOficina().getTipoOficina().trim().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"))
                                ? "X" : ""
                        );
                    } else if (cell.getStringCellValue().equals(tipoInsLabel)) {
                        cell.setCellValue(
                                this.rcmSeleccionado.getCodOficinaRCM().getTipoOficina().getTipoOficina().trim().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"))
                                ? "X" : ""
                        );
                    } else if (cell.getStringCellValue().equals(codOf1Label)) {
                        cell.setCellValue("" + this.rcmSeleccionado.getCodOficinaRCM().getCodOficina().charAt(0));
                    } else if (cell.getStringCellValue().equals(codOf2Label)) {
                        cell.setCellValue("" + this.rcmSeleccionado.getCodOficinaRCM().getCodOficina().charAt(1));
                    } else if (cell.getStringCellValue().equals(codOf3Label)) {
                        cell.setCellValue("" + this.rcmSeleccionado.getCodOficinaRCM().getCodOficina().charAt(2));
                    } else if (cell.getStringCellValue().equals(lugarOficinaLabel)) {
                        cell.setCellValue(lugarOficinaDescr);
                    } else if (cell.getStringCellValue().equals(lugarMatrimonioLabel)) {
                        cell.setCellValue(lugarMatrimonioDescr);
                    } else if (cell.getStringCellValue().equals(anoCel1Label)) {
                        cell.setCellValue(anoCelebracion != null ? anoCelebracion.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoCel2Label)) {
                        cell.setCellValue(anoCelebracion != null ? anoCelebracion.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoCel3Label)) {
                        cell.setCellValue(anoCelebracion != null ? anoCelebracion.charAt(2) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoCel4Label)) {
                        cell.setCellValue(anoCelebracion != null ? anoCelebracion.charAt(3) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesCel1Label)) {
                        cell.setCellValue(mesCelebracion != null ? mesCelebracion.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesCel2Label)) {
                        cell.setCellValue(mesCelebracion != null ? mesCelebracion.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesCel3Label)) {
                        cell.setCellValue(mesCelebracion != null ? mesCelebracion.charAt(2) + "" : "");
                    } else if (cell.getStringCellValue().equals(diaCel1Label)) {
                        cell.setCellValue(diaCelebracion != null ? diaCelebracion.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(diaCel2Label)) {
                        cell.setCellValue(diaCelebracion != null ? diaCelebracion.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(claseMatrimonioCivilLabel)) {
                        cell.setCellValue(
                                this.rcmSeleccionado.getClaseMatrimonio() != null && this.rcmSeleccionado.getClaseMatrimonio().getCodClaseMatrimonio().trim().equals(PropertyGetter.getConfigProperty("CLASE_MATRIMONIO_CIVIL"))
                                ? "X" : ""
                        );
                    } else if (cell.getStringCellValue().equals(claseMatrimonioReligiosoLabel)) {
                        cell.setCellValue(
                                this.rcmSeleccionado.getClaseMatrimonio() != null && this.rcmSeleccionado.getClaseMatrimonio().getCodClaseMatrimonio().trim().equals(PropertyGetter.getConfigProperty("CLASE_MATRIMONIO_RELIGIOSO"))
                                ? "X" : ""
                        );
                    } else if (cell.getStringCellValue().equals(tipoDocActaLabel)) {
                        cell.setCellValue(
                                this.rcmSeleccionado.getTipoDocAntecedente() != null && this.rcmSeleccionado.getTipoDocAntecedente().getCodTipoDocAntecedente().trim().equals(PropertyGetter.getConfigProperty("TIPO_DOC_ANTECEDENTE_ACTA_RELIGIOSA"))
                                ? "X" : ""
                        );
                    } else if (cell.getStringCellValue().equals(tipoDocEscrituraLabel)) {
                        cell.setCellValue(
                                this.rcmSeleccionado.getTipoDocAntecedente() != null && this.rcmSeleccionado.getTipoDocAntecedente().getCodTipoDocAntecedente().trim().equals(PropertyGetter.getConfigProperty("TIPO_DOC_ANTECEDENTE_ESCRITURA_PUBLICA"))
                                ? "X" : ""
                        );
                    } else if (cell.getStringCellValue().equals(numeroLabel)) {
                        cell.setCellValue(
                                this.rcmSeleccionado.getNumeDocAntecedente() != null && !this.rcmSeleccionado.getNumeDocAntecedente().trim().isEmpty() ? this.rcmSeleccionado.getNumeDocAntecedente() : ""
                        );
                    } else if (cell.getStringCellValue().equals(juzgadoLabel)) {
                        cell.setCellValue(juzgado);
                    } else if (cell.getStringCellValue().equals(nombresContrayenteUnoLabel)) {
                        cell.setCellValue(nombresContrayente1);
                    } else if (cell.getStringCellValue().equals(docIdContrayenteUnoLabel)) {
                        cell.setCellValue(docIdContrayente1);
                    } else if (cell.getStringCellValue().equals(nombresContrayenteDosLabel)) {
                        cell.setCellValue(nombresContrayente2);
                    } else if (cell.getStringCellValue().equals(docIdContrayenteDosLabel)) {
                        cell.setCellValue(docIdContrayente2);
                    } else if (cell.getStringCellValue().equals(nombresDenuncianteLabel)) {
                        cell.setCellValue(nombresDenunciante);
                    } else if (cell.getStringCellValue().equals(docIdDenuncianteLabel)) {
                        cell.setCellValue(docIdDenunciante);
                    } else if (cell.getStringCellValue().equals(anoIns1Label)) {
                        cell.setCellValue(anoInscripcion != null ? anoInscripcion.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoIns2Label)) {
                        cell.setCellValue(anoInscripcion != null ? anoInscripcion.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoIns3Label)) {
                        cell.setCellValue(anoInscripcion != null ? anoInscripcion.charAt(2) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoIns4Label)) {
                        cell.setCellValue(anoInscripcion != null ? anoInscripcion.charAt(3) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesIns1Label)) {
                        cell.setCellValue(mesInscripcion != null ? mesInscripcion.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesIns2Label)) {
                        cell.setCellValue(mesInscripcion != null ? mesInscripcion.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesIns3Label)) {
                        cell.setCellValue(mesInscripcion != null ? mesInscripcion.charAt(2) + "" : "");
                    } else if (cell.getStringCellValue().equals(diaIns1Label)) {
                        cell.setCellValue(diaInscripcion != null ? diaInscripcion.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(diaIns2Label)) {
                        cell.setCellValue(diaInscripcion != null ? diaInscripcion.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(atorizaLabel)) {
                        cell.setCellValue(this.rcmSeleccionado.getFuncionarioQueAutoriza() != null ? this.rcmSeleccionado.getFuncionarioQueAutoriza().trim().toUpperCase() : "");
                    } else if (cell.getStringCellValue().equals(lugarOtorgamientoLabel)) {
                        cell.setCellValue(lugarCapitulacionesDescr);
                    } else if (cell.getStringCellValue().equals(notariaOtorgamientoLabel)) {
                        cell.setCellValue(notariaCapitulaciones);
                    } else if (cell.getStringCellValue().equals(escrituraOtorgamientoLabel)) {
                        cell.setCellValue(escrituraCapitulaciones);
                    } else if (cell.getStringCellValue().equals(anoOtor1Label)) {
                        cell.setCellValue(anoOtorgamiento != null ? anoOtorgamiento.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoOtor2Label)) {
                        cell.setCellValue(anoOtorgamiento != null ? anoOtorgamiento.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoOtor3Label)) {
                        cell.setCellValue(anoOtorgamiento != null ? anoOtorgamiento.charAt(2) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoOtor4Label)) {
                        cell.setCellValue(anoOtorgamiento != null ? anoOtorgamiento.charAt(3) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesOtor1Label)) {
                        cell.setCellValue(mesOtorgamiento != null ? mesOtorgamiento.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesOtor2Label)) {
                        cell.setCellValue(mesOtorgamiento != null ? mesOtorgamiento.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesOtor3Label)) {
                        cell.setCellValue(mesOtorgamiento != null ? mesOtorgamiento.charAt(2) + "" : "");
                    } else if (cell.getStringCellValue().equals(diaOtor1Label)) {
                        cell.setCellValue(diaOtorgamiento != null ? diaOtorgamiento.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(diaOtor2Label)) {
                        cell.setCellValue(diaOtorgamiento != null ? diaOtorgamiento.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(nombresHijo1Label)) {
                        cell.setCellValue(nombresHijos.get(0));
                    } else if (cell.getStringCellValue().equals(docIdHijo1Label)) {
                        cell.setCellValue(docIdHijos.get(0));
                    } else if (cell.getStringCellValue().equals(serialHijo1Label)) {
                        cell.setCellValue(serialHijos.get(0));
                    } else if (cell.getStringCellValue().equals(nombresHijo2Label)) {
                        cell.setCellValue(nombresHijos.get(1));
                    } else if (cell.getStringCellValue().equals(docIdHijo2Label)) {
                        cell.setCellValue(docIdHijos.get(1));
                    } else if (cell.getStringCellValue().equals(serialHijo2Label)) {
                        cell.setCellValue(serialHijos.get(1));
                    } else if (cell.getStringCellValue().equals(nombresHijo3Label)) {
                        cell.setCellValue(nombresHijos.get(2));
                    } else if (cell.getStringCellValue().equals(docIdHijo3Label)) {
                        cell.setCellValue(docIdHijos.get(2));
                    } else if (cell.getStringCellValue().equals(serialHijo3Label)) {
                        cell.setCellValue(serialHijos.get(2));
                    } else if (cell.getStringCellValue().equals(nombresHijo4Label)) {
                        cell.setCellValue(nombresHijos.get(3));
                    } else if (cell.getStringCellValue().equals(docIdHijo4Label)) {
                        cell.setCellValue(docIdHijos.get(3));
                    } else if (cell.getStringCellValue().equals(serialHijo4Label)) {
                        cell.setCellValue(serialHijos.get(3));
                    } else if (cell.getStringCellValue().equals(nombresHijo5Label)) {
                        cell.setCellValue(nombresHijos.get(4));
                    } else if (cell.getStringCellValue().equals(docIdHijo5Label)) {
                        cell.setCellValue(docIdHijos.get(4));
                    } else if (cell.getStringCellValue().equals(serialHijo5Label)) {
                        cell.setCellValue(serialHijos.get(4));
                    } else if (cell.getStringCellValue().contains(notasLabel)) {
                        cell.setCellValue(notasRegistro);
                    }
                }
            }
        }

        FileOutputStream fileOut = new FileOutputStream(destino);
        workbook.write(fileOut);
        fileOut.close();
    }

    /**
     * <p>
     * Método encargado de llenar la plantilla de registros civiles de
     * nacimiento y crear un nuevo archivo para el registro seleccionado.</p>
     *
     * @param nombreRegistro nombre del archivo de impresión a generar.
     *
     * @param notasRegistro notas a ingresar en el archivo a generar.
     *
     * <p>
     * Leonardo Reyes - 2016-08-08.</p>
     */
    private void llenarPlantillaRCN(String nombreRegistro, String notasRegistro) throws FileNotFoundException, IOException {
        String rutaBase = PropertyGetter.getConfigProperty("RUTA_SERIAL");

        File origen = new File(rutaBase, PropertyGetter.getConfigProperty("PLANTILLA_SERIAL_RCN")
                + "." + PropertyGetter.getConfigProperty("PLANTILLA_SERIAL_EXTENSION"));
        File destino = new File(rutaBase, nombreRegistro);

        String nuipLabel = PropertyGetter.getConfigProperty("IMP_NUIP");
        String tipoRegLabel = PropertyGetter.getConfigProperty("IMP_TIPO_REG");
        String tipoNotLabel = PropertyGetter.getConfigProperty("IMP_TIPO_NOT");
        String tipoCorLabel = PropertyGetter.getConfigProperty("IMP_TIPO_CON");
        String tipoConLabel = PropertyGetter.getConfigProperty("IMP_TIPO_COR");
        String tipoInsLabel = PropertyGetter.getConfigProperty("IMP_TIPO_INS");
        String codOf1Label = PropertyGetter.getConfigProperty("IMP_CODIGO_OFICINA_UNO");
        String codOf2Label = PropertyGetter.getConfigProperty("IMP_CODIGO_OFICINA_DOS");
        String codOf3Label = PropertyGetter.getConfigProperty("IMP_CODIGO_OFICINA_TRES");
        String lugarOficinaLabel = PropertyGetter.getConfigProperty("IMP_LUGAR_OFICINA");
        String apellido1Label = PropertyGetter.getConfigProperty("IMP_APELLIDO1_INSCRITO");
        String apellido2Label = PropertyGetter.getConfigProperty("IMP_APELLIDO2_INSCRITO");
        String nombresInscritoLabel = PropertyGetter.getConfigProperty("IMP_NOMBRES_INSCRITO");
        String anoNacimiento1Label = PropertyGetter.getConfigProperty("IMP_ANO_NACIMIENTO_UNO");
        String anoNacimiento2Label = PropertyGetter.getConfigProperty("IMP_ANO_NACIMIENTO_DOS");
        String anoNacimiento3Label = PropertyGetter.getConfigProperty("IMP_ANO_NACIMIENTO_TRES");
        String anoNacimiento4Label = PropertyGetter.getConfigProperty("IMP_ANO_NACIMIENTO_CUATRO");
        String mesNacimiento1Label = PropertyGetter.getConfigProperty("IMP_MES_NACIMIENTO_UNO");
        String mesNacimiento2Label = PropertyGetter.getConfigProperty("IMP_MES_NACIMIENTO_DOS");
        String mesNacimiento3Label = PropertyGetter.getConfigProperty("IMP_MES_NACIMIENTO_TRES");
        String diaNacimiento1Label = PropertyGetter.getConfigProperty("IMP_DIA_NACIMIENTO_UNO");
        String diaNacimiento2Label = PropertyGetter.getConfigProperty("IMP_DIA_NACIMIENTO_DOS");
        String sexoLabel = PropertyGetter.getConfigProperty("IMP_GENERO");
        String grupoSangLabel = PropertyGetter.getConfigProperty("IMP_GRUPO_SANG");
        String factorRHLabel = PropertyGetter.getConfigProperty("IMP_FACTOR_RH");
        String lugarNacimientoLabel = PropertyGetter.getConfigProperty("IMP_LUGAR_NACIMIENTO");
        String tipoDocAntecedenteLabel = PropertyGetter.getConfigProperty("IMP_TIPO_DOC_ANTECEDENTE");
        String numCertificadoVivoLabel = PropertyGetter.getConfigProperty("IMP_NUM_CERTIFICADO_VIVO");
        String nombresMadreLabel = PropertyGetter.getConfigProperty("IMP_NOMBRES_MADRE");
        String docIdMadreLabel = PropertyGetter.getConfigProperty("IMP_DOC_ID_MADRE");
        String nacionalidadMadreLabel = PropertyGetter.getConfigProperty("IMP_NACIONALIDAD_MADRE");
        String nombresPadreLabel = PropertyGetter.getConfigProperty("IMP_NOMBRES_PADRE");
        String docIdPadreLabel = PropertyGetter.getConfigProperty("IMP_DOC_ID_PADRE");
        String nacionalidadPadreLabel = PropertyGetter.getConfigProperty("IMP_NACIONALIDAD_PADRE");
        String nombresDenuncianteLabel = PropertyGetter.getConfigProperty("IMP_DENUNCIANTE_NOMBRES");
        String docIdDenLabel = PropertyGetter.getConfigProperty("IMP_DENUNCIANTE_DOC_ID");
        String primerTestigoLabel = PropertyGetter.getConfigProperty("IMP_TESTIGO_UNO_NOMBRES");
        String docIdTes1Label = PropertyGetter.getConfigProperty("IMP_TESTIGO_UNO_DOC_ID");
        String firmaTes1Label = PropertyGetter.getConfigProperty("IMP_TESTIGO_UNO_FIRMA");
        String segundoTestigoLabel = PropertyGetter.getConfigProperty("IMP_TESTIGO_DOS_NOMBRES");
        String docIdTes2Label = PropertyGetter.getConfigProperty("IMP_TESTIGO_DOS_DOC_ID");
        String firmaTes2Label = PropertyGetter.getConfigProperty("IMP_TESTIGO_DOS_FIRMA");
        String anoIns1Label = PropertyGetter.getConfigProperty("IMP_ANO_INSCRIPCION_UNO");
        String anoIns2Label = PropertyGetter.getConfigProperty("IMP_ANO_INSCRIPCION_DOS");
        String anoIns3Label = PropertyGetter.getConfigProperty("IMP_ANO_INSCRIPCION_TRES");
        String anoIns4Label = PropertyGetter.getConfigProperty("IMP_ANO_INSCRIPCION_CUATRO");
        String mesIns1Label = PropertyGetter.getConfigProperty("IMP_MES_INSCRIPCION_UNO");
        String mesIns2Label = PropertyGetter.getConfigProperty("IMP_MES_INSCRIPCION_DOS");
        String mesIns3Label = PropertyGetter.getConfigProperty("IMP_MES_INSCRIPCION_TRES");
        String diaIns1Label = PropertyGetter.getConfigProperty("IMP_DIA_INSCRIPCION_UNO");
        String diaIns2Label = PropertyGetter.getConfigProperty("IMP_DIA_INSCRIPCION_DOS");
        String atorizaLabel = PropertyGetter.getConfigProperty("IMP_AUTORIZA");
        String funcionarioReconocimientoLabel = PropertyGetter.getConfigProperty("IMP_FUNCIONARIO_RECONOCIMIENTO");
        String notasLabel = PropertyGetter.getConfigProperty("IMP_NOTAS");

        //Para los municipios
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
        ANIGenericController<Particula> daoParticula = new ANIGenericController<Particula>(Particula.class);
        Mpio mpio;
        Particula part;

        String[] meses = PropertyGetter.getConfigProperty("PLANTILLA_MESES").split(",");

        //Se construye el nombre del lugar de la oficina, llenando con * el espacio vacío.
        mpio = daoMpio.find("Mpio.findByPaisMpioDepto",
                new String[]{"pais", "mpio", "depto"},
                this.rcnSeleccionado.getCodOficina().getPais().getCodPais(),
                this.rcnSeleccionado.getCodOficina().getMpio(),
                this.rcnSeleccionado.getCodOficina().getDepto().getCodDepto()
        );

        String lugarOficinaDescr = this.rcnSeleccionado.getCodOficina().getPais().getDescripcion().toUpperCase();
        if (this.rcnSeleccionado.getCodOficina().getDepto() != null) {
            if (this.rcnSeleccionado.getCodOficina().getDepto().getCodDepto() > 0) {
                lugarOficinaDescr += " - " + this.rcnSeleccionado.getCodOficina().getDepto().getDescripcion().toUpperCase();
            }
        }

        if (this.rcnSeleccionado.getCodOficina().getDepto() != null) {
            lugarOficinaDescr += " - " + mpio.getDescripcion().toUpperCase();
        }

        lugarOficinaDescr += " - " + this.rcnSeleccionado.getCodOficina().getDescripcion().toUpperCase();

        lugarOficinaDescr += " " + String.format("%" + (Math.abs(lugarOficinaDescr.length() - 68) + 1) + "s", "*").replace(" ", " *");

        //Se construye el nombre del inscrito, llenando con * el espacio vacío.
        part = this.rcnSeleccionado.getParticulaInscrito() != null && this.rcnSeleccionado.getParticulaInscrito().matches("\\d+")
                ? daoParticula.find(new Integer(this.rcnSeleccionado.getParticulaInscrito()))
                : null;

        String apellido1Inscrito = this.rcnSeleccionado.getPrimerApellidoInscrito().toUpperCase()
                + " " + String.format("%" + (Math.abs(this.rcnSeleccionado.getPrimerApellidoInscrito().length() - 34) + 1) + "s", "*").replace(" ", " *");

        String apellido2Inscrito = (part == null ? "" : part.getPARDescr().toUpperCase())
                + (this.rcnSeleccionado.getSegundoApellidoInscrito() == null || this.rcnSeleccionado.getSegundoApellidoInscrito().trim().isEmpty() ? "" : " " + this.rcnSeleccionado.getSegundoApellidoInscrito().toUpperCase());

        apellido2Inscrito += " " + String.format("%" + (Math.abs(apellido2Inscrito.length() - 34) + 1) + "s", "*").replace(" ", " *");

        String nombresInscrito = this.rcnSeleccionado.getPrimerNombreInscrito().toUpperCase()
                + (this.rcnSeleccionado.getSegundoNombreInscrito() == null || this.rcnSeleccionado.getSegundoNombreInscrito().trim().isEmpty() ? "" : " " + this.rcnSeleccionado.getSegundoNombreInscrito().toUpperCase());

        nombresInscrito += " " + String.format("%" + (Math.abs(nombresInscrito.length() - 68) + 1) + "s", "*").replace(" ", " *");

        //Se formatea la fecha de defunción;
        String anoNacimiento = this.rcnSeleccionado.getFechaNacimientoInscrito() != null
                ? DateOperations.getFechaFormateada(this.rcnSeleccionado.getFechaNacimientoInscrito(), "yyyy")
                : null;
        String mesNacimiento = this.rcnSeleccionado.getFechaNacimientoInscrito() != null
                ? meses[new Integer(DateOperations.getFechaFormateada(this.rcnSeleccionado.getFechaNacimientoInscrito(), "MM")) - 1]
                : null;
        String diaNacimiento = this.rcnSeleccionado.getFechaNacimientoInscrito() != null
                ? DateOperations.getFechaFormateada(this.rcnSeleccionado.getFechaNacimientoInscrito(), "dd")
                : null;

        //Se construye el texto del lugar de defunción, llenando con * el espacio vacío.
        String lugarNacimientoDesc
                = (this.rcnSeleccionado.getPaisNacimientoInscrito() != null ? this.rcnSeleccionado.getPaisNacimientoInscrito().getDescripcion().trim().toUpperCase() : "")
                + (this.rcnSeleccionado.getDeptoNacimientoInscrito() != null
                ? this.rcnSeleccionado.getDeptoNacimientoInscrito().getCodDepto() > 0 ? " - " + this.rcnSeleccionado.getDeptoNacimientoInscrito().getDescripcion().trim().toUpperCase() : ""
                : "")
                + (this.rcnSeleccionado.getMpioNacimientoInscrito() == null ? "" : " - " + this.rcnSeleccionado.getMpioNacimientoInscrito().getDescripcion().trim().toUpperCase())
                + (this.rcnSeleccionado.getCorregNacimientoInscrito() == null ? "" : " - " + this.rcnSeleccionado.getCorregNacimientoInscrito().getDescripcion().trim().toUpperCase());

        lugarNacimientoDesc += " " + String.format("%" + (Math.abs(lugarNacimientoDesc.length() - 68) + 1) + "s", "*").replace(" ", " *");

        //Se construye el texto del dcumento antecedente.
        String tipoDocAntecedente = this.rcnSeleccionado.getTipoDocAntecedente() != null
                ? this.rcnSeleccionado.getTipoDocAntecedente().getDescripcion().trim().toUpperCase() : "";
        tipoDocAntecedente += " " + String.format("%" + (Math.abs(tipoDocAntecedente.length() - 44) + 1) + "s", "*").replace(" ", " *");

        //Se construye el texto del número de certificado vivo a mostrar.
        String numCertificadoVivo = this.rcnSeleccionado.getNumCertificadoNacidoVivo() != null
                ? this.rcnSeleccionado.getNumCertificadoNacidoVivo()
                : "";
        numCertificadoVivo += " " + String.format("%" + (Math.abs(numCertificadoVivo.length() - 24) + 1) + "s", "*").replace(" ", " *");

        //Se construye el nombre de la madre, llenando con * el espacio vacío.
        part = this.rcnSeleccionado.getParticulaMadre() != null && this.rcnSeleccionado.getParticulaMadre().matches("\\d+")
                ? daoParticula.find(new Integer(this.rcnSeleccionado.getParticulaMadre()))
                : null;

        String nombresMadre = this.rcnSeleccionado.getPrimerApellidoMadre().toUpperCase()
                + (part == null ? "" : " " + part.getPARDescr().toUpperCase())
                + (this.rcnSeleccionado.getSegundoApellidoMadre() == null || this.rcnSeleccionado.getSegundoApellidoMadre().trim().isEmpty() ? "" : " " + this.rcnSeleccionado.getSegundoApellidoMadre().toUpperCase())
                + " " + this.rcnSeleccionado.getPrimerNombreMadre().toUpperCase()
                + (this.rcnSeleccionado.getSegundoNombreMadre() == null || this.rcnSeleccionado.getSegundoNombreMadre().trim().isEmpty() ? "" : " " + this.rcnSeleccionado.getSegundoNombreMadre().toUpperCase());

        nombresMadre = nombresMadre.trim();
        nombresMadre += " " + String.format("%" + (Math.abs(nombresMadre.length() - 68) + 1) + "s", "*").replace(" ", " *");

        //Se construye el texto del documento de identidad de la madre, llenando con * el espacio vacío.
        String docIdMadre = "";
        if (this.rcnSeleccionado.getClaseDocIdentidadMadre() != null) {
            if (this.rcnSeleccionado.getClaseDocIdentidadMadre().getClaseDoc().equalsIgnoreCase(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                docIdMadre += this.rcnSeleccionado.getClaseDocIdentidadMadre().getDescripcion().trim().toUpperCase();
            } else {
                docIdMadre += this.rcnSeleccionado.getClaseDocIdentidadMadre().getClaseDoc().trim().toUpperCase();
            }
        }
        if (this.rcnSeleccionado.getNumDocIdentidadMadre() != null) {
            if (!this.rcnSeleccionado.getNumDocIdentidadMadre().isEmpty()) {
                docIdMadre += " No. ";
                docIdMadre += convertirANumero(this.rcnSeleccionado.getNumDocIdentidadMadre());
            }
        }

        docIdMadre += " " + String.format("%" + (Math.abs(docIdMadre.length() - 42) + 1) + "s", "*").replace(" ", " *");

        //Se contruye el texto de la primera nacionalidad de la madre, llenando con * el espacio vacío.
        String nacionalidadMadre = this.rcnSeleccionado.getPrimeraNacionalidadMadre() != null
                ? this.rcnSeleccionado.getPrimeraNacionalidadMadre().getDescripcion().trim().toUpperCase()
                : "";
        nacionalidadMadre += " " + String.format("%" + (Math.abs(nacionalidadMadre.length() - 24) + 1) + "s", "*").replace(" ", " *");

        //Se construye el nombre del padre, llenando con * el espacio vacío.
        String nombresPadre = this.rcnSeleccionado.getPrimerApellidoPadre().toUpperCase()
                + (this.rcnSeleccionado.getSegundoApellidoPadre() == null || this.rcnSeleccionado.getSegundoApellidoPadre().trim().isEmpty() ? "" : " " + this.rcnSeleccionado.getSegundoApellidoPadre().toUpperCase())
                + " " + this.rcnSeleccionado.getPrimerNombrePadre().toUpperCase()
                + (this.rcnSeleccionado.getSegundoNombrePadre() == null || this.rcnSeleccionado.getSegundoNombrePadre().trim().isEmpty() ? "" : " " + this.rcnSeleccionado.getSegundoNombrePadre().toUpperCase());

        nombresPadre = nombresPadre.trim();
        nombresPadre += " " + String.format("%" + (Math.abs(nombresPadre.length() - 68) + 1) + "s", "*").replace(" ", " *");

        //Se construye el texto del documento de identidad del padre, llenando con * el espacio vacío.
        String docIdPadre = "";
        if (this.rcnSeleccionado.getClaseDocIdentidadPadre() != null) {
            if (this.rcnSeleccionado.getClaseDocIdentidadPadre().getClaseDoc().equalsIgnoreCase(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                docIdPadre += this.rcnSeleccionado.getClaseDocIdentidadPadre().getDescripcion().trim().toUpperCase();
            } else {
                docIdPadre += this.rcnSeleccionado.getClaseDocIdentidadPadre().getClaseDoc().trim().toUpperCase();
            }
        }
        if (this.rcnSeleccionado.getNumeroDocIdentidadPadre() != null) {
            if (!this.rcnSeleccionado.getNumeroDocIdentidadPadre().isEmpty()) {
                docIdPadre += " No. ";
                docIdPadre += convertirANumero(this.rcnSeleccionado.getNumeroDocIdentidadPadre());
            }
        }

        docIdPadre += " " + String.format("%" + (Math.abs(docIdPadre.length() - 42) + 1) + "s", "*").replace(" ", " *");

        //Se contruye el texto de la primera nacionalidad del padre, llenando con * el espacio vacío.
        String nacionalidadPadre = this.rcnSeleccionado.getPrimeraNacionalidadPadre() != null
                ? this.rcnSeleccionado.getPrimeraNacionalidadPadre().getDescripcion().trim().toUpperCase()
                : "";
        nacionalidadPadre += " " + String.format("%" + (Math.abs(nacionalidadPadre.length() - 24) + 1) + "s", "*").replace(" ", " *");

        //Se construye el nombre del denunciante, llenando con * el espacio vacío.
        part = this.rcnSeleccionado.getParticulaDeclarante() != null && this.rcnSeleccionado.getParticulaDeclarante().matches("\\d+")
                ? daoParticula.find(new Integer(this.rcnSeleccionado.getParticulaDeclarante()))
                : null;

        String nombresDenunciante
                = this.rcnSeleccionado.getTipoDeclarante() != null
                ? this.rcnSeleccionado.getTipoDeclarante().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO").charAt(0))
                ? (this.rcnSeleccionado.getTipoDeclaranteJuridico() != null
                ? this.rcnSeleccionado.getTipoDeclaranteJuridico().getDescripcion().trim().toUpperCase()
                : "")
                : ((this.rcnSeleccionado.getPrimerApellidoDeclarante() != null ? this.rcnSeleccionado.getPrimerApellidoDeclarante().toUpperCase() : "")
                + (part == null ? "" : " " + part.getPARDescr().toUpperCase())
                + (this.rcnSeleccionado.getSegundoApellidoDeclarante() == null || this.rcnSeleccionado.getSegundoApellidoDeclarante().trim().isEmpty() ? "" : " " + this.rcnSeleccionado.getSegundoApellidoDeclarante().toUpperCase())
                + " " + this.rcnSeleccionado.getPrimerNombreDeclarante().toUpperCase()
                + (this.rcnSeleccionado.getSegundoNombreDeclarante() == null || this.rcnSeleccionado.getSegundoNombreDeclarante().trim().isEmpty() ? "" : " " + this.rcnSeleccionado.getSegundoNombreDeclarante().toUpperCase()))
                : "";

        nombresDenunciante = nombresDenunciante.trim();
        nombresDenunciante += " " + String.format("%" + (Math.abs(nombresDenunciante.length() - 68) + 1) + "s", "*").replace(" ", " *");

        //Se construye el texto del documento de identidad del denunciante, llenando con * el espacio vacío.
        String docIdDenunciante = "";
        if (this.rcnSeleccionado.getClaseDocIdentidadDeclarante() != null) {
            if (this.rcnSeleccionado.getClaseDocIdentidadDeclarante().getClaseDoc().equalsIgnoreCase(PropertyGetter.getConfigProperty("SIN_INFORMACION"))) {
                docIdDenunciante += this.rcnSeleccionado.getClaseDocIdentidadDeclarante().getDescripcion().trim().toUpperCase();
            } else {
                docIdDenunciante += this.rcnSeleccionado.getClaseDocIdentidadDeclarante().getClaseDoc().trim().toUpperCase();
            }
        }
        if (this.rcnSeleccionado.getNumDocIdentidadDeclarante() != null) {
            if (!this.rcnSeleccionado.getNumDocIdentidadDeclarante().isEmpty()) {
                docIdDenunciante += " No. ";
                docIdDenunciante += convertirANumero(this.rcnSeleccionado.getNumDocIdentidadDeclarante());
            }
        }

        docIdDenunciante += " " + String.format("%" + (Math.abs(docIdDenunciante.length() - 42) + 1) + "s", "*").replace(" ", " *");

        //Se construye el nombre del primer testigo, llenando con * el espacio vacío.
        part = this.rcnSeleccionado.getParticulaTestigo1() != null && this.rcnSeleccionado.getParticulaTestigo1().matches("\\d+")
                ? daoParticula.find(new Integer(this.rcnSeleccionado.getParticulaTestigo1()))
                : null;

        String nombreTestigo1
                = (this.rcnSeleccionado.getPrimerApellidoTestigo1() != null ? this.rcnSeleccionado.getPrimerApellidoTestigo1().toUpperCase() : "")
                + (part == null ? "" : " " + part.getPARDescr().toUpperCase())
                + (this.rcnSeleccionado.getSegundoApellidoTestigo1() == null || this.rcnSeleccionado.getSegundoApellidoTestigo1().trim().isEmpty() ? "" : " " + this.rcnSeleccionado.getSegundoApellidoTestigo1().toUpperCase())
                + (this.rcnSeleccionado.getPrimerNombreTestigo1() != null ? " " + this.rcnSeleccionado.getPrimerNombreTestigo1().toUpperCase() : "")
                + (this.rcnSeleccionado.getSegundoNombreTestigo1() == null || this.rcnSeleccionado.getSegundoNombreTestigo1().trim().isEmpty() ? "" : " " + this.rcnSeleccionado.getSegundoNombreTestigo1().toUpperCase());

        nombreTestigo1 = nombreTestigo1.trim();
        nombreTestigo1 += " " + String.format("%" + (Math.abs(nombreTestigo1.length() - 68) + 1) + "s", "*").replace(" ", " *");

        //Se construye el texto del documento de identidad del denunciante, llenando con * el espacio vacío.
        String docIdTestigo1 = "";
        if (this.rcnSeleccionado.getClaseDocIdentidadTestigo1() != null) {
            if (!this.rcnSeleccionado.getClaseDocIdentidadTestigo1().getClaseDoc().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                docIdTestigo1 += this.rcnSeleccionado.getClaseDocIdentidadTestigo1().getClaseDoc().trim().toUpperCase();
            }
        }
        if (this.rcnSeleccionado.getNumDocIdentidadTestigo1() != null) {
            if (!this.rcnSeleccionado.getNumDocIdentidadTestigo1().isEmpty()) {
                docIdTestigo1 += " No. ";
                docIdTestigo1 += convertirANumero(this.rcnSeleccionado.getNumDocIdentidadTestigo1());
            }
        }

        docIdTestigo1 += " " + String.format("%" + (Math.abs(docIdTestigo1.length() - 42) + 1) + "s", "*").replace(" ", " *");

        //Se construye el nombre del segundo testigo, llenando con * el espacio vacío.
        part = this.rcnSeleccionado.getParticulaTestigo2() != null && this.rcnSeleccionado.getParticulaTestigo2().matches("\\d+")
                ? daoParticula.find(new Integer(this.rcnSeleccionado.getParticulaTestigo2()))
                : null;

        String nombreTestigo2
                = (this.rcnSeleccionado.getPrimerApellidoTestigo2() != null ? this.rcnSeleccionado.getPrimerApellidoTestigo2().toUpperCase() : "")
                + (part == null ? "" : " " + part.getPARDescr().toUpperCase())
                + (this.rcnSeleccionado.getSegundoApellidoTestigo2() == null || this.rcnSeleccionado.getSegundoApellidoTestigo2().trim().isEmpty() ? "" : " " + this.rcnSeleccionado.getSegundoApellidoTestigo2().toUpperCase())
                + (this.rcnSeleccionado.getPrimerNombreTestigo2() != null ? " " + this.rcnSeleccionado.getPrimerNombreTestigo2().toUpperCase() : "")
                + (this.rcnSeleccionado.getSegundoNombreTestigo2() == null || this.rcnSeleccionado.getSegundoNombreTestigo2().trim().isEmpty() ? "" : " " + this.rcnSeleccionado.getSegundoNombreTestigo2().toUpperCase());

        nombreTestigo2 = nombreTestigo2.trim();
        nombreTestigo2 += " " + String.format("%" + (Math.abs(nombreTestigo2.length() - 68) + 1) + "s", "*").replace(" ", " *");

        //Se construye el texto del documento de identidad del denunciante, llenando con * el espacio vacío.
        String docIdTestigo2 = "";
        if (this.rcnSeleccionado.getClaseDocIdentidadTestigo2() != null) {
            if (!this.rcnSeleccionado.getClaseDocIdentidadTestigo2().getClaseDoc().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                docIdTestigo2 += this.rcnSeleccionado.getClaseDocIdentidadTestigo2().getClaseDoc().trim().toUpperCase();
            }
        }
        if (this.rcnSeleccionado.getNumDocIdentidadTestigo2() != null) {
            if (!this.rcnSeleccionado.getNumDocIdentidadTestigo2().isEmpty()) {
                docIdTestigo2 += " No. ";
                docIdTestigo2 += convertirANumero(this.rcnSeleccionado.getNumDocIdentidadTestigo2());
            }
        }

        docIdTestigo2 += " " + String.format("%" + (Math.abs(docIdTestigo2.length() - 42) + 1) + "s", "*").replace(" ", " *");

        //Se formatea la fecha de inscripción;
        String anoInscripcion = this.rcnSeleccionado.getFechaInscripcion() != null
                ? DateOperations.getFechaFormateada(this.rcnSeleccionado.getFechaInscripcion(), "yyyy")
                : null;
        String mesInscripcion = this.rcnSeleccionado.getFechaInscripcion() != null
                ? meses[new Integer(DateOperations.getFechaFormateada(this.rcnSeleccionado.getFechaInscripcion(), "MM")) - 1]
                : null;
        String diaInscripcion = this.rcnSeleccionado.getFechaInscripcion() != null
                ? DateOperations.getFechaFormateada(this.rcnSeleccionado.getFechaInscripcion(), "dd")
                : null;

        //Se abre la plantilla.
        FileInputStream inputStream = new FileInputStream(origen);

        //Create Workbook instance holding reference to .xlsx file
        XSSFWorkbook workbook = new XSSFWorkbook(inputStream);

        inputStream.close();

        //Get first/desired sheet from the workbook
        XSSFSheet sheet = workbook.getSheetAt(0);

        //Iterate through each rows one by one
        Iterator<Row> rowIterator = sheet.iterator();

        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();

            //For each row, iterate through all the columns
            Iterator<Cell> cellIterator = row.cellIterator();

            while (cellIterator.hasNext()) {
                Cell cell = cellIterator.next();

                if (Cell.CELL_TYPE_FORMULA == cell.getCellType() || Cell.CELL_TYPE_STRING == cell.getCellType()) {
                    cell.setCellType(Cell.CELL_TYPE_STRING);

                    if (cell.getStringCellValue().equals(nuipLabel)) {
                        cell.setCellValue(this.rcnSeleccionado.getNumeroDocIdentidadInscrito());
                    } else if (cell.getStringCellValue().equals(tipoRegLabel)) {
                        cell.setCellValue(
                                this.rcnSeleccionado.getCodOficina().getTipoOficina().getTipoOficina().trim().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"))
                                ? "X" : ""
                        );
                    } else if (cell.getStringCellValue().equals(tipoNotLabel)) {
                        cell.setCellValue(
                                this.rcnSeleccionado.getCodOficina().getTipoOficina().getTipoOficina().trim().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"))
                                ? "X" : ""
                        );
                    } else if (cell.getStringCellValue().equals(tipoCorLabel)) {
                        cell.setCellValue(
                                this.rcnSeleccionado.getCodOficina().getTipoOficina().getTipoOficina().trim().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO"))
                                ? "X" : ""
                        );
                    } else if (cell.getStringCellValue().equals(tipoConLabel)) {
                        cell.setCellValue(
                                this.rcnSeleccionado.getCodOficina().getTipoOficina().getTipoOficina().trim().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"))
                                ? "X" : ""
                        );
                    } else if (cell.getStringCellValue().equals(tipoInsLabel)) {
                        cell.setCellValue(
                                this.rcnSeleccionado.getCodOficina().getTipoOficina().getTipoOficina().trim().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"))
                                ? "X" : ""
                        );
                    } else if (cell.getStringCellValue().equals(codOf1Label)) {
                        cell.setCellValue("" + this.rcnSeleccionado.getCodOficina().getCodOficina().charAt(0));
                    } else if (cell.getStringCellValue().equals(codOf2Label)) {
                        cell.setCellValue("" + this.rcnSeleccionado.getCodOficina().getCodOficina().charAt(1));
                    } else if (cell.getStringCellValue().equals(codOf3Label)) {
                        cell.setCellValue("" + this.rcnSeleccionado.getCodOficina().getCodOficina().charAt(2));
                    } else if (cell.getStringCellValue().equals(lugarOficinaLabel)) {
                        cell.setCellValue(lugarOficinaDescr);
                    } else if (cell.getStringCellValue().equals(apellido1Label)) {
                        cell.setCellValue(apellido1Inscrito);
                    } else if (cell.getStringCellValue().equals(apellido2Label)) {
                        cell.setCellValue(apellido2Inscrito);
                    } else if (cell.getStringCellValue().equals(nombresInscritoLabel)) {
                        cell.setCellValue(nombresInscrito);
                    } else if (cell.getStringCellValue().equals(anoNacimiento1Label)) {
                        cell.setCellValue(anoNacimiento != null ? anoNacimiento.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoNacimiento2Label)) {
                        cell.setCellValue(anoNacimiento != null ? anoNacimiento.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoNacimiento3Label)) {
                        cell.setCellValue(anoNacimiento != null ? anoNacimiento.charAt(2) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoNacimiento4Label)) {
                        cell.setCellValue(anoNacimiento != null ? anoNacimiento.charAt(3) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesNacimiento1Label)) {
                        cell.setCellValue(mesNacimiento != null ? mesNacimiento.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesNacimiento2Label)) {
                        cell.setCellValue(mesNacimiento != null ? mesNacimiento.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesNacimiento3Label)) {
                        cell.setCellValue(mesNacimiento != null ? mesNacimiento.charAt(2) + "" : "");
                    } else if (cell.getStringCellValue().equals(diaNacimiento1Label)) {
                        cell.setCellValue(diaNacimiento != null ? diaNacimiento.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(diaNacimiento2Label)) {
                        cell.setCellValue(diaNacimiento != null ? diaNacimiento.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(sexoLabel)) {
                        cell.setCellValue(this.rcnSeleccionado.getSexo() != null ? this.rcnSeleccionado.getSexo().getDescripcion().trim().toUpperCase() : "");
                    } else if (cell.getStringCellValue().equals(grupoSangLabel)) {
                        cell.setCellValue(this.rcnSeleccionado.getGrupoSang() != null && this.rcnSeleccionado.getGrupoSang().getGrupoSangPK() != null
                                ? this.rcnSeleccionado.getGrupoSang().getGrupoSangPK().getGrupoSang().trim().toUpperCase() : "");
                    } else if (cell.getStringCellValue().equals(factorRHLabel)) {
                        cell.setCellValue(this.rcnSeleccionado.getGrupoSang() != null && this.rcnSeleccionado.getGrupoSang().getGrupoSangPK() != null
                                ? (this.rcnSeleccionado.getGrupoSang().getGrupoSangPK().getFactorRh().trim().equalsIgnoreCase("+")
                                ? "POSITIVO"
                                : this.rcnSeleccionado.getGrupoSang().getGrupoSangPK().getFactorRh().trim().equalsIgnoreCase("-")
                                ? "NEGATIVO"
                                : this.rcnSeleccionado.getGrupoSang().getGrupoSangPK().getFactorRh().trim())
                                : "");
//                        cell.setCellValue(this.rcnSeleccionado.getGrupoSang() != null && this.rcnSeleccionado.getGrupoSang().getGrupoSangPK() != null
//                                ? this.rcnSeleccionado.getGrupoSang().getGrupoSangPK().getFactorRh().trim().toUpperCase() : "");
                    } else if (cell.getStringCellValue().equals(lugarNacimientoLabel)) {
                        cell.setCellValue(lugarNacimientoDesc);
                    } else if (cell.getStringCellValue().equals(tipoDocAntecedenteLabel)) {
                        cell.setCellValue(tipoDocAntecedente);
                    } else if (cell.getStringCellValue().equals(numCertificadoVivoLabel)) {
                        cell.setCellValue(numCertificadoVivo);
                    } else if (cell.getStringCellValue().equals(nombresMadreLabel)) {
                        cell.setCellValue(nombresMadre);
                    } else if (cell.getStringCellValue().equals(docIdMadreLabel)) {
                        cell.setCellValue(docIdMadre);
                    } else if (cell.getStringCellValue().equals(nacionalidadMadreLabel)) {
                        cell.setCellValue(nacionalidadMadre);
                    } else if (cell.getStringCellValue().equals(nombresPadreLabel)) {
                        cell.setCellValue(nombresPadre);
                    } else if (cell.getStringCellValue().equals(docIdPadreLabel)) {
                        cell.setCellValue(docIdPadre);
                    } else if (cell.getStringCellValue().equals(nacionalidadPadreLabel)) {
                        cell.setCellValue(nacionalidadPadre);
                    } else if (cell.getStringCellValue().equals(nombresDenuncianteLabel)) {
                        cell.setCellValue(nombresDenunciante);
                    } else if (cell.getStringCellValue().equals(docIdDenLabel)) {
                        cell.setCellValue(docIdDenunciante);
                    } else if (cell.getStringCellValue().equals(primerTestigoLabel) && this.rcnSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("RS")) {
                        cell.setCellValue(String.format("%68s", "*").replace(" ", " *"));
                    } else if (cell.getStringCellValue().equals(docIdTes1Label) && this.rcnSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("RS")) {
                        cell.setCellValue(String.format("%44s", "*").replace(" ", " *"));
                    } else if (cell.getStringCellValue().equals(firmaTes1Label) && this.rcnSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("RS")) {
                        cell.setCellValue(String.format("%24s", "*").replace(" ", " *"));
                    } else if (cell.getStringCellValue().equals(segundoTestigoLabel) && this.rcnSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("RS")) {
                        cell.setCellValue(String.format("%68s", "*").replace(" ", " *"));
                    } else if (cell.getStringCellValue().equals(docIdTes2Label) && this.rcnSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("RS")) {
                        cell.setCellValue(String.format("%44s", "*").replace(" ", " *"));
                    } else if (cell.getStringCellValue().equals(firmaTes2Label) && this.rcnSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("RS")) {
                        cell.setCellValue(String.format("%24s", "*").replace(" ", " *"));

                    } else if (cell.getStringCellValue().equals(primerTestigoLabel) && this.rcnSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("IN")) {
                        cell.setCellValue(nombreTestigo1);
                    } else if (cell.getStringCellValue().equals(docIdTes1Label) && this.rcnSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("IN")) {
                        cell.setCellValue(docIdTestigo1);
                    } else if (cell.getStringCellValue().equals(firmaTes1Label) && this.rcnSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("IN")) {
                        if (this.rcnSeleccionado.getClaseDocIdentidadTestigo1() != null) {
                            if (this.rcnSeleccionado.getClaseDocIdentidadTestigo1().getClaseDoc().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                                cell.setCellValue(String.format("%24s", "*").replace(" ", " *"));
                            } else {
                                cell.setCellValue(" ");
                            }
                        } else {
                            cell.setCellValue(String.format("%24s", "*").replace(" ", " *"));
                        }
                    } else if (cell.getStringCellValue().equals(segundoTestigoLabel) && this.rcnSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("IN")) {
                        cell.setCellValue(nombreTestigo2);
                    } else if (cell.getStringCellValue().equals(docIdTes2Label) && this.rcnSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("IN")) {
                        cell.setCellValue(docIdTestigo2);
                    } else if (cell.getStringCellValue().equals(firmaTes2Label) && this.rcnSeleccionado.getTipoEventoRCx().getCodTipoEventoRCx().equals("IN")) {
                        if (this.rcnSeleccionado.getClaseDocIdentidadTestigo2() != null) {
                            if (this.rcnSeleccionado.getClaseDocIdentidadTestigo2().getClaseDoc().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                                cell.setCellValue(String.format("%24s", "*").replace(" ", " *"));
                            } else {
                                cell.setCellValue(" ");
                            }
                        } else {
                            cell.setCellValue(String.format("%24s", "*").replace(" ", " *"));
                        }

                    } else if (cell.getStringCellValue().equals(anoIns1Label)) {
                        cell.setCellValue(anoInscripcion != null ? anoInscripcion.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoIns2Label)) {
                        cell.setCellValue(anoInscripcion != null ? anoInscripcion.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoIns3Label)) {
                        cell.setCellValue(anoInscripcion != null ? anoInscripcion.charAt(2) + "" : "");
                    } else if (cell.getStringCellValue().equals(anoIns4Label)) {
                        cell.setCellValue(anoInscripcion != null ? anoInscripcion.charAt(3) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesIns1Label)) {
                        cell.setCellValue(mesInscripcion != null ? mesInscripcion.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesIns2Label)) {
                        cell.setCellValue(mesInscripcion != null ? mesInscripcion.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(mesIns3Label)) {
                        cell.setCellValue(mesInscripcion != null ? mesInscripcion.charAt(2) + "" : "");
                    } else if (cell.getStringCellValue().equals(diaIns1Label)) {
                        cell.setCellValue(diaInscripcion != null ? diaInscripcion.charAt(0) + "" : "");
                    } else if (cell.getStringCellValue().equals(diaIns2Label)) {
                        cell.setCellValue(diaInscripcion != null ? diaInscripcion.charAt(1) + "" : "");
                    } else if (cell.getStringCellValue().equals(atorizaLabel)) {
                        cell.setCellValue(this.rcnSeleccionado.getNombreFuncionarioAutoriza() != null ? this.rcnSeleccionado.getNombreFuncionarioAutoriza().trim().toUpperCase() : "");
                    } else if (cell.getStringCellValue().equals(funcionarioReconocimientoLabel)) {
                        cell.setCellValue(this.rcnSeleccionado.getFuncionarioReconocimiento() != null ? this.rcnSeleccionado.getFuncionarioReconocimiento().trim().toUpperCase() : "");
                    } else if (cell.getStringCellValue().contains(notasLabel)) {
                        cell.setCellValue(notasRegistro);
                    }
                }
            }
        }

        FileOutputStream fileOut = new FileOutputStream(destino);
        workbook.write(fileOut);
        fileOut.close();
    }

    /**
     * <p>
     * Actualiza el registro civil impreso cuando este se imprimió de forma
     * exitosa.</p>
     */
    public void actualizarRegistro() {
        try {
            boolean redirigir = false;

            TipoEventoRCx eventoAnterior;
            Estados estadoInvalido = new Estados(PropertyGetter.getConfigProperty("ESTADO_INVALIDO"));

            RequestContext context = RequestContext.getCurrentInstance();

            FacesMessage msg = null;
            boolean actualizado = false;
            boolean extramatrimonial = false;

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
            
                    if (this.tipoRC.equals(Rcd.class.getSimpleName())) {
                        this.rcdSeleccionado = (Rcd) this.objectRCx;
                        
                        idTabla = ID_TABLA_RCD;
                        idColumna = ID_COLUMNA_ESTADO_RCD;
                        valorAnterior = rcdSeleccionado.getEstadoProceso().getCodEstados();
                        idRCx = rcdSeleccionado.getIdRCD();

                        eventoAnterior = this.rcdSeleccionado.getTipoEventoRCx();

                        JpaGenericController<Rcd> dao = new JpaGenericController<Rcd>(Rcd.class);
                        LOG.log(Level.INFO, "Impresión serial - actualizar estado RCD inicio  {0}", super.getUserLogin());
                        this.rcdSeleccionado.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO")));
                        this.rcdSeleccionado.setFechaYHoraGrabacion(new Date());
                        this.rcdSeleccionado.setUsuario(super.getUserLogin());
                        this.rcdSeleccionado.setIpUsuario(super.getIpClient());

                        dao.update(rcdSeleccionado, new String[]{"estadoProceso", "fechaYHoraGrabacion", "usuario", "ipUsuario"},
                            rcdSeleccionado.getEstadoProceso(), rcdSeleccionado.getFechaYHoraGrabacion(), rcdSeleccionado.getUsuario(), rcdSeleccionado.getIpUsuario());
                        LOG.log(Level.INFO, "Impresión serial - actualizar estado RCD fin  {0}", super.getUserLogin());

                        actualizado = this.rcdSeleccionado != null;

                        if (actualizado) {
                            if (eventoAnterior.getCodTipoEventoRCx().trim().toUpperCase().equals(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL").trim().toUpperCase())) {
                                List<Notas> notasRCD = NotaParser.stringToNotas(this.rcdSeleccionado.getNotas());
                                Notas notaReemplazo = null;

                                for (Notas n : notasRCD) {
                                    if (n.getCodNota() == Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_REEMPLAZO"))) {
                                        notaReemplazo = n;
                                        break;
                                    }
                                }

                                if (notaReemplazo != null) {
                                    String str = notaReemplazo.getDescripcionUsuario();

                                    int indiceSerial = PropertyGetter.getConfigProperty("TEXTO_REEMPLAZO_SERIAL").length();
                                    int indiceFchIns = str.indexOf(PropertyGetter.getConfigProperty("TEXTO_REEMPLAZO_FCH_INSCRIPCION"));

                                    String serial = str.substring(indiceSerial, indiceFchIns);
                                    String fechaIns = str.substring(indiceFchIns + PropertyGetter.getConfigProperty("TEXTO_REEMPLAZO_FCH_INSCRIPCION").length());
                                    Date fchInscripcion = DateOperations.getFecha(fechaIns, DateOperations.DATE_FORMAT_DDMMYYYY);

                                    //quitar los ceros a la izquierda
                                    serial = String.valueOf(Long.parseLong(serial));
                                    LOG.log(Level.INFO, "Impresión serial - actualizar notas RCD inicio  {0}", super.getUserLogin());
                                    Rcd r = dao.find("Rcd.findBySerialFechaEstado",
                                            new String[]{"serial", "fechaInscripcion", "estadoProceso"},
                                            serial, fchInscripcion, estadoInvalido);

                                    if (r != null) {
                                        Object[] argumentosMensaje = {
                                            ajustarLongitud(this.rcdSeleccionado.getSerial(), 10),
                                            DateOperations.getFechaFormateada(this.rcdSeleccionado.getFechaInscripcion(), DateOperations.DATE_FORMAT_DDMMYYYY),};

                                        formatter.applyPattern(mensajes.getString("notas.reemplazo.descripcion"));

                                        Notas n = new Notas();
                                        n.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_REEMPLAZADO")));
                                        n.setDescripcionUsuario(formatter.format(argumentosMensaje));

                                        List<Notas> notas = NotaParser.stringToNotas(r.getNotas());
                                        notas.add(n);

                                        r.setNotas(NotaParser.notaToString(notas));
                                        dao.update(r, new String[] {"notas"}, r.getNotas());
                                    }
                                    LOG.log(Level.INFO, "Impresión serial - actualizar notas RCD fin  {0}", super.getUserLogin());
                                }
                            }

                            this.listadoRcd.remove(this.rcdSeleccionado);
                            this.rcdSeleccionado = null;
                        }

                        redirigir = true;
                    } else if (this.tipoRC.equals(Rcm.class.getSimpleName())) {
                        this.rcmSeleccionado = (Rcm) this.objectRCx;

                        idTabla = ID_TABLA_RCM;
                        idColumna = ID_COLUMNA_ESTADO_RCM;
                        valorAnterior = rcmSeleccionado.getEstadoProceso().getCodEstados();
                        idRCx = rcmSeleccionado.getIdRCM();
                        eventoAnterior = this.rcmSeleccionado.getTipoEventoRCx();

                        JpaGenericController<Rcm> dao = new JpaGenericController<Rcm>(Rcm.class);
                        LOG.log(Level.INFO, "Impresión serial - actualizar estado RCM inicio  {0}", super.getUserLogin());
                        this.rcmSeleccionado.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO")));
                        this.rcmSeleccionado.setFechaYHoraGrabacion(new Date());
                        this.rcmSeleccionado.setUsuario(super.getUserLogin());
                        this.rcmSeleccionado.setIpUsuario(super.getIpClient());

                        dao.update(rcmSeleccionado, new String[]{"estadoProceso", "fechaYHoraGrabacion", "usuario", "ipUsuario"},
                                rcmSeleccionado.getEstadoProceso(), rcmSeleccionado.getFechaYHoraGrabacion(), rcmSeleccionado.getUsuario(), rcmSeleccionado.getIpUsuario());

                        LOG.log(Level.INFO, "Impresión serial - actualizar estado RCM fin  {0}", super.getUserLogin());
                        actualizado = this.rcmSeleccionado != null;

                        if (actualizado) {
                            if (eventoAnterior.getCodTipoEventoRCx().trim().toUpperCase().equals(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL").trim().toUpperCase())) {
                                List<Notas> notasRCM = NotaParser.stringToNotas(this.rcmSeleccionado.getNotas());
                                Notas notaReemplazo = null;

                                for (Notas n : notasRCM) {
                                    if (n.getCodNota() == Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_REEMPLAZO"))) {
                                        notaReemplazo = n;
                                        break;
                                    }
                                }

                                if (notaReemplazo != null) {
                                    String str = notaReemplazo.getDescripcionUsuario();

                                    int indiceSerial = PropertyGetter.getConfigProperty("TEXTO_REEMPLAZO_SERIAL").length();
                                    int indiceFchIns = str.indexOf(PropertyGetter.getConfigProperty("TEXTO_REEMPLAZO_FCH_INSCRIPCION"));

                                    String serial = str.substring(indiceSerial, indiceFchIns);
                                    String fechaIns = str.substring(indiceFchIns + PropertyGetter.getConfigProperty("TEXTO_REEMPLAZO_FCH_INSCRIPCION").length());
                                    Date fchInscripcion = DateOperations.getFecha(fechaIns, DateOperations.DATE_FORMAT_DDMMYYYY);
                                    LOG.log(Level.INFO, "Impresión serial - actualizar notas RCM inicio  {0}", super.getUserLogin());
                                    serial = String.valueOf(Long.parseLong(serial));
                                    Rcm r = dao.find("Rcm.findBySerialFechaEstado",
                                            new String[]{"serial", "fechaInscripcion", "estadoProceso"},
                                            serial, fchInscripcion, estadoInvalido);

                                    if (r != null) {
                                        Object[] argumentosMensaje = {
                                            ajustarLongitud(this.rcmSeleccionado.getSerial(), 10),
                                            DateOperations.getFechaFormateada(this.rcmSeleccionado.getFechaInscripcion(), DateOperations.DATE_FORMAT_DDMMYYYY),};

                                        formatter.applyPattern(mensajes.getString("notas.reemplazo.descripcion"));

                                        Notas n = new Notas();
                                        n.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_REEMPLAZADO")));
                                        n.setDescripcionUsuario(formatter.format(argumentosMensaje));

                                        List<Notas> notas = NotaParser.stringToNotas(r.getNotas());
                                        notas.add(n);

                                        r.setNotas(NotaParser.notaToString(notas));
                                        dao.update(r, new String[] {"notas"}, r.getNotas());
                                    }
                                    LOG.log(Level.INFO, "Impresión serial - actualizar notas RCM fin  {0}", super.getUserLogin());
                                }
                            }

                            this.listadoRcm.remove(this.rcmSeleccionado);
                            this.rcmSeleccionado = null;
                        }

                        redirigir = true;
                    } else if (this.tipoRC.equals(Rcn.class.getSimpleName())) {
                        this.rcnSeleccionado = (Rcn) this.objectRCx;

                        idTabla = ID_TABLA_RCN;
                        idColumna = ID_COLUMNA_ESTADO_RCN;
                        valorAnterior = rcnSeleccionado.getEstadoProceso().getCodEstados();
                        idRCx = rcnSeleccionado.getIdRCN();
                        
                        eventoAnterior = this.rcnSeleccionado.getTipoEventoRCx();
                        LOG.log(Level.INFO, "Impresión serial - actualizar estado RCN inicio  {0}", super.getUserLogin());
                        JpaGenericController<Rcn> dao = new JpaGenericController<Rcn>(Rcn.class);

                        this.rcnSeleccionado.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO")));
                        this.rcnSeleccionado.setFechaYHoraGrabacion(new Date());
                        this.rcnSeleccionado.setUsuario(super.getUserLogin());
                        this.rcnSeleccionado.setIpUsuario(super.getIpClient());

                        dao.update(rcnSeleccionado, new String[]{"estadoProceso", "fechaYHoraGrabacion", "usuario", "ipUsuario"},
                                rcnSeleccionado.getEstadoProceso(), rcnSeleccionado.getFechaYHoraGrabacion(), rcnSeleccionado.getUsuario(), rcnSeleccionado.getIpUsuario());

                        LOG.log(Level.INFO, "Impresión serial - actualizar estado RCN fin  {0}", super.getUserLogin());
                        actualizado = this.rcnSeleccionado != null;

                        if (actualizado) {
                            if (eventoAnterior.getCodTipoEventoRCx().trim().toUpperCase().equals(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL").trim().toUpperCase())) {
                                List<Notas> notasRCM = NotaParser.stringToNotas(this.rcnSeleccionado.getNotas());
                                Notas notaReemplazo = null;

                                for (Notas n : notasRCM) {
                                    if (n.getCodNota() == Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_REEMPLAZO"))) {
                                        notaReemplazo = n;
                                        break;
                                    }
                                }

                                if (notaReemplazo != null) {
                                    String str = notaReemplazo.getDescripcionUsuario();

                                    int indiceSerial = PropertyGetter.getConfigProperty("TEXTO_REEMPLAZO_SERIAL").length();
                                    int indiceFchIns = str.indexOf(PropertyGetter.getConfigProperty("TEXTO_REEMPLAZO_FCH_INSCRIPCION"));

                                    String serial = str.substring(indiceSerial, indiceFchIns);
                                    String fechaIns = str.substring(indiceFchIns + PropertyGetter.getConfigProperty("TEXTO_REEMPLAZO_FCH_INSCRIPCION").length());
                                    Date fchInscripcion = DateOperations.getFecha(fechaIns, DateOperations.DATE_FORMAT_DDMMYYYY);

                                    serial = String.valueOf(Long.parseLong(serial));
                                    LOG.log(Level.INFO, "Impresión serial - actualizar notas RCN inicio  {0}", super.getUserLogin());;
                                    Rcn r = dao.find("Rcn.findBySerialFechaEstado",
                                            new String[]{"serial", "fechaInscripcion", "estadoProceso"},
                                            serial, fchInscripcion, estadoInvalido);

                                    if (r != null) {
                                        Object[] argumentosMensaje = {
                                            ajustarLongitud(this.rcnSeleccionado.getSerial(), 10),
                                            DateOperations.getFechaFormateada(this.rcnSeleccionado.getFechaInscripcion(), DateOperations.DATE_FORMAT_DDMMYYYY),};

                                        formatter.applyPattern(mensajes.getString("notas.reemplazo.descripcion"));

                                        Notas n = new Notas();
                                        n.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_REEMPLAZADO")));
                                        n.setDescripcionUsuario(formatter.format(argumentosMensaje));

                                        List<Notas> notas = NotaParser.stringToNotas(r.getNotas());
                                        notas.add(n);

                                        r.setNotas(NotaParser.notaToString(notas));
                                        dao.update(r, new String[] {"notas"}, r.getNotas());
                                    }
                                    LOG.log(Level.INFO, "Impresión serial - actualizar notas RCN fin  {0}", super.getUserLogin());
                                }
                            }

                            //Si el tipo de filiacion es "EXTRAMATRIMONIAL NO RECONOCIDO"
                            if (rcnSeleccionado.getTipoFiliacion() != null && rcnSeleccionado.getTipoFiliacion().getCodTipoFiliacion() != null
                                    && rcnSeleccionado.getTipoFiliacion().getCodTipoFiliacion().equals('E')) {
                                registrosImpresosBean.setRegistroRcnImpreso(rcnSeleccionado);
                                extramatrimonial = true;
                            }
                            this.listadoRcn.remove(this.rcnSeleccionado);
                            this.rcnSeleccionado = null;
                        }

                        redirigir = true;
                    }
                    
                    if (valorAnterior != null && idTabla > 0 && idColumna > 0 && idRCx > 0) {
                        auditoriaCtrl.crearAuditoria(
                                (SgrUsuario) super.getFromSession("usuario"),
                                valorAnterior,
                                PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO"),
                                idTabla,
                                idColumna,
                                idRCx
                        );
                    }

                    if (actualizado) {
                        this.impresionExitoza = "";
                        this.repetirImpresion = "";
                    }

                    context.addCallbackParam("actualizado", actualizado);
                } else {
                    context.addCallbackParam("actualizado", true);
                }
            } else {
                this.impresionExitoza = null;
                this.repetirImpresion = null;

                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "impresion.serial.sinimprimir", FacesMessage.SEVERITY_ERROR);
            }

            if (extramatrimonial) {
                context.execute("PF('dlgActaComp').show();");
            } else if (redirigir) {
                volverAImpresionRCX();
            }
        } catch (Exception e) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "impresion.error.actualizacion.estado",
                    FacesMessage.SEVERITY_ERROR, e.getMessage());

            Logger.getLogger(CtrlImpresionRCx.class.getName()).log(Level.SEVERE, "actualizarRegistro", e);
        }
    }

    /**
     * Metodo que redirige al usuario al formulario de acta complementaria.
     *
     * <p>Modificacion</p>
     * <ul>
     * <li>Se añade documentacion al metodo</li>
     * <li>Se añade la captura y el envio del parametro item en la redireccion</li>
     * </ul>
     * <p>Jose Polo - 01/31/2019</p>
     */
    public void redirigirAActaComplementaria() {
        try {
            String item = (String)super.getRequestParameterMap().get("item");
            FacesContext.getCurrentInstance().getExternalContext().redirect("actaComplementaria.xhtml?item=" + item);
        } catch (IOException ex) {
            Logger.getLogger(CtrlImpresionRCx.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void volverAImpresionRCX() {
        registrosImpresosBean.setRegistroRcnImpreso(null);
        this.fase3 = Boolean.FALSE;
        this.fase2 = Boolean.TRUE;
        super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.serial.finalizada", FacesMessage.SEVERITY_INFO);
        this.buscarRegistrosRCx();
    }

    /**
     * <p>
     * Actualiza el formulario para operación de reimpresión del serial.</p>
     */
    public void repetirImpresionRCx() {
        if (this.repetirImpresion != null && this.repetirImpresion.equals("N")) {
            this.fase3 = Boolean.FALSE;
            this.fase2 = Boolean.TRUE;

            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "impresion.serial.finalizada",
                    FacesMessage.SEVERITY_INFO);

            this.buscarRegistrosRCx();
        } else if (this.repetirImpresion != null && this.repetirImpresion.equals("S")) {
            this.reimprimirSerial = null;
        }
    }

    /**
     * <p>
     * Actualiza el formulario para operación de reimpresión del serial o si
     * pasa a la siguiente fase del aplicativo.</p>
     */
    public void reimpresionSerial() {
        if (this.reimprimirSerial != null && this.reimprimirSerial.equals("S")) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "impresion.serial.reimpresion", FacesMessage.SEVERITY_INFO);

            this.registroImpreso = false;
            this.impresionExitoza = null;
            this.repetirImpresion = null;
        } else if (this.reimprimirSerial != null && this.reimprimirSerial.equals("N")) {
            this.anularSerial = null;
        }
    }

    /**
     * <p>
     * Actualiza el formulario para la anulación, corrección de serial o la
     * cancelación de la impresión.</p>
     */
    public void anulacionDeSerial() {
        if (this.anularSerial != null && this.anularSerial.equals("A")) {
            try {
                MotivoAnulacionSerial motivo = new MotivoAnulacionSerial(PropertyGetter.getConfigProperty("ANULAR_SERIAL_FALLA_IMPRESION").charAt(0));

                RangoSerialesAnulados rango = new RangoSerialesAnulados();
                rango.setCodOficina(usuarioOficinaMovil ? oficinaMovil : this.oficina);
                rango.setTipoRegistro(this.tipoRC.toUpperCase());
                rango.setValorFinal(new BigInteger(this.serialAsignar));
                rango.setValorInicial(new BigInteger(this.serialAsignar));
                rango.setMotivoAnulacion(motivo);
                rango.setUsuario(super.getUserLogin());
                rango.setIpUsuario(super.getIpClient());
                rango.setFechaYHoraGrabacion(new Date());
                
                JpaGenericController<RangoSerialesAnulados> dao
                        = new JpaGenericController<RangoSerialesAnulados>(RangoSerialesAnulados.class);

                dao.create(rango);

                this.registroImpreso = false;
                this.impresionExitoza = null;
                this.repetirImpresion = null;
                this.reimprimirSerial = null;
                this.anularSerial = null;

                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "impresion.serial.anulado", FacesMessage.SEVERITY_INFO, this.serialAsignar);

                this.serialAsignar = null;
            } catch (Exception e) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "impresion.error.serial.anulacion", FacesMessage.SEVERITY_ERROR, e.getMessage());

                Logger.getLogger(CtrlImpresionRCx.class.getName()).log(Level.SEVERE, "1 - anulacionDeSerial", e);
            }

            try {
                if (this.tipoRC.equals(Rcd.class.getSimpleName())) {
                    JpaGenericController<Rcd> daoRCD = new JpaGenericController<Rcd>(Rcd.class);

                    this.rcdSeleccionado.setSerial(null);
                    daoRCD.update(this.rcdSeleccionado, new  String[] {"serial"}, rcdSeleccionado.getSerial());
                } else if (this.tipoRC.equals(Rcm.class.getSimpleName())) {
                    JpaGenericController<Rcm> daoRCM = new JpaGenericController<Rcm>(Rcm.class);

                    this.rcmSeleccionado.setSerial(null);
                    daoRCM.update(this.rcmSeleccionado, new  String[] {"serial"}, rcmSeleccionado.getSerial());
                } else if (this.tipoRC.equals(Rcn.class.getSimpleName())) {
                    JpaGenericController<Rcn> daoRCN = new JpaGenericController<Rcn>(Rcn.class);

                    this.rcnSeleccionado.setSerial(null);
                    daoRCN.update(this.rcnSeleccionado, new  String[] {"serial"}, rcnSeleccionado.getSerial());
                }
            } catch (Exception e) {
                Logger.getLogger(CtrlImpresionRCx.class.getName()).log(Level.SEVERE, "2 - anulacionDeSerial", e);
            }
        } else if (this.anularSerial != null && this.anularSerial.equals("C")) {
            this.reimprimirSerial = null;
            this.anularSerial = null;
        } else if (this.anularSerial != null && this.anularSerial.equals("F")) {
            this.fase3 = Boolean.FALSE;
            this.fase2 = Boolean.TRUE;

            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "impresion.serial.finalizada",
                    FacesMessage.SEVERITY_INFO);

            this.buscarRegistrosRCx();
        }
    }

    /**
     * <p>
     * Cierra el formulario de impresión y redirige el aplicativo a la página
     * inicial o a la sección de búsqueda de registros civiles.</p>
     */
    public void cancelarOperacion() {
        if (this.fase3) {
            this.fase3 = Boolean.FALSE;
            this.fase2 = Boolean.TRUE;
            rcdSeleccionado = null;
            rcmSeleccionado = null;
            rcnSeleccionado = null;

            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "impresion.serial.cancelada",
                    FacesMessage.SEVERITY_INFO);

            this.buscarRegistrosRCx();
        } else {
            try {
                FacesContext.getCurrentInstance().getExternalContext().redirect("index.jsp");
            } catch (IOException ex) {
                Logger.getLogger(CtrlImpresionRCx.class.getName()).log(Level.SEVERE, "cancelarOperacion", ex);
            }
        }
    }

    /**
     * Metodo que realiza la validacion de las respuesta de la impresora
     */
    public void validacionImpresora() {
        try {
            if (verificacionImpresora() != 0) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "impresion.warn.opciones.impresora", FacesMessage.SEVERITY_WARN);
            }
        } catch (Exception e) {
            Logger.getLogger(CtrlImpresionRCx.class.getName()).log(Level.SEVERE, "cancelarOperacion", e);
        }
    }

    /**
     * Metodo que realiza la validacion de las respuesta de la impresora
     *
     * @return 0 si la validacion no genero discrepancia en las respuestas, 1 si
     * las respuestas no concuerdan y 2 si las opciones estan sin seleccionar
     */
    public int verificacionImpresora() {
        int valRetorno = 0;
        try {
            if (this.argollado != null && !this.argollado.equals("") && this.conArgollado != null && !this.conArgollado.equals("")) {
                if (this.argollado.equals("M") && this.conArgollado.equals("S")) {
                    valRetorno = 1;
                } else if (this.argollado.equals("O") && this.conArgollado.equals("N")) {
                    valRetorno = 1;
                }
            } else if ((this.argollado == null || this.argollado.equals("")) && (this.conArgollado == null || this.conArgollado.equals(""))) {
                // Mensaje que notifica que los campos estan vacios
                valRetorno = 2;
            } else {
                // Las respuestas no concuerdan
                valRetorno = 1;
            }
        } catch (Exception e) {
            Logger.getLogger(CtrlImpresionRCx.class.getName()).log(Level.SEVERE, "cancelarOperacion", e);
        }
        return valRetorno;
    }

    public RegistrosImpresosBean getRegistrosImpresosBean() {
        return registrosImpresosBean;
    }

    public void setRegistrosImpresosBean(RegistrosImpresosBean registrosImpresosBean) {
        this.registrosImpresosBean = registrosImpresosBean;
    }

    /**
     *
     * Complementa los códigos según su longitud de la base de datos y lo
     * retorna a la creación de la ruta física de los archivos.
     *
     * @param codigo código a convertir
     * @param digitos digitod a relanar
     * @return Cadena ajustada con ceros a la izquierda
     *
     * Fecha Creación: 23/02/2016
     */
    public String ajustarLongitud(String codigo, Integer digitos) {

        Integer longitud = digitos - codigo.length();
        String complemento = "";

        for (int i = 0; i < longitud; i++) {
            complemento = complemento + "0";
        }

        codigo = complemento + codigo;

        return codigo;
    }

    /**
     * Quita los ceros a la izquierda de un número de documento.
     *
     * @param valor número a procesar.
     *
     * @return el número procesado
     */
    public String convertirANumero(String valor) {
        String str = valor;

        try {
            if (valor != null && valor.matches("\\d+")) {
                str = new BigInteger(valor).toString();
            }
        } catch (Exception e) {

        }

        return str;
    }

    public void check() {

           while(!this.registroImpreso){

            try {
                Thread.sleep(1000);
            } catch (InterruptedException ex) {

            }
        }
        RequestContext.getCurrentInstance().execute("hide();");

    }

}
