package co.gov.rnec.srcw.business.dto;

import java.io.Serializable;
import java.util.List;

import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Oficinaantiguo;
import co.gov.rnec.srcw.model.TipoOficina;

public class OficinaDTO implements Serializable {

    private static final long serialVersionUID = 11000011L;
    private String codOficina;
    private String descripcion;
    private String codOficinaE;
    private String tipoOficina;
    private String TOdescripcion;
    private Integer codPais;
    private Short codDepto;
    private String descPais;
    private String descDpto;

    private List<Oficina> listaOficinas;
    private List<Oficinaantiguo> listaOficinaAntigua;
    private List<TipoOficina> listaTipoOficinas;

    public String getCodOficinaE() {
        return codOficinaE;
    }

    public void setCodOficinaE(String codOficinaE) {
        this.codOficinaE = codOficinaE;
    }

    public List<Oficinaantiguo> getListaOficinaAntigua() {
        return listaOficinaAntigua;
    }

    public void setListaOficinaAntigua(List<Oficinaantiguo> listaOficinaAntigua) {
        this.listaOficinaAntigua = listaOficinaAntigua;
    }

    public List<TipoOficina> getListaTipoOficinas() {
        return listaTipoOficinas;
    }

    public void setListaTipoOficinas(List<TipoOficina> listaTipoOficinas) {
        this.listaTipoOficinas = listaTipoOficinas;
    }

    public String getTipoOficina() {
        return tipoOficina;
    }

    public void setTipoOficina(String tipoOficina) {
        this.tipoOficina = tipoOficina;
    }

    public String getTOdescripcion() {
        return TOdescripcion;
    }

    public void setTOdescripcion(String TOdescripcion) {
        this.TOdescripcion = TOdescripcion;
    }

    public String getCodOficina() {
        return codOficina;
    }

    public void setCodOficina(String codOficina) {
        this.codOficina = codOficina;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;

    }

    public List<Oficina> getListaOficinas() {
        return listaOficinas;
    }

    public void setListaOficinas(List<Oficina> listaOficinas) {
        this.listaOficinas = listaOficinas;
    }

    public Integer getCodPais() {
        return codPais;
    }

    public void setCodPais(Integer codPais) {
        this.codPais = codPais;
    }

    public Short getCodDepto() {
        return codDepto;
    }

    public void setCodDepto(Short codDepto) {
        this.codDepto = codDepto;
    }

    public String getDescPais() {
        return descPais;
    }

    public void setDescPais(String descPais) {
        this.descPais = descPais;
    }

    public String getDescDpto() {
        return descDpto;
    }

    public void setDescDpto(String descDpto) {
        this.descDpto = descDpto;
    }

}
