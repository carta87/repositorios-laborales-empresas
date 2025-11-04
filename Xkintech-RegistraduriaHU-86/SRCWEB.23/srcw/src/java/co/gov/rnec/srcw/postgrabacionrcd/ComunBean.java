/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.postgrabacionrcd;

import co.gov.rnec.srcw.business.cucomunes.EdicionSerialesSessionBean;
import co.gov.rnec.srcw.business.cucomunes.EspecificarOficinaBean;
import co.gov.rnec.srcw.business.cucomunes.NotasBean;
import co.gov.rnec.srcw.business.cucomunes.ObservacionesBean;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.serialinterno.SerialInternoBean;
import java.io.Serializable;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletRequest;

/**
 * Bean con funcionalidades comunes de la postGrabacion de un registro RCD
 *
 * @author Henry
 */
@ManagedBean(name = "comunBean")
public class ComunBean implements Serializable {

    //<editor-fold desc="Declarar Variables" defaultstate="collapsed">
    /**
     * Bandera que indica si se muestran los mensajes de las observaciones en
     * pantalla
     */
    protected final boolean MOSTRAR_MENSAJES_OBSERVACIONES = false;

    /**
     * Bandera que indica si la observacion fue asignada por el sistema
     */
    protected final boolean OBSERVACION_ASIGNADA_POR_SISTEMA = true;

    /**
     * Bean que maneja las observaciones del registro
     */
    @ManagedProperty(value = "#{observacionesBean}")
    protected ObservacionesBean observacionesBean;

    /**
     * Bean que maneja las consultas a la base de datos para la postGrabacion de
     * RCD
     */
    @ManagedProperty(value = "#{postGrabacionRCDConsultasBean}")
    protected PostGrabacionRCDConsultasBean postGrabacionRCDConsultasBean;

    /**
     * Bean que maneja las notas del registro
     */
    @ManagedProperty(value = "#{notasBean}")
    protected NotasBean notasBean;

    /**
     * Bean que maneja la especificacion de la oficina de registro
     */
    @ManagedProperty(value = "#{especificarOficinaBean}")
    protected EspecificarOficinaBean especificarOficinaBean;

    /**
     * Bean que maneja la logica de negocio de la generacion del serial interno
     */
    @ManagedProperty(value = "#{serialInternoBean}")
    protected SerialInternoBean serialInternoBean;

    /**
     * Bean que maneja la logica de la edicion de seriales
     */
    @ManagedProperty(value = "#{edicionSerialesSessionBean}")
    protected EdicionSerialesSessionBean edicionSerialesSessionBean;
    // </editor-fold>

    // <editor-fold desc="Declarar Properties" defaultstate="collapsed">
    //Implicados
    protected final String IMPLICADO_EL_INSCRITO = PropertyGetter.getConfigProperty("IMPLICADO_EL_INSCRITO");
    protected final String IMPLICADO_EL_DENUNCIANTE = PropertyGetter.getConfigProperty("IMPLICADO_EL_DENUNCIANTE");
    protected final String IMPLICADO_EL_TESTIGO = PropertyGetter.getConfigProperty("IMPLICADO_EL_TESTIGO");
    protected final String IMPLICADO_EL_TESTIGO2 = PropertyGetter.getConfigProperty("IMPLICADO_EL_TESTIGO2");
    //Estados del Registro
    protected final String ESTADO_AUTORIZADO = PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO");
    protected final String ESTADO_CONFIRMACION_GRABADO = PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO");
    protected final String ESTADO_GRABADO = PropertyGetter.getConfigProperty("ESTADO_GRABADO");
    protected final String ESTADO_INVALIDO = PropertyGetter.getConfigProperty("ESTADO_INVALIDO");
    protected final String ESTADO_ESTADO_INTERFACE_IRG = PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG");
    protected final String ESTADO_OTORGADO = PropertyGetter.getConfigProperty("ESTADO_OTORGADO");
    //Tipos de Evento
    protected final String TIPO_EVENTO_POSTGRABACION_INSCRIPCION = PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION");
    protected final String TIPO_EVENTO_POSTGRABACION_REEMPLAZO = PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO");
    //Tipos de Documento
    protected final String TIPO_DOCUMENTO_CEDULA = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA");
    protected final String TIPO_DOCUMENTO_TARJETA_IDENTIDAD = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD");
    protected final String TIPO_DOCUMENTO_SIN_INFORMACION = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION");
    protected final String TIPO_DOCUMENTO_SIN_TESTIGO = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO");
    protected final String TIPO_DOCUMENTO_REGISTRO_CIVIL = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_REGISTRO_CIVIL");
    protected final String TIPO_DOCUMENTO_TOMO_FOLIO = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TOMO_FOLIO");
    //Estados Sexo
    protected final String SEXO_FEMENINO = PropertyGetter.getConfigProperty("SEXO_FEMENINO");
    protected final String SEXO_MASCULINO = PropertyGetter.getConfigProperty("SEXO_MASCULINO");
    protected final String SEXO_VACIO = PropertyGetter.getConfigProperty("SEXO_VACIO");
    //Tipo Registro
    protected final String TIPO_REGISTRO_DEFUNCION = PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION");
    //Tipos Documento Antecedente
    protected final String TIPO_DOCUMENTO_ANTECEDENTE_AUTORIZACION_JUDICIAL = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_AUTORIZACION_JUDICIAL");
    protected final String TIPO_DOCUMENTO_ANTECEDENTE_ORDEN_JUDICIAL = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_ORDEN_JUDICIAL");
    protected final String TIPO_DOCUMENTO_ANTECEDENTE_SENTENCIA_JUDICIAL = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_SENTENCIA_JUDICIAL");
    protected final String TIPO_DOCUMENTO_ANTECEDENTE_SIN_INFORMACION = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_SIN_INFORMACION");
    protected final String TIPO_DOCUMENTO_ANTECEDENTE_OTRO = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_OTRO");
    //Tipos Declarante
    protected final String TIPO_DECLARANTE_NATURAL = PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL");
    protected final String TIPO_DECLARANTE_JURIDICO = PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO");
    //Codigos Notas
    protected final String NOTA_REEMPLAZA_A = PropertyGetter.getConfigProperty("NOTA_REEMPLAZO");
    protected final String NOTA_REEMPLAZADO_POR = PropertyGetter.getConfigProperty("NOTA_REEMPLAZADO");
    protected final String NOTA_OTRO_COMENTARIO = PropertyGetter.getConfigProperty("OTRO_COMENTARIO");
    // </editor-fold>

