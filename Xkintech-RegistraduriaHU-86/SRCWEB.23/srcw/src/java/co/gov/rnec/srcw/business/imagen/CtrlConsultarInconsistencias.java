/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.imagen;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.File;
import java.io.FileInputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

/**
 * Habilita el sistema para que el actor consulte inconsistencias de carga de
 * imágenes de Registros Civiles expedidos por Inscripción o Reemplazo de Serial
 *
 * <p>Fecha Creación: 19/12/2013.</p>
 *
 * @author Leonardo Herrera Rojas
 */
@ManagedBean
@ViewScoped
public class CtrlConsultarInconsistencias extends AbstractCtrl implements Serializable {

    //Variable para definir el estado del proceso
    private String proceso;
    private String lote;
    private Date fechaDig;
    private StreamedContent file;
    private String rutaCarga;
    private Oficina oficinaUsuario;
    private List<ArcInconsistencias> arcDisponibles;


    /**
     * PostConstructor del Controlador en el cual se inicializan los atributos
     * necesarios para que el controlador funcione correctamente.
     */
    @PostConstruct
    public void init() {
        this.proceso = "VL-1";
    }

    /* 
     * validar datos ingresados
     */
    public void validarSerial() {
        if (this.lote.equals("")) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "coninc.error.faltalote", FacesMessage.SEVERITY_ERROR);
            return;
        }

        if (this.fechaDig == null) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "coninc.error.faltafechadig", FacesMessage.SEVERITY_ERROR);
            return;
        }

        this.oficinaUsuario = (Oficina) super.getFromSession("oficina");
        this.rutaCarga = PropertyGetter.getConfigProperty("RUTA_CARGA_IMAGENES");
        this.rutaCarga = this.rutaCarga + "/" + this.oficinaUsuario.getCodOficina() + "/" + this.lote + "_" + DateOperations.getFechaFormateada(this.fechaDig, "yyyyMMdd");

        File folder = new File(this.rutaCarga);
        if (folder.exists() == false) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "coninc.error.fatarutacarga", FacesMessage.SEVERITY_ERROR);
            return;
        }

        File[] archivos = folder.listFiles();
        this.arcDisponibles = new ArrayList<ArcInconsistencias>();
        for (int i = 0; i < archivos.length; i++) {
            if (archivos[i].isFile() && archivos[i].getName().contains("INC_")) {
                this.arcDisponibles.add(new ArcInconsistencias(archivos[i].getName()));
            }
        }

        if (this.arcDisponibles.isEmpty()) {
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "coninc.error.sinarchivos", FacesMessage.SEVERITY_ERROR);
            return;
        }

        this.proceso = "VL-2";

    }

    /*
     * Descargar archivo
     */
    public void descargar(String nombre) {
        String contentType;
        try {
            contentType = FacesContext.getCurrentInstance().getExternalContext().getMimeType(this.rutaCarga);
            this.file = new DefaultStreamedContent(new FileInputStream(this.rutaCarga + "/" + nombre), contentType, nombre);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "conimg.error.descarga", FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

      /**
     * Getter de variable de clase
     */
    public String getProceso() {
        return proceso;
    }

      /**
     * Getter de variable de clase
     */
    public String getLote() {
        return lote;
    }

      /**
     * Getter de variable de clase
     */
    public Date getFechaDig() {
        return fechaDig;
    }

      /**
     * Getter de variable de clase
     */
    public StreamedContent getFile() {
        return file;
    }

      /**
     * Getter de variable de clase
     */
    public List<ArcInconsistencias> getArcDisponibles() {
        return arcDisponibles;
    }

  /**
     * Setter de variable de clase
     *
     * @param proceso variable de clase
     */
    public void setProceso(String proceso) {
        this.proceso = proceso;
    }

  /**
     * Setter de variable de clase
     *
     * @param serial variable de clase
     */
    public void setLote(String serial) {
        this.lote = serial;
    }

      /**
     * Setter de variable de clase
     *
     * @param fechaDig variable de clase
     */
    public void setFechaDig(Date fechaDig) {
        this.fechaDig = fechaDig;
    }

      /**
     * Setter de variable de clase
     *
     * @param file variable de clase
     */
    public void setFile(StreamedContent file) {
        this.file = file;
    }

      /**
     * Setter de variable de clase
     *
     * @param arcDisponibles variable de clase
     */
    public void setArcDisponibles(List<ArcInconsistencias> arcDisponibles) {
        this.arcDisponibles = arcDisponibles;
    }

}
