<%-- 
    Document    : registrocivildefuncion
    Created on  : 
    Author      : Leonardo Reyes - IDSYSTEM
    Función     : Formulario inicial del proceso de expedir registros civiles de defunción.
                  Contine solo los campos requeridos para realizar una validación 
                  inicial sobre el nuevo registro civil.

    Modiicado:  Permitir que la selección del tipo de documento antecedente se realice 
                junto a la captura de los datos de los implicados
    Autor:      Leonardo Herrera Rojas
    Fecha:      18-03-2015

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
<%@page import="co.gov.rnec.srcw.config.PropertyGetter"%>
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
        <script type="text/javascript" src="js/general/general.js"></script>
        <script type="text/javascript" src="js/general/frmvalidaciones.js"></script>
        <script type="text/javascript" src="js/general/fechas.js"></script>
        <script type="text/javascript" src="js/logistica/generalLogistica.js"></script>
        <script type="text/javascript" src="js/defuncion/rcd.js"></script>
        <link href="styles/jquery-ui-1.9.2.custom.min.css" rel="stylesheet" type="text/css">
        <link href="styles/styles_ani.css" rel="stylesheet" type="text/css">
        <link href="styles/form_styles.css" rel="stylesheet" type="text/css">
        <link href="styles/menu.css" rel="stylesheet" type="text/css">
    </head>

    <body onload="getHora();
            cargarValExpRCD('${param.item}', '${not empty expRcd ? expRcd.getParticulaFallecido() : ""}',
                    '${expRcd.getClaseDocIdentidadFallecido().getClaseDoc()}',
                    '${expRcd.getSexo().getCodSexo()}',
                    '${expRcd.getClaseDocIdentidadDenunciante().getClaseDoc()}',
                    '${expRcd.getClaseDocIdentidadTestigo1().getClaseDoc()}',
                    '${expRcd.getClaseDocIdentidadTestigo2().getClaseDoc()}',
                    '${expRcd.getTipoDeclarante()}',
                    '${sessionScope.docAntecedente}');
            mostrarMensaje();">
        <div class="container">
            <jsp:include page="DesignTemplates/headerTemplate.jsp" />
            <div class="content"> 
                <h1><fmt:message key="exprcd.titulo.titulo" bundle="${defuncionLang}"/></h1>
                <form action="validarcd" method="post" id="rcdInit" name="rcdInit" onsubmit="return validarExpedirRCD();">
                    <hr>
                    <p>
                        <input type="submit" name="verificar" id="verificar" 
                               value="<fmt:message key="exprcd.boton.ingresar" bundle="${defuncionLang}"/>"
                               accesskey="V" tabindex="98" >
                        <input type="button" name="cancelar" id="cancelar" 
                               value="<fmt:message key="exprcd.boton.cancelar" bundle="${defuncionLang}"/>"
                               accesskey="C" onclick="cancelarProceso();" tabindex="99" >
                        <input type="hidden" name="modulo" id="modulo" value="${param.modulo}">
                        <input type="hidden" name="item" id="item" value="${param.item}">
                        <input type="hidden" name="operacion" id="operacion" value="V">
                        <input type="hidden" name="camposMostrar" id="camposMostrar" value="">
                        <input type="hidden" name="validacion" id="validacion" value="">
                        <input type="hidden" name="docTestigos" id="docTestigos" value="">
                        <input type="hidden" name="reconfirmar" id="reconfirmar" value="">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                    </p>
                    <hr>
                    <div id="tabs">
                        <ul>
                            <li><a href="#tabs-1" class="tabTitle"><fmt:message key="exprcd.subtitulo.inscrito" bundle="${defuncionLang}"/></a></li>
                            <li><a href="#tabs-2" class="tabTitle"><fmt:message key="exprcd.subtitulo.declarante" bundle="${defuncionLang}"/></a></li>
                            <li><a href="#tabs-3" class="tabTitle"><fmt:message key="exprcd.subtitulo.testigos" bundle="${defuncionLang}"/></a></li>
                        </ul>
                        <div id="tabs-1">
                            <h2><fmt:message key="exprcd.subtitulo.inscrito" bundle="${defuncionLang}"/></h2>
                            <hr>
                            <div id="div-inscrito">
                                <table  width="600px">
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal td45">
                                            <label for="claseDocIFallecido"><fmt:message key="label.clasedoc" bundle="${generalLang}"/></label>
                                        </td>
                                        <td>&nbsp;&nbsp;</td>
                                        <td class="tdBackGround td50">
                                            <div id="div-claseDocIFallecido">
                                                <select name="claseDocIFallecido" id="claseDocIFallecido" 
                                                        class="ani-normalgrisdiez" 
                                                        onchange="mostrarBloque('camposMostrar', this.value),validarTipoDocumento('claseDocIFallecido','numDocFallecido');
                                                                limpiarDatosInscrito();"
                                                        tabindex="1" >
                                                    <option value="">
                                                        <fmt:message key="cmb.contenidobase" bundle="${generalLang}"/>
                                                    </option>
                                                </select>
                                            </div>
                                            <div id="img-claseDocIFallecido" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td><div id="div-claseDocFallecido-obl" style="display: none;">*</div></td>
                                        <td class="ani-normal">
                                            <label for="numDocFallecido"><fmt:message key="label.numdoc" bundle="${generalLang}"/></label>&nbsp;&nbsp;
                                        </td>
                                        <td>&nbsp;&nbsp;</td>
                                        <td class="tdBackGround">
                                            <div id="div-nuip">
                                                <input name="numDocFallecido" type="text" id="numDocFallecido" 
                                                       class="soloNumeros ani-normalgrisdiez rightText" maxlength="20" tabindex="2" 
                                                       value="${not empty expRcd ? expRcd.getNumDocIdentidadFallecido() : ""}"
                                                       onkeypress="validacionNumeroDoc();">

                                            </div>
                                            <div id="div-nuip-an" style="display: none;">
                                                <input name="numDocFallecidoRC" type="text" id="numDocFallecidoRC"
                                                       class="ani-normalgrisdiez rightText noPaste" maxlength="20" tabindex="2" 
                                                       value="${not empty expRcd ? expRcd.getNumDocIdentidadFallecido() : ""}">
                                            </div>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="docAntecedente"><fmt:message key="exprcd.label.defuncion.doc" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td>&nbsp;&nbsp;</td>
                                        <td class="tdBackGround">
                                            <select name="docAntecedente" id="docAntecedente" class="ani-normalgrisdiez" 
                                                    tabindex="10" >
                                                <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>

                                            </select>
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <br>
                            <div id="div-nafs" style="display: none;">
                                <table class="tableNAFS">
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal td14"><label for="apellido1Fallecido"><fmt:message key="label.apellido1" bundle="${generalLang}"/></label></td>
                                        <td class="tdBackGround td42">
                                            <input name="apellido1Fallecido" type="text" id="apellido1Fallecido" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="3" size="30" maxlength="60" 
                                                   value="${expRcd.getApellido1Fallecido()}">
                                            &nbsp;&nbsp;
                                            <div id="div-particulaFallecido" class="floatright">
                                                <select name="particulaFallecido" id="particulaFallecido" class="ani-normalgrisdiez" tabindex="4">
                                                    <option value=""><fmt:message key="cmb.particula" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                            <div id="img-particulaFallecido" class="floatright" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                            <p class="clearfloat"></p>
                                        </td>
                                        <td>&nbsp;</td>
                                        <td class="ani-normal td14"><label for="apellido2Fallecido"><fmt:message key="label.apellido2" bundle="${generalLang}"/></label></td>
                                        <td class="tdBackGround td29">
                                            <input name="apellido2Fallecido" type="text" id="apellido2Fallecido" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="5" size="30" maxlength="60" 
                                                   value="${expRcd.getApellido2Fallecido()}">
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal"><label for="nombre1Fallecido"><fmt:message key="label.nombre1" bundle="${generalLang}"/></label></td>
                                        <td class="tdBackGround">
                                            <input name="nombre1Fallecido" type="text" id="nombre1Fallecido" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="6" size="30" maxlength="60" 
                                                   value="${expRcd.getNombre1Fallecido()}">
                                        </td>
                                        <td>&nbsp;</td>
                                        <td class="ani-normal"><label for="nombre2Fallecido"><fmt:message key="label.nombre2" bundle="${generalLang}"/></label></td>
                                        <td class="tdBackGround">
                                            <input name="nombre2Fallecido" type="text" id="nombre2Fallecido" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="7" size="30" maxlength="60" 
                                                   value="${expRcd.getNombre2Fallecido()}">
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="fechaDefuncion"><fmt:message key="exprcd.label.fchdefuncion" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td class="tdBackGround tdMedio">
                                            <input name="fechaDefuncion" type="text" id="fechaDefuncion" class="ani-normalgrisdiez datePicker" onKeyUp="this.value = formateafecha(this.value);" onBlur="validafecha(this.value, 'fechaDefuncion');
                                                    valFechaMenorActual('', 'fechaDefuncion', 'tabs-1');" tabindex="8" size="12" maxlength="10" value="${fechaDefuncion}">
                                            <label>(dd/mm/aaaa)</label>&nbsp;&nbsp;&nbsp;
                                        </td>
                                        <td>&nbsp;*</td>
                                        <td class="ani-normal"><label for="sexo"><fmt:message key="label.sexo" bundle="${generalLang}"/></label></td>
                                        <td class="tdBackGround">
                                            <div id="div-sexo">
                                                <select name="sexo" id="sexo" class="ani-normalgrisdiez" tabindex="9">
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                        </td>
                                    </tr>
                                </table>
                            </div>

                        </div>
                        <div id="tabs-2">
                            <h2><fmt:message key="exprcd.subtitulo.declarante" bundle="${defuncionLang}"/></h2>
                            <hr>
                            <table class="tableDocId">
                                <tr>
                                    <td>*</td>
                                    <td class="ani-normal">
                                        <label for="tipoDenunciante"><fmt:message key="exprcd.label.declarante.tipo" bundle="${defuncionLang}"/></label>
                                    </td>
                                    <td>&nbsp;&nbsp;&nbsp;</td>
                                    <td class="tdBackGround">
                                        <select name="tipoDenunciante" id="tipoDenunciante" class="ani-normalgrisdiez" tabindex="10" onchange="showDatosDeclarante()">
                                            <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                            <option value="J"><fmt:message key="cmb.declarante.label.juridico" bundle="${generalLang}"/></option>
                                            <option value="N"><fmt:message key="cmb.declarante.label.natural" bundle="${generalLang}"/></option>
                                        </select>
                                    </td>
                                </tr>
                                <tr><td colspan="4"><hr></td></tr>
                                <tr>
                                    <td colspan="4">
                                        <div id="div-tipoDenunciante" style="display: none">
                                            <table>
                                                <tr>
                                                    <td>*</td>
                                                    <td class="ani-normal td50">
                                                        <label for="claseDocDenunciante"><fmt:message key="label.clasedoc" bundle="${generalLang}"/></label>
                                                    </td>
                                                    <td>&nbsp;&nbsp;</td>
                                                    <td class="tdBackGround td45">
                                                        <div id="div-claseDocDenunciante">
                                                            <select name="claseDocDenunciante" id="claseDocDenunciante" class="ani-normalgrisdiez" tabindex="11" 
                                                                    onchange="document.getElementById('numDocDenunciante').value = '';">
                                                                <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                            </select>
                                                        </div>
                                                        <div id="img-claseDocDenunciante" style="display: none">
                                                            <img src="images/ajax-loader.gif" alt="Cargando">
                                                        </div>
                                                    </td>
                                                </tr>
                                                <tr>
                                                    <td>*</td>
                                                    <td class="ani-normal">
                                                        <label for="numDocDenunciante"><fmt:message key="label.numdoc" bundle="${generalLang}"/></label>
                                                    </td>
                                                    <td>&nbsp;&nbsp;</td>
                                                    <td class="tdBackGround">
                                                        <input name="numDocDenunciante" type="text" id="numDocDenunciante" 
                                                               class="rightText " maxlength="20" tabindex="12" 
                                                               value="${expRcd.getNumDocIdentidadDenunciante()}"
                                                               onblur="validarNumDocNumerico('claseDocDenunciante', 'numDocDenunciante', 'de');">
                                                    </td>
                                                </tr>
                                            </table>
                                        </div>
                                    </td>
                                </tr>
                            </table>
                        </div>
                        <div id="tabs-3">
                            <h2><fmt:message key="exprcd.subtitulo.testigos" bundle="${defuncionLang}"/></h2>
                            <hr>
                            <table class="tableDocId">
                                <tr>
                                    <td colspan="4">
                                        <h3><fmt:message key="exprcd.subtitulo.testigouno" bundle="${defuncionLang}"/></h3>
                                        <hr>
                                    </td>
                                </tr>
                                <tr>
                                    <td>*</td>
                                    <td class="ani-normal">
                                        <label for="claseDocTestigo1"><fmt:message key="label.clasedoc" bundle="${generalLang}"/></label>
                                        <input type="hidden" name="testigo" id="testigo" value="<%= PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO")%>">
                                    </td>
                                    <td>&nbsp;</td>
                                    <td class="tdBackGround">
                                        <div id="div-claseDocTestigo1">
                                            <select name="claseDocTestigo1" id="claseDocTestigo1" class="ani-normalgrisdiez" tabindex="13" 
                                                    onchange="jsDeshabilitarCampoNumDoc('numDocTestigo1', this.value, document.getElementById('testigo').value), validarTipoDocumento('claseDocTestigo1','numDocTestigo1')">
                                                <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                            </select>
                                        </div>
                                        <div id="img-claseDocTestigo1" style="display: none">
                                            <img src="images/ajax-loader.gif" alt="Cargando">
                                        </div>
                                    </td>
                                </tr>
                                <tr>
                                    <td></td>
                                    <td class="ani-normal">
                                        <label for="numDocTestigo1"><fmt:message key="label.numdoc" bundle="${generalLang}"/></label>
                                    </td>
                                    <td>&nbsp;</td>
                                    <td class="tdBackGround">
                                        <input name="numDocTestigo1" type="text" id="numDocTestigo1" class="soloNumeros rightText" maxlength="20" tabindex="14" value="${expRcd.getNumDocIdentidadTestigo1()}">
                                    </td>
                                </tr>
                                <tr>
                                    <td colspan="4" class="ani-normal">
                                        <hr><br>
                                        <h3><fmt:message key="exprcd.subtitulo.testigodos" bundle="${defuncionLang}"/></h3>
                                        <hr>
                                    </td>
                                </tr>
                                <tr>
                                    <td>*</td>
                                    <td class="ani-normal">
                                        <label for="claseDocTestigo2"><fmt:message key="label.clasedoc" bundle="${generalLang}"/></label>
                                    </td>
                                    <td>&nbsp;</td>
                                    <td class="tdBackGround">
                                        <div id="div-claseDocTestigo2">
                                            <select name="claseDocTestigo2" id="claseDocTestigo2" class="ani-normalgrisdiez" tabindex="15" 
                                                    onchange="jsDeshabilitarCampoNumDoc('numDocTestigo2', this.value, document.getElementById('testigo').value),validarTipoDocumento('claseDocTestigo2','numDocTestigo2')">
                                                <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                            </select>
                                        </div>
                                        <div id="img-claseDocTestigo2" style="display: none">
                                            <img src="images/ajax-loader.gif" alt="Cargando">
                                        </div>
                                    </td>
                                </tr>
                                <tr>
                                    <td></td>
                                    <td class="ani-normal">
                                        <label for="numDocTestigo2"><fmt:message key="label.numdoc" bundle="${generalLang}"/></label>
                                    </td>
                                    <td>&nbsp;</td>
                                    <td class="tdBackGround">
                                        <input name="numDocTestigo2" type="text" id="numDocTestigo2" class="soloNumeros rightText" maxlength="20" tabindex="16" value="${expRcd.getNumDocIdentidadTestigo2()}">
                                    </td>
                                </tr>
                            </table>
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

            function mostrarMensaje() {
                if ('${mensajeExpRCD}' != '') {

                    if ('${reconfirmar}' == 'false') {
                        var x = confirm('${mensajeExpRCD}');

                        document.getElementById("reconfirmar").value = !x;

                        if (x) {
                            document.getElementById("rcdInit").submit();
                        } else {
                            cancelarProceso();
                        }
                    } else {
                        alert('${mensajeExpRCD}');
                    }
                }
            }
        </script>

        <c:remove var="mensajeExpRCD" scope="session"/>
        <c:remove var="reconfirmar" scope="session"/>
    </body>
</html>