/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.dataaccess.dao;

import co.gov.rnec.srcw.model.ParametrizacionSexo;
import co.gov.rnec.srcw.model.Sexo;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import java.util.List;

/**
 * Clase model usada para la parametrización de sexo.
 * <p>
 * Permite controlar las consultas de la parametrización de sexo.
 * </p>
 * <p>Creado por la HU 74</p>
 * @author Kenne Arenas - 2023/04/2023
 */
public interface IParametrizacionSexoDAO {
    
    /**
      * Busca todos los sexos en la tabla "ParametrizacionSexo", para mostrarlos en la vista.
      * @return Retorna la lista de Parametrización de Sexos.
      */
    List<ParametrizacionSexo> buscarTodos()throws Exception;
    /**
      * Permite la creación de un nuevo sexo con su correspondiente parametrización.
      * @param codigo Código de Sexo.
      * @param descripcion Descripción de Sexo.
      * @param estado Estado del Sexo.
      * @param evento Tipo de Evento para el que aplica.
      * @param registro Tipo de Registro para el que aplica.
      * @return Retorna el valor verdadero o falso de la consulta.
      */
    public boolean crearNuevoParametroSexo(Sexo codigo, boolean estado, TipoEventoRCx evento, String registro);
    /**
      * Actualiza el estado (Activo, Inactivo) en la vista, en el sexo parametrizacion por tipo de evento y tipo de registro.
      * @param codigo Código de Sexo.
      * @param estado Estado de Sexo.
      * @param descripcion Descripción de Sexo.
      * @param evento Tipo de Evento para el que aplica el Sexo.
      * @param registro Tipo de Registro para el que aplica el sexo.
      */
    public void actualizarEstadoParametrizacionSexo(Sexo codigo, boolean estado, TipoEventoRCx evento, String registro);
    
    /**
      * Busca los sexos según la parametrización.
      * @param evento Tipo de evento para el que aplica el sexo.
      * @param registro Tipo de registro para el que aplica el sexo.
      * @return Retorna la lista de sexos según los filtros diligenciados.
      */
    List<ParametrizacionSexo> listaParametrizacionSexo(String evento, String registro)throws Exception;
}
