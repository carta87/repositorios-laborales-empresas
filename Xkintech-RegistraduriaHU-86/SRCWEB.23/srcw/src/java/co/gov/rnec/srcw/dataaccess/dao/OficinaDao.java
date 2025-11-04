package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.Depto;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.TipoOficina;
import java.math.BigInteger;
import java.util.Map;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.primefaces.model.SortOrder;

public class OficinaDao extends JpaGenericController<Oficina> implements IOficinaDao {

    private static final Logger LOG = Logger.getLogger(OficinaDao.class.getName());
    private static final long serialVersionUID = -5236927879959403438L;
    Query q;

    List<Oficina> oficina = null;

    public OficinaDao() {
        super(Oficina.class);
    }

    @SuppressWarnings("unchecked")
    @Override
    public List<Oficina> buscarTodos() {
        EntityManager em = this.getEntityManager();
        oficina = new ArrayList<Oficina>();
        try {
            q = em.createQuery(" select o from Oficina o ");
            oficina = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }

        return oficina;

    }

    @Override
    public List<Oficina> buscarOficinaPorId(String codOficina) {
        EntityManager em = this.getEntityManager();
        StringBuilder Hql = new StringBuilder();
        List<Oficina> listOficina = null;
        try {
            Hql.append(" select o from Oficina o where o.codOficina LIKE :codOficina ");
            q = em.createQuery(Hql.toString());
            q.setParameter("codOficina", "%" + codOficina + "%");
            listOficina = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return listOficina;
    }

    @Override
    public Oficina obtenerOficinaporId(String codOficina) {
        EntityManager em = this.getEntityManager();
        List result;
        try {
            q = em.createQuery(" SELECT o FROM Oficina o WHERE o.codOficina = :codOficina ");
            q.setParameter("codOficina", codOficina);
            result = q.getResultList();
            if (result.isEmpty()) {
                return null;
            } else {
                return (Oficina) result.get(0);
            }
        } finally {
            em.close();
        }
    }

    /**
     * Consulta las oficinas con los filtros y el ordenamiento de la datatable
     *
     * @param first
     * @param pageSize
     * @param sortField
     * @param sortOrder
     * @param filters
     * @param tiposOficina
     * @return
     */
    @Override
    public List<Oficina> traerOficinasLazyDataModel(int first, int pageSize, String sortField, SortOrder sortOrder, Map<String, String> filters, String[] tiposOficina) {
        try {
            StringBuilder sbQuery = new StringBuilder("SELECT * FROM oficina");
            if (tiposOficina != null && tiposOficina.length > 0) {
                sbQuery.append(" WHERE tipoOficina IN (");
                for (String to : tiposOficina) {
                    sbQuery.append("'").append(to).append("',");
                }
                if (sbQuery.toString().endsWith(",")) {
                    sbQuery.deleteCharAt(sbQuery.length() - 1);
                }
                sbQuery.append(") ");
            }
            if (filters != null && !filters.isEmpty()) {
                Set<String> keys = filters.keySet();
                for (String s : keys) {
                    if (!sbQuery.toString().contains("WHERE")) {
                        sbQuery.append(" WHERE ");
                    } else {
                        sbQuery.append(" AND ");
                    }
                    if (!s.contains(".")) {
                        sbQuery.append(s).append(" LIKE '");
                        sbQuery.append(filters.get(s)).append("%'");
                    } else {
                        StringTokenizer st = new StringTokenizer(s, ".");
                        if (st.countTokens() == 2) {
                            String[] pieces = {st.nextToken(), st.nextToken()};
                            sbQuery.append(pieces[0]).append(" IN (SELECT ");
                            sbQuery.append(pieces[0]).append(" FROM ");
                            sbQuery.append(pieces[0]).append(" WHERE ");
                            sbQuery.append(pieces[1]).append(" LIKE '%");
                            sbQuery.append(filters.get(s)).append("%')");
                        }
                    }
                }
            }
            if (sortOrder != null && sortField != null) {
                sbQuery.append(" ORDER BY ").append(sortField);
                switch (sortOrder.ordinal()) {
                    case 0:
                        sbQuery.append(" ASC ");
                        break;
                    case 1:
                        sbQuery.append(" DESC ");
                        break;
                }
            }
            sbQuery.append(" LIMIT ").append(first).append(",").append(pageSize);
            List<Oficina> ofList = executeNativeQuery(sbQuery.toString(), true, null);
            return ofList;
        } catch (Exception ex) {
            Logger.getLogger(OficinaDao.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        }
    }

    @Override
    public int count(Map<String, String> filters) {
        try {
            StringBuilder sbQuery = new StringBuilder("SELECT COUNT(*) FROM oficina");
            if (filters != null && !filters.isEmpty()) {
                sbQuery.append(" WHERE ");
                Set<String> keys = filters.keySet();
                for (String s : keys) {
                    if (!s.contains(".")) {
                        sbQuery.append(s).append(" LIKE '%");
                        sbQuery.append(filters.get(s)).append("%'");
                    } else {
                        StringTokenizer st = new StringTokenizer(s, ".");
                        if (st.countTokens() == 2) {
                            String[] pieces = {st.nextToken(), st.nextToken()};
                            sbQuery.append(pieces[0]).append(" IN (SELECT ");
                            sbQuery.append(pieces[0]).append(" FROM ");
                            sbQuery.append(pieces[0]).append(" WHERE ");
                            sbQuery.append(pieces[1]).append(" LIKE '%");
                            sbQuery.append(filters.get(s)).append("%')");
                        }
                    }
                    sbQuery.append(" AND ");
                }
            }
            if (sbQuery.toString().endsWith("AND ")) {
                sbQuery.delete(sbQuery.lastIndexOf("AND "), sbQuery.length());
            }
            List conteo = executeNativeQuery(sbQuery.toString(), false, null);
            BigInteger biConteo = (BigInteger) conteo.get(0);
            return biConteo.intValue();
        } catch (Exception ex) {
            Logger.getLogger(OficinaDao.class.getName()).log(Level.SEVERE, null, ex);
            return 0;
        }
    }

    // Adicion por HU-45, Nitolo Inicia
    /**
     * Metodo que consulta las oficinas segun los filtros utilizados
     * 
     * <p>Harold Andres Alzate Betancur - Fecha de creacion: 04/11/2022</p>
     *
     * @param codigoOficina Parametro que obtiene un codigo de oficina y lo concatena al filtro de busqueda
     * @param nombreOficina Parametro que obtiene el nombre de la oficina y lo concatena al filtro de busqueda
     * @param oficinaAutoriza Parametro que obtiene la oficina que autoriza y lo concatena al filtro de busqueda
     * @param funcionarioAutoriza Parametro que obtiene el funcionario que autoriza y lo concatena al filtro de busqueda
     * @param correo Parametro que obtiene el correo de recuado y lo concatena al filtro de busqueda
     * @param deptoOficina Parametro que obtiene el departamento de la oficina y lo concatena al filtro de busqueda
     * @param mpioOficina Parametro que obtiene el municipio de la oficina y lo concatena al filtro de busqueda
     * @param paisOficina Parametro que obtiene el pais de la oficina y lo concatena al filtro de busqueda
     * @param tipoOficina Parametro que obtiene el tipo de oficina y lo concatena al filtro de busqueda
     * @param consultarCuales Parametro que indica si buscar todas las oficinas, las padres o hijas
     * 
     * @return Lista de Oficina obtenidas segun los campos diligenciados para la consulta 
     */
    public List<Oficina> buscarFiltroOficina(String codigoOficina, String nombreOficina, String oficinaAutoriza
                , String funcionarioAutoriza, String correo, String deptoOficina, String mpioOficina, String paisOficina, TipoOficina tipoOficina, String consultarCuales) {
        List<Oficina> oficinasEncontradas = new ArrayList<>();
        EntityManager em = this.getEntityManager();
        StringBuilder sql = new StringBuilder("SELECT o FROM Oficina o ");
        if(consultarCuales != null && consultarCuales.equals("P") || consultarCuales != null && consultarCuales.equals("H")){
            sql.append("WHERE codOfiAutoriza IS NOT NULL AND codOfiAutoriza != '' ");
        } 
        if (codigoOficina != null && !codigoOficina.isEmpty()) {
            sql.append("AND codOficina LIKE :codigoOficina ");
        }
        if (nombreOficina != null && !nombreOficina.isEmpty()) {
            sql.append("AND descripcion LIKE :nombreOficina ");
        }
        if (oficinaAutoriza != null && !oficinaAutoriza.isEmpty()) {
                sql.append("AND codOfiAutoriza LIKE :oficinaAutoriza ");
            }
        if (funcionarioAutoriza != null && !funcionarioAutoriza.isEmpty()) {
            sql.append("AND funcionarioResponsable LIKE :funcionarioAutoriza ");
        }
        if (correo != null && !correo.isEmpty()) {
            sql.append("AND correo LIKE :correo ");
        }
        if (deptoOficina != null && !deptoOficina.isEmpty()) {
            sql.append("AND depto.codDepto IN (:deptoOficina) ");
        }
        if (mpioOficina != null && !mpioOficina.isEmpty()){
            sql.append("AND mpio.mpio IN (:mpioOficina) ");
        }
        if (paisOficina != null && !paisOficina.isEmpty()){
            sql.append("AND pais.codPais IN (:paisOficina) ");
        }
        if (tipoOficina != null){
            sql.append("AND tipoOficina = :tipoOficina ");
        }
        String newString = sql.toString();
        if(newString.contains("AND") && !newString.contains("WHERE")){
            newString = newString.replaceFirst("AND", "WHERE");
        }
        Query query = em.createQuery(newString);
        if (codigoOficina != null && !codigoOficina.isEmpty()) {
            query.setParameter("codigoOficina", "%" + codigoOficina + "%");
        }
        if (nombreOficina != null && !nombreOficina.isEmpty()) {
            query.setParameter("nombreOficina", "%" + nombreOficina + "%");
        }
        if (oficinaAutoriza != null && !oficinaAutoriza.isEmpty()) {
            query.setParameter("oficinaAutoriza", "%" + oficinaAutoriza + "%");
        }
        if (funcionarioAutoriza != null && !funcionarioAutoriza.isEmpty()) {
            query.setParameter("funcionarioAutoriza", "%" + funcionarioAutoriza + "%");
        }
        if (correo != null && !correo.isEmpty()) {
            query.setParameter("correo", "%" + correo + "%");
        }
        if (deptoOficina != null && !deptoOficina.isEmpty()) {
            DeptoDAO deptoDao = new DeptoDAO();
            List<Short> listDeptos = deptoDao.obtDeptos(deptoOficina);
            if(listDeptos != null && listDeptos.isEmpty()){
                listDeptos.add(Short.valueOf("-1"));
            }
            query.setParameter("deptoOficina", listDeptos);
        }
        if (mpioOficina != null && !mpioOficina.isEmpty()){
            MunicipioDao mpioDao = new MunicipioDao();
            List<Integer> listMpios = mpioDao.obtMpios(mpioOficina);
            if(listMpios != null && listMpios.isEmpty()){
                listMpios.add(Integer.valueOf("-1"));
            }
            query.setParameter("mpioOficina", listMpios);
        }
        if (paisOficina != null && !paisOficina.isEmpty()){
            PaisDAO paisDao = new PaisDAO();
            List<Integer> listPaises = paisDao.obtPaises(paisOficina);
            if(listPaises != null && listPaises.isEmpty()){
                listPaises.add(Integer.valueOf("-1"));
            }
            query.setParameter("paisOficina", listPaises);
        }
        if (tipoOficina != null){
            query.setParameter("tipoOficina", tipoOficina);
        }
        oficinasEncontradas = query.getResultList();
        return oficinasEncontradas;
    }
    // Adicion por HU-45, Nitolo Finaliza
}
