/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.servlets;

import co.gov.rnec.srcw.business.administrator.Menu;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SgrUsuarioDao;
import co.gov.rnec.srcw.dataaccess.dao.SgrUsuarioSesionDAO;
import co.gov.rnec.srcw.model.Ani;
import co.gov.rnec.srcw.model.FormularioValidaciones;
import co.gov.rnec.srcw.model.Ingreso;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.sgr.SgrOpcionMenu;
import co.gov.rnec.srcw.model.sgr.SgrRolesSistema;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.model.sgr.SgrUsuarioSesion;
import co.gov.rnec.srcw.utilities.DateOperations;
import com.itextpdf.text.log.SysoLogger;
import java.io.IOException;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 *
 * @author Jose Polo - 17/10/2018
 */
public class TareasPostAutenticacionServlet extends HttpServlet {

    /**
     * Objeto {
     *
     * @see java.util.ResourceBundle ResourceBundle} que apunta al archivo 
     * {
     * @see co.gov.rnec.srcw.languages.Mensajes Mensajes}
     */
    private static final ResourceBundle MENSAJESERROR = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes");
    /**
     * Mensaje que le dice al usuario que su clave vence hoy.
     */
    private static final String SIGNIN_CLAVE_VENCE = MENSAJESERROR.getString("signin.error.claveVence");
    /**
     * Mensaje que le dice al usuario que le queda un dia para cambiar la clave
     */
    private static final String SIGNIN_CLAVE_POR_VENCER_DIA = MENSAJESERROR.getString("signin.error.clavePorVencerDia");
    /**
     * Mensaje que le dice al usuario cuantos dias le quedan para cambiar la
     * clave
     */
    private static final String SIGNIN_CLAVE_POR_VENCER_DIAS = MENSAJESERROR.getString("signin.error.clavePorVencerDias");
    /**
     * Mensaje que se mostrara si ocurre un error en el sistema al iniciar
     * sesion.
     */
    private static final String SIGNIN_ERROR = MENSAJESERROR.getString("signin.error.errorValidacion");

    private static final ResourceBundle PARAMETROS_BUNDLE = ResourceBundle.getBundle("co.gov.rnec.srcw.config.SrcwConfig");

    /**
     * Codigo para la cedula de ciudadania
     */
    private static final String CEDULA_DE_CIUDADANIA = PARAMETROS_BUNDLE.getString("CEDULA_DE_CIUDADANIA");
    
    /** Atributo que permite habilitar para cambio de clave */
    private static final char CAMBIO_CLAVE = PARAMETROS_BUNDLE.getString("CAM_CLA").charAt(0);

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        String redireccion = "main.jsp";
        String mensaje = "";

