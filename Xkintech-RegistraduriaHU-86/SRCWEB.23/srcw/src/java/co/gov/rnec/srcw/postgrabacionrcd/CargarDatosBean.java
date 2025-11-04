/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.postgrabacionrcd;

import co.gov.rnec.srcw.datamodel.FechaInvalidaDataModel;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Oficina;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.Rcd;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.SircRCD;
import co.gov.rnec.srcw.model.TipoAntecedenteRCx;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridicoRCx;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.TipoDocRCx;
import java.io.Serializable;
import java.math.BigInteger;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;

/**
 * Bean encargado de cargar datos en la interfaz de un registro RCD o SircRCD
 *
 * @author Henry
 */
@ManagedBean(name = "cargarDatosBean")
@ViewScoped
public class CargarDatosBean extends ComunBean implements Serializable {

    // <editor-fold desc="Cargar Datos Registro SRCW" defaultstate="collapsed">
    // <editor-fold desc="Cargar Fecha Defuncion" defaultstate="collapsed">
    public FechaInvalidaDataModel cargarFechaDefuncion(Rcd rcdSeleccionadoBusqueda) {
        FechaInvalidaDataModel fechaDefuncion = new FechaInvalidaDataModel();
        fechaDefuncion.setFechaDate(rcdSeleccionadoBusqueda.getFechaDefuncion());
        fechaDefuncion.setFechaString(obtenerFechaFormateada(rcdSeleccionadoBusqueda.getFechaDefuncion()));
        return fechaDefuncion;
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Fecha Inscripcion" defaultstate="collapsed">
    public FechaInvalidaDataModel cargarFechaInscripcion(Rcd rcdSeleccionadoBusqueda) {
        FechaInvalidaDataModel fechaInscripcion = new FechaInvalidaDataModel();
        fechaInscripcion.setFechaDate(rcdSeleccionadoBusqueda.getFechaInscripcion());
        fechaInscripcion.setFechaString(obtenerFechaFormateada(rcdSeleccionadoBusqueda.getFechaInscripcion()));
        return fechaInscripcion;
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Fecha Sentencia" defaultstate="collapsed">
    public FechaInvalidaDataModel cargarFechaSentencia(Rcd rcdSeleccionadoBusqueda) {
        FechaInvalidaDataModel fechaSentencia = new FechaInvalidaDataModel();
        fechaSentencia.setFechaDate(rcdSeleccionadoBusqueda.getFechaSentencia());
        fechaSentencia.setFechaString(obtenerFechaFormateada(rcdSeleccionadoBusqueda.getFechaSentencia()));
        return fechaSentencia;
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Clase Documento Inscrito" defaultstate="collapsed">
    public TipoDocRCx cargaClaseDocumentoInscrito(Rcd rcdSeleccionadoBusqueda, List<TipoDocRCx> claseDocumentoEIList) {
        //Cargar la clase de documento del denunciante
        ClaseDoc claseDocInscrito = rcdSeleccionadoBusqueda.getClaseDocIdentidadFallecido();
        if (claseDocInscrito != null) {
            for (TipoDocRCx tipoDocRCx : claseDocumentoEIList) {
                if (tipoDocRCx.getTipoDoc().equals(claseDocInscrito)) {
                    return tipoDocRCx;
                }
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Datos Basicos Inscrito" defaultstate="collapsed">
    public void cargarDatosBasicosInscrito(Rcd rcd, Rcd rcdSeleccionadoBusqueda, TipoDocRCx claseDocumentoInscrito) {
        if (claseDocumentoInscrito != null) {
            String claseDocInscritoElegido = claseDocumentoInscrito.getTipoDoc().getClaseDoc();
            //Si la clase de documento del inscrito es cedula
            if (claseDocInscritoElegido.equals(TIPO_DOCUMENTO_CEDULA)) {
                //Quitar ceros a la izquierda del numero de documento
                rcd.setNumDocIdentidadFallecido(quitarCerosIzquierda(rcdSeleccionadoBusqueda.getNumDocIdentidadFallecido()));
            } else {
                //No quitar ceros a la izquierda (dejar el numero de documento como esta)
                rcd.setNumDocIdentidadFallecido(rcdSeleccionadoBusqueda.getNumDocIdentidadFallecido());
            }
        }
        rcd.setApellido1Fallecido(rcdSeleccionadoBusqueda.getApellido1Fallecido());
        rcd.setApellido2Fallecido(rcdSeleccionadoBusqueda.getApellido2Fallecido());
        rcd.setNombre1Fallecido(rcdSeleccionadoBusqueda.getNombre1Fallecido());
        rcd.setNombre2Fallecido(rcdSeleccionadoBusqueda.getNombre2Fallecido());
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Clase Documento Denunciante" defaultstate="collapsed">
    public TipoDocRCx cargaClaseDocumentoDenunciante(Rcd rcdSeleccionadoBusqueda, List<TipoDocRCx> claseDocumentoEDList) {
        //Cargar la clase de documento del denunciante
        ClaseDoc claseDocDenunciante = rcdSeleccionadoBusqueda.getClaseDocIdentidadDenunciante();
        if (claseDocDenunciante != null) {
            for (TipoDocRCx tipoDocRCx : claseDocumentoEDList) {
                if (tipoDocRCx.getTipoDoc().equals(claseDocDenunciante)) {
                    return tipoDocRCx;
                }
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Tipo Denunciante" defaultstate="collapsed">
    public String cargarTipoDenunciante(Rcd rcdSeleccionadoBusqueda) {
        String tipoDenunciate = rcdSeleccionadoBusqueda.getTipoDeclarante().toString();
        if (tipoDenunciate == null) {
            tipoDenunciate = TIPO_DECLARANTE_NATURAL;
        }
        return tipoDenunciate;
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Tipo Declarante Juridico" defaultstate="collapsed">
    public TipoDeclaranteJuridicoRCx cargarTipoDeclaranteJuridico(Rcd rcdSeleccionadoBusqueda, List<TipoDeclaranteJuridicoRCx> tipoDeclaranteJuridicoRCxList) {
        for (TipoDeclaranteJuridicoRCx tipoDeclaranteJuridicoRCx : tipoDeclaranteJuridicoRCxList) {
            TipoDeclaranteJuridico tipoDeclaranteJuridico = rcdSeleccionadoBusqueda.getTipoDeclaranteJuridico();
            if (tipoDeclaranteJuridicoRCx.getTipoDeclaranteJuridico().equals(tipoDeclaranteJuridico)) {
                return tipoDeclaranteJuridicoRCx;
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Datos Basicos Denunciante" defaultstate="collapsed">
    public void cargarDatosBasicosDenunciante(Rcd rcd, Rcd rcdSeleccionadoBusqueda, TipoDocRCx claseDocumentoDenunciante) {
        if (claseDocumentoDenunciante != null) {
            String claseDocDenuncianteElegido = claseDocumentoDenunciante.getTipoDoc().getClaseDoc();
            //Si la clase de documento del inscrito es cedula
            if (claseDocDenuncianteElegido.equals(TIPO_DOCUMENTO_CEDULA)) {
                //Quitar ceros a la izquierda del numero de documento
                rcd.setNumDocIdentidadDenunciante(quitarCerosIzquierda(rcdSeleccionadoBusqueda.getNumDocIdentidadDenunciante()));
            } else {
                //No quitar ceros a la izquierda (dejar el numero de documento como esta)
                rcd.setNumDocIdentidadDenunciante(rcdSeleccionadoBusqueda.getNumDocIdentidadDenunciante());
            }
        }
        rcd.setApellido1Denunciante(rcdSeleccionadoBusqueda.getApellido1Denunciante());
        rcd.setApellido2Denunciante(rcdSeleccionadoBusqueda.getApellido2Denunciante());
        rcd.setNombre1Denunciante(rcdSeleccionadoBusqueda.getNombre1Denunciante());
        rcd.setNombre2Denunciante(rcdSeleccionadoBusqueda.getNombre2Denunciante());
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Clase Documento Testigo 1" defaultstate="collapsed">
    public TipoDocRCx cargarClaseDocumentoTestigo1(Rcd rcdSeleccionadoBusqueda, List<TipoDocRCx> claseDocumentoT1List) {
        ClaseDoc claseDocTestigo1 = rcdSeleccionadoBusqueda.getClaseDocIdentidadTestigo1();
        if (claseDocTestigo1 != null) {
            for (TipoDocRCx tipoDocRCx : claseDocumentoT1List) {
                if (tipoDocRCx.getTipoDoc().equals(claseDocTestigo1)) {
                    return tipoDocRCx;
                }
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Datos Basicos Testigo 1" defaultstate="collapsed">
    public void cargarDatosBasicosTestigo1(Rcd rcd, Rcd rcdSeleccionadoBusqueda, TipoDocRCx claseDocumentoTestigo1) {
        if (claseDocumentoTestigo1 != null) {
            String claseDocTestigo1Elegido = claseDocumentoTestigo1.getTipoDoc().getClaseDoc();
            //Si la clase de documento del inscrito es cedula
            if (claseDocTestigo1Elegido.equals(TIPO_DOCUMENTO_CEDULA)) {
                //Quitar ceros a la izquierda del numero de documento
                rcd.setNumDocIdentidadTestigo1(quitarCerosIzquierda(rcdSeleccionadoBusqueda.getNumDocIdentidadTestigo1()));
            } else {
                //No quitar ceros a la izquierda (dejar el numero de documento como esta)
                rcd.setNumDocIdentidadTestigo1(rcdSeleccionadoBusqueda.getNumDocIdentidadTestigo1());
            }
        }
        rcd.setApellido1Testigo1(rcdSeleccionadoBusqueda.getApellido1Testigo1());
        rcd.setApellido2Testigo1(rcdSeleccionadoBusqueda.getApellido2Testigo1());
        rcd.setNombre1Testigo1(rcdSeleccionadoBusqueda.getNombre1Testigo1());
        rcd.setNombre2Testigo1(rcdSeleccionadoBusqueda.getNombre2Testigo1());
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Clase Documento Testigo 2" defaultstate="collapsed">
    public TipoDocRCx cargarClaseDocumentoTestigo2(Rcd rcdSeleccionadoBusqueda, List<TipoDocRCx> claseDocumentoT2List) {
        ClaseDoc claseDocTestigo2 = rcdSeleccionadoBusqueda.getClaseDocIdentidadTestigo2();
        if (claseDocTestigo2 != null) {
            for (TipoDocRCx tipoDocRCx : claseDocumentoT2List) {
                if (tipoDocRCx.getTipoDoc().equals(claseDocTestigo2)) {
                    return tipoDocRCx;
                }
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Datos Basicos Testigo 2" defaultstate="collapsed">
    public void cargarDatosBasicosTestigo2(Rcd rcd, Rcd rcdSeleccionadoBusqueda, TipoDocRCx claseDocumentoTestigo2) {
        if (claseDocumentoTestigo2 != null) {
            String claseDocTestigo2Elegido = claseDocumentoTestigo2.getTipoDoc().getClaseDoc();
            //Si la clase de documento del inscrito es cedula
            if (claseDocTestigo2Elegido.equals(TIPO_DOCUMENTO_CEDULA)) {
                //Quitar ceros a la izquierda del numero de documento
                rcd.setNumDocIdentidadTestigo2(quitarCerosIzquierda(rcdSeleccionadoBusqueda.getNumDocIdentidadTestigo2()));
            } else {
                //No quitar ceros a la izquierda (dejar el numero de documento como esta)
                rcd.setNumDocIdentidadTestigo2(rcdSeleccionadoBusqueda.getNumDocIdentidadTestigo2());
            }
        }
        rcd.setApellido1Testigo2(rcdSeleccionadoBusqueda.getApellido1Testigo2());
        rcd.setApellido2Testigo2(rcdSeleccionadoBusqueda.getApellido2Testigo2());
        rcd.setNombre1Testigo2(rcdSeleccionadoBusqueda.getNombre1Testigo2());
        rcd.setNombre2Testigo2(rcdSeleccionadoBusqueda.getNombre2Testigo2());
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Pais Defuncion" defaultstate="collapsed">
    public void cargarPaisDefuncion(Rcd rcd, Rcd rcdSeleccionadoBusqueda) {
        Pais paisDefuncion = rcdSeleccionadoBusqueda.getPaisDefuncion();
        rcd.setPaisDefuncion(paisDefuncion);
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Departamento Defuncion" defaultstate="collapsed">
    public void cargarDepartamentoDefuncion(Rcd rcd, Rcd rcdSeleccionadoBusqueda) {
        Depto departamentoDefuncion = rcdSeleccionadoBusqueda.getDeptoDefuncion();
        rcd.setDeptoDefuncion(departamentoDefuncion);
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Municipio Defuncion" defaultstate="collapsed">
    public void cargarMunicipioDefuncion(Rcd rcd, Rcd rcdSeleccionadoBusqueda) {
        Mpio municipioDefuncion = rcdSeleccionadoBusqueda.getMpioDefuncion();
        rcd.setMpioDefuncion(municipioDefuncion);
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Hora Defuncion" defaultstate="collapsed">
    public void cargarHoraDefuncion(Rcd rcd, Rcd rcdSeleccionadoBusqueda) {
        rcd.setHoraDefuncion(rcdSeleccionadoBusqueda.getHoraDefuncion());
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Numero Certificado Defuncion" defaultstate="collapsed">
    public void cargarNumeroCertificadoDefuncion(Rcd rcd, Rcd rcdSeleccionadoBusqueda) {
        rcd.setNumCertificadoDefuncion(rcdSeleccionadoBusqueda.getNumCertificadoDefuncion());
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Tipo Documento Antecedente" defaultstate="collapsed">
    public TipoAntecedenteRCx cargarTipoDocumentoAntecedente(
            Rcd rcdSeleccionadoBusqueda,
            List<TipoAntecedenteRCx> tipoDocumentoAntecedenteList) {
        TipoDocAntecedente tipoDocAntecedente = rcdSeleccionadoBusqueda.getDocAntecedente();
        if (tipoDocAntecedente != null) {
            for (TipoAntecedenteRCx tipoAntecedenteRCx : tipoDocumentoAntecedenteList) {
                if (tipoAntecedenteRCx.getTipoDocumentoAntecedente().equals(tipoDocAntecedente)) {
                    return tipoAntecedenteRCx;
                }
            }
        }
        return null;
    }
    // </editor-fold>
    // </editor-fold>  

    // <editor-fold desc="Cargar Datos Registro SIRC" defaultstate="collapsed">
    // <editor-fold desc="Cargar Fecha Defuncion" defaultstate="collapsed">
    public FechaInvalidaDataModel cargarFechaDefuncion(SircRCD sircRcdSeleccionadoBusqueda) {
        FechaInvalidaDataModel fechaDefuncion = new FechaInvalidaDataModel();
        fechaDefuncion.setFechaDate(sircRcdSeleccionadoBusqueda.getFechaDefuncion());
        fechaDefuncion.setFechaString(obtenerFechaFormateada(sircRcdSeleccionadoBusqueda.getFechaDefuncion()));
        return fechaDefuncion;
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Fecha Sentencia" defaultstate="collapsed">
    public FechaInvalidaDataModel cargarFechaSentencia(SircRCD sircRcdSeleccionadoBusqueda) {
        FechaInvalidaDataModel fechaSentencia = new FechaInvalidaDataModel();
        fechaSentencia.setFechaDate(sircRcdSeleccionadoBusqueda.getFechaSentencia());
        fechaSentencia.setFechaString(obtenerFechaFormateada(sircRcdSeleccionadoBusqueda.getFechaSentencia()));
        return fechaSentencia;
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Clase Documento Denunciante" defaultstate="collapsed">
    public TipoDocRCx cargaClaseDocumentoDenunciante(SircRCD sircRcdSeleccionadoBusqueda, List<TipoDocRCx> claseDocumentoEDList) {
        //Cargar la clase de documento del denunciante
        String codClaseDocDenuncianteSirc = sircRcdSeleccionadoBusqueda.getClaseDocIdentidadDenunciante();
        ClaseDoc claseDocDenuncianteSirc = postGrabacionRCDConsultasBean.obtenerClaseDocPorCodigo(codClaseDocDenuncianteSirc);
        if (claseDocDenuncianteSirc != null) {
            for (TipoDocRCx tipoDocRCx : claseDocumentoEDList) {
                if (tipoDocRCx.getTipoDoc().equals(claseDocDenuncianteSirc)) {
                    return tipoDocRCx;
                }
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Tipo Denunciante" defaultstate="collapsed">
    public String cargarTipoDenunciante(SircRCD sircRcdSeleccionadoBusqueda) {
        String tipoDenunciate = sircRcdSeleccionadoBusqueda.getTipoDeclarante();
        if (tipoDenunciate == null) {
            tipoDenunciate = TIPO_DECLARANTE_NATURAL;
        }
        return tipoDenunciate;
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Tipo Declarante Juridico" defaultstate="collapsed">
    public TipoDeclaranteJuridicoRCx cargarTipoDeclaranteJuridico(SircRCD sircRcdSeleccionadoBusqueda, List<TipoDeclaranteJuridicoRCx> tipoDeclaranteJuridicoRCxList) {
        String codigoTipoDeclaranteJuridico = sircRcdSeleccionadoBusqueda.getTipoDeclaranteJuridico();
        if (codigoTipoDeclaranteJuridico != null) {
            TipoDeclaranteJuridico tipoDeclaranteJuridico = postGrabacionRCDConsultasBean.obtenerTipoDeclaranteJuridicoPorCodigo(codigoTipoDeclaranteJuridico);
            if (tipoDeclaranteJuridico != null) {
                for (TipoDeclaranteJuridicoRCx tipoDeclaranteJuridicoRCx : tipoDeclaranteJuridicoRCxList) {
                    if (tipoDeclaranteJuridicoRCx.getTipoDeclaranteJuridico().equals(tipoDeclaranteJuridico)) {
                        return tipoDeclaranteJuridicoRCx;
                    }
                }
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Datos Basicos Denunciante" defaultstate="collapsed">
    public void cargarDatosBasicosDenunciante(Rcd rcd, SircRCD sircRcdSeleccionadoBusqueda) {
        rcd.setNumDocIdentidadDenunciante(sircRcdSeleccionadoBusqueda.getNumDocIdentidadDenunciante());
        rcd.setApellido1Denunciante(sircRcdSeleccionadoBusqueda.getApellido1Denunciante());
        rcd.setApellido2Denunciante(sircRcdSeleccionadoBusqueda.getApellido2Denunciante());
        rcd.setNombre1Denunciante(sircRcdSeleccionadoBusqueda.getNombre1Denunciante());
        rcd.setNombre2Denunciante(sircRcdSeleccionadoBusqueda.getNombre2Denunciante());
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Clase Documento Testigo 1" defaultstate="collapsed">
    public TipoDocRCx cargarClaseDocumentoTestigo1(SircRCD sircRcdSeleccionadoBusqueda, List<TipoDocRCx> claseDocumentoT1List) {
        String codClaseDocTestigo1Sirc = sircRcdSeleccionadoBusqueda.getClaseDocIdentidadTestigo1();
        ClaseDoc claseDocTestigo1Sirc = postGrabacionRCDConsultasBean.obtenerClaseDocPorCodigo(codClaseDocTestigo1Sirc);
        if (claseDocTestigo1Sirc != null) {
            for (TipoDocRCx tipoDocRCx : claseDocumentoT1List) {
                if (tipoDocRCx.getTipoDoc().equals(claseDocTestigo1Sirc)) {
                    return tipoDocRCx;
                }
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Datos Basicos Testigo 1" defaultstate="collapsed">
    public void cargarDatosBasicosTestigo1(Rcd rcd, SircRCD sircRcdSeleccionadoBusqueda) {
        rcd.setNumDocIdentidadTestigo1(sircRcdSeleccionadoBusqueda.getNumDocIdentidadTestigo1());
        rcd.setApellido1Testigo1(sircRcdSeleccionadoBusqueda.getApellido1Testigo1());
        rcd.setApellido2Testigo1(sircRcdSeleccionadoBusqueda.getApellido2Testigo1());
        rcd.setNombre1Testigo1(sircRcdSeleccionadoBusqueda.getNombre1Testigo1());
        rcd.setNombre2Testigo1(sircRcdSeleccionadoBusqueda.getNombre2Testigo1());
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Clase Documento Testigo 2" defaultstate="collapsed">
    public TipoDocRCx cargarClaseDocumentoTestigo2(SircRCD sircRcdSeleccionadoBusqueda, List<TipoDocRCx> claseDocumentoT2List) {
        String codClaseDocTestigo2Sirc = sircRcdSeleccionadoBusqueda.getClaseDocIdentidadTestigo2();
        ClaseDoc claseDocTestigo2Sirc = postGrabacionRCDConsultasBean.obtenerClaseDocPorCodigo(codClaseDocTestigo2Sirc);
        if (claseDocTestigo2Sirc != null) {
            for (TipoDocRCx tipoDocRCx : claseDocumentoT2List) {
                if (tipoDocRCx.getTipoDoc().equals(claseDocTestigo2Sirc)) {
                    return tipoDocRCx;
                }
            }
        }
        return null;
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Datos Basicos Testigo 2" defaultstate="collapsed">
    public void cargarDatosBasicosTestigo2(Rcd rcd, SircRCD sircRcdSeleccionadoBusqueda) {
        rcd.setNumDocIdentidadTestigo2(sircRcdSeleccionadoBusqueda.getNumDocIdentidadTestigo2());
        rcd.setApellido1Testigo2(sircRcdSeleccionadoBusqueda.getApellido1Testigo2());
        rcd.setApellido2Testigo2(sircRcdSeleccionadoBusqueda.getApellido2Testigo2());
        rcd.setNombre1Testigo2(sircRcdSeleccionadoBusqueda.getNombre1Testigo2());
        rcd.setNombre2Testigo2(sircRcdSeleccionadoBusqueda.getNombre2Testigo2());
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Pais Defuncion" defaultstate="collapsed">
    public void cargarPaisDefuncion(Rcd rcd, SircRCD sircRcdSeleccionadoBusqueda) {
        Integer codPaisDefuncion = sircRcdSeleccionadoBusqueda.getPaisDefuncion();
        Pais paisDefuncion = postGrabacionRCDConsultasBean.obtenerPaisPorCodigo(codPaisDefuncion);
        rcd.setPaisDefuncion(paisDefuncion);
    }
    // </editor-fold>    

    // <editor-fold desc="Cargar Departamento Defuncion" defaultstate="collapsed">
    public void cargarDepartamentoDefuncion(Rcd rcd, SircRCD sircRcdSeleccionadoBusqueda) {
        Short codDepartamentoDefuncion = sircRcdSeleccionadoBusqueda.getDeptoDefuncion();
        Depto departamentoDefuncion = postGrabacionRCDConsultasBean.obtenerDeptoPorCodigo(codDepartamentoDefuncion);
        rcd.setDeptoDefuncion(departamentoDefuncion);
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Municipio Defuncion" defaultstate="collapsed">
    public void cargarMunicipioDefuncion(Rcd rcd, SircRCD sircRcdSeleccionadoBusqueda) {
        if (rcd.getPaisDefuncion() != null && rcd.getDeptoDefuncion() != null
                && sircRcdSeleccionadoBusqueda.getMpioDefuncion() != null) {
            Mpio mpioDefuncion = postGrabacionRCDConsultasBean.obtenerMpioPorLugar(
                    rcd.getPaisDefuncion(), rcd.getDeptoDefuncion(),
                    sircRcdSeleccionadoBusqueda.getMpioDefuncion());
            rcd.setMpioDefuncion(mpioDefuncion);
        }
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Hora Defuncion" defaultstate="collapsed">
    public void cargarHoraDefuncion(Rcd rcd, SircRCD sircRcdSeleccionadoBusqueda) {
        String horaDefuncionSt = sircRcdSeleccionadoBusqueda.getHoraDefuncion();
        if (horaDefuncionSt != null) {
            Pattern patronHoraMinutoSegundo = Pattern.compile("^(?:(?:([01]?\\d|2[0-3]):)?([0-5]?\\d):)?([0-5]?\\d)$");
            Matcher comparadorHoraMinutoSegundo = patronHoraMinutoSegundo.matcher(horaDefuncionSt);
            if (comparadorHoraMinutoSegundo.matches()) {
                SimpleDateFormat formatter = new SimpleDateFormat("HH:mm:ss");
                try {
                    Date date = formatter.parse(horaDefuncionSt);
                    System.out.println(date);
                    System.out.println(formatter.format(date));
                    rcd.setHoraDefuncion(date);
                } catch (ParseException e) {
                    System.out.println("No se pudo convertir la hora de defuncion");
                }
            }
        }
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Numero Certificado Defuncion" defaultstate="collapsed">
    public void cargarNumeroCertificadoDefuncion(Rcd rcd, SircRCD sircRcdSeleccionadoBusqueda) {
        rcd.setNumCertificadoDefuncion(sircRcdSeleccionadoBusqueda.getNumCertificadoDefuncion());
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Tipo Documento Antecedente" defaultstate="collapsed">
    public TipoAntecedenteRCx cargarTipoDocumentoAntecedente(SircRCD sircRcdSeleccionadoBusqueda, List<TipoAntecedenteRCx> tipoDocumentoAntecedenteList) {
        String codigoDocAntecedente = sircRcdSeleccionadoBusqueda.getDocAntecedente();
        TipoDocAntecedente tipoDocAntecedente = postGrabacionRCDConsultasBean.obtenerTipoDocAntecedentePorCodigo(codigoDocAntecedente);
        if (tipoDocAntecedente != null) {
            for (TipoAntecedenteRCx tipoAntecedenteRCx : tipoDocumentoAntecedenteList) {
                if (tipoAntecedenteRCx.getTipoDocumentoAntecedente().equals(tipoDocAntecedente)) {
                    return tipoAntecedenteRCx;
                }
            }
        }
        return null;
    }
    // </editor-fold>
    // </editor-fold>   

    // <editor-fold desc="Cargar Lista Departamentos" defaultstate="collapsed">
    public List<Depto> cargarListaDepartamentos(Rcd rcd) {
        List<Depto> departamentosList = null;
        if (rcd.getPaisDefuncion() != null) {
            if (rcd.getPaisDefuncion().getTieneDpto()) {
                departamentosList = postGrabacionRCDConsultasBean.obtenerDepartamentosColombia();
            } else {
                departamentosList = postGrabacionRCDConsultasBean.obtenerDepartamentosExterior();
            }
        }
        return departamentosList;
    }
    // </editor-fold>

    // <editor-fold desc="Cargar Lista Municipios" defaultstate="collapsed">
    public List<Mpio> cargarListaMunicipios(Rcd rcd) {
        List<Mpio> municipiosList = null;
        if (rcd.getDeptoDefuncion() != null) {
            municipiosList = postGrabacionRCDConsultasBean.obtenerMunicipiosPorPaisYDepto(rcd.getPaisDefuncion(), rcd.getDeptoDefuncion());
        }
        return municipiosList;
    }
    // </editor-fold>

    // <editor-fold desc="Quitar Ceros Izquierda" defaultstate="collapsed">
    /**
     * Quita los ceros a la izquierda de un número de documento.
     *
     * @param valor número a procesar.
     *
     * @return el número procesado
     */
    public String quitarCerosIzquierda(String valor) {
        String str = valor;
        if (valor != null && valor.matches("\\d+")) {
            str = new BigInteger(valor).toString();
        }
        return str;
    }
    // </editor-fold>

    // <editor-fold desc="Clase Interna Registro Coincidente" defaultstate="collapsed">
    /**
     * Clase interna para visualizar los registros coincidentes
     */
    public static class RegistroCoincidente implements Serializable {

        private Integer idRCD;
        private String fechaInscripcion;
        private String serial;
        private String fechaDefuncion;
        private String lugarDefuncion;
        private String apellido1Fallecido;
        private String apellido2Fallecido;
        private String nombre1Fallecido;
        private String nombre2Fallecido;
        private String sexo;
        private String claseDocumento;
        private String codigoClaseDocumento;
        private String numeroDocumento;
        private String oficina;
        private String evento;
        private String tomo;
        private String folio;
        private String fuente;

        public Integer getIdRCD() {
            return idRCD;
        }

        public void setIdRCD(Integer idRCD) {
            this.idRCD = idRCD;
        }

        public String getFechaInscripcion() {
            return fechaInscripcion;
        }

        public void setFechaInscripcion(String fechaInscripcion) {
            this.fechaInscripcion = fechaInscripcion;
        }

        public String getSerial() {
            return serial;
        }

        public void setSerial(String serial) {
            this.serial = serial;
        }

        public String getFechaDefuncion() {
            return fechaDefuncion;
        }

        public void setFechaDefuncion(String fechaDefuncion) {
            this.fechaDefuncion = fechaDefuncion;
        }

        public String getLugarDefuncion() {
            return lugarDefuncion;
        }

        public void setLugarDefuncion(String lugarDefuncion) {
            this.lugarDefuncion = lugarDefuncion;
        }

        public String getApellido1Fallecido() {
            return apellido1Fallecido;
        }

        public void setApellido1Fallecido(String apellido1Fallecido) {
            this.apellido1Fallecido = apellido1Fallecido;
        }

        public String getApellido2Fallecido() {
            return apellido2Fallecido;
        }

        public void setApellido2Fallecido(String apellido2Fallecido) {
            this.apellido2Fallecido = apellido2Fallecido;
        }

        public String getNombre1Fallecido() {
            return nombre1Fallecido;
        }

        public void setNombre1Fallecido(String nombre1Fallecido) {
            this.nombre1Fallecido = nombre1Fallecido;
        }

        public String getNombre2Fallecido() {
            return nombre2Fallecido;
        }

        public void setNombre2Fallecido(String nombre2Fallecido) {
            this.nombre2Fallecido = nombre2Fallecido;
        }

        public String getSexo() {
            return sexo;
        }

        public void setSexo(String sexo) {
            this.sexo = sexo;
        }

        public String getClaseDocumento() {
            return claseDocumento;
        }

        public void setClaseDocumento(String claseDocumento) {
            this.claseDocumento = claseDocumento;
        }

        public String getCodigoClaseDocumento() {
            return codigoClaseDocumento;
        }

        public void setCodigoClaseDocumento(String codigoClaseDocumento) {
            this.codigoClaseDocumento = codigoClaseDocumento;
        }

        public String getNumeroDocumento() {
            return numeroDocumento;
        }

        public void setNumeroDocumento(String numeroDocumento) {
            this.numeroDocumento = numeroDocumento;
        }

        public String getOficina() {
            return oficina;
        }

        public void setOficina(String oficina) {
            this.oficina = oficina;
        }

        public String getEvento() {
            return evento;
        }

        public void setEvento(String evento) {
            this.evento = evento;
        }

        public String getTomo() {
            return tomo;
        }

        public void setTomo(String tomo) {
            this.tomo = tomo;
        }

        public String getFolio() {
            return folio;
        }

        public void setFolio(String folio) {
            this.folio = folio;
        }

        public String getFuente() {
            return fuente;
        }

        public void setFuente(String fuente) {
            this.fuente = fuente;
        }

    }
    // </editor-fold>

    // <editor-fold desc="Alimentar Lista Registros Coincidentes" defaultstate="collapsed">
    /**
     * Alimenta la lista de registros coincidentes encontrados en RCD y VRCD
     *
     * @param registrosRCDCoincidentes
     * @param registrosSircRCDCoincidentes
     * @return
     */
    public List<RegistroCoincidente> alimentarListaRegistrosCoincidentes(
            List<Rcd> registrosRCDCoincidentes,
            List<SircRCD> registrosSircRCDCoincidentes) {
        List<RegistroCoincidente> registrosCoincidentes = new ArrayList<RegistroCoincidente>();

        //Si existen registros RCD conincidentes...
        if (registrosRCDCoincidentes != null && !registrosRCDCoincidentes.isEmpty()) {
            for (Rcd rcdCoincidente : registrosRCDCoincidentes) {
                RegistroCoincidente registroCoincidente = new RegistroCoincidente();
                registroCoincidente.setIdRCD(rcdCoincidente.getIdRCD());
                if (rcdCoincidente.getFechaInscripcionINV() != null) {
                    registroCoincidente.setFechaInscripcion(rcdCoincidente.getFechaInscripcionINV());
                } else {
                    registroCoincidente.setFechaInscripcion(obtenerFechaFormateada(rcdCoincidente.getFechaInscripcion()));
                }
                registroCoincidente.setSerial(rcdCoincidente.getSerial());
                registroCoincidente.setFechaDefuncion(obtenerFechaFormateada(rcdCoincidente.getFechaDefuncion()));
                StringBuilder lugarDefuncion = new StringBuilder();
                if (rcdCoincidente.getPaisDefuncion() != null) {
                    lugarDefuncion.append(rcdCoincidente.getPaisDefuncion().getDescripcion()).append(" - ");
                }
                if (rcdCoincidente.getDeptoDefuncion() != null && rcdCoincidente.getPaisDefuncion().getTieneDpto() == true ) {
                    lugarDefuncion.append(rcdCoincidente.getDeptoDefuncion().getDescripcion()).append(" - ");
                }
                if (rcdCoincidente.getMpioDefuncion() != null) {
                    lugarDefuncion.append(rcdCoincidente.getMpioDefuncion().getDescripcion());
                }
                registroCoincidente.setLugarDefuncion(lugarDefuncion.toString());
                registroCoincidente.setApellido1Fallecido(rcdCoincidente.getApellido1Fallecido());
                registroCoincidente.setApellido2Fallecido(rcdCoincidente.getApellido2Fallecido());
                registroCoincidente.setNombre1Fallecido(rcdCoincidente.getNombre1Fallecido());
                registroCoincidente.setNombre2Fallecido(rcdCoincidente.getNombre2Fallecido());
                if (rcdCoincidente.getSexo() != null) {
                    registroCoincidente.setSexo(rcdCoincidente.getSexo().getDescripcion());
                }
                if (rcdCoincidente.getClaseDocIdentidadFallecido() != null) {
                    registroCoincidente.setClaseDocumento(rcdCoincidente.getClaseDocIdentidadFallecido().getDescripcion());
                    registroCoincidente.setCodigoClaseDocumento(rcdCoincidente.getClaseDocIdentidadFallecido().getClaseDoc());
                }
                registroCoincidente.setNumeroDocumento(rcdCoincidente.getNumDocIdentidadFallecido());
                if (rcdCoincidente.getCodOficinaRCD() != null) {
                    registroCoincidente.setOficina(rcdCoincidente.getCodOficinaRCD().getDescripcion());
                }
                if (rcdCoincidente.getEstadoProceso() != null) {
                    registroCoincidente.setEvento(rcdCoincidente.getEstadoProceso().getDescripcion());
                }
                if (rcdCoincidente.getTomo() != null) {
                    registroCoincidente.setTomo(rcdCoincidente.getTomo().toString());
                }
                if (rcdCoincidente.getFolio() != null) {
                    registroCoincidente.setFolio(rcdCoincidente.getFolio().toString());
                }
                registroCoincidente.setFuente("SRCW");
                registrosCoincidentes.add(registroCoincidente);
            }
        }

        //Si existen registros SircRCD conincidentes...
        if (registrosSircRCDCoincidentes != null && !registrosSircRCDCoincidentes.isEmpty()) {
            for (SircRCD sircRcdCoincidente : registrosSircRCDCoincidentes) {
                RegistroCoincidente registroCoincidente = new RegistroCoincidente();
                registroCoincidente.setFechaInscripcion(obtenerFechaFormateada(sircRcdCoincidente.getFechaInscripcion()));
                registroCoincidente.setSerial(sircRcdCoincidente.getSerial());
                registroCoincidente.setFechaDefuncion(obtenerFechaFormateada(sircRcdCoincidente.getFechaDefuncion()));
                StringBuilder lugarDefuncion = new StringBuilder();
                Pais paisDefuncion = postGrabacionRCDConsultasBean.obtenerPaisPorCodigo(sircRcdCoincidente.getPaisDefuncion());
                if (paisDefuncion != null) {
                    lugarDefuncion.append(paisDefuncion.getDescripcion()).append(" - ");
                }
                Depto deptoDefuncion = postGrabacionRCDConsultasBean.obtenerDeptoPorCodigo(sircRcdCoincidente.getDeptoDefuncion() != null ? sircRcdCoincidente.getDeptoDefuncion() : 0);
                if (deptoDefuncion != null && paisDefuncion.getTieneDpto() == true) {
                    lugarDefuncion.append(deptoDefuncion.getDescripcion()).append(" - ");
                }

                if (paisDefuncion != null && deptoDefuncion != null && sircRcdCoincidente.getMpioDefuncion() != null) {
                    Mpio mpioDefuncion = postGrabacionRCDConsultasBean.obtenerMpioPorLugar(
                            paisDefuncion, deptoDefuncion, sircRcdCoincidente.getMpioDefuncion());
                    if (mpioDefuncion != null) {
                        lugarDefuncion.append(mpioDefuncion.getDescripcion());
                    }
                }

                registroCoincidente.setLugarDefuncion(lugarDefuncion.toString());
                registroCoincidente.setApellido1Fallecido(sircRcdCoincidente.getApellido1Fallecido());
                registroCoincidente.setApellido2Fallecido(sircRcdCoincidente.getApellido2Fallecido());
                registroCoincidente.setNombre1Fallecido(sircRcdCoincidente.getNombre1Fallecido());
                registroCoincidente.setNombre2Fallecido(sircRcdCoincidente.getNombre2Fallecido());
                Sexo sexo = postGrabacionRCDConsultasBean.obtenerSexoPorCodigo(sircRcdCoincidente.getSexo().toString());
                if (sexo != null) {
                    registroCoincidente.setSexo(sexo.getDescripcion());
                }
                registroCoincidente.setClaseDocumento(sircRcdCoincidente.getClaseDocIdentidadFallecido());
                registroCoincidente.setCodigoClaseDocumento(sircRcdCoincidente.getClaseDocIdentidadFallecido());
                registroCoincidente.setNumeroDocumento(sircRcdCoincidente.getNumDocIdentidadFallecido());
                Oficina oficina = postGrabacionRCDConsultasBean.obtenerOficinaPorCodigo(sircRcdCoincidente.getCodOficina());
                if (oficina != null) {
                    registroCoincidente.setOficina(oficina.getDescripcion());
                }
                registroCoincidente.setFuente("SIRC");
                registrosCoincidentes.add(registroCoincidente);
            }
        }

        return registrosCoincidentes;
    }
    // </editor-fold>

}
