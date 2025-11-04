/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package co.gov.rnec.srcw.business.sirc;

import co.gov.rnec.srcw.config.Audit;
import co.gov.rnec.srcw.config.PropertyGetter;
import co.gov.rnec.srcw.dataaccess.dao.AuditoriaDAO;
import co.gov.rnec.srcw.dataaccess.dao.JpaGenericController;
import co.gov.rnec.srcw.dataaccess.dao.SgrUsuarioDao;
import co.gov.rnec.srcw.dataaccess.dao.exceptions.NonexistentEntityException;
import co.gov.rnec.srcw.model.AudColumna;
import co.gov.rnec.srcw.model.AudTabla;
import co.gov.rnec.srcw.model.Auditoria;
import java.io.Serializable;
import javax.persistence.Query;
import javax.persistence.EntityNotFoundException;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import co.gov.rnec.srcw.model.TipoEventoRCx;
import co.gov.rnec.srcw.model.Estados;
import co.gov.rnec.srcw.model.ClaseDoc;
import co.gov.rnec.srcw.model.ClaseMatrimonio;
import co.gov.rnec.srcw.model.Depto;
import co.gov.rnec.srcw.model.Mpio;
import co.gov.rnec.srcw.model.Pais;
import co.gov.rnec.srcw.model.TipoDeclaranteJuridico;
import co.gov.rnec.srcw.model.TipoDocAntecedente;
import co.gov.rnec.srcw.model.HijoLegitimo;
import co.gov.rnec.srcw.model.Rcm;
import co.gov.rnec.srcw.model.sgr.SgrUsuario;
import co.gov.rnec.srcw.utilities.NumDocValidations;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManager;

/**
 * Fachada para lo lógica de la entidad RCM hacia y desde la Base de Datos
 * SIRCANI
 *
 * @author Angel Andrés Rojas
 */
public class RcmJpaFacade implements Serializable {
    
    AuditoriaDAO auditoriaDao = new AuditoriaDAO();
    SgrUsuarioDao usuarioDao = new SgrUsuarioDao();
    
    private static final long ID_TABLA_RCM = Long.parseLong(PropertyGetter.getConfigProperty("ID_TABLA_RCM"));
    private static final long ID_COLUMNA_ESTADO_RCM = Long.parseLong(PropertyGetter.getConfigProperty("ID_COLUMNA_ESTADO_RCM"));
    

    /**
     * Obtiene el EntityManager de JPA para acceder a la base de datos
     *
     * @return EntityManager
     */
    public EntityManager getEntityManager() {
        return EnterpriseManagerFactorySRCWSingleton.getInstance().getEntityManager();
    }

