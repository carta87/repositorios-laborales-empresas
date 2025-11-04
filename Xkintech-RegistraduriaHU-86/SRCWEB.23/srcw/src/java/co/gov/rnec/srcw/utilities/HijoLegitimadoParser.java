/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.utilities;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.HijoLegitimo;
import java.text.SimpleDateFormat;

/**
 * Traduce HijoLegitimado en String a Objeto
 *
 * @author Angel Andres Rojas
 */
public class HijoLegitimadoParser {

    /**
     * Traduce HijoLegitimado en String a Objeto
     *
     * @param hijos
     * @return
     */
    public static HijoLegitimo stringToHijo(String hijos) {
        try {
            HijoLegitimo hijo = null;
            if (hijos != null && !hijos.isEmpty()) {
                hijo = new HijoLegitimo();
                JpaGenericController<ClaseDoc> claseDocFacade = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
                String[] splited = hijos.toUpperCase().split("Æ");
                if (splited != null && splited.length > 0) {
                    String nombres = splited[0];
                    String[] nombresSplited = nombres.split(" ");
                    hijo.setPrimerApellido("");
                    hijo.setSegundoApellido("");
                    hijo.setPrimerNombre("");
                    hijo.setSegundoNombre("");
                    for (int i = 0; i < nombresSplited.length; i++) {
                        switch (i) {
                            case 0:
                                hijo.setPrimerApellido(nombresSplited[0]);
                                break;
                            case 1:
                                hijo.setSegundoApellido(nombresSplited[1]);
                                break;
                            case 2:
                                hijo.setPrimerNombre(nombresSplited[2]);
                                break;
                            case 3:
                                hijo.setSegundoNombre(nombresSplited[3]);
                                break;
                        }
                    }

                    String[] secondPartSplited = splited[1].split(" ");
                    if (secondPartSplited != null && secondPartSplited.length > 0) {
                        for (int i = 0; i < secondPartSplited.length; i++) {
                            switch (i) {
                                case 0:
                                    hijo.setClaseDocIdentidadInscrito(claseDocFacade.find(secondPartSplited[0]));
                                    break;
                                case 1:
                                    hijo.setNumeroDocIdentidadInscrito(secondPartSplited[1]);
                                    break;
                            }
                        }
                    }

                    String[] finalSplit = splited[2].split(" ");
                    if (finalSplit != null && finalSplit.length > 0) {
                        if(finalSplit.length == 1) {
                            hijo.setSerial(finalSplit[0]);
                        } else {
                            hijo.setSerial(finalSplit[1]);
                        }
                    }
                }
            }
            return hijo;
        } catch (Exception e) {
            return null;
        }

        /* //Codigo antiguo para convertir hijos legitimos
        HijoLegitimo hijo = null;
        if (hijos != null && !hijos.isEmpty()) {
            hijo = new HijoLegitimo();
            JpaGenericController<ClaseDoc> claseDocFacade = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
            String[] splited = hijos.split("æ");
            if (splited != null && splited.length > 0) {
                String nombres = splited[0];
                String[] nombresSplited = nombres.split(" ");
                for (int i = 0; i < nombresSplited.length; i++) {
                    switch (i) {
                        case 0:
                            hijo.setPrimerApellido(nombresSplited[0]);
                            break;
                        case 1:
                            hijo.setSegundoApellido(nombresSplited[1]);
                            break;
                        case 2:
                            hijo.setPrimerNombre(nombresSplited[2]);
                            break;
                        case 3:
                            hijo.setSegundoNombre(nombresSplited[3]);
                            break;
                    }
                }
                String[] secondPartSplited = splited[1].split("\\|");
                if (secondPartSplited != null && secondPartSplited.length > 0) {
                    String[] claseYNumDocSplited = secondPartSplited[0].split(" ");
                    for (int i = 0; i < claseYNumDocSplited.length; i++) {
                        switch (i) {
                            case 0:
                                hijo.setClaseDocIdentidadInscrito(claseDocFacade.find(claseYNumDocSplited[0]));
                                break;
                            case 1:
                                hijo.setNumeroDocIdentidadInscrito(claseYNumDocSplited[1]);
                                break;
                        }
                    }
                    String[] finalSplit = secondPartSplited[1].split("¥");
                    if (finalSplit != null && finalSplit.length > 0) {
                        String[] rcYNumRcSplited = finalSplit[0].split(" ");
                        for (int i = 0; i < rcYNumRcSplited.length; i++) {
                            switch (i) {
                                case 1:
                                    hijo.setSerial(rcYNumRcSplited[1]);
                                    break;
                            }
                        }
                        hijo.setFechaInscripcion(DateOperations.getFecha(finalSplit[1], DateOperations.DATE_FORMAT_YYYYMMDD));
                    }
                }
            }
        }
        return hijo;
         */
    }

    public static String hijosToString(HijoLegitimo hijo) {
        StringBuilder sb = new StringBuilder();
        sb.append(hijo.getPrimerApellido()).append(" ");
        if (hijo.getSegundoApellido() != null) {
            sb.append(hijo.getSegundoApellido()).append(" ");
        } else {
            sb.append("  ");
        }
        sb.append(hijo.getPrimerNombre()).append(" ");
        if (hijo.getSegundoNombre() != null) {
            sb.append(hijo.getSegundoNombre()).append(" ");
        } else {
            sb.append("  ");
        }
        sb.append("æ");
        sb.append(hijo.getClaseDocIdentidadInscrito().getClaseDoc()).append(hijo.getNumeroDocIdentidadInscrito());
        sb.append("\\|");
        sb.append(hijo.getSerial());
        sb.append("¥");
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        try {
            sb.append(sdf.format(hijo.getFechaInscripcion()));
        } catch (Exception ex) {
        }
        return sb.toString();
    }

}
