/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package co.gov.rnec.srcw.data.resources;
import java.io.*;
import java.sql.*;
import java.util.*;

/**
 * Clase para realizar las operaciones de consultas y actualizaciones sobre 
 * la base de datos del sistema Ani.
 *
 * Clase encargada de Administrar las conexiones dentro de la aplicación.
 * @author jmanotas@scsline.com
 * @deprecated para consultas a ANI usar clase {@link co.gov.rnec.srcw.dataaccess.dao.ANIGenericController ANIGenericController}.
 */
@Deprecated
public class ConexionManager {

    /** Instancia de la clase. */
    static private ConexionManager instance;
    /**Variable que contiene el número de clientes que se encuentran conectados a la base de datos*/
    static private int clients;
    /**Variable que carga el driver con el que se va a realizar la conexión*/
    private Vector drivers = new Vector();
    /**Variable que permite escribir el log*/
    private PrintWriter log;
    /**Variable que guarda el pool de conexiones. */
    private Hashtable pools = new Hashtable();

    /**
     * Constructor privado de la clase ConexionManager
     */
    private ConexionManager() {
        init();
    }
    /**
     * Método encargado de retornar una instancia , este método crea una nueva si el método es llamado
     * por primera vez.
     * @return <I>instance</I> Contiene la instancia simple que se va a retornar.
     */
    static synchronized public ConexionManager getInstance() {
        if (instance == null) {
            instance = new ConexionManager();
        }
        clients++;
        return instance;
    }

    /**
     * Método encargado de retornar una conexión de la base de datos por medio de la
     * variable <I>pool</I>.
     * @param name Variable que contiene el nombre pool, tal como se encuentra definido en la conexión.
     * @param con Variable que contiene la conexión.
     */
    public void freeConnection(String name, Connection con) {

        DBConnectionPool pool = (DBConnectionPool) pools.get(name);

        try{
            if (pool != null) {
                pool.freeConnection(con);
            }
        }catch(Exception e){
                System.out.println("Ha fallado la desconexion "+e.getMessage());
        }finally{
            try{
                if(con!=null){
                    con.close();
                }
            }catch(Exception e){
                System.out.println("Ha fallado la desconexion "+e.getMessage());
            }
        } 
    }
    /**
     * Método encargado de retornar una conexión abierta. Si ninguna se encuentra disponible o el máximo
     * número de conexiones no han sido rechazadas , se crea una conexión nueva.
     * @param name Variable que contiene el nombre pool, tal como se encuentra definido en la conexión
     * @return Retorna la conexión abierta por medio de la variable <I>pool</I>.
     */
    public Connection getConnection(String name) {
        DBConnectionPool pool = (DBConnectionPool) pools.get(name);
        if (pool != null) {
            return pool.getConnection();
        }
        return null;
    }

