package co.gov.rnec.srcw.business.dto;

import java.util.Date;
import java.util.List;

import co.gov.rnec.srcw.model.Rcn;

/*Modificación : PROYECTO Registraduría
* HU-39
* Raul Barrios 
* 20220909
* Desc: se agrega el atributo de usuario de modificación.
 */
public class RcnDTO {

    private Integer idRCN;
    private String claseDoc;
    private String numeroDocIdentidadInscrito;
    private String otroDocIdentidadInscrito;
    private Date fechaInscripcion;
    private String codOficina;
    private String descripcionOficina;
    private String primerApellidoInscrito;
    private String segundoApellidoInscrito;
    private String primerNombreInscrito;
    private String segundoNombreInscrito;
    
    private String claseDocMadre;
    private String numDocIdentidadMadre;
    private String primerApellidoMadre;
    private String segundoApellidoMadre;
    private String primerNombreMadre;
    private String segundoNombreMadre;
    
    private String claseDocPadre;
    private String numeroDocIdentidadPadre;
    private String primerApellidoPadre;
    private String segundoApellidoPadre;
    private String primerNombrePadre;
    private String segundoNombrePadre;
    
    private String tipoDeclarante;
    private String codDeclaranteJuridico;
    private String claseDocDenunciante;
    private String numDocIdentidadDeclarante;
    private String primerApellidoDeclarante;
    private String segundoApellidoDeclarante;
    private String primerNombreDeclarante;
    private String segundoNombreDeclarante;
    
    private String claseDocTestigo1;
    private String numDocIdentidadTestigo1;
    private String primerApellidoTestigo1;
    private String segundoApellidoTestigo1;
    private String primerNombreTestigo1;
    private String segundoNombreTestigo1;
    private String particulaTestigo1;
    
    private String claseDocTestigo2;
    private String numDocIdentidadTestigo2;
    private String primerApellidoTestigo2;
    private String segundoApellidoTestigo2;
    private String primerNombreTestigo2;
    private String segundoNombreTestigo2;
    private String particulaTestigo2;

    private Date fechaNacimientoInscrito;
    private Integer codPais;
    private Short codDpto;
    private Integer codMpio;
    private Integer codCorreg;
    private String descPais;
    private String descDepto;
    private String descMpio;
    private Integer codPaisSegundaNacionalidad;
    private String descSegundaNacionalidad;
    private Integer codPaisPrimerNacionalidad;
    private String descPrimerNacionalidad;
    private String grupoSanguineo;
    private String factorRh;
    private Integer primeraNacionalidadMadre;
    private Integer segundaNacionalidadMadre;
    private Integer primeraNacionalidadPadre;
    private Integer segundaNacionalidadPadre;
    
    private String tipoDocAntecedente;
    private String numCertificadoNacidoVivo;
    private String nombreFuncionarioAutoriza;
    
    private List<Rcn> listaTipoOficinas;
    private String serial;
    private Integer tomo;
    private Integer folio;
    private String descripCorregimiento;
    private String sexo;
    private String lugarDeNacimiento;
    private String nombresYApellidos;
    private String tipoEventoRCX;
    private String estado;
    private String fuente;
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

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public String getDescripCorregimiento() {
        return descripCorregimiento;
    }

    public void setDescripCorregimiento(String descripCorregimiento) {
        this.descripCorregimiento = descripCorregimiento;
    }

    public Integer getTomo() {
        return tomo;
    }

    public Integer getFolio() {
        return folio;
    }

    public void setTomo(Integer tomo) {
        this.tomo = tomo;
    }

    public void setFolio(Integer folio) {
        this.folio = folio;
    }

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public Integer getIdRCN() {
        return idRCN;
    }

    public void setIdRCN(Integer idRCN) {
        this.idRCN = idRCN;
    }

    public String getTipoEventoRCX() {
        return tipoEventoRCX;
    }

    public void setTipoEventoRCX(String tipoEventoRCX) {
        this.tipoEventoRCX = tipoEventoRCX;
    }

    public String getClaseDoc() {
        return claseDoc;
    }

    public void setClaseDoc(String claseDoc) {
        this.claseDoc = claseDoc;
    }

    public String getNumeroDocIdentidadInscrito() {
        return numeroDocIdentidadInscrito;
    }

