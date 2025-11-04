package co.gov.rnec.srcw.cargarconsultas.view.fileuploader;

import co.gov.rnec.srcw.cargarconsultas.services.CargarConsultasService;
import co.gov.rnec.srcw.cargarconsultas.view.CargarConsultasController;
import co.gov.rnec.srcw.cargarconsultas.view.CargarConsultasModel;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ManagedProperty;
import javax.faces.bean.ViewScoped;
import javax.faces.context.FacesContext;
import javax.faces.validator.ValidatorException;
import javax.servlet.http.Part;

/**
 * Controlador Faces que controla la carga de un archivo al servidor
 *
 * @author sergio.morales
 */
@ManagedBean
@ViewScoped
public class UploadController implements Serializable {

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
     * archivo 1
     */
    private Part uploadedFile_1;
    /**
     * archivo 2
     */
    private Part uploadedFile_2;
    /**
     * archivo 3
     */
    private Part uploadedFile_3;
    /**
     * archivo 4
     */
    private Part uploadedFile_4;
    /**
     * archivo 5
     */
    private Part uploadedFile_5;
    /**
     * nombre archivo
     */
    private String filename;
    /**
     * contenido de archivo
     */
    private StringBuilder fileContent;

    /**
     * lista de botones que se deben desactivar
     */
    private List<Boolean> disable = new ArrayList<Boolean>(Arrays.asList(false, false, false, false, false));
    /**
     * numero de archivos que tiene cargados actualmente
     */
    private int numArchivosCargados;

    // Servicios ---------------------------------------------------------------
    /**
     * servicio cargar consultas
     */
    private final CargarConsultasService service = new CargarConsultasService();
    // Metodos Publicos --------------------------------------------------------

