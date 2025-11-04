/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.data.resources;

import java.sql.*;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

/**
 * Clase encargada de realizar la conexión a la base de datos por medio de unos parámetros de conexión.
 * @author jmanotas@scsline.com
 * @deprecated para consultas a ANI usar clase {@link co.gov.rnec.srcw.dataaccess.dao.ANIGenericController ANIGenericController}.
 */
@Deprecated
public class ConexionDB extends Object implements ServletContextListener {
    /**Constante de parámetro de conexión.*/
    public static String STR_MYSQL_DRV   = "com.mysql.jdbc.Driver";
    /**Constante de parámetro de conexión.*/
    public static String STR_MYSQL_PTC   = "jdbc:mysql://";
    /**Contiene el nombre del servidor de la base de datos.*/
    public static String STR_MYSQL_DNS;//  = "localhost:3306/"
    /**Contiene el nombre de la base de datos del Sistema Ani.*/
    public static String STR_MYSQL_DBN;//   = "prueba";
    /**Contiene la dirección donde se encuentra la base de datos.*/
    public static String STR_MYSQL_URL;
    /** Contiene el nombre del usuario usado para conectarse a la base de datos. */
    public static String STR_MYSQL_USR;//   = "root";

    /**Contiene la contraseña del usuario usada para conectarse a la base de datos.*/
    public static String STR_MYSQL_PWD;//   = "12345678";
    /**Contiene el nombre del Pol de conexiones.*/
    public static String STR_MYSQL_POL   = "rnec_01";
    //De base de datos
    /**Objeto que establece la conexión con el origen de los datos.*/
    public Connection CONN             = null;
    /**Objeto encargado de enviar las sentencias al controlador de la base de datos.*/
    public Statement STMT              = null;
    /**Objeto que reduce el tiempo de ejecución de un Statement, ya que se utilizan para enviar sentencias precompiladas a la Base de datos.*/
    public PreparedStatement PSTMT     = null;
    /**Objeto encargado de recibir los datos devueltos desde la base de datos, por la consulta realizada.*/
    public ResultSet RS                = null;
    /**Objeto que se utiliza para obtener los meta-datos de la consulta.*/
    public ResultSetMetaData RSMD      = null;
    /**Objeto que contiene una cadena de conexiones.*/
    public StringBuffer SQL;
    /**Objeto para la administración de conexiones.*/
    public ConexionManager connMgr = null;
    /**Contiene las filas afectadas sobre las tablas en la base de datos.*/
    public static long AffectedRows    = 0;
    /**Contiene los mensajes de error que se le muestra a los usuarios cuando no se puede conectar a la base datos*/
    public String mensaje_error = null;

    /**
     * Método constructor encargado de crear una nueva instancia para la conexión con la base de datos,
     * por medio de los parámetros de conexión.
     */
    public ConexionDB() {
        try {
            STR_MYSQL_URL = STR_MYSQL_PTC + STR_MYSQL_DNS + STR_MYSQL_DBN;
            SQL = new StringBuffer();
            connMgr = ConexionManager.getInstance();
        }catch(Exception e){
            System.out.println(e.getMessage());
            //e.printStackTrace();
        }
    }

