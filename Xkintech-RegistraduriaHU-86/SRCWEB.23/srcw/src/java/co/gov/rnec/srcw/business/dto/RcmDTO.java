package co.gov.rnec.srcw.business.dto;

import java.util.Date;
import java.util.List;
import co.gov.rnec.srcw.model.Rcm;

/**
* <p>Modificación:</p>
* <ul>
* <li>Se renombra el atributo nombresYApellidos a {@link #nombresYApellidosContrayente nombresYApellidosContrayente}
* junto con sus metodos get y set</li>
* <li>Se añade el atributo {@link #nombresYApellidosDeLaContrayente nombresYApellidosDeLaContrayente}
* junto con sus metodos get y set</li>
* </ul>
* <p>José Polo - 2018-03-15.</p>
* 
* @author 
*/
public class RcmDTO {

    private Integer idRCM;
    
    private String claseDocContrayente;
    private String numDocContrayente;
    private String primerApellidoContrayente;
    private String segundoApellidoContrayente;
    private String primerNombreContrayente;
    private String segundoNombreContrayente;
    
    private String claseDocDeLaContrayente;
    private String numDocDeLaContrayente;
    private String primerApellidoDeLaContrayente;
    private String segundoApellidoDeLaContrayente;
    private String primerNombreDeLaContrayente;
    private String segundoNombreDeLaContrayente;
    
    private String tipoDeclarante;
    private String codDeclaranteJuridico;
    private String claseDocDeclarante;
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

    private Date fechaInscripcion;
    private Date fechaCelebracionMatrimonio;
    private Date fechaNacElContrayente;
    private Date fechaNacLaContrayente;
    private Date fechaOtorgamiento;
    
    private String codOficina;
    private String descripcionOficina;
    private Integer codPais;
    private String descPais;
    private String descDepto;
    private String descMpio;
    private String grupoSanguineo;
    private String factorRh;
    private List<Rcm> listaTipoOficinas;
    private String serial;
    private Integer tomo;
    private Integer folio;
    private String descripCorregimiento;
    private String sexo;
    private String lugarDeCelebracion;
    private String nombresYApellidosContrayente;
    private String nombresYApellidosDeLaContrayente;
    private String tipoEventoRCX;
    private String estado;
    private String fuente;
    
    private String funcionarioQueAutoriza;
    private String claseMatrimonio;
    private String tipoDocAntecedente;
    private String numDocAntecendente;
    private String entidadCapitulaciones;
    private String entidadCapitulacionesDescripcion;
    private String numNotaria;
    private String numEscritura;
    private String notas;

    /*HU-39 
    Raul Barrios 20221120
    Se agregan campos para determinar quien modificó el registro por ultima vez
    y la descripcion del estado*/
    private String usuarioModificacion;    
    private String descripcionEstado;    
    private Date fechaDigitalizacion;
    private Date fechaHoraFirmaDigital;
    private String codTipoEventoRCX;

    
    
    /**
     * @return the idRCM
     */
    public Integer getIdRCM() {
        return idRCM;
    }

    /**
     * @param idRCM the idRCM to set
     */
    public void setIdRCM(Integer idRCM) {
        this.idRCM = idRCM;
    }
    
    public String getClaseDocContrayente() {
        return claseDocContrayente;
    }
    
    public void setClaseDocContrayente(String claseDocContrayente) {
        this.claseDocContrayente = claseDocContrayente;
    }
    
    public String getClaseDocDeLaContrayente() {
        return claseDocDeLaContrayente;
    }
    
    public void setClaseDocDeLaContrayente(String claseDocDeLaContrayente) {
        this.claseDocDeLaContrayente = claseDocDeLaContrayente;
    }
    
    /**
     * @return the numDocContrayente
     */
    public String getNumDocContrayente() {
        return numDocContrayente;
    }

    /**
     * @param numDocContrayente the numDocContrayente to set
     */
    public void setNumDocContrayente(String numDocContrayente) {
        this.numDocContrayente = numDocContrayente;
    }

    /**
     * @return the primerApellidoContrayente
     */
    public String getPrimerApellidoContrayente() {
        return primerApellidoContrayente;
    }

