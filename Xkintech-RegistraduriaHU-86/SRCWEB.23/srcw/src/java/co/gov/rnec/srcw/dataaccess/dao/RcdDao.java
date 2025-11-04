package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.config.PropertyGetter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.GrupoSang;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.utilities.DateOperations;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Dao que controla las operaciones con la base de datos de la tabla RCD
 *
 * @author Mauricio Tascon
 */
public class RcdDao extends JpaGenericController<Rcd> implements IRcdDao {

    /**
     * Logger
     */
    private static final Logger LOG = Logger.getLogger(RcdDao.class.getName());
    /**
     * serialVersionUID
     */
    private static final long serialVersionUID = 1L;
    /**
     * Objeto RCN
     */
    private Rcn temp = null;
    /**
     * Objeto query
     */
    Query q;

    /**
     * Constructor
     */
    public RcdDao() {
        super(Rcd.class);
    }

    /**
     * Busca por NAFS en la tabla rcd
     *
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaN
     * @param codSexo
     * @param codiOficina
     * @return
     */
    @Override
    public List<Rcd> buscarPorNAFS(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaN, String codSexo, String codiOficina) {
        EntityManager em = this.getEntityManager();
        List<Rcd> listtRcd;
        listtRcd = new ArrayList<Rcd>();
        StringBuilder Hql = new StringBuilder();
        Boolean ponerAnd = false;
        String condicionString = "";
        Estados estados = new Estados();
        Sexo sexo = new Sexo();
        Oficina oficina = new Oficina();
        try {

            Hql.append("SELECT r FROM Rcd r ");

            if (apellido1 != null && apellido1.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.apellido1Fallecido=:apellido1 ");
                ponerAnd = true;
            }

            if (apellido2 != null && apellido2.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.apellido2Fallecido=:apellido2 ");
                ponerAnd = true;
            }

            if (nombre1 != null && nombre1.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.nombre1Fallecido=:nombre1 ");
                ponerAnd = true;
            }

            if (nombre2 != null && nombre2.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.nombre2Fallecido=:nombre2 ");
                ponerAnd = true;
            }

            if (fechaN != null) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " (r.fechaDefuncion=:fechaN ");
                Hql.append("OR r.fechaDefuncionINV=:fechaDefuncionINV)");
                ponerAnd = true;
            }

