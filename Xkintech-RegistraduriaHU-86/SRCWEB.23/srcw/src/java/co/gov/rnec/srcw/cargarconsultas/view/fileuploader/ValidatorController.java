package co.gov.rnec.srcw.cargarconsultas.view.fileuploader;

import co.gov.rnec.srcw.cargarconsultas.services.CargarConsultasService;
import co.gov.rnec.srcw.cargarconsultas.view.CargarConsultasController;
import co.gov.rnec.srcw.cargarconsultas.view.CargarConsultasModel;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Serializable;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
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

/**
 * Controlador de faces que permite realizar validaciones y guardar archivos en
 * el servidor
 *
 * @author sergio.morales
 */
@ManagedBean
@ViewScoped
public class ValidatorController implements Serializable {

    // Propiedades -------------------------------------------------------------
    /**
     * properties
     */
    private static final ResourceBundle properties = ResourceBundle.getBundle(AbstractCtrl.MENSAJES_GLOBALES);
    /**
     * model
     */
    @ManagedProperty(value = "#{cargarConsultasModel}")
    private CargarConsultasModel model;
    /**
     * ruta para guardar archivo
     */
    private StringBuilder pathToSaveFile;

    // Servicios ---------------------------------------------------------------
    /**
     * servicio cargar consultas
     */
    private final CargarConsultasService service = new CargarConsultasService();

    // Metodos Publicos --------------------------------------------------------
    /**
     * callback de PostConstruct
     */
    @PostConstruct
    public void init() {
        validateFiles();
    }

    /**
     * Valida los archivos y genera mensajes de error si alguna condición no se
     * cumple
     */
    public void validateFiles() {
        Map<String, StringBuilder> files = model.getFiles();

        for (Map.Entry<String, StringBuilder> entry : files.entrySet()) {
            String filename = entry.getKey();
            StringBuilder content = entry.getValue();
            ArrayList<String> errors = new ArrayList<String>();

            if (!filename.endsWith(".txt")) {
                errors.add(properties.getString("cargarconsulta.error.no.es.archivo.txt"));
            }

            if (!this.esNombreValido(filename)) {
                errors.add(properties.getString("cargarconsulta.error.identificacion.archivo.invalida"));
            }

            if (!this.esFechaValida(filename)) {
                errors.add(properties.getString("cargarconsulta.error.fecha.no.corresponde"));
            }

            if (!this.crearCarpetasDestino()) {
                errors.add(properties.getString("cargarconsulta.error.carpetas.destino"));
            }

            if (this.existeArchivo(filename)) {
                errors.add(properties.getString("cargarconsulta.error.archivo.previamente.cargado") + filename);
            }

            FileValidator validator = new FileValidator(filename, content.toString());
            if (!validator.validate()) {
                errors.add(properties.getString("cargarconsulta.error.estructa.invalida"));
                
                if (validator.getErrorSoloTablaRD()) {
                    errors.add(properties.getString("cargarconsulta.error.rd.solo.consulta"));
                }
            } else if (!validator.tieneRegistrosAConsultar()) {
                errors.add(properties.getString("cargarconsulta.error.registros"));
            }
            
            if (!validator.esNumeroDeLineasValido()) {
                errors.add(properties.getString("cargarconsulta.error.registros.excedidos"));
            }

            if (validator.getTieneQuintaLinea()) {
                List<String> camposNoAutorizados = this.validateCamposAutorizados(validator.getValoresLinea5());
                if (!camposNoAutorizados.isEmpty()) {
                    String message = properties.getString("cargarconsulta.error.campos.no.autorizados");
                    String camposNoAutorizadosAsString = "";
                    for (String campo : camposNoAutorizados) {
                        camposNoAutorizadosAsString += campo + ", ";
                    }
                    errors.add(message.replace("{0}", camposNoAutorizadosAsString));
                }
            }

            if (!validator.validateCalidadDatos()) {
                errors.add(properties.getString("cargarconsulta.error.caracteres.especiales"));
            }

            if (!service.puedeCargarMasArchivos(model.getENTCId())) {
                errors.add(properties.getString("cargarconsulta.error.limite.max.numero.archivos"));
            }

            if (!puedeRealizarConsultas()) {
                String mensajeProperties = properties.getString("cargarconsulta.error.no.puede.realizar.consultas");

                int numeroArchivosQuePuedeCargar = 5 - service.numeroArchivosEnEstadoCargado(model.getENTCId());
                String mensaje = mensajeProperties.replace("{0}", "" + numeroArchivosQuePuedeCargar);
                errors.add(mensaje);
            }

            model.getFilesProperties().put(filename, generarPropiedadesDeArchivo(validator));
            model.getErrors().put(filename, errors);
        }
    }

