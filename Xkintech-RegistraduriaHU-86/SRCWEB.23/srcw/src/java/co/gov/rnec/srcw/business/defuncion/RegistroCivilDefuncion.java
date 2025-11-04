/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.defuncion;

import co.gov.rnec.srcw.clientesrcw.Adaptador;
import static co.gov.rnec.srcw.clientesrcw.Adaptador.adaptaListaEstadosSrcw;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCD;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceTI;
import co.gov.rnec.srcw.config.PropertyGetter;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;
import co.gov.rnec.srcw.dataaccess.dao.IOficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.OficinaDao;
import co.gov.rnec.srcw.dataaccess.dao.RcdDao;
import co.gov.rnec.srcw.dataaccess.dao.RcdJpaController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircRCDJpaController;
import co.gov.rnec.srcw.dataaccess.dao.VrcdDao;
import co.gov.rnec.srcw.dataaccess.dao.ani.ParticulaDAO;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.FormularioValidaciones;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TipoAntecedenteRCx;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.Vigencia;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import java.lang.reflect.Method;
import java.math.BigInteger;
import java.text.MessageFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.http.HttpSession;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import co.gov.rnec.srcw.utilities.Utilidades;

/**
 * <p>
 *
 * <br>
 * Fecha de Creación: 13/01/2013
 * </p>
 * 
 * <p>Fecha Modificacion: 18/01/2016<br>Sergio AndresReyes Lopez</p>
 *
 * <p>Modificacion</p>
 * 
 * <p>Se añaden los atributos {@link #TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES},
 * {@link #MENSAJES}, {@link #ERROR_SIN_DATOS}, {@link #ERROR_SIN_OFICINA_AUTORIZA}</p>
 * 
 * <p>Jose Polo - 2019-02-18</p>
 * 
 * @author Leonardo Reyes - IDSYSTEM
 */
public class RegistroCivilDefuncion {

    private static final Logger LOG = Logger.getLogger(RegistroCivilDefuncion.class.getName());
    private static final ResourceBundle MENSAJES = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes");
    /**
     * Codigo para el estado valido usado en el sistema SIRC
     */
    private static final String SIRC_ESTADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO");
    /**
     * Codigo para el estado reemplazado valido usado en el sistema SIRC
     */
    private static final String SIRC_ESTADO_REEMPLAZADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");
    /**
     * Codigo para el estado reemplazado valido usado en el sistema SIRC
     */
    private static final String SIRC_ESTADO_ANOMALO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO");
    /**
     * Codigo para el estado reemplazado valido usado en el sistema SIRC
     */
    private static final String SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO");
    /**
     * Codigo para el estado Invalido en SRCWEB
     */
    private static final String ESTADO_INVALIDO = PropertyGetter.getConfigProperty("ESTADO_INVALIDO");
    /**
     * Codigo para el estado Invalido en SRCWEB
     */
    private static final String ESTADO_OTORGADO = PropertyGetter.getConfigProperty("ESTADO_OTORGADO");
    /**
     * Id del perfil Funcionarios clínicas y hospitales en la tabla {@code SGR_PERFIL}
     */
    public static final String TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES = PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES");
    /**
     * Mensaje de error que se mostrara si se trata de guardar un registro civil sin datos.
     */
    public static final String ERROR_SIN_DATOS = MENSAJES.getString("error.validar.sin.datos");
    /**
     * Mensaje de error que se mostrara si no existe una oficina que autoriza la creacion del registro civil
     */
    public static final String ERROR_SIN_OFICINA_AUTORIZA = MENSAJES.getString("error.validar.ofician.autriza");
    

    /**
     * Mensaje generado al realizar una operación.
     */
    private String msgResultado;

    /**
     * Listado de documentos antecedentes a usar en un RCD.
     */
    private List<TipoDocAntecedente> docAntecedentes;

    /**
     * Indica si el tipo documento presentado es testigos o no.
     */
    private Boolean documentoTestigos;

    /**
     * Archivo de idioma.
     */
    private Locale locale;

    /**
     * Oficina que realiza la expedición.
     */
    private Oficina oficina;

    /**
     * Nombre de usuario que realiza la expedición.
     */
    private String usuario;

    /**
     * <p>
     * Inicializa un objeto con un archivo de idioma.</p>
     *
     * @param locale indica el idioma a usar en los mensajes.
     *
     * @param oficina oficina donde se realiza la expedición.
     *
     * @param usuario nombre de usuario que realiza la petición.
     */
    public RegistroCivilDefuncion(Locale locale, Oficina oficina, String usuario) {
        this.locale = locale;
        this.oficina = oficina;
        this.usuario = usuario;
    }

    /**
     * <p>
     * Retorna el mensaje generado al realizar una operación.</p>
     *
     * @return {@link #msgResultado}.
     */
    public String getMsgResultado() {
        return msgResultado;
    }

    /**
     * <p>
     * Retorna la lista de documentos antecedentes a usar en un RCD.</p>
     *
     * @return {@link #docAntecedentes};
     */
    public List<TipoDocAntecedente> getDocAntecedentes() {
        return docAntecedentes;
    }

    /**
     * <p>
     * Retorna si el documento antecedentes es Testigos o no.</p>
     *
     * @return {@link #documentoTestigos};
     */
    public Boolean getDocumentoTestigos() {
        return documentoTestigos;
    }

    /**
     * <p>
     * </p> @param serial serial del registro civil de defunción registrado.
     */
    public void validarSerial(String serial, String codoficina) {

    }

    /**
     * Valida si existe o no un registro en la tabla RCD con el serial, la clase
     * y el número del documento de identidad y la fecha de inscripción del
     * registro civil de defunción.
     *
     * @param serial serial del registro civil de defunción registrado.
     * @param claseDocIdentidadFallecido clase de documento de identidad.
     * @param numDocIdentidadFallecido número del documento de identidad.
     * @param fechaInscripcion fecha de inscripción del registro civil de
     * defunción.
     * @return true si existe al menos una coincidencia.
     */
    public boolean verificarExistenciaRCD(String serial, String claseDocIdentidadFallecido,
            String numDocIdentidadFallecido, String fechaInscripcion) {
        boolean existe = false;

        RcdJpaController jpaRcd = new RcdJpaController();
        Rcd rcd = jpaRcd.buscarRcd(serial, claseDocIdentidadFallecido, numDocIdentidadFallecido, fechaInscripcion, 1);

        if (rcd != null) {
            existe = true;
        }

        return existe;
    }

    /**
     * Valida si existe o no un registro en la tabla RCD con la clase y el
     * número del documento de identidad.
     *
     * @param claseDocIdentidadFallecido clase de documento de identidad.
     * @param numDocIdentidadFallecido número del documento de identidad.
     * @return true si existe al menos una coincidencia.
     */
    public boolean verificarCoincidenciaRCD(String claseDocIdentidadFallecido, String numDocIdentidadFallecido) {
        boolean existe = false;

        RcdJpaController jpaRcd = new RcdJpaController();
        Rcd rcd = jpaRcd.buscarRcd(claseDocIdentidadFallecido, numDocIdentidadFallecido, 1);

        if (rcd != null) {
            existe = true;
        }

        return existe;
    }

    /**
     * Valida si existe o no un registro en la tabla RCD con el serial.
     *
     * @param serial serial del registro civil de defunción registrado.
     * @return true si existe al menos una coincidencia.
     */
    public boolean verificarCoincidenciaRCD(String serial) {
        boolean existe = false;

        RcdJpaController jpaRcd = new RcdJpaController();
        Rcd rcd = jpaRcd.buscarRcd(serial);

        if (rcd != null) {
            existe = true;
        }

        return existe;
    }

    /**
     * Valida si existe o no un registro en la tabla RCD con el serial.
     *
     * @param serial serial del registro civil de defunción registrado.
     * @return true si existe al menos una coincidencia.
     */
    public boolean verificarCoincidenciaSircRCD(String serial) {
        boolean existe = false;

        SircRCDJpaController jpaRcd = new SircRCDJpaController();
        SircRCD sircRcd = jpaRcd.buscarSircRcd(serial);

        if (sircRcd != null) {
            existe = true;
        }

        return existe;
    }

