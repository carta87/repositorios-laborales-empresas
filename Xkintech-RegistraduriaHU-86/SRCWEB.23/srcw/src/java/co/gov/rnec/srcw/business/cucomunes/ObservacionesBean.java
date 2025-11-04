/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.cucomunes;

// <editor-fold desc="Importar Paquetes" defaultstate="collapsed">
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.CamposRCX;
import co.gov.rnec.srcw.model.Observaciones;
import co.gov.rnec.srcw.model.ObservacionesRCD;
import co.gov.rnec.srcw.model.ObservacionesRCM;
import co.gov.rnec.srcw.model.Rcm;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import org.hibernate.Hibernate;
import org.primefaces.context.RequestContext;
import org.primefaces.event.SelectEvent;
// </editor-fold>

/**
 *
 * @author Henry
 */
@ManagedBean(name = "observacionesBean")
@ViewScoped
public class ObservacionesBean implements Serializable {

    // <editor-fold desc="Declarar Variables" defaultstate="collapsed">
    /**
     * DAO que realiza consultas sobre la tabla observaciones
     */
    private JpaGenericController<Observaciones> daoObservaciones;

    /**
     * DAO que realiza consultas sobre la tabla CamposRCX
     */
    private JpaGenericController<CamposRCX> daoCamposRCX;

    /**
     * DAO que realiza la persistencia de RCD
     */
    private JpaGenericController<ObservacionesRCD> daoObservacionesRCD;

    /**
     * DAO que realiza la persistencia de RCM
     */
    private JpaGenericController<ObservacionesRCM> daoObservacionesRCM;

    /**
     * La fecha actual del sistema
     */
    private Date fechaActual;

    /**
     * Lista que contiente las observaciones disponibles
     */
    private List<Observaciones> observacionesList;
    // </editor-fold>

    // <editor-fold desc="Declarar Variables RCD" defaultstate="collapsed">
    /**
     * Hace referencia al codigo del campo RCD (tabla CamposRCX) seleccionado
     */
    private Integer codigoCampoRCDSeleccionado;

    /**
     * Lista que contiente las observaciones seleccionadas para el registro
     */
    private List<ObservacionesRCD> observacionesRCDList;

    /**
     * Lista con las observaciones que pueden ser seleccionadas para un campo
     */
    private List<ObservacionesRCD> observacionesRCDPorCampoList;

    /**
     * Lista con las observaciones seleccionadas para un campo especifico
     */
    private List<ObservacionesRCD> observacionesRCDPorCampoSeleccionadasList;
    // </editor-fold>

    // <editor-fold desc="Declarar Variables RCM" defaultstate="collapsed">
    /**
     * Hace referencia al codigo del campo RCM (tabla CamposRCX) seleccionado
     */
    private Integer codigoCampoRCMSeleccionado;

    /**
     * Lista que contiente las observaciones seleccionadas para el registro
     */
    private List<ObservacionesRCM> observacionesRCMList;

    /**
     * Lista con las observaciones que pueden ser seleccionadas para un campo
     */
    private List<ObservacionesRCM> observacionesRCMPorCampoList;

    /**
     * Lista con las observaciones seleccionadas para un campo especifico
     */
    private List<ObservacionesRCM> observacionesRCMPorCampoSeleccionadasList;
    /**
     * Variable para las fechas de la observacion
     */
    private Date fechaInscripcionObservacion;
    // </editor-fold>

    // <editor-fold desc="Declarar Properties Observaciones" defaultstate="collapsed">
    private final String OBSERVACIONES_DOCUMENTO_ANTECEDENTE_NO_IDONEO = PropertyGetter.getConfigProperty("OBSERVACIONES_DOCUMENTO_ANTECEDENTE_NO_IDONEO");
    private final String OBSERVACIONES_ENMENDADURA_SIN_NOTA_DE_SALVEDAD = PropertyGetter.getConfigProperty("OBSERVACIONES_ENMENDADURA_SIN_NOTA_DE_SALVEDAD");
    private final String OBSERVACIONES_FALTA_DILIGENCIAR_CASILLA_SEXO_DEL_INSCRITO = PropertyGetter.getConfigProperty("OBSERVACIONES_FALTA_DILIGENCIAR_CASILLA_SEXO_DEL_INSCRITO");
    private final String OBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_EN_NOTA = PropertyGetter.getConfigProperty("OBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_EN_NOTA");
    private final String OBSERVACIONES_FALTA_FECHA_INSCRIPCION = PropertyGetter.getConfigProperty("OBSERVACIONES_FALTA_FECHA_INSCRIPCION");
    private final String OBSERVACIONES_FALTA_FIRMA_DECLARANTE = PropertyGetter.getConfigProperty("OBSERVACIONES_FALTA_FIRMA_DECLARANTE");
    private final String OBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_QUE_AUTORIZA_EL_REGISTRO = PropertyGetter.getConfigProperty("OBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_QUE_AUTORIZA_EL_REGISTRO");
    private final String OBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_1 = PropertyGetter.getConfigProperty("OBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_1");
    private final String OBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_2 = PropertyGetter.getConfigProperty("OBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_2");
    private final String OBSERVACIONES_FECHA_ACTO_HECHO_INVALIDA = PropertyGetter.getConfigProperty("OBSERVACIONES_FECHA_ACTO_HECHO_INVALIDA");
    private final String OBSERVACIONES_FECHA_INSCRIPCION_ANTERIOR_ACTO_HECHO = PropertyGetter.getConfigProperty("OBSERVACIONES_FECHA_INSCRIPCION_ANTERIOR_ACTO_HECHO");
    private final String OBSERVACIONES_FECHA_INSCRIPCION_INVALIDA = PropertyGetter.getConfigProperty("OBSERVACIONES_FECHA_INSCRIPCION_INVALIDA");
    private final String OBSERVACIONES_FIRMA_DEL_FUNCIONARIO_NO_AUTORIZADO = PropertyGetter.getConfigProperty("OBSERVACIONES_FIRMA_DEL_FUNCIONARIO_NO_AUTORIZADO");
    private final String OBSERVACIONES_IDENTIFICACION_DEL_DECLARANTE_NO_IDONEA = PropertyGetter.getConfigProperty("OBSERVACIONES_IDENTIFICACION_DEL_DECLARANTE_NO_IDONEA");
    private final String OBSERVACIONES_IDENTIFICACION_DEL_TESTIGO_NO_IDONEA = PropertyGetter.getConfigProperty("OBSERVACIONES_IDENTIFICACION_DEL_TESTIGO_NO_IDONEA");
    private final String OBSERVACIONES_INCONSISTENCIA_ENTRE_CASILLA_Y_LETRAS_DE_SEXO_DEL_INSCRITO = PropertyGetter.getConfigProperty("OBSERVACIONES_INCONSISTENCIA_ENTRE_CASILLA_Y_LETRAS_DE_SEXO_DEL_INSCRITO");
    private final String OBSERVACIONES_INDICACION_DE_TOMO_Y_FOLIO_PARA_SERIAL_INTERNO = PropertyGetter.getConfigProperty("OBSERVACIONES_INDICACION_DE_TOMO_Y_FOLIO_PARA_SERIAL_INTERNO");
    private final String OBSERVACIONES_FALTAN_NOMBRES_APELLIDOS_INSCRITO = PropertyGetter.getConfigProperty("OBSERVACIONES_FALTAN_NOMBRES_APELLIDOS_INSCRITO");
    private final String OBSERVACIONES_OTRO_COMENTARIO = PropertyGetter.getConfigProperty("OBSERVACIONES_OTRO_(COMENTARIO)");
    private final String OBSERVACIONES_CAMPOS_DEL_REGISTRO_ILEGIBLES = PropertyGetter.getConfigProperty("OBSERVACIONES_CAMPO(S)_DEL_REGISTRO_ILEGIBLE(S)");
    private final String OBSERVACIONES_OTRO_COMENTARIO_SIN_ANOMALIA = PropertyGetter.getConfigProperty("OBSERVACIONES_OTRO_(COMENTARIO_SIN_ANOMALIA)");
    private final String OBSERVACIONES_FALTAN_DATOS_DE_LA_OFICINA_DE_REGISTRO = PropertyGetter.getConfigProperty("OBSERVACIONES_FALTAN_DATOS_DE_LA_OFICINA_DE_REGISTRO");
    private final String OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA = PropertyGetter.getConfigProperty("OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA");
    private final String OBSERVACIONES_EL_DIFUNTO_FIGURA_COMO_ACTOR_EN_ESTE_REGISTRO_CIVIL = PropertyGetter.getConfigProperty("OBSERVACIONES_EL_DIFUNTO_FIGURA_COMO_ACTOR_EN_ESTE_REGISTRO_CIVIL");
    private final String OBSERVACIONES_NUIP_ALFANUMERICO_MAL_ASIGNADO = PropertyGetter.getConfigProperty("OBSERVACIONES_NUIP_ALFANUMERICO_MAL_ASIGNADO");
    // </editor-fold>

    // <editor-fold desc="Declarar Properties Campos RCD" defaultstate="collapsed">
    private final String CAMPO_RCD_SERIAL = PropertyGetter.getConfigProperty("CAMPO_RCD_SERIAL");
    private final String CAMPO_RCD_FECHA_INSRIPCION = PropertyGetter.getConfigProperty("CAMPO_RCD_FECHA_INSRIPCION");
    private final String CAMPO_RCD_CLASE_DOCUMENTO_FALLECIDO = PropertyGetter.getConfigProperty("CAMPO_RCD_CLASE_DOCUMENTO_FALLECIDO");
    private final String CAMPO_RCD_NUMERO_DOCUMENTO_FALLECIDO = PropertyGetter.getConfigProperty("CAMPO_RCD_NUMERO_DOCUMENTO_FALLECIDO");
    private final String CAMPO_RCD_APELLIDO1_INSCRITO = PropertyGetter.getConfigProperty("CAMPO_RCD_APELLIDO1_INSCRITO");
    private final String CAMPO_RCD_PARTICULA_FALLECIDO = PropertyGetter.getConfigProperty("CAMPO_RCD_PARTICULA_FALLECIDO");
    private final String CAMPO_RCD_APELLIDO2_FALLECIDO = PropertyGetter.getConfigProperty("CAMPO_RCD_APELLIDO2_FALLECIDO");
    private final String CAMPO_RCD_NOMBRE1_FALLECIDO = PropertyGetter.getConfigProperty("CAMPO_RCD_NOMBRE1_FALLECIDO");
    private final String CAMPO_RCD_NOMBRE2_FALLECIDO = PropertyGetter.getConfigProperty("CAMPO_RCD_NOMBRE2_FALLECIDO");
    private final String CAMPO_RCD_COD_OFICINA_RCD = PropertyGetter.getConfigProperty("CAMPO_RCD_COD_OFICINA_RCD");
    private final String CAMPO_RCD_SEXO = PropertyGetter.getConfigProperty("CAMPO_RCD_SEXO");
    private final String CAMPO_RCD_NOMBRES_INSPECTOR = PropertyGetter.getConfigProperty("CAMPO_RCD_NOMBRES_INSPECTOR");
    private final String CAMPO_RCD_TIPO_DECLARANTE = PropertyGetter.getConfigProperty("CAMPO_RCD_TIPO_DECLARANTE");
    private final String CAMPO_RCD_TIPO_DECLARANTE_JURIDICO = PropertyGetter.getConfigProperty("CAMPO_RCD_TIPO_DECLARANTE_JURIDICO");
    private final String CAMPO_RCD_CLASE_DOC_IDENTIDAD_DENUNCIANTE = PropertyGetter.getConfigProperty("CAMPO_RCD_CLASE_DOC_IDENTIDAD_DENUNCIANTE");
    private final String CAMPO_RCD_NUM_DOC_IDENTIDAD_DENUNCIANTE = PropertyGetter.getConfigProperty("CAMPO_RCD_NUM_DOC_IDENTIDAD_DENUNCIANTE");
    private final String CAMPO_RCD_APELLIDO1_DENUNCIANTE = PropertyGetter.getConfigProperty("CAMPO_RCD_APELLIDO1_DENUNCIANTE");
    private final String CAMPO_RCD_APELLIDO2_DENUNCIANTE = PropertyGetter.getConfigProperty("CAMPO_RCD_APELLIDO2_DENUNCIANTE");
    private final String CAMPO_RCD_PARTICULA_DENUNCIANTE = PropertyGetter.getConfigProperty("CAMPO_RCD_PARTICULA_DENUNCIANTE");
    private final String CAMPO_RCD_PAIS_DEFUNCION = PropertyGetter.getConfigProperty("CAMPO_RCD_PAIS_DEFUNCION");
    private final String CAMPO_RCD_DEPTO_DEFUNCION = PropertyGetter.getConfigProperty("CAMPO_RCD_DEPTO_DEFUNCION");
    private final String CAMPO_RCD_MPIO_DEFUNCION = PropertyGetter.getConfigProperty("CAMPO_RCD_MPIO_DEFUNCION");
    private final String CAMPO_RCD_CORREG_DEFUNCION = PropertyGetter.getConfigProperty("CAMPO_RCD_CORREG_DEFUNCION");
    private final String CAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO1 = PropertyGetter.getConfigProperty("CAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO1");
    private final String CAMPO_RCD_CLASE_DOC_IDENTIDAD_TESTIGO1 = PropertyGetter.getConfigProperty("CAMPO_RCD_CLASE_DOC_IDENTIDAD_TESTIGO1");
    private final String CAMPO_RCD_APELLIDO1_TESTIGO1 = PropertyGetter.getConfigProperty("CAMPO_RCD_APELLIDO1_TESTIGO1");
    private final String CAMPO_RCD_APELLIDO2_TESTIGO1 = PropertyGetter.getConfigProperty("CAMPO_RCD_APELLIDO2_TESTIGO1");
    private final String CAMPO_RCD_JUZGADO = PropertyGetter.getConfigProperty("CAMPO_RCD_JUZGADO");
    private final String CAMPO_RCD_FECHA_SENTENCIA = PropertyGetter.getConfigProperty("CAMPO_RCD_FECHA_SENTENCIA");
    private final String CAMPO_RCD_CARGO_FUNCIONARIO = PropertyGetter.getConfigProperty("CAMPO_RCD_CARGO_FUNCIONARIO");
    private final String CAMPO_RCD_PARTICULA_TESTIGO1 = PropertyGetter.getConfigProperty("CAMPO_RCD_PARTICULA_TESTIGO1");
    private final String CAMPO_RCD_NOMBRES_FUNCIONARIO = PropertyGetter.getConfigProperty("CAMPO_RCD_NOMBRES_FUNCIONARIO");
    private final String CAMPO_RCD_CARGO_INSPECTOR = PropertyGetter.getConfigProperty("CAMPO_RCD_CARGO_INSPECTOR");
    private final String CAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO2 = PropertyGetter.getConfigProperty("CAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO2");
    private final String CAMPO_RCD_CLASE_DOC_IDENTIDAD_TESTIGO2 = PropertyGetter.getConfigProperty("CAMPO_RCD_CLASE_DOC_IDENTIDAD_TESTIGO2");
    private final String CAMPO_RCD_APELLIDO1_TESTIGO2 = PropertyGetter.getConfigProperty("CAMPO_RCD_APELLIDO1_TESTIGO2");
    private final String CAMPO_RCD_FECHA_DEFUNCION = PropertyGetter.getConfigProperty("CAMPO_RCD_FECHA_DEFUNCION");
    private final String CAMPO_RCD_HORA_DEFUNCION = PropertyGetter.getConfigProperty("CAMPO_RCD_HORA_DEFUNCION");
    private final String CAMPO_RCD_APELLIDO2_TESTIGO2 = PropertyGetter.getConfigProperty("CAMPO_RCD_APELLIDO2_TESTIGO2");
    private final String CAMPO_RCD_PARTICULA_TESTIGO2 = PropertyGetter.getConfigProperty("CAMPO_RCD_PARTICULA_TESTIGO2");
    private final String CAMPO_RCD_NOMBRE1_DENUNCIANTE = PropertyGetter.getConfigProperty("CAMPO_RCD_NOMBRE1_DENUNCIANTE");
    private final String CAMPO_RCD_NOMBRE2_DENUNCIANTE = PropertyGetter.getConfigProperty("CAMPO_RCD_NOMBRE2_DENUNCIANTE");
    private final String CAMPO_RCD_NOMBRES_FUNCIONARIO_AUTORIZA = PropertyGetter.getConfigProperty("CAMPO_RCD_NOMBRES_FUNCIONARIO_AUTORIZA");
    private final String CAMPO_RCD_DOC_ANTECEDENTE = PropertyGetter.getConfigProperty("CAMPO_RCD_DOC_ANTECEDENTE");
    private final String CAMPO_RCD_NOMBRE1_TESTIGO1 = PropertyGetter.getConfigProperty("CAMPO_RCD_NOMBRE1_TESTIGO1");
    private final String CAMPO_RCD_NOMBRE2_TESTIGO1 = PropertyGetter.getConfigProperty("CAMPO_RCD_NOMBRE2_TESTIGO1");
    private final String CAMPO_RCD_NOTAS = PropertyGetter.getConfigProperty("CAMPO_RCD_NOTAS");
    private final String CAMPO_RCD_NOTAS_IRG = PropertyGetter.getConfigProperty("CAMPO_RCD_NOTAS_IRG");
    private final String CAMPO_RCD_NOMBRE1_TESTIGO2 = PropertyGetter.getConfigProperty("CAMPO_RCD_NOMBRE1_TESTIGO2");
    private final String CAMPO_RCD_NOMBRE2_TESTIGO2 = PropertyGetter.getConfigProperty("CAMPO_RCD_NOMBRE2_TESTIGO2");
    private final String CAMPO_RCD_TIPO_EVENTO_RCX = PropertyGetter.getConfigProperty("CAMPO_RCD_TIPO_EVENTO_RCX");
    private final String CAMPO_RCD_ESTADO_PROCESO = PropertyGetter.getConfigProperty("CAMPO_RCD_ESTADO_PROCESO");
    private final String CAMPO_RCD_NUM_CERTIFICADO_DEFUNCION = PropertyGetter.getConfigProperty("CAMPO_RCD_NUM_CERTIFICADO_DEFUNCION");
    private final String CAMPO_RCD_ID_RCD = PropertyGetter.getConfigProperty("CAMPO_RCD_ID_RCD");
    private final String CAMPO_RCD_IMAGEN = PropertyGetter.getConfigProperty("CAMPO_RCD_IMAGEN");
    private final String CAMPO_RCD_LOTE = PropertyGetter.getConfigProperty("CAMPO_RCD_LOTE");
    private final String CAMPO_RCD_FECHA_DIGITALIZACION = PropertyGetter.getConfigProperty("CAMPO_RCD_FECHA_DIGITALIZACION");
    private final String CAMPO_RCD_USUARIO_IMAGEN = PropertyGetter.getConfigProperty("CAMPO_RCD_USUARIO_IMAGEN");
    private final String CAMPO_RCD_TOMO = PropertyGetter.getConfigProperty("CAMPO_RCD_TOMO");
    private final String CAMPO_RCD_FOLIO = PropertyGetter.getConfigProperty("CAMPO_RCD_FOLIO");
    // </editor-fold> 

