/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.capturafirmahuellaimplicados;

/**
 * Objeto dto que se usa para cargar el segmento del inscrito
 * @author EDUARDO
 */
public class ImplicadoInscritoDto extends ImplicadosDto {

    /**
     * Bandera que indica si tiene imposibilidad en la huella plantar
     */
    private boolean huellaPlantar;
    /**
     * Bandera que indica si tiene imposibilidad en la huella digital izquierda
     */
    private boolean huellaDigitalIzquierda;
    /**
     * Bandera que indica si tiene imposibilidad en la huella digital derecha
     */
    private boolean huellaDigitalDerecha;
    /**
     * Descripción de la dificultad huella plantar
     */
    private String dificultadTecnicaPlantarDescripcion;
    /**
     * Descripción de la dificultad huella izquierda
     */
    private String dificultadTecnicaHuellaIzqDescripcion;
    /**
     * Descripción de la dificultad huella derecha
     */
    private String dificultadTecnicaHuellaDerDescripcion;
    /**
     * Edad del inscrito
     */
    private Integer edad;
    /**
     * Bandera que es true cuando es menor a un año
     */
    private boolean menorAnio;

    /**
     * Constructor vacío
     */
    public ImplicadoInscritoDto() {
    }

    /**
     * 
     * @return 
     */
    public boolean isHuellaPlantar() {
        return huellaPlantar;
    }

    /**
     * 
     * @param huellaPlantar 
     */
    public void setHuellaPlantar(boolean huellaPlantar) {
        this.huellaPlantar = huellaPlantar;
    }

    /**
     * 
     * @return 
     */
    public boolean isHuellaDigitalIzquierda() {
        return huellaDigitalIzquierda;
    }

    /**
     * 
     * @param huellaDigitalIzquierda 
     */
    public void setHuellaDigitalIzquierda(boolean huellaDigitalIzquierda) {
        this.huellaDigitalIzquierda = huellaDigitalIzquierda;
    }

    /**
     * 
     * @return 
     */
    public boolean isHuellaDigitalDerecha() {
        return huellaDigitalDerecha;
    }

    /**
     * 
     * @param huellaDigitalDerecha 
     */
    public void setHuellaDigitalDerecha(boolean huellaDigitalDerecha) {
        this.huellaDigitalDerecha = huellaDigitalDerecha;
    }

    /**
     * 
     * @return 
     */
    public String getDificultadTecnicaPlantarDescripcion() {
        return dificultadTecnicaPlantarDescripcion;
    }

    /**
     * 
     * @param dificultadTecnicaPlantarDescripcion 
     */
    public void setDificultadTecnicaPlantarDescripcion(String dificultadTecnicaPlantarDescripcion) {
        this.dificultadTecnicaPlantarDescripcion = dificultadTecnicaPlantarDescripcion;
    }

    /**
     * 
     * @return 
     */
    public String getDificultadTecnicaHuellaIzqDescripcion() {
        return dificultadTecnicaHuellaIzqDescripcion;
    }

    /**
     * 
     * @param dificultadTecnicaHuellaIzqDescripcion 
     */
    public void setDificultadTecnicaHuellaIzqDescripcion(String dificultadTecnicaHuellaIzqDescripcion) {
        this.dificultadTecnicaHuellaIzqDescripcion = dificultadTecnicaHuellaIzqDescripcion;
    }

    /**
     * 
     * @return 
     */
    public String getDificultadTecnicaHuellaDerDescripcion() {
        return dificultadTecnicaHuellaDerDescripcion;
    }

    /**
     * 
     * @param dificultadTecnicaHuellaDerDescripcion 
     */
    public void setDificultadTecnicaHuellaDerDescripcion(String dificultadTecnicaHuellaDerDescripcion) {
        this.dificultadTecnicaHuellaDerDescripcion = dificultadTecnicaHuellaDerDescripcion;
    }

    /**
     * 
     * @return 
     */
    public Integer getEdad() {
        return edad;
    }

    /**
     * 
     * @param edad 
     */
    public void setEdad(Integer edad) {
        this.edad = edad;
    }

    /**
     * 
     * @return 
     */
    public boolean isMenorAnio() {
        return menorAnio;
    }

    /**
     * 
     * @param menorAnio 
     */
    public void setMenorAnio(boolean menorAnio) {
        this.menorAnio = menorAnio;
    }

}
