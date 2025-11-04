/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.firmahuellaimplicados;

import co.gov.rnec.srcw.business.cucomunes.ImagenesBeanImplicados;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceTI;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.model.Ani;

import co.gov.rnec.srcw.model.Firmahuellaimplicados;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.ani.Usuario;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import java.math.BigInteger;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;

import javax.faces.bean.ViewScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import org.primefaces.context.RequestContext;
import co.gov.rnec.srcw.util.WebServiceInvocationException;

/**
 *
 * <p>Modificación:</p>
 * <ul>
 * <li>Se añade el método
 * {@link #obtenerRegistroTarjetaidentidad(java.lang.String) obtenerRegistroTarjetaidentidad}</li>
 * </ul>
 * <p>José Polo - 2017-11-07.</p>
 *
 *
 * @author CamiloR
 */
@ManagedBean
@ViewScoped
@Deprecated
public class FirmaHuellaImplicadosBean {

    private boolean banderaNumeroIdentificacion;
    private boolean banderaCargarDatos;
    private boolean banderaModificarDatos;
    private boolean banderaCrearFirmaHuella;

    private boolean disabledBtContinuarCrearFirmaImplicado;

    private String itNumeroIdentificacion;
    private String claseDocumento;
    private ANIGenericController<Usuario> facadeUsuario;
    private JpaGenericController<Ani> facadeAni;
    private SircGenericController<SircTI> facadeSircTic;
    private JpaGenericController<Firmahuellaimplicados> facadeFirmaHuellaImplicados;

    private Usuario usuarioLogueado;

//    private final int FUNCIONARIOS_CLINICAS_HOSPITALES = 170;
//    private final int FUNCIONARIOS_RCX = 161;
    private final String FUNCIONARIOS_CLINICAS_HOSPITALES = PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_CLINICAS_HOSPITALES");
    private final String FUNCIONARIOS_RCX = PropertyGetter.getConfigProperty("TIPO_GRUPO_FUNCIONARIOS_RCX");

    private final String CEDULA_DE_CIUDADANIA = PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA");
    private final String CEDULA_EXTRANJERA = PropertyGetter.getConfigProperty("CEDULA_EXTRANJERA");
    private final String DOCUMENTO_EXTRANJERO = PropertyGetter.getConfigProperty("DOCUMENTO_EXTRANJERO");
    private final String PASAPORTE = PropertyGetter.getConfigProperty("PASAPORTE");
    private final String TARJETA_DE_IDENTIDAD = PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD");

    private Firmahuellaimplicados firmaHuellaImplicados;

    private static final Logger LOG = Logger.getLogger(FirmaHuellaImplicadosBean.class.getName());

    @ManagedProperty(value = "#{imagenesBeanImplicados}")
    protected ImagenesBeanImplicados imagenesBeanImplicado;

    @PostConstruct
    public void inicializarBean() {
        banderaNumeroIdentificacion = true;
        itNumeroIdentificacion = new String();
        firmaHuellaImplicados = new Firmahuellaimplicados();
        claseDocumento = new String();
        //Inicializar los facades

        facadeUsuario = new ANIGenericController<Usuario>(Usuario.class);
        facadeAni = new JpaGenericController<Ani>(Ani.class);
        //facadeSircTic = new SircGenericController<SircTI>(SircTI.class, null, null);
        usuarioLogueado = facadeUsuario.find("Usuario.findUsuario", new String[]{"cLogin"}, this.getUserLogin());
        facadeFirmaHuellaImplicados = new JpaGenericController<Firmahuellaimplicados>(Firmahuellaimplicados.class);
        verificarCargoUsuarioLogeado();
    }

    // <editor-fold desc="Verificar Cargo Usuario Logueado" defaultstate="collapsed">
    public void verificarCargoUsuarioLogeado() {
        if (usuarioLogueado.getGrupo() != null) {
            String idGrupo = usuarioLogueado.getGrupo().getTipo() + "";
            if (idGrupo.equals(FUNCIONARIOS_CLINICAS_HOSPITALES)) {

            } else if (idGrupo.equals(FUNCIONARIOS_RCX)) {

            } else {
                lanzarMensajeAdvetencia("El usuario no tiene permisos");
            }
        } else {
            lanzarMensajeAdvetencia("El usuario no pertenece a ningun grupo");
        }
    }
    // </editor-fold>

