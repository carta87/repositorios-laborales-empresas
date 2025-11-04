package co.gov.rnec.srcw.utilities;

import java.io.File;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.CronScheduleBuilder;
import org.quartz.JobDataMap;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.impl.StdSchedulerFactory;

import co.gov.rnec.srcw.business.consultas.CtrlArchivosRecaudos;
import co.gov.rnec.srcw.business.defuncion.CtrlCotejo;
import co.gov.rnec.srcw.business.sirc.ActualizarDesdeSIRC;
import co.gov.rnec.srcw.business.sirc.ActualizarDesdeSIRCException;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.eventos.IrgUdapvJob;
import co.gov.rnec.srcw.eventos.VinculacionEstadoReenvioJob;
import co.gov.rnec.srcw.eventos.VinculacionReporteJob;
import co.gov.rnec.srcw.firmacertificadodigital.CtrlGenerarGed;
import co.gov.rnec.srcw.model.EventosProgramados;
import co.gov.rnec.srcw.utilities.tareas.InterfazIRGJob;
import org.quartz.JobExecutionContext;
import org.quartz.JobKey;
import org.quartz.Trigger.TriggerState;
import org.quartz.impl.matchers.GroupMatcher;

/**
 * Clase encargada de programar los eventos automáticos del sistema.
 */
public class TareaProgramada {
    private final static Logger LOG = Logger.getLogger(TareaProgramada.class.getName());
    
    /**
     * Programador de tareas automáticas.
     */
    private static Scheduler scheduler = null;
    /**
     * Listado de tareas programadas del sistema.
     */
    public static Map<String, EventosProgramados> schedulermap = new HashMap<String, EventosProgramados>();
    
    private static final String EVENTO_VINCULACION_CONSULTA_REENVIO = PropertyGetter.getConfigProperty("EVENTO_VINCULACION_CONSULTA_REENVIO");
    private static final String EVENTO_VINCULACION_REPORTE = PropertyGetter.getConfigProperty("EVENTO_VINCULACION_REPORTE");
    
    /** Código evento 1 interfaz IRG oficinas UDAPV. */
    private static final String EVENTO_IRG_UDAPV_1 = PropertyGetter.getConfigProperty("EVENTO_IRG_UDAPV_1");
    /** Código evento 2 interfaz IRG oficinas UDAPV. */
    private static final String EVENTO_IRG_UDAPV_2 = PropertyGetter.getConfigProperty("EVENTO_IRG_UDAPV_2");
    /** Código evento 3 interfaz IRG oficinas UDAPV. */
    private static final String EVENTO_IRG_UDAPV_3 = PropertyGetter.getConfigProperty("EVENTO_IRG_UDAPV_3");
    /** Código evento 4 interfaz IRG oficinas UDAPV. */
    private static final String EVENTO_IRG_UDAPV_4 = PropertyGetter.getConfigProperty("EVENTO_IRG_UDAPV_4");
    
    /**
     * Prepara el programador para que se puedan agregar tareas.
     *
     */
    public static void iniciar() {
        LOG.info("Valida configuracion scheduler");
        if (scheduler == null) {
            LOG.info("Inicia programación de eventos");
            
            JpaGenericController<EventosProgramados> jpa;
            List<EventosProgramados> eventos;
            
            try {
                scheduler = StdSchedulerFactory.getDefaultScheduler();
                scheduler.start();
                
                jpa = new JpaGenericController<>(EventosProgramados.class);
                eventos = jpa.findEntities();

                for (EventosProgramados evento: eventos) {
                    schedulermap.put(evento.getCodigo(), evento);
                }
            } catch (SchedulerException e) {
                LOG.log(Level.SEVERE, null, e);
            } finally {
                eventos = null;
                jpa = null;
            }
        }
    }
    /**
     * Realiza la programación de los eventos programados quartz
     * 
     * @param rutaBase
     *        ruta base del sistema.
     */
    public static void programarEventos(String rutaBase) {
        iniciar();
        
//        programarEvento(VinculacionEstadoReenvioJob.class, EVENTO_VINCULACION_CONSULTA_REENVIO, rutaBase);
//        programarEvento(VinculacionReporteJob.class, EVENTO_VINCULACION_REPORTE, rutaBase);
//        programarEvento(IrgUdapvJob.class, EVENTO_IRG_UDAPV_1, rutaBase);
//        programarEvento(IrgUdapvJob.class, EVENTO_IRG_UDAPV_2, rutaBase);
//        programarEvento(IrgUdapvJob.class, EVENTO_IRG_UDAPV_3, rutaBase);
//        programarEvento(IrgUdapvJob.class, EVENTO_IRG_UDAPV_4, rutaBase);
    }

