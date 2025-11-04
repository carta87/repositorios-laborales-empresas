/* 
 * Modificado:  Se hacen correciones varias en el código.
 * Autor:       Jose Polo
 * Fecha:       27/02/2018
 */

/**
 * Usado para cargar la tabla de selección de motivos de reemplazo de un RCN.
 * @param campoNotas      campo oculto donde estan las notas.
 * @param campoNumNotas   campo oculto donde se almacena la cantidad de notas mostradas al usuario.
 * @param docAntecendente valor del documento antecedente a usar para como filtro en las notas.
 * @param tabla           nombre de la tabla donde se cargan las notas.
 */
function cargarMotivos(campoNotas, campoNumNotas, docAntecendente, tabla) {
    if (document.getElementById(campoNotas).value !== '' && docAntecendente !== '') {
        try {
            var json = JSON.parse((document.getElementById(campoNotas).value.replace(/\r?\n|\r/g, "")));
            var index;

            for (index in json.notas) {
                if (docAntecendente === json.notas[index].da) {
                    var indexNotas;

                    var table = document.getElementById(tabla);
                    var olTBody = table.tBodies[0];
                    var newTBody = document.createElement('tbody');

                    var columna;
                    var columna1;
                    var columna2;

                    var fila;

                    for (indexNotas in json.notas[index].n) {
                        fila = newTBody.insertRow(indexNotas);
                        fila.className = "trData ani-normalgrisdiez";

                        columna1 = fila.insertCell(0);

                        columna = document.createElement("input");
                        columna.type = "checkbox";
                        columna.name = "motivo" + indexNotas;
                        columna.id = "motivo" + indexNotas;
                        columna.value = json.notas[index].n[indexNotas].c;
                        var capturacheck = json.notas[index].n[indexNotas].c;
                        columna.setAttribute("onclick", "popUp(" + capturacheck + ")");
                        columna1.appendChild(columna);

                        columna2 = fila.insertCell(1);
                        columna2.innerHTML = '<label class="ani-normalgrisdiez" for="motivo' + indexNotas + '">' + json.notas[index].n[indexNotas].d + '</label>';
                    }

                    olTBody.parentNode.replaceChild(newTBody, olTBody);

                    if (campoNumNotas !== '') {
                        document.getElementById(campoNumNotas).value = ++indexNotas;
                    }
                }
            }
        } catch (err) {
        }
    } else {
        var cuerpoTabla = document.getElementById(tabla).tBodies[0];
        cuerpoTabla.parentNode.replaceChild(document.createElement('tbody'), cuerpoTabla);

        document.getElementById(campoNumNotas).value = 0;
    }
}

/**
 * Reconstruye la tabla de motivos de reemplazo al cambiar de documento antecedente.
 * @param docAntecedente código del documento antecedente seleccionado.
 */
function cargarReemRCN(docAntecedente) {
    if (docAntecedente !== '') {
        cargarMotivos('listaNotas', 'numNotas', docAntecedente, 'table-motivos');
    }
}

/**
 * Realiza la validación de campos obligatorios en el formulario inicial del reemplazo de serial.
 * @param validarDocAnt indica si se valida o no la selección del documento antecedente 
 *                      y los motivos de reemplazo de serial
 */
function validarReemplazoRCN(validarDocAnt) {
    if (document.getElementById('serial').value === '') {
        getMensajeError('nac', 'rrcn.alert.serial');
        document.getElementById('serial').focus();
        return false;
    } else if (document.getElementById('fechaInscripcion').value === '') {
        getMensajeError('nac', 'rrcn.alert.fchinscripcion');
        document.getElementById('fechaInscripcion').focus();
        return false;
    } else if (validarDocAnt) {
        if (document.getElementById('docAntecedente').value === '') {
            getMensajeError('nac', 'rrcn.alert.docAntecedente');
            document.getElementById('docAntecedente').focus();
            return false;
        } else {
            var i = 0;
            var selected = 0;

            while (document.getElementById('motivo'.concat(i)) !== null) {
                if (document.getElementById('motivo'.concat(i)).checked) {
                    selected = selected + 1;
                }

                i = i + 1;
            }

            if (selected <= 0) {
                getMensajeError('nac', 'rrcn.alert.motivos');
                return false;
            }
        }
    }

    return true;
}

/**
 * Carga la información necesaria a usar en el formulario de validación de 
 * expedición de un registro civil de nacimiento.
 * 
 * @param item
 *        número de identificación del formulario.
 * 
 * @param partI
 *        partícula a usar por defecto en el inscrito.
 * 
 * @param partM
 *        partícula a usar por defecto en la madre.
 * 
 * @param partD
 *        partícula a usar por defecto en el declarante.
 * 
 * @param partT1
 *        partícula a usar por defecto en el testigo 1.
 * 
 * @param partT2
 *        partícula a usar por defecto en el testigo 2.
 * 
 * @param claseDocP
 *        clase de documento de identidad del padre a usar por defecto.
 * 
 * @param claseDocM
 *        clase de documento de identidad de la madre a usar por defecto.
 * 
 * @param claseDocD
 *        clase de documento de identidad del denunciante a usar por defecto.
 * 
 * @param claseDocT1
 *        clase de documento de identidad del testigo 1 a usar por defecto.
 * 
 * @param claseDocT2
 *        clase de documento de identidad del testigo 2 a usar por defecto.
 * 
 * @param pNacionalidad
 *        valor por defecto de la primera nacionalidad.
 * 
 * @param sNacionalidad
 *        valor por defecto de la segunda nacionalidad.
 * 
 * @param pNacionalidadM
 *        valor por defecto de la primera nacionalidad de la madre.
 * 
 * @param sNacionalidadM
 *        valor por defecto de la segunda nacionalidad de la madre.
 * 
 * @param pNacionalidadP
 *        valor por defecto de la primera nacionalidad del padre.
 * 
 * @param sNacionalidadP
 *        valor por defecto de la segunda nacionalidad del padre.
 * 
 * @param pais
 *        valor por defecto del pais de nacimiento.
 * 
 * @param depto
 *        valor por defecto del departamento de nacimiento.
 * 
 * @param mpio
 *        valor por defecto del municipio de nacimiento.
 * 
 * @param correg
 *        valor por defecto del corregimiento de nacimiento.
 * 
 * @param filiacion
 *        código de la filiación seleccionada por defecto.
 * 
 * @param grupoSanguineo
 *        grupo sanguineo del inscrito.
 * 
 * @param factorRh
 *        factor rh del inscrito.
 * 
 * @param habilitarLugarNacimiento
 *        indica si se habilita el lugar de nacimiento para edición o no.
 * 
 * @param habilitarNacionalidadInscrito
 *        indica si se habilita las nacionalidades del inscrito para edición o no.
 * 
 * @param habilitarNacionalidadMadre
 *        indica si se habilita las nacionalidades de la madre.
 * 
 * @param habilitarNacionalidadPadre
 *        indica si se habilita las nacionalidades del padre.
 * 
 * @param claseTestigos
 *        indica la clase a asignar a los testigos.
 * 
 * @param tipoDeclarante
 *        indica el tipo de declarante
 * 
 * @param imprimirBorrador indica si la carga del formulario es de impresión de borrador o no.
 * 
 * Modificado:  Si el tipo de filiacion es extramatrimonial reconocido se añade
 *              la nota Libro de Varios, se marca su checkbox, se deshabilita la
 *              edicion del campo descripcion y se pone la palabra FOLIO en dicho
 *              campo.
 * Autor:       José Polo
 * Fecha:       23-02-2018  
 * 
 * Modificado:  inicializar los botones de guardar y vista previa de acuerdo a la etapa 
 *              en la que se encuentre la grabación del registro 
 * Autor:       Leonardo Herrera Rojas
 * Fecha:       22-10-2019               
 */
