/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.config.sgr;

/**
 * Clase de configuracion de Spring Security.
 * 
 * @author José Polo - 03-10-2018
 */

import co.gov.rnec.srcw.dataaccess.dao.SgrRequestmapDao;
import co.gov.rnec.srcw.filters.SpringFilter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.*;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

@EnableWebSecurity
@ComponentScan
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    
    /**
     * Objeto {@see java.util.ResourceBundle ResourceBundle} que apunta al archivo 
     * {@see co.gov.rnec.srcw.config.SrcwConfig SrcwConfig}
     */
    private static final ResourceBundle PARAMETROS_BUNDLE = ResourceBundle.getBundle("co.gov.rnec.srcw.config.SrcwConfig");
    /**
     * Codigo del registro que indica que el rol esta activo en la tabla SIRCANI.SGR_CATALOGO
     */
    private static final String ROL_ACTIVO = PARAMETROS_BUNDLE.getString("ROL_ACTIVO");
    
    @Autowired
    AuthenticationProvider customAuthenticationProvider;
    
    /**
     * Realiza la autenticacion a través de la clase {@see co.gov.rnec.srcw.config.sgr.CustomAuthenticationProvider CustomAuthenticationProvider}
     * @param auth
     * @throws Exception 
     */
    @Autowired
    @Override
    public void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.authenticationProvider(customAuthenticationProvider);
    }

    /**
     * Configura el acceso a la aplicacion:
     * <ul>
     * <li>Define que roles tienen acceso a que paginas</li>
     * <li>Define a traves de que pagina se realiza el ingreso al sistema y el 
     * nombre de los parametros usuario y clave</li>
     * <li>Define a que pagina debe dirigirse el sistema
     * en caso de un error de ingreso 
     * o de permisos</li>
     * <li>Define el numero de sesiones simultaneas que puede tener un usuario</li>
     * </ul>
     * @param http
     * @throws Exception 
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        
        http.authorizeRequests().antMatchers(
                "/images/**",
                "/js/administracion/usuario.js",
                "/js/general/general.js",
                "/js/jquery.autocomplete.js",
                "/js/jquery-1.8.3.js",
                "/resources/**",
                "/styles/**"
        ).permitAll();
        
        SgrRequestmapDao sgrRequestmapDao = new SgrRequestmapDao();
        
        HashMap<String, String[]> mapa = sgrRequestmapDao.buscarMapaConRoles();
        
        for(Map.Entry valor : mapa.entrySet()){
            String url = (String) valor.getKey();
            String[] roles = (String[]) valor.getValue();
            String urlPareja = obtenerParejaUrl(url);
            http.authorizeRequests().antMatchers(url).hasAnyRole(roles);
            
            if (urlPareja != null) {
                http.authorizeRequests().antMatchers(urlPareja).hasAnyRole(roles);
            }
        }
        
        http.authorizeRequests().anyRequest().authenticated();
        http
                .formLogin()
                .successHandler(appAuthenticationSuccessHandler())
                .loginPage("/signin.jsp")
                .loginProcessingUrl("/login")
                .successForwardUrl("/tareaspostautenticacion")
                .usernameParameter("txtlogin")
                .passwordParameter("txtclave")
                .failureUrl("/signin.jsp?error=true")
                .permitAll()
                .and()
                .exceptionHandling().accessDeniedHandler(new SRCWAccessDeniedHandler())
        ;
        
        http.sessionManagement()
                .maximumSessions(1)
                .maxSessionsPreventsLogin(true)
                .expiredUrl("/expired.jsp");
        
        http.sessionManagement().sessionFixation().migrateSession();
        
        http.addFilterAfter(new SpringFilter(), BasicAuthenticationFilter.class);
        
        http.headers().frameOptions().sameOrigin();
    }
    
    /**
     * En este metodo se añaden las urls que no seran protegidas por spring security
     * @param web
     * @throws Exception 
     */
    @Override
    public void configure(WebSecurity web) throws Exception {
        web.ignoring().antMatchers("/ServicioWeb/**");
    }
    
    /**
     * Con esto se define donde buscar los mensaje de spring security para 
     * mensajes customizados.
     * @return 
     */
    @Bean
    public MessageSource messageSource() {
        Locale.setDefault(new Locale("es"));
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.addBasenames("classpath:co/gov/rnec/srcw/languages/Mensajes");
        return messageSource;
    }
    
    @Bean
    public AuthenticationSuccessHandler appAuthenticationSuccessHandler(){
         return new AppAuthenticationSuccessHandler();
    }
    
    /**
     * <p>Se crea este metodo porque las urls pueden tener dos nombres: dirUrl.xhtml
     * o dirUrl.jsf.<p>
     *
     * <p>Este valida la extension de la url enviada, si la url es un archivo jsf o 
     * xhtml devuelve su pareja</p>
     * 
     * @param url la url a validar
     * @return 
     * <ul>
     * <li>La pareja que le corresponde a la url enviada</li>
     * <li>{@code null} si la ul envidad no es un archivo xhtml o jsf</li>
     * </ul>
     */
    private String obtenerParejaUrl(String url) {
        String urlPareja = null;
        
        String[] elementosUrl = url.split("\\.");
        
        if (elementosUrl.length > 1) {
            if (elementosUrl[1].equals("xhtml")) {
                urlPareja = elementosUrl[0] + ".jsf";
            } else if (elementosUrl[1].equals("jsf")) {
                urlPareja = elementosUrl[0] + ".xhtml";
            }
        }
        
        return urlPareja;
    }
}
