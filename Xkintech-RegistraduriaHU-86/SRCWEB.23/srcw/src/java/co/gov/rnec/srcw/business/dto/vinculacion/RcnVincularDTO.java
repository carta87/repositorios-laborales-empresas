/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.dto.vinculacion;

import java.util.Date;

/**
 * DTO con la infomación de un registro civil de nacimiento para usar en vinculacion.
 * <p>Fecha de creación: 2021-06-11</p>
 * @author ljreyes
 */
public class RcnVincularDTO {
    /** Serial del registro civil. */
    private String serial;
    /** Fecha de inscripción del registro civil. */
    private Date fechaInscripcion;
    /** Número de identificación personal. */
    private String nip;
    /** Primer apellido del ciudadano. */
    private String apellido1;
    /** Segundo apellido del ciudadano. */
    private String apellido2;
    /** Primer nombre del ciudadano. */
    private String nombre1;
    /** Segundo nombre del ciudadano. */
    private String nombre2;
    /** Fecha de nacimiento del ciudadano. */
    private Date fechaNacimiento;
    /** Sexo del ciudadano. */
    private String sexo;
    /** Lugar de nacimiento del ciudadano. */
    private String lugarNacimiento;

    /**
     * Retorna el serial del registro civil.
     * @return {@link #serial}
     */
    public String getSerial() {
        return serial;
    }

    /**
     * Establece el serial del registro civil .
     * @param serial
     *        serial de registro civil.
     */
    public void setSerial(String serial) {
        this.serial = serial;
    }

    /**
     * Retorna la fecha de inscripción del registro civil
     * @return {@link #fechaInscripcion}
     */
    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }

    /**
     * Establece la fecha de inscripción del registro civil
     * @param fechaInscripcion
     *        fecha de inscripción del registro civil.
     */
    public void setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    /**
     * Retorna el nip del inscrito asociado al registro civil.
     * @return {@link #nip}
     */
    public String getNip() {
        return nip;
    }

    /**
     * Establece el nip del inscrito asociado al registro civil.
     * @param nip
     *        nip del inscrito asociado al registro civil.
     */
    public void setNip(String nip) {
        this.nip = nip;
    }

    /**
     * Retorna el primer apellido del ciudadano.
     * @return {@link #apellido1}
     */
    public String getApellido1() {
        return apellido1;
    }

    /**
     * Establece el primer apellido del ciudadano.
     * @param apellido1
     *        primer apellido del ciudadano.
     */
    public void setApellido1(String apellido1) {
        this.apellido1 = apellido1;
    }

    /**
     * Retorna el segundo apellido del ciudadano.
     * @return {@link #apellido2}
     */
    public String getApellido2() {
        return apellido2;
    }

    /**
     * Establece el segundo apellido del ciudadano.
     * @param apellido2
     *        segundo apellido del ciudadano.
     */
    public void setApellido2(String apellido2) {
        this.apellido2 = apellido2;
    }

    /**
     * Retorna el primer nombre del ciudadano.
     * @return {@link #nombre1}
     */
    public String getNombre1() {
        return nombre1;
    }

    /**
     * Establece el primer nombre del ciudadano.
     * @param nombre1
     *        primer nombre del ciudadano.
     */
    public void setNombre1(String nombre1) {
        this.nombre1 = nombre1;
    }

    /**
     * Retorna el segundo nombre del ciudadano.
     * @return {@link #nombre2}
     */
    public String getNombre2() {
        return nombre2;
    }

    /**
     * Establece el segundo nombre del ciudadano.
     * @param nombre2
     *        segundo nombre del ciudadano.
     */
    public void setNombre2(String nombre2) {
        this.nombre2 = nombre2;
    }

    /**
     * Retorna la fecha de nacimiento del ciudadano.
     * @return {@link #fechaNacimiento}
     */
    public Date getFechaNacimiento() {
        return fechaNacimiento;
    }

    /**
     * Establece la fecha de nacimiento del ciudadano.
     * @param fechaNacimiento
     *        fecha de nacimiento del ciudadano.
     */
    public void setFechaNacimiento(Date fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    /**
     * Retorna el código de sexo del ciudadano.
     * @return {@link #sexo}
     */
    public String getSexo() {
        return sexo;
    }

    /**
     * Establece el código de sexo del ciudadano.
     * @param sexo
     *        código de sexo del ciudadano.
     */
    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    /**
     * Retorna la descripción completa del lugar de nacimiento del ciudadano.
     * @return {@link #lugarNacimiento}
     */
    public String getLugarNacimiento() {
        return lugarNacimiento;
    }

    /**
     * Establece la descripción completa del lugar de nacimiento del ciudadano.
     * @param lugarNacimiento
     *        descripción del país, departamento (si aplica), municipio y corregimiento 
     *        (si aplica) de nacimiento concatenados.
     */
    public void setLugarNacimiento(String lugarNacimiento) {
        this.lugarNacimiento = lugarNacimiento;
    }
}
