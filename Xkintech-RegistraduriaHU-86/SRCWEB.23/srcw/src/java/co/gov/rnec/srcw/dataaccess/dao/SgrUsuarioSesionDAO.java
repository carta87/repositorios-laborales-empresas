/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.sgr.SgrUsuarioSesion;

/**
 * Clase que define los métodos de acceso de la tabla SGR_USUARIO_SESION.
 * 
 * @author ljreyes
 */
public class SgrUsuarioSesionDAO extends JpaGenericController<SgrUsuarioSesion> implements ISgrUsuarioSesionDAO {
    
    /** Constructor vacio. */
    public SgrUsuarioSesionDAO() {
         super(SgrUsuarioSesion.class);
    }

    @Override
    public void registrarUsuarioSesion(SgrUsuarioSesion usuarioSesion) throws Exception {
        SgrUsuarioSesion us;
        
        try {
            us = this.find(usuarioSesion.getIdUsuario());
            
            if (us == null) {
                this.create(usuarioSesion);
            } else {
                this.edit(usuarioSesion);
            }
        } finally {
            us = null;
        }
    }
    
}