    /**
     * @param primerApellidoContrayente the primerApellidoContrayente to set
     */
    public void setPrimerApellidoContrayente(String primerApellidoContrayente) {
        this.primerApellidoContrayente = primerApellidoContrayente;
    }

    /**
     * @return the segundoApellidoContrayente
     */
    public String getSegundoApellidoContrayente() {
        return segundoApellidoContrayente;
    }

    /**
     * @param segundoApellidoContrayente the segundoApellidoContrayente to set
     */
    public void setSegundoApellidoContrayente(String segundoApellidoContrayente) {
        this.segundoApellidoContrayente = segundoApellidoContrayente;
    }

    /**
     * @return the primerNombreContrayente
     */
    public String getPrimerNombreContrayente() {
        return primerNombreContrayente;
    }

    /**
     * @param primerNombreContrayente the primerNombreContrayente to set
     */
    public void setPrimerNombreContrayente(String primerNombreContrayente) {
        this.primerNombreContrayente = primerNombreContrayente;
    }

    /**
     * @return the segundoNombreContrayente
     */
    public String getSegundoNombreContrayente() {
        return segundoNombreContrayente;
    }

    /**
     * @param segundoNombreContrayente the segundoNombreContrayente to set
     */
    public void setSegundoNombreContrayente(String segundoNombreContrayente) {
        this.segundoNombreContrayente = segundoNombreContrayente;
    }

    /**
     * @return the numDocDeLaContrayente
     */
    public String getNumDocDeLaContrayente() {
        return numDocDeLaContrayente;
    }

    /**
     * @param numDocDeLaContrayente the numDocDeLaContrayente to set
     */
    public void setNumDocDeLaContrayente(String numDocDeLaContrayente) {
        this.numDocDeLaContrayente = numDocDeLaContrayente;
    }

    /**
     * @return the primerApellidoDeLaContrayente
     */
    public String getPrimerApellidoDeLaContrayente() {
        return primerApellidoDeLaContrayente;
    }

    /**
     * @param primerApellidoDeLaContrayente the primerApellidoDeLaContrayente to set
     */
    public void setPrimerApellidoDeLaContrayente(String primerApellidoDeLaContrayente) {
        this.primerApellidoDeLaContrayente = primerApellidoDeLaContrayente;
    }

    /**
     * @return the segundoApellidoDeLaContrayente
     */
    public String getSegundoApellidoDeLaContrayente() {
        return segundoApellidoDeLaContrayente;
    }

    /**
     * @param segundoApellidoDeLaContrayente the segundoApellidoDeLaContrayente to set
     */
    public void setSegundoApellidoDeLaContrayente(String segundoApellidoDeLaContrayente) {
        this.segundoApellidoDeLaContrayente = segundoApellidoDeLaContrayente;
    }

    /**
     * @return the primerNombreDeLaContrayente
     */
    public String getPrimerNombreDeLaContrayente() {
        return primerNombreDeLaContrayente;
    }

    /**
     * @param primerNombreDeLaContrayente the primerNombreDeLaContrayente to set
     */
    public void setPrimerNombreDeLaContrayente(String primerNombreDeLaContrayente) {
        this.primerNombreDeLaContrayente = primerNombreDeLaContrayente;
    }

    /**
     * @return the segundoNombreDeLaContrayente
     */
    public String getSegundoNombreDeLaContrayente() {
        return segundoNombreDeLaContrayente;
    }

    /**
     * @param segundoNombreDeLaContrayente the segundoNombreDeLaContrayente to set
     */
    public void setSegundoNombreDeLaContrayente(String segundoNombreDeLaContrayente) {
        this.segundoNombreDeLaContrayente = segundoNombreDeLaContrayente;
    }
    
    public String getTipoDeclarante() {
        return tipoDeclarante;
    }
    
    public void setTipoDeclarante(String tipoDeclarante) {
        this.tipoDeclarante = tipoDeclarante;
    }
    
    public String getCodDeclaranteJuridico() {
        return codDeclaranteJuridico;
    }
    
