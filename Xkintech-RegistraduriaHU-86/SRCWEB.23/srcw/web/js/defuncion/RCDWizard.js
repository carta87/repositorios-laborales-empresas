/* global PF, componentUtils, PrimeFaces, InputEvent, key, HTMLInputElement, HTMLSelectElement */

/**
 * 
 * Gestionador de expedición y reemplazo para RCD.
 * 
 * <p> 
 * Archivo encargado de gestionar diferentes eventos relacionados con el
 * funciónamiento de los formularios de expedición y reemplazo para RCD.
 * </p>
 * <p> Creado por la HU 85 </p>
 * 
 * @author Daniel Salguero - Nitolo - 2023/10/30.
 * @author Maria Camila Herrera - Nitolo - 2023/10/30.
 * 
 */

/**
 * Función que retorna un objeto con la configuración de los campos en 
 * el formulario generarRcd.
 * @returns {elementosGenerarRcdConfig.generarRcd}
 */
function elementosGenerarRcdConfig() {
    const generarRcd = {
        libroVarios: {
            acto: {
                naturaleza: {id: 'libroVarios_NaturalezaCaso'}
            }
        }
    };
    return generarRcd;
}

/**
 * Objeto que contiene funciónalidades generales para interactuar con 
 * PrimeFaces y sus elementos.
 */
