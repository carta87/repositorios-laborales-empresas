
/**
 * Valida que el formulario de inicio de sesión este completo antes de realizar 
 * la validación del usuario.
 * 
 * Modificacion.
 * 
 * Se elimina el llamado al metodo getMensajeError ya que los mensajes de 
 * error se obtendran desde el formulario.
 * 
 * Jose Polo - 10/10/2018
 * 
 */
function validafrmlogin() {
    if (document.getElementById("txtlogin").value.trim() === '') {
        alert(document.getElementById("falta_usuario").value);
        document.getElementById("txtlogin").focus();
        
        return false;
    } else if(document.getElementById("txtclave").value.trim() === '') {
        alert(document.getElementById("falta_clave").value);
        document.getElementById("txtclave").focus();
        
        return false;
    }
    
    return true;
}

/**
 * Función encargada de validar el cambio de clave de un usuario.
 */
function validarCambioClave() {
    try {
        var nuevaClave;
        
        if(document.getElementById("clave").value === '') {
            getMensajeError('gen', 'cambiarclave.error.faltaClave');
            document.getElementById("clave").focus();
            document.getElementById("clave").style.background='#fff9f3';
            return false;
        } else if(document.getElementById("nuevaClave").value === '') {
            getMensajeError('gen', 'cambiarclave.error.faltaNuevaClave');
            document.getElementById("nuevaClave").focus();
            document.getElementById("nuevaClave").style.background='#fff9f3';
            return false;
        } else  if(document.getElementById("nuevaClave").value.length < 8) {
            getMensajeError('gen', 'cambiarclave.error.nuevaClaveMinCar');
            document.getElementById("nuevaClave").focus();
            document.getElementById("nuevaClave").value='';
            document.getElementById("nuevaClave").style.background='#fff9f3';
            return false;
        } else if (document.getElementById("nuevaClave").value.length > 16) {
            getMensajeError('gen', 'cambiarclave.error.nuevaClaveMaxCar');
            document.getElementById("nuevaClave").focus();
            document.getElementById("nuevaClave").value='';
            document.getElementById("nuevaClave").style.background='#fff9f3';
            return false;
        } else if (document.getElementById("nuevaClave").value.length > 7 && document.getElementById("nuevaClave").value.length<17) {
            nuevaClave = document.getElementById("nuevaClave").value;
            
            if (!tiene_numeros(nuevaClave)) {
                getMensajeError('gen', 'cambiarclave.error.nuevaClaveSinNumeros');
                return false;
            }
            
            if (!tiene_mayusculas(nuevaClave)) {
                getMensajeError('gen', 'cambiarclave.error.nuevaClaveSinMayuscula');
                return false;
            }
            
            if (!isDoubleByte(nuevaClave)) {
                getMensajeError('gen', 'cambiarclave.error.nuevaClaveSinCarEsp');
                return false;
            }
            
            if (document.getElementById("confirmacion").value == '') {
                getMensajeError('gen', 'cambiarclave.error.faltaConfirmacionClave');
                document.getElementById("confirmacion").focus();
                document.getElementById("confirmacion").style.background='#fff9f3';
                return false;
            } else if (document.getElementById("nuevaClave").value != document.getElementById("confirmacion").value) {
                getMensajeError('gen', 'cambiarclave.error.nuevaClaveNoCoincide');
                document.getElementById("nuevaClave").value = '';
                document.getElementById("confirmacion").value = '';
                document.getElementById("nuevaClave").focus();
                document.getElementById("nuevaClave").style.background='#fff9f3';
               return false;
            } else {
                return false;
            }
        } else {
            return false;
        }
    } catch(err) {
        return true;
    }
}

/**
 * Función encargada de validar si un texto contiene dígitos o no.
 * - texto: variable alfanumérica con los caracteres a validar.
 */
function tiene_numeros(texto){
    var numeros="0123456789";
    
    for(i=0; i<texto.length; i++){
        if (numeros.indexOf(texto.charAt(i),0)!=-1){
            return true;
        }
    }
    
    return false;
}

/**
 * Función encargada de validar que el parámetro texto contenga letras.
 * - texto: variable alfanumérica con los caracteres a validar.
 */
function tiene_mayusculas(texto){
    var letras_mayusculas="ABCDEFGHYJKLMNÑOPQRSTUVWXYZ";
    
    for(i=0; i<texto.length; i++){
        if (letras_mayusculas.indexOf(texto.charAt(i),0)!=-1){
            return true;
        }
    }
    
    return false;
}

/**
 * Función encargada de validar que el parámetro texto contenga caracteres especiales.
 * - texto: variable alfanumérica con los caracteres a validar.
 */
function isDoubleByte(str) {
    var caracteres="!\"#$%&'()*+,-./:;<=>?@";
    
    for(i=0; i<str.length; i++){
        if (caracteres.indexOf(str.charAt(i),0)!=-1){
            return true;
        }
    }
    
    return false;
}


