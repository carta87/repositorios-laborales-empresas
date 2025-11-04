/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.ClaseDoc;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.Query;
import javax.persistence.NoResultException;

/**
 * Clase que permite la busqueda de tipos de documento existentes en BD
 * Se utiliza en AdministrarUsuarios Bean para obtener los documentos activos al
 * momento de crear usuarios
 * 
 * <p>sergio.portilla - Fecha de Creación: 23/11/2018</p>
 */
public class ClaseDocDao extends JpaGenericController<ClaseDoc> implements IClaseDocDao {
    
    @Override
    public List<ClaseDoc> buscarClaseDocActivos() {
        try {
            List<ClaseDoc> tipoDocumento = new ArrayList<>();
            Query buscarTipoActivo = this.getEntityManager().createQuery(""
                    + "SELECT t FROM ClaseDoc t "
                    + "WHERE t.aplicaUsuario = '1' "
                    + "ORDER BY t.descripcion ASC");
            tipoDocumento = buscarTipoActivo.getResultList();
            return tipoDocumento;
        } catch (NoResultException ex) {
            return null;
        } finally {
            if (this.getEntityManager() != null && this.getEntityManager().isOpen()) {
                this.getEntityManager().close();
            }
        }
    }
    
    @Override
    public ClaseDoc buscarClaseDoc(String idClaseDoc) {
        try {
            Query buscarClaseDoc = this.getEntityManager().createQuery(""
                    + "SELECT c FROM ClaseDoc c "
                    + "WHERE c.claseDoc = :claseDocumento ",
                    ClaseDoc.class);
            buscarClaseDoc.setParameter("claseDocumento", idClaseDoc);
            return (ClaseDoc) buscarClaseDoc.getSingleResult();
        } catch (NoResultException ex) {
            return null;
        } finally {
            if (this.getEntityManager() != null && this.getEntityManager().isOpen()) {
                this.getEntityManager().close();
            }
        }
    }

}
