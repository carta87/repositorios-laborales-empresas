/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.administrator;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SgrUsuarioDao;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.ani.DiaIngreso;
import co.gov.rnec.srcw.model.HorarioIngreso;
import co.gov.rnec.srcw.model.sgr.SgrRolesSistema;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.DateOperations;
import java.text.MessageFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.ResourceBundle;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 
 * Clase encargada de realizar las operaciones lógicas con la información de los
 * usuarios del sistema.
 * 
 * <p>Fecha de Creación: 15/12/2012</p>
 *
 * <p>Modificación:<p>
 * <ul>
 * <li>Se crea el metodo {@link #setSesionMensajeError} encargado de añadir el
 * mensaje de error a la sesión</li>
 * <li>En el metodo {@link #validaUsuarioClave} se elimina codigo redundante y
 * se reemplaza por un llamado al metodo {@link #setSesionMensajeError} </li>
 * </ul>
 * <p>José Polo - 2017-09-08.</p>
 * 
 * <p>
 * Modificación:</p>
 * <p>
 * Se añade el metodo
 * {@link #validarActualizarHashClave(co.gov.rnec.srcw.model.ani.Usuario, co.gov.rnec.srcw.model.ani.Usuario) validarActualizarHashClave}
 * </p>
 *
 * <p>
 * José Polo - 2018-09-28.</p>
 * 
 * <p>Modificación:<p>
 * <p>Se eliminan los metodos</p>
 * <ul>
 * <li>{@code setSesionMensajeError}</li>
 * <li>{@code validaUsuarioClave}</li>
 * <li>{@code validarInicioSesion}</li>
 * </ul>
 * <p>Ya que sus funciones las realiza Spring Security</p>
 * <p>Se eliminan los atributos</p>
 * <ul>
 * <li>{@code MENSAJE_RESPUESTA}</li>
 * <li>{@code SIGNIN_FUERA_HORARIO}</li>
 * <li>{@code SIGNIN_ERROR_SESION}</li>
 * </ul>
 * <p>José Polo - 22/10/2018</p>
 * 
 * @author Leonardo Reyes - IDSYSTEM
 */
public class BUsuario {

    private static final ResourceBundle PARAMETROS_BUNDLE = ResourceBundle.getBundle("co.gov.rnec.srcw.config.SrcwConfig");
    private static final String BUNDLE_MENSAJES = "co.gov.rnec.srcw.languages.Mensajes";
    private static final String SIGNIN_ERROR_VALIDACION = "signin.error.errorValidacion";
    private static final String SIGNIN_CLAVE_INCORRECTA = "signin.error.claveIncorrecta";
    private static final String SIGNIN_CLAVE_VENCE = "signin.error.claveVence";
    private static final String SIGNIN_CLAVE_POR_VENCER_DIA = "signin.error.clavePorVencerDia";
    private static final String SIGNIN_CLAVE_POR_VENCER_DIAS = "signin.error.clavePorVencerDias";
    private static final String SIGNIN_GRUPO_INACTIVO = "signin.error.grupoInactivo";
    private static final String SIGNIN_USUARIO_INACTIVO = "signin.error.usuarioInactivo";
    private static final String SIGNIN_CLAVE_VENCIDA = "signin.error.claveVencida";
    private static final String SIGNIN_USUARIO_VENCIDO = "signin.error.usuarioVencido";
    private static final String SIGNIN_USUARIO_NO_EXISTE = "signin.error.usuarionoExiste";
    private static final String SIGNIN_SIN_NOMBRE_USUARIO = "signin.error.sinNombreUsuario";
    private static final String USUARIO_ACTIVO = PARAMETROS_BUNDLE.getString("USUARIO_ACTIVO");
    private static final String GRUPO_ACTIVO = PARAMETROS_BUNDLE.getString("GRUPO_ACTIVO");
    private static final String TIPO_PERFIL_FUNCIONARIOS_RCX = PARAMETROS_BUNDLE.getString("TIPO_PERFIL_FUNCIONARIOS_RCX");
    private static final String TIPO_PERFIL_FIRMA_DIGITAL = PARAMETROS_BUNDLE.getString("TIPO_PERFIL_FIRMA_DIGITAL");
    private static final String TIPO_PERFIL_CLINICAS_HOSPITALES = PARAMETROS_BUNDLE.getString("TIPO_PERFIL_CLINICAS_HOSPITALES");
    
    /**
     * Mensaje generado al realizar una operación sobre la tabla usuario.
     */
    private String msgResultado;

    /**
     * Crea un objeto {@code BUsuario} vacio.
     */
    public BUsuario() {
        super();
    }

    /**
     * Retorna el mensaje generado al realizar una operación sobre la tabla
     * usuario.
     *
     * @return {@link #msgResultado}.
     */
    public String getMensajeResultado() {
        return msgResultado;
    }

    /**
     * Validar que el usuario ingrese al sistema dentro del horario asignado
     *
     * <p>Modificacion</p>
     * <p>Se modifica el metodo para que utilice las tablas horarioingreso y 
     * diaingreso de la base de datos SIRCANI</p>
     * <p>Jose Polo - 12/10/2018</p>
     * 
     * 
     * @param codHorario código del horario asignado al usuario
     * @return verdadero si está dentro del horario asignado, falso en otro caso
     * Leonardo Herrera Rojas - 02-11-2017
     */
    public Boolean validarHorarioIngreso(Integer codHorario) {
        JpaGenericController<HorarioIngreso> daoHorarioIngreso = new JpaGenericController<>(HorarioIngreso.class);
        HorarioIngreso horario = daoHorarioIngreso.find(codHorario);

        if (horario == null) {
            return false;
        }

        GregorianCalendar calendar = new GregorianCalendar();
        calendar.set(Calendar.HOUR_OF_DAY, Integer.parseInt(horario.getHOIHoraInicial().substring(0, 2)));
        calendar.set(Calendar.MINUTE, Integer.parseInt(horario.getHOIHoraInicial().substring(3, 5)));
        calendar.set(Calendar.SECOND, 0);
        Date fechaInicial = calendar.getTime();

        calendar.set(Calendar.HOUR_OF_DAY, Integer.parseInt(horario.getHOIHoraFinal().substring(0, 2)));
        calendar.set(Calendar.MINUTE, Integer.parseInt(horario.getHOIHoraFinal().substring(3, 5)));
        calendar.set(Calendar.SECOND, 0);
        Date fechaFinal = calendar.getTime();

        Date fechaActual = new Date();

        if (!(fechaActual.after(fechaInicial) && fechaActual.before(fechaFinal))) {
            return false;
        }
        
        //comparar el día
        JpaGenericController<DiaIngreso> daoDiaIngreso = new JpaGenericController<>(DiaIngreso.class);
        Integer dia = calendar.get(Calendar.DAY_OF_WEEK);
        dia = dia - 2;
        if (dia == -1) {
            dia = 6;
        }
        DiaIngreso diaIngreso = daoDiaIngreso.find("DiaIngreso.findByHOICodigoDiaIngreso", new String[]{"hOICodigo", "dia"}, horario.getHOICodigo(), dia);

        if (diaIngreso == null) {
            return false;
        }

        return true;
    }

    /**
     * Validar los datos de entrada del usuario al sistema desde el web service
     *
     * Leonardo Herrera Rojas - 01-08-2017
     *
     */
    public boolean validaUsuarioClaveWs(String nomUsuario, String clave) {
        msgResultado = "";

        Locale currentLocale;

        currentLocale = new Locale("ES");

        ResourceBundle mensajesError = ResourceBundle.getBundle(BUNDLE_MENSAJES, currentLocale);
        MessageFormat formatter = new MessageFormat("");
        formatter.setLocale(currentLocale);

        SgrUsuario usuario = new SgrUsuario();

        if (nomUsuario != null) {
            nomUsuario = nomUsuario.replace("-", "").trim();
            nomUsuario = nomUsuario.replace("'", "").trim();
        }
        
        try {
            if (nomUsuario.length() > 0) {
                SgrUsuarioDao dao = new SgrUsuarioDao();
                usuario = dao.buscarUsuarioCompleto(nomUsuario);
                BCryptPasswordEncoder bcryptEncoder = new BCryptPasswordEncoder();
                if (usuario != null) {
                    if (!bcryptEncoder.matches(clave, usuario.getPassword())) { 
                        msgResultado = mensajesError.getString(SIGNIN_CLAVE_INCORRECTA);
                        return false;
                    } else {
                        Date fechaExp = usuario.getFechaExpiracion();
                        Date fechaExpUsr = usuario.getFechaExpiracionClave();

                        Date fechaHoy = DateOperations.getFechaFormateada(DateOperations.DATE_FORMAT_YYYY_MM_DD, new Date());

                        if (fechaHoy != null && fechaExp.after(fechaHoy)) {
                            int i = 3;
                            Calendar calendar = Calendar.getInstance();
                            Date fechaTmp;

                            if (fechaHoy.equals(fechaExpUsr)) {
                                msgResultado = mensajesError.getString(SIGNIN_CLAVE_VENCE);
                            } else {
                                while (i <= 3 && i > 0) {
                                    calendar.setTime(fechaHoy);
                                    calendar.add(Calendar.DAY_OF_MONTH, i);

                                    fechaTmp = DateOperations.getFechaFormateada(DateOperations.DATE_FORMAT_YYYY_MM_DD, calendar.getTime());

                                    if (fechaTmp != null && fechaExpUsr.equals(fechaTmp)) {
                                        Object[] argumentosMensaje = {
                                            String.valueOf(i)
                                        };

                                        if (i > 1) {
                                            formatter.applyPattern(mensajesError.getString(SIGNIN_CLAVE_POR_VENCER_DIAS));
                                        } else {
                                            formatter.applyPattern(mensajesError.getString(SIGNIN_CLAVE_POR_VENCER_DIA));
                                        }

                                        msgResultado = formatter.format(argumentosMensaje);
                                        break;
                                    }

                                    i--;
                                }
                            }

                            //Si la fecha actual es menor a la fecha de expiración del usuario, el usuario puede ingresar al sistema.
                            if (fechaHoy.before(fechaExpUsr) || fechaHoy.equals(fechaExpUsr)) {
                                //validamos el estado del usuario.
                                if (usuario.getIdEstado().getCodigo().equalsIgnoreCase(USUARIO_ACTIVO)) {
                                    //validamos el estado del grupo del usuario.
                                    if (usuario.getIdGrupo().getIdEstado().getCodigo().equalsIgnoreCase(GRUPO_ACTIVO)) {
                                        //Se busca la oficiona
                                        
                                        Oficina oficina = usuario.getIdOficina();

                                        JpaGenericController<Mpio> mpioDao
                                                = new JpaGenericController<Mpio>(Mpio.class, JpaGenericController.SRCW);

                                        String[] params = {"pais", "depto", "mpio"};

                                        Mpio mpioOficina = mpioDao.find("Mpio.findByLugar", params,
                                                oficina.getPais(),
                                                oficina.getDepto(),
                                                oficina.getMpio());

                                        //Crear la cadena de respuesta para el WS
                                        msgResultado += "|" + usuario.getId();
                                        msgResultado += "|" + usuario.getNombre();
                                        msgResultado += "|" + usuario.getIdGrupo().getNombre();
                                        
                                        boolean tienePerfilSRCWApp = false;
                                        for(SgrRolesSistema rol: usuario.getSgrRolesSistemaList()){
                                            if(rol.getIdOpcionMenu()== null 
                                                    && rol.getIdPerfil1() != null
                                                    && (rol.getIdPerfil1().getCodigo().equals(TIPO_PERFIL_FUNCIONARIOS_RCX)
                                                    || rol.getIdPerfil1().getCodigo().equals(TIPO_PERFIL_FIRMA_DIGITAL)
                                                    || rol.getIdPerfil1().getCodigo().equals(TIPO_PERFIL_CLINICAS_HOSPITALES))){
                                                msgResultado += "|" + rol.getIdPerfil1().getCodigo();
                                                tienePerfilSRCWApp = true;
                                                break;
                                            }
                                        }
                                        if(!tienePerfilSRCWApp){
                                            msgResultado += "| ";
                                        }
                                        //TODO msgResultado += "|" + usuario.getIdGrupo(). ;
                                        msgResultado += "|" + oficina.getCodOficina();
                                        msgResultado += "|" + oficina.getDescripcion();

                                        return true;
                                    } else {
                                        Object[] argumentosMensaje = {
                                            usuario.getLogin()
                                        };

                                        formatter.applyPattern(mensajesError.getString(SIGNIN_GRUPO_INACTIVO));
                                        msgResultado = formatter.format(argumentosMensaje);
                                        return false;
                                    }
                                } else {
                                    Object[] argumentosMensaje = {
                                        usuario.getLogin()
                                    };

                                    formatter.applyPattern(mensajesError.getString(SIGNIN_USUARIO_INACTIVO));
                                    msgResultado = formatter.format(argumentosMensaje);
                                    return false;
                                }
                            } else {
                                msgResultado = mensajesError.getString(SIGNIN_CLAVE_VENCIDA);
                                return false;
                            }
                        } else {
                            Object[] argumentosMensaje = {
                                usuario.getLogin()
                            };

                            formatter.applyPattern(mensajesError.getString(SIGNIN_USUARIO_VENCIDO));
                            msgResultado = formatter.format(argumentosMensaje);
                            return false;
                        }
                    }
                } else {
                    Object[] argumentosMensaje = {
                        nomUsuario
                    };

                    formatter.applyPattern(mensajesError.getString(SIGNIN_USUARIO_NO_EXISTE));
                    msgResultado = formatter.format(argumentosMensaje);
                    return false;
                }
            } else {
                msgResultado = mensajesError.getString(SIGNIN_SIN_NOMBRE_USUARIO);
                return false;
            }

        } catch (Exception e) {
            msgResultado = mensajesError.getString(SIGNIN_ERROR_VALIDACION) + e.getMessage();
            return false;
        }
    }
}
