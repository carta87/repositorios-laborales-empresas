package co.gov.rnec.srcw.dataaccess.dao;

import java.util.Date;
import java.util.List;

import co.gov.rnec.srcw.model.SircRCNNip;

public interface IVniprcnDao {

    public List<SircRCNNip> buscarTodosVNIPRCN();

    public List<SircRCNNip> buscarPorNAFS(String apellido1, String apellido2, String nombre1, String nombre2, Date fechaN,
            String codSexo, String codiOficina);

    public List<SircRCNNip> buscarPorNAFSConsultaSeriales(String apellido1, String apellido2, String nombre1, String nombre2, Date fechaN,
            String codSexo, String codiOficina);

    public List<SircRCNNip> validarRegistroExpedido(String serial, Date fechaInscripcion, String numeroDocIdentidadInscrito);

    public List<SircRCNNip> validarRegistroExpedidoPorConsultaSeriales(String serial, Date fechaInscripcion, String codOficina);

    public List<SircRCNNip> validarExistenciaDeUnInscrito(String nuip);

    public List<SircRCNNip> buscarPorImplicadoInscrito(String nuip);

    public List<SircRCNNip> buscarPorImplicadoInscritos(String nuip);

    public List<SircRCNNip> validarExistenciaDeUnInscritoPorMadre(String nuip);

    public List<SircRCNNip> validarExistenciaDeUnInscritoPorPadre(String nuip);

    public List<SircRCNNip> buscarPorImplicadoMadre(String nuip);

    public List<SircRCNNip> buscarPorImplicadoPadre(String nuip);

    public List<SircRCNNip> buscarPorNAFSRCNNip(String apellido1, String apellido2,
            String nombre1, String nombre2, Date fechaNacimiento, String codSexo);

}