        String loginUsuario;
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (!(authentication instanceof AnonymousAuthenticationToken)) {
                loginUsuario = authentication.getName();

                MessageFormat formatter = new MessageFormat("");

                SgrUsuarioDao usuarioDao = new SgrUsuarioDao();
                SgrUsuario usuario = usuarioDao.buscarUsuario(loginUsuario);

                Date fechaHoy = DateOperations.getFechaFormateada(DateOperations.DATE_FORMAT_YYYY_MM_DD, new Date());
                Date fechaExpClave = DateOperations.getFechaFormateada(DateOperations.DATE_FORMAT_YYYY_MM_DD, usuario.getFechaExpiracionClave());

                int i = 3;
                Calendar calendar = Calendar.getInstance();
                Date fechaTmp;
                
                if (usuario.getCambioClave() == CAMBIO_CLAVE) {
                    redireccion = "cambiaclavepv.jsf";
                } else if (fechaHoy.equals(fechaExpClave)) {
                    mensaje = SIGNIN_CLAVE_VENCE;
                } else {
                    while (i <= 3 && i > 0) {
                        calendar.setTime(fechaHoy);
                        calendar.add(Calendar.DAY_OF_MONTH, i);

                        fechaTmp = DateOperations.getFechaFormateada(DateOperations.DATE_FORMAT_YYYY_MM_DD, calendar.getTime());

                        if (fechaTmp != null && fechaExpClave.equals(fechaTmp)) {
                            Object[] argumentosMensaje = {
                                String.valueOf(i)
                            };

                            if (i > 1) {
                                formatter.applyPattern(SIGNIN_CLAVE_POR_VENCER_DIAS);
                            } else {
                                formatter.applyPattern(SIGNIN_CLAVE_POR_VENCER_DIA);
                            }
                            mensaje = formatter.format(argumentosMensaje);
                            break;
                        }

                        i--;
                    }
                }

                Oficina oficina = usuario.getIdOficina();
                Oficina oficinaOriginal = usuario.getIdOficina();
                boolean esMovil = oficina.isEsMovil();
                
                if (esMovil) {
                    JpaGenericController<Oficina> oficinaDao = new JpaGenericController<>(Oficina.class, JpaGenericController.SRCW);
                    oficina = oficinaDao.find(oficina.getCodOficinaAutoriza());
                    usuario.setIdOficina(oficina);
                }

                JpaGenericController<Mpio> mpioDao
                        = new JpaGenericController<>(Mpio.class, JpaGenericController.SRCW);

                String[] params = {"pais", "depto", "mpio"};

                Mpio mpioOficina = mpioDao.find("Mpio.findByLugar", params,
                        oficina.getPais(),
                        oficina.getDepto(),
                        oficina.getMpio());

                if ((usuario.getNombre() == null
                        || usuario.getNombre().isEmpty())
                        && usuario.getIdTipoDoc().getClaseDoc().equals(CEDULA_DE_CIUDADANIA)) {
                    JpaGenericController<Ani> aniDao = new JpaGenericController<>(Ani.class);
                    Ani usuarioAni = aniDao.find(Long.valueOf(usuario.getNumeroDocumento()));
                    if(usuarioAni != null){
                        usuario.setNombre(usuarioAni.getANINombre1()
                                +(usuarioAni.getANINombre2() != null && !usuarioAni.getANINombre2().isEmpty() ? " "+ usuarioAni.getANINombre2():"")
                                +" "+usuarioAni.getANIApellido1()
                                +(usuarioAni.getANIApellido2()!= null && !usuarioAni.getANIApellido2().isEmpty() ? " "+ usuarioAni.getANIApellido2():"")
                        );
                    }
                }

                HttpSession sesion = request.getSession(true);
                sesion.setAttribute("usuario", usuario);
                sesion.setAttribute("idusuario", usuario.getId());
                sesion.setAttribute("nombre", usuario.getNombre());
                //sesion.setAttribute("apellido", "");
                sesion.setAttribute("nombrecompleto", usuario.getNombre());
                sesion.setAttribute("identificacion", usuario.getNumeroDocumento());
                sesion.setAttribute("login", usuario.getLogin());
                //sesion.setAttribute("cargo", usuario.get);
                sesion.setAttribute("idgrupo", usuario.getIdGrupo().getId());
                sesion.setAttribute("grupo", usuario.getIdGrupo().getNombre());
                sesion.setAttribute("fechacreacion", usuario.getFechaCreacion());
                sesion.setAttribute("idestado", usuario.getIdEstado().getCodigo());
                sesion.setAttribute("fechainicio", usuario.getFechaInicio());
                sesion.setAttribute("fechaexpira", usuario.getFechaExpiracion());
                sesion.setAttribute("cambiaclave", usuario.getCambioClave() == (char) '1');
                //sesion.setAttribute("iniciales", usuarios.get(0).getCambiaClave());
                //sesion.setAttribute("usuariosistema", usuarios.get(0).getUsuarioSistema());
                sesion.setAttribute("oficina", oficina);
                sesion.setAttribute("codoficina", oficina.getCodOficina());
                sesion.setAttribute("tipoOficina", oficina.getTipoOficina().getTipoOficina());
                sesion.setAttribute("mpioOficina", mpioOficina);
                
                sesion.setAttribute("oficinaMovilOriginal", esMovil ? oficinaOriginal : null);
                
                sesion.setAttribute("validado", "SI");
                sesion.setAttribute("mensajerespuesta", mensaje);

                JpaGenericController<FormularioValidaciones> daoValidacion
                        = new JpaGenericController<>(FormularioValidaciones.class);
                FormularioValidaciones frmValidaciones = daoValidacion.find("FormularioValidaciones.findByFormularioDatos",
                        new String[]{"idItem", "dato", "campo"},
                        0, "parid", "particula-sv");

                if (frmValidaciones != null
                        && frmValidaciones.getContenido() != null) {
                    sesion.setAttribute("particula-sv", frmValidaciones.getContenido());
                }


                String url = request.getRequestURL().toString().replace(request.getServletPath(), "/");

                List<SgrOpcionMenu> opcionesMenuUsuario = new ArrayList<>();

                for (SgrRolesSistema rol : usuario.getSgrRolesSistemaList()) {
                    if (rol.getIdOpcionMenu() != null) {
                        opcionesMenuUsuario.add(rol.getIdOpcionMenu());
                    }
                }

                Menu menu = new Menu(url);
                sesion.setAttribute("menuAplicacion", menu.getHtmlMenu(opcionesMenuUsuario));

                JpaGenericController<Ingreso> jpaIngreso = new JpaGenericController<>(Ingreso.class);
                Ingreso ingreso = new Ingreso();
                ingreso.setUsuario(usuario.getLogin());
                ingreso.setFecha(new Date());
                jpaIngreso.create(ingreso);
                
                SgrUsuarioSesion usuarioSession = new SgrUsuarioSesion();
                usuarioSession.setIdUsuario(usuario.getId());
                usuarioSession.setIdSesion(request.getSession().getId());
                usuarioSession.setFechaRegistro(new Date());
                
                SgrUsuarioSesionDAO daoUsuarioSesion = new SgrUsuarioSesionDAO();
                daoUsuarioSesion.registrarUsuarioSesion(usuarioSession);
            } else {
                mensaje = SIGNIN_ERROR + " Error al obtener los datos de autenticación";
                redireccion = "signin.jsp";
            }
        } catch (Exception e) {
            Logger.getLogger(TareasPostAutenticacionServlet.class.getName()).log(Level.SEVERE, "", e);
            mensaje = SIGNIN_ERROR + " " + e;
            request.getSession(false).invalidate();
            redireccion = "signin.jsp";

        } finally {
            request.getSession(true).setAttribute("mensaje", mensaje);
            response.sendRedirect(redireccion);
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
        processRequest(request, response);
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
