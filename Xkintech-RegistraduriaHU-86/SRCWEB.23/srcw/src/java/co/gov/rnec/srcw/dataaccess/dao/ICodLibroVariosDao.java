/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.CodLibroVarios;
import co.gov.rnec.srcw.model.Oficina;

/**
 *
 * @author cesar.cañas
 */
public interface ICodLibroVariosDao {

    public CodLibroVarios consultarConsecutivo (Oficina oficina) throws Exception;

    public Boolean edit(CodLibroVarios response);

    public Boolean create(CodLibroVarios response);
    
}
