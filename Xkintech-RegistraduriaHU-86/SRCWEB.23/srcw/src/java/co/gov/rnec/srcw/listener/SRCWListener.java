/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.listener;

import co.gov.rnec.srcw.dataaccess.dao.ANIGenericController;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

import co.gov.rnec.srcw.utilities.TareaProgramada;

/**
 * <p>
 * Web application lifecycle listener.</p>
 * <p>
 * Usado para inicializar los objetos globales de la aplicación.</p>
 * <p>
 * Fecha Creación: 2013-05-14</p>
 *
 * @author Leonardo Reyes - IDSYSTEM
 */
public class SRCWListener implements ServletContextListener {

    /**
     * Método ejecutado al cargarse el contexto de la aplicación.
     * 
     * Inicializa la ejecución del proceso automática para:
     * 
     * Generación de archivos de recaudo
     * Consulta en lote
     * Reporte de facturación
     * Corejo RD
     * Actualizaciones desde SIRC
     * 
     * Fecha Modificación: 26/02/2016
     * 
     * @param sce
     */
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        JpaGenericController.initEntityManagerFactorySRCW();
        ANIGenericController.initEntityManagerFactoryANI();
        //SircGenericController.initEntityManagerFactorySirc();

//        String rutaPrograma = sce.getServletContext().getRealPath("/");
//        TareaProgramada.programarEventos(rutaPrograma);
//        //TareaProgramada.iniciarReporteFacturacion(rutaPrograma);
//        /*TareaProgramada.iniciarActualizarDesdeSIRC(
//                PropertyGetter.getConfigProperty("ACTUALIZAR_SIRC.CARPETA"),
//                PropertyGetter.getConfigProperty("ACTUALIZAR_SIRC.CODIFICACION"),
//                PropertyGetter.getConfigProperty("ACTUALIZAR_SIRC.GRUPOS"),
//                PropertyGetter.getConfigProperty("ACTUALIZAR_SIRC.SEPARADOR"),
//                PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_PROCESADO"),
//                PropertyGetter.getConfigProperty("EXTENCION_ARCHIVO_NOPROCESADO")
//        );*/
//        //TareaProgramada.iniciarConsultaEnLote();
//        TareaProgramada.iniciarCotejoRd();
//        TareaProgramada.iniciarReporteRecaudos();
//        TareaProgramada.iniciarReporteRecaudosDiario();
//        TareaProgramada.iniciarGeneracionGed();
//        TareaProgramada.iniciarInterfazIRG();
        
    }

    /**
     * Método ejecutado al cerrarse el contexto de la aplicación.
     * @param sce
     */
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        JpaGenericController.closeEntityManagerFactorySRCW();
        ANIGenericController.closeEntityManagerFactoryANI();
        //SircGenericController.closeEntityManagerFactorySirc();
//        TareaProgramada.detener();
    }
}
