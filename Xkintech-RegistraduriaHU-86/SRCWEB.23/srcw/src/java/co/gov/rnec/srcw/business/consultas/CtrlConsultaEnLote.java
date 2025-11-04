/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.consultas;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.ArchivoConvenio;
import co.gov.rnec.srcw.model.ConsultaEnLote;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.EventosProgramados;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Rd;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TextoCorreo;
import co.gov.rnec.srcw.model.ani.Convenio;
import co.gov.rnec.srcw.model.ani.Entidadconvenio;
import co.gov.rnec.srcw.model.ani.EntidadconvenioPK;
import co.gov.rnec.srcw.model.ani.Recepcionconveniotapa;
import co.gov.rnec.srcw.model.ani.Usuario;
import co.gov.rnec.srcw.utilities.EnvioCorreo;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

/**
 * @author jOhAn CaMiLo
 * @deprecated Reemplazado por {@link co.gov.rnec.srcw.business.consultas.CtrlAdmConsultaLote CtrlAdmConsultaLote}.
 */
@ManagedBean
@ViewScoped
@Deprecated
public class CtrlConsultaEnLote extends AbstractCtrl implements Serializable, Job {

    /**
     * Objeto {@link co.gov.rnec.srcw.model.ArchivoConvenio} con la información
     * del archivo el cual se va a consultar.
     */
    private ArchivoConvenio archivoConvenio;
    /**
     * Lista para los datos de la tabla archivoconvenio.
     */
    private List<ArchivoConvenio> ArchivoConvenio;
    /**
     * JpaGenericController de la tabla ArchivoConvenio del model de sircani.
     */
    private JpaGenericController<ArchivoConvenio> dao;
    /**
     * Variable que controla si existen registros a mostrar según ciertas
     * consultas aplicadas a los datos.
     */
    private Boolean existenRegistros;
    /**
     * Objeto {@link co.gov.rnec.srcw.model.ConsultaEnLote} con la información
     * del archivo el cual se va a consultar.
     */
    private ConsultaEnLote selectedLote;
    /**
     * Listado de todos los archivosConvenio consultados para presentar en al usuario.
     */
    private List<ConsultaEnLote> datosConsulta;
    /**
     * Listado de todos los archivosConvenio para consulta en lote.
     */
    private List<ConsultaEnLote> consulta;
    /**
     * Cantidad de registros civiles por página a mostrar al usuario.
     */
    private Integer cantidadDeFilasMostrar;
    /**
     * Arreglo utilizado para listar los datos a consultar para crear los archivos.
     */
    private ArrayList<String> datosParaConsulta;
    /**
     * Especifica la ruta física donde está el archivo de consulta.
     */
    private String rutaArchivo;
    /**
     * Especifica si la fecha de nacimiento es un campo adicional autorizado
     * para mostrar en los archivos de resultados.
     */
    private String FechaN;
    /**
     * Especifica si el lugar de nacimiento es un campo adicional autorizado
     * para mostrar en los archivos de resultados.
     */
    private String LugarN;
    /**
     * Especifica si la fecha de defunción es un campo adicional autorizado para
     * mostrar en los archivos de resultados.
     */
    private String FechaD;
    /**
     * Especifica el estado en el que se encuentra el dato que se esta buscando.
     */
    private String estadoDato;
    /**
     * Especifica si el lugar de defunción es un campo adicional autorizado para
     * mostrar en los archivos de resultados.
     */
    private String LugarD;
    /**
     * Objeto {@link co.gov.rnec.srcw.model.Rd} con la información del registro
     * el cual se va a consultar.
     */
    private Rd consultaRd;
    /**
     * Objeto {@link co.gov.rnec.srcw.model.Ani} con la información del registro
     * el cual se va a consultar.
     */
    private Ani consultaAni;
    /**
     * Objeto {@link co.gov.rnec.srcw.model.SircTI} con la información del
     * registro el cual se va a consultar.
     */
    private SircTI consultaTI;
    /**
     * Objeto {@link co.gov.rnec.srcw.model.Rcd} con la información del registro
     * el cual se va a consultar.
     */
    private Rcd consultaRcd;
    /**
     * Objeto {@link co.gov.rnec.srcw.model.SircRCD} con la información del
     * registro el cual se va a consultar.
     */
    private SircRCD consultaSircRCD;
    /**
     * Objeto {@link co.gov.rnec.srcw.model.Rcn} con la información del registro
     * el cual se va a consultar.
     */
    private Rcn consultaRcn;
    /**
     * Objeto {@link co.gov.rnec.srcw.model.SircRCNNuip} con la información del
     * registro el cual se va a consultar.
     */
    private SircRCNNuip consultaSircRCN;
    /**
     * Objeto {@link co.gov.rnec.srcw.model.Rcm} con la información del registro
     * el cual se va a consultar.
     */
    private Rcm consultaRcm;
    /**
     * Objeto {@link co.gov.rnec.srcw.model.SircRCM} con la información del
     * registro el cual se va a consultar.
     */
    private SircRCM consultaSircRCM;
    /**
     * Especifica el número de registros que se encontraron en el archivo de consulta.
     */
    private Integer contRegisEncontrados;
    /**
     * Especifica el número de registros que no se encontraron en el archivo de consulta.
     */
    private Integer contRegisInexistentes;
    /**
     * Especifica el número de registros que se encontraron vigentes en la tabla
     * ANI del archivo de consulta.
     */
    private Integer cantVigentes;
    /**
     * Especifica el número de registros que se encontraron cancelados en la
     * tabla ANI del archivo de consulta.
     */
    private Integer cantCancelados;
    /**
     * Especifica el nombre del archivo que se creó con los registros que no se
     * encontraron en el archivo de consulta.
     */
    private String nombreArchivoInexistente;
    /**
     * Especifica los nombres de los archivos que se crearon para los registros
     * que se encontraron en el archivo de consulta.
     */
    private String nombresArchivosEncontrados;

    /**
     * Constructor.
     */
    public CtrlConsultaEnLote() {
        dao = new JpaGenericController<ArchivoConvenio>(ArchivoConvenio.class);
        this.datosConsulta = new ArrayList<ConsultaEnLote>();
        this.datosParaConsulta = new ArrayList<String>();
    }

