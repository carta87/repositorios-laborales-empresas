/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.consultacertificados;

import co.gov.rnec.srcw.fachadas.RCDFacade;
import co.gov.rnec.srcw.fachadas.RCMFacade;
import co.gov.rnec.srcw.fachadas.RCNFacade;
import co.gov.rnec.srcw.fachadas.VNIPRCNFacade;
import co.gov.rnec.srcw.modelos.RCDDatos;
import co.gov.rnec.srcw.modelos.RCMDatos;
import co.gov.rnec.srcw.modelos.RCNDatos;
import co.gov.rnec.srcw.modelos.VNIPRCNDatos;
import co.gov.rnec.srcw.utilities.GenericCliente_SRCW;
import co.gov.rnec.srcw.utilities.TipoRegistros;
import java.util.HashMap;
import java.util.Map;
import ws.consultas.vniprcn.RegistroVNIPRCN;
import ws.consultas.vrcd.RegistroVRCD;
import ws.consultas.vrcm.RegistroVRCM;
import ws.consultas.vrcn.RegistroVRCN;

/**
 *
 * @author cesar.cañas
 */
public class ConsultaClienteSrcwService {

    /**
     * @return the resultadoRcd
     */
    public RegistroVRCD getResultadoRcd() {
        return resultadoRcd;
    }

    /**
     * @param resultadoRcd the resultadoRcd to set
     */
    public void setResultadoRcd(RegistroVRCD resultadoRcd) {
        this.resultadoRcd = resultadoRcd;
    }

    /**
     * @return the resultadoRcm
     */
    public RegistroVRCM getResultadoRcm() {
        return resultadoRcm;
    }

    /**
     * @param resultadoRcm the resultadoRcm to set
     */
    public void setResultadoRcm(RegistroVRCM resultadoRcm) {
        this.resultadoRcm = resultadoRcm;
    }

    /**
     * @return the resultadoRcnNuip
     */
    public RegistroVRCN getResultadoRcnNuip() {
        return resultadoRcnNuip;
    }

    /**
     * @param resultadoRcnNuip the resultadoRcnNuip to set
     */
    public void setResultadoRcnNuip(RegistroVRCN resultadoRcnNuip) {
        this.resultadoRcnNuip = resultadoRcnNuip;
    }

    /**
     * @return the resultadoRcnNIP
     */
    public RegistroVNIPRCN getResultadoRcnNIP() {
        return resultadoRcnNIP;
    }

    /**
     * @param resultadoRcnNIP the resultadoRcnNIP to set
     */
    public void setResultadoRcnNIP(RegistroVNIPRCN resultadoRcnNIP) {
        this.resultadoRcnNIP = resultadoRcnNIP;
    }
    
    /**
     * Almacena el método que usa rcnNip para la consulta en SIRC
     */
    private String metodoRcnNip;
    
    /**
     * Almacena el método que usa rcnNuip para la consulta en SIRC
     */
    private String metodoRcnNuip;
    
    /**
     * Almacena el nombre del método que usa rcm para la consulta en SIRC
     */
    private String metodoRcm;
    
    /**
     * Almacena el nombre del método rcd que usa para la consulta en SIRC
     */
    private String metodoRcd;
    
    /**
     * Registro RcnNip recuperado
     */
    private RegistroVNIPRCN resultadoRcnNIP;
    
    /**
     * Registro RcnNuip recuperado
     */
    private RegistroVRCN resultadoRcnNuip;
    
    /**
     * Registro Rcm recuperado
     */
    private RegistroVRCM resultadoRcm;
    
    /**
     * Registro Rcd recuperado
     */
    private RegistroVRCD resultadoRcd;
    
    /**
     * nuip a buscar
     */
    private String nuip;
    
    /**
     * serial a buscar
     */
    private String serial;
    
    /**
     * Objeto que almacena los datos de búsqueda en SIRC par rcn NIP
     */
    private VNIPRCNDatos rcnNIP;
    
