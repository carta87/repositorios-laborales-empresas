package co.gov.rnec.srcw.model;



/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

import co.gov.rnec.srcw.business.reporte.UtilidadesFecha;
import java.io.Serializable;
import java.util.Calendar;
import java.util.Date;

/**
 * Clase que se encarga de agrupar los todos los  estadísticos, 
 * Estadísticos por tipo de clase y cada uno respectivamente por 
 * clase de consulta:
 *     documentos y nombres
 * Se crea esta clase para facilidad al mostrar el reporte. 
 * 
 * @author Cristian Camilo Chaparro A.
 */
public final class GrupoEstadistico implements Serializable
{
    /**Estadístico referente a tipo de consulta cc: para Documento. */
    private Estadistico ccDocumento;
    
    /**Estadístico referente a tipo de consulta cc: para nombres. */
    private Estadistico ccNombres;
    
    
    /**Estadístico referente a tipo de consulta ti: para Documento. */
    private Estadistico tiDocumento;
    
    /**Estadístico referente a tipo de consulta ti: para nombres. */
    private Estadistico tiNombres;
    
    /**Estadístico referente a tipo de consulta rc: para Documento. */
    private Estadistico rcDocumento;
    
    /**Estadístico referente a tipo de consulta rc: para nombres. */
    private Estadistico rcNombres;
    
    /**Estadístico referente al total por entidad. */
    private Estadistico totales;
    
    /**Nombre de la entidad agrupada. */
    private String nombreEntidad;
    
    /**Período en el cual fue realizada la consutla. */
    private Date  periodo;
    
    /**Tipo de entidad por la que s agrupada la entidad. */
    private String tipoEntidad;
    
    /**Período en formato String. */
    private String fecha;
    
    /**Permite verificar si la entidad es pública. */
    private boolean esPublica=Boolean.FALSE;
    
      /**Permite verificar si la entidad es privada. */
    private boolean esPrivada=Boolean.FALSE;
   
    /**Número entidades públicas(use solo en sumatorias). */
    private int entidadesPublicas = 0;
    
    /**Número entidades privadas(use solo en sumatorias). */
    private int entidadesPrivadas = 0;
    
    /**IDENTIFICADOR ENTIDAD PÚBLICA. */
    public static final String ENTIDAD_PUBLICA = "PU";
    
    /**IDENTIFICADOR ENTIDAD PRIVADA. */
    public static final String ENTIDAD_PRIVADA = "PR";
    
    
    
    /**Constructor de la clase. 
     * @param ccDoc  Estadistico con respecto a a la tipo consulta CC 
     *               con clase consulta Documento. 
     * @param ccName Estadistico con respecto a a la tipo consulta CC 
     *               con clase consulta Nombres. 
     * @param tiName Estadistico con respecto a a la clase consulta TI con Nombres
     * @param tiDoc  Estadistico con respecto a a la clase consulta TI con Documento
     * @param rcName Estadistico con respecto a a la clase consulta RC con Documento
     * @param rcDoc  Estadistico con respecto a a la clase consulta RC con Nombres
    */
    public GrupoEstadistico( Estadistico ccDoc,Estadistico ccName, 
            Estadistico tiDoc,Estadistico tiName, 
            Estadistico rcDoc,Estadistico rcName)
    {
        
        this.ccDocumento = ccDoc;
        this.ccNombres = ccName;
        
        this.tiDocumento = tiDoc;
        this.tiNombres = tiName;
        
        this.rcDocumento = rcDoc;
        this.rcNombres = rcName;
        
        this.nombreEntidad = this.ccDocumento.getNombreEntidad();
        this.tipoEntidad = this.ccDocumento.getTipoEntidad();
         
        
    }
    /**Determina que tipo de entidad es: pública o privada. 
     */
    public void determinarTipoEntidad()
    {
        if(this.tipoEntidad.equals(ENTIDAD_PUBLICA))
                this.esPublica = Boolean.TRUE;
        if(this.tipoEntidad.equals(ENTIDAD_PRIVADA))
            this.esPrivada =Boolean.TRUE;
    }
    /**Constructor por default donde se crean los estadísticos vacíos. 
     */
    public GrupoEstadistico() {   
            
        this.ccDocumento =  new Estadistico();
        this.ccNombres =  new Estadistico();
        
        this.tiDocumento =  new Estadistico();
        this.tiNombres =  new Estadistico();
        
        this.rcDocumento =  new Estadistico();
        this.rcNombres =  new Estadistico();
        
       this.totales =  new Estadistico();
        
    }

    /**
     * @return Estádistico de tipo consulta:cc con clase 
     *                    consulta DOCUMENTO 
     */
    public Estadistico getCcDocumento() {
        return ccDocumento;
    }

    /**
     * @param ccDocumento Estádistico de tipo consulta:cc con clase 
     *                    consulta DOCUMENTO 
     */
    public void setCcDocumento(Estadistico ccDocumento) {
        this.ccDocumento = ccDocumento;
    }