    // <editor-fold desc="Declarar Properties Campos RCN" defaultstate="collapsed">
    private final String CAMPO_RCN_SERIAL = PropertyGetter.getConfigProperty("CAMPO_RCN_SERIAL");
    private final String CAMPO_RCN_FECHA_INSRIPCION = PropertyGetter.getConfigProperty("CAMPO_RCN_FECHA_INSRIPCION");
    private final String CAMPO_RCN_COD_OFICINA = PropertyGetter.getConfigProperty("CAMPO_RCN_COD_OFICINA");
    private final String CAMPO_RCN_CLASE_DOC_IDENTIDAD_INSCRITO = PropertyGetter.getConfigProperty("CAMPO_RCN_CLASE_DOC_IDENTIDAD_INSCRITO");
    private final String CAMPO_RCN_NUMERO_DOC_IDENTIDAD_INSCRTO = PropertyGetter.getConfigProperty("CAMPO_RCN_NUMERO_DOC_IDENTIDAD_INSCRTO");
    private final String CAMPO_RCN_PRIMER_APELLIDO_INSCRITO = PropertyGetter.getConfigProperty("CAMPO_RCN_PRIMER_APELLIDO_INSCRITO");
    private final String CAMPO_RCN_SEGUNDO_APELLIDO_INSCRITO = PropertyGetter.getConfigProperty("CAMPO_RCN_SEGUNDO_APELLIDO_INSCRITO");
    private final String CAMPO_RCN_PRIMER_NOMBRE_INSCRITO = PropertyGetter.getConfigProperty("CAMPO_RCN_PRIMER_NOMBRE_INSCRITO");
    private final String CAMPO_RCN_SEGUNDO_NOMBRE_INSCRITO = PropertyGetter.getConfigProperty("CAMPO_RCN_SEGUNDO_NOMBRE_INSCRITO");
    private final String CAMPO_RCN_PARTICULA_INSCRITO = PropertyGetter.getConfigProperty("CAMPO_RCN_PARTICULA_INSCRITO");
    private final String CAMPO_RCN_SEXO = PropertyGetter.getConfigProperty("CAMPO_RCN_SEXO");
    private final String CAMPO_RCN_GRUPO_SANGUINEO = PropertyGetter.getConfigProperty("CAMPO_RCN_GRUPO_SANGUINEO");
    private final String CAMPO_RCN_FACTOR_RH = PropertyGetter.getConfigProperty("CAMPO_RCN_FACTOR_RH");
    private final String CAMPO_RCN_FECHA_DE_NACIMIENTO = PropertyGetter.getConfigProperty("CAMPO_RCN_FECHA_DE_NACIMIENTO");
    private final String CAMPO_RCN_PAIS_NACIMIENTO_INSCRITO = PropertyGetter.getConfigProperty("CAMPO_RCN_PAIS_NACIMIENTO_INSCRITO");
    private final String CAMPO_RCN_DEPTO_NACIMIENTO_INSCRITO = PropertyGetter.getConfigProperty("CAMPO_RCN_DEPTO_NACIMIENTO_INSCRITO");
    private final String CAMPO_RCN_MPIO_NACIMIENTO_INSCRITO = PropertyGetter.getConfigProperty("CAMPO_RCN_MPIO_NACIMIENTO_INSCRITO");
    private final String CAMPO_RCN_CORREG_NACIMIENTO_INSCRITO = PropertyGetter.getConfigProperty("CAMPO_RCN_CORREG_NACIMIENTO_INSCRITO");
    private final String CAMPO_RCN_CLASE_DOC_IDENTIDAD_MADRE = PropertyGetter.getConfigProperty("CAMPO_RCN_CLASE_DOC_IDENTIDAD_MADRE");
    private final String CAMPO_RCN_NUM_DOC_IDENTIDAD_MADRE = PropertyGetter.getConfigProperty("CAMPO_RCN_NUM_DOC_IDENTIDAD_MADRE");
    private final String CAMPO_RCN_PRIMER_APELLIDO_MADRE = PropertyGetter.getConfigProperty("CAMPO_RCN_PRIMER_APELLIDO_MADRE");
    private final String CAMPO_RCN_SEGUNDO_APELLIDO_MADRE = PropertyGetter.getConfigProperty("CAMPO_RCN_SEGUNDO_APELLIDO_MADRE");
    private final String CAMPO_RCN_PRIMER_NOMBRE_MADRE = PropertyGetter.getConfigProperty("CAMPO_RCN_PRIMER_NOMBRE_MADRE");
    private final String CAMPO_RCN_SEGUNDO_NOMBRE_MADRE = PropertyGetter.getConfigProperty("CAMPO_RCN_SEGUNDO_NOMBRE_MADRE");
    private final String CAMPO_RCN_PARTICULA_MADRE = PropertyGetter.getConfigProperty("CAMPO_RCN_PARTICULA_MADRE");
    private final String CAMPO_RCN_CLASE_DOC_IDENTIDAD_PADRE = PropertyGetter.getConfigProperty("CAMPO_RCN_CLASE_DOC_IDENTIDAD_PADRE");
    private final String CAMPO_RCN_NUMERO_DOC_IDENTIDAD_PADRE = PropertyGetter.getConfigProperty("CAMPO_RCN_NUMERO_DOC_IDENTIDAD_PADRE");
    private final String CAMPO_RCN_PRIMER_APELLIDO_PADRE = PropertyGetter.getConfigProperty("CAMPO_RCN_PRIMER_APELLIDO_PADRE");
    private final String CAMPO_RCN_SEGUNDO_APELLIDO_PADRE = PropertyGetter.getConfigProperty("CAMPO_RCN_SEGUNDO_APELLIDO_PADRE");
    private final String CAMPO_RCN_PRIMER_NOMBRE_PADRE = PropertyGetter.getConfigProperty("CAMPO_RCN_PRIMER_NOMBRE_PADRE");
    private final String CAMPO_RCN_SEGUNDO_NOMBRE_PADRE = PropertyGetter.getConfigProperty("CAMPO_RCN_SEGUNDO_NOMBRE_PADRE");
    private final String CAMPO_RCN_TIPO_DECLARANTE = PropertyGetter.getConfigProperty("CAMPO_RCN_TIPO_DECLARANTE");
    private final String CAMPO_RCN_TIPO_DECLARANTE_JURIDICO = PropertyGetter.getConfigProperty("CAMPO_RCN_TIPO_DECLARANTE_JURIDICO");
    private final String CAMPO_RCN_CLASE_DOC_IDENTIDAD_DECLARANTE = PropertyGetter.getConfigProperty("CAMPO_RCN_CLASE_DOC_IDENTIDAD_DECLARANTE");
    private final String CAMPO_RCN_NUM_DOC_IDENTIDAD_DECLARANTE = PropertyGetter.getConfigProperty("CAMPO_RCN_NUM_DOC_IDENTIDAD_DECLARANTE");
    private final String CAMPO_RCN_PRIMER_APELLIDO_DENUNCIANTE = PropertyGetter.getConfigProperty("CAMPO_RCN_PRIMER_APELLIDO_DENUNCIANTE");
    private final String CAMPO_RCN_SEGUNDO_APELLIDO_DENUNCIANTE = PropertyGetter.getConfigProperty("CAMPO_RCN_SEGUNDO_APELLIDO_DENUNCIANTE");
    private final String CAMPO_RCN_PRIMER_NOMBRE_DENUNCIANTE = PropertyGetter.getConfigProperty("CAMPO_RCN_PRIMER_NOMBRE_DENUNCIANTE");
    private final String CAMPO_RCN_SEGUNDO_NOMBRE_DENUNCIANTE = PropertyGetter.getConfigProperty("CAMPO_RCN_SEGUNDO_NOMBRE_DENUNCIANTE");
    private final String CAMPO_RCN_PARTICULA_DENUNCIANTE = PropertyGetter.getConfigProperty("CAMPO_RCN_PARTICULA_DENUNCIANTE");
    private final String CAMPO_RCN_CLASE_DOC_IDENTIDAD_TESTIGO1 = PropertyGetter.getConfigProperty("CAMPO_RCN_CLASE_DOC_IDENTIDAD_TESTIGO1");
    private final String CAMPO_RCN_NUM_DOC_IDENTIDAD_TESTIGO1 = PropertyGetter.getConfigProperty("CAMPO_RCN_NUM_DOC_IDENTIDAD_TESTIGO1");
    private final String CAMPO_RCN_PRIMER_APELLIDO_TESTIGO1 = PropertyGetter.getConfigProperty("CAMPO_RCN_PRIMER_APELLIDO_TESTIGO1");
    private final String CAMPO_RCN_SEGUNDO_APELLIDO_TESTIGO1 = PropertyGetter.getConfigProperty("CAMPO_RCN_SEGUNDO_APELLIDO_TESTIGO1");
    private final String CAMPO_RCN_PRIMER_NOMBRE_TESTIGO1 = PropertyGetter.getConfigProperty("CAMPO_RCN_PRIMER_NOMBRE_TESTIGO1");
    private final String CAMPO_RCN_SEGUNDO_NOMBRE_TESTIGO1 = PropertyGetter.getConfigProperty("CAMPO_RCN_SEGUNDO_NOMBRE_TESTIGO1");
    private final String CAMPO_RCN_PARTICULA_TESTIGO1 = PropertyGetter.getConfigProperty("CAMPO_RCN_PARTICULA_TESTIGO1");
    private final String CAMPO_RCN_CLASE_DOC_IDENTIDAD_TESTIGO2 = PropertyGetter.getConfigProperty("CAMPO_RCN_CLASE_DOC_IDENTIDAD_TESTIGO2");
    private final String CAMPO_RCN_NUM_DOC_IDENTIDAD_TESTIGO2 = PropertyGetter.getConfigProperty("CAMPO_RCN_NUM_DOC_IDENTIDAD_TESTIGO2");
    private final String CAMPO_RCN_PRIMER_APELLIDO_TESTIGO2 = PropertyGetter.getConfigProperty("CAMPO_RCN_PRIMER_APELLIDO_TESTIGO2");
    private final String CAMPO_RCN_SEGUNDO_APELLIDO_TESTIGO2 = PropertyGetter.getConfigProperty("CAMPO_RCN_SEGUNDO_APELLIDO_TESTIGO2");
    private final String CAMPO_RCN_PRIMER_NOMBRE_TESTIGO2 = PropertyGetter.getConfigProperty("CAMPO_RCN_PRIMER_NOMBRE_TESTIGO2");
    private final String CAMPO_RCN_SEGUNDO_NOMBRE_TESTIGO2 = PropertyGetter.getConfigProperty("CAMPO_RCN_SEGUNDO_NOMBRE_TESTIGO2");
    private final String CAMPO_RCN_PARTICULA_TESTIGO2 = PropertyGetter.getConfigProperty("CAMPO_RCN_PARTICULA_TESTIGO2");
    private final String CAMPO_RCN_PRIMERA_NACIONALIDAD_MADRE = PropertyGetter.getConfigProperty("CAMPO_RCN_PRIMERA_NACIONALIDAD_MADRE");
    private final String CAMPO_RCN_SEGUNDA_NACIONALIDAD_MADRE = PropertyGetter.getConfigProperty("CAMPO_RCN_SEGUNDA_NACIONALIDAD_MADRE");
    private final String CAMPO_RCN_PRIMERA_NACIONALIDAD_PADRE = PropertyGetter.getConfigProperty("CAMPO_RCN_PRIMERA_NACIONALIDAD_PADRE");
    private final String CAMPO_RCN_SEGUNDA_NACIONALIDAD_PADRE = PropertyGetter.getConfigProperty("CAMPO_RCN_SEGUNDA_NACIONALIDAD_PADRE");
    private final String CAMPO_RCN_TIPO_FILIACION = PropertyGetter.getConfigProperty("CAMPO_RCN_TIPO_FILIACION");
    private final String CAMPO_RCN_DOC_ANTECEDENTE = PropertyGetter.getConfigProperty("CAMPO_RCN_DOC_ANTECEDENTE");
    private final String CAMPO_RCN_NUM_CERTIFICADO_NACIDO_VIVO = PropertyGetter.getConfigProperty("CAMPO_RCN_NUM_CERTIFICADO_NACIDO_VIVO");
    private final String CAMPO_RCN_RECONOCIMIENTO_PATERNO = PropertyGetter.getConfigProperty("CAMPO_RCN_RECONOCIMIENTO_PATERNO");
    private final String CAMPO_RCN_NOMBRE_FUNCIONARIO_AUTORIZA = PropertyGetter.getConfigProperty("CAMPO_RCN_NOMBRE_FUNCIONARIO_AUTORIZA");
    private final String CAMPO_RCN_NOTAS = PropertyGetter.getConfigProperty("CAMPO_RCN_NOTAS");
    private final String CAMPO_RCN_NOTAS_IRG = PropertyGetter.getConfigProperty("CAMPO_RCN_NOTAS_IRG");
    private final String CAMPO_RCN_PRIMERA_NACIONALIDAD_INSCRITO = PropertyGetter.getConfigProperty("CAMPO_RCN_PRIMERA_NACIONALIDAD_INSCRITO");
    private final String CAMPO_RCN_SEGUNDA_NACIONALIDAD_INSCRITO = PropertyGetter.getConfigProperty("CAMPO_RCN_SEGUNDA_NACIONALIDAD_INSCRITO");
    //private final String CAMPO_RCN_HORA_DE_NACIMIENTO = PropertyGetter.getConfigProperty("CAMPO_RCN_HORA_DE_NACIMIENTO ");
    private final String CAMPO_RCN_TIPO_EVENTO_RCX = PropertyGetter.getConfigProperty("CAMPO_RCN_TIPO_EVENTO_RCX");
    private final String CAMPO_RCN_ESTADO_PROCESO = PropertyGetter.getConfigProperty("CAMPO_RCN_ESTADO_PROCESO");
    private final String CAMPO_RCN_ID_RCD = PropertyGetter.getConfigProperty("CAMPO_RCN_ID_RCD");
    private final String CAMPO_RCN_IMAGEN = PropertyGetter.getConfigProperty("CAMPO_RCN_IMAGEN");
    private final String CAMPO_RCN_LOTE = PropertyGetter.getConfigProperty("CAMPO_RCN_LOTE");
    private final String CAMPO_RCN_FECHA_DIGITALIZACION = PropertyGetter.getConfigProperty("CAMPO_RCN_FECHA_DIGITALIZACION");
    private final String CAMPO_RCN_USUARIO_IMAGEN = PropertyGetter.getConfigProperty("CAMPO_RCN_USUARIO_IMAGEN");
    private final String CAMPO_RCN_TOMO = PropertyGetter.getConfigProperty("CAMPO_RCN_TOMO");
    private final String CAMPO_RCN_FOLIO = PropertyGetter.getConfigProperty("CAMPO_RCN_FOLIO");
    private final String CAMPO_RCN_OTRO_DOC_IDENTIDAD_INSCRTO = PropertyGetter.getConfigProperty("CAMPO_RCN_OTRO_DOC_IDENTIDAD_INSCRTO");
    // </editor-fold>    