    public void setCodDeclaranteJuridico(String codDeclaranteJuridico) {
        this.codDeclaranteJuridico = codDeclaranteJuridico;
    }
    
    public String getClaseDocDeclarante() {
        return claseDocDeclarante;
    }
    
    public void setClaseDocDeclarante(String claseDocDeclarante) {
        this.claseDocDeclarante = claseDocDeclarante;
    }
    
    /**
     * @return the numDocIdentidadDeclarante
     */
    public String getNumDocIdentidadDeclarante() {
        return numDocIdentidadDeclarante;
    }

    /**
     * @param numDocIdentidadDeclarante the numDocIdentidadDeclarante to set
     */
    public void setNumDocIdentidadDeclarante(String numDocIdentidadDeclarante) {
        this.numDocIdentidadDeclarante = numDocIdentidadDeclarante;
    }

    /**
     * @return the primerApellidoDeclarante
     */
    public String getPrimerApellidoDeclarante() {
        return primerApellidoDeclarante;
    }

    /**
     * @param primerApellidoDeclarante the primerApellidoDeclarante to set
     */
    public void setPrimerApellidoDeclarante(String primerApellidoDeclarante) {
        this.primerApellidoDeclarante = primerApellidoDeclarante;
    }

    /**
     * @return the segundoApellidoDeclarante
     */
    public String getSegundoApellidoDeclarante() {
        return segundoApellidoDeclarante;
    }

    /**
     * @param segundoApellidoDeclarante the segundoApellidoDeclarante to set
     */
    public void setSegundoApellidoDeclarante(String segundoApellidoDeclarante) {
        this.segundoApellidoDeclarante = segundoApellidoDeclarante;
    }

    /**
     * @return the primerNombreDeclarante
     */
    public String getPrimerNombreDeclarante() {
        return primerNombreDeclarante;
    }

    /**
     * @param primerNombreDeclarante the primerNombreDeclarante to set
     */
    public void setPrimerNombreDeclarante(String primerNombreDeclarante) {
        this.primerNombreDeclarante = primerNombreDeclarante;
    }

    /**
     * @return the segundoNombreDeclarante
     */
    public String getSegundoNombreDeclarante() {
        return segundoNombreDeclarante;
    }

    /**
     * @param segundoNombreDeclarante the segundoNombreDeclarante to set
     */
    public void setSegundoNombreDeclarante(String segundoNombreDeclarante) {
        this.segundoNombreDeclarante = segundoNombreDeclarante;
    }

    /**
     * @return the numDocIdentidadTestigo1
     */
    public String getNumDocIdentidadTestigo1() {
        return numDocIdentidadTestigo1;
    }

    /**
     * @param numDocIdentidadTestigo1 the numDocIdentidadTestigo1 to set
     */
    public void setNumDocIdentidadTestigo1(String numDocIdentidadTestigo1) {
        this.numDocIdentidadTestigo1 = numDocIdentidadTestigo1;
    }

    /**
     * @return the primerApellidoTestigo1
     */
    public String getPrimerApellidoTestigo1() {
        return primerApellidoTestigo1;
    }

    /**
     * @param primerApellidoTestigo1 the primerApellidoTestigo1 to set
     */
    public void setPrimerApellidoTestigo1(String primerApellidoTestigo1) {
        this.primerApellidoTestigo1 = primerApellidoTestigo1;
    }

    /**
     * @return the segundoApellidoTestigo1
     */
    public String getSegundoApellidoTestigo1() {
        return segundoApellidoTestigo1;
    }

    /**
     * @param segundoApellidoTestigo1 the segundoApellidoTestigo1 to set
     */
    public void setSegundoApellidoTestigo1(String segundoApellidoTestigo1) {
        this.segundoApellidoTestigo1 = segundoApellidoTestigo1;
    }

    /**
     * @return the primerNombreTestigo1
     */
    public String getPrimerNombreTestigo1() {
        return primerNombreTestigo1;
    }

    /**
     * @param primerNombreTestigo1 the primerNombreTestigo1 to set
     */
    public void setPrimerNombreTestigo1(String primerNombreTestigo1) {
        this.primerNombreTestigo1 = primerNombreTestigo1;
    }

