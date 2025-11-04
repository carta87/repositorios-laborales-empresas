/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.business.ani;

import co.gov.rnec.srcw.business.consultacertificados.ConsultaClienteSrcwService;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.exceptions.NonexistentEntityException;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.RangosNUIP;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.utilities.TipoRegistros;
import java.math.BigInteger;
import java.text.MessageFormat;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManager;
import javax.persistence.LockModeType;
import javax.persistence.Query;
import javax.persistence.TransactionRequiredException;

/**
 * <p>Se encarga de realizar el proceso de asignación de nuips.</p>
 * <p>Fecha de Creación: 7/06/2013</p>
 * 
 * @author Leonardo Reyes - IDSYSTEM
 */
public class CtrlAsignarNUIP {
    private static final Logger LOG = Logger.getLogger(CtrlAsignarNUIP.class.getName());
    
    /** Estado de un rango en uso. */
    private static final String RANGO_ESTADO_EN_USO = PropertyGetter.getConfigProperty("ASIGNAR_ESTADO_EN_USO");
    /** Estado de un rango cerrado. */
    private static final String RANGO_ESTADO_CERRADO = PropertyGetter.getConfigProperty("ASIGNAR_ESTADO_CERRADO");
    /** Estado de un rago disponible a usar. */
    private static final String RANGO_ESTADO_DISPONIBLE = PropertyGetter.getConfigProperty("ASIGNAR_ESTADO_DISPONIBLE");
    /** Estado de un rago disponible a usar. */
    private static final String RANGO_CONCEPTO_CIERRE_POR_USO = PropertyGetter.getConfigProperty("ASIGNAR_CERRADO_POR_USO");
    
    /** Mensaje generado al realizar el proceso de asignación de nuip. */
    private String msgResultado;
    
    /** Rango de nuips de la oficina que ejecuta el proceso. */
    private RangosNUIP rango;
    
    /** Manejador de entidades a usar para realizar la asignación automática de un nuip. */
    private EntityManager em;
    
    /** Instancia de la clase. */
    private static CtrlAsignarNUIP asignarNuip;

    /**
     * Listado de nuips encontrados en SIRC
     */
    private List<BigInteger> listaNuipSirc;
    
    /** Bandera que indica que el proceso de asignar nuip esta en ejecución. */
    private Boolean asignarNuipEnEjecucion;
    
    /**
     * Instancia del dao para la consulta del rango
     */
    private JpaGenericController<RangosNUIP> rangoDao;
    
    private String usuario;
    
    /**
     * Inicializa un objeto.
     */
    private CtrlAsignarNUIP() {
        this.asignarNuipEnEjecucion = false;
        this.rangoDao = null;
    }
    
    /**
     * Retorna el mensaje generado al realizar el proceso de asignación de nuip.
     * @return {@link #msgResultado}.
     */
    public String getMsgResultado() {
        return this.msgResultado;
    }
    
    /**
     * <p>Retorna un objeto de la clase {@link CtrlAsignarNUIP} con el cual se 
     * realiza la asignación de nuips automática.</p>
     * <p>Si el objeto {@link #asignarNuip} es nulo, crea uno nuevo.</p>
     * 
     * <p>
     * Modificación:
     * <ul>
     * <li>Se cambió el orden de los modificadores para que se ajusten a las
     * especificaciones de Java.</li>
     * </ul>
     * 2017-12-04
     * <br>
     * José Polo.
     * 
     * @return objeto de la clase {@link CtrlAsignarNUIP}.
     */
    public static synchronized CtrlAsignarNUIP getAsignacionNuip() {
        if (asignarNuip == null) {
            asignarNuip = new CtrlAsignarNUIP();
        }
        
        return asignarNuip;
    }
    
