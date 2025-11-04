var nextfield;
var sNomboton;
var sSubmit;

/**
 * Recibe los valores para comparar en el KeyDowm
 * <P><B>Author:</B> Dember Benavides
 * <P><B>Version:</B> 27/07/2010 - Se agrego la funcionalidad de ubicar al foco,apenas se carga la pagina.
 * @param field Primer Field a ubicar en el jsp
 * @param boton Nombre del boton que ejecuta el submit
 * @param sub Si va o no realizar submit - Se creo para algunos formularios donde el tipo de boton realiza submit sin parar el foco en el boton.
 *
 */
function llenarvalores(field,boton,sub){
    nextfield = field; // name of first box on page
    sNomboton = boton;
    sSubmit = sub; 
}

/**
 * Recibe los valores para comparar en el KeyDowm
 * <P><B>Author:</B> Dember Benavides
 * <P><B>Version:</B> 27/07/2010 - Se agrego la funcionalidad de ubicar al foco,apenas se carga la pagina.
 * NOTA: Este Metodo tiene que usarse al final del JSP.
 * @param field Primer Field a ubicar en el jsp
 * @param boton Nombre del boton que ejecuta el submit
 * @param sub Si va o no realizar submit - Se creo para algunos formularios donde el tipo de boton realiza submit sin parar el foco en el boton.
 * @param focusini Nombre del campo donde va iniciar el foco.
 */
function llenarvalores_tabfocus(field,boton,sub,focusini){
    nextfield = field; // name of first box on page
    sNomboton = boton;
    sSubmit = sub;
    document.getElementById(focusini).focus();
}

netscape = "";
ver = navigator.appVersion; len = ver.length;
for(iln = 0; iln < len; iln++) if (ver.charAt(iln) == "(") break;
netscape = (ver.charAt(iln+1).toUpperCase() != "C");

function keyDown(DnEvents) { // handles keypress
    
    k = (netscape) ? DnEvents.which : window.event.keyCode;
    if (k == 13) { // enter key pressed
        if (nextfield == sSubmit){
            try{
                //eval('document.forma.' + sNomboton +'.click()');
                return true;
            }catch(err){
                return false;
            }
        }
        else { // we're not done yet, send focus to next box
            //eval('document.forma.' + nextfield + '.focus()');
            document.getElementById(nextfield).focus();
            return false;
        }
    }else{
        return true;
    }
}

document.onkeydown = keyDown; // work together to analyze keystrokes
if (netscape) document.captureEvents(Event.KEYDOWN|Event.KEYUP);


window.addEvent('domready', function() {
    Sexy = new SexyAlertBox();
})
