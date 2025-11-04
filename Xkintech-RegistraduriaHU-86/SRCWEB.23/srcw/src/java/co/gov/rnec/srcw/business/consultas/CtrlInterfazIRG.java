/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.consultas;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.RcdDao;
import co.gov.rnec.srcw.dataaccess.dao.RcmDao;
import co.gov.rnec.srcw.dataaccess.dao.RcnDao;
import co.gov.rnec.srcw.model.ConsecutivoIRG;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.HistoricoIrg;
import co.gov.rnec.srcw.model.Parametro;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.TextoCorreo;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.EnvioCorreo;
import co.gov.rnec.srcw.web.AbstractCtrl;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.LinkedList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;

/**
 * Clsse que implementa los procesos relacionados con la interfaz IRG
 *
 * @author Leonardo Herrera Rojas 11-16-2018
 */
public class CtrlInterfazIRG extends AbstractCtrl implements Serializable {

    /**
     * Ruta donde se deben almacenar los archivos generados
     */
    private String rutaArchivo;

    /**
     * Nombre del archivo por tipo de registro
     */
    private String nombreArchivo;

    /**
     * Indicador de oficina para nombre del archivo
     */
    private Integer numOficina;

    /**
     * Archivo de datos para cada tipo de oficina y tipo de registro
     */
    private File archivo;

    /**
     * Indica si el proceso generó algun archivo
     */
    private boolean archivoGenerado;

    /**
     * Meses del año para texto de correo.
     */
    private final String[] mesesArray
            = {"Enero", "Febrero", "Marzo", "Abril", "Mayo",
                "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"};

    public CtrlInterfazIRG() {
        archivoGenerado = false;
    }

