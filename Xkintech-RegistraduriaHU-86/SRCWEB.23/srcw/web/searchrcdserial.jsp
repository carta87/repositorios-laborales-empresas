<%-- 
    Document    : searchrcdserial
    Created on  : 22/01/2013, 08:44:27 AM
    Author      : Leonardo Reyes - IDSYSTEM
    Función     :

    Modificacion:   Se añaden las cabeceras y parametros csrf.
    Autor:          Jose Polo
    Fecha:          23/10/2018
--%>

<%@page contentType="text/html"%>
<%@page pageEncoding="iso-8859-1"%>
<%@page language="java" errorPage="" %>

<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=iso-8859-1">
        <meta http-equiv="pragma" content="no-cache">
        <meta http-equiv="cache-control" content="no-cache">
        <meta http-equiv="expires" content="0">
        <meta name="_csrf" content="${_csrf.token}"/>
        <meta name="_csrf_header" content="${_csrf.headerName}"/>
        <title>Untitled Document</title>
        <script type="text/javascript" src="js/jquery-1.8.3.min.js"></script>
        <link href="styles/styles_ani.css" rel="stylesheet" type="text/css">
        <link href="styles/form_styles.css" rel="stylesheet" type="text/css">
        
        <% if (request.getParameter("mensajeRespuesta") != null && !request.getParameter("mensajeRespuesta").isEmpty()) { %>
            <script type="text/javascript">
                alert('<%=request.getParameter("mensajeRespuesta")%>');
            </script>
        <% } %>
    </head>
    
    <body onload="showDatos(${param.existe})">
        <div class="container">
            <div class="content"> 
                <h1>Buscar Serial</h1>
                <form action="buscarrcd" method="post" name="searchrcdserial" onsubmit="">
                    <hr>
                    <p>
                        <input type="submit" name="verificar" id="verificar" value="B-Buscar" accesskey="V" tabindex="98" >
                        <input type="hidden" name="modulo" id="modulo" value="${param.modulo}"/>
                        <input type="hidden" name="item" id="item" value="${param.item}"/>
                        
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                    </p>
                    <hr>
                    <div>
                        <table width="700" border="0" cellpadding="0" cellspacing="0">
                            <tr>
                                <td width="130" class="ani-normal">
                                    <label for="serial">Serial</label>
                                </td>
                                <td width="570" bgcolor="#EEEEEE">
                                    <input name="serial" type="text" id="serial" tabindex="1" value="${param.serial}" maxlength="11" >
                                </td>
                            </tr>
                       </table>
                    </div>
                    <hr>
                    <div id="datosserial" style="display:none">
                        <table width="700" border="0" cellpadding="0" cellspacing="0">
                            <tr>
                                <td width="130" class="ani-normal">Clase Documento:</td>
                                <td width="570" bgcolor="#EEEEEE">
                                    ${param.claseDoc}&nbsp;&nbsp;&nbsp;&nbsp;
                                    N&uacute;mero Documento:&nbsp;&nbsp;${param.numDoc}
                                </td>
                            </tr>
                            <tr>
                                <td width="130" class="ani-normal">Nombres Fallecido:</td>
                                <td width="570" bgcolor="#EEEEEE">${param.nombres}</td>
                            </tr>
                            <tr>
                                <td width="130" class="ani-normal">Fecha Defunci&oacute;n:</td>
                                <td width="570" bgcolor="#EEEEEE">${param.fechadef}</td>
                            </tr>
                            <tr>
                                <td width="130" class="ani-normal">Lugar Defunci&oacute;n:</td>
                                <td width="570" bgcolor="#EEEEEE">
                                    ${param.paisdef}&nbsp;&nbsp;
                                    ${param.dptodef}&nbsp;&nbsp;
                                    ${param.mundef}&nbsp;&nbsp;
                                    ${param.corrdef}
                                </td>
                            </tr>
                        </table>
                        <hr>
                    </div>
                </form>
            </div>
          <!-- end .container -->
        </div>
        <script type="text/javascript">
            function showDatos(mostrar) {
                if (mostrar != null && mostrar == 1) {
                    document.getElementById('datosserial').style.display = "";
                } else {
                    document.getElementById('datosserial').style.display = "none";
                }
            }
        </script>
    </body>
</html>