

package co.gov.rnec.srcw.business.archivosirg;

import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManager;
import org.hibernate.Session;
import org.hibernate.jdbc.Work;

/**
 * <p>Clase encargada de llamar al procedimiento almacenado que genera los 
 * archivos IRG para las oficinas seleccionadas por el usuario.</p>
 * @author william
 */
public class Procedimiento {
    /** Corresponde al mensaje generado al presentarse un error. */
    private String msError;
    
    /** Indica si el procedimiento se ejecuto de form exitoza. */
    private boolean procesoExitoso;
    
    /**
     * Llama procedimiento almacenado de la base de datos.
     * @param oficina tipo de oficina seleccionada.
     * @param fechaInicial fecha inicial selecciona.
     * @param fechaFinal fecha final selecciona.
     * @param ipUsuario dirección ip del usuario que ejecuta el proceso.
     * @param usuario nombre de usuario que ejecuta el proceso.
     * 
     * @return {@code true} si el procedimiento es ejecutado si errores, {@code false} en caso contrario.
     */
     public boolean generararchivos(final Integer oficina, Date fechaInicial, Date fechaFinal, final String ipUsuario, final String usuario) {
        JpaGenericController dao = new JpaGenericController(null);
        
        final EntityManager em = dao.getEntityManager();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        final String fchInicial = sdf.format(fechaInicial);//fecha inicial 
        final String fchFinal = sdf.format(fechaFinal);// fechha final
        Session hibernateSession = em.unwrap(Session.class);
        msError = "";
        procesoExitoso = false;
        
        hibernateSession.doWork(new Work() {
            @Override
            public void execute(Connection c) throws SQLException {
                ResultSet rs = null;
                CallableStatement cstmt = null;

                try {
                    c.isValid(0);
                    cstmt = (CallableStatement) c.prepareCall("{ call gtotal(?, ?, ?, ?, ?) }");
                    cstmt.setInt(1, oficina);
                    cstmt.setString(2, fchInicial);// fecha inicial
                    cstmt.setString(3, fchFinal);// fechafinal
                    cstmt.setString(4, ipUsuario);// ip
                    cstmt.setString(5, usuario);// usuario
                    
                    rs = cstmt.executeQuery();
                    
                    procesoExitoso = true;
                } catch (Exception ex) {
                    msError = ex.getMessage();
                    Logger.getLogger(Procedimiento.class.getName()).log(Level.SEVERE, null, ex);
                }finally{
            try {
                if (cstmt != null) {
                    cstmt.close();
                }
                if (rs != null) {
                    rs.close();
                }
            } catch (Exception e) {
                msError = e.getMessage();
                Logger.getLogger(Procedimiento.class.getName()).log(Level.SEVERE, null, e);
            }
        }
            }
        });
        
        return procesoExitoso;
    }
    
    /**
     * <p>Retorna el mensaje presentado al ocurrir un error al ejecutar el procedimiento almacenado.</p>
     * @return {@link #msError};
     */
    public String getMsError() {
        return msError;
    }
}