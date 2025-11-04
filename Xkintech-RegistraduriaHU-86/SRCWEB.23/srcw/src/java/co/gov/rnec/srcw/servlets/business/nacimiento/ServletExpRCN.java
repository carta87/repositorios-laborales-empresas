/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.servlets.business.nacimiento;

import co.gov.rnec.srcw.business.impresion.GenericPrinterManger;
import co.gov.rnec.srcw.business.nacimiento.CtrlExpedirRCN;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.FormularioValidaciones;
import co.gov.rnec.srcw.model.GrupoSang;
import co.gov.rnec.srcw.model.GrupoSangPK;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoFiliacion;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.utilities.Utilidades;
import co.gov.rnec.srcw.view.logistica.VCAni;
import co.gov.rnec.srcw.view.logistica.VCClaseDoc;
import co.gov.rnec.srcw.view.logistica.VCRCGeneral;
import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.MessageFormat;
import java.util.ArrayList;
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
 * Usado para realizar el proceso de expedir un registro civil de nacimiento.
 * <br>
 * Fecha de Creación: 10/05/2013 Fecha Modificacion: 18/01/2016 Sergio Andres
 * Reyes Lopez
 * </p>
 *
 * <p>
 * Modificación:
 * <ul>
 * <li>Se añaden las constantes {@link #CEDULA_DE_CIUDADANIA CEDULA_DE_CIUDADANIA}
 * y {@link #TARJETA_DE_IDENTIDAD TARJETA_DE_IDENTIDAD}. Se reemplazan los 
 * PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA") por CEDULA_DE_CIUDADANIA y
 * los PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD") por TARJETA_DE_IDENTIDAD.</li>
 * </ul>
 * 2018-03-08<br>
 * José Polo.
 * </p>
 *
 *
 * @author Leonardo Reyes - IDSYSTEM
 */
public class ServletExpRCN extends HttpServlet {

    private static final String CEDULA_DE_CIUDADANIA = PropertyGetter.getConfigProperty("CEDULA_DE_CIUDADANIA");
    private static final String TARJETA_DE_IDENTIDAD = PropertyGetter.getConfigProperty("TARJETA_DE_IDENTIDAD");

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>Se obtiene el valor del parametro clickLibroVarios y se reenvia al
     * jsp.</li>
     * <li>Se agrega el atributo validarPrimerIngreso. Cuando se ingresa por
     * primera vez al formulario de registro se pone en true de lo contrario
     * se deja en false.</li>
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
    protected void verificarPeticionRCN(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=iso-8859-1");

        if (request.getSession(true).getAttribute("login") != null) {
            Locale currentLocale;

            if (request.getSession(true).getAttribute("language") != null && !request.getSession(true).getAttribute("language").toString().isEmpty()) {
                currentLocale = new Locale(request.getSession(true).getAttribute("language").toString());
            } else {
                currentLocale = new Locale("ES");
            }
            String operacion = request.getParameter("operacion");

            if (Utilidades.isEmptyOrNullable(operacion)) {
                HttpSession session = request.getSession(true);
                operacion = (String) session.getAttribute("operacion");

            }

            String clickLibroVarios = request.getParameter("clickLibroVarios");
            request.getSession().setAttribute("clickLibroVarios", clickLibroVarios);
            request.getSession().setAttribute("validarPrimerIngreso", "false");

            if (operacion != null && operacion.equals("G")) {
                prepararDatosRCN(request, response);
            } else if (operacion != null && operacion.equals("B")) {
                imprimirBorrador(request, response);
            } else if (operacion != null && operacion.equals("CN")) {
                previsualizarBorrador(request, response);
            } else {
                HttpSession sesion = request.getSession(true);
                sesion.removeAttribute("rcnPNME");
                sesion.removeAttribute("rcnPNPE");
                sesion.removeAttribute("generatedReport");
                sesion.removeAttribute("nameFileExport");
                sesion.removeAttribute("descDocAntecedenteSession");
                sesion.removeAttribute("descDeclaranteSession");
                sesion.removeAttribute("listaNotasDesc");

                String redireccion;
                String link = "";
                String charset = "iso-8859-1";

                String modulo = request.getParameter("modulo");
                String item = request.getParameter("item");

                String claseDocNacimiento = request.getParameter("claseDocNacimiento");
                String numDocNacimiento = request.getParameter("numDocNacimiento");
                String apellido1Nacimiento = request.getParameter("apellido1Nacimiento");
                String particulaNacimiento = request.getParameter("particulaNacimiento");
                String apellido2Nacimiento = request.getParameter("apellido2Nacimiento");
                String nombre1Nacimiento = request.getParameter("nombre1Nacimiento");
                String nombre2Nacimiento = request.getParameter("nombre2Nacimiento");
                String fechaNacimiento = request.getParameter("fechaNacimiento");
                String sexo = request.getParameter("sexo");

                String claseDocPadre = request.getParameter("claseDocPadre");
                String numDocPadre = request.getParameter("numDocPadre");
                String claseDocMadre = request.getParameter("claseDocMadre");
                String numDocMadre = request.getParameter("numDocMadre");

                String tipoDeclarante = request.getParameter("tipoDeclarante");
                String claseDocDeclarante = request.getParameter("claseDocDeclarante");
                String numDocDeclarante = request.getParameter("numDocDeclarante");

                String claseDocTestigo1 = "";
                String numDocTestigo1 = "";
                String claseDocTestigo2 = "";
                String numDocTestigo2 = "";

                if (request.getParameter("claseDocTestigo1") != null) {
                    claseDocTestigo1 = request.getParameter("claseDocTestigo1");
                }

                if (request.getParameter("numDocTestigo1") != null) {
                    numDocTestigo1 = request.getParameter("numDocTestigo1");
                }
                if (request.getParameter("claseDocTestigo2") != null) {
                    claseDocTestigo2 = request.getParameter("claseDocTestigo2");
                }
                if (request.getParameter("numDocTestigo2") != null) {
                    numDocTestigo2 = request.getParameter("numDocTestigo2");
                }

                Boolean reconfirmar = request.getParameter("reconfirmar") != null && !request.getParameter("reconfirmar").isEmpty()
                        ? Boolean.valueOf(request.getParameter("reconfirmar")) : null;

                Rcn rcn = new Rcn();

                try {
                    //Datos Oficina reportante
                    Oficina oficina = (Oficina) sesion.getAttribute("oficina");

                    if (reconfirmar == null || (reconfirmar != null && reconfirmar.booleanValue())) {
                        rcn.setCodOficina(oficina != null ? oficina : null);
                        rcn.setNombreFuncionarioAutoriza(oficina != null ? oficina.getFuncionarioResponsable() : null);

                        //Datos inscrito
                        rcn.setClaseDocIdentidadInscrito(claseDocNacimiento != null ? new ClaseDoc(claseDocNacimiento) : null);
                        rcn.setNumeroDocIdentidadInscrito(numDocNacimiento);
                        rcn.setPrimerApellidoInscrito(apellido1Nacimiento != null ? apellido1Nacimiento.trim().toUpperCase() : null);
                        rcn.setParticulaInscrito(particulaNacimiento);
                        rcn.setSegundoApellidoInscrito(apellido2Nacimiento != null ? apellido2Nacimiento.trim().toUpperCase() : null);
                        rcn.setPrimerNombreInscrito(nombre1Nacimiento != null ? nombre1Nacimiento.trim().toUpperCase() : null);
                        rcn.setSegundoNombreInscrito(nombre2Nacimiento != null ? nombre2Nacimiento.trim().toUpperCase() : null);
                        rcn.setFechaNacimientoInscrito(fechaNacimiento != null && !fechaNacimiento.isEmpty()
                                ? DateOperations.getFecha(fechaNacimiento, DateOperations.DATE_FORMAT_DD_MM_YYYY) : null);
                        rcn.setSexo(sexo != null && !sexo.isEmpty() ? new Sexo(sexo) : null);

                        //padre
                        rcn.setClaseDocIdentidadPadre(claseDocPadre != null ? new ClaseDoc(claseDocPadre) : null);
                        rcn.setNumeroDocIdentidadPadre(numDocPadre);

                        //madre
                        rcn.setClaseDocIdentidadMadre(claseDocMadre != null ? new ClaseDoc(claseDocMadre) : null);
                        rcn.setNumDocIdentidadMadre(numDocMadre);

                        //Declarante
                        rcn.setTipoDeclarante(tipoDeclarante != null && !tipoDeclarante.isEmpty() ? tipoDeclarante.charAt(0) : null);
                        rcn.setClaseDocIdentidadDeclarante(claseDocDeclarante != null ? new ClaseDoc(claseDocDeclarante) : null);
                        rcn.setNumDocIdentidadDeclarante(numDocDeclarante);

                        //testigo 1
                        rcn.setClaseDocIdentidadTestigo1(claseDocTestigo1 != null ? new ClaseDoc(claseDocTestigo1) : null);
                        rcn.setNumDocIdentidadTestigo1(numDocTestigo1);

                        //testigo 2
                        rcn.setClaseDocIdentidadTestigo2(claseDocTestigo2 != null ? new ClaseDoc(claseDocTestigo2) : null);
                        rcn.setNumDocIdentidadTestigo2(numDocTestigo2);

                        sesion.removeAttribute("expRcnValidado");
                    } else {
                        rcn = (Rcn) sesion.getAttribute("expRcnValidado");
                    }

                    Oficina o = (Oficina) sesion.getAttribute("oficina");
                    String usuario = (String) sesion.getAttribute("login");

                    //Control usado para realizar la validación.
                    CtrlExpedirRCN control = new CtrlExpedirRCN(currentLocale, o, usuario);
                    boolean valido = control.validarImplicadosRCN(rcn, Integer.parseInt(item), sesion, reconfirmar);
                    String mensaje = control.getMsgResultado();

                    if (!valido) {
                        redireccion = "validarexpedirrcn.jsp?modulo=%s&item=%s";

                        sesion.setAttribute("mensaje", mensaje);

                        link = String.format(redireccion,
                                URLEncoder.encode(modulo, charset),
                                URLEncoder.encode(item, charset));
                    } else {
                        if (mensaje != null && !mensaje.isEmpty()) {
                            sesion.setAttribute("mensaje", mensaje);
                        }

                        //JpaGenericController<Pais> dao = new JpaGenericController<Pais>(Pais.class);
                        //Pais pais = dao.find("Pais.findByTieneDpto", new String[]{"tieneDpto"}, Boolean.TRUE);
                        sesion.setAttribute("rcnPNME", true);
                        sesion.setAttribute("rcnPNPE", true);

                        if ((CEDULA_DE_CIUDADANIA.trim().equalsIgnoreCase(rcn.getClaseDocIdentidadMadre().getClaseDoc().trim())
                                || TARJETA_DE_IDENTIDAD.trim().equalsIgnoreCase(rcn.getClaseDocIdentidadMadre().getClaseDoc().trim()))
                                && rcn.getPrimeraNacionalidadMadre() != null) {
                            //rcn.setPrimeraNacionalidadMadre(pais);
                            sesion.removeAttribute("rcnPNME");
                        }

                        if ((CEDULA_DE_CIUDADANIA.trim().equalsIgnoreCase(rcn.getClaseDocIdentidadPadre().getClaseDoc().trim())
                                || TARJETA_DE_IDENTIDAD.trim().equalsIgnoreCase(rcn.getClaseDocIdentidadPadre().getClaseDoc().trim()))
                                && rcn.getPrimeraNacionalidadPadre() != null) {
                            //rcn.setPrimeraNacionalidadPadre(pais);
                            sesion.removeAttribute("rcnPNPE");
                        }

                        redireccion = "expedirrcn.jsp"
                                + "?modulo=%s"
                                + "&item=%s";

                        link = String.format(redireccion,
                                URLEncoder.encode(modulo, charset),
                                URLEncoder.encode(item, charset));

                        sesion.setAttribute("fechaactual", DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY));
                        sesion.setAttribute("fechaNacimiento", rcn.getFechaNacimientoInscrito() != null
                                ? DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), DateOperations.DATE_FORMAT_DD_MM_YYYY)
                                : "");

                        VCAni controlAni = new VCAni();
                        VCClaseDoc controlClase = new VCClaseDoc();
                        VCRCGeneral controlGeneral = new VCRCGeneral();

                        sesion.setAttribute("nafsEditable", !(numDocNacimiento != null && !numDocNacimiento.isEmpty() && CEDULA_DE_CIUDADANIA.equals(claseDocNacimiento)));
                        sesion.setAttribute("horaActual", DateOperations.getFechaActual(DateOperations.TIME_FORMAT_HH_MM));

                        sesion.setAttribute("clasesDoc", controlClase.getClaseDocFormulario(item, new String[]{"", "", "", "", "", ""}, request));
                        sesion.setAttribute("listaParticulas", controlAni.getParticulaFormulario(currentLocale));
                        sesion.setAttribute("grupoSanguineo", controlGeneral.getGruposSanguineos());
                        sesion.setAttribute("filiacion", controlGeneral.getTipoFiliacion());
                        sesion.setAttribute("bloques", controlGeneral.getBloquesPresentarFormulario(item, "2"));
                        sesion.setAttribute("listaNotas", controlGeneral.getNotasFormulario(item));
                        sesion.setAttribute("denunciantes", controlGeneral.getDeclarantesJuridicos(item));
                        sesion.setAttribute("jDocAntecedentes", controlGeneral.getDocAntecedentesRCx(item));
                        if (oficina.getCodOficinaAutoriza() != null && !oficina.getCodOficinaAutoriza().equals("")) {
                            sesion.setAttribute("codOficinaAutoriza", oficina.getCodOficinaAutoriza());
                            JpaGenericController<Oficina> dao = new JpaGenericController<Oficina>(Oficina.class);
                            Oficina ofAutoriza = dao.find("Oficina.findByCodOficina", new String[]{"codOficina"}, oficina.getCodOficinaAutoriza());
                            sesion.setAttribute("desOficinaAutriza", ofAutoriza.getDescripcion());
                        }

                        if (control.getDocAntecedentes() != null && !control.getDocAntecedentes().isEmpty()) {
                            sesion.setAttribute("docAntecedentes", control.getDocAntecedentes());
                        } else {
                            sesion.removeAttribute("docAntecedentes");
                        }

                        if (rcn.getClaseDocIdentidadInscrito().getClaseDoc().equalsIgnoreCase(CEDULA_DE_CIUDADANIA)) {
                            sesion.setAttribute("docAntEGF", CEDULA_DE_CIUDADANIA);
                        } else {
                            sesion.removeAttribute("docAntEGF");
                        }
                    }

                    sesion.setAttribute("expRcnValidado", rcn);
                } finally {
                    sesion.setAttribute("fechaNacimiento", rcn != null && rcn.getFechaNacimientoInscrito() != null
                            ? DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "");
                    sesion.setAttribute("expRcn", rcn);
                    sesion.setAttribute("operacion", OperationTypeRcn.CONTINUAR.getOpertion());
                    sesion.setAttribute("validarPrimerIngreso", "true");
                }
                response.sendRedirect(response.encodeRedirectURL(link));
            }
        } else {
            response.sendRedirect("index.jsp");
        }
    }

    /**
     * <p>
     * Carga el objeto rcn a partir de los datos provenientes del request</p>
     * TODO: Tener un unico metodo que construya el objeto RCN
     *
     * <p>
     * Modificación:
     * <ul>
     * <li>La segunda nacionalidad de los padres se carga ahora a través de los
     * parametros paisSegundaNacionalidadMadreH y
     * paisSegundaNacionalidadPadreH</li>
     * <li>Se elimina la asignación de primera nacionalidad a través del tipo de
     * documento.</li>
     * </ul>
     * 2018-01-26<br>
     * José Polo.
     * </p>
     *
     * @param request
     * @param response
     * @param session
     * @return
     * @throws ServletException
     */
    private Rcn buildRCNData(HttpServletRequest request, HttpServletResponse response, HttpSession session, Locale currentLocale) throws ServletException {
        Rcn rcn = new Rcn();

        session.removeAttribute("e_RCN_IB");
        session.removeAttribute("eRCNImprimirBorrador");
        session.removeAttribute("operacion");

        session.removeAttribute("grabarParticula");
        session.removeAttribute("particulaInscrito");
        session.removeAttribute("pedirParticula");
        session.removeAttribute("fechaactual");
        session.removeAttribute("fechaNacimiento");
        session.removeAttribute("nafsEditable");
        session.removeAttribute("horaActual");

        session.removeAttribute("clasesDoc");
        session.removeAttribute("listaParticulas");
        session.removeAttribute("grupoSanguineo");
        session.removeAttribute("bloques");
        session.removeAttribute("listaNotas");
        session.removeAttribute("denunciantes");
        session.removeAttribute("jDocAntecedentes");
        session.removeAttribute("descDocAntecedenteSession");
        session.removeAttribute("descDeclaranteSession");
        session.removeAttribute("listaNotasDesc");

        String pedirParticula = request.getParameter("pedirParticula");
        String grabarParticula = request.getParameter("grabarParticula");

        String claseDocNacimiento = request.getParameter("claseDocNacimiento") != null && !request.getParameter("claseDocNacimiento").isEmpty()
                ? request.getParameter("claseDocNacimiento")
                : request.getParameter("claseDocNacimientoH") != null && !request.getParameter("claseDocNacimientoH").isEmpty()
                ? request.getParameter("claseDocNacimientoH") : null;

        String numDocNacimiento = request.getParameter("numDocNacimiento");
        String apellido1Nacimiento = request.getParameter("apellido1Nacimiento");
        String particulaNacimiento = request.getParameter("particulaNacimiento") != null && !request.getParameter("particulaNacimiento").isEmpty()
                ? request.getParameter("particulaNacimiento")
                : request.getParameter("particulaNacimientoH") != null && !request.getParameter("particulaNacimientoH").isEmpty()
                ? request.getParameter("particulaNacimientoH") : null;

        String apellido2Nacimiento = request.getParameter("apellido2Nacimiento");
        String nombre1Nacimiento = request.getParameter("nombre1Nacimiento");
        String nombre2Nacimiento = request.getParameter("nombre2Nacimiento");
        String sexo = request.getParameter("sexo") != null && !request.getParameter("sexo").isEmpty()
                ? request.getParameter("sexo")
                : request.getParameter("sexoH") != null && !request.getParameter("sexoH").isEmpty()
                ? request.getParameter("sexoH") : null;
        String fechaNacimiento = request.getParameter("fechaNacimiento") != null && !request.getParameter("fechaNacimiento").isEmpty()
                ? request.getParameter("fechaNacimiento")
                : request.getParameter("fechaNacimientoH") != null && !request.getParameter("fechaNacimientoH").isEmpty()
                ? request.getParameter("fechaNacimientoH") : null;
        String horaNacimiento = request.getParameter("horaNacimiento");

        String grupoSanguineo = request.getParameter("grupoSanguineo") != null && !request.getParameter("grupoSanguineo").isEmpty()
                ? request.getParameter("grupoSanguineo")
                : request.getParameter("grupoSanguineoH") != null && !request.getParameter("grupoSanguineoH").isEmpty()
                ? request.getParameter("grupoSanguineoH") : null;

        String factorRH = request.getParameter("factorRH") != null && !request.getParameter("factorRH").equals("-1")
                ? request.getParameter("factorRH")
                : request.getParameter("factorRHH") != null && !request.getParameter("factorRHH").equals("-1")
                ? request.getParameter("factorRHH") : null;

        String tipoFiliacion = request.getParameter("tipoFiliacion");
        String paisPrimeraNacionalidad = request.getParameter("paisPrimeraNacionalidad") != null ? request.getParameter("paisPrimeraNacionalidad")
                : request.getParameter("paisPrimeraNacionalidadH") != null ? request.getParameter("paisPrimeraNacionalidadH") : null;
        String paisSegundaNacionalidad = request.getParameter("paisSegundaNacionalidad");

        String paisNacimiento = request.getParameter("paisNacimiento") != null ? request.getParameter("paisNacimiento")
                : request.getParameter("paisNacimientoH") != null ? request.getParameter("paisNacimientoH") : null;
        String departamentoNacimiento = request.getParameter("departamentoNacimiento") != null ? request.getParameter("departamentoNacimiento")
                : request.getParameter("departamentoNacimientoH") != null ? request.getParameter("departamentoNacimientoH") : null;
        String municipioNacimiento = request.getParameter("municipioNacimiento") != null ? request.getParameter("municipioNacimiento")
                : request.getParameter("municipioNacimientoH") != null ? request.getParameter("municipioNacimientoH") : null;
        String corregimientoNacimiento = request.getParameter("corregimientoNacimiento") != null ? request.getParameter("corregimientoNacimiento")
                : request.getParameter("corregimientoNacimientoH") != null ? request.getParameter("corregimientoNacimientoH") : null;
        String tipoDocAntecedente = request.getParameter("tipoDocAntecedente");
        if (request.getParameter("tipoDocAntecedente") == null || request.getParameter("tipoDocAntecedente").equalsIgnoreCase("")) {
            if (request.getParameter("tipoDocAntecedenteH") != null) {
                if (request.getParameter("tipoDocAntecedenteH").equalsIgnoreCase("CN")) {
                    tipoDocAntecedente = "CN";
                }
            }
        }
        String descDocAntecedente = request.getParameter("descDocAntecedente");
        String numCertificadoNacido = request.getParameter("numCertificadoNacido");

        String claseDocMadre = request.getParameter("claseDocMadre") != null && !request.getParameter("claseDocMadre").isEmpty()
                ? request.getParameter("claseDocMadre")
                : request.getParameter("claseDocMadreH") != null && !request.getParameter("claseDocMadreH").isEmpty()
                ? request.getParameter("claseDocMadreH") : null;

        String numDocMadre = request.getParameter("numDocMadre");
        String apellido1Madre = request.getParameter("apellido1Madre");
        String particulaMadre = request.getParameter("particulaMadre");
        String apellido2Madre = request.getParameter("apellido2Madre");
        String nombre1Madre = request.getParameter("nombre1Madre");
        String nombre2Madre = request.getParameter("nombre2Madre");
        String paisPrimeraNacionalidadMadre = request.getParameter("paisPrimeraNacionalidadMadreH");
        String paisSegundaNacionalidadMadre = request.getParameter("paisSegundaNacionalidadMadreH");

        String claseDocPadre = request.getParameter("claseDocPadre") != null && !request.getParameter("claseDocPadre").isEmpty()
                ? request.getParameter("claseDocPadre")
                : request.getParameter("claseDocPadreH") != null && !request.getParameter("claseDocPadreH").isEmpty()
                ? request.getParameter("claseDocPadreH") : null;

        String numDocPadre = request.getParameter("numDocPadre");
        String apellido1Padre = request.getParameter("apellido1Padre");
        String apellido2Padre = request.getParameter("apellido2Padre");
        String nombre1Padre = request.getParameter("nombre1Padre");
        String nombre2Padre = request.getParameter("nombre2Padre");
        String paisPrimeraNacionalidadPadre = request.getParameter("paisPrimeraNacionalidadPadreH");
        String paisSegundaNacionalidadPadre = request.getParameter("paisSegundaNacionalidadPadreH");

        String tipoDeclarante = request.getParameter("tipoDeclarante");
        String tipoDeclaranteJuridico = request.getParameter("tipoDeclaranteJuridico");
        String descDeclarante = request.getParameter("descDeclarante");

        String claseDocDeclarante = request.getParameter("claseDocDeclarante") != null && !request.getParameter("claseDocDeclarante").isEmpty()
                ? request.getParameter("claseDocDeclarante")
                : request.getParameter("claseDocDeclaranteH") != null && !request.getParameter("claseDocDeclaranteH").isEmpty()
                ? request.getParameter("claseDocDeclaranteH") : null;

        String numDocDeclarante = request.getParameter("numDocDeclarante");
        String apellido1Declarante = request.getParameter("apellido1Declarante");
        String particulaDeclarante = request.getParameter("particulaDeclarante");
        String apellido2Declarante = request.getParameter("apellido2Declarante");
        String nombre1Declarante = request.getParameter("nombre1Declarante");
        String nombre2Declarante = request.getParameter("nombre2Declarante");

        String claseDocTestigo1 = request.getParameter("claseDocTestigo1") != null && !request.getParameter("claseDocTestigo1").isEmpty()
                ? request.getParameter("claseDocTestigo1")
                : request.getParameter("claseDocTestigo1H") != null && !request.getParameter("claseDocTestigo1H").isEmpty()
                ? request.getParameter("claseDocTestigo1H") : null;

        String numDocTestigo1 = request.getParameter("numDocTestigo1");
        String apellido1Testigo1 = request.getParameter("apellido1Testigo1");
        String particulaTestigo1 = request.getParameter("particulaTestigo1");
        String apellido2Testigo1 = request.getParameter("apellido2Testigo1");
        String nombre1Testigo1 = request.getParameter("nombre1Testigo1");
        String nombre2Testigo1 = request.getParameter("nombre2Testigo1");

        String claseDocTestigo2 = request.getParameter("claseDocTestigo2") != null && !request.getParameter("claseDocTestigo2").isEmpty()
                ? request.getParameter("claseDocTestigo2")
                : request.getParameter("claseDocTestigo2H") != null && !request.getParameter("claseDocTestigo2H").isEmpty()
                ? request.getParameter("claseDocTestigo2H") : null;

        String numDocTestigo2 = request.getParameter("numDocTestigo2");
        String apellido1Testigo2 = request.getParameter("apellido1Testigo2");
        String particulaTestigo2 = request.getParameter("particulaTestigo2");
        String apellido2Testigo2 = request.getParameter("apellido2Testigo2");
        String nombre1Testigo2 = request.getParameter("nombre1Testigo2");
        String nombre2Testigo2 = request.getParameter("nombre2Testigo2");

        String numNotas = request.getParameter("numNotas");
        StringBuilder notas = null;

        String reconocimientoPaterno = request.getParameter("reconocimientoPaterno") != null && !request.getParameter("reconocimientoPaterno").isEmpty()
                ? request.getParameter("reconocimientoPaterno")
                : request.getParameter("reconocimientoPaternoH") != null && !request.getParameter("reconocimientoPaternoH").isEmpty()
                ? request.getParameter("reconocimientoPaternoH") : null;

        String funcionarioReconocimiento = request.getParameter("nombreFuncionarioReconocimiento");
        String fechaInscripcion = request.getParameter("fechaInscripcion") != null
                && !request.getParameter("fechaInscripcion").isEmpty() ? request.getParameter("fechaInscripcion") : "";
        String funcionarioAutoriza = request.getParameter("nombreFuncionarioAutoriza");

        String oficinaAutoriza = request.getParameter("oficinaAutoriza");

        String mensaje = "";

        Oficina o = (Oficina) session.getAttribute("oficina");
        String usuario = (String) session.getAttribute("login");

        CtrlExpedirRCN control = new CtrlExpedirRCN(currentLocale, o, usuario);

        //Datos Oficina reportante
        Oficina oficina = (Oficina) session.getAttribute("oficina");
        rcn.setCodOficina(oficina != null ? oficina : null);
        rcn.setNombreFuncionarioAutoriza(oficina != null ? oficina.getFuncionarioResponsable() : null);

        //Datos inscrito
        ClaseDoc claseDoc;
        JpaGenericController<ClaseDoc> claseDocDao = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
        if (!Utilidades.isEmptyOrNullable(claseDocNacimiento)) {
            claseDoc = new ClaseDoc();
            claseDoc = claseDocDao.find("ClaseDoc.findByClaseDoc", new String[]{"claseDoc"}, claseDocNacimiento);
            rcn.setClaseDocIdentidadInscrito(claseDoc);
        } else {
            rcn.setClaseDocIdentidadInscrito(null);
        }

        rcn.setNumeroDocIdentidadInscrito(numDocNacimiento);
        /*
        if (claseDocNacimiento.equals(PropertyGetter.getConfigProperty("PASAPORTE"))
                || claseDocNacimiento.equals(PropertyGetter.getConfigProperty("DOCUMENTO_EXTRANJERO"))
                || claseDocNacimiento.equals(PropertyGetter.getConfigProperty("CEDULA_EXTRANJERA"))) {
            rcn.setOtroDocIdentidadInscrito(numDocNacimiento);
            rcn.setNumeroDocIdentidadInscrito(null);
        } else {
            rcn.setNumeroDocIdentidadInscrito(numDocNacimiento);
        }
         */

        rcn.setPrimerApellidoInscrito(apellido1Nacimiento != null ? apellido1Nacimiento.toUpperCase().trim() : apellido1Nacimiento);

        Particula particula;
        if (grabarParticula != null) {
            if (!Utilidades.isEmptyOrNullable(particulaNacimiento)) {
//                particula = new Particula();
//                JpaGenericController<Particula> particulaDao = new JpaGenericController<Particula>(Particula.class);
//                particula = particulaDao.find("Particula.findByPARId", new String[]{"pARId"}, Integer.parseInt(particulaNacimiento));
                rcn.setParticulaInscrito(particulaNacimiento);
            } else {
                rcn.setParticulaInscrito("");
            }

        } else {
            rcn.setParticulaInscrito(session.getAttribute("particula-sv") != null ? session.getAttribute("particula-sv").toString() : null);
        }

        rcn.setSegundoApellidoInscrito(apellido2Nacimiento != null ? apellido2Nacimiento.toUpperCase().trim() : apellido2Nacimiento);
        rcn.setPrimerNombreInscrito(nombre1Nacimiento != null ? nombre1Nacimiento.toUpperCase().trim() : nombre1Nacimiento);
        rcn.setSegundoNombreInscrito(nombre2Nacimiento != null ? nombre2Nacimiento.toUpperCase().trim() : nombre2Nacimiento);

        if (!Utilidades.isEmptyOrNullable(sexo)) {
            Sexo sexoBean;
            JpaGenericController<Sexo> sexoDao = new JpaGenericController<>(Sexo.class);
            sexoBean = sexoDao.find("Sexo.findByCodSexo", new String[]{"codSexo"}, sexo);
            rcn.setSexo(sexoBean);
        }

        rcn.setFechaNacimientoInscrito(fechaNacimiento != null && !fechaNacimiento.isEmpty()
                ? DateOperations.getFecha(fechaNacimiento, DateOperations.DATE_FORMAT_DD_MM_YYYY) : null);
        if (horaNacimiento != null) {
            rcn.setHoraNacimientoInscrito(DateOperations.getFecha(horaNacimiento, DateOperations.TIME_FORMAT_HH_MM));
        }

        if (grupoSanguineo != null && factorRH != null) {
            GrupoSangPK gsPK = new GrupoSangPK();
            gsPK.setGrupoSang(grupoSanguineo);
            gsPK.setFactorRh(factorRH);
            rcn.setGrupoSang(new GrupoSang(gsPK));
        } else {
            rcn.setGrupoSang(null);
        }

        if (!Utilidades.isEmptyOrNullable(tipoFiliacion)) {
            TipoFiliacion tipoFiliacion1;
            JpaGenericController<TipoFiliacion> tipoFiliacionDao = new JpaGenericController<TipoFiliacion>(TipoFiliacion.class);
            tipoFiliacion1 = tipoFiliacionDao.find("TipoFiliacion.findByCodTipoFiliacion", new String[]{"codTipoFiliacion"}, tipoFiliacion.charAt(0));
            rcn.setTipoFiliacion(tipoFiliacion1);
        } else {
            rcn.setTipoFiliacion(null);
        }

        Pais pais;
        JpaGenericController<Pais> paisDao = new JpaGenericController<Pais>(Pais.class);

        if (paisPrimeraNacionalidad != null && paisPrimeraNacionalidad.matches("\\d+")) {
            pais = new Pais();
            pais = paisDao.find("Pais.findByCodPais", new String[]{"codPais"}, Integer.parseInt(paisPrimeraNacionalidad));
            rcn.setPrimeraNacionalidadInscrito(pais);
        } else {
            rcn.setPrimeraNacionalidadInscrito(null);
        }

        if (paisSegundaNacionalidad != null && paisSegundaNacionalidad.matches("\\d+")) {
            pais = new Pais();
            pais = paisDao.find("Pais.findByCodPais", new String[]{"codPais"}, Integer.parseInt(paisSegundaNacionalidad));
            rcn.setSegundaNacionalidadInscrito(pais);
        } else {
            rcn.setSegundaNacionalidadInscrito(null);
        }

        if (paisNacimiento != null && paisNacimiento.matches("\\d+")) {
            pais = paisDao.find("Pais.findByCodPais", new String[]{"codPais"}, Integer.parseInt(paisNacimiento));
            rcn.setPaisNacimientoInscrito(pais);
        } else {
            rcn.setPaisNacimientoInscrito(null);
        }

        if (departamentoNacimiento != null && departamentoNacimiento.matches("\\d+")) {
            Depto depto;
            JpaGenericController<Depto> deptoDao = new JpaGenericController<Depto>(Depto.class);
            depto = deptoDao.find("Depto.findByCodDepto", new String[]{"codDepto"}, Short.parseShort(departamentoNacimiento));
            rcn.setDeptoNacimientoInscrito(depto);
        } else {
            rcn.setDeptoNacimientoInscrito(null);
        }

        if (municipioNacimiento != null && municipioNacimiento.matches("\\d+")) {
            Mpio mpio;
            JpaGenericController<Mpio> mpioDao = new JpaGenericController<Mpio>(Mpio.class);
            mpio = mpioDao.find("Mpio.findByCodMpio", new String[]{"codMpio"}, Integer.parseInt(municipioNacimiento));
            rcn.setMpioNacimientoInscrito(mpio);
        } else {
            rcn.setMpioNacimientoInscrito(null);
        }

        if (!Utilidades.isEmptyOrNullable(corregimientoNacimiento) || corregimientoNacimiento.matches("\\d+")) {
            Correg correg;
            JpaGenericController<Correg> corregDao = new JpaGenericController<Correg>(Correg.class);
            correg = corregDao.find("Correg.findByIdCorreg", new String[]{"idCorreg"}, Integer.parseInt(corregimientoNacimiento));
            rcn.setCorregNacimientoInscrito(correg);
        } else {
            rcn.setCorregNacimientoInscrito(null);
        }

        if (tipoDocAntecedente != null) {
            TipoDocAntecedente tipoDocAntecedenteBean;
            JpaGenericController<TipoDocAntecedente> tipoDocAntecedenteDao = new JpaGenericController<TipoDocAntecedente>(TipoDocAntecedente.class);
            tipoDocAntecedenteBean = tipoDocAntecedenteDao.find("TipoDocAntecedente.findByCodTipoDocAntecedente", new String[]{"codTipoDocAntecedente"}, tipoDocAntecedente);
            rcn.setTipoDocAntecedente(tipoDocAntecedenteBean);
        }

        rcn.setNumCertificadoNacidoVivo(numCertificadoNacido);

        //Informacion del Padre
        if (!Utilidades.isEmptyOrNullable(claseDocPadre)) {
            claseDoc = new ClaseDoc();
            claseDoc = claseDocDao.find("ClaseDoc.findByClaseDoc", new String[]{"claseDoc"}, claseDocPadre);
            rcn.setClaseDocIdentidadPadre(claseDoc);
        } else {
            rcn.setClaseDocIdentidadPadre(null);
        }

        rcn.setNumeroDocIdentidadPadre(numDocPadre);
        rcn.setPrimerNombrePadre(nombre1Padre != null ? nombre1Padre.toUpperCase().trim() : nombre1Padre);
        rcn.setSegundoNombrePadre(nombre2Padre != null ? nombre2Padre.toUpperCase().trim() : nombre2Padre);
        rcn.setPrimerApellidoPadre(apellido1Padre != null ? apellido1Padre.toUpperCase().trim() : apellido1Padre);
        rcn.setSegundoApellidoPadre(apellido2Padre != null ? apellido2Padre.toUpperCase().trim() : apellido2Padre);

        if (paisPrimeraNacionalidadPadre != null && paisPrimeraNacionalidadPadre.matches("\\d+")) {
            pais = new Pais();
            pais = paisDao.find("Pais.findByCodPais", new String[]{"codPais"}, Integer.parseInt(paisPrimeraNacionalidadPadre));
            rcn.setPrimeraNacionalidadPadre(pais);
        } else {
            rcn.setPrimeraNacionalidadPadre(null);
        }

        if (paisSegundaNacionalidadPadre != null && paisSegundaNacionalidadPadre.matches("\\d+")) {
            pais = new Pais();
            pais = paisDao.find("Pais.findByCodPais", new String[]{"codPais"}, Integer.parseInt(paisSegundaNacionalidadPadre));
            rcn.setSegundaNacionalidadPadre(pais);
        } else {
            rcn.setSegundaNacionalidadPadre(null);
        }

        //Informacion de la Madre
        if (!Utilidades.isEmptyOrNullable(claseDocMadre)) {
            claseDoc = new ClaseDoc();
            claseDoc = claseDocDao.find("ClaseDoc.findByClaseDoc", new String[]{"claseDoc"}, claseDocMadre);
            rcn.setClaseDocIdentidadMadre(claseDoc);
        } else {
            rcn.setClaseDocIdentidadMadre(null);
        }
        rcn.setNumDocIdentidadMadre(numDocMadre);
        rcn.setPrimerNombreMadre(nombre1Madre != null ? nombre1Madre.toUpperCase().trim() : nombre1Madre);
        rcn.setSegundoNombreMadre(nombre2Madre != null ? nombre2Madre.toUpperCase().trim() : nombre2Madre);
        rcn.setPrimerApellidoMadre(apellido1Madre != null ? apellido1Madre.toUpperCase().trim() : apellido1Madre);

        rcn.setParticulaMadre(particulaMadre != null ? particulaMadre.toUpperCase().trim() : particulaMadre);

        rcn.setSegundoApellidoMadre(apellido2Madre != null ? apellido2Madre.toUpperCase().trim() : apellido2Madre);

        if (paisPrimeraNacionalidadMadre != null && paisPrimeraNacionalidadMadre.matches("\\d+")) {
            pais = new Pais();
            pais = paisDao.find("Pais.findByCodPais", new String[]{"codPais"}, Integer.parseInt(paisPrimeraNacionalidadMadre));
            rcn.setPrimeraNacionalidadMadre(pais);
        } else {
            rcn.setPrimeraNacionalidadMadre(null);
        }

        if (paisSegundaNacionalidadMadre != null && paisSegundaNacionalidadMadre.matches("\\d+")) {
            pais = new Pais();
            pais = paisDao.find("Pais.findByCodPais", new String[]{"codPais"}, Integer.parseInt(paisSegundaNacionalidadMadre));
            rcn.setSegundaNacionalidadMadre(pais);
        } else {
            rcn.setSegundaNacionalidadMadre(null);
        }
        /*
        if (CEDULA_DE_CIUDADANIA.trim().equalsIgnoreCase(rcn.getClaseDocIdentidadMadre().getClaseDoc().trim())) {
            pais = paisDao.find("Pais.findByTieneDpto", new String[]{"tieneDpto"}, Boolean.TRUE);
            rcn.setPrimeraNacionalidadMadre(pais);
        }

        if (CEDULA_DE_CIUDADANIA.trim().equalsIgnoreCase(rcn.getClaseDocIdentidadPadre().getClaseDoc().trim())) {
            pais = paisDao.find("Pais.findByTieneDpto", new String[]{"tieneDpto"}, Boolean.TRUE);
            rcn.setPrimeraNacionalidadPadre(pais);
        }
         */
        //Informacion del Declarante
        rcn.setTipoDeclarante(tipoDeclarante != null && !tipoDeclarante.isEmpty() ? tipoDeclarante.charAt(0) : null);

        if (!Utilidades.isEmptyOrNullable(tipoDeclaranteJuridico)) {
            TipoDeclaranteJuridico declaranteJuridico = new TipoDeclaranteJuridico();
            JpaGenericController<TipoDeclaranteJuridico> declaranteJuridicoDao = new JpaGenericController<TipoDeclaranteJuridico>(TipoDeclaranteJuridico.class);
            declaranteJuridico = declaranteJuridicoDao.find("TipoDeclaranteJuridico.findByCodTipoDeclaranteJuridico", new String[]{"codTipoDeclaranteJuridico"}, tipoDeclaranteJuridico);
            rcn.setTipoDeclaranteJuridico(declaranteJuridico);
        } else {
            rcn.setTipoDeclaranteJuridico(null);
        }

        if (!Utilidades.isEmptyOrNullable(claseDocDeclarante)) {
            claseDoc = new ClaseDoc();
            claseDoc = claseDocDao.find("ClaseDoc.findByClaseDoc", new String[]{"claseDoc"}, claseDocDeclarante);
            rcn.setClaseDocIdentidadDeclarante(claseDoc);
        } else {
            rcn.setClaseDocIdentidadDeclarante(null);
        }

        rcn.setNumDocIdentidadDeclarante(numDocDeclarante);
        rcn.setPrimerNombreDeclarante(nombre1Declarante != null ? nombre1Declarante.toUpperCase().trim() : nombre1Declarante);
        rcn.setSegundoNombreDeclarante(nombre2Declarante != null ? nombre2Declarante.toUpperCase().trim() : nombre2Declarante);
        rcn.setPrimerApellidoDeclarante(apellido1Declarante != null ? apellido1Declarante.toUpperCase().trim() : apellido1Declarante);

        rcn.setParticulaDeclarante(particulaDeclarante != null ? particulaDeclarante.toUpperCase().trim() : particulaDeclarante);
        rcn.setSegundoApellidoDeclarante(apellido2Declarante != null ? apellido2Declarante.toUpperCase().trim() : apellido2Declarante);

        //testigo 1
        if (!Utilidades.isEmptyOrNullable(claseDocTestigo1)) {
            claseDoc = new ClaseDoc();
            claseDoc = claseDocDao.find("ClaseDoc.findByClaseDoc", new String[]{"claseDoc"}, claseDocTestigo1);
            rcn.setClaseDocIdentidadTestigo1(claseDoc);
        } else {
            rcn.setClaseDocIdentidadTestigo1(null);
        }

        rcn.setNumDocIdentidadTestigo1(numDocTestigo1);
        rcn.setPrimerApellidoTestigo1(apellido1Testigo1 != null ? apellido1Testigo1.toUpperCase().trim() : apellido1Testigo1);
        rcn.setSegundoApellidoTestigo1(apellido2Testigo1 != null ? apellido2Testigo1.toUpperCase().trim() : apellido2Testigo1);
        rcn.setPrimerNombreTestigo1(nombre1Testigo1 != null ? nombre1Testigo1.toUpperCase().trim() : nombre1Testigo1);
        rcn.setSegundoNombreTestigo1(nombre2Testigo1 != null ? nombre2Testigo1.toUpperCase().trim() : nombre2Testigo1);

        rcn.setParticulaTestigo1(particulaTestigo1 != null ? particulaTestigo1.toUpperCase().trim() : particulaTestigo1);

        //testigo 2
        if (!Utilidades.isEmptyOrNullable(claseDocTestigo2)) {
            claseDoc = new ClaseDoc();
            claseDoc = claseDocDao.find("ClaseDoc.findByClaseDoc", new String[]{"claseDoc"}, claseDocTestigo2);
            rcn.setClaseDocIdentidadTestigo2(claseDoc);
        } else {
            rcn.setClaseDocIdentidadTestigo2(null);
        }

        rcn.setNumDocIdentidadTestigo2(numDocTestigo2);
        rcn.setPrimerApellidoTestigo2(apellido1Testigo2 != null ? apellido1Testigo2.toUpperCase().trim() : apellido1Testigo2);
        rcn.setSegundoApellidoTestigo2(apellido2Testigo2 != null ? apellido2Testigo2.toUpperCase().trim() : apellido2Testigo2);
        rcn.setPrimerNombreTestigo2(nombre1Testigo2 != null ? nombre1Testigo2.toUpperCase().trim() : nombre1Testigo2);
        rcn.setSegundoNombreTestigo2(nombre2Testigo2 != null ? nombre2Testigo2.toUpperCase().trim() : nombre2Testigo2);

        rcn.setParticulaTestigo2(particulaTestigo2 != null ? particulaTestigo2.toUpperCase().trim() : particulaTestigo2);

        List<Notas> listadoNotas = new ArrayList<Notas>();
        StringBuilder listaNotasDesc = new StringBuilder();

        Notas n;
        if (numNotas != null && numNotas.matches("\\d+")) {
            int num = Integer.parseInt(numNotas);

            for (int i = 0; i < num; i++) {
                if (request.getParameter("nota" + i) != null && !request.getParameter("nota" + i).isEmpty()) {
                    n = new Notas();
                    String notas_i = request.getParameter("nota" + i);
                    n.setCodNota(Integer.parseInt(notas_i));
                    n.setDescripcionUsuario(request.getParameter("notaDescripcion" + i));
                    n.setTieneFirma(true);
                    listaNotasDesc.append(notas_i).append(":").append(n.getDescripcionUsuario()).append(";");
                    listadoNotas.add(n);
                }
            }
        }

        if (!descDocAntecedente.isEmpty()) {
            session.setAttribute("descDocAntecedenteSession", descDocAntecedente);
            n = new Notas();
            n.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO")));
            n.setDescripcionUsuario(tipoDocAntecedente + " - " + descDocAntecedente);
            n.setTieneFirma(true);
            listadoNotas.add(n);
        }

        if (tipoDeclarante.equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO")) && !descDeclarante.equals("")) {
            session.setAttribute("descDeclaranteSession", descDeclarante);
            n = new Notas();
            n.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO")));
            n.setDescripcionUsuario(tipoDeclaranteJuridico + " - " + descDeclarante);
            n.setTieneFirma(true);
            listadoNotas.add(n);
        }

        rcn.setNotas(NotaParser.notaToString(listadoNotas));
        rcn.setNotasIRG(NotaParser.notaToStringIRG(listadoNotas));

        //Reconocimiento Paterno
        rcn.setReconocimientoPaterno(reconocimientoPaterno != null && !reconocimientoPaterno.isEmpty()
                ? reconocimientoPaterno.charAt(0) : null);
        rcn.setFuncionarioReconocimiento(funcionarioReconocimiento);

        //Generales
        rcn.setNombreFuncionarioAutoriza(funcionarioAutoriza);
        rcn.setFechaInscripcion(fechaInscripcion != null && !fechaInscripcion.isEmpty()
                ? DateOperations.getFecha(fechaInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY)
                : null);

        if (oficinaAutoriza != null && !oficinaAutoriza.equals("")) {
            Oficina OfAturiza = null;
            JpaGenericController<Oficina> daoOficinaAu = new JpaGenericController<Oficina>(Oficina.class);
            OfAturiza = daoOficinaAu.find("Oficina.findByCodOficina", new String[]{"codOficina"}, oficinaAutoriza);
            rcn.setCodOficinaAutoriza(OfAturiza);
        } else {
            rcn.setCodOficinaAutoriza(null);
        }

        String ipAddress = request.getHeader("X-FORWARDED-FOR");

        if (ipAddress == null) {
            ipAddress = request.getRemoteAddr();
        }

        rcn.setIpUsuario(ipAddress);
        rcn.setUsuario(session.getAttribute("login").toString());

        //Se optiene el tipo de evento rcx.
        JpaGenericController<FormularioValidaciones> daoFormulario
                = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class, JpaGenericController.SRCW);
        final String item = request.getParameter("item");
        FormularioValidaciones frm
                = daoFormulario.find("FormularioValidaciones.findByFormularioDatos",
                        new String[]{"idItem", "dato", "campo"},
                        Integer.parseInt(item),
                        "VL-2", "grabar");

        rcn.setEstadoProceso(new Estados(frm.getContenido()));
        rcn.setTipoEventoRCx(frm.getIdFormularioEvento().getTipoEventoRCx());

        session.setAttribute("pedirParticula", pedirParticula);

        if (grabarParticula != null) {
            session.setAttribute("grabarParticula", grabarParticula);
        }

        session.setAttribute("fechaactual", DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY));
        session.setAttribute("fechaNacimiento", rcn.getFechaNacimientoInscrito() != null
                ? DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), DateOperations.DATE_FORMAT_DD_MM_YYYY)
                : "");

        VCAni controlAni = new VCAni();
        VCClaseDoc controlClase = new VCClaseDoc();
        VCRCGeneral controlGeneral = new VCRCGeneral();

        session.setAttribute("nafsEditable", !CEDULA_DE_CIUDADANIA.equals(claseDocNacimiento));
        session.setAttribute("horaNacimiento", horaNacimiento);
        session.setAttribute("clasesDoc", controlClase.getClaseDocFormulario(item, new String[]{"", "", "", "", "", ""}, request));
        session.setAttribute("listaParticulas", controlAni.getParticulaFormulario(currentLocale));
        session.setAttribute("grupoSanguineo", controlGeneral.getGruposSanguineos());
        session.setAttribute("filiacion", controlGeneral.getTipoFiliacion());
        session.setAttribute("bloques", controlGeneral.getBloquesPresentarFormulario(item, "2"));
        session.setAttribute("listaNotas", controlGeneral.getNotasFormulario(item));
        session.setAttribute("listaNotasDesc", (listaNotasDesc.length() > 0) ? listaNotasDesc.toString() : "");
        session.setAttribute("denunciantes", controlGeneral.getDeclarantesJuridicos(item));

        session.setAttribute("fechaNacimiento", rcn != null && rcn.getFechaNacimientoInscrito() != null
                ? DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "");

        session.setAttribute("operacion", OperationTypeRcn.CONTINUAR.getOpertion());

        return rcn;

    }

    /**
     * Procesa la petición de expedir un registro civil de nacimiento.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     *
     * Modificado: Incluir la descripción del documento antecedente en las notas
     * del registro. Autor: Leonardo Herrera Rojas Fecha: 10-04-2015
     *
     * Modificado: incluir en el registro la descripción del declarante jurídico
     * como una nota Autor: Leonardo Herrera Rojas Fecha: 12-04-2015
     */
    private void prepararDatosRCN(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        boolean grabado = false;
        HttpSession sesion = request.getSession(true);

        Locale currentLocale;

        if (sesion.getAttribute("language") != null && !sesion.getAttribute("language").toString().isEmpty()) {
            currentLocale = new Locale(request.getSession(true).getAttribute("language").toString());
        } else {
            currentLocale = new Locale("ES");
        }

        sesion.removeAttribute("e_RCN_IB");
        sesion.removeAttribute("eRCNImprimirBorrador");

        sesion.removeAttribute("grabarParticula");
        sesion.removeAttribute("particulaInscrito");
        sesion.removeAttribute("pedirParticula");
        sesion.removeAttribute("fechaactual");
        sesion.removeAttribute("fechaNacimiento");
        sesion.removeAttribute("nafsEditable");
        sesion.removeAttribute("horaActual");

        sesion.removeAttribute("clasesDoc");
        sesion.removeAttribute("listaParticulas");
        sesion.removeAttribute("grupoSanguineo");
        sesion.removeAttribute("filiacion");
        sesion.removeAttribute("bloques");
        sesion.removeAttribute("listaNotas");
        sesion.removeAttribute("denunciantes");
        sesion.removeAttribute("jDocAntecedentes");

        sesion.removeAttribute("fechaNacimiento");

        String redireccion = "";
        String link = "";
        String charset = "iso-8859-1";

        String modulo = request.getParameter("modulo");
        String item = request.getParameter("item");

        String pedirParticula = request.getParameter("pedirParticula");
        String grabarParticula = request.getParameter("grabarParticula");

        String claseDocNacimiento = request.getParameter("claseDocNacimiento") != null && !request.getParameter("claseDocNacimiento").isEmpty()
                ? request.getParameter("claseDocNacimiento")
                : request.getParameter("claseDocNacimientoH") != null && !request.getParameter("claseDocNacimientoH").isEmpty()
                ? request.getParameter("claseDocNacimientoH") : null;

        String numDocNacimiento = request.getParameter("numDocNacimiento");
        String apellido1Nacimiento = request.getParameter("apellido1Nacimiento");
        String particulaNacimiento = request.getParameter("particulaNacimiento") != null && !request.getParameter("particulaNacimiento").isEmpty()
                ? request.getParameter("particulaNacimiento")
                : request.getParameter("particulaNacimientoH") != null && !request.getParameter("particulaNacimientoH").isEmpty()
                ? request.getParameter("particulaNacimientoH") : null;

        String apellido2Nacimiento = request.getParameter("apellido2Nacimiento");
        String nombre1Nacimiento = request.getParameter("nombre1Nacimiento");
        String nombre2Nacimiento = request.getParameter("nombre2Nacimiento");
        String sexo = request.getParameter("sexo") != null && !request.getParameter("sexo").isEmpty()
                ? request.getParameter("sexo")
                : request.getParameter("sexoH") != null && !request.getParameter("sexoH").isEmpty()
                ? request.getParameter("sexoH") : null;
        String fechaNacimiento = request.getParameter("fechaNacimiento") != null && !request.getParameter("fechaNacimiento").isEmpty()
                ? request.getParameter("fechaNacimiento")
                : request.getParameter("fechaNacimientoH") != null && !request.getParameter("fechaNacimientoH").isEmpty()
                ? request.getParameter("fechaNacimientoH") : null;
        String horaNacimiento = request.getParameter("horaNacimiento");

        String grupoSanguineo = request.getParameter("grupoSanguineo") != null && !request.getParameter("grupoSanguineo").isEmpty()
                ? request.getParameter("grupoSanguineo")
                : request.getParameter("grupoSanguineoH") != null && !request.getParameter("grupoSanguineoH").isEmpty()
                ? request.getParameter("grupoSanguineoH") : null;

        String factorRH = request.getParameter("factorRH") != null && !request.getParameter("factorRH").equals("-1")
                ? request.getParameter("factorRH")
                : request.getParameter("factorRHH") != null && !request.getParameter("factorRHH").equals("-1")
                ? request.getParameter("factorRHH") : null;

        String tipoFiliacion = request.getParameter("tipoFiliacion");
        String paisPrimeraNacionalidad = request.getParameter("paisPrimeraNacionalidad") != null ? request.getParameter("paisPrimeraNacionalidad")
                : request.getParameter("paisPrimeraNacionalidadH") != null ? request.getParameter("paisPrimeraNacionalidadH") : null;
        String paisSegundaNacionalidad = request.getParameter("paisSegundaNacionalidad");

        String paisNacimiento = request.getParameter("paisNacimiento") != null ? request.getParameter("paisNacimiento")
                : request.getParameter("paisNacimientoH") != null ? request.getParameter("paisNacimientoH") : null;
        String departamentoNacimiento = request.getParameter("departamentoNacimiento") != null ? request.getParameter("departamentoNacimiento")
                : request.getParameter("departamentoNacimientoH") != null ? request.getParameter("departamentoNacimientoH") : null;
        String municipioNacimiento = request.getParameter("municipioNacimiento") != null ? request.getParameter("municipioNacimiento")
                : request.getParameter("municipioNacimientoH") != null ? request.getParameter("municipioNacimientoH") : null;
        String corregimientoNacimiento = request.getParameter("corregimientoNacimiento") != null ? request.getParameter("corregimientoNacimiento")
                : request.getParameter("corregimientoNacimientoH") != null ? request.getParameter("corregimientoNacimientoH") : null;

        String tipoDocAntecedente = request.getParameter("tipoDocAntecedente");
        String descDocAntecedente = request.getParameter("descDocAntecedente");
        String numCertificadoNacido = request.getParameter("numCertificadoNacido");

        String claseDocMadre = request.getParameter("claseDocMadre") != null && !request.getParameter("claseDocMadre").isEmpty()
                ? request.getParameter("claseDocMadre")
                : request.getParameter("claseDocMadreH") != null && !request.getParameter("claseDocMadreH").isEmpty()
                ? request.getParameter("claseDocMadreH") : null;

        String numDocMadre = request.getParameter("numDocMadre");
        String apellido1Madre = request.getParameter("apellido1Madre");
        String particulaMadre = request.getParameter("particulaMadre");
        String apellido2Madre = request.getParameter("apellido2Madre");
        String nombre1Madre = request.getParameter("nombre1Madre");
        String nombre2Madre = request.getParameter("nombre2Madre");
        String paisPrimeraNacionalidadMadre = request.getParameter("paisPrimeraNacionalidadMadreH");
        String paisSegundaNacionalidadMadre = request.getParameter("paisSegundaNacionalidadMadre");

        String claseDocPadre = request.getParameter("claseDocPadre") != null && !request.getParameter("claseDocPadre").isEmpty()
                ? request.getParameter("claseDocPadre")
                : request.getParameter("claseDocPadreH") != null && !request.getParameter("claseDocPadreH").isEmpty()
                ? request.getParameter("claseDocPadreH") : null;

        String numDocPadre = request.getParameter("numDocPadre");
        String apellido1Padre = request.getParameter("apellido1Padre");
        String apellido2Padre = request.getParameter("apellido2Padre");
        String nombre1Padre = request.getParameter("nombre1Padre");
        String nombre2Padre = request.getParameter("nombre2Padre");
        String paisPrimeraNacionalidadPadre = request.getParameter("paisPrimeraNacionalidadPadreH");
        String paisSegundaNacionalidadPadre = request.getParameter("paisSegundaNacionalidadPadre");

        String tipoDeclarante = request.getParameter("tipoDeclarante");
        String tipoDeclaranteJuridico = request.getParameter("tipoDeclaranteJuridico");
        String descDeclarante = request.getParameter("descDeclarante");

        String claseDocDeclarante = request.getParameter("claseDocDeclarante") != null && !request.getParameter("claseDocDeclarante").isEmpty()
                ? request.getParameter("claseDocDeclarante")
                : request.getParameter("claseDocDeclaranteH") != null && !request.getParameter("claseDocDeclaranteH").isEmpty()
                ? request.getParameter("claseDocDeclaranteH") : null;

        String numDocDeclarante = request.getParameter("numDocDeclarante");
        String apellido1Declarante = request.getParameter("apellido1Declarante");
        String particulaDeclarante = request.getParameter("particulaDeclarante");
        String apellido2Declarante = request.getParameter("apellido2Declarante");
        String nombre1Declarante = request.getParameter("nombre1Declarante");
        String nombre2Declarante = request.getParameter("nombre2Declarante");

        String claseDocTestigo1 = request.getParameter("claseDocTestigo1") != null && !request.getParameter("claseDocTestigo1").isEmpty()
                ? request.getParameter("claseDocTestigo1")
                : request.getParameter("claseDocTestigo1H") != null && !request.getParameter("claseDocTestigo1H").isEmpty()
                ? request.getParameter("claseDocTestigo1H") : null;

        String numDocTestigo1 = request.getParameter("numDocTestigo1");
        String apellido1Testigo1 = request.getParameter("apellido1Testigo1");
        String particulaTestigo1 = request.getParameter("particulaTestigo1");
        String apellido2Testigo1 = request.getParameter("apellido2Testigo1");
        String nombre1Testigo1 = request.getParameter("nombre1Testigo1");
        String nombre2Testigo1 = request.getParameter("nombre2Testigo1");

        String claseDocTestigo2 = request.getParameter("claseDocTestigo2") != null && !request.getParameter("claseDocTestigo2").isEmpty()
                ? request.getParameter("claseDocTestigo2")
                : request.getParameter("claseDocTestigo2H") != null && !request.getParameter("claseDocTestigo2H").isEmpty()
                ? request.getParameter("claseDocTestigo2H") : null;

        String numDocTestigo2 = request.getParameter("numDocTestigo2");
        String apellido1Testigo2 = request.getParameter("apellido1Testigo2");
        String particulaTestigo2 = request.getParameter("particulaTestigo2");
        String apellido2Testigo2 = request.getParameter("apellido2Testigo2");
        String nombre1Testigo2 = request.getParameter("nombre1Testigo2");
        String nombre2Testigo2 = request.getParameter("nombre2Testigo2");

        String numNotas = request.getParameter("numNotas");
        StringBuilder notas = null;

        String reconocimientoPaterno = request.getParameter("reconocimientoPaterno") != null && !request.getParameter("reconocimientoPaterno").isEmpty()
                ? request.getParameter("reconocimientoPaterno")
                : request.getParameter("reconocimientoPaternoH") != null && !request.getParameter("reconocimientoPaternoH").isEmpty()
                ? request.getParameter("reconocimientoPaternoH") : null;

        String funcionarioReconocimiento = request.getParameter("nombreFuncionarioReconocimiento");
        String fechaInscripcion = request.getParameter("fechaInscripcion") != null
                && !request.getParameter("fechaInscripcion").isEmpty() ? request.getParameter("fechaInscripcion") : "";
        String funcionarioAutoriza = request.getParameter("nombreFuncionarioAutoriza");

        String oficinaAutoriza = request.getParameter("oficinaAutoriza");

        String mensaje = "";

        Oficina o = (Oficina) sesion.getAttribute("oficina");
        String usuario = (String) sesion.getAttribute("login");

        CtrlExpedirRCN control = new CtrlExpedirRCN(currentLocale, o, usuario);
        Rcn rcn = new Rcn();
        Boolean generarLibVarios = false;
        try {
            //Datos Oficina reportante
            Oficina oficina = (Oficina) sesion.getAttribute("oficina");
            rcn.setCodOficina(oficina != null ? oficina : null);
            rcn.setNombreFuncionarioAutoriza(oficina != null ? oficina.getFuncionarioResponsable() : null);

            //Datos inscrito
            rcn.setClaseDocIdentidadInscrito(claseDocNacimiento != null ? new ClaseDoc(claseDocNacimiento) : null);
            if (claseDocNacimiento.equals(PropertyGetter.getConfigProperty("PASAPORTE"))
                    || claseDocNacimiento.equals(PropertyGetter.getConfigProperty("DOCUMENTO_EXTRANJERO"))
                    || claseDocNacimiento.equals(PropertyGetter.getConfigProperty("CEDULA_EXTRANJERA"))) {
                rcn.setOtroDocIdentidadInscrito(numDocNacimiento);
                rcn.setNumeroDocIdentidadInscrito(null);
            } else {
                rcn.setNumeroDocIdentidadInscrito(numDocNacimiento);
            }
            rcn.setPrimerApellidoInscrito(apellido1Nacimiento != null ? apellido1Nacimiento.toUpperCase().trim() : apellido1Nacimiento);

            if (grabarParticula != null) {
                rcn.setParticulaInscrito(particulaNacimiento != null ? particulaNacimiento.toUpperCase().trim() : particulaNacimiento);
            } else {
                rcn.setParticulaInscrito(sesion.getAttribute("particula-sv") != null ? sesion.getAttribute("particula-sv").toString() : null);
            }

            rcn.setSegundoApellidoInscrito(apellido2Nacimiento != null ? apellido2Nacimiento.toUpperCase().trim() : apellido2Nacimiento);
            rcn.setPrimerNombreInscrito(nombre1Nacimiento != null ? nombre1Nacimiento.toUpperCase().trim() : nombre1Nacimiento);
            rcn.setSegundoNombreInscrito(nombre2Nacimiento != null ? nombre2Nacimiento.toUpperCase().trim() : nombre2Nacimiento);
            rcn.setSexo(sexo != null && !sexo.isEmpty() ? new Sexo(sexo) : null);

            rcn.setFechaNacimientoInscrito(fechaNacimiento != null && !fechaNacimiento.isEmpty()
                    ? DateOperations.getFecha(fechaNacimiento, DateOperations.DATE_FORMAT_DD_MM_YYYY) : null);
            rcn.setHoraNacimientoInscrito(DateOperations.getFecha(horaNacimiento, DateOperations.TIME_FORMAT_HH_MM));

            if (grupoSanguineo != null && factorRH != null) {
                GrupoSangPK gsPK = new GrupoSangPK();
                gsPK.setGrupoSang(grupoSanguineo);
                gsPK.setFactorRh(factorRH);
                rcn.setGrupoSang(new GrupoSang(gsPK));
            } else {
                rcn.setGrupoSang(null);
            }

            rcn.setTipoFiliacion(tipoFiliacion != null && !tipoFiliacion.isEmpty()
                    ? new TipoFiliacion(tipoFiliacion.charAt(0)) : null);

            rcn.setPrimeraNacionalidadInscrito(paisPrimeraNacionalidad != null && paisPrimeraNacionalidad.matches("\\d+")
                    ? new Pais(Integer.parseInt(paisPrimeraNacionalidad)) : null);

            rcn.setSegundaNacionalidadInscrito(paisSegundaNacionalidad != null && paisSegundaNacionalidad.matches("\\d+")
                    ? new Pais(Integer.parseInt(paisSegundaNacionalidad)) : null);

            //Lugar Nacimiento
            rcn.setPaisNacimientoInscrito(paisNacimiento != null && paisNacimiento.matches("\\d+") ? new Pais(Integer.parseInt(paisNacimiento)) : null);
            rcn.setDeptoNacimientoInscrito(departamentoNacimiento != null && departamentoNacimiento.matches("\\d+") ? new Depto(Short.parseShort(departamentoNacimiento)) : null);

            if (municipioNacimiento != null && municipioNacimiento.matches("\\d+")) {
                rcn.setMpioNacimientoInscrito(new Mpio(Integer.parseInt(municipioNacimiento)));
            } else {
                rcn.setMpioNacimientoInscrito(null);
            }

            rcn.setCorregNacimientoInscrito(corregimientoNacimiento == null || !corregimientoNacimiento.matches("\\d+") ? null : new Correg(Integer.parseInt(corregimientoNacimiento)));

            rcn.setTipoDocAntecedente(tipoDocAntecedente != null ? new TipoDocAntecedente(tipoDocAntecedente) : null);
            rcn.setNumCertificadoNacidoVivo(numCertificadoNacido);

            //padre
            rcn.setClaseDocIdentidadPadre(claseDocPadre != null ? new ClaseDoc(claseDocPadre) : null);
            rcn.setNumeroDocIdentidadPadre(numDocPadre);
            rcn.setPrimerNombrePadre(nombre1Padre != null ? nombre1Padre.toUpperCase().trim() : nombre1Padre);
            rcn.setSegundoNombrePadre(nombre2Padre != null ? nombre2Padre.toUpperCase().trim() : nombre2Padre);
            rcn.setPrimerApellidoPadre(apellido1Padre != null ? apellido1Padre.toUpperCase().trim() : apellido1Padre);
            rcn.setSegundoApellidoPadre(apellido2Padre != null ? apellido2Padre.toUpperCase().trim() : apellido2Padre);

            rcn.setPrimeraNacionalidadPadre(paisPrimeraNacionalidadPadre != null && paisPrimeraNacionalidadPadre.matches("\\d+")
                    ? new Pais(Integer.parseInt(paisPrimeraNacionalidadPadre)) : null);

            rcn.setSegundaNacionalidadPadre(paisSegundaNacionalidadPadre != null && paisSegundaNacionalidadPadre.matches("\\d+")
                    ? new Pais(Integer.parseInt(paisSegundaNacionalidadPadre)) : null);

            //madre
            rcn.setClaseDocIdentidadMadre(claseDocMadre != null ? new ClaseDoc(claseDocMadre) : null);
            rcn.setNumDocIdentidadMadre(numDocMadre);
            rcn.setPrimerNombreMadre(nombre1Madre != null ? nombre1Madre.toUpperCase().trim() : nombre1Madre);
            rcn.setSegundoNombreMadre(nombre2Madre != null ? nombre2Madre.toUpperCase().trim() : nombre2Madre);
            rcn.setPrimerApellidoMadre(apellido1Madre != null ? apellido1Madre.toUpperCase().trim() : apellido1Madre);
            rcn.setParticulaMadre(particulaMadre != null ? particulaMadre.toUpperCase().trim() : particulaMadre);
            rcn.setSegundoApellidoMadre(apellido2Madre != null ? apellido2Madre.toUpperCase().trim() : apellido2Madre);

            rcn.setPrimeraNacionalidadMadre(paisPrimeraNacionalidadMadre != null && paisPrimeraNacionalidadMadre.matches("\\d+")
                    ? new Pais(Integer.parseInt(paisPrimeraNacionalidadMadre)) : null);

            rcn.setSegundaNacionalidadMadre(paisSegundaNacionalidadMadre != null && paisSegundaNacionalidadMadre.matches("\\d+")
                    ? new Pais(Integer.parseInt(paisSegundaNacionalidadMadre)) : null);

            JpaGenericController<Pais> dao = new JpaGenericController<Pais>(Pais.class);
            Pais pais = dao.find("Pais.findByTieneDpto", new String[]{"tieneDpto"}, Boolean.TRUE);

            if (CEDULA_DE_CIUDADANIA.trim().equalsIgnoreCase(rcn.getClaseDocIdentidadMadre().getClaseDoc().trim())) {
                rcn.setPrimeraNacionalidadMadre(pais);
            }

            if (CEDULA_DE_CIUDADANIA.trim().equalsIgnoreCase(rcn.getClaseDocIdentidadPadre().getClaseDoc().trim())) {
                rcn.setPrimeraNacionalidadPadre(pais);
            }

            //Declarante
            rcn.setTipoDeclarante(tipoDeclarante != null && !tipoDeclarante.isEmpty() ? tipoDeclarante.charAt(0) : null);

            rcn.setTipoDeclaranteJuridico(tipoDeclaranteJuridico != null
                    ? new TipoDeclaranteJuridico(tipoDeclaranteJuridico) : null);

            rcn.setClaseDocIdentidadDeclarante(claseDocDeclarante != null ? new ClaseDoc(claseDocDeclarante) : null);
            rcn.setNumDocIdentidadDeclarante(numDocDeclarante);
            rcn.setPrimerNombreDeclarante(nombre1Declarante != null ? nombre1Declarante.toUpperCase().trim() : nombre1Declarante);
            rcn.setSegundoNombreDeclarante(nombre2Declarante != null ? nombre2Declarante.toUpperCase().trim() : nombre2Declarante);
            rcn.setPrimerApellidoDeclarante(apellido1Declarante != null ? apellido1Declarante.toUpperCase().trim() : apellido1Declarante);
            rcn.setParticulaDeclarante(particulaDeclarante != null ? particulaDeclarante.toUpperCase().trim() : particulaDeclarante);
            rcn.setSegundoApellidoDeclarante(apellido2Declarante != null ? apellido2Declarante.toUpperCase().trim() : apellido2Declarante);

            //testigo 1
            rcn.setClaseDocIdentidadTestigo1(claseDocTestigo1 != null ? new ClaseDoc(claseDocTestigo1) : null);
            rcn.setNumDocIdentidadTestigo1(numDocTestigo1);
            rcn.setPrimerApellidoTestigo1(apellido1Testigo1 != null ? apellido1Testigo1.toUpperCase().trim() : apellido1Testigo1);
            rcn.setSegundoApellidoTestigo1(apellido2Testigo1 != null ? apellido2Testigo1.toUpperCase().trim() : apellido2Testigo1);
            rcn.setPrimerNombreTestigo1(nombre1Testigo1 != null ? nombre1Testigo1.toUpperCase().trim() : nombre1Testigo1);
            rcn.setSegundoNombreTestigo1(nombre2Testigo1 != null ? nombre2Testigo1.toUpperCase().trim() : nombre2Testigo1);
            rcn.setParticulaTestigo1(particulaTestigo1 != null ? particulaTestigo1.toUpperCase().trim() : particulaTestigo1);

            //testigo 2
            rcn.setClaseDocIdentidadTestigo2(claseDocTestigo2 != null ? new ClaseDoc(claseDocTestigo2) : null);
            rcn.setNumDocIdentidadTestigo2(numDocTestigo2);
            rcn.setPrimerApellidoTestigo2(apellido1Testigo2 != null ? apellido1Testigo2.toUpperCase().trim() : apellido1Testigo2);
            rcn.setSegundoApellidoTestigo2(apellido2Testigo2 != null ? apellido2Testigo2.toUpperCase().trim() : apellido2Testigo2);
            rcn.setPrimerNombreTestigo2(nombre1Testigo2 != null ? nombre1Testigo2.toUpperCase().trim() : nombre1Testigo2);
            rcn.setSegundoNombreTestigo2(nombre2Testigo2 != null ? nombre2Testigo2.toUpperCase().trim() : nombre2Testigo2);
            rcn.setParticulaTestigo2(particulaTestigo2 != null ? particulaTestigo2.toUpperCase().trim() : particulaTestigo2);

            // Notas
            /*if (numNotas != null && numNotas.matches("\\d+")) {
             notas = new StringBuilder();
             int num = Integer.parseInt(numNotas);
             String sep = Character.toString((char) 124);
             String fechaNota = DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYYMMDD);
                
             for (int i = 0; i < num; i++) {
             if (request.getParameter("nota" + i) != null && !request.getParameter("nota" + i).isEmpty()) {
             notas.append(!notas.toString().isEmpty() ? sep : "");
                        
             notas.append(fechaNota).append("=").append(request.getParameter("nota" + i));
             notas.append("=").append(request.getParameter("notaDescripcion" + i));
             }
             }
             }*/
            List<Notas> listadoNotas = new ArrayList<Notas>();

            Notas n;
            if (numNotas != null && numNotas.matches("\\d+")) {
                int num = Integer.parseInt(numNotas);

                for (int i = 0; i < num; i++) {
                    if (request.getParameter("nota" + i) != null && !request.getParameter("nota" + i).isEmpty()) {
                        n = new Notas();
                        n.setCodNota(Integer.parseInt(request.getParameter("nota" + i)));
                        n.setDescripcionUsuario(request.getParameter("notaDescripcion" + i));
                        n.setTieneFirma(true);

                        listadoNotas.add(n);
                    }
                }
            }

            if (!descDocAntecedente.isEmpty()) {
                n = new Notas();
                n.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO")));
                n.setDescripcionUsuario(tipoDocAntecedente + " - " + descDocAntecedente);
                n.setTieneFirma(true);
                listadoNotas.add(n);
            }

            if (tipoDeclarante.equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO")) && !descDeclarante.equals("")) {
                n = new Notas();
                n.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO")));
                n.setDescripcionUsuario(tipoDeclaranteJuridico + " - " + descDeclarante);
                n.setTieneFirma(true);
                listadoNotas.add(n);
            }

            rcn.setNotas(NotaParser.notaToString(listadoNotas));
            rcn.setNotasIRG(NotaParser.notaToStringIRG(listadoNotas));

            //Reconocimiento Paterno
            rcn.setReconocimientoPaterno(reconocimientoPaterno != null && !reconocimientoPaterno.isEmpty()
                    ? reconocimientoPaterno.charAt(0) : null);
            rcn.setFuncionarioReconocimiento(funcionarioReconocimiento);

            //Generales
            rcn.setNombreFuncionarioAutoriza(funcionarioAutoriza);
            rcn.setFechaInscripcion(fechaInscripcion != null && !fechaInscripcion.isEmpty()
                    ? DateOperations.getFecha(fechaInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY)
                    : null);

            if (oficinaAutoriza != null && !oficinaAutoriza.equals("")) {
                Oficina OfAturiza = null;
                JpaGenericController<Oficina> daoOficinaAu = new JpaGenericController<Oficina>(Oficina.class);
                OfAturiza = daoOficinaAu.find("Oficina.findByCodOficina", new String[]{"codOficina"}, oficinaAutoriza);
                rcn.setCodOficinaAutoriza(OfAturiza);
            } else {
                rcn.setCodOficinaAutoriza(null);
            }

            String ipAddress = request.getHeader("X-FORWARDED-FOR");

            if (ipAddress == null) {
                ipAddress = request.getRemoteAddr();
            }

            rcn.setIpUsuario(ipAddress);
            rcn.setUsuario(sesion.getAttribute("login").toString());

            //Se optiene el tipo de evento rcx.
            JpaGenericController<FormularioValidaciones> daoFormulario
                    = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class, JpaGenericController.SRCW);
            FormularioValidaciones frm
                    = daoFormulario.find("FormularioValidaciones.findByFormularioDatos",
                            new String[]{"idItem", "dato", "campo"},
                            Integer.parseInt(item),
                            "VL-2", "grabar");

            rcn.setEstadoProceso(new Estados(frm.getContenido()));
            rcn.setTipoEventoRCx(frm.getIdFormularioEvento().getTipoEventoRCx());

            //Control usado para realizar la validación.
          //  grabado = control.grabarRegistroRCN(rcn, Integer.parseInt(item), sesion);
            grabado = control.grabarRegistroRCN(rcn, Integer.parseInt(item), null);
            mensaje = control.getMsgResultado();

            if (grabado) {

                generarLibVarios = iniciarLibroVarios(rcn, request, response);
                if (generarLibVarios) {
                    return;
                }

                sesion.setAttribute("eRCN_IP_val", "B");
                sesion.setAttribute("eRCNImprimirBorrador", true);
                sesion.setAttribute("e_RCN_IB", rcn);

                ResourceBundle mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
                mensaje = mensajes.getString("grabado.ok");
            }
        } catch (Exception e) {
            ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
            mensaje = mensajesError.getString("msg.error.grabacion") + " " + e.getMessage();

            Logger.getLogger(ServletExpRCN.class.getName()).log(Level.SEVERE, "prepararDatos", e);
        } finally {
            if (!generarLibVarios) {
                redireccion = "expedirrcn.jsp?modulo=%s&item=%s";

                link = String.format(redireccion,
                        URLEncoder.encode(modulo, charset),
                        URLEncoder.encode(item, charset));

                sesion.setAttribute("operacion", OperationTypeRcn.IMPRIMIR_BORRADOR.getOpertion());
                sesion.setAttribute("mensaje", mensaje);
                sesion.setAttribute("pedirParticula", pedirParticula);
                sesion.removeAttribute("particulaInscrito");

                if (grabarParticula != null) {
                    sesion.setAttribute("grabarParticula", grabarParticula);
                }

                sesion.setAttribute("fechaactual", DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY));
                sesion.setAttribute("fechaNacimiento", rcn.getFechaNacimientoInscrito() != null
                        ? DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), DateOperations.DATE_FORMAT_DD_MM_YYYY)
                        : "");

                VCAni controlAni = new VCAni();
                VCClaseDoc controlClase = new VCClaseDoc();
                VCRCGeneral controlGeneral = new VCRCGeneral();

                sesion.setAttribute("nafsEditable", !CEDULA_DE_CIUDADANIA.equals(claseDocNacimiento));
                sesion.setAttribute("horaActual", DateOperations.getFechaActual(DateOperations.TIME_FORMAT_HH_MM));

                sesion.setAttribute("clasesDoc", controlClase.getClaseDocFormulario(item, new String[]{"", "", "", "", "", ""}, request));
                sesion.setAttribute("listaParticulas", controlAni.getParticulaFormulario(currentLocale));
                sesion.setAttribute("grupoSanguineo", controlGeneral.getGruposSanguineos());
                sesion.setAttribute("filiacion", controlGeneral.getTipoFiliacion());
                sesion.setAttribute("bloques", controlGeneral.getBloquesPresentarFormulario(item, "2"));
                sesion.setAttribute("listaNotas", controlGeneral.getNotasFormulario(item));
                sesion.setAttribute("denunciantes", controlGeneral.getDeclarantesJuridicos(item));

                sesion.setAttribute("fechaNacimiento", rcn != null && rcn.getFechaNacimientoInscrito() != null
                        ? DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "");
                sesion.setAttribute("expRcn", rcn);
                sesion.setAttribute("horaNacimiento", horaNacimiento);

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
    private Boolean iniciarLibroVarios(Rcn registro, HttpServletRequest request, final HttpServletResponse response) {
        Boolean generarLibro = false;

        //verificar si el registro tiene libro de varios
        List<Notas> listadoNotas = new ArrayList<Notas>();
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
        sesion.setAttribute("libroVariosTipoRegistro", PropertyGetter.getConfigProperty("TIPO_REGISTRO_NACIMIENTO"));
        sesion.setAttribute("libroVariosRegistro", registro.getIdRCN());

        //cambiar el estado del registro
        JpaGenericController<Rcn> jpaRcn = new JpaGenericController<Rcn>(Rcn.class);
        registro.setEstadoProceso(new Estados(PropertyGetter.getConfigProperty("ESTADO_PENDIENTE")));

        try {
            jpaRcn.edit(registro);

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
     * Genera el borrador de impresión del registro civil de nacimiento
     * expedido.</p>
     *
     * @param request peticion
     * @param response servlet response
     * @throws IOException if an I/O error occurs
     */
    private void imprimirBorrador(HttpServletRequest request, final HttpServletResponse response) throws IOException {
        Locale currentLocale;

        if (request.getSession(true).getAttribute("language") != null && !request.getSession(true).getAttribute("language").toString().isEmpty()) {
            currentLocale = new Locale(request.getSession(true).getAttribute("language").toString());
        } else {
            currentLocale = new Locale("ES");
        }

        ResourceBundle mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
        MessageFormat formatter = new MessageFormat("", currentLocale);

        String modulo = request.getParameter("modulo");
        String item = request.getParameter("item");

        HttpSession sesion = request.getSession(true);
        Rcn r = (Rcn) sesion.getAttribute("e_RCN_IB");

        //Validar si el registro requiere acta complementaria
        String acta = request.getParameter("grabarActaComplementaria");

        if (acta.equals("1")) {
            limpiarSesion(sesion);
            sesion.setAttribute("grabarActaComplementaria", r.getIdRCN());
            String charset = "iso-8859-1";
            String redireccion = "actaComplementaria.xhtml"
                    + "?modulo=%s"
                    + "&item=%s";

            String link = String.format(redireccion,
                    URLEncoder.encode(modulo, charset),
                    URLEncoder.encode(item, charset));

            response.sendRedirect(response.encodeRedirectURL(link));
            return;
        }

        String mensaje = "";

        try {

            //Se busca el registro al cual se imprimira para optener las notas.
            if (r == null) {
                Object[] argumentosMensaje = {mensajes.getString("impresion.error.impresion.sindatos")};
                formatter.applyPattern(mensajes.getString("impresion.error.impresion.rcx"));
                mensaje = formatter.format(argumentosMensaje);
            } else {
                sesion.setAttribute("impresionBorradorTipoRC", Rcn.class.getSimpleName().toUpperCase());
                sesion.setAttribute("impresionBorradorRC", r.getIdRCN());
            }
        } catch (Exception e) {
            sesion.setAttribute("eRCNImprimirBorrador", true);

            Object[] argumentosMensaje = {e.getMessage()};
            formatter.applyPattern(mensajes.getString("impresion.error.impresion"));
            mensaje = formatter.format(argumentosMensaje);

            Logger.getLogger(ServletExpRCN.class.getName()).log(Level.SEVERE, "Imprimir borrador RCN", e);
        } finally {

            limpiarSesion(sesion);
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

            response.sendRedirect(response.encodeRedirectURL(link));
        }
    }

    private void limpiarSesion(HttpSession sesion) {
        sesion.removeAttribute("e_RCN_IB");
        sesion.removeAttribute("eRCNImprimirBorrador");

        sesion.removeAttribute("grabarParticula");
        sesion.removeAttribute("particulaInscrito");
        sesion.removeAttribute("pedirParticula");
        sesion.removeAttribute("fechaactual");
        sesion.removeAttribute("fechaNacimiento");
        sesion.removeAttribute("nafsEditable");
        sesion.removeAttribute("horaActual");

        sesion.removeAttribute("clasesDoc");
        sesion.removeAttribute("listaParticulas");
        sesion.removeAttribute("grupoSanguineo");
        sesion.removeAttribute("filiacion");
        sesion.removeAttribute("bloques");
        sesion.removeAttribute("listaNotas");
        sesion.removeAttribute("denunciantes");

        sesion.removeAttribute("fechaNacimiento");
        sesion.removeAttribute("expRcn");
        sesion.removeAttribute("expRcnValidado");
    }

    /**
     * <p>
     * Genera el Borrador a partir del objeto rcn, el borrador se muestra en el
     * navegador </p>
     *
     * @param request
     * @param response
     * @throws ServletException
     * @throws IOException
     */
    private void previsualizarBorrador(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            System.out.println("[previsualizarBorrador] - Entrando Metetodo");

            String redireccion = "expedirrcn.jsp?modulo=%s&item=%s";
            String link = "";
            String charset = "iso-8859-1";
            HttpSession session = request.getSession(true);

            String modulo = request.getParameter("modulo");
            String item = request.getParameter("item");

            Locale currentLocale;
            if (session.getAttribute("language") != null && !session.getAttribute("language").toString().isEmpty()) {
                currentLocale = new Locale(request.getSession(true).getAttribute("language").toString());
            } else {
                currentLocale = new Locale("ES");
            }

            Rcn rcn = buildRCNData(request, response, session, currentLocale);
            session.setAttribute("expRcn", rcn);
                 
            //Crear el mapa de parametros
            Map<String, Object> parameters;
            parameters = loadParametersReport(rcn, currentLocale, session);

            //Buqueda de Ruta del Jasper
            ServletContext servletContext = getServletContext();
            String contextPathRpt = servletContext.getRealPath("/rpt");
            String outPathPdf = contextPathRpt.concat("/preview" + File.separator);

            //Creando ruta para los pdf de previsualizacion
            File folder = new File(outPathPdf);
            if (folder.exists() == false) {
                folder.mkdir();
            }

            String reportName = "BorradorRCN_PREG.jasper";

            System.out.println("contextPath = " + contextPathRpt);

            String outFileName = "BorradorRCN_PREG_".concat(String.valueOf(ThreadLocalRandom.current().nextInt(1, 10000)));
            if (GenericPrinterManger.generatePDF(parameters, contextPathRpt, outPathPdf, reportName, outFileName, Boolean.FALSE)) {
                session.setAttribute("generatedReport", true);
                String relativePath = "rpt/preview/".concat(outFileName).concat(".pdf");
                System.out.println("relativePath = " + relativePath);
                session.setAttribute("nameFileExport", relativePath);

                link = String.format(redireccion,
                        URLEncoder.encode(modulo, charset),
                        URLEncoder.encode(item, charset));

                response.sendRedirect(response.encodeRedirectURL(link));
            }

        } catch (UnsupportedEncodingException ex) {
            Logger.getLogger(ServletExpRCN.class.getName()).log(Level.SEVERE, null, ex);
        }

    }

    /**
     * Carga en un mapa los parametros requeridos para generar el borrador
     *
     * @param rcn
     * @param currentLocale
     * @param session
     * @return
     */
    private Map<String, Object> loadParametersReport(Rcn rcn, Locale currentLocale, HttpSession session) {

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("codOficina", rcn.getCodOficina().getCodOficina());
        parameters.put("codOficinaP1", rcn.getCodOficina().getCodOficina().substring(0, 1));
        parameters.put("codOficinaP2", rcn.getCodOficina().getCodOficina().substring(1, 2));
        parameters.put("codOficinaP3", rcn.getCodOficina().getCodOficina().substring(2, 3));
        parameters.put("NombreOficina", rcn.getCodOficina().getDescripcion());
        parameters.put("tipoOficina", rcn.getCodOficina().getTipoOficina().getTipoOficina());
        parameters.put("PaisOficina", rcn.getCodOficina().getPais().getDescripcion());
        parameters.put("codDptoOficina", rcn.getCodOficina().getDepto().getCodDepto().intValue());
        parameters.put("DptoOficina", rcn.getCodOficina().getDepto().getDescripcion());
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
        Mpio m = daoMpio.find("Mpio.findByLugar",
                new String[]{"pais", "depto", "mpio"},
                rcn.getCodOficina().getPais(),
                rcn.getCodOficina().getDepto(),
                rcn.getCodOficina().getMpio());
        String descmpio = m != null ? m.getDescripcion() : "";
        parameters.put("MpioOficina", descmpio);
        parameters.put("SERIAL", rcn.getSerial());
        parameters.put("fechaInscripcion", rcn.getFechaInscripcion());
        parameters.put("annoInscripcion", DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "yyyy"));
        long mesInscrip = Long.parseLong(DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "MM"));
        mesInscrip = (mesInscrip > 9) ? mesInscrip : mesInscrip % 10;
        parameters.put("mesInscripcion", mesInscrip);
        int diaInscrip = Integer.parseInt(DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), "dd"));
        diaInscrip = (diaInscrip > 9) ? diaInscrip : diaInscrip % 10;
        parameters.put("diaInscripcion", String.valueOf(diaInscrip));
        parameters.put("claseDocIdentidadInscrito", (rcn.getClaseDocIdentidadInscrito() != null) ? rcn.getClaseDocIdentidadInscrito().getClaseDoc() : "");
        if (rcn.getClaseDocIdentidadInscrito() != null) {
            if (rcn.getClaseDocIdentidadInscrito().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)) {
                parameters.put("numeroDocIdentidadInscrito", rcn.getNumeroDocIdentidadInscrito());
            } else {
                parameters.put("numeroDocIdentidadInscrito", "");
            }
        } else {
            parameters.put("numeroDocIdentidadInscrito", rcn.getNumeroDocIdentidadInscrito());
        }
        parameters.put("primerApellidoInscrito", rcn.getPrimerApellidoInscrito());

        Particula particula = new Particula();
        JpaGenericController<Particula> particulaDao = new JpaGenericController<>(Particula.class);
        particula = particulaDao.find("Particula.findByPARId", new String[]{"pARId"}, Integer.parseInt(rcn.getParticulaInscrito()));
        parameters.put("particulaInscrito", (particula.getPARId() > 0) ? particula.getPARDescr() : "");

        parameters.put("segundoApellidoInscrito", rcn.getSegundoApellidoInscrito());
        parameters.put("primerNombreInscrito", rcn.getPrimerNombreInscrito());
        parameters.put("segundoNombreInscrito", rcn.getSegundoNombreInscrito());
        parameters.put("sexo", rcn.getSexo().getCodSexo());
        parameters.put("sexoDescripcion", rcn.getSexo().getDescripcion());
        parameters.put("codGrupoSang", rcn.getGrupoSang().getGrupoSangPK().getGrupoSang());
        parameters.put("factorRh", rcn.getGrupoSang().getGrupoSangPK().getFactorRh());
        parameters.put("annoNacimiento", DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "yyyy"));
        long mesNac = Long.parseLong(DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "MM"));
        mesNac = (mesNac > 9) ? mesNac : mesNac % 10;
        parameters.put("mesNacimiento", mesNac);
        int diaNac = Integer.parseInt(DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), "dd"));
        diaNac = (diaNac > 9) ? diaNac : diaNac % 10;
        parameters.put("diaNacimiento", String.valueOf(diaNac));
        parameters.put("paisNacimiento", rcn.getPaisNacimientoInscrito().getDescripcion());
        parameters.put("codDptoNacimiento", rcn.getDeptoNacimientoInscrito().getCodDepto().intValue());
        parameters.put("deptoNacimiento", rcn.getDeptoNacimientoInscrito().getDescripcion());
        parameters.put("mpioNacimiento", rcn.getMpioNacimientoInscrito().getDescripcion());
        parameters.put("codCorregNacimiento", (rcn.getCorregNacimientoInscrito() != null) ? rcn.getCorregNacimientoInscrito().getCodCorreg() : "");
        parameters.put("corregNacimiento", (rcn.getCorregNacimientoInscrito() != null) ? rcn.getCorregNacimientoInscrito().getDescripcion() : "");
        parameters.put("claseDocIdentidadMadre", rcn.getClaseDocIdentidadMadre().getClaseDoc());
        parameters.put("numDocIdentidadMadre", rcn.getNumDocIdentidadMadre());
        parameters.put("primerApellidoMadre", rcn.getPrimerApellidoMadre());

        particula = new Particula();
        particulaDao = new JpaGenericController<>(Particula.class);
        particula = particulaDao.find("Particula.findByPARId", new String[]{"pARId"}, Integer.parseInt(rcn.getParticulaMadre()));
        parameters.put("particulaMadre", (particula.getPARId() > 0) ? particula.getPARDescr() : "");

        parameters.put("segundoApellidoMadre", rcn.getSegundoApellidoMadre());
        parameters.put("primerNombreMadre", rcn.getPrimerNombreMadre());
        parameters.put("segundoNombreMadre", rcn.getSegundoNombreMadre());
        parameters.put("claseDocIdentidadPadre", rcn.getClaseDocIdentidadPadre().getClaseDoc());
        parameters.put("numeroDocIdentidadPadre", rcn.getNumeroDocIdentidadPadre());
        parameters.put("primerApellidoPadre", rcn.getPrimerApellidoPadre());
        parameters.put("segundoApellidoPadre", rcn.getSegundoApellidoPadre());
        parameters.put("primerNombrePadre", rcn.getPrimerNombrePadre());
        parameters.put("segundoNombrePadre", rcn.getSegundoNombrePadre());
        parameters.put("tipoDeclarante", rcn.getTipoDeclarante());
        parameters.put("tipoDeclaranteJuridico", (rcn.getTipoDeclaranteJuridico() != null) ? rcn.getTipoDeclaranteJuridico().getDescripcion() : null);
        parameters.put("claseDocIdentidadDeclarante", (rcn.getClaseDocIdentidadDeclarante() != null) ? rcn.getClaseDocIdentidadDeclarante().getClaseDoc() : "");
        parameters.put("numDocIdentidadDeclarante", rcn.getNumDocIdentidadDeclarante());
        parameters.put("primerApellidoDeclarante", rcn.getPrimerApellidoDeclarante());

        if (!Utilidades.isEmptyOrNullable(rcn.getParticulaDeclarante())) {
            particulaDao = new JpaGenericController<>(Particula.class);
            particula = particulaDao.find("Particula.findByPARId", new String[]{"pARId"}, Integer.parseInt(rcn.getParticulaDeclarante()));
            parameters.put("particulaDeclarante", (particula.getPARId() > 0) ? particula.getPARDescr() : "");
        } else {
            parameters.put("particulaDeclarante", "");
        }

        parameters.put("segundoApellidoDeclarante", rcn.getSegundoApellidoDeclarante());
        parameters.put("primerNombreDeclarante", rcn.getPrimerNombreDeclarante());
        parameters.put("segundoNombreDeclarante", rcn.getSegundoNombreDeclarante());
        parameters.put("claseDocIdentidadTestigo1", (rcn.getClaseDocIdentidadTestigo1() != null) ? rcn.getClaseDocIdentidadTestigo1().getClaseDoc() : "");
        parameters.put("numDocIdentidadTestigo1", rcn.getNumDocIdentidadTestigo1());
        parameters.put("primerApellidoTestigo1", rcn.getPrimerApellidoTestigo1());

        if (!Utilidades.isEmptyOrNullable(rcn.getParticulaTestigo1())) {
            particulaDao = new JpaGenericController<>(Particula.class);
            particula = particulaDao.find("Particula.findByPARId", new String[]{"pARId"}, Integer.parseInt(rcn.getParticulaTestigo1()));
            parameters.put("particulaTestigo1", (particula.getPARId() > 0) ? particula.getPARDescr() : "");
        } else {
            parameters.put("particulaTestigo1", "");
        }

        parameters.put("segundoApellidoTestigo1", rcn.getSegundoApellidoTestigo1());
        parameters.put("primerNombreTestigo1", rcn.getPrimerNombreTestigo1());
        parameters.put("segundoNombreTestigo1", rcn.getSegundoNombreTestigo1());
        parameters.put("claseDocIdentidadTestigo2", (rcn.getClaseDocIdentidadTestigo2() != null) ? rcn.getClaseDocIdentidadTestigo2().getClaseDoc() : "");
        parameters.put("numDocIdentidadTestigo2", rcn.getNumDocIdentidadTestigo2());
        parameters.put("primerApellidoTestigo2", rcn.getPrimerApellidoTestigo2());

        if (!Utilidades.isEmptyOrNullable(rcn.getParticulaTestigo2())) {
            particulaDao = new JpaGenericController<>(Particula.class);
            particula = particulaDao.find("Particula.findByPARId", new String[]{"pARId"}, Integer.parseInt(rcn.getParticulaTestigo2()));
            parameters.put("particulaTestigo2", (particula.getPARId() > 0) ? particula.getPARDescr() : "");
        } else {
            parameters.put("particulaTestigo2", "");
        }

        parameters.put("segundoApellidoTestigo2", rcn.getSegundoApellidoTestigo2());
        parameters.put("primerNombreTestigo2", rcn.getPrimerNombreTestigo2());
        parameters.put("segundoNombreTestigo2", rcn.getSegundoNombreTestigo2());
        parameters.put("primeraNacionalidadMadre", (rcn.getPrimeraNacionalidadMadre() != null)
                ? rcn.getPrimeraNacionalidadMadre().getDescripcion() : "");
        parameters.put("primeraNacionalidadPadre", (rcn.getPrimeraNacionalidadPadre() != null)
                ? rcn.getPrimeraNacionalidadPadre().getDescripcion() : "");
        parameters.put("tipoDocAntecedente", rcn.getTipoDocAntecedente().getDescripcion());
        parameters.put("numCertificadoNacidoVivo", rcn.getNumCertificadoNacidoVivo());
        parameters.put("reconocimientoPaterno", rcn.getReconocimientoPaterno().toString());
        parameters.put("funcionarioReconocimiento", rcn.getFuncionarioReconocimiento());
        parameters.put("nombreFuncionarioAutoriza", rcn.getNombreFuncionarioAutoriza());

        if (!Utilidades.isEmptyOrNullable(rcn.getNotas())) {
            List<Notas> notas = NotaParser.stringToNotas(rcn.getNotas());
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

            // Notas que se mostraran en el reporte
            String cadenaNotas = NotaParser.obtenerNotasString(notas);
            aReemplazar.put(mensajes.getString("rercd.label.otrocom"), "OTRO");
            aReemplazar.put(mensajes.getString("rercd.label.otrmotre"), "OTRO MR");
            String notasString = NotaParser.reemplazarDescripcionNotas(cadenaNotas, aReemplazar);
            parameters.put("NOTAS_STRING", notasString);
            System.out.println("NOTAS: " + notasString);
            System.out.println("Notas length: " + notasString.length());
            session.setAttribute("sizeNota", notasString.length());

        } else {
            parameters.put("NOTAS_STRING", "");
        }

        parameters.put("notas", rcn.getNotas());
        parameters.put("cantNotas", Utilidades.isEmptyOrNullable(rcn.getNotas()) ? new Long(0) : Long.valueOf(NotaParser.stringToNotas(rcn.getNotas()).size()));
        parameters.put("tipoEventoRCx", rcn.getTipoEventoRCx().getDescripcion());
        parameters.put("estadoProceso", rcn.getEstadoProceso().getDescripcion());
        parameters.put("fechaNacimientoInscritoINV", "");
        parameters.put("fechaInscripcionINV", "");
  Iterator iterator = parameters.keySet().iterator();

        while (iterator.hasNext()) {
            String key = iterator.next().toString();
            String value = ".";
            try {
                value = parameters.get(key).toString();
            } catch (Exception e) {
            }
            System.out.println(key + " ..= " + value);
        }
        return parameters;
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
        verificarPeticionRCN(request, response);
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
        verificarPeticionRCN(request, response);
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
