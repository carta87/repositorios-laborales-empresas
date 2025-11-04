package co.gov.rnec.srcw.asociararchivorcx.view;

import co.gov.rnec.srcw.model.TipoDocAntecedente;
import java.io.Serializable;
import java.util.Date;

/**
 * La clase <code>ArchivoAntecedenteRcxBean</code> representa  la vinculacion de un 
 * registro civil con un archivo documento antecedente.
 * <br>Fecha de creación: 09/12/2016
 * 
 * @author Jaime Aguilar
 */
public class ArchivoAntecedenteRcxBean implements Serializable{
   
    private Integer idRcx;
    private Date    fechaInscripcion;
    private String  codOficina;
    private String  inscritoContrayente;
    TipoDocAntecedente tipoDocAntecedente;
    private String  evento;
    private boolean imgAsociada;

    public ArchivoAntecedenteRcxBean() {
    }

    public Integer getIdRcx() {
        return idRcx;
    }

    public void setIdRcx(Integer idRcx) {
        this.idRcx = idRcx;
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

    public String getInscritoContrayente() {
        return inscritoContrayente;
    }

    public void setInscritoContrayente(String inscritoContrayente) {
        this.inscritoContrayente = inscritoContrayente;
    }

    public TipoDocAntecedente getTipoDocAntecedente() {
        return tipoDocAntecedente;
    }

    public void setTipoDocAntecedente(TipoDocAntecedente tipoDocAntecedente) {
        this.tipoDocAntecedente = tipoDocAntecedente;
    }

    public String getEvento() {
        return evento;
    }

    public void setEvento(String evento) {
        this.evento = evento;
    }

    public boolean isImgAsociada() {
        return imgAsociada;
    }

    public void setImgAsociada(boolean imgAsociada) {
        this.imgAsociada = imgAsociada;
    }

    
    
}
