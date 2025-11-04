/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.dto;

import co.gov.rnec.srcw.model.Notas;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>Objeto para gestionar la habilitación en particular del libro de varios.</p>
 * <p>Creado por la HU-85</p>
 * 
 * @author Carlos Tafur - Nitolo - 2023/10/30.
 */
public class NotasDTO {
    
    /**
     * Variable que indica si el objeto está seleccionado o no.
     */
    private boolean seleccionado;
    /**
     * Variable que almacena un objeto de tipo Notas.
     */
    private Notas nota;
    /**
     * Variable que indica si el checkbox asociado al objeto está habilitado o no.
     */
    private boolean habilitadoCheck;
    /**
     * Variable que indica si el campo de texto asociado al objeto está habilitado o no.
     */
    private boolean habilitadoText;
    
    public NotasDTO() {
    
    }
    /**
     * Constructor de la clase NotasDTO.
     * @param nota Objeto de tipo Notas que se asignará a la variable nota.
     */
    public NotasDTO(Notas nota) {
        this.seleccionado = false;
        this.nota = nota;
    }
    /**
     * Método que convierte una lista de objetos Notas en una lista de objetos NotasDTO.
     * @param listado Lista de objetos Notas.
     * @return Una lista de objetos NotasDTO.
     */
    public List<NotasDTO> getListNotasDTO(List<Notas> listado) {
        List<NotasDTO> listadoDTO = new ArrayList<>();
        for (Notas nota : listado) {
            listadoDTO.add(new NotasDTO(nota));
        }
        return listadoDTO;
    }
    /**
     * Método getter para la variable seleccionado.
     * @return El valor de seleccionado.
     */
    public boolean isSeleccionado() {
        return seleccionado;
    }
    /**
     * Método setter para la variable seleccionado.
     * @param seleccionado  El nuevo valor para seleccionado.
     */
    public void setSeleccionado(boolean seleccionado) {
        this.seleccionado = seleccionado;
    }
    /**
     * Método getter para la variable nota.
     * @return El valor de nota.
     */
    public Notas getNota() {
        return nota;
    }
    /**
     * Método setter para la variable nota.
     * @param nota El nuevo valor para nota.
     */
    public void setNota(Notas nota) {
        this.nota = nota;
    }
    /**
     * Método getter para la variable habilitadoCheck.
     * @return El valor de 'habilitadoCheck'.
     */
    public boolean isHabilitadoCheck() {
        return habilitadoCheck;
    }
    /**
     * Método setter para la variable habilitadoCheck.
     * @param habilitadoCheck El nuevo valor para habilitadoCheck. 
     */
    public void setHabilitadoCheck(boolean habilitadoCheck) {
        this.habilitadoCheck = habilitadoCheck;
    }
    /**
     * Método getter para la variable habilitadoText.
     * @return El valor de habilitadoText.
     */
    public boolean isHabilitadoText() {
        return habilitadoText;
    }
    /**
     * Método setter para la variable habilitadoText.
     * @param habilitadoText El nuevo valor para habilitadoText.
     */
    public void setHabilitadoText(boolean habilitadoText) {
        this.habilitadoText = habilitadoText;
    }   
}