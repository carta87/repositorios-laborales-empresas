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
<fmt:setBundle basename="co.gov.rnec.srcw.languages.Mensajes" />
<fmt:setBundle basename="co.gov.rnec.srcw.languages.MensajesDefuncion" var="defuncionLang"/>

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
        <script type="text/javascript" src="js/defuncion/rd.js"></script>
        <script type="text/javascript" src="js/logistica/localidad.js"></script>
        <link href="styles/jquery-ui-1.9.2.custom.min.css" rel="stylesheet" type="text/css">
        <link href="styles/styles_ani.css" rel="stylesheet" type="text/css">
        <link href="styles/form_styles.css" rel="stylesheet" type="text/css">
        <link href="styles/menu.css" rel="stylesheet" type="text/css">

        <% if (request.getParameter("mensajeRespuesta") != null && !request.getParameter("mensajeRespuesta").isEmpty()) {%>
        <script type="text/javascript">
            alert('${param.mensajeRespuesta}');
        </script>
        <% }%>
    </head>

    <body onLoad="getHora();
                cargarExpModRD('${sessionScope.oficina.getTipoOficina().tipoOficina}',
                        '${rd.getPaisDefuncion().codPais}',
                        '${rd.getDeptoDefuncion().getCodDepto()}',
                        '${rd.getMpioDefuncion().getCodMpio()}',
                        '${rd.getCorregDefuncion().getIdCorreg()}',
          ${sessionScope.item});
                getTipoDocRd('IdentidadFallecido', 0, '${rd.getClaseDocIdentidadFallecido()}', 'buscarTipoDocRdSel');
                getDiligencia('Fis', 0, '${rd.getDiligencia()}', 'buscarDiligencia', 0);
                getDiligencia('Fun', 0, '${rd.getDiligencia()}', 'buscarDiligencia', 1);
                cargarParticulas('particulaFallecido', '${rd.getParticulaFallecido()}');
          ">
        <div class="container">
            <jsp:include page="DesignTemplates/headerTemplate.jsp" />
            <div class="content"> 
                <h1><fmt:message key="modrd.label.titulo" bundle="${defuncionLang}"/></h1>
                <hr>
                <form action="ModificarRD" method="post" name="expedirrcd" onSubmit="return validarExpModRD();" >
                    <div>
                        <p>
                            <input type="submit" name="guardar" id="guardar" value="<fmt:message key="rd.expedirrd.boton.guardar" bundle="${defuncionLang}"/>" accesskey="G" tabindex="98" >
                            <input type="button" name="cancelar" id="cancelar" value="<fmt:message key="rd.expedirrd.boton.cancelar" bundle="${defuncionLang}"/>" accesskey="C" tabindex="99" onclick="cancelarFrm('index', 'msgCancelar');">
                            <input type="hidden" name="modulo" id="modulo" value="${sessionScope.modulo}">
                            <input type="hidden" name="item" id="item" value="${sessionScope.item}">
                            <input type="hidden" name="fechaactual" id="fechaactual" value="${sessionScope.fechaactual}">
                            <input type="hidden" name="claseent" id="claseent" value="${sessionScope.oficina.getTipoOficina().tipoOficina}">
                            <input type="hidden" name="operacion" id="operacion" value="G">
                            <input type="hidden" name="inconsistenciaNombres" id="inconsistenciaNombres" value="false">
                            <input type="hidden" name="inconsistenciaSexo" id="inconsistenciaSexo" value="false">
                            <input type="hidden" name="inconsistenciaFechaCertificado" id="inconsistenciaFechaCertificado" value="${rd.getInconsistenciaFechaCertificado()}">
                            <input type="hidden" name="inconsistenciaFechaSentencia" id="inconsistenciaFechaSentencia" value="${rd.getInconsistenciaFechaSentencia()}">
                            <input type="hidden" name="inconsistenciaFechaDiligencia" id="inconsistenciaFechaDiligencia" value="${rd.getInconsistenciaFechaDiligencia()}">
                            <input type="hidden" name="validacion" id="validacion" value="">
                            <input type="hidden" name="tipoEntidad" id="tipoEntidad" value="">
                            <input type="hidden" name="camposMostrar" id="camposMostrar" value='${param.camposMostrar}'>
                            <input type="hidden" name="registroActual" id="registroActual" value='${param.registroActual}'>
                            <input type="hidden" name="msgCancelar" id="msgCancelar" value="<fmt:message key="rercd.label.msgcancelar" bundle="${defuncionLang}"/>">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        </p>
                    </div>
                    <br class="clearfloat">
                    <hr>
                    <div id="tabs">
                        <ul>
                            <li><a href="#tabs-1"><fmt:message key="rd.subtitulo.entidad" bundle="${defuncionLang}"/></a></li>
                            <li><a href="#tabs-2"><fmt:message key="rd.subtitulo.fallecido" bundle="${defuncionLang}"/></a></li>
                            <li><a href="#tabs-3"><fmt:message key="rd.subtitulo.defuncion" bundle="${defuncionLang}"/></a></li>
                            <li><a href="#tabs-4"><fmt:message key="rd.subtitulo.lugar" bundle="${defuncionLang}"/></a></li>
                            <li><a href="#tabs-5"><fmt:message key="rd.subtitulo.adicionales" bundle="${defuncionLang}"/></a></li>
                        </ul>
                        <div id="tabs-1">


                            <table width="730" border="0" cellpadding="0" cellspacing="0">
                                <tr>
                                    <td colspan="4" class="ani-normal">
                                        <h2><fmt:message key="rd.subtitulo.entidad" bundle="${defuncionLang}"/></h2>
                                        <hr>
                                    </td>
                                </tr>
                                <tr>
                                    <td width="168" class="ani-normal"><label for="entidadQueReporta"><fmt:message key="rd.expedirrd.label.entidadreporta" bundle="${defuncionLang}"/></label></td>
                                    <td width="289" bgcolor="#EEEEEE">
                                        <input name="entidadQueReporta" type="text" class="ani-normalgrisdiez" id="entidadQueReporta" tabindex="1" size="50" maxlength="60" value="${sessionScope.oficina.getDescripcion()}"  readonly="readonly">
                                    </td>
                                    <td width="60" bgcolor="#EEEEEE" class="ani-normal"><label for="codigoEntidad"><fmt:message key="rd.expedirrd.label.codentidadreporta" bundle="${defuncionLang}"/></label></td>
                                    <td width="213" bgcolor="#EEEEEE">
                                        <input name="codigoEntidad" type="text" id="codigoEntidad" class="ani-normalgrisdiez" tabindex="2" size="10" maxlength="3" value="${sessionScope.oficina.getCodOficina()}" readonly="readonly">
                                    </td>
                                </tr>
                                <tr>
                                    <td class="ani-normal">
                                    <label for="tipoOficina"><fmt:message key="exprcd.label.oficina.clase" bundle="${defuncionLang}"/></label>
                                    </td>
                                    <td colspan="3" class="tdBackGround">
                                        <input name="tipoOficina" id="tipoOficina" type="text" class="ani-normalgrisdiez" tabindex="1" size="60" readonly="readonly" value="${sessionScope.oficina.getTipoOficina().getDescripcion()}">
                                    </td>
                                </tr>
                                <tr>
                                    <td><label for="fechaReporte"><fmt:message key="rd.expedirrd.label.fechareporte" bundle="${defuncionLang}"/></label></td>
                                    <td colspan="3" bgcolor="#EEEEEE">
                                        <div id="dfchins">
                                            <input name="fechaReporte" type="text"  id="fechaReporte" tabindex="3" size="12" maxlength="10"  value="${sessionScope.fechaActual}" readonly="readonly"> (dd/mm/aaaa)
                                        </div>
                                    </td>
                                </tr>
                                <tr>
                                    <td width="168" class="ani-normal"><label for="paisEntidad"><fmt:message key="rd.expedirrd.label.paisentidad" bundle="${defuncionLang}"/></label></td>
                                    <td colspan="3" bgcolor="#EEEEEE">
                                        <input name="pisEntidad" type="text" id="pisEntidad" class="ani-normalgrisdiez" tabindex="4" size="40" maxlength="3" value="${sessionScope.oficina.getPais().getDescripcion()}" readonly="readonly">
                                    </td>
                                </tr>
                                <tr>
                                    <td class="ani-normal"><label for="departamentoEntidad"><fmt:message key="rd.expedirrd.label.departamentoentidad" bundle="${defuncionLang}"/></label></td>
                                    <td colspan="3" bgcolor="#EEEEEE">
                                        <input name="departamentoEntidad" type="text" id="departamentoEntidad" class="ani-normalgrisdiez" tabindex="5" size="40" maxlength="3" value="${sessionScope.oficina.getDepto().getDescripcion()}" readonly="readonly">
                                    </td>
                                </tr>
                                <tr>
                                    <td class="ani-normal"><label for="municipioEntidad"><fmt:message key="rd.expedirrd.label.municipioentidad" bundle="${defuncionLang}"/></label></td>
                                    <td colspan="3" bgcolor="#EEEEEE">
                                        <input name="municipioEntidad" type="text" id="municipioEntidad" class="ani-normalgrisdiez" tabindex="6" size="40" maxlength="3" value="${sessionScope.mpioOficina.getDescripcion()}" readonly="readonly">

                                    </td>
                                </tr>

                            </table>
                        </div>

                        <div id="tabs-2">

                            <table width="1024" border="0" cellpadding="0" cellspacing="0">
                                <tr>
                                    <td colspan="6" class="ani-normal">
                                        <h2><fmt:message key="rd.subtitulo.fallecido" bundle="${defuncionLang}"/></h2>
                                        <hr>
                                    </td>
                                </tr>
                                <tr>
                                    <td class="ani-normal">
                                        <label for="claseDocIdentidadFallecido"><fmt:message key="rd.expedirrd.label.clasedocidentidadfallecido" bundle="${defuncionLang}"/></label>
                                    </td>
                                    <td colspan="3" bgcolor="#EEEEEE">
                                        <div id="IdentidadFallecido" >    

                                        </div>    
                                    </td>

                                    <td class="ani-normal">
                                        <label for="numDocIdentidadFallecido"><fmt:message key="rd.expedirrd.label.numdocidentidadfallecido" bundle="${defuncionLang}"/></label>
                                    </td>
                                    <td width="268" bgcolor="#EEEEEE">
                                        <input name="numDocIdentidadFallecido" type="text" id="numDocIdentidadFallecido" class="ani-normalgrisdiez numbersOnly" tabindex="7" value="${rd.getNumDocIdentidadFallecido()}" maxlength="9" readonly="readonly" >
                                    </td>
                                </tr>
                                <tr>
                                    <td width="183" class="ani-normal"><label for="apellidoFallecido1">*&nbsp;<fmt:message key="rd.expedirrd.label.apellidofallecido1" bundle="${defuncionLang}"/></label></td>
                                    <td width="233" bgcolor="#EEEEEE" class="tdMedio">
                                        <input name="apellidoFallecido1" type="text" id="apellidoFallecido1" class="ani-normalgrisdiez noPaste" tabindex="8" size="30" value="${rd.getApellido1Fallecido()}" maxlength="60">
                                        <input name="apellidoFallecido1Ori" type="hidden" id="apellidoFallecido1Ori"  value="${rd.getApellido1Fallecido()}" >

                                    </td>
                                    <td width="53" bgcolor="#EEEEEE" class="tdMedio"> 
                                        &nbsp;&nbsp;<label for="particulaFallecido"><fmt:message key="rd.expedirrd.label.particulafallecido" bundle="${defuncionLang}"/></label>
                                    </td>
                                    <td width="96" bgcolor="#EEEEEE" class="tdMedio"><input name="particulaFallecidoOri" type="hidden" id="particulaFallecidoOri"  value="${sessionScope.particula}" >
                                        <span class="floatright">
                                            <select name="particulaFallecido" id="particulaFallecido" class="ani-normalgrisdiez" tabindex="9">
                                            </select>
                                        </span></td>

                                    <td width="191" class="ani-normal"><label for="apellidoFallecido2"><fmt:message key="rd.expedirrd.label.apellidofallecido2" bundle="${defuncionLang}"/></label></td>
                                    <td bgcolor="#EEEEEE">
                                        <input name="apellidoFallecido2" type="text" id="apellidoFallecido2" class="ani-normalgrisdiez noPaste" tabindex="10" size="30" value="${rd.getApellido2Fallecido()}" maxlength="60">
                                        <input name="apellidoFallecido2Ori" type="hidden" id="apellidoFallecido2Ori"  value="${rd.getApellido2Fallecido()}" >
                                    </td>
                                </tr>
                                <tr>
                                    <td width="183" class="ani-normal"><label for="nombreFallecido1">*&nbsp;<fmt:message key="rd.expedirrd.label.nombrefallecido1" bundle="${defuncionLang}"/></label></td>
                                    <td colspan="3" bgcolor="#EEEEEE">
                                        <input name="nombreFallecido1" type="text" id="nombreFallecido1" class="ani-normalgrisdiez noPaste" tabindex="11" size="30" value="${rd.getNombre1Fallecido()}" maxlength="60">
                                        <input name="nombreFallecido1Ori" type="hidden" id="nombreFallecido1Ori"  value="${rd.getNombre1Fallecido()}">
                                    </td>
                                    <td width="191" class="ani-normal"><label for="nombreFallecido2"><fmt:message key="rd.expedirrd.label.nombrefallecido2" bundle="${defuncionLang}"/></label></td>
                                    <td bgcolor="#EEEEEE">
                                        <input name="nombreFallecido2" type="text" id="nombreFallecido2" class="ani-normalgrisdiez noPaste" tabindex="12" size="30" value="${rd.getNombre2Fallecido()}"  maxlength="60">
                                        <input name="nombreFallecido2Ori" type="hidden" id="nombreFallecido2Ori" value="${rd.getNombre2Fallecido()}" >
                                    </td>
                                </tr>
                                <tr>
                                    <td width="183" class="ani-normal"><label for="sexoFallecido">*&nbsp;<fmt:message key="rd.expedirrd.label.sexofallecido" bundle="${defuncionLang}"/></label></td>
                                    <td colspan="3" bgcolor="#EEEEEE">
                                        <select name="sexoFallecido" id="sexoFallecido" class="ani-normalgrisdiez" tabindex="13">
                                            <option value="">Seleccione...</option>
                                            <option value="F">FEMENINO</option>
                                            <option value="M">MASCULINO</option>
                                            <option value="N">VACIO</option>
                                        </select>
                                        <input name="sexoFallecidoOri" type="hidden" id="sexoFallecidoOri"  value="${sessionScope.sexo}" >    
                                    </td>
                                <script type="text/javascript">
            cambiarSelect('sexoFallecido', '${rd.getSexo()}');
                                </script>
                                <td>&nbsp;</td>
                                <td>&nbsp;</td>
                                </tr>
                            </table>
                        </div>

                        <div id="tabs-3">

                            <table width="726" border="0" cellpadding="0" cellspacing="0">
                                <tr>
                                    <td colspan="4" class="ani-normal">
                                        <h2><fmt:message key="rd.subtitulo.defuncion" bundle="${defuncionLang}"/></h2>
                                        <hr>
                                    </td>
                                </tr>
                                <tr>
                                    <td width="167" class="ani-normal"><label for="fechaDefuncion">*&nbsp;<fmt:message key="rd.expedirrd.label.fechadefuncion" bundle="${defuncionLang}"/></label></td>
                                    <td width="217" bgcolor="#EEEEEE" class="tdMedio">
                                        <input name="fechaDefuncion" type="text" id="fechaDefuncion" class="ani-normalgrisdiez datePicker noPaste" onKeyUp="this.value = formateafecha(this.value);" onBlur="validafecha(this.value, 'fechadef');
                validarFechasRD(1);
                validarFechasRD(2);
                validarFechasRD(3);
                validarFechasRD(12);
                validarFechasRD(13);" tabindex="14" size="12" maxlength="10">
                                        <script>cambiarFomatoFecha('${rd.getFechaDefuncion()}', "fechaDefuncion", "value");

                                        </script>
                                        &nbsp;<label>(dd/mm/aaaa)</label>
                                    </td>
                                    <td width="161"  class="ani-normal"><label for="horaDefuncion">*&nbsp;<fmt:message key="rd.expedirrd.label.horadefuncion" bundle="${defuncionLang}"/></label></td>
                                    <td width="181" bgcolor="#EEEEEE" class="tdMedio">
                                        <input name="horaDefuncion" type="text" id="horaDefuncion" class="noPaste"  onKeyUp="this.value = formateaHora(this.value);"  tabindex="15" size="8" maxlength="5" onblur="validarFechasRD(1);
                validarFechasRD(2);
                validarFechasRD(3);
                validarFechasRD(12);
                validarFechasRD(13);" >
                                        <script>cambiarFomatoHora('${rd.getHoraDefuncion()}', "horaDefuncion", "value");

                                        </script>
                                        &nbsp;<label>(hh:mm)</label></td>
                                </tr>
                            </table>
                            <br>
                        </div>
                        <div id="tabs-4">            
                            <div id="divLugarDef">
                                <% if ((request.getSession().getAttribute("tipoOficina").equals("HOS")) || (request.getSession().getAttribute("tipoOficina").equals("CLI"))) {%>


                                <table width="730" border="0" cellpadding="0" cellspacing="0">
                                    <tr>
                                        <td colspan="2" class="ani-normal">
                                            <h2><fmt:message key="rd.subtitulo.lugar" bundle="${defuncionLang}"/></h2>
                                            <hr>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td width="171" class="ani-normal"><label for="paisDefuncion"><fmt:message key="rd.expedirrd.label.paisdefuncion" bundle="${defuncionLang}"/></label></td>
                                        <td width="559" bgcolor="#EEEEEE">
                                            <input name="paisDefuncionTxt" type="text" id="paisDefuncionTxt" class="ani-normalgrisdiez" tabindex="16" size="40" maxlength="3" value="${sessionScope.oficina.getPais().getDescripcion()}" readonly="readonly">
                                            <input name="paisDefuncion" type="hidden" id="paisDefuncion"  value="${sessionScope.oficina.getPais().getCodPais()}" readonly>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><label for="departamentoDefuncion"><fmt:message key="rd.expedirrd.label.departamentodefuncion" bundle="${defuncionLang}"/></label></td>
                                        <td bgcolor="#EEEEEE">
                                            <input name="departamentoDefuncionTxt" type="text" id="departamentoDefuncionTxt" class="ani-normalgrisdiez" tabindex="17" size="40" maxlength="3" value="${sessionScope.oficina.getDepto().getDescripcion()}" readonly="readonly">
                                            <input name="departamentoDefuncion" type="hidden" id="departamentoDefuncion"  value="${sessionScope.oficina.getDepto().getCodDepto()}" readonly>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><label for="municipioDefuncion"><fmt:message key="rd.expedirrd.label.municipiodefuncion" bundle="${defuncionLang}"/></label></td>
                                        <td bgcolor="#EEEEEE">
                                            <input name="municipioDefuncionTxt" type="text" id="municipioDefuncionTxt" class="ani-normalgrisdiez" tabindex="18" size="40" maxlength="3" value="${sessionScope.mpioOficina.getDescripcion()}" readonly="readonly">
                                            <input name="municipioDefuncion" type="hidden" id="municipioDefuncion"  value="${sessionScope.mpioOficina.getCodMpio()}" readonly>
                                            <input name="corregimientoDefuncion" type="hidden" id="municipioDefuncion"  value="0" readonly>
                                        </td>
                                    </tr>

                                </table>
                                <% } else {%>        

                                <table width="730" border="0" cellpadding="0" cellspacing="0">
                                    <tr>
                                        <td colspan="2" class="ani-normal">
                                            <h2><fmt:message key="rd.subtitulo.lugar" bundle="${defuncionLang}"/></h2>
                                            <hr>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td width="206" class="ani-normal">*&nbsp;<label for="paisDefuncion"><fmt:message key="rd.expedirrd.label.paisdefuncion" bundle="${defuncionLang}"/></label></td>
                                        <td width="524" bgcolor="#EEEEEE">
                                            <div id="divpaisDefuncion"></div>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><label for="departamentoDefuncion">*&nbsp;<fmt:message key="rd.expedirrd.label.departamentodefuncion" bundle="${defuncionLang}"/></label></td>
                                        <td bgcolor="#EEEEEE">
                                            <div id="divdepartamentoDefuncion">
                                                <select name="departamentoDefuncion" id="departamentoDefuncion" class="ani-normalgrisdiez" tabindex="19" >
                                                    <option value="">Seleccione...</option>
                                                </select>
                                            </div>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><label for="municipioDefuncion">*&nbsp;<fmt:message key="rd.expedirrd.label.municipiodefuncion" bundle="${defuncionLang}"/></label></td>
                                        <td bgcolor="#EEEEEE">
                                            <div id="divmunicipioDefuncion">
                                                <select name="municipioDefuncion" id="municipioDefuncion" class="ani-normalgrisdiez" tabindex="20" >
                                                    <option value="">Seleccione...</option>
                                                </select>
                                            </div>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><label for="corregimientoDefuncion"><fmt:message key="rd.expedirrd.label.corregimientodefuncion" bundle="${defuncionLang}"/></label></td>
                                        <td bgcolor="#EEEEEE">
                                            <div id="divcorregimientoDefuncion">
                                                <select name="corregimientoDefuncion" id="corregimientoDefuncion" class="ani-normalgrisdiez" tabindex="21" >
                                                    <option value="">Seleccione...</option>
                                                </select>
                                            </div>
                                        </td>
                                    </tr>
                                </table>
                                <% }%>         
                            </div>
                        </div>            

                        <div id="tabs-5">  

                            <div id="divFunCem">
                                <table width="962" border="0" cellpadding="0" cellspacing="0">
                                    <tr>
                                        <td colspan="4" class="ani-normal">
                                            <h2><fmt:message key="rd.subtitulo.adicionales" bundle="${defuncionLang}"/></h2>
                                            <hr>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td width="222" class="ani-normal"><label for="serial">*&nbsp;<fmt:message key="rd.expedirrd.label.serial" bundle="${defuncionLang}"/></label></td>
                                        <td width="215" bgcolor="#EEEEEE">
                                            <input name="serial" type="text" id="serial" class="ani-normalgrisdiez noPaste" tabindex="22" maxlength="10" value="${rd.getSerialEntidad()}" >
                                        </td>
                                        <td width="242" class="ani-normal">*&nbsp;<label for="diligenciaFun"><fmt:message key="rd.expedirrd.label.diligencia" bundle="${defuncionLang}"/></label></td>

                                        <td width="283" bgcolor="#EEEEEE">
                                            <!-- Diligencia -->
                                            <div id="Fun">

                                            </div>  
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><label for="fechaDiligenciaFun">*&nbsp;<fmt:message key="rd.expedirrd.label.fechadiligencia" bundle="${defuncionLang}"/></label></td>
                                        <td bgcolor="#EEEEEE">
                                            <input name="fechaDiligenciaFun" type="text" id="fechaDiligenciaFun" 
                                                   class="ani-normalgrisdiez datePicker noPaste" onKeyUp="this.value = formateafecha(this.value);" 
                                                   onBlur="validafecha(this.value, 'fechadef'); validarFechasRD(9);" 
                                                   tabindex="22" size="12" maxlength="10">
                                            <label>(dd/mm/aaaa)</label></td>
                                    <script>
                                        cambiarFomatoFecha('${rd.getFechaDiligencia()}', "fechaDiligenciaFun", "value");
                                    </script>
                                    <td class="ani-normal"><label for="antecedentefun">*&nbsp;<fmt:message key="rd.expedirrd.label.antecedente" bundle="${defuncionLang}"/></label></td>
                                    <td bgcolor="#EEEEEE">
                                        <div id="tipoAntecedenteFun" >
                                            <select name="antecedentefun" id="antecedentefun" class="ani-normalgrisdiez" tabindex="23">
                                                <option value="">Seleccione...</option>
                                            </select>
                                        </div>
                                    </td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal">
                                            <label for="fechaAntecedenteFun">*&nbsp;<fmt:message key="rd.expedirrd.label.fechaantecedente" bundle="${defuncionLang}"/></label>
                                        </td>
                                        <td bgcolor="#EEEEEE">
                                            <input name="fechaAntecedenteFun" type="text" id="fechaAntecedenteFun" 
                                                   class="ani-normalgrisdiez datePicker noPaste" 
                                                   onKeyUp="this.value = formateafecha(this.value);" 
                                                   onBlur="validafecha(this.value, 'fechadef'); validarFechasRD(13); validarFechasRD(14); valFechaAntecendenteFechaDiligencia('fechaAntecedenteFun', 'fechaDiligenciaFun');" 
                                                   tabindex="23" size="12" maxlength="10">
                                            <label>(dd/mm/aaaa)</label>
                                        </td>
                                    <script>
                                        cambiarFomatoFecha('${rd.getFechaAntecedente()}', "fechaAntecedenteFun", "value");
                                    </script>
                                    <td class="ani-normal"><label for="numeroAntecedenteFun">*&nbsp;<fmt:message key="rd.expedirrd.label.numeroantecedente" bundle="${defuncionLang}"/></label></td>
                                    <td bgcolor="#EEEEEE"><input name="numeroAntecedenteFun" type="text" id="numeroAntecedenteFun" class="ani-normalgrisdiez noPaste" tabindex="26" size="20" maxlength="25" value="${rd.getNumAntecedente()}"></td>
                                    </tr>
                                </table>

                            </div>
                            <div id="divCliHos">
                                <table width="622" border="0" cellpadding="0" cellspacing="0">
                                    <tr>
                                        <td colspan="2" class="ani-normal">
                                            <h2><fmt:message key="rd.subtitulo.adicionales" bundle="${defuncionLang}"/></h2>
                                            <hr>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td width="220" class="ani-normal"><label for="certificadoMedicoCli">*&nbsp;<fmt:message key="rd.expedirrd.label.numerocertificado" bundle="${defuncionLang}"/></label></td>
                                        <td width="402" bgcolor="#EEEEEE">
                                            <input name="certificadoMedicoCli" type="text" id="certificadoMedicoCli" class="ani-normalgrisdiez noPaste" tabindex="24" size="20" maxlength="25" value="${rd.getNumAntecedente()}">
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><label for="fechaCertificadoCli">*&nbsp;<fmt:message key="rd.expedirrd.label.fechacertificado" bundle="${defuncionLang}"/></label></td>
                                        <td bgcolor="#EEEEEE">
                                            <input name="fechaCertificadoCli" type="text" id="fechaCertificadoCli" class="ani-normalgrisdiez datePicker noPaste" onKeyUp="this.value = formateafecha(this.value);" onBlur="validafecha(this.value, 'fechadef');
                validarFechasRD(2);
                validarFechasRD(10);" tabindex="25" size="12" maxlength="10">
                                            <label>(dd/mm/aaaa)</label>
                                            <script>cambiarFomatoFecha('${rd.getFechaAntecedente()}', "fechaCertificadoCli", "value");

                                            </script>
                                        </td>
                                    </tr>
                                </table>
                                <hr>
                            </div>
                            <div id="divFisAlc">
                                <table width="866" border="0" cellpadding="0" cellspacing="0">
                                    <tr>
                                        <td colspan="4" class="ani-normal">
                                            <h2><fmt:message key="rd.subtitulo.adicionales" bundle="${defuncionLang}"/></h2> 
                                            <hr>
                                        </td>
                                    </tr> 
                                    <tr>
                                        <td class="ani-normal"><label for="diligenciaFis">*&nbsp;<fmt:message key="rd.expedirrd.label.diligencia" bundle="${defuncionLang}"/></label></td>
                                        <td  bgcolor="#EEEEEE">
                                            <div id="Fis">

                                            </div>   
                                        </td>
                                        <td class="ani-normal"><label for="fechaDiligenciaFis">*&nbsp;<fmt:message key="rd.expedirrd.label.fechadiligencia" bundle="${defuncionLang}"/></label></td>
                                        <td  bgcolor="#EEEEEE">
                                            <input name="fechaDiligenciaFis" type="text" id="fechaDiligenciaFis" 
                                                   class="ani-normalgrisdiez datePicker noPaste" onKeyUp="this.value = formateafecha(this.value);" 
                                                   onBlur="validafecha(this.value, 'fechadef'); validarFechasRD(6); validarFechasRD(8); validarFechasRD(11);" 
                                                   tabindex="23" size="12" maxlength="10">
                                            <label>(dd/mm/aaaa)</label>
                                            <script>
                                                cambiarFomatoFecha('${rd.getFechaDiligencia()}', "fechaDiligenciaFis", "value");
                                            </script>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><label for="antecedentefis">*&nbsp;<fmt:message key="rd.expedirrd.label.antecedente" bundle="${defuncionLang}"/></label></td>
                                        <td bgcolor="#EEEEEE">
                                            <div id="tipoAntecedenteFis" >
                                                <select name="antecedentefis" id="antecedentefis" class="ani-normalgrisdiez" tabindex="23">
                                                    <option value="">Seleccione...</option>
                                                </select>
                                            </div>
                                        </td>
                                        <td class="ani-normal"></td>
                                        <td  bgcolor="#EEEEEE"></td>
                                    </tr>
                                    <tr>
                                        <td class="ani-normal"><label for="fechaAntecedenteFis">*&nbsp;<fmt:message key="rd.expedirrd.label.fechaantecedente" bundle="${defuncionLang}"/></label></td>
                                        <td bgcolor="#EEEEEE">
                                            <input name="fechaAntecedenteFis" type="text" id="fechaAntecedenteFis" 
                                                   class="ani-normalgrisdiez datePicker noPaste" 
                                                   onKeyUp="this.value = formateafecha(this.value);" onBlur="validafecha(this.value, 'fechadef'); validarFechasRD(12); validarFechasRD(15); validarFechasRD(11);" 
                                                   tabindex="23" size="12" maxlength="10">
                                            <label>(dd/mm/aaaa)</label>
                                            <script>
                                                cambiarFomatoFecha('${rd.getFechaAntecedente()}', "fechaAntecedenteFis", "value");
                                            </script>
                                        </td>
                                        <td class="ani-normal"><label for="numeroAntecedenteFis">*&nbsp;<fmt:message key="rd.expedirrd.label.numeroantecedente" bundle="${defuncionLang}"/></label></td>
                                        <td bgcolor="#EEEEEE"><input name="numeroAntecedenteFis" type="text" id="numeroAntecedenteFis" class="ani-normalgrisdiez noPaste" tabindex="26" size="20" maxlength="25" value="${rd.getNumAntecedente()}"></td>
                                    </tr>
                                </table>
                                <br>
                                <div id="divCerMed"  style="display: none">       
                                    <table width="866" border="0" cellpadding="0" cellspacing="0">
                                        <tr>
                                            <td class="ani-normal"><label for="certificadoMedicoFis"><fmt:message key="rd.expedirrd.label.numerocertificado" bundle="${defuncionLang}"/></label></td>
                                            <td  bgcolor="#EEEEEE">
                                                <input name="certificadoMedicoFis" type="text" id="certificadoMedicoFis" 
                                                       class="ani-normalgrisdiez noPaste" tabindex="29" size="20" maxlength="20" 
                                                       value="${rd.getCerMedicoSentencia()}">
                                            </td>
                                            <td class="ani-normal"><label for="fechaCertificadoFis"><fmt:message key="rd.expedirrd.label.fechacertificado" bundle="${defuncionLang}"/></label></td>
                                            <td bgcolor="#EEEEEE">
                                                <input name="fechaCertificadoFis" type="text" id="fechaCertificadoFis" 
                                                       class="ani-normalgrisdiez datePicker noPaste" 
                                                       onKeyUp="this.value = formateafecha(this.value);" 
                                                       onBlur="validafecha(this.value, 'fechadef'); validarFechasRD(3); validarFechasRD(5); validarFechasRD(8);" tabindex="28" size="12" maxlength="10">
                                                <label>(dd/mm/aaaa)</label>
                                                <script>cambiarFomatoFecha('${rd.getFechaCerMedicoSentencia()}', "fechaCertificadoFis", "value");

                                                </script>
                                            </td>
                                        </tr>
                                    </table>
                                </div>        
                            </div>
                        </div>
                    </div>
                </form>
            </div>
            <!-- end .container -->
        </div>
    </body>
    <script>

        delay();
        function delay() {
            getAntecedente('tipoAntecedenteFis', 23, '${rd.getDocAntecedente()}', '${rd.getDiligencia()}', 'Fis');
            setTimeout('afterFiveSeconds()', 3000)
        }

        function afterFiveSeconds() {
            getAntecedente('tipoAntecedenteFun', 23, '${rd.getDocAntecedente()}', '${rd.getDiligencia()}', 'Fun');
        }




    </script>
</html>