/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.Firmahuelladigital;
import co.gov.rnec.srcw.model.Oficina;
import java.util.List;

/**
 *
 * @author cesar.cañas
 */
public interface IFirmaHuellaDigitalDao {

    /**
     * Obtiene el registro de FirmaHuellaDigital asociado a un funcionario
     * @param numeroDocumento
     * Número de documento del funcionario
     * @return Registro de FirmaHuellaDigital
     */
    public Firmahuelladigital getRegistroPorDocumentoFuncionario(String numeroDocumento);

    /**
     * Actualiza un registro de huella digital
     * @param firma instancia de FirmaHUellaDigital
     * @return Verdadero si logra la operación interna
     */
    public Boolean actualizar(Firmahuelladigital firma);

    /**
     * Obtiene una lista de FirmaHuellaDigital
     * @param idOficina Instancia de la oficina
     * @return Listado de FirmaHuellaDigital 
     */
    public List<Firmahuelladigital> getRegistrosOficina(Oficina idOficina);
    
    /**
     * 
     * @param numeroDocumento
     * @return 
     */
    public List<Firmahuelladigital> getFirmasPorDocumento(String numeroDocumento);
    
}
