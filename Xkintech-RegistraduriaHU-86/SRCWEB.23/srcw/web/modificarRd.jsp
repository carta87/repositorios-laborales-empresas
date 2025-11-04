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
        <script type="text/javascript" src="js/defuncion/rd.js"></script>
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
                cargarModRD('${param.item}',
                        '${param.operacion}',
                        '${param.criterio}',
                        '${param.claseDocIdentidadFallecido}',
                        '${param.particulaFallecido}',
                        '${param.sexo}');">
        <div class="container">
            <jsp:include page="DesignTemplates/headerTemplate.jsp" />
            <div class="content"> 
                <h1><fmt:message key="modrd.label.titulo" bundle="${defuncionLang}"/></h1>
                <form action="ModificarRD" method="post" name="rdInit"  id="rdInit" onsubmit="return validarModRD();">
                    <hr>
                    <p>
                        <input type="submit" name="verificar" id="verificar" value="O-Continuar" accesskey="O" tabindex="98" >
                        <input type="reset" name="cancelar" id="cancelar" value="C-Cancelar" accesskey="C" tabindex="99" onclick="cancelarFrm('index', 'msgCancelar');" >
                        <input type="hidden" name="modulo" id="modulo" value="${param.modulo}">
                        <input type="hidden" name="item" id="item" value="${param.item}">
                        <input type="hidden" name="camposMostrar" id="camposMostrar" value="">
                        <input type="hidden" name="validacion" id="validacion" value="">
                        <input type="hidden" name="msgCancelar" id="msgCancelar" value="<fmt:message key="rercd.label.msgcancelar" bundle="${defuncionLang}"/>">
                        <% if (request.getParameter("operacion") == null) {%>
                        <input type="hidden" name="operacion" id="operacion" value="VL-1">
                        <% } else {%>
                        <input type="hidden" name="operacion" id="operacion" value="${param.operacion}">
                        <% }%>
                        <input type="hidden" name="criterio" id="criterio" value="${param.criterio}">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                    </p>
                    <hr>
                    <div id="tabs">
                        <ul>
                            <li><a href="#tabs-1"><fmt:message key="modrd.label.titulo" bundle="${defuncionLang}"/></a></li>

                        </ul>
                        <div id="tabs-1">
                            <div id="div-criterio">
                                <table width="800" border="0" cellpadding="0" cellspacing="0">
                                    <tr>
                                        <td colspan="2" class="ani-normal"><fmt:message key="modrd.label.titulo1" bundle="${defuncionLang}"/></td>
                                    </tr>
                                    <tr>
                                        <td colspan="2" class="ani-normal">&nbsp;</td>
                                    </tr>
                                    <tr>
                                        <td width="49" class="ani-normal"><input type="radio" name="criterioMod" id="criterioMod1" value="1"  checked></td>
                                        <td width="751" bgcolor="#EEEEEE">
                                            <fmt:message key="modrd.label.crit1" bundle="${defuncionLang}"/>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><input type="radio" name="criterioMod" id="criterioMod2" value="2"></td>
                                        <td bgcolor="#EEEEEE"><fmt:message key="modrd.label.crit2" bundle="${defuncionLang}"/></td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><input type="radio" name="criterioMod" id="criterioMod3" value="3"></td>
                                        <td bgcolor="#EEEEEE"><fmt:message key="modrd.label.crit3" bundle="${defuncionLang}"/></td>
                                    </tr>
                                </table>
                                <br>
                            </div>

                            <div id="div-criterio1" style="display: none">
                                <table width="800" border="0" cellpadding="0" cellspacing="0">
                                    <tr>
                                        <td colspan="2" class="ani-normal"><fmt:message key="modrd.label.titulocrit1" bundle="${defuncionLang}"/></td>
                                    </tr>
                                    <tr>
                                        <td colspan="2" class="ani-normal">&nbsp;</td>
                                    </tr>
                                    <tr>
                                        <td width="232" class="ani-normal">* <fmt:message key="modrd.label.clasedoc" bundle="${defuncionLang}"/></td>
                                        <td width="568" bgcolor="#EEEEEE"><select name="claseDocIdentidadFallecido" id="claseDocIdentidadFallecido" onchange="cambiarTipoDoc('claseDocIdentidadFallecido', 'numDocIdentidadFallecido')">
                                            </select></td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal">* <fmt:message key="modrd.label.numdoc" bundle="${defuncionLang}"/></td>
                                        <td bgcolor="#EEEEEE"><input type="text" name="numDocIdentidadFallecido" id="numDocIdentidadFallecido" maxlength="20" numberonly="true" onkeypress="return soloNumeros(this, event)" value="${not empty param.numDocIdentidadFallecido ? param.numDocIdentidadFallecido : ""}" ></td>
                                    </tr>
                                </table>
                                <br>
                            </div>

                            <div id="div-criterio2" style="display: none">
                                <table width="800" border="0" cellpadding="0" cellspacing="0">
                                    <tr>
                                        <td colspan="4" class="ani-normal"><fmt:message key="modrd.label.titulocrit2" bundle="${defuncionLang}"/></td>
                                    </tr>
                                    <tr>
                                        <td colspan="4" class="ani-normal">&nbsp;</td>
                                    </tr>
                                    <tr>
                                        <td width="235" class="ani-normal"><fmt:message key="modrd.label.priape" bundle="${defuncionLang}"/></td>
                                        <td width="244" bgcolor="#EEEEEE"><input type="text" maxlength="60" name="apellido1Fallecido" id="apellido1Fallecido" value="${not empty param.apellido1Fallecido ? param.apellido1Fallecido : ""}"></td>
                                        <td width="84" bgcolor="#EEEEEE"><fmt:message key="modrd.label.particula" bundle="${defuncionLang}"/></td>
                                        <td width="237" bgcolor="#EEEEEE"><select name="particulaFallecido" id="particulaFallecido">
                                            </select></td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><fmt:message key="modrd.label.segape" bundle="${defuncionLang}"/></td>
                                        <td colspan="3" bgcolor="#EEEEEE"><input type="text" maxlength="60" name="apellido2Fallecido" id="apellido2Fallecido" value="${not empty param.apellido2Fallecido ? param.apellido2Fallecido : ""}"></td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><fmt:message key="modrd.label.prinom" bundle="${defuncionLang}"/></td>
                                        <td colspan="3" bgcolor="#EEEEEE"><input type="text" maxlength="60" name="nombre1Fallecido" id="nombre1Fallecido" value="${not empty param.nombre1Fallecido ? param.nombre1Fallecido : ""}"></td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><fmt:message key="modrd.label.segnom" bundle="${defuncionLang}"/></td>
                                        <td colspan="3" bgcolor="#EEEEEE"><input type="text" maxlength="60" name="nombre2Fallecido" id="nombre2Fallecido" value="${not empty param.nombre2Fallecido ? param.nombre2Fallecido : ""}"></td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><fmt:message key="modrd.label.sexo" bundle="${defuncionLang}"/></td>
                                        <td colspan="3" bgcolor="#EEEEEE">
                                            <div id="div-sexo" >
                                                <select name="sexo" id="sexo">
                                                </select>
                                            </div> 
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><fmt:message key="modrd.label.fecdef" bundle="${defuncionLang}"/></td>
                                        <td colspan="3" bgcolor="#EEEEEE"><input type="text" name="fechaDefuncion" id="fechaDefuncion" class="ani-normalgrisdiez datePicker" onKeyUp="this.value = formateafecha(this.value);"  size="12" maxlength="10"
                                                                                 onblur="valFechaMenorActual('def', 'fechaDefuncion', 'tabs-1');" value="${not empty param.fechaDefuncion ? param.fechaDefuncion : ""}"> 
                                            (dd/mm/aaaa)</td>
                                    </tr>
                                </table>
                                <br>
                            </div>

                            <div id="div-criterio3" style="display: none">
                                <table width="800" border="0" cellpadding="0" cellspacing="0">
                                    <tr>
                                        <td colspan="2" class="ani-normal"><fmt:message key="modrd.label.titulocrit3" bundle="${defuncionLang}"/></td>
                                    </tr>
                                    <tr>
                                        <td colspan="2" class="ani-normal">&nbsp;</td>
                                    </tr>
                                    <tr>
                                        <td width="232" class="ani-normal">* <fmt:message key="modrd.label.fecrep" bundle="${defuncionLang}"/></td>
                                        <td width="568" bgcolor="#EEEEEE"><input type="text" name="fechaReporte" id="fechaReporte" class="ani-normalgrisdiez datePicker" onKeyUp="this.value = formateafecha(this.value);"  size="12" maxlength="10"
                                                                                 onblur="valFechaMenorActual('def', 'fechaReporte', 'tabs-1');" value="${not empty param.fechaReporte ? param.fechaReporte : ""}"> 
                                            (dd/mm/aaaa)</td>
                                    </tr>
                                </table>
                            </div>

                            <div id="div-filtro" style="display: none">
                                <br>
                                <hr>
                                <table >
                                    <tr>
                                        <td colspan="11" class="ani-normal"><fmt:message key="modrd.label.titulosel" bundle="${defuncionLang}"/>
                                            <br>
                                            <br>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="thHeader" width="100"><fmt:message key="modrd.label.selfecrep" bundle="${defuncionLang}"/></td>
                                        <td class="thHeader"><fmt:message key="modrd.label.selclasdoc" bundle="${defuncionLang}"/></td>
                                        <td class="thHeader"><fmt:message key="modrd.label.selnumdoc" bundle="${defuncionLang}"/></td>
                                        <td class="thHeader"><fmt:message key="modrd.label.selpriape" bundle="${defuncionLang}"/></td>
                                        <td class="thHeader"><fmt:message key="modrd.label.selparticula" bundle="${defuncionLang}"/></td>
                                        <td class="thHeader"><fmt:message key="modrd.label.selsegape" bundle="${defuncionLang}"/></td>
                                        <td class="thHeader"><fmt:message key="modrd.label.selprinom" bundle="${defuncionLang}"/></td>
                                        <td class="thHeader"><fmt:message key="modrd.label.selsegnom" bundle="${defuncionLang}"/></td>
                                        <td class="thHeader"><fmt:message key="modrd.label.selsexo" bundle="${defuncionLang}"/></td>
                                        <td class="thHeader" width="100"><fmt:message key="modrd.label.selfecdef" bundle="${defuncionLang}"/></td>
                                        <td class="thHeader"><fmt:message key="modrd.label.seleccione" bundle="${defuncionLang}"/></td>
                                    </tr>
                                    <% Integer i = 0;
                                       if (session.getAttribute("registro") != null) {  %>
                                    <c:forEach var="rd" items="${registro}">
                                        <%  i = i + 1;%>
                                        <tr>
                                            <td><label id="fechaRep<%=i%>" ></label> <script>cambiarFomatoFecha('${rd.getFechaReporte()}', "fechaRep<%=i%>", "innerhtml");</script></td>
                                            <td>${rd.getClaseDocIdentidadFallecido()}</td>
                                            <td>${rd.getNumDocIdentidadFallecido()}</td>
                                            <td>${rd.getApellido1Fallecido()}</td>
                                            <td>${rd.getParticulaFallecido() == "0" ? "" : rd.getParticulaFallecido() == "1" ? "DE" : "VDA DE" }</td>
                                            <td>${rd.getApellido2Fallecido()}</td>
                                            <td>${rd.getNombre1Fallecido()}</td>
                                            <td>${rd.getNombre2Fallecido()}</td>
                                            <td>${rd.getSexo()}</td>
                                            <td><label id="fechadef<%=i%>" ></label> <script>cambiarFomatoFecha('${rd.getFechaDefuncion()}', "fechadef<%=i%>", "innerhtml");</script></td>
                                            <td><input type="checkbox" name="check<%=i%>" id="check<%=i%>" value="${rd.getIdRD()}" /></td>
                                        </tr>
                                    </c:forEach>
                                    <% }%> 
                                    <input type="hidden" name="totalFiltro" id="totalFiltro" value="<%=i%>" />
                                </table>
                            </div>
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