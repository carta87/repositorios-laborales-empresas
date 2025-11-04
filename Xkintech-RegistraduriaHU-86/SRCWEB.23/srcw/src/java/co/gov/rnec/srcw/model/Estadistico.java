/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import co.gov.rnec.srcw.business.reporte.UtilidadesFecha;
import java.io.Serializable;
import java.util.Date;

/**
 * 
 * @author Cristian Chaparro A.
 */
public final class Estadistico  implements Serializable,Comparable<Estadistico>
{
 
    /** Nombre de la entidad. */
    private String  nombreEntidad;
    /** Código de la entidad. */
    private int codigo;
    /** Tipo de Entidad puede ser publica o privada. */
    private String tipoEntidad;
    
    /** Número de consultas. */
    private int numeroConsultas=0;
    
    /**Número de registros consultads. */
    private int numeroRegistrosConsultados=0;
    
    /**Número de registros no encontrados. */
    private int numeroRegistrosNoEncontrados=0;
    /**Número de registros  encontrados. */
    
    private int numeroRegistrosEncontrados=0;
    /**Tipo de consulta:CC,TI,RC(hace referencia al campo tipoConsulta   
     * de la tabla estadisticoConsultaConvenio ANI). */
    private String tipoConsulta;
    
    /**Clase de consulta: Documento,Nombre. */
    private String claseConsulta;
    
    /** Mes y año. */
    private Date periodo;
    /**Fehca hecha string. */
    private String fecha;
    
    /**Año en el que se ha emitido el estadistico. */
    private int ano;
    /**Mes en el que se ha emitido el estadistico. */
    private String mes;
    
    private boolean nulo;
    
    public Estadistico(){}
    
    public Estadistico(String nombre,int codigo,String tipoEntidad,String tipoConsulta, String claseConsulta){
        this.nombreEntidad = nombre;
        this.codigo = codigo;
        this.tipoConsulta = tipoConsulta;
        this.claseConsulta = claseConsulta;
        this.tipoEntidad= tipoEntidad;
        this.buildMesAno();
    }

    /**
     * @return the nombreEntidad
     */
    public String getNombreEntidad() {
        return nombreEntidad;
    }

    /**
     * @param nombreEntidad the nombreEntidad to set
     */
    public void setNombreEntidad(String nombreEntidad) {
        this.nombreEntidad = nombreEntidad;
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
     * @return the numeroConsultas
     */
    public int getNumeroConsultas() {
        return numeroConsultas;
    }

    /**
     * @param numeroConsultas the numeroConsultas to set
     */
    public void setNumeroConsultas(int numeroConsultas) {
        this.numeroConsultas = numeroConsultas;
    }

    /**
     * @return the numeroRegistrosConsultados
     */
    public int getNumeroRegistrosConsultados() {
        return numeroRegistrosConsultados;
    }

    /**
     * @param numeroRegistrosConsultados the numeroRegistrosConsultados to set
     */
    public void setNumeroRegistrosConsultados(int numeroRegistrosConsultados) {
        this.numeroRegistrosConsultados = numeroRegistrosConsultados;
    }

    /**
     * @return the numeroRegistrosNoEncontrados
     */
    public int getNumeroRegistrosNoEncontrados() {
        return numeroRegistrosNoEncontrados;
    }

    /**
     * @param numeroRegistrosNoEncontrados the numeroRegistrosNoEncontrados to set
     */
    public void setNumeroRegistrosNoEncontrados(int numeroRegistrosNoEncontrados) {
        this.numeroRegistrosNoEncontrados = numeroRegistrosNoEncontrados;
    }

    /**
     * @return the tipoConsulta
     */
    public String getTipoConsulta() {
        return tipoConsulta;
    }

    /**
     * @param tipoConsulta the tipoConsulta to set
     */
    public void setTipoConsulta(String tipoConsulta) {
        this.tipoConsulta = tipoConsulta;
    }

    /**
     * @return the claseConsulta
     */
    public String getClaseConsulta() {
        return claseConsulta;
    }

    /**
     * @param claseConsulta the claseConsulta to set
     */
    public void setClaseConsulta(String claseConsulta) {
        this.claseConsulta = claseConsulta;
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
        this.buildMesAno();
        
    }
    /**Forma el período legible al usuario. */
    public void buildMesAno(){
        this.setMes(UtilidadesFecha.getInstacia().getNombreMes(this.periodo));
        this.setAno(UtilidadesFecha.getInstacia().getAno(this. periodo));
        this.fecha = this.mes.toUpperCase() +"/"+ this.ano;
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
     * @return the numeroRegistrosEncontrados
     */
    public int getNumeroRegistrosEncontrados() {
        return numeroRegistrosEncontrados;
    }

    /**
     * @param numeroRegistrosEncontrados the numeroRegistrosEncontrados to set
     */
    public void setNumeroRegistrosEncontrados(int numeroRegistrosEncontrados) {
        this.numeroRegistrosEncontrados = numeroRegistrosEncontrados;
    }

    /**
     * @return the ano
     */
    public int getAno() {
        return ano;
    }

    /**
     * @param ano the ano to set
     */
    public void setAno(int ano) {
        this.ano = ano;
    }

    /**
     * @return the mes
     */
    public String getMes() {
        return mes;
    }

    /**
     * @param mes the mes to set
     */
    public void setMes(String mes) {
        this.mes = mes;
    }

    @Override
    public int compareTo(Estadistico t) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    /**
     * @return the fecha
     */
    public String getFecha() {
        return fecha;
    }

    /**
     * @param fecha the fecha to set
     */
    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    /**
     * @return the nulo
     */
    public boolean isNulo() {
        return nulo;
    }

    /**
     * @param nulo the nulo to set
     */
    public void setNulo(boolean nulo) {
        this.nulo = nulo;
    }
    
}
