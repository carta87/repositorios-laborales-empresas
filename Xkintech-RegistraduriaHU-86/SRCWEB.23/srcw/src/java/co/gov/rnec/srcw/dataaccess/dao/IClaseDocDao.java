/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.ClaseDoc;
import java.util.List;

/**
 * Interfaz implementada para ClaseDocDao
 * 
 * <p>sergio.portilla - Fecha de Creación: 23/11/2018</p>
 */
public interface IClaseDocDao {
    
    /**
     * Obtencion de todos los tipos de documento donde el campo "aplica usuario" 
     * es 1 
     * 
     * @return Lista de tipos de documentos activos en el sistema
     */
    public List<ClaseDoc> buscarClaseDocActivos();
    
    /**
     * Metodo que realiza la busqueda de tipo de documento segun su id
     * 
     * @param idClaseDoc Id del tipo de documento
     * @return Objeto ClaseDoc con el id indicado en el parametro
     */
    public ClaseDoc buscarClaseDoc(String idClaseDoc);
    
}
