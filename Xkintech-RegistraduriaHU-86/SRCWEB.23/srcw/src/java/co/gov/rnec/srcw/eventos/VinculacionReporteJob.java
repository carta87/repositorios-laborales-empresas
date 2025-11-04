/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.eventos;

import co.gov.rnec.srcw.business.vinculacion.CtrlVinculacionReporte;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.EventosProgramados;
import java.io.Serializable;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

/**
 * Tarea de ejecución programada para realizar reporte diario de estado de las 
 * peticiones de vinculación enviadas a Web Service IRG de vinculación.
 * 
 * <p>Este proceso se ejecutara en la primera hora del día, y debe tomar los 
 * registros hasta el día anterior.</p>
 * 
 * @author ljreyes
 */
public class VinculacionReporteJob implements Serializable, Job {
    private static final Logger LOG = Logger.getLogger(VinculacionReporteJob.class.getName());
    
    /* Código de evento de consulta de estado de vinculaciones enviadas a IRG. */
    private final String EVENTO = PropertyGetter.getConfigProperty("EVENTO_VINCULACION_REPORTE");
    
    @Override
    public void execute(JobExecutionContext jec) throws JobExecutionException {
        LOG.info("Inicia Verificación Estado Vinculaciones");
        
        CtrlVinculacionReporte ctrl = new CtrlVinculacionReporte();
        
        try {
            ctrl.ejecutarProceso(jec.getMergedJobDataMap().getString("rutaBase"));
        } finally {
            ctrl = null;
        }
        
        EventosProgramados evento;
        JpaGenericController<EventosProgramados> dao = new JpaGenericController(EventosProgramados.class);
        
        try {
            evento = dao.findEntity("EventosProgramados.findByCodigo", new String[] {"codigo"}, EVENTO);
            evento.setUltimaEjecucion(new Date());
            dao.edit(evento, evento.getCodigo());
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
        } finally {
            evento = null;
            dao = null;
        }
        
        LOG.info("Finaliza Verificación Estado Vinculaciones");
    }    
}
