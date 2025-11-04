/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import java.util.List;

/**
 * Interface que define los m´¿etodos de acceso a la tabla oficinaCertificacion.
 * 
 * <p>Fecha de creación: 2019-04-25.</p>
 * 
 * @author Leonardo Reyes
 */
public interface IOficinaCertificacionDao {
    /**
     * Busca el código de las oficinas que el usuario esta autorizado para certificar.
     * 
     * @param usuario
     *        nombre de usuario del sistema.
     * 
     * @return listado de códigos encontrados.
     * 
     */
    public List<String> buscarOficinasUsuario(String usuario);
}
