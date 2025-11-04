<%-- 
    Document   : Header
    Created on : 12/02/2019, 08:58:52 AM
    Author     : sergio.portilla
--%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@page contentType="text/html"%>
<%@page pageEncoding="iso-8859-1"%>

<%@page import="co.gov.rnec.srcw.tools.security.AuditoriaANI"%>
<fmt:setBundle basename="co.gov.rnec.srcw.languages.Mensajes" />
<c:set var="language" value="${not empty sessionScope.language ? sessionScope.language : pageContext.request.locale}" scope="page" />
<fmt:setLocale value="${language}" />

<link href="https://fonts.googleapis.com/css?family=Roboto:300,400" rel="stylesheet">
<link href="https://fonts.googleapis.com/css?family=Raleway" rel="stylesheet">
<link href="https://stackpath.bootstrapcdn.com/font-awesome/4.7.0/css/font-awesome.min.css" rel="stylesheet">
<script type="text/javascript" src="js/general/general.js"></script>

<div class="header">
    <div class="floatleft">
        <a href="#"><img src="images/logorneclittle.jpg" alt="Registraduria Nacional del Estado Civil" name="Logo" width="145" height="90" id="Insert_logo" style="background-color: #8090AB; display:block;" /></a> 
    </div>
    <div class="floatleft">
        <h2 class="cambiomargen"><div class="titulo-Registraduria" ><fmt:message key="main.titulo.titulo" /></div></h2>
        <br>
        <div><p><a href="cambiaclave.jsf"><fmt:message key="main.titulo.cambiarclave" /></a></p></div>
    </div>
    <div class="floatright ani-normalgrisdieztitulo">
        <div class="salir"><p><a href="logout.jsp"><img src="images/log-out.png" name="log-out" class="log-out-ico" align="right" style="width: 20px;"/></a></p></div>
        <table>
            <tr>
                <td style="padding-top: 18px">
                    <img src="images/user.png" name="user" class="user-ico"/>
                </td>
                <td style="padding-top: 18px">
                    <p class="size30"><fmt:message key="main.label.version" />: <fmt:message key="srcw.version" /></p>
                    <p class="size30"><fmt:message key="main.label.usuario" />: <c:out value="${fn:toUpperCase(sessionScope.nombrecompleto)} - ${fn:toUpperCase(sessionScope.login)}" /> </p>
                    <p class="size30"><fmt:message key="main.label.grupo" />: <c:out value="${fn:toUpperCase(sessionScope.grupo)}" /></p>
                </td>
            </tr>
        </table>
        <div><p class="size30" id="reloj" align="right" style="padding-top: 15px"</p></div>
    </div>
    
    <br class="clearfloat"/>
    <div id="menu" class="menu">
        <div class="scroll-btnLeft scrollRight"><i class="fa fa-angle-left" aria-hidden="true"></i></div>
        <div class="scroll-btnRight scrollLeft"><i class="fa fa-angle-right" aria-hidden="true"></i></div>
        ${sessionScope.menuAplicacion}
    </div>
</div>