componentUtils = (function () {

    var mensajeId = "";
    let elementToFocus;
    let nombreFormulario = 'formularioRCX';
    let botonSiguienteAbajo;

    /**
     * Listener para error en las peticiones AJAX hechas con PrimeFaces. 
     * Usado para redireccionar al login cuando ocurra un error en la petición.
     * @returns {void}
     * @param {JQuery.jqXHR} b
     */
    setTimeout(_ => {
        $(document).on('pfAjaxError', function (a, b) {
            if (b.state() === "rejected" && b.status === 900) {
                location.href = `${location.origin}/srcw/`;
            }
        });
    }, 5000);

    /**
     * Configura el id del elemento mensaje usado en la vista actual.
     * @param {type} msg
     */
    function setMensaje(msg) {
        mensajeId = msg;
    }

    /**
     * Obtiene el ID del mensaje actual
     * @returns {msg|String}
     */
    function getMensajeId() {
        return mensajeId;
    }

    /**
     * Verifica si en la vista se presenta el mensaje de error.
     * @returns {Boolean}
     */
    function existeMensajeError() {
        let mensajeElement = $(`#formularioRCX\\:${mensajeId}  .ui-messages-error`).get(0);
        let mensajeError = mensajeElement ? !(mensajeElement.childNodes.length === 0) : false;
        return mensajeError;
    }

    /**
     * Verifica si en la vista se presenta algú tipo de mensaje.
     * @returns {Boolean}
     */
    function existeMensaje() {
        let mensajeElement = $(`#formularioRCX\\:${mensajeId}`).get(0);
        let mensajeError = mensajeElement ? !(mensajeElement.childNodes.length === 0) : false;
        return mensajeError;
    }

    /**
     * Verifica si se encuentra activo el diálogo modal en la vista.
     * @returns {Boolean}
     */
    function existeModal() {
        return $('.ui-widget-overlay').length > 0;
    }

    /**
     * Función diseniada para hacer scroll a un elemento dentro del formulario RCD.
     * @param {String} elementId ID del elemento dentro del formulario formularioRCX.
     */
    function scrollToElement(elementId) {
        var element = $('#formularioRCX\\:' + elementId);
        if (element.length > 0 && element[0].clientHeight > 0) {
            $('html, body').animate({scrollTop: element.offset().top - 10}, 500);
        }
    }

    /**
     * Configura el primer elemento en el que se hace focus y actualiza el valor 
     * del elemento focusable cuando llega al ultimo botón del formulario.
     * @param {type} element
     * @returns {undefined}
     */
    function inicioTab(element) {
        setTimeout(() => {
            if (typeof element === 'string') {
                elementToFocus = $(`#${nombreFormulario}\\:${element}`);
                botonSiguienteAbajo = $(`#${nombreFormulario}\\:siguienteAbajo`);
                botonSiguienteAbajo.blur(_ => {
                    elementToFocus.get(0).focus();
                });
                elementToFocus.focus();
            }
        });
    }

    /**
     * Función que retorna la instancia del componente PrimeFaces por ID o widgetvar.
     * @param {type} element
     * @returns {widget}
     */
    function getPFElement(element) {
        return Object
                .keys(PrimeFaces.widgets)
                .filter(name => name.includes(element) || PrimeFaces.widgets[name].id.includes(element))
                .map(name => PF(name))[0];
    }

    /**
     * Función que se encarga de controlar el comportamiento de la tecla Tab. 
     * Actualemente se convoca desde HandleFlow método.
     * @returns {undefined}
     */
    function controlTabkey() {
        controlTabkey.customTabBehavior = customTabBehavior;
        let botonSiguienteAbajo;
        setTimeout(_ => {
            let listadoElementos = getListadoElementos();
            botonSiguienteAbajo = $(`#${nombreFormulario}\\:siguienteAbajo`);
            setTabBehavior(listadoElementos, botonSiguienteAbajo, getListadoElementos);
        }, 0);

        /**
         * Obtiene el listado de elementos enfocables en la vista actual.
         * @returns {$(elementos)}
         */
        function getListadoElementos() {
            let filtroInput = 'input[type="text"]:not([disabled]):not([class="ui-selectonemenu-filter ui-inputfield ui-inputtext ui-widget ui-state-default ui-corner-all"])';
            let filtroTextArea = 'textarea:not([disabled])';
            let filtroCheckBox = 'input[type="checkbox"]:not([disabled]):not([class="ui-selectonemenu-filter ui-inputfield ui-inputtext ui-widget ui-state-default ui-corner-all"])';
            let elementos = $(`${filtroInput}, ${filtroTextArea}, ${filtroCheckBox}`);

            return elementos;
        }

        /**
         * Configura el comportamiento del tab usando el listado de elementos enfocables y el botón final,
         * con el que se retorna al primer elemento enfocable.
         * @param {type} elementos Listado de elementos enfocables en la vista actual.
         * @param {type} botonFinal elemento JQuery del formulario.
         * @param {type} listadoGetter función que retorna elementos enfocables.
         * @returns {undefined}
         */
        function setTabBehavior(elementos, botonFinal, listadoGetter) {
            if (elementos.length > 0) {
                elementos.first().focus();
                elementos.first().on('keydown', function (e) {
                    if (e.keyCode === 9 && e.shiftKey === true) {
                        e.preventDefault();
                        botonFinal.focus();
                    }
                });
                botonFinal.on('keydown', function (e) {
                    if (e.keyCode === 9 && e.shiftKey === false) {
                        elementos = listadoGetter();
                        elementos.first().focus();
                        e.preventDefault();
                    }
                });
            }
        }

        /**
         * Función que cambia el comportamiento por defecto del tab, usando un arreglo de
         * ID de elementos enfocables para usarlos como elemento inicial y final del tabBehavior.
         * @param {type} selectors Array de ID de elementos enfocables. El último elemento hará la función del boton siguiente.
         * @returns {undefined}
         */
        function customTabBehavior(selectors) {
            let listadoGetter = () => selectors
                        .map(element => componentUtils.getPFElement(element).getJQ())
                        .reduce((prev, curr) => prev.add(curr));
            let elementos = listadoGetter();
            let botonFinal = elementos[elementos.length - 1];
            setTabBehavior(elementos, $(botonFinal), listadoGetter);
        }
    }

    /**
     * Función para enfocar en un componente PF.
     * @param {type} nextElement ID del elemento al cual enfocar.
     * @param {type} currentElement ID del elemento actual. Usado cuando debe ocurrir un tab diferido por petición AJAX.
     * @returns {undefined}
     */
    function focusToElement(nextElement, currentElement) {
        setTimeout(() => {
            let element, jqElement, currentEl, delayedFocus;
            let delay = 10;
            if (currentEl = getPFElement(currentElement)) {
                delayedFocus = currentEl.delayedBlur;
                delay = currentEl && delayedFocus ? 200 : delay;
                currentEl.delayedBlur = false;
            }

            if ((nextElement && !currentElement) || (currentElement && delayedFocus)) {
                setTimeout(() => {
                    if (element = getPFElement(nextElement)) {
                        if (element.getJQ().hasClass('ui-selectonemenu')) {
                            element.focus();
                        } else if (element.getJQ().hasClass('ui-inputfield')) {
                            element.getJQ().focus();
                        } else if (PrimeFaces.widget.Calendar.prototype === element.__proto__) {
                            element.input.focus();
                        }
                    }
                }, delay);
            }
        }, 100);
    }

    return {
        existeMensajeError,
        setMensaje,
        scrollToElement,
        getMensajeId,
        existeMensaje,
        existeModal,
        inicioTab,
        getPFElement,
        nombreFormulario,
        controlTabkey,
        focusToElement
    };
})();

/**
 * OBjeto que agrega controles adicionales a los elementos del formulario.
 * @type elementosGenerarRcdConfig.generarRcd.
 */
formularioController = (function () {
    /**
     * ID del formulario
     * @type String
     */
    let formId = "formularioRCX";

    //Configuracion de funciones
    let generarRcd = elementosGenerarRcdConfig();

    return generarRcd;
})();

/**
 * Objeto para manejar acciones y eventos generales en todos los componentes.
 * @type componentController
 */