    /**
     * Método para generar una instancia de Statement para ejecutar los querys de  las diferentes consultas
     * que se realizan en el sistema Ani.
     * @throws java.sql.SQLException
     * @throws java.lang.Exception
     */
    public void connectMySql() throws SQLException, Exception {
        connectMySQL();
        STMT = CONN.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
    }
    /**
     * Método que se encarga de limpiar el StringBuffer SQL para no ocasionar conflictos en las consultas.
     */
    public void SQLClear() {
        SQL.delete(0, SQL.length());
    }
    /**
     * Método encargado de ejecutar la sentencia sql que es cargada en el StringBuffer SQL.
     * La ejecución de la sentencia retorna el objeto RS de tipo ResultSet.
     * También el miembro AffectedRows es cargado con el número de registros extraídos de la base de datos.
     * Si las sentencias no se pueden ejecutar se agrega una mensaje de error a la variable {@link #mensaje_error} 
     * que dice: "No se ha instanciado la conexión con la BD, CONN es nulo!... No se puede ejecutar la sentencia SQL!.
     * @return <i>intResult</i> Variable tipo long que retorna las columnas afectadas.
     * @throws java.sql.SQLException
     * @throws java.lang.Exception
     */
    public long executeSQLQuery() throws SQLException, Exception {
        long intResult = -1;
        if (CONN == null) {
            mensaje_error = "No se ha instanciado la conexion con la BD, CONN es nulo!... No se puede ejecutar la sentencia SQL!.";
            System.out.println(mensaje_error);
            throw new Exception(mensaje_error);
        }
        STMT = CONN.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
        RS = STMT.executeQuery(SQL.toString());
        RS.last();
        intResult = RS.getRow();
        RS.beforeFirst();
        RSMD = RS.getMetaData();
        AffectedRows = intResult;
        
        return intResult;
    }
    /**
     * Método encargado de ejecutar la sentencia sql de actualización (Update), 
     * almacenada en el atributo {@link #SQL}.
     * También el miembro AffectedRows es cargado con el número de registros afectados por la sentencia sql.
     * Si las sentencias no se pueden ejecutar se agrega un mensaje de error a la variable {@link #mensaje_error} que dice:
     * "No se ha instanciado la conexión con la BD CONN es nulo!... No se puede ejecutar la sentencia SQL!.
     * @return <i>intResult</i> Variable tipo long que retorna las columnas afectadas.
     * @throws java.sql.SQLException
     * @throws java.lang.Exception
     */
    public long executeSQLUpdate() throws SQLException, Exception {
        long intResult = -1;
        
        if (CONN == null) {
            mensaje_error = "No se ha instanciado la conexión con la BD CONN es nulo!... No se puede ejecutar la sentencia SQL!.";
            System.out.println(mensaje_error);
            throw new Exception(mensaje_error);
        }else{
            PSTMT = CONN.prepareStatement(SQL.toString());
            intResult = PSTMT.executeUpdate();
            PSTMT=null;
            //CONN.commit();
            AffectedRows = intResult;
        }
        
        return intResult;
    }
    /**
     * Método que se encarga de obtener o establecer una conexión con la base de datos postgresql
     * que se encuentra administrada por el Pool de conexiones.
     * Cuando se obtiene esta conexión se imprime un mensaje que dice: "Se obtuvo una conexión del pool XXX "
     * @throws java.sql.SQLException
     * @throws java.lang.Exception
     */
    protected void connectMySQL() throws SQLException, Exception {
        CONN = connMgr.getConnection(STR_MYSQL_POL);
        if (CONN == null) {
            Class.forName(STR_MYSQL_DRV);
            DriverManager.registerDriver((com.mysql.jdbc.Driver)Class.forName(STR_MYSQL_DRV).newInstance());
            CONN = DriverManager.getConnection(STR_MYSQL_URL, STR_MYSQL_USR, STR_MYSQL_PWD);
            //System.out.println("No se pudo obtener una conexion del pool " + STR_MYSQL_POL);
            //System.out.println("Fue necesario establecer una conexion sin el pool.");
        } else {
            System.out.println("Se obtuvo una conexion del pool " + STR_MYSQL_POL);
        }
    }
    
    /**
     * Método que por medio de un objeto CallableStatement permite llamar procedimientos almacenados, para poder
     * ser ejecutados.
     * @param call Variable para realizar el llamado al proceso almacenado.
     * @return <i>cstmt</i> Objeto tipo CallableStatement
     * @throws java.sql.SQLException
     * @throws java.lang.Exception
     */
    public CallableStatement prepareCall(String call) throws SQLException, Exception {
        CallableStatement cstmt = null;
        
        CONN = connMgr.getConnection(STR_MYSQL_POL);
        if (CONN == null) {
            Class.forName(STR_MYSQL_DRV);
            DriverManager.registerDriver((com.mysql.jdbc.Driver)Class.forName(STR_MYSQL_DRV).newInstance());
            //CONN = DriverManager.getConnection(STR_MYSQL_URL, STR_MYSQL_USR, STR_MYSQL_PWD);
            CONN = DriverManager.getConnection(STR_MYSQL_URL+"?user="+STR_MYSQL_USR+"&password="+STR_MYSQL_PWD+"&noAccessToProcedureBodies=true");

        } else {
            System.out.println("Se obtuvo una conexion del pool " + STR_MYSQL_POL);
        }
        
        cstmt = CONN.prepareCall(call);

        return cstmt;
    }
    
