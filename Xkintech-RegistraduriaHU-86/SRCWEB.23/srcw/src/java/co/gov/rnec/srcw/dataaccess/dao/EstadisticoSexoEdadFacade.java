/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.model.ClaseMatrimonio;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoOficina;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManager;
import javax.persistence.Query;

/**
 *  <p>Clase especializada para las consultas de los estadísticos según Sexo y Edad.</p>
 * 
 * @author Leonardo Reyes
 */
public class EstadisticoSexoEdadFacade extends JpaGenericController {
    /**
     * <p>Inicializa un objeto {@code EstadisticoSexoEdadFacade}</p>.
     */
    public EstadisticoSexoEdadFacade() {
        super(Rcn.class);
    }
    
    /**
     * <p>Busca las oficinas de los registros civiles de Nacimiento 
     *    expedidos en un rango de fechas y un lugar (opcional), y un rango de 
     *    edad del inscrito.</p>
     * 
     * @param fechaInicial
     *        fecha inicial del rango usado para buscar la fecha de grabación del 
     *        registro.
     * 
     * @param fechaFinal
     *        fecha final del rango usado para buscar la fecha de grabación del 
     *        registro.
     * 
     * @param edadInicial
     *        edad inicial del rango usado para buscar los registros a partir de 
     *        la edad del inscrito.
     * 
     * @param edadFinal
     *        edad final del rango usado para buscar los registros a partir de la 
     *        edad del inscrito.
     * 
     * @param estados
     *        listado con los códigos de los estados usados en la consulta.
     * 
     * @param pais
     *        objeto {@link co.gov.rnec.srcw.model.Pais Pais} con la información 
     *        del país de la oficina donde se consultaran los registros civiles.
     * 
     * @param dpto
     *        objeto {@link co.gov.rnec.srcw.model.Depto Depto} con la información 
     *        del departamento de la oficina donde se consultaran los registros civiles.
     * 
     * @param mpio
     *        objeto {@link co.gov.rnec.srcw.model.Mpio Mpio} con la información 
     *        del municipio de la oficina donde se consultaran los registros civiles.
     * 
     * @return Listado de oficinas encontradas.
     */
    public List<Oficina> buscarOficinaPorFechaGrabacionEstadoLugarRcn(Date fechaInicial, Date fechaFinal, 
            int edadInicial, int edadFinal, List<String> estados, 
            Pais pais, Depto dpto, Mpio mpio) throws Exception {
        List<Oficina> oficinas = null;
        
        try {
            StringBuilder query = new StringBuilder("");
            
            query.append("SELECT DISTINCT(o.codOficina), o.descripcion ");
            query.append("FROM RCN r ");
            query.append("LEFT JOIN oficina o ON o.codOficina = r.codOficina ");
            query.append("WHERE r.fechaYHoraGrabacion BETWEEN :fechaInicial and :fechaFinal ");
            query.append("AND r.estadoProceso IN (:estados)");
            query.append("AND ((YEAR(CURDATE()) - YEAR(r.fechaNacimientoInscrito)) - (RIGHT(CURDATE(), 6) < RIGHT(r.fechaNacimientoInscrito, 6))) BETWEEN :edadInicial AND :edadFinal ");
            
            if (pais != null && pais.getCodPais() != null && pais.getCodPais() > 0) {
                query.append("AND o.pais = :pais ");
                    
                if (dpto != null && dpto.getCodDepto() != null && dpto.getCodDepto() >= 0) {
                    query.append("AND o.depto = :dpto ");
                    
                    if (mpio != null && mpio.getCodMpio() != null && mpio.getCodMpio() > 0) {
                        query.append("AND o.mpio = :mpio ");
                    }
                }
            }
            
            query.append("ORDER BY o.descripcion");
            
            EntityManager em = getEntityManager();
            Query q = em.createNativeQuery(query.toString());
            
            q.setParameter("fechaInicial", fechaInicial);
            q.setParameter("fechaFinal", fechaFinal);
            q.setParameter("edadInicial", edadInicial);
            q.setParameter("edadFinal", edadFinal);
            q.setParameter("estados", estados);
            
            if (pais != null && pais.getCodPais() != null && pais.getCodPais() > 0) {
                q.setParameter("pais", pais.getCodPais());
                
                if (dpto != null && dpto.getCodDepto() != null && dpto.getCodDepto() >= 0) {
                    q.setParameter("dpto", dpto.getCodDepto());
                    
                    if (mpio != null && mpio.getCodMpio() != null && mpio.getCodMpio() > 0) {
                        q.setParameter("mpio", mpio.getMpio());
                    }
                }
            }
            
            List<Object[]> registros = q.getResultList();
            
            if (registros != null && !registros.isEmpty()) {
                oficinas = new ArrayList<Oficina>();
                
                Oficina oficina;
                
                for (Object[] o: registros) {
                    oficina = new Oficina((String) o[0]);
                    oficina.setDescripcion(o[1] != null ? ((String) o[1]).trim() : null);
                    
                    oficinas.add(oficina);
                }
            }
        } catch (Exception e) {
            Logger.getLogger(EstadisticoSexoEdadFacade.class.getName()).log(Level.SEVERE, "buscarOficinaPorFechaGrabacionEstadoLugarRcn", e);
            throw new Exception(e);
        }
        
        return oficinas;
    }
    
