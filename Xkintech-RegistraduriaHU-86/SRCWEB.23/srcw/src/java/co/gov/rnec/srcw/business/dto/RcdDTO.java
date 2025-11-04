package co.gov.rnec.srcw.business.dto;

import java.util.Date;
import java.util.List;
import co.gov.rnec.srcw.model.Rcd;

public class RcdDTO {

    private Integer idRCD;
    private String numeroDocIdentidadFallecido;
    private String claseDoc;
    private Date fechaInscripcion;
    private String codOficina;
    private String descripcionOficina;
    private String apellido1Fallecido;
    private String apellido2Fallecido;
    private String nombre1Fallecido;
    private String nombre2Fallecido;

    private String numDocIdentidadDeclarante;
    private String primerApellidoDeclarante;
    private String segundoApellidoDeclarante;
    private String primerNombreDeclarante;
    private String segundoNombreDeclarante;

    private String numDocIdentidadTestigo1;
    private String primerApellidoTestigo1;
    private String segundoApellidoTestigo1;
    private String primerNombreTestigo1;
    private String segundoNombreTestigo1;
    private String particulaTestigo1;

    private String numDocIdentidadTestigo2;
    private String primerApellidoTestigo2;
    private String segundoApellidoTestigo2;
    private String primerNombreTestigo2;
    private String segundoNombreTestigo2;
    private String particulaTestigo2;

    private Date fechaDefuncion;
    private Integer codPais;
    private String descPais;
    private String descDepto;
    private String descMpio;
    private Integer codPaisSegundaNacionalidad;
    private String descSegundaNacionalidad;
    private Integer codPaisPrimerNacionalidad;
    private String descPrimerNacionalidad;
    private String grupoSanguineo;
    private String factorRh;

    private List<Rcd> listaTipoOficinas;
    private String serial;
    private Integer tomo;
    private Integer folio;
    private String descripCorregimiento;
    private String sexo;
    private String lugarDeDefuncion;
    private String nombresYApellidos;
    private String tipoEventoRCX;
    private String estado;
    private String fuente;

    private String horaDefuncion;
    private Date fechaSentencia;
    private String cargoFuncionario;
    private String nombresFuncionario;
    private String tipoDeclarante;
    private String tipoDeclaranteJuridico;
    private String claseDocIdentidadDenunciante;
    private String numDocIdentidadDenunciante;
    private String claseDocIdentidadTestigo1;
    private String claseDocIdentidadTestigo2;
    private String nombresFuncionarioAutoriza;
    private String docAntecedente;
    private String numCertificadoDefuncion;
    private String notas;
    private Integer paisDefuncion;
    private Short deptoDefuncion;
    private Integer mpioDefuncion;
    /*HU-39 
    Raul Barrios 20221120
    Se agregan campos para determinar quien modificó el registro por ultima vez
    y la descripcion del estado*/
    private String usuarioModificacion;
    private String descripcionEstado;
    private Date fechaDigitalizacion;
    private Date fechaHoraFirmaDigital;
    private String codTipoEventoRCX;

    public Integer getIdRCD() {
        return idRCD;
    }

    public void setIdRCD(Integer idRCD) {
        this.idRCD = idRCD;
    }

    public String getClaseDoc() {
        return claseDoc;
    }

    public void setClaseDoc(String claseDoc) {
        this.claseDoc = claseDoc;
    }

    public String getNumeroDocIdentidadFallecido() {
        return numeroDocIdentidadFallecido;
    }

    public void setNumeroDocIdentidadFallecido(String numeroDocIdentidadFallecido) {
        this.numeroDocIdentidadFallecido = numeroDocIdentidadFallecido;
    }

    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    public String getCodOficina() {
        return codOficina;
    }

    public void setCodOficina(String codOficina) {
        this.codOficina = codOficina;
    }

    public String getDescripcionOficina() {
        return descripcionOficina;
    }

    public void setDescripcionOficina(String descripcionOficina) {
        this.descripcionOficina = descripcionOficina;
    }

    public String getApellido1Fallecido() {
        return apellido1Fallecido;
    }

    public void setApellido1Fallecido(String apellido1Fallecido) {
        this.apellido1Fallecido = apellido1Fallecido;
    }