function cargarReemplazoRCN(item, partI, partM, partD, partT1, partT2,
        claseDocP, claseDocM, claseDocD, claseDocT1, claseDocT2,
        pNacionalidad, sNacionalidad,
        pNacionalidadM, sNacionalidadM, pNacionalidadP, sNacionalidadP,
        pais, depto, mpio, correg, filiacion,
        grupoSanguineo, factorRh,
        habilitarLugarNacimiento, habilitarNacionalidadInscrito,
        habilitarNacionalidadMadre, habilitarNacionalidadPadre,
        claseTestigos, imprimirBorrador, tipoDeclarante, generatedReport) {

    if (!generatedReport) {
//        $("#tabTitleSix").addClass('disabled_ani');
        document.getElementById("tabTitleSix").className += " disabled_ani";
    } else {
        if (!imprimirBorrador) {
            $('#continue').attr('disabled', false);
            $('#cont_grab').attr('disabled', false);
        }
        document.getElementById("tabTitleSix").className =
                document.getElementById("tabTitleSix").className.replace
                (/(?:^|\s)disabled_ani(?!\S)/g, '');

    }

    if (!imprimirBorrador) {
        //nacionalidad
        getListadoPaises('PrimeraNacionalidad', 21, pNacionalidad, habilitarNacionalidadInscrito);
        getListadoPaises('SegundaNacionalidad', 22, sNacionalidad, habilitarNacionalidadInscrito);

        getListadoPaises('PrimeraNacionalidadMadre', 37, pNacionalidadM, habilitarNacionalidadMadre);
        getListadoPaises('SegundaNacionalidadMadre', 38, sNacionalidadM, habilitarNacionalidadMadre);
        getListadoPaises('PrimeraNacionalidadPadre', 45, pNacionalidadP, habilitarNacionalidadPadre);
        getListadoPaises('SegundaNacionalidadPadre', 46, sNacionalidadP, habilitarNacionalidadPadre);

        //localidad
        getListadoPaises('Nacimiento', 24, pais, habilitarLugarNacimiento);
        getListadoDepartamentoMpio('Nacimiento', 25, pais, depto, habilitarLugarNacimiento, mpio);
        getListadoMunicipio('Nacimiento', 26, mpio, pais, depto, habilitarLugarNacimiento);
        getListadoCorregimientos('Nacimiento', 27, correg, depto, mpio, habilitarLugarNacimiento);
    } else {
        //nacionalidad
        getListadoPaises('PrimeraNacionalidad', 21, pNacionalidad, true);
        getListadoPaises('SegundaNacionalidad', 22, sNacionalidad, true);
        getListadoPaises('PrimeraNacionalidadMadre', 37, pNacionalidadM, true);
        getListadoPaises('SegundaNacionalidadMadre', 38, sNacionalidadM, true);
        getListadoPaises('PrimeraNacionalidadPadre', 45, pNacionalidadP, true);
        getListadoPaises('SegundaNacionalidadPadre', 46, sNacionalidadP, true);

        //localidad
        getListadoPaises('Nacimiento', 24, pais, true);
        getListadoDepartamentoMpio('Nacimiento', 25, pais, depto, true, mpio);
        if (depto >= 0) {
            getListadoMunicipio('Nacimiento', 26, mpio, pais, depto, true);
        }
        getListadoCorregimientos('Nacimiento', 27, correg, depto, mpio, true);
    }


    //validación de formulario
    getValidaciones(item, "validacion", "VL-2", "validacion");

    //clases de documento
    var campos = "claseDocPadre,claseDocMadre,claseDocDeclarante,claseDocTestigo1,claseDocTestigo2";
    var selected = claseDocP + "," + claseDocM + "," + claseDocD + ",";

    if (claseTestigos !== '') {
        selected += claseTestigos + "," + claseTestigos;
    } else {
        selected += claseDocT1 + "," + claseDocT2;
    }

    //Si se tienen las clases de documentos se montan, si no se buscan.
    if (document.getElementById("clasesDoc").value !== '') {
        poblarCmbClaseDoc('clasesDoc', campos, selected);
    } else {
        cargarCmb(item, campos, selected);
    }

    document.getElementById('tipoDeclarante').value = tipoDeclarante;

    //particulas
    campos = "particulaNacimiento,particulaMadre,particulaDeclarante,particulaTestigo1,particulaTestigo2";
    selected = partI + "," + partM + "," + partD + ",";

    if (claseTestigos !== '') {
        selected += document.getElementById("particula-sv").value + "," + document.getElementById("particula-sv").value;
    } else {
        selected += partT1 + "," + partT2;
    }

    //Si se tienen las partículas se montan, si no se buscan.
    if (document.getElementById("particulas").value !== '') {
        poblarParticulas('particulas', campos, selected);
    }

    procesarTipoFiliacion('filiacion', 'tipoFiliacion', filiacion, '');

    for (i = 0; i < 50; i++) {
        if (document.getElementById('nota' + i)) {
            if (document.getElementById('nota' + i).value === "232") {
                document.getElementById('descrNota' + i).value = 'FOLIO';
                document.getElementById('descrNota' + i).setAttribute('readonly', 'readonly');
                if (filiacion === 'R') {
                    document.getElementById('nota' + i).checked = true;
                }
            }
        }
    }


    //Grupos sanquineos
    poblarGruposSanguineos('grupoSang', 'grupoSanguineo', 'factorRH');

    document.getElementById('grupoSanguineo').value = grupoSanguineo;
    document.getElementById('factorRH').value = factorRh;

    if ((claseDocT1 === document.getElementById('claseSinInformacion').value && claseDocT2 === document.getElementById('claseSinInformacion').value)
            || (claseDocT1 === document.getElementById('claseSinTestigo').value && claseDocT2 === document.getElementById('claseSinTestigo').value)) {
        for (var i = 1; i < 3; i++) {
            document.getElementById('numDocTestigo' + i).readOnly = true;
            document.getElementById('apellido1Testigo' + i).readOnly = true;
            document.getElementById('apellido2Testigo' + i).readOnly = true;
            document.getElementById('particulaTestigo' + i).disabled = true;
            document.getElementById('nombre1Testigo' + i).readOnly = true;
            document.getElementById('nombre2Testigo' + i).readOnly = true;

            document.getElementById('numDocTestigo' + i).style.backgroundColor = "#9FF";
            document.getElementById('apellido1Testigo' + i).style.backgroundColor = "#9FF";
            document.getElementById('apellido2Testigo' + i).style.backgroundColor = "#9FF";
            document.getElementById('nombre1Testigo' + i).style.backgroundColor = "#9FF";
            document.getElementById('nombre2Testigo' + i).style.backgroundColor = "#9FF";
        }
    }

    setInterval(function () {
        var horaActual = document.getElementById('horaActual').value;

        if (horaActual.length === 5) {
            var hh = horaActual.substr(0, 2);
            var mm = horaActual.substr(3, 7);

            if (mm === 59) {
                mm = '00';

                if (hh === 23) {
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

    if (imprimirBorrador) {
        $('input[type=text]').attr('readOnly', 'readonly');
        $("input[type=checkbox]").attr("disabled", "disabled");
        $('select').attr('disabled', 'disabled');
    }
}

/**
 * Ejecuta una petición AJAX para validar el número del documento de identidad del inscrito.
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
 * @param numDoc    número de documento a validar.
 * @param fchNacO   fecha de nacimiento del inscrito reportada en la base de datos en el RCN.
 * @param cFechaNac campo de ingreso de la fecha de nacimiento
 */
function validarNumDocInscrito(numDoc, fchNacO, cFechaNac) {
    if (numDoc !== '') {
        if (document.getElementById(fchNacO).value === '' && document.getElementById(cFechaNac).value === '') {
            document.getElementById("numDocNacimiento").value = '';
            document.getElementById(cFechaNac).readOnly = false;
            document.getElementById(cFechaNac).disabled = false;
            document.getElementById(cFechaNac).focus();
            getMensajeError('nac', 'exprcn.error.inscrito.fchnacimiento');
        } else {
            if (document.getElementById(fchNacO).value === '' && document.getElementById(cFechaNac).value !== '') {
                document.getElementById(fchNacO).value = document.getElementById(cFechaNac).value;
            }

            var fechaNac = document.getElementById(fchNacO).value;

            $.ajax({
                type: "POST",
                dataType: "html",
                contentType: "application/x-www-form-urlencoded",
                ifModified: true,
                url: "validarnumdocimplicadorrcn",
                data: "numDoc=" + numDoc + "&fechaNac=" + fechaNac,
                beforeSend: function (xhr) {
                    if (document.getElementById("img-numDocNacimiento") !== null) {
                        document.getElementById("img-numDocNacimiento").style.display = "";
                    }



                    document.getElementById('div-grabarParticula').style.display = "none";
                    var csrfToken = $("meta[name='_csrf']").attr("content");
                    var csrfHeader = $("meta[name='_csrf_header']").attr("content");
                    xhr.setRequestHeader(csrfHeader, csrfToken);
                },
                success: function (datos) {
                    if (document.getElementById("img-numDocNacimiento") !== null) {
                        document.getElementById("img-numDocNacimiento").style.display = "none";
                    }

                    var campo;

                    try {
                        var json = JSON.parse((datos.replace(/\r?\n|\r/g, "")));

                        if (json.e === 0) {
                            if (json.part) {
                                alert(json.msg);
                                document.getElementById('div-grabarParticula').style.display = "";

                                document.getElementById('grabarParticula').disabled = false;
                                document.getElementById('grabarParticula').checked = true;
                                document.getElementById('grabarParticula').focus();
                            }

                            var pais = 0;
                            var depto = 0;
                            var mpio = 0;
                            var correg = 0;

                            document.getElementById("apellido1Nacimiento").value = '';
                            document.getElementById("apellido2Nacimiento").value = '';
                            document.getElementById("particulaNacimiento").value = '';
                            document.getElementById("nombre1Nacimiento").value = '';
                            document.getElementById("nombre2Nacimiento").value = '';
                            document.getElementById("sexo").value = '';
                            document.getElementById("fechaNacimiento").value = '';
                            document.getElementById("grupoSanguineo").value = '';
                            document.getElementById("factorRH").value = '';
                            document.getElementById("paisNacimiento").value = '';
                            document.getElementById("departamentoNacimiento").value = '';
                            document.getElementById("municipioNacimiento").value = '';
                            document.getElementById("corregimientoNacimiento").value = '';

                            for (campo in json.data) {
                                if (document.getElementById(json.data[campo].c) !== null) {
                                    if (json.data[campo].c === "paisNacimiento") {
                                        pais = json.data[campo].v;
                                    } else if (json.data[campo].c === "departamentoNacimiento") {
                                        depto = json.data[campo].v;
                                    } else if (json.data[campo].c === "municipioNacimiento") {
                                        mpio = json.data[campo].v;
                                    } else if (json.data[campo].c === "corregimientoNacimiento") {
                                        correg = json.data[campo].v;
                                    } else {
                                        document.getElementById(json.data[campo].c).value = json.data[campo].v;
                                    }
                                }
                            }

                            //localidad
                            if (pais !== '' && pais !== '0') {
                                document.getElementById("paisNacimiento").value = pais;
                                getListadoDepartamentoMpio('Nacimiento', 25, pais, depto, false, mpio);

                                if (mpio !== 0) {
                                    getListadoMunicipio('Nacimiento', 26, mpio, pais, depto, false);
                                }

                                getListadoCorregimientos('Nacimiento', 27, correg, depto, mpio, false);

                                document.getElementById("paisNacimientoH").value = pais;
                                document.getElementById("departamentoNacimientoH").value = depto;
                                document.getElementById("municipioNacimientoH").value = mpio;
                                document.getElementById("corregimientoNacimientoH").value = correg;
                            } else {
                                document.getElementById("paisNacimiento").value = '';
                                document.getElementById("departamentoNacimiento").value = '';
                                document.getElementById("municipioNacimiento").value = '';
                                document.getElementById("corregimientoNacimiento").value = '';

                                document.getElementById("departamentoNacimiento").disabled = false;
                                document.getElementById("municipioNacimiento").disabled = false;
                                document.getElementById("corregimientoNacimiento").disabled = false;
                            }

                            document.getElementById("apellido1Nacimiento").readOnly = false;
                            document.getElementById("apellido2Nacimiento").readOnly = false;
                            document.getElementById("nombre1Nacimiento").readOnly = false;
                            document.getElementById("nombre2Nacimiento").readOnly = false;
                            document.getElementById("horaNacimiento").readOnly = false;
                            document.getElementById("fechaNacimiento").readOnly = false;

                            document.getElementById("paisNacimiento").disabled = false;
                            document.getElementById("fechaNacimiento").disabled = false;
                            document.getElementById("particulaNacimiento").disabled = false;
                            document.getElementById("sexo").disabled = false;
                            document.getElementById("grupoSanguineo").disabled = false;
                            document.getElementById("factorRH").disabled = false;
                            document.getElementById("tipoFiliacion").disabled = false;
                            document.getElementById("paisPrimeraNacionalidad").disabled = false;
                            document.getElementById("paisSegundaNacionalidad").disabled = false;


                        } else {
                            if (json.e === 3 || json.e === 4 || json.e === 6) {
                                alert(json.msg);
                                document.getElementById("numDocNacimiento").focus();
                            } else if (json.e === 5) {
                                alert(json.msg);
                                document.getElementById("fechaNacimiento").readOnly = false;
                                document.getElementById("fechaNacimiento").disabled = false;
                                document.getElementById("fechaNacimiento").focus();
                            } else if (json.e === 2) {
                                alert(json.msg);
                                cancelarProceso();
                            } else {
                                var c = confirm(json.msg);

                                if (c) {
                                    document.getElementById('asignarNuip').value = "S";

                                    document.getElementById('numDocNacimiento').value = "";
                                    document.getElementById('numDocNacimiento').readOnly = true;
                                    document.getElementById('numDocNacimiento').style.background = '#9FF';

                                    document.getElementById("apellido1Nacimiento").readOnly = false;
                                    document.getElementById("apellido2Nacimiento").readOnly = false;
                                    document.getElementById("nombre1Nacimiento").readOnly = false;
                                    document.getElementById("nombre2Nacimiento").readOnly = false;
                                    document.getElementById("horaNacimiento").readOnly = false;
                                    document.getElementById("fechaNacimiento").readOnly = false;

                                    document.getElementById("fechaNacimiento").disabled = false;
                                    document.getElementById("particulaNacimiento").disabled = false;
                                    document.getElementById("sexo").disabled = false;
                                    document.getElementById("grupoSanguineo").disabled = false;
                                    document.getElementById("factorRH").disabled = false;
                                    document.getElementById("tipoFiliacion").disabled = false;
                                    document.getElementById("paisPrimeraNacionalidad").disabled = false;
                                    document.getElementById("paisSegundaNacionalidad").disabled = false;
                                    document.getElementById("paisNacimiento").disabled = false;
                                    document.getElementById("departamentoNacimiento").disabled = false;
                                    document.getElementById("municipioNacimiento").disabled = false;
                                    document.getElementById("corregimientoNacimiento").disabled = false;

                                }
                            }
                        }
                    } catch (err) {
                        alert(datos);
                    }
                },
                error: function(xhr){
                    redirigirLogin(xhr);
                }
            });
        }
    }
}

/**
 * validar los motivos de reemplazo y realizar las consultas 
 * en la base de datos cuando se remplace un RCN por cambio 
 * de sexo
 * 
 * @param {type} numDoc Documento del inscrito
 * @returns {undefined}
 */
function validarIdentidadInscrito(numDoc) {
    if (document.getElementById('motivos').value.indexOf("112") < 0 &&
            document.getElementById('motivos').value.indexOf("205") < 0) {
        validarNumDocInscrito(numDoc, 'fchnaco', 'fechaNacimiento');
        return;
    }

    $.ajax({
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "validarnumdocimplicadorrcn",
        data: "numDoc=" + numDoc + "&implicado=I",
        beforeSend: function (xhr) {
            if (document.getElementById("img-numDocNacimiento") !== null) {
                document.getElementById("img-numDocNacimiento").style.display = "";
            }

            var csrfToken = $("meta[name='_csrf']").attr("content");
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (datos) {
            if (document.getElementById("img-numDocNacimiento") !== null) {
                document.getElementById("img-numDocNacimiento").style.display = "none";
            }

            try {
                var json = JSON.parse((datos.replace(/\r?\n|\r/g, "")));

                if (json.e === 0) {

                } else if (json.e === 1 || json.e === 2 || json.e === 4) {
                    alert(json.msg);
                    document.getElementById("numDocNacimiento").value = "";
                } else if (json.e === 3) {
                    if (confirm(json.msg)) {
                        var diferencias = 0;
                        var mensaje = "";
                        if (document.getElementById("nombre1Nacimiento").value !== json.nom1) {
                            if (diferencias === 0) {
                                mensaje += "El primer nombre";
                            } else {
                                mensaje += ", primer nombre";
                            }
                            diferencias++;
                        }

                        if (document.getElementById("nombre2Nacimiento").value !== json.nom2) {
                            if (diferencias === 0) {
                                mensaje += "El segundo nombre";
                            } else {
                                mensaje += ", segundo nombre";
                            }
                            diferencias++;
                        }

                        if (document.getElementById("apellido1Nacimiento").value !== json.ape1) {
                            if (diferencias === 0) {
                                mensaje += "El primer apellido";
                            } else {
                                mensaje += ", primer apellido";
                            }
                            diferencias++;
                        }

                        if (document.getElementById("apellido2Nacimiento").value !== json.ape2) {
                            if (diferencias === 0) {
                                mensaje += "El segundo apellido";
                            } else {
                                mensaje += ", segundo apellido";
                            }
                            diferencias++;
                        }

                        if (document.getElementById("fechaNacimiento").value !== json.fecnac) {
                            if (diferencias === 0) {
                                mensaje += "La fecha de nacimieto";
                            } else {
                                mensaje += ", fecha de nacimiento";
                            }
                            diferencias++;
                        }

                        if (diferencias > 1) {
                            mensaje += " no corresponden. " + json.msg2;
                            var ultimaComa = mensaje.lastIndexOf(",");
                            mensaje = mensaje.slice(0, ultimaComa) + " y " + mensaje.slice(ultimaComa + 1, mensaje.length);
                        } else {
                            mensaje += " no corresponde. " + json.msg2;
                        }

                        if (diferencias > 0) {
                            if (!confirm(mensaje)) {
                                document.getElementById("numDocNacimiento").value = "";
                            }
                        }

                    } else {
                        document.getElementById("numDocNacimiento").value = "";
                    }
                }
            } catch (err) {
                alert(datos);
            }
        },
        error: function (xhr) {
            redirigirLogin(xhr);
        }
    });
}

/**
 * Habilita o deshabilita el combo de selección de la partícula y el segundo 
 * apellido del inscrito.
 */
function grabarParticulaInscrito() {
    if (document.getElementById('grabarParticula').checked) {
        document.getElementById('div-particulaNacimiento').style.display = "";
    } else {
        document.getElementById('div-particulaNacimiento').style.display = "none";
    }
}

/**
 * Habilita o deshabilita el campo de ingreso para el nombre del funcionario 
 * ante quien se hace el reconocimiento paterno.
 * 
 * @param reconocimientoPaterno 
 * 
 * @param filiacionNoPermitida
 *        filiación no permitidida cuando hay reconocimiento paterno.
 */
function reconocPaterno(reconocimientoPaterno, filiacionNoPermitida) {
    document.getElementById('reconocimientoPaternoH').value = reconocimientoPaterno;
    if (reconocimientoPaterno === 'S') {
        if (((!document.getElementById('tipoFiliacion').disabled && document.getElementById('tipoFiliacion').value === filiacionNoPermitida)
                || document.getElementById('tipoFiliacionH').value === filiacionNoPermitida)) {
            var select = document.getElementById('tipoFiliacion');
            var texto = select.options[select.selectedIndex].text;

            getMensajeErrorParametro('', 'tipo.filiacion.reconocimiento', texto);

            document.getElementById('reconocimientoPaterno').value = '';
            document.getElementById('reconocimientoPaternoH').value = '';
        } 
    } else {
        document.getElementById('tr-reconocimiento').style.display = "none";
        document.getElementById('nombreFuncionarioReconocimiento').value = "";
        document.getElementById('nombreFuncionarioReconocimiento').disabled = true;
    }
}

/**
 * Ejecuta una petición AJAX para validar el número del documento de identidad de 
 * los implicados: declarante, padres y testigos.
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
 * @param implicado   implicado al cual se le validara el documento de identidad.
 * @param claseDoc    clase del documento de identidad.
 * @param numDoc      número de documento a validar.
 * @param nombreCampo nombre del campo donde se ingreso el documento de identidad del implicado.
 * @param item        identificador del formulario que solicita la petición.
 */
function validarNumDocImplicados(implicado, claseDoc, numDoc, nombreCampo, item) {
    if (numDoc !== '') {
        if (claseDoc !== '') {
            $.ajax({
                type: "POST",
                dataType: "html",
                contentType: "application/x-www-form-urlencoded",
                ifModified: true,
                url: "validarnumdocimplicadorrcn",
                data: "claseDoc=" + claseDoc + "&numDoc=" + numDoc + "&implicado=" + implicado + "&item=" + item,
                beforeSend: function (xhr) {
                    if (document.getElementById("img-" + nombreCampo) !== null) {
                        document.getElementById("img-" + nombreCampo).style.display = "";
                    }

                    var csrfToken = $("meta[name='_csrf']").attr("content");
                    var csrfHeader = $("meta[name='_csrf_header']").attr("content");
                    xhr.setRequestHeader(csrfHeader, csrfToken);
                },
                success: function (datos) {
                    if (document.getElementById("img-" + nombreCampo) !== null) {
                        document.getElementById("img-" + nombreCampo).style.display = "none";
                    }

                    var campo;

                    try {
                        var json = JSON.parse((datos.replace(/\r?\n|\r/g, "")));

                        if (json.e === 0) {
                            for (campo in json.data) {
                                if (document.getElementById(json.data[campo].c) !== null) {
                                    if ((json.data[campo].c === 'paisPrimeraNacionalidadMadre'
                                            || json.data[campo].c === 'paisPrimeraNacionalidadPadre')
                                            && json.data[campo].v === 'AC') {
                                        document.getElementById(json.data[campo].c).disabled = false;
                                        json.data[campo].v = '';
                                    }

                                    document.getElementById(json.data[campo].c).value = json.data[campo].v;
                                }
                            }

                            if (json.msg !== '') {
                                alert(json.msg);
                            }
                            validarCambiarApellidosInscrito(document.getElementById('cambiarApellidos').value);
                            
                            var motivo = document.getElementById("motivos").value;
                            if (motivo.includes("206") || motivo.includes("189")) {
                                if (implicado === 'D') {
                                    var numDocInscrito = $("#numDocNacimiento").val();
                                    validarDocIdentidadDeclarante(numDocInscrito, numDoc);
                                }
                            }
                            
                        } else {
                            document.getElementById(nombreCampo).value = '';
                            alert(json.msg);
                            document.getElementById(nombreCampo).focus();

                            if (json.e === 2) {
                                cancelarProceso();
                            }
                        }

                    } catch (err) {
                        alert(err);
                    }
                },
                error: function (xhr) {
                    redirigirLogin(xhr);
                }
            });
        } else {
            if (implicado === 'P') {
                cambiarTab('tabs-2');
                document.getElementById('numDocPadre').value = '';
                getMensajeError('nac', 'exprcn.error.padre.clasedoc');
                document.getElementById('claseDocPadre').focus();
                return false;
            } else if (implicado === 'M') {
                cambiarTab('tabs-2');
                document.getElementById('numDocMadre').value = '';
                getMensajeError('nac', 'exprcn.error.madre.clasedoc');
                document.getElementById('claseDocMadre').focus();
                return false;
            } else if (implicado === 'D') {
                cambiarTab('tabs-3');
                document.getElementById('numDocDeclarante').value = '';
                getMensajeError('nac', 'exprcn.error.denunciante.clasedoc');
                document.getElementById('claseDocDeclarante').focus();
                return false;
            } else if (implicado === 'T1') {
                cambiarTab('tabs-4');
                document.getElementById('numDocTestigo1').value = '';
                getMensajeErrorParametro('nac', 'exprcn.error.testigo.clasedoc', 1);
                document.getElementById('claseDocTestigo1').focus();
                return false;
            } else if (implicado === 'T2') {
                cambiarTab('tabs-4');
                document.getElementById('numDocTestigo2').value = '';
                getMensajeErrorParametro('nac', 'exprcn.error.testigo.clasedoc', 2);
                document.getElementById('claseDocTestigo2').focus();
                return false;
            }
        }
    }
}
/**
 * Obtener la fecha de nacimiento de los padres 
 * 
 * @param {type} implicado
 * @param {type} claseDoc
 * @param {type} numDoc
 * @param {type} nombreCampo
 * @param {type} item
 * @returns {Boolean}
 */
function fecNacPadres(implicado, claseDoc, numDoc, nombreCampo, item) {
    if (numDoc !== '') {
        if (claseDoc !== '' && numDoc !== '') {
            $.ajax({
                type: "POST",
                dataType: "html",
                contentType: "application/x-www-form-urlencoded",
                ifModified: true,
                url: "validarnumdocimplicadorrcn",
                data: "claseDoc=" + claseDoc + "&numDoc=" + numDoc + "&implicado=" + implicado + "&item=" + item,
                beforeSend: function (xhr) {
                    if (document.getElementById("img-" + nombreCampo) !== null) {
                        document.getElementById("img-" + nombreCampo).style.display = "";
                    }

                    var csrfToken = $("meta[name='_csrf']").attr("content");
                    var csrfHeader = $("meta[name='_csrf_header']").attr("content");
                    xhr.setRequestHeader(csrfHeader, csrfToken);
                },
                success: function (datos) {
                    if (document.getElementById("img-" + nombreCampo) !== null) {
                        document.getElementById("img-" + nombreCampo).style.display = "none";
                    }

                    var campo;

                    try {
                        var json = JSON.parse((datos.replace(/\r?\n|\r/g, "")));

                        if (json.e === 0) {
                            for (campo in json.data) {
                                if (document.getElementById(json.data[campo].c) !== null) {
                                    if ((json.data[campo].c === 'fechaNacPadre'
                                            || json.data[campo].c === 'fechaNacMadre')) {

                                        document.getElementById(json.data[campo].c).value = json.data[campo].v;
                                    }
                                }
                            }
                        }
                    } catch (err) {
                        alert(err);
                    }
                },
                error: function(xhr){
                    redirigirLogin(xhr);
                }
            });
        }
    }
}

/**
 * Valida si el valor de filiación seleccionado es permitido.
 * 
 * Mofificado: incluir validaciones para los tipos de filiación 
 * extramatrimonial con reconocimiento y sin reconocimiento 
 * Leonardo Herrera Rojas - 15-10-2017 
 *
 * 
 * @param filiacion
 *        tipo de filiación seleccionado.
 * 
 * @param filiacionNoPermitida
 *        filiación no permitidida cuando hay reconocimiento paterno.
 */
function cambiarFiliacion(filiacion, filiacionNoPermitida) {
    document.getElementById('tipoFiliacionH').value = filiacion;

    if (filiacion === filiacionNoPermitida) {
        if (((!document.getElementById('reconocimientoPaterno').disabled && document.getElementById('reconocimientoPaterno').value === 'S')
                || document.getElementById('reconocimientoPaternoH').value === 'S')) {
            var select = document.getElementById('tipoFiliacion');
            var texto = select.options[select.selectedIndex].text;

            getMensajeErrorParametro('', 'tipo.filiacion.reconocimiento', texto);

            document.getElementById('tipoFiliacion').value = '';
            document.getElementById('tipoFiliacionH').value = '';
        }
    }

    if (document.getElementById('tipoFiliacion').value === "R") {
        document.getElementById('reconocimientoPaternoH').value = "S";
        document.getElementById('reconocimientoPaterno').value = "S";
        document.getElementById('reconocimientoPaterno').disabled = true;
        document.getElementById('tr-reconocimiento').style.display = "";
        document.getElementById('nombreFuncionarioReconocimiento').disabled = false;
        document.getElementById('nombreFuncionarioReconocimiento').value = document.getElementById('nombreFuncionarioAutoriza').value;
    } else if (document.getElementById('tipoFiliacion').value === "E") {
        document.getElementById('reconocimientoPaternoH').value = "N";
        document.getElementById('reconocimientoPaterno').value = "N";
        document.getElementById('reconocimientoPaterno').disabled = true;
        document.getElementById('tr-reconocimiento').style.display = "none";
        document.getElementById('nombreFuncionarioReconocimiento').disabled = true;
    } else {
        document.getElementById('reconocimientoPaternoH').value = "";
        document.getElementById('reconocimientoPaterno').value = "";
        document.getElementById('reconocimientoPaterno').disabled = false;
        document.getElementById('tr-reconocimiento').style.display = "none";
        document.getElementById('nombreFuncionarioReconocimiento').disabled = true;
    }
}

/**
 * Usar datos de padres como declarante 
 * 
 * @param origen
 *        indica si es el padre o la madre.
 */
function usarDatos(origen) {
    document.getElementById('tipoDeclarante').value = 'N';
    mostrarOcultarBloque('div-tipoDeclarante-J', false);
    mostrarOcultarBloque('div-tipoDeclarante-N', true);

    if (origen === 'P') {
        document.getElementById('claseDocDeclarante').value = document.getElementById('claseDocPadre').value;
        document.getElementById('numDocDeclarante').value = document.getElementById('numDocPadre').value;
        document.getElementById('apellido1Declarante').value = document.getElementById('apellido1Padre').value;
        document.getElementById('particulaDeclarante').value = '';
        document.getElementById('apellido2Declarante').value = document.getElementById('apellido2Padre').value;
        document.getElementById('nombre1Declarante').value = document.getElementById('nombre1Padre').value;
        document.getElementById('nombre2Declarante').value = document.getElementById('nombre2Padre').value;
    } else {
        document.getElementById('claseDocDeclarante').value = document.getElementById('claseDocMadre').value;
        document.getElementById('numDocDeclarante').value = document.getElementById('numDocMadre').value;
        document.getElementById('apellido1Declarante').value = document.getElementById('apellido1Madre').value;
        document.getElementById('particulaDeclarante').value = document.getElementById('particulaMadre').value;
        document.getElementById('apellido2Declarante').value = document.getElementById('apellido2Madre').value;
        document.getElementById('nombre1Declarante').value = document.getElementById('nombre1Madre').value;
        document.getElementById('nombre2Declarante').value = document.getElementById('nombre2Madre').value;
    }
}

/**
 * Valida si los apellidos del inscrito corresponden a los apellidos de los padres.
 * 
 * Leonardo Reyes - 2015-05-25.
 */
function validarApellidosInscrito() {
    var validar = '';

    if (document.getElementById('apellido1Padre').value !== "" && document.getElementById('apellido1Madre').value === "") {
        validar = 'P';
    } else if (document.getElementById('apellido1Padre').value === "" && document.getElementById('apellido1Madre').value !== "") {
        validar = 'M';
    }

    if (document.getElementById('apellido1Padre').value !== "" && document.getElementById('apellido1Madre').value !== "") {
        if (window.getComputedStyle(document.getElementById('cambiarApellidoIns')).display === "none") {
            if (document.getElementById('apellido1Padre').value.toUpperCase() !== document.getElementById('apellido1Nacimiento').value.toUpperCase()
                    || document.getElementById('apellido1Madre').value.toUpperCase() !== document.getElementById('apellido2Nacimiento').value.toUpperCase()) {
                alert(document.getElementById("msgAPI").value);
            }
        } else {
            if ((document.getElementById('apellido1Padre').value.toUpperCase() !== document.getElementById('apellido1Nacimiento').value.toUpperCase()
                    || document.getElementById('apellido1Madre').value.toUpperCase() !== document.getElementById('apellido2Nacimiento').value.toUpperCase())
                    && (document.getElementById('apellido1Padre').value.toUpperCase() !== document.getElementById('apellido2Nacimiento').value.toUpperCase()
                            || document.getElementById('apellido1Madre').value.toUpperCase() !== document.getElementById('apellido1Nacimiento').value.toUpperCase())) {
                alert(document.getElementById("msgAPI").value);
            }
        }
    } else if (validar === 'P') {
        if (document.getElementById('apellido1Padre').value.toUpperCase() !== document.getElementById('apellido1Nacimiento').value.toUpperCase()) {
            alert(document.getElementById("msgAPI").value);
        }
    }

    if (validar === 'M') {
        if (document.getElementById('apellido1Madre').value.toUpperCase() !== document.getElementById('apellido1Nacimiento').value.toUpperCase()) {
            alert(document.getElementById("msgAPI").value);
        }
    }
}

/**
 * Oculta y y muestra los bloques de datos respectivos al tipo de declarante seleccionado.
 * 
 * @param tipoDeclarante
 *        tipo de declarante seleccionado.
 */
function cambiarDeclarante(tipoDeclarante) {
    document.getElementById('tipoDeclaranteH').value = tipoDeclarante;

    if (tipoDeclarante === 'J') {
        if (!((!document.getElementById('reconocimientoPaterno').disabled && document.getElementById('reconocimientoPaterno').value === 'S')
                || document.getElementById('reconocimientoPaternoH').value === 'S')) {
            document.getElementById('claseDocDeclarante').value = '';
            document.getElementById('claseDocDeclaranteH').value = '';
            document.getElementById('numDocDeclarante').value = '';
            document.getElementById('apellido1Declarante').value = '';
            document.getElementById('particulaDeclarante').value = document.getElementById('particula-sv').value;
            document.getElementById('particulaDeclaranteH').value = document.getElementById('particula-sv').value;
            document.getElementById('apellido2Declarante').value = '';
            document.getElementById('nombre1Declarante').value = '';
            document.getElementById('nombre2Declarante').value = '';

            document.getElementById('div-tipoDeclarante-J').style.display = '';
            document.getElementById('div-tipoDeclarante-N').style.display = 'none';
        } else {
             
                document.getElementById('claseDocDeclarante').value = '';
                document.getElementById('claseDocDeclaranteH').value = '';
                document.getElementById('numDocDeclarante').value = '';
                document.getElementById('apellido1Declarante').value = '';
                document.getElementById('particulaDeclarante').value = document.getElementById('particula-sv').value;
                document.getElementById('particulaDeclaranteH').value = document.getElementById('particula-sv').value;
                document.getElementById('apellido2Declarante').value = '';
                document.getElementById('nombre1Declarante').value = '';
                document.getElementById('nombre2Declarante').value = '';

                document.getElementById('div-tipoDeclarante-J').style.display = '';
                document.getElementById('div-tipoDeclarante-N').style.display = 'none';
         
        }
    } else if (tipoDeclarante === 'N') {
        document.getElementById('tipoDeclaranteJuridico').value = '';
        document.getElementById('tipoDeclaranteJuridicoH').value = '';
        document.getElementById('descDeclarante').value = '';

        document.getElementById('div-tipoDeclarante-J').style.display = 'none';
        document.getElementById('div-tipoDeclarante-N').style.display = '';
    }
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
    if (claseDoc === document.getElementById('claseSinInformacion').value
            || claseDoc === document.getElementById('claseSinTestigo').value) {
        var x;

        if (claseDoc === document.getElementById('claseSinInformacion').value) {
            x = confirm(document.getElementById('msgClsSI').value);
        } else {
            x = confirm(document.getElementById('msgClsST').value);
        }

        if (x) {
            document.getElementById('numDocTestigo' + testigo).value = '';
            document.getElementById('apellido1Testigo' + testigo).value = '';
            document.getElementById('apellido2Testigo' + testigo).value = '';
            document.getElementById('particulaTestigo' + testigo).value = '';
            document.getElementById('particulaTestigo' + testigo + 'H').value = '';
            document.getElementById('nombre1Testigo' + testigo).value = '';
            document.getElementById('nombre2Testigo' + testigo).value = '';

            document.getElementById('numDocTestigo' + testigo).readOnly = true;
            document.getElementById('apellido1Testigo' + testigo).readOnly = true;
            document.getElementById('apellido2Testigo' + testigo).readOnly = true;
            document.getElementById('particulaTestigo' + testigo).disabled = true;
            document.getElementById('nombre1Testigo' + testigo).readOnly = true;
            document.getElementById('nombre2Testigo' + testigo).readOnly = true;

            document.getElementById('numDocTestigo' + testigo).style.backgroundColor = "#9FF";
            document.getElementById('apellido1Testigo' + testigo).style.backgroundColor = "#9FF";
            document.getElementById('apellido2Testigo' + testigo).style.backgroundColor = "#9FF";
            document.getElementById('nombre1Testigo' + testigo).style.backgroundColor = "#9FF";
            document.getElementById('nombre2Testigo' + testigo).style.backgroundColor = "#9FF";
        } else {
            document.getElementById('claseDocTestigo' + testigo).value = document.getElementById('claseDocTestigo' + testigo + 'H').value;
            return false;
        }
    } else {
        document.getElementById('numDocTestigo' + testigo).value = '';
        document.getElementById('numDocTestigo' + testigo).readOnly = false;
        document.getElementById('apellido1Testigo' + testigo).readOnly = false;
        document.getElementById('apellido2Testigo' + testigo).readOnly = false;
        document.getElementById('particulaTestigo' + testigo).disabled = false;
        document.getElementById('nombre1Testigo' + testigo).readOnly = false;
        document.getElementById('nombre2Testigo' + testigo).readOnly = false;

        document.getElementById('numDocTestigo' + testigo).style.backgroundColor = "#FFF";
        document.getElementById('apellido1Testigo' + testigo).style.backgroundColor = "#FFF";
        document.getElementById('apellido2Testigo' + testigo).style.backgroundColor = "#FFF";
        document.getElementById('nombre1Testigo' + testigo).style.backgroundColor = "#FFF";
        document.getElementById('nombre2Testigo' + testigo).style.backgroundColor = "#FFF";
    }

    document.getElementById('claseDocTestigo' + testigo + 'H').value = claseDoc;
}

/**
 * Método que calcula la edad de una persona con su fecha de nacimiento 
 * (Para validar que el inscrito del formulario de reemplazo de serial en RCN sea mayor de edad).
 * 
 * @param fechaNacimiento
 *        Fecha de nacimiento de una persona en formato "AAAA/MM/DD".
 *        
 * Autor:       Luis Ocampo 
 * Fecha:       26-12-2022                                                          
 */
function calcularEdad(fechaNacimiento){
    var fechaActual = new Date();
    var anioActual = parseInt(fechaActual.getFullYear());
    var mesActual = parseInt(fechaActual.getMonth());
    var diaActual = parseInt(fechaActual.getDate());
    
    var anioNacimiento = parseInt(String(fechaNacimiento.substring(6,10)));
    var mesNacimiento = parseInt(String(fechaNacimiento.substring(3,5)));
    var diaNacimiento = parseInt(String(fechaNacimiento.substring(0,2)));
    
    let edad = anioActual - anioNacimiento;
    if(mesActual < mesNacimiento){
        edad--;
    }else if(diaActual === diaNacimiento){
        if(diaActual < diaNacimiento){
            edad--;
        }
    }
    return edad;
}

/**
 * Realiza la validación del formulario de reemplazo de serial en RCN.
 * 
 *  
 * Modificado:  incluir la validación de información de testigos 
 *              cuando el tipo de declarante es persona jurídica.
 * Autor:       Leonardo herrera Rojas
 * Fecha:       09-04-2015
 * 
 * Modificado:  incluir la validación para no permitir declarante 
 *              jurídico cuando existe reconocimiento paterno. 
 *              De la misma forma el tipo de filiación solo puede ser 
 *              legítimo si no hay reconocimiento paterno.
 * Autor:       Leonardo Herrera Rojas
 * Fecha:       10-04-2015
 * 
 * Modificado:  presentar mensaje de error cuando se presenta inconsistencia 
 *              entre el implicado padre o madre y el sexo asociado al 
 *              documento ingresado.
 * Autor:       Leonardo Herrera Rojas
 * Fecha:       10-04-2015
 * 
 * Modificado:  Igualar la información del declarante con la del padre o madre, en 
 *              caso de que la identificación sea igual a la de uno de los padres 
 *              cuando los motivos de reemplazo sean modificación de los datos de los
 *              padres o del declarante.
 * Autor:       Leonardo Herrera Rojas
 * Fecha:       11-04-2015
 * 
 * Modificado:  Permitir la selección del tipo denunciante “Persona Jurídica” en la 
 *              pestaña del “Declarante”, cuando se registre un reemplazo que cumpla 
 *              las condiciones de filiación, documento antecedente y nota.
 * Autor:       Leonardo Herrera Rojas
 * Fecha:       20-10-2017
 * 
 * Modificado:  Se elimina la obligatoriedad del campo  Primera Nacionalidad.
 * Autor:       José Polo
 * Fecha:       23-02-2018                  
 * Modificado:  Presentar un mensaje de error al usuario cuando los padres sea mayores 
 *              que el inscrito                                           
 * Autor:       Leonardo Herrera Rojas
 * Fecha:       30-09-2019
 * 
 * Modificado:  Se modifica la validación relacionada con el Número de documento 
 *              con el fin de que se permita realizar el proceso sin importar 
 *              que el campo esté vacío.
 * Autor:       Maria Camila Herrera Ramos  
 * Fecha:       Septiembre 2022
 * 
 *                                                                  
 */
function grabarReemplazoRCN() {
    
    if (!document.getElementById('fechaInscripcion').readOnly && !document.getElementById('fechaInscripcion').disabled) {
        if (document.getElementById('fechaInscripcion').value === '') {
            cambiarTab('tabs-1');
            getMensajeError('nac', 'rrcn.error.fechainscripcion');
            document.getElementById('fechaInscripcion').focus();
            return false;
        } else if (valFechaMayorA(document.getElementById('fechaNacimiento').value, document.getElementById('fechaInscripcion').value)) {
            cambiarTab('tabs-1');
            getMensajeError('nac', 'exprcn.val.error.nacimientomayor');
            document.getElementById('fechaNacimiento').focus();
            return false;
        }
    }
//Asigna Nuip
//    if (document.getElementById('motivos').value.indexOf("112") > 0 ||
//            document.getElementById('motivos').value.indexOf("205") > 0) {
//        if (document.getElementById('numDocNacimiento').value === '') {
//            document.getElementById('asignarNuip').value = 'S';
//        }
//    }
//
//    if (!document.getElementById('numDocNacimiento').readOnly
//            && document.getElementById('numDocNacimiento').value === ''
//            && document.getElementById('asignarNuip').value !== 'S') {
//        cambiarTab('tabs-1');
//
//        var c = confirm(document.getElementById('msgAsignarNuip').value);
//
//        if (c) {
//            document.getElementById('asignarNuip').value = 'S';
//        } else {
//            getMensajeError('nac', 'exprcn.error.numdocinscrito');
//            document.getElementById('numDocNacimiento').focus();
//            return false;
//        }
//    }

    if (document.getElementById('apellido1Nacimiento').value === '') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.error.inscrito.apellido1');
        document.getElementById('apellido1Nacimiento').focus();
        return false;
    } else if (!document.getElementById('particulaNacimiento').readOnly
            && document.getElementById('particulaNacimiento').readOnly
            && document.getElementById('particula-sv').value !== ''
            && document.getElementById('particulaNacimiento').value !== ''
            && document.getElementById('particula-sv').value !== document.getElementById('particulaNacimiento').value
            && document.getElementById('apellido2Nacimiento').value === '') {
        getMensajeError('nac', 'exprcn.error.inscrito.apellido2');
        cambiarTab('tabs-1');
        document.getElementById('apellido2Nacimiento').focus();
        return false;
    } else if (/*!document.getElementById('nombre1Nacimiento').readOnly
     && */document.getElementById('nombre1Nacimiento').value === '') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.error.inscrito.nombre1');
        document.getElementById('nombre1Nacimiento').focus();
        return false;
    } else if (/*!document.getElementById('sexo').disabled
     && */document.getElementById('sexo').value === '') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.error.inscrito.sexo');
        document.getElementById('sexo').focus();
        return false;
    } else if (/*!document.getElementById('fechaNacimiento').disabled && !document.getElementById('fechaNacimiento').disabled
     && */document.getElementById('fechaNacimiento').value === '') {
        getMensajeError('nac', 'exprcn.error.inscrito.fchnacimiento');
        cambiarTab('tabs-1');
        //document.getElementById('fechaNacimiento').readOnly = false;
        //document.getElementById('fechaNacimiento').disabled = false;
        document.getElementById('fechaNacimiento').focus();
        return false;
    } else if (!document.getElementById('fechaNacimiento').disabled
            && document.getElementById('fechaNacimiento').value !== ''
            && valFechaMayorA(document.getElementById('fechaNacimiento').value, document.getElementById('fechaInscripcion').value)) {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.val.error.nacimientomayor');
        document.getElementById('fechaNacimiento').focus();
        return false;
    } else if (!document.getElementById('horaNacimiento').readOnly
            && document.getElementById('fechaNacimiento').value === document.getElementById('fechaInscripcion').value
            && !validarHoraMenorIgualA(document.getElementById('horaNacimiento').value, document.getElementById('horaActual').value)) {
        cambiarTab('tabs-1');
        var mensaje = document.getElementById('msgHora').value.replace('{0}', document.getElementById('horaActual').value);
        alert(mensaje.replace('\\n', ''));
        document.getElementById('horaNacimiento').focus();
        return false;
    } else if (/*!document.getElementById('grupoSanguineo').disabled
     && */document.getElementById('grupoSanguineo').value === '') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.val.error.gruposang');
        document.getElementById('grupoSanguineo').focus();
        return false;
    } else if (/*!document.getElementById('factorRH').disabled
     && */document.getElementById('factorRH').value === '-1') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.val.error.fatorrh');
        document.getElementById('factorRH').focus();
        return false;
    } else if (/*!document.getElementById('tipoFiliacion').disabled
     && */document.getElementById('tipoFiliacion').value === '') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.val.error.tipoFiliacion');
        document.getElementById('tipoFiliacion').focus();
        return false;
    } else if (!document.getElementById('tipoFiliacion').disabled
            && document.getElementById('tipoFiliacion').value === 'L'
            && ((!document.getElementById('reconocimientoPaterno').disabled
                    && document.getElementById('reconocimientoPaterno').value === 'S')
                    || (document.getElementById('reconocimientoPaterno').disabled
                            && document.getElementById('reconocimientoPaternoH').value === '1'))) {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.val.error.filiacionLegitimo');
        document.getElementById('tipoFiliacion').focus();
        return false;
    } else if (/*!document.getElementById('paisNacimiento').disabled
     && */document.getElementById('paisNacimiento').value === '') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.val.error.paisnacimiento');
        document.getElementById('paisNacimiento').focus();
        return false;
    } else if (/*!document.getElementById('departamentoNacimiento').disabled 
     && */document.getElementById('departamentoNacimiento').value === '') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.val.error.deptonacimiento');
        document.getElementById('departamentoNacimiento').focus();
        return false;
    } else if (/*!document.getElementById('municipioNacimiento').disabled
     && */document.getElementById('municipioNacimiento').value === '') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.val.error.mpionacimiento');
        document.getElementById('municipioNacimiento').focus();
        return false;
    } else if (!document.getElementById('reconocimientoPaterno').disabled
            && document.getElementById('reconocimientoPaterno').value === '') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.val.error.reconocimientoPaterno');
        document.getElementById('reconocimientoPaterno').focus();
        return false;
    } if (!document.getElementById('claseDocMadre').disabled
            && document.getElementById('claseDocMadre').value === '') {
        cambiarTab('tabs-2');
        getMensajeError('nac', 'exprcn.error.madre.clasedoc');
        document.getElementById('claseDocMadre').focus();
        return false;
    } else if (!document.getElementById('claseDocMadre').disabled
            && document.getElementById('claseDocMadre').value !== document.getElementById('claseSinInformacion').value
            && document.getElementById('numDocMadre').value === '') {
        cambiarTab('tabs-2');
        getMensajeErrorParametro('nac', 'exprcn.error.madre.numdoc', 1);
        document.getElementById('numDocMadre').focus();
        return false;
    } else if ((!document.getElementById('claseDocMadre').disabled
            && document.getElementById('claseDocMadre').value === "CC"
            && document.getElementById('sexoMadre').value !== 'F')) {
        if (!confirm(document.getElementById('msgISM').value)) {
            cambiarTab('tabs-2');
            document.getElementById('numDocMadre').focus();
            return false;
        }
    }
    if (!document.getElementById('claseDocMadre').disabled
            && document.getElementById('claseDocMadre').value === document.getElementById("claseSinInformacion").value
            && (document.getElementById('apellido1Madre').value !== ''
                    || document.getElementById('nombre1Madre').value !== '')) {
        if (document.getElementById('apellido1Madre').value === '') {
            cambiarTab('tabs-2');
            getMensajeError('nac', 'exprcn.val.error.madre.apellido1');
            document.getElementById('apellido1Madre').focus();
            return false;
        } else if (document.getElementById('particula-sv').value !== '' && document.getElementById('apellido2Madre').value === ''
                && document.getElementById('particula-sv').value !== document.getElementById('particulaMadre').value) {
            getMensajeError('nac', 'exprcn.val.error.madre.apellido2');
            cambiarTab('tabs-2');
            document.getElementById('apellido2Madre').focus();
            return false;
        } else if (document.getElementById('nombre1Madre').value === '') {
            cambiarTab('tabs-2');
            getMensajeError('nac', 'exprcn.val.error.madre.nombre1');
            document.getElementById('nombre1Madre').focus();
            return false;
        } else if (!document.getElementById('paisPrimeraNacionalidadMadre').disabled
                && document.getElementById('paisPrimeraNacionalidadMadre').value === '') {
            cambiarTab('tabs-2');
            getMensajeError('nac', 'exprcn.val.error.primeraNacionalidad');
            document.getElementById('paisPrimeraNacionalidadMadre').focus();
            return false;
        } else if (document.getElementById('paisPrimeraNacionalidadMadre').disabled
                && document.getElementById('paisPrimeraNacionalidadMadreH').value === '') {
            cambiarTab('tabs-2');
            getMensajeError('', 'val.error.primeraNacionalidad.madre');
            document.getElementById('paisPrimeraNacionalidadMadre').focus();
            return false;
        }
    }
    if (!document.getElementById('numDocMadre').readOnly
            && document.getElementById('numDocMadre').value !== '') {
        if (document.getElementById('apellido1Madre').value === '') {
            cambiarTab('tabs-2');
            getMensajeError('nac', 'exprcn.val.error.madre.apellido1');
            document.getElementById('apellido1Madre').focus();
            return false;
        } else if (document.getElementById('particula-sv').value !== '' && document.getElementById('apellido2Madre').value === ''
                && document.getElementById('particula-sv').value !== document.getElementById('particulaMadre').value) {
            getMensajeError('nac', 'exprcn.val.error.madre.apellido2');
            cambiarTab('tabs-2');
            document.getElementById('apellido2Madre').focus();
            return false;
        } else if (document.getElementById('nombre1Madre').value === '') {
            cambiarTab('tabs-2');
            getMensajeError('nac', 'exprcn.val.error.madre.nombre1');
            document.getElementById('nombre1Madre').focus();
            return false;
        } else if (!document.getElementById('paisPrimeraNacionalidadMadre').disabled
                && document.getElementById('paisPrimeraNacionalidadMadre').value === '') {
            cambiarTab('tabs-2');
            getMensajeError('nac', 'exprcn.val.error.primeraNacionalidad');
            document.getElementById('paisPrimeraNacionalidadMadre').focus();
            return false;
        } else if (document.getElementById('paisPrimeraNacionalidadMadre').disabled
                && document.getElementById('paisPrimeraNacionalidadMadreH').value === '') {
            cambiarTab('tabs-2');
            getMensajeError('', 'val.error.primeraNacionalidad.madre');
            document.getElementById('paisPrimeraNacionalidadMadre').focus();
            return false;
        }
    }
    if (!document.getElementById('claseDocMadre').disabled
            && document.getElementById('claseDocMadre').value === document.getElementById("claseSinInformacion").value
            && document.getElementById('apellido1Madre').value === '' && document.getElementById('nombre1Madre').value === '') {
        if (!document.getElementById('paisPrimeraNacionalidadMadre').disabled
                && document.getElementById('paisPrimeraNacionalidadMadre').value !== '') {
            cambiarTab('tabs-2');
            getMensajeError('', 'val.error.sin.nacionalidad.madre');
            document.getElementById('paisPrimeraNacionalidadMadre').focus();
            return false;
        } else if (document.getElementById('paisPrimeraNacionalidadMadre').disabled
                && document.getElementById('paisPrimeraNacionalidadMadreH').value !== '') {
            cambiarTab('tabs-2');
            getMensajeError('', 'val.error.sin.nacionalidad.madre');
            document.getElementById('paisPrimeraNacionalidadMadre').focus();
            return false;
        } else if (!document.getElementById('paisSegundaNacionalidadMadre').disabled
                && document.getElementById('paisSegundaNacionalidadMadre').value !== '') {
            cambiarTab('tabs-2');
            getMensajeError('', 'val.error.sin.nacionalidad.madre');
            document.getElementById('paisSegundaNacionalidadMadre').focus();
            return false;
        } else if (document.getElementById('paisSegundaNacionalidadMadreH').disabled
                && document.getElementById('paisSegundaNacionalidadMadreH').value !== '') {
            cambiarTab('tabs-2');
            getMensajeError('', 'val.error.sin.nacionalidad.madre');
            document.getElementById('paisSegundaNacionalidadMadreH').focus();
            return false;
        }
    }
    if (!document.getElementById('claseDocPadre').disabled
            && document.getElementById('claseDocPadre').value === '') {
        cambiarTab('tabs-2');
        getMensajeError('nac', 'exprcn.error.padre.clasedoc');
        document.getElementById('claseDocPadre').focus();
        return false;
    } else if (!document.getElementById('claseDocPadre').disabled
            && document.getElementById('claseDocPadre').value !== document.getElementById('claseSinInformacion').value
            && document.getElementById('numDocPadre').value === '') {
        cambiarTab('tabs-2');
        getMensajeErrorParametro('nac', 'exprcn.error.padre.numdoc', 1);
        document.getElementById('numDocPadre').focus();
        return false;
    } else if ((!document.getElementById('claseDocPadre').disabled
            && document.getElementById('claseDocPadre').value === "CC"
            && document.getElementById('sexoPadre').value !== 'M')) {
        if (!confirm(document.getElementById('msgISP').value)) {
            cambiarTab('tabs-2');
            document.getElementById('numDocPadre').focus();
            return false;
        }
    }
    if (!document.getElementById('claseDocPadre').disabled
            && document.getElementById('claseDocPadre').value === document.getElementById("claseSinInformacion").value
            && (document.getElementById('apellido1Padre').value !== ''
                    || document.getElementById('nombre1Padre').value !== '')) {
        if (document.getElementById('apellido1Padre').value === '') {
            cambiarTab('tabs-2');
            getMensajeError('nac', 'exprcn.val.error.padre.apellido1');
            document.getElementById('apellido1Padre').focus();
            return false;
        } else if (document.getElementById('nombre1Padre').value === '') {
            cambiarTab('tabs-2');
            getMensajeError('nac', 'exprcn.val.error.padre.nombre1');
            document.getElementById('nombre1Padre').focus();
            return false;
        } else if (!document.getElementById('paisPrimeraNacionalidadPadre').disabled
                && document.getElementById('paisPrimeraNacionalidadPadre').value === '') {
            cambiarTab('tabs-2');
            getMensajeError('nac', 'exprcn.val.error.primeraNacionalidad');
            document.getElementById('paisPrimeraNacionalidadPadre').focus();
            return false;
        } else if (document.getElementById('paisPrimeraNacionalidadPadre').disabled
                && document.getElementById('paisPrimeraNacionalidadPadreH').value === '') {
            cambiarTab('tabs-2');
            getMensajeError('', 'val.error.primeraNacionalidad.padre');
            document.getElementById('paisPrimeraNacionalidadPadre').focus();
            return false;
        }
    }
    if (!document.getElementById('numDocPadre').readOnly
            && document.getElementById('numDocPadre').value !== '') {
        if (document.getElementById('apellido1Padre').value === '') {
            cambiarTab('tabs-2');
            getMensajeError('nac', 'exprcn.val.error.padre.apellido1');
            document.getElementById('apellido1Padre').focus();
            return false;
        } else if (document.getElementById('nombre1Padre').value === '') {
            cambiarTab('tabs-2');
            getMensajeError('nac', 'exprcn.val.error.padre.nombre1');
            document.getElementById('nombre1Padre').focus();
            return false;
        } else if (!document.getElementById('paisPrimeraNacionalidadPadre').disabled
                && document.getElementById('paisPrimeraNacionalidadPadre').value === '') {
            cambiarTab('tabs-2');
            getMensajeError('nac', 'exprcn.val.error.primeraNacionalidad');
            document.getElementById('paisPrimeraNacionalidadPadre').focus();
            return false;
        } else if (document.getElementById('paisPrimeraNacionalidadPadre').disabled
                && document.getElementById('paisPrimeraNacionalidadPadreH').value === '') {
            cambiarTab('tabs-2');
            getMensajeError('', 'val.error.primeraNacionalidad.padre');
            document.getElementById('paisPrimeraNacionalidadPadre').focus();
            return false;
        }
    }
    if (!document.getElementById('claseDocPadre').disabled
            && document.getElementById('claseDocPadre').value === document.getElementById("claseSinInformacion").value
            && document.getElementById('apellido1Padre').value === '' && document.getElementById('nombre1Padre').value === '') {
        if (!document.getElementById('paisPrimeraNacionalidadPadre').disabled
                && document.getElementById('paisPrimeraNacionalidadPadre').value !== '') {
            cambiarTab('tabs-2');
            getMensajeError('', 'val.error.sin.nacionalidad.padre');
            document.getElementById('paisPrimeraNacionalidadPadre').focus();
            return false;
        } else if (document.getElementById('paisPrimeraNacionalidadPadre').disabled
                && document.getElementById('paisPrimeraNacionalidadPadreH').value !== '') {
            cambiarTab('tabs-2');
            getMensajeError('', 'val.error.sin.nacionalidad.padre');
            document.getElementById('paisPrimeraNacionalidadPadre').focus();
            return false;
        } else if (!document.getElementById('paisSegundaNacionalidadPadre').disabled
                && document.getElementById('paisSegundaNacionalidadPadre').value !== '') {
            cambiarTab('tabs-2');
            getMensajeError('', 'val.error.sin.nacionalidad.padre');
            document.getElementById('paisSegundaNacionalidadPadre').focus();
            return false;
        } else if (document.getElementById('paisSegundaNacionalidadPadreH').disabled
                && document.getElementById('paisSegundaNacionalidadPadreH').value !== '') {
            cambiarTab('tabs-2');
            getMensajeError('', 'val.error.sin.nacionalidad.padre');
            document.getElementById('paisSegundaNacionalidadPadreH').focus();
            return false;
        }
    }

    validarApellidosInscrito();

    //si uno de los padres actua como declarante igualar los datos de nombres y apellidos
    if (!document.getElementById('claseDocPadre').disabled && !document.getElementById('claseDocMadre').disabled) {
        if ((!document.getElementById('tipoDeclarante').disabled
                && document.getElementById('tipoDeclarante').value === 'N')
                || (document.getElementById('tipoDeclarante').disabled
                        && document.getElementById('tipoDeclaranteH').value === 'N')) {
            if (((document.getElementById("claseDocMadre").value === document.getElementById("claseDocDeclaranteH").value && document.getElementById('claseDocDeclarante').disabled)
                    || (document.getElementById("claseDocMadre").value === document.getElementById("claseDocDeclarante").value && !document.getElementById('claseDocDeclarante').disabled))
                    && document.getElementById("numDocMadre").value === document.getElementById("numDocDeclarante").value) {
                document.getElementById("apellido1Declarante").value = document.getElementById('apellido1Madre').value;
                document.getElementById("apellido2Declarante").value = document.getElementById('apellido2Madre').value;
                document.getElementById("nombre1Declarante").value = document.getElementById('nombre1Madre').value;
                document.getElementById("nombre2Declarante").value = document.getElementById('nombre2Madre').value;
                document.getElementById("particulaDeclarante").value = document.getElementById('particulaMadre').value;
                document.getElementById("particulaDeclaranteH").value = document.getElementById('particulaMadre').value;
            }

            if (((document.getElementById("claseDocPadre").value === document.getElementById("claseDocDeclaranteH").value && document.getElementById('claseDocDeclarante').disabled)
                    || (document.getElementById("claseDocPadre").value === document.getElementById("claseDocDeclarante").value && !document.getElementById('claseDocDeclarante').disabled))
                    && document.getElementById("numDocPadre").value === document.getElementById("numDocDeclarante").value) {
                document.getElementById("apellido1Declarante").value = document.getElementById('apellido1Padre').value;
                document.getElementById("apellido2Declarante").value = document.getElementById('apellido2Padre').value;
                document.getElementById("nombre1Declarante").value = document.getElementById('nombre1Padre').value;
                document.getElementById("nombre2Declarante").value = document.getElementById('nombre2Padre').value;
                document.getElementById("particulaDeclarante").value = 0;
                document.getElementById("particulaDeclaranteH").value = 0;
            }
        }
    }

    if (!document.getElementById('tipoDeclarante').disabled
            && document.getElementById('tipoDeclarante').value === 'N'
            && document.getElementById('claseDocPadre').disabled
            && document.getElementById('claseDocMadre').disabled) {
        if (document.getElementById("claseDocMadreH").value === document.getElementById("claseDocDeclarante").value
                && document.getElementById("numDocMadre").value === document.getElementById("numDocDeclarante").value) {
            document.getElementById('apellido1Madre').value = document.getElementById("apellido1Declarante").value;
            document.getElementById('apellido2Madre').value = document.getElementById("apellido2Declarante").value;
            document.getElementById('nombre1Madre').value = document.getElementById("nombre1Declarante").value;
            document.getElementById('nombre2Madre').value = document.getElementById("nombre2Declarante").value;
            document.getElementById('particulaMadre').value = document.getElementById("particulaDeclarante").value;
            document.getElementById('particulaMadre').value = document.getElementById("particulaDeclaranteH").value;
        }

        if (document.getElementById("claseDocPadreH").value === document.getElementById("claseDocDeclarante").value
                && document.getElementById("numDocPadre").value === document.getElementById("numDocDeclarante").value) {
            document.getElementById('apellido1Padre').value = document.getElementById("apellido1Declarante").value;
            document.getElementById('apellido2Padre').value = document.getElementById("apellido2Declarante").value;
            document.getElementById('nombre1Padre').value = document.getElementById("nombre1Declarante").value;
            document.getElementById('nombre2Padre').value = document.getElementById("nombre2Declarante").value;
        }
    }
    if (!document.getElementById('tipoDeclarante').disabled
            && document.getElementById('tipoDeclarante').value === '') {
        cambiarTab('tabs-3');
        getMensajeError('nac', 'exprcn.error.denunciante.tipo');
        document.getElementById('tipoDeclarante').focus();
        return false;
    } else if (!document.getElementById('tipoDeclarante').disabled
            && document.getElementById('tipoDeclarante').value === 'N') {
        if (!document.getElementById('claseDocDeclarante').disabled
                && document.getElementById('claseDocDeclarante').value === '') {
            cambiarTab('tabs-3');
            getMensajeError('nac', 'exprcn.error.denunciante.clasedoc');
            document.getElementById('claseDocDeclarante').focus();
            return false;
        } else if (!document.getElementById('claseDocDeclarante').disabled
                && document.getElementById('claseDocDeclarante').value !== document.getElementById('claseSinInformacion').value
                && document.getElementById('numDocDeclarante').value === '') {
            cambiarTab('tabs-3');
            getMensajeErrorParametro('nac', 'exprcn.error.denunciante.numdoc', 1);
            document.getElementById('numDocDeclarante').focus();
            return false;
        }
        if (document.getElementById('apellido1Declarante').value === '') {
            cambiarTab('tabs-3');
            getMensajeError('nac', 'exprcn.val.error.denunciante.apellido1');
            document.getElementById('apellido1Declarante').focus();
            return false;
        } else if (document.getElementById('particula-sv').value !== '' && document.getElementById('apellido2Declarante').value === ''
                && document.getElementById('particula-sv').value !== document.getElementById('particulaDeclarante').value) {
            getMensajeError('nac', 'exprcn.val.error.denunciante.apellido2');
            cambiarTab('tabs-3');
            document.getElementById('apellido2Declarante').focus();
            return false;
        } else if (document.getElementById('nombre1Declarante').value === '') {
            cambiarTab('tabs-3');
            getMensajeError('nac', 'exprcn.val.error.denunciante.nombre1');
            document.getElementById('nombre1Declarante').focus();
            return false;
        }
    } else if (!document.getElementById('tipoDeclarante').disabled
            && document.getElementById('tipoDeclarante').value !== ''
            && !document.getElementById('tipoDeclaranteJuridico').disabled
            && document.getElementById('tipoDeclaranteJuridico').value === '') {
        cambiarTab('tabs-3');
        getMensajeError('nac', 'exprcn.val.error.denunciante.juridico');
        document.getElementById('tipoDeclaranteJuridico').focus();
        return false;
    }



    var sinT = document.getElementById("claseSinTestigo").value;
    var sinI = document.getElementById("claseSinInformacion").value;


    if ((document.getElementById('claseDocTestigo1').value !== sinI && document.getElementById('claseDocTestigo1').value !== sinT
            || document.getElementById('claseDocTestigo2').value !== sinI && document.getElementById('claseDocTestigo2').value !== sinT)
            && document.getElementById('tipoDeclarante').value === 'J') {
        getMensajeErrorParametro('nac', 'exprcn.error.testigo.invalido', 1);
        cambiarTab('tabs-4');
        document.getElementById('claseDocTestigo1').focus();
        return false;
    }


    if (!document.getElementById('claseDocTestigo1').disabled
            && document.getElementById('claseDocTestigo1').value !== document.getElementById('claseSinInformacion').value
            && document.getElementById('claseDocTestigo1').value !== document.getElementById('claseSinTestigo').value) {
        if (document.getElementById('claseDocTestigo2').value === '') {
            cambiarTab('tabs-4');
            getMensajeErrorParametro('nac', 'exprcn.error.testigo.clasedoc', 2);
            document.getElementById('claseDocTestigo2').focus();
            return false;
        } else if (document.getElementById('claseDocTestigo2').value === document.getElementById('claseSinInformacion').value) {
            cambiarTab('tabs-4');
            getMensajeErrorParametro('nac', 'exprcn.error.testigo.clasedoc.sininformacion', 2);
            document.getElementById('claseDocTestigo2').focus();
            return false;
        } else if (document.getElementById('claseDocTestigo2').value === document.getElementById('claseSinTestigo').value) {
            cambiarTab('tabs-4');
            getMensajeErrorParametro('nac', 'exprcn.error.testigo.clasedoc.sintestigo', 2);
            document.getElementById('claseDocTestigo2').focus();
            return false;
        }
    }
    if (!document.getElementById('claseDocTestigo2').disabled
            && document.getElementById('claseDocTestigo2').value !== document.getElementById('claseSinInformacion').value
            && document.getElementById('claseDocTestigo2').value !== document.getElementById('claseSinTestigo').value) {
        if (document.getElementById('claseDocTestigo1').value === '') {
            cambiarTab('tabs-4');
            getMensajeErrorParametro('nac', 'exprcn.error.testigo.clasedoc', 1);
            document.getElementById('claseDocTestigo1').focus();
            return false;
        } else if (document.getElementById('claseDocTestigo1').value === document.getElementById('claseSinInformacion').value) {
            cambiarTab('tabs-4');
            getMensajeErrorParametro('nac', 'exprcn.error.testigo.clasedoc.sininformacion', 1);
            document.getElementById('claseDocTestigo1').focus();
            return false;
        } else if (document.getElementById('claseDocTestigo1').value === document.getElementById('claseSinTestigo').value) {
            cambiarTab('tabs-4');
            getMensajeErrorParametro('nac', 'exprcn.error.testigo.clasedoc.sintestigo', 1);
            document.getElementById('claseDocTestigo2').focus();
            return false;
        }
    }
    if (!document.getElementById('claseDocTestigo1').disabled
            && document.getElementById('claseDocTestigo1').value === '') {
        cambiarTab('tabs-4');
        getMensajeErrorParametro('nac', 'exprcn.error.testigo.clasedoc', 1);
        document.getElementById('claseDocTestigo1').focus();
        return false;
    } else if (!document.getElementById('claseDocTestigo1').disabled
            && document.getElementById('claseDocTestigo1').value !== document.getElementById('claseSinInformacion').value
            && document.getElementById('claseDocTestigo1').value !== document.getElementById('claseSinTestigo').value
            && document.getElementById('numDocTestigo1').value === '') {
        cambiarTab('tabs-4');
        getMensajeErrorParametro('nac', 'exprcn.error.testigo.numdoc', 1);
        document.getElementById('numDocTestigo1').focus();
        return false;
    }
    if (!document.getElementById('numDocTestigo1').readOnly
            && document.getElementById('numDocTestigo1').value !== '') {
        if (document.getElementById('apellido1Testigo1').value === '') {
            cambiarTab('tabs-4');
            getMensajeError('nac', 'exprcn.val.error.testigo1.apellido1');
            document.getElementById('apellido1Testigo1').focus();
            return false;
        } else if (document.getElementById('particula-sv').value !== '' && document.getElementById('apellido2Testigo1').value === ''
                && document.getElementById('particula-sv').value !== document.getElementById('particulaTestigo1').value) {
            getMensajeError('nac', 'exprcn.val.error.testigo1.apellido2');
            cambiarTab('tabs-4');
            document.getElementById('apellido2Testigo1').focus();
            return false;
        } else if (document.getElementById('nombre1Testigo1').value === '') {
            cambiarTab('tabs-4');
            getMensajeError('nac', 'exprcn.val.error.testigo1.nombre1');
            document.getElementById('nombre1Testigo1').focus();
            return false;
        }
    }
    if (!document.getElementById('claseDocTestigo2').disabled
            && document.getElementById('claseDocTestigo2').value === '') {
        cambiarTab('tabs-4');
        getMensajeErrorParametro('nac', 'exprcn.error.testigo.clasedoc', 2);
        document.getElementById('claseDocTestigo2').focus();
        return false;
    } else if (!document.getElementById('claseDocTestigo2').disabled
            && document.getElementById('claseDocTestigo2').value !== document.getElementById('claseSinInformacion').value
            && document.getElementById('claseDocTestigo2').value !== document.getElementById('claseSinTestigo').value
            && document.getElementById('numDocTestigo2').value === '') {
        cambiarTab('tabs-4');
        getMensajeErrorParametro('nac', 'exprcn.error.testigo.numdoc', 2);
        document.getElementById('numDocTestigo2').focus();
        return false;
    }
    if (!document.getElementById('numDocTestigo2').readOnly
            && document.getElementById('numDocTestigo2').value !== '') {
        if (document.getElementById('apellido1Testigo2').value === '') {
            cambiarTab('tabs-4');
            getMensajeError('nac', 'exprcn.val.error.testigo2.apellido1');
            document.getElementById('apellido1Testigo2').focus();
            return false;
        } else if (document.getElementById('particula-sv').value !== '' && document.getElementById('apellido2Testigo2').value === ''
                && document.getElementById('particula-sv').value !== document.getElementById('particulaTestigo2').value) {
            getMensajeError('nac', 'exprcn.val.error.testigo2.apellido2');
            cambiarTab('tabs-4');
            document.getElementById('apellido2Testigo2').focus();
            return false;
        } else if (document.getElementById('nombre1Testigo2').value === '') {
            cambiarTab('tabs-4');
            getMensajeError('nac', 'exprcn.val.error.testigo2.nombre1');
            document.getElementById('nombre1Testigo2').focus();
            return false;
        }
    }
    //validar fecha de nacimiento del inscrito y de los padres
    if (document.getElementById('fechaNacimiento').value !== '' &&
            document.getElementById('fechaNacMadre').value !== '') {
        var fecNacIns = document.getElementById('fechaNacimiento').value.split("/");
        var fechaNacMadre = document.getElementById('fechaNacMadre').value.split("/");
        var edadPadresRCN =  document.getElementById('edadPadresRCN').value;
        //comparar el año
        if (Number(fecNacIns[2]) - Number(fechaNacMadre[2]) < Number(edadPadresRCN)) {
            cambiarTab('tabs-1');
            getMensajeError('nac', 'exprcn.val.error.padres.mayor');
            document.getElementById('fechaNacimiento').value = "";

            document.getElementById('fechaNacimiento').focus();
            return false;
        }
    }
    
    //validar fecha de nacimiento del inscrito y de los padres
    if (document.getElementById('fechaNacimiento').value !== '' && 
            document.getElementById('fechaNacPadre').value !== '') {
        var fecNacIns = document.getElementById('fechaNacimiento').value.split("/");
        var fechaNacPadre = document.getElementById('fechaNacPadre').value.split("/");
        var edadPadresRCN =  document.getElementById('edadPadresRCN').value;
        //comparar el año
        if (Number(fecNacIns[2]) - Number(fechaNacPadre[2]) < Number(edadPadresRCN)) {
            cambiarTab('tabs-1');
            getMensajeError('nac', 'exprcn.val.error.padres.mayor');
            document.getElementById('fechaNacimiento').value = "";
            document.getElementById('fechaNacimiento').focus();
            return false;
        }
    }

    // validar primera nacionalidad y segunda nacionalidad no seaniguales
    if (!document.getElementById('paisPrimeraNacionalidadMadre').disabled && document.getElementById('paisPrimeraNacionalidadMadre').value !== "") {
        if (document.getElementById('paisPrimeraNacionalidadMadre').value === document.getElementById('paisSegundaNacionalidadMadre').value) {
            getMensajeError('nac', 'rrcn.val.error.nacionalidad.igual.madre');
            return false;
        }
    }
    if (!document.getElementById('paisPrimeraNacionalidadPadre').disabled && document.getElementById('paisPrimeraNacionalidadPadre').value !== "") {
        if (document.getElementById('paisPrimeraNacionalidadPadre').value === document.getElementById('paisSegundaNacionalidadPadre').value) {
            getMensajeError('nac', 'rrcn.val.error.nacionalidad.igual.padre');
            return false;
        }
    }

    //descripcion motivos
    var $eles = $(":input[name^='descrMotivo']");
    var DOMeles = $eles.get();
    if (DOMeles !== null) {
        for (var j = 0; j < DOMeles.length; j++) {
            if (DOMeles[j].value === '') {
                cambiarTab('tabs-5');
                cambiarSubTab('subtabs-2');
                document.getElementById(DOMeles[j].name).focus();
                getMensajeErrorParametro('', 'notas.alert.descripcion', document.getElementById('txt'.concat(DOMeles[j].name)).value);
                return false;
            }
        }
    }
    //notas obligatorias
    $eles = $(":input[name^='descrNotaObl']");
    DOMeles = $eles.get();
    if (DOMeles !== null) {
        for (j = 0; j < DOMeles.length; j++) {
            if (DOMeles[j].value === '') {
                cambiarTab('tabs-5');
                cambiarSubTab('subtabs-3');
                document.getElementById(DOMeles[j].name).focus();
                getMensajeErrorParametro('', 'notas.alert.descripcion', document.getElementById('txt'.concat(DOMeles[j].name)).value);
                return false;
            }
        }
    }
    //corrección notas
    var hayNotas = false;
    var i = 1;
    var seleccionado = 0;
    while (document.getElementById('nota'.concat(i)) !== null) {
        hayNotas = true;
        if (document.getElementById('nota'.concat(i)).checked) {
            seleccionado++;
            if (document.getElementById('descrNota'.concat(i)).value === '') {
                cambiarTab('tabs-5');
                cambiarSubTab('subtabs-4');
                document.getElementById('descrNota'.concat(i)).focus();
                getMensajeErrorParametro('', 'notas.alert.descripcion', document.getElementById('txtNota'.concat(i)).value);
                return false;
            }
        }
        i++;
    }
    if (hayNotas && seleccionado <= 0) {
        cambiarTab('tabs-5');
        getMensajeError('', 'notas.alert.seleccionar');
        return false;
    }
    if (document.getElementById('nombreFuncionarioAutoriza').value === '') {
        document.getElementById('nombreFuncionarioAutoriza').readOnly = false;
        getMensajeError('nac', 'exprcn.val.error.autoriza.funcionario');
        document.getElementById('nombreFuncionarioAutoriza').focus();
        return false;
    }
    if (document.getElementById('reconfirmar').value !== '') {
        if (document.getElementById('reconfirmar').value === 'S') {
            var nombre = document.getElementById('apellido1Nacimiento').value.replace("'", "\'") + ' '
                    + document.getElementById('apellido2Nacimiento').value.replace("'", "\'") + ' '
                    + document.getElementById('nombre1Nacimiento').value.replace("'", "\'") + ' '
                    + document.getElementById('nombre2Nacimiento').value.replace("'", "\'");
            var reconfirmar = document.getElementById('msgReconfirmar').value;
            reconfirmar = reconfirmar.replace('{0}', nombre);
            reconfirmar = reconfirmar.replace('{1}', document.getElementById('numDocNacimiento').value);
            reconfirmar = reconfirmar.replace('{2}', document.getElementById('fechaNacimiento').value);
            c = confirm(reconfirmar);
            if (!c) {
                cambiarTab('tabs-1');
                $('input[type=text]').attr('disabled', 'disabled');
                $('input[type=checkbox]').attr('disabled', 'disabled');
                $('select').attr('disabled', 'disabled');
                document.getElementById('apellido1Nacimiento').disabled = false;
                document.getElementById('apellido1Nacimiento').readOnly = false;
                document.getElementById('apellido2Nacimiento').disabled = false;
                document.getElementById('apellido2Nacimiento').readOnly = false;
                document.getElementById('nombre1Nacimiento').disabled = false;
                document.getElementById('nombre1Nacimiento').readOnly = false;
                document.getElementById('nombre2Nacimiento').disabled = false;
                document.getElementById('nombre2Nacimiento').readOnly = false;
                document.getElementById('numDocNacimiento').disabled = false;
                document.getElementById('numDocNacimiento').readOnly = false;
                document.getElementById('particulaNacimiento').disabled = false;
                document.getElementById('apellido1NacimientoH').value = document.getElementById('apellido1Nacimiento').value;
                document.getElementById('apellido2NacimientoH').value = document.getElementById('apellido2Nacimiento').value;
                document.getElementById('nombre1NacimientoH').value = document.getElementById('nombre1Nacimiento').value;
                document.getElementById('nombre2NacimientoH').value = document.getElementById('nombre2Nacimiento').value;
                document.getElementById('numDocNacimientoH').value = document.getElementById('numDocNacimiento').value;
                document.getElementById('particulaNacimientoH').value = document.getElementById('particulaNacimiento').value;
                document.getElementById('reconfirmar').value = 'N';
                return false;
            }
        } else {
            if (document.getElementById('apellido1NacimientoH').value !== document.getElementById('apellido1Nacimiento').value ||
                    document.getElementById('apellido2NacimientoH').value !== document.getElementById('apellido2Nacimiento').value ||
                    document.getElementById('nombre1NacimientoH').value !== document.getElementById('nombre1Nacimiento').value ||
                    document.getElementById('nombre2NacimientoH').value !== document.getElementById('nombre2Nacimiento').value ||
                    document.getElementById('numDocNacimientoH').value !== document.getElementById('numDocNacimiento').value ||
                    document.getElementById('particulaNacimientoH').value !== document.getElementById('particulaNacimiento').value) {
                alert(document.getElementById('msgReiniciar').value);
                document.forms['frmexprcn'].action = 'validarexpedirrcn.jsp?modulo=' + document.getElementById('modulo').value + '&item=' + document.getElementById('item').value;
            } else {
                $('input[type=text]').attr('disabled', false);
                $('input[type=checkbox]').attr('disabled', false);
                $('select').attr('disabled', false);
            }
        }
    }
    $('input[type=text]').attr('disabled', false);
    $('input[type=checkbox]').attr('disabled', false);
    $('select').attr('disabled', false);


    if(sessionStorage.getItem("validarVigencia") === "continuarG"){
        sessionStorage.setItem("validarVigencia","grabar");
    }
    return true;
}

