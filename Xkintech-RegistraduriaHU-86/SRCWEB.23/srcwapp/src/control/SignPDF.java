package control;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.Font.FontFamily;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.PdfSignatureAppearance;
import com.itextpdf.text.pdf.PdfStamper;
import com.itextpdf.text.pdf.security.BouncyCastleDigest;
import com.itextpdf.text.pdf.security.CertificateUtil;
import com.itextpdf.text.pdf.security.CrlClient;
import com.itextpdf.text.pdf.security.CrlClientOnline;
import com.itextpdf.text.pdf.security.DigestAlgorithms;
import com.itextpdf.text.pdf.security.ExternalDigest;
import com.itextpdf.text.pdf.security.ExternalSignature;
import com.itextpdf.text.pdf.security.MakeSignature;
import com.itextpdf.text.pdf.security.MakeSignature.CryptoStandard;
import com.itextpdf.text.pdf.security.OcspClient;
import com.itextpdf.text.pdf.security.OcspClientBouncyCastle;
import com.itextpdf.text.pdf.security.PrivateKeySignature;
import com.itextpdf.text.pdf.security.TSAClient;
import com.itextpdf.text.pdf.security.TSAClientBouncyCastle;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Security;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateExpiredException;
import java.security.cert.CertificateFactory;
import java.security.cert.CertificateNotYetValidException;
import java.security.cert.X509CRL;
import java.security.cert.X509Certificate;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import sun.security.mscapi.SunMSCAPI;

/**
 * Gestionar los procesos principales de la aplicación SRCWApp
 * 
 * <p>Modificación: se adiciona impresión en log de las excepciones capturadas.</p>
 * <<p>Leonardo Reyes - 2021-04-27.</p>
 * 
 * @author Leonardo Herrera Rojas - 15-08-2017
 */
public class SignPDF {

    private static final Logger LOG = Logger.getLogger(SignPDF.class.getName());

    public static String mensaje;

    public static Enumeration<String> getAlias() throws KeyStoreException, IOException, NoSuchAlgorithmException, CertificateException {
        BouncyCastleProvider providerBC = new BouncyCastleProvider();
        Security.addProvider(providerBC);
        SunMSCAPI providerMSCAPI = new SunMSCAPI();
        Security.addProvider(providerMSCAPI);

        KeyStore ks = KeyStore.getInstance("Windows-MY");
        ks.load(null, null);

        return ks.aliases();
    }

