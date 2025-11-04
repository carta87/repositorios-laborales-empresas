/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.firmacertificadodigital;

import co.com.certicamara.sign.exception.SignException;
import co.gov.rnec.srcw.asociararchivorcx.view.CtrlAsociarAntecedenteRcx;
import co.gov.rnec.srcw.business.ani.CtrlAni;
import co.gov.rnec.srcw.business.ani.CtrlAsignarNUIP;
import co.gov.rnec.srcw.business.cucomunes.JasperBean;
import co.gov.rnec.srcw.business.sirc.LibroVariosService;
import co.gov.rnec.srcw.config.AuditoriaCtrl;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.CodLibroVariosDao;
import co.gov.rnec.srcw.dataaccess.dao.ICodLibroVariosDao;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.firmadigital.FirmaDigital;
import co.gov.rnec.srcw.firmadigital.excepciones.FirmaDigitalException;
import co.gov.rnec.srcw.model.Actacomplementaria;
import co.gov.rnec.srcw.model.Capturafirmahuelladigital;
import co.gov.rnec.srcw.model.Capturafirmalibrovarios;
import co.gov.rnec.srcw.model.CodLibroVarios;
import co.gov.rnec.srcw.model.DocumentoAntecedente;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.Firmahuelladigital;
import co.gov.rnec.srcw.model.Firmahuellaimplicados;
import co.gov.rnec.srcw.model.HashFirmaDigital;
import co.gov.rnec.srcw.model.HijoLegitimo;
import co.gov.rnec.srcw.model.LibroVarios;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Parametro;
import co.gov.rnec.srcw.model.ProcesoFirma;
import co.gov.rnec.srcw.model.RangoImagen;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.sgr.SgrCatalogo;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.serialinterno.SerialRcxDigitalBean;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.utilities.RcXDataModel;
import co.gov.rnec.srcw.utilities.Utilidades;
import co.gov.rnec.srcw.utilities.TipoRegistros;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.ResourceBundle;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.imageio.ImageIO;
import javax.persistence.EntityManager;
import net.sf.jasperreports.engine.JRExporterParameter;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.engine.export.JRPdfExporterParameter;
import net.sf.jasperreports.engine.query.JRJpaQueryExecuterFactory;
import org.apache.commons.io.IOUtils;
import org.hibernate.Session;
import org.hibernate.jdbc.Work;

/**
 * Clase que administra los procesos de firma digital del registro civil
 *
 * <p>
 * Modificación:</p>
 * <ul>
 * <li>Se añade el atributo
 * {@link #pdfDinamicoLibroVarios pdfDinamicoLibroVarios} junto con su getter y
 * setter.</li>
 * </ul>
 * <p>
 * José Polo 2018-03-02</p>
 *
 * <p>
 * Modificación:
 * <ul>
 * <li>Se incluyeron las funcionalidades para firma digital con token virtual y
 * anulación de RCX</li>
 * </ul>
 * 2018-10-15<br>
 * Leonardo Herrera Rojas
 * </p>
 *
 * <p>
 * Modificacion</p>
 * <ul>
 * <li>Se cambia el tipo de objeto del atributo {@link #usuario usuario} a {
 *
 * @see co.gov.rnec.srcw.model.sgr.SgrUsuario SgrUsuario}</li>
 * <li>Se elimina el atributo {@code jpaUsuario}</li>
 * </ul>
 * <p>
 * Jose Polo 24/10/2018</p>
 *
 *<p>Modificación</p>
 * <ul>
 * <li>Se agregan los métodos para cambiar el comportamiento de la asignación de seriales y
 * NUIP, validando en SIRC</li>
 * <li>Cambio en la presentación de los mensajes de proceso satisfactorio</li>
 * </ul>
 *<p>Cesar David Cañas Gamboa, 2019-11-06</p>
 *
 * @author LEONARDO HERRERA - 06-07-2016
 */
@ManagedBean
@ViewScoped
public class CtrlFirmaDigitalRcx extends AbstractCtrl implements Serializable {
    private static final Logger LOG = Logger.getLogger(CtrlFirmaDigitalRcx.class.getName());
    private static final ResourceBundle MENSAJES = ResourceBundle.getBundle(AbstractCtrl.MENSAJES_GLOBALES);
    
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
    
    /** Tipo declarante de acta complementaria para el declarante. */
    private static final String DECLARANTE_ACTA_DECLARANTE = PropertyGetter.getConfigProperty("ACTA_COMPLEMENTARIA_TIPO_DECLARANTE_DECLARANTE");
    /** Tipo declarante de acta complementaria para la madre. */
    private final String DECLARANTE_ACTA_MADRE = PropertyGetter.getConfigProperty("ACTA_COMPLEMENTARIA_TIPO_DECLARANTE_MADRE");
    
    /**
     * Global para tipo de registro RCD
     */
    private final String TIPO_REGISTRO_DEFUNCION = PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION");

    /**
     * Variable para almacenar los datos de lista de mensajes NUIP
     */
    private List<BigInteger> listaNuipSirc;
    
    /**
     * Global para tipo de registro RCM
     */
    private final String TIPO_REGISTRO_MATRIMONIO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO");

    /**
     * Global para tipo de registro RCN
     */
    private final String TIPO_REGISTRO_NACIMIENTO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO");

    /**
     * Global para tipo de iamgen firma
     */
    private final String TIPO_IMAGEN_FIRMA = PropertyGetter.getConfigProperty("TIPO_IMAGEN_FIRMA");

    /**
     * Global para tipo de iamgen huella
     */
    private final String TIPO_IMAGEN_HUELLA = PropertyGetter.getConfigProperty("TIPO_IMAGEN_HUELLA");
    
    /**
    * Global para tipo de iamgen huella
    */
    private final String TIPO_DEDO = PropertyGetter.getConfigProperty("TIPO_DEDO");

    /**
     * Global para tipo de iamgen huella plantar
     */
    private final String TIPO_IMAGEN_PLANTAR = PropertyGetter.getConfigProperty("TIPO_IMAGEN_PLANTAR");

    //Implicado
    /**
     * Global para tipo de implicado denunciante
     */
    private final String IMPLICADO_DENUNCIANTE = PropertyGetter.getConfigProperty("IMPLICADO_DENUNCIANTE");

    /**
     * Global para tipo de implicado testigo 1
     */
    private final String IMPLICADO_TESTIGO1 = PropertyGetter.getConfigProperty("IMPLICADO_TESTIGO1");

    /**
     * Global para tipo de implicado testigo 2
     */
    private final String IMPLICADO_TESTIGO2 = PropertyGetter.getConfigProperty("IMPLICADO_TESTIGO2");

    /**
     * Global para tipo de implicado firmante a ruego
     */
    private final String IMPLICADO_FIRMA_RUEGO = PropertyGetter.getConfigProperty("IMPLICADO_FIRMA_RUEGO");

    /**
     * Global para tipo de implicado inscrito
     */
    private final String IMPLICADO_EL_INSCRITO = PropertyGetter.getConfigProperty("IMPLICADO_EL_INSCRITO");

    /**
     * Global para tipo de implicado padre
     */
    private final String IMPLICADO_EL_PADRE = PropertyGetter.getConfigProperty("IMPLICADO_EL_PADRE");

    /**
     * Constante con el id del tipo de perfil firma digital en la tabla
     * {@code SIRCANI.SGR_PERFIL}
     */
    private static final String TIPO_PERFIL_FIRMA_DIGITAL = PropertyGetter.getConfigProperty("TIPO_GRUPO_FIRMA_DIGITAL");
    
    /** Código de operador de firma digital certicamara. */
    private final String FIRMA_DIGITAL_CERTICAMARA = PropertyGetter.getConfigProperty("FIRMA_DIGITAL_CERTICAMARA");
    /** Código de operador de firma digital gse. */
    private final String FIRMA_DIGITAL_GSE = PropertyGetter.getConfigProperty("FIRMA_DIGITAL_GSE");

    //Variable para definir el estado del proceso
    /**
     * Estado del proceso
     */
    private String proceso;

    /**
     * Mensajes al usuario
     */
    private String mensaje;
    
    /**
     * constrolar error durante a asignacion de seria, nuip o firma
     */
    Boolean conError = false;

    /**
     * Continuar con el proceso de firma
     */
    private Boolean continuarFirma = false;

    /**
     * Presentar acta complementaria
     */
    private Boolean presentarActa;

    /**
     * Datos de acta complementaria
     */
    private Actacomplementaria actaComplementaria;

    //usuario conectado
    /**
     * Usuario que ejecuta el proceso
     */
    private SgrUsuario usuario;

    //usuario conectado
    /**
     * Usuario que ejecuta el proceso
     */
    private boolean habilitarFirma;

    /**
     * Oficina del usuario
     */
    private Oficina oficina;

    //Inicial los JPA
    /**
     * Conector a la tabla RCM
     */
    private JpaGenericController<Rcn> jpaRcn;

    /**
     * Conector a la tabla RCD
     */
    private JpaGenericController<Rcd> jpaRcd;

    /**
     * Conector a la tabla RCM
     */
    private JpaGenericController<Rcm> jpaRcm;

    /**
     * Conector a la tabla capturaFirmaHuellaDigital
     */
    private JpaGenericController<Capturafirmahuelladigital> jpaCapturafirmahuelladigital;

    //registros para formar
    /**
     * Lista de registros disponibles para firmar
     */
    private List<RcXDataModel> listaRcx;

    /**
     * Registros seleccionados para firmar
     */
    private List<RcXDataModel> rcxSeleccionados;

    /**
     * Registro actual del proceso
     */
    private RcXDataModel rcxActual;

    //Nombre dinamico de llos Pdf
    /**
     * Numero aleatorio para la presentación de los PDF
     */
    private final Random rnd = new Random();

    /**
     * Generador de PDF en pantalla
     */
    private String pdfDinamico;
    private String pdfDinamicoActa;
    /**
     * Nombre del pdf creado en la vista previa del libro de varios.
     */
    private String pdfDinamicoLibroVarios;

    /**
     * Nombre de la imagen del documento antecedente
     */
    private String imagenAntecedentes;

    //Información del libro de varios
    /**
     * Información del libro de varios
     */
    LibroVarios libroVarios;

    /**
     * Ver documeto antecedente
     */
    private Boolean verAntecedente = false;
    /**
     * Información del hijo legítimo
     */
    List<HijoLegitimo> listaHijoLegitimo;

    @ManagedProperty(value = "#{jasperBean}")
    private JasperBean jasperBean;

    @ManagedProperty(value = "#{serialRcxDigitalBean}")
    protected SerialRcxDigitalBean serialRcxDigitalBean;

    @ManagedProperty("#{ctrlAsociarAntecedenteRcx}")
    private CtrlAsociarAntecedenteRcx antecedenteRcxService;

    /**
     * Aceptar contenido delregistro
     */
    private String aceptarContenido = "1";

    /**
     * observaciones cuando el regisro es anulado
     */
    private String observacionFirmaDigital;

    /**
     * Objeto de firma del funcionario que autoriza
     */
    private Firmahuelladigital firmaFuncionario;

    private String descDocAntecedente;

    /**
     * Usuario del certificado digital
     */
    private String usuarioCert;

    /**
     * Clave del certificado digital
     */
    private String claveCert;

    /**
     * Lista de certificados disponibles para el usuario
     */
    private List<Certificado> listaCertificados;

    /**
     * Certificado seleccionado para firmar
     */
    private Certificado certificado;

    /**
     * Id de certificado seleccionado para firmar
     */
    private String idCert;

    /**
     * El perfil correspondiente al rol.
     */
    private String perfil;

    /**
     * Tipo de firma a aplicar. virtual o fisica
     */
    private String tipoFirma;
    
    /**
     * Variable que almacena instanciaci de ctrlAsignarNuip managedBean
     */
    private CtrlAsignarNUIP ctrlAsignarNUIP;
    
    /**
     * Listado de operadores de firma digital.
     */
    private List<SgrCatalogo> operadoresFirmaDigital;
    
    /**
     * Código del operador de firma digital.
     */
    private String operadorFirma;
    
    /**
     * Indica si se debe realizar una operacion de validación de certificado previo a la firma digital.
     */
    private boolean validarCertificadoFirmaDigital;
    
    /** Objeto para realizar proceso de firma digital. */
    private FirmaDigital firmaDigital;

    /**
     * Variable para anulacion de registros
     */
    private String presentarConfirmacion = "";
    
    /**
     * DAO para acceder a los datos de libro de varios
     */
    private ICodLibroVariosDao codLibroVariosDao = new CodLibroVariosDao();
    
    /**
     * Dao de libro de varios
     */
    JpaGenericController<LibroVarios> libroVariosCtrl = new JpaGenericController<LibroVarios>(LibroVarios.class);
    
    /**
     * Texto LIBRO DE VARIOS NOTA_LIBRO_DE_VARIOS = LIBRO DE VARIOS
     */
    private final static String NOTA_LIBRO_DE_VARIOS = PropertyGetter.getConfigProperty("NOTA_LIBRO_DE_VARIOS");
    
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
    
    CodLibroVarios response;
    
    LibroVarios libroVariosResult = null;
    
    /**
     * Número de folio de libro de varios
     */
    private Integer numLibro;
    
    /**
     * Número de tomo de libro de varios
     */
    private Long numTomo;
    
    /**
     * Atributo para guardar una copia
     * de las notas de RCN antes de procesar
     * notas de libro de varios.
     */
    private String copiaNotasRcn;
    
    /**
     * Atributo para guardar una copia
     * de las notas de RCM antes de procesar
     * notas de libro de varios.
     */
    private String copiaNotasRcm;
    
    /**
     * Atributo para guardar una copia
     * de las notas de RCD antes de procesar
     * notas de libro de varios.
     */
    private String copiaNotasRcd;
    
    /**
     * bandera para indicar que el RCX 
     * tiene libro de varios
     */
    private boolean tieneLibroDeVarios = false;
    
    /**
     * HU-75: Instancia de la clase SerialRcxDigitalBean para revertir el serial
     */
    SerialRcxDigitalBean deshacerSerial = new SerialRcxDigitalBean(); 

    /**

     * Obtiene el segmento de los mensajes que se deben a la presencia de rangos seriales
     * @param msg Mensaje serial con parÃ¡metros
     * @param serialesSirc Listado de rangos en seriales SIRC
     * @return Cadena con rangos de seriales en caso de que existan
     */
    private String getMensajeSeriales(String msg, Map<String, Map<BigInteger, BigInteger>> serialesSirc) {
        final StringBuilder serialesString = new StringBuilder();
        serialesString.append("<b>");
        
        serialesSirc
                .values()
                .stream()
                .flatMap(new Function<Map<BigInteger, BigInteger>, Stream<? extends Entry<BigInteger, BigInteger>>>() {
                    @Override
                    public Stream<? extends Entry<BigInteger, BigInteger>> apply(Map<BigInteger, BigInteger> tipoRegistro) {
                        return tipoRegistro.entrySet().stream();
                    }
                })
                .sorted(this.rangosSorter())
                .forEach(this.rangosConsumer(serialesString));


        //Cierra la negrita
        serialesString.append("</b>");

        //Configura el prefijo del mensaje
        if(this.prefijoPluralSerial(serialesSirc)){

            msg = msg.replace("@prefijoSerial", PropertyGetter.getLanguegeProperty("firdig.label.validacionSirc.serial.plural"));

        }else{
            msg = msg.replace("@prefijoSerial", PropertyGetter.getLanguegeProperty("firdig.label.validacionSirc.serial.singular"));
        }

        String rangoSeriales = this.getRangoSinUltimaComa(serialesString.toString());
        return msg.replace("@rangoSeriales", rangoSeriales);
    }

    /**
     * Obtiene el segmento de mensaje correspondiente a rangos NUIP usados en SIRC
     * @param msg mensaje de NUIP con parÃ¡metros
     * @param nuipsSirc Listado de nuip usado para crear los rangos
     * @return Cadena de mensaje con rangos NUIP
     */
    private String getMensajeNuips(String msg, Map<BigInteger, BigInteger> nuipsSirc) {
        final StringBuilder nuipsString = new StringBuilder();

        //Inicio negrita
        nuipsString.append("<b>");
        nuipsSirc.entrySet()
                .stream()
                .sorted(this.rangosSorter())
                .forEach(this.rangosConsumer(nuipsString));

        nuipsString.append("</b>");

        //Configura el prefijo del mensaje
        if(this.prefijoPluralNuip(nuipsSirc)){

            msg = msg.replace("@prefijoNuip",PropertyGetter.getLanguegeProperty("firdig.label.validacionSirc.nuip.plural"));

        }else{
            msg = msg.replace("@prefijoNuip", PropertyGetter.getLanguegeProperty("firdig.label.validacionSirc.nuip.singular"));
        }

        String rangoNuips = this.getRangoSinUltimaComa(nuipsString.toString());
        return msg.replace("@rangoNuips", rangoNuips);
    }

    /**
     * Verifica si el objeto rangosAValidar puede ser usado para la impresiÃ³n de mensaje final en la
     * firma digital del certificado
     * @param <keyType>
     * Tipo de datos para el value del objeto Map rangosAValidar
     * @param <valueType>
     * Tipo de dato para el key del objeto Map rangosAValidar
     * @param rangosAValidar
     * Objeto que contiene rangos a validad
     * @return Verdadero si el objeto rangosAValidar tiene rangos validos
     */
    private <keyType, valueType> boolean imprimirValidacionSirc(Map<keyType, valueType> rangosAValidar) {
        Boolean result = false;
        if(rangosAValidar != null){
            result = !rangosAValidar.values().isEmpty();
        }

        return result;
    }

    /**
     * Verfica si el mensaje de rangos debe ser singular o plural
     * @param serialesSirc
     * Rangos de serialesSirc
     * @return Verdadero si se debe imprimir un rango plural
     */
    private boolean prefijoPluralSerial(Map<String, Map<BigInteger, BigInteger>> serialesSirc) {
        Boolean response = false;
        final List<BigInteger[]> rangosRcx = new ArrayList<>();
        serialesSirc.values().stream().forEach(new Consumer<Map<BigInteger, BigInteger>>(){
            @Override
            public void accept(Map<BigInteger, BigInteger> rango){
                rango.forEach(new BiConsumer<BigInteger, BigInteger>(){
                    @Override
                    public void accept(BigInteger key, BigInteger value){
                        rangosRcx.add(new BigInteger[]{key, value});
                    }
                });
            }
        });

        if(rangosRcx.size() > 1){
            response = true;
        }else{
            response = rangosRcx.stream().anyMatch(new Predicate<BigInteger[]>(){
                @Override
                public boolean test(BigInteger[] rango){
                    return rango[1].compareTo(rango[0]) != 0;
                }
            });
        }
        return response;
        
    }

    /**
     * Verfica si el mensaje de rangos debe ser singular o plural
     * @param nuipsSirc
     * Rangos de NUIP sirc
     * @return Verdadero si se debe imprimir un rango plural
     */
    private boolean prefijoPluralNuip(Map<BigInteger, BigInteger> nuipsSirc) {
        final List<BigInteger[]> listaNuip = new ArrayList<>();
        
        nuipsSirc.forEach(new BiConsumer<BigInteger, BigInteger>(){
            @Override
            public void accept(BigInteger key, BigInteger value){
                listaNuip.add(new BigInteger[]{key, value});
            }
        });
        
        if(nuipsSirc.size() > 1){
            return true;
        }else{
            return listaNuip.stream().anyMatch(new Predicate<BigInteger[]>(){
                @Override
                public boolean test(BigInteger[] rango){
                    return rango[0].compareTo(rango[1]) != 0;
                }
            });
        }
    }

    /**
     * Valida si el mensaje debe ser plural o singular
     * @param serialesSirc rango de seriales en SIRC
     * @param nuipsSirc rango de NUIP en SIRC
     * @return verdadero si el mensaje debe ser plural
     */
    private Boolean validacionMensajeRangosFinalPlural(Map<String, Map<BigInteger, BigInteger>> serialesSirc, Map<BigInteger, BigInteger> nuipsSirc) {
        Boolean response = false;
        
        //Comparador
        Predicate<Entry<BigInteger, BigInteger>> comparador = new Predicate<Entry<BigInteger, BigInteger>>(){
            @Override
            public boolean test(Entry<BigInteger, BigInteger> rango) {
                return rango.getKey() != rango.getValue();
            }
        };

        //Listado de rangos de seriales
        List<Entry<BigInteger, BigInteger>> rangosSeriales = serialesSirc.values().stream().flatMap(new Function<Map<BigInteger, BigInteger>, Stream<Entry<BigInteger,BigInteger>>>(){
            @Override
            public Stream<Entry<BigInteger, BigInteger>> apply(Map<BigInteger, BigInteger> rcx) {
                return rcx.entrySet().stream();
            }
        }).collect(Collectors.<Entry<BigInteger, BigInteger>>toList());

        //Si seriales tiene mas de un rango
        if(!rangosSeriales.isEmpty() &&!nuipsSirc.isEmpty()){
            response = true;
        }else if(rangosSeriales.size() > 1){
            response = true;
        }else if(nuipsSirc.size() > 1){
            response = true;
        }
        
        if(!response){
            response = rangosSeriales.stream().anyMatch(comparador);
        }
        
        if(!response){
            response = nuipsSirc.entrySet().stream().anyMatch(comparador);
        }
        
        return response;

    }

    private String getRangoSinUltimaComa(String seriales) {
        StringBuilder sb = new StringBuilder();
        Integer indexUltimaComa = seriales.lastIndexOf(",");
        return sb
                .append(seriales.substring(0, indexUltimaComa))
                .append(seriales.substring(indexUltimaComa + 1,seriales.length())).toString();
    }

    public String getMensajeValidacionSirc(Map<String, Map<BigInteger, BigInteger>> serialesSirc, Map<BigInteger, BigInteger> nuipsSirc) {
        String msg = "";
        
        Boolean imprimirValidacionSerial = this.imprimirValidacionSirc(serialesSirc);
        Boolean imprimirValidacionNuip = this.imprimirValidacionSirc(nuipsSirc);

        //valida si se imprime el mensaje de validación
        if(imprimirValidacionSerial || imprimirValidacionNuip){
            
            msg = PropertyGetter.getLanguegeProperty("firdig.label.validacionSirc");
            
            //Configura el conector lógico de los mensajes
            if(imprimirValidacionSerial && imprimirValidacionNuip){
                msg = msg.replace("@conjuncion", "y");
            }else{
                msg = msg.replace("@conjuncion", "");
            }

            //Configura el mensaje con seriales en caso de ser requerido
            if(imprimirValidacionSerial){
                msg = this.getMensajeSeriales(msg, serialesSirc);
            } else{
                msg = msg.replace("@prefijoSerial", "").replace("@rangoSeriales", "");
            }

            //Configura el mensaje con nuip en caso de ser requerido
            if(imprimirValidacionNuip){
                msg = this.getMensajeNuips(msg, nuipsSirc);
            }else{
                msg = msg.replace("@prefijoNuip", "").replace("@rangoNuips", "");
            }
            
            if(this.validacionMensajeRangosFinalPlural(serialesSirc, nuipsSirc)){
                msg = msg.replace("@sufijoRangos", 
                        PropertyGetter.getLanguegeProperty("firdig.label.validacionSirc.rangos.plural"));
            }else{
                //En caso de no haber definido el @sufijoRangos lo asigna como singular
                msg = msg.replace("@sufijoRangos", 
                        PropertyGetter.getLanguegeProperty("firdig.label.validacionSirc.rangos.singular"));
            }
        }
        
        return msg;
    }

    public Object[] getAdicionMensajeError(Map<String, Map<BigInteger, BigInteger>> listaRangosSerialesSirc, Map<BigInteger, BigInteger> listaRangosNuipEnSirc) {
        String msg = this.getMensajeValidacionSirc(listaRangosSerialesSirc, listaRangosNuipEnSirc)
                .replace("<b>", "")
                .replace("</b>", "")
                .replace("&#9135;", "-")
                .replaceAll("\\s\\s+", " ");
        Object[] response = {msg};
        return response;
    }

    private CharSequence getMensajeValidacionSircPluralSingular(String mensaje) {
        String msg;
        String[] listadoRegistros = mensaje.split("<br></br>");
        if(listadoRegistros.length > 1){ 
            msg = PropertyGetter.getLanguegeProperty("firdig.label.validacionSirc.plural");
        }else{
            msg = PropertyGetter.getLanguegeProperty("firdig.label.validacionSirc.singular");
        }

        return msg;
    }

    /**
     * Método usado para ordenar la lista de rangos
     * @return objeto de tipo Comparator
     */
    private Comparator<Entry<BigInteger, BigInteger>> rangosSorter() {
        return new Comparator<Entry<BigInteger, BigInteger>>() {
            @Override
            public int compare(Entry<BigInteger, BigInteger> valorInicial, Entry<BigInteger, BigInteger> valorFinal) {
                return valorInicial.getKey().compareTo(valorFinal.getKey());
            }
        };
    }

    /**
     * Método para recorrer los registros de rangos y construir el texto de rangos usados en SIRC
     * @param serialesString 
     * variable stringBuilber usada para la construcción del mensaje
     * @return objeto tipo consumer que recorre los datos de rangos
     */
    private Consumer<Entry<BigInteger, BigInteger>> rangosConsumer(final StringBuilder stringBuilder) {
        return new Consumer<Entry<BigInteger, BigInteger>>() {
            @Override
            public void accept(Entry<BigInteger, BigInteger> rango) {
                BigInteger rangoInicio = rango.getKey();
                BigInteger rangoFinal = rango.getValue();
                if(rangoInicio.compareTo(rangoFinal) == 0){
                    stringBuilder.append(rangoInicio).append(", ");
                }else{
                    stringBuilder.append(rangoInicio).append(" a ").append(rangoFinal).append(", ");
                }
            }
        };
    }

    /**
     * Clase que administra los datos técnicos cuando no es posible capturar una
     * imagen asociada al registro civil
     *
     * @author Leonardo Herrera Rojas - 06-07-2016
     *
     */
    public class DatosTecnicos implements Serializable {

        /**
         * Tipo de registro
         */
        private String tipoRcx;

        /**
         * ID del registro
         */
        private Integer idRcx;

        /**
         * Tipo de implicado
         */
        private String implicado;

        /**
         * Tipo de imagen
         */
        private String imagen;

        /**
         * Descripción de la dificultad técnica
         */
        private String dificultad;

        /**
         * Constructor de la clase
         */
        public DatosTecnicos() {
        }

        /**
         * Tipo de regisro civil
         *
         * @return
         */
        public String getTipoRcx() {
            return tipoRcx;
        }

        /**
         * Tipo de registro civil
         *
         * @param tipoRcx
         */
        public void setTipoRcx(String tipoRcx) {
            this.tipoRcx = tipoRcx;
        }

        /**
         * ID del registro
         *
         * @return
         */
        public Integer getIdRcx() {
            return idRcx;
        }

        /**
         * ID del registro
         *
         * @param idRcx
         */
        public void setIdRcx(Integer idRcx) {
            this.idRcx = idRcx;
        }

        /**
         * Tipo implicado
         *
         * @return
         */
        public String getImplicado() {
            return implicado;
        }

        /**
         * Tipo implicado
         *
         * @param implicado
         */
        public void setImplicado(String implicado) {
            this.implicado = implicado;
        }

        /**
         * Tipo de imagen
         *
         * @return
         */
        public String getImagen() {
            return imagen;
        }

        /**
         * Tipo de imagen
         *
         * @param imagen
         */
        public void setImagen(String imagen) {
            this.imagen = imagen;
        }

        /**
         * Descripción de la dificultad de captura
         *
         * @return
         */
        public String getDificultad() {
            return dificultad;
        }

        /**
         * Descripción de la dificultad de captura
         *
         * @param dificultad
         */
        public void setDificultad(String dificultad) {
            this.dificultad = dificultad;
        }

    }

    private List<DatosTecnicos> listaDatosTecnicos;

    /**
     * Lista de datos técnicos asociados a la firma del registro
     *
     * @return
     */
    public List<DatosTecnicos> getListaDatosTecnicos() {
        return listaDatosTecnicos;
    }

    /**
     * Lista de datos técnicos asociados a la firma del registro
     *
     * @param listaDatosTecnicos
     */
    public void setListaDatosTecnicos(List<DatosTecnicos> listaDatosTecnicos) {
        this.listaDatosTecnicos = listaDatosTecnicos;
    }

    /**
     * PostConstructor del Controlador en el cual se inicializan los atributos
     * necesarios para que el controlador funcione correctamente.
     *
     * <p>
     * Modificacion</p>
     *
     * <ul>
     * <li>Ahora la Informacion del usuario se obtiene desde la sesion</li>
     * <li>Ahora se valida el perfil asociado al rol y no el grupo</li>
     * </ul>
     *
     * <p>
     * Jose Polo - 24/10/2018</p>
     *
     * Leonardo Herrera Rojas - 06-07-2016
     */
    @PostConstruct
    public void init() {

        jpaRcn = new JpaGenericController<>(Rcn.class);
        jpaRcd = new JpaGenericController<>(Rcd.class);
        jpaRcm = new JpaGenericController<>(Rcm.class);
        jpaCapturafirmahuelladigital = new JpaGenericController<>(Capturafirmahuelladigital.class);

        //Obtener información del usuario
        usuario = (SgrUsuario) super.getFromSession("usuario");
        oficina = usuario.getIdOficina();

        //Vaidar existencia de rangos
        if (!validarRangos()) {
            return;
        }

        perfil = super.getPerfil(usuario);
        //determinar si el tipo de usuario puede inicar el proceso de firma digital
        habilitarFirma = perfil.equals(TIPO_PERFIL_FIRMA_DIGITAL);
        validarCertificadoFirmaDigital = false;
        
        firmaDigital = new FirmaDigital(usuario.getLogin(), oficina.getDescripcion(), "Firma digital registro civil");

        presentarRegistros();
        
        JpaGenericController<SgrCatalogo> daoCatalogo = new JpaGenericController<>(SgrCatalogo.class);
        this.operadoresFirmaDigital = daoCatalogo.findEntities(
                "SgrCatalogo.findByCodigosPadre", 
                new String[] {"codigosPadre"}, 
                Arrays.asList(PropertyGetter.getConfigProperty("FIRMA_DIGITAL_OPERADORES"))
        );
        
        daoCatalogo = null;
    }

    /**
     * Cargar la lista de registros pendientes por firmar
     *
     * Leonardo Herrera Rojas - 23-07-2019
     *
     */
    private void presentarRegistros() {
        LOG.log(Level.INFO, "Firma digital - {0} - presentar registros inicio", usuario.getLogin());
        consultarRegistros();

        if (listaRcx.isEmpty()) {
            mensaje = getMessageFormat(MENSAJES_GLOBALES, "firdig.error.sinregistros");
            this.proceso = "VL-0";
            return;
        }

        //refrescar las observaciones de los registros presentados
        validarDatosInicio();
        LOG.log(Level.INFO, "Firma digital - {0} - presentar registros fin", usuario.getLogin());
        this.proceso = "VL-1";

    }