    /**
     * Metodo que obtiene el NUIP a asignar, validando su existencia en SIRC
     * <p>Creado por: Cesar Cañas (2019-08-20)</p>
     * @param oficina oficina que hace la petición
     * @param locale Parámetro de internacionalización del lenguaje
     * @param listaNuipSirc
     * @param usr usuario que realiza el proceso
     * @return Nuip asignado por el sistema
     */
    public synchronized BigInteger asignarNuip(Oficina oficina, Locale locale, List<BigInteger> listaNuipSirc, String usr) {
        LOG.log(Level.INFO, "Asignar NUIP - consultar NUIP inicio  {0}", usr);
        long inicio = System.currentTimeMillis();
        
        //Espera hasta que otro hilo ejecutando el código notifique la terminación del proceso
        LOG.log(Level.INFO, "Asignar NUIP - Esperar a que otro proceso termine inicio {0}", usr);
        while (asignarNuipEnEjecucion != null && asignarNuipEnEjecucion) {
            try {
                LOG.log(
                        Level.CONFIG, 
                        "{0} -- {1}", 
                        new Object[]{
                            rango.getCodOficina().getCodOficina(), 
                            rango.getUltimoNUIPUtilizado().toString()
                        }
                );
                wait();
            } catch (InterruptedException e) {
                LOG.log(Level.SEVERE, "", e);
            }
        }
        LOG.log(Level.INFO, "Asignar NUIP - Esperar a que otro proceso termine fin  {0}", usr);
        usuario = usr;
        asignarNuipEnEjecucion = Boolean.TRUE;
        
        JpaGenericController<Rcn> daoRCN = new JpaGenericController<>();
        //Configuración inicial de consulta de nuip en SIRC.
        ConsultaClienteSrcwService consultorSirc = new ConsultaClienteSrcwService();
        
        BigInteger nuevoNuip = null;
        Boolean nuipPorSeleccionar;
        
        Boolean nuipEnUso;
        BigInteger ultimoNuip;
        Rcn rcn;
        
        do {
            try {
                this.validarRangoUsar(oficina, locale);
                
                if (this.rango != null) {
                    nuipEnUso = true;
                    nuevoNuip = this.rango.getUltimoNUIPUtilizado();
                    ultimoNuip = nuevoNuip;
                    
                    LOG.log(Level.INFO, "Se Nuip en Uso.");
                    long inicioSerialExiste = System.currentTimeMillis();
                    
                    do {
                        //Valida que la búsqueda de nuip realizada se encuentre en el rango actualmente recuperado
                        if (ultimoNuip.compareTo(this.rango.getValorFinal()) > 0) {
                            Boolean rangoModificado = this.cerrarRango(this.rango);
                            
                            //Recupera el nuevo rango a usar
                            if (rangoModificado) {
                                this.validarRangoUsar(oficina, locale);
                                
                                if (this.rango != null) {
                                    ultimoNuip = this.rango.getUltimoNUIPUtilizado();
                                } else {
                                    LOG.log(Level.INFO, "Asignar NUIP - consultar NUIP fin 1 {0}", usuario);
                                    return null;
                                }
                            }
                        }
                        
                        //Se valida si el nuip ya es usado en rcn
                        rcn = daoRCN.find(
                                "Rcn.findByNumeroDocIdentidadInscrito", 
                                new String[] {"numeroDocIdentidadInscrito"}, 
                                ultimoNuip.toString()
                        );
                        
                        nuipEnUso = rcn != null;
                        
                        if (!nuipEnUso) {
                            //Consulta de Nuip en SIRC
                            consultorSirc.setNuip(ultimoNuip.toString());
                            LOG.log(Level.INFO, "Asignar NUIPl -  consultar en SIRC inicio  {0}", usuario);
                            nuipEnUso = consultorSirc.consultarEnSirc(TipoRegistros.NACIMIENTO.getTipo());
                            LOG.log(Level.INFO, "Asignar NUIPl -  consultar en SIRC fin  {0}", usuario);
                        }
                        
                        //Agrega el Nuip encontrado en SIRC a una lista de nuips SIRC
                        if (nuipEnUso) {
                            LOG.log(Level.INFO, "Asignar NUIP - " + usuario + " - " + ultimoNuip, " en uso, se actualiza el ultimo utilizado");
                            //Si el nuip esta en uso en SRCW o SIRC, debe ser marcado como último usado en el rango.
                            this.rango.setUltimoNUIPUtilizado(ultimoNuip);
                            this.editarRangoNuip(this.rango);
                            
                            listaNuipSirc.add(ultimoNuip);
                            ultimoNuip = ultimoNuip.add(BigInteger.valueOf(1));
                        }
                    } while (nuipEnUso);
                    
                    long finSerialExiste = System.currentTimeMillis();
                    LOG.log(Level.INFO, "La validaci\u00f3n del Nuip Tardo {0} ms.", finSerialExiste - inicioSerialExiste);
                    
                    nuevoNuip = ultimoNuip;
                    this.rango.setUltimoNUIPUtilizado(nuevoNuip);
                }
                
                nuipPorSeleccionar = Boolean.FALSE;
            } catch (Exception e) {
                LOG.log(Level.SEVERE, "", e);
                nuipPorSeleccionar = Boolean.FALSE;
                nuevoNuip = null;
            } finally {
                ultimoNuip = null;
            }
        } while(nuipPorSeleccionar);
        
        daoRCN = null;
        consultorSirc = null;
        nuipEnUso = null;
        ultimoNuip = null;
        rcn = null;
        nuipPorSeleccionar = null;
        
        long fin = System.currentTimeMillis();
        
        LOG.log(Level.INFO, "Asignar NUIP - consultar NUIP fin 2 {0} en {1} ms. Se retorna el nuip {2}", new Object[]{usuario, fin - inicio, nuevoNuip});
        
        return nuevoNuip;
    }
    /**
     * <p>Realiza el proceso de asignación automático de un nuip. Si no se encuentra 
     * un rango de nuips disponible para una oficina, se retorna null.</p>
     * 
     * <p>Modificacion (2019-08-20): Cesar Cañas</p>
     * <p>Se cambió el acceso del método a privado, y el nombre del método de asignarNuip -> getNuevoNuip,
     * para ser invocado por el método asignarNuip</p>
     * 
     * <p>Modificación: se renombra a validarRagoUsar el método y se cambia a void.</p>
     * <p>Leonardo Reyes - 2020-01-22.</p>
     * 
     * @param oficina objeto de la clase {@link co.gov.rnec.srcw.model.Oficina Oficina} 
     *                con los datos de la oficina a la cual pertenece el usuario.
     * @param locale archivo de internacionalización del lenguaje.
     */
    private void validarRangoUsar (Oficina oficina, Locale locale) {
        this.buscarRango(oficina);

        if (rango != null) {
            if (RANGO_ESTADO_EN_USO != null && rango.getEstadoRango() != null 
                    && !RANGO_ESTADO_EN_USO.toUpperCase().equals(rango.getEstadoRango().toUpperCase())) {
                rango.setEstadoRango(RANGO_ESTADO_EN_USO);
            }
            
            if (rango.getUltimoNUIPUtilizado() == null || rango.getUltimoNUIPUtilizado().longValue() <= 0) {
                rango.setUltimoNUIPUtilizado(rango.getValorInicial());
            } else {
                rango.setUltimoNUIPUtilizado(rango.getUltimoNUIPUtilizado().add(new BigInteger("1")));
            }
            
            if (rango.getUltimoNUIPUtilizado().compareTo(rango.getValorFinal()) >= 0) {
                rango.setEstadoRango(RANGO_ESTADO_CERRADO);
                rango.setConceptoCierre(RANGO_CONCEPTO_CIERRE_POR_USO);
            }
        } else {
            ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", locale);
            
            MessageFormat formatter = new MessageFormat("");
            formatter.setLocale(locale);
            formatter.applyPattern(mensajesError.getString("asignacion.nuip.sinrango"));
            
            msgResultado = formatter.format(new String[] {oficina.getCodOficina()});
        }
    }
    
