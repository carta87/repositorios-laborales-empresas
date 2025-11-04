/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.firmacertificadodigital;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.EventosProgramados;
import co.gov.rnec.srcw.model.Ged;
import co.gov.rnec.srcw.model.RangoImagen;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

/**
 * Clase encargada de ejecutar el evento programado para generar los archivos
 * con destino a la GED
 *
 * @author Leonardo Herrera Rojas - 05-03-2018
 */
public class CtrlGenerarGed extends AbstractCtrl implements Serializable, Job {

    private static final Logger LOG = Logger.getLogger(CtrlGenerarGed.class.getName());
    /** Charset ANSI para los archivos a generar. */
    private static final String CODIFICACION_ANSI = PropertyGetter.getConfigProperty("CODIFICACION_ANSI");
    /** Código de tipo de registro civil de defunción. */
    private static final String TIPO_REGISTRO_DEFUNCION = PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION");
    /** Código de tipo de registro civil de matrimonio. */
    private static final String TIPO_REGISTRO_MATRIMONIO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO");
    /** Código de tipo de registro civil de nacimiento. */
    private static final String TIPO_REGISTRO_NACIMIENTO = PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO");
    /** Ruta de almacenamiento donde se encuentra el pdf firmado. */
    private static final String RUTA_PDF_FIRMADO =  PropertyGetter.getConfigProperty("RUTA_PDF_FIRMADO");
    /** Ruta de almacenamiento de la imagen del pdf firmado a generar. */
    private static final String RUTA_IMAGEN_PDF_FIRMADO = PropertyGetter.getConfigProperty("RUTA_IMAGEN_PDF_FIRMADO");
    /** Estado disponible de rango . */
    private static final String ASIGNAR_ESTADO_DISPONIBLE = PropertyGetter.getConfigProperty("ASIGNAR_ESTADO_DISPONIBLE");
    /** Estado en uso de rango . */
    private static final String ASIGNAR_ESTADO_EN_USO = PropertyGetter.getConfigProperty("ASIGNAR_ESTADO_EN_USO");
    /** Estado cerrado de rango . */
    private static final String ASIGNAR_ESTADO_CERRADO = PropertyGetter.getConfigProperty("ASIGNAR_ESTADO_CERRADO");
    
    /** Origen del archivo GED. */
    private static final String ARCHIVO_GED_ORIGEN = PropertyGetter.getConfigProperty("ARCHIVO_GED_ORIGEN");
    /** Caja de proceso del archivo GED. */
    private static final String ARCHIVO_GED_CAJA_PROCESO = PropertyGetter.getConfigProperty("ARCHIVO_GED_CAJA_PROCESO");
    /** Caja de almacenamiento del archivo GED. */
    private static final String ARCHIVO_GED_CAJA_ALMACENAMIENTO = PropertyGetter.getConfigProperty("ARCHIVO_GED_CAJA_ALMACENAMIENTO");
    /** Medio de entrada del archivo GED. */
    private static final String ARCHIVO_GED_MEDIO_ENTRADA = PropertyGetter.getConfigProperty("ARCHIVO_GED_MEDIO_ENTRADA");
    /** Código de caja RNEC del archivo GED. */
    private static final String ARCHIVO_GED_CAJA_RNEC = PropertyGetter.getConfigProperty("ARCHIVO_GED_CAJA_RNEC");
    /** Separador de las columnas en el archivo GED. */
    private static final String ARCHIVO_GED_SEPARADOR_COLUMNA = PropertyGetter.getConfigProperty("ARCHIVO_GED_SEPARADOR_COLUMNA");

    /**
     * genera las imágenes y los archivos de texto con destino a la GED
     *
     * @param jec
     * @throws JobExecutionException
     *
     * Leonardo Herrera Rojas - 08-03-2018
     */
    @Override
    public void execute(JobExecutionContext jec) throws JobExecutionException {
        LOG.info("Iniciar proceso GED");
        
        JpaGenericController<EventosProgramados> jpaEvento;
        EventosProgramados evento;
        String codEvento;
        
        try {
            //Buscar los registros civiles digitales sin imagen 
            LOG.info("Proceso GED - RCD");
            procesarRCD();
            LOG.info("Proceso GED - RCM");
            procesarRCM();
            LOG.info("Proceso GED - RCN");
            procesarRCN();
            
            codEvento = PropertyGetter.getConfigProperty("evento.ejecutar.ged");
            
            jpaEvento = new JpaGenericController<>(EventosProgramados.class);
            evento = jpaEvento.find("EventosProgramados.findByCodigo",
                    new String[]{"codigo"}, codEvento);
            
            evento.setUltimaEjecucion(new Date());
            jpaEvento.edit(evento);
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
        } finally {
            jpaEvento = null;
            evento = null;
            codEvento = null;
        }
        
        LOG.info("finalizar proceso GED");
    }
    
