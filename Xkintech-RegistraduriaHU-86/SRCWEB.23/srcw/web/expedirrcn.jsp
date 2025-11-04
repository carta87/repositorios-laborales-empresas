<%-- 
    Document    : expedirrcn
    Created on  : 9/05/2013, 11:38:56 AM
    Author      : Leonardo Reyes - IDSYSTEM
    Función     : Formulario para la expedición de un registro civil de nacimiento.

    Modificado: Incluir el campo para permitir la captura de la descripción 
                del documento antecedente.
    Autor:      Leonardo Herrera Rojas
    Fecha:      10-04-2015

    Modificado: incluir el campo de captura de la descripción del tipo de 
                declarante jurídico 
    Autor:      Leonardo Herrera Rojas
    Fecha:      12-04-2015

    Modificado: Incluir el boton continuar y la perstaña ver borrador, campos del formulario
                ajustado para la edicion.
    Autor:      Jaime Aguilar
    Fecha:      10-10-2016

    Modificado: Ampliar la longitud del campo descDocAntecedente.
    Autor:      Leidy Rico
    Fecha:      17-01-2017

    Modificado: Se removio el asterisco junto al campo "Descripcion Documento Antecedente".
    Autor:      Sergio Martinez
    Fecha:      07-07-2017

    Modificado: Se removio el asterisco junto al campo "Primera Nacionalidad".
    Autor:      Jose Polo
    Fecha:      26-02-2018

    Modificado: Se añadieron los campos ocultos: clickLibroVarios, paisSegundaNacionalidadMadreH,
                paisSegundaNacionalidadPadreH y validarPrimerIngreso
    Autor:      Jose Polo
    Fecha:      07-03-2018

    Modificacion:   Se añaden las cabeceras y parametros csrf.
    Autor:          Jose Polo
    Fecha:          23/10/2018
    
    Modificacion:   Se modifica el header como include desde el template
                    "./DesignTemplates/headerTemplate.jsp" para mantener los 
                    cambios globales.
    Autor:          Sergio Portilla
    Fecha:          12/02/2019
    
    Modificacion:   En el llamado a la funcion procesarDocumentoAntecedente se
                    envia el item en lugar del grupo.
    Autor:          Jose Polo
    Fecha:          19/02/2019

--%>

<%@page import="co.gov.rnec.srcw.servlets.business.nacimiento.OperationTypeRcn"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@page contentType="text/html"%>
<%@page pageEncoding="iso-8859-1"%>

<%@page import="co.gov.rnec.srcw.config.PropertyGetter"%>
<%@page import="co.gov.rnec.srcw.model.Rcn"%>
<%@page import="co.gov.rnec.srcw.tools.security.AuditoriaANI"%>

<c:set var="language" value="${not empty sessionScope.language ? sessionScope.language : pageContext.request.locale}" scope="page" />
<fmt:setLocale value="${language}" />

<!-- Archvos interfaz de lengaue -->
<fmt:setBundle basename="co.gov.rnec.srcw.languages.Mensajes" var="generalLang"/>
<fmt:setBundle basename="co.gov.rnec.srcw.languages.MensajesNacimiento" var="nacimientoLang"/>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">

