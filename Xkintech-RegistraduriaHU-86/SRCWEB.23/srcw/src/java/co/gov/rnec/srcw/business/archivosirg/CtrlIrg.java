/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.archivosirg;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ConsecutivoIRG;
import co.gov.rnec.srcw.model.HijoLegitimo;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.ObservacionesRCD;
import co.gov.rnec.srcw.model.ObservacionesRCM;
import co.gov.rnec.srcw.model.ObservacionesRCN;
import co.gov.rnec.srcw.model.Parametro;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.TextoCorreo;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.EnvioCorreo;
import co.gov.rnec.srcw.utilities.HijoLegitimadoParser;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.utilities.Utilidades;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;

/**
 * Controlador de lógica de proceso IRG.
 * 
 * @author ljreyes
 */
public class CtrlIrg {
    private static final Logger LOG = Logger.getLogger(CtrlIrg.class.getName());
    
    /** Condificación a usar en el archivo. */
    private final static String CODIFICACION = PropertyGetter.getConfigProperty("CODIFICACION_ANSI");
    /** Código de parámetro de ruta compartida IRG. */
    private final static int CODIGO_RUTA_IRG_DESTINO = Integer.parseInt(PropertyGetter.getConfigProperty("RUTA_COMPARTIDA_IRG"));
    /** Separador de campos en archivo. */
    private final static String SEPARADOR = "\t";
    /** Tipo de documento cédula de ciudadania. */
    private final static String CEDULA_DE_CIUDADANIA = PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA");
    /** Tipo de documento sin testigos. */
    private final static String TIPO_DOCUMENTO_SIN_TESTIGO = PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO");
    //Código país colombia
    private final static int CODIGO_PAIS_COLOMBIA_PMT = Integer.parseInt(PropertyGetter.getConfigProperty("CODIGO_PAIS_COLOMBIA_PMT"));
    
    /** Fecha de ejecución de la interfaz - Formato yyyyMMdd.*/
    private final String fechaEjecucion;
    /** Dao Observaciones RCN. */
    private final JpaGenericController<ObservacionesRCN> daoObservacionesRCN = new JpaGenericController<>(ObservacionesRCN.class);
    /** Dao Observaciones RCM. */
    private final JpaGenericController<ObservacionesRCM> daoObservacionesRCM = new JpaGenericController<>(ObservacionesRCM.class);
    /** Dao Observaciones RCD. */
    private final JpaGenericController<ObservacionesRCD> daoObservacionesRCD = new JpaGenericController<>(ObservacionesRCD.class);
    
    /** Constructor vacio. */
    public CtrlIrg() {
        this.fechaEjecucion = DateOperations.getFechaActual("yyyyMMdd");
    }
    
    /**
     * Crea la ruta de archivos IRG para una oficina.
     * 
     * @param rutaBase ruta base de almacenamiento de archivos IRG.
     * @param tipoOficina tipo de oficina a la cual se le genera la ruta.
     * @param tipoRC tipo de registro civil a generar ruta.
     */
    public void crearRuta(String rutaBase, String tipoOficina, String tipoRC) {
        File folder = new File(rutaBase  + "/" + this.fechaEjecucion + "/" + tipoOficina.toUpperCase() + "/" + tipoRC.toUpperCase());
        
        if (folder.exists() == false) {
            folder.mkdirs();
        }
        
        folder = null;
    }
    
    /***
     * Construye el nombre del archivo a generar.
     * 
     * @param tipoRC tipo de registro civil.
     * @param inscripcion indica si el archivo es de registros civiles inscritos ({@code true}) o reemplazados ({@code false}).
     * @param consecutivo consecutivo del tipo de oficina.
     * @param tipoOficina número identificador del tipo de oficina para IRG.
     * @return 
     */
    public String generarNombre(String tipoRC, boolean inscripcion, Integer consecutivo, int tipoOficina) {
        return DateOperations.getFechaFormateada(new Date(), "yyyyMMdd")
                + "_"
                + (inscripcion ? "crea" : "mod")
                + tipoRC.toLowerCase()
                + "_"
                + String.valueOf(tipoOficina)
                + StringUtils.leftPad(consecutivo.toString(), 2, "0")
                + ".dat";
    }
    
    /**
     * Genera la ruta del archivo IRG a crear.
     * 
     * <p>Si la ruta no existe la crea.</p>
     * 
     * @param rutaBase ruta base del sistema
     * @param tipoOficina tipo de oficina a generar ruta.
     * @param tipoRC tipo de registro civil.
     * @return 
     */
    public String getRutaArchivo(String rutaBase, String tipoOficina, String tipoRC) {
        String rutaArchivo = rutaBase + "/" + this.fechaEjecucion + "/" + tipoOficina.toUpperCase() + "/" + tipoRC.toLowerCase();
        
        File folder = new File(rutaArchivo);
        
        if (folder.exists() == false) {
            folder.mkdirs();
        }
        
        folder = null;
        
        return rutaArchivo;
    }
    
    /**
     * Genera el siguiente consecutivo a usar en la generación del archivo IRG.
     * 
     * @param tipoRC tipo de registro civil.
     * @param tipoOficina tipo de oficina.
     * @return siguiente consecutivo del tipo de oficina y registro civil para IRG.
     * @throws Exception 
     */
    public Integer siguienteConsecutivo(String tipoRC, String tipoOficina) throws Exception {
        JpaGenericController<ConsecutivoIRG> jpaConsecutivoIRG = new JpaGenericController<>(ConsecutivoIRG.class);
        ConsecutivoIRG consecutivoIRG;
        consecutivoIRG = jpaConsecutivoIRG.find(
                "ConsecutivoIRG.findByTipoRegistroOficina", 
                new String[]{"tipoRegistro", "tipoOficina"}, 
                tipoRC, 
                tipoOficina
        );
            
        Integer consecutivo = consecutivoIRG.getConsecutivoCreacion();
        
        consecutivo++;
        
        if (consecutivo > 99) {
            consecutivo = 1;
        }
        
        consecutivoIRG.setConsecutivoCreacion(consecutivo);
        jpaConsecutivoIRG.edit(consecutivoIRG);
        
        return consecutivo;
    }
    
