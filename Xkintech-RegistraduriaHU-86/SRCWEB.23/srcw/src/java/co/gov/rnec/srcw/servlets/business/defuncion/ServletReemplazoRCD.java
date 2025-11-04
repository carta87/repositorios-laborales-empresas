/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.servlets.business.defuncion;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;
import java.util.ResourceBundle;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import co.gov.rnec.srcw.business.defuncion.ReemplazoRCD;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ActualizacionesSirc;
import co.gov.rnec.srcw.model.FormularioValidaciones;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Notas;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.utilities.DateOperations;
import co.gov.rnec.srcw.utilities.NotaParser;
import java.net.URLEncoder;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpSession;
import co.gov.rnec.srcw.utilities.NumDocValidations;

/**
 * <p>
 * Servlet usado para capturar la información a validar para la expedición de un
 * reemplazo de registro civil de defunción.
 * <br>
 * Fecha de Creación: 15/05/2013
 * </p>
 *
 * @author Leonardo Herrera Rojas
 */
public class ServletReemplazoRCD extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void verificarPeticion(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=iso-8859-1");
        boolean sircwebRegistro=false;
        boolean sircRegistro=false;
        boolean continuar=true;
        String msgResultado;

        Oficina o = (Oficina) request.getSession(true).getAttribute("oficina");
        String usuario = (String) request.getSession(true).getAttribute("login");

        //variables desde el formulario
        String operacion = request.getParameter("operacion");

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

        //--
        ReemplazoRCD registro = new ReemplazoRCD(currentLocale, o, usuario);
        NumDocValidations valNumDoc = new NumDocValidations(new Locale(PropertyGetter.getConfigProperty("IDIOMA_BASE")));

        if (operacion != null) {
            //Operaciones de calidacion de los dos primeros pasos del procesos
            if (operacion.equals("VL-1") || operacion.equals("VL-2")) {
                request.getSession(true).removeAttribute("r_RCD_IB");
                request.getSession(true).removeAttribute("rRCDImprimirBorrador");
                request.getSession(true).removeAttribute("operacionRRCDV");
                request.getSession(true).removeAttribute("descAntecedenteRRCD");
                request.getSession(true).removeAttribute("motivosRRCD");
                request.getSession(true).removeAttribute("camposMostrarRRCD");
                request.getSession(true).removeAttribute("antecedenteRRCD");
                request.getSession(true).removeAttribute("listaNotasRRCD");
                request.getSession(true).removeAttribute("strMotivosRRCD");

                String enlace;

                String link = "reemplazorcd.jsp";
                String charset = "iso-8859-1";
                FormularioValidaciones validacion;
                boolean existeSerial = false;
                boolean estadovalido=false;
                boolean existeEstado = false;
                boolean existeDeclarante = true;
                String estado = "";
                String instancia = "";

                String modulo = request.getParameter("modulo");
                String item = request.getParameter("item");

                //variables de la aplicacion
                String serial = request.getParameter("serial");
                String fechaInscripcion = request.getParameter("fechaInscripcion");
                String camposMostrar = request.getParameter("camposMostrar");

                try {
                    String estadoProceso="";
                    Rcd rcd;
                    SircRCD sircrcd = null;
                    //validar existencia del serial, la fecha y el estado
                    JpaGenericController<FormularioValidaciones> daoValidaciones
                            = new JpaGenericController<>(FormularioValidaciones.class, JpaGenericController.SRCW);

                    request.getSession(true).setAttribute("fechaActual", DateOperations.getFechaActual(DateOperations.DATE_FORMAT_DD_MM_YYYY));
                    Date fechaInscripciond = fechaInscripcion != null && !fechaInscripcion.isEmpty()
                            ? DateOperations.getFecha(fechaInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY)
                            : null;
                    rcd = registro.buscarSerialRCD(serial,fechaInscripciond);
                    if (rcd != null) {
                        estadoProceso=rcd.getEstadoProceso().getDescripcion().trim();
                        sircwebRegistro=true;
                        
                        if (DateOperations.getFechaFormateada(rcd.getFechaInscripcion(), "dd/MM/yyyy").equals(fechaInscripcion)) {
                           existeSerial = true;
                           estadovalido=true;
                           estado = rcd.getEstadoProceso().getDescripcion().trim();
                           validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                                   new String[]{"idItem", "campo", "dato"},
                                   Integer.parseInt(item), "RCD", "VL-1");
                           if (validacion != null) {
                               if (Arrays.asList(validacion.getContenido().split(",")).contains(rcd.getEstadoProceso().getCodEstados())) {
                                   existeEstado = true;
                               }
                           }
                       }

                    }

                    sircrcd = registro.buscarSerialSIRCRCD(serial,
                            DateOperations.getFecha(fechaInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY));

                    if (sircrcd != null) {
                        if (sircrcd.getEstado() == null) {
                            existeSerial = false;
                        }else {
                            String estadoValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_VALIDO");
                            String estadoAnomaloValido = PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_VALIDO");
                            String estadoReemplazadoValido =PropertyGetter.getConfigProperty("SIRC_ESTADO_REEMPLAZADO_VALIDO");
                            String estadoAnomaloReemplazadoValido =PropertyGetter.getConfigProperty("SIRC_ESTADO_ANOMALO_REEMPLAZADO_VALIDO");
                            
                            if(!(sircrcd.getEstado().equals(estadoValido) || sircrcd.getEstado().equals(estadoAnomaloValido)
                            || sircrcd.getEstado().equals(estadoReemplazadoValido) || sircrcd.getEstado().equals(estadoAnomaloReemplazadoValido))){
                                estadovalido=false;
                                estado = sircrcd.getEstado();
                            }else{
                                sircRegistro=true;
                                existeSerial = true;
                                estado = sircrcd.getEstado();
                                validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                                        new String[]{"idItem", "campo", "dato"},
                                        Integer.parseInt(item), "SIRCRCD", "VL-1");
                                if (validacion != null) {
                                    if (Arrays.asList(validacion.getContenido().split(",")).contains(sircrcd.getEstado())) {
                                        existeEstado = true;
                                    }
                                }
                            }
                        }
                        //Ajuste para municipios de Colombia
                        if (sircrcd.getCorregDefuncion() != null) {
                            if (sircrcd.getCorregDefuncion() > 0) {
                                JpaGenericController<Correg> daoCorreg = new JpaGenericController<Correg>(Correg.class);
                                Correg correg = daoCorreg.find("Correg.findByIdDeptoMpioCorreg", new String[]{"depto", "mpio", "codCorreg"}, sircrcd.getDeptoDefuncion(), sircrcd.getMpioDefuncion(), sircrcd.getCorregDefuncion());
                                sircrcd.setCorregDefuncion(correg.getIdCorreg());
                            }
                        }

                        JpaGenericController<Pais> daoPais = new JpaGenericController<Pais>(Pais.class);
                        Pais pais = daoPais.find("Pais.findByCodPais", new String[]{"codPais"}, sircrcd.getPaisDefuncion());
                        if (pais != null) {
                            if (pais.getTieneDpto()) {
                                Mpio mpio = buscarMpioColombia(sircrcd.getPaisDefuncion(), sircrcd.getDeptoDefuncion(), sircrcd.getMpioDefuncion());
                                if (mpio != null) {
                                    sircrcd.setMpioDefuncion(mpio.getCodMpio());
                                }
                            }
                        }
                    }
                    if(!(sircRegistro || sircwebRegistro) && continuar){
                        formatter.applyPattern(mensajesError.getString("rercd.error.noexisteserial"));
                        Object[] argumentosMensaje = {serial, fechaInscripcion};
                        msgResultado = formatter.format(argumentosMensaje);
                        enlace = "reemplazorcd.jsp"
                                + "?modulo=%s"
                                + "&item=%s"
                                + "&mensajeRespuesta=%s"
                                + "&fechaInscripcion="
                                + "&serial=";
                        link = String.format(enlace,
                                URLEncoder.encode(modulo, charset),
                                URLEncoder.encode(item, charset),
                                URLEncoder.encode(msgResultado, charset));
                        continuar=false;
                    }else{
                        if(sircwebRegistro==true && sircRegistro==false){
                            String nuevoEstado="";
                            boolean entrar=true;
                            
                            for(int i=0;i<estadoProceso.length();i++){
                                entrar=true;
                                if((estadoProceso.charAt(i))=='á' && entrar){
                                    nuevoEstado=nuevoEstado+"\\u00E1";
                                    entrar=false;
                                }
                                if((estadoProceso.charAt(i))=='é' && entrar){
                                    nuevoEstado=nuevoEstado+"\\u00E9";
                                    entrar=false;
                                }
                                if((estadoProceso.charAt(i))=='í' && entrar){
                                    nuevoEstado=nuevoEstado+"\\u00ED";
                                    entrar=false;
                                }if((estadoProceso.charAt(i))=='ó' && entrar){
                                    nuevoEstado=nuevoEstado+"\\u00F3";
                                    entrar=false;
                                }
                                if((estadoProceso.charAt(i))=='ú' && entrar){
                                    nuevoEstado=nuevoEstado+"\\u00FA";
                                    entrar=false;
                                }
                                if(entrar){
                                    nuevoEstado=nuevoEstado+estadoProceso.charAt(i);
                                }
                            }
                            
                            msgResultado=PropertyGetter.getLanguegeProperty("prercdR.error.estadoNoII");
                            msgResultado=msgResultado.replace("{0}", nuevoEstado.trim());
                            
                            enlace = "reemplazorcd.jsp"
                                    + "?modulo=%s"
                                    + "&item=%s"
                                    + "&mensajeRespuesta=%s";
                            link = String.format(enlace,
                                    URLEncoder.encode(modulo, charset),
                                    URLEncoder.encode(item, charset),
                                    URLEncoder.encode(msgResultado, charset));
                            RequestDispatcher dispatcher = request.getRequestDispatcher(response.encodeRedirectURL(link));
                            dispatcher.forward(request, response);
                            continuar=false;
                        }
                    }

                    if (continuar==true) {
                        if (operacion.equals("VL-1")) {
                            enlace = "reemplazorcd.jsp"
                                    + "?modulo=%s"
                                    + "&item=%s"
                                    + "&serial=%s"
                                    + "&fechaInscripcion=%s"
                                    + "&operacion=VL-2";
                            link = String.format(enlace,
                                    URLEncoder.encode(modulo, charset),
                                    URLEncoder.encode(item, charset),
                                    URLEncoder.encode(serial, charset),
                                    URLEncoder.encode(fechaInscripcion, charset));
                        }
                        
                        if (operacion.equals("VL-2")) {
                            String numNotas = request.getParameter("numNotas");
                            StringBuilder motivos = new StringBuilder();
                            
                            JpaGenericController<ClaseDoc> jpaClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                            List<ClaseDoc> claseDoc = jpaClaseDoc.findEntities();
                            String cadenaClaseDoc = "";
                            String cadenaDescClaseDoc = "";
                            for (int i = 0; i < claseDoc.size(); i++) {
                                cadenaClaseDoc = cadenaClaseDoc + "-" + claseDoc.get(i).getClaseDoc();
                                cadenaDescClaseDoc = cadenaDescClaseDoc + "-" + claseDoc.get(i).getDescripcion().replace("\n", "").replace("\r", "");
                            }
                            
                            //Declarantes Juridicos
                            JpaGenericController<TipoDeclaranteJuridicoRCx> daoTDJRCx
                                    = new JpaGenericController<TipoDeclaranteJuridicoRCx>(TipoDeclaranteJuridicoRCx.class);
                            
                            List<TipoDeclaranteJuridicoRCx> lista = daoTDJRCx.findQuery("TipoDeclaranteJuridicoRCx.findByIdImplicadoRCx",
                                    new String[]{"tipoRC", "tipoEventoRCx"},
                                    PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"),
                                    PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"));
                            
                            List<TipoDeclaranteJuridico> declarantesJuridicos = new ArrayList<TipoDeclaranteJuridico>();
                            
                            for (TipoDeclaranteJuridicoRCx t : lista) {
                                declarantesJuridicos.add(t.getTipoDeclaranteJuridico());
                            }
                            
                            String declaranteJuridico = "";
                            
                            if (sircrcd != null && sircrcd.getTipoDeclaranteJuridico() != null && !sircrcd.getTipoDeclaranteJuridico().equals("")) {
                                declaranteJuridico = sircrcd.getTipoDeclaranteJuridico();
                            } else if (rcd != null && rcd.getTipoDeclaranteJuridico() != null) {
                                declaranteJuridico = rcd.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico();
                            }
                            
                            // Notas
                            if (numNotas != null && numNotas.matches("\\d+")) {
                                int num = Integer.parseInt(numNotas);
                                String sep = Character.toString((char) 124);
                                String nota;
                                String tempNotasConfirmar = PropertyGetter.getConfigProperty("NOTAS_REEMPLAZO_D_CONFIRMAR");
                                List<String> notasConfirmar = Arrays.asList(tempNotasConfirmar.split(","));
                                
                                String notaCorreccionDeclarante = PropertyGetter.getConfigProperty("NOTA_CORRECCION_DECLARANTE");
                                boolean tieneNotaDeclarante = false;
                                
                                for (int i = 0; i < num; i++) {
                                    nota = request.getParameter("nota" + i);
                                    
                                    if (nota != null && !nota.isEmpty()) {
                                        motivos.append(!motivos.toString().isEmpty() ? sep : "");
                                        motivos.append(nota);
                                        
                                        if (notasConfirmar.contains(nota)) {
                                            request.getSession(true).setAttribute("reconfirmarRRCD", "S");
                                        }
                                        
                                        if (nota.trim().equalsIgnoreCase(notaCorreccionDeclarante.trim())) {
                                            tieneNotaDeclarante = true;
                                        }
                                    }
                                }
                                
                                /* Por FAE 50 2015 si no aplica no se muestra
                                if (!tieneNotaDeclarante) {
                                    boolean esta = false;
                                    
                                    for (TipoDeclaranteJuridico t : declarantesJuridicos) {
                                        if (t.getCodTipoDeclaranteJuridico().trim().equalsIgnoreCase(declaranteJuridico.trim())) {
                                            esta = true;
                                            break;
                                        }
                                    }
                                    
                                    if (!esta) {
                                        JpaGenericController<TipoDeclaranteJuridico> daoD
                                                = new JpaGenericController<TipoDeclaranteJuridico>(TipoDeclaranteJuridico.class);
                                        
                                        TipoDeclaranteJuridico tDJ = daoD.find(declaranteJuridico.toUpperCase());
                                        
                                        if (tDJ != null) {
                                            declarantesJuridicos.add(tDJ);
                                        }
                                    }
                                }*/
                            }
                            
                            String antecedente = request.getParameter("tipoDocAntecednte");
                            String descAntecedente = request.getParameter("descAntecedente").toLowerCase();
                            String descAntecedenteNota = request.getParameter("descAntecedenteNota");
                            char[] caracteres = descAntecedente.toCharArray();
                            caracteres[0] = Character.toUpperCase(caracteres[0]);
                            // el -2 es para evitar una excepción al caernos del arreglo
                            for (int i = 0; i < descAntecedente.length() - 2; i++) // Es 'palabra'
                            {
                                if (caracteres[i] == ' ' || caracteres[i] == '.' || caracteres[i] == ',') // Reemplazamos
                                {
                                    caracteres[i + 1] = Character.toUpperCase(caracteres[i + 1]);
                                }
                            }
                            descAntecedente = new String(caracteres);
                            
                            String listaNotas = request.getParameter("listaNotas");
                            
                            if (sircrcd != null) {
                                sircrcd.setTipoDeclaranteJuridico("");
                                sircrcd.setClaseDocIdentidadDenunciante("");
                                sircrcd.setNumDocIdentidadDenunciante("");
                                sircrcd.setApellido1Denunciante("");
                                sircrcd.setApellido2Denunciante("");
                                sircrcd.setNombre1Denunciante("");
                                sircrcd.setNombre2Denunciante("");
                                
                                if (sircrcd.getFechaDefuncion() != null) {
                                    request.getSession(true).setAttribute("fechaDefuncionRRCD",
                                            DateOperations.getFechaFormateada(sircrcd.getFechaDefuncion(), DateOperations.DATE_FORMAT_DD_MM_YYYY));
                                }
                                if (sircrcd.getHoraDefuncion() != null) {
                                    request.getSession(true).setAttribute("horaDefuncionRRCD", sircrcd.getHoraDefuncion());
                                }
                                
                                sircrcd.setNotas(sircrcd.getNotas() != null ? sircrcd.getNotas().replace("'", "\\'") : null);
                                request.getSession(true).setAttribute("registro", sircrcd);
                                instancia = "sircrcd";
                            }
                            if (rcd != null) {
                                rcd.setTipoDeclaranteJuridico(null);
                                rcd.setClaseDocIdentidadDenunciante(null);
                                rcd.setNumDocIdentidadDenunciante("");
                                rcd.setApellido1Denunciante("");
                                rcd.setApellido2Denunciante("");
                                rcd.setNombre1Denunciante("");
                                rcd.setNombre2Denunciante("");
                                
                                if (rcd.getFechaDefuncion() != null) {
                                    request.getSession(true).setAttribute("fechaDefuncionRRCD",
                                            DateOperations.getFechaFormateada(rcd.getFechaDefuncion(), DateOperations.DATE_FORMAT_DD_MM_YYYY));
                                }
                                if (rcd.getHoraDefuncion() != null) {
                                    request.getSession(true).setAttribute("horaDefuncionRRCD",
                                            DateOperations.getFechaFormateada(rcd.getHoraDefuncion(), DateOperations.TIME_FORMAT_HH_MM));
                                }
                                
                                rcd.setNotas(rcd.getNotas() != null ? rcd.getNotas().replace("'", "\\'") : null);
                                request.getSession(true).setAttribute("registro", rcd);
                                instancia = "rcd";
                            }
                            List<Notas> strNotasMotivos = NotaParser.getNotasPorMotivoIds(motivos.toString());
                            String strMotivos = NotaParser.obtenerNotasString(strNotasMotivos);
                            strMotivos = strMotivos.substring(0,strMotivos.indexOf("null"));
                            
                            enlace = "expedirreemplazorcd.jsp"
                                    + "?modulo=%s"
                                    + "&item=%s"
                                    + "&serial=%s"
                                    + "&fechaInscripcion=%s"
                                    + "&instancia=%s"
                                    + "&motivos=%s"
                                    + "&camposMostrar=%s"
                                    + "&antecedente=%s"
                                    + "&listaNotas=%s"
                                    + "&textoAntecedente=%s"
                                    + "&descAntecedenteNota=%s"
                                    + "&cadenaclasedoc=%s"
                                    + "&cadenadescclasedoc=%s"
                                    + "&operacion=VL-2";
                            link = String.format(enlace,
                                    URLEncoder.encode(modulo, charset),
                                    URLEncoder.encode(item, charset),
                                    URLEncoder.encode(serial, charset),
                                    URLEncoder.encode(fechaInscripcion, charset),
                                    URLEncoder.encode(instancia, charset),
                                    URLEncoder.encode(motivos.toString(), charset),
                                    URLEncoder.encode(camposMostrar, charset),
                                    URLEncoder.encode(antecedente, charset),
                                    URLEncoder.encode(listaNotas, charset),
                                    URLEncoder.encode(descAntecedente, charset),
                                    URLEncoder.encode(descAntecedenteNota, charset),
                                    URLEncoder.encode(cadenaClaseDoc, charset),
                                    URLEncoder.encode(cadenaDescClaseDoc, charset));
                            
                            request.getSession(true).setAttribute("declarantesJuridicosRRCD", declarantesJuridicos);
                            request.getSession(true).setAttribute("declaranteJuridicoRRCD", declaranteJuridico);
                            request.getSession(true).setAttribute("descAntecedenteRRCD", descAntecedente);
                            request.getSession(true).setAttribute("descAntecedenteNotaRRCD", descAntecedenteNota);
                            request.getSession(true).setAttribute("motivosRRCD", motivos);
                            request.getSession(true).setAttribute("strMotivosRRCD", strMotivos);
                            request.getSession(true).setAttribute("camposMostrarRRCD", camposMostrar);
                            request.getSession(true).setAttribute("antecedenteRRCD", antecedente);
                            request.getSession(true).setAttribute("listaNotasRRCD", listaNotas);
                            request.getSession(true).setAttribute("sinInformacionRRCD", PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"));
                            request.getSession(true).setAttribute("validarClasesRRCD", PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA") + ";"
                                    + PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD") + ";"
                                    + PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_REGISTRO_CIVIL"));
                        }
                    }
                    
                    RequestDispatcher dispatcher = request.getRequestDispatcher(response.encodeRedirectURL(link));
                    dispatcher.forward(request, response);
                } catch (Exception e) {
                    Logger.getLogger(ServletReemplazoRCD.class.getName()).log(Level.SEVERE, "verificarPeticion - Error al validar el formulario", e);

                    msgResultado = mensajesError.getString("rercd.error.validarformulario");
                    enlace = "reemplazorcd.jsp"
                            + "?modulo=%s"
                            + "&item=%s"
                            + "&mensajeRespuesta=%s";
                    link = String.format(enlace,
                            URLEncoder.encode(modulo, charset),
                            URLEncoder.encode(item, charset),
                            URLEncoder.encode(msgResultado, charset));
                    RequestDispatcher dispatcher = request.getRequestDispatcher(response.encodeRedirectURL(link));
                    dispatcher.forward(request, response);
                }
            }
            
            //Operacion para validar si existe el ciudadano ingresado
            if (operacion.equals("informacionCiudadano")) {
                PrintWriter salida = response.getWriter();
                String claseDocIdentidad = request.getParameter("claseDocIdentidad");
                String numDocIdentidad = request.getParameter("numDocIdentidad");
                String item = request.getParameter("item");
                String implicado = request.getParameter("implicado");
                
                salida.println(registro.getInformacionCiudadano(item, claseDocIdentidad, numDocIdentidad, implicado));
            }
            
            //Listar las notas actuales del registro civil
            if (operacion.equals("listarNotas")) {
                PrintWriter salida = response.getWriter();
                String notas = request.getParameter("notas");
                salida.println(registro.listasNotas(notas));
            }
            
            //Preparar datos y guardar
            if (operacion.equals("G")) {
                actualizar(request, response);
            }
            
            //Impresión de borrador.
            if (operacion.equals("B")) {
                imprimirBorrador(request, response);
            }
        }
    }

    /**
     * Preparar y actualizar información
     * 
     * <p>Modificado:  incluir la información adicional del documento  antecedente 
     *                 como una nota</p>
     * <p>Autor:       Leonardo Herrera Rojas</p>
     * <p>Fecha        03-18-2015</p>
     * 
     * <p>Modificado:  incluir la información adicional del declarante jurídico 
     *                 como una nota</p>
     * <p>Autor:       Leonardo Herrera Rojas</p>
     * <p>Fecha        03-18-2015</p>
     * 
     * <p>Modificado:  no se modifique el tipo de evento del registro reemplazado</p>
     * <p>Autor:       Leonardo Herrera Rojas</p>
     * <p>Fecha        03-22-2015</p>
     * 
     * <p>Modificado: Se agrega la captura y paso de las inconsistencias en registro origen.</p>
     * <p>Leonardo Reyes - 01-06-2015</p>
     * 
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void actualizar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=iso-8859-1");

        Locale currentLocale;
        if (request.getSession(true).getAttribute("language") != null && !request.getSession(true).getAttribute("language").toString().isEmpty()) {
            currentLocale = new Locale(request.getSession(true).getAttribute("language").toString());
        } else {
            currentLocale = new Locale("ES");
        }
        ResourceBundle mensajesError = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.MensajesDefuncion", currentLocale);

        Oficina o = (Oficina) request.getSession(true).getAttribute("oficina");
        String usuario = (String) request.getSession(true).getAttribute("login");

        String msgResultado = "";
        boolean grabado = false;

        ReemplazoRCD procesos = new ReemplazoRCD(currentLocale, o, usuario);

        String declaranteJuridico = "";
        List<TipoDeclaranteJuridico> declarantesJuridicos = new ArrayList<TipoDeclaranteJuridico>();

        //instancia para el nuevo registro
        Rcd rcd = new Rcd();
        Boolean generarLibVarios = false;
         
        String modulo = request.getParameter("modulo");
        String item = request.getParameter("item");
        FormularioValidaciones validacion;
        String serial = request.getParameter("serial");
        String fechaInscripcionOri = request.getParameter("fechaInscripcionOri");
        String fechaInscripcion = request.getParameter("fechaInscripcion");
        String inconsistenciasR = request.getParameter("inconsistenciasR");

        Oficina oficina = (Oficina) request.getSession().getAttribute("oficina");

        String ipAddress = request.getHeader("X-FORWARDED-FOR");
        if (ipAddress == null) {
            ipAddress = request.getRemoteAddr();
        }

        try {
            //verificar el origen del serial a rremplazar
            String instancia = request.getParameter("instancia");
            if (instancia.equals("rcd")) {
                //actualizar el registro existente 
                Date fechaInscripciond = fechaInscripcion != null && !fechaInscripcion.isEmpty()
                            ? DateOperations.getFecha(fechaInscripcion, DateOperations.DATE_FORMAT_DD_MM_YYYY)
                            : null;
                Rcd registro = procesos.buscarSerialRCD(serial,fechaInscripciond);
                Estados estado = new Estados("IN");
                registro.setEstadoProceso(estado);
                //TipoEventoRCx tipoEvento = new TipoEventoRCx("RS");
                //registro.setTipoEventoRCx(tipoEvento);
                registro.setFechaYHoraGrabacion(new Date());
                registro.setUsuario(request.getSession().getAttribute("login").toString());
                registro.setFechaAnulacion(new Date());
                registro.setUsuarioAnulacion(request.getSession().getAttribute("login").toString());
                procesos.grabarRcd(registro, false);
                //rcd = registro;
                //rcd.setIdRCD(null);
            } else {
                SircRCD registro = procesos.buscarSerialSIRCRCD(serial,
                        DateOperations.getFecha(fechaInscripcionOri, DateOperations.DATE_FORMAT_DD_MM_YYYY));
                rcd.setCodOficinaRCD(new Oficina(registro.getCodOficina()));
                //verificar si el serial se encuentra en la tabla actualizacionesSIRC
                //ActualizacionesSirc actSirc = null;
                ActualizacionesSirc actSirc = new ActualizacionesSirc();
                Date fechaInscripcionDate = DateOperations.getFecha(fechaInscripcionOri, "dd/MM/yyyy");
                actSirc = procesos.buscarSerialActualizacionesSirc(serial, fechaInscripcionDate);
                //si no existe el registrop crearlo
                if (actSirc != null) {
                    actSirc.setFechaYHoraGrabacion(new Date());
                    actSirc.setEstadoProceso(new Estados("IN"));
                    TipoEventoRCx tipoEvento = new TipoEventoRCx("RS");
                    actSirc.setTipoEventoRCx(tipoEvento);

                    actSirc.setIpUsuario(ipAddress);
                    actSirc.setUsuario(request.getSession().getAttribute("login").toString());
                    procesos.grabarActualizacionesSirc(actSirc, false);
                } else {
                    actSirc = new ActualizacionesSirc();
                    actSirc.setCodOficina(oficina.getCodOficina());
                    actSirc.setTipoRC("RCD");
                    actSirc.setSerial(serial);
                    actSirc.setFechaInscripcion(fechaInscripcionDate);
                    actSirc.setFechaYHoraGrabacion(new Date());
                    actSirc.setEstadoProceso(new Estados("IN"));
                    TipoEventoRCx tipoEvento = new TipoEventoRCx("RS");
                    actSirc.setTipoEventoRCx(tipoEvento);
                    actSirc.setIpUsuario(ipAddress);
                    actSirc.setUsuario(request.getSession().getAttribute("login").toString());
                    procesos.grabarActualizacionesSirc(actSirc, true);
                }

            }

            //actualizar datos y grabar el nuevo registro
            rcd.setSerial(null);
            rcd.setTipoEventoRCx(new TipoEventoRCx("RS"));
            rcd.setEstadoProceso(new Estados("GR"));

            NumDocValidations valNumDoc = new NumDocValidations(new Locale(PropertyGetter.getConfigProperty("IDIOMA_BASE")));

            rcd.setFechaInscripcion(DateOperations.getFecha(request.getParameter("fechaInscripcion"), "dd/MM/yyyy"));
            if (request.getParameter("claseDocIdentidadFallecidoO") != null && !request.getParameter("claseDocIdentidadFallecidoO").isEmpty()) {
                rcd.setClaseDocIdentidadFallecido(new ClaseDoc(request.getParameter("claseDocIdentidadFallecidoO")));
            }
            if (request.getParameter("claseDocIdentidadFallecido") != null && !request.getParameter("claseDocIdentidadFallecido").isEmpty()) {
                rcd.setClaseDocIdentidadFallecido(new ClaseDoc(request.getParameter("claseDocIdentidadFallecido")));
            }
            if (rcd.getClaseDocIdentidadFallecido() != null) {
                rcd.setNumDocIdentidadFallecido(valNumDoc.completarNumDoc(rcd.getClaseDocIdentidadFallecido().getClaseDoc(), request.getParameter("numDocIdentidadFallecido")));
            } else {
                rcd.setNumDocIdentidadFallecido(request.getParameter("numDocIdentidadFallecido"));
            }
            rcd.setApellido1Fallecido(request.getParameter("apellido1Fallecido"));
            rcd.setApellido2Fallecido(request.getParameter("apellido2Fallecido"));
            rcd.setNombre1Fallecido(request.getParameter("nombre1Fallecido"));
            rcd.setNombre2Fallecido(request.getParameter("nombre2Fallecido"));
            if (request.getParameter("particulaFallecidoO") != null && !request.getParameter("particulaFallecidoO").isEmpty()) {
                rcd.setParticulaFallecido(request.getParameter("particulaFallecidoO"));
            }
            if (request.getParameter("particulaFallecido") != null && !request.getParameter("particulaFallecido").isEmpty()) {
                rcd.setParticulaFallecido(request.getParameter("particulaFallecido"));
            }
            if (request.getParameter("sexoO") != null && !request.getParameter("sexoO").isEmpty()) {
                rcd.setSexo(new Sexo(request.getParameter("sexoO")));
            }
            if (request.getParameter("sexo") != null && !request.getParameter("sexo").isEmpty()) {
                rcd.setSexo(new Sexo(request.getParameter("sexo")));
            }

            if (request.getParameter("tipoDeclaranteO") != null && !request.getParameter("tipoDeclaranteO").isEmpty()) {
                rcd.setTipoDeclarante(request.getParameter("tipoDeclaranteO").charAt(0));
            }
            if (request.getParameter("tipoDeclarante") != null && !request.getParameter("tipoDeclarante").isEmpty()) {
                rcd.setTipoDeclarante(request.getParameter("tipoDeclarante").charAt(0));
            }

            if (request.getParameter("claseDocIdentidadDenuncianteO") != null && !request.getParameter("claseDocIdentidadDenuncianteO").isEmpty()) {
                rcd.setClaseDocIdentidadDenunciante(new ClaseDoc(request.getParameter("claseDocIdentidadDenuncianteO")));
            }
            if (request.getParameter("claseDocIdentidadDenunciante") != null && !request.getParameter("claseDocIdentidadDenunciante").isEmpty()) {
                rcd.setClaseDocIdentidadDenunciante(new ClaseDoc(request.getParameter("claseDocIdentidadDenunciante")));
            }
            if (request.getParameter("numDocIdentidadDenunciante") != null && !request.getParameter("numDocIdentidadDenunciante").isEmpty()) {
                if (rcd.getClaseDocIdentidadDenunciante() != null) {
                    rcd.setNumDocIdentidadDenunciante(valNumDoc.completarNumDoc(rcd.getClaseDocIdentidadDenunciante().getClaseDoc(), request.getParameter("numDocIdentidadDenunciante")));
                } else {
                    rcd.setNumDocIdentidadDenunciante(request.getParameter("numDocIdentidadDenunciante"));
                }
            }
            if (request.getParameter("apellido1Denunciante") != null && !request.getParameter("apellido1Denunciante").isEmpty()) {
                rcd.setApellido1Denunciante(request.getParameter("apellido1Denunciante"));
            }
            if (request.getParameter("apellido2Denunciante") != null && !request.getParameter("apellido2Denunciante").isEmpty()) {
                rcd.setApellido2Denunciante(request.getParameter("apellido2Denunciante"));
            }
            if (request.getParameter("nombre1Denunciante") != null && !request.getParameter("nombre1Denunciante").isEmpty()) {
                rcd.setNombre1Denunciante(request.getParameter("nombre1Denunciante"));
            }
            if (request.getParameter("nombre2Denunciante") != null && !request.getParameter("nombre2Denunciante").isEmpty()) {
                rcd.setNombre2Denunciante(request.getParameter("nombre2Denunciante"));
            }
            if (request.getParameter("particulaDenuncianteO") != null && !request.getParameter("particulaDenuncianteO").isEmpty()) {
                rcd.setParticulaDenunciante(request.getParameter("particulaDenuncianteO"));
            }
            if (request.getParameter("particulaDenunciante") != null && !request.getParameter("particulaDenunciante").isEmpty()) {
                rcd.setParticulaDenunciante(request.getParameter("particulaDenunciante"));
            }
            String tipoDeclaranteJuridico = "";
            if (request.getParameter("tipoDeclaranteJuridicoO") != null && !request.getParameter("tipoDeclaranteJuridicoO").isEmpty()) {
                rcd.setTipoDeclaranteJuridico(new TipoDeclaranteJuridico(request.getParameter("tipoDeclaranteJuridicoO")));
                tipoDeclaranteJuridico = request.getParameter("tipoDeclaranteJuridicoO");
            }
            if (request.getParameter("tipoDeclaranteJuridico") != null && !request.getParameter("tipoDeclaranteJuridico").isEmpty()) {
                rcd.setTipoDeclaranteJuridico(new TipoDeclaranteJuridico(request.getParameter("tipoDeclaranteJuridico")));
                tipoDeclaranteJuridico = request.getParameter("tipoDeclaranteJuridico");
            }

            //rcd.setClaseDocIdentidadTestigo1(new ClaseDoc("SI"));
            if (request.getParameter("claseDocIdentidadT1O") != null && !request.getParameter("claseDocIdentidadT1O").isEmpty()) {
                rcd.setClaseDocIdentidadTestigo1(new ClaseDoc(request.getParameter("claseDocIdentidadT1O")));
            }
            if (request.getParameter("claseDocIdentidadT1") != null && !request.getParameter("claseDocIdentidadT1").isEmpty()) {
                rcd.setClaseDocIdentidadTestigo1(new ClaseDoc(request.getParameter("claseDocIdentidadT1")));
            }
            if (rcd.getClaseDocIdentidadTestigo1() != null) {
                rcd.setNumDocIdentidadTestigo1(valNumDoc.completarNumDoc(rcd.getClaseDocIdentidadTestigo1().getClaseDoc(), request.getParameter("numDocIdentidadT1")));
            } else {
                rcd.setNumDocIdentidadTestigo1(request.getParameter("numDocIdentidadT1"));
            }
            rcd.setApellido1Testigo1(request.getParameter("apellido1T1"));
            rcd.setApellido2Testigo1(request.getParameter("apellido2T1"));
            rcd.setNombre1Testigo1(request.getParameter("nombre1T1"));
            rcd.setNombre2Testigo1(request.getParameter("nombre2T1"));

            if (request.getParameter("particulaTestigo1O") != null && !request.getParameter("particulaTestigo1O").isEmpty()) {
                rcd.setParticulaTestigo1(request.getParameter("particulaTestigo1O"));
            }
            if (request.getParameter("particulaTestigo1") != null && !request.getParameter("particulaTestigo1").isEmpty()) {
                rcd.setParticulaTestigo1(request.getParameter("particulaTestigo1"));
            }

            //rcd.setClaseDocIdentidadTestigo2(new ClaseDoc("SI"));
            if (request.getParameter("claseDocIdentidadT2O") != null && !request.getParameter("claseDocIdentidadT2O").isEmpty()) {
                rcd.setClaseDocIdentidadTestigo2(new ClaseDoc(request.getParameter("claseDocIdentidadT2O")));
            }
            if (request.getParameter("claseDocIdentidadT2") != null && !request.getParameter("claseDocIdentidadT2").isEmpty()) {
                rcd.setClaseDocIdentidadTestigo2(new ClaseDoc(request.getParameter("claseDocIdentidadT2")));
            }
            if (rcd.getClaseDocIdentidadTestigo2() != null) {
                rcd.setNumDocIdentidadTestigo2(valNumDoc.completarNumDoc(rcd.getClaseDocIdentidadTestigo2().getClaseDoc(), request.getParameter("numDocIdentidadT2")));
            } else {
                rcd.setNumDocIdentidadTestigo2(request.getParameter("numDocIdentidadT2"));
            }
            rcd.setApellido1Testigo2(request.getParameter("apellido1T2"));
            rcd.setApellido2Testigo2(request.getParameter("apellido2T2"));
            rcd.setNombre1Testigo2(request.getParameter("nombre1T2"));
            rcd.setNombre2Testigo2(request.getParameter("nombre2T2"));

            if (request.getParameter("particulaTestigo2O") != null && !request.getParameter("particulaTestigo2O").isEmpty()) {
                rcd.setParticulaTestigo2(request.getParameter("particulaTestigo2O"));
            }
            if (request.getParameter("particulaTestigo2") != null && !request.getParameter("particulaTestigo2").isEmpty()) {
                rcd.setParticulaTestigo2(request.getParameter("particulaTestigo2"));
            }

            //lugar de defuncion
            if (request.getParameter("paisDefuncionH") != null && !request.getParameter("paisDefuncionH").isEmpty() && !request.getParameter("paisDefuncionH").equals("0")) {
                rcd.setPaisDefuncion(new Pais(Integer.parseInt(request.getParameter("paisDefuncionH"))));
            }
            if (request.getParameter("departamentoDefuncionH") != null && !request.getParameter("departamentoDefuncionH").isEmpty() && !request.getParameter("departamentoDefuncionH").equals("0")) {
                rcd.setDeptoDefuncion(new Depto(Short.parseShort(request.getParameter("departamentoDefuncionH"))));
            }
            if (request.getParameter("municipioDefuncionH") != null && !request.getParameter("municipioDefuncionH").isEmpty() && !request.getParameter("municipioDefuncionH").equals("0")) {
                rcd.setMpioDefuncion(new Mpio(Integer.parseInt(request.getParameter("municipioDefuncionH"))));
            }
            if (request.getParameter("corregimientoDefuncionH") != null && !request.getParameter("corregimientoDefuncionH").isEmpty()) {
                rcd.setCorregDefuncion(new Correg(Integer.parseInt(request.getParameter("corregimientoDefuncionH"))));
            }
            //reemplzar lugar si los campos estan habilitados 
            if (request.getParameter("paisDefuncion") != null && !request.getParameter("paisDefuncion").isEmpty()) {
                rcd.setPaisDefuncion(new Pais(Integer.parseInt(request.getParameter("paisDefuncion"))));
            }
            if (request.getParameter("departamentoDefuncion") != null && !request.getParameter("departamentoDefuncion").isEmpty()) {
                rcd.setDeptoDefuncion(new Depto(Short.parseShort(request.getParameter("departamentoDefuncion"))));
            }
            if (request.getParameter("municipioDefuncion") != null && !request.getParameter("municipioDefuncion").isEmpty()) {
                rcd.setMpioDefuncion(new Mpio(Integer.parseInt(request.getParameter("municipioDefuncion"))));
            }
            if (request.getParameter("corregimientoDefuncion") != null && !request.getParameter("corregimientoDefuncion").isEmpty()) {
                rcd.setCorregDefuncion(new Correg(Integer.parseInt(request.getParameter("corregimientoDefuncion"))));
            }

            if (rcd.getPaisDefuncion() != null) {
                if (rcd.getDeptoDefuncion() == null) {
                    rcd.setDeptoDefuncion(new Depto(Short.parseShort("0")));
                }
            }

            rcd.setFechaDefuncion(DateOperations.getFecha(request.getParameter("fechaDefuncion"), "dd/MM/yyyy"));
            if (request.getParameter("horaDefuncion") != null && !request.getParameter("horaDefuncion").isEmpty()) {
                rcd.setHoraDefuncion(DateOperations.getFecha("0000-00-00 " + request.getParameter("horaDefuncion") + ":00", DateOperations.DATE_FORMAT_YYYY_MM_DD_HH_MM_SS));
            }

            rcd.setNombresInspector(request.getParameter("nombreInspector"));
            rcd.setCargoInspector(request.getParameter("cargoInspector"));

            rcd.setJuzgado(request.getParameter("juzgado"));
            if (request.getParameter("fechaSentencia") != null && !request.getParameter("fechaSentencia").isEmpty()) {
                rcd.setFechaSentencia(DateOperations.getFecha(request.getParameter("fechaSentencia"), "dd/MM/yyyy"));
            } else {
                rcd.setFechaSentencia(null);
            }
            
            rcd.setNumCertificadoDefuncion(request.getParameter("numCertificadoDefuncion"));
            
            rcd.setNombresFuncionario(request.getParameter("nombreFuncionario"));
            rcd.setCargoFuncionario(request.getParameter("cargoFuncionario"));
            
            // Notas
            StringBuilder notas = null;
            StringBuilder notasIRG = null;
            String numNotas = request.getParameter("numNotas");
            String sep = Character.toString((char) 124);
            String fechaNota = DateOperations.getFechaActual(DateOperations.DATE_FORMAT_YYYYMMDD);

            JpaGenericController<FormularioValidaciones> daoValidaciones
                    = new JpaGenericController<>(FormularioValidaciones.class, JpaGenericController.SRCW);

            //Nota asociada a la correción de oficina de inscripción
            validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "campo", "dato"},
                    Integer.parseInt(item), "notaCorOficina", "VL-GUARDAR");

            String contenido = "";
            if (validacion != null) {
                contenido = validacion.getContenido();
            }
            String corOficina = contenido;

            //Corrección de oras notas
            rcd.setNotas("");
            rcd.setNotasIRG("");
            validacion = daoValidaciones.find("FormularioValidaciones.findByFormularioDatos",
                    new String[]{"idItem", "campo", "dato"},
                    Integer.parseInt(item), "otrasNotas", "VL-GUARDAR");

            contenido = "";
            if (validacion != null) {
                contenido = validacion.getContenido();
            }
            String[] otrasNotas = contenido.split(",");

            String motivos = request.getParameter("motivos");
            String[] arryAotivos = motivos.split("\\|");
            for (int i = 0; i < arryAotivos.length; i++) {
                Boolean existe = false;
                for (String str : otrasNotas) {
                    if (arryAotivos[i].equals(str)) {
                        existe = true;
                    }
                }
                if (existe == false) {
                    if (rcd.getNotas() != null && !rcd.getNotas().isEmpty()) {
                        rcd.setNotas(rcd.getNotas() + sep + fechaNota + "=" + arryAotivos[i] + "==" + PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA"));
                        rcd.setNotasIRG(rcd.getNotasIRG() + sep + fechaNota + "=" + arryAotivos[i] + "=" + PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA"));
                    } else {
                        rcd.setNotas(fechaNota + "=" + arryAotivos[i] + "==" + PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA"));
                        rcd.setNotasIRG(fechaNota + "=" + arryAotivos[i] + "=" + PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA"));
                    }
                }
            }

            rcd.setCodOficinaRCD(oficina);
            rcd.setNombresFuncionarioAutoriza(request.getParameter("nombresFuncionarioAutoriza"));

            if (numNotas != null && numNotas.matches("\\d+")) {
                notas = new StringBuilder();
                notasIRG = new StringBuilder();
                //notas = null;
                int num = Integer.parseInt(numNotas);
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

            if (notas != null && !notas.toString().equals("")) {

                if (rcd.getNotas() != null && !rcd.getNotas().isEmpty()) {
                    rcd.setNotas(rcd.getNotas() + sep + notas.toString());
                    rcd.setNotasIRG(rcd.getNotasIRG() + sep + notasIRG.toString());
                } else {
                    rcd.setNotas(rcd.getNotas() + notas.toString());;
                    rcd.setNotasIRG(rcd.getNotasIRG() + notasIRG.toString());;
                }
            }

            //otras notas
            for (String str : otrasNotas) {
                if (request.getParameter("txtnota" + str) != null && !request.getParameter("txtnota" + str).isEmpty()) {
                    if (rcd.getNotas() != null && !rcd.getNotas().isEmpty()) {
                        rcd.setNotas(rcd.getNotas() + sep + fechaNota + "=" + str + "=" + request.getParameter("txtnota" + str) + "=" + PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA"));
                        rcd.setNotasIRG(rcd.getNotasIRG() + sep + fechaNota + "=" + str + "=" + PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA"));
                    } else {
                        rcd.setNotas(fechaNota + "=" + str + "=" + request.getParameter("txtnota" + str) + "=" + PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA"));
                        rcd.setNotasIRG(fechaNota + "=" + str + "=" + PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA"));
                    }
                }
            }
            
            if (request.getParameter("descAntecedenteNota") != null && !request.getParameter("descAntecedenteNota").isEmpty()) {
                rcd.setNotas(rcd.getNotas() + sep + fechaNota + "=" + PropertyGetter.getConfigProperty("OTRO_COMENTARIO") + "=" + request.getParameter("antecedente") + " - " + request.getParameter("descAntecedenteNota") + "=" + PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA"));
                rcd.setNotasIRG(rcd.getNotasIRG() + sep + fechaNota + "=" + PropertyGetter.getConfigProperty("OTRO_COMENTARIO") + "=" + PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA"));
            }
            
            if (request.getParameter("descDeclarante") != null && !request.getParameter("descDeclarante").isEmpty()) {
                rcd.setNotas(rcd.getNotas() + sep + fechaNota + "=" + PropertyGetter.getConfigProperty("OTRO_COMENTARIO") + "=" + tipoDeclaranteJuridico + " - " + request.getParameter("descDeclarante") + "=" + PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA"));
                rcd.setNotasIRG(rcd.getNotasIRG() + sep + fechaNota + "=" + PropertyGetter.getConfigProperty("OTRO_COMENTARIO") + "=" + PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA"));
            }
            
            if (instancia.equals("rcd")) {
                if (rcd.getNotas() != null && !rcd.getNotas().isEmpty()) {
                    String rcdNotas = rcd.getNotas();
                    String fecha = rcdNotas.substring(0, rcdNotas.indexOf("=") + 1);
                    rcdNotas = rcdNotas.replaceFirst(fecha, "");
                    String notaReemplazo = "74=Serial;" + ajustarLongitud(serial, 10) + ";Fecha de Inscripción;" 
                            + request.getParameter("fechaInscripcionOri").replaceAll("/", "") 
                            + "=" + PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA");
                    rcd.setNotas(fecha + notaReemplazo + "=" + rcdNotas + sep + fechaNota);
                    rcd.setNotasIRG(rcd.getNotasIRG() + sep + fechaNota + "=74=S");
                } else {
                    rcd.setNotas(fechaNota + "=74=Serial;" + ajustarLongitud(serial, 10) + ";Fecha de Inscripción;" + request.getParameter("fechaInscripcionOri").replaceAll("/", "") + "=" + PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA"));
                    rcd.setNotasIRG(fechaNota + "=74=S");
                }
            } else {
                if (rcd.getNotas() != null && !rcd.getNotas().isEmpty()) {
                    String rcdNotas = rcd.getNotas();
                    String fecha = rcdNotas.substring(0, rcdNotas.indexOf("=") + 1);
                    rcdNotas = rcdNotas.replaceFirst(fecha, "");
                    String notaReemplazo = "74=Serial;" + ajustarLongitud(getSerialSIRC(serial), 10) 
                            + ";Fecha de Inscripción;" + request.getParameter("fechaInscripcionOri").replaceAll("/", "") 
                            + "=" + PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA");
                    rcd.setNotas(fecha + notaReemplazo + "=" + rcdNotas + sep + fechaNota);
                    rcd.setNotasIRG(rcd.getNotasIRG() + sep + fechaNota + "=74=S");
                } else {
                    rcd.setNotas(fechaNota + "=74=Serial;" + ajustarLongitud(getSerialSIRC(serial), 10) + ";Fecha de Inscripción;" + request.getParameter("fechaInscripcionOri").replaceAll("/", "") + "=" + PropertyGetter.getConfigProperty("TEXTO_FIRMA_NOTA"));
                    rcd.setNotasIRG(fechaNota + "=74=S");
                }
            }
            
            //Declarantes Juridicos
            JpaGenericController<TipoDeclaranteJuridicoRCx> daoTDJRCx
                    = new JpaGenericController<>(TipoDeclaranteJuridicoRCx.class);
            
            List<TipoDeclaranteJuridicoRCx> lista = daoTDJRCx.findQuery("TipoDeclaranteJuridicoRCx.findByIdImplicadoRCx",
                    new String[]{"tipoRC", "tipoEventoRCx"},
                    PropertyGetter.getConfigProperty("TIPO_REGISTRO_DEFUNCION"),
                    PropertyGetter.getConfigProperty("TIPO_EVENTO_REEMPLAZO_SERIAL"));
            
            for (TipoDeclaranteJuridicoRCx t : lista) {
                declarantesJuridicos.add(t.getTipoDeclaranteJuridico());
            }
            
            if (rcd.getTipoDeclaranteJuridico() != null) {
                declaranteJuridico = rcd.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico();
            }
            
            List<Notas> listadoNotas = NotaParser.stringToNotas(rcd.getNotas());
            
            if (listadoNotas != null && !listadoNotas.isEmpty()) {
                String tempNotasConfirmar = PropertyGetter.getConfigProperty("NOTAS_REEMPLAZO_D_CONFIRMAR");
                List<String> notasConfirmar = Arrays.asList(tempNotasConfirmar.split(","));
                String notaCorreccionDeclarante = PropertyGetter.getConfigProperty("NOTA_CORRECCION_DECLARANTE");
                boolean tieneNotaDeclarante = false;

                for (Notas n : listadoNotas) {
                    if (notasConfirmar.contains(n.getCodNota().toString())) {
                        request.getSession(true).setAttribute("reconfirmarRRCD", "S");
                        break;
                    }

                    if (String.valueOf(n.getCodNota()).equalsIgnoreCase(notaCorreccionDeclarante.trim())) {
                        tieneNotaDeclarante = true;
                    }
                }

                if (!tieneNotaDeclarante && rcd.getTipoDeclaranteJuridico() != null) {
                    boolean esta = false;

                    for (TipoDeclaranteJuridico t : declarantesJuridicos) {
                        if (t.getCodTipoDeclaranteJuridico().trim().equalsIgnoreCase(declaranteJuridico.trim())) {
                            esta = true;
                            break;
                        }
                    }

                    if (!esta) {
                        JpaGenericController<TipoDeclaranteJuridico> daoD
                                = new JpaGenericController<TipoDeclaranteJuridico>(TipoDeclaranteJuridico.class);

                        TipoDeclaranteJuridico tDJ = daoD.find(declaranteJuridico.toUpperCase());

                        if (tDJ != null) {
                            declarantesJuridicos.add(tDJ);
                        }
                    }
                }
            }

            rcd.setDocAntecedente(new TipoDocAntecedente(request.getParameter("antecedente")));

            rcd.setInconsistenciaNombresInscrito(Boolean.parseBoolean(request.getParameter("inconsistenciaNombresInscrito")));
            rcd.setInconsistenciaNombresDenunciante(Boolean.parseBoolean(request.getParameter("inconsistenciaNombresDenunciante")));
            rcd.setInconsistenciaNombresTestigo1(Boolean.parseBoolean(request.getParameter("inconsistenciaNombresTestigo1")));
            rcd.setInconsistenciaNombresTestigo2(Boolean.parseBoolean(request.getParameter("inconsistenciaNombresTestigo2")));
            rcd.setInconsistenciaSexo(Boolean.parseBoolean(request.getParameter("inconsistenciaSexo")));
            
            if (inconsistenciasR != null && !inconsistenciasR.isEmpty()) {
                String [] listaIO = inconsistenciasR.split(",");
                StringBuilder codInconsistencias = new StringBuilder();
                
                for (int i = 0; i < listaIO.length; i++) {
                    codInconsistencias.append(i > 0 ? "," : "");
                    codInconsistencias.append(PropertyGetter.getConfigProperty(listaIO[i]));
                }
                
                rcd.setCamposInconsistencia(codInconsistencias.toString());
            }

            rcd.setIpUsuario(ipAddress);
            rcd.setUsuario(request.getSession().getAttribute("login").toString());
            rcd.setFechaYHoraGrabacion(new Date());

            grabado = procesos.grabarRcd(rcd, true);
            msgResultado = procesos.getMsgResultado();
            
            generarLibVarios = iniciarLibroVarios(rcd, request, response);
            if (generarLibVarios) {
                return;
            }
        } catch (Exception e) {
            Logger.getLogger(ServletReemplazoRCD.class.getName()).log(Level.SEVERE, "actualizar - Error al validar el formulario", e);

            String charset = "iso-8859-1";
            msgResultado = mensajesError.getString("rercd.error.grabacion");
            String enlace = "reemplazorcd.jsp"
                    + "?modulo=%s"
                    + "&item=%s"
                    + "&serial=%s"
                    + "&fechaInscripcion=%s"
                    + "&operacion=%s"
                    + "&mensajeRespuesta=%s";
            String link = String.format(enlace,
                    URLEncoder.encode(modulo, charset),
                    URLEncoder.encode(item, charset),
                    URLEncoder.encode("", charset),
                    URLEncoder.encode("", charset),
                    URLEncoder.encode("VL-1", charset),
                    URLEncoder.encode(msgResultado, charset));

            RequestDispatcher dispatcher = request.getRequestDispatcher(response.encodeRedirectURL(link));
            dispatcher.forward(request, response);
        } finally {
            if (!generarLibVarios) {
                String charset = "iso-8859-1";

                if (grabado) {
                    msgResultado = mensajesError.getString("rercd.grabacion.ok");

                    request.getSession(true).setAttribute("r_RCD_IB", rcd);
                    request.getSession(true).setAttribute("rRCDImprimirBorrador", true);
                    request.getSession(true).setAttribute("operacionRRCDV", "B");
                } else {
                    request.getSession(true).setAttribute("rRCDImprimirBorrador", "G");
                }

                if (rcd.getFechaDefuncion() != null) {
                    request.getSession(true).setAttribute("fechaDefuncionRRCD",
                            DateOperations.getFechaFormateada(rcd.getFechaDefuncion(), DateOperations.DATE_FORMAT_DD_MM_YYYY));
                }
                if (rcd.getHoraDefuncion() != null) {
                    request.getSession(true).setAttribute("horaDefuncionRRCD",
                            DateOperations.getFechaFormateada(rcd.getHoraDefuncion(), DateOperations.TIME_FORMAT_HH_MM));
                }

                request.getSession(true).setAttribute("declarantesJuridicosRRCD", declarantesJuridicos);
                request.getSession(true).setAttribute("declaranteJuridicoRRCD", declaranteJuridico);
                request.getSession(true).setAttribute("sinInformacionRRCD", PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_INFORMACION"));
                request.getSession(true).setAttribute("validarClasesRRCD", PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA") + ";"
                        + PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_TARJETA_IDENTIDAD") + ";"
                        + PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_REGISTRO_CIVIL"));
                request.getSession(true).setAttribute("registro", rcd);
                String instancia = "rcd";

                String descAntecedente = request.getSession(true).getAttribute("descAntecedenteRRCD").toString();
                String motivos = request.getSession(true).getAttribute("motivosRRCD").toString();
                String camposMostrar = request.getSession(true).getAttribute("camposMostrarRRCD").toString();
                String antecedente = request.getSession(true).getAttribute("antecedenteRRCD").toString();
                String listaNotas = request.getSession(true).getAttribute("listaNotasRRCD").toString();

                JpaGenericController<ClaseDoc> jpaClaseDoc = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                List<ClaseDoc> claseDoc = jpaClaseDoc.findEntities();
                String cadenaClaseDoc = "";
                String cadenaDescClaseDoc = "";

                for (int i = 0; i < claseDoc.size(); i++) {
                    cadenaClaseDoc = cadenaClaseDoc + "-" + claseDoc.get(i).getClaseDoc();
                    cadenaDescClaseDoc = cadenaDescClaseDoc + "-" + claseDoc.get(i).getDescripcion().replace("\n", "").replace("\r", "");
                }

                String enlace = "expedirreemplazorcd.jsp"
                        + "?modulo=%s"
                        + "&item=%s"
                        + "&serial=%s"
                        + "&fechaInscripcion=%s"
                        + "&instancia=%s"
                        + "&motivos=%s"
                        + "&camposMostrar=%s"
                        + "&antecedente=%s"
                        + "&listaNotas=%s"
                        + "&textoAntecedente=%s"
                        + "&cadenaclasedoc=%s"
                        + "&cadenadescclasedoc=%s"
                        + "&operacion=VL-2"
                        + "&mensajeRespuesta=%s"
                        + "&inconsistenciasR=%s";
                String link = String.format(enlace,
                        URLEncoder.encode(modulo, charset),
                        URLEncoder.encode(item, charset),
                        URLEncoder.encode(serial, charset),
                        URLEncoder.encode(fechaInscripcion, charset),
                        URLEncoder.encode(instancia, charset),
                        URLEncoder.encode(motivos, charset),
                        URLEncoder.encode(camposMostrar, charset),
                        URLEncoder.encode(antecedente, charset),
                        URLEncoder.encode(listaNotas, charset),
                        URLEncoder.encode(descAntecedente, charset),
                        URLEncoder.encode(cadenaClaseDoc, charset),
                        URLEncoder.encode(cadenaDescClaseDoc, charset),
                        URLEncoder.encode(msgResultado, charset),
                        URLEncoder.encode(inconsistenciasR != null ? inconsistenciasR : "", charset));

                RequestDispatcher dispatcher = request.getRequestDispatcher(response.encodeRedirectURL(link));
                dispatcher.forward(request, response);
            }    
        }
    }
    
    /**
     * Modificar el estado del registro a PD e iniciar el proceso de 
     * expedición del libro de varios
     * 
     * @param request
     * @param response 
     * 
     * Leonardo Herrera Rojas  -  04-20-2016
     */
    private Boolean iniciarLibroVarios(Rcd registro, HttpServletRequest request, final HttpServletResponse response) {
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
            Rcd r = (Rcd) sesion.getAttribute("r_RCD_IB");

            //Se busca el registro al cual se imprimira para optener las notas.
            if (r == null) {
                Object[] argumentosMensaje = {mensajes.getString("impresion.error.impresion.sindatos")};
                formatter.applyPattern(mensajes.getString("impresion.error.impresion.rcx"));
                mensaje = formatter.format(argumentosMensaje);
            } else {
                sesion.setAttribute("impresionBorradorTipoRC", Rcd.class.getSimpleName().toUpperCase());
                sesion.setAttribute("impresionBorradorRC", r.getIdRCD());
            }
        } catch (Exception e) {
            sesion.setAttribute("rRCDImprimirBorrador", true);

            Object[] argumentosMensaje = {e.getMessage()};
            formatter.applyPattern(mensajes.getString("impresion.error.impresion"));
            mensaje = formatter.format(argumentosMensaje);

            Logger.getLogger(ServletReemplazoRCD.class.getName()).log(Level.SEVERE, "Imprimir borrador Reemplazo RCD", e);
        } finally {
            //se eliminan los objetos de la sesión.
            sesion.removeAttribute("r_RCD_IB");
            sesion.removeAttribute("rRCDImprimirBorrador");
            sesion.removeAttribute("operacionRRCDV");
            sesion.removeAttribute("descAntecedenteRRCD");
            sesion.removeAttribute("motivosRRCD");
            sesion.removeAttribute("camposMostrarRRCD");
            sesion.removeAttribute("antecedenteRRCD");
            sesion.removeAttribute("listaNotasRRCD");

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
     * <p>
     * Método encargado de buscar el nombre del municipio mediante su
     * código.</p>
     *
     * @param codPais Código de pais
     * @param codDepto Código de departamento
     * @param codMunicipio Código del municipio del lugar a consultar.
     * @return String con el nombre del municipio
     */
    public Mpio buscarMpioColombia(Integer codPais, Short codDepto, Integer codMunicipio) {
        JpaGenericController<Mpio> daoMpio = new JpaGenericController<Mpio>(Mpio.class);
        Mpio datosMpio = daoMpio.find("Mpio.findByPaisMpioDepto",
                new String[]{"pais", "depto", "mpio"},
                codPais,
                codDepto,
                codMunicipio);
        return datosMpio;
    }

    /**
     * <p>
     * Agrega ceros a la izquierda del serial recibido hasta tener una cantidad
     * de dígitos establecida.</p>
     *
     * @param serial Serial a evaluar.
     *
     * @return serial con ceros a la izquierda.
     */
    private String getSerialSIRC(String serial) {
        String str = "";
        int cantDigitos = Integer.parseInt(PropertyGetter.getConfigProperty("DIGITOS_SERIAL_SIRC"));

        if (serial.length() < cantDigitos) {
            for (int i = 1; i <= (cantDigitos - serial.length()); i++) {
                str += "0";
            }
        }

        return str + serial;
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
        verificarPeticion(request, response);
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
        verificarPeticion(request, response);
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
