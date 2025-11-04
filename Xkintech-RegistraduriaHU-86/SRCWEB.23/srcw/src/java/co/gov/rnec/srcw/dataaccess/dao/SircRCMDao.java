/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.datamodel.FechaInvalidaDataModel;
import co.gov.rnec.srcw.model.SircRCM;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.NamedQuery;

/**
 *
 * @author Sergio
 */
public class SircRCMDao extends SircGenericController<SircRCM> implements ISircRCMDao {

    public SircRCMDao() {
        super(SircRCM.class, null, null);
    }

    @Override
    public List<SircRCM> traerSircRCMPorTipoYNumeroDocumentoElContrayenteYEstado(Object[] parameterValues) {
        String namedQuery = "SircRCM.findByClaseDocAndNumContrayenteSirc";
        String[] parameterNames = {"claseDocContrayente", "numDocContrayente"};
        System.out.println("---------EJECUTAR NAMEDQUERY SIRC_RCM_DAO_(traerSircRCMPorTipoYNumeroDocumentoElContrayenteYEstado)");
        System.out.println("namedQuery " + namedQuery);
        for (Object parameter : parameterValues) {
            System.out.println("parameter " + parameter);
        }
        List<SircRCM> encontrados = findQuery(namedQuery, parameterNames, parameterValues);
        System.out.println("encontrados " + encontrados.size());
        return encontrados;
    }

//    @Override
//    public List<SircRCM> traerSircRCMPorTipoYNumeroDocumentoLaContrayenteYEstado(Object[] parameterValues) {
//        String namedQuery = "SircRCM.findByClaseDocAndNumLaContrayenteSirc";
//        String[] parameterNames = {"claseDocDeLaContrayente", "numDocDeLaContrayente"};
//        System.out.println("---------EJECUTAR NAMEDQUERY SIRC_RCM_DAO_(traerSircRCMPorTipoYNumeroDocumentoLaContrayenteYEstado)");
//        System.out.println("namedQuery " + namedQuery);
//        for (Object parameter : parameterValues) {
//            System.out.println("parameter " + parameter);
//        }
//        List<SircRCM> encontrados = findQuery(namedQuery, parameterNames, parameterValues);
//        System.out.println("encontrados " + encontrados.size());
//        return encontrados;
//    }

//    @Override
//    public List<SircRCM> traerSircRcmsParaSerial(Object[] parameterValues) {
//        String namedQuery = "SircRCM.findBySerialTipoYNumeroContrayentesSirc";
//        String[] parameterNames = {"serial","fechaInscripcion","claseDocContrayente", "numDocContrayente", "claseDocDeLaContrayente", "numDocDeLaContrayente"};
//        System.out.println("---------EJECUTAR NAMEDQUERY SIRC_RCM_DAO_(traerSircRcmsParaSerial)");
//        System.out.println("namedQuery " + namedQuery);
//        for (Object parameter : parameterValues) {
//            System.out.println("parameter " + parameter);
//        }
//        List<SircRCM> encontrados = findQuery(namedQuery, parameterNames, parameterValues);
//        System.out.println("encontrados " + encontrados);
//        return encontrados;
//    }
    public List<SircRCM> traerSircRcmsParaTomoYFolioReemplazo(Object[] parameterValues) {
        String namedQuery = "SircRCM.findByApellidosYNombresContrayentesYOficinaYEstado";
        String[] parameterNames = {"primerApellidoContrayente", "segundoApellidoContrayente", "primerNombreContrayente", "segundoNombreContrayente", "primerApellidoDeLaContrayente", "segundoApellidoDeLaContrayente", "primerNombreDeLaContrayente", "segundoNombreDeLaContrayente", "codOficinaRCM", "estadosList"};
        System.out.println("---------EJECUTAR NAMEDQUERY SIRC_RCM_DAO_(traerSircRcmsParaTomoYFolioReemplazo)");
        System.out.println("namedQuery " + namedQuery);
        for (Object parameter : parameterValues) {
            System.out.println("parameter " + parameter);
        }
        List<SircRCM> encontrados = findQuery(namedQuery, parameterNames, parameterValues);
        System.out.println("encontrados " + encontrados.size());
        return encontrados;
    }

    @Override
    public List<SircRCM> traerSircRcmsParaSerialReemplazo(Object[] parameterValues) {
        String namedQuery = "SircRCM.findSerialYFechaDeInscripcion";
        String[] parameterNames = {"serial", "fechaInscripcion", "estadosValidoSerial"};
        System.out.println("---------EJECUTAR NAMEDQUERY SIRC_RCM_DAO_(traerSircRcmsParaSerialReemplazo)");
        System.out.println("namedQuery " + namedQuery);
        for (Object parameter : parameterValues) {
            System.out.println("parameter " + parameter);
        }
        List<SircRCM> encontrados = findQuery(namedQuery, parameterNames, parameterValues);
        System.out.println("encontrados " + encontrados.size());
        return encontrados;
    }