    // <editor-fold desc="Verifica Clase Documento" defaultstate="collapsed">
    public void verificaClaseDocumentos() {
        System.out.println("---------------------------------------verificaClaseDocumentos-------------------------");
        if (claseDocumento != null) {
            System.out.println("claseDocumento " + claseDocumento);
            System.out.println("itNumeroIdentificacion " + itNumeroIdentificacion);
            String numIdentificacionSinCeros = quitarCeros(itNumeroIdentificacion);
            System.out.println("cadenaResultadoString " + numIdentificacionSinCeros);

            if (claseDocumento.equals("CC")) {

                Ani aniEncontrado = obtenerRegistroANISegunDocumentoIdentidad(numIdentificacionSinCeros);
                if (aniEncontrado != null) {
                    /// trae datos
                    cargarDatosPorDefectoYMostrarFormulario(aniEncontrado);
                }
            }
            if (claseDocumento.equals("TI")) {
                System.out.println("Es una TI");
                SircTI sircTiEncontrado = obtenerRegistroTagetaIdentidad(numIdentificacionSinCeros);
                if (sircTiEncontrado != null) {
                    cargarDatosPorDefectoYMostrarFormularioTI(sircTiEncontrado);
                }
            }
        } else {
            lanzarMensajeInformacion("Debe seleccionar un tipo de documento");
            firmaHuellaImplicados = new Firmahuellaimplicados();
        }
    }
    // </editor-fold>

    // <editor-fold desc="Listener Numero de Identificacion" defaultstate="collapsed">
    public void listenerVerificaHayFirma() {
        if (itNumeroIdentificacion != null && !claseDocumento.isEmpty() && !itNumeroIdentificacion.isEmpty()) {
            Ani aniEncontrado = null;
            SircTI sircTiEncontrado = null;
            String numIdentificacionSinCeros = quitarCeros(itNumeroIdentificacion);
            if (claseDocumento.equals(CEDULA_DE_CIUDADANIA)) {
                aniEncontrado = obtenerRegistroANISegunDocumentoIdentidad2(numIdentificacionSinCeros);
            }

            if (claseDocumento.equals(TARJETA_DE_IDENTIDAD)) {
                sircTiEncontrado = ObtenerRegistroTagetaIdentidad2(numIdentificacionSinCeros);
            }

            imagenesBeanImplicado.obtenerImagenFirmaBaseDatosImplicado(itNumeroIdentificacion);
            imagenesBeanImplicado.obtenerImagenHuellaBaseDatosImplicado(itNumeroIdentificacion);

            String firmaEncontrada = imagenesBeanImplicado.getFirmaPosInicial();
            //Si no se encontro firma
            if (firmaEncontrada.equals("0")) {
                //Apagar el boton continuar
                disabledBtContinuarCrearFirmaImplicado = true;
                //Abrir el dialogo
                abrirDialogoNOExisteFirma();
            } else { //Si encontro firma
                //Encender el boton continuar
                disabledBtContinuarCrearFirmaImplicado = false;
            }

            //Crear un nuevo firmahuelladigital (porque no existe)
            firmaHuellaImplicados = new Firmahuellaimplicados();
            firmaHuellaImplicados.setClaseDocumento(claseDocumento);
            if (aniEncontrado != null) {
                firmaHuellaImplicados.setPrimerNombre(aniEncontrado.getANINombre1());
                firmaHuellaImplicados.setSegundoNombre(aniEncontrado.getANINombre2());
                firmaHuellaImplicados.setPrimerApellido(aniEncontrado.getANIApellido1());
                firmaHuellaImplicados.setSegundoApellido(aniEncontrado.getANIApellido2());
            }

            if (sircTiEncontrado != null) {
                firmaHuellaImplicados.setPrimerNombre(sircTiEncontrado.getNombre1());
                firmaHuellaImplicados.setSegundoNombre(sircTiEncontrado.getNombre2());
                firmaHuellaImplicados.setPrimerApellido(sircTiEncontrado.getApellido1());
                firmaHuellaImplicados.setSegundoApellido(sircTiEncontrado.getApellido2());
            }

            boolean existeFirma = verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(numIdentificacionSinCeros);

            if ((existeFirma && aniEncontrado != null && claseDocumento.equals("CC")) || ((existeFirma && sircTiEncontrado != null && claseDocumento.equals("TI")))
                    || (existeFirma && claseDocumento.equals("CE")) || (existeFirma && claseDocumento.equals("DE")) || (existeFirma && claseDocumento.equals("PP"))) {

                if (firmaHuellaImplicados.getFirmaImagen() != null && firmaHuellaImplicados.getFirmaImagen() != null) {
                    imagenesBeanImplicado.obtenerImagenFirmaBaseDatosImplicado(firmaHuellaImplicados.getDocumentoIdentidad());
                }
                if (firmaHuellaImplicados.getHuellaImagen() != null && firmaHuellaImplicados.getHuellaImagen() != null) {
                    imagenesBeanImplicado.obtenerImagenHuellaBaseDatosImplicado(firmaHuellaImplicados.getDocumentoIdentidad());
                }
                banderaNumeroIdentificacion = false;
                banderaCargarDatos = true;

            }

            boolean validacionCedula = !existeFirma && claseDocumento.equals(CEDULA_DE_CIUDADANIA) && aniEncontrado != null;
            boolean validacionTIdentidad = !existeFirma && claseDocumento.equals(TARJETA_DE_IDENTIDAD) && sircTiEncontrado != null;
            boolean validacionClaseDoc = (claseDocumento.equals(CEDULA_EXTRANJERA)
                    || claseDocumento.equals(DOCUMENTO_EXTRANJERO) || claseDocumento.equals(PASAPORTE)) && !existeFirma;
            if ((validacionCedula) || (validacionTIdentidad) || (validacionClaseDoc)) {
                //Es nuevo
                banderaNumeroIdentificacion = false;
                banderaCrearFirmaHuella = true;
                // firmaHuellaImplicados = new Firmahuellaimplicados();
            }

        } else {
            lanzarMensajeAdvetencia("Debe seleccionar un tipo de documento o ingresar un numero de identificacion");

        }

    }
    // </editor-fold>

