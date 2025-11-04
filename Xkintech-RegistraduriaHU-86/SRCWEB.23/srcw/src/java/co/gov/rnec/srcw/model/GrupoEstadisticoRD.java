/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import java.util.List;

/**
 *
 * @author Cristian Camilo Chaparro Africano.
 */
public class GrupoEstadisticoRD 
{
    private String departamento = "";
    private String municipio = "";
    private String tipoEntidad;
    private String entidad = "";
    private String mes;
    
    private EstadisticoRDReporte sinInformacion;
    private EstadisticoRDReporte cedula;
    private EstadisticoRDReporte total;
    

    public   GrupoEstadisticoRD(){
        
    }
    
    public GrupoEstadisticoRD( String departamento, String municipio, 
            String tipoEntidad, String entiad){
        this.departamento = departamento;
        this.municipio = municipio;
        this.entidad = entiad;
        this.tipoEntidad = tipoEntidad;
                
    } 

    /**
     * @return the departamento
     */
    public String getDepartamento() {
        return departamento;
    }

    /**
     * @param departamento the departamento to set
     */
    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    /**
     * @return the municipio
     */
    public String getMunicipio() {
        return municipio;
    }

    /**
     * @param municipio the municipio to set
     */
    public void setMunicipio(String municipio) {
        this.municipio = municipio;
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
     * @return the entidad
     */
    public String getEntidad() {
        return entidad;
    }

    /**
     * @param entidad the entidad to set
     */
    public void setEntidad(String entidad) {
        this.entidad = entidad;
    }

    
}