    /**
     * Método encargado de retornar una conexión abierta. Si ninguna se encuentra disponible o el máximo
     * número de conexiones no han sido rechazadas , se crea una conexión nueva.
     * Si el máximo número de conexiones es rechazado, entonces espera hasta que haya disponibles.
     * @param name Variable que contiene el nombre pool, tal como se encuentra definido en la conexión
     * @param time Variable que contiene el tiempo de conexión.
     * @return Retorna la conexión abierta por medio de la variable <I>pool</I>.
     */
    public Connection getConnection(String name, long time) {
        DBConnectionPool pool = (DBConnectionPool) pools.get(name);
        if (pool != null) {
            return pool.getConnection(time);
        }
        return null;
    }
    /**
     * Método encargado de cerrar todas las conexiones que se encuentran en el 
     * sistema y desconectar los drivers. Cuando se realiza este proceso se 
     * imprime un log con el siguiente mensaje: "Se desconectara el driver JDBC", 
     * si no se realiza el proceso entonces se imprime el siguiente mensaje: 
     * "No se puede desconectar el driver JDBC: ".
     */
    public synchronized void release() {
        // Wait until called by the last client
        if (--clients != 0) {
            return;
        }

        Enumeration allPools = pools.elements();
        while (allPools.hasMoreElements()) {
            DBConnectionPool pool = (DBConnectionPool) allPools.nextElement();
            pool.release();
        }
        Enumeration allDrivers = drivers.elements();
        while (allDrivers.hasMoreElements()) {
            Driver driver = (Driver) allDrivers.nextElement();
            try {
                DriverManager.deregisterDriver(driver);
                log("Se desconectara el driver JDBC " + driver.getClass().getName());
            }
            catch (SQLException e) {
                log(e, "No se puede desconectar el driver JDBC: " + driver.getClass().getName());
            }
        }
    }
    /**
     * Método para crear instancias DBConnectionPool basada en las propiedades.
     * A DBConnectionPool que pueden ser definidas con las siguientes propiedades:
     * <PRE>
     * &lt;poolname&gt;.url         El JDBC URL para la database
     * &lt;poolname&gt;.user        Una base de datos de usuario (opcional)
     * &lt;poolname&gt;.password    una base de datos de contraseñas (si estas son especificadas)
     * &lt;poolname&gt;.maxconn     El número máximo de conexiones
     * </PRE>
     * @param props Contiene las propiedades de conexión.
     */
    private void createPools(Properties props) {
        Enumeration propNames = props.propertyNames();
        while (propNames.hasMoreElements()) {
            String name = (String) propNames.nextElement();
            if (name.endsWith(".url")) {
                String poolName = name.substring(0, name.lastIndexOf("."));
                String url = props.getProperty(poolName + ".url");
                if (url == null) {
                    log("No se ha especificado la URL para " + poolName);
                    continue;
                }
                String user = props.getProperty(poolName + ".user");
                String password = props.getProperty(poolName + ".password");
                String maxconn = props.getProperty(poolName + ".maxconn", "0");
                int max;
                try {
                    max = Integer.valueOf(maxconn).intValue();
                }
                catch (NumberFormatException e) {
                    log("Invalido valor de maxconn " + maxconn + " para " + poolName);
                    max = 0;
                }
                // se despliegan los datos del pool.
                //System.out.print("Pool: " + poolName + "\n");
                //System.out.print("URL : " + url + "\n");
                //System.out.print("User: " + user + "\n");
                //System.out.print("Pwd : " + password + "\n");
                //System.out.print("MaxC: " + max + "\n");
                DBConnectionPool pool = new DBConnectionPool(poolName, url, user, password, max);
                pools.put(poolName, pool);
                log("Pool inicializado " + poolName);
            }
        }
    }
    /**
     * Método encargado de cargar las propiedades e inicializar las instancias con estos valores.
     * Si son cargadas correctamente las propiedades, se imprime un mensaje que dice:"Se cargaron las propiedades del archivo db.properties",
     * si no pueden suceder dos casos , el primero que no se puedan leer las propiedades del archivo y el segundo caso es
     * asegurarse que las propiedades se encuentren en el CLASSPATH, para los dos casos se imprime un mensaje.
     */
    private void init() {
        InputStream is = getClass().getResourceAsStream("/db.properties");
        Properties dbProps = new Properties();
        try {
            dbProps.load(is);
            System.out.println("Se cargaron las propiedades del archivo db.properties");
        }
        catch (Exception e) {
            System.err.println("No se pueden leer las propiedades de archivo. ");
            System.err.println("Asegurese de que db.properties se encuentre en el CLASSPATH.");
            return;
        }
        String logFile = dbProps.getProperty("logfile", "log.txt");
        try {
            System.out.println("Log: " + logFile);
            log = new PrintWriter(new FileWriter(logFile, true), true);
        }
        catch (IOException e) {
            System.err.println("No se puede abrir el archivo logico: " + logFile);
            log = new PrintWriter(System.err);
        }
        loadDrivers(dbProps);
        createPools(dbProps);
    }

