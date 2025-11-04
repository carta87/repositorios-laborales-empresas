<%-- 
    Document   : reemplazoRcn
    Created on : 24/06/2013, 01:08:43 PM
    Author     : IDSYSTEM
    Función    : Formulario de reemplazo de serial de un rcn.

    Modificado: incluir el campo de captura de la descripción del tipo de 
                declarante jurídico 
    Autor:      Leonardo Herrera Rojas
    Fecha:      12-04-2015

    Modificado: ampliar la capacidad de los campos de descripción de las notas 
    Autor:      Leonardo Herrera Rojas
    Fecha:      13-04-2015
    
    Modificado: Se habilitan para edición los campos del inscrito, padres, 
                denunciante y testigos.
    Autor:      Leonardo Reyes
    Fecha:      28-05-2015

    Modificado: Cuando se selecciona libro de varios se llena el campo descripcion
                con la palabra FOLIO y no se permite su edicion.
    Autor:      Jose Polo
                26-02-2018

    Modificacion:   Se añaden las cabeceras y parametros csrf.
    Autor:          Jose Polo
    Fecha:          23/10/2018

    Modificacion:   Se modifica el header como include desde el template
                    "./DesignTemplates/headerTemplate.jsp" para mantener los 
                    cambios globales.
    Autor:          Sergio Portilla
    Fecha:          12/02/2019

    Modificacion:   incluir los campos que almacenen la edad de los padres y permitir 
                    comparar contra la edad del inscrito.
    Autor:          Leonardo Herrera Rojas 
                    22-09-2019


    Modificacion:   validar las condiciones especiales para el remplazo por 
                    cambio de sexo y corrección de fecha de nacimiento del 
                    inscrito
    Autor:          Leonardo Herrera Rojas
    Fecha:          30/10/2019

    Modificacion:   Incluir la pestaña y botones nuevos para la presentación 
                    del borrador del registro civil
    Autor:          Leonardo Herrera Rojas
    Fecha:          19/10/2019

    Modificacion:   Se modifican los estados (obligatorio, editable, etc) de los
                    campos para padres, inscrito,y declarantes.
    Autor:          Maria Camila Herrera Ramos
    Fecha:          septiembre 2022

    Modificacion:   Se implementa una nota para mostrar un mensaje de alerta en 
                    la pestaña de declarante.
    Autor:          Cristhian David Pinillos Torres
    Fecha:          Octubre 2022
--%>

