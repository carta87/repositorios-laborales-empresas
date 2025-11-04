/** 
 * Archivo de validaciones a realizar sobre los formularios de expedir registro 
 * civil de nacimiento.
 * 
 * Modificado:  Se añade el método seleccionarNotas. Se modifican los métodos:
 *              cargarExpRCN, cambiarFiliacion, docAntecendenteOnChange para que
 *              invoquen el nuevo método.
 *              Se hacen correciones varias en el código.
 * Autor:       Jose Polo
 * Fecha:       23/02/2018
 * 
 * Modificado:  Se elimina el método inhabilitarCamposGrupo
 *              Se hacen correciones varias en el código.
 * Autor:       Jose Polo
 * Fecha:       19/02/2019
 * 
 */

/**
 * Carga la información necesaria a usar en el formulario de validación de 
 * expedición de un registro civil de nacimiento.
 * @param item número de identificación del formulario.
 * @param particula partícula a usar por defecto.
 * @param claseDocI clase de documento de identidad del inscrito a usar por defecto.
 * @param sexoI sexo del inscrito a usar por defecto.
 * @param claseDocP clase de documento de identidad del padre a usar por defecto.
 * @param claseDocM clase de documento de identidad de la madre a usar por defecto.
 * @param claseDocD clase de documento de identidad del denunciante a usar por defecto.
 * @param claseDocT1 clase de documento de identidad del testigo 1 a usar por defecto.
 * @param claseDocT2 clase de documento de identidad del testigo 2 a usar por defecto.
 * @param tipoDenunciante tipo de denunciante a usar por defecto.
 *  
 * Modificado:  Cargar por defecto la opción "SIN TESTIGOS" 
 * Autor:       Sergio Andrés Martínez Palacios
 * FAE:         SRCW_FAE006_Ajustar RC
 * Fecha:       07-07-2017
 * 
 *  
 * Modificado:  Creación de método inhabilitarCamposGrupo
 * Autor:       Sergio Andrés Martínez Palacios
 * FAE:         SRCW_FAE006_Ajustar RC
 * Fecha:       07-07-2017
 * 
 * Modificado:  Se añade un llamado ajax al servlet VerificarPerfilClinicasHospitalesServlet
 *              para realizar la verificacion del tipo de perfil.
 * Autor:       Jose Polo
 * Fecha:       19-02-2019
 * 
 */