<% if (session.getAttribute("expRcn") != null) { %>
<c:set var="VALIDAR" value="<%=OperationTypeRcn.VALIDAR.getOpertion()%>"/>
<c:set var="CONTINUAR" value="<%=OperationTypeRcn.CONTINUAR.getOpertion()%>"/>
<c:set var="GUARDAR" value="<%=OperationTypeRcn.GUARDAR.getOpertion()%>"/>
<c:set var="IMPRIMIR" value="<%=OperationTypeRcn.IMPRIMIR_BORRADOR.getOpertion()%>"/>
<c:set var="CANCELAR" value="<%=OperationTypeRcn.CANCELAR.getOpertion()%>"/>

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
        <script type="text/javascript" src="js/logistica/localidad.js"></script>
        <script type="text/javascript" src="js/nacimiento/expnacimiento.js"></script>
        <link href="styles/jquery-ui-1.9.2.custom.min.css" rel="stylesheet" type="text/css">
        <link href="styles/styles_ani.css" rel="stylesheet" type="text/css">
        <link href="styles/form_styles.css" rel="stylesheet" type="text/css">
        <link href="styles/menu.css" rel="stylesheet" type="text/css">
    </head>
    <body onLoad="getHora();
        cargarExpRCN('${sessionScope.grupo}','${param.item}', 
            '${expRcn.getParticulaInscrito()}', 
            '${expRcn.getParticulaMadre()}', 
            '${expRcn.getParticulaDeclarante()}', 
            '${expRcn.getParticulaTestigo1()}', 
            '${expRcn.getParticulaTestigo2()}', 
            '${expRcn.getSexo().getCodSexo()}', 
            '${expRcn.getClaseDocIdentidadInscrito().getClaseDoc()}', 
            '${expRcn.getClaseDocIdentidadPadre().getClaseDoc()}', 
            '${expRcn.getClaseDocIdentidadMadre().getClaseDoc()}', 
            '${expRcn.getClaseDocIdentidadDeclarante().getClaseDoc()}', 
            '${expRcn.getClaseDocIdentidadTestigo1().getClaseDoc()}', 
            '${expRcn.getClaseDocIdentidadTestigo2().getClaseDoc()}', 
            '${not empty expRcn.getTipoDocAntecedente() ? expRcn.getTipoDocAntecedente().getCodTipoDocAntecedente() : ""}', 
            ${not empty expRcn.getPrimeraNacionalidadInscrito() ? expRcn.getPrimeraNacionalidadInscrito().getCodPais() : -1},
            ${not empty expRcn.getSegundaNacionalidadInscrito() ? expRcn.getSegundaNacionalidadInscrito().getCodPais() : -1},
            ${not empty expRcn.getPrimeraNacionalidadMadre() ? expRcn.getPrimeraNacionalidadMadre().getCodPais() : -1},
            ${not empty expRcn.getSegundaNacionalidadMadre() ? expRcn.getSegundaNacionalidadMadre().getCodPais() : -1},
            ${not empty expRcn.getPrimeraNacionalidadPadre() ? expRcn.getPrimeraNacionalidadPadre().getCodPais() : -1},
            ${not empty expRcn.getSegundaNacionalidadPadre() ? expRcn.getSegundaNacionalidadPadre().getCodPais() : -1},
            ${not empty expRcn && not empty expRcn.getPaisNacimientoInscrito() ? expRcn.getPaisNacimientoInscrito().getCodPais() : nafsEditable ? oficina.getPais().getCodPais() : -1}, 
            ${not empty expRcn && not empty expRcn.getDeptoNacimientoInscrito() ? expRcn.getDeptoNacimientoInscrito().getCodDepto() : nafsEditable ? oficina.getDepto().getCodDepto() : -1}, 
            ${not empty expRcn && not empty expRcn.getMpioNacimientoInscrito() ? expRcn.getMpioNacimientoInscrito().getCodMpio() : nafsEditable ? mpioOficina.getCodMpio() : -1}, 
            ${not empty expRcn && not empty expRcn.getCorregNacimientoInscrito() ? expRcn.getCorregNacimientoInscrito().getIdCorreg() : -1},
            ${nafsEditable},
            '${not empty expRcn && not empty expRcn.getGrupoSang() && not empty expRcn.getGrupoSang().getGrupoSangPK() ? expRcn.getGrupoSang().getGrupoSangPK().getGrupoSang() : ""}',
            '${not empty expRcn && not empty expRcn.getGrupoSang() && not empty expRcn.getGrupoSang().getGrupoSangPK() ? expRcn.getGrupoSang().getGrupoSangPK().getFactorRh() : "-1"}', 
            '${expRcn.getTipoFiliacion().getCodTipoFiliacion()}',
            '${expRcn.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico()}',
            '${expRcn.getReconocimientoPaterno()}',
            ${not empty eRCNImprimirBorrador}, 
            <%= PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO").equalsIgnoreCase(((Rcn) session.getAttribute("expRcn")).getClaseDocIdentidadTestigo1().getClaseDoc().trim()) %>,
            ${not empty rcnPNME},
            ${not empty rcnPNPE}, 
            ${not empty generatedReport}            
            );
        mostrarMensaje();
        validarOficinaOnLoad('O','${param.item}','${param.modulo}');
        procesarDocumentoAntecedente('${param.item}')  ">
        <div class="container">
            <jsp:include page="DesignTemplates/headerTemplate.jsp" />
            <div id="formulario" class="content">
                <h1><fmt:message key="exprcn.titulo.titulo" bundle="${nacimientoLang}"/></h1>
                <hr>
                <form action="expedirrcn" method="post" name="frmexprcn" id="frmexprcn" 
                      ${not empty eRCNImprimirBorrador ? 'onSubmit="return validarActaComplementaria();"' : 'onSubmit="return validarGrabarExpedirRcn();"'} >
                    <p>
                        <input type="submit" name="continue" id="continue" 
                               value="<fmt:message key="exprcn.boton.continuar" bundle="${nacimientoLang}"/>" 
                               accesskey="0" tabindex="98"
                                ${operacion eq CONTINUAR ? '': 'disabled="disabled"'} >
                        
                        <input type="submit" name="guardar" id="guardar" 
                               value="<fmt:message key="exprcn.boton.grabar" bundle="${nacimientoLang}"/>" 
                               accesskey="G" tabindex="98" 
                               onclick="for (i = 0; i < 50; i++) {
                                            if (document.getElementById('nota' + i) != null) {
                                                document.getElementById('nota' + i).disabled = false;
                                            }
                                        }"
                               ${operacion  eq GUARDAR ? '': 'disabled="disabled"'} > 

                        <input type="submit" name="imprimirBorradorBtn" id="imprimirBorradorBtn" 
                               value="<fmt:message key="boton.imprimir.borrador" bundle="${generalLang}"/>" 
                               accesskey="B" tabindex="98" 
                               ${not empty eRCNImprimirBorrador ? '' : 'disabled="disabled"'}>

                        <input type="button" name="cancelar" id="cancelar" 
                               value="<fmt:message key="exprcn.boton.cancelar" bundle="${nacimientoLang}"/>" 
                               accesskey="C" tabindex="99"
                               ${not empty eRCNImprimirBorrador ? 'onclick="cancelarFormulario(\'index\', \'cancelarTxtImp\');"' : 'onclick="cancelarFormulario(\'index\', \'cancelarTxt\');"'}/>
                               
                        <input type="hidden" name="modulo" id="modulo" value="${param.modulo}">
                        <input type="hidden" name="item" id="item" value="${param.item}">
                        <input type="hidden" name="fechaactual" id="fechaactual" value="${fechaactual}">
                        <input type="hidden" name="tipoDeclarante" id="tipoDeclarante" value="${expRcn.getTipoDeclarante()}">
                        <input type="hidden" name="particulaInscrito" id="particulaInscrito" value="${particulaInscrito}">
                        <input type="hidden" name="pedirParticula" id="pedirParticula" value="${pedirParticula}">
                        <input type="hidden" name="grabarParticulaH" id="grabarParticulaH" value="${grabarParticula}">
                        <input type="hidden" name="denunciantes" id="denunciantes" value='${denunciantes}'>
                        <input type="hidden" name="operacion" id="operacion" value="">
                        <input type="hidden" name="clasesDoc" id="clasesDoc" value='${clasesDoc}'>
                        <input type="hidden" name="particula-sv" id="particula-sv" value="${particula-sv}">
                        <input type="hidden" name="particulas" id="particulas" value='${listaParticulas}'>
                        <input type="hidden" name="grupoSang" id="grupoSang" value='${grupoSanguineo}'>
                        <input type="hidden" name="filiacion" id="filiacion" value='${filiacion}'>
                        <input type="hidden" name="camposMostrar" id="camposMostrar" value='${bloques}'>
                        <input type="hidden" name="validacion" id="validacion" value="">
                        <input type="hidden" name="listaNotas" id="listaNotas" value='${listaNotas}'>
                        <input type="hidden" name="listaNotasDesc" id="listaNotasDesc" value='${listaNotasDesc}'>
                        <input type="hidden" name="numNotas" id="numNotas" value="">
                        <input type="hidden" name="reconfirmar" id="reconfirmar" value="">
                        <input type="hidden" name="cancelarTxt" id="cancelarTxt" value="<fmt:message key="alert.salida" bundle="${generalLang}"/>">
                        <input type="hidden" name="cancelarTxtImp" id="cancelarTxtImp" value="<fmt:message key="confirmacion.cancelar.rcx.impresion.borrador" bundle="${generalLang}"/>">
                        <input type="hidden" name="msgReconfirmar" id="msgReconfirmar" value="<fmt:message key="exprcn.val.error.reconfirmar" bundle="${nacimientoLang}"/>">
                        <input type="hidden" name="msgReconfirmarBorrador" id="msgReconfirmarBorrador" value="<fmt:message key="exprcn.val.error.reconfirmar.borrador" bundle="${nacimientoLang}"/>">
                        <input type="hidden" name="msgReiniciar" id="msgReiniciar" value="<fmt:message key="exprcn.val.error.reiniciar" bundle="${nacimientoLang}"/>">
                        <input type="hidden" name="msgHora" id="msgHora" value="<fmt:message key="exprcn.val.error.horanacimientoinvalida" bundle="${nacimientoLang}"/>">
                        <input type="hidden" name="horaActual" id="horaActual" value="${horaActual}">
                        <input type="hidden" name="msgAPI" id="msgAPI" value="<fmt:message key="exprcn.error.inscrito.apellidopadres" bundle="${nacimientoLang}"/>">
                        <input type="hidden" name="grabarActaComplementaria" id="grabarActaComplementaria" value="0">    
                        <input type="hidden" name="clickLibroVarios" id="clickLibroVarios" value = "${clickLibroVarios}">
                        <input type="hidden" name="validarPrimerIngreso" id="validarPrimerIngreso" value = "${validarPrimerIngreso}">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        
                    </p>
                    <hr>
                    <div>
                        <h2><fmt:message key="exprcn.subtitulo.oficina" bundle="${nacimientoLang}"/></h2>
                        <table class="standarSize noPaddingNoSpacing">
                            <tr>
                                <td class="ani-normal">
                                    <label for="tipoOficina"><fmt:message key="exprcn.label.oficina.clase" bundle="${nacimientoLang}"/></label>
                                </td>
                                <td class="tdBackGround">
                                    <input name="tipoOficina" id="tipoOficina" type="text" class="ani-normalgrisdiez" tabindex="1" size="80" readonly="readonly" value="${sessionScope.oficina.getTipoOficina().getDescripcion()}">
                                </td>
                            </tr>
                            <tr>
                                <td class="ani-normal">
                                    <label for="codOficina"><fmt:message key="exprcn.label.oficina.codigo" bundle="${nacimientoLang}"/></label>
                                </td>
                                <td class="tdBackGround">
                                    <input name="codOficina" id="codOficina" type="text" class="ani-normalgrisdiez" tabindex="2" size="3" readonly="readonly" value="${sessionScope.oficina.getCodOficina()}">
                                    &nbsp;&nbsp;
                                    <input name="descrOficina" id="descrOficina" type="text" class="ani-normalgrisdiez" tabindex="3" size="70" readonly="readonly" value="${sessionScope.oficina.getDescripcion()}">
                                </td>
                            </tr>
                            <tr>
                                <td class="ani-normal">
                                    <label for="paisEntidad"><fmt:message key="exprcn.label.oficina.pais" bundle="${nacimientoLang}"/></label>
                                </td>
                                <td class="tdBackGround">
                                    <input name="paisEntidad" id="paisEntidad" type="text" class="ani-normalgrisdiez" tabindex="4" size="80" readonly="readonly" value="${sessionScope.oficina.getPais().getDescripcion()}">
                                </td>
                            </tr>
                            <tr>
                                <td class="ani-normal">
                                    <label for="departamentoEntidad"><fmt:message key="exprcn.label.oficina.dpto" bundle="${nacimientoLang}"/></label>
                                </td>
                                <td class="tdBackGround">
                                    <input name="departamentoEntidad" id="departamentoEntidad" type="text" class="ani-normalgrisdiez" tabindex="5" size="80" readonly="readonly" value="${sessionScope.oficina.getDepto().getDescripcion()}">
                                </td>
                            </tr>
                            <tr>
                                <td class="ani-normal">
                                    <label for="municipioEntidad"><fmt:message key="exprcn.label.oficina.mpio" bundle="${nacimientoLang}"/></label>
                                </td>
                                <td class="tdBackGround">
                                    <input name="municipioEntidad" id="municipioEntidad" type="text" class="ani-normalgrisdiez" tabindex="6" size="80" readonly="readonly" value="${sessionScope.mpioOficina.getDescripcion()}">
                                </td>
                            </tr>
                        </table>
                    </div>
                    <hr>
                    <div id="tabs">
                        <ul>
                            <li><a href="#tabs-1"><fmt:message key="exprcn.subtitulo.inscrito" bundle="${nacimientoLang}"/></a></li>
                            <li id="tab-title-1"><a href="#tabs-2"><fmt:message key="exprcn.subtitulo.padres" bundle="${nacimientoLang}"/></a></li>
                            <li><a href="#tabs-3"><fmt:message key="exprcn.subtitulo.declarante" bundle="${nacimientoLang}"/></a></li>
                            <li id="tabTitleFour"><a href="#tabs-4"><fmt:message key="exprcn.subtitulo.testigos" bundle="${nacimientoLang}"/></a></li>
                            <li><a href="#tabs-5"><fmt:message key="exprcn.subtitulo.notas" bundle="${nacimientoLang}"/></a></li>
                            <li id="tabTitleSix"><a href="#tabs-6"><fmt:message key="exprcn.subtitulo.pre_borrador" bundle="${nacimientoLang}"/></a></li>
                        </ul>
                        <div id="tabs-1">
                            <h2><fmt:message key="exprcn.subtitulo.inscrito" bundle="${nacimientoLang}"/></h2>
                            <input name="claseDocNacimientoH" type="hidden" id="claseDocNacimientoH" value="${expRcn.getClaseDocIdentidadInscrito().getClaseDoc()}">
                            <input name="numDocNacimientoH" type="hidden" id="numDocNacimientoH" value="${not empty expRcn ? expRcn.getNumeroDocIdentidadInscrito() : ''}">
                            <input name="apellido1NacimientoH" type="hidden" id="apellido1NacimientoH" value="${expRcn.getPrimerApellidoInscrito()}">
                            <input name="particulaNacimientoH" type="hidden" id="particulaNacimientoH" value="${expRcn.getParticulaInscrito()}">
                            <input name="apellido2NacimientoH" type="hidden" id="apellido2NacimientoH" value="${expRcn.getSegundoApellidoInscrito()}">
                            <input name="nombre1NacimientoH" type="hidden" id="nombre1NacimientoH" value="${expRcn.getPrimerNombreInscrito()}">
                            <input name="nombre2NacimientoH" type="hidden" id="nombre2NacimientoH" value="${expRcn.getSegundoNombreInscrito()}">
                            <input name="sexoH" type="hidden" id="sexoH" value="${expRcn.getSexo().getCodSexo()}">
                            <input name="fechaNacimientoH" type="hidden" id="fechaNacimientoH" value="${fechaNacimiento}">
                            <input name="tipoFiliacionH" type="hidden" id="tipoFiliacionH" value="">
                            <input name="grupoSanguineoH" type="hidden" id="grupoSanguineoH" value="${not empty expRcn && not empty expRcn.getGrupoSang() && not empty expRcn.getGrupoSang().getGrupoSangPK() ? expRcn.getGrupoSang().getGrupoSangPK().getGrupoSang() : ""}">
                            <input name="factorRHH" type="hidden" id="factorRHH" value="${not empty expRcn && not empty expRcn.getGrupoSang() && not empty expRcn.getGrupoSang().getGrupoSangPK() ? expRcn.getGrupoSang().getGrupoSangPK().getFactorRh() : ""}">
                            <input name="paisNacimientoH" type="hidden" id="paisNacimientoH" value="${not empty expRcn && not empty expRcn.getPaisNacimientoInscrito() ? expRcn.getPaisNacimientoInscrito().getCodPais() : ''}">
                            <input name="paisPrimeraNacionalidadH" type="hidden" id="paisPrimeraNacionalidadH" value="${not empty expRcn && not empty expRcn.getPrimeraNacionalidadInscrito() ? expRcn.getPrimeraNacionalidadInscrito().getCodPais() : ''}">
                            <input name="departamentoNacimientoH" type="hidden" id="departamentoNacimientoH" value="${not empty expRcn && not empty expRcn.getDeptoNacimientoInscrito() ? expRcn.getDeptoNacimientoInscrito().getCodDepto() : ''}">
                            <input name="municipioNacimientoH" type="hidden" id="municipioNacimientoH" value="${not empty expRcn && not empty expRcn.getMpioNacimientoInscrito() ? expRcn.getMpioNacimientoInscrito().getCodMpio() : ''}">
                            <input name="corregimientoNacimientoH" type="hidden" id="corregimientoNacimientoH" value="${not empty expRcn && not empty expRcn.getCorregNacimientoInscrito() ? expRcn.getCorregNacimientoInscrito().getIdCorreg() : ''}">
                            <div>
                                <div id="div-grabarParticula" style="display: none;">
                                    <input id="grabarParticula" name="grabarParticula" type="checkbox" disabled="disabled" checked="checked" value="1" onclick="grabarParticulaInscrito();">
                                    <label for="grabarParticula"><fmt:message key="exprcn.label.inscrito.particula.grabar" bundle="${nacimientoLang}"/></label>
                                </div>
                                <table class="standarSize noPaddingNoSpacing">
                                    <tr class="ani-normal">
                                        <td>
                                            *&nbsp;&nbsp;<label for="claseDocNacimiento"><fmt:message key="label.clasedoc" bundle="${generalLang}"/></label>
                                        </td>
                                        <td>
                                            <label for="numDocNacimiento"><fmt:message key="label.numdoc" bundle="${generalLang}"/></label>
                                        </td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td>
                                            <div id="div-claseDocNacimiento">
                                                <select name="claseDocNacimiento" id="claseDocNacimiento" class="ani-normalgrisdiez" disabled tabindex="7" >
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                            <div id="img-claseDocNacimiento" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                        </td>
                                        <td>
                                            <input name="numDocNacimiento" type="text" id="numDocNacimiento" 
                                                   class="numbersOnly ani-normalgrisdiez" maxlength="30" readonly="readonly" tabindex="8" 
                                                   value="${not empty expRcn ? expRcn.getNumeroDocIdentidadInscrito() : ""}">
                                        </td>
                                    </tr>
                                    <tr class="ani-normal">
                                        <td>*&nbsp;&nbsp;<label for="apellido1Nacimiento"><fmt:message key="label.apellido1" bundle="${generalLang}"/></label></td>
                                        <td>
                                            <label for="apellido2Nacimiento"><fmt:message key="label.apellido2" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td class="tdBackGround tdMedio">
                                            <input name="apellido1Nacimiento" type="text" id="apellido1Nacimiento" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="9" size="30" readonly="readonly" maxlength="60" 
                                                   value="${expRcn.getPrimerApellidoInscrito()}">
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="apellido2Nacimiento" type="text" id="apellido2Nacimiento" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="11" readonly="readonly" size="30" maxlength="60" 
                                                   value="${expRcn.getSegundoApellidoInscrito()}">
                                            &nbsp;&nbsp;
                                            <div id="div-particulaNacimiento" class="floatleft">
                                                <select name="particulaNacimiento" id="particulaNacimiento" class="ani-normalgrisdiez" tabindex="10" disabled="disabled" onchange="document.getElementById('particulaNacimientoH').value = this.value;">
                                                    <option value=""><fmt:message key="cmb.particula" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                            <div id="img-particulaNacimiento" class="floatleft" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                            <p class="clearfloat"></p>
                                        </td>
                                    </tr>
                                    <tr class="ani-normal">
                                        <td>
                                            *&nbsp;&nbsp;<label for="nombre1Nacimiento"><fmt:message key="label.nombre1" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                        <td>
                                            <label for="nombre2Nacimiento"><fmt:message key="label.nombre2" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td>
                                            <input name="nombre1Nacimiento" type="text" id="nombre1Nacimiento" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="13" size="30" readonly="readonly" maxlength="60" 
                                                   value="${expRcn.getPrimerNombreInscrito()}">
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="nombre2Nacimiento" type="text" id="nombre2Nacimiento" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="14" size="30" readonly="readonly" maxlength="60" 
                                                   value="${expRcn.getSegundoNombreInscrito()}">
                                        </td>
                                    </tr>
                                    <tr class="ani-normal">
                                        <td>*&nbsp;&nbsp;<label for="sexo"><fmt:message key="label.sexo" bundle="${generalLang}"/></label>&nbsp;</td>
                                        <td></td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td>
                                            <div id="div-sexo">
                                                <select name="sexo" id="sexo" class="ani-normalgrisdiez" tabindex="15" disabled="disabled">
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                        </td>
                                        <td></td>
                                    </tr>
                                </table>
                            </div>
                            <hr>
                            <div>
                                <table class="standarSize noPaddingNoSpacing">
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="fechaNacimiento"><fmt:message key="exprcn.label.nacimiento.fecha" bundle="${nacimientoLang}"/></label>
                                        </td>
                                        <td class="tdBackGround tdMedio">
                                            <input name="fechaNacimiento" type="text" id="fechaNacimiento" class="ani-normalgrisdiez datePicker" 
                                                   onKeyUp="this.value=formateafecha(this.value);" 
                                                   onBlur="validafecha(this.value, 'fechaNacimiento');valFechaMenorActualA('', 'fechaNacimiento', 'tabs-1');" 
                                                   tabindex="17" size="12" maxlength="10" value="${fechaNacimiento}">
                                            <!--<input name="fechaNacimiento" type="text" id="fechaNacimiento" class="ani-normalgrisdiez datePicker" 
                                                   ${not empty fechaNacimiento ? 'readonly="readonly" disabled="disabled"' : ''} 
                                                   onKeyUp="this.value=formateafecha(this.value);" 
                                                   onBlur="validafecha(this.value, 'fechaNacimiento');valFechaMenorActualA('', 'fechaNacimiento', 'tabs-1');" 
                                                   tabindex="17" size="12" maxlength="10" value="${fechaNacimiento}">-->
                                            <label>(dd/mm/aaaa)&nbsp;&nbsp;</label>
                                        </td>
                                        <td>&nbsp;</td>
                                        <td>
                                            <label for="horaNacimiento"><fmt:message key="exprcn.label.nacimiento.hora" bundle="${nacimientoLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="horaNacimiento" type="text" id="horaNacimiento" class="ani-normalgrisdiez hora" 
                                                   value="${horaNacimiento}"
                                                   onKeyUp="this.value = formateaHora(this.value);" 
                                                   onblur="validarFormatoHora(this.value, 'horaNacimiento');"
                                                   tabindex="18" size="7" maxlength="5"
                                                   title="Si no cuenta con el dato de la hora, este campo debe quedar vacío por lo tanto no es necesario digitar.">
                                            <label>(hh:mm)&nbsp;&nbsp;</label>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="grupoSanguineo"><fmt:message key="exprcn.label.nacimiento.gruposanguineo" bundle="${nacimientoLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <select name="grupoSanguineo" id="grupoSanguineo" class="ani-normalgrisdiez" 
                                                    onchange="validarGrupoSang('grupoSanguineo', 'factorRH');"
                                                    tabindex="19">
                                                <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                            </select>
                                        </td>
                                        <td>&nbsp;*</td>
                                        <td class="ani-normal">
                                            <label for="factorRH"><fmt:message key="exprcn.label.nacimiento.factorrh" bundle="${nacimientoLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <select name="factorRH" id="factorRH" class="ani-normalgrisdiez" 
                                                    onchange="validarGrupoSang('grupoSanguineo', 'factorRH');" 
                                                    tabindex="20">
                                                <option value="-1"><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                            </select>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="tipoFiliacion"><fmt:message key="exprcn.label.nacimiento.tipofiliacion" bundle="${nacimientoLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <div id="div-tipoFiliacion">
                                                <select name="tipoFiliacion" id="tipoFiliacion" class="ani-normalgrisdiez" tabindex="23" onchange="cambiarFiliacion()" >
                                                    <c:choose>
                                                        <c:when test="${not empty tipoFiliacion}">
                                                            <c:forEach var="filiacion" items="${tipoFiliacion}">
                                                                <option value="${filiacion.getCodTipoFiliacion()}">${filiacion.getDescripcion()}</option>
                                                            </c:forEach>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </select>
                                            </div>
                                            <div id="img-tipoFiliacion" style="display: none">
                                                 <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                        </td>
                                        <td></td>
                                        <td class="ani-normal"></td>
                                        <td class="tdBackGround"></td>
                                    </tr>
                                </table>
                                <hr>
                                <table class="standarSize noPaddingNoSpacing">
                                    <tr>
                                        <td class="td2"></td>
                                        <td class="ani-normal td20">
                                            <label for="paisPrimeraNacionalidad"><fmt:message key="label.nacionalidad.primera" bundle="${generalLang}"/></label>
                                        </td>
                                        <td class="tdBackGround tdMedio">
                                            <div id="divpaisPrimeraNacionalidad">
                                                <select name="paisPrimeraNacionalidad" id="paisPrimeraNacionalidad" 
                                                        class="ani-normalgrisdiez" tabindex="21">
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td></td>
                                        <td>
                                            <label for="paisSegundaNacionalidad"><fmt:message key="label.nacionalidad.segunda" bundle="${generalLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <div id="divpaisSegundaNacionalidad">
                                                <select name="paisSegundaNacionalidad" id="paisSegundaNacionalidad" class="ani-normalgrisdiez" tabindex="22">
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <hr>
                            <div>
                                <h3><fmt:message key="exprcn.subtitulo.lugarnacimiento" bundle="${nacimientoLang}"/></h3>
                                <table class="standarSize noPaddingNoSpacing">
                                    <tr>
                                        <td class="td2">*</td>
                                        <td class="ani-normal td14">
                                            <label for="paisNacimiento"><fmt:message key="exprcn.label.nacimiento.pais" bundle="${nacimientoLang}"/></label>&nbsp;
                                        </td>
                                        <td class="tdBackGround">
                                            <div id="divpaisNacimiento">
                                                <select name="paisNacimiento" id="paisNacimiento" class="ani-normalgrisdiez" tabindex="24">
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="departamentoNacimiento"><fmt:message key="exprcn.label.nacimiento.dpto" bundle="${nacimientoLang}"/></label>&nbsp;
                                        </td>
                                        <td class="tdBackGround">
                                            <div id="divdepartamentoNacimiento">
                                                 <select name="departamentoNacimiento" id="departamentoNacimiento" class="ani-normalgrisdiez" tabindex="25">
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="municipioNacimiento"><fmt:message key="exprcn.label.nacimiento.mpio" bundle="${nacimientoLang}"/></label>&nbsp;
                                        </td>
                                        <td class="tdBackGround">
                                            <div id="divmunicipioNacimiento">
                                                <select name="municipioNacimiento" id="municipioNacimiento" class="ani-normalgrisdiez" tabindex="26">
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>&nbsp;</td>
                                        <td class="ani-normal">
                                            <label for="corregimientoNacimiento"><fmt:message key="exprcn.label.nacimiento.correg" bundle="${nacimientoLang}"/></label>&nbsp;
                                        </td>
                                        <td class="tdBackGround">
                                            <div id="divcorregimientoNacimiento">
                                                <select name="corregimientoNacimiento" id="corregimientoNacimiento" class="ani-normalgrisdiez" tabindex="27">
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <hr>
                            <div>
                                <table class="standarSize noPaddingNoSpacing">
                                    <tr>
                                        <td class="td2">*</td>
                                        <td class="ani-normal td25">
                                            <label for="tipoDocAntecedente"><fmt:message key="exprcn.label.nacimiento.docantecedente" bundle="${nacimientoLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <div id="div-tipoDocAntecedente">
                                                <select name="tipoDocAntecedente" id="tipoDocAntecedente" class="ani-normalgrisdiez" 
                                                        onchange="docAntecendenteOnChange(this.value);" 
                                                        tabindex="28" >
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                    <c:choose>
                                                        <c:when test="${not empty docAntecedentes}">
                                                            <c:forEach var="docAnt" items="${docAntecedentes}">
                                                                <option value="${docAnt.getCodTipoDocAntecedente()}">${docAnt.getDescripcion().trim()}</option>
                                                            </c:forEach>
                                                        </c:when>
                                                    </c:choose>
                                                </select>
                                                <input name="tipoDocAntecedenteH" type="hidden" id="tipoDocAntecedenteH" value="">
                                                <input name="docAntEGF" type="hidden" id="docAntEGF" value="${not empty docAntEGF ? docAntEGF : ''}">
                                            </div>
                                            <div id="img-tipoDocAntecedente" style="display: none">
                                                 <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="td2"></td>
                                        <td class="ani-normal td25">
                                            <label for="descDocAntecedente"><fmt:message key="exprcn.label.nacimiento.descdocantecedente" bundle="${nacimientoLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <textarea name="descDocAntecedente" type="text" id="descDocAntecedente" 
                                                      class="" style="width:99%;resize:none" 
                                                      maxlength="490" value="${not empty expRcn.getTipoDocAntecedente() ? descDocAntecedenteSession : ""}"/><c:out value="${descDocAntecedenteSession}" /></textarea>
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <div id="div-certificadoVivo" style="display: none;">
                                <table class="standarSize noPaddingNoSpacing">
                                    <tr>
                                        <td class="td2">*</td>
                                        <td class="ani-normal td25">
                                            <label for="numCertificadoNacido"><fmt:message key="exprcn.label.nacimiento.numcertificado.nacidovivo" bundle="${nacimientoLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="numCertificadoNacido" type="text" id="numCertificadoNacido" class="ani-normalgrisdiez" tabindex="29" maxlength="20" value="${expRcn.getNumCertificadoNacidoVivo()}">
                                        </td>
                                    </tr>
                                </table>
                            </div>
                        </div>
                        <div id="tabs-2">
                            <h2><fmt:message key="exprcn.subtitulo.padres" bundle="${nacimientoLang}"/></h2>
                            <div id="div-madre">
                                <h3><fmt:message key="exprcn.subtitulo.madre" bundle="${nacimientoLang}"/></h3>
                                <table class="standarSize noPaddingNoSpacing">
                                    <tr class="ani-normal">
                                        <td>
                                            *&nbsp;&nbsp;<label for="claseDocMadre"><fmt:message key="label.clasedoc" bundle="${generalLang}"/></label>
                                        </td>
                                        <td>
                                            <label for="numDocMadre"><fmt:message key="label.numdoc" bundle="${generalLang}"/></label>
                                        </td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td>
                                            <div id="div-claseDocMadre">
                                                <select name="claseDocMadre" id="claseDocMadre" class="ani-normalgrisdiez" disabled tabindex="30" >
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                                <input type="hidden" id="claseDocMadreH" name="claseDocMadreH" value="${expRcn.getClaseDocIdentidadMadre().getClaseDoc()}">
                                            </div>
                                            <div id="img-claseDocMadre" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                        </td>
                                        <td>
                                            <input name="numDocMadre" type="text" id="numDocMadre" class="numbersOnly ani-normalgrisdiez" 
                                                   maxlength="30" readonly="readonly" tabindex="31" 
                                                   value="${not empty expRcn ? expRcn.getNumDocIdentidadMadre() : ""}">
                                        </td>
                                    </tr>
                                    <tr class="ani-normal">
                                        <td>*&nbsp;&nbsp;<label for="apellido1Madre"><fmt:message key="label.apellido1" bundle="${generalLang}"/></label></td>
                                        <td>
                                            <label for="apellido2Madre"><fmt:message key="label.apellido2" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td class="tdBackGround tdMedio">
                                            <input name="apellido1Madre" type="text" id="apellido1Madre" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   
                                                   class="ani-normalgrisdiez" 
                                                   tabindex="32" size="30" maxlength="60" 
                                                   value="${expRcn.getPrimerApellidoMadre()}">
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="apellido2Madre" type="text" id="apellido2Madre" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   class="ani-normalgrisdiez" 
                                                   tabindex="34" size="30" maxlength="60" 
                                                   value="${expRcn.getSegundoApellidoMadre()}">
                                            &nbsp;&nbsp;
                                            <div id="div-particulaMadre" class="floatleft">
                                                <select name="particulaMadre" id="particulaMadre" class="ani-normalgrisdiez" tabindex="33">
                                                    <option value=""><fmt:message key="cmb.particula" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                            <div id="img-particulaMadre" class="floatleft" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                            <p class="clearfloat"></p>
                                        </td>
                                    </tr>
                                    <tr class="ani-normal">
                                        <td>
                                            *&nbsp;&nbsp;<label for="nombre1Madre"><fmt:message key="label.nombre1" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                        <td>
                                            <label for="nombre2Madre"><fmt:message key="label.nombre2" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td>
                                            <input name="nombre1Madre" type="text" id="nombre1Madre" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="35" size="30" maxlength="60" 
                                                   value="${expRcn.getPrimerNombreMadre()}">
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="nombre2Madre" type="text" id="nombre2Madre" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="36" size="30" maxlength="60" 
                                                   value="${expRcn.getSegundoNombreMadre()}">
                                        </td>
                                    </tr>
                                    <tr class="ani-normal">
                                        <td>
                                            *&nbsp;&nbsp;<label for="paisPrimeraNacionalidadMadre"><fmt:message key="label.nacionalidad.primera" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                        <td>
                                            <label for="paisSegundaNacionalidadMadre"><fmt:message key="label.nacionalidad.segunda" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td class="tdBackGround tdMedio">
                                            <div id="divpaisPrimeraNacionalidadMadre">
                                                <select name="paisPrimeraNacionalidadMadre" id="paisPrimeraNacionalidadMadre" class="ani-normalgrisdiez" tabindex="37">
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                            <input name="paisPrimeraNacionalidadMadreH" type="hidden" id="paisPrimeraNacionalidadMadreH">
                                            <input name="paisSegundaNacionalidadMadreH" type="hidden" id="paisSegundaNacionalidadMadreH">
                                        </td>
                                        <td class="tdBackGround">
                                            <div id="divpaisSegundaNacionalidadMadre">
                                                <select name="paisSegundaNacionalidadMadre" id="paisSegundaNacionalidadMadre" class="ani-normalgrisdiez" tabindex="38">
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <hr><br>
                            <div id="div-padre">
                                <h3><fmt:message key="exprcn.subtitulo.padre" bundle="${nacimientoLang}"/></h3>
                                <table class="standarSize noPaddingNoSpacing">
                                    <tr class="ani-normal">
                                        <td>
                                            *&nbsp;&nbsp;<label for="claseDocPadre"><fmt:message key="label.clasedoc" bundle="${generalLang}"/></label>
                                        </td>
                                        <td>
                                            <label for="numDocPadre"><fmt:message key="label.numdoc" bundle="${generalLang}"/></label>
                                        </td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td>
                                            <div id="div-claseDocPadre">
                                                <select name="claseDocPadre" id="claseDocPadre" class="ani-normalgrisdiez" disabled tabindex="39" >
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                                <input type="hidden" id="claseDocPadreH" name="claseDocPadreH" value="${expRcn.getClaseDocIdentidadPadre().getClaseDoc()}">
                                            </div>
                                            <div id="img-claseDocPadreH" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                        </td>
                                        <td>
                                            <input name="numDocPadre" type="text" id="numDocPadre" class="numbersOnly ani-normalgrisdiez" 
                                                   maxlength="30" readonly="readonly" tabindex="40" 
                                                   value="${not empty expRcn ? expRcn.getNumeroDocIdentidadPadre() : ""}">
                                        </td>
                                    </tr>
                                    <tr class="ani-normal">
                                        <td>*&nbsp;&nbsp;<label for="apellido1Padre"><fmt:message key="label.apellido1" bundle="${generalLang}"/></label></td>
                                        <td>
                                            <label for="apellido2Padre"><fmt:message key="label.apellido2" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td class="tdBackGround tdMedio">
                                            <input name="apellido1Padre" type="text" id="apellido1Padre" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   
                                                   tabindex="41" size="30" maxlength="60" 
                                                   value="${expRcn.getPrimerApellidoPadre()}">
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="apellido2Padre" type="text" id="apellido2Padre" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="42" size="30" maxlength="60" 
                                                   value="${expRcn.getSegundoApellidoPadre()}">
                                        </td>
                                    </tr>
                                    <tr class="ani-normal">
                                        <td>
                                            *&nbsp;&nbsp;<label for="nombre1Padre"><fmt:message key="label.nombre1" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                        <td>
                                            <label for="nombre2Padre"><fmt:message key="label.nombre2" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td>
                                            <input name="nombre1Padre" type="text" id="nombre1Padre" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="43" size="30" maxlength="60" 
                                                   value="${expRcn.getPrimerNombrePadre()}">
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="nombre2Padre" type="text" id="nombre2Padre" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="44" size="30" maxlength="60" 
                                                   value="${expRcn.getSegundoNombrePadre()}">
                                        </td>
                                    </tr>
                                    <tr class="ani-normal">
                                        <td>
                                            *&nbsp;&nbsp;<label for="paisPrimeraNacionalidadPadre"><fmt:message key="label.nacionalidad.primera" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                        <td>
                                            <label for="paisSegundaNacionalidadPadre"><fmt:message key="label.nacionalidad.segunda" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td class="tdBackGround tdMedio">
                                            <div id="divpaisPrimeraNacionalidadPadre">
                                                <select name="paisPrimeraNacionalidadPadre" id="paisPrimeraNacionalidadPadre" class="ani-normalgrisdiez" tabindex="45">
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                                <input name="paisPrimeraNacionalidadPadreH" type="hidden" id="paisPrimeraNacionalidadPadreH">
                                                <input name="paisSegundaNacionalidadPadreH" type="hidden" id="paisSegundaNacionalidadPadreH">
                                        </td>
                                        <td class="tdBackGround">
                                            <div id="divpaisSegundaNacionalidadPadre">
                                                <select name="paisSegundaNacionalidadPadre" id="paisSegundaNacionalidadPadre" class="ani-normalgrisdiez" tabindex="46">
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                        </td>
                                    </tr>
                                </table>
                            </div>
                        </div>
                        <div id="tabs-3">
                            <h2><fmt:message key="exprcn.subtitulo.declarante" bundle="${nacimientoLang}"/></h2>
                            <div id="div-juridico">
                                <table class="tableDocId">
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal td45">
                                            <label for="tipoDeclaranteJuridico"><fmt:message key="exprcn.label.declarante.tipojuridio" bundle="${nacimientoLang}"/></label>
                                        </td>
                                        <td class="tdBackGround td50">
                                            <div id="div-tipoDeclaranteJuridico" class="floatleft">
                                                <select name="tipoDeclaranteJuridico" id="tipoDeclaranteJuridico" class="ani-normalgrisdiez" tabindex="47" >
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                            <div id="img-tipoDeclaranteJuridico" class="floatleft" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                            <p class="clearfloat"></p>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td></td>
                                        <td class="ani-normal td45">
                                            <label for="descDeclarante"><fmt:message key="exprcn.label.declarante.descripcion" bundle="${nacimientoLang}"/></label>
                                        </td>
                                        <td class="tdBackGround td50">
                                            <input name="descDeclarante" type="text" id="descDeclarante"  
                                                   class="ani-normalgrisdiez" maxlength="100" tabindex="48"  style="width: 250px" value="${not empty descDeclaranteSession ? descDeclaranteSession : ""}">
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <div id="div-natural">
                                <table class="standarSize noPaddingNoSpacing">
                                    <tr class="ani-normal">
                                        <td>
                                            *&nbsp;&nbsp;<label for="claseDocDeclarante"><fmt:message key="label.clasedoc" bundle="${generalLang}"/></label>
                                        </td>
                                        <td>
                                            <label for="numDocDeclarante"><fmt:message key="label.numdoc" bundle="${generalLang}"/></label>
                                        </td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td>
                                            <div id="div-claseDocDeclarante">
                                                <select name="claseDocDeclarante" id="claseDocDeclarante" class="ani-normalgrisdiez" disabled tabindex="48" >
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                                <input type="hidden" id="claseDocDeclaranteH" name="claseDocDeclaranteH" value="${expRcn.getClaseDocIdentidadDeclarante().getClaseDoc()}">
                                            </div>
                                            <div id="img-claseDocDeclarante" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                        </td>
                                        <td>
                                            <input name="numDocDeclarante" type="text" id="numDocDeclarante" 
                                                   class="rightText noPaste ani-normalgrisdiez" maxlength="30" readonly="readonly" tabindex="49" 
                                                   value="${not empty expRcn ? expRcn.getNumDocIdentidadDeclarante() : ""}"
                                                   onchange="validarNumDocNumerico('claseDocDeclarante', 'numDocDenunciante', 'de')">
                                        </td>
                                    </tr>
                                    <tr class="ani-normal">
                                        <td>*&nbsp;&nbsp;<label for="apellido1Declarante"><fmt:message key="label.apellido1" bundle="${generalLang}"/></label></td>
                                        <td>
                                            <label for="apellido2Declarante"><fmt:message key="label.apellido2" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td class="tdBackGround tdMedio">
                                            <input name="apellido1Declarante" type="text" id="apellido1Declarante" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="50" size="30" maxlength="60" 
                                                   value="${expRcn.getPrimerApellidoDeclarante()}">
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="apellido2Declarante" type="text" id="apellido2Declarante" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="51" size="30" maxlength="60" 
                                                   value="${expRcn.getSegundoApellidoDeclarante()}">
                                            &nbsp;&nbsp;
                                            <div id="div-particulaDeclarante" class="floatleft">
                                                <select name="particulaDeclarante" id="particulaDeclarante" class="ani-normalgrisdiez" tabindex="52">
                                                    <option value=""><fmt:message key="cmb.particula" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                            <div id="img-particulaDeclarante" class="floatleft" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                            <p class="clearfloat"></p>
                                        </td>
                                    </tr>
                                    <tr class="ani-normal">
                                        <td>
                                            *&nbsp;&nbsp;<label for="nombre1Declarante"><fmt:message key="label.nombre1" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                        <td>
                                            <label for="nombre2Declarante"><fmt:message key="label.nombre2" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td>
                                            <input name="nombre1Declarante" type="text" id="nombre1Declarante" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="53" size="30" maxlength="60" 
                                                   value="${expRcn.getPrimerNombreDeclarante()}">
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="nombre2Declarante" type="text" id="nombre2Declarante" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="54" size="30" maxlength="60" 
                                                   value="${expRcn.getSegundoNombreDeclarante()}">
                                        </td>
                                    </tr>
                                </table>
                            </div>
                        </div>
                        <div id="tabs-4">
                            <h2><fmt:message key="exprcn.subtitulo.testigos" bundle="${nacimientoLang}"/></h2>
                            <div id="div-testigo-1">
                                <h3><fmt:message key="exprcn.subtitulo.testigouno" bundle="${nacimientoLang}"/></h3>
                                <table class="standarSize noPaddingNoSpacing">
                                    <tr class="ani-normal">
                                        <td>
                                            *&nbsp;&nbsp;<label for="claseDocTestigo1"><fmt:message key="label.clasedoc" bundle="${generalLang}"/></label>
                                        </td>
                                        <td>
                                            <label for="numDocTestigo1"><fmt:message key="label.numdoc" bundle="${generalLang}"/></label>
                                        </td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td>
                                            <div id="div-claseDocTestigo1">
                                                <select name="claseDocTestigo1" id="claseDocTestigo1" class="ani-normalgrisdiez" disabled tabindex="55" >
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                                <input type="hidden" id="claseDocTestigo1H" name="claseDocTestigo1H" value="${expRcn.getClaseDocIdentidadTestigo1().getClaseDoc()}">
                                            </div>
                                            <div id="img-claseDocTestigo1" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                        </td>
                                        <td>
                                            <input name="numDocTestigo1" type="text" id="numDocTestigo1" 
                                                   class="numbersOnly ani-normalgrisdiez" maxlength="30" readonly="readonly" tabindex="56" 
                                                   value="${not empty expRcn ? expRcn.getNumDocIdentidadTestigo1() : ""}">
                                        </td>
                                    </tr>
                                    <tr class="ani-normal">
                                        <td>*&nbsp;&nbsp;<label for="apellido1Testigo1"><fmt:message key="label.apellido1" bundle="${generalLang}"/></label></td>
                                        <td>
                                            <label for="apellido2Testigo1"><fmt:message key="label.apellido2" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td class="tdBackGround tdMedio">
                                            <input name="apellido1Testigo1" type="text" id="apellido1Testigo1" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="57" size="30" maxlength="60" 
                                                   value="${expRcn.getPrimerApellidoTestigo1()}">
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="apellido2Testigo1" type="text" id="apellido2Testigo1" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="59" size="30" maxlength="60" 
                                                   value="${expRcn.getSegundoApellidoTestigo1()}">
                                            &nbsp;&nbsp;
                                            <div id="div-particulaTestigo1" class="floatleft">
                                                <select name="particulaTestigo1" id="particulaTestigo1" class="ani-normalgrisdiez" tabindex="58">
                                                    <option value=""><fmt:message key="cmb.particula" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                            <div id="img-particulaTestigo1" class="floatleft" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                            <p class="clearfloat"></p>
                                        </td>
                                    </tr>
                                    <tr class="ani-normal">
                                        <td>
                                            *&nbsp;&nbsp;<label for="nombre1Testigo1"><fmt:message key="label.nombre1" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                        <td>
                                            <label for="nombre2Testigo1"><fmt:message key="label.nombre2" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td>
                                            <input name="nombre1Testigo1" type="text" id="nombre1Testigo1" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="60" size="30" maxlength="60" 
                                                   value="${expRcn.getPrimerNombreTestigo1()}">
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="nombre2Testigo1" type="text" id="nombre2Testigo1" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="61" size="30" maxlength="60" 
                                                   value="${expRcn.getSegundoNombreTestigo1()}">
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <hr><br>
                            <div id="div-testigo-2">
                                <h3><fmt:message key="exprcn.subtitulo.testigodos" bundle="${nacimientoLang}"/></h3>
                                <table class="standarSize noPaddingNoSpacing">
                                    <tr class="ani-normal">
                                        <td>
                                            *&nbsp;&nbsp;<label for="claseDocTestigo2"><fmt:message key="label.clasedoc" bundle="${generalLang}"/></label>
                                        </td>
                                        <td>
                                            <label for="numDocTestigo2"><fmt:message key="label.numdoc" bundle="${generalLang}"/></label>
                                        </td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td>
                                            <div id="div-claseDocTestigo2">
                                                <select name="claseDocTestigo2" id="claseDocTestigo2" class="ani-normalgrisdiez" disabled tabindex="62" >
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                                <input type="hidden" id="claseDocTestigo2H" name="claseDocTestigo2H" value="${expRcn.getClaseDocIdentidadTestigo2().getClaseDoc()}">
                                            </div>
                                            <div id="img-claseDocTestigo2" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                        </td>
                                        <td>
                                            <input name="numDocTestigo2" type="text" id="numDocTestigo2" 
                                                   class="numbersOnly ani-normalgrisdiez" maxlength="30" readonly="readonly" tabindex="63" 
                                                   value="${not empty expRcn ? expRcn.getNumDocIdentidadTestigo2() : ""}">
                                        </td>
                                    </tr>
                                    <tr class="ani-normal">
                                        <td>*&nbsp;&nbsp;<label for="apellido1Testigo2"><fmt:message key="label.apellido1" bundle="${generalLang}"/></label></td>
                                        <td>
                                            <label for="apellido2Testigo2"><fmt:message key="label.apellido2" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td class="tdBackGround tdMedio">
                                            <input name="apellido1Testigo2" type="text" id="apellido1Testigo2" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="64" size="30" maxlength="60" 
                                                   value="${expRcn.getPrimerApellidoTestigo2()}">
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="apellido2Testigo2" type="text" id="apellido2Testigo2" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="65" size="30" maxlength="60" 
                                                   value="${expRcn.getSegundoApellidoTestigo2()}">
                                            &nbsp;&nbsp;
                                            <div id="div-particulaTestigo2" class="floatleft">
                                                <select name="particulaTestigo2" id="particulaTestigo2" class="ani-normalgrisdiez" tabindex="61">
                                                    <option value=""><fmt:message key="cmb.particula" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                            <div id="img-particulaTestigo2" class="floatleft" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                            <p class="clearfloat"></p>
                                        </td>
                                    </tr>
                                    <tr class="ani-normal">
                                        <td>
                                            *&nbsp;&nbsp;<label for="nombre1Testigo2"><fmt:message key="label.nombre1" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                        <td>
                                            <label for="nombre2Testigo2"><fmt:message key="label.nombre2" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td>
                                            <input name="nombre1Testigo2" type="text" id="nombre1Testigo2" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="66" size="30" maxlength="60" 
                                                   value="${expRcn.getPrimerNombreTestigo2()}">
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="nombre2Testigo2" type="text" id="nombre2Testigo2" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="67" size="30" maxlength="60" 
                                                   value="${expRcn.getSegundoNombreTestigo2()}">
                                        </td>
                                    </tr>
                                </table>
                            </div>
                        </div>
                        <div id="tabs-5">
                            <h2><fmt:message key="exprcn.subtitulo.notas" bundle="${nacimientoLang}"/></h2>
                            <table id="table-notas" class="">
                                <thead>
                                    <tr>
                                        <th class="thHeader"><fmt:message key="exprcn.label.notas.seleccione" bundle="${nacimientoLang}"/></th>
                                        <th class="thHeader"><fmt:message key="exprcn.label.notas.nota" bundle="${nacimientoLang}"/></th>
                                        <th class="thHeader"><fmt:message key="exprcn.label.notas.descripcion" bundle="${nacimientoLang}"/></th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr>
                                        <td colspan="3"></td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>
                        <div id="tabs-6">
                            <input type="button" name="cont_grab" id="cont_grab" style="display: block"
				   value="<fmt:message key="exprcn.boton.continuar.grabar" bundle="${nacimientoLang}"/>" 
                                   accesskey="CN" tabindex="98" onclick="validarContinuarGrabacion('${sizeNota}');"
				   ${operacion ne IMPRIMIR ? '': 'disabled="disabled"'} >
                             &nbsp;&nbsp;      
                            
                             
                                 <embed src="${nameFileExport}" width="70%" height="500px" style="display: block"
                                        type="application/pdf"/>

                        </div>
                    </div>
                    <hr>
                    <div>
                        <table class="standarSize noPaddingNoSpacing">
                            <tr>
                                <td>*</td>
                                <td class="ani-normal">
                                    <label for="reconocimientoPaterno"><fmt:message key="exprcn.label.reconocimiento" bundle="${nacimientoLang}"/></label>
                                </td>
                                <td class="tdBackGround">
                                    <input type="hidden" id="reconocimientoPaternoH" name="reconocimientoPaternoH" >
                                    <select name="reconocimientoPaterno" id="reconocimientoPaterno" 
                                            class="ani-normalgrisdiez" 
                                            tabindex="68" onchange="reconocPaterno();" >
                                        <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                        <option value="0"><fmt:message key="label.no" bundle="${generalLang}"/></option>
                                        <option value="1"><fmt:message key="label.si" bundle="${generalLang}"/></option>
                                    </select>
                                </td>
                            </tr>
                            <tr>
                                <td><div id="div-recpaterno-ob" style="${not empty expRcn.getFuncionarioReconocimiento() ? "" : "display: none" }" ></div></td>
                                <td class="ani-normal">
                                    <div id="div-recpaterno-l" >
                                        <label for="nombreFuncionarioReconocimiento"><fmt:message key="exprcn.label.reconocimiento.funcionario" bundle="${nacimientoLang}"/></label>
                                    </div>
                                </td>
                                <td class="tdBackGround">
                                    <div id="div-recpaterno-i" >
                                        <input name="nombreFuncionarioReconocimiento" id="nombreFuncionarioReconocimiento" type="text" 
                                               class="ani-normalgrisdiez"  disabled="${not empty expRcn.getFuncionarioReconocimiento() ? "" : "disabled" }" tabindex="69" size="50" maxlength="60" 
                                               onkeypress="return !isNumberKey(event);"
                                               value="${expRcn.getFuncionarioReconocimiento()}">
                                    </div>
                                </td>
                            </tr>
                            <tr>
                                <td>*</td>
                                <td class="ani-normal">
                                    <label for="nombreFuncionarioAutoriza"><fmt:message key="exprcn.label.autoriza.funcionario" bundle="${nacimientoLang}"/></label>
                                </td>
                                <td class="tdBackGround">
                                    <input name="nombreFuncionarioAutoriza" id="nombreFuncionarioAutoriza" type="text" 
                                           class="ani-normalgrisdiez" 
                                           onkeypress="return !isNumberKey(event);"
                                           tabindex="70" size="50" maxlength="60" 
                                           value="${expRcn.getNombreFuncionarioAutoriza()}">
                                </td>
                            </tr>
                            <tr>
                                <td></td>
                                <td>
                                    <label for="fechaInscripcion"><fmt:message key="exprcn.label.fechainscripcion" bundle="${nacimientoLang}"/></label>
                                </td>
                                <td class="tdBackGround">
                                    <div id="dfchins">
                                        <input name="fechaInscripcion" id="fechaInscripcion" type="text" 
                                               class="rightText ani-normalgrisdiez" tabindex="71" 
                                               size="12" maxlength="10" readonly="readonly" value="${fechaactual}" > (dd/mm/aaaa)
                                    </div>
                                </td>
                            </tr>
                            <tr id="tdOfiAuoriza" style="display: none">
                                <td></td>
                                <td>
                                    <label for="oficinaAutoriza"><fmt:message key="exprcn.label.oficina.autoriza" bundle="${nacimientoLang}"/></label>
                                </td>
                                <td class="tdBackGround">
                                    <div id="dfchins">
                                        <input name="oficinaAutoriza" id="oficinaAutoriza" type="text" 
                                               class="rightText ani-normalgrisdiez" tabindex="71" 
                                               size="3" maxlength="10" readonly="readonly" value="${codOficinaAutoriza}" >
                                         <input name="desOficinaAutoriza" id="oficinaAutoriza" type="text" 
                                               class="rightText ani-normalgrisdiez" tabindex="71" 
                                               size="70" maxlength="10" readonly="readonly" value="${desOficinaAutriza}" >
                                    </div>
                                </td>
                            </tr>
                        </table>
                    </div>
                    <hr>
                </form>
            </div>
        </div>
        <script type="text/javascript">
            function mostrarMensaje() {
                if ('${mensaje}' != '') {
                    alert('${mensaje}');
                }
            }
            
            $(function() {
            $("#horaNacimiento").tooltip();
            });
        
        </script>
        
        <c:remove var="mensaje" scope="session"/>
        <c:remove var="expRcn" scope="session" />
        <c:remove var="fechaNacimiento" scope="session" />
        <c:remove var="horaNacimiento" scope="session" />
        <c:remove var="eRCNImprimirBorrador" scope="session" />
        <c:remove var="eRCN_IP_val" scope="session" />
    </body>
</html>
<%
} else {
    response.sendRedirect("index.jsp");
}
%>