            if (codSexo != null && !codSexo.equals('-')) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.sexo=:codSexo ");
                ponerAnd = true;
            }

            if (codiOficina != null) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.codOficinaRCD=:codOficinaRCD ");
                ponerAnd = true;
            }

            q = em.createQuery(Hql.toString(), Rcd.class);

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
            if (fechaN != null) {
                q.setParameter("fechaN", fechaN);
                q.setParameter("fechaDefuncionINV", DateOperations.getFechaFormateada(fechaN, DateOperations.DATE_FORMAT_DD_MM_YYYY));
            }
            if (codSexo != null && !codSexo.equals('-')) {
                sexo.setCodSexo(codSexo);
                q.setParameter("codSexo", sexo);
            }

            if (codiOficina != null) {
                oficina.setCodOficina(codiOficina);
                q.setParameter("codOficinaRCD", oficina);
            }

            listtRcd = q.getResultList();

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return listtRcd;
    }

    @Override
    public Set<GrupoSang> obtenerGrupoSanguineo() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public Set<GrupoSang> obtenerFactorRH() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public List<Particula> obtenerParticula() {
        // TODO Auto-generated method stub
        return null;
    }

    /**
     * Valida por nuip la existencia de un fallecido
     *
     * @param nuip
     * @return
     */
    @Override
    public List<Rcd> validarExistenciaDeUnFallecido(String nuip) {
        EntityManager em = this.getEntityManager();
        List<Rcd> listRcd = null;
        listRcd = new ArrayList<Rcd>();
        StringBuilder Hql = new StringBuilder();
        Estados estados = new Estados();
        try {
            Hql.append(" select r from Rcd r where r.numDocIdentidadFallecido=:numDocIdentidadFallecido");
            q = em.createQuery(Hql.toString());
            q.setParameter("numDocIdentidadFallecido", nuip);
            listRcd = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return listRcd;
    }

    /**
     * Busca en la tabla RCD registro por serial fecha inscripción y estado
     *
     * @param serial
     * @param fechaInscripcion
     * @param estado
     * @return
     */
    @Override
    public List<Rcd> validarRegistroExpedido(String serial,
            Date fechaInscripcion, String estado) {
        EntityManager em = this.getEntityManager();
        List<Rcd> listRcd = null;
        listRcd = new ArrayList<Rcd>();
        StringBuffer Hql = new StringBuffer();
        Estados estados = new Estados();
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");

        try {
            Hql.append(" select r from Rcd r where r.serial=:serial and r.fechaInscripcion=:fechaInscripcion  and ");
            Hql.append(" r.estadoProceso=:estado OR r.fechaInscripcionINV=:fechaInscripcionINV");
            q = em.createQuery(Hql.toString());
            estados.setCodEstados(estado);
            q.setParameter("serial", serial);
            q.setParameter("fechaInscripcion", fechaInscripcion);
            q.setParameter("estado", estados);
            q.setParameter("fechaInscripcionINV", DateOperations.getFechaFormateada(fechaInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY));
            listRcd = q.getResultList();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }

        return listRcd;
    }

    /**
     * valida registros expedidos por edcion seriales RCD
     *
     * @param serial
     * @param fechaDefuncion
     * @param codiOficina
     * @return
     */
    @Override
    public List<Rcd> validarRegistroExpedidoPorEdcionSerialesRCD(String serial,
            Date fechaDefuncion, String codiOficina) {
        EntityManager em = this.getEntityManager();
        List<Rcd> listRcd = null;
        listRcd = new ArrayList<Rcd>();
        StringBuffer Hql = new StringBuffer();
        Boolean ponerAnd = false;
        Oficina oficina = new Oficina();
        String condicionString = "";

        try {
            Hql.append(" select r from Rcd r ");

            if (serial != null && serial.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.serial=:serial ");
                ponerAnd = true;
            }

            if (fechaDefuncion != null) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.fechaDefuncion=:fechaDefuncion ");
                Hql.append("OR r.fechaInscripcionINV=:fechaInscripcionINV ");
                ponerAnd = true;
            }

            if (codiOficina != null) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.codOficinaRCD=:codOficinaRCD ");
                ponerAnd = true;
            }

            q = em.createQuery(Hql.toString());

            if (serial != null && serial.length() > 0) {
                q.setParameter("serial", serial);
            }

            if (fechaDefuncion != null) {
                q.setParameter("fechaDefuncion", fechaDefuncion);
                q.setParameter("fechaInscripcionINV", DateOperations.getFechaFormateada(fechaDefuncion, DateOperations.DATE_FORMAT_DD_MM_YYYY));
            }

            if (codiOficina != null) {
                oficina.setCodOficina(codiOficina);
                q.setParameter("codOficinaRCD", oficina);
            }

            listRcd = q.getResultList();

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }
        return listRcd;
    }

    /**
     * Consultar datos disponibles para IRG en inscripcion
     *
     * @param tipoOficina Tipo de oficina
     * @return Lista de datos encontrados
     *
     * Leonardo Herrera Rojas - 11-25-2018
     */
    public List<String> consultarIrgInscRcd(String tipoOficina) {
        try {
            String consulta;
            Query query;
            EntityManager em = this.getEntityManager();

            consulta = "SELECT CONCAT( "
                    + "IFNULL(LPAD(SERIAL, 10, '0'), ''),'±',"
                    + "IFNULL(DATE_FORMAT(fechaInscripcion, '%Y%m%d'), IFNULL(CONCAT(SUBSTRING(fechaInscripcionINV, 7, 4), SUBSTRING(fechaInscripcionINV, 4, 2), SUBSTRING(fechaInscripcionINV, 1, 2)), '')), '±',"
                    + "IFNULL(codOficinaRCD, ''),'±',"
                    + "IFNULL(claseDocIdentidadFallecido, ''),'±',"
                    + "IFNULL(UCASE(numDocIdentidadFallecido), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(apellido1Fallecido, 'Ð', 'Ñ')), ''),'±',"
                    + "CONCAT(IF(particulaFallecido IS NOT NULL AND particulaFallecido > 0, CONCAT(TRIM(paF.PARDescr), ' '), ''), IFNULL(UCASE(REPLACE(apellido2Fallecido, 'Ð', 'Ñ')), '')), '±',"
                    + "IFNULL(UCASE(REPLACE(nombre1Fallecido, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(nombre2Fallecido, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(sexo, ''),'±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "IFNULL(paisDefuncion, ''),'±',"
                    + "IF(deptoDefuncion <> 0, IFNULL(deptoDefuncion, ''),  ''),'±',"
                    + "IF(paisDefuncion = 24400, IFNULL(m.mpio, ''), ''),'±',"
                    + "IFNULL(c.codCorreg, ''),'±',"
                    + "IF(paisDefuncion <> 24400, IFNULL(mpioDefuncion, ''), ''),'±',"
                    + "'', '±',"
                    + "IFNULL(DATE_FORMAT(fechaDefuncion, '%Y%m%d'), IFNULL(CONCAT(SUBSTRING(fechaDefuncionINV, 7, 4), SUBSTRING(fechaDefuncionINV, 4, 2), SUBSTRING(fechaDefuncionINV, 1, 2)), '')),'±',"
                    + "IFNULL(DATE_FORMAT(horaDefuncion, '%H:%i'), ''), '±',"
                    + "IFNULL(DATE_FORMAT(fechaSentencia, '%Y%m%d'), IFNULL(CONCAT(SUBSTRING(fechaSentenciaINV, 7, 4), SUBSTRING(fechaSentenciaINV, 4, 2), SUBSTRING(fechaSentenciaINV, 1, 2)), '')),'±',"
                    + "IFNULL(UCASE(cargoFuncionario), ''),'±',"
                    + "IFNULL(UCASE(nombresFuncionario), ''),'±',"
                    + "IFNULL(tipoDeclarante, ''),'±',"
                    + "IFNULL(RIGHT(tipoDeclaranteJuridico, 2), ''), '±',"
                    + "IFNULL(claseDocIdentidadDenunciante, ''), '±',"
                    + "IFNULL(UCASE(numDocIdentidadDenunciante), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(apellido1Denunciante, 'Ð', 'Ñ')), ''),'±',"
                    + "CONCAT(IF(particulaDenunciante IS NOT NULL AND particulaDenunciante > 0, CONCAT(TRIM(paD.PARDescr), ' '), ''), IFNULL(UCASE(REPLACE(apellido2Denunciante, 'Ð', 'Ñ')), '')), '±',"
                    + "IFNULL(UCASE(REPLACE(nombre1Denunciante, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(nombre2Denunciante, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(UCASE(numDocIdentidadTestigo1), ''), '±',"
                    + "IFNULL(REPLACE(claseDocIdentidadTestigo1, 'ST', ''), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(apellido1Testigo1, 'Ð', 'Ñ')), ''),'±',"
                    + "CONCAT(IF(particulaTestigo1 IS NOT NULL AND particulaTestigo1 > 0, CONCAT(TRIM(paT1.PARDescr), ' '), ''), IFNULL(UCASE(REPLACE(apellido2Testigo1, 'Ð', 'Ñ')), '')), '±', "
                    + "IFNULL(UCASE(REPLACE(nombre1Testigo1, 'Ð', 'Ñ')), ''), '±',"
                    + "IFNULL(UCASE(REPLACE(nombre2Testigo1, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(UCASE(numDocIdentidadTestigo2), ''), '±',"
                    + "IFNULL(REPLACE(claseDocIdentidadTestigo2, 'ST', ''), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(apellido1Testigo2, 'Ð', 'Ñ')), ''),'±',"
                    + "CONCAT(IF(particulaTestigo2 IS NOT NULL AND particulaTestigo2 > 0, CONCAT(TRIM(paT2.PARDescr), ' '), ''), IFNULL(UCASE(REPLACE(apellido2Testigo2, 'Ð', 'Ñ')), '')), '±', "
                    + "IFNULL(UCASE(REPLACE(nombre1Testigo2, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(nombre2Testigo2, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(UCASE(nombresFuncionarioAutoriza), ''),'±',"
                    + "IFNULL(docAntecedente, ''),'±',"
                    + "IFNULL(UCASE(numCertificadoDefuncion), ''), '±',"
                    + "'', '±',"
                    + "IFNULL(notasIRG, ''),'±',"
                    + "'','±',"
                    + "'','±',"
                    + "'', '±',"
                    + "IFNULL((SELECT GROUP_CONCAT(DISTINCT codObservacion SEPARATOR '|')  FROM SIRCANI.observacionesRCD AS o WHERE T1.idRCD = o.idRCD), ''),'±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'' ) AS dato "
                    + "FROM SIRCANI.RCD AS T1 "
                    + "LEFT JOIN SIRCANI.particula AS paF ON T1.particulaFallecido = paF.PARId "
                    + "LEFT JOIN SIRCANI.particula AS paD ON T1.particulaDenunciante = paD.PARId "
                    + "LEFT JOIN SIRCANI.particula AS paT1 ON T1.particulaTestigo1 = paT1.PARId "
                    + "LEFT JOIN SIRCANI.particula AS paT2 ON T1.particulaTestigo2 = paT2.PARId "
                    + "LEFT JOIN SIRCANI.oficina AS T2 ON T1.codOficinaRCD = T2.codOficina  "
                    + "LEFT JOIN SIRCANI.mpio m ON m.codMpio = T1.mpioDefuncion "
                    + "LEFT JOIN SIRCANI.correg AS c ON c.idCorreg = T1.corregDefuncion  "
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
     * @param tipoOficina Tipo de oficina
     * @return Lista de datos encontrados
     *
     * Leonardo Herrera Rojas - 11-25-2018
     */
    public void actualizarIrgInscRcd(String tipoOficina) {
        try {
            String consulta;
            Query query;
            EntityManager em = this.getEntityManager();
            em.getTransaction().begin();
            
            consulta = "UPDATE SIRCANI.RCD AS T1 "
                    + "LEFT JOIN SIRCANI.oficina AS T2 ON T1.codOficinaRCD = T2.codOficina  "
                    + "LEFT JOIN SIRCANI.mpio m ON m.codMpio = T1.mpioDefuncion "
                    + "LEFT JOIN SIRCANI.correg AS c ON c.idCorreg = T1.corregDefuncion  "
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
    public List<String> consultarIrgRempRcd(String tipoOficina) {
        try {
            String consulta;
            Query query;
            EntityManager em = this.getEntityManager();

            consulta = "SELECT CONCAT("
                    + "IFNULL(LPAD(SERIAL, 10, '0'), ''),'±',"
                    + "IFNULL(DATE_FORMAT(fechaInscripcion, '%Y%m%d'), IFNULL(CONCAT(SUBSTRING(fechaInscripcionINV, 7, 4), SUBSTRING(fechaInscripcionINV, 4, 2), SUBSTRING(fechaInscripcionINV, 1, 2)), '')), '±',"
                    + "IFNULL(codOficinaRCD, ''),'±',"
                    + "IFNULL(claseDocIdentidadFallecido, ''),'±',"
                    + "IFNULL(UCASE(numDocIdentidadFallecido), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(apellido1Fallecido, 'Ð', 'Ñ')), ''),'±',"
                    + "CONCAT(IF(particulaFallecido IS NOT NULL AND particulaFallecido > 0, CONCAT(TRIM(paF.PARDescr), ' '), ''), IFNULL(UCASE(REPLACE(apellido2Fallecido, 'Ð', 'Ñ')), '')), '±',"
                    + "IFNULL(UCASE(REPLACE(nombre1Fallecido, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(nombre2Fallecido, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(sexo, ''),'±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "IFNULL(paisDefuncion, ''),'±',"
                    + "IF(deptoDefuncion <> 0, IFNULL(deptoDefuncion, ''),  ''),'±',"
                    + "IF(paisDefuncion = 24400, IFNULL(m.mpio, ''), ''),'±',"
                    + "IFNULL(c.codCorreg, ''),'±',"
                    + "IF(paisDefuncion <> 24400, IFNULL(mpioDefuncion, ''), ''),'±',"
                    + "'', '±',"
                    + "IFNULL(DATE_FORMAT(fechaDefuncion, '%Y%m%d'), IFNULL(CONCAT(SUBSTRING(fechaDefuncionINV, 7, 4), SUBSTRING(fechaDefuncionINV, 4, 2), SUBSTRING(fechaDefuncionINV, 1, 2)), '')),'±',"
                    + "IFNULL(DATE_FORMAT(horaDefuncion, '%H:%i'), ''), '±',"
                    + "IFNULL(DATE_FORMAT(fechaSentencia, '%Y%m%d'), IFNULL(CONCAT(SUBSTRING(fechaSentenciaINV, 7, 4), SUBSTRING(fechaSentenciaINV, 4, 2), SUBSTRING(fechaSentenciaINV, 1, 2)), '')),'±',"
                    + "IFNULL(UCASE(cargoFuncionario), ''),'±',"
                    + "IFNULL(UCASE(nombresFuncionario), ''),'±',"
                    + "IFNULL(tipoDeclarante, ''),'±',"
                    + "IFNULL(RIGHT(tipoDeclaranteJuridico, 2), ''), '±',"
                    + "IFNULL(claseDocIdentidadDenunciante, ''), '±',"
                    + "IFNULL(UCASE(numDocIdentidadDenunciante), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(apellido1Denunciante, 'Ð', 'Ñ')), ''),'±',"
                    + "CONCAT(IF(particulaDenunciante IS NOT NULL AND particulaDenunciante > 0, CONCAT(TRIM(paD.PARDescr), ' '), ''), IFNULL(UCASE(REPLACE(apellido2Denunciante, 'Ð', 'Ñ')), '')), '±',"
                    + "IFNULL(UCASE(REPLACE(nombre1Denunciante, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(nombre2Denunciante, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(REPLACE(numDocIdentidadTestigo1, 'ST', ''), ''), '±',"
                    + "IFNULL(UCASE(claseDocIdentidadTestigo1), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(apellido1Testigo1, 'Ð', 'Ñ')), ''),'±',"
                    + "CONCAT(IF(particulaTestigo1 IS NOT NULL AND particulaTestigo1 > 0, CONCAT(TRIM(paT1.PARDescr), ' '), ''), IFNULL(UCASE(REPLACE(apellido2Testigo1, 'Ð', 'Ñ')), '')), '±', "
                    + "IFNULL(UCASE(REPLACE(nombre1Testigo1, 'Ð', 'Ñ')), ''), '±',"
                    + "IFNULL(UCASE(REPLACE(nombre2Testigo1, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(numDocIdentidadTestigo2, ''), '±',"
                    + "IFNULL(REPLACE(claseDocIdentidadTestigo2, 'ST', ''), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(apellido1Testigo2, 'Ð', 'Ñ')), ''),'±',"
                    + "CONCAT(IF(particulaTestigo2 IS NOT NULL AND particulaTestigo2 > 0, CONCAT(TRIM(paT2.PARDescr), ' '), ''), IFNULL(UCASE(REPLACE(apellido2Testigo2, 'Ð', 'Ñ')), '')), '±',"
                    + "IFNULL(UCASE(REPLACE(nombre1Testigo2, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(UCASE(REPLACE(nombre2Testigo2, 'Ð', 'Ñ')), ''),'±',"
                    + "IFNULL(UCASE(nombresFuncionarioAutoriza), ''),'±',"
                    + "IFNULL(docAntecedente, ''),'±',"
                    + "IFNULL(UCASE(numCertificadoDefuncion), ''), '±',"
                    + "'', '±',"
                    + "IFNULL(notasIRG, ''),'±',"
                    + "LPAD(SUBSTRING(notas, (INSTR(notas, '=74=Serial') + 11), INSTR(notas, ';Fecha de Inscripci') - (INSTR(notas, '=74=Serial') + 11)), 10, '0'),'±',"
                    + "IFNULL(DATE_FORMAT(STR_TO_DATE(SUBSTRING(notas, INSTR(notas, ';Fecha de Inscripci') + 22, 10), '%d%m%Y'), '%Y%m%d'), CONCAT(SUBSTRING(SUBSTRING(notas, INSTR(notas, ';Fecha de Inscripci;') + 22, 10), 5,4), SUBSTRING(SUBSTRING(notas, INSTR(notas, ';Fecha de Inscripci') + 22, 10), 3,2),SUBSTRING(SUBSTRING(notas, INSTR(notas, ';Fecha de Inscripci') + 22, 10), 1,2))),'±',"
                    + "'', '±',"
                    + "IFNULL((SELECT GROUP_CONCAT(DISTINCT codObservacion SEPARATOR '|')  FROM SIRCANI.observacionesRCD AS o WHERE T1.idRCD = o.idRCD), ''),'±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'', '±',"
                    + "'' ) AS dato "
                    + "FROM SIRCANI.RCD AS T1 "
                    + "LEFT JOIN SIRCANI.particula AS paF ON T1.particulaFallecido = paF.PARId "
                    + "LEFT JOIN SIRCANI.particula AS paD ON T1.particulaDenunciante = paD.PARId "
                    + "LEFT JOIN SIRCANI.particula AS paT1 ON T1.particulaTestigo1 = paT1.PARId "
                    + "LEFT JOIN SIRCANI.particula AS paT2 ON T1.particulaTestigo2 = paT2.PARId "
                    + "LEFT JOIN SIRCANI.oficina AS T2 ON T1.codOficinaRCD = T2.codOficina "
                    + "LEFT JOIN SIRCANI.mpio m ON m.codMpio = T1.mpioDefuncion "
                    + "LEFT JOIN SIRCANI.correg AS c ON c.idCorreg = T1.corregDefuncion "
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
     * @param tipoOficina Tipo de oficina
     * @return Lista de datos encontrados
     *
     * Leonardo Herrera Rojas - 11-25-2018
     */
    public void actualizarIrgRempRcd(String tipoOficina) {
        try {
            String consulta;
            Query query;
            EntityManager em = this.getEntityManager();
            em.getTransaction().begin();

                consulta = "UPDATE SIRCANI.RCD AS T1 "
                        + "LEFT JOIN SIRCANI.oficina AS T2 ON T1.codOficinaRCD = T2.codOficina "
                        + "LEFT JOIN SIRCANI.mpio m ON m.codMpio = T1.mpioDefuncion "
                        + "LEFT JOIN SIRCANI.correg AS c ON c.idCorreg = T1.corregDefuncion "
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
	public void actualizarEstadosFecha(List<Integer> listaRCD, String estado) {
        EntityManager em = this.getEntityManager();
        em.getTransaction().begin();
        
        String consulta = "UPDATE SIRCANI.RCD "
                + "SET estadoProceso = :estado, fechaActualizacion = NOW() "
                + "WHERE idRCD IN (:idRCD)";
        
        Query query = em.createNativeQuery(consulta);
        query.setParameter("estado", estado);
        query.setParameter("idRCD", listaRCD);
        
        query.executeUpdate();
        em.getTransaction().commit();
    }

 /**
     * HU-39
	 * Consultar RCD para gestión de Estados HU-39 DEF: Método de búsqueda NAFT
     * mas Identificación para Gestión de estados.     *
     * @param numDocIdentidadFallecido
     * @param apellido1Fallecido
     * @param apellido2Fallecido
     * @param nombre1Fallecido
     * @param nombre2Fallecido
     * @param fechaDefuncion
     * @param codSexo
     *
     * @return Lista de datos encontrados para registro de defunción
     *
     * Raul Barrios 2022-09-09.
     */
    @Override
    public List<Rcd> buscarPorNAFSRCD_GestionEstados(String numDocIdentidadFallecido, String apellido1Fallecido, String apellido2Fallecido, String nombre1Fallecido, String nombre2Fallecido, Date fechaDefuncion,
            String codSexo) {
        EntityManager em = this.getEntityManager();
        List<Rcd> listRcd = null;
        listRcd = new ArrayList<>();
        StringBuffer Hql = new StringBuffer();
        Sexo sexo = new Sexo();
        try {

            Hql.append(" select r from Rcd r "
                    + " WHERE r.apellido1Fallecido=:apellido1Fallecido"
                    + " AND r.nombre1Fallecido=:nombre1Fallecido "
                    + " AND (r.fechaDefuncion=:fechaDefuncion OR r.fechaDefuncionINV=:fechaDefuncionINV) ");

            if (numDocIdentidadFallecido != null && numDocIdentidadFallecido.length() > 0) {
                Hql.append(" AND r.numDocIdentidadFallecido =:numDocIdentidadFallecido");
            }

            if (apellido2Fallecido.toUpperCase() != null && apellido2Fallecido.length() > 0) {
                Hql.append(" AND r.apellido2Fallecido=:apellido2Fallecido ");
            }

            if (nombre2Fallecido != null && nombre2Fallecido.length() > 0) {
                Hql.append(" AND r.nombre2Fallecido=:nombre2Fallecido ");
            }

            if (codSexo != null && !codSexo.equals('-')) {
                Hql.append(" AND r.sexo=:codSexo ");
            }

            q = em.createQuery(Hql.toString());

            q.setParameter("apellido1Fallecido", apellido1Fallecido);
            q.setParameter("nombre1Fallecido", nombre1Fallecido);
            q.setParameter("fechaDefuncion", fechaDefuncion);
            q.setParameter("fechaDefuncionINV", DateOperations.getFechaFormateada(fechaDefuncion, DateOperations.DATE_FORMAT_DD_MM_YYYY));

            if (numDocIdentidadFallecido != null && numDocIdentidadFallecido.length() > 0) {
                q.setParameter("numDocIdentidadFallecido", numDocIdentidadFallecido);
            }

            if (apellido2Fallecido != null && apellido2Fallecido.length() > 0) {
                q.setParameter("apellido2Fallecido", apellido2Fallecido);
            }
            if (nombre2Fallecido != null && nombre2Fallecido.length() > 0) {
                q.setParameter("nombre2Fallecido", nombre2Fallecido);
            }
            if (codSexo != null && !codSexo.equals('-')) {
                sexo.setCodSexo(codSexo);
                q.setParameter("codSexo", sexo);
            }

            listRcd = q.getResultList();

        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        } finally {
            em.close();
        }

        return listRcd;
    }

    /**
     * CambiarEstado HU-39 DEF: Método para cambiar el estado del RC Raul
     * Barrios 2022-09-09
     *
     * @param idRCD
     * @param nuevoEstado
     * @param loginUser
     */
    @Override
    public void cambiarEstado(int idRCD, String nuevoEstado, String loginUser) {
        String sqlUpdate;
        Query query;
        EntityManager em = this.getEntityManager();

        try {
            em.getTransaction().begin();
            sqlUpdate = "UPDATE SIRCANI.RCD AS rcd SET rcd.estadoProceso = :nuevoEstado, rcd.fechaActualizacion = NOW() , rcd.usuarioActualizacion = :usuarioActualizacion"
                    + " WHERE rcd.idRCD = :idRCD";
            query = em.createNativeQuery(sqlUpdate);
            query.setParameter("nuevoEstado", nuevoEstado);
            query.setParameter("usuarioActualizacion", loginUser);
            query.setParameter("idRCD", idRCD);
            query.executeUpdate();
            em.getTransaction().commit();
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "CambiarEstadoRCD", e);
        } finally {
            em.close();
        }
    }
    
    /**
     * </p>
     * Hu-78:
     * Metodo que consulta por NAF y obtiene el Inscrito, Esta consulta se
     * realiza en la tabla RCD de SRCWeb.</p>
     * </p>
     * Autor: Cristhian Pinillos Torres - 17/11/2023</p>
     *
     * @param apellido1
     * @param apellido2
     * @param nombre1
     * @param nombre2
     * @param fechaDefuncion 
     * @param sexo
     * 
     * @return La lista Rcd con los datos encontrados.
     */
    @Override
    public List<Rcd> buscarPorNAFSrcweb(String apellido1, String apellido2, String nombre1, String nombre2,
            Date fechaDefuncion, Sexo sexo) throws Exception{
       
        EntityManager em = this.getEntityManager();
        List<Rcd> listRcd = new ArrayList<Rcd>();
        StringBuffer Hql = new StringBuffer();
        Boolean ponerAnd = false;
        String condicionString = "";

        try {

            Hql.append(" select r from Rcd r ");

            if (apellido1 != null && apellido1.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.apellido1Fallecido=:apellido1");
                ponerAnd = true;
            }
            
            if (apellido2.toUpperCase() != null && apellido2.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.apellido2Fallecido=:apellido2 ");
                ponerAnd = true;
            }

            if (nombre1 != null && nombre1.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.nombre1Fallecido=:nombre1 ");
                ponerAnd = true;
            }

            if (nombre2 != null && nombre2.length() > 0) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.nombre2Fallecido=:nombre2 ");
                ponerAnd = true;
            }
            
            if (fechaDefuncion != null) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.fechaDefuncion=:fechaDefunc ");
                ponerAnd = true;
            }
            
            if (sexo != null) {
                condicionString = (ponerAnd) ? " AND " : " WHERE ";
                Hql.append(condicionString + " r.sexo=:sexoFallecido ");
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
            if (fechaDefuncion != null) {
                query.setParameter("fechaDefunc", fechaDefuncion);
            }
            if (sexo != null) {
                query.setParameter("sexoFallecido", sexo);
            }
            
            listRcd = query.getResultList();

        }finally {
            em.close();
        }     
        return listRcd;
    }
}