    /**
     * Método para cargar y registrar todos los drivers JDBC. Estos se encontrarían listos para una
     * ConexionManager ya que es un opuesto del DBConnectionPool.
     * Varios pool pueden compartir el mismo driver.
     * Si se registran correctamente los drivers se agrega un log que dice : "Se registró el driver JDBC " ,
     * Si no entonces se agrega un log que dice: "No se pudo registrar el driver ".
     * @param props Variable que contiene las propiedades de conexión.
     */
    private void loadDrivers(Properties props) {
        String driverClasses = props.getProperty("drivers");
        StringTokenizer st = new StringTokenizer(driverClasses);
        while (st.hasMoreElements()) {
            String driverClassName = st.nextToken().trim();
            try {
                System.out.println("Driver: " + driverClassName);
                Driver driver = (Driver)Class.forName(driverClassName).newInstance();
                DriverManager.registerDriver(driver);
                drivers.addElement(driver);
                log("Se registro el driver JDBC " + driverClassName);
                //System.out.println("Se registro el driver " + driverClassName);
            } catch (Exception e) {
                log("No se puede registrar el driver JDBC: " + driverClassName + ", Exception: " + e);
                //System.out.println("No se pudo registrar el driver " + driverClassName);
            }
        }
    }

    /**
     * Método encargado de escribir un mensaje en un archivo log.
     * @param msg Variable que contiene el mensaje que se va a escribir.
     */
    private void log(String msg) {
        //log.println(new java.util.Date() + ": " + msg);
    }
    /**
     * Método encargado de escribir un mensaje con una excepción en un archivo log.
     * @param e Variable que contiene la excepción que se va a escribir.
     * @param msg Variable que contiene el mensaje que se va a escribir.
     */
    private void log(Throwable e, String msg) {
        //log.println(new java.util.Date() + ": " + msg);
        //e.printStackTrace(log);
    }

    /**
     * Clase encargada de representar un pool de conexiones. Estas se crean nuevas por demanda.
     */
    class DBConnectionPool {
        
        /**Variable contador que suma las conexiones entrantes y resta las conexiones salientes.*/
        private int checkedOut;
        /**Vector que contiene las conexiones entrantes .*/
        private Vector freeConnections = new Vector();
        /**Variable que contiene el máximo número de conexiones.*/
        private int maxConn;
        /**Variable que contiene el nombre del pool.*/
        private String name;
        /**Variable que contiene la contraseña del usuario de la base de datos.*/
        private String password;
        /**Variable que contiene el URL JDBC para la base de datos.*/
        private String URL;
        /**Variable que contiene el nombre de usuario de la base de datos.*/
        private String user;

        /**
         * Método constructor de la clase DBConnectionPool el cual crea un nuevo pool de conexiones.
         * Es utilizado en la siguiente clase:
         * <ul>
         * <li>Clase {@link ConexionManager} en el método <em>{@link #createPools(java.util.Properties) createPools()} </em></li>
         * </ul>
         * @param name Variable que contiene el nombre del pool.
         * @param URL Variable que contiene el URL JDBC para la base de datos.
         * @param user variable que contiene el nombre de usuario de la base de datos o nulo.
         * @param password Variable que contiene la constraseña del usuario de la base de datos.
         * @param maxConn Variable que contiene el maximo número de conexiones.
         */
        public DBConnectionPool(String name, String URL, String user, String password, int maxConn) {
            this.name = name;
            this.URL = URL;
            this.user = user;
            this.password = password;
            this.maxConn = maxConn;
        }

