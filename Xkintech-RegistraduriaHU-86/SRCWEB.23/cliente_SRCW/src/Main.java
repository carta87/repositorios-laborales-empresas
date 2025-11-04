
import co.gov.rnec.srcw.fachadas.ConsultaVinculacionFacade;
import co.gov.rnec.srcw.fachadas.VNIPRCNFacade;
import co.gov.rnec.srcw.fachadas.VTIFacade;
import co.gov.rnec.srcw.manejadores.ManejoCambioClave;
import co.gov.rnec.srcw.modelos.VNIPRCNDatos;
import co.gov.rnec.srcw.modelos.WSResultadoConsultaVinculacion;
import co.gov.rnec.srcw.modelos.VTIDatos;
import co.gov.rnec.srcw.util.WebServiceInvocationException;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import ws.consultas.vniprcn.RegistroVNIPRCN;
import ws.consultas.vti.RegistroVTI;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 *
 * @author user
 */
public class Main {

    private static final Logger LOG = Logger.getLogger(Main.class.getName());

    private static final VTIFacade VTIFACADEINSTANCE = VTIFacade.getInstance();
    private static final VNIPRCNFacade VNIPRCNFacadeINSTANCE = VNIPRCNFacade.getInstance();
    private static final ConsultaVinculacionFacade CONSULTAVINCULACIONFACADE_INSTANCE = ConsultaVinculacionFacade.getInstance();

    public static void main(String[] args) {
        System.out.println("Iniciando");
        
        if (args != null && args.length > 0) {
            if (args.length == 2 && args[0].equals("-C") && !args[1].isEmpty()) {
                cambiarClave(args);
            } else if (args.length == 3 && args[0].equals("-BTI")) {
                buscarTI(args);
            } else if (args.length == 2 && args[0].equals("-CV")) {
                consultarVinculacion(args);
            } else if (args.length == 3 && args[0].equals("-RCN")) {
                buscarNIPRCN(args);
            }
        } else {
            System.out.println("Debe ejecutar el programa con una de las siguientes opciones:");
            System.out.println("- Para cambiar la clave del cliente ejecute con: -C nuevaclave");
            System.out.println("- Para consultar un TI ejecute con: -BTI tarjetaConsultar");
            System.out.println("- Para consultar vinculación ejecute con: -CV nuipNipConsultar");
            System.out.println("- Para consultar rcn ejecute con: -RCN serial fechaInscripcion");
        }
    }
    
    public static void cambiarClave(String[] args) {
        try {
            if(ManejoCambioClave.cambiarClave(args[1])){
                System.out.println("Clave cambiada exitosamente");
            }
        } catch (WebServiceInvocationException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }
    }

    public static void buscarTI(String[] args) {
        // -BTI TI 1015066294
        
        System.out.println("Se consultara tarjeta " + args[1]);
        if (!args[1].isEmpty()) {
            VTIDatos vtiDatos = new VTIDatos(args[2]);

            List<RegistroVTI> registroVTIList;
            try {
                registroVTIList = VTIFACADEINSTANCE.consultarVTIIDSYSTEMCaso1(vtiDatos);

                if (registroVTIList != null && !registroVTIList.isEmpty()) {
                    for (RegistroVTI r : registroVTIList) {
                        System.out.println(r.getNombre1() + " " + r.getNombre2() + " " + r.getApellido1() + " " + r.getApellido2());
                    }
                } else {
                    System.out.println("No se encontro informaci\u00f3n de TI con el n\u00famero " + args[2]);
                }
            } catch (WebServiceInvocationException ex) {
                Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
            } finally {
                registroVTIList = null;
            }
        } else {
            System.out.println("Debe ejecutar con la tarjeta a usar");
        }
    }

    public static void consultarVinculacion(String[] args) {
        // -CV 1032373844 o -CV 73006516
        if (args != null && args.length == 2 && args[0].equals("-CV")) {
            System.out.println("Se consultara vinculacion " + args[1]);
            if (!args[1].isEmpty()) {

                WSResultadoConsultaVinculacion rcnVinculado;

                try {
                    rcnVinculado = CONSULTAVINCULACIONFACADE_INSTANCE.consultarVinculacion(args[1]);

                    if (rcnVinculado != null) {
                        System.out.println(rcnVinculado);
                    } else {
                        System.out.println("No se encontro información de vinculación con el número " + args[2]);
                    }
                } catch (WebServiceInvocationException ex) {
                    Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
                } finally {
                    rcnVinculado = null;
                }
            }
        }
    }

    public static void consultarEstado() {

    }

    public static void buscarNIPRCN(String[] args) {
        // -BTI TI 1015066294
        
        System.out.println("Se consultara RCN " + args[1] + " " + args[2]);
        if (!args[1].isEmpty()) {
            VNIPRCNDatos vniprcnDatos = new VNIPRCNDatos();
            vniprcnDatos.setSerial(args[1]);
            vniprcnDatos.setFechaInscripcion(args[2]);
            vniprcnDatos.setEstados(Arrays.asList("A", "V"));

            List<RegistroVNIPRCN> resultado;
            try {
                resultado = VNIPRCNFacadeINSTANCE.consultarVNIPRCNIDSYSTEMCaso3(vniprcnDatos);

                if (resultado != null && !resultado.isEmpty()) {
                    for (RegistroVNIPRCN r : resultado) {
                        System.out.println(r.getNombre1() + " " + r.getNombre2() + " " + r.getApellido1() + " " + r.getApellido2());
                    }
                } else {
                    System.out.println("No se encontro informaci\u00f3n de ");
                }
            } catch (WebServiceInvocationException ex) {
                Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
            } finally {
                resultado = null;
            }
        } else {
            System.out.println("Debe ejecutar con el serial y la fecha de inscripción a consultar");
        }
    }
}
