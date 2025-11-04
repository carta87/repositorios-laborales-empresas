package co.gov.rnec.srcw.servlets.business.defuncion;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import co.gov.rnec.srcw.business.defuncion.ModificarRD;
import co.gov.rnec.srcw.business.defuncion.ReporteDefuncion;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.FormularioValidaciones;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rd;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.SircTI;
import co.gov.rnec.srcw.utilities.DateOperations;
import java.lang.reflect.Method;
import java.util.List;
import java.util.ArrayList;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import java.util.Date;

/**
 * <p>
 * Servlet usado para capturar la información a validar para la modificación de
 * un reporte de defunción
 * <br>
 * Fecha de Creación: 29/07/2013
 * </p>
 *
 * @author Leonardo Herrera Rojas
 */
public class ServletModificarRD extends HttpServlet {

    /**
     * Processes requests for both HTTP
     * <code>GET</code> and
     * <code>POST</code> methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @SuppressWarnings("empty-statement")
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=iso-8859-1");
        
        Oficina o = (Oficina) request.getSession(true).getAttribute("oficina");
        String usuario = (String) request.getSession(true).getAttribute("login");
        

        NumDocValidations valNumDoc = new NumDocValidations(new Locale(PropertyGetter.getConfigProperty("IDIOMA_BASE")));
        
        String msgResultado = "";
        ModificarRD proceso = new ModificarRD();
        ReporteDefuncion reporte = new ReporteDefuncion(o, usuario);
        String enlace;
        String link = "";
        String charset = "iso-8859-1";
        
        //variables desde el formulario
        String operacion = request.getParameter("operacion");
        String modulo = request.getParameter("modulo");
        String item = request.getParameter("item");

        //carga de parametros de lenguaje
        Locale currentLocale;
        if (request.getSession(true).getAttribute("language") != null && !request.getSession(true).getAttribute("language").toString().isEmpty()) {
            currentLocale = new Locale(request.getSession(true).getAttribute("language").toString());
        } else {
            currentLocale = new Locale("ES");
        }
        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesDefuncion", currentLocale);
        MessageFormat formatter = new MessageFormat("");
        formatter.setLocale(currentLocale);

        //validar las posibles operaciones
        if (operacion != null) {
            if (operacion.equals("VL-1")) {

                String criterio = request.getParameter("criterioMod");

                operacion = "VL-2";
                enlace = "modificarRd.jsp"
                        + "?modulo=%s"
                        + "&item=%s"
                        + "&criterio=%s"
                        + "&operacion=%s";
                link = String.format(enlace,
                        URLEncoder.encode(modulo, charset),
                        URLEncoder.encode(item, charset),
                        URLEncoder.encode(criterio, charset),
                        URLEncoder.encode(operacion, charset));

                RequestDispatcher dispatcher = request.getRequestDispatcher(response.encodeRedirectURL(link));
                dispatcher.forward(request, response);
            }

            if (operacion.equals("VL-3")) {

                List<Rd> registro;
                registro = getListaRd(request, response);

                if (registro.size() == 0) {
                    operacion = "VL-1";
                    msgResultado = mensajesError.getString("modrd.error.nohaydatos");
                    enlace = "modificarRd.jsp"
                            + "?modulo=%s"
                            + "&item=%s"
                            + "&operacion=%s"
                            + "&mensajeRespuesta=%s";
                    link = String.format(enlace,
                            URLEncoder.encode(modulo, charset),
                            URLEncoder.encode(item, charset),
                            URLEncoder.encode(operacion, charset),
                            URLEncoder.encode(msgResultado, charset));

                } else {
                    operacion = "VL-4";
                    enlace = "modificarRd.jsp"
                            + "?modulo=%s"
                            + "&item=%s"
                            + "&operacion=%s";

                    link = String.format(enlace,
                            URLEncoder.encode(modulo, charset),
                            URLEncoder.encode(item, charset),
                            URLEncoder.encode(operacion, charset));
                    request.getSession(true).setAttribute("registro", registro);
                }
                RequestDispatcher dispatcher = request.getRequestDispatcher(response.encodeRedirectURL(link));
                dispatcher.forward(request, response);
            }

            if (operacion.equals("VL-5")) {
                String numNotas = request.getParameter("totalFiltro");
                StringBuilder registros = null;

                // NOtas
                if (numNotas != null && numNotas.matches("\\d+")) {

                    registros = new StringBuilder();
                    int num = Integer.parseInt(numNotas);
                    String sep = ",";

                    for (int i = 1; i <= num; i++) {
                        if (request.getParameter("check" + i) != null && !request.getParameter("check" + i).isEmpty()) {
                            registros.append(request.getParameter("check" + i)).append(sep);
                        }
                    }
                }

                String registrosSel = registros.toString();

                String[] arrayRd = registrosSel.split(",");
                JpaGenericController<Rd> rdDao = new JpaGenericController<Rd>(Rd.class, JpaGenericController.SRCW);
                String[] params = {"idRD"};
                Rd rd;
                rd = rdDao.find("Rd.findByIdRD", params, Integer.parseInt(arrayRd[0]));
                request.getSession(true).setAttribute("fechaActual", DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY));
                
                rd.setNumDocIdentidadFallecido(valNumDoc.restaurarNumDoc(rd.getClaseDocIdentidadFallecido(), rd.getNumDocIdentidadFallecido()));    
                registrosSel = registrosSel.replaceAll(arrayRd[0] + ",", "");
                request.getSession(true).setAttribute("registrosSel", registrosSel);
                request.getSession(true).setAttribute("rd", rd);

                operacion = "VL-1";
                msgResultado = mensajesError.getString("modrd.error.nohaydatos");
                enlace = "expedirmodificarrd.jsp"
                        + "?modulo=%s"
                        + "&item=%s"
                        + "&operacion=%s"
                        + "&registros=%s"
                        + "&registroActual=%s";
                link = String.format(enlace,
                        URLEncoder.encode(modulo, charset),
                        URLEncoder.encode(item, charset),
                        URLEncoder.encode(operacion, charset),
                        URLEncoder.encode(registros.toString(), charset),
                        URLEncoder.encode(arrayRd[0], charset));
                RequestDispatcher dispatcher = request.getRequestDispatcher(response.encodeRedirectURL(link));
                dispatcher.forward(request, response);

            }

            if (operacion.equals("G")) {
                String primerNombre = "";
                String segundoNombre = "";
                String primerApellido = "";
                String segundoApellido = "";
                Integer particula = 0;
                String sexo = "";
                boolean existeDoc = false;



                try {
                    FormularioValidaciones validacion = null;
                    String claseDocumentoFallecido = request.getParameter("claseDocIdentidadFallecido");
                    String documentoFallecido = request.getParameter("numDocIdentidadFallecido") != null
                            ? request.getParameter("numDocIdentidadFallecido") : "";
                    
                    documentoFallecido = valNumDoc.completarNumDoc(claseDocumentoFallecido, documentoFallecido);

                    JpaGenericController<FormularioValidaciones> daoValidaciones =
                            new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class, JpaGenericController.SRCW);

                    validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                            new String[]{"idItem", "campo", "dato"},
                            Integer.parseInt(item), "verificarClaseDoc", claseDocumentoFallecido);

                    String metodo = validacion.getMetodo();

                    if (!metodo.equals("")) {
                        Method method = null;
                        Object object = null;
                        String[] metodos = metodo.split(",");
                        Class[] types = new Class[]{String.class};
                        for (String str : metodos) {
                            method = reporte.getClass().getMethod(str, types);
                            object = method.invoke(reporte, documentoFallecido);

                            if (object != null) {
                                if (object instanceof SircRCNNuip && ((SircRCNNuip) object).getSerial() != null) {
                                    break;
                                } else if (object instanceof SircRCNNip && ((SircRCNNip) object).getSerial() != null) {
                                    break;
                                }
                            }
                        }

                        if (object == null) {
                            existeDoc = false;
                        }

                        if (object instanceof Ani) {
                            existeDoc = true;
                            Ani ani = (Ani) object;
                            primerNombre = ani.getANINombre1();
                            segundoNombre = ani.getANINombre2();
                            primerApellido = ani.getANIApellido1();
                            segundoApellido = ani.getANIApellido2();
                            particula = ani.getPARId() != null ? ani.getPARId(): 0;
                            sexo = ani.getANISexo();
                        }

                        if (object instanceof SircTI) {
                            existeDoc = true;
                            SircTI sircTI = (SircTI) object;
                            primerNombre = sircTI.getNombre1();
                            segundoNombre = sircTI.getNombre2();
                            primerApellido = sircTI.getApellido1();
                            segundoApellido = sircTI.getApellido2();
                            particula = 0;
                            sexo = sircTI.getSexo();
                        }

                        if (object instanceof SircRCNNuip) {
                            existeDoc = true;
                            SircRCNNuip sircRCN = (SircRCNNuip) object;
                            primerNombre = sircRCN.getNombre1();
                            segundoNombre = sircRCN.getNombre2();
                            primerApellido = sircRCN.getApellido1();
                            segundoApellido = sircRCN.getApellido2();
                            particula = 0;
                            sexo = sircRCN.getSexo();
                        }

                        if (object instanceof SircRCNNip) {
                            existeDoc = true;
                            SircRCNNip sircRCN = (SircRCNNip) object;
                            primerNombre = sircRCN.getNombre1();
                            segundoNombre = sircRCN.getNombre2();
                            primerApellido = sircRCN.getApellido1();
                            segundoApellido = sircRCN.getApellido2();
                            particula = 0;
                            sexo = sircRCN.getSexo();
                        }
                    } else {
                        existeDoc = true;
                    }

                    if (existeDoc == false) {
                        operacion = "VL-1";
                        msgResultado = mensajesError.getString("rd.error.MsgDocumentoNoExisteEnlaBD");
                        enlace = "modificarRd.jsp"
                                + "?modulo=%s"
                                + "&item=%s"
                                + "&operacion=%s"
                                + "&mensajeRespuesta=%s";
                        link = String.format(enlace,
                                URLEncoder.encode(modulo, charset),
                                URLEncoder.encode(item, charset),
                                URLEncoder.encode(operacion, charset),
                                URLEncoder.encode(msgResultado, charset));
                    } else {
                        Boolean inconsistenciaNombres = false;
                        Boolean inconsistenciaSexo = false;
                        if (!metodo.equals("")) {
                            if (!request.getParameter("apellidoFallecido1").equals(primerApellido)
                                    || !request.getParameter("particulaFallecido").equals(particula.toString())
                                    || !request.getParameter("apellidoFallecido2").equals(segundoApellido)
                                    || !request.getParameter("nombreFallecido1").equals(primerNombre)
                                    || !request.getParameter("nombreFallecido2").equals(segundoNombre)) {
                                inconsistenciaNombres = true;
                            }

                            if (!request.getParameter("sexoFallecido").equals(sexo)) {
                                inconsistenciaSexo = true;
                            }
                        }
                        JpaGenericController<Rd> rdDao = new JpaGenericController<Rd>(Rd.class, JpaGenericController.SRCW);
                        String[] params = {"idRD"};
                        Rd rd;
                        rd = rdDao.find("Rd.findByIdRD", params, Integer.parseInt(request.getParameter("registroActual")));

                        rd.setClaseDocIdentidadFallecido(request.getParameter("claseDocIdentidadFallecido"));
                        rd.setCodOficina(request.getParameter("codigoEntidad"));

                        rd.setFechaReporte(DateOperations.getFecha(request.getParameter("fechaReporte"), DateOperations.DATE_FORMAT_DD_MM_YYYY));
                        rd.setNumDocIdentidadFallecido(valNumDoc.completarNumDoc(request.getParameter("claseDocIdentidadFallecido"), request.getParameter("numDocIdentidadFallecido")));
                        rd.setNombre1Fallecido(request.getParameter("nombreFallecido1").toUpperCase());
                        rd.setNombre2Fallecido(request.getParameter("nombreFallecido2").toUpperCase());
                        rd.setApellido1Fallecido(request.getParameter("apellidoFallecido1").toUpperCase());
                        rd.setApellido2Fallecido(request.getParameter("apellidoFallecido2").toUpperCase());
                        rd.setParticulaFallecido(request.getParameter("particulaFallecido") != null
                                && !request.getParameter("particulaFallecido").isEmpty() ? request.getParameter("particulaFallecido") : "0");
                        rd.setSexo(request.getParameter("sexoFallecido"));

                        rd.setFechaDefuncion(DateOperations.getFecha(request.getParameter("fechaDefuncion"), DateOperations.DATE_FORMAT_DD_MM_YYYY));
                        rd.setHoraDefuncion(DateOperations.getFecha("0000-00-00 " + request.getParameter("horaDefuncion") + ":00", DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS));
                        Pais pais = new Pais(Integer.parseInt(request.getParameter("paisDefuncion") != null
                                && !request.getParameter("paisDefuncion").isEmpty() ? request.getParameter("paisDefuncion") : "0"));
                        rd.setPaisDefuncion(pais);
                        Depto depto = new Depto(Short.parseShort(request.getParameter("departamentoDefuncion") != null
                                && !request.getParameter("departamentoDefuncion").isEmpty() ? request.getParameter("departamentoDefuncion") : "0"));
                        rd.setDeptoDefuncion(depto);
                        if (request.getParameter("municipioDefuncion") != null && !request.getParameter("municipioDefuncion").isEmpty()) {
                            JpaGenericController<Mpio> dao = new JpaGenericController<Mpio>(Mpio.class, JpaGenericController.SRCW);
                            Mpio mpio = dao.find("Mpio.findByCodMpio", new String[]{"codMpio"}, Integer.parseInt(request.getParameter("municipioDefuncion")));
                            rd.setMpioDefuncion(mpio);
                        }

                        if (request.getParameter("corregimientoDefuncion") != null && !request.getParameter("corregimientoDefuncion").isEmpty() && !request.getParameter("corregimientoDefuncion").equals("0")) {
                            Correg correg = new Correg(Integer.parseInt(request.getParameter("corregimientoDefuncion")));
                            rd.setCorregDefuncion(correg);
                        } else {
                            rd.setCorregDefuncion(null);
                        }
                        
                        if ("2".equals(request.getParameter("tipoEntidad")) ) {
                            rd.setSerialEntidad(request.getParameter("serial"));
                            rd.setDiligencia(request.getParameter("diligenciaFun"));
                            rd.setFechaDiligencia(DateOperations.getFecha(request.getParameter("fechaDiligenciaFun"), DateOperations.DATE_FORMAT_DD_MM_YYYY));
                            rd.setDocAntecedente(request.getParameter("antecedentefun"));
                            rd.setFechaAntecedente(DateOperations.getFecha(request.getParameter("fechaAntecedenteFun"), DateOperations.DATE_FORMAT_DD_MM_YYYY));
                            rd.setNumAntecedente(request.getParameter("numeroAntecedenteFun"));
                        }

                        if ("3".equals(request.getParameter("tipoEntidad")) ) {
                            rd.setDiligencia(request.getParameter("diligenciaFis"));
                            rd.setFechaDiligencia(DateOperations.getFecha(request.getParameter("fechaDiligenciaFis"), DateOperations.DATE_FORMAT_DD_MM_YYYY));
                            rd.setDocAntecedente(request.getParameter("antecedentefis"));
                            rd.setFechaAntecedente(DateOperations.getFecha(request.getParameter("fechaAntecedenteFis"), DateOperations.DATE_FORMAT_DD_MM_YYYY));
                            rd.setNumAntecedente(request.getParameter("numeroAntecedenteFis"));
                            rd.setFechaCerMedicoSentencia(DateOperations.getFecha(request.getParameter("fechaCertificadoFis"), DateOperations.DATE_FORMAT_DD_MM_YYYY));
                            rd.setCerMedicoSentencia(request.getParameter("certificadoMedicoFis"));
                        }

                        if ("1".equals(request.getParameter("tipoEntidad")) ) {
                            rd.setFechaAntecedente(DateOperations.getFecha(request.getParameter("fechaCertificadoCli"), DateOperations.DATE_FORMAT_DD_MM_YYYY));
                            rd.setNumAntecedente(request.getParameter("certificadoMedicoCli"));
                            rd.setDiligencia("D7");
                            rd.setDocAntecedente("CM");
                        }   

                        rd.setTipoEventoRCx("MR");
                        Estados estado = new Estados("GR");

                        rd.setEstadoProceso(estado);
                        rd.setInconsistenciaNombres(inconsistenciaNombres);
                        rd.setInconsistenciaSexo(inconsistenciaSexo);
                        rd.setInconsistenciaFechaCertificado(Boolean.parseBoolean(request.getParameter("inconsistenciaFechaCertificado")));
                        rd.setInconsistenciaFechaSentencia(Boolean.parseBoolean(request.getParameter("inconsistenciaFechaSentencia")));
                        rd.setInconsistenciaFechaDiligencia(Boolean.parseBoolean(request.getParameter("inconsistenciaFechaDiligencia")));

                        rd.setFechaYHoraGrabacion(new Date());
                        rd.setUsuario(request.getSession().getAttribute("login").toString());

                        String ipAddress = request.getHeader("X-FORWARDED-FOR");
                        if (ipAddress == null) {
                            ipAddress = request.getRemoteAddr();
                        }

                        rd.setIpUsuario(ipAddress);

                        if (proceso.grabarRD(rd)) {
                            String registrosSel = request.getSession(true).getAttribute("registrosSel").toString();
                            if (!registrosSel.equals("")) {
                                String[] arrayRd = registrosSel.split(",");
                                rdDao = new JpaGenericController<Rd>(Rd.class, JpaGenericController.SRCW);
                                params[0] = "idRD";
                                rd = rdDao.find("Rd.findByIdRD", params, Integer.parseInt(arrayRd[0]));
                                request.getSession(true).setAttribute("fechaActual", DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY));

                                registrosSel = registrosSel.replaceAll(arrayRd[0] + ",", "");
                                request.getSession(true).setAttribute("registrosSel", registrosSel);
                                request.getSession(true).setAttribute("rd", rd);

                                operacion = "VL-1";
                                msgResultado = mensajesError.getString("modrd.mrnsaje.guardarmas");
                                enlace = "expedirmodificarrd.jsp"
                                        + "?modulo=%s"
                                        + "&item=%s"
                                        + "&operacion=%s"
                                        + "&mensajeRespuesta=%s"
                                        + "&registroActual=%s";
                                link = String.format(enlace,
                                        URLEncoder.encode(modulo, charset),
                                        URLEncoder.encode(item, charset),
                                        URLEncoder.encode(operacion, charset),
                                        URLEncoder.encode(msgResultado, charset),
                                        URLEncoder.encode(arrayRd[0], charset));
                                RequestDispatcher dispatcher = request.getRequestDispatcher(response.encodeRedirectURL(link));
                                dispatcher.forward(request, response);
                            } else {
                                operacion = "VL-1";
                                msgResultado = mensajesError.getString("modrd.mrnsaje.guardartodo");
                                enlace = "modificarRd.jsp"
                                        + "?modulo=%s"
                                        + "&item=%s"
                                        + "&operacion=%s"
                                        + "&mensajeRespuesta=%s";
                                link = String.format(enlace,
                                        URLEncoder.encode(modulo, charset),
                                        URLEncoder.encode(item, charset),
                                        URLEncoder.encode(operacion, charset),
                                        URLEncoder.encode(msgResultado, charset));
                            }

                        } else {
                            operacion = "VL-1";
                            msgResultado = mensajesError.getString("rd.error.msgErrorFormularioEntrada");
                            enlace = "modificarRd.jsp"
                                    + "?modulo=%s"
                                    + "&item=%s"
                                    + "&operacion=%s"
                                    + "&mensajeRespuesta=%s";
                            link = String.format(enlace,
                                    URLEncoder.encode(modulo, charset),
                                    URLEncoder.encode(item, charset),
                                    URLEncoder.encode(operacion, charset),
                                    URLEncoder.encode(msgResultado, charset));
                        }
                    }


                } catch (Exception e) {
                    operacion = "VL-1";
                    msgResultado = mensajesError.getString("rd.error.msgErrorFormularioEntrada");
                    enlace = "modificarRd.jsp"
                            + "?modulo=%s"
                            + "&item=%s"
                            + "&operacion=%s"
                            + "&mensajeRespuesta=%s";
                    link = String.format(enlace,
                            URLEncoder.encode(modulo, charset),
                            URLEncoder.encode(item, charset),
                            URLEncoder.encode(operacion, charset),
                            URLEncoder.encode(msgResultado, charset));
                    System.out.println("Error al validar el reporte de defunción: " + e.getMessage());
                    RequestDispatcher dispatcher = request.getRequestDispatcher(response.encodeRedirectURL(link));
                    dispatcher.forward(request, response);
                } finally {
                    RequestDispatcher dispatcher = request.getRequestDispatcher(response.encodeRedirectURL(link));
                    dispatcher.forward(request, response);
                }
            }
        }
    }

    public List<Rd> getListaRd(HttpServletRequest request, HttpServletResponse respons) {
        List<Rd> datos = null;
        List<Rd> filtro = new ArrayList<Rd>();
        Integer i;
        Boolean aplica;
        String criterio = request.getParameter("criterio");
        Oficina oficina = (Oficina) request.getSession().getAttribute("oficina");

        JpaGenericController<Rd> rdDao = new JpaGenericController<Rd>(Rd.class, JpaGenericController.SRCW);
        String[] params = {"codOficina"};
        datos = rdDao.findQuery("Rd.findForModRd", params, oficina.getCodOficina());

        NumDocValidations valNumDoc = new NumDocValidations(new Locale(PropertyGetter.getConfigProperty("IDIOMA_BASE")));
        for (i = 0; i < datos.size(); i++) {
            aplica = true;
            if (criterio.equals("1")) {

                if (aplica == true && !request.getParameter("claseDocIdentidadFallecido").equals(datos.get(i).getClaseDocIdentidadFallecido())) {
                    aplica = false;
                }
                if (aplica == true && !valNumDoc.completarNumDoc(request.getParameter("claseDocIdentidadFallecido"), request.getParameter("numDocIdentidadFallecido")).equals(datos.get(i).getNumDocIdentidadFallecido())) {
                    aplica = false;
                }
            }
            if (criterio.equals("2")) {
                if (aplica == true && request.getParameter("apellido1Fallecido") != "" && !request.getParameter("apellido1Fallecido").equals(datos.get(i).getApellido1Fallecido())) {
                    aplica = false;
                }
                if (aplica == true && request.getParameter("particulaFallecido") != "" && !request.getParameter("particulaFallecido").equals(datos.get(i).getParticulaFallecido())) {
                    aplica = false;
                }
                if (aplica == true && request.getParameter("apellido2Fallecido") != "" && !request.getParameter("apellido2Fallecido").equals(datos.get(i).getApellido2Fallecido())) {
                    aplica = false;
                }
                if (aplica == true && request.getParameter("nombre1Fallecido") != "" && !request.getParameter("nombre1Fallecido").equals(datos.get(i).getNombre1Fallecido())) {
                    aplica = false;
                    System.out.println(request.getParameter("nombre1Fallecido") + datos.get(i).getNombre1Fallecido());
                }
                if (aplica == true && request.getParameter("nombre2Fallecido") != "" && !request.getParameter("nombre2Fallecido").equals(datos.get(i).getNombre2Fallecido())) {
                    aplica = false;
                }
                if (aplica == true && request.getParameter("sexo") != "" && !request.getParameter("sexo").equals(datos.get(i).getSexo().toString())) {
                    aplica = false;
                }
                if (aplica == true && request.getParameter("fechaDefuncion") != "" && !request.getParameter("fechaDefuncion").equals(DateOperations.getFechaFormateada(datos.get(i).getFechaDefuncion(), "dd/MM/yyyy"))) {
                    aplica = false;
                }
            }
            if (criterio.equals("3")) {
                if (aplica == true && request.getParameter("fechaReporte") != "" && !request.getParameter("fechaReporte").equals(DateOperations.getFechaFormateada(datos.get(i).getFechaReporte(), "dd/MM/yyyy"))) {
                    aplica = false;
                }
            }

            if (aplica == true) {
                datos.get(i).setNumDocIdentidadFallecido(valNumDoc.restaurarNumDoc(datos.get(i).getClaseDocIdentidadFallecido(), datos.get(i).getNumDocIdentidadFallecido()));
                filtro.add(datos.get(i));
               
            }
        }

        return filtro;
    }
    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">

    /**
     * Handles the HTTP
     * <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Handles the HTTP
     * <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>
}