    /**
     * @return the segundoNombreTestigo1
     */
    public String getSegundoNombreTestigo1() {
        return segundoNombreTestigo1;
    }

    /**
     * @param segundoNombreTestigo1 the segundoNombreTestigo1 to set
     */
    public void setSegundoNombreTestigo1(String segundoNombreTestigo1) {
        this.segundoNombreTestigo1 = segundoNombreTestigo1;
    }

    /**
     * @return the particulaTestigo1
     */
    public String getParticulaTestigo1() {
        return particulaTestigo1;
    }

    /**
     * @param particulaTestigo1 the particulaTestigo1 to set
     */
    public void setParticulaTestigo1(String particulaTestigo1) {
        this.particulaTestigo1 = particulaTestigo1;
    }

    /**
     * @return the numDocIdentidadTestigo2
     */
    public String getNumDocIdentidadTestigo2() {
        return numDocIdentidadTestigo2;
    }

    /**
     * @param numDocIdentidadTestigo2 the numDocIdentidadTestigo2 to set
     */
    public void setNumDocIdentidadTestigo2(String numDocIdentidadTestigo2) {
        this.numDocIdentidadTestigo2 = numDocIdentidadTestigo2;
    }

    /**
     * @return the primerApellidoTestigo2
     */
    public String getPrimerApellidoTestigo2() {
        return primerApellidoTestigo2;
    }

    /**
     * @param primerApellidoTestigo2 the primerApellidoTestigo2 to set
     */
    public void setPrimerApellidoTestigo2(String primerApellidoTestigo2) {
        this.primerApellidoTestigo2 = primerApellidoTestigo2;
    }

    /**
     * @return the segundoApellidoTestigo2
     */
    public String getSegundoApellidoTestigo2() {
        return segundoApellidoTestigo2;
    }

    /**
     * @param segundoApellidoTestigo2 the segundoApellidoTestigo2 to set
     */
    public void setSegundoApellidoTestigo2(String segundoApellidoTestigo2) {
        this.segundoApellidoTestigo2 = segundoApellidoTestigo2;
    }

    /**
     * @return the primerNombreTestigo2
     */
    public String getPrimerNombreTestigo2() {
        return primerNombreTestigo2;
    }

    /**
     * @param primerNombreTestigo2 the primerNombreTestigo2 to set
     */
    public void setPrimerNombreTestigo2(String primerNombreTestigo2) {
        this.primerNombreTestigo2 = primerNombreTestigo2;
    }

    /**
     * @return the segundoNombreTestigo2
     */
    public String getSegundoNombreTestigo2() {
        return segundoNombreTestigo2;
    }

    /**
     * @param segundoNombreTestigo2 the segundoNombreTestigo2 to set
     */
    public void setSegundoNombreTestigo2(String segundoNombreTestigo2) {
        this.segundoNombreTestigo2 = segundoNombreTestigo2;
    }

    /**
     * @return the particulaTestigo2
     */
    public String getParticulaTestigo2() {
        return particulaTestigo2;
    }

    /**
     * @param particulaTestigo2 the particulaTestigo2 to set
     */
    public void setParticulaTestigo2(String particulaTestigo2) {
        this.particulaTestigo2 = particulaTestigo2;
    }