componentController = (function () {

    /**
     * Regex para números
     * @type RegExp
     */
    const NUMERICO_REGEX = /[0-9]/g;

    /**
     * Regex alfanumérico
     * @type RegExp
     */
    const NO_ALFANUMERICO_REGEX = /[^A-Za-z0-9]/g;

    /**
     * Regex para seleccionar  los elementos "|" y "=". Usados en la creación 
     * de las notas.
     * @type RegExp
     */
    const PIPE_EQ_REGEX = /\||=/g;

    /**
     * Función que hace scroll a un mensaje de error cuando se completa una 
     * llamada a una petición AJAX.
     * @param {type} accionPost callback a ejecutar despues de hacer la 
     * validación onComplete.
     * @returns {undefined}
     */
    function onComplete(accionPost = null) {
        let existeMensaje = componentUtils.existeMensaje();
        if (existeMensaje) {
            componentUtils.scrollToElement(componentUtils.getMensajeId());
        }

        if (accionPost) {
            accionPost(existeMensaje);
    }
    }
    /**
     * Limpia los campos
     * @returns {undefined}
     */
    function limpiarCampos() {
        updaterInput();
    }

    /**
     * Función usada para limpiar el valor de un campo tipo Input.
     * @param {type} element referencia HTMLInput del elemento.
     * @returns {undefined}
     */
    function sanitizar(element) {
        element.min = 0;
        element.previousValue = element.value;
        element.oninput = sanitizeValue;
        element.maxLength = 20;
    }

    /**
     * Sanitiza el valor ingresado en un campo HtmlInput.
     * @param {type} element element a sanitizar.
     * @param {type} regex valor REGEX de caracteres a limpiar.
     * @returns {undefined}
     */
    function sanitizarString(element, regex = NUMERICO_REGEX) {
        element.oninput = function () {
            this.value = this.value.replace(regex, '').toUpperCase().trimStart();
        };
        element.onblur = function () {
            this.value = this.value.trimEnd();
        };
    }

    /**
     * Sanitiza el valor de un campo dependiendo si es numerico o texto.
     * @returns {generarRcdcomponentController.sanitizeValue}
     */
    function sanitizeValue() {
        if (this.type === 'number') {
            if (this.value === "" || /e/g.test(this.value)) {
                if (event.data) {
                    this.value = this.previousValue;
                }
            }

            if (!(event instanceof InputEvent)) {
                this.value = this.previousValue;
            }

        } else if (this.type === 'text') {
            this.value = this.value.replace(NO_ALFANUMERICO_REGEX, '').toUpperCase();
        }
        this.value = this.value.substr(0, 20);
        this.previousValue = this.value;
    }

    /**
     * Función usada en los elementos SelectOneMenu para filtrar las listas.
     * @param {type} b valor de la lista.
     * @param {type} a valor de búsqueda o filtro.
     * @returns {Boolean} Verdadero si el valor de búsqueda se encuentra en 
     * el elemento de la lista.
     */
    function filtroSelectOneMenu(b, a) {
        return b.trim().indexOf(a) === 0;
    }

    return {
        onComplete,
        limpiarCampos,
        sanitizar,
        sanitizarString,
        NUMERICO_REGEX,
        NO_ALFANUMERICO_REGEX,
        PIPE_EQ_REGEX,
        filtroSelectOneMenu
    };
})();

/**
 * Función que se ejecuta cada vez que se completa una llamada AJAX.
 * @type  ajaxStatusCtrl
 */
var ajaxStatusCtrl = (function () {
    function onSuccess() {
        PF('statusDialog').hide();
        habilitarFinalizar({enable: true});

        /**
         * Configuración de los elementos SelectOneMenu del formulario, 
         * asociando comportamientos.
         * en al pulsar Esc, búsqueda de elemmentos y comportamiento de 
         * TAB diferido.
         * @returns {undefined}
         */
        setTimeout(() => {
        }, 0);
    }
    return{
        onSuccess
    };
})();

/**
 * Objeto que controla el comportamiento del controlSiguiente.
 * @type controlSiguiente
 */
