package co.gov.rnec.srcw.cargarconsultas.view.fileuploader;

import co.gov.rnec.srcw.utilities.SRCWConstants;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Esta clase permite validar todo el contenido de un archivo que sea subido al
 * servidor, las validaciones que acá se exponen se refieren al caso de uso:
 * "Cargar Consultas"
 *
 * @author sergio.morales
 */
public class FileValidator {

    /**
     * Define los patrones REGEX a utilizar
     */
    private enum Patterns {
        NUMERO_DOCUMENTO("\\d+"),
        NOMBRE_CON_PARTICULA("[^;]*;[^;]*;[^;]*;[^;]*;[^;]*"),
        NOMBRE_SIN_PARTICULA("[^;]*;[^;]*;[^;]*;[^;]*"),
        ADICIONAL_FECHA(";\\d{8}"),
        ADICIONAL_LUGAR(";\\d{18}");
        
        private final String regex;
        
        private Patterns(String regex) {
            this.regex = regex;
        }
        
        public String getRegex() {
            return regex;
        }
    }
    
    /**
     * Número de registros permitidos para consultar
     */
    private static final int NUMERO_REGISTROS_PERMITIDOS_PARA_CONSULTAR = 1000000;
    
    /**
     * Número de líneas que contienen información para la consulta pero que no
     * son propiamente registros de consulta
     */
    private static final int NUMERO_REGISTROS_DE_INFORMACION = 5;
    
    /**
     * nombre archivo
     */
    private final String filename;
    
    /**
     * contenido archivo
     */
    private final String fileContent;
    
    /**
     * valores línea 3
     */
    private String[] valoresLinea4;
    
    /**
     * valores línea 4
     */
    private String[] valoresLinea5;
    
    /**
     * determina si tiene quinta línea
     */
    private boolean tieneQuintaLinea;
    
    /**
     * cantidad de líneas
     */
    private int cantidadDeLineas;
    
    /**
     * Tablas a consultar
     */
    private String[] tablasAConsultar;
    
    /**
     * Tipo de consulta
     */
    private String tipoDeConsulta;
    
    /** Indica si el archivo es para consulta en RD y otras tablas. */
    private Boolean errorSoloTablaRD;
    
    /** Indica si el archivo es para consulta en RD. */
    private Boolean archivoTablaRD;
    
    /**
     * Archivo de propriedades
     */
    private static final ResourceBundle properties = ResourceBundle.getBundle(SRCWConstants.CONFIG_PROPERTIES);
    
    /**
     * Constructor
     *
     * @param filename nombre archivo
     * @param fileContent contenido archivo
     */
    public FileValidator(String filename, String fileContent) {
        this.filename = filename;
        this.fileContent = fileContent;
    }
    