    /**
     * Programa la tarea de actualización de registros a partir ded archivos de
     * texto plano. Está diréctamente asociado con el caso de uso Actualizar
     * desde SIRC.
     *
     * @param directorio Directorio de donde se van a leer los archivos a
     * actualizar
     * @param codificacion Codificación para leer los archivos de texto plano.
     * e.g. UTF8
     * @param grupos El máximo numero de registros que se procesarán en una
     * misma transacción
     * @param separador Es el símbolo que separa los valores en los archivos de
     * texto plano. e.g. ;
     * @param archProcesado
     * @param archNoProcesado
     * @deprecated 
     *
     */
    @Deprecated
    public static void iniciarActualizarDesdeSIRC(String directorio, String codificacion, String grupos, String separador, String archProcesado, String archNoProcesado) {
//        try {
//            iniciar();
//
//            String evento = PropertyGetter.getConfigProperty("evento.ejecutar.actualizarSirc");
//
//            EventosProgramados ev;
//            ev = schedulermap.get(evento);
//
//            if (ev == null) {
//                throw new ActualizarDesdeSIRCException("Mala configuraciOn: falta un registro en la tabla eventosProgramados con llave primaria " + evento);
//            }
//            if (grupos == null) {
//                throw new ActualizarDesdeSIRCException("Mala configuraciOn: falta el atributo ACTUALIZAR_SIRC.GRUPOS");
//            }
//            if (directorio == null) {
//                throw new ActualizarDesdeSIRCException("Mala configuraciOn: La propiedad ACTUALIZAR_SIRC.CARPETA no es un directorio!");
//            }
//            if (codificacion == null) {
//                throw new ActualizarDesdeSIRCException("Mala configuraciOn: falta el atributo ACTUALIZAR_SIRC.CODIFICACION");
//            }
//            if (archProcesado == null) {
//                throw new ActualizarDesdeSIRCException("Mala configuraciOn: falta el atributo EXTENCION_ARCHIVO_PROCESADO");
//            }
//            if (archNoProcesado == null) {
//                throw new ActualizarDesdeSIRCException("Mala configuraciOn: falta el atributo EXTENCION_ARCHIVO_NOPROCESADO");
//            }
//            if (separador == null) {
//                throw new ActualizarDesdeSIRCException("Mala configuraciOn: falta el atributo ACTUALIZAR_SIRC.SEPARADOR");
//            }
//            separador = separador.trim();
//            if (separador.length() == 0) {
//                throw new ActualizarDesdeSIRCException("Mala configuraciOn: El atributo ACTUALIZAR_SIRC.SEPARADOR debe ser un caraacter vAlido");
//            }
//            Integer gruposInt = new Integer(grupos);
//            File testFolder;
//            testFolder = new File(directorio);
//
//            if (!testFolder.exists() || !testFolder.isDirectory()) {
//                throw new Exception("Mala configuraciOn: La propiedad ACTUALIZAR_SIRC.CARPETA no es un directorio!");
//            }
//
//            JobDataMap data2 = new JobDataMap();
//            data2.put("directorioMORPHO", directorio);
//            data2.put("codificacionArchivos", codificacion);
//            data2.put("registrosPorTransaccion", gruposInt);
//            data2.put("archProcesado", archProcesado);
//            data2.put("archNoProcesado", archNoProcesado);
//            data2.put("separador", separador);
//
//            JobDetail job2 = JobBuilder.newJob(ActualizarDesdeSIRC.class)
//                    .withIdentity("j" + ev.getNombreEvento(), ev.getGrupoEvento()).setJobData(data2)
//                    .build();
//
//            Date hhmm = ev.getHoraMinuto();
//            Calendar calendar = GregorianCalendar.getInstance(); // creates a new calendar instance
//            calendar.setTime(hhmm);// assigns calendar to given date
//
//            Logger.getLogger("TareaProgramada").log(Level.INFO, "Programmin to run at hh:{0} and mm:{1}", new Object[]{calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE)});
//
//            Trigger trigger2 = TriggerBuilder.newTrigger()
//                    .withIdentity("t" + ev.getNombreEvento(), ev.getGrupoEvento())
//                    .withSchedule(CronScheduleBuilder.dailyAtHourAndMinute(calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE))).startNow().build();
//
//            // Tell quartz to schedule the job using our second trigger
//            scheduler.scheduleJob(job2, trigger2);
//        } catch (Exception ex) {
//            LOG.log(Level.SEVERE, null, ex);
//        }
    }