    /**
     * Crear el archivo para el tipo de oficina
     *
     * @param tipoOficina Tipo de oficina
     *
     * Leonardo Herrera Rojas 16-11-2018
     *
     */
    public void crearArchivo(String tipoOficina) {

        JpaGenericController<Parametro> jpaParametro = new JpaGenericController<Parametro>(Parametro.class);
        Parametro parametro = jpaParametro.find(Integer.parseInt(PropertyGetter.getConfigProperty("RUTA_LOCAL_IRG")));

        rutaArchivo = parametro.getValor() + "/" + DateOperations.getFechaActual("yyyyMMdd") + "/" + tipoOficina.toUpperCase() + "/";
        File folder = new File(rutaArchivo + PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO").toLowerCase());
        if (folder.exists() == false) {
            folder.mkdirs();
        }

        folder = new File(rutaArchivo + PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO").toLowerCase());
        if (folder.exists() == false) {
            folder.mkdirs();
        }

        folder = new File(rutaArchivo + PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION").toLowerCase());
        if (folder.exists() == false) {
            folder.mkdirs();
        }

        if (tipoOficina.equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_CONSULADO"))) {
            numOficina = 0;
        } else if (tipoOficina.equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_REGISTRADURIA"))) {
            numOficina = 1;
        } else if (tipoOficina.equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_NOTARIA"))) {
            numOficina = 2;
        } else if (tipoOficina.equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_CORREGIMIENTO"))) {
            numOficina = 3;
        } else if (tipoOficina.equals(PropertyGetter.getConfigProperty("TIPO_OFICINA_INSPECCION"))) {
            numOficina = 4;
        }

        System.out.println(new Date() + " Proceso IRG inscripcion RCN");
        procesarInscripcionRCN(tipoOficina);
        
        System.out.println(new Date() + " Proceso IRG remplazo RCN");
        procesarRemplazoRCN(tipoOficina);
        
        System.out.println(new Date() + " Proceso IRG inscripcion RCM");
        procesarInscripcionRCM(tipoOficina);
        
        System.out.println(new Date() + " Proceso IRG remplazo RCM");
        procesarRemplazoRCM(tipoOficina);
        
        System.out.println(new Date() + " Proceso IRG inscripcion RCD");
        procesarInscripcionRCD(tipoOficina);
        
        System.out.println(new Date() + " Proceso IRG remplazo RCD");
        procesarRemplazoRCD(tipoOficina);
    }

    /**
     * Consultar y procesar los registros provenientes de la inscripción de
     * registros de nacimiento
     *
     * @param tipoOficina
     *
     * Leonardo Herrera Rojas - 18-11-2018
     */
    public void procesarInscripcionRCN(String tipoOficina) {

        try {

            //consultar el consecutivo para el tipo de registro
            JpaGenericController<ConsecutivoIRG> jpaConsecutivoIRG = new JpaGenericController<ConsecutivoIRG>(ConsecutivoIRG.class);
            ConsecutivoIRG consecutivoIRG = jpaConsecutivoIRG.find("ConsecutivoIRG.findByTipoRegistroOficina", new String[]{"tipoRegistro", "tipoOficina"}, PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"), tipoOficina);

            Integer consecutivo = consecutivoIRG.getConsecutivoCreacion();

            JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);

            System.out.println(new Date() + " Proceso IRG consultar registros");
            List<Rcn> listaRcn = jpaRcn.findQuery("Rcn.findByEstadoEventoTipoOfi", new String[]{"estadoProceso", "tipoEventoRCx", "tipoOficina"},
                    Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO")),
                    Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION")),
                    tipoOficina);

            if (listaRcn != null && !listaRcn.isEmpty() ) {
                
                consecutivo++;

                if (consecutivo > 99) {
                    consecutivo = 1;
                }

                consecutivoIRG.setConsecutivoCreacion(consecutivo);
                jpaConsecutivoIRG.edit(consecutivoIRG);

                nombreArchivo = rutaArchivo + PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO").toLowerCase()
                        + "/" + DateOperations.getFechaFormateada(new Date(), "yyyyMMdd")
                        + "_crearcn_"
                        + numOficina
                        + StringUtils.leftPad(consecutivo.toString(), 2, "0")
                        + ".dat";

                archivo = new File(nombreArchivo);

                RcnDao RcnDao = new RcnDao();
                List<String> listaDatos = RcnDao.consultarIrgInscRcn(tipoOficina);

                if (listaDatos == null) {
                    return;
                }
                if (listaDatos.isEmpty()) {
                    return;
                }
                
                archivoGenerado = true;

                System.out.println(new Date() + " Proceso IRG escribir archivo");
                BufferedWriter escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                for (String dato : listaDatos) {
                    escritura.write(dato.replaceAll("±", "\t"));
                    escritura.write("\r\n");
                }

                escritura.close();

                System.out.println(new Date() + " Proceso IRG actualizar registros");
                RcnDao.actualizarIrgInscRcn(tipoOficina);
                
                /*for (Rcn Rcn : listaRcn) {
                    Rcn.setEstadoProceso(new Estados("II"));
                    Rcn.setFechaActualizacion(new Date());
                    jpaRcn.edit(Rcn);
                }*/

                JpaGenericController<HistoricoIrg> jpaHistoricoIrg = new JpaGenericController<HistoricoIrg>(HistoricoIrg.class);
                HistoricoIrg historicoIrg = new HistoricoIrg();
                historicoIrg.setArchivo(nombreArchivo);
                historicoIrg.setFecha(new Date());
                historicoIrg.setBorrado(0);
                jpaHistoricoIrg.create(historicoIrg);

                System.out.println(new Date() + " Proceso IRG ccopiar archivo");
                copiarArchivo(archivo, tipoOficina, PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"));

            }

        } catch (Exception e) {
            Logger.getLogger(CtrlInterfazIRG.class.getName()).log(Level.SEVERE, null, e);
        }

    }

    /**
     * Consultar y procesar los registros provenientes del remplazo de registros
     * de nacimiento
     *
     * @param tipoOficina
     *
     * Leonardo Herrera Rojas - 18-11-2018
     */
    public void procesarRemplazoRCN(String tipoOficina) {

        try {

            //consultar el consecutivo para el tipo de registro
            JpaGenericController<ConsecutivoIRG> jpaConsecutivoIRG = new JpaGenericController<ConsecutivoIRG>(ConsecutivoIRG.class);
            ConsecutivoIRG consecutivoIRG = jpaConsecutivoIRG.find("ConsecutivoIRG.findByTipoRegistroOficina", new String[]{"tipoRegistro", "tipoOficina"}, PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"), tipoOficina);

            Integer consecutivo = consecutivoIRG.getConsecutivoCreacion();

            JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);

            System.out.println(new Date() + " Proceso IRG consultar registros");
            List<Rcn> listaRcn = jpaRcn.findQuery("Rcn.findByEstadoEventoTipoOfi", new String[]{"estadoProceso", "tipoEventoRCx", "tipoOficina"},
                    Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO")),
                    Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"), PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO")),
                    tipoOficina);

            if (listaRcn != null && !listaRcn.isEmpty()) {
                
                consecutivo++;

                if (consecutivo > 99) {
                    consecutivo = 1;
                }

                consecutivoIRG.setConsecutivoCreacion(consecutivo);
                jpaConsecutivoIRG.edit(consecutivoIRG);

                nombreArchivo = rutaArchivo + PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO").toLowerCase()
                        + "/" + DateOperations.getFechaFormateada(new Date(), "yyyyMMdd")
                        + "_modrcn_"
                        + numOficina
                        + StringUtils.leftPad(consecutivo.toString(), 2, "0")
                        + ".dat";

                archivo = new File(nombreArchivo);

                RcnDao RcnDao = new RcnDao();
                List<String> listaDatos = RcnDao.consultarIrgRempRcn(tipoOficina);

                if (listaDatos == null) {
                    return;
                }
                if (listaDatos.isEmpty()) {
                    return;
                }
                
                archivoGenerado = true;
                System.out.println(new Date() + " Proceso IRG escribir archivo");
                BufferedWriter escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                for (String dato : listaDatos) {
                    escritura.write(dato.replaceAll("±", "\t"));
                    escritura.write("\r\n");
                }

                escritura.close();

                System.out.println(new Date() + " Proceso IRG actualizar registros");
                RcnDao.actualizarIrgRempRcn(tipoOficina);
                /*for (Rcn Rcn : listaRcn) {
                    Rcn.setEstadoProceso(new Estados("II"));
                    Rcn.setFechaActualizacion(new Date());
                    jpaRcn.edit(Rcn);
                }*/

                JpaGenericController<HistoricoIrg> jpaHistoricoIrg = new JpaGenericController<HistoricoIrg>(HistoricoIrg.class);
                HistoricoIrg historicoIrg = new HistoricoIrg();
                historicoIrg.setArchivo(nombreArchivo);
                historicoIrg.setFecha(new Date());
                historicoIrg.setBorrado(0);
                jpaHistoricoIrg.create(historicoIrg);

                System.out.println(new Date() + " Proceso IRG copiar archivo");
                copiarArchivo(archivo, tipoOficina, PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"));

            }

        } catch (Exception e) {
            Logger.getLogger(CtrlInterfazIRG.class.getName()).log(Level.SEVERE, null, e);
        }

    }

    /**
     * Consultar y procesar los registros provenientes de la inscripción de
     * registros de matrimonio
     *
     * @param tipoOficina
     *
     * Leonardo Herrera Rojas - 18-11-2018
     */
    public void procesarInscripcionRCM(String tipoOficina) {

        try {

            //consultar el consecutivo para el tipo de registro
            JpaGenericController<ConsecutivoIRG> jpaConsecutivoIRG = new JpaGenericController<ConsecutivoIRG>(ConsecutivoIRG.class);
            ConsecutivoIRG consecutivoIRG = jpaConsecutivoIRG.find("ConsecutivoIRG.findByTipoRegistroOficina", new String[]{"tipoRegistro", "tipoOficina"}, PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"), tipoOficina);

            Integer consecutivo = consecutivoIRG.getConsecutivoCreacion();

            JpaGenericController<Rcm> jpaRcm = new JpaGenericController<Rcm>(Rcm.class);

            System.out.println(new Date() + " Proceso IRG consultar registros");
            List<Rcm> listaRcm = jpaRcm.findQuery("Rcm.findByEstadoEventoTipoOfi", new String[]{"estadoProceso", "tipoEventoRCx", "tipoOficina"},
                    Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO")),
                    Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION")),
                    tipoOficina);

            if (listaRcm != null && !listaRcm.isEmpty()) {
               
                consecutivo++;

                if (consecutivo > 99) {
                    consecutivo = 1;
                }

                consecutivoIRG.setConsecutivoCreacion(consecutivo);
                jpaConsecutivoIRG.edit(consecutivoIRG);

                nombreArchivo = rutaArchivo + PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO").toLowerCase()
                        + "/" + DateOperations.getFechaFormateada(new Date(), "yyyyMMdd")
                        + "_crearcm_"
                        + numOficina
                        + StringUtils.leftPad(consecutivo.toString(), 2, "0")
                        + ".dat";

                archivo = new File(nombreArchivo);

                RcmDao rcmDao = new RcmDao();
                List<String> listaDatos = rcmDao.consultarIrgInscRcm(tipoOficina);

                if (listaDatos == null) {
                    return;
                }
                if (listaDatos.isEmpty()) {
                    return;
                }

                archivoGenerado = true;
                System.out.println(new Date() + " Proceso IRG escribir archivo");
                BufferedWriter escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                for (String dato : listaDatos) {
                    escritura.write(dato.replaceAll("±", "\t"));
                    escritura.write("\r\n");
                }

                escritura.close();

                System.out.println(new Date() + " Proceso IRG actualizar registros");
                rcmDao.actualizarIrgInscRcm(tipoOficina);

                JpaGenericController<HistoricoIrg> jpaHistoricoIrg = new JpaGenericController<HistoricoIrg>(HistoricoIrg.class);
                HistoricoIrg historicoIrg = new HistoricoIrg();
                historicoIrg.setArchivo(nombreArchivo);
                historicoIrg.setFecha(new Date());
                historicoIrg.setBorrado(0);
                jpaHistoricoIrg.create(historicoIrg);

                System.out.println(new Date() + " Proceso IRG copiar archivo");
                copiarArchivo(archivo, tipoOficina, PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"));

            }

        } catch (Exception e) {
            Logger.getLogger(CtrlInterfazIRG.class.getName()).log(Level.SEVERE, null, e);
        }

    }

    /**
     * Consultar y procesar los registros provenientes del remplazo de registros
     * de matrimonio
     *
     * @param tipoOficina
     *
     * Leonardo Herrera Rojas - 18-11-2018
     */
    public void procesarRemplazoRCM(String tipoOficina) {

        try {

            //consultar el consecutivo para el tipo de registro
            JpaGenericController<ConsecutivoIRG> jpaConsecutivoIRG = new JpaGenericController<ConsecutivoIRG>(ConsecutivoIRG.class);
            ConsecutivoIRG consecutivoIRG = jpaConsecutivoIRG.find("ConsecutivoIRG.findByTipoRegistroOficina", new String[]{"tipoRegistro", "tipoOficina"}, PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"), tipoOficina);

            Integer consecutivo = consecutivoIRG.getConsecutivoCreacion();

            JpaGenericController<Rcm> jpaRcm = new JpaGenericController<Rcm>(Rcm.class);
            System.out.println(new Date() + " Proceso IRG consultar registros");
            List<Rcm> listaRcm = jpaRcm.findQuery("Rcm.findByEstadoEventoTipoOfi", new String[]{"estadoProceso", "tipoEventoRCx", "tipoOficina"},
                    Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO")),
                    Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"), PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO")),
                    tipoOficina);

            if (listaRcm != null && !listaRcm.isEmpty()) {
                
                consecutivo++;

                if (consecutivo > 99) {
                    consecutivo = 1;
                }

                consecutivoIRG.setConsecutivoCreacion(consecutivo);
                jpaConsecutivoIRG.edit(consecutivoIRG);

                nombreArchivo = rutaArchivo + PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO").toLowerCase()
                        + "/" + DateOperations.getFechaFormateada(new Date(), "yyyyMMdd")
                        + "_modrcm_"
                        + numOficina
                        + StringUtils.leftPad(consecutivo.toString(), 2, "0")
                        + ".dat";

                archivo = new File(nombreArchivo);

                RcmDao rcmDao = new RcmDao();
                List<String> listaDatos = rcmDao.consultarIrgRempRcm(tipoOficina);

                if (listaDatos == null) {
                    return;
                }
                if (listaDatos.isEmpty()) {
                    return;
                }

                archivoGenerado = true;
                System.out.println(new Date() + " Proceso IRG esribir archivo");
                BufferedWriter escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                for (String dato : listaDatos) {
                    escritura.write(dato.replaceAll("±", "\t"));
                    escritura.write("\r\n");
                }

                escritura.close();
                System.out.println(new Date() + " Proceso IRG actualizar registros");
                rcmDao.actualizarIrgRempRcm(tipoOficina);

                JpaGenericController<HistoricoIrg> jpaHistoricoIrg = new JpaGenericController<HistoricoIrg>(HistoricoIrg.class);
                HistoricoIrg historicoIrg = new HistoricoIrg();
                historicoIrg.setArchivo(nombreArchivo);
                historicoIrg.setFecha(new Date());
                historicoIrg.setBorrado(0);
                jpaHistoricoIrg.create(historicoIrg);
                
                System.out.println(new Date() + " Proceso IRG copiar archivo");
                copiarArchivo(archivo, tipoOficina, PropertyGetter.getConfigProperty("TIPO_REGISTRO_MATRIMONIO"));

            }

        } catch (Exception e) {
            Logger.getLogger(CtrlInterfazIRG.class.getName()).log(Level.SEVERE, null, e);
        }

    }

    /**
     * Consultar y procesar los registros provenientes de la inscripción de
     * registros de defunción
     *
     * @param tipoOficina
     *
     * Leonardo Herrera Rojas - 18-11-2018
     */
    public void procesarInscripcionRCD(String tipoOficina) {

        try {

            //consultar el consecutivo para el tipo de registro
            JpaGenericController<ConsecutivoIRG> jpaConsecutivoIRG = new JpaGenericController<ConsecutivoIRG>(ConsecutivoIRG.class);
            ConsecutivoIRG consecutivoIRG = jpaConsecutivoIRG.find("ConsecutivoIRG.findByTipoRegistroOficina", new String[]{"tipoRegistro", "tipoOficina"}, PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"), tipoOficina);

            Integer consecutivo = consecutivoIRG.getConsecutivoCreacion();

            JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
            System.out.println(new Date() + " Proceso IRG consultar registros");
            List<Rcd> listaRcd = jpaRcd.findQuery("Rcd.findByEstadoEventoTipoOfi", new String[]{"estadoProceso", "tipoEventoRCx", "tipoOficina"},
                    Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO")),
                    Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION"), PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_INSCRIPCION")),
                    tipoOficina);

            if (listaRcd != null &&  !listaRcd.isEmpty()) {
                
                consecutivo++;

                if (consecutivo > 99) {
                    consecutivo = 1;
                }

                consecutivoIRG.setConsecutivoCreacion(consecutivo);
                jpaConsecutivoIRG.edit(consecutivoIRG);

                nombreArchivo = rutaArchivo + PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION").toLowerCase()
                        + "/" + DateOperations.getFechaFormateada(new Date(), "yyyyMMdd")
                        + "_crearcd_"
                        + numOficina
                        + StringUtils.leftPad(consecutivo.toString(), 2, "0")
                        + ".dat";

                archivo = new File(nombreArchivo);

                RcdDao RcdDao = new RcdDao();
                List<String> listaDatos = RcdDao.consultarIrgInscRcd(tipoOficina);

                if (listaDatos == null) {
                    return;
                }
                if (listaDatos.isEmpty()) {
                    return;
                }
                
                archivoGenerado = true;
                System.out.println(new Date() + " Proceso IRG escribir archivo");
                BufferedWriter escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                for (String dato : listaDatos) {
                    escritura.write(dato.replaceAll("±", "\t"));
                    escritura.write("\r\n");
                }

                escritura.close();
                System.out.println(new Date() + " Proceso IRG actualizar registros");
                RcdDao.actualizarIrgInscRcd(tipoOficina);

                JpaGenericController<HistoricoIrg> jpaHistoricoIrg = new JpaGenericController<HistoricoIrg>(HistoricoIrg.class);
                HistoricoIrg historicoIrg = new HistoricoIrg();
                historicoIrg.setArchivo(nombreArchivo);
                historicoIrg.setFecha(new Date());
                historicoIrg.setBorrado(0);
                jpaHistoricoIrg.create(historicoIrg);

                System.out.println(new Date() + " Proceso IRG copiar archivo");
                copiarArchivo(archivo, tipoOficina, PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"));

            }

        } catch (Exception e) {
            Logger.getLogger(CtrlInterfazIRG.class.getName()).log(Level.SEVERE, null, e);
        }

    }

    /**
     * Consultar y procesar los registros provenientes del remplazo de registros
     * de defunción
     *
     * @param tipoOficina
     *
     * Leonardo Herrera Rojas - 18-11-2018
     */
    public void procesarRemplazoRCD(String tipoOficina) {

        try {

            //consultar el consecutivo para el tipo de registro
            JpaGenericController<ConsecutivoIRG> jpaConsecutivoIRG = new JpaGenericController<ConsecutivoIRG>(ConsecutivoIRG.class);
            ConsecutivoIRG consecutivoIRG = jpaConsecutivoIRG.find("ConsecutivoIRG.findByTipoRegistroOficina", new String[]{"tipoRegistro", "tipoOficina"}, PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"), tipoOficina);

            Integer consecutivo = consecutivoIRG.getConsecutivoCreacion();

            JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
            System.out.println(new Date() + " Proceso IRG consultar registros");
            List<Rcd> listaRcd = jpaRcd.findQuery("Rcd.findByEstadoEventoTipoOfi", new String[]{"estadoProceso", "tipoEventoRCx", "tipoOficina"},
                    Arrays.asList(PropertyGetter.getConfigProperty("ESTADO_AUTORIZADO"), PropertyGetter.getConfigProperty("ESTADO_CONFIRMACION_GRABADO")),
                    Arrays.asList(PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"), PropertyGetter.getConfigProperty("TIPO_EVENTO_POSTGRABACION_REEMPLAZO")),
                    tipoOficina);

            if (listaRcd != null && !listaRcd.isEmpty()) {
                
                consecutivo++;

                if (consecutivo > 99) {
                    consecutivo = 1;
                }

                consecutivoIRG.setConsecutivoCreacion(consecutivo);
                jpaConsecutivoIRG.edit(consecutivoIRG);

                nombreArchivo = rutaArchivo + PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION").toLowerCase()
                        + "/" + DateOperations.getFechaFormateada(new Date(), "yyyyMMdd")
                        + "_modrcd_"
                        + numOficina
                        + StringUtils.leftPad(consecutivo.toString(), 2, "0")
                        + ".dat";

                archivo = new File(nombreArchivo);

                RcdDao RcdDao = new RcdDao();
                List<String> listaDatos = RcdDao.consultarIrgRempRcd(tipoOficina);

                if (listaDatos == null) {
                    return;
                }
                if (listaDatos.isEmpty()) {
                    return;
                }
                
                archivoGenerado = true;
                System.out.println(new Date() + " Proceso IRG escribir archivo");
                BufferedWriter escritura = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(archivo, true), PropertyGetter.getConfigProperty("CODIFICACION_ANSI")));
                for (String dato : listaDatos) {
                    escritura.write(dato.replaceAll("±", "\t"));
                    escritura.write("\r\n");
                }

                escritura.close();
                System.out.println(new Date() + " Proceso IRG actualizar registros");
                RcdDao.actualizarIrgRempRcd(tipoOficina);

                JpaGenericController<HistoricoIrg> jpaHistoricoIrg = new JpaGenericController<HistoricoIrg>(HistoricoIrg.class);
                HistoricoIrg historicoIrg = new HistoricoIrg();
                historicoIrg.setArchivo(nombreArchivo);
                historicoIrg.setFecha(new Date());
                historicoIrg.setBorrado(0);
                jpaHistoricoIrg.create(historicoIrg);

                System.out.println(new Date() + " Proceso IRG copiar archivos");
                copiarArchivo(archivo, tipoOficina, PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"));

            }

        } catch (Exception e) {
            Logger.getLogger(CtrlInterfazIRG.class.getName()).log(Level.SEVERE, null, e);
        }

    }

    /**
     * Copiar el archivo generado a la ruta compartida por la RNEC
     *
     * @param origen Archiivo que se desea copiar
     */
    private void copiarArchivo(File origen, String tipoOficina, String tipoRegistro) {
        try {

            JpaGenericController<Parametro> jpaParametro = new JpaGenericController<Parametro>(Parametro.class);
            Parametro parametro = jpaParametro.find(Integer.parseInt(PropertyGetter.getConfigProperty("RUTA_COMPARTIDA_IRG")));

            String rutaDestino = parametro.getValor() + "/" + DateOperations.getFechaActual("yyyyMMdd") + "/" + tipoOficina.toUpperCase() + "/" + tipoRegistro.toLowerCase();
            File folder = new File(rutaDestino );
            if (folder.exists() == false) {
                folder.mkdirs();
            }


            rutaDestino = rutaDestino + "/" + origen.getName();
            File destino = new File(rutaDestino);
            FileUtils.copyFile(origen, destino);
        } catch (Exception e) {
            Logger.getLogger(CtrlInterfazIRG.class.getName()).log(Level.SEVERE, null, e);

        }
    }

    /**
     * Enviar por correo electrónico la notificación de ejecución del proceso
     *
     * Leonardo Herrera Rojas - 27-11-2018
     */
    public void enviarCorreo() {
        JpaGenericController<TextoCorreo> daoCorreo = new JpaGenericController<TextoCorreo>(TextoCorreo.class);
        TextoCorreo textoCorreo = daoCorreo.find("TextoCorreo.findByCodCorreo", new String[]{"codCorreo"}, PropertyGetter.getConfigProperty("CODIGO_CORREO_ARCHIVO_IRG"));

        EnvioCorreo correo = new EnvioCorreo();
        //Contenido del correo.        
        String texto = textoCorreo.getTextoCorreo();

        try {

            texto = texto.replace("@dia", DateOperations.getFechaFormateada(new Date(), "dd"));
            texto = texto.replace("@mes", mesesArray[Integer.parseInt(DateOperations.getFechaFormateada(new Date(), "MM")) - 1]);
            texto = texto.replace("@ano", DateOperations.getFechaFormateada(new Date(), "yyyy"));

            correo.setText(texto);

            JpaGenericController<Parametro> jpaParametro = new JpaGenericController<Parametro>(Parametro.class);
            Parametro parametro = jpaParametro.find(Integer.parseInt(PropertyGetter.getConfigProperty("CORREO_IRG_PARAMETRO")));

            List<String> buzones = new LinkedList<String>(Arrays.asList(parametro.getValor().split(";")));

            if (buzones != null && !buzones.isEmpty()) {
                String para = buzones.get(0);
                buzones.remove(0);
                List<String> copia = !buzones.isEmpty() ? buzones : null;
                correo.prepararCorreo(para, copia, textoCorreo.getAsuntoCorreo());

                correo.enviarCorreo();
            }
        } catch (Exception ex) {
            Logger.getLogger(CtrlInterfazIRG.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Eliminar del sistema los archivos que hayan superado el periodo máximo de
     * almacenamiento
     *
     * Leonardo Herrera Rojas - 03-12-2018
     *
     */
    public void limpiarHistórico() {
        try {
            JpaGenericController<Parametro> jpaParametro = new JpaGenericController<Parametro>(Parametro.class);
            Parametro parametro = jpaParametro.find(Integer.parseInt(PropertyGetter.getConfigProperty("PERMANENCIA_ARCHIVOS_IRG")));

            Integer tiempo = Integer.parseInt(parametro.getValor()) * -1;

            GregorianCalendar calendar = new GregorianCalendar();
            calendar.add(Calendar.MONTH, tiempo);
            Date fechaFinal = calendar.getTime();

            JpaGenericController<HistoricoIrg> jpaHistoricoIrg = new JpaGenericController<HistoricoIrg>(HistoricoIrg.class);
            List<HistoricoIrg> historicoIrg = jpaHistoricoIrg.findQuery("HistoricoIrg.findByMenorFecha", new String[]{"fecha"}, fechaFinal);

            if (historicoIrg != null) {
                for (int i = 0; i < historicoIrg.size(); i++) {
                    File arcBorrar = new File(historicoIrg.get(i).getArchivo());
                    if (arcBorrar.exists()) {
                        arcBorrar.delete();
                    }
                    historicoIrg.get(i).setBorrado(1);
                    jpaHistoricoIrg.edit(historicoIrg.get(i));
                }
            }

        } catch (Exception e) {
            Logger.getLogger(CtrlInterfazIRG.class.getName()).log(Level.SEVERE, null, e);
        }
    }

    public boolean getArchivoGenerado() {
        return archivoGenerado;
    }

    public void setArchivoGenerado(boolean archivoGenerado) {
        this.archivoGenerado = archivoGenerado;
    }

}
