/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.capturafirmahuellaimplicados;

import java.io.Serializable;

/**
 * Objeto dto que se utiliza para utilizar la tabla de las imágenes que se
 * relacionan con el rcx
 *
 * @author EDUARDO
 * @param <T>
 */
public class TablaRelacionHuellasDto<T> implements Serializable {

    /**
     * Id
     */
    private Integer id;
    /**
     * Oficina a la que pertenece
     */
    private String ofinica;
    /**
     * Fecha de inscripción
     */
    private String fechaInscripcion;
    /**
     * Nombres
     */
    private String nombres;
    /**
     * Evento
     */
    private String evento;
    /**
     * Tipo declarante
     */
    private String tipoDeclarante;
    /**
     * Objeto de tipo rcx
     */
    private T rcx;

    public TablaRelacionHuellasDto() {
    }

    /**
     *
     * @return
     */
    public String getOfinica() {
        return ofinica;
    }

    /**
     *
     * @param ofinica
     */
    public void setOfinica(String ofinica) {
        this.ofinica = ofinica;
    }

    /**
     *
     * @return
     */
    public String getFechaInscripcion() {
        return fechaInscripcion;
    }

    /**
     *
     * @param fechaInscripcion
     */
    public void setFechaInscripcion(String fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    /**
     *
     * @return
     */
    public String getNombres() {
        return nombres;
    }

    /**
     *
     * @param nombres
     */
    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    /**
     *
     * @return
     */
    public String getEvento() {
        return evento;
    }

    /**
     *
     * @param evento
     */
    public void setEvento(String evento) {
        this.evento = evento;
    }

    /**
     *
     * @return
     */
    public Integer getId() {
        return id;
    }

    /**
     *
     * @param id
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     *
     * @return
     */
    public T getRcx() {
        return rcx;
    }

    /**
     *
     * @param rcx
     */
    public void setRcx(T rcx) {
        this.rcx = rcx;
    }

    /**
     *
     * @return
     */
    public String getTipoDeclarante() {
        return tipoDeclarante;
    }

    /**
     *
     * @param tipoDeclarante
     */
    public void setTipoDeclarante(String tipoDeclarante) {
        this.tipoDeclarante = tipoDeclarante;
    }

}