    /**
     * <p>Busca las oficinas de los registros civiles de Matrimonio 
     *    expedidos en un rango de fechas y un lugar (opcional), y un rango de 
     *    edad de los contrayentes.</p>
     * 
     * @param fechaInicial
     *        fecha inicial del rango usado para buscar la fecha de grabación del 
     *        registro.
     * 
     * @param fechaFinal
     *        fecha final del rango usado para buscar la fecha de grabación del 
     *        registro.
     * 
     * @param edadInicial
     *        edad inicial del rango usado para buscar los registros a partir de 
     *        la edad de los contrayentes.
     * 
     * @param edadFinal
     *        edad final del rango usado para buscar los registros a partir de la 
     *        edad de los contrayentes.
     * 
     * @param estados
     *        listado con los códigos de los estados usados en la consulta.
     * 
     * @param pais
     *        objeto {@link co.gov.rnec.srcw.model.Pais Pais} con la información 
     *        del país de la oficina donde se consultaran los registros civiles.
     * 
     * @param dpto
     *        objeto {@link co.gov.rnec.srcw.model.Depto Depto} con la información 
     *        del departamento de la oficina donde se consultaran los registros civiles.
     * 
     * @param mpio
     *        objeto {@link co.gov.rnec.srcw.model.Mpio Mpio} con la información 
     *        del municipio de la oficina donde se consultaran los registros civiles.
     * 
     * @return Listado de oficinas encontradas.
     */
    public List<Oficina> buscarOficinaPorFechaGrabacionEstadoLugarRcm(Date fechaInicial, Date fechaFinal, 
            int edadInicial, int edadFinal, List<String> estados, 
            Pais pais, Depto dpto, Mpio mpio) throws Exception {
        List<Oficina> oficinas = null;
        
        try {
            StringBuilder query = new StringBuilder("");
            
            query.append("SELECT DISTINCT(o.codOficina), o.descripcion ");
            query.append("FROM RCM r ");
            query.append("LEFT JOIN oficina o ON o.codOficina = r.codOficinaRCM ");
            query.append("WHERE r.fechaYHoraGrabacion BETWEEN :fechaInicial and :fechaFinal ");
            query.append("AND r.estadoProceso IN (:estados)");
            query.append("AND (");
            query.append("((YEAR(CURDATE()) - YEAR(r.fechaNacElContrayente)) - (RIGHT(CURDATE(), 6) < RIGHT(r.fechaNacElContrayente, 6))) BETWEEN :edadInicial AND :edadFinal ");
            query.append("OR ((YEAR(CURDATE()) - YEAR(r.fechaNacLaContrayente)) - (RIGHT(CURDATE(), 6) < RIGHT(r.fechaNacLaContrayente, 6))) BETWEEN :edadInicial AND :edadFinal ");
            query.append(")");
            
            if (pais != null && pais.getCodPais() != null && pais.getCodPais() > 0) {
                query.append("AND o.pais = :pais ");
                    
                if (dpto != null && dpto.getCodDepto() != null && dpto.getCodDepto() >= 0) {
                    query.append("AND o.depto = :dpto ");
                    
                    if (mpio != null && mpio.getCodMpio() != null && mpio.getCodMpio() > 0) {
                        query.append("AND o.mpio = :mpio ");
                    }
                }
            }
            
            query.append("ORDER BY o.descripcion");
            
            EntityManager em = getEntityManager();
            Query q = em.createNativeQuery(query.toString());
            
            q.setParameter("fechaInicial", fechaInicial);
            q.setParameter("fechaFinal", fechaFinal);
            q.setParameter("edadInicial", edadInicial);
            q.setParameter("edadFinal", edadFinal);
            q.setParameter("estados", estados);
            
            if (pais != null && pais.getCodPais() != null && pais.getCodPais() > 0) {
                q.setParameter("pais", pais.getCodPais());
                
                if (dpto != null && dpto.getCodDepto() != null && dpto.getCodDepto() >= 0) {
                    q.setParameter("dpto", dpto.getCodDepto());
                    
                    if (mpio != null && mpio.getCodMpio() != null && mpio.getCodMpio() > 0) {
                        q.setParameter("mpio", mpio.getMpio());
                    }
                }
            }
            
            List<Object[]> registros = q.getResultList();
            
            if (registros != null && !registros.isEmpty()) {
                oficinas = new ArrayList<Oficina>();
                
                Oficina oficina;
                
                for (Object[] o: registros) {
                    oficina = new Oficina((String) o[0]);
                    oficina.setDescripcion(o[1] != null ? ((String) o[1]).trim() : null);
                    
                    oficinas.add(oficina);
                }
            }
        } catch (Exception e) {
            Logger.getLogger(EstadisticoSexoEdadFacade.class.getName()).log(Level.SEVERE, "buscarOficinaPorFechaGrabacionEstadoLugarRcm", e);
            throw new Exception(e);
        }
        
        return oficinas;
    }
    
