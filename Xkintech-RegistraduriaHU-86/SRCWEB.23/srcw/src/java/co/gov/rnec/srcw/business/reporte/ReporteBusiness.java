/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.reporte;

import co.gov.rnec.srcw.model.Estadistico;
import co.gov.rnec.srcw.model.GrupoEstadistico;
import java.io.Serializable;
import java.util.List;

/**
 * Clase que se encarga de realizar las operaciones de sumatorias
 * tanto de de entidad para obtener totales por entidad 
 * como la sumatoria general por período. 
 * @author Cristian Camilo Caparro A. 
 */
public class ReporteBusiness  implements  Serializable
{
    /**Constructor vacío. 
     */
    public  ReporteBusiness(){}
    
    
    /**Realiza la sumatorias correspondiente por entidad para 
     * obtener totales por entidad.
     * @param grupo Grupo estadístico al cual se le va realizar el 
     *        consolidado por entidad.
     * @return Estadístico con los resultados del consolidado.
     */
    
    public Estadistico getEstadisticoTotalEntidad(GrupoEstadistico grupo)
    {
        String nombreEntidad=grupo.getNombreEntidad();
        String tipoEntidad = grupo.getTipoEntidad();

        
        int consultas = grupo.getCcDocumento().getNumeroConsultas()+
                grupo.getCcNombres().getNumeroConsultas()+
                grupo.getRcDocumento().getNumeroConsultas()+
                grupo.getRcNombres().getNumeroConsultas()+
                grupo.getTiDocumento().getNumeroConsultas()+
                grupo.getTiNombres().getNumeroConsultas();
        int  registrosConsultados =
                grupo.getCcDocumento().getNumeroRegistrosConsultados()+
                grupo.getCcNombres().getNumeroRegistrosConsultados()+
                grupo.getRcDocumento().getNumeroRegistrosConsultados()+
                grupo.getRcNombres().getNumeroRegistrosConsultados()+
                grupo.getTiDocumento().getNumeroRegistrosConsultados()+
                grupo.getTiNombres().getNumeroRegistrosConsultados();
        int  registrosEncontrados =
                grupo.getCcDocumento().getNumeroRegistrosEncontrados()+
                grupo.getCcNombres().getNumeroRegistrosEncontrados()+
                grupo.getRcDocumento().getNumeroRegistrosEncontrados()+
                grupo.getRcNombres().getNumeroRegistrosEncontrados()+
                grupo.getTiDocumento().getNumeroRegistrosEncontrados()+
                grupo.getTiNombres().getNumeroRegistrosEncontrados();
        int  registrosNoEncontrados =
                grupo.getCcDocumento().getNumeroRegistrosNoEncontrados()+
                grupo.getCcNombres().getNumeroRegistrosNoEncontrados()+
                grupo.getRcDocumento().getNumeroRegistrosNoEncontrados()+
                grupo.getRcNombres().getNumeroRegistrosNoEncontrados()+
                grupo.getTiDocumento().getNumeroRegistrosNoEncontrados()+
                grupo.getTiNombres().getNumeroRegistrosNoEncontrados();
        Estadistico e = new Estadistico();
            e.setNombreEntidad(nombreEntidad);
            e.setTipoEntidad(tipoEntidad);
            e.setNumeroConsultas(consultas);
            e.setNumeroRegistrosConsultados(registrosConsultados);
            e.setNumeroRegistrosEncontrados(registrosEncontrados);
            e.setNumeroRegistrosNoEncontrados(registrosNoEncontrados); 
        return e;
    }
    
