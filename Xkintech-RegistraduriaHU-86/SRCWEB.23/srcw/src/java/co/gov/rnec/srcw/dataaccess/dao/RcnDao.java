package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.config.PropertyGetter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.GrupoSang;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.utilities.DateOperations;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Mauricio Tascon
 */
public class RcnDao extends JpaGenericController<Rcn> implements IRcnDao {

    private static final Logger LOG = Logger.getLogger(RcnDao.class.getName());
    private static final long serialVersionUID = 1L;
    private Rcn temp = null;
    Query q;

    public RcnDao() {
        super(Rcn.class);
    }

    @Override
    public List<Rcn> buscarTodosRcn() {
        EntityManager em = this.getEntityManager();
        List<Rcn> listtRcn;
        q = em.createQuery(" select r from Rcn r ");
        try {
            listtRcn = q.getResultList();
        } finally {
            em.close();
        }
        return listtRcn;
    }

    @Override
    public List<Rcn> buscarPorNAFS(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaN, String codSexo, String codiOficina, String idEstado) {
        EntityManager em = this.getEntityManager();
        List<Rcn> listtRcn = null;
        listtRcn = new ArrayList<Rcn>();
        StringBuffer Hql = new StringBuffer();
        Boolean ponerAnd = false;
        String condicionString = "";
        Estados estados = new Estados();
        Sexo sexo = new Sexo();
        Oficina oficina = new Oficina();
        try {

            Hql.append(" select r from Rcn r ");

            if (apellido1 != null && apellido1.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.primerApellidoInscrito=:apellido1");
                ponerAnd = true;
            }

            if (apellido2.toUpperCase() != null && apellido2.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.segundoApellidoInscrito=:apellido2 ");
                ponerAnd = true;
            }

            if (nombre1 != null && nombre1.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.primerNombreInscrito=:nombre1 ");
                ponerAnd = true;
            }

            if (nombre2 != null && nombre2.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.segundoNombreInscrito=:nombre2 ");
                ponerAnd = true;
            }

            if (fechaN != null) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.fechaNacimientoInscrito=:fechaN ");
                Hql.append("OR r.fechaNacimientoInscritoINV=:fechaNacimientoInscritoINV ");
                ponerAnd = true;
            }

            if (codSexo != null && !codSexo.equals('-')) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.sexo=:codSexo ");
                ponerAnd = true;
            }

