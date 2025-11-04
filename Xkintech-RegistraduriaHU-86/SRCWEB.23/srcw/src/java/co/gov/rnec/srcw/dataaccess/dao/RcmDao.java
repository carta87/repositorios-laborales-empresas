/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.utilities.DateOperations;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManager;
import javax.persistence.Query;

/**
 *
 * @author Sergio
 */
public class RcmDao extends JpaGenericController<Rcm> implements IRcmDao {

    private static final Logger LOG = Logger.getLogger(RcmDao.class.getName());
    private Query q;

    public RcmDao() {
        super(Rcm.class);
    }

    @Override
    public List<Rcm> traerRcmsParaTomoYFolio(String apellidoEl1, String apellidoEl2, String nombreEl1, String nombreEl2,
            String apellidoLa1, String apellidoLa2, String nombreLa1, String nombreLa2, String codOficinaRCM, List<String> estadosList) {
        EntityManager em = this.getEntityManager();
        try {
            StringBuilder query = new StringBuilder();
            List<Rcm> valores = null;

            query.append("SELECT * FROM RCM WHERE primerApellidoContrayente ='");
            query.append(apellidoEl1.toUpperCase()).append("'");

            if (apellidoEl2 != null && apellidoEl2.length() > 0) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("segundoApellidoContrayente", apellidoEl2.toUpperCase()));
            }

            query.append(" AND  ");
            query.append(generarPedazoDeQueryParaVacios("primerNombreContrayente", nombreEl1.toUpperCase()));

            if (nombreEl2 != null && nombreEl2.length() > 0) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("segundoNombreContrayente", nombreEl2.toUpperCase()));
            }

            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("primerApellidoDeLaContrayente", apellidoLa1.toUpperCase()));

            if (apellidoLa2 != null && apellidoLa2.length() > 0) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("segundoApellidoDeLaContrayente", apellidoLa2.toUpperCase()));
            }

            query.append(" AND  ");
            query.append(generarPedazoDeQueryParaVacios("primerNombreDeLaContrayente", nombreLa1.toUpperCase()));

            if (nombreLa2 != null && nombreLa2.length() > 0) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("segundoNombreDeLaContrayente", nombreLa2.toUpperCase()));
            }

            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("codOficinaRCM", codOficinaRCM.toUpperCase()));

            if (!estadosList.isEmpty()) {
                query.append(" AND estadoProceso IN (");
                for (String s : estadosList) {
                    query.append("'").append(s.toUpperCase()).append("'").append(",");
                }
                query.deleteCharAt(query.length() - 1);
                query.append(")");
            }
            System.out.println("Query armado tabla RCM------" + query.toString());
            valores = executeNativeQuery(query.toString(), true, null);
            System.out.println("Datos encontrados RCM-----" + valores.size());
            return valores;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            return null;
        } finally {
            em.close();
        }
    }

    public String generarPedazoDeQueryParaVacios(String nombreColumna, String dato) {
        StringBuilder sb = new StringBuilder();
        if (dato == null || dato.equals("")) {
            sb.append("(").append(nombreColumna).append("='' OR ").append(nombreColumna).append(" IS NULL ").append(")");
        } else {
            sb.append(nombreColumna).append("= '").append(dato).append("'");
        }
        return sb.toString();
    }

//    @Override
//    public List<Rcm> traerRcmsParaSerial(String ) {
//        List <Rcm> valores;
//        String namedQuery = "Rcm.findBySerialTipoYNumeroContrayentes";
//        System.out.println("consulta serial completa------------");
//        String[] parameterNames = {"serial","fechaInscripcion","claseDocContrayente", "numDocContrayente", "claseDocDeLaContrayente", "numDocDeLaContrayente"};
//        System.out.println("Query------"+namedQuery);
//        for (Object parameter : parameterValues) {
//            System.out.println("Valores----"+parameter);
//             }
//        valores =findQuery(namedQuery, parameterNames, parameterValues);
//        System.out.println("Encontrados---"+valores);
//        return findQuery(namedQuery, parameterNames, parameterValues);
//    }
    @Override
    public List<Rcm> buscarPorNAFSContrayente(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaC, String codiOficina) {
        EntityManager em = this.getEntityManager();
        List<Rcm> listtRcm = null;
        listtRcm = new ArrayList<Rcm>();
        StringBuffer Hql = new StringBuffer();
        Boolean ponerAnd = false;
        String condicionString = "";
        Estados estados = new Estados();
        Sexo sexo = new Sexo();
        Oficina oficina = new Oficina();
        try {

            Hql.append(" select r from Rcm r ");

            if (apellido1 != null && apellido1.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.primerApellidoContrayente=:apellido1 ");
                ponerAnd = true;
            }

            if (apellido2 != null && apellido2.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.segundoApellidoContrayente=:apellido2 ");
                ponerAnd = true;
            }

            if (nombre1 != null && nombre1.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.primerNombreContrayente=:nombre1 ");
                ponerAnd = true;
            }

            if (nombre2 != null && nombre2.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.segundoNombreContrayente=:nombre2 ");
                ponerAnd = true;
            }

            if (fechaC != null) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.fechaCelebracionMatrimonio=:fechaC ");
                Hql.append("AND r.fechaCelebracionMatrimonioINV=:fechaCelebracionMatrimonioINV ");
                ponerAnd = true;
            }

//			if (codSexo != null && !codSexo.equals('-')) {
//				condicionString = (ponerAnd) ? " AND " : " WHERE ";
//				Hql.append(condicionString + " r.sexo=:codSexo ");
//				ponerAnd = true;
//			}
            if (codiOficina != null) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.codOficinaRCM=:codOficinaRCM ");
                ponerAnd = true;
            }

            q = em.createQuery(Hql.toString());

            if (apellido1 != null && apellido1.length() > 0) {
                q.setParameter("apellido1", apellido1.toUpperCase());
            }

            if (apellido2 != null && apellido2.length() > 0) {
                q.setParameter("apellido2", apellido2.toUpperCase());
            }
            if (nombre1 != null && nombre1.length() > 0) {
                q.setParameter("nombre1", nombre1.toUpperCase());
            }
            if (nombre2 != null && nombre2.length() > 0) {
                q.setParameter("nombre2", nombre2.toUpperCase());
            }
            if (fechaC != null) {
                q.setParameter("fechaC", fechaC);
                q.setParameter("fechaCelebracionMatrimonioINV", DateOperations.getFechaFormateada(fechaC, DateOperations.DATE_FORMAT_DD_MM_YYYY));
            }
