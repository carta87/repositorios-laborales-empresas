package co.gov.rnec.srcw.dataaccess.dao;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.ViewLugarNacimiento;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Mauricio Tascon
 */
public class ViewLugarNacimientoDao extends JpaGenericController<ViewLugarNacimiento> implements IViewLugarNacimientoDao {
    
    private static final Logger LOG = Logger.getLogger(ViewLugarNacimientoDao.class.getName());
    private static final long serialVersionUID = -5236927879959403438L;
    Query q;
    List<ViewLugarNacimiento> result;
    List<Pais> resultPaises;
    List<ViewLugarNacimiento> resultDeptos;
    List<Correg> resultCorregimientos;
    Set<ViewLugarNacimiento> listDepto;
    //List<Depto>resultDeptos;
    
    public ViewLugarNacimientoDao() {
        super(ViewLugarNacimiento.class);
    }
    
    @Override
    public List<ViewLugarNacimiento> obtenerLugardeNacimiento() {
        EntityManager em = this.getEntityManager();
        result = new ArrayList<ViewLugarNacimiento>();
        try {
            q = em.createQuery(" select n from ViewLugarNacimiento n ");
            result = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return result;
    }
    
    @Override
    public List<Pais> obtenerPaises() {
        EntityManager em = this.getEntityManager();
        resultPaises = new ArrayList<Pais>();
        try {
            q = em.createQuery(" select p from Pais p order by p.descripcion ");
            resultPaises = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return resultPaises;
    }
    /**
     * Modificacion:
     * <br>
     * Se altera la consulta para que el codigo del pais lo busque tambien
     * en la columna codAni.
     * <br>
     * José Polo - 14-12-2017
     * @param codPais
     * @return 
     */
    @Override
    public List<ViewLugarNacimiento> obtenerDeptoPorPais(Integer codPais) {
        EntityManager em = this.getEntityManager();
        
        resultDeptos = new ArrayList<ViewLugarNacimiento>();
        StringBuilder Hql = new StringBuilder();
        try {
            Hql.append(" Select d.codPais,  d.codDepto, d.descDepto, d.codMpio, d.descMpio from  ViewLugarNacimiento as d ");
            Hql.append(" where d.codPais=:codPais or d.codAni=:codPais GROUP BY d.codPais,  d.codDepto, d.descDepto  order by d.descDepto ");
            q = em.createQuery(Hql.toString());
            q.setParameter("codPais", codPais);
            resultDeptos = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        
        return resultDeptos;
    }
    
    /**
     * Modificacion:
     * <br>
     * Se altera la consulta para que el codigo del pais lo busque tambien
     * en la columna codAni.
     * <br>
     * José Polo - 14-12-2017
     * @param codPais
     * @param codDepto
     * @return 
     */
    @Override
    public List<ViewLugarNacimiento> obtenerMunicipiosPorDepto(Integer codPais, Short codDepto) {
        EntityManager em = this.getEntityManager();
        resultDeptos = new ArrayList<ViewLugarNacimiento>();
        listDepto = new HashSet<ViewLugarNacimiento>();
        StringBuilder Hql = new StringBuilder();
        try {
            Hql.append(" Select d.codPais,  d.codDepto, d.descDepto, d.codMpio, d.descMpio from  ViewLugarNacimiento as d ");
            Hql.append(" where (d.codPais=:codPais or d.codAni=:codPais) and d.codDepto=:codDepto GROUP BY d.codPais, d.codDepto, d.descDepto, d.codMpio, d.descMpio  order by d.descMpio ");
            q = em.createQuery(Hql.toString());
            q.setParameter("codPais", codPais);
            q.setParameter("codDepto", codDepto);
            resultDeptos = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        
        return resultDeptos;
    }
    
    @Override
    public List<Correg> obtenerCorregimientosPorMpio(int codMpio) {
        EntityManager em = this.getEntityManager();
        resultCorregimientos = new ArrayList<Correg>();
        StringBuilder Hql = new StringBuilder();
        try {
            Hql.append(" Select c from  Correg c ");
            Hql.append(" where c.mpio=:mpio ");
            q = em.createQuery(Hql.toString());
            q.setParameter("mpio", codMpio);
            resultCorregimientos = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        
        return resultCorregimientos;
    }
    
    /**
     * Modificacion:
     * <br>
     * Se altera la consulta para que el codigo del pais lo busque tambien
     * en la columna codAni.
     * <br>
     * José Polo - 14-12-2017
     * @param codiPais
     * @param codiDepto
     * @param codMupio
     * @return 
     */
    @SuppressWarnings("unused")
    @Override
    public ViewLugarNacimiento obtenerLugardeNacimientoCodMpio(Integer codiPais,
            Short codiDepto, Integer codMupio) {
        EntityManager em = this.getEntityManager();
        StringBuilder Hql = new StringBuilder();
        List<ViewLugarNacimiento> list = null;
        List<ViewLugarNacimiento> listLugarDeNacimiento = null;
        listLugarDeNacimiento = new ArrayList<ViewLugarNacimiento>();
        
        //Hql.append(" select v.codPais, v.descPais, v.codDepto, v.descDepto, v.codMpio, v.descMpio from ViewLugarNacimiento v  ");
        Hql.append(" select v from ViewLugarNacimiento v  ");
        Hql.append(" where (v.codPais=:codPais or v.codAni=:codPais) and v.codDepto=:codDepto and v.codMpio=:codMpio ");
        Hql.append(" GROUP BY v.codPais, v.descPais, v.codDepto, v.descDepto, v.codMpio,  v.descMpio  order by v.descMpio");
        
        try {
            q = em.createQuery(Hql.toString());
            q.setParameter("codPais", codiPais);
            q.setParameter("codDepto", codiDepto);
            q.setParameter("codMpio", codMupio);
            
            list = q.getResultList();
            if (list == null || list.isEmpty()) {
                return null;
            } else {
                return list.get(0);
                /*
                Object[] obj = null;
                
                for (Object object : list) {
                    obj = (Object[]) object;
                    Integer codPais = 0;
                    String descPais = null;
                    Short codDepto = 0;
                    String descDepto = null;
                    Integer codMpio = 0;
                    String descMpio = null;
                    
                    if (obj != null && obj.length > 0) {
                        if (obj[0] instanceof Integer) {
                            codPais = (Integer) obj[0];
                        }
                        
                        if (obj[1] instanceof String) {
                            descPais = (String) obj[1];
                        }
                        
                        if (obj[2] instanceof Short) {
                            codDepto = (Short) obj[2];
                        }
                        
                        if (obj[3] instanceof String) {
                            descDepto = (String) obj[3];
                        }
                        
                        if (obj[4] instanceof Integer) {
                            codMpio = (Integer) obj[4];
                        }
                        
                        if (obj[5] instanceof String) {
                            descMpio = (String) obj[5];
                        }
                        
                        ViewLugarNacimiento viewLugarNacimiento = new ViewLugarNacimiento();
                        
                        if (codPais != null) {
                            viewLugarNacimiento.setCodPais(codPais);
                        }
                        
                        if (descPais != null) {
                            viewLugarNacimiento.setDescPais(descPais);
                        }
                        
                        if (codDepto != null) {
                            viewLugarNacimiento.setCodDepto(codDepto);
                        }
                        
                        if (descDepto != null) {
                            viewLugarNacimiento.setDescDepto(descDepto);
                        }
                        
                        if (codMpio != null) {
                            viewLugarNacimiento.setCodMpio(codMpio);
                        }
                        
                        if (descMpio != null) {
                            viewLugarNacimiento.setDescMpio(descMpio);
                        }
                        
                        if (viewLugarNacimiento != null) {
                            listLugarDeNacimiento.add(viewLugarNacimiento);
                        } else {
                            listLugarDeNacimiento = null;
                        }
                    }
                } */
            }
            
            //return (ViewLugarNacimiento) listLugarDeNacimiento.get(0);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            return null;
        } finally {
            em.close();
        }
    }

    /**
     * Modificacion:
     * <br>
     * Se altera la consulta para que el codigo del pais lo busque tambien
     * en la columna codAni.
     * <br>
     * José Polo - 14-12-2017
     * @param codiPais
     * @param codiDepto
     * @param mupio
     * @return 
     */
    @SuppressWarnings("unused")
    @Override
    public ViewLugarNacimiento obtenerLugardeNacimientoMpio(Integer codiPais,
            Short codiDepto, Integer mupio) {
        EntityManager em = this.getEntityManager();
        StringBuilder Hql = new StringBuilder();
        List<ViewLugarNacimiento> list = null;
        List<ViewLugarNacimiento> listLugarDeNacimiento = null;
        listLugarDeNacimiento = new ArrayList<ViewLugarNacimiento>();
        
        //Hql.append(" select v.codPais, v.descPais, v.codDepto, v.descDepto, v.codMpio, v.mpio, v.descMpio from ViewLugarNacimiento v  ");
        Hql.append(" select v from ViewLugarNacimiento v  ");
        Hql.append(" where (v.codPais=:codPais or v.codAni=:codPais) and v.codDepto=:codDepto and v.mpio=:mpio ");
        Hql.append(" GROUP BY v.codPais, v.descPais, v.codDepto, v.descDepto, v.codMpio, v.mpio, v.descMpio  order by v.descMpio");
        
        q = em.createQuery(Hql.toString());
        q.setParameter("codPais", codiPais);
        q.setParameter("codDepto", codiDepto);
        q.setParameter("mpio", mupio);
        
        try {
            list = q.getResultList();
            
            if (list == null || list.isEmpty()) {
                return null;
            } else {
                return list.get(0);
                /*
                Object[] obj = null;
                
                for (Object object : list) {
                    obj = (Object[]) object;
                    Integer codPais = null;
                    String descPais = null;
                    Short codDepto = null;
                    String descDepto = null;
                    Integer codMpio = null;
                    Integer mpio = null;
                    String descMpio = null;
                    
                    if (obj != null && obj.length > 0) {
                        if (obj[0] instanceof Integer) {
                            codPais = (Integer) obj[0];
                        }
                        
                        if (obj[1] instanceof String) {
                            descPais = (String) obj[1];
                        }
                        
                        if (obj[2] instanceof Short) {
                            codDepto = (Short) obj[2];
                        }
                        
                        if (obj[3] instanceof String) {
                            descDepto = (String) obj[3];
                        }
                        
                        if (obj[4] instanceof Integer) {
                            codMpio = (Integer) obj[4];
                        }
                        
                        if (obj[5] instanceof Integer) {
                            mpio = (Integer) obj[5];
                        }
                        
                        if (obj[6] instanceof String) {
                            descMpio = (String) obj[6];
                        }
                        
                        ViewLugarNacimiento viewLugarNacimiento = new ViewLugarNacimiento();
                        
                        if (codPais != null) {
                            viewLugarNacimiento.setCodPais(codPais);
                        }
                        
                        if (descPais != null) {
                            viewLugarNacimiento.setDescPais(descPais);
                        }
                        
                        if (codDepto != null) {
                            viewLugarNacimiento.setCodDepto(codDepto);
                        }
                        
                        if (descDepto != null) {
                            viewLugarNacimiento.setDescDepto(descDepto);
                        }
                        
                        if (codMpio != null) {
                            viewLugarNacimiento.setCodMpio(codMpio);
                        }
                        
                        if (mpio != null) {
                            viewLugarNacimiento.setMpio(mpio);
                        }
                        
                        if (descMpio != null) {
                            viewLugarNacimiento.setDescMpio(descMpio);
                        }
                        
                        if (viewLugarNacimiento != null) {
                            listLugarDeNacimiento.add(viewLugarNacimiento);
                        } else {
                            listLugarDeNacimiento = null;
                        }
                    }
                }*/
            }
            
            //return (ViewLugarNacimiento) listLugarDeNacimiento.get(0);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            return null;
        } finally {
            em.close();
        }
    }

    @Override
    public Pais consultarPais(Integer codPais) {
        EntityManager em = this.getEntityManager();
        List<Pais> listaPais;
        Query query = em.createNamedQuery("Pais.findByCodPais");
        query.setParameter("codPais", codPais);
        try {
            listaPais = query.getResultList();
            if (listaPais != null && !listaPais.isEmpty()) {
                return listaPais.get(0);
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            return null;
        } finally {
            if (em != null) {
                em.close();
            }
        }
        return null;
    }
    
    @Override
    public Mpio consultarMpio(Integer codMpio) {
        EntityManager em = this.getEntityManager();
        List<Mpio> listaMpio;
        Query query = em.createNamedQuery("Mpio.findByCodMpio");
        query.setParameter("codMpio", codMpio);
        try {
            listaMpio = query.getResultList();
            if (listaMpio != null && !listaMpio.isEmpty()) {
                return listaMpio.get(0);
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            return null;
        } finally {
            if (em != null) {
                em.close();
            }
        }
        return null;
    }
    
    @Override
    public Depto consultarDepto(Short codDepto) {
        EntityManager em = this.getEntityManager();
        List<Depto> listaDepto;
        Query query = em.createNamedQuery("Depto.findByCodDepto");
        query.setParameter("codDepto", codDepto);
        try {
            listaDepto = query.getResultList();
            if (listaDepto != null && !listaDepto.isEmpty()) {
                return listaDepto.get(0);
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
            return null;
        } finally {
            if (em != null) {
                em.close();
            }
        }
        return null;
    }
}
