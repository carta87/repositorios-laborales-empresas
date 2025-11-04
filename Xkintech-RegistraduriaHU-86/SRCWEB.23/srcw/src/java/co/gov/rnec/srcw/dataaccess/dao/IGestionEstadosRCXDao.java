/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.GestionEstadosRCX;
import java.util.List;

/**
 *
 * @author Raul Barrios - Nitolo <Raul.Barrios at Nitolo.org>
 */
public interface IGestionEstadosRCXDao {
    public List<GestionEstadosRCX> buscarEstadosDisponibles(String tipoRC, String origen, String codTipoEventoRCx, String estadoActual );
       
}
