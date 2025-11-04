/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.dataaccess.dao.ani;

import co.gov.rnec.srcw.data.resources.ConexionDB;
import co.gov.rnec.srcw.model.ani.Ani;
import co.gov.rnec.srcw.model.ani.Localidad;
import co.gov.rnec.srcw.model.ani.Particula;
import co.gov.rnec.srcw.model.ani.Vigencia;
import java.util.Date;

/**
 * <p>
 * Clase encargada de realizar las operaciones sobre la tabla ani.
 * <br>
 * Fecha de Creación: 22/01/2013
 * </p>
 * @author Leonardo Reyes - IDSYSTEM
 */
public class AniDao {
    /** Mensaje generado al realizar una operación sobre la tabla ani. */
    private String msgResultado;
    
    /**
     * Crea un objeto {@code AniDao} vacio.
     */
    public AniDao() {
        super();
    }
    
    /**
     * Retorna el mensaje generado al realizar una operación sobre la tabla ani.
     * @return {@link #msgResultado}.
     */
    public String getMensajeResultado() {
        return msgResultado;
    }
    
    /**
     * <p>Busca la información básica de una cédula.</p>
     * @param aniNuip número de cédula a buscar.
     * return objeto de la clase {@link co.gov.rnec.srcw.model.ani.Ani} con 
     *        la información encontrada.
     */
    public Ani buscarNuip(long aniNuip) {
        Ani ani = null;
        ConexionDB conexion = new ConexionDB();
        
        try {
            conexion.connectMySql();
            conexion.SQLClear();
            conexion.SQL.append("SELECT ");
            conexion.SQL.append("ani.ANINuip, ");                                                                //1
            conexion.SQL.append("IFNULL(DATE_FORMAT(ani.ANIFchExpedicion,'%d/%m/%Y'),'') AS fechaexpedicion, "); //2
            conexion.SQL.append("ani.LUGIdExpedicion, ");                                                        //3
            conexion.SQL.append("LocalidadExpedicion.LOCDescrCompletaRuta AS LugarExpedicion, ");                //4
            conexion.SQL.append("ani.ANIApellido1, ");                                                           //5
            conexion.SQL.append("ani.PARId, ");                                                                  //6
            conexion.SQL.append("particula.PARDescr, ");                                                         //7
            conexion.SQL.append("ani.ANIApellido2, ");                                                           //8
            conexion.SQL.append("ani.ANINombre1, ");                                                             //9
            conexion.SQL.append("ani.ANINombre2, ");                                                             //10
            conexion.SQL.append("vigencia.VIGId, ");                                                             //11
            conexion.SQL.append("vigencia.VIGDescr ");                                                           //12
            
            conexion.SQL.append("FROM ani  ");
            conexion.SQL.append("LEFT JOIN localidad AS LocalidadExpedicion ON (ani.LUGIdExpedicion = LocalidadExpedicion.LUGId) ");
            conexion.SQL.append("LEFT JOIN particula ON (ani.PARId = particula.PARId) ");
            conexion.SQL.append("LEFT JOIN vigencia ON (ani.VIGId = vigencia.VIGId) ");
            
            conexion.SQL.append("WHERE LocalidadExpedicion.LUGId IS NOT NULL ");
            conexion.SQL.append("  AND particula.PARId IS NOT NULL ");
            conexion.SQL.append("  AND vigencia.VIGId IS NOT NULL ");
            
            if (aniNuip > 0) {
                conexion.SQL.append("AND ani.ANINuip = ").append(aniNuip).append(" ");
            } else {
                conexion.SQL.append("AND ani.ANINuip = -1 ");
            }

            if (conexion.executeSQLQuery() > 0) {
                while (conexion.RS.next()) {
                    ani = new Ani(conexion.RS.getLong(1), conexion.RS.getString(2), 
                            new Localidad(conexion.RS.getLong(3), conexion.RS.getString(4)), 
                            conexion.RS.getString(5),
                            (new Particula(conexion.RS.getInt(6), conexion.RS.getString(7))),
                            conexion.RS.getString(8), conexion.RS.getString(9), conexion.RS.getString(10), 
                            (new Vigencia(conexion.RS.getInt(11), conexion.RS.getString(12))));
                }
            }
        } catch (Exception e) {
            this.msgResultado = "Error al consultar un nuip : " + e.getMessage();
            System.out.println(new Date() + " - SRCW - " + this.msgResultado);
        } finally {
            try {
                conexion.desconectar();
            } catch (Exception e) {
                System.out.println("Ha fallado la desconexion " + e.getMessage());
            }
        }
        return ani;
    }
}
