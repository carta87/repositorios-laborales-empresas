<%-- 
    Document   : aviso
    Created on : 02-dic-2015, 14:47:45
    Author     : Leonardo Reyes.
--%>

<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<%@page contentType="text/html"%>
<%@page pageEncoding="iso-8859-1"%>

<fmt:setBundle basename="co.gov.rnec.srcw.languages.Mensajes" var="generalLang"/>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">

<html lang="${language}">
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=iso-8859-1">
        <meta http-equiv="pragma" content="no-cache">
        <meta http-equiv="cache-control" content="no-cache">
        <meta http-equiv="expires" content="0">
        <title>${avisoTitulo}</title>
    </head>
    <body >
        <br><br><br><br><br>
        <form action="avisoSys" method="post" name="forma" id="forma">
            <table width="100%">
                <tr><td align="center"><h1>${avisoTitulo}</h1></td></tr>
                <tr>
                     <td height="50" colspan="2" valign="bottom" align="center">${avisoMensaje}</td>                 
                </tr>
                 <tr>
                     <td height="50" colspan="2" valign="bottom" align="center">
                         <input type="submit" value="Entrar" >
                     </td>
                </tr>
            </table>
        </form>
    </body>
</html>

