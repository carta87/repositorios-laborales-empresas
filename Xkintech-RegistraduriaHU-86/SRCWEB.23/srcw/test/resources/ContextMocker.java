/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package resources;

import java.util.HashMap;
import java.util.Map;
import javax.faces.application.FacesMessage;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import org.apache.log4j.Logger;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.mockito.exceptions.verification.WantedButNotInvoked;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.primefaces.context.RequestContext;

/**
 * Clase que administra los contextos JSF para hacer pruebas unitarias
 * @author cesar.cañas
 * @since 2019-09-26
 */
public abstract class ContextMocker extends FacesContext{
        
    /**
     * 
     */
    private static final ArgumentCaptor<FacesMessage> messagesCaptor = ArgumentCaptor.forClass(FacesMessage.class);    
    
    /**
     * 
     */
    private static FacesContext facesContext;
    
    /**
     * 
     * @return 
     */
    public static FacesMessage getFacesMessage(){
        FacesMessage message = null;
        try{
            Mockito.verify(facesContext).addMessage(Mockito.anyString(), messagesCaptor.capture());
            message =  messagesCaptor.getValue();
        }catch(WantedButNotInvoked e){
            Logger.getLogger(ContextMocker.class).debug("No se invocó el FacesContext.addMessage()",e);
        }
        
        return message;
    }

    /**
     * 
     * @return 
     */
    public static FacesContext mockFacesContext() {
        facesContext = Mockito.mock(FacesContext.class);
        
        Map<String, Object> session = new HashMap<>();
        ExternalContext ext = mock(ExternalContext.class);
        when(ext.getSessionMap()).thenReturn(session);
        when(facesContext.getExternalContext()).thenReturn(ext);
        
        setCurrentInstance(facesContext);
        Mockito
                .doAnswer(new Answer() {
                    @Override
                    public Object answer(InvocationOnMock invocation) throws Throwable {
                        ContextMocker.setCurrentInstance(null);
                        return null;
                    }
                })
                .when(facesContext)
                .release();
        return facesContext;
    }

    /**
     * 
     * @return 
     */
    public static RequestContext mockRequestContext() {
        RequestContext context = Mockito.mock(RequestContext.class);
        RequestContext.setCurrentInstance(context);

        Mockito
                .doAnswer(new Answer() {
                    @Override
                    public Object answer(InvocationOnMock invocation) throws Throwable {
                        RequestContext.setCurrentInstance(null);
                        return null;
                    }
                })
                .when(context)
                .release();
        return context;
    }
}