    // <editor-fold desc="Declarar Properties Campos RCM" defaultstate="collapsed">
    private final String CAMPO_RCM_SERIAL = PropertyGetter.getConfigProperty("CAMPO_RCM_SERIAL");
    private final String CAMPO_RCM_FECHA_INSCRIPCION = PropertyGetter.getConfigProperty("CAMPO_RCM_FECHA_INSCRIPCION");
    private final String CAMPO_RCM_CODIGO_OFICINA_RCM = PropertyGetter.getConfigProperty("CAMPO_RCM_CODIGO_OFICINA_RCM");
    private final String CAMPO_RCM_PAIS_CELEBRACION = PropertyGetter.getConfigProperty("CAMPO_RCM_PAIS_CELEBRACION");
    private final String CAMPO_RCM_DPTO_CELEBRACION = PropertyGetter.getConfigProperty("CAMPO_RCM_DPTO_CELEBRACION");
    private final String CAMPO_RCM_MPIO_CELEBRACION = PropertyGetter.getConfigProperty("CAMPO_RCM_MPIO_CELEBRACION");
    private final String CAMPO_RCM_FECHA_CELEBRACION_MATRIMONIO = PropertyGetter.getConfigProperty("CAMPO_RCM_FECHA_CELEBRACION_MATRIMONIO");
    private final String CAMPO_RCM_CLASE_ENTIDAD_QUE_ACREDITA_MATRIMONIO = PropertyGetter.getConfigProperty("CAMPO_RCM_CLASE_ENTIDAD_QUE_ACREDITA_MATRIMONIO");
    private final String CAMPO_RCM_ENTIDAD_QUE_ACREDITA = PropertyGetter.getConfigProperty("CAMPO_RCM_ENTIDAD_QUE_ACREDITA");
    private final String CAMPO_RCM_OTRA = PropertyGetter.getConfigProperty("CAMPO_RCM_OTRA");
    private final String CAMPO_RCM_PRIMER_APELLIDO_CONTRAYENTE = PropertyGetter.getConfigProperty("CAMPO_RCM_PRIMER_APELLIDO_CONTRAYENTE");
    private final String CAMPO_RCM_SEGUNDO_APELLIDO_CONTRAYENTE = PropertyGetter.getConfigProperty("CAMPO_RCM_SEGUNDO_APELLIDO_CONTRAYENTE");
    private final String CAMPO_RCM_PRIMER_NOMBRE_CONTRAYENTE = PropertyGetter.getConfigProperty("CAMPO_RCM_PRIMER_NOMBRE_CONTRAYENTE");
    private final String CAMPO_RCM_SEGUNDO_NOMBRE_CONTRAYENTE = PropertyGetter.getConfigProperty("CAMPO_RCM_SEGUNDO_NOMBRE_CONTRAYENTE");
    private final String CAMPO_RCM_CLASE_DOC_CONTRAYENTE = PropertyGetter.getConfigProperty("CAMPO_RCM_CLASE_DOC_CONTRAYENTE");
    private final String CAMPO_RCM_NUM_DOC_CONTRAYENTE = PropertyGetter.getConfigProperty("CAMPO_RCM_NUM_DOC_CONTRAYENTE");
    private final String CAMPO_RCM_PRIMER_APELLIDO_DE_LA_CONTRAYENTE = PropertyGetter.getConfigProperty("CAMPO_RCM_PRIMER_APELLIDO_DE_LA_CONTRAYENTE");
    private final String CAMPO_RCM_SEGUNDO_APELLIDO_DE_LA_CONTRAYENTE = PropertyGetter.getConfigProperty("CAMPO_RCM_SEGUNDO_APELLIDO_DE_LA_CONTRAYENTE");
    private final String CAMPO_RCM_PRIMER_NOMBRE_DE_LA_CONTRAYENTE = PropertyGetter.getConfigProperty("CAMPO_RCM_PRIMER_NOMBRE_DE_LA_CONTRAYENTE");
    private final String CAMPO_RCM_SEGUNDO_NOMBRE_DE_LA_CONTRAYENTE = PropertyGetter.getConfigProperty("CAMPO_RCM_SEGUNDO_NOMBRE_DE_LA_CONTRAYENTE");
    private final String CAMPO_RCM_CLASE_DOC_DE_LA_CONTRAYENTE = PropertyGetter.getConfigProperty("CAMPO_RCM_CLASE_DOC_DE_LA_CONTRAYENTE");
    private final String CAMPO_RCM_NUM_DOC_DE_LA_CONTRAYENTE = PropertyGetter.getConfigProperty("CAMPO_RCM_NUM_DOC_DE_LA_CONTRAYENTE");
    private final String CAMPO_RCM_TIPO_DECLARANTE = PropertyGetter.getConfigProperty("CAMPO_RCM_TIPO_DECLARANTE");
    private final String CAMPO_RCM_TIPO_DECLARANTE_JURIDICO = PropertyGetter.getConfigProperty("CAMPO_RCM_TIPO_DECLARANTE_JURIDICO");
    private final String CAMPO_RCM_CLASE_DOC_DECLARANTE = PropertyGetter.getConfigProperty("CAMPO_RCM_CLASE_DOC_DECLARANTE");
    private final String CAMPO_RCM_NUM_DOC_DECLARANTE = PropertyGetter.getConfigProperty("CAMPO_RCM_NUM_DOC_DECLARANTE");
    private final String CAMPO_RCM_PRIMER_APELLIDO_DENUNCIANTE = PropertyGetter.getConfigProperty("CAMPO_RCM_PRIMER_APELLIDO_DENUNCIANTE");
    private final String CAMPO_RCM_SEGUNDO_APELLIDO_DENUNCIANTE = PropertyGetter.getConfigProperty("CAMPO_RCM_SEGUNDO_APELLIDO_DENUNCIANTE");
    private final String CAMPO_RCM_PRIMER_NOMBRE_DENUNCIANTE = PropertyGetter.getConfigProperty("CAMPO_RCM_PRIMER_NOMBRE_DENUNCIANTE");
    private final String CAMPO_RCM_SEGUNDO_NOMBRE_DENUNCIANTE = PropertyGetter.getConfigProperty("CAMPO_RCM_SEGUNDO_NOMBRE_DENUNCIANTE");
    private final String CAMPO_RCM_CLASE_MATRIMONIO = PropertyGetter.getConfigProperty("CAMPO_RCM_CLASE_MATRIMONIO");
    private final String CAMPO_RCM_TIPO_DOC_ANTEDENTE = PropertyGetter.getConfigProperty("CAMPO_RCM_TIPO_DOC_ANTEDENTE");
    private final String CAMPO_RCM_NUME_DOC_ANTECEDENTE = PropertyGetter.getConfigProperty("CAMPO_RCM_NUME_DOC_ANTECEDENTE");
    private final String CAMPO_RCM_ENTIDAD_CAPITULACIONES = PropertyGetter.getConfigProperty("CAMPO_RCM_ENTIDAD_CAPITULACIONES");
    private final String CAMPO_RCM_DESCRIPCION_ENTIDAD_CAPITULACIONES = PropertyGetter.getConfigProperty("CAMPO_RCM_DESCRIPCION_ENTIDAD_CAPITULACIONES");
    private final String CAMPO_RCM_HIJOS_ADICIONALES = PropertyGetter.getConfigProperty("CAMPO_RCM_HIJOS_ADICIONALES");
    private final String CAMPO_RCM_TOMO = PropertyGetter.getConfigProperty("CAMPO_RCM_TOMO");
    private final String CAMPO_RCM_FOLIO = PropertyGetter.getConfigProperty("CAMPO_RCM_FOLIO");
    private final String CAMPO_RCM_NUM_NOTARIA = PropertyGetter.getConfigProperty("CAMPO_RCM_NUM_NOTARIA");
    private final String CAMPO_RCM_NUM_ESCRITURA = PropertyGetter.getConfigProperty("CAMPO_RCM_NUM_ESCRITURA");
    private final String CAMPO_RCM_FECHA_OTROGAMIENTO_ESCRITURA = PropertyGetter.getConfigProperty("CAMPO_RCM_FECHA_OTROGAMIENTO_ESCRITURA");
    private final String CAMPO_RCM_FUNCIONARIO_QUE_AUTORIZA = PropertyGetter.getConfigProperty("CAMPO_RCM_FUNCIONARIO_QUE_AUTORIZA");
    private final String CAMPO_RCM_NOTAS = PropertyGetter.getConfigProperty("CAMPO_RCM_NOTAS");
    private final String CAMPO_RCM_NOTAS_IRG = PropertyGetter.getConfigProperty("CAMPO_RCM_NOTAS_IRG");
    private final String CAMPO_RCM_FECHA_NAC_EL_CONTRAYENTE = PropertyGetter.getConfigProperty("CAMPO_RCM_FECHA_NAC_EL_CONTRAYENTE");
    private final String CAMPO_RCM_FECHA_NAC_LA_CONTRAYENTE = PropertyGetter.getConfigProperty("CAMPO_RCM_FECHA_NAC_LA_CONTRAYENTE");
    private final String CAMPO_RCM_TIPO_EVENTO_RCX = PropertyGetter.getConfigProperty("CAMPO_RCM_TIPO_EVENTO_RCX");
    private final String CAMPO_RCM_ESTADO_PROCESO = PropertyGetter.getConfigProperty("CAMPO_RCM_ESTADO_PROCESO");
    private final String CAMPO_RCM_ID_RCM = PropertyGetter.getConfigProperty("CAMPO_RCM_ID_RCM");
    private final String CAMPO_RCM_IMAGEN = PropertyGetter.getConfigProperty("CAMPO_RCM_IMAGEN");
    private final String CAMPO_RCM_LOTE = PropertyGetter.getConfigProperty("CAMPO_RCM_LOTE");
    private final String CAMPO_RCM_FECHA_DIGITALIZACION = PropertyGetter.getConfigProperty("CAMPO_RCM_FECHA_DIGITALIZACION");
    private final String CAMPO_RCM_USUARIO_IMAGEN = PropertyGetter.getConfigProperty("CAMPO_RCM_USUARIO_IMAGEN");
    private final String CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_1 = PropertyGetter.getConfigProperty("CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_1");
    private final String CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_2 = PropertyGetter.getConfigProperty("CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_2");
    private final String CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_3 = PropertyGetter.getConfigProperty("CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_3");
    private final String CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_4 = PropertyGetter.getConfigProperty("CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_4");
    private final String CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_5 = PropertyGetter.getConfigProperty("CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_5");
    private final String CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_6 = PropertyGetter.getConfigProperty("CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_6");
    private final String CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_7 = PropertyGetter.getConfigProperty("CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_7");
    private final String CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_8 = PropertyGetter.getConfigProperty("CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_8");
    private final String CAMPO_RCM_CODIGO_OFICINA_EL_CONTRAYENTE = PropertyGetter.getConfigProperty("CAMPO_RCM_CODIGO_OFICINA_EL_CONTRAYENTE");
    private final String CAMPO_RCM_TIPO_REGISTRO_EL_CONTRAYENTE = PropertyGetter.getConfigProperty("CAMPO_RCM_TIPO_REGISTRO_EL_CONTRAYENTE");
    private final String CAMPO_RCM_CODIGO_OFICINA_LA_CONTRAYENTE = PropertyGetter.getConfigProperty("CAMPO_RCM_CODIGO_OFICINA_LA_CONTRAYENTE");
    private final String CAMPO_RCM_TIPO_REGISTRO_LA_CONTRAYENTE = PropertyGetter.getConfigProperty("CAMPO_RCM_TIPO_REGISTRO_LA_CONTRAYENTE");
    private final String CAMPO_RCM_CODIGO_OFICINA_EL_DEMANDANTE = PropertyGetter.getConfigProperty("CAMPO_RCM_CODIGO_OFICINA_EL_DEMANDANTE");
    private final String CAMPO_RCM_TIPO_REGISTRO_EL_DEMANDANTE = PropertyGetter.getConfigProperty("CAMPO_RCM_TIPO_REGISTRO_EL_DEMANDANTE");
    // </editor-fold>

    // <editor-fold desc="Init" defaultstate="collapsed">
    /**
     * Inicializa las variables del Bean actual
     */
    @PostConstruct
    public void init() {
        //Inicializar la fecha actual
        fechaActual = Calendar.getInstance().getTime();
        daoObservaciones = new JpaGenericController<Observaciones>(Observaciones.class);
        daoCamposRCX = new JpaGenericController<CamposRCX>(CamposRCX.class);
        daoObservacionesRCD = new JpaGenericController<ObservacionesRCD>(ObservacionesRCD.class);
        daoObservacionesRCM = new JpaGenericController<ObservacionesRCM>(ObservacionesRCM.class);
        observacionesList = obtenerObservaciones();

        //Incializar Listas RCD
        observacionesRCDList = new ArrayList<ObservacionesRCD>();
        inicializarObservacionesRCDPorCampoList();

        //Incializar Listas RCM
        observacionesRCMList = new ArrayList<ObservacionesRCM>();
        inicializarObservacionesRCMPorCampoList();
    }
    // </editor-fold>