    /**
     * Quita los ceros a la izquierda de un número de documento.
     *
     * @param valor número a procesar.
     *
     * @return el número procesado
     */
    public String quitarCeros(String valor) {
        String str = valor;
        if (valor != null && valor.matches("\\d+")) {
            str = new BigInteger(valor).toString();
        }
        return str;
    }

    public void listenerSomClaseDocumento() {
        System.out.println("Se eligio clase documento: " + claseDocumento);
        if (claseDocumento.equals(CEDULA_EXTRANJERA) || claseDocumento.equals(CEDULA_DE_CIUDADANIA)
                || claseDocumento.equals(DOCUMENTO_EXTRANJERO) || claseDocumento.equals(PASAPORTE) || claseDocumento.equals(TARJETA_DE_IDENTIDAD)) {
            firmaHuellaImplicados.setPrimerNombre(null);
            firmaHuellaImplicados.setSegundoNombre(null);
            firmaHuellaImplicados.setPrimerApellido(null);
            firmaHuellaImplicados.setSegundoApellido(null);
            firmaHuellaImplicados.setDocumentoIdentidad(null);
        }
    }

    // <editor-fold desc="Verificar Existencia Firma" defaultstate="collapsed">
    public boolean verificarExistenciaFirmaPorClaseDocumentoNumeroIdentificacion(String numeroIdentidad) {
        String namedQuery = "Firmahuellaimplicados.findByFirmaHuellaClaseDocNumeroIdentificaionNoVacia";
        String[] parametros = {"documentoIdentidad"};
        Object[] valores = {numeroIdentidad};
        List<Firmahuellaimplicados> listaFirmaHuellaDigital = facadeFirmaHuellaImplicados.findQuery(namedQuery, parametros, valores);
        if (listaFirmaHuellaDigital != null && !listaFirmaHuellaDigital.isEmpty()) {
            firmaHuellaImplicados = listaFirmaHuellaDigital.get(0);
            return true;
        }
        return false;
    }
    // </editor-fold>

