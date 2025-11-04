package co.gov.rnec.srcw.cargarconsultas.view;

import co.gov.rnec.srcw.model.ani.Convenio;
import co.gov.rnec.srcw.utilities.SRCWConstants;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;

/**
 *
 * @author sergio.morales
 */
@ManagedBean
@SessionScoped
public class CargarConsultasModel implements Serializable {

    // Propiedades -------------------------------------------------------------
    /**
     * Convenio seleccionado
     */
    private String convenioSeleccionado;
    /**
     * ConveniosDeUsuario
     */
    private List<Convenio> conveniosDeUsuario;
    /**
     * TipoArchivoSeleccionado
     */
    private String tipoArchivoSeleccionado;
    /**
     * TiposDeArchivos
     */
    private String[] tiposDeArchivos = {"EXCEL", "PLANO", "XML"};
    /**
     * ENTCTipoEntidad
     */
    private String ENTCTipoEntidad;
    /**
     * ENTCId
     */
    private Integer ENTCId;
    /**
     * Tamaño máximo archivo
     */
    public static final Integer FILE_MAX_SIZE = 1024;
    /**
     * Patrón nombre archivo
     */
    public static final String FILE_NAME_PATTERN = "(CC|TI|RC)_\\d{8}_\\d{2}.txt";
    /**
     * Properties
     */
    private static final ResourceBundle properties = ResourceBundle.getBundle(SRCWConstants.CONFIG_PROPERTIES);
    /**
     * ruta cargar consultas
     */
    public static final String RUTA_CARGAR_CONSULTAS = properties.getString("RUTA_CARGAR_CONSULTAS");
    /**
     * Archivos y su contenido
     */
    private Map<String, StringBuilder> files = new HashMap<String, StringBuilder>();
    /**
     * Propiedades de los archivos para mostrar
     */
    private Map<String, List<String>> filesProperties = new HashMap<String, List<String>>();

    /**
     * Errores
     */
    private Map<String, ArrayList<String>> errors = new HashMap<String, ArrayList<String>>();
    
    /** indica si se continua con el proceso o no. */
    private Boolean continuar;
    
    // Metodos Publicos --------------------------------------------------------
    /**
     * Discrimina los archivos con/sin errores dependiendo del parámetro
     *
     * @param withErrors false: archivos sin errores, true: archivos con errores
     * @return Mapa de archivos
     */
    public Map<String, ArrayList<String>> processFilesAndErrors(boolean withErrors) {
        Map<String, ArrayList<String>> resultingFiles = new HashMap<String, ArrayList<String>>();
        for (Map.Entry<String, ArrayList<String>> entry : errors.entrySet()) {
            String file = entry.getKey();
            ArrayList<String> errorsOfFile = entry.getValue();
            if (withErrors) {
                if (errorsOfFile.size() > 0) {
                    resultingFiles.put(file, errorsOfFile);
                }
            } else {
                if (errorsOfFile.isEmpty()) {
                    resultingFiles.put(file, errorsOfFile);
                }
            }
        }

        return resultingFiles;
    }

    /**
     * Obtiene archivos con/sin errores dependiendo del parámetro como una Lista
     * para visualizar en una tabla de Primefaces
     *
     * @param withErrors false: sin errores, true: con errores
     * @return Lista de Entry de archivos y sus errores respectivos
     */
    public List<Map.Entry<String, ArrayList<String>>> processFilesAndErrorsAsList(boolean withErrors) {
        Map<String, ArrayList<String>> filesAndErrors = this.processFilesAndErrors(withErrors);
        Set<Map.Entry<String, ArrayList<String>>> errorsSet = filesAndErrors.entrySet();
        return new ArrayList<Map.Entry<String, ArrayList<String>>>(errorsSet);
    }

    /**
     * Obtiene un mapa con los archivos que no tienen errores y pueden ser
     * guardados en el sistema
     *
     * @return Mapa de archivos sin errores
     */
    public Map<String, StringBuilder> processFilesWithoutErrors() {
        HashMap<String, StringBuilder> filesWithoutErrors = new HashMap<String, StringBuilder>();
        Map<String, ArrayList<String>> filesAndErrors = this.processFilesAndErrors(false);
        for (Map.Entry<String, ArrayList<String>> entry : filesAndErrors.entrySet()) {
            String filename = entry.getKey();
            filesWithoutErrors.put(filename, files.get(filename));
        }

        return filesWithoutErrors;
    }

