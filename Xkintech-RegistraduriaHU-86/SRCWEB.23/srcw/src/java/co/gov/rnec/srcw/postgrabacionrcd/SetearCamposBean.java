/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.postgrabacionrcd;

import co.gov.rnec.srcw.datamodel.FechaInvalidaDataModel;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.TipoAntecedenteRCx;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.model.TipoDocRCx;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.utilities.DateOperations;
import java.io.Serializable;
import java.util.Calendar;
import java.util.Date;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

/**
 * Bean encargado de setear campos a un registro RCD
 *
 * @author Henry
 */
@ManagedBean(name = "setearCamposBean")
@ViewScoped
public class SetearCamposBean extends ComunBean implements Serializable {

    // <editor-fold desc="Setear Campos Restantes Inscrito" defaultstate="collapsed">
    public Rcd setearCamposRestantesInscrito(Rcd rcd, TipoDocRCx claseDocumentoInscrito) {
        //Agregar clase documento de identidad del fallecido
        if (claseDocumentoInscrito != null && claseDocumentoInscrito.getTipoDoc() != null) {
            rcd.setClaseDocIdentidadFallecido(claseDocumentoInscrito.getTipoDoc());
        }

        //Si no tiene sexo seleccionado...
        if (rcd.getSexo() == null) {
            //Asignar "Sexo Vacio" por defecto
            rcd.setSexo(postGrabacionRCDConsultasBean.obtenerSexoPorCodigo(SEXO_VACIO));
        }

        return rcd;
    }
    // </editor-fold>

    // <editor-fold desc="Setear Campos Restantes Denunciante" defaultstate="collapsed">
    public Rcd setearCamposRestantesDenunciante(Rcd rcd, TipoDocRCx claseDocumentoDenunciante) {
        //Agregar clase documento de identidad del denunciante
        if (claseDocumentoDenunciante != null && claseDocumentoDenunciante.getTipoDoc() != null) {
            rcd.setClaseDocIdentidadDenunciante(claseDocumentoDenunciante.getTipoDoc());
        }
        return rcd;
    }
    // </editor-fold>

    // <editor-fold desc="Setear Campos Restantes Testigo 1" defaultstate="collapsed">
    public Rcd setearCamposRestantesTestigo1(Rcd rcd, TipoDocRCx claseDocumentoTestigo1) {
        //Agregar clase documento de identidad del testigo 1
        if (claseDocumentoTestigo1 != null && claseDocumentoTestigo1.getTipoDoc() != null) {
            rcd.setClaseDocIdentidadTestigo1(claseDocumentoTestigo1.getTipoDoc());
        }
        return rcd;
    }
    // </editor-fold>

    // <editor-fold desc="Setear Campos Restantes Testigo 2" defaultstate="collapsed">
    public Rcd setearCamposRestantesTestigo2(Rcd rcd, TipoDocRCx claseDocumentoTestigo2) {
        //Agregar clase documento de identidad del testigo 1
        if (claseDocumentoTestigo2 != null && claseDocumentoTestigo2.getTipoDoc() != null) {
            rcd.setClaseDocIdentidadTestigo2(claseDocumentoTestigo2.getTipoDoc());
        }
        return rcd;
    }
    // </editor-fold>