var controlSiguiente = (function () {
    /**
     * Listado de acciones encoladas antes de dar siguiente.
     * @type Array
     */
    var accionesEnCola = [];

    /**
     * Variable que indica el evento siguiente se encuntra pendiente.
     * @type Boolean
     */
    var siguienteEstaPendiente = false;

    /**
     * Variable que indica si se debe o no actualizar el wizard.
     * @type Boolean
     */
    var actualizarWizard = false;

    /**
     * Variable que referencia el callback a llamar despues de llamar al 
     * siguiente.
     * @returns {undefined}
     */
    const callbackSiguiente = btnSiguiente;

    /**
     * Registra un evento que se ejecuta antes de hacer siguiente.
     * @param {type} id
     * @returns {undefined}
     */
    function registrarEvento(id) {
        accionesEnCola.push(id);
    }

    /**
     * Concluye el evento registrado y si no hay mas eventos en cola ejecuta 
     * el siguiente.
     * @param {type} id ID del evento a cuncluir.
     * @returns {undefined}
     */
    function concluirEvento(id) {
        accionesEnCola.splice(accionesEnCola.indexOf(id), 1);
        let noHayEventosCola = accionesEnCola.length === 0;
        if (noHayEventosCola) {
            setTimeout(_ => {
                if (siguienteEstaPendiente && !componentUtils.existeMensaje() && !componentUtils.existeModal()) {
                    siguiente();
                } else {
                    siguienteEstaPendiente = false;
                }
            });
        }
    }

    /**
     * Función que hace siguiente en el wizard. Si hay evntos en cola no 
     * ejecuta el siguiente.
     * @param {type} ev evento ejecutado: Click.
     * @returns {Boolean}
     */
    function siguiente(ev = null) {
        let hacerClick = false;
        if (accionesEnCola.length === 0) {
            siguienteEstaPendiente = false;
            callbackSiguiente();
            hacerClick = true;
        } else {
            siguienteEstaPendiente = true;
        }
        
        return hacerClick;
    }

    /**
     * define si el wizard deber ser actualizado
     * @returns {undefined}
     */
    function setUpdateWizard() {
        actualizarWizard = true;
    }

    /**
     * Función llamada cuando se ha avanzado al nuevo tab en el formulario que 
     * ejecuta el updateWizard.
     * @returns {undefined}
     */
    function onUpdateWizard() {
        if (actualizarWizard) {
            if (!componentUtils.existeMensajeError()) {
                updateWizard();
            }
        }
        actualizarWizard = false;
    }

    /**
     * Guarda los datos de los elementos en la vista actual cuando se da click 
     * en anterior.
     * @returns {undefined} 
     */
    function persistirDatosOnAnterior() {
        $("input[name^='formularioRCX\\:'], select[name^='formularioRCX\\:']")
                .toArray()
                .filter(item => !item.id.includes('focus') && !item.id.includes('filter'))
                .map(item => {
                    return {
                        name: item.id.replace(/_input/g, ''),
                        value: item.value === "" || item.value.includes("Seleccione") ? null : item.value
                    };
                });
    }

    /**
     * Función que controla los eventos a ocurrir cuando se da click en botón 
     * cancelar.
     * @returns {undefined}
     */
    function cancelar() {
        let modal = PF('dlgCancelar');
        componentUtils.controlTabkey();
        modal.cfg.onShow = () => componentUtils.controlTabkey.customTabBehavior(["cancelarSi", "cancelarNo"]);
        modal.cfg.onHide = componentUtils.controlTabkey;
        modal.show();
        habilitarFinalizar({enable: false});
    }

    return {
        registrarEvento,
        concluirEvento,
        siguiente,
        onUpdateWizard,
        setUpdateWizard,
        persistirDatosOnAnterior,
        cancelar
    };
})();

/**
 * Función usada para configurar la propiedad action del elemento form, 
 * tal que conserve los valores de los parametros pasados por URL al hacer 
 * submit not ajax.
 * @returns {undefined}
 */
(function setRedirectUrl() {
    setTimeout(() => {
        $('form#formularioRCX').get(0).action = $('form#formularioRCX').get(0).action + window.location.search;
    }, 5000);
})();

/**
 * Función que deshabilita el boton imprimir borrador una vez se descarga el archivo RCD.
 * @returns {void}   
 */
function  mostrarBtn() {
    setTimeout(() => {
        if (document.getElementById("formularioRCX:confitmarImpresion:1").checked) {
            document.getElementById('formularioRCX:impBorrador').disabled = false;
            document.getElementById('formularioRCX:impBorrador').classList.remove('button_disabled');
            document.getElementById('formularioRCX:impBorrador').classList.remove('ui-state-disabled');
            document.getElementById('formularioRCX:impBorrador').classList.add('button_enabled');
        } else {
            document.getElementById('formularioRCX:impBorrador').disabled = true;
            document.getElementById('formularioRCX:impBorrador').classList.remove('button_enabled');
            document.getElementById('formularioRCX:impBorrador').classList.add('ui-state-disabled');
            document.getElementById('formularioRCX:impBorrador').classList.add('button_disabled');
        }
    }, 0);
}

// HU-86 Comienzo
/*
 * Función que deshabilita el botón imprimir borrador en la función de Edición 
 * Seriales una vez se descarga el archivo RCD.
 * @returns {void}   
 */
function  mostrarBtnEdicion() {
    setTimeout(() => {
        if (document.getElementById("formularioRCX:confirmarImpresionEdicion:1").checked) {
            document.getElementById('formularioRCX:impBorradorEdicion').disabled = false;
            document.getElementById('formularioRCX:impBorradorEdicion').classList.remove('button_disabled');
            document.getElementById('formularioRCX:impBorradorEdicion').classList.remove('ui-state-disabled');
            document.getElementById('formularioRCX:impBorradorEdicion').classList.add('button_enabled');
        } else {
            document.getElementById('formularioRCX:impBorradorEdicion').disabled = true;
            document.getElementById('formularioRCX:impBorradorEdicion').classList.remove('button_enabled');
            document.getElementById('formularioRCX:impBorradorEdicion').classList.add('ui-state-disabled');
            document.getElementById('formularioRCX:impBorradorEdicion').classList.add('button_disabled');
        }
    }, 0);
}
// HU-86 Fin

/**
 * Función que deshabilita o habilita los botones del formulario cuando aparece un
 * popup y cuando se va a imprimir borrador.
 * @returns {undefined}  
 */
