<%-- 
    Document    : validarexpedirrcn
    Created on  : 9/05/2013, 11:31:10 AM
    Author      : Leonardo Reyes - IDSYSTEM
    Función     : Formulario inicial del proceso de expedir registros civiles de nacimiento.
                  Contine solo los campos requeridos para realizar una validación 
                  inicial sobre el nuevo registro civil.

    Modificado: Ampliar la longitud del campo descDocAntecedente.
    Autor:      Leidy Rico
    Fecha:      17-01-2017

    Modificado: FAE_006
    Autor:      Sergio Andrés Martínez
    Fecha:      07-07-2017
    Función     Invocar el método inhabilitarCamposGrupo del archivo expnacimiento.js
                con el fin de inhabilitar los campos necesarios cuando el grupo
                del usuario es 'FUNCIONARIOS CLINICAS HOSPITALES'

    Modificacion:   Se añaden las cabeceras y parametros csrf.
    Autor:          Jose Polo
    Fecha:          23/10/2018

    Modificacion:   Se modifica el header como include desde el template
                    "./DesignTemplates/headerTemplate.jsp" para mantener los 
                    cambios globales.
    Autor:          Sergio Portilla
    Fecha:          12/02/2019

    Modificacion:   Se elimina el llamado a la funcion inhabilitarCamposGrupo
    Autor:          Jose Polo
    Fecha:          19/02/2019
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
        <script type="text/javascript" src="js/nacimiento/expnacimiento.js"></script>
        <link href="styles/jquery-ui-1.9.2.custom.min.css" rel="stylesheet" type="text/css">
        <link href="styles/styles_ani.css" rel="stylesheet" type="text/css">
        <link href="styles/form_styles.css" rel="stylesheet" type="text/css">
        <link href="styles/menu.css" rel="stylesheet" type="text/css">
    </head>
    <body onLoad="getHora();
            cargarValidarExpRCN(${param.item}, '${not empty expRcn ? expRcn.getParticulaInscrito() : ""}',
                    '${expRcn.getClaseDocIdentidadInscrito().getClaseDoc()}',
                    '${expRcn.getSexo().getCodSexo()}',
                    '${expRcn.getClaseDocIdentidadPadre().getClaseDoc()}',
                    '${expRcn.getClaseDocIdentidadMadre().getClaseDoc()}',
                    '${expRcn.getClaseDocIdentidadDeclarante().getClaseDoc()}',
                    '${expRcn.getClaseDocIdentidadTestigo1().getClaseDoc()}',
                    '${expRcn.getClaseDocIdentidadTestigo2().getClaseDoc()}',
                    '${expRcn.getTipoDeclarante()}');
            mostrarMensaje();
            habilitarNafs();
            ">
        <div class="container">
            <jsp:include page="DesignTemplates/headerTemplate.jsp" />
            <div id="formulario" class="content">
                <h1><fmt:message key="exprcn.titulo.titulo" bundle="${nacimientoLang}"/></h1>
                <form action="expedirrcn" method="post" id="valExpRCN" name="valExpRCN" onsubmit="return validarExpedirRcn();">
                    <hr>
                    <p>
                        <input type="submit" name="verificar" id="verificar" value="<fmt:message key="exprcn.boton.ingresar" bundle="${nacimientoLang}"/>" accesskey="V" tabindex="98" >
                        <input type="button" name="cancelar" id="cancelar" value="<fmt:message key="exprcn.boton.cancelar" bundle="${nacimientoLang}"/>" accesskey="C" onclick="cancelarProceso();" tabindex="99" >
                        <input type="hidden" name="modulo" id="modulo" value="${param.modulo}">
                        <input type="hidden" name="item" id="item" value="${param.item}">
                        <input type="hidden" name="particula-sv" id="particula-sv" value="${particula-sv}">
                        <input type="hidden" name="operacion" id="operacion" value="V">
                        <input type="hidden" name="camposMostrar" id="camposMostrar" value="">
                        <input type="hidden" name="validacion" id="validacion" value="">
                        <input type="hidden" name="reconfirmar" id="reconfirmar" value="">
                        <input type="hidden" name="operacionRRCN" id="operacionRRCN" value="${operacionRRCNV}">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                    </p>
                    <hr>
                    <div id="tabs">
                        <ul>
                            <li><a href="#tabs-1"><fmt:message key="exprcn.subtitulo.inscrito" bundle="${nacimientoLang}"/></a></li>
                            <li><a href="#tabs-2"><fmt:message key="exprcn.subtitulo.padres" bundle="${nacimientoLang}"/></a></li>
                            <li><a href="#tabs-3"><fmt:message key="exprcn.subtitulo.declarante" bundle="${nacimientoLang}"/></a></li>
                            <li id="tab-title-4"><a href="#tabs-4" ><fmt:message key="exprcn.subtitulo.testigos" bundle="${nacimientoLang}"/></a></li>
                        </ul>
                        <div id="tabs-1">
                            <h2><fmt:message key="exprcn.subtitulo.inscrito" bundle="${nacimientoLang}"/></h2>
                            <hr>
                            <div id="div-inscrito">
                                <table class="tableDocId">
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal td45">
                                            <label for="claseDocNacimiento"><fmt:message key="label.clasedoc" bundle="${generalLang}"/></label>
                                        </td>
                                        <td>&nbsp;&nbsp;</td>
                                        <td class="tdBackGround td50">
                                            <div id="div-claseDocNacimiento">
                                                <select name="claseDocNacimiento" id="claseDocNacimiento" class="ani-normalgrisdiez" 
                                                        onchange="limpiarDatosInscrito();
                                                                mostrarBloque('camposMostrar', this.value);mostrarOcultarBloque('div-claseDocNacimiento-obl', $('#div-nafs').css('display') === 'none' ? true : false);
                                                                jsDeshabilitarCampoNumDoc('numDocNacimiento', this.value)" 
                                                        tabindex="1" >
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                            <div id="img-claseDocNacimiento" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td><div id="div-claseDocNacimiento-obl" style="display: none;">*</div></td>
                                        <td class="ani-normal">
                                            <label for="numDocNacimiento"><fmt:message key="label.numdoc" bundle="${generalLang}"/></label>&nbsp;&nbsp;
                                        </td>
                                        <td>&nbsp;&nbsp;</td>
                                        <td class="tdBackGround">
                                            <input name="numDocNacimiento" type="text" id="numDocNacimiento" 
                                                   class="numbersOnly ani-normalgrisdiez" maxlength="20" tabindex="2" 
                                                   value="${not empty expRcn ? expRcn.getNumeroDocIdentidadInscrito() : ""}">
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <br>
                            <div id="div-nafs" style="display: none;">
                                <table class="tableNAFS">
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal td14"><label for="apellido1Nacimiento"><fmt:message key="label.apellido1" bundle="${generalLang}"/></label></td>
                                        <td class="tdBackGround td42">
                                            <input name="apellido1Nacimiento" type="text" id="apellido1Nacimiento" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="3" size="30" maxlength="60" 
                                                   value="${expRcn.getPrimerApellidoInscrito()}">
                                            &nbsp;&nbsp;
                                            <div id="div-particulaNacimiento" class="floatright">
                                                <select name="particulaNacimiento" id="particulaNacimiento" class="ani-normalgrisdiez" tabindex="4">
                                                    <option value=""><fmt:message key="cmb.particula" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                            <div id="img-particulaNacimiento" class="floatright" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                            <p class="clearfloat"></p>
                                        </td>
                                        <td>&nbsp;</td>
                                        <td class="ani-normal td14"><label for="apellido2Nacimiento"><fmt:message key="label.apellido2" bundle="${generalLang}"/></label></td>
                                        <td class="tdBackGround td29">
                                            <input name="apellido2Nacimiento" type="text" id="apellido2Nacimiento" 
                                                   class="ani-normalgrisdiez" tabindex="5" size="30" maxlength="60" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   value="${expRcn.getSegundoApellidoInscrito()}">
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal"><label for="nombre1Nacimiento"><fmt:message key="label.nombre1" bundle="${generalLang}"/></label></td>
                                        <td class="tdBackGround">
                                            <input name="nombre1Nacimiento" type="text" id="nombre1Nacimiento" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="6" size="30" maxlength="60" value="${expRcn.getPrimerNombreInscrito()}">
                                        </td>
                                        <td>&nbsp;</td>
                                        <td class="ani-normal"><label for="nombre2Nacimiento"><fmt:message key="label.nombre2" bundle="${generalLang}"/></label></td>
                                        <td class="tdBackGround">
                                            <input name="nombre2Nacimiento" type="text" id="nombre2Nacimiento" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="7" size="30" maxlength="60" value="${expRcn.getSegundoNombreInscrito()}">
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="fechaNacimiento"><fmt:message key="exprcn.label.fchnacimiento" bundle="${nacimientoLang}"/></label>
                                        </td>
                                        <td class="tdBackGround tdMedio">
                                            <input name="fechaNacimiento" type="text" id="fechaNacimiento" class="ani-normalgrisdiez datePicker" onKeyUp="this.value = formateafecha(this.value);" onBlur="validafecha(this.value, 'fechaNacimiento');
                                                    valFechaMenorActualA('', 'fechaNacimiento', 'tabs-1');" tabindex="8" size="12" maxlength="10" value="${fechaNacimiento}">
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
                            <h2><fmt:message key="exprcn.subtitulo.padres" bundle="${nacimientoLang}"/></h2>
                            <hr>
                            <table class="tableDocId">
                                <tr>
                                    <td colspan="4">
                                        <h3><fmt:message key="exprcn.subtitulo.padre" bundle="${nacimientoLang}"/></h3>
                                        <hr>
                                    </td>
                                </tr>
                                <tr>
                                    <td>*</td>
                                    <td class="ani-normal">
                                        <label for="claseDocPadre"><fmt:message key="label.clasedoc" bundle="${generalLang}"/></label>
                                    </td>
                                    <td>&nbsp;</td>
                                    <td class="tdBackGround">
                                        <div id="div-claseDocPadre">
                                            <select name="claseDocPadre" id="claseDocPadre" class="ani-normalgrisdiez" 
                                                    onchange="document.getElementById('numDocPadre').value = '';jsDeshabilitarCampoNumDoc('numDocPadre', this.value)" tabindex="13" >
                                                <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                            </select>
                                        </div>
                                        <div id="img-claseDocPadre" style="display: none">
                                            <img src="images/ajax-loader.gif" alt="Cargando">
                                        </div>
                                    </td>
                                </tr>
                                <tr>
                                    <td></td>
                                    <td class="ani-normal">
                                        <label for="numDocPadre"><fmt:message key="label.numdoc" bundle="${generalLang}"/></label>
                                    </td>
                                    <td>&nbsp;</td>
                                    <td class="tdBackGround">
                                        <input name="numDocPadre" type="text" id="numDocPadre" class="rightText noPaste" 
                                               maxlength="20" tabindex="14" value="${expRcn.getNumeroDocIdentidadPadre()}"
                                               onblur="validarNumDocNumerico('claseDocPadre', 'numDocPadre', 'pp');">
                                    </td>
                                </tr>
                                <tr>
                                    <td></td>
                                    <td class="ani-normal">
                                        <label for="pasarDatosPadre"><fmt:message key="exprcn.label.comodeclarante" bundle="${nacimientoLang}"/></label>
                                    </td>
                                    <td>&nbsp;</td>
                                    <td class="tdBackGround">
                                        <input type="button" value="<fmt:message key="exprcn.label.usar" bundle="${nacimientoLang}"/>"  onclick="usarDatos(1)">
                                    </td>
                                </tr>
                                <tr>
                                    <td colspan="4" class="ani-normal">
                                        <hr><br>
                                        <h3><fmt:message key="exprcn.subtitulo.madre" bundle="${nacimientoLang}"/></h3>
                                        <hr>
                                    </td>
                                </tr>
                                <tr>
                                    <td>*</td>
                                    <td class="ani-normal">
                                        <label for="claseDocMadre"><fmt:message key="label.clasedoc" bundle="${generalLang}"/></label>
                                    </td>
                                    <td>&nbsp;</td>
                                    <td class="tdBackGround">
                                        <div id="div-claseDocMadre">
                                            <select name="claseDocMadre" id="claseDocMadre" class="ani-normalgrisdiez" 
                                                    onchange="document.getElementById('numDocMadre').value = '';
                                                            jsDeshabilitarCampoNumDoc('numDocMadre', this.value)" tabindex="15" >
                                                <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                            </select>
                                        </div>
                                        <div id="img-claseDocMadre" style="display: none">
                                            <img src="images/ajax-loader.gif" alt="Cargando">
                                        </div>
                                    </td>
                                </tr>
                                <tr>
                                    <td></td>
                                    <td class="ani-normal">
                                        <label for="numDocMadre"><fmt:message key="label.numdoc" bundle="${generalLang}"/></label>
                                    </td>
                                    <td>&nbsp;</td>
                                    <td class="tdBackGround">
                                        <input name="numDocMadre" type="text" id="numDocMadre" class="rightText noPaste" 
                                               maxlength="20" tabindex="16" value="${expRcn.getNumDocIdentidadMadre()}"
                                               onblur="validarNumDocNumerico('claseDocMadre', 'numDocMadre', 'mm');">
                                    </td>
                                </tr>
                                <tr>
                                    <td></td>
                                    <td class="ani-normal">
                                        <label for="pasarDatosPadre"><fmt:message key="exprcn.label.comodeclarante" bundle="${nacimientoLang}"/></label>
                                    </td>
                                    <td>&nbsp;</td>
                                    <td class="tdBackGround">
                                        <input type="button" value="<fmt:message key="exprcn.label.usar" bundle="${nacimientoLang}"/>"  onclick="usarDatos(2)">
                                    </td>
                                </tr>
                            </table>
                        </div>
                        <div id="tabs-3">
                            <h2><fmt:message key="exprcn.subtitulo.declarante" bundle="${nacimientoLang}"/></h2>
                            <hr>
                            <table class="tableDocId">
                                <tr>
                                    <td>*</td>
                                    <td class="ani-normal">
                                        <label for="tipoDeclarante"><fmt:message key="exprcn.label.declarante.tipo" bundle="${nacimientoLang}"/></label>
                                    </td>
                                    <td>&nbsp;&nbsp;&nbsp;</td>
                                    <td class="tdBackGround">
                                        <select name="tipoDeclarante" id="tipoDeclarante" class="ani-normalgrisdiez" tabindex="10" onchange="mostrarOcultarBloque('div-tipoDeclarante', this.value === 'N' ? true : false);
                                                document.getElementById('claseDocDeclarante').value = '';
                                                document.getElementById('numDocDeclarante').value = '';">
                                            <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                            <option value="J"><fmt:message key="cmb.declarante.label.juridico" bundle="${generalLang}"/></option>
                                            <option value="N"><fmt:message key="cmb.declarante.label.natural" bundle="${generalLang}"/></option>
                                        </select>
                                    </td>
                                </tr>
                                <tr><td colspan="4"><hr></td></tr>
                                <tr>
                                    <td colspan="4">
                                        <div id="div-tipoDeclarante" style="display: none">
                                            <table>
                                                <tr>
                                                    <td>*</td>
                                                    <td class="ani-normal td50">
                                                        <label for="claseDocDeclarante"><fmt:message key="label.clasedoc" bundle="${generalLang}"/></label>
                                                    </td>
                                                    <td>&nbsp;&nbsp;</td>
                                                    <td class="tdBackGround td45">
                                                        <div id="div-claseDocDeclarante">
                                                            <select name="claseDocDeclarante" id="claseDocDeclarante" class="ani-normalgrisdiez" tabindex="11" onchange="document.getElementById('numDocDeclarante').value = '';">
                                                                <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                            </select>
                                                        </div>
                                                        <div id="img-claseDocDeclarante" style="display: none">
                                                            <img src="images/ajax-loader.gif" alt="Cargando">
                                                        </div>
                                                    </td>
                                                </tr>
                                                <tr>
                                                    <td>*</td>
                                                    <td class="ani-normal">
                                                        <label for="numDocDeclarante"><fmt:message key="label.numdoc" bundle="${generalLang}"/></label>
                                                    </td>
                                                    <td>&nbsp;&nbsp;</td>
                                                    <td class="tdBackGround">
                                                        <input name="numDocDeclarante" type="text" id="numDocDeclarante" class="rightText noPaste" 
                                                               maxlength="20" tabindex="12" value="${expRcn.getNumDocIdentidadDeclarante()}"
                                                               onchange="validarNumDocNumerico('claseDocDeclarante', 'numDocDeclarante', 'de')">
                                                    </td>
                                                </tr>
                                            </table>
                                        </div>
                                    </td>
                                </tr>
                            </table>
                        </div>
                        <div id="tabs-4">
                            <h2><fmt:message key="exprcn.subtitulo.testigos" bundle="${nacimientoLang}"/></h2>
                            <hr>
                            <table class="tableDocId">
                                <tr>
                                    <td colspan="4">
                                        <h3><fmt:message key="exprcn.subtitulo.testigouno" bundle="${nacimientoLang}"/></h3>
                                        <hr>
                                    </td>
                                </tr>
                                <tr>
                                    <td>*</td>
                                    <td class="ani-normal">
                                        <label for="claseDocTestigo1"><fmt:message key="label.clasedoc" bundle="${generalLang}"/></label>
                                    </td>
                                    <td>&nbsp;</td>
                                    <td class="tdBackGround">
                                        <div id="div-claseDocTestigo1">
                                            <select name="claseDocTestigo1" id="claseDocTestigo1" class="ani-normalgrisdiez" 
                                                    onchange="document.getElementById('numDocTestigo1').value = '';" tabindex="13" >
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
                                        <input name="numDocTestigo1" type="text" id="numDocTestigo1" class="rightText noPaste" 
                                               maxlength="20" tabindex="14" value="${expRcn.getNumDocIdentidadTestigo1()}"
                                               onblur="validarNumDocNumerico('claseDocTestigo1', 'numDocTestigo1', 't1');">
                                    </td>
                                </tr>
                                <tr>
                                    <td colspan="4" class="ani-normal">
                                        <hr><br>
                                        <h3><fmt:message key="exprcn.subtitulo.testigodos" bundle="${nacimientoLang}"/></h3>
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
                                            <select name="claseDocTestigo2" id="claseDocTestigo2" class="ani-normalgrisdiez" 
                                                    onchange="document.getElementById('numDocTestigo2').value = '';" tabindex="15" >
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
                                        <input name="numDocTestigo2" type="text" id="numDocTestigo2" class="rightText noPaste" 
                                               maxlength="20" tabindex="16" value="${expRcn.getNumDocIdentidadTestigo2()}"
                                               onblur="validarNumDocNumerico('claseDocTestigo2', 'numDocTestigo2', 't2');">
                                    </td>
                                </tr>
                            </table>
                        </div>
                    </div>
                </form>
            </div>
        </div>
        <script type="text/javascript">
            window.onbeforeunload = confirmExit;

            function confirmExit() {
            <c:remove var="expRcn" scope="session" />
            <c:remove var="fechaNacimiento" scope="session" />
            }

            function mostrarMensaje() {
                if ('${mensaje}' !== '') {

                    if ('${reconfirmar}' === 'false') {
                        var x = confirm('${mensaje}');

                        document.getElementById("reconfirmar").value = !x;

                        if (x) {
                            document.getElementById("valExpRCN").submit();
                        } else {
                            cancelarProceso();
                        }
                    } else {
                        alert('${mensaje}');
                    }
                }
            }
        </script>

        <c:remove var="mensaje" scope="session"/>
        <c:remove var="reconfirmar" scope="session"/>
    </body>
</html>