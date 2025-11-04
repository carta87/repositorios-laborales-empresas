package co.gov.rnec.srcw.consultasBD;

import co.gov.rnec.srcw.conexionBD.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import static co.gov.rnec.srcw.util.Constantes.CLAVE_CLIENTE_PARAM;
import static co.gov.rnec.srcw.util.Constantes.ERROR_CONSULTA_DATOS_CLIENTE;
import static co.gov.rnec.srcw.util.Constantes.ID_CLIENTE_PARAM;
import static co.gov.rnec.srcw.util.Constantes.IP_CLIENTE_PARAM;
import static co.gov.rnec.srcw.util.Constantes.IP_HOST_PARAM;
import static co.gov.rnec.srcw.util.Constantes.MAC_CLIENTE_PARAM;
import static co.gov.rnec.srcw.util.Constantes.MAC_HOST_PARAM;
import static co.gov.rnec.srcw.util.Utilidades.messageBundle;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.util.ArrayList;
import static co.gov.rnec.srcw.util.Constantes.ERROR_ACTUALIZAR_CLAVE;
import static co.gov.rnec.srcw.util.Constantes.LLAVE_CLIENTE_PARAM;

/**
 * Realiza las consultas necesarias a la base de datos local SIRCANI
 *
 * @author José Polo
 */
public class ConsultasBD {

    private static ConsultasBD INSTANCE;
    private static final String ERROR_CERRAR_CONEXION = "Error al cerrar la conexi\\u00f3n la base de datos.";

    private ConsultasBD() {
    }

    public static ConsultasBD getInstanceConsultaBD() {
        if (INSTANCE == null) {
            synchronized (ConsultasBD.class) {
                if (INSTANCE == null) {
                    INSTANCE = new ConsultasBD();
                }
            }
        }
        return INSTANCE;
    }

    protected Object readResolve() {
        return getInstanceConsultaBD();
    }

    /**
     * Obtiene los datos del cliente desde la base de datos SIRCANI
     *
     * @return Un ArrayList de Strings con los datos de conexión.
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException
     */
    public ArrayList<String> getClienteInfoDB() throws WebServiceInvocationException {

        ArrayList<String> datosConexion = new ArrayList<String>();
        Conexion conn = new Conexion();
        Connection conexion = null;
        PreparedStatement consulta = null;
        try {
            conexion = conn.conectar();
            consulta = conexion.prepareStatement("SELECT valor "
                    + "FROM SIRCANI_PARAMETRO "
                    + "WHERE ID IN (?,?,?,?,?,?)");
            consulta.setInt(1, Integer.valueOf(IP_HOST_PARAM));
            consulta.setInt(2, Integer.valueOf(IP_CLIENTE_PARAM));
            consulta.setInt(3, Integer.valueOf(MAC_HOST_PARAM));
            consulta.setInt(4, Integer.valueOf(MAC_CLIENTE_PARAM));
            consulta.setInt(5, Integer.valueOf(ID_CLIENTE_PARAM));
            consulta.setInt(6, Integer.valueOf(CLAVE_CLIENTE_PARAM));

            ResultSet resultado = consulta.executeQuery();

            while (resultado.next()) {
                datosConexion.add(resultado.getString("valor"));
            }
            return datosConexion;
        } catch (SQLException ex) {
            Object[] messageArguments = {ex.toString()};
            throw new WebServiceInvocationException(messageBundle(ERROR_CONSULTA_DATOS_CLIENTE, messageArguments));
        } catch (WebServiceInvocationException ex) {
            throw ex;
        } finally {
            try {
                if (consulta != null) {
                    consulta.close();
                }
                if (conexion != null) {
                    conexion.close();
                }
            } catch (SQLException ex) {
                Object[] messageArguments = {ex.toString()};
                throw new WebServiceInvocationException(messageBundle(ERROR_CERRAR_CONEXION, messageArguments));
            }
        }
    }

    /**
     * Actualiza la contrase\u00f1a del cliente en la base de datos SIRCANI
     *
     * @param contrasena
     * @throws WebServiceInvocationException
     */
    public void actualizarContrasena(String contrasena) throws WebServiceInvocationException {
        Conexion conn = new Conexion();
        Connection conexion = null;
        PreparedStatement consulta = null;
        try {
            conexion = conn.conectar();
            consulta = conexion.prepareStatement("UPDATE SIRCANI_PARAMETRO "
                    + "SET valor = ?"
                    + "WHERE ID = ?");
            consulta.setString(1, contrasena);
            consulta.setInt(2, Integer.valueOf(CLAVE_CLIENTE_PARAM));

            if (consulta.executeUpdate() == 0) {
                throw new WebServiceInvocationException(ERROR_ACTUALIZAR_CLAVE);
            }

        } catch (SQLException ex) {
            Object[] messageArguments = {ex.toString()};
            throw new WebServiceInvocationException(messageBundle(ERROR_ACTUALIZAR_CLAVE, messageArguments));
        } catch (WebServiceInvocationException ex) {
            throw ex;
        } finally {
            try {
                if (conexion != null) {
                    conexion.close();
                }
                if (consulta != null) {
                    consulta.close();
                }
            } catch (SQLException ex) {
                Object[] messageArguments = {ex.toString()};
                throw new WebServiceInvocationException(messageBundle(ERROR_CERRAR_CONEXION, messageArguments));
            }
        }
    }

    /**
     * Obtiene la llave usada para cifrar la contraseñ\u00e1a desde la base de
     * datos SIRCANI
     *
     * @return
     * @throws WebServiceInvocationException
     */
    public String getLlaveCifrado() throws WebServiceInvocationException {
        Conexion conn = new Conexion();
        Connection conexion = null;
        PreparedStatement consulta = null;
        try {
            conexion = conn.conectar();
            consulta = conexion.prepareStatement("SELECT valor "
                    + " from SIRCANI_PARAMETRO "
                    + "WHERE ID = ?");
            consulta.setInt(1, Integer.valueOf(LLAVE_CLIENTE_PARAM));

            ResultSet resultado = consulta.executeQuery();
            resultado.next();
            return resultado.getString("valor");
        } catch (SQLException ex) {
            Object[] messageArguments = {ex.toString()};
            throw new WebServiceInvocationException(messageBundle(ERROR_CONSULTA_DATOS_CLIENTE, messageArguments));
        } catch (WebServiceInvocationException ex) {
            throw ex;
        } finally {
            try {
                if (conexion != null) {
                    conexion.close();
                }
                if (consulta != null) {
                    consulta.close();
                }
            } catch (SQLException ex) {
                Object[] messageArguments = {ex.toString()};
                throw new WebServiceInvocationException(messageBundle(ERROR_CERRAR_CONEXION, messageArguments));
            }
        }
    }
}