    /**
     * Validad la calidad de los datos (líneas)
     *
     * @return true si son válidas
     */
    public boolean validateCalidadDatos() {
        List<String> lines = Arrays.asList(fileContent.toString().split("\\n"));
        
        for (int i = 0; i < lines.size(); i++) {
            String linea = lines.get(i);
            if (!validateCalidadDatosXLinea(linea)) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Valida el contenido de un archivo (en formato StringBuilder)
     *
     * @return true si es válido el archivo
     */
    public Boolean validate() {
        this.errorSoloTablaRD = Boolean.FALSE;
        List<String> lines = Arrays.asList(fileContent.toString().split("\\n"));
        
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (!this.validateLine(filename, i, line)) {
                return false;
            }
        }
        
        cantidadDeLineas = lines.size();
        return true;
    }
    
    /**
     * Validador de lìneas para el caso de uso
     *
     * @param filename nombre archivo
     * @param index índice línea
     * @param line línea
     * @return true si es valida
     */
    private Boolean validateLine(String filename, int index, String line) {
        switch (index) {
            case 0:
                return this.validateCommentLine(line);
            case 1:
                return this.validateLineNumber2(filename, line);
            case 2:
                return this.validateCommentLine(line);
            case 3:
                return this.validateLineNumber4(filename, line);
            case 4:
                return this.validateLineNumber5(line);
            default:
                return this.validateEstructuraDatos(line);
        }
    }

    /**
     * Valida que una línea sea un comentario (inicia con ##)
     *
     * @param line línea de comentario
     * @return true si es válido
     */
    private Boolean validateCommentLine(String line) {
        return line.substring(0, 2).equals("##");
    }

    /**
     * Valida la línea 2 del documento standar para Cargar Consultas
     *
     * @param filename nombre archivo
     * @param line línea 2
     * @return true si es valida
     */
    private Boolean validateLineNumber2(String filename, String line) {
        this.errorSoloTablaRD = Boolean.FALSE;
        this.archivoTablaRD = Boolean.FALSE;
        String tipoConsulta = filename.substring(0, 2);
        String[] tablas = line.split(";");

        for (int i = 0; i < tablas.length; i++) {
            tablas[i] = tablas[i].trim().toUpperCase();
        }

        if (tipoConsulta.equals(properties.getString("TIPO_DOCUMENTO_CEDULA"))) {
            for (String tabla : tablas) {
                if (tabla.equals("ANI")
                        || tabla.equals(properties.getString("TIPO_REGISTRO_NACIMIENTO"))
                        || tabla.equals(properties.getString("TIPO_REGISTRO_DEFUNCION"))
                        || tabla.equals(properties.getString("TIPO_REGISTRO_MATRIMONIO"))
                        || tabla.equals(properties.getString("REPORTE_DEFUNCION"))) {

                    if (tabla.equals(properties.getString("REPORTE_DEFUNCION"))
                            && tablas.length > 1) {
                        this.errorSoloTablaRD = Boolean.TRUE;
                        return false;
                    } else if (tabla.equals(properties.getString("REPORTE_DEFUNCION"))
                            && tablas.length == 1) {
                        this.archivoTablaRD = Boolean.TRUE;
                    }
                } else {
                    return false;
                }
                
                
            }
        } else if (tipoConsulta.equals(properties.getString("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"))) {
            for (String tabla : tablas) {
                if (tabla.equals(properties.getString("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"))
                        || tabla.equals(properties.getString("TIPO_REGISTRO_NACIMIENTO"))
                        || tabla.equals(properties.getString("TIPO_REGISTRO_DEFUNCION"))
                        || tabla.equals(properties.getString("TIPO_REGISTRO_MATRIMONIO"))
                        || tabla.equals(properties.getString("REPORTE_DEFUNCION"))) {

                    if (tabla.equals(properties.getString("REPORTE_DEFUNCION"))
                            && tablas.length > 1) {
                        this.errorSoloTablaRD = Boolean.TRUE;
                        return false;
                    } else if (tabla.equals(properties.getString("REPORTE_DEFUNCION"))
                            && tablas.length == 1) {
                        this.archivoTablaRD = Boolean.TRUE;
                    }
                } else {
                    return false;
                }
            }
        } else if (tipoConsulta.equals(properties.getString("REGISTRO_CIVIL"))) {
            for (String tabla : tablas) {
                if (tabla.equals(properties.getString("TIPO_REGISTRO_NACIMIENTO"))
                        || tabla.equals(properties.getString("TIPO_REGISTRO_DEFUNCION"))
                        || tabla.equals(properties.getString("REPORTE_DEFUNCION"))) {

                    if (tabla.equals(properties.getString("REPORTE_DEFUNCION"))
                            && tablas.length > 1) {
                        this.errorSoloTablaRD = Boolean.TRUE;
                        return false;
                    } else if (tabla.equals(properties.getString("REPORTE_DEFUNCION"))
                            && tablas.length == 1) {
                        this.archivoTablaRD = Boolean.TRUE;
                    }
                } else {
                    return false;
                }
            }
        }

        tablasAConsultar = tablas;
        return true;
    }

    /**
     * Valida la línea 4 del documento standard de Cargar Consultas
     *
     * @param filename nombre archivo
     * @param line línea 4
     * @return true si es valida
     */
    private Boolean validateLineNumber4(String filename, String line) {
        String tipoConsulta = filename.substring(0, 2);
        String[] clasesConsulta = line.split(";");

        for (String clase : clasesConsulta) {
            clase = clase.trim();
            if (clase.equalsIgnoreCase(properties.getString("DOCUMENTO"))
                    || clase.equalsIgnoreCase(properties.getString("NOMBRE_PARTICULA"))
                    || clase.equalsIgnoreCase(properties.getString("NOMBRE_SIN_PARTICULA"))) {
            } else {
                return false;
            }
        }

        if (tipoConsulta.equals(properties.getString("REGISTRO_CIVIL"))
                || tipoConsulta.equals(properties.getString("TIPO_DOCUMENTO_TARJETA_IDENTIDAD"))) {
            for (String clase : clasesConsulta) {
                clase = clase.trim();
                if (clase.equalsIgnoreCase(properties.getString("NOMBRE_SIN_PARTICULA"))
                        || clase.equalsIgnoreCase(properties.getString("DOCUMENTO"))) {
                } else {
                    return false;
                }
            }
        }

        valoresLinea4 = clasesConsulta;
        tipoDeConsulta = "";
        for (String clase : clasesConsulta) {
            tipoDeConsulta += clase + ", ";
        }

        return true;
    }

    /**
     * Valida la línea 5
     *
     * @param filename nombre archivo
     * @param line línea 5
     * @return true si es válida
     */
    private Boolean validateLineNumber5(String line) {
        List<String> criteriosBusqueda = Arrays.asList(line.trim().split(";"));
        List<String> clasesDeConsulta = Arrays.asList(valoresLinea4);
        valoresLinea5 = new String[0];
        
        if (!clasesDeConsulta.contains(properties.getString("NOMBRE_PARTICULA"))
                && !clasesDeConsulta.contains(properties.getString("NOMBRE_SIN_PARTICULA"))) {
            tieneQuintaLinea = true;
            
            if (!criteriosBusqueda.contains("")
                    && (criteriosBusqueda.contains(properties.getString("FECHA_NACIMIENTO"))
                        || criteriosBusqueda.contains(properties.getString("LUGAR_NACIMIENTO"))
                        || criteriosBusqueda.contains(properties.getString("FECHA_DEFUNCION"))
                        || criteriosBusqueda.contains(properties.getString("LUGAR_DEFUNCION")))) {
                return false;
            }
            
            tieneQuintaLinea = false;
            return true;
        } else {
            tieneQuintaLinea = true;
            for (int i = 0; i < criteriosBusqueda.size(); i++) {
                String criterio = criteriosBusqueda.get(i);
                criteriosBusqueda.set(i, criterio.trim().toUpperCase());
            }
            
            if (this.archivoTablaRD && !criteriosBusqueda.isEmpty()
                    && (criteriosBusqueda.contains(properties.getString("FECHA_NACIMIENTO"))
                        || criteriosBusqueda.contains(properties.getString("LUGAR_NACIMIENTO")))) {
                return false;
            }
            
            if (!criteriosBusqueda.contains("")
                    && !criteriosBusqueda.contains(properties.getString("FECHA_NACIMIENTO"))
                    && !criteriosBusqueda.contains(properties.getString("LUGAR_NACIMIENTO"))
                    && !criteriosBusqueda.contains(properties.getString("FECHA_DEFUNCION"))
                    && !criteriosBusqueda.contains(properties.getString("LUGAR_DEFUNCION"))) {
                return false;
            }
        }
        
        valoresLinea5 = criteriosBusqueda.toArray(new String[0]);
        return true;
    }

    /**
     * valida la estructura de los datos de consulta, desde la línea 6 en
     * adelante
     *
     * @param filename nombre archivo
     * @param index índice de la línea
     * @param line línea a validar
     * @return true si son válidos
     */
    private Boolean validateEstructuraDatos(String line) {
        for (String clase : valoresLinea4) {
            if (clase.equalsIgnoreCase(properties.getString("DOCUMENTO"))) {
                String regex = Patterns.NUMERO_DOCUMENTO.getRegex();
                
                if (!line.matches(regex)) {
                    return false;
                }
            } else if (clase.equalsIgnoreCase(properties.getString("NOMBRE_PARTICULA"))
                    || clase.equalsIgnoreCase(properties.getString("NOMBRE_SIN_PARTICULA"))) {
                String regex = "";
                
                if (clase.equalsIgnoreCase(properties.getString("NOMBRE_PARTICULA"))) {
                    regex += Patterns.NOMBRE_CON_PARTICULA.getRegex();
                }
                
                if (clase.equalsIgnoreCase(properties.getString("NOMBRE_SIN_PARTICULA"))) {
                    regex += Patterns.NOMBRE_SIN_PARTICULA.getRegex();
                }
                
                if (valoresLinea5.length > 0) {
                    for (String criterio : valoresLinea5) {
                        regex += (criterio.equalsIgnoreCase(properties.getString("FECHA_NACIMIENTO"))
                                || criterio.equalsIgnoreCase(properties.getString("FECHA_DEFUNCION"))) ? Patterns.ADICIONAL_FECHA.getRegex() : "";
                        regex += (criterio.equalsIgnoreCase(properties.getString("LUGAR_NACIMIENTO"))
                                || criterio.equalsIgnoreCase(properties.getString("LUGAR_DEFUNCION"))) ? Patterns.ADICIONAL_LUGAR.getRegex() : "";
                    }
                    
                    if (!line.matches(regex)) {
                        return false;
                    }
                }
            }
        }
        
        return true;
    }
    
    /**
     * Determina si el numero de lineas en el archivo es válido
     *
     * @return true si es válido
     */
    public boolean esNumeroDeLineasValido() {
        int totalLineas = cantidadDeLineas;
        int cantidadRegistros = totalLineas - NUMERO_REGISTROS_DE_INFORMACION;

        if (!(cantidadRegistros <= NUMERO_REGISTROS_PERMITIDOS_PARA_CONSULTAR)) {
            return false;
        }

        cantidadDeLineas = cantidadRegistros;
        return true;
    }
    
    /**
     * Determina si el archivo tiene registros a consultar.
     *
     * @return true si es válido
     */
    public boolean tieneRegistrosAConsultar() {
        int totalLineas = cantidadDeLineas;
        int cantidadRegistros = totalLineas - NUMERO_REGISTROS_DE_INFORMACION;
        
        if (cantidadRegistros <= 0) {
            return false;
        }
        
        return true;
    }

    /**
     * Valida una línea con respecto al REGEX parametrizado
     *
     * @param line línea
     * @return true si es válida
     */
    private boolean validateCalidadDatosXLinea(String line) {
        String caracteresProhibidos = properties.getString("CARACTERES_PROHIBIDOS");
        Pattern pattern = Pattern.compile(caracteresProhibidos);
        Matcher match = pattern.matcher(line);
        return !match.find();
    }

    // Getters / Setters -------------------------------------------------------
    /**
     * Obtiene valores línea 4
     *
     * @return Arreglo valores línea 4
     */
    public String[] getValoresLinea4() {
        return valoresLinea4;
    }

    /**
     * Setea valores línea 4
     *
     * @param valoresLinea4 valores línea 4
     */
    public void setValoresLinea4(String[] valoresLinea4) {
        this.valoresLinea4 = valoresLinea4;
    }

    /**
     * Obtiene valores línea 5
     *
     * @return Arreglo con valores línea 5
     */
    public String[] getValoresLinea5() {
        return valoresLinea5;
    }

    /**
     * Setea valores línea 5
     *
     * @param valoresLinea5 valores línea 5
     */
    public void setValoresLinea5(String[] valoresLinea5) {
        this.valoresLinea5 = valoresLinea5;
    }

    /**
     * Obtiene si tiene quinta linea
     *
     * @return true si tiene quinta línea
     */
    public boolean getTieneQuintaLinea() {
        return tieneQuintaLinea;
    }

    /**
     * Setea si tiene quinta línea
     *
     * @param tieneQuintaLinea quinta línea
     */
    public void setTieneQuintaLinea(boolean tieneQuintaLinea) {
        this.tieneQuintaLinea = tieneQuintaLinea;
    }

    /**
     * Obtiene cantidad de líneas
     *
     * @return cantidad de líneas
     */
    public int getCantidadDeLineas() {
        return cantidadDeLineas;
    }

    /**
     * Setea cantidad de líneas
     *
     * @param cantidadDeLineas cantidad de líneas
     */
    public void setCantidadDeLineas(int cantidadDeLineas) {
        this.cantidadDeLineas = cantidadDeLineas;
    }

    /**
     * Obtiene tablas a consultar
     *
     * @return tablas a consultar
     */
    public String[] getTablasAConsultar() {
        return tablasAConsultar;
    }

    /**
     * Setea tablas a consultar
     *
     * @param tablasAConsultar tablas a consultar
     */
    public void setTablasAConsultar(String[] tablasAConsultar) {
        this.tablasAConsultar = tablasAConsultar;
    }

    /**
     * Obtiene tipo de consulta
     *
     * @return tipo de consulta
     */
    public String getTipoDeConsulta() {
        return tipoDeConsulta;
    }

    /**
     * Setea tipo de consulta
     *
     * @param tipoDeConsulta tipo de consulta
     */
    public void setTipoDeConsulta(String tipoDeConsulta) {
        this.tipoDeConsulta = tipoDeConsulta;
    }
    
    /**
     * Retorna si el archivo es para consultar en RD y otras tablas.
     *
     * @return {@link #errorSoloTablaRD}.
     */
    public Boolean getErrorSoloTablaRD() {
        return errorSoloTablaRD;
    }
}
