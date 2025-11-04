package co.gov.rnec.srcw.business.sirc;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigInteger;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Logger;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.model.ArchivoActualizacionSIRC;
import co.gov.rnec.srcw.model.EventosProgramados;
import co.gov.rnec.srcw.modelreader.IntrospectionSerializable;
import java.util.logging.Level;

/**
 * <p>Esta clase se encarga de procesar un archivo desde SIRC.
 * Lee cada uno de los registros, los valida y los guarda en la
 * base de datos.</p>
 * @author ejfdelgado
 */
public class ActualizarDesdeSIRCFileHandler {

	/**
	 * Atributo que contiene TODOS los registros del archivo
	 */
	private List<IntrospectionSerializable> payload;
	/**
	 * Referencia al archivo que se va a procesar
	 */
	private File theFile;
	/**
	 * Define si todos los registros de un archivo están correctos.
	 * Es decir que si un solo registro está mal, este parámetro es falso.
	 */
	private boolean fileIsCorrect;
	/**
	 * Campo que referencia una instancia del manejador de logs
	 */
	private Logger log = Logger.getLogger("ActualizarDesdeSIRCFileHandler");
	/**
	 * Define el número de registros que se procesarán en una misma transacción
	 */
	private Integer registrosPorTransaccion;
	
    /**
     * Además de ser el método constructor, valida que todos los registros
     * que se encuentran en el archivo estén correctos.
     * En caso de que no estén correctos todos los registros, el archivo queda marcado
     * como no-correcto.
     * 
     * @param file Archivo a procesar
     * @param encoding Tipo de codificación de archivo, usualmente UTF-8
     * @param descriptor Descriptor del archivo que define la clase RCNNUIP, RCNNIP, RCM, RCD, o TI entre otras cosas.
     */
    public ActualizarDesdeSIRCFileHandler(File file, String encoding, ActualizarDesdeSIRCFileDescriptor descriptor, EntityManager em, Integer registrosPorTransaccion, String separador) {
        theFile = file;
        this.registrosPorTransaccion = registrosPorTransaccion;
        payload = new ArrayList<IntrospectionSerializable>();
        
        IntrospectionSerializable oInstance;
        
        fileIsCorrect = true;
        
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(new FileInputStream(theFile), encoding));
            String str;
            