    public static boolean prepareSing(String alias, String origen, String destino, HashMap metadata,
            String reason, String location) throws IOException, KeyStoreException,
            NoSuchAlgorithmException, UnrecoverableKeyException, CertificateException, GeneralSecurityException, DocumentException {
        mensaje = "";
        BouncyCastleProvider providerBC = new BouncyCastleProvider();
        Security.addProvider(providerBC);
        SunMSCAPI providerMSCAPI = new SunMSCAPI();
        Security.addProvider(providerMSCAPI);

        KeyStore ks = KeyStore.getInstance("Windows-MY");
        //KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(null, null);

        PrivateKey pk = (PrivateKey) ks.getKey(alias, null);

        Certificate[] chain = ks.getCertificateChain(alias);

        //Se verifica si el certificado es valido.
        try {
            for (Certificate c : chain) {
                ((X509Certificate) c).checkValidity();
            }
        } catch (CertificateExpiredException | CertificateNotYetValidException c) {
            mensaje = "El certificado seleccionado no es válido";
            LOG.log(Level.SEVERE, "", c);
            return false;
        }

        /*
        //Verificar OCSP
        boolean estaVigente = false; 
        
        try {
            Security.setProperty("ocsp.enable", "true");
            RevocationStatus r = sun.security.provider.certpath.OCSP.check((X509Certificate) chain[0], (X509Certificate) chain[1]);

            estaVigente = r.getCertStatus().equals(RevocationStatus.CertStatus.GOOD);
        } catch (IOException | CertPathValidatorException ex) {
            mensaje = "Se presentó una falla técnica en la verificación del Certificado Digital frente a listas de vigencias. Por favor contacte al administrador del Sistema de Registro Civil WEB";
            return false;
        }

        if (!estaVigente) {
            mensaje = "El Certificado digital selecionado para firmar el registro no se encuentra vigente. \nPor favor contacte al administrador del Sistema de Registro Civil WEB";
            return false;
        }
         */
        CertificateFactory certificatefactory = CertificateFactory.getInstance("X.509");
        X509CRL crl;

        OcspClient ocspClient = new OcspClientBouncyCastle();
        TSAClient tsaClient = null;

        for (Certificate chain1 : chain) {
            X509Certificate cert = (X509Certificate) chain1;
            String tsaUrl = CertificateUtil.getTSAURL(cert);

            if (tsaUrl != null) {
                tsaClient = new TSAClientBouncyCastle(tsaUrl);
                break;
            }

        }

        Boolean validado = false;
        for (Certificate chain1 : chain) {
            X509Certificate cert = (X509Certificate) chain1;
            String crlUrl = CertificateUtil.getCRLURL(cert);

            if (crlUrl != null && !crlUrl.isEmpty()) {
                crl = (X509CRL) certificatefactory.generateCRL(new URL(crlUrl).openStream());
                //System.out.println("CRL valid until: " + crl.getNextUpdate());

                if (crl.isRevoked(chain[0])) {
                    mensaje = "El Certificado digital seleccionado para firmar el registro se encuentra revocado. \nPor favor contacte al administrador del Sistema de Registro Civil WEB";
                    return false;
                }
                validado = true;
            }
        }

        if (!validado) {
            mensaje = "No fue posible validar el estado revcado del certificado seleccionado. \nPor favor contacte al administrador del Sistema de Registro Civil WEB";
            return false;
        }

        List<CrlClient> crlList = new ArrayList<CrlClient>();
        crlList.add(new CrlClientOnline(chain));

        //SignWithToken app = new SignWithToken();
        //app.sign(SRC, DEST, chain, pk, DigestAlgorithms.SHA256,
        sign(origen, destino, metadata, chain, pk, DigestAlgorithms.SHA256,
                providerMSCAPI.getName(), CryptoStandard.CMS, reason, location,
                crlList, ocspClient, tsaClient, 0, alias);

        return true;
    }

    private static void sign(String src, String dest, HashMap metadata, Certificate[] chain, PrivateKey pk,
            String digestAlgorithm, String provider, CryptoStandard subfilter,
            String reason, String location, Collection<CrlClient> crlList,
            OcspClient ocspClient, TSAClient tsaClient, int estimatedSize, String alias)
            throws GeneralSecurityException, IOException, DocumentException {
        // Creating the reader and the stamper
        PdfReader reader = new PdfReader(src);
        FileOutputStream os = new FileOutputStream(dest);
        PdfStamper stamper = PdfStamper.createSignature(reader, os, '\0');

        // Creating the appearance
        PdfSignatureAppearance appearance = stamper.getSignatureAppearance();
        //DateFormat df = new SimpleDateFormat("yyyy.MM.dd HH:mm:ss z");
        //String fechaFormateada = df.format(new Date());
        //Font font =  new Font(FontFamily.HELVETICA, 8, Font.BOLD, new BaseColor(0, 0, 0));
        //appearance.setLayer2Font(font);
        //appearance.setLayer2Text(reason);
        //appearance.setVisibleSignature(new Rectangle(10, 920, 220, 1000), 1, null);
        //appearance.setVisibleSignature(new Rectangle(550, 50, 610, 500), 1, null);

        //Agregar Metadata al PDF
        //if (metadata == null) {
        HashMap info = reader.getInfo();
        //    info.putAll(metadata);
        stamper.setMoreInfo(info);
        //}

        // Creating the signature
        ExternalSignature pks = new PrivateKeySignature(pk, digestAlgorithm, provider);
        ExternalDigest digest = new BouncyCastleDigest();
        MakeSignature.signDetached(appearance, digest, pks, chain, crlList, ocspClient, tsaClient, estimatedSize, subfilter);
    }
}
