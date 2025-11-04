package co.gov.rnec.srcw.modelreader;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.text.ParseException;
import java.util.Date;

import javax.persistence.EntityManager;

import co.gov.rnec.srcw.business.sirc.ActualizarDesdeSIRCException;
import co.gov.rnec.srcw.config.PropertyGetter;

import sun.reflect.generics.reflectiveObjects.NotImplementedException;

/**
 * <p>Esta clase tiene como objetivo permitir cargar
 * los valores que provienen de una línea de texto
 * y asignarlos a una entidad de negocio.
 * </p>
 * @author ejfdelgado
 */
public abstract class IntrospectionSerializable implements Serializable {
    
    /**
     * Esta variable guarda el mensaje que indica que no coinciden los parámetros
     * con los valores del archivo de texto plano
     */
    private static String mensajeNoCoincidenParametros = null;
    
    /**
     * Indentificador de la versión {@link Serializable}
     */
    private static final long serialVersionUID = 7430582014479791698L;
    
    /**
     * Este método entrega la lista de los atributos
     * ordenados como se espera en los archivos de texto plano.
     * 
     * @return Lista ordenada de nombres de atributos
     */
    public abstract String[] getOrderedFields();
    
    /**
     * Se ejecutan de manera estática la lectura de parámetros que
     * existirán inmodificados durante todo el tiempo de ejecución
     */
    static {
        mensajeNoCoincidenParametros = PropertyGetter.getLanguegeProperty("actualizarsirc.nopuedeleer");
    }
    
    /**
     * Este método interpreta una línea de texto y asigna
     * los valores a los atributos listados en {@link #getOrderedFields()}.
     * La línea de texto separa los valores de los atributos.
     * 
     * @param text Texto serializado
     * @param em
     * @param separador
     * @throws co.gov.rnec.srcw.business.sirc.ActualizarDesdeSIRCException
     * @throws NoSuchFieldException 
     * @throws IllegalAccessException 
     * @throws ParseException 
     * @throws UnsupportedEncodingException 
     * @throws IllegalArgumentException
     */
    public void load(String text, EntityManager em, String separador) throws ActualizarDesdeSIRCException, IllegalArgumentException, UnsupportedEncodingException, ParseException, IllegalAccessException, NoSuchFieldException {
        String[] fields;
        fields = getOrderedFields();
        load(text, em, separador, fields);
    }
    
    /**
     * Este método es más genérico que {@link #load(String, EntityManager, String)}, dado
     * que permite especificar cuáles atributos se están asignando.
     * 
     * @param text Valores de los atributos que se desean asignar
     * @param em Entitymanager que se usa para buscar las relaciones que implican alguna búsqueda
     * @param separador Letra que separa los valores
     * @param fields Lista de las propiedades de la entidad que se desean modificar
     * @throws ActualizarDesdeSIRCException
     * @throws IllegalArgumentException
     * @throws UnsupportedEncodingException
     * @throws ParseException
     * @throws IllegalAccessException
     * @throws NoSuchFieldException
     */
    public void load(String text, EntityManager em, String separador, String[] fields) throws ActualizarDesdeSIRCException, IllegalArgumentException, UnsupportedEncodingException, ParseException, IllegalAccessException, NoSuchFieldException {
        String[] values;
        values = text.split(separador, -1);
        if (values.length != fields.length)
            throw new ParseException(mensajeNoCoincidenParametros, 0);
        
        String value;
        String field;
        
        for (int i=0; i<fields.length; i++) {
            value = values[i];
            field = fields[i];
            Introspection.setAttribute(field, value, this, em);
        }
    }
    
    /**
     * Este método copia todos los atributos listados en {@link #getOrderedFields()}
     * desde el objeto actual hacia el objeto pasado por parámetro
     * 
     * @param other Objeto a ser modificado
     * @throws IllegalArgumentException
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    public void copy(IntrospectionSerializable other) throws IllegalArgumentException, NoSuchFieldException, IllegalAccessException {
        String[] fields;
        fields = getOrderedFields();
        Object value;
        for (int i=0; i<fields.length; i++) {
            value = Introspection.getRawAttribute(fields[i], this);
            Introspection.setRawAttribute(fields[i], value, other);
        }
    }
    
    /**
     * Permite saber si existe ya una tupla en la base de datos identificada
     * con la llave única o compuesta que caracteriza a la entidad que herede de esta clase
     * @param em El Administrador de entidades
     * @return La entidad si existe o null de lo contrario
     */
    public abstract IntrospectionSerializable searchOldEntity(EntityManager em);
    
    /**
     * Este método tiene la intención de hacer el paso inverso de {@code load(String)},
     * sin embargo no está implementado todavía porque no se necesita
     * 
     * @return Serialización de los atributos de la entidad
     */
    public String save() {
            throw new NotImplementedException();
    }
    
    /**
     * Permite asignarle la fecha de creación a la entidad cuando es la primera vez que se guarda 
     * 
     * @param fecha La fecha de creación del registro.
     */
    public abstract void setFechaCreacionRegistro(Date fecha);
    
    /**
     * Permite actualizarle la fecha de actualización a la entidad cuando ha sido modificada
     *  
     * @param fecha La fecha de la última actualización.
     */
    public abstract void setFechaUltimaActualizacion(Date fecha);
}