        /**
         * Método encargado de notificar si se puede esperar por conexiones, utilización de hilos.
         * @param con Variable que informa si la conexión fue notificada.
         */
        public synchronized void freeConnection(Connection con) {
            // Put the connection at the end of the Vector
            freeConnections.addElement(con);
            checkedOut--;
            notifyAll();
        }
        /**
         * Modificacion :   Se adiciona validación variable con. CCFAE009.
         * Fecha        :   22-08-2012
         * Autor        :   Juan Manuel Suarez
         *
         * Método encargado de seleccionar una conexión del vector para que el get round-robin sea utilizado,
         * Una nueva conexión es creada si al momento de chequear estas están disponibles.
         * @return <I>con</I> Variable que contiene la conexión que fue seleccionada o creada.
         */
        public synchronized Connection getConnection() {
            Connection con = null;
            if (freeConnections.size() > 0) {
                // Selecciona primero la conexion del vector
                // para que get round-robin se utilizado.
                con = (Connection) freeConnections.firstElement();
                freeConnections.removeElementAt(0);
                try {
                    /*INICIO - Se adiciona validación variable con. CCFAE009*/
                    if(con != null){
                        if (con.isClosed()) {
                            log("Se removio una mala conexion de " + name);
                            // Intenta de nuevo. Recursividad
                            con = getConnection();
                        }
                    }else{
                        // Intenta de nuevo. Recursividad
                        con = getConnection();
                    }
                    /*FIN - Se adiciona validación variable con. CCFAE009*/
                    
                }
                catch (SQLException e) {
                    log("Se removio una mala conexion de " + name);
                    // Intenta de nuevo. Recursividad
                    con = getConnection();
                }
            }
            else if (maxConn == 0 || checkedOut < maxConn) {
                con = newConnection();
            }
            if (con != null) {
                checkedOut++;
            }
            return con;
        }

        /**
         * Método que  monitorea las conexiones desde el pool. Cuando no hay conexiones libres
         * se crea una nueva validando si hay disponibilidad.
         * Si la conexión libre ha sido cerrada por la base de datos, esta es removida del pool.
         * el método espera a que existan conexiones disponibles.
         * @param timeout Variable que contiene el tiempo de espera en milisegundos.
         * @return <I>con</I> Variable que contiene la conexión que se está monitoreando.
         */
        public synchronized Connection getConnection(long timeout) {
            long startTime = new java.util.Date().getTime();
            Connection con;
            while ((con = getConnection()) == null) {
                try {
                    wait(timeout);
                }
                catch (InterruptedException e) {}
                if ((new java.util.Date().getTime() - startTime) >= timeout) {
                    // Tiempo de espera ha terminado
                    return null;
                }
            }
            return con;
        }
        /**
         * Método encargado de cerrar todas las conexiones disponibles en el Sistema Ani.
         * Este proceso se realiza por medio de la función <I>close()</I>, si la conexión es cerrada correctamente
         * se agrega un mensaje al log que dice : "Conexión cerrada para el pool " ,si no es cerrada correctamente
         * el mensaje dice: "No se puede cerrar la conexión para el pool ".
         */
        public synchronized void release() {
            Enumeration allConnections = freeConnections.elements();
            while (allConnections.hasMoreElements()) {
                Connection con = (Connection) allConnections.nextElement();
                try {
                    con.close();
                    log("Conexion cerrada para el pool " + name);
                    //System.out.println("Conexion cerrada para el pool " + name);
                }
                catch (SQLException e) {
                    log(e, "No se puede cerrar la conexion para el pool " + name);
                    //System.out.println("No se puede cerrar la conexion para el pool " + name);
                }
            }
            freeConnections.removeAllElements();
        }
        /**
         * Método para crear una nueva conexión, utilizando el usuario y contraseña, solo
         * si estas fueron especificadas.
         * Si la conexión fue creada correctamente agrega un mensaje al log que dice: "Creada una nueva conexión para el pool ",
         * si no es creada agrega un mensaje que dice: "No se puede crear una nueva conexión para URL ".
         * @return <I>con</I>- Variable que contiene la conexión creada.
         */
        private Connection newConnection() {
            Connection con = null;
            try {
                if (user == null) {
                    con = DriverManager.getConnection(URL);
                }
                else {
                    con = DriverManager.getConnection(URL, user, password);
                }
                log("Creada una nueva conexion para el pool " + name);
                //System.out.println("Creada una nueva conexion para el pool " + name);
            }
            catch (SQLException e) {
                log(e, "No se puede crear una nueva conexion para " + URL);
                //System.out.println("No se puede crear una nueva conexion para " + URL);
                return null;
            }
            return con;
        }
    }
}
