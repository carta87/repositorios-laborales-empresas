/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.model.ani;

import java.io.Serializable;

/**
 * <p>
 * Clase modelo para las consultas sobre la tabla ani.
 * <br>
 * Fecha de Creación: 21/01/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 * 
 * @deprecated usar clase {@link co.gov.rnec.srcw.model.Ani Ani}.
 */
@Deprecated
public class Ani implements Serializable {
    /** Número Único de Identificación Personal de un ciudadano. */
    private Long aniNuip;
    
    /** Primer nombre de un ciudadano. */
    private String aniNombre1;
    
    /** Segundo nombre, relacionado en ani. */
    private String aniNombre2;
    
    /** Primer apellido, relacionado en ani. */
    private String aniApellido1;
    
    /** Segundo apellido, relacionado en ani. */
    private String aniApellido2;
    
    /** Partícula que posee el nombre de un ciudadano puede ser "DE", "VIUDA DE", etc. */
    private Particula particula;
    
    /** Fecha en la que se expidió el documento por parte de la RNEC. El formato es dd/mm/aaaa. */
    private String aniFchExpedicion;
    
    /** Lugar de expedición del documento. */
    private Localidad lugarExpedicion;
    
    /** Estado del documento. */
    private Vigencia vigencia;
    
    /**
     * Constructor vacio.
     */
    public Ani() {
        this.aniNuip = new Long(0);
        this.aniNombre1 = "";
        this.aniNombre2 = "";
        this.aniApellido1 = "";
        this.aniApellido2 = "";
        this.particula = null;
        this.lugarExpedicion = null;
        this.vigencia = null;
    }
    
    /**
     * Constructor que inicializa los atributos de la clase.
     */
    public Ani (Long aniNuip, String aniFchExpedicion, Localidad lugarExpedicion, 
            String aniApellido1, Particula particula, String aniApellido2, 
            String aniNombre1, String aniNombre2, Vigencia vigencia) {
        this.aniNuip = aniNuip;
        this.aniNombre1 = aniNombre1;
        this.aniNombre2 = aniNombre2;
        this.aniApellido1 = aniApellido1;
        this.aniApellido2 = aniApellido2;
        this.particula = particula;
        this.aniFchExpedicion = aniFchExpedicion;
        this.lugarExpedicion = lugarExpedicion;
        this.vigencia = vigencia;
    }
    
    /**
     * Retorna el nuip (Número Único De Identificación Personal) del ciudadano.
     * @return {@link #aniNuip}.
     */
    public Long getAniNuip() {
        return aniNuip;
    }
    
    /**
     * Retorna el primer nombre del ciudadano.
     * @return {@link #aniNombre1}
     */
    public String getAniNombre1() {
        return aniNombre1;
    }
    
    /**
     * Retorna el segundo nombre del ciudadano.
     * @return {@link #aniNombre2}
     */
    public String getAniNombre2() {
        return aniNombre2;
    }
    
    /**
     * Retorna el primer apellido del ciudadano.
     * @return {@link #aniApellido1}
     */
    public String getAniApellido1() {
        return aniApellido1;
    }
    
    /**
     * Retorna el segundo apellido del ciudadano.
     * @return {@link #aniApellido2}
     */
    public String getAniApellido2() {
        return aniApellido2;
    }
    
    /**
     * Retorna el objeto que contiene la partícula que compone el nombre de un ciudadano.
     * @return {@link #particula}
     */
    public Particula getParticula() {
        return particula;
    }
    
    /**
     * Retorna el nombre completo de un ciudadano en el formato: aniNombre1 + aniNombre2 + aniApellido1 + particula + aniApellido2.
     * @return el nombre completo de un ciudadano.
     */
    public String getNombreCompleto() {
        String nombreCompleto = "";
        
        if (aniNombre1 != null && !aniNombre1.isEmpty()) {
            nombreCompleto = aniNombre1 + " ";
        }
                    
        if (aniNombre2 != null && !aniNombre2.isEmpty()) {
            nombreCompleto += aniNombre2 + " ";
        }
        
        if (aniApellido1 != null && !aniApellido1.isEmpty()) {
            nombreCompleto += aniApellido1 + " ";
        }
    
        if (particula != null && particula.getPARDescr() != null && 
                !particula.getPARDescr().isEmpty() && !particula.getPARDescr().equals(" ")) {
            nombreCompleto += particula.getPARDescr() + " ";
        }
        
        if (aniApellido2 != null && !aniApellido2.isEmpty()) {
            nombreCompleto += aniApellido2;
        }
        
        return nombreCompleto;
    }
    