    // <editor-fold desc="Actualiza Registro" defaultstate="collapsed">
    public void listenerModicarGuardar() {
        try {
            if (firmaHuellaImplicados != null && banderaModificarDatos) {
                //Guardar el registro capturaFirmaHuellaDigital de la firma
                imagenesBeanImplicado.guardarImagenFirma(firmaHuellaImplicados.getDocumentoIdentidad());
                //Guardar el registro capturaFirmaHuellaDigital de la huella
                imagenesBeanImplicado.guardarImagenHuella(firmaHuellaImplicados.getDocumentoIdentidad());

                if (imagenesBeanImplicado.getFirmaCaptura() != null) {
                    String numeroIdentificacionF = imagenesBeanImplicado.getFirmaCaptura().getNumeroIdentificacion();
                    firmaHuellaImplicados.setFirmaImagen(Integer.parseInt(numeroIdentificacionF));

                    if (imagenesBeanImplicado.getHuellaCaptura() != null && imagenesBeanImplicado.getHuellaCaptura().getIdImagenFirmaHuellaDigital() != null) {
                        String numeroIdentificacionH = imagenesBeanImplicado.getHuellaCaptura().getNumeroIdentificacion();
                        firmaHuellaImplicados.setHuellaImagen(Integer.parseInt(numeroIdentificacionH));
                    }

                    firmaHuellaImplicados.setHuellaImagen(firmaHuellaImplicados.getHuellaImagen());
                    firmaHuellaImplicados.setFechaYhoraCreacion(Calendar.getInstance().getTime());
                    firmaHuellaImplicados.setAutorLogueado(getUserLogin());

                    facadeFirmaHuellaImplicados.edit(firmaHuellaImplicados);

                    inicializarBean();
                    terminar();
                    lanzarMensajeInformacion("Fue modificado Exitosamente");
                } else {
                    lanzarMensajeAdvetencia("Debe cargar una firma para poder continuar");
                }
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Guardar Un Registro Nuevo" defaultstate="collapsed">
    public void listenerGuardarFirmaHuella() {
        try {
            if (firmaHuellaImplicados != null) {
                firmaHuellaImplicados.setDocumentoIdentidad(itNumeroIdentificacion);
                //Guardar el registro capturaFirmaHuellaDigital de la firma
                imagenesBeanImplicado.guardarImagenFirma(firmaHuellaImplicados.getDocumentoIdentidad());
                //Guardar el registro capturaFirmaHuellaDigital de la huella
                imagenesBeanImplicado.guardarImagenHuella(firmaHuellaImplicados.getDocumentoIdentidad());

                if (imagenesBeanImplicado.getFirmaCaptura() != null) {
                    String numeroIdentificacionF = imagenesBeanImplicado.getFirmaCaptura().getNumeroIdentificacion();
                    firmaHuellaImplicados.setFirmaImagen(Integer.parseInt(numeroIdentificacionF));

                    if (imagenesBeanImplicado.getHuellaCaptura() != null && imagenesBeanImplicado.getHuellaCaptura().getIdImagenFirmaHuellaDigital() != null) {
                        String numeroIdentificacionH = imagenesBeanImplicado.getHuellaCaptura().getNumeroIdentificacion();
                        firmaHuellaImplicados.setHuellaImagen(Integer.parseInt(numeroIdentificacionH));
                    }

                    firmaHuellaImplicados.setClaseDocumento(claseDocumento);
                    String numIdentificacionSinCeros = quitarCeros(itNumeroIdentificacion);

                    firmaHuellaImplicados.setDocumentoIdentidad(numIdentificacionSinCeros);
                    firmaHuellaImplicados.setFechaYhoraCreacion(Calendar.getInstance().getTime());
                    firmaHuellaImplicados.setAutorLogueado(getUserLogin());

                    facadeFirmaHuellaImplicados.create(firmaHuellaImplicados);
                    lanzarMensajeInformacion("Se ha Guardado Exitosamente");
                    inicializarBean();
                    terminar();

                } else {
                    lanzarMensajeAdvetencia("Debe cargar una firma para poder continuar");
                }
            }

        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
        }

    }
    // </editor-fold>

    // <editor-fold desc="Carga datos por defecto" defaultstate="collapsed">
    public void cargarDatosPorDefectoYMostrarFormularioTI(SircTI sircTic) {
        firmaHuellaImplicados.setPrimerNombre(sircTic.getNombre1());
        firmaHuellaImplicados.setSegundoNombre(sircTic.getNombre2());
        firmaHuellaImplicados.setPrimerApellido(sircTic.getApellido1());
        firmaHuellaImplicados.setSegundoApellido(sircTic.getApellido2());

    }
    // </editor-fold>

    public void cargarDatosPorDefectoYMostrarFormulario(Ani aniEncontrado) {
        firmaHuellaImplicados.setPrimerNombre(aniEncontrado.getANINombre1());
        firmaHuellaImplicados.setSegundoNombre(aniEncontrado.getANINombre2());
        firmaHuellaImplicados.setPrimerApellido(aniEncontrado.getANIApellido1());
        firmaHuellaImplicados.setSegundoApellido(aniEncontrado.getANIApellido2());
    }
    // </editor-fold>

    // <editor-fold desc="Obtiene Registro en Ani Segun el documento de Identidad" defaultstate="collapsed">
    /**
     * Verifica si el documento de identidad existe en ANI y se encuentra con el
     * estado 0 o 12
     *
     * @param docIdentidad el documento de identidad a validar
     */
    private Ani obtenerRegistroANISegunDocumentoIdentidad(String docIdentidad) {
        if (docIdentidad != null && !docIdentidad.isEmpty()) {
            Long numIdentificacionLong = new Long(docIdentidad);
            List<Integer> codigosVigencia = new ArrayList<Integer>();
            codigosVigencia.add(0);
            codigosVigencia.add(12);
            String namedQuery = "Ani.findByNuip_CodigosVIGId";
            String[] parametros = {"aNINuip", "vIGIdCodigos"};
            Object[] valores = {numIdentificacionLong, codigosVigencia};
            List<Ani> registrosEncontrados = facadeAni.findQuery(namedQuery, parametros, valores);
            //Si lo encontro en ANI...
            if (registrosEncontrados != null && !registrosEncontrados.isEmpty()) {
                Ani aniEncontrado = registrosEncontrados.get(0);
                return aniEncontrado;
            } else {
                lanzarMensajeAdvetencia("No se puede efectuar el nuevo registro de firma con ese documento de identidad"
                        + " dado que no se encuentra vigente o no existe");

            }
        }
        return null;
    }
    // </editor-fold>

    private Ani obtenerRegistroANISegunDocumentoIdentidad2(String docIdentidad) {
        if (docIdentidad != null && !docIdentidad.isEmpty()) {
            Long numIdentificacionLong = new Long(docIdentidad);
            List<Integer> codigosVigencia = new ArrayList<Integer>();
            codigosVigencia.add(0);
            codigosVigencia.add(12);
            String namedQuery = "Ani.findByNuip_CodigosVIGId";
            String[] parametros = {"aNINuip", "vIGIdCodigos"};
            Object[] valores = {numIdentificacionLong, codigosVigencia};
            List<Ani> registrosEncontrados = facadeAni.findQuery(namedQuery, parametros, valores);
            //Si lo encontro en ANI...
            if (registrosEncontrados != null && !registrosEncontrados.isEmpty()) {
                Ani aniEncontrado = registrosEncontrados.get(0);
                return aniEncontrado;
            }
        }
        return null;
    }

    /**
     * Busca un registro SircTI con el número de documento
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircTI</li>
     * </ul>
     * 2017-11-07<br>
     * José Polo.
     * </p>
     *
     * @param docIdentidad
     * @return
     */
    private SircTI obtenerRegistroTarjetaidentidad(String docIdentidad) {
        if (docIdentidad != null && !docIdentidad.isEmpty()) {
            List<SircTI> registrosEncontrados = null;
            if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
                String namedQuery = "SircTI.findByNumDocIdentidad";
                String[] parametros = {"numDocIdentidad"};
                Object[] valores = {docIdentidad};
                registrosEncontrados = facadeSircTic.findQuery(namedQuery, parametros, valores);
            } else {
                try {
                    registrosEncontrados = ConsultarWebServiceTI.buscarNumDocTI(docIdentidad);
                } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                    LOG.log(Level.SEVERE, null, ex);
                }
            }
            if (registrosEncontrados != null && !registrosEncontrados.isEmpty()) {
                SircTI encontrado = registrosEncontrados.get(0);
                return encontrado;
            }
        }
        return null;
    }

    /**
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircTI</li>
     * <li>Se modifica el método para que llame a {@link #obtenerRegistroTarjetaidentidad(java.lang.String)
     * obtenerRegistroTarjetaidentidad}
     * </ul>
     * <p>José Polo - 2017-11-07.</p>
     *
     * @param docIdentidad
     * @return
     */
    // <editor-fold desc="Obtiene Registro targeta de identidad" defaultstate="collapsed">
    public SircTI obtenerRegistroTagetaIdentidad(String docIdentidad) {
        SircTI encontrado = obtenerRegistroTarjetaidentidad(docIdentidad);
        if (encontrado != null) {
            return encontrado;
        } else {
            lanzarMensajeAdvetencia("El número no se encuentra registrado");
        }
        return null;
    }
    // </editor-fold>

    /**
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircTI</li>
     * <li>Se modifica el método para que llame a {@link #obtenerRegistroTarjetaidentidad(java.lang.String)
     * obtenerRegistroTarjetaidentidad}
     * </ul>
     * <p>José Polo - 2017-11-07.</p>
     *
     * @param docIdentidad
     * @return
     */
    // <editor-fold desc="Obtiene Registro targeta de identidad" defaultstate="collapsed">
    public SircTI ObtenerRegistroTagetaIdentidad2(String docIdentidad) {
        return obtenerRegistroTarjetaidentidad(docIdentidad);
    }
    // </editor-fold>

    // <editor-fold desc="Listener" defaultstate="collapsed">
    public void lintenerIrCargarDatos() {
        banderaNumeroIdentificacion = false;
        banderaCargarDatos = true;
    }

    public void terminar() {
        banderaCargarDatos = false;
        banderaNumeroIdentificacion = false;
        banderaModificarDatos = false;
        banderaCrearFirmaHuella = false;
        firmaHuellaImplicados = new Firmahuellaimplicados();

    }

    public void lintenerIrNumeroIdentidad() {
        banderaCargarDatos = false;
        banderaNumeroIdentificacion = true;
    }

    public void listenerVolverCrearFirma() {
        banderaNumeroIdentificacion = true;
        banderaCrearFirmaHuella = false;

    }

    public void listenerVolverCrearFirmaMensaje() {
        banderaNumeroIdentificacion = true;
        banderaCrearFirmaHuella = false;
        listenerSomClaseDocumento();

    }

    public void listenerIrModificarDatos() {
        banderaCargarDatos = false;
        banderaModificarDatos = true;
    }

    public void listenerVolverCargarDatos() {
        banderaModificarDatos = false;
        banderaCargarDatos = true;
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

    // <editor-fold desc="Lanzar Mensajes" defaultstate="collapsed">
    public void lanzarMensajeInformacion(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(
                null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Informacion", mensaje));
    }

    public void lanzarMensajeAdvetencia(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(
                null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Adverticia", mensaje));
    }
    // </editor-fold>

    public void abrirDialogoNOExisteFirma() {
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgNoExisteFirma').show();");
    }

    public void cerrarDialogoNOExisteFirma() {
        RequestContext context = RequestContext.getCurrentInstance();
        context.execute("PF('dlgNoExisteFirma').hide();");
    }

    // <editor-fold desc="GET y SET" defaultstate="collapsed">
    public boolean isBanderaNumeroIdentificacion() {
        return banderaNumeroIdentificacion;
    }

    public void setBanderaNumeroIdentificacion(boolean banderaNumeroIdentificacion) {
        this.banderaNumeroIdentificacion = banderaNumeroIdentificacion;
    }

    public boolean isDisabledBtContinuarCrearFirmaImplicado() {
        return disabledBtContinuarCrearFirmaImplicado;
    }

    public Firmahuellaimplicados getFirmaHuellaImplicados() {
        return firmaHuellaImplicados;
    }

    public void setFirmaHuellaImplicados(Firmahuellaimplicados firmaHuellaImplicados) {
        this.firmaHuellaImplicados = firmaHuellaImplicados;
    }

    public boolean isBanderaCargarDatos() {
        return banderaCargarDatos;
    }

    public void setBanderaCargarDatos(boolean banderaCargarDatos) {
        this.banderaCargarDatos = banderaCargarDatos;
    }

    public boolean isBanderaModificarDatos() {
        return banderaModificarDatos;
    }

    public void setBanderaModificarDatos(boolean banderaModificarDatos) {
        this.banderaModificarDatos = banderaModificarDatos;
    }

    public Usuario getUsuarioLogueado() {
        return usuarioLogueado;
    }

    public void setUsuarioLogueado(Usuario usuarioLogueado) {
        this.usuarioLogueado = usuarioLogueado;
    }

    public String getItNumeroIdentificacion() {
        return itNumeroIdentificacion;
    }

    public void setItNumeroIdentificacion(String itNumeroIdentificacion) {
        this.itNumeroIdentificacion = itNumeroIdentificacion;
    }

    public String getClaseDocumento() {
        return claseDocumento;
    }

    public void setClaseDocumento(String claseDocumento) {
        this.claseDocumento = claseDocumento;
    }

    public boolean isBanderaCrearFirmaHuella() {
        return banderaCrearFirmaHuella;
    }

    public void setBanderaCrearFirmaHuella(boolean banderaCrearFirmaHuella) {
        this.banderaCrearFirmaHuella = banderaCrearFirmaHuella;
    }

    public ImagenesBeanImplicados getImagenesBeanImplicado() {
        return imagenesBeanImplicado;
    }

    public void setImagenesBeanImplicado(ImagenesBeanImplicados imagenesBeanImplicado) {
        this.imagenesBeanImplicado = imagenesBeanImplicado;
    }

    // </editor-fold>
}
