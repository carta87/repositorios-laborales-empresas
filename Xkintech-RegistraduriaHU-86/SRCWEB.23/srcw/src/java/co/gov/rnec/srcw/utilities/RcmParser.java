/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.utilities;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.ClaseMatrimonio;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.HijoLegitimo;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.SircRCM;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import java.util.ArrayList;
import java.util.List;

/**
 * Se usa para crear un objeto RCM a partir de un objeto SircRcm
 *
 * @author Angel Andres Rojas
 */
public class RcmParser {

    /**
     * Crea un objeto Rcm a partir de un objeto SirRcm
     *
     * @param sircRcm
     * @return
     */
    public static Rcm sircRcmToRcm(SircRCM sircRcm) {
        Rcm ret = null;

        if (sircRcm != null) {
            JpaGenericController<ClaseDoc> claseDocFacade = new JpaGenericController<ClaseDoc>(ClaseDoc.class);
            JpaGenericController<Pais> paisFacade = new JpaGenericController<Pais>(Pais.class);
            JpaGenericController<Depto> dptoFacade = new JpaGenericController<Depto>(Depto.class);
            JpaGenericController<Mpio> mpioFacade = new JpaGenericController<Mpio>(Mpio.class);
            JpaGenericController<ClaseMatrimonio> claseMatFacade = new JpaGenericController<ClaseMatrimonio>(ClaseMatrimonio.class);
            JpaGenericController<TipoDocAntecedente> tipoDocAntecendenteFacade = new JpaGenericController<TipoDocAntecedente>(TipoDocAntecedente.class);
            JpaGenericController<Oficina> oficinaFacade = new JpaGenericController<Oficina>(Oficina.class);

            ret = new Rcm();
            ret.setFechaInscripcion(sircRcm.getFechaInscripcion());

            Pais p = null;
            if (sircRcm.getPaisCelebracion() != null && sircRcm.getPaisCelebracion() != 0) {
                p = paisFacade.find(sircRcm.getPaisCelebracion());

                if (p == null) {
                    p = new Pais(sircRcm.getPaisCelebracion());
                } else if (!p.getTieneDpto()) {
                    sircRcm.setDepartamentoCelebracion((short) 0);
                }
            }
            ret.setPaisCelebracion(p);

            Depto d = null;
            if (sircRcm.getDepartamentoCelebracion() != null) {
                d = dptoFacade.find(sircRcm.getDepartamentoCelebracion());

                if (d == null) {
                    d = new Depto(sircRcm.getDepartamentoCelebracion());
                }
            }
            ret.setDeptoCelebracion(d);

            Mpio m = null;
            if (sircRcm.getMpioCelebracion() != null && sircRcm.getMpioCelebracion() != 0) {
                if (String.valueOf(sircRcm.getMpioCelebracion()).length() > 3) {
                    m = mpioFacade.find(sircRcm.getMpioCelebracion());
                } else {
                    m = mpioFacade.find("Mpio.findByLugar",
                            new String[]{"pais", "depto", "mpio"},
                            new Pais(sircRcm.getPaisCelebracion()),
                            new Depto(sircRcm.getDepartamentoCelebracion()),
                            sircRcm.getMpioCelebracion());
                }

                if (m == null) {
                    m = new Mpio(sircRcm.getMpioCelebracion());
                }
            }
            ret.setMpioCelebracion(m);

            ret.setFechaCelebracionMatrimonio(sircRcm.getFechaCelebracionMatrimonio());

            ClaseMatrimonio cM = null;
            if (sircRcm.getClaseMatrimonio() != null) {
                cM = claseMatFacade.find(sircRcm.getClaseMatrimonio());

                if (cM == null) {
                    cM = new ClaseMatrimonio(sircRcm.getClaseMatrimonio());
                }
            }
            ret.setClaseMatrimonio(cM);

            TipoDocAntecedente tDA = null;
            if (sircRcm.getTipoDocAntecedente() != null) {
                tDA = tipoDocAntecendenteFacade.find(sircRcm.getTipoDocAntecedente());
            }
            ret.setTipoDocAntecedente(tDA);

            ret.setNumeDocAntecedente(sircRcm.getNumDocAntecedente());

            Oficina o = null;
            if (sircRcm.getCodOficina() != null) {
                o = oficinaFacade.find(sircRcm.getCodOficina());
            }
            ret.setCodOficinaRCM(o);

            //el contrayente
            if (sircRcm.getClaseDocContrayente() != null && !sircRcm.getClaseDocContrayente().isEmpty()) {
                ClaseDoc claseDoc = claseDocFacade.find(sircRcm.getClaseDocContrayente());

                if (claseDoc == null) {
                    claseDoc = new ClaseDoc(sircRcm.getClaseDocContrayente());
                }

                ret.setClaseDocContrayente(claseDoc);
            } else {
                ret.setClaseDocContrayente(null);
            }

            ret.setNumDocContrayente(sircRcm.getNumDocContrayente());
            ret.setPrimerApellidoContrayente(sircRcm.getPrimerApellidoContrayente());
            ret.setSegundoApellidoContrayente(sircRcm.getSegundoApellidoContrayente());
            ret.setPrimerNombreContrayente(sircRcm.getPrimerNombreContrayente());
            ret.setSegundoNombreContrayente(sircRcm.getSegundoNombreContrayente());
            ret.setFechaNacElContrayente(sircRcm.getFechaNacimientoElContrayente());

            //la contrayente
            if (sircRcm.getClaseDocDeLaContrayente() != null && !sircRcm.getClaseDocDeLaContrayente().isEmpty()) {
                ClaseDoc claseDoc = claseDocFacade.find(sircRcm.getClaseDocDeLaContrayente());

                if (claseDoc == null) {
                    claseDoc = new ClaseDoc(sircRcm.getClaseDocDeLaContrayente());
                }

                ret.setClaseDocDeLaContrayente(claseDoc);
            } else {
                ret.setClaseDocDeLaContrayente(null);
            }

            ret.setNumDocDeLaContrayente(sircRcm.getNumDocDeLaContrayente());
            ret.setPrimerApellidoDeLaContrayente(sircRcm.getPrimerApellidoDeLaContrayente());
            ret.setSegundoApellidoDeLaContrayente(sircRcm.getSegundoApellidoDeLaContrayente());
            ret.setPrimerNombreDeLaContrayente(sircRcm.getPrimerNombreDeLaContrayente());
            ret.setSegundoNombreDeLaContrayente(sircRcm.getSegundoNombreDeLaContrayente());
            ret.setFechaNacLaContrayente(sircRcm.getFechaNacimientoLaContrayente());

            //el denunciante
            ret.setTipoDeclarante(sircRcm.getTipoDeclarante() != null && !sircRcm.getTipoDeclarante().isEmpty()
                    ? sircRcm.getTipoDeclarante().toString() : null);
            TipoDeclaranteJuridico t = null;

            if (sircRcm.getTipoDeclaranteJuridico() != null && !sircRcm.getTipoDeclaranteJuridico().isEmpty()) {
                JpaGenericController<TipoDeclaranteJuridico> dao = new JpaGenericController<TipoDeclaranteJuridico>(TipoDeclaranteJuridico.class);
                t = dao.find(sircRcm.getTipoDeclaranteJuridico());

                if (t == null) {
                    t = new TipoDeclaranteJuridico(sircRcm.getTipoDeclaranteJuridico());
                    t.setDescripcion(null);
                }
            }
            ret.setTipoDeclaranteJuridico(t);

            if (sircRcm.getClaseDocDenunciante() != null && !sircRcm.getClaseDocDenunciante().isEmpty()) {
                ClaseDoc claseDoc = claseDocFacade.find(sircRcm.getClaseDocDenunciante());

                if (claseDoc == null) {
                    claseDoc = new ClaseDoc(sircRcm.getClaseDocDenunciante());
                }

                ret.setClaseDocDeclarante(claseDoc);
            } else {
                ret.setClaseDocDeclarante(null);
            }

            ret.setNumDocDeclarante(sircRcm.getNumDocDenunciante());
            ret.setPrimerApellidoDenunciante(sircRcm.getPrimerApellidoDenunciante());
            ret.setSegundoApellidoDenunciante(sircRcm.getSegundoApellidoDenunciante());
            ret.setPrimerNombreDenunciante(sircRcm.getPrimerNombreDenunciante());
            ret.setSegundoNombreDenunciante(sircRcm.getSegundoNombreDenunciante());

            //Capitulaciones Matrimoniales
            o = null;
            if (sircRcm.getEntidadCapitulaciones() != null) {
                o = oficinaFacade.find(sircRcm.getEntidadCapitulaciones());
            }
            ret.setEntidadCapitulaciones(o);
            ret.setEntidadCapitulacionesDescripcion(sircRcm.getEntidadCapitulacionesDescripcion());
            ret.setNumNotaria(sircRcm.getNumNotaria());
            ret.setNumEscritura(sircRcm.getNumEscritura());
            ret.setFechaOtorgamientoEscritura(sircRcm.getFechaOtorgamientoEscritura());

            //Hijos Legitimados
            List<String> error = new ArrayList<String>();

            ret.setHijosLegitimos(new ArrayList<HijoLegitimo>());
            try {
                HijoLegitimo hijo1 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados1());
                if (hijo1 != null) {
                    ret.getHijosLegitimos().add(hijo1);
                }
            } catch (Exception e) {
                error.add(sircRcm.getDatosHijosLegitimados1());
            }
            try {
                HijoLegitimo hijo2 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados2());
                if (hijo2 != null) {
                    ret.getHijosLegitimos().add(hijo2);
                }
            } catch (Exception e) {
                error.add(sircRcm.getDatosHijosLegitimados2());
            }
            try {
                HijoLegitimo hijo3 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados3());
                if (hijo3 != null) {
                    ret.getHijosLegitimos().add(hijo3);
                }
            } catch (Exception e) {
                error.add(sircRcm.getDatosHijosLegitimados3());
            }
            try {
                HijoLegitimo hijo4 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados4());
                if (hijo4 != null) {
                    ret.getHijosLegitimos().add(hijo4);
                }
            } catch (Exception e) {
                error.add(sircRcm.getDatosHijosLegitimados4());
            }
            try {
                HijoLegitimo hijo5 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados5());
                if (hijo5 != null) {
                    ret.getHijosLegitimos().add(hijo5);
                }
            } catch (Exception e) {
                error.add(sircRcm.getDatosHijosLegitimados5());
            }
            try {
                HijoLegitimo hijo6 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados6());
                if (hijo6 != null) {
                    ret.getHijosLegitimos().add(hijo6);
                }
            } catch (Exception e) {
                error.add(sircRcm.getDatosHijosLegitimados6());
            }
            try {
                HijoLegitimo hijo7 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados7());
                if (hijo7 != null) {
                    ret.getHijosLegitimos().add(hijo7);
                }
            } catch (Exception e) {
                error.add(sircRcm.getDatosHijosLegitimados7());
            }
            try {
                HijoLegitimo hijo8 = HijoLegitimadoParser.stringToHijo(sircRcm.getDatosHijosLegitimados8());
                if (hijo8 != null) {
                    ret.getHijosLegitimos().add(hijo8);
                }
            } catch (Exception e) {
                error.add(sircRcm.getDatosHijosLegitimados8());
            }

            if (!error.isEmpty()) {
                ret.setErrorHijoLegitimado(error);
            }

            ret.setNotas(sircRcm.getNotas());
            ret.setSerial(sircRcm.getSerial());
        }
        System.out.println("ACA CARGO OK 0");
        return ret;
    }

    public static SircRCM sircRcmToRcm(Rcm rcm) {
        SircRCM sircRcm = new SircRCM();
        sircRcm.setClaseDocContrayente(rcm.getClaseDocContrayente().getClaseDoc());
        sircRcm.setClaseDocDeLaContrayente(rcm.getClaseDocDeLaContrayente().getClaseDoc());
        sircRcm.setClaseDocDenunciante(rcm.getClaseDocDeclarante().getClaseDoc());
        sircRcm.setClaseMatrimonio(rcm.getClaseMatrimonio().getCodClaseMatrimonio());
        sircRcm.setCodOficina(rcm.getCodOficinaRCM().getCodOficina());
        sircRcm.setDepartamentoCelebracion(rcm.getDeptoCelebracion().getCodDepto());
        sircRcm.setEntidadCapitulaciones(rcm.getEntidadCapitulaciones().getCodOficina());
        sircRcm.setEntidadCapitulacionesDescripcion(rcm.getEntidadCapitulacionesDescripcion());
        sircRcm.setEstado(rcm.getEstadoProceso().getCodEstados());
        sircRcm.setFechaCelebracionMatrimonio(rcm.getFechaCelebracionMatrimonio());
        sircRcm.setFechaCreacionRegistro(rcm.getFechaYHoraGrabacion());
        sircRcm.setFechaInscripcion(rcm.getFechaInscripcion());
        sircRcm.setFechaNacimientoElContrayente(rcm.getFechaNacElContrayente());
        sircRcm.setFechaNacimientoLaContrayente(rcm.getFechaNacLaContrayente());
        sircRcm.setFechaOtorgamientoEscritura(rcm.getFechaOtorgamientoEscritura());
        sircRcm.setFuncionarioQueAutoriza(rcm.getFuncionarioQueAutoriza());
        sircRcm.setMpioCelebracion(rcm.getMpioCelebracion().getCodMpio());
        sircRcm.setNotas(rcm.getNotas());
        sircRcm.setNumDocAntecedente(rcm.getNumeDocAntecedente());
        sircRcm.setNumDocContrayente(rcm.getNumDocContrayente());
        sircRcm.setNumDocDeLaContrayente(rcm.getNumDocDeLaContrayente());
        sircRcm.setNumDocDenunciante(rcm.getNumDocDeclarante());
        sircRcm.setNumEscritura(rcm.getNumEscritura());
        sircRcm.setNumNotaria(rcm.getNumNotaria());
//        sircRcm.setObservaciones(rcm.get);
        sircRcm.setPaisCelebracion(rcm.getPaisCelebracion().getCodPais());
        sircRcm.setPrimerApellidoContrayente(rcm.getPrimerApellidoContrayente());
        sircRcm.setPrimerApellidoDeLaContrayente(rcm.getPrimerApellidoDeLaContrayente());
        sircRcm.setPrimerApellidoDenunciante(rcm.getPrimerApellidoDenunciante());
        sircRcm.setPrimerNombreContrayente(rcm.getPrimerNombreContrayente());
        sircRcm.setPrimerNombreDeLaContrayente(rcm.getPrimerNombreDeLaContrayente());
        sircRcm.setPrimerNombreDenunciante(rcm.getPrimerNombreDenunciante());
        sircRcm.setSegundoApellidoContrayente(rcm.getSegundoApellidoContrayente());
        sircRcm.setSegundoApellidoDeLaContrayente(rcm.getSegundoApellidoDeLaContrayente());
        sircRcm.setSegundoApellidoDenunciante(rcm.getSegundoApellidoDenunciante());
        sircRcm.setSegundoNombreContrayente(rcm.getSegundoNombreContrayente());
        sircRcm.setSegundoNombreDeLaContrayente(rcm.getSegundoNombreDeLaContrayente());
        sircRcm.setSegundoNombreDenunciante(rcm.getSegundoNombreDenunciante());
        sircRcm.setSerial(rcm.getSerial());
        sircRcm.setTipoDeclarante(rcm.getTipoDeclarante());
        sircRcm.setTipoDeclaranteJuridico(rcm.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico());
        sircRcm.setTipoDocAntecedente(rcm.getTipoDocAntecedente().getCodTipoDocAntecedente());
        return sircRcm;
    }

}
