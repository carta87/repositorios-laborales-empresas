/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.ani;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Mpio;

/**
 *
 * @author ljreyes
 */
public class CtrlAni {
    /**
     * Busca la descripción del municipio y departamento de expedición de un nuip en ANI.
     * 
     * <p>Retorna la información encontrada con la estructra de las descripciones: municipio - departamento.</p>
     * 
     * <p>Para información que no se encuentre se retorna cada campo vacio.</p>
     * 
     * @param nuip nuip a consultar en ANI.
     * @return descripción encontrada.
     */
    public String descripcionMpioDptoExpedicion(Long nuip) {
        String descripcion = "";
        
        JpaGenericController<Ani> daoAni = new JpaGenericController<>(Ani.class);
        JpaGenericController<Depto> daoDepto = new JpaGenericController<>(Depto.class);
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<>(Mpio.class);
        
        Ani ani;
        Depto depto;
        Mpio mpio;
        
        try {
            ani = daoAni.find(nuip);
            
            if (ani != null && ani.getDeptoExp() != null && ani.getDeptoExp() > 0) {
                depto = daoDepto.find(ani.getDepto());
                
                descripcion = " - " + (depto != null ? depto.getDescripcion() : "");
                
                if (depto != null && ani.getMpioExp() != null && ani.getMpioExp() > 0) {
                    mpio = daoMpio.find("Mpio.findByMpioDepto", new String[]{"mpio", "depto"}, (int) ani.getMpioExp(), ani.getDeptoExp());
                    
                    descripcion = (mpio != null ? mpio.getDescripcion() : "") + descripcion;
                }
            }
        } finally {
            daoAni = null;
            daoDepto = null;
            daoMpio = null;
            ani = null;
            depto = null;
            mpio = null;
        }
        
        return descripcion;
    }
}
