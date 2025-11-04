/**
 * Usado para cargar la informacion existente en la tabla infreportefacturacion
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
 * - item: codigo de la opcion
 */
function cargarDatosRep(item) {
    $.ajax({
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "RepFacturacion",
        data: "item=" + item + "&operacion=VL-1",
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function(datos) {
            if (!datos.replace(/\r?\n|\r/g, "") == "") {
                //datos = datos.replace(/\r?\n|\r/g, "");
                var json = JSON.parse(datos.replace(/\r?\n|\r/g, ""));
                
                document.getElementById("id").value = json.datos[0].id;
                document.getElementById("CodigoOficio").value = json.datos[0].CodigoOficio;
                document.getElementById("asunto").value = json.datos[0].asunto;
                document.getElementById("parrafoUno").value = json.datos[0].parrafoUno;
                document.getElementById("parrafoDos").value = json.datos[0].parrafoDos;
                document.getElementById("directorFinanciero").value = json.datos[0].directorFinanciero;
                cambiarSelect("tipoNombramientoDirFinanciero", json.datos[0].tipoNombramientoDirFinanciero);
                document.getElementById("correoDirFinanciero").value = json.datos[0].correoDirFinanciero;
                document.getElementById("directorIdentificacion").value = json.datos[0].directorIdentificacion;
                cambiarSelect("tipoNombramientoDirIdentificacion", json.datos[0].tipoNombramientoDirIdentificacion);
                document.getElementById("correoDirIdentificacion").value = json.datos[0].correoDirIdentificacion;
                document.getElementById("coordinadorSoporteTecnico").value = json.datos[0].coordinadorSoporteTecnico;
                cambiarSelect("tipoNombramientoSoporte", json.datos[0].tipoNombramientoSoporte);
                document.getElementById("correoSoporte").value = json.datos[0].correoSoporte;
            }
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}


/**
 * Funci?n encargada de validar los campos obligatorios 
 * del formulario expedirreemplazorcd.jsp.
 */
function validarRepFacturacion() {


    if (document.getElementById('CodigoOficio').value == "") {
        cambiarTab('tabs-1');
        getMensajeError('gen', 'repfac.error.faltacodigooficio');
        document.getElementById('CodigoOficio').focus();
        return false;
    }
    if (document.getElementById('asunto').value == "") {
        cambiarTab('tabs-1');
        getMensajeError('gen', 'repfac.error.faltaasunto');
        document.getElementById('asunto').focus();
        return false;
    }
    if (document.getElementById('parrafoUno').value == "") {
        cambiarTab('tabs-1');
        getMensajeError('gen', 'repfac.error.faltaparrafoUno');
        document.getElementById('parrafoUno').focus();
        return false;
    }
    if (document.getElementById('parrafoDos').value == "") {
        cambiarTab('tabs-1');
        getMensajeError('gen', 'repfac.error.faltaparrafoDos');
        document.getElementById('parrafoDos').focus();
        return false;
    }
    if (document.getElementById('directorFinanciero').value == "") {
        cambiarTab('tabs-1');
        getMensajeError('gen', 'repfac.error.faltadirectorFinanciero');
        document.getElementById('directorFinanciero').focus();
        return false;
    }
     if (document.getElementById('tipoNombramientoDirFinanciero').value == "-") {
        cambiarTab('tabs-1');
        getMensajeError('gen', 'repfac.error.faltatipoNombramientoDirFinanciero');
        document.getElementById('tipoNombramientoDirFinanciero').focus();
        return false;
    } 
    if (document.getElementById('correoDirFinanciero').value == "") {
        cambiarTab('tabs-1');
        getMensajeError('gen', 'repfac.error.faltacorreoDirFinanciero');
        document.getElementById('correoDirFinanciero').focus();
        return false;
    }
    if (!validarEmail(document.getElementById('correoDirFinanciero').value)) {
        cambiarTab('tabs-1');
        getMensajeError('gen', 'repfac.error.faltacorreoDirFinanciero');
        document.getElementById('correoDirFinanciero').focus();
        return false;
    }
    if (document.getElementById('directorIdentificacion').value == "") {
        cambiarTab('tabs-1');
        getMensajeError('gen', 'repfac.error.faltadirectorIdentificacion');
        document.getElementById('directorIdentificacion').focus();
        return false;
    }
     if (document.getElementById('tipoNombramientoDirIdentificacion').value == "-") {
        cambiarTab('tabs-1');
        getMensajeError('gen', 'repfac.error.faltatipoNombramientoDirIdentificacion');
        document.getElementById('tipoNombramientoDirIdentificacion').focus();
        return false;
    } 
    if (document.getElementById('correoDirIdentificacion').value == "") {
        cambiarTab('tabs-1');
        getMensajeError('gen', 'repfac.error.faltacorreoDirIdentificacion');
        document.getElementById('correoDirIdentificacion').focus();
        return false;
    }
    if (!validarEmail(document.getElementById('correoDirIdentificacion').value)) {
        cambiarTab('tabs-1');
        getMensajeError('gen', 'repfac.error.faltacorreoDirIdentificacion');
        document.getElementById('correoDirIdentificacion').focus();
        return false;
    }
    if (document.getElementById('coordinadorSoporteTecnico').value == "") {
        cambiarTab('tabs-1');
        getMensajeError('gen', 'repfac.error.faltacoordinadorSoporteTecnico');
        document.getElementById('coordinadorSoporteTecnico').focus();
        return false;
    }
     if (document.getElementById('tipoNombramientoSoporte').value == "-") {
        cambiarTab('tabs-1');
        getMensajeError('gen', 'repfac.error.faltatipoNombramientoSoporte');
        document.getElementById('tipoNombramientoSoporte').focus();
        return false;
    } 
    if (document.getElementById('correoSoporte').value == "") {
        cambiarTab('tabs-1');
        getMensajeError('gen', 'repfac.error.faltacorreoSoporte');
        document.getElementById('correoSoporte').focus();
        return false;
    }

    

    if (!validarEmail(document.getElementById('correoSoporte').value)) {
        cambiarTab('tabs-1');
        getMensajeError('gen', 'repfac.error.faltacorreoSoporte');
        document.getElementById('correoSoporte').focus();
        return false;
    }


    document.getElementById('operacion').value = "VL-2";

    return true;

}
