/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.modelos;

/**
 * Clase encargada de contener los parametros de vinculación que se le enviaran al
 * web service al realizar de vinculación.
 *
 * @author ljreyes
 */
public class VinculacionDatos {
    /** Número de cédula a vincular. */
    protected String ciudNuip;
    /** Primer apellido asociado a la cédula a vincular. */
    protected String ciudApellido1;
    /** Segundo apellido asociado a la cédula a vincular. */
    protected String ciudApellido2;
    /** Primer nombre asociado a la cédula a vincular. */
    protected String ciudNombre1;
    /** Segundo nombre asociado a la cédula a vincular. */
    protected String ciudNombre2;
    /** Fecha de nacimiento asociada a la cédula a vincular. */
    protected String ciudFechaNacimiento;
    /** Sexo asociado a la cédula a vincular. */
    protected String ciudSexo;
    /** Código de país de nacimiento asociado a la cédula a vincular. */
    protected Integer ciudCodigoPaisNacimiento;
    /** Código de departamento de nacimiento asociado a la cédula a vincular. */
    protected Integer ciudCodigoDepartamentoNacimiento;
    /** Código de municipio colombiano de nacimiento asociado a la cédula a vincular. */
    protected Integer ciudCodigoMunicipioNacimiento;
    /** Código de corregimiento de nacimiento asociado a la cédula a vincular. */
    protected Integer ciudCodigoCorrregimientoNacimiento;
    /** Código de municipio en el exterior de nacimiento asociado a la cédula a vincular. */
    protected Integer ciudCodigoMunicipioExteriorNacimiento;
    /** Serial del rcn a vincular. */
    protected String rcnSerial;
    /** Fecha de inscripción del rcn a vincular. */
    protected String rcnFechaInscripcion;
    /** Número de identificación personal del rcn a vincular. */
    protected String rcnNIP;
    /** Primer apellido del rcn a vincular. */
    protected String rcnApellido1;
    /** Segundo apellido del rcn a vincular. */
    protected String rcnApellido2;
    /** Primer nombre del rcn a vincular. */
    protected String rcnNombre1;
    /** Segundo nombre del rcn a vincular. */
    protected String rcnNombre2;
    /** Sexo del rcn a vincular. */
    protected String rcnSexo;
    /** Fecha de nacimiento del rcn a vincular. */
    protected String rcnFechaNacimiento;

    /**
     * Retorna el número de cédula a vincular.
     * @return {@link #ciudNuip}.
     */
    public String getCiudNuip() {
        return ciudNuip;
    }

    /**
     * Establece el valor del número de cédula a vincular.
     * @param ciudNuip
     *        número de cédula a vincular.
     */
    public void setCiudNuip(String ciudNuip) {
        this.ciudNuip = ciudNuip;
    }

    /**
     * Retorna el primer apellido asociado a la cédula a vincular.
     * @return {@link #ciudApellido1}.
     */
    public String getCiudApellido1() {
        return ciudApellido1;
    }

    /**
     * Establece el valor del primer apellido asociado a la cédula a vincular.
     * @param ciudApellido1
     *        primer apellido asociado a la cédula a vincular.
     */
    public void setCiudApellido1(String ciudApellido1) {
        this.ciudApellido1 = ciudApellido1;
    }

    /**
     * Retorna el segundo apellido asociado a la cédula a vincular.
     * @return {@link #ciudApellido2}.
     */
    public String getCiudApellido2() {
        return ciudApellido2;
    }

    /**
     * Establece el valor del segundo apellido asociado a la cédula a vincular.
     * @param ciudApellido2
     *        segundo apellido asociado a la cédula a vincular.
     */
    public void setCiudApellido2(String ciudApellido2) {
        this.ciudApellido2 = ciudApellido2;
    }

    /**
     * Retorna el primer nombre asociado a la cédula a vincular.
     * @return {@link #ciudNombre1}.
     */
    public String getCiudNombre1() {
        return ciudNombre1;
    }

    /**
     * Establece el valor del primer nombre asociado a la cédula a vincular.
     * @param ciudNombre1
     *        primer nombre asociado a la cédula a vincular.
     */
    public void setCiudNombre1(String ciudNombre1) {
        this.ciudNombre1 = ciudNombre1;
    }

    /**
     * Retorna el segundo nombre asociado a la cédula a vincular.
     * @return {@link #ciudNombre2}.
     */
    public String getCiudNombre2() {
        return ciudNombre2;
    }

    /**
     * Establece el valor del segundo nombre asociado a la cédula a vincular.
     * @param ciudNombre2
     *        Segundo nombre asociado a la cédula a vincular.
     */
    public void setCiudNombre2(String ciudNombre2) {
        this.ciudNombre2 = ciudNombre2;
    }

    /**
     * Retorna la fecha de nacimiento asociada a la cédula a vincular.
     * <p>Presenta el formato yyyyMMdd</p>
     * @return {@link #ciudFechaNacimiento}.
     */
    public String getCiudFechaNacimiento() {
        return ciudFechaNacimiento;
    }