function cargarValidarExpRCN(item, particula, claseDocI, sexoI,
        claseDocP, claseDocM, claseDocD, claseDocT1, claseDocT2, tipoDenunciante) {

    //Alimentar tipo documento testigo (SIN TESTIGO) cuando es nulo
    var claseDocT1Def;
    var claseDocT2Def;
    claseDocT1Def = claseDocT1 === '' ? 'ST' : claseDocT1;
    claseDocT2Def = claseDocT2 === '' ? 'ST' : claseDocT2;
    //Tipo denunciante
    document.getElementById('tipoDeclarante').value = tipoDenunciante;
    mostrarOcultarBloque('div-tipoDeclarante', tipoDenunciante === 'N' ? true : false);

    //Clase documentos
    cargarCmb(item,
            "claseDocNacimiento,claseDocPadre,claseDocMadre,claseDocDeclarante,claseDocTestigo1,claseDocTestigo2",
            claseDocI + "," + claseDocP + "," + claseDocM + "," + claseDocD + "," + claseDocT1Def + "," + claseDocT2Def);

    //bloques a mostrar
    getBloquesPresentar(item, 1, "camposMostrar");

    //partículas
    cargarParticulas("particulaNacimiento", particula, "div-particulaNacimiento");

    cargarSexo("sexo", sexoI, "div-sexo", 15);

    getValidaciones(item, "validacion", "VL-1", "validacion");

    mostrarBloque('camposMostrar', claseDocI);
    
    $.ajax({
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "verificarperfilclinicashospitales",
        data: "item=" + item,
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (respuesta) {
            if(respuesta){
                document.getElementById('tab-title-4').style.visibility = 'hidden';
            }
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
    
}

/**
 * Pone el valor automáticamente e inhabilita el selector de tipo de documento
 * antecedente cuando el grupo del usuario es 'FUNCIONARIOS CLINICAS HOSPITALES'
 * 
 * Modificado:  Se cambia el nombre del parametro recibido de grupo a item.
 *              Se añade un llamado ajax al servlet VerificarPerfilClinicasHospitalesServlet
 *              para realizar la verificacion del tipo de perfil.
 * Autor:       Jose Polo
 * Fecha:       19-02-2019
 * 
 * @param {type} item
 * @returns {undefined}
 */
function procesarDocumentoAntecedente(item) {

    $.ajax({
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "verificarperfilclinicashospitales",
        data: "item=" + item,
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content");
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (respuesta) {
            if (respuesta) {
                document.getElementById('tipoDocAntecedente').value = 'CN';
                document.getElementById('tipoDocAntecedenteH').value = 'CN';
                document.getElementById('tipoDocAntecedente').disabled = true;
            } else {
                document.getElementById('tipoDocAntecedente').disabled = false;
            }
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}
/**
 * Usar datos de padres como declarante 
 * @param {int} origen
 * @returns void
 */
function usarDatos(origen) {
    document.getElementById('tipoDeclarante').value = 'N';
    mostrarOcultarBloque('div-tipoDeclarante', true);
    if (origen === 1) {
        document.getElementById('claseDocDeclarante').value = document.getElementById('claseDocPadre').value;
        document.getElementById('numDocDeclarante').value = document.getElementById('numDocPadre').value;
    } else {
        document.getElementById('claseDocDeclarante').value = document.getElementById('claseDocMadre').value;
        document.getElementById('numDocDeclarante').value = document.getElementById('numDocMadre').value;
    }
}

/**
 * Función encargada de validar los campos obligatorios 
 * del formulario expnacimiento.jsp.
 * Leonardo Reyes - 2013-01-11.
 * 
 * Modificado:  incluir la validación de información de testigos 
 *              cuando el tipo de declarante es persona jurídica 
 * Autor:       Leonardo herrera Rojas
 * Fecha:       09-04-2015
 */
function validarExpedirRcn() {

    if ((document.getElementById('claseDocTestigo1').value !== 'SI' && document.getElementById('claseDocTestigo1').value !== 'ST' && document.getElementById('claseDocTestigo1').value !== ''
            || document.getElementById('claseDocTestigo2').value !== 'SI' && document.getElementById('claseDocTestigo2').value !== 'ST' && document.getElementById('claseDocTestigo2').value !== '')
            && document.getElementById('tipoDeclarante').value === 'J') {
        getMensajeErrorParametro('nac', 'exprcn.error.testigo.invalido', 1);
        cambiarTab('tabs-4');
        document.getElementById('claseDocTestigo1').focus();
        return false;
    }

    if (document.getElementById('validacion').value !== '') {
        try {
            var json = JSON.parse((document.getElementById('validacion').value.replace(/\r?\n|\r/g, '')));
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
 * Limpia los campos de texto del inscrito, a excepción de la clase de documento.
 */
function limpiarDatosInscrito() {
    document.getElementById('numDocNacimiento').value = '';
    document.getElementById('apellido1Nacimiento').value = '';
    document.getElementById('particulaNacimiento').value = 0;
    document.getElementById('apellido2Nacimiento').value = '';
    document.getElementById('nombre1Nacimiento').value = '';
    document.getElementById('nombre2Nacimiento').value = '';
    document.getElementById('fechaNacimiento').value = '';
    document.getElementById('sexo').value = '';
}

/**
 * Carga la información necesaria a usar en el formulario de validación de 
 * expedición de un registro civil de nacimiento.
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
 * @param sexoI
 *        sexo del inscrito a usar por defecto.
 * 
 * @param claseDocI
 *        clase de documento de identidad del inscrito a usar por defecto.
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
 * @param docAntecedente
 *        código del documento antecedente seleccionado por defecto.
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
 * @param nafsEditable
 *        indica si los campos de nombres son editables o no.
 * 
 * @param grupoSanguineo
 *        grupo sanguineo del inscrito.
 * 
 * @param factorRh
 *        factor rh del inscrito.
 * 
 * @param filiacion
 *        código de la filiación seleccionada por defecto.
 * 
 * @param declaranteJuridico
 *        código del declarante jurídico seleccionado por defecto.
 * 
 * @param reconocimientoPaterno
 *        indica si la expedición del documento tiene o no reconocimiento paterno.
 * 
 * @param imprimirBorrador
 *        indica si la carga del formulario es de impresión de borrador o no.
 * 
 * @param sinTestigo
 *        indica si el registro civil va sin testigos.
 * 
 * @param pNacionalidadME
 *        indica si la primera nacionalidad de la madre es editable.
 * 
 * @param pNacionalidadPE
 *        indica si la primera nacionalidad del padre es editable.
 *        
 * @param grupo
 *
 * @param generatedReport
 * 
 * Modificado:  Deshabilitar los datos del declarante cuando la identificación 
 *              sea igual a la de uno de los padres.
 * Autir:       Leonardo Herrera Rojas
 * Fecha:       11-04-2015
 *        
 * Modificado:  Deshabilita los datos de los testigo.
 * Autir:       Leonardo Reyes
 * Fecha:       2015-05-11
 * 
 * Modificado:  Se agrega nuevas validacion para identificar si el registro sera impreso en papel o firmado digital
 * y si tiene firmante a ruego.
 * Autor:       Leidy Rico
 * Fecha:       2017-01-19
 * 
 * Modificado: Para el componente PrimeraNacionalidad se asigna la variable pais 
 * en lugar de pNacionalidad para cumplir la FAE006
 * Autor:       Sergio Martínez
 * Fecha:       2017-07-07
 * 
 * Modificado: Se agrega al atributo onchange del componente paisNacimiento el
 * script para que el valor en el componente paisPrimeraNacionalidad sea el mismo,
 * para cumplir la observación sobre FAE006
 * Autor:       Sergio Martínez
 * Fecha:       2017-08-30
 * 
 * Modificado: Se agrega al atributo validarPrimerIngreso para validar si se ingresa
 * por primera vez al formulario, si es asi se coloca el valor del pais dentro del
 * campo primera nacionalidad en caso contrario se deja el valo que venga en pNacionalidad.
 * Autor:       Sergio Martínez
 * Fecha:       2017-08-30
 * 
 * Modificado:  Se añade un llamado ajax al servlet VerificarPerfilClinicasHospitalesServlet
 *              para realizar la verificacion del tipo de perfil.
 * Autor:       Jose Polo
 * Fecha:       19-02-2019
 * 
 */
function cargarExpRCN(grupo, item, partI, partM, partD, partT1, partT2, sexoI,
        claseDocI, claseDocP, claseDocM, claseDocD, claseDocT1, claseDocT2,
        docAntecedente, pNacionalidad, sNacionalidad,
        pNacionalidadM, sNacionalidadM, pNacionalidadP, sNacionalidadP,
        pais, depto, mpio, correg, nafsEditable,
        grupoSanguineo, factorRh, filiacion, declaranteJuridico, reconocimientoPaterno,
        imprimirBorrador, sinTestigo, pNacionalidadME, pNacionalidadPE, generatedReport) {

    if (!generatedReport) {
//        $("#tabTitleSix").addClass('disabled_ani');
        document.getElementById("tabTitleSix").className += " disabled_ani";
    } else {
        document.getElementById("tabTitleSix").className =
                document.getElementById("tabTitleSix").className.replace
                (/(?:^|\s)disabled_ani(?!\S)/g, '');

    }
    //localidad
    if (!imprimirBorrador) {
        getListadoPaises('Nacimiento', 24, pais, !nafsEditable);
        getListadoPaises('PrimeraNacionalidad', 21, pNacionalidad, false);
        if(document.getElementById('validarPrimerIngreso').value==='true'){
           getListadoPaises('PrimeraNacionalidad', 21, pais, false);
        }
        getListadoPaises('SegundaNacionalidad', 22, sNacionalidad, false);
        getListadoPaises('PrimeraNacionalidadMadre', 37, pNacionalidadM, !pNacionalidadME);
        getListadoPaises('SegundaNacionalidadMadre', 38, sNacionalidadM, !pNacionalidadME);
        getListadoPaises('PrimeraNacionalidadPadre', 45, pNacionalidadP, !pNacionalidadPE);
        getListadoPaises('SegundaNacionalidadPadre', 46, sNacionalidadP, !pNacionalidadPE);
        getListadoDepartamentoMpio('Nacimiento', 25, pais, depto, !nafsEditable, mpio);
        getListadoMunicipio('Nacimiento', 26, mpio, pais, depto, !nafsEditable);
    } else {
        getListadoPaises('Nacimiento', 24, pais, true);
        getListadoPaises('PrimeraNacionalidad', 21, pNacionalidad, true);
        if(document.getElementById('validarPrimerIngreso').value==='true'){
            getListadoPaises('PrimeraNacionalidad', 21, pais, true);
        }
        getListadoPaises('SegundaNacionalidad', 22, sNacionalidad, true);
        getListadoPaises('PrimeraNacionalidadMadre', 37, pNacionalidadM, true);
        getListadoPaises('SegundaNacionalidadMadre', 38, sNacionalidadM, true);
        getListadoPaises('PrimeraNacionalidadPadre', 45, pNacionalidadP, true);
        getListadoPaises('SegundaNacionalidadPadre', 46, sNacionalidadP, true);
        getListadoDepartamentoMpio('Nacimiento', 25, pais, depto, true, mpio);
        getListadoMunicipio('Nacimiento', 26, mpio, pais, depto, true);
    }

    //if (correg > 0) {
    if (!imprimirBorrador) {
        getListadoCorregimientos('Nacimiento', 27, correg, depto, mpio, !nafsEditable);
    } else {
        getListadoCorregimientos('Nacimiento', 27, correg, depto, mpio, true);
    }
    //}

    //testigos
    //if (document.getElementById('numDocTestigo1').value === '' && document.getElementById('numDocTestigo2').value === '') {
    //$( "#tabs" ).tabs( "option", "disabled", [ 3 ] );
    //}

    if (sinTestigo) {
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

    //Padres
    if (document.getElementById('numDocMadre').value === '' && document.getElementById('numDocPadre').value === '') {
//        if (document.getElementById('numDocTestigo1').value == '' && document.getElementById('numDocTestigo2').value == '') {
//            $( "#tabs" ).tabs( "option", "disabled", [ 1, 3 ] );
//        } else {
//            $( "#tabs" ).tabs( "option", "disabled", [ 1 ] );
//        }
    } else if (document.getElementById('numDocMadre').value === '') {
        //document.getElementById('div-madre').style.display = 'none';
    } else if (document.getElementById('numDocPadre').value === '') {
        //document.getElementById('div-padre').style.display = 'none';
    }

    //validación de formulario
    getValidaciones(item, "validacion", "VL-2", "validacion");
    habilitarDeshabilitarOfiAutoriza(item);

    //clases de documento
    var selected = claseDocI + "," + claseDocP + "," + claseDocM + "," + claseDocD + "," + claseDocT1 + "," + claseDocT2;
    var campos = "claseDocNacimiento,claseDocPadre,claseDocMadre,claseDocDeclarante,claseDocTestigo1,claseDocTestigo2";

    //Si se tienen las clases de documentos se montan, si no se buscan.
    if (document.getElementById("clasesDoc").value !== '') {
        poblarCmbClaseDoc('clasesDoc', campos, selected);
    } else {
        cargarCmb(item, campos, selected);
    }

    //particulas
    selected = partI + "," + partM + "," + partD + "," + partT1 + "," + partT2;
    campos = "particulaNacimiento,particulaMadre,particulaDeclarante,particulaTestigo1,particulaTestigo2";

    //Si se tienen las partículas se montan, si no se buscan.
    if (document.getElementById("particulas").value !== '') {
        poblarParticulas('particulas', campos, selected);
    } else {
        cargarParticulas(campos, selected, "div-particulaNacimiento");
    }

    //Documentos antecendentes
    document.getElementById('tipoDocAntecedente').value = docAntecedente;
    mostrarBloque('camposMostrar', docAntecedente);
    cargarNotas('listaNotas', 'numNotas', docAntecedente, 'table-notas');


    //tipo declarante
    if (document.getElementById("tipoDeclarante").value === 'J') {
        document.getElementById("div-juridico").style.display = "";
        document.getElementById("div-natural").style.display = "none";

        //Para cargar los declarantes juridicos.
        if (document.getElementById('denunciantes').value !== '') {
            poblarCmbGeneral('denunciantes', 'tipoDeclaranteJuridico', declaranteJuridico);
        } else {
            cargarCmbGeneral('tipoDeclaranteJuridico', 'getdeclarantesjuridicos', 'item=' + item);
        }
    } else {
        document.getElementById("div-juridico").style.display = "none";
        document.getElementById("div-natural").style.display = "";
    }

    //Grupos sanquineos
    poblarGruposSanguineos('grupoSang', 'grupoSanguineo', 'factorRH');

    document.getElementById('grupoSanguineo').value = grupoSanguineo;
    document.getElementById('factorRH').value = factorRh;

    procesarTipoFiliacion('filiacion', 'tipoFiliacion', filiacion);

    if (nafsEditable) {
        document.getElementById("apellido1Nacimiento").readOnly = false;
        document.getElementById("apellido2Nacimiento").readOnly = false;
        document.getElementById("nombre1Nacimiento").readOnly = false;
        document.getElementById("nombre2Nacimiento").readOnly = false;
        document.getElementById("particulaNacimiento").disabled = false;

        document.getElementById("fechaNacimiento").readOnly = false;
        document.getElementById("fechaNacimiento").disabled = false;
        document.getElementById("grupoSanguineo").disabled = false;
        document.getElementById("factorRH").disabled = false;

        if (imprimirBorrador) {
            cargarSexoDisabled("sexo", sexoI, "div-sexo", false, 15);
        } else {
            cargarSexoDisabled("sexo", sexoI, "div-sexo", true, 15);
        }

        document.getElementById('grabarParticula').checked = true;
    } else {
        if (document.getElementById('pedirParticula').value !== '') {
            document.getElementById('grabarParticula').disabled = false;
            document.getElementById('div-grabarParticula').style.display = "";

            if (document.getElementById('particulaInscrito').value !== '') {
                document.getElementById('div-particulaNacimiento').style.display = "";

                alert(document.getElementById('particulaInscrito').value);
                document.getElementById('grabarParticula').focus();
            } else if (document.getElementById('grabarParticulaH').value !== '') {
                document.getElementById('div-particulaNacimiento').style.display = "";
                document.getElementById('grabarParticula').checked = true;

                grabarParticulaInscrito();
            }
        } else if (document.getElementById('pedirParticula').value === '') {
            document.getElementById('grabarParticula').checked = true;
        }

        cargarSexoDisabled("sexo", sexoI, "div-sexo", false, 15);

        document.getElementById("particulaNacimiento").disabled = true;
        document.getElementById("fechaNacimiento").readOnly = true;
        document.getElementById("fechaNacimiento").disabled = true;
    }

    document.getElementById("reconocimientoPaterno").value = reconocimientoPaterno;
    reconocPaterno();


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
        $('textarea[type=text]').attr("disabled", "disabled");
        $("textarea[type=text]").attr('readOnly', 'readonly');
        $('textarea').attr('disabled', 'disabled');
        //$('select').attr('disabled', 'disabled');
    } else {
        validarApellidos();
    }

    if ((document.getElementById("claseDocMadreH").value === document.getElementById("claseDocDeclaranteH").value
            && document.getElementById("numDocMadre").value === document.getElementById("numDocDeclarante").value)
            || (document.getElementById("claseDocPadreH").value === document.getElementById("claseDocDeclaranteH").value
                    && document.getElementById("numDocPadre").value === document.getElementById("numDocDeclarante").value)) {
        document.getElementById("apellido1Declarante").readOnly = true;
        document.getElementById("apellido1Declarante").style.background = "#9FF";
        document.getElementById("apellido2Declarante").readOnly = true;
        document.getElementById("apellido2Declarante").style.background = "#9FF";
        document.getElementById("nombre1Declarante").readOnly = true;
        document.getElementById("nombre1Declarante").style.background = "#9FF";
        document.getElementById("nombre2Declarante").readOnly = true;
        document.getElementById("nombre2Declarante").style.background = "#9FF";
        document.getElementById("particulaDeclarante").disabled = true;
    }

    seleccionarNotas();

    $.ajax({
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "verificarperfilclinicashospitales",
        data: "item=" + item,
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content");
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (respuesta) {
            if (respuesta) {
                document.getElementById("tabTitleFour").readOnly = true;
                document.getElementById('tipoDocAntecedente').value = "CN";
                document.getElementById('tipoDocAntecedente').disabled = true;
                docAntecendenteOnChange("CN");
                mostrarBloque('camposMostrar', "CN");
            }
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

/**
 * Habilita o deshabilita el campo de ingreso para el nombre del funcionario 
 * ante quien se hace el reconocimiento paterno.
 */
function reconocPaterno() {
    if (document.getElementById('reconocimientoPaterno').value === '1') {
        document.getElementById('div-recpaterno-ob').style.display = "";
        document.getElementById('div-recpaterno-l').style.display = "";
        document.getElementById('div-recpaterno-i').style.display = "";

        var objOperacion = $("#operacion").attr('value');
        if ($.isEmptyObject(objOperacion)) {
            document.getElementById('nombreFuncionarioReconocimiento').disabled = false;
            $("#nombreFuncionarioReconocimiento").prop('disabled', false);
        } else {
            document.getElementById('nombreFuncionarioReconocimiento').disabled = true;
            $("#nombreFuncionarioReconocimiento").prop('disabled', true);
        }

    } else {
        document.getElementById('div-recpaterno-ob').style.display = "none";
        document.getElementById('div-recpaterno-l').style.display = "none";
        document.getElementById('div-recpaterno-i').style.display = "none";
        document.getElementById('nombreFuncionarioReconocimiento').value = "";
        document.getElementById('nombreFuncionarioReconocimiento').disabled = true;
    }
}

/**
 * Cuando el usuario seleccione el tipo de filiación legítimo se deshabilite 
 * la selección del reconocimiento paterno
 * 
 * Mofificado: Incluir validaciones para los tipos de filiación 
 * extramatrimonial con reconocimiento y sin reconocimiento 
 * Leonardo Herrera Rojas - 15-10-2017 
 * 
 * Autor:   Leonardo Herrera Rojas
 * Fecha:   10-04-2015
 */
function cambiarFiliacion() {
    if (document.getElementById('tipoFiliacion').value === "L" || document.getElementById('tipoFiliacion').value === "E") {
        document.getElementById('reconocimientoPaternoH').value = 0;
        document.getElementById('reconocimientoPaterno').value = "0";
        document.getElementById('reconocimientoPaterno').disabled = true;

        document.getElementById('div-recpaterno-ob').style.display = "none";
        document.getElementById('div-recpaterno-l').style.display = "none";
        document.getElementById('div-recpaterno-i').style.display = "none";
        document.getElementById('nombreFuncionarioReconocimiento').value = "";
        document.getElementById('nombreFuncionarioReconocimiento').disabled = true;
    } else if (document.getElementById('tipoFiliacion').value === "R") {
        document.getElementById('div-recpaterno-ob').style.display = "";
        document.getElementById('div-recpaterno-l').style.display = "";
        document.getElementById('div-recpaterno-i').style.display = "";
        document.getElementById('reconocimientoPaternoH').value = 1;
        document.getElementById('reconocimientoPaterno').value = "1";
        document.getElementById('reconocimientoPaterno').disabled = true;
        document.getElementById('nombreFuncionarioReconocimiento').value = "";
        document.getElementById('nombreFuncionarioReconocimiento').disabled = false;
    } else {
        document.getElementById('div-recpaterno-ob').style.display = "none";
        document.getElementById('div-recpaterno-l').style.display = "none";
        document.getElementById('div-recpaterno-i').style.display = "none";
        document.getElementById('reconocimientoPaternoH').value = "";
        document.getElementById('reconocimientoPaterno').value = "";
        document.getElementById('reconocimientoPaterno').disabled = false;
        document.getElementById('nombreFuncionarioReconocimiento').value = "";
        document.getElementById('nombreFuncionarioReconocimiento').disabled = true;
    }
    for (i = 0; i < 50; i++) {
        if (document.getElementById('nota' + i)) {
            document.getElementById('nota' + i).disabled = false;
            document.getElementById('nota' + i).checked = false;
            document.getElementById('notaDescripcion' + i).value = '';
        }
    }
    seleccionarNotas();
}

/**
 * Habilita o deshabilita el combo de selección de la partícula y el segundo 
 * apellido del inscrito.
 */
function grabarParticulaInscrito() {
    if (document.getElementById('grabarParticula').checked) {
        document.getElementById('div-particulaNacimiento').style.display = "";
        $('#apellido2Nacimiento').attr('readonly', true);
    } else {
        document.getElementById('div-particulaNacimiento').style.display = "none";
        $('#apellido2Nacimiento').attr('readonly', false);
    }
}

/**
 * Función encargada de validar los elementos del formulario de grabar expedir rcn.
 * Modificado:  Igualar la información del declarante con la del padre o madre, en 
 *              caso de que la identificación sea igual a la de uno de los padres 
 * Fecha:       11-04-2015
 * Autor:       Leonardo Herrera Rojas
 * 
 * Modificado:  validar la consistencia de los apellidos del inscrito frente a 
 *              los apellidos de los padres
 * Fecha:       16-04-2015
 * 
 * <p>
 * Modificación:
 * <ul>
 * <li>Se cargan los datos de la segunda nacionalidad de los padres.</li>
 * </ul>
 * 2018-03-07<br>
 * José Polo.
 * </p>
 * 
 */
function validarGrabarExpedirRcn() {
    /**
     * Validación de los campos obligatorios.
     */
    if (document.getElementById('apellido1Nacimiento').value === '') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.error.inscrito.apellido1');
        //document.getElementById('apellido1Nacimiento').readOnly = false;
        document.getElementById('apellido1Nacimiento').focus();
        return false;
    } else if (document.getElementById('particula-sv').value !== ''
            && document.getElementById('particulaNacimiento').value !== ''
            && document.getElementById('particula-sv').value !== document.getElementById('particulaNacimiento').value
            && document.getElementById('apellido2Nacimiento').value === '') {
        getMensajeError('nac', 'exprcn.error.inscrito.apellido2');
        cambiarTab('tabs-1');
        //document.getElementById('apellido2Nacimiento').readOnly = false;
        document.getElementById('apellido2Nacimiento').focus();
        return false;
    } else if (document.getElementById('nombre1Nacimiento').value === '') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.error.inscrito.nombre1');
        document.getElementById('nombre1Nacimiento').focus();
        return false;
    } else if (document.getElementById('sexo').value === '') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.error.inscrito.sexo');
        document.getElementById('sexo').focus();
        return false;
    } else if (document.getElementById('fechaNacimiento').value === '') {
        getMensajeError('nac', 'exprcn.error.inscrito.fchnacimiento');
        cambiarTab('tabs-1');
        document.getElementById('fechaNacimiento').focus();
        return false;
    } else if (document.getElementById('fechaNacimiento').value !== ''
            && valFechaMayorA(document.getElementById('fechaNacimiento').value, document.getElementById('fechaInscripcion').value)) {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.val.error.nacimientomayor');
        document.getElementById('fechaNacimiento').focus();
        return false;
    } else if (document.getElementById('fechaNacimiento').value === document.getElementById('fechaInscripcion').value
            && !validarHoraMenorIgualA(document.getElementById('horaNacimiento').value, document.getElementById('horaActual').value)) {
        cambiarTab('tabs-1');
        var mensaje = document.getElementById('msgHora').value.replace('{0}', document.getElementById('horaActual').value);
        alert(mensaje.replace('\n', ''));
        document.getElementById('horaNacimiento').focus();
        return false;
    } else if (document.getElementById('grupoSanguineo').value === '') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.val.error.gruposang');
        document.getElementById('grupoSanguineo').focus();
        return false;
    } else if (document.getElementById('factorRH').value === '-1') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.val.error.fatorrh');
        document.getElementById('factorRH').focus();
        return false;
    } else if (!document.getElementById('tipoFiliacion').disabled && document.getElementById('tipoFiliacion').value === '') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.val.error.tipoFiliacion');
        document.getElementById('tipoFiliacion').focus();
        return false;
    } else if (document.getElementById('paisNacimiento').value === '') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.val.error.paisnacimiento');
        document.getElementById('paisNacimiento').focus();
        return false;
    } else if (document.getElementById('departamentoNacimiento').value === '') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.val.error.deptonacimiento');
        document.getElementById('departamentoNacimiento').focus();
        return false;
    } else if (document.getElementById('municipioNacimiento').value === '') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.val.error.mpionacimiento');
        document.getElementById('municipioNacimiento').focus();
        return false;
    } else if (!document.getElementById('tipoDocAntecedente').disabled && document.getElementById('tipoDocAntecedente').value === '') {
        cambiarTab('tabs-1');
        getMensajeError('nac', 'exprcn.val.error.docAntecedente');
        document.getElementById('tipoDocAntecedente').focus();
        return false;
    }
    if (document.getElementById('numDocMadre').value !== '' || document.getElementById('apellido1Madre').value !== ''
            || document.getElementById('nombre1Madre').value !== '' || document.getElementById('paisPrimeraNacionalidadMadre').value !== '') {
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
        } else if (!document.getElementById('paisPrimeraNacionalidadMadre').disabled && document.getElementById('paisPrimeraNacionalidadMadre').value === '') {
            cambiarTab('tabs-2');
            getMensajeError('nac', 'exprcn.val.error.primeraNacionalidad');
            document.getElementById('paisPrimeraNacionalidadMadre').focus();
            return false;
        }
    }
    if (document.getElementById('numDocPadre').value !== '' || document.getElementById('apellido1Padre').value !== ''
            || document.getElementById('nombre1Padre').value !== '' || document.getElementById('paisPrimeraNacionalidadPadre').value !== '') {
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
        } else if (!document.getElementById('paisPrimeraNacionalidadPadre').disabled && document.getElementById('paisPrimeraNacionalidadPadre').value === '') {
            cambiarTab('tabs-2');
            getMensajeError('nac', 'exprcn.val.error.primeraNacionalidad');
            document.getElementById('paisPrimeraNacionalidadPadre').focus();
            return false;
        }
    }
    document.getElementById('paisPrimeraNacionalidadMadreH').value = document.getElementById('paisPrimeraNacionalidadMadre').value;
    document.getElementById('paisSegundaNacionalidadMadreH').value = document.getElementById('paisSegundaNacionalidadMadre').value;
    document.getElementById('paisPrimeraNacionalidadPadreH').value = document.getElementById('paisPrimeraNacionalidadPadre').value;
    document.getElementById('paisSegundaNacionalidadPadreH').value = document.getElementById('paisSegundaNacionalidadPadre').value;

    if (document.getElementById('tipoDeclarante').value === 'N') {
        if (document.getElementById("claseDocMadreH").value === document.getElementById("claseDocDeclaranteH").value
                && document.getElementById("numDocMadre").value === document.getElementById("numDocDeclarante").value) {
            document.getElementById("apellido1Declarante").value = document.getElementById('apellido1Madre').value;
            document.getElementById("apellido2Declarante").value = document.getElementById('apellido2Madre').value;
            document.getElementById("nombre1Declarante").value = document.getElementById('nombre1Madre').value;
            document.getElementById("nombre2Declarante").value = document.getElementById('nombre2Madre').value;
            document.getElementById("particulaDeclarante").value = document.getElementById('particulaMadre').value;
        }
        if (document.getElementById("claseDocPadreH").value === document.getElementById("claseDocDeclaranteH").value
                && document.getElementById("numDocPadre").value === document.getElementById("numDocDeclarante").value) {
            document.getElementById("apellido1Declarante").value = document.getElementById('apellido1Padre').value;
            document.getElementById("apellido2Declarante").value = document.getElementById('apellido2Padre').value;
            document.getElementById("nombre1Declarante").value = document.getElementById('nombre1Padre').value;
            document.getElementById("nombre2Declarante").value = document.getElementById('nombre2Padre').value;
            document.getElementById("particulaDeclarante").value = 0;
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
    } else if (document.getElementById('tipoDeclaranteJuridico').value === '') {
        cambiarTab('tabs-3');
        getMensajeError('nac', 'exprcn.val.error.denunciante.juridico');
        document.getElementById('tipoDeclaranteJuridico').focus();
        return false;
    }

    if (document.getElementById("validacion").value !== '') {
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

    if (document.getElementById('reconocimientoPaterno').value === '') {
        getMensajeError('nac', 'exprcn.val.error.reconocimientoPaterno');
        document.getElementById('reconocimientoPaterno').focus();
        return false;
    } else if (document.getElementById('nombreFuncionarioAutoriza').value === '') {
        getMensajeError('nac', 'exprcn.val.error.autoriza.funcionario');
        document.getElementById('nombreFuncionarioAutoriza').focus();
        return false;
    }

    if (document.getElementById('reconocimientoPaterno').value === '0') {
        document.getElementById('nombreFuncionarioReconocimiento').value = '';
    }

    if (document.getElementById("reconfirmar").value === 'S') {
        if (document.getElementById('msgReconfirmar').value !== '') {
            var nombre = document.getElementById("apellido1Nacimiento").value.replace("'", "\'") + ' '
                    + document.getElementById("apellido2Nacimiento").value.replace("'", "\'") + ' '
                    + document.getElementById("nombre1Nacimiento").value.replace("'", "\'") + ' '
                    + document.getElementById("nombre2Nacimiento").value.replace("'", "\'");

            var idF = document.getElementById("claseDocNacimiento").options[document.getElementById("claseDocNacimiento").selectedIndex].innerHTML
                    + ' ' + document.getElementById("numDocNacimiento").value;

            var reconfirmar = document.getElementById('msgReconfirmar').value;
            reconfirmar = reconfirmar.replace("{0}", nombre);
            reconfirmar = reconfirmar.replace("{1}", idF);
            reconfirmar = reconfirmar.replace("{2}", document.getElementById('fechaNacimiento').value);
            $('#reconfirmar').attr('value', "N");
            return confirm(reconfirmar);

        }
    } else if (document.getElementById("reconfirmar").value === 'N') {
        $('input[type=text]').attr('disabled', false);
        $("input[type=checkbox]").attr("disabled", false);
        $('textarea[type=text]').attr('disabled', false);
        $('textarea').attr('disabled', false);
        $('select').attr('disabled', false);
        // }
    } else {
        validarApellidos();
    }
    document.getElementById("particulaDeclarante").disabled = false;

    for (i = 0; i < 50; i++) {
        if (document.getElementById('nota' + i) !== null) {
            document.getElementById('nota' + i).disabled = false;
        }
    }


    return true;
}

/**
 * Encargada de ejecutar las operaciones requeridas al cambiar el documento 
 * antecedente del registro civil.
 * 
 * Leonardo Reyes - 2015-05-07.
 * 
 * @param valor
 *        documento antecedente seleccionado.
 */
function docAntecendenteOnChange(valor) {
    mostrarBloque('camposMostrar', valor);
    cargarNotas('listaNotas', 'numNotas', valor, 'table-notas');

    if (document.getElementById('docAntEGF').value !== '') {
        var habilitar = false;

        if (valor !== document.getElementById('docAntEGF').value) {
            habilitar = true;
        }

        document.getElementById('grupoSanguineo').disabled = valor !== '' ? false : true;
        document.getElementById('factorRH').disabled = valor !== '' ? false : true;
        document.getElementById('grupoSanguineo').readOnly = valor !== '' ? false : true;
        document.getElementById('factorRH').readOnly = valor !== '' ? false : true;

        habilitar = valor !== '' ? habilitar : false;

        document.getElementById('particulaNacimiento').disabled = !habilitar;
        document.getElementById('sexo').disabled = !habilitar;
        document.getElementById('paisPrimeraNacionalidad').disabled = !habilitar;
        document.getElementById('paisNacimiento').disabled = !habilitar;
        document.getElementById('departamentoNacimiento').disabled = !habilitar;
        document.getElementById('municipioNacimiento').disabled = !habilitar;
        document.getElementById('corregimientoNacimiento').disabled = !habilitar;
        document.getElementById('fechaNacimiento').disabled = !habilitar;

        document.getElementById('nombre1Nacimiento').readOnly = !habilitar;
        document.getElementById('nombre2Nacimiento').readOnly = !habilitar;
        document.getElementById('apellido1Nacimiento').readOnly = !habilitar;
        document.getElementById('apellido2Nacimiento').readOnly = !habilitar;
        document.getElementById('fechaNacimiento').readOnly = !habilitar;
    }
    seleccionarNotas();
}

/**
 * Selecciona una nota en la pestaña Notas de acuerdo al tipo de filiación
 * seleccionado.
 * 232 = Extramatrimonial Reconocido E
 * 233 = Extramatrimonial No Reconocido R
 * @returns void
 */
function seleccionarNotas() {
    var tipoFiliacion = document.getElementById('tipoFiliacion').value;
    for (i = 0; i < 50; i++) {
        if (document.getElementById('nota' + i)) {
            if (document.getElementById('nota' + i).value === "232") {
                document.getElementById('notaDescripcion' + i).value = 'FOLIO';
                document.getElementById('notaDescripcion' + i).setAttribute('readonly', 'readonly');
                document.getElementById('nota' + i).setAttribute('onclick', 'handleClickLibroVarios(this)');
                if (tipoFiliacion === 'R') {
                    if (document.getElementById('clickLibroVarios').value === 'true' ||
                            document.getElementById('clickLibroVarios').value === '') {
                        document.getElementById('nota' + i).checked = true;
                        document.getElementById('clickLibroVarios').value = 'true';
                    } else {
                        document.getElementById('nota' + i).checked = false;
                    }
                }
            }
            if (tipoFiliacion === 'E') {
                if (document.getElementById('nota' + i).value === "233") {
                    document.getElementById('nota' + i).checked = true;
                    document.getElementById('nota' + i).disabled = true;
                }
            }
        }
    }
}

/**
 * Función encargada de cambiar el valor del campo oculto clickLibroVarios usado
 * para verificar si debe o no marcarse la casilla de libro de varios.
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
 * Valida si los apellidos del inscrito corresponden a los apellidos de los padres.
 * 
 * Leonardo Reyes - 2015-05-25.
 */
function validarApellidos() {
    var validar = '';

    var objOperacion = $("#operacion").attr('value');
    if ($.isEmptyObject(objOperacion)) {
        if (document.getElementById('apellido1Padre').value !== "" && document.getElementById('apellido1Madre').value === "") {
            validar = 'P';
        } else if (document.getElementById('apellido1Padre').value === "" && document.getElementById('apellido1Madre').value !== "") {
            validar = 'M';
        }

        if (document.getElementById('apellido1Padre').value !== "" && document.getElementById('apellido1Madre').value !== "") {
            if (document.getElementById('apellido1Padre').value.toUpperCase() !== document.getElementById('apellido1Nacimiento').value.toUpperCase()
                    || document.getElementById('apellido1Madre').value.toUpperCase() !== document.getElementById('apellido2Nacimiento').value.toUpperCase()) {
                alert(document.getElementById("msgAPI").value);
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
}

/**
 * Habilita operacion de Guardar RCN
 * @param {type} sizeNota
 * @returns {undefined}
 */
function validarContinuarGrabacion(sizeNota) {
    
    var reconfirmar = document.getElementById('msgReconfirmarBorrador').value;

    if (isLogitudPermitidaNota('rcn', sizeNota)) {
        var c = confirm(reconfirmar);
        if (c) {
            $('#reconfirmar').attr('value', "S");
            var vg = validarGrabarExpedirRcn();
            if (vg) {
                $('#continue').attr('disabled', true);
                $('#guardar').attr('disabled', false);
                $('#cont_grab').attr('disabled', true);
                $('input[type=text]').attr('disabled', true);
                $('textarea[type=text]').attr('disabled', true);
                $("input[type=checkbox]").attr("disabled", true);
                $('select').attr('disabled', true);
                $('#operacion').attr('value', "G");
                document.getElementById("descDocAntecedente").style.background = "#9FF";
            }
        }

    } else {
        var num = numCaracteresExcedente('rcn', sizeNota);
        getMensajeErrorParametro('', 'comunes.exceso.notas', num);

    }
}

/**
 * identificar si el registro debe llevar acta complementaria y presentar 
 * mensaje de advertencia al usuario
 * 
 * Leonardo Herrera Rojas  27-01-2017
 * 
 * Modificado: No mostrar la opción de guardar acta complementaria durante 
 * la expedición del registro
 * Leonardo Herrera Rojas  20-10-2017
 * 
 * @returns {Boolean}
 */
function validarActaComplementaria() {
    document.getElementById('grabarActaComplementaria').value = "0";
    return true;

    /*if (document.getElementById('tipoFiliacion').value === "E") {
     if (confirm("Debe generar el Acta Complementaria del Registro para efectuar la Impresi\xF3n de Borrador. \n\xBFDesea ir a esta opci\xF3n ahora?")) {
     document.getElementById('grabarActaComplementaria').value = "1";
     //document.location = 'actaComplementaria.xhtml';
     return true;
     } else {
     document.location = 'index.jsp';
     return false;
     }
     
     } else {
     document.getElementById('grabarActaComplementaria').value = "0";
     return true;
     }*/
}