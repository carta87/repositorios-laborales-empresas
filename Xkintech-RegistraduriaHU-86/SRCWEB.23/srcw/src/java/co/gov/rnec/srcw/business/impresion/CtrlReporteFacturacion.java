/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.impresion;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.EventosProgramados;
import co.gov.rnec.srcw.model.TextoCorreo;
import co.gov.rnec.srcw.model.InfReporteFacturacion;
import co.gov.rnec.srcw.model.ani.Convenio;
import co.gov.rnec.srcw.model.ani.Entidadconvenio;
import co.gov.rnec.srcw.model.ani.Recepcionconveniotapa;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.EnvioCorreo;
import static co.gov.rnec.srcw.utilities.TareaProgramada.schedulermap;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRExporter;
import net.sf.jasperreports.engine.JRExporterParameter;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.engine.util.JRLoader;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * <p>Clase control usada para definir las tareas de generación y envío del
 * reporte de facturación.</p>
 *
 * <p>Fecha Creación: 26/09/2013.</p>
 *
 * @author Leonardo Herrera Rojas - IDSYSTEM
 */
public class CtrlReporteFacturacion implements Job {

    public static final String PATH_SOFTWARE = "";

    /**
     * <p>Método para generar los reportes de facturación y enviar correo a los
     * usuarios respectivos.</p>
     */
    @Override
    public void execute(JobExecutionContext jec) throws JobExecutionException {
        String rutaPdf = PropertyGetter.getConfigProperty("email.adjuntos.ruta");
        String rutaImagen = jec.getMergedJobDataMap().getString("rutaPrograma") + "images";
        String rutaJasper = jec.getMergedJobDataMap().getString("rutaPrograma") + "rpt";
        String tipoEntidad = PropertyGetter.getConfigProperty("ENTIDAD_REPFAC").trim();
        String codigoCorreo = PropertyGetter.getConfigProperty("CORREO_REPFAC").trim();
        String msgResultado = "";
        try {

            Locale currentLocale;
            currentLocale = new Locale("ES");
            ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
            MessageFormat formatter = new MessageFormat("");
            formatter.setLocale(currentLocale);

            //calcular la fecha inicial y final del reporte
            Integer mes = Integer.parseInt(DateOperations.getFechaActual("M"));
            Integer ano = Integer.parseInt(DateOperations.getFechaActual("yyyy"));
            mes = mes - 1;
            if (mes == 0) {
                mes = 12;
                ano = ano - 1;
            }
            Calendar cal = GregorianCalendar.getInstance();
            cal.set(ano, mes - 1, 1);
            Integer dia = cal.getActualMaximum(GregorianCalendar.DAY_OF_MONTH);
            Date fechaInicial = DateOperations.getFecha("01/" + mes + "/" + ano, "dd/MM/yyyy");
            Date fechaFinal = DateOperations.getFecha(dia + "/" + mes + "/" + ano, "dd/MM/yyyy");

            //Buscar los datos del correo
            TextoCorreo textoCorreo = null;
            JpaGenericController<TextoCorreo> textoCorreoDao = new JpaGenericController<TextoCorreo>(TextoCorreo.class);
            String[] paramCorreo = {"codCorreo"};
            textoCorreo = textoCorreoDao.find("TextoCorreo.findByCodCorreo", paramCorreo, codigoCorreo);

            //buscar los datos fijos del oficio
            List<InfReporteFacturacion> infReporteFacturacion = null;
            JpaGenericController<InfReporteFacturacion> daoReporte =
                    new JpaGenericController<InfReporteFacturacion>(InfReporteFacturacion.class, JpaGenericController.SRCW);

            infReporteFacturacion = daoReporte.findEntities();

            //buscar los datos variables del oficio
            List<Recepcionconveniotapa> darosReporte = null;
            ANIGenericController<Recepcionconveniotapa> daoValidaciones =
                    new ANIGenericController<Recepcionconveniotapa>(Recepcionconveniotapa.class);

            String[] paramReport = {"rCONVTFchInicialProceso", "rCONVTFchFinalProceso"};
            darosReporte = daoValidaciones.findEntities("Recepcionconveniotapa.findByFechasProceso", paramReport, fechaInicial, fechaFinal);

            for (int i = 0; i < darosReporte.size(); i++) {
                if (darosReporte.get(i).getRCONVTFchInicialProceso() != null && darosReporte.get(i).getRCONVTFchFinalProceso() != null) {
                    if (darosReporte.get(i).getRCONVTObservacion().indexOf(";SCRWEB") > -1
                            && darosReporte.get(i).getRCONVTObservacion().indexOf(";SCRWEB") + 7 == darosReporte.get(i).getRCONVTObservacion().length()) {


                        Convenio convenio = null;
                        ANIGenericController<Convenio> convenioDao = new ANIGenericController<Convenio>(Convenio.class);
                        String[] params1 = {"cONVId"};
                        convenio = convenioDao.find("Convenio.findByCONVId", params1, darosReporte.get(i).getCONVId());

                        if (convenio.getENTCTipoEntidad().equals(tipoEntidad)) {
                            Entidadconvenio entidadconvenio = null;
                            ANIGenericController<Entidadconvenio> entidadconvenioDao = new ANIGenericController<Entidadconvenio>(Entidadconvenio.class);
                            String[] params2 = {"eNTCTipoEntidad", "eNTCId"};
                            entidadconvenio = entidadconvenioDao.find("Entidadconvenio.findByTipoId", params2, convenio.getENTCTipoEntidad(), convenio.getENTCId());

                            //generar reporte
                            Map parametros = new HashMap();

                            parametros.put("rutaImagen", rutaImagen);
                            parametros.put("CodigoOficio", infReporteFacturacion.get(0).getCodigoOficio());
                            parametros.put("fechaReporte", DateOperations.getFechaActual("dd 'de' MMMM 'de' yyyy"));
                            parametros.put("directorFinanciero", infReporteFacturacion.get(0).getDirectorFinanciero());
                            parametros.put("tipoNombramientoDirFinanciero", infReporteFacturacion.get(0).getTipoNombramientoDirFinanciero());
                            parametros.put("asunto", infReporteFacturacion.get(0).getAsunto());
                            parametros.put("ENTCDescr", entidadconvenio.getENTCDescr());
                            parametros.put("parrafoUno", infReporteFacturacion.get(0).getParrafoUno());
                            parametros.put("RCONVTCantidadReg", darosReporte.get(i).getRCONVTCantidadReg().toString());
                            parametros.put("parrafoDos", infReporteFacturacion.get(0).getParrafoDos());
                            parametros.put("coordinadorSoporteTecnico", infReporteFacturacion.get(0).getCoordinadorSoporteTecnico());
                            parametros.put("tipoNombramientoSoporte", infReporteFacturacion.get(0).getTipoNombramientoSoporte());
                            parametros.put("directorIdentificacion", infReporteFacturacion.get(0).getDirectorIdentificacion());
                            parametros.put("tipoNombramientoDirIdentificacion", infReporteFacturacion.get(0).getTipoNombramientoDirIdentificacion());

                            //JasperReport reporte = (JasperReport) JRLoader.loadObject("/rpt/BorradorRCN.jasper");
                            JasperReport reporte = (JasperReport) JRLoader.loadObject(rutaJasper + "/reporteFacturacion.jasper");
                            JasperPrint jasperPrint = JasperFillManager.fillReport(reporte, parametros, new JREmptyDataSource());
                            JRExporter exporter = new JRPdfExporter();

                            exporter.setParameter(JRExporterParameter.JASPER_PRINT, jasperPrint);
                            exporter.setParameter(JRExporterParameter.OUTPUT_FILE, new java.io.File(rutaPdf + darosReporte.get(i).getRCONVTId() + "_ReporteFacturacion.pdf"));

                            exporter.exportReport();

                            EnvioCorreo e = new EnvioCorreo();

                            //Contenido del correo, queda de igual forma a los 2 primeros parrafos de este correo.
                            
                            String texto = textoCorreo.getTextoCorreo();
                            texto = texto.replaceAll("@entidad", entidadconvenio.getENTCDescr());
                            e.setText(texto);

                            //Para adjuntar archivos en diferentes rutas.
                            e.addAjunto(rutaPdf, darosReporte.get(i).getRCONVTId() + "_ReporteFacturacion.pdf");

                            //Listado de correos a los cuales se les enviara una copia del correo
                            List<String> copiaA = new ArrayList<String>();
                            copiaA.add(infReporteFacturacion.get(0).getCorreoDirFinanciero());
                            copiaA.add(infReporteFacturacion.get(0).getCorreoSoporte());

                            //Se indica a quien va diregido el correo, el listado de correos para la copia, y el asunto del correo.
                            e.prepararCorreo(infReporteFacturacion.get(0).getCorreoDirIdentificacion(), copiaA, textoCorreo.getAsuntoCorreo());

                            //Se envía el correo.
                            e.enviarCorreo();
                        }
                    }
                }
            }
            SimpleDateFormat formato = new SimpleDateFormat("hh:mm:ss");
            System.out.println("Tarea de envio de reporte de facturación invocada: " + formato.format(new Date()));

            String evento = PropertyGetter.getConfigProperty("evento.ejecutar.reporteFacturacion");

            EventosProgramados ev;
            ev = schedulermap.get(evento);

            ev.setUltimaEjecucion(new Date());
            JpaGenericController jpaEventosProgramados = new JpaGenericController(EventosProgramados.class, JpaGenericController.SRCW);
            jpaEventosProgramados.edit(ev, ev.getCodigo());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