function habilitarFinalizar( {enable = null, final = false}){
    var buttons = {
        "next": ['formularioRCX:siguienteArriba', 'formularioRCX:siguienteAbajo'],
        "back": ['formularioRCX:anteriorArriba', 'formularioRCX:anteriorAbajo'],
        "cancel": ['formularioRCX:cancelarSL', 'formularioRCX:cancelarCL'],
        "print": ['formularioRCX:impBorrador']
    };

    if (enable === null) {
        var firmaDigitalT = document.getElementById('formularioRCX:registroConFirmaDigital:0');
        var firmaDigitalF = document.getElementById('formularioRCX:registroConFirmaDigital:1');
        var impreso = document.getElementById("formularioRCX:confitmarImpresion:0");

        firmaDigitalT = firmaDigitalT !== null && firmaDigitalT.checked;
        firmaDigitalF = firmaDigitalF !== null && firmaDigitalF.checked;
        impreso = impreso !== null && impreso.checked;

        enable = (firmaDigitalT || firmaDigitalF) && impreso;
    }

    setTimeout(() => {
        for (var typeButton in buttons) {

            var buttonDirection = typeButton !== "back" ?
                    (typeButton === "print" || typeButton === "pspnr" ?
                            'button_disabled' : 'wizzard_next_disabled') :
                    'wizzard_back_disabled';
            var styleClass = typeButton !== "back" ?
                    (typeButton === "print" || typeButton === "pspnr" ?
                            'button_enabled' : 'wizzard_delante') :
                    'wizzard_atras';

            buttons[typeButton].forEach(function (element) {
                if (document.getElementById(element)) {
                    if (typeButton !== "cancel" || !final) {
                        document.getElementById(element).disabled = !enable;
                    }
                    if (typeButton !== "cancel") {
                        document.getElementById(element).classList.remove(enable ? buttonDirection : styleClass);
                        document.getElementById(element).classList.remove(enable ? 'ui-state-disabled' : 'none');

                        document.getElementById(element).classList.add(enable ? styleClass : buttonDirection);
                        document.getElementById(element).classList.add(enable ? 'none' : 'ui-state-disabled');
                    }
                }
            });
        }
        if (document.getElementById("formularioRCX:confitmarImpresion:0") !== null &&
                document.getElementById("formularioRCX:confitmarImpresion:0").checked) {
            $('#formularioRCX\\:cancelarSL')[0].attributes[3].value = "window.location = 'index.jsp'";
            mostrarBtn();
        }
    }, 0);
}

/**
 * Reconfigura la informacion de la navegacion cada que se navega entre pestanias.
 * popup y cuando se va a imprimir borrador.
 * @returns {undefined}
 */
function initializeData( {navigate = true}){
    setTimeout(() => {
        var wizard = PF('wiz');
        var menuWizzard = {};

        //Si existe el elemento wizard configura la variable, usada para 
        //la navegación con click
        if (wizard) {
            setMenu(menuWizzard, wizard, navigate, wizard.currentStep);
        }

        //Selecciona los tabs del wizard les agrega el selector clickear.
        $("div.ui-wizard").find("li").addClass("clickear");

        //Remueve la lista acciones del onclic
        $('.clickear').off('click');

        //Define la funcion a ejectuar en el evento click.
        $('.clickear').click(function () {
            if (menuWizzard[this.title] !== undefined) {
                if (menuWizzard[this.title].acceso) {
                    controlSiguiente.persistirDatosOnAnterior();
                    PF('wiz').loadStep(this.title, true);
                }
            }
        });
    }, 0);
}

/**
 * Función que hace avanzar en wizard.
 * @returns {undefined}   
 */
function btnSiguiente() {
    PF('wiz').next();
}

/**
 * Habilita o deshabilita las pestañas del formulario.
 * @param {type} menuWizzard listado de los tabs del wizard.
 * @param {type} wizard referencia al wizard.
 * @param {type} acceso si se permito acceso.
 * @param {type} currentStep tab actual.
 * @returns {undefined}
 */
function setMenu(menuWizzard, wizard, acceso, currentStep) {
    for (key in wizard.stepControls) {
        menuWizzard[wizard.stepControls[key].title] = wizard.stepControls[key];
        if (acceso) {
            acceso = (wizard.stepControls[key].title !== currentStep ? true : false);
        }
        menuWizzard[wizard.stepControls[key].title].acceso = acceso;

        if (wizard.stepControls.length - 1 === key) {
            break;
        }
    }
}

/**
 * Validador de fecha.
 * @param {string} idFecha
 * @returns {undefined}
 */
function validarFecha(idFecha) {
    var fecha = document.getElementById(idFecha);
    if (fecha) {
        fecha.value = (new Date() <= getDateUser_DateSystem(fecha.value) ? '' : fecha.value);
    }
}

/**
 * Oculta el elemento wizzard_atras.
 */
function hide() {
    $('.wizzard_atras').css('display', 'none');
}

/**
 * Elimina el valor de un campo cuando este es requerido. JSF imprime el ultimo valor del 
 * campo cuando se borra, siendo este campo rquerido. Esta función borra el valor del campo.
 * @param {string} idcampo
 */
