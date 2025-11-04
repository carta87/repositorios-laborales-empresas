/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.vinculacion;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Parametro;
import co.gov.rnec.srcw.model.TextoCorreo;
import co.gov.rnec.srcw.model.Vinculacion;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.EnvioCorreo;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Picture;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.util.IOUtils;
import org.apache.poi.util.Units;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Clase control con la lógica de generación de reporte de las vinculaciones
 * enviadas:
 * <ul>
 * <li>Consulta de estado de vinculaciones enviadas</li>
 * <li>Reenvío de vinculacions que presentaron errores en el envio.</li>
 * </ul>
 *
 * @author ljreyes
 */
public class CtrlVinculacionReporte {
    private static final Logger LOG = Logger.getLogger(CtrlVinculacionReporte.class.getName());
    
    /** Código del parámetro con los correos configurados. */
    private final int PARAMETRO_CORREOS_VCC = Integer.parseInt(PropertyGetter.getConfigProperty("PARAMETRO_CORREOS_VCC"));
    
    /** Ruta de almacenamiento de archivo. */
    private final String RUTA_VINCULACION = PropertyGetter.getConfigProperty("RUTA_VINCULACION");
    
    /** Extensión de archivo de reporte excel. */
    private final String EXTENSION_EXCEL = PropertyGetter.getConfigProperty("EXTENSION_EXCEL");
    /** Nombre del archivo de reporte. */
    private final String REPORTE_NOMBRE = PropertyGetter.getConfigProperty("VINCULACION_REPORTE_NOMBRE");
    /** Nombre de la hoja de calculo. */
    private final String REPORTE_HOJA = PropertyGetter.getLanguegeProperty("vinculacion.reporte.hoja");
    /** Titulo del reporte. */
    private final String REPORTE_TITULO = PropertyGetter.getLanguegeProperty("vinculacion.reporte.titulo");
    /** Nota del reporte. */
    private final String REPORTE_NOTA = PropertyGetter.getLanguegeProperty("vinculacion.reporte.nota");
    /** Texto a usar en la columna para la fecha de solicitud. */
    private final String REPORTE_COLUMNA_FECHA_SOLICITUD = PropertyGetter.getLanguegeProperty("vinculacion.reporte.columna.fecha.solicitud");
    /** Texto a usar en la columna para la cédula. */
    private final String REPORTE_COLUMNA_CEDULA = PropertyGetter.getLanguegeProperty("vinculacion.reporte.columna.cedula");
    /** Texto a usar en la columna para el nombre 1. */
    private final String REPORTE_COLUMNA_NOMBRE_1 = PropertyGetter.getLanguegeProperty("vinculacion.reporte.columna.nombre.1");
    /** Texto a usar en la columna para el nombre 2. */
    private final String REPORTE_COLUMNA_NOMBRE_2 = PropertyGetter.getLanguegeProperty("vinculacion.reporte.columna.nombre.2");
    /** Texto a usar en la columna para apellido 1. */
    private final String REPORTE_COLUMNA_APELLIDO_1 = PropertyGetter.getLanguegeProperty("vinculacion.reporte.columna.apellido.1");
    /** Texto a usar en la columna para el apellido 2. */
    private final String REPORTE_COLUMNA_APELLIDO_2 = PropertyGetter.getLanguegeProperty("vinculacion.reporte.columna.apellido.2");
    /** Texto a usar en la columna para el sexo. */
    private final String REPORTE_COLUMNA_SEXO = PropertyGetter.getLanguegeProperty("vinculacion.reporte.columna.sexo");
    /** Texto a usar en la columna para la fecha de nacimiento. */
    private final String REPORTE_COLUMNA_FECHA_NACIMIENTO = PropertyGetter.getLanguegeProperty("vinculacion.reporte.columna.fecha.nacimiento");
    /** Texto a usar en la columna para el serial del rcn. */
    private final String REPORTE_COLUMNA_SERIAL = PropertyGetter.getLanguegeProperty("vinculacion.reporte.columna.serial");
    /** Texto a usar en la columna para la fecha de inscripción del rcn. */
    private final String REPORTE_COLUMNA_FECHA_INSCRIPCION = PropertyGetter.getLanguegeProperty("vinculacion.reporte.columna.fecha.inscripcion");
    /** Texto a usar en la columna para el nit. */
    private final String REPORTE_COLUMNA_NIP = PropertyGetter.getLanguegeProperty("vinculacion.reporte.columna.nip");
    /** Texto a usar en la columna para el estado. */
    private final String REPORTE_COLUMNA_ESTADO = PropertyGetter.getLanguegeProperty("vinculacion.reporte.columna.estado");
    /** Texto a usar en la columna para la observación. */
    private final String REPORTE_COLUMNA_OBSERVACION = PropertyGetter.getLanguegeProperty("vinculacion.reporte.columna.observacion");
    