    public void setNumeroDocIdentidadInscrito(String numeroDocIdentidadInscrito) {
        this.numeroDocIdentidadInscrito = numeroDocIdentidadInscrito;
    }

    public String getOtroDocIdentidadInscrito() {
        return otroDocIdentidadInscrito;
    }

    public void setOtroDocIdentidadInscrito(String otroDocIdentidadInscrito) {
        this.otroDocIdentidadInscrito = otroDocIdentidadInscrito;
    }

    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    public String getPrimerApellidoInscrito() {
        return primerApellidoInscrito;
    }
    
    public void setPrimerApellidoInscrito(String primerApellidoInscrito) {
        this.primerApellidoInscrito = primerApellidoInscrito;
    }
    
    public String getSegundoApellidoInscrito() {
        return segundoApellidoInscrito;
    }
    
    public void setSegundoApellidoInscrito(String segundoApellidoInscrito) {
        this.segundoApellidoInscrito = segundoApellidoInscrito;
    }

    public String getPrimerNombreInscrito() {
        return primerNombreInscrito;
    }

    public void setPrimerNombreInscrito(String primerNombreInscrito) {
        this.primerNombreInscrito = primerNombreInscrito;
    }

    public String getSegundoNombreInscrito() {
        return segundoNombreInscrito;
    }

    public void setSegundoNombreInscrito(String segundoNombreInscrito) {
        this.segundoNombreInscrito = segundoNombreInscrito;
    }

    public Date getFechaNacimientoInscrito() {
        return fechaNacimientoInscrito;
    }

    public void setFechaNacimientoInscrito(Date fechaNacimientoInscrito) {
        this.fechaNacimientoInscrito = fechaNacimientoInscrito;
    }

    public List<Rcn> getListaTipoOficinas() {
        return listaTipoOficinas;
    }

    public void setListaTipoOficinas(List<Rcn> listaTipoOficinas) {
        this.listaTipoOficinas = listaTipoOficinas;
    }

    public String getLugarDeNacimiento() {
        return lugarDeNacimiento;
    }

    public void setLugarDeNacimiento(String lugarDeNacimiento) {
        this.lugarDeNacimiento = lugarDeNacimiento;
    }
    
    public String getClaseDocMadre() {
        return claseDocMadre;
    }
    
    public void setClaseDocMadre(String claseDocMadre) {
        this.claseDocMadre = claseDocMadre;
    }
    
    public String getNumDocIdentidadMadre() {
        return numDocIdentidadMadre;
    }

    public void setNumDocIdentidadMadre(String numDocIdentidadMadre) {
        this.numDocIdentidadMadre = numDocIdentidadMadre;
    }

    public String getPrimerApellidoMadre() {
        return primerApellidoMadre;
    }

    public void setPrimerApellidoMadre(String primerApellidoMadre) {
        this.primerApellidoMadre = primerApellidoMadre;
    }

    public String getSegundoApellidoMadre() {
        return segundoApellidoMadre;
    }

    public void setSegundoApellidoMadre(String segundoApellidoMadre) {
        this.segundoApellidoMadre = segundoApellidoMadre;
    }

    public String getPrimerNombreMadre() {
        return primerNombreMadre;
    }

    public void setPrimerNombreMadre(String primerNombreMadre) {
        this.primerNombreMadre = primerNombreMadre;
    }

    public String getSegundoNombreMadre() {
        return segundoNombreMadre;
    }

    public void setSegundoNombreMadre(String segundoNombreMadre) {
        this.segundoNombreMadre = segundoNombreMadre;
    }

    public Integer getPrimeraNacionalidadMadre() {
        return primeraNacionalidadMadre;
    }
    
    public void setPrimeraNacionalidadMadre(Integer primeraNacionalidadMadre) {
        this.primeraNacionalidadMadre = primeraNacionalidadMadre;
    }
    
    public Integer getPrimeraNacionalidadPadre() {
        return primeraNacionalidadPadre;
    }
    
    public void setPrimeraNacionalidadPadre(Integer primeraNacionalidadPadre) {
        this.primeraNacionalidadPadre = primeraNacionalidadPadre;
    }
    
    public String getClaseDocPadre() {
        return claseDocPadre;
    }
    
    public void setClaseDocPadre(String claseDocPadre) {
        this.claseDocPadre = claseDocPadre;
    }
    
    public String getNumeroDocIdentidadPadre() {
        return numeroDocIdentidadPadre;
    }

