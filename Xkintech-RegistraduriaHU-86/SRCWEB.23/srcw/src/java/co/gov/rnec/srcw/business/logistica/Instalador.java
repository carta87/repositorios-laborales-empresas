/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.logistica;

import co.gov.rnec.srcw.config.PropertyGetter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

/**
 * <p>Clase control para la descarga de manuales.</p>
 * <p>Fecha de creación: 2015-08-11.</p>
 * 
 * @author Leonardo Reyes.
 */
@ManagedBean
@ViewScoped
public class Instalador {
    /** Listado de archivos para descarga. */
    private final List<File> archivos;
    /** Archivo seleccionado para descarga. */
    private File archivoSeleccionado;
    
    /**
     * Constructor vacio.
     */
    public Instalador() {        
        System.out.println(PropertyGetter.getConfigProperty("RUTA_INSTALADOR"));
        File folder = new File(PropertyGetter.getConfigProperty("RUTA_INSTALADOR"));
        File[] listOfFiles = folder.listFiles();
      
        archivos = new ArrayList<File>();
        
        for (File f: listOfFiles) {
            if (f.isFile()) {
                archivos.add(f);
                System.out.println(f.getName());
            }
        }
       //archivos=null;
    }
    
    /**
     * Usado para decargar el archivo seleccionado.
     * 
     * @return el archivo para ser descargado desde el navegador.
     */
    public StreamedContent getArchivo() {
        StreamedContent contenido = null;
        
        try {
            InputStream stream = new FileInputStream(archivoSeleccionado);
            
            contenido = new DefaultStreamedContent(stream, "application/exe", archivoSeleccionado.getName());
        } catch (FileNotFoundException ex) {
            Logger.getLogger(Manuales.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return contenido;
    }
    
    /**
     * Listado de archivos para descargar.
     * 
     * @return listado de archivos para descarga.
     */
    public List<File> getArchivos() {
        return archivos;
    }
    
    /**
     * Archivo seleccionado por el usuario.
     * 
     * @return Archivo seleccionado por el usuario.
     */
    public File getArchivoSeleccionado() {
        return archivoSeleccionado;
    }
    
    /**
     * Establece el archivo seleccionado por el usuario.
     * 
     * @param archivoSeleccionado
     *        archivo seleccionado por el usuario.
     */
    public void setArchivoSeleccionado(File archivoSeleccionado) {
        this.archivoSeleccionado = archivoSeleccionado;
    }
}