    /**
     * Establece el valor de la fecha de nacimiento asociada a la cédula a vincular.
     * <p>Se espera que la fecha tenga el formato yyyyMMdd</p>
     * @param ciudFechaNacimiento
     *        fecha de nacimiento asociada a la cédula a vincular.
     */
    public void setCiudFechaNacimiento(String ciudFechaNacimiento) {
        this.ciudFechaNacimiento = ciudFechaNacimiento;
    }

    /**
     * Retorna el sexo asociado a la cédula a vincular.
     * @return {@link #ciudSexo}.
     */
    public String getCiudSexo() {
        return ciudSexo;
    }

    /**
     * Establece el valor del sexo asociado a la cédula a vincular.
     * @param ciudSexo
     *        sexo asociado a la cédula a vincular.
     */
    public void setCiudSexo(String ciudSexo) {
        this.ciudSexo = ciudSexo;
    }

    /**
     * Retorna el código de país de nacimiento asociado a la cédula a vincular.
     * @return {@link #ciudCodigoPaisNacimiento}.
     */
    public Integer getCiudCodigoPaisNacimiento() {
        return ciudCodigoPaisNacimiento;
    }

    /**
     * Establece el valor del código de país de nacimiento asociado a la cédula 
     * a vincular.
     * @param ciudCodigoPaisNacimiento
     *        código de país de nacimiento asociado a la cédula a vincular.
     */
    public void setCiudCodigoPaisNacimiento(Integer ciudCodigoPaisNacimiento) {
        this.ciudCodigoPaisNacimiento = ciudCodigoPaisNacimiento;
    }

    /**
     * Retorna el código de departamento de nacimiento asociado a la cédula a 
     * vincular.
     * @return {@link #ciudCodigoDepartamentoNacimiento}.
     */
    public Integer getCiudCodigoDepartamentoNacimiento() {
        return ciudCodigoDepartamentoNacimiento;
    }

    /**
     * Establece el valor del código de departamento de nacimiento asociado a la 
     * cédula a vincular.
     * <p>Si el lugar de nacimiento no es Colombia, el valor que debe asignarse 
     * es NULL.</p>
     * @param ciudCodigoDepartamentoNacimiento
     *        código de departamento de nacimiento asociado a la cédula a vincular.
     */
    public void setCiudCodigoDepartamentoNacimiento(Integer ciudCodigoDepartamentoNacimiento) {
        this.ciudCodigoDepartamentoNacimiento = ciudCodigoDepartamentoNacimiento;
    }

    /**
     * Retorna el código de municipio colombiano de nacimiento asociado a la 
     * cédula a vincular.
     * @return {@link #ciudCodigoMunicipioNacimiento}.
     */
    public Integer getCiudCodigoMunicipioNacimiento() {
        return ciudCodigoMunicipioNacimiento;
    }

    /**
     * Establece el valor del código de municipio colombiano de nacimiento asociado 
     * a la cédula a vincular.
     * <p>Si el lugar de nacimiento no es Colombia, el valor que debe asignarse 
     * es NULL.</p>
     * @param ciudCodigoMunicipioNacimiento
     */
    public void setCiudCodigoMunicipioNacimiento(Integer ciudCodigoMunicipioNacimiento) {
        this.ciudCodigoMunicipioNacimiento = ciudCodigoMunicipioNacimiento;
    }

    /**
     * Retorna el código de corregimiento de nacimiento asociado a la cédula a 
     * vincular.
     * @return {@link #ciudCodigoCorrregimientoNacimiento}.
     */
    public Integer getCiudCodigoCorrregimientoNacimiento() {
        return ciudCodigoCorrregimientoNacimiento;
    }

    /**
     * Establece el valor del código de corregimiento de nacimiento asociado a la 
     * cédula a vincular.
     * @param ciudCodigoCorrregimientoNacimiento
     *        código de corregimiento de nacimiento asociado a la cédula a vincular.
     */
    public void setCiudCodigoCorrregimientoNacimiento(Integer ciudCodigoCorrregimientoNacimiento) {
        this.ciudCodigoCorrregimientoNacimiento = ciudCodigoCorrregimientoNacimiento;
    }

    /**
     * Retorna el código de municipio en el exterior de nacimiento asociado a la 
     * cédula a vincular.
     * @return {@link #ciudCodigoMunicipioExteriorNacimiento}.
     */
    public Integer getCiudCodigoMunicipioExteriorNacimiento() {
        return ciudCodigoMunicipioExteriorNacimiento;
    }

