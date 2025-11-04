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
        <script type="text/javascript" src="js/jquery-ui-1.9.2.custom.min.js"></script>
        <script type="text/javascript" src="js/json2.js"></script>
        <script type="text/javascript" src="js/general/general.js"></script>
        <script type="text/javascript" src="js/general/frmvalidaciones.js"></script>
        <script type="text/javascript" src="js/general/fechas.js"></script>
        <script type="text/javascript" src="js/logistica/generalLogistica.js"></script>
        <script type="text/javascript" src="js/impresion/repfac.js"></script>
        <link href="styles/jquery-ui-1.9.2.custom.min.css" rel="stylesheet" type="text/css">
        <link href="styles/styles_ani.css" rel="stylesheet" type="text/css">
        <link href="styles/form_styles.css" rel="stylesheet" type="text/css">
        <link href="styles/menu.css" rel="stylesheet" type="text/css">

        <% if (request.getParameter("mensajeRespuesta") != null && !request.getParameter("mensajeRespuesta").isEmpty()) {%>
        <script type="text/javascript">
            alert('<%=request.getParameter("mensajeRespuesta").replace("\n", "\\n").replace("\r", "\\r")%>');

        </script>
        <% }%>
    </head>

    <body onload="getHora();
                cargarDatosRep('${param.item}');">
        <div class="container">
            <jsp:include page="DesignTemplates/headerTemplate.jsp" />
            <div class="content"> 
                <h1><fmt:message key="repfac.label.administrar" bundle="${generalLang}"/></h1>
                <form action="RepFacturacion" method="post" name="rdInit"  id="rdInit" onsubmit="return validarRepFacturacion();">
                    <hr>
                    <p>
                        <input type="submit" name="verificar" id="verificar" value="G-Guardar" accesskey="G"  >
                        <input type="reset" name="cancelar" id="cancelar" value="C-Cancelar" accesskey="C"  onclick="cancelarFormulario('index', 'msgCancelar');" >
                        <input type="hidden" name="modulo" id="modulo" value="${param.modulo}">
                        <input type="hidden" name="item" id="item" value="${param.item}">
                        <input type="hidden" name="camposMostrar" id="camposMostrar" value="">
                        <input type="hidden" name="validacion" id="validacion" value="">
                        <input type="hidden" name="msgCancelar" id="msgCancelar" value="<fmt:message key="repfac.error.msgcancelar" bundle="${generalLang}"/>">
                        <input type="hidden" name="operacion" id="operacion" value="VL-1">
                        <input type="hidden" name="id" id="id" value="">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                    </p>
                    <hr>
                    <div id="tabs">
                        <ul>
                            <li><a href="#tabs-1"><fmt:message key="repfac.label.informacion" bundle="${generalLang}"/></a></li>

                        </ul>
                        <div id="tabs-1">
                            <table width="800" border="0" cellpadding="0" cellspacing="0">
                                <tr>
                                    <td colspan="3" class="ani-normal"><fmt:message key="repfac.label.ingresarinfo" bundle="${generalLang}"/></td>
                                </tr>
                                <tr>
                                    <td colspan="3" class="ani-normal">&nbsp;</td>
                                </tr>
                                <tr>
                                    <td width="23" align="center" class="ani-normal">*</td>
                                    <td width="214" class="ani-normal"><fmt:message key="repfac.label.codoficio" bundle="${generalLang}"/></td>
                                    <td width="563" bgcolor="#EEEEEE"><input name="CodigoOficio" type="text" id="CodigoOficio" size="20" maxlength="10"></td>
                                </tr>
                                <tr>
                                    <td align="center" class="ani-normal">*</td>
                                    <td class="ani-normal"><fmt:message key="repfac.label.asunto" bundle="${generalLang}"/></td>
                                    <td bgcolor="#EEEEEE"><input name="asunto" type="text" id="asunto" size="50" maxlength="50"></td>
                               	</tr>
                                <tr>
                                    <td align="center" class="ani-normal">*</td>
                                    <td class="ani-normal"><fmt:message key="repfac.label.paruno" bundle="${generalLang}"/></td>
                                    <td bgcolor="#EEEEEE"><textarea name="parrafoUno" cols="50" rows="4" id="parrafoUno"></textarea></td>
                               	</tr>
                                <tr>
                                    <td align="center" class="ani-normal">*</td>
                                    <td class="ani-normal"><fmt:message key="repfac.label.pardos" bundle="${generalLang}"/></td>
                                    <td bgcolor="#EEEEEE"><textarea name="parrafoDos" cols="50" rows="4" id="parrafoDos"></textarea></td>
                               	</tr>
                                <tr>
                                    <td align="center" class="ani-normal">&nbsp;</td>
                                    <td class="ani-normal">&nbsp;</td>
                                    <td bgcolor="#EEEEEE">&nbsp;</td>
                               	</tr>
                                <tr>
                                    <td align="center" class="ani-normal">*</td>
                                    <td class="ani-normal"><fmt:message key="repfac.label.dirfin" bundle="${generalLang}"/></td>
                                    <td bgcolor="#EEEEEE"><input name="directorFinanciero" type="text" id="directorFinanciero" size="50" maxlength="60"></td>
                               	</tr>
                                <tr>
                                    <td align="center" class="ani-normal">*</td>
                                    <td class="ani-normal"><fmt:message key="repfac.label.tipnomfin" bundle="${generalLang}"/></td>
                                    <td bgcolor="#EEEEEE">
                                        <select name="tipoNombramientoDirFinanciero" id="tipoNombramientoDirFinanciero" >
                                            <option value="-"><fmt:message key="repfac.label.seleccione" bundle="${generalLang}"/></option>
                                            <option value="<fmt:message key="repfac.label.codtipnome" bundle="${generalLang}"/>"><fmt:message key="repfac.label.nomtipnome" bundle="${generalLang}"/></option>
                                            <option value=""><fmt:message key="repfac.label.nomtipnomp" bundle="${generalLang}"/></option>
                                        </select>
                                    </td>
                               	</tr>
                                <tr>
                                    <td align="center" class="ani-normal">*</td>
                                    <td class="ani-normal"><fmt:message key="repfac.label.mailfin" bundle="${generalLang}"/></td>
                                    <td bgcolor="#EEEEEE"><input name="correoDirFinanciero" type="text" id="correoDirFinanciero" size="40" maxlength="30"></td>
                               	</tr>
                                <tr>
                                    <td align="center" class="ani-normal">&nbsp;</td>
                                    <td class="ani-normal">&nbsp;</td>
                                    <td bgcolor="#EEEEEE">&nbsp;</td>
                               	</tr>
                                <tr>
                                    <td align="center" class="ani-normal">*</td>
                                    <td class="ani-normal"><fmt:message key="repfac.label.diride" bundle="${generalLang}"/></td>
                                    <td bgcolor="#EEEEEE"><input name="directorIdentificacion" type="text" id="directorIdentificacion" size="50" maxlength="60"></td>
                               	</tr>
                                <tr>
                                    <td align="center" class="ani-normal">*</td>
                                    <td class="ani-normal"><fmt:message key="repfac.label.tipnomide" bundle="${generalLang}"/></td>
                                    <td bgcolor="#EEEEEE">
                                        <select name="tipoNombramientoDirIdentificacion" id="tipoNombramientoDirIdentificacion" >
                                            <option value="-"><fmt:message key="repfac.label.seleccione" bundle="${generalLang}"/></option>
                                            <option value="<fmt:message key="repfac.label.codtipnome" bundle="${generalLang}"/>"><fmt:message key="repfac.label.nomtipnome" bundle="${generalLang}"/></option>
                                            <option value=""><fmt:message key="repfac.label.nomtipnomp" bundle="${generalLang}"/></option>
                                        </select>
                                    </td>
                               	</tr>
                                <tr>
                                    <td align="center" class="ani-normal">*</td>
                                    <td class="ani-normal"><fmt:message key="repfac.label.mailide" bundle="${generalLang}"/></td>
                                    <td bgcolor="#EEEEEE"><input name="correoDirIdentificacion" type="text" id="correoDirIdentificacion" size="40" maxlength="30"></td>
                               	</tr>
                                <tr>
                                    <td align="center" class="ani-normal">&nbsp;</td>
                                    <td class="ani-normal">&nbsp;</td>
                                    <td bgcolor="#EEEEEE">&nbsp;</td>
                               	</tr>
                                <tr>
                                    <td align="center" class="ani-normal">*</td>
                                    <td class="ani-normal"><fmt:message key="repfac.label.corsop" bundle="${generalLang}"/></td>
                                    <td bgcolor="#EEEEEE"><input name="coordinadorSoporteTecnico" type="text" id="coordinadorSoporteTecnico" size="50" maxlength="60"></td>
                               	</tr>
                                <tr>
                                    <td align="center" class="ani-normal">*</td>
                                    <td class="ani-normal"><fmt:message key="repfac.label.tipnomsop" bundle="${generalLang}"/></td>
                                    <td bgcolor="#EEEEEE">
                                        <select name="tipoNombramientoSoporte" id="tipoNombramientoSoporte" >
                                            <option value="-"><fmt:message key="repfac.label.seleccione" bundle="${generalLang}"/></option>
                                            <option value="<fmt:message key="repfac.label.codtipnome" bundle="${generalLang}"/>"><fmt:message key="repfac.label.nomtipnome" bundle="${generalLang}"/></option>
                                            <option value=""><fmt:message key="repfac.label.nomtipnomp" bundle="${generalLang}"/></option>
                                        </select>
                                    </td>
                               	</tr>
                                <tr>
                                    <td align="center" class="ani-normal">*</td>
                                    <td class="ani-normal"><fmt:message key="repfac.label.mailsop" bundle="${generalLang}"/></td>
                                    <td bgcolor="#EEEEEE"><input name="correoSoporte" type="text" id="correoSoporte" size="40" maxlength="30"></td>
                               	</tr>
                                <tr>
                                    <td align="center" class="ani-normal">&nbsp;</td>
                                    <td class="ani-normal">&nbsp;</td>
                                    <td bgcolor="#EEEEEE">&nbsp;</td>
                               	</tr>

                            </table>
                            <br>
                        </div>
                    </div>
                    <hr>
                </form>
            </div>
            <!-- end .container -->
        </div>
        <script>

        </script>
        <script type="text/javascript">
            window.onbeforeunload = confirmExit;
            function confirmExit() {
            <c:remove var="expRcd" scope="session" />
            <c:remove var="fechaDefuncion" scope="session" />
            }
        </script>
    </body>
</html>