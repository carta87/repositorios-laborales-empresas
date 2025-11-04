/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.utilities;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Correg;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.GrupoSang;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcn;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCNNip;
import co.gov.rnec.srcw.model.SircRCNNuip;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoFiliacion;
import java.text.ParseException;

/**
 * Se usa para crear un objeto RCN a partir de un objeto SircRcn
 * <p>Creado por la HU-85</p> 
 * @author David Santana - Nitolo - 2023/10/30.
 */
public class RcnParser {

    /**
     * Crea un objeto Rcn a partir de un objeto SircRCNNuip
     * @param sircRcn
     * @return objeto Rcn
     */
    public static Rcn sircRcnToRcn(SircRCNNuip sircRcn) throws ParseException {
        Rcn ret = null;

        if (sircRcn != null) {
            JpaGenericController<ClaseDoc> claseDocFacade = new JpaGenericController<>(ClaseDoc.class);
            JpaGenericController<Sexo> sexoFacade = new JpaGenericController<>(Sexo.class);
            JpaGenericController<Pais> paisFacade = new JpaGenericController<>(Pais.class);
            JpaGenericController<Depto> dptoFacade = new JpaGenericController<>(Depto.class);
            JpaGenericController<Mpio> mpioFacade = new JpaGenericController<>(Mpio.class);
            JpaGenericController<Correg> corregFacade = new JpaGenericController<>(Correg.class);
            JpaGenericController<TipoDocAntecedente> tipoDocAntecendenteFacade = new JpaGenericController<>(TipoDocAntecedente.class);
            JpaGenericController<Oficina> oficinaFacade = new JpaGenericController<>(Oficina.class);
            JpaGenericController<TipoFiliacion> tipoFilacionFacade = new JpaGenericController<>(TipoFiliacion.class);
            JpaGenericController<GrupoSang> grupoSanguineoFacade = new JpaGenericController<>(GrupoSang.class);

            ret = new Rcn();
            ret.setFechaInscripcion(sircRcn.getFechaInscripcion());

            Pais p = null;
            if (sircRcn.getPaisNacimiento() != null && sircRcn.getPaisNacimiento() != 0) {
                p = paisFacade.find(sircRcn.getPaisNacimiento());

                if (p == null) {
                    p = new Pais(sircRcn.getPaisNacimiento());
                } else if (!p.getTieneDpto()) {
                    sircRcn.setDeptoNacimiento((short) 0);
                }
            }
            ret.setPaisNacimientoInscrito(p);

            Depto d = null;
            if (sircRcn.getDeptoNacimiento() != null && ret.getPaisNacimientoInscrito() != null) {
                d = dptoFacade.find(sircRcn.getDeptoNacimiento());

                if (d == null) {
                    d = new Depto(sircRcn.getDeptoNacimiento());
                }
            }
            ret.setDeptoNacimientoInscrito(d);

            Mpio m = null;
            if (sircRcn.getMpioNacimiento() != null && sircRcn.getMpioNacimiento() != 0
                    && ret.getDeptoNacimientoInscrito() != null) {
                if (String.valueOf(sircRcn.getMpioNacimiento()).length() > 3) {
                    m = mpioFacade.find(sircRcn.getMpioNacimiento());
                } else {
                    m = mpioFacade.find("Mpio.findByLugar",
                            new String[]{"pais", "depto", "mpio"},
                            new Pais(sircRcn.getPaisNacimiento()),
                            new Depto(sircRcn.getDeptoNacimiento()),
                            sircRcn.getMpioNacimiento());
                }

                if (m == null) {
                    m = new Mpio(sircRcn.getMpioNacimiento());
                }
            }
            ret.setMpioNacimientoInscrito(m);
            if (sircRcn.getCorregNacimiento() != null
                    && ret.getDeptoNacimientoInscrito() != null
                    && ret.getMpioNacimientoInscrito() != null) {
                Correg c = corregFacade.find("Correg.findByIdDeptoMpioCorreg",
                        new String[]{"depto", "mpio", "codCorreg"},
                        ret.getDeptoNacimientoInscrito().getCodDepto(),
                        ret.getMpioNacimientoInscrito().getMpio(),
                        sircRcn.getCorregNacimiento());

                if (c == null) {
                    c = new Correg(sircRcn.getCorregNacimiento());
                }

                ret.setCorregNacimientoInscrito(c);
            } else {
                ret.setCorregNacimientoInscrito(null);
            }

            ret.setFechaNacimientoInscrito(sircRcn.getFechaNacimiento());

            TipoDocAntecedente tDA = null;
            if (sircRcn.getTipoDocAntecedente() != null) {
                tDA = tipoDocAntecendenteFacade.find(sircRcn.getTipoDocAntecedente());
            }
            ret.setTipoDocAntecedente(tDA);

//            ret.setDocAntecedente(sircRcn.getDocAntecedente());
            Oficina o = null;
            if (sircRcn.getCodOficina() != null) {
                o = oficinaFacade.find(sircRcn.getCodOficina());
            }
            ret.setCodOficina(o);

            //El inscrito
            if (sircRcn.getClaseDoc() != null && !sircRcn.getClaseDoc().isEmpty()) {
                ClaseDoc claseDoc = claseDocFacade.find(sircRcn.getClaseDoc());

                if (claseDoc == null) {
                    claseDoc = new ClaseDoc(sircRcn.getClaseDoc());
                }

                ret.setClaseDocIdentidadInscrito(claseDoc);
            } else {
                ret.setClaseDocIdentidadInscrito(null);
            }

            //Sexo
            if (sircRcn.getSexo() != null && !sircRcn.getSexo().isEmpty()) {
                Sexo sexo = sexoFacade.find(sircRcn.getSexo());
                if (sexo == null) {
                    sexo = new Sexo(sircRcn.getSexo());
                }
                ret.setSexo(sexo);
            } else {
                ret.setClaseDocIdentidadInscrito(null);
            }
            if (sircRcn.getGrupoSang() != null) {

                GrupoSang g = grupoSanguineoFacade.find("GrupoSang.findByEquivalencia",
                        new String[]{"equivalenciaSirc"}, sircRcn.getGrupoSang());

                if (g == null) {
                    g = ret.getGrupoSang();
                }

                ret.setGrupoSang(g);
            }

            if (sircRcn.getTipoFiliacion() != null && !sircRcn.getTipoFiliacion().equals("")) {
                TipoFiliacion t = tipoFilacionFacade.findEntity("TipoFiliacion.findByCodTipoFiliacion",
                        new String[]{"codTipoFiliacion"},
                        sircRcn.getTipoFiliacion().charAt(0));
                if (t != null) {
                    ret.setTipoFiliacion(t);
                } else {
                    ret.setTipoFiliacion(null);
                }
            }
            p = null;
            if (sircRcn.getPrimeraNacionalidadInscrito() != null && sircRcn.getPrimeraNacionalidadInscrito() != 0) {
                p = paisFacade.find(sircRcn.getPrimeraNacionalidadInscrito());

                if (p == null) {
                    p = new Pais(sircRcn.getPrimeraNacionalidadInscrito());
                }
            }
            ret.setPrimeraNacionalidadInscrito(p);
            p = null;
            if (sircRcn.getSegundaNacionalidadInscrito() != null && sircRcn.getSegundaNacionalidadInscrito() != 0) {
                p = paisFacade.find(sircRcn.getSegundaNacionalidadInscrito());

                if (p == null) {
                    p = new Pais(sircRcn.getSegundaNacionalidadInscrito());
                }
            }
            ret.setSegundaNacionalidadInscrito(p);

            ret.setNumeroDocIdentidadInscrito(sircRcn.getNUIPNumerico());
            ret.setPrimerApellidoInscrito(sircRcn.getApellido1());
            ret.setSegundoApellidoInscrito(sircRcn.getApellido2());
            ret.setPrimerNombreInscrito(sircRcn.getNombre1());
            ret.setSegundoNombreInscrito(sircRcn.getNombre2());
            ret.setNumCertificadoNacidoVivo(sircRcn.getNumCertificadoNacidoVivo());

            //Madre
            if (sircRcn.getClaseDocMadre() != null && !sircRcn.getClaseDocMadre().isEmpty()) {
                ClaseDoc claseDoc = claseDocFacade.find(sircRcn.getClaseDocMadre());

                if (claseDoc == null) {
                    claseDoc = new ClaseDoc(sircRcn.getClaseDocMadre());
                }

                ret.setClaseDocIdentidadMadre(claseDoc);
            } else {
                ret.setClaseDocIdentidadMadre(null);
            }
            p = null;
            if (sircRcn.getPrimeraNacionalidadMadre() != null && sircRcn.getPrimeraNacionalidadMadre() != 0) {
                p = paisFacade.find(sircRcn.getPrimeraNacionalidadMadre());

                if (p == null) {
                    p = new Pais(sircRcn.getPrimeraNacionalidadMadre());
                }
            }
            ret.setPrimeraNacionalidadMadre(p);
            p = null;
            if (sircRcn.getSegundaNacionalidadMadre() != null && sircRcn.getSegundaNacionalidadMadre() != 0) {
                p = paisFacade.find(sircRcn.getSegundaNacionalidadMadre());

                if (p == null) {
                    p = new Pais(sircRcn.getSegundaNacionalidadMadre());
                }
            }
            ret.setSegundaNacionalidadMadre(p);

            ret.setNumDocIdentidadMadre(sircRcn.getNumDocMadre());
            ret.setPrimerApellidoMadre(sircRcn.getPrimerApellidoMadre());
            ret.setSegundoApellidoMadre(sircRcn.getSegundoApellidoMadre());
            ret.setPrimerNombreMadre(sircRcn.getPrimerNombreMadre());
            ret.setSegundoNombreMadre(sircRcn.getSegundoNombreMadre());

            //Padre
            if (sircRcn.getClaseDocPadre() != null && !sircRcn.getClaseDocPadre().isEmpty()) {
                ClaseDoc claseDoc = claseDocFacade.find(sircRcn.getClaseDocPadre());

                if (claseDoc == null) {
                    claseDoc = new ClaseDoc(sircRcn.getClaseDocPadre());
                }

                ret.setClaseDocIdentidadPadre(claseDoc);
            } else {
                ret.setClaseDocIdentidadPadre(null);
            }
            p = null;
            if (sircRcn.getPrimeraNacionalidadPadre() != null && sircRcn.getPrimeraNacionalidadPadre() != 0) {
                p = paisFacade.find(sircRcn.getPrimeraNacionalidadPadre());

                if (p == null) {
                    p = new Pais(sircRcn.getPrimeraNacionalidadPadre());
                }
            }
            ret.setPrimeraNacionalidadPadre(p);
            p = null;
            if (sircRcn.getSegundaNacionalidadPadre() != null && sircRcn.getSegundaNacionalidadPadre() != 0) {
                p = paisFacade.find(sircRcn.getSegundaNacionalidadPadre());

                if (p == null) {
                    p = new Pais(sircRcn.getSegundaNacionalidadPadre());
                }
            }
            ret.setSegundaNacionalidadPadre(p);

            ret.setNumeroDocIdentidadPadre(sircRcn.getNumDocPadre());
            ret.setPrimerApellidoPadre(sircRcn.getPrimerApellidoPadre());
            ret.setSegundoApellidoPadre(sircRcn.getSegundoApellidoPadre());
            ret.setPrimerNombrePadre(sircRcn.getPrimerNombrePadre());
            ret.setSegundoNombrePadre(sircRcn.getSegundoNombrePadre());

            //el denunciante
            TipoDeclaranteJuridico t = null;

            if (sircRcn.getTipoDeclaranteJuridico() != null && !sircRcn.getTipoDeclaranteJuridico().isEmpty()) {
                JpaGenericController<TipoDeclaranteJuridico> dao = new JpaGenericController<>(TipoDeclaranteJuridico.class);
                t = dao.find(sircRcn.getTipoDeclaranteJuridico());

                if (t == null) {
                    t = new TipoDeclaranteJuridico(sircRcn.getTipoDeclaranteJuridico());
                    t.setDescripcion(null);
                }
            }
            ret.setTipoDeclaranteJuridico(t);

            if (sircRcn.getClaseDocDeclarante() != null && !sircRcn.getClaseDocDeclarante().isEmpty()) {
                ClaseDoc claseDoc = claseDocFacade.find(sircRcn.getClaseDocDeclarante());

                if (claseDoc == null) {
                    claseDoc = new ClaseDoc(sircRcn.getClaseDocDeclarante());
                }

                ret.setClaseDocIdentidadDeclarante(claseDoc);
            } else {
                ret.setClaseDocIdentidadDeclarante(null);
            }


            ret.setNumDocIdentidadDeclarante(sircRcn.getNumDocDeclarante());
            ret.setPrimerApellidoDeclarante(sircRcn.getPrimerApellidoDeclarante());
            ret.setSegundoApellidoDeclarante(sircRcn.getSegundoApellidoDeclarante());
            ret.setPrimerNombreDeclarante(sircRcn.getPrimerNombreDeclarante());
            ret.setSegundoNombreDeclarante(sircRcn.getSegundoNombreDeclarante());
            ret.setNombreFuncionarioAutoriza(sircRcn.getNombreFuncionarioAutoriza());
            ret.setNotas(sircRcn.getNotas());
            ret.setSerial(sircRcn.getSerial());

            //Testigo1
            if (sircRcn.getClaseDocTestigo1() != null && !sircRcn.getClaseDocTestigo1().isEmpty()) {
                ClaseDoc claseDoc = claseDocFacade.find(sircRcn.getClaseDocTestigo1());

                if (claseDoc == null) {
                    claseDoc = new ClaseDoc(sircRcn.getClaseDocTestigo1());
                }

                ret.setClaseDocIdentidadTestigo1(claseDoc);
            } else {
                ret.setClaseDocIdentidadTestigo1(null);
            }

            ret.setNumDocIdentidadTestigo1(sircRcn.getNumDocTestigo1());
            ret.setPrimerApellidoTestigo1(sircRcn.getPrimerApellidoTestigo1());
            ret.setSegundoApellidoTestigo1(sircRcn.getSegundoApellidoTestigo1());
            ret.setPrimerNombreTestigo1(sircRcn.getPrimerNombreTestigo1());
            ret.setSegundoNombreTestigo1(sircRcn.getSegundoNombreTestigo1());

            //Testigo1
            if (sircRcn.getClaseDocTestigo2() != null && !sircRcn.getClaseDocTestigo2().isEmpty()) {
                ClaseDoc claseDoc = claseDocFacade.find(sircRcn.getClaseDocTestigo2());

                if (claseDoc == null) {
                    claseDoc = new ClaseDoc(sircRcn.getClaseDocTestigo2());
                }

                ret.setClaseDocIdentidadTestigo2(claseDoc);
            } else {
                ret.setClaseDocIdentidadTestigo2(null);
            }

            ret.setNumDocIdentidadTestigo2(sircRcn.getNumDocTestigo2());
            ret.setPrimerApellidoTestigo2(sircRcn.getPrimerApellidoTestigo2());
            ret.setSegundoApellidoTestigo2(sircRcn.getSegundoApellidoTestigo2());
            ret.setPrimerNombreTestigo2(sircRcn.getPrimerNombreTestigo2());
            ret.setSegundoNombreTestigo2(sircRcn.getSegundoNombreTestigo2());
        }
        return ret;
    }
    
