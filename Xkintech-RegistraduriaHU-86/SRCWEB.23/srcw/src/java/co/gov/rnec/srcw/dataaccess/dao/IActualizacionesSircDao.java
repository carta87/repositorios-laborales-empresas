/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.ActualizacionesSirc;
import java.util.Date;
import java.util.List;

/**
 *
 * @author Camilo
 */
public interface IActualizacionesSircDao {
    
    /**
     * Inserta un registro en la tabla ActualizacionesSirc
     * @param actualizacionesSirc El registro a insertar
     * @return El registro que se insertó en la tabla
     */
    public ActualizacionesSirc crearActualizacionesSirc(ActualizacionesSirc actualizacionesSirc);
    
    /**
     * Actualiza un registro en la tabla ActualizacionesSirc
     * @param actualizacionesSirc El registro a actualizar
     * @return El registro que se actualizó en la tabla
     */
    public ActualizacionesSirc actualizarActualizacionesSirc(ActualizacionesSirc actualizacionesSirc);
    
    /**
     * Consulta los registros de la tabla ActualizacionesSirc por serial y fecha de inscripción
     * @param serial El serial a consultar
     * @param fechaInscripcion La fecha de inscripción a consultar
     * @return Los registros encontrados por estos criterios
     */
    public List<ActualizacionesSirc> consultarActualizacionesSircPorSerialYFechaInscripcion(String serial,Date fechaInscripcion);
    
}
