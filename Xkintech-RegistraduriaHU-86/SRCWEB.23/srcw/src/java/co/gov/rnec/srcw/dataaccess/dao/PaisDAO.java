package co.gov.rnec.srcw.dataaccess.dao;

import java.util.List;
import co.gov.rnec.srcw.model.Pais;
import java.util.ArrayList;
import javax.persistence.EntityManager;
import javax.persistence.Query;

/**
 * Creacion por HU-45 Nitolo
 * @author Harold Andres Alzate Betancur
 * Fecha de creacion: 21/01/2023
 */
public class PaisDAO extends JpaGenericController<Pais> implements IPaisDAO {

    /**
     * Metodo que consulta los codigos de los paises filtrados por 
     * el nombre del pais asociado a las oficinas.
     * 
     * <p>Harold Andres Alzate Betancur - Fecha de creacion: 21/01/2023</p>
     *
     * @param pais Parametro que obtiene el nombre de los paises asociado(s)
     * a la(s) oficina(s) y lo concatena al filtro de busqueda
     * 
     * @return Lista de codigos de los paises asociados a las oficinas
     */
    @Override
    public List<Integer> obtPaises(String pais) {
        List<Integer> codsPaises = new ArrayList<>();
        EntityManager em = this.getEntityManager();
        StringBuilder sql = new StringBuilder("SELECT p.codPais FROM Pais p ");
        sql.append("WHERE descripcion LIKE :pais ");
        Query query = em.createQuery(sql.toString());
        query.setParameter("pais", "%" + pais + "%");
        codsPaises = query.getResultList();
        return codsPaises;
    }
}
