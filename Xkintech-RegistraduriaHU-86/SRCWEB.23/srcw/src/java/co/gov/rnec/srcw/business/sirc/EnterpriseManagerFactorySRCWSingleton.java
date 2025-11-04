/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.sirc;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

/**
 * Clase de instancia única para crear el EntityManagerFactory de SRCW
 * @author Angel Andrés Rojas
 */
public class EnterpriseManagerFactorySRCWSingleton {
    
    /*
    * EntityManagerFactory para SRCW
    */
    private final EntityManagerFactory eMFactory;
    
    /*
    * Constructor privado ya que es una clase de instancia única
    */
    private EnterpriseManagerFactorySRCWSingleton() {
        this.eMFactory = Persistence.createEntityManagerFactory(JpaGenericController.SRCW);
    }
    
    /**
     * Obtiene la instancia única
     * @return La instancia única
     */
    public static EnterpriseManagerFactorySRCWSingleton getInstance() {
        return EnterpriseManagerFactorySingletonHolder.INSTANCE;
    }

    /**
     * Obtiene el EntityManager para SRCW único
     * @return El EntityManager para SRCW único
     */
    public EntityManager getEntityManager() {
        return this.eMFactory.createEntityManager();
    }
    
    /**
     * Obtiene el EntityManagerFactory para SRCW único
     * @return El EntityManagerFactory para SRCW único
     */
    public EntityManagerFactory getEntityManagerFactory(){
        return this.eMFactory;
    }
    
    /**
     * método estático para asegurar la instancia única
     */
    private static class EnterpriseManagerFactorySingletonHolder {
        private static final EnterpriseManagerFactorySRCWSingleton INSTANCE = new EnterpriseManagerFactorySRCWSingleton();
    }
}