/**
 * Modificado: Deshabilitar el campo de primera nacionalidad de
 * la madre  cuando el tipo de documento sea CC o TI que indica que 
 * tiene nacionalidad colombiana 
 * 
 * Leonardo Herrera Rojas - 05-11-2019
 * 
 * @returns {undefined}
 */
function habilitarNacionalidadMadre(habilitado) {
   if (document.getElementById("claseDocMadre").value !== 'CC' && document.getElementById("claseDocMadre").value !== 'TI') {
        document.getElementById("paisPrimeraNacionalidadMadre").disabled = '';
        document.getElementById("paisSegundaNacionalidadMadre").disabled = '';
        document.getElementById("paisPrimeraNacionalidadMadre").setAttribute("onchange", "validarNacionalidadMadre()");
        document.getElementById("paisPrimeraNacionalidadMadre").selectedIndex = 0;
    } else {
        document.getElementById("paisPrimeraNacionalidadMadre").disabled = 'disabled';

    }
}


/***
 * Presentar el componente para el cambio de apellido del 
 * inscrito si el indicador se encuentra habilitado
 * 
 * Leonardo Herrera Rojas   01-10-2019
 * 
/**
 * Modificado: Deshabilitar el campo de primera nacionalidad del
 * padre cuando el tipo de documento sea CC o TI que indica que 
 * tiene nacionalidad colombiana 
 * 
 * Leonardo Herrera Rojas - 05-11-2019
 */

