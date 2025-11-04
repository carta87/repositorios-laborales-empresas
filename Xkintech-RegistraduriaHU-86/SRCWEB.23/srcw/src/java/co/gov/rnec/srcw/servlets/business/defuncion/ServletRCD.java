/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.servlets.business.defuncion;

import co.gov.rnec.srcw.business.defuncion.RegistroCivilDefuncion;
import co.gov.rnec.srcw.business.impresion.CtrlImpresionBorrador;
import co.gov.rnec.srcw.business.impresion.GenericPrinterManger;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.FormularioValidaciones;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.TipoAntecedenteRCx;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.utilities.Utilidades;
import co.gov.rnec.srcw.view.logistica.VCAni;
import co.gov.rnec.srcw.view.logistica.VCRCGeneral;
import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * <p>
 * Servlet usado para capturar la información a validar para la expedición de un
 * registro civil de defunción.
 * <br>
 * Fecha de Creación: 11/01/2013 Fecha Modificacion: 18/01/2016 Sergio Andres
 * Reyes Lopez
 * </p>
 *
 * @author Leonardo Reyes - IDSYSTEM
 */
public class ServletRCD extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(ServletRCD.class.getName());
    
    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se obtiene el valor del parametro clickLibroVarios y se reenvia al jsp.</li>
     * </ul>
     * 2018-03-02<br>
     * José Polo.
     * </p>
     * 
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void validarPeticion(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=iso-8859-1");

        HttpSession sesion = request.getSession(true);

        if (sesion.getAttribute("login") != null) {
            String login = (String) request.getSession(true).getAttribute("login");
            
            LOG.log(Level.INFO, "ExpedirRCD - {0} - ServletRCD - Ingresa a Servlet", login);
            
            Locale currentLocale;

            if (sesion.getAttribute("language") != null && !sesion.getAttribute("language").toString().isEmpty()) {
                currentLocale = new Locale(sesion.getAttribute("language").toString());
            } else {
                currentLocale = new Locale("ES");
            }

            String operacion = request.getParameter("operacion");
            String clickLibroVarios = request.getParameter("clickLibroVarios");
            request.getSession().setAttribute("clickLibroVarios", clickLibroVarios);

            if (Utilidades.isEmptyOrNullable(operacion)) {
                HttpSession session = request.getSession(true);
                operacion = (String) session.getAttribute("operacion");

            }

            if (operacion != null && operacion.equals("G")) {
                prepararDatos(request, response);
            } else if (operacion != null && operacion.equals("B")) {
                imprimirBorrador(request, response);
            } else if (operacion != null && operacion.equals("CN")) {
                validarDobleInscripcion(request, response, currentLocale);
            } else {
                sesion.removeAttribute("docAntecedentes");
                sesion.removeAttribute("docTestigos");
                sesion.removeAttribute("docAntecedente");
                sesion.removeAttribute("nameFileExport");
                sesion.removeAttribute("mostrarBorrador");
                sesion.removeAttribute("listaNotasDesc");
                sesion.removeAttribute("listaNotas");
                sesion.removeAttribute("descAntecedenteSesion");
                sesion.removeAttribute("descDeclaranteSesion");
                sesion.removeAttribute("fechaSentencia");
                sesion.removeAttribute("datoFechaMayor");
                sesion.removeAttribute("mensajeDobleInscripcion");

                String redireccion;
                String link = "";
                String charset = "iso-8859-1";
                Rcd rcd = new Rcd();

                try {
                    String modulo = request.getParameter("modulo");
                    String item = request.getParameter("item");

                    String claseDocFallecido = request.getParameter("claseDocIFallecido");
                    String numDocFallecido = request.getParameter("numDocFallecido") != null && !request.getParameter("numDocFallecido").isEmpty()
                            ? request.getParameter("numDocFallecido")
                            : request.getParameter("numDocFallecidoRC") != null && !request.getParameter("numDocFallecidoRC").isEmpty()
                            ? request.getParameter("numDocFallecidoRC") : null;

                    String apellido1Fallecido = request.getParameter("apellido1Fallecido");
                    String apellido2Fallecido = request.getParameter("apellido2Fallecido");
                    String nombre1Fallecido = request.getParameter("nombre1Fallecido");
                    String nombre2Fallecido = request.getParameter("nombre2Fallecido");
                    String particulaFallecido = request.getParameter("particulaFallecido");
                    String sexo = request.getParameter("sexo");
                    String fechaDefuncion = request.getParameter("fechaDefuncion");

                    String tipoDenunciante = request.getParameter("tipoDenunciante");
                    String claseDocDenunciante = request.getParameter("claseDocDenunciante");

                    String numDocDenunciante = request.getParameter("numDocDenunciante");

                    String claseDocTestigo1 = request.getParameter("claseDocTestigo1");
                    String numDocTestigo1 = request.getParameter("numDocTestigo1");

                    String claseDocTestigo2 = request.getParameter("claseDocTestigo2");
                    String numDocTestigo2 = request.getParameter("numDocTestigo2");
                    String codDocAntecedente = request.getParameter("docAntecedente");

                    //Datos Oficina reportante
                    Oficina oficina = (Oficina) sesion.getAttribute("oficina");
                    rcd.setCodOficinaRCD(oficina != null ? oficina : null);
                    rcd.setNombresFuncionarioAutoriza(oficina != null ? oficina.getFuncionarioResponsable() : null);

                    //inscrito
                    rcd.setClaseDocIdentidadFallecido(claseDocFallecido != null && !claseDocFallecido.isEmpty()
                            ? new ClaseDoc(claseDocFallecido) : null);
                    rcd.setNumDocIdentidadFallecido(numDocFallecido != null && !numDocFallecido.isEmpty() ? numDocFallecido.toUpperCase() : null);
                    rcd.setNombre1Fallecido(nombre1Fallecido != null ? nombre1Fallecido.toUpperCase() : nombre1Fallecido);
                    rcd.setNombre2Fallecido(nombre2Fallecido != null ? nombre2Fallecido.toUpperCase() : nombre2Fallecido);
                    rcd.setApellido1Fallecido(apellido1Fallecido != null ? apellido1Fallecido.toUpperCase() : apellido1Fallecido);
                    rcd.setApellido2Fallecido(apellido2Fallecido != null ? apellido2Fallecido.toUpperCase() : apellido2Fallecido);
                    rcd.setParticulaFallecido(particulaFallecido);
                    rcd.setSexo(sexo == null || sexo.isEmpty() ? null : new Sexo(sexo));
                    rcd.setFechaDefuncion(fechaDefuncion != null && !fechaDefuncion.isEmpty() ? DateOperations.getFecha(fechaDefuncion, DateOperations.DATE_FORMAT_DD_MM_YYYY) : null);

                    //denunciante
                    rcd.setTipoDeclarante(tipoDenunciante == null || tipoDenunciante.isEmpty() ? null : tipoDenunciante.charAt(0));
                    rcd.setClaseDocIdentidadDenunciante(claseDocDenunciante == null || claseDocDenunciante.isEmpty()
                            ? null : new ClaseDoc(claseDocDenunciante));
                    rcd.setNumDocIdentidadDenunciante(numDocDenunciante != null && !numDocDenunciante.isEmpty() ? numDocDenunciante.toUpperCase() : null);

                    //testigos
                    rcd.setClaseDocIdentidadTestigo1(claseDocTestigo1 == null || claseDocTestigo1.isEmpty()
                            ? null : new ClaseDoc(claseDocTestigo1));
                    rcd.setNumDocIdentidadTestigo1(numDocTestigo1 != null && !numDocTestigo1.isEmpty() ? numDocTestigo1.toUpperCase() : null);

                    rcd.setClaseDocIdentidadTestigo2(claseDocTestigo2 == null || claseDocTestigo2.isEmpty()
                            ? null : new ClaseDoc(claseDocTestigo2));
                    rcd.setNumDocIdentidadTestigo2(numDocTestigo2 != null && !numDocTestigo2.isEmpty() ? numDocTestigo2.toUpperCase() : null);

                    Boolean reconfirmar = request.getParameter("reconfirmar") != null && !request.getParameter("reconfirmar").isEmpty()
                            ? Boolean.valueOf(request.getParameter("reconfirmar")) : null;

                    String mensaje;

                    Oficina o = (Oficina) request.getSession(true).getAttribute("oficina");
                    String usuario = (String) request.getSession(true).getAttribute("login");

                    RegistroCivilDefuncion registro = new RegistroCivilDefuncion(currentLocale, o, usuario);

                    Rcd rcdValidado
                            = registro.validarImplicadosRCD(rcd, Integer.parseInt(item), sesion, reconfirmar);
                    mensaje = registro.getMsgResultado();

                    if (rcdValidado == null) {
                        sesion.setAttribute("mensajeExpRCD", mensaje.replace("'", "\\'"));
                        sesion.setAttribute("docAntecedentes", registro.getDocAntecedentes());
                        sesion.setAttribute("docTestigos", registro.getDocumentoTestigos());
                        sesion.setAttribute("docAntecedente", codDocAntecedente);

                        redireccion = "registrocivildefuncion.jsp?modulo=%s&item=%s";

                        link = String.format(redireccion,
                                URLEncoder.encode(modulo, charset),
                                URLEncoder.encode(item, charset));
                    } else {
                        if (registro.getDocAntecedentes() != null && !registro.getDocAntecedentes().isEmpty()) {
                            sesion.setAttribute("docAntecedentes", registro.getDocAntecedentes());
                            sesion.setAttribute("docTestigos", registro.getDocumentoTestigos());

                            //if (registro.getDocumentoTestigos()) {
                            //    sesion.setAttribute("docAntecedente", registro.getDocAntecedentes().get(0).getCodTipoDocAntecedente());
                            //}
                            sesion.setAttribute("docAntecedente", codDocAntecedente);

                            VCRCGeneral control = new VCRCGeneral();

                            sesion.setAttribute("bloques", control.getBloquesPresentarFormulario(item, "2").replace("\"", "'"));
                            sesion.setAttribute("notas", control.getNotasFormulario(item).replace("\"", "'"));
                        }

                        sesion.setAttribute("nafsEditable", numDocFallecido != null && !numDocFallecido.isEmpty());
                        sesion.setAttribute("horaActual", DateOperations.getFechaActual(DateOperations.TIME_FORMAT_HH_MM));

                        if (o.getCodOficinaAutoriza() != null && !oficina.getCodOficinaAutoriza().equals("")) {
                            sesion.setAttribute("codOficinaAutorizaD", o.getCodOficinaAutoriza());
                            JpaGenericController<Oficina> dao = new JpaGenericController<Oficina>(Oficina.class);
                            Oficina ofAutoriza = dao.find("Oficina.findByCodOficina", new String[]{"codOficina"}, oficina.getCodOficinaAutoriza());
                            sesion.setAttribute("desOficinaAutrizaD", ofAutoriza.getDescripcion());
                        }

                        redireccion = "expedirregistrocivildefuncion.jsp"
                                + "?modulo=%s"
                                + "&item=%s";

                        link = String.format(redireccion,
                                URLEncoder.encode(modulo, charset),
                                URLEncoder.encode(item, charset));
                    }
                } finally {
                    if (rcd.getFechaDefuncion() != null) {
                        sesion.setAttribute("fechaDefuncion", DateOperations.getFechaFormateada(rcd.getFechaDefuncion(), DateOperations.DATE_FORMAT_DD_MM_YYYY));
                    }

                    sesion.setAttribute("fechaactual", DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY));
                    sesion.setAttribute("expRcd", rcd);
                    sesion.setAttribute("operacion", TipoOperacionRCD.continuar.getOperacion());
                    response.sendRedirect(response.encodeRedirectURL(link));
                }
            }
        } else {
            response.sendRedirect("index.jsp");
        }
    }

    /**
     * Procesa la petición de expedir un registro civil de defunción.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     *
     * Modificado: incluir la información adicional del documento antecedente
     * como una nota Autor: Leonardo Herrera Rojas Fecha 03-18-2015
     *
     * Modificado: incluir la información adicional del declarante jurídico como
     * una nota Autor: Leonardo Herrera Rojas Fecha 03-18-2015
     */
    private void prepararDatos(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=iso-8859-1");
        String redireccion = "";
        String link = "registrocivildefuncion.jsp";
        String charset = "iso-8859-1";
        String mensaje = "";
        boolean error = false;
        String modulo = request.getParameter("modulo") != null ? request.getParameter("modulo") : "0";
        String item = request.getParameter("item");
        HttpSession sesion = request.getSession(true);
        sesion.removeAttribute("e_RCD_IB");
        sesion.setAttribute("mensajeExpRCD", "");
        Locale currentLocale;
        
        String login = (String) request.getSession(true).getAttribute("login");
        
        LOG.log(Level.INFO, "ExpedirRCD - {0} - ServletRCD - Grabaci\u00f3n - Inicia Validaciones", login);
        
        if (sesion.getAttribute("language") != null && !sesion.getAttribute("language").toString().isEmpty()) {
            currentLocale = new Locale(sesion.getAttribute("language").toString());
        } else {
            currentLocale = new Locale("ES");
        }

        String nafsEditable = request.getParameter("nafsEditable");
        //Fecha y Hora de Defunción.
        String fechaDefuncion = request.getParameter("fechaDefuncion") != null
                && !request.getParameter("fechaDefuncion").isEmpty() ? request.getParameter("fechaDefuncion") : "";
        String horaDefuncion = request.getParameter("horaDefuncion");

        if (fechaDefuncion.equals(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY)) && horaDefuncion != null && !horaDefuncion.isEmpty()) {

            String horaActual = DateOperations.getFechaActual(DateOperations.TIME_FORMAT_HH_MM);

            if (horaDefuncion.compareTo(horaActual) > 0) {
                error = true;
                ResourceBundle mensajesDefuncion = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesDefuncion", currentLocale);
                MessageFormat formatter = new MessageFormat("");
                formatter.setLocale(currentLocale);
                formatter.applyPattern(mensajesDefuncion.getString("exprcd.val.error.horadefuncioninvalida"));
                Object[] argumentosMensaje = {horaActual};
                mensaje = formatter.format(argumentosMensaje);
            }
        }

        //Oficina que reporta
        String codigoEntidad = request.getParameter("codigoEntidad");
        //Inscrito
        String claseDocIFallecido = request.getParameter("claseDocIFallecido") != null ? request.getParameter("claseDocIFallecido") : request.getParameter("claseDocIFallecidoH");
        String numDocFallecido = request.getParameter("numDocFallecido");
        String apellido1Fallecido = request.getParameter("apellido1Fallecido");
        String particulaFallecido = request.getParameter("particulaFallecido") != null
                ? !request.getParameter("particulaFallecido").isEmpty() ? request.getParameter("particulaFallecido") : "0"
                : request.getParameter("particulaFallecidoH") != null
                && !request.getParameter("particulaFallecidoH").isEmpty() ? request.getParameter("particulaFallecidoH") : "0";
        String apellido2Fallecido = request.getParameter("apellido2Fallecido");
        String nombre1Fallecido = request.getParameter("nombre1Fallecido");
        String nombre2Fallecido = request.getParameter("nombre2Fallecido");
        String sexoFallecido = request.getParameter("sexo") != null
                ? !request.getParameter("sexo").isEmpty() ? request.getParameter("sexo") : ""
                : request.getParameter("sexoH") != null && !request.getParameter("sexoH").isEmpty() ? request.getParameter("sexoH") : "";
        //Lugar de defunción.
        String paisDefuncion = request.getParameter("paisDefuncion") != null
                ? !request.getParameter("paisDefuncion").isEmpty() ? request.getParameter("paisDefuncion") : "0"
                : request.getParameter("paisDefuncionH") != null && !request.getParameter("paisDefuncionH").isEmpty() ? request.getParameter("paisDefuncionH") : "0";
        String departamentoDefuncion = request.getParameter("departamentoDefuncion") != null
                ? !request.getParameter("departamentoDefuncion").isEmpty() ? request.getParameter("departamentoDefuncion") : "0"
                : request.getParameter("departamentoDefuncionH") != null && !request.getParameter("departamentoDefuncionH").isEmpty() ? request.getParameter("departamentoDefuncionH") : "0";

        String municipioDefuncion = request.getParameter("municipioDefuncion") != null
                ? !request.getParameter("municipioDefuncion").isEmpty() ? request.getParameter("municipioDefuncion") : "0"
                : request.getParameter("municipioDefuncionH") != null && !request.getParameter("municipioDefuncionH").isEmpty() ? request.getParameter("municipioDefuncionH") : "0";

        String corregimientoDefuncion = request.getParameter("corregimientoDefuncion") != null
                && !request.getParameter("corregimientoDefuncion").isEmpty() ? request.getParameter("corregimientoDefuncion") : "0";

        String documentoPresentado = request.getParameter("docAntecedente") != null
                ? !request.getParameter("docAntecedente").isEmpty() ? request.getParameter("docAntecedente") : null
                : request.getParameter("docAntecedenteH") != null && !request.getParameter("docAntecedenteH").isEmpty() ? request.getParameter("docAntecedenteH") : null;

        //Denunciante
        String tipoDenunciante = request.getParameter("tipoDenunciante");

        String tipoDenuncianteJuridico
                = request.getParameter("tipoDenuncianteJuridico") != null && !request.getParameter("tipoDenuncianteJuridico").isEmpty()
                ? request.getParameter("tipoDenuncianteJuridico")
                : request.getParameter("tipoDenuncianteJuridicoH") != null && !request.getParameter("tipoDenuncianteJuridicoH").isEmpty()
                ? request.getParameter("tipoDenuncianteJuridicoH") : null;

        String claseDocDenunciante = request.getParameter("claseDocDenunciante") != null
                ? request.getParameter("claseDocDenunciante") : request.getParameter("claseDocDenuncianteH");
        String numDocDenunciante = request.getParameter("numDocDenunciante") != null ? request.getParameter("numDocDenunciante") : "";
        String apellido1Denunciante = request.getParameter("apellido1Denunciante");
        String particulaDenunciante = request.getParameter("particulaDenunciante") != null
                ? !request.getParameter("particulaDenunciante").isEmpty() ? request.getParameter("particulaDenunciante") : "0"
                : request.getParameter("particulaDenunciante") != null
                && !request.getParameter("particulaDenuncianteH").isEmpty() ? request.getParameter("particulaDenuncianteH") : "0";
        String apellido2Denunciante = request.getParameter("apellido2Denunciante");
        String nombre1Denunciante = request.getParameter("nombre1Denunciante");
        String nombre2Denunciante = request.getParameter("nombre2Denunciante");

        //Testigos
        String claseDocTestigo1 = request.getParameter("claseDocTestigo1") != null
                ? request.getParameter("claseDocTestigo1") : request.getParameter("claseDocTestigo1H");
        String numDocTestigo1 = request.getParameter("numDocTestigo1") != null ? request.getParameter("numDocTestigo1") : "";
        String apellido1Testigo1 = request.getParameter("apellido1Testigo1");
        String particulaTestigo1 = request.getParameter("particulaTestigo1") != null
                ? !request.getParameter("particulaTestigo1").isEmpty() ? request.getParameter("particulaTestigo1") : "0"
                : request.getParameter("particulaTestigo1") != null
                && !request.getParameter("particulaTestigo1H").isEmpty() ? request.getParameter("particulaTestigo1H") : "0";
        String apellido2Testigo1 = request.getParameter("apellido2Testigo1");
        String nombre1Testigo1 = request.getParameter("nombre1Testigo1");
        String nombre2Testigo1 = request.getParameter("nombre2Testigo1");

        String claseDocTestigo2 = request.getParameter("claseDocTestigo2") != null
                ? request.getParameter("claseDocTestigo2") : request.getParameter("claseDocTestigo2H");
        String numDocTestigo2 = request.getParameter("numDocTestigo2") != null ? request.getParameter("numDocTestigo2") : "";
        String apellido1Testigo2 = request.getParameter("apellido1Testigo2");
        String particulaTestigo2 = request.getParameter("particulaTestigo2") != null
                ? !request.getParameter("particulaTestigo2").isEmpty() ? request.getParameter("particulaTestigo2") : "0"
                : request.getParameter("particulaTestigo2") != null
                && !request.getParameter("particulaTestigo2H").isEmpty() ? request.getParameter("particulaTestigo2H") : "0";
        String apellido2Testigo2 = request.getParameter("apellido2Testigo2");
        String nombre1Testigo2 = request.getParameter("nombre1Testigo2");
        String nombre2Testigo2 = request.getParameter("nombre2Testigo2");

        //
        String nombreInspector = request.getParameter("nombreInspector");
        String cargoInspector = request.getParameter("cargoInspector");

        //
        String juzgado = request.getParameter("juzgado");
        String fechaSentencia = request.getParameter("fechaSentencia");

        //
        String numCertificadoDefuncion = request.getParameter("numCertificadoDefuncion");

        //
        String nombreFuncionario = request.getParameter("nombreFuncionario");
        String cargoFuncionario = request.getParameter("cargoFuncionario");

        String numNotas = request.getParameter("numNotas");
        StringBuilder notas = null;
        StringBuilder notasIRG = null;

        String fechaInscripcion = request.getParameter("fechaInscripcion") != null
                && !request.getParameter("fechaInscripcion").isEmpty() ? request.getParameter("fechaInscripcion") : "";
        String funcionarioAutoriza = request.getParameter("nombreFuncionarioAutoriza");

        String oficinaAutoriza = request.getParameter("oficinaAutorizaD");

        Rcd rcd = new Rcd();
        Boolean generarLibVarios = false;
        try {
            rcd.setFechaInscripcion(DateOperations.getFecha(fechaInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY));
            rcd.setNombresFuncionarioAutoriza(funcionarioAutoriza);

            //Datos Oficina reportante
            Oficina oficina = (Oficina) sesion.getAttribute("oficina");
            rcd.setCodOficinaRCD(oficina != null ? oficina : new Oficina(codigoEntidad));

            //Datos Fallecido
            rcd.setNombre1Fallecido(nombre1Fallecido != null ? nombre1Fallecido.toUpperCase().trim() : nombre1Fallecido);
            rcd.setNombre2Fallecido(nombre2Fallecido != null ? nombre2Fallecido.toUpperCase().trim() : nombre2Fallecido);
            rcd.setApellido1Fallecido(apellido1Fallecido != null ? apellido1Fallecido.toUpperCase().trim() : apellido1Fallecido);
            rcd.setApellido2Fallecido(apellido2Fallecido != null ? apellido2Fallecido.toUpperCase().trim() : apellido2Fallecido);
            rcd.setParticulaFallecido(particulaFallecido != null ? particulaFallecido.toUpperCase().trim() : particulaFallecido);
            rcd.setSexo(new Sexo(sexoFallecido.isEmpty() ? null : sexoFallecido));
            rcd.setNumDocIdentidadFallecido(numDocFallecido);
            rcd.setClaseDocIdentidadFallecido(claseDocIFallecido != null && !claseDocIFallecido.isEmpty() ? new ClaseDoc(claseDocIFallecido) : null);

            //Defuncion
            //Lugar Defunción
            rcd.setPaisDefuncion(new Pais(Integer.parseInt(paisDefuncion)));
            rcd.setDeptoDefuncion(new Depto(Short.parseShort(departamentoDefuncion)));

            rcd.setMpioDefuncion(new Mpio(Integer.parseInt(municipioDefuncion)));
            rcd.setCorregDefuncion(corregimientoDefuncion == null ? null : new Correg(Integer.parseInt(corregimientoDefuncion)));

            rcd.setFechaDefuncion(DateOperations.getFecha(fechaDefuncion, DateOperations.DATE_FORMAT_DD_MM_YYYY));

            /**
             * *************************************************************************************************************************************
             */
            /**
             * verificar el manejo del tiempo.
             */
            rcd.setHoraDefuncion(DateOperations.getFecha("0000-00-00 " + horaDefuncion + ":00", DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS));
            /**
             * *************************************************************************************************************************************
             */

            //Denunciante
            rcd.setTipoDeclarante(tipoDenunciante != null && !tipoDenunciante.isEmpty() ? tipoDenunciante.charAt(0) : null);

            //Juridico
            rcd.setTipoDeclaranteJuridico(new TipoDeclaranteJuridico(tipoDenuncianteJuridico));

            //Natural
            rcd.setClaseDocIdentidadDenunciante(claseDocDenunciante != null && !claseDocDenunciante.isEmpty() ? new ClaseDoc(claseDocDenunciante) : null);
            rcd.setNumDocIdentidadDenunciante(numDocDenunciante);
            rcd.setApellido1Denunciante(apellido1Denunciante != null ? apellido1Denunciante.toUpperCase().trim() : apellido1Denunciante);
            rcd.setApellido2Denunciante(apellido2Denunciante != null ? apellido2Denunciante.toUpperCase().trim() : apellido2Denunciante);
            rcd.setNombre1Denunciante(nombre1Denunciante != null ? nombre1Denunciante.toUpperCase().trim() : nombre1Denunciante);
            rcd.setNombre2Denunciante(nombre2Denunciante != null ? nombre2Denunciante.toUpperCase().trim() : nombre2Denunciante);
            rcd.setParticulaDenunciante(particulaDenunciante != null ? particulaDenunciante.toUpperCase().trim() : particulaDenunciante);

            //Testigo 1
            rcd.setClaseDocIdentidadTestigo1(claseDocTestigo1 != null && !claseDocTestigo1.isEmpty() ? new ClaseDoc(claseDocTestigo1) : null);
            rcd.setNumDocIdentidadTestigo1(numDocTestigo1);
            rcd.setApellido1Testigo1(apellido1Testigo1 != null ? apellido1Testigo1.toUpperCase().trim() : apellido1Testigo1);
            rcd.setApellido2Testigo1(apellido2Testigo1 != null ? apellido2Testigo1.toUpperCase().trim() : apellido2Testigo1);
            rcd.setNombre1Testigo1(nombre1Testigo1 != null ? nombre1Testigo1.toUpperCase().trim() : nombre1Testigo1);
            rcd.setNombre2Testigo1(nombre2Testigo1 != null ? nombre2Testigo1.toUpperCase().trim() : nombre2Testigo1);
            rcd.setParticulaTestigo1(particulaTestigo1 != null ? particulaTestigo1.toUpperCase().trim() : particulaTestigo1);

            //Tesgigo 2
            rcd.setClaseDocIdentidadTestigo2(claseDocTestigo2 != null && !claseDocTestigo2.isEmpty() ? new ClaseDoc(claseDocTestigo2) : null);
            rcd.setNumDocIdentidadTestigo2(numDocTestigo2);
            rcd.setApellido1Testigo2(apellido1Testigo2 != null ? apellido1Testigo2.toUpperCase().trim() : apellido1Testigo2);
            rcd.setApellido2Testigo2(apellido2Testigo2 != null ? apellido2Testigo2.toUpperCase().trim() : apellido2Testigo2);
            rcd.setNombre1Testigo2(nombre1Testigo2 != null ? nombre1Testigo2.toUpperCase().trim() : nombre1Testigo2);
            rcd.setNombre2Testigo2(nombre2Testigo2 != null ? nombre2Testigo2.toUpperCase().trim() : nombre2Testigo2);
            rcd.setParticulaTestigo2(particulaTestigo2 != null ? particulaTestigo2.toUpperCase().trim() : particulaTestigo2);

            //Registrada
            rcd.setDocAntecedente(new TipoDocAntecedente(documentoPresentado));
            rcd.setNombresFuncionario(nombreFuncionario);
            rcd.setCargoFuncionario(cargoFuncionario);

            //certificado medico
            rcd.setNumCertificadoDefuncion(numCertificadoDefuncion);

            //sentencia judicial
            rcd.setJuzgado(juzgado);
            rcd.setFechaSentencia(fechaSentencia == null ? null
                    : DateOperations.getFecha(fechaSentencia, DateOperations.DATE_FORMAT_DD_MM_YYYY));

            //
            rcd.setNombresInspector(nombreInspector);
            rcd.setCargoInspector(cargoInspector);

            // Oficina que Autporiza
            if (oficinaAutoriza != null && !oficinaAutoriza.equals("")) {
                Oficina OfAturiza = null;
                JpaGenericController<Oficina> daoOficinaAu = new JpaGenericController<Oficina>(Oficina.class);
                OfAturiza = daoOficinaAu.find("Oficina.findByCodOficina", new String[]{"codOficina"}, oficinaAutoriza);
                rcd.setCodOficinaAutorizaRCD(OfAturiza);
            } else {
                rcd.setCodOficinaAutorizaRCD(null);
            }

            // Notas
            notas = new StringBuilder();
            notasIRG = new StringBuilder();
            int num = numNotas != null && numNotas.matches("\\d+") ? Integer.parseInt(numNotas) : 0;
            String sep = Character.toString((char) 124);
            String fechaNota = DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYYMMDD);

            if (!request.getParameter("descAntecedente").isEmpty()) {
                notas.append(!notas.toString().isEmpty() ? sep : "");
                notasIRG.append(!notasIRG.toString().isEmpty() ? sep : "");
                notas.append(fechaNota).append("=").append(PropertyGetter.getConfigProperty("OTRO_COMENTARIO"));
                notasIRG.append(fechaNota).append("=").append(PropertyGetter.getConfigProperty("OTRO_COMENTARIO"));
                notas.append("=").append(documentoPresentado).append(" - ").append(request.getParameter("descAntecedente"));
                notas.append("=").append(PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA"));
                notasIRG.append("=").append(PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA"));
            }

            if (!request.getParameter("descDeclarante").isEmpty()) {
                notas.append(!notas.toString().isEmpty() ? sep : "");
                notasIRG.append(!notasIRG.toString().isEmpty() ? sep : "");
                notas.append(fechaNota).append("=").append(PropertyGetter.getConfigProperty("OTRO_COMENTARIO"));
                notasIRG.append(fechaNota).append("=").append(PropertyGetter.getConfigProperty("OTRO_COMENTARIO"));
                notas.append("=").append(tipoDenuncianteJuridico).append(" - ").append(request.getParameter("descDeclarante"));
                notas.append("=").append(PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA"));
                notasIRG.append("=").append(PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA"));
            }

            if (numNotas != null && numNotas.matches("\\d+")) {
                for (int i = 0; i < num; i++) {
                    if (request.getParameter("nota" + i) != null && !request.getParameter("nota" + i).isEmpty()) {
                        notas.append(!notas.toString().isEmpty() ? sep : "");
                        notasIRG.append(!notasIRG.toString().isEmpty() ? sep : "");

                        notas.append(fechaNota).append("=").append(request.getParameter("nota" + i));
                        notasIRG.append(fechaNota).append("=").append(request.getParameter("nota" + i));
                        notas.append("=").append(request.getParameter("notaDescripcion" + i));
                        notas.append("=").append(PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA"));
                        notasIRG.append("=").append(PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA"));
                    }
                }
            }

            rcd.setNotas(notas != null ? notas.toString() : "");
            rcd.setNotasIRG(notasIRG != null ? notasIRG.toString() : "");

            String ipAddress = request.getHeader("X-FORWARDED-FOR");
            if (ipAddress == null) {
                ipAddress = request.getRemoteAddr();
            }

            rcd.setIpUsuario(ipAddress);
            rcd.setUsuario(sesion.getAttribute("login").toString());

            //Se obtiene el tipo de evento rcx.
            JpaGenericController<FormularioValidaciones> daoFormulario
                    = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class, JpaGenericController.SRCW);
            FormularioValidaciones frm
                    = daoFormulario.find("FormularioValidaciones.findByFormularioDatos",
                            new String[]{"idItem", "dato", "campo"},
                            Integer.parseInt(item),
                            "VL-2", "grabar");

            rcd.setEstadoProceso(new Estados(frm.getContenido()));
            rcd.setTipoEventoRCx(frm.getIdFormularioEvento().getTipoEventoRCx());
            String var = sesion.getAttribute("docAntecedente").toString();
            if (var.equals("CM")) {
                ResourceBundle mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
                DateOperations dateOperation = new DateOperations();
                boolean dato = dateOperation.validarRangoDiasHabiles(fechaInscripcion, fechaDefuncion);
                if (!dato) {
                    Oficina o = (Oficina) request.getSession(true).getAttribute("oficina");
                    String usuario = (String) request.getSession(true).getAttribute("login");
                    RegistroCivilDefuncion expedirRcd = new RegistroCivilDefuncion(currentLocale, o, usuario);
                    
                    LOG.log(Level.INFO, "ExpedirRCD - {0} - ServletRCD - Grabaci\u00f3n - 1 - A grabar.", login);
                    Rcd r = expedirRcd.grabarRCD(rcd, Integer.parseInt(item), sesion);
                    LOG.log(Level.INFO, "ExpedirRCD - {0} - ServletRCD - Grabaci\u00f3n - 1 - Finaliza llamado a grabaci\u00f3n.", login);
                    
                    if (r != null) {
                        sesion.setAttribute("eRCD_IP_val", "B");
                        sesion.setAttribute("eRCDImprimirBorrador", true);
                        sesion.setAttribute("e_RCD_IB", r);
                        sesion.setAttribute("mensajeExpRCD", mensajes.getString("grabado.ok"));
                    } else {
                        error = true;
                        mensaje = expedirRcd.getMsgResultado();
                    }
                } else {
                    sesion.setAttribute("mensajeExpRCD", mensajes.getString("exprcd.val.error.certificadomedico.fechamayor"));
                }
            } else if (!error) {
                Oficina o = (Oficina) request.getSession(true).getAttribute("oficina");
                String usuario = (String) request.getSession(true).getAttribute("login");

                RegistroCivilDefuncion expedirRcd = new RegistroCivilDefuncion(currentLocale, o, usuario);
                
                LOG.log(Level.INFO, "ExpedirRCD - {0} - ServletRCD - Grabaci\u00f3n - 2 - Llamado a grabaci\u00f3n.", login);
                Rcd r = expedirRcd.grabarRCD(rcd, Integer.parseInt(item), sesion);
                LOG.log(Level.INFO, "ExpedirRCD - {0} - ServletRCD - Grabaci\u00f3n - 2 - Finaliza llamado a grabaci\u00f3n.", login);
                
                generarLibVarios = iniciarLibroVarios(r, request, response);
                if (generarLibVarios) {
                    return;
                }

                if (r != null) {
                    ResourceBundle mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);

                    sesion.setAttribute("eRCD_IP_val", "B");
                    sesion.setAttribute("eRCDImprimirBorrador", true);
                    sesion.setAttribute("e_RCD_IB", r);
                    sesion.setAttribute("mensajeExpRCD", mensajes.getString("grabado.ok"));
                } else {
                    error = true;
                    mensaje = expedirRcd.getMsgResultado();
                }
            }
        } catch (Exception e) {
            error = true;
            ResourceBundle mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
            mensaje = mensajes.getString("grabado.error") + " " + e.getMessage();

            Logger.getLogger(ServletRCD.class.getName()).log(Level.SEVERE, "prepararDatos", e);
        } finally {
            LOG.log(Level.INFO, "ExpedirRCD - {0} - ServletRCD - Finaliza proceso de grabaci\u00f3n.", login);
            if (!generarLibVarios) {
                LOG.log(Level.INFO, "ExpedirRCD - {0} - B - ServletRCD - Inicia busqueda de informaci\u00f3n y redirecci\u00f3n.", login);
                VCRCGeneral control = new VCRCGeneral();
                sesion.setAttribute("bloques", control.getBloquesPresentarFormulario(item, "2").replace("\"", "'"));
                sesion.setAttribute("notas", control.getNotasFormulario(item).replace("\"", "'"));
                sesion.setAttribute("operacion", TipoOperacionRCD.imprimir_borrador.getOperacion());

                sesion.setAttribute("horaActual", DateOperations.getFechaActual(DateOperations.TIME_FORMAT_HH_MM));
                sesion.setAttribute("fechaDefuncion", fechaDefuncion);
                sesion.setAttribute("fechaSentencia", fechaSentencia);
                sesion.setAttribute("horaDefuncion", horaDefuncion);
                sesion.setAttribute("fechaactual", fechaInscripcion);
                sesion.setAttribute("nafsEditable", nafsEditable);
                sesion.setAttribute("expRcd", rcd);

                if (error) {
                    sesion.setAttribute("mensajeExpRCD", mensaje.replace("'", "\\'"));
                }
                
                redireccion = "expedirregistrocivildefuncion.jsp"
                        + "?modulo=%s"
                        + "&item=%s";

                link = String.format(redireccion,
                        URLEncoder.encode(modulo, charset),
                        URLEncoder.encode(item, charset));
                LOG.log(Level.INFO, "ExpedirRCD - {0} - B - ServletRCD - Finaliza busqueda de informaci\u00f3n y redirecci\u00f3n.", login);
                response.sendRedirect(response.encodeRedirectURL(link));
            }
        }
    }

    /**
     * Modificar el estado del registro a PD e iniciar el proceso de expedición
     * del libro de varios
     *
     * @param request
     * @param response
     *
     * Leonardo Herrera Rojas - 04-20-2016
     */
    private Boolean iniciarLibroVarios(Rcd registro, HttpServletRequest request, final HttpServletResponse response) {
        Boolean generarLibro = false;

        //verificar si el registro tiene libro de varios
        List<Notas> listadoNotas;
        listadoNotas = NotaParser.stringToNotas(registro.getNotas());

        //Quitar la nota de libro de varios
        for (Notas nota : listadoNotas) {
            if (nota.getCodNota() == Integer.parseInt(PropertyGetter.getConfigProperty("NOTA_LIBRO_VARIOS"))) {
                generarLibro = true;
                break;
            }
        }

        if (!generarLibro) {
            return false;
        }

        //actualizar variables de sesion
        HttpSession sesion = request.getSession(true);
        sesion.setAttribute("libroVariosTipoRegistro", PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"));
        sesion.setAttribute("libroVariosRegistro", registro.getIdRCD());

        //cambiar el estado del registro
        JpaGenericController<Rcd> jpaRcd = new JpaGenericController<Rcd>(Rcd.class);
        registro.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_PENDIENTE")));

        try {
            jpaRcd.edit(registro);

            String modulo = request.getParameter("modulo");
            String item = request.getParameter("item");

            String charset = "iso-8859-1";
            String redireccion = "libroVariosEmision.xhtml"
                    + "?modulo=%s"
                    + "&item=%s";

            String link = String.format(redireccion,
                    URLEncoder.encode(modulo, charset),
                    URLEncoder.encode(item, charset));

            response.sendRedirect(response.encodeRedirectURL(link));

            return true;

        } catch (Exception e) {
            sesion.removeAttribute("libroVariosTipoRegistro");
            sesion.removeAttribute("libroVariosRegistro");
            return false;
        }

    }

    /**
     * <p>
     * Genera el borrador de impresión del registro civil de defunción
     * expedido.</p>
     *
     * @param request peticion
     * @param response servlet response
     * @throws IOException if an I/O error occurs
     */
    private void imprimirBorrador(HttpServletRequest request, final HttpServletResponse response) throws IOException {
        Locale currentLocale;

        HttpSession sesion = request.getSession(true);
        String login = (String) request.getSession(true).getAttribute("login");
        LOG.log(Level.INFO, "ExpedirRCD - {0} - ServletRCD - ImpresionBorrador - Inicia redirecci\u00f3n.", login);
        
        if (sesion.getAttribute("language") != null && !sesion.getAttribute("language").toString().isEmpty()) {
            currentLocale = new Locale(request.getSession(true).getAttribute("language").toString());
        } else {
            currentLocale = new Locale("ES");
        }

        ResourceBundle mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
        MessageFormat formatter = new MessageFormat("", currentLocale);

        String modulo = request.getParameter("modulo");
        String item = request.getParameter("item");

        String mensaje = "";

        try {
            Rcd r = (Rcd) sesion.getAttribute("e_RCD_IB");

            //Se busca el registro al cual se imprimira para optener las notas.
            if (r == null) {
                Object[] argumentosMensaje = {mensajes.getString("impresion.error.impresion.sindatos")};
                formatter.applyPattern(mensajes.getString("impresion.error.impresion.rcx"));
                mensaje = formatter.format(argumentosMensaje);
            } else {
                sesion.setAttribute("impresionBorradorTipoRC", Rcd.class.getSimpleName().toUpperCase());
                sesion.setAttribute("impresionBorradorRC", r.getIdRCD());
                System.out.println("objeto a imprimir" + r);
            }
        } catch (Exception e) {
            sesion.setAttribute("eRCDImprimirBorrador", true);

            Object[] argumentosMensaje = {e.getMessage()};
            formatter.applyPattern(mensajes.getString("impresion.error.impresion"));
            mensaje = formatter.format(argumentosMensaje);

            Logger.getLogger(CtrlImpresionBorrador.class.getName()).log(Level.SEVERE, "Imprimir borrador RCD", e);
        } finally {
            sesion.removeAttribute("e_RCD_IB");

            if (mensaje != null && !mensaje.isEmpty()) {
                sesion.setAttribute("impresionBorradorMsg", mensaje);
            }

            String charset = "iso-8859-1";
            String redireccion = "impresionBorradorER.jsf"
                    + "?modulo=%s"
                    + "&item=%s";

            String link = String.format(redireccion,
                    URLEncoder.encode(modulo, charset),
                    URLEncoder.encode(item, charset));
            
            LOG.log(Level.INFO, "ExpedirRCD - {0} - ServletRCD - ImpresionBorrador - Llamando redirecci\u00f3n.", login);
            
            response.sendRedirect(response.encodeRedirectURL(link));
        }
    }

    /**
     * Metodo que permite preparar los datos que se enviaran al borrador
     *
     * @param request
     * @param response
     * @param sesion
     * @return
     * @throws ServletException
     *
     * Modificado: Se modifica el método, para mostrar en el borrador el campo
     * vacío en caso de que la hora sea igual a NULL. Autor: Leidy Rico Fecha:
     * 28/10/2016
     */
    private Rcd prepararDatosBorrador(HttpServletRequest request, HttpServletResponse response, HttpSession sesion, Locale currentLocale, Oficina oficina) throws ServletException {

        Rcd rcd = new Rcd();
        String mensaje = "";
        boolean error = false;
        sesion.removeAttribute("operacion");
        sesion.removeAttribute("e_RCD_IB");
        sesion.removeAttribute("eRCDImprimirBorrador");

        sesion.removeAttribute("bloques");
        sesion.removeAttribute("horaActual");
        sesion.removeAttribute("fechaDefuncion");
        sesion.removeAttribute("fechaSentencia");
        sesion.removeAttribute("horaDefuncion");
        sesion.removeAttribute("fechaactual");
        sesion.removeAttribute("nafsEditable");
        sesion.removeAttribute("denunciantes");
        sesion.removeAttribute("listaParticulas");
        sesion.removeAttribute("docAntecedentes");
        sesion.removeAttribute("listaNotas");
        sesion.removeAttribute("listaNotasDesc");
        sesion.removeAttribute("descAntecedenteSesion");
        sesion.removeAttribute("descDeclaranteSesion");
        sesion.removeAttribute("sexo");
        sesion.removeAttribute("datoFechaMayor");

        String descAntecedente = request.getParameter("descAntecedente");
        String descDeclarante = request.getParameter("descDeclarante");

        //  Locale currentLocale;
        if (sesion.getAttribute("language") != null && !sesion.getAttribute("language").toString().isEmpty()) {
            currentLocale = new Locale(sesion.getAttribute("language").toString());
        } else {
            currentLocale = new Locale("ES");
        }

        String nafsEditable = request.getParameter("nafsEditable");
        //Fecha y Hora de Defunción.
        String fechaDefuncion = request.getParameter("fechaDefuncion") != null
                && !request.getParameter("fechaDefuncion").isEmpty() ? request.getParameter("fechaDefuncion") : "";
        String horaDefuncion = request.getParameter("horaDefuncion");

        if (fechaDefuncion.equals(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY)) && horaDefuncion != null && !horaDefuncion.isEmpty()) {

            String horaActual = DateOperations.getFechaActual(DateOperations.TIME_FORMAT_HH_MM);

            if (horaDefuncion.compareTo(horaActual) > 0) {
                error = true;
                ResourceBundle mensajesDefuncion = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesDefuncion", currentLocale);
                MessageFormat formatter = new MessageFormat("");
                formatter.setLocale(currentLocale);
                formatter.applyPattern(mensajesDefuncion.getString("exprcd.val.error.horadefuncioninvalida"));
                Object[] argumentosMensaje = {horaActual};
                mensaje = formatter.format(argumentosMensaje);
            }
        }

        //Oficina que reporta
        String codigoEntidad = request.getParameter("codigoEntidad");
        //Inscrito

        String claseDocIFallecido = request.getParameter("claseDocIFallecido") != null ? request.getParameter("claseDocIFallecido") : request.getParameter("claseDocIFallecidoH");
        String numDocFallecido = request.getParameter("numDocFallecido");
        String apellido1Fallecido = request.getParameter("apellido1Fallecido");
        String particulaFallecido = request.getParameter("particulaFallecido") != null
                ? !request.getParameter("particulaFallecido").isEmpty() ? request.getParameter("particulaFallecido") : "0"
                : request.getParameter("particulaFallecidoH") != null
                && !request.getParameter("particulaFallecidoH").isEmpty() ? request.getParameter("particulaFallecidoH") : "0";
        String apellido2Fallecido = request.getParameter("apellido2Fallecido");
        String nombre1Fallecido = request.getParameter("nombre1Fallecido");
        String nombre2Fallecido = request.getParameter("nombre2Fallecido");
        String sexoFallecido = request.getParameter("sexo") != null
                ? !request.getParameter("sexo").isEmpty() ? request.getParameter("sexo") : ""
                : request.getParameter("sexoH") != null && !request.getParameter("sexoH").isEmpty() ? request.getParameter("sexoH") : "";
        //Lugar de defunción.
        String paisDefuncion = request.getParameter("paisDefuncion") != null
                ? !request.getParameter("paisDefuncion").isEmpty() ? request.getParameter("paisDefuncion") : "0"
                : request.getParameter("paisDefuncionH") != null && !request.getParameter("paisDefuncionH").isEmpty() ? request.getParameter("paisDefuncionH") : "0";
        String departamentoDefuncion = request.getParameter("departamentoDefuncion") != null
                ? !request.getParameter("departamentoDefuncion").isEmpty() ? request.getParameter("departamentoDefuncion") : "0"
                : request.getParameter("departamentoDefuncionH") != null && !request.getParameter("departamentoDefuncionH").isEmpty() ? request.getParameter("departamentoDefuncionH") : "0";

        String municipioDefuncion = request.getParameter("municipioDefuncion") != null
                ? !request.getParameter("municipioDefuncion").isEmpty() ? request.getParameter("municipioDefuncion") : "0"
                : request.getParameter("municipioDefuncionH") != null && !request.getParameter("municipioDefuncionH").isEmpty() ? request.getParameter("municipioDefuncionH") : "0";

        String corregimientoDefuncion = request.getParameter("corregimientoDefuncion") != null
                && !request.getParameter("corregimientoDefuncion").isEmpty() ? request.getParameter("corregimientoDefuncion") : "0";

        //Datos Oficina reportante
        rcd.setCodOficinaRCD(oficina != null ? oficina : new Oficina(codigoEntidad));

        String codDocAntecedente = (sesion.getAttribute("docAntecedente") != null) ? sesion.getAttribute("docAntecedente").toString() : "";
        sesion.setAttribute("docAntecedente", codDocAntecedente);

        //Denunciante
        String tipoDenunciante = request.getParameter("tipoDenunciante");

        String tipoDenuncianteJuridico
                = request.getParameter("tipoDenuncianteJuridico") != null && !request.getParameter("tipoDenuncianteJuridico").isEmpty()
                ? request.getParameter("tipoDenuncianteJuridico")
                : request.getParameter("tipoDenuncianteJuridicoH") != null && !request.getParameter("tipoDenuncianteJuridicoH").isEmpty()
                ? request.getParameter("tipoDenuncianteJuridicoH") : null;

        String claseDocDenunciante = request.getParameter("claseDocDenunciante") != null
                ? request.getParameter("claseDocDenunciante") : request.getParameter("claseDocDenuncianteH");
        String numDocDenunciante = request.getParameter("numDocDenunciante") != null ? request.getParameter("numDocDenunciante") : "";
        String apellido1Denunciante = request.getParameter("apellido1Denunciante");
        String particulaDenunciante = request.getParameter("particulaDenunciante") != null
                ? !request.getParameter("particulaDenunciante").isEmpty() ? request.getParameter("particulaDenunciante") : "0"
                : request.getParameter("particulaDenunciante") != null
                && !request.getParameter("particulaDenuncianteH").isEmpty() ? request.getParameter("particulaDenuncianteH") : "0";
        String apellido2Denunciante = request.getParameter("apellido2Denunciante");
        String nombre1Denunciante = request.getParameter("nombre1Denunciante");
        String nombre2Denunciante = request.getParameter("nombre2Denunciante");

        //Testigos
        String claseDocTestigo1 = request.getParameter("claseDocTestigo1") != null
                ? request.getParameter("claseDocTestigo1") : request.getParameter("claseDocTestigo1H");
        String numDocTestigo1 = request.getParameter("numDocTestigo1") != null ? request.getParameter("numDocTestigo1") : "";
        String apellido1Testigo1 = request.getParameter("apellido1Testigo1");
        String particulaTestigo1 = request.getParameter("particulaTestigo1") != null
                ? !request.getParameter("particulaTestigo1").isEmpty() ? request.getParameter("particulaTestigo1") : "0"
                : request.getParameter("particulaTestigo1") != null
                && !request.getParameter("particulaTestigo1H").isEmpty() ? request.getParameter("particulaTestigo1H") : "0";
        String apellido2Testigo1 = request.getParameter("apellido2Testigo1");
        String nombre1Testigo1 = request.getParameter("nombre1Testigo1");
        String nombre2Testigo1 = request.getParameter("nombre2Testigo1");

        String claseDocTestigo2 = request.getParameter("claseDocTestigo2") != null
                ? request.getParameter("claseDocTestigo2") : request.getParameter("claseDocTestigo2H");
        String numDocTestigo2 = request.getParameter("numDocTestigo2") != null ? request.getParameter("numDocTestigo2") : "";
        String apellido1Testigo2 = request.getParameter("apellido1Testigo2");
        String particulaTestigo2 = request.getParameter("particulaTestigo2") != null
                ? !request.getParameter("particulaTestigo2").isEmpty() ? request.getParameter("particulaTestigo2") : "0"
                : request.getParameter("particulaTestigo2") != null
                && !request.getParameter("particulaTestigo2H").isEmpty() ? request.getParameter("particulaTestigo2H") : "0";
        String apellido2Testigo2 = request.getParameter("apellido2Testigo2");
        String nombre1Testigo2 = request.getParameter("nombre1Testigo2");
        String nombre2Testigo2 = request.getParameter("nombre2Testigo2");

        //
        String nombreInspector = request.getParameter("nombreInspector");
        String cargoInspector = request.getParameter("cargoInspector");

        //
        String juzgado = request.getParameter("juzgado");
        String fechaSentencia = request.getParameter("fechaSentencia");

        //
        String numCertificadoDefuncion = request.getParameter("numCertificadoDefuncion");

        //
        String nombreFuncionario = request.getParameter("nombreFuncionario");
        String cargoFuncionario = request.getParameter("cargoFuncionario");

        String numNotas = request.getParameter("numNotas");
        StringBuilder notas = null;

        String fechaInscripcion = request.getParameter("fechaInscripcion") != null
                && !request.getParameter("fechaInscripcion").isEmpty() ? request.getParameter("fechaInscripcion") : "";
        String funcionarioAutoriza = request.getParameter("nombreFuncionarioAutoriza");

        String oficinaAutoriza = request.getParameter("oficinaAutorizaD");

        rcd.setFechaInscripcion(DateOperations.getFecha(fechaInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY));
        rcd.setNombresFuncionarioAutoriza(funcionarioAutoriza);

        //Datos Fallecido
        ClaseDoc claseDoc;
        JpaGenericController<ClaseDoc> claseDocDao = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
        if (!Utilidades.isEmptyOrNullable(claseDocIFallecido)) {
            claseDoc = new ClaseDoc();
            claseDoc = claseDocDao.find("ClaseDoc.findByClaseDoc", new String[]{"claseDoc"}, claseDocIFallecido);
            rcd.setClaseDocIdentidadFallecido(claseDoc);
        } else {
            rcd.setClaseDocIdentidadFallecido(null);
        }

        rcd.setNombre1Fallecido(nombre1Fallecido != null ? nombre1Fallecido.toUpperCase().trim() : nombre1Fallecido);
        rcd.setNombre2Fallecido(nombre2Fallecido != null ? nombre2Fallecido.toUpperCase().trim() : nombre2Fallecido);
        rcd.setApellido1Fallecido(apellido1Fallecido != null ? apellido1Fallecido.toUpperCase().trim() : apellido1Fallecido);
        rcd.setApellido2Fallecido(apellido2Fallecido != null ? apellido2Fallecido.toUpperCase().trim() : apellido2Fallecido);

        rcd.setParticulaFallecido(particulaFallecido != null ? particulaFallecido.toUpperCase().trim() : particulaFallecido);

        if (!Utilidades.isEmptyOrNullable(sexoFallecido)) {
            Sexo sexoBean;
            JpaGenericController<Sexo> sexoDao = new JpaGenericController<Sexo>(Sexo.class);
            sexoBean = sexoDao.find("Sexo.findByCodSexo", new String[]{"codSexo"}, sexoFallecido);
            rcd.setSexo(sexoBean);
        }

        rcd.setNumDocIdentidadFallecido(numDocFallecido);
        rcd.setClaseDocIdentidadFallecido(claseDocIFallecido != null && !claseDocIFallecido.isEmpty() ? new ClaseDoc(claseDocIFallecido) : null);

        //Defuncion
        //Lugar Defunción
        Pais pais;
        JpaGenericController<Pais> paisDao = new JpaGenericController<Pais>(Pais.class);

        if (paisDefuncion != null && paisDefuncion.matches("\\d+")) {
            pais = new Pais();
            pais = paisDao.find("Pais.findByCodPais", new String[]{"codPais"}, Integer.parseInt(paisDefuncion));
            rcd.setPaisDefuncion(pais);
        } else {
            rcd.setPaisDefuncion(null);
        }

        if (departamentoDefuncion != null && departamentoDefuncion.matches("\\d+")) {
            Depto depto;
            JpaGenericController<Depto> deptoDao = new JpaGenericController<Depto>(Depto.class);
            depto = deptoDao.find("Depto.findByCodDepto", new String[]{"codDepto"}, Short.parseShort(departamentoDefuncion));
            rcd.setDeptoDefuncion(depto);
        } else {
            rcd.setDeptoDefuncion(null);
        }

        if (municipioDefuncion != null && municipioDefuncion.matches("\\d+")) {
            Mpio mpio;
            JpaGenericController<Mpio> mpioDao = new JpaGenericController<Mpio>(Mpio.class);
            mpio = mpioDao.find("Mpio.findByCodMpio", new String[]{"codMpio"}, Integer.parseInt(municipioDefuncion));
            rcd.setMpioDefuncion(mpio);
        } else {
            rcd.setMpioDefuncion(null);
        }

        if (!Utilidades.isEmptyOrNullable(corregimientoDefuncion) || corregimientoDefuncion.matches("\\d+")) {
            Correg correg;
            JpaGenericController<Correg> corregDao = new JpaGenericController<Correg>(Correg.class);
            correg = corregDao.find("Correg.findByIdCorreg", new String[]{"idCorreg"}, Integer.parseInt(corregimientoDefuncion));
            rcd.setCorregDefuncion(correg);
        } else {
            rcd.setCorregDefuncion(null);
        }

        rcd.setFechaDefuncion(DateOperations.getFecha(fechaDefuncion, DateOperations.DATE_FORMAT_DD_MM_YYYY));

        /**
         * *************************************************************************************************************************************
         */
        /**
         * verificar el manejo del tiempo.
         */
        rcd.setHoraDefuncion(DateOperations.getFecha("0000-00-00 " + horaDefuncion + ":00", DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS));
        /**
         * *************************************************************************************************************************************
         */

        //Denunciante
        List<TipoDocAntecedente> docAntecedentes;
        JpaGenericController<TipoAntecedenteRCx> dao
                = new JpaGenericController<TipoAntecedenteRCx>(TipoAntecedenteRCx.class);

        String[] params = new String[]{"tipoRC", "tipoEventoRCx", "aplica"};

        List<TipoAntecedenteRCx> docs = dao.findQuery("TipoAntecedenteRCx.findByEvento", params,
                PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"),
                new TipoEventoRCx(PropertyGetter.getConfigProperty("TIPO_EVENTO_INSCRIPCION")),
                Boolean.TRUE);

        if (docs != null && !docs.isEmpty()) {
            docAntecedentes = new ArrayList<TipoDocAntecedente>();

            for (TipoAntecedenteRCx d : docs) {
                docAntecedentes.add(d.getTipoDocumentoAntecedente());

            }
        } else {
            docAntecedentes = null;
        }

        sesion.setAttribute("docAntecedentes", docAntecedentes);
        rcd.setTipoDeclarante(tipoDenunciante != null && !tipoDenunciante.isEmpty() ? tipoDenunciante.charAt(0) : null);

        //Juridico
        //rcd.setTipoDeclaranteJuridico(new TipoDeclaranteJuridico(tipoDenuncianteJuridico));
        if (!Utilidades.isEmptyOrNullable(tipoDenuncianteJuridico)) {
            TipoDeclaranteJuridico declaranteJuridico = new TipoDeclaranteJuridico();
            JpaGenericController<TipoDeclaranteJuridico> declaranteJuridicoDao = new JpaGenericController<TipoDeclaranteJuridico>(TipoDeclaranteJuridico.class);
            declaranteJuridico = declaranteJuridicoDao.find("TipoDeclaranteJuridico.findByCodTipoDeclaranteJuridico", new String[]{"codTipoDeclaranteJuridico"}, tipoDenuncianteJuridico);
            rcd.setTipoDeclaranteJuridico(declaranteJuridico);
        } else {
            rcd.setTipoDeclaranteJuridico(null);
        }

        if (!Utilidades.isEmptyOrNullable(claseDocDenunciante)) {
            claseDoc = new ClaseDoc();
            claseDoc = claseDocDao.find("ClaseDoc.findByClaseDoc", new String[]{"claseDoc"}, claseDocDenunciante);
            rcd.setClaseDocIdentidadDenunciante(claseDoc);
        } else {
            rcd.setClaseDocIdentidadDenunciante(null);
        }

        //Natural
        //  rcd.setClaseDocIdentidadDenunciante(claseDocDenunciante != null && !claseDocDenunciante.isEmpty() ? new ClaseDoc(claseDocDenunciante) : null);
        rcd.setNumDocIdentidadDenunciante(numDocDenunciante);
        rcd.setApellido1Denunciante(apellido1Denunciante != null ? apellido1Denunciante.toUpperCase().trim() : apellido1Denunciante);
        rcd.setApellido2Denunciante(apellido2Denunciante != null ? apellido2Denunciante.toUpperCase().trim() : apellido2Denunciante);
        rcd.setNombre1Denunciante(nombre1Denunciante != null ? nombre1Denunciante.toUpperCase().trim() : nombre1Denunciante);
        rcd.setNombre2Denunciante(nombre2Denunciante != null ? nombre2Denunciante.toUpperCase().trim() : nombre2Denunciante);
        rcd.setParticulaDenunciante(particulaDenunciante != null ? particulaDenunciante.toUpperCase().trim() : particulaDenunciante);

        //Testigo 1
        if (!Utilidades.isEmptyOrNullable(claseDocTestigo1)) {
            claseDoc = new ClaseDoc();
            claseDoc = claseDocDao.find("ClaseDoc.findByClaseDoc", new String[]{"claseDoc"}, claseDocTestigo1);
            rcd.setClaseDocIdentidadTestigo1(claseDoc);
        } else {
            rcd.setClaseDocIdentidadTestigo1(null);
        }
        // rcd.setClaseDocIdentidadTestigo1(claseDocTestigo1 != null && !claseDocTestigo1.isEmpty() ? new ClaseDoc(claseDocTestigo1) : null);
        rcd.setNumDocIdentidadTestigo1(numDocTestigo1);
        rcd.setApellido1Testigo1(apellido1Testigo1 != null ? apellido1Testigo1.toUpperCase().trim() : apellido1Testigo1);
        rcd.setApellido2Testigo1(apellido2Testigo1 != null ? apellido2Testigo1.toUpperCase().trim() : apellido2Testigo1);
        rcd.setNombre1Testigo1(nombre1Testigo1 != null ? nombre1Testigo1.toUpperCase().trim() : nombre1Testigo1);
        rcd.setNombre2Testigo1(nombre2Testigo1 != null ? nombre2Testigo1.toUpperCase().trim() : nombre2Testigo1);
        rcd.setParticulaTestigo1(particulaTestigo1 != null ? particulaTestigo1.toUpperCase().trim() : particulaTestigo1);

        //Tesgigo 2
        if (!Utilidades.isEmptyOrNullable(claseDocTestigo2)) {
            claseDoc = new ClaseDoc();
            claseDoc = claseDocDao.find("ClaseDoc.findByClaseDoc", new String[]{"claseDoc"}, claseDocTestigo2);
            rcd.setClaseDocIdentidadTestigo2(claseDoc);
        } else {
            rcd.setClaseDocIdentidadTestigo2(null);
        }
        //  rcd.setClaseDocIdentidadTestigo2(claseDocTestigo2 != null && !claseDocTestigo2.isEmpty() ? new ClaseDoc(claseDocTestigo2) : null);
        rcd.setNumDocIdentidadTestigo2(numDocTestigo2);
        rcd.setApellido1Testigo2(apellido1Testigo2 != null ? apellido1Testigo2.toUpperCase().trim() : apellido1Testigo2);
        rcd.setApellido2Testigo2(apellido2Testigo2 != null ? apellido2Testigo2.toUpperCase().trim() : apellido2Testigo2);
        rcd.setNombre1Testigo2(nombre1Testigo2 != null ? nombre1Testigo2.toUpperCase().trim() : nombre1Testigo2);
        rcd.setNombre2Testigo2(nombre2Testigo2 != null ? nombre2Testigo2.toUpperCase().trim() : nombre2Testigo2);
        rcd.setParticulaTestigo2(particulaTestigo2 != null ? particulaTestigo2.toUpperCase().trim() : particulaTestigo2);

        //Registrada
        if (codDocAntecedente != null) {
            TipoDocAntecedente tipoDocAntecedenteBean;
            JpaGenericController<TipoDocAntecedente> tipoDocAntecedenteDao = new JpaGenericController<TipoDocAntecedente>(TipoDocAntecedente.class);
            tipoDocAntecedenteBean = tipoDocAntecedenteDao.find("TipoDocAntecedente.findByCodTipoDocAntecedente", new String[]{"codTipoDocAntecedente"}, codDocAntecedente);
            rcd.setDocAntecedente(tipoDocAntecedenteBean);
        }

        rcd.setNombresFuncionario(nombreFuncionario);
        sesion.setAttribute("nombreFuncionario", nombreFuncionario);
        rcd.setCargoFuncionario(cargoFuncionario);
        sesion.setAttribute("cargoFuncionario", cargoFuncionario);
        //certificado medico
        rcd.setNumCertificadoDefuncion(numCertificadoDefuncion);
        sesion.setAttribute("numCertificadoDefuncion", numCertificadoDefuncion);
        //sentencia judicial
        rcd.setJuzgado(juzgado);
        sesion.setAttribute("juzgado", juzgado);
        rcd.setFechaSentencia(fechaSentencia == null ? null
                : DateOperations.getFecha(fechaSentencia, DateOperations.DATE_FORMAT_DD_MM_YYYY));

        sesion.setAttribute("fechaSentencia", fechaSentencia);
        //
        rcd.setNombresInspector(nombreInspector);
        sesion.setAttribute("nombreInspector", nombreInspector);
        rcd.setCargoInspector(cargoInspector);
        sesion.setAttribute("cargoInspector", cargoInspector);

        // Oficina que Autoriza
        if (oficinaAutoriza != null && !oficinaAutoriza.equals("")) {
            Oficina OfAturiza = null;
            JpaGenericController<Oficina> daoOficinaAu = new JpaGenericController<Oficina>(Oficina.class);
            OfAturiza = daoOficinaAu.find("Oficina.findByCodOficina", new String[]{"codOficina"}, oficinaAutoriza);
            rcd.setCodOficinaAutorizaRCD(OfAturiza);
        } else {
            rcd.setCodOficinaAutorizaRCD(null);
        }

        // Notas
        List<Notas> listadoNotas = new ArrayList<Notas>();
        StringBuilder listaNotasDesc = new StringBuilder();

        Notas n;
        if (numNotas != null && numNotas.matches("\\d+")) {
            int num = Integer.parseInt(numNotas);

            for (int i = 0; i < num; i++) {
                if (request.getParameter("nota" + i) != null && !request.getParameter("nota" + i).isEmpty()) {
                    n = new Notas();
                    String notas_i = request.getParameter("nota" + i);
                    String descr_i = request.getParameter("notaDescripcion" + i);
                    n.setCodNota(Integer.parseInt(notas_i));
                    n.setDescripcionUsuario(descr_i);
                    n.setTieneFirma(true);
                    listaNotasDesc.append(notas_i).append(":").append(n.getDescripcionUsuario()).append(";");
                    listadoNotas.add(n);
                }
            }
        }

        if (!descAntecedente.isEmpty()) {
            sesion.setAttribute("descAntecedenteSesion", descAntecedente);
            n = new Notas();
            n.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO")));
            n.setDescripcionUsuario(codDocAntecedente + " - " + descAntecedente);
            n.setTieneFirma(true);
            listadoNotas.add(n);
        }

        if (tipoDenunciante.equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO")) && !descDeclarante.equals("")) {
            sesion.setAttribute("descDeclaranteSesion", descDeclarante);
            n = new Notas();
            n.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO")));
            n.setDescripcionUsuario(tipoDenuncianteJuridico + " - " + descDeclarante);
            n.setTieneFirma(true);
            listadoNotas.add(n);
        }

        rcd.setNotas(NotaParser.notaToString(listadoNotas));
        rcd.setNotasIRG(NotaParser.notaToStringIRG(listadoNotas));

        String ipAddress = request.getHeader("X-FORWARDED-FOR");
        if (ipAddress == null) {
            ipAddress = request.getRemoteAddr();
        }

        rcd.setIpUsuario(ipAddress);
        rcd.setUsuario(sesion.getAttribute("login").toString());

        //Se obtiene el tipo de evento rcx.
        JpaGenericController<FormularioValidaciones> daoFormulario
                = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class, JpaGenericController.SRCW);
        final String item = request.getParameter("item");
        FormularioValidaciones frm
                = daoFormulario.find("FormularioValidaciones.findByFormularioDatos",
                        new String[]{"idItem", "dato", "campo"},
                        Integer.parseInt(item),
                        "VL-2", "grabar");

        rcd.setEstadoProceso(new Estados(frm.getContenido()));
        rcd.setTipoEventoRCx(frm.getIdFormularioEvento().getTipoEventoRCx());

        String var = sesion.getAttribute("docAntecedente").toString();
        if (var.equals("CM")) {
            DateOperations dateOperation = new DateOperations();
            boolean datoFechaMayor = dateOperation.validarRangoDiasHabiles(fechaInscripcion, fechaDefuncion);
            if (datoFechaMayor) {
                //sesion.setAttribute("mensajeExpRCD", mensajes.getString("exprcd.val.error.certificadomedico.fechamayor"));
                sesion.setAttribute("datoFechaMayor", 'S');
            } else {
                sesion.setAttribute("datoFechaMayor", 'N');
            }
        }
        sesion.setAttribute("sexo", rcd.getSexo().getCodSexo());
        sesion.setAttribute("operacion", TipoOperacionRCD.continuar.getOperacion());
        VCRCGeneral control = new VCRCGeneral();
        VCAni controlAni = new VCAni();

        sesion.setAttribute("bloques", control.getBloquesPresentarFormulario(item, "2").replace("\"", "'"));
        sesion.setAttribute("horaActual", DateOperations.getFechaActual(DateOperations.TIME_FORMAT_HH_MM));
        sesion.setAttribute("fechaDefuncion", fechaDefuncion);
        sesion.setAttribute("horaDefuncion", horaDefuncion);
        sesion.setAttribute("fechaactual", fechaInscripcion);
        sesion.setAttribute("nafsEditable", nafsEditable);
        sesion.setAttribute("denunciantes", control.getDeclarantesJuridicos(item));
        sesion.setAttribute("listaParticulas", controlAni.getParticulaFormulario(currentLocale));
        sesion.setAttribute("docAntecedente", codDocAntecedente);
        sesion.setAttribute("particulaDenunciante", particulaDenunciante);
        sesion.setAttribute("expRcd", rcd);
        String notasFormulario = control.getNotasFormulario(item);
        sesion.setAttribute("listaNotas", notasFormulario);
        sesion.setAttribute("listaNotasDesc", (listaNotasDesc.length() > 0) ? listaNotasDesc.toString() : "");
        sesion.setAttribute("descDeclaranteSesion", descDeclarante);
        sesion.setAttribute("descAntecedenteSesion", descAntecedente);

        return rcd;
    }

    /**
     * Metodo que permite generar el borrador en formato pdf
     *
     * @param request
     * @param response
     * @throws ServletException
     * @throws IOException
     */
    private void visualizarBorrador(HttpServletRequest request, final HttpServletResponse response) throws ServletException, IOException {
        String link = "";
        String redireccion = "expedirregistrocivildefuncion.jsp?modulo=%s&item=%s";
        String charset = "iso-8859-1";
        HttpSession sesion = request.getSession(true);
        Locale currentLocale;

        try {
            String login = (String) request.getSession(true).getAttribute("login");
            
            if (sesion.getAttribute("language") != null && !sesion.getAttribute("language").toString().isEmpty()) {
                currentLocale = new Locale(sesion.getAttribute("language").toString());
            } else {
                currentLocale = new Locale("ES");
            }

            String modulo = request.getParameter("modulo");
            String item = request.getParameter("item");

            Oficina oficina = (Oficina) sesion.getAttribute("oficina");
            Rcd rcd = prepararDatosBorrador(request, response, sesion, currentLocale, oficina);
            sesion.setAttribute("expRcd", rcd);

            // ruta de jasper
            ServletContext servletContext = getServletContext();
            String contextPath = servletContext.getRealPath("/rpt");
            String outPathPdf = contextPath.concat("/preview" + File.separator);
            
            LOG.log(Level.INFO, "ExpedirRCD - {0} - ServletRCD - Vista Previa - Inicia", login);
            
//Creando ruta para los pdf de previsualizacion
            File folder = new File(outPathPdf);
            if (folder.exists() == false) {
                folder.mkdir();
            }

            String reportName = "BorradorRCD_Preview.jasper";
            String outFileName = "BorradorRCD_Preview".concat(String.valueOf(ThreadLocalRandom.current().nextInt(1, 10000)));

            // crear mapa de parametros 
            Map<String, Object> parametersReport;
            parametersReport = agregarParametros(rcd, currentLocale, sesion);
            
            LOG.log(Level.INFO, "ExpedirRCD - {0} - ServletRCD - Vista Previa - Parametros cargados se procede a generar pdf", login);
            
            // Llamado al  metodo para visualizar en la pagina el PDF.
            if (GenericPrinterManger.generatePDF(parametersReport, contextPath, outPathPdf, reportName, outFileName, Boolean.FALSE)) {
                sesion.setAttribute("nameFileExport", "rpt/preview/" + outFileName + ".pdf");
                sesion.setAttribute("mostrarBorrador", true);

                link = String.format(redireccion,
                        URLEncoder.encode(modulo, charset),
                        URLEncoder.encode(item, charset));
                
                LOG.log(Level.INFO, "ExpedirRCD - {0} - ServletRCD - Vista Previa - Finaliza y va a redireccionar", login);
                
                response.sendRedirect(response.encodeRedirectURL(link));
            } else {
                LOG.log(Level.INFO, "ExpedirRCD - {0} - ServletRCD - Vista Previa - Finaliza sin redirecci\u00f3n", login);
            }
            
        } catch (UnsupportedEncodingException e) {
            Logger.getLogger(ServletRCD.class.getName()).log(Level.SEVERE, "", e);
            sesion.removeAttribute("e_RCD_IB");
            sesion.removeAttribute("operacion");
        }
    }

    /**
     * Metodo que permite recibir un objeto de tipo Rcd, permitiendo mapear los
     * parametros en un map.
     *
     * @param rcd
     * @return
     */
    private Map<String, Object> agregarParametros(Rcd rcd, Locale currentLocale, HttpSession sesion) {
        Map<String, Object> parametros = new HashMap<>();

        if (rcd.getNotas() != null && !rcd.getNotas().isEmpty()) {
            List<Notas> notas = NotaParser.stringToNotas(rcd.getNotas());
            Map<String, String> aReemplazar = new HashMap<>();
            ResourceBundle mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);

            if (notas != null) {

                Iterator<Notas> recorrer = notas.iterator();

                boolean notaRemovida = false;
                boolean notaRemovida2 = false;
                boolean notaRemovida3 = false;

                while (recorrer.hasNext()) {
                    Notas n = recorrer.next();
                    if (PropertyGetter.getConfigProperty("EXCLUIR_NOTAS_CERTIFICADOS").contains("," + n.getCodNota() + ",")) {
                        recorrer.remove();
                        notaRemovida = true;
                    }
                }

                recorrer = notas.iterator();
                while (recorrer.hasNext()) {
                    Notas n = recorrer.next();
                    if (notaRemovida && (PropertyGetter.getConfigProperty("EXCLUIR_NOTA_ADICIONAL").equals("" + n.getCodNota()))) {
                        recorrer.remove();
                        notaRemovida2 = true;
                    }
                }

                if (notaRemovida2 == false) {

                    recorrer = notas.iterator();
                    while (recorrer.hasNext()) {
                        Notas n = recorrer.next();
                        if (PropertyGetter.getConfigProperty("EXCLUIR_NOTA_ADICIONAL").equals("" + n.getCodNota())) {
                            notaRemovida3 = true;
                        }
                    }

                    recorrer = notas.iterator();
                    while (recorrer.hasNext()) {
                        Notas n = recorrer.next();
                        if (notaRemovida3 && (PropertyGetter.getConfigProperty("EXCLUIR_NOTAS_CERTIFICADOS_2").contains("," + n.getCodNota() + ","))) {
                            recorrer.remove();
                        }
                    }

                }
            }

            String cadenaNotas = NotaParser.obtenerNotasString(notas);
            aReemplazar.put(mensajes.getString("rercd.label.otrocom"), "OTRO");
            aReemplazar.put(mensajes.getString("rercd.label.otrmotre"), "OTRO MR");
            String notasString = NotaParser.reemplazarDescripcionNotas(cadenaNotas, aReemplazar);
            parametros.put("NOTAS_STRING", notasString);
            System.out.println("NOTAS: " + notasString);
            System.out.println("Notas length: " + notasString.length());
            sesion.setAttribute("sizeNota", notasString.length());
        } else {
            parametros.put("NOTAS_STRING", "");
        }

        parametros.put("notas", rcd.getNotas());
        parametros.put("cantNotas", Utilidades.isEmptyOrNullable(rcd.getNotas()) ? new Long(0) : Long.valueOf(NotaParser.stringToNotas(rcd.getNotas()).size()));

        parametros.put("codOficina", rcd.getCodOficinaRCD() != null ? rcd.getCodOficinaRCD().getCodOficina() : "");
        parametros.put("codOficinaP1", rcd.getCodOficinaRCD().getCodOficina() != null ? rcd.getCodOficinaRCD().getCodOficina().substring(0, 1) : "");
        parametros.put("codOficinaP2", rcd.getCodOficinaRCD().getCodOficina() != null ? rcd.getCodOficinaRCD().getCodOficina().substring(1, 2) : "");
        parametros.put("codOficinaP3", rcd.getCodOficinaRCD().getCodOficina() != null ? rcd.getCodOficinaRCD().getCodOficina().substring(2, 3) : "");
        parametros.put("NombreOficina", rcd.getCodOficinaRCD() != null ? rcd.getCodOficinaRCD().getDescripcion() : "");
        parametros.put("tipoOficina", rcd.getCodOficinaRCD().getTipoOficina() != null ? rcd.getCodOficinaRCD().getTipoOficina().getTipoOficina() : "");
        parametros.put("PaisOficina", rcd.getCodOficinaRCD().getPais() != null ? rcd.getCodOficinaRCD().getPais().getDescripcion() : "");
        parametros.put("codDptoOficina", rcd.getCodOficinaRCD().getDepto().getCodDepto() != null ? rcd.getCodOficinaRCD().getDepto().getCodDepto().intValue() : 1);
        parametros.put("DptoOficina", rcd.getCodOficinaRCD().getDepto() != null ? rcd.getCodOficinaRCD().getDepto().getDescripcion() : "");
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
        Mpio m = daoMpio.find("Mpio.findByLugar",
                new String[]{"pais", "depto", "mpio"},
                rcd.getCodOficinaRCD().getPais(),
                rcd.getCodOficinaRCD().getDepto(),
                rcd.getCodOficinaRCD().getMpio());
        String descmpio = m != null ? m.getDescripcion() : "";
        parametros.put("MpioOficina", descmpio);

        parametros.put("SERIAL", rcd.getSerial() != null ? rcd.getSerial() : "");

        parametros.put("fechaInscripcion", rcd.getFechaInscripcion() != null ? rcd.getFechaInscripcion() : new Date());
        parametros.put("annoInscripcion", DateOperations.getFechaFormateada(rcd.getFechaInscripcion(), "yyyy"));
        if (rcd.getFechaInscripcion() != null) {
            long mesInsc = Long.parseLong(DateOperations.getFechaFormateada(rcd.getFechaInscripcion(), "MM"));
            mesInsc = (mesInsc > 9) ? mesInsc : mesInsc % 10;
            parametros.put("mesInscripcion", mesInsc);
            int diaInsc = Integer.parseInt(DateOperations.getFechaFormateada(rcd.getFechaInscripcion(), "dd"));
            diaInsc = (diaInsc > 9) ? diaInsc : diaInsc % 10;
            parametros.put("diaInscripcion", String.valueOf(diaInsc));
        }

        parametros.put("claseDocIdentidadFallecido", rcd.getClaseDocIdentidadFallecido() != null ? rcd.getClaseDocIdentidadFallecido().getClaseDoc() : "");
        parametros.put("numDocIdentidadFallecido", rcd.getNumDocIdentidadFallecido() != null ? rcd.getNumDocIdentidadFallecido() : "");
        parametros.put("apellido1Fallecido", rcd.getApellido1Fallecido() != null ? rcd.getApellido1Fallecido() : "");

        Particula particula = new Particula();
        JpaGenericController<Particula> particulaDao = new JpaGenericController<>(Particula.class);
        particula = particulaDao.find("Particula.findByPARId", new String[]{"pARId"}, Integer.parseInt(rcd.getParticulaFallecido()));
        parametros.put("particulaFallecido", (particula.getPARId() > 0) ? particula.getPARDescr() : "");
        parametros.put("apellido2Fallecido", rcd.getApellido2Fallecido() != null ? rcd.getApellido2Fallecido() : "");
        
        
        JpaGenericController<Sexo> sexoDao = new JpaGenericController<>(Sexo.class);
        Sexo sexo = sexoDao.find(rcd.getSexo().getCodSexo());
        if (sexo != null) {
            rcd.setSexo(sexo);
        } else {
            rcd.getSexo().setDescripcion("");
        }
        sexoDao = null;
        sexo = null;
        parametros.put("sexo", rcd.getSexo() != null ? rcd.getSexo().getDescripcion() : "");
        parametros.put("nombre1Fallecido", rcd.getNombre1Fallecido() != null ? rcd.getNombre1Fallecido() : "");
        parametros.put("nombre2Fallecido", rcd.getNombre2Fallecido() != null ? rcd.getNombre2Fallecido() : "");

        parametros.put("fechaDefuncion", rcd.getFechaDefuncion());
        parametros.put("annoDefuncion", DateOperations.getFechaFormateada(rcd.getFechaDefuncion(), "yyyy"));

        if (rcd.getFechaDefuncion() != null) {
            long mesDefunc = Long.parseLong(DateOperations.getFechaFormateada(rcd.getFechaDefuncion(), "MM"));
            mesDefunc = (mesDefunc > 9) ? mesDefunc : mesDefunc % 10;
            parametros.put("mesDefuncion", mesDefunc);
            int diaDefunc = Integer.parseInt(DateOperations.getFechaFormateada(rcd.getFechaDefuncion(), "dd"));
            diaDefunc = (diaDefunc > 9) ? diaDefunc : diaDefunc % 10;
            parametros.put("diaDefuncion", String.valueOf(diaDefunc));
        }
        if (rcd.getHoraDefuncion() != null) {
            long minuto = new Long(rcd.getHoraDefuncion().getMinutes());
            long hora = new Long(rcd.getHoraDefuncion().getHours());
            parametros.put("horaDefuncion", hora);
            parametros.put("minutosDefuncion", minuto); //PASAR MINUTOS
        }

        parametros.put("paisDefuncion", rcd.getPaisDefuncion() != null ? rcd.getPaisDefuncion().getDescripcion() : "");
        parametros.put("codDptoDefuncion", rcd.getDeptoDefuncion() != null ? rcd.getDeptoDefuncion().getCodDepto().intValue() : 0);
        parametros.put("deptoDefuncion", rcd.getDeptoDefuncion() != null ? rcd.getDeptoDefuncion().getDescripcion() : "");
        parametros.put("mpioDefuncion", rcd.getMpioDefuncion() != null ? rcd.getMpioDefuncion().getDescripcion() : "");
        parametros.put("codCorreg", rcd.getCorregDefuncion() != null ? rcd.getCorregDefuncion().getCodCorreg() : 0);
        parametros.put("corregDefuncion", rcd.getCorregDefuncion() != null ? rcd.getCorregDefuncion().getDescripcion() : "");
        parametros.put("docAntecedente", rcd.getDocAntecedente().getCodTipoDocAntecedente() != null ? rcd.getDocAntecedente().getCodTipoDocAntecedente() : "");
        parametros.put("nombresInspector", rcd.getNombresInspector() != null ? rcd.getNombresInspector() : "");
        parametros.put("numCertificadoDefuncion", rcd.getNumCertificadoDefuncion() != null ? rcd.getNumCertificadoDefuncion() : "");
        parametros.put("juzgado", rcd.getJuzgado() != null ? rcd.getJuzgado() : "");
        parametros.put("fechaSentencia", rcd.getFechaSentencia() != null ? rcd.getFechaSentencia() : new Date());
        parametros.put("annoSentencia", rcd.getFechaSentencia() != null ? DateOperations.getFechaFormateada(rcd.getFechaSentencia(), "yyyy") : "");
        if (rcd.getFechaSentencia() != null) {
            long mesSent = Long.parseLong(DateOperations.getFechaFormateada(rcd.getFechaSentencia(), "MM"));
            mesSent = (mesSent > 9) ? mesSent : mesSent % 10;
            parametros.put("mesSentencia", mesSent);
            int diaSent = Integer.parseInt(DateOperations.getFechaFormateada(rcd.getFechaSentencia(), "dd"));
            diaSent = (diaSent > 9) ? diaSent : diaSent % 10;
            parametros.put("diaSentencia", String.valueOf(diaSent));
        }
        parametros.put("nombresFuncionario", rcd.getNombresFuncionario() != null ? rcd.getNombresFuncionario() : "");
        parametros.put("cargoFuncionario", rcd.getCargoFuncionario() != null ? rcd.getCargoFuncionario() : "");
        parametros.put("cargoInspector", rcd.getCargoInspector() != null ? rcd.getCargoInspector() : "");
        parametros.put("tipoDeclarante", rcd.getTipoDeclarante() != null ? rcd.getTipoDeclarante() : "");
        parametros.put("tipoDeclaranteJuridico", rcd.getTipoDeclaranteJuridico() != null ? rcd.getTipoDeclaranteJuridico().getDescripcion() : null);
        parametros.put("claseDocIdentidadDenunciante", rcd.getClaseDocIdentidadDenunciante() != null ? rcd.getClaseDocIdentidadDenunciante().getClaseDoc() : "");
        parametros.put("numDocIdentidadDenunciante", rcd.getNumDocIdentidadDenunciante() != null ? rcd.getNumDocIdentidadDenunciante() : "");
        parametros.put("apellido1Denunciante", rcd.getApellido1Denunciante() != null ? rcd.getApellido1Denunciante() : "");

        if (rcd.getParticulaDenunciante() != null) {
            particulaDao = new JpaGenericController<>(Particula.class);
            particula = particulaDao.find("Particula.findByPARId", new String[]{"pARId"}, Integer.parseInt(rcd.getParticulaDenunciante()));
            parametros.put("particulaDenunciante", (particula.getPARId() > 0) ? particula.getPARDescr() : "");
        } else {
            parametros.put("particulaDenunciante", "");
        }
        parametros.put("apellido2Denunciante", rcd.getApellido2Denunciante() != null ? rcd.getApellido2Denunciante() : "");
        parametros.put("nombre1Denunciante", rcd.getNombre1Denunciante() != null ? rcd.getNombre1Denunciante() : "");
        parametros.put("nombre2Denunciante", rcd.getNombre2Denunciante() != null ? rcd.getNombre2Denunciante() : "");
        parametros.put("numDocIdentidadTestigo1", rcd.getNumDocIdentidadTestigo1() != null ? rcd.getNumDocIdentidadTestigo1() : "");
        parametros.put("claseDocIdentidadTestigo1", rcd.getClaseDocIdentidadTestigo1() != null ? rcd.getClaseDocIdentidadTestigo1().getClaseDoc() : "");
        parametros.put("apellido1Testigo1", rcd.getApellido1Testigo1() != null ? rcd.getApellido1Testigo1() : "");
        parametros.put("particulaTestigo1", rcd.getParticulaTestigo1() != null ? rcd.getParticulaTestigo1() : "");

        if (rcd.getParticulaTestigo1() != null) {
            particulaDao = new JpaGenericController<>(Particula.class);
            particula = particulaDao.find("Particula.findByPARId", new String[]{"pARId"}, Integer.parseInt(rcd.getParticulaTestigo1()));
            parametros.put("particulaTestigo1", (particula.getPARId() > 0) ? particula.getPARDescr() : "");
        } else {
            parametros.put("particulaTestigo1", "");
        }

        parametros.put("apellido2Testigo1", rcd.getApellido2Testigo1() != null ? rcd.getApellido2Testigo1() : "");
        parametros.put("nombre1Testigo1", rcd.getNombre1Testigo1() != null ? rcd.getNombre1Testigo1() : "");
        parametros.put("nombre2Testigo1", rcd.getNombre2Testigo1() != null ? rcd.getNombre2Testigo1() : "");
        parametros.put("numDocIdentidadTestigo2", rcd.getNumDocIdentidadTestigo2() != null ? rcd.getNumDocIdentidadTestigo2() : "");
        parametros.put("claseDocIdentidadTestigo2", rcd.getClaseDocIdentidadTestigo2() != null ? rcd.getClaseDocIdentidadTestigo2().getClaseDoc() : "");
        parametros.put("apellido1Testigo2", rcd.getApellido1Testigo2() != null ? rcd.getApellido1Testigo2() : "");

        if (rcd.getParticulaTestigo1() != null) {
            particulaDao = new JpaGenericController<>(Particula.class);
            particula = particulaDao.find("Particula.findByPARId", new String[]{"pARId"}, Integer.parseInt(rcd.getParticulaTestigo2()));
            parametros.put("particulaTestigo2", (particula.getPARId() > 0) ? particula.getPARDescr() : "");
        } else {
            parametros.put("particulaTestigo2", "");
        }
        parametros.put("apellido2Testigo2", rcd.getApellido2Testigo2() != null ? rcd.getApellido2Testigo2() : "");
        parametros.put("nombre1Testigo2", rcd.getNombre1Testigo2() != null ? rcd.getNombre1Testigo2() : "");
        parametros.put("nombre2Testigo2", rcd.getNombre2Testigo2() != null ? rcd.getNombre2Testigo2() : "");
        parametros.put("nombresFuncionarioAutoriza", rcd.getNombresFuncionarioAutoriza() != null ? rcd.getNombresFuncionarioAutoriza() : "");
        parametros.put("tipoEventoRCx", rcd.getTipoEventoRCx() != null ? rcd.getTipoEventoRCx().getDescripcion() : "");
        parametros.put("estadoProceso", rcd.getEstadoProceso() != null ? rcd.getEstadoProceso().getDescripcion() : "");
        parametros.put("fechaDefuncionINV", rcd.getFechaDefuncionINV() != null ? rcd.getFechaDefuncionINV() : "");
        parametros.put("fechaInscripcionINV", rcd.getFechaInscripcionINV() != null ? rcd.getFechaInscripcionINV() : "");
        parametros.put("fechaSentenciaINV", rcd.getFechaSentenciaINV() != null ? rcd.getFechaSentenciaINV() : "");

        return parametros;
    }
    
    /**
     * </p>
     * Hu-78:
     * Metodo que llena todos los parametros del servlet dentro de un ibjeto RCD 
     * y lo envia a  la capa de negocio para validar una posible doble inscripción.</p>
     * <p>
     * Autor: Cristhian Pinillos Torres - 17/11/2023</p>
     *
     * @param request
     * @param response
     * @param currentLocale
     * 
     * @throws ServletException, IOException
     */  
    protected void validarDobleInscripcion(HttpServletRequest request, final HttpServletResponse response, Locale currentLocale) throws ServletException, IOException {
       
        HttpSession sesion = request.getSession(true);

        boolean dobleInscripcion = false;
        
        String redireccion;
        String link = "";
        String charset = "iso-8859-1";
        
        try {
            String modulo = request.getParameter("modulo");
            String item = request.getParameter("item");

            Oficina o = (Oficina) request.getSession(true).getAttribute("oficina");
            String usuario = (String) request.getSession(true).getAttribute("login");

            String claseDocFallecido = request.getParameter("claseDocIFallecido");
            String numDocFallecido = request.getParameter("numDocFallecido") != null && !request.getParameter("numDocFallecido").isEmpty()
                    ? request.getParameter("numDocFallecido")
                    : request.getParameter("numDocFallecidoRC") != null && !request.getParameter("numDocFallecidoRC").isEmpty()
                    ? request.getParameter("numDocFallecidoRC") : null;

            String apellido1Fallecido = request.getParameter("apellido1Fallecido");
            String apellido2Fallecido = request.getParameter("apellido2Fallecido");
            String nombre1Fallecido = request.getParameter("nombre1Fallecido");
            String nombre2Fallecido = request.getParameter("nombre2Fallecido");
            String particulaFallecido = request.getParameter("particulaFallecido");
            String sexo = request.getParameter("sexo");
            String fechaDefuncion = request.getParameter("fechaDefuncion");

            String tipoDenunciante = request.getParameter("tipoDenunciante");
            String claseDocDenunciante = request.getParameter("claseDocDenunciante");

            String numDocDenunciante = request.getParameter("numDocDenunciante");

            String claseDocTestigo1 = request.getParameter("claseDocTestigo1");
            String numDocTestigo1 = request.getParameter("numDocTestigo1");

            String claseDocTestigo2 = request.getParameter("claseDocTestigo2");
            String numDocTestigo2 = request.getParameter("numDocTestigo2");
            String codDocAntecedente = request.getParameter("docAntecedente");

            //Datos Oficina reportante
            Oficina oficina = (Oficina) sesion.getAttribute("oficina");
            
            Rcd rcd = new Rcd();
            
            rcd.setCodOficinaRCD(oficina != null ? oficina : null);
            rcd.setNombresFuncionarioAutoriza(oficina != null ? oficina.getFuncionarioResponsable() : null);

            //inscrito
            rcd.setClaseDocIdentidadFallecido(claseDocFallecido != null && !claseDocFallecido.isEmpty()
                    ? new ClaseDoc(claseDocFallecido) : null);
            rcd.setNumDocIdentidadFallecido(numDocFallecido != null && !numDocFallecido.isEmpty() ? numDocFallecido.toUpperCase() : null);
            rcd.setNombre1Fallecido(nombre1Fallecido != null ? nombre1Fallecido.toUpperCase() : nombre1Fallecido);
            rcd.setNombre2Fallecido(nombre2Fallecido != null ? nombre2Fallecido.toUpperCase() : nombre2Fallecido);
            rcd.setApellido1Fallecido(apellido1Fallecido != null ? apellido1Fallecido.toUpperCase() : apellido1Fallecido);
            rcd.setApellido2Fallecido(apellido2Fallecido != null ? apellido2Fallecido.toUpperCase() : apellido2Fallecido);
            rcd.setParticulaFallecido(particulaFallecido);
            rcd.setSexo(sexo == null || sexo.isEmpty() ? null : new Sexo(sexo));
            rcd.setFechaDefuncion(fechaDefuncion != null && !fechaDefuncion.isEmpty() ? DateOperations.getFecha(fechaDefuncion, DateOperations.DATE_FORMAT_DD_MM_YYYY) : null);

            //denunciante
            rcd.setTipoDeclarante(tipoDenunciante == null || tipoDenunciante.isEmpty() ? null : tipoDenunciante.charAt(0));
            rcd.setClaseDocIdentidadDenunciante(claseDocDenunciante == null || claseDocDenunciante.isEmpty()
                    ? null : new ClaseDoc(claseDocDenunciante));
            rcd.setNumDocIdentidadDenunciante(numDocDenunciante != null && !numDocDenunciante.isEmpty() ? numDocDenunciante.toUpperCase() : null);

            //testigos
            rcd.setClaseDocIdentidadTestigo1(claseDocTestigo1 == null || claseDocTestigo1.isEmpty()
                    ? null : new ClaseDoc(claseDocTestigo1));
            rcd.setNumDocIdentidadTestigo1(numDocTestigo1 != null && !numDocTestigo1.isEmpty() ? numDocTestigo1.toUpperCase() : null);

            rcd.setClaseDocIdentidadTestigo2(claseDocTestigo2 == null || claseDocTestigo2.isEmpty()
                    ? null : new ClaseDoc(claseDocTestigo2));
            rcd.setNumDocIdentidadTestigo2(numDocTestigo2 != null && !numDocTestigo2.isEmpty() ? numDocTestigo2.toUpperCase() : null);
        
            RegistroCivilDefuncion registro = new RegistroCivilDefuncion(currentLocale, o, usuario);
            
            if (registro.validarDobleInscripcionNAFRcd(rcd, sesion)) {
                
                dobleInscripcion = true;
                sesion.setAttribute("dobleIscripcion", true);
                sesion.setAttribute("fechaactual", DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY));
                sesion.setAttribute("expRcd",rcd);
                sesion.setAttribute("operacion", TipoOperacionRCD.continuar.getOperacion());
                
                sesion.setAttribute("nafsEditable", numDocFallecido != null && !numDocFallecido.isEmpty());
                sesion.setAttribute("horaActual", DateOperations.getFechaActual(DateOperations.TIME_FORMAT_HH_MM));
                        
                if (o.getCodOficinaAutoriza() != null && !oficina.getCodOficinaAutoriza().equals("")) {
                    sesion.setAttribute("codOficinaAutorizaD", o.getCodOficinaAutoriza());
                    JpaGenericController<Oficina> dao = new JpaGenericController<Oficina>(Oficina.class);
                    Oficina ofAutoriza = dao.find("Oficina.findByCodOficina", new String[]{"codOficina"}, oficina.getCodOficinaAutoriza());
                    sesion.setAttribute("desOficinaAutrizaD", ofAutoriza.getDescripcion());
                }
                
                sesion.removeAttribute("mostrarBorrador");
                
                redireccion = "expedirregistrocivildefuncion.jsp"
                        + "?modulo=%s"
                        + "&item=%s";

                link = String.format(redireccion,
                        URLEncoder.encode(modulo, charset),
                        URLEncoder.encode(item, charset));
            } else {
                visualizarBorrador(request, response);
            }
        } finally {
            if (dobleInscripcion) {
                response.sendRedirect(response.encodeRedirectURL(link));
            }
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        validarPeticion(request, response);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        validarPeticion(request, response);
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