    /**
     * Crea el archivo IRG para los RCN listados y copia el archivo a la ruta de entrega.
     * @param tipoOficina tipo de oficina de los registros civiles.
     * @param listaDatos listado de RCNs a guardar en el archivo.
     * @param archivoDestino ruta y nombre de archivo a crear.
     * @param inscripcion indica si el archivo es de registros civiles inscritos ({@code true}) o reemplazados ({@code false}).
     * @return {@code true} si el archivo fue creado.
     * @throws FileNotFoundException
     * @throws UnsupportedEncodingException
     * @throws IOException 
     */
    public boolean grabarArchivoRCN(String tipoOficina, List<Rcn> listaDatos, String archivoDestino, boolean inscripcion) throws FileNotFoundException, UnsupportedEncodingException, IOException {
        if (listaDatos == null || listaDatos.isEmpty()) {
            return true;
        }
        
        File archivo = new File(archivoDestino);
        
        LOG.log(Level.INFO, "IRG - RCN {0} - Inicia Creación Archivo.", inscripcion ? "Inscripción" : "Reemplazo");
        try (BufferedWriter escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), CODIFICACION))) {
            for (Rcn rcn : listaDatos) {
                escritura.write(generarLineaRCN(rcn, inscripcion));
                escritura.write("\r\n");
            }
        }

        LOG.log(Level.INFO, "IRG - RCN {0} - Inicia Copiado Archivo.", inscripcion ? "Inscripción" : "Reemplazo");
        copiarArchivo(archivo, tipoOficina, PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"));
        
        return true;
    }
    
    /**
     * Crea el archivo IRG para los RCM listados y copia el archivo a la ruta de entrega.
     * @param tipoOficina tipo de oficina de los registros civiles.
     * @param listaDatos listado de RCMs a guardar en el archivo.
     * @param archivoDestino ruta y nombre de archivo a crear.
     * @param inscripcion indica si el archivo es de registros civiles inscritos ({@code true}) o reemplazados ({@code false}).
     * @return {@code true} si el archivo fue creado.
     * @throws FileNotFoundException
     * @throws UnsupportedEncodingException
     * @throws IOException 
     */
    public boolean grabarArchivoRCM(String tipoOficina, List<Rcm> listaDatos, String archivoDestino, boolean inscripcion) throws FileNotFoundException, UnsupportedEncodingException, IOException {
        if (listaDatos == null || listaDatos.isEmpty()) {
            return true;
        }
        
        File archivo = new File(archivoDestino);
        
        LOG.log(Level.INFO, "IRG - RCM {0} - Inicia Creación Archivo.", inscripcion ? "Inscripción" : "Reemplazo");
        try (BufferedWriter escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), CODIFICACION))) {
            for (Rcm rcm : listaDatos) {
                escritura.write(generarLineaRCM(rcm, inscripcion));
                escritura.write("\r\n");
            }
        }
        
        LOG.log(Level.INFO, "IRG - RCM {0} - Inicia Copiado Archivo.", inscripcion ? "Inscripción" : "Reemplazo");
        copiarArchivo(archivo, tipoOficina, PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"));
        
        return true;
    }
    
    /**
     * Crea el archivo IRG para los RCD listados y copia el archivo a la ruta de entrega.
     * @param tipoOficina tipo de oficina de los registros civiles.
     * @param listaDatos listado de RCDs a guardar en el archivo.
     * @param archivoDestino ruta y nombre de archivo a crear.
     * @param inscripcion indica si el archivo es de registros civiles inscritos ({@code true}) o reemplazados ({@code false}).
     * @return {@code true} si el archivo fue creado.
     * @throws FileNotFoundException
     * @throws UnsupportedEncodingException
     * @throws IOException 
     */
    public boolean grabarArchivoRCD(String tipoOficina, List<Rcd> listaDatos, String archivoDestino, boolean inscripcion) throws FileNotFoundException, UnsupportedEncodingException, IOException {
        if (listaDatos == null || listaDatos.isEmpty()) {
            return true;
        }
        
        File archivo = new File(archivoDestino);
        
        LOG.log(Level.INFO, "IRG - RCD {0} - Inicia Creación Archivo.", inscripcion ? "Inscripción" : "Reemplazo");
        try (BufferedWriter escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), CODIFICACION))) {
            for (Rcd rcd : listaDatos) {
                escritura.write(generarLineaRCD(rcd, inscripcion));
                escritura.write("\r\n");
            }
        }
        
        LOG.log(Level.INFO, "IRG - RCD {0} - Inicia Copiado Archivo.", inscripcion ? "Inscripción" : "Reemplazo");
        copiarArchivo(archivo, tipoOficina, PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"));
        
        return true;
    }
    
    /**
     * Genera la línea del archivo IRG para un RCN dado.
     * @param rcn datos del RCN a ingresar al archivo.
     * @param inscripcion indica si es inscripción ({@code true}) o reemplazo ({@code false}).
     * @return linea a agregar en el archivo IRG.
     */
    private String generarLineaRCN(Rcn rcn, boolean inscripcion) {
        StringBuilder linea = new StringBuilder();
        //serial
        linea.append(rcn.getSerial() != null ? Utilidades.lpad(rcn.getSerial(), 10, "0") : "").append(SEPARADOR);
        //fecha inscripción
        if (rcn.getFechaInscripcion() != null) {
            linea.append(DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "yyyyMMdd"));
        } else if (rcn.getFechaInscripcionINV() != null && !rcn.getFechaInscripcionINV().isEmpty()) {
            linea.append(rcn.getFechaInscripcionINV().substring(6, 10))
                    .append(rcn.getFechaInscripcionINV().substring(3, 5))
                    .append(rcn.getFechaInscripcionINV().substring(0, 2));
        }
        linea.append(SEPARADOR);
        //nuip inscrito
        if (rcn.getNumeroDocIdentidadInscrito() != null && rcn.getNumeroDocIdentidadInscrito().length() == 10) {
            linea.append(rcn.getNumeroDocIdentidadInscrito().toUpperCase());
        }
        linea.append(SEPARADOR);
        //nip inscrito
        if (rcn.getNumeroDocIdentidadInscrito() != null && rcn.getNumeroDocIdentidadInscrito().length() == 11) {
            linea.append(rcn.getNumeroDocIdentidadInscrito().toUpperCase());
        }
        linea.append(SEPARADOR);
        //oficina
        linea.append(rcn.getCodOficina() != null ? rcn.getCodOficina().getCodOficina() : "").append(SEPARADOR);
        //clase doc inscrito
        linea.append(rcn.getClaseDocIdentidadInscrito() != null ? rcn.getClaseDocIdentidadInscrito().getClaseDoc() : "").append(SEPARADOR);
        //id num doc inscrito
        linea.append(
                (inscripcion 
                        && CEDULA_DE_CIUDADANIA.equalsIgnoreCase(
                                rcn.getClaseDocIdentidadInscrito() != null 
                                        ? rcn.getClaseDocIdentidadInscrito().getClaseDoc() 
                                        : ""
                        )
                ) || !inscripcion 
                        ? rcn.getNumeroDocIdentidadInscrito().toUpperCase()
                        : ""
        ).append(SEPARADOR);
        //primer apellido inscrito
        linea.append(rcn.getPrimerApellidoInscrito() != null ? rcn.getPrimerApellidoInscrito().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo apellido inscrito
        linea.append(rcn.getSegundoApellidoInscrito() != null ? rcn.getSegundoApellidoInscrito().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //primer nombre inscrito
        linea.append(rcn.getPrimerNombreInscrito() != null ? rcn.getPrimerNombreInscrito().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo nombre inscrito
        linea.append(rcn.getSegundoNombreInscrito() != null ? rcn.getSegundoNombreInscrito().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //sexo
        linea.append(rcn.getSexo() != null ? rcn.getSexo().getCodSexo() : "").append(SEPARADOR);
        //grupo sanguineo sirc
        linea.append(rcn.getGrupoSang() != null ? rcn.getGrupoSang().getEquivalenciaSirc() : "").append(SEPARADOR);
        //fecha nacimiento
        if (rcn.getFechaNacimientoInscrito() != null) {
            linea.append(DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "yyyyMMdd"));
        } else if (rcn.getFechaInscripcionINV() != null && !rcn.getFechaInscripcionINV().isEmpty()) {
            linea.append(rcn.getFechaNacimientoInscritoINV().substring(6, 10))
                    .append(rcn.getFechaNacimientoInscritoINV().substring(3, 5))
                    .append(rcn.getFechaNacimientoInscritoINV().substring(0, 2));
        }
        linea.append(SEPARADOR);
        //código país nacimiento
        linea.append(rcn.getPaisNacimientoInscrito() != null ? rcn.getPaisNacimientoInscrito().getCodPais() : "").append(SEPARADOR);
        //código departamento nacimiento
        linea.append(rcn.getDeptoNacimientoInscrito() != null && rcn.getDeptoNacimientoInscrito().getCodDepto() > 0 ? rcn.getDeptoNacimientoInscrito().getCodDepto() : "").append(SEPARADOR);
        //código municipio nacimiento colombia
        linea.append(rcn.getPaisNacimientoInscrito() != null && rcn.getMpioNacimientoInscrito() != null && rcn.getPaisNacimientoInscrito().getCodPais() == CODIGO_PAIS_COLOMBIA_PMT 
                ? rcn.getMpioNacimientoInscrito().getMpio() : "").append(SEPARADOR);
        //código corregimiento nacimiento
        linea.append(rcn.getCorregNacimientoInscrito() != null ? rcn.getCorregNacimientoInscrito().getCodCorreg() : "").append(SEPARADOR);
        //código municipio nacimiento extranjero
        linea.append(rcn.getPaisNacimientoInscrito() != null && rcn.getMpioNacimientoInscrito() != null && rcn.getPaisNacimientoInscrito().getCodPais() != CODIGO_PAIS_COLOMBIA_PMT 
                ? rcn.getMpioNacimientoInscrito().getCodMpio() : "").append(SEPARADOR);
        //clase doc madre
        linea.append(rcn.getClaseDocIdentidadMadre() != null ? rcn.getClaseDocIdentidadMadre().getClaseDoc() : "").append(SEPARADOR);
        //num doc madre
        linea.append(rcn.getNumDocIdentidadMadre() != null ? rcn.getNumDocIdentidadMadre().toUpperCase() : "").append(SEPARADOR);
        //primer apellido madre
        linea.append(rcn.getPrimerApellidoMadre() != null ? rcn.getPrimerApellidoMadre().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo apellido madre
        linea.append(rcn.getSegundoApellidoMadre() != null ? rcn.getSegundoApellidoMadre().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //primer nombre madre
        linea.append(rcn.getPrimerNombreMadre() != null ? rcn.getPrimerNombreMadre().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo nombre madre
        linea.append(rcn.getSegundoNombreMadre() != null ? rcn.getSegundoNombreMadre().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //clase doc padre
        linea.append(rcn.getClaseDocIdentidadPadre() != null ? rcn.getClaseDocIdentidadPadre().getClaseDoc() : "").append(SEPARADOR);
        //num doc padre
        linea.append(rcn.getNumeroDocIdentidadPadre() != null ? rcn.getNumeroDocIdentidadPadre().toUpperCase() : "").append(SEPARADOR);
        //primer apellido padre
        linea.append(rcn.getPrimerApellidoPadre() != null ? rcn.getPrimerApellidoPadre().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo apellido padre
        linea.append(rcn.getSegundoApellidoPadre() != null ? rcn.getSegundoApellidoPadre().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //primer nombre padre
        linea.append(rcn.getPrimerNombrePadre() != null ? rcn.getPrimerNombrePadre().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo nombre padre
        linea.append(rcn.getSegundoNombrePadre() != null ? rcn.getSegundoNombrePadre().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //tipo declarante
        linea.append(rcn.getTipoDeclarante() != null ? rcn.getTipoDeclarante() : "").append(SEPARADOR);
        //tipo declarante jurídico
        if (rcn.getTipoDeclaranteJuridico() != null && rcn.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() != null) {
            linea.append(
                    rcn.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico()
                            .substring(
                                    rcn.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico().length() - 2
                            )
            );
        }
        linea.append(SEPARADOR);
        //clase doc declarante
        linea.append(rcn.getClaseDocIdentidadDeclarante() != null ? rcn.getClaseDocIdentidadDeclarante().getClaseDoc() : "").append(SEPARADOR);
        //num doc declarante
        linea.append(rcn.getNumDocIdentidadDeclarante() != null ? rcn.getNumDocIdentidadDeclarante().toUpperCase() : "").append(SEPARADOR);
        //primer apellido declarante
        linea.append(rcn.getPrimerApellidoDeclarante() != null ? rcn.getPrimerApellidoDeclarante().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo apellido declarante
        linea.append(rcn.getSegundoApellidoDeclarante() != null ? rcn.getSegundoApellidoDeclarante().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //primer nombre declarante
        linea.append(rcn.getPrimerNombreDeclarante() != null ? rcn.getPrimerNombreDeclarante().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo nombre declarante
        linea.append(rcn.getSegundoNombreDeclarante() != null ? rcn.getSegundoNombreDeclarante().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //clase doc testigo 1
        linea.append(rcn.getClaseDocIdentidadTestigo1() != null ? rcn.getClaseDocIdentidadTestigo1().getClaseDoc().replaceAll(TIPO_DOCUMENTO_SIN_TESTIGO, "") : "").append(SEPARADOR);
        //num doc testigo 1
        linea.append(rcn.getNumDocIdentidadTestigo1() != null ? rcn.getNumDocIdentidadTestigo1().toUpperCase() : "").append(SEPARADOR);
        //primer apellido testigo 1
        linea.append(rcn.getPrimerApellidoTestigo1() != null ? rcn.getPrimerApellidoTestigo1().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo apellido testigo 1
        linea.append(rcn.getSegundoApellidoTestigo1() != null ? rcn.getSegundoApellidoTestigo1().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //primer nombre testigo 1
        linea.append(rcn.getPrimerNombreTestigo1() != null ? rcn.getPrimerNombreTestigo1().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo nombre testigo 1
        linea.append(rcn.getSegundoNombreTestigo1() != null ? rcn.getSegundoNombreTestigo1().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //clase doc testigo 2
        linea.append(rcn.getClaseDocIdentidadTestigo2() != null ? rcn.getClaseDocIdentidadTestigo2().getClaseDoc().replaceAll(TIPO_DOCUMENTO_SIN_TESTIGO, "") : "").append(SEPARADOR);
        //num doc testigo 2
        linea.append(rcn.getNumDocIdentidadTestigo2() != null ? rcn.getNumDocIdentidadTestigo2().toUpperCase() : "").append(SEPARADOR);
        //primer apellido testigo 2
        linea.append(rcn.getPrimerApellidoTestigo2() != null ? rcn.getPrimerApellidoTestigo2().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo apellido testigo 2
        linea.append(rcn.getSegundoApellidoTestigo2() != null ? rcn.getSegundoApellidoTestigo2().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //primer nombre testigo 2
        linea.append(rcn.getPrimerNombreTestigo2() != null ? rcn.getPrimerNombreTestigo2().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo nombre testigo 2
        linea.append(rcn.getSegundoNombreTestigo2() != null ? rcn.getSegundoNombreTestigo2().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //primera nacionalidad madre
        if (rcn.getPrimeraNacionalidadMadre() != null) {
            linea.append(rcn.getPrimeraNacionalidadMadre().getCodPais());
        }
        linea.append(SEPARADOR);
        //segunda nacionalidad madre
        if (rcn.getSegundaNacionalidadMadre() != null) {
            linea.append(rcn.getSegundaNacionalidadMadre().getCodPais());
        }
        linea.append(SEPARADOR);
        //primera nacionalidad padre
        if (rcn.getPrimeraNacionalidadPadre() != null) {
            linea.append(rcn.getPrimeraNacionalidadPadre().getCodPais());
        }
        linea.append(SEPARADOR);
        //segunda nacionalidad padre
        if (rcn.getSegundaNacionalidadPadre() != null) {
            linea.append(rcn.getSegundaNacionalidadPadre().getCodPais());
        }
        linea.append(SEPARADOR);
        //tipo filiación
        if (rcn.getTipoFiliacion() != null) {
            linea.append(rcn.getTipoFiliacion().getCodTipoFiliacion());
        }
        linea.append(SEPARADOR);
        //tipo doc antecedente
        if (rcn.getTipoDocAntecedente() != null) {
            linea.append(rcn.getTipoDocAntecedente().getCodTipoDocAntecedente());
        }
        linea.append(SEPARADOR);
        //num doc antecedente
        if (inscripcion) {
            if (rcn.getTipoDocAntecedente() != null && CEDULA_DE_CIUDADANIA.equalsIgnoreCase(rcn.getTipoDocAntecedente().getCodTipoDocAntecedente())) {
                linea.append(rcn.getNumeroDocIdentidadInscrito() != null ? rcn.getNumeroDocIdentidadInscrito().toUpperCase() : "");
            } else {
                linea.append(rcn.getNumCertificadoNacidoVivo() != null ? rcn.getNumCertificadoNacidoVivo().toUpperCase() : "");
            }
        } else {
            linea.append(
                rcn.getNumCertificadoNacidoVivo() != null ? rcn.getNumCertificadoNacidoVivo().toUpperCase() : ""
            );
        }
        linea.append(SEPARADOR);
        //oficina expedición doc atencedente
        linea.append(SEPARADOR);
        //nombres funcionario autoriza
        linea.append(
            rcn.getNombreFuncionarioAutoriza() != null ? rcn.getNombreFuncionarioAutoriza().toUpperCase() : ""
        ).append(SEPARADOR);
        //notas
        linea.append(
            rcn.getNotasIRG() != null ? rcn.getNotasIRG().toUpperCase() : ""
        ).append(SEPARADOR);
        //descripción complementaria
        linea.append(SEPARADOR);
        //serial y fecha inscripcion rcn anterior
        if (!inscripcion && rcn.getNotas() != null) {
            List<Notas> notas = NotaParser.stringToNotas(rcn.getNotas());
            
            for (Notas nota: notas) {
                String [] str = NotaParser.datosRCReemplazado(nota);
                
                if (str != null) {
                    linea.append(str[0]).append(SEPARADOR);
                    linea.append(str[1]).append(SEPARADOR);
                    break;
                }
            }
        } else {
            linea.append(SEPARADOR).append(SEPARADOR);
        }
        //observaciones
        linea.append(obtenerObservacionesRCN(rcn.getIdRCN())).append(SEPARADOR);
        //primera nacionalidad inscrito
        if (rcn.getPrimeraNacionalidadInscrito()!= null) {
            linea.append(rcn.getPrimeraNacionalidadInscrito().getCodPais());
        }
        linea.append(SEPARADOR);
        //segunda nacionalidad inscrito
        if (rcn.getSegundaNacionalidadInscrito() != null) {
            linea.append(rcn.getSegundaNacionalidadInscrito().getCodPais());
        }
        linea.append(SEPARADOR);
        //hora nacimiento inscrito
        linea.append(DateOperations.getFechaFormateada(rcn.getHoraNacimientoInscrito(), DateOperations.TIME_FORMAT_HH_MM)).append(SEPARADOR);
        //dirección declarante
        linea.append(SEPARADOR);
        //teléfono declarante
        linea.append(SEPARADOR);
        //dirección testigo 1
        linea.append(SEPARADOR);
        //teléfono testigo 1
        linea.append(SEPARADOR);
        //dirección testigo 2
        linea.append(SEPARADOR);
        //teléfono testigo 2
        linea.append(SEPARADOR);
        //serial complementario
        linea.append(SEPARADOR);
        //código usuario
        linea.append(SEPARADOR);
        //tipo formato rcn
        
        return linea.toString();
    }
    
    /**
     * Genera la línea del archivo IRG para un RCM dado.
     * @param rcm datos del RCN a ingresar al archivo.
     * @param inscripcion indica si es inscripción ({@code true}) o reemplazo ({@code false}).
     * @return linea a agregar en el archivo IRG.
     */
    private String generarLineaRCM(Rcm rcm, boolean inscripcion) {
        StringBuilder linea = new StringBuilder();
        //serial
        linea.append(rcm.getSerial() != null ? Utilidades.lpad(rcm.getSerial(), 10, "0") : "").append(SEPARADOR);
        //fecha inscripción
        if (rcm.getFechaInscripcion() != null) {
            linea.append(DateOperations.getFechaFormateada(rcm.getFechaInscripcion(), "yyyyMMdd"));
        } else if (rcm.getFechaInscripcionINV() != null && !rcm.getFechaInscripcionINV().isEmpty()) {
            linea.append(rcm.getFechaInscripcionINV().substring(6, 10))
                    .append(rcm.getFechaInscripcionINV().substring(3, 5))
                    .append(rcm.getFechaInscripcionINV().substring(0, 2));
        }
        linea.append(SEPARADOR);
        //oficina
        linea.append(rcm.getCodOficinaRCM() != null ? rcm.getCodOficinaRCM().getCodOficina() : "").append(SEPARADOR);
        //código país celebración
        linea.append(rcm.getPaisCelebracion()!= null ? rcm.getPaisCelebracion().getCodPais() : "").append(SEPARADOR);
        //código departamento celebración
        linea.append(rcm.getDeptoCelebracion() != null && rcm.getDeptoCelebracion().getCodDepto() > 0 ? rcm.getDeptoCelebracion().getCodDepto() : "").append(SEPARADOR);
        //código municipio celebración colombia
        linea.append(rcm.getPaisCelebracion() != null && rcm.getMpioCelebracion() != null && rcm.getPaisCelebracion().getCodPais() == CODIGO_PAIS_COLOMBIA_PMT 
                ? rcm.getMpioCelebracion().getMpio() : "").append(SEPARADOR);
        //código municipio celebración extranjero
        linea.append(rcm.getPaisCelebracion() != null && rcm.getMpioCelebracion() != null && rcm.getPaisCelebracion().getCodPais() != CODIGO_PAIS_COLOMBIA_PMT 
                ? rcm.getMpioCelebracion().getCodMpio() : "").append(SEPARADOR);
        //código corregimiento celebración
        linea.append(SEPARADOR);
        //oficina origen documento antecedente
        linea.append(SEPARADOR);
        //fecha celebración
        if (rcm.getFechaCelebracionMatrimonio() != null) {
            linea.append(DateOperations.getFechaFormateada(rcm.getFechaCelebracionMatrimonio(), "yyyyMMdd"));
        } else if (rcm.getFechaCelebracionMatrimonioINV() != null && !rcm.getFechaCelebracionMatrimonioINV().isEmpty()) {
            linea.append(rcm.getFechaCelebracionMatrimonioINV().substring(6, 10))
                    .append(rcm.getFechaCelebracionMatrimonioINV().substring(3, 5))
                    .append(rcm.getFechaCelebracionMatrimonioINV().substring(0, 2));
        }
        linea.append(SEPARADOR);
        //primer apellido contrayente
        linea.append(rcm.getPrimerApellidoContrayente() != null ? rcm.getPrimerApellidoContrayente().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo apellido contrayente
        linea.append(rcm.getSegundoApellidoContrayente() != null ? rcm.getSegundoApellidoContrayente().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //primer nombre contrayente
        linea.append(rcm.getPrimerNombreContrayente() != null ? rcm.getPrimerNombreContrayente().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo nombre contrayente
        linea.append(rcm.getSegundoNombreContrayente() != null ? rcm.getSegundoNombreContrayente().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //clase doc contrayente
        linea.append(rcm.getClaseDocContrayente() != null ? rcm.getClaseDocContrayente().getClaseDoc() : "").append(SEPARADOR);
        //num doc contrayente
        linea.append(rcm.getNumDocContrayente() != null ? rcm.getNumDocContrayente().toUpperCase() : "").append(SEPARADOR);
        //primer apellido la contrayente
        linea.append(rcm.getPrimerApellidoDeLaContrayente()!= null ? rcm.getPrimerApellidoDeLaContrayente().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo apellido la contrayente
        linea.append(rcm.getSegundoApellidoDeLaContrayente() != null ? rcm.getSegundoApellidoDeLaContrayente().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //primer nombre la contrayente
        linea.append(rcm.getPrimerNombreDeLaContrayente() != null ? rcm.getPrimerNombreDeLaContrayente().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo nombre la contrayente
        linea.append(rcm.getSegundoNombreDeLaContrayente() != null ? rcm.getSegundoNombreDeLaContrayente().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //clase doc la contrayente
        linea.append(rcm.getClaseDocDeLaContrayente() != null ? rcm.getClaseDocDeLaContrayente().getClaseDoc() : "").append(SEPARADOR);
        //num doc la contrayente
        linea.append(rcm.getNumDocDeLaContrayente() != null ? rcm.getNumDocDeLaContrayente().toUpperCase() : "").append(SEPARADOR);
        //tipo declarante
        linea.append(rcm.getTipoDeclarante() != null ? rcm.getTipoDeclarante() : "").append(SEPARADOR);
        //tipo declarante jurídico
        if (rcm.getTipoDeclaranteJuridico() != null && rcm.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() != null) {
            linea.append(
                    rcm.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico()
                            .substring(
                                    rcm.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico().length() - 2
                            )
            );
        }
        linea.append(SEPARADOR);
        //clase doc declarante
        linea.append(rcm.getClaseDocDeclarante() != null ? rcm.getClaseDocDeclarante().getClaseDoc() : "").append(SEPARADOR);
        //num doc declarante
        linea.append(rcm.getNumDocDeclarante() != null ? rcm.getNumDocDeclarante().toUpperCase() : "").append(SEPARADOR);
        //primer apellido declarante
        linea.append(rcm.getPrimerApellidoDenunciante() != null ? rcm.getPrimerApellidoDenunciante().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo apellido declarante
        linea.append(rcm.getSegundoApellidoDenunciante() != null ? rcm.getSegundoApellidoDenunciante().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //primer nombre declarante
        linea.append(rcm.getPrimerNombreDenunciante() != null ? rcm.getPrimerNombreDenunciante().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo nombre declarante
        linea.append(rcm.getSegundoNombreDenunciante() != null ? rcm.getSegundoNombreDenunciante().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //clase matrimonio
        linea.append(rcm.getClaseMatrimonio() != null ? rcm.getClaseMatrimonio().getCodClaseMatrimonio() : "").append(SEPARADOR);
        //funcionario autoriza
        linea.append(rcm.getFuncionarioQueAutoriza() != null ? rcm.getFuncionarioQueAutoriza().toUpperCase() : "").append(SEPARADOR);
        //lugar otorgamiento escritura capitulaciones
        linea.append(rcm.getEntidadCapitulaciones() != null 
                ? rcm.getEntidadCapitulaciones().getDescripcion().toUpperCase()
                : rcm.getEntidadCapitulacionesDescripcion() != null 
                        ? rcm.getEntidadCapitulacionesDescripcion().toUpperCase() 
                        : ""
        ).append(SEPARADOR);
        //num de notaria de la escritura de capitulaciones
        linea.append(rcm.getNumNotaria() != null ? rcm.getNumNotaria() : "").append(SEPARADOR);
        //num de la escritura de capitulaciones
        linea.append(rcm.getNumEscritura() != null ? rcm.getNumEscritura().toUpperCase() : "").append(SEPARADOR);
        //fecha de escritura
        if (rcm.getFechaOtorgamientoEscritura() != null) {
            linea.append(DateOperations.getFechaFormateada(rcm.getFechaOtorgamientoEscritura(), "yyyyMMdd"));
        } else if (rcm.getFechaOtorgamientoEscrituraINV() != null && !rcm.getFechaOtorgamientoEscrituraINV().isEmpty()) {
            linea.append(rcm.getFechaOtorgamientoEscrituraINV().substring(6, 10))
                    .append(rcm.getFechaOtorgamientoEscrituraINV().substring(3, 5))
                    .append(rcm.getFechaOtorgamientoEscrituraINV().substring(0, 2));
        }
        linea.append(SEPARADOR);
        //tipo doc antecedente
        if (rcm.getTipoDocAntecedente() != null) {
            linea.append(rcm.getTipoDocAntecedente().getCodTipoDocAntecedente());
        }
        linea.append(SEPARADOR);
        //num doc antecedente
        linea.append(rcm.getNumeDocAntecedente() != null ? rcm.getNumeDocAntecedente().toUpperCase() : "").append(SEPARADOR);
        //datos hijos legitimos 1
        linea.append(rcm.getDatosHijosLegitimados1() != null ? rcm.getDatosHijosLegitimados1().toUpperCase() : "").append(SEPARADOR);
        //datos hijos legitimos 2
        linea.append(rcm.getDatosHijosLegitimados2() != null ? rcm.getDatosHijosLegitimados2().toUpperCase() : "").append(SEPARADOR);
        //datos hijos legitimos 3
        linea.append(rcm.getDatosHijosLegitimados3() != null ? rcm.getDatosHijosLegitimados3().toUpperCase() : "").append(SEPARADOR);
        //datos hijos legitimos 4
        linea.append(rcm.getDatosHijosLegitimados4() != null ? rcm.getDatosHijosLegitimados4().toUpperCase() : "").append(SEPARADOR);
        //datos hijos legitimos 5
        linea.append(rcm.getDatosHijosLegitimados5() != null ? rcm.getDatosHijosLegitimados5().toUpperCase() : "").append(SEPARADOR);
        //datos hijos legitimos 6
        linea.append(rcm.getDatosHijosLegitimados6() != null ? rcm.getDatosHijosLegitimados6().toUpperCase() : "").append(SEPARADOR);
        //datos hijos legitimos 7
        linea.append(rcm.getDatosHijosLegitimados7() != null ? rcm.getDatosHijosLegitimados7().toUpperCase() : "").append(SEPARADOR);
        //datos hijos legitimos 8
        linea.append(rcm.getDatosHijosLegitimados8() != null ? rcm.getDatosHijosLegitimados8().toUpperCase() : "").append(SEPARADOR);
        //notas
        linea.append(
            rcm.getNotasIRG() != null ? rcm.getNotasIRG().toUpperCase() : ""
        ).append(SEPARADOR);
        //hijos legitimos adicionales
        linea.append(rcm.getHijosAdicionales() != null ? rcm.getHijosAdicionales().toUpperCase() : "").append(SEPARADOR);
        //serial y fecha inscripcion rcn anterior
        if (!inscripcion && rcm.getNotas() != null) {
            List<Notas> notas = NotaParser.stringToNotas(rcm.getNotas());
            
            for (Notas nota: notas) {
                String [] str = NotaParser.datosRCReemplazado(nota);
                
                if (str != null) {
                    linea.append(str[0]).append(SEPARADOR);
                    linea.append(str[1]).append(SEPARADOR);
                    break;
                }
            }
        } else {
            linea.append(SEPARADOR).append(SEPARADOR);
        }
        //descripción complementaria doc antecedente
        linea.append(SEPARADOR);
        //observaciones
        linea.append(obtenerObservacionesRCM(rcm.getIdRCM())).append(SEPARADOR);
        //dirección declarante
        linea.append(SEPARADOR);
        //teléfono declarante
        linea.append(SEPARADOR);
        //serial antiguo sistema contrayente
        linea.append(SEPARADOR);
        //fecha inscripción antiguo sistema de la contrayente
        linea.append(SEPARADOR);
        //serial antiguo sistema contrayente
        linea.append(SEPARADOR);
        //fecha inscripción antiguo sistema de la contrayente
        linea.append(SEPARADOR);
        //fecha de nacimiento contrayente
        if (rcm.getFechaNacElContrayente() != null) {
            linea.append(DateOperations.getFechaFormateada(rcm.getFechaNacElContrayente(), "yyyyMMdd"));
        } else if (rcm.getFechaNacElContrayenteINV() != null && !rcm.getFechaNacElContrayenteINV().isEmpty()) {
            linea.append(rcm.getFechaNacElContrayenteINV().substring(6, 10))
                    .append(rcm.getFechaNacElContrayenteINV().substring(3, 5))
                    .append(rcm.getFechaNacElContrayenteINV().substring(0, 2));
        }
        linea.append(SEPARADOR);
        //fecha de nacimiento de la contrayente
        if (rcm.getFechaNacLaContrayente() != null) {
            linea.append(DateOperations.getFechaFormateada(rcm.getFechaNacLaContrayente(), "yyyyMMdd"));
        } else if (rcm.getFechaNacLaContrayenteINV() != null && !rcm.getFechaNacLaContrayenteINV().isEmpty()) {
            linea.append(rcm.getFechaNacLaContrayenteINV().substring(6, 10))
                    .append(rcm.getFechaNacLaContrayenteINV().substring(3, 5))
                    .append(rcm.getFechaNacLaContrayenteINV().substring(0, 2));
        }
        linea.append(SEPARADOR);
        //num serial complementario
        linea.append(SEPARADOR);
        //cod usuario
        linea.append(SEPARADOR);
        //???
        if (!inscripcion) {
            linea.append(SEPARADOR);
        }
        
        return linea.toString();
    }
    
    /**
     * Genera la línea del archivo IRG para un RCD dado.
     * @param rcd datos del RCD a ingresar al archivo.
     * @param inscripcion indica si es inscripción ({@code true}) o reemplazo ({@code false}).
     * @return linea a agregar en el archivo IRG.
     */
    private String generarLineaRCD(Rcd rcd, boolean inscripcion) {
        StringBuilder linea = new StringBuilder();
        //serial
        linea.append(rcd.getSerial() != null ? Utilidades.lpad(rcd.getSerial(), 10, "0") : "").append(SEPARADOR);
        //fecha inscripción
        if (rcd.getFechaInscripcion() != null) {
            linea.append(DateOperations.getFechaFormateada(rcd.getFechaInscripcion(), "yyyyMMdd"));
        } else if (rcd.getFechaInscripcionINV() != null && !rcd.getFechaInscripcionINV().isEmpty()) {
            linea.append(rcd.getFechaInscripcionINV().substring(6, 10))
                    .append(rcd.getFechaInscripcionINV().substring(3, 5))
                    .append(rcd.getFechaInscripcionINV().substring(0, 2));
        }
        linea.append(SEPARADOR);
        //oficina
        linea.append(rcd.getCodOficinaRCD() != null ? rcd.getCodOficinaRCD().getCodOficina() : "").append(SEPARADOR);
        //id tipo doc
        linea.append(rcd.getClaseDocIdentidadFallecido() != null ? rcd.getClaseDocIdentidadFallecido().getClaseDoc() : "").append(SEPARADOR);
        //nuip
        linea.append(rcd.getNumDocIdentidadFallecido() != null ? rcd.getNumDocIdentidadFallecido().toUpperCase() : "").append(SEPARADOR);
        //primer apellido fallecido
        linea.append(rcd.getApellido1Fallecido() != null ? rcd.getApellido1Fallecido().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo apellido fallecido
        linea.append(rcd.getApellido2Fallecido() != null ? rcd.getApellido2Fallecido().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //primer nombre fallecido
        linea.append(rcd.getNombre1Fallecido() != null ? rcd.getNombre1Fallecido().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo nombre fallecido
        linea.append(rcd.getNombre2Fallecido() != null ? rcd.getNombre2Fallecido().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //sexo
        linea.append(rcd.getSexo() != null ? rcd.getSexo().getCodSexo() : "").append(SEPARADOR);
        //fecha nacimiento del fallecido
        linea.append(SEPARADOR);
        //código país nacimiento del fallecido
        linea.append(SEPARADOR);
        //código departamento nacimiento del fallecido
        linea.append(SEPARADOR);
        //código municipio nacimiento colombia del fallecido
        linea.append(SEPARADOR);
        //código corregimiento nacimiento del fallecido
        linea.append(SEPARADOR);
        //código municipio nacimiento extranjero del fallecido
        linea.append(SEPARADOR);
        //código país defunción
        linea.append(rcd.getPaisDefuncion() != null ? rcd.getPaisDefuncion().getCodPais() : "").append(SEPARADOR);
        //código departamento defunción
        linea.append(rcd.getDeptoDefuncion() != null && rcd.getDeptoDefuncion().getCodDepto() > 0 ? rcd.getDeptoDefuncion().getCodDepto() : "").append(SEPARADOR);
        //código municipio defunción colombia
        linea.append(rcd.getPaisDefuncion() != null && rcd.getMpioDefuncion() != null && rcd.getPaisDefuncion().getCodPais() == CODIGO_PAIS_COLOMBIA_PMT 
                ? rcd.getMpioDefuncion().getMpio() : "").append(SEPARADOR);
        //código corregimiento defunción
        linea.append(rcd.getCorregDefuncion() != null ? rcd.getCorregDefuncion().getCodCorreg() : "").append(SEPARADOR);
        //código municipio defunción extranjero
        linea.append(rcd.getPaisDefuncion() != null && rcd.getMpioDefuncion() != null && rcd.getPaisDefuncion().getCodPais() != CODIGO_PAIS_COLOMBIA_PMT 
                ? rcd.getMpioDefuncion().getCodMpio() : "").append(SEPARADOR);
        //estado marital fallecido
        linea.append(SEPARADOR);
        //fecha defunción
        if (rcd.getFechaDefuncion() != null) {
            linea.append(DateOperations.getFechaFormateada(rcd.getFechaDefuncion(), "yyyyMMdd"));
        } else if (rcd.getFechaDefuncionINV() != null && !rcd.getFechaDefuncionINV().isEmpty()) {
            linea.append(rcd.getFechaDefuncionINV().substring(6, 10))
                    .append(rcd.getFechaDefuncionINV().substring(3, 5))
                    .append(rcd.getFechaDefuncionINV().substring(0, 2));
        }
        linea.append(SEPARADOR);
        //hora defunción
        linea.append(DateOperations.getFechaFormateada(rcd.getHoraDefuncion(), DateOperations.TIME_FORMAT_HH_MM)).append(SEPARADOR);
        //fecha sentencia
        if (rcd.getFechaSentencia() != null) {
            linea.append(DateOperations.getFechaFormateada(rcd.getFechaSentencia(), "yyyyMMdd"));
        } else if (rcd.getFechaSentenciaINV() != null && !rcd.getFechaSentenciaINV().isEmpty()) {
            linea.append(rcd.getFechaDefuncionINV().substring(6, 10))
                    .append(rcd.getFechaDefuncionINV().substring(3, 5))
                    .append(rcd.getFechaDefuncionINV().substring(0, 2));
        }
        linea.append(SEPARADOR);
        //cargo funcionario de la declaración
        linea.append(rcd.getCargoFuncionario() != null ? rcd.getCargoFuncionario().toUpperCase() : "").append(SEPARADOR);
        //nombre funcionario de la declaración
        linea.append(rcd.getNombresFuncionario() != null ? rcd.getNombresFuncionario().toUpperCase() : "").append(SEPARADOR);
        //tipo declarante
        linea.append(rcd.getTipoDeclarante() != null ? rcd.getTipoDeclarante() : "").append(SEPARADOR);
        //tipo declarante jurídico
        if (rcd.getTipoDeclaranteJuridico() != null && rcd.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() != null) {
            linea.append(
                    rcd.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico()
                            .substring(
                                    rcd.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico().length() - 2
                            )
            );
        }
        linea.append(SEPARADOR);
        //clase doc declarante
        linea.append(rcd.getClaseDocIdentidadDenunciante() != null ? rcd.getClaseDocIdentidadDenunciante().getClaseDoc() : "").append(SEPARADOR);
        //num doc declarante
        linea.append(rcd.getNumDocIdentidadDenunciante() != null ? rcd.getNumDocIdentidadDenunciante().toUpperCase() : "").append(SEPARADOR);
        //primer apellido declarante
        linea.append(rcd.getApellido1Denunciante() != null ? rcd.getApellido1Denunciante().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo apellido declarante
        linea.append(rcd.getApellido2Denunciante() != null ? rcd.getApellido2Denunciante().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //primer nombre declarante
        linea.append(rcd.getNombre1Denunciante() != null ? rcd.getNombre1Denunciante().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo nombre declarante
        linea.append(rcd.getNombre2Denunciante() != null ? rcd.getNombre2Denunciante().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //num doc testigo 1
        linea.append(
                rcd.getNumDocIdentidadTestigo1() != null 
                        ? (inscripcion 
                                ? rcd.getNumDocIdentidadTestigo1().toUpperCase() 
                                : rcd.getNumDocIdentidadTestigo1().replaceAll(TIPO_DOCUMENTO_SIN_TESTIGO, "").toUpperCase()
                                )
                        : ""
        ).append(SEPARADOR);
        //clase doc testigo 1
        linea.append(
                rcd.getClaseDocIdentidadTestigo1() != null 
                        ? (inscripcion 
                                ? rcd.getClaseDocIdentidadTestigo1().getClaseDoc().replaceAll(TIPO_DOCUMENTO_SIN_TESTIGO, "") 
                                : rcd.getClaseDocIdentidadTestigo1().getClaseDoc()
                                )
                        : ""
        ).append(SEPARADOR);
        //primer apellido testigo 1
        linea.append(rcd.getApellido1Testigo1() != null ? rcd.getApellido1Testigo1().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo apellido testigo 1
        linea.append(rcd.getApellido2Testigo1() != null ? rcd.getApellido2Testigo1().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //primer nombre testigo 1
        linea.append(rcd.getNombre1Testigo1() != null ? rcd.getNombre1Testigo1().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo nombre testigo 1
        linea.append(rcd.getNombre2Testigo1() != null ? rcd.getNombre2Testigo1().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //num doc testigo 2
        linea.append(rcd.getNumDocIdentidadTestigo2() != null ? rcd.getNumDocIdentidadTestigo2().toUpperCase() : "").append(SEPARADOR);
        //clase doc testigo 2
        linea.append(
                rcd.getClaseDocIdentidadTestigo2() != null 
                        ? rcd.getClaseDocIdentidadTestigo2().getClaseDoc().replaceAll(TIPO_DOCUMENTO_SIN_TESTIGO, "") 
                        : ""
        ).append(SEPARADOR);
        //primer apellido testigo 2
        linea.append(rcd.getApellido1Testigo2() != null ? rcd.getApellido1Testigo2().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo apellido testigo 2
        linea.append(rcd.getApellido2Testigo2() != null ? rcd.getApellido2Testigo2().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //primer nombre testigo 2
        linea.append(rcd.getNombre1Testigo2() != null ? rcd.getNombre1Testigo2().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //segundo nombre testigo 2
        linea.append(rcd.getNombre2Testigo2() != null ? rcd.getNombre2Testigo2().toUpperCase().replaceAll("Ð", "Ñ") : "").append(SEPARADOR);
        //nombre funcionario autoriza
        linea.append(rcd.getNombresFuncionarioAutoriza() != null ? rcd.getNombresFuncionarioAutoriza().toUpperCase() : "").append(SEPARADOR);
        //tipo doc antecedente
        linea.append(rcd.getDocAntecedente() != null ? rcd.getDocAntecedente().getCodTipoDocAntecedente(): "").append(SEPARADOR);
        //num doc antecedente
        linea.append(rcd.getNumCertificadoDefuncion() != null ? rcd.getNumCertificadoDefuncion().toUpperCase() : "").append(SEPARADOR);
        //oficina expedición doc antecedente
        linea.append(SEPARADOR);
        //notas
        linea.append(rcd.getNotasIRG() != null ? rcd.getNotasIRG().toUpperCase() : "").append(SEPARADOR);
        //serial y fecha inscripcion rcn anterior
        if (!inscripcion && rcd.getNotas() != null) {
            List<Notas> notas = NotaParser.stringToNotas(rcd.getNotas());
            
            for (Notas nota: notas) {
                String [] str = NotaParser.datosRCReemplazado(nota);
                
                if (str != null) {
                    linea.append(str[0]).append(SEPARADOR);
                    linea.append(str[1]).append(SEPARADOR);
                    break;
                }
            }
        } else {
            linea.append(SEPARADOR).append(SEPARADOR);
        }
        //descripción complementaria doc antecedente
        linea.append(SEPARADOR);
        //observaciones
        linea.append(obtenerObservacionesRCD(rcd.getIdRCD())).append(SEPARADOR);
        //dirección declarante
        linea.append(SEPARADOR);
        //teléfono declarante
        linea.append(SEPARADOR);
        //dirección testigo 1
        linea.append(SEPARADOR);
        //teléfono testigo 1
        linea.append(SEPARADOR);
        //dirección testigo 2
        linea.append(SEPARADOR);
        //teléfono testigo 2
        linea.append(SEPARADOR);
        //identificación conyugue del difunto
        linea.append(SEPARADOR);
        //num serial complementario
        linea.append(SEPARADOR);
        //cod usuario
        linea.append(SEPARADOR);
        //tipo formato RCD
        
        return linea.toString();
    }
    
    /**
     * Agrupa los códigos de observacion asociados a un rcn.
     * @param idRCN identificador del RCN a consultar.
     * @return cadena con la concatenación de los códigos de observación.
     */
    private String obtenerObservacionesRCN(Integer idRCN)  {
        List<ObservacionesRCN> lista = this.daoObservacionesRCN.findQuery(
                "ObservacionesRCN.findByIdRcn", 
                new String[]{"idRCN"},
                idRCN
        );
        
        StringBuilder observaciones = new StringBuilder();
        List<Integer> codigos = new ArrayList<>();
        
        for (ObservacionesRCN o: lista) {
            if (!codigos.contains(o.getCodObservacion().getCodObservacion())) {
                observaciones.append(observaciones.length() > 0 ? "|" : "").append(o.getCodObservacion().getCodObservacion());
                codigos.add(o.getCodObservacion().getCodObservacion());
            }
        }
        
        return observaciones.toString();
    }
    
    /**
     * Agrupa los códigos de observacion asociados a un rcm.
     * @param idRCM identificador del RCM a consultar.
     * @return cadena con la concatenación de los códigos de observación.
     */
    private String obtenerObservacionesRCM(Integer idRCM)  {
        List<ObservacionesRCM> lista = this.daoObservacionesRCM.findQuery(
                "ObservacionesRCM.findByIdRcm", 
                new String[]{"idRCM"},
                idRCM
        );
        
        StringBuilder observaciones = new StringBuilder();
        List<Integer> codigos = new ArrayList<>();
        
        for (ObservacionesRCM o: lista) {
            if (!codigos.contains(o.getCodObservacion().getCodObservacion())) {
                observaciones.append(observaciones.length() > 0 ? "|" : "").append(o.getCodObservacion().getCodObservacion());
                codigos.add(o.getCodObservacion().getCodObservacion());
            }
        }
        
        return observaciones.toString();
    }
    
    /**
     * Agrupa los códigos de observacion asociados a un rcd.
     * @param idRCD identificador del RCD a consultar.
     * @return cadena con la concatenación de los códigos de observación.
     */
    private String obtenerObservacionesRCD(Integer idRCD)  {
        List<ObservacionesRCD> lista = this.daoObservacionesRCD.findQuery(
                "ObservacionesRCD.findByIdRcd", 
                new String[]{"idRCD"},
                idRCD
        );
        
        StringBuilder observaciones = new StringBuilder();
        List<Integer> codigos = new ArrayList<>();
        
        for (ObservacionesRCD o: lista) {
            if (!codigos.contains(o.getCodObservacion().getCodObservacion())) {
                observaciones.append(observaciones.length() > 0 ? "|" : "").append(o.getCodObservacion().getCodObservacion());
                codigos.add(o.getCodObservacion().getCodObservacion());
            }
        }
        
        return observaciones.toString();
    }
    
    /**
     * Copiar el archivo generado a la ruta compartida por la RNEC
     *
     * @param origen Archiivo que se desea copiar
     * @param tipoOficina tipo de oficina del archivo.
     * @param tipoRegistro tipo de registro civil del archivo.
     */
    private void copiarArchivo(File origen, String tipoOficina, String tipoRegistro) {
        JpaGenericController<Parametro> jpaParametro;
        Parametro parametro;
        String rutaDestino;
        File destino;
        
        try {
            jpaParametro = new JpaGenericController<>(Parametro.class);
            parametro = jpaParametro.find(CODIGO_RUTA_IRG_DESTINO);
            
            rutaDestino = this.getRutaArchivo(parametro.getValor(), tipoOficina, tipoRegistro);
            destino = new File(rutaDestino, origen.getName());
            
            FileUtils.copyFile(origen, destino);
        } catch (IOException | NumberFormatException e) {
            LOG.log(Level.SEVERE, "", e);
        } finally {
            jpaParametro = null;
            parametro = null;
            rutaDestino = null;
            destino = null;
        }
    }
    
    

    /**
     * Enviar por correo electrónico la notificación de ejecución del proceso IRG
     */
    public void enviarCorreo() {
        JpaGenericController<TextoCorreo> daoCorreo = new JpaGenericController<>(TextoCorreo.class);
        TextoCorreo textoCorreo = daoCorreo.find("TextoCorreo.findByCodCorreo", new String[]{"codCorreo"}, PropertyGetter.getConfigProperty("CODIGO_CORREO_ARCHIVO_IRG"));
        
        EnvioCorreo correo = new EnvioCorreo();
        //Contenido del correo.        
        String texto = textoCorreo.getTextoCorreo();
        
        try {
            texto = texto.replace("@dia", DateOperations.getFechaFormateada(new Date(), "dd"));
            texto = texto.replace("@mes", DateOperations.obtenerNombreMes(new Date()));
            texto = texto.replace("@ano", DateOperations.getFechaFormateada(new Date(), "yyyy"));
            
            correo.setText(texto);
            
            JpaGenericController<Parametro> jpaParametro = new JpaGenericController<>(Parametro.class);
            Parametro parametro = jpaParametro.find(Integer.parseInt(PropertyGetter.getConfigProperty("CORREO_IRG_PARAMETRO")));

            List<String> buzones = new LinkedList<>(Arrays.asList(parametro.getValor().split(";")));

            if (buzones != null && !buzones.isEmpty()) {
                String para = buzones.get(0);
                buzones.remove(0);
                List<String> copia = !buzones.isEmpty() ? buzones : null;
                correo.prepararCorreo(para, copia, textoCorreo.getAsuntoCorreo());

                correo.enviarCorreo();
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "", ex);
        }
    }
}