function validarCambiarApellidosInscrito(indicador) {
    if ((document.getElementById('claseDocPadre').value !== ""
            && document.getElementById('apellido1Padre').value !== ""
            && document.getElementById('apellido1Madre').value !== ""
            && ((document.getElementById('claseDocPadre').value !== document.getElementById('claseSinInformacion').value
                    && document.getElementById('numDocPadre').value !== '')
                    || (document.getElementById('claseDocPadre').value == document.getElementById('claseSinInformacion').value))
            ) && (document.getElementById('claseDocMadre').value !== ""
            && ((document.getElementById('claseDocMadre').value !== document.getElementById('claseSinInformacion').value
                    && document.getElementById('numDocMadre').value !== '')
                    || (document.getElementById('claseDocMadre').value == document.getElementById('claseSinInformacion').value))
            )) {
        if (indicador === '0') {

            document.getElementById('cambiarApellidoIns').style.display = "";
        } else {
            if (document.getElementById('sexoMadre').value === document.getElementById('sexoPadre').value
                    && document.getElementById('sexoPadre').value !== "") {
                document.getElementById('cambiarApellidoIns').style.display = "";
            } else {
                document.getElementById('cambiarApellidoIns').style.display = "none";
            }
        }
    } else {
        document.getElementById('cambiarApellidoIns').style.display = "none";
    }
}