    public String getApellido2Fallecido() {
        return apellido2Fallecido;
    }

    public void setApellido2Fallecido(String apellido2Fallecido) {
        this.apellido2Fallecido = apellido2Fallecido;
    }

    public String getNombre1Fallecido() {
        return nombre1Fallecido;
    }

    public void setNombre1Fallecido(String nombre1Fallecido) {
        this.nombre1Fallecido = nombre1Fallecido;
    }

    public String getNombre2Fallecido() {
        return nombre2Fallecido;
    }

    public void setNombre2Fallecido(String nombre2Fallecido) {
        this.nombre2Fallecido = nombre2Fallecido;
    }

    public String getNumDocIdentidadDeclarante() {
        return numDocIdentidadDeclarante;
    }

    public void setNumDocIdentidadDeclarante(String numDocIdentidadDeclarante) {
        this.numDocIdentidadDeclarante = numDocIdentidadDeclarante;
    }

    public String getPrimerApellidoDeclarante() {
        return primerApellidoDeclarante;
    }

    public void setPrimerApellidoDeclarante(String primerApellidoDeclarante) {
        this.primerApellidoDeclarante = primerApellidoDeclarante;
    }

    public String getSegundoApellidoDeclarante() {
        return segundoApellidoDeclarante;
    }

    public void setSegundoApellidoDeclarante(String segundoApellidoDeclarante) {
        this.segundoApellidoDeclarante = segundoApellidoDeclarante;
    }

    public String getPrimerNombreDeclarante() {
        return primerNombreDeclarante;
    }

    public void setPrimerNombreDeclarante(String primerNombreDeclarante) {
        this.primerNombreDeclarante = primerNombreDeclarante;
    }

    public String getSegundoNombreDeclarante() {
        return segundoNombreDeclarante;
    }

    public void setSegundoNombreDeclarante(String segundoNombreDeclarante) {
        this.segundoNombreDeclarante = segundoNombreDeclarante;
    }

    public String getNumDocIdentidadTestigo1() {
        return numDocIdentidadTestigo1;
    }

    public void setNumDocIdentidadTestigo1(String numDocIdentidadTestigo1) {
        this.numDocIdentidadTestigo1 = numDocIdentidadTestigo1;
    }

    public String getPrimerApellidoTestigo1() {
        return primerApellidoTestigo1;
    }

    public void setPrimerApellidoTestigo1(String primerApellidoTestigo1) {
        this.primerApellidoTestigo1 = primerApellidoTestigo1;
    }

    public String getSegundoApellidoTestigo1() {
        return segundoApellidoTestigo1;
    }

    public void setSegundoApellidoTestigo1(String segundoApellidoTestigo1) {
        this.segundoApellidoTestigo1 = segundoApellidoTestigo1;
    }

    public String getPrimerNombreTestigo1() {
        return primerNombreTestigo1;
    }

    public void setPrimerNombreTestigo1(String primerNombreTestigo1) {
        this.primerNombreTestigo1 = primerNombreTestigo1;
    }

    public String getSegundoNombreTestigo1() {
        return segundoNombreTestigo1;
    }

    public void setSegundoNombreTestigo1(String segundoNombreTestigo1) {
        this.segundoNombreTestigo1 = segundoNombreTestigo1;
    }

    public String getParticulaTestigo1() {
        return particulaTestigo1;
    }

    public void setParticulaTestigo1(String particulaTestigo1) {
        this.particulaTestigo1 = particulaTestigo1;
    }

    public String getNumDocIdentidadTestigo2() {
        return numDocIdentidadTestigo2;
    }

    public void setNumDocIdentidadTestigo2(String numDocIdentidadTestigo2) {
        this.numDocIdentidadTestigo2 = numDocIdentidadTestigo2;
    }

    public String getPrimerApellidoTestigo2() {
        return primerApellidoTestigo2;
    }

    public void setPrimerApellidoTestigo2(String primerApellidoTestigo2) {
        this.primerApellidoTestigo2 = primerApellidoTestigo2;
    }

    public String getSegundoApellidoTestigo2() {
        return segundoApellidoTestigo2;
    }

