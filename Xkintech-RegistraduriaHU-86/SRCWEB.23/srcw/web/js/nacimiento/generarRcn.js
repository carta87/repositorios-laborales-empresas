
/* global InputEvent */

//let PF, PrimeFaces;

/**
 * Función que retorna un objeto con la configuración de los campos en el formulario generarRcn.
 * @returns {elementosGenerarRcnConfig.generarRcn}
 */
function elementosGenerarRcnConfig(){
    const generarRcn = {
        nacimiento:{
            padre:{
                documento:{id: "datosPadre_numeroDocumento"},
                claseDoc: {id: 'datosPadre_tipoDocumento'},
                primerApellido:{id: 'datosPadre_primerApellido'},
                segundoApellido: {id: "datosPadre_segundoApellido"},
                primerNombre:{id: "datosPadre_primerNombre"},
                segundoNombre: {id: "datosPadre_segundoNombre"},
                primeraNacionalidad: {id: "datosPadre_primeraNacionalidad"},
                segundaNacionalidad: {id: "datosPadre_segundaNacionalidad"}
            },
            madre:{
                documento:{id: "datosMadre_numeroDocumento"},
                claseDoc: {id: 'datosMadre_tipoDocumento'},
                primerApellido:{id: 'datosMadre_primerApellido'},
                segundoApellido: {id: "datosMadre_segundoApellido"},
                primerNombre: {id: "datosMadre_primerNombre"},
                particula: {id: 'datosMadre_particula'},
                segundoNombre: {id: "datosMadre_segundoNombre"},
                primeraNacionalidad: {id: "datosMadre_primeraNacionalidad"},
                segundaNacionalidad: {id: "datosMadre_segundaNacionalidad"}
            },
            inscrito: {
                claseDoc:{id: "datosNac_tipoDocumento"},
                documento:{id: "datosNac_numeroDocumento"},
                primerApellido:{id: 'datosNac_primerApellido'},
                particula:{id: 'datosNac_particula'},
                segundoApellido: {id: "datosNac_segundoApellido"},
                primerNombre: {id: "datosNac_primerNombre"},
                segundoNombre: {id: "datosNac_segundoNombre"},
                sexo: {id: "datosNac_Sexo"},
                pais: {id: "datosNac_paisNacimiento"},
                departamento: {id: "datosNac_deptoNacimiento"},
                municipio: {id: "datosNac_municipioNacimiento"},
                corregimiento: {id: "datosNac_corregimientoNacimiento"},
                fechaNacimiento: {id:"datosNac_fechaNacimiento"},
                horaNacimiento: {id: "datosNac_horaNacimiento"},
                grupoSanguineo: {id: "datosNac_grupoSanguineo"},
                rh: {id: "datosNac_factorRh"},
                filiacion: {id: 'datosNac_tipoFiliacion'},
                primeraNacionalidad: {id: 'datosNac_primeraNacionalidad'},
                segundaNacionalidad: {id: 'datosNac_segundaNacionalidad'}
            },
            detalleReconocimiento: {
                reconocimiento: {id: 'datosNac_reconocimientoPaterno'}
            }
        },
        denunciante:{
            tipoDenunciante:{id: 'denunc_tipoDenunciante'},
            usarDatosDe: {id: 'datosDe'},
            natural:{
                claseDoc: {id: "denuncNat_claseDocIdent"},
                documento: {id: 'denuncNat_docIdentidad'},
                primerApellido: {id: 'denuncNat_primerApellido'},
                primerNombre: {id: 'denuncNat_primerNombre'},
                particula: {id: 'denuncNat_particula'},
                segundoApellido: {id: 'denuncNat_segundoApellido'},
                segundoNombre: {id: 'denuncNat_segundoNombre'}
            },
            juridico: {
                tipo: {id: 'denuncJur_tipoDeclarante'}
            }
        },
        documentoPresentado: {
            tipo: {id: 'docAnt_tipoDocumento'},
            testigo1: {
                documento: {id: "primerTest_docIdentidad"},
                primerApellido: {id: "primerTest_primerApellido"},
                segundoApellido: {id: "primerTest_segundoApellido"},
                primerNombre: {id: "primerTest_primerNombre"},
                segundoNombre: {id: "primerTest_segundoNombre"},
                particula: {id: 'datosT1_particula'},
                claseDoc: {id: 'primTest_claseDocIdent'}
            },
            testigo2: {
                documento: {id: "segundoTest_docIdentidad"},
                primerApellido: {id: "segundoTest_primerApellido"},
                segundoApellido: {id: "segundoTest_segundoApellido"},
                primerNombre: {id: "segundoTest_primerNombre"},
                segundoNombre: {id: "segundoTest_segundoNombre"},
                particula: {id: 'segundoTest_particula'},
                claseDoc: {id: 'segundoTest_claseDocIdent'}
            }
        },
        libroVarios: {
            acto: {
                naturaleza: {id: 'libroVarios_NaturalezaCaso'}
            }
        },
        dialogos: {
            dlgParticula: {
                id: "dlgParticula",
                aceptar: {}
            },
            existeRcn:{
                id:'idMensageExisteRcn',
                aceptar: {}
            },
            dobleNafs:{
                id:'idMensageDobleNaf',
                aceptar: {}
            }
            
        }
    };

    //Configuración de elementos a actualizar
    let inscrito = generarRcn.nacimiento.inscrito;
    let padre = generarRcn.nacimiento.padre;
    let madre = generarRcn.nacimiento.madre;

    //Configuración de referencia a objeto parental
    Object.values(inscrito).map(e=>e.parental = inscrito);
    Object.values(padre).map(e=>e.parental = padre);
    Object.values(madre).map(e=>e.parental = madre);

    /**
     * ElementsToUpdate: cuando ocurre un evento en un componente del formulario estos elementos asociados 
     * son afectados por la acción
     */
    inscrito.claseDoc.elementsToUpdate = Object
        .values(generarRcn.nacimiento.inscrito)
        .filter(e=>e.id !== generarRcn.nacimiento.inscrito.claseDoc.id)
        .map(e=>e.id);

    /**
     * Elementos que se deben habilitar frente a una acción en claseDoc de inscrito
     */
    inscrito.claseDoc.elementosHabilitados = [
        inscrito.pais,
        inscrito.departamento,
        inscrito.municipio,
        inscrito.corregimiento,
        inscrito.fechaNacimiento,
        inscrito.horaNacimiento,
        inscrito.grupoSanguineo,
        inscrito.rh,
        inscrito.filiacion,
        inscrito.primeraNacionalidad,
        inscrito.segundaNacionalidad
    ].map(e=>e.id);
    
    padre.documento.elementsToUpdate = [
        padre.primerApellido,
        padre.segundoApellido,
        padre.primerNombre,
        padre.segundoNombre,
        padre.primeraNacionalidad,
        padre.segundaNacionalidad
    ].map(e=>e.id);

    padre.primerApellido.elementsToUpdate = [
        "@this",
        padre.documento.id,
        madre.documento.id,
        madre.primerApellido.id
    ];

    padre.claseDoc.elementsToUpdate = [
        padre.documento,
        padre.primerApellido,
        padre.segundoApellido,
        padre.primerNombre,
        padre.segundoNombre,
        padre.primeraNacionalidad,
        padre.segundaNacionalidad
    ].map(e=>e.id);

    padre.claseDoc.elementosHabilitados = [];

    
    madre.documento.elementsToUpdate = [
        madre.primerApellido,
        madre.segundoApellido,
        madre.primerNombre,
        madre.segundoNombre,
        madre.particula,
        madre.primeraNacionalidad,
        madre.segundaNacionalidad
    ].map(e=>e.id);

    madre.claseDoc.elementsToUpdate = [
        madre.documento,
        madre.primerApellido,
        madre.segundoApellido,
        madre.primerNombre,
        madre.segundoNombre,
        madre.particula,
        madre.primeraNacionalidad,
        madre.segundaNacionalidad
    ].map(e=>e.id);
    
    madre.claseDoc.elementosHabilitados = [];

    madre.primerApellido.elementsToUpdate = [
        "@this",
        generarRcn.nacimiento.madre.documento.id,
        generarRcn.nacimiento.padre.documento.id,
        generarRcn.nacimiento.padre.primerApellido.id
    ];

    let denuncianteNatural = generarRcn.denunciante.natural;
    Object.values(denuncianteNatural).map(e=>e.parental = denuncianteNatural);
    
    generarRcn.denunciante.tipoDenunciante.elementsToUpdate = [
        generarRcn.denunciante.usarDatosDe.id,
        denuncianteNatural.claseDoc.id,
        denuncianteNatural.documento.id,
        denuncianteNatural.primerApellido.id,
        denuncianteNatural.primerNombre.id,
        generarRcn.denunciante.juridico.tipo.id
    ];

    denuncianteNatural.documento.elementsToUpdate = [
        denuncianteNatural.primerApellido,
        denuncianteNatural.segundoApellido,
        denuncianteNatural.primerNombre,
        denuncianteNatural.segundoNombre,
        denuncianteNatural.particula
    ].map(e=>e.id);

    let testigo1 = generarRcn.documentoPresentado.testigo1;
    Object.values(testigo1).map(e=>e.parental = testigo1);

    testigo1.documento.elementsToUpdate = [
        testigo1.documento,
        testigo1.primerApellido,
        testigo1.segundoApellido,
        testigo1.primerNombre,
        testigo1.segundoNombre,
        testigo1.particula
    ].map(e=>e.id);

    testigo1.claseDoc.elementsToUpdate = [
        testigo1.documento,
        testigo1.primerApellido,
        testigo1.segundoApellido,
        testigo1.primerNombre,
        testigo1.segundoNombre,
        testigo1.particula
    ].map(e=>e.id);

    let testigo2 = generarRcn.documentoPresentado.testigo2;
    Object.values(testigo2).map(e=>e.parental = testigo2);
    testigo2.documento.elementsToUpdate = [
        testigo2.documento,
        testigo2.primerApellido,
        testigo2.segundoApellido,
        testigo2.primerNombre,
        testigo2.segundoNombre,
        testigo2.particula
    ].map(e=>e.id);

    testigo2.claseDoc.elementsToUpdate = [
        testigo2.documento,
        testigo2.primerApellido,
        testigo2.segundoApellido,
        testigo2.primerNombre,
        testigo2.segundoNombre,
        testigo2.particula
    ].map(e=>e.id);

    let dlgParticula = generarRcn.dialogos.dlgParticula;
    Object.values(dlgParticula).map(e=>e.parental = dlgParticula);

    let dlgExisteRcn = generarRcn.dialogos.existeRcn;
    Object.values(dlgExisteRcn).map(e=>e.parental = dlgExisteRcn);
    
    
    return generarRcn;
}

