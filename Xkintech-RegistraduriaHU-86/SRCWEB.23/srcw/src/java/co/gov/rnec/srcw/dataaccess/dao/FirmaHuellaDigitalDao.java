/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.Firmahuelladigital;
import co.gov.rnec.srcw.model.Oficina;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

/**
 * Dao para realizar operaciones sobre el modelo FirmaHuellaDigital
 * @author cesar.cañas
 */
public class FirmaHuellaDigitalDao extends JpaGenericController<Firmahuelladigital> implements IFirmaHuellaDigitalDao {
    
    /**
     * Constructor
     */
    public FirmaHuellaDigitalDao(){
        super(Firmahuelladigital.class);
    }

    /**
     * Obtiene un registro de  FirmaHuellaDigital por documento funcionario
     * @param numeroDocumento Número de documento del funcionario
     * @return registro de la FirmaHuellaDigital, o null en caso de no existir
     */
    @Override
    public Firmahuelladigital getRegistroPorDocumentoFuncionario(String numeroDocumento) {
        Firmahuelladigital registro = null;
        Map<String, Object> parametrosBusqueda =  new HashMap<>();
        parametrosBusqueda.put("numeroIdentificacion", numeroDocumento);
        try {
            registro = super.find("Firmahuelladigital.findByNumeroIdentificacion", parametrosBusqueda);
        } catch (Exception ex) {
            Logger.getLogger(FirmaHuellaDigitalDao.class.getName()).log(Level.SEVERE, null, ex);
        }

        return registro;
    }
    
    @Override
    public List<Firmahuelladigital> getFirmasPorDocumento(String numeroDocumento){
        List<Firmahuelladigital> registro = null;
        Map<String, Object> parametrosBusqueda =  new HashMap<>();
        parametrosBusqueda.put("numeroIdentificacion", numeroDocumento);
        try {
            //registro = super.findEntity("Firmahuelladigital.findByNumeroIdentificacion", parametrosBusqueda);
            
            EntityManager em = super.getEntityManager();
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Firmahuelladigital> cq = cb.createQuery(Firmahuelladigital.class);
            Root<Firmahuelladigital> fields = cq.from(Firmahuelladigital.class);
            
            //Selecciona los registros de un documento de identificación
            cq.where(cb.equal(fields.get("numeroIdentificacion"), numeroDocumento));
            
            //Ordena la consulta
            cq.orderBy(
                    cb.desc(fields.get("firmaActiva")),
                    cb.desc(fields.get("fechaHoraCreacion")));
            
            TypedQuery<Firmahuelladigital> resultados = em.createQuery(cq);
            
            return resultados.getResultList();
            
        } catch (Exception ex) {
            Logger.getLogger(FirmaHuellaDigitalDao.class.getName()).log(Level.SEVERE, null, ex);
        }

        return registro;
    }

    /**
     * Actualizar instancia de FirmaHuellaDigital en base de datos
     * @param firma Instancia de FirmahuellaDigital
     * @return Verdadero en caso de lograr actualizar en base de datos, falso en caso contrario
     */
    @Override
    public Boolean actualizar(Firmahuelladigital firma) {
        Boolean fueActualizado = false;
        if(firma != null){
            try {
                fueActualizado = super.edit(firma, firma.getIdfirmaHuellaDigital());
            } catch (Exception ex) {
                Logger.getLogger(FirmaHuellaDigitalDao.class.getName()).log(Level.SEVERE, null, ex);
            }
        }

        return fueActualizado;
    }

    /**
     * Recupera el listado de registros de FirmaHuellaDigital, asociados a una oficina
     * @param idOficina Instancia de oficina de la que se quiere recuperar registros asociados
     * @return Listado de registros FirmaHuellaDigital
     */
    @Override
    public List<Firmahuelladigital> getRegistrosOficina(Oficina idOficina) {
        List<Firmahuelladigital> registros = new ArrayList<>();
        if(idOficina != null){
            Map<String, Object> filtroOficina = new HashMap<>();
            filtroOficina.put("codOficina", idOficina.getCodOficina());
            try {
                registros = super.findEntity("Firmahuelladigital.findByCodOficina", filtroOficina);
            } catch (Exception ex) {
                Logger.getLogger(FirmaHuellaDigitalDao.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        return registros;
    }
}