    /**
     * Validar la existencia de los rangos para serial y Nuip al inicio del
     * proceso
     *
     * @return Verdadero si la validación es corecta
     *
     * Leonardo Herrera Rojas - 06-07-2016
     */
    private boolean validarRangos() {
        //validar rango de nuip
        /*JpaGenericController<RangosNUIP> jpaRangosNUIP = new JpaGenericController<RangosNUIP>(RangosNUIP.class);
        List<RangosNUIP> listaRangoNuip = jpaRangosNUIP.findQuery("RangosNUIP.findByOficinaInEstadoRango", new String[]{"estadoRango", "codigoOficina"},
                Arrays.asList(PropertyGetter.getConfigProperty("ASIGNAR_ESTADO_DISPONIBLE"), PropertyGetter.getConfigProperty("ASIGNAR_ESTADO_EN_USO")), oficina.getCodOficina());

        if (listaRangoNuip.isEmpty()) {
            mensaje = getMessageFormat(MENSAJES_GLOBALES, "firdig.error.rangonuip");
            this.proceso = "VL-0";
            return false;
        }

        //validar rangos de seriales 
        JpaGenericController<Serialrcxdigital> jpaSerialrcxdigital = new JpaGenericController<Serialrcxdigital>(Serialrcxdigital.class);
        List<Serialrcxdigital> listaRangoSerial = jpaSerialrcxdigital.findQuery("Serialrcxdigital.findByInEstadoRangoTipoRegistroOficina", new String[]{"estadoRango", "tipoRegistro", "codOficina"},
                Arrays.asList(PropertyGetter.getConfigProperty("ASIGNAR_ESTADO_DISPONIBLE"), PropertyGetter.getConfigProperty("ASIGNAR_ESTADO_EN_USO")), TIPO_REGISTRO_DEFUNCION, oficina.getCodOficina());
        if (listaRangoSerial.isEmpty()) {
            mensaje = getMessageFormat(MENSAJES_GLOBALES, "firdig.error.rangoserialrcd");
            this.proceso = "VL-0";
            return false;
        }
        
        listaRangoSerial = jpaSerialrcxdigital.findQuery("Serialrcxdigital.findByInEstadoRangoTipoRegistroOficina", new String[]{"estadoRango", "tipoRegistro", "codOficina"},
                Arrays.asList(PropertyGetter.getConfigProperty("ASIGNAR_ESTADO_DISPONIBLE"), PropertyGetter.getConfigProperty("ASIGNAR_ESTADO_EN_USO")), TIPO_REGISTRO_MATRIMONIO, oficina.getCodOficina());
        if (listaRangoSerial.isEmpty()) {
            mensaje = getMessageFormat(MENSAJES_GLOBALES, "firdig.error.rangoserialrcm");
            this.proceso = "VL-0";
            return false;
        }

        listaRangoSerial = jpaSerialrcxdigital.findQuery("Serialrcxdigital.findByInEstadoRangoTipoRegistroOficina", new String[]{"estadoRango", "tipoRegistro", "codOficina"},
                Arrays.asList(PropertyGetter.getConfigProperty("ASIGNAR_ESTADO_DISPONIBLE"), PropertyGetter.getConfigProperty("ASIGNAR_ESTADO_EN_USO")), TIPO_REGISTRO_NACIMIENTO, oficina.getCodOficina());
        if (listaRangoSerial.isEmpty()) {
            mensaje = getMessageFormat(MENSAJES_GLOBALES, "firdig.error.rangoserialrcn");
            this.proceso = "VL-0";
            return false;
        }
         */

        //validar rango para identificación de imagenes 
        JpaGenericController<RangoImagen> jpaRangoImagen = new JpaGenericController<>(RangoImagen.class);
        List<RangoImagen> listaRangoImagen = jpaRangoImagen.findQuery("RangoImagen.findByInEstadoRango", new String[]{"estadoRango"},
                Arrays.asList(PropertyGetter.getConfigProperty("ASIGNAR_ESTADO_DISPONIBLE"), PropertyGetter.getConfigProperty("ASIGNAR_ESTADO_EN_USO")));
        if (listaRangoImagen.isEmpty()) {
            mensaje = getMessageFormat(MENSAJES_GLOBALES, "firdig.error.rangoimagen");
            this.proceso = "VL-0";
            return false;
        }

        return true;
    }

    /**
     * Consultar los registros disponibles para firmar Leonardo Herrera Rojas -
     * 06-07-2016
     *
     * Modificado: que se presenten únicamente los registros en estado borrador
     * impreso y pendiente firma
     *
     * Leonardo Herrera Rojas Leonardo Herrera Rojas - 06-10-2018
     */
    public void consultarRegistros() {
        listaRcx = new ArrayList<>();
        rcxSeleccionados = new ArrayList<>();

        List<Rcd> listaRcd = jpaRcd.findQuery("Rcd.findByInOficinaAuEstado", new String[]{"oficina", "oficinaAu", "estados"},
                oficina, oficina.getCodOficina(), Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO"),
                PropertyGetter.getConfigProperty("ESTADO_PENDIENTE_FIRMA")));

        if (listaRcd != null) {
            for (Rcd rcd : listaRcd) {
                RcXDataModel rcx = new RcXDataModel(rcd);
                listaRcx.add(rcx);
            }
        }

