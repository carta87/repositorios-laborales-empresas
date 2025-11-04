/* 
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * Ejecuta un código ajax para obtener el listado de países.
 * 
 * Modificacion
 * 
 * Se añade el envio de parametros csrf en la peticion ajax.
 * 
 * Jose Polo - 23/10/2018
 * 
 * Modificacion
 * 
 * Se añade la captura del error y un llamado a la funcion redirigirLogin.
 * 
 * Jose Polo - 16/04/2019
 * 
 * @param sNombre
 *        palabra con la que termina el nombre del div en el cual se cargara el listado de paises.
 * @param sOrden
 *        orden de tabulación del listado.
 * @param sSeleccionado
 *        valor seleccionado del listado.
 * @param deshabilitado
 *        indica si se deshabilita el campo o no.
 */
function getListadoPaises(sNombre, sOrden, sSeleccionado, deshabilitado) {
    deshabilitado = deshabilitado || false;
    $.ajax({
        async:false,    
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "buscarpaises",
        data:"nombrefrm=" + sNombre + "&orden=" + sOrden + "&seleccionado=" + sSeleccionado,
        beforeSend: function(xhr) {
            document.getElementById('divpais' + sNombre).innerHTML = '<img src="images/ajax-loader.gif">';
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function(datos) {
            var respuesta = datos.split("@@@");
            
            if (respuesta[0] === "P") {
                document.getElementById('divpais' + sNombre).innerHTML = respuesta[1];
                
                document.getElementById('pais' + sNombre).setAttribute("onchange", '');
                deshabilitado === true ? document.getElementById('pais' + sNombre).setAttribute("disabled", deshabilitado):null;
                var str = '';
                
                if (document.getElementById('divdepartamento' + sNombre) !== null) {
                    str =  ' getListadoDepartamento(\'' + sNombre + '\', ' + ++sOrden + 
                           ', this.value, ' + sSeleccionado + ');';
                    
                    document.getElementById('pais' + sNombre).setAttribute("onchange", str);
                }
            } else {
                alert(respuesta[1]);
                //window.location = 'index.jsp';
            }
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

/**
 * Ejecuta un código ajax para optener el listado de departamentos.
 * 
 * Modificacion
 * 
 * Se añade el envio de parametros csrf en la peticion ajax.
 * 
 * Jose Polo - 23/10/2018
 * 
 * Modificacion
 * 
 * Se añade la captura del error y un llamado a la funcion redirigirLogin.
 * 
 * Jose Polo - 16/04/2019
 * 
 * @param sFrm
 *        palabra con la que termina el nombre del div en el cual se cargara el listado de departamentos.
 * @param sOrden
 *        orden de tabulación del listado.
 * @param sPais
 *        código del país al cual pertenece el departamento.
 * @param sSeleccionado
 *        valor seleccionado del listado.
 * @param deshabilitado
 *        indica si se deshabilita el campo o no.
 */
function getListadoDepartamento(sFrm, sOrden, sPais, sSeleccionado, deshabilitado) {
    deshabilitado = deshabilitado || false;
    if (sPais !== ''){
        $.ajax({
            async:false,    
            type: "POST",
            dataType: "html",
            contentType: "application/x-www-form-urlencoded",
            ifModified: true,
            url: "buscardeptos",
            data: "nombrefrm=" + sFrm + "&pais=" + sPais + "&orden=" + sOrden + "&seleccionado=" + sSeleccionado,
            beforeSend: function(xhr) {
                document.getElementById('divdepartamento' + sFrm).innerHTML = '<img src="images/ajax-loader.gif">';
                var csrfToken = $("meta[name='_csrf']").attr("content"); 
                var csrfHeader = $("meta[name='_csrf_header']").attr("content");
                xhr.setRequestHeader(csrfHeader, csrfToken);
            },
            success: function(datos) {
                if (datos !== '') {
                var respuesta = datos.split("@@@");
                
                if (respuesta[0] === "D") {
                    document.getElementById('divdepartamento' + sFrm).innerHTML = respuesta[1];
                    
                    document.getElementById('departamento' + sFrm).setAttribute("onchange", '');
                    deshabilitado === true ? document.getElementById('departamento' + sFrm).setAttribute("disabled", deshabilitado):null;
                    var str = '';
                    
                    if (document.getElementById('divmunicipio' + sFrm) !== null) {
                        if (document.getElementById('departamento' + sFrm).length > 1) {
                            str =  ' getListadoMunicipio(\'' + sFrm + '\', ' + ++sOrden + ', ' + 
                                sSeleccionado + ', document.getElementById(\'pais' + sFrm + '\').value, ' + 
                                ' this.value);';
                            
                            document.getElementById('departamento' + sFrm).setAttribute("onchange", str);
                        } else {
                            getListadoMunicipio(sFrm, ++sOrden, 0, sPais, document.getElementById('departamento' + sFrm).value, deshabilitado);
                        }
                    }
                } else {
                    alert(respuesta[1]);
                    //window.location = 'index.jsp';
                }
               }
            },
            error: function(xhr){
                redirigirLogin(xhr);
            }
        });
    }
}

/**
 * Ejecuta un código ajax para optener el listado de departamentos.
 * 
 * Modificacion
 * 
 * Se añade el envio de parametros csrf en la peticion ajax.
 * 
 * Jose Polo - 23/10/2018
 * 
 * Modificacion
 * 
 * Se añade la captura del error y un llamado a la funcion redirigirLogin.
 * 
 * Jose Polo - 16/04/2019
 * 
 * @param sFrm
 *        palabra con la que termina el nombre del div en el cual se cargara el listado de departamentos.
 * @param sOrden
 *        orden de tabulación del listado.
 * @param sPais
 *        código del país al cual pertenece el departamento.
 * @param sSeleccionado
 *        valor seleccionado del listado.
 * @param deshabilitado
 *        indica si se deshabilita el campo o no.
 * @param mpio
 *        código del municipio.
 */
function getListadoDepartamentoMpio(sFrm, sOrden, sPais, sSeleccionado, deshabilitado, mpio) {
    deshabilitado = deshabilitado || false;
    if (sPais > 0) {
        $.ajax({
            async:false,    
            type: "POST",
            dataType: "html",
            contentType: "application/x-www-form-urlencoded",
            ifModified: true,
            url: "buscardeptos",
            data: "nombrefrm=" + sFrm + "&pais=" + sPais + "&orden=" + sOrden + "&seleccionado=" + sSeleccionado,
            beforeSend: function(xhr) {
                document.getElementById('divdepartamento' + sFrm).innerHTML = '<img src="images/ajax-loader.gif">';
                var csrfToken = $("meta[name='_csrf']").attr("content"); 
                var csrfHeader = $("meta[name='_csrf_header']").attr("content");
                xhr.setRequestHeader(csrfHeader, csrfToken);
            },
            success: function(datos) {
                var respuesta = datos.split("@@@");
                
                if (respuesta[0] === "D") {
                    document.getElementById('divdepartamento' + sFrm).innerHTML = respuesta[1];
                    
                    document.getElementById('departamento' + sFrm).setAttribute("onchange", '');
                    deshabilitado === true ? document.getElementById('departamento' + sFrm).setAttribute("disabled", deshabilitado):null;
                    var str = '';
                    
                    if (document.getElementById('divmunicipio' + sFrm) !== null) {
                        if (document.getElementById('departamento' + sFrm).length > 1) {
                            str =  ' getListadoMunicipio(\'' + sFrm + '\', ' + ++sOrden + ', ' + 
                                sSeleccionado + ', document.getElementById(\'pais' + sFrm + '\').value, ' + 
                                ' this.value);';
                            
                            document.getElementById('departamento' + sFrm).setAttribute("onchange", str);
                        } else {
                            getListadoMunicipio(sFrm, ++sOrden, mpio, sPais, document.getElementById('departamento' + sFrm).value, deshabilitado);
                        }
                    }
                } else {
                    alert(respuesta[1]);
                    //window.location = 'index.jsp';
                }
            },
            error: function(xhr){
                redirigirLogin(xhr);
            }
        });
    } else  if (deshabilitado) {
        document.getElementById('departamento' + sFrm).setAttribute("disabled", deshabilitado);
    }
}

/**
 * Ejecuta un código ajax para optener el listado de municipios.
 * 
 * Modificacion
 * 
 * Se añade el envio de parametros csrf en la peticion ajax.
 * 
 * Jose Polo - 23/10/2018
 * 
 * Modificacion
 * 
 * Se añade la captura del error y un llamado a la funcion redirigirLogin.
 * 
 * Jose Polo - 16/04/2019
 * 
 * @param sFrm
 *        palabra con la que termina el nombre del div en el cual se cargara el listado de municipios.
 * @param sOrden
 *        orden de tabulación del listado.
 * @param sSeleccionado
 *        valor seleccionado del listado.
 * @param sPais
 *        código del país al cual pertenece el municipio.
 * @param sDpto
 *        código del departamento al cual pertenece el municipio.
 * @param deshabilitado
 *        indica si se deshabilita el campo o no.
 */
function getListadoMunicipio(sFrm, sOrden, sSeleccionado, sPais, sDpto, deshabilitado) {
    deshabilitado = deshabilitado || false;
    if (sDpto >= 0) {
        $.ajax({
            async: false,
            type: "POST",
            dataType: "html",
            contentType: "application/x-www-form-urlencoded",
            url: "buscarmpios",
            data: "nombrefrm=" + sFrm + "&pais=" + sPais + "&dpto=" + sDpto + "&orden=" + sOrden + "&seleccionado=" + sSeleccionado,
            beforeSend: function(xhr) {
                document.getElementById('divmunicipio' + sFrm).innerHTML = '<img src="images/ajax-loader.gif">';
                var csrfToken = $("meta[name='_csrf']").attr("content"); 
                var csrfHeader = $("meta[name='_csrf_header']").attr("content");
                xhr.setRequestHeader(csrfHeader, csrfToken);
            },
            success: function(datos) {
                if (datos !== '') {
                    var respuesta = datos.split("@@@");
                    
                    if (respuesta[0] === "M") {
                        document.getElementById('divmunicipio' + sFrm).innerHTML = respuesta[1];
                        
                        document.getElementById('municipio' + sFrm).setAttribute("onchange", '');
                        deshabilitado ? document.getElementById('municipio' + sFrm).setAttribute("disabled", deshabilitado) : null;
                        var str = '';
                        
                        if (document.getElementById('divcorregimiento' + sFrm) !== null) {
                            str =  ' getListadoCorregimientos(\'' + sFrm + '\', ' + ++sOrden + ', ' + 
                                   sSeleccionado + ', ' + 
                                   'document.getElementById(\'departamento' + sFrm + '\').value, this.value);';
                           
                            document.getElementById('municipio' + sFrm).setAttribute("onchange", str);
                            
                            /*if (sSeleccionado > 0) {
                                getListadoCorregimientos(sFrm, ++sOrden, 0, sDpto, sSeleccionado, deshabilitado);
                            }*/
                        }
                    } else {
                        alert(respuesta[1]);
                        //window.location = 'index.jsp';
                    }
                }
            },
            error: function(xhr){
                redirigirLogin(xhr);
            }
        });
    }
}

/**
 * Ejecuta un código ajax para optener el listado de corregimientos.
 * 
 * Modificacion
 * 
 * Se añade el envio de parametros csrf en la peticion ajax.
 * 
 * Jose Polo - 23/10/2018
 * 
 * Modificacion
 * 
 * Se añade la captura del error y un llamado a la funcion redirigirLogin.
 * 
 * Jose Polo - 16/04/2019
 * 
 * @param sFrm
 *        palabra con la que termina el nombre del div en el cual se cargara el listado de corregimientos.
 * @param sOrden
 *        orden de tabulación del listado.
 * @param sSeleccionado
 *        valor seleccionado del listado.
 * @param sDpto
 *        código del departamento al cual pertenece el corregimientos.
 * @param sMun
 *        código del municipio al cual pertenece el corregimientos.
 * @param deshabilitado
 *        indica si se deshabilita el campo o no.
 */
function getListadoCorregimientos(sFrm, sOrden, sSeleccionado, sDpto, sMun, deshabilitado) {
    deshabilitado = deshabilitado || false;
    if (sMun !== ''){
        $.ajax({
            async: true,
            type: "POST",
            dataType: "html",
            contentType: "application/x-www-form-urlencoded",
            url: "buscarcorreg",
            data: "nombrefrm=" + sFrm + "&dpto=" + sDpto + "&mun=" + sMun + "&orden=" + sOrden + "&seleccionado=" + sSeleccionado,
            beforeSend: function(xhr) {
                document.getElementById('divcorregimiento' + sFrm).innerHTML = '<img src="images/ajax-loader.gif">';
                var csrfToken = $("meta[name='_csrf']").attr("content"); 
                var csrfHeader = $("meta[name='_csrf_header']").attr("content");
                xhr.setRequestHeader(csrfHeader, csrfToken);
            },
            success: function(datos) {
                var respuesta = datos.split("@@@");
                
                if (respuesta[0] === "C") {
                    document.getElementById('divcorregimiento' + sFrm).innerHTML = respuesta[1];
                    deshabilitado === true ? document.getElementById('corregimiento' + sFrm).setAttribute("disabled", deshabilitado):null;
                    document.getElementById('corregimiento' + sFrm).value = sSeleccionado;
                } else {
                    alert(respuesta[1]);
                    //window.location = 'index.jsp';
                }
            },
            error: function(xhr){
                redirigirLogin(xhr);
            }
        });
    }
}