function borrarRequirido(idcampo) {
    let label;
    if (idcampo instanceof HTMLInputElement || idcampo instanceof HTMLSelectElement) {
        label = $(`label[for=${idcampo.id.replace(':', '\\:')}]`).get(0);
    } else if (typeof idcampo === 'string') {
        label = document.getElementById(idcampo);
    }
    if (label) {
        label.style.color = '#0d3039';
        label.style.background = 'none';
        if (label.control) {
            label.control.classList.remove('ui-state-error');
        }
    }
}

/**
 * Función que configura los campos asociados como validos.
 * @param {string} apellidoLabel
 * @param {string} nombreLabel
 * @param {string} nacionalidadLabel
 * @param {string} datoPrimerApellido
 * @param {string} datoPrimerNombre
 * @param {string} datoNacionalidad
 */
function  validacionCampo(apellidoLabel, nombreLabel, nacionalidadLabel, datoPrimerApellido, datoPrimerNombre, datoNacionalidad) {
    var apellido = document.getElementById(datoPrimerApellido).value;
    var nombre = document.getElementById(datoPrimerNombre).value;
    var nacionalidad = document.getElementById(datoNacionalidad + '_input').value;


    if (apellido.length > 0)
        borrarRequirido(apellidoLabel);

    if (nombre.length > 0)
        borrarRequirido(nombreLabel);

    if (nacionalidad !== "")
        borrarRequirido(nacionalidadLabel);
}

/**
 * Modifica el campo select cuando tiene error y se modifica el valor del campo
 * por uno valido. 
 * @param {type} widgVar WidgetVar del campo sobre el cual se realizara la modificacion.
 */
function borrarRequeridoInput(widgVar) {
    let element = PF(widgVar);
    if (element) {
        element.jq.removeClass("ui-state-error");
        if (element.jq.get(0) instanceof HTMLInputElement) {
            borrarRequirido(PF(widgVar).jq.get(0));
        } else if (element.input && element.input.get(0) instanceof HTMLSelectElement) {
            element.menuIcon.removeClass("ui-state-error");
            borrarRequirido(element.input.get(0));
        }
    }
}

/**
 * Función que hace scroll a la parte superior de la pantalla.
 */
function goToTop() {
    window.scrollTo({top: 0, behavior: 'smooth'});
}

/**
 * Muestra el modal de gestion validaciones implicado.
 */
function modalValidacionesImplicado() {
    setTimeout(() => {
        PF('idMensajesConfirmacion').show();
        habilitarFinalizar({enable: false});
    }, 10);
    PF('numDocIdentidadFallecidoRCDNuevo').getJQ().val('');
}

/**
 * Muestra el modal de gestion validaciones denunciante.
 */
function modalValidacionesDenunciante() {
    setTimeout(() => {
        PF('idMensajesConfirmacion').show();
        habilitarFinalizar({enable: false});
    }, 10);
    PF('numeroDocDenuncianteRCDNuevo').getJQ().val('');
}

/**
 * Muestra el modal de gestion de documentos repetidos entre el
 * implicado, el denunciante y los testigos. 
 */
function modalValidaciones() {
    setTimeout(() => {
        PF('idMensajesConfirmacion').show();
        habilitarFinalizar({enable: false});
    }, 10);
}

/**
 * Muestra el modal de gestion de documentos repetidos entre el
 * implicado, el denunciante y los testigos.
 */
function modalValidacionNoEncontrado() {
    setTimeout(() => {
        PF('idMensajeRCDNoEncontrado').show();
        habilitarFinalizar({enable: false});
    }, 10);
    PF('numDocIdentidadFallecidoRCDNuevo').getJQ().val('');
}

/**
 * Muestra el modal de gestion de documentos repetidos entre el
 * implicado, el denunciante y los testigos.
 */
function modalValidacionesNotas() {
    setTimeout(() => {
        PF('idMensajesInconsistencias').show();
        habilitarFinalizar({enable: false});
    }, 10);
}

/**
 * Limpia el campo numeroDocDenuncianteRCDNuevo.
 */
function limpiarCampoNumeroDoc() {
    PF('numeroDocDenuncianteRCDNuevo').getJQ().val('');
}

/**
 * Limpia el campo numDocIdentidadFallecidoRCDNuevo.
 */
function limpiarCampoNumeroDocInscrito() {
    PF('numDocIdentidadFallecidoRCDNuevo').getJQ().val('');
}

/**
 * Limpia los campos fechaSentencia y fechaOrden.
 */
function limpiarCampoFechaSentencia() {
    var fechaSentenciaElement = componentUtils.getPFElement('fechaSentencia');
    var fechaOrdenElement = componentUtils.getPFElement('fechaOrden');

    if (fechaSentenciaElement) {
        fechaSentenciaElement.setDate(null);
    }

    if (fechaOrdenElement) {
        fechaOrdenElement.setDate(null);
    }
}

/**
 * Limpia el campo tipoDocpresentadoRcd.
 */
function limpiarCampoDocPresentado() {
    document.getElementById('formId:tipoDocpresentadoRcd').value = '';
}

/**
 * Establece el valor del campo de entrada a vacío. 
 */
