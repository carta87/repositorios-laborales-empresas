/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.TipoAntecedenteRCx;
import java.util.List;

/**
 *
 * @author Sergio
 */
public class TipoAntecedenteRCxDao extends JpaGenericController<TipoAntecedenteRCx> implements ITipoAntecedenteRCx{

    public TipoAntecedenteRCxDao() {
        super(TipoAntecedenteRCx.class);
    }

    @Override
    public List<TipoAntecedenteRCx> traerPorRcYEvento(String tipoRc, String evento) {
        String namedQuery="TipoAntecedenteRCx.findByTipoRC_Evento_Aplica";
        String[]parameterNames={"tipoRC","tipoEventoRCx"};
        Object[]parameterValues={tipoRc,evento};
        return findQuery(namedQuery, parameterNames, parameterValues);
    }
    
}