	/**
     * Crea un objeto Rcn a partir de un objeto SircRCNNip
     * @param sircRcn
     * @return objeto Rcn
     */
    public static Rcn sircRcnToRcn(SircRCNNip sircRcn) throws ParseException {
        Rcn ret = null;

        if (sircRcn != null) {
            JpaGenericController<ClaseDoc> claseDocFacade = new JpaGenericController<>(ClaseDoc.class);
            JpaGenericController<Sexo> sexoFacade = new JpaGenericController<>(Sexo.class);
            JpaGenericController<Pais> paisFacade = new JpaGenericController<>(Pais.class);
            JpaGenericController<Depto> dptoFacade = new JpaGenericController<>(Depto.class);
            JpaGenericController<Mpio> mpioFacade = new JpaGenericController<>(Mpio.class);
            JpaGenericController<Correg> corregFacade = new JpaGenericController<>(Correg.class);
            JpaGenericController<TipoDocAntecedente> tipoDocAntecendenteFacade = new JpaGenericController<>(TipoDocAntecedente.class);
            JpaGenericController<Oficina> oficinaFacade = new JpaGenericController<>(Oficina.class);
            JpaGenericController<TipoFiliacion> tipoFilacionFacade = new JpaGenericController<>(TipoFiliacion.class);
            JpaGenericController<GrupoSang> grupoSanguineoFacade = new JpaGenericController<>(GrupoSang.class);

            ret = new Rcn();
            ret.setFechaInscripcion(sircRcn.getFechaInscripcion());

            Pais p = null;
            if (sircRcn.getPaisNacimiento() != null && sircRcn.getPaisNacimiento() != 0) {
                p = paisFacade.find(sircRcn.getPaisNacimiento());

                if (p == null) {
                    p = new Pais(sircRcn.getPaisNacimiento());
                } else if (!p.getTieneDpto()) {
                    sircRcn.setDeptoNacimiento((short) 0);
                }
            }
            ret.setPaisNacimientoInscrito(p);

            Depto d = null;
            if (sircRcn.getDeptoNacimiento() != null && ret.getPaisNacimientoInscrito() != null) {
                d = dptoFacade.find(sircRcn.getDeptoNacimiento());

                if (d == null) {
                    d = new Depto(sircRcn.getDeptoNacimiento());
                }
            }
            ret.setDeptoNacimientoInscrito(d);

            Mpio m = null;
            if (sircRcn.getMpioNacimiento() != null && sircRcn.getMpioNacimiento() != 0
                    && ret.getDeptoNacimientoInscrito() != null) {
                if (String.valueOf(sircRcn.getMpioNacimiento()).length() > 3) {
                    m = mpioFacade.find(sircRcn.getMpioNacimiento());
                } else {
                    m = mpioFacade.find("Mpio.findByLugar",
                            new String[]{"pais", "depto", "mpio"},
                            new Pais(sircRcn.getPaisNacimiento()),
                            new Depto(sircRcn.getDeptoNacimiento()),
                            sircRcn.getMpioNacimiento());
                }

                if (m == null) {
                    m = new Mpio(sircRcn.getMpioNacimiento());
                }
            }
            ret.setMpioNacimientoInscrito(m);
            if (sircRcn.getCorregNacimiento() != null
                    && ret.getDeptoNacimientoInscrito() != null
                    && ret.getMpioNacimientoInscrito() != null) {
                Correg c = corregFacade.find("Correg.findByIdDeptoMpioCorreg",
                        new String[]{"depto", "mpio", "codCorreg"},
                        ret.getDeptoNacimientoInscrito().getCodDepto(),
                        ret.getMpioNacimientoInscrito().getMpio(),
                        sircRcn.getCorregNacimiento());

                if (c == null) {
                    c = new Correg(sircRcn.getCorregNacimiento());
                }

                ret.setCorregNacimientoInscrito(c);
            } else {
                ret.setCorregNacimientoInscrito(null);
            }

            ret.setFechaNacimientoInscrito(sircRcn.getFechaNacimiento());

            TipoDocAntecedente tDA = null;
            if (sircRcn.getTipoDocAntecedente() != null) {
                tDA = tipoDocAntecendenteFacade.find(sircRcn.getTipoDocAntecedente());
            }
            ret.setTipoDocAntecedente(tDA);

//            ret.setDocAntecedente(sircRcn.getDocAntecedente());
            Oficina o = null;
            if (sircRcn.getCodOficina() != null) {
                o = oficinaFacade.find(sircRcn.getCodOficina());
            }
            ret.setCodOficina(o);

            //El inscrito
            if (sircRcn.getClaseDoc() != null && !sircRcn.getClaseDoc().isEmpty()) {
                ClaseDoc claseDoc = claseDocFacade.find(sircRcn.getClaseDoc());

                if (claseDoc == null) {
                    claseDoc = new ClaseDoc(sircRcn.getClaseDoc());
                }

                ret.setClaseDocIdentidadInscrito(claseDoc);
            } else {
                ret.setClaseDocIdentidadInscrito(null);
            }

            //Sexo
            if (sircRcn.getSexo() != null && !sircRcn.getSexo().isEmpty()) {
                Sexo sexo = sexoFacade.find(sircRcn.getSexo());
                if (sexo == null) {
                    sexo = new Sexo(sircRcn.getSexo());
                }
                ret.setSexo(sexo);
            } else {
                ret.setClaseDocIdentidadInscrito(null);
            }
            if (sircRcn.getGrupoSang() != null) {

                GrupoSang g = grupoSanguineoFacade.find("GrupoSang.findByEquivalencia",
                        new String[]{"equivalenciaSirc"}, sircRcn.getGrupoSang());

                if (g == null) {
                    g = ret.getGrupoSang();
                }

                ret.setGrupoSang(g);
            }

            if (sircRcn.getTipoFiliacion() != null && !sircRcn.getTipoFiliacion().equals("")) {
                TipoFiliacion t = tipoFilacionFacade.findEntity("TipoFiliacion.findByCodTipoFiliacion",
                        new String[]{"codTipoFiliacion"},
                        sircRcn.getTipoFiliacion().charAt(0));
                if (t != null) {
                    ret.setTipoFiliacion(t);
                } else {
                    ret.setTipoFiliacion(null);
                }
            }
            p = null;
            if (sircRcn.getPrimeraNacionalidadInscrito() != null && sircRcn.getPrimeraNacionalidadInscrito() != 0) {
                p = paisFacade.find(sircRcn.getPrimeraNacionalidadInscrito());

                if (p == null) {
                    p = new Pais(sircRcn.getPrimeraNacionalidadInscrito());
                }
            }
            ret.setPrimeraNacionalidadInscrito(p);
            p = null;
            if (sircRcn.getSegundaNacionalidadInscrito() != null && sircRcn.getSegundaNacionalidadInscrito() != 0) {
                p = paisFacade.find(sircRcn.getSegundaNacionalidadInscrito());

                if (p == null) {
                    p = new Pais(sircRcn.getSegundaNacionalidadInscrito());
                }
            }
            ret.setSegundaNacionalidadInscrito(p);

            ret.setNumeroDocIdentidadInscrito(sircRcn.getNip());
            ret.setPrimerApellidoInscrito(sircRcn.getApellido1());
            ret.setSegundoApellidoInscrito(sircRcn.getApellido2());
            ret.setPrimerNombreInscrito(sircRcn.getNombre1());
            ret.setSegundoNombreInscrito(sircRcn.getNombre2());
            ret.setNumCertificadoNacidoVivo(sircRcn.getNumCertificadoNacidoVivo());

            //Madre
            if (sircRcn.getClaseDocMadre() != null && !sircRcn.getClaseDocMadre().isEmpty()) {
                ClaseDoc claseDoc = claseDocFacade.find(sircRcn.getClaseDocMadre());

                if (claseDoc == null) {
                    claseDoc = new ClaseDoc(sircRcn.getClaseDocMadre());
                }

                ret.setClaseDocIdentidadMadre(claseDoc);
            } else {
                ret.setClaseDocIdentidadMadre(null);
            }
            p = null;
            if (sircRcn.getPrimeraNacionalidadMadre() != null && sircRcn.getPrimeraNacionalidadMadre() != 0) {
                p = paisFacade.find(sircRcn.getPrimeraNacionalidadMadre());

                if (p == null) {
                    p = new Pais(sircRcn.getPrimeraNacionalidadMadre());
                }
            }
            ret.setPrimeraNacionalidadMadre(p);
            p = null;
            if (sircRcn.getSegundaNacionalidadMadre() != null && sircRcn.getSegundaNacionalidadMadre() != 0) {
                p = paisFacade.find(sircRcn.getSegundaNacionalidadMadre());

                if (p == null) {
                    p = new Pais(sircRcn.getSegundaNacionalidadMadre());
                }
            }
            ret.setSegundaNacionalidadMadre(p);

            ret.setNumDocIdentidadMadre(sircRcn.getNumDocMadre());
            ret.setPrimerApellidoMadre(sircRcn.getPrimerApellidoMadre());
            ret.setSegundoApellidoMadre(sircRcn.getSegundoApellidoMadre());
            ret.setPrimerNombreMadre(sircRcn.getPrimerNombreMadre());
            ret.setSegundoNombreMadre(sircRcn.getSegundoNombreMadre());

            //Padre
            if (sircRcn.getClaseDocPadre() != null && !sircRcn.getClaseDocPadre().isEmpty()) {
                ClaseDoc claseDoc = claseDocFacade.find(sircRcn.getClaseDocPadre());

                if (claseDoc == null) {
                    claseDoc = new ClaseDoc(sircRcn.getClaseDocPadre());
                }

                ret.setClaseDocIdentidadPadre(claseDoc);
            } else {
                ret.setClaseDocIdentidadPadre(null);
            }
            p = null;
            if (sircRcn.getPrimeraNacionalidadPadre() != null && sircRcn.getPrimeraNacionalidadPadre() != 0) {
                p = paisFacade.find(sircRcn.getPrimeraNacionalidadPadre());

                if (p == null) {
                    p = new Pais(sircRcn.getPrimeraNacionalidadPadre());
                }
            }
            ret.setPrimeraNacionalidadPadre(p);
            p = null;
            if (sircRcn.getSegundaNacionalidadPadre() != null && sircRcn.getSegundaNacionalidadPadre() != 0) {
                p = paisFacade.find(sircRcn.getSegundaNacionalidadPadre());

                if (p == null) {
                    p = new Pais(sircRcn.getSegundaNacionalidadPadre());
                }
            }
            ret.setSegundaNacionalidadPadre(p);

            ret.setNumeroDocIdentidadPadre(sircRcn.getNumDocPadre());
            ret.setPrimerApellidoPadre(sircRcn.getPrimerApellidoPadre());
            ret.setSegundoApellidoPadre(sircRcn.getSegundoApellidoPadre());
            ret.setPrimerNombrePadre(sircRcn.getPrimerNombrePadre());
            ret.setSegundoNombrePadre(sircRcn.getSegundoNombrePadre());

            //el denunciante
            TipoDeclaranteJuridico t = null;

            if (sircRcn.getTipoDeclaranteJuridico() != null && !sircRcn.getTipoDeclaranteJuridico().isEmpty()) {
                JpaGenericController<TipoDeclaranteJuridico> dao = new JpaGenericController<>(TipoDeclaranteJuridico.class);
                t = dao.find(sircRcn.getTipoDeclaranteJuridico());

                if (t == null) {
                    t = new TipoDeclaranteJuridico(sircRcn.getTipoDeclaranteJuridico());
                    t.setDescripcion(null);
                }
            }
            ret.setTipoDeclaranteJuridico(t);

            if (sircRcn.getClaseDocDeclarante() != null && !sircRcn.getClaseDocDeclarante().isEmpty()) {
                ClaseDoc claseDoc = claseDocFacade.find(sircRcn.getClaseDocDeclarante());

                if (claseDoc == null) {
                    claseDoc = new ClaseDoc(sircRcn.getClaseDocDeclarante());
                }

                ret.setClaseDocIdentidadDeclarante(claseDoc);
            } else {
                ret.setClaseDocIdentidadDeclarante(null);
            }


            ret.setNumDocIdentidadDeclarante(sircRcn.getNumDocDeclarante());
            ret.setPrimerApellidoDeclarante(sircRcn.getPrimerApellidoDeclarante());
            ret.setSegundoApellidoDeclarante(sircRcn.getSegundoApellidoDeclarante());
            ret.setPrimerNombreDeclarante(sircRcn.getPrimerNombreDeclarante());
            ret.setSegundoNombreDeclarante(sircRcn.getSegundoNombreDeclarante());
            ret.setNombreFuncionarioAutoriza(sircRcn.getNombreFuncionarioAutoriza());
            ret.setNotas(sircRcn.getNotas());
            ret.setSerial(sircRcn.getSerial());

            //Testigo1
            if (sircRcn.getClaseDocTestigo1() != null && !sircRcn.getClaseDocTestigo1().isEmpty()) {
                ClaseDoc claseDoc = claseDocFacade.find(sircRcn.getClaseDocTestigo1());

                if (claseDoc == null) {
                    claseDoc = new ClaseDoc(sircRcn.getClaseDocTestigo1());
                }

                ret.setClaseDocIdentidadTestigo1(claseDoc);
            } else {
                ret.setClaseDocIdentidadTestigo1(null);
            }

            ret.setNumDocIdentidadTestigo1(sircRcn.getNumDocTestigo1());
            ret.setPrimerApellidoTestigo1(sircRcn.getPrimerApellidoTestigo1());
            ret.setSegundoApellidoTestigo1(sircRcn.getSegundoApellidoTestigo1());
            ret.setPrimerNombreTestigo1(sircRcn.getPrimerNombreTestigo1());
            ret.setSegundoNombreTestigo1(sircRcn.getSegundoNombreTestigo1());

            //Testigo1
            if (sircRcn.getClaseDocTestigo2() != null && !sircRcn.getClaseDocTestigo2().isEmpty()) {
                ClaseDoc claseDoc = claseDocFacade.find(sircRcn.getClaseDocTestigo2());

                if (claseDoc == null) {
                    claseDoc = new ClaseDoc(sircRcn.getClaseDocTestigo2());
                }

                ret.setClaseDocIdentidadTestigo2(claseDoc);
            } else {
                ret.setClaseDocIdentidadTestigo2(null);
            }

            ret.setNumDocIdentidadTestigo2(sircRcn.getNumDocTestigo2());
            ret.setPrimerApellidoTestigo2(sircRcn.getPrimerApellidoTestigo2());
            ret.setSegundoApellidoTestigo2(sircRcn.getSegundoApellidoTestigo2());
            ret.setPrimerNombreTestigo2(sircRcn.getPrimerNombreTestigo2());
            ret.setSegundoNombreTestigo2(sircRcn.getSegundoNombreTestigo2());
        }
        return ret;
    }
    
