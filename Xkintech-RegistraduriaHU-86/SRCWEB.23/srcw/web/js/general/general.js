
/**
 * Redirige al formulario de salida del sistema.
 */
function salida() {
    window.open('logout.jsp');
}

/**
 * Convierte el texto de un elemento en minúsculas.
 * @param sElemento nombre del elemento html.
 */
function toLowerCase(sElemento) {
    var texto = document.getElementById(sElemento).value;

    document.getElementById(sElemento).value = texto.toLowerCase();
}

/**
 * Muestra al usuario el texto de parámetro recibido si este no es nulo ni vacio.
 * @param sMensaje texto a mostrar.
 */
function showMessage(sMensaje) {
    if (sMensaje != null && sMensaje != '') {
        alert(sMensaje);
    }
}

/**
 * Cambia la fuente del frame interno de la aplicación.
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
 * Jose Polo - 15/04/2019
 * 
 * @param sPage 
 * @param sMod  
 * @param sItem 
 */
function goPage(sPage, sMod, sItem) {
    var direccion = sPage + '.jsp?modulo=' + sMod;

    if (sItem != null && sItem != '') {
        direccion += '&iditem=' + sItem;
    }

    //document.getElementById("main_frame").src = direccion;

    $.ajax({
        url: direccion,
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (result) {
            $("#formulario").html(result);
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });

    return true;
}

/**
 * Muestra los elementos de un menú escogido.
 * @param sDiv nombre del submenu a mostrar.
 */
function showSubMenu(sDiv) {
    var i = 0;
    var salir = false;

    do {
        ++i;

        if (document.getElementById("divsubmenu".concat(i)) != null) {
            document.getElementById("divsubmenu".concat(i)).style.display = "none";
        } else {
            salir = true;
        }
    } while (!salir);

    if (document.getElementById(sDiv) != null) {
        document.getElementById(sDiv).style.display = "";
    }
}

/**
 * Se encarga de carga el menú disponible al usuario en el formulario.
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
 * Jose Polo - 15/04/2019
 * 
 * Modificacion
 * 
 * Se añade la captura del error y un llamado a la funcion redirigirLogin.
 * 
 * Jose Polo - 15/04/2019
 */
function cargarMenu() {
    $.ajax({
        url: "cargarmenu",
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (result) {
            $("#menu").html(result);
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

/**
 * Realiza el cargue de la información del formulario principal.
 */
function cargarBase() {
    getHora();
}

/**
 * Muestra el mensaje de error solicitado.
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
 * Jose Polo - 15/04/2019
 * 
 * @param sMod   modulo al cual pertenece el error (def=Defunción, mat=Matrimonio, nac=Nacimiento, otro valor=general.
 * @param sError identificador del error al mostrar.
 */
function getMensajeError(sMod, sError) {
    $.ajax({
        url: "mensajeerror",
        data: "modMensaje=" + sMod + "&error=" + sError,
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (result) {
            alert(result);
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

/**
 * Muestra el mensaje de error solicitado.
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
 * Jose Polo - 15/04/2019
 * 
 * Modificacion
 * 
 * Se añade la captura del error y un llamado a la funcion redirigirLogin.
 * 
 * Jose Polo - 15/04/2019
 * 
 * @param sMod       modulo al cual pertenece el error (def=Defunción, mat=Matrimonio, nac=Nacimiento, otro valor=general.
 * @param sError     identificador del error al mostrar.
 * @param parametros parametros del mensaje usados para construir el mensaje.
 */
function getMensajeErrorParametro(sMod, sError, parametros) {
    $.ajax({
        url: "mensajeerror",
        data: "modMensaje=" + sMod + "&error=" + sError + "&params=" + parametros,
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (result) {
            alert(result);
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}



/**
 * Muestra el mensaje de error solicitado.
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
 * Jose Polo - 15/04/2019
 * 
 * @param sMod       modulo al cual pertenece el error (def=Defunción, mat=Matrimonio, nac=Nacimiento, otro valor=general.
 * @param sError     identificador del error al mostrar.
 * @param parametros parametros del mensaje usados para construir el mensaje.
 * @param campo      nombre del campo oculto donde se guardafra el mensaje.
 */
function cagarMensajeError(sMod, sError, parametros, campo) {
    $.ajax({
        url: "mensajeerror",
        data: "modMensaje=" + sMod + "&error=" + sError + "&params=" + parametros,
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (result) {
            document.getElementById(campo).value = result;
            return result;
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
    return '';
}

/**
 * Selecciona un elemento de ua lista desplegable a partir de la etiqueta value
 * Leonardo Herrera.
 * @param control Nombre de la lista desplegable
 * @param valor valor a buscar
 */
function cambiarSelect(control, valor) {
    var control1 = document.getElementById(control);
    for (var i = 0; i < control1.options.length; i++) {
        if (control1.options[i].value == valor) {
            if (control1.selectedIndex != i) {
                control1.selectedIndex = i;
            }
            break;
        }
    }
}


/**
 * Valida si un dato se encuentra dentro de las opciones disponibles en un control tipo Select
 * Leonardo Herrera.
 * @param control Nombre de la lista desplegable
 * @param valor valor a buscar
 */
function  validarSelect(control, valor) {
    var existe = false;
    var control1 = document.getElementById(control);
    for (var i = 0; i < control1.options.length; i++) {

        if (control1.options[i].value == valor) {
            existe = true;
            break;
        }
    }
    return existe;
}


/**
 * Cancela un proceso en el sistema y redirije a la pagina inicial de la aplicación.
 * Leonardo Reyes - 2013-05-14.
 */
function cancelarProceso() {
    window.location = 'index.jsp';
}

/**
 * Usado pata cambiar de tab.
 * @param tab id de la pestaña a la cual se desea ir.
 */
function cambiarTab(tab) {
    $(document).ready(function () {
        var index = $('#tabs a[href="#' + tab + '"]').parent().index();
        $('#tabs').tabs('select', index);
    });
}

/**
 * Usado pata cambiar de sub-tab.
 * @param subtab id de la pestaña a la cual se desea ir.
 */
function cambiarSubTab(subtab) {
    $(document).ready(function () {
        var index = $('#subtabs a[href="#' + subtab + '"]').parent().index();
        $('#subtabs').tabs('select', index);
    });
}

/**
 * Crea un evento para un control de formulario desde javascript
 * Leonardo Herrera.
 * @param elemento nombre del elemento en el formulario
 * @param evento evento  que se va a llamar
 * @param funcion funcion que se va a ejecutar con el evento
 */
function crearEvento(elemento, evento, funcion) {
    if (elemento.addEventListener) {
        elemento.addEventListener(evento, funcion, false);
    } else {
        elemento.attachEvent("on" + evento, funcion);
    }
}

/**
 * Función utilizada para validar la salida de un formulario sin realizar una 
 * grabación de datos.
 * @param url   url (sin extensión) a donde se redireccionara el formulario.
 * @param campo nombre del campo oculto donde se encuentra el mensaje a mostrar.
 */
function cancelarFormulario(url, campo) {
    var confirmacion = confirm(document.getElementById(campo).value);

    if (confirmacion) {
        window.location = url.concat('.jsp');
    }
    sessionStorage.clear()
}

/**
 * Función utilizada para control de ingreso de valores numericos a un campo
 * grabación de datos.
 * @param control nombre del campo para validar
 * @param evt     evento devuelto al promir cada tecla
 */
function soloNumeros(control, evt) {
    if (control.getAttribute('numberonly') == null || control.getAttribute('numberonly') == 'false') {
        return true
    }

    if (control.getAttribute('numberonly') == 'true') {
        var charCode = (evt.which) ? evt.which : event.keyCode
        if (charCode > 31 && (charCode < 48 || charCode > 57))
            return false;
    }
    return true;
}

/**
 * Función utilizada para deshabilitar todos los campos de un div
 * @param control nombre del div
 */
function deshabilitarDiv(control) {
    try {
        if (control.type == "select-one" || control.type == "select-multiple") {
            control.disabled = true;
        } else {
            control.readOnly = true;
            if (control.type == "text") {
                control.style.background = "#9FF";
            }
        }
    } catch (E) {
    }
    if (control.childNodes && control.childNodes.length > 0) {
        for (var x = 0; x < control.childNodes.length; x++) {
            deshabilitarDiv(control.childNodes[x]);
        }
    }
}

/**
 * Función utilizada para deshabilitar todos los campos de un div
 * @param control nombre del div
 */
function limpiarDiv(control) {
    try {
        if (control.type == "text") {
            control.value = "";
        }
    } catch (E) {
    }
    if (control.childNodes && control.childNodes.length > 0) {
        for (var x = 0; x < control.childNodes.length; x++) {
            limpiarDiv(control.childNodes[x]);
        }
    }
}

/**
 * Función utilizada para habilitar todos los campos de un div
 * @param control nombre del div
 */
function habilitarDiv(control) {
    try {
        if (control.type == "select-one" || control.type == "select-multiple") {
            control.disabled = false;
        } else {
            control.readOnly = false;
            if (control.type == "text") {
                control.style.background = "#fff";
            }
        }
    } catch (E) {
    }
    if (control.childNodes && control.childNodes.length > 0) {
        for (var x = 0; x < control.childNodes.length; x++) {
            habilitarDiv(control.childNodes[x]);
        }
    }
}

/**
 * Funcion para validar si una dirección de 
 * correo tiene una sintaxis adecuada
 * @param email dirección de correo electrónico a validar.
 */
function validarEmail(email) {
    if (/^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\.([a-zA-Z]{2,4})+$/.test(email)) {
        return (true)
    } else {
        return (false);
    }
}

/**
 * LLena un combo a partir de dos cadenas de datos y valores
 * @param campo nombre del campo para llenar
 * @param valores cadena de valores
 * @param datos  cadena de datos
 * @param separador  Separador de campos
 * 
 * Leonardo Reyes - 2013-04-26.
 */
function poblarCmbArray(campo, valores, datos, separador) {
    if (datos != '') {
        var select;
        var newOption;
        var valoresArray = valores.split(separador);
        var datosArray = datos.split(separador);

        select = document.getElementById(campo);

        for (i = 0; i < datosArray.length; i++) {
            newOption = document.createElement("option");
            newOption.value = valoresArray[i];
            newOption.text = datosArray[i];

            try {
                // for IE earlier than version 8
                select.add(newOption, select.options[null]);
            } catch (e) {
                select.add(newOption, null);
            }
        }
    }
}

function soloNumerosGuion(e) {
    tecla = (document.all) ? e.keyCode : e.which;

    //Tecla de retroceso para borrar, siempre la permite
    if (tecla == 8) {
        return true;
    }

    // Patron de entrada, en este caso solo acepta numeros
    patron = /[-0-9]/;
    tecla_final = String.fromCharCode(tecla);
    return patron.test(tecla_final);
}

/**
 * Ejecuta una petición AJAX para validar la tupla gruposanguíneo - factor RH.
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
 * Jose Polo - 15/04/2019
 * 
 * @param grupoFrm
 *        campo del formulario con el grupo sanguíneo seleccionado.
 * 
 * @param factorFrm
 *        campo del formulario con el factor RH seleccionado.
 */
function validarGrupoSang(grupoFrm, factorFrm) {
    var grupo = document.getElementById(grupoFrm).value;
    var factor = document.getElementById(factorFrm).value;

    if (grupo !== '' && factor !== '-1') {
        $.ajax({
            type: "GET",
            dataType: "html",
            contentType: "application/x-www-form-urlencoded",
            ifModified: true,
            url: "valgruposang",
            data: "gs=" + grupo + "&frh=" + (factor === '+' ? "P" : factor),
            beforeSend: function (xhr) {
                var csrfToken = $("meta[name='_csrf']").attr("content"); 
                var csrfHeader = $("meta[name='_csrf_header']").attr("content");
                xhr.setRequestHeader(csrfHeader, csrfToken);
            },
            success: function (datos) {
                if (datos.trim() !== 'true') {
                    alert(datos);
                    document.getElementById(grupoFrm).value = '';
                    document.getElementById(factorFrm).value = '-1';
                }
            },
            error: function(xhr){
                redirigirLogin(xhr);
            }
        });
    }
}

/**
 * Muestra mensaje de confirmacion para poder guardar rangos escritos por pantalla
 * 
 * @param pantalla
 *        campo del formulario las 2 ultimas letras del ID campo.
 * 
 */
function confirmarGuardadoRangos(pantalla) {

    var mensaje = '';
    var codOficina = document.getElementById("form:sprci_codOfi" + pantalla).innerHTML;

    if (pantalla === 'Fl') {

        var periodo = document.getElementById("form:sprci_periodo" + pantalla).value;
        var numLibro = document.getElementById("form:sprci_numLibro" + pantalla).value;
        mensaje = 'Se\u00F1or usuario, \u00BFDesea asignar el periodo ' + periodo + ' al ultimo folio utilizado  ' + numLibro + ', para la oficina ' + codOficina + '?';

    } else {

        var valorInicial = document.getElementById("form:sprci_serini" + pantalla).value;
        var valorFinal = document.getElementById("form:sprci_serfin" + pantalla).value;

        if (pantalla === 'Nu') {

            var ultimoUtilizado = document.getElementById("form:sprci_serUlt" + pantalla).value;
            var valorInicialMenosUno = "" + valorInicial - 1 + "";                              
            var ultimoUtilizadoF = parseInt(ultimoUtilizado);
            var valorInicialMenosUnoF = parseInt(valorInicialMenosUno);
            var valorFinalF = parseInt(valorFinal);
            
            if ((ultimoUtilizadoF < valorInicialMenosUnoF) || (ultimoUtilizadoF > valorFinalF)) {
                mensaje = 'El ultimo NUIP utilizado debe ser anterior en 1 al NUIP Inicial o debe estar dentro del rango de NUIP Inicial y NUIP Final.';
                alert(mensaje);
                return false;
            }

        }

        mensaje = 'Se\u00F1or usuario, \u00BFDesea asignar el rango desde ' + valorInicial + ' al ' + valorFinal + ', para la oficina ' + codOficina + '?';

    }

    if (confirm(mensaje)) {
        return true;
    } else {
        return false;
    }

}


/**
 * Resetea valores de pantalla para poder realizar accion de regresar
 * 
 * @param pantalla
 *        campo del formulario las 2 ultimas letras del ID campo.
 * 
 */
function resetter(pantalla) {

    if (pantalla === 'Ri') {
        document.getElementById("form:sprci_tipreg" + pantalla).innerHTML = '';
        document.getElementById("form:sprci_estado" + pantalla).innerHTML = '';
    } else if (pantalla === 'Rd') {
        document.getElementById("form:sprci_tipreg" + pantalla).innerHTML = '';
        document.getElementById("form:sprci_serUlt" + pantalla).value = '';
        document.getElementById("form:sprci_estado" + pantalla).innerHTML = '';
    } else if (pantalla === 'Nu') {
        document.getElementById("form:sprci_serUlt" + pantalla).value = '';
        document.getElementById("form:sprci_estado" + pantalla).innerHTML = '';
    } else if (pantalla === 'Fl') {
        document.getElementById("form:sprci_periodo" + pantalla).value = '';
        document.getElementById("form:sprci_numLibro" + pantalla).value = '';
    }

    document.getElementById("form:sprci_serini" + pantalla).value = '';
    document.getElementById("form:sprci_serfin" + pantalla).value = '';
    document.getElementById("form:sprci_observ" + pantalla).value = '';
}



jQuery(document).ready(function() {
   $( ".footer_open" ).click(function() {
     $( this ).toggleClass( "footer_close" );
     $( '.footer_main' ).toggleClass( "footer_visible" );
  });
  
   $( ".footer_open" ).click();
  
  
  
});

$(document).ready(function() {
    $(".scrollLeft").click(function(event){
        $('ul.menu').animate({scrollLeft: '+=50px'}, 200);
    });
    $(".scrollRight").click(function(event){
        $('ul.menu').animate({scrollLeft: '-=50px'}, 200);
    });
});
//
//$(window).scroll(function(event){
//   var st = $(this).scrollTop();
//   if (st > lastScrollTop){
//       // downscroll code
//       document.getElementById("Ventana").style.display = "none"
//   } else {
//      // upscroll code
//      document.getElementById("Ventana").style.display = "inline"
//   }
//   lastScrollTop = st;
//});

/**
 * Comprueba si el codigo de error enviado es 900 y en caso afirmativo
 * redirige el usuario a la pagina de login.
 * 
 * Jose Polo - 15-04-2019
 * 
 * @param {type} xhr
 */
function redirigirLogin(xhr){
    if(xhr.status === 900){
        window.location='signin.jsp';
    }
}
/**
 * Muestra las alerta tipo nota en la pantalla
 * 
 * Cristhian Pinillos - 27-10-2022
 * 
 * @param sMod   modulo al cual pertenece el error (def=Defunción, mat=Matrimonio, nac=Nacimiento, otro valor=general.
 * @param sError identificador del mensaje a mostrar.
 */
function mostrarNota(sMod, sError) {
    $.ajax({
        url: "mensajeerror",
        data: "modMensaje=" + sMod + "&error=" + sError,
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content");
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (result) {
            $('.mensaje-advertencia-contenido-hu51').html(result);
            $('.mensaje-advertencia-hu51').show().fadeIn();
        },  
        error: function (xhr) {
            redirigirLogin(xhr);
        }
    });

}
