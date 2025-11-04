function cargando() {
   
    if (document.getElementById) {  // DOM3 = IE5, NS6
        if(document.getElementById('hidepage').style.visibility.toString() == 'hidden'){
            document.getElementById('hidepage').style.visibility = 'visible';            
        }
        document.getElementById('hidepage').style.visibility = 'hidden';
    }else {
        if (document.layers) {      // Netscape 4
            document.hidepage.visibility = 'hidden';
        }else { // IE 4
            document.all.hidepage.style.visibility = 'hidden';
        }
    }
}

/**
 * Funcion utilizada para llamar la barra de estado cuando se quiere cargar el archivo de examinararchivonew.jsp
 * del cargue de convenios
 */
function llamarbarra(){
    try{
        if(frmvalidaexaminararchivo()){
            forma.submit();
            document.forma.btncargar.disabled = true;
            document.forma.btnfilename.disabled = true;
            bar1.showBar();
            bar1.togglePause();
            //return true;
        }else{
            return false;
        }
    }catch(err){
        alert('Error Validando');
        return false;
    }

}

function llamarbarraGeneral(sBoton1,sBoton2,sSubmit){
    
    
    if(sSubmit.toString().length > 0){
        document.getElementById('forma').submit()
    }

    document.getElementById(sBoton1).disabled = true;

    if(sBoton2.toString().length > 0){
        document.getElementById(sBoton2).disabled = true;
    }
    bar1.showBar();
    bar1.togglePause();    
}