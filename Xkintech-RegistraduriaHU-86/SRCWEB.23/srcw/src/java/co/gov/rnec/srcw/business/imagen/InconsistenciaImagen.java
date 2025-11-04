/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.imagen;

import co.gov.rnec.srcw.model.Oficina;
import java.util.Date;

/**
 * Clase para almacenar de forma temporal las inconsistencias de carga
  *
 * <p>Fecha Creación: 04/02/2014.</p>
 *
 * @author Leonardo Herrera Rojas
 */
public class InconsistenciaImagen {

    private Integer id;
    private Oficina codOficina;
    private String lote;
    private Date fechaDigitalizacion;
    private Integer tipo;
    private String texto;
    private String tipoRC;
    private String serial;
    private Date fechaInscripcion;
    private String nombreInscrito;
    private String imagen;
    private String imagenExistente;
    private String tabla;
    private Integer idTabla;
    private Integer orden;

    public InconsistenciaImagen() {
    }

    public InconsistenciaImagen(Integer id) {
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Oficina getCodOficina() {
        return codOficina;
    }

    public void setCodOficina(Oficina codOficina) {
        this.codOficina = codOficina;
    }

    public Integer getTipo() {
        return tipo;
    }

    public void setTipo(Integer tipo) {
        this.tipo = tipo;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public String getTipoRC() {
        return tipoRC;
    }

    public void setTipoRC(String tipoRC) {
        this.tipoRC = tipoRC;
    }

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public Date getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(Date fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    public String getNombreInscrito() {
        return nombreInscrito;
    }

    public void setNombreInscrito(String nombreInscrito) {
        this.nombreInscrito = nombreInscrito;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public String getImagenExistente() {
        return imagenExistente;
    }

    public void setImagenExistente(String imagenExistente) {
        this.imagenExistente = imagenExistente;
    }

    public String getTabla() {
        return tabla;
    }

    public void setTabla(String tabla) {
        this.tabla = tabla;
    }

    public String getLote() {
        return lote;
    }

    public void setLote(String lote) {
        this.lote = lote;
    }

    public Date getFechaDigitalizacion() {
        return fechaDigitalizacion;
    }

    public void setFechaDigitalizacion(Date fechaDigitalizacion) {
        this.fechaDigitalizacion = fechaDigitalizacion;
    }

    public Integer getIdTabla() {
        return idTabla;
    }

    public void setIdTabla(Integer idTabla) {
        this.idTabla = idTabla;
    }

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }
}
