/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.manejadores;

import co.gov.rnec.srcw.consultasBD.ConsultasBD;
import co.gov.rnec.srcw.modelos.WSAnomalia;
import co.gov.rnec.srcw.modelos.WSResultadoConsultaEstadoProceso;
import co.gov.rnec.srcw.util.Utilidades;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.util.ArrayList;
import java.util.List;
import ws.operaciones.consultas.estado.Cliente;
import ws.operaciones.consultas.estado.ConsultaEstado;
import ws.operaciones.consultas.estado.ConsultaEstadoResponse;

/**
 * Clase encargada de manejar la fachada Consulta Estado (vinculación,
 * complementación, corrección), en esta clase se crean los parametros (objetos)
 * enviados al web service.
 *
 * @author ljreyes
 */
public class ManejoConsultaEstado {

    /**
     * Crea un objeto {@code ConsultaVinculacion} con el datod de la consulta de
     * vinculación.
     *
     * @param nut nuip o nip a consultar.
     *
     * @return objeto tipo {@code ConsultaEstado}.
     */
    public static ConsultaEstado createCasoConsulta(Long nut) {
        ConsultaEstado consultaEstado = new ConsultaEstado();
        consultaEstado.setNUT(nut);
        return consultaEstado;
    }
    
    /**
     * Crea un objeto {@code WSResultadoConsultaEstadoProceso} a partir de la 
     * respuesta de la consulta de estado.
     * 
     * @param response
     *        respuesta del webservice de consulta de estado.
     * 
     * @return respouesta de webservices parseada-
     */
    public static WSResultadoConsultaEstadoProceso resultadoConsultaParser(ConsultaEstadoResponse response) {
        List<WSAnomalia> anomalias;
        
        try {
            WSResultadoConsultaEstadoProceso resultadoConsultaEstadoProceso = new WSResultadoConsultaEstadoProceso();

            resultadoConsultaEstadoProceso.setNUT(response.getNUT());
            resultadoConsultaEstadoProceso.setEstadoIRG(response.getIRGEstado());
            resultadoConsultaEstadoProceso.setResultadoIRG(response.getIRGResultado());
            resultadoConsultaEstadoProceso.setCodigoErrorIRG(response.getIRGCodError());
            resultadoConsultaEstadoProceso.setDescripcionErrorIRG(response.getIRGDescError());
            
            if (response.getAnomalias() != null && response.getAnomalias().getAnomalia() != null && response.getAnomalias().getAnomalia().size() > 0) {
                anomalias = new ArrayList<>();
                
                for (int i = 0; i < response.getAnomalias().getAnomalia().size() ; i++) {
                    anomalias.add(
                            new WSAnomalia(
                                    response.getAnomalias().getAnomalia().get(i).getCodigo(), 
                                    response.getAnomalias().getAnomalia().get(i).getDescripcion(), 
                                    response.getAnomalias().getAnomalia().get(i).getCodigoOficina(), 
                                    Utilidades.getFecha(response.getAnomalias().getAnomalia().get(i).getFecha(), "yyyyMMdd")
                            )
                    );
                }
                
                resultadoConsultaEstadoProceso.setIRGAnomalias(anomalias);
            }
            
            return resultadoConsultaEstadoProceso;
        } finally {
            anomalias = null;
        }
    }

    /**
     * Devuelve la información del cliente que requiere el web service para
     * realizar la conexión.
     *
     * @return objeto de tipo {@code ws.consultas.vinculacion.Cliente}
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public static Cliente getCliente() throws WebServiceInvocationException {
        Cliente cliente = new Cliente();
        ConsultasBD datosConexionCliente = ConsultasBD.getInstanceConsultaBD();
        ArrayList<String> datosCliente = datosConexionCliente.getClienteInfoDB();
        cliente.setIPHost(datosCliente.get(0));
        cliente.setIPCliente(datosCliente.get(1));
        cliente.setMACHost(datosCliente.get(2));
        cliente.setMACCliente(datosCliente.get(3));
        cliente.setIDCliente(datosCliente.get(4));
        cliente.setClaveCliente(datosCliente.get(5));
        return cliente;
    }
}
