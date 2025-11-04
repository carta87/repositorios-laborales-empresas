/**
 * Encargado de realizar las validaciones sobre los formularios 
 * de Reporte de defuncion
 * Ceado por: Leonardo Herrera Rojas
 * Fecha de creación: 21/04/2013
 */

/**
 * Realiza el cargue inicial del formulario de expedir rcd.
 * - item: número de identificación del formulario.
 */
function cargarValRD(item) {
    getTipoDocRd('IdentidadFallecido', 0, '', 'buscarTipoDocRd');
    getValidaciones(item, "validacion", "VL-1", "validacion");
    getBloquesPresentar(item, 1, "camposMostrar");
}


/**
 * Función encargada de validar los campos obligatorios 
 * del formulario reportedefuncion.jsp.
 * Leonardo Reyes - 2013-01-11.
 */
function validarRD() {

    if (document.getElementById("validacion").value != '') {

        try {
            var json = JSON.parse((document.getElementById("validacion").value.replace(/\r?\n|\r/g, "")));
            var index;

            for (index in json.val) {
                var fun = new Function(json.val[index].v);

                if (!fun()) {
                    return false;
                }
            }
        } catch (err) {
        }
    }
    return true;

}

/**
 * Ejecuta las función de cargue del formulario de expedir reporte defunción.
 */
function cargarRD(tipoOficina, paisOficina, deptoOficina, mpioOficina, item) {
    getValidaciones(item, "validacion", "VL-2", "grabar");
    if (document.getElementById("departamentoDefuncionTxt") == null) {
        getListadoPaises('Defuncion', 17, paisOficina);
        getListadoDepartamento('Defuncion', 19, paisOficina, deptoOficina);
        getListadoMunicipio('Defuncion', 18, mpioOficina, paisOficina, deptoOficina);
    }
    showDatosRD(tipoOficina);


}

/*
 * Ejecuta un código ajax para obtener los tipos de doucmento RD.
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
 * - sNombre: palabra con la que termina el nombre del div en el cual se cargara el listado de documentos
 * - sOrden: orden de tabulación del listado.
 * - sSeleccionado: valor seleccionado del listado.
 * - proceso: parametro de ejecucion de procesos en el servlet.
 */
