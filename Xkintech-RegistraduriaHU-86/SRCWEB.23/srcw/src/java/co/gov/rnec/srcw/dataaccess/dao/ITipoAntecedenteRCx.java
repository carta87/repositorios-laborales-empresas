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
public interface ITipoAntecedenteRCx {
    public List<TipoAntecedenteRCx> traerPorRcYEvento(String tipoRc,String evento);
}