//			if (codSexo != null && !codSexo.equals('-')) {
//				sexo.setCodSexo(codSexo);
//				q.setParameter("codSexo", sexo);
//			}

            if (codiOficina != null) {
                oficina.setCodOficina(codiOficina);
                q.setParameter("codOficinaRCM", oficina);
            }

            listtRcm = q.getResultList();

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }

        return listtRcm;
    }

    @Override
    public List<Rcm> buscarPorNAFSDeLaContrayente(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaC, String codiOficina) {
        EntityManager em = this.getEntityManager();
        List<Rcm> listtRcm = null;
        listtRcm = new ArrayList<Rcm>();
        StringBuffer Hql = new StringBuffer();
        Boolean ponerAnd = false;
        String condicionString = "";
        Estados estados = new Estados();
        Sexo sexo = new Sexo();
        Oficina oficina = new Oficina();
        try {

            Hql.append(" select r from Rcm r ");

            if (apellido1 != null && apellido1.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.primerApellidoDeLaContrayente=:apellido1 ");
                ponerAnd = true;
            }

            if (apellido2 != null && apellido2.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.segundoApellidoDeLaContrayente=:apellido2 ");
                ponerAnd = true;
            }

            if (nombre1 != null && nombre1.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.primerNombreDeLaContrayente=:nombre1 ");
                ponerAnd = true;
            }

            if (nombre2 != null && nombre2.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.segundoNombreDeLaContrayente=:nombre2 ");
                ponerAnd = true;
            }

            if (fechaC != null) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.fechaCelebracionMatrimonio=:fechaC ");
                Hql.append("OR r.fechaCelebracionMatrimonioINV=:fechaCelebracionMatrimonioINV ");
                ponerAnd = true;
            }

//   			if (codSexo != null && !codSexo.equals('-')) {
//   				condicionString = (ponerAnd) ? " AND " : " WHERE ";
//   				Hql.append(condicionString + " r.sexo=:codSexo ");
//   				ponerAnd = true;
//   			}
            if (codiOficina != null) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.codOficinaRCM=:codOficinaRCM ");
                ponerAnd = true;
            }

            q = em.createQuery(Hql.toString());

            if (apellido1 != null && apellido1.length() > 0) {
                q.setParameter("apellido1", apellido1.toUpperCase());
            }

            if (apellido2 != null && apellido2.length() > 0) {
                q.setParameter("apellido2", apellido2.toUpperCase());
            }
            if (nombre1 != null && nombre1.length() > 0) {
                q.setParameter("nombre1", nombre1.toUpperCase());
            }
            if (nombre2 != null && nombre2.length() > 0) {
                q.setParameter("nombre2", nombre2.toUpperCase());
            }
            if (fechaC != null) {
                q.setParameter("fechaC", fechaC);
                q.setParameter("fechaCelebracionMatrimonioINV", DateOperations.getFechaFormateada(fechaC, DateOperations.DATE_FORMAT_DD_MM_YYYY));
            }
