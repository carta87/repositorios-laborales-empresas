/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.CodLibroVarios;
import co.gov.rnec.srcw.model.Oficina;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManager;
import javax.persistence.Query;

/**
 *
 * @author cesar.cañas
 */
public class CodLibroVariosDao implements ICodLibroVariosDao{

    JpaGenericController<CodLibroVarios> codLibroVariosCtrl = new JpaGenericController<CodLibroVarios>(CodLibroVarios.class);
    
    /**
     * Consulta el consecutivo de libro de varios, según periodo y oficina consultada
     * @param oficina
     * Oficina de la que se recupera el registro
     * @return 
     * Número consecutivo tipo Integer en caso de llevar a cabo la consulta
     * @throws java.lang.Exception
     */
    @Override
    public CodLibroVarios consultarConsecutivo(Oficina oficina) throws Exception{
        CodLibroVarios response = null;
        EntityManager em = this.codLibroVariosCtrl.getEntityManager();

        String consulta = "SELECT r FROM CodLibroVarios r "
                + " WHERE r.codOficina.codOficina = :codOficina"
                + " order by r.periodo desc, r.tomo desc, r.numLibro desc";

        Query query = em.createQuery(consulta);
        query.setParameter("codOficina", oficina.getCodOficina());

        if (!query.getResultList().isEmpty()) {
            response = (CodLibroVarios) query.getResultList().get(0);
        }
        return response;
    }

    /**
     * Edición de registro de código de varios
     * @param registro registro a actualizar
     * @return verdadero si se ejecuta la operación
     */
    @Override
    public Boolean edit(CodLibroVarios registro) {
        Boolean response = false;
        try {
            response = this.codLibroVariosCtrl.edit(registro, registro.getId());
        } catch (Exception ex) {
            Logger.getLogger(CodLibroVariosDao.class.getName()).log(Level.SEVERE, null, ex);
        }
        return response;
    }

    /**
     * Crea un nuevo registro de codLibroVarios
     * @param registro registro a persistir
     * @return verdadero si logra ejecutar la operación
     */
    @Override
    public Boolean create(CodLibroVarios registro) {
        Boolean response = false; 
        try {
            response = this.codLibroVariosCtrl.create(registro);
        } catch (Exception ex) {
            Logger.getLogger(CodLibroVariosDao.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return response;
    }
}
