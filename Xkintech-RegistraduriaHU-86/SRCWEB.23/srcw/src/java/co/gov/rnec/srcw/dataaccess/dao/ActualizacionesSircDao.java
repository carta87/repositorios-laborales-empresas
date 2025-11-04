/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.ActualizacionesSirc;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Camilo
 */
public class ActualizacionesSircDao extends JpaGenericController<ActualizacionesSirc> implements IActualizacionesSircDao {

    public ActualizacionesSircDao() {
        super(ActualizacionesSirc.class);
    }

    @Override
    public ActualizacionesSirc crearActualizacionesSirc(ActualizacionesSirc actualizacionesSirc) {
        try {
            create(actualizacionesSirc);
            return actualizacionesSirc;
            
        } catch (Exception ex) {
            Logger.getLogger(ActualizacionesSircDao.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        }
    }

    @Override
    public ActualizacionesSirc actualizarActualizacionesSirc(ActualizacionesSirc actualizacionesSirc) {
        try {
            edit(actualizacionesSirc);
            return actualizacionesSirc;
        } catch (Exception ex) {
            Logger.getLogger(ActualizacionesSircDao.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        }
    }

    @Override
    public List<ActualizacionesSirc> consultarActualizacionesSircPorSerialYFechaInscripcion(String serial, Date fechaInscripcion) {
        String namedQuery = "ActualizacionesSirc.findBySerialFchInscripcion";
        String[]parameterNames={"serial","fechaInscripcion"};
        Object[]parameterValues={serial,fechaInscripcion};
        List<ActualizacionesSirc> encontradas = findQuery(namedQuery, parameterNames, parameterValues);
        return encontradas;
    }

}