    /**
     * Crea un registro RCM
     * <p>Modificaciones:</p>
     * <ul>
     *     <li>Al momento de guardar el rcm se llama al método enviarAuditoria</li>
     * </ul>
     *
     * @param rcm a crear
     */
    public void create(Rcm rcm) {
        if (rcm.getHijosLegitimos() == null) {
            rcm.setHijosLegitimos(new ArrayList<>());
        }
        EntityManager em = null;
        
        NumDocValidations n = new NumDocValidations(null);
        JpaGenericController<ClaseDoc> daoClaseDoc = new JpaGenericController<>(ClaseDoc.class);
        JpaGenericController<HijoLegitimo> daoHijoLegitimo = new JpaGenericController<>(HijoLegitimo.class);
        
        try {
            TipoEventoRCx tipoEventoRCx = rcm.getTipoEventoRCx();
            if (tipoEventoRCx != null) {
                JpaGenericController<TipoEventoRCx> dao = new JpaGenericController<>(TipoEventoRCx.class);
                tipoEventoRCx = dao.find(tipoEventoRCx.getCodTipoEventoRCx());
                rcm.setTipoEventoRCx(tipoEventoRCx);
            }
            Estados estadoProceso = rcm.getEstadoProceso();
            if (estadoProceso != null) {
                JpaGenericController<Estados> dao = new JpaGenericController<>(Estados.class);
                estadoProceso = dao.find(estadoProceso.getCodEstados());
                rcm.setEstadoProceso(estadoProceso);
            }
            
            ClaseDoc claseDocContrayente = rcm.getClaseDocContrayente();
            if (claseDocContrayente != null) {
                claseDocContrayente = daoClaseDoc.find(claseDocContrayente.getClaseDoc());
                rcm.setClaseDocContrayente(claseDocContrayente);
            }
            ClaseDoc claseDocDeclarante = rcm.getClaseDocDeclarante();
            if (claseDocDeclarante != null) {
                claseDocDeclarante = daoClaseDoc.find(claseDocDeclarante.getClaseDoc());
                rcm.setClaseDocDeclarante(claseDocDeclarante);
            }
            ClaseDoc claseDocDeLaContrayente = rcm.getClaseDocDeLaContrayente();
            if (claseDocDeLaContrayente != null) {
                claseDocDeLaContrayente = daoClaseDoc.find(claseDocDeLaContrayente.getClaseDoc());
                rcm.setClaseDocDeLaContrayente(claseDocDeLaContrayente);
            }
            ClaseMatrimonio claseMatrimonio = rcm.getClaseMatrimonio();
            if (claseMatrimonio != null) {
                JpaGenericController<ClaseMatrimonio> dao = new JpaGenericController<>(ClaseMatrimonio.class);
                claseMatrimonio = dao.find(claseMatrimonio.getCodClaseMatrimonio());
                rcm.setClaseMatrimonio(claseMatrimonio);
            }
            Depto deptoCelebracion = rcm.getDeptoCelebracion();
            if (deptoCelebracion != null) {
                JpaGenericController<Depto> dao = new JpaGenericController<>(Depto.class);
                deptoCelebracion = dao.find(deptoCelebracion.getCodDepto());
                rcm.setDeptoCelebracion(deptoCelebracion);
            }
            Mpio mpioCelebracion = rcm.getMpioCelebracion();
            if (mpioCelebracion != null) {
                JpaGenericController<Mpio> dao = new JpaGenericController<>(Mpio.class);
                mpioCelebracion = dao.find(mpioCelebracion.getCodMpio());
                rcm.setMpioCelebracion(mpioCelebracion);
            }
            Pais paisCelebracion = rcm.getPaisCelebracion();
            if (paisCelebracion != null) {
                JpaGenericController<Pais> dao = new JpaGenericController<>(Pais.class);
                paisCelebracion = dao.find(paisCelebracion.getCodPais());
                rcm.setPaisCelebracion(paisCelebracion);
            }
            TipoDeclaranteJuridico tipoDeclaranteJuridico = rcm.getTipoDeclaranteJuridico();
            if (tipoDeclaranteJuridico != null) {
                JpaGenericController<TipoDeclaranteJuridico> dao = new JpaGenericController<>(TipoDeclaranteJuridico.class);
                tipoDeclaranteJuridico = dao.find(tipoDeclaranteJuridico.getCodTipoDeclaranteJuridico());
                rcm.setTipoDeclaranteJuridico(tipoDeclaranteJuridico);
            }
            TipoDocAntecedente tipoDocAntecedente = rcm.getTipoDocAntecedente();
            if (tipoDocAntecedente != null) {
                JpaGenericController<TipoDocAntecedente> dao = new JpaGenericController<>(TipoDocAntecedente.class);
                tipoDocAntecedente = dao.find(tipoDocAntecedente.getCodTipoDocAntecedente());
                rcm.setTipoDocAntecedente(tipoDocAntecedente);
            }
            List<HijoLegitimo> attachedHijosLegitimos = new ArrayList<>();
            for (HijoLegitimo hijosLegitimosHijoLegitimoToAttach : rcm.getHijosLegitimos()) {
                if (hijosLegitimosHijoLegitimoToAttach.getId() != null) {
                    hijosLegitimosHijoLegitimoToAttach = daoHijoLegitimo.find(hijosLegitimosHijoLegitimoToAttach.getId());
                }
                attachedHijosLegitimos.add(hijosLegitimosHijoLegitimoToAttach);
            }
            rcm.setHijosLegitimos(attachedHijosLegitimos);
            
            em = getEntityManager();
            em.getTransaction().begin();
            em.persist(rcm);

           //Se envia registro para auditar
           enviarAuditoria(rcm);
           
            /*if (tipoEventoRCx != null) {
                tipoEventoRCx.getRcmList().add(rcm);
                tipoEventoRCx = em.merge(tipoEventoRCx);
            }
            if (estadoProceso != null) {
                estadoProceso.getRcmList().add(rcm);
                estadoProceso = em.merge(estadoProceso);
            }
            if (claseDocContrayente != null) {
                claseDocContrayente.getRcmList().add(rcm);
                claseDocContrayente = em.merge(claseDocContrayente);
            }
            if (claseDocDeclarante != null) {
                claseDocDeclarante.getRcmList().add(rcm);
                claseDocDeclarante = em.merge(claseDocDeclarante);
            }
            if (claseDocDeLaContrayente != null) {
                claseDocDeLaContrayente.getRcmList().add(rcm);
                claseDocDeLaContrayente = em.merge(claseDocDeLaContrayente);
            }
            if (claseMatrimonio != null) {
                claseMatrimonio.getRcmList().add(rcm);
                claseMatrimonio = em.merge(claseMatrimonio);
            }
            if (deptoCelebracion != null) {
                deptoCelebracion.getRcmList().add(rcm);
                deptoCelebracion = em.merge(deptoCelebracion);
            }
            if (mpioCelebracion != null) {
                mpioCelebracion.getRcmList().add(rcm);
                mpioCelebracion = em.merge(mpioCelebracion);
            }
            if (paisCelebracion != null) {
                paisCelebracion.getRcmList().add(rcm);
                paisCelebracion = em.merge(paisCelebracion);
            }
            if (tipoDeclaranteJuridico != null) {
                tipoDeclaranteJuridico.getRcmList().add(rcm);
                tipoDeclaranteJuridico = em.merge(tipoDeclaranteJuridico);
            }
            if (tipoDocAntecedente != null) {
                tipoDocAntecedente.getRcmList().add(rcm);
                tipoDocAntecedente = em.merge(tipoDocAntecedente);
            }*/
            for (HijoLegitimo hijosLegitimosHijoLegitimo : rcm.getHijosLegitimos()) {
                //Rcm oldRcmOfHijosLegitimosHijoLegitimo = hijosLegitimosHijoLegitimo.getRcm();
                hijosLegitimosHijoLegitimo.setRcm(rcm);
                hijosLegitimosHijoLegitimo = em.merge(hijosLegitimosHijoLegitimo);
                //El registro reemplazado no debe perder los hijos legitimos.
                /*if (oldRcmOfHijosLegitimosHijoLegitimo != null) {
                    oldRcmOfHijosLegitimosHijoLegitimo.getHijosLegitimos().remove(hijosLegitimosHijoLegitimo);
                    oldRcmOfHijosLegitimosHijoLegitimo = em.merge(oldRcmOfHijosLegitimosHijoLegitimo);
                }*/
            }

            //Contrayentes
            if (rcm.getClaseDocContrayente() != null && rcm.getClaseDocContrayente().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                rcm.setNumDocContrayente(n.completarNumDoc(rcm.getClaseDocContrayente().getClaseDoc(), rcm.getNumDocContrayente()));
            }
            if (rcm.getClaseDocDeLaContrayente() != null && rcm.getClaseDocDeLaContrayente().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                rcm.setNumDocDeLaContrayente(n.completarNumDoc(rcm.getClaseDocDeLaContrayente().getClaseDoc(), rcm.getNumDocDeLaContrayente()));
            }

            //Denunciante
            if (rcm.getClaseDocDeclarante() != null && rcm.getClaseDocDeclarante().getClaseDoc().trim().equalsIgnoreCase(PropertyGetter.getConfigProperty("TIPO_DOCUMENTO_CEDULA"))) {
                rcm.setNumDocDeclarante(n.completarNumDoc(rcm.getClaseDocDeclarante().getClaseDoc(), rcm.getNumDocDeclarante()));
            }

            em.getTransaction().commit();
        } finally {
            if (em != null) {
                em.close();
            }
            
            daoClaseDoc = null;
            daoHijoLegitimo = null;
            
            //Contrayentes
            rcm.setNumDocContrayente(n.restaurarNumDoc(rcm.getClaseDocContrayente() != null ? rcm.getClaseDocContrayente().getClaseDoc() : null,
                    rcm.getNumDocContrayente()));
            rcm.setNumDocDeLaContrayente(n.restaurarNumDoc(rcm.getClaseDocDeLaContrayente() != null ? rcm.getClaseDocDeLaContrayente().getClaseDoc() : null,
                    rcm.getNumDocDeLaContrayente()));

            //Denunciante
            rcm.setNumDocDeclarante(n.restaurarNumDoc(rcm.getClaseDocDeclarante() != null ? rcm.getClaseDocDeclarante().getClaseDoc() : null,
                    rcm.getNumDocDeclarante()));
        }
    }

