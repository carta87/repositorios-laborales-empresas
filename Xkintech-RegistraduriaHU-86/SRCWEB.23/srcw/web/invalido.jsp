<%-- 
    Document    : invalido
    Created on  : 16/12/2012, 06:33:06 PM
    Author      : Leonardo Reyes - IDSYSTEM
    Función     :
--%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@page contentType="text/html"%>
<%@page pageEncoding="iso-8859-1"%>

<c:set var="language" value="${not empty sessionScope.language ? sessionScope.language : pageContext.request.locale}" scope="page" />
<fmt:setLocale value="${language}" />
<fmt:setBundle basename="co.gov.rnec.srcw.languages.Mensajes" />

<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html lang="${language}">
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=iso-8859-1">
        <meta http-equiv="pragma" content="no-cache">
        <meta http-equiv="cache-control" content="no-cache">
        <meta http-equiv="expires" content="0">
        <title><fmt:message key="srcw.titulo" /></title>
        <link rel="shortcut icon" href="images/icono.ico">
        
        <script type="text/javascript" src="js/mootools.js"></script>
        <script type="text/javascript" src="js/sexyalertbox.v1.1.js"></script>
        <script type="text/javascript" src="js/administracion/usuario.js"></script>
        <script type="text/javascript" src="js/general/general.js"></script>
        <link href="styles/styles_ani.css" rel="stylesheet" type="text/css">
        <link href="styles/sexyalertbox.css" rel="stylesheet" type="text/css">
        <link href="styles/form_styles.css" rel="stylesheet" type="text/css">
    </head>
    <body>
        <form id="frmInvalido" name="frmInvalido" method="POST" action="signin.jsp">
            <table class="tableBasic" >
                <tr>
                    <td align="center">
                        <table class="tableBasic2">
                            <tr>
                                <td align="center">
                                    <table>
                                        <tr>
                                            <td align="center" bgcolor="#ece9d8">${sessionScope.mensaje}<br></td>
                                        </tr>
                                        <tr>
                                            <td align="center">&nbsp;</td>
                                        </tr>
                                        <tr>
                                            <td align="center">
                                                <input type="submit" name="btnregresar" value="R-Regresar" id="btnregresar" class="ani-buttonHeaderButtonHover" accesskey="R" >
                                            </td>
                                        </tr>
                                    </table>
                                </td>
                            </tr>
                        </table>
                    </td>
                </tr>
            </table>
        </form>
    </body>
</html>
