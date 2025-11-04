/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.utilities;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 *
 * Parser para RCD
 *
 * <p>
 * Se usa para crear un objeto RCD a partir de un objeto SircRcd.
 * </p>
 * <p> Creado por la HU 85 </p>
 * 
 * @author Maria Camila Herrera - Nitolo - 2023/10/30.
 *
 */
public class RcdParser {

    /**
     * Crea un objeto Rcd a partir de un objeto SirRcd.
     *
     * @param sircRcd
     * @return Rcd
     * @throws java.text.ParseException
     */
    public static Rcd sircRcdToRcd(SircRCD sircRcd) throws ParseException {
        Rcd ret = null;
        Date horaDefuncion = null;

        if (sircRcd != null) {
            JpaGenericController<ClaseDoc> claseDocFacade = new JpaGenericController<>(ClaseDoc.class);
            JpaGenericController<Sexo> sexoFacade = new JpaGenericController<>(Sexo.class);
            JpaGenericController<Pais> paisFacade = new JpaGenericController<>(Pais.class);
            JpaGenericController<Depto> dptoFacade = new JpaGenericController<>(Depto.class);
            JpaGenericController<Mpio> mpioFacade = new JpaGenericController<>(Mpio.class);
            JpaGenericController<TipoDocAntecedente> tipoDocAntecendenteFacade = new JpaGenericController<>(TipoDocAntecedente.class);
            JpaGenericController<Oficina> oficinaFacade = new JpaGenericController<>(Oficina.class);

            ret = new Rcd();

            //Obtención de datos
            ret.setSerial(sircRcd.getSerial());
            ret.setFechaInscripcion(sircRcd.getFechaInscripcion());
            ret.setFechaSentencia(sircRcd.getFechaSentencia());
            ret.setCargoFuncionario(sircRcd.getCargoFuncionario());
            ret.setNombresFuncionario(sircRcd.getNombresFuncionario());
            ret.setFechaDefuncion(sircRcd.getFechaDefuncion());
            ret.setNombresFuncionarioAutoriza(sircRcd.getNombresFuncionarioAutoriza());
            ret.setNotas(sircRcd.getNotas());
            ret.setNumCertificadoDefuncion(sircRcd.getNumCertificadoDefuncion());

            //Datos del inscrito-Fallecido
            if (sircRcd.getClaseDocIdentidadFallecido() != null && !sircRcd.getClaseDocIdentidadFallecido().isEmpty()) {
                ClaseDoc claseDoc = claseDocFacade.find(sircRcd.getClaseDocIdentidadFallecido());

                if (claseDoc == null) {
                    claseDoc = new ClaseDoc(sircRcd.getClaseDocIdentidadFallecido());
                }

                ret.setClaseDocIdentidadFallecido(claseDoc);
            } else {
                ret.setClaseDocIdentidadFallecido(null);
            }
            ret.setNumDocIdentidadFallecido(sircRcd.getNumDocIdentidadFallecido());
            ret.setApellido1Fallecido(sircRcd.getApellido1Fallecido());
            ret.setApellido2Fallecido(sircRcd.getApellido2Fallecido());
            ret.setNombre1Fallecido(sircRcd.getNombre1Fallecido());
            ret.setNombre2Fallecido(sircRcd.getNombre2Fallecido());

            //Datos del declarante
            if (sircRcd.getTipoDeclarante() != null) {
                if (!sircRcd.getTipoDeclarante().isEmpty()) {
                    ret.setTipoDeclarante(sircRcd.getTipoDeclarante().charAt(0));
                }
            }

            TipoDeclaranteJuridico t = null;

            if (sircRcd.getTipoDeclaranteJuridico() != null && !sircRcd.getTipoDeclaranteJuridico().isEmpty()) {
                JpaGenericController<TipoDeclaranteJuridico> dao = new JpaGenericController<>(TipoDeclaranteJuridico.class);
                t = dao.find(sircRcd.getTipoDeclaranteJuridico());

                if (t == null) {
                    t = new TipoDeclaranteJuridico(sircRcd.getTipoDeclaranteJuridico());
                    t.setDescripcion(null);
                }
            }
            ret.setTipoDeclaranteJuridico(t);

            if (sircRcd.getClaseDocIdentidadDenunciante() != null && !sircRcd.getClaseDocIdentidadDenunciante().isEmpty()) {
                ClaseDoc claseDoc = claseDocFacade.find(sircRcd.getClaseDocIdentidadDenunciante());

                if (claseDoc == null) {
                    claseDoc = new ClaseDoc(sircRcd.getClaseDocIdentidadDenunciante());
                }

                ret.setClaseDocIdentidadDenunciante(claseDoc);
            } else {
                ret.setClaseDocIdentidadDenunciante(null);
            }
            ret.setNumDocIdentidadDenunciante(sircRcd.getNumDocIdentidadDenunciante());
            ret.setApellido1Denunciante(sircRcd.getApellido1Denunciante());
            ret.setApellido2Denunciante(sircRcd.getApellido2Denunciante());
            ret.setNombre1Denunciante(sircRcd.getNombre1Denunciante());
            ret.setNombre2Denunciante(sircRcd.getNombre2Denunciante());

            //Datos del Testigo Uno
            if (sircRcd.getClaseDocIdentidadTestigo1() != null && !sircRcd.getClaseDocIdentidadTestigo1().isEmpty()) {
                ClaseDoc claseDoc = claseDocFacade.find(sircRcd.getClaseDocIdentidadTestigo1());

                if (claseDoc == null) {
                    claseDoc = new ClaseDoc(sircRcd.getClaseDocIdentidadTestigo1());
                }

                ret.setClaseDocIdentidadTestigo1(claseDoc);
            } else {
                ret.setClaseDocIdentidadTestigo1(null);
            }
            ret.setNumDocIdentidadTestigo1(sircRcd.getNumDocIdentidadTestigo1());
            ret.setApellido1Testigo1(sircRcd.getApellido1Testigo1());
            ret.setApellido2Testigo1(sircRcd.getApellido2Testigo1());
            ret.setNombre1Testigo1(sircRcd.getNombre1Testigo1());
            ret.setNombre2Testigo1(sircRcd.getNombre2Testigo1());

            //Datos del Testigo Dos
            if (sircRcd.getClaseDocIdentidadTestigo2() != null && !sircRcd.getClaseDocIdentidadTestigo2().isEmpty()) {
                ClaseDoc claseDoc = claseDocFacade.find(sircRcd.getClaseDocIdentidadTestigo2());

                if (claseDoc == null) {
                    claseDoc = new ClaseDoc(sircRcd.getClaseDocIdentidadTestigo2());
                }

                ret.setClaseDocIdentidadTestigo2(claseDoc);
            } else {
                ret.setClaseDocIdentidadTestigo2(null);
            }
            ret.setNumDocIdentidadTestigo2(sircRcd.getNumDocIdentidadTestigo2());
            ret.setApellido1Testigo2(sircRcd.getApellido1Testigo2());
            ret.setApellido2Testigo2(sircRcd.getApellido2Testigo2());
            ret.setNombre1Testigo2(sircRcd.getNombre1Testigo2());
            ret.setNombre2Testigo2(sircRcd.getNombre2Testigo2());

            //Hora de defunción
            if (sircRcd.getHoraDefuncion() != null) {
                if (!sircRcd.getHoraDefuncion().isEmpty()) {
                    SimpleDateFormat hourFormatter = new SimpleDateFormat("HH:mm");
                    horaDefuncion = hourFormatter.parse(sircRcd.getHoraDefuncion());
                    ret.setHoraDefuncion(horaDefuncion);
                }
            }

            //Pais de defunción
            Pais p = null;
            if (sircRcd.getPaisDefuncion() != null && sircRcd.getPaisDefuncion() != 0) {
                p = paisFacade.find(sircRcd.getPaisDefuncion());

                if (p == null) {
                    p = new Pais(sircRcd.getPaisDefuncion());
                } else if (!p.getTieneDpto()) {
                    sircRcd.setDeptoDefuncion((short) 0);
                }
                ret.setPaisDefuncion(p);
            }

            //Departamento de defunción
            Depto d = null;
            if (sircRcd.getDeptoDefuncion() != null) {
                d = dptoFacade.find(sircRcd.getDeptoDefuncion());

                if (d == null) {
                    d = new Depto(sircRcd.getDeptoDefuncion());
                }
                ret.setDeptoDefuncion(d);
            }

            //Municipio de defunción
            Mpio m = null;
            if (sircRcd.getMpioDefuncion() != null && sircRcd.getMpioDefuncion() != 0) {
                if (String.valueOf(sircRcd.getMpioDefuncion()).length() > 3) {
                    m = mpioFacade.find(sircRcd.getMpioDefuncion());
                } else {
                    m = mpioFacade.find("Mpio.findByLugar",
                            new String[]{"pais", "depto", "mpio"},
                            new Pais(sircRcd.getPaisDefuncion()),
                            new Depto(sircRcd.getDeptoDefuncion()),
                            sircRcd.getMpioDefuncion());
                }

                if (m == null) {
                    m = new Mpio(sircRcd.getMpioDefuncion());
                }
                ret.setMpioDefuncion(m);
            }

            //Sexo
            if (sircRcd.getSexo() != null && !sircRcd.getSexo().isEmpty()) {
                Sexo sexo = sexoFacade.find(sircRcd.getSexo());
                if (sexo == null) {
                    sexo = new Sexo(sircRcd.getSexo());
                }
                ret.setSexo(sexo);
            } else {
                ret.setClaseDocIdentidadFallecido(null);
            }

            //Tipo de documento antecedente
            TipoDocAntecedente tDA = null;
            if (sircRcd.getDocAntecedente() != null) {
                tDA = tipoDocAntecendenteFacade.find(sircRcd.getDocAntecedente());
            }
            ret.setDocAntecedente(tDA);

            //Oficina
            Oficina o = null;
            if (sircRcd.getCodOficina() != null) {
                o = oficinaFacade.find(sircRcd.getCodOficina());
            }
            ret.setCodOficinaRCD(o);

            //Estado Proceso
            if (ret.getEstadoProceso() != null) {
                ret.getEstadoProceso().setCodEstados(sircRcd.getEstado());
            }

        }
        return ret;
    }