    /**
     * Retorna una lista de entry para mostrar en pantalla las propiedades de
     * los archivos
     *
     * @return Lista de Entry
     */
    public List<Map.Entry<String, ArrayList<String>>> processFilesProperties() {
        this.continuar = Boolean.TRUE;
        
        Map<String, StringBuilder> filesWithoutErrors = processFilesWithoutErrors();
        Map<String, ArrayList<String>> filesPropertiesWithoutErrors = new HashMap<String, ArrayList<String>>();

        for (Map.Entry<String, StringBuilder> entry : filesWithoutErrors.entrySet()) {
            String key = entry.getKey();
            filesPropertiesWithoutErrors.put(key, new ArrayList(filesProperties.get(key)));
        }

        Set<Map.Entry<String, ArrayList<String>>> entrySet = filesPropertiesWithoutErrors.entrySet();
        
        if (entrySet.isEmpty()) {
            this.continuar = Boolean.FALSE;
        }
        
        return new ArrayList<Map.Entry<String, ArrayList<String>>>(entrySet);
    }

    // Getters / Setters -------------------------------------------------------    
    /**
     * Obtiene convenio seleccionado
     *
     * @return convenioSel Convenio seleccionado
     */
    public String getConvenioSeleccionado() {
        return convenioSeleccionado;
    }

    /**
     * Setea convenio seleccionado
     *
     * @param convenioSeleccionado Convenio seleccionado
     */
    public void setConvenioSeleccionado(String convenioSeleccionado) {
        this.convenioSeleccionado = convenioSeleccionado;
    }

    /**
     * Obtiene convenios del usuario
     *
     * @return conveniosDeUsuario Convenios del usuario
     */
    public List<Convenio> getConveniosDeUsuario() {
        return conveniosDeUsuario;
    }

    /**
     * Setea convenios del usuario
     *
     * @param conveniosDeUsuario Convenios de usuario
     */
    public void setConveniosDeUsuario(List<Convenio> conveniosDeUsuario) {
        this.conveniosDeUsuario = conveniosDeUsuario;
    }

    /**
     * Obtiene tipo archivo seleccionado
     *
     * @return tipoArchivoSeleccionado Tipo archivo seleccionado
     */
    public String getTipoArchivoSeleccionado() {
        return tipoArchivoSeleccionado;
    }

    /**
     * Setea tipo archivo seleccionado
     *
     * @param tipoArchivoSeleccionado Tipo de archivo seleccionado
     */
    public void setTipoArchivoSeleccionado(String tipoArchivoSeleccionado) {
        this.tipoArchivoSeleccionado = tipoArchivoSeleccionado;
    }

    /**
     * Obtiene tipos de archivos
     *
     * @return tiposDeArchivos Tipos de archivos
     */
    public String[] getTiposDeArchivos() {
        return tiposDeArchivos;
    }

    /**
     * Setea tipos de archivos
     *
     * @param tiposDeArchivos Tipos de archivos
     */
    public void setTiposDeArchivos(String[] tiposDeArchivos) {
        this.tiposDeArchivos = tiposDeArchivos;
    }

    /**
     * Obtiene el ENTCTipoEntidad de base de datos
     *
     * @return ENTCTipoEntidad El ENTCTipoEntidad de base de datos
     */
    public String getENTCTipoEntidad() {
        return ENTCTipoEntidad;
    }

    /**
     * Setea el ENTCTipoEntidad de base de datos
     *
     * @param ENTCTipoEntidad El ENTCTipoEntidad de base de datos
     */
    public void setENTCTipoEntidad(String ENTCTipoEntidad) {
        this.ENTCTipoEntidad = ENTCTipoEntidad;
    }

    /**
     * Obtiene el ENTCId de base de datos
     *
     * @return ENTCId El ENTCId de base de datos
     */
    public Integer getENTCId() {
        return ENTCId;
    }

    /**
     * Setea el ENTCId de base de datos
     *
     * @param ENTCId ENTCId El ENTCId de base de datos
     */
    public void setENTCId(Integer ENTCId) {
        this.ENTCId = ENTCId;
    }

    /**
     * Obtiene los archivos
     *
     * @return Files Archivos
     */
    public Map<String, StringBuilder> getFiles() {
        return files;
    }

    /**
     * Setea los archivos
     *
     * @param files - Archivos
     */
    public void setFiles(Map<String, StringBuilder> files) {
        this.files = files;
    }

    /**
     * Obtiene los errores
     *
     * @return Errores Los errores
     */
    public Map<String, ArrayList<String>> getErrors() {
        return errors;
    }

    /**
     * Setea los errores
     *
     * @param errors Los errores
     */
    public void setErrors(Map<String, ArrayList<String>> errors) {
        this.errors = errors;
    }

    /**
     * Obtiene propiedades de archivos válidos
     *
     * @return filesProperties Propiedades de archivos válidos
     */
    public Map<String, List<String>> getFilesProperties() {
        return filesProperties;
    }

    /**
     * Setea propiedades de archivos válidos
     *
     * @param filesProperties Propiedades de archivos válidos
     */
    public void setFilesProperties(Map<String, List<String>> filesProperties) {
        this.filesProperties = filesProperties;
    }
    
    /** Indica si se continua con el proceso o no. */
    public Boolean getContinuar() {
        return continuar;
    }
}
