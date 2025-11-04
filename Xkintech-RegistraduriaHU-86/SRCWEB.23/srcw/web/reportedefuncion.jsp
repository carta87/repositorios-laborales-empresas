<%--
    Modificacion:   Se añaden las cabeceras y parametros csrf.
    Autor:          Jose Polo
    Fecha:          23/10/2018

    Modificacion:   Se modifica el header como include desde el template
                    "./DesignTemplates/headerTemplate.jsp" para mantener los 
                    cambios globales.
    Autor:          Sergio Portilla
    Fecha:          12/02/2019
--%>

<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@page contentType="text/html"%>
<%@page pageEncoding="iso-8859-1"%>
<%@page language="java" errorPage="" %>
<%@page import="co.gov.rnec.srcw.tools.security.AuditoriaANI"%>

<c:set var="language" value="${not empty sessionScope.language ? sessionScope.language : pageContext.request.locale}" scope="page" />
<fmt:setLocale value="${language}" />

<!-- Archvos interfaz de lengaue -->
<fmt:setBundle basename="co.gov.rnec.srcw.languages.Mensajes" var="generalLang"/>
<fmt:setBundle basename="co.gov.rnec.srcw.languages.MensajesDefuncion" var="defuncionLang"/>

<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html lang="${language}">
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=iso-8859-1">
        <meta http-equiv="pragma" content="no-cache">
        <meta http-equiv="cache-control" content="no-cache">
        <meta http-equiv="expires" content="0">
        <meta name="_csrf" content="${_csrf.token}"/>
        <meta name="_csrf_header" content="${_csrf.headerName}"/>
        <title><fmt:message key="srcw.titulo" bundle="${generalLang}"/></title>
        <script type="text/javascript" src="js/jquery-1.8.3.min.js"></script>
        <script type="text/javascript" src="js/general/general.js"></script>
        <script type="text/javascript" src="js/general/frmvalidaciones.js"></script>
        <script type="text/javascript" src="js/general/fechas.js"></script>
        <script type="text/javascript" src="js/defuncion/rd.js"></script>
        <script type="text/javascript" src="js/logistica/generalLogistica.js"></script>
        <link href="styles/styles_ani.css" rel="stylesheet" type="text/css">
        <link href="styles/form_styles.css" rel="stylesheet" type="text/css">
        <link href="styles/menu.css" rel="stylesheet" type="text/css">
        
        <!-- se hay una respuesta eb las variabes se sesion se presente por medio de js -->
        <c:if test="${sessionScope.mensajeRespuesta != null && sessionScope.mensajeRespuesta != ''}">
            <script type="text/javascript">
                alert('${sessionScope.mensajeRespuesta}');
            </script>
        </c:if>
    </head>
    
    <body onload="getHora();
                    cargarValRD('${param.item}');">
        <div class="container">
            <!--Encabezado -->
            <jsp:include page="DesignTemplates/headerTemplate.jsp" />
            <!-- Fin encabezado -->    

            <!-- Formulario de la página -->    
            <div class="content"> 
                <h2><fmt:message key="rd.frm1.titulo.titulo" bundle="${defuncionLang}"/></h2>
                <form action="validard" method="post" name="rcdInit" onsubmit="return validarRD();">
                    <hr>
                    <p>
                        <input type="submit" name="verificar" id="verificar" value="<fmt:message key="rd.frm1.boton.ingresar" bundle="${defuncionLang}"/>" accesskey="V" tabindex="98" >
                        <input type="reset" name="cancelar" id="cancelar" value="<fmt:message key="rd.frm1.boton.cancelar" bundle="${defuncionLang}"/>" accesskey="C" tabindex="99" onclick="cancelarFrm('index');" >
                        <input type="hidden" name="modulo" id="modulo" value="${param.modulo}">
                        <input type="hidden" name="item" id="item" value="${param.item}">
                        <input type="hidden" name="codigoOficina" id="codigoentidad" value="${sessionScope.oficina.getCodOficina()}">
                        <input type="hidden" name="validacion" id="validacion" value="">
                        <input type="hidden" name="camposMostrar" id="camposMostrar" value="">
                        <!-- operacion realizada por el formulario --> 
                        <input type="hidden" name="operacion" id="operacion" value="V">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                    </p>
                    <hr>
                    <table width="620" border="0" cellpadding="0" cellspacing="0">
                        <tr>
                            <td width="277" class="ani-normal td50">
                                <label for="claseDocIdentidadFallecido">*&nbsp;<fmt:message key="rd.frm1.label.clasedoc" bundle="${defuncionLang}"/></label>
                            </td>
                            <td width="343" bgcolor="#EEEEEE">
                                <div id="IdentidadFallecido" >
                                    
                                </div>
                            </td>
                        </tr>
                        <tr>
                            <td class="ani-normal">
                                <label for="numDocIdentidadFallecido">&nbsp;&nbsp;<fmt:message key="rd.frm1.label.numdoc" bundle="${defuncionLang}"/></label>
                            </td>
                            <td bgcolor="#EEEEEE">
                                <div id="div-idnum" style="display: none">
                                    <input name="numDocIdentidadFallecidoNum" type="text" id="numDocIdentidadFallecidoNum" class="noPaste numbersOnly" maxlength="11" tabindex="3"  onkeyup="document.getElementById('numDocIdentidadFallecido').value = this.value; " onblur="document.getElementById('numDocIdentidadFallecido').value = this.value; ">
                                </div> 
                                <div id="div-idstr" style="display: none">
                                    <input name="numDocIdentidadFallecidoStr" type="text" id="numDocIdentidadFallecidoStr" class="noPaste" maxlength="11" tabindex="3" onkeyup="document.getElementById('numDocIdentidadFallecido').value = this.value; " onblur="document.getElementById('numDocIdentidadFallecido').value = this.value; " >
                                </div>
                                <input name="numDocIdentidadFallecido" type="hidden" id="numDocIdentidadFallecido"  value="" >
                            </td>
                        </tr>
                    </table>
                    <hr>
                </form>
            </div>
            <!-- end .container -->
        </div>
        <c:remove  var="mensajeRespuesta" scope="session" />
    </body>
</html>