    /**
     * <p>Busca el rango de nuips a usar por una oficina en la asignación automática de un nuip.</p>
     * <p>El rango seleccionado es bloqueado para evitar realizar operaciones sobre él.</p>
     * 
     * <p>Modificación: se reestructura el método y se cambia a void.</p>
     * <p>Leonardo Reyes - 2020-01-22.</p>
     * 
     * @param oficina objeto de la clase {@link co.gov.rnec.srcw.model.Oficina Oficina} 
     *                con los datos de la oficina a la cual pertenece el usuario.
     */
    private void buscarRango(Oficina oficina) {
        rango = null;
        Query query;
        List<RangosNUIP> results;
        
        try {
            if (this.rangoDao == null) {
                this.rangoDao = new JpaGenericController<>(RangosNUIP.class);
            }

            if (em == null || !em.isOpen()) {
                em = rangoDao.getEntityManager();
            }

            query = em.createNamedQuery("RangosNUIP.findByOficinaEstadoFchAdjuAdjudicacionFchTransferencia");
            query.setParameter("codOficina", oficina.getCodOficina());
            query.setParameter("estadoRango", RANGO_ESTADO_EN_USO);

            results = query.getResultList();

            //Si no hay rango en uso, se busca uno disponible
            //Falta cambiar el estado del rango, de DISPONIBLE a EN USO
            if (results == null || results.isEmpty()) {
                query = em.createNamedQuery("RangosNUIP.findByOficinaEstadoFchAdjuAdjudicacionFchTransferencia");
                query.setParameter("codOficina", oficina.getCodOficina());
                query.setParameter("estadoRango", RANGO_ESTADO_DISPONIBLE);
                
                results = query.getResultList();
            }
            
            //se bloquea el rango
            if (results != null && !results.isEmpty()) {
                rango = results.get(0);
                
                try {
                    em.lock(rango, LockModeType.PESSIMISTIC_READ);
                    em.lock(rango, LockModeType.PESSIMISTIC_WRITE);
                } catch (TransactionRequiredException e) {
                }
            }
        } finally {
            query = null;
            results = null;
        }
    }
    
