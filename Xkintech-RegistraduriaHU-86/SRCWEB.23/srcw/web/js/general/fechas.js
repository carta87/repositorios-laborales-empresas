/**
 * Verifica si el valor es numerico
 */

/**
 * Ejecuta un código ajax para optener la fecha del servidor.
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
 * @param sFrm campo donde se almacena la fecha.
 */
function fechaActualServidor(sFrm) {
    $.ajax({
        type: "GET",
        dataType: "html",
        ifModified: true,
        url: "getfechasistema",
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (fecha) {
            document.getElementById(sFrm).value = jQuery.trim(fecha);
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

function IsNumeric(valor) {
    var log = valor.length;
    var sw = "S";
    for (x = 0; x < log; x++) {
        v1 = valor.substr(x, 1);
        v2 = parseInt(v1);
        if (isNaN(v2)) {
            sw = "N";
        }
    }
    if (sw == "S") {
        return true;
    } else {
        return false;
    }
}

/**
 * Variables utilizadas en formateafecha.
 */
var primerslap = false;
var segundoslap = false;

/**
 * Retora la hora del sistema en formato: hh:mm:ss AM|PM
 */
function getHora() {
    var digital = new Date()
    var horas = digital.getHours()
    var minutos = digital.getMinutes()
    var segundos = digital.getSeconds()
    var hora;

    var dn = "AM";

    if (horas > 12) {
        dn = "PM";
        horas = horas - 12;
    }

    if (horas == 0) {
        horas = 12;
    }

    if (minutos <= 9) {
        minutos = "0" + minutos;
    }

    if (segundos <= 9) {
        segundos = "0" + segundos;
    }

    hora = " " + horas + ":" + minutos + ":" + segundos + " " + dn;
    document.getElementById("reloj").innerHTML = getFechaCompleta() + hora;

    setTimeout(function () {
        getHora()
    }, 500);
}

/**
 * Retorna la fecha en el formato: Dia_Semana + Dia_Mes + ' de ' + Mes + ' de ' + año.
 */
function getFechaCompleta() {
    var mydate = new Date();
    var year = mydate.getYear();

    if (year < 1000) {
        year += 1900;
    }

    var day = mydate.getDay();
    var month = mydate.getMonth();
    var daym = mydate.getDate();

    if (daym < 10) {
        daym = "0" + daym;
    }

    var dayarray = new Array("Domingo", "Lunes", "Martes", "Miercoles", "Jueves", "Viernes", "Sabado");
    var montharray = new Array("Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre");

    return dayarray[day] + " " + daym + " de " + montharray[month] + " de " + year;
}


/**
 * Valida que el tamaño de la fecha sea de 10 digitos, incluyendo los (/).
 * @param sValue fecha a validar.
 * @param sName nombre del campo donde se encuentra la fecha a validar.
 */
function validafecha(sValue, sName) {
    var fecha = sValue;

    if (fecha.length < 10 && fecha.length > 0) {
        getMensajeError('', 'fecha.incompleta');

        document.getElementById(sName).value = '';
        document.getElementById(sName).focus();

        return false;
    } else if (fecha.length == 10) {
        var fechaIngresada = new Date();

        //año, mes, día
        fechaIngresada.setFullYear(fecha.substring(6, 10),
                fecha.substring(3, 5) - 1, fecha.substring(0, 2))

        var dia = fecha.substring(0, 2);
        var mes = fecha.substring(3, 5) - 1;
        var anio = fecha.substring(6, 10);

        if (fechaIngresada.getDate() != dia ||
                fechaIngresada.getMonth() != mes ||
                fechaIngresada.getFullYear() != anio) {
            getMensajeError('', 'fecha.noexiste');

            document.getElementById(sName).value = '';
            document.getElementById(sName).focus();
            document.getElementById(sName).style.background = '#fff9f3';
        }
    }

    return true;
}

/**
 * Formatea la fecha para que al ir digitando se inserte automaticamente el caracter (/) en el campo de texto
 * @param fecha fecha a formatear.
 */
function formateafecha(fecha) {
    var longitud = fecha.length;
    var dia;
    var mes;
    var ano;

    if (longitud >= 2 && primerslap == false) {
        dia = fecha.substr(0, 2);

        if (IsNumeric(dia) == true && dia <= 31 && dia != "00") {
            fecha = fecha.substr(0, 2) + "/" + fecha.substr(3, 7);
            primerslap = true;
        } else {
            fecha = "";
            primerslap = false;
        }
    }
    else {
        dia = fecha.substr(0, 1);
        if (IsNumeric(dia) == false) {
            fecha = "";
        }
        if ((longitud <= 2) && (primerslap = true)) {
            fecha = fecha.substr(0, 1);
            primerslap = false;
        }
    }
    if ((longitud >= 5) && (segundoslap == false)) {
        mes = fecha.substr(3, 2);
        if ((IsNumeric(mes) == true) && (mes <= 12) && (mes != "00")) {
            fecha = fecha.substr(0, 5) + "/" + fecha.substr(6, 4);
            segundoslap = true;
        }
        else {
            fecha = fecha.substr(0, 3);
            segundoslap = false;
        }
    }
    else {
        if ((longitud <= 5) && (segundoslap = true)) {
            fecha = fecha.substr(0, 4);
            segundoslap = false;
        }
    }
    if (longitud >= 7) {
        ano = fecha.substr(6, 4);
        if (IsNumeric(ano) == false) {
            fecha = fecha.substr(0, 6);
        }
        else {
            if (longitud == 10) {
                if ((ano == 0) || (ano < 1800) || (ano > 2300)) {
                    fecha = fecha.substr(0, 6);
                }
            }
        }
    }
    if (longitud >= 10) {
        fecha = fecha.substr(0, 10);
        dia = fecha.substr(0, 2);
        mes = fecha.substr(3, 2);
        ano = fecha.substr(6, 4);
        if ((ano % 4 != 0) && (mes == 02) && (dia > 28)) {
            fecha = fecha.substr(0, 2) + "/";
        }
    }
    return (fecha);
}

function longitudfecha(fecha) {
    var longitud = fecha.length;
    if (longitud != 10) {
        return "";
    } else {
        return fecha;
    }
}



/**
 * Formatea la hora para que al ir digitando se inserte automaticamente el 
 * caracter (:) en el campo de texto.
 * El formato de la hora es de 24 horas.
 * @param hora 
 */
function formateaHora(hora) {
    var longitud = hora.length;
    var horas;
    var minutos;

    if (longitud >= 2 && !primerslap) {
        horas = hora.substr(0, 2);

        if (IsNumeric(horas) && horas <= 23) {
            hora = hora.substr(0, 2) + ":" + hora.substr(3, 7);
            primerslap = true;
        } else {
            hora = "";
            primerslap = false;
        }
    } else {
        horas = hora.substr(0, 1);

        if (!IsNumeric(horas)) {
            hora = "";
        }

        if (longitud <= 2 && primerslap) {
            hora = hora.substr(0, 1);
            primerslap = false;
        }
    }

    if (longitud >= 3) {
        minutos = hora.substr(3, 2);

        if (!IsNumeric(minutos) || minutos > 59) {
            hora = hora.substr(0, 3);
        }
    }

    return (hora);
}

/**
 * funcion usada para convertir la fecha que ingresa el usuario a una fecha
 * @param sValue
 * @author Javier Cabrera.
 */
function getDateUser_DateSystem(sValue) {
    try {
        //var DateSystem = new Date();
        var dateSystem = new Date(01 + '/' + 01 + '/' + 1948);

        dateSystem.setYear(sValue.toString().substring(6, 10));
        dateSystem.setMonth((sValue.toString().substring(3, 5)) - 1);
        dateSystem.setDate(sValue.toString().substring(0, 2));

        return dateSystem;
    } catch (err) {
        return '';
    }
}

/**
 * Función que valida que fecha sea mayor a otra fecha.
 * 
 * Parámetros:
 * @param sFecha     fecha a validar.
 * @param sFechaBase fecha base usada en la validación.
 * 
 * Leonardo Reyes.
 */
function valFechaMayorA(sFecha, sFechaBase) {
    if (sFecha.toString().length == 10 && sFechaBase.toString().length == 10) {
        var fchIngresada = new Date();
        var fchBase = getDateUser_DateSystem(sFechaBase);
        fchIngresada = getDateUser_DateSystem(sFecha);

        if (fchIngresada <= fchBase) {
            return false;
        }
    }
    return true;
}

/**
 * Función que valida que fecha sea mayor o igual a otra fecha.
 * 
 * Parámetros:
 * @param sFecha     fecha a validar.
 * @param sFechaBase fecha base usada en la validación.
 * 
 * Leonardo Reyes.
 */
function valFechaMayorIgual(sFecha, sFechaBase) {
    if (sFecha.toString().length == 10 && sFechaBase.toString().length == 10) {
        var fchIngresada = new Date();
        var fchBase = getDateUser_DateSystem(sFechaBase);

        fchIngresada = getDateUser_DateSystem(sFecha);

        if (fchIngresada < fchBase) {
            return false;
        }
    }

    return true;
}

/**
 * Función que valida que fecha sea mayor o igual a otra fecha.
 * 
 * Parámetros:
 * @param modulo     a que modulo del sistema pertenece: def, nac, etc.
 * @param campoFecha nombre del campo que contiene la fecha a validar.
 * @param tab        identificador de la pestaña a la cual debe dirigirse el formulario.
 * 
 * Leonardo Reyes.
 */
function valFechaMenorActual(modulo, campoFecha, tab) {
    var fecha = document.getElementById(campoFecha).value;

    if (fecha.length == 10) {
        var fchActual = new Date();
        var fchBase = getDateUser_DateSystem(fecha);

        if (fchActual < fchBase) {
            if (tab != '') {
                cambiarTab(tab);
            }

            getMensajeError(modulo, 'fecha.mayoractual');
            document.getElementById(campoFecha).value = '';
            document.getElementById(campoFecha).focus();
            return false;
        }
    }

    return true;
}

/**
 * Función que valida que fecha sea mayor o igual a otra fecha usando un comando ajax.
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
 * Parámetros:
 * @param modulo a que modulo del sistema pertenece: def, nac, etc.
 * @param campoFecha nombre del campo que contiene la fecha a validar.
 * @param tab identificador de la pestaña a la cual debe dirigirse el formulario.
 * 
 * Leonardo Reyes.
 */
function valFechaMenorActualA(modulo, campoFecha, tab) {
    var fecha = document.getElementById(campoFecha).value;

    if (fecha.length == 10) {
        $.ajax({
            type: "GET",
            dataType: "html",
            ifModified: true,
            url: "getfechasistema",
            data: "&op=mA&fecha=" + fecha,
            beforeSend: function (xhr) {
                var csrfToken = $("meta[name='_csrf']").attr("content");
                var csrfHeader = $("meta[name='_csrf_header']").attr("content");
                xhr.setRequestHeader(csrfHeader, csrfToken);
            },
            success: function (validacion) {
                if (validacion == 'false') {
                    if (tab != '') {
                        cambiarTab(tab);
                    }
                    getMensajeError(modulo, 'fecha.mayoractual');
                    document.getElementById(campoFecha).value = '';
                    document.getElementById(campoFecha).focus();
                }
            },
            error: function(xhr){
                redirigirLogin(xhr);
            }
        });
    }

    return true;
}

/**
 * Valida que una hora ingresada sea menor o igual que la hora actual.
 * @param horaValidar hora ingresada por el usuario. Tiene la estructura hh:mm.
 * @param horaBase        tomada como base para realizar la valdiación.
 * 
 * Retorna true si la hora es menor que la actual, false en caso contrario.
 */
function validarHoraMenorIgualA(horaValidar, horaBase) {
    if (horaValidar.length == 5 && horaBase.length == 5) {
        var hh = horaValidar.substr(0, 2);
        var mm = horaValidar.substr(3, 7);

        var horas = horaBase.substr(0, 2);
        var minutos = horaBase.substr(3, 7);

        if (hh > horas) {
            return false;
        } else if (hh == horas && mm > minutos) {
            return false;
        }
    }

    return true;
}

/**
 * Valida si el control de fecha esta como de solo lectura para evitar que 
 * el calendario aparezca
 * @param control control de fecha para validar
 */
function fechaEditable(control) {
    if (control.readOnly == true) {
        control.style.background = '#9FF';
        document.getElementById('ui-datepicker-div').style.display = 'none'
    }
}

/**
 * cambia el formato de una tfecha traida de la BD para presentarla en un jsp
 *  @param fecha     fecha a modificar
 *  @param control   control que muestra el dato
 *  @param propiedad propiedad para asignar el valor
 */
function cambiarFomatoFecha(fecha, control, propiedad) {
    //las fechas de la BD retornan con el formato aaaa-mm-dd
    var nuevaFecha = fecha.substring(8, 10) + "/" + fecha.substring(5, 7) + "/" + fecha.substring(0, 4);
    if (fecha != '') {
        //la fecha retorna en formato dd/mm/aaaa usado por el sistema
        if (propiedad == "innerhtml") {
            document.getElementById(control).innerHTML = nuevaFecha
        }
        if (propiedad == "value") {
            document.getElementById(control).value = nuevaFecha
        }
    }
}


/**
 * cambia el formato de una hora traida de la BD para presentarla en un jsp
 *  @param fecha     fecha a modificar
 *  @param control   control que muestra el dato
 *  @param propiedad propiedad para asignar el valor
 */
function cambiarFomatoHora(fecha, control, propiedad) {
    //las horas de la BD retornan con el formato hh:mm:ss
    var nuevaFecha = fecha.substring(0, 5);
    if (fecha != '') {
        //la fecha retorna en formato HH.MM usado por el sistema
        if (propiedad == "innerhtml") {
            document.getElementById(control).innerHTML = nuevaFecha
        }
        if (propiedad == "value") {
            document.getElementById(control).value = nuevaFecha
        }
    }
}

/**
 * Valida que el campo de hora tenga el formato correcto: hh:mm
 * @param valor
 *        hora a validar.
 * 
 * @param frm
 *        nombre del campo donde se ingresa la hora.
 */
function validarFormatoHora(valor, frm) {
    if (valor !== '' && !valor.match(/^([01]?[0-9]|2[0-3]):[0-5][0-9]/)) {
        getMensajeError('', 'hora.formato.invalido');
        document.getElementById(frm).value = '';
    }
}

/**
 * Presenta el calendario en los controles de tipo fecha
 * Modificado:  Ampliar el número de años en la lista desplegables
 *              para que el usuario los pueda seleccionar directamente
 * Autor:       Leonardo Herrera Rojas
 * Fecha        17-03-2015
 */
$(document).ready(function ($) {
    if ($(".datePicker").length > 0) {
        $(".datePicker").datepicker({
            showOtherMonths: true,
            selectOtherMonths: true,
            changeMonth: true,
            yearRange: "c-120",
            changeYear: true,
            dateFormat: "dd/mm/yy",
            maxDate: "+0D",
            onSelect: function () {
                this.focus();
            }
        });
    }
});

/**
 * Función que valida que haya máximo dos días hábiles dentro de un 
 * rango de fechas.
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
 * Parámetros:
 * @param fechaIns Fecha de Inscripción a validar
 * @param fechaDef Fecha de defunción.
 *
 * Leonardo Reyes.
 */
function valDiaHabil(fechaIns, fechaDef) {
    var result = $.ajax({
        type: "GET",
        dataType: "html",
        url: "valDiaHabil",
        asyn: false,
        data: {"fInicial": fechaIns, "fFinal": fechaDef},
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (dato) {
            result = dato;
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
    return result;
}

function PadLeft(value, length) {
    return (value.toString().length < length) ? PadLeft("0" + value, length) : 
    value;
}