    /**
     * Objeto que almacena los datos de búsqueda en SIRC par rcn NUIP
     */
    private  RCNDatos rcnNUIP;
    
    /**
     * Objeto que almacena los datos de búsqueda en SIRC par rcm
     */
    private  RCMDatos rcm;
    
    /**
     * Objeto que almacena los datos de búsqueda en SIRC par rcd
     */
    private  RCDDatos rcd;
    
    /**
     *Constructor 
     */
    public ConsultaClienteSrcwService(){
        this.rcnNIP = new VNIPRCNDatos();
        this.rcnNUIP = new RCNDatos();
        this.rcm = new RCMDatos();
        this.rcd = new RCDDatos();
    }

    /**
     * Settter de nuip
     * @param nuip 
     */
    public void setNuip(String nuip){
        this.nuip = nuip;
    }

    /**
     * setter de serial
     * @param serial
     */
    public void setSerial(String serial){
        this.serial = serial;
    }

    /**
     * Método para consultar seriales en el SIRC
     * @param tipoRegistro nombre del tipo de registro
     * @param nuevoSerial número de serial a buscar
     * @return verdadero si encuentra un registro en SIRC
     */
    public Boolean consultarEnSirc(String tipoRegistro) {
        String resultadoBusqueda = null;
        Boolean existeSerial;
        Map<String, ?> datosConstructor = this.getDatosConstructorCliente(tipoRegistro);

        if(datosConstructor.size() > 0){
            //Si el registro es de nacimiento
            if(datosConstructor.get("tipoRegistro").equals(TipoRegistros.NACIMIENTO.getTipo())){
                //Busca por NIP
                GenericCliente_SRCW<VNIPRCNFacade, RegistroVNIPRCN, VNIPRCNDatos> clienteWSNIP = new GenericCliente_SRCW(
                        (Class<VNIPRCNFacade>) datosConstructor.get("fachadaNIP"),
                        (VNIPRCNDatos) datosConstructor.get("inputNIP"),
                        (String) datosConstructor.get("metodoNIP"));

                this.setResultadoRcnNIP(clienteWSNIP.primerResultado());

                if(this.getResultadoRcnNIP() != null){
                    resultadoBusqueda = this.getResultadoRcnNIP().getSerial();
                }else{//Si no hay registro por NIP busca por NUIP
                    GenericCliente_SRCW<RCNFacade, RegistroVRCN, RCNDatos> clienteWSNUIP = new GenericCliente_SRCW(
                        (Class<VNIPRCNFacade>) datosConstructor.get("fachadaNUIP"),
                        (RCNDatos) datosConstructor.get("inputNUIP"),
                        (String) datosConstructor.get("metodoNUIP"));

                    if(((String) datosConstructor.get("metodoNUIP")).equals("consultarVRCNIDSYSTEMCasos14_15_16") 
                            && ((RCNDatos) datosConstructor.get("inputNUIP")).getNuip().length() > 10){
                        this.setResultadoRcnNuip(null);
                    }else{
                        this.setResultadoRcnNuip(clienteWSNUIP.primerResultado());
                    }

                    if(this.getResultadoRcnNuip() != null){
                        resultadoBusqueda = this.getResultadoRcnNuip().getSerial();
                    }
                }
            //Busca por registro de matrimonio
            }else if(tipoRegistro.equals(TipoRegistros.MATRIMONIO.getTipo())){
                GenericCliente_SRCW<RCMFacade, RegistroVRCM, RCMDatos> clienteWS = new GenericCliente_SRCW(
                        (Class<RCMFacade>) datosConstructor.get("fachada"),
                        (RCMDatos) datosConstructor.get("input"),
                        (String) datosConstructor.get("metodo"));

                this.setResultadoRcm(clienteWS.primerResultado());

                if(this.getResultadoRcm() != null){
                    resultadoBusqueda = this.getResultadoRcm().getSerial();
                }
            }
            //Busca por registro de defunción
            else if(tipoRegistro.equals(TipoRegistros.DEFUNCION.getTipo())){
                GenericCliente_SRCW<RCDFacade, RegistroVRCD, RCDDatos> clienteWS = new GenericCliente_SRCW(
                        (Class<RCDFacade>) datosConstructor.get("fachada"),
                        (RCDDatos) datosConstructor.get("input"),
                        (String) datosConstructor.get("metodo"));

                this.setResultadoRcd(clienteWS.primerResultado());
                if(this.getResultadoRcd() != null){
                    resultadoBusqueda = this.getResultadoRcd().getSerial();
                }
            }
        }

        existeSerial = resultadoBusqueda != null;
        return existeSerial;
    }