    /**
     * <p>Finaliza y libera a otros hilos el proceso de asignación de nuip.</p>
     * 
     * <p>Si el parámetro <i>procesoExitoso</i> es <b>true</b> se aplican los 
     * cambios en el rango, en caso contrario se deshacen los cambios efectuados 
     * en el rango.<p>
     * 
     * @param procesoExitoso indica si el proceso de asignación se realizó de forma exitosa (true) o no (false).
     */
    public synchronized void terminar(boolean procesoExitoso) {
        LOG.log(Level.INFO, "Asignar NUIP - grabar inicio  {0}", usuario);
        if (rango == null && procesoExitoso) {
            LOG.log(Level.SEVERE, "Asignar NUIP -  El rango se ha eliminado antes de actualizar. {0}", usuario);
        } else if(rango != null && !procesoExitoso) {
            LOG.log(
                    Level.SEVERE, 
                    "Asignar NUIP - Existe el rango {0} -- {1}, pero el proceso no fue exitoso. {2}", 
                    new Object[]{
                        rango.getCodOficina().getCodOficina(), 
                        rango.getUltimoNUIPUtilizado().toString(),
                        usuario
                    }
            );
        }
        
        if (rango != null && procesoExitoso) {
            try {
                rangoDao.edit(rango, rango.getIdRangosNUIP());
            } catch (NonexistentEntityException ex) {
                LOG.log(Level.SEVERE, "Asignar NUIP -  Terminar - NonexistentEntityException", ex);
            } catch (Exception ex) {
                LOG.log(Level.SEVERE, "Asignar NUIP -  Terminar - Exception", ex);
            }
        }
        
        if (em != null && em.isOpen()) {
            em.close();
            em = null;
        }
        
        //rangoDao = null;
        //validacionesDao = null;
        rango = null;
        asignarNuipEnEjecucion = Boolean.FALSE;
        
        LOG.log(Level.INFO, "Asignar NUIP - grabar fin  {0}", usuario);
        this.notify();
    }

    /**
     * Modifica el valor usable del rango seleccionado al valor final del rango
     * @param rangoNuip
     * Rango a modificar
     * @return verdadero si la operación se logra satisfactoriamente
     */
    private Boolean cerrarRango(RangosNUIP rangoNuip) {
        //Cerrar el rango en uso
        rangoNuip.setUltimoNUIPUtilizado(rangoNuip.getValorFinal());
        rangoNuip.setEstadoRango(RANGO_ESTADO_CERRADO);
        return this.editarRangoNuip(rangoNuip);
    }

    /**
     * Retorna un objeto Map cuya llave es el valor incial del rango de nuips usados 
     * en sirc y el valor es valor final del rango
     * @param listaNuipSirc
     * listado de rangos SIRC
     * @return objeto que representa los rangos usados en SIRC
     */
    public Map<BigInteger, BigInteger> getListaRangosNuipEnSirc(List<BigInteger> listaNuipSirc) {
        final Map<BigInteger, BigInteger> listadoRangos = new HashMap<>();
        
        listaNuipSirc.sort(new Comparator<BigInteger>() {
            @Override
            public int compare(BigInteger nuipSiguiente, BigInteger nuipAnterior) {
                return nuipSiguiente.compareTo(nuipAnterior);
            }
        });
        
        if(listaNuipSirc != null && !listaNuipSirc.isEmpty()){
            final BigInteger nuipInic = listaNuipSirc.get(0);
            final BigInteger nuipFin = listaNuipSirc.size() > 1 ? listaNuipSirc.get(1) : listaNuipSirc.get(0);
            listadoRangos.put(nuipInic, nuipFin);

            listaNuipSirc.forEach(new Consumer<BigInteger>(){
                BigInteger nuipInicial = nuipInic;

                @Override
                public void accept(BigInteger nuip){
                    if(nuip.subtract(listadoRangos.get(nuipInicial)).compareTo(BigInteger.ONE) == 1){
                        nuipInicial = nuip;   
                    }
                    listadoRangos.put(nuipInicial, nuip);
                }
            });    
        }
        return listadoRangos;
    }

    /**
     * Edita un rango de nuips.
     * 
     * @param rangoNuip rango a modificar.
     * 
     * @return {@code true} si el rango fue modificado.
     */
    private Boolean editarRangoNuip(RangosNUIP rangoNuip) {
        boolean modificado = false;
        RangosNUIP rangoModificado;
        
        try {
            rangoModificado = this.rangoDao.edit(rangoNuip);
            modificado = rangoModificado != null;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
        } finally {
            rangoModificado = null;
        }
        
        return modificado;
    }
}
