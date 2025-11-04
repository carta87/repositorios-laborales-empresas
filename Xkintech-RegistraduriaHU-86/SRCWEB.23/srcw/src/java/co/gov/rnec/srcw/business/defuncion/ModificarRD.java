/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.defuncion;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Rd;
import java.util.Date;
import java.util.List;

/**
 * <p>
 *
 * <br>
 * Métodos y funciones para lógica de negocio de modificacion de reporte de
 * defunción Creación: 29/07/2013
 * </p>
 *
 * @author Leonardo Herrera Rojas
 */
public class ModificarRD {

     /**
     * Grabar o actualizar registro en la tabla Rd .
     *
     * @param reporte Instancia de la Rd con el registro a actualizar.
     * @return Boolean con el resultado del proceso
     * @author Leonardo Herrera Rojas 04/08/2013
     */
    public boolean grabarRD(Rd reporte) {
        boolean grabado = false;
        String msgString = "";

        if (reporte == null) {
            msgString = "No hay un datos a guardar.";
            return grabado;
        }

        reporte.setFechaYHoraGrabacion(new Date());

        try {
            JpaGenericController jpaRd = new JpaGenericController(Rd.class, JpaGenericController.SRCW);
            grabado = jpaRd.edit(reporte, reporte.getIdRD());

            if (!grabado) {
                msgString = jpaRd.getMsgString();
            }
        } catch (Exception ex) {
            msgString = "Error al grabar el reporte: " + ex.getMessage();
            System.out.println(new Date() + " - " + msgString);
        }

        return grabado;
    }
}
