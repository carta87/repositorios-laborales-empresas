/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package resources;

import java.text.SimpleDateFormat;
import java.util.Date;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.persistence.EntityManagerFactory;
import org.apache.tomcat.dbcp.dbcp2.BasicDataSource;

/**
 * Archivo de configuraciÃ³n para la ejecuciÃ³n de pruebas unitarias y de integraciÃ³n
 * @author cesar.caÃ±as
 * 2019-08-28
 */
public class TestConfig {
    
    /**
     * Atributo que verifica que ya se haya hecho la configuraciÃ³n de acceso a la base de datos
     */
    private static Boolean configuradoDB = false;
    
    public static EntityManagerFactory emf1;
    public static EntityManagerFactory emf2;
    private static Integer numeroCondicion;
    private static String metodoActual;
    private static String clasePrueba;

    /**
     * MÃ©todo para configurar la conexiÃ³n a la base de datos en el contexto de ejecuciÃ³n de las pruebas
     * @throws NamingException 
     * Se lanza si no se es capaz de generar una instancia del InitialContext
     */
    public static void setUpDBConnection() throws NamingException{
        if(!configuradoDB){

            // Create initial context
            System.setProperty(Context.INITIAL_CONTEXT_FACTORY,
                "org.apache.naming.java.javaURLContextFactory");
            System.setProperty(Context.URL_PKG_PREFIXES,
                "org.apache.naming");

            final BasicDataSource ds = new BasicDataSource();
            ds.setDriverClassName("com.mysql.jdbc.Driver");
            ds.setUsername("desarrollador4");
            ds.setPassword("98sergio05portilla18");
            ds.setUrl("jdbc:mysql://172.20.60.76:3306/SIRCANI?zeroDateTimeBehavior=convertToNull");

            InitialContext ic = new InitialContext();

            ic.createSubcontext("java:");
            ic.createSubcontext("java:comp");
            ic.createSubcontext("java:comp/env");
            ic.createSubcontext("java:comp/env/jdbc");

            ic.bind("java:comp/env/jdbc/srcwDS", ds);
            configuradoDB = true;
        }
    }

    public static void inicioPruebaMetodo(String nombreMetodo) {
        TestConfig.metodoActual = nombreMetodo;
        System.out.println("  Método " + nombreMetodo + ". Condiciones de prueba:");
        TestConfig.numeroCondicion = 0;
    }

    public static String logCondicion(String mensaje) {
        TestConfig.numeroCondicion++;
        System.out.println("    - Condición "+ TestConfig.numeroCondicion +": " + mensaje);
        return "Falló condición " + TestConfig.numeroCondicion;
    }

    public static void finPruebaMetodo() {
        System.out.println("  Fin de pruebas para método: " + TestConfig.metodoActual);
        System.out.println();
    }

    public static void inicioPruebaClase(String nombreClase) {
        TestConfig.clasePrueba = nombreClase;
        String fecha = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        System.out.println("PRUEBA DE LA CLASE " + TestConfig.clasePrueba + ": " + fecha);
    }
}