/**
 * Objeto que contiene funcionalidades generales para interactuar con PrimeFaces y sus elementos
 * @type 
 */
componentUtils = (function(){

    var mensajeId = "";
    let elementToFocus;
    let nombreFormulario = 'formularioRCN';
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
        let mensajeElement = $(`#formularioRCN\\:${mensajeId}  .ui-messages-error`).get(0);
        let mensajeError = mensajeElement ? !(mensajeElement.childNodes.length === 0) : false;
        return mensajeError;
    }


    /**
     * Verifica si en la vista se presenta algú tipo de mensaje
     * @returns {Boolean}
     */
    function existeMensaje(){
        let mensajeElement = $(`#formularioRCN\\:${mensajeId}`).get(0);
        let mensajeError = mensajeElement ? !(mensajeElement.childNodes.length === 0) : false;
        return mensajeError;
    }

    /**
     * Verifica si se encuentra activo el dialogo modal en la vista
     * 
     * @returns {Boolean}
     */
    function existeModal(){
        return $('.ui-widget-overlay').length > 0;
    }

    /**
     * Funcion diseniada para hacer scroll a un elemento dentro del formulario RCN
     * @param {String} elementId ID del elemento dentro del formulario formularioRCN
     * @returns {void}
     * @author Cesar Canias
     * @since 2019-12-10
     */
    function scrollToElement(elementId){
        var element = $('#formularioRCN\\:' + elementId);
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
     * Funcion que se encarga de controlar el comportamiento de la tecla Tab. Actualemente se convoca desde HandleFlow metodo.
     * @returns {undefined}
     * 
     * @author Cesar David Canias Gamboa
     * @since 2019-12-16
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
 * @type elementosGenerarRcnConfig.generarRcn
 */
formularioController = (function(){
    /**
     * ID del formulario
     * @type String
     */
    let formId = "formularioRCN";
    
    /**
     * Tipos de documentos colombianos
     * @type Array
     */
    const TIPOS_DOC_COLOMBIANO = ['CC', 'SI', 'TI'];
    
    /**
     * Función que controla los comportamientos asociados al cierre del modal nacimiento
     * @param {type} ev
     * @param {type} elementToJump
     * @returns {undefined}
     */
    function cerrarModalNacimiento(ev, elementToJump='datosNac_grupoSanguineo'){
        componentUtils.getPFElement(this.parental.id).cfg.onHide = ()=>{
            let focusElement = componentUtils.getPFElement(elementToJump);

            if(focusElement.getJQ().hasClass('ui-selectonemenu')){
                focusElement.focus();
            }else if(focusElement.getJQ().hasClass('ui-inputfield')){
                focusElement.getJQ().focus();
            }
        };
        componentUtils. getPFElement(this.parental.id).hide(); 
        habilitarFinalizar({enable: true});
        borrarGrupoRequerido({grupoLabel: 'inscrito'});
    };

    /**
     * evalua si el elemento tiene nacionalidad colombiana.
     * @returns {Boolean} Verdadero si es Colombiano
     */
    function tieneNacionalidadColombiana(){
       return TIPOS_DOC_COLOMBIANO.includes(componentUtils.getPFElement(this.claseDoc.id).value);
    }

    /**
     * Función que evalua si se debe activar o desactivar el boton de intercambio de apellidos
     * @returns {undefined}
     */
    function deshabilitarIntercambioApellidos(){
        let camposValidos = this.elementsToUpdate
            .map(i=>resolveId.call(this, i))
            .map(componentUtils.getPFElement)
            .filter(element=>element)
            .map(element=>element.getJQ().hasClass("ui-state-disabled") || !!element.jq.val())
            .reduce((prev, curr)=>prev && curr);

        if(!camposValidos){
            let element = getJQList.call(this, ['intercambioApellidos'])[0];
            child = element.children();
            parent = element.parent();
            container = $(document.createElement("SPAN"));
            container.addClass('ui-state-disabled');
            parent.html(container.html(child));
        }
    }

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
     * @returns {generarRcnformularioController.id}
     */
    function resolveId(item){
        return item === "@this" ? this.id : item;
    }
    
    /**
     * Limpia los valores de elementsToUpdate asociados al elemento actual, cuando el valor del elemento actual está vacio o nulo
     * @returns {undefined}
     */
    function validarVacio(){
        if(componentUtils.existeMensajeError() && this.parental.tieneNacionalidadColombiana()){
            this.elementsToUpdate
                .map(item=>componentUtils.getPFElement(item))
                .forEach(item=>{
                    if(item.getJQ().hasClass('ui-selectonemenu')){
                        item.label.text(item.options[0].text);
                    }else if(item.getJQ().hasClass('ui-inputfield')){
                        item.getJQ().val(undefined);
                    }
                });
            
        }
        generarRcn.nacimiento.madre.primerApellido.deshabilitarIntercambioApellidos();
        generarRcn.nacimiento.padre.primerApellido.deshabilitarIntercambioApellidos();
    }

    function limpiarValidacionCampos(){
        //Busca los input
        this.elementsToUpdate.forEach(el=>{
            borrarRequeridoInput(el);
        });
    }

    /**
     * Deshabilita los campos asociados a un elemento SelectOneMenu cuando se selecciona "Seleccione..."
     * @returns {undefined}
     */
    function deshabilitarCamposOnSeleccione(){
        setTimeout(_=>{
            if(componentUtils.getPFElement(this.id).label.text().toLowerCase().includes('seleccione')){
                let habilitados = this.elementsToUpdate
                    .filter(e=>this.elementosHabilitados && this.elementosHabilitados.includes(e))
                    .map(e=>componentUtils.getPFElement(e));
                let deshabilitados = this.elementsToUpdate
                    .filter(e=>!(this.elementosHabilitados && this.elementosHabilitados.includes(e)))
                    .map(e=>componentUtils.getPFElement(e));

                deshabilitados
                    .filter(e=>e.getJQ().hasClass('ui-selectonemenu'))
                    .forEach(e=>{
                        e.disable();
                        e.label.text(e.options[0].text);
                        e.focusInput.prop("disabled", true);
                    });

                deshabilitados
                    .filter(e=>e.getJQ().hasClass('ui-inputfield'))
                    .forEach(e=>e.getJQ().prop("disabled", true).addClass("ui-state-disabled").val(undefined));

                deshabilitados
                    .filter(e=>PrimeFaces.widget.Calendar.prototype === e.__proto__)
                    .forEach(e=>{e.disable();e.input.val(undefined)});

                habilitados
                    .filter(e=>e.getJQ().hasClass('ui-selectonemenu'))
                    .forEach(e=>{e.enable();e.label.text(e.options[0].text)});

                habilitados
                    .filter(e=>e.getJQ().hasClass('ui-inputfield'))
                    .forEach(e=>e.getJQ().prop("disabled", false).addClass("ui-state-disabled").val(undefined));

                habilitados
                    .filter(e=>PrimeFaces.widget.Calendar.prototype === e.__proto__)
                    .forEach(e=>{
                        e.cfg.disabled = false;
                        e.init(e.cfg);
                        e.enable();
                        e.input.removeClass('ui-state-disabled');
                        e.input.val(undefined);
                    });
            }
        },0);
    }

    //Configuracion de funciones
    let generarRcn = elementosGenerarRcnConfig();
    generarRcn.nacimiento.padre.tieneNacionalidadColombiana = tieneNacionalidadColombiana;
    generarRcn.nacimiento.madre.tieneNacionalidadColombiana = tieneNacionalidadColombiana;
    generarRcn.denunciante.natural.tieneNacionalidadColombiana = tieneNacionalidadColombiana;
    generarRcn.documentoPresentado.testigo1.tieneNacionalidadColombiana = tieneNacionalidadColombiana;
    generarRcn.documentoPresentado.testigo2.tieneNacionalidadColombiana = tieneNacionalidadColombiana;
    
    generarRcn.nacimiento.inscrito.claseDoc.deshabilitarCamposOnSeleccione = deshabilitarCamposOnSeleccione;
    generarRcn.nacimiento.padre.claseDoc.deshabilitarCamposOnSeleccione = deshabilitarCamposOnSeleccione;
    generarRcn.nacimiento.madre.claseDoc.deshabilitarCamposOnSeleccione = deshabilitarCamposOnSeleccione;
    generarRcn.documentoPresentado.testigo1.claseDoc.deshabilitarCamposOnSeleccione = deshabilitarCamposOnSeleccione;
    generarRcn.documentoPresentado.testigo2.claseDoc.deshabilitarCamposOnSeleccione = deshabilitarCamposOnSeleccione;

    //
    generarRcn.nacimiento.padre.documento.validarVacio = validarVacio;
    generarRcn.nacimiento.madre.documento.validarVacio = validarVacio;
    generarRcn.denunciante.natural.documento.validarVacio = validarVacio;
    generarRcn.documentoPresentado.testigo1.documento.validarVacio = validarVacio;
    generarRcn.documentoPresentado.testigo2.documento.validarVacio = validarVacio;
     
    generarRcn.nacimiento.padre.primerApellido.deshabilitarIntercambioApellidos = deshabilitarIntercambioApellidos;
    generarRcn.nacimiento.madre.primerApellido.deshabilitarIntercambioApellidos = deshabilitarIntercambioApellidos;
    generarRcn.denunciante.tipoDenunciante.limpiarValidacionCampos = limpiarValidacionCampos;
    
    
    generarRcn.dialogos.dlgParticula.aceptar.onclick = cerrarModalNacimiento;
    generarRcn.dialogos.existeRcn.aceptar.onclick = cerrarModalNacimiento;
    return generarRcn;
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
     * @returns {generarRcncomponentController.sanitizeValue}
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
 * Objeto usado para controlar el comportamiento de los datepicker
 * @type fechaController
 */
fechaController = (function fechaControl(){

    /**
     * Separador de fecha
     * @type String
     */
    const SEPARATOR = "/";
    
    /**
     * Separador de hora
     * @type String
     */
    const SEPARATORTIME = ":";
    
    /**
     * Función que aspocia comportamientos de formato de fecha y hora al elemento datepicker
     * @param {type} element elemento HtmlInput del datepicker
     * @returns {undefined}
     */
    function wrapper(element){
        element.oninput = format;
        element.onpaste = onpaste;
        element.ondrag = format;
        element.ondrop = format;
        element.onblur = onblurEvent;

        //Accion en click de alguna fecha del calendario
        $(element.nextElementSibling).click(()=>{
            setTimeout(()=>{
                $('td[data-handler="selectDay"').click(()=>{
                    borrarRequirido(element);
                });
            },0)
        });
    }

    /**
     * Handler de la accion ocurrida en el evento onPaste
     * @param {type} ev evento paste
     * @returns {fechaControl.onpaste}
     */
    function onpaste(ev){
        this.value = "";
    }

    /**
     * handler que da formato a los valores ingresados por el cliento
     * @param {type} ev evento input
     * @returns {fechaControl.format}
     */
    function format(ev){
        if(!["deleteContentForward", "deleteContentBackward"].includes(ev.inputType)){
            let value = this.value.replace(/[^0-9]/g,"").split("");
            if(value.length >= 3 && value[2] !== SEPARATOR){
                value.splice(2,0,SEPARATOR);
            }

            if(value.length >= 6 && value[5] !== SEPARATOR){
                value.splice(5,0,SEPARATOR);
            }

            fechaLimpia = value.join("").replace(/\/\/+/g,"");
            this.value = formateafecha(fechaLimpia);
        }
        borrarRequirido(this);
    }
    
    /**
     * Handler del evento input del datepicker
     * @param {type} e evento blur
     * @returns {fechaControl.onblurEvent}
     */
    function onblurEvent(e){
        
        let [msg1, msg2, msg3] = PF('dlgFechaIncorecta').message.html().split(SEPARATOR);
        let error = false;
        if(this.value.length >= 10){
            let [dia, mes, anio] = this.value.split(SEPARATOR);
            let fecha = new Date([mes,dia,anio].join('/'));
            if(error = isNaN(fecha.getDate()) || ((dia-0)>(new Date(anio,mes,'0').getDate()-0))){
                PF('dlgFechaIncorecta').message.html(msg3);
                
            } else if(error = (fecha.getTime() > new Date().getTime())){
                PF('dlgFechaIncorecta').message.html(msg1);
            }
        } else if(error = (this.value.length > 0)){
            PF('dlgFechaIncorecta').message.html(msg2);
        }
        if(error){
            controlSiguiente.registrarEvento("fechaincorrecta");
            this.value = "";
            habilitarFinalizar({enable: false});
            PF('dlgFechaIncorecta').show();
        }
    }
    
    /**
     * Handler del evento input para dar formato de hora
     * @returns {fechaControl.formatHour}
     */    
    function formatHour(){
        this.value = formateaHora(this.value);
    }
    
    /**
     * Wrapper del elemento hora
     * @param {type} element referencia HtmlInput del elemento horaInput
     * @returns {undefined}
     */
    function wrapperHour(element){
        //Mostrar tooltip
        let tooltip = componentUtils.getPFElement("datosNac_horaNacimiento_tooltip");
        tooltip.show();

        element.oninput = formatHour;
        element.onpaste = formatHour;
        element.ondrag = formatHour;
        element.ondrop = formatHour;
        element.onblur = ()=>{
            tooltip.hide();
            notBeforeNow({widgetVarDate:'datepickerNacimiento',widgetVarTime:'timepickerNacimiento'});
        };
        element.onmouseleave = ()=>{
            if(!$(element).is(":focus")){
                tooltip.hide();
            }
        };
        element.onmouseover = ()=>{tooltip.show()};
    }

    /**
     * Función que ejecuta las validaciones de las fechas y las horas
     * @param {type} widgetVarDate
     * @param {type} widgetVarTime
     * @returns {undefined}
     */
    function notBeforeNow({widgetVarDate, widgetVarTime}){
        const dialg = "dlgHoraIncorecta";
        const MENSAJE_FORMATO_HORA = "La hora ingresada no tiene el formato correcto hh:mm.";
        const MENSAJE_HORA_SUPERIOR = PF(dialg).message.html();
        setTimeout(()=>{
            
            let [dia, mes, anio] = PF(widgetVarDate).input.val().split(SEPARATOR);
            let [hora, minuto]   = PF(widgetVarTime).input.val().split(SEPARATORTIME);
            let fecha = new Date(anio, mes - 1, dia, hora, minuto);
            let fechaActual = new Date();
            if(!isNaN(fecha.getTime()) && fecha.getTime() > fechaActual.getTime()){
                controlSiguiente.registrarEvento("horaincorrecta");
                PF(dialg).message.html(MENSAJE_HORA_SUPERIOR + " "+
                        PadLeft(fechaActual.getHours(),2)+":"+
                        PadLeft(fechaActual.getMinutes(),2));
                PF(widgetVarTime).input.val("");
                habilitarFinalizar({enable: false});
                PF(dialg).show();
            }else if(hora.length >0 && (hora.length != 2 || minuto.length != 2)){
                controlSiguiente.registrarEvento("horaincorrecta");
                PF(dialg).message.html(MENSAJE_FORMATO_HORA);
                PF(widgetVarTime).input.val("");
                habilitarFinalizar({enable: false});
                PF(dialg).show();
            }
        },100);
    }
    return {
        wrapper,
        wrapperHour,
        notBeforeNow
    };
})();

/**
 * Funcion que se ejecuta cada vez que se completa una llamada AJAX
 * @type  ajaxStatusCtrl
 * @since 2020-01-13
 * @author Cesar David Canias Gamboa 
 */
var ajaxStatusCtrl = (function(){
    function onSuccess(){
        PF('statusDialog').hide(); 
        habilitarFinalizar({enable: true});
        let defaultKeydownHandler;
        
        //Verificacion de boton intercambioApellidos en cada peticion hecha al servidor
        if('datosNacimiento' === PF('wiz').currentStep){
            formularioController.nacimiento.madre.primerApellido.deshabilitarIntercambioApellidos();
            formularioController.nacimiento.padre.primerApellido.deshabilitarIntercambioApellidos();
        }

        /**
         * Configuración de los elementos SelectOneMenu del formulario, asociando comportamientos
         * en al pulsar Esc, búsqueda de elemmentos y comportamiento de TAB diferido
         * @returns {undefined}
         */
        setTimeout(()=>{
            let inscrito = formularioController.nacimiento.inscrito;
            let madre = formularioController.nacimiento.madre;
            let padre = formularioController.nacimiento.padre;
            let denunciante = formularioController.denunciante;
            let documento = formularioController.documentoPresentado;
            let libroVarios = formularioController.libroVarios;
            [
                inscrito.claseDoc,
                inscrito.pais,
                inscrito.particula,
                inscrito.sexo,
                inscrito.departamento,
                inscrito.municipio,
                inscrito.corregimiento,
                inscrito.grupoSanguineo,
                inscrito.rh,
                inscrito.filiacion,
                inscrito.primeraNacionalidad,
                inscrito.segundaNacionalidad,
                madre.claseDoc,
                madre.particula,
                madre.primeraNacionalidad,
                madre.segundaNacionalidad,
                padre.claseDoc,
                padre.primeraNacionalidad,
                padre.segundaNacionalidad,
                formularioController.nacimiento.detalleReconocimiento.reconocimiento,
                denunciante.tipoDenunciante,
                denunciante.usarDatosDe,
                denunciante.natural.claseDoc,
                denunciante.natural.particula,
                denunciante.juridico.tipo,
                documento.tipo,
                documento.testigo1.claseDoc,
                documento.testigo1.particula,
                documento.testigo2.claseDoc,
                documento.testigo2.particula,
                libroVarios.acto.naturaleza
            ]
                .map(e=>componentUtils.getPFElement(e.id))
                .filter(e=>e)
                .map(e=>{
                    let handleEscapeKey = e.handleEscapeKey;
                    e.handleEscapeKey = function(b){
                        handleEscapeKey.call(this, b);
                        this.focus();
                    };
                    e.focusInput.keydown(ev=>{
                        if(ev.keyCode === $.ui.keyCode.TAB){
                            e.delayedBlur = true;
                        }
                    });
                    return e;
                })
                .map(e=>{
                    let elementEvents = jQuery._data(e.focusInput.get(0), "events");
                    if(elementEvents.keydown){
                        let keydownEvent = elementEvents.keydown.filter(e=>e.namespace.includes("selectonemenu"))[0];
                        if(!e.defaultKeydownHandler && keydownEvent){
                            e.defaultKeydownHandler = keydownEvent.handler;
                            if(!defaultKeydownHandler){
                                defaultKeydownHandler = keydownEvent.handler;
                            }
                        }

                        e.focusInput.off('keydown.ui-selectonemenu').on('keydown.ui-selectonemenu', function(event){
                            if(!event.altKey){
                                if(event.key === "+"){
                                    event.which = 43;
                                }else if(event.key === "-"){
                                    event.which = 45;
                                }
                                e.defaultKeydownHandler(event);
                            }
                        });
                    }
                    return e;
                })
                .forEach(e=>e.filterMatcher = componentController.filtroSelectOneMenu);
        },0);

    }

    return{
        onSuccess
    };
})();


/**
 * Objeto que controla el comportamiento del controlSiguiente
 * @type controlSiguiente
 * @see 2020-01-08
 * @author Cesar David Canias Gamboa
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
    function persistirDatosOnAnterior(){
        //UpdaterInput: Control RemoteCommand de PF
        updaterInput(
            $("input[name^='formularioRCN\\:'], select[name^='formularioRCN\\:']")
                .toArray()
                .filter(item=>!item.id.includes('focus') && !item.id.includes('filter'))
                .map(item=>{return {
                    name:item.id.replace(/_input/g, ''), 
                    value: item.value === "" || item.value.includes("Seleccione") ? null : item.value
                 }})
            );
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
 * @author Cesar Canias
 * @since 2019-12-01
 */
(function setRedirectUrl(){
    setTimeout(()=>{
        $('form#formularioRCN').get(0).action = $('form#formularioRCN').get(0).action + window.location.search;
    }, 5000);
})();

/**
* Funcion que deshabilita el boton imprimir borrador una vez se descarga el archivo RCN
* @returns {void}
* @author Nataly 
*/
function  mostrarBtn(){
    setTimeout(()=>{
        if(document.getElementById("formularioRCN:confitmarImpresion:1").checked){
            document.getElementById('formularioRCN:impBorrador').disabled = false;
            document.getElementById('formularioRCN:impBorrador').classList.remove('button_disabled');
            document.getElementById('formularioRCN:impBorrador').classList.remove('ui-state-disabled');
            document.getElementById('formularioRCN:impBorrador').classList.add('button_enabled');
        }else{
            document.getElementById('formularioRCN:impBorrador').disabled = true;
            document.getElementById('formularioRCN:impBorrador').classList.remove('button_enabled');
            document.getElementById('formularioRCN:impBorrador').classList.add('ui-state-disabled');
            document.getElementById('formularioRCN:impBorrador').classList.add('button_disabled');
        }
    },0);
}

/**
 * Funcion que deshabilita o habilita los botones del formulario cuando aparece un
 * popup y cuando se va a imprimir borrador.
 * 
 * @param {boolean} enable
 * @returns {undefined}
 * 
 * @author Sergio Portilla
 */
function habilitarFinalizar({enable = null, final = false}){
    var buttons = {
        "next"  : ['formularioRCN:siguienteArriba'  ,'formularioRCN:siguienteAbajo'],
        "back"  : ['formularioRCN:anteriorArriba','formularioRCN:anteriorAbajo'],
        "cancel": ['formularioRCN:cancelarSL', 'formularioRCN:cancelarCL'],
        "pspnr" : ['formularioRCN:botonPosponerLibroVarios'],
        "print" : ['formularioRCN:impBorrador']
    };
    
    if(enable === null){
        var firmaDigitalT = document.getElementById('formularioRCN:registroConFirmaDigital:0');
        var firmaDigitalF = document.getElementById('formularioRCN:registroConFirmaDigital:1');
        var impreso = document.getElementById("formularioRCN:confitmarImpresion:0");
        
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
        if(document.getElementById("formularioRCN:confitmarImpresion:0") !== null &&
                document.getElementById("formularioRCN:confitmarImpresion:0").checked){
            $('#formularioRCN\\:cancelarSL')[0].attributes[3].value = "window.location = 'index.jsp'";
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
    if('borrador' !== PF('wiz').currentStep){ 
        PF('wiz').next();
    }else{
        let modal3 = PF('dlg3');
        modal3.cfg.onShow = ()=>componentUtils.controlTabkey.customTabBehavior(["dlg3AceptarButton", "dlg3CancelarButton"]);
        modal3.cfg.onHide = _=>{
            let modal4 = PF('dlg4');
            componentUtils.controlTabkey();
            modal4.cfg.onShow = ()=>componentUtils.controlTabkey.customTabBehavior(["dlg4AceptarButton", "dlg4CancelarButton"]);
            modal4.cfg.onHide = componentUtils.controlTabkey;
        };
        modal3.show();
        habilitarFinalizar({enable: false});
    }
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
 * Funcion que configura los campos asociados como validos
 * @param {type} apellidoLabel
 * @param {type} nombreLabel
 * @param {type} nacionalidadLabel
 * @param {type} datoPrimerApellido
 * @param {type} datoPrimerNombre
 * @param {type} datoNacionalidad
 * @returns {undefined}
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
 * Agrega la accion de abrir el segundo popup si el inscrito tiene RCN y particula.
 * 
 * @returns {undefined}
 * 
 * @author Sergio Portilla
 */
function asignarModalParticula() {
    $('#formularioRCN\\:aceptarButtonValidateRCN')[0].attributes[3].value = "PF('dlgParticula').show();"+$('#formularioRCN\\:aceptarButtonValidateRCN')[0].attributes[3].value;
}

/**
 * Muestra el modal de apellidos
 * @returns {undefined}
 */
function mostrarModalApellidos() {
    setTimeout(()=>{
        PF('dlgApellidos').show();
        habilitarFinalizar({enable: false});
    },10);
}

/**
 * Funcion que borra el error en los campos requeridos
 * @param {type} grupoLabel
 * @returns {undefined}
 */
function borrarGrupoRequerido({grupoLabel}) {
    var form = "formularioRCN";
    var labels = {
        "inscrito"  : [':labelSexoInscrito' ,':labelNombre1Inscrito', ':labelApellido1Inscrito', 
                       ':labelApellido2Inscrito', ':labelFechaNac',':labelGrupoSanguineo', ':labelFactorRH'],
        "madre"     : [':labelNombre1Madre',':labelSegApellidoMadre', ':labelapellido1Madre',
                       ':labelNacionalidad1Madre', ':labelNumDocMadre'],
        "padre"     : [':labelApellido1Padre', ':labelNombre1Padre', ':labelNacionalidad1Padre', ':labelNumDocPadre'],
        "denunciante":[':labelApellido1Declarante', ':labelNombre1Declarante', ':labelNumeroDocumentoDenunciante'],
        "testigo1"  : [':labelApellido1Testigo1', ':labelNombre1Testigo1', ':labelNumDocTestigo1',
                       ':labelApellido2Testigo1', ':labelDocTestigo1'],
        "testigo2"  : [':labelApellido1Testigo2', ':labelNombre1Testigo2', ':labelNumDocTestigo2',
                       ':labelApellido2Testigo2', ':labelTipoDocTestigo2'],
        "reconoce"  : [':labelReconocimientoPaterno']
    };
    setTimeout(()=>{
        for (var tipoBorrarReq in labels[grupoLabel]){
            borrarRequirido(form+labels[grupoLabel][tipoBorrarReq]);
        }
    }, 0);
}


/**
 * Modifica el campo select cuando tiene error y se modifica el valor del campo
 * por uno valido.
 *  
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
 * FUnción que hace scroll a la parte superio r de la pantalla
 * @returns {undefined}
 */
function goToTop() {
            window.scrollTo({top: 0, behavior: 'smooth'});
        }

/**
 * Muestra el modal de inscrito existe en RCN
 * @returns {undefined}
 */
function mostrarModalExisteRcn() {
    setTimeout(_=>{
        let modal = PF('dlgEncontroRCN');
        modal.show();
        modal.cfg.onShow = ()=>componentUtils.controlTabkey.customTabBehavior(["aceptarButtonValidateRCN", "cancelarButtonValidateRCN"]);
        modal.cfg.onHide = componentUtils.controlTabkey;
        habilitarFinalizar({enable: false})
    },0);
    
}

/**
 * HU-78
 * Muestra el modal de inscrito existe en RCN
 * Autor: Cristhian Pinillos Torres - 17/11/2023
 * @returns {undefined}
 */
function mostrarModalDobleNaf() {
    setTimeout(_=>{
        let modal = PF('dlgEncontroDobleInscripcionRCN');
        modal.show();
        modal.cfg.onShow = ()=>componentUtils.controlTabkey.customTabBehavior(["aceptarButtonValidateRCN"]);
        modal.cfg.onHide = componentUtils.controlTabkey;
        habilitarFinalizar({enable: false})
    },0);
    
}

/**
 * HU-86 
 * Mejora--> Vacia el campo descripción al cambiar el tipo de documento presentado.
 * @returns
 */
function limpiarDescripcionDoc() {
    document.getElementById('formularioRCN:docPres_descripcionDoc').value = '';
}
/**
* Función que deshabilita el botón imprimir borrador en la función de Edición 
* Seriales una vez se descarga el archivo RCN.
* @returns {void}   
*/  
function  mostrarBtnEdicion(){
    setTimeout(()=>{
        if(document.getElementById("formularioRCN:confirmarImpresionEdicion:1").checked){
            document.getElementById('formularioRCN:impBorradorEdicion').disabled = false;
            document.getElementById('formularioRCN:impBorradorEdicion').classList.remove('button_disabled');
            document.getElementById('formularioRCN:impBorradorEdicion').classList.remove('ui-state-disabled');
            document.getElementById('formularioRCN:impBorradorEdicion').classList.add('button_enabled');
        }else{
            document.getElementById('formularioRCN:impBorradorEdicion').disabled = true;
            document.getElementById('formularioRCN:impBorradorEdicion').classList.remove('button_enabled');
            document.getElementById('formularioRCN:impBorradorEdicion').classList.add('ui-state-disabled');
            document.getElementById('formularioRCN:impBorradorEdicion').classList.add('button_disabled');
        }
    },0);
}
