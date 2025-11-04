/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.config.sgr;

import co.gov.rnec.srcw.business.administrator.BUsuario;
import co.gov.rnec.srcw.dataaccess.dao.SgrUsuarioDao;
import co.gov.rnec.srcw.model.sgr.SgrRolesSistema;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.DateOperations;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.springframework.context.annotation.Bean;
import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Clase encargada de realizar las validaciones necesarias para la autenticacion
 * del usuario.
 * @author José Polo - 08/10/2018
 */
@Component
public class CustomAuthenticationProvider implements AuthenticationProvider {

    /**
     * Objeto {@see java.util.ResourceBundle ResourceBundle} que apunta al archivo 
     * {@see co.gov.rnec.srcw.languages.Mensajes Mensajes}
     */
    private static final ResourceBundle MENSAJES_ERROR_BUNDLE = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes");
    /**
     * Objeto {@see java.util.ResourceBundle ResourceBundle} que apunta al archivo 
     * {@see co.gov.rnec.srcw.config.SrcwConfig SrcwConfig}
     */
    private static final ResourceBundle PARAMETROS_BUNDLE = ResourceBundle.getBundle("co.gov.rnec.srcw.config.SrcwConfig");
    /**
     * Mensaje que se mostrara si ocurre un error de validacion
     */
    private static final String SIGNIN_ERROR_VALIDACION = MENSAJES_ERROR_BUNDLE.getString("signin.error.errorValidacion");
    /**
     * Mensaje que se mostrara si ocurre un error de clave incorrecta
     */
    private static final String SIGNIN_CLAVE_INCORRECTA = MENSAJES_ERROR_BUNDLE.getString("signin.error.claveIncorrecta");
    /**
     * Mensaje que se mostrara si ocurre un error de grupo inactivo.
     */
    private static final String SIGNIN_GRUPO_INACTIVO = MENSAJES_ERROR_BUNDLE.getString("signin.error.grupoInactivo");
    /**
     * Mensaje que se mostrara si ocurre un error de usuario inactivo
     */
    private static final String SIGNIN_USUARIO_INACTIVO = MENSAJES_ERROR_BUNDLE.getString("signin.error.usuarioInactivo");
    /**
     * Mensaje que se mostrara si ocurre un error de clave vencida
     */
    private static final String SIGNIN_CLAVE_VENCIDA = MENSAJES_ERROR_BUNDLE.getString("signin.error.claveVencida");
    /**
     * Mensaje que se mostrara si ocurre un error de usuario vencido
     */
    private static final String SIGNIN_USUARIO_VENCIDO = MENSAJES_ERROR_BUNDLE.getString("signin.error.usuarioVencido");
    /**
     * Mensaje que se mostrara si ocurre un error no existencia de usuario
     */
    private static final String SIGNIN_USUARIO_NO_EXISTE = MENSAJES_ERROR_BUNDLE.getString("signin.error.usuarionoExiste");
    /**
     * Mensaje que se mostrara si el usuario trata de ingresar fuera de su horario asignado
     */
    private static final String SIGNIN_FUERA_HORARIO = MENSAJES_ERROR_BUNDLE.getString("signin.error.fueraHorario");    
    /**
     * Id del registro que indica que el usuario esta activo en la tabla SIRCANI.SGR_CATALOGO
     */
    private static final String USUARIO_ACTIVO = PARAMETROS_BUNDLE.getString("USUARIO_ACTIVO");
    /**
     * Id del registro que indica que el grupo esta activo en la tabla SIRCANI.SGR_CATALOGO
     */
    private static final String GRUPO_ACTIVO = PARAMETROS_BUNDLE.getString("GRUPO_ACTIVO");
    /**
     * Mensaje que se mostrara si ocurre un error de usuario sin autorización de ingreso por fecha de inicio.
     */
    private static final String SIGNIN_USUARIO_PENDIENTE_INICIAR = MENSAJES_ERROR_BUNDLE.getString("signin.error.usuario.pendiente.inicio");
    /**
     * Mensaje que se mostrara si el usuario no tiene un grupo asignado
     */
    private static final String SIGNIN_USUARIO_SIN_GRUPO = MENSAJES_ERROR_BUNDLE.getString("signin.error.sinGrupo");
    /**
     * Mensaje que se mostrara si el usuario no tiene una oficina asignada
     */
    private static final String SIGNIN_USUARIO_SIN_OFICINA = MENSAJES_ERROR_BUNDLE.getString("signin.error.sinOficina");
    

