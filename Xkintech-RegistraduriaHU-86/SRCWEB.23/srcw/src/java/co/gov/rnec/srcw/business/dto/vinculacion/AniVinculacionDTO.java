/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.dto.vinculacion;

import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Pais;

/**
 * DTO con la infomación de una cédula de ciudadania para usar en vinculacion.
 * <p>Fecha de creación: 2021-04-09</p>
 * @author ljreyes
 */
public class AniVinculacionDTO {
    /** Datos de la cedula. */
    private Ani ani;
    /** Descripcion del sexo del ciudadano. */
    private String sexo;
    /** Datos del país de nacimiento.*/
    private Pais pais;
    /** Datos del departamento de nacimiento.*/
    private Depto depto;
    /** Datos del municipio de nacimiento.*/
    private Mpio mpio;
    /** Datos del corregimiento de nacimiento.*/
    private Correg correg;
    /** Descripcion del lugar de nacimiento. */
    private String lugarNacimiento;

    /**
     * Retorna la información registrada en ANI.
     * @return {@link #ani}
     */
    public Ani getAni() {
        return ani;
    }

    /**
     * Establece la información registrada en ANI.
     * @param ani
     *        objeto {@code Ani} con la información de ANI a guardar.
     */
    public void setAni(Ani ani) {
        this.ani = ani;
    }

    /**
     * Retorna la descripcion del sexo del ciudadano.
     * @return {@link #ani}
     */
    public String getSexo() {
        return sexo;
    }

    /**
     * Establece la descripcion del sexo del ciudadano.
     * @param sexo
     *        descripcion del sexo.
     */
    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    /**
     * Retorna la información del país de nacimiento del ciudadano.
     * @return {@link #pais}
     */
    public Pais getPais() {
        return pais;
    }

    /**
     * Establece la información del país de nacimiento del ciudadano.
     * @param pais
     *        objeto {@code Ani} con la información del país de nacimiento.
     */
    public void setPais(Pais pais) {
        this.pais = pais;
    }

    /**
     * Retorna la información del departamento de nacimiento del ciudadano.
     * @return {@link #depto}
     */
    public Depto getDepto() {
        return depto;
    }

    /**
     * Establece la información del departamento de nacimiento del ciudadano.
     * @param depto
     *        objeto {@code Depto} con la información del departamento de nacimiento.
     */
    public void setDepto(Depto depto) {
        this.depto = depto;
    }

    /**
     * Retorna la información del municipio de nacimiento del ciudadano.
     * @return {@link #mpio}
     */
    public Mpio getMpio() {
        return mpio;
    }

    /**
     * Establece la información del municipio de nacimiento del ciudadano.
     * @param mpio
     *        objeto {@code Mpio} con la información del municipio de nacimiento.
     */
    public void setMpio(Mpio mpio) {
        this.mpio = mpio;
    }

    /**
     * Retorna la información del corregimiento de nacimiento del ciudadano.
     * @return {@link #correg}
     */
    public Correg getCorreg() {
        return correg;
    }

    /**
     * Establece la información del corregimiento de nacimiento del ciudadano.
     * @param correg
     *        objeto {@code Correg} con la información del corregimiento de nacimiento.
     */
    public void setCorreg(Correg correg) {
        this.correg = correg;
    }
    
    /**
     * Retorna la descripción completa del nacimiento del ciudadano.
     * @return {@link #lugarNacimiento}
     */
    public String getLugarNacimiento() {
        return lugarNacimiento;
    }
    
    /**
     * Establece la descripción completa del lugar nacimiento del ciudadano.
     * @param lugarNacimiento
     *        descripción del país, departamento (si aplica), municipio y corregimiento 
     *        (si aplica) de nacimiento concatenados.
     */
    public void setLugarNacimiento(String lugarNacimiento) {
        this.lugarNacimiento = lugarNacimiento;
    }
    
    /**
     * Construye el nombre completo del ciudadano.
     * @return nombre completo asociado a la cédula.
     */
    public String getNombreCompleto() {
       return this.ani != null 
               ? this.ani.getANINombre1() 
                    + (this.ani.getANINombre2() != null && !this.ani.getANINombre2().trim().isEmpty() ? " " + this.ani.getANINombre2() : "")
                    + " " + this.ani.getANIApellido1()
                    + (this.ani.getANIApellido2() != null && !this.ani.getANIApellido2().trim().isEmpty() ? " " + this.ani.getANIApellido2() : "")
               : "";
    }
}
