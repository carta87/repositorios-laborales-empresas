package co.gov.rnec.srcw.editarregistrocivil;

import co.gov.rnec.srcw.business.ani.CtrlAsignarNUIP;
import co.gov.rnec.srcw.business.dto.LibroVariosDTO;
import co.gov.rnec.srcw.business.dto.NotasDTO;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ActualizacionesSirc;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.FormularioEvento;
import co.gov.rnec.srcw.model.GrupoSang;
import co.gov.rnec.srcw.model.GrupoSangPK;
import co.gov.rnec.srcw.model.LibroVarios;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import co.gov.rnec.srcw.utilities.Utilidades;
import co.gov.rnec.srcw.view.logistica.VCRCGeneral;
import co.gov.rnec.srcw.web.AbstractCtrl;
import co.gov.rnec.srcw.web.rcn.ManageBeanReemplazoRCN;
import java.io.Serializable;
import java.math.BigInteger;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Function;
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
import org.primefaces.event.FlowEvent;

/**
 * Clase control usada para realizar la edición de Reemplazo RCN.
 * <p>
 * Diseñado para manejar la lógica de negocio asociada con la edición de
 * registros de Reemplazo RCN, en un contexto de gestión de registros
 * civiles.</p>
 * <p>
 * Creado para la HU-86 </p>
 *
 * @author David Santana - Nitolo - 2023/12/12
 */
@ViewScoped
@ManagedBean
public class EdicionBeanReemplazoRCN extends AbstractCtrl implements Serializable {


    private static final Logger LOG = Logger.getLogger(EdicionBeanReemplazoRCN.class.getName());

    /**
     * Identificador del tipo declarante natural.
     */
    private static final String CODIGO_OTRO_COMENTARIO = PropertyGetter.getConfigProperty("OTRO_COMENTARIO");
    
    /**
     * Variable que permite acceso a los mensajes globales
     */
    private static final ResourceBundle MENSAJES_GENERALES = ResourceBundle.getBundle(AbstractCtrl.MENSAJES_GLOBALES);

    /**
     * Dao de RCN.
     */
    private JpaGenericController<Rcn> daoRcn;

    /**
     * Dao Estados
     */
    protected JpaGenericController<Estados> daoEstados;

    /**
     * Dao TipoDocRCx.
     */
    protected JpaGenericController<TipoEventoRCx> daoTipoEventoRcx;

    /**
     * Objeto para la presentación de mensajes al usuario.
     */
    private ResourceBundle mensajes;

    /**
     * Objeto usado para la construcción de los mensajes mostrados al usuario.
     */
    private MessageFormat formatter;

    /**
     * Objeto con la información de la oficinal a la cual pertenece el usuario.
     */
    private Oficina oficina;

    /**
     * Nombre de usuario que realiza el proceso de edición.
     */
    private SgrUsuario usuario;

    /**
     * Indica el módulo de la funcionalidad.
     */
    private String modulo;

    /**
     * Indica el ítem de la funcionalidad.
     */
    private String itemString;

    /**
     * Permitirá controlar la habilitación de cargue de datos.
     */
    private boolean cargarDatosFormulario;

    /**
     * Objeto ayudante para dar formato a las fechas así "dd/MM/yyyy".
     */
    private SimpleDateFormat simpleDateFormat;

    /**
     * Almacena valor de serial encontrado en las notas.
     */
    private Long serialAntiguo;

    /**
     * Almacena valor de fecha inscripcion encontrado en las notas.
     */
    private Date fechaAntigua;
    
    /**
     * Indica la habilitación de cargar notas.
     */
    private boolean cargarNotasGrabadas;
    
    /**
     * Objeto de libro de varios para edicion.
     */
    private LibroVarios libroVariosEdicion;
    
    /**
     * Almacena valor de serial encontrado en la base de datos
     */ 
    private String numeroSerialDB;
    /**
     * Almacena valor de fecha inscripcion encontrado en la base de datos.
     */
    private String fechaInscripcionDB;
    
    /**
     * Método para truncar el texto del campo textArea con longitud de 500 caracteres
     * @param texto texto a modificar
     * @return texto modificado
     */
    private String truncarTexto(String texto){
        return texto.length() > 500 ? texto.substring(0, 500) : texto;
    }

    /**
     * Bean permite acceder a funcionalidades necesarias para la edicion.
     */
    @ManagedProperty("#{ManageBeanReemplazoRCN}")
    private ManageBeanReemplazoRCN reemplazoSerialRCN;

    /**
     * Inicializa los atributos del control necesarios para la generación del
     * formulario de edición.
     */
    @PostConstruct
    private void buildCtrl() {

        //incializacion de DAO
        daoRcn = new JpaGenericController<>(Rcn.class);
        daoEstados = new JpaGenericController<>(Estados.class);
        daoTipoEventoRcx = new JpaGenericController<>(TipoEventoRCx.class);

        String idioma = (String) super.getFromSession("language");

        if (idioma == null || idioma.isEmpty()) {
            idioma = PropertyGetter.getConfigProperty("IDIOMA_BASE");
        }

        Locale locale = new Locale(idioma);
        mensajes = ResourceBundle.getBundle(AbstractCtrl.MENSAJES_GLOBALES);
        formatter = new MessageFormat("", locale);

        oficina = (Oficina) this.getFromSession("oficina");
        usuario = (SgrUsuario) super.getFromSession("usuario");
        modulo = (String) super.getRequestParameterMap().get("modulo");
        itemString = (String) super.getRequestParameterMap().get("item");
        simpleDateFormat = new SimpleDateFormat(DateOperations.DATE_FORMAT_DD_MM_YYYY);
        cargarNotasGrabadas = true;
        reemplazoSerialRCN.setMostrarConfirmacionImprimirBorradorEdicion(false);
    }