    /**
     * <p>
     * Busca un registro en la tabla SIRC-RCD con la clase y el número del
     * documento de identidad.
     * </p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCD</li>
     * </ul>
     * <p>José Polo - 2017-09-29.</p>
     *
     * @param claseDocIdentidadFallecido clase de documento de identidad.
     * @param numDocIdentidadFallecido número del documento de identidad.
     * @param estados lista de estados con los cuales se consultará.
     * @return objeto {@link co.gov.rnec.srcw.model.SircRCD SircRCD} con la
     * información del primer registro encontrado.
     */
    public SircRCD buscarDocumentoSircRCD(String claseDocIdentidadFallecido,
            String numDocIdentidadFallecido, List<String> estados) {

        SircRCD sircRcd = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCD> jpaRcd
                    = new SircGenericController<SircRCD>(SircRCD.class, this.oficina, this.usuario);

            List<SircRCD> sircRcdlist = jpaRcd.findQuery("SircRCD.findByDocumentoValido",
                    new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido", "estadoList"},
                    claseDocIdentidadFallecido, numDocIdentidadFallecido, estados);

            if (sircRcdlist != null && !sircRcdlist.isEmpty()) {
                sircRcd = sircRcdlist.get(0);
            }
        } else {
            try {
                List<SircRCD> sircRCDList = ConsultarWebServiceRCD.buscarSircRCDClaseDocYNumDocFallecido(claseDocIdentidadFallecido,
                        numDocIdentidadFallecido, adaptaListaEstadosSrcw(estados));
                if (sircRCDList != null && !sircRCDList.isEmpty()) {
                    if (sircRCDList.size() > 1) {
                        Object[] messageArguments = {"RegistroCivilDefuncion.buscarDocumentoSircRCD", claseDocIdentidadFallecido
                            + " " + numDocIdentidadFallecido};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRcd = sircRCDList.get(0);
                }
            } catch (ParseException | NumberFormatException | WebServiceInvocationException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        return sircRcd;
    }

    /**
     * <p>
     * Busca un registro en la tabla SIRC-RCD con la clase y el número del
     * documento de identidad.
     * </p>
     *
     * @param claseDocIdentidadFallecido clase de documento de identidad.
     * @param numDocIdentidadFallecido número del documento de identidad.
     * @param estados lista de estados con los cuales se consultará.
     * @return objeto {@link co.gov.rnec.srcw.model.SircRCD SircRCD} con la
     * información del primer registro encontrado.
     */
    public Rcd buscarDocumentoRCD(String claseDocIdentidadFallecido,
            String numDocIdentidadFallecido, List<String> estados) {
        JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);

        List<Rcd> rcd = jpaRcd.findQuery("Rcd.findByDocumentoValido",
                new String[]{"claseDoc", "numDocIdentidadFallecido", "estadoList"},
                claseDocIdentidadFallecido, numDocIdentidadFallecido, estados);

        if (rcd != null && !rcd.isEmpty()) {
            return rcd.get(0);
        }

        return null;
    }

    /**
     * Valida que la fecha de defunción no sea mayor a la fecha de inscripción.
     *
     * @param fechaDefuncion fecha de defunción registrada.
     * @param fechaInscripcion fecha de inscripción del registro civil de
     * defunción.
     * @return true si la fecha de defunción no es mayor que la fecha de
     * inscripción.
     */
    public boolean validarFechas(Date fechaDefuncion, Date fechaInscripcion) {
        boolean fechasCorrectas = false;

        Date fchActual = DateOperations.getFechaFormateada(DateOperations.DATE_FORMAT_YYYY_MM_DD, new Date());

        if (!fechaDefuncion.after(fechaInscripcion) && !fechaInscripcion.after(fchActual)) {
            fechasCorrectas = true;
        }

        return fechasCorrectas;
    }

    /**
     * <p>
     * Realiza la grabación de un registro civil de defunción.</p>
     *
     * <p>Modificacion</p>
     * 
     * <p>Se modifica la forma en que se valida el perfil del usuario</p>
     * 
     * <p>Jose Polo - 2019-02-18</p>
     * 
     * @param rcd objeto {@link co.gov.rnec.srcw.model.Rcd Rcd} con
     * el registro civil de defunción a grabar.
     *
     * @param item identificador del formulario en el menú.
     * @param session
     *
     * @return objeto {@link co.gov.rnec.srcw.model.Rcd Rcd} actualizado si el
     * registro fue grabado de forma exitosa, {@code null} en caso contrario.
     */
    public Rcd grabarRCD(Rcd rcd, int item, HttpSession session) {
        boolean grabado;
        msgResultado = "";

        if (rcd == null) {
            msgResultado = ERROR_SIN_DATOS;
            return null;
        }

        String tipoPerfil;
        SgrUsuario sgrUsuario = (SgrUsuario)session.getAttribute("usuario");
        tipoPerfil = Utilidades.getPerfil(sgrUsuario, String.valueOf(item));
        
        if (tipoPerfil.equals(TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES)) {
            if (rcd.getCodOficinaAutorizaRCD() == null) {
                msgResultado = ERROR_SIN_OFICINA_AUTORIZA;
                return null;
            }
        }
        
        /**
         * ****************************************************************************************************************************************
         */
        /**
         * Se obtienen las clases de documentos.
         */
        JpaGenericController<ClaseDoc> daoClaseDoc
                = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
        ClaseDoc claseDoc;

        if (rcd.getClaseDocIdentidadFallecido() != null
                && rcd.getClaseDocIdentidadFallecido().getClaseDoc() != null && !rcd.getClaseDocIdentidadFallecido().getClaseDoc().isEmpty()) {
            claseDoc = daoClaseDoc.find(rcd.getClaseDocIdentidadFallecido().getClaseDoc());
            rcd.setClaseDocIdentidadFallecido(claseDoc);
        }

        if (rcd.getClaseDocIdentidadDenunciante() != null
                && rcd.getClaseDocIdentidadDenunciante().getClaseDoc() != null && !rcd.getClaseDocIdentidadDenunciante().getClaseDoc().isEmpty()) {
            claseDoc = daoClaseDoc.find(rcd.getClaseDocIdentidadDenunciante().getClaseDoc());
            rcd.setClaseDocIdentidadDenunciante(claseDoc);
        } else {
            rcd.setClaseDocIdentidadDenunciante(null);
        }

        if (rcd.getClaseDocIdentidadTestigo1() != null
                && rcd.getClaseDocIdentidadTestigo1().getClaseDoc() != null && !rcd.getClaseDocIdentidadTestigo1().getClaseDoc().isEmpty()) {
            claseDoc = daoClaseDoc.find(rcd.getClaseDocIdentidadTestigo1().getClaseDoc());
            rcd.setClaseDocIdentidadTestigo1(claseDoc);
        } else {
            rcd.setClaseDocIdentidadTestigo1(null);
        }

        if (rcd.getClaseDocIdentidadTestigo2() != null
                && rcd.getClaseDocIdentidadTestigo2().getClaseDoc() != null && !rcd.getClaseDocIdentidadTestigo2().getClaseDoc().isEmpty()) {
            claseDoc = daoClaseDoc.find(rcd.getClaseDocIdentidadTestigo2().getClaseDoc());
            rcd.setClaseDocIdentidadTestigo2(claseDoc);
        } else {
            rcd.setClaseDocIdentidadTestigo2(null);
        }
        /**
         * ****************************************************************************************************************************************
         */

        /**
         * ****************************************************************************************************************************************
         */
        /**
         * Se obtiene la oficina.
         */
        if (rcd.getCodOficinaRCD() != null && rcd.getCodOficinaRCD().getTipoOficina() == null) {
            JpaGenericController<Oficina> dao = new JpaGenericController<Oficina>(Oficina.class);
            Oficina oficina = dao.find(rcd.getCodOficinaRCD().getCodOficina());

            rcd.setCodOficinaRCD(oficina);
        }
        /**
         * ****************************************************************************************************************************************
         */

        /**
         * ****************************************************************************************************************************************
         */
        /**
         * Sexo
         */
        if (rcd.getSexo() != null
                && rcd.getSexo().getCodSexo() != null && !rcd.getSexo().getCodSexo().toString().isEmpty()) {
            JpaGenericController<Sexo> dao = new JpaGenericController<Sexo>(Sexo.class);
            Sexo sexo = dao.find(rcd.getSexo().getCodSexo());

            rcd.setSexo(sexo);
        } else {
            rcd.setSexo(null);
        }
        /**
         * ****************************************************************************************************************************************
         */

        /**
         * ****************************************************************************************************************************************
         */
        /**
         * País
         */
        if (rcd.getPaisDefuncion() != null
                && rcd.getPaisDefuncion().getCodPais() != null && rcd.getPaisDefuncion().getCodPais().intValue() > 0) {
            JpaGenericController<Pais> dao = new JpaGenericController<Pais>(Pais.class);
            Pais pais = dao.find(rcd.getPaisDefuncion().getCodPais());

            rcd.setPaisDefuncion(pais);
        } else {
            rcd.setPaisDefuncion(null);
        }
        /**
         * ****************************************************************************************************************************************
         */

        /**
         * ****************************************************************************************************************************************
         */
        /**
         * Departamento
         */
        if (rcd.getDeptoDefuncion() != null
                && rcd.getDeptoDefuncion().getCodDepto() != null && rcd.getDeptoDefuncion().getCodDepto().shortValue() > -1) {
            JpaGenericController<Depto> dao = new JpaGenericController<Depto>(Depto.class);
            Depto oficina = dao.find(rcd.getDeptoDefuncion().getCodDepto());

            rcd.setDeptoDefuncion(oficina);
        } else {
            rcd.setDeptoDefuncion(null);
        }
        /**
         * ****************************************************************************************************************************************
         */

        /**
         * ****************************************************************************************************************************************
         */
        /**
         * Municipio
         */
        if (rcd.getMpioDefuncion() != null
                && rcd.getMpioDefuncion().getCodMpio() != null && rcd.getMpioDefuncion().getCodMpio().intValue() > 0) {
            JpaGenericController<Mpio> dao = new JpaGenericController<Mpio>(Mpio.class);

            Mpio mpio = dao.find(rcd.getMpioDefuncion().getCodMpio());

            rcd.setMpioDefuncion(mpio);
        } else {
            rcd.setMpioDefuncion(null);
        }
        /**
         * ****************************************************************************************************************************************
         */

        /**
         * ****************************************************************************************************************************************
         */
        /**
         * Corregimiento
         */
        if (rcd.getCorregDefuncion() != null && rcd.getCorregDefuncion().getIdCorreg().longValue() > 0) {
            JpaGenericController<Correg> dao = new JpaGenericController<Correg>(Correg.class);
            Correg correg = dao.find(rcd.getCorregDefuncion().getIdCorreg());

            rcd.setCorregDefuncion(correg);
        } else {
            rcd.setCorregDefuncion(null);
        }
        /**
         * ****************************************************************************************************************************************
         */

        /**
         * ****************************************************************************************************************************************
         */
        /**
         * TipoDeclaranteJuridico
         */
        if (rcd.getTipoDeclaranteJuridico() != null
                && rcd.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() != null && !rcd.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico().isEmpty()) {
            JpaGenericController<TipoDeclaranteJuridico> dao
                    = new JpaGenericController<TipoDeclaranteJuridico>(TipoDeclaranteJuridico.class);
            TipoDeclaranteJuridico tipoDeclaranteJuridico = dao.find(rcd.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico());

            rcd.setTipoDeclaranteJuridico(tipoDeclaranteJuridico);
        } else {
            rcd.setTipoDeclaranteJuridico(null);
        }
        /**
         * ****************************************************************************************************************************************
         */

        /**
         * ****************************************************************************************************************************************
         */
        /**
         * TipoDocAntecedente
         */
        if (rcd.getDocAntecedente() != null
                && rcd.getDocAntecedente().getCodTipoDocAntecedente() != null && !rcd.getDocAntecedente().getCodTipoDocAntecedente().toString().isEmpty()) {
            JpaGenericController<TipoDocAntecedente> dao = new JpaGenericController<TipoDocAntecedente>(TipoDocAntecedente.class);
            TipoDocAntecedente docAntecedente = dao.find(rcd.getDocAntecedente().getCodTipoDocAntecedente());

            rcd.setDocAntecedente(docAntecedente);
        } else {
            rcd.setDocAntecedente(null);
        }
        /**
         * ****************************************************************************************************************************************
         */

        /**
         * ****************************************************************************************************************************************
         */
        /**
         * Estado
         */
        if (rcd.getEstadoProceso() != null
                && rcd.getEstadoProceso().getCodEstados() != null && !rcd.getEstadoProceso().getCodEstados().isEmpty()) {
            JpaGenericController<Estados> dao = new JpaGenericController<Estados>(Estados.class);
            Estados estados = dao.find(rcd.getEstadoProceso().getCodEstados());

            rcd.setEstadoProceso(estados);
        } else {
            rcd.setEstadoProceso(null);
        }
        /**
         * ****************************************************************************************************************************************
         */

        /**
         * Inconsistencias en nombres. *
         */
        FormularioValidaciones validacion;

        rcd.setInconsistenciaNombresInscrito(false);
        rcd.setInconsistenciaSexo(false);
        rcd.setInconsistenciaNombresDenunciante(false);
        rcd.setInconsistenciaNombresTestigo1(false);
        rcd.setInconsistenciaNombresTestigo2(false);

        if (rcd.getClaseDocIdentidadFallecido() != null
                && rcd.getClaseDocIdentidadFallecido().getClaseDoc() != null && !rcd.getClaseDocIdentidadFallecido().getClaseDoc().isEmpty()
                && rcd.getNumDocIdentidadFallecido() != null && !rcd.getNumDocIdentidadFallecido().isEmpty()) {

            JpaGenericController<FormularioValidaciones> daoValidaciones
                    = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);

            validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "campo", "dato"},
                    item, "verificarClaseDoc", rcd.getClaseDocIdentidadFallecido().getClaseDoc());