function handleAcceptClick() {
    $('#formularioRCX\\:numeroDocDenuncianteRCDNuevo').val('');
}
/**
 * Muestra el modal de gestion de los Testigos y
 * Carga Tipo Documento Testigo Uno.
 */
function modalValidacionesTestigoUno() {
    setTimeout(() => {
        PF('idMensajeTestigosUno').show();
        habilitarFinalizar({enable: false});
    }, 10);
}

/**
 * Muestra el modal de gestion de los Testigos y
 * Carga Tipo Documento Testigo Dos.
 */
function modalValidacionesTestigoDos() {
    setTimeout(() => {
        PF('idMensajeTestigosDos').show();
        habilitarFinalizar({enable: false});
    }, 10);
}

/**
 * Valida Si los testigos son los mismos UNO.
 */
function modalValidacionesTestigosUno() {
    setTimeout(() => {
        PF('idMensajesConfirmacionTestigo').show();
        habilitarFinalizar({enable: false});
    }, 10);
}

/**
 * Valida Si los testigos son los mismos.
 */
function modalValidacionesTestigosDos() {
    setTimeout(() => {
        PF('idMensajesConfirmacionTestigo').show();
        habilitarFinalizar({enable: false});
    }, 10);
}

/**
 * Muestra Alerta Si no existe en la BD.
 */
function modalValidacionesExpedir() {
    setTimeout(() => {
        PF('dlgmensajesConfirmacion').show();
        habilitarFinalizar({enable: false});
    }, 10);
}

/**
* Valida al denunciante.
*/ 
function modalValidacionesExpedirDenunciante() {
     setTimeout(()=>{
        PF('dlgmensajesConfirmacionDen').show();
        habilitarFinalizar({enable: false});
    },10);
}

/**
* Valida el documento presentado.
*/ 
function modalValidacionesExpedirDocPresentado() {
     setTimeout(()=>{
        PF('dlgmensajesConfirmacionDocPres').show();
        habilitarFinalizar({enable: false});
    },10);
}

/**
* Valida el certificado médico.
*/ 
function modalValidacionesExpedirCertMedico() {
     setTimeout(()=>{
        PF('dlgmensajesConfirmacionCertMedico').show();
        habilitarFinalizar({enable: false});
    },10);
}

/**
 * Vacia el número documento testigo uno.
 */
function modalValidacionNoEncontradoTestigoUno() {
    setTimeout(() => {
        PF('idMensajeRCDNoEncontradoTestigoUno').show();
        habilitarFinalizar({enable: false});
    }, 10);
    $('#formularioRCX\\:numeroDocTestigoUnoRCDNuevo').val('');
}

/**
 * Vacia el número documento testigo dos.
 */
function modalValidacionNoEncontradoTestigoDos() {
    setTimeout(() => {
        PF('idMensajeRCDNoEncontradoTestigoDos').show();
        habilitarFinalizar({enable: false});
    }, 10);
    $('#formularioRCX\\:numeroDocTestigoDosRCDNuevo').val('');
}

/**
 * Modal que identifica cuando un serial no ha sido encontrado
 */
function modalValidacionSerialNoEncontrado() {
    setTimeout(() => {
        PF('idMensajeSerialNoEncontrado').show();
        habilitarFinalizar({enable: false});
    }, 10);
}

/**
* Valida el documento presentado.
*/ 
function modalValidacionesExpedirHoraDef() {
     setTimeout(()=>{
        PF('dlgMensajesConfirmacionHoraDef').show();
        habilitarFinalizar({enable: false});
    },10);
}

/**
* Valida el documento presentado.
*/ 
function modalValidacionesExpedirAlertaInscrito() {
     setTimeout(()=>{
        PF('dlgMensajesConfirmacionAlertaInscrito').show();
        habilitarFinalizar({enable: false});
    },10);
}

/**
 * Limpia los campos fechaSentencia y fechaOrden.
 */
function limpiarCampoHoraDefuncion() {
    var horaElement = componentUtils.getPFElement('datosDef_horaDefuncion');
        horaElement.setDate(null);
}

/**
* Valida el documento presentado.
*/ 
function modalValidacionesExpedirFechaDef() {
     setTimeout(()=>{
        PF('dlgMensajesConfirmacionFechaDef').show();
        habilitarFinalizar({enable: false});
    },10);
}

/**
 * Limpia los campos fechaSentencia y fechaOrden.
 */
function limpiarCampoFechaDefuncion() {
    var FechaElement = componentUtils.getPFElement('fechaDefuncion');
        FechaElement.setDate(null);
}

/**
 * Modal para alerta al momento de grabar el registro.
 */
function modalValidacionAlertaGrabar() {
    setTimeout(() => {
        PF('idAlertaGrabacion').show();
        habilitarFinalizar({enable: false});
    }, 10);
}

/**
 * Modal para alerta al momento de grabar el registro Edición.
 */
function modalValidacionAlertaGrabarEdicion() {
    setTimeout(() => {
        PF('idAlertaGrabacionEdicion').show();
        habilitarFinalizar({enable: false});
    }, 10);
}

