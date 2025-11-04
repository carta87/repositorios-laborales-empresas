/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.certificados;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import javax.faces.context.FacesContext;
import org.primefaces.event.FileUploadEvent;
import co.gov.rnec.srcw.config.PropertyGetter;
import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import co.gov.rnec.srcw.web.AbstractCtrl;

import co.gov.rnec.srcw.model.Oficina;
import java.io.Serializable;
import javax.faces.application.FacesMessage;

/**
 * <p>Clase control usada para cargar plantillas en certificados .</p>
 *
 * <p>Fecha Creación: 05/11/2013.</p>
 *
 * @author Leonardo Herrera Rojas
 */
@ManagedBean
@ViewScoped
public class CargarPlantillas extends AbstractCtrl implements Serializable {

    //Variable para definir el estado del proceso
    private String proceso;
    //Existe plantilla para RCD
    private boolean existeRCD;
    //Existe plantilla para RCM
    private boolean existeRCM;
    //Existe plantilla para RCN encabezado
    private boolean existeRCNencabezado;
    //Existe plantilla para RCN encabezado
    private boolean existeRCNparetesco;
    //No existen plantillas cargadas
    private boolean sinPlantillas;
    //Ruta de carga de los archivos
    private String rutaCarga;
    //nombre de las plantillas de los certificados
    private String plantillaRCD;
    private String plantillaRCM;
    private String plantillaRCNEncabezado;
    private String plantillaRCNparetesco;

    /**
     * PostConstructor del Controlador en el cual se inicializan los atributos
     * necesarios para que el controlador funcione correctamente.
     */
    @PostConstruct
    public void init() {



        //obtener la oficina del usuario
        Oficina oficinaUsuario = (Oficina) super.getFromSession("oficina");

        //ruta donde se almacenan las plantillas
        String rutaPlantilla = PropertyGetter.getConfigProperty("RUTA_PLANTILLA_CERTIFICADOS");
        this.plantillaRCD = PropertyGetter.getConfigProperty("PLANTILLA_RCD");
        this.plantillaRCM = PropertyGetter.getConfigProperty("PLANTILLA_RCM");
        this.plantillaRCNEncabezado = PropertyGetter.getConfigProperty("PLANTILLA_RCNENCABEZADO");
        this.plantillaRCNparetesco = PropertyGetter.getConfigProperty("PLANTILLA_RCNPARENTESCO");

        File folder = new File(rutaPlantilla);
        if (folder.exists() == false) {
            this.proceso = "VL-0";
            return;
        }

        this.proceso = "VL-1";

        //Si el folder de la oficina no existe, crearlo
        folder = new File(rutaPlantilla + oficinaUsuario.getCodOficina());
        if (folder.exists() == false) {
            folder.mkdir();
        }

        this.rutaCarga = rutaPlantilla + "/" + oficinaUsuario.getCodOficina();
        //Verificar si existen los archivos de plantilla
        this.existeRCNparetesco = false;
        this.existeRCNencabezado = false;
        this.existeRCM = false;
        this.existeRCD = false;
        //RCD
        folder = new File(this.rutaCarga + "/" + this.plantillaRCD + ".docx");
        if (folder.exists() == true) {
            this.existeRCD = true;
        }
        //RCM
        folder = new File(this.rutaCarga + "/" + this.plantillaRCM + ".docx");
        if (folder.exists() == true) {
            this.existeRCM = true;
        }
        //RCN encabezado
        folder = new File(this.rutaCarga + "/" + this.plantillaRCNEncabezado + ".docx");
        if (folder.exists() == true) {
            this.existeRCNencabezado = true;
        }
        //RCN parentezco
        folder = new File(this.rutaCarga + "/" + this.plantillaRCNparetesco + ".docx");
        if (folder.exists() == true) {
            this.existeRCNparetesco = true;
        }
        this.sinPlantillas = false;
        if (this.existeRCNparetesco == false
                && this.existeRCNencabezado == false
                && this.existeRCM == false
                && this.existeRCD == false) {
            this.sinPlantillas = true;
        }

    }

