/**
 * Encargado de realizar las validaciones sobre los formularios 
 * de un registro civil de defunción.
 * Leonardo Reyes - 2013-01-11.
 */

/**
 * Realiza el cargue inicial del formulario de expedir rcd.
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
 * @param item número de identificación del formulario.
 * @param particula partícula a usar por defecto.
 * @param claseDocF clase de documento de identidad del fallecido a usar por defecto.
 * @param sexoF sexo del fallecido a usar por defecto.
 * @param claseDocD clase de documento de identidad del denunciante a usar por defecto.
 * @param claseDocT1 clase de documento de identidad del testigo 1 a usar por defecto.
 * @param claseDocT2 clase de documento de identidad del testigo 2 a usar por defecto.
 * @param tipoDenunciante tipo de denunciante a usar por defecto.
 */
function cargarValExpRCD(item, particula, claseDocF, sexoF, claseDocD, claseDocT1, claseDocT2, tipoDenunciante, docAntecedente) {

    //Tipo denunciante
    document.getElementById('tipoDenunciante').value = tipoDenunciante;
    showDatosDeclarante();
    //Clase documentos
    cargarCmb(item,
            "claseDocIFallecido,claseDocDenunciante,claseDocTestigo1,claseDocTestigo2",
            claseDocF + "," + claseDocD + "," + claseDocT1 + "," + claseDocT2);
    cargarParticulas("particulaFallecido", particula);
    cargarSexo("sexo", sexoF, "div-sexo");
    //getBloquesPresentar(item, 1, "camposMostrar");

    $.ajax({
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "getbloquespresentar",
        data: "item=" + item + "&formulario=" + 1,
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content");
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function(datos) {
            document.getElementById("camposMostrar").value = datos.replace(/\r?\n|\r/g, "");
            mostrarBloque('camposMostrar', claseDocF);
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });

    getValidaciones(item, "validacion", "VL-1", "validacion");
    getValidaciones(item, "docTestigos", "TESTIGOS", "docTestigos");
    cargarCmbDocAntecedentes(item, 'docAntecedente');
    cambiarSelect("docAntecedente", docAntecedente);
}

/**
 * Ejecuta las función de cargue del formulario de expedir registro civil defunción.
 * @param item
 *        número de identificación del formulario.
 * 
 * @param pais
 *        código del país a usar por defecto.
 * 
 * @param dpto
 *        código del departamento a usar por defecto.
 * 
 * @param mpio
 *        código de municipio a usar por defecto.
 * 
 * @param correg
 *        código del corregimiento a usar.
 * 
 * @param claseDocF
 *        clase de documento de identidad del fallecido a usar por defecto.
 * 
 * @param sexoF
 *        sexo del fallecido a usar por defecto.
 * 
 * @param parIdF
 *        partícula del fallecido a usar por defecto.
 * 
 * @param claseDocD
 *        clase de documento de identidad del denunciante a usar por defecto.
 * 
 * @param parIdD
 *        partícula del denunciante a usar por defecto.
 * 
 * @param claseDocT1
 *        clase de documento de identidad del testigo 1 a usar por defecto.
 * @param parIdT1
 *        partícula del testigo 1 a usar por defecto.
 * 
 * @param claseDocT2
 *        clase de documento de identidad del testigo 2 a usar por defecto.
 * @param parIdT2
 *        partícula del testigo 2 a usar por defecto.
 * 
 * @param cargarDocAntecedentes
 *        indica si se realiza o no la petición de carga de 
 *        los documentos antecedentes.
 * 
 * @param seleccionarDocAntecedente
 *        indica si se selecciona de forma automatica un documento antecedente o no.
 *        los documentos antecedentes.
 * 
 * @param nafsEditable 
 *        indica si los campos para los nombres, apellidos y sexo del 
 *        fallecido son editables o no.
 * 
 * @param imprimirBorrador
 *        indica si la carga del formulario es de impresión de borrador o no.
 *        
 * Modificado: Eliminar validaciones para el campo horaDefuncion, 
 * donde el campo no puede ser igual a vacio. 
 * Autor:      Leidy Rico
 * Fecha:      28/10/2016
 * 
 * Modificado:  Se agrega nuevas validacion para identificar si el registro sera impreso en papel o firmado digital
 * y si tiene firmante a ruego.
 * Autor:       Leidy Rico
 * Fecha:       2017-01-19
 */
function cargarExpRCD(item, pais, dpto, mpio, correg, claseDocF, sexoF, parIdF,
        claseDocD, parIdD, claseDocT1, parIdT1, claseDocT2, parIdT2,
        cargarDocAntecedentes, seleccionarDocAntecedente, nafsEditable, imprimirBorrador, mostrarBorrador, declaranteJuridico) {

    tipoDeclarante(item, declaranteJuridico);

    if (!mostrarBorrador) {
        $("#tab_title_5").addClass('disabled_ani');
    } else {
        $("#tab_title_5").removeClass('disabled_ani');
    }

    if (document.getElementById("listaNotas").value === '') {
        cargarNotasFormularioExp(item, "listaNotas", document.getElementById("docAntecedente").value, 'table-notas');
    }

    if (document.getElementById("camposMostrar").value === '') {
        getBloquesPresentar(item, 2, "camposMostrar");
    }

    getListadoPaises('Defuncion', 17, pais, imprimirBorrador);
    getListadoDepartamento('Defuncion', 18, pais, dpto, imprimirBorrador);
    getListadoMunicipio('Defuncion', 19, mpio, pais, dpto, imprimirBorrador);

    if (correg > 0) {
        getListadoCorregimientos('Defuncion', 20, correg, dpto, mpio, imprimirBorrador);
    }

    getValidaciones(item, "validacion", "VL-2", "validacion");

    habilitarDeshabilitarOfiAutorizaDe(item);

    var camposClaseDoc = "claseDocIFallecido,claseDocTestigo1,claseDocTestigo2";
    var selectedClaseDoc = claseDocF + "," + claseDocT1 + "," + claseDocT2;
    var selectedParticula = parIdF + "," + parIdT1 + "," + parIdT2;

    var camposParticula = "particulaFallecido,particulaTestigo1,particulaTestigo2";

    if (document.getElementById("tipoDenunciante").value == 'N') {
        camposClaseDoc += ",claseDocDenunciante";
        camposParticula += ",particulaDenunciante";
        selectedClaseDoc += "," + claseDocD;
        selectedParticula += "," + parIdD;
    }

    cargarCmb(item, camposClaseDoc, selectedClaseDoc);
    //cargarParticulas(camposParticula, selectedParticula);
    if (document.getElementById("particulas").value !== '') {
        poblarParticulas('particulas', camposParticula, selectedParticula);
    } else {
        cargarParticulas(camposParticula, selectedParticula, "div-particulaFallecido");
    }

    if (!imprimirBorrador) {
        if (nafsEditable) {
            document.getElementById("apellido1Fallecido").readOnly = false;
            document.getElementById("apellido2Fallecido").readOnly = false;
            document.getElementById("nombre1Fallecido").readOnly = false;
            document.getElementById("nombre2Fallecido").readOnly = false;

            document.getElementById("particulaFallecido").disabled = false;

            cargarSexoDisabled("sexo", sexoF, "div-sexo", true);
        } else {
            cargarSexoDisabled("sexo", sexoF, "div-sexo", false);

            document.getElementById("particulaFallecido").disabled = true;
        }
    } else {
        cargarSexoDisabled("sexo", sexoF, "div-sexo", false);
        document.getElementById("particulaFallecido").disabled = 'disabled';
    }

    //tipoDeclarante();

    //cargarCmbDocAntecedentes(item, 'docAntecedente');
    document.getElementById("camposMostrar").value = document.getElementById("camposMostrar").value.replace(/\'/g, "\"");
    document.getElementById("listaNotas").value = document.getElementById("listaNotas").value.replace(/\'/g, "\"");
    document.getElementById("docAntecedente").onchange();

    if (seleccionarDocAntecedente) {
        document.getElementById("div-testigos").style.display = "";

        if (document.getElementById("docAntecedente").value === '') {
            var elem = document.getElementById("docAntecedente");
            var selectedNode = elem.options[elem.selectedIndex];

            document.getElementById("docAntecedente").value = selectedNode.value;
        }
        if (claseDocT1 != "") {
            mostrarBloque('camposMostrar', document.getElementById("docAntecedente").value, true, "div-testigos");
        } else {
            mostrarBloque('camposMostrar', document.getElementById("docAntecedente").value);
        }
        cargarNotas(document.getElementById("docAntecedente").value, 'table-notas');
    }

    //testigos
    if (document.getElementById('numDocTestigo1').value === '' && document.getElementById('numDocTestigo2').value === '') {
        document.getElementById('numDocTestigo1').disabled = true;
        document.getElementById('apellido1Testigo1').disabled = true;
        document.getElementById('particulaTestigo1').disabled = true;
        document.getElementById('apellido2Testigo1').disabled = true;
        document.getElementById('nombre1Testigo1').disabled = true;
        document.getElementById('nombre2Testigo1').disabled = true;

        document.getElementById('numDocTestigo2').disabled = true;
        document.getElementById('apellido1Testigo2').disabled = true;
        document.getElementById('particulaTestigo2').disabled = true;
        document.getElementById('apellido2Testigo2').disabled = true;
        document.getElementById('nombre1Testigo2').disabled = true;
        document.getElementById('nombre2Testigo2').disabled = true;
    }

    if (imprimirBorrador) {
        $('input[type=text]').attr('readOnly', 'readonly');
        $("input[type=checkbox]").attr("disabled", "disabled");
        $('select').attr('disabled', 'disabled');
    }

    cambioDocumentoPresentado();

    setInterval(function() {

        var horaActual = document.getElementById('horaActual').value;

        if (horaActual.length == 5) {
            var hh = horaActual.substr(0, 2);
            var mm = horaActual.substr(3, 7);

            if (mm == 59) {
                mm = '00';

                if (hh == 23) {
                    hh = '00';
                } else {
                    hh = +hh + 1;
                }
            } else {
                mm = +mm + 1;
            }

            document.getElementById('horaActual').value = hh + ':' + mm;
        }
    }, 60000);

    if (document.getElementById("datoFechaMayor").value == 'S') {
        cambiarTab('tabs-1');
        getMensajeError('def', 'exprcd.val.error.certificadomedico.fechamayor');
        document.getElementById('fechaDefuncion').focus();
        document.getElementById("datoFechaMayor").value = 'N';
        $("#tab_title_5").addClass('disabled_ani');
        return false;
    }

}

/**
 * Muestra u oculta el texto que solicita la selección del documento antecedente 
 * del registro civil.
 */
function cambioDocumentoPresentado() {
    var select = document.getElementById('docAntecedente');

    if (select.value != '') {
        document.getElementById('titulo-doc-presentado').innerHTML = select.options[select.selectedIndex].innerHTML;
    } else {
        document.getElementById('titulo-doc-presentado').innerHTML = document.getElementById('docPresentadoTxt').value;
    }
}

/**
 * Habilita y deshabilita los campos requeridos del formulario expedirregistrocivildefuncion.jsp
 * @param item número de identificación del formulario.
 */
function tipoDeclarante(item, declaranteJuridico) {
    //tipo declarante
    if (document.getElementById("tipoDenunciante").value == 'J') {
        document.getElementById("juridico").style.display = "";
        document.getElementById("natural").style.display = "none";

        //Para cargar los declarantes juridicos.
        if (document.getElementById('denunciantes').value !== '') {
            poblarCmbGeneral('denunciantes', 'tipoDenuncianteJuridico', declaranteJuridico);
        } else {
            cargarCmbGeneral('tipoDenuncianteJuridico', 'getdeclarantesjuridicos', 'item=' + item);
        }

    } else {
        document.getElementById("juridico").style.display = "none";
        document.getElementById("natural").style.display = "";
    }
}

/**
 * Muestra u oculta la clase y el número del documento de 
 * identidad para un tipo de declarante.
 *  */
function showDatosDeclarante() {
    if (document.getElementById("tipoDenunciante").value == 'N') {
        document.getElementById("div-tipoDenunciante").style.display = "";
    } else {
        document.getElementById("div-tipoDenunciante").style.display = "none";
        document.getElementById("claseDocDenunciante").value = '';
        document.getElementById("numDocDenunciante").value = '';
    }
}

/**
 * Función encargada de validar los campos obligatorios 
 * del formulario registrocivildefuncion.jsp.
 * Leonardo Reyes - 2013-01-11.
 * Modificado: validar que los testigos solo sean incluidos 
 *              cuando el tipo de declarante es natural
 * Autor:       Leonardo Herrera Rojas
 * Fecha        18-03-2015
 */
function validarExpedirRCD() {
    if (document.getElementById("claseDocIFallecido").value == "") {
        getMensajeError('def', 'exprcd.error.clasedocinscrito');
        cambiarTab('tabs-1');
        document.getElementById("claseDocIFallecido").focus();
        return false;
    } else if (document.getElementById("docAntecedente").value == "") {
        cambiarTab('tabs-1');
        getMensajeError('def', 'exprcd.val.error.docAntecedente');
        document.getElementById("docAntecedente").focus();
        return false;
    } else if (document.getElementById("tipoDenunciante").value == "") {
        getMensajeError('def', 'exprcd.error.denunciante.tipo');
        cambiarTab('tabs-2');
        document.getElementById("tipoDenunciante").focus();
        return false;
    } else if (document.getElementById("tipoDenunciante").value == "N"
            && document.getElementById("claseDocDenunciante").value == "") {
        getMensajeError('def', 'exprcd.error.denunciante.clasedoc');
        cambiarTab('tabs-2');
        document.getElementById("claseDocDenunciante").focus();
        return false;
    } else if (document.getElementById("tipoDenunciante").value == "N"
            && document.getElementById("numDocDenunciante").value == "") {
        getMensajeError('def', 'exprcd.error.denunciante.numdoc');
        cambiarTab('tabs-2');
        document.getElementById("numDocDenunciante").focus();
        return false;
    } else if (document.getElementById("tipoDenunciante").value == "N"
            && document.getElementById("claseDocIFallecido").value == document.getElementById("claseDocDenunciante").value
            && document.getElementById("numDocDenunciante").value == document.getElementById("numDocFallecido").value
            ) {
        getMensajeError('def', 'exprcd.val.error.inscdenunciante');
        cambiarTab('tabs-2');
        document.getElementById("claseDocDenunciante").focus();
        return false;
    } else if (document.getElementById("claseDocTestigo1").value == ""
            && document.getElementById("tipoDenunciante").value == "N") {
        getMensajeError('def', 'exprcd.error.testigo1.clasedoc');
        cambiarTab('tabs-3');
        document.getElementById("claseDocTestigo1").focus();
        return false;
    } else if (document.getElementById("claseDocTestigo2").value == ""
            && document.getElementById("tipoDenunciante").value == "N") {
        getMensajeError('def', 'exprcd.error.testigo2.clasedoc');
        cambiarTab('tabs-3');
        document.getElementById("claseDocTestigo2").focus();
        return false;
    }

    if (document.getElementById("docTestigos").value !== '') {
        var json = JSON.parse((document.getElementById("docTestigos").value.replace(/\r?\n|\r/g, "")));
        if (json.val[0].v.indexOf(document.getElementById("docAntecedente").value) === -1
                && ((document.getElementById("claseDocTestigo1").value !== "" && document.getElementById("claseDocTestigo1").value !== document.getElementById('testigo').value)
                        || document.getElementById("claseDocTestigo2").value !== "" && document.getElementById("claseDocTestigo1").value !== document.getElementById('testigo').value)) {
            cambiarTab('tabs-1');
            getMensajeError('def', 'exprcd.val.error.docAntecedenteTestigos');
            document.getElementById("docAntecedente").focus();
            return false;
        }
    }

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
            alert(err);
        }
    }
    if (document.getElementById('claseDocTestigo1').value === document.getElementById('testigo').value){
        document.getElementById('numDocTestigo1').value = '';
        document.getElementById('numDocTestigo1').style.display = 'none';
    } else {
        document.getElementById('numDocTestigo1').style.display = '';
    }

    if (document.getElementById('claseDocTestigo2').value === document.getElementById('testigo').value) {
        document.getElementById('numDocTestigo2').value = '';
        document.getElementById('numDocTestigo2').style.display = 'none';
    } else {
        document.getElementById('numDocTestigo2').style.display = '';
    }
    return true;
}

/**
 * Función utilizada para validar la salida de un formulario sin realizar una 
 * grabación de datos.
 * @param url url (sin extensión) a donde se redireccionara el formulario.
 * @param campo nombre del campo oculto donde se encuentra el mensaje a mostrar.
 */
function cancelarFrm(url, campo) {
    var confirmacion = confirm(document.getElementById(campo).value);
    document.getElementById("operacion").value = '';
    $('#operacion').attr('value', "");

    if (confirmacion) {
        window.location = url.concat('.jsp?modulo=', document.getElementById('modulo').value, '&item=', document.getElementById('item').value);
    }
}

/**
 * Función encargada de validar los campos obligatorios y las fechas ingresadas 
 * del formulario registrocivildefuncion.jsp.
 * 
 * Leonardo Reyes - 2013-01-11.
 */
function validarGrabarRCD() {
    /**
     * Validación de los campos obligatorios.
     */
    if (document.getElementById("apellido1Fallecido").value == "") {
        cambiarTab('tabs-1');
        getMensajeError('def', 'exprcd.error.inscrito.apellido1');
        document.getElementById("apellido1Fallecido").focus();
        return false;
    } else if (document.getElementById("nombre1Fallecido").value == "") {
        cambiarTab('tabs-1');
        getMensajeError('def', 'exprcd.error.inscrito.nombre1');
        document.getElementById("nombre1Fallecido").focus();
        return false;
    } else if (document.getElementById("sexo").value == "") {
        cambiarTab('tabs-1');
        getMensajeError('def', 'exprcd.error.inscrito.sexo');
        document.getElementById("sexo").focus();
        return false;
    } else if (document.getElementById("paisDefuncion").value == "") {
        cambiarTab('tabs-1');
        getMensajeError('def', 'exprcd.val.error.paisdefuncion');
        document.getElementById("paisDefuncion").focus();
        return false;
    } else if (document.getElementById("departamentoDefuncion").value == "") {
        cambiarTab('tabs-1');
        getMensajeError('def', 'exprcd.val.error.deptodefuncion');
        document.getElementById("departamentoDefuncion").focus();
        return false;
    } else if (document.getElementById("municipioDefuncion").value == "") {
        cambiarTab('tabs-1');
        getMensajeError('def', 'exprcd.val.error.mpiodefuncion');
        document.getElementById("municipioDefuncion").focus();
        return false;
    } else if (document.getElementById("fechaDefuncion").value == "") {
        cambiarTab('tabs-1');
        getMensajeError('def', 'exprcd.error.inscrito.fchdefuncion');
        document.getElementById("fechaDefuncion").focus();
        return false;
    } else if (valFechaMayorA(document.getElementById('fechaDefuncion').value, document.getElementById('fechaInscripcion').value)) {
        cambiarTab('tabs-1');
        getMensajeError('def', 'exprcd.val.error.defuncionmayor');
        document.getElementById('fechaDefuncion').focus();
        return false;
    } else if (document.getElementById("fechaSentencia").value != "" &&
            valFechaMayorA(document.getElementById('fechaDefuncion').value, document.getElementById('fechaSentencia').value)) {
        cambiarTab('tabs-1');
        getMensajeError('def', 'exprcd.val.error.fechasentencia');
        document.getElementById('fechaDefuncion').focus();
        return false;
        /* } else if (document.getElementById("horaDefuncion").value == "") {
         cambiarTab('tabs-1');
         getMensajeError('def', 'exprcd.error.inscrito.horadefuncion');
         document.getElementById("horaDefuncion").focus();
         return false;*/

        // Existe una validacion si la hora de defuncion es mayor a la hora actual

    } else if (document.getElementById("fechaDefuncion").value == document.getElementById("fechaInscripcion").value
            && !validarHoraMenorIgualA(document.getElementById("horaDefuncion").value, document.getElementById("horaActual").value)) {
        cambiarTab('tabs-1');

        var mensaje = document.getElementById('msgHora').value.replace('{0}', document.getElementById("horaActual").value);
        alert(mensaje.replace('\n', ''));
        document.getElementById("horaDefuncion").focus();
        return false;
    } else if (document.getElementById("docAntecedente").value == "") {
        cambiarTab('tabs-1');
        getMensajeError('def', 'exprcd.val.error.docAntecedente');
        document.getElementById("docAntecedente").focus();
        return false;
    }

    if (document.getElementById("tipoDenunciante").value == "N") {
        if (document.getElementById("apellido1Denunciante").value == "") {
            cambiarTab('tabs-2');
            getMensajeError('def', 'exprcd.val.error.denunciante.apellido1');
            document.getElementById("apellido1Denunciante").focus();
            return false;
        } else if (document.getElementById("nombre1Denunciante").value == "") {
            cambiarTab('tabs-2');
            getMensajeError('def', 'exprcd.val.error.denunciante.nombre1');
            document.getElementById("nombre1Denunciante").focus();
            return false;
        }
    } else if (document.getElementById("tipoDenuncianteJuridico").value == "") {
        cambiarTab('tabs-2');
        getMensajeError('def', 'exprcd.val.error.denunciante.juridico');
        document.getElementById("tipoDenuncianteJuridico").focus();
        return false;
    }
    
    if (document.getElementById("docAntecedente").value === 'CM') {
        if (document.getElementById("numCertificadoDefuncion").value == "") {
            cambiarTab('tabs-3');
            getMensajeError('def', 'exprcd.val.error.numcertificado');
            document.getElementById("numCertificadoDefuncion").focus();
            return false;
        }
        if (document.getElementById("nombreFuncionario").value == "") {
            cambiarTab('tabs-3');
            getMensajeError('def', 'exprcd.val.error.funcionario');
            document.getElementById("nombreFuncionario").focus();
            return false;
        }
        if (document.getElementById("cargoFuncionario").value == "") {
            cambiarTab('tabs-3');
            getMensajeError('def', 'exprcd.val.error.cargo');
            document.getElementById("cargoFuncionario").focus();
            return false;
        }
    }

    if (document.getElementById("nombreFuncionarioAutoriza").value == "") {
        getMensajeError('def', 'exprcd.val.error.autoriza.funcionario');
        document.getElementById("nombreFuncionarioAutoriza").focus();
        return false;
    }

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

    if (document.getElementById("reconfirmar").value == 'S') {
        if (document.getElementById('msgReconfirmar').value !== '') {
            var nombre = document.getElementById("apellido1Fallecido").value.replace("'", "\'") + ' '
                    + document.getElementById("apellido2Fallecido").value.replace("'", "\'") + ' '
                    + document.getElementById("nombre1Fallecido").value.replace("'", "\'") + ' '
                    + document.getElementById("nombre2Fallecido").value.replace("'", "\'");
            var idF = document.getElementById("claseDocIFallecido").options[document.getElementById("claseDocIFallecido").selectedIndex].innerHTML
                    + ' ' + document.getElementById("numDocFallecido").value;

            var reconfirmar = document.getElementById('msgReconfirmar').value;
            reconfirmar = reconfirmar.replace("{0}", nombre);
            reconfirmar = reconfirmar.replace("{1}", idF);

            $('#reconfirmar').attr('value', "N");
            return confirm(reconfirmar);

        }
    } else if (document.getElementById("reconfirmar").value === 'N') {
        /* if (document.getElementById("apellido1FallecidoH").value != document.getElementById("apellido1Fallecido").value ||
         document.getElementById("apellido2FallecidoH").value != document.getElementById("apellido2Fallecido").value ||
         document.getElementById("nombre1FallecidoH").value != document.getElementById("nombre1Fallecido").value ||
         document.getElementById("nombre2FallecidoH").value != document.getElementById("nombre2Fallecido").value ||
         document.getElementById("numDocFallecidoH").value != document.getElementById("numDocFallecido").value ||
         document.getElementById("claseDocIFallecidoH").value != document.getElementById("claseDocIFallecido").value ||
         document.getElementById("particulaFallecidoH").value != document.getElementById("particulaFallecido").value) {
         alert(document.getElementById('msgReiniciar').value);
         document.forms["frmexprcd"].action = 'registrocivildefuncion.jsp?modulo=' + document.getElementById('modulo').value + '&item=' + document.getElementById('item').value;
         } else {*/
        $('input[type=text]').attr('disabled', false);
        $("input[type=checkbox]").attr("disabled", false)
        $('select').attr('disabled', false);
        //  }
    }

    return true;
}

/**
 * Usado para cargar la tabla de selección de notas.
 * @param docAntecendente valor del documento antecedente a usar para como filtro en las notas.
 * @param tabla nombre de la tabla donde se cargan las notas.
 * 
 * Modificado: los campos generados para los comentarios del usuario  
 *             se amplían a 100 caracteres 
 * Autor:       Leonardo Herrera Rojas
 * Fecha        19-03-2015
 * 
 * Modificado:  Si el tipo de nota es Libro de Varios se deshabilita su descripción
 *              y se coloca la palabra FOLIO en ese campo. Se marca el checkbox y 
 *              se le añade un llamdo al metodo handleClickLibroVarios en el evento
 *              onclick.
 * Autor:       Jose Polo
 * Fecha        01-03-2018
 * 
 */
function cargarNotas(docAntecendente, tabla) {

    if (document.getElementById("listaNotas").value !== '' && docAntecendente !== '') {
        try {
            var json = JSON.parse((document.getElementById("listaNotas").value.replace(/\r?\n|\r/g, "")));
            var index;
            var notasDesc = document.getElementById("listaNotasDesc").value;
            notasDesc = notasDesc.replace("232:;", "232:");
            var ret = {};
            if (!$.isEmptyObject(notasDesc)){
                notasDesc.replace(/(\b[^;:]+):([^;]+)/g, function ($0, param, value) {
                    ret[param] = value;
                });
            }
            for (index in json.notas) {
                if (docAntecendente === json.notas[index].da) {
                    var indexNotas;

                    var table = document.getElementById(tabla);
                    var olTBody = table.tBodies[0];
                    var newTBody = document.createElement('tbody');

                    var columna;
                    var columna1;
                    var columna2;
                    var columna3;

                    var fila;

                    for (indexNotas in json.notas[index].n) {
                        fila = newTBody.insertRow(indexNotas);
                        fila.className = "trData";

                        columna1 = fila.insertCell(0);

                        columna = document.createElement("input");
                        columna.type = "checkbox";
                        columna.name = "nota" + indexNotas;
                        columna.id = "nota" + indexNotas;
                        columna.value = json.notas[index].n[indexNotas].c;

                        if (json.notas[index].n[indexNotas].c === 232) {
                            columna.setAttribute('onclick', 'handleClickLibroVarios(this)');
                            if (document.getElementById('clickLibroVarios').value === 'true' ||
                                    document.getElementById('clickLibroVarios').value === '') {
                                columna.checked = true;
                            } else {
                                columna.checked = false;
                            }
                        } else {
                            columna.checked = (json.notas[index].n[indexNotas].c in ret) ? true : false;
                        }

                        columna1.appendChild(columna);

                        columna2 = fila.insertCell(1);
                        columna2.innerHTML = json.notas[index].n[indexNotas].d;

                        columna3 = fila.insertCell(2);
                        columna = document.createElement("input");
                        columna.type = "text";
                        columna.name = "notaDescripcion" + indexNotas;
                        columna.id = "notaDescripcion" + indexNotas;
                        columna.size = 100;
                        columna.maxLength = 100;
                        columna.setAttribute('onKeyUp', 'contarCaracteresNotasExpedir ()');
                        if (json.notas[index].n[indexNotas].c === 232) {
                            columna.value = '';
                            columna.readOnly = true;
                        } else {
                            columna.value = (json.notas[index].n[indexNotas].c in ret) ? ret[json.notas[index].n[indexNotas].c] : "";
                        }
                        columna3.appendChild(columna);
                    }

                    olTBody.parentNode.replaceChild(newTBody, olTBody);
                    document.getElementById("numNotas").value = ++indexNotas;
                }
            }
        } catch (err) {
        }
    }
}

/**
 * Funcion encargada de controlar la cantidad de caracteres ingresados que conformaran la 
 * la seccion de espacios de notas de docuemnto expedir RCD
 *
 * Autor:       Carlos Alberto Tafur
 * Fecha        02-11-2022
 * 
 * */
function contarCaracteresNotasExpedir(){
    var sizeNota = 0;
    var entrartabla = false;
    setTimeout(function(){
    
    var descAntecedente = document.getElementById('descAntecedente').value.length ;
    sizeNota = descAntecedente+sizeNota;
    console.log( "caracteres documento antecedente  = " + descAntecedente);
    
    var descDeclarante = document.getElementById('descDeclarante').value.length ;
    sizeNota = descDeclarante+sizeNota;
    console.log( "caracteres descripcion declarante = " + descDeclarante);
    
    //recorre los valores de tabla dinamica segun documento antecedente 
    if (document.getElementById('numNotas') !== null) {  
        for (i = 0; i < document.getElementById('numNotas').value; i++) {
            if (document.getElementById('nota' + i).checked) {
                entrartabla =true;
                
                sizeNota = document.getElementById('notaDescripcion' + i).value.length +sizeNota;                
                console.log( "caracteres tabla dinamica"+ i + " = "  + 
                    document.getElementById('notaDescripcion' + i).value.length);
                
                //dependiendo nota seleccionada se agregara caracteres
                sizeNota = document.getElementById('nota' + i).value === "29"  ? sizeNota + 15: sizeNota;
                sizeNota = document.getElementById('nota' + i).value === "34"  ? sizeNota + 7 : sizeNota;
                sizeNota = document.getElementById('nota' + i).value === "36"  ? sizeNota + 43: sizeNota;
                sizeNota = document.getElementById('nota' + i).value === "232" ? sizeNota + 17: sizeNota;
            }
        }
    }
    console.log( 'Total caractreres ingresados es '+ sizeNota);
    
    //ajuste si no entra a la tabla
    sizeNota = entrartabla === false? sizeNota-1: sizeNota;
    
    /**
    * valores de caractreres que seran agregados al generar el borrador en PDF
    * 12 = descripcion abreviada documento presentado = *OTRO:XX - ; *
    * 13 = descripcion abreviada tipo declarante juridico = *OTRO:XXX - ; *
    */
    sizeNota = descAntecedente >0 ? sizeNota+12: sizeNota;
    sizeNota = descDeclarante >0 ? sizeNota+13: sizeNota;
    
    /**
     * 10= valor de carecteres de fecha *DD/MM/AAAA*
     */
    sizeNota = sizeNota >0 ? sizeNota+10: sizeNota;
    
  
    if (!isLogitudPermitidaNota('rcd', sizeNota)){
        var num = numCaracteresExcedente('rcd', sizeNota);
        getMensajeErrorParametro('', 'comunes.superar.caractreres', num);
    }
    if (sizeNota >0) 
        console.log( "Total de caracteres que tendra el borrador es " + sizeNota);             
    });
} 

/**
 * Funcion encargada de controlar la cantidad de caracteres ingresados que conformaran la 
 * la seccion de espacios de notas de docuemento a reemplazo RCD
 *
 * Autor:       Carlos Alberto Tafur
 * Fecha        02-11-2022
 * 
 * */
function contarCaracteresNotasRemplazo(){
   setTimeout(function(){
       
        var formatAntecNotas =0;
        var sizetablaNota = 0;
        
         //recorre los valores de tabla dinamica segun documento antecedente
        if (document.getElementById('numNotas') !== null) {  
            for (i = 0; i < document.getElementById('numNotas').value; i++) {			
                sizetablaNota = document.getElementById('notaDescripcion' + i).value.length +sizetablaNota;
                console.log( "caracteres tabla dinamica --> "+ i + " = "  + 
                            document.getElementById('notaDescripcion' + i).value.length);
            }
        }
        if (document.getElementById('formatAntecNotas') !== null){
           formatAntecNotas = document.getElementById('formatAntecNotas').value.length;
        }
        
        // no se mostrara valor por que solo tiene el valor inicial de la nota. input vacio 
        if (sizeNota >7)
           console.log('cantidad de caracteres docuemento antecedente = ' +formatAntecNotas );
       
        console.log('cantidad de caracteres descripcion declarante = ' +
                 document.getElementById("descDeclarante").value.length );
        var txtnota34 = document.getElementById('txtnota34').value.length;
        console.log('cantidad de caraceteres de otro comentario = ' + txtnota34);
        
        // se comienza a construir cadena de texto para generar el borrador PDF
        var cadenaNotas = "";
        //Se corrige error tipográfico HU-85.
        cadenaNotas +="SERIAL REEMPLAZA A:SERIAL;xxxxxxxxxx;FECHA DE INSCRIPCION;xx/yy/zzzz";
        if (document.getElementById('div-corNotas').style.display !== 'none') {
            var notasSel = 0;
            for (i = 0; i < document.getElementById('numNotas').value; i++) {
                if (document.getElementById('nota' + i).checked) {
                    notasSel++;
                    if (document.getElementById('notaDescripcion' + i).value === '') {
                        cambiarTab('tabs-6');
                        getMensajeError('def', 'rercd.error.faltadescnota');
                        document.getElementById('notaDescripcion' + i).focus();
                    }
                    //Control de calculo de caracteres para espacio de notas
                    cadenaNotas += document.getElementById('notaNombre'.concat(i)).value +
                            ":" + document.getElementById('notaDescripcion'.concat(i)).value+"; ";
                }
            }
            if (notasSel == 0) {
                cambiarTab('tabs-6');
                getMensajeError('def', 'rercd.error.taltanotas');
            }
        }

        var cadMotivos = document.getElementById('strMotivosRRCD').value;

        //Condicion para hacer el calculo de caracteres permitidos en reemplazo RCD
        if (document.getElementById('div-notasAdi').style.display !== 'none') {
            $('#tabNotasAdic tr').each(function () {
                $(this).find('td').each(function () {

                    var sId = $(this).find('input').attr('id');
                    if (sId !== null && sId !== '' && typeof sId !== "undefined") {

                        if (!$('#' + sId).is('[readonly]')) {
                            var idLabel = sId.replace("txtnota", "labelNota");
                            var sLabel = $('#' + idLabel).text();
                            if (cadMotivos !== null && cadMotivos !== '' && typeof cadMotivos !== "undefined") {
                                cadMotivos = cadMotivos.replace(sLabel.concat(":;"),"");
                            }
                            cadenaNotas += sLabel.concat(":").concat($('#' + sId).val()).concat("; ");
                        }
                    }
                });
            });
            
            //evalua si hay caracteres en Input y agrega cadena de texto del borrador 
            var antecedentNota = document.getElementById('formatAntecNotas').value;
            if (antecedentNota !== null && antecedentNota !== '' && typeof antecedentNota !== "undefined") {
                var antecedentNotaCant = document.getElementById('formatAntecNotas').value.length;
                if (antecedentNotaCant > 7){
                   cadenaNotas = cadenaNotas.concat("OTRO:".concat(antecedentNota)); 
                }
            }
            
            //evalua si hay caracteres en Input y agrega cadena de texto del borrador
            var tipoJuridico = document.getElementById("tipoDeclaranteJuridico").value;
            if (tipoJuridico !== null && tipoJuridico !== '' && typeof tipoJuridico !== "undefined") {
                var descJuridico = document.getElementById("descDeclarante").value;

                if (descJuridico !== null && descJuridico !== '' && typeof descJuridico !== "undefined") {
                    cadenaNotas = cadenaNotas.concat("OTRO:").concat(tipoJuridico);
                    cadenaNotas = cadenaNotas.concat(" - ").concat(descJuridico).concat("; ");
                }
            }

            cadenaNotas = cadenaNotas.replace(/OTRO\s\(COMENTARIO\)/g,"OTRO");
            cadenaNotas = cadenaNotas.replace(/OTRO\s\(MOTIVO DE REEMPLAZO\)/g,"OTRO MR");

            var sizeNota = cadenaNotas.length;
            console.log("cadenaNotas nuevo metodo = " + cadenaNotas);
            console.log("Long cadenaNotas nuevo metodo = " + sizeNota);

            if (!isLogitudPermitidaNota('rcd', sizeNota)){
               var num = numCaracteresExcedente('rcd', sizeNota);
               getMensajeErrorParametro('', 'comunes.superar.caractreres', num);
           }
        }
    });
}  
/**
 * Funcion encargada de cambiar el valor del campo oculto clickLibroVarios al 
 * hacerse click sobre el checkbox que corresponde al libro de varios. El parametro
 * clickLibroVarios se usa para mantener el estado del checkbox.
 * @param check
 * @returns void
 */
function handleClickLibroVarios(check) {
    if (check) {
        if (check.checked) {
            document.getElementById('clickLibroVarios').value = 'true';
        } else {
            document.getElementById('clickLibroVarios').value = 'false';
        }
    }
}

/**
 * Usado para agragar notas a la tabla de selección de notas.
 * @param docAntecendente valor del documento antecedente a usar para como filtro en las notas.
 * @param tabla nombre de la tabla donde se cargan las notas.
 * 
 * Modificado: los campos generados para los comentarios del usuario  
 *             se amplían a 100 caracteres 
 * Autor:       Leonardo Herrera Rojas
 * Fecha        19-03-2015
 * 
 * Modificado:  Si el tipo de notas es Libro de varios, se marca la casilla, se
 *              coloca la palabra Folio en la descripcion y se pone el campo como 
 *              solo lectura.
 * Autor:       Leonardo Herrera Rojas
 * Fecha        02-03-2018
 */
function adicionarNotas(docAntecendente, tabla) {
    if (document.getElementById("listaNotas").value !== '' && docAntecendente !== '') {
        try {
            var json = JSON.parse((document.getElementById("listaNotas").value.replace(/\r?\n|\r/g, "")));
            var index;
            var indexCampo = parseInt(document.getElementById("numNotas").value);
            if (indexCampo > -1) {
                indexCampo = indexCampo - 1;
            }

            for (index in json.notas) {
                if (docAntecendente === json.notas[index].da) {
                    var indexNotas;
                    var existe = false;

                    var table = document.getElementById(tabla);
                    var olTBody = table.tBodies[table.tBodies.length - 1];
                    var newTBody = document.getElementById("bodyNotas");


                    var columna;
                    var columna1;
                    var columna2;
                    var columna3;

                    var fila;

                    for (indexNotas in json.notas[index].n) {
                        existe = false;
                        var frm = document.getElementById("expedirrcd");
                        for (i = 0; i < frm.elements.length; i++) {
                            if (frm.elements[i].type == "checkbox" && frm.elements[i].value == json.notas[index].n[indexNotas].c) {
                                existe = true
                            }
                        }

                        if (existe == false) {
                            var pos = 0;
                            for (i = 0; i < frm.elements.length; i++) {
                                if (frm.elements[i].name.indexOf("notaNombre") > -1 && frm.elements[i].value < json.notas[index].n[indexNotas].d) {
                                    pos = pos + 1;
                                }
                            }

                            fila = newTBody.insertRow(pos);
                            fila.className = "trData";
                            indexCampo = indexCampo + 1;
                            columna1 = fila.insertCell(0);

                            columna = document.createElement("input");
                            columna.type = "checkbox";
                            columna.name = "nota" + indexCampo;
                            columna.id = "nota" + indexCampo;
                            columna.value = json.notas[index].n[indexNotas].c;

                            columna1.appendChild(columna);

                            columna2 = fila.insertCell(1);
                            columna2.innerHTML = json.notas[index].n[indexNotas].d;

                            columna3 = fila.insertCell(2);
                            columna = document.createElement("input");
                            columna.type = "text";
                            columna.name = "notaDescripcion" + indexCampo;
                            columna.id = "notaDescripcion" + indexCampo;
                            columna.size = 100;
                            columna.maxLength = 100;
                            columna.setAttribute('onKeyUp', 'contarCaracteresNotasRemplazo()');
                            if (json.notas[index].n[indexNotas].c === 232) {
                                columna.value = 'FOLIO';
                                columna.readOnly = true;
                            }
                            columna3.appendChild(columna);

                            columna = document.createElement("input");
                            columna.type = "hidden";
                            columna.name = "notaNombre" + indexCampo;
                            columna.id = "notaNombre" + indexCampo;
                            columna.value = json.notas[index].n[indexNotas].d;
                            columna3.appendChild(columna);
                        }
                        olTBody.parentNode.replaceChild(newTBody, olTBody);
                        document.getElementById("numNotas").value = indexCampo + 1;
                    }

                }
            }
        } catch (err) {
        }
    }
}

/**
 * Ejecuta un código ajax para obtener la fecha de inscripción.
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
 * @param sFrm nombre del bloque div donde se carga la fecha de inscripción.
 */
function getFechaInscripcion(sFrm) {
    $.ajax({
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "getfechainscripcion",
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function(datos) {
            document.getElementById(sFrm).innerHTML = datos;
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

/**
 * Limpia los campos de texto del inscrito, a excepción de la clase de documento.
 */
function limpiarDatosInscrito() {
    document.getElementById('numDocFallecido').value = '';
    document.getElementById('numDocFallecidoRC').value = '';
    document.getElementById('apellido1Fallecido').value = '';
    document.getElementById('particulaFallecido').value = 0;
    document.getElementById('apellido2Fallecido').value = '';
    document.getElementById('nombre1Fallecido').value = '';
    document.getElementById('nombre2Fallecido').value = '';
    document.getElementById('fechaDefuncion').value = '';
    document.getElementById('sexo').value = '';
}

function validarTipoDocumento(valorLista, valorCampo) {
    if (valorLista == "claseDocIFallecido") {
        if (document.getElementById(valorLista).value === 'CC' || document.getElementById(valorLista).value === 'TI'
                || document.getElementById(valorLista).value === 'PP') {
            valorCampo = "numDocFallecido";
        } else {
            valorCampo = "numDocFallecidoRC";
        }
    }
    $('#' + valorCampo).val('');
    if (document.getElementById(valorLista).value === 'CC' || document.getElementById(valorLista).value === 'RC'
            || document.getElementById(valorLista).value === 'TI') {
        $('#' + valorCampo).addClass("soloNumeros").on('keyup keydown keypress');
        $('.soloNumeros').keyup(function () {
            this.value = (this.value + '').replace(/[^0-9]/g, '');
        });
    } else {
        $('#' + valorCampo).removeClass("soloNumeros").off('keyup keydown keypress');
    }
}
/*
 * Funciones para opcion de reemplazo de registro civil de defunciÃƒÂ³n
 * Desarrollado por: Leonardo Herrera Rojas
 * Fecha: Mayo 14 de 2013
 */

/**
 * Usado para cargar la tabla de selecciÃƒÂ³n de notas.
 * @param docAntecendente valor del documento antecedente a usar para como filtro en las notas.
 * @param tabla nombre de la tabla donde se cargan las notas.
 */
function cargarMotivoReemplazo(docAntecendente, tabla) {
    var table = document.getElementById(tabla);
    for (var i = table.rows.length - 1; i > 0; i--)
    {

        table.deleteRow(i);
    }

    if (document.getElementById("listaNotas").value != '' && docAntecendente != '') {
        try {
            var json = JSON.parse((document.getElementById("listaNotas").value.replace(/\r?\n|\r/g, "")));
            var index;

            for (index in json.notas) {

                if (docAntecendente == json.notas[index].da) {
                    var indexNotas;



                    var olTBody = table.tBodies[0];

                    var newTBody = document.createElement('tbody');

                    var columna;
                    var columna1;
                    var columna2;

                    var fila;

                    for (indexNotas in json.notas[index].n) {
                        fila = newTBody.insertRow(indexNotas);
                        fila.className = "trData";

                        columna1 = fila.insertCell(0);

                        columna = document.createElement("input");
                        columna.type = "checkbox";
                        columna.name = "nota" + indexNotas;
                        columna.id = "nota" + indexNotas;
                        columna.value = json.notas[index].n[indexNotas].c;

                        columna1.appendChild(columna);

                        columna2 = fila.insertCell(1);
                        columna2.innerHTML = json.notas[index].n[indexNotas].d;

                    }

                    olTBody.parentNode.replaceChild(newTBody, olTBody);
                    document.getElementById("numNotas").value = ++indexNotas;
                }
            }
        } catch (err) {

        }
    }
}

/**
 * Realiza el cargue inicial del formulario de expedir rcd.
 * @param item número de identificación del formulario.
 * @param operacion operacion que se realiza en el formulario
 */
function cargarValReRCD(item, operacion) {
    if (operacion == "" || operacion == "VL-1") {
        getValidaciones(item, "validacion", "VL-1", "validacion");
    } else {

        getValidaciones(item, "validacion", "VL-1", "validacion");
        document.getElementById('motivo').style.visibility = "visible";
        cargarCmbDocAntecedentes(item, "tipoDocAntecednte");
        cargarNotasFormulario(item, "listaNotas");
        cargarNotasEvento("RCD", "IN,RS", "listaNotasRe")
        document.getElementById('tipoDocAntecednte').setAttribute("onchange", "cargarMotivoReemplazo(this.options[this.selectedIndex].value, 'table-notas');")
        getBloquesPresentar(item, 1, "camposMostrar");
    }
}

/**
 * Función encargada de validar los campos obligatorios 
 * del formulario reportedefuncion.jsp.
 */
function validarReRCD() {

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
            alert(err);
        }
    }
    return true;
}

/**
 * Cargar informacion de formulario de reemplazo de registro de defuncion
 */
function cargarExpReRCD(item, claseDocF, parIdF, sexoF, claseDocD, parIdD, claseDocT1, parIdT1,
        claseDocT2, parIdT2, paisD, deptoD, mpioD, corregD, nombreI, cargoI, mot,
        antecedente, notas, juzgado, fechaSentencia, cedMed, antecedenteAnt, tipoDeclarante, tipoDeclaranteJuridico,
        imprimirBorrador, cadenaClaseDoc, cadenaDescClaseDoc) {
    var camposClaseDoc = "claseDocIdentidadFallecido,claseDocIdentidadDenunciante,claseDocIdentidadT1,claseDocIdentidadT2";
    var selectedClaseDoc = claseDocF + "," + claseDocD + "," + claseDocT1 + "," + claseDocT2;
    var camposParticula = "particulaFallecido,particulaDenunciante,particulaTestigo1,particulaTestigo2";
    var selectedParticula = parIdF + "," + parIdD + "," + parIdT1 + "," + parIdT2;

    cargarSexoDisabled("sexo", sexoF, "div-sexo", true);
    cargarCmb(item, camposClaseDoc, selectedClaseDoc);
    cargarParticulas(camposParticula, selectedParticula);

    document.getElementById("cadenaClaseDoc").value = cadenaClaseDoc;
    document.getElementById("cadenaDescClaseDoc").value = cadenaDescClaseDoc;

    document.getElementById("particulaFallecidoO").value = parIdF;
    document.getElementById("particulaDenuncianteO").value = parIdD;/*
     document.getElementById("particulaTestigo1O").value = parIdT1;
     document.getElementById("particulaTestigo2O").value = parIdT2;*/
    document.getElementById("sexoO").value = sexoF;

    //Para cargar los declarantes juridicos.
    cambiarSelect('tipoDeclarante', tipoDeclarante);
    //cargarCmbGeneral("tipoDeclaranteJuridico", "getdeclarantesjuridicos", "item=" + item, tipoDeclaranteJuridico, true);
    if (tipoDeclaranteJuridico === '') {
        document.getElementById("tipoDeclaranteJuridico").value = '';
    }

    document.getElementById("claseDocIdentidadFallecidoO").value = claseDocF;
    document.getElementById("claseDocIdentidadDenuncianteO").value = claseDocD;/*
     document.getElementById("claseDocIdentidadT1O").value = claseDocT1;
     document.getElementById("claseDocIdentidadT2O").value = claseDocT2;*/

    var motivos = mot.split("|");
    var index;
    for (index in motivos) {
        mostrarBloque('camposMostrar', motivos[index]);
    }
    mot.indexOf("194") > -1 ? mostrarBloque('camposMostrar', antecedente, false) : mostrarBloque('camposMostrar', antecedente, "false");
    mot.indexOf("193") > -1 ? document.getElementById("div-corNotas").style.display = "block" : false;

    document.getElementById("div-inscrito").style.display = "block";
    document.getElementById("div-denunciante").style.display = "block";
    document.getElementById("div-testigos").style.display = "block";

    if (document.getElementById("div-autoJudicial").style.display == "none" &&
            document.getElementById("div-sentenciaJudicial").style.display == "none" &&
            document.getElementById("div-certificado").style.display == "none") {
        document.getElementById("div-funcionario").style.display = "none";
        document.getElementById("div-antecedente").style.display = "none";
    } else {
        document.getElementById("div-funcionario").style.display = "block";
        document.getElementById("div-antecedente").style.display = "block";
    }

    document.getElementById("div-lugarDefuncion").style.display = "block";
    document.getElementById("div-notasAdi").style.display = "block";

    var motLugar = mot.indexOf("196") > -1 ? false : true;
    paisD = paisD == '' || paisD == '0' ? 0 : paisD;
    deptoD = deptoD == '' || deptoD == '0' ? 0 : deptoD;
    mpioD = mpioD == '' || mpioD == '0' ? 0 : mpioD;
    getListadoPaises('Defuncion', 0, paisD, motLugar);
    if (validarSelect("paisDefuncion", paisD) == false) {
        document.getElementById("paisDefuncion").value = "0";
        deptoD = "0";
        mpioD = "0";
    } else {
        getListadoDepartamento('Defuncion', 0, paisD, deptoD, motLugar);
    }
    if (validarSelect("departamentoDefuncion", "0") == true) {
        document.getElementById("departamentoDefuncion").value = "0";
        deptoD = "0"
    }
    getListadoMunicipio('Defuncion', 0, mpioD, paisD, deptoD, motLugar);

    if (corregD > 0) {
        getListadoCorregimientos('Defuncion', 20, corregD, deptoD, mpioD, motLugar);
        document.getElementById("corregimientoDefuncionH").value = corregD;
    }

    document.getElementById("paisDefuncionH").value = paisD;
    document.getElementById("departamentoDefuncionH").value = deptoD;
    document.getElementById("municipioDefuncionH").value = mpioD;

    document.getElementById("nombreInspector").value = nombreI;
    document.getElementById("cargoInspector").value = cargoI;
    document.getElementById("cargoInspector").value = cargoI;

    document.getElementById("juzgado").value = juzgado;

    if (fechaSentencia != "") {
        document.getElementById("fechaSentencia").value = fechaSentencia.substring(8, 10) + '/' + fechaSentencia.substring(5, 7) + '/' + fechaSentencia.substring(0, 4);
    }

    antecedenteAnt != '00' && antecedente != antecedenteAnt ? cambioAntecendete(antecedenteAnt) : null;
    document.getElementById("numCertificadoDefuncion").value = cedMed;

    if (notas !== '') {
        cargarNotasRCD(item, notas, "table-notasAct");
        //cargarNotas('listaNotas', 'numNotas', valor, 'table-notas');
    }

    adicionarNotas(antecedente, "table-notas");
    adicionarNotas(antecedenteAnt, "table-notas");

    getValidaciones(item, "validacion", "VL-1", "grabar");


    document.getElementById('numDocIdentidadT1').value = document.getElementById('numDocIdentidadT1O').value;
    document.getElementById('apellido1T1').value = document.getElementById('apellido1Testigo1O').value;
    document.getElementById('apellido2T1').value = document.getElementById('apellido2Testigo1O').value;
    document.getElementById('nombre1T1').value = document.getElementById('nombre1Testigo1O').value;
    document.getElementById('nombre2T1').value = document.getElementById('nombre2Testigo1O').value;
    document.getElementById('numDocIdentidadT2').value = document.getElementById('numDocIdentidadT2O').value;
    document.getElementById('apellido1T2').value = document.getElementById('apellido1Testigo2O').value;
    document.getElementById('apellido2T2').value = document.getElementById('apellido2Testigo2O').value;
    document.getElementById('nombre1T2').value = document.getElementById('nombre1Testigo2O').value;
    document.getElementById('nombre2T2').value = document.getElementById('nombre2Testigo2O').value;
    document.getElementById("particulaTestigo1O").value = document.getElementById('pt1O').value;
    document.getElementById("particulaTestigo2O").value = document.getElementById('pt2O').value;
    document.getElementById("claseDocIdentidadT1O").value = document.getElementById('cdT1O').value;
    document.getElementById("claseDocIdentidadT2O").value = document.getElementById('cdT2O').value;


    if ((claseDocT1 === document.getElementById('cst').value
            && claseDocT2 === document.getElementById('cst').value)) {
        for (var testigo = 1; testigo < 3; testigo++) {
            document.getElementById('numDocIdentidadT' + testigo).readOnly = true;
            document.getElementById('apellido1T' + testigo).readOnly = true;
            document.getElementById('apellido2T' + testigo).readOnly = true;
            document.getElementById('particulaTestigo' + testigo).disabled = true;
            document.getElementById('nombre1T' + testigo).readOnly = true;
            document.getElementById('nombre2T' + testigo).readOnly = true;

            document.getElementById('numDocIdentidadT' + testigo).style.backgroundColor = "#9FF";
            document.getElementById('apellido1T' + testigo).style.backgroundColor = "#9FF";
            document.getElementById('apellido2T' + testigo).style.backgroundColor = "#9FF";
            document.getElementById('particulaTestigo' + testigo).style.backgroundColor = "#9FF";
            document.getElementById('nombre1T' + testigo).style.backgroundColor = "#9FF";
            document.getElementById('nombre2T' + testigo).style.backgroundColor = "#9FF";
        }
    }

    if (imprimirBorrador) {
        $('input[type=text]').attr('readOnly', 'readonly');
        $("input[type=checkbox]").attr("disabled", "disabled");
        $('select').attr('disabled', 'disabled');
    }
}


/**
 * Validar la consistencia los datos del registro que se desea reemplazar
 * 
 * Modificado: validar que los testigos solo sean incluidos 
 *              cuando el tipo de declarante es natural
 * Autor:       Leonardo Herrera Rojas
 * Fceha        18-03-2015
 * 
 * Modificado: Se cambia la forma de realizar validaciones para que se realicen todas.
 *             Se cambia la forma de presentar los mensajes de inconsistencia, 
 *             se presenta un único mensaje en el formulario principal con todas 
 *             las inconsistencias encontradas.
 * Autor:      Leonardo Reyes
 * Fceha       01-06-2015
 * 
 * Modificado: Eliminar validaciones para el campo horaDefuncion, en el que se adiciona una inconsistencia si el campo 
 * horaDefuncion genera un error por estar vacío. 
 * Autor:      Leidy Rico
 * Fecha:      28/10/2016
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
 * @param {type} item
 * @returns {Boolean}
 */
function validarParametros(item) {
    var inconsistencias = '';
    var mensajes = '';

    if (!validarSelect("sexo", document.getElementById('sexoO').value)) {
        mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.inscrito.nosexo';
        inconsistencias += 'CI_RCD_GENERO';
    } else if (document.getElementById('sexoO').value === '') {
        mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.inscrito.sexo';
        inconsistencias += 'CI_RCD_GENERO';
    }

    if (!validarSelect("tipoDeclarante", document.getElementById('tipoDeclaranteO').value)) {
        mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.denunciante.notipo';
        inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_TIPDECLARANTE';
    }

    if (!validarSelect("tipoDeclaranteJuridico", document.getElementById('tipoDeclaranteJuridicoO').value)) {
        mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.val.error.denunciante.nojuridico';
        inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_DECLARANTEJ';
    }

    if (document.getElementById('claseDocIdentidadFallecidoO').value !== '') {
        //poblarCmbArray("claseDocIdentidadFallecido", document.getElementById('cadenaClaseDoc').value, document.getElementById('cadenaDescClaseDoc').value, "-");
        cambiarSelect("claseDocIdentidadFallecido", document.getElementById('claseDocIdentidadFallecidoO').value);

        if (!validarSelect("claseDocIdentidadFallecido", document.getElementById('claseDocIdentidadFallecidoO').value)) {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.noclasedocinscrito';
            inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_CLASEDOCI';
        }

        jsValidarNumDocClaseMax(item, document.getElementById('claseDocIdentidadFallecidoO').value, document.getElementById('numDocIdentidadFallecido').value);
        if (document.getElementById('validarNumDocClaseMax').value === "false") {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.errordocinscrito';
            inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_NUMDOCI';
        }
    }

    if (!isNaN(document.getElementById('numDocIdentidadFallecido').value)
            && document.getElementById('numDocIdentidadFallecido').value !== ""
            && document.getElementById('claseDocIdentidadFallecidoO').value === "CC") {
        document.getElementById('numDocIdentidadFallecido').value = parseInt(document.getElementById('numDocIdentidadFallecido').value);
    }


    if (document.getElementById('claseDocIdentidadDenuncianteO').value !== '') {
        //poblarCmbArray("claseDocIdentidadDenunciante", document.getElementById('cadenaClaseDoc').value, document.getElementById('cadenaDescClaseDoc').value, "-");
        cambiarSelect("claseDocIdentidadDenunciante", document.getElementById('claseDocIdentidadDenuncianteO').value);

        if (!validarSelect("claseDocIdentidadDenunciante", document.getElementById('claseDocIdentidadDenuncianteO').value)) {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.denunciante.noclasedoc';

            if (!(inconsistencias.indexOf('CI_RCD_CLASEDOCD') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_CLASEDOCD';
            }
        }

        jsValidarNumDocClaseMax(item, document.getElementById('claseDocIdentidadDenuncianteO').value, document.getElementById('numDocIdentidadDenunciante').value);
        if (document.getElementById('validarNumDocClaseMax').value === "false") {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.errordocdenunciante';

            if (!(inconsistencias.indexOf('CI_RCD_NUMDOCD') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_NUMDOCD';
            }
        }
    }

    if (!isNaN(document.getElementById('numDocIdentidadDenunciante').value)
            && document.getElementById('numDocIdentidadDenunciante').value !== ""
            && document.getElementById('claseDocIdentidadDenuncianteO').value === "CC") {
        document.getElementById('numDocIdentidadDenunciante').value = parseInt(document.getElementById('numDocIdentidadDenunciante').value);
    }

    if (document.getElementById('claseDocIdentidadT1').disabled && document.getElementById('claseDocIdentidadT1O').value !== '') {
        //poblarCmbArray("claseDocIdentidadT1", document.getElementById('cadenaClaseDoc').value, document.getElementById('cadenaDescClaseDoc').value, "-");
        cambiarSelect("claseDocIdentidadT1", document.getElementById('claseDocIdentidadT1O').value);

        if (!validarSelect("claseDocIdentidadT1", document.getElementById('claseDocIdentidadT1O').value)) {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.testigo1.noclasedoc';

            if (!(inconsistencias.indexOf('CI_RCD_CLASEDOCT1') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_CLASEDOCT1';
            }
        }

        jsValidarNumDocClaseMax(item, document.getElementById('claseDocIdentidadT1O').value, document.getElementById('numDocIdentidadT1O').value);
        if (document.getElementById('validarNumDocClaseMax').value === "false") {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.errordoctestigo1';

            if (!(inconsistencias.indexOf('CI_RCD_NUMDOCT1') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_NUMDOCT1';
            }
        }
    }

    if (!isNaN(document.getElementById('numDocIdentidadT1').value) && document.getElementById('numDocIdentidadT1').value !== "" && document.getElementById('claseDocIdentidadT1O').value === "CC") {
        document.getElementById('numDocIdentidadT1').value = parseInt(document.getElementById('numDocIdentidadT1').value);
    }

    if (document.getElementById('claseDocIdentidadT2').disabled && document.getElementById('claseDocIdentidadT2O').value !== '') {
        //poblarCmbArray("claseDocIdentidadT2", document.getElementById('cadenaClaseDoc').value, document.getElementById('cadenaDescClaseDoc').value, "-");
        cambiarSelect("claseDocIdentidadT2", document.getElementById('claseDocIdentidadT2O').value);
        if (!validarSelect("claseDocIdentidadT2", document.getElementById('claseDocIdentidadT2O').value)) {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.testigo2.noclasedoc';

            if (!(inconsistencias.indexOf('CI_RCD_CLASEDOCT2') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_CLASEDOCT2';
            }
        }

        jsValidarNumDocClaseMax(item, document.getElementById('claseDocIdentidadT2O').value, document.getElementById('numDocIdentidadT2O').value);
        if (document.getElementById('validarNumDocClaseMax').value === "false") {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.errordoctestigo2';

            if (!(inconsistencias.indexOf('CI_RCD_NUMDOCT2') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_NUMDOCT2';
            }
        }
    }

    if (!isNaN(document.getElementById('numDocIdentidadT2').value) && document.getElementById('numDocIdentidadT2').value !== "" && document.getElementById('claseDocIdentidadT2O').value === "CC") {
        document.getElementById('numDocIdentidadT2').value = parseInt(document.getElementById('numDocIdentidadT2').value);
    }

    if (document.getElementById('paisDefuncion').disabled) {
        var error = false;

        if (!validarSelect("paisDefuncion", document.getElementById('paisDefuncionH').value)) {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.val.error.nopaisdefuncion';
            document.getElementById("paisDefuncion").disabled = false;
            document.getElementById("departamentoDefuncion").disabled = false;
            document.getElementById("municipioDefuncion").disabled = false;
            document.getElementById("corregimientoDefuncion").disabled = false;

            if (!(inconsistencias.indexOf('CI_RCD_PAISDEFUNCION') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_PAISDEFUNCION';
            }

            error = true;
        }

        if (!validarSelect("departamentoDefuncion", document.getElementById('departamentoDefuncionH').value)) {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.val.error.nodeptodefuncion';
            document.getElementById("paisDefuncion").disabled = false;
            document.getElementById("departamentoDefuncion").disabled = false;
            document.getElementById("municipioDefuncion").disabled = false;
            document.getElementById("corregimientoDefuncion").disabled = false;

            if (!(inconsistencias.indexOf('CI_RCD_DPTODEFUNCION') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_DPTODEFUNCION';
            }

            error = true;
        }

        if (!validarSelect("municipioDefuncion", document.getElementById('municipioDefuncionH').value)) {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.val.error.nompiodefuncion';
            document.getElementById("paisDefuncion").disabled = false;
            document.getElementById("departamentoDefuncion").disabled = false;
            document.getElementById("municipioDefuncion").disabled = false;
            document.getElementById("corregimientoDefuncion").disabled = false;

            if (!(inconsistencias.indexOf('CI_RCD_MPIODFUNCION') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_MPIODFUNCION';
            }

            error = true;
        }

        if (!validarSelect("corregimientoDefuncion", document.getElementById('corregimientoDefuncionH').value)) {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.val.error.nocorregdefuncion';
            document.getElementById("paisDefuncion").disabled = false;
            document.getElementById("departamentoDefuncion").disabled = false;
            document.getElementById("municipioDefuncion").disabled = false;
            document.getElementById("corregimientoDefuncion").disabled = false;

            if (!(inconsistencias.indexOf('CI_RCD_CORREGDEFUNCION') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_CORREGDEFUNCION';
            }

            error = true;
        }

        if (error) {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.val.error.nohaylugardefuncion';
        }
    }

    if (document.getElementById('fechaDefuncion').readOnly && document.getElementById('fechaDefuncion').value === '') {
        mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.inscrito.fchdefuncion';
        document.getElementById("fechaDefuncion").readOnly = false;

        if (!(inconsistencias.indexOf('CI_RCD_FCHDEFUNCION') >= 0)) {
            inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_FCHDEFUNCION';
        }
    }
    // comentado por leidy rico 
    /*if (document.getElementById('horaDefuncion').readOnly && document.getElementById('horaDefuncion').value === '') {
     mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.inscrito.horadefuncion';
     document.getElementById("horaDefuncion").readOnly = false;
     
     if (!(inconsistencias.indexOf('CI_RCD_HORADEFUNCION') >= 0)) {
     inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_HORADEFUNCION';
     }
     }*/

    if (document.getElementById('claseDocIdentidadFallecidoO').value === '') {
        mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.clasedocinscrito';

        if (!(inconsistencias.indexOf('CI_RCD_CLASEDOCI') >= 0)) {
            inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_CLASEDOCI';
        }
    }

    if (document.getElementById('claseDocIdentidadFallecidoO').value === 'SI' &&
            document.getElementById('numDocIdentidadFallecido').value !== '') {
        mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.errorclasedocinscrito';

        if (!(inconsistencias.indexOf('CI_RCD_CLASEDOCI') >= 0)) {
            inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_CLASEDOCI';
        }
    }

    if (document.getElementById('claseDocIdentidadFallecidoO').value !== 'SI' &&
            document.getElementById('numDocIdentidadFallecido').value === '') {
        mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.numdocinscrito';

        if (!(inconsistencias.indexOf('CI_RCD_NUMDOCI') >= 0)) {
            inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_NUMDOCI';
        }
    }

    if (document.getElementById('apellido1Fallecido').value === '') {
        mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.inscrito.apellido1';

        if (!(inconsistencias.indexOf('CI_RCD_APELLIDO1I') >= 0)) {
            inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_APELLIDO1I';
        }
    }

    if (document.getElementById('nombre1Fallecido').value === '') {
        mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.inscrito.nombre1';

        if (!(inconsistencias.indexOf('CI_RCD_NOMBRE1I') >= 0)) {
            inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_NOMBRE1I';
        }
    }

    if (document.getElementById('tipoDeclaranteO').value === '') {
        mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.denunciante.tipo';

        if (!(inconsistencias.indexOf('CI_RCD_TIPDECLARANTE') >= 0)) {
            inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_TIPDECLARANTE';
        }
    }

    if (document.getElementById('tipoDeclaranteO').value === 'J' && document.getElementById('tipoDeclaranteJuridicoO').value === '') {
        mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.val.error.denunciante.juridico';

        if (!(inconsistencias.indexOf('CI_RCD_DECLARANTEJ') >= 0)) {
            inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_DECLARANTEJ';
        }
    }

    if (document.getElementById('tipoDeclaranteO').value === 'N') {
        if (document.getElementById('claseDocIdentidadDenuncianteO').value === '') {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.denunciante.clasedoc';

            if (!(inconsistencias.indexOf('CI_RCD_CLASEDOCD') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_CLASEDOCD';
            }
        }

        if (document.getElementById('apellido1DenuncianteO').value === '') {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.val.error.denunciante.apellido1';

            if (!(inconsistencias.indexOf('CI_RCD_APELLIDO1D') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_APELLIDO1D';
            }
        }

        if (document.getElementById('nombre1DenuncianteO').value === '') {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.val.error.denunciante.nombre1';

            if (!(inconsistencias.indexOf('CI_RCD_NOMBRE1D') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_NOMBRE1D';
            }
        }

        if (document.getElementById('claseDocIdentidadDenuncianteO').value !== 'SI' && document.getElementById('numDocIdentidadDenunciante').value === '') {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.denunciante.numdoc';

            if (!(inconsistencias.indexOf('CI_RCD_NUMDOCD') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_NUMDOCD';
            }
        }

        if (document.getElementById('claseDocIdentidadDenuncianteO').value === 'SI' && document.getElementById('numDocIdentidadDenunciante').value !== '') {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.denunciante.errorclasedoc';

            if (!(inconsistencias.indexOf('CI_RCD_CLASEDOCD') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_CLASEDOCD';
            }
        }
    }

    if (document.getElementById('claseDocIdentidadT1O').value === ''
            && document.getElementById('tipoDeclaranteJuridicoO').value === "N") {
        mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.testigo1.clasedoc';
    }

    if (document.getElementById('claseDocIdentidadT1O').value !== ''
            && document.getElementById('tipoDeclaranteJuridicoO').value === "J") {
        mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.testigo.sininfo';
    }

    if ((document.getElementById('claseDocIdentidadT1O').value === 'SI' || document.getElementById('claseDocIdentidadT1O').value === 'ST') &&
            (document.getElementById('numDocIdentidadT1O').value !== '' ||
                    document.getElementById('apellido1Testigo1O').value !== '' ||
                    document.getElementById('apellido2Testigo1O').value !== '' ||
                    document.getElementById('nombre1Testigo1O').value !== '' ||
                    document.getElementById('nombre2Testigo1O').value !== '')) {
        mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.testigo1.errorclasedoc';

        if (!(inconsistencias.indexOf('CI_RCD_CLASEDOCT1') >= 0)) {
            inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_CLASEDOCT1';
        }
    }

    if (document.getElementById('claseDocIdentidadT1O').value !== '' && document.getElementById('claseDocIdentidadT1O').value !== 'SI' && document.getElementById('claseDocIdentidadT1O').value !== 'ST') {
        if (document.getElementById('numDocIdentidadT1O').value === '') {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.testigo1.numdoc';

            if (!(inconsistencias.indexOf('CI_RCD_NUMDOCT1') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_NUMDOCT1';
            }
        }

        if (document.getElementById('apellido1Testigo1O').value === '') {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.val.error.testigo1.apellido1';

            if (!(inconsistencias.indexOf('CI_RCD_APELLIDO1T1') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_APELLIDO1T1';
            }
        }

        if (document.getElementById('nombre1Testigo1O').value === '') {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.val.error.testigo1.nombre1';

            if (!(inconsistencias.indexOf('CI_RCD_NOMBRE1T1') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_NOMBRE1T1';
            }
        }
    }

    if (document.getElementById('tipoDeclaranteJuridicoO').value === "N") {
        if (document.getElementById('claseDocIdentidadT2O').value === '') {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.testigo2.clasedoc';

            if (!(inconsistencias.indexOf('CI_RCD_CLASEDOCT2') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_CLASEDOCT2';
            }
        }

        if (document.getElementById('claseDocIdentidadT2O').value !== ''
                && document.getElementById('tipoDeclaranteJuridicoO').value === "J") {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.testigo.sininfo';

            if (!(inconsistencias.indexOf('CI_RCD_CLASEDOCT2') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_CLASEDOCT2';
            }
        }

        if ((document.getElementById('claseDocIdentidadT2O').value === 'SI' || document.getElementById('claseDocIdentidadT2O').value === 'ST') &&
                (document.getElementById('numDocIdentidadT2O').value !== '' ||
                        document.getElementById('apellido1Testigo2O').value !== '' ||
                        document.getElementById('apellido2Testigo2O').value !== '' ||
                        document.getElementById('nombre1Testigo2O').value !== '' ||
                        document.getElementById('nombre2Testigo2O').value !== '')) {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.testigo2.errorclasedoc';

            if (!(inconsistencias.indexOf('CI_RCD_CLASEDOCT2') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_CLASEDOCT2';
            }
        }

        if (document.getElementById('claseDocIdentidadT2O').value !== '' && document.getElementById('claseDocIdentidadT2O').value !== 'SI' && document.getElementById('claseDocIdentidadT2O').value !== 'ST') {
            if (document.getElementById('numDocIdentidadT2O').value === '') {
                mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.testigo2.numdoc';

                if (!(inconsistencias.indexOf('CI_RCD_NUMDOCT2') >= 0)) {
                    inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_NUMDOCT2';
                }
            }

            if (document.getElementById('apellido1Testigo2O').value === '') {
                mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.val.error.testigo2.apellido1';

                if (!(inconsistencias.indexOf('CI_RCD_APELLIDO1T2') >= 0)) {
                    inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_APELLIDO1T2';
                }
            }

            if (document.getElementById('nombre1Testigo2O').value === '') {
                mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.val.error.testigo2.nombre1';

                if (!(inconsistencias.indexOf('CI_RCD_NOMBRE1T2') >= 0)) {
                    inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_NOMBRE1T2';
                }
            }
        }

        if (((document.getElementById('claseDocIdentidadT1O').value === 'SI' || document.getElementById('claseDocIdentidadT1O').value === 'ST') && (document.getElementById('claseDocIdentidadT2O').value !== 'SI' && document.getElementById('claseDocIdentidadT2O').value !== 'ST'))
                || ((document.getElementById('claseDocIdentidadT2O').value === 'SI' || document.getElementById('claseDocIdentidadT2O').value === 'ST') && (document.getElementById('claseDocIdentidadT1O').value !== 'SI' && document.getElementById('claseDocIdentidadT1O').value !== 'ST'))) {
            mensajes += (mensajes !== '' ? ',' : '') + 'exprcd.error.testigo';

            if (((document.getElementById('claseDocIdentidadT1O').value === 'SI' || document.getElementById('claseDocIdentidadT1O').value === 'ST') && (document.getElementById('claseDocIdentidadT2O').value !== 'SI' && document.getElementById('claseDocIdentidadT2O').value !== 'ST'))
                    && !(inconsistencias.indexOf('CI_RCD_CLASEDOCT2') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_CLASEDOCT2';
            }

            if (((document.getElementById('claseDocIdentidadT2O').value === 'SI' || document.getElementById('claseDocIdentidadT2O').value === 'ST') && (document.getElementById('claseDocIdentidadT1O').value !== 'SI' && document.getElementById('claseDocIdentidadT1O').value !== 'ST'))
                    && !(inconsistencias.indexOf('CI_RCD_CLASEDOCT1') >= 0)) {
                inconsistencias += (inconsistencias !== '' ? ',' : '') + 'CI_RCD_CLASEDOCT1';
            }
        }
    }

    if (document.getElementById('inconsistenciasR').value === '' && inconsistencias !== '') {
        document.getElementById('inconsistenciasR').value = inconsistencias;
    }

    //Se traen los mensajes de error si hay.
    if (mensajes !== '') {
        $.ajax({
            type: 'POST',
            dataType: 'html',
            contentType: 'application/x-www-form-urlencoded;charset=UTF-8',
            ifModified: true,
            url: 'mensajeerror',
            data: 'modMensaje=def&errores=' + mensajes,
            beforeSend: function (xhr) {
                var csrfToken = $("meta[name='_csrf']").attr("content");
                var csrfHeader = $("meta[name='_csrf_header']").attr("content");
                xhr.setRequestHeader(csrfHeader, csrfToken);
            },
            success: function (datos) {
                if (datos.indexOf('@@@@') >= 0) {
                    document.getElementById('inconsRO').innerHTML = datos.replace(/@@@@/g, '<br>');
                    document.getElementById('divErrorScroll').style.display = 'block';
                } else {
                    alert(datos);
                }
            },
            error: function(xhr){
                redirigirLogin(xhr);
            }
        });

        getMensajeError('', 'inconsistencias.registro.original.alert');
    }

    //Se limpian los datos del declarante.
    document.getElementById('tipoDeclarante').value = '';
    document.getElementById('tipoDeclaranteO').value = '';
    document.getElementById('tipoDeclaranteJuridico').value = '';
    document.getElementById('tipoDeclaranteJuridicoO').value = '';
    document.getElementById('descDeclarante').value = '';
    document.getElementById('claseDocIdentidadDenunciante').value = '';
    document.getElementById('claseDocIdentidadDenuncianteO').value = '';
    document.getElementById('numDocIdentidadDenunciante').value = '';
    document.getElementById('apellido1Denunciante').value = '';
    document.getElementById('apellido1DenuncianteO').value = '';
    document.getElementById('particulaDenunciante').value = '';
    document.getElementById('particulaDenuncianteO').value = '';
    document.getElementById('apellido2Denunciante').value = '';
    document.getElementById('apellido2DenuncianteO').value = '';
    document.getElementById('nombre1Denunciante').value = '';
    document.getElementById('nombre1DenuncianteO').value = '';
    document.getElementById('nombre2Denunciante').value = '';
    document.getElementById('nombre2DenuncianteO').value = '';

    //Se limpian los datos del documento antecedente del registro original.
    document.getElementById('nombreInspector').value = '';
    document.getElementById('cargoInspector').value = '';
    document.getElementById('juzgado').value = '';
    document.getElementById('fechaSentencia').value = '';
    document.getElementById('numCertificadoDefuncion').value = '';
    document.getElementById('nombreFuncionario').value = '';
    document.getElementById('cargoFuncionario').value = '';
}

function tipodeclaranteReRCD(tipoDeclarante) {
    if (!document.getElementById("tipoDeclarante").disabled) {
        if (tipoDeclarante === "J") {
            document.getElementById("tipoDeclaranteJuridico").disabled = false;
            document.getElementById("descDeclarante").disabled = false;
            deshabilitarDiv(document.getElementById("natural"));
            limpiarDiv(document.getElementById("natural"));
            document.getElementById("claseDocIdentidadDenunciante").value = '';
            document.getElementById("claseDocIdentidadDenuncianteO").value = '';
        } else {
            document.getElementById("tipoDeclaranteJuridico").disabled = true;
            document.getElementById("descDeclarante").disabled = true;
            habilitarDiv(document.getElementById("natural"));
            cambiarSelect('tipoDeclaranteJuridico', '');
            document.getElementById("tipoDeclaranteJuridicoO").value = '';
            document.getElementById("descDeclarante").value = '';
        }
    }
}

/**
 * Función encargada de validar los campos obligatorios 
 * del formulario expedirreemplazorcd.jsp.
 * 
 * Modificado: validar que los testigos solo sean incluidos 
 *              cuando el tipo de declarante es natural
 * Autor:       Leonardo Herrera Rojas
 * Fecha        18-03-2015
 */
function validarExpReRCD() {
    if (!document.getElementById('fechaInscripcion').readOnly && document.getElementById('fechaInscripcion').value === '') {
        cambiarTab('tabs-2');
        getMensajeError('def', 'rercd.error.faltafechainscripcion');
        document.getElementById('fechaInscripcion').focus();
        return false;
    }

    if (!document.getElementById('fechaDefuncion').readOnly && document.getElementById('fechaDefuncion').value === '') {
        cambiarTab('tabs-2');
        getMensajeError('def', 'exprcd.error.inscrito.fchdefuncion');
        document.getElementById('fechaDefuncion').focus();
        return false;
    }
    //comentado por Leidy Rico
    /*if (!document.getElementById('horaDefuncion').readOnly && document.getElementById('horaDefuncion').value === '') {
     cambiarTab('tabs-2');
     getMensajeError('def', 'exprcd.error.inscrito.horadefuncion');
     document.getElementById('horaDefuncion').focus();
     return false;
     }*/

    if (!document.getElementById('nombreInspector').readOnly && document.getElementById('nombreInspector').value === '') {
        cambiarTab('tabs-2');
        getMensajeError('def', 'exprcd.val.error.inspector.nombre');
        document.getElementById('nombreInspector').focus();
        return false;
    }

    if (!document.getElementById('cargoInspector').readOnly && document.getElementById('cargoInspector').value === '') {
        cambiarTab('tabs-2');
        getMensajeError('def', 'exprcd.val.error.inspector.cargo');
        document.getElementById('cargoInspector').focus();
        return false;
    }

    if (!document.getElementById('juzgado').readOnly && document.getElementById('juzgado').value === '') {
        cambiarTab('tabs-2');
        getMensajeError('def', 'exprcd.val.error.juzgado.juzgado');
        document.getElementById('juzgado').focus();
        return false;
    }

    if (!document.getElementById('fechaSentencia').readOnly && document.getElementById('fechaSentencia').value === '') {
        cambiarTab('tabs-2');
        getMensajeError('def', 'exprcd.val.error.juzgado.fchsentencia');
        document.getElementById('fechaSentencia').focus();
        return false;
    }

    if (!document.getElementById('numCertificadoDefuncion').readOnly && document.getElementById('numCertificadoDefuncion').value === '') {
        cambiarTab('tabs-2');
        getMensajeError('def', 'rercd.error.faltanumcertificado');
        document.getElementById('numCertificadoDefuncion').focus();
        return false;
    }

    if (!document.getElementById('paisDefuncion').disabled) {
        if (document.getElementById('paisDefuncion').value === '') {
            cambiarTab('tabs-2');
            getMensajeError('def', 'exprcd.val.error.paisdefuncion');
            document.getElementById('paisDefuncion').focus();
            return false;
        }
    }

    if (!document.getElementById('departamentoDefuncion').disabled) {
        if (document.getElementById('departamentoDefuncion').value === '') {
            cambiarTab('tabs-2');
            getMensajeError('def', 'exprcd.val.error.deptodefuncion');
            document.getElementById('departamentoDefuncion').focus();
            return false;
        }
    }

    if (!document.getElementById('municipioDefuncion').disabled) {
        if (document.getElementById('municipioDefuncion').value === '') {
            cambiarTab('tabs-2');
            getMensajeError('def', 'exprcd.val.error.mpiodefuncion');
            document.getElementById('municipioDefuncion').focus();
            return false;
        }
    }

    if (!document.getElementById('nombreFuncionario').readOnly && document.getElementById('nombreFuncionario').value === '') {
        cambiarTab('tabs-2');
        getMensajeError('def', 'exprcd.val.error.funcionario');
        document.getElementById('nombreFuncionario').focus();
        return false;
    }

    if (!document.getElementById('cargoFuncionario').readOnly && document.getElementById('cargoFuncionario').value === '') {
        cambiarTab('tabs-2');
        getMensajeError('def', 'exprcd.val.error.cargo');
        document.getElementById('cargoFuncionario').focus();
        return false;
    }

    if (!document.getElementById('nombresFuncionarioAutoriza').readOnly && document.getElementById('nombresFuncionarioAutoriza').value === '') {
        cambiarTab('tabs-2');
        getMensajeError('def', 'exprcd.val.error.autoriza.funcionario');
        document.getElementById('nombresFuncionarioAutoriza').focus();
        return false;
    }

    if (!document.getElementById('claseDocIdentidadFallecido').disabled) {
        if (document.getElementById('claseDocIdentidadFallecido').value === '') {
            cambiarTab('tabs-3');
            getMensajeError('def', 'exprcd.error.clasedocinscrito');
            document.getElementById('claseDocIdentidadFallecido').focus();
            return false;
        }
    }

    if (!document.getElementById('numDocIdentidadFallecido').readOnly
            && document.getElementById('numDocIdentidadFallecido').value === ''
            && document.getElementById("claseDocIdentidadFallecido").value !== document.getElementById("sinInformacion").value) {
        cambiarTab('tabs-3');
        getMensajeError('def', 'exprcd.error.numdocinscrito');
        document.getElementById('numDocIdentidadFallecido').focus();
        return false;
    }

    if ((!document.getElementById('apellido1Fallecido').readOnly || !document.getElementById('numDocIdentidadFallecido').readOnly) && document.getElementById('apellido1Fallecido').value === '') {
        cambiarTab('tabs-3');
        getMensajeError('def', 'exprcd.error.inscrito.apellido1');
        document.getElementById('apellido1Fallecido').focus();
        return false;
    }

    if ((!document.getElementById('nombre1Fallecido').readOnly || !document.getElementById('numDocIdentidadFallecido').readOnly) && document.getElementById('nombre1Fallecido').value === '') {
        cambiarTab('tabs-3');
        getMensajeError('def', 'exprcd.error.inscrito.nombre1');
        document.getElementById('nombre1Fallecido').focus();
        return false;
    }

    if (!document.getElementById('sexo').disabled || !document.getElementById('numDocIdentidadFallecido').readOnly) {
        if (document.getElementById('sexo').value === '') {
            cambiarTab('tabs-3');
            getMensajeError('def', 'exprcd.error.inscrito.sexo');
            document.getElementById('sexo').focus();
            return false;
        }
    }

    if (!document.getElementById('claseDocIdentidadDenunciante').disabled) {
        if (document.getElementById('claseDocIdentidadDenunciante').value === '') {
            cambiarTab('tabs-4');
            getMensajeError('def', 'exprcd.error.denunciante.clasedoc');
            document.getElementById('claseDocIdentidadDenunciante').focus();
            return false;
        }
    }

    if (!document.getElementById('tipoDeclarante').disabled) {
        if (document.getElementById('tipoDeclarante').value === '') {
            cambiarTab('tabs-4');
            getMensajeError('def', 'exprcd.error.denunciante.tipo');
            document.getElementById('tipoDeclarante').focus();
            return false;
        }
    }

    if (!document.getElementById('tipoDeclaranteJuridico').disabled) {
        if (document.getElementById('tipoDeclaranteJuridico').value === '') {
            cambiarTab('tabs-4');
            getMensajeError('def', 'exprcd.val.error.denunciante.juridico');
            document.getElementById('tipoDeclaranteJuridico').focus();
            return false;
        }
    }

    if (!document.getElementById('numDocIdentidadDenunciante').readOnly
            && document.getElementById('numDocIdentidadDenunciante').value === ''
            && document.getElementById("claseDocIdentidadDenunciante").value !== document.getElementById("sinInformacion").value) {
        cambiarTab('tabs-4');
        getMensajeError('def', 'exprcd.error.denunciante.numdoc');
        document.getElementById('numDocIdentidadDenunciante').focus();
        return false;
    }

    if (!document.getElementById('apellido1Denunciante').readOnly && document.getElementById('apellido1Denunciante').value === '') {
        cambiarTab('tabs-4');
        getMensajeError('def', 'exprcd.val.error.denunciante.apellido1');
        document.getElementById('apellido1Denunciante').focus();
        return false;
    }

    if (!document.getElementById('nombre1Denunciante').readOnly && document.getElementById('nombre1Denunciante').value === '') {
        cambiarTab('tabs-4');
        getMensajeError('def', 'exprcd.val.error.denunciante.nombre1');
        document.getElementById('nombre1Denunciante').focus();
        return false;
    }

    if (!document.getElementById('claseDocIdentidadT1').disabled) {
        if (document.getElementById('claseDocIdentidadT1').value === ''
                && ((!document.getElementById('tipoDeclarante').disabled && document.getElementById('tipoDeclarante').value === "N")
                        || (document.getElementById('tipoDeclarante').disabled && document.getElementById('tipoDeclaranteO').value === "N"))) {
            getMensajeError('def', 'exprcd.error.testigo1.clasedoc');
            cambiarTab('tabs-5');
            document.getElementById('claseDocIdentidadT1').focus();
            return false;
        }

        if (!(document.getElementById('tipoDeclarante').value === "N"
                || document.getElementById('dat').value === document.getElementById('antecedente').value)) {
            if (document.getElementById('claseDocIdentidadT1').value !== document.getElementById('cst').value
                    && document.getElementById('tipoDeclarante').value === "J") {
                getMensajeError('def', 'exprcd.error.testigo.sininfo');
                cambiarTab('tabs-5');
                document.getElementById('claseDocIdentidadT1').focus();
                return false;
            }
        }

        if (document.getElementById('claseDocIdentidadT1').value === document.getElementById('sinInformacion').value
                && document.getElementById('claseDocIdentidadT2').value !== document.getElementById('sinInformacion').value) {
            getMensajeError('def', 'exprcd.error.testigo2.claseinvalida');
            cambiarTab('tabs-5');
            document.getElementById('claseDocIdentidadT2').focus();
            return false;
        }
    }

    if (!document.getElementById('numDocIdentidadT1').readOnly
            && document.getElementById('numDocIdentidadT1').value === ''
            && document.getElementById("claseDocIdentidadT1").value !== document.getElementById("sinInformacion").value) {
        getMensajeError('def', 'exprcd.error.testigo1.numdoc');
        cambiarTab('tabs-5');
        document.getElementById('numDocIdentidadT1').focus();
        return false;
    }

    if (document.getElementById('claseDocIdentidadT1').value === document.getElementById('claseDocIdentidadFallecido').value
            && document.getElementById('numDocIdentidadT1').value === document.getElementById('numDocIdentidadFallecido').value
            && document.getElementById('claseDocIdentidadT1').value !== document.getElementById('sinInformacion').value
            && document.getElementById('claseDocIdentidadFallecido').value !== '') {
        getMensajeErrorParametro('def', 'exprcd.val.error.insctestigo', 1);
        cambiarTab('tabs-5');
        document.getElementById('numDocIdentidadT1').focus();
        return false;
    }

    if (!document.getElementById('apellido1T1').readOnly && document.getElementById('apellido1T1').value === '') {
        getMensajeError('def', 'exprcd.val.error.testigo1.apellido1');
        cambiarTab('tabs-5');
        document.getElementById('apellido1T1').focus();
        return false;
    }

    if (!document.getElementById('nombre1T1').readOnly && document.getElementById('nombre1T1').value === '') {
        getMensajeError('def', 'exprcd.val.error.testigo1.nombre1');
        cambiarTab('tabs-5');
        document.getElementById('nombre1T1').focus();
        return false;
    }

    if (!document.getElementById('claseDocIdentidadT2').disabled) {
        if (document.getElementById('claseDocIdentidadT2').value === ''
                && ((!document.getElementById('tipoDeclarante').disabled && document.getElementById('tipoDeclarante').value === "N")
                        || (document.getElementById('tipoDeclarante').disabled && document.getElementById('tipoDeclaranteO').value === "N"))) {
            cambiarTab('tabs-5');
            getMensajeError('def', 'exprcd.error.testigo2.clasedoc');
            document.getElementById('claseDocIdentidadT2').focus();
            return false;
        }

        if (!(document.getElementById('tipoDeclarante').value === "N"
                || document.getElementById('dat').value === document.getElementById('antecedente').value)) {
            if (document.getElementById('claseDocIdentidadT2').value !== document.getElementById('cst').value
                    && document.getElementById('tipoDeclarante').value === "J") {
                getMensajeError('def', 'exprcd.error.testigo.sininfo');
                cambiarTab('tabs-5');
                document.getElementById('claseDocIdentidadT2').focus();
                return false;
            }
        }

        if (document.getElementById('claseDocIdentidadT1').value !== document.getElementById('sinInformacion').value
                && document.getElementById('claseDocIdentidadT2').value === document.getElementById('sinInformacion').value) {
            getMensajeError('def', 'exprcd.error.testigo1.claseinvalida');
            cambiarTab('tabs-5');
            document.getElementById('claseDocIdentidadT1').focus();
            return false;
        }
    }

    if (!document.getElementById('numDocIdentidadT2').readOnly
            && document.getElementById('numDocIdentidadT2').value === ''
            && document.getElementById("claseDocIdentidadT2").value !== document.getElementById("sinInformacion").value) {
        cambiarTab('tabs-5');
        getMensajeError('def', 'exprcd.error.testigo2.numdoc');
        document.getElementById('numDocIdentidadT2').focus();
        return false;
    }

    if (document.getElementById('claseDocIdentidadT2').value === document.getElementById('claseDocIdentidadFallecido').value
            && document.getElementById('numDocIdentidadT2').value === document.getElementById('numDocIdentidadFallecido').value
            && document.getElementById('claseDocIdentidadT2').value !== document.getElementById('sinInformacion').value
            && document.getElementById('claseDocIdentidadFallecido').value !== '') {
        getMensajeErrorParametro('def', 'exprcd.val.error.insctestigo', 2);
        cambiarTab('tabs-5');
        document.getElementById('numDocIdentidadT2').focus();
        return false;
    }

    if (!document.getElementById('claseDocIdentidadT1').disabled && !document.getElementById('claseDocIdentidadT2').disabled
            && document.getElementById('claseDocIdentidadT1').value !== ''
            && document.getElementById('claseDocIdentidadT1').value !== document.getElementById('cst').value
            && document.getElementById('claseDocIdentidadT1').value === document.getElementById('claseDocIdentidadT2').value
            && document.getElementById('numDocIdentidadT1').value === document.getElementById('numDocIdentidadT2').value) {
        getMensajeError('def', 'exprcd.val.error.mismostestigos');
        cambiarTab('tabs-5');
        document.getElementById('numDocIdentidadT2').focus();
        return false;
    }

    if (!document.getElementById('apellido1T2').readOnly && document.getElementById('apellido1T2').value === '') {
        cambiarTab('tabs-5');
        getMensajeError('def', 'exprcd.val.error.testigo2.apellido1');
        document.getElementById('apellido1T2').focus();
        return false;
    }

    if (!document.getElementById('nombre1T2').readOnly && document.getElementById('nombre1T2').value === '') {
        cambiarTab('tabs-5');
        getMensajeError('def', 'exprcd.val.error.testigo2.nombre1');
        document.getElementById('nombre1T2').focus();
        return false;
    }

    /*if (document.getElementById('txtnota29').readOnly == false && document.getElementById('txtnota29').value == '') {
     cambiarTab('tabs-6');
     getMensajeError('def', 'rercd.error.faltaotrasnotas');
     document.getElementById('txtnota29').focus();
     return false;
     }*/


    if (!document.getElementById('txtnota34').readOnly && document.getElementById('txtnota34').value === '') {
        cambiarTab('tabs-6');
        getMensajeError('def', 'rercd.error.faltaotrasnotas');
        document.getElementById('txtnota34').focus();
        return false;
    }

    if (!document.getElementById('txtnota210').readOnly && document.getElementById('txtnota210').value === '') {
        cambiarTab('tabs-6');
        getMensajeError('def', 'rercd.error.faltaotrasnotas');
        document.getElementById('txtnota210').focus();
        return false;
    }

    if (!document.getElementById('txtnota198').readOnly && document.getElementById('txtnota198').value === '') {
        cambiarTab('tabs-6');
        getMensajeError('def', 'rercd.error.faltaotrasnotas');
        document.getElementById('txtnota198').focus();
        return false;
    }

    if (!document.getElementById('txtnota199').readOnly && document.getElementById('txtnota199').value === '') {
        cambiarTab('tabs-6');
        getMensajeError('def', 'rercd.error.faltaotrasnotas');
        document.getElementById('txtnota199').focus();
        return false;
    }

    var cadenaNotas = "";
    //Se corrige error tipográfico HU-85.
    cadenaNotas +="SERIAL REEMPLAZA A:SERIAL;xxxxxxxxxx;FECHA DE INSCRIPCION;xx/yy/zzzz";
    if (document.getElementById('div-corNotas').style.display !== 'none') {
        var notasSel = 0;
        for (i = 0; i < document.getElementById('numNotas').value; i++) {
            if (document.getElementById('nota' + i).checked) {
                notasSel++;
                if (document.getElementById('notaDescripcion' + i).value === '') {
                    cambiarTab('tabs-6');
                    getMensajeError('def', 'rercd.error.faltadescnota');
                    document.getElementById('notaDescripcion' + i).focus();
                    return false;
                }
                //Control de calculo de caracteres para espacio de notas
                cadenaNotas += document.getElementById('notaNombre'.concat(i)).value +
                        ":" + document.getElementById('notaDescripcion'.concat(i)).value+"; ";
            }
        }
        if (notasSel == 0) {
            cambiarTab('tabs-6');
            getMensajeError('def', 'rercd.error.taltanotas');
            return false;
        }
    }

    var cadMotivos = document.getElementById('strMotivosRRCD').value;

    //Condicion para hacer el calculo de caracteres permitidos en reemplazo RCD
    if (document.getElementById('div-notasAdi').style.display !== 'none') {

        $('#tabNotasAdic tr').each(function () {
            $(this).find('td').each(function () {

                var sId = $(this).find('input').attr('id');
                if (sId !== null && sId !== '' && typeof sId !== "undefined") {

                    if (!$('#' + sId).is('[readonly]')) {
                        //alert('sId = ' + sId);
                        var idLabel = sId.replace("txtnota", "labelNota");
                        var sLabel = $('#' + idLabel).text();
                        if (cadMotivos !== null && cadMotivos !== '' && typeof cadMotivos !== "undefined") {
                            cadMotivos = cadMotivos.replace(sLabel.concat(":;"),"");
                        }
                        cadenaNotas += sLabel.concat(":").concat($('#' + sId).val()).concat("; ");
                    }

                }

            });
        });


        //cadenaNotas = cadMotivos.concat(cadenaNotas);
        var antecedentNota = document.getElementById('formatAntecNotas').value;
        if (antecedentNota !== null && antecedentNota !== '' && typeof antecedentNota !== "undefined") {
            var antecedentNotaCant = document.getElementById('formatAntecNotas').value.length;
            if (antecedentNotaCant > 7){
                cadenaNotas = cadenaNotas.concat("OTRO:".concat(antecedentNota)); 
            }
        }
        var tipoJuridico = document.getElementById("tipoDeclaranteJuridico").value;

        if (tipoJuridico !== null && tipoJuridico !== '' && typeof tipoJuridico !== "undefined") {
            var descJuridico = document.getElementById("descDeclarante").value;
            
            if (descJuridico !== null && descJuridico !== '' && typeof descJuridico !== "undefined") {
                cadenaNotas = cadenaNotas.concat("OTRO:").concat(tipoJuridico);
                cadenaNotas = cadenaNotas.concat(" - ").concat(descJuridico).concat("; ");
            }

        }

        cadenaNotas = cadenaNotas.replace(/OTRO\s\(COMENTARIO\)/g,"OTRO");
        cadenaNotas = cadenaNotas.replace(/OTRO\s\(MOTIVO DE REEMPLAZO\)/g,"OTRO MR");

        var sizeNota = cadenaNotas.length;

        console.log("cadenaNotas = " + cadenaNotas);
        console.log("Long cadenaNotas = " + sizeNota);

        if (!isLogitudPermitidaNota('rcd', sizeNota)) {
            var num = numCaracteresExcedente('rcd', sizeNota);
            getMensajeErrorParametro('', 'comunes.exceso.notas', num);
            return false;
        }

    }


    if (document.getElementById('reconfirmar').value !== '') {
        var nombre = document.getElementById('apellido1Fallecido').value.replace("'", "\'") + ' '
                + document.getElementById('apellido2Fallecido').value.replace("'", "\'") + ' '
                + document.getElementById('nombre1Fallecido').value.replace("'", "\'") + ' '
                + document.getElementById('nombre2Fallecido').value.replace("'", "\'");
        var reconfirmar = document.getElementById('msgReconfirmar').value;
        reconfirmar = reconfirmar.replace('{0}', nombre);
        reconfirmar = reconfirmar.replace('{1}', document.getElementById('claseDocIdentidadFallecido').value);
        reconfirmar = reconfirmar.replace('{2}', document.getElementById('numDocIdentidadFallecido').value);
        c = confirm(reconfirmar);
        if (!c) {
            return false;
        }
    }

    document.getElementById('inconsistenciaNombresInscrito').value = false;
    document.getElementById('inconsistenciaNombresDenunciante').value = false;
    document.getElementById('inconsistenciaNombresTestigo1').value = false;
    document.getElementById('inconsistenciaNombresTestigo2').value = false;
    document.getElementById('inconsistenciaSexo').value = false;

    if ((document.getElementById('apellido1Fallecido').value !== document.getElementById('apellido1FallecidoO').value) ||
            (document.getElementById('particulaFallecido').value !== document.getElementById('particulaFallecidoO').value) ||
            (document.getElementById('apellido2Fallecido').value !== document.getElementById('apellido2FallecidoO').value) ||
            (document.getElementById('nombre1Fallecido').value !== document.getElementById('nombre1FallecidoO').value) ||
            (document.getElementById('nombre2Fallecido').value !== document.getElementById('nombre2FallecidoO').value)) {
        document.getElementById('inconsistenciaNombresInscrito').value = true;
    }

    if ((document.getElementById('apellido1Denunciante').value !== document.getElementById('apellido1DenuncianteO').value) ||
            (document.getElementById('particulaDenunciante').value !== document.getElementById('particulaDenuncianteO').value) ||
            (document.getElementById('apellido2Denunciante').value !== document.getElementById('apellido2DenuncianteO').value) ||
            (document.getElementById('nombre1Denunciante').value !== document.getElementById('nombre1DenuncianteO').value) ||
            (document.getElementById('nombre2Denunciante').value !== document.getElementById('nombre2DenuncianteO').value)) {
        document.getElementById('inconsistenciaNombresDenunciante').value = true;
    }

    if ((document.getElementById('apellido1T1').value !== document.getElementById('apellido1Testigo1O').value) ||
            (document.getElementById('particulaTestigo1').value !== document.getElementById('particulaTestigo1O').value) ||
            (document.getElementById('apellido2T1').value !== document.getElementById('apellido2Testigo1O').value) ||
            (document.getElementById('nombre1T1').value !== document.getElementById('nombre1Testigo1O').value) ||
            (document.getElementById('nombre2T1').value !== document.getElementById('nombre2Testigo1O').value)) {
        document.getElementById('inconsistenciaNombresTestigo1').value = true;
    }

    if ((document.getElementById('apellido1T2').value !== document.getElementById('apellido1Testigo2O').value) ||
            (document.getElementById('particulaTestigo2').value !== document.getElementById('particulaTestigo2O').value) ||
            (document.getElementById('apellido2T2').value !== document.getElementById('apellido2Testigo2O').value) ||
            (document.getElementById('nombre1T2').value !== document.getElementById('nombre1Testigo2O').value) ||
            (document.getElementById('nombre2T2').value !== document.getElementById('nombre2Testigo2O').value)) {
        document.getElementById('inconsistenciaNombresTestigo2').value = true;
    }

    if (document.getElementById('sexo').value !== document.getElementById('sexoO').value) {
        document.getElementById('inconsistenciaSexo').value = true;
    }

    document.getElementById('apellido1Fallecido').value = document.getElementById('apellido1Fallecido').value.toUpperCase();
    document.getElementById('apellido2Fallecido').value = document.getElementById('apellido2Fallecido').value.toUpperCase();
    document.getElementById('nombre1Fallecido').value = document.getElementById('nombre1Fallecido').value.toUpperCase();
    document.getElementById('nombre2Fallecido').value = document.getElementById('nombre2Fallecido').value.toUpperCase();

    document.getElementById('apellido1Denunciante').value = document.getElementById('apellido1Denunciante').value.toUpperCase();
    document.getElementById('apellido2Denunciante').value = document.getElementById('apellido2Denunciante').value.toUpperCase();
    document.getElementById('nombre1Denunciante').value = document.getElementById('nombre1Denunciante').value.toUpperCase();
    document.getElementById('nombre2Denunciante').value = document.getElementById('nombre2Denunciante').value.toUpperCase();

    document.getElementById('apellido1T1').value = document.getElementById('apellido1T1').value.toUpperCase();
    document.getElementById('apellido2T1').value = document.getElementById('apellido2T1').value.toUpperCase();
    document.getElementById('nombre1T1').value = document.getElementById('nombre1T1').value.toUpperCase();
    document.getElementById('nombre2T1').value = document.getElementById('nombre2T1').value.toUpperCase();

    document.getElementById('apellido1T2').value = document.getElementById('apellido1T2').value.toUpperCase();
    document.getElementById('apellido2T2').value = document.getElementById('apellido2T2').value.toUpperCase();
    document.getElementById('nombre1T2').value = document.getElementById('nombre1T2').value.toUpperCase();
    document.getElementById('nombre2T2').value = document.getElementById('nombre2T2').value.toUpperCase();

    return true;
}

/**
 * validar la fecha de defunción frente a la fecha de sentencia
 * @param origen origen de la validacion
 */
function validarFechaSentencia(origen) {
    var sFecha = document.getElementById("fechaDefuncion").value;
    var sFechaBase = document.getElementById("fechaSentencia").value;

    if (sFecha.toString().length === 10 && sFechaBase.toString().length === 10) {
        if (valFechaMayorA(sFecha, sFechaBase)) {
            getMensajeError('', 'error.fecha.defuncion.documento');
            if (origen === "fechaSentencia") {
                document.getElementById("fechaSentencia").value = "";
            } else {
                document.getElementById("fechaDefuncion").value = "";
            }
        }
    }
}

/**
 * limpiar campos de doucmento anterior presentado
 * @param antecedente
 */
function cambioAntecendete(antecedente) {
    limpiarBloque('camposMostrar', antecedente)
}

/**
 * validar la fecha de defunción frente a la fecha de inscripcion
 * @param origen origen de la validacion
 */
function validarFechaInscripcion(origen) {
    var sFecha = document.getElementById("fechaDefuncion").value;
    var sFechaBase = document.getElementById("fechaInscripcion").value;

    if (sFecha.toString().length == 10 && sFechaBase.toString().length == 10) {
        if (valFechaMayorA(sFecha, sFechaBase)) {
            getMensajeError('def', 'rercd.error.inscripciondefuncion');
            if (origen == "fechaInscripcion") {
                document.getElementById("fechaInscripcion").value = "";
            } else {
                document.getElementById("fechaDefuncion").value = "";
            }

        }
    }
}

function validarFechasReRCD(validar) {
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
                getMensajeError('def', 'modrd.error.fecdef');
                document.getElementById('fechaDefuncion').value = '';
                return false;
            }

            if (document.getElementById('fechaDefuncion').value == document.getElementById('fechaReporte').value) {
                if (document.getElementById('fechaDefuncion').value != '') {
                    if (!validarHoraMenorIgualA(document.getElementById('horaDefuncion').value, hora)) {
                        getMensajeError('def', 'modrd.error.fecdef');
                        document.getElementById('horaDefuncion').value = '';
                        return false;
                    }
                }
            }
        }
    }
}

/**
 * Cargar informacion de formulario de reemplazo de registro de defuncion
 * 
 * Modificado:  Se validen los nuevos tipos de vigencia “14”, “21” y “51 
 *              para el inscrito en ani
 * Autor:       Leonardo Herrera Rojas
 * Fecha        20-03-2015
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
 * @param item 
 *        
 * @param operacion
 *        Tipo de operacion que se va a realizar en el servlet
 * @param control
 *        Grupo de controles a los que aplica la validación
 * 
 * @param implicado
 *        indica si es para el inscrito (I), el denunciante (D) o los testigos (T).
 */
function getInformacionCiudadano(item, operacion, control, implicado) {
    if (document.getElementById("claseDocIdentidad" + control).disabled === false) {
        var claseDocIdentidad = document.getElementById("claseDocIdentidad" + control).value;
        var numDocIdentidad = document.getElementById("numDocIdentidad" + control).value;

        if (claseDocIdentidad === "CC") {
            document.getElementById("numDocIdentidad" + control).setAttribute("numberonly", "true");
        } else {
            document.getElementById("numDocIdentidad" + control).setAttribute("numberonly", "false");
        }

        if (document.getElementById("claseDocIdentidad" + control).value === document.getElementById("sinInformacion").value) {
            document.getElementById("numDocIdentidad" + control).value = "";
        }

        if (numDocIdentidad === '') {
            return false;
        }

        var clases = document.getElementById("clases").value;
        var borrarDatos = false;

        if (control === "Fallecido" || control === "Denunciante") {
            if (document.getElementById("numDocIdentidadDenunciante").value === document.getElementById("numDocIdentidadFallecido").value
                    && document.getElementById("claseDocIdentidadDenunciante").value === document.getElementById("claseDocIdentidadFallecido").value
                    && document.getElementById("claseDocIdentidadDenunciante").value != document.getElementById("sinInformacion").value) {
                getMensajeError('def', 'rercd.error.igualinscritodenunciante');
                borrarDatos = true;
            } else if (control === "Fallecido") {
                if (document.getElementById("numDocIdentidadFallecido").value === document.getElementById("numDocIdentidadT1").value
                        && document.getElementById("claseDocIdentidadFallecido").value === document.getElementById("claseDocIdentidadT1").value
                        && document.getElementById("claseDocIdentidadFallecido").value != document.getElementById("sinInformacion").value) {
                    getMensajeErrorParametro('def', 'exprcd.val.error.insctestigo', 1);
                    borrarDatos = true;
                } else if (document.getElementById("numDocIdentidadFallecido").value === document.getElementById("numDocIdentidadT2").value
                        && document.getElementById("claseDocIdentidadFallecido").value === document.getElementById("claseDocIdentidadT2").value
                        && document.getElementById("claseDocIdentidadFallecido").value != document.getElementById("sinInformacion").value) {
                    getMensajeErrorParametro('def', 'exprcd.val.error.insctestigo', 2);
                    borrarDatos = true;
                }
            }
        } else if (control === 'T1') {
            if (document.getElementById("numDocIdentidadFallecido").value === document.getElementById("numDocIdentidadT1").value
                    && document.getElementById("claseDocIdentidadFallecido").value === document.getElementById("claseDocIdentidadT1").value
                    && document.getElementById("claseDocIdentidadFallecido").value != document.getElementById("sinInformacion").value) {
                getMensajeErrorParametro('def', 'exprcd.val.error.insctestigo', 1);
                borrarDatos = true;
            } else if (document.getElementById("numDocIdentidadT1").value === document.getElementById("numDocIdentidadT2").value
                    && document.getElementById("claseDocIdentidadT1").value === document.getElementById("claseDocIdentidadT2").value
                    && document.getElementById("claseDocIdentidadFallecido").value != document.getElementById("sinInformacion").value) {
                getMensajeError('def', 'exprcd.val.error.mismostestigos');
                borrarDatos = true;
            }
        } else if (control === 'T2') {
            if (document.getElementById("numDocIdentidadFallecido").value === document.getElementById("numDocIdentidadT2").value
                    && document.getElementById("claseDocIdentidadFallecido").value === document.getElementById("claseDocIdentidadT2").value
                    && document.getElementById("claseDocIdentidadFallecido").value != document.getElementById("sinInformacion").value) {
                getMensajeErrorParametro('def', 'exprcd.val.error.insctestigo', 2);
                borrarDatos = true;
            } else if (document.getElementById("numDocIdentidadT1").value === document.getElementById("numDocIdentidadT2").value
                    && document.getElementById("claseDocIdentidadT1").value === document.getElementById("claseDocIdentidadT2").value
                    && document.getElementById("claseDocIdentidadFallecido").value != document.getElementById("sinInformacion").value) {
                getMensajeError('def', 'exprcd.val.error.mismostestigos');
                borrarDatos = true;
            }
        }

        if (borrarDatos) {
            document.getElementById("numDocIdentidad" + control).value = "";
            document.getElementById("numDocIdentidad" + control).style.background = '#fff9f3';
            document.getElementById("numDocIdentidad" + control).focus();

            return false;
        }

        if (clases.indexOf(document.getElementById("claseDocIdentidad" + control).value) >= 0) {
            /*document.getElementById("nombre1" + control).value = '';
             document.getElementById("nombre2" + control).value = '';
             document.getElementById("apellido1" + control).value = '';
             document.getElementById("apellido2" + control).value = '';
             cambiarSelect("particula" + control, 0);
             
             if (control == "Fallecido") {
             cambiarSelect("sexo", "N");
             }*/

            $.ajax({
                type: "POST",
                dataType: "html",
                contentType: "application/x-www-form-urlencoded",
                ifModified: true,
                url: "ReemplazoRCD",
                data: "item=" + item + "&operacion=" + operacion + "&claseDocIdentidad=" + claseDocIdentidad + "&numDocIdentidad=" + numDocIdentidad + "&implicado=" + implicado,
                beforeSend: function (xhr) {
                    var csrfToken = $("meta[name='_csrf']").attr("content");
                    var csrfHeader = $("meta[name='_csrf_header']").attr("content");
                    xhr.setRequestHeader(csrfHeader, csrfToken);
                },
                success: function (datos) {
                    datos = datos.replace(/\r?\n|\r/g, "");

                    if (datos === '') {
                        getMensajeErrorParametro('def', 'rercd.error.noexiste' + control.toLowerCase(), claseDocIdentidad + ',' + numDocIdentidad);
                        document.getElementById("numDocIdentidad" + control).value = "";
                        document.getElementById("numDocIdentidad" + control).style.background = '#fff9f3';
                        return false;
                    } else {
                        var res = datos.split('@@@@');

                        if (res[0] === 'error') {
                            var json = JSON.parse(res[1].replace(/\r?\n|\r/g, ""));
                            var mensaje = '';

                            if (control === "Fallecido") {
                                mensaje = json.val[0].ins;
                            } else if (control === "Denunciante") {
                                mensaje = json.val[0].dec;
                            } else if (control === 'T1') {
                                mensaje = json.val[0].ts1;
                            } else if (control === 'T2') {
                                mensaje = json.val[0].ts2;
                            }

                            alert(mensaje);
                            document.getElementById("numDocIdentidad" + control).value = "";
                            document.getElementById("numDocIdentidad" + control).style.background = '#fff9f3';

                            return false;
                        }
                    }


                    var json = JSON.parse(datos.replace(/\r?\n|\r/g, ""));

                    if (claseDocIdentidad == "CC" && json.val[0].e != 12 && json.val[0].e != 0 && json.val[0].e != 14 && json.val[0].e != 21 && json.val[0].e != 51) {
                        getMensajeErrorParametro('def', 'rercd.error.noexisteestado', claseDocIdentidad + ',' + numDocIdentidad + ', no valido');
                        document.getElementById("numDocIdentidad" + control).value = "";
                        document.getElementById("numDocIdentidad" + control).style.background = '#fff9f3';
                        return false;
                    }

                    document.getElementById("nombre1" + control).value = json.val[0].n1;
                    document.getElementById("nombre2" + control).value = json.val[0].n2;
                    document.getElementById("apellido1" + control).value = json.val[0].a1;
                    document.getElementById("apellido2" + control).value = json.val[0].a2;

                    if (control == 'T1') {
                        document.getElementById("nombre1Testigo1O").value = json.val[0].n1;
                        document.getElementById("nombre2Testigo1O").value = json.val[0].n2;
                        document.getElementById("apellido1Testigo1O").value = json.val[0].a1;
                        document.getElementById("apellido2Testigo1O").value = json.val[0].a2;
                    } else if (control == 'T2') {
                        document.getElementById("nombre1Testigo2O").value = json.val[0].n1;
                        document.getElementById("nombre2Testigo2O").value = json.val[0].n2;
                        document.getElementById("apellido1Testigo2O").value = json.val[0].a1;
                        document.getElementById("apellido2Testigo2O").value = json.val[0].a2;
                    } else {
                        document.getElementById("nombre1" + control + "O").value = json.val[0].n1;
                        document.getElementById("nombre2" + control + "O").value = json.val[0].n2;
                        document.getElementById("apellido1" + control + "O").value = json.val[0].a1;
                        document.getElementById("apellido2" + control + "O").value = json.val[0].a2;
                    }

                    if (control == 'T1') {
                        cambiarSelect("particulaTestigo1", json.val[0].p);
                        document.getElementById("particulaTestigo1O").value = json.val[0].p;
                    } else if (control == 'T2') {
                        cambiarSelect("particulaTestigo2", json.val[0].p);
                        document.getElementById("particulaTestigo2O").value = json.val[0].p;
                    } else {
                        cambiarSelect("particula" + control, json.val[0].p);
                        document.getElementById("particula" + control + "O").value = json.val[0].p;
                    }


                    if (control === "Fallecido") {
                        cambiarSelect("sexo", json.val[0].s);
                        document.getElementById("sexoO").value = json.val[0].s;
                    }
                },
                error: function(xhr){
                    redirigirLogin(xhr);
                }
            });
        }
        return true;
    } else {
        return false;
    }
}

/**
 * Usado para mostrar las notas actuales del registro.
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
 * @param item
 * @param notasRcd Notas de la tabla rcd
 * @param tabla
 */
function cargarNotasRCD(item, notasRcd, tabla) {
    $.ajax({
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded;charset=UTF-8",
        ifModified: true,
        url: "ReemplazoRCD",
        data: "item=" + item + "&notas=" + notasRcd + "&operacion=listarNotas",
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content");
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function(datos) {
            //datos = datos.replace(/\r?\n|\r/g, "");
            var json = JSON.parse(datos.replace(/\r?\n|\r/g, ""));
            var indexNotas;

            var table = document.getElementById(tabla);
            var olTBody = table.tBodies[0];
            var newTBody = document.createElement('tbody');

            var columna1;
            var columna2;
            var columna3;

            var fila;

            for (indexNotas in json.lisnot) {
                fila = newTBody.insertRow(indexNotas);
                fila.className = "trData";

                columna1 = fila.insertCell(0);
                columna1.innerHTML = json.lisnot[indexNotas].c;

                columna2 = fila.insertCell(1);
                columna2.innerHTML = json.lisnot[indexNotas].n;

                columna3 = fila.insertCell(2);
                columna3.innerHTML = json.lisnot[indexNotas].d;
            }

            olTBody.parentNode.replaceChild(newTBody, olTBody);

        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

/**
 * Valida el cambio de clase de un testigo.
 * 
 * @param claseDoc
 *        Clase del documento de identidad del del testigo.
 * 
 * @param testigo
 *        Indica a que testigo se esta validado..
 */
function claseDocTestigoOnChange(claseDoc, testigo) {
    if (claseDoc === document.getElementById('cst').value) {
        var x = confirm(document.getElementById('msgClsSI').value);

        if (x) {
            document.getElementById('numDocIdentidadT' + testigo).value = '';
            document.getElementById('apellido1T' + testigo).value = '';
            document.getElementById('apellido1Testigo' + testigo + 'O').value = '';
            document.getElementById('apellido2T' + testigo).value = '';
            document.getElementById('apellido2Testigo' + testigo + 'O').value = '';
            document.getElementById('particulaTestigo' + testigo).value = '';
            document.getElementById('particulaTestigo' + testigo + 'O').value = '';
            document.getElementById('nombre1T' + testigo).value = '';
            document.getElementById('nombre1Testigo' + testigo + 'O').value = '';
            document.getElementById('nombre2T' + testigo).value = '';
            document.getElementById('nombre2Testigo' + testigo + 'O').value = '';

            document.getElementById('numDocIdentidadT' + testigo).readOnly = true;
            document.getElementById('apellido1T' + testigo).readOnly = true;
            document.getElementById('apellido2T' + testigo).readOnly = true;
            document.getElementById('particulaTestigo' + testigo).disabled = true;
            document.getElementById('nombre1T' + testigo).readOnly = true;
            document.getElementById('nombre2T' + testigo).readOnly = true;

            document.getElementById('numDocIdentidadT' + testigo).style.backgroundColor = "#9FF";
            document.getElementById('apellido1T' + testigo).style.backgroundColor = "#9FF";
            document.getElementById('apellido2T' + testigo).style.backgroundColor = "#9FF";
            document.getElementById('particulaTestigo' + testigo).style.backgroundColor = "#9FF";
            document.getElementById('nombre1T' + testigo).style.backgroundColor = "#9FF";
            document.getElementById('nombre2T' + testigo).style.backgroundColor = "#9FF";
        } else {
            document.getElementById('claseDocIdentidadT' + testigo).value = document.getElementById('claseDocIdentidadT' + testigo + 'O').value;
            return false;
        }
    } else {
        document.getElementById('numDocIdentidadT' + testigo).value = '';
        document.getElementById('numDocIdentidadT' + testigo).readOnly = false;
        document.getElementById('apellido1T' + testigo).readOnly = false;
        document.getElementById('apellido2T' + testigo).readOnly = false;
        document.getElementById('particulaTestigo' + testigo).disabled = false;
        document.getElementById('nombre1T' + testigo).readOnly = false;
        document.getElementById('nombre2T' + testigo).readOnly = false;

        document.getElementById('numDocIdentidadT' + testigo).style.backgroundColor = "#FFF";
        document.getElementById('apellido1T' + testigo).style.backgroundColor = "#FFF";
        document.getElementById('apellido2T' + testigo).style.backgroundColor = "#FFF";
        document.getElementById('particulaTestigo' + testigo).style.backgroundColor = "#FFF";
        document.getElementById('nombre1T' + testigo).style.backgroundColor = "#FFF";
        document.getElementById('nombre2T' + testigo).style.backgroundColor = "#FFF";
    }

    document.getElementById('claseDocIdentidadT' + testigo + 'O').value = claseDoc;
}

function validarContinuarGrabacionRcd(sizeNota) {

    var reconfirmar = document.getElementById('msgReconfirmarBorrador').value;

    if (isLogitudPermitidaNota('rcd', sizeNota)) {
        var c = confirm(reconfirmar);
        if (c) {
            $('#reconfirmar').attr('value', "S");
            var vg = validarGrabarRCD();
            if (vg) {
                $('#continuarGrabar').attr('disabled', true);
                $('#continuar').attr('disabled', true);
                $('#guardar').attr('disabled', false);
                $('#operacion').attr('value', "G");
                $('input[type=text]').attr('disabled', true);
                $("input[type=checkbox]").attr("disabled", true);
                $('select').attr('disabled', true);

            }
        }
    }else{
        var num = numCaracteresExcedente('rcd', sizeNota);
        getMensajeErrorParametro('', 'comunes.exceso.notas', num);
    }
}

/**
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
 * @param {type} item
 * @param {type} campoGuardar
 * @param {type} docAntecedente
 * @param {type} tabla
 * @returns {undefined}
 */

function cargarNotasFormularioExp(item, campoGuardar, docAntecedente, tabla) {
    $.ajax({
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "getnotas",
        data: "item=" + item,
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content");
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (datos) {
            document.getElementById(campoGuardar).value = datos.replace(/\r?\n|\r/g, "");

            cargarNotas(docAntecedente, tabla);
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

/**
 * HU-71
 * 
 * Se hicieron cambios en el campo de ingreso de número de documento para que llame la función de validación de texto alfanumerico en el archivo JavaScript.
 * 
 * Daniel Salguero - Nitolo - 2023-01-10
 * 
 */
function validacionNumeroDoc() {

    if (document.getElementById("claseDocIFallecido").value == "CC" || document.getElementById("claseDocIFallecido").value == "TI") {
        var dato = event.key;
        var valoresAceptados = /^[0-9]+$/;
        if (dato.match(valoresAceptados)) {

        } else {
            event.preventDefault();
        }
    }
}