    /**
     * @return the fechaInscripcion
     */
    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }

    /**
     * @param fechaInscripcion the fechaInscripcion to set
     */
    public void setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    /**
     * @return the fechaCelebracionMatrimonio
     */
    public Date getFechaCelebracionMatrimonio() {
        return fechaCelebracionMatrimonio;
    }

    /**
     * @param fechaCelebracionMatrimonio the fechaCelebracionMatrimonio to set
     */
    public void setFechaCelebracionMatrimonio(Date fechaCelebracionMatrimonio) {
        this.fechaCelebracionMatrimonio = fechaCelebracionMatrimonio;
    }

    /**
     * @return the fechaNacElContrayente
     */
    public Date getFechaNacElContrayente() {
        return fechaNacElContrayente;
    }

    /**
     * @param fechaNacElContrayente the fechaNacElContrayente to set
     */
    public void setFechaNacElContrayente(Date fechaNacElContrayente) {
        this.fechaNacElContrayente = fechaNacElContrayente;
    }

    /**
     * @return the fechaNacLaContrayente
     */
    public Date getFechaNacLaContrayente() {
        return fechaNacLaContrayente;
    }

    /**
     * @param fechaNacLaContrayente the fechaNacLaContrayente to set
     */
    public void setFechaNacLaContrayente(Date fechaNacLaContrayente) {
        this.fechaNacLaContrayente = fechaNacLaContrayente;
    }

    /**
     * @return the codOficina
     */
    public String getCodOficina() {
        return codOficina;
    }

    /**
     * @param codOficina the codOficina to set
     */
    public void setCodOficina(String codOficina) {
        this.codOficina = codOficina;
    }

    /**
     * @return the descripcionOficina
     */
    public String getDescripcionOficina() {
        return descripcionOficina;
    }

    /**
     * @param descripcionOficina the descripcionOficina to set
     */
    public void setDescripcionOficina(String descripcionOficina) {
        this.descripcionOficina = descripcionOficina;
    }

    /**
     * @return the codPais
     */
    public Integer getCodPais() {
        return codPais;
    }

    /**
     * @param codPais the codPais to set
     */
    public void setCodPais(Integer codPais) {
        this.codPais = codPais;
    }

    /**
     * @return the descPais
     */
    public String getDescPais() {
        return descPais;
    }

    /**
     * @param descPais the descPais to set
     */
    public void setDescPais(String descPais) {
        this.descPais = descPais;
    }

    /**
     * @return the descDepto
     */
    public String getDescDepto() {
        return descDepto;
    }

    /**
     * @param descDepto the descDepto to set
     */
    public void setDescDepto(String descDepto) {
        this.descDepto = descDepto;
    }

    /**
     * @return the descMpio
     */
    public String getDescMpio() {
        return descMpio;
    }

    /**
     * @param descMpio the descMpio to set
     */
    public void setDescMpio(String descMpio) {
        this.descMpio = descMpio;
    }

    /**
     * @return the grupoSanguineo
     */
    public String getGrupoSanguineo() {
        return grupoSanguineo;
    }

    /**
     * @param grupoSanguineo the grupoSanguineo to set
     */
    public void setGrupoSanguineo(String grupoSanguineo) {
        this.grupoSanguineo = grupoSanguineo;
    }

    /**
     * @return the factorRh
     */
    public String getFactorRh() {
        return factorRh;
    }

    /**
     * @param factorRh the factorRh to set
     */
    public void setFactorRh(String factorRh) {
        this.factorRh = factorRh;
    }

    /**
     * @return the listaTipoOficinas
     */
    public List<Rcm> getListaTipoOficinas() {
        return listaTipoOficinas;
    }

    /**
     * @param listaTipoOficinas the listaTipoOficinas to set
     */
    public void setListaTipoOficinas(List<Rcm> listaTipoOficinas) {
        this.listaTipoOficinas = listaTipoOficinas;
    }

    /**
     * @return the serial
     */
    public String getSerial() {
        return serial;
    }

    /**
     * @param serial the serial to set
     */
    public void setSerial(String serial) {
        this.serial = serial;
    }

    /**
     * @return the tomo
     */
    public Integer getTomo() {
        return tomo;
    }

    /**
     * @param tomo the tomo to set
     */
    public void setTomo(Integer tomo) {
        this.tomo = tomo;
    }

    /**
     * @return the folio
     */
    public Integer getFolio() {
        return folio;
    }

    /**
     * @param folio the folio to set
     */
    public void setFolio(Integer folio) {
        this.folio = folio;
    }

    /**
     * @return the descripCorregimiento
     */
    public String getDescripCorregimiento() {
        return descripCorregimiento;
    }

    /**
     * @param descripCorregimiento the descripCorregimiento to set
     */
    public void setDescripCorregimiento(String descripCorregimiento) {
        this.descripCorregimiento = descripCorregimiento;
    }

    /**
     * @return the sexo
     */
    public String getSexo() {
        return sexo;
    }

    /**
     * @param sexo the sexo to set
     */
    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    /**
     * @return the lugarDeCelebracion
     */
    public String getLugarDeCelebracion() {
        return lugarDeCelebracion;
    }

    /**
     * @param lugarDeCelebracion the lugarDeCelebracion to set
     */
    public void setLugarDeCelebracion(String lugarDeCelebracion) {
        this.lugarDeCelebracion = lugarDeCelebracion;
    }

    /**
     * @return the nombresYApellidosContrayente
     */
    public String getNombresYApellidosContrayente() {
        return nombresYApellidosContrayente;
    }

    /**
     * @param nombresYApellidosContrayente the nombresYApellidosContrayente to set
     */
    public void setNombresYApellidosContrayente(String nombresYApellidosContrayente) {
        this.nombresYApellidosContrayente = nombresYApellidosContrayente;
    }

    /**
     * @return the tipoEventoRCX
     */
    public String getTipoEventoRCX() {
        return tipoEventoRCX;
    }

    /**
     * @param tipoEventoRCX the tipoEventoRCX to set
     */
    public void setTipoEventoRCX(String tipoEventoRCX) {
        this.tipoEventoRCX = tipoEventoRCX;
    }

    /**
     * @return the estado
     */
    public String getEstado() {
        return estado;
    }

    /**
     * @param estado the estado to set
     */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * @return the fuente
     */
    public String getFuente() {
        return fuente;
    }

    /**
     * @param fuente the fuente to set
     */
    public void setFuente(String fuente) {
        this.fuente = fuente;
    }
    
    public Date getFechaOtorgamiento() {
        return fechaOtorgamiento;
    }
    
    public void setFechaOtorgamiento(Date fechaOtorgamiento) {
        this.fechaOtorgamiento = fechaOtorgamiento;
    }
    
    public String getFuncionarioQueAutoriza() {
        return funcionarioQueAutoriza;
    }
    
    public void setFuncionarioQueAutoriza(String funcionarioQueAutoriza) {
        this.funcionarioQueAutoriza = funcionarioQueAutoriza;
    }
    
    public String getClaseMatrimonio() {
        return claseMatrimonio;
    }
    
    public void setClaseMatrimonio(String claseMatrimonio) {
        this.claseMatrimonio = claseMatrimonio;
    }
    
    public String getTipoDocAntecedente() {
        return tipoDocAntecedente;
    }
    
    public void setTipoDocAntecedente(String tipoDocAntecedente) {
        this.tipoDocAntecedente = tipoDocAntecedente;
    }
    
    public String getNumDocAntecendente() {
        return numDocAntecendente;
    }
    
    public void setNumDocAntecendente(String numDocAntecendente) {
        this.numDocAntecendente = numDocAntecendente;
    }
    
    public String getEntidadCapitulaciones() {
        return entidadCapitulaciones;
    }
    
    public void setEntidadCapitulaciones(String entidadCapitulaciones) {
        this.entidadCapitulaciones = entidadCapitulaciones;
    }
    
    public String getEntidadCapitulacionesDescripcion() {
        return entidadCapitulacionesDescripcion;
    }
    
    public void setEntidadCapitulacionesDescripcion(String entidadCapitulacionesDescripcion) {
        this.entidadCapitulacionesDescripcion = entidadCapitulacionesDescripcion;
    }
    
    public String getNumNotaria() {
        return numNotaria;
    }
    
    public void setNumNotaria(String numNotaria) {
        this.numNotaria = numNotaria;
    }
    
    public String getNumEscritura() {
        return numEscritura;
    }
    
    public void setNumEscritura(String numEscritura) {
        this.numEscritura = numEscritura;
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

    public String getNombresYApellidosDeLaContrayente() {
        return nombresYApellidosDeLaContrayente;
    }

    public void setNombresYApellidosDeLaContrayente(String nombresYApellidosDeLaContrayente) {
        this.nombresYApellidosDeLaContrayente = nombresYApellidosDeLaContrayente;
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