    /** Código de correo de reporte registros. */
    private final String CODIGO_CORREO_VINCULACION_REPORTE_CON_DATOS = PropertyGetter.getConfigProperty("CODIGO_CORREO_VINCULACION_REPORTE_CON_DATOS");
    /** Código de correo de reporte sin registros. */
    private final String CODIGO_CORREO_VINCULACION_REPORTE_SIN_DATOS = PropertyGetter.getConfigProperty("CODIGO_CORREO_VINCULACION_REPORTE_SIN_DATOS");
    
    /**
     * Ejecuta los procesos:
     * <ul>
     * <li>Consulta de estado de vinculaciones enviadas a IRG</li>
     * <li>Reenvío de vinculacions a IRG que presentaron errores en el envío.</li>
     * </ul>
     * 
     * @param rutaBase
     *        ruta base del sistema.
     */
    public void ejecutarProceso(String rutaBase) {
        JpaGenericController<Vinculacion> daoVinculacion;
        List<Vinculacion> vinculaciones;
        Date fechaInicial;
        Date fechaFinal;
        GregorianCalendar calendar;
        File reporte;
        
        try {
            calendar = new GregorianCalendar();
            calendar.add(Calendar.DATE, -1); //Le restamos un día
            
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            fechaInicial = calendar.getTime();
            
            calendar.set(Calendar.HOUR_OF_DAY, 23);
            calendar.set(Calendar.MINUTE, 59);
            calendar.set(Calendar.SECOND, 59);
            fechaFinal = calendar.getTime();
            
            daoVinculacion = new JpaGenericController<>(Vinculacion.class);
            
            vinculaciones = daoVinculacion.findEntities(
                    "Vinculacion.findByFecha", 
                    new String[] {"fechaCreacionInicio", "fechaCreacionFin", "fechaActualizacionInicio", "fechaActualizacionFin"}, 
                    fechaInicial, fechaFinal, fechaInicial, fechaFinal
            );
            
            if (vinculaciones == null || vinculaciones.isEmpty()) {
                enviarCorreoReporte(CODIGO_CORREO_VINCULACION_REPORTE_SIN_DATOS, fechaInicial, null);
            } else {
                reporte = generarReporte(vinculaciones, fechaInicial, rutaBase);
                enviarCorreoReporte(CODIGO_CORREO_VINCULACION_REPORTE_CON_DATOS, fechaInicial, reporte);
            }
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
        } finally {
            calendar = null;
            fechaFinal = null;
            fechaInicial = null;
            vinculaciones = null;
            daoVinculacion = null;
        }
    }
    
