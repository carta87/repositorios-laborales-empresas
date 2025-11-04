/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.consultas;

import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCD;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCM;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCN;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceRCNNIP;
import co.gov.rnec.srcw.clientesrcw.ConsultarWebServiceTI;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SircGenericController;
import co.gov.rnec.srcw.model.Certificacion;
import co.gov.rnec.srcw.model.Diasfestivo;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.EventosProgramados;
import co.gov.rnec.srcw.model.ImpresionRCXFirmaDigital;
import co.gov.rnec.srcw.model.InformacionPago;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.RangoSerialesAnulados;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.model.TextoCorreo;
import co.gov.rnec.srcw.utilities.ClienteWSUtilities;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WARNING_MULTIPLE_RESULTADOS;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.EnvioCorreo;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.LinkedList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.IS_WEB_SERVICE_ON_OFF;
import static co.gov.rnec.srcw.utilities.ClienteWSUtilities.WS_OFF;
import static co.gov.rnec.srcw.config.PropertyGetter.getMensajeConParametros;

/**
 * <p>
 * Clase que almacena los métodos necesarios para generación de los archivos de
 * RCx con destino a recaudos</p>
 *
 * <p>
 * Fecha Creación: 16/02/2016.</p>
 *
 * @author Leonardo Herrera Rojas
 */
@ManagedBean
@ViewScoped
public class CtrlArchivosRecaudos extends AbstractCtrl implements Serializable, Job {

    private static final Logger LOG = Logger.getLogger(CtrlArchivosRecaudos.class.getName());
    /**
     * Lista de oficinas para ejecutar proceso
     */
    private List<Oficina> listaOficinas;

    /**
     * Fecha actual del sistema
     */
    private Date fechaActual;
    /** Fecha y hora de ejecución del evento. */
    private Date fechaEvento;

    /**
     * Fecha inicial del perioso
     */
    private Date fechaInicial;

    /**
     * Fecha final del periodo
     */
    private Date fechaFinal;

    /**
     * Lista de registros de defunción
     */
    private List<Rcd> listaRcd;

    /**
     * Lista de registros de marimonio
     */
    private List<Rcm> listaRcm;

    /**
     * Lista de registros de nacimiento
     */
    private List<Rcn> listaRcn;

    /**
     * Lista de registros de copias
     */
    private List<ImpresionRCXFirmaDigital> listaCopias;

    /**
     * Lista de registros de certificacion
     */
    private List<Certificacion> listaCertificacion1;
    private List<Certificacion> listaCertificacion2;

    /**
     * Lista de registros anulados
     */
    private List<RangoSerialesAnulados> listaAnulados;

    /**
     * Lista de registros de defunción
     */
    private Integer consecutivo;

    /**
     * Ruta de creacion de os archivos
     */
    private String rutaArchivo;

    /**
     * Nombre del archivo para la oficina
     */
    private String nombreArchivo;

    /**
     * Archivo de datos
     */
    private File archivo;

    /**
     * Lista de notas del registro
     */
    private List<Notas> listaNotas;

    /**
     * Oficina de trabajo
     */
    private Oficina oficina;

    /**
     * Nombre de usuario que ejecuta el proceso
     */
    private String usuario;

    /**
     * Parametro de ejecución diaria
     */
    private boolean procesoDiario = false;

    /**
     * Total de lineas escitas
     */
    private Integer totalLineas = 0;

    /**
     *
     * Ejecución la tarea de archivos para recados.
     *
     * @param jec
     * @throws org.quartz.JobExecutionException
     *
     * Fecha Creación: 16/02/2016
     */
    @Override
    public void execute(JobExecutionContext jec) throws JobExecutionException {
        try {
            procesoDiario = jec.getJobDetail().getKey().getName().equals("jarchivosRecaudosDiario");
            fechaActual = new Date();
            fechaEvento = new Date();

            if (procesoDiario) {
                /*GregorianCalendar calendar = new GregorianCalendar();
                calendar.set(Calendar.HOUR_OF_DAY, 0);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                fechaInicial = calendar.getTime();*/
                
                JpaGenericController<EventosProgramados> jpaEventos = new JpaGenericController<EventosProgramados>(EventosProgramados.class);
                EventosProgramados evento = jpaEventos.find("EventosProgramados.findByCodigo", new String[]{"codigo"}, PropertyGetter.getConfigProperty("evento.ejecutar.archivos.recaudos.diario"));
                fechaInicial = evento.getUltimaEjecucion();
                
                fechaFinal = new Date();
                System.out.println("Archivos recaudos diario: Iniciar proceso. " + fechaActual);
                if (!procesoPendiente()) {
                    return;
                }
            } else {

                GregorianCalendar calendar = new GregorianCalendar();
                calendar.set(Calendar.DATE, 1); //Le ponemos el primer dia de este mes
                calendar.add(Calendar.DATE, -1); //Le restamos un día
                calendar.set(Calendar.HOUR_OF_DAY, 23);
                calendar.set(Calendar.MINUTE, 59);
                calendar.set(Calendar.SECOND, 59);
                fechaFinal = calendar.getTime();

                calendar.set(Calendar.DATE, 1); //Le ponemos el primer dia del mes anterior
                calendar.set(Calendar.HOUR_OF_DAY, 0);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                fechaInicial = calendar.getTime();
                System.out.println("Archivos recaudos mensual: Iniciar proceso. " + fechaActual);
                if (!procesoPendiente()) {
                    return;
                }
            }

            seleccionarOficinas();

            if (listaOficinas.isEmpty()) {
                System.out.println("Archivos recaudos: No hay oficinas para procesar. " + fechaActual);
                return;
            }

            for (int i = 0; i < listaOficinas.size(); i++) {
                totalLineas = 0;
                oficina = listaOficinas.get(i);

                rutaArchivo = PropertyGetter.getConfigProperty("RUTA_ARCHIVOS_RECAUDOS") + "/" + oficina.getCodOficina() + "/";
                //Si el folder de la oficina no existe, crearlo
                File folder = new File(rutaArchivo);
                if (folder.exists() == false) {
                    folder.mkdir();
                }
                fechaActual = new Date();
//                System.out.println("Archivos recaudos: Consultando oficina " + oficina.getCodOficina() + ". " + new Date());
                consecutivoOficina(oficina);
                nombreArchivo = "RC_" + ajustarLongitud(String.valueOf(consecutivo), 5) + listaOficinas.get(i).getCodOficina() + DateOperations.getFechaFormateada(fechaActual, "yyyyMMddHHmm") + ".txt";
                usuario = nombreArchivo;
                if (procesoDiario) {
                    System.out.println("Archivos recaudos diario: oficina: " + oficina.getCodOficina() + " - " + new Date());
                } else {
                    System.out.println("Archivos recaudos mensual: oficina: " + oficina.getCodOficina() + " - " + new Date());
                }
                generarArchivoRCD(listaOficinas.get(i));
                generarArchivoRCM(listaOficinas.get(i));
                generarArchivoRCN(listaOficinas.get(i));
                generarArchivoAnulados(listaOficinas.get(i));
                if (procesoDiario) {
                    generarArchivoCopias(listaOficinas.get(i));
                    generarArchivoCertificados(listaOficinas.get(i));
                }
                if (totalLineas > 0) {
                    System.out.println("Archivos recaudos: Correo oficina: " + oficina.getCodOficina() + " - " + new Date());
                    generarCorreo(listaOficinas.get(i));
                }
                actualizarDatos(listaOficinas.get(i));

            }

            if (procesoDiario) {
                System.out.println("Archivos recaudos diario: Proceso finalizado. " + new Date());
            } else {
                System.out.println("Archivos recaudos mensual: Proceso finalizado. " + new Date());
            }

        } catch (Exception ex) {
            Logger.getLogger(CtrlArchivosRecaudos.class.getName()).log(Level.SEVERE, null, ex);
        }

    }

