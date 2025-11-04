/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.sgr.SgrUsuarioSesion;

/**
 * Interface que define los métodos de acceso de la tabla SGR_USUARIO_SESION.
 * 
 * @author ljreyes
 */
public interface ISgrUsuarioSesionDAO {
    /**
     * Crea o actualiza el registro de usuario-sesión en la tabla SGR_USUARIO_SESION.
     * 
     * @param usuarioSesion
     *        objeto con los identificacores del usuario y la sesión creada.
     * 
     * @throws Exception
     */
    public void registrarUsuarioSesion(SgrUsuarioSesion usuarioSesion) throws Exception;
}