            while ((str = in.readLine()) != null) {
                try {
                    if (str.replace("\t", "").replace("\r", "").replace(" ", "").length() > 0) {
                        oInstance = (IntrospectionSerializable) descriptor.fileType.classType.newInstance();
                        oInstance.load(str, em, separador);
                        payload.add(oInstance);
                    }
                } catch (InstantiationException e) {
                    log.log(Level.SEVERE, "ActualizarDesdeSIRCFileHandler", e);//Bug
                } catch (IllegalAccessException e) {
                    log.log(Level.SEVERE, "ActualizarDesdeSIRCFileHandler", e);//Bug
                } catch (IllegalArgumentException e) {
                    log.log(Level.SEVERE, "ActualizarDesdeSIRCFileHandler", e);//Bug
                } catch (ActualizarDesdeSIRCException e) {
                    log.log(Level.SEVERE, "ActualizarDesdeSIRCFileHandler", e);//Bug
                } catch (NoSuchFieldException e) {
                    log.log(Level.SEVERE, "ActualizarDesdeSIRCFileHandler", e);//Bug
                } catch (ParseException e) {
                    log.log(Level.SEVERE, "ActualizarDesdeSIRCFileHandler", e);//This is really because the file is wrong
                    fileIsCorrect = false;
                }
            }
            in.close();
        } catch (IOException e) {
            //IO Exception means can not read file, so, can not change name
            log.log(Level.SEVERE, "ActualizarDesdeSIRCFileHandler", e);
            fileIsCorrect = false;
        }
    }

    /**
     * Toma los registros leídos previamente y los persiste en la base de datos.
     * Tiene en cuenta que si el registro ya existía lo modifica, de lo contrario
     * lo crea, le asigna la última fecha de actualización o fecha de creación con la fecha actual
     * respectivamente.
     * Cuando termina actualiza o crea un reporte a través de {@link ArchivoActualizacionSIRC}.
     * Finalmente modifica el nombre del archivo agregándole antes de la extensión el texto (_procesado o _noprocesado)
     * 
     * @param em El Administrador de entidades.
     */
    public void performCreateOrUpdate(EntityManager em) {
        IntrospectionSerializable oldReg;
        Long total;
        Long creados, creadosTemp;
        Long actualizados, actualizadosTemp;
        total = 0L;
        creados = 0L;
        creadosTemp = 0L;
        actualizados = 0L;
        actualizadosTemp = 0L;
        boolean hayErrorPrevio;
        hayErrorPrevio = false;
        
        if (fileIsCorrect) {
            log.log(Level.INFO, "Procesando {0} registros, agrupando {1} por transacciOn", new Object[]{payload.size(), registrosPorTransaccion});
            
            for (IntrospectionSerializable reg : payload) {
                try {
                    if ((total % registrosPorTransaccion) == 0 || hayErrorPrevio) {
                        if (total == 0 || hayErrorPrevio) {
                            //Es la primera vez o acabo de hacer roll back
                            em.getTransaction().begin();
                            hayErrorPrevio = false;
                            total = 0L;//comienza a contar de nuevo el nUmero de registros por transaccion
                        } else {
                            em.getTransaction().commit();
                            actualizados+=actualizadosTemp;
                            actualizadosTemp = 0L;
                            creados+=creadosTemp;
                            creadosTemp = 0L;
                            em.getTransaction().begin();
                        }
                    }
                    oldReg = reg.searchOldEntity(em);	
                    if (oldReg != null) {
                        log.log(Level.INFO, "Actualizando {0}...", oldReg.getClass().getSimpleName());
                        reg.copy(oldReg);
                        oldReg.setFechaUltimaActualizacion(new Date());
                        em.persist(oldReg);
                        actualizadosTemp++;
                    } else {
                        log.log(Level.INFO, "Creando {0}...", reg.getClass().getSimpleName());
                        reg.setFechaCreacionRegistro(new Date());
                        em.persist(reg);//Create it
                        creadosTemp++;
                    }
                    total++;
                } catch (IllegalArgumentException e) {
                    log.log(Level.SEVERE, "performCreateOrUpdate", e);
                    em.getTransaction().rollback();
                    hayErrorPrevio = true;
                    creadosTemp = 0L;
                    actualizadosTemp = 0L;
                } catch (NoSuchFieldException e) {
                    log.log(Level.SEVERE, "performCreateOrUpdate", e);
                    em.getTransaction().rollback();
                    hayErrorPrevio = true;
                    creadosTemp = 0L;
                    actualizadosTemp = 0L;
                } catch (IllegalAccessException e) {
                    log.log(Level.SEVERE, "performCreateOrUpdate", e);
                    em.getTransaction().rollback();
                    hayErrorPrevio = true;
                    creadosTemp = 0L;
                    actualizadosTemp = 0L;
                }
            }//for
            if (!hayErrorPrevio) {
                try {
                    em.getTransaction().commit();
                    actualizados+=actualizadosTemp;
                    creados+=creadosTemp;
                } catch (Exception e) {
                    log.log(Level.SEVERE, "performCreateOrUpdate", e);
                    em.getTransaction().rollback();
                }
            }
        }//if correct		
        
        em.getTransaction().begin();
        try {
            Date ultimaEjecucion = new Date();
            ArchivoActualizacionSIRC register;
            
            register = new ArchivoActualizacionSIRC();
            register.setNombreArchProcesado(theFile.getName());
            
            Query q = em.createNamedQuery("ArchivoActualizacionSIRC.findByNombreArchProcesado");
            q.setParameter("nombreArchProcesado",theFile.getName());
            List<?> todoList = q.getResultList();
            if (todoList.size() > 0) {
                register = (ArchivoActualizacionSIRC) todoList.get(0);
            }
            
            register.setNumRegArchivo(new BigInteger(""+payload.size()));
            register.setNumRegCreado(new BigInteger(""+creados));
            register.setNumRegActualizado(new BigInteger(""+actualizados));
            register.setFechaEjecucionActualizacion(ultimaEjecucion);
            em.persist(register);
            
            //Edgar Delgado agregO esto el 15 de noviembre del 2013
            try {
                EventosProgramados ev = null;
                String eventoCodigo = PropertyGetter.getConfigProperty("evento.ejecutar.actualizarSirc");
                Query q2 = em.createNamedQuery("EventosProgramados.findByCodigo");
                q2.setParameter("codigo",eventoCodigo);
                List<?> todoList2 = q2.getResultList();
                if (todoList2.size() > 0) {
                    ev = (EventosProgramados) todoList2.get(0);
                    ev.setUltimaEjecucion(ultimaEjecucion);
                    em.persist(ev);
                }
            } catch (Exception e) {
                log.log(Level.SEVERE, "performCreateOrUpdate", e);
            }
            
            em.getTransaction().commit();
        } catch (Exception e) {
            log.log(Level.SEVERE, "performCreateOrUpdate", e);
            em.getTransaction().rollback();
        }
        
        //Now it can rename the file
        if (fileIsCorrect) {
            theFile.renameTo(new File(theFile.getParent(), ActualizarDesdeSIRCPatterns.getProcessedName(theFile.getName())));
        } else {
            theFile.renameTo(new File(theFile.getParent(), ActualizarDesdeSIRCPatterns.getNotProcessedName(theFile.getName())));
        }
    }
}
