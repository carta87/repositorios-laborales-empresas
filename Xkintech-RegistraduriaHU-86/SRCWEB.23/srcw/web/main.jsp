<%-- 
    Document    : main
    Created on  : 14/12/2012, 03:48:27 PM
    Author      : Leonardo Reyes - IDSYSTEM
    Función     : Formulario inicial mostrado al usuario.

    Modificacion:   Se reemplaza el label main.label.grupo por main.label.grupo.
    Autor:          Jose Polo
    Fecha:          01/11/2018

    Modificacion:   Se modifica el header como include desde el template
                    "./DesignTemplates/headerTemplate.jsp" para mantener los 
                    cambios globales.
    Autor:          Sergio Portilla
    Fecha:          12/02/2019
--%>

<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@page contentType="text/html"%>
<%@page pageEncoding="iso-8859-1"%>

<%@page import="co.gov.rnec.srcw.tools.security.AuditoriaANI"%>

<c:set var="language" value="${not empty sessionScope.language ? sessionScope.language : pageContext.request.locale}" scope="page" />
<fmt:setLocale value="${language}" />
<fmt:setBundle basename="co.gov.rnec.srcw.languages.Mensajes" />

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">

<html lang="${language}">
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=iso-8859-1">
        <meta http-equiv="pragma" content="no-cache">
        <meta http-equiv="cache-control" content="no-cache">
        <meta http-equiv="expires" content="0">
        <title><fmt:message key="srcw.titulo" /></title>
        <script type="text/javascript" src="js/jquery-1.8.3.min.js"></script>
        <script type="text/javascript" src="js/jquery-ui-1.9.2.custom.min.js"></script>
        <script type="text/javascript" src="js/general/general.js"></script>
        <script type="text/javascript" src="js/general/fechas.js"></script>
        <link href="styles/styles_ani.css" rel="stylesheet" type="text/css">
        <link href="styles/form_styles.css" rel="stylesheet" type="text/css">
        <link href="styles/menu.css" rel="stylesheet" type="text/css">
    </head>
    <body onLoad="getHora();">
        <div class="container">
            <jsp:include page="DesignTemplates/headerTemplate.jsp" />
            <div id="formulario" class="content"></div>
        </div>
        <c:if test="${not empty mensaje}">
            <script>
                alert('${mensaje}');
            </script>
        </c:if>

        <c:remove var="mensaje" scope="session"/>
    </body>
</html>