/***
 * Intercambiar los apellidos del inscrito
 * 
 * Leonardo Herrera Rojas   01-10-2019
 * 
 */
function cambiarApellidosInscrito() {
    if (document.getElementById('apellido1Nacimiento').value === '') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.error.inscrito.apellido1');
        document.getElementById('apellido1Nacimiento').focus();
        return false;
    }
    
    if (document.getElementById('apellido2Nacimiento').value === '') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.error.inscrito.apellido2');
        document.getElementById('apellido2Nacimiento').focus();
        return false;
    }
    
    var ape = document.getElementById('apellido1Nacimiento').value;
    document.getElementById('apellido1Nacimiento').value = document.getElementById('apellido2Nacimiento').value;
    document.getElementById('apellido2Nacimiento').value = ape;
}

function habilitarNacionalidadPadre(habilitdo) {
    if (document.getElementById("claseDocPadre").value !== 'CC' && document.getElementById("claseDocPadre").value !== 'TI') {
        document.getElementById("paisPrimeraNacionalidadPadre").disabled = '';
        document.getElementById("paisSegundaNacionalidadPadre").disabled = '';
        document.getElementById("paisPrimeraNacionalidadPadre").setAttribute("onchange", "validarNacionalidadPadre()");
        document.getElementById("paisPrimeraNacionalidadPadre").selectedIndex = 0;
    } else {
        document.getElementById("paisPrimeraNacionalidadPadre").disabled = 'disabled'
       // document.getElementById("paisSegundaNacionalidadMadre").setAttribute("onchange", " validarNacionalidadMadre()");
    }
}