    /**
     * Configuración de consulta
     * @param tipoRegistro
     * @param nuevoSerial
     * @return 
     */
    private Map<String, ?> getDatosConstructorCliente(String tipoRegistro) {
        Map<String, Object> datos = new HashMap<>();

        //Configura los métodos de las consultas
        this.setMetodosConsulta();

        //Configura los datos de la consulta
        if(this.setDatosBusqueda()){
            datos.put("tipoRegistro", tipoRegistro);

            //Obtiene los datos necesarios para la consulta
            if(tipoRegistro.equals(TipoRegistros.NACIMIENTO.getTipo())){

                datos.put("fachadaNIP", VNIPRCNFacade.class);
                datos.put("fachadaNUIP", RCNFacade.class);
                datos.put("inputNIP", this.rcnNIP);
                datos.put("inputNUIP", this.rcnNUIP);
                datos.put("metodoNIP", this.metodoRcnNip);
                datos.put("metodoNUIP", this.metodoRcnNuip);
            }else if(tipoRegistro.equals(TipoRegistros.MATRIMONIO.getTipo())){

                datos.put("fachada", RCMFacade.class);
                datos.put("input", this.rcm);
                datos.put("metodo", this.metodoRcm);

            }else if(tipoRegistro.equals(TipoRegistros.DEFUNCION.getTipo())){

                datos.put("fachada", RCDFacade.class);
                datos.put("input", this.rcd);
                datos.put("metodo", this.metodoRcd);

            }
        }

        return datos;
    }

    /**
     * Método para configurar los datos de búsqueda por serial o por Nuip
     * @return Verdadero si pudo configurar los datos adecuadamente
     */
    private Boolean setDatosBusqueda() {
        Boolean result = false;
        if(
                (this.serial != null && !this.serial.isEmpty()) || 
                (this.nuip != null && !this.nuip.isEmpty())
                ){
            result = true;
        }

        String valorAEnviar = null;
        valorAEnviar = this.serial;
        this.rcnNUIP.setSerial(valorAEnviar);
        this.rcnNIP.setSerial(valorAEnviar);
        this.rcm.setSerial(valorAEnviar);
        this.rcd.setSerial(valorAEnviar);

        valorAEnviar = this.nuip;
        this.rcnNUIP.setNuip(valorAEnviar);
        this.rcnNIP.setNip(valorAEnviar);
        
        return result;
    }

    /**
     * Configura los metodos de consulta dependiendo de los datos de serial o nuip configurados
     */
    private void setMetodosConsulta() {
        //Metodos de serial
        if(this.serial != null){
            this.metodoRcnNuip = "consultarVRCNIDSYSTEMCaso8";
            this.metodoRcnNip = "consultarVNIPRCNIDSYSTEMCaso8";
            this.metodoRcm = "consultarVRCMIDSYSTEMCaso8";
            this.metodoRcd = "consultarVRCDIDSYSTEMCaso16";
        }else if(this.nuip != null){
            this.metodoRcnNuip = "consultarVRCNIDSYSTEMCasos14_15_16";
            this.metodoRcnNip = "consultarVNIPRCNIDSYSTEMCaso16";
        }
    }
}