            if (validacion != null) {
                LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Inica validacion 1 con reflection.", sgrUsuario.getLogin());
                try {
                    String metodo = validacion.getMetodo();
                    Class[] types = new Class[]{String.class};
                    Method method = null;
                    Object objResultado = null;

                    if (metodo != null) {
                        if (metodo.contains(",")) {
                            String[] metodos = metodo.split(",");

                            for (String str : metodos) {
                                method = this.getClass().getMethod(str, types);
                                objResultado = method.invoke(this, rcd.getNumDocIdentidadFallecido());

                                if (objResultado != null) {
                                    if (objResultado instanceof SircRCNNuip && ((SircRCNNuip) objResultado).getSerial() != null) {
                                        break;
                                    } else if (objResultado instanceof SircRCNNip && ((SircRCNNip) objResultado).getSerial() != null) {
                                        break;
                                    }
                                }
                            }
                        } else {
                            method = this.getClass().getMethod(metodo, types);
                            objResultado = method.invoke(this, rcd.getNumDocIdentidadFallecido());
                        }
                    }

                    if (objResultado != null) {
                        if (objResultado instanceof Ani && ((Ani) objResultado).getANINuip() != null) {
                            Ani ani = (Ani) objResultado;

                            if (!ani.getANIApellido1().trim().equals(rcd.getApellido1Fallecido())
                                    || (ani.getANIApellido2() != null && !ani.getANIApellido2().trim().equals(rcd.getApellido2Fallecido()))
                                    || !ani.getANINombre1().trim().equals(rcd.getNombre1Fallecido())
                                    || (ani.getANINombre2() != null && !ani.getANINombre2().trim().equals(rcd.getNombre2Fallecido()))
                                    || (ani.getPARId() != null && !ani.getPARId().toString().equals(rcd.getParticulaFallecido()))) {
                                rcd.setInconsistenciaNombresInscrito(true);
                            }

                            if (!ani.getANISexo().equals(rcd.getSexo().getCodSexo())) {
                                rcd.setInconsistenciaSexo(true);
                            }
                        } else if (objResultado instanceof SircTI && ((SircTI) objResultado).getNumDocIdentidad() != null) {
                            SircTI sircTI = (SircTI) objResultado;

                            if (!sircTI.getApellido1().trim().equals(rcd.getApellido1Fallecido())
                                    || (sircTI.getApellido2() != null && !sircTI.getApellido2().trim().equals(rcd.getApellido2Fallecido()))
                                    || !sircTI.getNombre1().trim().equals(rcd.getNombre1Fallecido())
                                    || (sircTI.getNombre2() != null && !sircTI.getNombre2().trim().equals(rcd.getNombre2Fallecido()))) {
                                rcd.setInconsistenciaNombresInscrito(true);
                            }

                            if (!sircTI.getSexo().equals(rcd.getSexo().getCodSexo())) {
                                rcd.setInconsistenciaSexo(true);
                            }
                        } else if (objResultado instanceof SircRCNNuip && ((SircRCNNuip) objResultado).getSerial() != null) {
                            SircRCNNuip sircRCNNuip = (SircRCNNuip) objResultado;

                            if (!sircRCNNuip.getApellido1().trim().equals(rcd.getApellido1Fallecido())
                                    || !sircRCNNuip.getApellido2().trim().equals(rcd.getApellido2Fallecido())
                                    || !sircRCNNuip.getNombre1().trim().equals(rcd.getNombre1Fallecido())
                                    || !sircRCNNuip.getNombre2().trim().equals(rcd.getNombre2Fallecido())) {
                                rcd.setInconsistenciaNombresInscrito(true);
                            }

                            if (!sircRCNNuip.getSexo().equals(rcd.getSexo().getCodSexo())) {
                                rcd.setInconsistenciaSexo(true);
                            }
                        } else if (objResultado instanceof SircRCNNip && ((SircRCNNip) objResultado).getSerial() != null) {
                            SircRCNNip sircRCNNip = (SircRCNNip) objResultado;

                            if (!sircRCNNip.getApellido1().trim().equals(rcd.getApellido1Fallecido())
                                    || !sircRCNNip.getApellido2().trim().equals(rcd.getApellido2Fallecido())
                                    || !sircRCNNip.getNombre1().trim().equals(rcd.getNombre1Fallecido())
                                    || !sircRCNNip.getNombre2().trim().equals(rcd.getNombre2Fallecido())) {
                                rcd.setInconsistenciaNombresInscrito(true);
                            }

                            if (!sircRCNNip.getSexo().equals(rcd.getSexo().getCodSexo())) {
                                rcd.setInconsistenciaSexo(true);
                            }
                        }

                    }
                } catch (Exception ex) {
                    Logger.getLogger(RegistroCivilDefuncion.class.getName()).log(Level.SEVERE, "grabarRCD", ex);
                }
                LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Finaliza validacion 1 con reflection.", sgrUsuario.getLogin());
            }
        }

        //Denunciante
        if (rcd.getClaseDocIdentidadDenunciante() != null && rcd.getClaseDocIdentidadDenunciante().getClaseDoc() != null
                && !rcd.getClaseDocIdentidadDenunciante().getClaseDoc().isEmpty()) {
            JpaGenericController<FormularioValidaciones> daoValidaciones
                    = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);

            validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "campo", "dato"},
                    item, "verificarClaseDoc", rcd.getClaseDocIdentidadDenunciante().getClaseDoc());

            if (validacion != null) {
                LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Inica validacion 2 con reflection.", sgrUsuario.getLogin());
                try {
                    String metodo = validacion.getMetodo();
                    Class[] types = new Class[]{String.class};
                    Method method = this.getClass().getMethod(metodo, types);

                    Object object = method.invoke(this, rcd.getNumDocIdentidadDenunciante());

                    if (object != null && object instanceof Ani) {
                        Ani ani = (Ani) object;
                        
                        if (ani.getANINuip() != null) {
                            if (ani.getANINombre2() == null) {
                                ani.setANINombre2("");
                            }
                            if (ani.getANIApellido2() == null) {
                                ani.setANIApellido2("");
                            }
                            if (!ani.getANIApellido1().trim().equals(rcd.getApellido1Denunciante())
                                    || !ani.getANIApellido2().trim().equals(rcd.getApellido2Denunciante())
                                    || !ani.getANINombre1().trim().equals(rcd.getNombre1Denunciante())
                                    || !ani.getANINombre2().trim().equals(rcd.getNombre2Denunciante())
                                    || !ani.getPARId().toString().equals(rcd.getParticulaDenunciante())) {
                                rcd.setInconsistenciaNombresDenunciante(true);
                            }
                        }
                    }
                } catch (Exception ex) {
                    Logger.getLogger(RegistroCivilDefuncion.class.getName()).log(Level.SEVERE, "grabarRCD", ex);
                }
                LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Finaliza validacion 2 con reflection.", sgrUsuario.getLogin());
            }
        }

        //Testigos
        if (rcd.getNumDocIdentidadTestigo1() != null && !rcd.getNumDocIdentidadTestigo1().isEmpty()
                && rcd.getNumDocIdentidadTestigo2() != null && !rcd.getNumDocIdentidadTestigo2().isEmpty()) {

            JpaGenericController<FormularioValidaciones> daoValidaciones
                    = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);

            //testigo 1
            validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "campo", "dato"},
                    item, "verificarClaseDoc", rcd.getClaseDocIdentidadTestigo1().getClaseDoc());

            if (validacion != null) {
                LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Inica validacion 3 con reflection.", sgrUsuario.getLogin());
                try {
                    String metodo = validacion.getMetodo();
                    Class[] types = new Class[]{String.class};
                    Method method = this.getClass().getMethod(metodo, types);

                    Object object = method.invoke(this, rcd.getNumDocIdentidadTestigo1());

                    if (object != null && object instanceof Ani) {
                        Ani ani = (Ani) object;

                        if (ani.getANINuip() != null) {
                            if (!ani.getANIApellido1().trim().equals(rcd.getApellido1Testigo1())
                                    || !ani.getANIApellido2().trim().equals(rcd.getApellido2Testigo1())
                                    || !ani.getANINombre1().trim().equals(rcd.getNombre1Testigo1())
                                    || !ani.getANINombre2().trim().equals(rcd.getNombre2Testigo1())
                                    || !ani.getPARId().toString().equals(rcd.getParticulaTestigo1())) {
                                rcd.setInconsistenciaNombresTestigo1(true);
                            }
                        }
                    }
                } catch (Exception ex) {
                    Logger.getLogger(RegistroCivilDefuncion.class.getName()).log(Level.SEVERE, "grabarRCD", ex);
                }
                LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Finaliza validacion 3 con reflection.", sgrUsuario.getLogin());
            }

            //testigo 2
            validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "campo", "dato"},
                    item, "verificarClaseDoc", rcd.getClaseDocIdentidadTestigo2().getClaseDoc());

            if (validacion != null) {
                LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Inica validacion 4 con reflection.", sgrUsuario.getLogin());
                try {
                    String metodo = validacion.getMetodo();
                    Class[] types = new Class[]{String.class};
                    Method method = this.getClass().getMethod(metodo, types);

                    Object object = method.invoke(this, rcd.getNumDocIdentidadTestigo2());

                    if (object != null && object instanceof Ani) {
                        Ani ani = (Ani) object;

                        if (ani.getANINuip() != null) {
                            if (!ani.getANIApellido1().trim().equals(rcd.getApellido1Testigo2())
                                    || !ani.getANIApellido2().trim().equals(rcd.getApellido2Testigo2())
                                    || !ani.getANINombre1().trim().equals(rcd.getNombre1Testigo2())
                                    || !ani.getANINombre2().trim().equals(rcd.getNombre2Testigo2())
                                    || !ani.getPARId().toString().equals(rcd.getParticulaTestigo2())) {
                                rcd.setInconsistenciaNombresTestigo2(true);
                            }
                        }
                    }
                } catch (Exception ex) {
                    Logger.getLogger(RegistroCivilDefuncion.class.getName()).log(Level.SEVERE, "grabarRCD", ex);
                }
                LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Finaliza validacion 4 con reflection.", sgrUsuario.getLogin());
            }
        }

        NumDocValidations n = new NumDocValidations(this.locale);

        // Inscrito
        if (rcd.getClaseDocIdentidadFallecido() != null
                && rcd.getClaseDocIdentidadFallecido().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            rcd.setNumDocIdentidadFallecido(n.completarNumDoc(rcd.getClaseDocIdentidadFallecido().getClaseDoc().trim(), rcd.getNumDocIdentidadFallecido()));
        }
        // Denunciante
        if (rcd.getClaseDocIdentidadDenunciante() != null
                && rcd.getClaseDocIdentidadDenunciante().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            rcd.setNumDocIdentidadDenunciante(n.completarNumDoc(rcd.getClaseDocIdentidadDenunciante().getClaseDoc().trim(), rcd.getNumDocIdentidadDenunciante()));
        }
        // Testigos
        if (rcd.getClaseDocIdentidadTestigo1() != null
                && rcd.getClaseDocIdentidadTestigo1().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            rcd.setNumDocIdentidadTestigo1(n.completarNumDoc(rcd.getClaseDocIdentidadTestigo1().getClaseDoc().trim(), rcd.getNumDocIdentidadTestigo1()));
        }
        if (rcd.getClaseDocIdentidadTestigo2() != null
                && rcd.getClaseDocIdentidadTestigo2().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            rcd.setNumDocIdentidadTestigo2(n.completarNumDoc(rcd.getClaseDocIdentidadTestigo2().getClaseDoc().trim(), rcd.getNumDocIdentidadTestigo2()));
        }

        boolean error = false;
        LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Inicia.", sgrUsuario.getLogin());
        // Grabación
        try {
            rcd.setFechaYHoraGrabacion(new Date());

            JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
            grabado = jpaRcd.create(rcd);

            if (!grabado) {
                msgResultado = jpaRcd.getMsgString();
            }
        } catch (Exception ex) {
            msgResultado = "grabarRCD - Error al grabar el registro civil: " + ex.getMessage();

            Logger.getLogger(RegistroCivilDefuncion.class.getName()).log(Level.SEVERE, msgResultado, ex);

            error = true;
        }
        LOG.log(Level.INFO, "ExpedirRCD - {0} - RegistroCivilDefuncion - Grabaci\u00f3n - Finaliza.", sgrUsuario.getLogin());
        // Inscrito
        if (rcd.getClaseDocIdentidadFallecido() != null
                && rcd.getClaseDocIdentidadFallecido().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            rcd.setNumDocIdentidadFallecido(new BigInteger(rcd.getNumDocIdentidadFallecido()).toString());
        }
        // Denunciante
        if (rcd.getClaseDocIdentidadDenunciante() != null
                && rcd.getClaseDocIdentidadDenunciante().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            rcd.setNumDocIdentidadDenunciante(new BigInteger(rcd.getNumDocIdentidadDenunciante()).toString());
        }
        // Testigos
        if (rcd.getClaseDocIdentidadTestigo1() != null
                && rcd.getClaseDocIdentidadTestigo1().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            rcd.setNumDocIdentidadTestigo1(new BigInteger(rcd.getNumDocIdentidadTestigo1()).toString());
        }
        if (rcd.getClaseDocIdentidadTestigo2() != null
                && rcd.getClaseDocIdentidadTestigo2().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
            rcd.setNumDocIdentidadTestigo2(new BigInteger(rcd.getNumDocIdentidadTestigo2()).toString());
        }

        return !error ? rcd : null;
    }

    /**
     * <p>Busca un registro en la tabla RCD con el serial indicado.</p>
     *
     * @param serial serial del registro civil de defunción registrado.
     */
    public Rcd rsRcd(String serial) {
        Rcd rcd;

        RcdJpaController jpaRcd = new RcdJpaController();

        rcd = jpaRcd.buscarRcd(serial);

        return rcd;
    }

    /**
     * <p>
     * Realiza el proceso de validación inicial sobre la expedición de un
     * registro civil de defunción.</p>
     *
     * @param rcd objeto con la información base para realizar la validación.
     *
     * @param item identificador del formulario en el menú.
     *
     * @param sesion objeto con la sesión del usuario.
     *
     * @param reconfirmar indica si se realiza la validación con nafs.
     *
     * @return true si se puede proceder a realizar la expedición del rcd o
     * false en caso contrario.
     */
    public Rcd validarImplicadosRCD(Rcd rcd, int item, HttpSession sesion, Boolean reconfirmar) {
        try {
            ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesDefuncion", this.locale);
            MessageFormat formatter = new MessageFormat("");
            formatter.setLocale(this.locale);
            FormularioValidaciones validacion = null;

            NumDocValidations n = new NumDocValidations(this.locale);

            JpaGenericController<FormularioValidaciones> daoValidaciones
                    = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);

            boolean existeDoc;
            boolean tieneEstado;
            boolean claseDocInscrito = false;
            boolean claseDocDenunciante = false;

            //Inscrito
            if (rcd.getClaseDocIdentidadFallecido() != null
                    && rcd.getClaseDocIdentidadFallecido().getClaseDoc() != null && !rcd.getClaseDocIdentidadFallecido().getClaseDoc().isEmpty()
                    && rcd.getNumDocIdentidadFallecido() != null && !rcd.getNumDocIdentidadFallecido().isEmpty()) {

                if (!n.validarNumDocClaseTipoDato(rcd.getClaseDocIdentidadFallecido().getClaseDoc().trim(), rcd.getNumDocIdentidadFallecido())) {
                    this.msgResultado = mensajesError.getString("label.inscrito") + ": " + n.getMsgResultado();
                    return null;
                } else if (!n.validarNumDocClase(rcd.getClaseDocIdentidadFallecido().getClaseDoc().trim(), rcd.getNumDocIdentidadFallecido())) {
                    this.msgResultado = mensajesError.getString("label.inscrito") + ": " + n.getMsgResultado();
                    return null;
                }

                String idDoc = n.completarNumDoc(rcd.getClaseDocIdentidadFallecido().getClaseDoc().trim(), rcd.getNumDocIdentidadFallecido());

                claseDocInscrito = true;

                SircRCD sircRCD = buscarDocumentoSircRCD(rcd.getClaseDocIdentidadFallecido().getClaseDoc(),
                        idDoc, Arrays.asList(SIRC_ESTADO_VALIDO, SIRC_ESTADO_REEMPLAZADO_VALIDO));

                if (sircRCD != null) {
                    String numDoc = idDoc;

                    if (rcd.getClaseDocIdentidadFallecido().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                        numDoc = new BigInteger(numDoc).toString();
                    }

                    JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                    ClaseDoc claseDoc = daoClase.find(rcd.getClaseDocIdentidadFallecido().getClaseDoc());

                    JpaGenericController<Oficina> daoOficina = new JpaGenericController<Oficina>(Oficina.class);
                    Oficina oficina = sircRCD.getCodOficina() != null ? daoOficina.find(sircRCD.getCodOficina()) : null;

                    formatter.applyPattern(mensajesError.getString("exprcd.val.error.existercd"));

                    Object[] argumentosMensaje = {
                        claseDoc.getDescripcion().trim(),
                        numDoc,
                        sircRCD.getNombre1Fallecido() + (sircRCD.getNombre2Fallecido() != null ? " " + sircRCD.getNombre2Fallecido() : ""),
                        sircRCD.getApellido1Fallecido() + (sircRCD.getApellido2Fallecido() != null ? " " + sircRCD.getApellido2Fallecido() : ""),
                        sircRCD.getSerial(),
                        sircRCD.getFechaInscripcion() != null
                        ? DateOperations.getFechaFormateada(sircRCD.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                        oficina != null ? oficina.getDescripcion() : sircRCD.getCodOficina()
                    };

                    msgResultado = formatter.format(argumentosMensaje);
                    return null;
                } else {
                    validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                            new String[]{"idItem", "dato", "campo"},
                            item, "ESTADO", "RCD");

                    Rcd registro = this.buscarDocumentoRCD(rcd.getClaseDocIdentidadFallecido().getClaseDoc(),
                            idDoc, Arrays.asList(validacion.getContenido().split(",")));

                    if (registro != null) {
                        String numDoc = idDoc;

                        if (rcd.getClaseDocIdentidadFallecido().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                            numDoc = new BigInteger(numDoc).toString();
                        }

                        JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                        ClaseDoc claseDoc = daoClase.find(rcd.getClaseDocIdentidadFallecido().getClaseDoc());

                        formatter.applyPattern(mensajesError.getString("exprcd.val.error.existercd"));

                        Object[] argumentosMensaje = {
                            claseDoc.getDescripcion().trim(),
                            numDoc,
                            (registro.getNombre1Fallecido() != null ? registro.getNombre1Fallecido() : "")
                            + (registro.getNombre2Fallecido() != null ? " " + registro.getNombre2Fallecido() : ""),
                            (registro.getApellido1Fallecido() != null ? registro.getApellido1Fallecido() : "")
                            + (registro.getApellido2Fallecido() != null ? " " + registro.getApellido2Fallecido() : ""),
                            registro.getSerial() != null ? registro.getSerial() : "",
                            registro.getFechaInscripcion() != null
                            ? DateOperations.getFechaFormateada(registro.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                            registro.getCodOficinaRCD() != null ? registro.getCodOficinaRCD().getDescripcion() : ""
                        };

                        msgResultado = formatter.format(argumentosMensaje);
                        return null;
                    } else {
                        if (!n.validarNumDocClase(rcd.getClaseDocIdentidadFallecido().getClaseDoc().trim(), rcd.getNumDocIdentidadFallecido())) {
                            return null;
                        }

                        validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                                new String[]{"idItem", "campo", "dato"},
                                item, "verificarClaseDoc", rcd.getClaseDocIdentidadFallecido().getClaseDoc());

                        if (validacion != null) {
                            try {
                                existeDoc = false;
                                tieneEstado = true;
                                String estadoActual = "";

                                String metodo = validacion.getMetodo();
                                Class[] types = new Class[]{String.class};
                                Method method = null;
                                Object objResultado = null;

                                if (metodo != null) {
                                    if (metodo.contains(",")) {
                                        String[] metodos = metodo.split(",");

                                        for (String str : metodos) {
                                            method = this.getClass().getMethod(str, types);
                                            objResultado = method.invoke(this, rcd.getNumDocIdentidadFallecido());

                                            if (objResultado != null) {
                                                if (objResultado instanceof SircRCNNuip && ((SircRCNNuip) objResultado).getSerial() != null) {
                                                    break;
                                                } else if (objResultado instanceof SircRCNNip && ((SircRCNNip) objResultado).getSerial() != null) {
                                                    break;
                                                }
                                            }
                                        }
                                    } else {
                                        method = this.getClass().getMethod(metodo, types);
                                        objResultado = method.invoke(this, rcd.getNumDocIdentidadFallecido());
                                    }
                                }

                                if (objResultado != null) {
                                    if (objResultado instanceof Ani) {
                                        Ani ani = (Ani) objResultado;

                                        if (ani.getANINuip() != null) {
                                            existeDoc = true;
                                            tieneEstado = false;

                                            String[] listaEstados = validacion.getContenido().split(",");

                                            for (String str : listaEstados) {
                                                if (str.trim().equals(ani.getVIGId().toString())) {
                                                    tieneEstado = true;
                                                }
                                            }

                                            if (tieneEstado) {
                                                rcd.setNumDocIdentidadFallecido(String.valueOf(ani.getANINuip()));
                                                rcd.setNombre1Fallecido(ani.getANINombre1());
                                                rcd.setNombre2Fallecido(ani.getANINombre2());
                                                rcd.setApellido1Fallecido(ani.getANIApellido1());
                                                rcd.setApellido2Fallecido(ani.getANIApellido2());
                                                rcd.setParticulaFallecido(ani.getPARId() != null ? ani.getPARId().toString() : "");
                                                rcd.setSexo(ani.getANISexo() != null && !ani.getANISexo().isEmpty() ? new Sexo(ani.getANISexo()) : null);
                                            } else {
                                                estadoActual = ani.getVIGId().toString();
                                            }
                                        }
                                    } else if (objResultado instanceof SircTI) {
                                        SircTI sircTI = (SircTI) objResultado;

                                        if (sircTI.getNumDocIdentidad() != null) {
                                            existeDoc = true;
                                            rcd.setNombre1Fallecido(sircTI.getNombre1());
                                            rcd.setNombre2Fallecido(sircTI.getNombre2());
                                            rcd.setApellido1Fallecido(sircTI.getApellido1());
                                            rcd.setApellido2Fallecido(sircTI.getApellido2());
                                            rcd.setSexo(sircTI.getSexo() != null && !sircTI.getSexo().isEmpty()
                                                    ? new Sexo(sircTI.getSexo()) : null);
                                        }
                                    } else if (objResultado instanceof SircRCNNuip && ((SircRCNNuip) objResultado).getSerial() != null) {
                                        existeDoc = true;
                                        SircRCNNuip sircRCNNuip = (SircRCNNuip) objResultado;
                                        rcd.setNombre1Fallecido(sircRCNNuip.getNombre1());
                                        rcd.setNombre2Fallecido(sircRCNNuip.getNombre2());
                                        rcd.setApellido1Fallecido(sircRCNNuip.getApellido1());
                                        rcd.setApellido2Fallecido(sircRCNNuip.getApellido2());
                                        rcd.setSexo(sircRCNNuip.getSexo() != null && !sircRCNNuip.getSexo().isEmpty()
                                                ? new Sexo(sircRCNNuip.getSexo()) : null);
                                    } else if (objResultado instanceof SircRCNNip && ((SircRCNNip) objResultado).getSerial() != null) {
                                        existeDoc = true;
                                        SircRCNNip sircRCNNip = (SircRCNNip) objResultado;
                                        rcd.setNombre1Fallecido(sircRCNNip.getNombre1());
                                        rcd.setNombre2Fallecido(sircRCNNip.getNombre2());
                                        rcd.setApellido1Fallecido(sircRCNNip.getApellido1());
                                        rcd.setApellido2Fallecido(sircRCNNip.getApellido2());
                                        rcd.setSexo(sircRCNNip.getSexo() != null && !sircRCNNip.getSexo().isEmpty()
                                                ? new Sexo(sircRCNNip.getSexo()) : null);
                                    }
                                }

                                if (existeDoc && !tieneEstado) {
                                    JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                    ClaseDoc claseDoc = daoClase.find(rcd.getClaseDocIdentidadFallecido().getClaseDoc());

                                    formatter.applyPattern(mensajesError.getString("exprcd.val.error.inscritoestado"));
                                    
                                    JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                    Vigencia vigencia = jpaVigencia.find(Integer.parseInt(estadoActual));
                                    
                                    Object[] argumentosMensaje = {
                                        claseDoc.getDescripcion().trim(),
                                        rcd.getNumDocIdentidadFallecido().trim(),
                                        vigencia.getVIGDescr(),
                                        " uno valido para el proceso",};

                                    msgResultado = formatter.format(argumentosMensaje);
                                    return null;
                                } else if (!existeDoc) {
                                    JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                    ClaseDoc claseDoc = daoClase.find(rcd.getClaseDocIdentidadFallecido().getClaseDoc());

                                    formatter.applyPattern(mensajesError.getString("exprcd.val.error.noexisteinscrito"));

                                    Object[] argumentosMensaje = {
                                        claseDoc.getDescripcion().trim(),
                                        rcd.getNumDocIdentidadFallecido().trim()
                                    };

                                    msgResultado = formatter.format(argumentosMensaje);
                                    return null;
                                }
                            } catch (Exception ex) {
                                Logger.getLogger(RegistroCivilDefuncion.class.getName()).log(Level.SEVERE, "validarImplicadosRCD", ex);
                                return null;
                            }
                        }
                    }
                }
            } else {

                List<String> estados = Arrays.asList(SIRC_ESTADO_VALIDO, SIRC_ESTADO_REEMPLAZADO_VALIDO);
                SircRCD sircRCD = this.buscarNAFSSircRCD(rcd, estados);

                if (sircRCD != null
                        && (reconfirmar == null || (reconfirmar != null && reconfirmar.booleanValue()))) {
                    sesion.setAttribute("reconfirmar", "false");

                    String numDoc = n.restaurarNumDoc(sircRCD.getClaseDocIdentidadFallecido(), sircRCD.getNumDocIdentidadFallecido());

                    JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                    ClaseDoc claseDoc = daoClase.find(sircRCD.getClaseDocIdentidadFallecido());

                    JpaGenericController<Oficina> daoOficina = new JpaGenericController<Oficina>(Oficina.class);
                    Oficina oficina = sircRCD.getCodOficina() != null ? daoOficina.find(sircRCD.getCodOficina()) : null;

                    formatter.applyPattern(mensajesError.getString("exprcd.val.error.existercd"));

                    Object[] argumentosMensaje = {
                        claseDoc.getDescripcion().trim(),
                        numDoc != null ? numDoc : "",
                        sircRCD.getNombre1Fallecido() + (sircRCD.getNombre2Fallecido() != null ? " " + sircRCD.getNombre2Fallecido() : ""),
                        sircRCD.getApellido1Fallecido() + (sircRCD.getApellido2Fallecido() != null ? " " + sircRCD.getApellido2Fallecido() : ""),
                        sircRCD.getSerial(),
                        sircRCD.getFechaInscripcion() != null
                        ? DateOperations.getFechaFormateada(sircRCD.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                        oficina != null ? oficina.getDescripcion() : sircRCD.getCodOficina()
                    };

                    msgResultado = formatter.format(argumentosMensaje);
                    return null;
                } else {
                    validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                            new String[]{"idItem", "campo", "dato"},
                            item, "rcd", "NAFS");

                    Rcd reg = this.buscarNAFSRCD(rcd, validacion.getContenido());

                    if (reg != null
                            && (reconfirmar == null || (reconfirmar != null && reconfirmar.booleanValue()))) {
                        String numDoc = n.restaurarNumDoc(reg.getClaseDocIdentidadFallecido() != null ? reg.getClaseDocIdentidadFallecido().getClaseDoc() : null,
                                reg.getNumDocIdentidadFallecido());

                        if (rcd.getClaseDocIdentidadFallecido().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                            numDoc = new BigInteger(numDoc).toString();
                        }

                        sesion.setAttribute("reconfirmar", "false");

                        Particula part = null;

                        if (rcd.getParticulaFallecido() != null
                                && !rcd.getParticulaFallecido().isEmpty()
                                && rcd.getParticulaFallecido().matches("\\d+")) {
                            ParticulaDAO daoPart = new ParticulaDAO();
                            part = daoPart.buscarParticula(Integer.parseInt(rcd.getParticulaFallecido()));
                        }

                        formatter.applyPattern(mensajesError.getString("exprcd.val.error.existercd"));

                        Object[] argumentosMensaje = {
                            reg.getClaseDocIdentidadFallecido() != null ? reg.getClaseDocIdentidadFallecido().getDescripcion().trim() : "",
                            numDoc != null ? numDoc.trim() : "",
                            (reg.getNombre1Fallecido() != null ? reg.getNombre1Fallecido().trim() : "")
                            + (reg.getNombre2Fallecido() != null ? " " + reg.getNombre2Fallecido() : ""),
                            (reg.getApellido1Fallecido() != null ? reg.getApellido1Fallecido().trim() : "")
                            + (reg.getApellido2Fallecido() != null
                            ? " " + (part != null ? part.getPARDescr() + " " : "")
                            + reg.getApellido2Fallecido() : ""),
                            reg.getSerial() != null ? reg.getSerial() : "",
                            reg.getFechaInscripcion() != null ? DateOperations.getFechaFormateada(reg.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                            reg.getCodOficinaRCD() != null ? reg.getCodOficinaRCD().getDescripcion() : ""
                        };

                        msgResultado = formatter.format(argumentosMensaje);

                        return null;
                    }
                }
            }

            //Denunciante
            if (rcd.getClaseDocIdentidadDenunciante() != null && rcd.getClaseDocIdentidadDenunciante().getClaseDoc() != null
                    && !rcd.getClaseDocIdentidadDenunciante().getClaseDoc().isEmpty()) {
                if (!n.validarNumDocClase(rcd.getClaseDocIdentidadDenunciante().getClaseDoc().trim(), rcd.getNumDocIdentidadDenunciante())) {
                    return null;
                }

                claseDocDenunciante = true;
                validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                        new String[]{"idItem", "campo", "dato"},
                        item, "verificarClaseDocO", rcd.getClaseDocIdentidadDenunciante().getClaseDoc());

                if (validacion != null) {
                    try {
                        String estadoActual = "";
                        existeDoc = false;
                        tieneEstado = false;
                        String metodo = validacion.getMetodo();
                        Class[] types = new Class[]{String.class};
                        Method method = this.getClass().getMethod(metodo, types);

                        Object object = method.invoke(this, rcd.getNumDocIdentidadDenunciante());

                        if (object != null && object instanceof Ani) {
                            Ani ani = (Ani) object;

                            if (ani.getANINuip() != null) {
                                existeDoc = true;
                                estadoActual = ani.getVIGId().toString();
                                String[] listaEstados = validacion.getContenido().split(",");

                                for (String str : listaEstados) {
                                    if (str.trim().equals(ani.getVIGId().toString())) {
                                        tieneEstado = true;
                                    }
                                }

                                if (tieneEstado) {
                                    rcd.setNumDocIdentidadDenunciante(String.valueOf(ani.getANINuip()));
                                    rcd.setNombre1Denunciante(ani.getANINombre1());
                                    rcd.setNombre2Denunciante(ani.getANINombre2());
                                    rcd.setApellido1Denunciante(ani.getANIApellido1());
                                    rcd.setApellido2Denunciante(ani.getANIApellido2());
                                    rcd.setParticulaDenunciante(ani.getPARId() != null ? ani.getPARId().toString() : "");
                                } else {
                                    JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                    ClaseDoc claseDoc = daoClase.find(rcd.getClaseDocIdentidadDenunciante().getClaseDoc());

                                    formatter.applyPattern(mensajesError.getString("exprcd.val.error.denuncianteestado"));
                                    JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                    Vigencia vigencia = jpaVigencia.find(ani.getVIGId());
                                    
                                    Object[] argumentosMensaje = {
                                        claseDoc.getDescripcion().trim(),
                                        rcd.getNumDocIdentidadDenunciante().trim(),
                                        vigencia.getVIGDescr(),
                                        " uno valido para el proceso",};

                                    msgResultado = formatter.format(argumentosMensaje);
                                    return null;
                                }
                            }

                            if (!existeDoc) {
                                JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                ClaseDoc claseDoc = daoClase.find(rcd.getClaseDocIdentidadDenunciante().getClaseDoc());

                                formatter.applyPattern(mensajesError.getString("exprcd.val.error.noexistedenunciante"));

                                Object[] argumentosMensaje = {
                                    claseDoc.getDescripcion().trim(),
                                    rcd.getNumDocIdentidadDenunciante().trim()
                                };

                                msgResultado = formatter.format(argumentosMensaje);
                                return null;
                            }
                        }
                    } catch (Exception ex) {
                        Logger.getLogger(RegistroCivilDefuncion.class.getName()).log(Level.SEVERE, "validarImplicadosRCD", ex);
                        return null;
                    }
                }
            }

            // Se verifican los documentos del denunciante y del inscrito.
            if (claseDocDenunciante && claseDocInscrito) {
                if (rcd.getClaseDocIdentidadFallecido().getClaseDoc().equals(rcd.getClaseDocIdentidadDenunciante().getClaseDoc())
                        && rcd.getNumDocIdentidadFallecido().equals(rcd.getNumDocIdentidadDenunciante())) {
                    msgResultado = mensajesError.getString("exprcd.val.error.inscdenunciante");
                    return null;
                }
            }

            documentoTestigos = Boolean.FALSE;

            //Testigos
            if (rcd.getNumDocIdentidadTestigo1() != null && !rcd.getNumDocIdentidadTestigo1().isEmpty()
                    && rcd.getNumDocIdentidadTestigo2() != null && !rcd.getNumDocIdentidadTestigo2().isEmpty()) {
                boolean existe = false;
                tieneEstado = true;

                //testigo 1
                if (!n.validarNumDocClase(rcd.getClaseDocIdentidadTestigo1().getClaseDoc().trim(), rcd.getNumDocIdentidadTestigo1())) {
                    return null;
                }

                validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                        new String[]{"idItem", "campo", "dato"},
                        item, "verificarClaseDocO", rcd.getClaseDocIdentidadTestigo1().getClaseDoc());

                if (validacion != null) {
                    try {
                        String metodo = validacion.getMetodo();
                        Class[] types = new Class[]{String.class};
                        Method method = this.getClass().getMethod(metodo, types);

                        Object object = method.invoke(this, rcd.getNumDocIdentidadTestigo1());
                        existe = false;

                        if (object != null && object instanceof Ani) {
                            tieneEstado = false;
                            Ani ani = (Ani) object;

                            if (ani.getANINuip() != null) {
                                existe = true;
                                String[] listaEstados = validacion.getContenido().split(",");

                                for (String str : listaEstados) {
                                    if (str.trim().equals(ani.getVIGId().toString())) {
                                        tieneEstado = true;
                                    }
                                }

                                if (tieneEstado) {
                                    rcd.setNumDocIdentidadTestigo1(String.valueOf(ani.getANINuip()));
                                    rcd.setNombre1Testigo1(ani.getANINombre1());
                                    rcd.setNombre2Testigo1(ani.getANINombre2());
                                    rcd.setApellido1Testigo1(ani.getANIApellido1());
                                    rcd.setApellido2Testigo1(ani.getANIApellido2());
                                    rcd.setParticulaTestigo1(ani.getPARId() != null ? ani.getPARId().toString() : "");
                                } else {
                                    JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                    ClaseDoc claseDoc = daoClase.find(rcd.getClaseDocIdentidadTestigo1().getClaseDoc());

                                    formatter.applyPattern(mensajesError.getString("exprcd.val.error.testigoestado"));
                                    
                                    JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                    Vigencia vigencia = jpaVigencia.find(ani.getVIGId());
                                    
                                    Object[] argumentosMensaje = {
                                        1,
                                        claseDoc.getDescripcion().trim(),
                                        rcd.getNumDocIdentidadTestigo1().trim(),
                                        vigencia.getVIGDescr(),
                                        " uno valido para el proceso",};

                                    msgResultado = formatter.format(argumentosMensaje);
                                    return null;
                                }
                            }

                            if (ani.getANINuip() == null || !existe) {
                                JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                ClaseDoc claseDoc = daoClase.find(rcd.getClaseDocIdentidadTestigo1().getClaseDoc());

                                formatter.applyPattern(mensajesError.getString("exprcd.val.error.noexistetestigo"));

                                Object[] argumentosMensaje = {"1",
                                    claseDoc.getDescripcion().trim(),
                                    rcd.getNumDocIdentidadTestigo1().trim()
                                };

                                msgResultado = formatter.format(argumentosMensaje);
                                return null;
                            }
                        }
                    } catch (Exception ex) {
                        Logger.getLogger(RegistroCivilDefuncion.class.getName()).log(Level.SEVERE, "validarImplicadosRCD", ex);
                        return null;
                    }
                }

                //testigo 2
                if (!n.validarNumDocClase(rcd.getClaseDocIdentidadTestigo2().getClaseDoc().trim(), rcd.getNumDocIdentidadTestigo2())) {
                    return null;
                }

                validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                        new String[]{"idItem", "campo", "dato"},
                        item, "verificarClaseDocO", rcd.getClaseDocIdentidadTestigo2().getClaseDoc());

                if (validacion != null) {
                    try {
                        String metodo = validacion.getMetodo();
                        Class[] types = new Class[]{String.class};
                        Method method = this.getClass().getMethod(metodo, types);

                        Object object = method.invoke(this, rcd.getNumDocIdentidadTestigo2());

                        existe = false;

                        if (object != null && object instanceof Ani) {
                            tieneEstado = false;
                            Ani ani = (Ani) object;

                            if (ani.getANINuip() != null) {
                                existe = true;
                                String[] listaEstados = validacion.getContenido().split(",");

                                for (String str : listaEstados) {
                                    if (str.trim().equals(ani.getVIGId().toString())) {
                                        tieneEstado = true;
                                    }
                                }
                                
                                JpaGenericController<Vigencia> jpaVigencia = new JpaGenericController<Vigencia>(Vigencia.class);
                                Vigencia vigencia = jpaVigencia.find(ani.getVIGId());

                                if (tieneEstado) {
                                    rcd.setNumDocIdentidadTestigo2(String.valueOf(ani.getANINuip()));
                                    rcd.setNombre1Testigo2(ani.getANINombre1());
                                    rcd.setNombre2Testigo2(ani.getANINombre2());
                                    rcd.setApellido1Testigo2(ani.getANIApellido1());
                                    rcd.setApellido2Testigo2(ani.getANIApellido2());
                                    rcd.setParticulaTestigo2(ani.getPARId() != null ? ani.getPARId().toString() : "");
                                } else {
                                    JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                    ClaseDoc claseDoc = daoClase.find(rcd.getClaseDocIdentidadTestigo2().getClaseDoc());

                                    formatter.applyPattern(mensajesError.getString("exprcd.val.error.testigoestado"));

                                    Object[] argumentosMensaje = {
                                        2,
                                        claseDoc.getDescripcion().trim(),
                                        rcd.getNumDocIdentidadTestigo2().trim(),
                                        vigencia.getVIGDescr(),
                                        "uno valido para el proceso",};

                                    msgResultado = formatter.format(argumentosMensaje);
                                    return null;
                                }

                            }

                            if (ani.getANINuip() == null || !existe) {
                                JpaGenericController<ClaseDoc> daoClase = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                                ClaseDoc claseDoc = daoClase.find(rcd.getClaseDocIdentidadTestigo2().getClaseDoc());

                                formatter.applyPattern(mensajesError.getString("exprcd.val.error.noexistetestigo"));

                                Object[] argumentosMensaje = {"2",
                                    claseDoc.getDescripcion().trim(),
                                    rcd.getNumDocIdentidadTestigo2().trim()
                                };

                                msgResultado = formatter.format(argumentosMensaje);
                                return null;
                            }
                        }
                    } catch (Exception ex) {
                        Logger.getLogger(RegistroCivilDefuncion.class.getName()).log(Level.SEVERE, "validarImplicadosRCD", ex);
                        return null;
                    }
                }
                documentoTestigos = Boolean.TRUE;
            }

            JpaGenericController<TipoAntecedenteRCx> dao
                    = new JpaGenericController<TipoAntecedenteRCx>(TipoAntecedenteRCx.class);

            String[] params = new String[]{"tipoRC", "tipoEventoRCx", "aplica"};

            List<TipoAntecedenteRCx> docs = dao.findQuery("TipoAntecedenteRCx.findByEvento", params,
                    PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"),
                    new TipoEventoRCx(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION")),
                    Boolean.TRUE);

            if (docs != null && !docs.isEmpty()) {
                docAntecedentes = new ArrayList<TipoDocAntecedente>();

                for (TipoAntecedenteRCx d : docs) {
                    docAntecedentes.add(d.getTipoDocumentoAntecedente());
                }
            } else {
                docAntecedentes = null;
            }

        } catch (Exception e) {
            rcd = null;
            Logger.getLogger(RegistroCivilDefuncion.class.getName()).log(Level.SEVERE, "validarImplicadosRCD", e);
        }

        if (rcd != null) {
            sesion.removeAttribute("reconfirmar");
        }

        return rcd;
    }

    /**
     * <p>
     * Busca si existe un registro en ani con el nuip en la tabla ANI.
     * </p>
     *
     * @param nuip número de identificación de un ciudadano.
     * @return objeto de la clase {@link co.gov.rnec.srcw.model.Ani Ani} con la
     * información del registro encontrado, si no encuentra datos en la tabla
     * retorna un objeto con aninuip null.
     */
    public Ani buscarDocumentoAni(String nuip) {
        JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class);
        Ani ani = daoAni.find(Long.parseLong(nuip));

        if (ani != null) {
            return ani;
        }

        return new Ani(null);
    }

    /**
     * <p>
     * Busca si existe un registro en ani con el nuip en la tabla sircTI.
     * </p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircTI</li>
     * </ul>
     * <p>José Polo - 2017-11-07.</p>
     *
     * @param ti número de la tarjeta de identidad de un ciudadano.
     * @return objeto de la clase {@link co.gov.rnec.srcw.model.Ani Ani} con la
     * información del registro encontrado, si no encuentra datos en la tabla
     * retorna null.
     */
    public SircTI buscarDocumentoSircTI(String ti) {
        SircTI sircTI = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircTI> dao = new SircGenericController<SircTI>(SircTI.class, this.oficina, this.usuario);
            sircTI = dao.find("SircTI.findByNumDocIdentidad",
                    new String[]{"numDocIdentidad"}, ti);
        } else {
            try {
                List<SircTI> sircTIList = ConsultarWebServiceTI.buscarNumDocTI(ti);
                if (sircTIList != null && !sircTIList.isEmpty()) {
                    if (sircTIList.size() > 1) {
                        Object[] messageArguments = {"RegistroCivilDefuncion.buscarDocumentoSircTI", ti};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircTI = sircTIList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        if (sircTI != null) {
            return sircTI;
        }
        return new SircTI(null);
    }

    /**
     * <p>
     * Busca si existe un registro en ani con el nuip en la tabla sircRCNNuip.
     * </p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCN</li>
     * </ul>
     * <p>José Polo - 2017-09-21.</p>
     *
     * @param nuip número de registro civil de nacimiento de un ciudadano.
     * @return objeto de la clase
     * {@link co.gov.rnec.srcw.model.SircRCNNuip SircRCNNuip} con la información
     * del registro encontrado, si no encuentra datos en la tabla retorna null.
     */
    public SircRCNNuip buscarDocumentoSircRCNNuip(String nuip) {
        SircRCNNuip sircRCNNuip = null;

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNuip> dao = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficina, this.usuario);

            if (nuip != null && nuip.matches("\\d+")) {
                sircRCNNuip = dao.find("SircRCNNuip.findByNUIPNumerico",
                        new String[]{"nUIPNumerico"}, nuip);

                if (sircRCNNuip == null) {
                    sircRCNNuip = dao.find("SircRCNNuip.findByNUIPAlfanumerico",
                            new String[]{"nUIPAlfanumerico"}, nuip);
                }
            } else {
                sircRCNNuip = dao.find("SircRCNNuip.findByNUIPAlfanumerico",
                        new String[]{"nUIPAlfanumerico"}, nuip);
            }

        } else {
            try {
                List<SircRCNNuip> sircRCNNuipList = ConsultarWebServiceRCN.buscarNuipSircRCN(nuip);
                if (sircRCNNuipList != null && !sircRCNNuipList.isEmpty()) {
                    if (sircRCNNuipList.size() > 1) {
                        Object[] messageArguments = {"RegistroCivilDefuncion.buscarDocumentoSircRCNNuip", nuip};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRCNNuip = sircRCNNuipList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }

        if (sircRCNNuip == null) {
            sircRCNNuip = new SircRCNNuip();
            sircRCNNuip.setClaseDoc(null);
            sircRCNNuip.setNUIPNumerico(null);
            sircRCNNuip.setNUIPAlfanumerico(null);
        }
        return sircRCNNuip;
    }

    /**
     * <p>
     * Busca si existe un registro en ani con el nip en la tabla sircRCNNip.
     * </p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * <p>José Polo - 2017-11-08.</p>
     * 
     * @param rcn número de registro civil de nacimiento de un ciudadano.
     * @return objeto de la clase
     * {@link co.gov.rnec.srcw.model.SircRCNNip SircRCNNip} con la información
     * del registro encontrado, si no encuentra datos en la tabla retorna null.
     */
    public SircRCNNip buscarDocumentoSircRCNNip(String rcn) {
        SircRCNNip sircRCNNip = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNip> dao = new SircGenericController<SircRCNNip>(SircRCNNip.class, this.oficina, this.usuario);
            sircRCNNip = dao.find("SircRCNNip.findByNip", new String[]{"nip"}, rcn);
        } else {
            try {
                List<SircRCNNip> sircRCNNipList = ConsultarWebServiceRCNNIP.buscarNipSircRCNNip(rcn);
                if (sircRCNNipList != null && !sircRCNNipList.isEmpty()) {
                    if (sircRCNNipList.size() > 1) {
                        Object[] messageArguments = {"RegistroCivilDefuncion.buscarDocumentoSircRCNNip", rcn};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRCNNip = sircRCNNipList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        if (sircRCNNip == null) {
            sircRCNNip = new SircRCNNip();
            sircRCNNip.setClaseDoc(null);
            sircRCNNip.setNumDoc(null);
        }

        return sircRCNNip;
    }

    /**
     * <p>
     * Busca un registro en la tabla sircRCD con los nombres de un ciudadano y
     * el estado indicado.</p>
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCD</li>
     * </ul>
     * <p>José Polo - 2017-09-29.</p>
     *
     * @param rcd objeto {@link co.gov.rnec.srcw.model.Rcd Rcd} con los datos de
     * búsqueda.
     * @param estados estados a usar como filtro de búsqueda.
     * @return el registro encontrado.
     */
    public SircRCD buscarNAFSSircRCD(Rcd rcd, List<String> estados) {

        SircRCD sircRCD = null;

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCD> dao = new SircGenericController<SircRCD>(SircRCD.class, this.oficina, this.usuario);
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("apellido1Fallecido", rcd.getApellido1Fallecido());
            map.put("apellido2Fallecido", rcd.getApellido2Fallecido());
            map.put("nombre1Fallecido", rcd.getNombre1Fallecido());
            map.put("nombre2Fallecido", rcd.getNombre2Fallecido());
            map.put("sexo", rcd.getSexo().getCodSexo());
            map.put("fechaDefuncion", rcd.getFechaDefuncion());

            try {
                sircRCD = dao.find("SircRCD.findByNAFS", map);

                if (sircRCD == null
                        && (rcd.getApellido2Fallecido().isEmpty() || rcd.getNombre2Fallecido().isEmpty())) {
                    String query;

                    if (rcd.getApellido2Fallecido().isEmpty() && rcd.getNombre2Fallecido().isEmpty()) {
                        //Segundo nombre y segundo apellido vacios
                        query = "SircRCD.findByNAFSA2N2Nulo";
                        map.remove("nombre2Fallecido");
                        map.remove("apellido2Fallecido");
                    } else if (!rcd.getNombre2Fallecido().isEmpty()) {
                        //Segundo apellido vacio
                        query = "SircRCD.findByNAFSA2Nulo";
                        map.remove("apellido2Fallecido");
                    } else {
                        //Segundo nombre vacio
                        query = "SircRCD.findByNAFSN2Nulo";
                        map.remove("nombre2Fallecido");
                    }

                    sircRCD = dao.find(query, map);
                }

                if (sircRCD != null && !estados.contains(sircRCD.getEstado())) {
                    sircRCD = null;
                }
            } catch (Exception e) {
                sircRCD = null;
            }
        } else {
            try {
                List<SircRCD> sircRCDList = ConsultarWebServiceRCD.buscarSircRCDNAF(rcd.getApellido1Fallecido(), rcd.getApellido2Fallecido(),
                        rcd.getNombre1Fallecido(), rcd.getNombre2Fallecido(), rcd.getSexo().getCodSexo(), rcd.getFechaDefuncion(),
                        Adaptador.adaptaListaEstadosSrcw(estados));
                if (sircRCDList != null && !sircRCDList.isEmpty()) {
                    if (sircRCDList.size() > 1) {
                        Object[] messageArguments = {"RegistroCivilDefuncion.buscarNAFSSircRCD", rcd.getApellido1Fallecido() + " " + rcd.getApellido2Fallecido()
                            + " " + rcd.getNombre1Fallecido() + " " + rcd.getNombre2Fallecido() + " " + rcd.getFechaDefuncion()};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRCD = sircRCDList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        return sircRCD;
    }

    /**
     * <p>
     * Busca un registro en la tabla RCD con los nombres de un ciudadano y el
     * estado indicado.</p>
     *
     * <p>
     * Modificación: Se cambió la forma de consulta para que busque en todos los
     * registros encontrados los estados indicados.</p>
     * <p>
     * Leonardo Reyes - 2015-06-02.</p>
     *
     * @param rcd objeto {@link co.gov.rnec.srcw.model.Rcd Rcd} con los datos de
     * búsqueda.
     *
     * @param estados listado de estados validos para usar como filtro en la
     * consulta.
     *
     * @return el registro encontrado.
     */
    public Rcd buscarNAFSRCD(Rcd rcd, String estados) {
        Rcd registro = null;
        List<String> listaEstados = Arrays.asList(estados.toUpperCase().split(","));

        JpaGenericController<Rcd> dao = new JpaGenericController<Rcd>(Rcd.class);

        List<Rcd> registros = dao.findQuery("Rcd.findByNAFS",
                new String[]{"apellido1Fallecido", "particulaFallecido", "apellido2Fallecido", "nombre1Fallecido", "nombre2Fallecido", "codSexo", "fechaDefuncion"},
                rcd.getApellido1Fallecido(), rcd.getParticulaFallecido(), rcd.getApellido2Fallecido(),
                rcd.getNombre1Fallecido(), rcd.getNombre2Fallecido(),
                rcd.getSexo().getCodSexo(), rcd.getFechaDefuncion());

        if (registros != null && !registros.isEmpty()) {
            for (Rcd r : registros) {
                if (r.getEstadoProceso() != null && listaEstados.contains(r.getEstadoProceso().getCodEstados().trim().toUpperCase())) {
                    registro = r;
                    break;
                }
            }
        }

        return registro;
    }
        
    /**
     * <p>
     * Hu-78:
     * Metodo que consulta por NAF y valida un RCD para una posible doble inscripción.</p>
     * <p>
     * Autor: Cristhian Pinillos Torres - 17/11/2023</p>
     * 
     * @param rcd objeto {@link co.gov.rnec.srcw.model.Rcd Rcd} con los datos 
     * del registro a validar.
     * 
     * @param sesion objeto HttpSession.
     * 
     * @return True sí existe una doble inscripción.
     */
    public boolean validarDobleInscripcionNAFRcd(Rcd rcd, HttpSession sesion) {

        List<String> listaEstadosValidos = Arrays.asList(SIRC_ESTADO_VALIDO, SIRC_ESTADO_ANOMALO_VALIDO, SIRC_ESTADO_REEMPLAZADO_VALIDO, SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO);

        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesDefuncion", this.locale);
        MessageFormat formatter = new MessageFormat("");
        formatter.setLocale(this.locale);

        VrcdDao vrcdDao = new VrcdDao((Oficina) sesion.getAttribute("oficina"), (String) sesion.getAttribute("login"));

        /*INICIO HU-78 : Solución de error reportado en la  HU-74
        Se generan operadores ternarios para transformar los valores nulos en vacíos
        y así evitar inconvenientes con las validaciones.*/
        if (rcd.getApellido1Fallecido() == null) {
            rcd.setApellido1Fallecido("");
        }
        if (rcd.getApellido2Fallecido() == null) {
            rcd.setApellido2Fallecido("");
        }
        if (rcd.getNombre1Fallecido() == null) {
            rcd.setNombre1Fallecido("");
        }
        if (rcd.getNombre2Fallecido() == null) {
            rcd.setNombre2Fallecido("");
        }
        //FIN HU-78/:Solución de error reportado en la  HU-74
        
        //limpiar espacios antes de consultar el web service de SIRCNip  
        List<SircRCD> listaConsultaSirc = vrcdDao.buscarPorNAF(validarEspacios(rcd.getApellido1Fallecido()),
                validarEspacios(rcd.getApellido2Fallecido()), validarEspacios(rcd.getNombre1Fallecido()),
                validarEspacios(rcd.getNombre2Fallecido()), rcd.getFechaDefuncion(), rcd.getSexo().getCodSexo());

        boolean estadosInvalidos = false;

        if (listaConsultaSirc != null && !listaConsultaSirc.isEmpty()) {
            //Validar si el estado del registro es igual a los estados validos de SIRC 
            for (SircRCD r : listaConsultaSirc) {
                if (r.getEstado() != null && listaEstadosValidos.contains(r.getEstado())) {
                    formatter.applyPattern(mensajesError.getString("val.rcd.doblenafs"));

                    JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);

                    Sexo s = r.getSexo() != null ? daoSexo.find(r.getSexo()) : null;

                    IOficinaDao oficinaDAO = new OficinaDao();
                    Oficina o = oficinaDAO.obtenerOficinaporId(r.getCodOficina());

                    Object[] argumentosMensaje = {
                        r.getEstado() != null ? r.getEstado().trim() : "",
                        "SIRC",
                        (r.getNombre1Fallecido() != null ? r.getNombre1Fallecido().trim() : "")
                        + (r.getNombre2Fallecido() != null ? " " + r.getNombre2Fallecido() : ""),
                        (r.getApellido1Fallecido() != null ? r.getApellido1Fallecido().trim() : "")
                        + (r.getApellido2Fallecido() != null ? " " + r.getApellido2Fallecido() : ""),
                        (s != null ? s.getDescripcion().trim() : ""),
                        r.getFechaDefuncion() != null ? DateOperations.getFechaFormateada(r.getFechaDefuncion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                        (o != null ? o.getDescripcion() : "")
                    };

                    sesion.setAttribute("mensajeDobleInscripcion", formatter.format(argumentosMensaje));
                    return true;
                } else {
                    estadosInvalidos = true;
                }
            }
        }
        //Si no existen resultados en SIRC consulta en SrcWebo esxisten constados invalidos  
        if ((listaConsultaSirc == null || listaConsultaSirc.isEmpty()) || (estadosInvalidos == true)) {
            try {
                RcdDao rcdDao = new RcdDao();
                List<Rcd> listaConsultaSrweb = rcdDao.buscarPorNAFSrcweb(validarEspacios(rcd.getApellido1Fallecido()),
                        validarEspacios(rcd.getApellido2Fallecido()), validarEspacios(rcd.getNombre1Fallecido()),
                        validarEspacios(rcd.getNombre2Fallecido()), rcd.getFechaDefuncion(), rcd.getSexo());

                if (listaConsultaSrweb != null && !listaConsultaSrweb.isEmpty()) {
                    //Validar si el estado del registro es diferente a Interface IRG
                    for (Rcd r : listaConsultaSrweb) {
                        if ((!r.getEstadoProceso().getCodEstados().equals(ESTADO_INVALIDO)) && (!r.getEstadoProceso().getCodEstados().equals(ESTADO_OTORGADO))) {
                            formatter.applyPattern(mensajesError.getString("val.rcd.doblenafs"));
                            Object[] argumentosMensaje = {
                                r.getEstadoProceso() != null ? r.getEstadoProceso().getDescripcion().trim() : "",
                                "SrcWeb",
                                (r.getNombre1Fallecido() != null ? r.getNombre1Fallecido().trim() : "")
                                + (r.getNombre2Fallecido() != null ? " " + r.getNombre2Fallecido() : ""),
                                (r.getApellido1Fallecido() != null ? r.getApellido1Fallecido().trim() : "")
                                + (r.getApellido2Fallecido() != null ? " " + r.getApellido2Fallecido() : ""),
                                r.getSexo().getDescripcion().trim(),
                                r.getFechaDefuncion() != null ? DateOperations.getFechaFormateada(r.getFechaDefuncion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",
                                r.getCodOficinaRCD().getDescripcion()
                            };
                            sesion.setAttribute("mensajeDobleInscripcion", formatter.format(argumentosMensaje));
                            return true;
                        }
                    }
                } else {
                    estadosInvalidos = true;
                }
            } catch (Exception e) {
                sesion.setAttribute("mensajeDobleInscripcion", mensajesError.getString("msg.error.consulta"));
                LOG.log(Level.SEVERE, null, e);
            }
          
        }
        return false;
    }
    
    /**
     * <p>
     * Hu-78:
     * Metodo que limpia los espacios seguidos de un texto de tipo String. </p>
     * <p>
     * Autor: Cristhian Pinillos Torres - 17/11/2023</p>
     * 
     * @param cadena objeto String para ser validado.
     * 
     * @return cadenaValida objeto String sin espacios dobles.
     */
    public String validarEspacios(String cadena) {
        String cadenaValida = cadena.replaceAll("\\s{2,}"," ").trim();
        return cadenaValida;
    }
}