    // <editor-fold desc="RCD" defaultstate="collapsed">
    // <editor-fold desc="Inicializar Lista Observaciones RCD por Campo" defaultstate="collapsed">
    /**
     * Inicializa la lista de observaciones RCD para los campos
     */
    public void inicializarObservacionesRCDPorCampoList() {
        observacionesRCDPorCampoList = new ArrayList<ObservacionesRCD>();
        for (Observaciones observacion : observacionesList) {
            ObservacionesRCD observacionRCD = new ObservacionesRCD();
            observacionRCD.setCodObservacion(observacion);
            observacionRCD.setAsignadaPorSistema(false);
            observacionRCD.setId(observacion.getCodObservacion());
            observacionRCD.setComentario(null);
            observacionesRCDPorCampoList.add(observacionRCD);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Agregar Observacion RCD" defaultstate="collapsed">
    /**
     * Agrega observaciones al registro actual
     *
     * @param codigoObservacion el codigo de la observacion a agregar
     * @param codigoCampoRCD el codigo del campo al cual se le asigna la
     * observacion
     * @param comentario el comentario de la observacion
     * @param asignadaPorSistema TRUE si es asignada por el sistema, FALSE si es
     * asignada por el usuario
     * @param mostrarMensaje Indica si se lanza mensaje en pantalla
     */
    public void agregarObservacionRCD(
            Integer codigoObservacion,
            Integer codigoCampoRCD,
            String comentario,
            boolean asignadaPorSistema,
            boolean mostrarMensaje) {
        //Si la observacion aun no se ha agregado
        if (!yaExisteObservacionRCD(codigoObservacion, codigoCampoRCD, false)) {
            ObservacionesRCD observacionRCD = new ObservacionesRCD();
            Observaciones observacion = obtenerObservacionPorCodigo(codigoObservacion);
            CamposRCX campo = obtenerCamposRCXPorIdCampo(codigoCampoRCD);
            if (observacion != null && campo != null) {
                observacionRCD.setFechaInscripcion(fechaActual);
                observacionRCD.setCodObservacion(observacion);
                observacionRCD.setIdCampo(campo);
                observacionRCD.setComentario(comentario);
                observacionRCD.setAsignadaPorSistema(asignadaPorSistema);

                System.out.println("----------------------------------------------------*");
                System.out.println("AGREGAR LA OBSERVACION: ");
                System.out.println("idCampo = " + observacionRCD.getIdCampo().getIdCampo());
                System.out.println("codObservacion = " + observacionRCD.getCodObservacion().getCodObservacion());
                System.out.println("comentario = " + observacionRCD.getComentario());
                System.out.println("fechaInscripcion = " + observacionRCD.getFechaInscripcion());
                System.out.println("serial = " + observacionRCD.getSerial());
                System.out.println("ID = " + observacionRCD.getId());
                if (observacionRCD.getId() != null) {
                    System.out.println("!!!!!!!!!!!!!!!!!!! PILAS, EL ID es diferente de NULL !!!!!!!!!!!!!!!!!!!!");
                    observacionRCD.setId(null);
                }
                System.out.println("----------------------------------------------------*");

                observacionesRCDList.add(observacionRCD);
                if (mostrarMensaje) {
                    lanzarMensaje(FacesMessage.SEVERITY_INFO,
                            "Observacion No. " + codigoObservacion + " Agregada",
                            "CAMPO: " + observacionRCD.getIdCampo().getNombre()
                            + ", DESCRIPCION: " + observacion.getDescrObservacion()
                            + ", COMENTARIO: " + observacionRCD.getComentario()
                    );
                }
            } else {
                lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Observacion no agregada",
                        "No fue posible agregar la observación");
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Eliminar Observacion RCD" defaultstate="collapsed">
    /**
     * Elimina una observacion agregada al registro RCD
     *
     * @param codigoObservacion el codigo de la observacion a eliminar
     * @param codigoCampoRCD el codigo del campo que contiene la observacion a
     * eliminar
     * @param mostrarMensaje Indica si se lanza mensaje en pantalla
     */
    public void eliminarObservacionRCD(Integer codigoObservacion, Integer codigoCampoRCD, boolean mostrarMensaje) {
        int indiceObservacionAEliminar = -1;
        //Recorrer las observaciones agregadas hasta el momento
        for (int i = 0; i < observacionesRCDList.size(); i++) {
            ObservacionesRCD observacionRCD = observacionesRCDList.get(i);
            //Si se encuentra la observacion y asignada al campo indicado
            if (observacionRCD.getCodObservacion().getCodObservacion().equals(codigoObservacion)
                    && observacionRCD.getIdCampo().getIdCampo().equals(codigoCampoRCD)) {
                indiceObservacionAEliminar = i;
                break;
            }
        }
        if (indiceObservacionAEliminar != -1) {
            ObservacionesRCD observacionRCDAEliminar = observacionesRCDList.get(indiceObservacionAEliminar);
            System.out.println("----------------------------------------------------*");
            System.out.println("ELIMINAR LA OBSERVACION: ");
            System.out.println("idCampo = " + observacionRCDAEliminar.getIdCampo().getIdCampo());
            System.out.println("codObservacion = " + observacionRCDAEliminar.getCodObservacion().getCodObservacion());
            System.out.println("comentario = " + observacionRCDAEliminar.getComentario());
            System.out.println("fechaInscripcion = " + observacionRCDAEliminar.getFechaInscripcion());
            System.out.println("serial = " + observacionRCDAEliminar.getSerial());
            System.out.println("ID = " + observacionRCDAEliminar.getId());
            System.out.println("----------------------------------------------------*");
            observacionesRCDList.remove(indiceObservacionAEliminar);
            if (mostrarMensaje) {
                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Observacion " + codigoObservacion + " eliminada",
                        "La observacion " + codigoObservacion + " fue elminada del registro RCD");
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Verificar Existencia Observacion RCD" defaultstate="collapsed">
    /**
     * Verifica si la observacion ya fue agregada al registro RCD
     *
     * @param codigoObservacion el codigo de la observacion a verificar
     * @param codigoCampoRCD el codigo del campo que contiene la observacion a
     * verificar
     * @param mostrarMensaje Indica si se lanza mensaje en pantalla
     * @return
     */
    public boolean yaExisteObservacionRCD(Integer codigoObservacion, Integer codigoCampoRCD, boolean mostrarMensaje) {
        //Recorrer las observaciones agregadas hasta el momento
        for (ObservacionesRCD observacionRCD : observacionesRCDList) {
            //Si se encuentra la observacion y asignada al campo indicado
            if (observacionRCD.getCodObservacion().getCodObservacion().equals(codigoObservacion)
                    && observacionRCD.getIdCampo().getIdCampo().equals(codigoCampoRCD)) {
                if (mostrarMensaje) {
                    lanzarMensaje(FacesMessage.SEVERITY_INFO, "Observacion " + codigoObservacion + " Existente",
                            "La observacion " + codigoObservacion + " ya fue agregada con anterioridad");
                }
                return true;
            }
        }
        return false;
    }
    // </editor-fold>

    // <editor-fold desc="Agregar Observaciones RCD Seleccionadas" defaultstate="collapsed">
    /**
     * Agrega las observaciones seleccionadas desde la datatable que se muestra
     * en el dialogo que se despliega cuando se oprime el boton "observaciones"
     * correspondiente a cada campo
     */
    public void agregarObservacionesRCDSeleccionadas() {

        //Recorrer todas las observaciones seleccionadas y agregarlas al campo
        for (ObservacionesRCD observacionRCDSeleccionada : observacionesRCDPorCampoSeleccionadasList) {
            Integer codigoObservacion = observacionRCDSeleccionada.getCodObservacion().getCodObservacion();
            Integer codigoCampoRCD = codigoCampoRCDSeleccionado;
            String comentario = observacionRCDSeleccionada.getComentario();
            Boolean asignadaPorSistema = observacionRCDSeleccionada.getAsignadaPorSistema();
            agregarObservacionRCD(codigoObservacion, codigoCampoRCD, comentario, asignadaPorSistema, false);
        }

        //Obtener observaciones no seleccionadas
        List<ObservacionesRCD> observacionesNoSeleccionadas
                = obtenerListaObservacionesRCDNoSeleccionadas(
                        observacionesRCDPorCampoList,
                        observacionesRCDPorCampoSeleccionadasList
                );

        //Eliminar las observaciones no seleccionadas
        for (ObservacionesRCD observacionRCDNoSeleccionada : observacionesNoSeleccionadas) {
            Integer codigoObservacion = observacionRCDNoSeleccionada.getCodObservacion().getCodObservacion();
            Integer codigoCampoRCD = codigoCampoRCDSeleccionado;
            eliminarObservacionRCD(codigoObservacion, codigoCampoRCD, false);
        }

        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgObservaciones').hide();");
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Lista Observaciones RCD No Seleccionadas" defaultstate="collapsed">
    /**
     * Obtiene la lista de las observaciones no seleccionadas para el campo
     *
     * @param listaObservacionesTotal la lista total de observaciones posibles
     * para el campo
     * @param listaObservacionesSeleccionadas la lista de observaciones
     * seleccionadas para el campo
     * @return la lista de observaciones no seleccionadas para el campo
     */
    public List<ObservacionesRCD> obtenerListaObservacionesRCDNoSeleccionadas(
            List<ObservacionesRCD> listaObservacionesTotal,
            List<ObservacionesRCD> listaObservacionesSeleccionadas) {
        List<ObservacionesRCD> listaNoSeleccionadas = new ArrayList<ObservacionesRCD>();
        for (ObservacionesRCD obs : listaObservacionesTotal) {
            if (!listaObservacionesSeleccionadas.contains(obs)) {
                listaNoSeleccionadas.add(obs);
            }
        }
        return listaNoSeleccionadas;
    }
    // </editor-fold>

    // <editor-fold desc="Abrir Dialogo Observaciones RCD" defaultstate="collapsed">
    /**
     * Abre el dialgo para agregar o quitar observaciones RCD
     *
     * @param codigoCampoRCD el codigo del campo al cual se le van a editar las
     * observaciones
     */
    public void abrirDialogoRCDObservaciones(Integer codigoCampoRCD) {
        System.out.println("----------------------codigoCampoRCD " + codigoCampoRCD);

        //Si el campo seleccionado es "Oficina de Registro",
        //agregar la observacion "Faltan datos de la Oficina de Registro"
        Observaciones obsFaltaCodOfiReg = obtenerObservacion(Integer.parseInt(OBSERVACIONES_FALTAN_DATOS_DE_LA_OFICINA_DE_REGISTRO));
        if (obsFaltaCodOfiReg != null) {
            if (codigoCampoRCD == Integer.parseInt(CAMPO_RCD_COD_OFICINA_RCD)) {
                if (!observacionesList.contains(obsFaltaCodOfiReg)) {
                    observacionesList.add(obsFaltaCodOfiReg);
                }
            } else {
                observacionesList.remove(obsFaltaCodOfiReg);
            }
        }

        //Si el campo seleccionado es "Sexo",
        //agregar la observacion "Faltan datos de la Oficina de Registro"
        Observaciones obsInconsistenciaCasillaSexo = obtenerObservacion(Integer.parseInt(OBSERVACIONES_INCONSISTENCIA_ENTRE_CASILLA_Y_LETRAS_DE_SEXO_DEL_INSCRITO));
        if (obsInconsistenciaCasillaSexo != null) {
            if (codigoCampoRCD == Integer.parseInt(CAMPO_RCD_SEXO)) {
                if (!observacionesList.contains(obsInconsistenciaCasillaSexo)) {
                    observacionesList.add(obsInconsistenciaCasillaSexo);
                }
            } else {
                observacionesList.remove(obsInconsistenciaCasillaSexo);
            }
        }

        codigoCampoRCDSeleccionado = codigoCampoRCD;
        //Limpiar la lista de observaciones por campo
        inicializarObservacionesRCDPorCampoList();
        //Obtener la lista de observaciones seleccionadas para el campo
        observacionesRCDPorCampoSeleccionadasList = obtenerListaObservacionesRCDPorCampo(codigoCampoRCD);
        //Setear el comentario de la observacion seleccionada a la observacion de la lista
        for (ObservacionesRCD obsSeleccionada : observacionesRCDPorCampoSeleccionadasList) {
            for (ObservacionesRCD obsToda : observacionesRCDPorCampoList) {
                if (obsSeleccionada.getCodObservacion().getCodObservacion().equals(obsToda.getCodObservacion().getCodObservacion())) {
                    obsToda.setCodObservacion(obsSeleccionada.getCodObservacion());
                    obsToda.setComentario(obsSeleccionada.getComentario());
                    break;
                }
            }
        }
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgObservaciones').show();");
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Lista Observaciones RCD Por Campo" defaultstate="collapsed">
    /**
     * Obtiene la lista de observaciones segun el campo
     *
     * @param codigoCampoRCD el codigo del campo RCD
     * @return la lista de observaciones ya agregadas al campo
     */
    public List<ObservacionesRCD> obtenerListaObservacionesRCDPorCampo(Integer codigoCampoRCD) {
        List<ObservacionesRCD> observacionesYaAgregadasAlCampo = new ArrayList<ObservacionesRCD>();
        for (ObservacionesRCD observacionRCD : observacionesRCDList) {
            if (observacionRCD.getIdCampo() != null) {
                if (observacionRCD.getIdCampo().getIdCampo().equals(codigoCampoRCD)) {
                    observacionRCD.setId(observacionRCD.getCodObservacion().getCodObservacion());
                    observacionesYaAgregadasAlCampo.add(observacionRCD);
                }
            }
        }
        return observacionesYaAgregadasAlCampo;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Icono Observaciones RCD" defaultstate="collapsed">
    public String obtenerIconoObservacionesRCD(Integer codigoCampoRCD) {
        List<ObservacionesRCD> observacionesYaAgregadasAlCampo = obtenerListaObservacionesRCDPorCampo(codigoCampoRCD);
        if (observacionesYaAgregadasAlCampo != null && !observacionesYaAgregadasAlCampo.isEmpty()) {
            return "ui-icon-notice";
        }
        return "ui-icon-comment";
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Color Icono Observaciones RCD" defaultstate="collapsed">
    public String obtenerColorIconoObservacionesRCD(Integer codigoCampoRCD) {
        List<ObservacionesRCD> observacionesYaAgregadasAlCampo = obtenerListaObservacionesRCDPorCampo(codigoCampoRCD);
        if (observacionesYaAgregadasAlCampo != null && !observacionesYaAgregadasAlCampo.isEmpty()) {
            return "background: #ce2a2a";
        }
        return "background: #e6e6e6";
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Observaciones RCD asignadas por sistema" defaultstate="collapsed">
    public List<ObservacionesRCD> obtenerObservacionesRCDAsignadasPorSistema() {
        List<ObservacionesRCD> asignadasPorSistema = new ArrayList<ObservacionesRCD>();
        for (ObservacionesRCD observacionRCD : observacionesRCDList) {
            if (observacionRCD.getIdCampo() != null && codigoCampoRCDSeleccionado != null) {
                //Si la observacion coincide con el codigo del campo
                if (observacionRCD.getIdCampo().getIdCampo().equals(codigoCampoRCDSeleccionado)) {
                    //Si la observacion es asignada por el sistema
                    if (observacionRCD.getAsignadaPorSistema()) {
                        asignadasPorSistema.add(observacionRCD);
                    }
                    break;
                }
            }
        }
        return asignadasPorSistema;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Observaciones RCD por IdRCD" defaultstate="collapsed">
    public List<ObservacionesRCD> obtenerObservacionesRCDporIdRCD(Integer idRcd) {
        String namedQuery = "ObservacionesRCD.findByIdRcd";
        String[] parameterNames = {"idRCD"};
        List<ObservacionesRCD> observacionesRCDListEncontradas
                = daoObservacionesRCD.findQuery(namedQuery, parameterNames, idRcd);
        return observacionesRCDListEncontradas != null
                ? observacionesRCDListEncontradas : new ArrayList<ObservacionesRCD>();
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="RCM" defaultstate="collapsed">
    // <editor-fold desc="Obtener Observaciones RCM por IdRCM" defaultstate="collapsed">
    public List<ObservacionesRCM> obtenerObservacionesRCMporIdRCM(Integer idRcm) {
        String namedQuery = "ObservacionesRCM.findByIdRcm";
        String[] parameterNames = {"idRCM"};
        List<ObservacionesRCM> observacionesRCMListEncontradas
                = daoObservacionesRCM.findQuery(namedQuery, parameterNames, idRcm);
        return observacionesRCMListEncontradas != null
                ? observacionesRCMListEncontradas : new ArrayList<ObservacionesRCM>();
    }
    // </editor-fold>
    
    // <editor-fold desc="Eliminar Observacion RCm" defaultstate="collapsed">
    /**
     * Elimina un registro en la tabla "observacionesRCm"
     *
     * @param observacionRCM
     * @throws Exception la excepcion lanzada en caso de fallar la persistencia
     * del registro
     */
    public void eliminarObservacionRCM(ObservacionesRCM observacionRCM) throws Exception {
        if (observacionRCM != null && observacionRCM.getId() != null) {
            daoObservacionesRCM.destroy(observacionRCM.getId());
        }
    }
    // </editor-fold>
    
    // <editor-fold desc="Guardar Observacion RCM" defaultstate="collapsed">
    /**
     * Guarda un registro en la tabla "observacionesRCM"
     *
     * @param observacionRCM El objeto tipo ObservacionesRCD a guardar
     * @throws Exception la excepcion lanzada en caso de fallar la persistencia
     * del registro
     */
    public void guardarObservacionRCM(ObservacionesRCM observacionRCM) throws Exception {
        if (observacionRCM != null) {
            daoObservacionesRCM.create(observacionRCM);
        }
    }
    // </editor-fold>
    
    // <editor-fold desc="Inicializar Lista Observaciones RCM por Campo" defaultstate="collapsed">
    /**
     * Inicializa la lista de observaciones RCM para los campos
     */
    public void inicializarObservacionesRCMPorCampoList() {
        observacionesRCMPorCampoList = new ArrayList<ObservacionesRCM>();
        for (Observaciones observacion : observacionesList) {
            ObservacionesRCM observacionRCM = new ObservacionesRCM();
            observacionRCM.setCodObservacion(observacion);
            observacionRCM.setAsignadaPorSistema(false);
            observacionRCM.setId(observacion.getCodObservacion());
            observacionRCM.setComentario(null);
            observacionesRCMPorCampoList.add(observacionRCM);
        }
    }
    // </editor-fold>
    
    //<editor-fold desc="fecha para observacion" defaultstate="collapsed">
    public void fechaParaObservacion(Rcm rcm){
        if(rcm.getFechaInscripcion() != null){
            fechaInscripcionObservacion = rcm.getFechaInscripcion();
        }else if(rcm.getFechaCelebracionMatrimonio() != null){
            fechaInscripcionObservacion = rcm.getFechaCelebracionMatrimonio();
        }else{
            fechaInscripcionObservacion = fechaActual;
        }
    }
    //</editor-fold>

    // <editor-fold desc="Agregar Observacion RCM" defaultstate="collapsed">
    /**
     * Agrega observaciones al registro actual
     *
     * @param codigoObservacion el codigo de la observacion a agregar
     * @param codigoCampoRCM el codigo del campo al cual se le asigna la
     * observacion
     * @param comentario el comentario de la observacion
     * @param asignadaPorSistema TRUE si es asignada por el sistema, FALSE si es
     * asignada por el usuario
     */
    public void agregarObservacionRCM(
            Integer codigoObservacion,
            Integer codigoCampoRCM,
            String comentario,
            boolean asignadaPorSistema,
            boolean mostrarMensaje) {
        //Si la observacion aun no se ha agregado
        if (!yaExisteObservacionRCM(codigoObservacion, codigoCampoRCM)) {
            ObservacionesRCM observacionRCM = new ObservacionesRCM();
            Observaciones observacion = obtenerObservacionPorCodigo(codigoObservacion);
            CamposRCX campo = obtenerCamposRCXPorIdCampo(codigoCampoRCM);
            if (observacion != null && campo != null) {
                observacionRCM.setFechaInscripcion(fechaActual);
                observacionRCM.setCodObservacion(observacion);
                observacionRCM.setIdCampo(campo);
                observacionRCM.setComentario(comentario);
                observacionRCM.setAsignadaPorSistema(asignadaPorSistema);
                if (observacionRCM.getId() != null) {
                    System.out.println("!!!!!!!!!!!!!!!!!!! PILAS, EL ID es diferente de NULL !!!!!!!!!!!!!!!!!!!!");
                    observacionRCM.setId(null);
                }
                observacionesRCMList.add(observacionRCM);
                if (mostrarMensaje) {
                    lanzarMensaje(FacesMessage.SEVERITY_INFO,
                            "Observacion No. " + codigoObservacion + " Agregada",
                            "CAMPO: " + observacionRCM.getIdCampo().getNombre()
                            + ", DESCRIPCION: " + observacion.getDescrObservacion()
                            + ", COMENTARIO: " + observacionRCM.getComentario()
                    );
                }
            } else {
                lanzarMensaje(FacesMessage.SEVERITY_ERROR, "Observacion no agregada",
                        "No fue posible agregar la observación");
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Eliminar Observacion RCM" defaultstate="collapsed">
    /**
     * Elimina una observacion agregada al registro RCM
     *
     * @param codigoObservacion el codigo de la observacion a eliminar
     * @param codigoCampoRCM el codigo del campo que contiene la observacion a
     * eliminar
     */
    public void eliminarObservacionRCM(Integer codigoObservacion, Integer codigoCampoRCM) {
        //Recorrer las observaciones agregadas hasta el momento
        for (ObservacionesRCM observacionRCM : observacionesRCMList) {
            //Si se encuentra la observacion y asignada al campo indicado
            if (observacionRCM.getCodObservacion().getCodObservacion().equals(codigoObservacion)
                    && observacionRCM.getIdCampo().getIdCampo().equals(codigoCampoRCM)) {
                observacionesRCMList.remove(observacionRCM);
//                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Observacion " + codigoObservacion + " eliminada",
//                        "La observacion " + codigoObservacion + " fue elminada del registro RCM");
                break;
            }
        }
    }

    /**
     * Elimina una observacion agregada al registro RCM
     *
     * @param codigoObservacion el codigo de la observacion a eliminar
     * @param codigoCampoRCM el codigo del campo que contiene la observacion a
     * eliminar
     * @param mostrarMensaje
     */
    public void eliminarObservacionRCM(Integer codigoObservacion, Integer codigoCampoRCM, boolean mostrarMensaje) {
        //Recorrer las observaciones agregadas hasta el momento
        for (ObservacionesRCM observacionRCM : observacionesRCMList) {
            //Si se encuentra la observacion y asignada al campo indicado
            if (observacionRCM.getCodObservacion().getCodObservacion().equals(codigoObservacion)
                    && observacionRCM.getIdCampo().getIdCampo().equals(codigoCampoRCM)) {

                System.out.println("----------------------------------------------------*");
                System.out.println("ELIMINAR LA OBSERVACION: ");
                System.out.println("idCampo = " + observacionRCM.getIdCampo().getIdCampo());
                System.out.println("codObservacion = " + observacionRCM.getCodObservacion().getCodObservacion());
                System.out.println("comentario = " + observacionRCM.getComentario());
                System.out.println("fechaInscripcion = " + observacionRCM.getFechaInscripcion());
                System.out.println("serial = " + observacionRCM.getSerial());
                System.out.println("ID = " + observacionRCM.getId());
                System.out.println("----------------------------------------------------*");

                observacionesRCMList.remove(observacionRCM);
                if (mostrarMensaje) {
                    lanzarMensaje(FacesMessage.SEVERITY_INFO, "Observacion " + codigoObservacion + " eliminada",
                            "La observacion " + codigoObservacion + " fue elminada del registro RCM");
                }
                break;
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Verificar Existencia Observacion RCM" defaultstate="collapsed">
    /**
     * Verifica si la observacion ya fue agregada al registro RCM
     *
     * @param codigoObservacion el codigo de la observacion a verificar
     * @param codigoCampoRCM el codigo del campo que contiene la observacion a
     * verificar
     * @return
     */
    public boolean yaExisteObservacionRCM(Integer codigoObservacion, Integer codigoCampoRCM) {
        //Recorrer las observaciones agregadas hasta el momento
        for (ObservacionesRCM observacionRCM : observacionesRCMList) {
            //Si se encuentra la observacion y asignada al campo indicado
            if (observacionRCM.getCodObservacion().getCodObservacion().equals(codigoObservacion)
                    && observacionRCM.getIdCampo().getIdCampo().equals(codigoCampoRCM)) {
//                lanzarMensaje(FacesMessage.SEVERITY_INFO, "Observacion " + codigoObservacion + " Existente",
//                        "La observacion " + codigoObservacion + " ya fue agregada con anterioridad");
                return true;
            }
        }
        return false;
    }

    /**
     * Verifica si la observacion ya fue agregada al registro RCM
     *
     * @param codigoObservacion el codigo de la observacion a verificar
     * @param codigoCampoRCM el codigo del campo que contiene la observacion a
     * verificar
     * @param mostrarMensaje Se emplea para indicar si se debe o no mostrar el
     * mensaje
     * @return
     */
    public boolean yaExisteObservacionRCM(Integer codigoObservacion, Integer codigoCampoRCM, boolean mostrarMensaje) {
        //Recorrer las observaciones agregadas hasta el momento
        for (ObservacionesRCM observacionRCM : observacionesRCMList) {
            //Si se encuentra la observacion y asignada al campo indicado
            if (observacionRCM.getCodObservacion().getCodObservacion().equals(codigoObservacion)
                    && observacionRCM.getIdCampo().getIdCampo().equals(codigoCampoRCM)) {
                if (mostrarMensaje) {
                    lanzarMensaje(FacesMessage.SEVERITY_INFO, "Observacion " + codigoObservacion + " Existente",
                            "La observacion " + codigoObservacion + " ya fue agregada con anterioridad");
                }
                return true;
            }
        }
        return false;
    }
    // </editor-fold>

    // <editor-fold desc="Agregar Observaciones RCM Seleccionadas" defaultstate="collapsed">
    /**
     * Agrega las observaciones seleccionadas desde la datatable que se muestra
     * en el dialogo que se despliega cuando se oprime el boton "observaciones"
     * correspondiente a cada campo
     */
    public void agregarObservacionesRCMSeleccionadas() {

        //Recorrer todas las observaciones seleccionadas y agregarlas al campo
        for (ObservacionesRCM observacionRCMSeleccionada : observacionesRCMPorCampoSeleccionadasList) {
            Integer codigoObservacion = observacionRCMSeleccionada.getCodObservacion().getCodObservacion();
            Integer codigoCampoRCM = codigoCampoRCMSeleccionado;
            String comentario = observacionRCMSeleccionada.getComentario();
            Boolean asignadaPorSistema = observacionRCMSeleccionada.getAsignadaPorSistema();;
            agregarObservacionRCM(codigoObservacion, codigoCampoRCM, comentario, asignadaPorSistema, false);
        }

        //Obtener observaciones no seleccionadas
        List<ObservacionesRCM> observacionesNoSeleccionadas
                = obtenerListaObservacionesRCMNoSeleccionadas(
                        observacionesRCMPorCampoList,
                        observacionesRCMPorCampoSeleccionadasList
                );

        //Eliminar las observaciones no seleccionadas
        for (ObservacionesRCM observacionRCMNoSeleccionada : observacionesNoSeleccionadas) {
            Integer codigoObservacion = observacionRCMNoSeleccionada.getCodObservacion().getCodObservacion();
            Integer codigoCampoRCM = codigoCampoRCMSeleccionado;
            eliminarObservacionRCM(codigoObservacion, codigoCampoRCM);
        }

        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgObservaciones').hide();");
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Lista Observaciones RCM No Seleccionadas" defaultstate="collapsed">
    /**
     * Obtiene la lista de las observaciones no seleccionadas para el campo
     *
     * @param listaObservacionesTotal la lista total de observaciones posibles
     * para el campo
     * @param listaObservacionesSeleccionadas la lista de observaciones
     * seleccionadas para el campo
     * @return la lista de observaciones no seleccionadas para el campo
     */
    public List<ObservacionesRCM> obtenerListaObservacionesRCMNoSeleccionadas(
            List<ObservacionesRCM> listaObservacionesTotal,
            List<ObservacionesRCM> listaObservacionesSeleccionadas) {
        List<ObservacionesRCM> listaNoSeleccionadas = new ArrayList<ObservacionesRCM>();
        for (ObservacionesRCM obs : listaObservacionesTotal) {
            if (!listaObservacionesSeleccionadas.contains(obs)) {
                listaNoSeleccionadas.add(obs);
            }
        }
        return listaNoSeleccionadas;
    }
    // </editor-fold>    

    // <editor-fold desc="Abrir Dialogo Observaciones RCM" defaultstate="collapsed">
    /**
     * Abre el dialgo para agregar o quitar observaciones RCD
     *
     * @param codigoCampoRCM el codigo del campo al cual se le van a editar las
     * observaciones
     */
    public void abrirDialogoRCMObservaciones(Integer codigoCampoRCM) {
        System.out.println("----------------------codigoCampoRCD " + codigoCampoRCM);

        //Si el campo seleccionado es "Oficina de Registro",
        //agregar la observacion "Faltan datos de la Oficina de Registro"
        Observaciones obsFaltaCodOfiReg = obtenerObservacion(Integer.parseInt(OBSERVACIONES_FALTAN_DATOS_DE_LA_OFICINA_DE_REGISTRO));
        if (obsFaltaCodOfiReg != null) {
            if (codigoCampoRCM == Integer.parseInt(CAMPO_RCM_CODIGO_OFICINA_RCM)) {
                if (!observacionesList.contains(obsFaltaCodOfiReg)) {
                    observacionesList.add(obsFaltaCodOfiReg);
                }
            } else {
                observacionesList.remove(obsFaltaCodOfiReg);
            }
        }

        codigoCampoRCMSeleccionado = codigoCampoRCM;
        //Limpiar la lista de observaciones por campo
        inicializarObservacionesRCMPorCampoList();
        //Obtener la lista de observaciones seleccionadas para el campo
        observacionesRCMPorCampoSeleccionadasList = obtenerListaObservacionesRCMPorCampo(codigoCampoRCM);
        //Setear el comentario de la observacion seleccionada a la observacion de la lista
        for (ObservacionesRCM obsSeleccionada : observacionesRCMPorCampoSeleccionadasList) {
            for (ObservacionesRCM obsToda : observacionesRCMPorCampoList) {
                if (obsSeleccionada.getCodObservacion().getCodObservacion().equals(obsToda.getCodObservacion().getCodObservacion())) {
                    obsToda.setCodObservacion(obsSeleccionada.getCodObservacion());
                    obsToda.setComentario(obsSeleccionada.getComentario());
                    break;
                }
            }
        }
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgObservaciones').show();");
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Color Icono Observaciones RCM" defaultstate="collapsed">
    public String obtenerColorIconoObservacionesRCM(Integer codigoCampoRCM) {
        List<ObservacionesRCM> observacionesYaAgregadasAlCampo = obtenerListaObservacionesRCMPorCampo(codigoCampoRCM);
        if (observacionesYaAgregadasAlCampo != null && !observacionesYaAgregadasAlCampo.isEmpty()) {
            return "background: #ce2a2a";
        }
        return "background: #e6e6e6";
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Lista Observaciones RCM Por Campo" defaultstate="collapsed">
    /**
     * Obtiene la lista de observaciones segun el campo
     *
     * @param codigoCampoRCM el codigo del campo RCM
     * @return la lista de observaciones ya agregadas al campo
     */
    public List<ObservacionesRCM> obtenerListaObservacionesRCMPorCampo(Integer codigoCampoRCM) {
        List<ObservacionesRCM> observacionesYaAgregadasAlCampo = new ArrayList<ObservacionesRCM>();
        for (ObservacionesRCM observacionRCM : observacionesRCMList) {
            if (observacionRCM.getIdCampo() != null) {
                if (observacionRCM.getIdCampo().getIdCampo().equals(codigoCampoRCM)) {
                    observacionRCM.setId(observacionRCM.getCodObservacion().getCodObservacion());
                    observacionesYaAgregadasAlCampo.add(observacionRCM);
                }
            }
        }
        return observacionesYaAgregadasAlCampo;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Observaciones RCM asignadas por sistema" defaultstate="collapsed">
    public List<ObservacionesRCM> obtenerObservacionesRCMAsignadasPorSistema() {
        List<ObservacionesRCM> asignadasPorSistema = new ArrayList<ObservacionesRCM>();
        for (ObservacionesRCM observacionRCM : observacionesRCMList) {
            if (observacionRCM.getIdCampo() != null) {
                //Si la observacion coincide con el codigo del campo
                if (observacionRCM.getIdCampo().getIdCampo().equals(codigoCampoRCMSeleccionado)) {
                    //Si la observacion es asignada por el sistema
                    if (observacionRCM.getAsignadaPorSistema()) {
                        asignadasPorSistema.add(observacionRCM);
                    }
                    break;
                }
            }
        }
        return asignadasPorSistema;
    }
    // </editor-fold>

    // <editor-fold desc="Cambiar icono a botones de observacion" defaultstate="collapsed">
    public String obtenerIconoObservacionesRCM(Integer codigoCampoRCM) {
        List<ObservacionesRCM> observacionesYaAgregadasAlCampo = obtenerListaObservacionesRCMPorCampo(codigoCampoRCM);
        if (observacionesYaAgregadasAlCampo != null && !observacionesYaAgregadasAlCampo.isEmpty()) {
            return "ui-icon-notice";
        }
        return "ui-icon-comment";
    }
    // </editor-fold>

    // </editor-fold>
    
    // <editor-fold desc="Observaciones" defaultstate="collapsed">
    // <editor-fold desc="Obtener Lista Observaciones" defaultstate="collapsed">
    /**
     * Busca la lista de observaciones disponibles
     *
     * @return La lista de observaciones disponibles
     */
    public List<Observaciones> obtenerObservaciones() {
        String namedQuery = "Observaciones.findAll";
        List<Observaciones> todasLasObservaciones = daoObservaciones.findQuery(namedQuery, new String[0], new Object[0]);
        return todasLasObservaciones != null ? todasLasObservaciones : new ArrayList<Observaciones>();
    }

    public List<Observaciones> obtenerObservaciones(List<Integer> observacionesCod) {
        String namedQuery = "Observaciones.findByObservacionesCodigoIn";
        String[] parameterNames = {"observacionesCod"};
        List<Observaciones> todasLasObservaciones = daoObservaciones.findQuery(namedQuery, parameterNames, observacionesCod);
        return todasLasObservaciones != null ? todasLasObservaciones : new ArrayList<Observaciones>();
    }

    public Observaciones obtenerObservacion(Integer codigo) {
        Observaciones obs = daoObservaciones.find(codigo);
        return obs;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Observacion por Codigo" defaultstate="collapsed">
    /**
     * Busca registros en la tabla "observaciones" segun el codigo
     *
     * @param codigo El codigo de la observacion a buscar
     * @return La observacion entontrada
     */
    public Observaciones obtenerObservacionPorCodigo(Integer codigo) {
        String namedQuery = "Observaciones.findByCodObservacion";
        String[] parametros = {"codObservacion"};
        Object[] valores = {codigo};
        List<Observaciones> registrosObservacionesEncontrados = daoObservaciones.findQuery(namedQuery, parametros, valores);
        if (registrosObservacionesEncontrados != null && !registrosObservacionesEncontrados.isEmpty()) {
            Observaciones observacionEncontrada = registrosObservacionesEncontrados.get(0);
            return observacionEncontrada;
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener CamposRCX por Id del Campo" defaultstate="collapsed">
    /**
     * Busca registros en la tabla "CamposRCX" segun el id del campo
     *
     * @param idCampo El codigo del campo a buscar
     * @return El campo encontrado
     */
    public CamposRCX obtenerCamposRCXPorIdCampo(Integer idCampo) {
        String namedQuery = "CamposRCX.findByIdCampo";
        String[] parametros = {"idCampo"};
        Object[] valores = {idCampo};
        List<CamposRCX> registrosCamposRCXEncontrados = daoCamposRCX.findQuery(namedQuery, parametros, valores);
        if (registrosCamposRCXEncontrados != null && !registrosCamposRCXEncontrados.isEmpty()) {
            CamposRCX campoRCXEncontrado = registrosCamposRCXEncontrados.get(0);
            return campoRCXEncontrado;
        }
        return null;
    }
    // </editor-fold>
    // </editor-fold>

    // <editor-fold desc="Lanzar Mensaje" defaultstate="collapsed">
    /**
     * Se encarga de lanzar un mensaje en la pantalla
     *
     * @param tipo El tipo de mensaje a lanzar
     * @param titulo El titulo del mensaje
     * @param mensaje El contenido del mensaje
     */
    public void lanzarMensaje(FacesMessage.Severity tipo, String titulo, String mensaje) {
        FacesMessage msg = new FacesMessage(tipo, titulo, mensaje);
        FacesContext.getCurrentInstance().addMessage(null, msg);
    }
    // </editor-fold>

    // <editor-fold desc="Getters y Setters" defaultstate="collapsed">
    public Date getFechaActual() {
        return fechaActual;
    }

    public void setFechaActual(Date fechaActual) {
        this.fechaActual = fechaActual;
    }

    public List<Observaciones> getObservacionesList() {
        return observacionesList;
    }

    public void setObservacionesList(List<Observaciones> observacionesList) {
        this.observacionesList = observacionesList;
    }
    // </editor-fold>

    // <editor-fold desc="Getters y Setters RCD" defaultstate="collapsed">
    public Integer getCodigoCampoRCDSeleccionado() {
        return codigoCampoRCDSeleccionado;
    }

    public void setCodigoCampoRCDSeleccionado(Integer codigoCampoRCDSeleccionado) {
        this.codigoCampoRCDSeleccionado = codigoCampoRCDSeleccionado;
    }

    public List<ObservacionesRCD> getObservacionesRCDList() {
        return observacionesRCDList;
    }

    public void setObservacionesRCDList(List<ObservacionesRCD> observacionesRCDList) {
        this.observacionesRCDList = observacionesRCDList;
    }

    public List<ObservacionesRCD> getObservacionesRCDPorCampoList() {
        return observacionesRCDPorCampoList;
    }

    public void setObservacionesRCDPorCampoList(List<ObservacionesRCD> observacionesRCDPorCampoList) {
        this.observacionesRCDPorCampoList = observacionesRCDPorCampoList;
    }

    public List<ObservacionesRCD> getObservacionesRCDPorCampoSeleccionadasList() {
        return observacionesRCDPorCampoSeleccionadasList;
    }

    public void setObservacionesRCDPorCampoSeleccionadasList(List<ObservacionesRCD> observacionesRCDPorCampoSeleccionadasList) {
        this.observacionesRCDPorCampoSeleccionadasList = observacionesRCDPorCampoSeleccionadasList;
    }
    // </editor-fold>

    // <editor-fold desc="Getters y Setters RCM" defaultstate="collapsed">
    public Integer getCodigoCampoRCMSeleccionado() {
        return codigoCampoRCMSeleccionado;
    }

    public void setCodigoCampoRCMSeleccionado(Integer codigoCampoRCMSeleccionado) {
        this.codigoCampoRCMSeleccionado = codigoCampoRCMSeleccionado;
    }

    public List<ObservacionesRCM> getObservacionesRCMList() {
        return observacionesRCMList;
    }

    public void setObservacionesRCMList(List<ObservacionesRCM> observacionesRCMList) {
        this.observacionesRCMList = observacionesRCMList;
    }

    public List<ObservacionesRCM> getObservacionesRCMPorCampoList() {
        return observacionesRCMPorCampoList;
    }

    public JpaGenericController<Observaciones> getDaoObservaciones() {
        return daoObservaciones;
    }

    public void setDaoObservaciones(JpaGenericController<Observaciones> daoObservaciones) {
        this.daoObservaciones = daoObservaciones;
    }

    public JpaGenericController<CamposRCX> getDaoCamposRCX() {
        return daoCamposRCX;
    }

    public void setDaoCamposRCX(JpaGenericController<CamposRCX> daoCamposRCX) {
        this.daoCamposRCX = daoCamposRCX;
    }

    public JpaGenericController<ObservacionesRCD> getDaoObservacionesRCD() {
        return daoObservacionesRCD;
    }

    public void setDaoObservacionesRCD(JpaGenericController<ObservacionesRCD> daoObservacionesRCD) {
        this.daoObservacionesRCD = daoObservacionesRCD;
    }

    public JpaGenericController<ObservacionesRCM> getDaoObservacionesRCM() {
        return daoObservacionesRCM;
    }

    public void setDaoObservacionesRCM(JpaGenericController<ObservacionesRCM> daoObservacionesRCM) {
        this.daoObservacionesRCM = daoObservacionesRCM;
    }

    public Date getFechaInscripcionObservacion() {
        return fechaInscripcionObservacion;
    }

    public void setFechaInscripcionObservacion(Date fechaInscripcionObservacion) {
        this.fechaInscripcionObservacion = fechaInscripcionObservacion;
    }
    
    public void setObservacionesRCMPorCampoList(List<ObservacionesRCM> observacionesRCMPorCampoList) {
        this.observacionesRCMPorCampoList = observacionesRCMPorCampoList;
    }

    public List<ObservacionesRCM> getObservacionesRCMPorCampoSeleccionadasList() {
        return observacionesRCMPorCampoSeleccionadasList;
    }

    public void setObservacionesRCMPorCampoSeleccionadasList(List<ObservacionesRCM> observacionesRCMPorCampoSeleccionadasList) {
        this.observacionesRCMPorCampoSeleccionadasList = observacionesRCMPorCampoSeleccionadasList;
    }
    // </editor-fold>

    // <editor-fold desc="Getters Properties Campos RCD" defaultstate="collapsed">
    public String getCAMPO_RCD_SERIAL() {
        return CAMPO_RCD_SERIAL;
    }

    public String getCAMPO_RCD_FECHA_INSRIPCION() {
        return CAMPO_RCD_FECHA_INSRIPCION;
    }

    public String getCAMPO_RCD_CLASE_DOCUMENTO_FALLECIDO() {
        return CAMPO_RCD_CLASE_DOCUMENTO_FALLECIDO;
    }

    public String getCAMPO_RCD_NUMERO_DOCUMENTO_FALLECIDO() {
        return CAMPO_RCD_NUMERO_DOCUMENTO_FALLECIDO;
    }

    public String getCAMPO_RCD_APELLIDO1_INSCRITO() {
        return CAMPO_RCD_APELLIDO1_INSCRITO;
    }

    public String getCAMPO_RCD_PARTICULA_FALLECIDO() {
        return CAMPO_RCD_PARTICULA_FALLECIDO;
    }

    public String getCAMPO_RCD_APELLIDO2_FALLECIDO() {
        return CAMPO_RCD_APELLIDO2_FALLECIDO;
    }

    public String getCAMPO_RCD_NOMBRE1_FALLECIDO() {
        return CAMPO_RCD_NOMBRE1_FALLECIDO;
    }

    public String getCAMPO_RCD_NOMBRE2_FALLECIDO() {
        return CAMPO_RCD_NOMBRE2_FALLECIDO;
    }

    public String getCAMPO_RCD_COD_OFICINA_RCD() {
        return CAMPO_RCD_COD_OFICINA_RCD;
    }

    public String getCAMPO_RCD_SEXO() {
        return CAMPO_RCD_SEXO;
    }

    public String getCAMPO_RCD_NOMBRES_INSPECTOR() {
        return CAMPO_RCD_NOMBRES_INSPECTOR;
    }

    public String getCAMPO_RCD_TIPO_DECLARANTE() {
        return CAMPO_RCD_TIPO_DECLARANTE;
    }

    public String getCAMPO_RCD_TIPO_DECLARANTE_JURIDICO() {
        return CAMPO_RCD_TIPO_DECLARANTE_JURIDICO;
    }

    public String getCAMPO_RCD_CLASE_DOC_IDENTIDAD_DENUNCIANTE() {
        return CAMPO_RCD_CLASE_DOC_IDENTIDAD_DENUNCIANTE;
    }

    public String getCAMPO_RCD_NUM_DOC_IDENTIDAD_DENUNCIANTE() {
        return CAMPO_RCD_NUM_DOC_IDENTIDAD_DENUNCIANTE;
    }

    public String getCAMPO_RCD_APELLIDO1_DENUNCIANTE() {
        return CAMPO_RCD_APELLIDO1_DENUNCIANTE;
    }

    public String getCAMPO_RCD_APELLIDO2_DENUNCIANTE() {
        return CAMPO_RCD_APELLIDO2_DENUNCIANTE;
    }

    public String getCAMPO_RCD_PARTICULA_DENUNCIANTE() {
        return CAMPO_RCD_PARTICULA_DENUNCIANTE;
    }

    public String getCAMPO_RCD_PAIS_DEFUNCION() {
        return CAMPO_RCD_PAIS_DEFUNCION;
    }

    public String getCAMPO_RCD_DEPTO_DEFUNCION() {
        return CAMPO_RCD_DEPTO_DEFUNCION;
    }

    public String getCAMPO_RCD_MPIO_DEFUNCION() {
        return CAMPO_RCD_MPIO_DEFUNCION;
    }

    public String getCAMPO_RCD_CORREG_DEFUNCION() {
        return CAMPO_RCD_CORREG_DEFUNCION;
    }

    public String getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO1() {
        return CAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO1;
    }

    public String getCAMPO_RCD_CLASE_DOC_IDENTIDAD_TESTIGO1() {
        return CAMPO_RCD_CLASE_DOC_IDENTIDAD_TESTIGO1;
    }

    public String getCAMPO_RCD_APELLIDO1_TESTIGO1() {
        return CAMPO_RCD_APELLIDO1_TESTIGO1;
    }

    public String getCAMPO_RCD_APELLIDO2_TESTIGO1() {
        return CAMPO_RCD_APELLIDO2_TESTIGO1;
    }

    public String getCAMPO_RCD_JUZGADO() {
        return CAMPO_RCD_JUZGADO;
    }

    public String getCAMPO_RCD_FECHA_SENTENCIA() {
        return CAMPO_RCD_FECHA_SENTENCIA;
    }

    public String getCAMPO_RCD_CARGO_FUNCIONARIO() {
        return CAMPO_RCD_CARGO_FUNCIONARIO;
    }

    public String getCAMPO_RCD_PARTICULA_TESTIGO1() {
        return CAMPO_RCD_PARTICULA_TESTIGO1;
    }

    public String getCAMPO_RCD_NOMBRES_FUNCIONARIO() {
        return CAMPO_RCD_NOMBRES_FUNCIONARIO;
    }

    public String getCAMPO_RCD_CARGO_INSPECTOR() {
        return CAMPO_RCD_CARGO_INSPECTOR;
    }

    public String getCAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO2() {
        return CAMPO_RCD_NUM_DOC_IDENTIDAD_TESTIGO2;
    }

    public String getCAMPO_RCD_CLASE_DOC_IDENTIDAD_TESTIGO2() {
        return CAMPO_RCD_CLASE_DOC_IDENTIDAD_TESTIGO2;
    }

    public String getCAMPO_RCD_APELLIDO1_TESTIGO2() {
        return CAMPO_RCD_APELLIDO1_TESTIGO2;
    }

    public String getCAMPO_RCD_FECHA_DEFUNCION() {
        return CAMPO_RCD_FECHA_DEFUNCION;
    }

    public String getCAMPO_RCD_HORA_DEFUNCION() {
        return CAMPO_RCD_HORA_DEFUNCION;
    }

    public String getCAMPO_RCD_APELLIDO2_TESTIGO2() {
        return CAMPO_RCD_APELLIDO2_TESTIGO2;
    }

    public String getCAMPO_RCD_PARTICULA_TESTIGO2() {
        return CAMPO_RCD_PARTICULA_TESTIGO2;
    }

    public String getCAMPO_RCD_NOMBRE1_DENUNCIANTE() {
        return CAMPO_RCD_NOMBRE1_DENUNCIANTE;
    }

    public String getCAMPO_RCD_NOMBRE2_DENUNCIANTE() {
        return CAMPO_RCD_NOMBRE2_DENUNCIANTE;
    }

    public String getCAMPO_RCD_NOMBRES_FUNCIONARIO_AUTORIZA() {
        return CAMPO_RCD_NOMBRES_FUNCIONARIO_AUTORIZA;
    }

    public String getCAMPO_RCD_DOC_ANTECEDENTE() {
        return CAMPO_RCD_DOC_ANTECEDENTE;
    }

    public String getCAMPO_RCD_NOMBRE1_TESTIGO1() {
        return CAMPO_RCD_NOMBRE1_TESTIGO1;
    }

    public String getCAMPO_RCD_NOMBRE2_TESTIGO1() {
        return CAMPO_RCD_NOMBRE2_TESTIGO1;
    }

    public String getCAMPO_RCD_NOTAS() {
        return CAMPO_RCD_NOTAS;
    }

    public String getCAMPO_RCD_NOTAS_IRG() {
        return CAMPO_RCD_NOTAS_IRG;
    }

    public String getCAMPO_RCD_NOMBRE1_TESTIGO2() {
        return CAMPO_RCD_NOMBRE1_TESTIGO2;
    }

    public String getCAMPO_RCD_NOMBRE2_TESTIGO2() {
        return CAMPO_RCD_NOMBRE2_TESTIGO2;
    }

    public String getCAMPO_RCD_TIPO_EVENTO_RCX() {
        return CAMPO_RCD_TIPO_EVENTO_RCX;
    }

    public String getCAMPO_RCD_ESTADO_PROCESO() {
        return CAMPO_RCD_ESTADO_PROCESO;
    }

    public String getCAMPO_RCD_NUM_CERTIFICADO_DEFUNCION() {
        return CAMPO_RCD_NUM_CERTIFICADO_DEFUNCION;
    }

    public String getCAMPO_RCD_ID_RCD() {
        return CAMPO_RCD_ID_RCD;
    }

    public String getCAMPO_RCD_IMAGEN() {
        return CAMPO_RCD_IMAGEN;
    }

    public String getCAMPO_RCD_LOTE() {
        return CAMPO_RCD_LOTE;
    }

    public String getCAMPO_RCD_FECHA_DIGITALIZACION() {
        return CAMPO_RCD_FECHA_DIGITALIZACION;
    }

    public String getCAMPO_RCD_USUARIO_IMAGEN() {
        return CAMPO_RCD_USUARIO_IMAGEN;
    }

    public String getCAMPO_RCD_TOMO() {
        return CAMPO_RCD_TOMO;
    }

    public String getCAMPO_RCD_FOLIO() {
        return CAMPO_RCD_FOLIO;
    }
    // </editor-fold>

    // <editor-fold desc="Getters Properties Campos RCM" defaultstate="collapsed">    
    public String getCAMPO_RCM_SERIAL() {
        return CAMPO_RCM_SERIAL;
    }

    public String getCAMPO_RCM_FECHA_INSCRIPCION() {
        return CAMPO_RCM_FECHA_INSCRIPCION;
    }

    public String getCAMPO_RCM_CODIGO_OFICINA_RCM() {
        return CAMPO_RCM_CODIGO_OFICINA_RCM;
    }

    public String getCAMPO_RCM_PAIS_CELEBRACION() {
        return CAMPO_RCM_PAIS_CELEBRACION;
    }

    public String getCAMPO_RCM_DPTO_CELEBRACION() {
        return CAMPO_RCM_DPTO_CELEBRACION;
    }

    public String getCAMPO_RCM_MPIO_CELEBRACION() {
        return CAMPO_RCM_MPIO_CELEBRACION;
    }

    public String getCAMPO_RCM_FECHA_CELEBRACION_MATRIMONIO() {
        return CAMPO_RCM_FECHA_CELEBRACION_MATRIMONIO;
    }

    public String getCAMPO_RCM_CLASE_ENTIDAD_QUE_ACREDITA_MATRIMONIO() {
        return CAMPO_RCM_CLASE_ENTIDAD_QUE_ACREDITA_MATRIMONIO;
    }

    public String getCAMPO_RCM_ENTIDAD_QUE_ACREDITA() {
        return CAMPO_RCM_ENTIDAD_QUE_ACREDITA;
    }

    public String getCAMPO_RCM_OTRA() {
        return CAMPO_RCM_OTRA;
    }

    public String getCAMPO_RCM_PRIMER_APELLIDO_CONTRAYENTE() {
        return CAMPO_RCM_PRIMER_APELLIDO_CONTRAYENTE;
    }

    public String getCAMPO_RCM_SEGUNDO_APELLIDO_CONTRAYENTE() {
        return CAMPO_RCM_SEGUNDO_APELLIDO_CONTRAYENTE;
    }

    public String getCAMPO_RCM_PRIMER_NOMBRE_CONTRAYENTE() {
        return CAMPO_RCM_PRIMER_NOMBRE_CONTRAYENTE;
    }

    public String getCAMPO_RCM_SEGUNDO_NOMBRE_CONTRAYENTE() {
        return CAMPO_RCM_SEGUNDO_NOMBRE_CONTRAYENTE;
    }

    public String getCAMPO_RCM_CLASE_DOC_CONTRAYENTE() {
        return CAMPO_RCM_CLASE_DOC_CONTRAYENTE;
    }

    public String getCAMPO_RCM_NUM_DOC_CONTRAYENTE() {
        return CAMPO_RCM_NUM_DOC_CONTRAYENTE;
    }

    public String getCAMPO_RCM_PRIMER_APELLIDO_DE_LA_CONTRAYENTE() {
        return CAMPO_RCM_PRIMER_APELLIDO_DE_LA_CONTRAYENTE;
    }

    public String getCAMPO_RCM_SEGUNDO_APELLIDO_DE_LA_CONTRAYENTE() {
        return CAMPO_RCM_SEGUNDO_APELLIDO_DE_LA_CONTRAYENTE;
    }

    public String getCAMPO_RCM_PRIMER_NOMBRE_DE_LA_CONTRAYENTE() {
        return CAMPO_RCM_PRIMER_NOMBRE_DE_LA_CONTRAYENTE;
    }

    public String getCAMPO_RCM_SEGUNDO_NOMBRE_DE_LA_CONTRAYENTE() {
        return CAMPO_RCM_SEGUNDO_NOMBRE_DE_LA_CONTRAYENTE;
    }

    public String getCAMPO_RCM_CLASE_DOC_DE_LA_CONTRAYENTE() {
        return CAMPO_RCM_CLASE_DOC_DE_LA_CONTRAYENTE;
    }

    public String getCAMPO_RCM_NUM_DOC_DE_LA_CONTRAYENTE() {
        return CAMPO_RCM_NUM_DOC_DE_LA_CONTRAYENTE;
    }

    public String getCAMPO_RCM_TIPO_DECLARANTE() {
        return CAMPO_RCM_TIPO_DECLARANTE;
    }

    public String getCAMPO_RCM_TIPO_DECLARANTE_JURIDICO() {
        return CAMPO_RCM_TIPO_DECLARANTE_JURIDICO;
    }

    public String getCAMPO_RCM_CLASE_DOC_DECLARANTE() {
        return CAMPO_RCM_CLASE_DOC_DECLARANTE;
    }

    public String getCAMPO_RCM_NUM_DOC_DECLARANTE() {
        return CAMPO_RCM_NUM_DOC_DECLARANTE;
    }

    public String getCAMPO_RCM_PRIMER_APELLIDO_DENUNCIANTE() {
        return CAMPO_RCM_PRIMER_APELLIDO_DENUNCIANTE;
    }

    public String getCAMPO_RCM_SEGUNDO_APELLIDO_DENUNCIANTE() {
        return CAMPO_RCM_SEGUNDO_APELLIDO_DENUNCIANTE;
    }

    public String getCAMPO_RCM_PRIMER_NOMBRE_DENUNCIANTE() {
        return CAMPO_RCM_PRIMER_NOMBRE_DENUNCIANTE;
    }

    public String getCAMPO_RCM_SEGUNDO_NOMBRE_DENUNCIANTE() {
        return CAMPO_RCM_SEGUNDO_NOMBRE_DENUNCIANTE;
    }

    public String getCAMPO_RCM_CLASE_MATRIMONIO() {
        return CAMPO_RCM_CLASE_MATRIMONIO;
    }

    public String getCAMPO_RCM_TIPO_DOC_ANTEDENTE() {
        return CAMPO_RCM_TIPO_DOC_ANTEDENTE;
    }

    public String getCAMPO_RCM_NUME_DOC_ANTECEDENTE() {
        return CAMPO_RCM_NUME_DOC_ANTECEDENTE;
    }

    public String getCAMPO_RCM_ENTIDAD_CAPITULACIONES() {
        return CAMPO_RCM_ENTIDAD_CAPITULACIONES;
    }

    public String getCAMPO_RCM_DESCRIPCION_ENTIDAD_CAPITULACIONES() {
        return CAMPO_RCM_DESCRIPCION_ENTIDAD_CAPITULACIONES;
    }

    public String getCAMPO_RCM_HIJOS_ADICIONALES() {
        return CAMPO_RCM_HIJOS_ADICIONALES;
    }

    public String getCAMPO_RCM_TOMO() {
        return CAMPO_RCM_TOMO;
    }

    public String getCAMPO_RCM_FOLIO() {
        return CAMPO_RCM_FOLIO;
    }

    public String getCAMPO_RCM_NUM_NOTARIA() {
        return CAMPO_RCM_NUM_NOTARIA;
    }

    public String getCAMPO_RCM_NUM_ESCRITURA() {
        return CAMPO_RCM_NUM_ESCRITURA;
    }

    public String getCAMPO_RCM_FECHA_OTROGAMIENTO_ESCRITURA() {
        return CAMPO_RCM_FECHA_OTROGAMIENTO_ESCRITURA;
    }

    public String getCAMPO_RCM_FUNCIONARIO_QUE_AUTORIZA() {
        return CAMPO_RCM_FUNCIONARIO_QUE_AUTORIZA;
    }

    public String getCAMPO_RCM_NOTAS() {
        return CAMPO_RCM_NOTAS;
    }

    public String getCAMPO_RCM_NOTAS_IRG() {
        return CAMPO_RCM_NOTAS_IRG;
    }

    public String getCAMPO_RCM_FECHA_NAC_EL_CONTRAYENTE() {
        return CAMPO_RCM_FECHA_NAC_EL_CONTRAYENTE;
    }

    public String getCAMPO_RCM_FECHA_NAC_LA_CONTRAYENTE() {
        return CAMPO_RCM_FECHA_NAC_LA_CONTRAYENTE;
    }

    public String getCAMPO_RCM_TIPO_EVENTO_RCX() {
        return CAMPO_RCM_TIPO_EVENTO_RCX;
    }

    public String getCAMPO_RCM_ESTADO_PROCESO() {
        return CAMPO_RCM_ESTADO_PROCESO;
    }

    public String getCAMPO_RCM_ID_RCM() {
        return CAMPO_RCM_ID_RCM;
    }

    public String getCAMPO_RCM_IMAGEN() {
        return CAMPO_RCM_IMAGEN;
    }

    public String getCAMPO_RCM_LOTE() {
        return CAMPO_RCM_LOTE;
    }

    public String getCAMPO_RCM_FECHA_DIGITALIZACION() {
        return CAMPO_RCM_FECHA_DIGITALIZACION;
    }

    public String getCAMPO_RCM_USUARIO_IMAGEN() {
        return CAMPO_RCM_USUARIO_IMAGEN;
    }

    public String getCAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_1() {
        return CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_1;
    }

    public String getCAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_2() {
        return CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_2;
    }

    public String getCAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_3() {
        return CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_3;
    }

    public String getCAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_4() {
        return CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_4;
    }

    public String getCAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_5() {
        return CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_5;
    }

    public String getCAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_6() {
        return CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_6;
    }

    public String getCAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_7() {
        return CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_7;
    }

    public String getCAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_8() {
        return CAMPO_RCM_DATOS_HIJOS_LEJITIMADOS_8;
    }

    public String getCAMPO_RCM_CODIGO_OFICINA_EL_CONTRAYENTE() {
        return CAMPO_RCM_CODIGO_OFICINA_EL_CONTRAYENTE;
    }

    public String getCAMPO_RCM_TIPO_REGISTRO_EL_CONTRAYENTE() {
        return CAMPO_RCM_TIPO_REGISTRO_EL_CONTRAYENTE;
    }

    public String getCAMPO_RCM_CODIGO_OFICINA_LA_CONTRAYENTE() {
        return CAMPO_RCM_CODIGO_OFICINA_LA_CONTRAYENTE;
    }

    public String getCAMPO_RCM_TIPO_REGISTRO_LA_CONTRAYENTE() {
        return CAMPO_RCM_TIPO_REGISTRO_LA_CONTRAYENTE;
    }

    public String getCAMPO_RCM_CODIGO_OFICINA_EL_DEMANDANTE() {
        return CAMPO_RCM_CODIGO_OFICINA_EL_DEMANDANTE;
    }

    public String getCAMPO_RCM_TIPO_REGISTRO_EL_DEMANDANTE() {
        return CAMPO_RCM_TIPO_REGISTRO_EL_DEMANDANTE;
    }
    // </editor-fold>

    // <editor-fold desc="Getters Properties Observaciones" defaultstate="collapsed">
    public String getOBSERVACIONES_FALTA_FECHA_INSCRIPCION() {
        return OBSERVACIONES_FALTA_FECHA_INSCRIPCION;
    }

    public String getOBSERVACIONES_FECHA_INSCRIPCION_INVALIDA() {
        return OBSERVACIONES_FECHA_INSCRIPCION_INVALIDA;
    }

    public String getOBSERVACIONES_NUIP_ALFANUMERICO_MAL_ASIGNADO() {
        return OBSERVACIONES_NUIP_ALFANUMERICO_MAL_ASIGNADO;
    }

    public String getOBSERVACIONES_ENMENDADURA_SIN_NOTA_DE_SALVEDAD() {
        return OBSERVACIONES_ENMENDADURA_SIN_NOTA_DE_SALVEDAD;
    }

    public String getOBSERVACIONES_FALTA_DILIGENCIAR_CASILLA_SEXO_DEL_INSCRITO() {
        return OBSERVACIONES_FALTA_DILIGENCIAR_CASILLA_SEXO_DEL_INSCRITO;
    }

    public String getOBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_EN_NOTA() {
        return OBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_EN_NOTA;
    }

    public String getOBSERVACIONES_INCONSISTENCIA_ENTRE_CASILLA_Y_LETRAS_DE_SEXO_DEL_INSCRITO() {
        return OBSERVACIONES_INCONSISTENCIA_ENTRE_CASILLA_Y_LETRAS_DE_SEXO_DEL_INSCRITO;
    }

    public String getOBSERVACIONES_INDICACION_DE_TOMO_Y_FOLIO_PARA_SERIAL_INTERNO() {
        return OBSERVACIONES_INDICACION_DE_TOMO_Y_FOLIO_PARA_SERIAL_INTERNO;
    }

    public String getOBSERVACIONES_FALTAN_NOMBRES_APELLIDOS_INSCRITO() {
        return OBSERVACIONES_FALTAN_NOMBRES_APELLIDOS_INSCRITO;
    }

    public String getOBSERVACIONES_OTRO_COMENTARIO() {
        return OBSERVACIONES_OTRO_COMENTARIO;
    }

    public String getOBSERVACIONES_CAMPOS_DEL_REGISTRO_ILEGIBLES() {
        return OBSERVACIONES_CAMPOS_DEL_REGISTRO_ILEGIBLES;
    }

    public String getOBSERVACIONES_OTRO_COMENTARIO_SIN_ANOMALIA() {
        return OBSERVACIONES_OTRO_COMENTARIO_SIN_ANOMALIA;
    }

    public String getOBSERVACIONES_FALTAN_DATOS_DE_LA_OFICINA_DE_REGISTRO() {
        return OBSERVACIONES_FALTAN_DATOS_DE_LA_OFICINA_DE_REGISTRO;
    }

    public String getOBSERVACIONES_FECHA_INSCRIPCION_ANTERIOR_ACTO_HECHO() {
        return OBSERVACIONES_FECHA_INSCRIPCION_ANTERIOR_ACTO_HECHO;
    }

    public String getOBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA() {
        return OBSERVACIONES_OTRO_COMENTARIO_CON_ANOMALIA;
    }

    public String getOBSERVACIONES_IDENTIFICACION_DEL_DECLARANTE_NO_IDONEA() {
        return OBSERVACIONES_IDENTIFICACION_DEL_DECLARANTE_NO_IDONEA;
    }

    public String getOBSERVACIONES_EL_DIFUNTO_FIGURA_COMO_ACTOR_EN_ESTE_REGISTRO_CIVIL() {
        return OBSERVACIONES_EL_DIFUNTO_FIGURA_COMO_ACTOR_EN_ESTE_REGISTRO_CIVIL;
    }

    public String getOBSERVACIONES_IDENTIFICACION_DEL_TESTIGO_NO_IDONEA() {
        return OBSERVACIONES_IDENTIFICACION_DEL_TESTIGO_NO_IDONEA;
    }

    public String getOBSERVACIONES_DOCUMENTO_ANTECEDENTE_NO_IDONEO() {
        return OBSERVACIONES_DOCUMENTO_ANTECEDENTE_NO_IDONEO;
    }

    public String getOBSERVACIONES_FECHA_ACTO_HECHO_INVALIDA() {
        return OBSERVACIONES_FECHA_ACTO_HECHO_INVALIDA;
    }

    public String getOBSERVACIONES_FALTA_FIRMA_DECLARANTE() {
        return OBSERVACIONES_FALTA_FIRMA_DECLARANTE;
    }

    public String getOBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_QUE_AUTORIZA_EL_REGISTRO() {
        return OBSERVACIONES_FALTA_FIRMA_DEL_FUNCIONARIO_QUE_AUTORIZA_EL_REGISTRO;
    }

    public String getOBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_1() {
        return OBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_1;
    }

    public String getOBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_2() {
        return OBSERVACIONES_FALTA_FIRMA_DEL_TESTIGO_2;
    }

    public String getOBSERVACIONES_FIRMA_DEL_FUNCIONARIO_NO_AUTORIZADO() {
        return OBSERVACIONES_FIRMA_DEL_FUNCIONARIO_NO_AUTORIZADO;
    }
    // </editor-fold>

    //<editor-fold defaultstate="collapsed" desc="Persistencia">
    public List<ObservacionesRCM> persistirObservacionesRcm(Integer idRcm) throws Exception {
        if (observacionesRCMList != null && !observacionesRCMList.isEmpty()) {
            for (ObservacionesRCM orcm : observacionesRCMList) {
                orcm.setId(null);
                orcm.setIdRCM(idRcm);
                daoObservacionesRCM.create(orcm);
            }
        }
        return observacionesRCMList;
    }

    public String getCAMPO_RCN_SERIAL() {
        return CAMPO_RCN_SERIAL;
    }

    public String getCAMPO_RCN_FECHA_INSRIPCION() {
        return CAMPO_RCN_FECHA_INSRIPCION;
    }

    public String getCAMPO_RCN_COD_OFICINA() {
        return CAMPO_RCN_COD_OFICINA;
    }

    public String getCAMPO_RCN_CLASE_DOC_IDENTIDAD_INSCRITO() {
        return CAMPO_RCN_CLASE_DOC_IDENTIDAD_INSCRITO;
    }

    public String getCAMPO_RCN_NUMERO_DOC_IDENTIDAD_INSCRTO() {
        return CAMPO_RCN_NUMERO_DOC_IDENTIDAD_INSCRTO;
    }

    public String getCAMPO_RCN_PRIMER_APELLIDO_INSCRITO() {
        return CAMPO_RCN_PRIMER_APELLIDO_INSCRITO;
    }

    public String getCAMPO_RCN_SEGUNDO_APELLIDO_INSCRITO() {
        return CAMPO_RCN_SEGUNDO_APELLIDO_INSCRITO;
    }

    public String getCAMPO_RCN_PRIMER_NOMBRE_INSCRITO() {
        return CAMPO_RCN_PRIMER_NOMBRE_INSCRITO;
    }

    public String getCAMPO_RCN_SEGUNDO_NOMBRE_INSCRITO() {
        return CAMPO_RCN_SEGUNDO_NOMBRE_INSCRITO;
    }

    public String getCAMPO_RCN_PARTICULA_INSCRITO() {
        return CAMPO_RCN_PARTICULA_INSCRITO;
    }

    public String getCAMPO_RCN_SEXO() {
        return CAMPO_RCN_SEXO;
    }

    public String getCAMPO_RCN_GRUPO_SANGUINEO() {
        return CAMPO_RCN_GRUPO_SANGUINEO;
    }

    public String getCAMPO_RCN_FACTOR_RH() {
        return CAMPO_RCN_FACTOR_RH;
    }

    public String getCAMPO_RCN_FECHA_DE_NACIMIENTO() {
        return CAMPO_RCN_FECHA_DE_NACIMIENTO;
    }

    public String getCAMPO_RCN_PAIS_NACIMIENTO_INSCRITO() {
        return CAMPO_RCN_PAIS_NACIMIENTO_INSCRITO;
    }

    public String getCAMPO_RCN_DEPTO_NACIMIENTO_INSCRITO() {
        return CAMPO_RCN_DEPTO_NACIMIENTO_INSCRITO;
    }

    public String getCAMPO_RCN_MPIO_NACIMIENTO_INSCRITO() {
        return CAMPO_RCN_MPIO_NACIMIENTO_INSCRITO;
    }

    public String getCAMPO_RCN_CORREG_NACIMIENTO_INSCRITO() {
        return CAMPO_RCN_CORREG_NACIMIENTO_INSCRITO;
    }

    public String getCAMPO_RCN_CLASE_DOC_IDENTIDAD_MADRE() {
        return CAMPO_RCN_CLASE_DOC_IDENTIDAD_MADRE;
    }

    public String getCAMPO_RCN_NUM_DOC_IDENTIDAD_MADRE() {
        return CAMPO_RCN_NUM_DOC_IDENTIDAD_MADRE;
    }

    public String getCAMPO_RCN_PRIMER_APELLIDO_MADRE() {
        return CAMPO_RCN_PRIMER_APELLIDO_MADRE;
    }

    public String getCAMPO_RCN_SEGUNDO_APELLIDO_MADRE() {
        return CAMPO_RCN_SEGUNDO_APELLIDO_MADRE;
    }

    public String getCAMPO_RCN_PRIMER_NOMBRE_MADRE() {
        return CAMPO_RCN_PRIMER_NOMBRE_MADRE;
    }

    public String getCAMPO_RCN_SEGUNDO_NOMBRE_MADRE() {
        return CAMPO_RCN_SEGUNDO_NOMBRE_MADRE;
    }

    public String getCAMPO_RCN_PARTICULA_MADRE() {
        return CAMPO_RCN_PARTICULA_MADRE;
    }

    public String getCAMPO_RCN_CLASE_DOC_IDENTIDAD_PADRE() {
        return CAMPO_RCN_CLASE_DOC_IDENTIDAD_PADRE;
    }

    public String getCAMPO_RCN_NUMERO_DOC_IDENTIDAD_PADRE() {
        return CAMPO_RCN_NUMERO_DOC_IDENTIDAD_PADRE;
    }

    public String getCAMPO_RCN_PRIMER_APELLIDO_PADRE() {
        return CAMPO_RCN_PRIMER_APELLIDO_PADRE;
    }

    public String getCAMPO_RCN_SEGUNDO_APELLIDO_PADRE() {
        return CAMPO_RCN_SEGUNDO_APELLIDO_PADRE;
    }
//    public String getCAMPO_RCN_PRIMER_APELLIDO_MADRE() {
//        return CAMPO_RCN_PRIMER_APELLIDO_MADRE;
//    }
//
//    public String getCAMPO_RCN_SEGUNDO_APELLIDO_MADRE() {
//        return CAMPO_RCN_SEGUNDO_APELLIDO_MADRE;
//    }
//
//    public String getCAMPO_RCN_PRIMER_NOMBRE_MADRE() {
//        return CAMPO_RCN_PRIMER_NOMBRE_MADRE;
//    }

//    public String getCAMPO_RCN_SEGUNDO_NOMBRE_MADRE() {
//        return CAMPO_RCN_SEGUNDO_NOMBRE_MADRE;
//    }
//
//    public String getCAMPO_RCN_PARTICULA_MADRE() {
//        return CAMPO_RCN_PARTICULA_MADRE;
//    }
//
//    public String getCAMPO_RCN_CLASE_DOC_IDENTIDAD_PADRE() {
//        return CAMPO_RCN_CLASE_DOC_IDENTIDAD_PADRE;
//    }
//
//    public String getCAMPO_RCN_NUMERO_DOC_IDENTIDAD_PADRE() {
//        return CAMPO_RCN_NUMERO_DOC_IDENTIDAD_PADRE;
//    }
//
//    public String getCAMPO_RCN_PRIMER_APELLIDO_PADRE() {
//        return CAMPO_RCN_PRIMER_APELLIDO_PADRE;
//    }
//
//    public String getCAMPO_RCN_SEGUNDO_APELLIDO_PADRE() {
//        return CAMPO_RCN_SEGUNDO_APELLIDO_PADRE;
//    }
    public String getCAMPO_RCN_PRIMER_NOMBRE_PADRE() {
        return CAMPO_RCN_PRIMER_NOMBRE_PADRE;
    }

    public String getCAMPO_RCN_SEGUNDO_NOMBRE_PADRE() {
        return CAMPO_RCN_SEGUNDO_NOMBRE_PADRE;
    }

    public String getCAMPO_RCN_TIPO_DECLARANTE() {
        return CAMPO_RCN_TIPO_DECLARANTE;
    }

    public String getCAMPO_RCN_TIPO_DECLARANTE_JURIDICO() {
        return CAMPO_RCN_TIPO_DECLARANTE_JURIDICO;
    }

    public String getCAMPO_RCN_CLASE_DOC_IDENTIDAD_DECLARANTE() {
        return CAMPO_RCN_CLASE_DOC_IDENTIDAD_DECLARANTE;
    }

    public String getCAMPO_RCN_NUM_DOC_IDENTIDAD_DECLARANTE() {
        return CAMPO_RCN_NUM_DOC_IDENTIDAD_DECLARANTE;
    }

    public String getCAMPO_RCN_PRIMER_APELLIDO_DENUNCIANTE() {
        return CAMPO_RCN_PRIMER_APELLIDO_DENUNCIANTE;
    }

    public String getCAMPO_RCN_SEGUNDO_APELLIDO_DENUNCIANTE() {
        return CAMPO_RCN_SEGUNDO_APELLIDO_DENUNCIANTE;
    }

    public String getCAMPO_RCN_PRIMER_NOMBRE_DENUNCIANTE() {
        return CAMPO_RCN_PRIMER_NOMBRE_DENUNCIANTE;
    }

    public String getCAMPO_RCN_SEGUNDO_NOMBRE_DENUNCIANTE() {
        return CAMPO_RCN_SEGUNDO_NOMBRE_DENUNCIANTE;
    }

    public String getCAMPO_RCN_PARTICULA_DENUNCIANTE() {
        return CAMPO_RCN_PARTICULA_DENUNCIANTE;
    }

    public String getCAMPO_RCN_CLASE_DOC_IDENTIDAD_TESTIGO1() {
        return CAMPO_RCN_CLASE_DOC_IDENTIDAD_TESTIGO1;
    }

    public String getCAMPO_RCN_NUM_DOC_IDENTIDAD_TESTIGO1() {
        return CAMPO_RCN_NUM_DOC_IDENTIDAD_TESTIGO1;
    }

    public String getCAMPO_RCN_PRIMER_APELLIDO_TESTIGO1() {
        return CAMPO_RCN_PRIMER_APELLIDO_TESTIGO1;
    }

    public String getCAMPO_RCN_SEGUNDO_APELLIDO_TESTIGO1() {
        return CAMPO_RCN_SEGUNDO_APELLIDO_TESTIGO1;
    }

    public String getCAMPO_RCN_PRIMER_NOMBRE_TESTIGO1() {
        return CAMPO_RCN_PRIMER_NOMBRE_TESTIGO1;
    }

    public String getCAMPO_RCN_SEGUNDO_NOMBRE_TESTIGO1() {
        return CAMPO_RCN_SEGUNDO_NOMBRE_TESTIGO1;
    }

    public String getCAMPO_RCN_PARTICULA_TESTIGO1() {
        return CAMPO_RCN_PARTICULA_TESTIGO1;
    }

    public String getCAMPO_RCN_CLASE_DOC_IDENTIDAD_TESTIGO2() {
        return CAMPO_RCN_CLASE_DOC_IDENTIDAD_TESTIGO2;
    }

    public String getCAMPO_RCN_NUM_DOC_IDENTIDAD_TESTIGO2() {
        return CAMPO_RCN_NUM_DOC_IDENTIDAD_TESTIGO2;
    }

    public String getCAMPO_RCN_PRIMER_APELLIDO_TESTIGO2() {
        return CAMPO_RCN_PRIMER_APELLIDO_TESTIGO2;
    }

    public String getCAMPO_RCN_SEGUNDO_APELLIDO_TESTIGO2() {
        return CAMPO_RCN_SEGUNDO_APELLIDO_TESTIGO2;
    }

    public String getCAMPO_RCN_PRIMER_NOMBRE_TESTIGO2() {
        return CAMPO_RCN_PRIMER_NOMBRE_TESTIGO2;
    }

    public String getCAMPO_RCN_SEGUNDO_NOMBRE_TESTIGO2() {
        return CAMPO_RCN_SEGUNDO_NOMBRE_TESTIGO2;
    }

    public String getCAMPO_RCN_PARTICULA_TESTIGO2() {
        return CAMPO_RCN_PARTICULA_TESTIGO2;
    }

    public String getCAMPO_RCN_PRIMERA_NACIONALIDAD_MADRE() {
        return CAMPO_RCN_PRIMERA_NACIONALIDAD_MADRE;
    }

    public String getCAMPO_RCN_SEGUNDA_NACIONALIDAD_MADRE() {
        return CAMPO_RCN_SEGUNDA_NACIONALIDAD_MADRE;
    }

    public String getCAMPO_RCN_PRIMERA_NACIONALIDAD_PADRE() {
        return CAMPO_RCN_PRIMERA_NACIONALIDAD_PADRE;
    }

    public String getCAMPO_RCN_SEGUNDA_NACIONALIDAD_PADRE() {
        return CAMPO_RCN_SEGUNDA_NACIONALIDAD_PADRE;
    }

    public String getCAMPO_RCN_TIPO_FILIACION() {
        return CAMPO_RCN_TIPO_FILIACION;
    }

    public String getCAMPO_RCN_DOC_ANTECEDENTE() {
        return CAMPO_RCN_DOC_ANTECEDENTE;
    }

    public String getCAMPO_RCN_NUM_CERTIFICADO_NACIDO_VIVO() {
        return CAMPO_RCN_NUM_CERTIFICADO_NACIDO_VIVO;
    }

    public String getCAMPO_RCN_RECONOCIMIENTO_PATERNO() {
        return CAMPO_RCN_RECONOCIMIENTO_PATERNO;
    }

    public String getCAMPO_RCN_NOMBRE_FUNCIONARIO_AUTORIZA() {
        return CAMPO_RCN_NOMBRE_FUNCIONARIO_AUTORIZA;
    }

    public String getCAMPO_RCN_NOTAS() {
        return CAMPO_RCN_NOTAS;
    }

    public String getCAMPO_RCN_NOTAS_IRG() {
        return CAMPO_RCN_NOTAS_IRG;
    }

    public String getCAMPO_RCN_PRIMERA_NACIONALIDAD_INSCRITO() {
        return CAMPO_RCN_PRIMERA_NACIONALIDAD_INSCRITO;
    }

//	public String getCAMPO_RCN_HORA_DE_NACIMIENTO() {
//		return CAMPO_RCN_HORA_DE_NACIMIENTO;
//	}
//    public String getCAMPO_RCN_HORA_DE_NACIMIENTO() {
//        return CAMPO_RCN_HORA_DE_NACIMIENTO;
//    }
    public String getCAMPO_RCN_TIPO_EVENTO_RCX() {
        return CAMPO_RCN_TIPO_EVENTO_RCX;
    }

    public String getCAMPO_RCN_ESTADO_PROCESO() {
        return CAMPO_RCN_ESTADO_PROCESO;
    }

    public String getCAMPO_RCN_ID_RCD() {
        return CAMPO_RCN_ID_RCD;
    }

    public String getCAMPO_RCN_IMAGEN() {
        return CAMPO_RCN_IMAGEN;
    }

    public String getCAMPO_RCN_LOTE() {
        return CAMPO_RCN_LOTE;
    }

    public String getCAMPO_RCN_FECHA_DIGITALIZACION() {
        return CAMPO_RCN_FECHA_DIGITALIZACION;
    }

    public String getCAMPO_RCN_USUARIO_IMAGEN() {
        return CAMPO_RCN_USUARIO_IMAGEN;
    }

    public String getCAMPO_RCN_TOMO() {
        return CAMPO_RCN_TOMO;
    }

    public String getCAMPO_RCN_FOLIO() {
        return CAMPO_RCN_FOLIO;
    }

    public String getCAMPO_RCN_OTRO_DOC_IDENTIDAD_INSCRTO() {
        return CAMPO_RCN_OTRO_DOC_IDENTIDAD_INSCRTO;
    }

    //</editor-fold>
}
