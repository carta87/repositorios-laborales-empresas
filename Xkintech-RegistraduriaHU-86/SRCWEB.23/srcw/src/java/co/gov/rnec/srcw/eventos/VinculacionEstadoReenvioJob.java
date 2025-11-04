/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.eventos;

import co.gov.rnec.srcw.business.vinculacion.CtrlVinculacionConsultaEstadoReenvio;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.EventosProgramados;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

/**
 * Tarea de ejecución programada para realizar la validación de estado de las
 * vinculaciones enviadas a Web Service IRG de vinculación y de reenviar las 
 * peticiones que no se lograron enviar.
 *
 * @author ljreyes
 */
public class VinculacionEstadoReenvioJob implements Job {

    private static final Logger LOG = Logger.getLogger(VinculacionEstadoReenvioJob.class.getName());
    
    /** Código de evento de consulta de estado de vinculaciones enviadas a IRG. */
    private final String EVENTO = PropertyGetter.getConfigProperty("EVENTO_VINCULACION_CONSULTA_REENVIO");

    @Override
    public void execute(JobExecutionContext jec) throws JobExecutionException {
        LOG.info("Inicia Verificación Estado y Reenvio Vinculaciones");
        
        CtrlVinculacionConsultaEstadoReenvio ctrl = new CtrlVinculacionConsultaEstadoReenvio();
        ctrl.ejecutarProceso();
        ctrl = null;
        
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
        
        LOG.info("Finaliza Verificación Estado y Reenvio Vinculaciones");
    }
}