    /**
     * Realiza las sumatorias pertinentes en el período
     * @param grupo Lista de grupos estadísticos al cual se le calcula la sumatoria. 
     * @return  Obtiene un grupo estadístico nuevo con el consolidado de los 
     *          totale por entidads.
    */
    public GrupoEstadistico getTotales(List<GrupoEstadistico> grupo){
        
        GrupoEstadistico e = new GrupoEstadistico();
        
        if( grupo!=null){
            /**Realizando sumatorias pertinentes. */
            for(GrupoEstadistico g:grupo)
            {
                e.setTipoEntidad( g.getTipoEntidad() ); 
                /*SUMATORIA RESPECTO TIPO DE CONSULTA CC*/
                /*Sumatoria con respecto a CC:Documento.**/
                e.getCcDocumento().setNumeroConsultas(
                        e.getCcDocumento().getNumeroConsultas()+
                        g.getCcDocumento().getNumeroConsultas()
                );
                e.getCcDocumento().setNumeroRegistrosConsultados(
                        e.getCcDocumento().getNumeroRegistrosConsultados()+
                        g.getCcDocumento().getNumeroRegistrosConsultados()
                );
                e.getCcDocumento().setNumeroRegistrosEncontrados(
                       e.getCcDocumento().getNumeroRegistrosEncontrados()+
                       g.getCcDocumento().getNumeroRegistrosEncontrados()
                );
                e.getCcDocumento().setNumeroRegistrosNoEncontrados(
                       e.getCcDocumento().getNumeroRegistrosNoEncontrados()+
                       g.getCcDocumento().getNumeroRegistrosNoEncontrados()
                );
                /**Sumatoria con respecto a CC:Nombres. **/
                e.getCcNombres().setNumeroConsultas(
                        e.getCcNombres().getNumeroConsultas()+
                        g.getCcNombres().getNumeroConsultas()
                );
                e.getCcNombres().setNumeroRegistrosConsultados(
                        e.getCcNombres().getNumeroRegistrosConsultados()+
                        g.getCcNombres().getNumeroRegistrosConsultados()
                );
                e.getCcNombres().setNumeroRegistrosEncontrados(
                       e.getCcNombres().getNumeroRegistrosEncontrados()+
                       g.getCcNombres().getNumeroRegistrosEncontrados()
                );
                e.getCcNombres().setNumeroRegistrosNoEncontrados(
                       e.getCcNombres().getNumeroRegistrosNoEncontrados()+
                       g.getCcNombres().getNumeroRegistrosNoEncontrados()
                );
                 /*SUMATORIA RESPECTO TIPO DE CONSULTA TI*/
                /*Sumatoria con respecto a TI:Documento.**/
                e.getTiDocumento().setNumeroConsultas(
                        e.getTiDocumento().getNumeroConsultas()+
                        g.getTiDocumento().getNumeroConsultas()
                );
                e.getTiDocumento().setNumeroRegistrosConsultados(
                        e.getTiDocumento().getNumeroRegistrosConsultados()+
                        g.getTiDocumento().getNumeroRegistrosConsultados()
                );
                e.getTiDocumento().setNumeroRegistrosEncontrados(
                       e.getTiDocumento().getNumeroRegistrosEncontrados()+
                       g.getTiDocumento().getNumeroRegistrosEncontrados()
                );
                e.getTiDocumento().setNumeroRegistrosNoEncontrados(
                       e.getTiDocumento().getNumeroRegistrosNoEncontrados()+
                       g.getTiDocumento().getNumeroRegistrosNoEncontrados()
                );
                /**Sumatoria con respecto a TI:Nombres. **/
                e.getTiNombres().setNumeroConsultas(
                        e.getTiNombres().getNumeroConsultas()+
                        g.getTiNombres().getNumeroConsultas()
                );
                e.getTiNombres().setNumeroRegistrosConsultados(
                        e.getTiNombres().getNumeroRegistrosConsultados()+
                        g.getTiNombres().getNumeroRegistrosConsultados()
                );
                e.getTiNombres().setNumeroRegistrosEncontrados(
                       e.getTiNombres().getNumeroRegistrosEncontrados()+
                       g.getTiNombres().getNumeroRegistrosEncontrados()
                );
                e.getTiNombres().setNumeroRegistrosNoEncontrados(
                       e.getTiNombres().getNumeroRegistrosNoEncontrados()+
                       g.getTiNombres().getNumeroRegistrosNoEncontrados()
                );
                  /*SUMATORIA RESPECTO TIPO DE CONSULTA TC*/
                
                /*Sumatoria con respecto a RC:Documento.**/
                e.getRcDocumento().setNumeroConsultas(
                        e.getRcDocumento().getNumeroConsultas()+
                        g.getRcDocumento().getNumeroConsultas()
                );
                e.getRcDocumento().setNumeroRegistrosConsultados(
                        e.getRcDocumento().getNumeroRegistrosConsultados()+
                        g.getRcDocumento().getNumeroRegistrosConsultados()
                );
                e.getRcDocumento().setNumeroRegistrosEncontrados(
                       e.getRcDocumento().getNumeroRegistrosEncontrados()+
                       g.getRcDocumento().getNumeroRegistrosEncontrados()
                );
                e.getRcDocumento().setNumeroRegistrosNoEncontrados(
                       e.getRcDocumento().getNumeroRegistrosNoEncontrados()+
                       g.getRcDocumento().getNumeroRegistrosNoEncontrados()
                );
                /**Sumatoria con respecto a RC:Nombres. **/
                e.getRcNombres().setNumeroConsultas(
                        e.getRcNombres().getNumeroConsultas()+
                        g.getRcNombres().getNumeroConsultas()
                );
                e.getRcNombres().setNumeroRegistrosConsultados(
                        e.getRcNombres().getNumeroRegistrosConsultados()+
                        g.getRcNombres().getNumeroRegistrosConsultados()
                );
                e.getRcNombres().setNumeroRegistrosEncontrados(
                       e.getRcNombres().getNumeroRegistrosEncontrados()+
                       g.getRcNombres().getNumeroRegistrosEncontrados()
                );
                e.getRcNombres().setNumeroRegistrosNoEncontrados(
                       e.getRcNombres().getNumeroRegistrosNoEncontrados()+
                       g.getRcNombres().getNumeroRegistrosNoEncontrados()
                );

                 /*SUMATORIA RESPECTO A LOS TOTALES POR ENTIDAD*/

                e.getTotales().setNumeroConsultas(
                        e.getTotales().getNumeroConsultas()+
                        g.getTotales().getNumeroConsultas()
                );
                e.getTotales().setNumeroRegistrosConsultados(
                        e.getTotales().getNumeroRegistrosConsultados()+
                        g.getTotales().getNumeroRegistrosConsultados()
                );
                e.getTotales().setNumeroRegistrosEncontrados(
                       e.getTotales().getNumeroRegistrosEncontrados()+
                       g.getTotales().getNumeroRegistrosEncontrados()
                );
                e.getTotales().setNumeroRegistrosNoEncontrados(
                       e.getTotales().getNumeroRegistrosNoEncontrados()+
                       g.getTotales().getNumeroRegistrosNoEncontrados()
                );
                 /*Sumatoria de entidades publicas y privas*/
               if( e.getTipoEntidad().equals(GrupoEstadistico.ENTIDAD_PUBLICA) )
                   e.setEntidadesPublicas( e.getEntidadesPublicas()+1);
               if( e.getTipoEntidad().equals(GrupoEstadistico.ENTIDAD_PRIVADA))
                   e.setEntidadesPrivadas( e.getEntidadesPrivadas() +1 ); 


            }
        
            return e;
        }
        return null;
    }
}