function validarNacionalidadMadre() {
    if (!document.getElementById('paisPrimeraNacionalidadMadre').disabled && document.getElementById('paisPrimeraNacionalidadMadre').value !== "") {
        if (document.getElementById('paisPrimeraNacionalidadMadre').value === document.getElementById('paisSegundaNacionalidadMadre').value) {
            getMensajeError('nac', 'rrcn.val.error.nacionalidad.igual.madre');
            return false;
        }
    }
}

function validarNacionalidadPadre() {
    if (!document.getElementById('paisPrimeraNacionalidadPadre').disabled && document.getElementById('paisPrimeraNacionalidadPadre').value !== "") {
        if (document.getElementById('paisPrimeraNacionalidadPadre').value === document.getElementById('paisSegundaNacionalidadPadre').value) {
            getMensajeError('nac', 'rrcn.val.error.nacionalidad.igual.padre');
            return false;
        }
    }
}

function habilitarchangeselectnacionalidadpadres(habilitadopadre, habilitadomadre) {
    if (habilitadopadre) {
        document.getElementById("paisPrimeraNacionalidadPadre").setAttribute("onchange", "validarNacionalidadPadre()");
        document.getElementById("paisSegundaNacionalidadPadre").setAttribute("onchange", "validarNacionalidadPadre()");
    }
    if (habilitadomadre) {
        document.getElementById("paisPrimeraNacionalidadMadre").setAttribute("onchange", "validarNacionalidadMadre()");
        document.getElementById("paisSegundaNacionalidadMadre").setAttribute("onchange", " validarNacionalidadMadre()");
    }
}

