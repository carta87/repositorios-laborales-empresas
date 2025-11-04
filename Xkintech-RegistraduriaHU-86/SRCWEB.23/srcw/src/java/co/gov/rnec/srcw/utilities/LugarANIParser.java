/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.utilities;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Pais;

/**
 *
 * @author ljreyes
 */
public class LugarANIParser {
    
    /**
     * Retorna la información del país asociada al código ANI.
     * @param codigoAniPais
     * @return 
     */
    public static Pais getPais(Integer codigoAniPais) {
        Pais pais = null;
        
        JpaGenericController<Pais> daoPais;
        
        try {
            daoPais = new JpaGenericController<>(Pais.class);
            pais = daoPais.find("Pais.findByCodAni", new String[]{"codAni"}, codigoAniPais);
        } finally {
            daoPais = null;
        }
        
        return pais;
    }
}
