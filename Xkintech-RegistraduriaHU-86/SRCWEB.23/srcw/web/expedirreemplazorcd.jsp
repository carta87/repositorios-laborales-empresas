<%@page import="co.gov.rnec.srcw.config.PropertyGetter"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@page contentType="text/html"%>
<%@page pageEncoding="iso-8859-1"%>
<%@page language="java" errorPage="" %>
<%@page import="co.gov.rnec.srcw.tools.security.AuditoriaANI"%>

<c:set var="language" value="${not empty sessionScope.language ? sessionScope.language : pageContext.request.locale}" scope="page" />
<fmt:setLocale value="${language}" />
<fmt:setBundle basename="co.gov.rnec.srcw.languages.Mensajes" />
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
    
Modificado: Se habilitan para edición los campos del inscrito, denunciante y testigos.
Autor:      Leonardo Reyes
Fecha:      01-06-2015

Modificado:  Eliminar el indicativo obligatorio al lado del campo horaDefuncion. 
Autor:      Leidy Rico
Fecha:      28/10/2016


Modificacion:   Se añaden las cabeceras y parametros csrf.
Autor:          Jose Polo
Fecha:          23/10/2018

Modificacion:   Se modifica el header como include desde el template
                "./DesignTemplates/headerTemplate.jsp" para mantener los 
                cambios globales.