    /**
     * Cargar archivo de plantilla RCD
     *
     * @param event Evento que trae el archivo cargado
     */
    public void cargarPlantillaRCD(FileUploadEvent event) {
        try {
            crearArchivo(this.plantillaRCD + ".docx", event.getFile().getInputstream());
        } catch (Exception e) {
            System.out.println("Error carga de archivo " + e.getMessage());
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "carplan.error.cargaplan", FacesMessage.SEVERITY_ERROR);
        }
    }

    /**
     * Cargar archivo de plantilla RCM
     *
     * @param event Evento que trae el archivo cargado
     */
    public void cargarPlantillaRCM(FileUploadEvent event) {
        try {
            crearArchivo(this.plantillaRCM + ".docx", event.getFile().getInputstream());
        } catch (Exception e) {
            System.out.println("Error carga de archivo " + e.getMessage());
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "carplan.error.cargaplan", FacesMessage.SEVERITY_ERROR);
        }
    }

    /**
     * Cargar archivo de plantilla RCNencabezado
     *
     * @param event Evento que trae el archivo cargado
     */
    public void cargarPlantillaRCNencabezado(FileUploadEvent event) {
        try {
            crearArchivo(this.plantillaRCNEncabezado + ".docx", event.getFile().getInputstream());
        } catch (Exception e) {
            System.out.println("Error carga de archivo " + e.getMessage());
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "carplan.error.cargaplan", FacesMessage.SEVERITY_ERROR);
        }
    }

    /**
     * Cargar archivo de plantilla RCNparentesco
     *
     * @param event Evento que trae el archivo cargado
     */
    public void cargarPlantillaRCNparentesco(FileUploadEvent event) {
        try {
            crearArchivo(this.plantillaRCNparetesco + ".docx", event.getFile().getInputstream());
        } catch (Exception e) {
            System.out.println("Error carga de archivo " + e.getMessage());
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "carplan.error.cargaplan", FacesMessage.SEVERITY_ERROR);
        }
    }

    /**
     * Crear el archivo físico de la plantilla
     *
     * @param nombreArchivo Nombre de la plantilla
     * @param in InputStream con el archivo de carga
     */
    public void crearArchivo(String nombreArchivo, InputStream in) {
        OutputStream out = null;
        try {

            out = new FileOutputStream(new File(this.rutaCarga + "/" + nombreArchivo));

            int leer = 0;
            byte[] bytes = new byte[1024];

            while ((leer = in.read(bytes)) != -1) {
                out.write(bytes, 0, leer);
            }

            String faltantes = "";
            //Verificar si existen los archivos de plantilla
            this.existeRCNparetesco = false;
            this.existeRCNencabezado = false;
            this.existeRCM = false;
            this.existeRCD = false;
            //RCD
            File folder = new File(this.rutaCarga + "/" + this.plantillaRCD + ".docx");
            if (folder.exists() == true) {
                this.existeRCD = true;
            } else {
                faltantes = faltantes + this.plantillaRCD + ", ";
            }

            //RCM
            folder = new File(this.rutaCarga + "/" + this.plantillaRCM + ".docx");
            if (folder.exists() == true) {
                this.existeRCM = true;
            } else {
                faltantes = faltantes + this.plantillaRCM + ", ";
            }

            //RCN encabezado
            folder = new File(this.rutaCarga + "/" + this.plantillaRCNEncabezado + ".docx");
            if (folder.exists() == true) {
                this.existeRCNencabezado = true;
            } else {
                faltantes = faltantes + this.plantillaRCNEncabezado + ", ";
            }

            //RCN parentezco
            folder = new File(this.rutaCarga + "/" + this.plantillaRCNparetesco + ".docx");
            if (folder.exists() == true) {
                this.existeRCNparetesco = true;
            } else {
                faltantes = faltantes + this.plantillaRCNparetesco + ", ";
            }

            this.sinPlantillas = false;
            if (this.existeRCNparetesco == false
                    || this.existeRCNencabezado == false
                    || this.existeRCM == false
                    || this.existeRCD == false) {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "carplan.label.cargaparcial", FacesMessage.SEVERITY_ERROR, faltantes);
            } else {
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                        "carplan.label.cargatotal", FacesMessage.SEVERITY_INFO);
            }
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "carplan.label.cargaok", FacesMessage.SEVERITY_INFO);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES,
                    "carplan.error.cargaplan", FacesMessage.SEVERITY_ERROR);
        }finally{
            try{
                if(in != null){
                    in.close();
                }
                if(out != null){
                    out.flush();
                    out.close();
                }
               
            }catch (Exception e) {
            }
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
    public boolean isExisteRCD() {
        return existeRCD;
    }

    /**
     * Getter de variable de clase
     */
    public boolean isExisteRCM() {
        return existeRCM;
    }

    /**
     * Getter de variable de clase
     */
    public boolean isExisteRCNencabezado() {
        return existeRCNencabezado;
    }

    /**
     * Getter de variable de clase
     */
    public boolean isExisteRCNparetesco() {
        return existeRCNparetesco;
    }

    /**
     * Getter de variable de clase
     */
    public boolean isSinPlantillas() {
        return sinPlantillas;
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
     * @param existeRCD variable de clase
     */
    public void setExisteRCD(boolean existeRCD) {
        this.existeRCD = existeRCD;
    }

    /**
     * Setter de variable de clase
     *
     * @param existeRCM si existe o no el RCM
     */
    public void setExisteRCM(boolean existeRCM) {
        this.existeRCM = existeRCM;
    }

    /**
     * Setter de variable de clase
     *
     * @param existeRCNencabezado variable de clase
     */
    public void setExisteRCNencabezado(boolean existeRCNencabezado) {
        this.existeRCNencabezado = existeRCNencabezado;
    }

    /**
     * Setter de variable de clase
     *
     * @param existeRCNparetesco variable de clase
     */
    public void setExisteRCNparetezco(boolean existeRCNparetesco) {
        this.existeRCNparetesco = existeRCNparetesco;
    }

    /**
     * Setter de variable de clase
     *
     * @param sinPlantillas variable de clase
     */
    public void setSinPlantillas(boolean sinPlantillas) {
        this.sinPlantillas = sinPlantillas;
    }
}