    // <editor-fold desc="Lanzar Mensaje" defaultstate="collapsed">
    /**
     * Se encarga de lanzar un mensaje en la pantalla
     *
     * @param tipo El tipo de mensaje a lanzar
     * @param titulo El titulo del mensaje
     * @param mensaje El contenido del mensaje
     */
    protected void lanzarMensaje(FacesMessage.Severity tipo, String titulo, String mensaje) {
        FacesMessage msg = new FacesMessage(tipo, titulo, mensaje);
        FacesContext.getCurrentInstance().addMessage(null, msg);
    }

    /**
     * @param idComponente El id del componente al cual se le agrega el mensaje
     * @param tipo El tipo de mensaje a lanzar
     * @param titulo El titulo del mensaje
     * @param mensaje El contenido del mensaje
     */
    protected void lanzarMensaje(String idComponente, FacesMessage.Severity tipo, String titulo, String mensaje) {
        FacesMessage msg = new FacesMessage(tipo, titulo, mensaje);
        FacesContext.getCurrentInstance().addMessage(idComponente, msg);
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Fecha Formateada" defaultstate="collapsed">
    /**
     * Formatea la fecha a String para que se visualize de forma entendible
     *
     * @param fecha La fecha a formateaar
     * @return La fecha formateada
     */
    public String obtenerFechaFormateada(Date fecha) {
        if (fecha != null) {
            DateFormat df = new SimpleDateFormat("dd/MM/yyyy");
            String fechaFormateada = df.format(fecha);
            return fechaFormateada;
        }
        return null;
    }
    // </editor-fold>   

    // <editor-fold desc="Obtener Ip Cliente" defaultstate="collapsed">
    /**
     * Obtiene la ip del cliente
     *
     * @return La ip del cliente
     */
    protected String getIpClient() {
        return ((HttpServletRequest) FacesContext.getCurrentInstance().
                getExternalContext().getRequest()).getRemoteAddr();
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Usuario Logueado" defaultstate="collapsed">
    /**
     * Obtiene el userLogin en sesión
     *
     * @return El usuario
     */
    protected String getUserLogin() {
        String ret;
        ret = (String) this.getFromSession("login");
        return ret;
    }
    // </editor-fold>

    // <editor-fold desc="Obtener Objeto de Sesion" defaultstate="collapsed">
    /**
     * Obtiene un objeto en sesión
     *
     * @param nameOnSession Objeto en sesión a retornar
     * @return Objeto de sesión
     */
    private Object getFromSession(String nameOnSession) {
        ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
        Map<String, Object> sessionMap = externalContext.getSessionMap();
        return sessionMap.get(nameOnSession);
    }
    // </editor-fold>

    // <editor-fold desc="Getters y Setters" defaultstate="collapsed">
    public ObservacionesBean getObservacionesBean() {
        return observacionesBean;
    }

    public void setObservacionesBean(ObservacionesBean observacionesBean) {
        this.observacionesBean = observacionesBean;
    }

    public PostGrabacionRCDConsultasBean getPostGrabacionRCDConsultasBean() {
        return postGrabacionRCDConsultasBean;
    }

    public void setPostGrabacionRCDConsultasBean(PostGrabacionRCDConsultasBean postGrabacionRCDConsultasBean) {
        this.postGrabacionRCDConsultasBean = postGrabacionRCDConsultasBean;
    }

    public NotasBean getNotasBean() {
        return notasBean;
    }

    public void setNotasBean(NotasBean notasBean) {
        this.notasBean = notasBean;
    }

    public EspecificarOficinaBean getEspecificarOficinaBean() {
        return especificarOficinaBean;
    }

    public void setEspecificarOficinaBean(EspecificarOficinaBean especificarOficinaBean) {
        this.especificarOficinaBean = especificarOficinaBean;
    }

    public SerialInternoBean getSerialInternoBean() {
        return serialInternoBean;
    }

    public void setSerialInternoBean(SerialInternoBean serialInternoBean) {
        this.serialInternoBean = serialInternoBean;
    }

    public EdicionSerialesSessionBean getEdicionSerialesSessionBean() {
        return edicionSerialesSessionBean;
    }

    public void setEdicionSerialesSessionBean(EdicionSerialesSessionBean edicionSerialesSessionBean) {
        this.edicionSerialesSessionBean = edicionSerialesSessionBean;
    }
    // </editor-fold>
}
