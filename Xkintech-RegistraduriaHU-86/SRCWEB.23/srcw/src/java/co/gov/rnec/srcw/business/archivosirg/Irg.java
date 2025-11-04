/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.archivosirg;
import co.gov.rnec.srcw.model.TipoOficinaIRG;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;

/**
 * <p>Clase control para el formulario de generación de archivos IRG.</p>
 * @author william
 */
@ManagedBean
@SessionScoped
public class Irg extends AbstractCtrl {
    /** Lista de tipos de oficina a presentar al usuario. */  
    private List<String> tipoOficinaSeleccionado;
    
    /** Listado de los tipos de oficina a usar. */
    private List<TipoOficinaIRG> tiposOficinasIRG;
    
    /** Fecha inicial de generación de archivos. */ 
    private Date fechaentrada;
    
    /** Fecha final de generación de archivos. */
    private Date fechafinal;
    
    /** Instancia de clase procedimiento. */
    private Procedimiento procedimiento;
    
    /** 
     * <p>Captura la fecha actual que se usara en el rango de fechas de 
     * generación del archivo e inicializa el paquete de mensajes.</p>
     */
    @PostConstruct
    private void buildCtrl() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -1);
        
        this.fechafinal = cal.getTime();
        this.fechaentrada = cal.getTime();
        
        tiposOficinasIRG = new ArrayList<TipoOficinaIRG>();
        tiposOficinasIRG.add(new TipoOficinaIRG(0, super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "irg.label.tipo0")));
        tiposOficinasIRG.add(new TipoOficinaIRG(3, super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "irg.label.tipo3")));
        tiposOficinasIRG.add(new TipoOficinaIRG(4, super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "irg.label.tipo4")));
        tiposOficinasIRG.add(new TipoOficinaIRG(2, super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "irg.label.tipo2")));
        tiposOficinasIRG.add(new TipoOficinaIRG(1, super.getMessageFormat(AbstractCtrl.MENSAJES_GLOBALES, "irg.label.tipo1")));
        
        this.tipoOficinaSeleccionado = null;
    }
    
    /**
     * <p>Retorna el listado de los tipos de oficina a mostrar al usuario.</p>
     * 
     * @return {@link #tiposOficinasIRG}.
     */
    public List<TipoOficinaIRG> getTiposOficinasIRG() {
        return tiposOficinasIRG;
    }
    
    /**
     * <p>Obtiene lista de oficinas seleccionadas de pantalla.</p>
     * @return {@link #tipoOficinaSeleccionado}.
     */
    public List<String> getTipoOficinaSeleccionado() {
        return tipoOficinaSeleccionado;
    }
    
    /**
     * <p>Retorna el listado de oficinas seleccionadas.</p>
     * 
     * @param tipoOficinaSeleccionado lista de oficinas seleccionadas por el usuario.
     */
    public void setTipoOficinaSeleccionado(List<String> tipoOficinaSeleccionado) {
        this.tipoOficinaSeleccionado = tipoOficinaSeleccionado;
    }
    
    /**
     * <p>Retorna la fecha final del rango de fechas de generación del archivo.</p>
     * @return {@link #fechafinal}.
     */
    public Date getFechafinal() {
        return fechafinal;
    }

    /**
     * <p>Establece la fecha final del rango de fechas de generación del archivo.</p>
     * @param fechafinal fecha final seleccionada por el usuario.
     */
    public void setFechafinal(Date fechafinal) {
        this.fechafinal = fechafinal;
    }
    
    /**
     * <p>Retorna la fecha inicial del rango de fechas de generación del archivo.</p>
     * @return {@link #fechaentrada}.
     */  
    public Date getFechaentrada() {
        return fechaentrada;
    }
    
    /**
     * <p>Establece la fecha inicial del rango de fechas de generación del archivo.</p>
     * @param fechaentrada fecha inicial seleccionada por el usuario.
     */
    public void setFechaentrada(Date fechaentrada) {
        this.fechaentrada = fechaentrada;
    }
    
    /**
     * <p>Retorna la fecha actual.</p>
     * @return fecha actual del servidor.
     */
    public Date getFechaActual() {
        return new Date();
    }
    
    /**
     * <p>Genera los archivos IRG de las oficinas seleccionadas.</p>
     * <p>Valida que:</p>
     * <ul>
     * <li>la fecha inicial sea menor a fecha final,</li>
     * <li>el intervalo sea de 31 días.</li>
     * </ul>
    */
    public void genera() {
        /*
         * Validar que que fecha inicial  sea menor a fecha de entrada
         */
        if (fechaentrada.equals(fechafinal) || fechafinal.after(fechaentrada)){
            Calendar c = Calendar.getInstance();
             /*
              * validar rango sea menor a  un mes
              */
            c.setTime(fechaentrada);
            c.add(Calendar.MONTH, 1);
            
            if (fechaentrada.equals(fechafinal) || c.getTime().equals(fechafinal) || c.getTime().after(fechafinal)) {
                procedimiento = new Procedimiento();
                
                boolean procesoEjecutado;
                String msg;
                
                for(String s: this.tipoOficinaSeleccionado) {
                    // ejecuta instancia del procedimiento  almacenado
                    procesoEjecutado = procedimiento.generararchivos(Integer.parseInt(s), fechaentrada, fechafinal, getIpClient(), getUserLogin());
                    
                    if (!procesoEjecutado) {
                        for (TipoOficinaIRG t: this.tiposOficinasIRG) {
                            if (s.equals(String.valueOf(t.getCodTipoOficina()))) {
                                msg = procedimiento.getMsError();
                                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "irg.error.procedimiento", FacesMessage.SEVERITY_ERROR,
                                        t.getDescripcion(), msg);
                                
                                break;
                            }
                        }
                    }
                }
                
                Calendar cal = Calendar.getInstance();
                cal.add(Calendar.DATE, -1);
                
                this.fechafinal = cal.getTime();
                this.fechaentrada = cal.getTime();
                this.tipoOficinaSeleccionado = null;
                
                //mensaje.
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "irg.proceso.terminado", FacesMessage.SEVERITY_INFO);
            } else {
                // valida los 31 días mes
                super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "irg.error.periodo", FacesMessage.SEVERITY_ERROR);
            }
        } else {
            // mensaje valida  si fecha inicial es menor que la fecha final
            super.addMessage(null, AbstractCtrl.MENSAJES_GLOBALES, "irg.error.orden", FacesMessage.SEVERITY_ERROR);
        } 
    }
}