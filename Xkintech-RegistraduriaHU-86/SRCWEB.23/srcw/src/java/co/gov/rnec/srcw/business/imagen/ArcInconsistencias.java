/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.imagen;

/**
 * Clase para almacenar los archivos de inconsistencias disponibles
 *
 * @author DYD
 */
public class ArcInconsistencias {

    //Nombre del archivo
    private String nombtre;

    public ArcInconsistencias() {
    }

    public ArcInconsistencias(String nombtre) {
        this.nombtre = nombtre;
    }

    /**
     * Getter de variable de clase
     */
    public String getNombtre() {
        return nombtre;
    }

      /**
     * Setter de variable de clase
     *
     * @param nombtre variable de clase
     */
    public void setNombtre(String nombtre) {
        this.nombtre = nombtre;
    }
}
