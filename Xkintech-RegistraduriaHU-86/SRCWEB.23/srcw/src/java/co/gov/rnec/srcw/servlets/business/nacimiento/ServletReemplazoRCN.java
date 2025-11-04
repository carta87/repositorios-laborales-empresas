/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.servlets.business.nacimiento;

import co.gov.rnec.srcw.business.impresion.GenericPrinterManger;
import co.gov.rnec.srcw.business.nacimiento.CtrlReemplazoRCN;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.Firmahuelladigital;
import co.gov.rnec.srcw.model.FormularioValidaciones;
import co.gov.rnec.srcw.model.GrupoSang;
import co.gov.rnec.srcw.model.GrupoSangPK;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Parametro;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.TipoFiliacion;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import co.gov.rnec.srcw.utilities.NotasUtilities;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import co.gov.rnec.srcw.utilities.Utilidades;
import co.gov.rnec.srcw.view.logistica.VCAni;
import co.gov.rnec.srcw.view.logistica.VCRCGeneral;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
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
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * <p>
 * Servlet de control para el proceso de reemplazo de serial de un RCN.
 * <br>
 * Fecha de Creación: 18/06/2013
 * </p>
 *
 * @author Leonardo Reyes - IDSYSTEM
 */
public class ServletReemplazoRCN extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * <p>
     * Modificado: incluir validación cuando el motivo de reemplazo es
     * reconocimiento paterno o materno.</p>
     * <p>
     * Autor: Leonardo Herrera Rojas</p>
     * <p>
     * Fecha: 10-04-2015</p>
     *
     * <p>
     * Modificado: Se agregó la limpieza de los datos del documento antecedente
     * y del declarante.</p>
     * <p>
     * Leonardo Reyes - 28-05-2015</p>
     * 
     * <p>
     * Modificado: consultar el parámetro que indique si la opción de
     * intercambiar apellidos está habilitada o no.</p>
     * <p>
     * Leonardo Herrera Rojas - 01-10-2019</p>
     * 
     * <p>
     * Modificado: validar una nueva etapa en el proceso para la presentación de
     * la vista previa del registro civil.</p>
     * <p>
     * Leonardo Herrera Rojas - 18-10-2019</p>
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void verificarPeticionReemplazoRCN(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=iso-8859-1");

        Locale currentLocale = new Locale("ES");
        CtrlReemplazoRCN controlReemplazo;

        String redireccion = "validarreemplazorcn.jsp";
        String link = "";
        String charset = "iso-8859-1";

        String modulo = request.getParameter("modulo");
        String item = request.getParameter("item");
        SircRCNNuip respuestaWebService=null;
        
        boolean redirigir = true;

        try {
            HttpSession sesion = request.getSession(true);
            
            if (sesion.getAttribute("language") != null && !sesion.getAttribute("language").toString().isEmpty()) {
                currentLocale = new Locale(sesion.getAttribute("language").toString());
            }

            String particulaBase = (String) sesion.getAttribute("particula-sv");

            Oficina o = (Oficina) sesion.getAttribute("oficina");
            String usuario = (String) sesion.getAttribute("login");

            controlReemplazo = new CtrlReemplazoRCN(currentLocale, particulaBase, o, usuario);

            String operacion = request.getParameter("operacionRRCN");

            if (operacion != null && operacion.equals("G")) {
                redirigir = false;
                prepararDatosReemplazoRCN(request, response);
            } else if (operacion != null && operacion.equals("B")) {
                 redirigir = false;
                imprimirBorrador(request, response);
            } else if (operacion != null && operacion.equals("CN")) {
                redirigir = false;
                previsualizarBorrador(request, response);
            } else {
                if (operacion == null || !operacion.equals("V")) {
                    controlReemplazo.cancelarReemplazo(sesion);
                }

                sesion.removeAttribute("generatedReport");
                sesion.removeAttribute("nameFileExport");
                
                boolean error = false;

                String serial = request.getParameter("serial");
                String fchInscripcion = request.getParameter("fechaInscripcion") != null
                        ? request.getParameter("fechaInscripcion")
                        : request.getParameter("fechaInscripcionH");

                String docAntecedente = request.getParameter("docAntecedente");
                String descDocAntecedente = request.getParameter("descDocAntecedente");
                sesion.setAttribute("descDocAntecedente", descDocAntecedente);
                sesion.setAttribute("Antecedente", docAntecedente);

                List<Notas> motivos = new ArrayList<>();

                /*
                 * Se valida que se tenga la información requerida.
                 */
                if (serial == null || serial.isEmpty()) {
                    error = true;
                    sesion.setAttribute("faltaSerialRRCN", true);
                }

                if (fchInscripcion == null || fchInscripcion.isEmpty()) {
                    error = true;
                    sesion.setAttribute("faltaFechaRRCN", true);
                }

                if (operacion != null && operacion.equals("V")) {
                    if (docAntecedente == null || docAntecedente.isEmpty()) {
                        error = true;
                        sesion.setAttribute("faltaDocRRCN", true);
                    }

                    VCRCGeneral controlGeneral = new VCRCGeneral();
                    List<Notas> notas = controlGeneral.getListadoNotasFormularioDocAntecedente(item, docAntecedente);

                    // Motivos
                    if (notas != null && !notas.isEmpty()) {
                        int num = notas.size();

                        for (int i = 0; i < num; i++) {
                            if (request.getParameter("motivo" + i) != null && !request.getParameter("motivo" + i).isEmpty()) {
                                for (Notas n : notas) {
                                    if (n.getCodNota().equals(Integer.parseInt(request.getParameter("motivo" + i)))) {
                                        motivos.add(n);
                                        break;
                                    }
                                }
                            }
                        }
                    }

                    if (motivos.isEmpty()) {
                        error = true;
                        sesion.setAttribute("faltaMotivosRRCN", true);
                    }
                }

                /*
                 * Si no falta información, se procesa la petición.
                 */
                JpaGenericController<Rcn> daoRcn = new JpaGenericController<>(Rcn.class);
                boolean sircwebRegistro=false;
                boolean sircRegistro=false;
                boolean consultaBD = true;
                boolean errorEstados = false;
                String estadoProceso="";
                try{
                    Date fechaInscripcion = fchInscripcion != null && !fchInscripcion.isEmpty()
                            ? DateOperations.getFecha(fchInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY)
                            : null;
                    Rcn consulta=daoRcn.find("Rcn.findBySerialFecha", new String[]{"serial","fechaInscripcion"},serial,fechaInscripcion);
                    if(consulta!=null){
                            estadoProceso=consulta.getEstadoProceso().getDescripcion().trim();
                            sesion.setAttribute("serialAreemplazarRCN", serial);
                            sesion.setAttribute("fechaInscripcionRCN", fchInscripcion);
                            consultaBD=false;
                            sircwebRegistro=true;
                        
                    }else{
                        consultaBD=false;
                    }
                }catch(Exception errorBD){
                    consultaBD=false;
                }
                
                if(consultaBD==true){
                    
                }else{
                if (!error) {
                    Date fechaInscripcion = fchInscripcion != null && !fchInscripcion.isEmpty()
                            ? DateOperations.getFecha(fchInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY)
                            : null;

                    Object resultado = controlReemplazo.validarDatosReemplazoRCN(serial, fechaInscripcion, Integer.parseInt(item));

                    if (resultado == null) {
                        sesion.setAttribute("mensajeRRcn", controlReemplazo.getMsgResultado());

                        if (operacion == null || !operacion.equals("V")) {
                            sesion.removeAttribute("objetoRRCN");
                        }
                    } else {
                        boolean estadosValidos=true;
                        String estadoValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO");
                        String estadoAnomaloValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO");
                        String estadoValidoSRCW=PropertyGetter.getConfigProperty("ESTADO_INTERFACE_IRG");
                        String estadoReemplazadoValido =PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");
                        String estadoAnomaloReemplazadoValido =PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO");

                        if (resultado instanceof SircRCNNip) {
                            SircRCNNip sircRCNNip = (SircRCNNip) resultado;
                            if(sircRCNNip.getEstado().equals(estadoValido) || sircRCNNip.getEstado().equals(estadoAnomaloValido)
                            || sircRCNNip.getEstado().equals(estadoReemplazadoValido) || sircRCNNip.getEstado().equals(estadoAnomaloReemplazadoValido)){
                                sesion.setAttribute("serialAreemplazarRCN", serial);
                                sesion.setAttribute("fechaInscripcionRCN", fchInscripcion);
                                estadosValidos=true;
                                sircRegistro=true;
                            }
                        } else if (resultado instanceof SircRCNNuip) {
                            SircRCNNuip sircRCNNuip = (SircRCNNuip) resultado;
                            if(sircRCNNuip.getEstado().equals(estadoValido) || sircRCNNuip.getEstado().equals(estadoAnomaloValido)
                            || sircRCNNuip.getEstado().equals(estadoReemplazadoValido) || sircRCNNuip.getEstado().equals(estadoAnomaloReemplazadoValido)){                                sesion.setAttribute("serialAreemplazarRCN", serial);
                                sesion.setAttribute("fechaInscripcionRCN", fchInscripcion);
                                estadosValidos=true;
                                sircRegistro=true;
                            }
                        } else if (resultado instanceof Rcn) {
                            Rcn rcn = (Rcn) resultado;
                            estadoProceso=rcn.getEstadoProceso().getCodEstados();
                            if(!(estadoProceso.equals(estadoValidoSRCW))){
                                estadoProceso=rcn.getEstadoProceso().getDescripcion();
                                String mensajeSircWeb=PropertyGetter.getLanguegeProperty("prercn.error.estadoNoII");
                                mensajeSircWeb=mensajeSircWeb.replace("{0}", estadoProceso.trim());
                                sesion.setAttribute("mensajeRRcn", mensajeSircWeb);
                            }else{
                                sesion.setAttribute("serialAreemplazarRCN", serial);
                                sesion.setAttribute("fechaInscripcionRCN", fchInscripcion);
                                estadosValidos=true;
                                sircRegistro=true;
                            }
                        }
                        
                        if (estadosValidos) {
                            if (operacion == null || !operacion.equals("V")) {
                                VCRCGeneral controlGeneral = new VCRCGeneral();

                                sesion.setAttribute("operacionRRCNV", "V");
                                sesion.setAttribute("objetoRRCN", resultado);
                                sesion.setAttribute("notasReemplazoRCN", controlGeneral.getNotasFormulario(item));
                                sesion.setAttribute("rRcnDocAntecedentes", controlGeneral.getListadoDocAntecedentesRCx(item));
                            } else if (operacion != null && operacion.equals("V")) {
                                Object resultadoSession = sesion.getAttribute("objetoRRCN");

                                boolean iguales = true;

                                if (resultadoSession != null) {
                                    if ((resultadoSession instanceof SircRCNNip || resultadoSession instanceof SircRCNNuip)
                                            && !resultadoSession.equals(resultado)) {
                                        iguales = false;
                                    } else if (resultadoSession instanceof Rcn && !((Rcn) resultadoSession).igualSerialFechaInscripcion(resultado)) {
                                        iguales = false;
                                    }
                                }

                                if (!iguales) {
                                    error = true;

                                    ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", currentLocale);
                                    MessageFormat formatter = new MessageFormat("");
                                    formatter.setLocale(currentLocale);

                                    Object[] argumentosMensaje = {
                                        serial,
                                        fchInscripcion,
                                        ((Rcn) resultadoSession).getSerial(),
                                        ((Rcn) resultadoSession).getFechaInscripcion() != null
                                        ? DateOperations.getFechaFormateada(((Rcn) resultadoSession).getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY)
                                        : ""
                                    };

                                    formatter.applyPattern(mensajesError.getString("rrcn.val.serial.invalido"));

                                    if (resultadoSession instanceof SircRCNNip) {
                                        SircRCNNip sircRCNNip = (SircRCNNip) resultadoSession;
                                        argumentosMensaje[0] = sircRCNNip.getSerial() != null ? sircRCNNip.getSerial() : "";
                                        argumentosMensaje[1] = sircRCNNip.getFechaInscripcion() != null
                                                ? DateOperations.getFechaFormateada(sircRCNNip.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "";
                                    } else if (resultadoSession instanceof SircRCNNuip) {
                                        SircRCNNuip sircRCNNuip = (SircRCNNuip) resultadoSession;
                                        argumentosMensaje[0] = sircRCNNuip.getSerial() != null ? sircRCNNuip.getSerial() : "";
                                        argumentosMensaje[1] = sircRCNNuip.getFechaInscripcion() != null
                                                ? DateOperations.getFechaFormateada(sircRCNNuip.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "";
                                    } else if (resultadoSession instanceof Rcn) {
                                        Rcn rcn = (Rcn) resultadoSession;
                                        argumentosMensaje[0] = rcn.getSerial() != null ? rcn.getSerial() : "";
                                        argumentosMensaje[1] = rcn.getFechaInscripcion() != null
                                                ? DateOperations.getFechaFormateada(rcn.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "";
                                    }

                                    sesion.setAttribute("mensajeRRcn", formatter.format(argumentosMensaje));
                                    sesion.setAttribute("operacionRRCNV", "V");
                                } else {
                                    Rcn rcn = null;
                                    Rcn oldRcn;

                                    if (resultado instanceof Rcn) {
                                        oldRcn = (Rcn) resultado;

                                        rcn = new Rcn(oldRcn);
                                        rcn.setIdRCN(null);
                                        rcn.setEstadoProceso(null);
                                        rcn.setFechaYHoraGrabacion(null);
                                        rcn.setIpUsuario(null);
                                        rcn.setUsuario(null);

                                        sesion.setAttribute("tipoDatoRRCN", Rcn.class.getSimpleName());
                                    } else {
                                        if (resultado instanceof SircRCNNuip) {
                                            rcn = new Rcn((SircRCNNuip) resultado);

                                            sesion.setAttribute("tipoDatoRRCN", SircRCNNuip.class.getSimpleName());
                                        } else if (resultado instanceof SircRCNNip) {
                                            rcn = new Rcn((SircRCNNip) resultado);

                                            sesion.setAttribute("tipoDatoRRCN", SircRCNNip.class.getSimpleName());
                                        }

                                        rcn.setIdRCN(null);
                                        rcn.setEstadoProceso(null);
                                        rcn.setFechaYHoraGrabacion(null);
                                        rcn.setIpUsuario(null);
                                        rcn.setUsuario(null);

                                        JpaGenericController<Pais> daoPais = new JpaGenericController<>(Pais.class);
                                        JpaGenericController<Depto> daoDepto = new JpaGenericController<>(Depto.class);
                                        JpaGenericController<Mpio> daoMpio = new JpaGenericController<>(Mpio.class);
                                        JpaGenericController<Correg> daoCorreg = new JpaGenericController<>(Correg.class);

                                        if (rcn.getPrimeraNacionalidadInscrito() != null) {
                                            Pais p = daoPais.find(rcn.getPrimeraNacionalidadInscrito().getCodPais());

                                            if (p == null) {
                                                p = new Pais(rcn.getPrimeraNacionalidadInscrito().getCodPais());
                                            }

                                            rcn.setPrimeraNacionalidadInscrito(p);
                                        }
                                        if (rcn.getSegundaNacionalidadInscrito() != null) {
                                            Pais p = daoPais.find(rcn.getSegundaNacionalidadInscrito().getCodPais());

                                            if (p == null) {
                                                p = new Pais(rcn.getSegundaNacionalidadInscrito().getCodPais());
                                            }

                                            rcn.setSegundaNacionalidadInscrito(p);
                                        }

                                        if (rcn.getPrimeraNacionalidadMadre() != null) {
                                            Pais p = daoPais.find(rcn.getPrimeraNacionalidadMadre().getCodPais());

                                            if (p == null) {
                                                p = new Pais(rcn.getPrimeraNacionalidadMadre().getCodPais());
                                            }

                                            rcn.setPrimeraNacionalidadMadre(p);
                                        }
                                        if (rcn.getSegundaNacionalidadMadre() != null) {
                                            Pais p = daoPais.find(rcn.getSegundaNacionalidadMadre().getCodPais());

                                            if (p == null) {
                                                p = new Pais(rcn.getSegundaNacionalidadMadre().getCodPais());
                                            }

                                            rcn.setSegundaNacionalidadMadre(p);
                                        }

                                        if (rcn.getPrimeraNacionalidadPadre() != null) {
                                            Pais p = daoPais.find(rcn.getPrimeraNacionalidadPadre().getCodPais());

                                            if (p == null) {
                                                p = new Pais(rcn.getPrimeraNacionalidadPadre().getCodPais());
                                            }

                                            rcn.setPrimeraNacionalidadPadre(p);
                                        }
                                        if (rcn.getSegundaNacionalidadPadre() != null) {
                                            Pais p = daoPais.find(rcn.getSegundaNacionalidadPadre().getCodPais());

                                            if (p == null) {
                                                p = new Pais(rcn.getSegundaNacionalidadPadre().getCodPais());
                                            }

                                            rcn.setSegundaNacionalidadPadre(p);
                                        }

                                        if (rcn.getPaisNacimientoInscrito() != null) {
                                            Pais p = daoPais.find(rcn.getPaisNacimientoInscrito().getCodPais());

                                            if (p == null) {
                                                p = new Pais(rcn.getPaisNacimientoInscrito().getCodPais());
                                            } else if (!p.getTieneDpto()) {
                                                rcn.setDeptoNacimientoInscrito(new Depto((short) 0));
                                            }

                                            rcn.setPaisNacimientoInscrito(p);
                                        }
                                        if (rcn.getDeptoNacimientoInscrito() != null) {
                                            Depto d = daoDepto.find(rcn.getDeptoNacimientoInscrito().getCodDepto());

                                            if (d == null) {
                                                d = new Depto(rcn.getDeptoNacimientoInscrito().getCodDepto());
                                            }

                                            rcn.setDeptoNacimientoInscrito(d);
                                        }
                                        if (rcn.getMpioNacimientoInscrito() != null) {
                                            Mpio mpio = null;

                                            if (String.valueOf(rcn.getMpioNacimientoInscrito().getCodMpio()).length() > 3) {
                                                mpio = daoMpio.find(rcn.getMpioNacimientoInscrito().getCodMpio());
                                            } else {
                                                mpio = daoMpio.find("Mpio.findByLugar",
                                                        new String[]{"pais", "depto", "mpio"},
                                                        rcn.getPaisNacimientoInscrito(),
                                                        rcn.getDeptoNacimientoInscrito(),
                                                        rcn.getMpioNacimientoInscrito().getCodMpio());
                                            }

                                            if (mpio == null) {
                                                mpio = new Mpio(rcn.getMpioNacimientoInscrito().getCodMpio());
                                            }

                                            rcn.setMpioNacimientoInscrito(mpio);
                                        }
                                        if (rcn.getCorregNacimientoInscrito() != null
                                                && rcn.getDeptoNacimientoInscrito() != null
                                                && rcn.getMpioNacimientoInscrito() != null) {
                                            Correg c = daoCorreg.find("Correg.findByIdDeptoMpioCorreg",
                                                    new String[]{"depto", "mpio", "codCorreg"},
                                                    rcn.getDeptoNacimientoInscrito().getCodDepto(),
                                                    rcn.getMpioNacimientoInscrito().getMpio(),
                                                    rcn.getCorregNacimientoInscrito().getCodCorreg());

                                            if (c == null) {
                                                c = new Correg(-1);
                                                c.setCodCorreg(rcn.getCorregNacimientoInscrito().getCodCorreg());
                                            }

                                            rcn.setCorregNacimientoInscrito(c);
                                        } else {
                                            rcn.setCorregNacimientoInscrito(null);
                                        }
                                        if (rcn.getGrupoSang() != null) {
                                            JpaGenericController<GrupoSang> daoGrupoSang = new JpaGenericController<GrupoSang>(GrupoSang.class);
                                            GrupoSang g = daoGrupoSang.find("GrupoSang.findByEquivalencia",
                                                    new String[]{"equivalenciaSirc"}, rcn.getGrupoSang().getEquivalenciaSirc());

                                            if (g == null) {
                                                g = rcn.getGrupoSang();
                                            }

                                            rcn.setGrupoSang(g);
                                        }
                                        if (rcn.getSexo() != null) {
                                            JpaGenericController<Sexo> daoSexo = new JpaGenericController<Sexo>(Sexo.class);
                                            Sexo s = daoSexo.find(rcn.getSexo().getCodSexo());

                                            if (s == null) {
                                                s = rcn.getSexo();
                                            }

                                            rcn.setSexo(s);
                                        }

                                        if (rcn.getTipoDeclaranteJuridico() != null) {
                                            JpaGenericController<TipoDeclaranteJuridico> daoDclJ = new JpaGenericController<TipoDeclaranteJuridico>(TipoDeclaranteJuridico.class);
                                            TipoDeclaranteJuridico t = daoDclJ.find(rcn.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico());

                                            if (t == null) {
                                                rcn.getTipoDeclaranteJuridico().setDescripcion(rcn.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico());
                                            }
                                        }

                                        JpaGenericController<ClaseDoc> daoCD = new JpaGenericController<ClaseDoc>(ClaseDoc.class);

                                        if (rcn.getClaseDocIdentidadInscrito() != null) {
                                            ClaseDoc c = daoCD.find(rcn.getClaseDocIdentidadInscrito().getClaseDoc());

                                            if (c == null) {
                                                c = new ClaseDoc(rcn.getClaseDocIdentidadInscrito().getClaseDoc());
                                            }

                                            rcn.setClaseDocIdentidadInscrito(c);
                                        }

                                        if (rcn.getClaseDocIdentidadMadre() != null) {
                                            ClaseDoc c = daoCD.find(rcn.getClaseDocIdentidadMadre().getClaseDoc());

                                            if (c == null) {
                                                c = new ClaseDoc(rcn.getClaseDocIdentidadMadre().getClaseDoc());
                                            }

                                            rcn.setClaseDocIdentidadMadre(c);
                                        }

                                        if (rcn.getClaseDocIdentidadPadre() != null) {
                                            ClaseDoc c = daoCD.find(rcn.getClaseDocIdentidadPadre().getClaseDoc());

                                            if (c == null) {
                                                c = new ClaseDoc(rcn.getClaseDocIdentidadPadre().getClaseDoc());
                                            }

                                            rcn.setClaseDocIdentidadPadre(c);
                                        }

                                        if (rcn.getClaseDocIdentidadDeclarante() != null) {
                                            ClaseDoc c = daoCD.find(rcn.getClaseDocIdentidadDeclarante().getClaseDoc());

                                            if (c == null) {
                                                c = new ClaseDoc(rcn.getClaseDocIdentidadDeclarante().getClaseDoc());
                                            }

                                            rcn.setClaseDocIdentidadDeclarante(c);
                                        }

                                        if (rcn.getClaseDocIdentidadTestigo1() != null) {
                                            ClaseDoc c = daoCD.find(rcn.getClaseDocIdentidadTestigo1().getClaseDoc());

                                            if (c == null) {
                                                c = new ClaseDoc(rcn.getClaseDocIdentidadTestigo1().getClaseDoc());
                                            }

                                            rcn.setClaseDocIdentidadTestigo1(c);
                                        }

                                        if (rcn.getClaseDocIdentidadTestigo2() != null) {
                                            ClaseDoc c = daoCD.find(rcn.getClaseDocIdentidadTestigo2().getClaseDoc());

                                            if (c == null) {
                                                c = new ClaseDoc(rcn.getClaseDocIdentidadTestigo2().getClaseDoc());
                                            }

                                            rcn.setClaseDocIdentidadTestigo2(c);
                                        }

                                        if (rcn.getTipoFiliacion() != null) {
                                            JpaGenericController<TipoFiliacion> daoTF = new JpaGenericController<TipoFiliacion>(TipoFiliacion.class);

                                            TipoFiliacion t = daoTF.find(rcn.getTipoFiliacion().getCodTipoFiliacion());

                                            if (t == null) {
                                                t = new TipoFiliacion(rcn.getTipoFiliacion().getCodTipoFiliacion());
                                            }

                                            rcn.setTipoFiliacion(t);
                                        }

                                        oldRcn = new Rcn(rcn);
                                    }

                                    String docAntOriginal = "";

                                    if (rcn.getTipoDocAntecedente() != null) {
                                        docAntOriginal = rcn.getTipoDocAntecedente().getCodTipoDocAntecedente();

                                        rcn.getTipoDocAntecedente().setCodTipoDocAntecedente(docAntecedente);
                                    } else {
                                        rcn.setTipoDocAntecedente(new TipoDocAntecedente(docAntecedente));
                                    }

                                    //La fecha de inscripción es la actual.
                                    rcn.setFechaInscripcion(new Date());

                                    Oficina oficina = (Oficina) sesion.getAttribute("oficina");

                                    rcn.setNombreFuncionarioAutoriza(oficina != null ? oficina.getFuncionarioResponsable() : null);

                                    VCAni controlAni = new VCAni();
                                    VCRCGeneral controlGeneral = new VCRCGeneral();

                                    sesion.setAttribute("fechaInscripcionRCN", DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY));
                                    sesion.setAttribute("operacionRRCNV", "CN");
                                    sesion.setAttribute("fechaNacimientoRRCN", rcn.getFechaNacimientoInscrito() != null
                                            ? DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), DateOperations.DATE_FORMAT_DD_MM_YYYY)
                                            : "");
                                    sesion.setAttribute("horaNacimientoRRCN", rcn.getHoraNacimientoInscrito() != null
                                            ? DateOperations.getFechaFormateada(rcn.getHoraNacimientoInscrito(), DateOperations.TIME_FORMAT_HH_MM)
                                            : "");
                                    sesion.setAttribute("listaSexosRRCN", controlAni.getListaSexos());
                                    sesion.setAttribute("particulasRRCN", controlAni.getParticulaFormulario(currentLocale));
                                    sesion.setAttribute("filiacionRRCN", controlGeneral.getTipoFiliacion());
                                    sesion.setAttribute("gsRRCN", controlGeneral.getGruposSanguineos());
                                    sesion.setAttribute("horaActualRRCN", DateOperations.getFechaActual(DateOperations.TIME_FORMAT_HH_MM));

                                    if (oldRcn.getNotas() != null && !oldRcn.getNotas().isEmpty()) {
                                        List<Notas> notas = NotaParser.stringToNotas(oldRcn.getNotas());

                                        sesion.setAttribute("notasRRCN", notas);
                                    } else {
                                        sesion.removeAttribute("notasRRCN");
                                    }

                                    sesion.setAttribute("reconocimientoPaternoRRCN", rcn.getReconocimientoPaterno() != null
                                            ? rcn.tieneReconocimientoPaterno() : "");

                                     rcn.setNombreFuncionarioAutoriza(obtenerNombreFuncionario(oficina));
                                    if (rcn.tieneReconocimientoPaterno()) {
                                        rcn.setFuncionarioReconocimiento(obtenerNombreFuncionario(oficina));
                                    }

                                    /*if (rcn.getTipoDeclarante() != null
                                            && (rcn.getTipoDeclarante().toString().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))
                                                || rcn.getTipoDeclarante().toString().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO")))) {
                                        sesion.setAttribute("tipoDeclaranteJuridicoRRCN", rcn.getTipoDeclarante() != null
                                                ? rcn.tipoDeclaranteJuridico(): "");
                                    } else {
                                        sesion.removeAttribute("tipoDeclaranteJuridicoRRCN");
                                    }*/
                                    sesion.setAttribute("declaranteJuridicoRRCN", controlGeneral.getListaDeclarantesJuridicos(item));
                                    sesion.setAttribute("motivosRRCN", motivos);

                                    controlReemplazo.validarFormularioPresentar(sesion, motivos, Integer.parseInt(item),
                                            docAntecedente, docAntOriginal,
                                            rcn);

                                    sesion.removeAttribute("NAFSExiteRCN");
                                    sesion.setAttribute("clasesDocRRCN", controlReemplazo.getClasesDocImplicados(rcn, sesion));

                                     JpaGenericController<Parametro> jpaParametro = new JpaGenericController<Parametro>(Parametro.class);
                                    Parametro parametro = jpaParametro.find(Integer.parseInt(PropertyGetter.getConfigProperty("PARAMETRO_EDAD_INSCRITO_RCN")));
                                    if (parametro != null) {
                                        sesion.setAttribute("edadPadresRCN", parametro.getValor());
                                    } else {
                                        sesion.setAttribute("edadPadresRCN", 100);
                                    }

                                    jpaParametro = new JpaGenericController<Parametro>(Parametro.class);
                                    parametro = jpaParametro.find(Integer.parseInt(PropertyGetter.getConfigProperty("PARAMETRO_CAMBIAR_APELLIDOS_RCN")));
                                    if (parametro != null) {
                                        sesion.setAttribute("cambiarApellidos", parametro.getValor());
                                    } else {
                                        sesion.setAttribute("cambiarApellidos", "0");
                                    }

                                    NumDocValidations n = new NumDocValidations(null);

                                    rcn.setNumeroDocIdentidadInscrito(n.restaurarNumDoc(rcn.getClaseDocIdentidadInscrito() != null ? rcn.getClaseDocIdentidadInscrito().getClaseDoc().trim() : null,
                                            rcn.getNumeroDocIdentidadInscrito()));
                                    rcn.setNumDocIdentidadMadre(n.restaurarNumDoc(rcn.getClaseDocIdentidadMadre() != null ? rcn.getClaseDocIdentidadMadre().getClaseDoc().trim() : null,
                                            rcn.getNumDocIdentidadMadre()));
                                    rcn.setNumeroDocIdentidadPadre(n.restaurarNumDoc(rcn.getClaseDocIdentidadPadre() != null ? rcn.getClaseDocIdentidadPadre().getClaseDoc().trim() : null,
                                            rcn.getNumeroDocIdentidadPadre()));
                                    rcn.setNumDocIdentidadDeclarante(n.restaurarNumDoc(rcn.getClaseDocIdentidadDeclarante() != null ? rcn.getClaseDocIdentidadDeclarante().getClaseDoc().trim() : null,
                                            rcn.getNumDocIdentidadDeclarante()));
                                    rcn.setNumDocIdentidadTestigo1(n.restaurarNumDoc(rcn.getClaseDocIdentidadTestigo1() != null ? rcn.getClaseDocIdentidadTestigo1().getClaseDoc().trim() : null,
                                            rcn.getNumDocIdentidadTestigo1()));
                                    rcn.setNumDocIdentidadTestigo2(n.restaurarNumDoc(rcn.getClaseDocIdentidadTestigo2() != null ? rcn.getClaseDocIdentidadTestigo2().getClaseDoc().trim() : null,
                                            rcn.getNumDocIdentidadTestigo2()));

                                    //Se limpian los valores de los campos asociados al documento antecedente.
                                    rcn.setNumCertificadoNacidoVivo(null);

                                    //Se limpia la información del denunciante.
                                    rcn.setTipoDeclarante(null);
                                    rcn.setTipoDeclaranteJuridico(null);
                                    rcn.setClaseDocIdentidadDeclarante(null);
                                    rcn.setNumDocIdentidadDeclarante(null);
                                    rcn.setPrimerApellidoDeclarante(null);
                                    rcn.setSegundoApellidoDeclarante(null);
                                    rcn.setPrimerNombreDeclarante(null);
                                    rcn.setSegundoNombreDeclarante(null);
                                    rcn.setParticulaDeclarante(null);

                                    sesion.setAttribute("originaRCNAR", oldRcn);
                                    sesion.setAttribute("objetoRcnAReemplazar", rcn);

                                    redireccion = "reemplazoRcn.jsp";
                                }
                            } else {
                                sesion.setAttribute("operacionRRCNV", "V");
                            }
                        } else {
                                String mensajeSirc=PropertyGetter.getLanguegeProperty("prercn.error.estadoNoValido");
                                request.getSession().setAttribute("mensajeRRcn", mensajeSirc);
                        }
                    }
                }

                if (error) {
                    sesion.removeAttribute("operacionRRCN");
                    sesion.removeAttribute("objetoRRCN");

                    sesion.setAttribute("serialAreemplazarRCN", serial);
                    sesion.setAttribute("fechaInscripcionRCN", fchInscripcion);

                    sesion.setAttribute("docAntRCN", docAntecedente);
                    sesion.setAttribute("motivosRRCN", motivos);

                    if (operacion != null && operacion.equals("V")) {
                        VCRCGeneral controlGeneral = new VCRCGeneral();

                        sesion.setAttribute("operacionRRCNV", "V");
                        sesion.setAttribute("notasReemplazoRCN", controlGeneral.getNotasFormulario(item));
                        sesion.setAttribute("rRcnDocAntecedentes", controlGeneral.getListadoDocAntecedentesRCx(item));
                    }
                }
                }
                if(sircRegistro){
                }else{
                    if(sircwebRegistro){
                        String mensajeSircWeb=PropertyGetter.getLanguegeProperty("prercn.error.estadoNoII");
                        mensajeSircWeb=mensajeSircWeb.replace("{0}", estadoProceso);
                        sesion.setAttribute("mensajeRRcn", mensajeSircWeb);
                    }else{
                        String mensajeSircWeb=PropertyGetter.getLanguegeProperty("prercn.error.nohayreg");
                        sesion.setAttribute("mensajeRRcn", mensajeSircWeb);
                    }
                }
                redireccion += "?modulo=%s" + "&item=%s";
                link = String.format(redireccion,
                        URLEncoder.encode(modulo, charset),
                        URLEncoder.encode(item, charset));
            }
        } catch (Exception e) {
            redirigir = true;
            link = "validarreemplazorcn.jsp";
            request.getSession().setAttribute("mensajeRRcn", e.getMessage());
            Logger.getLogger(ServletReemplazoRCN.class.getName()).log(Level.SEVERE, "verificarPeticionReemplazoRCN", e);
        } finally {
            if (redirigir) {
                response.sendRedirect(response.encodeRedirectURL(link));
            }
        }
    }

    /**
     * consolidar los parámetros para la generación del PDF de borrador y
     * presentarlo en pantalla
     * 
     * Leonardo Herrera Rojas   21-10-2019
     *
     */
    private void previsualizarBorrador(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            System.out.println("[previsualizarBorrador] - Entrando Metetodo");

            String redireccion = "reemplazoRcn.jsp?modulo=%s&item=%s";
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

            Rcn rcn = construirRCN(request, response, session, currentLocale);
            session.setAttribute("objetoRcnAReemplazar", rcn);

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
    public String obtenerNombreFuncionario(Oficina oficina) {
        JpaGenericController<Firmahuelladigital> jpaFirmahuelladigital = new JpaGenericController<Firmahuelladigital>(Firmahuelladigital.class);
        String CodOficina;
        if (oficina.getCodOficinaAutoriza() != null && !oficina.getCodOficinaAutoriza().isEmpty()) {
            CodOficina = oficina.getCodOficinaAutoriza();
        } else {
            CodOficina = oficina.getCodOficina();
        }

        Firmahuelladigital firmaFuncionario = jpaFirmahuelladigital.find("Firmahuelladigital.findByCodOficinaAndFirmaActAndFechaFinVacia",
                new String[]{"codOficina", "firmaActiva"}, CodOficina, "SI");
        if (firmaFuncionario == null) {
            if (oficina.getFuncionarioResponsable() == null) {
                return "";
            } else {
                return oficina.getFuncionarioResponsable();
            }
        }

        String nombre = firmaFuncionario.getPrimerNombre() != null ? firmaFuncionario.getPrimerNombre() + " " : "";
        nombre += firmaFuncionario.getSegundoNombre() != null ? firmaFuncionario.getSegundoNombre() + " " : "";
        nombre += firmaFuncionario.getPrimerApellido() != null ? firmaFuncionario.getPrimerApellido() + " " : "";
        nombre += firmaFuncionario.getSegundoApellido() != null ? firmaFuncionario.getSegundoApellido() + " " : "";

        return nombre;

    }
    /**
     * Carga en un mapa los parametros requeridos para generar el borrador
     * 
     * Leonardo Herrera Rojas 19-10-2019
     * 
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
        parameters.put("numeroDocIdentidadInscrito", rcn.getNumeroDocIdentidadInscrito());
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

        return parameters;
    }
    
    /**
     * Construir los parámetros para la generación del PDF de borrador a partir
     * de la información ingresada por el usuario
     * 
     * Leonardo Herrera Rojas  18-10-2019
     * 
     * @throws ServletException
     */
    private Rcn construirRCN(HttpServletRequest request, HttpServletResponse response, HttpSession sesion, Locale currentLocale) throws ServletException {
        Rcn rcn = new Rcn();
        
        sesion.setAttribute("pedirParticula", request.getParameter("pedirParticula"));
        sesion.setAttribute("grabarParticula", request.getParameter("grabarParticula"));
        sesion.setAttribute("asignarNuip", request.getParameter("asignarNuip"));
        sesion.setAttribute("serialAreemplazarRCN", request.getParameter("serial"));
        sesion.setAttribute("fechaInscripcionRCN", request.getParameter("fechaInscripcion"));
        sesion.removeAttribute("limpiarTestigosRRCN");

        String descDocAntecedente = sesion.getAttribute("descDocAntecedente").toString();

        String particulaBase = (String) sesion.getAttribute("particula-sv");

        Oficina o = (Oficina) sesion.getAttribute("oficina");
        String usuario = (String) sesion.getAttribute("login");

        CtrlReemplazoRCN controlReemplazo = new CtrlReemplazoRCN(currentLocale, particulaBase, o, usuario);

        String redireccion;
        String link;
        String charset = "iso-8859-1";

        String modulo = request.getParameter("modulo");
        String item = request.getParameter("item");

        String asignarNuipStr = request.getParameter("asignarNuip");
        Boolean asignarNuip = asignarNuipStr != null && asignarNuipStr.equals("S") ? Boolean.TRUE : Boolean.FALSE;

        String grabarParticula = request.getParameter("grabarParticula");

        Boolean validarNAFS = request.getParameter("validarNAFS") != null && request.getParameter("validarNAFS").equals("S")
                ? Boolean.TRUE : Boolean.FALSE;

        String claseDocNacimiento = request.getParameter("claseDocNacimiento") != null && !request.getParameter("claseDocNacimiento").isEmpty()
                ? request.getParameter("claseDocNacimiento")
                : request.getParameter("claseDocNacimientoH") != null && !request.getParameter("claseDocNacimientoH").isEmpty()
                ? request.getParameter("claseDocNacimientoH") : null;

        String numDocNacimiento = request.getParameter("numDocNacimiento");
        String apellido1Nacimiento = request.getParameter("apellido1Nacimiento");
        String particulaNacimiento = request.getParameter("particulaNacimiento") != null && !request.getParameter("particulaNacimiento").isEmpty()
                ? request.getParameter("particulaNacimiento")
                : request.getParameter("particulaNacimientoH") != null && !request.getParameter("particulaNacimientoH").isEmpty()
                ? request.getParameter("particulaNacimientoH") : particulaBase;
        String apellido2Nacimiento = request.getParameter("apellido2Nacimiento");
        String nombre1Nacimiento = request.getParameter("nombre1Nacimiento");
        String nombre2Nacimiento = request.getParameter("nombre2Nacimiento");
        String sexo = request.getParameter("sexo") != null && !request.getParameter("sexo").isEmpty()
                ? request.getParameter("sexo")
                : request.getParameter("sexoH") != null && !request.getParameter("sexoH").isEmpty()
                ? request.getParameter("sexoH") : null;

        apellido1Nacimiento = apellido1Nacimiento != null ? apellido1Nacimiento.replace("'", "\'") : apellido1Nacimiento;
        apellido2Nacimiento = apellido2Nacimiento != null ? apellido2Nacimiento.replace("'", "\'") : apellido2Nacimiento;
        nombre1Nacimiento = nombre1Nacimiento != null ? nombre1Nacimiento.replace("'", "\'") : nombre1Nacimiento;
        nombre2Nacimiento = nombre2Nacimiento != null ? nombre2Nacimiento.replace("'", "\'") : nombre2Nacimiento;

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

        String tipoFiliacion = request.getParameter("tipoFiliacion") != null ? request.getParameter("tipoFiliacion")
                : request.getParameter("tipoFiliacionH") != null ? request.getParameter("tipoFiliacionH") : null;

        String paisPrimeraNacionalidad = request.getParameter("paisPrimeraNacionalidad") != null ? request.getParameter("paisPrimeraNacionalidad")
                : request.getParameter("paisPrimeraNacionalidadH") != null ? request.getParameter("paisPrimeraNacionalidadH") : null;
        String paisSegundaNacionalidad = request.getParameter("paisSegundaNacionalidad") != null ? request.getParameter("paisSegundaNacionalidad")
                : request.getParameter("paisSegundaNacionalidadH") != null ? request.getParameter("paisSegundaNacionalidadH") : null;

        String paisNacimiento = request.getParameter("paisNacimiento") != null ? request.getParameter("paisNacimiento")
                : request.getParameter("paisNacimientoH") != null ? request.getParameter("paisNacimientoH") : null;
        String departamentoNacimiento = request.getParameter("departamentoNacimiento") != null ? request.getParameter("departamentoNacimiento")
                : request.getParameter("departamentoNacimientoH") != null ? request.getParameter("departamentoNacimientoH") : null;
        String municipioNacimiento = request.getParameter("municipioNacimiento") != null ? request.getParameter("municipioNacimiento")
                : request.getParameter("municipioNacimientoH") != null ? request.getParameter("municipioNacimientoH") : null;
        String corregimientoNacimiento = request.getParameter("corregimientoNacimiento") != null ? request.getParameter("corregimientoNacimiento")
                : request.getParameter("corregimientoNacimientoH") != null ? request.getParameter("corregimientoNacimientoH") : null;

        String numCertificadoNacido = request.getParameter("numCertificadoNacido");

        String claseDocMadre = request.getParameter("claseDocMadre") != null && !request.getParameter("claseDocMadre").isEmpty()
                ? request.getParameter("claseDocMadre")
                : request.getParameter("claseDocMadreH") != null && !request.getParameter("claseDocMadreH").isEmpty()
                ? request.getParameter("claseDocMadreH") : null;

        String numDocMadre = request.getParameter("numDocMadre");
        String apellido1Madre = request.getParameter("apellido1Madre");
        String particulaMadre = request.getParameter("particulaMadre") != null && !request.getParameter("particulaMadre").isEmpty()
                ? request.getParameter("particulaMadre")
                : request.getParameter("particulaMadreH") != null && !request.getParameter("particulaMadreH").isEmpty()
                ? request.getParameter("particulaMadreH") : particulaBase;

        String apellido2Madre = request.getParameter("apellido2Madre");
        String nombre1Madre = request.getParameter("nombre1Madre");
        String nombre2Madre = request.getParameter("nombre2Madre");

        String paisPrimeraNacionalidadM = request.getParameter("paisPrimeraNacionalidadMadre") != null
                ? request.getParameter("paisPrimeraNacionalidadMadre")
                : request.getParameter("paisPrimeraNacionalidadMadreH") != null ? request.getParameter("paisPrimeraNacionalidadMadreH") : null;
        String paisSegundaNacionalidadM = request.getParameter("paisSegundaNacionalidadMadre") != null
                ? request.getParameter("paisSegundaNacionalidadMadre")
                : request.getParameter("paisSegundaNacionalidadMadreH") != null ? request.getParameter("paisSegundaNacionalidadMadreH") : null;

        String claseDocPadre = request.getParameter("claseDocPadre") != null && !request.getParameter("claseDocPadre").isEmpty()
                ? request.getParameter("claseDocPadre")
                : request.getParameter("claseDocPadreH") != null && !request.getParameter("claseDocPadreH").isEmpty()
                ? request.getParameter("claseDocPadreH") : null;

        String numDocPadre = request.getParameter("numDocPadre");
        String apellido1Padre = request.getParameter("apellido1Padre");
        String apellido2Padre = request.getParameter("apellido2Padre");
        String nombre1Padre = request.getParameter("nombre1Padre");
        String nombre2Padre = request.getParameter("nombre2Padre");

        String paisPrimeraNacionalidadP = request.getParameter("paisPrimeraNacionalidadPadre") != null
                ? request.getParameter("paisPrimeraNacionalidadPadre")
                : request.getParameter("paisPrimeraNacionalidadPadreH") != null ? request.getParameter("paisPrimeraNacionalidadPadreH") : null;
        String paisSegundaNacionalidadP = request.getParameter("paisSegundaNacionalidadPadre") != null
                ? request.getParameter("paisSegundaNacionalidadPadre")
                : request.getParameter("paisSegundaNacionalidadPadreH") != null ? request.getParameter("paisSegundaNacionalidadPadreH") : null;

        String tipoDeclarante = request.getParameter("tipoDeclarante") != null
                ? request.getParameter("tipoDeclarante")
                : request.getParameter("tipoDeclaranteH");

        String tipoDeclaranteJuridico = request.getParameter("tipoDeclaranteJuridico") != null
                ? request.getParameter("tipoDeclaranteJuridicoH")
                : request.getParameter("tipoDeclaranteJuridicoH");
        String descDeclarante = request.getParameter("descDeclarante");
        String claseDocDeclarante = request.getParameter("claseDocDeclarante") != null && !request.getParameter("claseDocDeclarante").isEmpty()
                ? request.getParameter("claseDocDeclarante")
                : request.getParameter("claseDocDeclaranteH") != null && !request.getParameter("claseDocDeclaranteH").isEmpty()
                ? request.getParameter("claseDocDeclaranteH") : null;

        String numDocDeclarante = request.getParameter("numDocDeclarante");
        String apellido1Declarante = request.getParameter("apellido1Declarante");
        String particulaDeclarante = request.getParameter("particulaDeclarante") != null && !request.getParameter("particulaDeclarante").isEmpty()
                ? request.getParameter("particulaDeclarante")
                : request.getParameter("particulaDeclaranteH") != null && !request.getParameter("particulaDeclaranteH").isEmpty()
                ? request.getParameter("particulaDeclaranteH") : particulaBase;
        String apellido2Declarante = request.getParameter("apellido2Declarante");
        String nombre1Declarante = request.getParameter("nombre1Declarante");
        String nombre2Declarante = request.getParameter("nombre2Declarante");

        if (claseDocDeclarante != null && claseDocDeclarante.isEmpty()) {
            claseDocDeclarante = null;
        }

        String claseDocTestigo1 = request.getParameter("claseDocTestigo1") != null && !request.getParameter("claseDocTestigo1").isEmpty()
                ? request.getParameter("claseDocTestigo1")
                : request.getParameter("claseDocTestigo1H") != null && !request.getParameter("claseDocTestigo1H").isEmpty()
                ? request.getParameter("claseDocTestigo1H") : null;

        String numDocTestigo1 = request.getParameter("numDocTestigo1");
        String apellido1Testigo1 = request.getParameter("apellido1Testigo1");
        String particulaTestigo1 = request.getParameter("particulaTestigo1") != null && !request.getParameter("particulaTestigo1").isEmpty()
                ? request.getParameter("particulaTestigo1")
                : request.getParameter("particulaTestigo1H") != null && !request.getParameter("particulaTestigo1H").isEmpty()
                ? request.getParameter("particulaTestigo1H") : particulaBase;
        String apellido2Testigo1 = request.getParameter("apellido2Testigo1");
        String nombre1Testigo1 = request.getParameter("nombre1Testigo1");
        String nombre2Testigo1 = request.getParameter("nombre2Testigo1");

        String claseDocTestigo2 = request.getParameter("claseDocTestigo2") != null && !request.getParameter("claseDocTestigo2").isEmpty()
                ? request.getParameter("claseDocTestigo2")
                : request.getParameter("claseDocTestigo2H") != null && !request.getParameter("claseDocTestigo2H").isEmpty()
                ? request.getParameter("claseDocTestigo2H") : null;

        String numDocTestigo2 = request.getParameter("numDocTestigo2");
        String apellido1Testigo2 = request.getParameter("apellido1Testigo2");
        String particulaTestigo2 = request.getParameter("particulaTestigo2") != null && !request.getParameter("particulaTestigo2").isEmpty()
                ? request.getParameter("particulaTestigo2")
                : request.getParameter("particulaTestigo2H") != null && !request.getParameter("particulaTestigo2H").isEmpty()
                ? request.getParameter("particulaTestigo2H") : particulaBase;
        String apellido2Testigo2 = request.getParameter("apellido2Testigo2");
        String nombre1Testigo2 = request.getParameter("nombre1Testigo2");
        String nombre2Testigo2 = request.getParameter("nombre2Testigo2");

        String reconocimientoPaterno = request.getParameter("reconocimientoPaterno") != null && !request.getParameter("reconocimientoPaterno").isEmpty()
                ? request.getParameter("reconocimientoPaterno")
                : request.getParameter("reconocimientoPaternoH") != null && !request.getParameter("reconocimientoPaternoH").isEmpty()
                ? request.getParameter("reconocimientoPaternoH") : null;
        String funcionarioReconocimiento = request.getParameter("nombreFuncionarioReconocimiento");
        String funcionarioAutoriza = request.getParameter("nombreFuncionarioAutoriza");

        String mensaje = "";

        
        sesion.setAttribute("descDeclaranteRS", descDeclarante);
        sesion.removeAttribute("motivosSegVuelta");

            ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", currentLocale);

            //Datos Oficina reportante
            Oficina oficina = (Oficina) sesion.getAttribute("oficina");
            rcn.setCodOficina(oficina != null ? oficina : null);
            rcn.setNombreFuncionarioAutoriza(oficina != null ? oficina.getFuncionarioResponsable() : null);

            rcn.setSerial(null);

            if (sesion.getAttribute("hFchInsripcionRRCN") != null) {
                String fchIns = request.getParameter("fechaInscripcion") != null ? request.getParameter("fechaInscripcion")
                        : request.getParameter("fechaInscripcionH") != null ? request.getParameter("fechaInscripcionH") : null;

                    rcn.setFechaInscripcion(DateOperations.getFecha(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY), DateOperations.DATE_FORMAT_DD_MM_YYYY));
            } else {
                rcn.setFechaInscripcion(DateOperations.getFecha(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY), DateOperations.DATE_FORMAT_DD_MM_YYYY));
            }

            //Datos inscrito
            rcn.setClaseDocIdentidadInscrito(claseDocNacimiento != null ? new ClaseDoc(claseDocNacimiento) : null);
            rcn.setNumeroDocIdentidadInscrito(numDocNacimiento);
            rcn.setPrimerApellidoInscrito(apellido1Nacimiento != null ? apellido1Nacimiento.toUpperCase().trim() : apellido1Nacimiento);

            //Partícula
            rcn.setParticulaInscrito(particulaNacimiento != null ? particulaNacimiento.toUpperCase().trim() : particulaNacimiento);

            if (sesion.getAttribute("hIdInscritoRRCN") != null && grabarParticula == null) {
                rcn.setParticulaInscrito(sesion.getAttribute("particula-sv") != null ? sesion.getAttribute("particula-sv").toString() : null);
            }

            rcn.setSegundoApellidoInscrito(apellido2Nacimiento != null ? apellido2Nacimiento.toUpperCase().trim() : apellido2Nacimiento);
            rcn.setPrimerNombreInscrito(nombre1Nacimiento != null ? nombre1Nacimiento.toUpperCase().trim() : nombre1Nacimiento);
            rcn.setSegundoNombreInscrito(nombre2Nacimiento != null ? nombre2Nacimiento.toUpperCase().trim() : nombre2Nacimiento);
            Sexo sexoInscrito = null;
            JpaGenericController<Sexo> jpaSexo = new JpaGenericController<Sexo>(Sexo.class);
            if (sexo != null && !sexo.isEmpty()) {
                sexoInscrito = jpaSexo.find(sexo);
            }
            rcn.setSexo(sexoInscrito);

            rcn.setFechaNacimientoInscrito(fechaNacimiento != null && !fechaNacimiento.isEmpty()
                    ? DateOperations.getFecha(fechaNacimiento, DateOperations.DATE_FORMAT_DD_MM_YYYY) : null);
            rcn.setHoraNacimientoInscrito(horaNacimiento != null ? DateOperations.getFecha(horaNacimiento, DateOperations.TIME_FORMAT_HH_MM) : null);
            sesion.setAttribute("fechaNacimientoRRCN", rcn.getFechaNacimientoInscrito() != null
                ? DateOperations.getFechaFormateada(rcn.getFechaNacimientoInscrito(), DateOperations.DATE_FORMAT_DD_MM_YYYY)
                : "");
            sesion.setAttribute("horaNacimientoRRCN", rcn.getHoraNacimientoInscrito() != null
                ? DateOperations.getFechaFormateada(rcn.getHoraNacimientoInscrito(), DateOperations.TIME_FORMAT_HH_MM)
                : "");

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
            Pais pais = null;
            JpaGenericController<Pais> jpaPais = new JpaGenericController<Pais>(Pais.class);
            if (paisNacimiento != null && !paisNacimiento.isEmpty() && paisNacimiento.matches("\\d+")) {
                pais = jpaPais.find(Integer.parseInt(paisNacimiento));
            }
            rcn.setPaisNacimientoInscrito(pais);
            
            Depto depto = null;
            JpaGenericController<Depto> jpaDepto = new JpaGenericController<Depto>(Depto.class);
            if (departamentoNacimiento != null && !departamentoNacimiento.isEmpty() && departamentoNacimiento.matches("\\d+")) {
                depto = jpaDepto.find(Short.parseShort(departamentoNacimiento));
            }
            rcn.setDeptoNacimientoInscrito(depto);

            Mpio mpio = null;
            JpaGenericController<Mpio> jpaMpio = new JpaGenericController<Mpio>(Mpio.class);
            if (municipioNacimiento != null && !municipioNacimiento.isEmpty() && municipioNacimiento.matches("\\d+")) {
                mpio = jpaMpio.find(Integer.parseInt(municipioNacimiento));
            }
            rcn.setMpioNacimientoInscrito(mpio);
            
            Correg correg = null;
            JpaGenericController<Correg> jpaCorreg = new JpaGenericController<Correg>(Correg.class);
            if (corregimientoNacimiento != null && !corregimientoNacimiento.isEmpty() && corregimientoNacimiento.matches("\\d+")) {
                correg = jpaCorreg.find(Integer.parseInt(corregimientoNacimiento));
            }
            rcn.setCorregNacimientoInscrito(correg);

            rcn.setNumCertificadoNacidoVivo(numCertificadoNacido);

            //padre
            rcn.setClaseDocIdentidadPadre(claseDocPadre != null ? new ClaseDoc(claseDocPadre) : null);
            rcn.setNumeroDocIdentidadPadre(numDocPadre);
            rcn.setPrimerNombrePadre(nombre1Padre != null ? nombre1Padre.toUpperCase().trim() : nombre1Padre);
            rcn.setSegundoNombrePadre(nombre2Padre != null ? nombre2Padre.toUpperCase().trim() : nombre2Padre);
            rcn.setPrimerApellidoPadre(apellido1Padre != null ? apellido1Padre.toUpperCase().trim() : apellido1Padre);
            rcn.setSegundoApellidoPadre(apellido2Padre != null ? apellido2Padre.toUpperCase().trim() : apellido2Padre);
            
            pais = null;
            if (paisPrimeraNacionalidadP != null && !paisPrimeraNacionalidadP.isEmpty() && paisPrimeraNacionalidadP.matches("\\d+")) {
                pais = jpaPais.find(Integer.parseInt(paisPrimeraNacionalidadP));
            }
           
            rcn.setPrimeraNacionalidadPadre(pais);

            rcn.setSegundaNacionalidadPadre(paisSegundaNacionalidadP != null && paisSegundaNacionalidadP.matches("\\d+")
                    ? new Pais(Integer.parseInt(paisSegundaNacionalidadP)) : null);

            //madre
            rcn.setClaseDocIdentidadMadre(claseDocMadre != null ? new ClaseDoc(claseDocMadre) : null);
            rcn.setNumDocIdentidadMadre(numDocMadre);
            rcn.setPrimerNombreMadre(nombre1Madre != null ? nombre1Madre.toUpperCase().trim() : nombre1Madre);
            rcn.setSegundoNombreMadre(nombre2Madre != null ? nombre2Madre.toUpperCase().trim() : nombre2Madre);
            rcn.setPrimerApellidoMadre(apellido1Madre != null ? apellido1Madre.toUpperCase().trim() : apellido1Madre);
            rcn.setParticulaMadre(particulaMadre != null ? particulaMadre.toUpperCase().trim() : particulaMadre);
            rcn.setSegundoApellidoMadre(apellido2Madre != null ? apellido2Madre.toUpperCase().trim() : apellido2Madre);

            pais = null;
            if (paisPrimeraNacionalidadM != null && !paisPrimeraNacionalidadM.isEmpty() && paisPrimeraNacionalidadM.matches("\\d+")) {
                pais = jpaPais.find(Integer.parseInt(paisPrimeraNacionalidadM));
            }
            rcn.setPrimeraNacionalidadMadre(pais);

            rcn.setSegundaNacionalidadMadre(paisSegundaNacionalidadM != null && paisSegundaNacionalidadM.matches("\\d+")
                    ? new Pais(Integer.parseInt(paisSegundaNacionalidadM)) : null);

            //Declarante
            rcn.setTipoDeclarante(!tipoDeclarante.isEmpty() ? tipoDeclarante.charAt(0) : null);

            TipoDeclaranteJuridico tipoDeclaranteJ = null;
            JpaGenericController<TipoDeclaranteJuridico> jpaTipoDeclaranteJuridico = new JpaGenericController<TipoDeclaranteJuridico>(TipoDeclaranteJuridico.class);
            if (tipoDeclaranteJuridico != null && !tipoDeclaranteJuridico.isEmpty()) {
                tipoDeclaranteJ = jpaTipoDeclaranteJuridico.find(tipoDeclaranteJuridico);
            }
            rcn.setTipoDeclaranteJuridico(tipoDeclaranteJ);

            rcn.setClaseDocIdentidadDeclarante(claseDocDeclarante != null ? new ClaseDoc(claseDocDeclarante) : null);
            rcn.setNumDocIdentidadDeclarante(numDocDeclarante);
            rcn.setPrimerNombreDeclarante(nombre1Declarante != null ? nombre1Declarante.toUpperCase().trim() : nombre1Declarante);
            rcn.setSegundoNombreDeclarante(nombre2Declarante != null ? nombre2Declarante.toUpperCase().trim() : nombre2Declarante);
            rcn.setPrimerApellidoDeclarante(apellido1Declarante != null ? apellido1Declarante.toUpperCase().trim() : apellido1Declarante);
            rcn.setParticulaDeclarante(particulaDeclarante != null ? particulaDeclarante.toUpperCase().trim() : particulaDeclarante);
            rcn.setSegundoApellidoDeclarante(apellido2Declarante != null ? apellido2Declarante.toUpperCase().trim() : apellido2Declarante);

            if (rcn.getTipoDeclarante() != null
                    && (rcn.getTipoDeclarante().toString().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))
                    || rcn.getTipoDeclarante().toString().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO")))) {
                sesion.setAttribute("tipoDeclaranteJuridicoRRCN", rcn.getTipoDeclarante() != null
                        ? rcn.tipoDeclaranteJuridico() : "");
            } else {
                sesion.removeAttribute("tipoDeclaranteJuridicoRRCN");
            }
            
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

            //Notas
            mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
            MessageFormat formatter = new MessageFormat("", currentLocale);

            List<Notas> notas = new ArrayList<>();
            List<Integer> codNotas = new ArrayList<>();
            int numNotas;
            
            // Se obtiene el RCN original
            Rcn oldRcn = (Rcn) sesion.getAttribute("originaRCNAR");

            Object[] argumentosMensaje = {
                ajustarLongitud(oldRcn.getSerial(), 10),
                oldRcn.getFechaInscripcion() != null
                ? DateOperations.getFechaFormateada(oldRcn.getFechaInscripcion(), DateOperations.DATE_FORMAT_DD_MM_YYYY) : "",};

            formatter.applyPattern(mensajesError.getString("notas.reemplazo.descripcion"));

            JpaGenericController<FormularioValidaciones> daoFrmVal
                    = new JpaGenericController<FormularioValidaciones>(FormularioValidaciones.class);
            FormularioValidaciones frmVal = daoFrmVal.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "dato", "campo"},
                    Integer.parseInt(item), "NOTA", "REEMPLAZO");

            Notas notaReemplazo = new Notas();
            notaReemplazo.setCodNota(Integer.parseInt(frmVal.getContenido()));
            notaReemplazo.setDescripcionUsuario(formatter.format(argumentosMensaje));
            notaReemplazo.setTieneFirma(true);
            notas.add(notaReemplazo);

            List<Notas> motivos;
            boolean hayMotiviosSession = false;
            List<Notas> notasSeg = (List<Notas>) sesion.getAttribute("motivosSegVuelta");
            if (notasSeg != null && !notasSeg.isEmpty()) {
                motivos = notasSeg;
                notas.addAll(motivos);
                hayMotiviosSession = true;
            } else {
                //Motivos de reemplazo
                motivos = (List<Notas>) sesion.getAttribute("motivosRRCN");
            }
            //Motivos de reemplazo
            motivos = (List<Notas>) sesion.getAttribute("motivosRRCN");
            List<Notas> notasMotivos = new ArrayList<>();
            //= (List<Notas>) sesion.getAttribute("notasMotivosRRCN");
            if (!hayMotiviosSession) {
                if (motivos != null && !motivos.isEmpty()) {
                    String nombreMotivo = "descrMotivo";
                    numNotas = 0;

                    for (Notas n : motivos) {
                        if (request.getParameter(nombreMotivo + n.getCodNota().toString()) != null
                                && !request.getParameter(nombreMotivo + n.getCodNota().toString()).isEmpty()) {
                            n.setDescripcionUsuario(request.getParameter(nombreMotivo + n.getCodNota().toString()));
                            codNotas.add(n.getCodNota());
                            numNotas++;
                            notasMotivos.add(n);
                        }
                        n.setTieneFirma(true);

                        notas.add(n);
                    }
                    sesion.removeAttribute("notasMotivosRRCN");
                    sesion.setAttribute("notasMotivosRRCN", notasMotivos);

                    
                    sesion.setAttribute("motivosSegVuelta", notas);
                }
            }
            //Notas obligatorias
            List<Notas> notasObligatorias = (List<Notas>) sesion.getAttribute("notasObligatoriasRRCN");

            if (notasObligatorias != null && !notasObligatorias.isEmpty()) {
                String nombreMotivo = "descrNotaObl";
                numNotas = 0;

                for (Notas n : notasObligatorias) {
                    if (!codNotas.contains(n.getCodNota())
                            && request.getParameter(nombreMotivo + n.getCodNota().toString()) != null
                            && !request.getParameter(nombreMotivo + n.getCodNota().toString()).isEmpty()) {
                        n.setDescripcionUsuario(request.getParameter(nombreMotivo + n.getCodNota().toString()));
                        n.setTieneFirma(true);
                        notas.add(n);
                        numNotas++;
                    }
                }

                
            }

            //Notas Opcionales
            List<Notas> listNotas = (List<Notas>) sesion.getAttribute("notasOpcionalesRRCN");

            if (listNotas != null && !listNotas.isEmpty()) {
                int num = listNotas.size();
                numNotas = 0;

                boolean tieneDescripcion = false;

                String fechaNota = DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYYMMDD);
                String codNota;
                String nombreNota = "descrNota";
                String descripcionNota = "";

                for (int i = 1; i <= num; i++) {
                    if (request.getParameter("nota" + i) != null && !request.getParameter("nota" + i).isEmpty()) {
                        numNotas++;

                        codNota = request.getParameter("nota" + i);

                        for (Notas n : listNotas) {
                            if (codNota.equals(String.valueOf(n.getCodNota()))) {
                                if (request.getParameter(nombreNota + i) != null && !request.getParameter(nombreNota + i).isEmpty()) {
                                    n.setFechaDeRegistro(fechaNota);
                                    n.setDescripcionUsuario(request.getParameter(nombreNota + i));
                                    n.setTieneFirma(true);
                                    notas.add(n);
                                    tieneDescripcion = true;
                                } else {
                                    descripcionNota = n.getDescripcionNota();
                                }
                                break;
                            }
                        }
                    }
                }

                
            }
            
                JpaGenericController<TipoDocAntecedente> jpaTipoDocAntecedente = new JpaGenericController<TipoDocAntecedente>(TipoDocAntecedente.class);
                TipoDocAntecedente tipoDocAntecedente = jpaTipoDocAntecedente.find(sesion.getAttribute("Antecedente").toString());
                rcn.setTipoDocAntecedente(tipoDocAntecedente);

          
                //Descripción del documento antecedente 
                if (!rcn.getTipoDocAntecedente().getCodTipoDocAntecedente().equals(PropertyGetter.getConfigProperty("CERTIFICADO_MÉDICO_NACIDO_VIVO")) && !descDocAntecedente.equals("")) {
                    Notas n = new Notas();
                    n.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO")));
                    n.setDescripcionUsuario(rcn.getTipoDocAntecedente().getCodTipoDocAntecedente() + " - " + descDocAntecedente);
                    n.setTieneFirma(true);
                    notas.add(n);
                }
            
  
            if (rcn.getTipoDeclarante().toString().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO")) && !descDeclarante.equals("")) {
                Notas n = new Notas();
                n.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO")));
                n.setDescripcionUsuario(rcn.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - " + descDeclarante);
                n.setTieneFirma(true);
                notas.add(n);
            }
            
            for (Notas n : notas) {
                n.setFechaDeRegistro(null);
            }

            //Se asignan las notas.
            rcn.setNotas(NotaParser.notaToString(notas));
            rcn.setNotasIRG(NotaParser.notaToStringIRG(notas));

            // Notas que se mostraran en el reporte
            List<Notas> stringToNotas = NotaParser.stringToNotas(rcn.getNotas());

            String cadenaNotas = NotaParser.obtenerNotasString(stringToNotas);

            Map<String, String> aReemplazar = new HashMap<>();
            aReemplazar.put(mensajesError.getString("rercd.label.otrocom"), "OTRO");
            aReemplazar.put(mensajesError.getString("rercd.label.otrmotre"), "OTRO MR");
            String notasString = NotaParser.reemplazarDescripcionNotas(cadenaNotas, aReemplazar);
            int sizeTotalNotas = notasString.length() + 70;
            System.out.println("Notas Formato:" + notasString);
            System.out.println("Notas Formato - length:" + notasString.length());

 
            //Reconocimiento Paterno
            rcn.setReconocimientoPaterno(reconocimientoPaterno != null
                    ? (reconocimientoPaterno.equals("S") ? '1' : '0')
                    : '0');
            rcn.setFuncionarioReconocimiento(funcionarioReconocimiento);
            
            sesion.setAttribute("reconocimientoPaternoRRCN", rcn.getReconocimientoPaterno() != null
                                        ? rcn.tieneReconocimientoPaterno() : "");

            //Generales
            rcn.setNombreFuncionarioAutoriza(funcionarioAutoriza);

            String ipAddress = request.getHeader("X-FORWARDED-FOR");

            if (ipAddress == null) {
                ipAddress = request.getRemoteAddr();
            }

            JpaGenericController<Estados> jpaEstados = new JpaGenericController<Estados>(Estados.class);
            Estados estado = jpaEstados.find("GR");
            rcn.setEstadoProceso(estado);
            
            JpaGenericController<TipoEventoRCx> jpaTipoEventoRCx = new JpaGenericController<TipoEventoRCx>(TipoEventoRCx.class);
            TipoEventoRCx tipoEvento = jpaTipoEventoRCx.find("RS");
            rcn.setTipoEventoRCx(tipoEvento);
        
            rcn.setIpUsuario(ipAddress);
            rcn.setUsuario(sesion.getAttribute("login").toString());

            return rcn;
    }
    
    /**
     * Procesa la petición de reemplazar un registro civil de nacimiento.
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
     *
     * Modificado: incluir la validacion para el motivo de reemlpazo cuando pasa
     * dos veces por e servidor Autor: Sergio Andres Reyes Lopez Fecha:
     * 06-01-2016
     *
     */
    private void prepararDatosReemplazoRCN(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        boolean grabado = false;
        Boolean generarLibVarios = false;
        HttpSession sesion = request.getSession(true);

        Locale currentLocale;

        if (sesion.getAttribute("language") != null && !sesion.getAttribute("language").toString().isEmpty()) {
            currentLocale = new Locale(sesion.getAttribute("language").toString());
        } else {
            currentLocale = new Locale("ES");
        }

        sesion.setAttribute("pedirParticula", request.getParameter("pedirParticula"));
        sesion.setAttribute("grabarParticula", request.getParameter("grabarParticula"));
        sesion.setAttribute("asignarNuip", request.getParameter("asignarNuip"));
        sesion.setAttribute("serialAreemplazarRCN", request.getParameter("serial"));
        sesion.setAttribute("fechaInscripcionRCN", request.getParameter("fechaInscripcion"));

        String descDocAntecedente = sesion.getAttribute("descDocAntecedente").toString();

        String particulaBase = (String) sesion.getAttribute("particula-sv");

        Oficina o = (Oficina) sesion.getAttribute("oficina");
        String usuario = (String) sesion.getAttribute("login");

        CtrlReemplazoRCN controlReemplazo = new CtrlReemplazoRCN(currentLocale, particulaBase, o, usuario);

        String redireccion;
        String link;
        String charset = "iso-8859-1";

        String modulo = request.getParameter("modulo");
        String item = request.getParameter("item");

        String asignarNuipStr = request.getParameter("asignarNuip");
        Boolean asignarNuip = /*signarNuipStr != null && asignarNuipStr.equals("S") ? Boolean.TRUE :*/ Boolean.FALSE;

        String grabarParticula = request.getParameter("grabarParticula");

        Boolean validarNAFS = request.getParameter("validarNAFS") != null && request.getParameter("validarNAFS").equals("S")
                ? Boolean.TRUE : Boolean.FALSE;

        String claseDocNacimiento = request.getParameter("claseDocNacimiento") != null && !request.getParameter("claseDocNacimiento").isEmpty()
                ? request.getParameter("claseDocNacimiento")
                : request.getParameter("claseDocNacimientoH") != null && !request.getParameter("claseDocNacimientoH").isEmpty()
                ? request.getParameter("claseDocNacimientoH") : null;

        String numDocNacimiento = request.getParameter("numDocNacimiento");
        String apellido1Nacimiento = request.getParameter("apellido1Nacimiento");
        String particulaNacimiento = request.getParameter("particulaNacimiento") != null && !request.getParameter("particulaNacimiento").isEmpty()
                ? request.getParameter("particulaNacimiento")
                : request.getParameter("particulaNacimientoH") != null && !request.getParameter("particulaNacimientoH").isEmpty()
                ? request.getParameter("particulaNacimientoH") : particulaBase;
        String apellido2Nacimiento = request.getParameter("apellido2Nacimiento");
        String nombre1Nacimiento = request.getParameter("nombre1Nacimiento");
        String nombre2Nacimiento = request.getParameter("nombre2Nacimiento");
        String sexo = request.getParameter("sexo") != null && !request.getParameter("sexo").isEmpty()
                ? request.getParameter("sexo")
                : request.getParameter("sexoH") != null && !request.getParameter("sexoH").isEmpty()
                ? request.getParameter("sexoH") : null;

        apellido1Nacimiento = apellido1Nacimiento != null ? apellido1Nacimiento.replace("'", "\'") : apellido1Nacimiento;
        apellido2Nacimiento = apellido2Nacimiento != null ? apellido2Nacimiento.replace("'", "\'") : apellido2Nacimiento;
        nombre1Nacimiento = nombre1Nacimiento != null ? nombre1Nacimiento.replace("'", "\'") : nombre1Nacimiento;
        nombre2Nacimiento = nombre2Nacimiento != null ? nombre2Nacimiento.replace("'", "\'") : nombre2Nacimiento;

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

        String tipoFiliacion = request.getParameter("tipoFiliacion") != null ? request.getParameter("tipoFiliacion")
                : request.getParameter("tipoFiliacionH") != null ? request.getParameter("tipoFiliacionH") : null;

        String paisPrimeraNacionalidad = request.getParameter("paisPrimeraNacionalidad") != null ? request.getParameter("paisPrimeraNacionalidad")
                : request.getParameter("paisPrimeraNacionalidadH") != null ? request.getParameter("paisPrimeraNacionalidadH") : null;
        String paisSegundaNacionalidad = request.getParameter("paisSegundaNacionalidad") != null ? request.getParameter("paisSegundaNacionalidad")
                : request.getParameter("paisSegundaNacionalidadH") != null ? request.getParameter("paisSegundaNacionalidadH") : null;

        String paisNacimiento = request.getParameter("paisNacimiento") != null ? request.getParameter("paisNacimiento")
                : request.getParameter("paisNacimientoH") != null ? request.getParameter("paisNacimientoH") : null;
        String departamentoNacimiento = request.getParameter("departamentoNacimiento") != null ? request.getParameter("departamentoNacimiento")
                : request.getParameter("departamentoNacimientoH") != null ? request.getParameter("departamentoNacimientoH") : null;
        String municipioNacimiento = request.getParameter("municipioNacimiento") != null ? request.getParameter("municipioNacimiento")
                : request.getParameter("municipioNacimientoH") != null ? request.getParameter("municipioNacimientoH") : null;
        String corregimientoNacimiento = request.getParameter("corregimientoNacimiento") != null ? request.getParameter("corregimientoNacimiento")
                : request.getParameter("corregimientoNacimientoH") != null ? request.getParameter("corregimientoNacimientoH") : null;

        String numCertificadoNacido = request.getParameter("numCertificadoNacido");

        String claseDocMadre = request.getParameter("claseDocMadre") != null && !request.getParameter("claseDocMadre").isEmpty()
                ? request.getParameter("claseDocMadre")
                : request.getParameter("claseDocMadreH") != null && !request.getParameter("claseDocMadreH").isEmpty()
                ? request.getParameter("claseDocMadreH") : null;

        String numDocMadre = request.getParameter("numDocMadre");
        String apellido1Madre = request.getParameter("apellido1Madre");
        String particulaMadre = request.getParameter("particulaMadre") != null && !request.getParameter("particulaMadre").isEmpty()
                ? request.getParameter("particulaMadre")
                : request.getParameter("particulaMadreH") != null && !request.getParameter("particulaMadreH").isEmpty()
                ? request.getParameter("particulaMadreH") : particulaBase;

        String apellido2Madre = request.getParameter("apellido2Madre");
        String nombre1Madre = request.getParameter("nombre1Madre");
        String nombre2Madre = request.getParameter("nombre2Madre");

        String paisPrimeraNacionalidadM = request.getParameter("paisPrimeraNacionalidadMadre") != null
                ? request.getParameter("paisPrimeraNacionalidadMadre")
                : request.getParameter("paisPrimeraNacionalidadMadreH") != null ? request.getParameter("paisPrimeraNacionalidadMadreH") : null;
        String paisSegundaNacionalidadM = request.getParameter("paisSegundaNacionalidadMadre") != null
                ? request.getParameter("paisSegundaNacionalidadMadre")
                : request.getParameter("paisSegundaNacionalidadMadreH") != null ? request.getParameter("paisSegundaNacionalidadMadreH") : null;

        String claseDocPadre = request.getParameter("claseDocPadre") != null && !request.getParameter("claseDocPadre").isEmpty()
                ? request.getParameter("claseDocPadre")
                : request.getParameter("claseDocPadreH") != null && !request.getParameter("claseDocPadreH").isEmpty()
                ? request.getParameter("claseDocPadreH") : null;

        String numDocPadre = request.getParameter("numDocPadre");
        String apellido1Padre = request.getParameter("apellido1Padre");
        String apellido2Padre = request.getParameter("apellido2Padre");
        String nombre1Padre = request.getParameter("nombre1Padre");
        String nombre2Padre = request.getParameter("nombre2Padre");

        String paisPrimeraNacionalidadP = request.getParameter("paisPrimeraNacionalidadPadre") != null
                ? request.getParameter("paisPrimeraNacionalidadPadre")
                : request.getParameter("paisPrimeraNacionalidadPadreH") != null ? request.getParameter("paisPrimeraNacionalidadPadreH") : null;
        String paisSegundaNacionalidadP = request.getParameter("paisSegundaNacionalidadPadre") != null
                ? request.getParameter("paisSegundaNacionalidadPadre")
                : request.getParameter("paisSegundaNacionalidadPadreH") != null ? request.getParameter("paisSegundaNacionalidadPadreH") : null;

        String tipoDeclarante = request.getParameter("tipoDeclarante") != null
                ? request.getParameter("tipoDeclarante")
                : request.getParameter("tipoDeclaranteH");

        String tipoDeclaranteJuridico = request.getParameter("tipoDeclaranteJuridico") != null
                ? request.getParameter("tipoDeclaranteJuridicoH")
                : request.getParameter("tipoDeclaranteJuridicoH");
        String descDeclarante = request.getParameter("descDeclarante");
        String claseDocDeclarante = request.getParameter("claseDocDeclarante") != null && !request.getParameter("claseDocDeclarante").isEmpty()
                ? request.getParameter("claseDocDeclarante")
                : request.getParameter("claseDocDeclaranteH") != null && !request.getParameter("claseDocDeclaranteH").isEmpty()
                ? request.getParameter("claseDocDeclaranteH") : null;

        String numDocDeclarante = request.getParameter("numDocDeclarante");
        String apellido1Declarante = request.getParameter("apellido1Declarante");
        String particulaDeclarante = request.getParameter("particulaDeclarante") != null && !request.getParameter("particulaDeclarante").isEmpty()
                ? request.getParameter("particulaDeclarante")
                : request.getParameter("particulaDeclaranteH") != null && !request.getParameter("particulaDeclaranteH").isEmpty()
                ? request.getParameter("particulaDeclaranteH") : particulaBase;
        String apellido2Declarante = request.getParameter("apellido2Declarante");
        String nombre1Declarante = request.getParameter("nombre1Declarante");
        String nombre2Declarante = request.getParameter("nombre2Declarante");

        if (claseDocDeclarante != null && claseDocDeclarante.isEmpty()) {
            claseDocDeclarante = null;
        }

        String claseDocTestigo1 = request.getParameter("claseDocTestigo1") != null && !request.getParameter("claseDocTestigo1").isEmpty()
                ? request.getParameter("claseDocTestigo1")
                : request.getParameter("claseDocTestigo1H") != null && !request.getParameter("claseDocTestigo1H").isEmpty()
                ? request.getParameter("claseDocTestigo1H") : null;

        String numDocTestigo1 = request.getParameter("numDocTestigo1");
        String apellido1Testigo1 = request.getParameter("apellido1Testigo1");
        String particulaTestigo1 = request.getParameter("particulaTestigo1") != null && !request.getParameter("particulaTestigo1").isEmpty()
                ? request.getParameter("particulaTestigo1")
                : request.getParameter("particulaTestigo1H") != null && !request.getParameter("particulaTestigo1H").isEmpty()
                ? request.getParameter("particulaTestigo1H") : particulaBase;
        String apellido2Testigo1 = request.getParameter("apellido2Testigo1");
        String nombre1Testigo1 = request.getParameter("nombre1Testigo1");
        String nombre2Testigo1 = request.getParameter("nombre2Testigo1");

        String claseDocTestigo2 = request.getParameter("claseDocTestigo2") != null && !request.getParameter("claseDocTestigo2").isEmpty()
                ? request.getParameter("claseDocTestigo2")
                : request.getParameter("claseDocTestigo2H") != null && !request.getParameter("claseDocTestigo2H").isEmpty()
                ? request.getParameter("claseDocTestigo2H") : null;

        String numDocTestigo2 = request.getParameter("numDocTestigo2");
        String apellido1Testigo2 = request.getParameter("apellido1Testigo2");
        String particulaTestigo2 = request.getParameter("particulaTestigo2") != null && !request.getParameter("particulaTestigo2").isEmpty()
                ? request.getParameter("particulaTestigo2")
                : request.getParameter("particulaTestigo2H") != null && !request.getParameter("particulaTestigo2H").isEmpty()
                ? request.getParameter("particulaTestigo2H") : particulaBase;
        String apellido2Testigo2 = request.getParameter("apellido2Testigo2");
        String nombre1Testigo2 = request.getParameter("nombre1Testigo2");
        String nombre2Testigo2 = request.getParameter("nombre2Testigo2");

        String reconocimientoPaterno = request.getParameter("reconocimientoPaterno") != null && !request.getParameter("reconocimientoPaterno").isEmpty()
                ? request.getParameter("reconocimientoPaterno")
                : request.getParameter("reconocimientoPaternoH") != null && !request.getParameter("reconocimientoPaternoH").isEmpty()
                ? request.getParameter("reconocimientoPaternoH") : null;
        String funcionarioReconocimiento = request.getParameter("nombreFuncionarioReconocimiento");
        String funcionarioAutoriza = request.getParameter("nombreFuncionarioAutoriza");

        String mensaje = "";

        Rcn rcn = (Rcn) sesion.getAttribute("objetoRcnAReemplazar");
        if (rcn == null) {
            rcn = new Rcn();
        }
        sesion.setAttribute("descDeclaranteRS", descDeclarante);
        sesion.removeAttribute("motivosSegVuelta");

        try {
            ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesNacimiento", currentLocale);

            //Datos Oficina reportante
            Oficina oficina = (Oficina) sesion.getAttribute("oficina");
            rcn.setCodOficina(oficina != null ? oficina : null);
            rcn.setNombreFuncionarioAutoriza(oficina != null ? oficina.getFuncionarioResponsable() : null);

            rcn.setSerial(null);

            if (sesion.getAttribute("hFchInsripcionRRCN") != null) {
                String fchIns = request.getParameter("fechaInscripcion") != null ? request.getParameter("fechaInscripcion")
                        : request.getParameter("fechaInscripcionH") != null ? request.getParameter("fechaInscripcionH") : null;

                if (fchIns != null) {
                    rcn.setFechaInscripcion(DateOperations.getFecha(fchIns, DateOperations.DATE_FORMAT_DD_MM_YYYY));

                    Date fechaActual = DateOperations.getFecha(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY), DateOperations.DATE_FORMAT_DD_MM_YYYY);

                    if (rcn.getFechaInscripcion().after(fechaActual)) {
                        throw new Exception(mensajesError.getString("rrcn.val.error.fechainscripcion"));
                    }
                } else {
                    rcn.setFechaInscripcion(DateOperations.getFecha(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY), DateOperations.DATE_FORMAT_DD_MM_YYYY));
                }
            } else {
                rcn.setFechaInscripcion(DateOperations.getFecha(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY), DateOperations.DATE_FORMAT_DD_MM_YYYY));
            }

            //Datos inscrito
            rcn.setClaseDocIdentidadInscrito(claseDocNacimiento != null ? new ClaseDoc(claseDocNacimiento) : null);
            rcn.setNumeroDocIdentidadInscrito(numDocNacimiento);
            rcn.setPrimerApellidoInscrito(apellido1Nacimiento != null ? apellido1Nacimiento.toUpperCase().trim() : apellido1Nacimiento);

            //Partícula
            rcn.setParticulaInscrito(particulaNacimiento != null ? particulaNacimiento.toUpperCase().trim() : particulaNacimiento);

            if (sesion.getAttribute("hIdInscritoRRCN") != null && grabarParticula == null) {
                rcn.setParticulaInscrito(sesion.getAttribute("particula-sv") != null ? sesion.getAttribute("particula-sv").toString() : null);
            }

            rcn.setSegundoApellidoInscrito(apellido2Nacimiento != null ? apellido2Nacimiento.toUpperCase().trim() : apellido2Nacimiento);
            rcn.setPrimerNombreInscrito(nombre1Nacimiento != null ? nombre1Nacimiento.toUpperCase().trim() : nombre1Nacimiento);
            rcn.setSegundoNombreInscrito(nombre2Nacimiento != null ? nombre2Nacimiento.toUpperCase().trim() : nombre2Nacimiento);
            rcn.setSexo(sexo != null && !sexo.isEmpty() ? new Sexo(sexo) : null);

            rcn.setFechaNacimientoInscrito(fechaNacimiento != null && !fechaNacimiento.isEmpty()
                    ? DateOperations.getFecha(fechaNacimiento, DateOperations.DATE_FORMAT_DD_MM_YYYY) : null);
            rcn.setHoraNacimientoInscrito(horaNacimiento != null ? DateOperations.getFecha(horaNacimiento, DateOperations.TIME_FORMAT_HH_MM) : null);

            if (rcn.getFechaNacimientoInscrito() != null) {
                Date fechaActual = DateOperations.getFecha(DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY), DateOperations.DATE_FORMAT_DD_MM_YYYY);

                if (rcn.getFechaNacimientoInscrito().after(fechaActual)) {
                    throw new Exception(mensajesError.getString("exprcn.val.error.nacimientomayoractual"));
                }

                if (rcn.getFechaInscripcion() != null && rcn.getFechaNacimientoInscrito().after(rcn.getFechaInscripcion())) {
                    throw new Exception(mensajesError.getString("exprcn.val.error.nacimientomayor"));
                }
            }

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

            rcn.setNumCertificadoNacidoVivo(numCertificadoNacido);

            //padre
            rcn.setClaseDocIdentidadPadre(claseDocPadre != null ? new ClaseDoc(claseDocPadre) : null);
            rcn.setNumeroDocIdentidadPadre(numDocPadre);
            rcn.setPrimerNombrePadre(nombre1Padre != null ? nombre1Padre.toUpperCase().trim() : nombre1Padre);
            rcn.setSegundoNombrePadre(nombre2Padre != null ? nombre2Padre.toUpperCase().trim() : nombre2Padre);
            rcn.setPrimerApellidoPadre(apellido1Padre != null ? apellido1Padre.toUpperCase().trim() : apellido1Padre);
            rcn.setSegundoApellidoPadre(apellido2Padre != null ? apellido2Padre.toUpperCase().trim() : apellido2Padre);

            rcn.setPrimeraNacionalidadPadre(paisPrimeraNacionalidadP != null && paisPrimeraNacionalidadP.matches("\\d+")
                    ? new Pais(Integer.parseInt(paisPrimeraNacionalidadP)) : null);

            rcn.setSegundaNacionalidadPadre(paisSegundaNacionalidadP != null && paisSegundaNacionalidadP.matches("\\d+")
                    ? new Pais(Integer.parseInt(paisSegundaNacionalidadP)) : null);

            //madre
            rcn.setClaseDocIdentidadMadre(claseDocMadre != null ? new ClaseDoc(claseDocMadre) : null);
            rcn.setNumDocIdentidadMadre(numDocMadre);
            rcn.setPrimerNombreMadre(nombre1Madre != null ? nombre1Madre.toUpperCase().trim() : nombre1Madre);
            rcn.setSegundoNombreMadre(nombre2Madre != null ? nombre2Madre.toUpperCase().trim() : nombre2Madre);
            rcn.setPrimerApellidoMadre(apellido1Madre != null ? apellido1Madre.toUpperCase().trim() : apellido1Madre);
            rcn.setParticulaMadre(particulaMadre != null ? particulaMadre.toUpperCase().trim() : particulaMadre);
            rcn.setSegundoApellidoMadre(apellido2Madre != null ? apellido2Madre.toUpperCase().trim() : apellido2Madre);

            rcn.setPrimeraNacionalidadMadre(paisPrimeraNacionalidadM != null && paisPrimeraNacionalidadM.matches("\\d+")
                    ? new Pais(Integer.parseInt(paisPrimeraNacionalidadM)) : null);

            rcn.setSegundaNacionalidadMadre(paisSegundaNacionalidadM != null && paisSegundaNacionalidadM.matches("\\d+")
                    ? new Pais(Integer.parseInt(paisSegundaNacionalidadM)) : null);

            //Declarante
            rcn.setTipoDeclarante(!tipoDeclarante.isEmpty() ? tipoDeclarante.charAt(0) : null);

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

            //Notas
            mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
            MessageFormat formatter = new MessageFormat("", currentLocale);

            List<Notas> notas = new ArrayList<>();
            List<Integer> codNotas = new ArrayList<>();
            int numNotas;

            List<Notas> motivos;
            boolean hayMotiviosSession = false;
            List<Notas> notasSeg = (List<Notas>) sesion.getAttribute("motivosSegVuelta");
            if (notasSeg != null && !notasSeg.isEmpty()) {
                motivos = notasSeg;
                notas.addAll(motivos);
                hayMotiviosSession = true;
            } else {
                //Motivos de reemplazo
                motivos = (List<Notas>) sesion.getAttribute("motivosRRCN");
            }
            //Motivos de reemplazo
            motivos = (List<Notas>) sesion.getAttribute("motivosRRCN");
            List<Notas> notasMotivos = new ArrayList<>();
            //= (List<Notas>) sesion.getAttribute("notasMotivosRRCN");
            if (!hayMotiviosSession) {
                if (motivos != null && !motivos.isEmpty()) {
                    String nombreMotivo = "descrMotivo";
                    numNotas = 0;

                    for (Notas n : motivos) {
                        if (request.getParameter(nombreMotivo + n.getCodNota().toString()) != null
                                && !request.getParameter(nombreMotivo + n.getCodNota().toString()).isEmpty()) {
                            n.setDescripcionUsuario(request.getParameter(nombreMotivo + n.getCodNota().toString()));
                            codNotas.add(n.getCodNota());
                            numNotas++;
                            notasMotivos.add(n);
                        }
                        n.setTieneFirma(true);

                        notas.add(n);
                    }
                    sesion.removeAttribute("notasMotivosRRCN");
                    sesion.setAttribute("notasMotivosRRCN", notasMotivos);

                    if (numNotas < 1 && notasMotivos != null && !notasMotivos.isEmpty()) {
                        formatter.applyPattern(mensajesError.getString("notas.alert.descripcion"));

                        Object[] argumentosMensaje = {
                            motivos.get(0).getDescripcionNota()
                        };

                        throw new Exception(formatter.format(argumentosMensaje));
                    }
                    sesion.setAttribute("motivosSegVuelta", notas);
                }
            }
            //Notas obligatorias
            List<Notas> notasObligatorias = (List<Notas>) sesion.getAttribute("notasObligatoriasRRCN");

            if (notasObligatorias != null && !notasObligatorias.isEmpty()) {
                String nombreMotivo = "descrNotaObl";
                numNotas = 0;

                for (Notas n : notasObligatorias) {
                    if (!codNotas.contains(n.getCodNota())
                            && request.getParameter(nombreMotivo + n.getCodNota().toString()) != null
                            && !request.getParameter(nombreMotivo + n.getCodNota().toString()).isEmpty()) {
                        n.setDescripcionUsuario(request.getParameter(nombreMotivo + n.getCodNota().toString()));
                        n.setTieneFirma(true);
                        notas.add(n);
                        numNotas++;
                    }
                }

                if (numNotas < 1) {
                    formatter.applyPattern(mensajesError.getString("notas.alert.descripcion"));

                    Object[] argumentosMensaje = {
                        notasObligatorias.get(0).getDescripcionNota()
                    };

                    throw new Exception(formatter.format(argumentosMensaje));
                }
            }

            //Notas Opcionales
            List<Notas> listNotas = (List<Notas>) sesion.getAttribute("notasOpcionalesRRCN");

            if (listNotas != null && !listNotas.isEmpty()) {
                int num = listNotas.size();
                numNotas = 0;

                boolean tieneDescripcion = false;

                String fechaNota = DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYYMMDD);
                String codNota;
                String nombreNota = "descrNota";
                String descripcionNota = "";

                for (int i = 1; i <= num; i++) {
                    if (request.getParameter("nota" + i) != null && !request.getParameter("nota" + i).isEmpty()) {
                        numNotas++;

                        codNota = request.getParameter("nota" + i);

                        for (Notas n : listNotas) {
                            if (codNota.equals(String.valueOf(n.getCodNota()))) {
                                if (request.getParameter(nombreNota + i) != null && !request.getParameter(nombreNota + i).isEmpty()) {
                                    n.setFechaDeRegistro(fechaNota);
                                    n.setDescripcionUsuario(request.getParameter(nombreNota + i));
                                    n.setTieneFirma(true);
                                    notas.add(n);
                                    tieneDescripcion = true;
                                } else {
                                    descripcionNota = n.getDescripcionNota();
                                }
                                break;
                            }
                        }
                    }
                }

                if (numNotas < 1) {
                    throw new Exception(mensajesError.getString("notas.alert.seleccionar"));
                } else if (!tieneDescripcion) {
                    formatter.applyPattern(mensajesError.getString("notas.alert.descripcion"));

                    Object[] argumentosMensaje = {
                        descripcionNota
                    };

                    throw new Exception(formatter.format(argumentosMensaje));
                }
            }

            //Descripción del documento antecedente 
            if (!rcn.getTipoDocAntecedente().getCodTipoDocAntecedente().equals(PropertyGetter.getConfigProperty("CERTIFICADO_MÉDICO_NACIDO_VIVO")) && !descDocAntecedente.equals("")) {
                Notas n = new Notas();
                n.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO")));
                n.setDescripcionUsuario(rcn.getTipoDocAntecedente().getCodTipoDocAntecedente() + " - " + descDocAntecedente);
                n.setTieneFirma(true);
                notas.add(n);
            }

            if (rcn.getTipoDeclarante().toString().equals(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO")) && !descDeclarante.equals("")) {
                Notas n = new Notas();
                n.setCodNota(Integer.parseInt(PropertyGetter.getConfigProperty("OTRO_COMENTARIO")));
                n.setDescripcionUsuario(rcn.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() + " - " + descDeclarante);
                n.setTieneFirma(true);
                notas.add(n);
            }

            for (Notas n : notas) {
                n.setFechaDeRegistro(null);
            }

            //Se asignan las notas.
            rcn.setNotas(NotaParser.notaToString(notas));
            rcn.setNotasIRG(NotaParser.notaToStringIRG(notas));

            // Notas que se mostraran en el reporte
            List<Notas> stringToNotas = NotaParser.stringToNotas(rcn.getNotas());

            String cadenaNotas = NotaParser.obtenerNotasString(stringToNotas);

            Map<String, String> aReemplazar = new HashMap<>();
            aReemplazar.put(mensajesError.getString("rercd.label.otrocom"), "OTRO");
            aReemplazar.put(mensajesError.getString("rercd.label.otrmotre"), "OTRO MR");
            String notasString = NotaParser.reemplazarDescripcionNotas(cadenaNotas, aReemplazar);
            int sizeTotalNotas = notasString.length() + 70;
            System.out.println("Notas Formato:" + notasString);
            System.out.println("Notas Formato - length:" + notasString.length());

             if (sesion.getAttribute("Antecedente") != null) {
                rcn.setTipoDocAntecedente(new TipoDocAntecedente(sesion.getAttribute("Antecedente").toString()));
            }

            //Reconocimiento Paterno
            rcn.setReconocimientoPaterno(reconocimientoPaterno != null
                    ? (reconocimientoPaterno.equals("S") ? '1' : '0')
                    : null);
            rcn.setFuncionarioReconocimiento(funcionarioReconocimiento);

            //Generales
            rcn.setNombreFuncionarioAutoriza(funcionarioAutoriza);

            String ipAddress = request.getHeader("X-FORWARDED-FOR");

            if (ipAddress == null) {
                ipAddress = request.getRemoteAddr();
            }

            rcn.setIpUsuario(ipAddress);
            rcn.setUsuario(sesion.getAttribute("login").toString());

            if (!NotasUtilities.isLogitudPermitidaNota("rcn", sizeTotalNotas)) {
                formatter.applyPattern(mensajesError.getString("comunes.exceso.notas"));
                Object[] argumentosMensaje = {NotasUtilities.numCaracteresExcedente("rcn", sizeTotalNotas)};
                throw new Exception(formatter.format(argumentosMensaje));
            }

            grabado = controlReemplazo.grabarRegistroReemplazoRCN(rcn, Integer.parseInt(item), asignarNuip, sesion, validarNAFS);
            mensaje = controlReemplazo.getMsgResultado()
                    + (asignarNuip ? controlReemplazo.getNuipAsignadoMsg() : "");

            if (grabado) {

                generarLibVarios = iniciarLibroVarios(rcn, request, response);
                if (generarLibVarios) {
                    return;
                }

                sesion.setAttribute("motivosSegVuelta", null);
                sesion.setAttribute("operacionRRCNV", "B");
                sesion.setAttribute("rRCNImprimirBorrador", true);
                sesion.setAttribute("rRCNGrabar", false);
                sesion.setAttribute("r_RCN_IB", rcn);
            }
        } catch (Exception ex) {
            grabado = false;

            ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
            mensaje = mensajesError.getString("grabar.reemplazo.error") + " " + ex.getMessage();
            Logger.getLogger(ServletReemplazoRCN.class.getName()).log(Level.SEVERE, "prepararDatosReemplazoRCN", ex);
        } finally {
            if (!grabado) {
                sesion.setAttribute("mensajeRRcn", mensaje != null ? mensaje.replace("'", "\\'") : mensaje);
                sesion.setAttribute("operacionRRCNV", "G");
                sesion.setAttribute("horaActualRRCN", DateOperations.getFechaActual(DateOperations.TIME_FORMAT_HH_MM));

                sesion.setAttribute("objetoRcnAReemplazar", rcn);
            } else {
                ResourceBundle mensajes = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes", currentLocale);
                sesion.setAttribute("mensajeRRcn", mensajes.getString("grabado.ok") + "\\n" + mensaje);
            }

            if (rcn.getTipoDeclarante() != null
                    && (rcn.getTipoDeclarante().toString().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_NATURAL"))
                    || rcn.getTipoDeclarante().toString().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DECLARANTE_JURIDICO")))) {
                sesion.setAttribute("tipoDeclaranteJuridicoRRCN", rcn.getTipoDeclarante() != null
                        ? rcn.tipoDeclaranteJuridico() : "");
            } else {
                sesion.removeAttribute("tipoDeclaranteJuridicoRRCN");
            }

            sesion.setAttribute("horaNacimiento", horaNacimiento);

            if (!generarLibVarios) {
                redireccion = "reemplazoRcn.jsp?modulo=%s&item=%s";

                link = String.format(redireccion,
                        URLEncoder.encode(modulo, charset),
                        URLEncoder.encode(item, charset));

                response.sendRedirect(response.encodeRedirectURL(link));
            } else {
                if (grabado) {
                    controlReemplazo.cancelarReemplazo(sesion);
                    sesion.removeAttribute("mensajeRRcn");
                }
            }
        }
    }

    /**
     * Modificar el restado del registro a PD e iniciar el proceso de expedición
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
        sesion.setAttribute("MensajeLibroVarios", "grabado.ok");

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
     * reemplazado.</p>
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

        String mensaje = "";

        HttpSession sesion = request.getSession(true);

        try {
            Rcn r = (Rcn) sesion.getAttribute("r_RCN_IB");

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
            sesion.setAttribute("rRCNImprimirBorrador", true);
            sesion.setAttribute("rRCNGrabar", false);

            Object[] argumentosMensaje = {e.getMessage()};
            formatter.applyPattern(mensajes.getString("impresion.error.impresion"));
            mensaje = formatter.format(argumentosMensaje);

            Logger.getLogger(ServletReemplazoRCN.class.getName()).log(Level.SEVERE, "Imprimir borrador Reemplazo RCN", e);
        } finally {
            //se eliminan los objetos de la sesión.
            new CtrlReemplazoRCN(currentLocale, "", null, null).cancelarReemplazo(sesion);

            sesion.removeAttribute("r_RCN_IB");
            sesion.removeAttribute("rRCNImprimirBorrador");
            sesion.removeAttribute("rRCNGrabar");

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
            sesion.removeAttribute("expRcn");
            sesion.removeAttribute("expRcnValidado");
            sesion.removeAttribute("descDocAntecedente");
            sesion.removeAttribute("excluirFiliacionRRCN");

            sesion.removeAttribute("sexoMadre");
            sesion.removeAttribute("sexoPadre");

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
    
    /**
     *
     * Complementa los códigos según su longitud de la base de datos y lo
     * retorna a la creación de la ruta física de los archivos.
     *
     * @param codigo código a convertir
     * @param digitos digitod a relanar
     * @return Cadena ajustada con ceros a la izquierda
     *
     * Fecha Creación: 23/02/2016
     */
    public String ajustarLongitud(String codigo, Integer digitos) {

        Integer longitud = digitos - codigo.length();
        String complemento = "";

        for (int i = 0; i < longitud; i++) {
            complemento = complemento + "0";
        }

        codigo = complemento + codigo;

        return codigo;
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
        verificarPeticionReemplazoRCN(request, response);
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
        verificarPeticionReemplazoRCN(request, response);
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Encargado de realizar el proceso de reemplazo de serial en RCN";
    }// </editor-fold>

}