    /**
     * @return Estádistico de tipo consulta:cc con clase 
     *                    consulta NOMBRES
     */
    public Estadistico getCcNombres() {
        return ccNombres;
    }

    /**
     * @param ccNombres Estádistico de tipo consulta:cc con clase 
     *                    consulta NOMBRES
     */
    public void setCcNombres(Estadistico ccNombres) {
        this.ccNombres = ccNombres;
    }

    /**
     * @return Estádistico de tipo consulta:ti con clase 
     *                    consulta DOCUMENTO
     */
    public Estadistico getTiDocumento() {
        return tiDocumento;
    }

    /**
     * @param tiDocumento Estádistico de tipo consulta:ti con clase 
     *                    consulta DOCUMENTO
     */
    public void setTiDocumento(Estadistico tiDocumento) {
        this.tiDocumento = tiDocumento;
    }

    /**
     * @return Estádistico de tipo consulta:ti con clase 
     *                    consulta NOMBRES
     */
    public Estadistico getTiNombres() {
        return tiNombres;
    }

    /**
     * @param tiNombres Estádistico de tipo consulta:ti con clase 
     *                    consulta NOMBRES
     */
    public void setTiNombres(Estadistico tiNombres) {
        this.tiNombres = tiNombres;
    }

    /**
     * @return Estádistico de tipo consulta:rc con clase 
     *                    consulta DOCUMENTO
     */
    public Estadistico getRcDocumento() {
        return rcDocumento;
    }

    /**
     * @param rcDocumento Estádistico de tipo consulta:rc con clase 
     *                    consulta DOCUMENTO
     */
    public void setRcDocumento(Estadistico rcDocumento) {
        this.rcDocumento = rcDocumento;
    }

    /**
     * @return  Estádistico de tipo consulta:rc con clase 
     *                    consulta NOMBRES
     */
    public Estadistico getRcNombres() {
        return rcNombres;
    }

    /**
     * @param rcNombres  Estádistico de tipo consulta:rc con clase 
     *                    consulta NOMBRES
     */
    public void setRcNombres(Estadistico rcNombres) {
        this.rcNombres = rcNombres;
    }

    /**
     * @return Nombre de la entidad agrupada. 
     */
    public String getNombreEntidad() {
        return nombreEntidad;
    }

    /**
     * @param nombreEntidad Nombre de la entidad agrupada
     */
    public void setNombreEntidad(String nombreEntidad) {
        this.nombreEntidad = nombreEntidad;
    }

    

    /**
     * @return Obtiene el tipo de entidad agrupada. 
     */
    public String getTipoEntidad() {
        return tipoEntidad;
    }

    /**
     * @param tipoEntidad Nombre de la entidad agrupada 
     */
    public void setTipoEntidad(String tipoEntidad) {
        this.tipoEntidad = tipoEntidad;
    }

    /**
     * @return Período que proviene de de HorayFindeProceso
     */
    public Date getPeriodo() {
        return periodo;
    }

    /**
     * @param periodo Establece el período 
     */
    public void setPeriodo(Date periodo) {
        this.periodo = periodo;
    }

    /**
     * @return Obtiene el estadístico que contiene los cálculos totales respecto
     *  a la entidad. 
     */
    public Estadistico getTotales() {
        return totales;
    }

    /**
     * @param totales Establece los totales por entidad.
     */
    public void setTotales(Estadistico totales) {
        this.totales = totales;
    }

    /**
     * @return Obtiene la fecha del grupo estadístico.
     */
    public String getFecha() 
    {
        return fecha;
    }

    /**
     * @param fecha Establece la fecha del grupo estadístico
     */
    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    /**
     * @return Obtiene si la entidad es pública.
     */
    public boolean isEsPublica() {
        return esPublica;
    }

    /**
     * @param esPublica Establece si la entidad es pública.
     */
    public void setEsPublica(boolean esPublica) {
        this.esPublica = esPublica;
    }

    /**
     * @return Obtiene si la entidad es privada. 
     */
    public boolean isEsPrivada() {
        return esPrivada;
    }

    /**
     * @param esPrivada Establece si la entidad es privada.
     */
    public void setEsPrivada(boolean esPrivada) {
        this.esPrivada = esPrivada;
    }

    /**
     * @return Obtiene las entidades públicas, solo para efectos de sumatorias
     * por período. 
     */
    public int getEntidadesPublicas() {
        return entidadesPublicas;
    }

    /**
     * @param entidadesPublicas Establece las entidades públicas, solo
     * para efectos de sumatorias por período.
     */
    public void setEntidadesPublicas(int entidadesPublicas) {
        this.entidadesPublicas = entidadesPublicas;
    }

    /**
     * @return Obtiene las entidades privadas, solo
     * para efectos de sumatorias por período.
     */
    public int getEntidadesPrivadas() {
        return entidadesPrivadas;
    }
    /**
     * @param entidadesPrivadas Establece las entidades privadas, solo
     * para efectos de sumatorias por período.
     */
    public void setEntidadesPrivadas(int entidadesPrivadas) {
        this.entidadesPrivadas = entidadesPrivadas;
    }
}
