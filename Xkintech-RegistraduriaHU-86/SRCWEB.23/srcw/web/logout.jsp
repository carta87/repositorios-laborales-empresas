<%-- 
    Document    : logout
    Created on  : 16/12/2012, 08:01:54 PM
    Author      : Leonardo Reyes - IDSYSTEM
    Función     :
--%>

<%@page contentType="text/html" %>
<%@page pageEncoding="iso-8859-1"%>

<%@page import="co.gov.rnec.srcw.tools.security.*" %>
<%@page import="javax.servlet.http.*"%>

<% AuditoriaANI.logoutSession(request.getSession(true));%>

<script type="txt/javascript">
    close();
</script>

<% response.sendRedirect("index.jsp"); %>
