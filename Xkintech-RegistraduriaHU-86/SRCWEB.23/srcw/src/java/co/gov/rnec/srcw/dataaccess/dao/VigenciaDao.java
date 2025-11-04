/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.Vigencia;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.Query;

/**
 * Clase Dao que permite obtener la vigencia de los usuarios de ANI desde BD
 * Se utiliza en AdministrarUsuariosBean para permitir o negar la creacion de 
 * usuarios con vigencias diferentes a 1 y 0
 * 
 * <p>sergio.portilla - Fecha de creación: 23/11/2018</p>
 */
public class VigenciaDao extends JpaGenericController<Vigencia> implements IVigenciaDao {

    @Override
    public Vigencia buscarTipoVigencia(int vIGId) {
        Vigencia vigenciaUser = new Vigencia();
        Logger LOG = Logger.getLogger(SgrUsuarioDao.class.getName());
        try {
            Query q = getEntityManager().createQuery("SELECT t FROM Vigencia t WHERE t.vIGId = :id ");
            q.setParameter("id", vIGId);
            vigenciaUser = (Vigencia) q.getSingleResult();
            return vigenciaUser;
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            this.getEntityManager().close();
        }
        return vigenciaUser;
    }

}