    /**
     * Crea un objeto SirRcd a partir de un objeto Rcd.
     *
     * @param rcd
     * @return sircRcd
     */
    public static SircRCD sircRcdToRcd(Rcd rcd) {
        SircRCD sircRcd = new SircRCD();
        sircRcd.setClaseDocIdentidadFallecido(rcd.getClaseDocIdentidadFallecido().getClaseDoc());
        sircRcd.setClaseDocIdentidadDenunciante(rcd.getClaseDocIdentidadDenunciante().getClaseDoc());
        sircRcd.setCodOficina(rcd.getCodOficinaRCD().getCodOficina());
        sircRcd.setDeptoDefuncion(rcd.getDeptoDefuncion().getCodDepto());
        sircRcd.setEstado(rcd.getEstadoProceso().getCodEstados());
        sircRcd.setFechaDefuncion(rcd.getFechaDefuncion());
        sircRcd.setFechaCreacionRegistro(rcd.getFechaYHoraGrabacion());
        sircRcd.setFechaInscripcion(rcd.getFechaInscripcion());
        sircRcd.setNombresFuncionarioAutoriza(rcd.getNombresFuncionarioAutoriza());
        sircRcd.setMpioDefuncion(rcd.getMpioDefuncion().getCodMpio());
        sircRcd.setNotas(rcd.getNotas());
        sircRcd.setNumDocIdentidadFallecido(rcd.getNumDocIdentidadFallecido());
        sircRcd.setNumDocIdentidadDenunciante(rcd.getNumDocIdentidadDenunciante());
        sircRcd.setPaisDefuncion(rcd.getPaisDefuncion().getCodPais());
        sircRcd.setApellido1Fallecido(rcd.getApellido1Fallecido());
        sircRcd.setApellido1Denunciante(rcd.getApellido1Denunciante());
        sircRcd.setNombre1Fallecido(rcd.getNombre1Fallecido());
        sircRcd.setNombre1Denunciante(rcd.getNombre1Denunciante());
        sircRcd.setApellido2Fallecido(rcd.getApellido2Fallecido());
        sircRcd.setApellido2Denunciante(rcd.getApellido2Denunciante());
        sircRcd.setNombre2Fallecido(rcd.getNombre2Fallecido());
        sircRcd.setNombre2Denunciante(rcd.getNombre2Denunciante());
        sircRcd.setSerial(rcd.getSerial());
        sircRcd.setTipoDeclarante(rcd.getTipoDeclarante().toString());
        sircRcd.setTipoDeclaranteJuridico(rcd.getTipoDeclaranteJuridico().getCodTipoDeclaranteJuridico());
        sircRcd.setDocAntecedente(rcd.getDocAntecedente().getCodTipoDocAntecedente());
        return sircRcd;
    }
}