    /**
     * Valida permisos en tablas para la línea 5
     *
     * @param criteriosBusqueda criterios de búsqueda
     * @return List con campos que no son permitidos ó válidos
     */
    public List<String> validateCamposAutorizados(String[] criteriosBusqueda) {
        if (criteriosBusqueda.length == 0) {
            return new ArrayList<String>();
        }

        ArrayList<String> criteriosBusquedaAsList = new ArrayList<String>(Arrays.asList(criteriosBusqueda));
        return service.validarCriteriosDeBusquedaAutorizados(criteriosBusquedaAsList, Integer.valueOf(model.getConvenioSeleccionado()));
    }

    /**
     * Escribe los archivos en el servidor
     *
     * @return página siguiente
     * @throws java.io.IOException si existe error al guardar
     */
    public String saveFiles() throws IOException {
        Map<String, StringBuilder> filesWithoutErrors = model.processFilesWithoutErrors();
        for (Map.Entry<String, StringBuilder> entry : filesWithoutErrors.entrySet()) {
            String filename = entry.getKey();
            StringBuilder fileContent = entry.getValue();

            if (!writeFileToDisk(filename, fileContent)) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "El archivo no pudo ser guardado en el disco", null));
            }
        }

        if ((FacesContext.getCurrentInstance().getMessageList().isEmpty())) {
            return CargarConsultasController.CARGAR_CONSULTAS_FIN;
        } else {
            return CargarConsultasController.RESULTADOS_VALIDACIONES;
        }
    }

    /**
     * Consulta Email de un usuario
     *
     * @return email
     */
    public String consultarEmailUsuario() {
        String login = new AbstractCtrl() {
            @Override
            public String getUserLogin() {
                String ret;
                ret = (String) this.getFromSession("login");
                return ret;
            }
        }.getUserLogin();

        return service.consultarEmailUsuario(login);
    }

    // Metodos Privados --------------------------------------------------------
    /**
     * Valida si puede realizar consultas
     *
     * @return true si es válido
     */
    private boolean puedeRealizarConsultas() {
        int archivosEnModelo = model.getFiles().size();
        int archivosEnBD = service.numeroArchivosEnEstadoCargado(model.getENTCId());
        return (archivosEnModelo + archivosEnBD) <= 5;
    }

    /**
     * Valida si el nombre del archivo es valido
     *
     * @param filename
     * @return true si es valido
     */
    private Boolean esNombreValido(String filename) {
        return filename.matches(CargarConsultasModel.FILE_NAME_PATTERN);
    }

    /**
     * valida si la fecha del archivo es valida
     *
     * @param filename
     * @return true si es valida
     */
    private Boolean esFechaValida(String filename) {
        if (filename.length() < 12) {
            return false;
        }
        DateFormat dateFormat = new SimpleDateFormat("ddMMyyyy");
        String fileDateAsString = filename.substring(3, 11);
        Date today = new Date();
        Date fileDate;

        try {
            fileDate = dateFormat.parse(fileDateAsString);
            return dateFormat.format(today).equals(dateFormat.format(fileDate));
        } catch (ParseException ex) {
            Logger.getLogger(UploadController.class.getName()).log(Level.SEVERE, null, ex);
        } catch (RuntimeException ex) {
            Logger.getLogger(UploadController.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    /**
     * Crea las carpetas necesarias para guardar el archivo en el servidor
     *
     * @return true si fue exitoso
     */
    private Boolean crearCarpetasDestino() {
        pathToSaveFile = new StringBuilder(CargarConsultasModel.RUTA_CARGAR_CONSULTAS);

        File folderCargarConsultas = new File(pathToSaveFile.toString());
        if (!folderCargarConsultas.exists()) {
            return false;
        }

        String entcId = model.getENTCId().toString();
        while (entcId.length() < 7) {
            entcId = "0" + entcId;
        }
        File folderEntidadOrDependencia = new File(pathToSaveFile.append("/")
                .append(model.getENTCTipoEntidad())
                .append("_")
                .append(entcId).toString());
        if (!folderEntidadOrDependencia.exists()) {
            if (!folderEntidadOrDependencia.mkdirs()) {
                return false;
            }
        }

        String convenio = model.getConvenioSeleccionado();
        while (convenio.length() < 5) {
            convenio = "0" + convenio;
        }
        File folderConvenio = new File(pathToSaveFile.append("/").append(convenio).toString());
        if (!folderConvenio.exists()) {
            if (!folderConvenio.mkdirs()) {
                return false;
            }
        }

        return true;
    }

    /**
     * valida si el archivo ya existe en el servidor
     *
     * @param filename
     * @return true si existe
     */
    private Boolean existeArchivo(String filename) {
        File targetFolder = new File(pathToSaveFile.toString());
        File fileToSave = new File(targetFolder, filename);
        return fileToSave.exists();
    }

    /**
     * escribe un archivo en el disco
     *
     * @param filename
     * @param fileContent
     * @return true si el archivo se pudo escribir sin excepciones
     */
    private boolean writeFileToDisk(String filename, StringBuilder fileContent) {
        File targetFolder = new File(pathToSaveFile.toString());
        File file = new File(targetFolder, filename);
        try {
            if (file.exists()) {
                return false;
            }

            file.createNewFile();
            //FileWriter fileWriter = new FileWriter(file.getAbsoluteFile());
            BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file.getAbsoluteFile(), true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
            bufferedWriter.write(fileContent.toString());
            bufferedWriter.close();

            crearRegistroArchivoGuardado(filename, fileContent);
            return true;
        } catch (IOException ex) {
            Logger.getLogger(UploadController.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    /**
     * crea un registro en base de datos del archivo que fue guardado
     *
     * @param filename
     * @param fileContent
     * @return true si fue exitoso
     */
    private boolean crearRegistroArchivoGuardado(String filename, StringBuilder fileContent) {
        Map<String, String> info = new HashMap<String, String>();
        info.put("nombreArchivo", filename);
        info.put("fechaHora", new Date().toString());
        info.put("usuario", new AbstractCtrl() {

            @Override
            public String getUserLogin() {
                String ret;
                ret = (String) this.getFromSession("login");
                return ret;
            }
        }.getUserLogin());
        info.put("convenio", model.getConvenioSeleccionado());
        info.put("tipoEntidad", model.getENTCTipoEntidad());
        info.put("codigoEntidad", model.getENTCId().toString());

        Map<String, String> infoExtraida = this.extraerInfoArchivoGuardado(filename, fileContent);
        info.putAll(infoExtraida);

        return service.crearRegistroArchivoGuardado(info);
    }

    /**
     * Extrae información del archivo que fue guardado en el servidor
     *
     * @param filename
     * @param fileContent
     * @return info extraída del archivo en forma de mapa
     */
    private Map<String, String> extraerInfoArchivoGuardado(String filename, StringBuilder fileContent) {
        List<String> lines = Arrays.asList(fileContent.toString().split("\\n"));
        Map<String, String> info = new HashMap<String, String>();
        info.put("tipoConsulta", filename.substring(0, 2));
        info.put("tablasConsulta", lines.get(1));
        info.put("claseConsulta", lines.get(3));
        info.put("camposAdicionales", lines.get(4));
        info.put("numRegistros", Integer.valueOf(lines.size() - 5).toString());
        info.put("formatoResultados", model.getTipoArchivoSeleccionado());
        info.put("estado", "CARGADO");
        return info;
    }

    /**
     * Método que extrae propiedades necesarias de un archivo
     *
     * @param validator validator con los datos a extraer
     * @return lista de propiedades
     */
    private ArrayList<String> generarPropiedadesDeArchivo(FileValidator validator) {
        Integer cantidadDeLineas = validator.getCantidadDeLineas();
        String[] tablas = validator.getTablasAConsultar();

        if (tablas == null) {
            tablas = new String[0];
        }

        String tipoDeConsulta = validator.getTipoDeConsulta();
        String tablasAsString = "";
        for (String tabla : tablas) {
            tablasAsString += tabla + ";";
        }

        ArrayList<String> propiedades = new ArrayList<String>();
        propiedades.add(cantidadDeLineas.toString());
        propiedades.add(tablasAsString);
        propiedades.add(tipoDeConsulta);
        return propiedades;
    }

    // Getters / Setters -------------------------------------------------------
    /**
     * Obtiene modelo
     *
     * @return Modelo
     */
    public CargarConsultasModel getModel() {
        return model;
    }

    /**
     * Setea el modelo
     *
     * @param model Modelo
     */
    public void setModel(CargarConsultasModel model) {
        this.model = model;
    }
}