        List<Rcm> listaRcm = jpaRcm.findQuery("Rcm.findByInOficinaAuEstado", new String[]{"oficina", "oficinaAu", "estados"},
                oficina, oficina.getCodOficina(), Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO"),
                PropertyGetter.getConfigProperty("ESTADO_PENDIENTE_FIRMA")));

        if (listaRcm != null) {
            for (Rcm rcm : listaRcm) {
                RcXDataModel rcx = new RcXDataModel(rcm);
                listaRcx.add(rcx);
            }
        }

        List<Rcn> listaRcn = jpaRcn.findQuery("Rcn.findByInOficinaAuEstado", new String[]{"oficina", "oficinaAu", "estados"},
                oficina, oficina.getCodOficina(), Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO"),
                PropertyGetter.getConfigProperty("ESTADO_PENDIENTE_FIRMA")));

        if (listaRcn != null) {
            for (Rcn rcn : listaRcn) {
                RcXDataModel rcx = new RcXDataModel(rcn);
                listaRcx.add(rcx);
            }
        }
    }

    /**
     * Permite consultar en pantalla el contenido del Registro Civil a firmar
     *
     * Leonardo Herrera Rojas - 06-07-2016
     *
     * @param rcx
     * 
     * <p>
     * Modificación</p>
     * <p>
     * HU-91 se retira la nota de corrección de sexo para la visualización del registro 
     * cuando el registro sea RCN</p>
     * <p>
     * Autor: David Santana - 28/11/2023.</p>
     */
    public void presentarRegistro(RcXDataModel rcx) {
        rcxActual = rcx;
        presentarActa = false;
        verAntecedente = false;

        Rcd rcd;
        Rcm rcm;
        Rcn rcn;

        InputStream imagenFirmaFuncionario = null;

        InputStream imagenFirmaDenunciante = null;
        InputStream imagenFirmaTestigo1 = null;
        InputStream imagenFirmaTestigo2 = null;
        InputStream imagenFirmaPadre = null;
        InputStream imagenPlantarInscrito = null;
        InputStream imagenHuellaDerechaInscrito = null;
        InputStream imagenHuellaizquierdaInscrito = null;
        InputStream imagenHuellaRuego = null;
        String dificultadHuellaDer = "";
        String dificultadHuellaIzq = "";
        String dificultadPlantar = "";
        listaDatosTecnicos = new ArrayList<>();

        if (rcx.getTipoRegistro().equals(TIPO_REGISTRO_DEFUNCION)) {
            rcd = rcx.getRcd();
            
            //Validar si el registro aun se encuentra en estdo disponible para firma
            rcd = jpaRcd.find(rcd.getIdRCD());
            if (!rcd.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO"))
                    && !rcd.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_PENDIENTE_FIRMA")) ) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "firdig.error.confir", FacesMessage.SEVERITY_ERROR);
                consultarRegistros();
                return;
            }
            
            List<Notas> notas = NotaParser.stringToNotas(rcd.getNotas());
            Map parametros = new HashMap();
            parametros.put("idRCD", rcd.getIdRCD());
            String cadenaNotas = obtenerParametroNotasJasper(notas) + "\n" + obtenerInfoFirmaRuego(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD());
            cadenaNotas = cadenaNotas.replace(";;", "; ");
            if(!(cadenaNotas.contains(TEXTO_DESCR_TOMO_LIBRO_VARIOS) && cadenaNotas.contains(NOTA_LIBRO_VARIOS))){
                consultarConsecutivoLibroDeVarios(rcd.getIdRCD(), rcd.getCodOficinaRCD());
                cadenaNotas = cadenaNotas.replace(NOTA_LIBRO_DE_VARIOS+":;", NOTA_LIBRO_DE_VARIOS+": "+ TEXTO_DESCR_TOMO_LIBRO_VARIOS+": "+ numTomo + "; "+NOTA_LIBRO_VARIOS+ ": " + numLibro + "; ");
            }
            parametros.put("NOTAS_STRING", cadenaNotas);
            imagenFirmaFuncionario = obtenerFirmaFuncionario();
            parametros.put("FIRMA_FUNCIONARIO_AUTORIZA", imagenFirmaFuncionario);
            if (rcd.getTipoDeclarante().toString().equals("N")) {
                imagenFirmaDenunciante = obtenerImagenImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadDenunciante().getClaseDoc(), rcd.getNumDocIdentidadDenunciante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                if (imagenFirmaDenunciante == null) {
                    imagenFirmaDenunciante = obtenerImagenFirmaRuego(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), TIPO_IMAGEN_FIRMA);
                }
            }
            parametros.put("FIRMA_DENUNCIANTE", imagenFirmaDenunciante);
            if (!rcd.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                imagenFirmaTestigo1 = obtenerImagenImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadTestigo1().getClaseDoc(), rcd.getNumDocIdentidadTestigo1(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO1, false);
            }
            parametros.put("FIRMA_TESTIGO1", imagenFirmaTestigo1);
            if (!rcd.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                imagenFirmaTestigo2 = obtenerImagenImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadTestigo2().getClaseDoc(), rcd.getNumDocIdentidadTestigo2(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO2, false);
                if (imagenFirmaTestigo2 == null) {
                    imagenFirmaTestigo2 = obtenerImagenFirmaRuego(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), TIPO_IMAGEN_FIRMA);
                }
            }
            parametros.put("FIRMA_TESTIGO2", imagenFirmaTestigo2);

            imagenHuellaRuego = obtenerImagenFirmaRuego(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), TIPO_IMAGEN_HUELLA);
            parametros.put("HUELLA_RUEGO", imagenHuellaRuego);

            List<TableNotasBean> tableNotas;
            TableNotasBean tableNotasBean;
            JRBeanCollectionDataSource itemsJRBean;

            //Se establece la posicion de la firma en el pdf de acuerdo a la presencia de Firmante a Ruego
            if (existeNotas(cadenaNotas)) {
                imagenFirmaFuncionario = obtenerFirmaFuncionario();
                tableNotasBean = new TableNotasBean();
                tableNotas = new ArrayList<>();
                tableNotasBean.setName(cadenaNotas);

                parametros.remove("ItemDataSource");
                parametros.remove("FIRMA_FUNCIONARIO_AUTORIZA_FN");
                parametros.remove("FIRMA_FUNCIONARIO_AUTORIZA_LN");
                parametros.remove("TABLENOTAS_AUX");

                //Con Firmante a Ruego
                if (imagenHuellaRuego != null) {
                    if (isEnabledSpace(cadenaNotas.length(), 1, TIPO_REGISTRO_NACIMIENTO, Boolean.TRUE)) {
                        tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                    } else if (isEnabledSpace(cadenaNotas.length(), 3, TIPO_REGISTRO_NACIMIENTO, Boolean.TRUE)) {
                        tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                        parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                    } else {
                        parametros.put("FIRMA_FUNCIONARIO_AUTORIZA_FN", imagenFirmaFuncionario);
                        parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                    }
                    //Sin Firmante a Ruego
                } else if (isEnabledSpace(cadenaNotas.length(), 1, TIPO_REGISTRO_NACIMIENTO, Boolean.FALSE)) {
                    tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                } else if (isEnabledSpace(cadenaNotas.length(), 3, TIPO_REGISTRO_NACIMIENTO, Boolean.FALSE)) {
                    tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                    parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                } else {
                    parametros.put("FIRMA_FUNCIONARIO_AUTORIZA_LN", imagenFirmaFuncionario);
                    parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                }

                tableNotas.add(tableNotasBean);
                itemsJRBean = new JRBeanCollectionDataSource(tableNotas);
                parametros.put("ItemDataSource", itemsJRBean);
            }

            pdfDinamico = "RCD" + rnd.nextInt() + ".pdf";
            //Generar el PDF
            jasperBean.generarPDFParaVisualizar(parametros, FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/FirmaCertificadoDigitalRCD.jasper"), pdfDinamico);
        }

        if (rcx.getTipoRegistro().equals(TIPO_REGISTRO_MATRIMONIO)) {
            rcm = rcx.getRcm();
            
            //Validar si el registro aun se encuentra en estdo disponible para firma
            rcm = jpaRcm.find(rcm.getIdRCM());
            if (!rcm.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO"))
                    && !rcm.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_PENDIENTE_FIRMA")) ) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "firdig.error.confir", FacesMessage.SEVERITY_ERROR);
                consultarRegistros();
                return;
            }
            
            List<Notas> notas = NotaParser.stringToNotas(rcm.getNotas());
            Map parametros = new HashMap();
            parametros.put("idRCM", rcm.getIdRCM());
            String cadenaNotas = obtenerParametroNotasJasper(notas) + "\n" + obtenerInfoFirmaRuego(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM());
            cadenaNotas = cadenaNotas.replace(";;", "; ");
            if(!(cadenaNotas.contains(TEXTO_DESCR_TOMO_LIBRO_VARIOS) && cadenaNotas.contains(NOTA_LIBRO_VARIOS))){
                consultarConsecutivoLibroDeVarios(rcm.getIdRCM(), rcm.getCodOficinaRCM());
                cadenaNotas = cadenaNotas.replace(NOTA_LIBRO_DE_VARIOS+":N;", NOTA_LIBRO_DE_VARIOS+": "+ TEXTO_DESCR_TOMO_LIBRO_VARIOS+": "+ numTomo + "; "+NOTA_LIBRO_VARIOS+ ": " + numLibro + "; ");
            }
            parametros.put("NOTAS_STRING", cadenaNotas);
            imagenFirmaFuncionario = obtenerFirmaFuncionario();
            parametros.put("FIRMA_FUNCIONARIO_AUTORIZA", imagenFirmaFuncionario);

            if (rcm.getTipoDeclarante().equals("N")) {
                imagenFirmaDenunciante = obtenerImagenImplicado(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), rcm.getClaseDocDeclarante().getClaseDoc(), rcm.getNumDocDeclarante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                if (imagenFirmaDenunciante == null) {
                    imagenFirmaDenunciante = obtenerImagenFirmaRuego(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), TIPO_IMAGEN_FIRMA);
                }
            }
            parametros.put("FIRMA_DENUNCIANTE", imagenFirmaDenunciante);

            imagenHuellaRuego = obtenerImagenFirmaRuego(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), TIPO_IMAGEN_HUELLA);
            parametros.put("HUELLA_RUEGO", imagenHuellaRuego);

            List<TableNotasBean> tableNotas;

            TableNotasBean tableNotasBean;
            JRBeanCollectionDataSource itemsJRBean;

            //Se establece la posicion de la firma en el pdf de acuerdo a la presencia de Firmante a Ruego
            if (existeNotas(cadenaNotas)) {
                imagenFirmaFuncionario = obtenerFirmaFuncionario();
                tableNotasBean = new TableNotasBean();
                tableNotas = new ArrayList<>();
                tableNotasBean.setName(cadenaNotas);

                parametros.remove("ItemDataSource");
                parametros.remove("FIRMA_FUNCIONARIO_AUTORIZA_FN");
                parametros.remove("FIRMA_FUNCIONARIO_AUTORIZA_LN");
                parametros.remove("TABLENOTAS_AUX");

                //Con Firmante a Ruego
                if (imagenHuellaRuego != null) {
                    if (isEnabledSpace(cadenaNotas.length(), 2, TIPO_REGISTRO_NACIMIENTO, Boolean.TRUE)) {
                        tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                    } else if (isEnabledSpace(cadenaNotas.length(), 4, TIPO_REGISTRO_NACIMIENTO, Boolean.TRUE)) {
                        tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                        parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                    } else {
                        parametros.put("FIRMA_FUNCIONARIO_AUTORIZA_FN", imagenFirmaFuncionario);
                        parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                    }
                    //Sin Firmante a Ruego
                } else if (isEnabledSpace(cadenaNotas.length(), 2, TIPO_REGISTRO_NACIMIENTO, Boolean.FALSE)) {
                    tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                } else if (isEnabledSpace(cadenaNotas.length(), 4, TIPO_REGISTRO_NACIMIENTO, Boolean.FALSE)) {
                    tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                    parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                } else {
                    parametros.put("FIRMA_FUNCIONARIO_AUTORIZA_LN", imagenFirmaFuncionario);
                    parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                }

                tableNotas.add(tableNotasBean);
                itemsJRBean = new JRBeanCollectionDataSource(tableNotas);
                parametros.put("ItemDataSource", itemsJRBean);
            }

            pdfDinamico = "RCM" + rnd.nextInt() + ".pdf";
            //Generar el PDF
            jasperBean.generarPDFParaVisualizar(parametros, FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/FirmaCertificadoDigitalRCM.jasper"), pdfDinamico);
        }

        if (rcx.getTipoRegistro().equals(TIPO_REGISTRO_NACIMIENTO)) {
            rcn = rcx.getRcn();
            
             //Validar si el registro aun se encuentra en estdo disponible para firma
            rcn = jpaRcn.find(rcn.getIdRCN());
            if (!rcn.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO"))
                    && !rcn.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_PENDIENTE_FIRMA")) ) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "firdig.error.confir", FacesMessage.SEVERITY_ERROR);
                consultarRegistros();
                return;
            }
            
            //Dterminar si debe presentar acta complementaria
            if (rcn.getTipoFiliacion() != null) {
                if (rcn.getTipoFiliacion().getCodTipoFiliacion().toString().equals(PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_NO_RECONOCIDO"))) {
                    presentarActa = true;
                }
            }

            Map parametros = new HashMap();
            List<Notas> notas = NotaParser.stringToNotas(rcn.getNotas());
            //HU-91 Inicio
            Iterator<Notas> iterator = notas.iterator();
                while (iterator.hasNext()) {
                    Notas n = iterator.next();
                    if (n.getCodNota().equals(Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_CORRECCION_SEXO")))) {
                        iterator.remove();
                    }
                }
            //HU-91 Fin
            parametros.put("idRCN", rcn.getIdRCN());
            String cadenaNotas = obtenerParametroNotasJasper(notas) + "\n" + obtenerInfoFirmaRuego(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN());
            cadenaNotas = cadenaNotas.replace(";;", "; ");
            if(!(cadenaNotas.contains(TEXTO_DESCR_TOMO_LIBRO_VARIOS) && cadenaNotas.contains(NOTA_LIBRO_VARIOS))){
                consultarConsecutivoLibroDeVarios(rcn.getIdRCN(), rcn.getCodOficina());
                cadenaNotas = cadenaNotas.replace(NOTA_LIBRO_DE_VARIOS+":;", NOTA_LIBRO_DE_VARIOS+": "+ TEXTO_DESCR_TOMO_LIBRO_VARIOS+": "+ numTomo + "; "+NOTA_LIBRO_VARIOS+ ": " + numLibro + "; ");
            }
            parametros.put("NOTAS_STRING", cadenaNotas);
            imagenFirmaFuncionario = obtenerFirmaFuncionario();
            parametros.put("FIRMA_RECONOCIMIENTO", imagenFirmaFuncionario);
            imagenFirmaFuncionario = obtenerFirmaFuncionario();
            parametros.put("FIRMA_FUNCIONARIO_AUTORIZA", imagenFirmaFuncionario);

            if (rcn.getTipoDeclarante().toString().equals("N")) {
                imagenFirmaDenunciante = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadDeclarante().getClaseDoc(), rcn.getNumDocIdentidadDeclarante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                if (imagenFirmaDenunciante == null) {
                    imagenFirmaDenunciante = obtenerImagenFirmaRuego(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), TIPO_IMAGEN_FIRMA);
                }
            }
            parametros.put("FIRMA_DECLARANTE", imagenFirmaDenunciante);
            if (!rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                imagenFirmaTestigo1 = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadTestigo1().getClaseDoc(), rcn.getNumDocIdentidadTestigo1(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO1, false);
                if (imagenFirmaTestigo1 == null) {
                    imagenFirmaTestigo1 = obtenerImagenFirmaRuego(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), TIPO_IMAGEN_FIRMA);
                }
            }
            parametros.put("FIRMA_TESTIGO1", imagenFirmaTestigo1);
            if (!rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                imagenFirmaTestigo2 = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadTestigo2().getClaseDoc(), rcn.getNumDocIdentidadTestigo2(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO2, false);
                if (imagenFirmaTestigo2 == null) {
                    imagenFirmaTestigo2 = obtenerImagenFirmaRuego(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), TIPO_IMAGEN_FIRMA);
                }
            }
            parametros.put("FIRMA_TESTIGO2", imagenFirmaTestigo2);

            imagenHuellaDerechaInscrito = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_INSCRITO, false);
            
            try{
                BufferedImage imagen = ImageIO.read(imagenHuellaDerechaInscrito); 
                BufferedImage imagenGirada = girarImagenALaIzquierda(imagen);
                InputStream imagenGiradaIS= convertirBufferedImageAInputStream(imagenGirada);
                parametros.put("HUELLA_INSCRITO_DER", imagenGiradaIS);
            }catch(Exception err){
                parametros.put("HUELLA_INSCRITO_DER", imagenHuellaDerechaInscrito);
            }
            
            imagenHuellaizquierdaInscrito = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_INSCRITO, true);
            try{
                BufferedImage imagen = ImageIO.read(imagenHuellaizquierdaInscrito); 
                BufferedImage imagenGirada = girarImagenALaIzquierda(imagen);
                InputStream imagenGiradaIS= convertirBufferedImageAInputStream(imagenGirada);
                parametros.put("HUELLA_INSCRITO_IZQ", imagenGiradaIS);
            }catch(Exception err){
                parametros.put("HUELLA_INSCRITO_IZQ", imagenHuellaizquierdaInscrito);
            }
            
            imagenPlantarInscrito = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_PLANTAR, IMPLICADO_EL_INSCRITO, false);
            parametros.put("PLANTAR_INSCRITO", imagenPlantarInscrito);

            imagenHuellaRuego = obtenerImagenFirmaRuego(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), TIPO_IMAGEN_HUELLA);
            parametros.put("HUELLA_RUEGO", imagenHuellaRuego);

            dificultadHuellaIzq = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_INSCRITO, true);
            if (dificultadHuellaIzq.isEmpty()) {
                parametros.put("DIF_HUELLA_IZQ", "");
            } else {
                parametros.put("DIF_HUELLA_IZQ", dificultadHuellaIzq);
            }

            dificultadHuellaDer = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_INSCRITO, false);
            if (dificultadHuellaDer.isEmpty()) {
                parametros.put("DIF_HUELLA_DER", "");
            } else {
                parametros.put("DIF_HUELLA_DER", dificultadHuellaDer);
            }

            dificultadPlantar = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_PLANTAR, IMPLICADO_EL_INSCRITO, false);
            if (dificultadPlantar.isEmpty()) {
                parametros.put("DIF_PLANTAR", "");
            } else {
                parametros.put("DIF_PLANTAR", dificultadPlantar);
            }

            if (rcn.getReconocimientoPaterno() != null) {
                if (rcn.getReconocimientoPaterno().toString().equals("1") || rcn.getReconocimientoPaterno().toString().equals(PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_RECONOCIDO"))) {
                    imagenFirmaPadre = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadPadre().getClaseDoc(), rcn.getNumeroDocIdentidadPadre(), TIPO_IMAGEN_FIRMA, IMPLICADO_EL_PADRE, false);
                    if (imagenFirmaPadre == null) {
                        imagenFirmaPadre = obtenerImagenFirmaRuego(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), TIPO_IMAGEN_FIRMA);
                    }
                }
            }
            parametros.put("FIRMA_PADRE", imagenFirmaPadre);

            List<TableNotasBean> tableNotas;

            TableNotasBean tableNotasBean;
            JRBeanCollectionDataSource itemsJRBean;

            //Se establece la posicion de la firma en el pdf de acuerdo a la presencia de Firmante a Ruego
            if (existeNotas(cadenaNotas)) {
                imagenFirmaFuncionario = obtenerFirmaFuncionario();
                tableNotasBean = new TableNotasBean();
                tableNotas = new ArrayList<>();
                tableNotasBean.setName(cadenaNotas);

                parametros.remove("ItemDataSource");
                parametros.remove("FIRMA_FUNCIONARIO_AUTORIZA_FN");
                parametros.remove("FIRMA_FUNCIONARIO_AUTORIZA_LN");
                parametros.remove("TABLENOTAS_AUX");

                //Con Firmante a Ruego
                if (imagenHuellaRuego != null) {
                    if (isEnabledSpace(cadenaNotas.length(), 5, TIPO_REGISTRO_NACIMIENTO, Boolean.TRUE)) {
                        tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                    } else if (isEnabledSpace(cadenaNotas.length(), 8, TIPO_REGISTRO_NACIMIENTO, Boolean.TRUE)) {
                        tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                        parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                    } else {
                        parametros.put("FIRMA_FUNCIONARIO_AUTORIZA_FN", imagenFirmaFuncionario);
                        parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                    }
                    //Sin Firmante a Ruego
                } else if (isEnabledSpace(cadenaNotas.length(), 5, TIPO_REGISTRO_NACIMIENTO, Boolean.FALSE)) {
                    tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                } else if (isEnabledSpace(cadenaNotas.length(), 8, TIPO_REGISTRO_NACIMIENTO, Boolean.FALSE)) {
                    tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                    parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                } else {
                    parametros.put("FIRMA_FUNCIONARIO_AUTORIZA_FN", imagenFirmaFuncionario);
                    parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                }

                tableNotas.add(tableNotasBean);
                itemsJRBean = new JRBeanCollectionDataSource(tableNotas);
                parametros.put("ItemDataSource", itemsJRBean);
            }

            pdfDinamico = "RCN" + rnd.nextInt() + ".pdf";
            //Generar el PDF
            jasperBean.generarPDFParaVisualizar(parametros, FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/FirmaCertificadoDigitalRCN2F.jasper"), pdfDinamico);
        }
        
        this.proceso = "VL-2";

    }
    
    /**
     * HU-47
	 * Consulta el consecutivo de folio y tomo que será previsializado
     *
     * Harold  Andrés Alzate Betancur - Nitolo - 02-01-2023
     */
    private void consultarConsecutivoLibroDeVarios(Integer idRcx, Oficina oficina){
        try {
            JpaGenericController<LibroVarios> jpaLibroVarios = new JpaGenericController<>(LibroVarios.class);
            List<LibroVarios> libroVars =  jpaLibroVarios.findQuery("LibroVarios.findByIdRcx", new String[] {"idRcx"}, idRcx);
            if(libroVars != null && !libroVars.isEmpty()){
                tieneLibroDeVarios = true;
                libroVariosResult = libroVars.iterator().next();
                LibroVariosService libroVService = new LibroVariosService();
                List<Parametro> parametros = libroVService.consultarParametroNroDeFolios();
                int NRO_FOLIOS_PARAM = Integer.parseInt(parametros.get(0).getValor());

                response = codLibroVariosDao.consultarConsecutivo(oficina);

                if (response != null) {
                    if(response.getNumLibro() + 1 <= NRO_FOLIOS_PARAM){
                        numLibro = response.getNumLibro() +1;
                        numTomo = response.getTomo();
                    } else {
                        numTomo = response.getTomo() + 1;
                        numLibro = 1;
                    }
                }
            } else {
                tieneLibroDeVarios = false;
            }
        } catch (Exception e) {
            Logger.getLogger(CtrlFirmaDigitalRcx.class.getName()).log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "firdig.error.consultTomoFolio", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * validar si el usuario se encuentra de acuerdo con el contenido del
     * registro civil
     *
     * Leonardo Herrera Rojas - 06-07-2016
     *
     * mODIFICADO: verificar que el registro cuente con la información necesaria
     * para proceder con la firma digital y actualizar estado del registro a PF
     * en caso de que el usuario apruebe el contenido.
     *
     * Leonardo Herrera Rojas - 12-10-2018
     */
    public void validarContenido() {
        try {
            if (aceptarContenido.equals("0")) {

                if (observacionFirmaDigital.isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "firdig.error.sinobser", FacesMessage.SEVERITY_ERROR);
                    return;
                }
                presentarConfirmacion = "ANU";

            } else {
                presentarConfirmacion = "APRO";
            }

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "firdig.error.guardarestado", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * permite la anulación del registro de para el cual el usuario no aprueba
     * el contenido
     *
     * Leonardo Herrera Rojas - 12-10-2018
     */
    public void anular() {
        try {
            LOG.log(Level.INFO, "Firma digital - {0} - anular registro inicio", usuario.getLogin());
            //Borrar el registro de los seleccionados
            Iterator<RcXDataModel> recorrer = rcxSeleccionados.iterator();
            while (recorrer.hasNext()) {
                RcXDataModel elemento = recorrer.next();
                if (elemento.getId().intValue() == rcxActual.getId().intValue() && elemento.getTipoRegistro().equals(rcxActual.getTipoRegistro())) {
                    recorrer.remove();
                }
            }
            
            AuditoriaCtrl auditoriaCtrl = new AuditoriaCtrl();
            String valorAnterior = null;
            long idTabla = 0;
            long idColumna = 0;
            long idRCx = 0;
            //asignar observacion, grabar cambios y deshabilitar
            for (int i = 0; i < listaRcx.size(); i++) {
                RcXDataModel elemento = listaRcx.get(i);
                if (elemento.getId().intValue() == rcxActual.getId().intValue() && elemento.getTipoRegistro().equals(rcxActual.getTipoRegistro())) {
                    if (elemento.getTipoRegistro().equals(TIPO_REGISTRO_DEFUNCION)) {
                        Rcd rcd = elemento.getRcd();
                        
                        idTabla = ID_TABLA_RCD;
                        idColumna = ID_COLUMNA_ESTADO_RCD;
                        valorAnterior = rcd.getEstadoProceso().getCodEstados();
                        idRCx = rcd.getIdRCD();
                        
                        rcd.setObservacionFirmaDigital(observacionFirmaDigital);
                        rcd.setFechaHoraObservacion(new Date());
                        rcd.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_INVALIDO")));
                        rcd.setFechaActualizacion(new Date());
                        rcd.setUsuarioActualizacion(usuario.getLogin());
                        rcd.setFechaAnulacion(new Date());
                        rcd.setUsuarioAnulacion(usuario.getLogin());
                        jpaRcd.update(rcd, new String[]{"estadoProceso", "fechaActualizacion", "usuarioActualizacion", "fechaAnulacion", "usuarioAnulacion", "observacionFirmaDigital", "fechaHoraObservacion"},
                            rcd.getEstadoProceso(), rcd.getFechaActualizacion(), rcd.getUsuarioActualizacion(), rcd.getFechaAnulacion(), rcd.getUsuarioAnulacion(), rcd.getObservacionFirmaDigital(), rcd.getFechaHoraObservacion());
                    }
                    if (elemento.getTipoRegistro().equals(TIPO_REGISTRO_MATRIMONIO)) {
                        Rcm rcm = elemento.getRcm();
                        
                        idTabla = ID_TABLA_RCM;
                        idColumna = ID_COLUMNA_ESTADO_RCD;
                        valorAnterior = rcm.getEstadoProceso().getCodEstados();
                        idRCx = rcm.getIdRCM();
                        
                        rcm.setObservacionFirmaDigital(observacionFirmaDigital);
                        rcm.setFechaHoraObservacion(new Date());
                        rcm.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_INVALIDO")));
                        rcm.setFechaActualizacion(new Date());
                        rcm.setUsuarioActualizacion(usuario.getLogin());
                        rcm.setFechaAnulacion(new Date());
                        rcm.setUsuarioAnulacion(usuario.getLogin());
                        jpaRcm.update(rcm, new String[]{"estadoProceso", "fechaActualizacion", "usuarioActualizacion", "fechaAnulacion", "usuarioAnulacion", "observacionFirmaDigital", "fechaHoraObservacion"},
                            rcm.getEstadoProceso(), rcm.getFechaActualizacion(), rcm.getUsuarioActualizacion(), rcm.getFechaAnulacion(), rcm.getUsuarioAnulacion(), rcm.getObservacionFirmaDigital(), rcm.getFechaHoraObservacion());
                    }
                    if (elemento.getTipoRegistro().equals(TIPO_REGISTRO_NACIMIENTO)) {
                        Rcn rcn = elemento.getRcn();
                        
                        idTabla = ID_TABLA_RCM;
                        idColumna = ID_COLUMNA_ESTADO_RCN;
                        valorAnterior = rcn.getEstadoProceso().getCodEstados();
                        idRCx = rcn.getIdRCN();
                        
                        rcn.setObservacionFirmaDigital(observacionFirmaDigital);
                        rcn.setFechaHoraObservacion(new Date());
                        rcn.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_INVALIDO")));
                        rcn.setFechaActualizacion(new Date());
                        rcn.setUsuarioActualizacion(usuario.getLogin());
                        rcn.setFechaAnulacion(new Date());
                        rcn.setUsuarioAnulacion(usuario.getLogin());
                        jpaRcn.update(rcn, new String[]{"estadoProceso", "fechaActualizacion", "usuarioActualizacion", "fechaAnulacion", "usuarioAnulacion", "observacionFirmaDigital", "fechaHoraObservacion"},
                            rcn.getEstadoProceso(), rcn.getFechaActualizacion(), rcn.getUsuarioActualizacion(), rcn.getFechaAnulacion(), rcn.getUsuarioAnulacion(), rcn.getObservacionFirmaDigital(), rcn.getFechaHoraObservacion());
                    }
                    
                    if (valorAnterior != null && idTabla > 0 && idColumna > 0 && idRCx > 0) {
                        auditoriaCtrl.crearAuditoria(
                                (SgrUsuario) super.getFromSession("usuario"),
                                valorAnterior,
                                PropertyGetter.getConfigProperty("ESTADO_INVALIDO"),
                                idTabla,
                                idColumna,
                                idRCx
                        );
                    }
                }
            }
            observacionFirmaDigital = "";
            aceptarContenido = "1";
            presentarConfirmacion = "";
            listaRcx = null;
            this.proceso = "VL-1";
            LOG.log(Level.INFO, "Firma digital - {0} - anular registro fin", usuario.getLogin());
            presentarRegistros();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "firdig.error.guardarestado", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * permite el cambio de estado a pendiente firma de un registro con
     * contenido aprobado
     *
     * Leonardo Herrera Rojas - 12-10-2018
     */
    public void aprobar() {

        try {
            LOG.log(Level.INFO, "Firma digital - {0} - aprobar registro inicio", usuario.getLogin());
            //asignar observacion, grabar cambios y deshabilitar
            for (int i = 0; i < listaRcx.size(); i++) {
                RcXDataModel elemento = listaRcx.get(i);
                AuditoriaCtrl auditoriaCtrl = new AuditoriaCtrl();
                String valorAnterior = null;
                long idTabla = 0;
                long idColumna = 0;
                long idRCx = 0;
                if (elemento.getId().intValue() == rcxActual.getId().intValue() && elemento.getTipoRegistro().equals(rcxActual.getTipoRegistro())) {
                    if (elemento.getTipoRegistro().equals(TIPO_REGISTRO_DEFUNCION)) {
                        Rcd rcd = elemento.getRcd();
                    
                        idTabla = ID_TABLA_RCD;
                        idColumna = ID_COLUMNA_ESTADO_RCD;
                        valorAnterior = rcd.getEstadoProceso().getCodEstados();
                        idRCx = rcd.getIdRCD();
                    
                        rcd.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_PENDIENTE_FIRMA")));
                        rcd.setFechaActualizacion(new Date());
                        rcd.setUsuarioActualizacion(usuario.getLogin());
                        
                        jpaRcd.update(rcd, new String[]{"estadoProceso", "fechaActualizacion", "usuarioActualizacion"},
                            rcd.getEstadoProceso(), rcd.getFechaActualizacion(), rcd.getUsuarioActualizacion());
                    }
                    if (elemento.getTipoRegistro().equals(TIPO_REGISTRO_MATRIMONIO)) {
                        Rcm rcm = elemento.getRcm();
                        
                        idTabla = ID_TABLA_RCM;
                        idColumna = ID_COLUMNA_ESTADO_RCD;
                        valorAnterior = rcm.getEstadoProceso().getCodEstados();
                        idRCx = rcm.getIdRCM();
                        
                        rcm.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_PENDIENTE_FIRMA")));
                        rcm.setFechaActualizacion(new Date());
                        rcm.setUsuarioActualizacion(usuario.getLogin());
                        
                        jpaRcm.update(rcm, new String[]{"estadoProceso", "fechaActualizacion", "usuarioActualizacion"},
                            rcm.getEstadoProceso(), rcm.getFechaActualizacion(), rcm.getUsuarioActualizacion());
                    }
                    if (elemento.getTipoRegistro().equals(TIPO_REGISTRO_NACIMIENTO)) {
                        Rcn rcn = elemento.getRcn();
                        
                        idTabla = ID_TABLA_RCM;
                        idColumna = ID_COLUMNA_ESTADO_RCN;
                        valorAnterior = rcn.getEstadoProceso().getCodEstados();
                        idRCx = rcn.getIdRCN();
                        
                        rcn.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_PENDIENTE_FIRMA")));
                        rcn.setFechaActualizacion(new Date());
                        rcn.setUsuarioActualizacion(usuario.getLogin());
                        
                        jpaRcn.update(rcn, new String[]{"estadoProceso", "fechaActualizacion", "usuarioActualizacion"},
                            rcn.getEstadoProceso(), rcn.getFechaActualizacion(), rcn.getUsuarioActualizacion());
                        
                    }
                    
                    if (valorAnterior != null && idTabla > 0 && idColumna > 0 && idRCx > 0) {
                        auditoriaCtrl.crearAuditoria(
                                (SgrUsuario) super.getFromSession("usuario"),
                                valorAnterior,
                                PropertyGetter.getConfigProperty("ESTADO_PENDIENTE_FIRMA"),
                                idTabla,
                                idColumna,
                                idRCx
                        );
                    }
                }
            }
            presentarConfirmacion = "";
            listaRcx = null;
            this.proceso = "VL-1";
            LOG.log(Level.INFO, "Firma digital - {0} - aprobar registro fin", usuario.getLogin());
            presentarRegistros();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "firdig.error.guardarestado", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * Cargar en pantalla la información de acta para los registros de
     * nacimiento aplicables
     *
     * Leonardo Herrera Rojas - 01-30-2017
     *
     * Modificado: consultar y enviar al reporte del acta complementaria las
     * imágenes de firma y huella del declarante información adicional del
     * declarante, y la firma del funcionario que autoriza para ser presentadas
     * como parte del formato del documento.
     * 
     * Leonardo Herrera Rojas - 01-09-2019
     */
    public void presentarActaComplementaria() {
        try {
            Rcn rcn = rcxActual.getRcn();

            JpaGenericController<Actacomplementaria> jpaActa = new JpaGenericController<>(Actacomplementaria.class);
            String namedQuery = "Actacomplementaria.findByIdRCN";
            String[] parametros = {"idRCN"};
            Object[] valores = {rcn.getIdRCN()};
            List<Actacomplementaria> actaComplementariaList = jpaActa.findQuery(namedQuery, parametros, valores);
            if (actaComplementariaList != null && !actaComplementariaList.isEmpty()) {
                actaComplementaria = actaComplementariaList.get(0);

                Map param = new HashMap();
                param.put("idActa", actaComplementaria.getId());
                
                InputStream imagenFirmaDeclarante = null;
                InputStream imagenHuella = null;
                String tipoDedo = "";
                String nuipDeclarante = null;
                String descripcionDeptoMpioDeclarante = " - ";
        
                if (rcxActual.getRcn().getTipoDeclarante().toString().equals("N")) {
                    if (actaComplementaria.getTipoDeclarante().equals("DC")
                            || (actaComplementaria.getTipoDeclarante().equals("MA") 
                            && rcxActual.getRcn().getNumDocIdentidadDeclarante().equals(rcxActual.getRcn().getNumDocIdentidadMadre()))) {
                        imagenFirmaDeclarante = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO,
                                rcxActual.getRcn().getIdRCN(), rcxActual.getRcn().getClaseDocIdentidadDeclarante().getClaseDoc(),
                                rcxActual.getRcn().getNumDocIdentidadDeclarante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                        imagenHuella = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO,
                                rcxActual.getRcn().getIdRCN(), rcxActual.getRcn().getClaseDocIdentidadDeclarante().getClaseDoc(),
                                rcxActual.getRcn().getNumDocIdentidadDeclarante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                        tipoDedo = obtenertipoDedoImplicado(TIPO_REGISTRO_NACIMIENTO,
                                rcxActual.getRcn().getIdRCN(), rcxActual.getRcn().getClaseDocIdentidadDeclarante().getClaseDoc(),
                                rcxActual.getRcn().getNumDocIdentidadDeclarante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                    }
                    
                    if (actaComplementaria.getTipoDeclarante().equals(DECLARANTE_ACTA_DECLARANTE)) {
                        nuipDeclarante = rcn.getNumDocIdentidadDeclarante();
                    } else if (actaComplementaria.getTipoDeclarante().equals(DECLARANTE_ACTA_MADRE)) {
                        nuipDeclarante = rcn.getNumDocIdentidadMadre();
                    }
                    
                    if (nuipDeclarante != null && nuipDeclarante.matches("\\d+")) {
                        CtrlAni aniCtrl = new CtrlAni();
                        descripcionDeptoMpioDeclarante = aniCtrl.descripcionMpioDptoExpedicion(Long.parseLong(nuipDeclarante));
                        aniCtrl = null;
                    }
                }
                
                InputStream imagenFirmaFuncionario = obtenerFirmaFuncionario();
                String nombreFuncionario = obtenerNombreFuncionario();
                param.put("FIRMA_RESPONSABLE", imagenFirmaFuncionario);
                param.put("FIRMA_DECLARANTE", imagenFirmaDeclarante);
                param.put("HUELLA_DECLARANTE", imagenHuella);
                param.put("DEDO_DECLARANTE", tipoDedo);
                param.put("RESPONSABLE", nombreFuncionario);
                param.put("MPIO_DECLARANTE", descripcionDeptoMpioDeclarante);
                
                String rutaJasper = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/actaComplementaria.jasper");
                pdfDinamicoActa = "ActaComplementaria" + rnd.nextInt() + ".pdf";
                jasperBean.generarPDFParaVisualizar(param, rutaJasper, pdfDinamicoActa);

                this.proceso = "VL-10";
            } else {

                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "firdig.error.sinacta", FacesMessage.SEVERITY_ERROR);

                //Borrar el registro de los seleccionados
                Iterator<RcXDataModel> recorrer = rcxSeleccionados.iterator();
                while (recorrer.hasNext()) {
                    RcXDataModel elemento = recorrer.next();
                    if (elemento.getId().intValue() == rcxActual.getId().intValue() && elemento.getTipoRegistro().equals(rcxActual.getTipoRegistro())) {
                        recorrer.remove();
                    }
                }

                //asignar observacion, grabar cambios y deshabilitar
                for (int i = 0; i < listaRcx.size(); i++) {
                    RcXDataModel elemento = listaRcx.get(i);
                    if (elemento.getId().intValue() == rcxActual.getId().intValue() && elemento.getTipoRegistro().equals(rcxActual.getTipoRegistro())) {
                        elemento.setObservacionFirmaDigital("Falta Acta Complementaria");
                        elemento.setFechaHoraObservacion(new Date());
                        if (elemento.getTipoRegistro().equals(TIPO_REGISTRO_NACIMIENTO)) {
                            Rcn registro = elemento.getRcn();
                            rcn.setObservacionFirmaDigital("Falta acta complementaria");
                            rcn.setFechaHoraObservacion(new Date());
                            jpaRcn.update(registro, new String[]{"observacionFirmaDigital", "fechaHoraObservacion"},
                                    registro.getObservacionFirmaDigital(), registro.getFechaHoraObservacion());

                        }
                        elemento.setHabilitado(false);
                    }
                }

                //this.proceso = "VL-1";
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "firdig.error.guardarestado", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * consultar en pantalla el contenido del documento antecedente del registro
     * actual
     *
     * Leonardo Herrera Rojas - 06-07-2016
     *
     * Modiicado: unificar los procesos de presentación de las imágenes
     * antecedentes vinculadas desde la web y desde la app
     * 
     * Leonardo Herrera Rojas - 22-08-2019
     */
    public void presentarAntecedente() {
        //presentarRegistro(rcxActual);
        String rutaImagen = "";
        if (rcxActual.getTipoRegistro().equals(TIPO_REGISTRO_DEFUNCION)) {
            rutaImagen = rcxActual.getRcd().getImagenAntecedentes() != null ? rcxActual.getRcd().getCodOficinaRCD().getCodOficina() + "/" + TIPO_REGISTRO_DEFUNCION + "/" + rcxActual.getRcd().getImagenAntecedentes() : "";
            descDocAntecedente = rcxActual.getRcd().getDocAntecedente() != null ? rcxActual.getRcd().getDocAntecedente().getDescripcion()  : "";
        }

        if (rcxActual.getTipoRegistro().equals(TIPO_REGISTRO_MATRIMONIO)) {
            rutaImagen = rcxActual.getRcm().getImagenAntecedentes() != null ? rcxActual.getRcm().getCodOficinaRCM().getCodOficina() + "/" + TIPO_REGISTRO_MATRIMONIO + "/" + rcxActual.getRcm().getImagenAntecedentes() : "";
            descDocAntecedente = rcxActual.getRcm().getTipoDocAntecedente() != null ? rcxActual.getRcm().getTipoDocAntecedente().getDescripcion()  : "";
        }

        if (rcxActual.getTipoRegistro().equals(TIPO_REGISTRO_NACIMIENTO)) {
            rutaImagen = rcxActual.getRcn().getImagenAntecedentes() != null ? rcxActual.getRcn().getCodOficina().getCodOficina() + "/" + TIPO_REGISTRO_NACIMIENTO + "/" + rcxActual.getRcn().getImagenAntecedentes() : "";
            descDocAntecedente = rcxActual.getRcn().getTipoDocAntecedente()!= null ? rcxActual.getRcn().getTipoDocAntecedente().getDescripcion()  : "";
        }

        if (!rutaImagen.isEmpty()) {
            rutaImagen = PropertyGetter.getConfigProperty("RUTA_ARCHIVOS_ANTECEDENTES") + "/" + rutaImagen;
            File archivoImagenAntecedentes = new File(rutaImagen);
            if (archivoImagenAntecedentes.exists()) {
                imagenAntecedentes = archivoImagenAntecedentes.getName();
                //jasperBean.generarPDFParaVisualizar(rutaImagen);
                verAntecedente = true;
            } else {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "firdig.error.noexisteante", FacesMessage.SEVERITY_ERROR);
            }
        } else {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "firdig.error.sinantecedente", FacesMessage.SEVERITY_ERROR);
        }

        //this.proceso = "VL-4";
    }

    /**
     * Presentar la información del libro de varios del registro
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se reemplaza el formulario de Libro de Varios por una vista previa
     * del pdf.</li>
     * </ul>
     * 2018-03-02<br>
     * José Polo.
     * </p>
     *
     * Leonardo Herrera Rojas - 06-07-2016
     * 
     * Modificado: Validar que cuando el declarante sea diferente al padre en RCN
     *             se presente la información del padre en el reporte
     * Leonardo Herrera Rojas - 35-08-2019
     *
     * Modificado: Enviar al reporte del libro de varios la información
     *             correspondiente el tipo de dedo del declarante
     * 
     * Leonardo Herrera Rojas - 31-08-2019
     * 
     * Modificado: Validar que cuando el declarante sea diferente al padre en 
     *             RCN se presente la información del  padre en el reporte
     * 
     * Leonardo Herrera Rojas - 01-09-2019
     */
    public void presentarLibroVarios() {
        InputStream imagenFirmaFuncionario = null;
        InputStream imagenFirmaDeclarante = null;
        InputStream imagenHuella = null;
        String tipoDedo = null;
        try {
            //validar si el registro tiene un libro de varios asociado
            listaHijoLegitimo = new ArrayList<>();

            JpaGenericController<LibroVarios> jpaLibroVarios = new JpaGenericController<>(LibroVarios.class);
            libroVarios = jpaLibroVarios.find("LibroVarios.findByTipoRcxIdRcx",
                    new String[]{"tipoRcx", "idRcx"}, rcxActual.getTipoRegistro(),
                    rcxActual.getId());

            if (libroVarios == null) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "firdig.error.sinlibrovarios", FacesMessage.SEVERITY_ERROR);
                Iterator<RcXDataModel> recorrer = rcxSeleccionados.iterator();
                while (recorrer.hasNext()) {
                    RcXDataModel elemento = recorrer.next();
                    if (elemento.getId().intValue() == rcxActual.getId().intValue() && elemento.getTipoRegistro().equals(rcxActual.getTipoRegistro())) {
                        recorrer.remove();
                    }
                }
                return;
            }
            String tipoRegistro = libroVarios.getTipoRcx();
            Map parametros = new HashMap();
            parametros.put("TIPO_RCX", tipoRegistro);

            parametros.put("SERIAL", rcxActual.getSerial() != null ? rcxActual.getSerial() : "");
            parametros.put("DIA_INS", DateOperations.getFechaFormateada(rcxActual.getFechaInscripcion(), "dd"));
            parametros.put("MES_INS", DateOperations.getFechaFormateada(rcxActual.getFechaInscripcion(), "MMM"));
            parametros.put("ANO_INS", DateOperations.getFechaFormateada(rcxActual.getFechaInscripcion(), "yyyy"));

            parametros.put("DIA_IMP", DateOperations.getFechaFormateada(libroVarios.getFechaImpresion(), "dd"));
            parametros.put("MES_IMP", DateOperations.getFechaFormateada(libroVarios.getFechaImpresion(), "MMM"));
            parametros.put("ANO_IMP", DateOperations.getFechaFormateada(libroVarios.getFechaImpresion(), "yyyy"));

            parametros.put("CLASE_DOC", libroVarios.getClaseDocReg() != null ? libroVarios.getClaseDocReg() : "");
            if (libroVarios.getClaseDocReg() != null && !libroVarios.getClaseDocReg().isEmpty()) {
                parametros.put("NUM_DOC", libroVarios.getNumDocReg());
                parametros.put("DIA_DOC", DateOperations.getFechaFormateada(libroVarios.getFecDocReg(), "dd"));
                parametros.put("MES_DOC", DateOperations.getFechaFormateada(libroVarios.getFecDocReg(), "MMM"));
                parametros.put("ANO_DOC", DateOperations.getFechaFormateada(libroVarios.getFecDocReg(), "yyyy"));
            } else {
                parametros.put("NUM_DOC", "");
                parametros.put("DIA_DOC", "");
                parametros.put("MES_DOC", "");
                parametros.put("ANO_DOC", "");
            }
            parametros.put("OFI_DOC", libroVarios.getOfiDocReg() != null ? libroVarios.getOfiDocReg() : "");

            parametros.put("OFICINA", rcxActual.getOficina().getDescripcion());
            //hallar un municipio de la oficina
            JpaGenericController<Mpio> daoMpio = new JpaGenericController<>(Mpio.class);
            Mpio m = daoMpio.find("Mpio.findByLugar",
                    new String[]{"pais", "depto", "mpio"},
                    this.rcxActual.getOficina().getPais(),
                    this.rcxActual.getOficina().getDepto(),
                    this.rcxActual.getOficina().getMpio());
            rcxActual.getOficina().setMpioDescripcion(m != null ? m.getDescripcion() : "");
            parametros.put("CIUDAD_OFICINA", rcxActual.getOficina().getMpioDescripcion());
            if (!tipoRegistro.equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))) {
                parametros.put("PERSONAS", rcxActual.getInscritoOContrayentes() + " - " + rcxActual.getDocumentoInscrito());
            } else {
                parametros.put("PERSONAS", "");
            }

            if (libroVarios.getClaseDocDeclarante() != null) {
                if (libroVarios.getNombre1Declarante() == null) {
                    libroVarios.setNombre1Declarante("");
                }
                if (libroVarios.getNombre2Declarante() == null) {
                    libroVarios.setNombre2Declarante("");
                }
                if (libroVarios.getApellido1Declarante() == null) {
                    libroVarios.setApellido1Declarante("");
                }
                if (libroVarios.getApellido2Declarante() == null) {
                    libroVarios.setApellido2Declarante("");
                }
                
                if (tipoRegistro.equals(TIPO_REGISTRO_NACIMIENTO)) {
                    if (rcxActual.getRcn().getReconocimientoPaterno() != null && rcxActual.getRcn().getReconocimientoPaterno().toString().equals("1")) {
                        if (rcxActual.getRcn().getClaseDocIdentidadPadre() != null) {
                            libroVarios.setClaseDocDeclarante(rcxActual.getRcn().getClaseDocIdentidadPadre());
                            libroVarios.setNumDocDeclarante(rcxActual.getRcn().getNumeroDocIdentidadPadre());
                            libroVarios.setApellido1Declarante(rcxActual.getRcn().getPrimerApellidoPadre());
                            libroVarios.setApellido2Declarante(rcxActual.getRcn().getSegundoApellidoPadre());
                            libroVarios.setNombre1Declarante(rcxActual.getRcn().getPrimerNombrePadre());
                            libroVarios.setNombre2Declarante(rcxActual.getRcn().getSegundoNombrePadre());
                        }
                    }
                }
                
                parametros.put("DECLARANTE", libroVarios.getNombre1Declarante()
                        + " " + libroVarios.getNombre2Declarante() + " "
                        + libroVarios.getApellido1Declarante() + " "
                        + libroVarios.getApellido2Declarante());
                parametros.put("ID_DECLARANTE", libroVarios.getClaseDocDeclarante()
                        .getClaseDoc() + " " + libroVarios.getNumDocDeclarante());
            } else {
                parametros.put("DECLARANTE", "");
                parametros.put("ID_DECLARANTE", "");
            }

            //validar la informacion de hijos lejitimos
            if (tipoRegistro.equals(TIPO_REGISTRO_MATRIMONIO)
                    && (libroVarios.getIdActo().getCodActo() == Integer.parseInt(PropertyGetter.getConfigProperty("ACTO_RECO_HIJOS_NATURALES"))
                    || libroVarios.getIdActo().getCodActo() == Integer.parseInt(PropertyGetter.getConfigProperty("ACTO_LEGITIMACIONES")))) {

                listaHijoLegitimo = rcxActual.getRcm().getHijosLegitimos();

                //Actualizar los nombres de los afectados
                for (HijoLegitimo hijoLegitimo : listaHijoLegitimo) {
                    parametros.put("PERSONAS", parametros.get("PERSONAS") + "- " + hijoLegitimo.getPrimerNombre() + " " + hijoLegitimo.getSegundoNombre() + " " + hijoLegitimo.getPrimerApellido() + " " + hijoLegitimo.getSegundoApellido() + " " + hijoLegitimo.getClaseDocIdentidadInscrito().getClaseDoc() + " " + hijoLegitimo.getNumeroDocIdentidadInscrito());
                }
            }

            parametros.put("PERSONAS", parametros.get("PERSONAS") + " " + libroVarios.getDescBeneficiarios());
            parametros.put("PERSONAS", parametros.get("PERSONAS").toString().replaceAll("null", ""));
            String observaciones=libroVarios.getObservaciones();
            String observacionesN="";
            String[] observacion=observaciones.split(",");
            observaciones="";
            for(int i=0;i<observacion.length;i++){
                observaciones=observaciones+observacion[i]+"\n";
            }
            
            if(libroVarios.getIdActo().getCodActo()==1){
                JpaGenericController<Firmahuellaimplicados> jpaFirmaHuellaImplicados = new JpaGenericController<Firmahuellaimplicados>(Firmahuellaimplicados.class);
                Firmahuellaimplicados declarante = jpaFirmaHuellaImplicados.find("Firmahuellaimplicados.findByIdTipoRcx",
                    new String[]{"idRcx","tipoRcx", "tipoImplicado"}, rcxActual.getId(), "RCN","DE");
                try{
                    if(declarante.getDificultadHuella()!=null || !declarante.getDificultadHuella().isEmpty()){
                        observacionesN=observacionesN+declarante.getDificultadHuella()+" Declarante"+"\n";
                    } 
                }catch(Exception err){}
                try{
                    if(declarante.getDificultadFirma()!=null || !declarante.getDificultadFirma().isEmpty()){
                        observacionesN=observacionesN+declarante.getDificultadFirma()+" Declarante"+"\n";
                    } 
                }catch(Exception err){}
            }
            observacionesN=observacionesN+observaciones;
            parametros.put("OBSERVACIONES", observacionesN);
            if(libroVarios.getNumLibro() != null){
                parametros.put("NUM_LIBRO", libroVarios.getNumLibro());
            } else {
                parametros.put("NUM_LIBRO", numLibro);
            }
            
            parametros.put("ACTO", libroVarios.getIdActo().getDescripcion());

            if (tipoRegistro.equals(TIPO_REGISTRO_MATRIMONIO)) {
                if (rcxActual.getRcm().getTipoDeclarante().equals("N")) {
                    imagenFirmaDeclarante = obtenerImagenImplicado(TIPO_REGISTRO_MATRIMONIO,
                            rcxActual.getRcm().getIdRCM(), rcxActual.getRcm().getClaseDocDeclarante().getClaseDoc(),
                            rcxActual.getRcm().getNumDocDeclarante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                    imagenHuella = obtenerImagenImplicado(TIPO_REGISTRO_MATRIMONIO,
                            rcxActual.getRcm().getIdRCM(), rcxActual.getRcm().getClaseDocDeclarante().getClaseDoc(),
                            rcxActual.getRcm().getNumDocDeclarante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                    tipoDedo = obtenertipoDedoImplicado(TIPO_REGISTRO_MATRIMONIO,
                            rcxActual.getRcm().getIdRCM(), rcxActual.getRcm().getClaseDocDeclarante().getClaseDoc(),
                            rcxActual.getRcm().getNumDocDeclarante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                }
            } else if (tipoRegistro.equals(TIPO_REGISTRO_DEFUNCION)) {
                if (rcxActual.getRcd().getTipoDeclarante().toString().equals("N")) {
                    imagenFirmaDeclarante = obtenerImagenImplicado(TIPO_REGISTRO_DEFUNCION,
                            rcxActual.getRcd().getIdRCD(), rcxActual.getRcd().getClaseDocIdentidadDenunciante().getClaseDoc(),
                            rcxActual.getRcd().getNumDocIdentidadDenunciante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                    imagenHuella = obtenerImagenImplicado(TIPO_REGISTRO_DEFUNCION, rcxActual.getRcd().getIdRCD(),
                            rcxActual.getRcd().getClaseDocIdentidadDenunciante().getClaseDoc(),
                            rcxActual.getRcd().getNumDocIdentidadDenunciante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                    tipoDedo = obtenertipoDedoImplicado(TIPO_REGISTRO_DEFUNCION, rcxActual.getRcd().getIdRCD(),
                            rcxActual.getRcd().getClaseDocIdentidadDenunciante().getClaseDoc(),
                            rcxActual.getRcd().getNumDocIdentidadDenunciante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                }
            } else if (tipoRegistro.equals(TIPO_REGISTRO_NACIMIENTO)) {
                if (rcxActual.getRcn().getTipoDeclarante().toString().equals("N")) {
                    imagenFirmaDeclarante = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO,
                            rcxActual.getRcn().getIdRCN(), rcxActual.getRcn().getClaseDocIdentidadDeclarante().getClaseDoc(),
                            rcxActual.getRcn().getNumDocIdentidadDeclarante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                    imagenHuella = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO,
                            rcxActual.getRcn().getIdRCN(), rcxActual.getRcn().getClaseDocIdentidadDeclarante().getClaseDoc(),
                            rcxActual.getRcn().getNumDocIdentidadDeclarante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                    tipoDedo = obtenertipoDedoImplicado(TIPO_REGISTRO_NACIMIENTO,
                            rcxActual.getRcn().getIdRCN(), rcxActual.getRcn().getClaseDocIdentidadDeclarante().getClaseDoc(),
                            rcxActual.getRcn().getNumDocIdentidadDeclarante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                    
                    // si el declarante es diferente del padre enviar al libro de varios la informacion del padre
                    if (rcxActual.getRcn().getClaseDocIdentidadPadre() != null) {
                        if (!rcxActual.getRcn().getClaseDocIdentidadPadre().equals(rcxActual.getRcn().getClaseDocIdentidadDeclarante())
                                || !rcxActual.getRcn().getNumeroDocIdentidadPadre().equals(rcxActual.getRcn().getNumDocIdentidadDeclarante())) {
                            imagenFirmaDeclarante = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO,
                                    rcxActual.getRcn().getIdRCN(), rcxActual.getRcn().getClaseDocIdentidadPadre().getClaseDoc(),
                                    rcxActual.getRcn().getNumeroDocIdentidadPadre(), TIPO_IMAGEN_FIRMA, IMPLICADO_EL_PADRE, false);
                            imagenHuella = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO,
                                    rcxActual.getRcn().getIdRCN(), rcxActual.getRcn().getClaseDocIdentidadPadre().getClaseDoc(),
                                    rcxActual.getRcn().getNumeroDocIdentidadPadre(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_PADRE, false);
                            tipoDedo = obtenertipoDedoImplicado(TIPO_REGISTRO_NACIMIENTO,
                                    rcxActual.getRcn().getIdRCN(), rcxActual.getRcn().getClaseDocIdentidadPadre().getClaseDoc(),
                                    rcxActual.getRcn().getNumeroDocIdentidadPadre(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_PADRE, false);
                        }
                    }
                }
            }
            imagenFirmaFuncionario = obtenerFirmaFuncionario();
            parametros.put("FIRMA_RESPONSABLE", imagenFirmaFuncionario);
            parametros.put("FIRMA_RESPONSABLE:ABAJO", imagenFirmaFuncionario);
            parametros.put("FIRMA_DECLARANTE", imagenFirmaDeclarante);
            parametros.put("HUELLA_DECLARANTE", imagenHuella);
            parametros.put("DEDO_DECLARANTE", tipoDedo);

            String rutaJasper = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/libroVarios.jasper");
            pdfDinamicoLibroVarios = "LibroVarios" + rnd.nextInt() + ".pdf";
            jasperBean.generarPDFParaVisualizar(parametros, rutaJasper, pdfDinamicoLibroVarios);
            this.proceso = "VL-5";
        } finally {
            try {
                if (imagenFirmaFuncionario != null) {
                    imagenFirmaFuncionario.close();
                }
                if (imagenFirmaDeclarante != null) {
                    imagenFirmaDeclarante.close();
                }
                if (imagenHuella != null) {
                    imagenHuella.close();
                }
            } catch (IOException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }

    }

    /**
     * Presentar información técnica de la captura de firmas o huellas del
     * registro
     *
     * Leonardo Herrera Rojas - 07-07-2016
     *
     * @param registro
     * @param presentarDatos
     */
    public void informacionTecnica(RcXDataModel registro, Boolean presentarDatos) {
        Rcd rcd;
        Rcm rcm;
        Rcn rcn;
        String dificultad;

        if (registro.getTipoRegistro().equals(TIPO_REGISTRO_DEFUNCION)) {
            rcd = registro.getRcd();
            if (rcd.getTipoDeclarante().toString().equals("N")) {
                dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadDenunciante().getClaseDoc(), rcd.getNumDocIdentidadDenunciante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                if (!dificultad.isEmpty()) {
                    agregarDificultad(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), "DECLARANTE", "FIRMA", dificultad);
                }
                dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadDenunciante().getClaseDoc(), rcd.getNumDocIdentidadDenunciante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                if (!dificultad.isEmpty()) {
                    agregarDificultad(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), "DECLARANTE", "HUELLA", dificultad);
                }
            }

            if (!rcd.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadTestigo1().getClaseDoc(), rcd.getNumDocIdentidadTestigo1(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO1, false);
                if (!dificultad.isEmpty()) {
                    agregarDificultad(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), "TESTIGO 1", "FIRMA", dificultad);
                }
                dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadTestigo1().getClaseDoc(), rcd.getNumDocIdentidadTestigo1(), TIPO_IMAGEN_HUELLA, IMPLICADO_TESTIGO1, false);
                if (!dificultad.isEmpty()) {
                    agregarDificultad(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), "TESTIGO 1", "HUELLA", dificultad);
                }
            }

            if (!rcd.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadTestigo2().getClaseDoc(), rcd.getNumDocIdentidadTestigo2(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO2, false);
                if (!dificultad.isEmpty()) {
                    agregarDificultad(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), "TESTIGO 2", "FIRMA", dificultad);
                }
                dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadTestigo2().getClaseDoc(), rcd.getNumDocIdentidadTestigo2(), TIPO_IMAGEN_HUELLA, IMPLICADO_TESTIGO2, false);
                if (!dificultad.isEmpty()) {
                    agregarDificultad(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), "TESTIGO 2", "HUELLA", dificultad);
                }
            }
        }

        if (registro.getTipoRegistro().equals(TIPO_REGISTRO_MATRIMONIO)) {
            rcm = registro.getRcm();
            if (rcm.getTipoDeclarante().equals("N")) {
                dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), rcm.getClaseDocDeclarante().getClaseDoc(), rcm.getNumDocDeclarante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                if (!dificultad.isEmpty()) {
                    agregarDificultad(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), "DECLARANTE", "FIRMA", dificultad);
                }
                dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), rcm.getClaseDocDeclarante().getClaseDoc(), rcm.getNumDocDeclarante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                if (!dificultad.isEmpty()) {
                    agregarDificultad(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), "DECLARANTE", "HUELLA", dificultad);
                }
            }
        }

        if (registro.getTipoRegistro().equals(TIPO_REGISTRO_NACIMIENTO)) {
            rcn = registro.getRcn();
            if (rcn.getTipoDeclarante().toString().equals("N")) {
                dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadDeclarante().getClaseDoc(), rcn.getNumDocIdentidadDeclarante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                if (!dificultad.isEmpty()) {
                    agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "DECLARANTE", "FIRMA", dificultad);
                }
                dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadDeclarante().getClaseDoc(), rcn.getNumDocIdentidadDeclarante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                if (!dificultad.isEmpty()) {
                    agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "DECLARANTE", "HUELLA", dificultad);
                }
            }
            if (!rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadTestigo1().getClaseDoc(), rcn.getNumDocIdentidadTestigo1(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO1, false);
                if (!dificultad.isEmpty()) {
                    agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "TESTIGO 1", "FIRMA", dificultad);
                }
                dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadTestigo1().getClaseDoc(), rcn.getNumDocIdentidadTestigo1(), TIPO_IMAGEN_HUELLA, IMPLICADO_TESTIGO1, false);
                if (!dificultad.isEmpty()) {
                    agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "TESTIGO 1", "HUELLA", dificultad);
                }
            }

            if (!rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadTestigo2().getClaseDoc(), rcn.getNumDocIdentidadTestigo2(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO2, false);
                if (!dificultad.isEmpty()) {
                    agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "TESTIGO 2", "FIRMA", dificultad);
                }
                dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadTestigo2().getClaseDoc(), rcn.getNumDocIdentidadTestigo2(), TIPO_IMAGEN_HUELLA, IMPLICADO_TESTIGO2, false);
                if (!dificultad.isEmpty()) {
                    agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "TESTIGO 2", "HUELLA", dificultad);
                }
            }

            dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_INSCRITO, false);
            if (!dificultad.isEmpty()) {
                agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "INSCRITO", "HUELLA DERECHA", dificultad);
            }

            dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_INSCRITO, true);
            if (!dificultad.isEmpty()) {
                agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "INSCRITO", "HUELLA IZQUIERDA", dificultad);
            }

            dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_PLANTAR, IMPLICADO_EL_INSCRITO, false);
            if (!dificultad.isEmpty()) {
                agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "INSCRITO", "HUELLA PLANTAR", dificultad);
            }

            if (rcn.getReconocimientoPaterno() != null) {
                if (rcn.getReconocimientoPaterno().toString().equals("1") || rcn.getReconocimientoPaterno().toString().equals(PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_RECONOCIDO"))) {
                    dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadPadre().getClaseDoc(), rcn.getNumeroDocIdentidadPadre(), TIPO_IMAGEN_FIRMA, IMPLICADO_EL_PADRE, false);
                    if (!dificultad.isEmpty()) {
                        agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "PADRE", "FIRMA", dificultad);
                    }
                    dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadPadre().getClaseDoc(), rcn.getNumeroDocIdentidadPadre(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_PADRE, false);
                    if (!dificultad.isEmpty()) {
                        agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "PADRE", "HUELLA", dificultad);
                    }
                }
            }
        }

        if (presentarDatos) {
            this.proceso = "VL-6";
        }
    }

    /**
     * validar la existencia de las firmas y huellas de los implicados y
     * dificultad técnica en la toma de huellas
     *
     * Leonardo Herrera Rojas - 07-07-2016
     *
     * Modificado : incluir validación sobre los registros civiles que requieren
     * acta complementaria para garantizar que esta se encuentre grabada antes
     * de la firma del registro
     *
     * Leonardo Herrera Rojas - 31-01-2017
     *
     * @param registro Registro civil al cual se le hará validación de firmas
     * @return Cadena con la lista de fallos en la validación
     */
    public String validarFirmas(RcXDataModel registro) {
        Rcd rcd;
        Rcm rcm;
        Rcn rcn;
        String dificultad;
        String faltantes = "";
        InputStream imagen;
        Boolean conDificultad = false;

        if (registro.getTipoRegistro().equals(TIPO_REGISTRO_DEFUNCION)) {
            rcd = registro.getRcd();
            if (rcd.getTipoDeclarante().toString().equals("N")) {
                imagen = obtenerImagenImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadDenunciante().getClaseDoc(), rcd.getNumDocIdentidadDenunciante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                if (imagen == null) {
                    dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadDenunciante().getClaseDoc(), rcd.getNumDocIdentidadDenunciante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                    if (!dificultad.isEmpty()) {
                        conDificultad = true;
                        agregarDificultad(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), "DECLARANTE", "FIRMA", dificultad);
                    } else {
                        faltantes += "Falta firma declarante. ";
                    }
                }

                imagen = obtenerImagenImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadDenunciante().getClaseDoc(), rcd.getNumDocIdentidadDenunciante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                if (imagen == null) {
                    dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadDenunciante().getClaseDoc(), rcd.getNumDocIdentidadDenunciante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                    if (!dificultad.isEmpty()) {
                        agregarDificultad(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), "DECLARANTE", "HUELLA", dificultad);
                    } else {
                        faltantes += "Falta huella declarante. ";
                    }
                }

                if (!rcd.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                    imagen = obtenerImagenImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadTestigo1().getClaseDoc(), rcd.getNumDocIdentidadTestigo1(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO1, false);
                    if (imagen == null) {
                        dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadTestigo1().getClaseDoc(), rcd.getNumDocIdentidadTestigo1(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO1, false);
                        if (!dificultad.isEmpty()) {
                            conDificultad = true;
                            agregarDificultad(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), "TESTIGO 1", "FIRMA", dificultad);
                        } else {
                            faltantes += "Falta firma testigo 1. ";
                        }
                    }

                    imagen = obtenerImagenImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadTestigo1().getClaseDoc(), rcd.getNumDocIdentidadTestigo1(), TIPO_IMAGEN_HUELLA, IMPLICADO_TESTIGO1, false);
                    if (imagen == null) {
                        dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadTestigo1().getClaseDoc(), rcd.getNumDocIdentidadTestigo1(), TIPO_IMAGEN_HUELLA, IMPLICADO_TESTIGO1, false);
                        if (!dificultad.isEmpty()) {
                            agregarDificultad(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), "TESTIGO 1", "HUELLA", dificultad);
                        } else {
                            faltantes += "Falta huella testigo 1. ";
                        }
                    }

                }

                if (!rcd.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                    imagen = obtenerImagenImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadTestigo2().getClaseDoc(), rcd.getNumDocIdentidadTestigo2(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO2, false);
                    if (imagen == null) {
                        dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadTestigo2().getClaseDoc(), rcd.getNumDocIdentidadTestigo2(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO2, false);
                        if (!dificultad.isEmpty()) {
                            conDificultad = true;
                            agregarDificultad(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), "TESTIGO 2", "FIRMA", dificultad);
                        } else {
                            faltantes += "Falta firma testigo 2. ";
                        }
                    }

                    imagen = obtenerImagenImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadTestigo2().getClaseDoc(), rcd.getNumDocIdentidadTestigo2(), TIPO_IMAGEN_HUELLA, IMPLICADO_TESTIGO2, false);
                    if (imagen == null) {
                        dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadTestigo2().getClaseDoc(), rcd.getNumDocIdentidadTestigo2(), TIPO_IMAGEN_HUELLA, IMPLICADO_TESTIGO2, false);
                        if (!dificultad.isEmpty()) {
                            agregarDificultad(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), "TESTIGO 2", "HUELLA", dificultad);
                        } else {
                            faltantes += "Falta huella testigo 2. ";
                        }
                    }

                }
            }


            //Validando Vinculacion con Documento Antecedente
            String rutaImagen = rcd.getImagenAntecedentes() != null ? rcd.getCodOficinaRCD().getCodOficina() + "/" + TIPO_REGISTRO_DEFUNCION + "/" + rcd.getImagenAntecedentes() : "";
            if (!rutaImagen.isEmpty()) {
                rutaImagen = PropertyGetter.getConfigProperty("RUTA_ARCHIVOS_ANTECEDENTES") + "/" + rutaImagen;
                File archivoImagenAntecedentes = new File(rutaImagen);
                if (!archivoImagenAntecedentes.exists()) {
                    faltantes += "Falta asociar imagen documento antecedente. ";
                }
            } else {
                faltantes += "Falta asociar imagen documento antecedente. ";
            }

            if (conDificultad) {
                imagen = obtenerImagenFirmaRuego(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), TIPO_IMAGEN_HUELLA);
                if (imagen == null) {
                    faltantes += "Falta huella firmante a ruego. ";
                }

                imagen = obtenerImagenFirmaRuego(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), TIPO_IMAGEN_FIRMA);
                if (imagen == null) {
                    faltantes += "Falta firma firmante a ruego. ";
                }
            }

        }

        if (registro.getTipoRegistro().equals(TIPO_REGISTRO_MATRIMONIO)) {
            rcm = registro.getRcm();
            if (rcm.getTipoDeclarante().equals("N")) {
                imagen = obtenerImagenImplicado(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), rcm.getClaseDocDeclarante().getClaseDoc(), rcm.getNumDocDeclarante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                if (imagen == null) {
                    dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), rcm.getClaseDocDeclarante().getClaseDoc(), rcm.getNumDocDeclarante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                    if (!dificultad.isEmpty()) {
                        conDificultad = true;
                        agregarDificultad(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), "DECLARANTE", "FIRMA", dificultad);
                    } else {
                        faltantes += "Falta firma declarante. ";
                    }
                }

                imagen = obtenerImagenImplicado(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), rcm.getClaseDocDeclarante().getClaseDoc(), rcm.getNumDocDeclarante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                if (imagen == null) {
                    dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), rcm.getClaseDocDeclarante().getClaseDoc(), rcm.getNumDocDeclarante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                    if (!dificultad.isEmpty()) {
                        agregarDificultad(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), "DECLARANTE", "HUELLA", dificultad);
                    } else {
                        faltantes += "Falta huella declarante. ";
                    }
                }

            }

            if (conDificultad) {
                imagen = obtenerImagenFirmaRuego(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), TIPO_IMAGEN_HUELLA);
                if (imagen == null) {
                    faltantes += "Falta huella firmante a ruego. ";
                }

                imagen = obtenerImagenFirmaRuego(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), TIPO_IMAGEN_FIRMA);
                if (imagen == null) {
                    faltantes += "Falta firma firmante a ruego. ";
                }
            }

            String rutaImagen = rcm.getImagenAntecedentes() != null ? rcm.getCodOficinaRCM().getCodOficina() + "/" + TIPO_REGISTRO_MATRIMONIO + "/" + rcm.getImagenAntecedentes() : "";
            if (!rutaImagen.isEmpty()) {
                rutaImagen = PropertyGetter.getConfigProperty("RUTA_ARCHIVOS_ANTECEDENTES") + "/" + rutaImagen;
                File archivoImagenAntecedentes = new File(rutaImagen);
                if (!archivoImagenAntecedentes.exists()) {
                    faltantes += "Falta asociar imagen documento antecedente. ";
                }
            } else {
                faltantes += "Falta asociar imagen documento antecedente. ";
            }
        }

        if (registro.getTipoRegistro().equals(TIPO_REGISTRO_NACIMIENTO)) {
            rcn = registro.getRcn();
            if (rcn.getTipoDeclarante().toString().equals("N")) {
                imagen = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadDeclarante().getClaseDoc(), rcn.getNumDocIdentidadDeclarante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                if (imagen == null) {
                    dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadDeclarante().getClaseDoc(), rcn.getNumDocIdentidadDeclarante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                    if (!dificultad.isEmpty()) {
                        conDificultad = true;
                        agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "DECLARANTE", "FIRMA", dificultad);
                    } else {
                        faltantes += "Falta firma declarante. ";
                    }
                }

                imagen = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadDeclarante().getClaseDoc(), rcn.getNumDocIdentidadDeclarante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                if (imagen == null) {
                    dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadDeclarante().getClaseDoc(), rcn.getNumDocIdentidadDeclarante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                    if (!dificultad.isEmpty()) {
                        agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "DECLARANTE", "HUELLA", dificultad);
                    } else {
                        faltantes += "Falta huella declarante. ";
                    }
                }

                if (!rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                    imagen = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadTestigo1().getClaseDoc(), rcn.getNumDocIdentidadTestigo1(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO1, false);
                    if (imagen == null) {
                        dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadTestigo1().getClaseDoc(), rcn.getNumDocIdentidadTestigo1(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO1, false);
                        if (!dificultad.isEmpty()) {
                            conDificultad = true;
                            agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "TESTIGO 1", "FIRMA", dificultad);
                        } else {
                            faltantes += "Falta firma testigo 1. ";
                        }
                    }

                    imagen = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadTestigo1().getClaseDoc(), rcn.getNumDocIdentidadTestigo1(), TIPO_IMAGEN_HUELLA, IMPLICADO_TESTIGO1, false);
                    if (imagen == null) {
                        dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadTestigo1().getClaseDoc(), rcn.getNumDocIdentidadTestigo1(), TIPO_IMAGEN_HUELLA, IMPLICADO_TESTIGO1, false);
                        if (!dificultad.isEmpty()) {
                            agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "TESTIGO 1", "HUELLA", dificultad);
                        } else {
                            faltantes += "Falta huella testigo 1. ";
                        }
                    }

                }

                if (!rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                    imagen = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadTestigo2().getClaseDoc(), rcn.getNumDocIdentidadTestigo2(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO2, false);
                    if (imagen == null) {
                        dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadTestigo2().getClaseDoc(), rcn.getNumDocIdentidadTestigo2(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO2, false);
                        if (!dificultad.isEmpty()) {
                            conDificultad = true;
                            agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "TESTIGO 2", "FIRMA", dificultad);
                        } else {
                            faltantes += "Falta firma testigo 2. ";
                        }
                    }

                    imagen = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadTestigo2().getClaseDoc(), rcn.getNumDocIdentidadTestigo2(), TIPO_IMAGEN_HUELLA, IMPLICADO_TESTIGO2, false);
                    if (imagen == null) {
                        dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadTestigo2().getClaseDoc(), rcn.getNumDocIdentidadTestigo2(), TIPO_IMAGEN_HUELLA, IMPLICADO_TESTIGO2, false);
                        if (!dificultad.isEmpty()) {
                            agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "TESTIGO 2", "HUELLA", dificultad);
                        } else {
                            faltantes += "Falta huella testigo 2. ";
                        }
                    }

                }

                if (rcn.getReconocimientoPaterno() != null) {
                    if (rcn.getReconocimientoPaterno().toString().equals("1") || rcn.getReconocimientoPaterno().toString().equals(PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_RECONOCIDO"))) {
                        if (!rcn.getNumDocIdentidadDeclarante().equals(rcn.getNumeroDocIdentidadPadre())) {
                            imagen = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadPadre().getClaseDoc(), rcn.getNumeroDocIdentidadPadre(), TIPO_IMAGEN_FIRMA, IMPLICADO_EL_PADRE, false);
                            if (imagen == null) {
                                dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadPadre().getClaseDoc(), rcn.getNumeroDocIdentidadPadre(), TIPO_IMAGEN_FIRMA, IMPLICADO_EL_PADRE, false);
                                if (!dificultad.isEmpty()) {
                                    conDificultad = true;
                                    agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "PADRE", "FIRMA", dificultad);
                                } else {
                                    faltantes += "Falta firma padre. ";
                                }
                            }

                            imagen = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadPadre().getClaseDoc(), rcn.getNumeroDocIdentidadPadre(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_PADRE, false);
                            if (imagen == null) {
                                dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadPadre().getClaseDoc(), rcn.getNumeroDocIdentidadPadre(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_PADRE, false);
                                if (!dificultad.isEmpty()) {
                                    agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "PADRE", "HUELLA", dificultad);
                                } else {
                                    faltantes += "Falta huella padre. ";
                                }
                            }
                        }
                    }
                }
            }

            imagen = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_INSCRITO, false);
            if (imagen == null) {
                dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_INSCRITO, false);
                if (!dificultad.isEmpty()) {
                    agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "INSCRITO", "HUELLA DERECHA", dificultad);
                } else {
                    faltantes += "Falta huella derecha inscrito. ";
                }
            }

            imagen = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_INSCRITO, true);
            if (imagen == null) {
                dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_INSCRITO, true);
                if (!dificultad.isEmpty()) {
                    agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "INSCRITO", "HUELLA IZQUIERDA", dificultad);
                } else {
                    faltantes += "Falta huella izquierda inscrito. ";
                }
            }

            if (rcn.getFechaNacimientoInscrito() != null) {
                if (edad(DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "dd/MM/yyyy")) < 1) {
                    imagen = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_PLANTAR, IMPLICADO_EL_INSCRITO, false);
                    if (imagen == null) {
                        dificultad = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_PLANTAR, IMPLICADO_EL_INSCRITO, false);
                        if (!dificultad.isEmpty()) {
                            agregarDificultad(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "INSCRITO", "HUELLA PLANTAR", dificultad);
                        } else {
                            faltantes += "Falta huella plantar inscrito. ";
                        }
                    }
                }
            }

            //Validando Vinculacion con Documento Antecedente
            String rutaImagen = rcn.getImagenAntecedentes() != null ? rcn.getCodOficina().getCodOficina() + "/" + TIPO_REGISTRO_NACIMIENTO + "/" + rcn.getImagenAntecedentes() : "";
            if (!rutaImagen.isEmpty()) {
                rutaImagen = PropertyGetter.getConfigProperty("RUTA_ARCHIVOS_ANTECEDENTES") + "/" + rutaImagen;
                File archivoImagenAntecedentes = new File(rutaImagen);
                if (!archivoImagenAntecedentes.exists()) {
                    faltantes += "Falta asociar imagen documento antecedente. ";
                }
            } else {
                faltantes += "Falta asociar imagen documento antecedente. ";
            }

            //Validar información de acta complementaria
            if (rcn.getTipoFiliacion() != null) {
                if (rcn.getTipoFiliacion().getCodTipoFiliacion().toString().equals(PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_NO_RECONOCIDO"))) {
                    JpaGenericController<Actacomplementaria> jpaActa = new JpaGenericController<>(Actacomplementaria.class);
                    String namedQuery = "Actacomplementaria.findByIdRCN";
                    String[] parametros = {"idRCN"};
                    Object[] valores = {rcn.getIdRCN()};
                    List<Actacomplementaria> actaComplementariaList = jpaActa.findQuery(namedQuery, parametros, valores);
                    if (actaComplementariaList == null || actaComplementariaList.isEmpty()) {
                        faltantes += "Falta acta complementaria. ";
                    }
                }
            }

            if (conDificultad) {
                imagen = obtenerImagenFirmaRuego(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), TIPO_IMAGEN_HUELLA);
                if (imagen == null) {
                    faltantes += "Falta huella firmante a ruego. ";
                }

                imagen = obtenerImagenFirmaRuego(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), TIPO_IMAGEN_FIRMA);
                if (imagen == null) {
                    faltantes += "Falta firma firmante a ruego. ";
                }
            }
        }

        return faltantes;
    }

    /**
     * Incluir un nuevo ítem en la lista de dificultades técnicas en toma de
     * huellas encontradas en el registro
     *
     * Leonardo Herrera Rojas - 07-07-2016
     *
     * @param tipoRcx
     * @param idRcx
     * @param implicado
     * @param imagen
     * @param dificultad
     */
    public void agregarDificultad(String tipoRcx, Integer idRcx, String implicado, String imagen, String dificultad) {
        DatosTecnicos datos = new DatosTecnicos();
        datos.setTipoRcx(tipoRcx);
        datos.setIdRcx(idRcx);
        datos.setImplicado(implicado);
        datos.setImagen(imagen);
        datos.setDificultad(dificultad);
        listaDatosTecnicos.add(datos);
    }

    /**
     * Identificar si en los registros seleccionados por el usuario hay al menos
     * uno apto para firmar y permitir continuar con el proceso
     *
     * Leonardo Herrera Rojas - 07-07-2016
     * @return 
     */
    public boolean validarDatos() {
        try {

            listaDatosTecnicos = new ArrayList<>();

            if (rcxSeleccionados.isEmpty()) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "firdig.error.sinregistrossel", FacesMessage.SEVERITY_ERROR);
                return false;
            }

            for (RcXDataModel registro : rcxSeleccionados) {
                String observacionFirmas = validarFirmas(registro);

                registro.setObservacionFirmaDigital(observacionFirmas);
                registro.setFechaHoraObservacion(new Date());

                //asignar observacion, grabar cambios y deshabilitar
                for (int j = 0; j < listaRcx.size(); j++) {
                    RcXDataModel elemento = listaRcx.get(j);
                    if (elemento.getId().intValue() == registro.getId().intValue() && elemento.getTipoRegistro().equals(registro.getTipoRegistro())) {
                        elemento.setObservacionFirmaDigital(registro.getObservacionFirmaDigital());
                        elemento.setFechaHoraObservacion(registro.getFechaHoraObservacion());
                        if (elemento.getTipoRegistro().equals(TIPO_REGISTRO_DEFUNCION)) {
                            Rcd rcd = elemento.getRcd();
                            rcd.setObservacionFirmaDigital(observacionFirmas);
                            rcd.setFechaHoraObservacion(new Date());
                            jpaRcd.update(rcd, new String[]{"observacionFirmaDigital", "fechaHoraObservacion"},
                                    rcd.getObservacionFirmaDigital(), rcd.getFechaHoraObservacion());
                        }
                        if (elemento.getTipoRegistro().equals(TIPO_REGISTRO_MATRIMONIO)) {
                            Rcm rcm = elemento.getRcm();
                            rcm.setObservacionFirmaDigital(observacionFirmas);
                            rcm.setFechaHoraObservacion(new Date());
                            jpaRcm.update(rcm, new String[]{"observacionFirmaDigital", "fechaHoraObservacion"},
                                    rcm.getObservacionFirmaDigital(), rcm.getFechaHoraObservacion());
                        }
                        if (elemento.getTipoRegistro().equals(TIPO_REGISTRO_NACIMIENTO)) {
                            Rcn rcn = elemento.getRcn();
                            rcn.setObservacionFirmaDigital(observacionFirmas);
                            rcn.setFechaHoraObservacion(new Date());
                            jpaRcn.update(rcn, new String[]{"observacionFirmaDigital", "fechaHoraObservacion"},
                                    rcn.getObservacionFirmaDigital(), rcn.getFechaHoraObservacion());
                        }
                        elemento.setHabilitado(observacionFirmas.isEmpty());
                    }
                }

            }

            for (RcXDataModel registro : listaRcx) {
                if (!registro.getHabilitado()) {
                    //Borrar el registro de los seleccionados
                    Iterator<RcXDataModel> recorrer = rcxSeleccionados.iterator();
                    while (recorrer.hasNext()) {
                        RcXDataModel elemento = recorrer.next();
                        if (elemento.getId().intValue() == registro.getId().intValue() && elemento.getTipoRegistro().equals(registro.getTipoRegistro())) {
                            recorrer.remove();
                        }
                    }
                } else {
                    registro.setHabilitado(false);
                }
            }

            //verificar si se permite continuar con el proceso
            continuarFirma = !rcxSeleccionados.isEmpty();
            return true;
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "firdig.error.valfir", FacesMessage.SEVERITY_ERROR, e.getMessage());
            return false;
        }
    }

    /**
     * Identificar si en los registros seleccionados por el usuario hay al menos
     * uno apto para firmar y permitir continuar con el proceso
     *
     * Leonardo Herrera Rojas - 07-07-2016
     *
     * Modificado: validar si el usuario ya registro la confirmación de si está
     * de acuerdo con el contenido y se puede proceder con la firma digital del
     * registro.
     *
     * Leonardo Herrera Rojas - 07-10-2018
     */
    public void validarDatosInicio() {
        try {
            listaDatosTecnicos = new ArrayList<>();

            if (listaRcx.isEmpty()) {
                return;
            }

            for (RcXDataModel elemento : listaRcx) {
                String observacionFirmas = validarFirmas(elemento);

                if (observacionFirmas.isEmpty()) {
                    if (elemento.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_PENDIENTE_FIRMA"))) {
                        observacionFirmas = "<font size=\"2\"><strong>El Registro Civil está listo para aplicar certificado de Firma Digital</strong></font>";
                    } else {
                        observacionFirmas = "<font size=\"2\"><strong>Al Funcionario que Autoriza, le falta confirmar si está de acuerdo con el contenido del Registro Civil a firmar digitalmente (Opción 'Ver Registro' -> botón 'O-Continuar')</strong></font>";
                    }
                    elemento.setFirmasCompletas(true);
                } else {
                    elemento.setFirmasCompletas(false);
                }
                elemento.setObservacionFirmaDigital(observacionFirmas);
                elemento.setFechaHoraObservacion(new Date());
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "firdig.error.valfir", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * presenta el formulario para confirmar aprobación de registros
     *
     * Leonardo Herrera Rojas - 07-10-2018
     */
    public void validarConfrmar() {
        if (!rcxActual.getFirmasCompletas()) {
            aceptarContenido = "0";
        } else {
            aceptarContenido = "1";
        }
        observacionFirmaDigital = "";
        proceso = "VL-3";

    }

    /**
     * Presentar al usuario la lista de dificultades técnicas en captura de
     * huella de todos los registros seleccionados
     *
     * Leonardo Herrera Rojas - 07-07-2016
     *
     * @param tipo Tipo de firma digital, V = virtual, F = Física
     */
    public void presentarConsolidadoTecnico(String tipo) {
        // si hay consolidado se presenta si no continua con el siguiente paso
        tipoFirma = tipo;
        
        JpaGenericController<ProcesoFirma> jpaProcesoPfirma = new JpaGenericController<>();
        
        ProcesoFirma procesoFirma = jpaProcesoPfirma.find("ProcesoFirma.findByCodOficinaActivo", new String[]{"codOficina", "fechaFin"}, oficina, new Date());
        if (procesoFirma != null) {
            super.addMessage(
                    null, 
                    AbstractCtrl.MENSAJES_GLOBALES,
                    "firdig.error.procac", 
                    FacesMessage.SEVERITY_ERROR, 
                    DateOperations.getFechaFormateada(procesoFirma.getFechaFin(), "dd/MM/yyyy HH:mm:ss")
            );
            return;
        }
        
        //validar si los registros aÃºn estÃ¡n dispobles para firmar
        for (int j = 0; j < listaRcx.size(); j++) {
            RcXDataModel rcx = listaRcx.get(j);

            if (rcx.getTipoRegistro().equals(TIPO_REGISTRO_DEFUNCION)) {
                Rcd rcd = rcx.getRcd();

                //Validar si el registro aun se encuentra en estdo disponible para firma
                rcd = jpaRcd.find(rcd.getIdRCD());
                if (!rcd.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO"))
                        && !rcd.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_PENDIENTE_FIRMA"))) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "firdig.error.confir", FacesMessage.SEVERITY_ERROR);
                    consultarRegistros();
                    return;
                }
            }
            
            if (rcx.getTipoRegistro().equals(TIPO_REGISTRO_MATRIMONIO)) {
                Rcm rcm = rcx.getRcm();

                //Validar si el registro aun se encuentra en estdo disponible para firma
                rcm = jpaRcm.find(rcm.getIdRCM());
                if (!rcm.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO"))
                        && !rcm.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_PENDIENTE_FIRMA"))) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "firdig.error.confir", FacesMessage.SEVERITY_ERROR);
                    consultarRegistros();
                    return;
                }
            }
            
            if (rcx.getTipoRegistro().equals(TIPO_REGISTRO_NACIMIENTO)) {
                Rcn rcn = rcx.getRcn();

                //Validar si el registro aun se encuentra en estdo disponible para firma
                rcn = jpaRcn.find(rcn.getIdRCN());
                if (!rcn.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO"))
                        && !rcn.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_PENDIENTE_FIRMA"))) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "firdig.error.confir", FacesMessage.SEVERITY_ERROR);
                    consultarRegistros();
                    return;
                }
            }
        }
            
        
        if (!validarDatos()) {
            return;
        }

        if (!listaDatosTecnicos.isEmpty()) {
            this.proceso = "VL-7";
            return;
        }

        if (tipoFirma.equals("V")) {
            obtenerFirmaFuncionario();
            this.proceso = "VL-8";
        } else {
            generarDocumentos();
        }

    }

    /**
     * Validar la existencia de las firmas y huellas del funcionario autorizado
     * para oficina que firma el registro
     *
     * Leonardo Herrera Rojas - 07-07-2016
     */
    public void validarFirmaFuncionario() {
        InputStream imagenFuncionario = obtenerFirmaFuncionario();

        if (imagenFuncionario == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "firdig.error.sinfirmafunc", FacesMessage.SEVERITY_ERROR);
            return;
        }

        if (tipoFirma.equals("V")) {
            this.proceso = "VL-8";
        } else {
            generarDocumentos();
        }
    }

    /**
     * Validar los certificados disponibles para un usuario ingresado
     *
     * Leonardo Herrera Rojas - 11-02-2018
     *
     */
    public void validarCertificado() {
        listaCertificados = new ArrayList<>();
        certificado = null;
        
        if (usuarioCert.isEmpty() || claveCert.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "firdig.error.sinusucer", FacesMessage.SEVERITY_ERROR);
        } else {
            try {
                listaCertificados = firmaDigital.validaruUsuarioFirmaDigital(this.operadorFirma, this.usuarioCert, this.claveCert);
                
                if (listaCertificados.isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "firdig.error.sincerusu", FacesMessage.SEVERITY_ERROR);
                } else {
                    //seleccionar el certificado por defecto cuando solo hay uno
                    if (listaCertificados.size() < 2) {
                        idCert = listaCertificados.get(0).getId();
                    }
                }
            } catch (SignException ex) {
                LOG.log(Level.SEVERE, "Firma digital - {0} - Error al obtener la lista de Certificados: {1}", new Object[]{usuario.getLogin(), ex.getMessage()});
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "firdig.error.generalcer", FacesMessage.SEVERITY_ERROR);
            } catch (FirmaDigitalException ex) {
                LOG.log(Level.SEVERE, "Firma digital - {0} - Error al obtener la lista de Certificados: {1}", new Object[]{usuario.getLogin(), ex.getMessage()});
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "firdig.error.credcer", FacesMessage.SEVERITY_ERROR);
            }
        }
    }

    /**
     * Firmar el PDF con el certificado seleccionado
     *
     * @param ruta ruta del archivo a firmar
     * @param archivo Nombre del PDF a firmar
     *
     * Leonardo Herrera Rojas - 12-02-2018
     *
     */
    private boolean firmarPdf(String ruta, String archivo) {
        System.gc();
        String archivoSalida;
        boolean firmado = false;
        
        try {
            LOG.log(Level.INFO, "Firma digital - firmar PDF inicio {0}", usuario.getLogin());
            
            archivoSalida = archivo.replaceAll("_2F_SF", "").replaceAll("_SF", "");
            
            firmado = firmaDigital.firmarDocumento(this.operadorFirma, ruta, archivo, archivoSalida, certificado);
            return firmado;
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Firma digital - {0} - Error al firmar digitalmente: {1}", new Object[]{usuario.getLogin(), e.getMessage()});
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "firdig.error.aplfir", FacesMessage.SEVERITY_ERROR);
            return false;
        } finally {
            LOG.log(Level.INFO, "Firma digital - {0} - firmar PDF fin ", usuario.getLogin());
            archivoSalida = null;
        }
    }

    /**
     * <p>
     * Establece los permisos de acceso al archivo indicado.</p>
     *
     * @param file archivo al cual se le modificaran los permisos.
     */
    public void establecerPermisosArchivo(File file) {
        if (file != null && file.exists()) {
            try {
                Runtime.getRuntime().exec("chmod 754 " + file.getAbsolutePath());
            } catch (IOException e) {
                LOG.log(Level.SEVERE, "Firma digital - {0} - Error al establecer permisos al archivo firmado", usuario.getLogin());
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "firdig.error.generalcer", FacesMessage.SEVERITY_ERROR);
            }
        }
    }

    public void throwError() {
        try {
            super.addMessage(
                    null, 
                    AbstractCtrl.MENSAJES_GLOBALES,
                    "firdig.error.rangoserial",
                    FacesMessage.SEVERITY_ERROR,
                    this.getAdicionMensajeError(
                            this.serialRcxDigitalBean.getListaRangosSerialesSirc(this.serialRcxDigitalBean.getSerialesSirc()),
                            this.ctrlAsignarNUIP.getListaRangosNuipEnSirc(this.listaNuipSirc)));
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
    }
    
    /**HU-75: Método para revertir cambios en los rcx
     * 
     * @param usuario
     * @param valorAnterior
     * @param valorNuevo
     * @param idTabla
     * @param idColumna
     * @param idRCx 
     */
    private void revertirCambiosRCX(SgrUsuario usuario, String valorAnterior, String valorNuevo, long idTabla, long idColumna, long idRCx) {
        if (usuario != null && valorAnterior != null && valorNuevo != null && idTabla != 0 && idColumna != 0 && idRCx != 0) {
            usuario = null;
            valorAnterior = null;
            valorNuevo = null;
            idTabla = 0;
            idColumna = 0;
            idRCx = 0;
        }
    }
 /**HU-75: Método para eliminar el archivo rcx en caso de error
  * 
  * @param rutaAlmacenarPdf
  * @param nombreArchivoPdf 
  */   
    private void eliminarPdfRcx(String rutaAlmacenarPdf, String nombreArchivoPdf) {
        try {
            File pdfFile = new File(rutaAlmacenarPdf + "/" + nombreArchivoPdf);
            if (pdfFile.exists()) {
                if (pdfFile.delete()) {
                    LOG.log(Level.INFO, "Archivo PDF generado eliminado con éxito.");
                } else {
                    LOG.log(Level.WARNING, "No se pudo eliminar el archivo PDF generado.");
                }
            }
        } catch (Exception ex) {
            LOG.log(Level.WARNING, "Error al intentar eliminar el archivo PDF generado.", ex);
        }        
    }

    /**
     * Genera los archivos del proceso y actualiza información de registro civil
     * con los seriales obtenidos
     *
     * Leonardo Herrera Rojas - 07-07-2016
     *
     * Modificado:Al finalizar el proceso los registros queden en estado
     * autorizado.
     *
     * Leonardo Herrera Rojas - 13-02-2018
     *
     * Modificado: actualizar los estados del registro de acuerdo a si será
     * firmado con token físico o virtual
     *
     * Leonardo Herrera Rojas - 14-10-2018
     * 
     * Cuando el proceso de firma digital presente alguna falla al momento de
     * firmar uno o variosregistros RCX, el sistema NO debe actualizar los
     * sconsecutivos
     * 
     * Registrar el inicio de un proceso de firma y calcular la fecha y hora 
     * de terminaciÃ³n de acuerdo a los registros seleccionados
     * 
     * Leonardo Herrera Rojas - 09-09-2019
     * 
     * <p>Modificado</p>
     * <ul>
     * <li>Se modifica para incluir métodos que administran la nueva información obtenida del proceso de 
     * validación (validación en sistema SIRC) y se presenta en la vista 
     * (seriales que no fueron usados por estar asignados en SIRC).</li>
     *</ul>
     * <p>Cesar David Cañas Gamboa, 2019-11-07</p>
     */
    public void generarDocumentos() {
        if (this.operadorFirma == null || this.operadorFirma.trim().isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "firdig.error.sinoperador", FacesMessage.SEVERITY_ERROR);
            return;
        }
        
        String CodOficina;
        if (oficina.getCodOficinaAutoriza() != null) {
            CodOficina = oficina.getCodOficinaAutoriza();
        } else {
            CodOficina = oficina.getCodOficina();
        }

        InputStream imagenFuncionario = obtenerFirmaFuncionario();

        if (imagenFuncionario == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "firdig.error.sinfirmafunc", FacesMessage.SEVERITY_ERROR, CodOficina);
            return;
        }

        if (tipoFirma.equals("V")) {
            if (FIRMA_DIGITAL_CERTICAMARA.equals(this.operadorFirma)) {
                if (idCert == null || idCert.isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "firdig.error.sincert", FacesMessage.SEVERITY_ERROR);
                    return;
                }

                for (Certificado cert : listaCertificados) {
                    if (cert.getId().equals(idCert)) {
                        certificado = cert;
                        break;
                    }
                }
            } else if (FIRMA_DIGITAL_GSE.equals(this.operadorFirma)) {
                if (usuarioCert == null || usuarioCert.isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "firdig.error.sinusucer", FacesMessage.SEVERITY_ERROR);
                    return;
                } else if (claveCert == null || claveCert.isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "firdig.error.sinclavecer", FacesMessage.SEVERITY_ERROR);
                    return;
                }
                
                certificado = new Certificado();
                certificado.setUsuario(usuarioCert);
                certificado.setClave(claveCert);
            }
        }
        
        firmaDigital.setOperadorEstampa();
        
        //validar si los registros aun están dispobles para firmar
        LOG.log(Level.INFO, "Firma digital - {0} - validar disponibilidad registro inicio", usuario.getLogin());
        for (int j = 0; j < listaRcx.size(); j++) {
            RcXDataModel rcx = listaRcx.get(j);

            if (rcx.getTipoRegistro().equals(TIPO_REGISTRO_DEFUNCION)) {
                Rcd rcd = rcx.getRcd();

                //Validar si el registro aun se encuentra en estdo disponible para firma
                rcd = jpaRcd.find(rcd.getIdRCD());
                if (!rcd.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO"))
                        && !rcd.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_PENDIENTE_FIRMA"))) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "firdig.error.confir", FacesMessage.SEVERITY_ERROR);
                    consultarRegistros();
                    return;
                }
            }
            
            if (rcx.getTipoRegistro().equals(TIPO_REGISTRO_MATRIMONIO)) {
                Rcm rcm = rcx.getRcm();

                //Validar si el registro aun se encuentra en estdo disponible para firma
                rcm = jpaRcm.find(rcm.getIdRCM());
                if (!rcm.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO"))
                        && !rcm.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_PENDIENTE_FIRMA"))) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "firdig.error.confir", FacesMessage.SEVERITY_ERROR);
                    consultarRegistros();
                    return;
                }
            }
            
            if (rcx.getTipoRegistro().equals(TIPO_REGISTRO_NACIMIENTO)) {
                Rcn rcn = rcx.getRcn();

                //Validar si el registro aun se encuentra en estdo disponible para firma
                rcn = jpaRcn.find(rcn.getIdRCN());
                if (!rcn.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO"))
                        && !rcn.getEstadoProceso().getCodEstados().equals(PropertyGetter.getConfigProperty("ESTADO_PENDIENTE_FIRMA"))) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "firdig.error.confir", FacesMessage.SEVERITY_ERROR);
                    consultarRegistros();
                    return;
                }
            }
        }
        LOG.log(Level.INFO, "Firma digital - {0} - validar disponibilidad registro fin", usuario.getLogin());
        
        JpaGenericController<ProcesoFirma> jpaProcesoPfirma = new JpaGenericController<>();
        
        ProcesoFirma procesoFirma = jpaProcesoPfirma.find("ProcesoFirma.findByCodOficinaActivo", new String[]{"codOficina", "fechaFin"}, oficina, new Date());
        if (procesoFirma != null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "firdig.error.procac", FacesMessage.SEVERITY_ERROR, DateOperations.getFechaFormateada(procesoFirma.getFechaFin(), "dd/MM/yyyy HH:mm:ss"));
            return;
        }

        Session hibernateSession = null;
        try {
            JpaGenericController dao = new JpaGenericController(null);
            final EntityManager em = dao.getEntityManager();
            int errorType;
            String userLogin = super.getUserLogin();
            hibernateSession = em.unwrap(Session.class);
            hibernateSession.doWork(new Work() {
                @Override
                public void execute(Connection connection) throws SQLException {
                    listaNuipSirc = new ArrayList<>();
                    mensaje = "";
                    Rcd rcd = null; //HU-75
                    Rcm rcm = null; //HU-75
                    Rcn rcn = null; //HU-75
                    BigInteger serialGenerado;
                    BigInteger nuip;

                    //Antes de recorrer los registros seleccionados limpia el atributo que almacena los registros SIRC
                    serialRcxDigitalBean.limpiarSerialesSirc();
                    //ctrlAsignarNUIP = CtrlAsignarNUIP.getAsignacionNuip();

                    //Calcular la fecha y hora final del proceso
                    JpaGenericController<Parametro> jpaParametro = new JpaGenericController<>(Parametro.class);
                    Parametro parametro = jpaParametro.find(Integer.parseInt(PropertyGetter.getConfigProperty("PARAMETRO_TIEMPO_FIRMA")));

                    JpaGenericController<ProcesoFirma> jpaProcesoFirma = new JpaGenericController<>(ProcesoFirma.class);
                    ProcesoFirma procesoFirma = new ProcesoFirma();
                    
                    try {
                        GregorianCalendar calendar = new GregorianCalendar();
                        calendar.add(Calendar.SECOND, Integer.parseInt(parametro.getValor()) * rcxSeleccionados.size());
                        procesoFirma.setCodOficina(oficina);
                        procesoFirma.setFechaInicio(new Date());
                        procesoFirma.setFechaFin(calendar.getTime());
                        procesoFirma.setTotalRegisros(rcxSeleccionados.size());
                        procesoFirma.setUsuarioActualizacion(usuario.getLogin());
                        jpaProcesoFirma.create(procesoFirma);
                    } catch (Exception e) {
                        LOG.log(Level.SEVERE, null, e);
                    }
                    
                    //Variable para verificar si se ha firmado al menos un registro
                    Boolean registrosFirmados = false;

                    for (RcXDataModel registro : rcxSeleccionados) {
                        AuditoriaCtrl auditoriaCtrl = new AuditoriaCtrl();
                        String valorAnterior = null;
                        String valorNuevo = null;
                        long idTabla = 0;
                        long idColumna = 0;
                        long idRCx = 0;
                        InputStream imagenFirmaFuncionario = obtenerFirmaFuncionario();
                        if (registro.getTipoRegistro().equals(TIPO_REGISTRO_DEFUNCION)) {
                            try {
                                rcd = registro.getRcd();
                                //Busqueda del serial segun el tipo de oficina del registro
                                LOG.log(Level.INFO, "Firma digital - consultar serial RCD inicio {0}", usuario.getLogin());
                                serialGenerado = serialRcxDigitalBean.consultarSerialInterno(TipoRegistros.DEFUNCION.getTipo(), rcd.getCodOficinaRCD().getCodOficina());
                                LOG.log(Level.INFO, "Firma digital - consultar serial RCD fin {0}", usuario.getLogin());
                                if (serialGenerado == null) {
                                    throwError();
                                    if(registrosFirmados){proceso = "VL-9";}
                                    return;
                                }
                                
                                idTabla = ID_TABLA_RCD;
                                idColumna = ID_COLUMNA_ESTADO_RCD;
                                valorAnterior = rcd.getEstadoProceso().getCodEstados();
                                idRCx = rcd.getIdRCD();

                                LOG.log(Level.INFO, "Firma digital - actualizar estado RCD inicio {0}", usuario.getLogin());
                                registro.setSerial(String.valueOf(serialGenerado));
                                rcd.setSerial(String.valueOf(serialGenerado));
                                if (rcd.getNotas()!= null && !rcd.getNotas().isEmpty()) {
                                    consultarConsecutivoLibroDeVarios(rcd.getIdRCD(), rcd.getCodOficinaRCD());
                                    if(tieneLibroDeVarios){
                                        // Asignamos una copia para revertir los cambios en caso de ser necesario
                                        copiaNotasRcd = rcd.getNotas();
                                        copiaNotasRcd = copiaNotasRcd.replace(NOTA_LIBRO_VARIOS, "");
                                        rcd.setNotas(copiaNotasRcd.replace(NOTA_DESCR_LIBRO_VARIOS+"=", NOTA_DESCR_LIBRO_VARIOS + "" + TEXTO_DESCR_TOMO_LIBRO_VARIOS + " "+ numTomo + "; " + NOTA_LIBRO_VARIOS + " " + numLibro + "="));
                                    }
                                }
                                rcd.setNumeroPreparacionRegistro("3".concat(String.valueOf(rcd.getIdRCD())));
                                rcd.setCodOficinaAutorizaRCD(oficina);
                                if (tipoFirma.equals("V")) {
                                    rcd.setFechaHoraFirmaDigital(new Date());
                                    rcd.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")));
                                    valorNuevo = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");
                                } else {
                                    rcd.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_BLOQUEADO")));
                                    valorNuevo = PropertyGetter.getConfigProperty("ESTADO_BLOQUEADO");
                                }
                                rcd.setFechaYHoraGrabacion(new Date());
                                rcd.setFechaActualizacion(new Date());
                                rcd.setUsuarioActualizacion(usuario.getLogin());
                                //verificar si el registro tiene libro de varios
                                List<Notas> listadoNotas = NotaParser.stringToNotas(rcd.getNotas());
                                for (Notas nota : listadoNotas) {
                                    if (nota.getCodNota() == Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_LIBRO_VARIOS"))) {
                                        if (rcd.getTipoDeclarante().toString().equals("N")) {
                                            InputStream imagenFirmaDeclarante = obtenerImagenImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadDenunciante().getClaseDoc(), rcd.getNumDocIdentidadDenunciante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                                            InputStream imagenHuellaDeclarante = obtenerImagenImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadDenunciante().getClaseDoc(), rcd.getNumDocIdentidadDenunciante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                                            String tipoDedo = obtenertipoDedoImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadDenunciante().getClaseDoc(), rcd.getNumDocIdentidadDenunciante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                                            guardarImagenLibroVarios(imagenFirmaDeclarante, imagenHuellaDeclarante, imagenFirmaFuncionario, rcd.getNombresFuncionarioAutoriza(), rcd.getSerial(), rcd.getFechaInscripcion(), "RCD", tipoDedo);
                                        }
                                        break;
                                    }
                                }
                                if(tieneLibroDeVarios){
                                    jpaRcd.update(rcd, new String[]{"estadoProceso", "fechaActualizacion", "usuarioActualizacion", "fechaYHoraGrabacion", "numeroPreparacionRegistro",  "serial", "codOficinaAutorizaRCD", "fechaHoraFirmaDigital", "notas", "tomo", "folio"},
                                        rcd.getEstadoProceso(), rcd.getFechaActualizacion(), rcd.getUsuarioActualizacion(), rcd.getFechaYHoraGrabacion(), rcd.getNumeroPreparacionRegistro(), rcd.getSerial(), rcd.getCodOficinaAutorizaRCD(), rcd.getFechaHoraFirmaDigital(), rcd.getNotas(), rcd.getTomo(), rcd.getFolio());
                                } else {
                                    jpaRcd.update(rcd, new String[]{"estadoProceso", "fechaActualizacion", "usuarioActualizacion", "fechaYHoraGrabacion", "numeroPreparacionRegistro",  "serial", "codOficinaAutorizaRCD", "fechaHoraFirmaDigital"},
                                        rcd.getEstadoProceso(), rcd.getFechaActualizacion(), rcd.getUsuarioActualizacion(), rcd.getFechaYHoraGrabacion(), rcd.getNumeroPreparacionRegistro(), rcd.getSerial(), rcd.getCodOficinaAutorizaRCD(), rcd.getFechaHoraFirmaDigital());
                                }

                                LOG.log(Level.INFO, "Firma digital - vconsultar estado RCD fin {0}", usuario.getLogin());
                                if (generarDocumentoRcd(rcd, connection)) {
                                    LOG.log(Level.INFO, "Firma digital - grabar serial RCD inicio {0}", usuario.getLogin());
                                    serialGenerado = serialRcxDigitalBean.obtenerSerialInterno(TipoRegistros.DEFUNCION.getTipo(), rcd.getCodOficinaRCD().getCodOficina(), false);
                                    LOG.log(Level.INFO, "Firma digital - grabar serial RCD fin {0}", usuario.getLogin());
                                    mensaje += TIPO_REGISTRO_DEFUNCION + " Serial: " + rcd.getSerial() + "<br></br>";
                                } else {
                                    deshacerCambiosRcd(rcd);
                                    //INICIO HU-75
                                    deshacerSerial.deshacerCambiosSerial();
                                    revertirCambiosRCX(usuario, valorAnterior, valorNuevo, idTabla, idColumna, idRCx);  
                                    //FIN HU-75
                                    if(registrosFirmados){proceso = "VL-9";}
                                    return;
                                }
                            } catch (Exception ex) {
                                //HU-75: Se revierten los cambios hechos en el documento RCD, Serial, auditoria, entre otros
                                deshacerCambiosRcd(rcd);
                                deshacerSerial.deshacerCambiosSerial();
                                revertirCambiosRCX(usuario, valorAnterior, valorNuevo, idTabla, idColumna, idRCx);                                
                                LOG.log(Level.SEVERE, null, ex);
                                throwError();
                                if (registrosFirmados) {
                                    proceso = "VL-9";
                                }
                                return;
                            }
                        }

                        if (registro.getTipoRegistro().equals(TIPO_REGISTRO_MATRIMONIO)) {
                            //HU-75: Se agrega el bloque try-catch en el RCM
                            try {                            
                            rcm = registro.getRcm();
                            
                            idTabla = ID_TABLA_RCM;
                            idColumna = ID_COLUMNA_ESTADO_RCM;
                            valorAnterior = rcm.getEstadoProceso().getCodEstados();
                            idRCx = rcm.getIdRCM();
                                
                            //Busqueda del serial segun el tipo de oficina del registro
                            LOG.log(Level.INFO, "Firma digital - consultar serial RCM inicio {0}", usuario.getLogin());
                            serialGenerado = serialRcxDigitalBean.consultarSerialInterno(TipoRegistros.MATRIMONIO.getTipo(), rcm.getCodOficinaRCM().getCodOficina());
                            LOG.log(Level.INFO, "Firma digital - consultar serial RCM fin {0}", usuario.getLogin());
                            if (serialGenerado == null) {
                                throwError();
                                if(registrosFirmados){proceso = "VL-9";}
                                return;
                            }
                            
                            LOG.log(Level.INFO, "Firma digital - actualizar estado RCM inicio {0}", usuario.getLogin());
                            registro.setSerial(String.valueOf(serialGenerado));
                            rcm.setSerial(String.valueOf(serialGenerado));
                            if (rcm.getNotas()!= null && !rcm.getNotas().isEmpty()) {
                                consultarConsecutivoLibroDeVarios(rcm.getIdRCM(), rcm.getCodOficinaRCM());
                                if(tieneLibroDeVarios){
                                    // Asignamos una copia para revertir los cambios en caso de ser necesario
                                    copiaNotasRcm = rcm.getNotas();
                                    rcm.setNotas(rcm.getNotas().replace(NOTA_DESCR_LIBRO_VARIOS+""+NOTA_LIBRO_VARIOS, NOTA_DESCR_LIBRO_VARIOS + "" + TEXTO_DESCR_TOMO_LIBRO_VARIOS + " "+ numTomo + "; " + NOTA_LIBRO_VARIOS + " " + numLibro));
                                }
                            }
                            
                            rcm.setNumeroPreparacionRegistro("2".concat(String.valueOf(rcm.getIdRCM())));
                            if (tipoFirma.equals("V")) {
                                rcm.setFechaHoraFirmaDigital(new Date());
                                rcm.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")));
                                valorNuevo = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");
                            } else {
                                rcm.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_BLOQUEADO")));
                                valorNuevo = PropertyGetter.getConfigProperty("ESTADO_BLOQUEADO");
                            }
                            rcm.setFechaActualizacion(new Date());
                            rcm.setUsuarioActualizacion(usuario.getLogin());
                            //verificar si el registro tiene libro de varios
                            List<Notas> listadoNotas = NotaParser.stringToNotas(rcm.getNotas());
                            for (Notas nota : listadoNotas) {
                                if (nota.getCodNota() == Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_LIBRO_VARIOS"))) {
                                    if (rcm.getTipoDeclarante().equals("N")) {
                                        InputStream imagenFirmaDeclarante = obtenerImagenImplicado(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), rcm.getClaseDocDeclarante().getClaseDoc(), rcm.getNumDocDeclarante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                                        InputStream imagenHuellaDeclarante = obtenerImagenImplicado(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), rcm.getClaseDocDeclarante().getClaseDoc(), rcm.getNumDocDeclarante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                                        String tipoDedo = obtenertipoDedoImplicado(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), rcm.getClaseDocDeclarante().getClaseDoc(), rcm.getNumDocDeclarante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                                        guardarImagenLibroVarios(imagenFirmaDeclarante, imagenHuellaDeclarante, imagenFirmaFuncionario, rcm.getFuncionarioQueAutoriza(), rcm.getSerial(), rcm.getFechaInscripcion(), "RCM", tipoDedo);
                                    }
                                    break;
                                }
                            }
                            if (tieneLibroDeVarios) {
                                jpaRcm.update(
                                        rcm, 
                                        new String[]{
                                            "estadoProceso", 
                                            "fechaActualizacion", 
                                            "usuarioActualizacion", 
                                            "fechaYHoraGrabacion", 
                                            "numeroPreparacionRegistro", 
                                            "serial", 
                                            "fechaHoraFirmaDigital", 
                                            "notas", 
                                            "tomo", 
                                            "folio"
                                        },
                                        rcm.getEstadoProceso(), 
                                        rcm.getFechaActualizacion(), 
                                        rcm.getUsuarioActualizacion(), 
                                        rcm.getFechaYHoraGrabacion(), 
                                        rcm.getNumeroPreparacionRegistro(), 
                                        rcm.getSerial(), 
                                        rcm.getFechaHoraFirmaDigital(), 
                                        rcm.getNotas(), 
                                        rcm.getTomo(), 
                                        rcm.getFolio()
                                );
                            } else {
                                jpaRcm.update(
                                        rcm, 
                                        new String[]{
                                            "estadoProceso", 
                                            "fechaActualizacion", 
                                            "usuarioActualizacion", 
                                            "fechaYHoraGrabacion", 
                                            "numeroPreparacionRegistro",  
                                            "serial", 
                                            "fechaHoraFirmaDigital"
                                        },
                                        rcm.getEstadoProceso(), 
                                        rcm.getFechaActualizacion(), 
                                        rcm.getUsuarioActualizacion(), 
                                        rcm.getFechaYHoraGrabacion(), 
                                        rcm.getNumeroPreparacionRegistro(), 
                                        rcm.getSerial(), 
                                        rcm.getFechaHoraFirmaDigital()
                                );
                            }

                            LOG.log(Level.INFO, "Firma digital - actualizar estado RCM fin {0}", usuario.getLogin());
                            if (generarDocumentoRcm(rcm, connection)) {
                                LOG.log(Level.INFO, "Firma digital - grabar serial RCM inicio {0}", usuario.getLogin());
                                serialRcxDigitalBean.obtenerSerialInterno(TipoRegistros.MATRIMONIO.getTipo(), rcm.getCodOficinaRCM().getCodOficina(), false);
                                LOG.log(Level.INFO, "Firma digital - grabar serial RCM inicio {0}", usuario.getLogin());
                                mensaje += TIPO_REGISTRO_MATRIMONIO + " Serial: " + rcm.getSerial() + "<br></br>";
                            } else {
                                deshacerCambiosRcm(rcm);
                                //INICIO HU-75
                                deshacerSerial.deshacerCambiosSerial();
                                revertirCambiosRCX(usuario, valorAnterior, valorNuevo, idTabla, idColumna, idRCx);      
                                //FIN HU-75
                                if(registrosFirmados){proceso = "VL-9";}
                                return;
                            }
                            //HU-75: Se revierten los cambios hechos en el documento RCM, Serial, auditoria, entre otros
                            } catch (Exception ex) {
                                deshacerCambiosRcm(rcm);
                                deshacerSerial.deshacerCambiosSerial();
                                revertirCambiosRCX(usuario, valorAnterior, valorNuevo, idTabla, idColumna, idRCx);                                
                                LOG.log(Level.SEVERE, null, ex);
                            }                            
                        }

                        if (registro.getTipoRegistro().equals(TIPO_REGISTRO_NACIMIENTO)) {
                            boolean asignarNuip = false;
                            try {
                                rcn = registro.getRcn();
                                
                                if (rcn.getNumeroDocIdentidadInscrito() == null || rcn.getNumeroDocIdentidadInscrito().trim().isEmpty()) {
                                    LOG.log(Level.INFO, "Firma digital - consultar NUIP inicio {0} con rcn {1}", new Object[]{usuario.getLogin(), rcn.getIdRCN()});
                                    ctrlAsignarNUIP = CtrlAsignarNUIP.getAsignacionNuip();
                                    
                                    asignarNuip = true;
                                    
                                    //Busqueda del nuip segun el tipo de oficina del registro
                                    nuip = ctrlAsignarNUIP.asignarNuip(rcn.getCodOficina(), new Locale("ES"), listaNuipSirc, usuario.getLogin());
                                    LOG.log(Level.INFO, "Firma digital - consultar NUIP fin {0} con rcn {1}", new Object[]{usuario.getLogin(), rcn.getIdRCN()});

                                    if (nuip == null) {
                                        try {
                                            String nameClass = this.getClass().getName();
                                            CtrlFirmaDigitalRcx forName = (CtrlFirmaDigitalRcx) Class.forName(nameClass.substring(0, nameClass.indexOf("$"))).newInstance();
                                            forName.addMessage(
                                                null,
                                                AbstractCtrl.MENSAJES_GLOBALES,
                                                "firdig.error.rangonuip",
                                                FacesMessage.SEVERITY_ERROR,
                                                getAdicionMensajeError(
                                                    serialRcxDigitalBean.getListaRangosSerialesSirc(serialRcxDigitalBean.getSerialesSirc()),
                                                    ctrlAsignarNUIP.getListaRangosNuipEnSirc(listaNuipSirc)));
                                        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException ex) {

                                            LOG.log(Level.SEVERE, null, ex);
                                        }
                                        if(registrosFirmados){
                                            proceso = "VL-9";
                                        }
                                        ctrlAsignarNUIP.terminar(false);
                                        return;
                                    }
                                } else {
                                    nuip = new BigInteger(rcn.getNumeroDocIdentidadInscrito());
                                }
                                
                                idTabla = ID_TABLA_RCN;
                                idColumna = ID_COLUMNA_ESTADO_RCN;
                                valorAnterior = rcn.getEstadoProceso().getCodEstados();
                                idRCx = rcn.getIdRCN();

                                //Busqueda del serial segun el tipo de oficina del registro
                                LOG.log(Level.INFO, "Firma digital - consultar serial RCN inicio {0}", usuario.getLogin());
                                serialGenerado = serialRcxDigitalBean.consultarSerialInterno(TipoRegistros.NACIMIENTO.getTipo(), rcn.getCodOficina().getCodOficina());
                                LOG.log(Level.INFO, "Firma digital - consultar serial RCN fin {0} - RCN {1} - Serial {2}", new Object[]{usuario.getLogin(), rcn.getIdRCN(), serialGenerado});
                                if (serialGenerado == null) {
                                    if(registrosFirmados){proceso = "VL-9";}
                                    throwError();
                                    if (asignarNuip) {
                                        ctrlAsignarNUIP.terminar(false);
                                    }
                                    return;
                                }

                                LOG.log(Level.INFO, "Firma digital - actualizar estado RCN inicio {0}", usuario.getLogin());
                                registro.setSerial(String.valueOf(serialGenerado));
                                rcn.setSerial(String.valueOf(serialGenerado));
                                if (rcn.getNotas()!= null && !rcn.getNotas().isEmpty()) {
                                    consultarConsecutivoLibroDeVarios(rcn.getIdRCN(), rcn.getCodOficina());
                                    if(tieneLibroDeVarios){
                                        // Asignamos una copia para revertir los cambios en caso de ser necesario
                                        copiaNotasRcn = rcn.getNotas();
                                        copiaNotasRcn = copiaNotasRcn.replace(NOTA_LIBRO_VARIOS, "");
                                        rcn.setNotas(copiaNotasRcn.replace(NOTA_DESCR_LIBRO_VARIOS+"=", NOTA_DESCR_LIBRO_VARIOS + "" + TEXTO_DESCR_TOMO_LIBRO_VARIOS + " "+ numTomo + "; " + NOTA_LIBRO_VARIOS + " " + numLibro + "="));
                                    }
                                }
                                rcn.setNumeroDocIdentidadInscrito(String.valueOf(nuip));
                                rcn.setNumeroPreparacionRegistro("1".concat(String.valueOf(rcn.getIdRCN())));
                                rcn.setCodOficinaAutoriza(oficina);
                                if (tipoFirma.equals("V")) {
                                    rcn.setFechaHoraFirmaDigital(new Date());
                                    rcn.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO")));
                                    valorNuevo = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");
                                } else {
                                    rcn.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_BLOQUEADO")));
                                    valorNuevo = PropertyGetter.getConfigProperty("ESTADO_BLOQUEADO");
                                }
                                rcn.setFechaActualizacion(new Date());
                                rcn.setUsuarioActualizacion(usuario.getLogin());
                                JpaGenericController<Firmahuellaimplicados> jpaFirmahuellaimplicados = new JpaGenericController<>(Firmahuellaimplicados.class);
                                List<Firmahuellaimplicados> firmahuellaimplicados = jpaFirmahuellaimplicados.findQuery("Firmahuellaimplicados.findByIdTipoRcx", new String[]{"idRcx", "tipoRcx", "tipoImplicado"},
                                        rcn.getIdRCN(), TIPO_REGISTRO_NACIMIENTO, IMPLICADO_EL_INSCRITO);
                                
                                if (firmahuellaimplicados != null) {
                                    for (int i = 0; i < firmahuellaimplicados.size(); i++) {
                                        firmahuellaimplicados.get(i).setDocumentoIdentidad(String.valueOf(nuip));
                                        jpaFirmahuellaimplicados.edit(firmahuellaimplicados.get(i));
                                    }
                                }
                                
                                //verificar si el registro tiene libro de varios
                                List<Notas> listadoNotas = NotaParser.stringToNotas(rcn.getNotas());
                                for (Notas nota : listadoNotas) {
                                    if (nota.getCodNota() == Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_LIBRO_VARIOS"))) {
                                        if (rcn.getTipoDeclarante().toString().equals("N")) {
                                            InputStream imagenFirmaDeclarante = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadDeclarante().getClaseDoc(), rcn.getNumDocIdentidadDeclarante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                                            InputStream imagenHuellaDeclarante = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadDeclarante().getClaseDoc(), rcn.getNumDocIdentidadDeclarante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                                            String tipoDedo = obtenertipoDedoImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadDeclarante().getClaseDoc(), rcn.getNumDocIdentidadDeclarante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                                            guardarImagenLibroVarios(imagenFirmaDeclarante, imagenHuellaDeclarante, imagenFirmaFuncionario, rcn.getNombreFuncionarioAutoriza(), rcn.getSerial(), rcn.getFechaInscripcion(), "RCN", tipoDedo);
                                        }
                                        break;
                                    }
                                }
                                if(tieneLibroDeVarios){
                                    jpaRcn.update(rcn, new String[]{"estadoProceso", "fechaActualizacion", "usuarioActualizacion", "fechaYHoraGrabacion", "numeroPreparacionRegistro", "serial", "numeroDocIdentidadInscrito", "codOficinaAutoriza", "fechaHoraFirmaDigital", "notas", "tomo", "folio"},
                                        rcn.getEstadoProceso(), rcn.getFechaActualizacion(), rcn.getUsuarioActualizacion(), rcn.getFechaYHoraGrabacion(), rcn.getNumeroPreparacionRegistro(), rcn.getSerial(), rcn.getNumeroDocIdentidadInscrito(), rcn.getCodOficinaAutoriza(), rcn.getFechaHoraFirmaDigital(), rcn.getNotas(), rcn.getTomo(), rcn.getFolio());
                                }else{
                                    jpaRcn.update(rcn, new String[]{"estadoProceso", "fechaActualizacion", "usuarioActualizacion", "fechaYHoraGrabacion", "numeroPreparacionRegistro", "serial", "numeroDocIdentidadInscrito", "codOficinaAutoriza", "fechaHoraFirmaDigital"},
                                        rcn.getEstadoProceso(), rcn.getFechaActualizacion(), rcn.getUsuarioActualizacion(), rcn.getFechaYHoraGrabacion(), rcn.getNumeroPreparacionRegistro(), rcn.getSerial(), rcn.getNumeroDocIdentidadInscrito(), rcn.getCodOficinaAutoriza(), rcn.getFechaHoraFirmaDigital());
                                }

                                LOG.log(Level.INFO, "Firma digital - actualizar estado RCN fin {0}", usuario.getLogin());
                                if (generarDocumentoRcn(rcn, connection)) {
                                    LOG.log(Level.INFO, "Firma digital - grabar serial RCN inicio {0}", usuario.getLogin());
                                    serialRcxDigitalBean.obtenerSerialInterno(TipoRegistros.NACIMIENTO.getTipo(), rcn.getCodOficina().getCodOficina(), false);
                                    LOG.log(Level.INFO, "Firma digital - grabar serial RCN fin {0}", usuario.getLogin());
                                    if (asignarNuip) {
                                        LOG.log(Level.INFO, "Firma digital - grabar NUIP inicio {0} con rcn {1} y nuip {2}.", new Object[]{usuario.getLogin(), rcn.getIdRCN(), nuip});
                                        ctrlAsignarNUIP.terminar(true);
                                        LOG.log(Level.INFO, "Firma digital - grabar NUIP fin {0}", usuario.getLogin());
                                    }
                                    
                                    mensaje += TIPO_REGISTRO_NACIMIENTO + " Serial: " + rcn.getSerial() + "  - NUIP: " + nuip + "<br></br>";
                                } else {
                                    if (asignarNuip) {
                                        ctrlAsignarNUIP.terminar(false);
                                    }
                                    deshacerCambiosRcn(rcn);
                                    //INICIO HU-75
                                    deshacerSerial.deshacerCambiosSerial();
                                    revertirCambiosRCX(usuario, valorAnterior, valorNuevo, idTabla, idColumna, idRCx);
                                    //FIN HU-75
                                    if(registrosFirmados){proceso = "VL-9";}
                                    return;
                                }
                            } catch (Exception ex) {
                                //HU-75: Se revierten los cambios hechos en el documento RCN, Serial, auditoria, NUIP entre otros
                                deshacerCambiosRcn(rcn);
                                deshacerSerial.deshacerCambiosSerial();
                                revertirCambiosRCX(usuario, valorAnterior, valorNuevo, idTabla, idColumna, idRCx);                                
                                LOG.log(Level.SEVERE, null, ex);
                                if (asignarNuip) {
                                    ctrlAsignarNUIP.terminar(false);
                                }
                                return;
                            } finally {
                                ctrlAsignarNUIP = null;
                                nuip = null;
                            }
                        }
                        try {
                            if(tieneLibroDeVarios){
                                CodLibroVarios responseNew = new CodLibroVarios();
                                Integer periodo = Integer.parseInt(DateOperations.getFechaFormateada(new Date(), "yyyy"));
                                responseNew.setCodOficina(response.getCodOficina());
                                responseNew.setTomo(numTomo);
                                responseNew.setNumLibro(numLibro);
                                responseNew.setPeriodo(periodo);
                                responseNew.setComentario(response.getComentario());
                                responseNew.setUsuario(userLogin);
                                if(!numLibro.equals(1) || response.getNumLibro().equals(0)){
                                    responseNew.setId(response.getId());
                                }
                                codLibroVariosDao.edit(responseNew);
                                libroVariosResult.setTomo(numTomo);
                                libroVariosResult.setNumLibro(numLibro);
                                libroVariosCtrl.edit(libroVariosResult);
                            }
                            if (valorAnterior != null && idTabla > 0 && idColumna > 0 && idRCx > 0) {
                                auditoriaCtrl.crearAuditoria(
                                        (SgrUsuario) usuario,
                                        valorAnterior,
                                        valorNuevo,
                                        idTabla,
                                        idColumna,
                                        idRCx
                                );
                            }
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, null, e);
                        }

                        registrosFirmados = true;
                    }
                    
                    try {
                        procesoFirma.setFechaFin(new Date());
                        jpaProcesoFirma.edit(procesoFirma);
                    } catch (Exception e) {
                        LOG.log(Level.SEVERE, null, e);
                    }
                    proceso = "VL-9";
                }
            });
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "firdig.error.gendoc", FacesMessage.SEVERITY_ERROR, e.getMessage());
        } finally {
            if (hibernateSession != null) {
                hibernateSession.close();
            }
        }
    }

    /**
     * Deshacer cambios en caso de error
     *
     * @param rcd
     */
    private void deshacerCambiosRcd(Rcd rcd) {
        try {
            rcd.setSerial(null);
            rcd.setEstadoProceso(new Estados("BI"));
            rcd.setNumeroPreparacionRegistro(null);
            rcd.setObservacionFirmaDigital(null);
            rcd.setFechaHoraObservacion(null);
            rcd.setImagenRegistroDigital(null);
            rcd.setCarpetaImagenDigital(null);
            rcd.setUsuarioImagenDigital(null);
            //HU-75: Se hace un set a los registros faltantes del archivo RCD
            rcd.setFechaHoraFirmaDigital(null);            
            rcd.setNotas(copiaNotasRcd);
            jpaRcd.edit(rcd);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "firdig.error.guardar", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * Deshacer cambios en caso de error
     *
     * @param rcm
     */
    private void deshacerCambiosRcm(Rcm rcm) {
        try {
            rcm.setSerial(null);
            rcm.setEstadoProceso(new Estados("BI"));
            rcm.setNumeroPreparacionRegistro(null);
            rcm.setObservacionFirmaDigital(null);
            rcm.setFechaHoraObservacion(null);
            rcm.setImagenRegistroDigital(null);
            rcm.setCarpetaImagenDigital(null);
            rcm.setUsuarioImagenDigital(null);
            rcm.setNotas(copiaNotasRcm);
            //HU-75: Se hace un set a los registros faltantes del archivo RCM
            rcm.setFechaHoraFirmaDigital(null);            
            jpaRcm.edit(rcm);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "firdig.error.guardar", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * Deshacer cambios en caso de error
     *
     * @param rcn
     */
    private void deshacerCambiosRcn(Rcn rcn) {
        try {
            rcn.setSerial(null);
            rcn.setEstadoProceso(new Estados("BI"));
            rcn.setNumeroPreparacionRegistro(null);
            rcn.setNumeroDocIdentidadInscrito("");
            rcn.setObservacionFirmaDigital(null);
            rcn.setFechaHoraObservacion(null);
            rcn.setImagenRegistroDigital(null);
            rcn.setCarpetaImagenDigital(null);
            rcn.setUsuarioImagenDigital(null);
            rcn.setNotas(copiaNotasRcn);
            //HU-75: Se hace un set a los registros faltantes del archivo RCN
            rcn.setFechaHoraFirmaDigital(null);              
            jpaRcn.edit(rcn);

            JpaGenericController<Firmahuellaimplicados> jpaFirmahuellaimplicados = new JpaGenericController<>(Firmahuellaimplicados.class);
            List<Firmahuellaimplicados> firmahuellaimplicados = jpaFirmahuellaimplicados.findQuery("Firmahuellaimplicados.findByIdTipoRcx", new String[]{"idRcx", "tipoRcx", "tipoImplicado"},
                    rcn.getIdRCN(), TIPO_REGISTRO_NACIMIENTO, IMPLICADO_EL_INSCRITO);

            if (firmahuellaimplicados != null) {
                for (int i = 0; i < firmahuellaimplicados.size(); i++) {
                    firmahuellaimplicados.get(i).setDocumentoIdentidad("");
                    jpaFirmahuellaimplicados.edit(firmahuellaimplicados.get(i));
                }
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "firdig.error.guardar", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * Genera los documentos PDF, TIFF y Txt
     *
     * @param rcd Bean de Defuncion
     * @param connection Conexion
     * @return <tt>Verdadero</tt> si los archivos se generaron exitosamente. En
     * caso contrario <tt>Falso</tt>
     *
     * Modificado: Suprimir la creación de las imagenes tiff y los archivos con
     * destino a la GED que irán en una funcionalidad nueva
     *
     * Leonardo Herrera Rojas - 14-02-2018
     *
     */
    public Boolean generarDocumentoRcd(Rcd rcd, Connection connection) {
        String rutaAlmacenarPdf = "";
        String nombreArchivoPdf = "";          
        try {           
            LOG.log(Level.INFO, "Firma digital - {0} - generar RCD inicio", usuario.getLogin());
            InputStream imagenFirmaDenunciante = null;
            InputStream imagenFirmaTestigo1 = null;
            InputStream imagenFirmaTestigo2 = null;
            InputStream imagenHuellaRuego = null;
            String cadenaHash = "";

            InputStream imagenFirmaFuncionario = obtenerFirmaFuncionario();

            cadenaHash += "Inscrito: " + rcd.getApellido1Fallecido() + "<br>" + rcd.getNombre1Fallecido();
            cadenaHash += " Serial: " + rcd.getSerial();
            cadenaHash += " Fecha Inscripcion: " + DateOperations.getFechaFormateada(rcd.getFechaInscripcion(), "dd/MM/yyyy");
            cadenaHash += " Oficina: " + rcd.getCodOficinaRCD().getCodOficina();
            cadenaHash += " Fecha Firma: " + DateOperations.getFechaFormateada(new Date(), "dd/MM/yyyy");
            cadenaHash += " Id. Funcionario: " + firmaFuncionario.getClaseDocumento() + " " + firmaFuncionario.getNumeroIdentificacion();

            List<Notas> notas = NotaParser.stringToNotas(rcd.getNotas());
            Map parametros = new HashMap();
            parametros.put("idRCD", rcd.getIdRCD());
            String cadenaNotas = obtenerParametroNotasJasper(notas) + " " + obtenerInfoFirmaRuego(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD());
            parametros.put("NOTAS_STRING", cadenaNotas);

            parametros.put("FIRMA_FUNCIONARIO_AUTORIZA", imagenFirmaFuncionario);
            if (rcd.getTipoDeclarante().toString().equals("N")) {
                imagenFirmaDenunciante = obtenerImagenImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadDenunciante().getClaseDoc(), rcd.getNumDocIdentidadDenunciante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                InputStream imagenHuella = obtenerImagenImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadDenunciante().getClaseDoc(), rcd.getNumDocIdentidadDenunciante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                if (imagenHuella != null) {
                    cadenaHash += " Declarante: " + insertarHash(imagenHuella, TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), "DE", TIPO_IMAGEN_HUELLA, null);
                }
                if (imagenFirmaDenunciante == null) {
                    imagenFirmaDenunciante = obtenerImagenFirmaRuego(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), TIPO_IMAGEN_FIRMA);
                }

                if (!rcd.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                    imagenFirmaTestigo1 = obtenerImagenImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadTestigo1().getClaseDoc(), rcd.getNumDocIdentidadTestigo1(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO1, false);
                    imagenHuella = obtenerImagenImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadTestigo1().getClaseDoc(), rcd.getNumDocIdentidadTestigo1(), TIPO_IMAGEN_HUELLA, IMPLICADO_TESTIGO1, false);
                    if (imagenHuella != null) {
                        cadenaHash += " Testigo 1: " + insertarHash(imagenHuella, TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), "T1", TIPO_IMAGEN_HUELLA, null);
                    }
                    if (imagenFirmaTestigo1 == null) {
                        imagenFirmaTestigo1 = obtenerImagenFirmaRuego(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), TIPO_IMAGEN_FIRMA);
                    }
                }

                if (!rcd.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                    imagenFirmaTestigo2 = obtenerImagenImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadTestigo2().getClaseDoc(), rcd.getNumDocIdentidadTestigo2(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO2, false);
                    imagenHuella = obtenerImagenImplicado(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), rcd.getClaseDocIdentidadTestigo2().getClaseDoc(), rcd.getNumDocIdentidadTestigo2(), TIPO_IMAGEN_HUELLA, IMPLICADO_TESTIGO2, false);
                    if (imagenHuella != null) {
                        cadenaHash += " Testigo 2: " + insertarHash(imagenHuella, TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), "T2", TIPO_IMAGEN_HUELLA, null);
                    }
                    if (imagenFirmaTestigo2 == null) {
                        imagenFirmaTestigo2 = obtenerImagenFirmaRuego(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), TIPO_IMAGEN_FIRMA);
                    }
                }

            }
            parametros.put("FIRMA_DENUNCIANTE", imagenFirmaDenunciante);
            parametros.put("FIRMA_TESTIGO1", imagenFirmaTestigo1);
            parametros.put("FIRMA_TESTIGO2", imagenFirmaTestigo2);

            imagenHuellaRuego = obtenerImagenFirmaRuego(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), TIPO_IMAGEN_HUELLA);
            if (imagenHuellaRuego != null) {
                cadenaHash += " Firma ruego: " + insertarHash(imagenHuellaRuego, TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), "FR", TIPO_IMAGEN_HUELLA, null);
            }
            imagenHuellaRuego = obtenerImagenFirmaRuego(TIPO_REGISTRO_DEFUNCION, rcd.getIdRCD(), TIPO_IMAGEN_HUELLA);
            parametros.put("HUELLA_RUEGO", imagenHuellaRuego);

            List<TableNotasBean> tableNotas;

            TableNotasBean tableNotasBean;
            JRBeanCollectionDataSource itemsJRBean;

            //Se establece la posicion de la firma en el pdf de acuerdo a la presencia de Firmante a Ruego
            if (existeNotas(cadenaNotas)) {
                imagenFirmaFuncionario = obtenerFirmaFuncionario();
                tableNotasBean = new TableNotasBean();
                tableNotas = new ArrayList<>();
                tableNotasBean.setName(cadenaNotas);

                parametros.remove("ItemDataSource");
                parametros.remove("FIRMA_FUNCIONARIO_AUTORIZA_FN");
                parametros.remove("FIRMA_FUNCIONARIO_AUTORIZA_LN");
                parametros.remove("TABLENOTAS_AUX");

                //Con Firmante a Ruego
                if (imagenHuellaRuego != null) {
                    if (isEnabledSpace(cadenaNotas.length(), 1, TIPO_REGISTRO_NACIMIENTO, Boolean.TRUE)) {
                        tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                    } else if (isEnabledSpace(cadenaNotas.length(), 3, TIPO_REGISTRO_NACIMIENTO, Boolean.TRUE)) {
                        tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                        parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                    } else {
                        parametros.put("FIRMA_FUNCIONARIO_AUTORIZA_FN", imagenFirmaFuncionario);
                        parametros.put("TABLENOTAS_AUX", Boolean.FALSE);
                    }
                    //Sin Firmante a Ruego
                } else if (isEnabledSpace(cadenaNotas.length(), 1, TIPO_REGISTRO_NACIMIENTO, Boolean.FALSE)) {
                    tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                } else if (isEnabledSpace(cadenaNotas.length(), 3, TIPO_REGISTRO_NACIMIENTO, Boolean.FALSE)) {
                    tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                    parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                } else {
                    parametros.put("FIRMA_FUNCIONARIO_AUTORIZA_LN", imagenFirmaFuncionario);
                    parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                }
                tableNotas.add(tableNotasBean);
                itemsJRBean = new JRBeanCollectionDataSource(tableNotas);
                parametros.put("ItemDataSource", itemsJRBean);
            }

            JpaGenericController dao = new JpaGenericController(null);
            final EntityManager em = dao.getEntityManager();

            if (connection != null) {

                //se crea el archivo PDF
                rutaAlmacenarPdf = PropertyGetter.getConfigProperty("RUTA_PDF_FIRMADO");
                //Si el folder de la oficina no existe, crearlo
                rutaAlmacenarPdf += rcd.getCodOficinaRCD().getCodOficina();
                File folder = new File(rutaAlmacenarPdf);
                if (folder.exists() == false) {
                    folder.mkdir();
                }
                //Si el folder del tipo de registro no existe, crearlo
                rutaAlmacenarPdf += "/RCD";
                folder = new File(rutaAlmacenarPdf);
                if (folder.exists() == false) {
                    folder.mkdir();
                }
                nombreArchivoPdf = rcd.getSerial() + "_" + DateOperations.getFechaFormateada(rcd.getFechaInscripcion(), "yyyyMMdd") + "_SF.pdf";

                String rutaReporte = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/FirmaCertificadoDigitalRCD.jasper");
                parametros.put(JRJpaQueryExecuterFactory.PARAMETER_JPA_ENTITY_MANAGER, em);

                JasperPrint print = JasperFillManager.fillReport(rutaReporte, parametros, connection);
                JRPdfExporter exporter = new JRPdfExporter();
                exporter.setParameter(JRExporterParameter.JASPER_PRINT, print);
                exporter.setParameter(JRExporterParameter.OUTPUT_FILE, new File(rutaAlmacenarPdf + "/" + nombreArchivoPdf));
                exporter.exportReport();

                if (tipoFirma.equals("V")) {
                    LOG.log(Level.INFO, "Firma digital - {0} - generar RCD fin", usuario.getLogin());
                    return firmarPdf(rutaAlmacenarPdf, nombreArchivoPdf);
                }
            }
            LOG.log(Level.INFO, "Firma digital - {0} - generar RCD fin", usuario.getLogin());
            return true;
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            //HU-75: Se revierten los cambios hechos en el documento RCD, Serial, auditoria, entre otros
            deshacerCambiosRcd(rcd);
            deshacerSerial.deshacerCambiosSerial();
            eliminarPdfRcx(rutaAlmacenarPdf, nombreArchivoPdf);              
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "firdig.error.gendocrcd", FacesMessage.SEVERITY_ERROR, e.getMessage());
            return false;
        }
    }

    /**
     * Genera los documentos PDF, TIFF y Txt
     *
     * @param rcm
     * @param connection Conexion
     * @return <tt>Verdadero</tt> si los archivos se generaron exitosamente. En
     * caso contrario <tt>Falso</tt>
     *
     * Modificado: Suprimir la creación de las imagenes tiff y los archivos con
     * destino a la GED que irán en una funcionalidad nueva
     *
     * Leonardo Herrera Rojas - 14-02-2018
     *
     */
    public Boolean generarDocumentoRcm(Rcm rcm, Connection connection) {
        String rutaAlmacenarPdf = "";
        String nombreArchivoPdf = "";          
        try {
            LOG.log(Level.INFO, "Firma digital - {0} - generar RCM inicio", usuario.getLogin());
            InputStream imagenFirmaDenunciante = null;
            InputStream imagenHuellaRuego = null;
            InputStream imagenFirmaFuncionario = obtenerFirmaFuncionario();
            String cadenaHash = "";
            List<Notas> notas = NotaParser.stringToNotas(rcm.getNotas());
            Map parametros = new HashMap();
            parametros.put("idRCM", rcm.getIdRCM());
            String cadenaNotas = obtenerParametroNotasJasper(notas) + "\n" + obtenerInfoFirmaRuego(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM());
            parametros.put("NOTAS_STRING", cadenaNotas);
            parametros.put("FIRMA_FUNCIONARIO_AUTORIZA", imagenFirmaFuncionario);

            cadenaHash += "Contrayentes: " + rcm.getPrimerApellidoContrayente() + " " + rcm.getPrimerNombreContrayente() + " y " + rcm.getPrimerApellidoDeLaContrayente() + " " + rcm.getPrimerNombreDeLaContrayente();
            cadenaHash += " Serial: " + rcm.getSerial();
            cadenaHash += " Fecha Inscripcion: " + DateOperations.getFechaFormateada(rcm.getFechaInscripcion(), "dd/MM/yyyy");
            cadenaHash += " Oficina: " + rcm.getCodOficinaRCM().getCodOficina();
            cadenaHash += " Fecha Firma: " + DateOperations.getFechaFormateada(new Date(), "dd/MM/yyyy");
            cadenaHash += " Id. Funcionario: " + firmaFuncionario.getClaseDocumento() + " " + firmaFuncionario.getNumeroIdentificacion();

            if (rcm.getTipoDeclarante().equals("N")) {
                imagenFirmaDenunciante = obtenerImagenImplicado(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), rcm.getClaseDocDeclarante().getClaseDoc(), rcm.getNumDocDeclarante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                InputStream imagenHuella = obtenerImagenImplicado(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), rcm.getClaseDocDeclarante().getClaseDoc(), rcm.getNumDocDeclarante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                if (imagenHuella != null) {
                    cadenaHash += " Declarante: " + insertarHash(imagenHuella, TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), "DE", TIPO_IMAGEN_HUELLA, null);
                }
                if (imagenFirmaDenunciante == null) {
                    imagenFirmaDenunciante = obtenerImagenFirmaRuego(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), TIPO_IMAGEN_FIRMA);
                }
            }
            parametros.put("FIRMA_DENUNCIANTE", imagenFirmaDenunciante);

            imagenHuellaRuego = obtenerImagenFirmaRuego(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), TIPO_IMAGEN_HUELLA);
            if (imagenHuellaRuego != null) {
                cadenaHash += " Girma ruego: " + insertarHash(imagenHuellaRuego, TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), "DE", TIPO_IMAGEN_HUELLA, null);
            }
            imagenHuellaRuego = obtenerImagenFirmaRuego(TIPO_REGISTRO_MATRIMONIO, rcm.getIdRCM(), TIPO_IMAGEN_HUELLA);
            parametros.put("HUELLA_RUEGO", imagenHuellaRuego);

            List<TableNotasBean> tableNotas;

            TableNotasBean tableNotasBean;
            JRBeanCollectionDataSource itemsJRBean;

            //Se establece la posicion de la firma en el pdf de acuerdo a la presencia de Firmante a Ruego
            if (existeNotas(cadenaNotas)) {
                imagenFirmaFuncionario = obtenerFirmaFuncionario();
                tableNotasBean = new TableNotasBean();
                tableNotas = new ArrayList<>();
                tableNotasBean.setName(cadenaNotas);

                parametros.remove("ItemDataSource");
                parametros.remove("FIRMA_FUNCIONARIO_AUTORIZA_FN");
                parametros.remove("FIRMA_FUNCIONARIO_AUTORIZA_LN");
                parametros.remove("TABLENOTAS_AUX");

                //Con Firmante a Ruego
                if (imagenHuellaRuego != null) {
                    if (isEnabledSpace(cadenaNotas.length(), 2, TIPO_REGISTRO_NACIMIENTO, Boolean.TRUE)) {
                        tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                    } else if (isEnabledSpace(cadenaNotas.length(), 4, TIPO_REGISTRO_NACIMIENTO, Boolean.TRUE)) {
                        tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                        parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                    } else {
                        parametros.put("FIRMA_FUNCIONARIO_AUTORIZA_FN", imagenFirmaFuncionario);
                        parametros.put("TABLENOTAS_AUX", Boolean.FALSE);
                    }
                    //Sin Firmante a Ruego
                } else if (isEnabledSpace(cadenaNotas.length(), 2, TIPO_REGISTRO_NACIMIENTO, Boolean.FALSE)) {
                    tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                } else if (isEnabledSpace(cadenaNotas.length(), 4, TIPO_REGISTRO_NACIMIENTO, Boolean.FALSE)) {
                    tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                    parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                } else {
                    parametros.put("FIRMA_FUNCIONARIO_AUTORIZA_LN", imagenFirmaFuncionario);
                    parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                }
                tableNotas.add(tableNotasBean);
                itemsJRBean = new JRBeanCollectionDataSource(tableNotas);
                parametros.put("ItemDataSource", itemsJRBean);
            }

            JpaGenericController dao = new JpaGenericController(null);
            final EntityManager em = dao.getEntityManager();

            if (connection != null) {
                parametros.put(JRJpaQueryExecuterFactory.PARAMETER_JPA_ENTITY_MANAGER, em);
                String rutaReporte = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/FirmaCertificadoDigitalRCM.jasper");
                JasperPrint print = JasperFillManager.fillReport(rutaReporte, parametros, connection);

                //se crea el archivo PDF
                rutaAlmacenarPdf = PropertyGetter.getConfigProperty("RUTA_PDF_FIRMADO");
                //Si el folder de la oficina no existe, crearlo
                rutaAlmacenarPdf += rcm.getCodOficinaRCM().getCodOficina();
                File folder = new File(rutaAlmacenarPdf);
                if (folder.exists() == false) {
                    folder.mkdir();
                }
                //Si el folder del tipo de registro no existe, crearlo
                rutaAlmacenarPdf += "/RCM";
                folder = new File(rutaAlmacenarPdf);
                if (folder.exists() == false) {
                    folder.mkdir();
                }
                nombreArchivoPdf = rcm.getSerial() + "_" + DateOperations.getFechaFormateada(rcm.getFechaInscripcion(), "yyyyMMdd") + "_SF.pdf";

                JRPdfExporter exporter = new JRPdfExporter();
                exporter.setParameter(JRExporterParameter.JASPER_PRINT, print);
                exporter.setParameter(JRExporterParameter.OUTPUT_FILE, new File(rutaAlmacenarPdf + "/" + nombreArchivoPdf));
                exporter.setParameter(JRPdfExporterParameter.METADATA_KEYWORDS, cadenaHash);

                exporter.exportReport();

                if (tipoFirma.equals("V")) {
                    LOG.log(Level.INFO, "Firma digital - {0} - generar RCM fin", usuario.getLogin());
                    return firmarPdf(rutaAlmacenarPdf, nombreArchivoPdf);
                }
            }
            LOG.log(Level.INFO, "Firma digital - {0} - generar RCM fin", usuario.getLogin());
            return true;
        } catch (Exception e) {
            //HU-75: Se revierten los cambios hechos en el documento RCM, Serial, auditoria, entre otros
            deshacerCambiosRcm(rcm);
            deshacerSerial.deshacerCambiosSerial();  
            eliminarPdfRcx(rutaAlmacenarPdf, nombreArchivoPdf);                
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "firdig.error.gendocrcm", FacesMessage.SEVERITY_ERROR, e.getMessage());
            return false;
        }
    }

    /**
     * Genera los documentos PDF, TIFF y Txt
     *
     * @param rcn
     * @param connection Conexion
     * @return <tt>Verdadero</tt> si los archivos se generaron exitosamente. En
     * caso contrario <tt>Falso</tt>
     *
     * Modificado: Suprimir la creación de las imagenes tiff y los archivos con
     * destino a la GED que irán en una funcionalidad nueva
     *
     * Leonardo Herrera Rojas - 14-02-2018
     *
     */
    public Boolean generarDocumentoRcn(Rcn rcn, Connection connection) {
        String rutaAlmacenarPdf = "";
        String nombreArchivoPdf = "";        
        try {
            LOG.log(Level.INFO, "Firma digital - {0} - generar RCN inicio", usuario.getLogin());
            InputStream imagenFirmaDenunciante = null;
            InputStream imagenFirmaTestigo1 = null;
            InputStream imagenFirmaTestigo2 = null;
            InputStream imagenFirmaPadre = null;
            InputStream imagenPlantarInscrito = null;
            InputStream imagenHuellaDerechaInscrito = null;
            InputStream imagenHuellaizquierdaInscrito = null;
            InputStream imagenHuellaRuego = null;
            String dificultadHuellaDer = "";
            String dificultadHuellaIzq = "";
            String dificultadPlantar = "";
            String cadenaHash = "";
            InputStream imagenFirmaFuncionario = obtenerFirmaFuncionario();

            cadenaHash += "Inscrito: " + rcn.getPrimerApellidoInscrito() + " " + rcn.getPrimerNombreInscrito();
            cadenaHash += " Serial: " + rcn.getSerial();
            cadenaHash += " Fecha Inscripcion: " + DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "dd/MM/yyyy");
            cadenaHash += " Oficina: " + rcn.getCodOficina().getCodOficina();
            cadenaHash += " Fecha Firma: " + DateOperations.getFechaFormateada(new Date(), "dd/MM/yyyy");
            cadenaHash += " Id. Funcionario: " + firmaFuncionario.getClaseDocumento() + " " + firmaFuncionario.getNumeroIdentificacion();

            Map parametros = new HashMap();
            List<Notas> notas = NotaParser.stringToNotas(rcn.getNotas());
            parametros.put("idRCN", rcn.getIdRCN());
            String cadenaNotas = obtenerParametroNotasJasper(notas) + "\n" + obtenerInfoFirmaRuego(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN());
            cadenaNotas = cadenaNotas.replace(";;", "; ");
            parametros.put("NOTAS_STRING", cadenaNotas);
            parametros.put("FIRMA_FUNCIONARIO_AUTORIZA", imagenFirmaFuncionario);
            imagenFirmaFuncionario = obtenerFirmaFuncionario();
            parametros.put("FIRMA_RECONOCIMIENTO", imagenFirmaFuncionario);

            if (rcn.getTipoDeclarante().toString().equals("N")) {
                imagenFirmaDenunciante = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadDeclarante().getClaseDoc(), rcn.getNumDocIdentidadDeclarante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                InputStream imagenHuella = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadDeclarante().getClaseDoc(), rcn.getNumDocIdentidadDeclarante(), TIPO_IMAGEN_HUELLA, IMPLICADO_DENUNCIANTE, false);
                if (imagenHuella != null) {
                    cadenaHash += " Declarante: " + insertarHash(imagenHuella, TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "DE", TIPO_IMAGEN_HUELLA, null);
                }
                if (imagenFirmaDenunciante == null) {
                    imagenFirmaDenunciante = obtenerImagenFirmaRuego(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), TIPO_IMAGEN_FIRMA);
                }

                if (!rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                    imagenFirmaTestigo1 = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadTestigo1().getClaseDoc(), rcn.getNumDocIdentidadTestigo1(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO1, false);
                    imagenHuella = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadTestigo1().getClaseDoc(), rcn.getNumDocIdentidadTestigo1(), TIPO_IMAGEN_HUELLA, IMPLICADO_TESTIGO1, false);
                    if (imagenHuella != null) {
                        cadenaHash += " Testigo 1: " + insertarHash(imagenHuella, TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "T1", TIPO_IMAGEN_HUELLA, null);
                    }
                    if (imagenFirmaTestigo1 == null) {
                        imagenFirmaTestigo1 = obtenerImagenFirmaRuego(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), TIPO_IMAGEN_FIRMA);
                    }
                }

                if (!rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                    imagenFirmaTestigo2 = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadTestigo2().getClaseDoc(), rcn.getNumDocIdentidadTestigo2(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO2, false);
                    imagenHuella = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadTestigo2().getClaseDoc(), rcn.getNumDocIdentidadTestigo2(), TIPO_IMAGEN_HUELLA, IMPLICADO_TESTIGO2, false);
                    if (imagenHuella != null) {
                        cadenaHash += " Testigo 2: " + insertarHash(imagenHuella, TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "T2", TIPO_IMAGEN_HUELLA, null);
                    }
                    if (imagenFirmaTestigo2 == null) {
                        imagenFirmaTestigo2 = obtenerImagenFirmaRuego(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), TIPO_IMAGEN_FIRMA);
                    }
                }

                if (rcn.getReconocimientoPaterno() != null) {
                    if (rcn.getReconocimientoPaterno().toString().equals("1") || rcn.getReconocimientoPaterno().toString().equals(PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_RECONOCIDO"))) {
                        imagenFirmaPadre = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadPadre().getClaseDoc(), rcn.getNumeroDocIdentidadPadre(), TIPO_IMAGEN_FIRMA, IMPLICADO_EL_PADRE, false);
                        imagenHuella = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadPadre().getClaseDoc(), rcn.getNumeroDocIdentidadPadre(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_PADRE, false);
                        if (imagenHuella != null) {
                            cadenaHash += "Padre: " + insertarHash(imagenHuella, TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "EP", TIPO_IMAGEN_HUELLA, null);
                        }
                        if (imagenFirmaPadre == null) {
                            imagenFirmaPadre = obtenerImagenFirmaRuego(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), TIPO_IMAGEN_FIRMA);
                        }
                    }
                }
            }

            parametros.put("FIRMA_DECLARANTE", imagenFirmaDenunciante);
            parametros.put("FIRMA_TESTIGO1", imagenFirmaTestigo1);
            parametros.put("FIRMA_TESTIGO2", imagenFirmaTestigo2);
            parametros.put("FIRMA_PADRE", imagenFirmaPadre);
            
            imagenHuellaDerechaInscrito = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_INSCRITO, false);
			
            try{
                BufferedImage imagen = ImageIO.read(imagenHuellaDerechaInscrito); 
                BufferedImage imagenGirada = girarImagenALaIzquierda(imagen);
                InputStream imagenGiradaIS= convertirBufferedImageAInputStream(imagenGirada);
                parametros.put("HUELLA_INSCRITO_DER", imagenGiradaIS);
            }catch(Exception err){
                parametros.put("HUELLA_INSCRITO_DER", imagenHuellaDerechaInscrito);
            }
            
            imagenHuellaizquierdaInscrito = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_INSCRITO, true);
			
            try{
                BufferedImage imagen = ImageIO.read(imagenHuellaizquierdaInscrito); 
                BufferedImage imagenGirada = girarImagenALaIzquierda(imagen);
                InputStream imagenGiradaIS= convertirBufferedImageAInputStream(imagenGirada);
                parametros.put("HUELLA_INSCRITO_IZQ", imagenGiradaIS);
            }catch(Exception err){
                parametros.put("HUELLA_INSCRITO_IZQ", imagenHuellaizquierdaInscrito);
            }
			
            
            imagenPlantarInscrito = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_PLANTAR, IMPLICADO_EL_INSCRITO, false);
            parametros.put("PLANTAR_INSCRITO", imagenPlantarInscrito);
            
            imagenHuellaRuego = obtenerImagenFirmaRuego(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), TIPO_IMAGEN_HUELLA);
            if (imagenHuellaRuego != null) {
                cadenaHash += " Firma ruego: " + insertarHash(imagenHuellaRuego, TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), "FR", TIPO_IMAGEN_HUELLA, null);
            }
            imagenHuellaRuego = obtenerImagenFirmaRuego(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), TIPO_IMAGEN_HUELLA);
            parametros.put("HUELLA_RUEGO", imagenHuellaRuego);
            
            List<TableNotasBean> tableNotas;
            
            TableNotasBean tableNotasBean;
            JRBeanCollectionDataSource itemsJRBean;
            
            //Se establece la posicion de la firma en el pdf de acuerdo a la presencia de Firmante a Ruego
            if (existeNotas(cadenaNotas)) {
                imagenFirmaFuncionario = obtenerFirmaFuncionario();
                tableNotasBean = new TableNotasBean();
                tableNotas = new ArrayList<>();
                tableNotasBean.setName(cadenaNotas);

                parametros.remove("ItemDataSource");
                parametros.remove("FIRMA_FUNCIONARIO_AUTORIZA_FN");
                parametros.remove("FIRMA_FUNCIONARIO_AUTORIZA_LN");
                parametros.remove("TABLENOTAS_AUX");

                //Con Firmante a Ruego
                if (imagenHuellaRuego != null) {
                    if (isEnabledSpace(cadenaNotas.length(), 5, TIPO_REGISTRO_NACIMIENTO, Boolean.TRUE)) {
                        tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                    } else if (isEnabledSpace(cadenaNotas.length(), 7, TIPO_REGISTRO_NACIMIENTO, Boolean.TRUE)) {
                        tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                        parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                    } else {
                        parametros.put("FIRMA_FUNCIONARIO_AUTORIZA_FN", imagenFirmaFuncionario);
                        parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                    }
                    //Sin Firmante a Ruego
                } else if (isEnabledSpace(cadenaNotas.length(), 5, TIPO_REGISTRO_NACIMIENTO, Boolean.FALSE)) {
                    tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                } else if (isEnabledSpace(cadenaNotas.length(), 7, TIPO_REGISTRO_NACIMIENTO, Boolean.FALSE)) {
                    tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                    parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                } else {
                    parametros.put("FIRMA_FUNCIONARIO_AUTORIZA_LN", imagenFirmaFuncionario);
                    parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                }

                tableNotas.add(tableNotasBean);
                itemsJRBean = new JRBeanCollectionDataSource(tableNotas);
                parametros.put("ItemDataSource", itemsJRBean);
            }

            dificultadHuellaIzq = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_INSCRITO, true);
            if (dificultadHuellaIzq.isEmpty()) {
                parametros.put("DIF_HUELLA_IZQ", "");
            } else {
                parametros.put("DIF_HUELLA_IZQ", dificultadHuellaIzq);
            }

            dificultadHuellaDer = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_INSCRITO, false);
            if (dificultadHuellaDer.isEmpty()) {
                parametros.put("DIF_HUELLA_DER", "");
            } else {
                parametros.put("DIF_HUELLA_DER", dificultadHuellaDer);
            }

            dificultadPlantar = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_PLANTAR, IMPLICADO_EL_INSCRITO, false);
            if (dificultadPlantar.isEmpty()) {
                parametros.put("DIF_PLANTAR", "");
            } else {
                parametros.put("DIF_PLANTAR", dificultadPlantar);
            }

            JpaGenericController dao = new JpaGenericController(null);
            final EntityManager em = dao.getEntityManager();

            if (connection != null) {
                parametros.put(JRJpaQueryExecuterFactory.PARAMETER_JPA_ENTITY_MANAGER, em);
                String rutaReporte = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/FirmaCertificadoDigitalRCN2F.jasper");
                JasperPrint print = JasperFillManager.fillReport(rutaReporte, parametros, connection);

                //se crea el archivo PDF
                rutaAlmacenarPdf = PropertyGetter.getConfigProperty("RUTA_PDF_FIRMADO");
                //Si el folder de la oficina no existe, crearlo
                rutaAlmacenarPdf += rcn.getCodOficina().getCodOficina();
                File folder = new File(rutaAlmacenarPdf);
                if (folder.exists() == false) {
                    folder.mkdir();
                }
                //Si el folder del tipo de registro no existe, crearlo
                rutaAlmacenarPdf += "/RCN";
                folder = new File(rutaAlmacenarPdf);
                if (folder.exists() == false) {
                    folder.mkdir();
                }
                nombreArchivoPdf = rcn.getSerial() + "_" + DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "yyyyMMdd") + "_2F_SF.pdf";

                JRPdfExporter exporter = new JRPdfExporter();
                exporter.setParameter(JRExporterParameter.JASPER_PRINT, print);
                //exporter.setParameter(JRExporterParameter.OUTPUT_FILE, new File(rutaAlmacenarPdf + "/nopdfa_" + nombreArchivoPdf));
                exporter.setParameter(JRExporterParameter.OUTPUT_FILE, new File(rutaAlmacenarPdf + "/" + nombreArchivoPdf));
                exporter.exportReport();

                //convertorPdfA(rutaAlmacenarPdf, "nopdfa_" + nombreArchivoPdf, nombreArchivoPdf, cadenaHash, TIPO_REGISTRO_NACIMIENTO);
                //GENERAR pdf CON UN SOLO FOLIO
                imagenFirmaFuncionario = obtenerFirmaFuncionario();
                parametros.put("FIRMA_FUNCIONARIO_AUTORIZA", imagenFirmaFuncionario);
                imagenFirmaFuncionario = obtenerFirmaFuncionario();
                parametros.put("FIRMA_RECONOCIMIENTO", imagenFirmaFuncionario);

                if (rcn.getTipoDeclarante().toString().equals("N")) {
                    imagenFirmaDenunciante = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadDeclarante().getClaseDoc(), rcn.getNumDocIdentidadDeclarante(), TIPO_IMAGEN_FIRMA, IMPLICADO_DENUNCIANTE, false);
                    if (imagenFirmaDenunciante == null) {
                        imagenFirmaDenunciante = obtenerImagenFirmaRuego(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), TIPO_IMAGEN_FIRMA);
                    }

                    if (!rcn.getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                        imagenFirmaTestigo1 = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadTestigo1().getClaseDoc(), rcn.getNumDocIdentidadTestigo1(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO1, false);
                        if (imagenFirmaTestigo1 == null) {
                            imagenFirmaTestigo1 = obtenerImagenFirmaRuego(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), TIPO_IMAGEN_FIRMA);
                        }
                    }

                    if (!rcn.getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO"))) {
                        imagenFirmaTestigo2 = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadTestigo2().getClaseDoc(), rcn.getNumDocIdentidadTestigo2(), TIPO_IMAGEN_FIRMA, IMPLICADO_TESTIGO2, false);
                        if (imagenFirmaTestigo2 == null) {
                            imagenFirmaTestigo2 = obtenerImagenFirmaRuego(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), TIPO_IMAGEN_FIRMA);
                        }
                    }

                    if (rcn.getReconocimientoPaterno() != null) {
                        if (rcn.getReconocimientoPaterno().toString().equals("1") || rcn.getReconocimientoPaterno().toString().equals(PropertyGetter.getConfigProperty("EXTRAMATRIMONIAL_RECONOCIDO"))) {
                            imagenFirmaPadre = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadPadre().getClaseDoc(), rcn.getNumeroDocIdentidadPadre(), TIPO_IMAGEN_FIRMA, IMPLICADO_EL_PADRE, false);
                            if (imagenFirmaPadre == null) {
                                imagenFirmaPadre = obtenerImagenFirmaRuego(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), TIPO_IMAGEN_FIRMA);
                            }
                        }
                    }

                }
                parametros.put("FIRMA_DECLARANTE", imagenFirmaDenunciante);
                parametros.put("FIRMA_TESTIGO1", imagenFirmaTestigo1);
                parametros.put("FIRMA_TESTIGO2", imagenFirmaTestigo2);
                parametros.put("FIRMA_PADRE", imagenFirmaPadre);

                imagenHuellaDerechaInscrito = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_INSCRITO, false);
                try{
                    BufferedImage imagen = ImageIO.read(imagenHuellaDerechaInscrito); 
                    BufferedImage imagenGirada = girarImagenALaIzquierda(imagen);
                    InputStream imagenGiradaIS= convertirBufferedImageAInputStream(imagenGirada);
                    parametros.put("HUELLA_INSCRITO_DER", imagenGiradaIS);
                }catch(Exception err){
                    parametros.put("HUELLA_INSCRITO_DER", imagenHuellaDerechaInscrito);
                }
                
                imagenHuellaizquierdaInscrito = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_INSCRITO, true);
                try{
                    BufferedImage imagen = ImageIO.read(imagenHuellaizquierdaInscrito); 
                    BufferedImage imagenGirada = girarImagenALaIzquierda(imagen);
                    InputStream imagenGiradaIS= convertirBufferedImageAInputStream(imagenGirada);
                    parametros.put("HUELLA_INSCRITO_IZQ", imagenGiradaIS);
                }catch(Exception err){
                    parametros.put("HUELLA_INSCRITO_IZQ", imagenHuellaizquierdaInscrito);
                }

                imagenPlantarInscrito = obtenerImagenImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_PLANTAR, IMPLICADO_EL_INSCRITO, false);
                parametros.put("PLANTAR_INSCRITO", imagenPlantarInscrito);

                imagenHuellaRuego = obtenerImagenFirmaRuego(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), TIPO_IMAGEN_HUELLA);
                parametros.put("HUELLA_RUEGO", imagenHuellaRuego);

                //Se establece la posicion de la firma en el pdf de acuerdo a la presencia de Firmante a Ruego
                if (existeNotas(cadenaNotas)) {
                    imagenFirmaFuncionario = obtenerFirmaFuncionario();
                    tableNotasBean = new TableNotasBean();
                    tableNotas = new ArrayList<>();
                    tableNotasBean.setName(cadenaNotas);

                    parametros.remove("ItemDataSource");
                    parametros.remove("FIRMA_FUNCIONARIO_AUTORIZA_FN");
                    parametros.remove("FIRMA_FUNCIONARIO_AUTORIZA_LN");
                    parametros.remove("TABLENOTAS_AUX");

                    //Con Firmante a Ruego
                    if (imagenHuellaRuego != null) {
                        if (isEnabledSpace(cadenaNotas.length(), 5, TIPO_REGISTRO_NACIMIENTO, Boolean.TRUE)) {
                            tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                        } else if (isEnabledSpace(cadenaNotas.length(), 7, TIPO_REGISTRO_NACIMIENTO, Boolean.TRUE)) {
                            tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                            parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                        } else {
                            parametros.put("FIRMA_FUNCIONARIO_AUTORIZA_FN", imagenFirmaFuncionario);
                            parametros.put("TABLENOTAS_AUX", Boolean.FALSE);
                        }
                        //Sin Firmante a Ruego
                    } else if (isEnabledSpace(cadenaNotas.length(), 5, TIPO_REGISTRO_NACIMIENTO, Boolean.FALSE)) {
                        tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                    } else if (isEnabledSpace(cadenaNotas.length(), 7, TIPO_REGISTRO_NACIMIENTO, Boolean.FALSE)) {
                        tableNotasBean.setFirmaFuncionario(imagenFirmaFuncionario);
                        parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                    } else {
                        parametros.put("FIRMA_FUNCIONARIO_AUTORIZA_LN", imagenFirmaFuncionario);
                        parametros.put("TABLENOTAS_AUX", Boolean.TRUE);
                    }
                    tableNotas.add(tableNotasBean);
                    itemsJRBean = new JRBeanCollectionDataSource(tableNotas);
                    parametros.put("ItemDataSource", itemsJRBean);
                }

                dificultadHuellaIzq = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_INSCRITO, true);
                if (dificultadHuellaIzq.isEmpty()) {
                    parametros.put("DIF_HUELLA_IZQ", "");
                } else {
                    parametros.put("DIF_HUELLA_IZQ", dificultadHuellaIzq);
                }

                dificultadHuellaDer = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_HUELLA, IMPLICADO_EL_INSCRITO, false);
                if (dificultadHuellaDer.isEmpty()) {
                    parametros.put("DIF_HUELLA_DER", "");
                } else {
                    parametros.put("DIF_HUELLA_DER", dificultadHuellaDer);
                }

                dificultadPlantar = obtenerDificultadImplicado(TIPO_REGISTRO_NACIMIENTO, rcn.getIdRCN(), rcn.getClaseDocIdentidadInscrito().getClaseDoc(), rcn.getNumeroDocIdentidadInscrito(), TIPO_IMAGEN_PLANTAR, IMPLICADO_EL_INSCRITO, false);
                if (dificultadPlantar.isEmpty()) {
                    parametros.put("DIF_PLANTAR", "");
                } else {
                    parametros.put("DIF_PLANTAR", dificultadPlantar);
                }

                rutaReporte = FacesContext.getCurrentInstance().getExternalContext().getRealPath("/rpt/FirmaCertificadoDigitalRCN.jasper");
                print = JasperFillManager.fillReport(rutaReporte, parametros, connection);

                String nombreArchivo1f = rcn.getSerial() + "_" + DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "yyyyMMdd") + ".pdf";
                exporter = new JRPdfExporter();
                exporter.setParameter(JRExporterParameter.JASPER_PRINT, print);
                //exporter.setParameter(JRExporterParameter.OUTPUT_FILE, new File(rutaAlmacenarPdf + "/nopdfa_" + nombreArchivo1f));
                exporter.setParameter(JRExporterParameter.OUTPUT_FILE, new File(rutaAlmacenarPdf + "/" + nombreArchivo1f));
                exporter.exportReport();

                if (tipoFirma.equals("V")) {
                    LOG.log(Level.INFO, "Firma digital - {0} - generar RCN inicio", usuario.getLogin());
                    return firmarPdf(rutaAlmacenarPdf, nombreArchivoPdf);
                }
            }
            LOG.log(Level.INFO, "Firma digital - {0} - generar RCN fin", usuario.getLogin());
            return true;
        } catch (Exception e) {
            //HU-75: Se revierten los cambios hechos en el documento RCN, Serial, auditoria, NUIP entre otros
            deshacerCambiosRcn(rcn);
            deshacerSerial.deshacerCambiosSerial();  
            eliminarPdfRcx(rutaAlmacenarPdf, nombreArchivoPdf);            
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "firdig.error.gendocrcn", FacesMessage.SEVERITY_ERROR, e.getMessage());
            return false;
        }
    }

    /**
     * Insertar cadenas de seguridad en la base de datos
     *
     * @param imagen Imagen de donde se extrae la cadena de seguridad
     * @param tipoRcx Tipo de registro RCD, RCM, RCN
     * @param idRcx id del registro civil
     * @param implicado Tipo de implivado al que pertenece la imagen
     * @param tipoImagen Tipo de imagenh, Huella o Firma
     * @param dedo Número del dedo al cual pertenee la huella
     * @return Cadena de seguridad de la imagen
     */
    private String insertarHash(InputStream imagen, String tipoRcx, Integer idRcx, String implicado, String tipoImagen, Integer dedo) {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] buffer = IOUtils.toByteArray(imagen);
            int read = 0;
            while ((read = imagen.read(buffer)) > 0) {
                digest.update(buffer, 0, read);
            }
            byte[] md5sum = digest.digest();
            BigInteger bigInt = new BigInteger(1, md5sum);
            String cadenaHash = bigInt.toString(16);

            JpaGenericController<HashFirmaDigital> jpaHash = new JpaGenericController<>(HashFirmaDigital.class);
            HashFirmaDigital registroHash = new HashFirmaDigital();
            registroHash.setTipoRcx(tipoRcx);
            registroHash.setIdRcx(idRcx);
            registroHash.setImplicado(implicado);
            registroHash.setTipoImagen(tipoImagen);
            registroHash.setDedo(dedo);
            registroHash.setCadenaHash(cadenaHash);
            registroHash.setTemplate(toHexFromBytes(buffer));
            jpaHash.create(registroHash);
            return cadenaHash;
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "firdig.error.guardarhash", FacesMessage.SEVERITY_ERROR, e.getMessage());
            return "";
        }
    }

    /**
     * Obttener la cadena de bytes para representar la firma del funcionario en
     * el registro
     *
     * <p>
     * Modificacion</p>
     *
     * <p>
     * Ahora se valida el perfil asociado al rol y no el grupo</p>
     *
     * <p>
     * Jose Polo - 24/10/2018</p>
     *
     * @return Imagen de firma
     */
    public InputStream obtenerFirmaFuncionario() {
        JpaGenericController<Firmahuelladigital> jpaFirmahuelladigital = new JpaGenericController<>(Firmahuelladigital.class);
        String CodOficina;
        if (oficina.getCodOficinaAutoriza() != null && !oficina.getCodOficinaAutoriza().isEmpty()) {
            CodOficina = oficina.getCodOficinaAutoriza();
        } else {
            CodOficina = oficina.getCodOficina();
        }

        firmaFuncionario = jpaFirmahuelladigital.find("Firmahuelladigital.findByCodOficinaAndFirmaActAndFechaFinVacia",
                new String[]{"codOficina", "firmaActiva"}, CodOficina, "SI");
        if (firmaFuncionario == null) {
            return null;
        }

        if (perfil.equals(TIPO_PERFIL_FIRMA_DIGITAL)) {
            return obtenerImagen(firmaFuncionario.getIdCapturaFirma());
        } else {
            return null;
        }
    }
    
    /**
     * Obttener el nombre del funcionario funcionario en
     * el registro
     *
     *
     * <p>
     * Leonardo Herrera Rojas  - 12/09/2019</p>
     *
     * @return INombre del funcionario
     */
    public String obtenerNombreFuncionario() {
        JpaGenericController<Firmahuelladigital> jpaFirmahuelladigital = new JpaGenericController<>(Firmahuelladigital.class);
        String CodOficina;
        if (oficina.getCodOficinaAutoriza() != null && !oficina.getCodOficinaAutoriza().isEmpty()) {
            CodOficina = oficina.getCodOficinaAutoriza();
        } else {
            CodOficina = oficina.getCodOficina();
        }

        firmaFuncionario = jpaFirmahuelladigital.find("Firmahuelladigital.findByCodOficinaAndFirmaActAndFechaFinVacia",
                new String[]{"codOficina", "firmaActiva"}, CodOficina, "SI");
        if (firmaFuncionario == null) {
            return "";
        }

        String nombre = firmaFuncionario.getPrimerNombre() != null ? firmaFuncionario.getPrimerNombre() + " " : "";
        nombre += firmaFuncionario.getSegundoNombre() != null ? firmaFuncionario.getSegundoNombre() + " " : "";
        nombre += firmaFuncionario.getPrimerApellido() != null ? firmaFuncionario.getPrimerApellido() + " " : "";
        nombre += firmaFuncionario.getSegundoApellido() != null ? firmaFuncionario.getSegundoApellido() + " " : "";


        return nombre;

    }

    /**
     * Giardar la imagen del libro de varios n el archivo por lotes
     *
     * @param firmaDeclarante Imagen de firma
     * @param huellaDeclarante Imagen de huella
     * @param firmaAutorizado Firma del funconario
     * @param nombreFuncionario Nombre del funcionario que autoriza
     * @param serial Serial del RCx
     * @param fechaInscrpcion fecha de inscripción del RCx
     * @param tipoRegistro Tipo de registro RCD, RCM o RCN
     *
     * Modificado: Almacenar las firmas de funcionario y declarante y la huella
     * del declarante en la base de datos
     *
     * Leonardo Herrera Rojas - 01-09-2017
     */
    public void guardarImagenLibroVarios(InputStream firmaDeclarante, InputStream huellaDeclarante, InputStream firmaAutorizado, String nombreFuncionario, String serial, Date fechaInscrpcion, String tipoRegistro, String tipoDedo) {
        try {
            JpaGenericController<Capturafirmalibrovarios> jpaCaptura = new JpaGenericController<>(Capturafirmalibrovarios.class);
            Capturafirmalibrovarios captura = new Capturafirmalibrovarios();

            if (firmaAutorizado != null) {
                captura.setFirmaResponsable(IOUtils.toByteArray(firmaAutorizado));
            }
            if (firmaDeclarante != null) {
                captura.setFirmaDeclarante(IOUtils.toByteArray(firmaDeclarante));
            }
            if (huellaDeclarante != null) {
                captura.setHuellaDeclarante(IOUtils.toByteArray(huellaDeclarante));
            }
            captura.setTipoRegistro(tipoRegistro);
            captura.setSerial(serial);
            captura.setFechaInscripcion(fechaInscrpcion);
            captura.setFechaCarga(new Date());
            //captura.setNombreArchivo("miArchivo.dat");
            captura.setDedoDeclarante(tipoDedo);
            jpaCaptura.create(captura);

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "firdig.error.guardarlibro", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    /**
     * Obtener la cadena de bytes de la firma, huella digital o huella plantar
     * de los implicados en el registro civil
     *
     * @param tipoRcx Tipo de registro RCD, RCM o RCN
     * @param idRcx Id del registro
     * @param claseDoc Clase de doucmento de identidad
     * @param numDoc Número de documento
     * @param tipoImagen Tipo de imagen firma o huella
     * @param tipoImplicado Tipo de impplicado
     * @param huellaIzquierda Obtener huella izquierda
     *
     * @return Imagen con firma o huella del implicado
     */
    public InputStream obtenerImagenImplicado(String tipoRcx, Integer idRcx, String claseDoc, String numDoc, String tipoImagen, String tipoImplicado, Boolean huellaIzquierda) {
        numDoc = numDoc == null ? "" : numDoc;
        JpaGenericController<Firmahuellaimplicados> jpaImplicado = new JpaGenericController<>(Firmahuellaimplicados.class);
        Firmahuellaimplicados implicado = jpaImplicado.find("Firmahuellaimplicados.findByTipoImplicadoRcx",
                new String[]{"claseDoc", "numDoc", "tipoRcx", "idRcx", "implicado"},
                claseDoc, numDoc, tipoRcx, idRcx, tipoImplicado);

        if (implicado == null) {
            return null;
        }

        if (tipoImagen.equals(TIPO_IMAGEN_FIRMA)) {
            return obtenerImagen(implicado.getFirmaImagen());
        }

        if (tipoImagen.equals(TIPO_IMAGEN_PLANTAR)) {
            return obtenerImagen(implicado.getPlantarImagen());
        }

        if (tipoImagen.equals(TIPO_IMAGEN_HUELLA)) {
            if (huellaIzquierda) {
                return obtenerImagen(implicado.getHuellaImagenIzq());
            } else {
                return obtenerImagen(implicado.getHuellaImagen());
            }
        }

        return null;
    }
    
    public String obtenertipoDedoImplicado(String tipoRcx, Integer idRcx, String claseDoc, String numDoc, String tipoImagen, String tipoImplicado, Boolean huellaIzquierda) {
        numDoc = numDoc == null ? "" : numDoc;
        JpaGenericController<Firmahuellaimplicados> jpaImplicado = new JpaGenericController<>(Firmahuellaimplicados.class);
        Firmahuellaimplicados implicado = jpaImplicado.find("Firmahuellaimplicados.findByTipoImplicadoRcx",
                new String[]{"claseDoc", "numDoc", "tipoRcx", "idRcx", "implicado"},
                claseDoc, numDoc, tipoRcx, idRcx, tipoImplicado);

        if (implicado == null) {
            return "";
        }

        if (tipoImagen.equals(TIPO_IMAGEN_HUELLA)) {
            if (huellaIzquierda) {
                return obtenerTipoDedo(implicado.getHuellaImagenIzq());
            } else {
                return obtenerTipoDedo(implicado.getHuellaImagen());
            }
        }

        return null;
    }

    /**
     * Obtener el dato del tipo de dificultad tecnica presentada al momento de
     * capturar la imagen de un implicado en el registro
     *
     * @param tipoRcx Tipo de registro RCD, RCM o RCN
     * @param idRcx Id del registro
     * @param claseDoc Clase de doucmento de identidad
     * @param numDoc Número de documento
     * @param tipoImagen Tipo de imagen firma o huella
     * @param tipoImplicado Tipo de impplicado
     * @param huellaIzquierda Obtener huella izquierda
     *
     * @return Cadena con texto de dificultad técnica
     */
    public String obtenerDificultadImplicado(String tipoRcx, Integer idRcx, String claseDoc, String numDoc, String tipoImagen, String tipoImplicado, Boolean huellaIzquierda) {
        numDoc = numDoc == null ? "" : numDoc;
        JpaGenericController<Firmahuellaimplicados> jpaImplicado = new JpaGenericController<>(Firmahuellaimplicados.class);
        Firmahuellaimplicados implicado = jpaImplicado.find("Firmahuellaimplicados.findByTipoImplicadoRcx",
                new String[]{"claseDoc", "numDoc", "tipoRcx", "idRcx", "implicado"},
                claseDoc, numDoc, tipoRcx, idRcx, tipoImplicado);

        if (implicado == null) {
            return "";
        }

        if (tipoImagen.equals(TIPO_IMAGEN_FIRMA)) {
            return implicado.getDificultadFirma() != null ? implicado.getDificultadFirma() : "";
        }

        if (tipoImagen.equals(TIPO_IMAGEN_PLANTAR)) {
            return implicado.getDificultadPlantar() != null ? implicado.getDificultadPlantar() : "";
        }

        if (tipoImagen.equals(TIPO_IMAGEN_HUELLA)) {
            if (huellaIzquierda) {
                return implicado.getDificultadHuellaIzq() != null ? implicado.getDificultadHuellaIzq() : "";
            } else {
                return implicado.getDificultadHuella() != null ? implicado.getDificultadHuella() : "";
            }
        }

        return "";
    }

    /**
     * Obtener la imagen de la firma cuando existe firmante a ruego en el
     * registro
     *
     * @param tipoRcx Tipo de registro RCD, RCM o RCN
     * @param idRcx Id del registro
     * @param tipoImagen Tipo de imageh firma o huella
     *
     * @return Imagen del firmante a ruego
     */
    public InputStream obtenerImagenFirmaRuego(String tipoRcx, Integer idRcx, String tipoImagen) {
        JpaGenericController<Firmahuellaimplicados> jpaImplicado = new JpaGenericController<>(Firmahuellaimplicados.class);
        Firmahuellaimplicados implicado = jpaImplicado.find("Firmahuellaimplicados.findByImplicadoRuego",
                new String[]{"tipoRcx", "idRcx"},
                tipoRcx, idRcx, true);

        if (implicado == null) {
            return null;
        }

        if (tipoImagen.equals(TIPO_IMAGEN_FIRMA)) {
            return obtenerImagen(implicado.getFirmaImagen());
        }

        if (tipoImagen.equals(TIPO_IMAGEN_PLANTAR)) {
            return obtenerImagen(implicado.getPlantarImagen());
        }

        if (tipoImagen.equals(TIPO_IMAGEN_HUELLA)) {
            return obtenerImagen(implicado.getHuellaImagen());
        }

        return null;
    }

    /**
     * Obtener información personal del firmante a ruego
     *
     * @param tipoRcx Tipo de registro RCD, RCM o RCN
     * @param idRcx Id del registro
     * @return
     */
    public String obtenerInfoFirmaRuego(String tipoRcx, Integer idRcx) {
        JpaGenericController<Firmahuellaimplicados> jpaImplicado = new JpaGenericController<>(Firmahuellaimplicados.class);
        Firmahuellaimplicados implicado = jpaImplicado.find("Firmahuellaimplicados.findByImplicadoRuego",
                new String[]{"tipoRcx", "idRcx"},
                tipoRcx, idRcx, true);

        if (implicado == null) {
            return "";
        }

        implicado.setSegundoNombre(implicado.getSegundoNombre() != null ? implicado.getSegundoNombre() : "");
        implicado.setSegundoApellido(implicado.getSegundoApellido() != null ? implicado.getSegundoApellido() : "");
        return "HUELLA DE FIRMA A RUEGO: "
                + implicado.getClaseDocumento() + " "
                + implicado.getDocumentoIdentidad() + " "
                + implicado.getPrimerNombre() + " "
                + implicado.getSegundoNombre() + " "
                + implicado.getPrimerApellido() + " "
                + implicado.getSegundoApellido() + " "
                + implicado.getDomicilio();
    }

    /**
     * Extraer del archivo por lotes la representación de una firma o huella
     *
     * @param idImagen c´pdigo de la imágen
     * @return Cadena de la imágen
     *
     * Modificado: obtener las imágenes de los implicados directamente de la
     * columna imagen en la tabla capturaFirmaHuellaDigital.
     *
     * Leonardo Herrera Rojas - 01-09-2017
     */
    private InputStream obtenerImagen(Integer idImagen) {
        JpaGenericController<Capturafirmahuelladigital> jpaCaptura = new JpaGenericController<>(Capturafirmahuelladigital.class);
        Capturafirmahuelladigital captura = jpaCaptura.find("Capturafirmahuelladigital.findByIdImagenFirmaHuellaDigital",
                new String[]{"idImagenFirmaHuellaDigital"}, idImagen);

        if (captura == null) {
            return null;
        }

        byte[] fileBytes = captura.getImagen();
        InputStream inputStreamImagen = new ByteArrayInputStream(fileBytes);
        return inputStreamImagen;
    }
    
    /**
     * Obteter el tipo de dedo de ina imagen de huella
     * 
     * @param idImagen
     * @return Descripción del tipo de dedo
     * 
     * Leonardo Herrera Rojas - 01-09-2019
     */
    private String obtenerTipoDedo(Integer idImagen) {
        String[] dedoLista = TIPO_DEDO.split(";");
        JpaGenericController<Capturafirmahuelladigital> jpaCaptura = new JpaGenericController<>(Capturafirmahuelladigital.class);
        Capturafirmahuelladigital captura = jpaCaptura.find(
                "Capturafirmahuelladigital.findByIdImagenFirmaHuellaDigital",
                new String[]{"idImagenFirmaHuellaDigital"}, 
                idImagen
        );

        if (captura == null) {
            return "";
        }
        
        if (captura.getImagen() != null) {
            if (captura.getDedo() != null) {
                return dedoLista[captura.getDedo()];
            } else {
                return "";
            }
        } else {
            return "";
        }
    }

    /**
     * Reemplazar descripción de la cadena de notas del registro
     *
     * @param notas
     * @return
     */
    public String obtenerParametroNotasJasper(List<Notas> notas) {
        if (notas != null) {
            String idioma = (String) getFromSession("language");
            if (idioma == null || idioma.isEmpty()) {
                idioma = PropertyGetter.getConfigProperty("IDIOMA_BASE");
            }

            // Notas que se mostraran en el reporte
            String cadenaNotas = NotaParser.obtenerNotasString(notas);
            Map<String, String> aReemplazar = new HashMap<>();
            aReemplazar.put(MENSAJES.getString("rercd.label.otrocom"), "OTRO");
            aReemplazar.put(MENSAJES.getString("rercd.label.otrmotre"), "OTRO MR");
            String notasString = NotaParser.reemplazarDescripcionNotas(cadenaNotas, aReemplazar);
            return notasString;
        }
        return "";
    }

    /**
     * calcular la edad de una persona a partir de su fecha de nacimiento
     *
     * @param fechaNac Fecha de Nacimiento debe tener el formato dd/MM/yyyy
     * @return Edad en años
     *
     * Fecha Creación: 25/02/2016
     */
    public int edad(String fechaNac) {     //fecha_nac 
        Date fechaActual = new Date();
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
        String hoy = formato.format(fechaActual);
        String[] dat1 = fechaNac.split("/");
        String[] dat2 = hoy.split("/");
        int anos = Integer.parseInt(dat2[2]) - Integer.parseInt(dat1[2]);
        int mes = Integer.parseInt(dat2[1]) - Integer.parseInt(dat1[1]);
        if (mes < 0) {
            anos = anos - 1;
        } else if (mes == 0) {
            int dia = Integer.parseInt(dat2[0]) - Integer.parseInt(dat1[0]);
            if (dia > 0) {
                anos = anos - 1;
            }
        }
        return anos;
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

        if (valor != null && valor.matches("\\d+")) {
            str = new BigInteger(valor).toString();
        }

        return str;
    }

    /**
     * Convertir cadena hexadecimal una cadena de bytes
     *
     * @param bytes
     * @return
     */
    private static String toHexFromBytes(final byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return ("");
        }

        // there are 2 hex digits per byte
        StringBuilder hexBuffer = new StringBuilder(bytes.length * 2);

        // for each byte, convert it to hex and append it to the buffer
        for (int i = 0; i < bytes.length; i++) {
            hexBuffer.append(toHexFromByte(bytes[i]));
        }

        return (hexBuffer.toString());
    }

    /**
     * Convertir cadena hexadecimal una cadena de bytes
     *
     * @param b
     * @return
     */
    private static String toHexFromByte(final byte b) {
        String[] hexSymbols = {"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "a", "b", "c", "d", "e", "f"};
        byte leftSymbol = (byte) ((b >>> 4) & 0x0f);
        byte rightSymbol = (byte) (b & 0x0f);

        return (hexSymbols[leftSymbol] + hexSymbols[rightSymbol]);
    }

    /**
     *
     * <p>
     * Complementa los códigos según su longitud de la base de datos y lo
     * retorna a la creación de la ruta física de los archivos.
     * <br>Fecha de creación: 23/02/2016</p>
     *
     * @param codigo código a convertir
     * @param digitos digitod a relanar
     * @param relleno
     * @param izquierda
     * @return Cadena ajustada con ceros a la izquierda
     *
     * @author Jaime Aguilar
     */
    public String ajustarLongitud(String codigo, Integer digitos, String relleno, Boolean izquierda) {

        Integer longitud = digitos - codigo.length();
        String complemento = "";

        for (int i = 0; i < longitud; i++) {
            complemento = complemento + relleno;
        }

        if (izquierda) {
            codigo = complemento + codigo;
        } else {
            codigo = codigo + complemento;
        }

        return codigo;
    }

    /**
     * <p>
     * <p>
     * Valida si existe espacio suficiente para visualizar la firma del
     * autorizado en la seccion de Notas
     * <br>Fecha de creación: 25/10/2016</p>
     *
     * @param longitudNota longitud de nota que se visualizara en el reporte
     * @param numLinea numero de linea segun tipo RCX
     * @param tipoRcx tipo RCX
     * @param firmanteRuego indicador de existencia de firmante a ruego
     *
     * @author Jaime Aguilar
     * @return <tt>true</tt> si la longitud de la notas es menor o igual que
     * formula aplicada en el metodo; caso contrario <tt>false</tt>.
     */
    public boolean isEnabledSpace(int longitudNota, int numLinea, String tipoRcx, boolean firmanteRuego) {
        int porcentajeError = 5;    //Porcentaje promedio establecido en base a casos de prueba
        int caracterLinea;          //Numero caracteres por linea segun el caso de firmante a ruego
        int maxCaracterPermitido;   //Cantidad de caracteres permitido para visualizar la firma del autorizado

        caracterLinea = firmanteRuego ? 95 : 107;
        maxCaracterPermitido = (caracterLinea - porcentajeError) * numLinea;

        return (longitudNota <= maxCaracterPermitido);
    }

    /**
     * <p>
     * Determina si existe Informacion de Notas y de Firma Ruego
     * <br>Fecha de creación: 10/11/2016</p>
     *
     * @param notas Cadena de Notas
     * @return <tt>Verdadero</tt> si y solo si el prametro de entrada no
     * coincide con el patron establecido
     *
     * @author Jaime Aguilar
     */
    public boolean existeNotas(String notas) {
        Pattern pat = Pattern.compile("^\\s|^<br>.*");
        Matcher mat = pat.matcher(notas);
        return (!Utilidades.isEmptyOrNullable(notas) && !mat.find());

    }

    /**
     * <p>
     * Busca la imagen antecedente correspondiente al registro civil
     * <br>Fecha de creación: 12/12/2016</p>
     *
     * @author Jaime Aguilar
     *
     * Modificado: unificar los procesos de presentación de las imágenes
     * anecedentes vinculadas desde la web y desde la app
     * 
    * Leonardo Herrera Rojas - 22-08-2019
     */
    public void consultarImagen() {
        if (LOG.isLoggable(Level.INFO)) {
            LOG.info("*** consultarImagen *** ");
            LOG.log(Level.INFO, "IdRcx = {0}", String.valueOf(rcxActual.getId()));
            LOG.log(Level.INFO, "TipoRcx = {0}", String.valueOf(rcxActual.getTipoRegistro()));
        }

        DocumentoAntecedente docAntecedente;
        docAntecedente = antecedenteRcxService.cargarArchivoAsociado(rcxActual.getId(), rcxActual.getTipoRegistro());
        if (docAntecedente != null) {
            descDocAntecedente = Utilidades.isEmptyOrNullable(docAntecedente.getTipoDocAntecedente().getDescripcion()) ? "---" : docAntecedente.getTipoDocAntecedente().getDescripcion();
            verAntecedente = true;
            //RequestContext.getCurrentInstance().execute("PF('dlgImgTransf').show();");
        } else {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "aimg.noEncontrada.rcx", FacesMessage.SEVERITY_ERROR, "");

        }

        LOG.log(Level.INFO, "Doumento Antecedente {0}", docAntecedente);
    }

    public void cerrarAntecedente() {
        verAntecedente = false;
    }
    
    /**
     * Valida el operador de firma digital seleccionado.
     */
    public void seleccionOperadorFirmaDigital() {
        if (this.operadorFirma != null && !this.operadorFirma.trim().isEmpty()) {
            this.validarCertificadoFirmaDigital = PropertyGetter.getConfigProperty("FIRMA_DIGITAL_CERTICAMARA").equalsIgnoreCase(this.operadorFirma);
        }
    }

    /**
     * Mensajes al usuario
     *
     * @return
     */
    public String getMensaje() {
        return mensaje;
    }

    /**
     * Mensajes al usuario
     *
     * @param mensaje
     */
    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    /**
     * Estado del proceso
     *
     * @return
     */
    public String getProceso() {
        return proceso;
    }

    /**
     * Estado del proceso
     *
     * @param proceso
     */
    public void setProceso(String proceso) {
        this.proceso = proceso;
    }

    /**
     * Lista de registros civiles
     *
     * @return
     */
    public List<RcXDataModel> getListaRcx() {
        return listaRcx;
    }

    /**
     * Lista de registros civiles
     *
     * @param listaRcx
     */
    public void setListaRcx(List<RcXDataModel> listaRcx) {
        this.listaRcx = listaRcx;
    }

    /**
     * Registro seleccionado
     *
     * @return
     */
    public List<RcXDataModel> getRcxSeleccionados() {
        return rcxSeleccionados;
    }

    /**
     * Registro seleccionado
     *
     * @param rcxSeleccionados
     */
    public void setRcxSeleccionados(List<RcXDataModel> rcxSeleccionados) {
        this.rcxSeleccionados = rcxSeleccionados;
    }

    /**
     * Registro que está siendo procesado
     *
     * @return
     */
    public RcXDataModel getRcxActual() {
        return rcxActual;
    }

    /**
     * Registro que está siendo procesado
     *
     * @param rcxActual
     */
    public void setRcxActual(RcXDataModel rcxActual) {
        this.rcxActual = rcxActual;
    }

    /**
     * Acepta contenido del registro
     *
     * @return
     */
    public String getAceptarContenido() {
        return aceptarContenido;
    }

    /**
     * Acepta contenido del registro
     *
     * @param aceptarContenido
     */
    public void setAceptarContenido(String aceptarContenido) {
        this.aceptarContenido = aceptarContenido;
    }

    /**
     * Continuar con el proceso de firma
     *
     * @return
     */
    public Boolean getContinuarFirma() {
        return continuarFirma;
    }

    /**
     * Continuar con el proceso de firma
     *
     * @param continuarFirma
     */
    public void setContinuarFirma(Boolean continuarFirma) {
        this.continuarFirma = continuarFirma;
    }

    /**
     * Información del libro de varios
     *
     * @return
     */
    public LibroVarios getLibroVarios() {
        return libroVarios;
    }

    /**
     * Información del libro de varios
     *
     * @param libroVarios
     */
    public void setLibroVarios(LibroVarios libroVarios) {
        this.libroVarios = libroVarios;
    }

    /**
     * Lista de hijos legítimos
     *
     * @return
     */
    public List<HijoLegitimo> getListaHijoLegitimo() {
        return listaHijoLegitimo;
    }

    /**
     * Lista de hijos legítimos
     *
     * @param listaHijoLegitimo
     */
    public void setListaHijoLegitimo(List<HijoLegitimo> listaHijoLegitimo) {
        this.listaHijoLegitimo = listaHijoLegitimo;
    }

    /**
     * Observacion adicional a la firma del registro
     *
     * @return
     */
    public String getObservacionFirmaDigital() {
        return observacionFirmaDigital;
    }

    /**
     * Observacion adicional a la firma del registro
     *
     * @param observacionFirmaDigital
     */
    public void setObservacionFirmaDigital(String observacionFirmaDigital) {
        this.observacionFirmaDigital = observacionFirmaDigital;
    }

    /**
     * Constructor de reportes
     *
     * @return
     */
    public JasperBean getJasperBean() {
        return jasperBean;
    }

    /**
     * Constructor de reportes
     *
     * @param jasperBean
     */
    public void setJasperBean(JasperBean jasperBean) {
        this.jasperBean = jasperBean;
    }

    /**
     * Generador de seriales para el registro civil
     *
     * @return
     */
    public SerialRcxDigitalBean getSerialRcxDigitalBean() {
        return serialRcxDigitalBean;
    }

    /**
     * Generador de seriales para el registro civil
     *
     * @param serialRcxDigitalBean
     */
    public void setSerialRcxDigitalBean(SerialRcxDigitalBean serialRcxDigitalBean) {
        this.serialRcxDigitalBean = serialRcxDigitalBean;
    }

    /**
     * Constructor de reportes en pantalla
     *
     * @return
     */
    public String getPdfDinamico() {
        return pdfDinamico;
    }

    /**
     * Constructor de reportes en pantalla
     *
     * @param pdfDinamico
     */
    public void setPdfDinamico(String pdfDinamico) {
        this.pdfDinamico = pdfDinamico;
    }

    /**
     * Imagen del documento antecedente
     *
     * @return
     */
    public String getImagenAntecedentes() {
        return imagenAntecedentes;
    }

    /**
     * Imagen del documento antecedente
     *
     * @param imagenAntecedentes
     */
    public void setImagenAntecedentes(String imagenAntecedentes) {
        this.imagenAntecedentes = imagenAntecedentes;
    }

    /**
     * Firma del funcionario que autoriza
     *
     * @return
     */
    public Firmahuelladigital getFirmaFuncionario() {
        return firmaFuncionario;
    }

    /**
     * Firma del funcionario que autoriza
     *
     * @param firmaFuncionario
     */
    public void setFirmaFuncionario(Firmahuelladigital firmaFuncionario) {
        this.firmaFuncionario = firmaFuncionario;
    }

    /**
     * Descripcion del documento antecedente
     *
     * @return
     */
    public String getDescDocAntecedente() {
        return descDocAntecedente;
    }

    /**
     * Descripcion del documento antecedente
     *
     * @param descDocAntecedente
     */
    public void setDescDocAntecedente(String descDocAntecedente) {
        this.descDocAntecedente = descDocAntecedente;
    }

    /**
     * Consulta de doucmento antecedente
     *
     * @return
     */
    public CtrlAsociarAntecedenteRcx getAntecedenteRcxService() {
        return antecedenteRcxService;
    }

    /**
     * Consulta de doucmento antecedente
     *
     * @param antecedenteRcxService
     */
    public void setAntecedenteRcxService(CtrlAsociarAntecedenteRcx antecedenteRcxService) {
        this.antecedenteRcxService = antecedenteRcxService;
    }

    /**
     * Oficina del firmante
     *
     * @return
     */
    public Oficina getOficina() {
        return oficina;
    }

    /**
     * Oficina del firmante
     *
     * @param oficina
     */
    public void setOficina(Oficina oficina) {
        this.oficina = oficina;
    }

    /**
     * Presentar acta complementaria
     *
     * @return
     */
    public Boolean getPresentarActa() {
        return presentarActa;
    }

    /**
     * Presentar acta complementaria
     *
     * @param presentarActa
     */
    public void setPresentarActa(Boolean presentarActa) {
        this.presentarActa = presentarActa;
    }

    /**
     * Información de acta complementaria
     *
     * @return
     */
    public Actacomplementaria getActaComplementaria() {
        return actaComplementaria;
    }

    /**
     * Información de acta complementaria
     *
     * @param actaComplementaria
     */
    public void setActaComplementaria(Actacomplementaria actaComplementaria) {
        this.actaComplementaria = actaComplementaria;
    }

    public boolean isHabilitarFirma() {
        return habilitarFirma;
    }

    public void setHabilitarFirma(boolean habilitarFirma) {
        this.habilitarFirma = habilitarFirma;
    }

    public Boolean getVerAntecedente() {
        return verAntecedente;
    }

    public void setVerAntecedente(Boolean verAntecedente) {
        this.verAntecedente = verAntecedente;
    }

    public String getPdfDinamicoActa() {
        return pdfDinamicoActa;
    }

    public void setPdfDinamicoActa(String pdfDinamicoActa) {
        this.pdfDinamicoActa = pdfDinamicoActa;
    }

    public String getUsuarioCert() {
        return usuarioCert;
    }

    public void setUsuarioCert(String usuarioCert) {
        this.usuarioCert = usuarioCert;
    }

    public String getClaveCert() {
        return claveCert;
    }

    public void setClaveCert(String claveCert) {
        this.claveCert = claveCert;
    }

    public List<Certificado> getListaCertificados() {
        return listaCertificados;
    }

    public void setListaCertificados(List<Certificado> listaCertificados) {
        this.listaCertificados = listaCertificados;
    }

    public Certificado getCertificado() {
        return certificado;
    }

    public void setCertificado(Certificado certificado) {
        this.certificado = certificado;
    }

    public String getIdCert() {
        return idCert;
    }

    public void setIdCert(String idCert) {
        this.idCert = idCert;
    }

    public String getPdfDinamicoLibroVarios() {
        return pdfDinamicoLibroVarios;
    }

    public void setPdfDinamicoLibroVarios(String pdfDinamicoLibroVarios) {
        this.pdfDinamicoLibroVarios = pdfDinamicoLibroVarios;
    }

    public String getPresentarConfirmacion() {
        return presentarConfirmacion;
    }

    public void setPresentarConfirmacion(String presentarConfirmacion) {
        this.presentarConfirmacion = presentarConfirmacion;
    }

    public String getTipoFirma() {
        return tipoFirma;
    }

    public void setTipoFirma(String tipoFirma) {
        this.tipoFirma = tipoFirma;
    }
    
    public List<SgrCatalogo> getOperadoresFirmaDigital() {
        return operadoresFirmaDigital;
    }

    public String getOperadorFirma() {
        return operadorFirma;
    }

    public void setOperadorFirma(String operadorFirma) {
        this.operadorFirma = operadorFirma;
    }

    public boolean isValidarCertificadoFirmaDigital() {
        return validarCertificadoFirmaDigital;
    }
    
    /**
     * Método que reemplaza el parametro de serialesSirc y nuipSirc en el mensaje de finalización de firma
     * @param tipoFirma  mensaje (fÃ­sico o virtual)
     * @param serialesSirc Listado de rangos de seriales SIRC
     * @param nuipsSirc listado de nuip SIRC
     * @return mensaje con informaciÃ³n de seriales y nuip encontrados en SIRC
     */
    public String getMensajeFinalizar(String tipoFirma,  Map<String,Map<BigInteger,BigInteger>> serialesSirc, Map<BigInteger, BigInteger> nuipsSirc){
        String msg = null;

        //Se obtienen los valores según el tipo de firma
        if(tipoFirma.equals("F")){
            msg = PropertyGetter.getLanguegeProperty("firdig.label.validacionSirc.okfisico");
        } else if(tipoFirma.equals("V")) {
            msg = PropertyGetter.getLanguegeProperty("firdig.label.validacionSirc.okvirtual");
        }
        
        //Recupera el segmento del mensaje de rangos usados en SIRC
        String msgValidacionSirc = this.getMensajeValidacionSirc(serialesSirc, nuipsSirc);
        msg = msg.replace("@mensajeValidacionSirc", msgValidacionSirc);

        msg = msg.replace("@mensajeFinal", this.getMensajeValidacionSircPluralSingular(this.mensaje));

        return msg.replaceAll("\\s\\s+", " ");
    }

    /**
     * Método que retorna el mensaje en la vista
     * @param tipoFirma
     * @return Mensaje con seriales sin usar
     */
    public String getMensajesFinalizarEnVista(String tipoFirma){
        this.ctrlAsignarNUIP = CtrlAsignarNUIP.getAsignacionNuip();
        return this.getMensajeFinalizar(
                tipoFirma, 
                this.serialRcxDigitalBean.getListaRangosSerialesSirc(this.serialRcxDigitalBean.getSerialesSirc()), 
                this.ctrlAsignarNUIP.getListaRangosNuipEnSirc(this.listaNuipSirc));
    }
    
    /**
     * Obtiene el nombre del funcionario asociado a la oficina.
     * 
     * <p>Jose Polo - 28-10-2019</p>
     * 
     * @param codOficina el codigo de la oficina a consultar.
     * @return El nombre completo del funcionario asociado a la autoriza.
     */
    public String obtenerNombreFuncionario(String codOficina) {
        JpaGenericController<Firmahuelladigital> jpaFirmahuelladigital = new JpaGenericController<>(Firmahuelladigital.class);
        JpaGenericController<Oficina> jpaOficina = new JpaGenericController<>(Oficina.class);

        Firmahuelladigital firmahuelladigital = jpaFirmahuelladigital.find("Firmahuelladigital.findByCodOficinaAndFirmaActAndFechaFinVacia",
                new String[]{"codOficina", "firmaActiva"}, codOficina, "SI");
        Oficina oficina = jpaOficina.find("Oficina.findByCodOficina", new String[]{"codOficina"},codOficina);
        
        if (firmahuelladigital == null) {
            return null;
        }
        
        return firmahuelladigital.getPrimerNombre()
            + (firmahuelladigital.getSegundoNombre() != null && !firmahuelladigital.getSegundoNombre().trim().isEmpty() ? " " + firmahuelladigital.getSegundoNombre().trim() : "")
            + " " + firmahuelladigital.getPrimerApellido()
            + (firmahuelladigital.getSegundoApellido() != null && !firmahuelladigital.getSegundoApellido().trim().isEmpty() ? " " + firmahuelladigital.getSegundoApellido().trim() : "");        
    }
    
    // Método para girar la imagen a la izquierda
    public static BufferedImage girarImagenALaIzquierda(BufferedImage imagen) {
        int ancho = imagen.getWidth();
        int alto = imagen.getHeight();

        BufferedImage imagenGirada = new BufferedImage(alto, ancho, imagen.getType());

        for (int i = 0; i < ancho; i++) {
            for (int j = 0; j < alto; j++) {
                imagenGirada.setRGB(j, ancho - 1 - i, imagen.getRGB(i, j));
            }
        }

        return imagenGirada;
    }

    // Método para convertir BufferedImage a InputStream
    public static InputStream convertirBufferedImageAInputStream(BufferedImage imagen) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ImageIO.write(imagen, "jpg", outputStream);
        return new ByteArrayInputStream(outputStream.toByteArray());
    }
}
