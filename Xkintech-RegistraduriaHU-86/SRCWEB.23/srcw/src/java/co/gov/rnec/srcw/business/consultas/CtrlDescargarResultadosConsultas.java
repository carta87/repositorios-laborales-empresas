/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.consultas;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ArchivoConvenio;
import co.gov.rnec.srcw.model.ani.Convenio;
import co.gov.rnec.srcw.model.ani.Conveniousuario;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.Serializable;
import java.text.DateFormat;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

/**
 * <p>Modificación:</p>
 * <ul>
 * <li>Se realizan ajustes por revisión de código.</li>
 * </ul>
 * <p>María Paredes 23/08/2018.</p>
 * 
 * 
 * @author jOhAn CaMiLo
 */
@ManagedBean
@ViewScoped
public class CtrlDescargarResultadosConsultas extends AbstractCtrl implements Serializable{

    /**  Objeto {@link co.gov.rnec.srcw.model.ArchivoConvenio} con la información del archivo el cual quiere descargar el usuario. */
    private ArchivoConvenio archivoConvenio;   
    
    /** JpaGenericController de la tabla ArchivoConvenio del model de sircani.*/
    private JpaGenericController<ArchivoConvenio> dao;
    
    /** Especifica el nombre que se le va a dar al archivo de consultas que se va a descargar.*/
    private String nombreArchivoDescarga;
    
    /** Especifica la ruta física temporal donde está el archivo de consultas
     * comprimido que se va a descargar .*/
    private String rutaDescarga;
    
    /** Arreglo utilizado para listar los nombres de los archivos del campo nombreArchivo 
     * de la tabla archivoconvenio.*/
    private ArrayList<String> nombresArchivos; 
    
    /** Tipo de contenido del archivo a descargar, utilizada para pasarle el file
     * al componente de descarga.*/
    private String contentType;
    
    /** Especifica el ID del convenio al que está relacionado el usuario.*/
    //private String idConvenio;
    private boolean activarBotonos;
    
    /** Indica si se tiene o no al menos un archivo para descargar. */
    private boolean descargarArchivo;
        
    /** Constructor.*/    
    public CtrlDescargarResultadosConsultas() {       
        dao=new JpaGenericController<ArchivoConvenio>(ArchivoConvenio.class);
        if (!validarConvenioUsuario()) {
            this.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "descargar.resultados.consultas.error.convenio", FacesMessage.SEVERITY_INFO);
        }
        
