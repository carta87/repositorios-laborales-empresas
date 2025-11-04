package co.gov.rnec.srcw.dataaccess.dao;

import java.util.Date;
import java.util.List;

import co.gov.rnec.srcw.model.SircRCNNuip;

public interface IVrcnDao {

    public List<SircRCNNuip> buscarTodosVRCN();

    public List<SircRCNNuip> buscarPorNAFS(String apellido1, String apellido2, String nombre1, String nombre2, Date fechaN, String codSexo,
            String codiOficina);

    public List<SircRCNNuip> buscarPorNAFSConsultaSeriales(String apellido1, String apellido2, String nombre1, String nombre2, Date fechaN, String codSexo,
            String codiOficina);

    public List<SircRCNNuip> validarRegistroExpedidoNuipNumerico(String serial, Date fechaInscripcion, String numeroDocIdentidadInscrito);

    public List<SircRCNNuip> validarRegistroExpedidoNuipAlfaNumerico(String serial, Date fechaInscripcion, String numeroDocIdentidadInscrito);

    public List<SircRCNNuip> validarRegistroExpedidoPorConsultaSeriales(String serial, Date fechaInscripcion, String codOficina);

    public List<SircRCNNuip> validarExistenciaDeUnInscrito(String nuip);

    public List<SircRCNNuip> validarExistenciaDeUnInscritoAlfaNumerico(String nuip);

    public List<SircRCNNuip> validarExistenciaDeUnInscritoPorMadre(String nuip);

    public List<SircRCNNuip> validarExistenciaDeUnInscritoPorPadre(String nuip);

    public List<SircRCNNuip> buscarPorImplicadoMadre(String nuip);

    public List<SircRCNNuip> buscarPorImplicadoPadre(String nuip);

    public List<SircRCNNuip> buscarPorNAFSRCNNuip(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaNacimiento, String codSexo);

}
