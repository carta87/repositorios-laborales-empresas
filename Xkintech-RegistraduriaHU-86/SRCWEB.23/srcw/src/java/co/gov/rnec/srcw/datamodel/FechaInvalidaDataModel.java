/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.datamodel;

import co.gov.rnec.srcw.model.Observaciones;
import java.io.Serializable;
import java.util.Date;

/**
 * El presente modelo de datos se crea con el fin de realizar un convertidor
 * genérico para los campos de fecha, de modo tal que permita definir si una
 * fecha ingresada es válida o no y asignar las observaciones pertinentes
 *
 * @author Sergio
 */
public class FechaInvalidaDataModel implements Serializable{

    private static final long serialVersionUID = 110000100L;
    
    /**
     * Documentación de variables en los accesores y mutadores
     *
     */
    private Observaciones observacion;
    private String fechaString;
    private Date fechaDate;

    /**
     * Este atributo se emplea para asignar una observación según se requiera
     *
     * @return La observación a asignar
     */
    public Observaciones getObservacion() {
        return observacion;
    }

    /**
     * Este atributo se emplea para asignar una observación según se requiera
     *
     * @param observacion La observación a asignar
     */
    public void setObservacion(Observaciones observacion) {
        this.observacion = observacion;
    }

    /**
     * Mediante este atributo se asigna el valor en cadena String ingresado por
     * el usuario
     *
     * @return El valor ingresado por el usuario
     */
    public String getFechaString() {
        return fechaString;
    }

    /**
     * Mediante este atributo se asigna el valor en cadena String ingresado por
     * el usuario
     *
     * @param fechaString
     */
    public void setFechaString(String fechaString) {
        this.fechaString = fechaString;
    }

    /**
     * En esta variable se guarda el valor como tipo <code>Date</code> cuando
     * sea posible, es decir, cuando lo que ingresó el usuario sea correcto
     *
     * @return El valor ingresado en formato <code>Date</code>
     */
    public Date getFechaDate() {
        return fechaDate;
    }

    /**
     * En esta variable se guarda el valor como tipo <code>Date</code> cuando
     * sea posible, es decir, cuando lo que ingresó el usuario sea correcto
     *
     * @param fechaDate El valor ingresado en formato <code>Date</code>
     */
    public void setFechaDate(Date fechaDate) {
        this.fechaDate = fechaDate;
    }

    /**
     * Se implementa este método para simplificar el convertidor
     * @return La representación <code>String</code> del objeto, la cual es la 
     * fecha en formato texto
     */
    @Override
    public String toString() {
        if (fechaString != null) {
            return fechaString;
        } else {
            return null;
        }
    }

    /**
     * Implementación del método de la interfaz <code>Serializable</code>
     * @return El <i>HashCode</i> generado
     */
    @Override
    public int hashCode() {
        int hash = 5;
        hash = 47 * hash + (this.observacion != null ? this.observacion.hashCode() : 0);
        hash = 47 * hash + (this.fechaString != null ? this.fechaString.hashCode() : 0);
        hash = 47 * hash + (this.fechaDate != null ? this.fechaDate.hashCode() : 0);
        return hash;
    }

    /**
     * Implementación del método equals para comparar, se compara mediante el 
     * atributo <code>fechaString</code> para efectos de practicidad
     * @param obj El objeto con el cual se va a comparar
     * @return Si el objeto es o no igual a aquel sobre el cual se aplica el método
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final FechaInvalidaDataModel other = (FechaInvalidaDataModel) obj;
        if ((this.fechaString == null) ? (other.fechaString != null) : !this.fechaString.equals(other.fechaString)) {
            return false;
        }
        return true;
    }

}
