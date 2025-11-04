<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@page contentType="text/html"%>
<%@page pageEncoding="iso-8859-1"%>
<%@page language="java" errorPage="" %>
<%@page import="co.gov.rnec.srcw.tools.security.AuditoriaANI"%>
<%@page import="co.gov.rnec.srcw.servlets.business.defuncion.TipoOperacionRCD"%>
<%@page import="java.util.logging.Logger"%>

<c:set var="language" value="${not empty sessionScope.language ? sessionScope.language : pageContext.request.locale}" scope="page" />
<fmt:setLocale value="${language}" />
<fmt:setBundle basename="co.gov.rnec.srcw.languages.Mensajes" var="generalLang"/>
<fmt:setBundle basename="co.gov.rnec.srcw.languages.MensajesDefuncion" var="defuncionLang"/>

<%--
Modificado: Modificar el formulario  para modificar las etiquetas de 
            juzgado y fecha sentencia por entidad y fecha de documento 
            respectivamente
Autor:      Leonardo Herrera Rojas
Fecha:      17-03-2015

Modiicado:  Incluir el campo para la descripción del documento 
            antecedente 
Autor:      Leonardo Herrera Rojas
Fecha:      18-03-2015

Modiicado:  Incluir el campo para la descripción del declarante 
            jurídico 
Autor:      Leonardo Herrera Rojas
Fecha:      18-03-2015

Modificado:  Eliminar el indicativo obligatorio al lado del campo horaDefuncion. 
Autor:      Leidy Rico
Fecha:      28/10/2016

Modificado: Se añadio el campo oculto: clickLibroVarios
Autor:      Jose Polo
Fecha:      02-03-2018

Modificacion:   Se modfica el contenedor del pdf de iframe a embed
                Se añaden las cabeceras y parametros csrf.
Autor:          Jose Polo
Fecha:          23/10/2018

Modificacion:   Se modifica el header como include desde el template
                "./DesignTemplates/headerTemplate.jsp" para mantener los 
                cambios globales.