    /**
     * Retorna la fecha de expedición del documento.
     * @return {@link #aniFchExpedicion}
     */
    public String getAniFchExpedicion() {
        return aniFchExpedicion;
    }
    
    /**
     * Retorna el Objeto que contiene el lugar de expedición del documento.
     * @return {@link #lugarExpedicion}
     */
    public Localidad getLugarExpedicion() {
        return lugarExpedicion;
    }
    
    /**
     * Retorna la vigencia de la solicitud de documento del ciudadano.
     * @return {@link #vigencia}
     */
    public Vigencia getVigencia() {
        return vigencia;
    }
    
    /**
     * Guarda en el objeto el número de documento.
     * @param aniNuip número del documento de identidad. 
     */
    public void setAniNuip(Long aniNuip) {
        this.aniNuip = aniNuip;
    }
    
    /**
     * Guarda en el objeto el primer nombre del ciudadano.
     * @param aniNombre1 primer nombre del ciudadano.
     */
    public void setAniNombre1(String aniNombre1) {
        this.aniNombre1 = aniNombre1;
    }
    
    /**
     * Guarda en el objeto el segundo nombre del ciudadano.
     * @param aniNombre2 segundo nombre del ciudadano.
     */
    public void setAniNombre2(String aniNombre2) {
        this.aniNombre2 = aniNombre2;
    }
    
    /**
     * Guarda en el objeto el primer apellido del ciudadano.
     * @param aniApellido1 primer apellido del ciudadano.
     */
    public void setAniApellido1(String aniApellido1) {
        this.aniApellido1 = aniApellido1;
    }
    
    /**
     * Guarda en el objeto el segundo apellido del ciudadano.
     * @param aniApellido2 segundo apellido del ciudadano.
     */
    public void setAniApellido2(String aniApellido2) {
        this.aniApellido2 = aniApellido2;
    }
    
    /**
     * Guarda en el objeto la partícula que compone el nombre de un ciudadano.
     * @param particula partícula del nombre del ciudadano.
     */
    public void setParticula(Particula particula) {
        this.particula = particula;
    }
    
    /**
     * Guarda en el objeto la fecha de expedición del documento de identidad.
     * @param aniFchExpedicion fecha de expedición del documento.
     */
    public void setAniFchExpedicion(String aniFchExpedicion) {
        this.aniFchExpedicion = aniFchExpedicion;
    }
    
    /**
     * Guarda en el objeto el lugar de expedición del documento.
     * @param lugarExpedicion objeto de la clase {@link co.gov.rnec.srcw.model.ani.Localidad Localidad} 
     *        con el lugar de expedición.
     */
    public void setLugarExpedicion(Localidad lugarExpedicion) {
        this.lugarExpedicion = lugarExpedicion;
    }
    
    /**
     * Guarda en el objeto la vigencia del documento del ciudadano.
     * @param vigencia objeto de la clase {@link co.gov.rnec.srcw.model.ani.Vigencia Vigencia}.
     *        con la vigencia del documento.
     */
    public void setVigencia(Vigencia vigencia) {
        this.vigencia = vigencia;
    }
    
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (aniNuip != null ? aniNuip.hashCode() : 0);
        return hash;
    }
    
    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Ani)) {
            return false;
        }
        Ani other = (Ani) object;
        if ((this.aniNuip == null && other.aniNuip != null) || (this.aniNuip != null && !this.aniNuip.equals(other.aniNuip))) {
            return false;
        }
        return true;
    }
    
    @Override
    public String toString() {
        return "co.gov.rnec.ani.antitramites.model.ani.Ani[ aNINuip=" + aniNuip + " ]";
    }
}
