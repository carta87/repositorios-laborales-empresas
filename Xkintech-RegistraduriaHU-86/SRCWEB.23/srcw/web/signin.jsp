<%-- 
    Document    : signin
    Created on  : 16/12/2012, 04:27:29 PM
    Author      : Leonardo Reyes - IDSYSTEM
    Función     :

    Modificacion:   El proceso de autenticacion ahora se hace a traves de spring security
                    Los mensajes de error ahora se muestran en este formulario.
                    Se añaden las cabeceras y parametros csrf.
    Autor:          Jose Polo
    Fecha:          18/10/2018
    
    Modificacion:   Se modifica el header como include de template desde la ruta
                    "./DesignTemplates/headerTemplate.jsp" para mantener los 
                    cambios globales.
    Autor:          Sergio Portilla
    Fecha:          12/02/2019
--%>

<%@page import="java.util.ResourceBundle"%>
<%@page contentType="text/html"%>
<%@page pageEncoding="iso-8859-1"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<c:set var="language" value="${not empty sessionScope.language ? sessionScope.language : pageContext.request.locale}" scope="page" />
<fmt:setLocale value="${language}" />
<fmt:setBundle basename="co.gov.rnec.srcw.languages.Mensajes" />
<fmt:message key="srcw.titulo" var="tituloAplicacion" />

<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<%
    ResourceBundle propiedades = ResourceBundle.getBundle("co.gov.rnec.srcw.languages.Mensajes");
%>
<html lang="${language}">
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=iso-8859-1">
        <meta http-equiv="pragma" content="no-cache">
        <meta http-equiv="cache-control" content="no-cache">
        <meta http-equiv="expires" content="0">
        <title><c:out value="${tituloAplicacion}" /></title>
        <link rel="shortcut icon" href="images/icono.ico">

        <script src="https://code.jquery.com/jquery-3.3.1.min.js"></script>
        <script type="text/javascript" src="js/general/general.js"></script>
        <script type="text/javascript" src="js/administracion/usuario.js"></script>
        <link href="styles/styles_ani.css" rel="stylesheet" type="text/css">
        <link href="styles/sexyalertbox.css" rel="stylesheet" type="text/css">
        <link href="styles/form_styles.css" rel="stylesheet" type="text/css">
        
        <link href="https://fonts.googleapis.com/css?family=Raleway" rel="stylesheet">
        <link href="https://stackpath.bootstrapcdn.com/font-awesome/4.7.0/css/font-awesome.min.css" rel="stylesheet">
        
      
    </head>
    <body>
        <c:url var="loginUrl" value="login"/>
        <form id="frmLogin" name="frmLogin" method="POST" onSubmit="return validafrmlogin();" action="${loginUrl}">
            <table class="tableBasic" >
                <tr>
                    <td align="center">
                        <table class="tableBasic2" style="width: 750px;">
                            <tr>
                                <td align="center">
                                    <table>
                                        <tr>
                                            <td align="center" class="ani-verdanaverdedieciseis">
                                                <fmt:message key="signin.titulo.titulo" /><br><br>
                                                <fmt:message key="signin.titulo.subtitulo" />
                                            </td>
                                        </tr>
                                        <tr>
                                            <td align="center" class="ani-verdanaverdedieciseis titulo_home">
                                                <c:out value="${fn:toUpperCase(tituloAplicacion)}" />
                                            </td>
                                        </tr>
                                    </table>
                                    <br><br>
                                    <table border="0" cellspacing="0" cellpadding="0">
                                        <tr>
                                            <td colspan="2" align="center" bgcolor="#ece9d8" class="arrow"><!--Por favor, ingrese su usuario y contraseña.-->
                                            
                                                <div class="arrow_main"></div>
                                            
                                            </td>
                                        </tr>
                                        <tr>
                                            <td colspan="2" align="center" class="campo_usuario">
                                                <input name="txtlogin" id="txtlogin" class="ani-normalgrisdiez" placeholder="Usuario" type="text" size="31" maxlength="20" onBlur="style.background = '#FFFFFF';" onKeypress="if (event.keyCode == 34 || event.keyCode == 39)
                                                            event.returnValue = false;" onChange="toLowerCase('txtlogin');" >
                                            </td>
                                        </tr>
                                        <tr>
                                            <td colspan="2" align="center" class="campo_password">
                                                <input name="txtclave" id="txtclave" class="ani-normalgrisdiez" placeholder="Contraseña" type="password" size="31" onBlur="style.background = '#FFFFFF';" onKeypress="if (event.keyCode == 34 || event.keyCode == 39)
                                                            event.returnValue = false;" >
                                            </td>
                                        </tr>
                                        <tr>
                                            <td colspan="2" align="center">
                                                <fmt:message key="signin.boton.ingresar" var="btnIngresar" />
                                                &nbsp;<input type="submit" name="btningresar" value="I-Ingresar" id="btningresar" class="ani-buttonHeaderButtonHover" accesskey="I" >
                                            </td>
                                        </tr>
                                        <c:if test="${not empty SesionInvalidada}">
                                            <tr>
                                                <td align="center" colspan="2"><b style="font-size: 11px">${SesionInvalidada}</b><c:remove var="SesionInvalidada"/></td>
                                            </tr>
                                        </c:if>
                                        <c:if test="${param.error eq 'true'}">
                                            <tr>
                                                <td align="center" colspan="2"><b style="font-size: 11px">${SPRING_SECURITY_LAST_EXCEPTION.message}</b></td>
                                            </tr>
                                        </c:if>
                                        <c:if test="${not empty mensaje}">
                                            <tr>
                                                <td align="center" colspan="2"><b style="font-size: 11px">${mensaje}</b></td>
                                            </tr>
                                        </c:if>
                                
                                    </table>
                                    <br><br>
                                    <table border="0" cellspacing="0" cellpadding="0" bgcolor="#FFFFFF">
                                        <tr>
                                            <td class="ani-listError tdH50VABottonTACenter">
                                                <span style="color:yellow"> Para el primer ingreso desde el día 06 de Marzo de 2020, eliminar cookies del navegador.</span>
                                                <a style="color: white; font-weight: bold; font-style: italic; text-decoration: underline;" href="https://support.google.com/accounts/answer/32050?co=GENIE.Platform%3DDesktop&hl=es">Chrome</a>
                                                <a style="color: white; font-weight: bold; font-style: italic; text-decoration: underline;" href="https://support.mozilla.org/es/kb/Borrar%20cookies">Firefox</a>
                                                <a style="color: white; font-weight: bold; font-style: italic; text-decoration: underline;" href="https://es.wikipedia.org/wiki/Ayuda:C%C3%B3mo_limpiar_la_cach%C3%A9">Otros</a>
                                            </td>
                                        </tr>
                                        <tr>
                                            <td class="ani-listError tdH50VABottonTACenter">
                                                <fmt:message key="signin.titulo.piePagina" />
                                            </td>
                                        </tr>
                                    </table>
                                </td>
                            </tr>
                        </table>
                    </td>
                </tr>
            </table>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
            <input type="hidden" name="falta_usuario" id="falta_usuario" value='<%=propiedades.getString("signin.validacion.faltaUsuario")%>'/>
            <input type="hidden" name="falta_clave" id="falta_clave" value='<%=propiedades.getString("signin.validacion.faltaClave")%>'/>
        </form>
        <jsp:include page="DesignTemplates/footerTemplate.jsp" />
    </body>
</html>
