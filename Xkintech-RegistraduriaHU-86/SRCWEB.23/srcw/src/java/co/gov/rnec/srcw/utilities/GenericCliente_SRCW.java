/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.utilities;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;


/**
 *
 * @author cesar.cañas
 */
public class GenericCliente_SRCW <FachadaType, OutputType, InputType> {

    /**
     * Datos de consulta del WS
     */
    private InputType datos;

    /**
     * Instancia del método que hará la consulta a WS Idemia
     */
    private Method metodo;

    /**
     * Instancia tipo clase del objeto datos
     */
    private Class<InputType> datosClass;

    /**
     * Instancia tipo clase de la fachada
     */
    private Class<FachadaType> fachadaClass;

    /**
     * Instancia de la fachada
     */
    private FachadaType fachada;
    
    /**
     * Número de registros recuperados
     */
    private Integer numeroRegistros;
    
    /**
     * Lista de registros encontrados
     */
    private List<OutputType> registrosEncontrados;
    
    /**
     * nombre del método que ejecuta la consulta
     */
    private String nombreMetodo;
    
    /**
     * Constructor
     */
    public GenericCliente_SRCW(){}

    /**
     * Constructor de configuración inicial
     * @param fachada Instancia tipo Clase de la fachada
     * @param datosConsulta Datos de consulta
     * @param metodoBusqueda Nombre del método de busqueda a usar en la fachada
     */
    public GenericCliente_SRCW(Class<FachadaType> fachada, InputType datosConsulta, String metodoBusqueda){
        this.setFachada(fachada);
        this.setDatos(datosConsulta);
        this.setMetodoBusqueda(metodoBusqueda);
    }
    
    /**
     * Metodo para configurar los datos de búsqueda
     * @param datos_busqueda 
     * Objeto que contiene los datos de búsqueda
     */
    public void setDatos(InputType datos_busqueda) {
        this.datosClass = (Class<InputType>)datos_busqueda.getClass();
        this.datos = datos_busqueda;
    }

    /**
     * Método que configura la fachada a usar para realizar la consulta a WSIdemia.
     * @param fachadaClass 
     */
    public void setFachada(Class<FachadaType> fachadaClass) {
        //Instancia tipo clase de la fachada
        this.fachadaClass = fachadaClass;
        try {
            Method[] metodos = this.fachadaClass.getMethods();
            
            //Busca entre todos los métodos de la clase el método estático que retorna una instancia de la fachada
            for(Method m: metodos){
                if(Modifier.isStatic(m.getModifiers())){
                    Class<?> tipoRetorno = m.getReturnType();
                    if(tipoRetorno.isAssignableFrom(fachadaClass)){
                        //Instancia de la fachada
                        this.fachada = (FachadaType) m.invoke(null);
                    }
                }
            }
        } catch (SecurityException | IllegalAccessException | IllegalArgumentException | InvocationTargetException ex) {
            Logger.getLogger(GenericCliente_SRCW.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Método que define el método a invocar de la fachada
     * @param metodo 
     */
    public void setMetodoBusqueda(String metodo){
        this.nombreMetodo = metodo;
        try {
            this.metodo = this.fachadaClass.getMethod(this.nombreMetodo, this.datosClass);
        } catch (NoSuchMethodException | SecurityException ex) {
            Logger.getLogger(GenericCliente_SRCW.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Método que retorna el primer resultado de la consulta por serial. En caso de no haber recuperado información retorna null.
     * @return resultado de la consulta de tipo OutputType
     */
    public OutputType primerResultado(){
        OutputType resultado = null;

       //Buscar registros
        this.resultados();

        //
        if(this.registrosEncontrados.size() > 0){
          resultado = this.registrosEncontrados.get(0);
        }

        return resultado;
    }

    /**
     * Método para recuperar la lista de todos los resultados
     * @return Lista de todos los resultados recuperados de WSIdemia
     */
    public List<OutputType> resultados(){
        this.registrosEncontrados = this.buscar();
        return this.registrosEncontrados;
    }

    /**
     * Método que ejecuta la consulta al WSIdemia
     * @return Lista de registros tipo OutputType
     */
    private List<OutputType> buscar(){
        Function<FachadaType, List<OutputType>> funcion = getFunction();
        List<OutputType> response = funcion.apply(this.fachada);

        //Configura el número de registros recuperados
        this.numeroRegistros = response.size();

        return response;
    }

    /**
     * Método que obtiene instancia de la interfaz Function, que ejecutará la consulta dinámica al WSIdemia
     * @return Instancia de la función que ejecuta la consulta
     */
    private Function<FachadaType, List<OutputType>> getFunction(){
        
        Function<FachadaType, List<OutputType>> funcion = new Function<FachadaType, List<OutputType>>(){
            @Override
            public List<OutputType> apply(FachadaType t1){
                List<OutputType> resultadoConsulta = new ArrayList<>();
                try {
                    resultadoConsulta = (List<OutputType>) metodo.invoke(t1, datos);
                } catch (IllegalArgumentException | SecurityException | IllegalAccessException | InvocationTargetException ex) {
                    Logger.getLogger(GenericCliente_SRCW.class.getName()).log(Level.SEVERE, null, ex);
                }
                return resultadoConsulta;
            }
        };
        /*
        funcion = (t1)->{
            List<OutputType> resultadoConsulta = new ArrayList<>();
            try {
                resultadoConsulta = (List<OutputType>) this.metodo.invoke(t1, this.datos);
            } catch (IllegalAccessException | IllegalArgumentException | SecurityException | InvocationTargetException ex) {
                Logger.getLogger(GenericCliente_SRCW.class.getName()).log(Level.SEVERE, null, ex);
            }
            return resultadoConsulta;
        };
        */
        return funcion;
    }

    /**
     * Retorna el número de registros recuperados
     * @return numero de registros recuperados
     */
    public Integer getNumeroRegistros() {
        return numeroRegistros;
    }
}