function habilitarNacionalidadPadreMadreEnCargar() {
    if (document.getElementById("claseDocPadre").value !== 'CC' && document.getElementById("claseDocPadre").value !== 'TI') {
        document.getElementById("paisPrimeraNacionalidadPadre").disabled = '';
        document.getElementById("paisSegundaNacionalidadPadre").disabled = '';
        document.getElementById("paisPrimeraNacionalidadPadre").setAttribute("onchange", "validarNacionalidadPadre()");
    } else {
        document.getElementById("paisPrimeraNacionalidadPadre").disabled = 'disabled';
        document.getElementById("paisPrimeraNacionalidadPadre").value = "24400";
        document.getElementById('paisPrimeraNacionalidadPadreH').value = "24400";

        
    }
    if (document.getElementById("claseDocMadre").value !== 'CC' && document.getElementById("claseDocMadre").value !== 'TI') {
        document.getElementById("paisSegundaNacionalidadMadre").disabled = '';
        document.getElementById("paisPrimeraNacionalidadMadre").disabled = '';
        document.getElementById("paisSegundaNacionalidadMadre").setAttribute("onchange", " validarNacionalidadMadre()");
    } else {
        document.getElementById("paisPrimeraNacionalidadMadre").disabled = 'disabled';
        document.getElementById("paisPrimeraNacionalidadMadre").value = "24400";
        document.getElementById('paisPrimeraNacionalidadMadreH').value = "24400";

    }
}

