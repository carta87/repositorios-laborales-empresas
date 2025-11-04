/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.certificados;

import java.io.Serializable;
import java.util.Date;


/**
 * Registros consultados en solicitud de certificados
 *
 * @author Leonardo Herrera Rojas
 */
public class ConsultaRegistros implements Cloneable, Serializable {

    private Integer id;
    private String serial;
    private Date fechaInscripcion;
    private String nombre;
    private String numDocRCN;
    private String oficinaRegistro;

    public ConsultaRegistros() {
    }

    public ConsultaRegistros(Integer id, String serial, Date fechaInscripcion, String nombre) {
        this.id = id;
        this.serial = serial;
        this.fechaInscripcion = fechaInscripcion;
        this.nombre = nombre;
    }

    public Integer getId() {
        return id;
    }

    public String getSerial() {
        return serial;
    }

    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }

    public String getNombre() {
        return nombre;
    }

    public String getNumDocRCN() {
        return numDocRCN;
    }

    public String getOficinaRegistro() {
        return oficinaRegistro;
    }

    
    public void setId(Integer id) {
        this.id = id;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public void setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setNumDocRCN(String numDocRCN) {
        this.numDocRCN = numDocRCN;
    }

    public void setOficinaRegistro(String oficinaRegistro) {
        this.oficinaRegistro = oficinaRegistro;
    }
    
    
}