    public void setSegundoApellidoTestigo2(String segundoApellidoTestigo2) {
        this.segundoApellidoTestigo2 = segundoApellidoTestigo2;
    }

    public String getPrimerNombreTestigo2() {
        return primerNombreTestigo2;
    }

    public void setPrimerNombreTestigo2(String primerNombreTestigo2) {
        this.primerNombreTestigo2 = primerNombreTestigo2;
    }

    public String getSegundoNombreTestigo2() {
        return segundoNombreTestigo2;
    }

    public void setSegundoNombreTestigo2(String segundoNombreTestigo2) {
        this.segundoNombreTestigo2 = segundoNombreTestigo2;
    }

    public String getParticulaTestigo2() {
        return particulaTestigo2;
    }

    public void setParticulaTestigo2(String particulaTestigo2) {
        this.particulaTestigo2 = particulaTestigo2;
    }

    public Date getFechaDefuncion() {
        return fechaDefuncion;
    }

    public void setFechaDefuncion(Date fechaDefuncion) {
        this.fechaDefuncion = fechaDefuncion;
    }

    public Integer getCod() {
        return codPais;
    }

    public void setCodPais(Integer codPais) {
        this.codPais = codPais;
    }

    public String getDescPais() {
        return descPais;
    }

    public void setDescPais(String descPais) {
        this.descPais = descPais;
    }

    public String getDescDepto() {
        return descDepto;
    }

    public void setDescDepto(String descDepto) {
        this.descDepto = descDepto;
    }

    public String getDescMpio() {
        return descMpio;
    }

    public void setDescMpio(String descMpio) {
        this.descMpio = descMpio;
    }

    public Integer getCodPaisSegundaNacionalidad() {
        return codPaisSegundaNacionalidad;
    }

    public void setCodPaisSegundaNacionalidad(Integer codPaisSegundaNacionalidad) {
        this.codPaisSegundaNacionalidad = codPaisSegundaNacionalidad;
    }

    public String getDescSegundaNacionalidad() {
        return descSegundaNacionalidad;
    }

    public void setDescSegundaNacionalidad(String descSegundaNacionalidad) {
        this.descSegundaNacionalidad = descSegundaNacionalidad;
    }

    public Integer getCodPaisPrimerNacionalidad() {
        return codPaisPrimerNacionalidad;
    }

    public void setCodPaisPrimerNacionalidad(Integer codPaisPrimerNacionalidad) {
        this.codPaisPrimerNacionalidad = codPaisPrimerNacionalidad;
    }

    public String getDescPrimerNacionalidad() {
        return descPrimerNacionalidad;
    }

    public void setDescPrimerNacionalidad(String descPrimerNacionalidad) {
        this.descPrimerNacionalidad = descPrimerNacionalidad;
    }

    public String getGrupoSanguineo() {
        return grupoSanguineo;
    }

    public void setGrupoSanguineo(String grupoSanguineo) {
        this.grupoSanguineo = grupoSanguineo;
    }

    public String getFactorRh() {
        return factorRh;
    }

    public void setFactorRh(String factorRh) {
        this.factorRh = factorRh;
    }

    public List<Rcd> getListaTipoOficinas() {
        return listaTipoOficinas;
    }

    public void setListaTipoOficinas(List<Rcd> listaTipoOficinas) {
        this.listaTipoOficinas = listaTipoOficinas;
    }

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public Integer getTomo() {
        return tomo;
    }

    public void setTomo(Integer tomo) {
        this.tomo = tomo;
    }

    public Integer getFolio() {
        return folio;
    }

    public void setFolio(Integer folio) {
        this.folio = folio;
    }

    public String getDescripCorregimiento() {
        return descripCorregimiento;
    }