    /**
     * Crea un objeto SirRcn a partir de un objeto Rcn
     * @param rcn
     * @return objeto SirRcn
     */
    public static SircRCNNuip sircRcnToRcn(Rcn rcn) {
        SircRCNNuip sircRcn = new SircRCNNuip();
        sircRcn.setClaseDoc(rcn.getClaseDocIdentidadInscrito().getClaseDoc());
        sircRcn.setClaseDocDeclarante(rcn.getClaseDocIdentidadDeclarante().getClaseDoc());
        sircRcn.setCodOficina(rcn.getCodOficina().getCodOficina());
        sircRcn.setDeptoNacimiento(rcn.getDeptoNacimientoInscrito().getCodDepto());
        sircRcn.setEstado(rcn.getEstadoProceso().getCodEstados());
        sircRcn.setFechaNacimiento(rcn.getFechaNacimientoInscrito());
        sircRcn.setFechaCreacionRegistro(rcn.getFechaYHoraGrabacion());
        sircRcn.setFechaInscripcion(rcn.getFechaInscripcion());
        sircRcn.setNombreFuncionarioAutoriza(rcn.getNombreFuncionarioAutoriza());
        sircRcn.setMpioNacimiento(rcn.getMpioNacimientoInscrito().getCodMpio());
        sircRcn.setNotas(rcn.getNotas());
        sircRcn.setNumDoc(rcn.getNumeroDocIdentidadInscrito());
        sircRcn.setNumDocDeclarante(rcn.getNumDocIdentidadDeclarante());
        sircRcn.setPaisNacimiento(rcn.getPaisNacimientoInscrito().getCodPais());
        sircRcn.setApellido1(rcn.getPrimerApellidoInscrito());
        sircRcn.setPrimerApellidoDeclarante(rcn.getPrimerApellidoDeclarante());
        sircRcn.setNombre1(rcn.getPrimerNombreInscrito());
        sircRcn.setPrimerNombreDeclarante(rcn.getPrimerNombreDeclarante());
        sircRcn.setApellido2(rcn.getSegundoApellidoInscrito());
        sircRcn.setSegundoApellidoDeclarante(rcn.getSegundoApellidoDeclarante());
        sircRcn.setNombre2(rcn.getSegundoNombreInscrito());
        sircRcn.setSegundoNombreDeclarante(rcn.getSegundoNombreDeclarante());
        sircRcn.setSerial(rcn.getSerial());
        sircRcn.setTipoDeclarante(rcn.getTipoDeclarante().toString());
        sircRcn.setTipoDeclaranteJuridico(rcn.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico());
        sircRcn.setTipoDocAntecedente(rcn.getTipoDocAntecedente().getCodTipoDocAntecedente());
        return sircRcn;
    }
}