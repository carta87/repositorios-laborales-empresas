/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.clientesrcw;

import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.fachadas.VinculacionFacade;
import co.gov.rnec.srcw.model.Vinculacion;
import co.gov.rnec.srcw.modelos.VinculacionDatos;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import co.gov.rnec.srcw.utilities.DateOperations;

/**
 * Controlador de consumo de cliente de webservice de vinculación.
 *
 * @author ljreyes
 */
public class VinculacionWebService {

    private static final VinculacionFacade VINCULACION_FACADE_INSTANCE = VinculacionFacade.getInstance();
    
    /** Código PMT del país colombia. */
    private static final Integer COD_PAIS_COLOMBIA = Integer.parseInt(PropertyGetter.getConfigProperty("CODIGO_PAIS_COLOMBIA_PMT"));
    
    /**
     * Realiza el llamado a la libreria del cliente de webservice para realizar 
     * el consumo del servicio de vinculacion.
     * 
     * @param vinculacion
     *        objeto {@link co.gov.rnec.srcw.model.Vinculacion} con la información 
     *        de la cédula y el rcn a vincular.
     * 
     * @return número de transacción idemia (NUT) de identificación de proceso.
     * @throws WebServiceInvocationException 
     */
    public static Long vincularNuip(Vinculacion vinculacion) throws WebServiceInvocationException {
        return VINCULACION_FACADE_INSTANCE.vincularNuip(vinculacionDatosParser(vinculacion));
    }
    
    /**
     * Realiza el paso de información a vincular de un objeto 
     * {@link co.gov.rnec.srcw.model.Vinculacion} a un objeto de cliente de 
     * webservice {@code VinculacionDatos}
     * 
     * @param vinculacion
     *        datos a parsear.
     * 
     * @return objeto de cliente de webservice {@code VinculacionDatos} con la 
     * información a vincular.
     */
    private static VinculacionDatos vinculacionDatosParser(Vinculacion vinculacion) {
        VinculacionDatos vinculacionDatos = new VinculacionDatos();
        vinculacionDatos.setCiudNuip(String.valueOf(vinculacion.getCiudNuip()));
        vinculacionDatos.setCiudApellido1(vinculacion.getCiudApellido1());
        vinculacionDatos.setCiudApellido2(
                vinculacion.getCiudApellido2() == null || vinculacion.getCiudApellido2().trim().isEmpty() 
                        ? null 
                        : vinculacion.getCiudApellido2()
        );
        vinculacionDatos.setCiudNombre1(vinculacion.getCiudNombre1());
        vinculacionDatos.setCiudNombre2(
                vinculacion.getCiudNombre2() == null || vinculacion.getCiudNombre2().trim().isEmpty() 
                        ? null 
                        : vinculacion.getCiudNombre2()
        );
        vinculacionDatos.setCiudFechaNacimiento(
                vinculacion.getCiudFechaNacimiento() != null 
                        ? DateOperations.getFechaFormateada(vinculacion.getCiudFechaNacimiento(), DateOperations.DATE_FORMAT_YYYYMMDD) 
                        : null
        );
        vinculacionDatos.setCiudSexo(vinculacion.getCiudSexo());
        vinculacionDatos.setCiudCodigoPaisNacimiento(vinculacion.getCiudPais());
        vinculacionDatos.setCiudCodigoDepartamentoNacimiento(
                vinculacion.getCiudPais().equals(COD_PAIS_COLOMBIA) 
                        ? vinculacion.getCiudDepartamento().intValue() 
                        : null
        );
        vinculacionDatos.setCiudCodigoMunicipioNacimiento(
                vinculacion.getCiudPais().equals(COD_PAIS_COLOMBIA) 
                        ? vinculacion.getCiudMunicipio()
                        : null
        );
        vinculacionDatos.setCiudCodigoCorrregimientoNacimiento(
                vinculacion.getCiudCorregimiento() != null && !vinculacion.getCiudCorregimiento().equals(0) 
                        ? vinculacion.getCiudCorregimiento()
                        : null
        );
        vinculacionDatos.setCiudCodigoMunicipioExteriorNacimiento(
                vinculacion.getCiudPais().equals(COD_PAIS_COLOMBIA) 
                        ? null 
                        : vinculacion.getCiudMunicipioExterior()
        );
        vinculacionDatos.setRcnSerial(vinculacion.getRcnSerial());
        vinculacionDatos.setRcnFechaInscripcion(
                vinculacion.getRcnFechaInscripcion() != null 
                        ? DateOperations.getFechaFormateada(vinculacion.getRcnFechaInscripcion(), DateOperations.DATE_FORMAT_YYYYMMDD) 
                        : null
        );
        vinculacionDatos.setRcnNIP(vinculacion.getRcnNIP());
        vinculacionDatos.setRcnApellido1(vinculacion.getRcnApellido1());
        vinculacionDatos.setRcnApellido2(
                vinculacion.getRcnApellido2() == null || vinculacion.getRcnApellido2().trim().isEmpty() 
                        ? null 
                        : vinculacion.getRcnApellido2()
        );
        vinculacionDatos.setRcnNombre1(vinculacion.getRcnNombre1());
        vinculacionDatos.setRcnNombre2(
                vinculacion.getRcnNombre2() == null || vinculacion.getRcnNombre2().trim().isEmpty() 
                        ? null 
                        : vinculacion.getRcnNombre2()
        );
        vinculacionDatos.setRcnSexo(vinculacion.getRcnSexo() != null ? String.valueOf(vinculacion.getRcnSexo()) : null);
        vinculacionDatos.setRcnFechaNacimiento(
                vinculacion.getRcnFechaNacimiento() != null 
                        ? DateOperations.getFechaFormateada(vinculacion.getRcnFechaNacimiento(), DateOperations.DATE_FORMAT_YYYYMMDD) 
                        : null
        );
        
        return vinculacionDatos;
    }
}
