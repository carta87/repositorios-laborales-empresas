/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.dataaccess.dao.ani;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.utilities.DateOperations;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * <p>
 * Clase encargada de realizar las operaciones sobre la tabla partícula.
 * <br>
 * Fecha de Creación: 8/04/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
public class ParticulaDAO {
    /** Mensaje generado al realizar una operación sobre la tabla partícula. */
    private String msgResultado;
    
    /**
     * <p>Busca la información de una partícula.</p>
     * @return objeto {@link co.gov.rnec.srcw.model.ani.Particula} con la información de la partícula consultada.
     */
    public Particula buscarParticula(int idParticula) {
        Particula particula = null;
        
        try {
            JpaGenericController<Particula> dao = new JpaGenericController<>(Particula.class);
            particula = dao.find(idParticula);
        } catch (Exception e) {
            this.msgResultado = "Error al consultar la información de una partícula: " + e.getMessage();
            
            Logger.getLogger(ParticulaDAO.class.getName()).log(Level.SEVERE, 
                    DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS) 
                    + " - buscarParticula - Error al consultar la información de una partícula: ", e);
        }
        
        return particula;
    }
    
    /**
     * Busca la información de las partículas.
     * @return listado de objetos {@link co.gov.rnec.srcw.model.ani.Particula} con las partículas del sistema.
     */
    public List<Particula> buscarParticulas() {
        List<Particula> particulas = new ArrayList<>();
        
        try {
            JpaGenericController<Particula> dao = new JpaGenericController<>(Particula.class);
            particulas = dao.findEntities();
        } catch (Exception e) {
            this.msgResultado = "Error al consultar las partículas: " + e.getMessage();
            
            Logger.getLogger(ParticulaDAO.class.getName()).log(Level.SEVERE, 
                    DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS) 
                    + " - buscarParticulas - Error al consultar las partículas del sistema: ", e);
        }
        
        return particulas;
    }

    public String getMsgResultado() {
        return msgResultado;
    }
}