    /**
     * Post constructor que se encarga de cargar la configuración y datos
     * inicial.
     */
    @PostConstruct
    public void inicializar() {
        consulta = null;
        this.cantidadDeFilasMostrar = Integer.parseInt(PropertyGetter.getConfigProperty("tabla.filas"));
        this.existenRegistros = Boolean.FALSE;
        this.contRegisEncontrados = 0;
        this.contRegisInexistentes = 0;
        this.nombreArchivoInexistente = null;
        this.nombresArchivosEncontrados = null;

        List<ArchivoConvenio> listaArchivoConvenio = dao.findQuery("ArchivoConvenio.findByFechaYHoraInicioProcesoEnNull", null);

        if (listaArchivoConvenio != null && !listaArchivoConvenio.isEmpty()) {
            ArchivoConvenio = dao.findQuery("ArchivoConvenio.findByFechaYHoraInicioProcesoEnNullConPrioridad", new String[]{"prioridad"}, PropertyGetter.getConfigProperty("PRIORIDAD_ARCHIVO"));
            if (ArchivoConvenio != null && !ArchivoConvenio.isEmpty()) {
                this.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "consulta.en.lote.error.archivosPrioridad", FacesMessage.SEVERITY_INFO);
            } else {
                ArchivoConvenio = dao.findQuery("ArchivoConvenio.findByConsultaEnLote", null);
                if (ArchivoConvenio != null && !ArchivoConvenio.isEmpty()) {
                    this.existenRegistros = Boolean.TRUE;
                } else {
                    this.existenRegistros = Boolean.FALSE;
                }
            }
        } else {
            this.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "consulta.en.lote.error.archivosPendientes", FacesMessage.SEVERITY_INFO);
        }

        if (existenRegistros == true) {
            List<EntidadconvenioPK> llavesEntidad = new ArrayList<EntidadconvenioPK>();

            for (ArchivoConvenio a : this.ArchivoConvenio) {
                llavesEntidad.add(new EntidadconvenioPK(a.getCodigoEntidad(), a.getTipoEntidad()));
            }

            ANIGenericController<Entidadconvenio> daoEntidadConvenio = new ANIGenericController<Entidadconvenio>(Entidadconvenio.class);
            List<Entidadconvenio> tmpEntidades =
                    daoEntidadConvenio.findEntities("Entidadconvenio.findByEntidad",
                    new String[]{"entidad"}, llavesEntidad);

            if (!this.ArchivoConvenio.isEmpty() && !tmpEntidades.isEmpty()) {
                consulta = new ArrayList<ConsultaEnLote>();

                for (ArchivoConvenio archivo : this.ArchivoConvenio) {
                    for (Entidadconvenio entidad : tmpEntidades) {
                        if (entidad.getEntidadconvenioPK().equals(new EntidadconvenioPK(archivo.getCodigoEntidad(), archivo.getTipoEntidad()))) {

                            ConsultaEnLote datos = new ConsultaEnLote();
                            datos.setNombreArchivo(archivo.getNombreArchivo());
                            datos.setNombreEntidad(entidad.getENTCDescr());
                            datos.setCodigoConvenio(archivo.getConvenio());
                            consulta.add(datos);

                            break;
                        }
                    }
                }
            }
        }
    }

    /**
     * <p>Retorna la lista de registros a mostrar para ser consultados.</p>
     *
     * @return {@link #consulta}.
     */
    public List<ConsultaEnLote> getDatosConsulta() {
        return datosConsulta;
    }

    /**
     * <p>Busca el archivo seleccionado por el actor y actualiza el campo
     * prioridad al valor 1 y emite un mensaje informando a cual archivoConvenio
     * se le asigno prioridad .</p>
     * @throws java.io.IOException
     */
    public void actualizaPrioridad() throws IOException {

        if (this.selectedLote != null) {

            archivoConvenio = dao.find("ArchivoConvenio.findByNombreArchivo", new String[]{"nombreArchivo"}, this.selectedLote.getNombreArchivo());
            archivoConvenio.setPrioridad(PropertyGetter.getConfigProperty("PRIORIDAD_ARCHIVO"));
            try {
                dao.edit(archivoConvenio, archivoConvenio.getId());
                this.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "consulta.en.lote.informacion.asignacion.prioridad", FacesMessage.SEVERITY_INFO, this.selectedLote.getNombreArchivo().toString());
            } catch (Exception ex) {
                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
            }

            String mensaje;
            ResourceBundle mensajes;
            String idioma = (String) super.getFromSession("language");

            if (idioma == null || idioma.isEmpty()) {
                idioma = PropertyGetter.getConfigProperty("IDIOMA_BASE");
            }

            Locale currentLocale = new Locale(idioma);
            mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);

            mensaje = mensajes.getString("consulta.en.lote.informacion.asignacion.prioridad") + this.selectedLote.getNombreArchivo().toString();

            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            Map<String, Object> sessionMap = externalContext.getSessionMap();
            sessionMap.put("mensaje", mensaje);

            FacesContext.getCurrentInstance().getExternalContext().redirect("index.jsp");
        } else {
            this.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "consulta.en.lote.error.seleccionArchivo", FacesMessage.SEVERITY_INFO);
        }
    }

    /**
     * <p>Crea y construye el correo que se va a emitir al usuario.</p>
     * @param correoUsuario
     * @param nombreArchivo
     * @param nomArchiInexistentes
     * @param nomArchiEncontrados
     * @param totalRegistros
     * @param numTotalInexistentes
     * @param numTotalEncontrados
     * @throws java.lang.Exception
     */
    public void enviarCorreo(String correoUsuario, String nombreArchivo, String nomArchiInexistentes, String nomArchiEncontrados, String totalRegistros, String numTotalInexistentes, String numTotalEncontrados) throws Exception {

        JpaGenericController<TextoCorreo> daoCorreo = new JpaGenericController<TextoCorreo>(TextoCorreo.class);
        TextoCorreo textoCorreo = daoCorreo.find("TextoCorreo.findByCodCorreo", new String[]{"codCorreo"}, PropertyGetter.getConfigProperty("CODIGO_CORREO_CONSULTA_EN_LOTE"));

        EnvioCorreo correo = new EnvioCorreo();

        //Contenido del correo.        
        String texto = textoCorreo.getTextoCorreo();
        texto = texto.replace("@NombreArchivo", nombreArchivo);
        if(nomArchiEncontrados != null){
            if (nomArchiInexistentes != null){
                texto = texto.replace("@InfoArchivosEncontrados", PropertyGetter.getConfigProperty("CORREO_ARCHIVOSENCONTRADOS"));
                texto = texto.replace("@NombresArchivosEncontrados", nomArchiEncontrados);
                texto = texto.replace("@InfoArchivoInexistente", PropertyGetter.getConfigProperty("CORREO_ARCHIVOINEXISTENTE"));
                texto = texto.replace("@NombreArchivoInexistente", nomArchiInexistentes);
            }else{
                texto = texto.replace("@InfoArchivosEncontrados", PropertyGetter.getConfigProperty("CORREO_ARCHIVOSENCONTRADOS"));
                texto = texto.replace("@NombresArchivosEncontrados", nomArchiEncontrados);                                
                texto = texto.replace("@InfoArchivoInexistente", PropertyGetter.getConfigProperty("CORREO_ARCHIVOINEXISTENTE_VACIO"));
                texto = texto.replace("@NombreArchivoInexistente", "");
            }
        }else{
            if (nomArchiInexistentes != null){
                texto = texto.replace("@InfoArchivosEncontrados", PropertyGetter.getConfigProperty("CORREO_ARCHIVOSENCONTRADOS_VACIO"));
                texto = texto.replace("@NombresArchivosEncontrados", "");
                texto = texto.replace("@InfoArchivoInexistente", PropertyGetter.getConfigProperty("CORREO_ARCHIVOINEXISTENTE_CON_ARCHIVOSENCONTRADOS_VACIO"));
                texto = texto.replace("@NombreArchivoInexistente", nomArchiInexistentes);
            }
        }
        texto = texto.replace("@TotalRegistros", totalRegistros);
        texto = texto.replace("@TotalEncontrados", numTotalEncontrados);
        texto = texto.replace("@TotalInexistentes", numTotalInexistentes);
        correo.setText(texto);

        //Se indica a quien va diregido el correo, el listado de correos para la copia, y el asunto del correo.
        correo.prepararCorreo(correoUsuario, null, textoCorreo.getAsuntoCorreo());

        //Se envía el correo.
        correo.enviarCorreo();

    }

    /**
     * <p>Construye la ruta física de los archivos dependiendo el archivo que
     * haya sido seleccionado por el actor.</p>
     * @param id_ArchivoConvenio
     * @return 
     */
    public String crearRutaArchivo(Long id_ArchivoConvenio) {

        archivoConvenio = dao.find("ArchivoConvenio.findById", new String[]{"id"}, id_ArchivoConvenio);

        String rutaDefinida = PropertyGetter.getConfigProperty("RUTA_DESCARGA_CONSULTAS");
        String codigoEntidad = crearComplementoCodigo(String.valueOf(archivoConvenio.getCodigoEntidad()), PropertyGetter.getConfigProperty("LONGITUD_CODIGO_ENTIDAD"));
        String codigoConvenio = crearComplementoCodigo(String.valueOf(archivoConvenio.getConvenio()), PropertyGetter.getConfigProperty("LONGITUD_CODIGO_CONVENIO"));
        rutaArchivo = rutaDefinida + archivoConvenio.getTipoEntidad() + "_" + codigoEntidad + "/" + codigoConvenio + "/";

        return rutaArchivo;
    }

    /**
     * <p>Complementa los códigos según su longitud de la base de datos y lo
     * retorna a la creación de la ruta física de los archivos.</p>
     * @param codigo
     * @param digitos
     * @return 
     */
    public String crearComplementoCodigo(String codigo, String digitos) {

        Integer longitud = Integer.valueOf(digitos) - codigo.length();
        String complemento = "";

        for (int i = 0; i < longitud; i++) {
            complemento = complemento + "0";
        }

        codigo = complemento + codigo;

        return codigo;
    }

    /**
     * <p>Actualiza el registro seleccionado en la tabla en condiciones que no
     * se encuentre el archivo en la ruta física o no se pueda leer. </p>
     */
    public void actualizarRegistro(Long id_Registro) throws ParseException {

        archivoConvenio = dao.find("ArchivoConvenio.findById", new String[]{"id"}, id_Registro);
        archivoConvenio.setEstado(PropertyGetter.getConfigProperty("ACTUALIZAR_ESTADO_REGISTRO"));
        Date fecha = new Date();
        DateFormat formatoFecha = new SimpleDateFormat("dd_MM_yyyy HH:mm:ss a");
        String fechaConFormato = formatoFecha.format(fecha);
        archivoConvenio.setFechaYHoraFinProceso(formatoFecha.parse(fechaConFormato));
        archivoConvenio.setUsuarioProceso(null);
        archivoConvenio.setArchivoInexistentes(null);
        archivoConvenio.setArchivoEncontrados(null);
        archivoConvenio.setObservacion(PropertyGetter.getConfigProperty("ACTUALIZAR_OBSERVACION_REGISTRO"));
        try {
            dao.edit(archivoConvenio, archivoConvenio.getId());
            //termina
        } catch (Exception ex) {
            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * <p>Actualiza el registro que fue consultado por los datos que debe tener
     * un archivo procesado. </p>
     */
    public void actualizarRegistroProcesado(Long id_Registro, String nomArchiInexistentes, String nomArchiEncontrados, Integer numTotalInexistentes, Integer numTotalEncontrados) throws ParseException {
        archivoConvenio = dao.find("ArchivoConvenio.findById", new String[]{"id"}, id_Registro);
        archivoConvenio.setEstado(PropertyGetter.getConfigProperty("ACTUALIZAR_ESTADO_REGISTRO_PROCESADO"));
        Date fecha = new Date();
        DateFormat formatoFecha = new SimpleDateFormat("dd_MM_yyyy HH:mm:ss a");
        String fechaConFormato = formatoFecha.format(fecha);
        archivoConvenio.setFechaYHoraFinProceso(formatoFecha.parse(fechaConFormato));
        archivoConvenio.setUsuarioProceso(PropertyGetter.getConfigProperty("ACTUALIZAR_USUARIO_PROCESO"));
        archivoConvenio.setArchivoInexistentes(nomArchiInexistentes);
        archivoConvenio.setArchivoEncontrados(nomArchiEncontrados);
        archivoConvenio.setRegistrosEncontrados(numTotalEncontrados);
        archivoConvenio.setRegistrosNoEncontrados(numTotalInexistentes);
        archivoConvenio.setObservacion(null);
        try {
            dao.edit(archivoConvenio, archivoConvenio.getId());
            //termina
        } catch (Exception ex) {
            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * <p>Retorna un objeto de tipo consultaEnLote.</p>
     */
    public ConsultaEnLote getSelectedLote() {
        return selectedLote;
    }

    /**
     * <p>Establece un objeto de tipo consultaEnLote.</p>
     */
    public void setSelectedLote(ConsultaEnLote selectedLote) {
        this.selectedLote = selectedLote;
    }

    /**
     * <p>Retorna un objeto de tipo archivoConvenio.</p>
     */
    public ArchivoConvenio getArchivoConvenio() {
        return archivoConvenio;
    }

    /**
     * <p>Establece un objeto de tipo archivoConvenio.</p>
     */
    public void setArchivoConvenio(ArchivoConvenio archivoConvenio) {
        this.archivoConvenio = archivoConvenio;
    }

    /**
     * <p>Retorna si existen registros a consultar o no.</p>
     */
    public Boolean getExistenRegistros() {
        return existenRegistros;
    }

    /**
     * <p>Establece si los registros se deben consultar o no.</p>
     */
    public void setExistenRegistros(Boolean existenRegistros) {
        this.existenRegistros = existenRegistros;
    }

    /**
     * <p>Retorna la cantidad de registros a mostrar por página.</p>
     *
     * @return {@link #cantidadDeFilasMostrar}.
     */
    public Integer getCantidadDeFilasMostrar() {
        return cantidadDeFilasMostrar;
    }

    /**
     * <p>Método encargado de separar por códigos de país, departamento,
     * municipio y corregimiento el lugar.</p>
     *
     * @param codLugar Código del lugar tomado del archivo a consultar.
     * @return String con los códigos del país, departamento, municipio y
     * corregimiento separados por (;).
     */
    public String crearLugar(String codLugar) {
        String lugar = codLugar;
        String pais = lugar.substring(0, 5);
        String depart = lugar.substring(5, 7);
        String municipio = lugar.substring(7, 13);
        String correg = lugar.substring(13, 18);
        String LugarSeparado = pais + ";" + depart + ";" + municipio + ";" + correg;

        return LugarSeparado;
    }

    /**
     * <p>Método encargado de buscar los nombres del país, departamento y
     * municipio de un lugar mediante sus códigos.</p>
     *
     * @param codMunicipio Código del municipio del lugar a consultar.
     * @param codDepto Código del departamento del lugar a consultar.
     * @param codPais Código del país del lugar a consultar.
     * @return String con los nombres del país, departamento y municipio
     * separados por (/).
     */
    public String buscarLugar(Integer codMunicipio, Short codDepto, Integer codPais) {

        String lugar;
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
        Mpio datosMpio = daoMpio.find("Mpio.findByCodMpio", new String[]{"codMpio"}, codMunicipio);

        JpaGenericController<Depto> daoDepto = new JpaGenericController<Depto>(Depto.class);
        Depto datosDepto = daoDepto.find("Depto.findByCodDepto", new String[]{"codDepto"}, codDepto);

        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
        Pais datosPais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, codPais);

        lugar = datosMpio.getDescripcion() + "/" + datosDepto.getDescripcion() + "/" + datosPais.getDescripcion();

        return lugar;
    }

    /**
     * <p>Método encargado de buscar la descripción del tipo de sexo 
     * mediante su código.</p>
     *
     * @param codSexo Código del tipo de Sexo a consultar.
     * @return String con la descripción del tipo de Sexo.
     */
    public String buscarCodSexo(String codSexo){
        String descripSexo;
        JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
        Sexo datosSexo = daoSexo.find("Sexo.findByCodSexo", new String[]{"codSexo"}, codSexo);
        
        descripSexo = datosSexo.getDescripcion();
        return descripSexo;
    }
   
    /**
     * <p> Método encargado de dar el código de la partícula según el tipo de
     * partícula que se consulta.</p>
     *
     * @param particula Tipo de partícula que se está consultando.
     * @return String con el código de la partícula.
     */
    public String codigoParticula(String particula) {

        String codParticula;
        if (particula == null) {
            codParticula = "0";
        } else {
            if (PropertyGetter.getConfigProperty("TIPO_PARTICULA_DE").equals(particula)) {
                codParticula = "1";
            } else {
                codParticula = "2";
            }
        }
        return codParticula;
    }

    /**
     * <p>Método encargado de realizar la consulta en RD cuando la clase
     * consulta es igual DOCUMENTO.</p>
     *
     * @param claseDoc Clase de documento del archivo que se está consultando
     * ("CC", "T" o "RC").
     * @param tipoConsulta Tipo de consulta que se desea realizar en la búsqueda
     * ("CC", "TI" o "RC").
     * @param numDocumen Numero de documentó de quien se quiere consultar tomado
     * del archivo de consulta.
     * @param nomArchivoConsulta Nombre del Archivo que se esta consulta.
     * @param camposAdicionales Siglas de los campos adicionales de consulta que
     * tiene el archivo.
     * @param FD Campo adicional Fecha Defunción.
     * @param LD Campo adicional Lugar Defunción.
     */
    public void consultaDocumentoRD(String claseDoc, String tipoConsulta, String numDocumen, String nomArchivoConsulta, String camposAdicionales, String FD, String LD, String dato) throws IOException {

        String complemento = "";
        JpaGenericController<Rd> daoRd = new JpaGenericController<Rd>(Rd.class);
        DateFormat formatoFecha = new SimpleDateFormat("yyyyMMdd");
        DateFormat mostrarFecha = new SimpleDateFormat("yyyy-MM-dd");
        if (camposAdicionales != null) {
            Date FDconFormato = new Date();
            if (LD != null && FD != null) {
                try {
                    FDconFormato = formatoFecha.parse(FD);
                } catch (ParseException ex) {
                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                }
                String[] Lugar = crearLugar(LD).split(";");
                if (!Lugar[3].toString().equals(PropertyGetter.getConfigProperty("CORREGIMIENTO_NULO_BUSQUEDA"))) {
                    consultaRd = (Rd) daoRd.findAttribute("Rd.findByConsultaEnLoteDocumentoCompleta", new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido", "fechaDefuncion", "paisDefuncion", "deptoDefuncion", "mpioDefuncion", "corregDefuncion"}, claseDoc, numDocumen, FDconFormato, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]), Integer.valueOf(Lugar[3]));
                } else {
                    consultaRd = (Rd) daoRd.findAttribute("Rd.findByConsultaEnLoteDocumentoCompletaSinCorreg", new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido", "fechaDefuncion", "paisDefuncion", "deptoDefuncion", "mpioDefuncion"}, claseDoc, numDocumen, FDconFormato, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]));
                }
            } else {
                if (FD != null) {
                    try {
                        FDconFormato = formatoFecha.parse(FD);
                    } catch (ParseException ex) {
                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    consultaRd = (Rd) daoRd.findAttribute("Rd.findByConsultaEnLoteDocumentoFD", new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido", "fechaDefuncion"}, claseDoc, numDocumen, FDconFormato);

                } else {
                    String[] Lugar = crearLugar(LD).split(";");
                    if (!Lugar[3].toString().equals(PropertyGetter.getConfigProperty("CORREGIMIENTO_NULO_BUSQUEDA"))) {
                        consultaRd = (Rd) daoRd.findAttribute("Rd.findByConsultaEnLoteDocumentoLD", new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido", "paisDefuncion", "deptoDefuncion", "mpioDefuncion", "corregDefuncion"}, claseDoc, numDocumen, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]), Integer.valueOf(Lugar[3]));
                    } else {
                        consultaRd = (Rd) daoRd.findAttribute("Rd.findByConsultaEnLoteDocumentoLDSinCorreg", new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido", "paisDefuncion", "deptoDefuncion", "mpioDefuncion"}, claseDoc, numDocumen, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]));
                    }
                }
            }
        } else {
            consultaRd = (Rd) daoRd.findAttribute("Rd.findByConsultaEnLoteDocumento", new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido"}, claseDoc, numDocumen);
        }

        if (consultaRd != null) {
            if (FechaD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                Date date = consultaRd.getFechaDefuncion();
                String fechaDConFormato = mostrarFecha.format(date);
                if (LugarD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                    String lugarDConFormato = buscarLugar(consultaRd.getMpioDefuncion().getCodMpio(), consultaRd.getDeptoDefuncion().getCodDepto(), consultaRd.getPaisDefuncion().getCodPais());
                    complemento = ";" + fechaDConFormato + ";" + lugarDConFormato;
                } else {
                    complemento = ";" + fechaDConFormato;
                }
            } else {
                if (LugarD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                    String lugarDConFormato = buscarLugar(consultaRd.getMpioDefuncion().getCodMpio(), consultaRd.getDeptoDefuncion().getCodDepto(), consultaRd.getPaisDefuncion().getCodPais());
                    complemento = ";" + lugarDConFormato;
                }
            }
            String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
            String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RD") + "." + nombreArchivoResultados[1];
            File archivoResultados = new File(rutaArchivo + nombreArchivo);
            BufferedWriter Escritura = null;
            try{
                if (!archivoResultados.exists()) {
                    if (archivoResultados.createNewFile()) {
                        if (nombresArchivosEncontrados == null) {
                            nombresArchivosEncontrados = nombreArchivo;
                        } else {
                            nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                        }
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                        Escritura.write(claseDoc + ";" + numDocumen + ";" + consultaRd.getApellido1Fallecido() + ";" + consultaRd.getApellido2Fallecido() + ";" + consultaRd.getNombre1Fallecido() + ";" + consultaRd.getNombre2Fallecido() + ";" + buscarCodSexo(consultaRd.getSexo()) + complemento + "\n");
                    }
                } else {
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                    Escritura.write(claseDoc + ";" + numDocumen + ";" + consultaRd.getApellido1Fallecido() + ";" + consultaRd.getApellido2Fallecido() + ";" + consultaRd.getNombre1Fallecido() + ";" + consultaRd.getNombre2Fallecido() + ";" + buscarCodSexo(consultaRd.getSexo()) + complemento + "\n");
                }
                contRegisEncontrados = contRegisEncontrados + 1;
            }catch (Exception e){
                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, e);
            }finally{
                try{
                    if(Escritura != null){
                        Escritura.close();
                    }
                }catch(Exception e){
                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, e);
                }
            }
            } else {
            String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
            String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_INEXISTENTES") + "." + nombreArchivoResultados[1];
            File archivoResultados = new File(rutaArchivo + nombreArchivo);
            BufferedWriter Escritura = null;
                try{
                    if (!archivoResultados.exists()) {
                        if (archivoResultados.createNewFile()) {
                            if (nombreArchivoInexistente == null) {
                                nombreArchivoInexistente = nombreArchivo;
                            }
                            Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                            Escritura.write(dato + "\n");
                        }
                    } else {
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                        Escritura.write(dato + "\n");
                    }
                    contRegisInexistentes = contRegisInexistentes + 1;
                }catch (Exception e){
                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, e);
                }finally{
                    try{
                        if(Escritura != null){
                            Escritura.close();
                        }
                    }catch (Exception e){
                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, e);
                    }
                }
            }
    }

    /**
     * <p>Método encargado de realizar la consulta en RD cuando la clase
     * consulta es igual NSP o NP.</p>
     *
     * @param claseDoc Clase de documento del archivo que se está consultando
     * ("CC", "TI" o "RC").
     * @param tipoConsulta Tipo de consulta que se desea realizar en la búsqueda
     * ("CC", "TI" o "RC").
     * @param primerNom Primer nombre de quien se quiere consultar tomado del
     * archivo de consulta
     * @param segunNom Segundo nombre de quien se quiere consultar tomado del
     * archivo de consulta.
     * @param primerApelli Primer apellido de quien se quiere consultar tomado
     * del archivo de consulta.
     * @param segunApelli Segundo Apellido de quien se quiere consultar tomado
     * del archivo de consulta.
     * @param particula Partícula del nombre (si tiene) de quien se quiere
     * consultar tomado del archivo de consulta.
     * @param camposAdicionales Siglas de los campos adicionales de consulta que
     * tiene el archivo.
     * @param FD Campo adicional Fecha Defunción.
     * @param LD Campo adicional Lugar Defunción.
     * @param nomArchivoConsulta Nombre del Archivo que se esta consulta.
     * @param tipoNombre Parámetro para especificar si la consulta se hace por
     * NSP o por NP.
     * @param dato Registro completo que se está consultando tomado del archivo
     * de consulta.
     */
    public void consultaNombresRD(String claseDoc, String tipoConsulta, String primerNom, String segunNom, String primerApelli, String segunApelli, String particula, String camposAdicionales, String FD, String LD, String nomArchivoConsulta, String tipoNombre, String dato) throws IOException {

        String complemento = "";
        String codParticula = codigoParticula(particula);

        JpaGenericController<Rd> daoRd = new JpaGenericController<Rd>(Rd.class);
        DateFormat formatoFecha = new SimpleDateFormat("yyyyMMdd");        
        DateFormat mostrarFecha = new SimpleDateFormat("yyyy-MM-dd");

        if (camposAdicionales != null) {
            Date FDconFormato = new Date();
            if (LD != null && FD != null) {
                try {
                    FDconFormato = formatoFecha.parse(FD);
                } catch (ParseException ex) {
                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                }
                String[] Lugar = crearLugar(LD).split(";");
                if (!Lugar[3].toString().equals(PropertyGetter.getConfigProperty("CORREGIMIENTO_NULO_BUSQUEDA"))) {
                    consultaRd = (Rd) daoRd.find("Rd.findByConsultaEnLoteNombresCompleta", new String[]{"claseDocIdentidadFallecido", "nombre1Fallecido", "nombre2Fallecido", "apellido1Fallecido", "apellido2Fallecido", "fechaDefuncion", "paisDefuncion", "deptoDefuncion", "mpioDefuncion", "corregDefuncion", "particulaFallecido"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, FDconFormato, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]), Integer.valueOf(Lugar[3]), codParticula);
                } else {
                    consultaRd = (Rd) daoRd.find("Rd.findByConsultaEnLoteNombresCompletaSinCorreg", new String[]{"claseDocIdentidadFallecido", "nombre1Fallecido", "nombre2Fallecido", "apellido1Fallecido", "apellido2Fallecido", "fechaDefuncion", "paisDefuncion", "deptoDefuncion", "mpioDefuncion", "particulaFallecido"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, FDconFormato, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]), codParticula);
                }
            } else {
                if (FD != null) {
                    try {
                        FDconFormato = formatoFecha.parse(FD);
                    } catch (ParseException ex) {
                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    consultaRd = (Rd) daoRd.find("Rd.findByConsultaEnLoteNombresFD", new String[]{"claseDocIdentidadFallecido", "nombre1Fallecido", "nombre2Fallecido", "apellido1Fallecido", "apellido2Fallecido", "fechaDefuncion", "particulaFallecido"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, FDconFormato, codParticula);

                } else {
                    String[] Lugar = crearLugar(LD).split(";");
                    if (!Lugar[3].toString().equals(PropertyGetter.getConfigProperty("CORREGIMIENTO_NULO_BUSQUEDA"))) {
                        consultaRd = (Rd) daoRd.find("Rd.findByConsultaEnLoteNombresLD", new String[]{"claseDocIdentidadFallecido", "nombre1Fallecido", "nombre2Fallecido", "apellido1Fallecido", "apellido2Fallecido", "paisDefuncion", "deptoDefuncion", "mpioDefuncion", "corregDefuncion", "particulaFallecido"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]), Integer.valueOf(Lugar[3]), codParticula);
                    } else {
                        consultaRd = (Rd) daoRd.find("Rd.findByConsultaEnLoteNombresLDSinCorreg", new String[]{"claseDocIdentidadFallecido", "nombre1Fallecido", "nombre2Fallecido", "apellido1Fallecido", "apellido2Fallecido", "paisDefuncion", "deptoDefuncion", "mpioDefuncion", "particulaFallecido"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]), codParticula);
                    }
                }
            }
        } else {
            consultaRd = (Rd) daoRd.findAttribute("Rd.findByConsultaEnLoteNombres", new String[]{"claseDocIdentidadFallecido", "nombre1Fallecido", "nombre2Fallecido", "apellido1Fallecido", "apellido2Fallecido", "particulaFallecido"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, codParticula);
        }

        if (consultaRd != null) {
            if (FechaD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                Date date = consultaRd.getFechaDefuncion();
                String fechaDConFormato = mostrarFecha.format(date);
                if (LugarD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                    String lugarDConFormato = buscarLugar(consultaRd.getMpioDefuncion().getCodMpio(), consultaRd.getDeptoDefuncion().getCodDepto(), consultaRd.getPaisDefuncion().getCodPais());
                    complemento = ";" + fechaDConFormato + ";" + lugarDConFormato;
                } else {
                    complemento = ";" + fechaDConFormato;
                }
            } else {
                if (LugarD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                    String lugarDConFormato = buscarLugar(consultaRd.getMpioDefuncion().getCodMpio(), consultaRd.getDeptoDefuncion().getCodDepto(), consultaRd.getPaisDefuncion().getCodPais());
                    complemento = ";" + lugarDConFormato;
                }
            }
            String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
            String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RD") + "." + nombreArchivoResultados[1];
            File archivoResultados = new File(rutaArchivo + nombreArchivo);
            BufferedWriter Escritura = null;
            try{
                if (!archivoResultados.exists()) {
                    if (archivoResultados.createNewFile()) {
                        if (nombresArchivosEncontrados == null) {
                            nombresArchivosEncontrados = nombreArchivo;
                        } else {
                        nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                        }
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                    if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(tipoNombre)) {
                        Escritura.write(claseDoc + ";" + consultaRd.getNumDocIdentidadFallecido() + ";" + consultaRd.getApellido1Fallecido() + ";" + consultaRd.getApellido2Fallecido() + ";" + consultaRd.getNombre1Fallecido() + ";" + consultaRd.getNombre2Fallecido() + ";" + buscarCodSexo(consultaRd.getSexo()) + complemento + "\n");
                    } else {
                        Escritura.write(claseDoc + ";" + consultaRd.getNumDocIdentidadFallecido() + ";" + consultaRd.getApellido1Fallecido() + ";" + consultaRd.getParticulaFallecido() + ";" + consultaRd.getApellido2Fallecido() + ";" + consultaRd.getNombre1Fallecido() + ";" + consultaRd.getNombre2Fallecido() + ";" + buscarCodSexo(consultaRd.getSexo()) + complemento + "\n");
                    }
                    }
                } else {
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                    if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(tipoNombre)) {
                        Escritura.write(claseDoc + ";" + consultaRd.getNumDocIdentidadFallecido() + ";" + consultaRd.getApellido1Fallecido() + ";" + consultaRd.getApellido2Fallecido() + ";" + consultaRd.getNombre1Fallecido() + ";" + consultaRd.getNombre2Fallecido() + ";" + buscarCodSexo(consultaRd.getSexo()) + complemento + "\n");
                    } else {
                    Escritura.write(claseDoc + ";" + consultaRd.getNumDocIdentidadFallecido() + ";" + consultaRd.getApellido1Fallecido() + ";" + consultaRd.getParticulaFallecido() + ";" + consultaRd.getApellido2Fallecido() + ";" + consultaRd.getNombre1Fallecido() + ";" + consultaRd.getNombre2Fallecido() + ";" + buscarCodSexo(consultaRd.getSexo()) + complemento + "\n");
                    }
                }
            contRegisEncontrados = contRegisEncontrados + 1;
            }catch (Exception e){
                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, e);
            }finally{
                try{
                    if(Escritura != null){
                        Escritura.close();
                    }
                }catch (Exception e){
                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, e);
                }
            }
        } else {
            String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
            String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_INEXISTENTES") + "." + nombreArchivoResultados[1];
            File archivoResultados = new File(rutaArchivo + nombreArchivo);
            BufferedWriter Escritura = null;
            try{
                if (!archivoResultados.exists()) {
                    if (archivoResultados.createNewFile()) {
                        if (nombreArchivoInexistente == null) {
                            nombreArchivoInexistente = nombreArchivo;
                        }
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                        Escritura.write(dato + "\n");
                    }
                } else {
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                    Escritura.write(dato + "\n");
                }
                contRegisInexistentes = contRegisInexistentes + 1;
            }catch (Exception e){
                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, e);
            }finally{
                try{
                    if(Escritura != null){
                        Escritura.close();
                    }
                }catch (Exception e){
                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, e);
                }
            }
        }
    }

    /**
     * <p>Método encargado de realizar la consulta en ANI cuando la clase
     * consulta es igual DOCUMENTO.</p>
     *
     * @param NUIP Numero de NUIP de quien se quiere consultar tomado del
     * archivo de consulta.
     * @param nomArchivoConsulta Nombre del Archivo que se esta consulta.
     * @param camposAdicionales Siglas de los campos adicionales de consulta que
     * tiene el archivo.
     * @param FN Campo adicional Fecha Nacimiento.
     * @param LN Campo adicional Lugar Nacimiento.
     * @param dato Registro completo que se está consultando tomado del archivo
     * de consulta.
     * @return El estado en el que se va a encontrar el registro después de la
     * búsqueda en esta tabla.
     */
    public String consultaDocumentoANI(Integer NUIP, String nomArchivoConsulta, String camposAdicionales, String FN, String LN, String dato) throws IOException {

        String complemento = "";
        Long nuip = NUIP.longValue();
        JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class);
        DateFormat formatoFecha = new SimpleDateFormat("yyyyMMdd");
        DateFormat mostrarFecha = new SimpleDateFormat("yyyy-MM-dd");

        if (camposAdicionales != null) {
            Date FNconFormato = new Date();
            if (LN != null && FN != null) {
                try {
                    FNconFormato = formatoFecha.parse(FN);
                } catch (ParseException ex) {
                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                }
                String[] Lugar = crearLugar(LN).split(";");
                if (!Lugar[3].toString().equals(PropertyGetter.getConfigProperty("CORREGIMIENTO_NULO_BUSQUEDA"))) {
                    consultaAni = (Ani) daoAni.findAttribute("Ani.findByConsultaEnLoteDocumentoCompleta", new String[]{"aNINuip", "aNIFchNacimiento", "pais", "depto", "mpio", "correg"}, nuip, FNconFormato, Short.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Short.valueOf(Lugar[2]), Short.valueOf(Lugar[3]));
                } else {
                    consultaAni = (Ani) daoAni.findAttribute("Ani.findByConsultaEnLoteDocumentoCompletaSinCorreg", new String[]{"aNINuip", "aNIFchNacimiento", "pais", "depto", "mpio"}, nuip, FNconFormato, Short.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Short.valueOf(Lugar[2]));
                }
            } else {
                if (FN != null) {
                    try {
                        FNconFormato = formatoFecha.parse(FN);
                    } catch (ParseException ex) {
                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    consultaAni = (Ani) daoAni.findAttribute("Ani.findByConsultaEnLoteDocumentoFN", new String[]{"aNINuip", "aNIFchNacimiento"}, nuip, FNconFormato);
                } else {
                    String[] Lugar = crearLugar(LN).split(";");
                    if (!Lugar[3].toString().equals(PropertyGetter.getConfigProperty("CORREGIMIENTO_NULO_BUSQUEDA"))) {
                        consultaAni = (Ani) daoAni.findAttribute("Ani.findByConsultaEnLoteDocumentoLN", new String[]{"aNINuip", "pais", "depto", "mpio", "correg"}, nuip, Short.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Short.valueOf(Lugar[2]), Short.valueOf(Lugar[3]));
                    } else {
                        consultaAni = (Ani) daoAni.findAttribute("Ani.findByConsultaEnLoteDocumentoLNSinCorreg", new String[]{"aNINuip", "pais", "depto", "mpio"}, nuip, Short.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Short.valueOf(Lugar[2]));
                    }
                }
            }
        } else {
            consultaAni = (Ani) daoAni.findAttribute("Ani.findByANINuip", new String[]{"aNINuip"}, nuip);
        }

        if (consultaAni != null) {
            if (FechaN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                Date date = consultaAni.getANIFchNacimiento();
                String fechaNConFormato = mostrarFecha.format(date);
                if (LugarN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                    String lugarNConFormato = buscarLugar(Integer.valueOf(consultaAni.getMpio().toString()), Short.valueOf(consultaAni.getDepto().toString()), Integer.valueOf(consultaAni.getPais().toString()));
                    complemento = ";" + fechaNConFormato + ";" + lugarNConFormato;
                } else {
                    complemento = ";" + fechaNConFormato;
                }
            } else {
                if (LugarN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                    String lugarNConFormato = buscarLugar(Integer.valueOf(consultaAni.getMpio().toString()), Short.valueOf(consultaAni.getDepto().toString()), Integer.valueOf(consultaAni.getPais().toString()));
                    complemento = ";" + lugarNConFormato;
                }
            }
            String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
            String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_ANI") + "." + nombreArchivoResultados[1];
            File archivoResultados = new File(rutaArchivo + nombreArchivo);
            BufferedWriter Escritura = null;
            try{
                if (!archivoResultados.exists()) {
                    if (archivoResultados.createNewFile()) {
                        if (nombresArchivosEncontrados == null) {
                            nombresArchivosEncontrados = nombreArchivo;
                        } else {
                            if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                                nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                            }
                        }
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                        Escritura.write(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA") + ";" + NUIP + ";" + consultaAni.getANIApellido1() + ";" + consultaAni.getPARId() + ";" + consultaAni.getANIApellido2() + ";" + consultaAni.getANINombre1() + ";" + consultaAni.getANINombre2() + ";" + buscarCodSexo(consultaAni.getANISexo()) + complemento + "\n");
                    }
                } else {
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                    Escritura.write(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA") + ";" + NUIP + ";" + consultaAni.getANIApellido1() + ";" + consultaAni.getPARId() + ";" + consultaAni.getANIApellido2() + ";" + consultaAni.getANINombre1() + ";" + consultaAni.getANINombre2() + ";" + buscarCodSexo(consultaAni.getANISexo()) + complemento + "\n");
                }
                if (consultaAni.getVIGId().equals(PropertyGetter.getConfigProperty("ESTADO_VIGENTE_ANI_1")) || consultaAni.getVIGId().equals(PropertyGetter.getConfigProperty("ESTADO_VIGENTE_ANI_1"))) {
                    cantVigentes = cantVigentes + 1;
                }else{
                    cantCancelados = cantCancelados + 1;
                }
                contRegisEncontrados = contRegisEncontrados + 1;
                return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
            }finally{
                Escritura.close();
            }
        } else {
            String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
            String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_INEXISTENTES") + "." + nombreArchivoResultados[1];
            File archivoResultados = new File(rutaArchivo + nombreArchivo);
            BufferedWriter Escritura = null;
            try{
                if (!archivoResultados.exists()) {
                    if (archivoResultados.createNewFile()) {
                        if (nombreArchivoInexistente == null) {
                            nombreArchivoInexistente = nombreArchivo;
                        }
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                        Escritura.write(dato + "\n");
                    }
                } else {
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                    Escritura.write(dato + "\n");
                }
            
                contRegisInexistentes = contRegisInexistentes + 1;
                return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_NO_ENCONTRADO");
            }finally{
                Escritura.close();
            }
        }
    }

    /**
     * <p>Método encargado de realizar la consulta en ANI cuando la clase
     * consulta es igual NSP o NP.</p>
     *
     * @param claseDoc Clase de documento del archivo que se está consultando
     * ("CC", "TI" o "RC").
     * @param tipoConsulta Tipo de consulta que se desea realizar en la búsqueda
     * ("CC", "TI" o "RC").
     * @param primerNom Primer nombre de quien se quiere consultar tomado del
     * archivo de consulta
     * @param segunNom Segundo nombre de quien se quiere consultar tomado del
     * archivo de consulta.
     * @param primerApelli Primer apellido de quien se quiere consultar tomado
     * del archivo de consulta.
     * @param segunApelli Segundo Apellido de quien se quiere consultar tomado
     * del archivo de consulta.
     * @param particula Partícula del nombre (si tiene) de quien se quiere
     * consultar tomado del archivo de consulta.
     * @param camposAdicionales Siglas de los campos adicionales de consulta que
     * tiene el archivo.
     * @param FN Campo adicional Fecha Nacimiento.
     * @param LN Campo adicional Lugar Nacimiento.
     * @param nomArchivoConsulta Nombre del Archivo que se esta consulta.
     * @param tipoNombre Parámetro para especificar si la consulta se hace por
     * NSP o por NP.
     * @param dato Registro completo que se está consultando tomado del archivo
     * de consulta.
     * @return El estado en el que se va a encontrar el registro después de la
     * búsqueda en esta tabla.
     */
    public String consultaNombresANI(String claseDoc, String tipoConsulta, String primerNom, String segunNom, String primerApelli, String segunApelli, String particula, String camposAdicionales, String FN, String LN, String nomArchivoConsulta, String tipoNombre, String dato) throws IOException {

        String complemento = "";
        Integer codParticula = Integer.valueOf(codigoParticula(particula));

        JpaGenericController<Ani> daoAni = new JpaGenericController<Ani>(Ani.class);
        DateFormat formatoFecha = new SimpleDateFormat("yyyyMMdd");
        DateFormat mostrarFecha = new SimpleDateFormat("yyyy-MM-dd");
        if (camposAdicionales != null) {
            Date FNconFormato = new Date();
            if (LN != null && FN != null) {
                try {
                    FNconFormato = formatoFecha.parse(FN);
                } catch (ParseException ex) {
                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                }
                String[] Lugar = crearLugar(LN).split(";");
                if (!Lugar[3].toString().equals(PropertyGetter.getConfigProperty("CORREGIMIENTO_NULO_BUSQUEDA"))) {
                    consultaAni = (Ani) daoAni.findAttribute("Ani.findByConsultaEnLoteNombresCompleta", new String[]{"aNINombre1", "aNINombre2", "aNIApellido1", "aNIApellido2", "pARId", "aNIFchNacimiento", "pais", "depto", "mpio", "correg"}, primerNom, segunNom, primerApelli, segunApelli, codParticula, FNconFormato, Short.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Short.valueOf(Lugar[2]), Short.valueOf(Lugar[3]));
                } else {
                    consultaAni = (Ani) daoAni.findAttribute("Ani.findByConsultaEnLoteNombresCompletaSinCorreg", new String[]{"aNINombre1", "aNINombre2", "aNIApellido1", "aNIApellido2", "pARId", "aNIFchNacimiento", "pais", "depto", "mpio"}, primerNom, segunNom, primerApelli, segunApelli, codParticula, FNconFormato, Short.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Short.valueOf(Lugar[2]));
                }
            } else {
                if (FN != null) {
                    try {
                        FNconFormato = formatoFecha.parse(FN);
                    } catch (ParseException ex) {
                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    consultaAni = (Ani) daoAni.findAttribute("Ani.findByConsultaEnLoteNombresFN", new String[]{"aNINombre1", "aNINombre2", "aNIApellido1", "aNIApellido2", "pARId", "aNIFchNacimiento"}, primerNom, segunNom, primerApelli, segunApelli, codParticula, FNconFormato);
                } else {
                    String[] Lugar = crearLugar(LN).split(";");
                    if (!Lugar[3].toString().equals(PropertyGetter.getConfigProperty("CORREGIMIENTO_NULO_BUSQUEDA"))) {
                        consultaAni = (Ani) daoAni.findAttribute("Ani.findByConsultaEnLoteNombresLN", new String[]{"aNINombre1", "aNINombre2", "aNIApellido1", "aNIApellido2", "pARId", "pais", "depto", "mpio", "correg"}, primerNom, segunNom, primerApelli, segunApelli, codParticula, Short.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Short.valueOf(Lugar[2]), Short.valueOf(Lugar[3]));
                    } else {
                        consultaAni = (Ani) daoAni.findAttribute("Ani.findByConsultaEnLoteNombresLNSinCorreg", new String[]{"aNINombre1", "aNINombre2", "aNIApellido1", "aNIApellido2", "pARId", "pais", "depto", "mpio"}, primerNom, segunNom, primerApelli, segunApelli, codParticula, Short.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Short.valueOf(Lugar[2]));
                    }
                }
            }
        } else {
            consultaAni = (Ani) daoAni.findAttribute("Ani.findByConsultaEnLoteNombres", new String[]{"aNINombre1", "aNINombre2", "aNIApellido1", "aNIApellido2", "pARId"}, primerNom, segunNom, primerApelli, segunApelli, codParticula);
        }

        if (consultaAni != null) {

            if (FechaN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                Date date = consultaAni.getANIFchNacimiento();
                String fechaNConFormato = mostrarFecha.format(date);
                if (LugarN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                    String lugarNConFormato = buscarLugar(Integer.valueOf(consultaAni.getMpio().toString()), Short.valueOf(consultaAni.getDepto().toString()), Integer.valueOf(consultaAni.getPais().toString()));
                    complemento = ";" + fechaNConFormato + ";" + lugarNConFormato;
                } else {
                    complemento = ";" + fechaNConFormato;
                }
            } else {
                if (LugarN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                    String lugarNConFormato = buscarLugar(Integer.valueOf(consultaAni.getMpio().toString()), Short.valueOf(consultaAni.getDepto().toString()), Integer.valueOf(consultaAni.getPais().toString()));
                    complemento = ";" + lugarNConFormato;
                }
            }

            String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
            String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RD") + "." + nombreArchivoResultados[1];
            File archivoResultados = new File(rutaArchivo + nombreArchivo);
            BufferedWriter Escritura = null;
            if (!archivoResultados.exists()) {
                if (archivoResultados.createNewFile()) {
                    if (nombresArchivosEncontrados == null) {
                        nombresArchivosEncontrados = nombreArchivo;
                    } else {
                        if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                            nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                        }
                    }
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                    if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(tipoNombre)) {
                        Escritura.write(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA") + ";" + consultaAni.getANINuip() + ";" + consultaAni.getANIApellido1() + ";" + consultaAni.getPARId() + ";" + consultaAni.getANIApellido2() + ";" + consultaAni.getANINombre1() + ";" + consultaAni.getANINombre2() + ";" + buscarCodSexo(consultaAni.getANISexo()) + complemento + "\n");
                    } else {
                        Escritura.write(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA") + ";" + consultaAni.getANINuip() + ";" + consultaAni.getANIApellido1() + ";" + consultaAni.getPARId() + ";" + consultaAni.getANIApellido2() + ";" + consultaAni.getANINombre1() + ";" + consultaAni.getANINombre2() + ";" + buscarCodSexo(consultaAni.getANISexo()) + complemento + "\n");
                    }
                }
            } else {
                Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(tipoNombre)) {
                    Escritura.write(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA") + ";" + consultaAni.getANINuip() + ";" + consultaAni.getANIApellido1() + ";" + consultaAni.getPARId() + ";" + consultaAni.getANIApellido2() + ";" + consultaAni.getANINombre1() + ";" + consultaAni.getANINombre2() + ";" + buscarCodSexo(consultaAni.getANISexo()) + complemento + "\n");
                } else {
                    Escritura.write(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA") + ";" + consultaAni.getANINuip() + ";" + consultaAni.getANIApellido1() + ";" + consultaAni.getPARId() + ";" + consultaAni.getANIApellido2() + ";" + consultaAni.getANINombre1() + ";" + consultaAni.getANINombre2() + ";" + buscarCodSexo(consultaAni.getANISexo()) + complemento + "\n");
                }
            }
            if (consultaAni.getVIGId().equals(PropertyGetter.getConfigProperty("ESTADO_VIGENTE_ANI_1")) || consultaAni.getVIGId().equals(PropertyGetter.getConfigProperty("ESTADO_VIGENTE_ANI_0"))) {
                cantVigentes = cantVigentes + 1;
            }else{
                cantCancelados = cantCancelados + 1;
            }
            Escritura.close();
            contRegisEncontrados = contRegisEncontrados + 1;
            return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
        } else {
            String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
            String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_INEXISTENTES") + "." + nombreArchivoResultados[1];
            File archivoResultados = new File(rutaArchivo + nombreArchivo);
            BufferedWriter Escritura = null;
            if (!archivoResultados.exists()) {
                if (archivoResultados.createNewFile()) {
                    if (nombreArchivoInexistente == null) {
                        nombreArchivoInexistente = nombreArchivo;
                    }
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                    Escritura.write(dato + "\n");
                }
            } else {
                Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                Escritura.write(dato + "\n");
            }
            Escritura.close();
            contRegisInexistentes = contRegisInexistentes + 1;
            return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_NO_ENCONTRADO");
        }
    }

    /**
     * <p>Método encargado de realizar la consulta en TI cuando la clase
     * consulta es igual DOCUMENTO.</p>
     *
     * @param numDocumen Numero de documento de quien se quiere consultar tomado
     * del archivo de consulta.
     * @param nomArchivoConsulta Nombre del Archivo que se esta consulta.
     * @param camposAdicionales Siglas de los campos adicionales de consulta que
     * tiene el archivo.
     * @param FN Campo adicional Fecha Nacimiento.
     * @param LN Campo adicional Lugar Nacimiento.
     * @param dato Registro completo que se está consultando tomado del archivo
     * de consulta.
     */
    public String consultaDocumentoTI(String numDocumen, String nomArchivoConsulta, String camposAdicionales, String FN, String LN, String dato) throws IOException {

        String complemento = null;
        JpaGenericController<SircTI> daoTI = new JpaGenericController<SircTI>(SircTI.class);
        DateFormat formatoFecha = new SimpleDateFormat("yyyyMMdd");
        DateFormat mostrarFecha = new SimpleDateFormat("yyyy-MM-dd");

        if (camposAdicionales != null) {
            Date FNconFormato = new Date();
            if (LN != null && FN != null) {
                try {
                    FNconFormato = formatoFecha.parse(FN);
                } catch (ParseException ex) {
                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                }
                String[] Lugar = crearLugar(LN).split(";");
                if (!Lugar[3].toString().equals(PropertyGetter.getConfigProperty("CORREGIMIENTO_NULO_BUSQUEDA"))) {
                    consultaTI = (SircTI) daoTI.findAttribute("SircTI.findByConsultaEnLoteDocumentoCompleta", new String[]{"numDocIdentidad", "fechaNacimiento", "paisNacimiento", "deptoNacimiento", "mpioNacimiento", "corregNacimiento"}, numDocumen, FNconFormato, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]), Integer.valueOf(Lugar[3]));
                } else {
                    consultaTI = (SircTI) daoTI.findAttribute("SircTI.findByConsultaEnLoteDocumentoCompletaSinCorreg", new String[]{"numDocIdentidad", "fechaNacimiento", "paisNacimiento", "deptoNacimiento", "mpioNacimiento"}, numDocumen, FNconFormato, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]));
                }
            } else {
                if (FN != null) {
                    try {
                        FNconFormato = formatoFecha.parse(FN);
                    } catch (ParseException ex) {
                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    consultaTI = (SircTI) daoTI.findAttribute("SircTI.findByConsultaEnLoteDocumentoFN", new String[]{"numDocIdentidad", "fechaNacimiento"}, numDocumen, FNconFormato);
                } else {
                    String[] Lugar = crearLugar(LN).split(";");
                    if (!Lugar[3].toString().equals(PropertyGetter.getConfigProperty("CORREGIMIENTO_NULO_BUSQUEDA"))) {
                        consultaTI = (SircTI) daoTI.findAttribute("SircTI.findByConsultaEnLoteDocumentoLN", new String[]{"numDocIdentidad", "paisNacimiento", "deptoNacimiento", "mpioNacimiento", "corregNacimiento"}, numDocumen, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]), Integer.valueOf(Lugar[3]));
                    } else {
                        consultaTI = (SircTI) daoTI.findAttribute("SircTI.findByConsultaEnLoteDocumentoLNSinCorreg", new String[]{"numDocIdentidad", "paisNacimiento", "deptoNacimiento", "mpioNacimiento"}, numDocumen, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]));
                    }
                }
            }
        } else {
            consultaTI = (SircTI) daoTI.findAttribute("SircTI.findByNumDocIdentidad", new String[]{"numDocIdentidad"}, numDocumen);
        }

        if (consultaTI != null) {

            if (FechaN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                Date date = consultaTI.getFechaNacimiento();
                String fechaNConFormato = mostrarFecha.format(date);
                if (LugarN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                    String lugarNConFormato = buscarLugar(consultaTI.getMpioNacimiento(), consultaTI.getDeptoNacimiento(), consultaTI.getPaisNacimiento());
                    complemento = ";" + fechaNConFormato + ";" + lugarNConFormato;
                } else {
                    complemento = ";" + fechaNConFormato;
                }
            } else {
                if (LugarN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                    String lugarNConFormato = buscarLugar(consultaTI.getMpioNacimiento(), consultaTI.getDeptoNacimiento(), consultaTI.getPaisNacimiento());
                    complemento = ";" + lugarNConFormato;
                }
            }

            String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
            String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_TI") + "." + nombreArchivoResultados[1];
            File archivoResultados = new File(rutaArchivo + nombreArchivo);
            BufferedWriter Escritura = null;
            if (!archivoResultados.exists()) {
                if (archivoResultados.createNewFile()) {
                    if (nombresArchivosEncontrados == null) {
                        nombresArchivosEncontrados = nombreArchivo;
                    } else {
                        if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                            nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                        }
                    }
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                    Escritura.write(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD") + ";" + numDocumen + ";" + consultaTI.getApellido1() + ";" + consultaTI.getApellido2() + ";" + consultaTI.getApellido2() + ";" + consultaTI.getNombre1() + ";" + consultaTI.getNombre2() + ";" + buscarCodSexo(consultaTI.getSexo() != null && !consultaTI.getSexo().isEmpty() ? consultaTI.getSexo() : null) + complemento + "\n");
                }
            } else {
                Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                Escritura.write(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD") + ";" + numDocumen + ";" + consultaTI.getApellido1() + ";" + consultaTI.getApellido2() + ";" + consultaTI.getApellido2() + ";" + consultaTI.getNombre1() + ";" + consultaTI.getNombre2() + ";" + buscarCodSexo(consultaTI.getSexo() != null && !consultaTI.getSexo().isEmpty() ? consultaTI.getSexo() : null) + complemento + "\n");
            }
            Escritura.close();
            contRegisEncontrados = contRegisEncontrados + 1;
            return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
        } else {
            String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
            String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_INEXISTENTES") + "." + nombreArchivoResultados[1];
            File archivoResultados = new File(rutaArchivo + nombreArchivo);
            BufferedWriter Escritura = null;
            if (!archivoResultados.exists()) {
                if (archivoResultados.createNewFile()) {
                    if (nombreArchivoInexistente == null) {
                        nombreArchivoInexistente = nombreArchivo;
                    }
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                    Escritura.write(dato + "\n");
                }
            } else {
                Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                Escritura.write(dato + "\n");
            }
            Escritura.close();
            contRegisInexistentes = contRegisInexistentes + 1;
            return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_NO_ENCONTRADO");
        }
    }

    /**
     * <p>Método encargado de realizar la consulta en TI cuando la clase
     * consulta es igual NSP o NP.</p>
     *
     * @param claseDoc Clase de documento del archivo que se está consultando.
     * @param tipoConsulta Tipo de consulta que se desea realizar en la
     * búsqueda.
     * @param primerNom Primer nombre de quien se quiere consultar tomado del
     * archivo de consulta
     * @param segunNom Segundo nombre de quien se quiere consultar tomado del
     * archivo de consulta.
     * @param primerApelli Primer apellido de quien se quiere consultar tomado
     * del archivo de consulta.
     * @param segunApelli Segundo Apellido de quien se quiere consultar tomado
     * del archivo de consulta.
     * @param camposAdicionales Siglas de los campos adicionales de consulta que
     * tiene el archivo.
     * @param FN Campo adicional Fecha Nacimiento.
     * @param LN Campo adicional Lugar Nacimiento.
     * @param nomArchivoConsulta Nombre del Archivo que se esta consulta.
     * @param tipoNombre Parámetro para especificar si la consulta se hace por
     * NSP o por NP.
     * @param dato Registro completo que se está consultando tomado del archivo
     * de consulta.
     */
    public String consultaNombresTI(String claseDoc, String tipoConsulta, String primerNom, String segunNom, String primerApelli, String segunApelli, String camposAdicionales, String FN, String LN, String nomArchivoConsulta, String tipoNombre, String dato) throws IOException {
        String complemento = "";

        JpaGenericController<SircTI> daoTI = new JpaGenericController<SircTI>(SircTI.class);
        DateFormat formatoFecha = new SimpleDateFormat("yyyyMMdd");
        DateFormat mostrarFecha = new SimpleDateFormat("yyyy-MM-dd");

        if (camposAdicionales != null) {
            Date FNconFormato = new Date();
            if (LN != null && FN != null) {
                try {
                    FNconFormato = formatoFecha.parse(FN);
                } catch (ParseException ex) {
                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                }
                String[] Lugar = crearLugar(LN).split(";");
                if (!Lugar[3].toString().equals(PropertyGetter.getConfigProperty("CORREGIMIENTO_NULO_BUSQUEDA"))) {
                    consultaTI = (SircTI) daoTI.findAttribute("SircTI.findByConsultaEnLoteNombresCompleta", new String[]{"nombre1", "nombre2", "apellido1", "apellido2", "fechaNacimiento", "paisNacimiento", "deptoNacimiento", "mpioNacimiento", "corregNacimiento"}, primerNom, segunNom, primerApelli, segunApelli, FNconFormato, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]), Integer.valueOf(Lugar[3]));
                } else {
                    consultaTI = (SircTI) daoTI.findAttribute("SircTI.findByConsultaEnLoteNombresCompletaSinCorreg", new String[]{"nombre1", "nombre2", "apellido1", "apellido2", "fechaNacimiento", "paisNacimiento", "deptoNacimiento", "mpioNacimiento"}, primerNom, segunNom, primerApelli, segunApelli, FNconFormato, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]));
                }
            } else {
                if (FN != null) {
                    try {
                        FNconFormato = formatoFecha.parse(FN);
                    } catch (ParseException ex) {
                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    consultaTI = (SircTI) daoTI.findAttribute("SircTI.findByConsultaEnLoteNombresFN", new String[]{"nombre1", "nombre2", "apellido1", "apellido2", "fechaNacimiento"}, primerNom, segunNom, primerApelli, segunApelli, FNconFormato);
                } else {
                    String[] Lugar = crearLugar(LN).split(";");
                    if (!Lugar[3].toString().equals(PropertyGetter.getConfigProperty("CORREGIMIENTO_NULO_BUSQUEDA"))) {
                        consultaTI = (SircTI) daoTI.findAttribute("SircTI.findByConsultaEnLoteNombresLN", new String[]{"nombre1", "nombre2", "apellido1", "apellido2", "paisNacimiento", "deptoNacimiento", "mpioNacimiento", "corregNacimiento"}, primerNom, segunNom, primerApelli, segunApelli, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]), Integer.valueOf(Lugar[3]));
                    } else {
                        consultaTI = (SircTI) daoTI.findAttribute("SircTI.findByConsultaEnLoteNombresLNSinCorreg", new String[]{"nombre1", "nombre2", "apellido1", "apellido2", "paisNacimiento", "deptoNacimiento", "mpioNacimiento"}, primerNom, segunNom, primerApelli, segunApelli, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]));
                    }
                }
            }
        } else {
            consultaTI = (SircTI) daoTI.findAttribute("SircTI.findByConsultaEnLoteNombres", new String[]{"nombre1", "nombre2", "apellido1", "apellido2"}, primerNom, segunNom, primerApelli, segunApelli);
        }

        if (consultaTI != null) {

            if (FechaN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                Date date = consultaTI.getFechaNacimiento();
                String fechaNConFormato = mostrarFecha.format(date);
                if (LugarN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                    String lugarNConFormato = buscarLugar(consultaTI.getMpioNacimiento(), consultaTI.getDeptoNacimiento(), consultaTI.getPaisNacimiento());
                    complemento = ";" + fechaNConFormato + ";" + lugarNConFormato;
                } else {
                    complemento = ";" + fechaNConFormato;
                }
            } else {
                if (LugarN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                    String lugarNConFormato = buscarLugar(consultaTI.getMpioNacimiento(), consultaTI.getDeptoNacimiento(), consultaTI.getPaisNacimiento());
                    complemento = ";" + lugarNConFormato;
                }
            }

            String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
            String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_TI") + "." + nombreArchivoResultados[1];
            File archivoResultados = new File(rutaArchivo + nombreArchivo);
            BufferedWriter Escritura = null;
            if (!archivoResultados.exists()) {
                if (archivoResultados.createNewFile()) {
                    if (nombresArchivosEncontrados == null) {
                        nombresArchivosEncontrados = nombreArchivo;
                    } else {
                        if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                            nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                        }
                    }
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                    if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(tipoNombre)) {
                        Escritura.write(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD") + ";" + consultaTI.getNumDocIdentidad() + ";" + consultaTI.getApellido1() + ";" + consultaTI.getApellido2() + ";" + consultaTI.getApellido2() + ";" + consultaTI.getNombre1() + ";" + consultaTI.getNombre2() + ";" + buscarCodSexo(consultaTI.getSexo() != null && !consultaTI.getSexo().isEmpty() ? consultaTI.getSexo() : null) + complemento + "\n");
                    } else {
                        Escritura.write(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD") + ";" + consultaTI.getNumDocIdentidad() + ";" + consultaTI.getApellido1() + ";" + consultaTI.getApellido2() + ";" + consultaTI.getApellido2() + ";" + consultaTI.getNombre1() + ";" + consultaTI.getNombre2() + ";" + buscarCodSexo(consultaTI.getSexo() != null && !consultaTI.getSexo().isEmpty() ? consultaTI.getSexo() : null) + complemento + "\n");
                    }
                }
            } else {
                Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(tipoNombre)) {
                    Escritura.write(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD") + ";" + consultaTI.getNumDocIdentidad() + ";" + consultaTI.getApellido1() + ";" + consultaTI.getApellido2() + ";" + consultaTI.getApellido2() + ";" + consultaTI.getNombre1() + ";" + consultaTI.getNombre2() + ";" + buscarCodSexo(consultaTI.getSexo() != null && !consultaTI.getSexo().isEmpty() ? consultaTI.getSexo() : null) + complemento + "\n");
                } else {
                    Escritura.write(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD") + ";" + consultaTI.getNumDocIdentidad() + ";" + consultaTI.getApellido1() + ";" + consultaTI.getApellido2() + ";" + consultaTI.getApellido2() + ";" + consultaTI.getNombre1() + ";" + consultaTI.getNombre2() + ";" + buscarCodSexo(consultaTI.getSexo() != null && !consultaTI.getSexo().isEmpty() ? consultaTI.getSexo() : null) + complemento + "\n");
                }
            }
            Escritura.close();
            contRegisEncontrados = contRegisEncontrados + 1;
            return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
        } else {
            String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
            String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_INEXISTENTES") + "." + nombreArchivoResultados[1];
            File archivoResultados = new File(rutaArchivo + nombreArchivo);
            BufferedWriter Escritura = null;
            if (!archivoResultados.exists()) {
                if (archivoResultados.createNewFile()) {
                    if (nombreArchivoInexistente == null) {
                        nombreArchivoInexistente = nombreArchivo;
                    }
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                    Escritura.write(dato + "\n");
                }
            } else {
                Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                Escritura.write(dato + "\n");
            }
            Escritura.close();
            contRegisInexistentes = contRegisInexistentes + 1;
            return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_NO_ENCONTRADO");
        }
    }

    /**
     * <p>Método encargado de realizar la consulta en RCD cuando la clase
     * consulta es igual DOCUMENTO.</p>
     *
     * @param claseDoc Clase de documento del archivo que se está consultando.
     * @param tipoConsulta Tipo de consulta que se desea realizar en la
     * búsqueda.
     * @param numDocumen Numero de documentó de quien se quiere consultar tomado
     * del archivo de consulta.
     * @param nomArchivoConsulta Nombre del Archivo que se esta consulta.
     * @param camposAdicionales Siglas de los campos adicionales de consulta que
     * tiene el archivo.
     * @param FD Campo adicional Fecha Defunción.
     * @param LD Campo adicional Lugar Defunción.
     * @param dato Registro completo que se está consultando tomado del archivo
     * de consulta.
     * @param FN Campo adicional Fecha Nacimiento.
     * @return El estado en el que se va a encontrar el registro después de la
     * búsqueda en esta tabla.
     */
    public String consultaDocumentoRCD(String claseDoc, String tipoConsulta, String numDocumen, String nomArchivoConsulta, String camposAdicionales, String FD, String LD, String dato, String FN) throws IOException {

        String complemento = null;
        String complementoSircRCD = null;
        JpaGenericController<Rcd> daoRcd = new JpaGenericController<Rcd>(Rcd.class);
        JpaGenericController<SircRCD> daoSircRCD = new JpaGenericController<SircRCD>(SircRCD.class);

        if (camposAdicionales != null) {
            DateFormat formatoFecha = new SimpleDateFormat("yyyyMMdd");
            Date FDconFormato = new Date();
            if (LD != null && FD != null) {
                try {
                    FDconFormato = formatoFecha.parse(FD);
                } catch (ParseException ex) {
                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                }
                String[] Lugar = crearLugar(LD).split(";");
                if (!Lugar[3].toString().equals(PropertyGetter.getConfigProperty("CORREGIMIENTO_NULO_BUSQUEDA"))) {
                    consultaRcd = (Rcd) daoRcd.findAttribute("Rcd.findByConsultaEnLoteDocumentoCompleta", new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido", "fechaDefuncion", "paisDefuncion", "deptoDefuncion", "mpioDefuncion", "corregDefuncion"}, claseDoc, numDocumen, FDconFormato, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]), Integer.valueOf(Lugar[3]));
                    consultaSircRCD = (SircRCD) daoSircRCD.findAttribute("SircRCD.findByConsultaEnLoteDocumentoCompleta", new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido", "fechaDefuncion", "paisDefuncion", "deptoDefuncion", "mpioDefuncion", "corregDefuncion"}, claseDoc, numDocumen, FDconFormato, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]), Integer.valueOf(Lugar[3]));
                } else {
                    consultaRcd = (Rcd) daoRcd.findAttribute("Rcd.findByConsultaEnLoteDocumentoCompletaSinCorreg", new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido", "fechaDefuncion", "paisDefuncion", "deptoDefuncion", "mpioDefuncion"}, claseDoc, numDocumen, FDconFormato, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]));
                    consultaSircRCD = (SircRCD) daoSircRCD.findAttribute("SircRCD.findByConsultaEnLoteDocumentoCompletaSinCorreg", new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido", "fechaDefuncion", "paisDefuncion", "deptoDefuncion", "mpioDefuncion"}, claseDoc, numDocumen, FDconFormato, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]));
                }
            } else {
                if (FD != null) {
                    try {
                        FDconFormato = formatoFecha.parse(FD);
                    } catch (ParseException ex) {
                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    consultaRcd = (Rcd) daoRcd.findAttribute("Rcd.findByConsultaEnLoteDocumentoFD", new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido", "fechaDefuncion"}, claseDoc, numDocumen, FDconFormato);
                    consultaSircRCD = (SircRCD) daoSircRCD.findAttribute("SircRCD.findByConsultaEnLoteDocumentoFD", new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido", "fechaDefuncion"}, claseDoc, numDocumen, FDconFormato);

                } else {
                    String[] Lugar = crearLugar(LD).split(";");
                    if (!Lugar[3].toString().equals(PropertyGetter.getConfigProperty("CORREGIMIENTO_NULO_BUSQUEDA"))) {
                        consultaRcd = (Rcd) daoRcd.findAttribute("Rcd.findByConsultaEnLoteDocumentoLD", new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido", "paisDefuncion", "deptoDefuncion", "mpioDefuncion", "corregDefuncion"}, claseDoc, numDocumen, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]), Integer.valueOf(Lugar[3]));
                        consultaSircRCD = (SircRCD) daoSircRCD.findAttribute("SircRCD.findByConsultaEnLoteDocumentoLD", new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido", "paisDefuncion", "deptoDefuncion", "mpioDefuncion", "corregDefuncion"}, claseDoc, numDocumen, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]), Integer.valueOf(Lugar[3]));
                    } else {
                        consultaRcd = (Rcd) daoRcd.findAttribute("Rcd.findByConsultaEnLoteDocumentoLDSinCorreg", new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido", "paisDefuncion", "deptoDefuncion", "mpioDefuncion"}, claseDoc, numDocumen, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]));
                        consultaSircRCD = (SircRCD) daoSircRCD.findAttribute("SircRCD.findByConsultaEnLoteDocumentoLDSinCorreg", new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido", "paisDefuncion", "deptoDefuncion", "mpioDefuncion"}, claseDoc, numDocumen, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]));
                    }
                }
            }
        } else {
            consultaRcd = (Rcd) daoRcd.findAttribute("Rcd.findByConsultaEnLoteDocumento", new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido"}, claseDoc, numDocumen);
            consultaSircRCD = (SircRCD) daoSircRCD.findAttribute("SircRCD.findByConsultaEnLoteDocumento", new String[]{"claseDocIdentidadFallecido", "numDocIdentidadFallecido"}, claseDoc, numDocumen);
        }

        if (estadoDato.equals(PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_EN_PROCESO"))) {
            if (consultaRcd != null || consultaSircRCD != null) {
                if (FechaD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                    DateFormat formatoFecha = new SimpleDateFormat("yyyy-MM-dd");
                    String fechaDConFormato;
                    if (consultaRcd != null) {
                        Date date = consultaRcd.getFechaDefuncion();
                        fechaDConFormato = formatoFecha.format(date);
                    } else {
                        Date dateSircRCD = consultaSircRCD.getFechaDefuncion();
                        fechaDConFormato = formatoFecha.format(dateSircRCD);
                    }
                    if (LugarD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        String lugarDConFormato;
                        if (consultaRcd != null) {
                            lugarDConFormato = buscarLugar(consultaRcd.getMpioDefuncion().getCodMpio(), consultaRcd.getDeptoDefuncion().getCodDepto(), consultaRcd.getPaisDefuncion().getCodPais());
                            complemento = ";" + fechaDConFormato + ";" + lugarDConFormato;
                        } else {
                            lugarDConFormato = buscarLugar(consultaSircRCD.getMpioDefuncion(), consultaSircRCD.getDeptoDefuncion(), consultaSircRCD.getPaisDefuncion());
                            complementoSircRCD = ";" + fechaDConFormato + ";" + lugarDConFormato;
                        }
                    } else {
                        if (consultaRcd != null) {
                            complemento = ";" + fechaDConFormato;
                        } else {
                            complementoSircRCD = ";" + fechaDConFormato;
                        }
                    }
                } else {
                    if (LugarD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        String lugarDConFormato;
                        if (consultaRcd != null) {
                            lugarDConFormato = buscarLugar(consultaRcd.getMpioDefuncion().getCodMpio(), consultaRcd.getDeptoDefuncion().getCodDepto(), consultaRcd.getPaisDefuncion().getCodPais());
                            complemento = ";" + lugarDConFormato;
                        } else {
                            lugarDConFormato = buscarLugar(consultaSircRCD.getMpioDefuncion(), consultaSircRCD.getDeptoDefuncion(), consultaSircRCD.getPaisDefuncion());
                            complementoSircRCD = ";" + lugarDConFormato;
                        }
                    }
                }
                String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCD") + "." + nombreArchivoResultados[1];
                File archivoResultados = new File(rutaArchivo + nombreArchivo);
                BufferedWriter Escritura = null;
                DateFormat formatoFecha = new SimpleDateFormat("yyyy-MM-dd");
                String fechaIConFormato;
                if (consultaRcd != null) {
                    Date date = consultaRcd.getFechaInscripcion();
                    fechaIConFormato = formatoFecha.format(date);
                } else {
                    Date dateSircRCD = consultaSircRCD.getFechaInscripcion();
                    fechaIConFormato = formatoFecha.format(dateSircRCD);
                }
                if (!archivoResultados.exists()) {
                    if (archivoResultados.createNewFile()) {
                        if (nombresArchivosEncontrados == null) {
                            nombresArchivosEncontrados = nombreArchivo;
                        } else {
                            if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                                nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                            }
                        }
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                        if (consultaRcd != null) {
                            Escritura.write(claseDoc + ";" + numDocumen + ";" + consultaRcd.getApellido1Fallecido() + ";" + consultaRcd.getApellido2Fallecido() + ";" + consultaRcd.getNombre1Fallecido() + ";" + consultaRcd.getNombre2Fallecido() + ";" + consultaRcd.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                        } else {
                            Escritura.write(claseDoc + ";" + numDocumen + ";" + consultaSircRCD.getApellido1Fallecido() + ";" + consultaSircRCD.getApellido2Fallecido() + ";" + consultaSircRCD.getNombre1Fallecido() + ";" + consultaSircRCD.getNombre2Fallecido() + ";" + consultaSircRCD.getSexo() + ";" + fechaIConFormato + complementoSircRCD + "\n");
                        }
                    }
                } else {
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                    if (consultaRcd != null) {
                        Escritura.write(claseDoc + ";" + numDocumen + ";" + consultaRcd.getApellido1Fallecido() + ";" + consultaRcd.getApellido2Fallecido() + ";" + consultaRcd.getNombre1Fallecido() + ";" + consultaRcd.getNombre2Fallecido() + ";" + consultaRcd.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                    } else {
                        Escritura.write(claseDoc + ";" + numDocumen + ";" + consultaSircRCD.getApellido1Fallecido() + ";" + consultaSircRCD.getApellido2Fallecido() + ";" + consultaSircRCD.getNombre1Fallecido() + ";" + consultaSircRCD.getNombre2Fallecido() + ";" + consultaSircRCD.getSexo() + ";" + fechaIConFormato + complementoSircRCD + "\n");
                    }
                }
                Escritura.close();
                contRegisEncontrados = contRegisEncontrados + 1;
                return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
            } else {
                String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_INEXISTENTES") + "." + nombreArchivoResultados[1];
                File archivoResultados = new File(rutaArchivo + nombreArchivo);
                BufferedWriter Escritura = null;
                if (!archivoResultados.exists()) {
                    if (archivoResultados.createNewFile()) {
                        if (nombreArchivoInexistente == null) {
                            nombreArchivoInexistente = nombreArchivo;
                        }
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                        Escritura.write(dato + "\n");
                    }
                } else {
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                    Escritura.write(dato + "\n");
                }
                Escritura.close();
                contRegisInexistentes = contRegisInexistentes + 1;
                return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_NO_ENCONTRADO");
            }
        } else {
            //paso15 "busqueda en RCM"
            if (FN != null) {
                estadoDato = consultaDocumentoRCM(claseDoc, tipoConsulta, numDocumen, nomArchivoConsulta, camposAdicionales, FN, null, dato);
            } else {
                estadoDato = consultaDocumentoRCM(claseDoc, tipoConsulta, numDocumen, nomArchivoConsulta, camposAdicionales, null, null, dato);
            }
            //
            if (estadoDato.equals(PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO"))) {
                if (consultaRcd != null || consultaSircRCD != null) {
                    if (FechaD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        DateFormat formatoFecha = new SimpleDateFormat("yyyy-MM-dd");
                        String fechaDConFormato;
                        if (consultaRcd != null) {
                            Date date = consultaRcd.getFechaDefuncion();
                            fechaDConFormato = formatoFecha.format(date);
                        } else {
                            Date dateSircRCD = consultaSircRCD.getFechaDefuncion();
                            fechaDConFormato = formatoFecha.format(dateSircRCD);
                        }
                        if (LugarD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                            String lugarDConFormato;
                            if (consultaRcd != null) {
                                lugarDConFormato = buscarLugar(consultaRcd.getMpioDefuncion().getCodMpio(), consultaRcd.getDeptoDefuncion().getCodDepto(), consultaRcd.getPaisDefuncion().getCodPais());
                                complemento = ";" + fechaDConFormato + ";" + lugarDConFormato;
                            } else {
                                lugarDConFormato = buscarLugar(consultaSircRCD.getMpioDefuncion(), consultaSircRCD.getDeptoDefuncion(), consultaSircRCD.getPaisDefuncion());
                                complementoSircRCD = ";" + fechaDConFormato + ";" + lugarDConFormato;
                            }
                        } else {
                            if (consultaRcd != null) {
                                complemento = ";" + fechaDConFormato;
                            } else {
                                complementoSircRCD = ";" + fechaDConFormato;
                            }
                        }
                    } else {
                        if (LugarD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                            String lugarDConFormato;
                            if (consultaRcd != null) {
                                lugarDConFormato = buscarLugar(consultaRcd.getMpioDefuncion().getCodMpio(), consultaRcd.getDeptoDefuncion().getCodDepto(), consultaRcd.getPaisDefuncion().getCodPais());
                                complemento = ";" + lugarDConFormato;
                            } else {
                                lugarDConFormato = buscarLugar(consultaSircRCD.getMpioDefuncion(), consultaSircRCD.getDeptoDefuncion(), consultaSircRCD.getPaisDefuncion());
                                complementoSircRCD = ";" + lugarDConFormato;
                            }
                        }
                    }
                    String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                    String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCD") + "." + nombreArchivoResultados[1];
                    File archivoResultados = new File(rutaArchivo + nombreArchivo);
                    BufferedWriter Escritura = null;
                    DateFormat formatoFecha = new SimpleDateFormat("yyyy-MM-dd");
                    String fechaIConFormato;
                    if (consultaRcd != null) {
                        Date date = consultaRcd.getFechaInscripcion();
                        fechaIConFormato = formatoFecha.format(date);
                    } else {
                        Date dateSircRCD = consultaSircRCD.getFechaInscripcion();
                        fechaIConFormato = formatoFecha.format(dateSircRCD);
                    }
                    if (!archivoResultados.exists()) {
                        if (archivoResultados.createNewFile()) {
                            if (nombresArchivosEncontrados == null) {
                                nombresArchivosEncontrados = nombreArchivo;
                            } else {
                                if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                                    nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                                }
                            }
                            Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                            if (consultaRcd != null) {
                                Escritura.write(claseDoc + ";" + numDocumen + consultaRcd.getApellido1Fallecido() + ";" + consultaRcd.getApellido2Fallecido() + ";" + consultaRcd.getNombre1Fallecido() + ";" + consultaRcd.getNombre2Fallecido() + ";" + consultaRcd.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                            } else {
                                Escritura.write(claseDoc + ";" + numDocumen + consultaSircRCD.getApellido1Fallecido() + ";" + consultaSircRCD.getApellido2Fallecido() + ";" + consultaSircRCD.getNombre1Fallecido() + ";" + consultaSircRCD.getNombre2Fallecido() + ";" + consultaSircRCD.getSexo() + ";" + fechaIConFormato + complementoSircRCD + "\n");
                            }
                        }
                    } else {
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                        if (consultaRcd != null) {
                            Escritura.write(claseDoc + ";" + numDocumen + consultaRcd.getApellido1Fallecido() + ";" + consultaRcd.getApellido2Fallecido() + ";" + consultaRcd.getNombre1Fallecido() + ";" + consultaRcd.getNombre2Fallecido() + ";" + consultaRcd.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                        } else {
                            Escritura.write(claseDoc + ";" + numDocumen + consultaSircRCD.getApellido1Fallecido() + ";" + consultaSircRCD.getApellido2Fallecido() + ";" + consultaSircRCD.getNombre1Fallecido() + ";" + consultaSircRCD.getNombre2Fallecido() + ";" + consultaSircRCD.getSexo() + ";" + fechaIConFormato + complementoSircRCD + "\n");
                        }
                    }
                    Escritura.close();
                    return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
                }
            } else {
                if (consultaRcd != null || consultaSircRCD != null) {
                    if (FechaD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        DateFormat formatoFecha = new SimpleDateFormat("yyyy-MM-dd");
                        String fechaDConFormato;
                        if (consultaRcd != null) {
                            Date date = consultaRcd.getFechaDefuncion();
                            fechaDConFormato = formatoFecha.format(date);
                        } else {
                            Date dateSircRCD = consultaSircRCD.getFechaDefuncion();
                            fechaDConFormato = formatoFecha.format(dateSircRCD);
                        }
                        if (LugarD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                            String lugarDConFormato;
                            if (consultaRcd != null) {
                                lugarDConFormato = buscarLugar(consultaRcd.getMpioDefuncion().getCodMpio(), consultaRcd.getDeptoDefuncion().getCodDepto(), consultaRcd.getPaisDefuncion().getCodPais());
                                complemento = ";" + fechaDConFormato + ";" + lugarDConFormato;
                            } else {
                                lugarDConFormato = buscarLugar(consultaSircRCD.getMpioDefuncion(), consultaSircRCD.getDeptoDefuncion(), consultaSircRCD.getPaisDefuncion());
                                complementoSircRCD = ";" + fechaDConFormato + ";" + lugarDConFormato;
                            }
                        } else {
                            if (consultaRcd != null) {
                                complemento = ";" + fechaDConFormato;
                            } else {
                                complementoSircRCD = ";" + fechaDConFormato;
                            }
                        }
                    } else {
                        if (LugarD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                            String lugarDConFormato;
                            if (consultaRcd != null) {
                                lugarDConFormato = buscarLugar(consultaRcd.getMpioDefuncion().getCodMpio(), consultaRcd.getDeptoDefuncion().getCodDepto(), consultaRcd.getPaisDefuncion().getCodPais());
                                complemento = ";" + lugarDConFormato;
                            } else {
                                lugarDConFormato = buscarLugar(consultaSircRCD.getMpioDefuncion(), consultaSircRCD.getDeptoDefuncion(), consultaSircRCD.getPaisDefuncion());
                                complementoSircRCD = ";" + lugarDConFormato;
                            }
                        }
                    }
                    String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                    String nombreArchivoInex = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_INEXISTENTES") + "." + nombreArchivoResultados[1];
                    String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCD") + "." + nombreArchivoResultados[1];
                    File archivoResultadosInex = new File(rutaArchivo + nombreArchivoInex);
                    File archivoResultados = new File(rutaArchivo + nombreArchivo);
                    BufferedWriter Escritura = null;
                    DateFormat formatoFecha = new SimpleDateFormat("yyyy-MM-dd");
                    String fechaIConFormato;
                    if (consultaRcd != null) {
                        Date date = consultaRcd.getFechaInscripcion();
                        fechaIConFormato = formatoFecha.format(date);
                    } else {
                        Date dateSircRCD = consultaSircRCD.getFechaInscripcion();
                        fechaIConFormato = formatoFecha.format(dateSircRCD);
                    }
                    if (!archivoResultados.exists()) {
                        if (archivoResultados.createNewFile()) {
                            if (nombresArchivosEncontrados == null) {
                                nombresArchivosEncontrados = nombreArchivo;
                            } else {
                                if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                                    nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                                }
                            }
                            Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                            if (consultaRcd != null) {
                                Escritura.write(claseDoc + ";" + numDocumen + consultaRcd.getApellido1Fallecido() + ";" + consultaRcd.getApellido2Fallecido() + ";" + consultaRcd.getNombre1Fallecido() + ";" + consultaRcd.getNombre2Fallecido() + ";" + consultaRcd.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                            } else {
                                Escritura.write(claseDoc + ";" + numDocumen + consultaSircRCD.getApellido1Fallecido() + ";" + consultaSircRCD.getApellido2Fallecido() + ";" + consultaSircRCD.getNombre1Fallecido() + ";" + consultaSircRCD.getNombre2Fallecido() + ";" + consultaSircRCD.getSexo() + ";" + fechaIConFormato + complementoSircRCD + "\n");
                            }
                        }
                    } else {
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                        if (consultaRcd != null) {
                            Escritura.write(claseDoc + ";" + numDocumen + consultaRcd.getApellido1Fallecido() + ";" + consultaRcd.getApellido2Fallecido() + ";" + consultaRcd.getNombre1Fallecido() + ";" + consultaRcd.getNombre2Fallecido() + ";" + consultaRcd.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                        } else {
                            Escritura.write(claseDoc + ";" + numDocumen + consultaSircRCD.getApellido1Fallecido() + ";" + consultaSircRCD.getApellido2Fallecido() + ";" + consultaSircRCD.getNombre1Fallecido() + ";" + consultaSircRCD.getNombre2Fallecido() + ";" + consultaSircRCD.getSexo() + ";" + fechaIConFormato + complementoSircRCD + "\n");
                        }
                    }
                    Escritura.close();

                    if (archivoResultadosInex.exists()) {

                        archivoResultadosInex.renameTo(new File(rutaArchivo + "Ex_" + nombreArchivoInex));
                        File nuevoArchivoResultadosInex = new File(rutaArchivo + nombreArchivoInex);
                        BufferedReader lineaEntrada = new BufferedReader(new FileReader(rutaArchivo + "Ex_" + nombreArchivoInex));
                        String linea;
                        while (lineaEntrada.ready()) {
                            linea = lineaEntrada.readLine();
                            if (linea != nombreArchivoInex) {
                                Escritura = new BufferedWriter(new FileWriter(nuevoArchivoResultadosInex));
                                Escritura.write(linea + "\n");
                                Escritura.close();
                            }
                        }
                        File archivoTemp = new File(rutaArchivo + "Ex_" + nombreArchivoInex);
                        archivoTemp.delete();
                    }
                    contRegisEncontrados = contRegisEncontrados + 1;
                    contRegisInexistentes = contRegisInexistentes - 1;
                    return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
                }
            }
        }
        return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_NO_ENCONTRADO");
    }

    /**
     * <p>Método encargado de realizar la consulta en RCD cuando la clase
     * consulta es igual NSP o NP.</p>
     *
     * @param claseDoc Clase de documento del archivo que se está consultando
     * ("CC", "TI" o "RC").
     * @param tipoConsulta Tipo de consulta que se desea realizar en la búsqueda
     * ("CC", "TI" o "RC").
     * @param primerNom Primer nombre de quien se quiere consultar tomado del
     * archivo de consulta
     * @param segunNom Segundo nombre de quien se quiere consultar tomado del
     * archivo de consulta.
     * @param primerApelli Primer apellido de quien se quiere consultar tomado
     * del archivo de consulta.
     * @param segunApelli Segundo Apellido de quien se quiere consultar tomado
     * del archivo de consulta.
     * @param particula Partícula del nombre (si tiene) de quien se quiere
     * consultar tomado del archivo de consulta.
     * @param camposAdicionales Siglas de los campos adicionales de consulta que
     * tiene el archivo.
     * @param FD Campo adicional Fecha Defunción.
     * @param LD Campo adicional Lugar Defunción.
     * @param nomArchivoConsulta Nombre del Archivo que se esta consulta.
     * @param tipoNombre Parámetro para especificar si la consulta se hace por
     * NSP o por NP.
     * @param dato Registro completo que se está consultando tomado del archivo
     * de consulta.
     * @param FN Campo adicional Fecha Nacimiento.
     * @return El estado en el que se va a encontrar el registro después de la
     * búsqueda en esta tabla.
     */
    public String consultaNombresRCD(String claseDoc, String tipoConsulta, String primerNom, String segunNom, String primerApelli, String segunApelli, String particula, String camposAdicionales, String FD, String LD, String nomArchivoConsulta, String tipoNombre, String dato, String FN) throws IOException {

        String complemento = "";
        String codParticula = codigoParticula(particula);
        String complementoSircRCD = null;
        JpaGenericController<Rcd> daoRcd = new JpaGenericController<Rcd>(Rcd.class);
        JpaGenericController<SircRCD> daoSircRCD = new JpaGenericController<SircRCD>(SircRCD.class);
        DateFormat formatoFecha = new SimpleDateFormat("yyyyMMdd");
        DateFormat mostrarFecha = new SimpleDateFormat("yyyy-MM-dd");

        if (camposAdicionales != null) {
            Date FDconFormato = new Date();
            if (LD != null && FD != null) {
                try {
                    FDconFormato = formatoFecha.parse(FD);
                } catch (ParseException ex) {
                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                }
                String[] Lugar = crearLugar(LD).split(";");
                if (!Lugar[3].toString().equals(PropertyGetter.getConfigProperty("CORREGIMIENTO_NULO_BUSQUEDA"))) {
                    consultaRcd = (Rcd) daoRcd.find("Rcd.findByConsultaEnLoteNombresCompleta", new String[]{"claseDocIdentidadFallecido", "nombre1Fallecido", "nombre2Fallecido", "apellido1Fallecido", "apellido2Fallecido", "fechaDefuncion", "paisDefuncion", "deptoDefuncion", "mpioDefuncion", "corregDefuncion", "particulaFallecido"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, FDconFormato, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]), Integer.valueOf(Lugar[3]), codParticula);
                    consultaSircRCD = (SircRCD) daoSircRCD.findAttribute("SircRCD.findByConsultaEnLoteNombresCompleta", new String[]{"claseDocIdentidadFallecido", "nombre1Fallecido", "nombre2Fallecido", "apellido1Fallecido", "apellido2Fallecido", "fechaDefuncion", "paisDefuncion", "deptoDefuncion", "mpioDefuncion", "corregDefuncion"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, FDconFormato, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]), Integer.valueOf(Lugar[3]));
                } else {
                    consultaRcd = (Rcd) daoRcd.find("Rcd.findByConsultaEnLoteNombresCompletaSinCorreg", new String[]{"claseDocIdentidadFallecido", "nombre1Fallecido", "nombre2Fallecido", "apellido1Fallecido", "apellido2Fallecido", "fechaDefuncion", "paisDefuncion", "deptoDefuncion", "mpioDefuncion", "particulaFallecido"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, FDconFormato, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]), codParticula);
                    consultaSircRCD = (SircRCD) daoSircRCD.findAttribute("SircRCD.findByConsultaEnLoteNombresCompletaSinCorreg", new String[]{"claseDocIdentidadFallecido", "nombre1Fallecido", "nombre2Fallecido", "apellido1Fallecido", "apellido2Fallecido", "fechaDefuncion", "paisDefuncion", "deptoDefuncion", "mpioDefuncion"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, FDconFormato, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]));
                }
            } else {
                if (FD != null) {
                    try {
                        FDconFormato = formatoFecha.parse(FD);
                    } catch (ParseException ex) {
                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    consultaRcd = (Rcd) daoRcd.find("Rcd.findByConsultaEnLoteNombresFD", new String[]{"claseDocIdentidadFallecido", "nombre1Fallecido", "nombre2Fallecido", "apellido1Fallecido", "apellido2Fallecido", "fechaDefuncion", "particulaFallecido"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, FDconFormato, codParticula);
                    consultaSircRCD = (SircRCD) daoSircRCD.find("SircRCD.findByConsultaEnLoteNombresFD", new String[]{"claseDocIdentidadFallecido", "nombre1Fallecido", "nombre2Fallecido", "apellido1Fallecido", "apellido2Fallecido", "fechaDefuncion"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, FDconFormato);
                } else {
                    String[] Lugar = crearLugar(LD).split(";");
                    if (!Lugar[3].toString().equals(PropertyGetter.getConfigProperty("CORREGIMIENTO_NULO_BUSQUEDA"))) {
                        consultaRcd = (Rcd) daoRcd.find("Rcd.findByConsultaEnLoteNombresLD", new String[]{"claseDocIdentidadFallecido", "nombre1Fallecido", "nombre2Fallecido", "apellido1Fallecido", "apellido2Fallecido", "paisDefuncion", "deptoDefuncion", "mpioDefuncion", "corregDefuncion", "particulaFallecido"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]), Integer.valueOf(Lugar[3]), codParticula);
                        consultaSircRCD = (SircRCD) daoSircRCD.find("SircRCD.findByConsultaEnLoteNombresLD", new String[]{"claseDocIdentidadFallecido", "nombre1Fallecido", "nombre2Fallecido", "apellido1Fallecido", "apellido2Fallecido", "paisDefuncion", "deptoDefuncion", "mpioDefuncion", "corregDefuncion"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]), Integer.valueOf(Lugar[3]));
                    } else {
                        consultaRcd = (Rcd) daoRcd.find("Rcd.findByConsultaEnLoteNombresLDSinCorreg", new String[]{"claseDocIdentidadFallecido", "nombre1Fallecido", "nombre2Fallecido", "apellido1Fallecido", "apellido2Fallecido", "paisDefuncion", "deptoDefuncion", "mpioDefuncion", "particulaFallecido"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]), codParticula);
                        consultaSircRCD = (SircRCD) daoSircRCD.find("SircRCD.findByConsultaEnLoteNombresLDSinCorreg", new String[]{"claseDocIdentidadFallecido", "nombre1Fallecido", "nombre2Fallecido", "apellido1Fallecido", "apellido2Fallecido", "paisDefuncion", "deptoDefuncion", "mpioDefuncion"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, Integer.valueOf(Lugar[0]), Short.valueOf(Lugar[1]), Integer.valueOf(Lugar[2]));
                    }
                }
            }
        } else {
            consultaRcd = (Rcd) daoRcd.findAttribute("Rcd.findByConsultaEnLoteNombres", new String[]{"claseDocIdentidadFallecido", "nombre1Fallecido", "nombre2Fallecido", "apellido1Fallecido", "apellido2Fallecido", "particulaFallecido"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, codParticula);
            consultaSircRCD = (SircRCD) daoSircRCD.find("SircRCD.findByConsultaEnLoteNombres", new String[]{"claseDocIdentidadFallecido", "nombre1Fallecido", "nombre2Fallecido", "apellido1Fallecido", "apellido2Fallecido"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli);

        }

        if (estadoDato.equals(PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_EN_PROCESO"))) {
            if (consultaRcd != null || consultaSircRCD != null) {
                if (FechaD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                    String fechaDConFormato;
                    if (consultaRcd != null) {
                        Date date = consultaRcd.getFechaDefuncion();
                        fechaDConFormato = mostrarFecha.format(date);
                    } else {
                        Date dateSircRCD = consultaSircRCD.getFechaDefuncion();
                        fechaDConFormato = mostrarFecha.format(dateSircRCD);
                    }
                    if (LugarD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        String lugarDConFormato;
                        if (consultaRcd != null) {
                            lugarDConFormato = buscarLugar(consultaRcd.getMpioDefuncion().getCodMpio(), consultaRcd.getDeptoDefuncion().getCodDepto(), consultaRcd.getPaisDefuncion().getCodPais());
                            complemento = ";" + fechaDConFormato + ";" + lugarDConFormato;
                        } else {
                            lugarDConFormato = buscarLugar(consultaSircRCD.getMpioDefuncion(), consultaSircRCD.getDeptoDefuncion(), consultaSircRCD.getPaisDefuncion());
                            complementoSircRCD = ";" + fechaDConFormato + ";" + lugarDConFormato;
                        }
                    } else {
                        if (consultaRcd != null) {
                            complemento = ";" + fechaDConFormato;
                        } else {
                            complementoSircRCD = ";" + fechaDConFormato;
                        }
                    }
                } else {
                    if (LugarD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        String lugarDConFormato;
                        if (consultaRcd != null) {
                            lugarDConFormato = buscarLugar(consultaRcd.getMpioDefuncion().getCodMpio(), consultaRcd.getDeptoDefuncion().getCodDepto(), consultaRcd.getPaisDefuncion().getCodPais());
                            complemento = ";" + lugarDConFormato;
                        } else {
                            lugarDConFormato = buscarLugar(consultaSircRCD.getMpioDefuncion(), consultaSircRCD.getDeptoDefuncion(), consultaSircRCD.getPaisDefuncion());
                            complementoSircRCD = ";" + lugarDConFormato;
                        }
                    }
                }
                String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCD") + "." + nombreArchivoResultados[1];
                File archivoResultados = new File(rutaArchivo + nombreArchivo);
                BufferedWriter Escritura = null;
                String fechaIConFormato;
                if (consultaRcd != null) {
                    Date date = consultaRcd.getFechaInscripcion();
                    fechaIConFormato = mostrarFecha.format(date);
                } else {
                    Date dateSircRCD = consultaSircRCD.getFechaInscripcion();
                    fechaIConFormato = mostrarFecha.format(dateSircRCD);
                }
                if (!archivoResultados.exists()) {
                    if (archivoResultados.createNewFile()) {
                        if (nombresArchivosEncontrados == null) {
                            nombresArchivosEncontrados = nombreArchivo;
                        } else {
                            if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                                nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                            }
                        }
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                        if (consultaRcd != null) {
                            if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(tipoNombre)) {
                                Escritura.write(claseDoc + ";" + consultaRcd.getNumDocIdentidadFallecido() + ";" + consultaRcd.getApellido1Fallecido() + ";" + consultaRcd.getApellido2Fallecido() + ";" + consultaRcd.getNombre1Fallecido() + ";" + consultaRcd.getNombre2Fallecido() + ";" + consultaRcd.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                            } else {
                                Escritura.write(claseDoc + ";" + consultaRcd.getNumDocIdentidadFallecido() + ";" + consultaRcd.getApellido1Fallecido() + ";" + consultaRcd.getParticulaFallecido() + ";" + consultaRcd.getApellido2Fallecido() + ";" + consultaRcd.getNombre1Fallecido() + ";" + consultaRcd.getNombre2Fallecido() + ";" + consultaRcd.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                            }
                        } else {
                            Escritura.write(claseDoc + ";" + consultaSircRCD.getNumDocIdentidadFallecido() + ";" + consultaSircRCD.getApellido1Fallecido() + ";" + consultaSircRCD.getApellido2Fallecido() + ";" + consultaSircRCD.getNombre1Fallecido() + ";" + consultaSircRCD.getNombre2Fallecido() + ";" + consultaSircRCD.getSexo() + ";" + fechaIConFormato + complementoSircRCD + "\n");
                        }
                    }
                } else {
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                    if (consultaRcd != null) {
                        if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(tipoNombre)) {
                            Escritura.write(claseDoc + ";" + consultaRcd.getNumDocIdentidadFallecido() + ";" + consultaRcd.getApellido1Fallecido() + ";" + consultaRcd.getApellido2Fallecido() + ";" + consultaRcd.getNombre1Fallecido() + ";" + consultaRcd.getNombre2Fallecido() + ";" + consultaRcd.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                        } else {
                            Escritura.write(claseDoc + ";" + consultaRcd.getNumDocIdentidadFallecido() + ";" + consultaRcd.getApellido1Fallecido() + ";" + consultaRcd.getParticulaFallecido() + ";" + consultaRcd.getApellido2Fallecido() + ";" + consultaRcd.getNombre1Fallecido() + ";" + consultaRcd.getNombre2Fallecido() + ";" + consultaRcd.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                        }
                    } else {
                        Escritura.write(claseDoc + ";" + consultaSircRCD.getNumDocIdentidadFallecido() + ";" + consultaSircRCD.getApellido1Fallecido() + ";" + consultaSircRCD.getApellido2Fallecido() + ";" + consultaSircRCD.getNombre1Fallecido() + ";" + consultaSircRCD.getNombre2Fallecido() + ";" + consultaSircRCD.getSexo() + ";" + fechaIConFormato + complementoSircRCD + "\n");
                    }
                }
                Escritura.close();
                contRegisEncontrados = contRegisEncontrados + 1;
                return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
            } else {
                String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_INEXISTENTES") + "." + nombreArchivoResultados[1];
                File archivoResultados = new File(rutaArchivo + nombreArchivo);
                BufferedWriter Escritura = null;
                if (!archivoResultados.exists()) {
                    if (archivoResultados.createNewFile()) {
                        if (nombreArchivoInexistente == null) {
                            nombreArchivoInexistente = nombreArchivo;
                        }
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                        Escritura.write(dato + "\n");
                    }
                } else {
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                    Escritura.write(dato + "\n");
                }
                Escritura.close();
                contRegisInexistentes = contRegisInexistentes + 1;
                return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_NO_ENCONTRADO");
            }
        } else {
            //paso15 "busqueda en RCM"
            if (FN != null) {
                estadoDato = consultaNombresRCM(claseDoc, tipoConsulta, primerNom, segunNom, primerApelli, segunApelli, camposAdicionales, FN, null, nomArchivoConsulta, tipoNombre, dato);
            } else {
                estadoDato = consultaNombresRCM(claseDoc, tipoConsulta, primerNom, segunNom, primerApelli, segunApelli, camposAdicionales, null, null, nomArchivoConsulta, tipoNombre, dato);
            }
            //
            if (estadoDato.equals(PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO"))) {
                if (consultaRcd != null || consultaSircRCD != null) {
                    if (FechaD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        String fechaDConFormato;
                        if (consultaRcd != null) {
                            Date date = consultaRcd.getFechaDefuncion();
                            fechaDConFormato = mostrarFecha.format(date);
                        } else {
                            Date dateSircRCD = consultaSircRCD.getFechaDefuncion();
                            fechaDConFormato = mostrarFecha.format(dateSircRCD);
                        }
                        if (LugarD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                            String lugarDConFormato;
                            if (consultaRcd != null) {
                                lugarDConFormato = buscarLugar(consultaRcd.getMpioDefuncion().getCodMpio(), consultaRcd.getDeptoDefuncion().getCodDepto(), consultaRcd.getPaisDefuncion().getCodPais());
                                complemento = ";" + fechaDConFormato + ";" + lugarDConFormato;
                            } else {
                                lugarDConFormato = buscarLugar(consultaSircRCD.getMpioDefuncion(), consultaSircRCD.getDeptoDefuncion(), consultaSircRCD.getPaisDefuncion());
                                complementoSircRCD = ";" + fechaDConFormato + ";" + lugarDConFormato;
                            }
                        } else {
                            if (consultaRcd != null) {
                                complemento = ";" + fechaDConFormato;
                            } else {
                                complementoSircRCD = ";" + fechaDConFormato;
                            }
                        }
                    } else {
                        if (LugarD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                            String lugarDConFormato;
                            if (consultaRcd != null) {
                                lugarDConFormato = buscarLugar(consultaRcd.getMpioDefuncion().getCodMpio(), consultaRcd.getDeptoDefuncion().getCodDepto(), consultaRcd.getPaisDefuncion().getCodPais());
                                complemento = ";" + lugarDConFormato;
                            } else {
                                lugarDConFormato = buscarLugar(consultaSircRCD.getMpioDefuncion(), consultaSircRCD.getDeptoDefuncion(), consultaSircRCD.getPaisDefuncion());
                                complementoSircRCD = ";" + lugarDConFormato;
                            }
                        }
                    }
                    String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                    String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCD") + "." + nombreArchivoResultados[1];
                    File archivoResultados = new File(rutaArchivo + nombreArchivo);
                    BufferedWriter Escritura = null;
                    String fechaIConFormato;
                    if (consultaRcd != null) {
                        Date date = consultaRcd.getFechaInscripcion();
                        fechaIConFormato = mostrarFecha.format(date);
                    } else {
                        Date dateSircRCD = consultaSircRCD.getFechaInscripcion();
                        fechaIConFormato = mostrarFecha.format(dateSircRCD);
                    }
                    if (!archivoResultados.exists()) {
                        if (archivoResultados.createNewFile()) {
                            if (nombresArchivosEncontrados == null) {
                                nombresArchivosEncontrados = nombreArchivo;
                            } else {
                                if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                                    nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                                }
                            }
                            Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                            if (consultaRcd != null) {
                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(tipoNombre)) {
                                    Escritura.write(claseDoc + ";" + consultaRcd.getNumDocIdentidadFallecido() + ";" + consultaRcd.getApellido1Fallecido() + ";" + consultaRcd.getApellido2Fallecido() + ";" + consultaRcd.getNombre1Fallecido() + ";" + consultaRcd.getNombre2Fallecido() + ";" + consultaRcd.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                                } else {
                                    Escritura.write(claseDoc + ";" + consultaRcd.getNumDocIdentidadFallecido() + ";" + consultaRcd.getApellido1Fallecido() + ";" + consultaRcd.getParticulaFallecido() + ";" + consultaRcd.getApellido2Fallecido() + ";" + consultaRcd.getNombre1Fallecido() + ";" + consultaRcd.getNombre2Fallecido() + ";" + consultaRcd.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                                }
                            } else {
                                Escritura.write(claseDoc + ";" + consultaSircRCD.getNumDocIdentidadFallecido() + ";" + consultaSircRCD.getApellido1Fallecido() + ";" + consultaSircRCD.getApellido2Fallecido() + ";" + consultaSircRCD.getNombre1Fallecido() + ";" + consultaSircRCD.getNombre2Fallecido() + ";" + consultaSircRCD.getSexo() + ";" + fechaIConFormato + complementoSircRCD + "\n");
                            }
                        }
                    } else {
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                        if (consultaRcd != null) {
                            if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(tipoNombre)) {
                                Escritura.write(claseDoc + ";" + consultaRcd.getNumDocIdentidadFallecido() + ";" + consultaRcd.getApellido1Fallecido() + ";" + consultaRcd.getApellido2Fallecido() + ";" + consultaRcd.getNombre1Fallecido() + ";" + consultaRcd.getNombre2Fallecido() + ";" + consultaRcd.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                            } else {
                                Escritura.write(claseDoc + ";" + consultaRcd.getNumDocIdentidadFallecido() + ";" + consultaRcd.getApellido1Fallecido() + ";" + consultaRcd.getParticulaFallecido() + ";" + consultaRcd.getApellido2Fallecido() + ";" + consultaRcd.getNombre1Fallecido() + ";" + consultaRcd.getNombre2Fallecido() + ";" + consultaRcd.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                            }
                        } else {
                            Escritura.write(claseDoc + ";" + consultaSircRCD.getNumDocIdentidadFallecido() + ";" + consultaSircRCD.getApellido1Fallecido() + ";" + consultaSircRCD.getApellido2Fallecido() + ";" + consultaSircRCD.getNombre1Fallecido() + ";" + consultaSircRCD.getNombre2Fallecido() + ";" + consultaSircRCD.getSexo() + ";" + fechaIConFormato + complementoSircRCD + "\n");
                        }
                    }
                    Escritura.close();
                    return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
                }
            } else {
                if (consultaRcd != null || consultaSircRCD != null) {
                    if (FechaD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        String fechaDConFormato;
                        if (consultaRcd != null) {
                            Date date = consultaRcd.getFechaDefuncion();
                            fechaDConFormato = mostrarFecha.format(date);
                        } else {
                            Date dateSircRCD = consultaSircRCD.getFechaDefuncion();
                            fechaDConFormato = mostrarFecha.format(dateSircRCD);
                        }
                        if (LugarD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                            String lugarDConFormato;
                            if (consultaRcd != null) {
                                lugarDConFormato = buscarLugar(consultaRcd.getMpioDefuncion().getCodMpio(), consultaRcd.getDeptoDefuncion().getCodDepto(), consultaRcd.getPaisDefuncion().getCodPais());
                                complemento = ";" + fechaDConFormato + ";" + lugarDConFormato;
                            } else {
                                lugarDConFormato = buscarLugar(consultaSircRCD.getMpioDefuncion(), consultaSircRCD.getDeptoDefuncion(), consultaSircRCD.getPaisDefuncion());
                                complementoSircRCD = ";" + fechaDConFormato + ";" + lugarDConFormato;
                            }
                        } else {
                            if (consultaRcd != null) {
                                complemento = ";" + fechaDConFormato;
                            } else {
                                complementoSircRCD = ";" + fechaDConFormato;
                            }
                        }
                    } else {
                        if (LugarD.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                            String lugarDConFormato;
                            if (consultaRcd != null) {
                                lugarDConFormato = buscarLugar(consultaRcd.getMpioDefuncion().getCodMpio(), consultaRcd.getDeptoDefuncion().getCodDepto(), consultaRcd.getPaisDefuncion().getCodPais());
                                complemento = ";" + lugarDConFormato;
                            } else {
                                lugarDConFormato = buscarLugar(consultaSircRCD.getMpioDefuncion(), consultaSircRCD.getDeptoDefuncion(), consultaSircRCD.getPaisDefuncion());
                                complementoSircRCD = ";" + lugarDConFormato;
                            }
                        }
                    }
                    String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                    String nombreArchivoInex = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_INEXISTENTES") + "." + nombreArchivoResultados[1];
                    String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCD") + "." + nombreArchivoResultados[1];
                    File archivoResultadosInex = new File(rutaArchivo + nombreArchivoInex);
                    File archivoResultados = new File(rutaArchivo + nombreArchivo);
                    BufferedWriter Escritura = null;
                    String fechaIConFormato;
                    if (consultaRcd != null) {
                        Date date = consultaRcd.getFechaInscripcion();
                        fechaIConFormato = mostrarFecha.format(date);
                    } else {
                        Date dateSircRCD = consultaSircRCD.getFechaInscripcion();
                        fechaIConFormato = mostrarFecha.format(dateSircRCD);
                    }
                    if (!archivoResultados.exists()) {
                        if (archivoResultados.createNewFile()) {
                            if (nombresArchivosEncontrados == null) {
                                nombresArchivosEncontrados = nombreArchivo;
                            } else {
                                if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                                    nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                                }
                            }
                            Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                            if (consultaRcd != null) {
                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(tipoNombre)) {
                                    Escritura.write(claseDoc + ";" + consultaRcd.getNumDocIdentidadFallecido() + ";" + consultaRcd.getApellido1Fallecido() + ";" + consultaRcd.getApellido2Fallecido() + ";" + consultaRcd.getNombre1Fallecido() + ";" + consultaRcd.getNombre2Fallecido() + ";" + consultaRcd.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                                } else {
                                    Escritura.write(claseDoc + ";" + consultaRcd.getNumDocIdentidadFallecido() + ";" + consultaRcd.getApellido1Fallecido() + ";" + consultaRcd.getParticulaFallecido() + ";" + consultaRcd.getApellido2Fallecido() + ";" + consultaRcd.getNombre1Fallecido() + ";" + consultaRcd.getNombre2Fallecido() + ";" + consultaRcd.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                                }
                            } else {
                                Escritura.write(claseDoc + ";" + consultaSircRCD.getNumDocIdentidadFallecido() + ";" + consultaSircRCD.getApellido1Fallecido() + ";" + consultaSircRCD.getApellido2Fallecido() + ";" + consultaSircRCD.getNombre1Fallecido() + ";" + consultaSircRCD.getNombre2Fallecido() + ";" + consultaSircRCD.getSexo() + ";" + fechaIConFormato + complementoSircRCD + "\n");
                            }
                        }
                    } else {
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                        if (consultaRcd != null) {
                            if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(tipoNombre)) {
                                Escritura.write(claseDoc + ";" + consultaRcd.getNumDocIdentidadFallecido() + ";" + consultaRcd.getApellido1Fallecido() + ";" + consultaRcd.getApellido2Fallecido() + ";" + consultaRcd.getNombre1Fallecido() + ";" + consultaRcd.getNombre2Fallecido() + ";" + consultaRcd.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                            } else {
                                Escritura.write(claseDoc + ";" + consultaRcd.getNumDocIdentidadFallecido() + ";" + consultaRcd.getApellido1Fallecido() + ";" + consultaRcd.getParticulaFallecido() + ";" + consultaRcd.getApellido2Fallecido() + ";" + consultaRcd.getNombre1Fallecido() + ";" + consultaRcd.getNombre2Fallecido() + ";" + consultaRcd.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                            }
                        } else {
                            Escritura.write(claseDoc + ";" + consultaSircRCD.getNumDocIdentidadFallecido() + ";" + consultaSircRCD.getApellido1Fallecido() + ";" + consultaSircRCD.getApellido2Fallecido() + ";" + consultaSircRCD.getNombre1Fallecido() + ";" + consultaSircRCD.getNombre2Fallecido() + ";" + consultaSircRCD.getSexo() + ";" + fechaIConFormato + complementoSircRCD + "\n");
                        }
                    }
                    Escritura.close();
                    if (archivoResultadosInex.exists()) {

                        archivoResultadosInex.renameTo(new File(rutaArchivo + "Ex_" + nombreArchivoInex));
                        File nuevoArchivoResultadosInex = new File(rutaArchivo + nombreArchivoInex);
                        BufferedReader lineaEntrada = new BufferedReader(new FileReader(rutaArchivo + "Ex_" + nombreArchivoInex));
                        String linea;
                        while (lineaEntrada.ready()) {
                            linea = lineaEntrada.readLine();
                            if (linea != nombreArchivoInex) {
                                Escritura = new BufferedWriter(new FileWriter(nuevoArchivoResultadosInex));
                                Escritura.write(linea + "\n");
                                Escritura.close();
                            }
                        }
                        File archivoTemp = new File(rutaArchivo + "Ex_" + nombreArchivoInex);
                        archivoTemp.delete();
                    }
                    contRegisEncontrados = contRegisEncontrados + 1;
                    contRegisInexistentes = contRegisInexistentes - 1;
                    return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
                }
            }
        }
        return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_NO_ENCONTRADO");
    }

    /**
     * <p>Método encargado de realizar la consulta en RCN cuando la clase
     * consulta es igual DOCUMENTO.</p>
     *
     * @param claseDoc Clase de documento del archivo que se está consultando.
     * @param tipoConsulta Tipo de consulta que se desea realizar en la
     * búsqueda.
     * @param numDocumen Numero de documentó de quien se quiere consultar tomado
     * del archivo de consulta.
     * @param nomArchivoConsulta Nombre del Archivo que se esta consulta.
     * @param camposAdicionales Siglas de los campos adicionales de consulta que
     * tiene el archivo.
     * @param FN Campo adicional Fecha nacimiento.
     * @param LN Campo adicional Lugar Nacimiento.
     * @param dato Registro completo que se está consultando tomado del archivo
     * de consulta.
     * @return El estado en el que se va a encontrar el registro después de la
     * búsqueda en esta tabla.
     */
    public String consultaDocumentoRCN(String claseDoc, String tipoConsulta, String numDocumen, String nomArchivoConsulta, String camposAdicionales, String FN, String LN, String dato) throws IOException {

        String complemento = null;
        String complementoSircRCN = null;
        JpaGenericController<Rcn> daoRcn = new JpaGenericController<Rcn>(Rcn.class);
        JpaGenericController<SircRCNNuip> daoSircRCNNuip = new JpaGenericController<SircRCNNuip>(SircRCNNuip.class);
        DateFormat formatoFecha = new SimpleDateFormat("yyyyMMdd");
        DateFormat mostrarFecha = new SimpleDateFormat("yyyy-MM-dd");

        if (camposAdicionales != null) {
            Date FNconFormato = new Date();
            if (LN != null && FN != null) {
                try {
                    FNconFormato = formatoFecha.parse(FN);
                } catch (ParseException ex) {
                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                }
                String[] Lugar = crearLugar(LN).split(";");
                if (!Lugar[3].toString().equals(PropertyGetter.getConfigProperty("CORREGIMIENTO_NULO_BUSQUEDA"))) {
                    consultaRcn = (Rcn) daoRcn.find("Rcn.findByConsultaEnLoteDocumentoCompleta", new String[]{"claseDocIdentidadInscrito", "numeroDocIdentidadInscrito", "fechaNacimientoInscrito", "paisNacimientoInscrito", "deptoNacimientoInscrito", "mpioNacimientoInscrito", "corregNacimientoInscrito"}, claseDoc, numDocumen, FNconFormato, Lugar[0], Lugar[1], Lugar[2], Lugar[3]);
                    consultaSircRCN = (SircRCNNuip) daoSircRCNNuip.find("SircRCNNuip.findByConsultaEnLoteDocumentoCompleta", new String[]{"claseDoc", "nUIPNumerico", "fechaNacimiento", "paisNacimiento", "deptoNacimiento", "mpioNacimiento", "corregNacimiento"}, claseDoc, numDocumen, FNconFormato, Lugar[0], Lugar[1], Lugar[2], Lugar[3]);
                }else{
                    consultaRcn = (Rcn) daoRcn.find("Rcn.findByConsultaEnLoteDocumentoCompletaSinCorreg", new String[]{"claseDocIdentidadInscrito", "numeroDocIdentidadInscrito", "fechaNacimientoInscrito", "paisNacimientoInscrito", "deptoNacimientoInscrito", "mpioNacimientoInscrito"}, claseDoc, numDocumen, FNconFormato, Lugar[0], Lugar[1], Lugar[2]);
                    consultaSircRCN = (SircRCNNuip) daoSircRCNNuip.find("SircRCNNuip.findByConsultaEnLoteDocumentoCompletaSinCorreg", new String[]{"claseDoc", "nUIPNumerico", "fechaNacimiento", "paisNacimiento", "deptoNacimiento", "mpioNacimiento"}, claseDoc, numDocumen, FNconFormato, Lugar[0], Lugar[1], Lugar[2]);
                }
            } else {
                if (FN != null) {
                    try {
                        FNconFormato = formatoFecha.parse(FN);
                    } catch (ParseException ex) {
                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    consultaRcn = (Rcn) daoRcn.find("Rcn.findByConsultaEnLoteDocumentoFN", new String[]{"claseDocIdentidadInscrito", "numeroDocIdentidadInscrito", "fechaNacimientoInscrito"}, claseDoc, numDocumen, FNconFormato);
                    consultaSircRCN = (SircRCNNuip) daoSircRCNNuip.find("SircRCNNuip.findByConsultaEnLoteDocumentoFN", new String[]{"claseDoc", "nUIPNumerico", "fechaNacimiento"}, claseDoc, numDocumen, FNconFormato);
                } else {
                    String[] Lugar = crearLugar(LN).split(";");
                    if (!Lugar[3].toString().equals(PropertyGetter.getConfigProperty("CORREGIMIENTO_NULO_BUSQUEDA"))) {
                        consultaRcn = (Rcn) daoRcn.find("Rcn.findByConsultaEnLoteDocumentoLN", new String[]{"claseDocIdentidadInscrito", "numeroDocIdentidadInscrito", "paisNacimientoInscrito", "deptoNacimientoInscrito", "mpioNacimientoInscrito", "corregNacimientoInscrito"}, claseDoc, numDocumen, Lugar[0], Lugar[1], Lugar[2], Lugar[3]);
                        consultaSircRCN = (SircRCNNuip) daoSircRCNNuip.find("SircRCNNuip.findByConsultaEnLoteDocumentoLN", new String[]{"claseDoc", "nUIPNumerico", "paisNacimiento", "deptoNacimiento", "mpioNacimiento", "corregNacimiento"}, claseDoc, numDocumen, Lugar[0], Lugar[1], Lugar[2], Lugar[3]);
                    }else{
                        consultaRcn = (Rcn) daoRcn.find("Rcn.findByConsultaEnLoteDocumentoLNSinCorreg", new String[]{"claseDocIdentidadInscrito", "numeroDocIdentidadInscrito", "paisNacimientoInscrito", "deptoNacimientoInscrito", "mpioNacimientoInscrito"}, claseDoc, numDocumen, Lugar[0], Lugar[1], Lugar[2]);
                        consultaSircRCN = (SircRCNNuip) daoSircRCNNuip.find("SircRCNNuip.findByConsultaEnLoteDocumentoLNSinCorreg", new String[]{"claseDoc", "nUIPNumerico", "paisNacimiento", "deptoNacimiento", "mpioNacimiento"}, claseDoc, numDocumen, Lugar[0], Lugar[1], Lugar[2]);
                    }
                }
            }
        } else {
            consultaRcn = (Rcn) daoRcn.findAttribute("Rcn.findByConsultaEnLoteDocumento", new String[]{"claseDocIdentidadInscrito", "numeroDocIdentidadInscrito"}, claseDoc, numDocumen);
            consultaSircRCN = (SircRCNNuip) daoSircRCNNuip.findAttribute("SircRCNNuip.findByConsultaEnLoteDocumento", new String[]{"claseDoc", "nUIPNumerico"}, claseDoc, numDocumen);
        }

        if (estadoDato.equals(PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_EN_PROCESO"))) {
            if (consultaRcn != null || consultaSircRCN != null) {
                String fechaNConFormato;
                String lugarNConFormato;
                if (FechaN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                    if (consultaRcn != null) {
                        Date date = consultaRcn.getFechaNacimientoInscrito();
                        fechaNConFormato = mostrarFecha.format(date);
                    } else {
                        Date dateSircRCN = consultaSircRCN.getFechaNacimiento();
                        fechaNConFormato = mostrarFecha.format(dateSircRCN);
                    }
                    if (LugarN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        if (consultaRcn != null) {
                            lugarNConFormato = buscarLugar(consultaRcn.getMpioNacimientoInscrito().getCodMpio(), consultaRcn.getDeptoNacimientoInscrito().getCodDepto(), consultaRcn.getPaisNacimientoInscrito().getCodPais());
                            complemento = ";" + fechaNConFormato + ";" + lugarNConFormato;
                        } else {
                            lugarNConFormato = buscarLugar(consultaSircRCN.getMpioNacimiento(), consultaSircRCN.getDeptoNacimiento(), consultaSircRCN.getPaisNacimiento());
                            complementoSircRCN = ";" + fechaNConFormato + ";" + lugarNConFormato;
                        }
                    } else {
                        complemento = ";" + fechaNConFormato;
                        complementoSircRCN = ";" + fechaNConFormato;
                    }
                } else {
                    if (LugarN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        if (consultaRcn != null) {
                            lugarNConFormato = buscarLugar(consultaRcn.getMpioNacimientoInscrito().getCodMpio(), consultaRcn.getDeptoNacimientoInscrito().getCodDepto(), consultaRcn.getPaisNacimientoInscrito().getCodPais());
                            complemento = ";" + lugarNConFormato;
                        } else {
                            lugarNConFormato = buscarLugar(consultaSircRCN.getMpioNacimiento(), consultaSircRCN.getDeptoNacimiento(), consultaSircRCN.getPaisNacimiento());
                            complementoSircRCN = ";" + lugarNConFormato;
                        }
                    }
                }

                String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCN") + "." + nombreArchivoResultados[1];
                File archivoResultados = new File(rutaArchivo + nombreArchivo);
                BufferedWriter Escritura = null;
                String fechaIConFormato;
                if (consultaRcn != null) {
                    Date date = consultaRcn.getFechaInscripcion();
                    fechaIConFormato = mostrarFecha.format(date);
                } else {
                    Date dateSircRCN = consultaSircRCN.getFechaInscripcion();
                    fechaIConFormato = mostrarFecha.format(dateSircRCN);
                }
                if (!archivoResultados.exists()) {
                    if (archivoResultados.createNewFile()) {
                        if (nombresArchivosEncontrados == null) {
                            nombresArchivosEncontrados = nombreArchivo;
                        } else {
                            if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                                nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                            }
                        }
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                        if (consultaRcn != null) {
                            Escritura.write(claseDoc + ";" + numDocumen + ";" + consultaRcn.getPrimerApellidoInscrito() + ";" + consultaRcn.getSegundoApellidoInscrito() + ";" + consultaRcn.getPrimerNombreInscrito() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcn.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                        } else {
                            Escritura.write(claseDoc + ";" + numDocumen + ";" + consultaSircRCN.getApellido1() + ";" + consultaSircRCN.getApellido2() + ";" + consultaSircRCN.getNombre1() + ";" + consultaSircRCN.getNombre2() + ";" + consultaSircRCN.getSexo() + ";" + fechaIConFormato + complementoSircRCN + "\n");
                        }
                    }
                } else {
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                    if (consultaRcn != null) {
                        Escritura.write(claseDoc + ";" + numDocumen + ";" + consultaRcn.getPrimerApellidoInscrito() + ";" + consultaRcn.getSegundoApellidoInscrito() + ";" + consultaRcn.getPrimerNombreInscrito() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcn.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                    } else {
                        Escritura.write(claseDoc + ";" + numDocumen + ";" + consultaSircRCN.getApellido1() + ";" + consultaSircRCN.getApellido2() + ";" + consultaSircRCN.getNombre1() + ";" + consultaSircRCN.getNombre2() + ";" + consultaSircRCN.getSexo() + ";" + fechaIConFormato + complementoSircRCN + "\n");
                    }
                }
                Escritura.close();
                contRegisEncontrados = contRegisEncontrados + 1;
                return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
            } else {
                String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_INEXISTENTES") + "." + nombreArchivoResultados[1];
                File archivoResultados = new File(rutaArchivo + nombreArchivo);
                BufferedWriter Escritura = null;
                if (!archivoResultados.exists()) {
                    if (archivoResultados.createNewFile()) {
                        if (nombreArchivoInexistente == null) {
                            nombreArchivoInexistente = nombreArchivo;
                        }
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                        Escritura.write(dato + "\n");
                    }
                } else {
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                    Escritura.write(dato + "\n");
                }
                Escritura.close();
                contRegisInexistentes = contRegisInexistentes + 1;
                return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_NO_ENCONTRADO");
            }
        } else {
            if (estadoDato.equals(PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO"))) {
                if (consultaRcn != null || consultaSircRCN != null) {

                    String fechaNConFormato;
                    String lugarNConFormato;
                    if (FechaN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        if (consultaRcn != null) {
                            Date date = consultaRcn.getFechaNacimientoInscrito();
                            fechaNConFormato = mostrarFecha.format(date);
                        } else {
                            Date dateSircRCN = consultaSircRCN.getFechaNacimiento();
                            fechaNConFormato = mostrarFecha.format(dateSircRCN);
                        }
                        if (LugarN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                            if (consultaRcn != null) {
                                lugarNConFormato = buscarLugar(consultaRcn.getMpioNacimientoInscrito().getCodMpio(), consultaRcn.getDeptoNacimientoInscrito().getCodDepto(), consultaRcn.getPaisNacimientoInscrito().getCodPais());
                                complemento = ";" + fechaNConFormato + ";" + lugarNConFormato;
                            } else {
                                lugarNConFormato = buscarLugar(consultaSircRCN.getMpioNacimiento(), consultaSircRCN.getDeptoNacimiento(), consultaSircRCN.getPaisNacimiento());
                                complementoSircRCN = ";" + fechaNConFormato + ";" + lugarNConFormato;
                            }
                        } else {
                            complemento = ";" + fechaNConFormato;
                            complementoSircRCN = ";" + fechaNConFormato;
                        }
                    } else {
                        if (LugarN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                            if (consultaRcn != null) {
                                lugarNConFormato = buscarLugar(consultaRcn.getMpioNacimientoInscrito().getCodMpio(), consultaRcn.getDeptoNacimientoInscrito().getCodDepto(), consultaRcn.getPaisNacimientoInscrito().getCodPais());
                                complemento = ";" + lugarNConFormato;
                            } else {
                                lugarNConFormato = buscarLugar(consultaSircRCN.getMpioNacimiento(), consultaSircRCN.getDeptoNacimiento(), consultaSircRCN.getPaisNacimiento());
                                complementoSircRCN = ";" + lugarNConFormato;
                            }
                        }
                    }
                    String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                    String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCN") + "." + nombreArchivoResultados[1];
                    File archivoResultados = new File(rutaArchivo + nombreArchivo);
                    BufferedWriter Escritura = null;
                    String fechaIConFormato;
                    if (consultaRcn != null) {
                        Date date = consultaRcn.getFechaInscripcion();
                        fechaIConFormato = mostrarFecha.format(date);
                    } else {
                        Date dateSircRCN = consultaSircRCN.getFechaInscripcion();
                        fechaIConFormato = mostrarFecha.format(dateSircRCN);
                    }
                    if (!archivoResultados.exists()) {
                        if (archivoResultados.createNewFile()) {
                            if (nombresArchivosEncontrados == null) {
                                nombresArchivosEncontrados = nombreArchivo;
                            } else {
                                if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                                    nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                                }
                            }
                            Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                            if (consultaRcn != null) {
                                Escritura.write(claseDoc + ";" + numDocumen + ";" + consultaRcn.getPrimerApellidoInscrito() + ";" + consultaRcn.getSegundoApellidoInscrito() + ";" + consultaRcn.getPrimerNombreInscrito() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcn.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                            } else {
                                Escritura.write(claseDoc + ";" + numDocumen + ";" + consultaSircRCN.getApellido1() + ";" + consultaSircRCN.getApellido2() + ";" + consultaSircRCN.getNombre1() + ";" + consultaSircRCN.getNombre2() + ";" + consultaSircRCN.getSexo() + ";" + fechaIConFormato + complementoSircRCN + "\n");
                            }
                        }
                    } else {
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                        if (consultaRcn != null) {
                            Escritura.write(claseDoc + ";" + numDocumen + ";" + consultaRcn.getPrimerApellidoInscrito() + ";" + consultaRcn.getSegundoApellidoInscrito() + ";" + consultaRcn.getPrimerNombreInscrito() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcn.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                        } else {
                            Escritura.write(claseDoc + ";" + numDocumen + ";" + consultaSircRCN.getApellido1() + ";" + consultaSircRCN.getApellido2() + ";" + consultaSircRCN.getNombre1() + ";" + consultaSircRCN.getNombre2() + ";" + consultaSircRCN.getSexo() + ";" + fechaIConFormato + complementoSircRCN + "\n");
                        }
                    }
                    Escritura.close();
                    return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
                }
            } else {
                if (consultaRcn != null || consultaSircRCN != null) {

                    String fechaNConFormato;
                    String lugarNConFormato;
                    if (FechaN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICION)ALES"))) {
                        if (consultaRcn != null) {
                            Date date = consultaRcn.getFechaNacimientoInscrito();
                            fechaNConFormato = mostrarFecha.format(date);
                        } else {
                            Date dateSircRCN = consultaSircRCN.getFechaNacimiento();
                            fechaNConFormato = mostrarFecha.format(dateSircRCN);
                        }
                        if (LugarN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                            if (consultaRcn != null) {
                                lugarNConFormato = buscarLugar(consultaRcn.getMpioNacimientoInscrito().getCodMpio(), consultaRcn.getDeptoNacimientoInscrito().getCodDepto(), consultaRcn.getPaisNacimientoInscrito().getCodPais());
                                complemento = ";" + fechaNConFormato + ";" + lugarNConFormato;
                            } else {
                                lugarNConFormato = buscarLugar(consultaSircRCN.getMpioNacimiento(), consultaSircRCN.getDeptoNacimiento(), consultaSircRCN.getPaisNacimiento());
                                complementoSircRCN = ";" + fechaNConFormato + ";" + lugarNConFormato;
                            }
                        } else {
                            complemento = ";" + fechaNConFormato;
                            complementoSircRCN = ";" + fechaNConFormato;
                        }
                    } else {
                        if (LugarN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                            if (consultaRcn != null) {
                                lugarNConFormato = buscarLugar(consultaRcn.getMpioNacimientoInscrito().getCodMpio(), consultaRcn.getDeptoNacimientoInscrito().getCodDepto(), consultaRcn.getPaisNacimientoInscrito().getCodPais());
                                complemento = ";" + lugarNConFormato;
                            } else {
                                lugarNConFormato = buscarLugar(consultaSircRCN.getMpioNacimiento(), consultaSircRCN.getDeptoNacimiento(), consultaSircRCN.getPaisNacimiento());
                                complementoSircRCN = ";" + lugarNConFormato;
                            }
                        }
                    }

                    String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                    String nombreArchivoInex = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_INEXISTENTES") + "." + nombreArchivoResultados[1];
                    String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCN") + "." + nombreArchivoResultados[1];
                    File archivoResultadosInex = new File(rutaArchivo + nombreArchivoInex);
                    File archivoResultados = new File(rutaArchivo + nombreArchivo);
                    BufferedWriter Escritura = null;
                    String fechaIConFormato;
                    if (consultaRcn != null) {
                        Date date = consultaRcn.getFechaInscripcion();
                        fechaIConFormato = mostrarFecha.format(date);
                    } else {
                        Date dateSircRCN = consultaSircRCN.getFechaInscripcion();
                        fechaIConFormato = mostrarFecha.format(dateSircRCN);
                    }
                    if (!archivoResultados.exists()) {
                        if (archivoResultados.createNewFile()) {
                            if (nombresArchivosEncontrados == null) {
                                nombresArchivosEncontrados = nombreArchivo;
                            } else {
                                if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                                    nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                                }
                            }
                            Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                            if (consultaRcd != null) {
                                Escritura.write(claseDoc + ";" + numDocumen + ";" + consultaRcn.getPrimerApellidoInscrito() + ";" + consultaRcn.getSegundoApellidoInscrito() + ";" + consultaRcn.getPrimerNombreInscrito() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcn.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                            } else {
                                Escritura.write(claseDoc + ";" + numDocumen + ";" + consultaSircRCN.getApellido1() + ";" + consultaSircRCN.getApellido2() + ";" + consultaSircRCN.getNombre1() + ";" + consultaSircRCN.getNombre2() + ";" + consultaSircRCN.getSexo() + ";" + fechaIConFormato + complementoSircRCN + "\n");
                            }
                        }
                    } else {
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                        if (consultaRcd != null) {
                            Escritura.write(claseDoc + ";" + numDocumen + ";" + consultaRcn.getPrimerApellidoInscrito() + ";" + consultaRcn.getSegundoApellidoInscrito() + ";" + consultaRcn.getPrimerNombreInscrito() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcn.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                        } else {
                            Escritura.write(claseDoc + ";" + numDocumen + ";" + consultaSircRCN.getApellido1() + ";" + consultaSircRCN.getApellido2() + ";" + consultaSircRCN.getNombre1() + ";" + consultaSircRCN.getNombre2() + ";" + consultaSircRCN.getSexo() + ";" + fechaIConFormato + complementoSircRCN + "\n");
                        }
                    }
                    Escritura.close();
                    if (archivoResultadosInex.exists()) {

                        archivoResultadosInex.renameTo(new File(rutaArchivo + "Ex_" + nombreArchivoInex));
                        File nuevoArchivoResultadosInex = new File(rutaArchivo + nombreArchivoInex);
                        BufferedReader lineaEntrada = new BufferedReader(new FileReader(rutaArchivo + "Ex_" + nombreArchivoInex));
                        String linea;
                        while (lineaEntrada.ready()) {
                            linea = lineaEntrada.readLine();
                            if (linea != nombreArchivoInex) {
                                Escritura = new BufferedWriter(new FileWriter(nuevoArchivoResultadosInex));
                                Escritura.write(linea + "\n");
                                Escritura.close();
                            }
                        }
                        File archivoTemp = new File(rutaArchivo + "Ex_" + nombreArchivoInex);
                        archivoTemp.delete();
                    }
                    contRegisEncontrados = contRegisEncontrados + 1;
                    contRegisInexistentes = contRegisInexistentes - 1;
                    return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
                }
            }
        }
        return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_NO_ENCONTRADO");
    }

    /**
     * <p>Método encargado de realizar la consulta en RCN cuando la clase
     * consulta es igual NSP o NP.</p>
     *
     * @param claseDoc Clase de documento del archivo que se está consultando.
     * @param tipoConsulta Tipo de consulta que se desea realizar en la
     * búsqueda.
     * @param primerNom Primer nombre de quien se quiere consultar tomado del
     * archivo de consulta
     * @param segunNom Segundo nombre de quien se quiere consultar tomado del
     * archivo de consulta.
     * @param primerApelli Primer apellido de quien se quiere consultar tomado
     * del archivo de consulta.
     * @param segunApelli Segundo Apellido de quien se quiere consultar tomado
     * del archivo de consulta.
     * @param particula Partícula del nombre (si tiene) de quien se quiere
     * consultar tomado del archivo de consulta.
     * @param camposAdicionales Siglas de los campos adicionales de consulta que
     * tiene el archivo.
     * @param FN Campo adicional Fecha Nacimiento.
     * @param LN Campo adicional Lugar Nacimiento.
     * @param nomArchivoConsulta Nombre del Archivo que se esta consulta.
     * @param tipoNombre Parámetro para especificar si la consulta se hace por
     * NSP o por NP.
     * @param dato Registro completo que se está consultando tomado del archivo
     * de consulta.
     * @return El estado en el que se va a encontrar el registro después de la
     * búsqueda en esta tabla.
     */
    public String consultaNombresRCN(String claseDoc, String tipoConsulta, String primerNom, String segunNom, String primerApelli, String segunApelli, String particula, String camposAdicionales, String FN, String LN, String nomArchivoConsulta, String tipoNombre, String dato) throws IOException {

        String complemento = "";
        String codParticula = codigoParticula(particula);
        String complementoSircRCN = null;
        JpaGenericController<Rcn> daoRcn = new JpaGenericController<Rcn>(Rcn.class);
        JpaGenericController<SircRCNNuip> daoSircRCN = new JpaGenericController<SircRCNNuip>(SircRCNNuip.class);
        DateFormat formatoFecha = new SimpleDateFormat("yyyyMMdd");
        DateFormat mostrarFecha = new SimpleDateFormat("yyyy-MM-dd");

        if (camposAdicionales != null) {
            Date FNconFormato = new Date();
            if (LN != null && FN != null) {
                try {
                    FNconFormato = formatoFecha.parse(FN);
                } catch (ParseException ex) {
                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                }
                String[] Lugar = crearLugar(LN).split(";");
                if (!Lugar[3].toString().equals(PropertyGetter.getConfigProperty("CORREGIMIENTO_NULO_BUSQUEDA"))) {
                    consultaRcn = (Rcn) daoRcn.find("Rcn.findByConsultaEnLoteNombresCompleta", new String[]{"claseDocIdentidadInscrito", "primerNombreInscrito", "segundoNombreInscrito", "primerApellidoInscrito", "segundoApellidoInscrito", "fechaNacimientoInscrito", "paisNacimientoInscrito", "deptoNacimientoInscrito", "mpioNacimientoInscrito", "corregNacimientoInscrito", "particulaInscrito"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, FNconFormato, Lugar[0], Lugar[1], Lugar[2], Lugar[3], codParticula);
                    consultaSircRCN = (SircRCNNuip) daoSircRCN.find("SircRCNNuip.findByConsultaEnLoteNombresCompleta", new String[]{"claseDoc", "nombre1", "nombre2", "apellido1", "apellido2", "fechaNacimiento", "paisNacimiento", "deptoNacimiento", "mpioNacimiento", "corregNacimiento"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, FNconFormato, Lugar[0], Lugar[1], Lugar[2], Lugar[3]);
                }else{
                    consultaRcn = (Rcn) daoRcn.find("Rcn.findByConsultaEnLoteNombresCompletaSinCorreg", new String[]{"claseDocIdentidadInscrito", "primerNombreInscrito", "segundoNombreInscrito", "primerApellidoInscrito", "segundoApellidoInscrito", "fechaNacimientoInscrito", "paisNacimientoInscrito", "deptoNacimientoInscrito", "mpioNacimientoInscrito", "particulaInscrito"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, FNconFormato, Lugar[0], Lugar[1], Lugar[2], codParticula);
                    consultaSircRCN = (SircRCNNuip) daoSircRCN.find("SircRCNNuip.findByConsultaEnLoteNombresCompletaSinCorreg", new String[]{"claseDoc", "nombre1", "nombre2", "apellido1", "apellido2", "fechaNacimiento", "paisNacimiento", "deptoNacimiento", "mpioNacimiento"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, FNconFormato, Lugar[0], Lugar[1], Lugar[2]);
                }
            } else {
                if (FN != null) {
                    try {
                        FNconFormato = formatoFecha.parse(FN);
                    } catch (ParseException ex) {
                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    consultaRcn = (Rcn) daoRcn.find("Rcn.findByConsultaEnLoteNombresFN", new String[]{"claseDocIdentidadInscrito", "primerNombreInscrito", "segundoNombreInscrito", "primerApellidoInscrito", "segundoApellidoInscrito", "fechaNacimientoInscrito", "particulaInscrito"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, FNconFormato, codParticula);
                    consultaSircRCN = (SircRCNNuip) daoSircRCN.find("SircRCD.findByConsultaEnLoteNombresFN", new String[]{"claseDoc", "nombre1", "nombre2", "apellido1", "apellido2", "fechaNacimiento"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, FNconFormato);
                } else {
                    String[] Lugar = crearLugar(LN).split(";");
                    if (!Lugar[3].toString().equals(PropertyGetter.getConfigProperty("CORREGIMIENTO_NULO_BUSQUEDA"))) {
                        consultaRcn = (Rcn) daoRcn.find("Rcn.findByConsultaEnLoteNombresLN", new String[]{"claseDocIdentidadInscrito", "primerNombreInscrito", "segundoNombreInscrito", "primerApellidoInscrito", "segundoApellidoInscrito", "paisNacimientoInscrito", "deptoNacimientoInscrito", "mpioNacimientoInscrito", "corregNacimientoInscrito", "particulaInscrito"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, Lugar[0], Lugar[1], Lugar[2], Lugar[3], codParticula);
                        consultaSircRCN = (SircRCNNuip) daoSircRCN.find("SircRCNNuip.findByConsultaEnLoteNombresLN", new String[]{"claseDoc", "nombre1", "nombre2", "apellido1", "apellido2", "paisNacimiento", "deptoNacimiento", "mpioNacimiento", "corregNacimiento"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, Lugar[0], Lugar[1], Lugar[2], Lugar[3]);
                    }else{
                        consultaRcn = (Rcn) daoRcn.find("Rcn.findByConsultaEnLoteNombresLNSinCorreg", new String[]{"claseDocIdentidadInscrito", "primerNombreInscrito", "segundoNombreInscrito", "primerApellidoInscrito", "segundoApellidoInscrito", "paisNacimientoInscrito", "deptoNacimientoInscrito", "mpioNacimientoInscrito", "particulaInscrito"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, Lugar[0], Lugar[1], Lugar[2], codParticula);
                        consultaSircRCN = (SircRCNNuip) daoSircRCN.find("SircRCNNuip.findByConsultaEnLoteNombresLNSinCorreg", new String[]{"claseDoc", "nombre1", "nombre2", "apellido1", "apellido2", "paisNacimiento", "deptoNacimiento", "mpioNacimiento"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, Lugar[0], Lugar[1], Lugar[2]);
                    }
                }
            }
        } else {
            consultaRcn = (Rcn) daoRcn.findAttribute("Rcn.findByConsultaEnLoteNombres", new String[]{"claseDocIdentidadInscrito", "primerNombreInscrito", "segundoNombreInscrito", "primerApellidoInscrito", "segundoApellidoInscrito", "particulaInscrito"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, codParticula);
            consultaSircRCN = (SircRCNNuip) daoSircRCN.find("SircRCNNuip.findByConsultaEnLoteNombres", new String[]{"claseDoc", "nombre1", "nombre2", "apellido1", "apellido2"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli);
        }

        if (estadoDato.equals(PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_EN_PROCESO"))) {
            if (consultaRcn != null || consultaSircRCN != null) {

                String fechaNConFormato;
                String lugarNConFormato;
                if (FechaN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                    if (consultaRcn != null) {
                        Date date = consultaRcn.getFechaNacimientoInscrito();
                        fechaNConFormato = mostrarFecha.format(date);
                    } else {
                        Date dateSircRCN = consultaSircRCN.getFechaNacimiento();
                        fechaNConFormato = mostrarFecha.format(dateSircRCN);
                    }
                    if (LugarN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        if (consultaRcn != null) {
                            lugarNConFormato = buscarLugar(consultaRcn.getMpioNacimientoInscrito().getCodMpio(), consultaRcn.getDeptoNacimientoInscrito().getCodDepto(), consultaRcn.getPaisNacimientoInscrito().getCodPais());
                            complemento = ";" + fechaNConFormato + ";" + lugarNConFormato;
                        } else {
                            lugarNConFormato = buscarLugar(consultaSircRCN.getMpioNacimiento(), consultaSircRCN.getDeptoNacimiento(), consultaSircRCN.getPaisNacimiento());
                            complementoSircRCN = ";" + fechaNConFormato + ";" + lugarNConFormato;
                        }
                    } else {
                        complemento = ";" + fechaNConFormato;
                        complementoSircRCN = ";" + fechaNConFormato;
                    }
                } else {
                    if (LugarN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        if (consultaRcn != null) {
                            lugarNConFormato = buscarLugar(consultaRcn.getMpioNacimientoInscrito().getCodMpio(), consultaRcn.getDeptoNacimientoInscrito().getCodDepto(), consultaRcn.getPaisNacimientoInscrito().getCodPais());
                            complemento = ";" + lugarNConFormato;
                        } else {
                            lugarNConFormato = buscarLugar(consultaSircRCN.getMpioNacimiento(), consultaSircRCN.getDeptoNacimiento(), consultaSircRCN.getPaisNacimiento());
                            complementoSircRCN = ";" + lugarNConFormato;
                        }
                    }
                }

                String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCN") + "." + nombreArchivoResultados[1];
                File archivoResultados = new File(rutaArchivo + nombreArchivo);
                BufferedWriter Escritura = null;
                String fechaIConFormato;
                if (consultaRcn != null) {
                    Date date = consultaRcn.getFechaInscripcion();
                    fechaIConFormato = mostrarFecha.format(date);
                } else {
                    Date dateSircRCN = consultaSircRCN.getFechaInscripcion();
                    fechaIConFormato = mostrarFecha.format(dateSircRCN);
                }
                if (!archivoResultados.exists()) {
                    if (archivoResultados.createNewFile()) {
                        if (nombresArchivosEncontrados == null) {
                            nombresArchivosEncontrados = nombreArchivo;
                        } else {
                            if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                                nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                            }
                        }
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                        if (consultaRcn != null) {
                            if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(tipoNombre)) {
                                Escritura.write(claseDoc + ";" + consultaRcn.getNumeroDocIdentidadInscrito() + ";" + consultaRcn.getPrimerApellidoInscrito() + ";" + consultaRcn.getSegundoApellidoInscrito() + ";" + consultaRcn.getPrimerNombreInscrito() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcn.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                            } else {
                                Escritura.write(claseDoc + ";" + consultaRcn.getNumeroDocIdentidadInscrito() + ";" + consultaRcn.getPrimerApellidoInscrito() + ";" + consultaRcn.getParticulaInscrito() + ";" + consultaRcn.getSegundoApellidoInscrito() + ";" + consultaRcn.getPrimerNombreInscrito() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcn.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                            }
                        } else {
                            Escritura.write(claseDoc + ";" + consultaSircRCN.getNUIPNumerico() + ";" + consultaSircRCN.getApellido1() + ";" + consultaSircRCN.getApellido2() + ";" + consultaSircRCN.getNombre1() + ";" + consultaSircRCN.getNombre2() + ";" + consultaSircRCN.getSexo() + ";" + fechaIConFormato + complementoSircRCN + "\n");
                        }
                    }
                } else {
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                    if (consultaRcn != null) {
                        if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(tipoNombre)) {
                            Escritura.write(claseDoc + ";" + consultaRcn.getNumeroDocIdentidadInscrito() + ";" + consultaRcn.getPrimerApellidoInscrito() + ";" + consultaRcn.getSegundoApellidoInscrito() + ";" + consultaRcn.getPrimerNombreInscrito() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcn.getSexo() + ";" + fechaIConFormato + complemento + "\n");
                        } else {
                            Escritura.write(claseDoc + ";" + consultaRcn.getNumeroDocIdentidadInscrito() + ";" + consultaRcn.getPrimerApellidoInscrito() + ";" + consultaRcn.getParticulaInscrito() + ";" + consultaRcn.getSegundoApellidoInscrito() + ";" + consultaRcn.getPrimerNombreInscrito() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcn.getSexo() + ";" + fechaIConFormato + complemento + "\n");
                        }
                    } else {
                        Escritura.write(claseDoc + ";" + consultaSircRCN.getNUIPNumerico() + ";" + consultaSircRCN.getApellido1() + ";" + consultaSircRCN.getApellido2() + ";" + consultaSircRCN.getNombre1() + ";" + consultaSircRCN.getNombre2() + ";" + consultaSircRCN.getSexo() + ";" + fechaIConFormato + complementoSircRCN + "\n");
                    }
                }
                Escritura.close();
                contRegisEncontrados = contRegisEncontrados + 1;
                return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
            } else {
                String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_INEXISTENTES") + "." + nombreArchivoResultados[1];
                File archivoResultados = new File(rutaArchivo + nombreArchivo);
                BufferedWriter Escritura = null;
                if (!archivoResultados.exists()) {
                    if (archivoResultados.createNewFile()) {
                        if (nombreArchivoInexistente == null) {
                            nombreArchivoInexistente = nombreArchivo;
                        }
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                        Escritura.write(dato + "\n");
                    }
                } else {
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                    Escritura.write(dato + "\n");
                }
                Escritura.close();
                contRegisInexistentes = contRegisInexistentes + 1;
                return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_NO_ENCONTRADO");
            }
        } else {
            //paso15
            if (estadoDato.equals(PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO"))) {
                if (consultaRcn != null || consultaSircRCN != null) {
                    String fechaNConFormato;
                    String lugarNConFormato;
                    if (FechaN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        if (consultaRcn != null) {
                            Date date = consultaRcn.getFechaNacimientoInscrito();
                            fechaNConFormato = mostrarFecha.format(date);
                        } else {
                            Date dateSircRCN = consultaSircRCN.getFechaNacimiento();
                            fechaNConFormato = mostrarFecha.format(dateSircRCN);
                        }
                        if (LugarN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                            if (consultaRcn != null) {
                                lugarNConFormato = buscarLugar(consultaRcn.getMpioNacimientoInscrito().getCodMpio(), consultaRcn.getDeptoNacimientoInscrito().getCodDepto(), consultaRcn.getPaisNacimientoInscrito().getCodPais());
                                complemento = ";" + fechaNConFormato + ";" + lugarNConFormato;
                            } else {
                                lugarNConFormato = buscarLugar(consultaSircRCN.getMpioNacimiento(), consultaSircRCN.getDeptoNacimiento(), consultaSircRCN.getPaisNacimiento());
                                complementoSircRCN = ";" + fechaNConFormato + ";" + lugarNConFormato;
                            }
                        } else {
                            complemento = ";" + fechaNConFormato;
                            complementoSircRCN = ";" + fechaNConFormato;
                        }
                    } else {
                        if (LugarN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                            if (consultaRcn != null) {
                                lugarNConFormato = buscarLugar(consultaRcn.getMpioNacimientoInscrito().getCodMpio(), consultaRcn.getDeptoNacimientoInscrito().getCodDepto(), consultaRcn.getPaisNacimientoInscrito().getCodPais());
                                complemento = ";" + lugarNConFormato;
                            } else {
                                lugarNConFormato = buscarLugar(consultaSircRCN.getMpioNacimiento(), consultaSircRCN.getDeptoNacimiento(), consultaSircRCN.getPaisNacimiento());
                                complementoSircRCN = ";" + lugarNConFormato;
                            }
                        }
                    }
                    String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                    String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCN") + "." + nombreArchivoResultados[1];
                    File archivoResultados = new File(rutaArchivo + nombreArchivo);
                    BufferedWriter Escritura = null;
                    String fechaIConFormato;
                    if (consultaRcn != null) {
                        Date date = consultaRcn.getFechaInscripcion();
                        fechaIConFormato = mostrarFecha.format(date);
                    } else {
                        Date dateSircRCN = consultaSircRCN.getFechaInscripcion();
                        fechaIConFormato = mostrarFecha.format(dateSircRCN);
                    }
                    if (!archivoResultados.exists()) {
                        if (archivoResultados.createNewFile()) {
                            if (nombresArchivosEncontrados == null) {
                                nombresArchivosEncontrados = nombreArchivo;
                            } else {
                                if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                                    nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                                }
                            }
                            Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                            if (consultaRcn != null) {
                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(tipoNombre)) {
                                    Escritura.write(claseDoc + ";" + consultaRcn.getNumeroDocIdentidadInscrito() + ";" + consultaRcn.getPrimerApellidoInscrito() + ";" + consultaRcn.getSegundoApellidoInscrito() + ";" + consultaRcn.getPrimerNombreInscrito() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcn.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                                } else {
                                    Escritura.write(claseDoc + ";" + consultaRcn.getNumeroDocIdentidadInscrito() + ";" + consultaRcn.getPrimerApellidoInscrito() + ";" + consultaRcn.getParticulaInscrito() + ";" + consultaRcn.getSegundoApellidoInscrito() + ";" + consultaRcn.getPrimerNombreInscrito() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcn.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                                }
                            } else {
                                Escritura.write(claseDoc + ";" + consultaSircRCN.getNUIPNumerico() + ";" + consultaSircRCN.getApellido1() + ";" + consultaSircRCN.getApellido2() + ";" + consultaSircRCN.getNombre1() + ";" + consultaSircRCN.getNombre2() + ";" + consultaSircRCN.getSexo() + ";" + fechaIConFormato + complementoSircRCN + "\n");
                            }
                        }
                    } else {
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                        if (consultaRcn != null) {
                            if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(tipoNombre)) {
                                Escritura.write(claseDoc + ";" + consultaRcn.getNumeroDocIdentidadInscrito() + ";" + consultaRcn.getPrimerApellidoInscrito() + ";" + consultaRcn.getSegundoApellidoInscrito() + ";" + consultaRcn.getPrimerNombreInscrito() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcn.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                            } else {
                                Escritura.write(claseDoc + ";" + consultaRcn.getNumeroDocIdentidadInscrito() + ";" + consultaRcn.getPrimerApellidoInscrito() + ";" + consultaRcn.getParticulaInscrito() + ";" + consultaRcn.getSegundoApellidoInscrito() + ";" + consultaRcn.getPrimerNombreInscrito() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcn.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                            }
                        } else {
                            Escritura.write(claseDoc + ";" + consultaSircRCN.getNUIPNumerico() + ";" + consultaSircRCN.getApellido1() + ";" + consultaSircRCN.getApellido2() + ";" + consultaSircRCN.getNombre1() + ";" + consultaSircRCN.getNombre2() + ";" + consultaSircRCN.getSexo() + ";" + fechaIConFormato + complementoSircRCN + "\n");
                        }
                    }
                    Escritura.close();
                    return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
                }
            } else {
                if (consultaRcn != null || consultaSircRCN != null) {

                    String fechaNConFormato;
                    String lugarNConFormato;
                    if (FechaN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        if (consultaRcn != null) {
                            Date date = consultaRcn.getFechaNacimientoInscrito();
                            fechaNConFormato = mostrarFecha.format(date);
                        } else {
                            Date dateSircRCN = consultaSircRCN.getFechaNacimiento();
                            fechaNConFormato = mostrarFecha.format(dateSircRCN);
                        }
                        if (LugarN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                            if (consultaRcn != null) {
                                lugarNConFormato = buscarLugar(consultaRcn.getMpioNacimientoInscrito().getCodMpio(), consultaRcn.getDeptoNacimientoInscrito().getCodDepto(), consultaRcn.getPaisNacimientoInscrito().getCodPais());
                                complemento = ";" + fechaNConFormato + ";" + lugarNConFormato;
                            } else {
                                lugarNConFormato = buscarLugar(consultaSircRCN.getMpioNacimiento(), consultaSircRCN.getDeptoNacimiento(), consultaSircRCN.getPaisNacimiento());
                                complementoSircRCN = ";" + fechaNConFormato + ";" + lugarNConFormato;
                            }
                        } else {
                            complemento = ";" + fechaNConFormato;
                            complementoSircRCN = ";" + fechaNConFormato;
                        }
                    } else {
                        if (LugarN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                            if (consultaRcn != null) {
                                lugarNConFormato = buscarLugar(consultaRcn.getMpioNacimientoInscrito().getCodMpio(), consultaRcn.getDeptoNacimientoInscrito().getCodDepto(), consultaRcn.getPaisNacimientoInscrito().getCodPais());
                                complemento = ";" + lugarNConFormato;
                            } else {
                                lugarNConFormato = buscarLugar(consultaSircRCN.getMpioNacimiento(), consultaSircRCN.getDeptoNacimiento(), consultaSircRCN.getPaisNacimiento());
                                complementoSircRCN = ";" + lugarNConFormato;
                            }
                        }
                    }
                    String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                    String nombreArchivoInex = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_INEXISTENTES") + "." + nombreArchivoResultados[1];
                    String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCN") + "." + nombreArchivoResultados[1];
                    File archivoResultadosInex = new File(rutaArchivo + nombreArchivoInex);
                    File archivoResultados = new File(rutaArchivo + nombreArchivo);
                    BufferedWriter Escritura = null;
                    String fechaIConFormato;
                    if (consultaRcn != null) {
                        Date date = consultaRcn.getFechaInscripcion();
                        fechaIConFormato = mostrarFecha.format(date);
                    } else {
                        Date dateSircRCN = consultaSircRCN.getFechaInscripcion();
                        fechaIConFormato = mostrarFecha.format(dateSircRCN);
                    }
                    if (!archivoResultados.exists()) {
                        if (archivoResultados.createNewFile()) {
                            if (nombresArchivosEncontrados == null) {
                                nombresArchivosEncontrados = nombreArchivo;
                            } else {
                                if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                                    nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                                }
                            }
                            Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                            if (consultaRcn != null) {
                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(tipoNombre)) {
                                    Escritura.write(claseDoc + ";" + consultaRcn.getNumeroDocIdentidadInscrito() + ";" + consultaRcn.getPrimerApellidoInscrito() + ";" + consultaRcn.getSegundoApellidoInscrito() + ";" + consultaRcn.getPrimerNombreInscrito() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcn.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                                } else {
                                    Escritura.write(claseDoc + ";" + consultaRcn.getNumeroDocIdentidadInscrito() + ";" + consultaRcn.getPrimerApellidoInscrito() + ";" + consultaRcn.getParticulaInscrito() + ";" + consultaRcn.getSegundoApellidoInscrito() + ";" + consultaRcn.getPrimerNombreInscrito() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcn.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                                }
                            } else {
                                Escritura.write(claseDoc + ";" + consultaSircRCN.getNUIPNumerico() + ";" + consultaSircRCN.getApellido1() + ";" + consultaSircRCN.getApellido2() + ";" + consultaSircRCN.getNombre1() + ";" + consultaSircRCN.getNombre2() + ";" + consultaSircRCN.getSexo() + ";" + fechaIConFormato + complementoSircRCN + "\n");
                            }
                        }
                    } else {
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                        if (consultaRcn != null) {
                            if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(tipoNombre)) {
                                Escritura.write(claseDoc + ";" + consultaRcn.getNumeroDocIdentidadInscrito() + ";" + consultaRcn.getPrimerApellidoInscrito() + ";" + consultaRcn.getSegundoApellidoInscrito() + ";" + consultaRcn.getPrimerNombreInscrito() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcn.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                            } else {
                                Escritura.write(claseDoc + ";" + consultaRcn.getNumeroDocIdentidadInscrito() + ";" + consultaRcn.getPrimerApellidoInscrito() + ";" + consultaRcn.getParticulaInscrito() + ";" + consultaRcn.getSegundoApellidoInscrito() + ";" + consultaRcn.getPrimerNombreInscrito() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcn.getSexo().getDescripcion() + ";" + fechaIConFormato + complemento + "\n");
                            }
                        } else {
                            Escritura.write(claseDoc + ";" + consultaSircRCN.getNUIPNumerico() + ";" + consultaSircRCN.getApellido1() + ";" + consultaSircRCN.getApellido2() + ";" + consultaSircRCN.getNombre1() + ";" + consultaSircRCN.getNombre2() + ";" + consultaSircRCN.getSexo() + ";" + fechaIConFormato + complementoSircRCN + "\n");
                        }
                    }
                    Escritura.close();
                    if (archivoResultadosInex.exists()) {

                        archivoResultadosInex.renameTo(new File(rutaArchivo + "Ex_" + nombreArchivoInex));
                        File nuevoArchivoResultadosInex = new File(rutaArchivo + nombreArchivoInex);
                        BufferedReader lineaEntrada = new BufferedReader(new FileReader(rutaArchivo + "Ex_" + nombreArchivoInex));
                        String linea;
                        while (lineaEntrada.ready()) {
                            linea = lineaEntrada.readLine();
                            if (linea != nombreArchivoInex) {
                                Escritura = new BufferedWriter(new FileWriter(nuevoArchivoResultadosInex));
                                Escritura.write(linea + "\n");
                                Escritura.close();
                            }
                        }
                        File archivoTemp = new File(rutaArchivo + "Ex_" + nombreArchivoInex);
                        archivoTemp.delete();
                    }
                    contRegisEncontrados = contRegisEncontrados + 1;
                    contRegisInexistentes = contRegisInexistentes - 1;
                    return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
                }
            }
        }
        return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_NO_ENCONTRADO");
    }

    /**
     * <p>Método encargado de realizar la consulta en RCM cuando la clase
     * consulta es igual DOCUMENTO.</p>
     *
     * @param claseDoc Clase de documento del archivo que se está consultando
     * ("CC" o "TI").
     * @param tipoConsulta Tipo de consulta que se desea realizar en la búsqueda
     * ("CC" o "TI").
     * @param numDocumen Numero de documentó de quien se quiere consultar tomado
     * del archivo de consulta.
     * @param nomArchivoConsulta Nombre del Archivo que se esta consulta.
     * @param camposAdicionales Siglas de los campos adicionales de consulta que
     * tiene el archivo.
     * @param FN Campo adicional Fecha nacimiento.
     * @param LN Campo adicional Lugar Nacimiento.
     * @param dato Registro completo que se está consultando tomado del archivo
     * de consulta.
     * @return El estado en el que se va a encontrar el registro después de la
     * búsqueda en esta tabla.
     */
    public String consultaDocumentoRCM(String claseDoc, String tipoConsulta, String numDocumen, String nomArchivoConsulta, String camposAdicionales, String FN, String LN, String dato) throws IOException {

        String complemento = null;
        String complementoSircRCM = null;
        JpaGenericController<Rcm> daoRcm = new JpaGenericController<Rcm>(Rcm.class);
        JpaGenericController<SircRCM> daoSircRCM = new JpaGenericController<SircRCM>(SircRCM.class);
        DateFormat formatoFecha = new SimpleDateFormat("yyyyMMdd");
        DateFormat mostrarFecha = new SimpleDateFormat("yyyy-MM-dd");

        if (camposAdicionales != null) {
            Date FNconFormato = new Date();
            if (LN != null && FN != null) {
                try {
                    FNconFormato = formatoFecha.parse(FN);
                } catch (ParseException ex) {
                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                }
                consultaRcm = (Rcm) daoRcm.find("Rcm.findByConsultaEnLoteDocumentoCompleta", new String[]{"claseDocContrayente", "numDocContrayente", "fechaNacElContrayente"}, claseDoc, numDocumen, FNconFormato);
                consultaSircRCM = (SircRCM) daoSircRCM.find("SircRCM.findByConsultaEnLoteDocumentoCompleta", new String[]{"claseDocContrayente", "numDocContrayente", "fechaNacimientoElContrayente"}, claseDoc, numDocumen, FNconFormato);
            } else {
                if (FN != null) {
                    try {
                        FNconFormato = formatoFecha.parse(FN);
                    } catch (ParseException ex) {
                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    consultaRcm = (Rcm) daoRcm.find("Rcm.findByConsultaEnLoteDocumentoCompleta", new String[]{"claseDocContrayente", "numDocContrayente", "fechaNacElContrayente"}, claseDoc, numDocumen, FNconFormato);
                    consultaSircRCM = (SircRCM) daoSircRCM.find("SircRCM.findByConsultaEnLoteDocumentoCompleta", new String[]{"claseDocContrayente", "numDocContrayente", "fechaNacimientoElContrayente"}, claseDoc, numDocumen, FNconFormato);
                } else {
                    consultaRcm = (Rcm) daoRcm.find("Rcm.findByConsultaEnLoteDocumento", new String[]{"claseDocContrayente", "numDocContrayente"}, claseDoc, numDocumen);
                    consultaSircRCM = (SircRCM) daoSircRCM.find("SircRCM.findByConsultaEnLoteDocumento", new String[]{"claseDocContrayente", "numDocContrayente"}, claseDoc, numDocumen);
                }
            }
        } else {
            consultaRcm = (Rcm) daoRcm.findAttribute("Rcm.findByConsultaEnLoteDocumento", new String[]{"claseDocContrayente", "numDocContrayente"}, claseDoc, numDocumen);
            consultaSircRCM = (SircRCM) daoSircRCM.findAttribute("SircRCM.findByConsultaEnLoteDocumento", new String[]{"claseDocContrayente", "numDocContrayente"}, claseDoc, numDocumen);
        }

        if (estadoDato.equals(PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_EN_PROCESO"))) {
            if (consultaRcm != null || consultaSircRCM != null) {
                if (FechaN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                    if (consultaRcm != null) {
                        Date dateElContra = consultaRcm.getFechaNacElContrayente();
                        Date dateLaContra = consultaRcm.getFechaNacLaContrayente();
                        String fechaNConFormato = mostrarFecha.format(dateElContra) + "/" + mostrarFecha.format(dateLaContra);
                        complemento = ";" + fechaNConFormato;
                    } else {
                        Date dateElContra = consultaRcm.getFechaNacElContrayente();
                        Date dateLaContra = consultaRcm.getFechaNacLaContrayente();
                        String fechaSircRCM = mostrarFecha.format(dateElContra) + "/" + mostrarFecha.format(dateLaContra);
                        complementoSircRCM = ";" + fechaSircRCM;
                    }
                }
                String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCM") + "." + nombreArchivoResultados[1];
                File archivoResultados = new File(rutaArchivo + nombreArchivo);
                BufferedWriter Escritura = null;
                String fechaIConFormato;
                if (consultaRcm != null) {
                    Date date = consultaRcm.getFechaInscripcion();
                    fechaIConFormato = mostrarFecha.format(date);
                } else {
                    Date dateSircRCM = consultaSircRCM.getFechaInscripcion();
                    fechaIConFormato = mostrarFecha.format(dateSircRCM);
                }
                if (!archivoResultados.exists()) {
                    if (archivoResultados.createNewFile()) {
                        if (nombresArchivosEncontrados == null) {
                            nombresArchivosEncontrados = nombreArchivo;
                        } else {
                            if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                                nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                            }
                        }
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                        if (consultaRcm != null) {
                            Escritura.write(consultaRcm.getClaseDocContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoContrayente() + ";" + consultaRcm.getSegundoApellidoContrayente() + ";" + consultaRcm.getPrimerNombreContrayente() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcm.getClaseDocDeLaContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoDeLaContrayente() + ";" + consultaRcm.getSegundoApellidoDeLaContrayente() + ";" + consultaRcm.getPrimerNombreDeLaContrayente() + ";" + consultaRcm.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complemento + "\n");
                        } else {
                            Escritura.write(consultaSircRCM.getClaseDocContrayente() + ";" + consultaSircRCM.getNumDocContrayente() + ";" + consultaSircRCM.getPrimerApellidoContrayente() + ";" + consultaSircRCM.getSegundoApellidoContrayente() + ";" + consultaSircRCM.getPrimerNombreContrayente() + ";" + consultaSircRCM.getSegundoNombreContrayente() + ";" + consultaSircRCM.getClaseDocDeLaContrayente() + ";" + consultaSircRCM.getNumDocDeLaContrayente() + ";" + consultaSircRCM.getPrimerApellidoDeLaContrayente() + ";" + consultaSircRCM.getSegundoApellidoDeLaContrayente() + ";" + consultaSircRCM.getPrimerNombreDeLaContrayente() + ";" + consultaSircRCM.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complementoSircRCM + "\n");
                        }
                    }
                } else {
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                    if (consultaRcm != null) {
                        Escritura.write(consultaRcm.getClaseDocContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoContrayente() + ";" + consultaRcm.getSegundoApellidoContrayente() + ";" + consultaRcm.getPrimerNombreContrayente() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcm.getClaseDocDeLaContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoDeLaContrayente() + ";" + consultaRcm.getSegundoApellidoDeLaContrayente() + ";" + consultaRcm.getPrimerNombreDeLaContrayente() + ";" + consultaRcm.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complemento + "\n");
                    } else {
                        Escritura.write(consultaSircRCM.getClaseDocContrayente() + ";" + consultaSircRCM.getNumDocContrayente() + ";" + consultaSircRCM.getPrimerApellidoContrayente() + ";" + consultaSircRCM.getSegundoApellidoContrayente() + ";" + consultaSircRCM.getPrimerNombreContrayente() + ";" + consultaSircRCM.getSegundoNombreContrayente() + ";" + consultaSircRCM.getClaseDocDeLaContrayente() + ";" + consultaSircRCM.getNumDocDeLaContrayente() + ";" + consultaSircRCM.getPrimerApellidoDeLaContrayente() + ";" + consultaSircRCM.getSegundoApellidoDeLaContrayente() + ";" + consultaSircRCM.getPrimerNombreDeLaContrayente() + ";" + consultaSircRCM.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complementoSircRCM + "\n");
                    }
                }
                Escritura.close();
                contRegisEncontrados = contRegisEncontrados + 1;
                return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
            } else {
                String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_INEXISTENTES") + "." + nombreArchivoResultados[1];
                File archivoResultados = new File(rutaArchivo + nombreArchivo);
                BufferedWriter Escritura = null;
                if (!archivoResultados.exists()) {
                    if (archivoResultados.createNewFile()) {
                        if (nombreArchivoInexistente == null) {
                            nombreArchivoInexistente = nombreArchivo;
                        }
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                        Escritura.write(dato + "\n");
                    }
                } else {
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                    Escritura.write(dato + "\n");
                }
                Escritura.close();
                contRegisInexistentes = contRegisInexistentes + 1;
                return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_NO_ENCONTRADO");
            }
        } else {
            if (estadoDato.equals(PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO"))) {
                if (consultaRcm != null || consultaSircRCM != null) {
                    if (FechaN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        if (consultaRcm != null) {
                            Date dateElContra = consultaRcm.getFechaNacElContrayente();
                            Date dateLaContra = consultaRcm.getFechaNacLaContrayente();
                            String fechaNConFormato = mostrarFecha.format(dateElContra) + "/" + mostrarFecha.format(dateLaContra);
                            complemento = ";" + fechaNConFormato;
                        } else {
                            Date dateElContra = consultaRcm.getFechaNacElContrayente();
                            Date dateLaContra = consultaRcm.getFechaNacLaContrayente();
                            String fechaSircRCM = mostrarFecha.format(dateElContra) + "/" + mostrarFecha.format(dateLaContra);
                            complementoSircRCM = ";" + fechaSircRCM;
                        }
                    }
                    String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                    String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCM") + "." + nombreArchivoResultados[1];
                    File archivoResultados = new File(rutaArchivo + nombreArchivo);
                    BufferedWriter Escritura = null;

                    String fechaIConFormato;
                    if (consultaRcm != null) {
                        Date date = consultaRcm.getFechaInscripcion();
                        fechaIConFormato = mostrarFecha.format(date);
                    } else {
                        Date dateSircRCM = consultaSircRCM.getFechaInscripcion();
                        fechaIConFormato = mostrarFecha.format(dateSircRCM);
                    }
                    if (!archivoResultados.exists()) {
                        if (archivoResultados.createNewFile()) {
                            if (nombresArchivosEncontrados == null) {
                                nombresArchivosEncontrados = nombreArchivo;
                            } else {
                                if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                                    nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                                }
                            }
                            Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                            if (consultaRcm != null) {
                                Escritura.write(consultaRcm.getClaseDocContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoContrayente() + ";" + consultaRcm.getSegundoApellidoContrayente() + ";" + consultaRcm.getPrimerNombreContrayente() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcm.getClaseDocDeLaContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoDeLaContrayente() + ";" + consultaRcm.getSegundoApellidoDeLaContrayente() + ";" + consultaRcm.getPrimerNombreDeLaContrayente() + ";" + consultaRcm.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complemento + "\n");
                            } else {
                                Escritura.write(consultaSircRCM.getClaseDocContrayente() + ";" + consultaSircRCM.getNumDocContrayente() + ";" + consultaSircRCM.getPrimerApellidoContrayente() + ";" + consultaSircRCM.getSegundoApellidoContrayente() + ";" + consultaSircRCM.getPrimerNombreContrayente() + ";" + consultaSircRCM.getSegundoNombreContrayente() + ";" + consultaSircRCM.getClaseDocDeLaContrayente() + ";" + consultaSircRCM.getNumDocDeLaContrayente() + ";" + consultaSircRCM.getPrimerApellidoDeLaContrayente() + ";" + consultaSircRCM.getSegundoApellidoDeLaContrayente() + ";" + consultaSircRCM.getPrimerNombreDeLaContrayente() + ";" + consultaSircRCM.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complementoSircRCM + "\n");
                            }
                        }
                    } else {
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                        if (consultaRcm != null) {
                            Escritura.write(consultaRcm.getClaseDocContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoContrayente() + ";" + consultaRcm.getSegundoApellidoContrayente() + ";" + consultaRcm.getPrimerNombreContrayente() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcm.getClaseDocDeLaContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoDeLaContrayente() + ";" + consultaRcm.getSegundoApellidoDeLaContrayente() + ";" + consultaRcm.getPrimerNombreDeLaContrayente() + ";" + consultaRcm.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complemento + "\n");
                        } else {
                            Escritura.write(consultaSircRCM.getClaseDocContrayente() + ";" + consultaSircRCM.getNumDocContrayente() + ";" + consultaSircRCM.getPrimerApellidoContrayente() + ";" + consultaSircRCM.getSegundoApellidoContrayente() + ";" + consultaSircRCM.getPrimerNombreContrayente() + ";" + consultaSircRCM.getSegundoNombreContrayente() + ";" + consultaSircRCM.getClaseDocDeLaContrayente() + ";" + consultaSircRCM.getNumDocDeLaContrayente() + ";" + consultaSircRCM.getPrimerApellidoDeLaContrayente() + ";" + consultaSircRCM.getSegundoApellidoDeLaContrayente() + ";" + consultaSircRCM.getPrimerNombreDeLaContrayente() + ";" + consultaSircRCM.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complementoSircRCM + "\n");
                        }
                    }
                    Escritura.close();
                    return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
                }
            } else {
                if (consultaRcm != null || consultaSircRCM != null) {
                    if (FechaN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        if (consultaRcm != null) {
                            Date dateElContra = consultaRcm.getFechaNacElContrayente();
                            Date dateLaContra = consultaRcm.getFechaNacLaContrayente();
                            String fechaNConFormato = mostrarFecha.format(dateElContra) + "/" + mostrarFecha.format(dateLaContra);
                            complemento = ";" + fechaNConFormato;
                        } else {
                            Date dateElContra = consultaRcm.getFechaNacElContrayente();
                            Date dateLaContra = consultaRcm.getFechaNacLaContrayente();
                            String fechaSircRCM = mostrarFecha.format(dateElContra) + "/" + mostrarFecha.format(dateLaContra);
                            complementoSircRCM = ";" + fechaSircRCM;
                        }
                    }
                    String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                    String nombreArchivoInex = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_INEXISTENTES") + "." + nombreArchivoResultados[1];
                    String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCN") + "." + nombreArchivoResultados[1];
                    File archivoResultadosInex = new File(rutaArchivo + nombreArchivoInex);
                    File archivoResultados = new File(rutaArchivo + nombreArchivo);
                    BufferedWriter Escritura = null;

                    String fechaIConFormato;
                    if (consultaRcm != null) {
                        Date date = consultaRcm.getFechaInscripcion();
                        fechaIConFormato = mostrarFecha.format(date);
                    } else {
                        Date dateSircRCM = consultaSircRCM.getFechaInscripcion();
                        fechaIConFormato = mostrarFecha.format(dateSircRCM);
                    }
                    if (!archivoResultados.exists()) {
                        if (archivoResultados.createNewFile()) {
                            if (nombresArchivosEncontrados == null) {
                                nombresArchivosEncontrados = nombreArchivo;
                            } else {
                                if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                                    nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                                }
                            }
                            Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                            if (consultaRcm != null) {
                                Escritura.write(consultaRcm.getClaseDocContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoContrayente() + ";" + consultaRcm.getSegundoApellidoContrayente() + ";" + consultaRcm.getPrimerNombreContrayente() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcm.getClaseDocDeLaContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoDeLaContrayente() + ";" + consultaRcm.getSegundoApellidoDeLaContrayente() + ";" + consultaRcm.getPrimerNombreDeLaContrayente() + ";" + consultaRcm.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complemento + "\n");
                            } else {
                                Escritura.write(consultaSircRCM.getClaseDocContrayente() + ";" + consultaSircRCM.getNumDocContrayente() + ";" + consultaSircRCM.getPrimerApellidoContrayente() + ";" + consultaSircRCM.getSegundoApellidoContrayente() + ";" + consultaSircRCM.getPrimerNombreContrayente() + ";" + consultaSircRCM.getSegundoNombreContrayente() + ";" + consultaSircRCM.getClaseDocDeLaContrayente() + ";" + consultaSircRCM.getNumDocDeLaContrayente() + ";" + consultaSircRCM.getPrimerApellidoDeLaContrayente() + ";" + consultaSircRCM.getSegundoApellidoDeLaContrayente() + ";" + consultaSircRCM.getPrimerNombreDeLaContrayente() + ";" + consultaSircRCM.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complementoSircRCM + "\n");
                            }
                        }
                    } else {
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                        if (consultaRcm != null) {
                            Escritura.write(consultaRcm.getClaseDocContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoContrayente() + ";" + consultaRcm.getSegundoApellidoContrayente() + ";" + consultaRcm.getPrimerNombreContrayente() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcm.getClaseDocDeLaContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoDeLaContrayente() + ";" + consultaRcm.getSegundoApellidoDeLaContrayente() + ";" + consultaRcm.getPrimerNombreDeLaContrayente() + ";" + consultaRcm.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complemento + "\n");
                        } else {
                            Escritura.write(consultaSircRCM.getClaseDocContrayente() + ";" + consultaSircRCM.getNumDocContrayente() + ";" + consultaSircRCM.getPrimerApellidoContrayente() + ";" + consultaSircRCM.getSegundoApellidoContrayente() + ";" + consultaSircRCM.getPrimerNombreContrayente() + ";" + consultaSircRCM.getSegundoNombreContrayente() + ";" + consultaSircRCM.getClaseDocDeLaContrayente() + ";" + consultaSircRCM.getNumDocDeLaContrayente() + ";" + consultaSircRCM.getPrimerApellidoDeLaContrayente() + ";" + consultaSircRCM.getSegundoApellidoDeLaContrayente() + ";" + consultaSircRCM.getPrimerNombreDeLaContrayente() + ";" + consultaSircRCM.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complementoSircRCM + "\n");
                        }
                    }
                    Escritura.close();
                    if (archivoResultadosInex.exists()) {

                        archivoResultadosInex.renameTo(new File(rutaArchivo + "Ex_" + nombreArchivoInex));
                        File nuevoArchivoResultadosInex = new File(rutaArchivo + nombreArchivoInex);
                        BufferedReader lineaEntrada = new BufferedReader(new FileReader(rutaArchivo + "Ex_" + nombreArchivoInex));
                        String linea;
                        while (lineaEntrada.ready()) {
                            linea = lineaEntrada.readLine();
                            if (linea != nombreArchivoInex) {
                                Escritura = new BufferedWriter(new FileWriter(nuevoArchivoResultadosInex));
                                Escritura.write(linea + "\n");
                                Escritura.close();
                            }
                        }
                        File archivoTemp = new File(rutaArchivo + "Ex_" + nombreArchivoInex);
                        archivoTemp.delete();
                    }
                    contRegisEncontrados = contRegisEncontrados + 1;
                    contRegisInexistentes = contRegisInexistentes - 1;
                    return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
                }
            }
        }
        return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_NO_ENCONTRADO");
    }

    /**
     * <p>Método encargado de realizar la consulta en RCM cuando la clase
     * consulta es igual NSP o NP.</p>
     *
     * @param claseDoc Clase de documento del archivo que se está consultando
     * ("CC" o "TI").
     * @param tipoConsulta Tipo de consulta que se desea realizar en la búsqueda
     * ("CC" o "TI").
     * @param primerNom Primer nombre de quien se quiere consultar tomado del
     * archivo de consulta
     * @param segunNom Segundo nombre de quien se quiere consultar tomado del
     * archivo de consulta.
     * @param primerApelli Primer apellido de quien se quiere consultar tomado
     * del archivo de consulta.
     * @param segunApelli Segundo Apellido de quien se quiere consultar tomado
     * del archivo de consulta.
     * @param camposAdicionales Siglas de los campos adicionales de consulta que
     * tiene el archivo.
     * @param FN Campo adicional Fecha Nacimiento.
     * @param LN Campo adicional Lugar Nacimiento.
     * @param nomArchivoConsulta Nombre del Archivo que se esta consulta.
     * @param tipoNombre Parámetro para especificar si la consulta se hace por
     * NSP o por NP.
     * @param dato Registro completo que se está consultando tomado del archivo
     * de consulta.
     * @return El estado en el que se va a encontrar el registro después de la
     * búsqueda en esta tabla.
     */
    public String consultaNombresRCM(String claseDoc, String tipoConsulta, String primerNom, String segunNom, String primerApelli, String segunApelli, String camposAdicionales, String FN, String LN, String nomArchivoConsulta, String tipoNombre, String dato) throws IOException {

        String complemento = null;
        String complementoSircRCM = null;
        JpaGenericController<Rcm> daoRcm = new JpaGenericController<Rcm>(Rcm.class);
        JpaGenericController<SircRCM> daoSircRCM = new JpaGenericController<SircRCM>(SircRCM.class);
        DateFormat formatoFecha = new SimpleDateFormat("yyyyMMdd");
        DateFormat mostrarFecha = new SimpleDateFormat("yyyy-MM-dd");

        if (camposAdicionales != null) {
            Date FNconFormato = new Date();
            if (LN != null && FN != null) {
                try {
                    FNconFormato = formatoFecha.parse(FN);
                } catch (ParseException ex) {
                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                }
                consultaRcm = (Rcm) daoRcm.find("Rcm.findByConsultaEnLoteNombresCompleta", new String[]{"claseDocContrayente", "primerNombreContrayente", "segundoNombreContrayente", "primerApellidoContrayente", "segundoApellidoContrayente", "fechaNacElContrayente"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, FNconFormato);
                consultaSircRCM = (SircRCM) daoSircRCM.find("SircRCM.findByConsultaEnLoteNombresCompleta", new String[]{"claseDocContrayente", "primerNombreContrayente", "segundoNombreContrayente", "primerApellidoContrayente", "segundoApellidoContrayente", "fechaNacimientoElContrayente"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, FNconFormato);
            } else {
                if (FN != null) {
                    try {
                        FNconFormato = formatoFecha.parse(FN);
                    } catch (ParseException ex) {
                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    consultaRcm = (Rcm) daoRcm.find("Rcm.findByConsultaEnLoteNombresCompleta", new String[]{"claseDocContrayente", "primerNombreContrayente", "segundoNombreContrayente", "primerApellidoContrayente", "segundoApellidoContrayente", "fechaNacElContrayente"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, FNconFormato);
                    consultaSircRCM = (SircRCM) daoSircRCM.find("SircRCM.findByConsultaEnLoteNombresCompleta", new String[]{"claseDocContrayente", "primerNombreContrayente", "segundoNombreContrayente", "primerApellidoContrayente", "segundoApellidoContrayente", "fechaNacimientoElContrayente"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli, FNconFormato);
                } else {
                    consultaRcm = (Rcm) daoRcm.find("Rcm.findByConsultaEnLoteNombres", new String[]{"claseDocContrayente", "primerNombreContrayente", "segundoNombreContrayente", "primerApellidoContrayente", "segundoApellidoContrayente"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli);
                    consultaSircRCM = (SircRCM) daoSircRCM.find("SircRCM.findByConsultaEnLoteNombres", new String[]{"claseDocContrayente", "primerNombreContrayente", "segundoNombreContrayente", "primerApellidoContrayente", "segundoApellidoContrayente"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli);
                }
            }
        } else {
            consultaRcm = (Rcm) daoRcm.findAttribute("Rcm.findByConsultaEnLoteNombres", new String[]{"claseDocContrayente", "primerNombreContrayente", "segundoNombreContrayente", "primerApellidoContrayente", "segundoApellidoContrayente"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli);
            consultaSircRCM = (SircRCM) daoSircRCM.findAttribute("SircRCM.findByConsultaEnLoteNombres", new String[]{"claseDocContrayente", "primerNombreContrayente", "segundoNombreContrayente", "primerApellidoContrayente", "segundoApellidoContrayente"}, claseDoc, primerNom, segunNom, primerApelli, segunApelli);
        }

        if (estadoDato.equals(PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_EN_PROCESO"))) {
            if (consultaRcm != null || consultaSircRCM != null) {

                if (FechaN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                    if (consultaRcm != null) {
                        Date dateElContra = consultaRcm.getFechaNacElContrayente();
                        Date dateLaContra = consultaRcm.getFechaNacLaContrayente();
                        String fechaNConFormato = mostrarFecha.format(dateElContra) + "/" + mostrarFecha.format(dateLaContra);
                        complemento = ";" + fechaNConFormato;
                    } else {
                        Date dateElContra = consultaRcm.getFechaNacElContrayente();
                        Date dateLaContra = consultaRcm.getFechaNacLaContrayente();
                        String fechaSircRCM = mostrarFecha.format(dateElContra) + "/" + mostrarFecha.format(dateLaContra);
                        complementoSircRCM = ";" + fechaSircRCM;
                    }
                }
                String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCM") + "." + nombreArchivoResultados[1];
                File archivoResultados = new File(rutaArchivo + nombreArchivo);
                BufferedWriter Escritura = null;
                String fechaIConFormato;
                if (consultaRcm != null) {
                    Date date = consultaRcm.getFechaInscripcion();
                    fechaIConFormato = mostrarFecha.format(date);
                } else {
                    Date dateSircRCM = consultaSircRCM.getFechaInscripcion();
                    fechaIConFormato = mostrarFecha.format(dateSircRCM);
                }
                if (!archivoResultados.exists()) {
                    if (archivoResultados.createNewFile()) {
                        if (nombresArchivosEncontrados == null) {
                            nombresArchivosEncontrados = nombreArchivo;
                        } else {
                            if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                                nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                            }
                        }
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                        if (consultaRcm != null) {
                            Escritura.write(consultaRcm.getClaseDocContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoContrayente() + ";" + consultaRcm.getSegundoApellidoContrayente() + ";" + consultaRcm.getPrimerNombreContrayente() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcm.getClaseDocDeLaContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoDeLaContrayente() + ";" + consultaRcm.getSegundoApellidoDeLaContrayente() + ";" + consultaRcm.getPrimerNombreDeLaContrayente() + ";" + consultaRcm.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complemento + "\n");
                        } else {
                            Escritura.write(consultaSircRCM.getClaseDocContrayente() + ";" + consultaSircRCM.getNumDocContrayente() + ";" + consultaSircRCM.getPrimerApellidoContrayente() + ";" + consultaSircRCM.getSegundoApellidoContrayente() + ";" + consultaSircRCM.getPrimerNombreContrayente() + ";" + consultaSircRCM.getSegundoNombreContrayente() + ";" + consultaSircRCM.getClaseDocDeLaContrayente() + ";" + consultaSircRCM.getNumDocDeLaContrayente() + ";" + consultaSircRCM.getPrimerApellidoDeLaContrayente() + ";" + consultaSircRCM.getSegundoApellidoDeLaContrayente() + ";" + consultaSircRCM.getPrimerNombreDeLaContrayente() + ";" + consultaSircRCM.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complementoSircRCM + "\n");
                        }
                    }
                } else {
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                    if (consultaRcm != null) {
                        Escritura.write(consultaRcm.getClaseDocContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoContrayente() + ";" + consultaRcm.getSegundoApellidoContrayente() + ";" + consultaRcm.getPrimerNombreContrayente() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcm.getClaseDocDeLaContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoDeLaContrayente() + ";" + consultaRcm.getSegundoApellidoDeLaContrayente() + ";" + consultaRcm.getPrimerNombreDeLaContrayente() + ";" + consultaRcm.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complemento + "\n");
                    } else {
                        Escritura.write(consultaSircRCM.getClaseDocContrayente() + ";" + consultaSircRCM.getNumDocContrayente() + ";" + consultaSircRCM.getPrimerApellidoContrayente() + ";" + consultaSircRCM.getSegundoApellidoContrayente() + ";" + consultaSircRCM.getPrimerNombreContrayente() + ";" + consultaSircRCM.getSegundoNombreContrayente() + ";" + consultaSircRCM.getClaseDocDeLaContrayente() + ";" + consultaSircRCM.getNumDocDeLaContrayente() + ";" + consultaSircRCM.getPrimerApellidoDeLaContrayente() + ";" + consultaSircRCM.getSegundoApellidoDeLaContrayente() + ";" + consultaSircRCM.getPrimerNombreDeLaContrayente() + ";" + consultaSircRCM.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complementoSircRCM + "\n");
                    }
                }
                Escritura.close();
                contRegisEncontrados = contRegisEncontrados + 1;
                return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
            } else {
                String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_INEXISTENTES") + "." + nombreArchivoResultados[1];
                File archivoResultados = new File(rutaArchivo + nombreArchivo);
                BufferedWriter Escritura = null;
                if (!archivoResultados.exists()) {
                    if (archivoResultados.createNewFile()) {
                        if (nombreArchivoInexistente == null) {
                            nombreArchivoInexistente = nombreArchivo;
                        }
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                        Escritura.write(dato + "\n");
                    }
                } else {
                    Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                    Escritura.write(dato + "\n");
                }
                Escritura.close();
                contRegisInexistentes = contRegisInexistentes + 1;
                return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_NO_ENCONTRADO");
            }
        } else {
            if (estadoDato.equals(PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO"))) {
                if (consultaRcm != null || consultaSircRCM != null) {

                    if (FechaN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        if (consultaRcm != null) {
                            Date dateElContra = consultaRcm.getFechaNacElContrayente();
                            Date dateLaContra = consultaRcm.getFechaNacLaContrayente();
                            String fechaNConFormato = mostrarFecha.format(dateElContra) + "/" + mostrarFecha.format(dateLaContra);
                            complemento = ";" + fechaNConFormato;
                        } else {
                            Date dateElContra = consultaRcm.getFechaNacElContrayente();
                            Date dateLaContra = consultaRcm.getFechaNacLaContrayente();
                            String fechaSircRCM = mostrarFecha.format(dateElContra) + "/" + mostrarFecha.format(dateLaContra);
                            complementoSircRCM = ";" + fechaSircRCM;
                        }
                    }
                    String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                    String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCM") + "." + nombreArchivoResultados[1];
                    File archivoResultados = new File(rutaArchivo + nombreArchivo);
                    BufferedWriter Escritura = null;

                    String fechaIConFormato;
                    if (consultaRcm != null) {
                        Date date = consultaRcm.getFechaInscripcion();
                        fechaIConFormato = mostrarFecha.format(date);
                    } else {
                        Date dateSircRCM = consultaSircRCM.getFechaInscripcion();
                        fechaIConFormato = mostrarFecha.format(dateSircRCM);
                    }

                    if (!archivoResultados.exists()) {
                        if (archivoResultados.createNewFile()) {
                            if (nombresArchivosEncontrados == null) {
                                nombresArchivosEncontrados = nombreArchivo;
                            } else {
                                if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                                    nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                                }
                            }
                            Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                            if (consultaRcm != null) {
                                Escritura.write(consultaRcm.getClaseDocContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoContrayente() + ";" + consultaRcm.getSegundoApellidoContrayente() + ";" + consultaRcm.getPrimerNombreContrayente() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcm.getClaseDocDeLaContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoDeLaContrayente() + ";" + consultaRcm.getSegundoApellidoDeLaContrayente() + ";" + consultaRcm.getPrimerNombreDeLaContrayente() + ";" + consultaRcm.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complemento + "\n");
                            } else {
                                Escritura.write(consultaSircRCM.getClaseDocContrayente() + ";" + consultaSircRCM.getNumDocContrayente() + ";" + consultaSircRCM.getPrimerApellidoContrayente() + ";" + consultaSircRCM.getSegundoApellidoContrayente() + ";" + consultaSircRCM.getPrimerNombreContrayente() + ";" + consultaSircRCM.getSegundoNombreContrayente() + ";" + consultaSircRCM.getClaseDocDeLaContrayente() + ";" + consultaSircRCM.getNumDocDeLaContrayente() + ";" + consultaSircRCM.getPrimerApellidoDeLaContrayente() + ";" + consultaSircRCM.getSegundoApellidoDeLaContrayente() + ";" + consultaSircRCM.getPrimerNombreDeLaContrayente() + ";" + consultaSircRCM.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complementoSircRCM + "\n");
                            }
                        }
                    } else {
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                        if (consultaRcm != null) {
                            Escritura.write(consultaRcm.getClaseDocContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoContrayente() + ";" + consultaRcm.getSegundoApellidoContrayente() + ";" + consultaRcm.getPrimerNombreContrayente() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcm.getClaseDocDeLaContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoDeLaContrayente() + ";" + consultaRcm.getSegundoApellidoDeLaContrayente() + ";" + consultaRcm.getPrimerNombreDeLaContrayente() + ";" + consultaRcm.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complemento + "\n");
                        } else {
                            Escritura.write(consultaSircRCM.getClaseDocContrayente() + ";" + consultaSircRCM.getNumDocContrayente() + ";" + consultaSircRCM.getPrimerApellidoContrayente() + ";" + consultaSircRCM.getSegundoApellidoContrayente() + ";" + consultaSircRCM.getPrimerNombreContrayente() + ";" + consultaSircRCM.getSegundoNombreContrayente() + ";" + consultaSircRCM.getClaseDocDeLaContrayente() + ";" + consultaSircRCM.getNumDocDeLaContrayente() + ";" + consultaSircRCM.getPrimerApellidoDeLaContrayente() + ";" + consultaSircRCM.getSegundoApellidoDeLaContrayente() + ";" + consultaSircRCM.getPrimerNombreDeLaContrayente() + ";" + consultaSircRCM.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complementoSircRCM + "\n");
                        }
                    }
                    Escritura.close();
                    return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
                }
            } else {
                if (consultaRcm != null || consultaSircRCM != null) {
                    if (FechaN.equals(PropertyGetter.getConfigProperty("PERMISO_CAMPOS_ADICIONALES"))) {
                        if (consultaRcm != null) {
                            Date dateElContra = consultaRcm.getFechaNacElContrayente();
                            Date dateLaContra = consultaRcm.getFechaNacLaContrayente();
                            String fechaNConFormato = mostrarFecha.format(dateElContra) + "/" + mostrarFecha.format(dateLaContra);
                            complemento = ";" + fechaNConFormato;
                        } else {
                            Date dateElContra = consultaRcm.getFechaNacElContrayente();
                            Date dateLaContra = consultaRcm.getFechaNacLaContrayente();
                            String fechaSircRCM = mostrarFecha.format(dateElContra) + "/" + mostrarFecha.format(dateLaContra);
                            complementoSircRCM = ";" + fechaSircRCM;
                        }
                    }
                    String[] nombreArchivoResultados = nomArchivoConsulta.replace(".", ",").split(",");
                    String nombreArchivoInex = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_INEXISTENTES") + "." + nombreArchivoResultados[1];
                    String nombreArchivo = nombreArchivoResultados[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_RESULTADOS_ENCONTRADOS_RCN") + "." + nombreArchivoResultados[1];
                    File archivoResultadosInex = new File(rutaArchivo + nombreArchivoInex);
                    File archivoResultados = new File(rutaArchivo + nombreArchivo);
                    BufferedWriter Escritura = null;

                    String fechaIConFormato;
                    if (consultaRcm != null) {
                        Date date = consultaRcm.getFechaInscripcion();
                        fechaIConFormato = mostrarFecha.format(date);
                    } else {
                        Date dateSircRCM = consultaSircRCM.getFechaInscripcion();
                        fechaIConFormato = mostrarFecha.format(dateSircRCM);
                    }
                    if (!archivoResultados.exists()) {
                        if (archivoResultados.createNewFile()) {
                            if (nombresArchivosEncontrados == null) {
                                nombresArchivosEncontrados = nombreArchivo;
                            } else {
                                if (!nombresArchivosEncontrados.contains(nombreArchivo)) {
                                    nombresArchivosEncontrados = nombresArchivosEncontrados + ";" + nombreArchivo;
                                }
                            }
                            Escritura = new BufferedWriter(new FileWriter(archivoResultados));
                            if (consultaRcm != null) {
                                Escritura.write(consultaRcm.getClaseDocContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoContrayente() + ";" + consultaRcm.getSegundoApellidoContrayente() + ";" + consultaRcm.getPrimerNombreContrayente() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcm.getClaseDocDeLaContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoDeLaContrayente() + ";" + consultaRcm.getSegundoApellidoDeLaContrayente() + ";" + consultaRcm.getPrimerNombreDeLaContrayente() + ";" + consultaRcm.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complemento + "\n");
                            } else {
                                Escritura.write(consultaSircRCM.getClaseDocContrayente() + ";" + consultaSircRCM.getNumDocContrayente() + ";" + consultaSircRCM.getPrimerApellidoContrayente() + ";" + consultaSircRCM.getSegundoApellidoContrayente() + ";" + consultaSircRCM.getPrimerNombreContrayente() + ";" + consultaSircRCM.getSegundoNombreContrayente() + ";" + consultaSircRCM.getClaseDocDeLaContrayente() + ";" + consultaSircRCM.getNumDocDeLaContrayente() + ";" + consultaSircRCM.getPrimerApellidoDeLaContrayente() + ";" + consultaSircRCM.getSegundoApellidoDeLaContrayente() + ";" + consultaSircRCM.getPrimerNombreDeLaContrayente() + ";" + consultaSircRCM.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complementoSircRCM + "\n");
                            }
                        }
                    } else {
                        Escritura = new BufferedWriter(new FileWriter(archivoResultados, true));
                        if (consultaRcm != null) {
                            Escritura.write(consultaRcm.getClaseDocContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoContrayente() + ";" + consultaRcm.getSegundoApellidoContrayente() + ";" + consultaRcm.getPrimerNombreContrayente() + ";" + consultaRcn.getSegundoNombreInscrito() + ";" + consultaRcm.getClaseDocDeLaContrayente() + ";" + consultaRcm.getNumDocContrayente() + ";" + consultaRcm.getPrimerApellidoDeLaContrayente() + ";" + consultaRcm.getSegundoApellidoDeLaContrayente() + ";" + consultaRcm.getPrimerNombreDeLaContrayente() + ";" + consultaRcm.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complemento + "\n");
                        } else {
                            Escritura.write(consultaSircRCM.getClaseDocContrayente() + ";" + consultaSircRCM.getNumDocContrayente() + ";" + consultaSircRCM.getPrimerApellidoContrayente() + ";" + consultaSircRCM.getSegundoApellidoContrayente() + ";" + consultaSircRCM.getPrimerNombreContrayente() + ";" + consultaSircRCM.getSegundoNombreContrayente() + ";" + consultaSircRCM.getClaseDocDeLaContrayente() + ";" + consultaSircRCM.getNumDocDeLaContrayente() + ";" + consultaSircRCM.getPrimerApellidoDeLaContrayente() + ";" + consultaSircRCM.getSegundoApellidoDeLaContrayente() + ";" + consultaSircRCM.getPrimerNombreDeLaContrayente() + ";" + consultaSircRCM.getSegundoNombreDeLaContrayente() + ";" + fechaIConFormato + complementoSircRCM + "\n");
                        }
                    }
                    Escritura.close();
                    if (archivoResultadosInex.exists()) {

                        archivoResultadosInex.renameTo(new File(rutaArchivo + "Ex_" + nombreArchivoInex));
                        File nuevoArchivoResultadosInex = new File(rutaArchivo + nombreArchivoInex);
                        BufferedReader lineaEntrada = new BufferedReader(new FileReader(rutaArchivo + "Ex_" + nombreArchivoInex));
                        String linea;
                        while (lineaEntrada.ready()) {
                            linea = lineaEntrada.readLine();
                            if (linea != nombreArchivoInex) {
                                Escritura = new BufferedWriter(new FileWriter(nuevoArchivoResultadosInex));
                                Escritura.write(linea + "\n");
                                Escritura.close();
                            }
                        }
                        File archivoTemp = new File(rutaArchivo + "Ex_" + nombreArchivoInex);
                        archivoTemp.delete();
                    }
                    contRegisEncontrados = contRegisEncontrados + 1;
                    contRegisInexistentes = contRegisInexistentes - 1;
                    return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_ENCONTRADO");
                }
            }
        }
        return PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_NO_ENCONTRADO");
    }

    /**
     * <p>Método encargado de realizar la búsqueda en tablas consulta de una
     * tabla en específico.</p>
     *
     * @param tablasConsulta Nombre de las tablas en las que debe buscar los
     * registro del archivo de consulta.
     * @param tabla Nombre de la tabla que se desea saber si esta entre las
     * tablas de consulta.
     * @return Un boolean para saber si encontró esta tabla entre las tablas de
     * consulta.
     */
    public Boolean buscarTablaConsulta(String tablasConsulta, String tabla) {
        String[] TipoTablasConsultas = tablasConsulta.split(";");

        for (int i = 0; i < TipoTablasConsultas.length; i++) {
            if (TipoTablasConsultas[i] == null ? tabla == null : TipoTablasConsultas[i].equals(tabla)) {
                return true;
            }
        }
        return false;
    }

    /**
     * <p>Programa la tarea de consulta en lote de los registros que cumplan las
     * condiciones previas para ser realizada automáticamente .</p>
     */
    @Override
    public void execute(JobExecutionContext jec) throws JobExecutionException {
//        do{
//        cantVigentes = 0;
//        cantCancelados = 0;
//        contRegisEncontrados = 0;
//        contRegisInexistentes = 0;
//        List<ArchivoConvenio> listaArchivoConvenio = dao.findQuery("ArchivoConvenio.findByFechasProceso", null);
//
//        if (listaArchivoConvenio.isEmpty()) {
//            ArchivoConvenio = dao.findQuery("ArchivoConvenio.findByFechaYHoraInicioProcesoEnNull", null);
//
//            if (ArchivoConvenio != null && !ArchivoConvenio.isEmpty()) {
//                ArchivoConvenio = dao.findQuery("ArchivoConvenio.findByFechaYHoraInicioProcesoEnNullConPrioridad", new String[]{"prioridad"}, PropertyGetter.getConfigProperty("PRIORIDAD_ARCHIVO"));
//                if (ArchivoConvenio != null && !ArchivoConvenio.isEmpty()) {
//                    try {
//                        archivoConvenio = dao.find("ArchivoConvenio.findByFechaYHoraInicioProcesoEnNullConPrioridad", new String[]{"prioridad"}, PropertyGetter.getConfigProperty("PRIORIDAD_ARCHIVO"));
//                        Date fecha = new Date();
//                        DateFormat formatoFecha = new SimpleDateFormat("dd_MM_yyyy HH:mm:ss a");
//                        String fechaConFormato = formatoFecha.format(fecha);
//                        archivoConvenio.setFechaYHoraInicioProceso(formatoFecha.parse(fechaConFormato));
//                        dao.edit(archivoConvenio, archivoConvenio.getId());
//                    } catch (Exception ex) {
//                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                    }
//                } else {
//                    ArchivoConvenio = dao.findQuery("ArchivoConvenio.findByConsultaEnLote", null);
//                    if (ArchivoConvenio != null && !ArchivoConvenio.isEmpty()) {
//                        try {
//                            Date fechaMin = (Date) (dao.findAttribute("ArchivoConvenio.findByFechaYHoraCargueMin", null));
//                            archivoConvenio = dao.find("ArchivoConvenio.findByConsultaFechaYHoraCargueMin", new String[]{"fechaYHoraCargue"}, fechaMin);
//                            Date fecha = new Date();
//                            DateFormat formatoFecha = new SimpleDateFormat("dd_MM_yyyy HH:mm:ss a");
//                            String fechaConFormato = formatoFecha.format(fecha);
//                            archivoConvenio.setFechaYHoraInicioProceso(formatoFecha.parse(fechaConFormato));
//                            dao.edit(archivoConvenio, archivoConvenio.getId());
//                        } catch (Exception ex) {
//                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                        }
//                    }
//                }
//                rutaArchivo = crearRutaArchivo(archivoConvenio.getId());
//
//                File file = new File(rutaArchivo + archivoConvenio.getNombreArchivo());
//                if (file.exists()) {
//                    if (file.canRead()) {
//                        try {
//                            BufferedReader lineaEntrada = new BufferedReader(new FileReader(file));
//                            String linea;
//                            Integer numLinea = 0;
//                            try {
//                                while (lineaEntrada.ready()) {
//                                    numLinea = numLinea + 1;
//                                    linea = lineaEntrada.readLine();
//                                    if (numLinea > 5) {
//                                        this.datosParaConsulta.add(linea);
//                                    }
//                                }
//                                lineaEntrada.close();
//                            } catch (IOException ex) {
//                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                            }
//                        } catch (FileNotFoundException ex) {
//                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                        }
//
//                        Integer Convenio = archivoConvenio.getConvenio();
//                        String TipoConsulta = archivoConvenio.getTipoconsulta();
//                        if (TipoConsulta == null || TipoConsulta.equals("")){
//                            TipoConsulta = null;
//                        }else{
//                            TipoConsulta = TipoConsulta.trim();
//                        }
//                        String ClaseConsulta = archivoConvenio.getClaseConsulta();
//                        if(ClaseConsulta == null || ClaseConsulta.equals("")){
//                            ClaseConsulta = null;
//                        }else{
//                            ClaseConsulta = ClaseConsulta.trim();
//                        }
//                        String CampoAdicional = archivoConvenio.getCamposAdicionales();
//                        if(CampoAdicional == null || CampoAdicional.equals("")){
//                            CampoAdicional = null;
//                        }else{
//                            CampoAdicional = CampoAdicional.trim();
//                        }
//                        String TablasConsulta = archivoConvenio.getTablasConsulta();
//                        if (TablasConsulta == null || TablasConsulta.equals("")){
//                            TablasConsulta = null;
//                        }else{
//                            TablasConsulta = TablasConsulta.trim();
//                        }
//
//                        ANIGenericController<Convenio> daoANIconvenio = new ANIGenericController<Convenio>(Convenio.class);
//                        Convenio convenio = daoANIconvenio.find(Convenio);
//
//                        FechaN = convenio.getConvFchNacimiento().toString();
//                        LugarN = convenio.getConvLugNacimiento().toString();
//                        FechaD = convenio.getConvFchDefuncion().toString();
//                        LugarD = convenio.getConvLugDefuncion().toString();
//
//                        if (buscarTablaConsulta(TablasConsulta, PropertyGetter.getConfigProperty("REPORTE_DEFUNCION"))) {
//                            if (PropertyGetter.getConfigProperty("DOCUMENTO").equals(ClaseConsulta)) {
//
//                                for (int j = 0; j < datosParaConsulta.size(); j++) {
//
//                                    String dato = datosParaConsulta.get(j);
//                                    String[] archivoRD = dato.split(";");
//
//                                    if (CampoAdicional != null) {
//                                        if (CampoAdicional.equals((PropertyGetter.getConfigProperty("FECHA_DEFUNCION") + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION")).toString())) {
//                                            try {
//                                                consultaDocumentoRD(TipoConsulta, TipoConsulta, archivoRD[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, archivoRD[1], archivoRD[2], dato);
//                                            } catch (IOException ex) {
//                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                            }
//                                        } else {
//                                            if (PropertyGetter.getConfigProperty("FECHA_DEFUNCION").equals(CampoAdicional)) {
//                                                try {
//                                                    consultaDocumentoRD(TipoConsulta, TipoConsulta, archivoRD[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, archivoRD[1], null, dato);
//                                                } catch (IOException ex) {
//                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                }
//                                            } else {
//                                                try {
//                                                    consultaDocumentoRD(TipoConsulta, TipoConsulta, archivoRD[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, null, archivoRD[1], dato);
//                                                } catch (IOException ex) {
//                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                }
//                                            }
//                                        }
//                                    } else {
//                                        try {
//                                            consultaDocumentoRD(TipoConsulta, TipoConsulta, archivoRD[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, null, null, dato);
//                                        } catch (IOException ex) {
//                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                        }
//                                    }
//                                }
//                            } else {
//                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta) || PropertyGetter.getConfigProperty("NOMBRE_PARTICULA").equals(ClaseConsulta)) {
//
//                                    for (int j = 0; j < datosParaConsulta.size(); j++) {
//
//                                        String dato = datosParaConsulta.get(j);
//                                        String[] archivoRD = dato.split(";");
//
//                                        if (CampoAdicional != null) {
//                                            String[] nombreCamposAdicionales = CampoAdicional.split(";");
//                                            if (CampoAdicional.equals((PropertyGetter.getConfigProperty("FECHA_DEFUNCION") + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION")).toString())) {
//                                                try {
//                                                    if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                        consultaNombresRD(TipoConsulta, TipoConsulta, archivoRD[2], archivoRD[3], archivoRD[0], archivoRD[1], null, CampoAdicional, archivoRD[4], archivoRD[5], archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                    } else {
//                                                        consultaNombresRD(TipoConsulta, TipoConsulta, archivoRD[3], archivoRD[4], archivoRD[0], archivoRD[2], archivoRD[1], CampoAdicional, archivoRD[5], archivoRD[6], archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                    }
//                                                } catch (IOException ex) {
//                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                }
//                                            } else {
//                                                if (PropertyGetter.getConfigProperty("FECHA_DEFUNCION").equals(nombreCamposAdicionales[0])) {
//                                                    try {
//                                                        if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                            consultaNombresRD(TipoConsulta, TipoConsulta, archivoRD[2], archivoRD[3], archivoRD[0], archivoRD[1], null, CampoAdicional, archivoRD[4], null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                        } else {
//                                                            consultaNombresRD(TipoConsulta, TipoConsulta, archivoRD[3], archivoRD[4], archivoRD[0], archivoRD[2], archivoRD[1], CampoAdicional, archivoRD[5], null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                        }
//                                                    } catch (IOException ex) {
//                                                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                    }
//                                                } else {
//                                                    try {
//                                                        if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                            consultaNombresRD(TipoConsulta, TipoConsulta, archivoRD[2], archivoRD[3], archivoRD[0], archivoRD[1], null, CampoAdicional, null, archivoRD[4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                        } else {
//                                                            consultaNombresRD(TipoConsulta, TipoConsulta, archivoRD[3], archivoRD[4], archivoRD[0], archivoRD[2], archivoRD[1], CampoAdicional, null, archivoRD[5], archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                        }
//                                                    } catch (IOException ex) {
//                                                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                    }
//                                                }
//                                            }
//                                        } else {
//                                            try {
//                                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                    if (archivoRD.length == 4) {
//                                                        consultaNombresRD(TipoConsulta, TipoConsulta, archivoRD[2], archivoRD[3], archivoRD[0], archivoRD[1], null, CampoAdicional, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                    } else {
//                                                        consultaNombresRD(TipoConsulta, TipoConsulta, archivoRD[2], null, archivoRD[0], archivoRD[1], null, CampoAdicional, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                    }
//                                                } else {
//                                                    if (archivoRD.length == 4) {
//                                                        consultaNombresRD(TipoConsulta, TipoConsulta, archivoRD[3], archivoRD[4], archivoRD[0], archivoRD[2], archivoRD[1], CampoAdicional, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                    } else {
//                                                        consultaNombresRD(TipoConsulta, TipoConsulta, archivoRD[3], null, archivoRD[0], archivoRD[2], archivoRD[1], CampoAdicional, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                    }
//                                                }
//                                            } catch (IOException ex) {
//                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                            }
//                                        }
//                                    }
//                                }
//                            }
//                        } else {
//                            if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA").equals(TipoConsulta)) {
//                                Integer posFN = -1;
//                                Integer posLN = -1;
//                                Integer posFD = -1;
//                                Integer posLD = -1;
//
//                                if (CampoAdicional != null) {
//                                    String[] adicion = CampoAdicional.split(";");
//                                    for (int i = 0; i < adicion.length; i++) {
//                                        if (PropertyGetter.getConfigProperty("FECHA_NACIMIENTO").equals(adicion[i])) {
//                                            posFN = i;
//                                        }
//                                        if (PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO").equals(adicion[i])) {
//                                            posLN = i;
//                                        }
//                                        if (PropertyGetter.getConfigProperty("FECHA_DEFUNCION").equals(adicion[i])) {
//                                            posFD = i;
//                                        }
//                                        if (PropertyGetter.getConfigProperty("LUGAR_DEFUNCION").equals(adicion[i])) {
//                                            posLD = i;
//                                        }
//                                    }
//                                }
//                                for (int j = 0; j < datosParaConsulta.size(); j++) {
//                                    estadoDato = PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_EN_PROCESO");
//
//                                    if (buscarTablaConsulta(TablasConsulta, PropertyGetter.getConfigProperty("SIGLAS_TABLA_BUSQUEDA_ANI"))) {
//                                        //busqueda en ANI
//                                        String camposAdicion = null;
//                                        if (CampoAdicional != null) {
//                                            if (CampoAdicional.contains(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
//                                                camposAdicion = PropertyGetter.getConfigProperty("FECHA_NACIMIENTO");
//                                                if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                    camposAdicion = camposAdicion + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO");
//                                                }
//                                            } else {
//                                                if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                    camposAdicion = PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO");
//                                                }
//                                            }
//                                        }
//                                        if (PropertyGetter.getConfigProperty("DOCUMENTO").equals(ClaseConsulta)) {
//
//                                            String dato = datosParaConsulta.get(j);
//                                            String[] archivoANI = dato.split(";");
//
//                                            if (camposAdicion != null) {
//                                                if ((PropertyGetter.getConfigProperty("FECHA_NACIMIENTO") + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO")).equals(camposAdicion)) {
//                                                    try {
//                                                        estadoDato = consultaDocumentoANI(Integer.valueOf(archivoANI[0]), archivoConvenio.getNombreArchivo().toString(), camposAdicion, archivoANI[posFN + 1], archivoANI[posLN + 1], dato);
//                                                    } catch (IOException ex) {
//                                                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                    }
//                                                } else {
//                                                    if (PropertyGetter.getConfigProperty("FECHA_NACIMIENTO").equals(camposAdicion)) {
//                                                        try {
//                                                            estadoDato = consultaDocumentoANI(Integer.valueOf(archivoANI[0]), archivoConvenio.getNombreArchivo().toString(), camposAdicion, archivoANI[posFN + 1], null, dato);
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    } else {
//                                                        try {
//                                                            estadoDato = consultaDocumentoANI(Integer.valueOf(archivoANI[0]), archivoConvenio.getNombreArchivo().toString(), camposAdicion, null, archivoANI[posLN + 1], dato);
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    }
//                                                }
//                                            } else {
//                                                try {
//                                                    estadoDato = consultaDocumentoANI(Integer.valueOf(archivoANI[0]), archivoConvenio.getNombreArchivo().toString(), camposAdicion, null, null, dato);
//                                                } catch (IOException ex) {
//                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                }
//                                            }
//                                            //}
//                                        } else {
//                                            if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta) || PropertyGetter.getConfigProperty("NOMBRE_PARTICULA").equals(ClaseConsulta)) {
//
//                                                //for (int j = 0; j < datosParaConsulta.size(); j++) {
//                                                String dato = datosParaConsulta.get(j);
//                                                String[] archivoANI = dato.split(";");
//
//                                                if (camposAdicion != null) {
//                                                    if (camposAdicion.equals(PropertyGetter.getConfigProperty("FECHA_NACIMEINTO") + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                        try {
//                                                            if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                estadoDato = consultaNombresANI(TipoConsulta, TipoConsulta, archivoANI[2], archivoANI[3], archivoANI[0], archivoANI[1], null, camposAdicion, archivoANI[posFN + 4], archivoANI[posLN + 4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                            } else {
//                                                                estadoDato = consultaNombresANI(TipoConsulta, TipoConsulta, archivoANI[3], archivoANI[4], archivoANI[0], archivoANI[2], archivoANI[1], camposAdicion, archivoANI[posFN + 5], archivoANI[posLN + 5], archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                            }
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    } else {
//                                                        if (PropertyGetter.getConfigProperty("FECHA_NACIMIENTO").equals(camposAdicion)) {
//                                                            try {
//                                                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                    estadoDato = consultaNombresANI(TipoConsulta, TipoConsulta, archivoANI[2], archivoANI[3], archivoANI[0], archivoANI[1], null, camposAdicion, archivoANI[posFN + 4], null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                } else {
//                                                                    estadoDato = consultaNombresANI(TipoConsulta, TipoConsulta, archivoANI[3], archivoANI[4], archivoANI[0], archivoANI[2], archivoANI[1], camposAdicion, archivoANI[posFN + 5], null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                }
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        } else {
//                                                            try {
//                                                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                    estadoDato = consultaNombresANI(TipoConsulta, TipoConsulta, archivoANI[2], archivoANI[3], archivoANI[0], archivoANI[1], null, camposAdicion, null, archivoANI[posLN + 4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                } else {
//                                                                    estadoDato = consultaNombresANI(TipoConsulta, TipoConsulta, archivoANI[3], archivoANI[4], archivoANI[0], archivoANI[2], archivoANI[1], camposAdicion, null, archivoANI[posLN + 5], archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                }
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        }
//                                                    }
//                                                } else {
//                                                    try {
//                                                        if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                            if (archivoANI.length == 4) {
//                                                                estadoDato = consultaNombresANI(TipoConsulta, TipoConsulta, archivoANI[2], archivoANI[3], archivoANI[0], archivoANI[1], null, camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                            } else {
//                                                                estadoDato = consultaNombresANI(TipoConsulta, TipoConsulta, archivoANI[2], null, archivoANI[0], archivoANI[1], null, camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                            }
//                                                        } else {
//                                                            if (archivoANI.length == 4) {
//                                                                estadoDato = consultaNombresANI(TipoConsulta, TipoConsulta, archivoANI[3], archivoANI[4], archivoANI[0], archivoANI[2], archivoANI[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                            } else {
//                                                                estadoDato = consultaNombresANI(TipoConsulta, TipoConsulta, archivoANI[3], null, archivoANI[0], archivoANI[2], archivoANI[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                            }
//                                                        }
//                                                    } catch (IOException ex) {
//                                                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                    }
//                                                }
//                                            }
//                                        }
//                                    }
//                                    //paso 10
//                                    if (buscarTablaConsulta(TablasConsulta, PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"))) {
//                                        //busqueda en RCD
//                                        String camposAdicion = null;
//                                        if (CampoAdicional != null) {
//                                            if (CampoAdicional.contains(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
//                                                camposAdicion = PropertyGetter.getConfigProperty("FECHA_NACIMIENTO");
//                                                if (CampoAdicional.contains(PropertyGetter.getConfigProperty("FECHA_DEFUNCION"))) {
//                                                    camposAdicion = camposAdicion + ";" + PropertyGetter.getConfigProperty("FECHA_DEFUNCION");
//                                                    if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
//                                                        camposAdicion = camposAdicion + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION");
//                                                    }
//                                                } else {
//                                                    if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
//                                                        camposAdicion = camposAdicion + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION");
//                                                    }
//                                                }
//                                            } else {
//                                                if (CampoAdicional.contains(PropertyGetter.getConfigProperty("FECHA_DEFUNCION"))) {
//                                                    camposAdicion = PropertyGetter.getConfigProperty("FECHA_DEFUNCION");
//                                                    if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
//                                                        camposAdicion = camposAdicion + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION");
//                                                    }
//                                                } else {
//                                                    if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
//                                                        camposAdicion = PropertyGetter.getConfigProperty("LUGAR_DEFUNCION");
//                                                    }
//                                                }
//                                            }
//                                        }
//                                        if (PropertyGetter.getConfigProperty("DOCUMENTO").equals(ClaseConsulta)) {
//
//                                            String dato = datosParaConsulta.get(j);
//                                            String[] archivoRCD = dato.split(";");
//
//                                            if (camposAdicion != null) {
//                                                if ((PropertyGetter.getConfigProperty("FECHA_NACIMIENTO") + ";" + PropertyGetter.getConfigProperty("FECHA_DEFUNCION") + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION")).equals(camposAdicion)) {
//                                                    try {
//                                                        estadoDato = consultaDocumentoRCD(TipoConsulta, TipoConsulta, archivoRCD[0], archivoConvenio.getNombreArchivo().toString(), camposAdicion, archivoRCD[posFD + 1], archivoRCD[posLD + 1], dato, archivoRCD[posLN + 1]);
//                                                    } catch (IOException ex) {
//                                                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                    }
//                                                } else {
//                                                    if ((PropertyGetter.getConfigProperty("FECHA_DEFUNCION") + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION")).equals(camposAdicion)) {
//                                                        try {
//                                                            estadoDato = consultaDocumentoRCD(TipoConsulta, TipoConsulta, archivoRCD[0], archivoConvenio.getNombreArchivo().toString(), camposAdicion, archivoRCD[posFD + 1], archivoRCD[posLD + 1], dato, null);
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    } else {
//                                                        if (PropertyGetter.getConfigProperty("FECHA_DEFUNCION").equals(camposAdicion)) {
//                                                            try {
//                                                                estadoDato = consultaDocumentoRCD(TipoConsulta, TipoConsulta, archivoRCD[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, archivoRCD[posFD + 1], null, dato, null);
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        } else {
//                                                            try {
//                                                                estadoDato = consultaDocumentoRCD(TipoConsulta, TipoConsulta, archivoRCD[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, null, archivoRCD[posLD + 1], dato, null);
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        }
//                                                    }
//                                                }
//                                            } else {
//                                                try {
//                                                    estadoDato = consultaDocumentoRCD(TipoConsulta, TipoConsulta, archivoRCD[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, null, null, dato, null);
//                                                } catch (IOException ex) {
//                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                }
//                                            }
//                                        } else {
//                                            if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta) || PropertyGetter.getConfigProperty("NOMBRE_PARTICULA").equals(ClaseConsulta)) {
//
//                                                String dato = datosParaConsulta.get(j);
//                                                String[] archivoRCD = dato.split(";");
//
//                                                if (camposAdicion != null) {
//                                                    if (camposAdicion.equals(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO") + ";" + PropertyGetter.getConfigProperty("FECHA_DEFUNCION") + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
//                                                        try {
//                                                            if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[2], archivoRCD[3], archivoRCD[0], archivoRCD[1], null, camposAdicion, archivoRCD[posFD + 4], archivoRCD[posLD + 4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato, archivoRCD[posLN + 4]);
//                                                            } else {
//                                                                estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[3], archivoRCD[4], archivoRCD[0], archivoRCD[2], archivoRCD[1], camposAdicion, archivoRCD[posFD + 5], archivoRCD[posLD + 5], archivoConvenio.getNombreArchivo().toString(), "NP", dato, archivoRCD[posLN + 5]);
//                                                            }
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    } else {
//                                                        if (camposAdicion.equals(PropertyGetter.getConfigProperty("FECHA_DEFUNCION") + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
//                                                            try {
//                                                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                    estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[2], archivoRCD[3], archivoRCD[0], archivoRCD[1], null, camposAdicion, archivoRCD[posFD + 4], archivoRCD[posLD + 4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato, null);
//                                                                } else {
//                                                                    estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[3], archivoRCD[4], archivoRCD[0], archivoRCD[2], archivoRCD[1], camposAdicion, archivoRCD[posFD + 5], archivoRCD[posLD + 5], archivoConvenio.getNombreArchivo().toString(), "NP", dato, null);
//                                                                }
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        } else {
//                                                            if (PropertyGetter.getConfigProperty("FECHA_DEFUNCION").equals(camposAdicion)) {
//                                                                try {
//                                                                    if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                        estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[2], archivoRCD[3], archivoRCD[0], archivoRCD[1], null, camposAdicion, archivoRCD[posFD + 4], null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato, null);
//                                                                    } else {
//                                                                        estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[3], archivoRCD[4], archivoRCD[0], archivoRCD[2], archivoRCD[1], camposAdicion, archivoRCD[posFD + 5], null, archivoConvenio.getNombreArchivo().toString(), "NP", dato, null);
//                                                                    }
//                                                                } catch (IOException ex) {
//                                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                }
//                                                            } else {
//                                                                try {
//                                                                    if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                        estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[2], archivoRCD[3], archivoRCD[0], archivoRCD[1], null, camposAdicion, null, archivoRCD[posLD + 4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato, null);
//                                                                    } else {
//                                                                        estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[3], archivoRCD[4], archivoRCD[0], archivoRCD[2], archivoRCD[1], camposAdicion, null, archivoRCD[posLD + 5], archivoConvenio.getNombreArchivo().toString(), "NP", dato, null);
//                                                                    }
//                                                                } catch (IOException ex) {
//                                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                }
//                                                            }
//                                                        }
//                                                    }
//                                                } else {
//                                                    try {
//                                                        if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                            if (archivoRCD.length == 4) {
//                                                                estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[2], archivoRCD[3], archivoRCD[0], archivoRCD[1], null, camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato, null);
//                                                            } else {
//                                                                estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[2], null, archivoRCD[0], archivoRCD[1], null, camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato, null);
//                                                            }
//                                                        } else {
//                                                            if (archivoRCD.length == 4) {
//                                                                estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[3], archivoRCD[4], archivoRCD[0], archivoRCD[2], archivoRCD[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato, null);
//                                                            } else {
//                                                                estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[3], null, archivoRCD[0], archivoRCD[2], archivoRCD[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato, null);
//                                                            }
//                                                        }
//                                                    } catch (IOException ex) {
//                                                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                    }
//                                                }
//                                            }
//                                        }
//
//                                    }
//                                    //paso12
//                                    if (buscarTablaConsulta(TablasConsulta, PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"))) {
//                                        //busqueda en RCN
//                                        String camposAdicion = null;
//                                        if (CampoAdicional != null) {
//                                            if (CampoAdicional.contains(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
//                                                camposAdicion = PropertyGetter.getConfigProperty("FECHA_NACIMIENTO");
//                                                if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                    camposAdicion = camposAdicion + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO");
//                                                }
//                                            } else {
//                                                if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                    camposAdicion = PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO");
//                                                }
//                                            }
//                                        }
//                                        if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA").equals(TipoConsulta)) {
//                                            if (PropertyGetter.getConfigProperty("DOCUMENTO").equals(ClaseConsulta)) {
//
//                                                String dato = datosParaConsulta.get(j);
//                                                String[] archivoRCN = dato.split(";");
//
//                                                if (camposAdicion != null) {
//                                                    if ((PropertyGetter.getConfigProperty("FECHA_NACIMIENTO") + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO")).equals(camposAdicion)) {
//                                                        try {
//                                                            estadoDato = consultaDocumentoRCN(TipoConsulta, TipoConsulta, archivoRCN[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, archivoRCN[posFN + 1], archivoRCN[posLN + 1], dato);
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    } else {
//                                                        if (PropertyGetter.getConfigProperty("FECHA_NACIMIENTO").equals(camposAdicion)) {
//                                                            try {
//                                                                estadoDato = consultaDocumentoRCN(TipoConsulta, TipoConsulta, archivoRCN[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, archivoRCN[posFN + 1], null, dato);
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        } else {
//                                                            try {
//                                                                estadoDato = consultaDocumentoRCN(TipoConsulta, TipoConsulta, archivoRCN[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, null, archivoRCN[posLN + 1], dato);
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        }
//                                                    }
//                                                } else {
//                                                    try {
//                                                        estadoDato = consultaDocumentoRCN(TipoConsulta, TipoConsulta, archivoRCN[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, null, null, dato);
//                                                    } catch (IOException ex) {
//                                                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                    }
//                                                }
//                                            } else {
//                                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta) || PropertyGetter.getConfigProperty("NOMBRE_PARTICULA").equals(ClaseConsulta)) {
//
//                                                    String dato = datosParaConsulta.get(j);
//                                                    String[] archivoRCN = dato.split(";");
//
//                                                    if (camposAdicion != null) {
//                                                        if (camposAdicion.equals(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO") + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                            try {
//                                                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                    estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[2], archivoRCN[3], archivoRCN[0], archivoRCN[1], null, camposAdicion, archivoRCN[posFN + 4], archivoRCN[posLN + 4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                } else {
//                                                                    estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[3], archivoRCN[4], archivoRCN[0], archivoRCN[2], archivoRCN[1], camposAdicion, archivoRCN[posFN + 5], archivoRCN[posLN + 5], archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                }
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        } else {
//                                                            if (PropertyGetter.getConfigProperty("FECHA_NACIMIENTO").equals(camposAdicion)) {
//                                                                try {
//                                                                    if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                        estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[2], archivoRCN[3], archivoRCN[0], archivoRCN[1], null, camposAdicion, archivoRCN[posFN + 4], null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                    } else {
//                                                                        estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[3], archivoRCN[4], archivoRCN[0], archivoRCN[2], archivoRCN[1], camposAdicion, archivoRCN[posFN + 5], null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                    }
//                                                                } catch (IOException ex) {
//                                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                }
//                                                            } else {
//                                                                try {
//                                                                    if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                        estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[2], archivoRCN[3], archivoRCN[0], archivoRCN[1], null, camposAdicion, null, archivoRCN[posLN + 4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                    } else {
//                                                                        estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[3], archivoRCN[4], archivoRCN[0], archivoRCN[2], archivoRCN[1], camposAdicion, null, archivoRCN[posLN + 5], archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                    }
//                                                                } catch (IOException ex) {
//                                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                }
//                                                            }
//                                                        }
//                                                    } else {
//                                                        try {
//                                                            if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                if (archivoRCN.length == 4) {
//                                                                    estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[2], archivoRCN[3], archivoRCN[0], archivoRCN[1], null, camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                } else {
//                                                                    estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[2], null, archivoRCN[0], archivoRCN[1], null, camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                }
//                                                            } else {
//                                                                if (archivoRCN.length == 4) {
//                                                                    estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[3], archivoRCN[4], archivoRCN[0], archivoRCN[2], archivoRCN[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                } else {
//                                                                    estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[3], null, archivoRCN[0], archivoRCN[2], archivoRCN[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                }
//                                                            }
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    }
//                                                }
//                                            }
//                                        }
//
//                                    }
//                                    //paso14
//                                    if (buscarTablaConsulta(TablasConsulta, PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))) {
//                                        //busqueda en RCM
//                                        String camposAdicion = null;
//                                        if (CampoAdicional != null) {
//                                            if (CampoAdicional.contains(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
//                                                camposAdicion = PropertyGetter.getConfigProperty("FECHA_NACIMIENTO");
//                                                if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                    camposAdicion = camposAdicion + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO");
//                                                }
//                                            } else {
//                                                if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                    camposAdicion = PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO");
//                                                }
//                                            }
//                                        }
//                                        if (PropertyGetter.getConfigProperty("DOCUMENTO").equals(ClaseConsulta)) {
//
//                                            String dato = datosParaConsulta.get(j);
//                                            String[] archivoRCM = dato.split(";");
//
//                                            if (camposAdicion != null) {
//                                                if ((PropertyGetter.getConfigProperty("FECHA_NACIMIENTO") + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO")).equals(camposAdicion)) {
//                                                    try {
//                                                        estadoDato = consultaDocumentoRCM(TipoConsulta, TipoConsulta, archivoRCM[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, archivoRCM[posFN + 1], archivoRCM[posLN + 1], dato);
//                                                    } catch (IOException ex) {
//                                                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                    }
//                                                } else {
//                                                    if (PropertyGetter.getConfigProperty("FECHA_NACIMIENTO").equals(camposAdicion)) {
//                                                        try {
//                                                            estadoDato = consultaDocumentoRCM(TipoConsulta, TipoConsulta, archivoRCM[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, archivoRCM[posFN + 1], null, dato);
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    } else {
//                                                        try {
//                                                            estadoDato = consultaDocumentoRCM(TipoConsulta, TipoConsulta, archivoRCM[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, null, archivoRCM[posLN + 1], dato);
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    }
//                                                }
//                                            } else {
//                                                try {
//                                                    estadoDato = consultaDocumentoRCM(TipoConsulta, TipoConsulta, archivoRCM[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, null, null, dato);
//                                                } catch (IOException ex) {
//                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                }
//                                            }
//                                        } else {
//                                            if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta) || PropertyGetter.getConfigProperty("NOMBRE_PARTICULA").equals(ClaseConsulta)) {
//
//                                                String dato = datosParaConsulta.get(j);
//                                                String[] archivoRCM = dato.split(";");
//
//                                                if (camposAdicion != null) {
//                                                    if (camposAdicion.equals(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO") + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                        try {
//                                                            if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta.trim())) {
//                                                                estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, archivoRCM[posFN + 4], archivoRCM[posLN + 5], archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                            } else {
//                                                                estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, archivoRCM[posFN + 4], archivoRCM[posLN + 5], archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                            }
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    } else {
//                                                        if (PropertyGetter.getConfigProperty("FECHA_NACIMIENTO").equals(camposAdicion)) {
//                                                            try {
//                                                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                    estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, archivoRCM[posFN + 4], null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                } else {
//                                                                    estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, archivoRCM[posFN + 4], null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                }
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        } else {
//                                                            try {
//                                                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                    estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, null, archivoRCM[posLN + 4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                } else {
//                                                                    estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, null, archivoRCM[posLN + 4], archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                }
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        }
//                                                    }
//                                                } else {
//                                                    try {
//                                                        if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                            if (archivoRCM.length == 4) {
//                                                                estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                            } else {
//                                                                estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], null, archivoRCM[0], archivoRCM[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                            }
//                                                        } else {
//                                                            if (archivoRCM.length == 4) {
//                                                                estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                            } else {
//                                                                estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], null, archivoRCM[0], archivoRCM[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                            }
//                                                        }
//                                                    } catch (IOException ex) {
//                                                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                    }
//                                                }
//                                            }
//                                        }
//
//                                    }
//                                }
//
//                            } else {//paso 9
//                                Integer posFN = -1;
//                                Integer posLN = -1;
//                                Integer posFD = -1;
//                                Integer posLD = -1;
//
//                                if (CampoAdicional != null) {
//                                    String[] adicion = CampoAdicional.split(";");
//                                    for (int i = 0; i < adicion.length; i++) {
//                                        if (PropertyGetter.getConfigProperty("FECHA_NACIMIENTO").equals(adicion[i])) {
//                                            posFN = i;
//                                        }
//                                        if (PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO").equals(adicion[i])) {
//                                            posLN = i;
//                                        }
//                                        if (PropertyGetter.getConfigProperty("FECHA_DEFUNCION").equals(adicion[i])) {
//                                            posFD = i;
//                                        }
//                                        if (PropertyGetter.getConfigProperty("LUGAR_DEFUNCION").equals(adicion[i])) {
//                                            posLD = i;
//                                        }
//                                    }
//                                }
//                                for (int j = 0; j < datosParaConsulta.size(); j++) {
//                                    estadoDato = PropertyGetter.getConfigProperty("DATO_BUSQUEDA_ESTADO_EN_PROCESO");
//
//                                    if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD").equals(TipoConsulta)) {
//                                        //for (int j = 0; j < datosParaConsulta.size(); j++) {
//
//                                        if (buscarTablaConsulta(TablasConsulta, PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"))) {
//                                            //busqueda en TI
//                                            String camposAdicion = null;
//                                            if (CampoAdicional != null) {
//                                                if (CampoAdicional.contains(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
//                                                    camposAdicion = PropertyGetter.getConfigProperty("FECHA_NACIMIENTO");
//                                                    if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                        camposAdicion = camposAdicion + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO");
//                                                    }
//                                                } else {
//                                                    if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                        camposAdicion = PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO");
//                                                    }
//                                                }
//                                            }
//                                            if (PropertyGetter.getConfigProperty("DOCUMENTO").equals(ClaseConsulta)) {
//
//                                                String dato = datosParaConsulta.get(j);
//                                                String[] archivoTI = dato.split(";");
//
//                                                if (camposAdicion != null) {
//                                                    if ((PropertyGetter.getConfigProperty("FECHA_NACIMIENTO") + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO")).equals(camposAdicion)) {
//                                                        try {
//                                                            estadoDato = consultaDocumentoTI(archivoTI[0], archivoConvenio.getNombreArchivo().toString(), camposAdicion, archivoTI[1], archivoTI[2], dato);
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    } else {
//                                                        if (PropertyGetter.getConfigProperty("FECHA_NACIMIENTO").equals(camposAdicion)) {
//                                                            try {
//                                                                estadoDato = consultaDocumentoTI(archivoTI[0], archivoConvenio.getNombreArchivo().toString(), camposAdicion, archivoTI[1], null, dato);
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        } else {
//                                                            try {
//                                                                estadoDato = consultaDocumentoTI(archivoTI[0], archivoConvenio.getNombreArchivo().toString(), camposAdicion, null, archivoTI[1], dato);
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        }
//                                                    }
//                                                } else {
//                                                    try {
//                                                        estadoDato = consultaDocumentoTI(archivoTI[0], archivoConvenio.getNombreArchivo().toString(), camposAdicion, null, null, dato);
//                                                    } catch (IOException ex) {
//                                                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                    }
//                                                }
//
//                                                //}
//                                            } else {
//                                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta) || PropertyGetter.getConfigProperty("NOMBRE_PARTICULA").equals(ClaseConsulta)) {
//
//                                                    String dato = datosParaConsulta.get(j);
//                                                    String[] archivoTI = dato.split(";");
//
//                                                    if (camposAdicion != null) {
//                                                        if (camposAdicion.equals(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO") + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                            try {
//                                                                estadoDato = consultaNombresTI(TipoConsulta, TipoConsulta, archivoTI[2], archivoTI[3], archivoTI[0], archivoTI[1], camposAdicion, archivoTI[4], archivoTI[5], archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        } else {
//                                                            if (PropertyGetter.getConfigProperty("FECHA_NACIMIENTO").equals(camposAdicion)) {
//                                                                try {
//                                                                    estadoDato = consultaNombresTI(TipoConsulta, TipoConsulta, archivoTI[2], archivoTI[3], archivoTI[0], archivoTI[1], camposAdicion, archivoTI[4], null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//
//                                                                } catch (IOException ex) {
//                                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                }
//                                                            } else {
//                                                                try {
//                                                                    estadoDato = consultaNombresTI(TipoConsulta, TipoConsulta, archivoTI[2], archivoTI[3], archivoTI[0], archivoTI[1], camposAdicion, null, archivoTI[4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//
//                                                                } catch (IOException ex) {
//                                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                }
//                                                            }
//                                                        }
//                                                    } else {
//                                                        try {
//                                                            if (archivoTI.length == 4) {
//                                                                estadoDato = consultaNombresTI(TipoConsulta, TipoConsulta, archivoTI[2], archivoTI[3], archivoTI[0], archivoTI[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                            } else {
//                                                                estadoDato = consultaNombresTI(TipoConsulta, TipoConsulta, archivoTI[2], null, archivoTI[0], archivoTI[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                            }
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    }
//                                                    //}
//                                                }
//                                            }
//                                        }
//                                        if (buscarTablaConsulta(TablasConsulta, PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"))) {
//                                            //busqueda en RCD
//                                            String camposAdicion = null;
//                                            if (CampoAdicional != null) {
//                                                if (CampoAdicional.contains(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
//                                                    camposAdicion = PropertyGetter.getConfigProperty("FECHA_NACIMIENTO");
//                                                    if (CampoAdicional.contains(PropertyGetter.getConfigProperty("FECHA_DEFUNCION"))) {
//                                                        camposAdicion = camposAdicion + ";" + PropertyGetter.getConfigProperty("FECHA_DEFUNCION");
//                                                        if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
//                                                            camposAdicion = camposAdicion + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION");
//                                                        }
//                                                    } else {
//                                                        if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
//                                                            camposAdicion = camposAdicion + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION");
//                                                        }
//                                                    }
//                                                } else {
//                                                    if (CampoAdicional.contains(PropertyGetter.getConfigProperty("FECHA_DEFUNCION"))) {
//                                                        camposAdicion = PropertyGetter.getConfigProperty("FECHA_DEFUNCION");
//                                                        if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
//                                                            camposAdicion = camposAdicion + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION");
//                                                        }
//                                                    } else {
//                                                        if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
//                                                            camposAdicion = PropertyGetter.getConfigProperty("LUGAR_DEFUNCION");
//                                                        }
//                                                    }
//                                                }
//                                            }
//                                            if (PropertyGetter.getConfigProperty("DOCUMENTO").equals(ClaseConsulta)) {
//
//                                                String dato = datosParaConsulta.get(j);
//                                                String[] archivoRCD = dato.split(";");
//
//                                                if (camposAdicion != null) {
//                                                    if ((PropertyGetter.getConfigProperty("FECHA_NACIMIENTO") + ";" + PropertyGetter.getConfigProperty("FECHA_DEFUNCION") + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION")).equals(camposAdicion)) {
//                                                        try {
//                                                            estadoDato = consultaDocumentoRCD(TipoConsulta, TipoConsulta, archivoRCD[0], archivoConvenio.getNombreArchivo().toString(), camposAdicion, archivoRCD[posFD + 1], archivoRCD[posLD + 1], dato, archivoRCD[posLN + 1]);
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    } else {
//                                                        if ((PropertyGetter.getConfigProperty("FECHA_DEFUNCION") + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION")).equals(camposAdicion)) {
//                                                            try {
//                                                                estadoDato = consultaDocumentoRCD(TipoConsulta, TipoConsulta, archivoRCD[0], archivoConvenio.getNombreArchivo().toString(), camposAdicion, archivoRCD[posFD + 1], archivoRCD[posLD + 1], dato, null);
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        } else {
//                                                            if (PropertyGetter.getConfigProperty("FECHA_DEFUNCION").equals(camposAdicion)) {
//                                                                try {
//                                                                    estadoDato = consultaDocumentoRCD(TipoConsulta, TipoConsulta, archivoRCD[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, archivoRCD[posFD + 1], null, dato, null);
//                                                                } catch (IOException ex) {
//                                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                }
//                                                            } else {
//                                                                try {
//                                                                    estadoDato = consultaDocumentoRCD(TipoConsulta, TipoConsulta, archivoRCD[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, null, archivoRCD[posLD + 1], dato, null);
//                                                                } catch (IOException ex) {
//                                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                }
//                                                            }
//                                                        }
//                                                    }
//                                                } else {
//                                                    try {
//                                                        estadoDato = consultaDocumentoRCD(TipoConsulta, TipoConsulta, archivoRCD[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, null, null, dato, null);
//                                                    } catch (IOException ex) {
//                                                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                    }
//                                                }
//                                            } else {
//                                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta) || PropertyGetter.getConfigProperty("NOMBRE_PARTICULA").equals(ClaseConsulta)) {
//
//                                                    String dato = datosParaConsulta.get(j);
//                                                    String[] archivoRCD = dato.split(";");
//
//                                                    if (camposAdicion != null) {
//                                                        if (camposAdicion.equals(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO") + ";" + PropertyGetter.getConfigProperty("FECHA_DEFUNCION") + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
//                                                            try {
//                                                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                    estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[2], archivoRCD[3], archivoRCD[0], archivoRCD[1], null, camposAdicion, archivoRCD[posFD + 4], archivoRCD[posLD + 4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato, archivoRCD[posLN + 4]);
//                                                                } else {
//                                                                    estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[3], archivoRCD[4], archivoRCD[0], archivoRCD[2], archivoRCD[1], camposAdicion, archivoRCD[posFD + 5], archivoRCD[posLD + 5], archivoConvenio.getNombreArchivo().toString(), "NP", dato, archivoRCD[posLN + 5]);
//                                                                }
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        } else {
//                                                            if (camposAdicion.equals(PropertyGetter.getConfigProperty("FECHA_DEFUNCION") + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
//                                                                try {
//                                                                    if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                        estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[2], archivoRCD[3], archivoRCD[0], archivoRCD[1], null, camposAdicion, archivoRCD[posFD + 4], archivoRCD[posLD + 4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato, null);
//                                                                    } else {
//                                                                        estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[3], archivoRCD[4], archivoRCD[0], archivoRCD[2], archivoRCD[1], camposAdicion, archivoRCD[posFD + 5], archivoRCD[posLD + 5], archivoConvenio.getNombreArchivo().toString(), "NP", dato, null);
//                                                                    }
//                                                                } catch (IOException ex) {
//                                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                }
//                                                            } else {
//                                                                if (PropertyGetter.getConfigProperty("FECHA_DEFUNCION").equals(camposAdicion)) {
//                                                                    try {
//                                                                        if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                            estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[2], archivoRCD[3], archivoRCD[0], archivoRCD[1], null, camposAdicion, archivoRCD[posFD + 4], null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato, null);
//                                                                        } else {
//                                                                            estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[3], archivoRCD[4], archivoRCD[0], archivoRCD[2], archivoRCD[1], camposAdicion, archivoRCD[posFD + 5], null, archivoConvenio.getNombreArchivo().toString(), "NP", dato, null);
//                                                                        }
//                                                                    } catch (IOException ex) {
//                                                                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                    }
//                                                                } else {
//                                                                    try {
//                                                                        if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                            estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[2], archivoRCD[3], archivoRCD[0], archivoRCD[1], null, camposAdicion, null, archivoRCD[posLD + 4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato, null);
//                                                                        } else {
//                                                                            estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[3], archivoRCD[4], archivoRCD[0], archivoRCD[2], archivoRCD[1], camposAdicion, null, archivoRCD[posLD + 5], archivoConvenio.getNombreArchivo().toString(), "NP", dato, null);
//                                                                        }
//                                                                    } catch (IOException ex) {
//                                                                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                    }
//                                                                }
//                                                            }
//                                                        }
//                                                    } else {
//                                                        try {
//                                                            if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                if (archivoRCD.length == 4) {
//                                                                    estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[2], archivoRCD[3], archivoRCD[0], archivoRCD[1], null, camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato, null);
//                                                                } else {
//                                                                    estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[2], null, archivoRCD[0], archivoRCD[1], null, camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato, null);
//                                                                }
//                                                            } else {
//                                                                if (archivoRCD.length == 4) {
//                                                                    estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[3], archivoRCD[4], archivoRCD[0], archivoRCD[2], archivoRCD[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato, null);
//                                                                } else {
//                                                                    estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[3], null, archivoRCD[0], archivoRCD[2], archivoRCD[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato, null);
//                                                                }
//                                                            }
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    }
//                                                }
//                                            }
//                                        }
//                                        if (buscarTablaConsulta(TablasConsulta, PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"))) {
//                                            //busqueda en RCN
//                                            String camposAdicion = null;
//                                            if (CampoAdicional != null) {
//                                                if (CampoAdicional.contains(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
//                                                    camposAdicion = PropertyGetter.getConfigProperty("FECHA_NACIMIENTO");
//                                                    if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                        camposAdicion = camposAdicion + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO");
//                                                    }
//                                                } else {
//                                                    if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                        camposAdicion = PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO");
//                                                    }
//                                                }
//                                            }
//                                            if (PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA").equals(TipoConsulta)) {
//                                                if (PropertyGetter.getConfigProperty("DOCUMENTO").equals(ClaseConsulta)) {
//
//                                                    String dato = datosParaConsulta.get(j);
//                                                    String[] archivoRCN = dato.split(";");
//
//                                                    if (camposAdicion != null) {
//                                                        if ((PropertyGetter.getConfigProperty("FECHA_NACIMIENTO") + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO")).equals(camposAdicion)) {
//                                                            try {
//                                                                estadoDato = consultaDocumentoRCN(TipoConsulta, TipoConsulta, archivoRCN[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, archivoRCN[posFN + 1], archivoRCN[posLN + 1], dato);
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        } else {
//                                                            if (PropertyGetter.getConfigProperty("FECHA_NACIMIENTO").equals(camposAdicion)) {
//                                                                try {
//                                                                    estadoDato = consultaDocumentoRCN(TipoConsulta, TipoConsulta, archivoRCN[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, archivoRCN[posFN + 1], null, dato);
//                                                                } catch (IOException ex) {
//                                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                }
//                                                            } else {
//                                                                try {
//                                                                    estadoDato = consultaDocumentoRCN(TipoConsulta, TipoConsulta, archivoRCN[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, null, archivoRCN[posLN + 1], dato);
//                                                                } catch (IOException ex) {
//                                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                }
//                                                            }
//                                                        }
//                                                    } else {
//                                                        try {
//                                                            estadoDato = consultaDocumentoRCN(TipoConsulta, TipoConsulta, archivoRCN[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, null, null, dato);
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    }
//                                                } else {
//                                                    if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta) || PropertyGetter.getConfigProperty("NOMBRE_PARTICULA").equals(ClaseConsulta)) {
//
//                                                        String dato = datosParaConsulta.get(j);
//                                                        String[] archivoRCN = dato.split(";");
//
//                                                        if (camposAdicion != null) {
//                                                            if (camposAdicion.equals(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO") + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                                try {
//                                                                    if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                        estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[2], archivoRCN[3], archivoRCN[0], archivoRCN[1], null, camposAdicion, archivoRCN[posFN + 4], archivoRCN[posLN + 4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                    } else {
//                                                                        estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[3], archivoRCN[4], archivoRCN[0], archivoRCN[2], archivoRCN[1], camposAdicion, archivoRCN[posFN + 5], archivoRCN[posLN + 5], archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                    }
//                                                                } catch (IOException ex) {
//                                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                }
//                                                            } else {
//                                                                if (PropertyGetter.getConfigProperty("FECHA_NACIMIENTO").equals(camposAdicion)) {
//                                                                    try {
//                                                                        if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                            estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[2], archivoRCN[3], archivoRCN[0], archivoRCN[1], null, camposAdicion, archivoRCN[posFN + 4], null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                        } else {
//                                                                            estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[3], archivoRCN[4], archivoRCN[0], archivoRCN[2], archivoRCN[1], camposAdicion, archivoRCN[posFN + 5], null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                        }
//                                                                    } catch (IOException ex) {
//                                                                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                    }
//                                                                } else {
//                                                                    try {
//                                                                        if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                            estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[2], archivoRCN[3], archivoRCN[0], archivoRCN[1], null, camposAdicion, null, archivoRCN[posLN + 4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                        } else {
//                                                                            estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[3], archivoRCN[4], archivoRCN[0], archivoRCN[2], archivoRCN[1], camposAdicion, null, archivoRCN[posLN + 5], archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                        }
//                                                                    } catch (IOException ex) {
//                                                                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                    }
//                                                                }
//                                                            }
//                                                        } else {
//                                                            try {
//                                                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                    if (archivoRCN.length == 4) {
//                                                                        estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[2], archivoRCN[3], archivoRCN[0], archivoRCN[1], null, camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                    } else {
//                                                                        estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[2], null, archivoRCN[0], archivoRCN[1], null, camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                    }
//                                                                } else {
//                                                                    if (archivoRCN.length == 4) {
//                                                                        estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[3], archivoRCN[4], archivoRCN[0], archivoRCN[2], archivoRCN[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                    } else {
//                                                                        estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[3], null, archivoRCN[0], archivoRCN[2], archivoRCN[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                    }
//                                                                }
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        }
//                                                    }
//                                                }
//                                            }
//                                        }
//                                        if (buscarTablaConsulta(TablasConsulta, PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))) {
//                                            //busqueda en RCM
//                                            String camposAdicion = null;
//                                            if (CampoAdicional!= null) {
//                                                if (CampoAdicional.contains(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
//                                                    camposAdicion = PropertyGetter.getConfigProperty("FECHA_NACIMIENTO");
//                                                    if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                        camposAdicion = camposAdicion + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO");
//                                                    }
//                                                } else {
//                                                    if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                        camposAdicion = PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO");
//                                                    }
//                                                }
//                                            }
//                                            if (PropertyGetter.getConfigProperty("DOCUMENTO").equals(ClaseConsulta)) {
//
//                                                String dato = datosParaConsulta.get(j);
//                                                String[] archivoRCM = dato.split(";");
//
//                                                if (camposAdicion != null) {
//                                                    if ((PropertyGetter.getConfigProperty("FECHA_NACIMIENTO") + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO")).equals(camposAdicion)) {
//                                                        try {
//                                                            estadoDato = consultaDocumentoRCM(TipoConsulta, TipoConsulta, archivoRCM[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, archivoRCM[posFN + 1], archivoRCM[posLN + 1], dato);
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    } else {
//                                                        if (PropertyGetter.getConfigProperty("FECHA_NACIMIENTO").equals(camposAdicion)) {
//                                                            try {
//                                                                estadoDato = consultaDocumentoRCM(TipoConsulta, TipoConsulta, archivoRCM[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, archivoRCM[posFN + 1], null, dato);
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        } else {
//                                                            try {
//                                                                estadoDato = consultaDocumentoRCM(TipoConsulta, TipoConsulta, archivoRCM[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, null, archivoRCM[posLN + 1], dato);
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        }
//                                                    }
//                                                } else {
//                                                    try {
//                                                        estadoDato = consultaDocumentoRCM(TipoConsulta, TipoConsulta, archivoRCM[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, null, null, dato);
//                                                    } catch (IOException ex) {
//                                                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                    }
//                                                }
//                                            } else {
//                                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta) || PropertyGetter.getConfigProperty("NOMBRE_PARTICULA").equals(ClaseConsulta)) {
//
//                                                    String dato = datosParaConsulta.get(j);
//                                                    String[] archivoRCM = dato.split(";");
//
//                                                    if (camposAdicion != null) {
//                                                        if (camposAdicion.equals(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO") + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                            try {
//                                                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                    estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, archivoRCM[posFN + 4], archivoRCM[posLN + 5], archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                } else {
//                                                                    estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, archivoRCM[posFN + 4], archivoRCM[posLN + 5], archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                }
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        } else {
//                                                            if (PropertyGetter.getConfigProperty("FECHA_NACIMIENTO").equals(camposAdicion)) {
//                                                                try {
//                                                                    if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                        estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, archivoRCM[posFN + 4], null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                    } else {
//                                                                        estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, archivoRCM[posFN + 4], null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                    }
//                                                                } catch (IOException ex) {
//                                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                }
//                                                            } else {
//                                                                try {
//                                                                    if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                        estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, null, archivoRCM[posLN + 4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                    } else {
//                                                                        estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, null, archivoRCM[posLN + 4], archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                    }
//                                                                } catch (IOException ex) {
//                                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                }
//                                                            }
//                                                        }
//                                                    } else {
//                                                        try {
//                                                            if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                if (archivoRCM.length == 4) {
//                                                                    estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                } else {
//                                                                    estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], null, archivoRCM[0], archivoRCM[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                }
//                                                            } else {
//                                                                if (archivoRCM.length == 4) {
//                                                                    estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                } else {
//                                                                    estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], null, archivoRCM[0], archivoRCM[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                }
//                                                            }
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    }
//                                                }
//                                            }
//                                        }
//                                    } else {
//                                        if (buscarTablaConsulta(TablasConsulta, PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"))) {
//                                            //busqueda en RCD
//                                            String camposAdicion = null;
//                                            if (CampoAdicional!= null) {
//                                                if (CampoAdicional.contains(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
//                                                    camposAdicion = PropertyGetter.getConfigProperty("FECHA_NACIMIENTO");
//                                                    if (CampoAdicional.contains(PropertyGetter.getConfigProperty("FECHA_DEFUNCION"))) {
//                                                        camposAdicion = camposAdicion + ";" + PropertyGetter.getConfigProperty("FECHA_DEFUNCION");
//                                                        if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
//                                                            camposAdicion = camposAdicion + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION");
//                                                        }
//                                                    } else {
//                                                        if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
//                                                            camposAdicion = camposAdicion + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION");
//                                                        }
//                                                    }
//                                                } else {
//                                                    if (CampoAdicional.contains(PropertyGetter.getConfigProperty("FECHA_DEFUNCION"))) {
//                                                        camposAdicion = PropertyGetter.getConfigProperty("FECHA_DEFUNCION");
//                                                        if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
//                                                            camposAdicion = camposAdicion + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION");
//                                                        }
//                                                    } else {
//                                                        if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
//                                                            camposAdicion = PropertyGetter.getConfigProperty("LUGAR_DEFUNCION");
//                                                        }
//                                                    }
//                                                }
//                                            }
//                                            if (PropertyGetter.getConfigProperty("DOCUMENTO").equals(ClaseConsulta)) {
//
//                                                String dato = datosParaConsulta.get(j);
//                                                String[] archivoRCD = dato.split(";");
//
//                                                if (camposAdicion != null) {
//                                                    if ((PropertyGetter.getConfigProperty("FECHA_NACIMIENTO") + ";" + PropertyGetter.getConfigProperty("FECHA_DEFUNCION") + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION")).equals(camposAdicion)) {
//                                                        try {
//                                                            estadoDato = consultaDocumentoRCD(TipoConsulta, TipoConsulta, archivoRCD[0], archivoConvenio.getNombreArchivo().toString(), camposAdicion, archivoRCD[posFD + 1], archivoRCD[posLD + 1], dato, archivoRCD[posLN + 1]);
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    } else {
//                                                        if ((PropertyGetter.getConfigProperty("FECHA_DEFUNCION") + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION")).equals(camposAdicion)) {
//                                                            try {
//                                                                estadoDato = consultaDocumentoRCD(TipoConsulta, TipoConsulta, archivoRCD[0], archivoConvenio.getNombreArchivo().toString(), camposAdicion, archivoRCD[posFD + 1], archivoRCD[posLD + 1], dato, null);
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        } else {
//                                                            if (PropertyGetter.getConfigProperty("FECHA_DEFUNCION").equals(camposAdicion)) {
//                                                                try {
//                                                                    estadoDato = consultaDocumentoRCD(TipoConsulta, TipoConsulta, archivoRCD[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, archivoRCD[posFD + 1], null, dato, null);
//                                                                } catch (IOException ex) {
//                                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                }
//                                                            } else {
//                                                                try {
//                                                                    estadoDato = consultaDocumentoRCD(TipoConsulta, TipoConsulta, archivoRCD[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, null, archivoRCD[posLD + 1], dato, null);
//                                                                } catch (IOException ex) {
//                                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                }
//                                                            }
//                                                        }
//                                                    }
//                                                } else {
//                                                    try {
//                                                        estadoDato = consultaDocumentoRCD(TipoConsulta, TipoConsulta, archivoRCD[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, null, null, dato, null);
//                                                    } catch (IOException ex) {
//                                                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                    }
//                                                }
//                                            } else {
//                                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta) || PropertyGetter.getConfigProperty("NOMBRE_PARTICULA").equals(ClaseConsulta)) {
//
//                                                    String dato = datosParaConsulta.get(j);
//                                                    String[] archivoRCD = dato.split(";");
//
//                                                    if (camposAdicion != null) {
//                                                        if (camposAdicion.equals(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO") + ";" + PropertyGetter.getConfigProperty("FECHA_DEFUNCION") + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
//                                                            try {
//                                                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                    estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[2], archivoRCD[3], archivoRCD[0], archivoRCD[1], null, camposAdicion, archivoRCD[posFD + 4], archivoRCD[posLD + 4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato, archivoRCD[posLN + 4]);
//                                                                } else {
//                                                                    estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[3], archivoRCD[4], archivoRCD[0], archivoRCD[2], archivoRCD[1], camposAdicion, archivoRCD[posFD + 5], archivoRCD[posLD + 5], archivoConvenio.getNombreArchivo().toString(), "NP", dato, archivoRCD[posLN + 5]);
//                                                                }
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        } else {
//                                                            if (camposAdicion.equals(PropertyGetter.getConfigProperty("FECHA_DEFUNCION") + ";" + PropertyGetter.getConfigProperty("LUGAR_DEFUNCION"))) {
//                                                                try {
//                                                                    if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                        estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[2], archivoRCD[3], archivoRCD[0], archivoRCD[1], null, camposAdicion, archivoRCD[posFD + 4], archivoRCD[posLD + 4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato, null);
//                                                                    } else {
//                                                                        estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[3], archivoRCD[4], archivoRCD[0], archivoRCD[2], archivoRCD[1], camposAdicion, archivoRCD[posFD + 5], archivoRCD[posLD + 5], archivoConvenio.getNombreArchivo().toString(), "NP", dato, null);
//                                                                    }
//                                                                } catch (IOException ex) {
//                                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                }
//                                                            } else {
//                                                                if (PropertyGetter.getConfigProperty("FECHA_DEFUNCION").equals(camposAdicion)) {
//                                                                    try {
//                                                                        if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                            estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[2], archivoRCD[3], archivoRCD[0], archivoRCD[1], null, camposAdicion, archivoRCD[posFD + 4], null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato, null);
//                                                                        } else {
//                                                                            estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[3], archivoRCD[4], archivoRCD[0], archivoRCD[2], archivoRCD[1], camposAdicion, archivoRCD[posFD + 5], null, archivoConvenio.getNombreArchivo().toString(), "NP", dato, null);
//                                                                        }
//                                                                    } catch (IOException ex) {
//                                                                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                    }
//                                                                } else {
//                                                                    try {
//                                                                        if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                            estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[2], archivoRCD[3], archivoRCD[0], archivoRCD[1], null, camposAdicion, null, archivoRCD[posLD + 4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato, null);
//                                                                        } else {
//                                                                            estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[3], archivoRCD[4], archivoRCD[0], archivoRCD[2], archivoRCD[1], camposAdicion, null, archivoRCD[posLD + 5], archivoConvenio.getNombreArchivo().toString(), "NP", dato, null);
//                                                                        }
//                                                                    } catch (IOException ex) {
//                                                                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                    }
//                                                                }
//                                                            }
//                                                        }
//                                                    } else {
//                                                        try {
//                                                            if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                if (archivoRCD.length == 4) {
//                                                                    estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[2], archivoRCD[3], archivoRCD[0], archivoRCD[1], null, camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato, null);
//                                                                } else {
//                                                                    estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[2], null, archivoRCD[0], archivoRCD[1], null, camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato, null);
//                                                                }
//                                                            } else {
//                                                                if (archivoRCD.length == 4) {
//                                                                    estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[3], archivoRCD[4], archivoRCD[0], archivoRCD[2], archivoRCD[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato, null);
//                                                                } else {
//                                                                    estadoDato = consultaNombresRCD(TipoConsulta, TipoConsulta, archivoRCD[3], null, archivoRCD[0], archivoRCD[2], archivoRCD[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato, null);
//                                                                }
//                                                            }
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    }
//                                                }
//                                            }
//                                        }
//                                        if (buscarTablaConsulta(TablasConsulta, PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"))) {
//                                            //busqueda en RCN
//                                            String camposAdicion = null;
//                                            if (CampoAdicional != null) {
//                                                if (CampoAdicional.contains(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
//                                                    camposAdicion = PropertyGetter.getConfigProperty("FECHA_NACIMIENTO");
//                                                    if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                        camposAdicion = camposAdicion + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO");
//                                                    }
//                                                } else {
//                                                    if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                        camposAdicion = PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO");
//                                                    }
//                                                }
//                                            }
//                                            if (PropertyGetter.getConfigProperty("DOCUMENTO").equals(ClaseConsulta)) {
//
//                                                String dato = datosParaConsulta.get(j);
//                                                String[] archivoRCN = dato.split(";");
//
//                                                if (camposAdicion != null) {
//                                                    if ((PropertyGetter.getConfigProperty("FECHA_NACIMIENTO") + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO")).equals(camposAdicion)) {
//                                                        try {
//                                                            estadoDato = consultaDocumentoRCN(TipoConsulta, TipoConsulta, archivoRCN[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, archivoRCN[posFN + 1], archivoRCN[posLN + 1], dato);
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    } else {
//                                                        if (PropertyGetter.getConfigProperty("FECHA_NACIMIENTO").equals(camposAdicion)) {
//                                                            try {
//                                                                estadoDato = consultaDocumentoRCN(TipoConsulta, TipoConsulta, archivoRCN[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, archivoRCN[posFN + 1], null, dato);
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        } else {
//                                                            try {
//                                                                estadoDato = consultaDocumentoRCN(TipoConsulta, TipoConsulta, archivoRCN[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, null, archivoRCN[posLN + 1], dato);
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        }
//                                                    }
//                                                } else {
//                                                    try {
//                                                        estadoDato = consultaDocumentoRCN(TipoConsulta, TipoConsulta, archivoRCN[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, null, null, dato);
//                                                    } catch (IOException ex) {
//                                                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                    }
//                                                }
//                                            } else {
//                                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta) || PropertyGetter.getConfigProperty("NOMBRE_PARTICULA").equals(ClaseConsulta)) {
//
//                                                    String dato = datosParaConsulta.get(j);
//                                                    String[] archivoRCN = dato.split(";");
//
//                                                    if (camposAdicion != null) {
//                                                        if (camposAdicion.equals(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO") + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                            try {
//                                                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                    estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[2], archivoRCN[3], archivoRCN[0], archivoRCN[1], null, camposAdicion, archivoRCN[posFN + 4], archivoRCN[posLN + 4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                } else {
//                                                                    estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[3], archivoRCN[4], archivoRCN[0], archivoRCN[2], archivoRCN[1], camposAdicion, archivoRCN[posFN + 5], archivoRCN[posLN + 5], archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                }
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        } else {
//                                                            if (PropertyGetter.getConfigProperty("FECHA_NACIMIENTO").equals(camposAdicion)) {
//                                                                try {
//                                                                    if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                        estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[2], archivoRCN[3], archivoRCN[0], archivoRCN[1], null, camposAdicion, archivoRCN[posFN + 4], null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                    } else {
//                                                                        estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[3], archivoRCN[4], archivoRCN[0], archivoRCN[2], archivoRCN[1], camposAdicion, archivoRCN[posFN + 5], null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                    }
//                                                                } catch (IOException ex) {
//                                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                }
//                                                            } else {
//                                                                try {
//                                                                    if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                        estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[2], archivoRCN[3], archivoRCN[0], archivoRCN[1], null, camposAdicion, null, archivoRCN[posLN + 4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                    } else {
//                                                                        estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[3], archivoRCN[4], archivoRCN[0], archivoRCN[2], archivoRCN[1], camposAdicion, null, archivoRCN[posLN + 5], archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                    }
//                                                                } catch (IOException ex) {
//                                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                }
//                                                            }
//                                                        }
//                                                    } else {
//                                                        try {
//                                                            if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                if (archivoRCN.length == 4) {
//                                                                    estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta.trim(), archivoRCN[2], archivoRCN[3], archivoRCN[0], archivoRCN[1], null, camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                } else {
//                                                                    estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta.trim(), archivoRCN[2], null, archivoRCN[0], archivoRCN[1], null, camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                }
//                                                            } else {
//                                                                if (archivoRCN.length == 4) {
//                                                                    estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[3], archivoRCN[4], archivoRCN[0], archivoRCN[2], archivoRCN[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                } else {
//                                                                    estadoDato = consultaNombresRCN(TipoConsulta, TipoConsulta, archivoRCN[3], null, archivoRCN[0], archivoRCN[2], archivoRCN[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                }
//                                                            }
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    }
//                                                }
//                                            }
//                                        }
//                                        if (buscarTablaConsulta(TablasConsulta, PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))) {
//                                            //busqueda en RCM
//                                            String camposAdicion = null;
//                                            if (CampoAdicional != null) {
//                                                if (CampoAdicional.contains(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO"))) {
//                                                    camposAdicion = PropertyGetter.getConfigProperty("FECHA_NACIMIENTO");
//                                                    if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                        camposAdicion = camposAdicion + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO");
//                                                    }
//                                                } else {
//                                                    if (CampoAdicional.contains(PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                        camposAdicion = PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO");
//                                                    }
//                                                }
//                                            }
//                                            if (PropertyGetter.getConfigProperty("DOCUMENTO").equals(ClaseConsulta)) {
//
//                                                String dato = datosParaConsulta.get(j);
//                                                String[] archivoRCM = dato.split(";");
//
//                                                if (camposAdicion != null) {
//                                                    if ((PropertyGetter.getConfigProperty("FECHA_NACIMIENTO") + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO")).equals(camposAdicion)) {
//                                                        try {
//                                                            estadoDato = consultaDocumentoRCM(TipoConsulta, TipoConsulta, archivoRCM[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, archivoRCM[posFN + 1], archivoRCM[posLN + 1], dato);
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    } else {
//                                                        if (PropertyGetter.getConfigProperty("FECHA_NACIMIENTO").equals(camposAdicion)) {
//                                                            try {
//                                                                estadoDato = consultaDocumentoRCM(TipoConsulta, TipoConsulta, archivoRCM[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, archivoRCM[posFN + 1], null, dato);
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        } else {
//                                                            try {
//                                                                estadoDato = consultaDocumentoRCM(TipoConsulta, TipoConsulta, archivoRCM[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, null, archivoRCM[posLN + 1], dato);
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        }
//                                                    }
//                                                } else {
//                                                    try {
//                                                        estadoDato = consultaDocumentoRCM(TipoConsulta, TipoConsulta, archivoRCM[0], archivoConvenio.getNombreArchivo().toString(), CampoAdicional, null, null, dato);
//                                                    } catch (IOException ex) {
//                                                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                    }
//                                                }
//                                            } else {
//                                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta) || PropertyGetter.getConfigProperty("NOMBRE_PARTICULA").equals(ClaseConsulta)) {
//
//                                                    String dato = datosParaConsulta.get(j);
//                                                    String[] archivoRCM = dato.split(";");
//
//                                                    if (camposAdicion != null) {
//                                                        if (camposAdicion.equals(PropertyGetter.getConfigProperty("FECHA_NACIMIENTO") + ";" + PropertyGetter.getConfigProperty("LUGAR_NACIMIENTO"))) {
//                                                            try {
//                                                                if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                    estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, archivoRCM[posFN + 4], archivoRCM[posLN + 5], archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                } else {
//                                                                    estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, archivoRCM[posFN + 4], archivoRCM[posLN + 5], archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                }
//                                                            } catch (IOException ex) {
//                                                                Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                            }
//                                                        } else {
//                                                            if (PropertyGetter.getConfigProperty("FECHA_NACIMIENTO").equals(camposAdicion)) {
//                                                                try {
//                                                                    if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                        estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, archivoRCM[posFN + 4], null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                    } else {
//                                                                        estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, archivoRCM[posFN + 4], null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                    }
//                                                                } catch (IOException ex) {
//                                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                }
//                                                            } else {
//                                                                try {
//                                                                    if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                        estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, null, archivoRCM[posLN + 4], archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                    } else {
//                                                                        estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, null, archivoRCM[posLN + 4], archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                    }
//                                                                } catch (IOException ex) {
//                                                                    Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                                }
//                                                            }
//                                                        }
//                                                    } else {
//                                                        try {
//                                                            if (PropertyGetter.getConfigProperty("NOMBRE_SIN_PARTICULA").equals(ClaseConsulta)) {
//                                                                if (archivoRCM.length == 4) {
//                                                                    estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                } else {
//                                                                    estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], null, archivoRCM[0], archivoRCM[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NSP", dato);
//                                                                }
//                                                            } else {
//                                                                if (archivoRCM.length == 4) {
//                                                                    estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], archivoRCM[3], archivoRCM[0], archivoRCM[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                } else {
//                                                                    estadoDato = consultaNombresRCM(TipoConsulta, TipoConsulta, archivoRCM[2], null, archivoRCM[0], archivoRCM[1], camposAdicion, null, null, archivoConvenio.getNombreArchivo().toString(), "NP", dato);
//                                                                }
//                                                            }
//                                                        } catch (IOException ex) {
//                                                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                                                        }
//                                                    }
//                                                }
//                                            }
//                                        }
//                                    }
//
//                                }
//                            }
//                        }
//                        //Paso 16
//                        String[] nombreArchivo = archivoConvenio.getNombreArchivo().replace(".", ",").split(",");
//                        file.renameTo(new File(rutaArchivo + nombreArchivo[0] + "_" + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_PROCESADO") + "." + nombreArchivo[1]));
//                        //Paso 17
//                        try {
//                            actualizarRegistroProcesado(archivoConvenio.getId(), nombreArchivoInexistente, nombresArchivosEncontrados, contRegisInexistentes, contRegisEncontrados);
//                        } catch (ParseException ex) {
//                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                        }
//                        //Paso 18
//                        ANIGenericController<Recepcionconveniotapa> daoANI = new ANIGenericController<Recepcionconveniotapa>(Recepcionconveniotapa.class);
//                        Recepcionconveniotapa recepcionConvenio = new Recepcionconveniotapa();
//                        recepcionConvenio.setCONVId(archivoConvenio.getConvenio());
//                        Date fecha = new Date();
//                        DateFormat formatoFecha = new SimpleDateFormat("dd_MM_yyyy HH:mm:ss a");
//                        String fechaConFormato = formatoFecha.format(fecha);
//                        try{
//                        recepcionConvenio.setRCONVTFchCreacionReg(formatoFecha.parse(fechaConFormato));
//                        } catch (ParseException ex) {
//                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                        }
//                        recepcionConvenio.setRCONVTTipoTx(PropertyGetter.getConfigProperty("RECEPCION_CONVENIO_TAPA_TIPO_TX"));
//                        recepcionConvenio.setRCONVTEstado(PropertyGetter.getConfigProperty("RECEPCION_CONVENIO_TAPA_ESTADO"));
//                        recepcionConvenio.setRCONVTFchModificacion(fecha);
//                        recepcionConvenio.setRCONVTFchInicialProceso(archivoConvenio.getFechaYHoraInicioProceso());
//                        recepcionConvenio.setRCONVTFchFinalProceso(archivoConvenio.getFechaYHoraFinProceso());
//                        recepcionConvenio.setRCONVTCantidadReg(BigInteger.valueOf(archivoConvenio.getNumeroRegistros()));
//                        if (buscarTablaConsulta(TablasConsulta, PropertyGetter.getConfigProperty("SIGLAS_TABLA_BUSQUEDA_ANI"))) {
//                            recepcionConvenio.setRCONVTCantidadVigentes(BigInteger.valueOf(cantVigentes));
//                            recepcionConvenio.setRCONVTCantidadCancelados(BigInteger.valueOf(cantCancelados));
//                        }
//                        recepcionConvenio.setRCONVTCantidadConsistentes(BigInteger.valueOf(contRegisEncontrados));
//                        recepcionConvenio.setRCONVTCantidadIncon(BigInteger.valueOf(contRegisInexistentes));
//                        recepcionConvenio.setRCONVTObservacion(archivoConvenio.getNombreArchivo() + ";" + PropertyGetter.getConfigProperty("EXTENCION_RECEPCION_CONVENIO_TAPA_OBSERVACION"));
//                        recepcionConvenio.setUSRId(PropertyGetter.getConfigProperty("CREACION_RECEPCION_CONVENIO_TAPA_USUARIO"));
//                        recepcionConvenio.setRCONVTCantidadNoExpedida(BigInteger.valueOf(Integer.valueOf(PropertyGetter.getConfigProperty("CREACION_RECEPCION_CONVENIO_TAPA_CANTIDAD_NO_EXPEDIDA"))));
//                        recepcionConvenio.setRCONVTCancelacion(false);
//
//                        try {
//                            daoANI.create(recepcionConvenio);
//                        } catch (Exception ex) {
//                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                        }
//                        //Paso 19
//                        ANIGenericController<Usuario> daoUsu = new ANIGenericController<Usuario>(Usuario.class);
//                        Usuario Usuario = daoUsu.find("Usuario.findUsuario", new String[]{"cLogin"}, archivoConvenio.getUsuarioCargue());
//                        try {
//                            //EnvioCorreo
//                            enviarCorreo(Usuario.getcCorreo(), archivoConvenio.getNombreArchivo(), nombreArchivoInexistente, nombresArchivosEncontrados, archivoConvenio.getNumeroRegistros().toString(), contRegisInexistentes.toString(), contRegisEncontrados.toString());
//                        } catch (Exception ex) {
//                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                        }
//                        //Termina
//                    } else {
//                        try {
//                            actualizarRegistro(archivoConvenio.getId());
//                        } catch (ParseException ex) {
//                            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                        }
//                    }
//                } else {
//                    try {
//                        actualizarRegistro(archivoConvenio.getId());
//                    } catch (ParseException ex) {
//                        Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//                    }
//                }
//            }
//            //PASO 20
//        }
//        //PASO 20
//        } while ( seguirEjecutando() != false);
//        try{
//            JpaGenericController<EventosProgramados> daoEvento = new JpaGenericController<EventosProgramados>(EventosProgramados.class);
//            EventosProgramados datosEvento = daoEvento.find("EventosProgramados.findByCodigo", new String[]{"codigo"}, PropertyGetter.getConfigProperty("CODIGO_CORREO_CONSULTA_EN_LOTE"));
//            Date fecha = new Date();
//            DateFormat formatoFecha = new SimpleDateFormat("dd_MM_yyyy HH:mm:ss a");
//            String fechaConFormato = formatoFecha.format(fecha);
//            datosEvento.setUltimaEjecucion(formatoFecha.parse(fechaConFormato));
//            daoEvento.edit(datosEvento, datosEvento.getCodigo());
//        } catch (Exception ex) {
//            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//        }
    }
    
     /**
     * <p>Método encargado de analizar si  se puede seguir ejecutando el proceso según su duración.</p>
     *
     * @return Boolean para especificar si aún se puede seguir ejecutando el procedimiento.
     */
    public boolean seguirEjecutando(){
//        try {
//            JpaGenericController<EventosProgramados> daoEvento = new JpaGenericController<EventosProgramados>(EventosProgramados.class);
//            EventosProgramados datosEvento = daoEvento.find("EventosProgramados.findByCodigo", new String[]{"codigo"}, PropertyGetter.getConfigProperty("CODIGO_CORREO_CONSULTA_EN_LOTE"));
//            DateFormat formatoHora = new SimpleDateFormat("HH:mm:ss");
//            
//            int duracion = datosEvento.getDuracionEvento();
//            Date horaInicio = formatoHora.parse(datosEvento.getHoraMinuto().toString());
//            Date hora = new Date();
//            String fechaActual = formatoHora.format(hora);
//            Date horaActual = formatoHora.parse(fechaActual);
//            
//            Calendar calHoraInicio = Calendar.getInstance();
//            calHoraInicio.setTime(horaInicio);
//            calHoraInicio.add(Calendar.HOUR,duracion);
//            
//            String fechaFinal = formatoHora.format(calHoraInicio.getTime());
//            Date horaFinal = formatoHora.parse(fechaFinal);
//            
//            if ((horaInicio.compareTo(horaActual) < 0) && (horaFinal.compareTo(horaActual) > 0)){
//                return true;
//            }
//        } catch (ParseException ex) {
//            Logger.getLogger(CtrlConsultaEnLote.class.getName()).log(Level.SEVERE, null, ex);
//        }
        return false;
    }
}