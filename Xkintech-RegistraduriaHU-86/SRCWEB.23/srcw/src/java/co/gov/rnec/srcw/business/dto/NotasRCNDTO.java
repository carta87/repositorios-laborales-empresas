/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.dto;

import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.TipoAntecedenteNotaRCx;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author carlos.escobar
 */
public class NotasRCNDTO {

    private boolean seleccionado;

    private Notas nota;
    
    private boolean habilitadoCheck;
    
    private boolean habilitadoText;

    public NotasRCNDTO() {
        
    }

    public NotasRCNDTO(Notas nota) {
        this.seleccionado = false;
        this.nota = nota;
    }
    
    

    public List<NotasRCNDTO> getListNotasRCNDTO(List<TipoAntecedenteNotaRCx> listado) {
        List<NotasRCNDTO> listadoDTO = new ArrayList<>();
        for (TipoAntecedenteNotaRCx tipoAntecedenteNotaRCx : listado) {
            listadoDTO.add(new NotasRCNDTO(tipoAntecedenteNotaRCx.getCodNota()));
        }
        return listadoDTO;
    }

    public boolean isSeleccionado() {
        return seleccionado;
    }

    public void setSeleccionado(boolean seleccionado) {
        this.seleccionado = seleccionado;
    }

    public Notas getNota() {
        return nota;
    }

    public void setNota(Notas nota) {
        this.nota = nota;
    }

    public boolean isHabilitadoCheck() {
        return habilitadoCheck;
    }

    public void setHabilitadoCheck(boolean habilitadoCheck) {
        this.habilitadoCheck = habilitadoCheck;
    }

    public boolean isHabilitadoText() {
        return habilitadoText;
    }

    public void setHabilitadoText(boolean habilitadoText) {
        this.habilitadoText = habilitadoText;
    }

    
    
    
}