    /**
     * <p>Busca y procesa los registros de RCN que cumplen con las condiciones requeridas.</p>
     * 
     * <p>El arreglo de objetos en cada elemento de la lista esta compuesto por:</p>
     * <ul>
     * <li>Año del registro.</li>
     * <li>Mes del registros.</li>
     * <li>Objeto {@link co.gov.rnec.srcw.model.Oficina Oficina} con la información 
     *     de la oficina del registro.</li>
     * <li>Objeto {@link co.gov.rnec.srcw.model.TipoDocAntecedente TipoDocAntecedente} 
     *     con la información del documento antecedente del registro.</li>
     * <li>Objeto {@link co.gov.rnec.srcw.model.Estados Estados} 
     *     con la información del estado del registro.</li>
     * <li>Objeto {@link co.gov.rnec.srcw.model.Mpio Mpio} 
     *     con la información del municipio de la oficina del registro.</li>
     * <li>Total sumado.</li>
     * <li>Total Femenino</li>
     * <li>Total Masculino</li>
     * </ul>
     * 
     * @param fechaInicial
     *        fecha inicial del rango usado para buscar la fecha de grabación del 
     *        registro.
     * 
     * @param fechaFinal
     *        fecha final del rango usado para buscar la fecha de grabación del 
     *        registro.
     * 
     * @param edadInicial
     *        edad inicial del rango usado para buscar los registros a partir de 
     *        la edad del inscrito.
     * 
     * @param edadFinal
     *        edad final del rango usado para buscar los registros a partir de la 
     *        edad del inscrito.
     * 
     * @param estados
     *        listado con los códigos de los estados usados en la consulta.
     * 
     * @param oficinas
     *        listado de códigos de oficinas usadas en la busqueda.
     * 
     * @return Listado de valores requeridos para el estadístico.
     */
    public List<Object[]> buscarEstadisticoRCN(Date fechaInicial, Date fechaFinal, 
            int edadInicial, int edadFinal, List<String> estados, List<String> oficinas) throws Exception {
        List<Object[]> estadisticos = null;
        
        try {
            StringBuilder query = new StringBuilder("");
            
            query.append("SELECT YEAR(r.fechaYHoraGrabacion) AS anio, MONTH(r.fechaYHoraGrabacion) AS mes, ");
            query.append("o.codOficina, o.descripcion AS descOficina, tOf.tipoOficina, tOf.descripcion AS descTipoOficina, ");
            query.append("p.codPais, p.descripcion AS descPais, p.tieneDpto, d.codDepto, d.descripcion AS descDpto, m.codMpio, m.descripcion AS descMpio, ");
            query.append("t.codTipoDocAntecedente, t.descripcion AS descDocAnt, ");
            query.append("r.estadoProceso, e.descripcion AS descEstado, ");
            query.append("SUM(1) AS total, ");
            query.append("SUM(CASE WHEN r.sexo = :sexoF THEN 1 ELSE 0 END) AS totalF, ");
            query.append("SUM(CASE WHEN r.sexo = :sexoM THEN 1 ELSE 0 END) AS totalM ");
            query.append("FROM RCN r ");
            query.append("LEFT JOIN tipoDocAntecedente t ON t.codTipoDocAntecedente = r.tipoDocAntecedente ");
            query.append("LEFT JOIN estados e ON e.codEstados = r.estadoProceso ");
            query.append("LEFT JOIN oficina o ON o.codOficina = r.codOficina ");
            query.append("LEFT JOIN tipoOficina tOf ON tOf.tipoOficina = o.tipoOficina ");
            query.append("LEFT JOIN pais p ON p.codPais = o.pais ");
            query.append("LEFT JOIN depto d ON d.codDepto = o.depto ");
            query.append("LEFT JOIN mpio m ON (m.pais = o.pais AND m.depto = o.depto AND m.mpio = o.mpio) ");
            query.append("WHERE r.fechaYHoraGrabacion BETWEEN :fechaInicial AND :fechaFinal ");
            query.append("AND e.codEstados IN (:estados) ");
            query.append("AND o.codOficina IN (:oficinas) ");
            query.append("AND r.fechaNacimientoInscrito IS NOT NULL ");
            query.append("AND ((YEAR(CURRENT_DATE) - YEAR(r.fechaNacimientoInscrito)) - (SUBSTRING(CURRENT_DATE, 6) < SUBSTRING(r.fechaNacimientoInscrito, 6))) BETWEEN :edadInicial AND :edadFinal ");
            query.append("GROUP BY o.codOficina, t.codTipoDocAntecedente, r.estadoProceso, YEAR(r.fechaYHoraGrabacion), MONTH(r.fechaYHoraGrabacion) ");
            query.append("ORDER BY p.descripcion, d.descripcion, m.descripcion, tOf.descripcion, o.descripcion, YEAR(r.fechaYHoraGrabacion), MONTH(r.fechaYHoraGrabacion), t.descripcion");
            
            EntityManager em = getEntityManager();
            Query q = em.createNativeQuery(query.toString());
            
            q.setParameter("sexoF", PropertyGetter.getConfigProperty("SEXO_FEMENINO"));
            q.setParameter("sexoM", PropertyGetter.getConfigProperty("SEXO_MASCULINO"));
            q.setParameter("fechaInicial", fechaInicial);
            q.setParameter("fechaFinal", fechaFinal);
            q.setParameter("edadInicial", edadInicial);
            q.setParameter("edadFinal", edadFinal);
            q.setParameter("estados", estados);
            q.setParameter("oficinas", oficinas);
            
            List<Object[]> registros = q.getResultList();
            
            if (registros != null && !registros.isEmpty()) {
                estadisticos = new ArrayList<Object[]>();
                
                Object[] datos;
                TipoOficina tipoOficina;
                Oficina oficina;
                Pais p;
                Depto d;
                Mpio m;
                TipoDocAntecedente t;
                Estados e;
                
                for (Object[] o: registros) {
                    tipoOficina = new TipoOficina(o[4] != null ? ((String) o[4]).trim() : null, 
                            o[5] != null ? ((String) o[5]).trim() : null);
                    p = new Pais((Integer) o[6]);
                    p.setDescripcion(o[7] != null ? ((String) o[7]).trim() : null);
                    p.setTieneDpto((Boolean) o[8]);
                    d = new Depto(((Byte) o[9]).shortValue());
                    d.setDescripcion(o[10] != null ? ((String) o[10]).trim() : null);
                    
                    oficina = new Oficina(o[2] != null ? ((String) o[2]).trim() : null);
                    oficina.setDescripcion(o[3] != null ? ((String) o[3]).trim() : null);
                    oficina.setTipoOficina(tipoOficina);
                    oficina.setPais(p);
                    oficina.setDepto(d);
                    //oficina.setMpio();
                    
                    t = new TipoDocAntecedente(o[13] != null ? ((String) o[13]).trim() : null);
                    t.setDescripcion(o[14] != null ? ((String) o[14]).trim() : null);
                    
                    e = new Estados(o[15] != null ? ((String) o[15]).trim() : null);
                    e.setDescripcion(o[16] != null ? ((String) o[16]).trim() : null);
                    
                    m = new Mpio((Integer) o[11]);
                    m.setDescripcion(o[12] != null ? ((String) o[12]).trim() : null);
                    m.setPais(p);
                    m.setDepto(d);
                    
                    datos = new Object[] {
                        (Integer) o[0],
                        (Integer) o[1],
                        oficina,
                        t,
                        e,
                        m,
                        ((BigDecimal) o[17]).toBigInteger(),
                        ((BigDecimal) o[18]).toBigInteger(),
                        ((BigDecimal) o[19]).toBigInteger()
                    };
                    
                    estadisticos.add(datos);
                }
            }
        } catch (Exception e) {
            Logger.getLogger(EstadisticoSexoEdadFacade.class.getName()).log(Level.SEVERE, "buscarEstadisticoRCN", e);
            throw new Exception(e);
        }
        
        return estadisticos;
    }
    