<%@page import="co.gov.rnec.srcw.servlets.business.nacimiento.OperationTypeRcn"%>
<%@page import="co.gov.rnec.srcw.config.PropertyGetter"%>
<%@page import="co.gov.rnec.srcw.model.Rcn"%>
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
<%if (session.getAttribute("serialAreemplazarRCN") != null) {%>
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
        <script type="text/javascript" src="js/logistica/localidad.js"></script>
        <script type="text/javascript" src="js/logistica/generalLogistica.js"></script>
        <script type="text/javascript" src="js/nacimiento/reemplazorcn.js"></script>
        <link href="styles/jquery-ui-1.9.2.custom.min.css" rel="stylesheet" type="text/css">
        <link href="styles/styles_ani.css" rel="stylesheet" type="text/css">
        <link href="styles/form_styles.css" rel="stylesheet" type="text/css">
        <link href="styles/menu.css" rel="stylesheet" type="text/css">
        <script type="text/javascript">
            $(function() {
                $( "#subtabs" ).tabs();
            });
        </script>
    </head>
    <body onLoad="
        getHora();
        cargarReemplazoRCN('${param.item}', 
            '${objetoRcnAReemplazar.getParticulaInscrito()}', 
            '${objetoRcnAReemplazar.getParticulaMadre()}', 
            '${objetoRcnAReemplazar.getParticulaDeclarante()}', 
            '${objetoRcnAReemplazar.getParticulaTestigo1()}', 
            '${objetoRcnAReemplazar.getParticulaTestigo2()}', 
            '${not empty objetoRcnAReemplazar.getClaseDocIdentidadPadre() && not empty objetoRcnAReemplazar.getClaseDocIdentidadPadre().getClaseDoc() ? objetoRcnAReemplazar.getClaseDocIdentidadPadre().getClaseDoc() : ""}', 
            '${not empty objetoRcnAReemplazar.getClaseDocIdentidadMadre() && not empty objetoRcnAReemplazar.getClaseDocIdentidadMadre().getClaseDoc() ? objetoRcnAReemplazar.getClaseDocIdentidadMadre().getClaseDoc() : ""}', 
            '${not empty objetoRcnAReemplazar.getClaseDocIdentidadDeclarante() && not empty objetoRcnAReemplazar.getClaseDocIdentidadDeclarante().getClaseDoc() ? objetoRcnAReemplazar.getClaseDocIdentidadDeclarante().getClaseDoc() : ""}', 
            '${not empty objetoRcnAReemplazar.getClaseDocIdentidadTestigo1() && not empty objetoRcnAReemplazar.getClaseDocIdentidadTestigo1().getClaseDoc() ? objetoRcnAReemplazar.getClaseDocIdentidadTestigo1().getClaseDoc() : ""}', 
            '${not empty objetoRcnAReemplazar.getClaseDocIdentidadTestigo2() && not empty objetoRcnAReemplazar.getClaseDocIdentidadTestigo2().getClaseDoc() ? objetoRcnAReemplazar.getClaseDocIdentidadTestigo2().getClaseDoc() : ""}', 
            ${not empty objetoRcnAReemplazar.getPrimeraNacionalidadInscrito() ? objetoRcnAReemplazar.getPrimeraNacionalidadInscrito().getCodPais() : -1},
            ${not empty objetoRcnAReemplazar.getSegundaNacionalidadInscrito() ? objetoRcnAReemplazar.getSegundaNacionalidadInscrito().getCodPais() : -1},
            ${not empty objetoRcnAReemplazar.getPrimeraNacionalidadMadre() ? objetoRcnAReemplazar.getPrimeraNacionalidadMadre().getCodPais() : -1},
            ${not empty objetoRcnAReemplazar.getSegundaNacionalidadMadre() ? objetoRcnAReemplazar.getSegundaNacionalidadMadre().getCodPais() : -1},
            ${not empty objetoRcnAReemplazar.getPrimeraNacionalidadPadre() ? objetoRcnAReemplazar.getPrimeraNacionalidadPadre().getCodPais() : -1},
            ${not empty objetoRcnAReemplazar.getSegundaNacionalidadPadre() ? objetoRcnAReemplazar.getSegundaNacionalidadPadre().getCodPais() : -1},
            ${not empty objetoRcnAReemplazar && not empty objetoRcnAReemplazar.getPaisNacimientoInscrito() ? objetoRcnAReemplazar.getPaisNacimientoInscrito().getCodPais() : nafsEditable ? oficina.getPais().getCodPais() : -1}, 
            ${not empty objetoRcnAReemplazar && not empty objetoRcnAReemplazar.getDeptoNacimientoInscrito() ? objetoRcnAReemplazar.getDeptoNacimientoInscrito().getCodDepto() : nafsEditable ? oficina.getDepto().getCodDepto() : -1}, 
            ${not empty objetoRcnAReemplazar && not empty objetoRcnAReemplazar.getMpioNacimientoInscrito() ? objetoRcnAReemplazar.getMpioNacimientoInscrito().getCodMpio() : nafsEditable ? mpioOficina.getCodMpio() : -1}, 
            ${not empty objetoRcnAReemplazar && not empty objetoRcnAReemplazar.getCorregNacimientoInscrito() ? objetoRcnAReemplazar.getCorregNacimientoInscrito().getIdCorreg() : -1},
            '${objetoRcnAReemplazar.getTipoFiliacion().getCodTipoFiliacion()}',
            '${not empty objetoRcnAReemplazar.getGrupoSang() && not empty objetoRcnAReemplazar.getGrupoSang().getGrupoSangPK() ? objetoRcnAReemplazar.getGrupoSang().getGrupoSangPK().getGrupoSang() : ""}',
            '${not empty objetoRcnAReemplazar.getGrupoSang() && not empty objetoRcnAReemplazar.getGrupoSang().getGrupoSangPK() ? objetoRcnAReemplazar.getGrupoSang().getGrupoSangPK().getFactorRh() : "-1"}',
            ${!(not empty hLugNacRRCN && hLugNacRRCN)},
            ${!(not empty hNacionalidadInsRRCN && hNacionalidadInsRRCN)},
            ${!(not empty hNacionalidadMadreRRCN && hNacionalidadMadreRRCN)},
            ${!(not empty hNacionalidadPadreRRCN && hNacionalidadPadreRRCN)},
            '${not empty limpiarTestigosRRCN && limpiarTestigosRRCN ? claseSinInformacionRRCN : ""}',
            ${not empty rRCNImprimirBorrador},
            '${not empty objetoRcnAReemplazar && not empty objetoRcnAReemplazar.getTipoDeclarante() ? objetoRcnAReemplazar.getTipoDeclarante() : ""}',
            ${not empty generatedReport}            );
        habilitarchangeselectnacionalidadpadres('${hNacionalidadPadreRRCN}','${hNacionalidadMadreRRCN}');
        habilitarNacionalidadPadreMadreEnCargar();
        validarCambiarApellidosInscrito('${cambiarApellidos}');
        mostrarMensaje();
        validarVigenciaDocInscrito('<%= session.getAttribute("fechaNacimientoRRCN") %>','${not empty objetoRcnAReemplazar ? objetoRcnAReemplazar.getNumeroDocIdentidadInscrito() : ''}','${not empty objetoRcnAReemplazar ? objetoRcnAReemplazar.getClaseDocIdentidadInscrito().getClaseDoc() : ''}','${param.item}');
        fecNacPadres('M', document.getElementById('claseDocMadre').value, document.getElementById('numDocMadre').value, 'numDocMadre', ${param.item});
        fecNacPadres('P', document.getElementById('claseDocPadre').value, document.getElementById('numDocPadre').value, 'numDocPadre', ${param.item});
        validarDocIdentidadDeclarante('${not empty objetoRcnAReemplazar.getNumeroDocIdentidadInscrito() ? objetoRcnAReemplazar.getNumeroDocIdentidadInscrito() : ''}',
                                      '${not empty objetoRcnAReemplazar.getNumDocIdentidadDeclarante() ? objetoRcnAReemplazar.getNumDocIdentidadDeclarante() : ''}')">

        <div class="container">
            <jsp:include page="DesignTemplates/headerTemplate.jsp" />
            <div id="formulario" class="content">
                <h1><fmt:message key="rrcn.titulo.titulo" bundle="${nacimientoLang}"/></h1>
                <form action="reemplazorcn" method="post" id="frmReemplazoRCN" name="frmReemplazoRCN"
                      ${not empty rRCNImprimirBorrador ? '' : 'onSubmit="return grabarReemplazoRCN();"'} >           
                    <div class="mensaje-hu51" >
                        <div class="mensaje-advertencia-hu51">
                            <span class="mensajes-advertencia-icono-hu51"></span>
                            <span class="mensaje-advertencia-contenido-hu51"></span>
                        </div>
                    </div>  
                    <hr>
                    <p>
                         <input type="submit" name="continue" id="continue" 
                               value="<fmt:message key="exprcn.boton.continuar" bundle="${nacimientoLang}"/>" 
                               accesskey="O" tabindex="98"
                                ${operacionRRCNV eq CONTINUAR ? '': 'disabled="disabled"'} >

                        <input name="grabar" id="grabar" 
                               value="<fmt:message key="boton.grabar" bundle="${generalLang}"/>" 
                               accesskey="G" tabindex="98" 
                               ${not empty rRCNImprimirBorrador ? 'type="button"' : 'type="submit"'}
                               ${operacionRRCNV  eq GUARDAR ? '': 'disabled="disabled"'} >
                             
                        <input type="submit" name="imprimirBorradorBtn" id="imprimirBorradorBtn" 
                               value="<fmt:message key="boton.imprimir.borrador" bundle="${generalLang}"/>" 
                               accesskey="B" tabindex="98" 
                               ${not empty rRCNImprimirBorrador ? '' : 'disabled="disabled"'}>
                        
                        <input type="button" name="cancelar" id="cancelar" 
                               value="<fmt:message key="boton.cancelar" bundle="${generalLang}"/>" 
                               accesskey="C" tabindex="99" 
                               ${not empty rRCNImprimirBorrador ? 'onclick="cancelarFormulario(\'index\', \'cancelarTxtImp\');"' : 'onclick="cancelarFormulario(\'index\', \'cancelarTxt\');"'}
                               >
                        
                        <input type="hidden" name="anteced" id="anteced" value="<%= session.getAttribute("Antecedente") %>">
                        <input type="hidden" name="motivos" id="motivos" value="<%= session.getAttribute("motivosRRCN") %>">
                        <input type="hidden" name="modulo" id="modulo" value="${param.modulo}">
                        <input type="hidden" name="item" id="item" value="${param.item}">
                        <input type="hidden" name="clasesDoc" id="clasesDoc" value='${clasesDocRRCN}'>
                        <input type="hidden" name="validacion" id="validacion" value="">
                        <input type="hidden" name="particulas" id="particulas" value='${particulasRRCN}'>
                        <input type="hidden" name="filiacion" id="filiacion" value='${filiacionRRCN}'>
                        <input type="hidden" name="grupoSang" id="grupoSang" value='${gsRRCN}'>
                        <input type="hidden" name="reconfirmar" id="reconfirmar" value="${reconfirmarRRCN}">
                        <input type="hidden" name="cancelarTxt" id="cancelarTxt" value="<fmt:message key="alert.salida" bundle="${generalLang}"/>">
                        <input type="hidden" name="cancelarTxtImp" id="cancelarTxtImp" value="<fmt:message key="confirmacion.cancelar.rcx.impresion.borrador" bundle="${generalLang}"/>">
                        <input type="hidden" name="msgReconfirmar" id="msgReconfirmar" value="<fmt:message key="rrcn.val.reconfirmar" bundle="${nacimientoLang}"/>">
                        <input type="hidden" name="msgReiniciar" id="msgReiniciar" value="<fmt:message key="exprcn.val.error.reiniciar" bundle="${nacimientoLang}"/>">
                        <input type="hidden" name="msgHora" id="msgHora" value="<fmt:message key="exprcn.val.error.horanacimientoinvalida" bundle="${nacimientoLang}"/>">
                        <input type="hidden" name="operacionRRCN" id="operacionRRCN" value="${not empty rRCNImprimirBorrador ? operacionRRCNV: 'CN'}">
                        <input type="hidden" name="horaActual" id="horaActual" value="${horaActualRRCN}">
                        <input type="hidden" name="pedirParticula" id="pedirParticula" value="${pedirParticula}">
                        <input type="hidden" name="grabarParticulaH" id="grabarParticulaH" value="${grabarParticula}">
                        <input type="hidden" name="particula-sv" id="particula-sv" value="${particula-sv}">
                        <input type="hidden" name="claseSinInformacion" id="claseSinInformacion" value="${claseSinInformacionRRCN}">
                        <input type="hidden" name="claseSinTestigo" id="claseSinTestigo" value="${claseSinTestigoRRCN}">
                        <input type="hidden" name="msgClsSI" id="msgClsSI" value="<fmt:message key="clasedoc.sin.informacion.testigo" bundle="${generalLang}"/>">
                        <input type="hidden" name="msgClsST" id="msgClsST" value="<fmt:message key="clasedoc.sin.testigo" bundle="${generalLang}"/>">
                        <input type="hidden" name="msgAPI" id="msgAPI" value="<fmt:message key="exprcn.error.inscrito.apellidopadres" bundle="${nacimientoLang}"/>">
                        <input type="hidden" name="msgISM" id="msgISM" value="<fmt:message key="exprcn.val.error.madre.sexoinvalido" bundle="${nacimientoLang}"/>">
                        <input type="hidden" name="msgISP" id="msgISP" value="<fmt:message key="exprcn.val.error.padre.sexoinvalido" bundle="${nacimientoLang}"/>">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        <input type="hidden" name="msgReconfirmarBorrador" id="msgReconfirmarBorrador" value="<fmt:message key="exprcn.val.error.reconfirmar.borrador" bundle="${nacimientoLang}"/>">
                    </p>
                    <hr>
                    <div id="div-serial">
                        <table class="noPaddingNoSpacing">
                            <tr>
                                <td class="td2">*</td>
                                <td class="ani-normal td25">
                                    <label for="serial"><fmt:message key="rrcn.label.serial" bundle="${nacimientoLang}"/></label>
                                </td>
                                <td>&nbsp;&nbsp;</td>
                                <td class="tdBackGround td70">
                                    <input name="serial" type="text" id="serial" class="soloNumeros ani-normalgrisdiez" 
                                           maxlength="10" tabindex="1" value="${serialAreemplazarRCN}" readonly="readonly">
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
                                    <input type="text" id="fechaInscripcion" name="fechaInscripcion"
                                           tabindex="8" size="12" maxlength="10" value="${fechaInscripcionRCN}" 
                                           onKeyUp="this.value=formateafecha(this.value);" 
                                           ${not empty hFchInsripcionRRCN && hFchInsripcionRRCN ? '' : 'disabled="disabled" readonly="readonly"' }
                                           class="ani-normalgrisdiez datePicker" 
                                           onblur="validafecha(this.value, 'fechaInscripcion'); valFechaMenorActualA('', 'fechaInscripcion', 'tabs-1');"
                                           onchange="document.getElementById('fechaInscripcionH').value = this.value;">
                                    <input type="hidden" id="fechaInscripcionH" name="fechaInscripcionH">
                                    <c:if test="${faltaFechaRRCN}" var="a" scope="session">
                                        <div class="floatright textoError"><fmt:message key="rrcn.alert.fchinscripcion" bundle="${nacimientoLang}"/></div>
                                        <div class="clearfloat"></div>
                                    </c:if>
                                </td>
                            </tr>
                        </table>
                    </div>
                    <hr>
                    <div id="div-oficina">
                        <table class="td100 noPaddingNoSpacing">
                            <tr>
                                <td>
                                    <h2><fmt:message key="exprcn.subtitulo.oficina" bundle="${nacimientoLang}"/></h2>
                                    <table class="standarSize noPaddingNoSpacing">
                                        <tr>
                                            <td class="ani-normal">
                                                <label for="tipoOficina"><fmt:message key="exprcn.label.oficina.clase" bundle="${nacimientoLang}"/></label>
                                            </td>
                                            <td class="tdBackGround">
                                                <input name="tipoOficina" id="tipoOficina" type="text" class="ani-normalgrisdiez" 
                                                       tabindex="1" size="80" readonly="readonly" 
                                                       value="${sessionScope.oficina.getTipoOficina().getDescripcion().trim()}">
                                            </td>
                                        </tr>
                                        <tr>
                                            <td class="ani-normal">
                                                <label for="codOficina"><fmt:message key="exprcn.label.oficina.codigo" bundle="${nacimientoLang}"/></label>
                                            </td>
                                            <td class="tdBackGround">
                                                <input name="codOficina" id="codOficina" type="text" class="ani-normalgrisdiez" 
                                                       tabindex="2" size="3" readonly="readonly" value="${sessionScope.oficina.getCodOficina()}">
                                                &nbsp;&nbsp;
                                                <input name="descrOficina" id="descrOficina" type="text" class="ani-normalgrisdiez" 
                                                       tabindex="3" size="70" readonly="readonly" value="${sessionScope.oficina.getDescripcion().trim()}">
                                            </td>
                                        </tr>
                                        <tr>
                                            <td class="ani-normal">
                                                <label for="paisEntidad"><fmt:message key="exprcn.label.oficina.pais" bundle="${nacimientoLang}"/></label>
                                            </td>
                                            <td class="tdBackGround">
                                                <input name="paisEntidad" id="paisEntidad" type="text" class="ani-normalgrisdiez" 
                                                       tabindex="4" size="80" readonly="readonly" 
                                                       value="${sessionScope.oficina.getPais().getDescripcion().trim()}">
                                            </td>
                                        </tr>
                                        <tr>
                                            <td class="ani-normal">
                                                <label for="departamentoEntidad"><fmt:message key="exprcn.label.oficina.dpto" bundle="${nacimientoLang}"/></label>
                                            </td>
                                            <td class="tdBackGround">
                                                <input name="departamentoEntidad" id="departamentoEntidad" type="text" class="ani-normalgrisdiez" 
                                                       tabindex="5" size="80" readonly="readonly" value="${sessionScope.oficina.getDepto().getDescripcion().trim()}">
                                            </td>
                                        </tr>
                                        <tr>
                                            <td class="ani-normal">
                                                <label for="municipioEntidad"><fmt:message key="exprcn.label.oficina.mpio" bundle="${nacimientoLang}"/></label>
                                            </td>
                                            <td class="tdBackGround">
                                                <input name="municipioEntidad" id="municipioEntidad" type="text" class="ani-normalgrisdiez" 
                                                       tabindex="6" size="80" readonly="readonly" value="${sessionScope.mpioOficina.getDescripcion().trim()}">
                                            </td>
                                        </tr>
                                    </table>
                                </td>
                                <td>
                                    <c:if test="${(empty NAFSExiteRCN or not NAFSExiteRCN) and (empty rRCNImprimirBorrador or not rRCNImprimirBorrador)}">
                                        <% if (session.getAttribute("mensajeRRcn") != null && session.getAttribute("mensajeRRcn").toString().contains("(/@@@@/")) { %>
                                        <div id="divErrorScroll" class="divErrorScroll">
                                            <b><fmt:message key="inconsistencias.registro.original" bundle="${generalLang}"/></b>
                                            <table class="noPaddingNoSpacing">
                                                <tr>
                                                    <td class="tdBackGround ani-listError">
                                                        <%= session.getAttribute("mensajeRRcn").toString().replace("@@@@", "<br>") %>
                                                    </td>
                                                </tr>
                                            </table>
                                        </div>
                                        <% } %>
                                    </c:if>
                                </td>
                            </tr>
                        </table>
                    </div>
                    <div id="tabs">
                        <ul>
                            <li><a href="#tabs-1"><fmt:message key="exprcn.subtitulo.inscrito" bundle="${nacimientoLang}"/></a></li>
                            <li id="tab-title-1"><a href="#tabs-2"><fmt:message key="exprcn.subtitulo.padres" bundle="${nacimientoLang}"/></a></li>
                            <li><a href="#tabs-3"><fmt:message key="exprcn.subtitulo.declarante" bundle="${nacimientoLang}"/></a></li>
                            <li><a href="#tabs-4"><fmt:message key="exprcn.subtitulo.testigos" bundle="${nacimientoLang}"/></a></li>
                            <li><a href="#tabs-5"><fmt:message key="exprcn.subtitulo.notas" bundle="${nacimientoLang}"/></a></li>
                            <li id="tabTitleSix"><a href="#tabs-6"><fmt:message key="exprcn.subtitulo.pre_borrador" bundle="${nacimientoLang}"/></a></li>
                        </ul>
                        <div id="tabs-1">
                            <h2><fmt:message key="exprcn.subtitulo.inscrito" bundle="${nacimientoLang}"/></h2>
                            <input name="claseDocNacimientoH" type="hidden" id="claseDocNacimientoH" value="${objetoRcnAReemplazar.getClaseDocIdentidadInscrito().getClaseDoc()}">
                            <input name="numDocNacimientoH" type="hidden" id="numDocNacimientoH" value="${not empty objetoRcnAReemplazar ? objetoRcnAReemplazar.getNumeroDocIdentidadInscrito() : ''}">
                            <input name="apellido1NacimientoH" type="hidden" id="apellido1NacimientoH" value="${objetoRcnAReemplazar.getPrimerApellidoInscrito()}">
                            <input name="particulaNacimientoH" type="hidden" id="particulaNacimientoH" value="${not empty objetoRcnAReemplazar.getParticulaInscrito() ? objetoRcnAReemplazar.getParticulaInscrito() : particula-sv}">
                            <input name="apellido2NacimientoH" type="hidden" id="apellido2NacimientoH" value="${objetoRcnAReemplazar.getSegundoApellidoInscrito()}">
                            <input name="nombre1NacimientoH" type="hidden" id="nombre1NacimientoH" value="${objetoRcnAReemplazar.getPrimerNombreInscrito()}">
                            <input name="nombre2NacimientoH" type="hidden" id="nombre2NacimientoH" value="${objetoRcnAReemplazar.getSegundoNombreInscrito()}">
                            <input name="sexoH" type="hidden" id="sexoH" value="${objetoRcnAReemplazar.getSexo().getCodSexo()}">
                            <input name="fechaNacimientoH" type="hidden" id="fechaNacimientoH" value="${fechaNacimientoRRCN}">
                            <input name="tipoFiliacionH" type="hidden" id="tipoFiliacionH" value="${not empty objetoRcnAReemplazar.getTipoFiliacion() ? objetoRcnAReemplazar.getTipoFiliacion().getCodTipoFiliacion() : ''}">
                            <input name="grupoSanguineoH" type="hidden" id="grupoSanguineoH" value="${not empty objetoRcnAReemplazar && not empty objetoRcnAReemplazar.getGrupoSang() && not empty objetoRcnAReemplazar.getGrupoSang().getGrupoSangPK() ? objetoRcnAReemplazar.getGrupoSang().getGrupoSangPK().getGrupoSang() : ""}">
                            <input name="factorRHH" type="hidden" id="factorRHH" value="${not empty objetoRcnAReemplazar && not empty objetoRcnAReemplazar.getGrupoSang() && not empty objetoRcnAReemplazar.getGrupoSang().getGrupoSangPK() ? objetoRcnAReemplazar.getGrupoSang().getGrupoSangPK().getFactorRh() : ""}">
                            <input name="paisNacimientoH" type="hidden" id="paisNacimientoH" value="${not empty objetoRcnAReemplazar && not empty objetoRcnAReemplazar.getPaisNacimientoInscrito() ? objetoRcnAReemplazar.getPaisNacimientoInscrito().getCodPais() : ''}">
                            <input name="departamentoNacimientoH" type="hidden" id="departamentoNacimientoH" value="${not empty objetoRcnAReemplazar && not empty objetoRcnAReemplazar.getDeptoNacimientoInscrito() ? objetoRcnAReemplazar.getDeptoNacimientoInscrito().getCodDepto() : ''}">
                            <input name="municipioNacimientoH" type="hidden" id="municipioNacimientoH" value="${not empty objetoRcnAReemplazar && not empty objetoRcnAReemplazar.getMpioNacimientoInscrito() ? objetoRcnAReemplazar.getMpioNacimientoInscrito().getCodMpio() : ''}">
                            <input name="corregimientoNacimientoH" type="hidden" id="corregimientoNacimientoH" value="${not empty objetoRcnAReemplazar && not empty objetoRcnAReemplazar.getCorregNacimientoInscrito() ? objetoRcnAReemplazar.getCorregNacimientoInscrito().getIdCorreg() : ''}">
                            <input name="paisPrimeraNacionalidadH" type="hidden" id="paisPrimeraNacionalidadH" value="${not empty objetoRcnAReemplazar && not empty objetoRcnAReemplazar.getPrimeraNacionalidadInscrito() ? objetoRcnAReemplazar.getPrimeraNacionalidadInscrito().getCodPais() : ''}">
                            <input name="paisSegundaNacionalidadH" type="hidden" id="paisSegundaNacionalidadH" value="${not empty objetoRcnAReemplazar && not empty objetoRcnAReemplazar.getSegundaNacionalidadInscrito() ? objetoRcnAReemplazar.getSegundaNacionalidadInscrito().getCodPais() : ''}">
                            <input name="paisPrimeraNacionalidadPadreH" type="hidden" id="paisPrimeraNacionalidadPadreH" value="${not empty objetoRcnAReemplazar && not empty objetoRcnAReemplazar.getPrimeraNacionalidadPadre() ? objetoRcnAReemplazar.getPrimeraNacionalidadPadre().getCodPais() : ''}">
                            <input name="paisSegundaNacionalidadPadreH" type="hidden" id="paisSegundaNacionalidadPadreH" value="${not empty objetoRcnAReemplazar && not empty objetoRcnAReemplazar.getSegundaNacionalidadPadre() ? objetoRcnAReemplazar.getSegundaNacionalidadPadre().getCodPais() : ''}">
                            <input name="paisPrimeraNacionalidadMadreH" type="hidden" id="paisPrimeraNacionalidadMadreH" value="${not empty objetoRcnAReemplazar && not empty objetoRcnAReemplazar.getPrimeraNacionalidadMadre() ? objetoRcnAReemplazar.getPrimeraNacionalidadMadre().getCodPais() : ''}">
                            <input name="paisSegundaNacionalidadMadreH" type="hidden" id="paisSegundaNacionalidadMadreH" value="${not empty objetoRcnAReemplazar && not empty objetoRcnAReemplazar.getSegundaNacionalidadMadre() ? objetoRcnAReemplazar.getSegundaNacionalidadMadre().getCodPais() : ''}">
                            <input name="validarNAFS" id="validarNAFS" type="hidden" value="S">
                            <input name="asignarNuip" id="asignarNuip" type="hidden" value="${asignarNuip}">
                            <input name="msgAsignarNuip" id="msgAsignarNuip" type="hidden" value="<fmt:message key="asignacion.nuip.msg" bundle="${generalLang}"/>">
                                
                            <input name="fechaNacPadre" id="fechaNacPadre" type="hidden" value="">
                            <input name="fechaNacMadre" id="fechaNacMadre" type="hidden" value="">
                            <input name="edadPadresRCN" id="edadPadresRCN" type="hidden" value="${edadPadresRCN}">
                            <input name="cambiarApellidos" id="cambiarApellidos" type="hidden" value="${cambiarApellidos}">
                            
                            <div>
                                <div id="div-grabarParticula" style="display: none;">
                                    <input id="grabarParticula" name="grabarParticula" type="checkbox" disabled="disabled" value="1" onclick="grabarParticulaInscrito();">
                                    <label for="grabarParticula"><fmt:message key="exprcn.label.inscrito.particula.grabar" bundle="${nacimientoLang}"/></label>
                                </div>
                                <table class="standarSize noPaddingNoSpacing">
                                    <tr class="ani-normal">
                                        <td>*&nbsp;&nbsp;<label for="numDocNacimiento"><fmt:message key="label.numdoc" bundle="${generalLang}"/></label></td>
                                        <td></td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td>
                                            <input type="text" id="numDocNacimiento"  name="numDocNacimiento"tabindex="8" 
                                                   class="soloNumeros ani-normalgrisdiez" maxlength="11" 
                                                   ${not empty hIdInscritoRRCN && hIdInscritoRRCN ? '' : 'readonly="readonly"'} 
                                                   value="${not empty objetoRcnAReemplazar ? objetoRcnAReemplazar.getNumeroDocIdentidadInscrito() : ""}" 
                                                    onchange="validarIdentidadInscrito(this.value);">
                                            <img style="display: none;" src="images/ajax-loader.gif" alt="Validando Documento">
                                        </td>
                                        <td>&nbsp;</td>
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
                                                   class="ani-normalgrisdiez" tabindex="9" size="30" maxlength="60" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   value="${objetoRcnAReemplazar.getPrimerApellidoInscrito()}" >
                                                   <!-- {not empty hApellidosInscritoRRCN && hApellidosInscritoRRCN ? '' : 'readonly="readonly"' } --> 
                                                   &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
                                                   <a name="cambiarApellidoIns"  id="cambiarApellidoIns" value="<-- -->" style="display: none" onclick="cambiarApellidosInscrito()" >
                                                       <img  src="images/interc.jpg" width="25">
                                                   </a>     
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="apellido2Nacimiento" type="text" id="apellido2Nacimiento" 
                                                   class="ani-normalgrisdiez" tabindex="11" size="30" maxlength="60" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   value="${not empty objetoRcnAReemplazar.getSegundoApellidoInscrito() ? objetoRcnAReemplazar.getSegundoApellidoInscrito() : ''}" >
                                                   <!-- {not empty hApellidosInscritoRRCN && hApellidosInscritoRRCN ? '' : 'readonly="readonly"' }-->
                                            &nbsp;&nbsp;
                                            <div id="div-particulaNacimiento" class="floatleft">
                                                <select name="particulaNacimiento" id="particulaNacimiento" 
                                                        class="ani-normalgrisdiez" tabindex="10" 
                                                        onchange="document.getElementById('particulaNacimientoH').value = this.value;" >
                                                        <!-- {not empty hApellidosInscritoRRCN && hApellidosInscritoRRCN ? '' : 'disabled="disabled"' }--> 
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
                                                   class="ani-normalgrisdiez" tabindex="13" size="30" maxlength="60" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   value="${objetoRcnAReemplazar.getPrimerNombreInscrito()}" >
                                                   <!-- {not empty hNombresInscritoRRCN && hNombresInscritoRRCN ? '' : 'readonly="readonly"' }-->
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="nombre2Nacimiento" type="text" id="nombre2Nacimiento" 
                                                   class="ani-normalgrisdiez" tabindex="14" size="30" maxlength="60" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   value="${not empty objetoRcnAReemplazar.getSegundoNombreInscrito() ? objetoRcnAReemplazar.getSegundoNombreInscrito() : ''}" >
                                                   <!-- {not empty hNombresInscritoRRCN && hNombresInscritoRRCN ? '' : 'readonly="readonly"' }-->
                                        </td>
                                    </tr>
                                    <tr class="ani-normal">
                                        <td>&nbsp;&nbsp;<label for="sexo"><fmt:message key="label.sexo" bundle="${generalLang}"/></label>&nbsp;</td>
                                        <td></td>
                                    </tr>
                                    <tr class="tdBackGround">
                                        <td>
                                            <div id="div-sexo">
                                                <select name="sexo" id="sexo" class="ani-normalgrisdiez" tabindex="15" 
                                                        onchange="document.getElementById('sexoH').value = this.value;">
                                                        <!-- {not empty hSexoRRCN && hSexoRRCN ? '' : 'disabled="disabled"' }-->
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                    <c:choose>
                                                        <c:when test="${not empty listaSexosRRCN}">
                                                            <c:forEach var="sexo" items="${listaSexosRRCN}">
                                                                <option value="${sexo.getCodSexo()}" ${sexo.getCodSexo() == objetoRcnAReemplazar.getSexo().getCodSexo() ? 'selected="selected"' : ''}  >${sexo.getDescripcion().trim()}</option>
                                                            </c:forEach>
                                                        </c:when>
                                                    </c:choose>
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
                                            <input name="fechaNacimiento" type="text" id="fechaNacimiento" 
                                                   class="ani-normalgrisdiez datePicker"
                                                   onKeyUp="this.value=formateafecha(this.value);" 
                                                   onBlur="validafecha(this.value, 'fechaNacimiento');valFechaMenorActualA('', 'fechaNacimiento', 'tabs-1');" 
                                                   tabindex="17" size="12" maxlength="10" value="${fechaNacimientoRRCN}" >
                                                   <!-- {not empty hFchNacRRCN && hFchNacRRCN ? '' : 'disabled="disabled"' }-->
                                            <input type="hidden" id="fchnaco" value="${fechaNacimientoRRCN}">
                                            <label>(dd/mm/aaaa)&nbsp;&nbsp;</label>
                                        </td>
                                        <td>&nbsp;</td>
                                        <td>
                                            <label for="horaNacimiento"><fmt:message key="exprcn.label.nacimiento.hora" bundle="${nacimientoLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="horaNacimiento" type="text" id="horaNacimiento" class="ani-normalgrisdiez hora" 
                                                   onKeyUp="this.value=formateaHora(this.value);" 
                                                   onblur="validarFormatoHora(this.value, 'horaNacimiento');"                                                   
                                                   tabindex="18" size="7" maxlength="5" value="${horaNacimientoRRCN}" 
                                                   title="Si no cuenta con el dato de la hora, este campo debe quedar vaco por lo tanto no es necesario digitar.">
                                            <label>(hh:mm)&nbsp;&nbsp;</label>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="grupoSanguineo"><fmt:message key="exprcn.label.nacimiento.gruposanguineo" bundle="${nacimientoLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <select name="grupoSanguineo" id="grupoSanguineo" class="ani-normalgrisdiez" tabindex="19" 
                                                    ${not empty hGrupoSangRRCN && hGrupoSangRRCN ? '' : 'disabled="disabled"' }
                                                    onchange="document.getElementById('grupoSanguineoH').value = this.value;validarGrupoSang('grupoSanguineo', 'factorRH');">
                                                <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                            </select>
                                        </td>
                                        <td>&nbsp;*</td>
                                        <td class="ani-normal">
                                            <label for="factorRH"><fmt:message key="exprcn.label.nacimiento.factorrh" bundle="${nacimientoLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <select name="factorRH" id="factorRH" class="ani-normalgrisdiez" tabindex="20" 
                                                    ${not empty hGrupoSangRRCN && hGrupoSangRRCN ? '' : 'disabled="disabled"' }
                                                    onchange="document.getElementById('factorRHH').value = this.value;validarGrupoSang('grupoSanguineo', 'factorRH');">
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
                                                <select name="tipoFiliacion" id="tipoFiliacion" class="ani-normalgrisdiez" tabindex="23" 
                                                        ${not empty hFiliacionRRCN && hFiliacionRRCN ? '' : 'disabled="disabled"' }
                                                        onchange="cambiarFiliacion(this.value, '${not empty excluirFiliacionRRCN ? excluirFiliacionRRCN : ""}');">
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
                                                <select name="paisPrimeraNacionalidad" id="paisPrimeraNacionalidad" class="ani-normalgrisdiez" tabindex="21"
                                                        ${!(not empty hNacionalidadInsRRCN && hNacionalidadInsRRCN) ? '' : 'disabled="disabled"' }>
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
                                                <select name="paisSegundaNacionalidad" id="paisSegundaNacionalidad" class="ani-normalgrisdiez" tabindex="22"
                                                        ${!(not empty hNacionalidadInsRRCN && hNacionalidadInsRRCN) ? '' : 'disabled="disabled"' }>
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
                                                <select name="paisNacimiento" id="paisNacimiento" class="ani-normalgrisdiez" tabindex="24"
                                                        ${!(not empty hLugNacRRCN && hLugNacRRCN) ? '' : 'disabled="disabled"' }
                                                        onchange="document.getElementById('paisNacimientoH').value = this.value;">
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
                                                 <select name="departamentoNacimiento" id="departamentoNacimiento" class="ani-normalgrisdiez" tabindex="25"
                                                        ${!(not empty hLugNacRRCN && hLugNacRRCN) ? '' : 'disabled="disabled"' }
                                                        onchange="document.getElementById('departamentoNacimientoH').value = this.value;">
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
                                                <select name="municipioNacimiento" id="municipioNacimiento" class="ani-normalgrisdiez" tabindex="26"
                                                        ${!(not empty hLugNacRRCN && hLugNacRRCN) ? '' : 'disabled="disabled"' }
                                                        onchange="document.getElementById('municipioNacimientoH').value = this.value;">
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
                                                <select name="corregimientoNacimiento" id="corregimientoNacimiento" class="ani-normalgrisdiez" tabindex="27"
                                                        ${not empty hLugNacRRCN && hLugNacRRCN ? '' : 'disabled="disabled"' }
                                                        onchange="document.getElementById('corregimientoNacimientoH').value = this.value;">
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <hr>
                            <div id="div-certificadoVivo" ${not empty objetoRcnAReemplazar.getNumCertificadoNacidoVivo() && (empty limpiarNumCertificadoNacidoRRCN || !limpiarNumCertificadoNacidoRRCN) ? '' : 'style="display: none;"' }>
                                <table class="standarSize noPaddingNoSpacing">
                                    <tr>
                                        <td class="td2">*</td>
                                        <td class="ani-normal td25">
                                            <label for="numCertificadoNacido"><fmt:message key="exprcn.label.nacimiento.numcertificado.nacidovivo" bundle="${nacimientoLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="numCertificadoNacido" type="text" id="numCertificadoNacido" 
                                                   class="soloNumeros ani-normalgrisdiez" tabindex="29" maxlength="20" 
                                                   ${not empty hCertificadoVivoRRCN && hCertificadoVivoRRCN ? '' : 'readonly="readonly"' } 
                                                   value="${not empty limpiarNumCertificadoNacidoRRCN && limpiarNumCertificadoNacidoRRCN ? '' : objetoRcnAReemplazar.getNumCertificadoNacidoVivo()}"
                                                   onkeypress="return soloNumerosGuion(event)">
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <div id="div-reconocimientoPaternoRRCN">
                                <table class="standarSize noPaddingNoSpacing">
                                    <tr>
                                        <td class="td2">*</td>
                                        <td class="ani-normal td25">
                                            <label for="reconocimientoPaterno"><fmt:message key="exprcn.label.reconocimiento" bundle="${nacimientoLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input type="hidden" id="reconocimientoPaternoH" name="reconocimientoPaternoH" value="${not empty reconocimientoPaternoRRCN ? (reconocimientoPaternoRRCN ? 'S' : 'N') : ''}">
                                            <select name="reconocimientoPaterno" id="reconocimientoPaterno" 
                                                    class="ani-normalgrisdiez" tabindex="30"
                                                    onchange="reconocPaterno(this.value, '${not empty excluirFiliacionRRCN ? excluirFiliacionRRCN : ""}');" 
                                                    ${not empty hReconocimientoRRCN && hReconocimientoRRCN ? '' : 'disabled="disabled"' }>
                                                <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                    <option value="N" ${not empty reconocimientoPaternoRRCN && !reconocimientoPaternoRRCN ? 'selected="selected"' : ''}><fmt:message key="label.no" bundle="${generalLang}"/></option>
                                                <option value="S" ${not empty reconocimientoPaternoRRCN && reconocimientoPaternoRRCN ? 'selected="selected"' : ''}><fmt:message key="label.si" bundle="${generalLang}"/></option>
                                            </select>
                                        </td>
                                    </tr>
                                    <tr id="tr-reconocimiento" ${not empty reconocimientoPaternoRRCN && reconocimientoPaternoRRCN ? '' : 'style="display: none;"' }>
                                        <td><div id="div-recpaterno-ob" ></div></td>
                                        <td class="ani-normal">
                                            <div id="div-recpaterno-l">
                                                <label for="nombreFuncionarioReconocimiento"><fmt:message key="exprcn.label.reconocimiento.funcionario" bundle="${nacimientoLang}"/></label>
                                            </div>
                                        </td>
                                        <td class="tdBackGround">
                                            <div id="div-recpaterno-i">
                                                <input name="nombreFuncionarioReconocimiento" id="nombreFuncionarioReconocimiento" 
                                                       type="text" class="ani-normalgrisdiez" tabindex="31" 
                                                       onkeypress="return !isNumberKey(event);"
                                                       ${not empty hReconocimientoRRCN && hReconocimientoRRCN ? '' : 'readonly="readonly"' } 
                                                       size="50" maxlength="60" value="${objetoRcnAReemplazar.getFuncionarioReconocimiento()}">
                                            </div>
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
                                                <select name="claseDocMadre" id="claseDocMadre" class="ani-normalgrisdiez" tabindex="30" 
                                                        onchange="document.getElementById('numDocMadre').value = ''; 
                                                            document.getElementById('sexoMadre').value ='';
                                                            validarCambiarApellidosInscrito(document.getElementById('cambiarApellidos').value);
                                                            habilitarNacionalidadMadre('${hNacionalidadMadreRRCN}');" >
                                                        <!-- {not empty hIdPadresRRCN && hIdPadresRRCN ? '' : 'disabled="disabled"' }-->
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                                <input type="hidden" id="claseDocMadreH" name="claseDocMadreH" 
                                                       value="${objetoRcnAReemplazar.getClaseDocIdentidadMadre().getClaseDoc()}">
                                                <input type="hidden" id="sexoMadre" name="sexoMadre" value="${sexoMadre}">
                                            </div>  
                                            <div id="img-claseDocMadre" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                        </td>
                                        <td>
                                            <input name="numDocMadre" type="text" id="numDocMadre" tabindex="31" 
                                                   class="rightText ani-normalgrisdiez" maxlength="30" 
                                                   value="${not empty objetoRcnAReemplazar ? objetoRcnAReemplazar.getNumDocIdentidadMadre() : ""}" 
                                                   onchange="validarNumDocImplicados('M', document.getElementById('claseDocMadre').value, this.value, 'numDocMadre', ${param.item});
                                                   validarCambiarApellidosInscrito(document.getElementById('cambiarApellidos').value);" >
                                                   <!-- {not empty hIdPadresRRCN && hIdPadresRRCN ? '' : 'readonly="readonly"' }-->
                                            <img style="display: none;" src="images/ajax-loader.gif" alt="Validando Documento">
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
                                                   class="ani-normalgrisdiez" tabindex="32" size="30" maxlength="60" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   onchange="validarCambiarApellidosInscrito(document.getElementById('cambiarApellidos').value);"
                                                   value="${objetoRcnAReemplazar.getPrimerApellidoMadre()}" >
                                                   <!-- {not empty hIdPadresRRCN && hIdPadresRRCN ? '' : 'readonly="readonly"' }-->
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="apellido2Madre" type="text" id="apellido2Madre" 
                                                   class="ani-normalgrisdiez" tabindex="34" size="30" maxlength="60" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   value="${not empty objetoRcnAReemplazar.getSegundoApellidoMadre() ? objetoRcnAReemplazar.getSegundoApellidoMadre() : ''}" >
                                                   <!-- {not empty hIdPadresRRCN && hIdPadresRRCN ? '' : 'readonly="readonly"' }-->
                                            &nbsp;&nbsp;
                                            <div id="div-particulaMadre" class="floatleft">
                                                <select name="particulaMadre" id="particulaMadre" class="ani-normalgrisdiez" tabindex="33" 
                                                        onchange="document.getElementById('particulaMadreH').value = this.value;">
                                                        <!-- {not empty hIdPadresRRCN && hIdPadresRRCN ? '' : 'disabled="disabled"' }-->
                                                    <option value=""><fmt:message key="cmb.particula" bundle="${generalLang}"/></option>
                                                </select>
                                                <input type="hidden" name="particulaMadreH" id="particulaMadreH" value="${not empty objetoRcnAReemplazar.getParticulaMadre() ? objetoRcnAReemplazar.getParticulaMadre() : particula-sv}">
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
                                                   class="ani-normalgrisdiez" tabindex="35" size="30" maxlength="60" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   value="${objetoRcnAReemplazar.getPrimerNombreMadre()}" >
                                                   <!-- {not empty hIdPadresRRCN && hIdPadresRRCN ? '' : 'readonly="readonly"' }-->
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="nombre2Madre" type="text" id="nombre2Madre" 
                                                   class="ani-normalgrisdiez" tabindex="36" size="30" maxlength="60" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   value="${not empty objetoRcnAReemplazar.getSegundoNombreMadre() ? objetoRcnAReemplazar.getSegundoNombreMadre() : ''}" >
                                                   <!-- {not empty hIdPadresRRCN && hIdPadresRRCN ? '' : 'readonly="readonly"' }-->  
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
                                                <select name="paisPrimeraNacionalidadMadre" id="paisPrimeraNacionalidadMadre" class="ani-normalgrisdiez" tabindex="37"
                                                        ${!(not empty hNacionalidadMadreRRCN && hNacionalidadMadreRRCN) ? '' : 'disabled="disabled"' }
                                                        onchange="validarNacionalidadMadre();">
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                        </td>
                                        <td class="tdBackGround">
                                            <div id="divpaisSegundaNacionalidadMadre">
                                                <select name="paisSegundaNacionalidadMadre" id="paisSegundaNacionalidadMadre" class="ani-normalgrisdiez" tabindex="38"
                                                        ${!(not empty hNacionalidadMadreRRCN && hNacionalidadMadreRRCN) ? '' : 'disabled="disabled"' }
                                                        onchange="validarNacionalidadMadre();">
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal">
                                            <label for="pasarDatosPadre"><fmt:message key="exprcn.label.comodeclarante" bundle="${nacimientoLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input type="button" value="<fmt:message key="exprcn.label.usar" bundle="${nacimientoLang}"/>" onclick="usarDatos('M')">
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
                                                <select name="claseDocPadre" id="claseDocPadre" class="ani-normalgrisdiez" tabindex="39" 
                                                        onchange="document.getElementById('numDocPadre').value = '';
                                                            document.getElementById('sexoPadre').value ='';
                                                            validarCambiarApellidosInscrito(document.getElementById('cambiarApellidos').value);
                                                            habilitarNacionalidadPadre('${hNacionalidadPadreRRCN}');">
                                                        <!-- {not empty hIdPadresRRCN && hIdPadresRRCN ? '' : 'disabled="disabled"' }-->
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                                <input type="hidden" id="claseDocPadreH" name="claseDocPadreH" 
                                                       value="${objetoRcnAReemplazar.getClaseDocIdentidadPadre().getClaseDoc()}">
                                                <input type="hidden" id="sexoPadre" name="sexoPadre" value="${sexoPadre}">
                                            </div>
                                            <div id="img-claseDocPadreH" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                        </td>
                                        <td>
                                            <input name="numDocPadre" type="text" id="numDocPadre" tabindex="40" 
                                                   class="rightText ani-normalgrisdiez" maxlength="30" 
                                                   value="${not empty objetoRcnAReemplazar ? objetoRcnAReemplazar.getNumeroDocIdentidadPadre() : ""}" 
                                                   onchange="validarNumDocImplicados('P', document.getElementById('claseDocPadre').value, this.value, 'numDocPadre', ${param.item});
                                                   validarCambiarApellidosInscrito(document.getElementById('cambiarApellidos').value);" >
                                                   <!-- {not empty hIdPadresRRCN && hIdPadresRRCN ? '' : 'readonly="readonly"' }-->
                                            <img style="display: none;" src="images/ajax-loader.gif" alt="Validando Documento">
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
                                            <input name="apellido1Padre" type="text" id="apellido1Padre" class="ani-normalgrisdiez" 
                                                   tabindex="41" size="30" maxlength="60" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   onchange="validarCambiarApellidosInscrito(document.getElementById('cambiarApellidos').value);"
                                                   value="${objetoRcnAReemplazar.getPrimerApellidoPadre()}" >
                                                   <!-- {not empty hIdPadresRRCN && hIdPadresRRCN ? '' : 'readonly="readonly"' }--> 
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="apellido2Padre" type="text" id="apellido2Padre" class="ani-normalgrisdiez" 
                                                   tabindex="42" size="30" maxlength="60" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   value="${not empty objetoRcnAReemplazar.getSegundoApellidoPadre() ? objetoRcnAReemplazar.getSegundoApellidoPadre() : ''}" >
                                                   <!-- {not empty hIdPadresRRCN && hIdPadresRRCN ? '' : 'readonly="readonly"' }--> 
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
                                            <input name="nombre1Padre" type="text" id="nombre1Padre" class="ani-normalgrisdiez" 
                                                   tabindex="43" size="30" maxlength="60" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   value="${objetoRcnAReemplazar.getPrimerNombrePadre()}" >
                                                   <!-- {not empty hIdPadresRRCN && hIdPadresRRCN ? '' : 'readonly="readonly"' }-->
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="nombre2Padre" type="text" id="nombre2Padre" class="ani-normalgrisdiez" 
                                                   tabindex="44" size="30" maxlength="60" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   value="${not empty objetoRcnAReemplazar.getSegundoNombrePadre() ? objetoRcnAReemplazar.getSegundoNombrePadre() : ''}" >
                                                   <!-- {not empty hIdPadresRRCN && hIdPadresRRCN ? '' : 'readonly="readonly"' } --> 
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
                                                <select name="paisPrimeraNacionalidadPadre" id="paisPrimeraNacionalidadPadre" class="ani-normalgrisdiez" tabindex="45"
                                                        ${!(not empty hNacionalidadPadreRRCN && hNacionalidadPadreRRCN) ? '' : 'disabled="disabled"' }
                                                        onchange="validarNacionalidadPadre();">
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                        </td>
                                        <td class="tdBackGround">
                                            <div id="divpaisSegundaNacionalidadPadre">
                                                <select name="paisSegundaNacionalidadPadre" id="paisSegundaNacionalidadPadre" class="ani-normalgrisdiez" tabindex="46"
                                                        ${!(not empty hNacionalidadPadreRRCN && hNacionalidadPadreRRCN) ? '' : 'disabled="disabled"' }
                                                        onchange="validarNacionalidadPadre();">
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal">
                                            <label for="pasarDatosPadre"><fmt:message key="exprcn.label.comodeclarante" bundle="${nacimientoLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input type="button" value="<fmt:message key="exprcn.label.usar" bundle="${nacimientoLang}"/>" onclick="usarDatos('P')">
                                        </td>
                                    </tr>
                                </table>
                            </div>
                        </div>
                        <div id="tabs-3">
                            <h2>Declarante</h2>
                            <table class="tableDocId">
                                <tr>
                                    <td>*</td>
                                    <td class="ani-normal">
                                        <label for="tipoDeclarante"><fmt:message key="exprcn.label.declarante.tipo" bundle="${nacimientoLang}"/></label>
                                    </td>
                                    <td>&nbsp;&nbsp;&nbsp;</td>
                                    <td class="tdBackGround">
                                        <select name="tipoDeclarante" id="tipoDeclarante" class="ani-normalgrisdiez" tabindex="47" 
                                                onchange="cambiarDeclarante(this.value);">
                                                <!-- {not empty hDeclaranteRRCN && hDeclaranteRRCN ? '' : 'disabled="disabled"' }-->
                                            <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                            <option value="J"><fmt:message key="cmb.declarante.label.juridico" bundle="${generalLang}"/></option><!--  -->
                                            <option value="N"><fmt:message key="cmb.declarante.label.natural" bundle="${generalLang}"/></option><!--  -->
                                        </select>
                                        <input type="hidden" name="tipoDeclaranteH" id="tipoDeclaranteH" value="${objetoRcnAReemplazar.getTipoDeclarante()}">
                                    </td>
                                </tr>
                                <tr><td colspan="4"><hr></td></tr>
                                <tr>
                                    <td colspan="4">
                                        <div id="div-tipoDeclarante-J" ${not empty tipoDeclaranteJuridicoRRCN && tipoDeclaranteJuridicoRRCN ? '' : 'style="display: none;"'}>
                                            <table class="tableDocId">
                                                <tr>
                                                    <td>*</td>
                                                    <td class="ani-normal td45">
                                                        <label for="tipoDeclaranteJuridico"><fmt:message key="exprcn.label.declarante.tipojuridio" bundle="${nacimientoLang}"/></label>
                                                    </td>
                                                    <td class="tdBackGround td50">
                                                        <div id="div-tipoDeclaranteJuridico" class="floatleft">
                                                            <select name="tipoDeclaranteJuridico" id="tipoDeclaranteJuridico" class="ani-normalgrisdiez" tabindex="48" 
                                                                    onchange="document.getElementById('tipoDeclaranteJuridicoH').value = this.value;">
                                                                    <!-- {not empty hDeclaranteRRCN && hDeclaranteRRCN ? '' : 'disabled="disabled"' }-->
                                                                <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                                <c:forEach var="declarante" items="${declaranteJuridicoRRCN}">
                                                                    <option value="${declarante.getCodTipoDeclaranteJuridico()}" 
                                                                            ${not empty objetoRcnAReemplazar.getTipoDeclaranteJuridico() && declarante.getCodTipoDeclaranteJuridico() == objetoRcnAReemplazar.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() ? 'selected="selected"' : ''}>${declarante.getDescripcion()}</option>
                                                                </c:forEach>
                                                            </select>
                                                            <input type="hidden" name="tipoDeclaranteJuridicoH" id="tipoDeclaranteJuridicoH" value="${objetoRcnAReemplazar.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico()}">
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
                                                        <input name="descDeclarante" type="text" id="descDeclarante" value="${descDeclaranteRS}"
                                                               class="ani-normalgrisdiez" maxlength="100" tabindex="48"  style="width: 250px" >
                                                               <!--{not empty hDeclaranteRRCN && hDeclaranteRRCN ? '' : 'readonly="readonly"' }-->
                                                    </td>
                                                </tr>
                                            </table>
                                        </div>
                                    </td>
                                </tr>
                                <tr>
                                    <td colspan="4">
                                        <div id="div-tipoDeclarante-N" ${empty tipoDeclaranteJuridicoRRCN || !tipoDeclaranteJuridicoRRCN ? '' : 'style="display: none;"'}>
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
                                                            <select name="claseDocDeclarante" id="claseDocDeclarante" class="ani-normalgrisdiez" tabindex="49" 
                                                                    onchange="document.getElementById('claseDocDeclaranteH').value = this.value;document.getElementById('numDocDeclarante').value = '';">
                                                                    <!-- {not empty hDeclaranteRRCN && hDeclaranteRRCN ? '' : 'disabled="disabled"' }-->
                                                                <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                            </select>
                                                            <input type="hidden" id="claseDocDeclaranteH" name="claseDocDeclaranteH" 
                                                                   value="${objetoRcnAReemplazar.getClaseDocIdentidadDeclarante().getClaseDoc()}">
                                                        </div>
                                                        <div id="img-claseDocDeclarante" style="display: none">
                                                            <img src="images/ajax-loader.gif" alt="Cargando">
                                                        </div>
                                                    </td>
                                                    <td>
                                                        <input name="numDocDeclarante" type="text" id="numDocDeclarante" 
                                                               class="rightText ani-normalgrisdiez" maxlength="30" tabindex="50" 
                                                               value="${not empty objetoRcnAReemplazar ? objetoRcnAReemplazar.getNumDocIdentidadDeclarante() : ""}" 
                                                               onchange="validarNumDocImplicados('D', document.getElementById('claseDocDeclarante').value, this.value, 'numDocDeclarante', ${param.item});">
                                                               <!-- {not empty hDeclaranteRRCN && hDeclaranteRRCN ? '' : 'readonly="readonly"' } -->
                                                        <img style="display: none;" src="images/ajax-loader.gif" alt="Validando Documento">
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
                                                               class="ani-normalgrisdiez" tabindex="51" size="30" maxlength="60" 
                                                               onkeypress="return !isNumberKey(event);"
                                                               value="${objetoRcnAReemplazar.getPrimerApellidoDeclarante()}">
                                                               <!-- {not empty hDeclaranteRRCN && hDeclaranteRRCN ? '' : 'readonly="readonly"' } -->
                                                    </td>
                                                    <td class="tdBackGround">
                                                        <input name="apellido2Declarante" type="text" id="apellido2Declarante" 
                                                               class="ani-normalgrisdiez" tabindex="53" size="30" maxlength="60" 
                                                               onkeypress="return !isNumberKey(event);"
                                                               value="${not empty objetoRcnAReemplazar.getSegundoApellidoDeclarante() ? objetoRcnAReemplazar.getSegundoApellidoDeclarante() : ''}">
                                                               <!-- {not empty hDeclaranteRRCN && hDeclaranteRRCN ? '' : 'readonly="readonly"' } -->
                                                        &nbsp;&nbsp;
                                                        <div id="div-particulaDeclarante" class="floatleft">
                                                            <select name="particulaDeclarante" id="particulaDeclarante" class="ani-normalgrisdiez" tabindex="52"
                                                                    onchange="document.getElementById('particulaDeclaranteH').value = this.value;">
                                                                    <!-- {not empty hDeclaranteRRCN && hDeclaranteRRCN ? '' : 'disabled="disabled"' }-->
                                                                <option value=""><fmt:message key="cmb.particula" bundle="${generalLang}"/></option>
                                                            </select>
                                                            <input type="hidden" id="particulaDeclaranteH" name="particulaDeclaranteH" 
                                                                   value="${not empty objetoRcnAReemplazar.getParticulaDeclarante() ? objetoRcnAReemplazar.getParticulaDeclarante() : particula-sv}">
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
                                                               class="ani-normalgrisdiez" tabindex="54" size="30" maxlength="60" 
                                                               onkeypress="return !isNumberKey(event);"
                                                               value="${objetoRcnAReemplazar.getPrimerNombreDeclarante()}">
                                                               <!-- {not empty hDeclaranteRRCN && hDeclaranteRRCN ? '' : 'readonly="readonly"' } -->
                                                    </td>
                                                    <td class="tdBackGround">
                                                        <input name="nombre2Declarante" type="text" id="nombre2Declarante" 
                                                               class="ani-normalgrisdiez" tabindex="55" size="30" maxlength="60" 
                                                               onkeypress="return !isNumberKey(event);"
                                                               value="${not empty objetoRcnAReemplazar.getSegundoNombreDeclarante() ? objetoRcnAReemplazar.getSegundoNombreDeclarante() : ''}">
                                                               <!--{not empty hDeclaranteRRCN && hDeclaranteRRCN ? '' : 'readonly="readonly"' } -->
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
                                                <select name="claseDocTestigo1" id="claseDocTestigo1" class="ani-normalgrisdiez" tabindex="56" 
                                                        onchange="claseDocTestigoOnChange(this.value, 1);">
                                                        <!-- {not empty hTestigosRRCN && hTestigosRRCN ? '' : 'disabled="disabled"' }-->
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                                <input type="hidden" id="claseDocTestigo1H" name="claseDocTestigo1H" 
                                                       value="${not empty limpiarTestigosRRCN && limpiarTestigosRRCN ? '' : objetoRcnAReemplazar.getClaseDocIdentidadTestigo1().getClaseDoc()}">
                                            </div>
                                            <div id="img-claseDocTestigo1" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                        </td>
                                        <td>
                                            <input name="numDocTestigo1" type="text" id="numDocTestigo1" tabindex="57" 
                                                   class="rightText ani-normalgrisdiez" maxlength="30" 
                                                   value="${not empty limpiarTestigosRRCN && limpiarTestigosRRCN ? '' : not empty objetoRcnAReemplazar ? objetoRcnAReemplazar.getNumDocIdentidadTestigo1() : ''}" 
                                                   onchange="validarNumDocImplicados('T1', document.getElementById('claseDocTestigo1').value, this.value, 'numDocTestigo1', ${param.item});">
                                                   <!--{not empty hTestigosRRCN && hTestigosRRCN ? '' : 'readonly="readonly"' } -->
                                            <img style="display: none;" src="images/ajax-loader.gif" alt="Validando Documento">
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
                                            <input name="apellido1Testigo1" type="text" id="apellido1Testigo1" class="ani-normalgrisdiez" 
                                                   tabindex="58" size="30" maxlength="60" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   value="${not empty limpiarTestigosRRCN && limpiarTestigosRRCN ? '' : objetoRcnAReemplazar.getPrimerApellidoTestigo1()}">
                                                   <!--{not empty hTestigosRRCN && hTestigosRRCN ? '' : 'readonly="readonly"' }-->
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="apellido2Testigo1" type="text" id="apellido2Testigo1" class="ani-normalgrisdiez" 
                                                   tabindex="60" size="30" maxlength="60" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   value="${not empty limpiarTestigosRRCN && limpiarTestigosRRCN ? '' : not empty objetoRcnAReemplazar.getSegundoApellidoTestigo1() ? objetoRcnAReemplazar.getSegundoApellidoTestigo1() : ''}">
                                                   <!-- {not empty hTestigosRRCN && hTestigosRRCN ? '' : 'readonly="readonly"' }-->
                                            &nbsp;&nbsp;
                                            <div id="div-particulaTestigo1" class="floatleft">
                                                <select name="particulaTestigo1" id="particulaTestigo1" class="ani-normalgrisdiez" tabindex="59"
                                                        onchange="document.getElementById('particulaTestigo1H').value = this.value;">
                                                        <!-- {not empty hTestigosRRCN && hTestigosRRCN ? '' : 'disabled="disabled"' }-->
                                                    <option value=""><fmt:message key="cmb.particula" bundle="${generalLang}"/></option>
                                                </select>
                                                <input type="hidden" id="particulaTestigo1H" name="particulaTestigo1H" 
                                                       value="${not empty limpiarTestigosRRCN && limpiarTestigosRRCN ? '' : not empty objetoRcnAReemplazar.getParticulaTestigo1() ? objetoRcnAReemplazar.getParticulaTestigo1() : particula-sv}">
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
                                                   class="ani-normalgrisdiez" tabindex="61" size="30" maxlength="60" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   value="${not empty limpiarTestigosRRCN && limpiarTestigosRRCN ? '' : objetoRcnAReemplazar.getPrimerNombreTestigo1()}">
                                                   <!-- {not empty hTestigosRRCN && hTestigosRRCN ? '' : 'readonly="readonly"' }-->
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="nombre2Testigo1" type="text" id="nombre2Testigo1" 
                                                   class="ani-normalgrisdiez" tabindex="62" size="30" maxlength="60" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   value="${not empty limpiarTestigosRRCN && limpiarTestigosRRCN ? '' : not empty objetoRcnAReemplazar.getSegundoNombreTestigo1() ? objetoRcnAReemplazar.getSegundoNombreTestigo1() : ''}">
                                                   <!-- {not empty hTestigosRRCN && hTestigosRRCN ? '' : 'readonly="readonly"' }-->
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
                                                <select name="claseDocTestigo2" id="claseDocTestigo2" class="ani-normalgrisdiez" tabindex="63" 
                                                        onchange="claseDocTestigoOnChange(this.value, 2);">
                                                        <!-- {not empty hTestigosRRCN && hTestigosRRCN ? '' : 'disabled="disabled"' }-->
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                                <input type="hidden" id="claseDocTestigo2H" name="claseDocTestigo2H" 
                                                       value="${not empty limpiarTestigosRRCN && limpiarTestigosRRCN ? '' : objetoRcnAReemplazar.getClaseDocIdentidadTestigo2().getClaseDoc()}">
                                            </div>
                                            <div id="img-claseDocTestigo2" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                        </td>
                                        <td>
                                            <input name="numDocTestigo2" type="text" id="numDocTestigo2" 
                                                   class="rightText ani-normalgrisdiez" maxlength="30" tabindex="64" 
                                                   value="${not empty limpiarTestigosRRCN && limpiarTestigosRRCN ? '' : not empty objetoRcnAReemplazar ? objetoRcnAReemplazar.getNumDocIdentidadTestigo2() : ""}" 
                                                   onchange="validarNumDocImplicados('T2', document.getElementById('claseDocTestigo2').value, this.value, 'numDocTestigo2', ${param.item});">
                                                   <!-- {not empty hTestigosRRCN && hTestigosRRCN ? '' : 'readonly="readonly"' } -->
                                            <img style="display: none;" src="images/ajax-loader.gif" alt="Validando Documento">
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
                                                   class="ani-normalgrisdiez" tabindex="65" size="30" maxlength="60" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   value="${not empty limpiarTestigosRRCN && limpiarTestigosRRCN ? '' : objetoRcnAReemplazar.getPrimerApellidoTestigo2()}">
                                                   <!-- {not empty hTestigosRRCN && hTestigosRRCN ? '' : 'readonly="readonly"' } -->
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="apellido2Testigo2" type="text" id="apellido2Testigo2" 
                                                   class="ani-normalgrisdiez" tabindex="67" size="30" maxlength="60" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   value="${not empty limpiarTestigosRRCN && limpiarTestigosRRCN ? '' : not empty objetoRcnAReemplazar.getSegundoApellidoTestigo2() ? objetoRcnAReemplazar.getSegundoApellidoTestigo2() : ''}">
                                                   <!-- {not empty hTestigosRRCN && hTestigosRRCN ? '' : 'readonly="readonly"' } -->
                                            &nbsp;&nbsp;
                                            <div id="div-particulaTestigo2" class="floatleft">
                                                <select name="particulaTestigo2" id="particulaTestigo2" class="ani-normalgrisdiez" tabindex="66"
                                                        onchange="document.getElementById('particulaTestigo2H').value = this.value;">
                                                        <!-- {not empty hTestigosRRCN && hTestigosRRCN ? '' : 'disabled="disabled"' }-->
                                                    <option value=""><fmt:message key="cmb.particula" bundle="${generalLang}"/></option>
                                                </select>
                                                <input type="hidden" id="particulaTestigo2H" name="particulaTestigo2H" 
                                                       value="${not empty limpiarTestigosRRCN && limpiarTestigosRRCN ? '' : not empty objetoRcnAReemplazar.getParticulaTestigo2() ? objetoRcnAReemplazar.getParticulaTestigo2() : particula-sv}">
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
                                                   class="ani-normalgrisdiez" tabindex="68" size="30" maxlength="60" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   value="${not empty limpiarTestigosRRCN && limpiarTestigosRRCN ? '' : objetoRcnAReemplazar.getPrimerNombreTestigo2()}">
                                                   <!-- {not empty hTestigosRRCN && hTestigosRRCN ? '' : 'readonly="readonly"' } -->
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="nombre2Testigo2" type="text" id="nombre2Testigo2" 
                                                   class="ani-normalgrisdiez" tabindex="69" size="30" maxlength="60" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   value="${not empty limpiarTestigosRRCN && limpiarTestigosRRCN ? '' : not empty objetoRcnAReemplazar.getSegundoNombreTestigo2() ? objetoRcnAReemplazar.getSegundoNombreTestigo2() : ''}">
                                                   <!-- {not empty hTestigosRRCN && hTestigosRRCN ? '' : 'readonly="readonly"' } -->
                                        </td>
                                    </tr>
                                </table>
                            </div>
                        </div>
                        <div id="tabs-5">
                            <h2>Notas</h2>
                            <div id="subtabs">
                                <ul>
                                    <li><a href="#subtabs-1"><fmt:message key="notas.label.notas" bundle="${generalLang}"/></a></li>
                                    <c:if test="${not empty notasMotivosRRCN}"><li><a href="#subtabs-2"><fmt:message key="notas.label.motivos" bundle="${generalLang}"/></a></li></c:if>
                                    <c:if test="${not empty notasObligatoriasRRCN}"><li><a href="#subtabs-3"><fmt:message key="notas.label.obligatorias" bundle="${generalLang}"/></a></li></c:if>
                                    <c:if test="${not empty hNotasRRCN && hNotasRRCN}" var="a"><li><a href="#subtabs-4"><fmt:message key="notas.label.correccion" bundle="${generalLang}"/></a></li></c:if>
                                </ul>
                                <div id="subtabs-1">
                                    <h3><fmt:message key="notas.subtitulo.serial.reemplazado" bundle="${generalLang}"/></h3>
                                    <div class="divNotasScroll">
                                        <table class="tableNotas">
                                            <thead>
                                                <tr>
                                                    <th class="thHeader"><fmt:message key="notas.label.fecha" bundle="${generalLang}"/></th>
                                                    <th class="thHeader"><fmt:message key="notas.label.nota" bundle="${generalLang}"/></th>
                                                    <th class="thHeader"><fmt:message key="notas.label.descripcion" bundle="${generalLang}"/></th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                <c:forEach var="nota" items="${notasRRCN}">
                                                    <tr class="trData ani-normal">
                                                        <td><label><c:out value="${nota.getFechaDeRegistro()}"/></label></td>
                                                        <td><label><c:out value="${nota.getDescripcionNota()}"/></label></td>
                                                        <td><label><c:out value="${nota.getDescripcionUsuario()}"/></label></td>
                                                    </tr>
                                                </c:forEach>
                                            </tbody>
                                        </table>
                                    </div>
                                </div>
                                <c:if test="${not empty notasMotivosRRCN}">
                                    <div id="subtabs-2">
                                        <h3><fmt:message key="notas.subtitulo.descripcion.motivos" bundle="${generalLang}"/></h3>
                                        <div class="divNotasScroll">
                                            <table id="notasOpcionales" class="tableNotas">
                                                <thead>
                                                    <tr>
                                                        <th class="thHeader"><fmt:message key="notas.label.nota" bundle="${generalLang}"/></th>
                                                        <th class="thHeader"><fmt:message key="notas.label.descripcion" bundle="${generalLang}"/></th>
                                                    </tr>
                                                </thead>
                                                <tbody>
                                                    <c:forEach var="nota" items="${notasMotivosRRCN}" varStatus="rowCounter">
                                                        <tr class="trData ani-normal">
                                                            <td>
                                                                <label for="descrMotivo${nota.getCodNota()}"><c:out value="${nota.getDescripcionNota()}"/></label>
                                                                <input id="txtdescrMotivo${nota.getCodNota()}" name="txtdescrMotivo${nota.getCodNota()}" type="hidden" value="${nota.getDescripcionNota()}">
                                                            </td>
                                                            <td>
                                                                <input id="descrMotivo${nota.getCodNota()}" name="descrMotivo${nota.getCodNota()}" type="text" 
                                                                       class="ani-normalgrisdiez" size="30" maxlength="100" tabindex="70" 
                                                                       value="${nota.getDescripcionUsuario()}">
                                                            </td>
                                                        </tr>
                                                    </c:forEach>
                                                </tbody>
                                            </table>
                                        </div>
                                    </div>
                                </c:if>
                                <c:if test="${not empty notasObligatoriasRRCN}">
                                    <div id="subtabs-3">
                                        <h3><c:out value="${txtNotasObligatoriasRRCN}"/></h3>
                                        <div class="divNotasScroll">
                                            <table id="notasOpcionales" class="tableNotas">
                                                <thead>
                                                    <tr>
                                                        <th class="thHeader"><fmt:message key="notas.label.nota" bundle="${generalLang}"/></th>
                                                        <th class="thHeader"><fmt:message key="notas.label.descripcion" bundle="${generalLang}"/></th>
                                                    </tr>
                                                </thead>
                                                <tbody>
                                                    <c:forEach var="nota" items="${notasObligatoriasRRCN}" varStatus="rowCounter">
                                                        <tr class="trData ani-normal">
                                                            <td>
                                                                <label for="descrNotaObl${nota.getCodNota()}"><c:out value="${nota.getDescripcionNota()}"/></label>
                                                                <input id="txtdescrNotaObl${nota.getCodNota()}" name="txtdescrNotaObl${nota.getCodNota()}" type="hidden" value="${nota.getDescripcionNota()}">
                                                            </td>
                                                            <td>
                                                                <input id="descrNotaObl${nota.getCodNota()}" name="descrNotaObl${nota.getCodNota()}" type="text" 
                                                                       class="ani-normalgrisdiez" size="30" maxlength="100" tabindex="71" 
                                                                       value="${nota.getDescripcionUsuario()}">
                                                            </td>
                                                        </tr>
                                                    </c:forEach>
                                                </tbody>
                                            </table>
                                        </div>
                                    </div>
                                </c:if>
                                <c:if test="${not empty hNotasRRCN && hNotasRRCN}" var="a">
                                    <div id="subtabs-4">
                                        <h3><fmt:message key="notas.subtitulo.correccion" bundle="${generalLang}"/></h3>
                                        <div class="divNotasScroll">
                                            <table id="notasOpcionales" class="tableNotas">
                                                <thead>
                                                    <tr>
                                                        <th class="thHeader"><fmt:message key="notas.label.seleccione" bundle="${generalLang}"/></th>
                                                        <th class="thHeader"><fmt:message key="notas.label.nota" bundle="${generalLang}"/></th>
                                                        <th class="thHeader"><fmt:message key="notas.label.descripcion" bundle="${generalLang}"/></th>
                                                    </tr>
                                                </thead>
                                                <tbody>
                                                    <c:forEach var="nota" items="${notasOpcionalesRRCN}" varStatus="rowCounter">
                                                        <tr class="trData ani-normal">
                                                            <td>
                                                                <input id="nota${rowCounter.count}" name="nota${rowCounter.count}" 
                                                                       type="checkbox" tabindex="72" value="${nota.getCodNota()}"
                                                                       ${not empty nota.getDescripcionUsuario() ? 'checked' : ''}>
                                                            </td>
                                                            <td>
                                                                <label for="nota${rowCounter.count}"><c:out value="${nota.getDescripcionNota()}"/></label>
                                                                <input id="txtNota${rowCounter.count}" name="txtNota${rowCounter.count}" type="hidden" value="${nota.getDescripcionNota()}">
                                                            </td>
                                                            <td>
                                                                <input id="descrNota${rowCounter.count}" name="descrNota${rowCounter.count}" type="text" 
                                                                       class="ani-normalgrisdiez" size="30" maxlength="100" tabindex="73" 
                                                                       value="${nota.getDescripcionUsuario()}">
                                                            </td>
                                                        </tr>
                                                    </c:forEach>
                                                </tbody>
                                            </table>
                                        </div>
                                    </div>
                                </c:if>
                            </div>
                        </div>
                 <div id="tabs-6">
                            <input type="button" name="cont_grab" id="cont_grab" disabled="disabled"
				   value="<fmt:message key="exprcn.boton.continuar.grabar" bundle="${nacimientoLang}"/>" 
                                   accesskey="CN" tabindex="98" onclick="validarContinuarGrabacion('${sizeNota}');"
				   ${operacionRRCNV ne IMPRIMIR ? '': 'disabled="disabled"'} >
                             &nbsp;&nbsp;      
                             <br/>
                             <br/>
                                 <embed src="${nameFileExport}" width="70%" height="500px" style="display: block"
                                        type="application/pdf"/>

                        </div>

                    <hr>
                    <div>
                        <table class="standarSize noPaddingNoSpacing">
                            <tr>
                                <td>*</td>
                                <td class="ani-normal">
                                    <label for="nombreFuncionarioAutoriza">
                                        <fmt:message key="exprcn.label.autoriza.funcionario" bundle="${nacimientoLang}"/>
                                    </label>
                                </td>
                                <td class="tdBackGround">
                                    <input name="nombreFuncionarioAutoriza" id="nombreFuncionarioAutoriza" type="text" 
                                           class="ani-normalgrisdiez" tabindex="74" size="50" maxlength="60" 
                                           onkeypress="return !isNumberKey(event);"
                                           value="${objetoRcnAReemplazar.getNombreFuncionarioAutoriza()}">
                                </td>
                            </tr>
                        </table>
                    </div>
                    <hr>
                </form>
            </div>
        </div>
        <script type="text/javascript">
            if(document.getElementById('descrMotivo232')){
                document.getElementById('descrMotivo232').value = 'FOLIO',
                document.getElementById('descrMotivo232').setAttribute('readonly','readonly')
            }
            window.onbeforeunload = confirmExit;
            
            function mostrarMensaje() {
                if (${not empty mensajeRRcn}) {
                    if ((${not empty NAFSExiteRCN && NAFSExiteRCN})
                            && (${empty rRCNImprimirBorrador || !rRCNImprimirBorrador})) {
                        var x = confirm("${mensajeRRcn}".replace(/@@@@/g, "\n"));
                        
                        if (x) {
                            document.getElementById('validarNAFS').value = 'N';
                            document.getElementById('frmReemplazoRCN').submit();
                        }
                    } else if (<%= session.getAttribute("mensajeRRcn") != null && !session.getAttribute("mensajeRRcn").toString().contains("(/@@@@/") %>) {
                        alert("${mensajeRRcn}".replace(/@@@@/g, "\n"));
                    }
                }
            }
            
            function confirmExit() {
                <c:remove var="mensajeRRcn" scope="session" />
                <c:remove var="asignarNuip" scope="session" />
                <c:remove var="pedirParticula" scope="session" />
                <c:remove var="grabarParticula" scope="session" />
                <c:remove var="operacionRRCNV" scope="session" />
                <c:remove var="serialAreemplazarRCN" scope="session" />
                <c:remove var="fechaInscripcionRCN" scope="session" />
                <c:remove var="NAFSExiteRCN" scope="session" />
                }

                $(function () {
                    $("#horaNacimiento").tooltip();
                });
                if (localStorage.getItem('recargar') == true || localStorage.getItem('recargar') == 'true') {
                    document.getElementById('numDocNacimiento').value = '';
                  }
                localStorage.setItem('recargar', false);
            </script>
    </body>
</html>
<%
} else {
    response.sendRedirect("index.jsp");
}
%>