Autor:          Sergio Portilla
Fecha:          12/02/2019
--%>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html lang="${language}">
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=iso-8859-1">
        <meta http-equiv="pragma" content="no-cache">
        <meta http-equiv="cache-control" content="no-cache">
        <meta http-equiv="expires" content="0">
        <meta name="_csrf" content="${_csrf.token}"/>
        <meta name="_csrf_header" content="${_csrf.headerName}"/>
        <title><fmt:message key="srcw.titulo" /></title>
        <script type="text/javascript" src="js/jquery-1.8.3.min.js"></script>
        <script type="text/javascript" src="js/jquery-ui-1.9.2.custom.min.js"></script>
        <script type="text/javascript" src="js/general/general.js"></script>
        <script type="text/javascript" src="js/general/frmvalidaciones.js"></script>
        <script type="text/javascript" src="js/general/fechas.js"></script>
        <script type="text/javascript" src="js/logistica/generalLogistica.js"></script>
        <script type="text/javascript" src="js/defuncion/rcd.js"></script>
        <script type="text/javascript" src="js/logistica/localidad.js"></script>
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
    <body onLoad="getHora();
                cargarExpReRCD('${param.item}',
                        '${param.instancia == "rcd" ? registro.getClaseDocIdentidadFallecido().getClaseDoc() : registro.getClaseDocIdentidadFallecido()}',
                        '${param.instancia == "rcd" ? registro.getParticulaFallecido(): 0}',
                        '${param.instancia == "rcd" ? registro.getSexo().getCodSexo(): registro.getSexo()}',
                        '${param.instancia == "rcd" ? registro.getClaseDocIdentidadDenunciante().getClaseDoc() : registro.getClaseDocIdentidadDenunciante()}',
                        '${param.instancia == "rcd" ? registro.getParticulaDenunciante(): 0}',
                        '${param.instancia == "rcd" ? registro.getClaseDocIdentidadTestigo1().getClaseDoc() : registro.getClaseDocIdentidadTestigo1()}',
                        '${param.instancia == "rcd" ? registro.getParticulaTestigo1(): 0}',
                        '${param.instancia == "rcd" ? registro.getClaseDocIdentidadTestigo2().getClaseDoc() : registro.getClaseDocIdentidadTestigo2()}',
                        '${param.instancia == "rcd" ? registro.getParticulaTestigo2(): 0}',
                        '${param.instancia == "rcd" ? registro.getPaisDefuncion().getCodPais() : registro.getPaisDefuncion()}',
                        '${param.instancia == "rcd" ? registro.getDeptoDefuncion().getCodDepto() : registro.getDeptoDefuncion()}',
                        '${param.instancia == "rcd" ? registro.getMpioDefuncion().getCodMpio() : registro.getMpioDefuncion()}',
                        '${param.instancia == "rcd" ? registro.getCorregDefuncion().getIdCorreg(): registro.getCorregDefuncion()}',
                        '${param.instancia == "rcd" ? registro.getNombresInspector() : ""}',
                        '${param.instancia == "rcd" ? registro.getCargoInspector() : ""}',
                        '${param.motivos}',
                        '${param.antecedente}',
                        '${param.instancia == "rcd" ? registro.getNotas() != null ? registro.getNotas() : "" : ""}',
                        '${param.instancia == "rcd" ? registro.getJuzgado() : ""}',
                        '${param.instancia == "rcd" ? registro.getFechaSentencia() : ""}',
                        '${registro.getNumCertificadoDefuncion()}',
                        '${param.instancia == "rcd" ? registro.getDocAntecedente().getCodTipoDocAntecedente(): "00"}',
                        '${registro.getTipoDeclarante()}',
                        '${param.instancia == "rcd" ? registro.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() : registro.getTipoDeclaranteJuridico()}',
                        ${not empty rRCDImprimirBorrador},
                        '${param.cadenaclasedoc}',
                        '${param.cadenadescclasedoc}'
                        );
                tipodeclaranteReRCD('${registro.getTipoDeclarante()}');
                validarParametros('${param.item}');
          ">
            <div class="container">
            <jsp:include page="DesignTemplates/headerTemplate.jsp" />
            <div class="content"> 
                <h1><fmt:message key="rercd.label.titulo" bundle="${defuncionLang}"/></h1>
                <hr>
                <form action="ReemplazoRCD" method="post" name="expedirrcd"  id="expedirrcd"  
                      ${not empty rRCDImprimirBorrador ? '' : 'onSubmit="return validarExpReRCD();"'} >
                    <div>
                        <p>
                            <input ame="guardar" id="guardar" 
                                   value="<fmt:message key="rd.expedirrd.boton.guardar" bundle="${defuncionLang}"/>" 
                                   accesskey="G" 
                                   ${not empty rRCDImprimirBorrador ? 'type="button"' : 'type="submit"'}
                                   ${not empty rRCDImprimirBorrador ? 'disabled="disabled"' : ''}>
                             
                            <input type="submit" name="imprimirBorradorBtn" id="imprimirBorradorBtn" 
                                   value="<fmt:message key="boton.imprimir.borrador"/>" 
                                   accesskey="B" tabindex="98" 
                                   ${not empty rRCDImprimirBorrador ? '' : 'disabled="disabled"'}>
                            
                            <input type="button" name="cancelar" id="cancelar" 
                                   value="<fmt:message key="rd.expedirrd.boton.cancelar" bundle="${defuncionLang}"/>" 
                                   accesskey="C"  onclick="cancelarFrm('index', 'msgCancelar');">
                            
                            <input type="hidden" name="modulo" id="modulo" value="${param.modulo}">
                            <input type="hidden" name="item" id="item" value="${param.item}">
                            <input type="hidden" name="fechaactual" id="fechaactual" value="${sessionScope.fechaactual}">
                            <input type="hidden" name="claseent" id="claseent" value="${sessionScope.oficina.getTipoOficina().tipoOficina}">
                            <input type="hidden" name="operacion" id="operacion" value="${not empty rRCDImprimirBorrador ? operacionRRCDV: 'G'}">
                            <input type="hidden" name="msgCancelar" id="msgCancelar" value="<fmt:message key="rercd.label.msgcancelar" bundle="${defuncionLang}"/>">
                            <input type="hidden" name="validacion" id="validacion" value="">
                            <input type="hidden" name="camposMostrar" id="camposMostrar" value='${param.camposMostrar}'>
                            <input type="hidden" name="listaNotas" id="listaNotas" value='${param.listaNotasRe}'>
                            <input type="hidden" name="sinInformacion" id="sinInformacion" value='${sinInformacionRRCD}'>
                            <input type="hidden" name="msgClsSI" id="msgClsSI" value="<fmt:message key="clasedoc.sin.testigo"/>">
                            <input type="hidden" name="clases" id="clases" value='${validarClasesRRCD}'>
                            <input type="hidden" name="reconfirmar" id="reconfirmar" value="${reconfirmarRRCD}">
                            <input type="hidden" name="msgReconfirmar" id="msgReconfirmar" value="<fmt:message key="rercd.val.reconfirmar" bundle="${defuncionLang}"/>">
                            <input type="hidden" name="cadenaClaseDoc" id="cadenaClaseDoc" value="">
                            <input type="hidden" name="cadenaDescClaseDoc" id="cadenaDescClaseDoc" value="">
                            <input type="hidden" name="validarNumDocClaseMax" id="validarNumDocClaseMax" value="">
                            <!-- Otros canpos requeridos por la aplicacion -->
                            <input type="hidden" name="motivos" id="motivos" value='${param.motivos}'>
                            <input type="hidden" name="antecedente" id="antecedente" value='${param.antecedente}'>
                            <input type="hidden" name="descAntecedenteNota" id="antecedente" value='${param.descAntecedenteNota}'>
                            <input type="hidden" name="instancia" id="instancia" value='${param.instancia}'>
                            <input type="hidden" name="inconsistenciaNombresInscrito" id="inconsistenciaNombresInscrito" value='0'>
                            <input type="hidden" name="inconsistenciaNombresDenunciante" id="inconsistenciaNombresDenunciante" value='0'>
                            <input type="hidden" name="inconsistenciaNombresTestigo1" id="inconsistenciaNombresTestigo1" value='0'>
                            <input type="hidden" name="inconsistenciaNombresTestigo2" id="inconsistenciaNombresTestigo2" value='0'>
                            <input type="hidden" name="inconsistenciaSexo" id="inconsistenciaSexo" value='0'>
                            <input name="fechaReporte" type="hidden"  id="fechaReporte" value="${sessionScope.fechaActual}"> 
                            <input type="hidden" name="dat" id="dat" value="<%= PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_ANTECEDENTE_TESTIGOS") %>"> 
                            <input type="hidden" name="cst" id="cst" value="<%= PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_SIN_TESTIGO") %>"> 
                            <input type="hidden" name="inconsistenciasR" id="inconsistenciasR" value="${not empty param.inconsistenciasR ? inconsistenciasR : ''}">
                            <input type="hidden" name="formatAntecNotas" id="formatAntecNotas" value='${antecedenteRRCD} - ${descAntecedenteNotaRRCD}; '>
                            <input type="hidden" name="strMotivosRRCD" id="strMotivosRRCD" value='${strMotivosRRCD} '>
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        </p>
                    </div>
                    <br class="clearfloat">
                    <hr>
                    <div id="tabs">
                        <ul>
                            <li><a href="#tabs-1"><fmt:message key="rercd.label.entidadactual" bundle="${defuncionLang}"/></a></li>
                            <li><a href="#tabs-2"><fmt:message key="rercd.label.datos.registro" bundle="${defuncionLang}"/></a></li>
                            <li><a href="#tabs-3"><fmt:message key="label.inscrito"/></a></li>
                            <li><a href="#tabs-4"><fmt:message key="label.declarante"/></a></li>
                            <li><a href="#tabs-5"><fmt:message key="label.testigos"/></a></li>
                            <li><a href="#tabs-6"><fmt:message key="notas.label.notas"/></a></li>
                        </ul>
                        <div id="tabs-1">
                            <table class="td100 noPaddingNoSpacing">
                                <tr>
                                    <td>
                                        <table width="730" border="0" cellpadding="0" cellspacing="0">
                                            <tr>
                                                <td colspan="4" class="ani-normal">
                                                    <h2><fmt:message key="rercd.label.entidadactual" bundle="${defuncionLang}"/></h2>
                                                    <hr>
                                                </td>
                                            </tr>
                                            <tr>
                                                <td width="168" class="ani-normal"><label for="entidadActual"><fmt:message key="rercd.label.entidadactual" bundle="${defuncionLang}"/></label></td>
                                                <td width="289" bgcolor="#EEEEEE">
                                                    <input name="entidadActual" type="text" class="ani-normalgrisdiez" id="entidadActual" size="50" maxlength="60" value="${sessionScope.oficina.getDescripcion()}"  readonly="readonly">
                                                </td>
                                                <td width="60" bgcolor="#EEEEEE" class="ani-normal"><label for="codigoEntidadActual"><fmt:message key="rercd.label.codentidadactual" bundle="${defuncionLang}"/></label></td>
                                                <td width="213" bgcolor="#EEEEEE">
                                                    <input name="codigoEntidadActual" type="text" id="codigoEntidadActual" class="ani-normalgrisdiez"  size="10" maxlength="3" value="${sessionScope.oficina.getCodOficina()}" readonly="readonly">
                                                </td>
                                            </tr>
                                            <tr>
                                                <td width="168" class="ani-normal"><label for="paisEntidadActual"><fmt:message key="rercd.label.paisentidadactual" bundle="${defuncionLang}"/></label></td>
                                                <td colspan="3" bgcolor="#EEEEEE">
                                                    <input name="paisEntidadActual" type="text" id="paisEntidadActual" class="ani-normalgrisdiez"  size="40" maxlength="3" value="${sessionScope.oficina.getPais().getDescripcion()}" readonly="readonly">
                                                </td>
                                            </tr>
                                            <tr>
                                                <td class="ani-normal"><label for="deptoEntidadActual"><fmt:message key="rercd.label.deptoentidadactual" bundle="${defuncionLang}"/></label></td>
                                                <td colspan="3" bgcolor="#EEEEEE">
                                                    <input name="deptoEntidadActual" type="text" id="deptoEntidadActual" class="ani-normalgrisdiez" size="40" maxlength="3" value="${sessionScope.oficina.getDepto().getDescripcion()}" readonly="readonly">
                                                </td>
                                            </tr>
                                            <tr>
                                                <td class="ani-normal"><label for="mpioEntidadActual"><fmt:message key="rercd.label.mpioentidadactual" bundle="${defuncionLang}"/></label></td>
                                                <td colspan="3" bgcolor="#EEEEEE">
                                                    <input name="mpioEntidadActual" type="text" id="mpioEntidadActual" class="ani-normalgrisdiez"  size="40" maxlength="3" value="${sessionScope.mpioOficina.getDescripcion()}" readonly="readonly">

                                                </td>
                                            </tr>
                                        </table>
                                    </td>
                                    <td>
                                        <div id="divErrorScroll" class="divErrorScroll" style="display: none;">
                                            <b><fmt:message key="inconsistencias.registro.original"/></b>
                                            <table class="noPaddingNoSpacing">
                                                <tr>
                                                    <td class="tdBackGround ani-listError">
                                                        <p id="inconsRO"></p>
                                                    </td>
                                                </tr>
                                            </table>
                                        </div>
                                    </td>
                                </tr>
                            </table>
                        </div>
                        <div id="tabs-2">
                            <div id="div-lugarDefuncion">
                                <table width="886">
                                    <tr>
                                        <td colspan="4">
                                            <h2><fmt:message key="rercd.label.datos.registro" bundle="${defuncionLang}"/></h2>
                                            <hr>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td width="196" class="ani-normal"><label>* <fmt:message key="rercd.label.serial" bundle="${defuncionLang}"/></label></td>
                                        <td width="224" bgcolor="#EEEEEE"><input name="serial" type="text" id="serial" class="ani-normalgrisdiez"  maxlength="10" value="${param.serial}" readonly="readOnly"></td>
                                        <td width="196" class="ani-normal"><label>* <fmt:message key="rercd.label.fechains" bundle="${defuncionLang}"/></label></td>
                                        <td width="250" bgcolor="#EEEEEE">
                                            <input name="fechaInscripcion" type="text" class="ani-normalgrisdiez datePicker" id="fechaInscripcion" 
                                                   size="10"  maxlength="10" value="${sessionScope.fechaActual}" readonly="readOnly"  
                                                   onKeyUp="this.value = formateafecha(this.value);" 
                                                   onBlur="validafecha(this.value, 'fechaInscripcion');
                                                           valFechaMenorActualA('def', 'fechaInscripcion', 'tabs-2');
                                                           validarFechaInscripcion('fechaInscripcion');" onfocus="fechaEditable(this);">(dd/mm/aaaa)
                                            <input name="fechaInscripcionOri" type="hidden"  id="fechaInscripcionOri"  value="${param.fechaInscripcion}" > 
                                        </td>
                                    </tr>
                                </table>
                                <br>
                                <table border="0" cellpadding="0" cellspacing="0">
                                    <tr>
                                    <tr>
                                        <td colspan="6">
                                            <h2>
                                                <fmt:message key="rercd.label.lugdef" bundle="${defuncionLang}"/>
                                            </h2>
                                            <hr>
                                        </td>
                                    </tr>
                                    <td>*</td>
                                    <td class="ani-normal">
                                        <label for="paisDefuncion"><fmt:message key="exprcd.label.defuncion.pais" bundle="${defuncionLang}"/></label>&nbsp;
                                    </td>
                                    <td class="tdBackGround">
                                        <div id="divpaisDefuncion">
                                            <select name="paisDefuncion" id="paisDefuncion" class="ani-normalgrisdiez" disabled="disabled" >
                                                <option value=""></option>
                                            </select>

                                        </div>
                                        <input name="paisDefuncionH" type="hidden" id="paisDefuncionH" value="">
                                    </td>
                                    <td>&nbsp;*</td>
                                    <td class="ani-normal">
                                        <label for="departamentoDefuncion"><fmt:message key="exprcd.label.defuncion.dpto" bundle="${defuncionLang}"/></label>&nbsp;
                                    </td>
                                    <td class="tdBackGround">
                                        <div id="divdepartamentoDefuncion">
                                            <select name="departamentoDefuncion" id="departamentoDefuncion" class="ani-normalgrisdiez" disabled="disabled" >
                                                <option value=""></option>
                                            </select>

                                        </div>
                                        <input name="departamentoDefuncionH" type="hidden" id="departamentoDefuncionH" value="">
                                    </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="municipioDefuncion"><fmt:message key="exprcd.label.defuncion.mpio" bundle="${defuncionLang}"/></label>&nbsp;
                                        </td>
                                        <td class="tdBackGround">
                                            <div id="divmunicipioDefuncion">
                                                <select name="municipioDefuncion" id="municipioDefuncion" class="ani-normalgrisdiez" disabled="disabled">
                                                    <option value=""></option>
                                                </select>

                                            </div>
                                            <input name="municipioDefuncionH" type="hidden" id="municipioDefuncionH" value="">
                                        </td>
                                        <td>&nbsp;</td>
                                        <td class="ani-normal">
                                            <label for="corregimientoDefuncion"><fmt:message key="exprcd.label.defuncion.correg" bundle="${defuncionLang}"/></label>&nbsp;
                                        </td>
                                        <td class="tdBackGround">
                                            <div id="divcorregimientoDefuncion">
                                                <select name="corregimientoDefuncion" id="corregimientoDefuncion" class="ani-normalgrisdiez" disabled="disabled" >
                                                    <option value=""></option>
                                                </select>

                                            </div>
                                            <input name="corregimientoDefuncionH" type="hidden" id="corregimientoDefuncionH" value="">
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="fechaDefuncion"><fmt:message key="exprcd.label.defuncion.fecha" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td class="tdBackGround tdMedio">
                                            <input name="fechaDefuncion" type="text" id="fechaDefuncion" class="ani-normalgrisdiez datePicker" 
                                                   onKeyUp="this.value = formateafecha(this.value);" 
                                                   onBlur="validafecha(this.value, 'fechaDefuncion');validarFechasReRCD(1);validarFechaSentencia('fechaDefuncion');validarFechaInscripcion('fechaDefuncion');"
                                                   onfocus="fechaEditable(this);" size="12" maxlength="10" value="${fechaDefuncionRRCD}" readonly="readonly">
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
                                                   size="7" maxlength="5" 
                                                   value="${horaDefuncionRRCD}" onblur="validarFechasReRCD(1);" readonly="readonly"
                                                   title="Si no cuenta con el dato de la hora, este campo debe quedar vacío por lo tanto no es necesario digitar.">
                                            <label>(hh:mm)&nbsp;&nbsp;</label>
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <br>
                            <div id="div-antecedente" >
                                <table border="0" cellpadding="0" width="550" cellspacing="0">
                                    <tr>
                                        <td colspan="3">
                                            <h2>
                                                ${param.textoAntecedente}
                                            </h2>
                                            <hr>
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <div id="div-autoJudicial" style="display: none" >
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
                                                   size="50" maxlength="60" readonly="readonly">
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
                                                   size="30" maxlength="30" readonly="readonly">
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <br>            
                            <div id="div-sentenciaJudicial" style="display: none" >
                                <table border="0" cellpadding="0" cellspacing="0">
                                    <tr>
                                        <td>*</td>
                                        <td width="200" class="ani-normal">
                                            <label for="juzgado"><fmt:message key="exprcd.label.sentencia.entidad" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="juzgado" id="juzgado" type="text" class="ani-normalgrisdiez" 
                                                   size="50" maxlength="60" readonly="readonly">
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="fechaSentencia"><fmt:message key="exprcd.label.documento.fecha" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="fechaSentencia" id="fechaSentencia" type="text" class="ani-normalgrisdiez datePicker" 
                                                   onKeyUp="this.value = formateafecha(this.value);" 
                                                   onBlur="validafecha(this.value, 'fechaSentencia');
                                                           valFechaMenorActualA('def', 'fechaSentencia', 'tabs-2');
                                                           validarFechaSentencia('fechaSentencia');" 
                                                   size="12" maxlength="10" readonly="readonly" onfocus="fechaEditable(this);">
                                            <label>(dd/mm/aaaa)</label>
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <br>
                            <div id="div-certificado" style="display: none" >
                                <table border="0" cellpadding="0" cellspacing="0">
                                    
                                    <tr>
                                        <td>*</td>
                                        <td width="200" class="ani-normal">
                                            <label for="numCertificadoDefuncion"><fmt:message key="rercd.label.numcer" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="numCertificadoDefuncion" type="text" id="numCertificadoDefuncion" 
                                                   class="ani-normalgrisdiez" 
                                                   size="20" maxlength="20" readonly="readonly">
                                            &nbsp;
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <br>
                            <div id="div-funcionario">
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
                                                   size="50" maxlength="60" 
                                                   value="${not empty registro ? registro.getNombresFuncionario() : ""}" 
                                                   readonly="readonly">
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td class="ani-normal">
                                            <label for="cargoFuncionario"><fmt:message key="exprcd.label.funcionario.cargo" bundle="${defuncionLang}" /></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="cargoFuncionario" id="cargoFuncionario" type="text" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   size="30" maxlength="30" 
                                                   value="${not empty registro ? registro.getCargoFuncionario() : ""}" 
                                                   readonly="readonly">
                                        </td>
                                    </tr>
                                </table>
                            </div>
                            <br>
                            <div id="div-autoriza">
                                <table border="0" cellpadding="0" cellspacing="0">
                                    <tr>
                                        <td colspan="3">
                                            <h2>
                                                <fmt:message key="rercd.label.autoriza" bundle="${defuncionLang}"/>
                                            </h2>
                                            <hr>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td>*</td>
                                        <td width="200" class="ani-normal">
                                            <label for="nombresFuncionarioAutoriza"><fmt:message key="exprcd.label.funcionario.nombre" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td class="tdBackGround">
                                            <input name="nombresFuncionarioAutoriza" type="text" id="nombresFuncionarioAutoriza" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   size="50" maxlength="60" 
                                                   value="${sessionScope.oficina.getFuncionarioResponsable()}">
                                        </td>
                                    </tr>
                                </table>
                            </div>        
                        </div>
                        <div id="tabs-3">
                            <div id="div-inscrito">
                                <table width="886">
                                    <tr>
                                        <td colspan="6">
                                            <h2>
                                                <fmt:message key="label.inscrito"/>
                                            </h2>
                                            <hr>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td width="168" class="ani-normal"><label>* <fmt:message key="label.clasedoc" /></label></td>
                                        <td width="192" bgcolor="#EEEEEE">
                                            <select name="claseDocIdentidadFallecido" id="claseDocIdentidadFallecido"
                                                    onchange="getInformacionCiudadano('${param.item}', 'informacionCiudadano', 'Fallecido', 'I');">
                                                <option value=""><fmt:message key="cmb.contenidobase"/></option>
                                            </select>
                                            <input name="claseDocIdentidadFallecidoO" type="hidden"  id="claseDocIdentidadFallecidoO"   >                     
                                        </td>
                                        <td width="69" class="ani-normal">&nbsp;</td>
                                        <td width="48">&nbsp;</td>
                                        <td width="209" class="ani-normal"><label>* <fmt:message key="label.numdoc"/></label></td>
                                        <td width="172" bgcolor="#EEEEEE">
                                            <input name="numDocIdentidadFallecido" type="text" id="numDocIdentidadFallecido" 
                                                   class="ani-normalgrisdiez"  maxlength="30" 
                                                   value="${not empty registro ? registro.getNumDocIdentidadFallecido() : ""}" 
                                                   onblur="getInformacionCiudadano('${param.item}', 'informacionCiudadano', 'Fallecido', 'I');" 
                                                   onkeypress="return soloNumeros(this, event)">
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><label>* <fmt:message key="label.apellido1"/></label></td>
                                        <td bgcolor="#EEEEEE">
                                            <input name="apellido1Fallecido" type="text" id="apellido1Fallecido" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   maxlength="60" value="${not empty registro ? registro.getApellido1Fallecido() : ""}" 
                                                   >
                                            <input name="apellido1FallecidoO" type="hidden" id="apellido1FallecidoO" value="${not empty registro ? registro.getApellido1Fallecido() : ""}" > 
                                        </td>
                                        <td class="ani-normal"><fmt:message key="cmb.particula"/></td>
                                        <td>
                                            <select name="particulaFallecido" id="particulaFallecido">
                                            </select>
                                            <input name="particulaFallecidoO" type="hidden"  id="particulaFallecidoO"  value="" > 
                                        </td>
                                        <td class="ani-normal"><label><fmt:message key="label.apellido2"/></label></td>
                                        <td bgcolor="#EEEEEE">
                                            <span class="ani-normal">
                                                <input name="apellido2Fallecido" type="text" id="apellido2Fallecido" 
                                                       class="ani-normalgrisdiez" 
                                                       onkeypress="return !isNumberKey(event);"
                                                       maxlength="60" value="${not empty registro ? registro.getApellido2Fallecido() : ""}" 
                                                       >
                                            </span>
                                            <input name="apellido2FallecidoO" type="hidden" id="apellido2FallecidoO" value="${not empty registro ? registro.getApellido2Fallecido() : ""}" > 
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><label>* <fmt:message key="label.nombre1"/></label></td>
                                        <td bgcolor="#EEEEEE">
                                            <span class="ani-normal">
                                                <input name="nombre1Fallecido" type="text" id="nombre1Fallecido" 
                                                       class="ani-normalgrisdiez" 
                                                       onkeypress="return !isNumberKey(event);"
                                                       maxlength="60" 
                                                       value="${not empty registro ? registro.getNombre1Fallecido() : ""}" 
                                                       >
                                                <input name="nombre1FallecidoO" type="hidden" id="nombre1FallecidoO" value="${not empty registro ? registro.getNombre1Fallecido() : ""}" >     
                                            </span>
                                        </td>
                                        <td class="ani-normal">&nbsp;</td>
                                        <td>&nbsp;</td>
                                        <td class="ani-normal"><label><fmt:message key="label.nombre2"/></label></td>
                                        <td bgcolor="#EEEEEE">
                                            <span class="ani-normal">
                                                <input name="nombre2Fallecido" type="text" id="nombre2Fallecido" 
                                                       class="ani-normalgrisdiez" 
                                                       onkeypress="return !isNumberKey(event);"
                                                       maxlength="60" 
                                                       value="${not empty registro ? registro.getNombre2Fallecido() : ""}" 
                                                       >
                                                <input name="nombre2FallecidoO" type="hidden" id="nombre2FallecidoO" value="${not empty registro ? registro.getNombre2Fallecido() : ""}" > 
                                            </span>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><label>* <fmt:message key="label.sexo"/></label></td>
                                        <td bgcolor="#EEEEEE">
                                            <div id="div-sexo" >
                                                <select name="sexo" id="sexo">
                                                </select>
                                            </div>    
                                            <input name="sexoO" type="hidden"  id="sexoO"   > 
                                        </td>
                                        <td class="ani-normal">&nbsp;</td>
                                        <td>&nbsp;</td>
                                        <td class="ani-normal">&nbsp;</td>
                                        <td bgcolor="#EEEEEE">&nbsp;</td>
                                    </tr>
                                </table>
                            </div>
                        </div>
                        <div id="tabs-4">                
                            <div id="div-denunciante">
                                <table width="886">
                                    <tr>
                                        <td colspan="6">
                                            <h2>
                                                <fmt:message key="label.declarante"/>
                                            </h2>
                                            <hr>
                                        </td>
                                    </tr>
                                </table>
                                <div id="juridico">
                                    <table width="886">  
                                        <tr>
                                            <td width="168" class="ani-normal"><label>* <fmt:message key="label.tipo.declarante"/></label></td>
                                            <td width="192" bgcolor="#EEEEEE">
                                                <select name="tipoDeclarante" id="tipoDeclarante" 
                                                        onchange="tipodeclaranteReRCD(this.options[this.selectedIndex].value)">
                                                    <option value=""><fmt:message key="cmb.contenidobase"/></option>
                                                    <option value="N"><fmt:message key="cmb.declarante.label.natural"/></option>
                                                    <option value="J"><fmt:message key="cmb.declarante.label.juridico"/></option>
                                                </select>
                                                <input name="tipoDeclaranteO" type="hidden"  id="tipoDeclaranteO" value="${not empty registro ? registro.getTipoDeclarante() : ""}">                        
                                            </td>
                                            <td width="69" class="ani-normal">&nbsp;</td>
                                            <td width="48">&nbsp;</td>
                                            <td width="209" class="ani-normal"><label>* <fmt:message key="exprcd.label.declarante.tipojuridio" bundle="${defuncionLang}"/></label></td>
                                            <td width="172" bgcolor="#EEEEEE">
                                                <select name="tipoDeclaranteJuridico" id="tipoDeclaranteJuridico" class="ani-normalgrisdiez">
                                                    <option value=""><fmt:message key="cmb.contenidobase"/></option>
                                                    <c:choose>
                                                        <c:when test="${not empty declarantesJuridicosRRCD}">
                                                            <c:forEach var="decl" items="${declarantesJuridicosRRCD}">
                                                                <option value="${decl.getCodTipoDeclaranteJuridico()}"
                                                                        ${decl.getCodTipoDeclaranteJuridico() == declaranteJuridicoRRCD and not empty declaranteJuridicoRRCD? 'selected="selected"' : ''}>${decl.getDescripcion()}</option>
                                                            </c:forEach>
                                                        </c:when>
                                                    </c:choose>
                                                </select>
                                                <input name="tipoDeclaranteJuridicoO" type="hidden" id="tipoDeclaranteJuridicoO" 
                                                       value="${not empty registro ? param.instancia == "rcd" ? registro.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico() : registro.getTipoDeclaranteJuridico() : ""}">
                                            </td>
                                            <td width="10">&nbsp;</td>
                                            <td width="200" class="ani-normal"><label> <fmt:message key="rercd.label.desdeclarante" bundle="${defuncionLang}"/></label></td>
                                            <td width="170" bgcolor="#EEEEEE">
                                                <input name="descDeclarante" type="text" id="descDeclarante" 
                                                       class="ani-normalgrisdiez" 
                                                       maxlength="100"
                                                       onKeyUp="contarCaracteresNotasRemplazo();">
                                            </td>
                                        </tr>
                                    </table>
                                </div>
                                <br>
                                <div id="natural">            
                                    <table width="886">            
                                        <tr>
                                            <td  colspan="6" class="ani-normal"><h2><fmt:message key="cmb.declarante.label.natural"/></h2><hr></td>
                                        </tr>
                                        <tr>
                                            <td width="168" class="ani-normal"><label>* <fmt:message key="label.clasedoc"/></label></td>
                                            <td width="192" bgcolor="#EEEEEE">
                                                <select name="claseDocIdentidadDenunciante" id="claseDocIdentidadDenunciante" 
                                                        onchange="getInformacionCiudadano('${param.item}', 'informacionCiudadano', 'Denunciante', 'D');">
                                                    <option value=""><fmt:message key="cmb.contenidobase"/></option>
                                                </select>
                                                <input name="claseDocIdentidadDenuncianteO" type="hidden"  id="claseDocIdentidadDenuncianteO"   >                        
                                            </td>
                                            <td width="69" class="ani-normal">&nbsp;</td>
                                            <td width="48">&nbsp;</td>
                                            <td width="209" class="ani-normal"><label>* <fmt:message key="label.numdoc"/></label></td>
                                            <td width="172" bgcolor="#EEEEEE">
                                                <input name="numDocIdentidadDenunciante" type="text" id="numDocIdentidadDenunciante" 
                                                       class="ani-normalgrisdiez"  maxlength="30" value="${not empty registro ? registro.getNumDocIdentidadDenunciante() : ""}" 
                                                       onblur="getInformacionCiudadano('${param.item}', 'informacionCiudadano', 'Denunciante', 'D');" 
                                                       onkeypress="return soloNumeros(this, event)" numberonly="true">
                                            </td>
                                        </tr>
                                        <tr>
                                            <td class="ani-normal"><label>* <fmt:message key="label.apellido1"/></label></td>
                                            <td bgcolor="#EEEEEE">
                                                <input name="apellido1Denunciante" type="text" id="apellido1Denunciante" 
                                                       class="ani-normalgrisdiez" 
                                                       onkeypress="return !isNumberKey(event);"
                                                       maxlength="60" 
                                                       value="${not empty registro ? registro.getApellido1Denunciante() : ""}" 
                                                       >
                                                <input name="apellido1DenuncianteO" type="hidden"  id="apellido1DenuncianteO"  value="${not empty registro ? registro.getApellido1Denunciante() : ""}" > 
                                            </td>
                                            <td class="ani-normal"><fmt:message key="cmb.particula"/></td>
                                            <td>
                                                <select name="particulaDenunciante" id="particulaDenunciante" disabled="disabled">
                                                </select>
                                                <input name="particulaDenuncianteO" type="hidden"  id="particulaDenuncianteO"  value="" > 
                                            </td>
                                            <td class="ani-normal"><label><fmt:message key="label.apellido2"/></label></td>
                                            <td bgcolor="#EEEEEE">
                                                <span class="ani-normal">
                                                    <input name="apellido2Denunciante" type="text" id="apellido2Denunciante" 
                                                           class="ani-normalgrisdiez" 
                                                           onkeypress="return !isNumberKey(event);"
                                                           maxlength="60" value="${not empty registro ? registro.getApellido2Denunciante() : ""}" 
                                                           >
                                                </span>
                                                <input name="apellido2DenuncianteO" type="hidden" id="apellido2DenuncianteO" value="${not empty registro ? registro.getApellido2Denunciante() : ""}" > 
                                            </td>
                                        </tr>
                                        <tr>
                                            <td class="ani-normal"><label>* <fmt:message key="label.nombre1"/></label>							</td>
                                            <td bgcolor="#EEEEEE">
                                                <span class="ani-normal">
                                                    <input name="nombre1Denunciante" type="text" id="nombre1Denunciante" 
                                                           class="ani-normalgrisdiez" 
                                                           onkeypress="return !isNumberKey(event);"
                                                           maxlength="60" value="${not empty registro ? registro.getNombre1Denunciante() : ""}" 
                                                           >
                                                </span>
                                                <input name="nombre1DenuncianteO" type="hidden" id="nombre1DenuncianteO" value="${not empty registro ? registro.getNombre1Denunciante() : ""}" > 
                                            </td>
                                            <td class="ani-normal">&nbsp;</td>
                                            <td>&nbsp;</td>
                                            <td class="ani-normal"><label><fmt:message key="label.nombre2"/></label></td>
                                            <td bgcolor="#EEEEEE">
                                                <span class="ani-normal">
                                                    <input name="nombre2Denunciante" type="text" id="nombre2Denunciante" 
                                                           class="ani-normalgrisdiez" 
                                                           onkeypress="return !isNumberKey(event);"
                                                           maxlength="60" 
                                                           value="${not empty registro ? registro.getNombre2Denunciante() : ""}" 
                                                           >
                                                </span>
                                                <input name="nombre2DenuncianteO" type="hidden" id="nombre2DenuncianteO" value="${not empty registro ? registro.getNombre2Denunciante() : ""}" > 
                                            </td>
                                        </tr>
                                    </table>
                                </div>
                            </div>
                        </div>
                        
                        <div id="tabs-5">
                            <div id="div-testigos">
                                <table width="886">
                                    <tr>
                                        <td colspan="6">
                                            <h2>
                                                <fmt:message key="rercd.label.testigo1" bundle="${defuncionLang}"/>
                                            </h2>
                                            <hr>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td width="168" class="ani-normal"><label>* <fmt:message key="label.clasedoc"/></label></td>
                                        <td width="192" bgcolor="#EEEEEE">
                                            <select name="claseDocIdentidadT1" id="claseDocIdentidadT1"
                                                    onchange="claseDocTestigoOnChange(this.value, 1);getInformacionCiudadano('${param.item}', 'informacionCiudadano', 'T1', 'T');">
                                                <option value=""><fmt:message key="cmb.contenidobase"/></option>
                                            </select>
                                            <input name="claseDocIdentidadT1O" type="hidden" id="claseDocIdentidadT1O" 
                                                   value="${param.instancia == "rcd" ? registro.getClaseDocIdentidadTestigo1().getClaseDoc() : registro.getClaseDocIdentidadTestigo1()}">
                                            <input name="cdT1O" type="hidden" id="cdT1O" 
                                                   value="${param.instancia == "rcd" ? registro.getClaseDocIdentidadTestigo1().getClaseDoc() : registro.getClaseDocIdentidadTestigo1()}">
                                        </td>
                                        <td width="69" class="ani-normal">&nbsp;</td>
                                        <td width="48">&nbsp;</td>
                                        <td width="209" class="ani-normal"><label>* <fmt:message key="label.numdoc"/></label></td>
                                        <td width="172" bgcolor="#EEEEEE">
                                            <input name="numDocIdentidadT1" type="text" id="numDocIdentidadT1" class="ani-normalgrisdiez"  
                                                   maxlength="30" value="${not empty registro ? registro.getNumDocIdentidadTestigo1() : ""}" 
                                                   onblur="getInformacionCiudadano('${param.item}', 'informacionCiudadano', 'T1','T');" 
                                                   onkeypress="return soloNumeros(this, event)" numberonly="true">
                                            <input name="numDocIdentidadT1O" type="hidden" id="numDocIdentidadT1O"
                                                   value="${not empty registro ? registro.getNumDocIdentidadTestigo1() : ""}" >
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><label>* <fmt:message key="label.apellido1"/></label></td>
                                        <td bgcolor="#EEEEEE">
                                            <input name="apellido1T1" type="text" id="apellido1T1" 
                                                   class="ani-normalgrisdiez" 
                                                   maxlength="60" value="${not empty registro ? registro.getApellido1Testigo1() : ""}" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   >
                                            <input name="apellido1Testigo1O" type="hidden"  id="apellido1Testigo1O" 
                                                   value="${not empty registro ? registro.getApellido1Testigo1() : ""}" > 
                                        </td>
                                        <td class="ani-normal"><fmt:message key="cmb.particula"/></td>
                                        <td>
                                            <select name="particulaTestigo1" id="particulaTestigo1">
                                            </select>
                                            <input name="particulaTestigo1O" type="hidden" id="particulaTestigo1O" 
                                                   value="${param.instancia == "rcd" ? registro.getParticulaTestigo1(): 0}" > 
                                            <input name="pt1O" type="hidden" id="pt1O" 
                                                   value="${param.instancia == "rcd" ? registro.getParticulaTestigo1(): 0}" > 
                                        </td>
                                        <td class="ani-normal"><label><fmt:message key="label.apellido2"/></label></td>
                                        <td bgcolor="#EEEEEE">
                                            <span class="ani-normal">
                                                <input name="apellido2T1" type="text" id="apellido2T1" 
                                                       class="ani-normalgrisdiez" 
                                                       onkeypress="return !isNumberKey(event);"
                                                       maxlength="60" value="${not empty registro ? registro.getApellido2Testigo1() : ""}" 
                                                       >
                                            </span>
                                            <input name="apellido2Testigo1O" type="hidden" id="apellido2Testigo1O" 
                                                   value="${not empty registro ? registro.getApellido2Testigo1() : ""}" > 
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><label>* <fmt:message key="label.nombre1"/></label>							</td>
                                        <td bgcolor="#EEEEEE">
                                            <span class="ani-normal">
                                                <input name="nombre1T1" type="text" id="nombre1T1" 
                                                       class="ani-normalgrisdiez" 
                                                       onkeypress="return !isNumberKey(event);"
                                                       maxlength="60" value="${not empty registro ? registro.getNombre1Testigo1() : ""}" 
                                                       >
                                            </span>
                                            <input name="nombre1Testigo1O" type="hidden" id="nombre1Testigo1O" 
                                                   value="${not empty registro ? registro.getNombre1Testigo1() : ""}" > 
                                        </td>
                                        <td class="ani-normal">&nbsp;</td>
                                        <td>&nbsp;</td>
                                        <td class="ani-normal"><label><fmt:message key="label.nombre2"/></label></td>
                                        <td bgcolor="#EEEEEE">
                                            <span class="ani-normal">
                                                <input name="nombre2T1" type="text" id="nombre2T1" 
                                                       class="ani-normalgrisdiez" 
                                                       onkeypress="return !isNumberKey(event);"
                                                       maxlength="60" value="${not empty registro ? registro.getNombre2Testigo1() : ""}" 
                                                       >
                                            </span>
                                            <input name="nombre2Testigo1O" type="hidden" id="nombre2Testigo1O" 
                                                   value="${not empty registro ? registro.getNombre2Testigo1() : ""}"> 
                                        </td>
                                    </tr>
                                </table>
                                <br/>

                                <table width="886">
                                    <tr>
                                        <td colspan="6">
                                            <h2>
                                                <fmt:message key="rercd.label.testigo2" bundle="${defuncionLang}"/>
                                            </h2>
                                            <hr>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td width="168" class="ani-normal"><label>* <fmt:message key="label.clasedoc"/></label></td>
                                        <td width="192" bgcolor="#EEEEEE">
                                            <select name="claseDocIdentidadT2" id="claseDocIdentidadT2" 
                                                    onchange="claseDocTestigoOnChange(this.value, 2);getInformacionCiudadano('${param.item}', 'informacionCiudadano', 'T2', 'T');">
                                                <option value=""><fmt:message key="cmb.contenidobase"/></option>
                                            </select>
                                            <input name="claseDocIdentidadT2O" type="hidden" id="claseDocIdentidadT2O" 
                                                   value="${param.instancia == "rcd" ? registro.getClaseDocIdentidadTestigo2().getClaseDoc() : registro.getClaseDocIdentidadTestigo2()}">
                                            <input name="cdT2O" type="hidden" id="cdT2O" 
                                                   value="${param.instancia == "rcd" ? registro.getClaseDocIdentidadTestigo2().getClaseDoc() : registro.getClaseDocIdentidadTestigo2()}">
                                        </td>
                                        <td width="69" class="ani-normal">&nbsp;</td>
                                        <td width="48">&nbsp;</td>
                                        <td width="209" class="ani-normal"><label>* <fmt:message key="label.numdoc"/></label></td>
                                        <td width="172" bgcolor="#EEEEEE">
                                            <input name="numDocIdentidadT2" type="text" id="numDocIdentidadT2" 
                                                   class="ani-normalgrisdiez"  maxlength="30" 
                                                   value="${not empty registro ? registro.getNumDocIdentidadTestigo2() : ""}" 
                                                   onblur="getInformacionCiudadano('${param.item}', 'informacionCiudadano', 'T2','T');" 
                                                   onkeypress="return soloNumeros(this, event)" numberonly="true">
                                            <input name="numDocIdentidadT2O" type="hidden" id="numDocIdentidadT2O" 
                                                   value="${not empty registro ? registro.getNumDocIdentidadTestigo2() : ""}" >
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><label>* <fmt:message key="label.apellido1"/></label></td>
                                        <td bgcolor="#EEEEEE">
                                            <input name="apellido1T2" type="text" id="apellido1T2" 
                                                   class="ani-normalgrisdiez" 
                                                   onkeypress="return !isNumberKey(event);"
                                                   maxlength="60" value="${not empty registro ? registro.getApellido1Testigo2() : ""}" 
                                                   >
                                            <input name="apellido1Testigo2O" type="hidden" id="apellido1Testigo2O" 
                                                   value="${not empty registro ? registro.getApellido1Testigo2() : ""}" > 
                                        </td>
                                        <td class="ani-normal"><fmt:message key="cmb.particula"/></td>
                                        <td>
                                            <select name="particulaTestigo2" id="particulaTestigo2">
                                            </select>
                                            <input name="particulaTestigo2O" type="hidden" id="particulaTestigo2O" 
                                                   value="${param.instancia == "rcd" ? registro.getParticulaTestigo2(): 0}" > 
                                            <input name="pt2O" type="hidden" id="pt2O" 
                                                   value="${param.instancia == "rcd" ? registro.getParticulaTestigo2(): 0}" > 
                                        </td>
                                        <td class="ani-normal"><label><fmt:message key="label.apellido2"/></label></td>
                                        <td bgcolor="#EEEEEE">
                                            <span class="ani-normal">
                                                <input name="apellido2T2" type="text" id="apellido2T2" 
                                                       class="ani-normalgrisdiez" 
                                                       onkeypress="return !isNumberKey(event);"
                                                       maxlength="60" value="${not empty registro ? registro.getApellido2Testigo2() : ""}" 
                                                       >
                                            </span>
                                            <input name="apellido2Testigo2O" type="hidden" id="apellido2Testigo2O" 
                                                   value="${not empty registro ? registro.getApellido2Testigo2() : ""}" > 
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><label>* <fmt:message key="label.nombre1"/></label></td>
                                        <td bgcolor="#EEEEEE">
                                            <span class="ani-normal">
                                                <input name="nombre1T2" type="text" id="nombre1T2" 
                                                       class="ani-normalgrisdiez" 
                                                       onkeypress="return !isNumberKey(event);"
                                                       maxlength="60" value="${not empty registro ? registro.getNombre1Testigo2() : ""}" 
                                                       >
                                            </span>
                                            <input name="nombre1Testigo2O" type="hidden" id="nombre1Testigo2O" 
                                                   value="${not empty registro ? registro.getNombre1Testigo2() : ""}" > 
                                        </td>
                                        <td class="ani-normal">&nbsp;</td>
                                        <td>&nbsp;</td>
                                        <td class="ani-normal"><label><fmt:message key="label.nombre2"/></label></td>
                                        <td bgcolor="#EEEEEE">
                                            <span class="ani-normal">
                                                <input name="nombre2T2" type="text" id="nombre2T2" 
                                                       class="ani-normalgrisdiez" maxlength="60" 
                                                       onkeypress="return !isNumberKey(event);"
                                                       value="${not empty registro ? registro.getNombre2Testigo2() : ""}" 
                                                       >
                                            </span>
                                            <input name="nombre2Testigo2O" type="hidden" id="nombre2Testigo2O" 
                                                   value="${not empty registro ? registro.getNombre2Testigo2() : ""}" > 
                                        </td>
                                    </tr>
                                </table>
                            </div>
                        </div>
                        <div id="tabs-6">                
                            <div id="div-notas">
                                <table width="886">
                                    <tr>
                                        <td colspan="6">
                                            <h2>
                                                <fmt:message key="rercd.label.notasact" bundle="${defuncionLang}"/>
                                            </h2>
                                            <hr>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td colspan="6">
                                            <table id="table-notasAct" class="tableNotas">
                                                <thead>
                                                    <tr>
                                                        <th class="thHeader"><fmt:message key="rercd.label.codigo" bundle="${defuncionLang}"/></th>
                                                        <th class="thHeader"><fmt:message key="rercd.label.nota" bundle="${defuncionLang}"/></th>
                                                        <th class="thHeader"><fmt:message key="rercd.label.descripcion" bundle="${defuncionLang}"/></th>
                                                    </tr>
                                                </thead>
                                                <tbody>
                                                    <tr>
                                                        <td colspan="3"></td>
                                                    </tr>
                                                </tbody>
                                            </table>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td colspan="6">
                                            <hr>
                                        </td>
                                    </tr>
                                </table>
                                
                                <div id="div-corNotas" style="display: none">
                                    <table width="886">
                                        <tr>
                                            <td colspan="6">
                                                <br>
                                                <h2>
                                                    <fmt:message key="rercd.label.cornotas" bundle="${defuncionLang}"/>
                                                </h2>
                                                <hr>
                                            </td>
                                        </tr>
                                        <tr>
                                            <td colspan="6">
                                                <table id="table-notas" class="tableNotas">
                                                    <thead>
                                                        <tr>
                                                            <th class="thHeader"><fmt:message key="exprcd.label.notas.seleccione" bundle="${defuncionLang}"/></th>
                                                            <th class="thHeader"><fmt:message key="exprcd.label.notas.nota" bundle="${defuncionLang}"/></th>
                                                            <th class="thHeader"><fmt:message key="exprcd.label.notas.descripcion" bundle="${defuncionLang}"/></th>
                                                        </tr>
                                                    </thead>
                                                    <tbody id="bodyNotas">
                                                        <tr>
                                                            <td colspan="3"></td>
                                                        </tr>
                                                    </tbody>
                                                    <input type="hidden" name="numNotas" id="numNotas" value="-1" />
                                                </table>
                                            </td>
                                        </tr>
                                    </table>
                                </div>
                                <div id="div-notasAdi">
                                    <table name="tabNotasAdic" id="tabNotasAdic" width="886" >
                                        <tr> 
                                            <td colspan="2">  
                                                <h2>
                                                    <fmt:message key="rercd.label.otrmot" bundle="${defuncionLang}"/>
                                                </h2>
                                                <hr> 
                                            </td> 
                                        </tr>
                                        <!--<tr>
                                            <td class="ani-normal" width="300">
                                                <label id="labelNota29"><fmt:message key="rercd.label.firrue" bundle="${defuncionLang}"/></label>
                                            </td>
                                            <td bgcolor="#EEEEEE">
                                                <input name="txtnota29" type="text" id="txtnota29" class="ani-normalgrisdiez"  maxlength="60" size="50" readonly='readOnly' >

                                            </td>
                                        </tr> -->
                                        <tr>
                                            <td class="ani-normal" width="300">
                                                <label id="labelNota34"><fmt:message key="rercd.label.otrocom" bundle="${defuncionLang}"/></label>
                                            </td>
                                            <td bgcolor="#EEEEEE">
                                                <input name="txtnota34" type="text" id="txtnota34" class="ani-normalgrisdiez"  maxlength="100" size="50" readonly='readOnly'
                                                       onKeyUp="contarCaracteresNotasRemplazo();">
                                            </td>
                                        </tr>
                                        <tr>
                                            <td class="ani-normal" width="300">
                                                <label id="labelNota210"><fmt:message key="rercd.label.otrmotre" bundle="${defuncionLang}"/></label>
                                            </td>
                                            <td bgcolor="#EEEEEE">
                                                <input name="txtnota210" type="text" id="txtnota210" class="ani-normalgrisdiez"  maxlength="100" size="50" readonly='readOnly' 
                                                       onKeyUp="contarCaracteresNotasRemplazo();">
                                            </td>
                                        </tr>
                                        <tr>
                                            <td class="ani-normal" width="300">
                                                <label id="labelNota198"><fmt:message key="rercd.label.corcladef" bundle="${defuncionLang}"/></label>
                                            </td>
                                            <td bgcolor="#EEEEEE">
                                                <input name="txtnota198" type="text" id="txtnota198" class="ani-normalgrisdiez"  maxlength="100" size="50" readonly='readOnly' 
                                                       onKeyUp="contarCaracteresNotasRemplazo();">
                                            </td>
                                        </tr>
                                        <tr>
                                            <td class="ani-normal" width="300">
                                                <label id="labelNota199"><fmt:message key="rercd.label.cornac" bundle="${defuncionLang}"/></label>
                                            </td>
                                            <td bgcolor="#EEEEEE">
                                                <input name="txtnota199" type="text" id="txtnota199" class="ani-normalgrisdiez"  maxlength="100" size="50" readonly='readOnly' 
                                                       onKeyUp="contarCaracteresNotasRemplazo();">
                                            </td>
                                        </tr>
                                        <tr> <td colspan="2">  <hr> </td> </tr>
                                    </table>
                                </div> 
                            </div>
                        </div>
                    </div>
                </form>
            </div>
            <!-- end .container -->
        </div>
        <script type="text/javascript">
            $(function() {
            $("#horaDefuncion").tooltip();
            });
        </script>
        <c:remove var="reconfirmarRRCD" scope="session" />
        <c:remove var="sinInformacionRRCD" scope="session" />
        <c:remove var="validarClasesRRCD" scope="session" />
        <c:remove var="declarantesJuridicosRRCD" scope="session" />
        <c:remove var="declaranteJuridicoRRCD" scope="session" />
        <c:remove var="fechaDefuncionRRCD" scope="session" />
        <c:remove var="horaDefuncionRRCD" scope="session" />
   </body>
</html>