function getTipoDocRd(sNombre, sOrden, sSeleccionado, proceso) {
    $.ajax({
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "ServeltDatosRd",
        data: "proceso=" + proceso + "&nombrediv=" + sNombre + "&orden=" + sOrden + "&seleccionado=" + sSeleccionado,
        beforeSend: function(xhr) {
            document.getElementById(sNombre).innerHTML = '<img src="images/ajax-loader.gif">';
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function(datos) {
            document.getElementById(sNombre).innerHTML = datos;
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

/*
 * Ejecuta un código ajax para obtener los tipos de diligencia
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
 * - sNombre: palabra con la que termina el nombre del div en el cual se cargara el listado 
 * - sOrden: orden de tabulación del listado.
 * - sSeleccionado: valor seleccionado del listado.
 * - proceso: parametro de ejecucion de procesos en el servlet.
 */
function getDiligencia(sNombre, sOrden, sSeleccionado, proceso, antecedente) {
    $.ajax({
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "ServeltDatosRd",
        data: "proceso=" + proceso + "&nombrediv=" + sNombre + "&orden=" + sOrden + "&seleccionado=" + sSeleccionado + "&antecedente=" + antecedente,
        beforeSend: function(xhr) {
            document.getElementById(sNombre).innerHTML = '<img src="images/ajax-loader.gif">';
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function(datos) {
            document.getElementById(sNombre).innerHTML = datos;
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

/*
 * Ejecuta un código ajax para obtener los tipos de antecedente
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
 * - sNombre: palabra con la que termina el nombre del div en el cual se cargara el listado 
 * - sOrden: orden de tabulación del listado.
 * - sSeleccionado: valor seleccionado del listado.
 * - proceso: parametro de ejecucion de procesos en el servlet.
 * - Antecedente: Indica si debe cargar antecedentes.
 */
function getAntecedente(sNombre, sOrden, sSeleccionado, diligencia, control) {
    $.ajax({
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "ServeltDatosRd",
        data: "proceso=buscarAntecedente&nombrediv=" + sNombre + "&orden=" + sOrden + "&seleccionado=" + sSeleccionado + "&diligencia=" + diligencia + "&control=" + control,
        beforeSend: function(xhr) {
            document.getElementById(sNombre).innerHTML = '<img src="images/ajax-loader.gif">';
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function(datos) {
            document.getElementById(sNombre).innerHTML = datos;
            mostrarCerMed();
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

/**
 * Muestra al usuario solo el bloque de texto requerido para el tipo de entidad.
 */
function showDatosRD(tipoOficina) {

    //Cargar datos de la oficina;

    document.getElementById("divFunCem").style.display = "none";
    document.getElementById("divCliHos").style.display = "none";
    document.getElementById("divFisAlc").style.display = "none";
    mostrarBloque('camposMostrar', tipoOficina)

}

/**
 * Función utilizada para validar la salida de un formulario sin realizar una 
 * grabación de datos.
 */
function cancelarFrm(url) {
    var confirmacion = confirm('Al salir se perder\xe1 toda la informaci\xF3n del formulario.\nEst\xe1 seguro?');

    if (confirmacion) {
        window.location = url.concat('.jsp?modulo=', document.getElementById('modulo').value, '&item=', document.getElementById('item').value);
    }
}

/**
 * Función encargada de validar los campos obligatorios y las fechas ingresadas 
 * del formulario registrocivildefuncion.jsp.
 * 
 * Leonardo Herrera Rojas - 2013-04-30.
 * 
 * Modificado: Eliminar validaciones para el campo horaDefuncion, 
 * donde el campo no puede ser igual a vacio. 
 * Autor:      Leidy Rico
 * Fecha:      28/10/2016
 */
function validarExpedirRD(validar) {
    /** 
     * Validación de los campos obligatorios.
     */

    /*
    if (document.getElementById("validacion").value != '') {
        try {
            var json = JSON.parse((document.getElementById("validacion").value.replace(/\r?\n|\r/g, "")));
            var index;

            for (index in json.val) {
                var fun = new Function(json.val[index].v);

                if (!fun()) {
                    return false;
                }
            }
        } catch (err) {
        }
    } */
    
    if (document.getElementById('claseDocIdentidadFallecido').value == '') {
        getMensajeError('def', 'rd.expedirrd.error.clasedoc');
        document.getElementById('claseDocIdentidadFallecido').focus();
        return false;
    } else if (document.getElementById('claseDocIdentidadFallecido').value != 'SI' &&
            document.getElementById('numDocIdentidadFallecido').value == '') {
        getMensajeError('def', 'rd.expedirrd.error.numdoc');
        document.getElementById('numDocIdentidadFallecido').focus();
        return false;
    } else if (document.getElementById('apellidoFallecido1').value == '') {
        getMensajeError('def', 'rd.expedirrd.error.ape1');
        document.getElementById('apellidoFallecido1').focus();
        return false;
    } else if (document.getElementById('nombreFallecido1').value == '') {
        getMensajeError('def', 'rd.expedirrd.error.nombre1');
        document.getElementById('nombreFallecido1').focus();
        return false;
    } else if (document.getElementById('sexoFallecido').value == '') {
        getMensajeError('def', 'rd.expedirrd.error.sexo');
        document.getElementById('sexoFallecido').focus();
        return false;
    } else if (document.getElementById('fechaDefuncion').value == '') {
        getMensajeError('def', 'rd.expedirrd.error.fechadef');
        document.getElementById('fechaDefuncion').focus();
        return false;
        // comentado por Leidy Rico
    /*} else if (document.getElementById('horaDefuncion').value == '') {
        getMensajeError('def', 'rd.expedirrd.error.fechadef');
        document.getElementById('fechaDefuncion').focus();
        return false;*/
    } else if (document.getElementById('paisDefuncion').value == '') {
        getMensajeError('def', 'rd.expedirrd.error.paisdef');
        document.getElementById('paisDefuncion').focus();
        return false;
    } else if (document.getElementById('departamentoDefuncion').value == '') {
        getMensajeError('def', 'rd.expedirrd.error.depdef');
        document.getElementById('departamentoDefuncion').focus();
        return false;
    } else if (document.getElementById('municipioDefuncion').value == '') {
        getMensajeError('def', 'rd.expedirrd.error.mundef');
        document.getElementById('municipioDefuncion').focus();
        return false;
    } else if (document.getElementById('claseent').value == 'HOS' || document.getElementById('claseent').value == 'CLI') {
        if (document.getElementById('certificadoMedicoCli').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.cermed');
            document.getElementById('certificadoMedicoCli').focus();
            return false;
        } else if (document.getElementById('fechaCertificadoCli').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.feccermed');
            document.getElementById('fechaCertificadoCli').focus();
            return false;
        }
    } else if (document.getElementById('claseent').value == 'FUN' || document.getElementById('claseent').value == 'CEM' || document.getElementById('claseent').value == 'POI') {
        if (document.getElementById('serial').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.serial');
            document.getElementById('serial').focus();
            return false;
        } else if (document.getElementById('diligenciaFun').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.diligencia');
            document.getElementById('diligenciaFun').focus();
            return false;
        } else if (document.getElementById('fechaDiligenciaFun').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.fechadiligencia');
            document.getElementById('fechaDiligenciaFun').focus();
            return false;
        } else if (document.getElementById('antecedentefun').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.antecedente');
            document.getElementById('antecedentefun').focus();
            return false;
        } else if (document.getElementById('fechaAntecedenteFun').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.fechaantecedente');
            document.getElementById('fechaAntecedenteFun').focus();
            return false;
        } else if (document.getElementById('numeroAntecedenteFun').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.numantecedente');
            document.getElementById('numeroAntecedenteFun').focus();
            return false;
        }
    } else if (document.getElementById('claseent').value == 'FIS' || document.getElementById('claseent').value == 'ALC' ||
            document.getElementById('claseent').value == 'MED') {
        if (document.getElementById('diligenciaFis').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.diligencia');
            document.getElementById('diligenciaFis').focus();
            return false;
        } else if (document.getElementById('fechaDiligenciaFis').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.fechadiligencia');
            document.getElementById('fechaDiligenciaFis').focus();
            return false;
        } else if (document.getElementById('antecedentefis').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.antecedente');
            document.getElementById('antecedentefis').focus();
            return false;
        } else if (document.getElementById('fechaAntecedenteFis').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.fechaantecedente');
            document.getElementById('fechaAntecedenteFis').focus();
            return false;
        } else if (document.getElementById('numeroAntecedenteFis').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.numantecedente');
            document.getElementById('numeroAntecedenteFun').focus();
            return false;
        }
    }

    if (document.getElementById('claseDocIdentidadFallecido').value != 'SI') { 
    if (document.getElementById('apellidoFallecido1').value != document.getElementById('apellidoFallecido1Ori').value) {
        document.getElementById('inconsistenciaNombres').value = true;
    }

    if (document.getElementById('apellidoFallecido2').value != document.getElementById('apellidoFallecido2Ori').value) {
        document.getElementById('inconsistenciaNombres').value = true;
    }

    if (document.getElementById('apellidoFallecido2').value.trim != document.getElementById('apellidoFallecido2Ori').value.trim) {
        document.getElementById('inconsistenciaNombres').value = 'true';
    }

    if (document.getElementById('nombreFallecido1').value != document.getElementById('nombreFallecido1Ori').value) {
        document.getElementById('inconsistenciaNombres').value = true;
    }

    if (document.getElementById('nombreFallecido2').value != document.getElementById('nombreFallecido2Ori').value) {
        document.getElementById('inconsistenciaNombres').value = true;
    }

    if (document.getElementById('particulaFallecido').value != document.getElementById('particulaFallecidoOri').value) {
        document.getElementById('inconsistenciaNombres').value = true;
    }
    
    if (document.getElementById('sexoFallecido').value != document.getElementById('sexoFallecidoOri').value) {
        document.getElementById('inconsistenciaSexo').value = true;
    }
    }
    return true;
}

function mostrarCerMed() {
    var antecedente = document.getElementById('antecedentefis').value;
    if (antecedente == "AJ" || antecedente == "OJ") {
        document.getElementById('divCerMed').style.display = "block";
    } else {
        document.getElementById('divCerMed').style.display = "none";
    }
}

function validarFechasRD(validar) {
    var confirmacion = false;
    if (validar == 1) {
        var hora;
        var actual = new Date();
        var horas = actual.getHours()
        var minutos = actual.getMinutes();
        if (minutos <= 9) {
            minutos = "0" + minutos;
        }
        if (horas <= 9) {
            horas = "0" + horas;
        }
        hora = horas + ":" + minutos;
        if (document.getElementById('fechaDefuncion').value.length == 10) {
            if (valFechaMayorA(document.getElementById('fechaDefuncion').value, document.getElementById('fechaReporte').value)) {
                getMensajeError('def', 'rd.expedirrd.error.valfecdef');
                document.getElementById('fechaDefuncion').value = '';
                return false;
            }

            if (document.getElementById('fechaDefuncion').value == document.getElementById('fechaReporte').value) {
                if (document.getElementById('fechaDefuncion').value != '') {
                    if (!validarHoraMenorIgualA(document.getElementById('horaDefuncion').value, hora)) {
                        getMensajeError('def', 'rd.expedirrd.error.valfecdef');
                        document.getElementById('horaDefuncion').value = '';
                        return false;
                    }
                }
            }
        }
    }

    if (validar == 2) {
        if (document.getElementById('fechaCertificadoCli') != null) {
            if (document.getElementById('fechaCertificadoCli').value.length == 10 && document.getElementById('fechaDefuncion').value.length == 10) {
                if (valFechaMayorA(document.getElementById('fechaDefuncion').value, document.getElementById('fechaCertificadoCli').value)) {
                    getMensajeError('def', 'rd.expedirrd.error.valfeccermed');
                    document.getElementById('fechaCertificadoCli').focus();
                    document.getElementById('fechaCertificadoCli').value = '';
                    return false;
                }
            }
        }
    }

    if (validar == 3) {
        if (document.getElementById('fechaCertificadoFis') != null) {
            if (document.getElementById('fechaCertificadoFis').value.length == 10 && document.getElementById('fechaDefuncion').value.length == 10) {
                if (valFechaMayorA(document.getElementById('fechaDefuncion').value, document.getElementById('fechaCertificadoFis').value)) {
                    getMensajeError('def', 'rd.expedirrd.error.valfeccermed');
                    document.getElementById('fechaCertificadoFis').focus();
                    document.getElementById('fechaCertificadoFis').value = '';
                    return false;
                }
            }
        }
    }

    if (validar == 5) {
        document.getElementById('inconsistenciaFechaCertificado').value = 'false';
        if (document.getElementById('fechaCertificadoFis').value.length == 10 && document.getElementById('fechaReporte').value.length == 10) {
            if (valFechaMayorA(document.getElementById('fechaCertificadoFis').value, document.getElementById('fechaReporte').value)) {
                confirmacion = confirm("La Fecha del certificado no puede ser mayor a la Fecha del reporte!");
                if (!confirmacion) {
                    document.getElementById('fechaCertificadoFis').value = '';
                    document.getElementById('fechaCertificadoFis').focus();
                    return false;
                }
                document.getElementById('inconsistenciaFechaCertificado').value = true;
            }
        }
    }

    if (validar == 6) {
        document.getElementById('inconsistenciaFechaDiligencia').value = 'false';
        if (document.getElementById('fechaDiligenciaFis').value.length == 10 && document.getElementById('fechaReporte').value.length == 10) {
            if (valFechaMayorA(document.getElementById('fechaDiligenciaFis').value, document.getElementById('fechaReporte').value)) {
                confirmacion = confirm('La Fecha de diligencia no puede ser mayor a la Fecha del reporte!');
                if (!confirmacion) {
                    document.getElementById('fechaDiligenciaFis').value = '';
                    document.getElementById('fechaDiligenciaFis').focus();
                    return false;
                }
                document.getElementById('inconsistenciaFechaDiligencia').value = true;
            }
        }
    }

    if (validar == 8) {
        document.getElementById('inconsistenciaFechaCertificado').value = 'false';
        if (document.getElementById('fechaAntecedenteFun') != null) {
            if (document.getElementById('fechaCertificadoFis').value.length == 10 && document.getElementById('fechaDiligenciaFis').value.length == 10) {
                if (valFechaMayorA(document.getElementById('fechaCertificadoFis').value, document.getElementById('fechaDiligenciaFis').value)) {
                    confirmacion = confirm('La Fecha del certificado no puede ser mayor a la Fecha de la diligencia!');
                    if (!confirmacion) {
                        document.getElementById('fechaCertificadoFis').value = '';
                        document.getElementById('fechaCertificadoFis').focus();
                        return false;
                    }
                    document.getElementById('inconsistenciaFechaCertificado').value = true;
                }
            }
        }
    }

    if (validar == 9) {
        document.getElementById('inconsistenciaFechaDiligencia').value = 'false';
        if (document.getElementById('fechaDiligenciaFun').value.length == 10 && document.getElementById('fechaReporte').value.length == 10) {
            if (valFechaMayorA(document.getElementById('fechaDiligenciaFun').value, document.getElementById('fechaReporte').value)) {
                confirmacion = confirm('La Fecha de diligencia no puede ser mayor a la Fecha del reporte!');
                if (!confirmacion) {
                    document.getElementById('fechaDiligenciaFun').value = '';
                    document.getElementById('fechaDiligenciaFun').focus();
                    return false;
                }
                document.getElementById('inconsistenciaFechaDiligencia').value = true;
            }
        }
    }

    if (validar == 10) {
        document.getElementById('inconsistenciaFechaCertificado').value = 'false';
        if (document.getElementById('fechaCertificadoCli').value.length == 10 && document.getElementById('fechaReporte').value.length == 10) {
            if (valFechaMayorA(document.getElementById('fechaCertificadoCli').value, document.getElementById('fechaReporte').value)) {
                confirmacion = confirm('La Fecha del certificado no puede ser mayor a la Fecha del reporte!');
                if (!confirmacion) {
                    document.getElementById('fechaCertificadoCli').value = '';
                    document.getElementById('fechaCertificadoCli').focus();
                    return false;
                }
                document.getElementById('inconsistenciaFechaCertificado').value = true;
            }
        }
    }
    
    if (validar == 11) {
        document.getElementById('inconsistenciaFechaSentencia').value = 'false';
        if (document.getElementById('fechaDiligenciaFis').value.length == 10 && document.getElementById('fechaAntecedenteFis').value.length == 10) {
            if (valFechaMayorA(document.getElementById('fechaAntecedenteFis').value, document.getElementById('fechaDiligenciaFis').value)) {
                getMensajeError('def', 'rd.expedirrd.error.val.fecha.antecedente.diligencia');
                document.getElementById('fechaAntecedenteFis').value = '';
                document.getElementById('fechaAntecedenteFis').focus();
                return false;
            }
        }
    }
    
    if (validar == 12) {
        if (document.getElementById('fechaAntecedenteFis') != null) {
            if (document.getElementById('fechaAntecedenteFis').value.length == 10 && document.getElementById('fechaDefuncion').value.length == 10) {
                if (valFechaMayorA(document.getElementById('fechaDefuncion').value, document.getElementById('fechaAntecedenteFis').value)) {
                    getMensajeError('def', 'rd.expedirrd.error.valfecantecedente');
                    document.getElementById('fechaAntecedenteFis').focus();
                    document.getElementById('fechaAntecedenteFis').value = '';
                    return false;
                }
            }
        }
    }

    if (validar == 13) {
        if (document.getElementById('fechaAntecedenteFun') != null) {
            if (document.getElementById('fechaAntecedenteFun').value.length == 10 && document.getElementById('fechaDefuncion').value.length == 10) {
                if (valFechaMayorA(document.getElementById('fechaDefuncion').value, document.getElementById('fechaAntecedenteFun').value)) {
                    getMensajeError('def', 'rd.expedirrd.error.valfecantecedente');
                    document.getElementById('fechaAntecedenteFun').focus();
                    document.getElementById('fechaAntecedenteFun').value = '';
                    return false;
                }
            }
        }
    }

    if (validar == 14) {
        document.getElementById('inconsistenciaFechaDiligencia').value = 'false';
        if (document.getElementById('fechaAntecedenteFun').value.length == 10 && document.getElementById('fechaReporte').value.length == 10) {
            if (valFechaMayorA(document.getElementById('fechaAntecedenteFun').value, document.getElementById('fechaReporte').value)) {
                confirmacion = confirm('La Fecha del antecedente no puede ser mayor a la Fecha del reporte!');
                if (!confirmacion) {
                    document.getElementById('fechaAntecedenteFun').value = '';
                    document.getElementById('fechaAntecedenteFun').focus();
                    return false;
                }
                document.getElementById('inconsistenciaFechaDiligencia').value = true;
            }
        }
    }
    
    if (validar == 15) {
        document.getElementById('inconsistenciaFechaDiligencia').value = 'false';
        if (document.getElementById('fechaAntecedenteFis').value.length == 10 && document.getElementById('fechaReporte').value.length == 10) {
            if (valFechaMayorA(document.getElementById('fechaAntecedenteFis').value, document.getElementById('fechaReporte').value)) {
                confirmacion = confirm('La Fecha del antecedente no puede ser mayor a la Fecha del reporte!');
                if (!confirmacion) {
                    document.getElementById('fechaAntecedenteFis').value = '';
                    document.getElementById('fechaAntecedenteFis').focus();
                    return false;
                }
                document.getElementById('inconsistenciaFechaDiligencia').value = true;
            }
        }
    }
}

/**
 * Función que valida que fecha del documento antecedente sea menor o igual a la fecha de la diligencia.
 * 
 * Parámetros:
 * @param campoFecha     nombre del campo de la fecha a validar.
 * @param campoFechaBase nombre del campo de fecha base usada en la validación.
 * 
 * Leonardo Reyes.
 */
function valFechaAntecendenteFechaDiligencia(campoFecha, campoFechaBase) {
    var sFecha = document.getElementById(campoFecha).value;
    var sFechaBase = document.getElementById(campoFechaBase).value;
    
    if (sFecha.toString().length == 10 && sFechaBase.toString().length == 10) {
        var fchIngresada = new Date();
        var fchBase = getDateUser_DateSystem(sFechaBase);
        
        fchIngresada = getDateUser_DateSystem(sFecha);
        
        if (fchIngresada > fchBase) {
            getMensajeError('def', 'rd.expedirrd.error.val.fecha.antecedente.diligencia');
            document.getElementById(campoFecha).value = '';
            document.getElementById(campoFecha).focus();
            return false;
        }
s    }
    
    return true;
}


/*
 * funciones para mofificación de reporte de defunción
 */

/**
 * Cargar campos del formulario modificarRd.jsp.
 * 
 * Leonardo Herrera Rojas - 2013-04-30.
 */
function cargarModRD(item, operacion, criterio, claseDocIdentidadFallecido, particulaFallecido, sexo) {
    cargarCmbGeneral('claseDocIdentidadFallecido', 'ServeltDatosRd', "item=" + item + "&proceso=getTipoDocRD", claseDocIdentidadFallecido, true);
    cargarParticulas('particulaFallecido', particulaFallecido, true);
    cargarSexo("sexo", sexo, "div-sexo");
    if (operacion == 'VL-2' || operacion == 'VL-4') {
        document.getElementById("criterioMod1").disabled = true;
        document.getElementById("criterioMod2").disabled = true;
        document.getElementById("criterioMod3").disabled = true;
        document.getElementById("criterioMod1").checked = false;
        document.getElementById("criterioMod2").checked = false;
        document.getElementById("criterioMod3").checked = false;
        document.getElementById("criterioMod" + criterio).checked = true;
        document.getElementById("div-criterio" + criterio).style.display = "block";
        if (operacion == 'VL-2') {
            document.getElementById("operacion").value = "VL-3"
            cargarSexo("sexo", '', "div-sexo");
        }
        if (operacion == 'VL-4') {
            cargarSexoDisabled("sexo", sexo, "div-sexo", false);
            document.getElementById("operacion").value = "VL-5"
            document.getElementById("div-filtro").style.display = "block";
            deshabilitarDiv(document.getElementById("div-criterio" + criterio));
        }
    }
    getBloquesPresentar(item, 1, "camposMostrar");
}

/**
 * Cargar campos del formulario modificarRd.jsp.
 * 
 * Leonardo Herrera Rojas - 2013-04-30.
 */
function validarModRD() {
    var operacion = document.getElementById("operacion").value;
    if (operacion == 'VL-3') {
        var seguir = true;
        if (document.getElementById("criterioMod1").checked == true) {

            if (document.getElementById("claseDocIdentidadFallecido").value == '') {
                getMensajeError('def', 'modrd.error.faltaclasedoc');
                document.getElementById('claseDocIdentidadFallecido').focus();
                seguir = false
            }

            if (document.getElementById("claseDocIdentidadFallecido").value != 'SI') {
                if (document.getElementById("numDocIdentidadFallecido").value == '') {
                    getMensajeError('def', 'modrd.error.faltanumiden');
                    document.getElementById('numDocIdentidadFallecido').focus();
                    seguir = false
                }
            }
        }

        if (document.getElementById("criterioMod2").checked == true) {
            seguir = false;
            if (document.getElementById("apellido1Fallecido").value != '') {
                seguir = true;
            }
            if (document.getElementById("apellido2Fallecido").value != '') {
                seguir = true;
            }
            if (document.getElementById("nombre1Fallecido").value != '') {
                seguir = true;
            }
            if (document.getElementById("nombre2Fallecido").value != '') {
                seguir = true;
            }
            if (document.getElementById("sexo").value != '') {
                seguir = true;
            }
            if (document.getElementById("fechaDefuncion").value != '') {
                seguir = true;
            }

            if (seguir == false) {
                getMensajeError('def', 'modrd.error.faltandatos');
                seguir = false;
            }
            
            document.getElementById("apellido1Fallecido").value =  document.getElementById("apellido1Fallecido").value.toUpperCase();
            document.getElementById("apellido2Fallecido").value =  document.getElementById("apellido2Fallecido").value.toUpperCase();
            document.getElementById("nombre1Fallecido").value =  document.getElementById("nombre1Fallecido").value.toUpperCase();
            document.getElementById("nombre2Fallecido").value =  document.getElementById("nombre2Fallecido").value.toUpperCase();
        }

        if (document.getElementById("criterioMod3").checked == true) {
            if (document.getElementById("fechaReporte").value == '') {
                getMensajeError('def', 'modrd.error.faltafecrep');
                document.getElementById('fechaReporte').focus();
                seguir = false
            }
        }

        return seguir;
    }

    if (operacion == 'VL-5') {
        var registros = false;
        var frm = document.getElementById('rdInit');
        for (i = 0; i < frm.elements.length; i++)
        {
            if (frm.elements[i].type == 'checkbox') {
                if (frm.elements[i].checked == true) {
                    registros = true;
                }
            }
        }
        if (registros == false) {
            getMensajeError('def', 'modrd.error.sinseleccion');
            return false;
        }
    }
    return true;
}


function cambiarTipoDoc(campoTipoDoc, campoNumdoc) {
    var tipodoc = document.getElementById(campoTipoDoc).value;
    tipodoc == "CC" ? document.getElementById(campoNumdoc).setAttribute("numberonly", "true") : document.getElementById(campoNumdoc).setAttribute("numberonly", "false");
    if (tipodoc == "SI") {
        document.getElementById(campoNumdoc).value = '';
        document.getElementById(campoNumdoc).readOnly = true;
    } else {
        document.getElementById(campoNumdoc).readOnly = false;
    }
}

/**
 * Ejecuta las función de cargue del formulario de modificar reporte defunción.
 */
function cargarExpModRD(tipoOficina, paisOficina, deptoOficina, mpioOficina, corregOficina, item) {
    getValidaciones(item, "validacion", "VL-1", "grabar");
    if (document.getElementById("departamentoDefuncionTxt") == null) {
        getListadoPaises('Defuncion', 17, paisOficina);
        getListadoDepartamento('Defuncion', 18, paisOficina, deptoOficina);
        getListadoMunicipio('Defuncion', 19, mpioOficina, paisOficina, deptoOficina);
        getListadoCorregimientos('Defuncion', 20, corregOficina, deptoOficina, mpioOficina);
    }
    showDatosRD(tipoOficina);
    if (document.getElementById('divFunCem').style.display != "none") {
        document.getElementById('fechaCertificadoFis').value = "";
        document.getElementById('fechaDiligenciaFis').value = "";
        document.getElementById('fechaAntecedenteFis').value = "";
        document.getElementById('fechaCertificadoCli').value = "";
    }

    if (document.getElementById('divCliHos').style.display != "none") {
        document.getElementById('fechaCertificadoFis').value = "";
        document.getElementById('fechaDiligenciaFis').value = "";
        document.getElementById('fechaAntecedenteFis').value = "";
        document.getElementById('fechaDiligenciaFun').value = "";
        document.getElementById('fechaAntecedenteFun').value = "";
    }

    if (document.getElementById('divFisAlc').style.display != "none") {
        document.getElementById('fechaDiligenciaFun').value = "";
        document.getElementById('fechaAntecedenteFun').value = "";
        document.getElementById('fechaCertificadoCli').value = "";
    }
}

/**
 * Función encargada de validar los campos obligatorios y las fechas ingresadas 
 * del formulario expedirmodificarrd.jsp.
 * 
 * Leonardo Herrera Rojas - 2013-07-30.
 */
function validarExpModRD(validar) {
    /**
     * Validación de los campos obligatorios.
     */
    /*
     if (document.getElementById("validacion").value != '') {
     try {
     var json = JSON.parse((document.getElementById("validacion").value.replace(/\r?\n|\r/g, "")));
     var index;
     
     for (index in json.val) {
     var fun = new Function(json.val[index].v);
     
     if (!fun()) {
     return false;
     }
     }
     } catch (err) {
     }
     }
     return true;
     */

    if (document.getElementById('claseDocIdentidadFallecido').value == '') {
        getMensajeError('def', 'rd.expedirrd.error.clasedoc');
        document.getElementById('claseDocIdentidadFallecido').focus();
        return false;
    } else if (document.getElementById('claseDocIdentidadFallecido').value != 'SI' &&
            document.getElementById('numDocIdentidadFallecido').value == '') {
        getMensajeError('def', 'rd.expedirrd.error.numdoc');
        document.getElementById('numDocIdentidadFallecido').focus();    
        return false;
    } else if (document.getElementById('apellidoFallecido1').value == '') {
        getMensajeError('def', 'rd.expedirrd.error.ape1');
        document.getElementById('apellidoFallecido1').focus();
        return false;
    } else if (document.getElementById('nombreFallecido1').value == '') {
        getMensajeError('def', 'rd.expedirrd.error.nombre1');
        document.getElementById('nombreFallecido1').focus();
        return false;
    } else if (document.getElementById('sexoFallecido').value == '') {  
        getMensajeError('def', 'rd.expedirrd.error.sexo');
        document.getElementById('sexoFallecido').focus();
        return false;
    } else if (document.getElementById('fechaDefuncion').value == '') {
        getMensajeError('def', 'rd.expedirrd.error.fechadef');
        document.getElementById('fechaDefuncion').focus();
        return false;
    /*} else if (document.getElementById('horaDefuncion').value == '') {
        getMensajeError('def', 'rd.expedirrd.error.fechadef');
        document.getElementById('fechaDefuncion').focus();
        return false;*/
    } else if (document.getElementById('paisDefuncion').value == '') {
        getMensajeError('def', 'rd.expedirrd.error.paisdef');
        document.getElementById('paisDefuncion').focus();
        return false;
    } else if (document.getElementById('departamentoDefuncion').value == '') {
        getMensajeError('def', 'rd.expedirrd.error.depdef');
        document.getElementById('departamentoDefuncion').focus();
        return false;
    } else if (document.getElementById('municipioDefuncion').value == '') {
        getMensajeError('def', 'rd.expedirrd.error.mundef');
        document.getElementById('municipioDefuncion').focus();
        return false;
    } else if (document.getElementById('claseent').value == 'HOS' || document.getElementById('claseent').value == 'CLI') {
        if (document.getElementById('certificadoMedicoCli').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.cermed');
            document.getElementById('certificadoMedicoCli').focus();
            return false;
        } else if (document.getElementById('fechaCertificadoCli').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.feccermed');
            document.getElementById('fechaCertificadoCli').focus();
            return false;
        }
        document.getElementById('tipoEntidad').value = '1';
    } else if (document.getElementById('claseent').value == 'FUN' || document.getElementById('claseent').value == 'CEM' || document.getElementById('claseent').value == 'POI') {
        if (document.getElementById('serial').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.serial');
            document.getElementById('serial').focus();
            return false;
        } else if (document.getElementById('diligenciaFun').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.diligencia');
            document.getElementById('diligenciaFun').focus();
            return false;
        } else if (document.getElementById('fechaDiligenciaFun').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.fechadiligencia');
            document.getElementById('fechaDiligenciaFun').focus();
            return false;
        } else if (document.getElementById('antecedentefun').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.antecedente');
            document.getElementById('antecedentefun').focus();
            return false;
        } else if (document.getElementById('fechaAntecedenteFun').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.fechaantecedente');
            document.getElementById('fechaAntecedenteFun').focus();
            return false;
        } else if (document.getElementById('numeroAntecedenteFun').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.numantecedente');
            document.getElementById('numeroAntecedenteFun').focus();
            return false;
        }
        document.getElementById('tipoEntidad').value = '2';
    } else if (document.getElementById('claseent').value == 'FIS' || document.getElementById('claseent').value == 'ALC' ||
            document.getElementById('claseent').value == 'MED') {
        if (document.getElementById('diligenciaFis').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.diligencia');
            document.getElementById('diligenciaFis').focus();
            return false;
        } else if (document.getElementById('fechaDiligenciaFis').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.fechadiligencia');
            document.getElementById('fechaDiligenciaFis').focus();
            return false;
        } else if (document.getElementById('antecedentefis').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.antecedente');
            document.getElementById('antecedentefis').focus();
            return false;
        } else if (document.getElementById('fechaAntecedenteFis').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.fechaantecedente');
            document.getElementById('fechaAntecedenteFis').focus();
            return false;
        } else if (document.getElementById('numeroAntecedenteFis').value == '') {
            getMensajeError('def', 'rd.expedirrd.error.numantecedente');
            document.getElementById('numeroAntecedenteFun').focus();
            return false;
        }
        document.getElementById('tipoEntidad').value = '3';
    }

    document.getElementById('inconsistenciaNombres').value = false;
    document.getElementById('inconsistenciaSexo').value = false;
    if (document.getElementById('claseDocIdentidadFallecido').value != 'SI') {
        if (document.getElementById('apellidoFallecido1').value.trim != document.getElementById('apellidoFallecido1Ori').value.trim) {
            document.getElementById('inconsistenciaNombres').value = true;
        }

        if (document.getElementById('apellidoFallecido2').value.trim != document.getElementById('apellidoFallecido2Ori').value.trim) {
            document.getElementById('inconsistenciaNombres').value = true;
        }

        if (document.getElementById('apellidoFallecido2').value.trim != document.getElementById('apellidoFallecido2Ori').value.trim) {
            document.getElementById('inconsistenciaNombres').value = true;
        }

        if (document.getElementById('nombreFallecido1').value.trim != document.getElementById('nombreFallecido1Ori').value.trim) {
            document.getElementById('inconsistenciaNombres').value = true;
        }

        if (document.getElementById('nombreFallecido2').value.trim != document.getElementById('nombreFallecido2Ori').value.trim) {
            document.getElementById('inconsistenciaNombres').value =  true;
        }

        if (document.getElementById('particulaFallecido').value.trim != document.getElementById('particulaFallecidoOri').value.trim) {
            document.getElementById('inconsistenciaNombres').value = true;
        }

         if (document.getElementById('sexoFallecido').value.trim != document.getElementById('sexoFallecidoOri').value.trim) {
            document.getElementById('inconsistenciaSexo').value = true;
         }
    }
    return true;
}