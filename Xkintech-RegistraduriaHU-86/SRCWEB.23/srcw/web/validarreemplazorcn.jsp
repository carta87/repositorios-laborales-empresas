<%-- 
    Document    : validarreemplazorcn
    Created on  : 18/06/2013, 02:40:26 PM
    Author      : Leonardo Reyes - IDSYSTEM
    Función     : Formulario inicial del proceso de reemplazo de serial RCN.

    Modificado: Incluir el campo para permitir la captura de la descripción 
                del documento antecedente.
    Autor:      Leonardo Herrera Rojas
    Fecha:      10-04-2015

    Modificación: Se cambio el máximo número de caracteres para el serial.
    Autor:        Leonardo Reyes
    Fecha:        31-08-2016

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

<c:set var="language" value="${not empty sessionScope.language ? sessionScope.language : pageContext.request.locale}" scope="page" />
<fmt:setLocale value="${language}" />

<!-- Archvos interfaz de lengaue -->
<fmt:setBundle basename="co.gov.rnec.srcw.languages.Mensajes" var="generalLang"/>
<fmt:setBundle basename="co.gov.rnec.srcw.languages.MensajesNacimiento" var="nacimientoLang"/>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">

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
        <script type="text/javascript" src="js/general/general.js"></script>
        <script type="text/javascript" src="js/general/frmvalidaciones.js"></script>
        <script type="text/javascript" src="js/general/fechas.js"></script>
        <script type="text/javascript" src="js/logistica/generalLogistica.js"></script>
        <script type="text/javascript" src="js/nacimiento/reemplazorcn.js"></script>
        <link href="styles/jquery-ui-1.9.2.custom.min.css" rel="stylesheet" type="text/css">
        <link href="styles/styles_ani.css" rel="stylesheet" type="text/css">
        <link href="styles/form_styles.css" rel="stylesheet" type="text/css">
        <link href="styles/menu.css" rel="stylesheet" type="text/css">
    </head>
    <body onLoad="getHora();
            cargarReemRCN('${docAntRCN}');
        mostrarMensaje();">
        <div class="container">
            <jsp:include page="DesignTemplates/headerTemplate.jsp" />
            <div id="formulario" class="content">
                <h1><fmt:message key="rrcn.titulo.titulo" bundle="${nacimientoLang}"/></h1>
                <form action="reemplazorcn" method="post" id="valExpRCN" name="valExpRCN" onsubmit="return validarReemplazoRCN(${not empty operacionRRCNV && operacionRRCNV == 'V'});">
                    <hr>
                    <p>
                        <c:choose>
                            <c:when test="${not empty operacionRRCNV && operacionRRCNV == 'V'}">
                                <input  type="submit" name="continuar" id="continuar" value="<fmt:message key="boton.continuar" bundle="${generalLang}"/>" accesskey="O" tabindex="98" onclick="alertaCambioNuip();">
                            </c:when>
                            <c:otherwise>
                                <input type="submit" name="verificar" id="verificar" value="<fmt:message key="boton.ingresar" bundle="${generalLang}"/>" accesskey="V" tabindex="98" onclick="sessionStorage.clear();">
                                
                            </c:otherwise>
                        </c:choose>
                        <input type="button" name="cancelar" id="cancelar" value="<fmt:message key="boton.cancelar" bundle="${generalLang}"/>" accesskey="C" onclick="cancelarProceso();" tabindex="99" >
                        <input type="hidden" name="modulo" id="modulo" value="${param.modulo}">
                        <input type="hidden" name="item" id="item" value="${param.item}">
                        <input type="hidden" name="validacion" id="validacion" value="">
                        <input type="hidden" name="listaNotas" id="listaNotas" value='${notasReemplazoRCN}'>
                        <input type="hidden" name="numNotas" id="numNotas" value="">
                        <input type="hidden" name="operacionRRCN" id="operacionRRCN" value="${operacionRRCNV}">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                    </p>
                    <hr>
                    <div>
                        <div id="div-serial">
                            <table class="noPaddingNoSpacing">
                                <tr>
                                    <td class="td2">*</td>
                                    <td class="ani-normal td25">
                                        <label for="serial"><fmt:message key="rrcn.label.serial" bundle="${nacimientoLang}"/></label>
                                    </td>
                                    <td>&nbsp;&nbsp;</td>
                                    <td class="tdBackGround td70">
                                        <input name="serial" type="text" id="serial" class="soloNumeros ani-normalgrisdiez" maxlength="10" tabindex="1" value="${serialAreemplazarRCN}" ${not empty operacionRRCNV && operacionRRCNV == 'V' ? 'readonly="readonly"' : '' }>
                                        <c:if test="${faltaSerialRRCN}" var="a" scope="session">
                                            <div class="floatright textoError"><fmt:message key="rrcn.alert.serial" bundle="${nacimientoLang}"/></div>
                                            <div class="clearfloat"></div>
                                        </c:if>
                                    </td>
                                </tr>
                                <tr>
                                    <td>*</td>
                                    <td class="ani-normal">
                                        <label for="fechaInscripcion"><fmt:message key="rrcn.label.fchinscripcion" bundle="${nacimientoLang}"/></label>&nbsp;&nbsp;
                                    </td>
                                    <td>&nbsp;&nbsp;</td>
                                    <td class="tdBackGround">
                                        <input type="hidden" id="fechaInscripcionH" name="fechaInscripcionH" value="${fechaInscripcionRCN}">
                                        <input type="text" id="fechaInscripcion" name="fechaInscripcion" class="ani-normalgrisdiez datePicker" 
                                               tabindex="8" size="12" maxlength="10" value="${fechaInscripcionRCN}" 
                                               onKeyUp="this.value=formateafecha(this.value);" 
                                               onBlur="validafecha(this.value, 'fechaInscripcion');valFechaMenorActualA('', 'fechaInscripcion', '');" 
                                               ${not empty operacionRRCNV && operacionRRCNV == 'V' ? 'disabled="disabled" readonly="readonly"' : '' }>
                                        <c:if test="${faltaFechaRRCN}" var="a" scope="session">
                                            <div class="floatright textoError"><fmt:message key="rrcn.alert.fchinscripcion" bundle="${nacimientoLang}"/></div>
                                            <div class="clearfloat"></div>
                                        </c:if>
                                    </td>
                                </tr>
                            </table>
                        </div>
                        <hr>
                        <div>
                            <c:if test="${not empty operacionRRCNV && operacionRRCNV == 'V'}" var="dAnt" scope="session">
                                <h3><fmt:message key="rrcn.label.reemplazo" bundle="${nacimientoLang}"/></h3>
                                <table>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="docAntecedente"><fmt:message key="rrcn.label.docant" bundle="${nacimientoLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <div id="div-docAntecedente">
                                                <select name="docAntecedente" id="docAntecedente" class="ani-normalgrisdiez" onchange="cargarMotivos('listaNotas', 'numNotas', this.value, 'table-motivos');" tabindex="3" >
                                                    <c:choose>
                                                        <c:when test="${not empty rRcnDocAntecedentes}">
                                                            <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                            <c:forEach var="docAnt" items="${rRcnDocAntecedentes}">
                                                                <option value="${docAnt.getCodTipoDocAntecedente()}" ${not empty docAntRCN && docAntRCN == docAnt.getCodTipoDocAntecedente() ? 'selected="selected"' : ''}>
                                                                    ${not empty docAnt.getDescripcion() ? docAnt.getDescripcion().trim() : "" }
                                                                </option>
                                                            </c:forEach>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </select>
                                            </div>
                                            <div id="img-docAntecedente" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                            <c:if test="${faltaDocRRCN}" var="a" scope="session">
                                                <div class="floatright textoError"><fmt:message key="rrcn.alert.docAntecedente" bundle="${nacimientoLang}"/></div>
                                                <div class="clearfloat"></div>
                                            </c:if>
                                        </td>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="descDocAntecedente"><fmt:message key="exprcn.label.nacimiento.descdocantecedente" bundle="${nacimientoLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <textarea name="descDocAntecedente" type="text" id="descDocAntecedente" class="ani-normalgrisdiez" style="width: 99%; resize:none;" tabindex="29" maxlength="490"></textarea>
                                        </td>
                                    </tr>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="motivos"><fmt:message key="label.motivos.reemplazo" bundle="${generalLang}"/></label>
                                        </td>
                                        <td>
                                            <div class="divMotivosScroll">
                                                <table id="table-motivos" class="tableMotivos">
                                                    <thead>
                                                        <tr>
                                                            <th class="thHeader"><fmt:message key="rrcn.table.seleccione" bundle="${nacimientoLang}"/></th>
                                                            <th class="thHeader"><fmt:message key="rrcn.table.motivos" bundle="${nacimientoLang}"/></th>
                                                        </tr>
                                                    </thead>
                                                    <tbody>
                                                        <tr>
                                                            <td></td>
                                                            <td></td>
                                                        </tr>
                                                    </tbody>
                                                </table>
                                            </div>
                                            <c:if test="${faltaMotivosRRCN}" var="a" scope="session">
                                                <div class="textoError"><fmt:message key="rrcn.alert.motivos" bundle="${nacimientoLang}"/></div>
                                            </c:if>
                                        </td>
                                    </tr>
                                </table>
                            </c:if>
                        </div>
                    </div>
                </form>
            </div><div id="dialogoo" hidden="hidden">¿La sentencia indica cambio de NUIP?</div>
        </div>
        <script type="text/javascript">
            window.onbeforeunload = confirmExit;

            function mostrarMensaje() {
                if ('${mensajeRRcn}' != '') {
                    alert('${mensajeRRcn}');
                }
            }

            function confirmExit() {
            <c:remove var="mensajeRRcn" scope="session"/>
            <c:remove var="serialAreemplazarRCN" scope="session" />
            <c:remove var="fechaInscripcionRCN" scope="session" />
            <c:remove var="rRcnDocAntecedentes" scope="session" />
            <c:remove var="docAntRCN" scope="session" />
            <c:remove var="motivosRRCN" scope="session" />
            <c:remove var="faltaSerialRRCN" scope="session" />
            <c:remove var="faltaFechaRRCN" scope="session" />
            <c:remove var="faltaDocRRCN" scope="session" />
            <c:remove var="faltaMotivosRRCN" scope="session" />
            <c:remove var="operacionRRCNV" scope="session" />
            }

            var lista = document.getElementById('docAntecedente');
            if (lista != null) {
                lista.addEventListener('change', (event) => {
                    localStorage.setItem('nuip', false);
                });
            }
            localStorage.removeItem('nuip');
            function popUp(valorcheck) {
                var lista = document.getElementById('docAntecedente');
                var statusnuip;

                statusnuip = localStorage.getItem('nuip') ? localStorage.getItem('nuip') : false;
                
                if (valorcheck == 116 && ((lista.value == 'DA') || (lista.value == 'SU')) && (statusnuip == false || (statusnuip == 'false'))) {
                    statusnuip = localStorage.setItem('nuip', true);
                    } else if (valorcheck == 116 && ((lista.value == 'DA') || (lista.value == 'SU'))) {
                    statusnuip = localStorage.setItem('nuip', false);
                    }
            }

            function alertaCambioNuip() {

                if (localStorage.getItem('nuip') == false || localStorage.getItem('nuip') == 'false' || localStorage.getItem('nuip') == 'null' || localStorage.getItem('nuip') == null) {
                    console.log("Continua sin Modificar NUIP");
                } else {
                    $('form').submit(function (ev) {
                        event.preventDefault();
                        $(function () {
                            $("#dialogoo").dialog({
                                modal: true,
                                resizable: false,
                                buttons: {
                                    "Si": function () {
                                        localStorage.setItem('recargar', true);
                                        $("#valExpRCN").unbind('submit').submit();
                                        $("#dialogoo").dialog('close');
                                    },
                                    "No": function () {
                                        localStorage.setItem('recargar', false);
                                        $("#valExpRCN").unbind('submit').submit();
                                        $("#dialogoo").dialog('close');
                                    }
                                }
                            }).dialog("widget").find(".ui-dialog-titlebar").hide();
                        });

                    });
                }
            }
        </script>
    </body>
</html>