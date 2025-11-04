package co.gov.rnec.srcw.business.sirc;

import java.io.File;
import java.text.ParseException;
import java.util.logging.Logger;

import javax.persistence.EntityManager;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import java.util.logging.Level;


/**
 * <p>
 * Esta clase implementa la tarea programada asociada al caso de uso
 * Actualizar desde SIRC.
 * <br>
 * Se encarga de leer los archivos del directorio dado y efectuar la creación
 * o actualización de los registros.
 * </p>
 * @author ejfdelgado
 */
public class ActualizarDesdeSIRC implements Job {

    /**
     * Contiene la instancia del manejador de registros de log
     */
    private Logger log = Logger.getLogger("ActualizarDesdeSIRC");

    /**
     * Se encarga de listar los archivos del directorio dado
     * y procesa cada archivo por medio de {@link ActualizarDesdeSIRCFileHandler} 
     */
    @Override
    public void execute(JobExecutionContext arg0) throws JobExecutionException {
        
        String path = null;
        String codificacionArchivos;
        Integer registrosPorTransaccion;
        String archProcesado;
        String archNoProcesado;
        String separador;
        
        path = (String) arg0.getJobDetail().getJobDataMap().get("directorioMORPHO");
        codificacionArchivos = (String) arg0.getJobDetail().getJobDataMap().get("codificacionArchivos");
        registrosPorTransaccion = (Integer) arg0.getJobDetail().getJobDataMap().get("registrosPorTransaccion");
        archProcesado = (String) arg0.getJobDetail().getJobDataMap().get("archProcesado");
        archNoProcesado = (String) arg0.getJobDetail().getJobDataMap().get("archNoProcesado");
        separador = (String) arg0.getJobDetail().getJobDataMap().get("separador");
        
        if (path == null) {
            log.warning("Se debe enviar el parAmetro directorioMORPHO");
            return;
        }
        if (codificacionArchivos == null) {
            log.warning("Se debe enviar el parAmetro codificacionArchivos");
            return;
        }
        if (registrosPorTransaccion == null) {
            log.warning("Se debe enviar el parAmetro registrosPorTransaccion");
            return;
        }
        if (archProcesado == null) {
            log.warning("Se debe enviar el parAmetro archProcesado");
            return;
        }
        if (archNoProcesado == null) {
            log.warning("Se debe enviar el parAmetro archNoProcesado");
            return;
        }
        ActualizarDesdeSIRCPatterns.notProcessedSuffix = archNoProcesado;
        ActualizarDesdeSIRCPatterns.processedSuffix = archProcesado;
        
        EntityManager em;
        
        JpaGenericController<ActualizarDesdeSIRC> jpa;
        jpa = new JpaGenericController<ActualizarDesdeSIRC>(ActualizarDesdeSIRC.class);
        
        em = jpa.getEntityManager();//Este mEtodo retorna un nuevo EntityManager
        
        if (em == null) {
            log.warning("Error de configuraciOn; el mEtodo jpa.getEntityManager(); retornO null");
            return;
        }
        
        log.log(Level.INFO, "Actualizar desde SIRC usando la carpeta {0} comienza usando em: {1}", new Object[]{path, em});
        
        File folder = new File(path);
        File aFile;
        File[] listOfFiles = folder.listFiles(); 
        ActualizarDesdeSIRCFileDescriptor fileDescriptor;
        ActualizarDesdeSIRCFileHandler fileHandler;
        
        for (int i = 0; i < listOfFiles.length; i++)
        {
            aFile = listOfFiles[i];
            if (aFile.isFile() && !aFile.getName().endsWith("~")) 
            {
                try {
                    fileDescriptor = ActualizarDesdeSIRCPatterns.computeFileDescriptor(aFile.getName());
                    if (fileDescriptor != null) {
                        if (fileDescriptor.isProcessed == false) {
                            fileHandler = new ActualizarDesdeSIRCFileHandler(aFile, codificacionArchivos, fileDescriptor, em, registrosPorTransaccion, separador);
                            fileHandler.performCreateOrUpdate(em);
                        }
                    }
                } catch (ParseException e) {
                    //Edgar Delgado agregO esto el 15 de noviembre del 2013
                    aFile.renameTo(new File(aFile.getParent(), ActualizarDesdeSIRCPatterns.getNotProcessedName(aFile.getName())));
                    log.log(Level.SEVERE, null, e);
                }
            }
        }
        
        em.close();
        
        log.log(Level.INFO, "Actualizar desde SIRC usando la carpeta {0} termina", path);
    }
}