    /**
     * Se encarga de recuperar los datos almacenados en la sección para el
     * formulario de edicion.
     */
    public void recuperarDatos() {
        //Se recupera datos para formulario de edicion.
        Rcn rcnEdicionSeriales = (Rcn) super.getFromSession("EdicionSerialRC");
        if (!cargarDatosFormulario && rcnEdicionSeriales != null) {
            reemplazoSerialRCN.setRcn(rcnEdicionSeriales);
            reemplazoSerialRCN.setFechaInscripcionReemplazo(rcnEdicionSeriales.getFechaInscripcion());
            this.reemplazoSerialRCN.setControlGeneral(new VCRCGeneral());
            reemplazoSerialRCN.setTipoDocAntecedente(reemplazoSerialRCN.getControlGeneral().getListadoDocAntecedentesRCx(String.valueOf(reemplazoSerialRCN.getReemplazoRCNServicio().getItemReemplazoRcn())));
            reemplazoSerialRCN.setTipoDocSeleccionado(rcnEdicionSeriales.getTipoDocAntecedente().getCodTipoDocAntecedente());
            if (rcnEdicionSeriales.getSerial() != null) {
                reemplazoSerialRCN.setSerialAReemplazarRCN(rcnEdicionSeriales.getSerial());
            }
            reemplazoSerialRCN.setRcn(rcnEdicionSeriales);
            reemplazoSerialRCN.setOldRcn(rcnEdicionSeriales);
            HttpSession sesion = (HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(false);
            sesion.removeAttribute("EdicionSerialRC");
            numeroSerialDB = reemplazoSerialRCN.getRcn().getSerial();
            fechaInscripcionDB = String.valueOf(reemplazoSerialRCN.getRcn().getFechaInscripcion());
            //Alista los motivos de reemplazo
            reemplazoSerialRCN.changeDocAntecedente();

            //Alista los campos de descripción de documento antecedente y descripción declarante jurídico. 
            NotasDTO listaNotasRecuperadas = new NotasDTO();
            listaNotasRecuperadas.getListNotasDTO(NotaParser.stringToNotas(reemplazoSerialRCN.getRcn().getNotas()))
                    .forEach(nota -> {
                        if (rcnEdicionSeriales.getSerial() == null
                                && PropertyGetter.getConfigProperty("NOTA_REEMPLAZO").equals(String.valueOf(nota.getNota().getCodNota()))) {
                            String[] descr = nota.getNota().getDescripcionUsuario().split(PropertyGetter.getConfigProperty("TEXTO_REEMPLAZO_SEPARADOR"));
                            reemplazoSerialRCN.setSerialAReemplazarRCN(descr[1]);
                            serialAntiguo = (Long) Long.parseLong(descr[1]);
                            String fechaProcesada = DateOperations.getConvertFechaYYYYMMDD(descr[3],
                                    DateOperations.DATE_FORMAT_DDMMYYYY,
                                    DateOperations.DATE_FORMAT_DD_MM_YYYY);
                            Date fecha = DateOperations.getFecha(fechaProcesada, DateOperations.DATE_FORMAT_DD_MM_YYYY);
                            fechaAntigua = fecha;
                            reemplazoSerialRCN.getRcn().setSerial(String.valueOf(serialAntiguo));
                            reemplazoSerialRCN.getRcn().setFechaInscripcion(fechaAntigua);
                            reemplazoSerialRCN.getOldRcn().setSerial(String.valueOf(serialAntiguo));
                            reemplazoSerialRCN.getOldRcn().setFechaInscripcion(fechaAntigua);
                            reemplazoSerialRCN.setFechaInscripcionRCN(fechaProcesada);
                            reemplazoSerialRCN.setFechaInscripcionReemplazo(fechaAntigua);
                        }
                        reemplazoSerialRCN.getAntecedentesDocs().forEach(antecedentesDoc -> {
                            String valorBuscar = reemplazoSerialRCN.getTipoDocSeleccionado() + " - ";
                            if (nota.getNota().getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                                    && nota.getNota().getDescripcionUsuario().startsWith(valorBuscar)) {
                                reemplazoSerialRCN.setDescripcionAntecedente(nota.getNota().getDescripcionUsuario().substring(5));
                            }
                        });
                        
                        reemplazoSerialRCN.getListadoDeclarantesJuridicos().forEach(tipoDeclaranteJuridicoRCx -> {
                            String valorBuscar = tipoDeclaranteJuridicoRCx.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - ";
                            if (nota.getNota().getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                                    && nota.getNota().getDescripcionUsuario().startsWith(valorBuscar)) {
                                reemplazoSerialRCN.setDescripcionDeclarante(nota.getNota().getDescripcionUsuario().substring(6));
                            }
                        });
                    });

            //Activa el panel de búsqueda y pestañas.
            reemplazoSerialRCN.setMostrarPestanias(true);
            reemplazoSerialRCN.setNumeroPestanias(10);
            reemplazoSerialRCN.setVerificacionPanelDocumentoAntecedente(true);
            recuperarMotivosReemplazo();

            //Usada para recuperar datos en solo una ocasión.
            cargarDatosFormulario = true;
            RequestContext.getCurrentInstance().update("mainForm:panelDocAntecedenteMotivo");
            reemplazoSerialRCN.setBloquearSerialfechaBusqueda(true);
        }
    }

    /**
     * Se encarga de recuperar las notas almacenadas en base de datos, siempre y
     * cuando el usuario no cambie el documento antecedente antes de llegar a la
     * pestaña de notas.
     */
    private void recuperarMotivosReemplazo() {
        List<Notas> listaTemporal = new ArrayList<>(NotaParser.stringToNotas(reemplazoSerialRCN.getRcn().getNotas()));

        if (!listaTemporal.isEmpty()) {

            //Se excluye nota de descripción documento antecedente.
            NotaParser.stringToNotas(reemplazoSerialRCN.getRcn().getNotas()).forEach(nota -> {
                reemplazoSerialRCN.getTipoDocAntecedente().forEach(antecedentesDoc -> {
                    String valorBuscar = antecedentesDoc.getCodTipoDocAntecedente() + " - ";
                    if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                            && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                        listaTemporal.remove(nota);
                    }
                });

                //Se excluye nota de descripción declarante jurídico.
                reemplazoSerialRCN.getListadoDeclarantesJuridicos().forEach(tipoDeclaranteJuridicoRCx -> {
                    String valorBuscar = tipoDeclaranteJuridicoRCx.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - ";
                    if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                            && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                        listaTemporal.remove(nota);
                    }
                });

                //Se excluye nota de reemplazo
                if (PropertyGetter.getConfigProperty("NOTA_REEMPLAZO").equals(String.valueOf(nota.getCodNota()))) {
                    listaTemporal.remove(nota);
                }
            });

            //Se asigna valor a las notas recuperadas a la tabla de notas.
            List<Integer> listaMotivosSelecionados = new ArrayList<>();
            listaTemporal.forEach(nota -> {
                reemplazoSerialRCN.getMotivosReemplazo().forEach(motivos -> {
                    if (nota.getCodNota().equals(motivos.getCodNota().getCodNota())) {
                        listaMotivosSelecionados.add(motivos.getIdAntecedenteNota());
                    }
                });
            });
            reemplazoSerialRCN.setMotivosReemplazoSelected(listaMotivosSelecionados);
            reemplazoSerialRCN.vistaLibroVariosPestaniaBusqueda();
        }
    }

    /**
     * Se encarga de realizar validaciones según la pestaña para habilitar la
     * actual y procesos que deberá ejecutar en cada una y realizar su
     * actualización.
     * 
     * <p>Modificación</p>
     * <p>HU-91 se modifica llamado al método de prepararNotasBorrador</p>
     * <p>Autor David Santana - Nitolo - 2024/03/21.</p>
     * 
     * @param event recibido de la vista.
     * @return nombre de pestaña a mostrar.
     */
    public String handleFlow(final FlowEvent event) {

        reemplazoSerialRCN.setPestaniaActual(event.getOldStep());
        reemplazoSerialRCN.setPestaniaProxima(event.getNewStep());
        reemplazoSerialRCN.setTextoBotonSiguiente(reemplazoSerialRCN.getSIGUIENTE_TEXTO());
        this.reemplazoSerialRCN.setTeclaAccesoBotonSiguiente("S");
        if (reemplazoSerialRCN.getPestaniaProxima().equals("busqueda")) {
            reemplazoSerialRCN.setPestaniaActual("");
            reemplazoSerialRCN.setNumeroActual(1);
            reemplazoSerialRCN.setContinuarPestanaOficinaRegistro(false);
            reemplazoSerialRCN.setBloquearNumeroDocumetoInscrito(false);
            reemplazoSerialRCN.setAsignarNUIP(false);
            reemplazoSerialRCN.getReemplazoRCNServicio().setHabilitaCampoGrupoSanguineo(false);
            reemplazoSerialRCN.getReemplazoRCNServicio().setHabilitaCampoLugarNacimiento(false);
            reemplazoSerialRCN.getReemplazoRCNServicio().setHabilitaCampoNacionalidadInscrito(false);
            reemplazoSerialRCN.getReemplazoRCNServicio().setHabilitaCampoTipoFiliacion(false);
            reemplazoSerialRCN.getReemplazoRCNServicio().setHabilitaCampoPrimeraNacionalidadMadre(false);
            reemplazoSerialRCN.getReemplazoRCNServicio().setHabilitaCampoPrimeraNacionalidadPadre(false);
            reemplazoSerialRCN.getReemplazoRCNServicio().setHabilitaCampoSegundaNacionalidadMadre(false);
            reemplazoSerialRCN.getReemplazoRCNServicio().setHabilitaCampoSegundaNacionalidadPadre(false);
            reemplazoSerialRCN.getRcn().setSerial(String.valueOf(serialAntiguo));
            reemplazoSerialRCN.getRcn().setFechaInscripcion(fechaAntigua);
            reemplazoSerialRCN.setFechaInscripcionReemplazo(fechaAntigua);
            reemplazoSerialRCN.setSerialAReemplazarRCN(String.valueOf(serialAntiguo));
        }else if (reemplazoSerialRCN.getPestaniaProxima().equals("oficinaRegistro")) {
            reemplazoSerialRCN.setNumeroActual(2);
            try {
                reemplazoSerialRCN.getRcn().setSerial(numeroSerialDB);
                String dateFormat = "yyyy-MM-dd";
                SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
                Date fecha = sdf.parse(fechaInscripcionDB);
                reemplazoSerialRCN.getRcn().setFechaInscripcion(fecha);
                String fechaInscripcionString = null;
                if (fechaInscripcionDB != null) {
                if (fechaInscripcionDB.length() == 10) {
                        String dia = fechaInscripcionDB.substring(8, 10);
                        String mes = fechaInscripcionDB.substring(5, 7);
                        String año = fechaInscripcionDB.substring(0, 4);
                        fechaInscripcionString = dia + "/" + mes + "/" + año;
                    }
                }             
                reemplazoSerialRCN.setFechaInscripcionRCN(fechaInscripcionString);
                reemplazoSerialRCN.setFechaInscripcionReemplazo(fecha);
                reemplazoSerialRCN.setSerialAReemplazarRCN(numeroSerialDB);
            } catch (Exception e) {
                LOG.log(Level.SEVERE, this.getClass().getSimpleName(), e);
            }

        } else if (reemplazoSerialRCN.getPestaniaProxima().equals("datosNacimiento")) {
            reemplazoSerialRCN.setNumeroActual(3);
        } else if (reemplazoSerialRCN.getPestaniaProxima().equals("padres")) {
            reemplazoSerialRCN.setNumeroActual(4);
        } else if (reemplazoSerialRCN.getPestaniaProxima().equals("tipoDeclarante")) {
            reemplazoSerialRCN.setNumeroActual(5);
        } else if (reemplazoSerialRCN.getPestaniaProxima().equals("testigos")) {
            reemplazoSerialRCN.setNumeroActual(6);
        } else if (reemplazoSerialRCN.getPestaniaProxima().equals("notas")) {
            reemplazoSerialRCN.getOldRcn().setSerial(String.valueOf(serialAntiguo));
            reemplazoSerialRCN.getOldRcn().setFechaInscripcion(fechaAntigua);
            reemplazoSerialRCN.setNumeroActual(7);
        } else if (reemplazoSerialRCN.getPestaniaProxima().equals("borrador")) {
            reemplazoSerialRCN.setNumeroActual(8);
        } else if (reemplazoSerialRCN.getPestaniaProxima().equals("libroVarios") && reemplazoSerialRCN.isActivaLibroVarios()) {
            reemplazoSerialRCN.setNumeroActual(9);
        } else if (reemplazoSerialRCN.getPestaniaProxima().equals("imprimirBorrador") && !reemplazoSerialRCN.isActivaLibroVarios()) {
            reemplazoSerialRCN.setNumeroActual(9);
        } else if (reemplazoSerialRCN.getPestaniaProxima().equals("imprimirBorrador") && reemplazoSerialRCN.isActivaLibroVarios()) {
            reemplazoSerialRCN.setNumeroActual(10);
        }
        switch (reemplazoSerialRCN.getPestaniaActual()) {
            case "busqueda":
                if (Utilidades.isEmptyOrNullable(reemplazoSerialRCN.getTipoDocSeleccionado())) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "alert.documento.antecedente", FacesMessage.SEVERITY_ERROR);
                }

                if (reemplazoSerialRCN.getMotivosReemplazoSelected() != null
                        && reemplazoSerialRCN.getMotivosReemplazoSelected().isEmpty()) {
                    super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "alert.motivo.reemplazo.requerido", FacesMessage.SEVERITY_ERROR);
                }
                if (!Utilidades.isEmptyOrNullable(reemplazoSerialRCN.getTipoDocSeleccionado())
                        && reemplazoSerialRCN.getMotivosReemplazoSelected() != null
                        && !reemplazoSerialRCN.getMotivosReemplazoSelected().isEmpty()) {
                    reemplazoSerialRCN.setOperacion("V");
                    reemplazoSerialRCN.continuarVerificacionReemplazoRCN();
                    int contador = 0;
                    for (Notas motivo : reemplazoSerialRCN.getMotivos()) {
                        if (!reemplazoSerialRCN.isContinuarPestanaOficinaRegistro() 
                                && motivo.getCodNota() == Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_ADOPCION")) 
                                && (reemplazoSerialRCN.getTipoDocSeleccionado().equals("DA") 
                                || reemplazoSerialRCN.getTipoDocSeleccionado().equals("SU")) 
                                && !reemplazoSerialRCN.isBloquearSerialfechaBusqueda()) {
                            contador++;
                            reemplazoSerialRCN.getReemplazoRCNServicio().setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "alert.sentencia.nuip"
                            ));
                            RequestContext.getCurrentInstance().update("mainForm:idDialogoMotivoReemplazo");
                            reemplazoSerialRCN.getReemplazoRCNServicio().setContexto(RequestContext.getCurrentInstance());
                            reemplazoSerialRCN.getReemplazoRCNServicio().getContexto().execute("modalMotivosReemplazo();");
                        }
                    }
                    if (contador == 0) {
                        reemplazoSerialRCN.verificarMotivosReemplazo();
                    }

                }
                //Utilizado para mostrar los campos superiores del formulario: serial y fecha de inscripción.
                RequestContext.getCurrentInstance().execute("controlSiguiente.setUpdateWizard()");

                break;
            case "oficinaRegistro":
                if (!reemplazoSerialRCN.getPestaniaProxima().equals("busqueda")) {
                    if (reemplazoSerialRCN.getPestaniaProxima().equals("datosNacimiento")) {
                        try {
                            if (reemplazoSerialRCN.getRcn().getPaisNacimientoInscrito() != null) {
                                reemplazoSerialRCN.getRcn().setPaisNacimientoInscrito(reemplazoSerialRCN.getReemplazoRCNServicio().buscarPais(reemplazoSerialRCN.getRcn().getPaisNacimientoInscrito().getCodPais()));
                                this.reemplazoSerialRCN.setListadoDepartamentos(reemplazoSerialRCN.getReemplazoRCNServicio().consultarDepartamento(reemplazoSerialRCN.getRcn().getPaisNacimientoInscrito()));
                                RequestContext.getCurrentInstance().update(Arrays.asList(
                                        "mainForm:datosNac_deptoNacimiento"));
                                reemplazoSerialRCN.getRcn().setDeptoNacimientoInscrito(reemplazoSerialRCN.getReemplazoRCNServicio().buscarDepartamento(reemplazoSerialRCN.getRcn().getDeptoNacimientoInscrito()));
                                this.reemplazoSerialRCN.setListadoMunicipios(reemplazoSerialRCN.getReemplazoRCNServicio().consultarListaMunicipios(reemplazoSerialRCN.getRcn().getPaisNacimientoInscrito(), reemplazoSerialRCN.getRcn().getDeptoNacimientoInscrito()));
                                if (String.valueOf(reemplazoSerialRCN.getRcn().getMpioNacimientoInscrito().getCodMpio()).length() > 3) {
                                    reemplazoSerialRCN.getRcn().setMpioNacimientoInscrito(reemplazoSerialRCN.getReemplazoRCNServicio().buscarMunicipio(reemplazoSerialRCN.getRcn().getMpioNacimientoInscrito()));
                                } else {
                                    reemplazoSerialRCN.getRcn().setMpioNacimientoInscrito(reemplazoSerialRCN.getReemplazoRCNServicio().buscarMunicipio(reemplazoSerialRCN.getRcn().getPaisNacimientoInscrito(),
                                            reemplazoSerialRCN.getRcn().getDeptoNacimientoInscrito(), reemplazoSerialRCN.getRcn().getMpioNacimientoInscrito()));
                                }
                                RequestContext.getCurrentInstance().update(Arrays.asList(
                                        "mainForm:datosNac_municipioNacimiento"));
                                this.reemplazoSerialRCN.setListadoCorregimiento(reemplazoSerialRCN.getReemplazoRCNServicio().consultarListaCorregimientos(reemplazoSerialRCN.getRcn().getDeptoNacimientoInscrito(), reemplazoSerialRCN.getRcn().getMpioNacimientoInscrito()));
                                RequestContext.getCurrentInstance().update(Arrays.asList(
                                        "mainForm:datosNac_corregimientoNacimiento"));
                            }
                            if (reemplazoSerialRCN.isAsignarNUIP()) {
                                reemplazoSerialRCN.getRcn().setNumeroDocIdentidadInscrito("");
                            }
                            reemplazoSerialRCN.setDeshabilitaCamposTestigos(reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo1() != null
                                    && reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO")));
                            if (reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo1() != null
                                    && (reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))
                                    || reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo1().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD")))) {
                                reemplazoSerialRCN.setTipoInputNumeroDocTestigoUno(reemplazoSerialRCN.getTIPO_CAMPO_NUMERICO());
                            } else {
                                reemplazoSerialRCN.setTipoInputNumeroDocTestigoUno(reemplazoSerialRCN.getTIPO_CAMPO_TEXTO());
                            }
                            reemplazoSerialRCN.setDeshabilitaCamposTestigos(reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo2() != null
                                    && reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO")));
                            if (reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo2() != null
                                    && (reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))
                                    || reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo2().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD")))) {
                                reemplazoSerialRCN.setTipoInputNumeroDocTestigoDos(reemplazoSerialRCN.getTIPO_CAMPO_NUMERICO()); 
                            } else {
                                reemplazoSerialRCN.setTipoInputNumeroDocTestigoDos(reemplazoSerialRCN.getTIPO_CAMPO_TEXTO());
                            }

                        } catch (Exception ex) {
                            LOG.log(Level.SEVERE, null, ex);
                            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
                        }
                    }
                }
                break;
            case "datosNacimiento":
                if (reemplazoSerialRCN.getRcn() != null) {
                    if (reemplazoSerialRCN.getRcn().getParticulaInscrito() == null || reemplazoSerialRCN.getRcn().getParticulaInscrito().equals("")) {
                        reemplazoSerialRCN.getRcn().setParticulaInscrito("0");
                    }
                    if ("padres".equals(reemplazoSerialRCN.getPestaniaProxima())) {
                        reemplazoSerialRCN.validaRequeridoMadre();
                        reemplazoSerialRCN.validaRequeridoPadre();
                    }
                }

                break;
            case "padres":
                if (reemplazoSerialRCN.getRcn() != null) {
                    if (reemplazoSerialRCN.getRcn().getParticulaMadre() == null || reemplazoSerialRCN.getRcn().getParticulaMadre().equals("")) {
                        reemplazoSerialRCN.getRcn().setParticulaMadre("0");
                    }
                    boolean error = false;
                    if (reemplazoSerialRCN.getRcn().getClaseDocIdentidadMadre() != null
                            && reemplazoSerialRCN.getRcn().getClaseDocIdentidadMadre().getClaseDoc().equals(reemplazoSerialRCN.getCOD_TIPO_DOCUMENTO_SIN_INFORMACION())) {

                        if (Utilidades.isEmptyOrNullable(reemplazoSerialRCN.getRcn().getPrimerApellidoMadre())
                                && Utilidades.isEmptyOrNullable(reemplazoSerialRCN.getRcn().getPrimerNombreMadre())
                                && (reemplazoSerialRCN.getRcn().getPrimeraNacionalidadMadre() != null
                                || reemplazoSerialRCN.getRcn().getSegundaNacionalidadMadre() != null)) {
                            reemplazoSerialRCN.getReemplazoRCNServicio().setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "val.error.sin.nacionalidad.madre"));
                            error = true;
                        } else if (!Utilidades.isEmptyOrNullable(reemplazoSerialRCN.getRcn().getPrimerApellidoMadre())
                                && Utilidades.isEmptyOrNullable(reemplazoSerialRCN.getRcn().getPrimerNombreMadre())) {
                            reemplazoSerialRCN.getReemplazoRCNServicio().setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcn.val.error.madre.nombre1"));
                            error = true;
                        } else if (Utilidades.isEmptyOrNullable(reemplazoSerialRCN.getRcn().getPrimerApellidoMadre())
                                && !Utilidades.isEmptyOrNullable(reemplazoSerialRCN.getRcn().getPrimerNombreMadre())) {
                            reemplazoSerialRCN.getReemplazoRCNServicio().setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcn.val.error.madre.apellido1"));
                            error = true;
                        } else if (!Utilidades.isEmptyOrNullable(reemplazoSerialRCN.getRcn().getPrimerApellidoMadre())
                                && !Utilidades.isEmptyOrNullable(reemplazoSerialRCN.getRcn().getPrimerNombreMadre())
                                && reemplazoSerialRCN.getRcn().getPrimeraNacionalidadMadre() == null
                                && reemplazoSerialRCN.getRcn().getSegundaNacionalidadMadre() == null) {
                            reemplazoSerialRCN.getReemplazoRCNServicio().setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcn.val.error.primeraNacionalidad"));
                            error = true;
                        }
                        if (error) {
                            RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                            reemplazoSerialRCN.getReemplazoRCNServicio().setContexto(RequestContext.getCurrentInstance());
                            reemplazoSerialRCN.getReemplazoRCNServicio().getContexto().execute("modalValidacionInscrito();");
                            reemplazoSerialRCN.setPestaniaProxima(event.getOldStep());
                            reemplazoSerialRCN.setNumeroActual(4);
                        }
                    }
                    if (reemplazoSerialRCN.getRcn().getClaseDocIdentidadPadre() != null
                            && reemplazoSerialRCN.getRcn().getClaseDocIdentidadPadre().getClaseDoc().equals(reemplazoSerialRCN.getCOD_TIPO_DOCUMENTO_SIN_INFORMACION())) {
                        if (Utilidades.isEmptyOrNullable(reemplazoSerialRCN.getRcn().getPrimerApellidoPadre())
                                && Utilidades.isEmptyOrNullable(reemplazoSerialRCN.getRcn().getPrimerNombrePadre())
                                && (reemplazoSerialRCN.getRcn().getPrimeraNacionalidadPadre() != null
                                || reemplazoSerialRCN.getRcn().getSegundaNacionalidadPadre() != null)) {
                            reemplazoSerialRCN.getReemplazoRCNServicio().setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "val.error.sin.nacionalidad.padre"));
                            error = true;
                        } else if (!Utilidades.isEmptyOrNullable(reemplazoSerialRCN.getRcn().getPrimerApellidoPadre())
                                && Utilidades.isEmptyOrNullable(reemplazoSerialRCN.getRcn().getPrimerNombrePadre())) {
                            reemplazoSerialRCN.getReemplazoRCNServicio().setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcn.val.error.padre.nombre1"));
                            error = true;
                        } else if (Utilidades.isEmptyOrNullable(reemplazoSerialRCN.getRcn().getPrimerApellidoPadre())
                                && !Utilidades.isEmptyOrNullable(reemplazoSerialRCN.getRcn().getPrimerNombrePadre())) {
                            reemplazoSerialRCN.getReemplazoRCNServicio().setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcn.val.error.padre.apellido1"));
                            error = true;
                        } else if (!Utilidades.isEmptyOrNullable(reemplazoSerialRCN.getRcn().getPrimerApellidoPadre())
                                && !Utilidades.isEmptyOrNullable(reemplazoSerialRCN.getRcn().getPrimerNombrePadre())
                                && reemplazoSerialRCN.getRcn().getPrimeraNacionalidadPadre() == null
                                && reemplazoSerialRCN.getRcn().getSegundaNacionalidadPadre() == null) {
                            reemplazoSerialRCN.getReemplazoRCNServicio().setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                                    "exprcn.val.error.primeraNacionalidad"));
                            error = true;
                        }
                        if (error) {
                            reemplazoSerialRCN.setPestaniaProxima(event.getOldStep()); 
                            reemplazoSerialRCN.setNumeroActual(4); 
                            RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                            reemplazoSerialRCN.getReemplazoRCNServicio().setContexto(RequestContext.getCurrentInstance());
                            reemplazoSerialRCN.getReemplazoRCNServicio().getContexto().execute("modalValidacionInscrito();");
                        }
                    }
                    if (reemplazoSerialRCN.getReemplazoRCNServicio().isErrorInscritoPadres()) {
                        reemplazoSerialRCN.setRcn( reemplazoSerialRCN.getReemplazoRCNServicio().validarDocumentoPadres(reemplazoSerialRCN.getRcn(),
                                PropertyGetter.getConfigProperty("IDENTIFICADOR_MADRE").charAt(0),
                                reemplazoSerialRCN.getReemplazoRCNServicio().getItemReemplazoRcn()));
                    }
                    if (reemplazoSerialRCN.getReemplazoRCNServicio().isErrorInscritoPadres()) {
                        reemplazoSerialRCN.setPestaniaProxima(event.getOldStep());
                        reemplazoSerialRCN.setNumeroActual(4);
                        return reemplazoSerialRCN.getPestaniaProxima();
                    }
                    if (reemplazoSerialRCN.getReemplazoRCNServicio().isErrorInscritoPadres()) {
                        reemplazoSerialRCN.setRcn(reemplazoSerialRCN.getReemplazoRCNServicio().validarDocumentoPadres(reemplazoSerialRCN.getRcn(),
                                PropertyGetter.getConfigProperty("IDENTIFICADOR_PADRE").charAt(0),
                                reemplazoSerialRCN.getReemplazoRCNServicio().getItemReemplazoRcn()));
                    }
                    if (reemplazoSerialRCN.getReemplazoRCNServicio().isErrorInscritoPadres()) {
                        reemplazoSerialRCN.setPestaniaProxima(event.getOldStep()); 
                        reemplazoSerialRCN.setNumeroActual(4);
                        return reemplazoSerialRCN.getPestaniaProxima();
                    }
                    
                    if ("padres".equals(reemplazoSerialRCN.getPestaniaActual()) && "tipoDeclarante".equals(reemplazoSerialRCN.getPestaniaProxima())
                            && !reemplazoSerialRCN.getReemplazoRCNServicio().isErrorInscritoPadres()) {

                        if (reemplazoSerialRCN.validarTipoYDocumentoInscrito("padres")) {
                            if (!reemplazoSerialRCN.validarEdadPadres()) {
                                super.addMessage(null, AbstractCtrl.MENSAJES_NACIMIENTO,
                                        "fecha.nacimiento.inscrito.menor.padres",
                                        FacesMessage.SEVERITY_ERROR, "");
                                reemplazoSerialRCN.getReemplazoRCNServicio().setContexto(RequestContext.getCurrentInstance());
                                reemplazoSerialRCN.getReemplazoRCNServicio().getContexto().execute("goToTop();");
                                reemplazoSerialRCN.setPestaniaProxima("datosNacimiento");
                                reemplazoSerialRCN.setNumeroActual(3);
                                reemplazoSerialRCN.getRcn().setFechaNacimientoInscrito(null);
                                RequestContext.getCurrentInstance().update(Arrays.asList(
                                        "mainForm:labelFechaNac",
                                        "mainForm:datosNac_fechaNacimiento"
                                ));
                                //reemplazoRCNServicio.setMsgResultado(null);
                            } else {
                                if (!reemplazoSerialRCN.validarApellidos()) {
                                    reemplazoSerialRCN.setPestaniaProxima(event.getOldStep());
                                    reemplazoSerialRCN.setNumeroActual(4); 
                                }
                            }
                        } else {
                            reemplazoSerialRCN.setPestaniaProxima(event.getOldStep());
                            reemplazoSerialRCN.setNumeroActual(4);
                        }
                    }
                }
                if(reemplazoSerialRCN.getRcn().getTipoDeclarante().equals('N')){
                    reemplazoSerialRCN.setDenuncianteNatural(true);
                }else{
                    reemplazoSerialRCN.setDenuncianteJuridico(true);
                }
                break;
            case "tipoDeclarante":
                if (reemplazoSerialRCN.getRcn() != null) {
                    if (!reemplazoSerialRCN.validarTipoYDocumentoInscrito(PropertyGetter.getConfigProperty("IMPLICADO_DENUNCIANTE"))) {
                        reemplazoSerialRCN.setPestaniaProxima(event.getOldStep());
                        reemplazoSerialRCN.setNumeroActual(5); 
                    }
                    if ("testigos".equals(reemplazoSerialRCN.getPestaniaProxima())) {
                        //Define los campos SIN Testigo
                        reemplazoSerialRCN.resetTestigoUno();
                        reemplazoSerialRCN.resetTestigoDos();
                        reemplazoSerialRCN.inicializaListaSinTestigo();
                        reemplazoSerialRCN.setHabilitaListaClaseDocumentoTestigos(true);
                        reemplazoSerialRCN.actualizarCampoTestigoUno();
                        reemplazoSerialRCN.actualizarCampoTestigoDos();
                    }
                }
                break;
            case "testigos":
                if (reemplazoSerialRCN.getRcn() != null) {
                    if (!reemplazoSerialRCN.validarTipoYDocumentoInscrito("testigos")) {
                        reemplazoSerialRCN.setPestaniaProxima(event.getOldStep());
                        reemplazoSerialRCN.setNumeroActual(6);
                    }
                }
                if(reemplazoSerialRCN.getPestaniaProxima().equals("notas")){
                    recuperarNotasGrabadas();
                }
                break;
            case "notas":
                if (reemplazoSerialRCN.getRcn() != null) {
                    if ("borrador".equals(reemplazoSerialRCN.getPestaniaProxima())) {
                        try {
                            String dateFormat = "yyyy-MM-dd";
                            SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
                            Date fecha = sdf.parse(fechaInscripcionDB);
                            reemplazoSerialRCN.getRcn().setFechaInscripcion(fecha);
                        } catch (Exception e) {
                            LOG.log(Level.SEVERE, this.getClass().getSimpleName(), e);
                        }
                        if (!reemplazoSerialRCN.getReemplazoRCNServicio().validaNotasTabla()) {
                            reemplazoSerialRCN.setPestaniaProxima(reemplazoSerialRCN.getPestaniaActual());
                            RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacion");
                            reemplazoSerialRCN.getReemplazoRCNServicio().setContexto(RequestContext.getCurrentInstance());
                            reemplazoSerialRCN.getReemplazoRCNServicio().getContexto().execute("modalValidacionInscrito();");
                            reemplazoSerialRCN.setNumeroActual(8);
                        } else {
                            //HU-91 Inicio
                            reemplazoSerialRCN.prepararNotasBorrador(false); 
                            //HU-91 Fin
                            reemplazoSerialRCN.mostrarBorrador(false);
                            reemplazoSerialRCN.setNumeroActual(8);
                            reemplazoSerialRCN.setTextoBotonSiguiente(reemplazoSerialRCN.getCONTINUAR_GRAB_GUARDAR_TEXTO());
                            reemplazoSerialRCN.setTeclaAccesoBotonSiguiente("G");
                            reemplazoSerialRCN.setMostrarPrimerDialogoGrabacion(true);
                            reemplazoSerialRCN.setMostrarSegundoDialogoGrabacion(true);
                        }
                    }
                }
                break;
            case "borrador":
                if (reemplazoSerialRCN.getRcn() != null) {
                    reemplazoSerialRCN.setTextoBotonSiguiente(reemplazoSerialRCN.getCONTINUAR_GRAB_GUARDAR_TEXTO());
                    reemplazoSerialRCN.setTeclaAccesoBotonSiguiente("G");
                    if (!"notas".equals(reemplazoSerialRCN.getPestaniaProxima())
                            && ("imprimirBorrador".equals(reemplazoSerialRCN.getPestaniaProxima())
                            || "libroVarios".equals(reemplazoSerialRCN.getPestaniaProxima()))) {
                        //Dependiendo de la cantidad de notas va permitir continuar
                        if (reemplazoSerialRCN.validarMaxCaracteresNotas()) {
                            if (reemplazoSerialRCN.getContiuarGrabar()) {
                                LOG.getLogger(ManageBeanReemplazoRCN.class.getName()).log(Level.INFO, "hay que guardar");
                                prepararDatosReemplazoRCN();
                            }
                            //mantenga en pestania de borrador para mostrar mensajes de confirmacion grabacion
                            if (("libroVarios".equals(reemplazoSerialRCN.getPestaniaProxima()) || "imprimirBorrador".equals(reemplazoSerialRCN.getPestaniaProxima())) && reemplazoSerialRCN.isMostrarPrimerDialogoGrabacion()) {
                                reemplazoSerialRCN.setPestaniaProxima(event.getOldStep());
                                RequestContext context = RequestContext.getCurrentInstance();
                                context.execute("PF('confirmationContinuarGrabar').show();");
                                reemplazoSerialRCN.setNumeroActual(8);
                            } else {
                                if (reemplazoSerialRCN.isMostrarSegundoDialogoGrabacion()) {
                                    reemplazoSerialRCN.setPestaniaProxima(event.getOldStep());
                                    RequestContext context = RequestContext.getCurrentInstance();
                                    context.execute("PF('dlg4').show();");
                                    reemplazoSerialRCN.setNumeroActual(8);
                                }
                            }
                            if ("imprimirBorrador".equals(reemplazoSerialRCN.getPestaniaProxima()) && !reemplazoSerialRCN.isMostrarPrimerDialogoGrabacion()
                                    && !reemplazoSerialRCN.isMostrarSegundoDialogoGrabacion()) {
                                reemplazoSerialRCN.setCancelarMensaje(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,("alert.salida2")));
                                //numeroActual = this.activaLibroVarios ? 10 : 9;
                            }
                        } else {
                            reemplazoSerialRCN.setNumeroActual(8);
                            reemplazoSerialRCN.setPestaniaProxima(reemplazoSerialRCN.getPestaniaActual());
                        }

                        if ("notas".equals(event.getNewStep())) {
                            reemplazoSerialRCN.setPestaniaProxima(event.getNewStep());
                            reemplazoSerialRCN.setNumeroActual(7);
                        }
                    }

                    if (!"borrador".equals(reemplazoSerialRCN.getPestaniaProxima())) {
                        reemplazoSerialRCN.setTextoBotonSiguiente(reemplazoSerialRCN.getSIGUIENTE_TEXTO());
                        reemplazoSerialRCN.setTeclaAccesoBotonSiguiente("S");
                    }
                    //Utilizado para ocultar los campos superiores del formulario: serial y fecha de inscripción.
                    RequestContext.getCurrentInstance().execute("controlSiguiente.setUpdateWizard()");
                    if("libroVarios".equals(reemplazoSerialRCN.getPestaniaProxima()) && reemplazoSerialRCN.isActivaLibroVarios()){
                         recuperarLibroVarios();
                    }
                }
                break;
            case "libroVarios":
                if ("imprimirBorrador".equals(reemplazoSerialRCN.getPestaniaProxima())) {
                    reemplazoSerialRCN.setCancelarMensaje(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,("alert.salida2")));
                    reemplazoSerialRCN.setNumeroActual(reemplazoSerialRCN.isActivaLibroVarios() ? 10 : 9);
                    reemplazoSerialRCN.actualizarRegistro(reemplazoSerialRCN.getReemplazoRCNServicio().consultarEstados(PropertyGetter.getConfigProperty("ESTADO_GRABADO")));
                    if (reemplazoSerialRCN.getLibroVariosDTO().getLibroVarios() != null
                            && reemplazoSerialRCN.getLibroVariosDTO().getLibroVarios().getIdLibroVarios() != null) {
                        //Edita libro de varios
                        confirmacionLibroVariosEdicion();//Nuevo edicion Seriales
                    } else {
                        //Crea el libro de varios
                        reemplazoSerialRCN.confirmacionImpresion();
                    }
                }
                break;
            default:
                reemplazoSerialRCN.setNumeroActual(1);
                break;
        }
        if (reemplazoSerialRCN.getPestaniaProxima().equals("libroVarios")) {
            reemplazoSerialRCN.setNumeroActual(9);
            Rcn registroActualizado = daoRcn.find(reemplazoSerialRCN.getRcn().getIdRCN());
            reemplazoSerialRCN.configurarDatosLibroVarios(registroActualizado, reemplazoSerialRCN.getLibroVariosDTO());

            //Actualiza la vista para eliminar de esta los diálogos de confirmación de borrador, en caso de existir libro de varios
            RequestContext.getCurrentInstance().update(Arrays.asList(
                    "mainForm:dlgConfirmacionBorrador"));

        }
        LOG.log(Level.INFO, "ReemplazoRCN - pestaña proxima: {0} ", reemplazoSerialRCN.getPestaniaProxima());

        if ("busqueda".equals(reemplazoSerialRCN.getPestaniaProxima())) {
            RequestContext.getCurrentInstance().execute("hide();");
        }
        reemplazoSerialRCN.setPestania(reemplazoSerialRCN.getPestaniaProxima());

        //Modifica el número de pestañas en función de si se activa o no el libro de varios
        reemplazoSerialRCN.setNumeroPestanias(reemplazoSerialRCN.isActivaLibroVarios() ? 10 : 9);
        RequestContext.getCurrentInstance().update(Arrays.asList(
                "mainForm:pasos1",
                "mainForm:pasos2",
                "mainForm:siguienteButtonGroupArriba",
                "mainForm:siguienteButtonGroupAbajo",
                "mainForm:headerDiv",
                "mainForm:cancelarButton",
                "mainForm:anteriorButtonArriba",
                "mainForm:anteriorButtonAbajo",
                "mainForm:noSerialAReemplazarEncabezado",
                "mainForm:fechaInscripcionEnbabezado",
                "mainForm:panelnoSerialAReemplazarEncabezado",
                "mainForm:panelfechaInscripcionEnbabezado"));

        return reemplazoSerialRCN.getPestaniaProxima();
    }
    
    /**
     * Realiza la carga de los motivos de reemplazo acordes al tipo de
     * documento seleccionado
     */
    public void changeDocAntecedente() {
        try {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("tipoEventoRCx", PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"));
            map.put("tipoRC", PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"));
            map.put("codTipoDocAntecedente", reemplazoSerialRCN.getTipoDocSeleccionado());
            map.put("aplica", true);
            this.reemplazoSerialRCN.setMotivosReemplazo(reemplazoSerialRCN.getReemplazoRCNServicio().getDaoTipoAntecedenteNotaRCx().
                    findEntity("TipoAntecedenteNotaRCx.findByAntecedenteAndRCAndEvento", map));
            RequestContext.getCurrentInstance().update("mainForm:panelDocAntecedenteMotivo");
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorSistema", FacesMessage.SEVERITY_ERROR,
                    ex.getLocalizedMessage());
        }
        reemplazoSerialRCN.getReemplazoRCNServicio().setNotasMotivos(null);
        reemplazoSerialRCN.getReemplazoRCNServicio().setNotasObligatoriasRRCN(null);
        reemplazoSerialRCN.getReemplazoRCNServicio().setListadoNotasDTO(null);
        reemplazoSerialRCN.setNotasRRCN(null);
        reemplazoSerialRCN.getRcn().setTipoDocAntecedente(new TipoDocAntecedente (reemplazoSerialRCN.getTipoDocSeleccionado()));
        recuperarMotivosReemplazo();
        if (reemplazoSerialRCN.isActivaLibroVarios()) {
            for (int i = 0; i < reemplazoSerialRCN.getMotivosReemplazo().size(); i++) {
                if (reemplazoSerialRCN.getMotivosReemplazo().get(i).getCodNota().getCodNota() == Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_LIBRO_VARIOS"))) {
                    reemplazoSerialRCN.getMotivosReemplazo().get(i).setAplica(false);
                }
            }
        }
    }
    
    /**
     * Se encarga de recuperar las notas almacenadas en base de datos, siempre y
     * cuando el usuario no cambie el documento antecedente antes de llegar a la
     * pestaña de notas.
     */
    private void recuperarNotasGrabadas() {
        List<Notas> listaTemporal = new ArrayList<>(NotaParser.stringToNotas(reemplazoSerialRCN.getRcn().getNotas()));

        if (!listaTemporal.isEmpty() && reemplazoSerialRCN.getReemplazoRCNServicio().getListadoNotasDTO() != null ) {

            NotaParser.stringToNotas(reemplazoSerialRCN.getRcn().getNotas()).forEach(nota -> {
                //Se excluye nota de descripción documento antecedente.
                reemplazoSerialRCN.getAntecedentesDocs().forEach(antecedentesDoc -> {
                    String valorBuscar = antecedentesDoc.getTipoDocumentoAntecedente().getCodTipoDocAntecedente() + " - ";
                    if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                            && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                        listaTemporal.remove(nota);
                    }
                });

                //Se excluye nota de descripción declarante jurídico.
                reemplazoSerialRCN.getListadoDeclarantesJuridicos().forEach(tipoDeclaranteJuridicoRCx -> {
                    String valorBuscar = tipoDeclaranteJuridicoRCx.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - ";
                    if (nota.getCodNota().equals(Integer.parseInt(CODIGO_OTRO_COMENTARIO))
                            && nota.getDescripcionUsuario().startsWith(valorBuscar)) {
                        listaTemporal.remove(nota);
                    }
                });
                
                //Se excluye nota de reemplazo
                if (PropertyGetter.getConfigProperty("NOTA_REEMPLAZO").equals(String.valueOf(nota.getCodNota()))) {
                    listaTemporal.remove(nota);
                }
            });

            if (!listaTemporal.isEmpty()) {
                //Se asigna valor a las notas recuperadas a la tabla de notas.
                listaTemporal.forEach(nota -> {
                    reemplazoSerialRCN.getReemplazoRCNServicio().getListadoNotasDTO().forEach(notaList -> {
                        if (nota.getCodNota().equals(notaList.getNota().getCodNota()) &&
                                !Utilidades.isEmptyOrNullable(nota.getDescripcionUsuario())) {
                            notaList.getNota().setNotForDelete(Boolean.FALSE);
                            notaList.getNota().setEditable(Boolean.TRUE);
                            notaList.getNota().setDescripcionUsuario(nota.getDescripcionUsuario());
                            notaList.setSeleccionado(Boolean.TRUE);
                            RequestContext.getCurrentInstance().update(
                                    "mainForm:panelCorreccionNotas");
                        }
                    });
                });
                reemplazoSerialRCN.vistaLibroVariosTablaNotas();
            }
            
            if(!reemplazoSerialRCN.getReemplazoRCNServicio().getNotasMotivos().isEmpty()){
                listaTemporal.forEach(nota -> {
                    reemplazoSerialRCN.getReemplazoRCNServicio().getListadoNotasDTO().forEach(notaList -> {
                        if (nota.getCodNota().equals(notaList.getNota().getCodNota()) &&
                           !Utilidades.isEmptyOrNullable(nota.getDescripcionUsuario())) {
                            reemplazoSerialRCN.getReemplazoRCNServicio().getNotasMotivos().forEach(notasMotivos -> {
                                if (notasMotivos.getCodNota().equals(notaList.getNota().getCodNota()) && !notaList.getNota().getDescripcionUsuario().isEmpty()) {
                                    notasMotivos.setDescripcionUsuario(notaList.getNota().getDescripcionUsuario());
                                    if(!nota.getCodNota().equals(reemplazoSerialRCN.getCODIGO_NOTA_LIBRO_VARIOS())){
                                        notaList.getNota().setNotForDelete(Boolean.FALSE);
                                        notaList.getNota().setEditable(Boolean.TRUE);
                                        notaList.getNota().setDescripcionUsuario("");
                                        notaList.setSeleccionado(Boolean.FALSE);
                                    }
                                }
                                if (reemplazoSerialRCN.isActivaLibroVarios()) {
                                    for (int i = 0; i < reemplazoSerialRCN.getReemplazoRCNServicio().getListadoNotasDTO().size(); i++) {
                                        if ((reemplazoSerialRCN.getReemplazoRCNServicio().getListadoNotasDTO().get(i).getNota().getCodNota()
                                                == reemplazoSerialRCN.getNOTA_CORRECCION_NUMERO_IDENTIDAD_INSCRITO())
                                                || (reemplazoSerialRCN.getReemplazoRCNServicio().getListadoNotasDTO().get(i).getNota().getCodNota()
                                                == reemplazoSerialRCN.getNOTA_ADOPCION())
                                                || (String.valueOf(reemplazoSerialRCN.getReemplazoRCNServicio().getListadoNotasDTO().get(i).getNota().getCodNota())
                                                .equals(String.valueOf(reemplazoSerialRCN.getCODIGO_NOTA_LIBRO_VARIOS())))) {
                                            reemplazoSerialRCN.getReemplazoRCNServicio().getListadoNotasDTO().get(i).setHabilitadoCheck(true);
                                        }
                                    }
                                }
                            });
                            
                        }
                    });
                });
            }
        }
        cargarNotasGrabadas = false;
    }
    
    /**
     * Método que prepara los datos para realizar la grabación del registro.
     * 
     * <p>Modificación</p>
     * <p>HU-91 se agrega llamado al método de prepararNotasBorrador</p>
     * <p>Autor David Santana - Nitolo - 2024/03/21.</p>
     */
    public void prepararDatosReemplazoRCN() {
        try {

            boolean grabado = false;
            Boolean generarLibVarios = false;
            this.reemplazoSerialRCN.setAsignarNUIP(Boolean.FALSE);
            String mensaje = "";
            //HU-91 Inicio
            reemplazoSerialRCN.prepararNotasBorrador(true);
            //HU-91 Fin
            try {

                //Datos Oficina reportante
                reemplazoSerialRCN.getRcn().setCodOficina(oficina != null ? oficina : null);
                reemplazoSerialRCN.getRcn().setNombreFuncionarioAutoriza(this.oficina != null ? reemplazoSerialRCN.getReemplazoRCNServicio().obtenerNombreFuncionarioAutoriza(this.oficina) : null);

                reemplazoSerialRCN.getRcn().setSerial(null);
                if (reemplazoSerialRCN.getRcn().getFechaNacimientoInscrito() != null) {
                    Date fechaActual = DateOperations.getFecha(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY), DateOperations.DATE_FORMAT_DD_MM_YYYY);

                    if (reemplazoSerialRCN.getRcn().getFechaNacimientoInscrito().after(fechaActual)) {
                        throw new Exception(MENSAJES_GENERALES.getString("exprcn.val.error.nacimientomayoractual"));
                        
                    }

                    if (reemplazoSerialRCN.getRcn().getFechaInscripcion() != null && reemplazoSerialRCN.getRcn().getFechaNacimientoInscrito().after(reemplazoSerialRCN.getRcn().getFechaInscripcion())) {
                        throw new Exception(MENSAJES_GENERALES.getString("exprcn.val.error.nacimientomayor"));
                    }
                }

                //Notas
                if (reemplazoSerialRCN.getRcn().getNotas() != null) {
                    reemplazoSerialRCN.setNotas(NotaParser.stringToNotas(reemplazoSerialRCN.getRcn().getNotas()));
                    for (Notas n : reemplazoSerialRCN.getNotas()) {
                        if (PropertyGetter.getConfigProperty("NOTA_REEMPLAZO").equals(String.valueOf(n.getCodNota()))) {
                            String[] descr = n.getDescripcionUsuario().split(PropertyGetter.getConfigProperty("TEXTO_REEMPLAZO_SEPARADOR"));

                            String fecha = DateOperations.getConvertFechaYYYYMMDD(descr[3],
                                    DateOperations.DATE_FORMAT_DD_MM_YYYY,
                                    DateOperations.DATE_FORMAT_DDMMYYYY);

                            n.setDescripcionUsuario(n.getDescripcionUsuario().replace(descr[3], fecha));
                        }
                    }
                    reemplazoSerialRCN.getRcn().setNotas(NotaParser.notaToString(reemplazoSerialRCN.getNotas()));
                }
                // Notas que se mostraran en el reporte
                List<Notas> stringToNotas = NotaParser.stringToNotas(reemplazoSerialRCN.getRcn().getNotas());

                String cadenaNotas = NotaParser.obtenerNotasString(stringToNotas);

                Map<String, String> aReemplazar = new HashMap<>();
                aReemplazar.put(MENSAJES_GENERALES.getString("rercd.label.otrocom"), "OTRO");
                aReemplazar.put(MENSAJES_GENERALES.getString("rercd.label.otrmotre"), "OTRO MR");
                String notasString = NotaParser.reemplazarDescripcionNotas(cadenaNotas, aReemplazar);
                int sizeTotalNotas = notasString.length() + 70;
                LOG.log(Level.INFO, "ReemplazoRCN - Notas Formato: {0} ", notasString);
                LOG.log(Level.INFO, "ReemplazoRCN - Notas Formato - length: {0} ", notasString.length());

                //Reconocimiento Paterno
                this.reemplazoSerialRCN.getRcn().setReconocimientoPaterno(reemplazoSerialRCN.getRcn().getReconocimientoPaterno() != null
                        ? (this.reemplazoSerialRCN.getRcn().getReconocimientoPaterno().equals('S') ? '1' : '0')
                        : null);

                reemplazoSerialRCN.getRcn().setIpUsuario(super.getIpClient());
                reemplazoSerialRCN.getRcn().setUsuario(usuario.getLogin());
                grabado = actualizar(reemplazoSerialRCN.isAsignarNUIP());
                mensaje = reemplazoSerialRCN.getReemplazoRCNServicio().getMensajeError()
                        + (reemplazoSerialRCN.isAsignarNUIP() ? reemplazoSerialRCN.getReemplazoRCNServicio().getNuipAsignadoMsg() : "");

                if (grabado) {
                    generarLibVarios = reemplazoSerialRCN.iniciarLibroVarios();
                    if (generarLibVarios) {
                        return;
                    }

                }
            } catch (Exception ex) {
                grabado = false;
                LOG.log(Level.SEVERE, "prepararDatosReemplazoRCN", ex);
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "grabar.reemplazo.error", FacesMessage.SEVERITY_ERROR, ex.getMessage());
            } finally {
                if (!grabado) {
                    reemplazoSerialRCN.setHoraActualRRCN(DateOperations.getFechaActual(DateOperations.TIME_FORMAT_HH_MM));

                } else {
                    reemplazoSerialRCN.getReemplazoRCNServicio().setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                            "grabado.ok"));
                    RequestContext.getCurrentInstance().update("mainForm:idMensajesConfirmacionGrabacion");
                    reemplazoSerialRCN.getReemplazoRCNServicio().setContexto(RequestContext.getCurrentInstance());
                    reemplazoSerialRCN.getReemplazoRCNServicio().getContexto().execute("modalValidacionGrabacion();");
                    reemplazoSerialRCN.iniciarLibroVarios();
                }

            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "prepararDatosReemplazoRCN", ex);
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "errorGeneralDeSistema", FacesMessage.SEVERITY_ERROR, ex.getMessage());
        }
    }
    
    /**
     * Se encarga de actualizar los datos del formulario en base de datos.
     * @param asignarNuip asignación de NUIP
     * @return Objeto Rcn
     */
    public boolean actualizar(Boolean asignarNuip) {
        boolean grabado = false;
        reemplazoSerialRCN.getRcn().setSerial(null);
        CtrlAsignarNUIP ctrlAsignarNUIP = null;
        JpaGenericController<Rcn> daoRcn = new JpaGenericController<Rcn>(Rcn.class
        );
        NumDocValidations n = new NumDocValidations(this.reemplazoSerialRCN.getReemplazoRCNServicio().getCurrentLocale());

        reemplazoSerialRCN.getReemplazoRCNServicio().setMensajeError("");
        String TIPO_DOCUMENTO_CEDULA = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA");
        try {
            /**
             * Inconsistencias *
             */
            reemplazoSerialRCN.getRcn().setInconsistenciaNombresInscrito(Boolean.FALSE);
            reemplazoSerialRCN.getRcn().setInconsistenciaSexo(Boolean.FALSE);
            reemplazoSerialRCN.getRcn().setInconsistenciaGrupoSang(Boolean.FALSE);
            reemplazoSerialRCN.getRcn().setInconsistenciaFactorRh(Boolean.FALSE);
            reemplazoSerialRCN.getRcn().setInconsistenciaFechaNacimiento(Boolean.FALSE);
            reemplazoSerialRCN.getRcn().setInconsistenciaLugarNacimiento(Boolean.FALSE);
            reemplazoSerialRCN.getRcn().setInconsistenciaNombresMadre(Boolean.FALSE);
            reemplazoSerialRCN.getRcn().setInconsistenciaNombresPadre(Boolean.FALSE);
            reemplazoSerialRCN.getRcn().setInconsistenciaNombresDenunciante(Boolean.FALSE);
            reemplazoSerialRCN.getRcn().setInconsistenciaNombresTestigo1(Boolean.FALSE);
            reemplazoSerialRCN.getRcn().setInconsistenciaNombresTestigo2(Boolean.FALSE);

            Boolean validarInconsistencia;

            /**
             * Inscrito
             */
            //Nombres
            if (!asignarNuip && reemplazoSerialRCN.getReemplazoRCNServicio().isInconRrcnNumdocinscrito()) {
                validarInconsistencia = (Boolean) reemplazoSerialRCN.getReemplazoRCNServicio().isInconRrcnNumdocinscrito();
                Rcn rRCNInscritoOrg = reemplazoSerialRCN.getReemplazoRCNServicio().getReemplazoRCN();

                if (validarInconsistencia && rRCNInscritoOrg != null) {
                    //Nombres inscrito
                    if ((reemplazoSerialRCN.getRcn().getPrimerNombreInscrito() == null && rRCNInscritoOrg.getPrimerNombreInscrito() != null)
                            || !reemplazoSerialRCN.getRcn().getPrimerNombreInscrito().equals(rRCNInscritoOrg.getPrimerNombreInscrito())
                            || (reemplazoSerialRCN.getRcn().getSegundoNombreInscrito() == null && rRCNInscritoOrg.getSegundoNombreInscrito() != null)
                            || !reemplazoSerialRCN.getRcn().getSegundoNombreInscrito().equals(rRCNInscritoOrg.getSegundoNombreInscrito())
                            || (reemplazoSerialRCN.getRcn().getPrimerApellidoInscrito() == null && rRCNInscritoOrg.getPrimerApellidoInscrito() != null)
                            || !reemplazoSerialRCN.getRcn().getPrimerApellidoInscrito().equals(rRCNInscritoOrg.getPrimerApellidoInscrito())
                            || (reemplazoSerialRCN.getRcn().getSegundoApellidoInscrito() == null && rRCNInscritoOrg.getSegundoApellidoInscrito() != null)
                            || !reemplazoSerialRCN.getRcn().getSegundoApellidoInscrito().equals(rRCNInscritoOrg.getSegundoApellidoInscrito())
                            || ((reemplazoSerialRCN.getRcn().getParticulaInscrito() == null && rRCNInscritoOrg.getParticulaInscrito() != null
                            && this.reemplazoSerialRCN.getReemplazoRCNServicio().getParticulaBase() != null 
                            && !this.reemplazoSerialRCN.getReemplazoRCNServicio().getParticulaBase().isEmpty() 
                            && !rRCNInscritoOrg.getParticulaInscrito().equals(this.reemplazoSerialRCN.getReemplazoRCNServicio().getParticulaBase()))
                            || (reemplazoSerialRCN.getRcn().getParticulaInscrito() != null 
                            && !reemplazoSerialRCN.getRcn().getParticulaInscrito().equals(rRCNInscritoOrg.getParticulaInscrito())))) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaNombresInscrito(Boolean.TRUE);
                    }

                    //Sexo
                    if (reemplazoSerialRCN.getRcn().getSexo() != null && rRCNInscritoOrg.getSexo() != null
                            && !reemplazoSerialRCN.getRcn().getSexo().equals(rRCNInscritoOrg.getSexo())) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaSexo(Boolean.TRUE);
                    } else if (reemplazoSerialRCN.getRcn().getSexo() == null && rRCNInscritoOrg.getSexo() != null) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaSexo(Boolean.TRUE);
                    } else if (reemplazoSerialRCN.getRcn().getSexo() != null && rRCNInscritoOrg.getSexo() == null) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaSexo(Boolean.TRUE);
                    }

                    //Grupo sanguineo
                    if (reemplazoSerialRCN.getRcn().getGrupoSang() != null && rRCNInscritoOrg.getGrupoSang() != null) {
                        GrupoSangPK a = reemplazoSerialRCN.getRcn().getGrupoSang().getGrupoSangPK();
                        GrupoSangPK b = rRCNInscritoOrg.getGrupoSang().getGrupoSangPK();

                        if ((a.getGrupoSang() == null && b.getGrupoSang() != null)
                                || (a.getGrupoSang() != null && !a.getGrupoSang().equals(b.getGrupoSang()))) {
                            reemplazoSerialRCN.getRcn().setInconsistenciaGrupoSang(Boolean.TRUE);
                        }

                        if ((a.getFactorRh() == null && b.getFactorRh() != null)
                                || (a.getFactorRh() != null && !a.getFactorRh().equals(b.getFactorRh()))) {
                            reemplazoSerialRCN.getRcn().setInconsistenciaFactorRh(Boolean.TRUE);
                        }
                    } else if ((reemplazoSerialRCN.getRcn().getGrupoSang() == null && rRCNInscritoOrg.getGrupoSang() != null)
                            || (reemplazoSerialRCN.getRcn().getGrupoSang() != null && rRCNInscritoOrg.getGrupoSang() == null)) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaGrupoSang(Boolean.TRUE);
                        reemplazoSerialRCN.getRcn().setInconsistenciaFactorRh(Boolean.TRUE);
                    }

                    //Fecha de nacimiento
                    if (reemplazoSerialRCN.getRcn().getFechaNacimientoInscrito() != null && rRCNInscritoOrg.getFechaNacimientoInscrito() != null
                            && !reemplazoSerialRCN.getRcn().getFechaNacimientoInscrito().equals(rRCNInscritoOrg.getFechaNacimientoInscrito())) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaFechaNacimiento(true);
                    } else if ((reemplazoSerialRCN.getRcn().getFechaNacimientoInscrito() != null && rRCNInscritoOrg.getFechaNacimientoInscrito() == null)
                            || (reemplazoSerialRCN.getRcn().getFechaNacimientoInscrito() == null && rRCNInscritoOrg.getFechaNacimientoInscrito() != null)) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaFechaNacimiento(true);
                    }

                    //Lugar Nacimiento
                    //pais
                    if (reemplazoSerialRCN.getRcn().getPaisNacimientoInscrito() != null && rRCNInscritoOrg.getPaisNacimientoInscrito() != null
                            && !reemplazoSerialRCN.getRcn().getPaisNacimientoInscrito().equals(rRCNInscritoOrg.getPaisNacimientoInscrito())) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    } else if (reemplazoSerialRCN.getRcn().getPaisNacimientoInscrito() == null && rRCNInscritoOrg.getPaisNacimientoInscrito() != null) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    } else if (reemplazoSerialRCN.getRcn().getPaisNacimientoInscrito() != null && rRCNInscritoOrg.getPaisNacimientoInscrito() == null) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    }

                    //departamento
                    if (reemplazoSerialRCN.getRcn().getDeptoNacimientoInscrito() != null && rRCNInscritoOrg.getDeptoNacimientoInscrito() != null
                            && !reemplazoSerialRCN.getRcn().getDeptoNacimientoInscrito().equals(rRCNInscritoOrg.getDeptoNacimientoInscrito())) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    } else if (reemplazoSerialRCN.getRcn().getDeptoNacimientoInscrito() == null && rRCNInscritoOrg.getDeptoNacimientoInscrito() != null) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    } else if (reemplazoSerialRCN.getRcn().getDeptoNacimientoInscrito() != null && rRCNInscritoOrg.getDeptoNacimientoInscrito() == null) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    }

                    //municipio
                    if (reemplazoSerialRCN.getRcn().getMpioNacimientoInscrito() != null && rRCNInscritoOrg.getMpioNacimientoInscrito() != null
                            && !reemplazoSerialRCN.getRcn().getMpioNacimientoInscrito().equals(rRCNInscritoOrg.getMpioNacimientoInscrito())) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    } else if (reemplazoSerialRCN.getRcn().getMpioNacimientoInscrito() == null && rRCNInscritoOrg.getMpioNacimientoInscrito() != null) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    } else if (reemplazoSerialRCN.getRcn().getMpioNacimientoInscrito() != null && rRCNInscritoOrg.getMpioNacimientoInscrito() == null) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    }

                    //corregimiento
                    if (reemplazoSerialRCN.getRcn().getCorregNacimientoInscrito() != null && rRCNInscritoOrg.getCorregNacimientoInscrito() != null
                            && !reemplazoSerialRCN.getRcn().getCorregNacimientoInscrito().equals(rRCNInscritoOrg.getCorregNacimientoInscrito())) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    } else if (reemplazoSerialRCN.getRcn().getCorregNacimientoInscrito() == null && rRCNInscritoOrg.getCorregNacimientoInscrito() != null) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaLugarNacimiento(Boolean.TRUE);
                    } else if (reemplazoSerialRCN.getRcn().getCorregNacimientoInscrito() != null && rRCNInscritoOrg.getCorregNacimientoInscrito() == null) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaLugarNacimiento(Boolean.TRUE);

                    }
                }
            }

            if (!asignarNuip && (Rcn.class
                    .getSimpleName().equals(reemplazoSerialRCN.getReemplazoRCNServicio().getTipoDatoRRCN())
                    || SircRCNNuip.class
                            .getSimpleName().equals(reemplazoSerialRCN.getReemplazoRCNServicio().getTipoDatoRRCN()))
                    && (reemplazoSerialRCN.getReemplazoRCNServicio().isInconRrcnSexo())
                    || (reemplazoSerialRCN.getReemplazoRCNServicio().isInconRrcnGr())
                    || (reemplazoSerialRCN.getReemplazoRCNServicio().isInconRrcnFn())) {
                boolean validarInscrito = false;
                this.reemplazoSerialRCN.getReemplazoRCNServicio().setMensajeError("");

                String grupoSang = "";
                String factorRH = "";
                String sexo = "";
                Date fchNac = null;
                boolean existe = false;

                Object inscrito = this.reemplazoSerialRCN.getReemplazoRCNServicio().getInscrito(reemplazoSerialRCN.getRcn().getNumeroDocIdentidadInscrito(), reemplazoSerialRCN.getRcn().getFechaNacimientoInscrito());

                if (inscrito != null) {
                    if (inscrito instanceof Ani || inscrito instanceof SircTI) {
                        existe = true;
                        validarInscrito = true;

                        if (inscrito instanceof Ani) {
                            Ani a = (Ani) inscrito;
                            grupoSang = a.getGrupoSang();
                            factorRH = a.getFactorRh() == null ? "" : a.getFactorRh();
                            sexo = a.getANISexo();
                            fchNac = a.getANIFchNacimiento();
                        } else if (inscrito instanceof SircTI) {
                            SircTI s = (SircTI) inscrito;

                            JpaGenericController<GrupoSang> dao = new JpaGenericController<GrupoSang>(GrupoSang.class
                            );
                            GrupoSang g = dao.find("GrupoSang.findByEquivalencia",
                                    new String[]{"equivalenciaSirc"},
                                    s.getCodGrupoSang().toString());

                            if (g != null) {
                                grupoSang = g.getGrupoSangPK().getGrupoSang();
                                factorRH = g.getGrupoSangPK().getFactorRh();
                            } else {
                                grupoSang = "";
                                factorRH = "-1";
                            }

                            sexo = s.getSexo() == null ? "" : s.getSexo();
                            fchNac = s.getFechaNacimiento();
                        }
                    } else if (inscrito instanceof Rcn) {
                        existe = true;
                    }
                }

                if (!existe) {
                    if (this.reemplazoSerialRCN.getReemplazoRCNServicio().getMensajeError() == null || this.reemplazoSerialRCN.getReemplazoRCNServicio().getMensajeError().isEmpty()) {

                        Object[] argumentosMensaje = {
                            reemplazoSerialRCN.getRcn().getNumeroDocIdentidadInscrito()
                        };
                        reemplazoSerialRCN.getReemplazoRCNServicio().setMensajeError(getMessageFormat(AbstractCtrl.MENSAJES_NACIMIENTO,
                                "rrcn.val.serial.doc.noexiste"));
                    }

                    throw new Exception(this.reemplazoSerialRCN.getReemplazoRCNServicio().getMensajeError());
                }

                //Sexo
                if (reemplazoSerialRCN.getReemplazoRCNServicio().isInconRrcnSexo()&& validarInscrito) {
                    validarInconsistencia = reemplazoSerialRCN.getReemplazoRCNServicio().isInconRrcnSexo();
                    Sexo s = sexo != null && !sexo.isEmpty() ? new Sexo(sexo) : null;

                    if (validarInconsistencia) {
                        if (reemplazoSerialRCN.getRcn().getSexo() != null && sexo != null
                                && !reemplazoSerialRCN.getRcn().getSexo().equals(s)) {
                            reemplazoSerialRCN.getRcn().setInconsistenciaSexo(Boolean.TRUE);
                        } else if (reemplazoSerialRCN.getRcn().getSexo() == null && sexo != null) {
                            reemplazoSerialRCN.getRcn().setInconsistenciaSexo(Boolean.TRUE);
                        } else if (reemplazoSerialRCN.getRcn().getSexo() != null && sexo == null) {
                            reemplazoSerialRCN.getRcn().setInconsistenciaSexo(Boolean.TRUE);
                        }
                    }
                }

                //grupo sanguineo y factor RH
                if (reemplazoSerialRCN.getReemplazoRCNServicio().isInconRrcnGr()== false
                        && validarInscrito) {
                    validarInconsistencia = reemplazoSerialRCN.getReemplazoRCNServicio().isInconRrcnGr();

                    if (validarInconsistencia) {
                        if (reemplazoSerialRCN.getRcn().getGrupoSang() != null && grupoSang != null && factorRH != null) {
                            GrupoSangPK a = reemplazoSerialRCN.getRcn().getGrupoSang().getGrupoSangPK();

                            if (a.getGrupoSang() == null
                                    || !a.getGrupoSang().equals(grupoSang)) {
                                reemplazoSerialRCN.getRcn().setInconsistenciaGrupoSang(Boolean.TRUE);
                            }

                            if (a.getFactorRh() == null
                                    || !a.getFactorRh().equals(factorRH)) {
                                reemplazoSerialRCN.getRcn().setInconsistenciaFactorRh(Boolean.TRUE);
                            }
                        } else if (reemplazoSerialRCN.getRcn().getGrupoSang() == null) {
                            reemplazoSerialRCN.getRcn().setInconsistenciaGrupoSang(Boolean.TRUE);
                            reemplazoSerialRCN.getRcn().setInconsistenciaFactorRh(Boolean.TRUE);
                        } else if (reemplazoSerialRCN.getRcn().getGrupoSang() != null) {
                            if (grupoSang == null) {
                                reemplazoSerialRCN.getRcn().setInconsistenciaGrupoSang(Boolean.TRUE);
                            } else if (!reemplazoSerialRCN.getRcn().getGrupoSang().getGrupoSangPK().getGrupoSang().equals(grupoSang)) {
                                reemplazoSerialRCN.getRcn().setInconsistenciaGrupoSang(Boolean.TRUE);
                            }

                            if (factorRH == null) {
                                reemplazoSerialRCN.getRcn().setInconsistenciaFactorRh(Boolean.TRUE);
                            } else if (!reemplazoSerialRCN.getRcn().getGrupoSang().getGrupoSangPK().getFactorRh().equals(factorRH)) {
                                reemplazoSerialRCN.getRcn().setInconsistenciaFactorRh(Boolean.TRUE);
                            }
                        }
                    }
                }

                //Fecha de nacimiento
                if (reemplazoSerialRCN.getReemplazoRCNServicio().isInconRrcnFn()
                        && validarInscrito) {
                    validarInconsistencia = reemplazoSerialRCN.getReemplazoRCNServicio().isInconRrcnFn();

                    if (validarInconsistencia) {
                        if (reemplazoSerialRCN.getRcn().getFechaNacimientoInscrito() != null && fchNac != null
                                && !reemplazoSerialRCN.getRcn().getFechaNacimientoInscrito().equals(fchNac)) {
                            reemplazoSerialRCN.getRcn().setInconsistenciaFechaNacimiento(true);
                        } else if ((reemplazoSerialRCN.getRcn().getFechaNacimientoInscrito() != null && fchNac == null)
                                || (reemplazoSerialRCN.getRcn().getFechaNacimientoInscrito() == null && fchNac != null)) {
                            reemplazoSerialRCN.getRcn().setInconsistenciaFechaNacimiento(true);
                        }
                    }
                }
            }

            /**
             * Padres
             */
            if (reemplazoSerialRCN.getReemplazoRCNServicio().isInconRrcnPadres()) {
                validarInconsistencia = reemplazoSerialRCN.getReemplazoRCNServicio().isInconRrcnPadres();

                /**
                 * Madre
                 */
                if (validarInconsistencia && reemplazoSerialRCN.getRcn().getClaseDocIdentidadMadre() != null && reemplazoSerialRCN.getRcn().getNumDocIdentidadMadre() != null
                        && reemplazoSerialRCN.getRcn().getPrimerApellidoMadre() != null && !reemplazoSerialRCN.getRcn().getPrimerApellidoMadre().isEmpty()
                        && reemplazoSerialRCN.getRcn().getPrimerNombreMadre() != null && !reemplazoSerialRCN.getRcn().getPrimerNombreMadre().isEmpty()) {
                    Boolean hayInconsistencia = reemplazoSerialRCN.getReemplazoRCNServicio().verificarInconsistenciasMadre(reemplazoSerialRCN.getRcn());

                    if (hayInconsistencia != null) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaNombresMadre(hayInconsistencia);
                    } else {
                        throw new Exception(reemplazoSerialRCN.getReemplazoRCNServicio().getMensajeError());
                    }
                }

                /**
                 * Padre
                 */
                if (validarInconsistencia && reemplazoSerialRCN.getRcn().getClaseDocIdentidadPadre() != null && reemplazoSerialRCN.getRcn().getNumeroDocIdentidadPadre() != null
                        && reemplazoSerialRCN.getRcn().getPrimerApellidoPadre() != null && !reemplazoSerialRCN.getRcn().getPrimerApellidoPadre().isEmpty()
                        && reemplazoSerialRCN.getRcn().getPrimerNombrePadre() != null && !reemplazoSerialRCN.getRcn().getPrimerNombrePadre().isEmpty()) {
                    Boolean hayInconsistencia = reemplazoSerialRCN.getReemplazoRCNServicio().verificarInconsistenciasPadre(reemplazoSerialRCN.getRcn());

                    if (hayInconsistencia != null) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaNombresPadre(hayInconsistencia);
                    } else {
                        throw new Exception(reemplazoSerialRCN.getReemplazoRCNServicio().getMensajeError());
                    }
                }
            }

            //Declarante
            if (reemplazoSerialRCN.getReemplazoRCNServicio().isInconRrcnDeclarante()) {
                if (reemplazoSerialRCN.getRcn().getTipoDeclarante() != null) {
                    if (reemplazoSerialRCN.getRcn().getTipoDeclarante().toString().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))) {
                        reemplazoSerialRCN.getRcn().setTipoDeclaranteJuridico(null);
                    } else if (reemplazoSerialRCN.getRcn().getTipoDeclarante().toString().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO"))) {
                        reemplazoSerialRCN.getRcn().setClaseDocIdentidadDeclarante(null);
                        reemplazoSerialRCN.getRcn().setNumDocIdentidadDeclarante(null);
                        reemplazoSerialRCN.getRcn().setPrimerApellidoDeclarante(null);
                        reemplazoSerialRCN.getRcn().setSegundoApellidoDeclarante(null);
                        reemplazoSerialRCN.getRcn().setPrimerNombreDeclarante(null);
                        reemplazoSerialRCN.getRcn().setSegundoNombreDeclarante(null);
                        reemplazoSerialRCN.getRcn().setParticulaDeclarante(reemplazoSerialRCN.getReemplazoRCNServicio().getParticulaBase());
                    }
                }

                validarInconsistencia = reemplazoSerialRCN.getReemplazoRCNServicio().isInconRrcnDeclarante();

                if (validarInconsistencia && reemplazoSerialRCN.getRcn().getClaseDocIdentidadDeclarante() != null && reemplazoSerialRCN.getRcn().getNumDocIdentidadDeclarante() != null
                        && reemplazoSerialRCN.getRcn().getPrimerApellidoDeclarante() != null && !reemplazoSerialRCN.getRcn().getPrimerApellidoDeclarante().isEmpty()
                        && reemplazoSerialRCN.getRcn().getPrimerNombreDeclarante() != null && !reemplazoSerialRCN.getRcn().getPrimerNombreDeclarante().isEmpty()) {
                    Boolean hayInconsistencia = this.reemplazoSerialRCN.getReemplazoRCNServicio().verificarInconsistenciasDeclarante(reemplazoSerialRCN.getRcn());

                    if (hayInconsistencia != null) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaNombresDenunciante(hayInconsistencia);
                    } else {
                        throw new Exception(reemplazoSerialRCN.getReemplazoRCNServicio().getMensajeError());
                    }
                }
            }

            /**
             * Testigos
             */
            if (reemplazoSerialRCN.getReemplazoRCNServicio().isInconRrcnTestigos()) {
                validarInconsistencia = reemplazoSerialRCN.getReemplazoRCNServicio().isInconRrcnTestigos();

                if (validarInconsistencia && reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo1() != null && reemplazoSerialRCN.getRcn().getNumDocIdentidadTestigo1() != null
                        && reemplazoSerialRCN.getRcn().getPrimerApellidoTestigo1() != null && !reemplazoSerialRCN.getRcn().getPrimerApellidoTestigo1().isEmpty()
                        && reemplazoSerialRCN.getRcn().getPrimerNombreTestigo1() != null && !reemplazoSerialRCN.getRcn().getPrimerNombreTestigo1().isEmpty()) {
                    Boolean hayInconsistencia = this.reemplazoSerialRCN.getReemplazoRCNServicio().verificarInconsistenciasTestigo1(reemplazoSerialRCN.getRcn());

                    if (hayInconsistencia != null) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaNombresTestigo1(hayInconsistencia);
                    } else {
                        throw new Exception(reemplazoSerialRCN.getReemplazoRCNServicio().getMensajeError());
                    }
                }

                if (validarInconsistencia && reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo2() != null && reemplazoSerialRCN.getRcn().getNumDocIdentidadTestigo2() != null
                        && reemplazoSerialRCN.getRcn().getPrimerApellidoTestigo2() != null && !reemplazoSerialRCN.getRcn().getPrimerApellidoTestigo2().isEmpty()
                        && reemplazoSerialRCN.getRcn().getPrimerNombreTestigo2() != null && !reemplazoSerialRCN.getRcn().getPrimerNombreTestigo2().isEmpty()) {
                    Boolean hayInconsistencia = this.reemplazoSerialRCN.getReemplazoRCNServicio().verificarInconsistenciasTestigo2(reemplazoSerialRCN.getRcn());

                    if (hayInconsistencia != null) {
                        reemplazoSerialRCN.getRcn().setInconsistenciaNombresTestigo2(hayInconsistencia);
                    } else {
                        throw new Exception(reemplazoSerialRCN.getReemplazoRCNServicio().getMensajeError());

                    }
                }
            }
            /**
             * ****************************************************************************************************************************************
             */


            //Se obtiene el tipo de evento rcx.
            JpaGenericController<FormularioEvento> daoFormulario
                    = new JpaGenericController<FormularioEvento>(FormularioEvento.class
                    );
            FormularioEvento frm
                    = daoFormulario.find("FormularioEvento.findByIdItem",
                            new String[]{"idItem"}, reemplazoSerialRCN.getReemplazoRCNServicio().getItemReemplazoRcn());
            reemplazoSerialRCN.getRcn().setTipoEventoRCx(frm.getTipoEventoRCx());
            reemplazoSerialRCN.getRcn().setFechaYHoraGrabacion(new Date());

            //
            ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", reemplazoSerialRCN.getReemplazoRCNServicio().getCurrentLocale());
            MessageFormat formatter = new MessageFormat("", reemplazoSerialRCN.getReemplazoRCNServicio().getCurrentLocale());
            Object[] argumentosMensaje = {
                reemplazoSerialRCN.getRcn().getSerial()!= null ? 
                        Utilidades.lpad(String.valueOf(reemplazoSerialRCN.getRcn().getSerial()), 
                                Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC")), "0")
                        : ""
                ,
                fechaAntigua != null
                ? DateOperations.getFechaFormateada(fechaAntigua, DateOperations.DATE_FORMAT_DDMMYYYY) : "",};

            BigInteger nuip = null;

            if (asignarNuip) {
                LOG.log(Level.INFO, "Reemplazo RCN - asignar nuip inicio. {0} con rcn {1}.", new Object[]{reemplazoSerialRCN.getRcn().getUsuario(), reemplazoSerialRCN.getRcn().getIdRCN()});

                ctrlAsignarNUIP = CtrlAsignarNUIP.getAsignacionNuip();
                List<BigInteger> listaNuipSirc = new ArrayList<>();
                nuip = ctrlAsignarNUIP.asignarNuip(reemplazoSerialRCN.getRcn().getCodOficina(), reemplazoSerialRCN.getReemplazoRCNServicio().getCurrentLocale(), listaNuipSirc, reemplazoSerialRCN.getRcn().getUsuario());
                LOG.log(Level.INFO, "Reemplazo RCN - asignar nuip fin. {0} con rcn {1} y nuip {2}.", new Object[]{reemplazoSerialRCN.getRcn().getUsuario(), reemplazoSerialRCN.getRcn().getIdRCN(), nuip != null ? nuip : ""});
                if (nuip == null) {
                    throw new Exception(ctrlAsignarNUIP.getMsgResultado());
                } else {
                    reemplazoSerialRCN.getRcn().setNumeroDocIdentidadInscrito(String.valueOf(nuip));
                }
            }

            //Inscrito
            if (reemplazoSerialRCN.getRcn().getClaseDocIdentidadInscrito() != null && reemplazoSerialRCN.getRcn().getClaseDocIdentidadInscrito().getClaseDoc().trim().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)) {
                reemplazoSerialRCN.getRcn().setNumeroDocIdentidadInscrito(n.completarNumDoc(reemplazoSerialRCN.getRcn().getClaseDocIdentidadInscrito().getClaseDoc(), reemplazoSerialRCN.getRcn().getNumeroDocIdentidadInscrito()));
            }

            //Padres
            if (reemplazoSerialRCN.getRcn().getClaseDocIdentidadMadre() != null && reemplazoSerialRCN.getRcn().getClaseDocIdentidadMadre().getClaseDoc().trim().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)) {
                reemplazoSerialRCN.getRcn().setNumDocIdentidadMadre(n.completarNumDoc(reemplazoSerialRCN.getRcn().getClaseDocIdentidadMadre().getClaseDoc(), reemplazoSerialRCN.getRcn().getNumDocIdentidadMadre()));
            }
            if (reemplazoSerialRCN.getRcn().getClaseDocIdentidadPadre() != null && reemplazoSerialRCN.getRcn().getClaseDocIdentidadPadre().getClaseDoc().trim().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)) {
                reemplazoSerialRCN.getRcn().setNumeroDocIdentidadPadre(n.completarNumDoc(reemplazoSerialRCN.getRcn().getClaseDocIdentidadPadre().getClaseDoc(), reemplazoSerialRCN.getRcn().getNumeroDocIdentidadPadre()));
            }

            //Denunciante
            if (reemplazoSerialRCN.getRcn().getClaseDocIdentidadDeclarante() != null && reemplazoSerialRCN.getRcn().getClaseDocIdentidadDeclarante().getClaseDoc().trim().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)) {
                reemplazoSerialRCN.getRcn().setNumDocIdentidadDeclarante(n.completarNumDoc(reemplazoSerialRCN.getRcn().getClaseDocIdentidadDeclarante().getClaseDoc(), reemplazoSerialRCN.getRcn().getNumDocIdentidadDeclarante()));
            }

            //Testigos
            if (reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo1() != null && reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo1().getClaseDoc().trim().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)) {
                reemplazoSerialRCN.getRcn().setNumDocIdentidadTestigo1(n.completarNumDoc(reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo1().getClaseDoc(), reemplazoSerialRCN.getRcn().getNumDocIdentidadTestigo1()));
            }
            if (reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo2() != null && reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo2().getClaseDoc().trim().equalsIgnoreCase(TIPO_DOCUMENTO_CEDULA)) {
                reemplazoSerialRCN.getRcn().setNumDocIdentidadTestigo2(n.completarNumDoc(reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo2().getClaseDoc(), reemplazoSerialRCN.getRcn().getNumDocIdentidadTestigo2()));
            }

            if (daoRcn.edit(reemplazoSerialRCN.getRcn(),reemplazoSerialRCN.getRcn().getIdRCN())) {
                grabado = true;

                this.reemplazoSerialRCN.getReemplazoRCNServicio().setNuipAsignado("");

                if (asignarNuip) {
                    argumentosMensaje = new Object[]{
                        nuip
                    };

                    formatter.applyPattern(mensajesError.getString("asignacion.nuip"));
                    this.reemplazoSerialRCN.getReemplazoRCNServicio().setNuipAsignado(formatter.format(argumentosMensaje));
                }

                Estados invalido = daoEstados.find(PropertyGetter.getConfigProperty("ESTADO_INVALIDO"));

                //Se verifica si el origen del serial a reeplazar se encontro en la tabla RCN o en las tablas sircRCNNuip o sircRCNNip
                if (Rcn.class
                        .getSimpleName().equals(reemplazoSerialRCN.getReemplazoRCNServicio().getTipoDatoRRCN())) {
                    reemplazoSerialRCN.getOldRcn().setEstadoProceso(invalido);
                    reemplazoSerialRCN.getOldRcn().setFechaYHoraGrabacion(reemplazoSerialRCN.getRcn().getFechaYHoraGrabacion());
                    reemplazoSerialRCN.getOldRcn().setUsuario(reemplazoSerialRCN.getRcn().getUsuario());
                    reemplazoSerialRCN.getOldRcn().setIpUsuario(reemplazoSerialRCN.getRcn().getIpUsuario());
                    reemplazoSerialRCN.getOldRcn().setUsuarioAnulacion(reemplazoSerialRCN.getRcn().getUsuario());
                    reemplazoSerialRCN.getOldRcn().setFechaAnulacion(new Date());
                    daoRcn.edit(reemplazoSerialRCN.getOldRcn(), reemplazoSerialRCN.getOldRcn().getIdRCN());

                } else {
                    JpaGenericController<ActualizacionesSirc> daoActualizacionesSirc
                            = new JpaGenericController<ActualizacionesSirc>(ActualizacionesSirc.class
                            );

                    boolean existeActualizacionesSirc = true;
                    ActualizacionesSirc actualizacionesSirc = daoActualizacionesSirc.find("ActualizacionesSirc.findBySerialFchInscripcion",
                            new String[]{"serial", "fechaInscripcion"},
                            reemplazoSerialRCN.getOldRcn().getSerial(),reemplazoSerialRCN.getOldRcn().getFechaInscripcion());

                    if (actualizacionesSirc == null) {
                        existeActualizacionesSirc = false;

                        actualizacionesSirc = new ActualizacionesSirc();
                        actualizacionesSirc.setSerial(reemplazoSerialRCN.getOldRcn().getSerial());
                        actualizacionesSirc.setFechaInscripcion(reemplazoSerialRCN.getOldRcn().getFechaInscripcion());
                        actualizacionesSirc.setCodOficina(reemplazoSerialRCN.getOldRcn().getCodOficina().getCodOficina());
                        actualizacionesSirc.setTipoRC(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"));
                    }

                    actualizacionesSirc.setFechaYHoraGrabacion(reemplazoSerialRCN.getRcn().getFechaYHoraGrabacion());
                    actualizacionesSirc.setEstadoProceso(invalido);
                    actualizacionesSirc.setTipoEventoRCx(reemplazoSerialRCN.getRcn().getTipoEventoRCx());
                    actualizacionesSirc.setUsuario(reemplazoSerialRCN.getRcn().getUsuario());
                    actualizacionesSirc.setIpUsuario(reemplazoSerialRCN.getRcn().getIpUsuario());

                    if (existeActualizacionesSirc) {
                        daoActualizacionesSirc.edit(actualizacionesSirc, actualizacionesSirc.getIdactualizacionesSirc());
                    } 
                }
            }

            reemplazoSerialRCN.getReemplazoRCNServicio().setMensajeError(daoRcn.getMsgString());
        } catch (Exception ex) {
            grabado = false;
            reemplazoSerialRCN.getReemplazoRCNServicio().setMensajeError(reemplazoSerialRCN.getReemplazoRCNServicio().getMensajeError() 
                    +(getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES,
                    "grabar.reemplazo.error")));
            reemplazoSerialRCN.getReemplazoRCNServicio().setMensajeError(reemplazoSerialRCN.getReemplazoRCNServicio().getMensajeError()
                    + ex.getMessage() != null ? " " + ex.getMessage() : "");
            LOG.log(Level.SEVERE, "grabarRegistroReemplazoRCN", ex);
        } finally {
            if (asignarNuip && ctrlAsignarNUIP != null) {
                LOG.log(Level.INFO, "Reemplazo RCN - asignar nuip actualizar rango inicio. {0} con rcn {1} y nuip {2}.",
                        new Object[]{reemplazoSerialRCN.getRcn().getUsuario(), reemplazoSerialRCN.getRcn().getIdRCN(), reemplazoSerialRCN.getRcn().getNumeroDocIdentidadInscrito() != null ? reemplazoSerialRCN.getRcn().getNumeroDocIdentidadInscrito() : ""}
                );
                ctrlAsignarNUIP.terminar(grabado);
                LOG.log(Level.INFO, "Reemplazo RCN - asignar nuip actualizar rango fin. {0} con rcn {1} y nuip {2}.",
                        new Object[]{reemplazoSerialRCN.getRcn().getUsuario(), reemplazoSerialRCN.getRcn().getIdRCN(), reemplazoSerialRCN.getRcn().getNumeroDocIdentidadInscrito() != null ? reemplazoSerialRCN.getRcn().getNumeroDocIdentidadInscrito() : ""}
                );
            }

            //Inscrito
            reemplazoSerialRCN.getRcn().setNumeroDocIdentidadInscrito(n.restaurarNumDoc(reemplazoSerialRCN.getRcn().getClaseDocIdentidadInscrito() != null ? reemplazoSerialRCN.getRcn().getClaseDocIdentidadInscrito().getClaseDoc() : null,
                    reemplazoSerialRCN.getRcn().getNumeroDocIdentidadInscrito()));

            //Padres
            reemplazoSerialRCN.getRcn().setNumDocIdentidadMadre(n.restaurarNumDoc(reemplazoSerialRCN.getRcn().getClaseDocIdentidadMadre() != null ? reemplazoSerialRCN.getRcn().getClaseDocIdentidadMadre().getClaseDoc() : null,
                    reemplazoSerialRCN.getRcn().getNumDocIdentidadMadre()));
            reemplazoSerialRCN.getRcn().setNumeroDocIdentidadPadre(n.restaurarNumDoc(reemplazoSerialRCN.getRcn().getClaseDocIdentidadPadre() != null ? reemplazoSerialRCN.getRcn().getClaseDocIdentidadPadre().getClaseDoc() : null,
                    reemplazoSerialRCN.getRcn().getNumeroDocIdentidadPadre()));

            //Denunciante
            reemplazoSerialRCN.getRcn().setNumDocIdentidadDeclarante(n.restaurarNumDoc(reemplazoSerialRCN.getRcn().getClaseDocIdentidadDeclarante() != null ? reemplazoSerialRCN.getRcn().getClaseDocIdentidadDeclarante().getClaseDoc() : null,
                    reemplazoSerialRCN.getRcn().getNumDocIdentidadDeclarante()));

            //Testigos
            reemplazoSerialRCN.getRcn().setNumDocIdentidadTestigo1(n.restaurarNumDoc(reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo1() != null ? reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo1().getClaseDoc() : null,
                    reemplazoSerialRCN.getRcn().getNumDocIdentidadTestigo1()));
            reemplazoSerialRCN.getRcn().setNumDocIdentidadTestigo2(n.restaurarNumDoc(reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo2() != null ? reemplazoSerialRCN.getRcn().getClaseDocIdentidadTestigo2().getClaseDoc() : null,
                    reemplazoSerialRCN.getRcn().getNumDocIdentidadTestigo2()));
        }

        return grabado;
    }
    
    /**
     * Método para actualizar libro de varios cuando exista previamente.
     */
    private boolean actualizarLibroVarios(final LibroVariosDTO libroVariosDTO){
        boolean actualizacion = false;
        try {
            JpaGenericController<LibroVarios> daoLibroVarios = new JpaGenericController<>(LibroVarios.class);
           
            libroVariosEdicion.setDescBeneficiarios(truncarTexto(libroVariosDTO.getInfoPersonasBeneficiadas()));
            libroVariosEdicion.setFechaGrabacion(new Date());
            libroVariosEdicion.setIdActo(libroVariosDTO.getActoSeleccionado());
            libroVariosEdicion.setObservaciones(truncarTexto(libroVariosDTO.getInfoObservaciones()));
            libroVariosEdicion.setOficinaExpide(libroVariosDTO.getUsuario().getIdOficina());
            libroVariosEdicion.setUsuario(libroVariosDTO.getUsuario().getLogin());
            libroVariosEdicion.setClaseDocReg(libroVariosDTO.getClaseDocumentoRegistrado());
            libroVariosEdicion.setNumDocReg(libroVariosDTO.getNumeroDocumentoRegistrado());
            libroVariosEdicion.setFecDocReg(libroVariosDTO.getFechaDocumentoRegistrado());
            libroVariosEdicion.setOfiDocReg(libroVariosDTO.getOficinaDocumentoRegistrado());
            libroVariosEdicion.setClaseDocDeclarante(libroVariosDTO.getRegistroRcn().getClaseDocIdentidadDeclarante());
            libroVariosEdicion.setNumDocDeclarante(libroVariosDTO.getRegistroRcn().getNumDocIdentidadDeclarante());
            libroVariosEdicion.setNombre1Declarante(libroVariosDTO.getRegistroRcn().getPrimerNombreDeclarante());
            libroVariosEdicion.setNombre2Declarante(libroVariosDTO.getRegistroRcn().getSegundoNombreDeclarante());
            libroVariosEdicion.setApellido1Declarante(libroVariosDTO.getRegistroRcn().getPrimerApellidoDeclarante());
            libroVariosEdicion.setApellido2Declarante(libroVariosDTO.getRegistroRcn().getSegundoNombreDeclarante());
            
            LibroVarios libroVarios = daoLibroVarios.edit(libroVariosEdicion);
            if (libroVarios != null) {
                libroVariosDTO.setLibroVarios(libroVariosEdicion);
                actualizacion = true;
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, this.getClass().getSimpleName(), ex);
        }
        return actualizacion;
    }
    
    /**
     * Método para validar la edicion del libro de varios.
     */
    private void confirmacionLibroVariosEdicion(){
        //Edicion de libro de varios
        Boolean libroActualizado = false;
        Boolean registroActualizado = false;

        String fecha = Optional.ofNullable(reemplazoSerialRCN.getLibroVariosDTO().getFechaDocumentoRegistrado())
                .map(new Function<Date, String>() {
                    @Override
                    public String apply(Date fecha) {
                        return fecha.toString();
                    }
                })
                .orElse(null);

        reemplazoSerialRCN.getLibroVariosDTO().setErroresValidacion(
                reemplazoSerialRCN.getLibroVariosService().validarDocumentoRegistrado(
                        reemplazoSerialRCN.getLibroVariosDTO().getClaseDocumentoRegistrado(),
                        reemplazoSerialRCN.getLibroVariosDTO().getNumeroDocumentoRegistrado(),
                        reemplazoSerialRCN.getLibroVariosDTO().getOficinaDocumentoRegistrado(),
                        fecha));
        if (reemplazoSerialRCN.isActivaLibroVarios() && !reemplazoSerialRCN.getLibroVariosDTO().getErroresValidacion()) {
            libroActualizado = actualizarLibroVarios(reemplazoSerialRCN.getLibroVariosDTO());
            if (libroActualizado) {
                registroActualizado = reemplazoSerialRCN.getLibroVariosService().actualizarRcn(reemplazoSerialRCN.getLibroVariosDTO());
                if (registroActualizado) {
                    reemplazoSerialRCN.getLibroVariosDTO().setProcesoFinalizado(registroActualizado);
                }
            } else {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "errorGeneralDeSistema", FacesMessage.SEVERITY_FATAL);
            }
        }

        RequestContext.getCurrentInstance().update(Arrays.asList(
                "mainForm:libroVarios_procesoFinalizado"));
    }
    
    /**
     * Se encarga de recuperar la información del libro de varios
     * para el registro Edición Expedir RCN. 
     */
    private void recuperarLibroVarios(){
        JpaGenericController<LibroVarios> daolibroVarios = new JpaGenericController<>(LibroVarios.class);
        List<LibroVarios> listaLibroVarios =  daolibroVarios.findQuery("LibroVarios.findByIdRcx", 
                new String[] {"idRcx"}, reemplazoSerialRCN.getRcn().getIdRCN());
        if(listaLibroVarios.isEmpty() ){
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "alert.libroVarios.sin.grabados", FacesMessage.SEVERITY_INFO);
        } else if (!listaLibroVarios.isEmpty() ){
            libroVariosEdicion = listaLibroVarios.get(0);
            reemplazoSerialRCN.getLibroVariosDTO().setLibroVarios(libroVariosEdicion);
            reemplazoSerialRCN.getLibroVariosDTO().setActoSeleccionado(
                    listaLibroVarios.get(0).getIdActo() != null ? listaLibroVarios.get(0).getIdActo() : null);
            reemplazoSerialRCN.getLibroVariosDTO().setClaseDocumentoRegistrado(
                    listaLibroVarios.get(0).getClaseDocReg()!=null ? listaLibroVarios.get(0).getClaseDocReg() : null);
            reemplazoSerialRCN.getLibroVariosDTO().setNumeroDocumentoRegistrado(
                    listaLibroVarios.get(0).getNumDocReg() !=null ? listaLibroVarios.get(0).getNumDocReg() : null);
            reemplazoSerialRCN.getLibroVariosDTO().setFechaDocumentoRegistrado(
                    listaLibroVarios.get(0).getFecDocReg()!=null ? listaLibroVarios.get(0).getFecDocReg() : null);
            reemplazoSerialRCN.getLibroVariosDTO().setOficinaDocumentoRegistrado(
                    listaLibroVarios.get(0).getOfiDocReg() !=null ? listaLibroVarios.get(0).getOfiDocReg() : null);
            reemplazoSerialRCN.getLibroVariosDTO().setInfoPersonasBeneficiadas(
                    listaLibroVarios.get(0).getDescBeneficiarios() != null ? listaLibroVarios.get(0).getDescBeneficiarios() : null);
            reemplazoSerialRCN.getLibroVariosDTO().setInfoObservaciones(
                    listaLibroVarios.get(0).getObservaciones() != null ? listaLibroVarios.get(0).getObservaciones() : null);
        } else if (!listaLibroVarios.isEmpty() && listaLibroVarios.size() > 2){
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                            "alert.libroVarios.grabados", FacesMessage.SEVERITY_INFO, listaLibroVarios.size());
        }
    }
    
    /**
     * @return reemplazoSerialRCN Bean encargado de reemplazo RCN.
     */
    public ManageBeanReemplazoRCN getReemplazoSerialRCN() {
        return reemplazoSerialRCN;
    }
    
    /**
     * @param reemplazoSerialRCN Bean encargado de reemplazo RCN.
     */
    public void setReemplazoSerialRCN(ManageBeanReemplazoRCN reemplazoSerialRCN) {
        this.reemplazoSerialRCN = reemplazoSerialRCN;
    }
    
}
