/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.manejadores;

import co.gov.rnec.srcw.consultasBD.ConsultasBD;
import co.gov.rnec.srcw.modelos.notasRcx.WSApellidos;
import co.gov.rnec.srcw.modelos.notasRcx.WSCodigoRespuesta;
import co.gov.rnec.srcw.modelos.notasRcx.WSNAFSIRG;
import co.gov.rnec.srcw.modelos.notasRcx.WSNombres;
import co.gov.rnec.srcw.modelos.notasRcx.WSNotaRCx2;
import co.gov.rnec.srcw.modelos.notasRcx.WSNotasRCx2;
import co.gov.rnec.srcw.modelos.notasRcx.WSRcx;
import co.gov.rnec.srcw.modelos.notasRcx.WSResultado;
import co.gov.rnec.srcw.modelos.notasRcx.WSResultadoConsultaNotasRCX;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.util.ArrayList;
import java.util.List;
import ws.consultas.notas.Cliente;
import ws.consultas.notas.ConsultaNotasRCX;
import ws.consultas.notas.ConsultaNotasRCXResponse;
import ws.consultas.notas.NotaRCx2;
import ws.consultas.notas.Rcx;

/**
 * Clase encargada de manejar la fachada Consulta Notas RCX, en esta clase se
 * crean los parametros (Objetos) enviados al web service.
 *
 * @author jdsanchez
 */
public class ManejoConsultaNotasRCX {

    /**
     * Crea un objeto {@code ConsultaNotasRCX} con los datos de la consulta de
     * la nota
     *
     * @param fechaInscripcion
     * @param serial
     * @param tipoRegistro
     * @return objeto tipo {
     * @ConsultaNotasRCX}.
     */
    public static ConsultaNotasRCX createConsultaNotasRCX(String fechaInscripcion, String serial, String tipoRegistro) {
        ConsultaNotasRCX consultaNotasRCX = new ConsultaNotasRCX();
        consultaNotasRCX.setFechaInscripcion(fechaInscripcion);
        consultaNotasRCX.setSerial(serial);
        consultaNotasRCX.setTipoRegistro(tipoRegistro);
        return consultaNotasRCX;
    }

    /**
     * Crea objeto {@code WSResultadoConsultaNotasRCX} a partir de la respuesta
     * de la consulta de notas rcx
     *
     * @param response respuesta del web service de consulta de notas rcx
     * @return respuesta del web services parseada
     */
    public static WSResultadoConsultaNotasRCX resultadoConsultaNotasRCXParser(ConsultaNotasRCXResponse response) {
        WSResultadoConsultaNotasRCX resultadoConsultaNotasRCX = new WSResultadoConsultaNotasRCX();
        if(response.getResultado() != null ){
            if(response.getResultado().getCodigoRespuesta() != null){
                WSCodigoRespuesta codigoRespuesta = new WSCodigoRespuesta(response.getResultado().getCodigoRespuesta().getEstado().value(), response.getResultado().getCodigoRespuesta().getCodigoError().value(), response.getResultado().getCodigoRespuesta().getError());
                WSResultado resultado = new WSResultado(response.getResultado().getNUT(), codigoRespuesta);
                resultadoConsultaNotasRCX.setResultado(resultado);
            }
        }
        
        if(response.getRCX() != null && !response.getRCX().isEmpty()){
            List<WSRcx> rcxs = new ArrayList<>();
            WSNAFSIRG nafs = null;
            WSNotasRCx2 notas = null;
            for(Rcx r: response.getRCX()){
                if(r.getNAFS() != null){
                    WSNombres nombres = null;
                    WSApellidos apellidos = null;
                    if(r.getNAFS().getNombres() != null){
                        nombres = new WSNombres(r.getNAFS().getNombres().getNombre1(), r.getNAFS().getNombres().getNombre2());
                    }
                    if(r.getNAFS().getApellidos() != null){
                        apellidos = new WSApellidos(r.getNAFS().getApellidos().getApellido1(), r.getNAFS().getApellidos().getApellido2());
                    }
                    
                    nafs = new WSNAFSIRG(nombres, apellidos , r.getNAFS().getFecha(), r.getNAFS().getGenero());
                }
                if(r.getNotas() != null && r.getNotas().getNota() != null && !r.getNotas().getNota().isEmpty()){
                    notas = new WSNotasRCx2();
                    notas.setNota(new ArrayList<>());
                    for(NotaRCx2 n: r.getNotas().getNota()){
                        notas.getNota().add(new WSNotaRCx2(n.getIdComentario(), n.getTipoComentario(), n.getDetalle(), n.getCodOficina() , n.getTipoOperacion(), n.getFechaCreacion()));
                    }
                }
                WSRcx rcx = new WSRcx(nafs, notas);
                rcxs.add(rcx);
            }
            resultadoConsultaNotasRCX.setRcx(rcxs);
        }
        
        return resultadoConsultaNotasRCX;
    }

    /**
     * Devuelve la información del cliente que requiere el web service para
     * realizar la conexión.
     *
     * @return objeto de tipo {@code ws.consultas.notas.Cliente}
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