Autor:          Sergio Portilla
Fecha:          12/02/2019
--%>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<% if (session.getAttribute("expRcd") != null) { %>

<c:set var="VALIDAR" value="<%=TipoOperacionRCD.validar.getOperacion()%>"/>
<c:set var="CONTINUAR" value="<%=TipoOperacionRCD.continuar.getOperacion()%>"/>
<c:set var="GUARDAR" value="<%=TipoOperacionRCD.guardar.getOperacion()%>"/>
<c:set var="IMPRIMIR" value="<%=TipoOperacionRCD.imprimir_borrador.getOperacion()%>"/>
<c:set var="CANCELAR" value="<%=TipoOperacionRCD.cancelar.getOperacion()%>"/>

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
        <script type="text/javascript" src="js/defuncion/rcd.js"></script>
        <link href="styles/jquery-ui-1.9.2.custom.min.css" rel="stylesheet" type="text/css">
        <link href="styles/styles_ani.css" rel="stylesheet" type="text/css">
        <link href="styles/form_styles.css" rel="stylesheet" type="text/css">
        <link href="styles/menu.css" rel="stylesheet" type="text/css">
    </head>
    <body onload="getHora();
            cargarExpRCD('${param.item}',
                    '${not empty expRcd && not empty expRcd.getPaisDefuncion() ? expRcd.getPaisDefuncion().getCodPais() : oficina.getPais().getCodPais()}',
                    '${not empty expRcd && not empty expRcd.getDeptoDefuncion() ? expRcd.getDeptoDefuncion().getCodDepto() : oficina.getDepto().getCodDepto()}',
                    '${not empty expRcd && not empty expRcd.getMpioDefuncion() ? expRcd.getMpioDefuncion().getCodMpio() : mpioOficina.getCodMpio()}',
                    '${not empty expRcd && not empty expRcd.getCorregDefuncion() ? expRcd.getCorregDefuncion().getIdCorreg() : ""}',
                    '${expRcd.getClaseDocIdentidadFallecido().getClaseDoc()}',
                    '${expRcd.getSexo().getCodSexo()}',
                    '${expRcd.getParticulaFallecido()}',
                    '${expRcd.getClaseDocIdentidadDenunciante().getClaseDoc()}',
                    '${expRcd.getParticulaDenunciante()}',
                    '${expRcd.getClaseDocIdentidadTestigo1().getClaseDoc()}',
                    '${expRcd.getParticulaTestigo1()}',
                    '${expRcd.getClaseDocIdentidadTestigo2().getClaseDoc()}',
                    '${expRcd.getParticulaTestigo2()}',                 
          ${empty docAntecedentes},
          ${not empty docTestigos},
          ${nafsEditable}, 
          ${not empty eRCDImprimirBorrador},
          ${not empty mostrarBorrador},
          '${expRcd.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico()}'
            );
            mostrarMensaje();
          validarOficinaOnLoad('DE','${param.item}','${param.modulo}');">
        <% Logger.getLogger("expedirregistrocivildefuncion.jsp").info("ExpedirRCD - " + session.getAttribute("login") + " -  Cargando Formulario"); %>
        <div class="container">
            <jsp:include page="DesignTemplates/headerTemplate.jsp" />
            <div class="content"> 
                <h1><fmt:message key="exprcd.titulo.titulo" bundle="${defuncionLang}"/></h1>
                <hr>
                <form action="validarcd" method="post" name="frmexprcd" id="frmexprcd" 
                      ${not empty eRCDImprimirBorrador ? '' : 'onSubmit="return validarGrabarRCD();"'} >
                    <div>
                        <p>
                            <input type="submit" name="continuar" id="continuar" 
                                   value="<fmt:message key="exprcd.boton.continuar" bundle="${defuncionLang}"/>" 
                                   accesskey="CN" tabindex="96"
                                   ${operacion eq CONTINUAR ? '': 'disabled="disabled"'} >

                            <input type="submit" name="guardar" id="guardar" 
                                   value="<fmt:message key="exprcd.boton.grabar" bundle="${defuncionLang}"/>" 
                                   accesskey="G" tabindex="97"
                                  ${operacion  eq GUARDAR ? '': 'disabled="disabled"'} > 

                            <input type="submit" name="imprimirBorradorBtn" id="imprimirBorradorBtn" 
                                   value="<fmt:message key="boton.imprimir.borrador" bundle="${generalLang}"/>" 
                                   accesskey="B" tabindex="98" 
                                   ${not empty eRCDImprimirBorrador ? '' : 'disabled="disabled"'}>

                            <input type="button" name="cancelar" id="cancelar"
                                   value="<fmt:message key="exprcd.boton.cancelar" bundle="${defuncionLang}"/>" 
                                   accesskey="C" tabindex="99" 
                                   ${not empty eRCDImprimirBorrador ? 'onclick="cancelarFrm(\'registrocivildefuncion\', \'cancelarTxtImp\');"' : 'onclick="cancelarFrm(\'registrocivildefuncion\', \'cancelarTxt\');"'}/>

                            <input type="hidden" name="modulo" id="modulo" value="${param.modulo}">
                            <input type="hidden" name="item" id="item" value="${param.item}">
                            <input type="hidden" name="fechaactual" id="fechaactual" value="${fechaactual}">
                            <input type="hidden" name="tipoDenunciante" id="tipoDenunciante" value="${sessionScope.expRcd.getTipoDeclarante()}">
                            <input type="hidden" name="operacion" id="operacion" value="${not empty eRCDImprimirBorrador ? eRCD_IP_val : 'CN'}">	
                            <input type="hidden" name="camposMostrar" id="camposMostrar" value="${bloques}">
                            <input type="hidden" name="listaNotas" id="listaNotas" value='${listaNotas}'>
                            <input type="hidden" name="listaNotasDesc" id="listaNotasDesc" value='${listaNotasDesc}'>
                            <input type="hidden" name="numNotas" id="numNotas" value="">
                            <input type="hidden" name="validacion" id="validacion" value="">
                            <input type="hidden" name="nafsEditable" id="nafsEditable" value="${nafsEditable}">
                            <input type="hidden" name="cancelarTxt" id="cancelarTxt" value="<fmt:message key="exprcd.alert.salida" bundle="${defuncionLang}"/>">
                            <input type="hidden" name="cancelarTxtImp" id="cancelarTxtImp" value="<fmt:message key="confirmacion.cancelar.rcx.impresion.borrador" bundle="${generalLang}"/>">
                            <input type="hidden" name="reconfirmar" id="reconfirmar" value="">
                            <input type="hidden" name="msgReconfirmar" id="msgReconfirmar" value="<fmt:message key="exprcd.val.error.reconfirmar" bundle="${defuncionLang}"/>">
                            <input type="hidden" name="msgReiniciar" id="msgReiniciar" value="<fmt:message key="exprcd.val.error.reiniciar" bundle="${defuncionLang}"/>">
                            <input type="hidden" name="msgHora" id="msgHora" value="<fmt:message key="exprcd.val.error.horadefuncioninvalida" bundle="${defuncionLang}"/>">
                            <input type="hidden" name="horaActual" id="horaActual" value="${horaActual}">
                            <input type="hidden" name="msgReconfirmarBorrador" id="msgReconfirmarBorrador" value="<fmt:message key="exprcd.val.error.reconfirmar.borrador" bundle="${defuncionLang}"/>">  
                            <input type="hidden" name="denunciantes" id="denunciantes" value='${denunciantes}'>                            
                            <input type="hidden" name="datoFechaMayor" id="datoFechaMayor" value="${datoFechaMayor}">
                            <input type="hidden" name="particulas" id="particulas" value='${listaParticulas}'>
                            <input type="hidden" name="clickLibroVarios" id="clickLibroVarios" value = "${clickLibroVarios}">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        </p>
                    </div>
                    <hr>
                    <div>
                        <h2><fmt:message key="exprcd.subtitulo.oficina" bundle="${defuncionLang}"/></h2>
                        <table border="0" cellpadding="0" cellspacing="0">
                            <tr>
                                <td class="ani-normal">
                                    <label for="tipoOficina"><fmt:message key="exprcd.label.oficina.clase" bundle="${defuncionLang}"/></label>
                                </td>
                                <td class="tdBackGround">
                                    <input name="tipoOficina" id="tipoOficina" type="text" class="ani-normalgrisdiez" tabindex="1" size="60" readonly="readonly" value="${sessionScope.oficina.getTipoOficina().getDescripcion()}">
                                </td>
                                <td>&nbsp;&nbsp;&nbsp;</td>
                                <td class="ani-normal">
                                    <label for="codOficina"><fmt:message key="exprcd.label.oficina.codigo" bundle="${defuncionLang}"/></label>
                                </td>
                                <td class="tdBackGround">
                                    <input name="codOficina" id="codOficina" type="text" class="ani-normalgrisdiez" tabindex="2" size="3" readonly="readonly" value="${sessionScope.oficina.getCodOficina()}">
                                    &nbsp;&nbsp;
                                    <input name="descrOficina" id="descrOficina" type="text" class="ani-normalgrisdiez" tabindex="3" size="60" readonly="readonly" value="${sessionScope.oficina.getDescripcion()}">
                                </td>
                            </tr>
                            <tr>
                                <td class="ani-normal">
                                    <label for="paisEntidad"><fmt:message key="exprcd.label.oficina.pais" bundle="${defuncionLang}"/></label>
                                </td>
                                <td class="tdBackGround">
                                    <input name="paisEntidad" id="paisEntidad" type="text" class="ani-normalgrisdiez" tabindex="4" size="60" readonly="readonly" value="${sessionScope.oficina.getPais().getDescripcion()}">
                                </td>
                                <td>&nbsp;</td>
                                <td class="ani-normal">
                                    <label for="departamentoEntidad"><fmt:message key="exprcd.label.oficina.dpto" bundle="${defuncionLang}"/></label>
                                </td>
                                <td class="tdBackGround">
                                    <input name="departamentoEntidad" id="departamentoEntidad" type="text" class="ani-normalgrisdiez" tabindex="5" size="60" readonly="readonly" value="${sessionScope.oficina.getDepto().getDescripcion()}">
                                </td>
                            </tr>
                            <tr>
                                <td class="ani-normal">
                                    <label for="municipioEntidad"><fmt:message key="exprcd.label.oficina.mpio" bundle="${defuncionLang}"/></label>
                                </td>
                                <td class="tdBackGround">
                                    <input name="municipioEntidad" id="municipioEntidad" type="text" class="ani-normalgrisdiez" tabindex="6" size="60" readonly="readonly" value="${sessionScope.mpioOficina.getDescripcion()}">
                                </td>
                                <td>&nbsp;</td>
                                <td>&nbsp;</td>
                                <td class="tdBackGround">&nbsp;</td>
                            </tr>
                        </table>
                    </div>
                    <hr>
                    <div id="tabs">
                        <ul>
                            <li><a href="#tabs-1"><fmt:message key="exprcd.tabs.defuncion" bundle="${defuncionLang}"/></a></li>
                            <li><a href="#tabs-2"><fmt:message key="exprcd.tabs.declarante" bundle="${defuncionLang}"/></a></li>
                            <li><a href="#tabs-3"><fmt:message key="exprcd.tabs.documento" bundle="${defuncionLang}"/></a></li>
                            <li><a href="#tabs-4"><fmt:message key="exprcd.tabs.notas" bundle="${defuncionLang}"/></a></li>
                            <li id="tab_title_5"><a href="#tabs-5"><fmt:message key="exprcd.tabs.preborrador" bundle="${defuncionLang}"/></a></li>
                        </ul>
                        <div id="tabs-1">
                            <input name="numDocFallecidoH" type="hidden" id="numDocFallecidoH" value="">
                            <input name="apellido1FallecidoH" type="hidden" id="apellido1FallecidoH" value="">
                            <input type="hidden" id="particulaFallecidoH" name="particulaFallecidoH" value="${expRcd.getParticulaFallecido()}">
                            <input name="sexoH" type="hidden" id="sexoH" value="${expRcd.getSexo().getCodSexo()}">
                            <input name="tipoDenuncianteJuridicoH" type="hidden" id="tipoDenuncianteJuridicoH" value="">
                            <input name="fecha" id="fecha" type="hidden" value="">
                            <div>
                                <h2><fmt:message key="exprcd.subtitulo.inscrito" bundle="${defuncionLang}"/></h2>
                                <table class="tableCDNAFS">
                                    <tr>
                                        <td></td>
                                        <td class="ani-normal td20">
                                            <label for="claseDocIFallecido"><fmt:message key="label.clasedoc" bundle="${generalLang}"/></label>
                                        </td>
                                        <td class="tdBackGround td35">
                                            <div id="div-claseDocIFallecido">
                                                <select name="claseDocIFallecido" id="claseDocIFallecido" class="ani-normalgrisdiez" disabled tabindex="7" >
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                                <input type="hidden" id="claseDocIFallecidoH" name="claseDocIFallecidoH" value="${expRcd.getClaseDocIdentidadFallecido().getClaseDoc()}">
                                            </div>
                                            <div id="img-claseDocIFallecido" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                        </td>
                                        <td>&nbsp;</td>
                                        <td class="ani-normal td20">
                                            <label for="numDocFallecido"><fmt:message key="label.numdoc" bundle="${generalLang}"/></label>
                                        </td>
                                        <td class="tdBackGround td25">
                                            <input name="numDocFallecido" type="text" id="numDocFallecido" 
                                                   class="soloNumeros ani-normalgrisdiez" maxlength="30" readonly="readonly" tabindex="8" 
                                                   value="${not empty expRcd ? expRcd.getNumDocIdentidadFallecido() : ""}">
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal"><label for="apellido1Fallecido"><fmt:message key="label.apellido1" bundle="${generalLang}"/></label></td>
                                        <td class="tdBackGround tdMedio">
                                            <input name="apellido1Fallecido" type="text" id="apellido1Fallecido" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="9" size="30" readonly="readonly" maxlength="60" 
                                                   value="${expRcd.getApellido1Fallecido()}">
                                            &nbsp;&nbsp;
                                            <div id="div-particulaFallecido" class="floatright">
                                                <select name="particulaFallecido" id="particulaFallecido" class="ani-normalgrisdiez" tabindex="12" disabled="disabled" onchange="document.getElementById('particulaFallecidoH').value = this.value;">
                                                    <option value=""><fmt:message key="cmb.particula" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                            <div id="img-particulaFallecido" class="floatright" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                            <p class="clearfloat"></p>
                                        </td>
                                        <td >&nbsp;</td>
                                        <td class="ani-normal">
                                            <label for="apellido2Fallecido"><fmt:message key="label.apellido2" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="apellido2Fallecido" type="text" id="apellido2Fallecido" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="10" readonly="readonly" size="30" maxlength="60" 
                                                   value="${expRcd.getApellido2Fallecido()}">
                                            <input name="apellido2FallecidoH" type="hidden" id="apellido2FallecidoH" value="">
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="nombre1Fallecido"><fmt:message key="label.nombre1" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="nombre1Fallecido" type="text" id="nombre1Fallecido" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="11" size="30" readonly="readonly" maxlength="60" 
                                                   value="${expRcd.getNombre1Fallecido()}">
                                            <input name="nombre1FallecidoH" type="hidden" id="nombre1FallecidoH" value="">
                                        </td>
                                        <td>&nbsp;</td>
                                        <td class="ani-normal">
                                            <label for="nombre2Fallecido"><fmt:message key="label.nombre2" bundle="${generalLang}"/></label>&nbsp;
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="nombre2Fallecido" type="text" id="nombre2Fallecido" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="12" size="30" readonly="readonly" maxlength="60" 
                                                   value="${expRcd.getNombre2Fallecido()}">
                                            <input name="nombre2FallecidoH" type="hidden" id="nombre2FallecidoH" value="">
                                        </td>
                                    </tr>
                                    <tr>
                                        <td></td>
                                        <td class="ani-normal"><label for="sexo"><fmt:message key="label.sexo" bundle="${generalLang}"/></label>&nbsp;</td>
                                        <td class="tdBackGround">
                                            <div id="div-sexo">
                                                <select name="sexo" id="sexo" class="ani-normalgrisdiez" tabindex="13" disabled="disabled">
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                        </td>
                                        <td>&nbsp;</td>
                                        <td>&nbsp;</td>
                                        <td class="tdBackGround">&nbsp;</td>
                                    </tr>
                                </table>
                            </div>
                            <hr>
                            <div>
                                <h2><fmt:message key="exprcd.subtitulo.defuncion" bundle="${defuncionLang}"/></h2>
                                <h3><fmt:message key="exprcd.subtitulo.lugdefuncion" bundle="${defuncionLang}"/></h3>
                                <table border="0" cellpadding="0" cellspacing="0">
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="paisDefuncion"><fmt:message key="exprcd.label.defuncion.pais" bundle="${defuncionLang}"/></label>&nbsp;
                                        </td>
                                        <td class="tdBackGround">
                                            <div id="divpaisDefuncion">
                                                <select name="paisDefuncion" id="paisDefuncion" class="ani-normalgrisdiez" tabindex="14" >
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                                <input name="paisDefuncionH" type="hidden" id="paisDefuncionH" value="">
                                            </div>
                                        </td>
                                        <td>&nbsp;*</td>
                                        <td class="ani-normal">
                                            <label for="departamentoDefuncion"><fmt:message key="exprcd.label.defuncion.dpto" bundle="${defuncionLang}"/></label>&nbsp;
                                        </td>
                                        <td class="tdBackGround">
                                            <div id="divdepartamentoDefuncion">
                                                <select name="departamentoDefuncion" id="departamentoDefuncion" class="ani-normalgrisdiez" tabindex="15" >
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                                <input name="departamentoDefuncionH" type="hidden" id="departamentoDefuncionH" value="">
                                            </div>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="municipioDefuncion"><fmt:message key="exprcd.label.defuncion.mpio" bundle="${defuncionLang}"/></label>&nbsp;
                                        </td>
                                        <td class="tdBackGround">
                                            <div id="divmunicipioDefuncion">
                                                <select name="municipioDefuncion" id="municipioDefuncion" class="ani-normalgrisdiez" tabindex="16" >
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                                <input name="municipioDefuncionH" type="hidden" id="municipioDefuncionH" value="">
                                            </div>
                                        </td>
                                        <td>&nbsp;</td>
                                        <td class="ani-normal">
                                            <label for="corregimientoDefuncion"><fmt:message key="exprcd.label.defuncion.correg" bundle="${defuncionLang}"/></label>&nbsp;
                                        </td>
                                        <td class="tdBackGround">
                                            <div id="divcorregimientoDefuncion">
                                                <select name="corregimientoDefuncion" id="corregimientoDefuncion" class="ani-normalgrisdiez" tabindex="17" >
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                                <input name="corregimientoDefuncionH" type="hidden" id="corregimientoDefuncionH" value="">
                                            </div>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="fechaDefuncion"><fmt:message key="exprcd.label.defuncion.fecha" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td class="tdBackGround tdMedio">
                                            <input name="fechaDefuncion" autocomplete="off"
                                                   type="text" id="fechaDefuncion" 
                                                   class="ani-normalgrisdiez datePicker" 
                                                   onKeyUp="this.value = formateafecha(this.value);" 
                                                   onBlur="validafecha(this.value, 'fechaDefuncion');
                                                           valFechaMenorActualA('', 'fechaDefuncion', 'tabs-1');" 
                                                   tabindex="18" size="12" maxlength="10" 
                                                   value="${fechaDefuncion}">
                                            <label>(dd/mm/aaaa)&nbsp;&nbsp;</label>
                                        </td>
                                        <td>&nbsp;</td>
                                        <td>
                                            <label for="horaDefuncion"><fmt:message key="exprcd.label.defuncion.hora" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="horaDefuncion" type="text" id="horaDefuncion" class="ani-normalgrisdiez hora" 
                                                   onKeyUp="this.value = formateaHora(this.value);"
                                                   onblur="validarFormatoHora(this.value, 'horaDefuncion');"
                                                   tabindex="19" size="7" maxlength="5" value="${horaDefuncion}"
                                                   title="Si no cuenta con el dato de la hora, este campo debe quedar vacío por lo tanto no es necesario digitar.">                                            
                                            <label>(hh:mm)&nbsp;&nbsp;</label>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="docAntecedente"><fmt:message key="exprcd.label.defuncion.doc" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <div id="div-docAntecedente">
                                                <select name="docAntecedente" id="docAntecedente" class="ani-normalgrisdiez" 
                                                        onchange="mostrarBloque('camposMostrar', this.value);
                                                                cargarNotas(this.value, 'table-notas');
                                                                cambioDocumentoPresentado();"
                                                        tabindex="24" disabled="disabled" >
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                    <c:choose>
                                                        <c:when test="${not empty docAntecedentes}">
                                                            <c:forEach var="docAnt" items="${docAntecedentes}">
                                                                <option value="${docAnt.getCodTipoDocAntecedente()}"
                                                                        ${not empty docAntecedente && docAntecedente eq docAnt.getCodTipoDocAntecedente() ? "selected='selected'": ""}>${docAnt.getDescripcion()}</option>
                                                            </c:forEach>
                                                        </c:when>
                                                    </c:choose>
                                                </select>
                                                <input type="hidden" id="docAntecedenteH" name="docAntecedenteH" value="${docAntecedente}">    
                                            </div>
                                            <div id="img-docAntecedente" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                        </td>
                                        <td>&nbsp;</td>
                                        <td>&nbsp;</td>
                                        <td class="tdBackGround">&nbsp;</td>
                                    </tr>
                                    <tr>
                                        <td>&nbsp;</td>
                                        <td class="ani-normal">
                                            <label for="descAntecedente"><fmt:message key="exprcd.label.defuncion.descdoc" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="descAntecedente" type="text" id="descAntecedente" 
                                                   class="ani-normalgrisdiez" 
                                                   tabindex="25" size="30" maxlength="100" 
                                                   value="${descAntecedenteSesion}" onKeyUp="contarCaracteresNotasExpedir();"> 
                                        </td>                                      
                                        <td>&nbsp;</td>
                                        <td>&nbsp;</td>
                                        <td class="tdBackGround">&nbsp;</td>
                                    </tr>

                                </table>
                            </div>
                        </div>
                        <div id="tabs-2">
                            <h2><fmt:message key="exprcd.subtitulo.declarante" bundle="${defuncionLang}"/></h2>
                            <div id="juridico">
                                <table class="tableDocId">
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal td45">
                                            <label for="tipoDenuncianteJuridico"><fmt:message key="exprcd.label.declarante.tipojuridio" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td class="tdBackGround td50">
                                            <div id="div-tipoDenuncianteJuridico" class="floatleft">
                                                <select name="tipoDenuncianteJuridico" id="tipoDenuncianteJuridico" class="ani-normalgrisdiez" tabindex="25" >
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                            </div>
                                            <div id="img-tipoDenuncianteJuridico" class="floatleft" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                            <p class="clearfloat"></p>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>&nbsp;</td>
                                        <td class="ani-normal td45">
                                            <label for="descDeclarante"><fmt:message key="rercd.label.desdeclarante" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td class="tdBackGround td50">
                                            <input name="descDeclarante" type="text" id="descDeclarante" 
                                                   class="ani-normalgrisdiez" 
                                                   tabindex="25" size="30" maxlength="100" 
                                                   value="${descDeclaranteSesion}" 
                                                   onKeyUp="contarCaracteresNotasExpedir();">
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <div id="natural">
                                <table class="tableCDNAFS">
                                    <tr>
                                        <td></td>
                                        <td class="ani-normal td20">
                                            <label for="claseDocDenunciante"><fmt:message key="label.clasedoc" bundle="${generalLang}"/></label>
                                        </td>
                                        <td class="tdBackGround td35">
                                            <div id="div-claseDocDenunciante">
                                                <select name="claseDocDenunciante" id="claseDocDenunciante" class="ani-normalgrisdiez" disabled tabindex="26" >
                                                    <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                </select>
                                                <input type="hidden" id="claseDocDenuncianteH" name="claseDocDenuncianteH" value="${expRcd.getClaseDocIdentidadDenunciante().getClaseDoc()}">
                                            </div>
                                            <div id="img-claseDocDenunciante" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                        </td>
                                        <td>&nbsp;</td>
                                        <td class="ani-normal td20">
                                            <label for="numDocDenunciante"><fmt:message key="label.numdoc" bundle="${generalLang}"/></label>
                                        </td>
                                        <td class="tdBackGround td25">
                                            <input name="numDocDenunciante" type="text" id="numDocDenunciante" 
                                                   class="ani-normalgrisdiez soloNumeros" readonly maxlength="30" tabindex="27" 
                                                   value="${expRcd.getNumDocIdentidadDenunciante()}">
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="apellido1Denunciante"><fmt:message key="label.apellido1" bundle="${generalLang}"/></label>
                                        </td>
                                        <td class="tdBackGround tdMedio">
                                            <input name="apellido1Denunciante" type="text" id="apellido1Denunciante" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="28" size="30" maxlength="60" 
                                                   value="${expRcd.getApellido1Denunciante()}">
                                            &nbsp;&nbsp;
                                            <div id="div-particulaDenunciante" class="floatright">
                                                <select name="particulaDenunciante" id="particulaDenunciante" class="ani-normalgrisdiez" tabindex="37">
                                                    <option value=""><fmt:message key="cmb.particula" bundle="${generalLang}"/></option>
                                                </select>
                                                <input name="particulaDenuncianteH" type="hidden" id="particulaDenuncianteH" value="">
                                            </div>
                                            <div id="img-particulaDenunciante" class="floatright" style="display: none">
                                                <img src="images/ajax-loader.gif" alt="Cargando">
                                            </div>
                                            <p class="clearfloat"></p>
                                        </td>
                                        <td>&nbsp;</td>
                                        <td class="ani-normal">
                                            <label for="apellido2Denunciante"><fmt:message key="label.apellido2" bundle="${generalLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="apellido2Denunciante" type="text" id="apellido2Denunciante" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="29" size="30" maxlength="60" 
                                                   value="${expRcd.getApellido2Denunciante()}">
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="nombre1Denunciante"><fmt:message key="label.nombre1" bundle="${generalLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="nombre1Denunciante" type="text" id="nombre1Denunciante" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="30" size="30" maxlength="60" 
                                                   value="${expRcd.getNombre1Denunciante()}">
                                        </td>
                                        <td>&nbsp;</td>
                                        <td class="ani-normal">
                                            <label for="nombre2Denunciante"><fmt:message key="label.nombre2" bundle="${generalLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="nombre2Denunciante" type="text" id="nombre2Denunciante" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="31" size="30" maxlength="60" 
                                                   value="${expRcd.getNombre2Denunciante()}">
                                            &nbsp;
                                        </td>
                                    </tr>
                                </table>
                            </div>
                        </div>
                        <div id="tabs-3">
                            <input type="hidden" name="docPresentadoTxt" id="docPresentadoTxt" value="<fmt:message key="exprcd.error.documento.antecendente" bundle="${defuncionLang}"/>">
                            <h2 id="titulo-doc-presentado"></h2>
                            <div id="div-autoJudicial" style="display: none;">
                                <table border="0" cellpadding="0" cellspacing="0">
                                    <tr>
                                        <td>*</td>
                                        <td width="200" class="ani-normal">
                                            <label for="nombreInspector"><fmt:message key="exprcd.label.inspector.nombre" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="nombreInspector" id="nombreInspector" type="text" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="54" size="50" maxlength="60"
                                                   value="${expRcd.getNombresInspector()}">
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="cargoInspector"><fmt:message key="exprcd.label.inspector.cargo" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="cargoInspector" id="cargoInspector" type="text" 
                                                   class="ani-normalgrisdiez" 
                                                   tabindex="55" size="30" maxlength="30"
                                                   value="${expRcd.getCargoInspector()}">
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <div id="div-sentenciaJudicial" style="display: none;">
                                <table border="0" cellpadding="0" cellspacing="0">
                                    <tr>
                                        <td>*</td>
                                        <td width="200" class="ani-normal">
                                            <label for="juzgado"><fmt:message key="exprcd.label.sentencia.entidad" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="juzgado" id="juzgado" type="text" class="ani-normalgrisdiez" tabindex="56" size="50" maxlength="60"
                                                    value="${expRcd.getJuzgado()}">
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="fechaSentencia"><fmt:message key="exprcd.label.documento.fecha" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="fechaSentencia" id="fechaSentencia" type="text" 
                                                   class="ani-normalgrisdiez datePicker" 
                                                   onKeyUp="this.value = formateafecha(this.value);" 
                                                   onBlur="validafecha(this.value, 'fechaSentencia');
                                                           valFechaMenorActualA('', 'fechaSentencia', 'tabs-3');" 
                                                   tabindex="57" size="12" maxlength="10"
                                                   value="${fechaSentencia}">
                                            <label>(dd/mm/aaaa)</label>
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <div id="div-certificado" style="display: none;">
                                <table border="0" cellpadding="0" cellspacing="0">
                                    <tr>
                                        <td>*</td>
                                        <td width="200" class="ani-normal">
                                            <label for="numCertificadoDefuncion"><fmt:message key="exprcd.label.certificado.numero" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="numCertificadoDefuncion" type="text" id="numCertificadoDefuncion" 
                                                   class="ani-normalgrisdiez" tabindex="60" size="20" maxlength="20" value="${expRcd.getNumCertificadoDefuncion()}">
                                            &nbsp;
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <hr>
                            <div id="div-funcionario" style="display: none;">
                                <table border="0" cellpadding="0" cellspacing="0">
                                    <tr>
                                        <td>*</td>
                                        <td width="200" class="ani-normal">
                                            <label for="nombreFuncionario"><fmt:message key="exprcd.label.funcionario.nombre" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="nombreFuncionario" type="text" id="nombreFuncionario" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   tabindex="61" size="50" maxlength="60"
                                                   value="${expRcd.getNombresFuncionario()}">
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="cargoFuncionario"><fmt:message key="exprcd.label.funcionario.cargo" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="cargoFuncionario" id="cargoFuncionario" 
                                                   type="text" class="ani-normalgrisdiez" 
                                                   tabindex="62" size="30" maxlength="30"
                                                   value="${expRcd.getCargoFuncionario()}">
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <div id="div-testigos" >
                                <hr><br>
                                <div id="div-testigo-1">
                                    <h3><fmt:message key="exprcd.subtitulo.testigouno" bundle="${defuncionLang}"/></h3>
                                    <table class="tableCDNAFS">
                                        <tr>
                                            <td></td>
                                            <td class="ani-normal td20">
                                                <label for="claseDocTestigo1"><fmt:message key="label.clasedoc" bundle="${generalLang}"/></label>
                                            </td>
                                            <td class="tdBackGround td35">
                                                <div id="div-claseDocTestigo1">
                                                    <select name="claseDocTestigo1" id="claseDocTestigo1" class="ani-normalgrisdiez" disabled tabindex="41" >
                                                        <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                    </select>
                                                    <input type="hidden" id="claseDocTestigo1H" name="claseDocTestigo1H" value="${expRcd.getClaseDocIdentidadTestigo1().getClaseDoc()}">
                                                </div>
                                                <div id="img-claseDocTestigo1" style="display: none">
                                                    <img src="images/ajax-loader.gif" alt="Cargando">
                                                </div>
                                            </td>
                                            <td>&nbsp;&nbsp;</td>
                                            <td class="ani-normal td20">
                                                <label for="numDocTestigo1"><fmt:message key="label.numdoc" bundle="${generalLang}"/></label>
                                            </td>
                                            <td class="tdBackGround td25">
                                                <input name="numDocTestigo1" type="text" id="numDocTestigo1" class="ani-normalgrisdiez soloNumeros" readonly maxlength="10" tabindex="42" value="${expRcd.getNumDocIdentidadTestigo1()}">
                                            </td>
                                        </tr>
                                        <tr>
                                            <td>*</td>
                                            <td class="ani-normal">
                                                <label for="apellido1Testigo1"><fmt:message key="label.apellido1" bundle="${generalLang}"/></label>
                                            </td>
                                            <td class="tdBackGround tdMedio">
                                                <input name="apellido1Testigo1" type="text" id="apellido1Testigo1" 
                                                       class="ani-normalgrisdiez" 
                                                       onkeypress="return !isNumberKey(event);"
                                                       tabindex="43" size="30" maxlength="60" 
                                                       value="${expRcd.getApellido1Testigo1()}">
                                                &nbsp;&nbsp;
                                                <div id="div-particulaTestigo1" class="floatright">
                                                    <select name="particulaTestigo1" id="particulaTestigo1" class="ani-normalgrisdiez" tabindex="44">
                                                        <option value=""><fmt:message key="cmb.particula" bundle="${generalLang}"/></option>
                                                    </select>
                                                    <input name="particulaTestigo1H" type="hidden" id="particulaTestigo1H" value="">
                                                </div>
                                                <div id="img-particulaTestigo1" class="floatright" style="display: none">
                                                    <img src="images/ajax-loader.gif" alt="Cargando">
                                                </div>
                                                <p class="clearfloat"></p>
                                            </td>
                                            <td>&nbsp;</td>
                                            <td class="ani-normal">
                                                <label for="apellido2Testigo1"><fmt:message key="label.apellido2" bundle="${generalLang}"/></label>
                                            </td>
                                            <td class="tdBackGround">
                                                <input name="apellido2Testigo1" type="text" id="apellido2Testigo1" 
                                                       class="ani-normalgrisdiez" 
                                                       onkeypress="return !isNumberKey(event);"
                                                       tabindex="45" size="30" maxlength="60" 
                                                       value="${expRcd.getApellido2Testigo1()}">
                                                &nbsp;
                                            </td>
                                        </tr>
                                        <tr>
                                            <td>*</td>
                                            <td class="ani-normal">
                                                <label for="nombre1Testigo1"><fmt:message key="label.nombre1" bundle="${generalLang}"/></label>
                                            </td>
                                            <td class="tdBackGround">
                                                <input name="nombre1Testigo1" type="text" id="nombre1Testigo1" 
                                                       class="ani-normalgrisdiez" 
                                                       onkeypress="return !isNumberKey(event);"
                                                       tabindex="46" size="30" maxlength="60" 
                                                       value="${expRcd.getNombre1Testigo1()}">
                                            </td>
                                            <td>&nbsp;</td>
                                            <td class="ani-normal">
                                                <label for="nombre2Testigo1"><fmt:message key="label.nombre2" bundle="${generalLang}"/></label>
                                            </td>
                                            <td class="tdBackGround">
                                                <input name="nombre2Testigo1" type="text" id="nombre2Testigo1" 
                                                       class="ani-normalgrisdiez" 
                                                       onkeypress="return !isNumberKey(event);"
                                                       tabindex="47" size="30" maxlength="60" 
                                                       value="${expRcd.getNombre2Testigo1()}">
                                            </td>
                                        </tr>
                                    </table>
                                </div>
                                <hr><br>
                                <div id="div-testigo-2">
                                    <h3><fmt:message key="exprcd.subtitulo.testigodos" bundle="${defuncionLang}"/></h3>
                                    <table class="tableCDNAFS">
                                        <tr>
                                            <td></td>
                                            <td class="ani-normal td20">
                                                <label for="claseDocTestigo2"><fmt:message key="label.clasedoc" bundle="${generalLang}"/></label>
                                            </td>
                                            <td class="tdBackGround td35">
                                                <div id="div-claseDocTestigo2">
                                                    <select name="claseDocTestigo2" id="claseDocTestigo2" class="ani-normalgrisdiez" disabled tabindex="48" >
                                                        <option value=""><fmt:message key="cmb.contenidobase" bundle="${generalLang}"/></option>
                                                    </select>
                                                    <input type="hidden" id="claseDocTestigo2H" name="claseDocTestigo2H" value="${expRcd.getClaseDocIdentidadTestigo2().getClaseDoc()}">
                                                </div>
                                                <div id="img-claseDocTestigo2" style="display: none">
                                                    <img src="images/ajax-loader.gif" alt="Cargando">
                                                </div>
                                            </td>
                                            <td>&nbsp;&nbsp;</td>
                                            <td class="ani-normal td20">
                                                <label for="numDocTestigo2"><fmt:message key="label.numdoc" bundle="${generalLang}"/></label>
                                            </td>
                                            <td width="180" class="tdBackGround td25">
                                                <input name="numDocTestigo2" type="text" id="numDocTestigo2" class="ani-normalgrisdiez soloNumeros" readonly maxlength="10" tabindex="49" value="${expRcd.getNumDocIdentidadTestigo2()}">
                                            </td>
                                        </tr>
                                        <tr>
                                            <td>*</td>
                                            <td class="ani-normal">
                                                <label for="apellido1Testigo2"><fmt:message key="label.apellido1" bundle="${generalLang}"/></label>
                                            </td>
                                            <td class="tdBackGround tdMedio">
                                                <input name="apellido1Testigo2" type="text" id="apellido1Testigo2" 
                                                       class="ani-normalgrisdiez" 
                                                       onkeypress="return !isNumberKey(event);"
                                                       tabindex="50" size="30" maxlength="60" 
                                                       value="${expRcd.getApellido1Testigo2()}">
                                                &nbsp;&nbsp;
                                                <div id="div-particulaTestigo2" class="floatright">
                                                    <select name="particulaTestigo2" id="particulaTestigo2" class="ani-normalgrisdiez" tabindex="51">
                                                        <option value=""><fmt:message key="cmb.particula" bundle="${generalLang}"/></option>
                                                    </select>
                                                    <input name="particulaTestigo2H" type="hidden" id="particulaTestigo2H" value="">
                                                </div>
                                                <div id="img-particulaTestigo2" class="floatright" style="display: none">
                                                    <img src="images/ajax-loader.gif" alt="Cargando">
                                                </div>
                                                <p class="clearfloat"></p>
                                            </td>
                                            <td>&nbsp;</td>
                                            <td class="ani-normal">
                                                <label for="apellido2Testigo2"><fmt:message key="label.apellido2" bundle="${generalLang}"/></label>
                                            </td>
                                            <td class="tdBackGround">
                                                <input name="apellido2Testigo2" type="text" id="apellido2Testigo2" 
                                                       class="ani-normalgrisdiez" 
                                                       onkeypress="return !isNumberKey(event);"
                                                       tabindex="51" size="30" maxlength="60" 
                                                       value="${expRcd.getApellido2Testigo2()}">
                                            </td>
                                        </tr>
                                        <tr>
                                            <td>*</td>
                                            <td class="ani-normal">
                                                <label for="nombre1Testigo2"><fmt:message key="label.nombre1" bundle="${generalLang}"/></label>
                                            </td>
                                            <td class="tdBackGround">
                                                <input name="nombre1Testigo2" type="text" id="nombre1Testigo2" 
                                                       class="ani-normalgrisdiez" 
                                                       onkeypress="return !isNumberKey(event);"
                                                       tabindex="52" size="30" maxlength="60" 
                                                       value="${expRcd.getNombre1Testigo2()}">
                                            </td>
                                            <td>&nbsp;</td>
                                            <td class="ani-normal">
                                                <label for="apellido2Testigo2"><fmt:message key="label.nombre2" bundle="${generalLang}"/></label>
                                            </td>
                                            <td class="tdBackGround">
                                                <input name="nombre2Testigo2" type="text" id="nombre2Testigo2" 
                                                       class="ani-normalgrisdiez" 
                                                       onkeypress="return !isNumberKey(event);"
                                                       tabindex="53" size="30" maxlength="60" 
                                                       value="${expRcd.getNombre2Testigo2()}">
                                            </td>
                                        </tr>
                                    </table>
                                </div>
                            </div>
                        </div>
                        <div id="tabs-4">
                            <h2><fmt:message key="exprcd.subtitulo.notas" bundle="${defuncionLang}"/></h2>
                            <table id="table-notas" class="tableNotas">
                                <thead>
                                    <tr>
                                        <th class="thHeader"><fmt:message key="exprcd.label.notas.seleccione" bundle="${defuncionLang}"/></th>
                                        <th class="thHeader"><fmt:message key="exprcd.label.notas.nota" bundle="${defuncionLang}"/></th>
                                        <th class="thHeader"><fmt:message key="exprcd.label.notas.descripcion" bundle="${defuncionLang}"/></th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr>
                                        <td colspan="3"></td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>
                        <div id="tabs-5">
                            <input type="button" name="continuarGrabar" id="continuarGrabar" style="display: block"
                            value="<fmt:message key="exprcd.boton.continuar.grabar" bundle="${defuncionLang}"/>" 
                            accesskey="CN" tabindex="98" onclick="validarContinuarGrabacionRcd('${sizeNota}');"
                             ${operacion ne IMPRIMIR ? '': 'disabled="disabled"'}>
                             &nbsp;&nbsp; 
                            <embed src="${nameFileExport}" width="80%" height="700px" style="display: block" type="application/pdf"/>
                        </div>            
                    </div>
                    <hr>
                    <div>
                        <table border="0" cellpadding="0" cellspacing="0">
                            <tr>
                                <td>*</td>
                                <td class="ani-normal">
                                    <label for="nombreFuncionarioAutoriza"><fmt:message key="exprcd.label.autoriza.funcionario" bundle="${defuncionLang}"/></label>
                                </td>
                                <td class="tdBackGround">
                                    <input name="nombreFuncionarioAutoriza" id="nombreFuncionarioAutoriza" type="text" 
                                           class="ani-normalgrisdiez" 
                                           onkeypress="return !isNumberKey(event);"
                                           tabindex="63" size="50" maxlength="60" 
                                           value="${expRcd.getNombresFuncionarioAutoriza()}">
                                </td>
                            </tr>
                            <tr>
                                <td></td>
                                <td>
                                    <label for="fechaInscripcion"><fmt:message key="exprcd.label.fechainscripcion" bundle="${defuncionLang}"/></label>
                                </td>
                                <td class="tdBackGround">
                                    <div id="dfchins">
                                        <input name="fechaInscripcion" id="fechaInscripcion" type="text" 
                                               class="rightText ani-normalgrisdiez" tabindex="64" 
                                               onKeyUp="this.value = formateafecha(this.value);" 
                                               size="12" maxlength="10" readonly="readonly" 
                                               value="${fechaactual}"> (dd/mm/aaaa)
                                    </div>
                                </td>
                            </tr>
                            <tr id="tdOfiAuorizaD" style="display: none">
                                <td></td>
                                <td>
                                    <label for="oficinaAutorizaD"><fmt:message key="exprcd.label.oficina.autoriza" bundle="${defuncionLang}"/></label>
                                </td>
                                <td class="tdBackGround">
                                    <div id="dfchins">
                                        <input name="oficinaAutorizaD" id="oficinaAutoriza" type="text" 
                                               class="rightText ani-normalgrisdiez" tabindex="71" 
                                               size="3" maxlength="10" readonly="readonly" value="${codOficinaAutorizaD}" >
                                         <input name="desOficinaAutorizaD" id="oficinaAutoriza" type="text" 
                                               class="rightText ani-normalgrisdiez" tabindex="71" 
                                               size="70" maxlength="10" readonly="readonly" value="${desOficinaAutrizaD}" >
                                    </div>
                                </td>
                            </tr>
                        </table>
                      </div>
                      <hr>
                      
                </form>
            </div>
            <!-- end .container -->
        </div>

        <script type="text/javascript">
            function mostrarMensaje() {
                if ('${mensajeExpRCD}' !== '') {
                    alert('${mensajeExpRCD}');
                }
                if (${not empty mensajeDobleInscripcion}) {
                    alert('${mensajeDobleInscripcion}');         
                }
            }
            
            <c:if test="not empty eRCDImprimirBorrador" var="a" scope="session">
            $('input[type=text]').attr('readOnly', 'readOnly');
            $("input[type=checkbox]").attr("disabled", "disabled");
            $('select').attr('disabled', 'disabled');
            </c:if>
                
  $(function() {
    $("#horaDefuncion").tooltip();
  });
        </script>

        <c:remove var="mensajeExpRCD" scope="session"/>
        <c:remove var="expRcd" scope="session" />
        <c:remove var="fechaDefuncion" scope="session" />
        <c:remove var="horaDefuncion" scope="session" />
        <c:remove var="fechaactual" scope="session" />
        <c:remove var="mensajeRespuesta" scope="session" />
        <c:remove var="notas" scope="session" />
        <c:remove var="bloques" scope="session" />
        <c:remove var="nafsEditable" scope="session" />
        <c:remove var="eRCDImprimirBorrador" scope="session" />
        <c:remove var="eRCD_IP_val" scope="session" />
        <c:remove var="mensajeDobleInscripcion" scope="session"/>
    </body>
</html>
<%
    } else {
        response.sendRedirect("index.jsp");
    }
%>