    // <editor-fold desc="Setear Fechas" defaultstate="collapsed">
    public Rcd setearFechas(Rcd rcd,
            FechaInvalidaDataModel fechaInscripcion,
            FechaInvalidaDataModel fechaDefuncion,
            FechaInvalidaDataModel fechaSentencia) {
        if (fechaInscripcion.getFechaString() != null) {
            rcd.setFechaInscripcion(DateOperations.validarFechaDataModel(fechaInscripcion));
            if (fechaInscripcion.getFechaString() != null) {
                if (fechaInscripcion.getFechaString().length() <= 10) {
                    rcd.setFechaInscripcionINV(fechaInscripcion.getFechaString());
                }
            }
        }
        if (fechaDefuncion.getFechaString() != null) {
            rcd.setFechaDefuncion(DateOperations.validarFechaDataModel(fechaDefuncion));
            if (fechaDefuncion.getFechaString() != null) {
                if (fechaDefuncion.getFechaString().length() <= 10) {
                    rcd.setFechaDefuncionINV(fechaDefuncion.getFechaString());
                }
            }
        }
        if (fechaSentencia.getFechaString() != null) {
            rcd.setFechaSentencia(DateOperations.validarFechaDataModel(fechaSentencia));
            if (fechaSentencia.getFechaString() != null) {
                if (fechaSentencia.getFechaString().length() <= 10) {
                    rcd.setFechaSentenciaINV(fechaSentencia.getFechaString());
                }
            }
        }
        return rcd;
    }
    // </editor-fold>

    // <editor-fold desc="Setear Tipo Denunciante" defaultstate="collapsed">
    public Rcd setearTipoDenunciante(Rcd rcd, String tipoDenunciate) {
        //Agregar tipo de declarante
        if (tipoDenunciate != null && !tipoDenunciate.isEmpty()) {
            rcd.setTipoDeclarante(tipoDenunciate.charAt(0));
        }
        return rcd;
    }
    // </editor-fold>

    // <editor-fold desc="Setear Tipo Declarante Juridico" defaultstate="collapsed">
    public Rcd setearTipoDeclaranteJuridico(Rcd rcd, TipoDeclaranteJuridicoRCx tipoDeclaranteJuridico) {
        //Agregar tipo de declarante juridico
        if (tipoDeclaranteJuridico != null && tipoDeclaranteJuridico.getTipoDeclaranteJuridico() != null) {
            rcd.setTipoDeclaranteJuridico(tipoDeclaranteJuridico.getTipoDeclaranteJuridico());
        }
        return rcd;
    }
    // </editor-fold>

    // <editor-fold desc="Setear Tipo Documento Antecedente" defaultstate="collapsed">
    public Rcd setearTipoDocumentoAntecedente(Rcd rcd, TipoAntecedenteRCx tipoDocumentoAntecedente) {
        //Agregar tipo de documento antecedente
        if (tipoDocumentoAntecedente != null && tipoDocumentoAntecedente.getTipoDocumentoAntecedente() != null) {
            rcd.setDocAntecedente(tipoDocumentoAntecedente.getTipoDocumentoAntecedente());
        }
        return rcd;
    }
    // </editor-fold>

    // <editor-fold desc="Setear Campos Restantes Registro" defaultstate="collapsed">
    public Rcd setearCamposRestantesRegistro(Rcd rcd, Integer opcionPostGrabacion) {

        //Agregar la oficina de registro
        Oficina oficina = especificarOficinaBean.getOficinaDeRegistro();
        if (oficina != null) {
            rcd.setCodOficinaRCD(oficina);
        }

        //Agregar fecha y hora de grabacion
        rcd.setFechaYHoraGrabacion(Calendar.getInstance().getTime());

        //Agregar estado "Grabado"            
        Estados estadoGrabado = postGrabacionRCDConsultasBean.obtenerEstadoPorCodigo(ESTADO_GRABADO);
        if (estadoGrabado != null) {
            rcd.setEstadoProceso(estadoGrabado);
        }

        if (getIpClient() != null) {
            rcd.setIpUsuario(getIpClient());
        }
        if (getUserLogin() != null) {
            rcd.setUsuario(getUserLogin());
        }
        return rcd;
    }
    // </editor-fold>