    /**
     * <p>Busca y procesa los registros de RCM que cumplen con las condiciones requeridas.</p>
     * 
     * <p>El arreglo de objetos en cada elemento de la lista esta compuesto por:</p>
     * <ul>
     * <li>Año del registro.</li>
     * <li>Mes del registros.</li>
     * <li>Objeto {@link co.gov.rnec.srcw.model.Oficina Oficina} con la información 
     *     de la oficina del registro.</li>
     * <li>Objeto {@link co.gov.rnec.srcw.model.ClaseMatrimonio ClaseMatrimonio} 
     *     con la información de la clase de matrimonio del registro.</li>
     * <li>Objeto {@link co.gov.rnec.srcw.model.Estados Estados} 
     *     con la información del estado del registro.</li>
     * <li>Objeto {@link co.gov.rnec.srcw.model.Mpio Mpio} 
     *     con la información del municipio de la oficina del registro.</li>
     * <li>Total sumado.</li>
     * <li>Total Femenino</li>
     * <li>Total Masculino</li>
     * </ul>
     * 
     * @param fechaInicial
     *        fecha inicial del rango usado para buscar la fecha de grabación del 
     *        registro.
     * 
     * @param fechaFinal
     *        fecha final del rango usado para buscar la fecha de grabación del 
     *        registro.
     * 
     * @param edadInicial
     *        edad inicial del rango usado para buscar los registros a partir de 
     *        la edad de los contrayentes.
     * 
     * @param edadFinal
     *        edad final del rango usado para buscar los registros a partir de la 
     *        edad de los contrayentes.
     * 
     * @param estados
     *        listado con los códigos de los estados usados en la consulta.
     * 
     * @param oficinas
     *        listado de códigos de oficinas usadas en la busqueda.
     * 
     * @return Listado de valores requeridos para el estadístico.
     */
    public List<Object[]> buscarEstadisticoRCM(Date fechaInicial, Date fechaFinal, 
            int edadInicial, int edadFinal, List<String> estados, List<String> oficinas) throws Exception {
        List<Object[]> estadisticos = null;
        
        try {
            StringBuilder query = new StringBuilder("");
            
            query.append("SELECT YEAR(r.fechaYHoraGrabacion) AS anio, MONTH(r.fechaYHoraGrabacion) AS mes, ");
            query.append("o.codOficina, o.descripcion AS descOficina, tOf.tipoOficina, tOf.descripcion AS descTipoOficina, ");
            query.append("p.codPais, p.descripcion AS descPais, p.tieneDpto, d.codDepto AS descDpto, d.descripcion, m.codMpio, m.descripcion AS descMpio, ");
            query.append("c.codClaseMatrimonio, c.descripcion AS descClaseMat, ");
            query.append("r.estadoProceso, e.descripcion AS descEstado, ");
            query.append("SUM(1) AS total, ");
            query.append("SUM(CASE WHEN (YEAR(CURRENT_DATE) - YEAR(r.fechaNacLaContrayente)) - (RIGHT(CURRENT_DATE, 5) < RIGHT(r.fechaNacLaContrayente, 5)) BETWEEN :edadInicial AND :edadFinal THEN 1 ELSE 0 END) AS totalF, ");
            query.append("SUM(CASE WHEN (YEAR(CURRENT_DATE) - YEAR(r.fechaNacElContrayente)) - (RIGHT(CURRENT_DATE, 5) < RIGHT(r.fechaNacElContrayente, 5)) BETWEEN :edadInicial AND :edadFinal THEN 1 ELSE 0 END) as totalM ");
            query.append("FROM RCM r ");
            query.append("LEFT JOIN claseMatrimonio c ON c.codClaseMatrimonio = r.claseMatrimonio ");
            query.append("LEFT JOIN estados e ON e.codEstados = r.estadoProceso ");
            query.append("LEFT JOIN oficina o ON o.codOficina = r.codOficinaRCM ");
            query.append("LEFT JOIN tipoOficina tOf ON tOf.tipoOficina = o.tipoOficina ");
            query.append("LEFT JOIN pais p ON p.codPais = o.pais ");
            query.append("LEFT JOIN depto d ON d.codDepto = o.depto ");
            query.append("LEFT JOIN mpio m ON (m.pais = o.pais AND m.depto = o.depto AND m.mpio = o.mpio) ");
            query.append("WHERE r.fechaYHoraGrabacion BETWEEN :fechaInicial AND :fechaFinal ");
            query.append("AND e.codEstados IN (:estados) ");
            query.append("AND o.codOficina IN (:oficinas) ");
            query.append("AND ((r.fechaNacElContrayente IS NOT NULL AND ((YEAR(CURRENT_DATE) - YEAR(r.fechaNacElContrayente)) - (SUBSTRING(CURRENT_DATE, 6) < SUBSTRING(r.fechaNacElContrayente, 6))) BETWEEN :edadInicial AND :edadFinal) ");
            query.append("OR (r.fechaNacLaContrayente IS NOT NULL AND ((YEAR(CURRENT_DATE) - YEAR(r.fechaNacLaContrayente)) - (SUBSTRING(CURRENT_DATE, 6) < SUBSTRING(r.fechaNacLaContrayente, 6))) BETWEEN :edadInicial AND :edadFinal)) ");
            query.append("GROUP BY o.codOficina, c.codClaseMatrimonio, r.estadoProceso, YEAR(r.fechaYHoraGrabacion), MONTH(r.fechaYHoraGrabacion) ");
            query.append("ORDER BY p.descripcion, d.descripcion, m.descripcion, tOf.descripcion, o.descripcion, YEAR(r.fechaYHoraGrabacion), MONTH(r.fechaYHoraGrabacion), c.descripcion");
            
            EntityManager em = getEntityManager();
            Query q = em.createNativeQuery(query.toString());
            
            q.setParameter("fechaInicial", fechaInicial);
            q.setParameter("fechaFinal", fechaFinal);
            q.setParameter("edadInicial", edadInicial);
            q.setParameter("edadFinal", edadFinal);
            q.setParameter("estados", estados);
            q.setParameter("oficinas", oficinas);
            
            List<Object[]> registros = q.getResultList();
            
            if (registros != null && !registros.isEmpty()) {
                estadisticos = new ArrayList<Object[]>();
                
                Object[] datos;
                TipoOficina tipoOficina;
                Oficina oficina;
                Pais p;
                Depto d;
                Mpio m;
                ClaseMatrimonio c;
                Estados e;
                
                for (Object[] o: registros) {
                    tipoOficina = new TipoOficina((String) o[4], (String) o[5]);
                    p = new Pais((Integer) o[6]);
                    p.setDescripcion((String) o[7]);
                    p.setTieneDpto((Boolean) o[8]);
                    d = new Depto(((Byte) o[9]).shortValue());
                    d.setDescripcion((String) o[10]);
                    
                    oficina = new Oficina((String) o[2]);
                    oficina.setDescripcion((String) o[3]);
                    oficina.setTipoOficina(tipoOficina);
                    oficina.setPais(p);
                    oficina.setDepto(d);
                    //oficina.setMpio();
                    
                    c = new ClaseMatrimonio((String) o[13]);
                    c.setDescripcion((String) o[14]);
                    
                    e = new Estados((String) o[15]);
                    e.setDescripcion((String) o[16]);
                    
                    m = new Mpio((Integer) o[11]);
                    m.setDescripcion((String) o[12]);
                    m.setPais(p);
                    m.setDepto(d);
                    
                    datos = new Object[] {
                        (Integer) o[0],
                        (Integer) o[1],
                        oficina,
                        c,
                        e,
                        m,
                        ((BigDecimal) o[17]).toBigInteger(),
                        ((BigDecimal) o[18]).toBigInteger(),
                        ((BigDecimal) o[19]).toBigInteger()
                    };
                    
                    estadisticos.add(datos);
                }
            }
        } catch (Exception e) {
            Logger.getLogger(EstadisticoSexoEdadFacade.class.getName()).log(Level.SEVERE, "buscarEstadisticoRCM", e);
            throw new Exception(e);
        }
        
        return estadisticos;
    }
}