/**
 * para Presentar al usuario el mensaje de confirmación de la aprobación 
 * de la vista previa antes de continuar con la grabación del registro 
 * 
 * Leonardo Herrera Rojas 22-10-2019
 * 
 */
function validarContinuarGrabacion() {

    var reconfirmar = document.getElementById('msgReconfirmarBorrador').value;

    var c = confirm(reconfirmar);
    if (c) {
        sessionStorage.setItem("validarVigencia", "continuarG");
        $('#reconfirmar').attr('value', "N");
        var vg = grabarReemplazoRCN();
        if (vg) {
            $('#continue').attr('disabled', true);
            $('#grabar').attr('disabled', false);
            $('#cont_grab').attr('disabled', true);
            $('input[type=text]').attr('disabled', true);
            $('textarea[type=text]').attr('disabled', true);
            $("input[type=checkbox]").attr("disabled", true);
            $('select').attr('disabled', true);
            $('#operacionRRCN').attr('value', "G");
            $('#reconfirmar').attr('value', "S");
        }
    }

}

/**
 * HU-41 Inicia
 * Funcion que valida si el inscrito es igual al declarante (Mismo documento,
 * nombres y apellidos). De ser iguales, limpia los campos de la pestaña 
 * de Declarante y lanza nota de advertencia.
 * 
 * @param docInscrito
 *        número de identificación del inscrito.
 * 
 * @param docDeclarante
 *        número de identificación del declarante.
 * 
 * Autor: Luis Ocampo
 * Fecha: 13/02/2023
 * 
 */
function validarInscritoDeclarante(docInscrito, docDeclarante) {
    var inscritoApellido1 = document.getElementById("apellido1Nacimiento").value;
    var inscritoApellido2 = document.getElementById("apellido2Nacimiento").value;
    var inscritoNombre1 = document.getElementById("nombre1Nacimiento").value;
    var inscritoNombre2 = document.getElementById("nombre2Nacimiento").value;

    var declaranteApellido1 = document.getElementById("apellido1Declarante").value;
    var declaranteApellido2 = document.getElementById("apellido2Declarante").value;
    var declaranteNombre1 = document.getElementById("nombre1Declarante").value;
    var declaranteNombre2 = document.getElementById("nombre2Declarante").value;

    //Se valida el numero de documento, los nombres y apellidos de inscrito y declarante
    if (docInscrito === docDeclarante && inscritoApellido1 === declaranteApellido1 && inscritoApellido2 === declaranteApellido2 &&
            inscritoNombre1 === declaranteNombre1 && inscritoNombre2 === declaranteNombre2) {
        document.getElementById('numDocDeclarante').value = "";
        document.getElementById('apellido1Declarante').value = "";
        document.getElementById('nombre1Declarante').value = "";
        document.getElementById('apellido2Declarante').value = "";
        document.getElementById('nombre2Declarante').value = "";
        mostrarNota('nac', 'exprcn.error.denunciante.igualinscrito');
        $('.mensaje-advertencia-hu51').slideUp();
        $('.mensaje-advertencia-contenido-hu51').html("");
    } 
}

function validarVigenciaDocInscrito(fechaNac, numDoc, claseDoc, item) {
    
    if (numDoc !== '') {
        $.ajax({
            type: "POST",
            dataType: "html",
            contentType: "application/x-www-form-urlencoded",
            ifModified: true,
            url: "validarnumdocimplicadorrcn",
            data: "claseDoc=" + claseDoc + "&numDoc=" + numDoc + "&item=" + item + "&validacionVigencia=1" + "&fechaNac=" + fechaNac,
            beforeSend: function (xhr) {
                var csrfToken = $("meta[name='_csrf']").attr("content");
                var csrfHeader = $("meta[name='_csrf_header']").attr("content");
                xhr.setRequestHeader(csrfHeader, csrfToken);
            },
            success: function (datos) {
                try {
                    var json = JSON.parse((datos.replace(/\r?\n|\r/g, "")));
                    let inscritoMayorEdad = null;
                    if(json.data.length > 1){
                        inscritoMayorEdad = json.data[6].v;
                    }else{
                        inscritoMayorEdad = json.data[0].v;
                    }
       
                    let validaVig = sessionStorage.getItem("validarVigencia");
                    if (inscritoMayorEdad >= 1 && (validaVig === null || (validaVig !=="grabar" && validaVig !=="inicia" && validarVig !=="continuarG") )) {
                        try {
                            //Valida que en la posicion (5) del diccionario exista el documento en ANI
                            if (json.data[5].v === "1") {
                                //Documento es vigente
                            } else {
                                //Documento NO vigente
                                getMensajeError('nac', 'exprcn.error.inscrito.noVigente');
                            }
                        } catch (err) {
                            //Documento NO vigente
                            getMensajeError('nac', 'exprcn.error.inscrito.noVigente');
                        }
                    }
                    sessionStorage.setItem("validarVigencia", "inicia");
                    if(validaVig ==="grabar"){
                        sessionStorage.clear();
                    }
                    
                } catch (err) {
                    //alert(datos);
                }
            },
            error: function (xhr) {
                redirigirLogin(xhr);
            }
        });
    }
}
// HU-41 FIN
/**
 * HU-51 Declarante Diferente al inscrito
 * Cristhian Pinillos Torres 09/03/2023
 * 
 * Funcion que valida si el documento de identidad del inscrito es igual al
 * documento de identidad del declarante. De ser iguales, agrega el atributo 
 * readonly a los inputs de la pestaña de Declarante.
 * 
 * Modificacion
 * Cristhian Pinillos Torres 14/01/2023
 * Se modifica para validar el documento de identidad del declarante y del inscrito
 * y tambien para validar los campos de apellos, nombres y particula del declarante y
 * del inscrito.
 * 
 * @param docInscrito
 *        número de identificación del inscrito.
 * 
 * @param docDeclarante
 *        número de identificación del declarante.
 * 
 */
function validarDocIdentidadDeclarante(docInscrito,docDeclarante){
    var inscritoApellido1 = document.getElementById("apellido1NacimientoH").value;
    var inscritoApellido2 = document.getElementById("apellido2NacimientoH").value;
    var inscritoNombre1 = document.getElementById("nombre1NacimientoH").value;
    var inscritoNombre2 = document.getElementById("nombre2NacimientoH").value;
    var inscritoParticula = document.getElementById("particulaNacimientoH").value;

    var declaranteApellido1 = document.getElementById("apellido1Declarante").value;
    var declaranteApellido2 = document.getElementById("apellido2Declarante").value;
    var declaranteNombre1 = document.getElementById("nombre1Declarante").value;
    var declaranteNombre2 = document.getElementById("nombre2Declarante").value;
    var declaranteParticula = document.getElementById("particulaDeclarante").value;
    
    //Primero valida el numero de documento y luego los campos
    if (docInscrito === docDeclarante) {
        mostrarNota('nac', 'rrcn.val.docIdentidadIgualDeclarante');
        document.getElementById('apellido1Declarante').setAttribute('readonly', 'readonly');
        document.getElementById('apellido2Declarante').setAttribute('readonly', 'readonly');
        document.getElementById('particulaDeclarante').setAttribute('disabled', 'disabled');
        document.getElementById('nombre1Declarante').setAttribute('readonly', 'readonly');
        document.getElementById('nombre2Declarante').setAttribute('readonly', 'readonly');
    } else if (inscritoApellido1 === declaranteApellido1 && inscritoApellido2 === declaranteApellido2 &&
               inscritoNombre1 === declaranteNombre1 && inscritoNombre2 === declaranteNombre2 && inscritoParticula === declaranteParticula) {

        mostrarNota('nac', 'rrcn.val.docIdentidadIgualDeclarante');
        document.getElementById('apellido1Declarante').setAttribute('readonly', 'readonly');
        document.getElementById('apellido2Declarante').setAttribute('readonly', 'readonly');
        document.getElementById('particulaDeclarante').setAttribute('disabled', 'disabled');
        document.getElementById('nombre1Declarante').setAttribute('readonly', 'readonly');
        document.getElementById('nombre2Declarante').setAttribute('readonly', 'readonly');
    } else {
        document.getElementById('apellido1Declarante').removeAttribute('readonly');
        document.getElementById('apellido2Declarante').removeAttribute('readonly');
        document.getElementById('particulaDeclarante').removeAttribute('disabled');
        document.getElementById('nombre1Declarante').removeAttribute('readonly');
        document.getElementById('nombre2Declarante').removeAttribute('readonly');
        $('.mensaje-advertencia-hu51').slideUp();
        $('.mensaje-advertencia-contenido-hu51').html("");
    }
}