    /**
     * Genera el reporte de estado de las vinculaciones diarias.
     * 
     * @param vinculaciones
     *        listado de vinculaciones encontradas.
     * 
     * @param fecha
     *        fecha de información a reportar.
     * 
     * @param rutaBase
     *        ruta base del sistema.
     * 
     * @return objeto {@code File} del reporte.
     * @throws FileNotFoundException
     * @throws IOException 
     */
    private File generarReporte(List<Vinculacion> vinculaciones, Date fecha, String rutaBase) throws FileNotFoundException, IOException {
        File reporte;
        FileOutputStream fileSalida = null;
        Workbook libroXls;
        Sheet hoja;
        Row fila;
        Cell [] celdas;
        Cell celda;
        
        CellStyle styleTitulo;
        CellStyle styleColumnasTitulos;
        CellStyle styleNum;
        CellStyle styleText;
        CellStyle styleCenter;
        
        Font fontTitulos;
        Font fontDatos;
        
        InputStream is = null;
        CreationHelper helper;
        Drawing drawing;
        ClientAnchor anchor;
        Picture pict;
        byte[] bytes;
        
        String rutaLogo;
        
        int numFila = 0;
        int numFilaDatos = 0;
        
        try {
            reporte = new File(
                    RUTA_VINCULACION, 
                    REPORTE_NOMBRE + DateOperations.getFechaFormateada(fecha, DateOperations.DATE_FORMAT_YYYYMMDD) + EXTENSION_EXCEL
            );
            
            rutaLogo = rutaBase + File.separator + "images" + File.separator + "logornecmiddle.jpg";
            
            fileSalida = new FileOutputStream(reporte);
            
            libroXls = new XSSFWorkbook();
            
            // Create a new font and alter it.
            fontTitulos = libroXls.createFont();
            fontTitulos.setFontHeightInPoints((short)10);
            fontTitulos.setFontName("Arial");
            fontTitulos.setBold(true);
            
            fontDatos = libroXls.createFont();
            fontDatos.setFontHeightInPoints((short)10);
            fontDatos.setFontName("Arial");
            fontDatos.setBold(false);
            
            styleNum = libroXls.createCellStyle();
            styleNum.setFont(fontDatos);
            styleNum.setAlignment(CellStyle.ALIGN_RIGHT);
            
            styleText = libroXls.createCellStyle();
            styleText.setFont(fontDatos);
            styleText.setAlignment(CellStyle.ALIGN_LEFT);
            
            styleCenter = libroXls.createCellStyle();
            styleCenter.setAlignment(CellStyle.ALIGN_CENTER);
            
            styleColumnasTitulos = libroXls.createCellStyle();
            styleColumnasTitulos.setBorderBottom(CellStyle.BORDER_THIN);
            styleColumnasTitulos.setBottomBorderColor(IndexedColors.BLACK.getIndex());
            styleColumnasTitulos.setBorderLeft(CellStyle.BORDER_THIN);
            styleColumnasTitulos.setLeftBorderColor(IndexedColors.BLACK.getIndex());
            styleColumnasTitulos.setBorderRight(CellStyle.BORDER_THIN);
            styleColumnasTitulos.setRightBorderColor(IndexedColors.BLACK.getIndex());
            styleColumnasTitulos.setBorderTop(CellStyle.BORDER_THIN);
            styleColumnasTitulos.setTopBorderColor(IndexedColors.BLACK.getIndex());
            styleColumnasTitulos.setFillForegroundColor(IndexedColors.GREY_40_PERCENT.getIndex());
            styleColumnasTitulos.setFillPattern(CellStyle.SOLID_FOREGROUND);
            styleColumnasTitulos.setFont(fontTitulos);
            styleColumnasTitulos.setAlignment(CellStyle.ALIGN_CENTER);
            
            styleTitulo = libroXls.createCellStyle();
            styleTitulo.setFont(fontTitulos);
            styleTitulo.setAlignment(CellStyle.ALIGN_CENTER);
            
            hoja = libroXls.createSheet(REPORTE_HOJA);
            
            is = new FileInputStream(rutaLogo);
            bytes = IOUtils.toByteArray(is);
            int pictureIdx = libroXls.addPicture(bytes, Workbook.PICTURE_TYPE_JPEG);
            
            helper = libroXls.getCreationHelper();
            
            anchor = helper.createClientAnchor();
            anchor.setCol1(2);
            anchor.setRow1(0);
            drawing = hoja.createDrawingPatriarch();
            pict = drawing.createPicture(anchor, pictureIdx);
            pict.resize();
            
            for (int i = 0; i < 8; i++) {
                fila = hoja.createRow(++numFila);
                fila.createCell(0);
                fila = null;
            }

            hoja.addMergedRegion(new CellRangeAddress(
                    0, //first row (0-based)
                    numFila - 1, //last row  (0-based)
                    0, //first column (0-based)
                    12  //last column  (0-based)
            ));
            
            fila = hoja.createRow(++numFila);
            celda = fila.createCell(0);
            celda.setCellValue(REPORTE_TITULO + " " + DateOperations.getFechaFormateada(fecha, DateOperations.DATE_FORMAT_DD_MM_YYYY));
            celda.setCellStyle(styleTitulo);

            hoja.addMergedRegion(new CellRangeAddress(
                    numFila, //first row (0-based)
                    numFila, //last row  (0-based)
                    0, //first column (0-based)
                    12  //last column  (0-based)
            ));
            
            fila = hoja.createRow(++numFila);
            celda = fila.createCell(0);
            celda.setCellValue(REPORTE_NOTA);
            celda.setCellStyle(styleTitulo);

            hoja.addMergedRegion(new CellRangeAddress(
                    numFila, //first row (0-based)
                    numFila, //last row  (0-based)
                    0, //first column (0-based)
                    12  //last column  (0-based)
            ));
            
            fila = hoja.createRow(++numFila);
            fila.createCell(0);
            
            fila = hoja.createRow(++numFila);
            celdas = new Cell[13];
            
            for (int j = 0; j < celdas.length; j++) {
                celdas[j] = fila.createCell(j);
                celdas[j].setCellStyle(styleColumnasTitulos);
            }
            
            celdas[0].setCellValue(REPORTE_COLUMNA_FECHA_SOLICITUD);
            celdas[1].setCellValue(REPORTE_COLUMNA_NOMBRE_1);
            celdas[2].setCellValue(REPORTE_COLUMNA_NOMBRE_2);
            celdas[3].setCellValue(REPORTE_COLUMNA_APELLIDO_1);
            celdas[4].setCellValue(REPORTE_COLUMNA_APELLIDO_2);
            celdas[5].setCellValue(REPORTE_COLUMNA_SEXO);
            celdas[6].setCellValue(REPORTE_COLUMNA_FECHA_NACIMIENTO);
            celdas[7].setCellValue(REPORTE_COLUMNA_CEDULA);
            celdas[8].setCellValue(REPORTE_COLUMNA_SERIAL);
            celdas[9].setCellValue(REPORTE_COLUMNA_FECHA_INSCRIPCION);
            celdas[10].setCellValue(REPORTE_COLUMNA_NIP);
            celdas[11].setCellValue(REPORTE_COLUMNA_ESTADO);
            celdas[12].setCellValue(REPORTE_COLUMNA_OBSERVACION);
            
            numFilaDatos = numFila;
            
            for (Vinculacion v: vinculaciones) {
                fila = hoja.createRow(++numFila);
                celdas = new Cell[13];
                
                for (int j = 0; j < celdas.length; j++) {
                    celdas[j] = fila.createCell(j);
                }
                
                celdas[0].setCellStyle(styleText);
                celdas[1].setCellStyle(styleText);
                celdas[2].setCellStyle(styleText);
                celdas[3].setCellStyle(styleText);
                celdas[4].setCellStyle(styleText);
                celdas[5].setCellStyle(styleText);
                celdas[6].setCellStyle(styleText);
                celdas[7].setCellStyle(styleNum);
                celdas[8].setCellStyle(styleNum);
                celdas[9].setCellStyle(styleText);
                celdas[10].setCellStyle(styleNum);
                celdas[11].setCellStyle(styleText);
                celdas[12].setCellStyle(styleText);
                
                celdas[0].setCellValue(DateOperations.getFechaFormateada(v.getFechaCreacion(), "dd/MM/yyyy"));
                celdas[1].setCellValue(v.getCiudNombre1());
                celdas[2].setCellValue(v.getCiudNombre2());
                celdas[3].setCellValue(v.getCiudApellido1());
                celdas[4].setCellValue(v.getCiudApellido2());
                celdas[5].setCellValue(v.getCiudSexo());
                celdas[6].setCellValue(DateOperations.getFechaFormateada(v.getCiudFechaNacimiento(), "dd/MM/yyyy"));
                celdas[7].setCellValue(v.getCiudNuip());
                celdas[8].setCellValue(v.getRcnSerial());
                celdas[9].setCellValue(DateOperations.getFechaFormateada(v.getRcnFechaInscripcion(), "dd/MM/yyyy"));
                celdas[10].setCellValue(v.getRcnNIP());
                celdas[11].setCellValue(v.getIdEstado().getDescripcion());
                celdas[12].setCellValue(v.getEstadoPeticionWS());
            }
            
            fila = libroXls.getSheetAt(0).getRow(numFilaDatos);
            
            for (int j = 0; j < fila.getLastCellNum(); j++) {
                hoja.autoSizeColumn(j);
            }
            
            //get the picture width
            int pictWidthPx = pict.getImageDimension().width;
            
            //get the cell width A1:F1
            float cellWidthPx = 0f;
            for (int col = 0; col < 13; col++) {
                cellWidthPx += hoja.getColumnWidthInPixels(col);
            }
            
            //calculate the center position
            int centerPosPx = Math.round(cellWidthPx/2f - (float)pictWidthPx/2f);
            
            //determine the new first anchor column dependent of the center position 
            //and the remaining pixels as Dx
            int  anchorCol1 = 0;
            for (int col = 0; col < 13; col++) {
                if (Math.round(hoja.getColumnWidthInPixels(col)) < centerPosPx) {
                    centerPosPx -= Math.round(hoja.getColumnWidthInPixels(col));
                    anchorCol1 = col + 1;
                } else {
                    break;
                }
            }
            
            //set the new upper left anchor position
            anchor.setCol1(anchorCol1);
            //set the remaining pixels up to the center position as Dx in unit EMU
            anchor.setDx1( centerPosPx * Units.EMU_PER_PIXEL);
            
            //resize the pictutre to original size again
            //this will determine the new bottom rigth anchor position
            pict.resize();
            
            libroXls.write(fileSalida);
        } finally {
            pict = null;
            anchor = null;
            drawing = null;
            rutaLogo = null;
            helper = null;
            fontDatos = null;
            fontTitulos = null;
            styleCenter = null;
            styleText = null;
            styleNum = null;
            styleColumnasTitulos = null;
            styleTitulo = null;
            celda = null;
            celdas = null;
            fila = null;
            
            if (fileSalida != null) {
                fileSalida.close();
                fileSalida = null;
            }
            
            if (is != null) {
                is.close();
                is = null;
            }
        }
        
        return reporte;
    }
    