    /**
     * Validar si el evento mensual esta pendiente por ejecutar y si es un día
     * habil para ejecutarlo
     *
     * @return
     */
    private Boolean procesoPendiente() {
        try {
            if (procesoDiario) {
                String codEvento = PropertyGetter.getConfigProperty("evento.ejecutar.archivos.recaudos.diario");

                JpaGenericController<EventosProgramados> jpaEvento = new JpaGenericController<EventosProgramados>(EventosProgramados.class);
                EventosProgramados evento = jpaEvento.find("EventosProgramados.findByCodigo",
                        new String[]{"codigo"}, codEvento);

                Date ultimoProceso = evento.getUltimaEjecucion();

                //verificar si la ultima ejecucion corresponde al mes actual
                if (DateOperations.getFechaFormateada(ultimoProceso, "dd/MM/yyyy").equals(DateOperations.getFechaFormateada(fechaActual, "dd/MM/yyyy"))) {
                    System.out.println("Archivos recaudos diario: El proceso ya fue ejecutado para este dia. " + new Date());
                    return false;
                }
            } else {

                String codEvento = PropertyGetter.getConfigProperty("evento.ejecutar.archivos.recaudos");

                JpaGenericController<EventosProgramados> jpaEvento = new JpaGenericController<EventosProgramados>(EventosProgramados.class);
                EventosProgramados evento = jpaEvento.find("EventosProgramados.findByCodigo",
                        new String[]{"codigo"}, codEvento);

                Date ultimoProceso = evento.getUltimaEjecucion();

                //verificar si la ultima ejecucion corresponde al mes actual
                if (DateOperations.getFechaFormateada(ultimoProceso, "MM/yyyy").equals(DateOperations.getFechaFormateada(fechaActual, "MM/yyyy"))) {
                    System.out.println("Archivos recaudos mensual: El proceso ya fue ejecutado para este periodo. " + new Date());
                    return false;
                }

                //verificar su la fecha actual es festivo
                JpaGenericController<Diasfestivo> jpaDiasfestivo = new JpaGenericController<Diasfestivo>(Diasfestivo.class);
                Diasfestivo diafestivo = jpaDiasfestivo.find("Diasfestivo.findByDia",
                        new String[]{"dia"}, fechaActual);

                if (diafestivo != null) {
                    System.out.println("Archivos recaudos menusual: El proceso no se ejecuta por ser dia festivo. " + new Date());
                    return false;
                }
            }
            return true;

        } catch (Exception ex) {
            Logger.getLogger(CtrlArchivosRecaudos.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }

    }

    /**
     * Seleccionar las oficinas habilitadas para incluir en el proceso
     *
     * Fecha Creación: 16/02/2016
     */
    public void seleccionarOficinas() {
        try {
            String consulta;
            Query query;

            JpaGenericController<Oficina> jpaOficina = new JpaGenericController<Oficina>(Oficina.class);
            EntityManager em = jpaOficina.getEntityManager();
            consulta = "SELECT o FROM Oficina o "
                    + "WHERE o.tipoOficina.tipoOficina iN (:tipoOficina) ";
            //+ "AND o.codOficina IN  ('A1B')";

            query = em.createQuery(consulta);

            query.setParameter("tipoOficina", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA")));

            listaOficinas = (List<Oficina>) query.getResultList();
        } catch (Exception ex) {
            Logger.getLogger(CtrlArchivosRecaudos.class.getName()).log(Level.SEVERE, null, ex);
        }

    }

    /**
     * Incluir en el archivo de cada oficina los datos correspondientes a los
     * RCD producidos en el periodo
     *
     * @param oficina Ofcina para la cual se buscan los registros
     *
     * Fecha Creación: 16/02/2016
     *
     * Modificado: adaptar la estructura de salida de los archivos de recaudo
     * para los tipos de solicitud 10,12 y 99 que corresponden a inscripciones,
     * reemplazos y anulaciones respectivamente
     *
     * Leonardo Herrera Rojas - 23-08-2017
     */
    public void generarArchivoRCD(Oficina oficina) {
        BufferedWriter escritura = null;

        try {

            String consulta;
            Query query;

            JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
            EntityManager em = jpaRcd.getEntityManager();

            if (procesoDiario) {
                consulta = "SELECT r FROM Rcd r "
                        + "WHERE r.codOficinaRCD.codOficina = :codOficina "
                        + "AND r.codOficinaRCD.tipoOficina.tipoOficina IN (:tipoOficina) "
                        + "AND r.estadoProceso.codEstados IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND ((r.fechaInscripcion >= :fechaInicial AND r.fechaInscripcion <= :fechaFinal) "
                        + "OR (r.fechaInscripcion < :fechaInicial "
                        + "AND ((r.fechaYHoraGrabacion >= :fechaInicial AND r.fechaYHoraGrabacion <= :fechaActual) "
                        + "OR (r.fechaActualizacion >= :fechaInicial AND r.fechaActualizacion <= :fechaActual))))";
            } else {
                consulta = "SELECT r FROM Rcd r "
                        + "WHERE r.codOficinaRCD.codOficina = :codOficina "
                        + "AND r.codOficinaRCD.tipoOficina.tipoOficina IN (:tipoOficina) "
                        + "AND r.estadoProceso.codEstados IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND r.fechaInscripcion < :fechaInicial  "
                        + "AND ((r.fechaYHoraGrabacion > :fechaFinal "
                        + "AND r.fechaYHoraGrabacion <= :fechaActual) "
                        + "OR (r.fechaActualizacion > :fechaFinal "
                        + "AND r.fechaActualizacion <= :fechaActual))";

            }
            query = em.createQuery(consulta);

            query.setParameter("codOficina", oficina.getCodOficina());
            query.setParameter("tipoOficina", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO")));
            if (procesoDiario) {
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG")));
            } else {
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"), PropertyGetter.getConfigProperty("ESTADO_OTORGADO")));
            }
            query.setParameter("evento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL")));
            query.setParameter("fechaInicial", fechaInicial);
            query.setParameter("fechaFinal", fechaFinal);
            query.setParameter("fechaActual", fechaActual);

            listaRcd = (List<Rcd>) query.getResultList();

            if (listaRcd.isEmpty()) {
                return;
            }

            archivo = new File(rutaArchivo + "/" + nombreArchivo);

            if (!archivo.exists()) {
                archivo.createNewFile();
                escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
            } else {
                escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
            }
            for (Rcd rcd : listaRcd) {
                String linea = "";
                linea += "3|";
                linea += rcd.getTipoEventoRCx().getCodTipoEventoRCx().equals(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION")) ? "10|" : "12|";
                linea += DateOperations.getFechaFormateada(rcd.getFechaInscripcion(), "ddMMyyyy") + "|";
                linea += rcd.getSerial() != null ? ajustarLongitud(rcd.getSerial(), 10) + "|" : "|";
                linea += rcd.getNumDocIdentidadFallecido() != null ? rcd.getNumDocIdentidadFallecido() + "|" : "|";
                linea += rcd.getApellido1Fallecido() != null ? rcd.getApellido1Fallecido() + "|" : "|";
                linea += rcd.getApellido2Fallecido() != null ? rcd.getApellido2Fallecido() + "|" : "|";
                linea += rcd.getNombre1Fallecido() != null ? rcd.getNombre1Fallecido() + "|" : "|";
                linea += rcd.getNombre2Fallecido() != null ? rcd.getNombre2Fallecido() + "|" : "|";
                linea += rcd.getSexo() != null ? rcd.getSexo().getCodSexo() + "|" : "|";
                linea += "0|";
                if (!rcd.getTipoEventoRCx().getCodTipoEventoRCx().equals(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"))) {
                    listaNotas = NotaParser.stringToNotas(rcd.getNotas());
                    linea += consultarSerialAnte() + "|";
                } else {
                    linea += "|";
                }

                if (rcd.getClaseDocIdentidadFallecido().getClaseDoc() != null) {
                    if (rcd.getClaseDocIdentidadFallecido().getClaseDoc().equals(PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA"))) {
                        linea += "1|";
                    } else if (rcd.getClaseDocIdentidadFallecido().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))) {
                        SircTI sircTI = buscarDocumentoSircTI(rcd.getNumDocIdentidadFallecido());
                        if (sircTI != null && sircTI.getFechaNacimiento() != null) {
                            linea += edad(DateOperations.getFechaFormateada(sircTI.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                        } else {
                            linea += "1|";
                        }
                    } else if (rcd.getClaseDocIdentidadFallecido().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                        SircRCNNuip sircNuip = buscarDocumentoSircRCNNuip(rcd.getNumDocIdentidadFallecido());
                        if (sircNuip != null && sircNuip.getFechaNacimiento() != null) {
                            linea += edad(DateOperations.getFechaFormateada(sircNuip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                        } else {
                            SircRCNNip sircNip = buscarDocumentoSircRCNNip(rcd.getNumDocIdentidadFallecido());
                            if (sircNip != null && sircNip.getFechaNacimiento() != null) {
                                linea += edad(DateOperations.getFechaFormateada(sircNip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                            } else {
                                linea += "1|";
                            }
                        }
                    } else {
                        linea += "1|";
                    }
                } else {
                    linea += "1|";
                }

                linea += rcd.getCodOficinaRCD().getCodOficina() + "|";
                linea += DateOperations.getFechaFormateada(rcd.getFechaInscripcion(), "yyyyMMdd") + "|";
                linea += "|||||||||||||||||";
                if (totalLineas > 0) {
                    escritura.write("\r\n");
                }
                totalLineas++;
                escritura.write(linea);

            }

        } catch (Exception ex) {
            Logger.getLogger(CtrlArchivosRecaudos.class.getName()).log(Level.SEVERE, null, ex);
        }finally{
            try{
                if(escritura != null){
                    escritura.close();
                }       
            }catch(Exception ex){
                 
            }
        }
    }

    /**
     * Incluir en el archivo de cada oficina los datos correspondientes a los
     * RCM producidos en el periodo
     *
     * @param oficina Ofcina para la cual se buscan los registros
     *
     * Fecha Creación: 17/02/2016
     *
     * Modificado: adaptar la estructura de salida de los archivos de recaudo
     * para los tipos de solicitud 10,12 y 99 que corresponden a inscripciones,
     * reemplazos y anulaciones respectivamente
     *
     * Leonardo Herrera Rojas - 23-08-2017
     */
    public void generarArchivoRCM(Oficina oficina) {
        BufferedWriter escritura = null;

        try {

            String consulta;
            Query query;

            JpaGenericController<Rcm> jpaRcm = new JpaGenericController<Rcm>(Rcm.class);
            EntityManager em = jpaRcm.getEntityManager();
            if (procesoDiario) {
                consulta = "SELECT r FROM Rcm r "
                        + "WHERE r.codOficinaRCM.codOficina = :codOficina "
                        + "AND r.codOficinaRCM.tipoOficina.tipoOficina IN (:tipoOficina) "
                        + "AND r.estadoProceso.codEstados IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND ((r.fechaInscripcion >= :fechaInicial AND r.fechaInscripcion <= :fechaFinal) "
                        + "OR (r.fechaInscripcion < :fechaInicial "
                        + "AND ((r.fechaYHoraGrabacion >= :fechaInicial AND r.fechaYHoraGrabacion <= :fechaActual) "
                        + "OR (r.fechaActualizacion >= :fechaInicial AND r.fechaActualizacion <= :fechaActual))))";
            } else {
                consulta = "SELECT r FROM Rcm r "
                        + "WHERE r.codOficinaRCM.codOficina = :codOficina "
                        + "AND r.codOficinaRCM.tipoOficina.tipoOficina IN (:tipoOficina) "
                        + "AND r.estadoProceso.codEstados IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND r.fechaInscripcion < :fechaInicial  "
                        + "AND ((r.fechaYHoraGrabacion > :fechaFinal "
                        + "AND r.fechaYHoraGrabacion <= :fechaActual) "
                        + "OR (r.fechaActualizacion > :fechaFinal "
                        + "AND r.fechaActualizacion <= :fechaActual))";
            }
            query = em.createQuery(consulta);

            query.setParameter("codOficina", oficina.getCodOficina());
            query.setParameter("tipoOficina", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO")));
            if (procesoDiario) {
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG")));
            } else {
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"), PropertyGetter.getConfigProperty("ESTADO_OTORGADO")));
            }
            query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG")));
            query.setParameter("evento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL")));
            query.setParameter("fechaInicial", fechaInicial);
            query.setParameter("fechaFinal", fechaFinal);
            query.setParameter("fechaActual", fechaActual);

            listaRcm = (List<Rcm>) query.getResultList();

            if (listaRcm.isEmpty()) {
                return;
            }

            archivo = new File(rutaArchivo + "/" + nombreArchivo);

            if (!archivo.exists()) {
                archivo.createNewFile();
                escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
            } else {
                escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
            }
            for (Rcm rcm : listaRcm) {
                String linea = "";
                linea += "2|";
                linea += rcm.getTipoEventoRCx().getCodTipoEventoRCx().equals(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION")) ? "10|" : "12|";
                linea += DateOperations.getFechaFormateada(rcm.getFechaInscripcion(), "ddMMyyyy") + "|";
                linea += rcm.getSerial() != null ? ajustarLongitud(rcm.getSerial(), 10) + "|" : "|";
                linea += rcm.getNumDocContrayente() != null ? rcm.getNumDocContrayente() + "|" : "|";
                linea += rcm.getPrimerApellidoContrayente() != null ? rcm.getPrimerApellidoContrayente() + "|" : "|";
                linea += rcm.getSegundoApellidoContrayente() != null ? rcm.getSegundoApellidoContrayente() + "|" : "|";
                linea += rcm.getPrimerNombreContrayente() != null ? rcm.getPrimerNombreContrayente() + "|" : "|";
                linea += rcm.getSegundoNombreContrayente() != null ? rcm.getSegundoNombreContrayente() + "|" : "|";
                linea += PropertyGetter.getConfigProperty("SEXO_MASCULINO") + "|";
                linea += "0|";
                if (!rcm.getTipoEventoRCx().getCodTipoEventoRCx().equals(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"))) {
                    listaNotas = NotaParser.stringToNotas(rcm.getNotas());
                    linea += consultarSerialAnte() + "|";
                } else {
                    linea += "|";
                }

                if (rcm.getClaseDocContrayente().getClaseDoc() != null) {
                    if (rcm.getClaseDocContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA"))) {
                        linea += "1|";
                    } else if (rcm.getClaseDocContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))) {
                        SircTI sircTI = buscarDocumentoSircTI(rcm.getNumDocContrayente());
                        if (sircTI != null && sircTI.getFechaNacimiento() != null) {
                            linea += edad(DateOperations.getFechaFormateada(sircTI.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                        } else {
                            linea += "1|";
                        }
                    } else if (rcm.getClaseDocContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                        SircRCNNuip sircNuip = buscarDocumentoSircRCNNuip(rcm.getNumDocContrayente());
                        if (sircNuip != null && sircNuip.getFechaNacimiento() != null) {
                            linea += edad(DateOperations.getFechaFormateada(sircNuip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                        } else {
                            SircRCNNip sircNip = buscarDocumentoSircRCNNip(rcm.getNumDocContrayente());
                            if (sircNip != null && sircNip.getFechaNacimiento() != null) {
                                linea += edad(DateOperations.getFechaFormateada(sircNip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                            } else {
                                linea += "1|";
                            }
                        }
                    } else {
                        linea += "1|";
                    }
                } else {
                    linea += "1|";
                }

                linea += rcm.getCodOficinaRCM().getCodOficina() + "|";
                linea += DateOperations.getFechaFormateada(rcm.getFechaInscripcion(), "yyyyMMdd") + "|";
                linea += "|||||||||||||||||";
                if (totalLineas > 0) {
                    escritura.write("\r\n");
                }
                totalLineas++;
                escritura.write(linea);
            }

        } catch (Exception ex) {
            Logger.getLogger(CtrlArchivosRecaudos.class.getName()).log(Level.SEVERE, null, ex);
        }finally{
            try{
                if(escritura != null){
                    escritura.close();
                }
            }catch(Exception ex){
                
            }
        }
    }

    /**
     * Incluir en el archivo de cada oficina los datos correspondientes a los
     * RCN producidos en el periodo
     *
     * @param oficina Ofcina para la cual se buscan los registros
     *
     * Fecha Creación: 17/02/2016
     *
     * Modificado: adaptar la estructura de salida de los archivos de recaudo
     * para los tipos de solicitud 10,12 y 99 que corresponden a inscripciones,
     * reemplazos y anulaciones respectivamente
     *
     * Leonardo Herrera Rojas - 23-08-2017
     */
    public void generarArchivoRCN(Oficina oficina) {
        BufferedWriter escritura = null;

        try {

            String consulta;
            Query query;

            JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
            EntityManager em = jpaRcn.getEntityManager();
            if (procesoDiario) {
                consulta = "SELECT r FROM Rcn r "
                        + "WHERE r.codOficina.codOficina = :codOficina "
                        + "AND r.codOficina.tipoOficina.tipoOficina IN (:tipoOficina) "
                        + "AND r.estadoProceso.codEstados IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND ((r.fechaInscripcion >= :fechaInicial AND r.fechaInscripcion <= :fechaFinal) "
                        + "OR (r.fechaInscripcion < :fechaInicial "
                        + "AND ((r.fechaYHoraGrabacion >= :fechaInicial AND r.fechaYHoraGrabacion <= :fechaActual) "
                        + "OR (r.fechaActualizacion >= :fechaInicial AND r.fechaActualizacion <= :fechaActual))))";
            } else {
                consulta = "SELECT r FROM Rcn r "
                        + "WHERE r.codOficina.codOficina = :codOficina "
                        + "AND r.codOficina.tipoOficina.tipoOficina IN (:tipoOficina) "
                        + "AND r.estadoProceso.codEstados IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND r.fechaInscripcion < :fechaInicial  "
                        + "AND ((r.fechaYHoraGrabacion > :fechaFinal "
                        + "AND r.fechaYHoraGrabacion <= :fechaActual) "
                        + "OR (r.fechaActualizacion > :fechaFinal "
                        + "AND r.fechaActualizacion <= :fechaActual))";
            }
            query = em.createQuery(consulta);

            query.setParameter("codOficina", oficina.getCodOficina());
            query.setParameter("tipoOficina", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO")));
            if (procesoDiario) {
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG")));
            } else {
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"), PropertyGetter.getConfigProperty("ESTADO_OTORGADO")));
            }
            query.setParameter("evento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL")));
            query.setParameter("fechaInicial", fechaInicial);
            query.setParameter("fechaFinal", fechaFinal);
            query.setParameter("fechaActual", fechaActual);

            listaRcn = (List<Rcn>) query.getResultList();

            if (listaRcn.isEmpty()) {
                return;
            }

            archivo = new File(rutaArchivo + "/" + nombreArchivo);

            if (!archivo.exists()) {
                archivo.createNewFile();
                escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
            } else {
                escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
            }
            for (Rcn rcn : listaRcn) {
                String linea = "";
                linea += "1|";
                linea += rcn.getTipoEventoRCx().getCodTipoEventoRCx().equals(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION")) ? "10|" : "12|";
                linea += DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "ddMMyyyy") + "|";
                linea += rcn.getSerial() != null ? ajustarLongitud(rcn.getSerial(), 10) + "|" : "|";
                linea += rcn.getNumeroDocIdentidadInscrito() != null ? rcn.getNumeroDocIdentidadInscrito() + "|" : "|";
                linea += rcn.getPrimerApellidoInscrito() != null ? rcn.getPrimerApellidoInscrito() + "|" : "|";
                linea += rcn.getSegundoApellidoInscrito() != null ? rcn.getSegundoApellidoInscrito() + "|" : "|";
                linea += rcn.getPrimerNombreInscrito() != null ? rcn.getPrimerNombreInscrito() + "|" : "|";
                linea += rcn.getSegundoNombreInscrito() != null ? rcn.getSegundoNombreInscrito() + "|" : "|";
                linea += rcn.getSexo() != null ? rcn.getSexo().getCodSexo() + "|" : "|";
                linea += "0|";
                if (!rcn.getTipoEventoRCx().getCodTipoEventoRCx().equals(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"))) {
                    listaNotas = NotaParser.stringToNotas(rcn.getNotas());
                    linea += consultarSerialAnte() + "|";
                } else {
                    linea += "|";
                }

                if (rcn.getFechaNacimientoInscrito() != null) {
                    linea += edad(DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                } else {
                    linea += "1|";
                }

                linea += rcn.getCodOficina().getCodOficina() + "|";
                linea += DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "yyyyMMdd") + "|";
                linea += "|||||||||||||||||";
                if (totalLineas > 0) {
                    escritura.write("\r\n");
                }
                totalLineas++;
                escritura.write(linea);
            }
        } catch (Exception ex) {
            Logger.getLogger(CtrlArchivosRecaudos.class.getName()).log(Level.SEVERE, null, ex);
        }finally{
            try{
                if(escritura != null){
                    escritura.close();
                }
            }catch(Exception ex){
                
            }
        }
    }

    /**
     * Incluir en el archivo de cada oficina los datos correspondientes a los
     * seriales anulados en el periodo
     *
     * @param oficina Ofcina para la cual se buscan los registros
     *
     * Fecha Creación: 18/02/2016
     *
     * Modificado: adaptar la estructura de salida de los archivos de recaudo
     * para los tipos de solicitud 10,12 y 99 que corresponden a inscripciones,
     * reemplazos y anulaciones respectivamente
     *
     * Leonardo Herrera Rojas - 23-08-2017
     */
    public void generarArchivoAnulados(Oficina oficina) {
        BufferedWriter escritura = null;

        try {

            String consulta;
            Query query;

            JpaGenericController<RangoSerialesAnulados> jpaAnulados = new JpaGenericController<RangoSerialesAnulados>(RangoSerialesAnulados.class);
            EntityManager em = jpaAnulados.getEntityManager();
            if (procesoDiario) {
                consulta = "SELECT r FROM RangoSerialesAnulados r "
                        + "WHERE r.codOficina.codOficina = :codOficina "
                        + "AND r.codOficina.tipoOficina.tipoOficina in (:tipoOficina) "
                        + "AND r.valorInicial = r.valorFinal "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND r.fechaYHoraGrabacion >= :fechaInicial "
                        + "AND r.fechaYHoraGrabacion <= :fechaFinal "
                        + "AND r.motivoAnulacion.codMotivoAnulacionSerial = :motivo";

                query = em.createQuery(consulta);

                query.setParameter("codOficina", oficina.getCodOficina());
                query.setParameter("tipoOficina", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"),
                        PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"),
                        PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO"),
                        PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO")));
                query.setParameter("fechaInicial", fechaInicial);
                query.setParameter("fechaFinal", fechaFinal);
                query.setParameter("motivo", PropertyGetter.getConfigProperty("ANULA_FALLA_IMPRESION").charAt(0));

                listaAnulados = (List<RangoSerialesAnulados>) query.getResultList();

                if (listaAnulados.isEmpty()) {
                    return;
                }

                archivo = new File(rutaArchivo + "/" + nombreArchivo);

                if (!archivo.exists()) {
                    archivo.createNewFile();
                    escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                } else {
                    escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                }
                for (RangoSerialesAnulados anulado : listaAnulados) {
                    String linea = "";
                    if (anulado.getTipoRegistro().equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"))) {
                        linea += "1|";
                    } else if (anulado.getTipoRegistro().equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))) {
                        linea += "2|";
                    } else if (anulado.getTipoRegistro().equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"))) {
                        linea += "3|";
                    }
                    linea += "99|";
                    linea += DateOperations.getFechaFormateada(anulado.getFechaYHoraGrabacion(), "ddMMyyyy") + "|";
                    linea += ajustarLongitud(String.valueOf(anulado.getValorInicial()), 10) + "|";
                    linea += "|";
                    linea += "|";
                    linea += "|";
                    linea += "|";
                    linea += "|";
                    linea += "|";
                    linea += "0|";
                    linea += "|";
                    linea += "0|";

                    linea += anulado.getCodOficina().getCodOficina() + "|";
                    linea += DateOperations.getFechaFormateada(anulado.getFechaYHoraGrabacion(), "yyyyMMdd") + "|";
                    linea += "|||||||||||||||||";
                    if (archivo.length() > 0) {
                        escritura.write("\r\n");
                    }
                    escritura.write(linea);
                }

                escritura.close();
            } else {
                em.getTransaction().begin();
                consulta = "UPDATE Rcd r "
                        + "SET r.estadoProceso = :nuevoEstado "
                        + "WHERE r.codOficinaRCD.codOficina = :codOficina "
                        + "AND r.estadoProceso.codEstados IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND r.fechaInscripcion < :fechaInicial ";

                query = em.createQuery(consulta);

                query.setParameter("nuevoEstado", new Estados(PropertyGetter.getConfigProperty("ESTADO_OTORGADO")));
                query.setParameter("codOficina", oficina.getCodOficina());
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO")));
                query.setParameter("evento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL")));
                query.setParameter("fechaInicial", fechaInicial);

                query.executeUpdate();

                consulta = "UPDATE Rcm r "
                        + "SET r.estadoProceso = :nuevoEstado "
                        + "WHERE r.codOficinaRCM.codOficina = :codOficina "
                        + "AND r.estadoProceso.codEstados IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND r.fechaInscripcion < :fechaInicial ";

                query = em.createQuery(consulta);

                query.setParameter("nuevoEstado", new Estados(PropertyGetter.getConfigProperty("ESTADO_OTORGADO")));
                query.setParameter("codOficina", oficina.getCodOficina());
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO")));
                query.setParameter("evento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL")));
                query.setParameter("fechaInicial", fechaInicial);

                query.executeUpdate();

                consulta = "UPDATE Rcn r "
                        + "SET r.estadoProceso = :nuevoEstado "
                        + "WHERE r.codOficina.codOficina = :codOficina "
                        + "AND r.estadoProceso.codEstados IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND r.fechaInscripcion < :fechaInicial ";

                query = em.createQuery(consulta);

                query.setParameter("nuevoEstado", new Estados(PropertyGetter.getConfigProperty("ESTADO_OTORGADO")));
                query.setParameter("codOficina", oficina.getCodOficina());
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO")));
                query.setParameter("evento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL")));
                query.setParameter("fechaInicial", fechaInicial);

                query.executeUpdate();
                em.getTransaction().commit();

                consulta = "SELECT r FROM Rcd r "
                        + "WHERE r.codOficinaRCD.codOficina = :codOficina "
                        + "AND r.codOficinaRCD.tipoOficina.tipoOficina IN (:tipoOficina) "
                        + "AND r.estadoProceso.codEstados IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND r.fechaInscripcion < :fechaInicial ";

                query = em.createQuery(consulta);

                query.setParameter("codOficina", oficina.getCodOficina());
                query.setParameter("tipoOficina", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"),
                        PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"),
                        PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO"),
                        PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO")));
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_OTORGADO")));
                query.setParameter("evento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL")));
                query.setParameter("fechaInicial", fechaInicial);

                listaRcd = (List<Rcd>) query.getResultList();

                archivo = new File(rutaArchivo + "/" + nombreArchivo);

                if (!archivo.exists()) {
                    archivo.createNewFile();
                    escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                } else {
                    escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                }
                for (Rcd rcd : listaRcd) {
                    String linea = "";
                    linea += "3|";
                    linea += "99|";
                    linea += DateOperations.getFechaFormateada(rcd.getFechaYHoraGrabacion(), "ddMMyyyy") + "|";
                    linea += rcd.getSerial() != null ? ajustarLongitud(rcd.getSerial(), 10) + "|" : "|";
                    linea += "|";
                    linea += "|";
                    linea += "|";
                    linea += "|";
                    linea += "|";
                    linea += "|";
                    linea += "0|";
                    linea += "|";
                    linea += "0|";
                    linea += rcd.getCodOficinaRCD().getCodOficina() + "|";
                    linea += DateOperations.getFechaFormateada(rcd.getFechaYHoraGrabacion(), "yyyyMMdd") + "|";
                    linea += "|||||||||||||||||";
                    if (totalLineas > 0) {
                        escritura.write("\r\n");
                    }
                    totalLineas++;
                    escritura.write(linea);

                }
                escritura.close();

                consulta = "SELECT r FROM Rcm r "
                        + "WHERE r.codOficinaRCM.codOficina = :codOficina "
                        + "AND r.codOficinaRCM.tipoOficina.tipoOficina IN (:tipoOficina) "
                        + "AND r.estadoProceso.codEstados IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND r.fechaInscripcion < :fechaInicial ";

                query = em.createQuery(consulta);

                query.setParameter("codOficina", oficina.getCodOficina());
                query.setParameter("tipoOficina", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"),
                        PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"),
                        PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO"),
                        PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO")));
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_OTORGADO")));
                query.setParameter("evento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL")));
                query.setParameter("fechaInicial", fechaInicial);

                listaRcm = (List<Rcm>) query.getResultList();

                archivo = new File(rutaArchivo + "/" + nombreArchivo);

                escritura = null;
                if (!archivo.exists()) {
                    archivo.createNewFile();
                    escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                } else {
                    escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                }
                for (Rcm rcm : listaRcm) {
                    String linea = "";
                    linea += "2|";
                    linea += "99|";
                    linea += DateOperations.getFechaFormateada(rcm.getFechaYHoraGrabacion(), "ddMMyyyy") + "|";
                    linea += rcm.getSerial() != null ? ajustarLongitud(rcm.getSerial(), 10) + "|" : "|";
                    linea += "|";
                    linea += "|";
                    linea += "|";
                    linea += "|";
                    linea += "|";
                    linea += "|";
                    linea += "0|";
                    linea += "|";
                    linea += "0|";
                    linea += rcm.getCodOficinaRCM().getCodOficina() + "|";
                    linea += DateOperations.getFechaFormateada(rcm.getFechaYHoraGrabacion(), "yyyyMMdd") + "|";
                    linea += "|||||||||||||||||";
                    if (totalLineas > 0) {
                        escritura.write("\r\n");
                    }
                    totalLineas++;
                    escritura.write(linea);

                }
                escritura.close();

                consulta = "SELECT r FROM Rcn r "
                        + "WHERE r.codOficina.codOficina = :codOficina "
                        + "AND r.codOficina.tipoOficina.tipoOficina IN (:tipoOficina) "
                        + "AND r.estadoProceso.codEstados IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND r.fechaInscripcion < :fechaInicial ";

                query = em.createQuery(consulta);

                query.setParameter("codOficina", oficina.getCodOficina());
                query.setParameter("tipoOficina", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"),
                        PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"),
                        PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO"),
                        PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO")));
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_OTORGADO")));
                query.setParameter("evento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL")));
                query.setParameter("fechaInicial", fechaInicial);

                listaRcn = (List<Rcn>) query.getResultList();

                archivo = new File(rutaArchivo + "/" + nombreArchivo);

                escritura = null;
                if (!archivo.exists()) {
                    archivo.createNewFile();
                    escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                } else {
                    escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                }
                for (Rcn rcn : listaRcn) {
                    String linea = "";
                    linea += "1|";
                    linea += "99|";
                    linea += DateOperations.getFechaFormateada(rcn.getFechaYHoraGrabacion(), "ddMMyyyy") + "|";
                    linea += rcn.getSerial() != null ? ajustarLongitud(rcn.getSerial(), 10) + "|" : "|";
                    linea += "|";
                    linea += "|";
                    linea += "|";
                    linea += "|";
                    linea += "|";
                    linea += "|";
                    linea += "0|";
                    linea += "|";
                    linea += "0|";
                    linea += rcn.getCodOficina().getCodOficina() + "|";
                    linea += DateOperations.getFechaFormateada(rcn.getFechaYHoraGrabacion(), "yyyyMMdd") + "|";
                    linea += "|||||||||||||||||";
                    if (totalLineas > 0) {
                        escritura.write("\r\n");
                    }
                    totalLineas++;
                    escritura.write(linea);

                }
            }
        } catch (Exception ex) {
            Logger.getLogger(CtrlArchivosRecaudos.class.getName()).log(Level.SEVERE, null, ex);
        }finally{
            try{
                if(escritura != null){
                    escritura.close();
                }
            }catch(Exception ex){
                
            }
        }
    }

    /**
     * Incluir en el archivo de cada oficina los datos correspondientes a los
     * seriales anulados en el periodo
     *
     * @param oficina Ofcina para la cual se buscan los registros
     *
     * Fecha Creación: 18/02/2016
     *
     * Modificado: incluir en el archivo con destino a recaudos la información
     * de pagos que se encuentre en la tabla informacionPago para la copia, se
     * debe tener en cuenta que si en la tabla se encuentra más de un registro
     * de pagos para la copia se deben reportar en líneas independientes en el
     * archivo de recaudos.
     *
     * Fecha Modificación: 17/08/2016
     *
     */
    public void generarArchivoCopias(Oficina oficina) {
        BufferedWriter escritura = null;

        try {

            String consulta;
            Query query;

            JpaGenericController<ImpresionRCXFirmaDigital> jpaImpresion = new JpaGenericController<ImpresionRCXFirmaDigital>(ImpresionRCXFirmaDigital.class);
            EntityManager em = jpaImpresion.getEntityManager();

            consulta = "SELECT r FROM ImpresionRCXFirmaDigital r, Oficina o "
                    + "WHERE r.codOficinaUsuario = :codOficina "
                    + "AND r.codOficinaUsuario = o.codOficina "
                    + "AND o.tipoOficina.tipoOficina IN (:tipoOficina) "
                    + "AND r.impresionSatisfactoria = 'SI' "
                    + "AND r.fechaReporteRecaudos IS NULL "
                    + "AND r.fechaYHora >= :fechaInicial "
                    + "AND r.fechaYHora <= :fechaFinal ";

            query = em.createQuery(consulta);

            query.setParameter("codOficina", oficina.getCodOficina());
            query.setParameter("tipoOficina", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA")));
            query.setParameter("fechaInicial", fechaInicial);
            query.setParameter("fechaFinal", fechaFinal);

            listaCopias = (List<ImpresionRCXFirmaDigital>) query.getResultList();

            if (listaCopias.isEmpty()) {
                return;
            }

            archivo = new File(rutaArchivo + "/" + nombreArchivo);

            if (!archivo.exists()) {
                archivo.createNewFile();
                escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
            } else {
                escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
            }
            for (ImpresionRCXFirmaDigital copia : listaCopias) {
                String linea = "";
                if (copia.getTipoRegistro().equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"))) {
                    linea += "1|";
                } else if (copia.getTipoRegistro().equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))) {
                    linea += "2|";
                } else if (copia.getTipoRegistro().equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"))) {
                    linea += "3|";
                }
                linea += "11|";
                linea += DateOperations.getFechaFormateada(copia.getFechaYHora(), "ddMMyyyy") + "|";

                if (copia.getTipoRegistro().equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"))) {
                    Rcd rcd = null;
                    SircRCD sircrcd = null;

                    rcd = buscarSerialRCD(copia.getSerial(), copia.getFechaInscripcion());
                    if (rcd == null) {
                        sircrcd = buscarSerialSircRCD(copia.getSerial(), copia.getFechaInscripcion());
                    }

                    if (rcd != null) {
                        linea += rcd.getSerial() != null ? ajustarLongitud(rcd.getSerial(), 10) + "|" : "|";
                        linea += rcd.getNumDocIdentidadFallecido() != null ? rcd.getNumDocIdentidadFallecido() + "|" : "|";
                        linea += rcd.getApellido1Fallecido() != null ? rcd.getApellido1Fallecido() + "|" : "|";
                        linea += rcd.getApellido2Fallecido() != null ? rcd.getApellido2Fallecido() + "|" : "|";
                        linea += rcd.getNombre1Fallecido() != null ? rcd.getNombre1Fallecido() + "|" : "|";
                        linea += rcd.getNombre2Fallecido() != null ? rcd.getNombre2Fallecido() + "|" : "|";
                        linea += rcd.getSexo() != null ? rcd.getSexo().getCodSexo() + "|" : "|";
                        linea += "0|";
                        linea += "|";

                        if (rcd.getClaseDocIdentidadFallecido() != null) {
                            if (rcd.getClaseDocIdentidadFallecido().getClaseDoc().equals(PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA"))) {
                                linea += "1|";
                            } else if (rcd.getClaseDocIdentidadFallecido().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))) {
                                SircTI sircTI = buscarDocumentoSircTI(rcd.getNumDocIdentidadFallecido());
                                if (sircTI != null && sircTI.getFechaNacimiento() != null) {
                                    linea += edad(DateOperations.getFechaFormateada(sircTI.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                                } else {
                                    linea += "1|";
                                }
                            } else if (rcd.getClaseDocIdentidadFallecido().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                                SircRCNNuip sircNuip = buscarDocumentoSircRCNNuip(rcd.getNumDocIdentidadFallecido());
                                if (sircNuip != null && sircNuip.getFechaNacimiento() != null) {
                                    linea += edad(DateOperations.getFechaFormateada(sircNuip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                                } else {
                                    SircRCNNip sircNip = buscarDocumentoSircRCNNip(rcd.getNumDocIdentidadFallecido());
                                    if (sircNip != null && sircNip.getFechaNacimiento() != null) {
                                        linea += edad(DateOperations.getFechaFormateada(sircNip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                                    } else {
                                        linea += "1|";
                                    }
                                }
                            } else {
                                linea += "1|";
                            }
                        } else {
                            linea += "1|";
                        }
                    } else if (sircrcd != null) {
                        linea += sircrcd.getSerial() != null ? ajustarLongitud(rcd.getSerial(), 10) + "|" : "|";
                        linea += sircrcd.getNumDocIdentidadFallecido() != null ? sircrcd.getNumDocIdentidadFallecido() + "|" : "|";
                        linea += sircrcd.getApellido1Fallecido() != null ? sircrcd.getApellido1Fallecido() + "|" : "|";
                        linea += sircrcd.getApellido2Fallecido() != null ? sircrcd.getApellido2Fallecido() + "|" : "|";
                        linea += sircrcd.getNombre1Fallecido() != null ? sircrcd.getNombre1Fallecido() + "|" : "|";
                        linea += sircrcd.getNombre2Fallecido() != null ? sircrcd.getNombre2Fallecido() + "|" : "|";
                        linea += sircrcd.getSexo() != null ? sircrcd.getSexo() + "|" : "|";
                        linea += "0|";
                        linea += "|";
                        if (sircrcd.getClaseDocIdentidadFallecido() != null && sircrcd.getClaseDocIdentidadFallecido().equals(PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA"))) {
                            linea += "1|";
                        } else if (sircrcd.getClaseDocIdentidadFallecido() != null && sircrcd.getClaseDocIdentidadFallecido().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))) {
                            SircTI sircTI = buscarDocumentoSircTI(sircrcd.getNumDocIdentidadFallecido());
                            if (sircTI != null && sircTI.getFechaNacimiento() != null) {
                                linea += edad(DateOperations.getFechaFormateada(sircTI.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                            } else {
                                linea += "1|";
                            }
                        } else if (sircrcd.getClaseDocIdentidadFallecido() != null && sircrcd.getClaseDocIdentidadFallecido().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                            SircRCNNuip sircNuip = buscarDocumentoSircRCNNuip(sircrcd.getNumDocIdentidadFallecido());
                            if (sircNuip != null && sircNuip.getFechaNacimiento() != null) {
                                linea += edad(DateOperations.getFechaFormateada(sircNuip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                            } else {
                                SircRCNNip sircNip = buscarDocumentoSircRCNNip(sircrcd.getNumDocIdentidadFallecido());
                                if (sircNip != null && sircNip.getFechaNacimiento() != null) {
                                    linea += edad(DateOperations.getFechaFormateada(sircNip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                                } else {
                                    linea += "1|";
                                }
                            }
                        } else {
                            linea += "1|";
                        }
                    } else {
                        linea += ajustarLongitud(copia.getSerial(), 10) + "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "0|";
                        linea += "|";
                        linea += "|";
                    }
                }

                if (copia.getTipoRegistro().equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))) {
                    Rcm rcm = null;
                    SircRCM sircrcm = null;

                    rcm = buscarSerialRCM(copia.getSerial(), copia.getFechaInscripcion());
                    if (rcm == null) {
                        sircrcm = buscarSerialSircRCM(copia.getSerial(), copia.getFechaInscripcion());
                    }

                    if (rcm != null) {
                        linea += rcm.getSerial() != null ? ajustarLongitud(rcm.getSerial(), 10) + "|" : "|";
                        linea += rcm.getNumDocContrayente() != null ? rcm.getNumDocContrayente() + "|" : "|";
                        linea += rcm.getPrimerApellidoContrayente() != null ? rcm.getPrimerApellidoContrayente() + "|" : "|";
                        linea += rcm.getSegundoApellidoContrayente() != null ? rcm.getSegundoApellidoContrayente() + "|" : "|";
                        linea += rcm.getPrimerNombreContrayente() != null ? rcm.getPrimerNombreContrayente() + "|" : "|";
                        linea += rcm.getSegundoNombreContrayente() != null ? rcm.getSegundoNombreContrayente() + "|" : "|";
                        linea += PropertyGetter.getConfigProperty("SEXO_MASCULINO") + "|";
                        linea += "0|";
                        linea += "|";

                        if (rcm.getClaseDocContrayente().getClaseDoc() != null && rcm.getClaseDocContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA"))) {
                            linea += "1|";
                        } else if (rcm.getClaseDocContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))) {
                            SircTI sircTI = buscarDocumentoSircTI(rcm.getNumDocContrayente());
                            if (sircTI != null && sircTI.getFechaNacimiento() != null) {
                                linea += edad(DateOperations.getFechaFormateada(sircTI.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                            } else {
                                linea += "1|";
                            }
                        } else if (rcm.getClaseDocContrayente().getClaseDoc() != null && rcm.getClaseDocContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                            SircRCNNuip sircNuip = buscarDocumentoSircRCNNuip(rcm.getNumDocContrayente());
                            if (sircNuip != null && sircNuip.getFechaNacimiento() != null) {
                                linea += edad(DateOperations.getFechaFormateada(sircNuip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                            } else {
                                SircRCNNip sircNip = buscarDocumentoSircRCNNip(rcm.getNumDocContrayente());
                                if (sircNip != null && sircNip.getFechaNacimiento() != null) {
                                    linea += edad(DateOperations.getFechaFormateada(sircNip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                                } else {
                                    linea += "1|";
                                }
                            }
                        } else {
                            linea += "1|";
                        }
                    } else if (sircrcm != null) {
                        linea += sircrcm.getSerial() != null ? ajustarLongitud(sircrcm.getSerial(), 10) + "|" : "|";
                        linea += sircrcm.getNumDocContrayente() != null ? sircrcm.getNumDocContrayente() + "|" : "|";
                        linea += sircrcm.getPrimerApellidoContrayente() != null ? sircrcm.getPrimerApellidoContrayente() + "|" : "|";
                        linea += sircrcm.getSegundoApellidoContrayente() != null ? sircrcm.getSegundoApellidoContrayente() + "|" : "|";
                        linea += sircrcm.getPrimerNombreContrayente() != null ? sircrcm.getPrimerNombreContrayente() + "|" : "|";
                        linea += sircrcm.getSegundoNombreContrayente() != null ? sircrcm.getSegundoNombreContrayente() + "|" : "|";
                        linea += PropertyGetter.getConfigProperty("SEXO_MASCULINO") + "|";
                        linea += "0|";
                        linea += "|";

                        if (sircrcm.getClaseDocContrayente() != null && sircrcm.getClaseDocContrayente().equals(PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA"))) {
                            linea += "1|";
                        } else if (sircrcm.getClaseDocContrayente() != null && sircrcm.getClaseDocContrayente().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))) {
                            SircTI sircTI = buscarDocumentoSircTI(sircrcm.getNumDocContrayente());
                            if (sircTI != null && sircTI.getFechaNacimiento() != null) {
                                linea += edad(DateOperations.getFechaFormateada(sircTI.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                            } else {
                                linea += "1|";
                            }
                        } else if (sircrcm.getClaseDocContrayente() != null && sircrcm.getClaseDocContrayente().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                            SircRCNNuip sircNuip = buscarDocumentoSircRCNNuip(sircrcm.getNumDocContrayente());
                            if (sircNuip != null && sircNuip.getFechaNacimiento() != null) {
                                linea += edad(DateOperations.getFechaFormateada(sircNuip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                            } else {
                                SircRCNNip sircNip = buscarDocumentoSircRCNNip(sircrcm.getNumDocContrayente());
                                if (sircNip != null && sircNip.getFechaNacimiento() != null) {
                                    linea += edad(DateOperations.getFechaFormateada(sircNip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                                } else {
                                    linea += "1|";
                                }
                            }
                        } else {
                            linea += "|";
                        }
                    } else {
                        linea += ajustarLongitud(copia.getSerial(), 10) + "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "0|";
                        linea += "|";
                        linea += "|";
                    }
                }

                if (copia.getTipoRegistro().equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"))) {
                    Rcn rcn = null;
                    SircRCNNuip sircnuip = null;
                    SircRCNNip sircnip = null;

                    rcn = buscarSerialRCN(copia.getSerial(), copia.getFechaInscripcion());
                    if (rcn == null) {
                        sircnuip = buscarSerialSircRCNNuip(copia.getSerial(), copia.getFechaInscripcion());
                        if (sircnuip == null) {
                            sircnip = buscarSerialSircRCNNip(copia.getSerial(), copia.getFechaInscripcion());
                        }
                    }

                    if (rcn != null) {
                        linea += rcn.getSerial() != null ? ajustarLongitud(rcn.getSerial(), 10) + "|" : "|";
                        linea += rcn.getNumeroDocIdentidadInscrito() != null ? rcn.getNumeroDocIdentidadInscrito() + "|" : "|";
                        linea += rcn.getPrimerApellidoInscrito() != null ? rcn.getPrimerApellidoInscrito() + "|" : "|";
                        linea += rcn.getSegundoApellidoInscrito() != null ? rcn.getSegundoApellidoInscrito() + "|" : "|";
                        linea += rcn.getPrimerNombreInscrito() != null ? rcn.getPrimerNombreInscrito() + "|" : "|";
                        linea += rcn.getSegundoNombreInscrito() != null ? rcn.getSegundoNombreInscrito() + "|" : "|";
                        linea += rcn.getSexo() != null ? rcn.getSexo().getCodSexo() + "|" : "|";
                        linea += "0|";
                        linea += "|";

                        if (rcn.getFechaNacimientoInscrito() != null) {
                            linea += edad(DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                        } else {
                            linea += "1|";
                        }
                    } else if (sircnuip != null) {
                        linea += sircnuip.getSerial() != null ? ajustarLongitud(sircnuip.getSerial(), 10) + "|" : "|";
                        linea += sircnuip.getNUIPNumerico() != null ? sircnuip.getNUIPNumerico() + "|" : "|";
                        linea += sircnuip.getApellido1() != null ? sircnuip.getApellido1() + "|" : "|";
                        linea += sircnuip.getApellido2() != null ? sircnuip.getApellido2() + "|" : "|";
                        linea += sircnuip.getNombre1() != null ? sircnuip.getNombre1() + "|" : "|";
                        linea += sircnuip.getNombre2() != null ? sircnuip.getNombre2() + "|" : "|";
                        linea += sircnuip.getSexo() != null ? sircnuip.getSexo() + "|" : "|";
                        linea += "0|";
                        linea += "|";

                        if (sircnuip.getFechaNacimiento() != null) {
                            linea += edad(DateOperations.getFechaFormateada(sircnuip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                        } else {
                            linea += "1|";
                        }
                    } else if (sircnip != null) {
                        linea += sircnip.getSerial() != null ? ajustarLongitud(sircnip.getSerial(), 10) + "|" : "|";
                        linea += sircnip.getNip() != null ? sircnip.getNip() + "|" : "|";
                        linea += sircnip.getApellido1() != null ? sircnip.getApellido1() + "|" : "|";
                        linea += sircnip.getApellido2() != null ? sircnip.getApellido2() + "|" : "|";
                        linea += sircnip.getNombre1() != null ? sircnip.getNombre1() + "|" : "|";
                        linea += sircnip.getNombre2() != null ? sircnip.getNombre2() + "|" : "|";
                        linea += sircnip.getSexo() != null ? sircnip.getSexo() + "|" : "|";
                        linea += "0|";
                        linea += "|";

                        if (sircnip.getFechaNacimiento() != null) {
                            linea += edad(DateOperations.getFechaFormateada(sircnip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                        } else {
                            linea += "1|";
                        }
                    } else {
                        linea += ajustarLongitud(copia.getSerial(), 10) + "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "0|";
                        linea += "|";
                        linea += "|";
                    }
                }

                linea += copia.getCodOficinaUsuario() + "|";
                linea += DateOperations.getFechaFormateada(copia.getFechaYHora(), "yyyyMMdd") + "|";

                //buscar información de pagos
                JpaGenericController<InformacionPago> jpaPago = new JpaGenericController<InformacionPago>(InformacionPago.class);
                InformacionPago pago = jpaPago.find("InformacionPago.findByTipoIdRegistro", new String[]{"tipoSolicitud", "idRegistro"}, new Short("2"), copia.getId());
                if (pago != null) {
                    linea += pago.getTipoPago1() != null ? String.valueOf(pago.getTipoPago1()) + "|" : "0|";
                    linea += pago.getIdBanco1() != null ? String.valueOf(pago.getIdBanco1()) + "|" : "0|";
                    linea += pago.getPin1() != null ? String.valueOf(pago.getPin1()) + "|" : "0|";
                    linea += pago.getFechaPago1() != null ? DateOperations.getFechaFormateada(pago.getFechaPago1(), "yyyyMMdd") + "|" : "|";
                    linea += pago.getSucursal1() != null ? pago.getSucursal1() + "|" : "0|";
                    linea += pago.getTotal1() != null ? String.valueOf(pago.getTotal1()).replaceAll(",", ".") + "|" : "0|";

                    linea += pago.getTipoPago2() != null ? String.valueOf(pago.getTipoPago2()) + "|" : "|";
                    linea += pago.getIdBanco2() != null ? String.valueOf(pago.getIdBanco2()) + "|" : "|";
                    linea += pago.getPin2() != null ? String.valueOf(pago.getPin2()) + "|" : "|";
                    linea += pago.getFechaPago2() != null ? DateOperations.getFechaFormateada(pago.getFechaPago2(), "yyyyMMdd") + "|" : "|";
                    linea += pago.getSucursal2() != null ? pago.getSucursal2() + "|" : "|";
                    linea += pago.getTotal2() != null ? String.valueOf(pago.getTotal2()).replaceAll(",", ".") + "|" : "|";

                    linea += pago.getTipoPago3() != null ? String.valueOf(pago.getTipoPago3()) + "|" : "|";
                    linea += pago.getIdBanco3() != null ? String.valueOf(pago.getIdBanco3()) + "|" : "|";
                    linea += pago.getPin3() != null ? String.valueOf(pago.getPin3()) + "|" : "|";
                    linea += pago.getFechaPago3() != null ? DateOperations.getFechaFormateada(pago.getFechaPago3(), "yyyyMMdd") + "|" : "|";
                    linea += pago.getSucursal3() != null ? pago.getSucursal3() + "|" : "|";
                    linea += pago.getTotal3() != null ? String.valueOf(pago.getTotal3()).replaceAll(",", ".") + "|" : "|";

                    linea += pago.getAdhesivo() != null ? String.valueOf(pago.getAdhesivo()) : "";
                } else {
                    linea += "0|0|||||||||||||||||";
                }

                if (totalLineas > 0) {
                    escritura.write("\r\n");
                }
                totalLineas++;
                escritura.write(linea);
            }
        } catch (Exception ex) {
            Logger.getLogger(CtrlArchivosRecaudos.class.getName()).log(Level.SEVERE, null, ex);
        }finally{
            try{
                if(escritura != null){
                    escritura.close();
                }
            }catch(Exception ex){
                
            }
        }
    }

    /**
     * Incluir en el archivo de cada oficina los datos correspondientes a los
     * seriales anulados en el periodo
     *
     * @param oficina Ofcina para la cual se buscan los registros
     *
     * Fecha Creación: 18/02/2016
     *
     * Modificado: incluir en el archivo con destino a recaudos la información
     * de pagos que se encuentre en la tabla informacionPago para el certificado
     * producido manualmente, se debe tener en cuenta que si en la tabla se
     * encuentra más de un registro de pagos para el certificado se deben
     * reportar en líneas independientes en el archivo de recaudos.
     *
     * Fecha modificación: 18/08/2016
     *
     * Modificado:incluir en el archivo con destino a recaudos la información de
     * pagos para el certificado producido digitalmente. El valor del
     * certificado se obtiene de la tabla oficina.
     *
     * Fecha modificación: 19/08/2016
     *
     */
    public void generarArchivoCertificados(Oficina oficina) {
        BufferedWriter escritura = null;
    
        try {

            String consulta;
            Query query;

            JpaGenericController<Certificacion> jpaImpresion = new JpaGenericController<Certificacion>(Certificacion.class);
            EntityManager em = jpaImpresion.getEntityManager();

            consulta = "SELECT r FROM Certificacion r "
                    + "WHERE r.oficinaSolicitante.codOficina = :codOficina "
                    + "AND r.oficinaSolicitante.tipoOficina.tipoOficina in (:tipoOficina) "
                    + "AND r.certificacionDigital = 'SI' "
                    + "AND r.fechaReporteRecaudos IS NULL "
                    + "AND r.fechaExpedicion >= :fechaInicial "
                    + "AND r.fechaExpedicion <= :fechaFinal ";

            query = em.createQuery(consulta);

            query.setParameter("codOficina", oficina.getCodOficina());
            query.setParameter("tipoOficina", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA")));
            query.setParameter("fechaInicial", fechaInicial);
            query.setParameter("fechaFinal", fechaFinal);

            listaCertificacion1 = (List<Certificacion>) query.getResultList();

            consulta = "SELECT r FROM Certificacion r "
                    + "WHERE r.oficinaExpide.codOficina = :codOficina "
                    + "AND r.oficinaExpide.tipoOficina.tipoOficina in (:tipoOficina) "
                    + "AND (r.certificacionDigital IS NULL OR r.certificacionDigital not in ('SI')) "
                    + "AND r.fechaReporteRecaudos IS NULL "
                    + "AND r.fechaExpedicion >= :fechaInicial "
                    + "AND r.fechaExpedicion <= :fechaFinal ";

            query = em.createQuery(consulta);

            query.setParameter("codOficina", oficina.getCodOficina());
            query.setParameter("tipoOficina", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"),
                    PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA")));
            query.setParameter("fechaInicial", fechaInicial);
            query.setParameter("fechaFinal", fechaFinal);

            listaCertificacion2 = (List<Certificacion>) query.getResultList();

            if (listaCertificacion1.isEmpty() && listaCertificacion2.isEmpty()) {
                return;
            }

            for (int i = 0; i < listaCertificacion2.size(); i++) {
                listaCertificacion1.add(listaCertificacion2.get(i));
            }

            archivo = new File(rutaArchivo + "/" + nombreArchivo);

            if (!archivo.exists()) {
                archivo.createNewFile();
                escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
            } else {
                escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
            }
            for (Certificacion certificado : listaCertificacion1) {
                String linea = "";
                if (certificado.getTipoRegistro().equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"))) {
                    linea += "1|";
                } else if (certificado.getTipoRegistro().equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))) {
                    linea += "2|";
                } else if (certificado.getTipoRegistro().equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"))) {
                    linea += "3|";
                }
                linea += "11|";
                linea += DateOperations.getFechaFormateada(certificado.getFechaExpedicion(), "ddMMyyyy") + "|";

                if (certificado.getTipoRegistro().equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"))) {
                    Rcd rcd = null;
                    SircRCD sircrcd = null;

                    rcd = buscarSerialRCD(certificado.getSerial(), certificado.getFechaInscripcion());
                    if (rcd == null) {
                        sircrcd = buscarSerialSircRCD(certificado.getSerial(), certificado.getFechaInscripcion());
                    }

                    if (rcd != null) {
                        linea += rcd.getSerial() != null ? ajustarLongitud(rcd.getSerial(), 10) + "|" : "|";
                        linea += rcd.getNumDocIdentidadFallecido() != null ? rcd.getNumDocIdentidadFallecido() + "|" : "|";
                        linea += rcd.getApellido1Fallecido() != null ? rcd.getApellido1Fallecido() + "|" : "|";
                        linea += rcd.getApellido2Fallecido() != null ? rcd.getApellido2Fallecido() + "|" : "|";
                        linea += rcd.getNombre1Fallecido() != null ? rcd.getNombre1Fallecido() + "|" : "|";
                        linea += rcd.getNombre2Fallecido() != null ? rcd.getNombre2Fallecido() + "|" : "|";
                        linea += rcd.getSexo() != null ? rcd.getSexo().getCodSexo() + "|" : "|";
                        linea += "0|";
                        linea += "|";

                        if (rcd.getClaseDocIdentidadFallecido() != null && rcd.getClaseDocIdentidadFallecido().getClaseDoc().equals(PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA"))) {
                            linea += "1|";
                        } else if (rcd.getClaseDocIdentidadFallecido() != null && rcd.getClaseDocIdentidadFallecido().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))) {
                            SircTI sircTI = buscarDocumentoSircTI(rcd.getNumDocIdentidadFallecido());
                            if (sircTI != null && sircTI.getFechaNacimiento() != null) {
                                linea += edad(DateOperations.getFechaFormateada(sircTI.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                            } else {
                                linea += "1|";
                            }
                        } else if (rcd.getClaseDocIdentidadFallecido() != null && rcd.getClaseDocIdentidadFallecido().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                            SircRCNNuip sircNuip = buscarDocumentoSircRCNNuip(rcd.getNumDocIdentidadFallecido());
                            if (sircNuip != null && sircNuip.getFechaNacimiento() != null) {
                                linea += edad(DateOperations.getFechaFormateada(sircNuip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                            } else {
                                SircRCNNip sircNip = buscarDocumentoSircRCNNip(rcd.getNumDocIdentidadFallecido());
                                if (sircNip != null && sircNip.getFechaNacimiento() != null) {
                                    linea += edad(DateOperations.getFechaFormateada(sircNip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                                } else {
                                    linea += "1|";
                                }
                            }
                        } else {
                            linea += "1|";
                        }
                    } else if (sircrcd != null) {
                        linea += sircrcd.getSerial() != null ? ajustarLongitud(rcd.getSerial(), 10) + "|" : "|";
                        linea += sircrcd.getNumDocIdentidadFallecido() != null ? sircrcd.getNumDocIdentidadFallecido() + "|" : "|";
                        linea += sircrcd.getApellido1Fallecido() != null ? sircrcd.getApellido1Fallecido() + "|" : "|";
                        linea += sircrcd.getApellido2Fallecido() != null ? sircrcd.getApellido2Fallecido() + "|" : "|";
                        linea += sircrcd.getNombre1Fallecido() != null ? sircrcd.getNombre1Fallecido() + "|" : "|";
                        linea += sircrcd.getNombre2Fallecido() != null ? sircrcd.getNombre2Fallecido() + "|" : "|";
                        linea += sircrcd.getSexo() != null ? sircrcd.getSexo() + "|" : "|";
                        linea += "0|";
                        linea += "|";
                        if (sircrcd.getClaseDocIdentidadFallecido() != null && sircrcd.getClaseDocIdentidadFallecido().equals(PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA"))) {
                            linea += "1|";
                        } else if (sircrcd.getClaseDocIdentidadFallecido().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))) {
                            SircTI sircTI = buscarDocumentoSircTI(sircrcd.getNumDocIdentidadFallecido());
                            if (sircTI != null && sircTI.getFechaNacimiento() != null) {
                                linea += edad(DateOperations.getFechaFormateada(sircTI.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                            } else {
                                linea += "1|";
                            }
                        } else if (sircrcd.getClaseDocIdentidadFallecido() != null && sircrcd.getClaseDocIdentidadFallecido().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                            SircRCNNuip sircNuip = buscarDocumentoSircRCNNuip(sircrcd.getNumDocIdentidadFallecido());
                            if (sircNuip != null && sircNuip.getFechaNacimiento() != null) {
                                linea += edad(DateOperations.getFechaFormateada(sircNuip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                            } else {
                                SircRCNNip sircNip = buscarDocumentoSircRCNNip(sircrcd.getNumDocIdentidadFallecido());
                                if (sircNip != null && sircNip.getFechaNacimiento() != null) {
                                    linea += edad(DateOperations.getFechaFormateada(sircNip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                                } else {
                                    linea += "1|";
                                }
                            }
                        } else {
                            linea += "1|";
                        }
                    } else {
                        linea += ajustarLongitud(certificado.getSerial(), 10) + "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "0|";
                        linea += "|";
                        linea += "|";
                    }
                }

                if (certificado.getTipoRegistro().equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"))) {
                    Rcm rcm = null;
                    SircRCM sircrcm = null;

                    rcm = buscarSerialRCM(certificado.getSerial(), certificado.getFechaInscripcion());
                    if (rcm == null) {
                        sircrcm = buscarSerialSircRCM(certificado.getSerial(), certificado.getFechaInscripcion());
                    }

                    if (rcm != null) {
                        linea += rcm.getSerial() != null ? ajustarLongitud(rcm.getSerial(), 10) + "|" : "|";
                        linea += rcm.getNumDocContrayente() != null ? rcm.getNumDocContrayente() + "|" : "|";
                        linea += rcm.getPrimerApellidoContrayente() != null ? rcm.getPrimerApellidoContrayente() + "|" : "|";
                        linea += rcm.getSegundoApellidoContrayente() != null ? rcm.getSegundoApellidoContrayente() + "|" : "|";
                        linea += rcm.getPrimerNombreContrayente() != null ? rcm.getPrimerNombreContrayente() + "|" : "|";
                        linea += rcm.getSegundoNombreContrayente() != null ? rcm.getSegundoNombreContrayente() + "|" : "|";
                        linea += PropertyGetter.getConfigProperty("SEXO_MASCULINO") + "|";
                        linea += "0|";
                        linea += "|";

                        if (rcm.getClaseDocContrayente() != null && rcm.getClaseDocContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA"))) {
                            linea += "1|";
                        } else if (rcm.getClaseDocContrayente() != null && rcm.getClaseDocContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))) {
                            SircTI sircTI = buscarDocumentoSircTI(rcm.getNumDocContrayente());
                            if (sircTI != null && sircTI.getFechaNacimiento() != null) {
                                linea += edad(DateOperations.getFechaFormateada(sircTI.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                            } else {
                                linea += "1|";
                            }
                        } else if (rcm.getClaseDocContrayente() != null && rcm.getClaseDocContrayente().getClaseDoc().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                            SircRCNNuip sircNuip = buscarDocumentoSircRCNNuip(rcm.getNumDocContrayente());
                            if (sircNuip != null && sircNuip.getFechaNacimiento() != null) {
                                linea += edad(DateOperations.getFechaFormateada(sircNuip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                            } else {
                                SircRCNNip sircNip = buscarDocumentoSircRCNNip(rcm.getNumDocContrayente());
                                if (sircNip != null && sircNip.getFechaNacimiento() != null) {
                                    linea += edad(DateOperations.getFechaFormateada(sircNip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                                } else {
                                    linea += "1|";
                                }
                            }
                        } else {
                            linea += "1|";
                        }
                    } else if (sircrcm != null) {
                        linea += sircrcm.getSerial() != null ? ajustarLongitud(sircrcm.getSerial(), 10) + "|" : "|";
                        linea += sircrcm.getNumDocContrayente() != null ? sircrcm.getNumDocContrayente() + "|" : "|";
                        linea += sircrcm.getPrimerApellidoContrayente() != null ? sircrcm.getPrimerApellidoContrayente() + "|" : "|";
                        linea += sircrcm.getSegundoApellidoContrayente() != null ? sircrcm.getSegundoApellidoContrayente() + "|" : "|";
                        linea += sircrcm.getPrimerNombreContrayente() != null ? sircrcm.getPrimerNombreContrayente() + "|" : "|";
                        linea += sircrcm.getSegundoNombreContrayente() != null ? sircrcm.getSegundoNombreContrayente() + "|" : "|";
                        linea += PropertyGetter.getConfigProperty("SEXO_MASCULINO") + "|";
                        linea += "0|";
                        linea += "|";

                        if (sircrcm.getClaseDocContrayente() != null && sircrcm.getClaseDocContrayente().equals(PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA"))) {
                            linea += "1|";
                        } else if (sircrcm.getClaseDocContrayente() != null && sircrcm.getClaseDocContrayente().equals(PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD"))) {
                            SircTI sircTI = buscarDocumentoSircTI(sircrcm.getNumDocContrayente());
                            if (sircTI != null && sircTI.getFechaNacimiento() != null) {
                                linea += edad(DateOperations.getFechaFormateada(sircTI.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                            } else {
                                linea += "1|";
                            }
                        } else if (sircrcm.getClaseDocContrayente() != null && sircrcm.getClaseDocContrayente().equals(PropertyGetter.getConfigProperty("REGISTRO_CIVIL"))) {
                            SircRCNNuip sircNuip = buscarDocumentoSircRCNNuip(sircrcm.getNumDocContrayente());
                            if (sircNuip != null && sircNuip.getFechaNacimiento() != null) {
                                linea += edad(DateOperations.getFechaFormateada(sircNuip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                            } else {
                                SircRCNNip sircNip = buscarDocumentoSircRCNNip(sircrcm.getNumDocContrayente());
                                if (sircNip != null && sircNip.getFechaNacimiento() != null) {
                                    linea += edad(DateOperations.getFechaFormateada(sircNip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                                } else {
                                    linea += "1|";
                                }
                            }
                        } else {
                            linea += "1|";
                        }
                    } else {
                        linea += ajustarLongitud(certificado.getSerial(), 10) + "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "0|";
                        linea += "|";
                        linea += "|";
                    }
                }

                if (certificado.getTipoRegistro().equals(PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"))) {
                    Rcn rcn = null;
                    SircRCNNuip sircnuip = null;
                    SircRCNNip sircnip = null;

                    if (certificado.getCertificacionDigital() != null
                            && certificado.getCertificacionDigital().trim().equals("1")) {
                        rcn = buscarSerialRCN(certificado.getSerial(), certificado.getFechaInscripcion());
                        if (rcn == null) {
                            sircnuip = buscarSerialSircRCNNuip(certificado.getSerial(), certificado.getFechaInscripcion());
                            if (sircnuip == null) {
                                sircnip = buscarSerialSircRCNNip(certificado.getSerial(), certificado.getFechaInscripcion());
                            }
                        }
                    } else {
                        rcn = buscarDocumentoRCN(certificado.getNumeroDocumento());
                        if (rcn == null) {
                            sircnuip = buscarDocumentoSircRCNNuip(certificado.getNumeroDocumento());
                            if (sircnuip == null) {
                                sircnip = buscarDocumentoSircRCNNip(certificado.getNumeroDocumento());
                            }
                        }
                    }
                    if (rcn != null) {
                        linea += rcn.getSerial() != null ? ajustarLongitud(rcn.getSerial(), 10) + "|" : "|";
                        linea += rcn.getNumeroDocIdentidadInscrito() != null ? rcn.getNumeroDocIdentidadInscrito() + "|" : "|";
                        linea += rcn.getPrimerApellidoInscrito() != null ? rcn.getPrimerApellidoInscrito() + "|" : "|";
                        linea += rcn.getSegundoApellidoInscrito() != null ? rcn.getSegundoApellidoInscrito() + "|" : "|";
                        linea += rcn.getPrimerNombreInscrito() != null ? rcn.getPrimerNombreInscrito() + "|" : "|";
                        linea += rcn.getSegundoNombreInscrito() != null ? rcn.getSegundoNombreInscrito() + "|" : "|";
                        linea += rcn.getSexo() != null ? rcn.getSexo().getCodSexo() + "|" : "|";
                        linea += "0|";
                        linea += "|";

                        if (rcn.getFechaNacimientoInscrito() != null) {
                            linea += edad(DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                        } else {
                            linea += "1|";
                        }
                    } else if (sircnuip != null) {
                        linea += sircnuip.getSerial() != null ? ajustarLongitud(sircnuip.getSerial(), 10) + "|" : "|";
                        linea += sircnuip.getNUIPNumerico() != null ? sircnuip.getNUIPNumerico() + "|" : "|";
                        linea += sircnuip.getApellido1() != null ? sircnuip.getApellido1() + "|" : "|";
                        linea += sircnuip.getApellido2() != null ? sircnuip.getApellido2() + "|" : "|";
                        linea += sircnuip.getNombre1() != null ? sircnuip.getNombre1() + "|" : "|";
                        linea += sircnuip.getNombre2() != null ? sircnuip.getNombre2() + "|" : "|";
                        linea += sircnuip.getSexo() != null ? sircnuip.getSexo() + "|" : "|";
                        linea += "0|";
                        linea += "|";

                        if (sircnuip.getFechaNacimiento() != null) {
                            linea += edad(DateOperations.getFechaFormateada(sircnuip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                        } else {
                            linea += "1|";
                        }
                    } else if (sircnip != null) {
                        linea += sircnip.getSerial() != null ? ajustarLongitud(sircnip.getSerial(), 10) + "|" : "|";
                        linea += sircnip.getNip() != null ? sircnip.getNip() + "|" : "|";
                        linea += sircnip.getApellido1() != null ? sircnip.getApellido1() + "|" : "|";
                        linea += sircnip.getApellido2() != null ? sircnip.getApellido2() + "|" : "|";
                        linea += sircnip.getNombre1() != null ? sircnip.getNombre1() + "|" : "|";
                        linea += sircnip.getNombre2() != null ? sircnip.getNombre2() + "|" : "|";
                        linea += sircnip.getSexo() != null ? sircnip.getSexo() + "|" : "|";
                        linea += "0|";
                        linea += "|";

                        if (sircnip.getFechaNacimiento() != null) {
                            linea += edad(DateOperations.getFechaFormateada(sircnip.getFechaNacimiento(), "dd/MM/yyyy")) < 18 ? "0|" : "1|";
                        } else {
                            linea += "1|";
                        }
                    } else {
                        linea += ajustarLongitud(certificado.getSerial(), 10) + "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "|";
                        linea += "0|";
                        linea += "|";
                        linea += "|";
                    }
                }

                linea += certificado.getOficinaExpide().getCodOficina() + "|";
                linea += DateOperations.getFechaFormateada(certificado.getFechaExpedicion(), "yyyyMMdd") + "|";
                //buscar información de pagos

                if (certificado.getCertificacionDigital() == null) {
                    certificado.setCertificacionDigital("NO");
                }

                if (certificado.getCertificacionDigital().equals("SI")) {
                    linea += "1|";
                    linea += "0|";
                    linea += "0|";
                    linea += DateOperations.getFechaFormateada(certificado.getFechaExpedicion(), "yyyyMMdd") + "|";
                    linea += "0|";
                    linea += oficina.getValorCertificado() != null ? String.valueOf(oficina.getValorCertificado()).replaceAll(",", ".") + "|" : "0|";
                    linea += "||||||||||||";
                    if (totalLineas > 0) {
                        escritura.write("\r\n");
                    }
                    totalLineas++;
                    escritura.write(linea);
                } else {
                    JpaGenericController<InformacionPago> jpaPago = new JpaGenericController<InformacionPago>(InformacionPago.class);
                    List<InformacionPago> listaPagos = jpaPago.findQuery("InformacionPago.findByTipoIdRegistro", new String[]{"tipoSolicitud", "idRegistro"}, new Short("1"), certificado.getId());
                    if (!listaPagos.isEmpty()) {
                        for (InformacionPago pago : listaPagos) {
                            String lineaPago = linea;
                            lineaPago += pago.getTipoPago1() != null ? String.valueOf(pago.getTipoPago1()) + "|" : "0|";
                            lineaPago += pago.getIdBanco1() != null ? String.valueOf(pago.getIdBanco1()) + "|" : "0|";
                            lineaPago += pago.getPin1() != null ? String.valueOf(pago.getPin1()) + "|" : "0|";
                            lineaPago += pago.getFechaPago1() != null ? DateOperations.getFechaFormateada(pago.getFechaPago1(), "yyyyMMdd") + "|" : "|";
                            lineaPago += pago.getSucursal1() != null ? pago.getSucursal1() + "|" : "0|";
                            lineaPago += pago.getTotal1() != null ? String.valueOf(pago.getTotal1()).replaceAll(",", ".") + "|" : "0|";

                            lineaPago += pago.getTipoPago2() != null ? String.valueOf(pago.getTipoPago2()) + "|" : "|";
                            lineaPago += pago.getIdBanco2() != null ? String.valueOf(pago.getIdBanco2()) + "|" : "|";
                            lineaPago += pago.getPin2() != null ? String.valueOf(pago.getPin2()) + "|" : "|";
                            lineaPago += pago.getFechaPago2() != null ? DateOperations.getFechaFormateada(pago.getFechaPago2(), "yyyyMMdd") + "|" : "|";
                            lineaPago += pago.getSucursal2() != null ? pago.getSucursal2() + "|" : "|";
                            lineaPago += pago.getTotal2() != null ? String.valueOf(pago.getTotal2()).replaceAll(",", ".") + "|" : "|";

                            lineaPago += pago.getTipoPago3() != null ? String.valueOf(pago.getTipoPago3()) + "|" : "|";
                            lineaPago += pago.getIdBanco3() != null ? String.valueOf(pago.getIdBanco3()) + "|" : "|";
                            lineaPago += pago.getPin3() != null ? String.valueOf(pago.getPin3()) + "|" : "|";
                            lineaPago += pago.getFechaPago3() != null ? DateOperations.getFechaFormateada(pago.getFechaPago3(), "yyyyMMdd") + "|" : "|";
                            lineaPago += pago.getSucursal3() != null ? pago.getSucursal3() + "|" : "|";
                            lineaPago += pago.getTotal3() != null ? String.valueOf(pago.getTotal3()).replaceAll(",", ".") + "|" : "|";

                            lineaPago += pago.getAdhesivo() != null ? String.valueOf(pago.getAdhesivo()) : "";
                            if (totalLineas > 0) {
                                escritura.write("\r\n");
                            }
                            totalLineas++;
                            escritura.write(lineaPago);
                        }
                    } else {
                        linea += "0|0|||||||||||||||||";
                        if (totalLineas > 0) {
                            escritura.write("\r\n");
                        }
                        totalLineas++;
                        escritura.write(linea);
                    }
                }

            }
        } catch (Exception ex) {
            Logger.getLogger(CtrlArchivosRecaudos.class.getName()).log(Level.SEVERE, null, ex);
        }finally{
            try{
                if(escritura != null){
                    escritura.close();
                }
            }catch(Exception ex){
                
            }
        }
    }

    /**
     * Componer y enviar el correo con los archivos generados a los correos
     * electrónicos definidos para cada oficina
     *
     * @param oficina Oficina que se procesa
     *
     * Fecha Creación: 19/02/2016
     */
    private void generarCorreo(Oficina oficina) {
        JpaGenericController<TextoCorreo> daoCorreo = new JpaGenericController<TextoCorreo>(TextoCorreo.class);
        TextoCorreo textoCorreo = daoCorreo.find("TextoCorreo.findByCodCorreo", new String[]{"codCorreo"}, PropertyGetter.getConfigProperty("CODIGO_CORREO_ARCHIVO_RECAUDOS"));

        EnvioCorreo correo = new EnvioCorreo();
        //Contenido del correo.        
        String texto = textoCorreo.getTextoCorreo();

        try {

            texto = texto.replace("@tipoPeriodo", procesoDiario ? "diario" : "mensual");
            texto = texto.replace("@fechaFinal", DateOperations.getFechaFormateada(fechaFinal, "dd/MM/yyyy"));

            correo.setText(texto);

            //Se indica a quien va diregido el correo, el listado de correos para la copia, y el asunto del correo.
            List<String> buzones = null;
            if (oficina.getTipoOficina().getTipoOficina().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"))) {
                buzones = new LinkedList<String>(Arrays.asList(PropertyGetter.getConfigProperty("CORREO_RECAUDOS_CONSULADOS").split(";")));
            } else if (oficina.getTipoOficina().getTipoOficina().equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"))) {
                buzones = new LinkedList<String>(Arrays.asList(PropertyGetter.getConfigProperty("CORREO_RECAUDOS_NOTARIAS").split(";")));
            } else if (oficina.getCorreo() != null && !oficina.getCorreo().isEmpty()) {
                buzones = new LinkedList<String>(Arrays.asList(oficina.getCorreo().split(";")));
            }
            if (buzones != null && !buzones.isEmpty()) {
                String para = buzones.get(0);
                buzones.remove(0);
                List<String> copia = !buzones.isEmpty() ? buzones : null;
                correo.addAjunto(rutaArchivo, nombreArchivo);
                correo.prepararCorreo(para, copia, textoCorreo.getAsuntoCorreo());

                //Se envía el correo.
                correo.enviarCorreo();
            }
        } catch (Exception ex) {
            Logger.getLogger(CtrlArchivosRecaudos.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Actualizar el consecutivo de archivo para cada oficina y la fecha de
     * reporte en las tablas RCx y rangoSerialesAnulados
     *
     * Fecha Creación: 21/02/2016
     */
    private void actualizarDatos(Oficina oficina) {
        try {

            String consulta;
            Query query;

            JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
            EntityManager em = jpaRcd.getEntityManager();
            em.getTransaction().begin();

            if (procesoDiario) {
                consulta = "UPDATE Rcd r SET r.fechaReporteRecaudos = now() "
                        + "WHERE r.codOficinaRCD.codOficina = :codOficina "
                        + "AND r.estadoProceso.codEstados IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND ((r.fechaInscripcion >= :fechaInicial AND r.fechaInscripcion <= :fechaFinal) "
                        + "OR (r.fechaInscripcion < :fechaInicial "
                        + "AND ((r.fechaYHoraGrabacion >= :fechaInicial AND r.fechaYHoraGrabacion <= :fechaActual) "
                        + "OR (r.fechaActualizacion >= :fechaInicial AND r.fechaActualizacion <= :fechaActual))))";
            } else {
                consulta = "UPDATE Rcd r SET r.fechaReporteRecaudos = now() "
                        + "WHERE r.codOficinaRCD.codOficina = :codOficina "
                        + "AND r.estadoProceso.codEstados IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND r.fechaInscripcion < :fechaInicial  "
                        + "AND ((r.fechaYHoraGrabacion > :fechaFinal "
                        + "AND r.fechaYHoraGrabacion <= :fechaActual) "
                        + "OR (r.fechaActualizacion > :fechaFinal "
                        + "AND r.fechaActualizacion <= :fechaActual))";
            }
            query = em.createQuery(consulta);

            query.setParameter("codOficina", oficina.getCodOficina());
            if (procesoDiario) {
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG")));
            } else {
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"), PropertyGetter.getConfigProperty("ESTADO_OTORGADO")));
            }
            query.setParameter("evento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL")));
            query.setParameter("fechaInicial", fechaInicial);
            query.setParameter("fechaFinal", fechaFinal);
            query.setParameter("fechaActual", fechaActual);

            query.executeUpdate();

            if (!procesoDiario) {
                consulta = "UPDATE Rcd r "
                        + "SET r.estadoProceso = :nuevoEstado "
                        + "WHERE r.codOficinaRCD.codOficina = :codOficina "
                        + "AND r.estadoProceso.codEstados NOT IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaInscripcion < :fechaInicial ";

                query = em.createQuery(consulta);

                query.setParameter("nuevoEstado", new Estados(PropertyGetter.getConfigProperty("ESTADO_OTORGADO")));
                query.setParameter("codOficina", oficina.getCodOficina());
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"),
                        PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"),
                        PropertyGetter.getConfigProperty("ESTADO_OTORGADO"),
                        PropertyGetter.getConfigProperty("ESTADO_INVALIDO"),
                        PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO")));
                query.setParameter("evento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL")));
                query.setParameter("fechaInicial", fechaInicial);

                query.executeUpdate();
            }

            if (procesoDiario) {
                consulta = "UPDATE Rcm r  SET r.fechaReporteRecaudos = now() "
                        + "WHERE r.codOficinaRCM.codOficina = :codOficina "
                        + "AND r.estadoProceso.codEstados IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND ((r.fechaInscripcion >= :fechaInicial AND r.fechaInscripcion <= :fechaFinal) "
                        + "OR (r.fechaInscripcion < :fechaInicial "
                        + "AND ((r.fechaYHoraGrabacion >= :fechaInicial AND r.fechaYHoraGrabacion <= :fechaActual) "
                        + "OR (r.fechaActualizacion >= :fechaInicial AND r.fechaActualizacion <= :fechaActual))))";
            } else {
                consulta = "UPDATE Rcm r  SET r.fechaReporteRecaudos = now() "
                        + "WHERE r.codOficinaRCM.codOficina = :codOficina "
                        + "AND r.estadoProceso.codEstados IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND r.fechaInscripcion < :fechaInicial  "
                        + "AND ((r.fechaYHoraGrabacion > :fechaFinal "
                        + "AND r.fechaYHoraGrabacion <= :fechaActual) "
                        + "OR (r.fechaActualizacion > :fechaFinal "
                        + "AND r.fechaActualizacion <= :fechaActual))";
            }
            query = em.createQuery(consulta);

            query.setParameter("codOficina", oficina.getCodOficina());
            if (procesoDiario) {
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG")));
            } else {
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"), PropertyGetter.getConfigProperty("ESTADO_OTORGADO")));
            }
            query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG")));
            query.setParameter("evento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL")));
            query.setParameter("fechaInicial", fechaInicial);
            query.setParameter("fechaFinal", fechaFinal);
            query.setParameter("fechaActual", fechaActual);

            query.executeUpdate();

            if (!procesoDiario) {
                consulta = "UPDATE Rcm r "
                        + "SET r.estadoProceso = :nuevoEstado "
                        + "WHERE r.codOficinaRCM.codOficina = :codOficina "
                        + "AND r.estadoProceso.codEstados NOT IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaInscripcion < :fechaInicial ";

                query = em.createQuery(consulta);

                query.setParameter("nuevoEstado", new Estados(PropertyGetter.getConfigProperty("ESTADO_OTORGADO")));
                query.setParameter("codOficina", oficina.getCodOficina());
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"),
                        PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"),
                        PropertyGetter.getConfigProperty("ESTADO_OTORGADO"),
                        PropertyGetter.getConfigProperty("ESTADO_INVALIDO"),
                        PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO")));
                query.setParameter("evento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL")));
                query.setParameter("fechaInicial", fechaInicial);

                query.executeUpdate();
            }

            if (procesoDiario) {
                consulta = "UPDATE Rcn r  SET r.fechaReporteRecaudos = now() "
                        + "WHERE r.codOficina.codOficina = :codOficina "
                        + "AND r.estadoProceso.codEstados IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND ((r.fechaInscripcion >= :fechaInicial AND r.fechaInscripcion <= :fechaFinal) "
                        + "OR (r.fechaInscripcion < :fechaInicial "
                        + "AND ((r.fechaYHoraGrabacion >= :fechaInicial AND r.fechaYHoraGrabacion <= :fechaActual) "
                        + "OR (r.fechaActualizacion >= :fechaInicial AND r.fechaActualizacion <= :fechaActual))))";
            } else {
                consulta = "UPDATE Rcn r  SET r.fechaReporteRecaudos = now() "
                        + "WHERE r.codOficina.codOficina = :codOficina "
                        + "AND r.estadoProceso.codEstados IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND r.fechaInscripcion < :fechaInicial  "
                        + "AND ((r.fechaYHoraGrabacion > :fechaFinal "
                        + "AND r.fechaYHoraGrabacion <= :fechaActual) "
                        + "OR (r.fechaActualizacion > :fechaFinal "
                        + "AND r.fechaActualizacion <= :fechaActual))";
            }
            query = em.createQuery(consulta);

            query.setParameter("codOficina", oficina.getCodOficina());
            if (procesoDiario) {
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG")));
            } else {
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"), PropertyGetter.getConfigProperty("ESTADO_OTORGADO")));
            }
            query.setParameter("evento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL")));
            query.setParameter("fechaInicial", fechaInicial);
            query.setParameter("fechaFinal", fechaFinal);
            query.setParameter("fechaActual", fechaActual);

            query.executeUpdate();

            if (!procesoDiario) {
                consulta = "UPDATE Rcn r "
                        + "SET r.estadoProceso = :nuevoEstado "
                        + "WHERE r.codOficina.codOficina = :codOficina "
                        + "AND r.estadoProceso.codEstados NOT IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaInscripcion < :fechaInicial ";

                query = em.createQuery(consulta);

                query.setParameter("nuevoEstado", new Estados(PropertyGetter.getConfigProperty("ESTADO_OTORGADO")));
                query.setParameter("codOficina", oficina.getCodOficina());
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"),
                        PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG"),
                        PropertyGetter.getConfigProperty("ESTADO_OTORGADO"),
                        PropertyGetter.getConfigProperty("ESTADO_INVALIDO"),
                        PropertyGetter.getConfigProperty("ESTADO_SERIAL_IMPRESO")));
                query.setParameter("evento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL")));
                query.setParameter("fechaInicial", fechaInicial);

                query.executeUpdate();
            }

            //ANULACION
            if (procesoDiario) {
                consulta = "UPDATE RangoSerialesAnulados r SET r.fechaReporteRecaudos = now() "
                        + "WHERE r.codOficina.codOficina = :codOficina "
                        + "AND r.valorInicial = r.valorFinal "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND r.fechaYHoraGrabacion >= :fechaInicial "
                        + "AND r.fechaYHoraGrabacion <= :fechaFinal "
                        + "AND r.motivoAnulacion.codMotivoAnulacionSerial = :motivo";

                query = em.createQuery(consulta);

                query.setParameter("codOficina", oficina.getCodOficina());
                query.setParameter("fechaInicial", fechaInicial);
                query.setParameter("fechaFinal", fechaFinal);
                query.setParameter("motivo", PropertyGetter.getConfigProperty("ANULA_FALLA_IMPRESION").charAt(0));
                query.executeUpdate();
            } else {
                consulta = "UPDATE Rcd r SET r.fechaReporteRecaudos = now() "
                        + "WHERE r.codOficinaRCD.codOficina = :codOficina "
                        + "AND r.estadoProceso.codEstados IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND r.fechaInscripcion < :fechaInicial ";

                query = em.createQuery(consulta);

                query.setParameter("codOficina", oficina.getCodOficina());
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_OTORGADO")));
                query.setParameter("evento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL")));
                query.setParameter("fechaInicial", fechaInicial);
                query.executeUpdate();

                consulta = "UPDATE Rcm r SET r.fechaReporteRecaudos = now() "
                        + "WHERE r.codOficinaRCM.codOficina = :codOficina "
                        + "AND r.estadoProceso.codEstados IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND r.fechaInscripcion < :fechaInicial ";

                query = em.createQuery(consulta);

                query.setParameter("codOficina", oficina.getCodOficina());
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_OTORGADO")));
                query.setParameter("evento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL")));
                query.setParameter("fechaInicial", fechaInicial);
                query.executeUpdate();

                consulta = "UPDATE Rcn r SET r.fechaReporteRecaudos = now() "
                        + "WHERE r.codOficina.codOficina = :codOficina "
                        + "AND r.estadoProceso.codEstados IN (:estadoProceso) "
                        + "AND r.tipoEventoRCx.codTipoEventoRCx IN (:evento) "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND r.fechaInscripcion < :fechaInicial ";

                query = em.createQuery(consulta);

                query.setParameter("codOficina", oficina.getCodOficina());
                query.setParameter("estadoProceso", Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_OTORGADO")));
                query.setParameter("evento", Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL")));
                query.setParameter("fechaInicial", fechaInicial);
                query.executeUpdate();
            }

            //copias
            if (procesoDiario) {
                consulta = "UPDATE ImpresionRCXFirmaDigital r  SET r.fechaReporteRecaudos = now() "
                        + "WHERE r.codOficinaUsuario = :codOficina "
                        + "AND r.impresionSatisfactoria = 'SI' "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND r.fechaYHora >= :fechaInicial "
                        + "AND r.fechaYHora <= :fechaFinal ";

                query = em.createQuery(consulta);

                query.setParameter("codOficina", oficina.getCodOficina());
                query.setParameter("fechaInicial", fechaInicial);
                query.setParameter("fechaFinal", fechaFinal);
                query.executeUpdate();
            }

            //CERTIFICADOS
            if (procesoDiario) {
                consulta = "UPDATE Certificacion r  SET r.fechaReporteRecaudos = now() "
                        + "WHERE r.oficinaSolicitante.codOficina = :codOficina "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND r.certificacionDigital = 'SI' "
                        + "AND r.fechaExpedicion >= :fechaInicial "
                        + "AND r.fechaExpedicion <= :fechaFinal ";

                query = em.createQuery(consulta);

                query.setParameter("codOficina", oficina.getCodOficina());
                query.setParameter("fechaInicial", fechaInicial);
                query.setParameter("fechaFinal", fechaFinal);
                query.executeUpdate();

                consulta = "UPDATE Certificacion r  SET r.fechaReporteRecaudos = now() "
                        + "WHERE r.oficinaExpide.codOficina = :codOficina "
                        + "AND r.fechaReporteRecaudos IS NULL "
                        + "AND (r.certificacionDigital IS NULL OR r.certificacionDigital not in ('SI')) "
                        + "AND r.fechaExpedicion >= :fechaInicial "
                        + "AND r.fechaExpedicion <= :fechaFinal ";

                query = em.createQuery(consulta);

                query.setParameter("codOficina", oficina.getCodOficina());
                query.setParameter("fechaInicial", fechaInicial);
                query.setParameter("fechaFinal", fechaFinal);
                query.executeUpdate();

            }

            if (totalLineas > 0) {
                consulta = "UPDATE Oficina r SET r.consecutivoRecaudo = :consecutivoRecaudo "
                        + "WHERE r.codOficina = :codOficina ";
                query = em.createQuery(consulta);

                query.setParameter("codOficina", oficina.getCodOficina());
                query.setParameter("consecutivoRecaudo", consecutivo);

                query.executeUpdate();
            }

            em.getTransaction().commit();

            String codEvento;
            if (procesoDiario) {
                codEvento = PropertyGetter.getConfigProperty("evento.ejecutar.archivos.recaudos.diario");
            } else {
                codEvento = PropertyGetter.getConfigProperty("evento.ejecutar.archivos.recaudos");
            }

            JpaGenericController<EventosProgramados> jpaEvento = new JpaGenericController<EventosProgramados>(EventosProgramados.class);
            EventosProgramados evento = jpaEvento.find("EventosProgramados.findByCodigo",
                    new String[]{"codigo"}, codEvento);

            evento.setUltimaEjecucion(fechaEvento);
            jpaEvento.edit(evento);

        } catch (Exception ex) {
            Logger.getLogger(CtrlArchivosRecaudos.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Consultar el serial anterior para los registros cuyo evento es reemplazo
     * serial
     *
     * @return Serial anterior
     *
     * Fecha Creación: 21/02/2016
     */
    private String consultarSerialAnte() {
        String serial = "";
        for (Notas nota : listaNotas) {
            if (nota.getCodNota() == Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_REEMPLAZO"))) {
                serial = nota.getDescripcionUsuario().substring(7, 17);
                break;
            }
        }
        return serial;
    }

    /**
     * Determinar el consecutivo de archivos de recaudo para la oficina
     *
     * @param oficina Oficina que se consulta
     *
     * Fecha Creación: 16/02/2016
     */
    private void consecutivoOficina(Oficina oficina) {
        consecutivo = oficina.getConsecutivoRecaudo();
        if (consecutivo >= 99999) {
            consecutivo = 1;
        } else {
            consecutivo = consecutivo + 1;
        }
    }

    /**
     *
     * Complementa los códigos según su longitud de la base de datos y lo
     * retorna a la creación de la ruta física de los archivos.
     *
     * @param codigo código a convertir
     * @param digitos digitod a relanar
     * @return Cadena ajustada con ceros a la izquierda
     *
     * Fecha Creación: 23/02/2016
     */
    public String ajustarLongitud(String codigo, Integer digitos) {
        codigo = codigo == null ? "" : codigo;
        Integer longitud = digitos - codigo.length();
        String complemento = "";

        for (int i = 0; i < longitud; i++) {
            complemento = complemento + "0";
        }

        codigo = complemento + codigo;

        return codigo;
    }

    /**
     * Buscar un registro en SircTI a partir del documento
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircTI</li>
     * </ul>
     * <p>José Polo - 2017-11-07.</p>
     * 
     * @param numDocIdentitad
     * @return
     */
    public SircTI buscarDocumentoSircTI(String numDocIdentitad) {
        SircTI sircTI = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircTI> sircTIDao = new SircGenericController<SircTI>(SircTI.class, this.oficina, this.usuario);

            sircTI = sircTIDao.find("SircTI.findByNumDocIdentidad",
                    new String[]{"numDocIdentidad"}, numDocIdentitad);
        } else {
            try {
                List<SircTI> sircTIList = ConsultarWebServiceTI.buscarNumDocTI(numDocIdentitad);

                if (sircTIList != null && !sircTIList.isEmpty()) {
                    if (sircTIList.size() > 1) {
                        Object[] messageArguments = {"CtrlArchivosRecaudos.buscarDocumentoSircTI", numDocIdentitad};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircTI = sircTIList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        return sircTI;
    }

    /**
     * Valida si existe la persona en la tabla SircRCNNuip del documento de
     * identidad.
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCN</li>
     * </ul>
     * <p>José Polo - 2017-09-26.</p>
     *
     * @param numDocIdentidad número del documento de identidad.
     * @return el objeto SircRCN con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCNNuip buscarDocumentoSircRCNNuip(String numDocIdentidad) {
        SircRCNNuip sircRCN = null;

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNuip> sircRCNDao = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficina, this.usuario);

            if (numDocIdentidad.matches("\\d+")) {
                sircRCN = sircRCNDao.find("SircRCNNuip.findByNUIPNumerico_EstadoValido",
                        new String[]{"nUIPNumerico"}, numDocIdentidad);
            } else {
                sircRCN = sircRCNDao.find("SircRCNNuip.findByNUIPAlfanumerico_EstadoValido",
                        new String[]{"nUIPAlfanumerico"}, numDocIdentidad);
            }
        } else {
            try {
                List<SircRCNNuip> sircRCNNuipList = ConsultarWebServiceRCN.buscarNuipSircRCN(numDocIdentidad,
                        ClienteWSUtilities.getListaEstadosValidosWS());

                if (sircRCNNuipList != null && !sircRCNNuipList.isEmpty()) {
                    if (sircRCNNuipList.size() > 1) {
                        Object[] messageArguments = {"CtrlArchivosRecaudos.buscarDocumentoSircRCNNuip", numDocIdentidad};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRCN = sircRCNNuipList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        return sircRCN;
    }

    /**
     * Valida si existe la persona en la tabla SircRCNNip del documento de
     * identidad.
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * <p>José Polo - 2017-11-09.</p>
     * 
     * @param numDocIdentidad número del documento de identidad.
     * @return el objeto SircRCN con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCNNip buscarDocumentoSircRCNNip(String numDocIdentidad) {
        SircRCNNip sircRCN = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNip> sircRCNDao = new SircGenericController<SircRCNNip>(SircRCNNip.class, this.oficina, this.usuario);
            sircRCN = sircRCNDao.find("SircRCNNip.findByNip_EstadoValido",
                    new String[]{"nip"}, numDocIdentidad);
        } else {
            try {
                List<SircRCNNip> sircRCNNipList = ConsultarWebServiceRCNNIP.buscarNipSircRCNNip(numDocIdentidad,ClienteWSUtilities.getListaEstadosValidosWS());
                if (sircRCNNipList != null && !sircRCNNipList.isEmpty()) {
                    if (sircRCNNipList.size() > 1) {
                        Object[] messageArguments = {"CtrlArchivosRecaudos.buscarDocumentoSircRCNNip", numDocIdentidad};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRCN = sircRCNNipList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        return sircRCN;
    }

    /**
     * Valida si existe el serial en la tabla RCN
     *
     * @param numDoc Número de serial a buscar
     * @return El objeto RCM con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public Rcn buscarDocumentoRCN(String numDoc) {
        Rcn rcn = null;
        JpaGenericController<Rcn> rcnDao = new JpaGenericController<Rcn>(Rcn.class);
        String[] params = {"numeroDocIdentidadInscrito", "listaEstadosProceso"};
        rcn = rcnDao.find("Rcn.findByNumeroDocIdentidadInscrito_ListaEstadoProcesos", params, numDoc, Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"),
                PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG")));
        return rcn;
    }

    /**
     * calcular la edad de una persona a partir de su fecha de nacimiento
     *
     * @param fechaNac Fecha de Nacimiento debe tener el formato dd/MM/yyyy
     * @return Edad en años
     *
     * Fecha Creación: 25/02/2016
     */
    public int edad(String fechaNac) {     //fecha_nac 

        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
        String hoy = formato.format(fechaActual);
        String[] dat1 = fechaNac.split("/");
        String[] dat2 = hoy.split("/");
        int anos = Integer.parseInt(dat2[2]) - Integer.parseInt(dat1[2]);
        int mes = Integer.parseInt(dat2[1]) - Integer.parseInt(dat1[1]);
        if (mes < 0) {
            anos = anos - 1;
        } else if (mes == 0) {
            int dia = Integer.parseInt(dat2[0]) - Integer.parseInt(dat1[0]);
            if (dia > 0) {
                anos = anos - 1;
            }
        }
        return anos;
    }

    /**
     * Valida si existe el serial en la tabla RCD
     *
     * @param serial Número de serial a buscar
     * @param fecha Fecha de inscripciòn
     * @return El objeto RCD con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public Rcd buscarSerialRCD(String serial, Date fecha) {
        if (serial == null || fecha == null) {
            return null;
        }
        Rcd rcd = null;
        JpaGenericController<Rcd> rcdDao = new JpaGenericController<Rcd>(Rcd.class, JpaGenericController.SRCW);
        String[] params = {"serial", "fechaInscripcion", "listaEstadosProceso"};
        rcd = rcdDao.find("Rcd.findBySerial_FechaInscripcion_ListaEstadoProcesos", params, serial, fecha, Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG")));
        return rcd;
    }

    /**
     * Valida si existe el serial en la tabla SircRCD
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCD</li>
     * </ul>
     * <p>José Polo - 2017-09-28.</p>
     *
     * @param serial Número de serial a buscar
     * @param fecha Fecha de inscripciòn
     * @return El objeto RCD con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCD buscarSerialSircRCD(String serial, Date fecha) {
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

            if (serial == null || fecha == null) {
                return null;
            }
            SircRCD rcd = null;
            SircGenericController<SircRCD> rcdDao = new SircGenericController<SircRCD>(SircRCD.class, this.oficina, this.usuario);
            String[] params = {"serial", "fechaInscripcion"};
            rcd = rcdDao.find("SircRCD.findBySerial_FechaInscripcion_EstadoValido", params, getSerialSIRC(serial), fecha);
            return rcd;
        } else {
            SircRCD sircRcd = null;
            try {

                List<SircRCD> sircRCDList = ConsultarWebServiceRCD.buscarSerialSircRCD(serial, fecha, ClienteWSUtilities.getListaEstadosValidosWS());

                if (sircRCDList != null && !sircRCDList.isEmpty()) {
                    if (sircRCDList.size() > 1) {
                        Object[] messageArguments = {"CtrlArchivosRecaudos.buscarSerialSircRCD", serial + " " + fecha};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRcd = sircRCDList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
            return sircRcd;
        }
    }

    /**
     * <p>
     * Agrega ceros a la izquierda del serial recibido hasta tener una cantidad
     * de dígitos establecida.</p>
     *
     * @param serial Serial a evaluar.
     *
     * @return serial con ceros a la izquierda.
     */
    private String getSerialSIRC(String serial) {
        String str = "";
        int cantDigitos = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC"));

        if (serial.length() < cantDigitos) {
            for (int i = 1; i <= (cantDigitos - serial.length()); i++) {
                str += "0";
            }
        }

        return str + serial;
    }

    /**
     * Valida si existe el serial en la tabla RCM
     *
     * @param serial Número de serial a buscar
     * @param fecha Fecha de inscripciòn
     * @return El objeto RCM con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public Rcm buscarSerialRCM(String serial, Date fecha) {
        if (serial == null || fecha == null) {
            return null;
        }
        Rcm rcm = null;
        JpaGenericController<Rcm> rcmDao = new JpaGenericController<Rcm>(Rcm.class, JpaGenericController.SRCW);
        String[] params = {"serial", "fechaInscripcion", "estadoProceso"};
        rcm = rcmDao.find("Rcm.findBySerialFechaInEstado", params, serial, fecha, Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG")));
        return rcm;
    }

    /**
     * Valida si existe el serial en la tabla RCM
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice</li>
     * </ul>
     * <p>José Polo - 2017-09-15.</p>
     *
     * @param serial Número de serial a buscar
     * @param fecha Fecha de inscripciòn
     * @return El objeto RCM con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCM buscarSerialSircRCM(String serial, Date fecha) {

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

            if (serial == null || fecha == null) {
                return null;
            }
            SircRCM rcm = null;
            SircGenericController<SircRCM> rcmDao = new SircGenericController<SircRCM>(SircRCM.class, this.oficina, this.usuario);
            String[] params = {"serial", "fechaInscripcion"};
            rcm = rcmDao.find("SircRCM.findBySerial_FechaInscripcion_EstadoValido", params, getSerialSIRC(serial), fecha);
            return rcm;

        } else {
            SircRCM sircRCM = null;
            try {

                List<SircRCM> sircRCMList = ConsultarWebServiceRCM.buscarSerialSircRCM(serial, fecha, ClienteWSUtilities.getListaEstadosValidosWS());

                if (sircRCMList != null && !sircRCMList.isEmpty()) {
                    if (sircRCMList.size() > 1) {
                        Object[] messageArguments = {"CtrlArchivosRecaudos.buscarSerialSircRCM", serial + " " + fecha};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRCM = sircRCMList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
            return sircRCM;
        }
    }

    /**
     * Valida si existe el serial en la tabla RCN
     *
     * @param serial Número de serial a buscar
     * @param fecha Fecha de inscripciòn
     * @return El objeto RCM con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public Rcn buscarSerialRCN(String serial, Date fecha) {
        if (serial == null || fecha == null) {
            return null;
        }
        Rcn rcn = null;
        JpaGenericController<Rcn> rcnDao = new JpaGenericController<Rcn>(Rcn.class, JpaGenericController.SRCW);
        String[] params = {"serial", "fechaInscripcion", "estadoProceso"};
        rcn = rcnDao.find("Rcn.findBySerialFechaInEstado", params, serial, fecha, Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG")));
        return rcn;
    }

    /**
     * Valida si existe el serial en la tabla RCNNuip
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice RCN</li>
     * </ul>
     * <p>José Polo - 2017-09-21.</p>
     *
     *
     * @param serial Número de serial a buscar
     * @param fecha Fecha de inscripciòn
     * @return El objeto RCM con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCNNuip buscarSerialSircRCNNuip(String serial, Date fecha) {
        if (serial == null || fecha == null) {
            return null;
        }
        SircRCNNuip sircRCNNuip = null;

        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {

            SircGenericController<SircRCNNuip> rcnDao = new SircGenericController<SircRCNNuip>(SircRCNNuip.class, this.oficina, this.usuario);
            String[] params = {"serial", "fechaInscripcion"};
            sircRCNNuip = rcnDao.find("SircRCNNuip.findBySerialFechaEstadoValido", params, getSerialSIRC(serial), fecha);

        } else {
            try {
                List<SircRCNNuip> sircRCNNuipList = ConsultarWebServiceRCN.buscarSerialSircRCN(serial, fecha,
                        ClienteWSUtilities.getListaEstadosValidosWS());

                if (sircRCNNuipList != null && !sircRCNNuipList.isEmpty()) {
                    if (sircRCNNuipList.size() > 1) {
                        Object[] messageArguments = {"CtrlArchivosRecaudos.buscarSerialSircRCM", serial + " " + fecha};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    sircRCNNuip = sircRCNNuipList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }

        }
        return sircRCNNuip;
    }

    /**
     * Valida si existe el serial en la tabla RCNNip
     *
     * <p>Modificación:</p>
     * <ul>
     * <li>Se edita el metodo para que utilice el webservice en las consultas de
     * sircRCNNip</li>
     * </ul>
     * <p>José Polo - 2017-11-08.</p>
     *
     * @param serial Número de serial a buscar
     * @param fecha Fecha de inscripciòn
     * @return El objeto RCM con los datos encontrados
     * @author Leonardo Herrera Rojas 04/25/2013
     */
    public SircRCNNip buscarSerialSircRCNNip(String serial, Date fecha) {
        if (serial == null || fecha == null) {
            return null;
        }
        SircRCNNip rcn = null;
        if (IS_WEB_SERVICE_ON_OFF.equals(WS_OFF)) {
            SircGenericController<SircRCNNip> rcnDao = new SircGenericController<SircRCNNip>(SircRCNNip.class, this.oficina, this.usuario);
            String[] params = {"serial", "fechaInscripcion"};
            rcn = rcnDao.find("SircRCNNip.findBySerialFechaEstadoValido", params, getSerialSIRC(serial), fecha);
        } else {
            try {
                List<SircRCNNip> sircRCNNipList = ConsultarWebServiceRCNNIP.buscarSerialSircRCNNip(serial, fecha,
                        ClienteWSUtilities.getListaEstadosValidosWS());
                if (sircRCNNipList != null && !sircRCNNipList.isEmpty()) {
                    if (sircRCNNipList.size() > 1) {
                        Object[] messageArguments = {"CtrlArchivosRecaudos.buscarSerialSircRCNNip", serial + " " + fecha};
                        LOG.log(Level.WARNING, getMensajeConParametros(WARNING_MULTIPLE_RESULTADOS, messageArguments));
                    }
                    rcn = sircRCNNipList.get(0);
                }
            } catch (WebServiceInvocationException | ParseException | NumberFormatException ex) {
                LOG.log(Level.SEVERE, null, ex);
            }
        }
        return rcn;
    }

}