    /**
     * Establece el valor del código de municipio en el exterior de nacimiento 
     * asociado a la cédula a vincular.
     * <p>Si el lugar de nacimiento es en Colombia, el valor que debe asignarse 
     * es NULL.</p>
     * @param ciudCodigoMunicipioExteriorNacimiento
     *        código de municipio en el exterior de nacimiento asociado a la cédula a vincular.
     */
    public void setCiudCodigoMunicipioExteriorNacimiento(Integer ciudCodigoMunicipioExteriorNacimiento) {
        this.ciudCodigoMunicipioExteriorNacimiento = ciudCodigoMunicipioExteriorNacimiento;
    }

    /**
     * Retorna el serial del rcn a vincular.
     * @return {@link #rcnSerial}.
     */
    public String getRcnSerial() {
        return rcnSerial;
    }

    /**
     * Establece el valor del serial del rcn a vincular.
     * @param rcnSerial
     *        serial del rcn a vincular.
     */
    public void setRcnSerial(String rcnSerial) {
        this.rcnSerial = rcnSerial;
    }

    /**
     * Retorna la fecha de inscripción del rcn a vincular.
     * <p>Presenta el formato yyyyMMdd</p>
     * @return {@link #rcnFechaInscripcion}.
     */
    public String getRcnFechaInscripcion() {
        return rcnFechaInscripcion;
    }

    /**
     * Establece el valor de la fecha de inscripción del rcn a vincular.
     * <p>Se espera que la fecha tenga el formato yyyyMMdd</p>
     * @param rcnFechaInscripcion
     *        fecha de inscripción del rcn a vincular.
     */
    public void setRcnFechaInscripcion(String rcnFechaInscripcion) {
        this.rcnFechaInscripcion = rcnFechaInscripcion;
    }

    /**
     * Retorna el número de identificación personal del rcn a vincular.
     * @return {@link #rcnNIP}.
     */
    public String getRcnNIP() {
        return rcnNIP;
    }

    /**
     * Establece el valor del número de identificación personal del rcn a vincular.
     * @param rcnNIP
     *        número de identificación personal del rcn a vincular.
     */
    public void setRcnNIP(String rcnNIP) {
        this.rcnNIP = rcnNIP;
    }

    /**
     * Retorna el primer apellido del rcn a vincular.
     * @return {@link #rcnApellido1}.
     */
    public String getRcnApellido1() {
        return rcnApellido1;
    }

    /**
     * Establece el valor del primer apellido del rcn a vincular.
     * @param rcnApellido1
     *        primer apellido del rcn a vincular.
     */
    public void setRcnApellido1(String rcnApellido1) {
        this.rcnApellido1 = rcnApellido1;
    }

    /**
     * Retorna el segundo apellido del rcn a vincular.
     * @return {@link #rcnApellido2}.
     */
    public String getRcnApellido2() {
        return rcnApellido2;
    }

    /**
     * Establece el valor del segundo apellido del rcn a vincular.
     * @param rcnApellido2
     *        segundo apellido del rcn a vincular.
     */
    public void setRcnApellido2(String rcnApellido2) {
        this.rcnApellido2 = rcnApellido2;
    }

    /**
     * Retorna el primer nombre del rcn a vincular.
     * @return {@link #rcnNombre1}.
     */
    public String getRcnNombre1() {
        return rcnNombre1;
    }

    /**
     * Establece el valor del primer nombre del rcn a vincular.
     * @param rcnNombre1
     *        primer nombre del rcn a vincular.
     */
    public void setRcnNombre1(String rcnNombre1) {
        this.rcnNombre1 = rcnNombre1;
    }

    /**
     * Retorna el segundo nombre del rcn a vincular.
     * @return {@link #rcnNombre2}.
     */
    public String getRcnNombre2() {
        return rcnNombre2;
    }

    /**
     * Establece el valor del segundo nombre del rcn a vincular.
     * @param rcnNombre2
     *        segundo nombre del rcn a vincular.
     */
    public void setRcnNombre2(String rcnNombre2) {
        this.rcnNombre2 = rcnNombre2;
    }

    /**
     * Retorna el sexo del rcn a vincular.
     * @return {@link #rcnSexo}.
     */
    public String getRcnSexo() {
        return rcnSexo;
    }

    /**
     * Establece el valor del sexo del rcn a vincular.
     * @param rcnSexo
     *        sexo del rcn a vincular.
     */
    public void setRcnSexo(String rcnSexo) {
        this.rcnSexo = rcnSexo;
    }

    /**
     * Retorna la fecha de nacimiento del rcn a vincular.
     * <p>Presenta el formato yyyyMMdd</p>
     * @return {@link #rcnFechaNacimiento}.
     */
    public String getRcnFechaNacimiento() {
        return rcnFechaNacimiento;
    }

    /**
     * Establece el valor de la fecha de nacimiento del rcn a vincular.
     * <p>Se espera que la fecha tenga el formato yyyyMMdd</p>
     * @param rcnFechaNacimiento
     *        fecha de nacimiento del rcn a vincular.
     */
    public void setRcnFechaNacimiento(String rcnFechaNacimiento) {
        this.rcnFechaNacimiento = rcnFechaNacimiento;
    }   
}