    @Override
    public List<SircRCM> traerSircRcmsParaTomoYFolioReemplazo(String apellidoEl1, String apellidoEl2, String nombreEl1, String nombreEl2,
            String apellidoLa1, String apellidoLa2, String nombreLa1, String nombreLa2, String codOficinaRCM, List<String> estadosList) {
        try {
            StringBuilder query = new StringBuilder();
            List<SircRCM> valores = null;

            query.append("SELECT * FROM VRCM WHERE primerApellidoContrayente ='");
            query.append(apellidoEl1.toUpperCase()).append("'");

            if (apellidoEl2 != null && apellidoEl2.length() > 0) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("segundoApellidoContrayente", apellidoEl2.toUpperCase()));
            }

            query.append(" AND  ");
            query.append(generarPedazoDeQueryParaVacios("primerNombreContrayente", nombreEl1.toUpperCase()));

            if (nombreEl2 != null && nombreEl2.length() > 0) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("segundoNombreContrayente", nombreEl2.toUpperCase()));
            }

            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("primerApellidoDeLaContrayente", apellidoLa1.toUpperCase()));

            if (apellidoLa2 != null && apellidoLa2.length() > 0) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("segundoApellidoDeLaContrayente", apellidoLa2.toUpperCase()));
            }

            query.append(" AND  ");
            query.append(generarPedazoDeQueryParaVacios("primerNombreDeLaContrayente", nombreLa1.toUpperCase()));

            if (nombreLa2 != null && nombreLa2.length() > 0) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("segundoNombreDeLaContrayente", nombreLa2.toUpperCase()));
            }

            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("codOficina", codOficinaRCM.toUpperCase()));

            if (!estadosList.isEmpty()) {
                query.append(" AND estado IN (");
                for (String s : estadosList) {
                    query.append("'").append(s.toUpperCase()).append("'").append(",");
                }
                query.deleteCharAt(query.length() - 1);
                query.append(")");

            }
            System.out.println("QUERY ARMADO traerSircRcmsParaTomoYFolioReemplazo: " + query.toString());
            valores = executeNativeQuery(query.toString(), true, null);
            System.out.println("Valores encontrados-------------------------------------" + valores.size());
            return valores;
        } catch (Exception ex) {
            Logger.getLogger(RcmDao.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        }
    }

    public String generarPedazoDeQueryParaVacios(String nombreColumna, String dato) {
        StringBuilder sb = new StringBuilder();
        if (dato == null || dato.equals("")) {
            sb.append("(").append(nombreColumna).append("='' OR ").append(nombreColumna).append(" IS NULL ").append(")");
        } else {
            sb.append(nombreColumna).append("= '").append(dato).append("'");
        }
        return sb.toString();
    }

    @Override
    public List<SircRCM> traerSircRcmsParaSerial(String serial, String fechaInscripcion, String claseDocContrayente, String numDocContrayente, String claseDocLaContrayente, String numDocLaContrayente) {
        try {
//           SELECT r FROM Rcm r WHERE  r.serial = :serial AND (r.fechaInscripcion = :fechaInscripcion OR r.fechaInscripcion IS NULL) AND   r.claseDocContrayente = :claseDocContrayente AND r.numDocContrayente = :numDocContrayente AND r.claseDocDeLaContrayente = :claseDocDeLaContrayente AND r.numDocDeLaContrayente = :numDocDeLaContrayente
            StringBuilder query = new StringBuilder();
            List<SircRCM> valores = null;

            query.append("SELECT * FROM  VRCM WHERE SERIAL='");
            query.append(serial).append("'");
            query.append(" AND ");
            query.append(generarPedazoDeQueryParaVacios("fechaInscripcion", fechaInscripcion));
            
            if (claseDocContrayente != null && numDocContrayente != null) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("claseDocContrayente", claseDocContrayente));
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("numDocContrayente", numDocContrayente));
            }

            if (claseDocLaContrayente != null && numDocLaContrayente != null) {
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("claseDocDeLaContrayente", claseDocLaContrayente));
                query.append(" AND ");
                query.append(generarPedazoDeQueryParaVacios("numDocDeLaContrayente", numDocLaContrayente));
            }

            System.out.println("Query armado tabla VRCM------" + query.toString());
            valores = executeNativeQuery(query.toString(), true, null);
            System.out.println("Datos encontrados VRCM-----" + valores.size());
            return valores;
        } catch (Exception ex) {
            Logger.getLogger(RcmDao.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        }
    }

}
