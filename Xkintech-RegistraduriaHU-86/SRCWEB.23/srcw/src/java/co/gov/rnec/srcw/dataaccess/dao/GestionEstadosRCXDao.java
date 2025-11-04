/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.GestionEstadosRCX;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.Query;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Your Name <your.name at your.org>
 * /*
 * Project: HU-39 DefHU: Gestion de estados
 * @autor: Nitolo - Your Name <Raul.Barrios at NITOLO.org>
 * Def: Date:Dec 29, 2022
 */
public class GestionEstadosRCXDao extends JpaGenericController<GestionEstadosRCX>
        implements IGestionEstadosRCXDao {

    private static final Logger LOG = Logger.getLogger(GestionEstadosRCXDao.class.getName());

    public GestionEstadosRCXDao() {
        super(GestionEstadosRCX.class);
    }

    /**
     * cambiarEstado HU-39 DEF: Método para cambiar el estado del RC Raul
     * Barrios 2022-09-09
     *
     * @param tipoRC
     * @param origen
     * @param codTipoEventoRCx
     * @param estadoActual
     * @return Lista de estados disponibles.
     */
    @Override
    public List<GestionEstadosRCX> buscarEstadosDisponibles(String tipoRC, String origen, String codTipoEventoRCx, String estadoActual) {
        List<GestionEstadosRCX> listaEstadosDisponibles = new ArrayList<>();
        try {
            Query buscarEstadosDisponibles = getEntityManager().createQuery("SELECT g FROM GestionEstadosRCX g "
                    + " WHERE g.tipoRC = :tipoRC "
                    + " and g.origen = :origen "
                    + " and g.codTipoEventoRCx.codTipoEventoRCx  = :codTipoEventoRCx "
                    + " and g.estadoProcesoActual.codEstados = :estadoProcesoActual ");
            buscarEstadosDisponibles.setParameter("tipoRC", tipoRC);
            buscarEstadosDisponibles.setParameter("origen", origen.charAt(0));
            buscarEstadosDisponibles.setParameter("codTipoEventoRCx", codTipoEventoRCx);
            buscarEstadosDisponibles.setParameter("estadoProcesoActual", estadoActual);
            listaEstadosDisponibles = buscarEstadosDisponibles.getResultList();
            return listaEstadosDisponibles;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            return null;
        } 
    }    
}
