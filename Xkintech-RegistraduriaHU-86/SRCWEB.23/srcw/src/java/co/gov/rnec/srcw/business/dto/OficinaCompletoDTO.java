/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.dto;

import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.TipoOficina;
import java.io.Serializable;

/**
 *
 * Clase que contiene los datos completos de una sola oficina
 *
 * @author Carlos D Escobar
 */
public class OficinaCompletoDTO implements Serializable {

    private static final long serialVersionUID = 11000011L;
    private String codOficina;
    private String descripcion;
    private String codOficinaE;
    private TipoOficina tipoOficina;
    private String TOdescripcion;
    private Integer codPais;
    private Short codDepto;
    private Integer codMunicipio;
    private String descPais;
    private String descDpto;
    private String descMunicipio;

    private OficinaCompletoDTO oficinaAutoriza;

    public OficinaCompletoDTO() {
    }

    /**
     * <p>
     * Carlos D. Escobar
     * <p>
     * 12/08/2019
     * <p>
     * Metodo para obtener el modelo y transformarlo en un DTO
     * 
     *
     * @param modeloOficina
     * @param oficinaAutoriza
     */
    public OficinaCompletoDTO(Oficina modeloOficina, Oficina oficinaAutoriza) {
        if (modeloOficina != null) {
            this.codOficina = modeloOficina.getCodOficina();
            this.descripcion = modeloOficina.getDescripcion();
            this.codOficinaE = modeloOficina.getCodOficinaAutoriza();
            this.tipoOficina = modeloOficina.getTipoOficina() != null ? modeloOficina.getTipoOficina() : null;
            this.TOdescripcion = modeloOficina.getTipoOficina() != null ? modeloOficina.getTipoOficina().getDescripcion() : null;
            this.codPais = modeloOficina.getPais() != null ? modeloOficina.getPais().getCodPais() : null;
            this.codDepto = modeloOficina.getDepto() != null ? modeloOficina.getDepto().getCodDepto() : null;
            this.descPais = modeloOficina.getPais() != null ? modeloOficina.getPais().getDescripcion() : null;
            this.descDpto = modeloOficina.getDepto() != null ? modeloOficina.getDepto().getDescripcion() : null;
            this.oficinaAutoriza = oficinaAutoriza != null ? new OficinaCompletoDTO(oficinaAutoriza, null) : null;
        }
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

    public String getCodOficinaE() {
        return codOficinaE;
    }

    public void setCodOficinaE(String codOficinaE) {
        this.codOficinaE = codOficinaE;
    }

    public TipoOficina getTipoOficina() {
        return tipoOficina;
    }

    public void setTipoOficina(TipoOficina tipoOficina) {
        this.tipoOficina = tipoOficina;
    }

    public String getTOdescripcion() {
        return TOdescripcion;
    }

    public void setTOdescripcion(String TOdescripcion) {
        this.TOdescripcion = TOdescripcion;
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

    public OficinaCompletoDTO getOficinaAutoriza() {
        return oficinaAutoriza;
    }

    public void setOficinaAutoriza(OficinaCompletoDTO oficinaAutoriza) {
        this.oficinaAutoriza = oficinaAutoriza;
    }

    public Integer getCodMunicipio() {
        return codMunicipio;
    }

    public void setCodMunicipio(Integer codMunicipio) {
        this.codMunicipio = codMunicipio;
    }

    public String getDescMunicipio() {
        return descMunicipio;
    }

    public void setDescMunicipio(String descMunicipio) {
        this.descMunicipio = descMunicipio;
    }

}