    /**
     * Genera las imagenes y el archivo de control de los registros civiles de defunción a reportar a la GED.
     */
    private void procesarRCD() {
        JpaGenericController<Rcd> jpaRcd = new JpaGenericController<>(Rcd.class);
        JpaGenericController<RangoImagen> jpaRangoImagen;
        
        List<Rcd> listaRcd;
        Rcd rcd;
        
        File pdfFirmado;
        File folder;
        
        Integer paquete;
        BigInteger numImagen;
        
        String rutaPdf;
        String rutaPaquete;
        
        try {
            listaRcd = jpaRcd.findQuery("Rcd.findPendienteGed", null);
            
            if (listaRcd != null) {
                if (listaRcd.size() > 0) {
                    for (Iterator<Rcd> iterator = listaRcd.iterator(); iterator.hasNext();) {
                        rcd = iterator.next();
                        rutaPdf = RUTA_PDF_FIRMADO
                                + "/" + rcd.getCodOficinaRCD().getCodOficina()
                                + "/" + TIPO_REGISTRO_DEFUNCION + "/"
                                + rcd.getSerial() + "_" + DateOperations.getFechaFormateada(rcd.getFechaInscripcion(), "yyyyMMdd") + ".pdf";

                        pdfFirmado = new File(rutaPdf);
                        if (!pdfFirmado.exists()) {
                            iterator.remove();
                        }
                        
                        rcd = null;
                        pdfFirmado = null;
                        rutaPdf = null; 
                    }
                }
                
                if (listaRcd.size() > 0) {
                    jpaRangoImagen = new JpaGenericController<>(RangoImagen.class);
                    
                    // calcular el siguuiente paquete
                    paquete = siguientePaquete();

                    //crear la carpeta del paquete
                    rutaPaquete = RUTA_IMAGEN_PDF_FIRMADO + "/" + paquete;
                    folder = new File(rutaPaquete);
                    if (folder.exists() == false) {
                        folder.mkdir();
                    }

                    Integer i = 0;
                    int procesado = 0;
                    RangoImagen rangoImagen;
                    String nombreTif;
                    String linea;
                    
                    try (BufferedWriter escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(new File(rutaPaquete + "/" + listaRcd.size() + ".txt"), true), CODIFICACION_ANSI))) {
                        for (Rcd r : listaRcd) {
                            i++;
                            rutaPdf = RUTA_PDF_FIRMADO
                                    + "/" + r.getCodOficinaRCD().getCodOficina()
                                    + "/" + TIPO_REGISTRO_DEFUNCION + "/"
                                    + r.getSerial() + "_" + DateOperations.getFechaFormateada(r.getFechaInscripcion(), "yyyyMMdd") + ".pdf";

                            pdfFirmado = new File(rutaPdf);
                            
                            if (pdfFirmado.exists()) {
                                //validar rango para identificación de imagenes
                                rangoImagen = jpaRangoImagen.find("RangoImagen.findByInEstadoRango", new String[]{"estadoRango"},
                                        Arrays.asList(ASIGNAR_ESTADO_DISPONIBLE, ASIGNAR_ESTADO_EN_USO));

                                numImagen = rangoImagen.getConsecutivo();
                                numImagen = numImagen.abs().add(BigInteger.ONE);
                                rangoImagen.setConsecutivo(numImagen);
                                rangoImagen.setFechaHoraGrabacion(new Date());
                                if (rangoImagen.getConsecutivo().compareTo(rangoImagen.getValorFinal()) >= 0) {
                                    rangoImagen.setEstadoRango(ASIGNAR_ESTADO_CERRADO);
                                }
                                jpaRangoImagen.edit(rangoImagen);

                                nombreTif = ajustarLongitud(r.getSerial(), 10, "0", Boolean.TRUE) + ".tif";
                                generarImagen(rutaPdf, rutaPaquete + "/" + nombreTif);
                                
                                linea = numImagen + ARCHIVO_GED_SEPARADOR_COLUMNA; //Identificador
                                linea += ajustarLongitud(r.getSerial(), 10, "0", Boolean.TRUE)  + ARCHIVO_GED_SEPARADOR_COLUMNA; //serial
                                linea += DateOperations.getFechaFormateada(r.getFechaInscripcion(), "dd/MM/yyyy") + ARCHIVO_GED_SEPARADOR_COLUMNA; //fecha inscripcion
                                linea += r.getCodOficinaRCD().getCodOficina() + ARCHIVO_GED_SEPARADOR_COLUMNA; // oficina
                                linea += TIPO_REGISTRO_DEFUNCION + ARCHIVO_GED_SEPARADOR_COLUMNA; // tipo registro
                                linea += DateOperations.getFechaFormateada(r.getFechaHoraFirmaDigital(), "dd/MM/yyyy") + ARCHIVO_GED_SEPARADOR_COLUMNA; //Fecha Digitalización
                                linea += ARCHIVO_GED_ORIGEN + ARCHIVO_GED_SEPARADOR_COLUMNA; // Sitio Origen
                                linea += ARCHIVO_GED_CAJA_PROCESO + ARCHIVO_GED_SEPARADOR_COLUMNA; // Caja proceso
                                linea += ARCHIVO_GED_CAJA_ALMACENAMIENTO + ARCHIVO_GED_SEPARADOR_COLUMNA; // Caja Almacenamiento
                                linea += paquete + ARCHIVO_GED_SEPARADOR_COLUMNA; // Paquete
                                linea += i + ARCHIVO_GED_SEPARADOR_COLUMNA; // Posición del paquete
                                linea += ARCHIVO_GED_MEDIO_ENTRADA + ARCHIVO_GED_SEPARADOR_COLUMNA; // Medio Entrada
                                linea += ARCHIVO_GED_CAJA_RNEC + ARCHIVO_GED_SEPARADOR_COLUMNA; // Código caja RNEC
                                linea += nombreTif; //Nombre imagen
                                
                                escritura.write(linea);
                                escritura.write("\r\n");
                                
                                r.setImagenRegistroDigital(nombreTif);
                                r.setCarpetaImagenDigital(paquete.toString());
                                jpaRcd.edit(r);
                                
                                procesado++;
                            }
                            
                            pdfFirmado = null;
                            numImagen = null;
                            rutaPdf = null;
                            nombreTif = null;
                            linea = null;
                        }
                    } catch (FileNotFoundException | UnsupportedEncodingException ex) {
                        LOG.log(Level.SEVERE, null, ex);
                    } catch (IOException ex) {
                        LOG.log(Level.SEVERE, null, ex);
                    } catch (Exception ex) {
                        LOG.log(Level.SEVERE, null, ex);
                    } finally {
                        rangoImagen = null;
                        rutaPdf = null;
                        nombreTif = null;
                        linea = null;
                        i = null;
                    }
                    
                    if (procesado > 0) {
                        //actualizar la informacion en la tabla ged
                        Ged ged = new Ged();
                        ged.setIdPaquete(paquete);
                        ged.setRegistros(procesado);
                        ged.setFehaCrea(new Date());
                        ged.setTipoRcx(TIPO_REGISTRO_DEFUNCION);
                        JpaGenericController<Ged> jpaGed = new JpaGenericController<>(Ged.class);
                        
                        try {
                            jpaGed.create(ged);
                        } catch (Exception ex) {
                            LOG.log(Level.SEVERE, null, ex);
                        } finally {
                            ged = null;
                            jpaGed = null;
                        }
                    }
                }
            }
        } finally {
            jpaRcd = null;
            jpaRangoImagen = null;
            listaRcd = null;
            rcd = null;
            pdfFirmado = null;
            folder = null;
            paquete = null;
            numImagen = null;
            rutaPaquete = null;
        }
    }
    
    /**
     * Genera las imagenes y el archivo de control de los registros civiles de matrimonio a reportar a la GED.
     */
    private void procesarRCM() {
        JpaGenericController<Rcm> jpaRcm = new JpaGenericController<>(Rcm.class);
        JpaGenericController<RangoImagen> jpaRangoImagen;
        
        List<Rcm> listaRcm;
        Rcm rcm;
        
        File pdfFirmado;
        File folder;
        
        Integer paquete;
        BigInteger numImagen;
        
        String rutaPdf;
        String rutaPaquete;
        
        try {
            listaRcm = jpaRcm.findQuery("Rcm.findPendienteGed", null);

            if (listaRcm != null) {
                if (listaRcm.size() > 0) {
                    for (Iterator<Rcm> iterator = listaRcm.iterator(); iterator.hasNext();) {
                        rcm = iterator.next();
                        rutaPdf = RUTA_PDF_FIRMADO
                                + "/" + rcm.getCodOficinaRCM().getCodOficina()
                                + "/" + TIPO_REGISTRO_MATRIMONIO + "/"
                                + rcm.getSerial() + "_" + DateOperations.getFechaFormateada(rcm.getFechaInscripcion(), "yyyyMMdd") + ".pdf";

                        pdfFirmado = new File(rutaPdf);
                        if (!pdfFirmado.exists()) {
                            iterator.remove();
                        }
                        
                        rcm = null;
                        rutaPdf = null;
                        pdfFirmado = null;
                    }
                }
                
                if (listaRcm.size() > 0) {
                    jpaRangoImagen = new JpaGenericController<>(RangoImagen.class);
                    
                    // calcular el siguuiente paquete
                    paquete = siguientePaquete();
                    
                    //crear la carpeta del paquete
                    rutaPaquete = RUTA_IMAGEN_PDF_FIRMADO + "/" + paquete;
                    folder = new File(rutaPaquete);
                    if (folder.exists() == false) {
                        folder.mkdir();
                    }
                    
                    Integer i = 0;
                    int procesado = 0;
                    RangoImagen rangoImagen;
                    String nombreTif;
                    String linea;
                    
                    try (BufferedWriter escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(new File(rutaPaquete + "/" + listaRcm.size() + ".txt"), true), CODIFICACION_ANSI))) {
                        for (Rcm r : listaRcm) {
                            i++;
                            rutaPdf = RUTA_PDF_FIRMADO
                                    + "/" + r.getCodOficinaRCM().getCodOficina()
                                    + "/" + TIPO_REGISTRO_MATRIMONIO + "/"
                                    + r.getSerial() + "_" + DateOperations.getFechaFormateada(r.getFechaInscripcion(), "yyyyMMdd") + ".pdf";
                            
                            pdfFirmado = new File(rutaPdf);
                            if (pdfFirmado.exists()) {
                                //validar rango para identificación de imagenes
                                rangoImagen = jpaRangoImagen.find("RangoImagen.findByInEstadoRango", new String[]{"estadoRango"},
                                        Arrays.asList(ASIGNAR_ESTADO_DISPONIBLE, ASIGNAR_ESTADO_EN_USO));
                                
                                numImagen = rangoImagen.getConsecutivo();
                                numImagen = numImagen.abs().add(BigInteger.ONE);
                                rangoImagen.setConsecutivo(numImagen);
                                rangoImagen.setFechaHoraGrabacion(new Date());
                                if (rangoImagen.getConsecutivo().compareTo(rangoImagen.getValorFinal()) >= 0) {
                                    rangoImagen.setEstadoRango(ASIGNAR_ESTADO_CERRADO);
                                }
                                jpaRangoImagen.edit(rangoImagen);
                                
                                nombreTif = ajustarLongitud(r.getSerial(), 10, "0", Boolean.TRUE) + ".tif";
                                generarImagen(rutaPdf, rutaPaquete + "/" + nombreTif);
                                
                                linea = numImagen + ARCHIVO_GED_SEPARADOR_COLUMNA; //Identificador
                                linea += ajustarLongitud(r.getSerial(), 10, "0", Boolean.TRUE)  + ARCHIVO_GED_SEPARADOR_COLUMNA; //serial
                                linea += DateOperations.getFechaFormateada(r.getFechaInscripcion(), "dd/MM/yyyy") + ARCHIVO_GED_SEPARADOR_COLUMNA; //fecha inscripcion
                                linea += r.getCodOficinaRCM().getCodOficina() + ARCHIVO_GED_SEPARADOR_COLUMNA; // oficina
                                linea += TIPO_REGISTRO_MATRIMONIO + ARCHIVO_GED_SEPARADOR_COLUMNA; // tipo registro
                                linea += DateOperations.getFechaFormateada(r.getFechaHoraFirmaDigital(), "dd/MM/yyyy") + ARCHIVO_GED_SEPARADOR_COLUMNA; //Fecha Digitalización
                                linea += ARCHIVO_GED_ORIGEN + ARCHIVO_GED_SEPARADOR_COLUMNA; // Sitio Origen
                                linea += ARCHIVO_GED_CAJA_PROCESO + ARCHIVO_GED_SEPARADOR_COLUMNA; // Caja proceso
                                linea += ARCHIVO_GED_CAJA_ALMACENAMIENTO + ARCHIVO_GED_SEPARADOR_COLUMNA; // Caja Almacenamiento
                                linea += paquete + ARCHIVO_GED_SEPARADOR_COLUMNA; // Paquete
                                linea += i + ARCHIVO_GED_SEPARADOR_COLUMNA; // Posición del paquete
                                linea += ARCHIVO_GED_MEDIO_ENTRADA + ARCHIVO_GED_SEPARADOR_COLUMNA; // Medio Entrada
                                linea +=ARCHIVO_GED_CAJA_RNEC + ARCHIVO_GED_SEPARADOR_COLUMNA; // Código caja RNEC
                                linea += nombreTif ; //Nombre imagen
                                escritura.write(linea);
                                escritura.write("\r\n");
                                
                                r.setImagenRegistroDigital(nombreTif);
                                r.setCarpetaImagenDigital(paquete.toString());
                                jpaRcm.edit(r);
                                
                                procesado++;
                            }
                            
                            pdfFirmado = null;
                            numImagen = null;
                            rutaPdf = null;
                            nombreTif = null;
                            linea = null;
                        }
                    } catch (FileNotFoundException | UnsupportedEncodingException ex) {
                        LOG.log(Level.SEVERE, null, ex);
                    } catch (IOException ex) {
                        LOG.log(Level.SEVERE, null, ex);
                    } catch (Exception ex) {
                        LOG.log(Level.SEVERE, null, ex);
                    } finally {
                        rangoImagen = null;
                        rutaPdf = null;
                        nombreTif = null;
                        linea = null;
                        i = null;
                    }

                    if (procesado > 0) {
                        //actualizar la informacion en la tabla ged
                        Ged ged = new Ged();
                        ged.setIdPaquete(paquete);
                        ged.setRegistros(procesado);
                        ged.setFehaCrea(new Date());
                        ged.setTipoRcx(TIPO_REGISTRO_MATRIMONIO);
                        JpaGenericController<Ged> jpaGed = new JpaGenericController<>(Ged.class);
                        try {
                            jpaGed.create(ged);
                        } catch (Exception ex) {
                            LOG.log(Level.SEVERE, null, ex);
                        } finally {
                            ged = null;
                            jpaGed = null;
                        }
                    }
                }
            }
        } finally {
            jpaRcm = null;
            jpaRangoImagen = null;
            listaRcm = null;
            rcm = null;
            pdfFirmado = null;
            folder = null;
            paquete = null;
            numImagen = null;
            rutaPaquete = null;
        }
    }
    
    /**
     * Genera las imagenes y el archivo de control de los registros civiles de nacimiento a reportar a la GED.
     */
    private void procesarRCN() {
        JpaGenericController<Rcn> jpaRcn = new JpaGenericController<>(Rcn.class);
        JpaGenericController<RangoImagen> jpaRangoImagen;
        
        List<Rcn> listaRcn;
        Rcn rcn;
        
        File pdfFirmado;
        File folder;
        
        Integer paquete;
        BigInteger numImagen;
        
        String rutaPdf;
        String rutaPaquete;
        
        try {
            
            listaRcn = jpaRcn.findQuery("Rcn.findPendienteGed", null);

            if (listaRcn != null) {
                if (listaRcn.size() > 0) {
                    for (Iterator<Rcn> iterator = listaRcn.iterator(); iterator.hasNext();) {
                        rcn = iterator.next();
                        rutaPdf = RUTA_PDF_FIRMADO
                                + "/" + rcn.getCodOficina().getCodOficina()
                                + "/" + TIPO_REGISTRO_NACIMIENTO + "/"
                                + rcn.getSerial() + "_" + DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "yyyyMMdd") + ".pdf";

                        pdfFirmado = new File(rutaPdf);
                        if (!pdfFirmado.exists()) {
                            iterator.remove();
                        }
                        
                        rcn = null;
                        rutaPdf = null;
                        pdfFirmado = null;
                    }
                }
                if (listaRcn.size() > 0) {
                    jpaRangoImagen = new JpaGenericController<>(RangoImagen.class);
                    
                    // calcular el siguuiente paquete
                    paquete = siguientePaquete();

                    //crear la carpeta del paquete
                    rutaPaquete = RUTA_IMAGEN_PDF_FIRMADO + "/" + paquete;
                    folder = new File(rutaPaquete);
                    if (folder.exists() == false) {
                        folder.mkdir();
                    }
                    
                    Integer i = 0;
                    int procesado = 0;
                    RangoImagen rangoImagen;
                    String nombreTif;
                    String linea;
                    
                    try (BufferedWriter escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(new File(rutaPaquete + "/" + listaRcn.size() + ".txt"), true), CODIFICACION_ANSI))) {
                        for (Rcn r : listaRcn) {
                            i++;
                            rutaPdf = RUTA_PDF_FIRMADO
                                    + "/" + r.getCodOficina().getCodOficina()
                                    + "/" + TIPO_REGISTRO_NACIMIENTO + "/"
                                    + r.getSerial() + "_" + DateOperations.getFechaFormateada(r.getFechaInscripcion(), "yyyyMMdd") + ".pdf";
                            
                            pdfFirmado = new File(rutaPdf);
                            if (pdfFirmado.exists()) {
                                //validar rango para identificación de imagenes
                                rangoImagen = jpaRangoImagen.find("RangoImagen.findByInEstadoRango", new String[]{"estadoRango"},
                                        Arrays.asList(ASIGNAR_ESTADO_DISPONIBLE, ASIGNAR_ESTADO_EN_USO));
                                
                                numImagen = rangoImagen.getConsecutivo();
                                numImagen = numImagen.abs().add(BigInteger.ONE);
                                rangoImagen.setConsecutivo(numImagen);
                                rangoImagen.setFechaHoraGrabacion(new Date());
                                if (rangoImagen.getConsecutivo().compareTo(rangoImagen.getValorFinal()) >= 0) {
                                    rangoImagen.setEstadoRango(ASIGNAR_ESTADO_CERRADO);
                                }
                                jpaRangoImagen.edit(rangoImagen);
                                
                                nombreTif = ajustarLongitud(r.getSerial(), 10, "0", Boolean.TRUE) + ".tif";
                                generarImagen(rutaPdf, rutaPaquete + "/" + nombreTif);
                                
                                linea = numImagen + ARCHIVO_GED_SEPARADOR_COLUMNA; //Identificador
                                linea += ajustarLongitud(r.getSerial(), 10, "0", Boolean.TRUE)  + ARCHIVO_GED_SEPARADOR_COLUMNA; //serial
                                linea += DateOperations.getFechaFormateada(r.getFechaInscripcion(), "dd/MM/yyyy") + ARCHIVO_GED_SEPARADOR_COLUMNA; //fecha inscripcion
                                linea += r.getCodOficina().getCodOficina() + ARCHIVO_GED_SEPARADOR_COLUMNA; // oficina
                                linea += TIPO_REGISTRO_NACIMIENTO + ARCHIVO_GED_SEPARADOR_COLUMNA; // tipo registro
                                linea += DateOperations.getFechaFormateada(r.getFechaHoraFirmaDigital(), "dd/MM/yyyy") + ARCHIVO_GED_SEPARADOR_COLUMNA; //Fecha Digitalización
                                linea += ARCHIVO_GED_ORIGEN + ARCHIVO_GED_SEPARADOR_COLUMNA; // Sitio Origen
                                linea += ARCHIVO_GED_CAJA_PROCESO + ARCHIVO_GED_SEPARADOR_COLUMNA; // Caja proceso
                                linea += ARCHIVO_GED_CAJA_ALMACENAMIENTO + ARCHIVO_GED_SEPARADOR_COLUMNA; // Caja Almacenamiento
                                linea += paquete + ARCHIVO_GED_SEPARADOR_COLUMNA; // Paquete
                                linea += i + ARCHIVO_GED_SEPARADOR_COLUMNA; // Posición del paquete
                                linea += ARCHIVO_GED_MEDIO_ENTRADA + ARCHIVO_GED_SEPARADOR_COLUMNA; // Medio Entrada
                                linea += ARCHIVO_GED_CAJA_RNEC + ARCHIVO_GED_SEPARADOR_COLUMNA; // Código caja RNEC
                                linea += nombreTif ; //Nombre imagen
                                escritura.write(linea);
                                escritura.write("\r\n");
                                
                                r.setImagenRegistroDigital(nombreTif);
                                r.setCarpetaImagenDigital(paquete.toString());
                                jpaRcn.edit(r);
                                
                                procesado++;
                            }
                        }
                    } catch (FileNotFoundException ex) {
                        LOG.log(Level.SEVERE, null, ex);
                    } catch (UnsupportedEncodingException ex) {
                        LOG.log(Level.SEVERE, null, ex);
                    } catch (IOException ex) {
                        LOG.log(Level.SEVERE, null, ex);
                    } catch (Exception ex) {
                        LOG.log(Level.SEVERE, null, ex);
                    } finally {
                        rangoImagen = null;
                        rutaPdf = null;
                        nombreTif = null;
                        linea = null;
                        i = null;
                    }
                    
                    if (procesado > 0) {
                        //actualizar la informacion en la tabla ged
                        Ged ged = new Ged();
                        ged.setIdPaquete(paquete);
                        ged.setRegistros(procesado);
                        ged.setFehaCrea(new Date());
                        ged.setTipoRcx(TIPO_REGISTRO_NACIMIENTO);
                        JpaGenericController<Ged> jpaGed = new JpaGenericController<>(Ged.class);
                        try {
                            jpaGed.create(ged);
                        } catch (Exception ex) {
                            LOG.log(Level.SEVERE, null, ex);
                        } finally {
                            ged = null;
                            jpaGed = null;
                        }
                    }
                }
            }
        } finally {
            jpaRcn = null;
            jpaRangoImagen = null;
            listaRcn = null;
            rcn = null;
            pdfFirmado = null;
            folder = null;
            paquete = null;
            numImagen = null;
            rutaPaquete = null;
        }
    }
    
    /**
     * Consultar siguiente número de paquete para los archivos de la GED
     *
     * Leonardo Herrera Rojas 09-03-2018
     *
     * @return consecutivo de paquete
     */
    private Integer siguientePaquete() {
        JpaGenericController<Ged> jpaGed = new JpaGenericController<Ged>(Ged.class);
        EntityManager em = jpaGed.getEntityManager();
        String consulta = "SELECT max(idPaquete) FROM Ged ";
        Query query = em.createQuery(consulta);
        Integer siguiente = (Integer) query.getSingleResult();
        siguiente++;
        return siguiente;
    }
    
    /**
     *
     * Complementa los códigos según su longitud de la base de datos y lo
     * retorna a la creación de la ruta física de los archivos.
     *
     * @param codigo código a convertir
     * @param digitos digitod a relanar
     * @param relleno
     * @param izquierda
     * @return Cadena ajustada con ceros a la izquierda
     *
     * @author Jaime Aguilar
     * @date 23/02/2016
     */
    public String ajustarLongitud(String codigo, Integer digitos, String relleno, Boolean izquierda) {

        Integer longitud = digitos - codigo.length();
        String complemento = "";

        for (int i = 0; i < longitud; i++) {
            complemento = complemento + relleno;
        }

        if (izquierda) {
            codigo = complemento + codigo;
        } else {
            codigo = codigo + complemento;
        }

        return codigo;
    }

    private static String generarImagen(java.lang.String rutaPdf, java.lang.String rutaImagen) {
        co.gov.rnec.srcw.irg.WebServiceTIFF_Service service = new co.gov.rnec.srcw.irg.WebServiceTIFF_Service();
        co.gov.rnec.srcw.irg.WebServiceTIFF port = service.getWebServiceTIFFPort();
        return port.generarImagen(rutaPdf, rutaImagen);
    }
}