    // <editor-fold desc="Agregar Ceros a Numeros CC" defaultstate="collapsed">
    public Rcd agregarCerosANumerosCC(Rcd rcd, TipoDocRCx claseDocumentoInscrito, TipoDocRCx claseDocumentoDenunciante,
            TipoDocRCx claseDocumentoTestigo1, TipoDocRCx claseDocumentoTestigo2) {
        //Si se eligió una clase de documento para el inscrito
        if (claseDocumentoInscrito != null && claseDocumentoInscrito.getTipoDoc() != null) {
            //Obtener la clase de documento elegida para el inscrito
            String claseDocInscritoElegido = claseDocumentoInscrito.getTipoDoc().getClaseDoc();
            //Si la clase de documento elegida es cedula
            if (claseDocInscritoElegido.equals(TIPO_DOCUMENTO_CEDULA)) {
                rcd.setNumDocIdentidadFallecido(postGrabacionRCDConsultasBean.getSerialSIRC(rcd.getNumDocIdentidadFallecido()));
            }
        }

        //Si se eligió una clase de documento para el denunciante
        if (claseDocumentoDenunciante != null && claseDocumentoDenunciante.getTipoDoc() != null) {
            //Obtener la clase de documento elegida para el denunciante
            String claseDocDenuncianteElegido = claseDocumentoDenunciante.getTipoDoc().getClaseDoc();
            //Si la clase de documento elegida es cedula
            if (claseDocDenuncianteElegido.equals(TIPO_DOCUMENTO_CEDULA)) {
                if (rcd.getNumDocIdentidadDenunciante() != null) {
                    rcd.setNumDocIdentidadDenunciante(postGrabacionRCDConsultasBean.getSerialSIRC(rcd.getNumDocIdentidadDenunciante()));
                }
            }
        }

        //Si se eligió una clase de documento para el testigo 1
        if (claseDocumentoTestigo1 != null && claseDocumentoTestigo1.getTipoDoc() != null) {
            //Obtener la clase de documento elegida para el testigo 1
            String claseDocTestigo1Elegido = claseDocumentoTestigo1.getTipoDoc().getClaseDoc();
            //Si la clase de documento elegida es cedula
            if (claseDocTestigo1Elegido.equals(TIPO_DOCUMENTO_CEDULA)) {
                rcd.setNumDocIdentidadTestigo1(postGrabacionRCDConsultasBean.getSerialSIRC(rcd.getNumDocIdentidadTestigo1()));
            }
        }

        //Si se eligió una clase de documento para el testigo 2
        if (claseDocumentoTestigo2 != null && claseDocumentoTestigo2.getTipoDoc() != null) {
            //Obtener la clase de documento elegida para el testigo 2
            String claseDocTestigo2Elegido = claseDocumentoTestigo2.getTipoDoc().getClaseDoc();
            //Si la clase de documento elegida es cedula
            if (claseDocTestigo2Elegido.equals(TIPO_DOCUMENTO_CEDULA)) {
                rcd.setNumDocIdentidadTestigo2(postGrabacionRCDConsultasBean.getSerialSIRC(rcd.getNumDocIdentidadTestigo2()));
            }
        }
        return rcd;
    }
    // </editor-fold>

    // <editor-fold desc="Setear Campos Para Expedicion" defaultstate="collapsed">
    public Rcd setearCamposParaExpedicion(Rcd rcd) {
        //Agregar tipo evento RCX "PostGrabacion Inscripcion"            
        TipoEventoRCx tipoEventoRCxPI = postGrabacionRCDConsultasBean.obtenerTipoEventoRCxPorCodigo(TIPO_EVENTO_POSTGRABACION_INSCRIPCION);
        if (tipoEventoRCxPI != null) {
            rcd.setTipoEventoRCx(tipoEventoRCxPI);
        }
        return rcd;
    }
    // </editor-fold>

    // <editor-fold desc="Setear Campos Para Reemplazo" defaultstate="collapsed">
    public Rcd setearCamposParaReemplazo(Rcd rcd) {
        //Agregar tipo evento RCX "PostGrabacion Reemplazo"            
        TipoEventoRCx tipoEventoRCxPR = postGrabacionRCDConsultasBean.obtenerTipoEventoRCxPorCodigo(TIPO_EVENTO_POSTGRABACION_REEMPLAZO);
        if (tipoEventoRCxPR != null) {
            rcd.setTipoEventoRCx(tipoEventoRCxPR);
        }
        return rcd;
    }
    // </editor-fold>

}
