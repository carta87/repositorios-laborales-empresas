/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.GrupoSang;
import java.util.List;

/**
 * Clase utilizada para el acceso a los datos de {@code GrupoSang} que no puedan ser accedidos
 * por el JPAGenerico
 * @author Carlos D Escobar
 */
public interface IGrupoSangDao {
    
    /**
     * Metodo que consulta el listado de grupos sanguineos distintos y ordenados de manera acendente
     * <p>
     * Carlos D. Escobar
     * <p>
     * 14/02/2019
     * @return Listado de {@code GrupoSang}
     */
    public List<GrupoSang> consultarGrupoSanguineo();
    
    /**
     * Metodo que consulta los factore RH ordenados acendentemente
     * <p>
     * Carlos D. Escobar
     * <p>
     * 14/02/2019
     * @return Listado de {@code GrupoSang} 
     */
    public List<GrupoSang> consultarFactorRh();
}
