package co.gov.rnec.srcw.conexionBD;

/**
 * Clase encargada de realizar la conexión a la base de datos que contiene los
 * parametros con la información del cliente solicitada por el web service.
 * @author José Polo
 */
import static co.gov.rnec.srcw.util.Constantes.DB_CONTRASENA;
import static co.gov.rnec.srcw.util.Constantes.DB_URL;
import static co.gov.rnec.srcw.util.Constantes.DB_USUARIO;
import static co.gov.rnec.srcw.util.Constantes.ERROR_CONSULTA_DATOS_CLIENTE;
import static co.gov.rnec.srcw.util.Utilidades.messageBundle;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.sql.*;

public class Conexion {

    /**
     * Realiza la conexión a la base de datos. Los datos de conexión se obtienen
     * del archivo de propiedades srcw_cliente.properties
     *
     * @return La conexión
     * @throws co.gov.rnec.srcw.util.WebServiceInvocationException 
     */
    public Connection conectar() throws WebServiceInvocationException {
        Connection cnx;
        try {
            Class.forName("com.mysql.jdbc.Driver");
            cnx = DriverManager.getConnection(DB_URL, DB_USUARIO, DB_CONTRASENA);
        } catch (SQLException | ClassNotFoundException ex) {
            Object[] messageArguments = {ex.toString()};
            throw new WebServiceInvocationException(messageBundle(ERROR_CONSULTA_DATOS_CLIENTE,messageArguments));
        }
        return cnx;
    }
}