    /**
     * <p>
     * Iniciar proceso automático de reporte de facturación.</p>
     *
     * @param rutaPrograma
     */
    public static void iniciarReporteFacturacion(String rutaPrograma) {
        /*try {
            iniciar();

            iniciar();

            String evento = PropertyGetter.getConfigProperty("evento.ejecutar.reporteFacturacion");

            EventosProgramados ev;
            ev = schedulermap.get(evento);

            JobDataMap data = new JobDataMap();
            data.put("rutaPrograma", rutaPrograma);
            JobDetail job = JobBuilder.newJob(CtrlReporteFacturacion.class)
                    .withIdentity("j" + ev.getNombreEvento(), ev.getGrupoEvento()).setJobData(data)
                    .build();

            Date hhmm = ev.getHoraMinuto();
            Calendar calendar = GregorianCalendar.getInstance(); // creates a new calendar instance
            calendar.setTime(hhmm);// assigns calendar to given date

            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity("t" + ev.getNombreEvento(), ev.getGrupoEvento())
                    .withSchedule(CronScheduleBuilder.monthlyOnDayAndHourAndMinute(ev.getEjecucion(), calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE))).startNow().build();

            // Tell quartz to schedule the job using our trigger
            scheduler.scheduleJob(job, trigger);
        } catch (SchedulerException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }*/
    }