    /**
     * Metodo encargado de realizar la autenticacion del usuario.
     * 
     * @param auth Objeto tipo Authentication con la informacion del usuario.
     * @return un objeto tipo UsernamePasswordAuthenticationToken 
     * @throws AuthenticationException 
     */
    @Override
    public Authentication authenticate(Authentication auth)
            throws AuthenticationException {
        HashMap<String, String> parametros = new HashMap<>();
        parametros.put("login", auth.getName());
        SgrUsuario usuario = null;

        try {
            SgrUsuarioDao jpa = new SgrUsuarioDao();
            usuario = jpa.buscarUsuarioCompleto(auth.getName());
        } catch (Exception ex) {
            Logger.getLogger(CustomAuthenticationProvider.class.getName()).log(Level.SEVERE, null, ex);
            throw new AuthenticationServiceException(SIGNIN_ERROR_VALIDACION + " " + ex);
        }

        if (usuario == null) {
            throw new UsernameNotFoundException(formatearMensaje(
                    SIGNIN_USUARIO_NO_EXISTE, auth.getName()));
        }

        if (!passwordEncoder().matches(auth.getCredentials().toString(),
                usuario.getPassword())) {
            throw new BadCredentialsException(SIGNIN_CLAVE_INCORRECTA);
        }

        Date fechaExpUsuario = usuario.getFechaExpiracion();
        Date fechaHoy = DateOperations.getFechaFormateada(
                DateOperations.DATE_FORMAT_YYYY_MM_DD, new Date());

        if (fechaHoy != null && fechaExpUsuario.before(fechaHoy)) {
            throw new AccountExpiredException(formatearMensaje(
                    SIGNIN_USUARIO_VENCIDO, auth.getName()));
        }

        Date fechaExpClave = usuario.getFechaExpiracionClave();
        if (fechaHoy.after(fechaExpClave) || fechaHoy.equals(fechaExpClave)) {
            throw new CredentialsExpiredException(SIGNIN_CLAVE_VENCIDA);
        }
        
        if (usuario.getFechaInicio().after(fechaHoy)) {
            throw new AccountExpiredException(
                    formatearMensaje(SIGNIN_USUARIO_PENDIENTE_INICIAR, auth.getName()));
        }

        if (!usuario.getIdEstado().getCodigo().equalsIgnoreCase(USUARIO_ACTIVO)) {
            throw new DisabledException(formatearMensaje(SIGNIN_USUARIO_INACTIVO,auth.getName()));
        }

        if(usuario.getIdGrupo() == null){
            throw new SignInException(formatearMensaje(SIGNIN_USUARIO_SIN_GRUPO,auth.getName()));
        }
        
        if (!usuario.getIdGrupo().getIdEstado().getCodigo().equalsIgnoreCase(GRUPO_ACTIVO)) {
            throw new DisabledException(formatearMensaje(SIGNIN_GRUPO_INACTIVO,auth.getName()));
        }
        
        if(usuario.getIdOficina() == null){
            throw new SignInException(formatearMensaje(SIGNIN_USUARIO_SIN_OFICINA,auth.getName()));
        }
        
        BUsuario bUsuario = new BUsuario();
        if (!bUsuario.validarHorarioIngreso(usuario.getIdGrupo()
                .getIdHorario().getHOICodigo())) {
            throw new SignInException(SIGNIN_FUERA_HORARIO);
        }

        List<GrantedAuthority> grantedAuthorities = new ArrayList<>();
        for(SgrRolesSistema rol: usuario.getSgrRolesSistemaList()){
            grantedAuthorities.add(new SimpleGrantedAuthority("ROLE_"+rol.getId()));
        }

        return new UsernamePasswordAuthenticationToken(auth.getName(),
                usuario.getPassword(), grantedAuthorities);
    }

    /**
     * Formatea un mensaje usando una plantilla.
     * @param mensaje Plantilla del mensaje
     * @param argumento valor del argumento a usar.
     * @return un String con el mensaje formateado.
     */
    private String formatearMensaje(String mensaje, String argumento) {
        MessageFormat formatter = new MessageFormat(mensaje);
        Object[] argumentosMensaje = {argumento};
        return formatter.format(argumentosMensaje);
    }

    @Override
    public boolean supports(Class<?> auth) {
        return auth.equals(UsernamePasswordAuthenticationToken.class);
    }

    /**
     * Metodo encargado de retornar el encoder a usar para el password.<br>
     * Se usa bcrypt.
     * @return un objeto BCryptPasswordEncoder.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
