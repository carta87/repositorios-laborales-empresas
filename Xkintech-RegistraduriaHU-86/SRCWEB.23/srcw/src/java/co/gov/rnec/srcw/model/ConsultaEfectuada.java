/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.model;

import co.gov.rnec.srcw.business.reporte.UtilidadesFecha;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 *
 * @author Cristian Camilo Chaparro A.
 */

public class ConsultaEfectuada implements Serializable,Comparable<ConsultaEfectuada>
{
    
    /**Perido en el que filtrada la consulta. */
    private Date periodo;
    
    /**Nombre del archivo . */

    private String nombreArchivo = "";
    
    
    /**Nombre de la entidad. */
    private String  nombreEntidad = "";
    /**Código de convenio de la entidad. */
    private int convenioEntidad = 0;
    
    /**Código de la entidad. */
    private int codigoEntidad;
    
    /**Usuario que realiza. */
    private String usuario = "";
    
    /**Tipo de consulta a la cual hace referente el convenio consultado. */
    private String tipoConsulta = "";
    
    /**Tablas que fueron cunsultadas. */
    private String tablasConsulta = "";
    
    /**Clase de consulta a la cual hace referente el convenio consultado. */
    private String claseConsulta = "";
    
    /**Número de registros. */
    private int numeroRegistros = 0;
    
    /**Total de registros encontrados por entidad y conveio. */
    private int totalRegistrosEncontrados = 0;
    
     /**Total de registros NO encontrados por entidad y conveio. */
    private int totalRegistrosNoEncontrados = 0;
    
    /**Archivos Encontrados. */
    private List archivosEncontrados ;
    
    /**Archivos no encontrados. */
    private String archivosNoEncontrados = "";
    
    private String fecha ="";

    public ConsultaEfectuada(){}
    public ConsultaEfectuada(int codigo,String nombreEntidad, int convenio){
        this.nombreEntidad=nombreEntidad;
        this.convenioEntidad=convenio;
        this.codigoEntidad = codigo;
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
     * @return the convenioEntidad
     */
    public int getConvenioEntidad() {
        return convenioEntidad;
    }

    /**
     * @param convenioEntidad the convenioEntidad to set
     */
    public void setConvenioEntidad(int convenioEntidad) {
        this.convenioEntidad = convenioEntidad;
    }

    /**
     * @return the usuario
     */
    public String getUsuario() {
        return usuario;
    }

    /**
     * @param usuario the usuario to set
     */
    public void setUsuario(String usuario) {
        this.usuario = usuario;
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
     * @return the tablasConsulta
     */
    public String getTablasConsulta() {
        return tablasConsulta;
    }

    /**
     * @param tablasConsulta the tablasConsulta to set
     */
    public void setTablasConsulta(String tablasConsulta) {
        this.tablasConsulta = tablasConsulta;
    }

    /**
     * @return the numeroRegistros
     */
    public int getNumeroRegistros() {
        return numeroRegistros;
    }

    /**
     * @param numeroRegistros the numeroRegistros to set
     */
    public void setNumeroRegistros(int numeroRegistros) {
        this.numeroRegistros = numeroRegistros;
    }

    /**
     * @return the totalRegistrosEncontrados
     */
    public int getTotalRegistrosEncontrados() {
        return totalRegistrosEncontrados;
    }

    /**
     * @param totalRegistrosEncontrados the totalRegistrosEncontrados to set
     */
    public void setTotalRegistrosEncontrados(int totalRegistrosEncontrados) {
        this.totalRegistrosEncontrados = totalRegistrosEncontrados;
    }

    /**
     * @return the totalRegistrosNoEncontrados
     */
    public int getTotalRegistrosNoEncontrados() {
        return totalRegistrosNoEncontrados;
    }

    /**
     * @param totalRegistrosNoEncontrados the totalRegistrosNoEncontrados to set
     */
    public void setTotalRegistrosNoEncontrados(int totalRegistrosNoEncontrados) {
        this.totalRegistrosNoEncontrados = totalRegistrosNoEncontrados;
    }

    /**
     * @return the archivosEncontrados
     */
    public List  getArchivosEncontrados() {
        return archivosEncontrados;
    }

    /**
     * @param archivosEncontrados the archivosEncontrados to set
     */
    public void setArchivosEncontrados(List archivosEncontrados) {
        this.archivosEncontrados = archivosEncontrados;
    }

    /**
     * @return the archivosNoEncontrados
     */
    public String getArchivosNoEncontrados() {
        return archivosNoEncontrados;
    }

    /**
     * @param archivosNoEncontrados the archivosNoEncontrados to set
     */
    public void setArchivosNoEncontrados(String archivosNoEncontrados) {
        this.archivosNoEncontrados = archivosNoEncontrados;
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
        this.fecha = UtilidadesFecha.getInstacia().getNombreMes(periodo);
        this.fecha+="-"+UtilidadesFecha.getInstacia().getAno(periodo);
        this.periodo = periodo;
    }

    /**
     * @return the nombreArchivo
     */
    public String getNombreArchivo() {
        return nombreArchivo;
    }

    /**
     * @param nombreArchivo the nombreArchivo to set
     */
    public void setNombreArchivo(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }
    /**Metodo para comparar por nombre de entidad, si se desea
     * ordenar ua Lista(Collection)de Tipo ConsultaEfectuada.
     * @param t
     * @return 
     */
    @Override
    public int compareTo(ConsultaEfectuada t) {
        if(this.nombreEntidad.compareToIgnoreCase(t.nombreEntidad)==0)
            return 0;
        if(this.nombreEntidad.compareToIgnoreCase(t.nombreEntidad)<0)
            return -1;     
        return 1;
    }

    /**
     * @return the codigoEntidad
     */
    public int getCodigoEntidad() {
        return codigoEntidad;
    }

    /**
     * @param codigoEntidad the codigoEntidad to set
     */
    public void setCodigoEntidad(int codigoEntidad) {
        this.codigoEntidad = codigoEntidad;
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
}
