/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.utilities.tareas;

import co.gov.rnec.srcw.business.consultas.CtrlInterfazIRG;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.EventosProgramados;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.Serializable;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

/**
 * Interfaz para la ejecución de los procesos de la interfaz IRG
 *
 * @author Leonardo Herrera Rojas - 16-11-2018
 */
public class InterfazIRGJob extends AbstractCtrl implements Serializable, Job {

    /**
     * Iniciar los procesos de la tarea programadas definida en el sistema
     *
     * @param jec
     * @throws JobExecutionException
     *
     * Leonardo Herrera Rojas 16-11-2018
     *
     */
    @Override
    public void execute(JobExecutionContext jec) throws JobExecutionException {
        System.out.println(new Date() + " Iniciar proceso IRG");
        CtrlInterfazIRG proceso = new CtrlInterfazIRG();
        
        System.out.println(new Date() + " Proceso IRG consultados");
        proceso.crearArchivo(PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"));
        
        System.out.println(new Date() + " Proceso IRG registraduria");
        proceso.crearArchivo(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"));
        
        System.out.println(new Date() + " Proceso IRG notaria");
        proceso.crearArchivo(PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"));
        
        System.out.println(new Date() + " Proceso IRG corregimiento");
        proceso.crearArchivo(PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO"));
        
        System.out.println(new Date() + " Proceso IRG inspección");
        proceso.crearArchivo(PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"));

        System.out.println(new Date() + " Verificar enviar correo");
        if (proceso.getArchivoGenerado()) {
            System.out.println(new Date() + " Enviar correo");
            proceso.enviarCorreo();
        }

        System.out.println(new Date() + " Limpiar histórico");
        proceso.limpiarHistórico();

        System.out.println(new Date() + " Terminar proceso IRG");
        finalizarProceso();

    }

    /**
     * Actualizar la fecha de ultima ejecución del proceso
     *
     * Leonardo Herrera Rojas - 04-12-2018
     */
    private void finalizarProceso() {
        try {

            String codEvento;
            codEvento = PropertyGetter.getConfigProperty("evento.ejecutar.irg");

            JpaGenericController<EventosProgramados> jpaEvento = new JpaGenericController<EventosProgramados>(EventosProgramados.class);
            EventosProgramados evento = jpaEvento.find("EventosProgramados.findByCodigo",
                    new String[]{"codigo"}, codEvento);

            evento.setUltimaEjecucion(new Date());
            jpaEvento.edit(evento);
        } catch (Exception e) {
            Logger.getLogger(InterfazIRGJob.class.getName()).log(Level.SEVERE, null, e);
        }
    }

}