    /**
     * <p>
     * Detener el programador de tareas.</p>
     */
    public static void detener() {
        try {
            scheduler.shutdown();
            LOG.log(Level.INFO, "A detener programador");
        } catch (SchedulerException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
    }

    /**
     * <p>
     * Iniciar proceso automático de consulta en lote.</p>
     * @deprecated servicio no disponible ni usado.
     */
    @Deprecated
    public static void iniciarConsultaEnLote() {
        /*
        try {
            iniciar();

            String evento = PropertyGetter.getConfigProperty("evento.ejecutar.consulta.en.lote");

            EventosProgramados ev;
            ev = schedulermap.get(evento);

            JobDetail job = JobBuilder.newJob(CtrlAdmConsultaLote.class)
                    .withIdentity("j" + ev.getNombreEvento(), ev.getGrupoEvento())
                    .build();

            Date hhmm = ev.getHoraMinuto();
            Calendar calendar = GregorianCalendar.getInstance(); // creates a new calendar instance
            calendar.setTime(hhmm);// assigns calendar to given date

            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity("t" + ev.getNombreEvento(), ev.getGrupoEvento())
                    .withSchedule(CronScheduleBuilder.cronSchedule(ev.getExpresion())).startNow().build();
            // Tell quartz to schedule the job using our trigger
            scheduler.scheduleJob(job, trigger);
        } catch (SchedulerException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
        */
    }

    /**
     * <p>
     * Iniciar proceso automático de consulta en lote.</p>
     *  
     */
    public static void iniciarCotejoRd() {
        
        try {
            iniciar();

            String evento = PropertyGetter.getConfigProperty("evento.ejecutar.corejord");

            EventosProgramados ev;
            ev = schedulermap.get(evento);

            JobDetail job = JobBuilder.newJob(CtrlCotejo.class)
                    .withIdentity("j" + ev.getNombreEvento(), ev.getGrupoEvento())
                    .build();

            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity("t" + ev.getNombreEvento(), ev.getGrupoEvento())
                    .withSchedule(CronScheduleBuilder.cronSchedule(ev.getExpresion())).startNow().build();
            // Tell quartz to schedule the job using our trigger
            scheduler.scheduleJob(job, trigger);
        } catch (SchedulerException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
        
    }

    /**
     * ejecuta de forma periódica la generación de los archivos de registro
     * civil con destino a recaudos
     *
     * Fecha Creación: 26/02/2016
     */
    public static void iniciarReporteRecaudos() {
        LOG.info("Inicia programación de Archivos Recaudos");
        try {
            iniciar();

            String evento = PropertyGetter.getConfigProperty("evento.ejecutar.archivos.recaudos");

            EventosProgramados ev;
            ev = schedulermap.get(evento);

            JobDetail job = JobBuilder.newJob(CtrlArchivosRecaudos.class)
                    .withIdentity("j" + ev.getNombreEvento(), ev.getGrupoEvento())
                    .build();

            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity("t" + ev.getNombreEvento(), ev.getGrupoEvento())
                    .withSchedule(CronScheduleBuilder.cronSchedule(ev.getExpresion())).startNow().build();
            // Tell quartz to schedule the job using our trigger
            scheduler.scheduleJob(job, trigger);
        } catch (SchedulerException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
        LOG.info("Finaliza programación de Archivos Recaudos");
    }

    /**
     * ejecuta de forma periódica la generación de los archivos de registro
     * civil con destino a recaudos
     *
     * Fecha Creación: 26/02/2016
     */
    public static void iniciarReporteRecaudosDiario() {
        LOG.info("Inicia programación de Archivos Recaudos Diario");
        try {
            iniciar();

            String evento = PropertyGetter.getConfigProperty("evento.ejecutar.archivos.recaudos.diario");
            EventosProgramados ev;
            ev = schedulermap.get(evento);

            JobDetail job = JobBuilder.newJob(CtrlArchivosRecaudos.class)
                    .withIdentity("j" + ev.getNombreEvento(), ev.getGrupoEvento())
                    .build();

            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity("t" + ev.getNombreEvento(), ev.getGrupoEvento())
                    .withSchedule(CronScheduleBuilder.cronSchedule(ev.getExpresion())).startNow().build();
            // Tell quartz to schedule the job using our trigger
            scheduler.scheduleJob(job, trigger);
        } catch (SchedulerException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
        LOG.info("Finalina programación de Archivos Recaudos Diario");
    }

    /**
     * <p>
     * Iniciar proceso automático de generación de paquetes para la GED.</p>
     * 
     * Leonardo Herrera Rojas - 05-03-2018
     * 
     */
    public static void iniciarGeneracionGed() {
        LOG.info("Inicia programación de GED");
        try {
            iniciar();

            String evento = PropertyGetter.getConfigProperty("evento.ejecutar.ged");

            EventosProgramados ev;
            ev = schedulermap.get(evento);

            JobDetail job = JobBuilder.newJob(CtrlGenerarGed.class)
                    .withIdentity("j" + ev.getNombreEvento(), ev.getGrupoEvento())
                    .build();

            LOG.log(Level.INFO, "Programaci\u00f3n de GED: {0}", ev.getExpresion());
            
            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity("t" + ev.getNombreEvento(), ev.getGrupoEvento())
                    .withSchedule(CronScheduleBuilder.cronSchedule(ev.getExpresion())).startNow().build();
            // Tell quartz to schedule the job using our trigger
            scheduler.scheduleJob(job, trigger);
        } catch (SchedulerException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
        LOG.info("Finalina programación de GED");

        //LOG.log(Level.INFO, getPrintJobs());
    }
    
    // Ajustes por HU-67 Nitolo Inicia
    /**
     * <p>
     *Metodo que reprograma el evento despues de que ha sido 
     * actualizada la expresion en BD del evento programado</p>
     * 
     * Harold Andres Alzate Betancur - 16-01-2023
     * 
     * @param codEvento, código del evento
     */
    public static void reprogramarEvento(String codEvento) {
        LOG.info("Inicia reprogramación de evento código "+ codEvento);
        try {
            EventosProgramados ev;
            JpaGenericController<EventosProgramados> jpaEve = new JpaGenericController<EventosProgramados>(EventosProgramados.class);
            ev = jpaEve.find("EventosProgramados.findByCodigo",
                new String[]{"codigo"}, codEvento);
            
            schedulermap.remove(codEvento);
            schedulermap.put(ev.getCodigo(), ev);
            
            JobKey jk = new JobKey("j" + ev.getNombreEvento(), ev.getGrupoEvento());
            if(scheduler.checkExists(jk)){
                scheduler.deleteJob(jk);
            }
            JobDetail job = JobBuilder.newJob(CtrlGenerarGed.class)
                    .withIdentity("j" + ev.getNombreEvento(), ev.getGrupoEvento())
                    .build();
            
            LOG.log(Level.INFO, "Programaci\u00f3n de GED: {0}", ev.getExpresion());
            
            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity("t" + ev.getNombreEvento(), ev.getGrupoEvento())
                    .withSchedule(CronScheduleBuilder.cronSchedule(ev.getExpresion())).startNow().build();
            
            // Tell quartz to schedule the job using our trigger
            scheduler.scheduleJob(job, trigger);
        } catch (SchedulerException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
        LOG.info("Finaliza reprogramación de evento código "+ codEvento);
        LOG.log(Level.INFO, getPrintJobs());
    }
    
    /**
     * <p>
     * Metodo que verifica si la tarea que se desea reprogramar
     * esta en ejecucion</p>
     * 
     * Harold Andres Alzate Betancur - 16-01-2023
     * 
     * @param nombreEvento, nombre del evento
     * 
     * @param grupoEvento, grupo del evento
     * 
     * @return true si la tarea esta en ejecucion, false, si no
     */
    public static boolean verificarEjecucionTareasEvento(String nombreEvento, String grupoEvento) {
        boolean tareaEjecutandose = false;
        try {
            JobKey jk = new JobKey("j" + nombreEvento, grupoEvento);
            List<JobExecutionContext> list = scheduler.getCurrentlyExecutingJobs();
            for (JobExecutionContext jobExecutionContext : list) {
                if(jobExecutionContext.getJobDetail().getKey().equals(jk)){
                    tareaEjecutandose = true;
                    break;
                }
            }
        } catch (SchedulerException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
        return tareaEjecutandose;
    }
    
    /**
     * <p>
     * Metodo que verifica si quartz esta en ejecucion</p>
     * 
     * Harold Andres Alzate Betancur - 14-02-2023
     * 
     * @return true si quartz esta en ejecucion, false, si no
     */
    public static boolean estaQuartzEnEjecucion() {
        boolean quartzEnEjecucion = false;
        try {
            if(scheduler != null && scheduler.isStarted()){
                quartzEnEjecucion = true;
            }
        } catch (SchedulerException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
        return quartzEnEjecucion;
    }
    // Ajustes por HU-67 Nitolo Finaliza
    
    /**
     * <p>
     * Iniciar proceso automático de generación de paquetes para la GED.</p>
     * 
     * Leonardo Herrera Rojas - 05-03-2018
     * 
     */
    public static void iniciarInterfazIRG() {
        
        try {
            iniciar();

            String evento = PropertyGetter.getConfigProperty("evento.ejecutar.irg");

            EventosProgramados ev;
            ev = schedulermap.get(evento);

            JobDetail job = JobBuilder.newJob(InterfazIRGJob.class)
                    .withIdentity("j" + ev.getNombreEvento(), ev.getGrupoEvento())
                    .build();

            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity("t" + ev.getNombreEvento(), ev.getGrupoEvento())
                    .withSchedule(CronScheduleBuilder.cronSchedule(ev.getExpresion())).startNow().build();
            // Tell quartz to schedule the job using our trigger
            scheduler.scheduleJob(job, trigger);
        } catch (SchedulerException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
    }
    
    
    public static String getPrintJobs() {
        StringBuilder sb = new StringBuilder();
        try {
            sb.append("Quartz Jobs----");
            
            // All scheduled jobs
            for (String groupName : scheduler.getJobGroupNames()) {
                for (JobKey jobKey : scheduler.getJobKeys(GroupMatcher.jobGroupEquals(groupName))) {
                    JobDetail jobDetail = scheduler.getJobDetail(jobKey);
                    final List<? extends Trigger> triggers = scheduler.getTriggersOfJob(jobKey);
                    Date nextFireTime = null;
                    int priority = 5;
                    if (triggers.size() > 0) {
                        nextFireTime = triggers.get(0).getNextFireTime();
                        priority = triggers.get(0).getPriority();
                    }
                    
                    boolean pausado = false;
                    for (Trigger trigger : triggers) {
                        TriggerState triggerState = scheduler.getTriggerState(trigger.getKey());
                        if (TriggerState.PAUSED.equals(triggerState)) {
                            pausado = true;
                        }
                    }
                    
                    sb.append("Name=").append(jobKey.getName())
                            .append(";Group=").append(jobKey.getGroup())
                            .append(";NextFireTime=").append(nextFireTime)
                            .append(";Priority=").append(priority)
                            .append(";Paused=").append(pausado ? "IS PAUSED" : "NOT PAUSED")
                            .append(";Triggers#=").append(triggers.size())
                            .append("----");
                }
            }
            sb.append("End Quartz Jobs");
        } catch (Exception e) {
            LOG.log(Level.SEVERE, null, e);
        }
        return sb.toString();
    }
    
    
    /**
     * <p>Configura la programación de un evento indicado.</p>
     * 
     * @param clase
     *        clase de ejecución del evento programado.
     * 
     * @param codigoEvento
     *        código de identificación del evento programado.
     * 
     * @param rutaBase
     *        ruta base del sistema.
     */
    private static void programarEvento(Class clase, String codigoEvento, String rutaBase) {
        EventosProgramados evento;
        JobDetail j;
        Trigger t;
        JobDataMap data;
        
        try {
            evento = schedulermap.get(codigoEvento);
            
            if (evento != null) {
                data = new JobDataMap();
                data.put("rutaBase", rutaBase);
                data.put("evento", evento.getCodigo());
                
                j = JobBuilder.newJob(clase)
                        .withIdentity("j" + evento.getNombreEvento(), evento.getGrupoEvento())
                        .setJobData(data)
                        .build();
                
                t = TriggerBuilder.newTrigger()
                        .withIdentity("t" + evento.getNombreEvento(), evento.getGrupoEvento())
                        .withSchedule(CronScheduleBuilder.cronSchedule(evento.getExpresion()))
                        .startNow()
                        .build();
                
                scheduler.scheduleJob(j, t);
            }
            
            LOG.log(Level.INFO, "{0} ha sido programado.", evento != null ? evento.getNombreEvento() : codigoEvento);
        } catch (SchedulerException e) {
            LOG.log(Level.SEVERE, "", e);
        } finally {
            evento = null;
            j = null;
            t = null;
            //data = null;
        }
    }
}