    public void setDescripCorregimiento(String descripCorregimiento) {
        this.descripCorregimiento = descripCorregimiento;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public String getLugarDeDefuncion() {
        return lugarDeDefuncion;
    }

    public void setLugarDeDefuncion(String lugarDeDefuncion) {
        this.lugarDeDefuncion = lugarDeDefuncion;
    }

    public String getNombresYApellidos() {
        return nombresYApellidos;
    }

    public void setNombresYApellidos(String nombresYApellidos) {
        this.nombresYApellidos = nombresYApellidos;
    }

    public String getTipoEventoRCX() {
        return tipoEventoRCX;
    }

    public void setTipoEventoRCX(String tipoEventoRCX) {
        this.tipoEventoRCX = tipoEventoRCX;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getFuente() {
        return fuente;
    }

    public void setFuente(String fuente) {
        this.fuente = fuente;
    }

    /**
     * @return the horaDefuncion
     */
    public String getHoraDefuncion() {
        return horaDefuncion;
    }

    /**
     * @param horaDefuncion the horaDefuncion to set
     */
    public void setHoraDefuncion(String horaDefuncion) {
        this.horaDefuncion = horaDefuncion;
    }

    /**
     * @return the fechaSentencia
     */
    public Date getFechaSentencia() {
        return fechaSentencia;
    }

    /**
     * @param fechaSentencia the fechaSentencia to set
     */
    public void setFechaSentencia(Date fechaSentencia) {
        this.fechaSentencia = fechaSentencia;
    }

    /**
     * @return the cargoFuncionario
     */
    public String getCargoFuncionario() {
        return cargoFuncionario;
    }

    /**
     * @param cargoFuncionario the cargoFuncionario to set
     */
    public void setCargoFuncionario(String cargoFuncionario) {
        this.cargoFuncionario = cargoFuncionario;
    }

    /**
     * @return the nombresFuncionario
     */
    public String getNombresFuncionario() {
        return nombresFuncionario;
    }

    /**
     * @param nombresFuncionario the nombresFuncionario to set
     */
    public void setNombresFuncionario(String nombresFuncionario) {
        this.nombresFuncionario = nombresFuncionario;
    }

    /**
     * @return the tipoDeclarante
     */
    public String getTipoDeclarante() {
        return tipoDeclarante;
    }

    /**
     * @param tipoDeclarante the tipoDeclarante to set
     */
    public void setTipoDeclarante(String tipoDeclarante) {
        this.tipoDeclarante = tipoDeclarante;
    }

    /**
     * @return the tipoDeclaranteJuridico
     */
    public String getTipoDeclaranteJuridico() {
        return tipoDeclaranteJuridico;
    }

    /**
     * @param tipoDeclaranteJuridico the tipoDeclaranteJuridico to set
     */
    public void setTipoDeclaranteJuridico(String tipoDeclaranteJuridico) {
        this.tipoDeclaranteJuridico = tipoDeclaranteJuridico;
    }

    /**
     * @return the claseDocIdentidadDenunciante
     */
    public String getClaseDocIdentidadDenunciante() {
        return claseDocIdentidadDenunciante;
    }

    /**
     * @param claseDocIdentidadDenunciante the claseDocIdentidadDenunciante to
     * set
     */
    public void setClaseDocIdentidadDenunciante(String claseDocIdentidadDenunciante) {
        this.claseDocIdentidadDenunciante = claseDocIdentidadDenunciante;
    }

    /**
     * @return the numDocIdentidadDenunciante
     */
    public String getNumDocIdentidadDenunciante() {
        return numDocIdentidadDenunciante;
    }

    /**
     * @param numDocIdentidadDenunciante the numDocIdentidadDenunciante to set
     */
    public void setNumDocIdentidadDenunciante(String numDocIdentidadDenunciante) {
        this.numDocIdentidadDenunciante = numDocIdentidadDenunciante;
    }

    /**
     * @return the claseDocIdentidadTestigo1
     */
    public String getClaseDocIdentidadTestigo1() {
        return claseDocIdentidadTestigo1;
    }

    /**
     * @param claseDocIdentidadTestigo1 the claseDocIdentidadTestigo1 to set
     */
    public void setClaseDocIdentidadTestigo1(String claseDocIdentidadTestigo1) {
        this.claseDocIdentidadTestigo1 = claseDocIdentidadTestigo1;
    }

    /**
     * @return the claseDocIdentidadTestigo2
     */
    public String getClaseDocIdentidadTestigo2() {
        return claseDocIdentidadTestigo2;
    }

    /**
     * @param claseDocIdentidadTestigo2 the claseDocIdentidadTestigo2 to set
     */
    public void setClaseDocIdentidadTestigo2(String claseDocIdentidadTestigo2) {
        this.claseDocIdentidadTestigo2 = claseDocIdentidadTestigo2;
    }

    /**
     * @return the nombresFuncionarioAutoriza
     */
    public String getNombresFuncionarioAutoriza() {
        return nombresFuncionarioAutoriza;
    }

    /**
     * @param nombresFuncionarioAutoriza the nombresFuncionarioAutoriza to set
     */
    public void setNombresFuncionarioAutoriza(String nombresFuncionarioAutoriza) {
        this.nombresFuncionarioAutoriza = nombresFuncionarioAutoriza;
    }

    /**
     * @return the docAntecedente
     */
    public String getDocAntecedente() {
        return docAntecedente;
    }

    /**
     * @param docAntecedente the docAntecedente to set
     */
    public void setDocAntecedente(String docAntecedente) {
        this.docAntecedente = docAntecedente;
    }

    /**
     * @return the numCertificadoDefuncion
     */
    public String getNumCertificadoDefuncion() {
        return numCertificadoDefuncion;
    }

    /**
     * @param numCertificadoDefuncion the numCertificadoDefuncion to set
     */
    public void setNumCertificadoDefuncion(String numCertificadoDefuncion) {
        this.numCertificadoDefuncion = numCertificadoDefuncion;
    }

    /**
     * @return the notas
     */
    public String getNotas() {
        return notas;
    }

    /**
     * @param notas the notas to set
     */
    public void setNotas(String notas) {
        this.notas = notas;
    }

    /**
     * @return the paisDefuncion
     */
    public Integer getPaisDefuncion() {
        return paisDefuncion;
    }

    /**
     * @param paisDefuncion the paisDefuncion to set
     */
    public void setPaisDefuncion(Integer paisDefuncion) {
        this.paisDefuncion = paisDefuncion;
    }

    /**
     * @return the deptoDefuncion
     */
    public Short getDeptoDefuncion() {
        return deptoDefuncion;
    }

    /**
     * @param deptoDefuncion the deptoDefuncion to set
     */
    public void setDeptoDefuncion(Short deptoDefuncion) {
        this.deptoDefuncion = deptoDefuncion;
    }

    /**
     * @return the mpioDefuncion
     */
    public Integer getMpioDefuncion() {
        return mpioDefuncion;
    }

    /**
     * @param mpioDefuncion the mpioDefuncion to set
     */
    public void setMpioDefuncion(Integer mpioDefuncion) {
        this.mpioDefuncion = mpioDefuncion;
    }

    /*HU-39
    Raul Barrios 20221120
    Se agrega campo para determinar quien modificó el registro por ultima vez */
    public String getUsuarioModificacion() {
        return usuarioModificacion;
    }

    /*HU-39
    Raul Barrios 20221120
    Se agrega campo para determinar quien modificó el registro por ultima vez */
    public void setUsuarioModificacion(String usuarioModificacion) {
        this.usuarioModificacion = usuarioModificacion;
    }

    /*HU-39
    Raul Barrios 20221120
    Se agrega campo para la descripcion del estado del RC*/
    public String getDescripcionEstado() {
        return descripcionEstado;
    }

    /*HU-39
    Raul Barrios 20221120
    Se agrega campo para la descripcion del estado del RC*/
    public void setDescripcionEstado(String descripcionEstado) {
        this.descripcionEstado = descripcionEstado;
    }

    public Date getFechaDigitalizacion() {
        return fechaDigitalizacion;
    }

    public void setFechaDigitalizacion(Date fechaDigitalizacion) {
        this.fechaDigitalizacion = fechaDigitalizacion;
    }

    public Date getFechaHoraFirmaDigital() {
        return fechaHoraFirmaDigital;
    }

    public void setFechaHoraFirmaDigital(Date fechaHoraFirmaDigital) {
        this.fechaHoraFirmaDigital = fechaHoraFirmaDigital;
    }

    public String getCodTipoEventoRCX() {
        return codTipoEventoRCX;
    }

    public void setCodTipoEventoRCX(String codTipoEventoRCX) {
        this.codTipoEventoRCX = codTipoEventoRCX;
    }
    
    
    
}