            if (codiOficina != null) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.codOficina=:codOficina ");
                ponerAnd = true;
            }

            if (idEstado != null) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.estadoProceso=:idEstado ");
                ponerAnd = true;
            }

            q = em.createQuery(Hql.toString());

            if (apellido1 != null && apellido1.length() > 0) {
                q.setParameter("apellido1", apellido1);
            }

            if (idEstado != null) {
                estados.setCodEstados(idEstado);
                q.setParameter("idEstado", estados);
            }

            if (apellido2 != null && apellido2.length() > 0) {
                q.setParameter("apellido2", apellido2);
            }
            if (nombre1 != null && nombre1.length() > 0) {
                q.setParameter("nombre1", nombre1);
            }
            if (nombre2 != null && nombre2.length() > 0) {
                q.setParameter("nombre2", nombre2);
            }
            if (fechaN != null) {
                q.setParameter("fechaN", fechaN);
                q.setParameter("fechaNacimientoInscritoINV", DateOperations.getFechaFormateada(fechaN, DateOperations.DATE_FORMAT_DD_MM_YYYY));
            }
            if (codSexo != null && !codSexo.equals('-')) {
                sexo.setCodSexo(codSexo);
                q.setParameter("codSexo", sexo);
            }

            if (codiOficina != null) {
                oficina.setCodOficina(codiOficina);
                q.setParameter("codOficina", oficina);
            }

            listtRcn = q.getResultList();

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }

        return listtRcn;
    }

    @Override
    public boolean insertar(Rcn rcn) {
        EntityManager em = this.getEntityManager();
        boolean flag = false;
        temp = null;
        try {
            em.getTransaction().begin();
            em.persist(rcn);
            em.getTransaction().commit();
            flag = true;
        } catch (Exception io) {
            flag = false;
            LOG.log(Level.SEVERE, null, io);

        } finally {
            if (flag == false) {
                em.close();
            } else {
                flag = true;
            }
        }

        return flag;

    }

    @Override
    public boolean update(Rcn rcn) {
        EntityManager em = this.getEntityManager();
        boolean flag = false;
        temp = null;
        try {
            em.getTransaction().begin();
            em.merge(rcn);
            em.getTransaction().commit();
            flag = true;
        } catch (Exception io) {
            flag = false;
            LOG.log(Level.SEVERE, null, io);

        } finally {
            if (flag == false) {
                em.close();
            } else {
                flag = true;
            }
        }

        return flag;

    }

    @Override
    public List<Rcn> validarExistenciaDeUnInscrito(String nuip) {
        EntityManager em = this.getEntityManager();
        List<Rcn> listRcn = null;
        listRcn = new ArrayList<Rcn>();
        StringBuffer Hql = new StringBuffer();
        try {
            Hql.append(" select r from Rcn r where r.numeroDocIdentidadInscrito=:nuip ");
            q = em.createQuery(Hql.toString());
            q.setParameter("nuip", nuip);
            listRcn = q.getResultList();

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return listRcn;
    }

    @Override
    public List<Rcn> validarExistenciaDeUnInscritoPorMadre(String nuip) {
        EntityManager em = this.getEntityManager();
        List<Rcn> listRcn = null;
        listRcn = new ArrayList<Rcn>();
        StringBuilder Hql = new StringBuilder();
        try {
            Hql.append(" select r from Rcn r where r.numDocIdentidadMadre=:numDocIdentidadMadre ");

            q = em.createQuery(Hql.toString());
            q.setParameter("numDocIdentidadMadre", nuip);

            listRcn = q.getResultList();

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return listRcn;
    }

    @Override
    public List<Rcn> validarExistenciaDeUnInscritoPorPadre(String nuip) {
        EntityManager em = this.getEntityManager();
        List<Rcn> listRcn = null;
        listRcn = new ArrayList<Rcn>();
        StringBuilder Hql = new StringBuilder();
        try {
            Hql.append(" select r from Rcn r where r.numeroDocIdentidadPadre=:numeroDocIdentidadPadre");
            q = em.createQuery(Hql.toString());
            q.setParameter("numeroDocIdentidadPadre", nuip);
            listRcn = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return listRcn;
    }

    @Override
    public List<Rcn> validarRegistroExpedido(String serial, Date fechaInscripcion, String numeroDocIdentidadInscrito) {
        EntityManager em = this.getEntityManager();
        List<Rcn> listRcn = null;
        listRcn = new ArrayList<Rcn>();
        StringBuilder Hql = new StringBuilder();
        try {
            Hql.append(" select r from Rcn r where r.serial=:serial and r.fechaInscripcion=:fechaInscripcion  and ");
            Hql.append(" r.numeroDocIdentidadInscrito=:numeroDocIdentidadInscrito OR r.fechaInscripcionINV=:fechaInscripcionINV");
            q = em.createQuery(Hql.toString());
            q.setParameter("serial", serial);
            q.setParameter("fechaInscripcion", fechaInscripcion);
            q.setParameter("fechaInscripcionINV", DateOperations.getFechaFormateada(fechaInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY));
            q.setParameter("numeroDocIdentidadInscrito", numeroDocIdentidadInscrito);
            listRcn = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return listRcn;
    }

    @Override
    public List<Rcn> validarRegistroExpedidoPorEdcionSeriales(String serial, Date fechaInscripcion,
            String codiOficina) {
        EntityManager em = this.getEntityManager();
        List<Rcn> listRcn = null;
        listRcn = new ArrayList<Rcn>();
        StringBuffer Hql = new StringBuffer();
        Boolean ponerAnd = false;
        Oficina oficina = new Oficina();
        String condicionString = "";

        try {
            Hql.append(" select r from Rcn r ");

            if (serial != null && serial.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.serial=:serial ");
                ponerAnd = true;
            }

            if (fechaInscripcion != null) {
                condicionString = (ponerAnd) ? " AND (" : " WHERE ";
                Hql.append(condicionString + " r.fechaInscripcion=:fechaInscripcion ");
                Hql.append("OR r.fechaInscripcionINV=:fechaInscripcionINV) ");
                ponerAnd = true;
            }

            if (codiOficina != null) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.codOficina=:codOficina ");
                ponerAnd = true;
            }

            q = em.createQuery(Hql.toString());

            if (serial != null && serial.length() > 0) {
                q.setParameter("serial", serial);
            }

            if (fechaInscripcion != null) {
                q.setParameter("fechaInscripcion", fechaInscripcion);
                q.setParameter("fechaInscripcionINV", DateOperations.getFechaFormateada(fechaInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY));
            }

            if (codiOficina != null) {
                oficina.setCodOficina(codiOficina);
                q.setParameter("codOficina", oficina);
            }

            listRcn = q.getResultList();

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }

        return listRcn;
    }

    @Override
    public Rcn buscarPorNumeroDocumento(String Numero) {
//		StringBuffer Hql = new StringBuffer();
//		Boolean ponerAnd = false;
//		String condicionString = "";
//		
//		
//		Hql.append(" select r from Rcn r ");
//		if (rcn) {
//			condicionString = (ponerAnd) ? " AND " : " WHERE ";
//			Hql.append(condicionString + " r.primerApellidoInscrito=:apellido1 ");
//			ponerAnd = true;
//		}
//		

        return null;
    }

    @Override
    public List<Rcn> buscarImplicadoInscrito(String nuip, String estado) {
        EntityManager em = this.getEntityManager();
        List<Rcn> result = null;
        result = new ArrayList<Rcn>();
        Estados estados = new Estados();
        try {
            q = em.createQuery(" select r from Rcn r where r.numeroDocIdentidadInscrito=:numeroDocIdentidadInscrito and r.estadoProceso=:estadoProceso ");
            estados.setCodEstados(estado);
            q.setParameter("estadoProceso", estados);
            q.setParameter("numeroDocIdentidadInscrito", nuip);
            result = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return result;
    }

    @Override
    public List<Rcn> buscarImplicadoMadre(String nuip, String estado) {
        EntityManager em = this.getEntityManager();
        List<Rcn> result = null;
        result = new ArrayList<Rcn>();
        Estados estados = new Estados();
        try {
            q = em.createQuery(" select r from Rcn r where r.numeroDocIdentidadInscrito=:numeroDocIdentidadInscrito and r.estadoProceso=:estadoProceso ");
            estados.setCodEstados(estado);
            q.setParameter("estadoProceso", estados);
            q.setParameter("numeroDocIdentidadInscrito", nuip);
            result = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return result;
    }

    @Override
    public List<Rcn> buscarImplicadoPadre(String nuip, String estado) {
        EntityManager em = this.getEntityManager();
        List<Rcn> result = null;
        result = new ArrayList<Rcn>();
        Estados estados = new Estados();
        try {
            q = em.createQuery(" select r from Rcn r where r.numeroDocIdentidadInscrito=:numeroDocIdentidadInscrito and r.estadoProceso=:estadoProceso ");
            estados.setCodEstados(estado);
            q.setParameter("estadoProceso", estados);
            q.setParameter("numeroDocIdentidadInscrito", nuip);
            result = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }

        return result;
    }

    @Override
    public List<Rcn> buscarImplicadoTestigo1(String nuip, String estado) {
        EntityManager em = this.getEntityManager();
        List<Rcn> result = null;
        result = new ArrayList<Rcn>();
        Estados estados = new Estados();
        try {
            q = em.createQuery(" select r from Rcn r where r.numeroDocIdentidadInscrito=:numeroDocIdentidadInscrito and r.estadoProceso=:estadoProceso ");
            estados.setCodEstados(estado);
            q.setParameter("estadoProceso", estados);
            q.setParameter("numeroDocIdentidadInscrito", nuip);
            result = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return result;
    }

    @Override
    public List<Rcn> buscarImplicadoTestigo2(String nuip, String estado) {
        EntityManager em = this.getEntityManager();
        List<Rcn> result = null;
        result = new ArrayList<Rcn>();
        Estados estados = new Estados();
        try {
            q = em.createQuery(" select r from Rcn r where r.numeroDocIdentidadInscrito=:numeroDocIdentidadInscrito and r.estadoProceso=:estadoProceso ");
            estados.setCodEstados(estado);
            q.setParameter("estadoProceso", estados);
            q.setParameter("numeroDocIdentidadInscrito", nuip);
            result = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return result;

    }

    @Override
    public List<Rcn> buscarImplicadoDeclarante(String nuip, String estado) {
        EntityManager em = this.getEntityManager();
        List<Rcn> result = null;
        result = new ArrayList<Rcn>();
        Estados estados = new Estados();
        try {
            q = em.createQuery(" select r from Rcn r where r.numeroDocIdentidadInscrito=:numeroDocIdentidadInscrito and r.estadoProceso=:estadoProceso ");
            estados.setCodEstados(estado);
            q.setParameter("estadoProceso", estados);
            q.setParameter("numeroDocIdentidadInscrito", nuip);
            result = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return result;

    }

    @Override
    public Set<GrupoSang> obtenerGrupoSanguineo() {
        EntityManager em = this.getEntityManager();
        Set<GrupoSang> result = new HashSet<GrupoSang>(0);
        List<GrupoSang> listgrupo = new ArrayList<GrupoSang>();
        try {
            q = em.createQuery(" select g.grupoSangPK.grupoSang from GrupoSang g   ");
            listgrupo = q.getResultList();
            result = new HashSet<GrupoSang>(listgrupo);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return result;
    }

    @Override
    public Set<GrupoSang> obtenerFactorRH() {
        EntityManager em = this.getEntityManager();
        Set<GrupoSang> result = new HashSet<GrupoSang>(0);
        List<GrupoSang> listgrupo = new ArrayList<GrupoSang>();
        try {
            q = em.createQuery(" select g.grupoSangPK.factorRh from GrupoSang g   ");
            listgrupo = q.getResultList();
            result = new HashSet<GrupoSang>(listgrupo);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return result;
    }

    @Override
    public List<Particula> obtenerParticula() {
        EntityManager em = this.getEntityManager();
        List<Particula> result = new ArrayList<Particula>();
        try {
            q = em.createQuery(" from Particula  ");
            result = q.getResultList();

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return result;
    }

    @Override
    public Rcn buscarPorId(Integer Id) {
        return find(Id);
    }

    /**
     * Consultar datos disponibles para IRG en inscripcion
     *
     * Leonardo Herrera Rojas - 11-25-2018
     *
     * @param tipoOficina Tipo de oficina
     * @return Lista de datos encontrados
     */
    public List<String> consultarIrgInscRcn(String tipoOficina) {
        try {
            String consulta;
            Query query;
            EntityManager em = this.getEntityManager();

            consulta = "SELECT CONCAT("
                    + "IFNULL(LPAD(T1.serial, 10, '0'), ''),'±',"
                    + "IFNULL(DATE_FORMAT(T1.fechaInscripcion, '%Y%m%d'), IFNULL(CONCAT(SUBSTRING(fechaInscripcionINV, 7, 4), SUBSTRING(fechaInscripcionINV, 4, 2), SUBSTRING(fechaInscripcionINV, 1, 2)), '')), '±',"
                    + "IF(LENGTH(T1.numeroDocIdentidadInscrito) > 0 AND LENGTH(T1.numeroDocIdentidadInscrito) <= 10, IFNULL(UCASE(LPAD(T1.numeroDocIdentidadInscrito, 10, '0')), ''), ''),'±',"
                    + "IF(LENGTH(T1.numeroDocIdentidadInscrito) = 11, IFNULL(UCASE(T1.numeroDocIdentidadInscrito), ''), ''),'±',"
                    + "IFNULL(T1.codOficina, ''),'±',"
                    + "IFNULL(T1.claseDocIdentidadInscrito, ''), '±',"
                    + "IF(T1.claseDocIdentidadInscrito = 'CC', IFNULL(T1.numeroDocIdentidadInscrito, ''), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerApellidoInscrito, 'Ð', 'Ñ')), ''),'±',"
                    + "CONCAT(IF(particulaInscrito IS NOT NULL AND particulaInscrito > 0, CONCAT(TRIM(paI.PARDescr), ' '), ''), IFNULL(UCASE(REPLACE(T1.segundoApellidoInscrito, 'Ð', 'Ñ')), '')), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerNombreInscrito, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(T1.segundoNombreInscrito, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(T1.Sexo, ''),'±',"
                    + "IFNULL(T3.equivalenciaSirc, ''), '±',"
                    + "IFNULL(DATE_FORMAT(T1.fechaNacimientoInscrito, '%Y%m%d'), IFNULL(CONCAT(SUBSTRING(fechaNacimientoInscritoINV, 7, 4), SUBSTRING(fechaNacimientoInscritoINV, 4, 2), SUBSTRING(fechaNacimientoInscritoINV, 1, 2)), '')),'±',"
                    + "IFNULL(T1.paisNacimientoInscrito, ''),'±',"
                    + "IF(T1.deptoNacimientoInscrito <> 0, IFNULL(T1.deptoNacimientoInscrito, ''),  ''),'±',"
                    + "IF(T1.paisNacimientoInscrito = 24400, IFNULL(m.mpio, ''), ''),'±',"
                    + "IFNULL(c.codCorreg, ''),'±',"
                    + "IF(T1.paisNacimientoInscrito <> 24400, IFNULL(T1.mpioNacimientoInscrito, ''), ''),'±',"
                    + "IFNULL(T1.claseDocIdentidadMadre, ''),'±',"
                    + "IFNULL(UCASE(T1.numDocIdentidadMadre), ''), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerApellidoMadre, 'Ð', 'Ñ')), ''), '±',"
                    + "CONCAT(IF(particulaMadre IS NOT NULL AND particulaMadre > 0, CONCAT(TRIM(paM.PARDescr), ' '), ''), IFNULL(UCASE(REPLACE(T1.segundoApellidoMadre, 'Ð', 'Ñ')), '')), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerNombreMadre, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(T1.segundoNombreMadre, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(T1.claseDocIdentidadPadre, ''), '±',"
                    + "IFNULL(UCASE(T1.numeroDocIdentidadPadre), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerApellidoPadre, 'Ð', 'Ñ')), ''), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.segundoApellidoPadre, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerNombrePadre, 'Ð', 'Ñ')), ''), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.segundoNombrePadre, 'Ð', 'Ñ')), ''), '±',"
                    + "IFNULL(T1.tipoDeclarante, ''), '±',"
                    + "IFNULL(RIGHT(T1.tipoDeclaranteJuridico, 2), ''),'±',"
                    + "IFNULL(T1.claseDocIdentidadDeclarante, ''), '±',"
                    + "IFNULL(UCASE(T1.numDocIdentidadDeclarante), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerApellidoDeclarante, 'Ð', 'Ñ')), ''),'±',"
                    + "CONCAT(IF(particulaDeclarante IS NOT NULL AND particulaDeclarante > 0, CONCAT(TRIM(paD.PARDescr), ' '), ''), IFNULL(UCASE(REPLACE(T1.segundoApellidoDeclarante, 'Ð', 'Ñ')), '')), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerNombreDeclarante, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(T1.segundoNombreDeclarante, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(REPLACE(T1.claseDocIdentidadTestigo1, 'ST', ''), ''), '±',"
                    + "IFNULL(UCASE(T1.numDocIdentidadTestigo1), ''), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerApellidoTestigo1, 'Ð', 'Ñ')), ''),'±',"
                    + "CONCAT(IF(particulaTestigo1 IS NOT NULL AND particulaTestigo1 > 0, CONCAT(TRIM(paT1.PARDescr), ' '), ''), IFNULL(UCASE(REPLACE(T1.segundoApellidoTestigo1, 'Ð', 'Ñ')), '')), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerNombreTestigo1, 'Ð', 'Ñ')), ''), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.segundoNombreTestigo1, 'Ð', 'Ñ')), ''), '±',"
                    + "IFNULL(REPLACE(T1.claseDocIdentidadTestigo2, 'ST', ''), ''), '±',"
                    + "IFNULL(UCASE(T1.numDocIdentidadTestigo2), ''), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerApellidoTestigo2, 'Ð', 'Ñ')), ''),'±',"
                    + "CONCAT(IF(particulaTestigo2 IS NOT NULL AND particulaTestigo2 > 0, CONCAT(TRIM(paT2.PARDescr), ' '), ''), IFNULL(UCASE(REPLACE(T1.segundoApellidoTestigo2, 'Ð', 'Ñ')), '')) ,'±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerNombreTestigo2, 'Ð', 'Ñ')), ''), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.segundoNombreTestigo2, 'Ð', 'Ñ')), ''), '±',"
                    + "IFNULL(T1.primeraNacionalidadMadre, ''), '±',"
                    + "IFNULL(T1.segundaNacionalidadMadre, ''),'±',"
                    + "IFNULL(T1.primeraNacionalidadPadre, ''), '±',"
                    + "IFNULL(T1.segundaNacionalidadPadre, ''),'±',"
                    + "IFNULL(T1.tipoFiliacion, ''),'±',"
                    + "IFNULL(T1.tipoDocAntecedente, ''), '±',"
                    + "IF(T1.tipoDocAntecedente = 'CC', IFNULL(UCASE(T1.numeroDocIdentidadInscrito), ''), IFNULL(UCASE(T1.numCertificadoNacidoVivo), '')),'±',"
                    + "'','±',"
                    + "IFNULL(UCASE(T1.nombreFuncionarioAutoriza), ''),'±',"
                    + "IFNULL(notasIRG, ''),'±',"
                    + "'','±',"
                    + "'','±',"
                    + "'','±',"
                    + "IFNULL((SELECT GROUP_CONCAT(DISTINCT codObservacion SEPARATOR '|')  FROM SIRCANI.observacionesRCN AS o WHERE T1.idRCN = o.idRCN), ''),'±',"
                    + "IFNULL(T1.primeraNacionalidadInscrito, ''),'±',"
                    + "IFNULL(T1.segundaNacionalidadInscrito, ''),'±',"
                    + "IFNULL(DATE_FORMAT(T1.horaNacimientoInscrito, '%H:%i'), ''),'±',"
                    + "'','±',"
                    + "'','±',"
                    + "'','±',"
                    + "'','±',"
                    + "'','±',"
                    + "'','±',"
                    + "'','±',"
                    + "'','±',"
                    + "'') AS dato "
                    + "FROM SIRCANI.RCN AS T1  "
                    + "LEFT JOIN SIRCANI.particula AS paI ON T1.particulaInscrito = paI.PARId "
                    + "LEFT JOIN SIRCANI.particula AS paM ON T1.particulaMadre = paM.PARId "
                    + "LEFT JOIN SIRCANI.particula AS paD ON T1.particulaDeclarante = paD.PARId "
                    + "LEFT JOIN SIRCANI.particula AS paT1 ON T1.particulaTestigo1 = paT1.PARId "
                    + "LEFT JOIN SIRCANI.particula AS paT2 ON T1.particulaTestigo2 = paT2.PARId "
                    + "LEFT JOIN SIRCANI.oficina AS T2 ON T1.codOficina = T2.codOficina  "
                    + "LEFT JOIN SIRCANI.grupoSang AS T3 ON (T1.codGrupoSang = T3.grupoSang AND T1.factorRh = T3.factorRh)  "
                    + "LEFT JOIN SIRCANI.mpio AS m ON m.codMpio = T1.mpioNacimientoInscrito "
                    + "LEFT JOIN SIRCANI.correg AS c ON c.idCorreg = T1.corregNacimientoInscrito  "
                    + "WHERE T1.tipoEventoRCX IN (:tipoEvento) AND T1.estadoProceso IN (:estadoProceso) AND T2.tipoOficina = :tpoOficina";

            query = em.createNativeQuery(consulta);

            query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO")));
            query.setParameter("tipoEvento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION")));
            query.setParameter("tpoOficina", tipoOficina);

            List<String> listaDatos = (List<String>) query.getResultList();
            return listaDatos;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Consultar datos disponibles para IRG en inscripcion
     *
     * Leonardo Herrera Rojas - 11-25-2018
     *
     * @param tipoOficina Tipo de oficina
     */
    public void actualizarIrgInscRcn(String tipoOficina) {
        try {
            String consulta;
            Query query;
            EntityManager em = this.getEntityManager();
            em.getTransaction().begin();
            consulta = "UPDATE SIRCANI.RCN AS T1  "
                    + "LEFT JOIN SIRCANI.oficina AS T2 ON T1.codOficina = T2.codOficina  "
                    + "LEFT JOIN SIRCANI.grupoSang AS T3 ON (T1.codGrupoSang = T3.grupoSang AND T1.factorRh = T3.factorRh)  "
                    + "LEFT JOIN SIRCANI.mpio AS m ON m.codMpio = T1.mpioNacimientoInscrito "
                    + "LEFT JOIN SIRCANI.correg AS c ON c.idCorreg = T1.corregNacimientoInscrito  "
                    + "SET T1.estadoProceso = 'II', T1.fechaActualizacion=NOW() "
                    + "WHERE T1.tipoEventoRCX IN (:tipoEvento) AND T1.estadoProceso IN (:estadoProceso) AND T2.tipoOficina = :tpoOficina";

            query = em.createNativeQuery(consulta);

            query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO")));
            query.setParameter("tipoEvento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION")));
            query.setParameter("tpoOficina", tipoOficina);

            query.executeUpdate();
            em.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    
    /**
     * Consultar datos disponibles para IRG en remplazo
     *
     * @param tipoOficina Tipo de oficina
     * @return Lista de datos encontrados
     *
     * Leonardo Herrera Rojas - 11-25-2018
     */
    public List<String> consultarIrgRempRcn(String tipoOficina) {
        try {
            String consulta;
            Query query;
            EntityManager em = this.getEntityManager();

            consulta = "SELECT  CONCAT( "
                    + "IFNULL(LPAD(T1.serial, 10, '0'), ''),'±',"
                    + "IFNULL(DATE_FORMAT(T1.fechaInscripcion, '%Y%m%d'), IFNULL(CONCAT(SUBSTRING(fechaInscripcionINV, 7, 4), SUBSTRING(fechaInscripcionINV, 4, 2), SUBSTRING(fechaInscripcionINV, 1, 2)), '')), '±',"
                    + "IF (LENGTH(T1.numeroDocIdentidadInscrito) > 0 AND LENGTH(T1.numeroDocIdentidadInscrito) <= 10, IFNULL(UCASE(LPAD(T1.numeroDocIdentidadInscrito, 10, '0')), ''), ''),'±',"
                    + "IF (LENGTH(T1.numeroDocIdentidadInscrito) = 11, IFNULL(UCASE(T1.numeroDocIdentidadInscrito), ''), ''),'±',"
                    + "IFNULL(T1.codOficina, ''),'±',"
                    + "IFNULL(T1.claseDocIdentidadInscrito, ''), '±',"
                    + "IFNULL(UCASE(T1.numeroDocIdentidadInscrito), ''), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerApellidoInscrito, 'Ð', 'Ñ')), ''),'±',"
                    + "CONCAT(IF(particulaInscrito IS NOT NULL AND particulaInscrito > 0, CONCAT(TRIM(paI.PARDescr), ' '), ''), IFNULL(UCASE(REPLACE(T1.segundoApellidoInscrito, 'Ð', 'Ñ')), '')), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerNombreInscrito, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(T1.segundoNombreInscrito, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(T1.Sexo, ''),'±',"
                    + "IFNULL(T3.equivalenciaSirc, ''), '±',"
                    + "IFNULL(DATE_FORMAT(T1.fechaNacimientoInscrito, '%Y%m%d'), IFNULL(CONCAT(SUBSTRING(fechaNacimientoInscritoINV, 7, 4), SUBSTRING(fechaNacimientoInscritoINV, 4, 2), SUBSTRING(fechaNacimientoInscritoINV, 1, 2)), '')),'±',"
                    + "IFNULL(T1.paisNacimientoInscrito, ''),'±',"
                    + "IF(T1.deptoNacimientoInscrito <> 0, IFNULL(T1.deptoNacimientoInscrito, ''),  ''),'±',"
                    + "IF(T1.paisNacimientoInscrito = 24400, IFNULL(m.mpio, ''), ''),'±',"
                    + "IFNULL(c.codCorreg, ''),'±',"
                    + "IF(T1.paisNacimientoInscrito <> 24400, IFNULL(T1.mpioNacimientoInscrito, ''), ''),'±',"
                    + "IFNULL(T1.claseDocIdentidadMadre, ''),'±',"
                    + "IFNULL(UCASE(T1.numDocIdentidadMadre), ''), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerApellidoMadre, 'Ð', 'Ñ')), ''), '±',"
                    + "CONCAT(IF(particulaMadre IS NOT NULL AND particulaMadre > 0, CONCAT(TRIM(paM.PARDescr), ' '), ''), IFNULL(UCASE(REPLACE(T1.segundoApellidoMadre, 'Ð', 'Ñ')), '')), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerNombreMadre, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(T1.segundoNombreMadre, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(T1.claseDocIdentidadPadre, ''), '±',"
                    + "IFNULL(UCASE(T1.numeroDocIdentidadPadre), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerApellidoPadre, 'Ð', 'Ñ')), ''), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.segundoApellidoPadre, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerNombrePadre, 'Ð', 'Ñ')), ''), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.segundoNombrePadre, 'Ð', 'Ñ')), ''), '±',"
                    + "IFNULL(T1.tipoDeclarante, ''), '±',"
                    + "IFNULL(RIGHT(T1.tipoDeclaranteJuridico, 2), ''),'±',"
                    + "IFNULL(T1.claseDocIdentidadDeclarante, ''), '±',"
                    + "IFNULL(UCASE(T1.numDocIdentidadDeclarante), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerApellidoDeclarante, 'Ð', 'Ñ')), ''),'±',"
                    + "CONCAT(IF(particulaDeclarante IS NOT NULL AND particulaDeclarante > 0, CONCAT(TRIM(paD.PARDescr), ' '), ''), IFNULL(UCASE(REPLACE(T1.segundoApellidoDeclarante, 'Ð', 'Ñ')), '')), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerNombreDeclarante, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(T1.segundoNombreDeclarante, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(REPLACE(T1.claseDocIdentidadTestigo1, 'ST', ''), ''), '±',"
                    + "IFNULL(UCASE(T1.numDocIdentidadTestigo1), ''), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerApellidoTestigo1, 'Ð', 'Ñ')), ''),'±',"
                    + "CONCAT(IF(particulaTestigo1 IS NOT NULL AND particulaTestigo1 > 0, CONCAT(TRIM(paT1.PARDescr), ' '), ''), IFNULL(UCASE(REPLACE(T1.segundoApellidoTestigo1, 'Ð', 'Ñ')), '')), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerNombreTestigo1, 'Ð', 'Ñ')), ''), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.segundoNombreTestigo1, 'Ð', 'Ñ')), ''), '±',"
                    + "IFNULL(REPLACE(T1.claseDocIdentidadTestigo2, 'ST', ''), ''), '±',"
                    + "IFNULL(UCASE(T1.numDocIdentidadTestigo2), ''), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerApellidoTestigo2, 'Ð', 'Ñ')), ''),'±',"
                    + "CONCAT(IF(particulaTestigo2 IS NOT NULL AND particulaTestigo2 > 0, CONCAT(TRIM(paT2.PARDescr), ' '), ''), IFNULL(UCASE(REPLACE(T1.segundoApellidoTestigo2, 'Ð', 'Ñ')), '')) ,'±',"
                    + "IFNULL(UCASE(REPLACE(T1.primerNombreTestigo2, 'Ð', 'Ñ')), ''), '±',"
                    + "IFNULL(UCASE(REPLACE(T1.segundoNombreTestigo2, 'Ð', 'Ñ')), ''), '±',"
                    + "IFNULL(T1.primeraNacionalidadMadre, ''), '±',"
                    + "IFNULL(T1.segundaNacionalidadMadre, ''),'±',"
                    + "IFNULL(T1.primeraNacionalidadPadre, ''), '±',"
                    + "IFNULL(T1.segundaNacionalidadPadre, ''),'±',"
                    + "IFNULL(T1.tipoFiliacion, ''),'±',"
                    + "IFNULL(T1.tipoDocAntecedente, ''), '±',"
                    + "IFNULL(UCASE(T1.numCertificadoNacidoVivo), ''),'±',"
                    + "'','±',"
                    + "IFNULL(UCASE(T1.nombreFuncionarioAutoriza), ''),'±',"
                    + "IFNULL(notasIRG, ''),'±',"
                    + "'','±',"
                    + "LPAD(SUBSTRING(notas, (INSTR(notas, '=74=Serial') + 11), INSTR(notas, ';Fecha de Inscripci') - (INSTR(notas, '=74=Serial') + 11)), 10, '0'),'±',"
                    + "IFNULL(DATE_FORMAT(STR_TO_DATE(SUBSTRING(notas, INSTR(notas, ';Fecha de Inscripci') + 22, 10), '%d%m%Y'), '%Y%m%d'), CONCAT(SUBSTRING(SUBSTRING(notas, INSTR(notas, ';Fecha de Inscripci') + 22, 10), 5,4), SUBSTRING(SUBSTRING(notas, INSTR(notas, ';Fecha de Inscripci') + 22, 10), 3,2),SUBSTRING(SUBSTRING(notas, INSTR(notas, ';Fecha de Inscripci') + 22, 10), 1,2))),'±',"
                    + "IFNULL((SELECT GROUP_CONCAT(DISTINCT codObservacion SEPARATOR '|')  FROM SIRCANI.observacionesRCN AS o WHERE T1.idRCN = o.idRCN), ''),'±',"
                    + "IFNULL(T1.primeraNacionalidadInscrito, ''),'±',"
                    + "IFNULL(T1.segundaNacionalidadInscrito, ''),'±',"
                    + "IFNULL(DATE_FORMAT(T1.horaNacimientoInscrito, '%H:%i'), ''),'±',"
                    + "'','±',"
                    + "'','±',"
                    + "'','±',"
                    + "'','±',"
                    + "'','±',"
                    + "'','±',"
                    + "'','±',"
                    + "'','±',"
                    + "'') AS dato "
                    + "FROM SIRCANI.RCN AS T1  "
                    + "LEFT JOIN SIRCANI.particula AS paI ON T1.particulaInscrito = paI.PARId "
                    + "LEFT JOIN SIRCANI.particula AS paM ON T1.particulaMadre = paM.PARId "
                    + "LEFT JOIN SIRCANI.particula AS paD ON T1.particulaDeclarante = paD.PARId "
                    + "LEFT JOIN SIRCANI.particula AS paT1 ON T1.particulaTestigo1 = paT1.PARId "
                    + "LEFT JOIN SIRCANI.particula AS paT2 ON T1.particulaTestigo2 = paT2.PARId "
                    + "LEFT JOIN SIRCANI.oficina AS T2 ON T1.codOficina = T2.codOficina  "
                    + "LEFT JOIN SIRCANI.grupoSang AS T3 ON (T1.codGrupoSang = T3.grupoSang AND T1.factorRh = T3.factorRh)  "
                    + "LEFT JOIN SIRCANI.mpio AS m ON m.codMpio = T1.mpioNacimientoInscrito  "
                    + "LEFT JOIN SIRCANI.correg AS c ON c.idCorreg = T1.corregNacimientoInscrito  "
                    + "WHERE T1.tipoEventoRCX IN (:tipoEvento) AND T1.estadoProceso IN (:estadoProceso) AND T2.tipoOficina = :tpoOficina";

            query = em.createNativeQuery(consulta);

            query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO")));
            query.setParameter("tipoEvento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"), PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO")));
            query.setParameter("tpoOficina", tipoOficina);

            List<String> listaDatos = (List<String>) query.getResultList();
            return listaDatos;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Consultar datos disponibles para IRG en remplazo
     *
     * Leonardo Herrera Rojas - 11-25-2018
     *
     * @param tipoOficina Tipo de oficina
     */
    public void actualizarIrgRempRcn(String tipoOficina) {
        try {
            String consulta;
            Query query;
            EntityManager em = this.getEntityManager();
            em.getTransaction().begin();
            consulta = "UPDATE SIRCANI.RCN AS T1  "
                    + "LEFT JOIN SIRCANI.oficina AS T2 ON T1.codOficina = T2.codOficina  "
                    + "LEFT JOIN SIRCANI.grupoSang AS T3 ON (T1.codGrupoSang = T3.grupoSang AND T1.factorRh = T3.factorRh)  "
                    + "LEFT JOIN SIRCANI.mpio AS m ON m.codMpio = T1.mpioNacimientoInscrito  "
                    + "LEFT JOIN SIRCANI.correg AS c ON c.idCorreg = T1.corregNacimientoInscrito  "
                    + "SET T1.estadoProceso = 'II', T1.fechaActualizacion=NOW() "
                    + "WHERE T1.tipoEventoRCX IN (:tipoEvento) AND T1.estadoProceso IN (:estadoProceso) AND T2.tipoOficina = :tpoOficina";

            query = em.createNativeQuery(consulta);

            query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO")));
            query.setParameter("tipoEvento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"), PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO")));
            query.setParameter("tpoOficina", tipoOficina);

            query.executeUpdate();
            em.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
@Override
    public void actualizarEstadosFecha(List<Integer> listaRCN, String estado) {
        EntityManager em = this.getEntityManager();
        em.getTransaction().begin();
        
        String consulta = "UPDATE SIRCANI.RCN "
                + "SET estadoProceso = :estado, fechaActualizacion = NOW() "
                + "WHERE idRCN IN (:idRCN)";
        
        Query query = em.createNativeQuery(consulta);
        query.setParameter("estado", estado);
        query.setParameter("idRCN", listaRCN);
        
        query.executeUpdate();
        em.getTransaction().commit();
    }
			
    /**
     * HU-39
	 * Consultar RCN para gestión de Estados HU-39 DEF: Método de búsqueda NAFT
     * mas Identificación para Gestión de estados.
     *
     * @param numeroDocIdentidadInscrito
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaN
     * @param codSexo
     *
     * @return Lista de datos encontrados.
     *
     * Raul Barrios 2022-09-09
     */
    @Override
    public List<Rcn> buscarPorNAFSRCN_GestionEstados(String numeroDocIdentidadInscrito, String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaN, String codSexo) {
        EntityManager em = this.getEntityManager();
        List<Rcn> listtRcn = null;
        listtRcn = new ArrayList<>();
        StringBuffer Hql = new StringBuffer();
        Sexo sexo = new Sexo();
        try {

            Hql.append(" select r from Rcn r "
                    + " WHERE r.primerApellidoInscrito=:apellido1"
                    + " AND r.primerNombreInscrito=:nombre1 "
                    + " AND (r.fechaNacimientoInscrito=:fechaN OR r.fechaNacimientoInscritoINV=:fechaNacimientoInscritoINV) ");

            if (numeroDocIdentidadInscrito != null && numeroDocIdentidadInscrito.length() > 0) {
                Hql.append(" AND r.numeroDocIdentidadInscrito =:numeroDocIdentidadInscrito");
            }

            if (apellido2.toUpperCase() != null && apellido2.length() > 0) {
                Hql.append(" AND r.segundoApellidoInscrito=:apellido2 ");
            }

            if (nombre2 != null && nombre2.length() > 0) {
                Hql.append(" AND r.segundoNombreInscrito=:nombre2 ");
            }

            if (codSexo != null && !codSexo.equals('-')) {
                Hql.append(" AND r.sexo=:codSexo ");
            }

            q = em.createQuery(Hql.toString());
            
            if (numeroDocIdentidadInscrito != null && numeroDocIdentidadInscrito.length() > 0) {
                q.setParameter("numeroDocIdentidadInscrito", numeroDocIdentidadInscrito);
            }

            q.setParameter("apellido1", apellido1);
            q.setParameter("nombre1", nombre1);
            q.setParameter("fechaN", fechaN);
            q.setParameter("fechaNacimientoInscritoINV", DateOperations.getFechaFormateada(fechaN, DateOperations.DATE_FORMAT_DD_MM_YYYY));

            if (apellido2 != null && apellido2.length() > 0) {
                q.setParameter("apellido2", apellido2);
            }
            if (nombre2 != null && nombre2.length() > 0) {
                q.setParameter("nombre2", nombre2);
            }

            if (codSexo != null && !codSexo.equals('-')) {
                sexo.setCodSexo(codSexo);
                q.setParameter("codSexo", sexo);
            }

            listtRcn = q.getResultList();

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }

        return listtRcn;
    }
    
    /**
     * cambiarEstado HU-39 DEF: Método para cambiar el estado del RC Raul
     * Barrios 2022-09-09
     *
     * @param loginUser
     * @param idRCN
     * @param nuevoEstado
     */
    @Override
    public void cambiarEstado(int idRCN, String nuevoEstado, String loginUser) {
        String sqlUpdate;
        Query query;
        EntityManager em = this.getEntityManager();
        try {
            em.getTransaction().begin();
            sqlUpdate = "UPDATE SIRCANI.RCN AS rcn SET rcn.estadoProceso = :nuevoEstado, rcn.fechaActualizacion = NOW() , rcn.usuarioActualizacion = :usuarioActualizacion"
                    + " WHERE rcn.idRCN = :idRCN";
            query = em.createNativeQuery(sqlUpdate);
            query.setParameter("nuevoEstado", nuevoEstado);
            query.setParameter("usuarioActualizacion", loginUser);
            query.setParameter("idRCN", idRCN);
            query.executeUpdate();
            em.getTransaction().commit();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "CambiarEstadoRCD", e);
        } finally {
            em.close();
        }
    }
        
    /**
     * <p>
     * Hu-78:
     * Metodo que consulta por NAF y obtiene el Inscrito, Esta consulta se
     * realiza en la tabla RCN de SRCWeb.</p>
     * <p>
     * Autor: Cristhian Pinillos Torres - 17/11/2023</p>
     *
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaNacimiento
     * @param sexo 
     * 
     * @throws java.lang.Exception
     * 
     * @return La lista Rcn con los datos encontrados.
     */
    @Override
    public List<Rcn> buscarPorNAFSSrcweb(String apellido1, String apellido2, String nombre1, String nombre2,
            Date fechaNacimiento, Sexo sexo) throws Exception{
        
        EntityManager em = this.getEntityManager();
        List<Rcn> listtRcn = null;
        listtRcn = new ArrayList<Rcn>();
        StringBuffer Hql = new StringBuffer();
        Boolean ponerAnd = false;
        String condicionString = "";

        try {

            Hql.append(" select r from Rcn r ");

            if (apellido1 != null && apellido1.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.primerApellidoInscrito=:apellido1");
                ponerAnd = true;
            }

            if (apellido2.toUpperCase() != null && apellido2.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.segundoApellidoInscrito=:apellido2 ");
                ponerAnd = true;
            }

            if (nombre1 != null && nombre1.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.primerNombreInscrito=:nombre1 ");
                ponerAnd = true;
            }

            if (nombre2 != null && nombre2.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.segundoNombreInscrito=:nombre2 ");
                ponerAnd = true;
            }
            
            if (fechaNacimiento != null) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.fechaNacimientoInscrito=:fechaNacimiento ");
                ponerAnd = true;
            }
            
            if (sexo != null) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.sexo=:sexoIns ");
                ponerAnd = true;
            }

            Query query = em.createQuery(Hql.toString());

            if (apellido1 != null && apellido1.length() > 0) {
                query.setParameter("apellido1", apellido1);
            }

            if (apellido2 != null && apellido2.length() > 0) {
                query.setParameter("apellido2", apellido2);
            }
            if (nombre1 != null && nombre1.length() > 0) {
                query.setParameter("nombre1", nombre1);
            }
            if (nombre2 != null && nombre2.length() > 0) {
                query.setParameter("nombre2", nombre2);
            }
            
            if (fechaNacimiento != null) {
                query.setParameter("fechaNacimiento", fechaNacimiento);
            }
            if (sexo != null) {
                query.setParameter("sexoIns", sexo);
            }
            listtRcn = query.getResultList();
        } finally {
            em.close();
        }     
        return listtRcn;
    }
}
