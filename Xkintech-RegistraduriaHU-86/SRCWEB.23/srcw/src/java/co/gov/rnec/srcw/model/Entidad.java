/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.io.Serializable;
import java.util.Date;

/**
 *
 * @author Cristian Camilo Chaparro A.
 */
public class Entidad  implements Cloneable,Serializable,Comparable<Entidad> {
    /** Nombre de la entidad. */
    private String nombre;
    /** Código de la entidad. */
    private int codigo;
    
    private int convenio;
    
    private String tipoEntidad;
    private Date periodo;
    
    public Entidad(){}
    
    public Entidad(String nombre, int codigo){
        this.nombre = nombre;
        this.codigo = codigo;
    }
    public Entidad(String nombre, int codigo, int convenio){
        this.nombre = nombre;
        this.codigo = codigo;
        this.convenio = convenio;
    }

    /**
     * @return the nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * @param nombre the nombre to set
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * @return the codigo
     */
    public int getCodigo() {
        return codigo;
    }

    /**
     * @param codigo the codigo to set
     */
    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    /**
     * @return the convenio
     */
    public int getConvenio() {
        return convenio;
    }

    /**
     * @param convenio the convenio to set
     */
    public void setConvenio(int convenio) {
        this.convenio = convenio;
    }

    @Override
    public int compareTo(Entidad t) { 
        if(this.nombre.compareToIgnoreCase(t.nombre)==0)
            return 0;
        if(this.nombre.compareToIgnoreCase(t.nombre)<0)
            return -1;
        return 1;
    }
    
    @Override
    public Object clone() {
       Entidad cloned = null;
       try{
          cloned = (Entidad)super.clone();
       }
       catch(CloneNotSupportedException e){
           return null;
       }
       return cloned;
    }

    /**
     * @return the tipoEntidad
     */
    public String getTipoEntidad() {
        return tipoEntidad;
    }

    /**
     * @param tipoEntidad the tipoEntidad to set
     */
    public void setTipoEntidad(String tipoEntidad) {
        this.tipoEntidad = tipoEntidad;
    }

    /**
     * @return the periodo
     */
    public Date getPeriodo() {
        return periodo;
    }

    /**
     * @param periodo the periodo to set
     */
    public void setPeriodo(Date periodo) {
        this.periodo = periodo;
    }
}