    /**
     * Actualiza información en un registro RCM
     *<p>
     * HU-86
     * Modificación: Se agregan validaciones para 
     * creación y eliminación de hijos legítimos.
     * </p>
     * <p>Autor: Carlos Tafur - 2023/12/12.</p>
     * @param rcm a ser actualizado
     * @throws NonexistentEntityException
     * @throws Exception
     */
    public void edit(Rcm rcm) throws NonexistentEntityException, Exception {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            Rcm persistentRcm = em.find(Rcm.class, rcm.getIdRCM());
            TipoEventoRCx tipoEventoRCxOld = persistentRcm.getTipoEventoRCx();
            TipoEventoRCx tipoEventoRCxNew = rcm.getTipoEventoRCx();
            Estados estadoProcesoOld = persistentRcm.getEstadoProceso();
            Estados estadoProcesoNew = rcm.getEstadoProceso();
            ClaseDoc claseDocContrayenteOld = persistentRcm.getClaseDocContrayente();
            ClaseDoc claseDocContrayenteNew = rcm.getClaseDocContrayente();
            ClaseDoc claseDocDeclaranteOld = persistentRcm.getClaseDocDeclarante();
            ClaseDoc claseDocDeclaranteNew = rcm.getClaseDocDeclarante();
            ClaseDoc claseDocDeLaContrayenteOld = persistentRcm.getClaseDocDeLaContrayente();
            ClaseDoc claseDocDeLaContrayenteNew = rcm.getClaseDocDeLaContrayente();
            ClaseMatrimonio claseMatrimonioOld = persistentRcm.getClaseMatrimonio();
            ClaseMatrimonio claseMatrimonioNew = rcm.getClaseMatrimonio();
            TipoDeclaranteJuridico tipoDeclaranteJuridicoOld = persistentRcm.getTipoDeclaranteJuridico();
            TipoDeclaranteJuridico tipoDeclaranteJuridicoNew = rcm.getTipoDeclaranteJuridico();
            TipoDocAntecedente tipoDocAntecedenteOld = persistentRcm.getTipoDocAntecedente();
            TipoDocAntecedente tipoDocAntecedenteNew = rcm.getTipoDocAntecedente();
            List<HijoLegitimo> hijosLegitimosOld = persistentRcm.getHijosLegitimos();
            List<HijoLegitimo> hijosLegitimosNew = rcm.getHijosLegitimos();
            //HU-86 Comienzo.
            List<HijoLegitimo> hijosLegitimosOriginales = new ArrayList<>(persistentRcm.getHijosLegitimos());
            //HU-86 Fin.
            if (tipoEventoRCxNew != null) {
                tipoEventoRCxNew = em.getReference(tipoEventoRCxNew.getClass(), tipoEventoRCxNew.getCodTipoEventoRCx());
                rcm.setTipoEventoRCx(tipoEventoRCxNew);
            }
            if (estadoProcesoNew != null) {
                estadoProcesoNew = em.getReference(estadoProcesoNew.getClass(), estadoProcesoNew.getCodEstados());
                rcm.setEstadoProceso(estadoProcesoNew);
            }
            if (claseDocContrayenteNew != null) {
                claseDocContrayenteNew = em.getReference(claseDocContrayenteNew.getClass(), claseDocContrayenteNew.getClaseDoc());
                rcm.setClaseDocContrayente(claseDocContrayenteNew);
            }
            if (claseDocDeclaranteNew != null) {
                claseDocDeclaranteNew = em.getReference(claseDocDeclaranteNew.getClass(), claseDocDeclaranteNew.getClaseDoc());
                rcm.setClaseDocDeclarante(claseDocDeclaranteNew);
            }
            if (claseDocDeLaContrayenteNew != null) {
                claseDocDeLaContrayenteNew = em.getReference(claseDocDeLaContrayenteNew.getClass(), claseDocDeLaContrayenteNew.getClaseDoc());
                rcm.setClaseDocDeLaContrayente(claseDocDeLaContrayenteNew);
            }
            if (claseMatrimonioNew != null) {
                claseMatrimonioNew = em.getReference(claseMatrimonioNew.getClass(), claseMatrimonioNew.getCodClaseMatrimonio());
                rcm.setClaseMatrimonio(claseMatrimonioNew);
            }
  
            if (tipoDeclaranteJuridicoNew != null) {
                tipoDeclaranteJuridicoNew = em.getReference(tipoDeclaranteJuridicoNew.getClass(), tipoDeclaranteJuridicoNew.getCodTipoDeclaranteJuridico());
                rcm.setTipoDeclaranteJuridico(tipoDeclaranteJuridicoNew);
            }
            if (tipoDocAntecedenteNew != null) {
                tipoDocAntecedenteNew = em.getReference(tipoDocAntecedenteNew.getClass(), tipoDocAntecedenteNew.getCodTipoDocAntecedente());
                rcm.setTipoDocAntecedente(tipoDocAntecedenteNew);
            }
            List<HijoLegitimo> attachedHijosLegitimosNew = new ArrayList<HijoLegitimo>();
            //HU-86 Comienzo - Se agrega condicional para controlar cuando se agrega un nuevo hijo legitimo.
            for (HijoLegitimo hijosLegitimosNewHijoLegitimoToAttach : hijosLegitimosNew) {
                if (hijosLegitimosNewHijoLegitimoToAttach.getId() == null) {
                    JpaGenericController<HijoLegitimo> hijoFacade = new JpaGenericController<>(HijoLegitimo.class);
                    hijosLegitimosNewHijoLegitimoToAttach.setRcm(rcm);
                    hijoFacade.create(hijosLegitimosNewHijoLegitimoToAttach);
                } else {
                    //HU-86 Fin.
                    hijosLegitimosNewHijoLegitimoToAttach = em.getReference(hijosLegitimosNewHijoLegitimoToAttach.getClass(), hijosLegitimosNewHijoLegitimoToAttach.getId());
                    attachedHijosLegitimosNew.add(hijosLegitimosNewHijoLegitimoToAttach);
                    //HU-86 Comienzo.
                }
            }
            //HU-86 Fin.
            
            hijosLegitimosNew = attachedHijosLegitimosNew;
            rcm.setHijosLegitimos(hijosLegitimosNew);
            rcm = em.merge(rcm);
            if (tipoEventoRCxOld != null && !tipoEventoRCxOld.equals(tipoEventoRCxNew)) {
                tipoEventoRCxOld.getRcmList().remove(rcm);
                tipoEventoRCxOld = em.merge(tipoEventoRCxOld);
            }
            if (tipoEventoRCxNew != null && !tipoEventoRCxNew.equals(tipoEventoRCxOld)) {
                tipoEventoRCxNew.getRcmList().add(rcm);
                tipoEventoRCxNew = em.merge(tipoEventoRCxNew);
            }
            if (estadoProcesoOld != null && !estadoProcesoOld.equals(estadoProcesoNew)) {
                estadoProcesoOld.getRcmList().remove(rcm);
                estadoProcesoOld = em.merge(estadoProcesoOld);
            }
            if (estadoProcesoNew != null && !estadoProcesoNew.equals(estadoProcesoOld)) {
                estadoProcesoNew.getRcmList().add(rcm);
                estadoProcesoNew = em.merge(estadoProcesoNew);
            }
            if (claseDocContrayenteOld != null && !claseDocContrayenteOld.equals(claseDocContrayenteNew)) {
                claseDocContrayenteOld.getRcmList().remove(rcm);
                claseDocContrayenteOld = em.merge(claseDocContrayenteOld);
            }
            if (claseDocContrayenteNew != null && !claseDocContrayenteNew.equals(claseDocContrayenteOld)) {
                claseDocContrayenteNew.getRcmList().add(rcm);
                claseDocContrayenteNew = em.merge(claseDocContrayenteNew);
            }
            if (claseDocDeclaranteOld != null && !claseDocDeclaranteOld.equals(claseDocDeclaranteNew)) {
                claseDocDeclaranteOld.getRcmList().remove(rcm);
                claseDocDeclaranteOld = em.merge(claseDocDeclaranteOld);
            }
            if (claseDocDeclaranteNew != null && !claseDocDeclaranteNew.equals(claseDocDeclaranteOld)) {
                claseDocDeclaranteNew.getRcmList().add(rcm);
                claseDocDeclaranteNew = em.merge(claseDocDeclaranteNew);
            }
            if (claseDocDeLaContrayenteOld != null && !claseDocDeLaContrayenteOld.equals(claseDocDeLaContrayenteNew)) {
                claseDocDeLaContrayenteOld.getRcmList().remove(rcm);
                claseDocDeLaContrayenteOld = em.merge(claseDocDeLaContrayenteOld);
            }
            if (claseDocDeLaContrayenteNew != null && !claseDocDeLaContrayenteNew.equals(claseDocDeLaContrayenteOld)) {
                claseDocDeLaContrayenteNew.getRcmList().add(rcm);
                claseDocDeLaContrayenteNew = em.merge(claseDocDeLaContrayenteNew);
            }
            if (claseMatrimonioOld != null && !claseMatrimonioOld.equals(claseMatrimonioNew)) {
                claseMatrimonioOld.getRcmList().remove(rcm);
                claseMatrimonioOld = em.merge(claseMatrimonioOld);
            }
            if (claseMatrimonioNew != null && !claseMatrimonioNew.equals(claseMatrimonioOld)) {
                claseMatrimonioNew.getRcmList().add(rcm);
                claseMatrimonioNew = em.merge(claseMatrimonioNew);
            }
             Depto deptoCelebracion = rcm.getDeptoCelebracion();
            if (deptoCelebracion != null) {
                JpaGenericController<Depto> dao = new JpaGenericController<>(Depto.class);
                deptoCelebracion = dao.find(deptoCelebracion.getCodDepto());
                rcm.setDeptoCelebracion(deptoCelebracion);
            }
            Mpio mpioCelebracion = rcm.getMpioCelebracion();
            if (mpioCelebracion != null) {
                JpaGenericController<Mpio> dao = new JpaGenericController<>(Mpio.class);
                mpioCelebracion = dao.find(mpioCelebracion.getCodMpio());
                rcm.setMpioCelebracion(mpioCelebracion);
            }
            Pais paisCelebracion = rcm.getPaisCelebracion();
            if (paisCelebracion != null) {
                JpaGenericController<Pais> dao = new JpaGenericController<>(Pais.class);
                paisCelebracion = dao.find(paisCelebracion.getCodPais());
                rcm.setPaisCelebracion(paisCelebracion);
            }
            if (tipoDeclaranteJuridicoOld != null && !tipoDeclaranteJuridicoOld.equals(tipoDeclaranteJuridicoNew)) {
                tipoDeclaranteJuridicoOld.getRcmList().remove(rcm);
                tipoDeclaranteJuridicoOld = em.merge(tipoDeclaranteJuridicoOld);
            }
            if (tipoDeclaranteJuridicoNew != null && !tipoDeclaranteJuridicoNew.equals(tipoDeclaranteJuridicoOld)) {
                tipoDeclaranteJuridicoNew.getRcmList().add(rcm);
                tipoDeclaranteJuridicoNew = em.merge(tipoDeclaranteJuridicoNew);
            }
            if (tipoDocAntecedenteOld != null && !tipoDocAntecedenteOld.equals(tipoDocAntecedenteNew)) {
                tipoDocAntecedenteOld.getRcmList().remove(rcm);
                tipoDocAntecedenteOld = em.merge(tipoDocAntecedenteOld);
            }
            if (tipoDocAntecedenteNew != null && !tipoDocAntecedenteNew.equals(tipoDocAntecedenteOld)) {
                tipoDocAntecedenteNew.getRcmList().add(rcm);
                tipoDocAntecedenteNew = em.merge(tipoDocAntecedenteNew);
            }
            //HU-86 Comienzo - Se cambia lista para la eliminación de hijos al RCM a persistir.
            for (HijoLegitimo hijosLegitimosOldHijoLegitimo : hijosLegitimosOriginales) {
           //HU-86 Fin.
                if (!hijosLegitimosNew.contains(hijosLegitimosOldHijoLegitimo)) {
                    hijosLegitimosOldHijoLegitimo.setRcm(null);
                    hijosLegitimosOldHijoLegitimo = em.merge(hijosLegitimosOldHijoLegitimo);
                }
            }
            for (HijoLegitimo hijosLegitimosNewHijoLegitimo : hijosLegitimosNew) {
                if (!hijosLegitimosOld.contains(hijosLegitimosNewHijoLegitimo)) {
                    Rcm oldRcmOfHijosLegitimosNewHijoLegitimo = hijosLegitimosNewHijoLegitimo.getRcm();
                    hijosLegitimosNewHijoLegitimo.setRcm(rcm);
                    hijosLegitimosNewHijoLegitimo = em.merge(hijosLegitimosNewHijoLegitimo);
                    if (oldRcmOfHijosLegitimosNewHijoLegitimo != null && !oldRcmOfHijosLegitimosNewHijoLegitimo.equals(rcm)) {
                        oldRcmOfHijosLegitimosNewHijoLegitimo.getHijosLegitimos().remove(hijosLegitimosNewHijoLegitimo);
                        oldRcmOfHijosLegitimosNewHijoLegitimo = em.merge(oldRcmOfHijosLegitimosNewHijoLegitimo);
                    }
                }
            }
            em.getTransaction().commit();
        } catch (Exception ex) {
            String msg = ex.getLocalizedMessage();
            if (msg == null || msg.length() == 0) {
                Integer id = rcm.getIdRCM();
                if (findRcm(id) == null) {
                    throw new NonexistentEntityException("The rcm with id " + id + " no longer exists.");
                }
            }
            throw ex;
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    /**
     * Elimina un registro RCM
     *
     * @param id del registro RCM a eliminar
     * @throws NonexistentEntityException
     */
    public void destroy(Integer id) throws NonexistentEntityException {
        EntityManager em = null;
        try {
            em = getEntityManager();
            em.getTransaction().begin();
            Rcm rcm;
            try {
                rcm = em.getReference(Rcm.class, id);
                rcm.getIdRCM();
            } catch (EntityNotFoundException enfe) {
                throw new NonexistentEntityException("The rcm with id " + id + " no longer exists.", enfe);
            }
            TipoEventoRCx tipoEventoRCx = rcm.getTipoEventoRCx();
            if (tipoEventoRCx != null) {
                tipoEventoRCx.getRcmList().remove(rcm);
                tipoEventoRCx = em.merge(tipoEventoRCx);
            }
            Estados estadoProceso = rcm.getEstadoProceso();
            if (estadoProceso != null) {
                estadoProceso.getRcmList().remove(rcm);
                estadoProceso = em.merge(estadoProceso);
            }
            ClaseDoc claseDocContrayente = rcm.getClaseDocContrayente();
            if (claseDocContrayente != null) {
                claseDocContrayente.getRcmList().remove(rcm);
                claseDocContrayente = em.merge(claseDocContrayente);
            }
            ClaseDoc claseDocDeclarante = rcm.getClaseDocDeclarante();
            if (claseDocDeclarante != null) {
                claseDocDeclarante.getRcmList().remove(rcm);
                claseDocDeclarante = em.merge(claseDocDeclarante);
            }
            ClaseDoc claseDocDeLaContrayente = rcm.getClaseDocDeLaContrayente();
            if (claseDocDeLaContrayente != null) {
                claseDocDeLaContrayente.getRcmList().remove(rcm);
                claseDocDeLaContrayente = em.merge(claseDocDeLaContrayente);
            }
            ClaseMatrimonio claseMatrimonio = rcm.getClaseMatrimonio();
            if (claseMatrimonio != null) {
                claseMatrimonio.getRcmList().remove(rcm);
                claseMatrimonio = em.merge(claseMatrimonio);
            }
            Depto deptoCelebracion = rcm.getDeptoCelebracion();
            if (deptoCelebracion != null) {
                deptoCelebracion.getRcmList().remove(rcm);
                deptoCelebracion = em.merge(deptoCelebracion);
            }
            Mpio mpioCelebracion = rcm.getMpioCelebracion();
            if (mpioCelebracion != null) {
                mpioCelebracion.getRcmList().remove(rcm);
                mpioCelebracion = em.merge(mpioCelebracion);
            }
            Pais paisCelebracion = rcm.getPaisCelebracion();
            if (paisCelebracion != null) {
                paisCelebracion.getRcmList().remove(rcm);
                paisCelebracion = em.merge(paisCelebracion);
            }
            TipoDeclaranteJuridico tipoDeclaranteJuridico = rcm.getTipoDeclaranteJuridico();
            if (tipoDeclaranteJuridico != null) {
                tipoDeclaranteJuridico.getRcmList().remove(rcm);
                tipoDeclaranteJuridico = em.merge(tipoDeclaranteJuridico);
            }
            TipoDocAntecedente tipoDocAntecedente = rcm.getTipoDocAntecedente();
            if (tipoDocAntecedente != null) {
                tipoDocAntecedente.getRcmList().remove(rcm);
                tipoDocAntecedente = em.merge(tipoDocAntecedente);
            }
            List<HijoLegitimo> hijosLegitimos = rcm.getHijosLegitimos();
            for (HijoLegitimo hijosLegitimosHijoLegitimo : hijosLegitimos) {
                hijosLegitimosHijoLegitimo.setRcm(null);
                hijosLegitimosHijoLegitimo = em.merge(hijosLegitimosHijoLegitimo);
            }
            em.remove(rcm);
            em.getTransaction().commit();
        } finally {
            if (em != null) {
                em.close();
            }
        }
    }

    /**
     * Obtiene todos los objetos RCM en la base de datos
     *
     * @return Listado de RCM encontrados
     */
    public List<Rcm> findRcmEntities() {
        return findRcmEntities(true, -1, -1);
    }

    /**
     * Obtiene un subconjunto de objetos RCM en la base de datos
     *
     * @param maxResults Tope máximo de registros
     * @param firstResult Desde este numero de registros
     * @return Listado de RCM encontrados
     */
    public List<Rcm> findRcmEntities(int maxResults, int firstResult) {
        return findRcmEntities(false, maxResults, firstResult);
    }

    /**
     * Obtiene un subconjunto de objetos RCM en la base de datos
     *
     * @param all Verdadero para obtener todos los registros sin filtro, falso
     * para consultar por el máximo y mínimo de los siguientes parámetros
     * @param maxResults Tope máximo de registros
     * @param firstResult Desde este numero de registros
     * @return Listado de RCM encontrados
     */
    private List<Rcm> findRcmEntities(boolean all, int maxResults, int firstResult) {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            cq.select(cq.from(Rcm.class));
            Query q = em.createQuery(cq);
            if (!all) {
                q.setMaxResults(maxResults);
                q.setFirstResult(firstResult);
            }
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Busca un RCM dado un identificador
     *
     * @param id Identificador a buscar
     * @return RCM encontrado
     */
    public Rcm findRcm(Integer id) {
        EntityManager em = getEntityManager();
        try {
            return em.find(Rcm.class, id);
        } finally {
            em.close();
        }
    }

    /**
     * Cuenta el total de registros
     *
     * @return El total de registros
     */
    public int getRcmCount() {
        EntityManager em = getEntityManager();
        try {
            CriteriaQuery cq = em.getCriteriaBuilder().createQuery();
            Root<Rcm> rt = cq.from(Rcm.class);
            cq.select(em.getCriteriaBuilder().count(rt));
            Query q = em.createQuery(cq);
            return ((Long) q.getSingleResult()).intValue();
        } finally {
            em.close();
        }
    }
    
    /**
     * crea el registro de auditoria para la creacion de un RCM
     * @param rcm objeto al cual se realizará la auditoria
     */
    public void enviarAuditoria(Rcm rcm) {
        SgrUsuario u = usuarioDao.buscarUsuario(rcm.getUsuario());
        Auditoria a = new Auditoria();
        a.setFechaCambio(new Date());
        a.setIdUsuario(u);
        a.setIdTabla(new AudTabla(ID_TABLA_RCM));
        a.setIdColumna(new AudColumna(ID_COLUMNA_ESTADO_RCM));
        a.setValorAnterior(null);
        a.setValorNuevo(rcm.getEstadoProceso().getCodEstados());
        a.setIdRegistroModificado(rcm.getIdRCM().longValue());

        try {
            auditoriaDao.create(a);
        } catch (Exception ex) {
            Logger.getLogger(Audit.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

}
