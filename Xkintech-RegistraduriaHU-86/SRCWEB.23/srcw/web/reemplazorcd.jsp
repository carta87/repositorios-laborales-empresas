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


<%--
    Modificado: la selección del tipo de documento antecedente se realice junto 
                a la captura de los datos de los implicados
    Autor:      Leonardo Herrera Rojas
    Fecha:      19-03-2015

    Modificacion:   Se añaden las cabeceras y parametros csrf.
    Autor:          Jose Polo
    Fecha:          23/10/2018

    Modificacion:   Se modifica el header como include desde el template
                    "./DesignTemplates/headerTemplate.jsp" para mantener los 
                    cambios globales.
    Autor:          Sergio Portilla
    Fecha:          12/02/2019
--%>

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
        <script type="text/javascript" src="js/defuncion/rcd.js"></script>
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
                cargarValReRCD('${param.item}', '${param.operacion}');">
        <div class="container">
            <jsp:include page="DesignTemplates/headerTemplate.jsp" />
            <div class="content"> 
                <h1><fmt:message key="rercd.label.titulo" bundle="${defuncionLang}"/></h1>
                <form action="ReemplazoRCD" method="post" name="rcdInit"  id="rcdInit" onsubmit="return validarReRCD();">
                    <hr>
                    <p>
                        <c:choose>
                            <c:when test="${not empty param.operacion && param.operacion == 'VL-2'}">
                                <input type="submit" name="continuar" id="continuar" value="<fmt:message key="boton.continuar" bundle="${generalLang}"/>" accesskey="O" tabindex="98" >
                            </c:when>
                            <c:otherwise>
                                <input type="submit" name="verificar" id="verificar" value="<fmt:message key="exprcd.boton.ingresar" bundle="${defuncionLang}"/>" accesskey="V" tabindex="98" >
                            </c:otherwise>
                        </c:choose>
                        
                        <input type="reset" name="cancelar" id="cancelar" value="<fmt:message key="exprcd.boton.cancelar" bundle="${defuncionLang}"/>" accesskey="C" tabindex="99" onclick="cancelarFrm('index', 'msgCancelar');" >
                        
                        <input type="hidden" name="modulo" id="modulo" value="${param.modulo}">
                        <input type="hidden" name="item" id="item" value="${param.item}">
                        <input type="hidden" name="camposMostrar" id="camposMostrar" value="">
                        <input type="hidden" name="validacion" id="validacion" value="">
                        <input type="hidden" name="listaNotas" id="listaNotas" value="">
                        <input type="hidden" name="listaNotasRe" id="listaNotasRe" value="">
                        <input type="hidden" name="msgCancelar" id="msgCancelar" value="<fmt:message key="rercd.label.msgcancelar" bundle="${defuncionLang}"/>">
                        <input type="hidden" name="descAntecedente" id="descAntecedente" value="">
                        <% if (request.getParameter("operacion") == null) {%>
                        <input type="hidden" name="operacion" id="operacion" value="VL-1">
                        <% } else {%>
                        <input type="hidden" name="operacion" id="operacion" value="${param.operacion}">
                        <% }%>
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                    </p>
                    <hr>
                    <div id="tabs">
                        <ul>
                            <li><a href="#tabs-1"><fmt:message key="rercd.label.inicio" bundle="${defuncionLang}"/></a></li>

                        </ul>
                        <div id="tabs-1">

                            <table width="800" border="0" cellpadding="0" cellspacing="0">
                                <tr>
                                    <td width="200" class="ani-normal">
                                        <label>* <fmt:message key="rercd.label.serial" bundle="${defuncionLang}"/></label>
                                    </td>
                                    <td width="600" bgcolor="#EEEEEE">
                                        <input name="serial" type="text" id="serial" maxlength="10" class="soloNumeros"  value="${param.serial}"
                                               <% if (request.getParameter("serial") != null && !request.getParameter("serial").isEmpty()) {%>
                                               readonly="readOnly"
                                               <% }%>       
                                               >
                                    </td>
                                </tr>
                                <tr>
                                    <td class="ani-normal">
                                        <label>* <fmt:message key="rercd.label.fechainscripcion" bundle="${defuncionLang}"/> </label>
                                    </td>
                                    <td bgcolor="#EEEEEE">
                                        <input name="fechaInscripcion" type="text" id="fechaInscripcion"   size="12" maxlength="10" value="${param.fechaInscripcion}"
                                               <% if (request.getParameter("fechaInscripcion") != null && !request.getParameter("fechaInscripcion").isEmpty()) {%>
                                               class="ani-normalgrisdiez" 
                                               readonly="readOnly"
                                               <% } else {%>
                                               class="ani-normalgrisdiez datePicker" onKeyUp="this.value = formateafecha(this.value);" onBlur="validafecha(this.value, 'fechadef'); valFechaMenorActualA('def', 'fechaInscripcion', 'tabs-1');"       
                                               <% }%>
                                               > (dd/mm/aaaa)
                                    </td>
                                </tr>
                            </table>
                                               <br>
                            <div id="motivo" style="visibility: hidden">
                                <table width="800" border="0" cellpadding="0" cellspacing="0">
                                    <tr>
                                        <td colspan="2" width="200" class="ani-normal">
                                            <h3><label><fmt:message key="rercd.label.seleccioneant" bundle="${defuncionLang}"/></label></h3>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td width="300" class="ani-normal">* 
                                            <label><fmt:message key="rercd.label.antecedente" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td width="500" bgcolor="#EEEEEE">
                                            <div  id="div-tipoDocAntecednte" >
                                                <select name="tipoDocAntecednte" id="tipoDocAntecednte">
                                                    <option value="">Seleccione</option>
                                                </select>
                                            </div>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td  class="ani-normal">* 
                                            <label><fmt:message key="rercd.label.descantecedente" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td  bgcolor="#EEEEEE">
                                            <input name="descAntecedenteNota" type="text" id="descAntecedenteNota" 
                                                   class="ani-normalgrisdiez" 
                                                   tabindex="25" size="30" maxlength="100" 
                                                   value="">
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal">* 
                                            <label><fmt:message key="rercd.label.motivo" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td bgcolor="#EEEEEE">
                                           
                                        </td>
                                    </tr>
                                     <tr>
                                         <td colspan="2" class="ani-normal">
                                              <div  id="div-Motivo" >
                                                <table id="table-notas" class="tableNotas">
                                                    <thead>
                                                        <tr>
                                                            <th class="thHeader"><fmt:message key="exprcd.label.notas.seleccione" bundle="${defuncionLang}"/></th>
                                                            <th class="thHeader"><fmt:message key="rercd.label.motivo" bundle="${defuncionLang}"/></th>
                                                            
                                                        </tr>
                                                    </thead>
                                                    <tbody>
                                                        <tr>
                                                            <td colspan="2"></td>
                                                        </tr>
                                                    </tbody>
                                                    <input type="hidden" name="numNotas" id="numNotas" value="" />
                                                </table>
                                            </div>
                                         </td>
                                     </tr>    
                                </table>
                            </div>
                        </div>

                    </div>
                    <hr>
                </form>
            </div>
            <!-- end .container -->
        </div>

        <script type="text/javascript">
            window.onbeforeunload = confirmExit;
            function confirmExit() {
            <c:remove var="expRcd" scope="session" />
            <c:remove var="fechaDefuncion" scope="session" />
            }
        </script>
    </body>
</html>