    /**
     * Realiza el envío de correo de reporte diario de vinculación.
     * 
     * @param codigoTextoCorreo
     *        código de textos de correo a enviar.
     * 
     * @param fecha
     *        fecha de información a reportar.
     * 
     * @param reporte
     *        archivo de reporte generado.
     * 
     * @throws Exception 
     */
    private void enviarCorreoReporte(String codigoTextoCorreo, Date fecha, File reporte) throws Exception {
        JpaGenericController<Parametro> daoParametro = new JpaGenericController<>(Parametro.class);
        JpaGenericController<TextoCorreo> daoTextoCorreo = new JpaGenericController<>(TextoCorreo.class);
        
        Parametro parametro;
        TextoCorreo textoCorreo;
        String texto;
        
        EnvioCorreo envioCorreo = new EnvioCorreo();
        List<String> listadoCorreos;
        String principal = "";
        String [] correos;
        
        try {
            parametro = daoParametro.find(PARAMETRO_CORREOS_VCC);
            
            textoCorreo = daoTextoCorreo.findEntity(
                    "TextoCorreo.findByCodCorreo", 
                    new String[] {"codCorreo"}, 
                    codigoTextoCorreo
            );
            
            texto = textoCorreo.getTextoCorreo();
            texto = texto.replaceAll("@fechaActual", DateOperations.getFechaFormateada(fecha, "dd/MM/yyyy"));
            
            envioCorreo.setText(texto);
            
            correos = parametro.getValor().split(";");
            listadoCorreos = new ArrayList<>();
            
            for (int i = 0; i < correos.length; i++) {
                if (i == 0) {
                    principal = correos[i];
                } else {
                    listadoCorreos.add(correos[i]);
                }
            }
            
            if (reporte != null && reporte.exists()) {
                envioCorreo.addAjunto(reporte.getPath(), reporte.getName());
            }
            
            envioCorreo.prepararCorreo(principal, listadoCorreos, textoCorreo.getAsuntoCorreo());
            envioCorreo.enviarCorreo();
        } finally {
            principal = null;
            listadoCorreos = null;
            envioCorreo = null;
        
            texto = null;
            textoCorreo = null;
            parametro = null;
            daoTextoCorreo = null;
            daoParametro = null;
        }
    }
}
