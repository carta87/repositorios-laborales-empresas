/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.listener;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.servlet.http.HttpSessionAttributeListener;
import javax.servlet.http.HttpSessionBindingEvent;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;

/**
 * Administrar las sesiones de acceso al sistema
 * 
 * @author LEONARDO HERRERA ROJAS - 30-10-2017
 */
public class SesionListener implements HttpSessionListener, HttpSessionAttributeListener {

    public static List<String[]> sesionActivaLista = new ArrayList<>();
    
    @Override
    public void sessionCreated(HttpSessionEvent se) {
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        for (Iterator<String[]> iterator = sesionActivaLista.iterator(); iterator.hasNext();) {
            String[] next = iterator.next();
            if (next[1].equals(se.getSession().getId())) {
                iterator.remove();
            }
        }
    }

    @Override
    public void attributeAdded(HttpSessionBindingEvent event) {
        if (event.getName().equalsIgnoreCase("login")) {
            String[] sesion = new String[]{event.getSession().getAttribute("login").toString().toLowerCase(), event.getSession().getId()};
            sesionActivaLista.add(sesion);
        }
    }

    @Override
    public void attributeRemoved(HttpSessionBindingEvent event) {
    }

    @Override
    public void attributeReplaced(HttpSessionBindingEvent event) {
    }
    
}