        descargarArchivo = false;
    }
    
    /**
     * <p>Busca y lista los registros que hayan sido cargados por el actor,
     *    que se encuentren procesados y aún no hayan sido descargados,
     *    existentes en las rutas físicas.</p>
     */
    public ArrayList<String> getListaArchivosConvenio(){        
        if (validarConvenioUsuario()) {
            
            String rutaArchivo = crearRutaArchivo(); 
            nombresArchivos= new ArrayList();
            ArrayList<String> lista = new ArrayList();
            String a =this.getUserLogin();
            String b = PropertyGetter.getConfigProperty("ESTADO_ARCHIVO_PROCESADO");
            List<ArchivoConvenio> archivos = dao.findQuery("ArchivoConvenio.findByConsultaArchivos", new String[]{"estado", "usuarioCargue"}, PropertyGetter.getConfigProperty("ESTADO_ARCHIVO_PROCESADO"), this.getUserLogin());
            for (ArchivoConvenio registro : archivos) {
                String[] nombreArchivo = registro.getNombreArchivo().replace(".",",").split(",");
                File nombreArchivoCompleto = new File (rutaArchivo + nombreArchivo[0] + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_PROCESADO")+"."+ nombreArchivo[1]);
                if (registro.getArchivoInexistentes()!= null && !registro.getArchivoInexistentes().isEmpty()){
                File file = new File(rutaArchivo + registro.getArchivoInexistentes());
                    if (file.exists()) {
                        lista.add(registro.getArchivoInexistentes());
                    }
                }
                if (registro.getArchivoEncontrados()!= null && !registro.getArchivoEncontrados().isEmpty()){
                for (String item : registro.getArchivoEncontrados().split(";")) {                    
                    File file = new File(rutaArchivo + item);
                        if (file.exists()) {
                            lista.add(item);
                        }
                    }
                }
                if (nombreArchivoCompleto.exists()){
                    nombresArchivos.add(registro.getNombreArchivo());
                }     
            }
            if (lista.size() > 0){
                    activarBotonos = true;
                } else{
                    activarBotonos = false;
                }            
            return lista;
        }else{return null;}
    }
    
    /**
     * <p>Busca los archivos listados en sus rutas físicas creando un archivo comprimido 
     * temporal para luego ser descargado por el usuario, actualiza los nombres de los 
     * archivos y por ultimo borra el archivo temporal antes creado .</p>
     */    
    public void descargarArchivo() {
        try {
            Date fecha = new Date();
            DateFormat formatoFecha = new SimpleDateFormat("dd_MM_yyyy");
            String fechaConFormato = formatoFecha.format(fecha);
            String rutaArchivo = crearRutaArchivo();
            nombreArchivoDescarga = PropertyGetter.getConfigProperty("NOMBRE_ARCHIVO_DESCARGADO") + "_" + fechaConFormato + ".zip";
            String rutaArchivoDescarga = rutaArchivo + nombreArchivoDescarga;

            ArrayList<String> listaArchivosDescarga = getListaArchivosConvenio();
            ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(rutaArchivoDescarga));
            for (int i = 0; i < listaArchivosDescarga.size(); i++) {
                byte[] b = new byte[1024];
                int count;
                zip.putNextEntry(new ZipEntry(listaArchivosDescarga.get(i)));
                File file = new File(rutaArchivo + listaArchivosDescarga.get(i));
                FileInputStream fis = new FileInputStream(file);
                while ((count = fis.read(b)) > 0) {
                    zip.write(b, 0, count);
                }
                fis.close();
                String[] nombreArchivo = listaArchivosDescarga.get(i).replace(".", ",").split(",");
                boolean renombar = file.renameTo(new File(rutaArchivo + nombreArchivo[0] + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_DESCARGADO")+"." + nombreArchivo[1]));
                
                if(!renombar){
                    Logger.getLogger("Renombrar archivo: " +renombar);
                }
            }

            zip.close();
            
            rutaDescarga = rutaArchivoDescarga;
            contentType = FacesContext.getCurrentInstance().getExternalContext().getMimeType(rutaDescarga);
            
            for (int i = 0; i < nombresArchivos.size(); i++) {

                String[] archivo = nombresArchivos.get(i).replace(".", ",").split(",");
                File fileNombreArchivo = new File(rutaArchivo + archivo[0] + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_PROCESADO")+"." + archivo[1]);
                String[] renameArchivo = nombresArchivos.get(i).replace(".", ",").split(",");
                boolean renombar = fileNombreArchivo.renameTo(new File(rutaArchivo + renameArchivo[0] + PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_DESCARGADO")+"." + renameArchivo[1]));
                
                if(!renombar){
                    Logger.getLogger("Renombrar archivo: " +renombar);
                }                
                
                archivoConvenio = dao.find("ArchivoConvenio.findByNombreArchivo",new String[]{"nombreArchivo"} , nombresArchivos.get(i));
                archivoConvenio.setEstado(PropertyGetter.getConfigProperty("ESTADO_ARCHIVO_DESCARGADO"));                           
                try {
                    dao.edit(archivoConvenio, archivoConvenio.getId());
                } catch (Exception ex) {
                    Logger.getLogger(CtrlDescargarResultadosConsultas.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
            
            descargarArchivo = true;
        } catch (Exception ex) {
            Logger.getLogger(CtrlDescargarResultadosConsultas.class.getName()).log(Level.SEVERE, null, ex);
            this.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "descargar.resultados.consultas.error.descarga", FacesMessage.SEVERITY_ERROR);
            descargarArchivo = false;
        }        
    }
    
    /**
     * <p>Borra el archivo temporal el cual fue creado para realizar la descarga.</p>
     */    
    public void borrarArchivoTempDescarga(){
        
        File fileArchivoDescargado = new File(rutaDescarga);
        boolean borrar = fileArchivoDescargado.delete();
        
        if(!borrar){
            Logger.getLogger("Borrar archivo: " +borrar);
        }
    }
    
    /**
     * <p>Construye la ruta física de los archivos dependiendo el
     * convenio al que pertenece el usuario</p>
     */    
    public String crearRutaArchivo() {
        //String rutaArchivo;
        
        String rutaDefinida = PropertyGetter.getConfigProperty("RUTA_DESCARGA_CONSULTAS");
        ANIGenericController<Conveniousuario> daoANI = new ANIGenericController<Conveniousuario>(Conveniousuario.class);
        Conveniousuario idConvenio = daoANI.find("Conveniousuario.findByUSRId",new String[]{"uSRId"},this.getUserLogin());
        
        ANIGenericController<Convenio> daoANIconvenio = new ANIGenericController<Convenio>(Convenio.class);
        Convenio convenio = daoANIconvenio.find(idConvenio.getConveniousuarioPK().getCONVId());        
        String codigoEntidad = crearComplementoCodigo(String.valueOf(convenio.getENTCId()), PropertyGetter.getConfigProperty("LONGITUD_CODIGO_ENTIDAD"));
        String codigoConvenio = crearComplementoCodigo(String.valueOf(convenio.getCONVId()), PropertyGetter.getConfigProperty("LONGITUD_CODIGO_CONVENIO"));
        String rutaArchivo = rutaDefinida + convenio.getENTCTipoEntidad() + "_" + codigoEntidad + "/" + codigoConvenio + "/" ;
                
    return rutaArchivo;
}
    
    /**
     * <p>Complementa los códigos según su longitud de la base de datos
     * y lo retorna a la creación de la ruta física de los archivos</p>
     */     
    public String crearComplementoCodigo(String codigo,String digitos){
        
        Integer longitud =  Integer.valueOf(digitos) - codigo.length();
        String complemento = "";
        
        for (int i = 0; i < longitud; i++) {          
          complemento = complemento + "0";
        }
        
        codigo = complemento + codigo;
        
        return codigo;
    }
    
    /**
     * <p>Busca si el usuario pertenece a un convenio en la tabla conveniousuario.</p>
     */    
    public boolean validarConvenioUsuario(){
        
        ANIGenericController<Conveniousuario> daoANI = new ANIGenericController<Conveniousuario>(Conveniousuario.class);
        Conveniousuario convenioUsuario = daoANI.find("Conveniousuario.findByUSRId",new String[]{"uSRId"},this.getUserLogin()); 
        if (convenioUsuario == null){
            activarBotonos = false;
            return false;
        }else{
            activarBotonos = true;
            return true;
        }        
    }
    
    /**
     * <p>Retorna el file para que el componente de PrimeFaces lo descargue al equipo local .</p>
     */
    public StreamedContent getFile() throws FileNotFoundException {
        if (descargarArchivo) {
            ResourceBundle mensajes;
            String idioma = (String) super.getFromSession("language");
            
            if (idioma == null || idioma.isEmpty()) {
                idioma = PropertyGetter.getConfigProperty("IDIOMA_BASE");
            }
            
            Locale currentLocale = new Locale(idioma);
            mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
            
            ExternalContext externalContext = FacesContext.getCurrentInstance().getExternalContext();
            Map<String, Object> sessionMap = externalContext.getSessionMap();
            sessionMap.put("mensaje", mensajes.getString("descargar.resultados.consultas.mensaje.descaragaExitosa"));
            
            return new DefaultStreamedContent(new FileInputStream(rutaDescarga), contentType, nombreArchivoDescarga);
        } else {
            return null;
        }
    }
    
    /**
     * <p>Retorna un objeto de tipo archivo.</p>
     */    
    public ArchivoConvenio getArchivoConvenio() {
        return archivoConvenio;
    }
    
    /**
     * <p>Establece un objeto de tipo archivo.</p>
     */
    public void setArchivoConvenio(ArchivoConvenio archivoConvenio) {
        this.archivoConvenio = archivoConvenio;
    }   

    /**
     * <p>Retorna si se debe activar los botones o no.</p>
     */    
    public boolean isActivarBotonos() {
        return activarBotonos;
    }
    
    /**
     * <p>Establece si los botones  deben estar activos o no.</p>
     */
    public void setActivarBotonos(boolean activarBotonos) {
        this.activarBotonos = activarBotonos;
    }
}