    public void setNumeroDocIdentidadPadre(String numeroDocIdentidadPadre) {
        this.numeroDocIdentidadPadre = numeroDocIdentidadPadre;
    }

    public String getPrimerApellidoPadre() {
        return primerApellidoPadre;
    }

    public void setPrimerApellidoPadre(String primerApellidoPadre) {
        this.primerApellidoPadre = primerApellidoPadre;
    }

    public String getSegundoApellidoPadre() {
        return segundoApellidoPadre;
    }

    public void setSegundoApellidoPadre(String segundoApellidoPadre) {
        this.segundoApellidoPadre = segundoApellidoPadre;
    }

    public String getPrimerNombrePadre() {
        return primerNombrePadre;
    }

    public void setPrimerNombrePadre(String primerNombrePadre) {
        this.primerNombrePadre = primerNombrePadre;
    }

    public String getSegundoNombrePadre() {
        return segundoNombrePadre;
    }

    public void setSegundoNombrePadre(String segundoNombrePadre) {
        this.segundoNombrePadre = segundoNombrePadre;
    }
    
    public Integer getSegundaNacionalidadMadre() {
        return segundaNacionalidadMadre;
    }
    
    public void setSegundaNacionalidadMadre(Integer segundaNacionalidadMadre) {
        this.segundaNacionalidadMadre = segundaNacionalidadMadre;
    }
    
    public Integer getSegundaNacionalidadPadre() {
        return segundaNacionalidadPadre;
    }
    
    public void setSegundaNacionalidadPadre(Integer segundaNacionalidadPadre) {
        this.segundaNacionalidadPadre = segundaNacionalidadPadre;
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
    
    public String getClaseDocDenunciante() {
        return claseDocDenunciante;
    }
    
    public void setClaseDocDenunciante(String claseDocDenunciante) {
        this.claseDocDenunciante = claseDocDenunciante;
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
    
    public String getClaseDocTestigo1() {
        return claseDocTestigo1;
    }
    
    public void setClaseDocTestigo1(String claseDocTestigo1) {
        this.claseDocTestigo1 = claseDocTestigo1;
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
    
    public String getClaseDocTestigo2() {
        return claseDocTestigo2;
    }
    
    public void setClaseDocTestigo2(String claseDocTestigo2) {
        this.claseDocTestigo2 = claseDocTestigo2;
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
    
    public Integer getCodPaisSegundaNacionalidad() {
        return codPaisSegundaNacionalidad;
    }
    
    public void setCodPaisSegundaNacionalidad(Integer codPaisSegundaNacionalidad) {
        this.codPaisSegundaNacionalidad = codPaisSegundaNacionalidad;
    }
    
    public Integer getCodPais() {
        return codPais;
    }
    
    public void setCodPais(Integer codPais) {
        this.codPais = codPais;
    }
    
    public Short getCodDpto() {
        return codDpto;
    }
    
    public void setCodDpto(Short codDpto) {
        this.codDpto = codDpto;
    }
    
    public Integer getCodMpio() {
        return codMpio;
    }
    
    public void setCodMpio(Integer codMpio) {
        this.codMpio = codMpio;
    }
    
    public Integer getCodCorreg() {
        return codCorreg;
    }
    
    public void setCodCorreg(Integer codCorreg) {
        this.codCorreg = codCorreg;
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

    public String getNombresYApellidos() {
        return nombresYApellidos;
    }

    public void setNombresYApellidos(String nombresYApellidos) {
        this.nombresYApellidos = nombresYApellidos;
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
    
    public String getTipoDocAntecedente() {
        return tipoDocAntecedente;
    }
    
    public void setTipoDocAntecedente(String tipoDocAntecedente) {
        this.tipoDocAntecedente = tipoDocAntecedente;
    }
    
    public String getNumCertificadoNacidoVivo() {
        return numCertificadoNacidoVivo;
    }
    
    public void setNumCertificadoNacidoVivo(String numCertificadoNacidoVivo) {
        this.numCertificadoNacidoVivo = numCertificadoNacidoVivo;
    }
    
    public String getNombreFuncionarioAutoriza() {
        return nombreFuncionarioAutoriza;
    }
    
    public void setNombreFuncionarioAutoriza(String nombreFuncionarioAutoriza) {
        this.nombreFuncionarioAutoriza = nombreFuncionarioAutoriza;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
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