/**
 * Actualiza los datos del formulario del denunciante para Expedir y reemplazo RCD.
 * @param {type} numero
 * @param {type} nombre1
 * @param {type} nombre2
 * @param {type} apellido1
 * @param {type} apellido2
 * @param {type} particula
 * @param {type} sexo
 * @returns {undefined}
 */
function actualizarCamposDenunciante(numero, nombre1, nombre2, apellido1, apellido2, particula, sexo) {
    $('#formularioRCX\\:numeroDocDenuncianteRCDNuevo').val(numero);
    $('#formularioRCX\\:primerNombreDenuncianteRCDNuevo').val(nombre1);
    $('#formularioRCX\\:segundoNombreDenuncianteRCDNuevo').val(nombre2);
    $('#formularioRCX\\:primerApellidoDenuncianteRCDNuevo').val(apellido1);
    $('#formularioRCX\\:segundoApellidoDenuncianteRCDNuevo').val(apellido2);
    $('#formularioRCX\\:datosDef_particulaDeclarante').val(particula);
    PF('datosDef_particulaDeclarante').selectValue(particula);
} 

/**
 * Actualiza los datos del formulario del inscrito para Expedir y reemplazo RCD.
 * @param {type} numero
 * @param {type} nombre1
 * @param {type} nombre2
 * @param {type} apellido1
 * @param {type} apellido2
 * @param {type} particula
 * @param {type} sexo
 * @returns {undefined}
 */
function actualizarCamposImplicado(numero, nombre1, nombre2, apellido1, apellido2, particula, sexo) {
    $('#formularioRCX\\:numDocIdentidadFallecidoRCDNuevo').val(numero);
    $('#formularioRCX\\:primerNombreFallecidoRCDNuevo').val(nombre1);
    $('#formularioRCX\\:segundoNombreFallecidoRCDNuevo').val(nombre2);
    $('#formularioRCX\\:primerApellidoFallecidoRCDNuevo').val(apellido1);
    $('#formularioRCX\\:segundoApellidoFallecidoRCDNuevo').val(apellido2);
    $('#formularioRCX\\:datosDef_particula').val(particula);
    PF('datosDef_particula').selectValue(particula);
    $('#formularioRCX\\:datosDef_Sexo').val(sexo);
    PF('datosDef_Sexo').selectValue(sexo);
}
/**
 * Actualiza los datos del formulario del testigo Uno para Expedir y reemplazo RCD.
 * @param {type} numero
 * @param {type} nombre1
 * @param {type} nombre2
 * @param {type} apellido1
 * @param {type} apellido2
 * @param {type} particula
 * @param {type} sexo
 * @returns {undefined}
 */
function actualizarCamposTestigoUno(numero, nombre1, nombre2, apellido1, apellido2, particula, sexo) {
    $('#formularioRCX\\:numeroDocTestigoUnoRCDNuevo').val(numero);
    $('#formularioRCX\\:primerNombreTestigoUnoRCDNuevo').val(nombre1);
    $('#formularioRCX\\:segundoNombreTestigoUnoRCDNuevo').val(nombre2);
    $('#formularioRCX\\:primerApellidoTestigoUnoRCDNuevo').val(apellido1);
    $('#formularioRCX\\:segundoApellidoTestigoUnoRCDNuevo').val(apellido2);
    $('#formularioRCX\\:particulaTestigoUnoRCDNuevo').val(particula);
    PF('particulaTestigoUnoRCDNuevo').selectValue(particula);
}
/**
 * Actualiza los datos del formulario del testigo Dos para Expedir y reemplazo RCD.
 * @param {type} numero
 * @param {type} nombre1
 * @param {type} nombre2
 * @param {type} apellido1
 * @param {type} apellido2
 * @param {type} particula
 * @param {type} sexo
 * @returns {undefined}
 */
function actualizarCamposTestigoDos(numero, nombre1, nombre2, apellido1, apellido2, particula, sexo) {
    $('#formularioRCX\\:numeroDocTestigoDosRCDNuevo').val(numero);
    $('#formularioRCX\\:primerNombreTestigoDosRCDNuevo').val(nombre1);
    $('#formularioRCX\\:segundoNombreTestigoDosRCDNuevo').val(nombre2);
    $('#formularioRCX\\:primerApellidoTestigoDosRCDNuevo').val(apellido1);
    $('#formularioRCX\\:segundoApellidoTestigoDosRCDNuevo').val(apellido2);
    $('#formularioRCX\\:particulaTestigoDosRCDNuevo').val(particula);
    PF('particulaTestigoDosRCDNuevo').selectValue(particula);
}
/**
 * Actualiza el serial del formulario de búsqueda para reemplazo RCD.
 * @param {type} serial
 * @returns {undefined}
 */
function actualizarSerial(serial) {
    $('#formularioRCX\\:campoSerial').val(serial);
}

/**
* Valida el numero de caracteres de Notas.
*/ 
function modalNotasCaracteres() {
     setTimeout(()=>{
        PF('idNotasConfirmacion').show();
        habilitarFinalizar({enable: false});
    },10);
}