    /**
     * Método que por medio de un objeto PreparedStatement permite realizar consultas a la base de datos.
     * @param consulta consulta sql a realizar.
     * @return <i>cstmt</i> objeto de la clase PreparedStatement.
     * @throws java.sql.SQLException
     * @throws java.lang.Exception
     */
    public PreparedStatement prepareStatement(String consulta) throws SQLException, Exception {
        PreparedStatement cstmt = null;

        CONN = connMgr.getConnection(STR_MYSQL_POL);
        if (CONN == null) {
            Class.forName(STR_MYSQL_DRV);
            DriverManager.registerDriver((com.mysql.jdbc.Driver)Class.forName(STR_MYSQL_DRV).newInstance());
            CONN = DriverManager.getConnection(STR_MYSQL_URL + "?user=" + STR_MYSQL_USR + "&password=" + STR_MYSQL_PWD + "&noAccessToProcedureBodies=true");
        } else {
            System.out.println("Se obtuvo una conexion del pool " + STR_MYSQL_POL);
        }
        
        cstmt = CONN.prepareStatement(consulta);
        
        return cstmt;
    }
    
    /**
     * Método encargado de retornar el String del valor de una columna del objeto RS actual,
     * si el valor es Null o vacío , se retorna un espacio "&nbsp;"
     * @param column_name Variable que contiene el nombre de la columna de la cual se desea obtener el valor.
     * @return <i>strResult</i> - Variable tipo String que contiene el String del valor de una columna.
     * @throws java.sql.SQLException
     * @throws java.lang.Exception
     */
    public String getColumn(String column_name) throws SQLException, Exception {
        String strResult = null;
        if ((RS != null)) {
            if ( RS.getString(column_name) == null || RS.getString(column_name).trim().equals("") ) {
                    strResult = "&nbsp;";
            } else {
                    strResult = RS.getString(column_name);
                }
            if (strResult.length() == 0) {
                strResult = "&nbsp;";
            }
        }
        
        return strResult;
    }
    /**
     * Método encargado de terminar la conexión con la base de datos ,
     * este proceso se puede realizar por medio de la función <i>close()</i>.
     * Si no se logra realizar la desconexión se imprime un mensaje que dice: "Ha fallado la desconexion ".
     */
    public void desconectar(){
        try{
            if(RS != null) {
                RS.close();
            }
            connMgr.freeConnection(STR_MYSQL_POL, CONN);
            CONN.close();
        }
        catch(java.sql.SQLException e){
            System.out.println("Ha fallado la desconexion "+e.getMessage());
        }
    }

    /**
     * Método que finaliza la conexión.
     */
    @Override
    public void finalize(){
        this.desconectar();
    }

    /**
     * Método encargado de inicializar los parámetros de configuración que se utilizan para conectar la base de datos,
     * los cuales son el nombre del servidor (ServerName), el nombre de la base de datos(DataBaseName) , el nombre de usuario (UserName)
     * y la contraseña (PwdName).
     * @param sce instancia del servlet de contexto.
     */
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        //Inicializa los parametros de configuracion
//        STR_MYSQL_DNS = sce.getServletContext().getInitParameter("ServerName").toString().trim()+":"+sce.getServletContext().getInitParameter("PortName").toString().trim()+"/";
//        STR_MYSQL_DBN = sce.getServletContext().getInitParameter("DataBaseName").toString().trim();
//        STR_MYSQL_USR = sce.getServletContext().getInitParameter("UserName").toString().trim();
//        STR_MYSQL_PWD = sce.getServletContext().getInitParameter("PwdName").toString();
    }

    /**
     * Método que se ejecuta cuando se cierra la aplicación.
     * @param sce instancia del servlet de contexto.
     */
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        //throw new UnsupportedOperationException("Not supported yet.");
    }
}