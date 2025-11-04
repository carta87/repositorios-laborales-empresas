$(document).ready(function($) {
    $(function() {
        if ($("#tabs").length > 0) {
            $("#tabs").tabs();
        }
    });
    
    /**
     * Función que asegura que los campos de clase numbersOnly solo permitan el ingreso de valores númericos.
     * Leonardo Reyes - 2013-01-11.
     */
    $('.numbersOnly').keydown(function(e) {
        if (e.shiftKey || e.altKey
                || !(e.which == 8 || e.which == 9 || e.which == 35
                        || e.which == 36 || e.which == 37 || e.which == 39
                        || e.which == 46 || (e.which >= 48 && e.which <= 57)
                        || (e.which >= 96 && e.which <= 105))) {
            e.preventDefault();
        }
    });
    
    /**
     * Función que deshabilita la opción de pegar en los campos que tengan como clase numbersOnly.
     * Leonardo Reyes - 2013-05-15.
     */
    $(".numbersOnly").bind("paste", function(e) {
        e.preventDefault();
    });
    
    /**
     * Función que deshabilita la opción de pegar en los campos que tengan como clase numbersOnly.
     * Leonardo Reyes - 2013-05-15.
     */
    $(".noPaste").bind("paste", function(e) {
        e.preventDefault();
    });
    $('.soloNumeros').keyup(function (){
        this.value = (this.value + '').replace(/[^0-9]/g, '');
      });
});

function isNumberKey(evt)
{
    var charCode = (evt.which) ? evt.which : event.keyCode;
    if (charCode > 31 && (charCode < 48 || charCode > 57))
        return false;

    return true;
}

function isNumberText(campo)
{
    if (!/^([0-9])*$/.test(campo.value))
        campo.value = "";

}