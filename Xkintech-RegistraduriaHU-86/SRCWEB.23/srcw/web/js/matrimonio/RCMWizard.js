/* global PF */

/**
 * Archivo encargado de gestionar diferentes eventos relacionados con el
 * funcionamiento de los formularios de expedición y reemplazo para RCM.
 * @author Carlos Tafur - Nitolo - 2023/10/30.
 */

/**
 * Función que retorna un objeto con la configuración de los campos en el formulario generarRcm.
 * @returns {elementosGenerarRcmConfig.generarRcm}
 */
function elementosGenerarRcmConfig(){
    const generarRcm = {
        libroVarios: {
            acto: {
                naturaleza: {id: 'libroVarios_NaturalezaCaso'}
            }
        }
    };
    return generarRcm;
}

/**
 * Objeto que contiene funcionalidades generales para interactuar con PrimeFaces y sus elementos
 */
componentUtils = (function(){

    var mensajeId = "";
    let elementToFocus;
    let nombreFormulario = 'mainForm';
    let botonSiguienteAbajo;

    /**
     * Listener para error en las peticiones AJAX hechas con PrimeFaces. 
     * Usado para redireccionar al login cuando ocurra un error en la petición
     * @param {type} elementId
     * @returns {void}
     */ 
    setTimeout(_=>{
        $(document).on('pfAjaxError', function(a,b) {
            if(b.state() === "rejected" && b.status === 900){
                location.href = `${location.origin}/srcw/`;
            }
        });
    },5000);
    
    /**
     * Configura el id del elemento mensaje usado en la vista actual
     * @param {type} msg
     * @returns {undefined}
     */
    function setMensaje(msg){
        mensajeId = msg;
    }
    
    /**
     * Obtiene el ID del mensaje actual
     * @returns {msg|String}
     */
    function getMensajeId(){
        return mensajeId;
    }

    /**
     * Verifica si en la vista se presenta el mensaje de error
     * @returns {Boolean}
     */
    function existeMensajeError(){
        let mensajeElement = $(`#mainForm\\:${mensajeId}  .ui-messages-error`).get(0);
        let mensajeError = mensajeElement ? !(mensajeElement.childNodes.length === 0) : false;
        return mensajeError;
    }

    /**
     * Verifica si en la vista se presenta algú tipo de mensaje
     * @returns {Boolean}
     */
    function existeMensaje(){
        let mensajeElement = $(`#mainForm\\:${mensajeId}`).get(0);
        let mensajeError = mensajeElement ? !(mensajeElement.childNodes.length === 0) : false;
        return mensajeError;
    }

    /**
     * Verifica si se encuentra activo el dialogo modal en la vista
     * @returns {Boolean}
     */
    function existeModal(){
        return $('.ui-widget-overlay').length > 0;
    }

    /**
     * Funcion diseniada para hacer scroll a un elemento dentro del formulario RCM
     * @param {String} elementId ID del elemento dentro del formulario mainForm
     * @returns {void}
     */
    function scrollToElement(elementId){
        var element = $('#mainForm\\:' + elementId);
        if(element.length > 0 && element[0].clientHeight > 0){
            $('html, body').animate({scrollTop: element.offset().top - 10}, 500);
        }
    }

    /**
     * Configura el primer elemento en el que se hace focus y actualiza el valor 
     * del elemento focusable cuando llega al ultimo botón del formulario
     * @param {type} element
     * @returns {undefined}
     */
    function inicioTab(element){
        setTimeout(()=>{
            if(typeof element === 'string'){
                elementToFocus = $(`#${nombreFormulario}\\:${element}`);
                botonSiguienteAbajo = $(`#${nombreFormulario}\\:siguienteAbajo`);
                botonSiguienteAbajo.blur(_=>{
                    elementToFocus.get(0).focus();
                });
                elementToFocus.focus();
            }
        });
    }

    /**
     * Función que retorna la instancia del componente PrimeFaces por ID o widgetvar
     * @param {type} element
     * @returns {widget}
     */
    function getPFElement(element){
        return Object
            .keys(PrimeFaces.widgets)
            .filter(name=>name.includes(element) || PrimeFaces.widgets[name].id.includes(element))
            .map(name=>PF(name))[0];
    }

    /**
     * Funcion que se encarga de controlar el comportamiento de la tecla Tab. 
     * Actualemente se convoca desde HandleFlow metodo.
     * @returns {undefined}
     */
    function controlTabkey(){
        controlTabkey.customTabBehavior = customTabBehavior;
        let botonSiguienteAbajo;
        setTimeout(_=>{
            let listadoElementos = getListadoElementos();
            botonSiguienteAbajo = $(`#${nombreFormulario}\\:siguienteAbajo`);
            setTabBehavior(listadoElementos, botonSiguienteAbajo, getListadoElementos);
        }, 0);

        /**
         * Obtiene el listado de elementos enfocables en la vista actual
         * @returns {$(elementos)}
         */
        function getListadoElementos(){
            let filtroInput = 'input[type="text"]:not([disabled]):not([class="ui-selectonemenu-filter ui-inputfield ui-inputtext ui-widget ui-state-default ui-corner-all"])';
            let filtroTextArea = 'textarea:not([disabled])';
            let filtroCheckBox = 'input[type="checkbox"]:not([disabled]):not([class="ui-selectonemenu-filter ui-inputfield ui-inputtext ui-widget ui-state-default ui-corner-all"])';
            let elementos = $(`${filtroInput}, ${filtroTextArea}, ${filtroCheckBox}`);

            return elementos;
        }

        /**
         * Configura el comportamiento del tab usando el listado de elementos enfocables y el botón final,
         * con el que se retorna al primer elemento enfocable
         * @param {type} elementos Listado de elementos enfocables en la vista actual
         * @param {type} botonFinal elemento JQuery del formulario
         * @param {type} listadoGetter función que retorna elementos enfocables
         * @returns {undefined}
         */
        function setTabBehavior(elementos, botonFinal, listadoGetter){
            if(elementos.length > 0){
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
         * ID de elementos enfocables para usarlos como elemento inicial y final del tabBehavior
         * @param {type} selectors Array de ID de elementos enfocables. El último elemento hará la función del boton siguiente
         * @returns {undefined}
         */
        function customTabBehavior(selectors){
            let listadoGetter = ()=>selectors
                .map(element=>componentUtils.getPFElement(element).getJQ())
                .reduce((prev, curr)=>prev.add(curr));
            let elementos = listadoGetter();
            let botonFinal = elementos[elementos.length-1];
            setTabBehavior(elementos, $(botonFinal), listadoGetter);
        }
    }

    /**
     * Función para enfocar en un componente PF
     * @param {type} nextElement ID del elemento al cual enfocar
     * @param {type} currentElement ID del elemento actual. Usado cuando debe ocurrir un tab diferido por petición AJAX
     * @returns {undefined}
     */
    function focusToElement(nextElement, currentElement){
        setTimeout(()=>{
            let element, jqElement, currentEl, delayedFocus;
            let delay = 10;
            if(currentEl = getPFElement(currentElement)){
                delayedFocus = currentEl.delayedBlur;
                delay = currentEl && delayedFocus ? 200 : delay;
                currentEl.delayedBlur = false;
            }

            if((nextElement && !currentElement) || (currentElement && delayedFocus)){
                setTimeout(()=>{
                    if(element = getPFElement(nextElement)){
                        if(element.getJQ().hasClass('ui-selectonemenu')){
                            element.focus();
                        }else if(element.getJQ().hasClass('ui-inputfield')){
                            element.getJQ().focus();
                        }else if(PrimeFaces.widget.Calendar.prototype === element.__proto__){
                            element.input.focus();
                        }
                    }
                },delay);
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
 * OBjeto que agrega controles adicionales a los elementos del formulario
 * @type elementosGenerarRcmConfig.generarRcm
 */
formularioController = (function(){
    /**
     * ID del formulario
     * @type String
     */
    let formId = "mainForm";

    /**
     * Retorna una lista de elementos JQuery en función de un array de id de elementos a recuperar
     * @param {type} elements Array de ID de elementos
     * @returns {unresolved}
     */
    function getJQList(elements){
        return elements
            .map(item=>resolveId.call(this, item))
            .map(item=>`#${formId}\\:${item}`)
            .map(item=>$(item));
    }

    /**
     * Resuelve el ID del elemento
     * @param {type} item ID del elemento
     * @returns {generarRcmformularioController.id}
     */
    function resolveId(item){
        return item === "@this" ? this.id : item;
    }
    
    //Configuracion de funciones
    let generarRcm = elementosGenerarRcmConfig();
  
    return generarRcm;
})();

/**
 * Objeto para manejar acciones y eventos generales en todos los componentes
 * @type componentController
 */
componentController = (function(){
    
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
     * Regex para seleccionar  los elementos "|" y "=". Usados en la creación de las notas
     * @type RegExp
     */
    const PIPE_EQ_REGEX = /\||=/g;
    
    /**
     * Función que hace scroll a un mensaje de error cuando se completa una llamada a una petición AJAX
     * @param {type} accionPost callback a ejecutar despues de hacer la validación onComplete.
     * @returns {undefined}
     */
    function onComplete(accionPost=null){
        let existeMensaje = componentUtils.existeMensaje();
        if(existeMensaje){
            componentUtils.scrollToElement(componentUtils.getMensajeId());
        }

        if(accionPost){
            accionPost(existeMensaje);
        }
    }
    /**
     * Limpia los campos
     * @returns {undefined}
     */
    function limpiarCampos(){
        updaterInput();
    }
    
    /**
     * Función usada para limpiar el valor de un campo tipo Input
     * @param {type} element referencia HTMLInput del elemento
     * @returns {undefined}
     */
    function sanitizar(element){
        element.min = 0;
        element.previousValue = element.value;
        element.oninput = sanitizeValue;
        element.maxLength = 20;
    }

    /**
     * Muestra o no el label de un campo como error si no tiene valor
     * @param {type} element ID del element
     * @returns {undefined}
     */
    function configurarErrorEnLabel(element){
        let existeErrorLabel = $(`label[for=${element.id.replace(':', '\\:')}]`);
        if(!element.value || element.value === ""){
            existeErrorLabel.addClass('ui-state-error');
        }else{
            existeErrorLabel.removeClass('ui-state-error');
        }
    }

    /**
     * Sanitiza el valor ingresado en un campo HtmlInput
     * @param {type} element element a sanitizar
     * @param {type} regex valor REGEX de caracteres a limpiar
     * @returns {undefined}
     */
    function sanitizarString(element, regex=NUMERICO_REGEX){
        element.oninput = function() {
            this.value = this.value.replace(regex, '').toUpperCase().trimStart();
        };
        element.onblur = function() {
            this.value = this.value.trimEnd();
        };
    }

    /**
     * Sanitiza el valor de un campo dependiendo si es numerico o texto
     * @returns {generarRcmcomponentController.sanitizeValue}
     */
    function sanitizeValue() {
        if (this.type === 'number') {
            if (this.value === "" || /e/g.test(this.value)) {
                if (event.data) {
                    this.value = this.previousValue;
                }
            }

            if(!(event instanceof InputEvent)){
                this.value = this.previousValue;
            }

        } else if (this.type === 'text') {
            this.value = this.value.replace(NO_ALFANUMERICO_REGEX, '').toUpperCase();
        }
        this.value = this.value.substr(0,20);
        this.previousValue = this.value;
    }

    /**
     * Función usada en los elementos SelectOneMenu para filtrar las listas
     * @param {type} b valor de la lista
     * @param {type} a valor de búsqueda o filtro
     * @returns {Boolean} Verdadero si el valor de búsqueda se encuentra en el elemento de la lista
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
 * Funcion que se ejecuta cada vez que se completa una llamada AJAX
 * @type  ajaxStatusCtrl
 */
var ajaxStatusCtrl = (function(){
    function onSuccess(){
        PF('statusDialog').hide(); 
        habilitarFinalizar({enable: true});
        
        /**
         * Configuración de los elementos SelectOneMenu del formulario, asociando comportamientos
         * en al pulsar Esc, búsqueda de elemmentos y comportamiento de TAB diferido
         * @returns {undefined}
         */
        setTimeout(()=>{ },0);
    }
    return{
        onSuccess
    };
})();

/**
 * Objeto que controla el comportamiento del controlSiguiente
 * @type controlSiguiente
 */
var controlSiguiente = (function(){
    /**
     * Listado de acciones encoladas antes de dar siguiente
     * @type Array
     */
    var accionesEnCola = [];
    
    /**
     * Variable que indica el evento siguiente se encuntra pendiente
     * @type Boolean
     */
    var siguienteEstaPendiente = false;
    
    /**
     * Variable que indica si se debe o no actualizar el wizard
     * @type Boolean
     */
    var actualizarWizard = false;
    
    /**
     * Variable que referencia el callback a llamar despues de llamar al siguiente
     * @returns {undefined}
     */
    const callbackSiguiente = btnSiguiente;
    
    /**
     * Registra un evento que se ejecuta antes de hacer siguiente
     * @param {type} id
     * @returns {undefined}
     */
    function registrarEvento(id){
        accionesEnCola.push(id);
    }

    /**
     * Concluye el evento registrado y si no hay mas eventos en cola ejecuta el siguiente
     * @param {type} id ID del evento a cuncluir
     * @returns {undefined}
     */
    function concluirEvento(id){
        accionesEnCola.splice(accionesEnCola.indexOf(id),1);
        let noHayEventosCola = accionesEnCola.length === 0;
        if(noHayEventosCola){
            setTimeout(_=>{
                if(siguienteEstaPendiente && !componentUtils.existeMensaje() && !componentUtils.existeModal()){
                    siguiente();
                }else{
                    siguienteEstaPendiente = false;
                }
            });
        }
    }
    
    /**
     * Función que hace siguiente en el wizard. Si hay evntos en cola no ejecuta el siguiente
     * @param {type} ev evento ejecutado: Click
     * @returns {Boolean}
     */
    function siguiente(ev = null){
        let hacerClick = false;
        if(accionesEnCola.length === 0){
            siguienteEstaPendiente = false;
            callbackSiguiente();
            hacerClick = true;
        }else{
            siguienteEstaPendiente = true;
        }

        return hacerClick;
    }
    
    /**
     * define si el wizard deber ser actualizado
     * @returns {undefined}
     */
    function setUpdateWizard(){
        actualizarWizard = true;
    }
    
    /**
     * Función llamada cuando se ha avanzado al nuevo tab en el formulario que ejecuta el updateWizard
     * @returns {undefined}
     */
    function onUpdateWizard(){
        if(actualizarWizard){
            if(!componentUtils.existeMensajeError()){
                updateWizard();
            }
        }
        actualizarWizard = false;
    }
    
    /**
     * Guarda los datos de los elementos en la vista actual cuando se da click en anterior
     * @returns {undefined}
     */
    function persistirDatosOnAnterior() {
        $("input[name^='mainForm\\:'], select[name^='mainForm\\:']")
                .toArray()
                .filter(item => !item.id.includes('focus') && !item.id.includes('filter'))
                .map(item => {
                    return {
                        name: item.id.replace(/_input/g, ''),
                        value: item.value === "" || item.value.includes("Seleccione") ? null : item.value
                    }
                });
    }
    
    /**
     * Función que controla los eventos a ocurrir cuando se da click en botón cancelar
     * @returns {undefined}
     */
    function cancelar(){
        let modal = PF('dlgCancelar');
        componentUtils.controlTabkey();
        modal.cfg.onShow = ()=>componentUtils.controlTabkey.customTabBehavior(["cancelarSi", "cancelarNo"]);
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
 * Funcion usada para configurar la propiedad action del elemento form, 
 * tal que conserve los valores de los parametros pasados por URL al hacer submit not ajax
 * @returns {undefined}
 */
(function setRedirectUrl(){
    setTimeout(()=>{
        $('form#mainForm').get(0).action = $('form#mainForm').get(0).action + window.location.search;
    }, 5000);
})();

/**
* Funcion que deshabilita el boton imprimir borrador una vez se descarga el archivo RCM
* @returns {void}
*/
function  mostrarBtn(){
    setTimeout(()=>{
        if(document.getElementById("mainForm:confitmarImpresion:1").checked){
            document.getElementById('mainForm:impBorrador').disabled = false;
            document.getElementById('mainForm:impBorrador').classList.remove('button_disabled');
            document.getElementById('mainForm:impBorrador').classList.remove('ui-state-disabled');
            document.getElementById('mainForm:impBorrador').classList.add('button_enabled');
        }else{
            document.getElementById('mainForm:impBorrador').disabled = true;
            document.getElementById('mainForm:impBorrador').classList.remove('button_enabled');
            document.getElementById('mainForm:impBorrador').classList.add('ui-state-disabled');
            document.getElementById('mainForm:impBorrador').classList.add('button_disabled');
        }
    },0);
}

/**
* Función que deshabilita el botón imprimir borrador en la función de Edición 
* Seriales una vez se descarga el archivo RCM.
* Creado para la HU-86
* @returns {void}   
*/  
function  mostrarBtnEdicion(){
    setTimeout(()=>{
        if(document.getElementById("mainForm:confirmarImpresionEdicion:1").checked){
            document.getElementById('mainForm:impBorradorEdicion').disabled = false;
            document.getElementById('mainForm:impBorradorEdicion').classList.remove('button_disabled');
            document.getElementById('mainForm:impBorradorEdicion').classList.remove('ui-state-disabled');
            document.getElementById('mainForm:impBorradorEdicion').classList.add('button_enabled');
        }else{
            document.getElementById('mainForm:impBorradorEdicion').disabled = true;
            document.getElementById('mainForm:impBorradorEdicion').classList.remove('button_enabled');
            document.getElementById('mainForm:impBorradorEdicion').classList.add('ui-state-disabled');
            document.getElementById('mainForm:impBorradorEdicion').classList.add('button_disabled');
        }
    },0);
}

/**
 * Funcion que deshabilita o habilita los botones del formulario cuando aparece un
 * popup y cuando se va a imprimir borrador.
 * @param {boolean} enable
 * @returns {undefined}
 */
function habilitarFinalizar({enable = null, final = false}){
    var buttons = {
        "next"  : ['mainForm:siguienteArriba'  ,'mainForm:siguienteAbajo'],
        "back"  : ['mainForm:anteriorArriba','mainForm:anteriorAbajo'],
        "cancel": ['mainForm:cancelarSL', 'mainForm:cancelarCL'],
        "print" : ['mainForm:impBorrador']
    };
    
    if(enable === null){
        var firmaDigitalT = document.getElementById('mainForm:registroConFirmaDigital:0');
        var firmaDigitalF = document.getElementById('mainForm:registroConFirmaDigital:1');
        var impreso = document.getElementById("mainForm:confitmarImpresion:0");
        
        firmaDigitalT = firmaDigitalT !== null && firmaDigitalT.checked;
        firmaDigitalF = firmaDigitalF !== null && firmaDigitalF.checked;
        impreso = impreso !== null && impreso.checked;

        enable = (firmaDigitalT || firmaDigitalF) && impreso;
    }
    
    setTimeout(()=>{
        for(var typeButton in buttons){
            
            var buttonDirection = typeButton !== "back" ? 
                    (typeButton === "print"  || typeButton === "pspnr" ? 
                        'button_disabled' : 'wizzard_next_disabled') :
                    'wizzard_back_disabled';
            var styleClass = typeButton !== "back" ? 
                    (typeButton === "print" || typeButton === "pspnr" ? 
                        'button_enabled' : 'wizzard_delante') : 
                    'wizzard_atras';
            
            buttons[typeButton].forEach(function(element){
            if(document.getElementById(element)){
                if(typeButton !== "cancel" || !final){
                document.getElementById(element).disabled = !enable;
                }
                if (typeButton !== "cancel"){
                    document.getElementById(element).classList.remove( enable ? buttonDirection : styleClass);
                    document.getElementById(element).classList.remove( enable ? 'ui-state-disabled': 'none');

                    document.getElementById(element).classList.add( enable ? styleClass : buttonDirection);
                    document.getElementById(element).classList.add( enable ? 'none' : 'ui-state-disabled');
                }
            }
            });
        }
        if(document.getElementById("mainForm:confitmarImpresion:0") !== null &&
                document.getElementById("mainForm:confitmarImpresion:0").checked){
            $('#mainForm\\:cancelarSL')[0].attributes[3].value = "window.location = 'index.jsp'";
            mostrarBtn();
        }
    },0);
}

/**
 * Reconfigura la informacion de la navegacion cada que se navega entre pestanias.
 * 
 * @param {type} navigate indica si sobre la pestnia en la cual se encuentra se
 * permite navegar o no.
 * @returns {undefined}
 */
function initializeData({navigate = true}){
    setTimeout(()=>{
        var wizard = PF('wiz');
        var menuWizzard = {};

        //Si existe el elemento wizard configura la variable menÃƒÂº, usada para la navegaciÃƒÂ³n con click
        if (wizard) {
            setMenu(menuWizzard, wizard, navigate, wizard.currentStep);
        }

        //Selecciona los tabs del wizard les agrega el selector clickear
        $("div.ui-wizard").find("li").addClass("clickear");

        //Remueve la lista acciones del onclic
        $('.clickear').off('click');
        
        //Define la funcion a ejectuar en el evento click
        $('.clickear').click(function () {
            if (menuWizzard[this.title] !== undefined) {
                if (menuWizzard[this.title].acceso) {
                    controlSiguiente.persistirDatosOnAnterior();
                    PF('wiz').loadStep(this.title, true);
                }
            }
        });
    },0);
}

/**
 * Funcion que hace avanzar en wizard
 * @returns {undefined}
 */
function btnSiguiente() {
        PF('wiz').next();
  }  

/**
 * Habilita o deshabilita las pestañas del formulario
 * @param {type} menuWizzard listado de los tabs del wizard
 * @param {type} wizard referencia al wizard
 * @param {type} acceso si se permito acceso
 * @param {type} currentStep tab actual
 * @returns {undefined}
 */
function setMenu(menuWizzard, wizard, acceso, currentStep) {
    for (key in wizard.stepControls) {
        menuWizzard[wizard.stepControls[key].title] = wizard.stepControls[key];
        if (acceso) {
            acceso = (wizard.stepControls[key].title !== currentStep ? true : false);
        }
        menuWizzard[wizard.stepControls[key].title].acceso = acceso;
        
        if(wizard.stepControls.length-1 == key){
            break;
        }
    }
}

/**
 * Validador de fecha
 * @param {type} idFecha
 * @returns {undefined}
 */
function validarFecha(idFecha){
    var fecha = document.getElementById(idFecha);
    if (fecha){
        fecha.value = (new Date() <= getDateUser_DateSystem(fecha.value) ? '': fecha.value)
    }
}

/**
 * Oculta el elemento wizzard_atras
 * @returns {undefined}
 */
function hide() {
    $('.wizzard_atras').css('display', 'none');
}

/**
 * Elimina el valor de un campo cuando este es requerido. JSF imprime el ultimo valor del 
 * campo cuando se borra, siendo este campo rquerido. Esta función borra el valor del campo
 * @param {type} idcampo
 * @returns {undefined}
 */
function borrarRequirido(idcampo) {
    let label;
    if(idcampo instanceof HTMLInputElement || idcampo instanceof HTMLSelectElement){
        label = $(`label[for=${idcampo.id.replace(':', '\\:')}]`).get(0);
    }else if(typeof idcampo === 'string'){
        label = document.getElementById(idcampo);
    }
    if (label){
        label.style.color = '#0d3039';
        label.style.background = 'none';
        if(label.control){
            label.control.classList.remove('ui-state-error');
        }   
    }   
}

/**
 * Modifica el campo select cuando tiene error y se modifica el valor del campo por uno valido.
 * @param {type} widgVar WidgetVar del campo sobre el cual se realizara la modificacion.
 * @returns {undefined}
 */
function borrarRequeridoInput(widgVar){
    let element = PF(widgVar);
    if(element){
        element.jq.removeClass("ui-state-error");
        if(element.jq.get(0) instanceof HTMLInputElement){
            borrarRequirido(PF(widgVar).jq.get(0));
        }else if(element.input && element.input.get(0) instanceof HTMLSelectElement){
            element.menuIcon.removeClass("ui-state-error");
            borrarRequirido(element.input.get(0));
        }  
    }
}

/**
 * Función que hace scroll a la parte superior de la pantalla.
 * @returns {undefined}
 */
function goToTop() {
     window.scrollTo({top: 0, behavior: 'smooth'});
}

/**
 * Muestra el modal de contrayentes con RCM valido.
 * @returns {undefined}
 */
function modalEstadoCivilDiferente() {
    setTimeout(()=>{
        PF('dlgEstadoContrayentes').show();
        habilitarFinalizar({enable: false});
    },10);
}

/**
 * Muestra el modal de gestión de nota complementaria RCM.
 * @returns {undefined}
 */
function modalInformacionContrayentes() {
     setTimeout(()=>{
        PF('dlgInformativoNotaComplementara').show();
        habilitarFinalizar({enable: false});
    },10);
}

/**
 * Muestra el modal de nota de divorcio de contrayente.
 * @returns {undefined}
 */
function modalNotaDivorcioContrayente() {
     setTimeout(()=>{
        PF('dlgConfirmacionDivorcioEl').show();
        habilitarFinalizar({enable: false});
    },10);    
}

/**
 * Muestra el modal de nota de divorcio de la contrayente.
 * @returns {undefined}
 */
function modalNotaDivorcioLaContrayente() {
     setTimeout(()=>{
        PF('dlgConfirmacionDivorcioElla').show();
        habilitarFinalizar({enable: false});
    },10);    
}

/**
 * Muestra el modal de agregar hijos legítimos.
 * @returns {undefined}
 */
function modalHijos() {
     setTimeout(()=>{
        PF('idHijosDlg').show();
        habilitarFinalizar({enable: false});
    },10);    
}
/**
 * Actualiza los datos del formulario para Expedir y Reemplazo RCM el denunciante.
 * @param nombre1 Nombre uno del denunciante.
 * @param nombre2 Nombre dos del denunciante.
 * @param apellido1 Apellido uno del denunciante.
 * @param apellido2 Apellido dos del denunciante.
 */
function actualizarCampoDocumento(nombre1, nombre2, apellido1, apellido2) {
    borrarRequirido('labelNumDocDec');
    borrarRequirido('labelApellidoUnoDec');
    borrarRequirido('labelApellidoDosDec');
    borrarRequirido('labelNombreUnoDec');
    borrarRequirido('labelNombreDosDec');
    
    $('#mainForm\\:primerNombreDeclaranteRCMNuevo').val(nombre1);
    $('#mainForm\\:segundoNombreDeclaranteRCMNuevo').val(nombre2);
    $('#mainForm\\:primerApellidoDeclaranteRCMNuevo').val(apellido1);
    $('#mainForm\\:segundoApellidoDeclaranteRCMNuevo').val(apellido2);
}

/**
 * Actualiza los datos correspondientes a el contrayente en la vista Expedir y Reemplazo.
 * @param nombre1 Obtiene nombre uno de el contrayente.
 * @param nombre2 Obtiene nombre dos de el contrayente.
 * @param apellido1 Obtiene apellido uno de el contrayente.
 * @param apellido2 Obtiene apellido dos de el contrayente.
 * @param fecha Obtiene la fecha de nacimiento de el contrayente.
 */
function actualizarCampoDocumentoContrayente(nombre1, nombre2, apellido1, apellido2, fecha) {
    borrarRequirido('labelNumDoc');
    borrarRequirido('labelPrimerApellido');
    borrarRequirido('labelSegundoApellido');
    borrarRequirido('labelPrimerNombre');
    borrarRequirido('labelSegundoNombre');
    borrarRequirido('labelFechaCalendarNacimiento');
    
    $('#mainForm\\:primerNombreElContrayenteRCMNuevo').val(nombre1);
    $('#mainForm\\:segundoNombreElContrayenteRCMNuevo').val(nombre2);
    $('#mainForm\\:primerApellidoElContrayenteRCMNuevo').val(apellido1);
    $('#mainForm\\:segundoApellidoElContrayenteRCMNuevo').val(apellido2);
    $('#mainForm\\:fechaNacimientoROElContrayenteRCMNuevo').val(fecha);
    $('#mainForm\\:fechaNacimientoElContrayenteRCMNuevo_input').val(fecha); 
}
/**
 * Actualiza los datos correspondientes a la contrayente en la vista Expedir y Reemplazo.
 * @param nombre1 Obtiene nombre uno de la contrayente.
 * @param nombre2 Obtiene nombre dos de la contrayente.
 * @param apellido1 Obtiene apellido uno de la contrayente.
 * @param apellido2 Obtiene apellido dos de la contrayente.
 * @param fecha Obtiene la fecha de nacimiento de la contrayente.
 */
function actualizarCampoDocumentoLaContrayente(nombre1, nombre2, apellido1, apellido2, fecha) {
    borrarRequirido('labelNumDocLa');
    borrarRequirido('labelPrimerApellidoLa');
    borrarRequirido('labelSegundoApellidoLa');
    borrarRequirido('labelPrimerNombreLa');
    borrarRequirido('labelSegundoNombreLa');
    borrarRequirido('labelFechaCalendarNacimientoLa');
    
    $('#mainForm\\:primerNombreLaContrayenteRCMNuevo').val(nombre1);
    $('#mainForm\\:segundoNombreLaContrayenteRCMNuevo').val(nombre2);
    $('#mainForm\\:primerApellidoLaContrayenteRCMNuevo').val(apellido1);
    $('#mainForm\\:segundoApellidoLaContrayenteRCMNuevo').val(apellido2);
    $('#mainForm\\:fechaNacimientoROLAContrayenteRCMNuevo').val(fecha);
    $('#mainForm\\:fechaNacimientoLaContrayenteRCMNuevo_input').val(fecha);
}