//   			if (codSexo != null && !codSexo.equals('-')) {
//   				sexo.setCodSexo(codSexo);
//   				q.setParameter("codSexo", sexo);
//   			}

            if (codiOficina != null) {
                oficina.setCodOficina(codiOficina);
                q.setParameter("codOficinaRCM", oficina);
            }

            listtRcm = q.getResultList();

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);

        } finally {
            em.close();
        }

        return listtRcm;
    }

    @Override
    public List<Rcm> validarExistenciaDeUnInscritoPorRcmContrayente(String numeroContrayente) {
        List<Rcm> listRcm = null;
        listRcm = new ArrayList<Rcm>();
        StringBuffer Hql = new StringBuffer();
        EntityManager em = this.getEntityManager();
        try {
            Hql.append(" select r from Rcm r where r.numDocContrayente=:numDocContrayente  ");
            q = em.createQuery(Hql.toString());
            q.setParameter("numDocContrayente", numeroContrayente);
            listRcm = q.getResultList();

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }

        return listRcm;
    }

    @Override
    public List<Rcm> validarExistenciaDeUnInscritoPorRcmDeLaContrayente(String numeroDeLaContrayente) {
        List<Rcm> listRcm = null;
        listRcm = new ArrayList<Rcm>();
        StringBuffer Hql = new StringBuffer();
        EntityManager em = this.getEntityManager();
        try {
            Hql.append(" select r from Rcm r where r.numDocDeLaContrayente=:numDocDeLaContrayente  ");

            q = em.createQuery(Hql.toString());
            q.setParameter("numDocDeLaContrayente", numeroDeLaContrayente);
            listRcm = q.getResultList();

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }

        return listRcm;
    }

    @Override
    public List<Rcm> traerRcmsPorTipoYNumeroDocumentoElContrayenteEstadoAutorizado(Object[] parameterValues) {
        EntityManager em = this.getEntityManager();
        try {
            String namedQuery = "Rcm.findByClaseDocAndNumDocContrayenteRCM";
            String[] parameterNames = {"claseDocContrayente", "numDocContrayente"};
            List<Rcm> found = findQuery(namedQuery, parameterNames, parameterValues);
            return found;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            return null;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Rcm> traerRcmsPorTipoYNumeroDocumentoLaContrayenteEstadoAutorizado(Object[] parameterValues) {
        EntityManager em = this.getEntityManager();
        try {
            String namedQuery = "Rcm.findByClaseDocAndNumDocLaContrayenteRCM";
            String[] parameterNames = {"claseDocDeLaContrayente", "numDocDeLaContrayente"};
            List<Rcm> found = findQuery(namedQuery, parameterNames, parameterValues);
            return found;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
            return null;
        } finally {
            em.close();
        }
    }

    @Override
    public Rcm guardarRcm(Rcm rcm) throws Exception {
        boolean creado = create(rcm);
        if (creado) {
            return rcm;
        } else {
            return null;
        }
    }

    @Override
    public List<Rcm> traerPorSerialYFechaInscripcionReemplazo(Object[] parameterValues) {
        String namedQuery = "Rcm.findSerialYFechaDeInscripcion";
        String[] parameterNames = {"serial", "fechaInscripcion", "estados"};
        return findQuery(namedQuery, parameterNames, parameterValues);
    }

    @Override
    public Rcm actualizarRCM(Rcm rcm) {
        try {
            return edit(rcm);
        } catch (Exception ex) {
            Logger.getLogger(RcmDao.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        }
    }

    @Override
    public Rcm consultaPorIdRCM(Integer id) {
        return find(id);

    }

    @Override
    public List<Rcm> validarRegistroExpedidoPorEdcionSerialesRCM(String serial,
            Date fechaCelebracionMatrimonio, String codiOficina) {
        EntityManager em = this.getEntityManager();
        List<Rcm> listRcm = null;
        listRcm = new ArrayList<Rcm>();
        StringBuffer Hql = new StringBuffer();
        Boolean ponerAnd = false;
        Oficina oficina = new Oficina();
        String condicionString = "";

        try {
            Hql.append(" select r from Rcm r ");

            if (serial != null && serial.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.serial=:serial ");
                ponerAnd = true;
            }

            if (fechaCelebracionMatrimonio != null) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.fechaInscripcion=:fechaInscripcion ");
                Hql.append("OR r.fechaInscripcionINV=:fechaInscripcionINV ");
                ponerAnd = true;
            }

            if (codiOficina != null) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.codOficinaRCM=:codOficinaRCM ");
                ponerAnd = true;
            }

            q = em.createQuery(Hql.toString());

            if (serial != null && serial.length() > 0) {
                q.setParameter("serial", serial);
            }

            if (fechaCelebracionMatrimonio != null) {
                q.setParameter("fechaInscripcion", fechaCelebracionMatrimonio);
                q.setParameter("fechaInscripcionINV", DateOperations.getFechaFormateada(fechaCelebracionMatrimonio, DateOperations.DATE_FORMAT_DD_MM_YYYY));
            }

            if (codiOficina != null) {
                oficina.setCodOficina(codiOficina);
                q.setParameter("codOficinaRCM", oficina);
            }

            listRcm = q.getResultList();

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }

        return listRcm;
    }

    @Override
    public List<Rcm> traerRcmsParaSerial(String serial, String fechaInscripcion,
            String claseDocContrayente, String numDocContrayente, String claseDocLaContrayente, String numDocLaContrayente) {
        EntityManager em = this.getEntityManager();
        try {
//           SELECT r FROM Rcm r WHERE  r.serial = :serial AND (r.fechaInscripcion = :fechaInscripcion OR r.fechaInscripcion IS NULL) AND   r.claseDocContrayente = :claseDocContrayente AND r.numDocContrayente = :numDocContrayente AND r.claseDocDeLaContrayente = :claseDocDeLaContrayente AND r.numDocDeLaContrayente = :numDocDeLaContrayente
            StringBuilder query = new StringBuilder();
            List<Rcm> valores = null;

            query.append("SELECT * FROM RCM WHERE serial ='");
            query.append(serial).append("'");
            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("fechaInscripcion", fechaInscripcion));

            if (claseDocContrayente != null && numDocContrayente != null) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("claseDocContrayente", claseDocContrayente));
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("numDocContrayente", numDocContrayente));
            }

            if (claseDocLaContrayente != null && numDocLaContrayente != null) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("claseDocDeLaContrayente", claseDocLaContrayente));
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("numDocDeLaContrayente", numDocLaContrayente));
            }
            query.append(" OR fechaInscripcionINV=");
            query.append(fechaInscripcion + "");
            System.out.println("Query armado tabla RCM------" + query.toString());
            valores = executeNativeQuery(query.toString(), true, null);
            System.out.println("Datos encontrados RCM-----" + valores.size());
            return valores;
        } catch (Exception ex) {
            Logger.getLogger(RcmDao.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        } finally {
            em.close();
        }

    }

    @Override
    public List<Rcm> traerRcmsParaSerialContrayente(String serial, String fechaInscripcion, String claseDocContrayente, String numDocContrayente) {
        EntityManager em = this.getEntityManager();
        try {
//           SELECT r FROM Rcm r WHERE  r.serial = :serial AND (r.fechaInscripcion = :fechaInscripcion OR r.fechaInscripcion IS NULL) AND   r.claseDocContrayente = :claseDocContrayente AND r.numDocContrayente = :numDocContrayente AND r.claseDocDeLaContrayente = :claseDocDeLaContrayente AND r.numDocDeLaContrayente = :numDocDeLaContrayente
            StringBuilder query = new StringBuilder();
            List<Rcm> valores = null;

            query.append("SELECT * FROM RCM WHERE serial ='");
            query.append(serial).append("'");
            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("fechaInscripcion", fechaInscripcion));

            if (claseDocContrayente != null && numDocContrayente != null) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("claseDocContrayente", claseDocContrayente));
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("numDocContrayente", numDocContrayente));
            }
            query.append(" OR fechaInscripcionINV=");
            query.append(fechaInscripcion + "");

            System.out.println("Query armado tabla RCM------" + query.toString());
            valores = executeNativeQuery(query.toString(), true, null);
            System.out.println("Datos encontrados RCM-----" + valores.size());
            return valores;
        } catch (Exception ex) {
            Logger.getLogger(RcmDao.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Rcm> traerRcmsParaSerialaContrayente(String serial, String fechaInscripcion, String claseDocLaContrayente, String numDocLaContrayente) {
        EntityManager em = this.getEntityManager();
        try {
//           SELECT r FROM Rcm r WHERE  r.serial = :serial AND (r.fechaInscripcion = :fechaInscripcion OR r.fechaInscripcion IS NULL) AND   r.claseDocContrayente = :claseDocContrayente AND r.numDocContrayente = :numDocContrayente AND r.claseDocDeLaContrayente = :claseDocDeLaContrayente AND r.numDocDeLaContrayente = :numDocDeLaContrayente
            StringBuilder query = new StringBuilder();
            List<Rcm> valores = null;

            query.append("SELECT * FROM RCM WHERE serial ='");
            query.append(serial).append("'");
            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("fechaInscripcion", fechaInscripcion));

            if (claseDocLaContrayente != null && numDocLaContrayente != null) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("claseDocDeLaContrayente", claseDocLaContrayente));
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("numDocDeLaContrayente", numDocLaContrayente));
            }

            query.append(" OR fechaInscripcionINV=");
            query.append(fechaInscripcion + "");
            System.out.println("Query armado tabla RCM------" + query.toString());
            valores = executeNativeQuery(query.toString(), true, null);
            System.out.println("Datos encontrados RCM-----" + valores.size());
            return valores;
        } catch (Exception ex) {
            Logger.getLogger(RcmDao.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Rcm> traerRcmsParaEdicionSeriales(String serial, String fechaInscripcion, String claseDocContrayente, String numDocContrayente, String claseDocLaContrayente, String numDocLaContrayente, Integer idRcm) {
        EntityManager em = this.getEntityManager();
        try {
//           SELECT r FROM Rcm r WHERE  r.serial = :serial AND (r.fechaInscripcion = :fechaInscripcion OR r.fechaInscripcion IS NULL) AND   r.claseDocContrayente = :claseDocContrayente AND r.numDocContrayente = :numDocContrayente AND r.claseDocDeLaContrayente = :claseDocDeLaContrayente AND r.numDocDeLaContrayente = :numDocDeLaContrayente
            StringBuilder query = new StringBuilder();
            List<Rcm> valores = null;

            query.append("SELECT * FROM RCM WHERE serial ='");
            query.append(serial).append("'");
            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("fechaInscripcion", fechaInscripcion));

            if (claseDocContrayente != null && numDocContrayente != null) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("claseDocContrayente", claseDocContrayente));
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("numDocContrayente", numDocContrayente));
            }

            if (claseDocLaContrayente != null && numDocLaContrayente != null) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("claseDocDeLaContrayente", claseDocLaContrayente));
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("numDocDeLaContrayente", numDocLaContrayente));
            }
            if (idRcm != null) {
                query.append(" AND ");
                query.append("idRCM != '").append(idRcm.toString()).append("'");
            }

            System.out.println("Query armado tabla RCM------" + query.toString());
            valores = executeNativeQuery(query.toString(), true, null);
            System.out.println("Datos encontrados RCM-----" + valores.size());
            return valores;
        } catch (Exception ex) {
            Logger.getLogger(RcmDao.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Rcm> traerRcmsParaSerialContrayenteEdicionSeriales(String serial, String fechaInscripcion, String claseDocContrayente, String numDocContrayente, Integer idRcm) {
        EntityManager em = this.getEntityManager();
        try {
//           SELECT r FROM Rcm r WHERE  r.serial = :serial AND (r.fechaInscripcion = :fechaInscripcion OR r.fechaInscripcion IS NULL) AND   r.claseDocContrayente = :claseDocContrayente AND r.numDocContrayente = :numDocContrayente AND r.claseDocDeLaContrayente = :claseDocDeLaContrayente AND r.numDocDeLaContrayente = :numDocDeLaContrayente
            StringBuilder query = new StringBuilder();
            List<Rcm> valores = null;

            query.append("SELECT * FROM RCM WHERE serial ='");
            query.append(serial).append("'");
            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("fechaInscripcion", fechaInscripcion));

            if (claseDocContrayente != null && numDocContrayente != null) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("claseDocContrayente", claseDocContrayente));
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("numDocContrayente", numDocContrayente));
            }
            if (idRcm != null) {
                query.append(" AND ");
                query.append("idRCM != '").append(idRcm.toString()).append("'");
            }

            System.out.println("Query armado tabla RCM------" + query.toString());
            valores = executeNativeQuery(query.toString(), true, null);
            System.out.println("Datos encontrados RCM-----" + valores.size());
            return valores;
        } catch (Exception ex) {
            Logger.getLogger(RcmDao.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Rcm> traerRcmsParaSerialaContrayenteEdicionSeriales(String serial, String fechaInscripcion, String claseDocLaContrayente, String numDocLaContrayente, Integer idRcm) {
        EntityManager em = this.getEntityManager();
        try {
//           SELECT r FROM Rcm r WHERE  r.serial = :serial AND (r.fechaInscripcion = :fechaInscripcion OR r.fechaInscripcion IS NULL) AND   r.claseDocContrayente = :claseDocContrayente AND r.numDocContrayente = :numDocContrayente AND r.claseDocDeLaContrayente = :claseDocDeLaContrayente AND r.numDocDeLaContrayente = :numDocDeLaContrayente
            StringBuilder query = new StringBuilder();
            List<Rcm> valores = null;

            query.append("SELECT * FROM RCM WHERE serial ='");
            query.append(serial).append("'");
            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("fechaInscripcion", fechaInscripcion));

            if (claseDocLaContrayente != null && numDocLaContrayente != null) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("claseDocDeLaContrayente", claseDocLaContrayente));
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("numDocDeLaContrayente", numDocLaContrayente));
            }
            if (idRcm != null) {
                query.append(" AND ");
                query.append("idRCM != '").append(idRcm.toString()).append("'");
            }

            System.out.println("Query armado tabla RCM------" + query.toString());
            valores = executeNativeQuery(query.toString(), true, null);
            System.out.println("Datos encontrados RCM-----" + valores.size());
            return valores;
        } catch (Exception ex) {
            Logger.getLogger(RcmDao.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        } finally {
            em.close();
        }
    }

    /**
     * Consultar datos disponibles para IRG en inscripcion
     *
     * @param tipoOficina Tipo de oficina
     * @return Lista de datos encontrados
     * 
     * Leonardo Herrera Rojas - 11-25-2018
     */
    public List<String> consultarIrgInscRcm(String tipoOficina) {
        try {
            String consulta;
            Query query;
            EntityManager em = this.getEntityManager();

            consulta = "SELECT CONCAT( "
                    + "IFNULL(LPAD(T1.serial, 10, '0'), ''),'±', "
                    + "IFNULL(DATE_FORMAT(T1.fechaInscripcion, '%Y%m%d'), IFNULL(CONCAT(SUBSTRING(fechaInscripcionINV, 7, 4), SUBSTRING(fechaInscripcionINV, 4, 2), SUBSTRING(fechaInscripcionINV, 1, 2)), '')), '±', "
                    + "IFNULL(T1.codOficinaRCM, ''), '±', "
                    + "IFNULL(T1.paisCelebracion, ''), '±', "
                    + "IF(T1.deptoCelebracion <> 0, IFNULL(T1.deptoCelebracion, ''),  ''),'±', "
                    + "IF(T1.paisCelebracion =  24400, IFNULL(m.mpio, ''), ''),'±', "
                    + "IF(T1.paisCelebracion <> 24400, IFNULL(T1.mpioCelebracion, ''), ''),'±', "
                    + "'','±', "
                    + "'','±', "
                    + "IFNULL(DATE_FORMAT(T1.fechaCelebracionMatrimonio, '%Y%m%d'), IFNULL(CONCAT(SUBSTRING(fechaCelebracionMatrimonioINV, 7, 4), SUBSTRING(fechaCelebracionMatrimonioINV, 4, 2), SUBSTRING(fechaCelebracionMatrimonioINV, 1, 2)), '')),'±', "
                    + "IFNULL(UCASE(REPLACE(T1.primerApellidoContrayente, 'Ð', 'Ñ')), ''),'±', "
                    + "IFNULL(UCASE(REPLACE(T1.segundoApellidoContrayente, 'Ð', 'Ñ')), ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.primerNombreContrayente, 'Ð', 'Ñ')), ''),'±', "
                    + "IFNULL(UCASE(REPLACE(T1.segundoNombreContrayente, 'Ð', 'Ñ')), ''),'±', "
                    + "IFNULL(T1.claseDocContrayente, ''),'±', "
                    + "IFNULL(UCASE(T1.numDocContrayente), ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.primerApellidoDeLaContrayente, 'Ð', 'Ñ')), ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.segundoApellidoDeLaContrayente, 'Ð', 'Ñ')), ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.primerNombreDeLaContrayente, 'Ð', 'Ñ')), ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.segundoNombreDeLaContrayente, 'Ð', 'Ñ')), ''), '±', "
                    + "IFNULL(T1.claseDocDeLaContrayente, ''), '±', "
                    + "IFNULL(UCASE(T1.numDocDeLaContrayente), ''), '±', "
                    + "IFNULL(T1.tipoDeclarante, ''), '±', "
                    + "IFNULL(RIGHT(T1.tipoDeclaranteJuridico, 2), ''), '±', "
                    + "IFNULL(T1.claseDocDeclarante, ''), '±', "
                    + "IFNULL(UCASE(T1.numDocDeclarante), ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.primerApellidoDenunciante, 'Ð', 'Ñ')), ''),'±', "
                    + "IFNULL(UCASE(REPLACE(T1.segundoApellidoDenunciante, 'Ð', 'Ñ')), '') ,'±', "
                    + "IFNULL(UCASE(REPLACE(T1.primerNombreDenunciante, 'Ð', 'Ñ')), ''),'±', "
                    + "IFNULL(UCASE(REPLACE(T1.segundoNombreDenunciante, 'Ð', 'Ñ')), ''), '±', "
                    + "IFNULL(T1.claseMatrimonio, ''), '±', "
                    + "IFNULL(UCASE(T1.funcionarioQueAutoriza), ''), '±', "
                    + "IF(T1.entidadCapitulaciones IS NOT NULL, UCASE(oC.descripcion), IFNULL(UCASE(T1.descripcionEntidadCapitulaciones), '')),'±', "
                    + "IFNULL(T1.numNotaria, ''), '±', "
                    + "IFNULL(UCASE(T1.numEscritura), ''),'±', "
                    + "IFNULL(DATE_FORMAT(T1.fechaOtorgamientoEscritura, '%Y%m%d'), IFNULL(CONCAT(SUBSTRING(fechaOtorgamientoEscrituraINV, 7, 4), SUBSTRING(fechaOtorgamientoEscrituraINV, 4, 2), SUBSTRING(fechaOtorgamientoEscrituraINV, 1, 2)), '')), '±', "
                    + "IFNULL(T1.tipoDocAntecedente, ''), '±', "
                    + "IFNULL(UCASE(T1.numeDocAntecedente), ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.datosHijosLegitimados1, 'Ð', 'Ñ')),  ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.datosHijosLegitimados2, 'Ð', 'Ñ')),  ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.datosHijosLegitimados3, 'Ð', 'Ñ')),  ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.datosHijosLegitimados4, 'Ð', 'Ñ')),  ''),'±', "
                    + "IFNULL(UCASE(REPLACE(T1.datosHijosLegitimados5, 'Ð', 'Ñ')),  ''),'±', "
                    + "IFNULL(UCASE(REPLACE(T1.datosHijosLegitimados6, 'Ð', 'Ñ')),  ''),'±', "
                    + "IFNULL(UCASE(REPLACE(T1.datosHijosLegitimados7, 'Ð', 'Ñ')),  ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.datosHijosLegitimados8, 'Ð', 'Ñ')),  ''),'±', "
                    + "IFNULL(notasIRG, ''),'±', "
                    + "IFNULL(UCASE(REPLACE(T1.hijosAdicionales, 'Ð', 'Ñ')), ''), '±', "
                    + "'','±', "
                    + "'','±', "
                    + "'', '±', "
                    + "IFNULL((SELECT GROUP_CONCAT(DISTINCT codObservacion SEPARATOR '|')  FROM SIRCANI.observacionesRCM AS o WHERE T1.idRCM = o.idRCM), ''),'±', "
                    + "'','±', "
                    + "'', '±', "
                    + "'','±', "
                    + "'','±', "
                    + "'','±', "
                    + "'','±', "
                    + "IFNULL(DATE_FORMAT(fechaNacElContrayente, '%Y%m%d'), IFNULL(CONCAT(SUBSTRING(fechaNacElContrayenteINV, 7, 4), SUBSTRING(fechaNacElContrayenteINV, 4, 2), SUBSTRING(fechaNacElContrayenteINV, 1, 2)), '')),'±', "
                    + "IFNULL(DATE_FORMAT(fechaNacLaContrayente, '%Y%m%d'), IFNULL(CONCAT(SUBSTRING(fechaNacLaContrayenteINV, 7, 4), SUBSTRING(fechaNacLaContrayenteINV, 4, 2), SUBSTRING(fechaNacLaContrayenteINV, 1, 2)), '')),'±', "
                    + "'', '±', "
                    + "'', '±', "
                    + "'') AS dato "
                    + "FROM SIRCANI.RCM AS T1 "
                    + "LEFT JOIN SIRCANI.oficina AS T2 ON T1.codOficinaRCM = T2.codOficina  "
                    + "LEFT JOIN oficina AS oC ON T1.entidadCapitulaciones = oC.codOficina  "
                    + "LEFT JOIN SIRCANI.mpio m ON m.codMpio = T1.mpioCelebracion "
                    + "WHERE  T1.tipoEventoRCX IN (:tipoEvento) AND T1.estadoProceso IN (:estadoProceso) AND T2.tipoOficina = :tpoOficina";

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
     * @param tipoOficina Tipo de oficina
     * @return Lista de datos encontrados
     * 
     * Leonardo Herrera Rojas - 11-25-2018
     */
    public void actualizarIrgInscRcm(String tipoOficina) {
        try {
            String consulta;
            Query query;
            EntityManager em = this.getEntityManager();
            em.getTransaction().begin();
            
            consulta = "UPDATE SIRCANI.RCM AS T1 "
                    + "LEFT JOIN SIRCANI.oficina AS T2 ON T1.codOficinaRCM = T2.codOficina  "
                    + "LEFT JOIN oficina AS oC ON T1.entidadCapitulaciones = oC.codOficina  "
                    + "LEFT JOIN SIRCANI.mpio m ON m.codMpio = T1.mpioCelebracion "
                    + "SET T1.estadoProceso = 'II', T1.fechaActualizacion=NOW() "
                    + "WHERE  T1.tipoEventoRCX IN (:tipoEvento) AND T1.estadoProceso IN (:estadoProceso) AND T2.tipoOficina = :tpoOficina";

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
    public List<String> consultarIrgRempRcm(String tipoOficina) {
        try {
            String consulta;
            Query query;
            EntityManager em = this.getEntityManager();

            consulta = "SELECT CONCAT( "
                    + "IFNULL(LPAD(T1.serial, 10, '0'), ''), '±', "
                    + "IFNULL(DATE_FORMAT(T1.fechaInscripcion, '%Y%m%d'), IFNULL(CONCAT(SUBSTRING(fechaInscripcionINV, 7, 4), SUBSTRING(fechaInscripcionINV, 4, 2), SUBSTRING(fechaInscripcionINV, 1, 2)), '')), '±', "
                    + "IFNULL(T1.codOficinaRCM, ''), '±', "
                    + "IFNULL(T1.paisCelebracion, ''), '±', "
                    + "IF(T1.deptoCelebracion <> 0, IFNULL(T1.deptoCelebracion, ''),  ''), '±', "
                    + "IF(T1.paisCelebracion =  24400, IFNULL(m.mpio, ''), ''), '±', "
                    + "IF(T1.paisCelebracion <> 24400, IFNULL(T1.mpioCelebracion, ''), ''), '±', "
                    + "'', '±', "
                    + "'',  '±', "
                    + "IFNULL(DATE_FORMAT(T1.fechaCelebracionMatrimonio, '%Y%m%d'), IFNULL(CONCAT(SUBSTRING(fechaCelebracionMatrimonioINV, 7, 4), SUBSTRING(fechaCelebracionMatrimonioINV, 4, 2), SUBSTRING(fechaCelebracionMatrimonioINV, 1, 2)), '')), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.primerApellidoContrayente, 'Ð', 'Ñ')), ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.segundoApellidoContrayente, 'Ð', 'Ñ')), ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.primerNombreContrayente, 'Ð', 'Ñ')), ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.segundoNombreContrayente, 'Ð', 'Ñ')), ''), '±', "
                    + "IFNULL(T1.claseDocContrayente, ''), '±', "
                    + "IFNULL(UCASE(T1.numDocContrayente), ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.primerApellidoDeLaContrayente, 'Ð', 'Ñ')), ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.segundoApellidoDeLaContrayente, 'Ð', 'Ñ')), ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.primerNombreDeLaContrayente, 'Ð', 'Ñ')), ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.segundoNombreDeLaContrayente, 'Ð', 'Ñ')), ''), '±', "
                    + "IFNULL(T1.claseDocDeLaContrayente, ''), '±', "
                    + "IFNULL(UCASE(T1.numDocDeLaContrayente), ''), '±', "
                    + "IFNULL(T1.tipoDeclarante, ''), '±', "
                    + "IFNULL(RIGHT(T1.tipoDeclaranteJuridico, 2), ''), '±', "
                    + "IFNULL(T1.claseDocDeclarante, ''), '±', "
                    + "IFNULL(UCASE(T1.numDocDeclarante), ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.primerApellidoDenunciante, 'Ð', 'Ñ')), ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.segundoApellidoDenunciante, 'Ð', 'Ñ')), ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.primerNombreDenunciante, 'Ð', 'Ñ')), ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.segundoNombreDenunciante, 'Ð', 'Ñ')), ''), '±', "
                    + "IFNULL(T1.claseMatrimonio, ''), '±', "
                    + "IFNULL(UCASE(T1.funcionarioQueAutoriza), ''), '±', "
                    + "IF(T1.entidadCapitulaciones IS NOT NULL, UCASE(oC.descripcion), IFNULL(UCASE(T1.descripcionEntidadCapitulaciones), '')), '±', "
                    + "IFNULL(T1.numNotaria, ''), '±', "
                    + "IFNULL(UCASE(T1.numEscritura), ''), '±', "
                    + "IFNULL(DATE_FORMAT(T1.fechaOtorgamientoEscritura, '%Y%m%d'), IFNULL(CONCAT(SUBSTRING(fechaOtorgamientoEscrituraINV, 7, 4), SUBSTRING(fechaOtorgamientoEscrituraINV, 4, 2), SUBSTRING(fechaOtorgamientoEscrituraINV, 1, 2)), '')), '±', "
                    + "IFNULL(T1.tipoDocAntecedente, ''), '±', "
                    + "IFNULL(UCASE(T1.numeDocAntecedente), ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.datosHijosLegitimados1, 'Ð', 'Ñ')),  ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.datosHijosLegitimados2, 'Ð', 'Ñ')),  ''),'±', "
                    + "IFNULL(UCASE(REPLACE(T1.datosHijosLegitimados3, 'Ð', 'Ñ')),  ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.datosHijosLegitimados4, 'Ð', 'Ñ')),  ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.datosHijosLegitimados5, 'Ð', 'Ñ')),  ''),'±',  "
                    + "IFNULL(UCASE(REPLACE(T1.datosHijosLegitimados6, 'Ð', 'Ñ')),  ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.datosHijosLegitimados7, 'Ð', 'Ñ')),  ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.datosHijosLegitimados8, 'Ð', 'Ñ')),  ''), '±', "
                    + "IFNULL(notasIRG, ''), '±', "
                    + "IFNULL(UCASE(REPLACE(T1.hijosAdicionales, 'Ð', 'Ñ')), ''), '±',  "
                    + "LPAD(SUBSTRING(notas, (INSTR(notas, '=74=Serial') + 11), INSTR(notas, ';Fecha de Inscripci') - (INSTR(notas, '=74=Serial') + 11)), 10, '0'), '±', "
                    + "IFNULL(DATE_FORMAT(STR_TO_DATE(SUBSTRING(notas, INSTR(notas, ';Fecha de Inscripci') + 22, 10), '%d%m%Y'), '%Y%m%d'), CONCAT(SUBSTRING(SUBSTRING(notas, INSTR(notas, ';Fecha de Inscripci') + 22, 10), 5,4), SUBSTRING(SUBSTRING(notas, INSTR(notas, ';Fecha de Inscripci') + 22, 10), 3,2),SUBSTRING(SUBSTRING(notas, INSTR(notas, ';Fecha de Inscripci') + 22, 10), 1,2))), '±', "
                    + "'',  '±', "
                    + "IFNULL((SELECT GROUP_CONCAT(DISTINCT codObservacion SEPARATOR '|')  FROM SIRCANI.observacionesRCM AS o WHERE T1.idRCM = o.idRCM), ''), '±', "
                    + "'', '±', "
                    + "'', '±', "
                    + "'', '±', "
                    + "'', '±', "
                    + "'', '±', "
                    + "'', '±', "
                    + "IFNULL(DATE_FORMAT(fechaNacElContrayente, '%Y%m%d'), IFNULL(CONCAT(SUBSTRING(fechaNacElContrayenteINV, 7, 4), SUBSTRING(fechaNacElContrayenteINV, 4, 2), SUBSTRING(fechaNacElContrayenteINV, 1, 2)), '')), '±', "
                    + "IFNULL(DATE_FORMAT(fechaNacLaContrayente, '%Y%m%d'), IFNULL(CONCAT(SUBSTRING(fechaNacLaContrayenteINV, 7, 4), SUBSTRING(fechaNacLaContrayenteINV, 4, 2), SUBSTRING(fechaNacLaContrayenteINV, 1, 2)), '')), '±', "
                    + "'', '±', "
                    + "'', '±', "
                    + "'' '±') AS dato "
                    + "FROM SIRCANI.RCM AS T1 "
                    + "LEFT JOIN SIRCANI.oficina AS T2 ON T1.codOficinaRCM = T2.codOficina  "
                    + "LEFT JOIN oficina AS oC ON T1.entidadCapitulaciones = oC.codOficina  "
                    + "LEFT JOIN SIRCANI.mpio m ON m.codMpio = T1.mpioCelebracion "
                    + "WHERE T1.tipoEventoRCX IN (:tipoEvento)  AND T1.estadoProceso IN (:estadoProceso) AND T2.tipoOficina = :tpoOficina";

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
     * @param tipoOficina Tipo de oficina
     * @return Lista de datos encontrados
     * 
     * Leonardo Herrera Rojas - 11-25-2018
     */
    public void actualizarIrgRempRcm(String tipoOficina) {
        try {
            String consulta;
            Query query;
            EntityManager em = this.getEntityManager();
            em.getTransaction().begin();
            
            consulta = "UPDATE SIRCANI.RCM AS T1 "
                    + "LEFT JOIN SIRCANI.oficina AS T2 ON T1.codOficinaRCM = T2.codOficina  "
                    + "LEFT JOIN oficina AS oC ON T1.entidadCapitulaciones = oC.codOficina  "
                    + "LEFT JOIN SIRCANI.mpio m ON m.codMpio = T1.mpioCelebracion "
                    + "SET T1.estadoProceso = 'II', T1.fechaActualizacion=NOW() "
                    + "WHERE T1.tipoEventoRCX IN (:tipoEvento)  AND T1.estadoProceso IN (:estadoProceso) AND T2.tipoOficina = :tpoOficina";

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
    public void actualizarEstadosFecha(List<Integer> listaRCM, String estado) {
        EntityManager em = this.getEntityManager();
        em.getTransaction().begin();
        
        String consulta = "UPDATE SIRCANI.RCM "
                + "SET estadoProceso = :estado, fechaActualizacion = NOW() "
                + "WHERE idRCM IN (:idRCM)";
        
        Query query = em.createNativeQuery(consulta);
        query.setParameter("estado", estado);
        query.setParameter("idRCM", listaRCM);
        
        query.executeUpdate();
        em.getTransaction().commit();
    }

    /**
     * HU-39 buscarPorNAFSRCD_GestionEstados DEF: Método de búsqueda NAFT mas
     * Identificación para Gestión de estados.
     *
     * @param numDocContrayente
     * @param primerApellidoContrayente
     * @param segundoApellidoContrayente
     * @param primerNombreContrayente
     * @param segundoNombreContrayente
     * @param fechaCelebracion
     * @return.
     */
    @Override
    public List<Rcm> buscarPorNAFSRCM_GestionEstados(String numDocContrayente, String primerApellidoContrayente, String segundoApellidoContrayente,
            String primerNombreContrayente, String segundoNombreContrayente, Date fechaCelebracion) {
        EntityManager em = this.getEntityManager();
        List<Rcm> listRcm = null;
        listRcm = new ArrayList<Rcm>();
        StringBuffer Hql = new StringBuffer();
        try {

            Hql.append(" select m from Rcm m "
                    + " WHERE ( m.primerApellidoContrayente=:primerApellidoContrayente OR m.primerApellidoDeLaContrayente=:primerApellidoDeLaContrayente) "
                    + " AND ( m.primerNombreContrayente=:primerNombreContrayente OR m.primerNombreDeLaContrayente=:primerNombreDeLaContrayente)  "
                    + " AND ( m.fechaCelebracionMatrimonio=:fechaCelebracionMatrimonio OR m.fechaInscripcion=:fechaInscripcion )");

            if (numDocContrayente != null && numDocContrayente.length() > 0) {
                Hql.append(" AND ( m.numDocContrayente =:numDocContrayente OR m.numDocDeLaContrayente =:numDocDeLaContrayente) ");
            }

            if (segundoApellidoContrayente.toUpperCase() != null && segundoApellidoContrayente.length() > 0) {
                Hql.append(" AND (m.segundoApellidoContrayente=:segundoApellidoContrayente OR m.segundoApellidoDeLaContrayente=:segundoApellidoContrayente2) ");
            }

            if (segundoNombreContrayente != null && segundoNombreContrayente.length() > 0) {
                Hql.append(" AND (m.segundoNombreContrayente=:segundoNombreContrayente OR m.segundoNombreDeLaContrayente=:segundoNombreContrayente2 )");
            }

            q = em.createQuery(Hql.toString());

            q.setParameter("primerApellidoContrayente", primerApellidoContrayente);
            q.setParameter("primerApellidoDeLaContrayente", primerApellidoContrayente);
            q.setParameter("primerNombreContrayente", primerNombreContrayente);
            q.setParameter("primerNombreDeLaContrayente", primerNombreContrayente);
            q.setParameter("fechaCelebracionMatrimonio", DateOperations.getFechaFormateada(DateOperations.DATE_FORMAT_DD_MM_YYYY, fechaCelebracion));
            q.setParameter("fechaInscripcion", DateOperations.getFechaFormateada(DateOperations.DATE_FORMAT_DD_MM_YYYY, fechaCelebracion));

            if (numDocContrayente != null && numDocContrayente.length() > 0) {
                q.setParameter("numDocContrayente", numDocContrayente);
                q.setParameter("numDocDeLaContrayente", numDocContrayente);
            }
            
            if (segundoApellidoContrayente != null && segundoApellidoContrayente.length() > 0) {
                q.setParameter("segundoApellidoContrayente", segundoApellidoContrayente);
                q.setParameter("segundoApellidoContrayente2", segundoApellidoContrayente);
            }
            if (segundoNombreContrayente != null && segundoNombreContrayente.length() > 0) {
                q.setParameter("segundoNombreContrayente", segundoNombreContrayente);
                q.setParameter("segundoNombreContrayente2", segundoNombreContrayente);
            }
            listRcm = q.getResultList();

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e.toString());
        } finally {
            em.close();
        }
        return listRcm;
    }

    /**
     * HU-39 DEF: Método para cambiar el estado del RC cambiarEstado
     *
     * @param idRCM
     * @param nuevoEstado
     * @param loginUser
     */
    @Override
    public void cambiarEstado(int idRCM, String nuevoEstado, String loginUser) {
        String sqlUpdate;
        Query query;
        EntityManager em = this.getEntityManager();
        try {
            em.getTransaction().begin();
            sqlUpdate = "UPDATE SIRCANI.RCM AS rcm SET rcm.estadoProceso = :nuevoEstado, rcm.fechaActualizacion = NOW() , rcm.usuarioActualizacion = :usuarioActualizacion"
                    + " WHERE rcm.idRCM = :idRCM";
            query = em.createNativeQuery(sqlUpdate);
            query.setParameter("nuevoEstado", nuevoEstado);
            query.setParameter("usuarioActualizacion", loginUser);
            query.setParameter("idRCM", idRCM);
            query.executeUpdate();
            em.getTransaction().commit();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "CambiarEstadoRCM", e);
        } finally {
            em.close();
        }
    }

}
