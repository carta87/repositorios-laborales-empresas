package co.gov.rnec.srcw.dataaccess.dao;

import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import co.gov.rnec.srcw.model.Mpio;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Mauricio Tascon
 */
public class MunicipioDao extends JpaGenericController<Mpio> implements IMunicipioDao {

    private static final Logger LOG = Logger.getLogger(MunicipioDao.class.getName());
    Query q;

    public MunicipioDao() {
        super(Mpio.class);
    }

    @Override
    public List<Mpio> buscarTodos() {
        EntityManager em = this.getEntityManager();
        List<Mpio> listMunicipio = null;
        try {
            q = em.createQuery(" select m from Mpio m ");
            listMunicipio = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        }
        return listMunicipio;
    }

    /**
     * Se obtiene el municipio por su Id
     */
    @Override
    public Mpio buscarporId(Integer codMpio) {
        EntityManager em = this.getEntityManager();
        Mpio lista;
        try {
            q = em.createQuery("select m from Mpio m where m.codMpio=:codMpio");
            q.setParameter("codMpio", codMpio);
            lista = (Mpio) q.getSingleResult();
        } finally {
            em.close();
        }
        return lista;
    }
    
    // Adicion por HU-45, Nitolo Inicia
    /**
     * Metodo que consulta los codigos de los municipios filtrados por 
     * el nombre del municipio asociado a las oficinas.
     * 
     * <p>Harold Andres Alzate Betancur - Fecha de creacion: 10/11/2022</p>
     *
     * @param mpio Parametro que obtiene el nombre del municipios asociado(s)
     * a la(s) oficina(s) y lo concatena al filtro de busqueda
     * 
     * @return Lista de codigos de los municipios asociados a las oficinas
     */
    @Override
    public List<Integer> obtMpios(String mpio) {
        List<Integer> codsMpios = new ArrayList<>();
        EntityManager em = this.getEntityManager();
        StringBuilder sql = new StringBuilder("SELECT m.mpio FROM Mpio m ");
        sql.append("WHERE descripcion LIKE :mpio ");
        Query query = em.createQuery(sql.toString());
        query.setParameter("mpio", "%" + mpio + "%");
        codsMpios = query.getResultList();
        return codsMpios;
    }

    /**
     * Metodo que consulta el nombre de un municipio filtrando con el codigo
     * del municipio, el codigo del departamento y el codigo del pais 
     * asociados a la oficina.
     * 
     * <p>Harold Andres Alzate Betancur - Fecha de creacion: 10/11/2022</p>
     *
     * @param mpio municio asociado a la oficina
     * @param codDepto codigo del departamento asociado a la oficina
     * @param codPais codigo del pais asociado a la oficina
     * 
     * @return El nombre del municipio asociado a la oficina
     */
    @Override
    public String obtNombreMpio(Integer codPais, Short codDepto, Integer mpio) {
        List result;
        EntityManager em = this.getEntityManager();
        StringBuilder sql = new StringBuilder("SELECT m.descripcion FROM Mpio m ");
        sql.append("WHERE pais.codPais = :codPais ");
        sql.append("AND mpio = :mpio ");
        sql.append("AND depto.codDepto = :codDepto ");
        Query query = em.createQuery(sql.toString());
        query.setParameter("codPais", codPais);
        query.setParameter("codDepto", codDepto);
        query.setParameter("mpio", mpio);
        result = query.getResultList();
        return (String)result.get(0);
    }
    // Adicion por HU-45, Nitolo Finaliza
}
