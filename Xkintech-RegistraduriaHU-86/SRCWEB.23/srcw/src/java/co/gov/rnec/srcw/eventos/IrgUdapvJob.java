/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.eventos;

import co.gov.rnec.srcw.business.archivosirg.CtrlInterfazIrgUdapv;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.EventosProgramados;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

/**
 * Tarea programada - Interfaz IRG oficinas UDAPV.
 * 
 * @author ljreyes
 */
public class IrgUdapvJob implements Job {

    private static final Logger LOG = Logger.getLogger(VinculacionEstadoReenvioJob.class.getName());
    
    @Override
    public void execute(JobExecutionContext jec) throws JobExecutionException {
        LOG.info("Inicia IRG - UDAPV");
        
        String codigoEvento = jec.getMergedJobDataMap().getString("evento");
        
        CtrlInterfazIrgUdapv ctrl = new CtrlInterfazIrgUdapv();
        ctrl.ejecutarInterfaz();
        ctrl = null;
        
        EventosProgramados evento;
        JpaGenericController<EventosProgramados> dao = new JpaGenericController(EventosProgramados.class);
        
        try {
            evento = dao.findEntity("EventosProgramados.findByCodigo", new String[] {"codigo"}, codigoEvento);
            evento.setUltimaEjecucion(new Date());
            dao.edit(evento, evento.getCodigo());
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, null, ex);
        } finally {
            evento = null;
            dao = null;
        }
        
        LOG.info("Finaliza IRG - UDAPV");
    }
    
}