    @PostConstruct
    public void init() {
        model.getFiles().clear();
        model.getErrors().clear();
        numArchivosCargados = service.numeroArchivosEnEstadoCargado(model.getENTCId());
        Integer maxArchivosACargar = 5 - numArchivosCargados;
        String message = properties.getString("cargarconsulta.msg.maximos.archivos.a.cargar");
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, message.replace("{0}", maxArchivosACargar.toString()), null));
        desactivarCargaDeArchivos();
    }

    /**
     * Permite cargar hasta 5 archivos
     *
     * @return siguiente pagina
     * @throws InterruptedException si el hilo es interrumpido
     */
    public String uploadFiles() throws InterruptedException {
        try {
            int noCargados = 0;
            
            if (uploadFile_1()) {
                model.getFiles().put(filename, fileContent);
            } else {
                noCargados++;
            }
            
            if (uploadFile_2()) {
                model.getFiles().put(filename, fileContent);
            } else {
                noCargados++;
            }
            
            if (uploadFile_3()) {
                model.getFiles().put(filename, fileContent);
            } else {
                noCargados++;
            }
            
            if (uploadFile_4()) {
                model.getFiles().put(filename, fileContent);
            } else {
                noCargados++;
            }
            
            if (uploadFile_5()) {
                model.getFiles().put(filename, fileContent);
            } else {
                noCargados++;
            }
            
            if (noCargados >= 5) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, properties.getString("cargarconsulta.error.archivo.sin"), ""));
                return null;  
            } else {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, properties.getString("cargarconsulta.info.verificar"), ""));
                return CargarConsultasController.RESULTADOS_VALIDACIONES;
            }
        } catch (IOException ex) {
            Logger.getLogger(UploadController.class.getName()).log(Level.SEVERE, null, ex);
            throw new ValidatorException(new FacesMessage(properties.getString("cargarconsulta.error.archivo.no.leido")));
        }
    }

    // Metodos Privados --------------------------------------------------------
    /**
     * cargar archivo 1
     *
     * @return true si la carga fue OK
     * @throws IOException si falla el inputStream
     */
    private boolean uploadFile_1() throws IOException {
        filename = getFileName(uploadedFile_1);
        
        if (filename == null || filename.isEmpty()) {
            return false;
        }


        BufferedReader buffer = new BufferedReader(new InputStreamReader(uploadedFile_1.getInputStream(), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
        fileContent = new StringBuilder();
        String line;
        while ((line = buffer.readLine()) != null) {
            fileContent.append(line).append("\n");
        }
        return true;
    }

    /**
     * @see #uploadedFile_1 para archivo 2
     * @return true si ok
     * @throws IOException
     */
    private boolean uploadFile_2() throws IOException {
        filename = getFileName(uploadedFile_2);
        if (filename == null || filename.isEmpty()) {
            return false;
        }

        BufferedReader buffer = new BufferedReader(new InputStreamReader(uploadedFile_2.getInputStream(), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
        fileContent = new StringBuilder();
        String line;
        while ((line = buffer.readLine()) != null) {
            fileContent.append(line).append("\n");
        }
        return true;
    }

    /**
     * @see #uploadedFile_1 para archivo 3
     * @return true si ok
     * @throws IOException
     */
    private boolean uploadFile_3() throws IOException {
        filename = getFileName(uploadedFile_3);
        if (filename == null || filename.isEmpty()) {
            return false;
        }

        BufferedReader buffer = new BufferedReader(new InputStreamReader(uploadedFile_3.getInputStream(), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
        fileContent = new StringBuilder();
        String line;
        while ((line = buffer.readLine()) != null) {
            fileContent.append(line).append("\n");
        }
        return true;
    }

    /**
     * @see #uploadedFile_1 para archivo 4
     * @return true si ok
     * @throws IOException
     */
    private boolean uploadFile_4() throws IOException {
        filename = getFileName(uploadedFile_4);
        if (filename == null || filename.isEmpty()) {
            return false;
        }

        BufferedReader buffer = new BufferedReader(new InputStreamReader(uploadedFile_4.getInputStream(), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
        fileContent = new StringBuilder();
        String line;
        while ((line = buffer.readLine()) != null) {
            fileContent.append(line).append("\n");
        }
        return true;
    }

    /**
     * @see #uploadedFile_1 para archivo 5
     * @return true si ok
     * @throws IOException
     */
    private boolean uploadFile_5() throws IOException {
        filename = getFileName(uploadedFile_5);
        if (filename == null || filename.isEmpty()) {
            return false;
        }

        BufferedReader buffer = new BufferedReader(new InputStreamReader(uploadedFile_5.getInputStream(), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
        fileContent = new StringBuilder();
        String line;
        while ((line = buffer.readLine()) != null) {
            fileContent.append(line).append("\n");
        }
        return true;
    }

    /**
     * Obtiene el nombre de un archivo que llega al servido en forma de "Part"
     *
     * @return el nombre del archivo
     * @throws IOException si existe error al obtener header
     */
    private String getFileName(Part part) {
        if (part == null) {
            return "";
        }

        for (String cd : part.getHeader("content-disposition").split(";")) {
            if (cd.trim().startsWith("filename")) {
                return cd.substring(cd.indexOf('=') + 1).trim().replace("\"", "");
            }
        }
        return "";
    }

    // Getters & Setters -------------------------------------------------------
    /**
     * get
     *
     * @return model
     */
    public CargarConsultasModel getModel() {
        return model;
    }

    /**
     *
     * @param model
     */
    public void setModel(CargarConsultasModel model) {
        this.model = model;
    }

    /**
     * get archivo 1
     *
     * @return archivo 1
     */
    public Part getUploadedFile_1() {
        return uploadedFile_1;
    }

    /**
     * set
     *
     * @param uploadedFile_1
     */
    public void setUploadedFile_1(Part uploadedFile_1) {
        this.uploadedFile_1 = uploadedFile_1;
    }

    /**
     * get archivo 2
     *
     * @return archivo 2
     */
    public Part getUploadedFile_2() {
        return uploadedFile_2;
    }

    /**
     * set
     *
     * @param uploadedFile_2
     */
    public void setUploadedFile_2(Part uploadedFile_2) {
        this.uploadedFile_2 = uploadedFile_2;
    }

    /**
     * get archivo 2
     *
     * @return archivo 2
     */
    public Part getUploadedFile_3() {
        return uploadedFile_3;
    }

    /**
     * set
     *
     * @param uploadedFile_3
     */
    public void setUploadedFile_3(Part uploadedFile_3) {
        this.uploadedFile_3 = uploadedFile_3;
    }

    /**
     * get archivo 2
     *
     * @return archivo 2
     */
    public Part getUploadedFile_4() {
        return uploadedFile_4;
    }

    /**
     * set
     *
     * @param uploadedFile_4
     */
    public void setUploadedFile_4(Part uploadedFile_4) {
        this.uploadedFile_4 = uploadedFile_4;
    }

    /**
     * get archivo 2
     *
     * @return archivo 2
     */
    public Part getUploadedFile_5() {
        return uploadedFile_5;
    }

    /**
     * set
     *
     * @param uploadedFile_5
     */
    public void setUploadedFile_5(Part uploadedFile_5) {
        this.uploadedFile_5 = uploadedFile_5;
    }

    private void desactivarCargaDeArchivos() {
        switch (numArchivosCargados) {
            case 5:
                disable.set(4, Boolean.TRUE);
            case 4:
                disable.set(3, Boolean.TRUE);
            case 3:
                disable.set(2, Boolean.TRUE);
            case 2:
                disable.set(1, Boolean.TRUE);
            case 1:
                disable.set(0, Boolean.TRUE);
                break;
            default:
                disable.set(4, Boolean.FALSE);
                disable.set(3, Boolean.FALSE);
                disable.set(2, Boolean.FALSE);
                disable.set(1, Boolean.FALSE);
                disable.set(0, Boolean.FALSE);
        }
    }

    /**
     * obtiene la lista de desactivados
     *
     * @return la lista
     */
    public List<Boolean> getDisable() {
        return disable;
    }

    /**
     * setea la lista de desactivados
     *
     * @param disable la lista
     */
    public void setDisable(List<Boolean> disable) {
        this.disable = disable;
    }

}
