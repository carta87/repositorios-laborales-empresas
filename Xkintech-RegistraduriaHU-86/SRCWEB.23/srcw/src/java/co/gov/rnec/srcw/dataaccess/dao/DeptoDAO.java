package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.Depto;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.Query;

/**
 * Creacion por HU-45, Nitolo
 * @author Harold Andres Alzate Betancur
 * Fecha de creacion 21/01/2023
 */
public class DeptoDAO extends JpaGenericController<Depto> implements IDeptoDAO {
    
    /**
     * Metodo que consulta los codigos de los departamentos filtrados por 
     * el nombre del departamento asociado a las oficinas.
     * 
     * <p>Harold Andres Alzate Betancur - Fecha de creacion 21/01/2023</p>
     *
     * @param depto Parametro que obtiene el nombre del departamento asociado
     * a la(s) oficina(s) y lo concatena al filtro de busqueda
     * 
     * @return Lista de codigos de los departamentos asociados a las oficinas
     */
    @Override
    public List<Short> obtDeptos(String depto) {
        List<Short> codsDeptos = new ArrayList<>();
        EntityManager em = this.getEntityManager();
        StringBuilder sql = new StringBuilder("SELECT d.codDepto FROM Depto d ");
        sql.append("WHERE descripcion LIKE :depto ");
        Query query = em.createQuery(sql.toString());
        query.setParameter("depto", "%" + depto + "%");
        codsDeptos = query.getResultList();
        return codsDeptos;
    }
}
