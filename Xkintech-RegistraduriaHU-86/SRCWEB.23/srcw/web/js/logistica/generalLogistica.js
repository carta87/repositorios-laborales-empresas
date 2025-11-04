/* 
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 * Carga en un formulario las clases de documentos asociadas a uno o más implicados.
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
 * @param item identificador del formulario en el menú.
 * @param campos listado de campos de los implicados en el formulario.
 * @param valSelected valor seleccionado por defecto en cada campo.
 * 
 * Leonardo Reyes - 2013-04-26.
 */
function cargarCmb(item, campos, valSelected) {
    $.ajax({
        async: false,
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "getclasesdocformulario",
        data: "item=" + item + "&campos=" + campos,
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            
            var camposArray = campos.split(",");
            var i;

            for (i in camposArray) {
                
                if (document.getElementById("img-" + camposArray[i]) != null) {
                    document.getElementById("img-" + camposArray[i]).style.display = "";

                    if (document.getElementById("div-" + camposArray[i]) != null) {
                        document.getElementById("div-" + camposArray[i]).style.display = "none";
                    }
                }
            }
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (datos) {
            var claseDoc;
            var elementos;
            var select;
            var newOption;
            var seleccionado = valSelected.split(",");
            var camposArray = campos.split(",");

            var json = JSON.parse((datos.replace(/\r?\n|\r/g, "")));
            
            for (claseDoc in json.clasedoc) {
                select = document.getElementById(json.clasedoc[claseDoc].c);

                if (select != null) {
                    /*if(json.clasedoc[claseDoc].dt.length == 1){
                        select.disabled = true;
                    }*/
                    for (elementos in json.clasedoc[claseDoc].dt) {
                        newOption = document.createElement("option");
                        newOption.value = json.clasedoc[claseDoc].dt[elementos].v;
                        newOption.text = json.clasedoc[claseDoc].dt[elementos].t;

                        try {
                            // for IE earlier than version 8
                            select.add(newOption, select.options[null]);
                        } catch (e) {
                            select.add(newOption, null);
                        }
                    }
                    if(json.clasedoc[claseDoc].dt.length == 1){
                        select.value = json.clasedoc[claseDoc].dt[0].v;
                        document.getElementById("numDocNacimiento").readOnly = true;
                    }
                    else{
                        for (elementos in seleccionado) {
                            if (camposArray[elementos] == json.clasedoc[claseDoc].c) {
                                select.value = seleccionado[elementos];
                                break;
                            }
                        }
                    }

                    if (document.getElementById("img-" + json.clasedoc[claseDoc].c) != null) {
                        document.getElementById("img-" + json.clasedoc[claseDoc].c).style.display = "none";

                        if (document.getElementById("div-" + json.clasedoc[claseDoc].c) != null) {
                            document.getElementById("div-" + json.clasedoc[claseDoc].c).style.display = "";
                        }
                    }
                }
            }
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

/**
 * Puebla en un formulario las clases de documentos asociadas a uno o más implicados.
 * @param campo nombre del campo oculto donde se encuentra el json con las clase de documentos a usar.
 * @param campos listado de campos de los implicados en el formulario.
 * @param valSelected valor seleccionado por defecto en cada campo.
 * 
 * Leonardo Reyes - 2013-04-26.
 */
function poblarCmbClaseDoc(campo, campos, valSelected) {
    var datos = document.getElementById(campo).value;

    if (datos != '') {
        var claseDoc;
        var elementos;
        var select;
        var newOption;
        var seleccionado = valSelected.split(",");
        var camposArray = campos.split(",");

        var json = JSON.parse((datos.replace(/\r?\n|\r/g, "")));

        for (claseDoc in json.clasedoc) {
            select = document.getElementById(json.clasedoc[claseDoc].c);

            for (elementos in json.clasedoc[claseDoc].dt) {
                newOption = document.createElement("option");
                newOption.value = json.clasedoc[claseDoc].dt[elementos].v;
                newOption.text = json.clasedoc[claseDoc].dt[elementos].t;

                try {
                    // for IE earlier than version 8
                    select.add(newOption, select.options[null]);
                } catch (e) {
                    select.add(newOption, null);
                }
            }

            for (elementos in seleccionado) {
                if (camposArray[elementos] == json.clasedoc[claseDoc].c) {
                    select.value = seleccionado[elementos];
                    break;
                }
            }
        }
    }
}

/**
 * Carga el combo de selección de las partículas.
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
 * @param campos nombre de los combos de selección que usan partículas.
 * @param sSelec valor seleccionado por defecto de cada partícula.
 * @param blanco indixa si se debe incluir el campo -seleccione-, por defecto false
 */
function cargarParticulas(campos, sSelec, blanco) {
    blanco = blanco || false;
    $.ajax({
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "getparticulas",
        beforeSend: function (xhr) {
            var camposArray = campos.split(",");
            var i;

            for (i in camposArray) {
                if (document.getElementById("img-" + camposArray[i]) !== null) {
                    document.getElementById("img-" + camposArray[i]).style.display = "";

                    if (document.getElementById("div-" + camposArray[i]) !== null) {
                        document.getElementById("div-" + camposArray[i]).style.display = "none";
                    }
                }
            }
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (datos) {
            var camposArray = campos.split(",");
            var seleccionado = sSelec.split(",");
            var parId;
            var particula;
            var newOption;

            var json = JSON.parse((datos.replace(/\r?\n|\r/g, "")));

            for (parId in camposArray) {
                var select = document.getElementById(camposArray[parId]);
                select.value = "";
                //select.remove(select.selectedIndex);
                select.options[select.selectedIndex] = null;

                if (seleccionado[parId] < 0 || seleccionado[parId] == '') {
                    seleccionado[parId] = blanco ? '' : 0;
                    ;
                }

                if (blanco == true) {
                    newOption = document.createElement("option");
                    newOption.value = '';
                    newOption.text = '-Seleccione-';
                    newOption.selected = true;
                    try {
                        // for IE earlier than version 8
                        select.add(newOption, select.options[null]);
                    } catch (e) {
                        select.add(newOption, null);
                    }
                }

                for (particula in json.particulas) {
                    newOption = document.createElement("option");
                    newOption.value = json.particulas[particula].v;
                    newOption.text = json.particulas[particula].t;

                    if (json.particulas[particula].v == seleccionado[parId]) {
                        newOption.selected = true;
                    }
                    if(json.particulas[particula].v == "0"){
                        newOption.selected = true;
                    }
                    
                    try {
                        // for IE earlier than version 8
                        select.add(newOption, select.options[null]);
                    } catch (e) {
                        select.add(newOption, null);
                    }
                }

                if (document.getElementById("img-" + camposArray[parId]) != null) {
                    document.getElementById("img-" + camposArray[parId]).style.display = "none";

                    if (document.getElementById("div-" + camposArray[parId]) != null) {
                        document.getElementById("div-" + camposArray[parId]).style.display = "";
                    }
                }
            }
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

/**
 * Carla el combo de selección de las partículas.
 * @param campo nombre del campo oculto donde se encuentra el json con las clase de documentos a usar.
 * @param campos nombre de los combos de selección que usan partículas.
 * @param sSelec valor seleccionado por defecto de cada partícula.
 */
function poblarParticulas(campo, campos, sSelec) {
    var datos = document.getElementById(campo).value;

    if (datos != '') {
        var camposArray = campos.split(",");
        var seleccionado = sSelec.split(",");
        var parId;
        var particula;
        var newOption;

        var json = JSON.parse((datos.replace(/\r?\n|\r/g, "")));

        for (parId in camposArray) {
            var select = document.getElementById(camposArray[parId]);

            if (select != null) {
                select.value = "";
                //select.remove(select.selectedIndex);
                select.options[select.selectedIndex] = null;

                if (seleccionado[parId] < 0 || seleccionado[parId] == '') {
                    seleccionado[parId] = 0;
                }

                for (particula in json.particulas) {
                    newOption = document.createElement("option");
                    newOption.value = json.particulas[particula].v;
                    newOption.text = json.particulas[particula].t;

                    if (json.particulas[particula].v == seleccionado[parId]) {
                        newOption.selected = true;
                    }

                    try {
                        // for IE earlier than version 8
                        select.add(newOption, select.options[null]);
                    } catch (e) {
                        select.add(newOption, null);
                    }
                }
            }
        }
    }
}

/**
 * Carla el combo de selección de sexo.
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
 * @param nombreCampo nombre del combo de selección a usar.
 * @param sSelec valor seleccionado por defecto.
 * @param bloqueDiv bloque html donde se cargara el combo obtenido.
 * @param orden orden del tabindex del formulario.
 */
function cargarSexo(nombreCampo, sSelec, bloqueDiv, orden) {
    $.ajax({
        async: false,
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "getcmbsexo",
        data: "nombre=" + nombreCampo + "&seleccionado=" + sSelec + "&orden=" + orden,
        beforeSend: function (xhr) {
            var x = $(bloqueDiv);
            x.html('<img src="images/ajax-loader.gif">');
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (datos) {
            document.getElementById(bloqueDiv).innerHTML = datos;
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

/**
 * Carga el combo de selección de sexo, y lo deshabilita para edición.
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
 * @param nombreCampo nombre del combo de selección a usar.
 * @param sSelec valor seleccionado por defecto.
 * @param bloqueDiv bloque html donde se cargara el combo obtenido.
 * @param habilitado variable booleana que indica si se habilita o no el combo.
 * @param orden orden del tabindex del formulario.
 */
function cargarSexoDisabled(nombreCampo, sSelec, bloqueDiv, habilitado, orden) {
    $.ajax({
        async: false,
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "getcmbsexo",
        data: "nombre=" + nombreCampo + "&seleccionado=" + sSelec + "&habilitado=" + habilitado + "&orden=" + orden,
        beforeSend: function (xhr) {
            var x = $(bloqueDiv);
            x.html('<img src="images/ajax-loader.gif">');
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (datos) {
            document.getElementById(bloqueDiv).innerHTML = datos;
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}


/**
 * Carga en un formulario los documentos antecedentes de un formulario.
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
 * @param item identificador del formulario en el menú.
 * @param nombreCampo nombre del campo donde se cargaran los documentos antecedentes.
 * 
 * Leonardo Reyes - 2013-04-26.
 */
function cargarCmbDocAntecedentes(item, nombreCampo) {
    $.ajax({
        async: false,
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "getdocantecedentes",
        data: "item=" + item,
        beforeSend: function (xhr) {
            if (document.getElementById("img-" + nombreCampo) !== null) {
                document.getElementById("img-" + nombreCampo).style.display = "";

                if (document.getElementById("div-" + nombreCampo) !== null) {
                    document.getElementById("div-" + nombreCampo).style.display = "none";
                }
            }
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (datos) {
            var docAntecedente;
            var newOption;

            var select = document.getElementById(nombreCampo);
            var json = JSON.parse((datos.replace(/\r?\n|\r/g, "")));

            for (docAntecedente in json.docant) {
                newOption = document.createElement("option");
                newOption.value = json.docant[docAntecedente].v;
                newOption.text = json.docant[docAntecedente].t;

                try {
                    // for IE earlier than version 8
                    select.add(newOption, select.options[null]);
                } catch (e) {
                    select.add(newOption, null);
                }
            }

            if (document.getElementById("img-" + nombreCampo) != null) {
                document.getElementById("img-" + nombreCampo).style.display = "none";

                if (document.getElementById("div-" + nombreCampo) != null) {
                    document.getElementById("div-" + nombreCampo).style.display = "";
                }
            }
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

/**
 * Puebla en un formulario los documentos antecedentes a usar en este.
 * @param campo nombre del campo oculto donde se encuentra el json con los documentos antecedentes.
 * @param nombreCampo nombre del campo donde se cargaran los documentos antecedentes.
 * 
 * Leonardo Reyes - 2013-04-26.
 */
function poblarCmbDocAntecedentes(campo, nombreCampo) {
    var datos = document.getElementById(campo).value;

    if (datos != '') {
        var docAntecedente;
        var newOption;
        var select = document.getElementById(nombreCampo);
        var json = JSON.parse(datos.replace(/\r?\n|\r/g, ""));

        for (docAntecedente in json.docant) {
            newOption = document.createElement("option");
            newOption.value = json.docant[docAntecedente].v;
            newOption.text = json.docant[docAntecedente].t;

            try {
                // for IE earlier than version 8
                select.add(newOption, select.options[null]);
            } catch (e) {
                select.add(newOption, null);
            }
        }
    }
}

/**
 * Usado para buscar los bloques div que se mostraran en un formulario.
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
 * Modificacion
 * 
 * Se añade la captura del error y un llamado a la funcion redirigirLogin.
 * 
 * Jose Polo - 16/04/2019
 * 
 * @param item identificador del item de menú.
 * @param formulario identificador interno del formulario.
 * @param campoGuardar campo oculto donde se almacenara el valor recibido.
 * 
 * Leonardo Reyes - 2013-04-29.
 */
function getBloquesPresentar(item, formulario, campoGuardar) {
    $.ajax({
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "getbloquespresentar",
        data: "item=" + item + "&formulario=" + formulario,
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (datos) {
            document.getElementById(campoGuardar).value = datos.replace(/\r?\n|\r/g, "");
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

/**
 * Usado para mostrar u ocultar uno o mas bloques div en un formulario.
 * @param campo nombre del campo oculto donde estan los bloques a mostrar o ocultar.
 * @param valor dato usado para indicar que bloques div se deben mostrar.
 * @param habilitado indica si los campos se muestran habilitados o no
 * @param excepcion Indica si un div se exceptúa de la validacion
 * 
 * Leonardo Reyes - 2013-04-29.
 */
function mostrarBloque(campo, valor, habilitado, excepcion) {
    habilitado = habilitado || true;
    excepcion = excepcion || '';
    if (document.getElementById(campo).value != '') {
        var json = JSON.parse(document.getElementById(campo).value.replace(/\r?\n|\r/g, ""));
        var index;
        var indexCampos;
        var campos;
        var element;

        for (index in json.val) {
            if (document.getElementById(json.val[index].b) != null && json.val[index].b != excepcion) {
                document.getElementById(json.val[index].b).style.display = "none";
            }
        }

        for (index in json.val) {

            if (document.getElementById(json.val[index].b) != null) {
                if (valor == json.val[index].d && json.val[index].m) {
                    document.getElementById(json.val[index].b).style.display = "";

                    campos = json.val[index].ce.split(",");

                    for (indexCampos in campos) {
                        element = document.getElementById(campos[indexCampos])
                        if (habilitado == true) {
                            if (element != null) {
                                if (element.type == "select-one" || element.type == "select-multiple") {
                                    element.disabled = false;
                                } else {
                                    element.readOnly = false;
                                }
                            }
                        }
                    }
                } else if (!json.val[index].m) {
                    document.getElementById(json.val[index].b).style.display = "none";
                }
            }
        }
    }
}

/**
 * Usado para limpiar lo valores de uno o mas bloques div en un formulario.
 * @param campo nombre del campo oculto donde estan los bloques a limpiar.
 * @param valor dato usado para indicar que bloques div se deben mostrar.
 * 
 * Leonardo Herrera - 2013-07-26.
 */
function limpiarBloque(campo, valor) {
    if (document.getElementById(campo).value != '') {
        var json = JSON.parse(document.getElementById(campo).value.replace(/\r?\n|\r/g, ""));
        var index;
        var indexCampos;
        var campos;
        var element;
        var newOption;
        var original;

        for (index in json.val) {

            if (document.getElementById(json.val[index].b) != null) {
                if (valor == json.val[index].d && json.val[index].m) {

                    campos = json.val[index].ce.split(",");

                    for (indexCampos in campos) {
                        element = document.getElementById(campos[indexCampos])

                        if (element != null) {
                            if (element.type == "select-one" || element.type == "select-multiple") {
                                newOption = document.createElement("option");
                                newOption.value = '';
                                newOption.text = '-Seleccione-';
                                newOption.selected = true;
                                try {
                                    // for IE earlier than version 8
                                    select.add(newOption, select.options[null]);
                                } catch (e) {
                                    element.add(newOption, 0);
                                }
                                original = document.getElementById(campos[indexCampos] + "O");
                                if (original != null) {
                                    original.value = '';
                                }
                            } else {
                                element.value = '';
                            }

                        }
                    }
                }
            }
        }
    }
}

/**
 * Realiza una petición ajax a la url indicada y parsea el json obtenido para poblar un combo de selección.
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
 * @param nombreCampo nombre del campo donde se cargaran los documentos antecedentes.
 * @param url 
 * @param params parametros que se deben pasar al realizar la petición.
 * @param seleccionado el valor seleccionado por defecto
 * @param mostrarNulo Si se muestra la opcion -Seleccione- o no
 * 
 * Leonardo Reyes - 2013-04-30.
 */
function cargarCmbGeneral(nombreCampo, url, params, seleccionado, mostrarNulo) {
    seleccionado = seleccionado || '';
    mostrarNulo = mostrarNulo || false;
    $.ajax({
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: url,
        data: params,
        beforeSend: function (xhr) {
            if (document.getElementById("img-" + nombreCampo) != null) {
                document.getElementById("img-" + nombreCampo).style.display = "";

                if (document.getElementById("div-" + nombreCampo) != null) {
                    document.getElementById("div-" + nombreCampo).style.display = "none";
                }
            }
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (datos) {
            var index;
            var newOption;
            var select = document.getElementById(nombreCampo);
            var json = JSON.parse((datos.replace(/\r?\n|\r/g, "")));

            if (mostrarNulo == true) {
                newOption = document.createElement("option");
                newOption.value = '';
                newOption.text = '-Seleccione-';
                newOption.selected = true;
                try {
                    // for IE earlier than version 8
                    select.add(newOption, select.options[null]);
                } catch (e) {
                    select.add(newOption, null);
                }
            }

            for (index in json.data) {
                newOption = document.createElement("option");
                newOption.value = json.data[index].v;
                newOption.text = json.data[index].t;

                if (json.data[index].v == seleccionado) {
                    newOption.selected = true;
                }

                try {
                    // for IE earlier than version 8
                    select.add(newOption, select.options[null]);
                } catch (e) {
                    select.add(newOption, null);
                }
            }

            if (document.getElementById("img-" + nombreCampo) != null) {
                document.getElementById("img-" + nombreCampo).style.display = "none";

                if (document.getElementById("div-" + nombreCampo) != null) {
                    document.getElementById("div-" + nombreCampo).style.display = "";
                }
            }
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

/**
 * Usado poblar un combo de selección, donde el contenido a usar se encuentra 
 * en un campo oculto en el formulario.
 * 
 * La estructura del json es:
 * {
 *   "data":[
 *      {"v":"value","t":"texto"}
 *   ]
 * }
 * 
 * donde:
 * - value: corresponde al valor de la opción.
 * - texto: descripción de la opción a mostrar.
 * 
 * Parámetros:
 * @param campo nombre del campo oculto donde se encuentra el json con la información a cargar.
 * @param nSelect nombre del campo donde se cargaran los documentos antecedentes.
 * @param vDefecto 
 * Leonardo Reyes - 2013-04-30.
 */
function poblarCmbGeneral(campo, nSelect, vDefecto) {
    var datos = document.getElementById(campo).value;

    if (datos != '') {
        var index;
        var newOption;
        var select = document.getElementById(nSelect);

        var json = JSON.parse(datos.replace(/\r?\n|\r/g, ""));

        for (index in json.data) {
            newOption = document.createElement("option");
            newOption.value = json.data[index].v;
            newOption.text = json.data[index].t;

            if (newOption.value == vDefecto) {
                newOption.selected = true;
            }

            try {
                // for IE earlier than version 8
                select.add(newOption, select.options[null]);
            } catch (e) {
                select.add(newOption, null);
            }
        }
    }
}

/**
 * Carga en un formulario el listado de notas aplicable por documento antecedente.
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
 * @param item identificador del formulario en el menú.
 * @param campoGuardar nombre del campo donde se almacena el dato recivido.
 * 
 * Leonardo Reyes - 2013-04-26.
 */
function cargarNotasFormulario(item, campoGuardar) {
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
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

/**
 * Carga en un formulario el listado de notas aplicable por documento antecedente.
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
 * @param tipoRC tipo de registro para el que aplica la consulta
 * @param eventos eventos a filtrar
 * @param campoGuardar nombre del campo donde se almacena el dato recivido.
 * 
 * Leonardo Reyes - 2013-04-26.
 */
function cargarNotasEvento(tipoRC, eventos, campoGuardar) {
    $.ajax({
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "getnotas",
        data: "eventos=" + eventos + "&tipoRC=" + tipoRC,
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (datos) {
            document.getElementById(campoGuardar).value = datos.replace(/\r?\n|\r/g, "");
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

/**
 * Solicita al servidor el listado de validaciones a realizar sobre un formulario.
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
 * @param item identificador del formulario en el menú.
 * @param campoGuardar nombre del campo donde se almacena el dato recivido.
 * @param dato usado como identificador de la búsqueda. Puede ser una clase de dcumento 
 *             o un documento antecendente, etc.
 * @param campo nombre de campo a usar como filtro en la búsqueda.
 */
function getValidaciones(item, campoGuardar, dato, campo) {
    $.ajax({
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "getvalidacionformulario",
        data: "item=" + item + "&dato=" + dato + "&campo=" + campo,
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (datos) {
            document.getElementById(campoGuardar).value = datos.replace(/\r?\n|\r/g, "");
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

/**
 * Muestra u oculta un bloque de datos.
 * @param bloque nombre del bloque a mostrar u ocultar.
 * @param mostrar indica si se muestra o no el bloque.
 */
function mostrarOcultarBloque(bloque, mostrar) {    
    if (mostrar) {
        $('#' + bloque).show();
    } else {
        $('#' + bloque).hide();
    }
}

/**
 * Carga en los combos de selección indicados (nSelectG y nSelectF) las opciones 
 * para los grupos sanguíneos y los factores rh.
 * @param campo nombre del campo oculto donde se encuentra el json con los grupos.
 * @param nSelectG nombre del combo de selección de los grupos sanguíneos.
 * @param nSelectF nombre del combo de selección de los factores RH.
 */
function poblarGruposSanguineos(campo, nSelectG, nSelectF) {
    var grupos = document.getElementById(campo).value;

    if (campo != '') {
        var i;
        var j;
        var newOption;
        var selectG = document.getElementById(nSelectG);
        var selectF = document.getElementById(nSelectF);
        var json = JSON.parse((grupos.replace(/\r?\n|\r/g, "")));

        for (i in json.val) {
            if (json.val[i].c == 'gs') {
                for (j in json.val[i].d) {
                    newOption = document.createElement("option");
                    newOption.value = json.val[i].d[j].v;
                    newOption.text = json.val[i].d[j].t;

                    try {
                        // for IE earlier than version 8
                        selectG.add(newOption, selectG.options[null]);
                    } catch (e) {
                        selectG.add(newOption, null);
                    }
                }
            } else if (json.val[i].c == 'f') {
                for (j in json.val[i].d) {
                    newOption = document.createElement("option");
                    newOption.value = json.val[i].d[j].v;
                    newOption.text = json.val[i].d[j].t;

                    try {
                        // for IE earlier than version 8
                        selectF.add(newOption, selectF.options[null]);
                    } catch (e) {
                        selectF.add(newOption, null);
                    }
                }
            }
        }
    }
}

/**
 * Carga en el combos de selección indicado los tipos de filiación.
 * @param campo nombre del campo oculto donde se encuentra el json con los tipos de filiación.
 * @param nSelect nombre del combo de selección de los tipos de filiación.
 * @param seleccionado código de filiación seleccionado por defecto.
 * 
 * Modificado:  permitir excluir un elemento de la lista desplegable
 * Autor:       Leonardo Herrera Rojas
 * Fecha:       10-04-2015
 */
function procesarTipoFiliacion(campo, nSelect, seleccionado, excluir) {
    excluir = excluir || "";
    var grupos = document.getElementById(campo).value;

    if (campo != '') {
        var i;
        var newOption;
        var select = document.getElementById(nSelect);
        var json = JSON.parse((grupos.replace(/\r?\n|\r/g, "")));

        for (i in json.val) {
            if (excluir != json.val[i].v) {
                newOption = document.createElement("option");
                newOption.value = json.val[i].v;
                newOption.text = json.val[i].t;

                try {
                    // for IE earlier than version 8
                    select.add(newOption, select.options[null]);
                } catch (e) {
                    select.add(newOption, null);
                }
            }
        }

        select.value = seleccionado;
    }
}

/**
 * Usado para cargar la tabla de selección de notas.
 * @param campoNotas campo oculto donde estan las notas.
 * @param campoNumNotas campo oculto donde se almacena la cantidad de notas mostradas al usuario.
 * @param docAntecendente valor del documento antecedente a usar para como filtro en las notas.
 * @param tabla nombre de la tabla donde se cargan las notas.
 */
function cargarNotas(campoNotas, campoNumNotas, docAntecendente, tabla) {
    if (document.getElementById(campoNotas).value !== '' && docAntecendente !== '') {
        try {
            var json = JSON.parse((document.getElementById(campoNotas).value.replace(/\r?\n|\r/g, "")));
            var index;
            
            var notasDesc = document.getElementById("listaNotasDesc").value;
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
                        columna.checked = (json.notas[index].n[indexNotas].c in ret) ? true : false;

                        columna1.appendChild(columna);

                        columna2 = fila.insertCell(1);
                        columna2.innerHTML = json.notas[index].n[indexNotas].d;

                        columna3 = fila.insertCell(2);
                        columna = document.createElement("input");
                        columna.type = "text";
                        columna.name = "notaDescripcion" + indexNotas;
                        columna.id = "notaDescripcion" + indexNotas;
                        columna.size = 50;
                        columna.maxLength = 100;
                        
                        /* el siguiente bloque de codigo permite ampliar la longitud unicamente
                         * al input de la nota 
                         * OTRO(comentario) en la tabla dinamica de notas
                         */
                        
                        /*
                        if (json.notas[index].n[indexNotas].c === 34){
                           columna.maxLength = 245; 
                        }else{                        
                            columna.maxLength = 100;
                        }
                        */
                        columna.value = (json.notas[index].n[indexNotas].c in ret) ? ret[json.notas[index].n[indexNotas].c] : "";
                        columna3.appendChild(columna);
                    }

                    olTBody.parentNode.replaceChild(newTBody, olTBody);

                    if (campoNumNotas !== '') {
                        document.getElementById(campoNumNotas).value = ++indexNotas;
                    }
                }
            }
        } catch (err) {
        }
    }
}

/**
 * Valida si el número de documento de identidad correspondiente a la
 * clase de documento es valido (solo número o alfanumérico).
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
 * @param claseDocFrm
 *        formulario de la clase de documento usada para evaluar.
 * 
 * @param numDocFrm
 *        formulario del número de documento a evaluar.
 * 
 * @param imp
 *        implicado evaluado.
 */
function validarNumDocNumerico(claseDocFrm, numDocFrm, imp) {
    var claseDoc = document.getElementById(claseDocFrm).value;
    var numDoc = document.getElementById(numDocFrm).value;
    

    if (claseDoc !== '' && claseDoc !== '-1' && numDoc !== '' && imp !== '') {
        $.ajax({
            type: "POST",
            dataType: "html",
            contentType: "application/x-www-form-urlencoded",
            ifModified: true,
            url: "validarNumDocNumerico",
            data: "clase=" + claseDoc + "&dato=" + numDoc + "&imp=" + imp,
            beforeSend: function (xhr) {
                var csrfToken = $("meta[name='_csrf']").attr("content");
                var csrfHeader = $("meta[name='_csrf_header']").attr("content");
                xhr.setRequestHeader(csrfHeader, csrfToken);
            },
            success: function (datos) {
                var res = datos.split("@@@");
                if (res[0] === 'false') {
                    alert(res[1]);
                    document.getElementById(numDocFrm).value = '';
                    document.getElementById(numDocFrm).focus();
                }
            },
            error: function(xhr){
                redirigirLogin(xhr);
            }
        });
    }
}

/**
 * Validar lonjitud de los numeros de identificación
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
 * @param item identificador del formulario en el menú.
 * @param claseDoc Clase de documento de identidad
 * @param numDoc Número de documento de identidad
 * 
 * Leonardo Reyes - 2013-04-26.
 */
function jsValidarNumDocClaseMax(item, claseDoc, numDoc) {
    $.ajax({
        async: false,
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "getclasesdocformulario",
        data: "item=" + item + "&clasedoc=" + claseDoc + "&numdoc=" + numDoc,
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (datos) {

            if (datos == '') {
                document.getElementById("validarNumDocClaseMax").value = "true";
            } else {
                document.getElementById("validarNumDocClaseMax").value = "false";
            }
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

function jsDeshabilitarCampoNumDoc(numDoc, valorSeleccionado) {
    if (valorSeleccionado == 'SI') {
        document.getElementById(numDoc).value = '';
        document.getElementById(numDoc).disabled = true;
    } else {
        document.getElementById(numDoc).disabled = false;
    }
}

/**
 * Valida si el valor seleccionado en un campo es igual al valor indicado.
 * 
 * @param claseDocFrm
 *        campo de la clase de documento evaluado.
 * 
 * @param valorSeleccionado
 *        valor seleccionado por el usuario.
 * 
 * @param valor
 *        valor base de comparación.
 */
function jsDeshabilitarCampoNumDoc(claseDocFrm, valorSeleccionado, valor) {
    if (valorSeleccionado === valor) {
        document.getElementById(claseDocFrm).value = '';
        document.getElementById(claseDocFrm).disabled = true;
    } else {
        document.getElementById(claseDocFrm).disabled = false;
    }
}


/**
 * Validar el perfil del usuario para habilitar o deshabilitar el campo de Oficina que autoriza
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
 * @param item identificador del formulario en el menú.
 * 
 * Sergio Reyes - 2015-12-29.
 */
function habilitarDeshabilitarOfiAutoriza(item) {
    $.ajax({
        async: false,
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "validacionOficinaAutoriza",
        data: "item=" + item,
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (datos) {

            if (datos == 'D') {
                document.getElementById("tdOfiAuoriza").style.display = "none";
            } else {
                document.getElementById("tdOfiAuoriza").style.display = "";
            }
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

/**
 * Validar el perfil del usuario para habilitar o deshabilitar el campo de Oficina que autoriza en defuncion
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
 * @param item identificador del formulario en el menú.
 * 
 * Sergio Reyes - 2015-12-29.
 */
function habilitarDeshabilitarOfiAutorizaDe(item) {
    $.ajax({
        async: false,
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "validacionOficinaAutoriza",
        data: "item=" + item,
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (datos) {

            if (datos == 'D') {
                document.getElementById("tdOfiAuorizaD").style.display = "none";
            } else {
                document.getElementById("tdOfiAuorizaD").style.display = "";
            }
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

function habilitarNafs(){
    if(document.getElementById("claseDocNacimiento").value == 'SI'){
        document.getElementById("div-nafs").style.display = "";
    }
}

/**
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
 * @param {type} val
 * @param {type} item
 * @param {type} modulo
 * @returns {undefined}
 */
function validarOficinaOnLoad(val,item,modulo){
    $.ajax({
        async: false,
        type: "POST",
        dataType: "html",
        contentType: "application/x-www-form-urlencoded",
        ifModified: true,
        url: "validacionOficinaAutoriza",
        data: {val:val,item:item,modulo:+modulo},
        beforeSend: function (xhr) {
            var csrfToken = $("meta[name='_csrf']").attr("content"); 
            var csrfHeader = $("meta[name='_csrf_header']").attr("content");
            xhr.setRequestHeader(csrfHeader, csrfToken);
        },
        success: function (datos) {

            if (datos === 'A') {
                alert("La oficina que Otorga y Autoriza esta nula debe comunicarse con el Administrador del sistema para que le asigne una");
                window.history.back();
            }
        },
        error: function(xhr){
            redirigirLogin(xhr);
        }
    });
}

/**
 * Valida la cantidad de caracteres permitido en el espacion de notas segun el tipo RCX
 * 
 * @param {type} tipoRcx - tipo de RCX
 * @param {type} sizeNote - longitud de cadena de notas
 * @returns {Boolean} <tt>true</tt> si el numero de caracteres de las notas es menor o igual al maximo permitido por Rcx. <tt>false</tt> en caso contrario.
 * 
 * @author Jaime Aguilar
 * @date 28/02/2017 
 */
function isLogitudPermitidaNota(tipoRcx, sizeNote){
    var nl = (tipoRcx === 'rcn') ? 6 : (tipoRcx === 'rcd') ? 3 : 4;
    var mcl = (tipoRcx === 'rcn') ? 77 : 72;
    var pcl = (tipoRcx === 'rcm' || tipoRcx === 'rcd') ? 7 : 5;
    var mcp;
    mcp = (mcl - pcl) * nl;
    
    return (sizeNote <= mcp);
    
}

/**
 * Calcula la cantidad de caracteres excedente de lo permitido para el espacio de notas segun el tipo de RCX
 * 
 * @param {type} tipoRcx - tipo de RCX
 * @param {type} sizeNote - longitud de cadena de notas
 * @returns {Number} El numero de caracteres excedentes
 * 
 * @author Jaime Aguilar
 * @date 28/02/2017
 */
function numCaracteresExcedente(tipoRcx, sizeNote){
    var nl = (tipoRcx === 'rcn') ? 6 : (tipoRcx === 'rcd') ? 3 : 4;
    var mcl = (tipoRcx === 'rcn') ? 77 : 72;
    var pcl = (tipoRcx === 'rcm' || tipoRcx === 'rcd') ? 7 : 5;
    var mcp;
    mcp = (mcl - pcl) * nl;
    
    return (sizeNote - mcp);
    
}