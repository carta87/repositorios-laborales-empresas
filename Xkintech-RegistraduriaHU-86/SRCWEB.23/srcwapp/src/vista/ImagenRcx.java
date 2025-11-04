/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package vista;

import com.Futronic.ScanApiHelper.Scanner;
import control.Proceso;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.awt.image.DataBuffer;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.Icon;
import javax.swing.JOptionPane;

import com.WacomGSS.STU.*;
import com.WacomGSS.STU.Protocol.*;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import static com.itextpdf.text.pdf.PdfFileSpecification.url;
import com.itextpdf.text.pdf.PdfWriter;
import config.PropertyGetter;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Frame;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import org.bytedeco.javacpp.opencv_core;
import org.bytedeco.javacpp.opencv_core.IplImage;
import org.bytedeco.javacv.CanvasFrame;
import org.bytedeco.javacv.FrameGrabber;
import org.bytedeco.javacv.OpenCVFrameConverter;
import org.bytedeco.javacv.OpenCVFrameGrabber;
import static org.bytedeco.javacpp.opencv_imgcodecs.cvSaveImage;

/**
 *
 * <p>
 * Modificacion<p>
 * <p>
 * Se añaden las constantes
 * {@link #TIPO_PERFIL_FUNCIONARIOS TIPO_PERFIL_FUNCIONARIOS}, y
 * {@link #TIPO_PERFIL_CLINICAS_HOSPITALES TIPO_PERFIL_CLINICAS_HOSPITALES}
 * </p>
 * <p>
 * Jose Polo - 31/10/2018</p>
 *
 * @author LEONARDO HERRERA
 */
public class ImagenRcx extends javax.swing.JFrame {

    Proceso proceso;

    String tipoRcx;
    String idRcx;
    String tipoAntecedente;
    String descAntecedente;
    String estadoAntecedente;

    List<Registro> listaImplicados = new ArrayList<>();
    private Registro implicadoActual;

    private Scanner fingerScan;
    private byte[] huellaImagenByteDer;
    private byte[] huellaImagenByteIzq;
    private byte[] huellaImagenBytePlantar;
    private byte[] firmaImagenByte;

    private MyIcon fingerPrintImageDer;
    private MyIcon fingerPrintImageIzq;
    private BufferedImage imagenHuellaDer;
    private BufferedImage imagenHuellaIzq;

    private boolean firmaCapturada = false;
    private BufferedImage imagenFirma;

    volatile boolean ejecutar = true;
    long initialTime;
    long finalTime;
    Thread webcam;
    ActivarCamImp activarcamImp;
    ActivarCamAnt activarcamAnt;
    int cantImagen = 0;
    String imgAntecedente;
    CanvasFrame canvas;

    JLabel jlabelMin1 = new javax.swing.JLabel();
    JLabel jlabelMin2 = new javax.swing.JLabel();
    JLabel jlabelMin3 = new javax.swing.JLabel();
    JLabel jlabelMin4 = new javax.swing.JLabel();
    JLabel jlabelMin5 = new javax.swing.JLabel();
    JLabel jlabelMin6 = new javax.swing.JLabel();
    JLabel jlabelMin7 = new javax.swing.JLabel();
    JLabel jlabelMin8 = new javax.swing.JLabel();
    JLabel jlabelMin9 = new javax.swing.JLabel();
    JLabel jlabelMin10 = new javax.swing.JLabel();

    List<String> imagenesTransmitir = new ArrayList<>();

    Boolean cambiarImplicado = false;

    /**
     * Codigo del rol SRCWApp | Funcionarios en la tabla
     * SIRCANI.SGR_ROLES_SISTEMA
     */
    private static final String TIPO_PERFIL_FUNCIONARIOS = PropertyGetter.getConfigProperty("TIPO_PERFIL_FUNCIONARIOS");
    /**
     * Codigo del rol SRCWApp | Clinicas Hospitales en la tabla
     * SIRCANI.SGR_ROLES_SISTEMA
     */
    private static final String TIPO_PERFIL_CLINICAS_HOSPITALES = PropertyGetter.getConfigProperty("TIPO_PERFIL_CLINICAS_HOSPITALES");

    /**
     * Creates new form ImagenRcx
     */
    public ImagenRcx() {
        initComponents();
    }

    /**
     * Inicializar variables de la forma
     *
     * Modificado: Cargar la información en el formulario de los documentos
     * antecedentes vinculados desde la app y desde la web
     * 
     * Leonardo Herrera Rojas - 22-08-2019
     *
     * Modificado: inicializar la lista desplegable con las opciones de tipo de
     * dudo durante la captura de la huella
     *
     * Leonardo Herrera Rojas - 29-08-2019
     *
     */
    public final void inicio() {
        this.setLocationRelativeTo(null);
        this.getContentPane().setBackground(Color.WHITE);
        lbUsuario.setText(proceso.getUsuario().getNombre());
        lbOficina.setText(proceso.getUsuario().getDescOficina() + " - " + proceso.getUsuario().getCodOficina());
        lbTipoGrupo.setText(proceso.getUsuario().getGrupo());

        tfEstadoAnt.setEditable(false);
        tfEstadoImp.setEditable(false);
        
        tfMensajeAnt.setEditable(false);
        tfMensajeAnt.setVisible(false);
      
        tfDocAntecedente.setEditable(false);
        try {
            fingerScan = new Scanner();
            fingerPrintImageDer = new MyIcon();
            fingerPrintImageIzq = new MyIcon();
            FingerImageDer.setIcon(fingerPrintImageDer);
            FingerImageIzq.setIcon(fingerPrintImageIzq);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "No fue posible cargar la librería del lector de huellas. " + e.getMessage(), "SRCWApp", JOptionPane.ERROR_MESSAGE);
        }

        pbCapturarPlantar.setEnabled(false);
        cmbImplicado.removeAllItems();
        tfDifHuellaDer.setEditable(false);
        tfDifHuellaIzq.setEditable(false);
        tfDifFirma.setEditable(false);
        tfDifPlantar.setEditable(false);
        tfDifPlantar.setEditable(false);

        pbCapturarAnt.setEnabled(false);
        pbCancelarAnt.setEnabled(false);
        pbTransmitirAnt.setEnabled(false);
        pbIncluir.setEnabled(false);

        tfDocAntecedente.setText(descAntecedente);
        
        tfMensajeAnt.setVisible(false);
        LblIcon.setVisible(false);
        tfMensajeAnt.setSize(400, 120);
        String[] textoEstado =  estadoAntecedente.split(";");
        if (textoEstado.length > 1) {
            if (!textoEstado[0].trim().isEmpty()) {
                tfMensajeAnt.setText(textoEstado[0]);
                tfMensajeAnt.setVisible(true);
                tfMensajeAnt.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                tfMensajeAnt.setMargin(new Insets(8, 8, 2, 2));
                LblIcon.setVisible(true);
            }
            tfEstadoAnt.setText(textoEstado[1]);
        } else {
            tfEstadoAnt.setText(textoEstado[0]);
        }
        
        
        cmbTipoDedo1.removeAllItems();
        cmbTipoDedo1.addItem("Anular");
        cmbTipoDedo1.addItem("Indice");
        cmbTipoDedo1.addItem("Medio");
        cmbTipoDedo1.addItem("Meñique");
        cmbTipoDedo1.addItem("Pulgar");
        cmbTipoDedo2.removeAllItems();
        cmbTipoDedo2.addItem("Anular");
        cmbTipoDedo2.addItem("Indice");
        cmbTipoDedo2.addItem("Medio");
        cmbTipoDedo2.addItem("Meñique");
        cmbTipoDedo2.addItem("Pulgar");
        cmbTipoDedo1.setSelectedIndex(1);
        cmbTipoDedo2.setSelectedIndex(1);

        if (proceso.wsCunsultarImplicadosRcx(tipoRcx, idRcx)) {
            String[] listaFilas = proceso.getMensaje().split("=");
            for (int i = 0; i < listaFilas.length; i++) {
                Registro registro = new Registro();
                String[] campos = listaFilas[i].split("\\+");
                registro.setImplicado(campos[0]);
                registro.setClaseDoc(campos[1]);
                registro.setNumDoc(campos[2]);
                registro.setNombre1(campos[3]);
                registro.setNombre2(campos[4]);
                registro.setApellido1(campos[5]);
                registro.setApellido2(campos[6]);
                registro.setEstado(campos[7]);
                if (campos[0].equals("FR")) {
                    registro.setDomicilio(campos[8]);
                }
                listaImplicados.add(registro);
                switch (campos[0]) {
                    case "DE":
                        cmbImplicado.addItem("DENUNCIANTE");
                        break;
                    case "T1":
                        cmbImplicado.addItem("TESTIGO 1");
                        break;
                    case "T2":
                        cmbImplicado.addItem("TESTIGO 2");
                        break;
                    case "EP":
                        cmbImplicado.addItem("PADRE");
                        break;
                    case "EI":
                        cmbImplicado.addItem("INSCRITO");
                        break;
                    case "FR":
                        cmbImplicado.addItem("FIRMA A RUEGO");
                        break;
                }

            }

        } else {
            JOptionPane.showMessageDialog(null, proceso.getMensaje(), "SRCWApp", JOptionPane.ERROR_MESSAGE);
        }

    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     *
     * Modificado: modificar los nombres de las pestañas índice derecho e índice
     * izquierdo por los definidos en el requerimiento
     * 
     * Leonardo Herrera Rojas - 29-08-2019
     * 
     * Modificado: incluir en las pestañas huellas izquierda y huella derecha
     * los campos mano y tipo de dedo junto con las etiquetas correspondientes a
     * cada campo
     * 
     * Leonardo Herrera Rojas - 30-08-2019
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        lbUsuario = new javax.swing.JLabel();
        lbOficina = new javax.swing.JLabel();
        lbTipoGrupo = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        cmbImplicado = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        tfEstadoImp = new javax.swing.JTextField();
        jTabbedPane2 = new javax.swing.JTabbedPane();
        jPanel4 = new javax.swing.JPanel();
        pbCapturarHuellaDer = new javax.swing.JButton();
        FingerImageDer = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        jRB1 = new javax.swing.JRadioButton();
        jRB2 = new javax.swing.JRadioButton();
        jLabel11 = new javax.swing.JLabel();
        cbDifHuellaDer = new javax.swing.JCheckBox();
        tfDifHuellaDer = new javax.swing.JTextField();
        jLabel18 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        jLabel16 = new javax.swing.JLabel();
        cmbTipoDedo1 = new javax.swing.JComboBox<>();
        jPanel5 = new javax.swing.JPanel();
        pbCapturarFirma = new javax.swing.JButton();
        imagePanel =  new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            public void paintComponent(Graphics gfx) {
                super.paintComponent(gfx);
                if (imagenFirma != null) {
                    double newHeight = ((double) imagenFirma.getHeight() / imagenFirma
                        .getWidth()) * this.getWidth();
                    Image rescaled = imagenFirma.getScaledInstance(
                        this.getWidth(), (int) newHeight,
                        Image.SCALE_AREA_AVERAGING);
                    gfx.drawImage(rescaled, 0,
                        (int) ((this.getHeight() / 2) - (newHeight / 2)),
                        null);
                }
            }
        };
        cbDifFirma = new javax.swing.JCheckBox();
        tfDifFirma = new javax.swing.JTextField();
        jPanel6 = new javax.swing.JPanel();
        pbCapturarHuellaIzq = new javax.swing.JButton();
        FingerImageIzq = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        jRB3 = new javax.swing.JRadioButton();
        jRB4 = new javax.swing.JRadioButton();
        jLabel15 = new javax.swing.JLabel();
        cbDifHuellaIzq = new javax.swing.JCheckBox();
        tfDifHuellaIzq = new javax.swing.JTextField();
        jPanel11 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        cmbTipoDedo2 = new javax.swing.JComboBox<>();
        jLabel19 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        pbCapturarPlantar = new javax.swing.JButton();
        pbCamaraPlantar = new javax.swing.JButton();
        jPanelPlantar = new javax.swing.JPanel(new BorderLayout());
        jLabelPlantar = new javax.swing.JLabel();
        cbDifPlantar = new javax.swing.JCheckBox();
        tfDifPlantar = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        tfNombre1 = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        tfNombre2 = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        tfApellido1 = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        tfApellido2 = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        tfDireccion = new javax.swing.JTextField();
        pbTransmitirImp = new javax.swing.JButton();
        jLabel12 = new javax.swing.JLabel();
        cmbClaseDoc = new javax.swing.JComboBox<>();
        jLabel13 = new javax.swing.JLabel();
        tfNumDoc = new javax.swing.JTextField();
        jPanel3 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        tfDocAntecedente = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        pbCamaraAnt = new javax.swing.JButton();
        pbCapturarAnt = new javax.swing.JButton();
        jPanelImagen = new javax.swing.JPanel(new BorderLayout());
        jLabelAnt = new javax.swing.JLabel();
        jPanelMiniatura = new javax.swing.JPanel();
        pbMin1 = new javax.swing.JButton();
        pbMin2 = new javax.swing.JButton();
        pbMin3 = new javax.swing.JButton();
        pbMin4 = new javax.swing.JButton();
        pbMin5 = new javax.swing.JButton();
        pbMin6 = new javax.swing.JButton();
        pbMin7 = new javax.swing.JButton();
        pbMin8 = new javax.swing.JButton();
        pbMin9 = new javax.swing.JButton();
        pbMin10 = new javax.swing.JButton();
        pbTransmitirAnt = new javax.swing.JButton();
        pbIncluir = new javax.swing.JButton();
        pbCancelarAnt = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tfMensajeAnt = new javax.swing.JTextArea();
        tfEstadoAnt = new javax.swing.JTextField();
        LblIcon = new javax.swing.JLabel();
        pbCancelar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("SRCWApp");
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(0, 102, 102));

        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("IMÁGENES REGISTRO CIVIL");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        lbUsuario.setFont(new java.awt.Font("Tahoma", 0, 10)); // NOI18N
        lbUsuario.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbUsuario.setText("jLabel3");

        lbOficina.setFont(new java.awt.Font("Tahoma", 0, 10)); // NOI18N
        lbOficina.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbOficina.setText("jLabel3");

        lbTipoGrupo.setFont(new java.awt.Font("Tahoma", 0, 10)); // NOI18N
        lbTipoGrupo.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbTipoGrupo.setText("jLabel3");

        jLabel1.setText("Implicado");

        cmbImplicado.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                cmbImplicadoFocusGained(evt);
            }
        });
        cmbImplicado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbImplicadoActionPerformed(evt);
            }
        });

        jLabel3.setText("Estado");

        pbCapturarHuellaDer.setText("Capturar");
        pbCapturarHuellaDer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbCapturarHuellaDerActionPerformed(evt);
            }
        });

        FingerImageDer.setBackground(new java.awt.Color(255, 255, 255));
        FingerImageDer.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jPanel8.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jRB1.setSelected(true);
        jRB1.setText("Derecha");
        jRB1.setEnabled(false);
        jRB1.setMaximumSize(new java.awt.Dimension(81, 25));
        jRB1.setMinimumSize(new java.awt.Dimension(81, 25));
        jRB1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jRB1ActionPerformed(evt);
            }
        });

        jRB2.setText("Izquierda");
        jRB2.setEnabled(false);
        jRB2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jRB2ActionPerformed(evt);
            }
        });

        jLabel11.setText("Mano:");

        cbDifHuellaDer.setText("Dificultad:");
        cbDifHuellaDer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbDifHuellaDerActionPerformed(evt);
            }
        });

        tfDifHuellaDer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tfDifHuellaDerActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel11)
                .addGap(18, 18, 18)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jRB2, javax.swing.GroupLayout.DEFAULT_SIZE, 81, Short.MAX_VALUE)
                    .addComponent(jRB1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(tfDifHuellaDer, javax.swing.GroupLayout.PREFERRED_SIZE, 223, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbDifHuellaDer))
                .addGap(0, 15, Short.MAX_VALUE))
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel11, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jRB1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jRB2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cbDifHuellaDer)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tfDifHuellaDer, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        jLabel18.setText("Detalle de la huella");

        jPanel9.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel16.setText("Tipo de dedo");

        cmbTipoDedo1.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                cmbTipoDedo1FocusGained(evt);
            }
        });
        cmbTipoDedo1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTipoDedo1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jLabel16, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 171, Short.MAX_VALUE)
                    .addComponent(cmbTipoDedo1, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 67, Short.MAX_VALUE))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel9Layout.createSequentialGroup()
                .addComponent(jLabel16)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbTipoDedo1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(15, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pbCapturarHuellaDer)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(FingerImageDer, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel18))
                .addContainerGap(32, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(FingerImageDer, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addContainerGap())
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(pbCapturarHuellaDer)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel18)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(58, 58, 58))))
        );

        jTabbedPane2.addTab("Indice derecho", jPanel4);

        pbCapturarFirma.setText("Capturar");
        pbCapturarFirma.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbCapturarFirmaActionPerformed(evt);
            }
        });

        imagePanel.setBackground(new java.awt.Color(255, 255, 255));
        imagePanel.setName("left"); // NOI18N

        javax.swing.GroupLayout imagePanelLayout = new javax.swing.GroupLayout(imagePanel);
        imagePanel.setLayout(imagePanelLayout);
        imagePanelLayout.setHorizontalGroup(
            imagePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 323, Short.MAX_VALUE)
        );
        imagePanelLayout.setVerticalGroup(
            imagePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 193, Short.MAX_VALUE)
        );

        cbDifFirma.setText("Dificultad");
        cbDifFirma.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbDifFirmaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pbCapturarFirma)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(cbDifFirma)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(tfDifFirma))
                    .addComponent(imagePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(imagePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pbCapturarFirma))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 27, Short.MAX_VALUE)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cbDifFirma)
                    .addComponent(tfDifFirma, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        jTabbedPane2.addTab("Firma", jPanel5);

        pbCapturarHuellaIzq.setText("Capturar");
        pbCapturarHuellaIzq.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbCapturarHuellaIzqActionPerformed(evt);
            }
        });

        FingerImageIzq.setBackground(new java.awt.Color(255, 255, 255));
        FingerImageIzq.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jPanel10.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel10.setPreferredSize(new java.awt.Dimension(242, 121));

        jRB3.setText("Derecha");
        jRB3.setEnabled(false);
        jRB3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jRB3ActionPerformed(evt);
            }
        });

        jRB4.setSelected(true);
        jRB4.setText("Izquierda");
        jRB4.setEnabled(false);
        jRB4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jRB4ActionPerformed(evt);
            }
        });

        jLabel15.setText("Mano:");

        cbDifHuellaIzq.setText("Dificultad:");
        cbDifHuellaIzq.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbDifHuellaIzqActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cbDifHuellaIzq)
                    .addComponent(tfDifHuellaIzq, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel10Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel15)
                        .addGap(18, 18, 18)
                        .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jRB3)
                            .addComponent(jRB4, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(18, Short.MAX_VALUE))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15)
                    .addComponent(jRB3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jRB4)
                .addGap(0, 0, 0)
                .addComponent(cbDifHuellaIzq)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tfDifHuellaIzq, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(26, Short.MAX_VALUE))
        );

        jPanel11.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPanel11.setPreferredSize(new java.awt.Dimension(242, 49));

        jLabel17.setText("Tipo de dedo");

        cmbTipoDedo2.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                cmbTipoDedo2FocusGained(evt);
            }
        });
        cmbTipoDedo2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTipoDedo2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbTipoDedo2, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addComponent(jLabel17)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbTipoDedo2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(16, Short.MAX_VALUE))
        );

        jLabel19.setText("Detalle de la huella");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pbCapturarHuellaIzq)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(FingerImageIzq, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel19)
                    .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(32, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(FingerImageIzq, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(pbCapturarHuellaIzq)
                            .addGroup(jPanel6Layout.createSequentialGroup()
                                .addComponent(jLabel19)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel11, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(35, Short.MAX_VALUE))))
        );

        jTabbedPane2.addTab("Indice izquierdo", jPanel6);

        pbCapturarPlantar.setText("Capturar");
        pbCapturarPlantar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbCapturarPlantarActionPerformed(evt);
            }
        });

        pbCamaraPlantar.setText("Ver cámara");
        pbCamaraPlantar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbCamaraPlantarActionPerformed(evt);
            }
        });

        jPanelPlantar.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout jPanelPlantarLayout = new javax.swing.GroupLayout(jPanelPlantar);
        jPanelPlantar.setLayout(jPanelPlantarLayout);
        jPanelPlantarLayout.setHorizontalGroup(
            jPanelPlantarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelPlantarLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabelPlantar, javax.swing.GroupLayout.DEFAULT_SIZE, 206, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanelPlantarLayout.setVerticalGroup(
            jPanelPlantarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelPlantarLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabelPlantar, javax.swing.GroupLayout.DEFAULT_SIZE, 171, Short.MAX_VALUE)
                .addContainerGap())
        );

        cbDifPlantar.setText("Dificultad");
        cbDifPlantar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbDifPlantarActionPerformed(evt);
            }
        });

        jLabel14.setText("Si el inscrito es menor de edad debe capturar las huellas plantares ");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(pbCamaraPlantar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(pbCapturarPlantar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel7Layout.createSequentialGroup()
                                .addComponent(cbDifPlantar)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(tfDifPlantar, javax.swing.GroupLayout.DEFAULT_SIZE, 264, Short.MAX_VALUE))
                            .addComponent(jPanelPlantar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(95, 95, 95))
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addComponent(jLabel14)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addComponent(jLabel14)
                .addGap(5, 5, 5)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanelPlantar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addComponent(pbCamaraPlantar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pbCapturarPlantar)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cbDifPlantar)
                    .addComponent(tfDifPlantar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        jTabbedPane2.addTab("Huella Plantar", jPanel7);

        jLabel4.setText("Primer Nombre");

        jLabel5.setText("Segundo Nombre");

        jLabel6.setText("Primer Apellido");

        jLabel7.setText("Segundo Apellido");

        jLabel8.setText("Dirección");

        pbTransmitirImp.setText("Transmitir");
        pbTransmitirImp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbTransmitirImpActionPerformed(evt);
            }
        });

        jLabel12.setText("Clase Doc.");

        cmbClaseDoc.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbClaseDocActionPerformed(evt);
            }
        });

        jLabel13.setText("Núm. Doc.");

        tfNumDoc.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                tfNumDocFocusLost(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTabbedPane2)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel4)
                                .addGap(18, 18, 18)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(tfApellido1)
                                    .addComponent(tfNombre1)))
                            .addComponent(jLabel6)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel8)
                                .addGap(45, 45, 45)
                                .addComponent(tfDireccion))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel1)
                                    .addComponent(jLabel12))
                                .addGap(28, 28, 28)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(cmbClaseDoc, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(cmbImplicado, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel3)
                                    .addComponent(jLabel13))
                                .addGap(54, 54, 54)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(tfEstadoImp)
                                    .addComponent(tfNumDoc, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel7)
                                    .addComponent(jLabel5))
                                .addGap(18, 18, 18)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(pbTransmitirImp)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                        .addGap(0, 0, Short.MAX_VALUE)
                                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(tfNombre2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(tfApellido2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE))))))))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(cmbImplicado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(tfEstadoImp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(cmbClaseDoc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel13)
                    .addComponent(tfNumDoc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(tfNombre1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5)
                    .addComponent(tfNombre2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(tfApellido1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7)
                    .addComponent(tfApellido2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(tfDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(pbTransmitirImp)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jTabbedPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 299, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Implicados", jPanel2);

        jLabel9.setText("Documento Antecedente");

        jLabel10.setText("Estado");

        pbCamaraAnt.setText("Ver camara");
        pbCamaraAnt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbCamaraAntActionPerformed(evt);
            }
        });

        pbCapturarAnt.setText("Capturar");
        pbCapturarAnt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbCapturarAntActionPerformed(evt);
            }
        });

        jPanelImagen.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout jPanelImagenLayout = new javax.swing.GroupLayout(jPanelImagen);
        jPanelImagen.setLayout(jPanelImagenLayout);
        jPanelImagenLayout.setHorizontalGroup(
            jPanelImagenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabelAnt, javax.swing.GroupLayout.DEFAULT_SIZE, 268, Short.MAX_VALUE)
        );
        jPanelImagenLayout.setVerticalGroup(
            jPanelImagenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabelAnt, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 206, Short.MAX_VALUE)
        );

        jPanelMiniatura.setBackground(new java.awt.Color(153, 153, 153));

        pbMin1.setBorderPainted(false);
        pbMin1.setContentAreaFilled(false);
        pbMin1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbMin1ActionPerformed(evt);
            }
        });

        pbMin2.setBorderPainted(false);
        pbMin2.setContentAreaFilled(false);
        pbMin2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbMin2ActionPerformed(evt);
            }
        });

        pbMin3.setBorderPainted(false);
        pbMin3.setContentAreaFilled(false);
        pbMin3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbMin3ActionPerformed(evt);
            }
        });

        pbMin4.setBorderPainted(false);
        pbMin4.setContentAreaFilled(false);
        pbMin4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbMin4ActionPerformed(evt);
            }
        });

        pbMin5.setBorderPainted(false);
        pbMin5.setContentAreaFilled(false);
        pbMin5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbMin5ActionPerformed(evt);
            }
        });

        pbMin6.setBorderPainted(false);
        pbMin6.setContentAreaFilled(false);
        pbMin6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbMin6ActionPerformed(evt);
            }
        });

        pbMin7.setBorderPainted(false);
        pbMin7.setContentAreaFilled(false);
        pbMin7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbMin7ActionPerformed(evt);
            }
        });

        pbMin8.setBorderPainted(false);
        pbMin8.setContentAreaFilled(false);
        pbMin8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbMin8ActionPerformed(evt);
            }
        });

        pbMin9.setBorderPainted(false);
        pbMin9.setContentAreaFilled(false);
        pbMin9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbMin9ActionPerformed(evt);
            }
        });

        pbMin10.setBorderPainted(false);
        pbMin10.setContentAreaFilled(false);
        pbMin10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbMin10ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanelMiniaturaLayout = new javax.swing.GroupLayout(jPanelMiniatura);
        jPanelMiniatura.setLayout(jPanelMiniaturaLayout);
        jPanelMiniaturaLayout.setHorizontalGroup(
            jPanelMiniaturaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelMiniaturaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanelMiniaturaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanelMiniaturaLayout.createSequentialGroup()
                        .addComponent(pbMin7, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(pbMin8, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pbMin9, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanelMiniaturaLayout.createSequentialGroup()
                        .addComponent(pbMin1, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(pbMin2, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pbMin3, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(6, 6, 6)
                .addGroup(jPanelMiniaturaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanelMiniaturaLayout.createSequentialGroup()
                        .addComponent(pbMin4, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(pbMin5, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pbMin6, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(pbMin10, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(141, Short.MAX_VALUE))
        );
        jPanelMiniaturaLayout.setVerticalGroup(
            jPanelMiniaturaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelMiniaturaLayout.createSequentialGroup()
                .addGroup(jPanelMiniaturaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pbMin1, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pbMin3, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pbMin4, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pbMin5, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pbMin6, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pbMin2, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanelMiniaturaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pbMin8, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pbMin7, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pbMin9, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pbMin10, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pbTransmitirAnt.setText("Transmitir");
        pbTransmitirAnt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbTransmitirAntActionPerformed(evt);
            }
        });

        pbIncluir.setText("Incluir");
        pbIncluir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbIncluirActionPerformed(evt);
            }
        });

        pbCancelarAnt.setText("Cancelar");
        pbCancelarAnt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbCancelarAntActionPerformed(evt);
            }
        });

        jScrollPane1.setBorder(null);
        jScrollPane1.setForeground(new java.awt.Color(255, 255, 51));
        jScrollPane1.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        jScrollPane1.setHorizontalScrollBar(null);
        jScrollPane1.setMinimumSize(new java.awt.Dimension(21, 15));
        jScrollPane1.setWheelScrollingEnabled(false);

        tfMensajeAnt.setBackground(new java.awt.Color(255, 249, 211));
        tfMensajeAnt.setColumns(20);
        tfMensajeAnt.setForeground(new java.awt.Color(204, 102, 0));
        tfMensajeAnt.setLineWrap(true);
        tfMensajeAnt.setRows(3);
        tfMensajeAnt.setToolTipText("");
        tfMensajeAnt.setAutoscrolls(false);
        tfMensajeAnt.setBorder(null);
        tfMensajeAnt.setCaretColor(new java.awt.Color(255, 255, 255));
        tfMensajeAnt.setMargin(new java.awt.Insets(4, 12, 2, 2));
        tfMensajeAnt.setMinimumSize(new java.awt.Dimension(0, 26));
        tfMensajeAnt.setRequestFocusEnabled(false);
        jScrollPane1.setViewportView(tfMensajeAnt);

        LblIcon.setBackground(new java.awt.Color(255, 255, 255));
        LblIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagen/alerta.jpg"))); // NOI18N
        LblIcon.setText(".");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanelMiniatura, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel9)
                        .addGap(18, 18, 18)
                        .addComponent(tfDocAntecedente))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel10)
                                .addGap(18, 18, 18)
                                .addComponent(tfEstadoAnt, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addComponent(pbCapturarAnt, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(pbCamaraAnt, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 95, Short.MAX_VALUE))
                                    .addComponent(pbCancelarAnt, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(pbIncluir, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(pbTransmitirAnt, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(31, 31, 31)
                                .addComponent(jPanelImagen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(35, 35, 35)
                                .addComponent(LblIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, 0)
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 445, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 28, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(tfDocAntecedente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(tfEstadoAnt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(LblIcon, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addComponent(pbCamaraAnt)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(pbCapturarAnt)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pbCancelarAnt)
                        .addGap(18, 18, 18)
                        .addComponent(pbIncluir)
                        .addGap(38, 38, 38)
                        .addComponent(pbTransmitirAnt))
                    .addComponent(jPanelImagen, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jPanelMiniatura, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        LblIcon.getAccessibleContext().setAccessibleName("LblIcon");
        LblIcon.getAccessibleContext().setAccessibleDescription("");

        jTabbedPane1.addTab("Doc. Antecedente ", jPanel3);

        pbCancelar.setText("Cerrar");
        pbCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pbCancelarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jTabbedPane1)
                .addContainerGap())
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jSeparator1, javax.swing.GroupLayout.Alignment.TRAILING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(lbOficina)
                            .addComponent(lbUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbTipoGrupo))
                        .addGap(31, 31, 31))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(pbCancelar)
                        .addGap(24, 24, 24))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lbUsuario)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lbOficina)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lbTipoGrupo)
                .addGap(3, 3, 3)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 502, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(pbCancelar)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbImplicadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbImplicadoActionPerformed
        implicadoActual = listaImplicados.get(cmbImplicado.getSelectedIndex());
        tfEstadoImp.setText(implicadoActual.getEstado());
        tfNumDoc.setText(implicadoActual.getNumDoc());
        tfNombre1.setText(implicadoActual.getNombre1());
        tfNombre2.setText(implicadoActual.getNombre2());
        tfApellido1.setText(implicadoActual.getApellido1());
        tfApellido2.setText(implicadoActual.getApellido2());
        tfDireccion.setText(implicadoActual.getDomicilio());
        cmbClaseDoc.removeAllItems();
        switch (implicadoActual.getClaseDoc()) {
            case "CC":
                cmbClaseDoc.addItem("CEDULA DE CIUDADANÍA");
                break;
            case "CE":
                cmbClaseDoc.addItem("CÉDULA DE EXTRANJERÍA");
                break;
            case "TI":
                cmbClaseDoc.addItem("TARJETA DE IDENTIDAD");
                break;
            case "PP":
                cmbClaseDoc.addItem("PASAPORTE");
                break;
            case "CN":
                cmbClaseDoc.addItem("CARTA NATUR. O INSCR");
                break;
            case "EP":
                cmbClaseDoc.addItem("ESCRITURA PÚBLICA");
                break;
            case "OT":
                cmbClaseDoc.addItem("OTRO");
                break;
            case "PB":
                cmbClaseDoc.addItem("PARTIDA DE BAUTISMO");
                break;
            case "RC":
                cmbClaseDoc.addItem("REGISTRO CIVIL");
                break;
            case "ST":
                cmbClaseDoc.addItem("SIN TESTIGO");
                break;
            case "SI":
                cmbClaseDoc.addItem("SIN INFORMACIÓN");
                break;
            case "TF":
                cmbClaseDoc.addItem("RCN DE TOMO Y FOLIO");
                break;
            case "DE":
                cmbClaseDoc.addItem("DOCUMENTO EXTRANJERO");
                break;
        }

        boolean editable = implicadoActual.getImplicado().equals("FR");
        if (editable) {
            cmbClaseDoc.removeAllItems();
            cmbClaseDoc.addItem("CEDULA DE CIUDADANÍA");
            cmbClaseDoc.addItem("CÉDULA DE EXTRANJERÍA");
            cmbClaseDoc.addItem("DOCUMENTO EXTRANJERO");
            cmbClaseDoc.addItem("PASAPORTE");
        }
        cmbClaseDoc.setEnabled(editable);
        tfNumDoc.setEditable(editable);
        tfNombre1.setEditable(false);
        tfNombre2.setEditable(false);
        tfApellido1.setEditable(false);
        tfApellido2.setEditable(false);
        tfDireccion.setEditable(editable);

        imagenHuellaDer = null;
        huellaImagenByteDer = null;
        fingerPrintImageDer.setImage(imagenHuellaDer);
        FingerImageDer.repaint();
        cbDifHuellaDer.setSelected(false);
        pbCapturarHuellaDer.setEnabled(true);
        tfDifHuellaDer.setText("");
        tfDifHuellaDer.setEditable(false);

        imagenHuellaIzq = null;
        huellaImagenByteIzq = null;
        fingerPrintImageIzq.setImage(imagenHuellaIzq);
        FingerImageIzq.repaint();
        cbDifHuellaIzq.setSelected(false);
        cbDifHuellaIzq.setEnabled(true);
        pbCapturarHuellaIzq.setEnabled(true);
        tfDifHuellaIzq.setText("");
        tfDifHuellaIzq.setEditable(false);

        imagenFirma = null;
        firmaImagenByte = null;
        imagePanel.repaint();
        cbDifFirma.setSelected(false);
        cbDifFirma.setEnabled(true);
        pbCapturarFirma.setEnabled(true);
        tfDifFirma.setText("");
        tfDifFirma.setEditable(false);

        huellaImagenBytePlantar = null;
        jLabelPlantar.setIcon(null);
        jLabelPlantar.repaint();
        tfDifPlantar.setEditable(true);
        cbDifPlantar.setSelected(false);
        pbCamaraPlantar.setEnabled(true);
        pbCapturarPlantar.setEnabled(false);
        tfDifPlantar.setText("");
        tfDifPlantar.setEditable(false);

        if (implicadoActual.getImplicado().equals("EI")) {
            pbCapturarFirma.setEnabled(false);
            cbDifFirma.setEnabled(false);
            cbDifPlantar.setEnabled(true);
            jRB1.setEnabled(false);
            jRB2.setEnabled(false);
            jRB1.setSelected(true);
            jRB2.setSelected(false);
            cmbTipoDedo2.setEnabled(true);
        } else {
            pbCamaraPlantar.setEnabled(false);
            cbDifPlantar.setEnabled(false);
            pbCapturarHuellaIzq.setEnabled(false);
            cbDifHuellaIzq.setEnabled(false);
            jRB1.setEnabled(true);
            jRB2.setEnabled(true);
            jRB1.setSelected(true);
            jRB2.setSelected(false);
            cmbTipoDedo2.setEnabled(false);
        }

        cambiarImplicado = false;
        cmbTipoDedo1.setEnabled(true);
        cmbTipoDedo1.setSelectedIndex(1);
        cmbTipoDedo2.setSelectedIndex(1);
        jTabbedPane2.setTitleAt(0, "Indice derecho");
        jTabbedPane2.setTitleAt(2, "Indice izquierdo");
    }//GEN-LAST:event_cmbImplicadoActionPerformed

    /**
     * <p>
     * Modificacion</p>
     * <p>
     * Se modifica la validacion del perfil</p>
     * <p>
     * Jose Polo - 31/10/2018</p>
     *
     * @param evt
     */
    private void pbCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbCancelarActionPerformed
        if (proceso.getUsuario().getTipoPerfil().equals(TIPO_PERFIL_FUNCIONARIOS)
                || proceso.getUsuario().getTipoPerfil().equals(TIPO_PERFIL_CLINICAS_HOSPITALES)) {
            BuscarRcx buscarRcx = new BuscarRcx();
            buscarRcx.setVisible(true);
            buscarRcx.setProceso(proceso);
            buscarRcx.setEstadoRcx(PropertyGetter.getConfigProperty("ESTADO_BORRADOR_IMPRESO"));
            buscarRcx.inicio();
            this.dispose();
        } else {
            Opciones opciones = new Opciones();
            opciones.setVisible(true);
            opciones.setProceso(proceso);
            opciones.inicio();
            this.dispose();
        }
    }//GEN-LAST:event_pbCancelarActionPerformed

    private void pbCapturarHuellaDerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbCapturarHuellaDerActionPerformed
        try {
            int nWidth, nHeight;
            int option;

            if (!fingerScan.OpenDevice()) {
                JOptionPane.showMessageDialog(null, "El dispositivo no esta conectado", "SRCWApp", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            if (!fingerScan.GetImageSize()) {
                JOptionPane.showMessageDialog(null, fingerScan.GetErrorMessage(), "SRCWApp", JOptionPane.INFORMATION_MESSAGE);
                fingerScan.CloseDevice();
                return;
            }
            nWidth = fingerScan.GetImageWidth();
            nHeight = fingerScan.GetImaegHeight();
            option = 0;
            if (!fingerScan.SetOptions(fingerScan.FTR_OPTIONS_CHECK_FAKE_REPLICA, option)) {
                JOptionPane.showMessageDialog(null, fingerScan.GetErrorMessage(), "SRCWApp", JOptionPane.INFORMATION_MESSAGE);
                fingerScan.CloseDevice();
                return;
            }
            option = fingerScan.FTR_OPTIONS_INVERT_IMAGE;
            if (!fingerScan.SetOptions(fingerScan.FTR_OPTIONS_INVERT_IMAGE, option)) {
                JOptionPane.showMessageDialog(null, fingerScan.GetErrorMessage(), "SRCWApp", JOptionPane.INFORMATION_MESSAGE);
                fingerScan.CloseDevice();
                return;
            }
            //allocate the buffer befoer call GetFrame
            huellaImagenByteDer = new byte[nWidth * nHeight];
            if (!fingerScan.GetFrame(huellaImagenByteDer)) {
                JOptionPane.showMessageDialog(null, fingerScan.GetErrorMessage(), "SRCWApp", JOptionPane.INFORMATION_MESSAGE);
                fingerScan.CloseDevice();
                return;
            }
            fingerScan.CloseDevice();
            if (huellaImagenByteDer != null) {
                imagenHuellaDer = new BufferedImage(nWidth,
                        nHeight,
                        BufferedImage.TYPE_BYTE_GRAY);
                DataBuffer db1 = imagenHuellaDer.getRaster().getDataBuffer();
                for (int i = 0; i < db1.getSize(); i++) {
                    db1.setElem(i, huellaImagenByteDer[i]);
                }
                fingerPrintImageDer.setImage(imagenHuellaDer);
                FingerImageDer.repaint();

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(imagenHuellaDer, "jpg", baos);
                baos.flush();
                huellaImagenByteDer = baos.toByteArray();
                baos.close();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error mientras se capturaba la imagen. " + ex.getMessage(), "SRCWApp", JOptionPane.ERROR_MESSAGE);
        }


        /*
        archivoImagenHuella = System.getProperty("java.io.tmpdir") + "\\" + tfCedula.getText() + ".tmp";

        File selectedFile = new File(archivoImagenHuella);

        Iterator writers = ImageIO.getImageWritersByFormatName("jpg");
        ImageWriter writer = (ImageWriter) writers.next();
        try {
            ImageOutputStream ios = ImageIO.createImageOutputStream(selectedFile);
            writer.setOutput(ios);
            writer.write(imagenHuella);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error mientras se capturaba la imgAntecedente. " + ex.getMessage(), "SRCWApp", JOptionPane.ERROR_MESSAGE);
        }
         */

    }//GEN-LAST:event_pbCapturarHuellaDerActionPerformed

    private void pbCapturarFirmaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbCapturarFirmaActionPerformed
        try {

            onGetSignature();

            if (imagenFirma != null) {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(imagenFirma, "jpg", baos);
                baos.flush();
                firmaImagenByte = baos.toByteArray();
                baos.close();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "SRCWApp", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_pbCapturarFirmaActionPerformed

    private void pbCapturarPlantarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbCapturarPlantarActionPerformed
        String archivoImagen = System.getProperty("java.io.tmpdir") + "\\" + cmbImplicado.getSelectedIndex() + ".jpg";

        OpenCVFrameGrabber grabber = new OpenCVFrameGrabber(0);

        try {
            grabber.start();

            OpenCVFrameConverter.ToIplImage converter = new OpenCVFrameConverter.ToIplImage();
            opencv_core.IplImage grabbedImage = converter.convert(grabber.grab());
            if (grabbedImage != null) {
                //cvFlip(grabbedImage, grabbedImage, 1);
                cvSaveImage(archivoImagen, grabbedImage);
            }

            ImageIcon image = new ImageIcon(new ImageIcon(archivoImagen).getImage().getScaledInstance(jLabelPlantar.getWidth(), jLabelPlantar.getHeight(), Image.SCALE_DEFAULT));
            jLabelPlantar.setIcon(image);
            jPanelPlantar.repaint();
            try {
                ejecutar = false;
                //stop();
                canvas.dispose();
                System.gc();

            } catch (Exception e) {

            }

            File file = new File(archivoImagen);
            FileInputStream fis = new FileInputStream(file);
            BufferedInputStream inputStream = new BufferedInputStream(fis);
            huellaImagenBytePlantar = new byte[(int) file.length()];
            inputStream.read(huellaImagenBytePlantar);
            inputStream.close();

            pbCamaraPlantar.setEnabled(true);
            pbTransmitirImp.setEnabled(true);
            pbCapturarPlantar.setEnabled(false);
            cmbImplicado.setEnabled(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "SRCWApp", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_pbCapturarPlantarActionPerformed

    private void pbCamaraPlantarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbCamaraPlantarActionPerformed
        pbCamaraPlantar.setEnabled(false);
        pbCapturarPlantar.setEnabled(true);
        pbTransmitirImp.setEnabled(false);
        cmbImplicado.setEnabled(false);

        ejecutar = true;
        canvas = new CanvasFrame("Webcam");
        activarcamImp = new ActivarCamImp();
        webcam = new Thread(activarcamImp);
        webcam.start();
        initialTime = System.currentTimeMillis();

        canvas.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent evt) {
                finalTime = 30;
                ejecutar = false;
                canvas.dispose();
                pbCamaraPlantar.setEnabled(true);
                pbCapturarPlantar.setEnabled(false);
                pbTransmitirImp.setEnabled(true);
                cmbImplicado.setEnabled(true);
            }
        });
    }//GEN-LAST:event_pbCamaraPlantarActionPerformed

    private void cbDifHuellaDerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbDifHuellaDerActionPerformed
        pbCapturarHuellaDer.setEnabled(!cbDifHuellaDer.isSelected());
        if (cbDifHuellaDer.isSelected()) {
            imagenHuellaDer = null;
            huellaImagenByteDer = null;
            fingerPrintImageDer.setImage(imagenHuellaDer);
            FingerImageDer.repaint();
            tfDifHuellaDer.setEditable(true);
            tfDifHuellaDer.setText("Imposibilidad física de capturar la huella");
            cmbTipoDedo1.setEnabled(false);
        } else {
            tfDifHuellaDer.setEditable(false);
            tfDifHuellaDer.setText("");
            cmbTipoDedo1.setEnabled(true);
        }
    }//GEN-LAST:event_cbDifHuellaDerActionPerformed

    private void cbDifFirmaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbDifFirmaActionPerformed
        pbCapturarFirma.setEnabled(!cbDifFirma.isSelected());
        if (cbDifFirma.isSelected()) {
            imagenFirma = null;
            firmaImagenByte = null;
            imagePanel.repaint();
            tfDifFirma.setEditable(true);
            tfDifFirma.setText("Imposibilidad física de capturar la firma");
        } else {
            tfDifFirma.setEditable(false);
            tfDifFirma.setText("");
        }
    }//GEN-LAST:event_cbDifFirmaActionPerformed

    private void cbDifPlantarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbDifPlantarActionPerformed
        pbCamaraPlantar.setEnabled(!cbDifPlantar.isSelected());

        if (cbDifPlantar.isSelected()) {
            huellaImagenBytePlantar = null;
            jLabelPlantar.setIcon(null);
            jLabelPlantar.repaint();
            tfDifPlantar.setEditable(true);
            tfDifPlantar.setText("Imposibilidad física de capturar la huella");
        } else {
            tfDifPlantar.setEditable(false);
            tfDifPlantar.setText("");
        }
    }//GEN-LAST:event_cbDifPlantarActionPerformed

    /**
     * Transmitir imágenes de implicados al web service
     *
     * Modificado: validar la selección del tipo de dedo antes de la transmisión
     * de las imágenes
     *
     * Leonardo Herrera Rojas 29-08-2019
     *
     * @param evt
     */
    private void pbTransmitirImpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbTransmitirImpActionPerformed
        int respuesta;
        String mano;
        if (jRB1.isSelected()) {
            mano = "derecha";
        } else {
            mano = "izquierda";
        }
        if (implicadoActual.getImplicado().equals("DE")
                || implicadoActual.getImplicado().equals("T1")
                || implicadoActual.getImplicado().equals("T2")
                || implicadoActual.getImplicado().equals("EP")) {
            if (huellaImagenByteDer == null && !cbDifHuellaDer.isSelected()) {
                JOptionPane.showMessageDialog(null, "Falta información para la huella " + mano, "SRCWApp", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (cbDifHuellaDer.isSelected() && tfDifHuellaDer.getText().trim().equals("")) {
                JOptionPane.showMessageDialog(null, "Debe ingresar la descripción de la dificultad en la huella " + mano, "SRCWApp", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (firmaImagenByte == null && !cbDifFirma.isSelected()) {
                JOptionPane.showMessageDialog(null, "Falta información para la firma", "SRCWApp", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (cbDifFirma.isSelected() && tfDifFirma.getText().trim().equals("")) {
                JOptionPane.showMessageDialog(null, "Debe ingresar la descripción de la dificultad en la firma", "SRCWApp", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        if (implicadoActual.getImplicado().equals("EI")) {
            if (huellaImagenByteDer == null && !cbDifHuellaDer.isSelected()) {
                JOptionPane.showMessageDialog(null, "Falta información para la huella derecha", "SRCWApp", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (cbDifHuellaDer.isSelected() && tfDifHuellaDer.getText().trim().equals("")) {
                JOptionPane.showMessageDialog(null, "Debe ingresar la descripción de la dificultad en la huella derecha", "SRCWApp", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (huellaImagenByteIzq == null && !cbDifHuellaIzq.isSelected()) {
                JOptionPane.showMessageDialog(null, "Falta información para la huella izquierda", "SRCWApp", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (cbDifHuellaIzq.isSelected() && tfDifHuellaIzq.getText().trim().equals("")) {
                JOptionPane.showMessageDialog(null, "Debe ingresar la descripción de la dificultad en la huella izquierda", "SRCWApp", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (cbDifPlantar.isSelected() && tfDifPlantar.getText().trim().equals("")) {
                JOptionPane.showMessageDialog(null, "Debe ingresar la descripción de la dificultad en la huella plantar", "SRCWApp", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        if (implicadoActual.getImplicado().equals("FR")) {

            if (tfNumDoc.getText().trim().equals("")) {
                JOptionPane.showMessageDialog(null, "Debe ingresar el número de identificación", "SRCWApp", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (tfNombre1.getText().trim().equals("")) {
                JOptionPane.showMessageDialog(null, "Debe ingresar el primer nombre", "SRCWApp", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (tfApellido1.getText().trim().equals("")) {
                JOptionPane.showMessageDialog(null, "Debe ingresar el primer apellido", "SRCWApp", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (tfDireccion.getText().trim().equals("")) {
                JOptionPane.showMessageDialog(null, "Debe ingresar la dirección", "SRCWApp", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (huellaImagenByteDer == null) {
                JOptionPane.showMessageDialog(null, "Falta información para la huella derecha", "SRCWApp", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (firmaImagenByte == null) {
                JOptionPane.showMessageDialog(null, "Falta información para la firma", "SRCWApp", JOptionPane.ERROR_MESSAGE);
                return;
            }

            implicadoActual.setNumDoc(tfNumDoc.getText());
            implicadoActual.setNombre1(tfNombre1.getText());
            implicadoActual.setApellido1(tfApellido1.getText());
            implicadoActual.setApellido2(tfApellido2.getText());
            implicadoActual.setDomicilio(tfDireccion.getText());

            switch (cmbClaseDoc.getSelectedItem().toString()) {
                case "CEDULA DE CIUDADANÍA":
                    implicadoActual.setClaseDoc("CC");
                    break;
                case "CÉDULA DE EXTRANJERÍA":
                    implicadoActual.setClaseDoc("CE");
                    break;
                case "DOCUMENTO EXTRANJERO":
                    implicadoActual.setClaseDoc("DE");
                    break;
                case "PASAPORTE":
                    implicadoActual.setClaseDoc("PP");
                    break;
            }
        }

        respuesta = JOptionPane.showConfirmDialog(null, "Está a punto de actualizar la información de firma y huella del implicado seleccionado. Desea continuar?", "SRCWApp", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (respuesta == JOptionPane.NO_OPTION) {
            return;
        }

        Integer dedo1;
        if (jRB1.isSelected()) {
            dedo1 = cmbTipoDedo1.getSelectedIndex();
        } else {
            dedo1 = cmbTipoDedo1.getSelectedIndex() +5;
        }
        if (proceso.wsGuardarFirmaHuellaImplicado(tipoRcx,
                idRcx,
                implicadoActual.getImplicado(),
                implicadoActual.getClaseDoc(),
                implicadoActual.getNumDoc(),
                implicadoActual.getNombre1(),
                implicadoActual.getNombre2(),
                implicadoActual.getApellido1(),
                implicadoActual.getApellido2(),
                firmaImagenByte,
                tfDifFirma.getText(),
                huellaImagenByteDer,
                tfDifHuellaDer.getText(),
                Integer.toString(dedo1),
                huellaImagenByteIzq,
                tfDifHuellaIzq.getText(),
                Integer.toString(cmbTipoDedo2.getSelectedIndex() + 5),
                huellaImagenBytePlantar,
                tfDifPlantar.getText(),
                tfDireccion.getText())) {
            cambiarImplicado = true;
            JOptionPane.showMessageDialog(null, proceso.getMensaje(), "SRCWApp", JOptionPane.INFORMATION_MESSAGE);
            tfEstadoImp.setText(proceso.getFechaFormateada(new Date(), "dd/MM/yyyy HH:mm"));
            listaImplicados.get(cmbImplicado.getSelectedIndex()).setEstado(tfEstadoImp.getText());
        } else {
            JOptionPane.showMessageDialog(null, proceso.getMensaje(), "SRCWApp", JOptionPane.ERROR_MESSAGE);
        }

    }//GEN-LAST:event_pbTransmitirImpActionPerformed

    private void cmbClaseDocActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbClaseDocActionPerformed
        buscarImplicado();
    }//GEN-LAST:event_cmbClaseDocActionPerformed

    private void tfNumDocFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_tfNumDocFocusLost
        buscarImplicado();
    }//GEN-LAST:event_tfNumDocFocusLost

    private void tfNumDocActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tfNumDocActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tfNumDocActionPerformed

    private void pbCamaraAntActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbCamaraAntActionPerformed
        pbCapturarAnt.setEnabled(true);
        pbCamaraAnt.setEnabled(false);
        pbTransmitirAnt.setEnabled(false);
        pbIncluir.setEnabled(false);
        ejecutar = true;
        canvas = new CanvasFrame("Webcam");
        activarcamAnt = new ActivarCamAnt();
        webcam = new Thread(activarcamAnt);
        webcam.start();
        initialTime = System.currentTimeMillis();
        canvas.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent evt) {
                finalTime = 30;
                ejecutar = false;
                canvas.dispose();
                pbCamaraAnt.setEnabled(true);
                pbCapturarAnt.setEnabled(false);
            }
        });
    }//GEN-LAST:event_pbCamaraAntActionPerformed

    private void pbCapturarAntActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbCapturarAntActionPerformed
        //ruta temporal
        
        String archivoImagen = System.getProperty("java.io.tmpdir") + "\\" + cantImagen + ".jpg";
        imgAntecedente = archivoImagen;

        // 0-default camera, 1 - next...so on
        OpenCVFrameGrabber grabber = new OpenCVFrameGrabber(0);
        try {
            grabber.start();

            OpenCVFrameConverter.ToIplImage converter = new OpenCVFrameConverter.ToIplImage();
            IplImage grabbedImage = converter.convert(grabber.grab());
            if (grabbedImage != null) {
                cvSaveImage(archivoImagen, grabbedImage);
            }

            pbCamaraAnt.setEnabled(true);
            pbCapturarAnt.setEnabled(false);
            ImageIcon image = new ImageIcon(new ImageIcon(archivoImagen).getImage().getScaledInstance(jLabelAnt.getWidth(), jLabelAnt.getHeight(), Image.SCALE_DEFAULT));
            jLabelAnt.setIcon(image);
            jPanelImagen.repaint();

            try {
                ejecutar = false;
                canvas.dispose();
                System.gc();

            } catch (Exception e) {

            }
            pbIncluir.setEnabled(true);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "SRCWApp", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_pbCapturarAntActionPerformed

    private void pbMin1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbMin1ActionPerformed
        if (cantImagen < 1) {
            return;
        }
        JDialog vistaPrevia = new JDialog();
        vistaPrevia.setSize(640, 480);
        vistaPrevia.add(jlabelMin1);
        vistaPrevia.setVisible(true);
        vistaPrevia.setLocation(0, 0);
        canvas.setVisible(false);
    }//GEN-LAST:event_pbMin1ActionPerformed

    private void pbMin2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbMin2ActionPerformed
        if (cantImagen < 2) {
            return;
        }
        JDialog vistaPrevia = new JDialog();
        vistaPrevia.setSize(640, 480);
        vistaPrevia.add(jlabelMin2);
        vistaPrevia.setVisible(true);
        vistaPrevia.setLocation(0, 0);
        canvas.setVisible(false);
    }//GEN-LAST:event_pbMin2ActionPerformed

    private void pbMin3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbMin3ActionPerformed
        if (cantImagen < 3) {
            return;
        }
        JDialog vistaPrevia = new JDialog();
        vistaPrevia.setSize(640, 480);
        vistaPrevia.add(jlabelMin3);
        vistaPrevia.setVisible(true);
        vistaPrevia.setLocation(0, 0);
        canvas.setVisible(false);
    }//GEN-LAST:event_pbMin3ActionPerformed

    private void pbMin4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbMin4ActionPerformed
        if (cantImagen < 4) {
            return;
        }
        JDialog vistaPrevia = new JDialog();
        vistaPrevia.setSize(640, 480);
        vistaPrevia.add(jlabelMin4);
        vistaPrevia.setVisible(true);
        vistaPrevia.setLocation(0, 0);
        canvas.setVisible(false);
    }//GEN-LAST:event_pbMin4ActionPerformed

    private void pbMin5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbMin5ActionPerformed
        if (cantImagen < 5) {
            return;
        }
        JDialog vistaPrevia = new JDialog();
        vistaPrevia.setSize(640, 480);
        vistaPrevia.add(jlabelMin5);
        vistaPrevia.setVisible(true);
        vistaPrevia.setLocation(0, 0);
        canvas.setVisible(false);
    }//GEN-LAST:event_pbMin5ActionPerformed

    private void pbTransmitirAntActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbTransmitirAntActionPerformed
         tfMensajeAnt.setVisible(false);
         LblIcon.setVisible(false);
        try {
            Document documento = new Document();
            File filePDF = new File(System.getProperty("java.io.tmpdir") + "\\" + tipoRcx + "_" + idRcx + ".pdf");
            //File filePDF = new File("C:\\Users\\user\\AppData\\Local\\Temp\\" + oficina + tipoRcx + tipoImagen + ".pdf");
            PdfWriter.getInstance(documento, new FileOutputStream(filePDF));
            documento.open();
            for (int i = 0; i < imagenesTransmitir.size(); i++) {
                String imagenTransmitir = imagenesTransmitir.get(i);
                com.itextpdf.text.Image imagen = com.itextpdf.text.Image.getInstance(imagenTransmitir);
                imagen.setAlignment(Element.ALIGN_CENTER);
                imagen.scaleAbsoluteHeight(480);
                imagen.scaleAbsoluteWidth(580);
                documento.add(imagen);
                documento.newPage();

            }
            documento.close();
            byte[] fileBytes = new byte[(int) filePDF.length()];
            FileInputStream fis = new FileInputStream(filePDF);

            BufferedInputStream inputStream = new BufferedInputStream(fis);

            inputStream.read(fileBytes);
            inputStream.close();

            if (proceso.wsGuardarDocAntecedente(tipoRcx, idRcx, proceso.getUsuario().getCodOficina(), tipoAntecedente, fileBytes)) {
                JOptionPane.showMessageDialog(null, proceso.getMensaje(), "SRCWApp", JOptionPane.INFORMATION_MESSAGE);
                tfMensajeAnt.setText(proceso.getFechaFormateada(new Date(), "dd/MM/yyyy HH:mm"));
                cancelarAntecedente();
            } else {
                JOptionPane.showMessageDialog(null, proceso.getMensaje(), "SRCWApp", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "SRCWApp", JOptionPane.INFORMATION_MESSAGE);

        }

    }//GEN-LAST:event_pbTransmitirAntActionPerformed

    private void pbIncluirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbIncluirActionPerformed
        if (cantImagen >= 10) {
            JOptionPane.showMessageDialog(null, "Solo puedo incluir hasta 10 imágenes", "SRCWApp", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int resp = JOptionPane.showConfirmDialog(null, "Desea incluir la imagen en la trasmisión?", "SRCWApp", JOptionPane.YES_NO_OPTION);

        if (resp == JOptionPane.NO_OPTION) {
            return;
        }

        imagenesTransmitir.add(cantImagen, imgAntecedente);
        cantImagen = cantImagen + 1;
        jPanelMiniatura.setVisible(true);
        ImageIcon image1;
        ImageIcon icono;

        pbTransmitirAnt.setEnabled(true);
        pbCancelarAnt.setEnabled(true);

        switch (cantImagen) {
            case 1: {
                image1 = new ImageIcon(new ImageIcon(imgAntecedente).getImage().getScaledInstance(pbMin1.getWidth(), pbMin1.getHeight(), Image.SCALE_DEFAULT));
                pbMin1.setIcon(image1);
                jlabelMin1.setSize(700, 600);
                icono = new ImageIcon(new ImageIcon(imgAntecedente).getImage().getScaledInstance(jlabelMin1.getWidth(), jlabelMin1.getHeight(), Image.SCALE_DEFAULT));
                jlabelMin1.setIcon(icono);

                break;
            }
            case 2: {
                image1 = new ImageIcon(new ImageIcon(imgAntecedente).getImage().getScaledInstance(pbMin2.getWidth(), pbMin2.getHeight(), Image.SCALE_DEFAULT));
                pbMin2.setIcon(image1);
                jlabelMin2.setSize(700, 600);
                icono = new ImageIcon(new ImageIcon(imgAntecedente).getImage().getScaledInstance(jlabelMin2.getWidth(), jlabelMin2.getHeight(), Image.SCALE_DEFAULT));
                jlabelMin2.setIcon(icono);
                break;
            }
            case 3: {
                image1 = new ImageIcon(new ImageIcon(imgAntecedente).getImage().getScaledInstance(pbMin3.getWidth(), pbMin3.getHeight(), Image.SCALE_DEFAULT));
                pbMin3.setIcon(image1);
                jlabelMin3.setSize(700, 600);
                icono = new ImageIcon(new ImageIcon(imgAntecedente).getImage().getScaledInstance(jlabelMin3.getWidth(), jlabelMin3.getHeight(), Image.SCALE_DEFAULT));
                jlabelMin3.setIcon(icono);
                break;
            }
            case 4: {
                image1 = new ImageIcon(new ImageIcon(imgAntecedente).getImage().getScaledInstance(pbMin4.getWidth(), pbMin4.getHeight(), Image.SCALE_DEFAULT));
                pbMin4.setIcon(image1);
                jlabelMin4.setSize(700, 600);
                icono = new ImageIcon(new ImageIcon(imgAntecedente).getImage().getScaledInstance(jlabelMin4.getWidth(), jlabelMin4.getHeight(), Image.SCALE_DEFAULT));
                jlabelMin4.setIcon(icono);
                break;
            }
            case 5: {
                image1 = new ImageIcon(new ImageIcon(imgAntecedente).getImage().getScaledInstance(pbMin5.getWidth(), pbMin5.getHeight(), Image.SCALE_DEFAULT));
                pbMin5.setIcon(image1);
                jlabelMin5.setSize(700, 600);
                icono = new ImageIcon(new ImageIcon(imgAntecedente).getImage().getScaledInstance(jlabelMin5.getWidth(), jlabelMin5.getHeight(), Image.SCALE_DEFAULT));
                jlabelMin5.setIcon(icono);
                break;
            }
            case 6: {
                image1 = new ImageIcon(new ImageIcon(imgAntecedente).getImage().getScaledInstance(pbMin6.getWidth(), pbMin6.getHeight(), Image.SCALE_DEFAULT));
                pbMin6.setIcon(image1);
                jlabelMin6.setSize(700, 600);
                icono = new ImageIcon(new ImageIcon(imgAntecedente).getImage().getScaledInstance(jlabelMin6.getWidth(), jlabelMin6.getHeight(), Image.SCALE_DEFAULT));
                jlabelMin6.setIcon(icono);
                break;
            }
            case 7: {
                image1 = new ImageIcon(new ImageIcon(imgAntecedente).getImage().getScaledInstance(pbMin7.getWidth(), pbMin7.getHeight(), Image.SCALE_DEFAULT));
                pbMin7.setIcon(image1);
                jlabelMin7.setSize(700, 600);
                icono = new ImageIcon(new ImageIcon(imgAntecedente).getImage().getScaledInstance(jlabelMin7.getWidth(), jlabelMin7.getHeight(), Image.SCALE_DEFAULT));
                jlabelMin7.setIcon(icono);
                break;
            }
            case 8: {
                image1 = new ImageIcon(new ImageIcon(imgAntecedente).getImage().getScaledInstance(pbMin8.getWidth(), pbMin8.getHeight(), Image.SCALE_DEFAULT));
                pbMin8.setIcon(image1);
                jlabelMin8.setSize(700, 600);
                icono = new ImageIcon(new ImageIcon(imgAntecedente).getImage().getScaledInstance(jlabelMin8.getWidth(), jlabelMin8.getHeight(), Image.SCALE_DEFAULT));
                jlabelMin8.setIcon(icono);
                break;
            }
            case 9: {
                image1 = new ImageIcon(new ImageIcon(imgAntecedente).getImage().getScaledInstance(pbMin9.getWidth(), pbMin9.getHeight(), Image.SCALE_DEFAULT));
                pbMin9.setIcon(image1);
                jlabelMin9.setSize(700, 600);
                icono = new ImageIcon(new ImageIcon(imgAntecedente).getImage().getScaledInstance(jlabelMin9.getWidth(), jlabelMin9.getHeight(), Image.SCALE_DEFAULT));
                jlabelMin9.setIcon(icono);
                break;
            }
            case 10: {
                pbCamaraAnt.setEnabled(false);
                image1 = new ImageIcon(new ImageIcon(imgAntecedente).getImage().getScaledInstance(pbMin10.getWidth(), pbMin10.getHeight(), Image.SCALE_DEFAULT));
                pbMin10.setIcon(image1);
                jlabelMin10.setSize(700, 600);
                icono = new ImageIcon(new ImageIcon(imgAntecedente).getImage().getScaledInstance(jlabelMin10.getWidth(), jlabelMin10.getHeight(), Image.SCALE_DEFAULT));
                jlabelMin10.setIcon(icono);
                break;
            }
            default:
                break;
        }
    }//GEN-LAST:event_pbIncluirActionPerformed

    private void pbCancelarAntActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbCancelarAntActionPerformed
        cancelarAntecedente();
    }//GEN-LAST:event_pbCancelarAntActionPerformed

    private void pbMin6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbMin6ActionPerformed
        if (cantImagen < 6) {
            return;
        }
        JDialog vistaPrevia = new JDialog();
        vistaPrevia.setSize(640, 480);
        vistaPrevia.add(jlabelMin6);
        vistaPrevia.setVisible(true);
        vistaPrevia.setLocation(0, 0);
        canvas.setVisible(false);
    }//GEN-LAST:event_pbMin6ActionPerformed

    private void pbMin7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbMin7ActionPerformed
        if (cantImagen < 7) {
            return;
        }
        JDialog vistaPrevia = new JDialog();
        vistaPrevia.setSize(640, 480);
        vistaPrevia.add(jlabelMin7);
        vistaPrevia.setVisible(true);
        vistaPrevia.setLocation(0, 0);
        canvas.setVisible(false);
    }//GEN-LAST:event_pbMin7ActionPerformed

    private void pbMin8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbMin8ActionPerformed
        if (cantImagen < 8) {
            return;
        }
        JDialog vistaPrevia = new JDialog();
        vistaPrevia.setSize(640, 480);
        vistaPrevia.add(jlabelMin8);
        vistaPrevia.setVisible(true);
        vistaPrevia.setLocation(0, 0);
        canvas.setVisible(false);
    }//GEN-LAST:event_pbMin8ActionPerformed

    private void pbMin9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbMin9ActionPerformed
        if (cantImagen < 9) {
            return;
        }
        JDialog vistaPrevia = new JDialog();
        vistaPrevia.setSize(640, 480);
        vistaPrevia.add(jlabelMin9);
        vistaPrevia.setVisible(true);
        vistaPrevia.setLocation(0, 0);
        canvas.setVisible(false);
    }//GEN-LAST:event_pbMin9ActionPerformed

    private void pbMin10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbMin10ActionPerformed
        if (cantImagen < 10) {
            return;
        }
        JDialog vistaPrevia = new JDialog();
        vistaPrevia.setSize(640, 480);
        vistaPrevia.add(jlabelMin10);
        vistaPrevia.setVisible(true);
        vistaPrevia.setLocation(0, 0);
        canvas.setVisible(false);
    }//GEN-LAST:event_pbMin10ActionPerformed

    private void cmbImplicadoFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_cmbImplicadoFocusGained
        if ((huellaImagenByteDer != null
                || huellaImagenByteIzq != null
                || firmaImagenByte != null
                || huellaImagenBytePlantar != null) && cambiarImplicado == false) {
            JOptionPane.showMessageDialog(null, "No ha transmitido las imágenes capturadas, si selecciona otro implicado estas imágenes se perderán.", "SRCWApp", JOptionPane.WARNING_MESSAGE);
            cambiarImplicado = true;
        }
    }//GEN-LAST:event_cmbImplicadoFocusGained

    private void jRB1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRB1ActionPerformed
        if (jRB1.isSelected()) {
            jRB2.setSelected(false);
        } else {
            jRB2.setSelected(true);
        }
        
        if (jRB1.isSelected()) {
            jTabbedPane2.setTitleAt(0, cmbTipoDedo1.getSelectedItem().toString() + " derecho");
        } else {
            jTabbedPane2.setTitleAt(0, cmbTipoDedo1.getSelectedItem().toString() + " izquierdo");
        }
    }//GEN-LAST:event_jRB1ActionPerformed

    private void cmbTipoDedo1FocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_cmbTipoDedo1FocusGained
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbTipoDedo1FocusGained

    private void cmbTipoDedo1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTipoDedo1ActionPerformed
        if (jRB1.isSelected()) {
            jTabbedPane2.setTitleAt(0, cmbTipoDedo1.getSelectedItem().toString() + " derecho");
        } else {
            jTabbedPane2.setTitleAt(0, cmbTipoDedo1.getSelectedItem().toString() + " izquierdo");
        }
    }//GEN-LAST:event_cmbTipoDedo1ActionPerformed

    private void jRB2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRB2ActionPerformed
        if (jRB2.isSelected()) {
            jRB1.setSelected(false);
        } else {
            jRB1.setSelected(true);
        }
        
        if (jRB1.isSelected()) {
            jTabbedPane2.setTitleAt(0, cmbTipoDedo1.getSelectedItem().toString() + " derecho");
        } else {
            jTabbedPane2.setTitleAt(0, cmbTipoDedo1.getSelectedItem().toString() + " izquierdo");
        }
    }//GEN-LAST:event_jRB2ActionPerformed

    private void tfDifHuellaDerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tfDifHuellaDerActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tfDifHuellaDerActionPerformed

    private void cmbTipoDedo2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTipoDedo2ActionPerformed
        jTabbedPane2.setTitleAt(2, cmbTipoDedo2.getSelectedItem().toString() + " izquierdo");
    }//GEN-LAST:event_cmbTipoDedo2ActionPerformed

    private void cmbTipoDedo2FocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_cmbTipoDedo2FocusGained
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbTipoDedo2FocusGained

    private void cbDifHuellaIzqActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbDifHuellaIzqActionPerformed
        pbCapturarHuellaIzq.setEnabled(!cbDifHuellaIzq.isSelected());
        if (cbDifHuellaIzq.isSelected()) {
            imagenHuellaIzq = null;
            huellaImagenByteIzq = null;
            fingerPrintImageIzq.setImage(imagenHuellaIzq);
            FingerImageIzq.repaint();
            tfDifHuellaIzq.setEditable(true);
            tfDifHuellaIzq.setText("Imposibilidad física de capturar la huella");
            cmbTipoDedo2.setEnabled(false);
        } else {
            tfDifHuellaIzq.setEditable(false);
            tfDifHuellaIzq.setText("");
            cmbTipoDedo2.setEnabled(true);
        }
    }//GEN-LAST:event_cbDifHuellaIzqActionPerformed

    private void jRB4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRB4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jRB4ActionPerformed

    private void jRB3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRB3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jRB3ActionPerformed

    private void pbCapturarHuellaIzqActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pbCapturarHuellaIzqActionPerformed
        try {
            int nWidth, nHeight;
            int option;

            if (!fingerScan.OpenDevice()) {
                JOptionPane.showMessageDialog(null, "El dispositivo no esta conectado", "SRCWApp", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            if (!fingerScan.GetImageSize()) {
                JOptionPane.showMessageDialog(null, fingerScan.GetErrorMessage(), "SRCWApp", JOptionPane.INFORMATION_MESSAGE);
                fingerScan.CloseDevice();
                return;
            }
            nWidth = fingerScan.GetImageWidth();
            nHeight = fingerScan.GetImaegHeight();
            option = 0;
            if (!fingerScan.SetOptions(fingerScan.FTR_OPTIONS_CHECK_FAKE_REPLICA, option)) {
                JOptionPane.showMessageDialog(null, fingerScan.GetErrorMessage(), "SRCWApp", JOptionPane.INFORMATION_MESSAGE);
                fingerScan.CloseDevice();
                return;
            }
            option = fingerScan.FTR_OPTIONS_INVERT_IMAGE;
            if (!fingerScan.SetOptions(fingerScan.FTR_OPTIONS_INVERT_IMAGE, option)) {
                JOptionPane.showMessageDialog(null, fingerScan.GetErrorMessage(), "SRCWApp", JOptionPane.INFORMATION_MESSAGE);
                fingerScan.CloseDevice();
                return;
            }
            //allocate the buffer befoer call GetFrame
            huellaImagenByteIzq = new byte[nWidth * nHeight];
            if (!fingerScan.GetFrame(huellaImagenByteIzq)) {
                JOptionPane.showMessageDialog(null, fingerScan.GetErrorMessage(), "SRCWApp", JOptionPane.INFORMATION_MESSAGE);
                fingerScan.CloseDevice();
                return;
            }
            fingerScan.CloseDevice();
            if (huellaImagenByteIzq != null) {
                imagenHuellaIzq = new BufferedImage(nWidth,
                    nHeight,
                    BufferedImage.TYPE_BYTE_GRAY);
                DataBuffer db1 = imagenHuellaIzq.getRaster().getDataBuffer();
                for (int i = 0; i < db1.getSize(); i++) {
                    db1.setElem(i, huellaImagenByteIzq[i]);
                }
                fingerPrintImageIzq.setImage(imagenHuellaIzq);
                FingerImageIzq.repaint();

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(imagenHuellaIzq, "jpg", baos);
                baos.flush();
                huellaImagenByteIzq = baos.toByteArray();
                baos.close();
            }

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error mientras se capturaba la imagen. " + ex.getMessage(), "SRCWApp", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_pbCapturarHuellaIzqActionPerformed

    private void cancelarAntecedente() {
        cantImagen = 0;
        pbTransmitirAnt.setEnabled(false);
        pbCapturarAnt.setEnabled(false);
        pbCancelarAnt.setEnabled(false);
        pbIncluir.setEnabled(false);
        pbCamaraAnt.setEnabled(true);
        jLabelAnt.setIcon(null);
        jPanelImagen.repaint();
        imagenesTransmitir = new ArrayList<>();
        pbMin1.setIcon(null);
        pbMin2.setIcon(null);
        pbMin3.setIcon(null);
        pbMin4.setIcon(null);
        pbMin5.setIcon(null);
        pbMin6.setIcon(null);
        pbMin7.setIcon(null);
        pbMin8.setIcon(null);
        pbMin9.setIcon(null);
        pbMin10.setIcon(null);
        jlabelMin1.setIcon(null);
        jlabelMin2.setIcon(null);
        jlabelMin3.setIcon(null);
        jlabelMin4.setIcon(null);
        jlabelMin5.setIcon(null);
        jlabelMin6.setIcon(null);
        jlabelMin7.setIcon(null);
        jlabelMin8.setIcon(null);
        jlabelMin9.setIcon(null);
        jlabelMin10.setIcon(null);

        try {
            ejecutar = false;
            canvas.setVisible(false);

            System.gc();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "SRCWApp", JOptionPane.INFORMATION_MESSAGE);

        }
    }

    private void buscarImplicado() {
        if (cmbClaseDoc.getSelectedItem() == null || cmbClaseDoc.getSelectedItem() == null) {
            return;
        }

        if (cmbClaseDoc.getSelectedItem().toString().equals("CEDULA DE CIUDADANÍA")
                && implicadoActual.getImplicado().equals("FR")) {
            tfNombre1.setEditable(false);
            tfNombre2.setEditable(false);
            tfApellido1.setEditable(false);
            tfApellido2.setEditable(false);

            tfNombre1.setText("");
            tfNombre2.setText("");
            tfApellido1.setText("");
            tfApellido2.setText("");

            if (!tfNumDoc.getText().trim().equals("")) {
                if (proceso.wsBuscarAni(tfNumDoc.getText().trim())) {
                    String[] ani = proceso.getMensaje().split("\\|", 4);
                    tfNombre1.setText(ani[0]);
                    tfNombre2.setText(ani[1]);
                    tfApellido1.setText(ani[2]);
                    tfApellido2.setText(ani[3]);
                } else {
                    JOptionPane.showMessageDialog(null, proceso.getMensaje(), "SRCWApp", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            tfNombre1.setEditable(true);
            tfNombre2.setEditable(true);
            tfApellido1.setEditable(true);
            tfApellido2.setEditable(true);
        }

    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(ImagenRcx.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ImagenRcx.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ImagenRcx.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ImagenRcx.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ImagenRcx().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel FingerImageDer;
    private javax.swing.JLabel FingerImageIzq;
    private javax.swing.JLabel LblIcon;
    private javax.swing.JCheckBox cbDifFirma;
    private javax.swing.JCheckBox cbDifHuellaDer;
    private javax.swing.JCheckBox cbDifHuellaIzq;
    private javax.swing.JCheckBox cbDifPlantar;
    private javax.swing.JComboBox<String> cmbClaseDoc;
    private javax.swing.JComboBox<String> cmbImplicado;
    private javax.swing.JComboBox<String> cmbTipoDedo1;
    private javax.swing.JComboBox<String> cmbTipoDedo2;
    private javax.swing.JPanel imagePanel;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabelAnt;
    private javax.swing.JLabel jLabelPlantar;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JPanel jPanelImagen;
    private javax.swing.JPanel jPanelMiniatura;
    private javax.swing.JPanel jPanelPlantar;
    private javax.swing.JRadioButton jRB1;
    private javax.swing.JRadioButton jRB2;
    private javax.swing.JRadioButton jRB3;
    private javax.swing.JRadioButton jRB4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTabbedPane jTabbedPane2;
    private javax.swing.JLabel lbOficina;
    private javax.swing.JLabel lbTipoGrupo;
    private javax.swing.JLabel lbUsuario;
    private javax.swing.JButton pbCamaraAnt;
    private javax.swing.JButton pbCamaraPlantar;
    private javax.swing.JButton pbCancelar;
    private javax.swing.JButton pbCancelarAnt;
    private javax.swing.JButton pbCapturarAnt;
    private javax.swing.JButton pbCapturarFirma;
    private javax.swing.JButton pbCapturarHuellaDer;
    private javax.swing.JButton pbCapturarHuellaIzq;
    private javax.swing.JButton pbCapturarPlantar;
    private javax.swing.JButton pbIncluir;
    private javax.swing.JButton pbMin1;
    private javax.swing.JButton pbMin10;
    private javax.swing.JButton pbMin2;
    private javax.swing.JButton pbMin3;
    private javax.swing.JButton pbMin4;
    private javax.swing.JButton pbMin5;
    private javax.swing.JButton pbMin6;
    private javax.swing.JButton pbMin7;
    private javax.swing.JButton pbMin8;
    private javax.swing.JButton pbMin9;
    private javax.swing.JButton pbTransmitirAnt;
    private javax.swing.JButton pbTransmitirImp;
    private javax.swing.JTextField tfApellido1;
    private javax.swing.JTextField tfApellido2;
    private javax.swing.JTextField tfDifFirma;
    private javax.swing.JTextField tfDifHuellaDer;
    private javax.swing.JTextField tfDifHuellaIzq;
    private javax.swing.JTextField tfDifPlantar;
    private javax.swing.JTextField tfDireccion;
    private javax.swing.JTextField tfDocAntecedente;
    private javax.swing.JTextField tfEstadoAnt;
    private javax.swing.JTextField tfEstadoImp;
    private javax.swing.JTextArea tfMensajeAnt;
    private javax.swing.JTextField tfNombre1;
    private javax.swing.JTextField tfNombre2;
    private javax.swing.JTextField tfNumDoc;
    // End of variables declaration//GEN-END:variables

    class MyIcon implements Icon {

        public MyIcon() {
            m_Image = null;
        }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            if (m_Image != null) {
                g.drawImage(m_Image, x, y, getIconWidth(), getIconHeight(), null);
            } else {
                g.fillRect(x, y, getIconWidth(), getIconHeight());
            }
        }

        public int getIconWidth() {
            return 160;
        }

        public int getIconHeight() {
            return 240;
        }

        public boolean LoadImage(String path) {
            boolean bRetCode = false;
            Image newImg;
            try {
                File f = new File(path);
                newImg = ImageIO.read(f);
                bRetCode = true;
                setImage(newImg);
            } catch (IOException e) {
            }

            return bRetCode;
        }

        public void setImage(Image Img) {
            if (Img != null) {
                m_Image = Img.getScaledInstance(getIconWidth(), getIconHeight(), Image.SCALE_FAST);
            } else {
                m_Image = null;
            }
        }

        private Image m_Image;
    }

    class MyFilter extends javax.swing.filechooser.FileFilter {

        public boolean accept(File file) {
            String filename = file.getName();
            return filename.endsWith(".bmp");
        }

        public String getDescription() {
            return "*.bmp";
        }
    }

    private void onGetSignature() {
        try {

            com.WacomGSS.STU.UsbDevice[] usbDevices = UsbDevice.getUsbDevices();

            if (usbDevices != null && usbDevices.length > 0) {
                SignatureDialog signatureDialog = new SignatureDialog(this,
                        usbDevices[0]);

                signatureDialog.setVisible(true);

                PenData[] penData = signatureDialog.getPenData();
                if (penData != null && penData.length > 0) {
                    // collected data!
                    this.imagenFirma = createImage(penData,
                            signatureDialog.getCapability(),
                            signatureDialog.getInformation());
                    imagePanel.repaint();
                }
                signatureDialog.dispose();

            } else {
                throw new RuntimeException("No USB tablets attached");
            }
        } catch (STUException e) {
            JOptionPane.showMessageDialog(this, e, "Error (STU)",
                    JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e, "Error (RT)",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private Point2D.Float tabletToClient(PenData penData, Capability capability, JPanel panel) {
        // Client means the panel coordinates.
        return new Point2D.Float((float) penData.getX()
                * panel.getWidth() / capability.getTabletMaxX(),
                (float) penData.getY() * panel.getHeight()
                / capability.getTabletMaxY());
    }

    private BufferedImage createImage(PenData[] penData, Capability capability, Information information) {
        BufferedImage bi = new BufferedImage(capability.getScreenWidth(), capability.getScreenHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = (Graphics2D) bi.getGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, bi.getWidth(), bi.getHeight());
        g.setColor(new Color(0, 0, 64, 255));
        g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND));

        for (int i = 1; i < penData.length; i++) {
            PenData p1 = penData[i];
            if (p1.getSw() != 0) {
                Point2D.Float pt1 = tabletToClient(penData[i - 1], capability, imagePanel);
                Point2D.Float pt2 = tabletToClient(penData[i], capability, imagePanel);
                pt1.x = pt1.x * (float) 2.45;
                pt1.y = pt1.y * (float) 2.45;

                pt2.x = pt2.x * (float) 2.45;
                pt2.y = pt2.y * (float) 2.45;

                Shape l = new Line2D.Float(pt1, pt2);
                g.draw(l);
            }
        }

        return bi;

    }

    static class SignatureDialog extends JDialog implements ITabletHandler {

        private static final long serialVersionUID = 1L;

        private Tablet tablet;
        private Capability capability;
        private Information information;

        // In order to simulate buttons, we have our own Button class that
        // stores the bounds and event handler.
        // Using an array of these makes it easy to add or remove buttons as
        // desired.
        private static class Button {

            java.awt.Rectangle bounds; // in Screen coordinates
            String text;
            ActionListener click;

            void performClick() {
                click.actionPerformed(null);
            }
        }

        // The isDown flag is used like this:
        // 0 = up
        // +ve = down, pressed on button number
        // -1 = down, inking
        // -2 = down, ignoring
        private int isDown;

        private List<PenData> penData; // Array of data being stored. This can
        // be subsequently used as desired.

        private Button[] btns; // The array of buttons that we are emulating.

        private JPanel panel;

        private BufferedImage bitmap; // This bitmap that we display on the
        // screen.
        private EncodingMode encodingMode; // How we send the bitmap to the
        // device.
        private byte[] bitmapData; // This is the flattened data of the bitmap
        // that we send to the device.

        private Point2D.Float tabletToClient(PenData penData) {
            // Client means the panel coordinates.
            return new Point2D.Float((float) penData.getX()
                    * this.panel.getWidth() / this.capability.getTabletMaxX(),
                    (float) penData.getY() * this.panel.getHeight()
                    / this.capability.getTabletMaxY());
        }

        private Point2D.Float tabletToScreen(PenData penData) {
            // Screen means LCD screen of the tablet.
            return new Point2D.Float((float) penData.getX()
                    * this.capability.getScreenWidth()
                    / this.capability.getTabletMaxX(), (float) penData.getY()
                    * this.capability.getScreenHeight()
                    / this.capability.getTabletMaxY());
        }

        private Point clientToScreen(Point pt) {
            // client (window) coordinates to LCD screen coordinates.
            // This is needed for converting mouse coordinates into LCD bitmap
            // coordinates as that's
            // what this application uses as the coordinate space for buttons.
            return new Point(
                    Math.round((float) pt.getX()
                            * this.capability.getScreenWidth()
                            / this.panel.getWidth()), Math.round((float) pt
                    .getY()
                    * this.capability.getScreenHeight()
                    / this.panel.getHeight()));
        }

        private void pressOkButton() throws STUException {
            this.setVisible(false);
        }

        private void pressClearButton() throws STUException {
            clearScreen();
        }

        private void pressCancelButton() throws STUException {
            this.setVisible(false);
            this.penData = null;
        }

        private void clearScreen() throws STUException {
            this.tablet.writeImage(this.encodingMode, this.bitmapData);

            this.penData.clear();
            this.isDown = 0;
            this.panel.repaint();
        }

        public void dispose() {
            // Ensure that you correctly disconnect from the tablet, otherwise
            // you are
            // likely to get errors when wanting to connect a second time.
            if (this.tablet != null) {
                try {
                    this.tablet.setInkingMode(InkingMode.Off);
                    this.tablet.setClearScreen();
                } catch (Throwable t) {
                }
                this.tablet.disconnect();
                this.tablet = null;
            }

            super.dispose();
        }

        private void drawCenteredString(Graphics2D gfx, String text, int x,
                int y, int width, int height) {
            FontMetrics fm = gfx.getFontMetrics(gfx.getFont());
            int textHeight = fm.getHeight();
            int textWidth = fm.stringWidth(text);

            int textX = x + (width - textWidth) / 2;
            int textY = y + (height - textHeight) / 2 + fm.getAscent();

            gfx.drawString(text, textX, textY);
        }

        private void drawInk(Graphics2D gfx, PenData pd0, PenData pd1) {
            gfx.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            gfx.setColor(new Color(0, 0, 64, 255));
            gfx.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));

            Point2D.Float pt0 = tabletToClient(pd0);
            Point2D.Float pt1 = tabletToClient(pd1);
            Shape l = new Line2D.Float(pt0, pt1);
            gfx.draw(l);
        }

        private void drawInk(Graphics2D gfx) {
            PenData[] pd = new PenData[0];
            pd = this.penData.toArray(pd);
            for (int i = 1; i < pd.length; ++i) {
                if (pd[i - 1].getSw() != 0 && pd[i].getSw() != 0) {
                    drawInk(gfx, pd[i - 1], pd[i]);
                }
            }
        }

        // Pass in the device you want to connect to!
        public SignatureDialog(Frame frame, UsbDevice usbDevice)
                throws STUException {
            super(frame, true);
            this.setLocation(new Point(0, 0));
            this.setLocationRelativeTo(frame);
            this.panel = new JPanel() {
                private static final long serialVersionUID = 1L;

                @Override
                public void paintComponent(Graphics gfx) {
                    super.paintComponent(gfx);
                    if (bitmap != null) {
                        Image rescaled = bitmap.getScaledInstance(
                                panel.getWidth(), panel.getHeight(),
                                Image.SCALE_SMOOTH);
                        gfx.drawImage(rescaled, 0, 0, null);
                        drawInk((Graphics2D) gfx);
                    }
                }
            };
            this.panel.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    Point pt = clientToScreen(e.getPoint());
                    for (Button btn : SignatureDialog.this.btns) {
                        if (btn.bounds.contains(pt)) {
                            btn.performClick();
                            break;
                        }
                    }
                }
            });

            this.penData = new ArrayList<PenData>();

            try {
                this.tablet = new Tablet();
                // A more sophisticated applications should cycle for a few
                // times as the connection may only be
                // temporarily unavailable for a second or so.
                // For example, if a background process such as Wacom STU
                // Display
                // is running, this periodically updates a slideshow of images
                // to the device.

                int e = tablet.usbConnect(usbDevice, true);
                if (e == 0) {
                    this.capability = tablet.getCapability();
                    this.information = tablet.getInformation();
                } else {
                    throw new RuntimeException(
                            "Failed to connect to USB tablet, error " + e);
                }

                // Set the size of the client window to be actual size,
                // based on the reported DPI of the monitor.
                int screenResolution = this.getToolkit().getScreenResolution();

                Dimension d = new Dimension(this.capability.getTabletMaxX()
                        * screenResolution / 2540,
                        this.capability.getTabletMaxY() * screenResolution
                        / 2540);
                this.panel.setPreferredSize(d);
                this.setLayout(new BorderLayout());
                this.setResizable(false);
                this.add(this.panel);
                this.pack();

                this.btns = new Button[3];
                this.btns[0] = new Button();
                this.btns[1] = new Button();
                this.btns[2] = new Button();

                if (this.tablet.getProductId() != UsbDevice.ProductId_300) {
                    // Place the buttons across the bottom of the screen.

                    int w2 = this.capability.getScreenWidth() / 3;
                    int w3 = this.capability.getScreenWidth() / 3;
                    int w1 = this.capability.getScreenWidth() - w2 - w3;
                    int y = this.capability.getScreenHeight() * 6 / 7;
                    int h = this.capability.getScreenHeight() - y;

                    btns[0].bounds = new java.awt.Rectangle(0, y, w1, h);
                    btns[1].bounds = new java.awt.Rectangle(w1, y, w2, h);
                    btns[2].bounds = new java.awt.Rectangle(w1 + w2, y, w3, h);
                } else {
                    // The STU-300 is very shallow, so it is better to utilise
                    // the buttons to the side of the display instead.

                    int x = this.capability.getScreenWidth() * 3 / 4;
                    int w = this.capability.getScreenWidth() - x;

                    int h2 = this.capability.getScreenHeight() / 3;
                    int h3 = this.capability.getScreenHeight() / 3;
                    int h1 = this.capability.getScreenHeight() - h2 - h3;

                    btns[0].bounds = new java.awt.Rectangle(x, 0, w, h1);
                    btns[1].bounds = new java.awt.Rectangle(x, h1, w, h2);
                    btns[2].bounds = new java.awt.Rectangle(x, h1 + h2, w, h3);
                }
                btns[0].text = "Aceptar";
                btns[1].text = "Limpiar";
                btns[2].text = "Cancelar";
                btns[0].click = new ActionListener() {
                    public void actionPerformed(ActionEvent evt) {
                        try {
                            pressOkButton();
                        } catch (STUException e) {
                            // e
                        }
                    }
                };

                btns[1].click = new ActionListener() {
                    public void actionPerformed(ActionEvent evt) {
                        try {
                            pressClearButton();
                        } catch (STUException e) {
                            // e
                        }
                    }
                };

                btns[2].click = new ActionListener() {
                    public void actionPerformed(ActionEvent evt) {
                        try {
                            pressCancelButton();
                        } catch (STUException e) {
                            // e
                        }
                    }
                };

                byte encodingFlag = ProtocolHelper.simulateEncodingFlag(
                        this.tablet.getProductId(),
                        this.capability.getEncodingFlag());

                boolean useColor = ProtocolHelper
                        .encodingFlagSupportsColor(encodingFlag);

                // Disable color if the bulk driver isn't installed.
                // This isn't necessary, but uploading colour images with out
                // the driver
                // is very slow.
                useColor = useColor && this.tablet.supportsWrite();

                // Calculate the encodingMode that will be used to update the
                // image
                if (useColor) {
                    if (this.tablet.supportsWrite()) {
                        this.encodingMode = EncodingMode.EncodingMode_16bit_Bulk;
                    } else {
                        this.encodingMode = EncodingMode.EncodingMode_16bit;
                    }
                } else {
                    this.encodingMode = EncodingMode.EncodingMode_1bit;
                }

                // Size the bitmap to the size of the LCD screen.
                // This application uses the same bitmap for both the screen and
                // client (window).
                // However, at high DPI, this bitmap will be stretch and it
                // would be better to
                // create individual bitmaps for screen and client at native
                // resolutions.
                this.bitmap = new BufferedImage(
                        this.capability.getScreenWidth(),
                        this.capability.getScreenHeight(),
                        BufferedImage.TYPE_INT_RGB);
                {
                    Graphics2D gfx = bitmap.createGraphics();
                    gfx.setColor(Color.WHITE);
                    gfx.fillRect(0, 0, bitmap.getWidth(), bitmap.getHeight());

                    double fontSize = (this.btns[0].bounds.getHeight() / 2.0); // pixels
                    gfx.setFont(new Font("Arial", Font.PLAIN, (int) fontSize));

                    // Draw the buttons
                    for (Button btn : this.btns) {
                        if (useColor) {
                            gfx.setColor(Color.LIGHT_GRAY);
                            gfx.fillRect((int) btn.bounds.getX(),
                                    (int) btn.bounds.getY(),
                                    (int) btn.bounds.getWidth(),
                                    (int) btn.bounds.getHeight());
                        }
                        gfx.setColor(Color.BLACK);
                        gfx.drawRect((int) btn.bounds.getX(),
                                (int) btn.bounds.getY(),
                                (int) btn.bounds.getWidth(),
                                (int) btn.bounds.getHeight());
                        drawCenteredString(gfx, btn.text,
                                (int) btn.bounds.getX(),
                                (int) btn.bounds.getY(),
                                (int) btn.bounds.getWidth(),
                                (int) btn.bounds.getHeight());
                    }

                    gfx.dispose();
                }

                // Now the bitmap has been created, it needs to be converted to
                // device-native
                // format.
                this.bitmapData = ProtocolHelper.flatten(this.bitmap,
                        this.bitmap.getWidth(), this.bitmap.getHeight(),
                        useColor);

                // If you wish to further optimize image transfer, you can
                // compress the image using
                // the Zlib algorithm.
                boolean useZlibCompression = false;

                if (!useColor && useZlibCompression) {
                    // m_bitmapData = compress_using_zlib(m_bitmapData); //
                    // insert compression here!
                    // m_encodingMode = EncodingMode.EncodingMode_1bit_Zlib;
                }

                // Add the delagate that receives pen data.
                this.tablet.addTabletHandler(this);

                // Initialize the screen
                clearScreen();

                // Enable the pen data on the screen (if not already)
                this.tablet.setInkingMode(InkingMode.On);
            } catch (Throwable t) {
                if (this.tablet != null) {
                    this.tablet.disconnect();
                    this.tablet = null;
                }
                throw t;
            }
        }

        public void onGetReportException(STUException e) {
            JOptionPane.showMessageDialog(this, "Error:" + e,
                    "Error (onGetReportException)", JOptionPane.ERROR_MESSAGE);
            this.tablet.disconnect();
            this.tablet = null;
            this.penData = null;
            this.setVisible(false);
        }

        public void onUnhandledReportData(byte[] data) {
        }

        public void onPenData(PenData penData) {
            Point2D pt = tabletToScreen(penData);

            int btn = 0; // will be +ve if the pen is over a button.
            {
                for (int i = 0; i < this.btns.length; ++i) {
                    if (this.btns[i].bounds.contains(pt)) {
                        btn = i + 1;
                        break;
                    }
                }
            }

            boolean isDown = (penData.getSw() != 0);

            // This code uses a model of four states the pen can be in:
            // down or up, and whether this is the first sample of that state.
            if (isDown) {
                if (this.isDown == 0) {
                    // transition to down
                    if (btn > 0) {
                        // We have put the pen down on a button.
                        // Track the pen without inking on the client.

                        this.isDown = btn;
                    } else {
                        // We have put the pen down somewhere else.
                        // Treat it as part of the signature.

                        this.isDown = -1;
                    }
                } else // already down, keep doing what we're doing!
                // draw
                {
                    if (!this.penData.isEmpty() && this.isDown == -1) {
                        // Draw a line from the previous down point to this down
                        // point.
                        // This is the simplist thing you can do; a more
                        // sophisticated program
                        // can perform higher quality rendering than this!
                        Graphics2D gfx = (Graphics2D) this.panel.getGraphics();
                        drawInk(gfx, this.penData.get(this.penData.size() - 1),
                                penData);
                        gfx.dispose();
                    }
                }

                // The pen is down, store it for use later.
                if (this.isDown == -1) {
                    this.penData.add(penData);
                }
            } else {
                if (this.isDown != 0) {
                    // transition to up
                    if (btn > 0) {
                        // The pen is over a button

                        if (btn == this.isDown) {
                            // The pen was pressed down over the same button as
                            // is was lifted now.
                            // Consider that as a click!
                            this.btns[btn - 1].performClick();
                        }
                    }
                    this.isDown = 0;
                } else {
                    // still up
                }

                // Add up data once we have collected some down data.
                if (!this.penData.isEmpty()) {
                    this.penData.add(penData);
                }
            }

        }

        public void onPenDataOption(PenDataOption penDataOption) {
            onPenData(penDataOption);
        }

        public void onPenDataEncrypted(PenDataEncrypted penDataEncrypted) {
            onPenData(penDataEncrypted.getPenData1());
            onPenData(penDataEncrypted.getPenData2());
        }

        public void onPenDataEncryptedOption(
                PenDataEncryptedOption penDataEncryptedOption) {
            onPenData(penDataEncryptedOption.getPenDataOption1());
            onPenData(penDataEncryptedOption.getPenDataOption2());
        }

        public void onPenDataTimeCountSequence(
                PenDataTimeCountSequence penDataTimeCountSequence) {
            onPenData(penDataTimeCountSequence);
        }

        public void onPenDataTimeCountSequenceEncrypted(
                PenDataTimeCountSequenceEncrypted penDataTimeCountSequenceEncrypted) {
            onPenData(penDataTimeCountSequenceEncrypted);
        }

        public void onEncryptionStatus(EncryptionStatus encryptionStatus) {
        }

        public void onDevicePublicKey(DevicePublicKey devicePublicKey) {
        }

        public PenData[] getPenData() {
            if (this.penData != null) {
                PenData[] arrayPenData = new PenData[0];
                return this.penData.toArray(arrayPenData);
            }
            return null;
        }

        public Information getInformation() {
            if (this.penData != null) {
                return this.information;
            }
            return null;
        }

        public Capability getCapability() {
            if (this.penData != null) {
                return this.capability;
            }
            return null;
        }

    }

    public Proceso getProceso() {
        return proceso;
    }

    public void setProceso(Proceso proceso) {
        this.proceso = proceso;
    }

    public String getTipoRcx() {
        return tipoRcx;
    }

    public void setTipoRcx(String tipoRcx) {
        this.tipoRcx = tipoRcx;
    }

    public String getIdRcx() {
        return idRcx;
    }

    public void setIdRcx(String idRcx) {
        this.idRcx = idRcx;
    }

    public String getTipoAntecedente() {
        return tipoAntecedente;
    }

    public void setTipoAntecedente(String tipoAntecedente) {
        this.tipoAntecedente = tipoAntecedente;
    }

    public String getDescAntecedente() {
        return descAntecedente;
    }

    public void setDescAntecedente(String descAntecedente) {
        this.descAntecedente = descAntecedente;
    }

    public String getEstadoAntecedente() {
        return estadoAntecedente;
    }

    public void setEstadoAntecedente(String estadoAntecedente) {
        this.estadoAntecedente = estadoAntecedente;
    }

    class ActivarCamImp extends Thread {

        public void run() {
            try {

                FrameGrabber grabber = new OpenCVFrameGrabber(0);
                grabber.start();
                opencv_core.IplImage img;

                OpenCVFrameConverter.ToIplImage converter = new OpenCVFrameConverter.ToIplImage();

                while (ejecutar) {
                    finalTime = (System.currentTimeMillis() - initialTime) / 1000;

                    img = converter.convert(grabber.grab());
                    canvas.setCanvasSize(grabber.getImageWidth(), grabber.getImageHeight());
                    canvas.setLocation(0, 0);

                    if (img != null) {
                        canvas.showImage(converter.convert(img));
                    }
                    if (finalTime == 30) {
                        System.out.println("fin de camara: " + finalTime + " seg");
                        ejecutar = false;
                        canvas.dispose();
                        pbCamaraPlantar.setEnabled(true);
                        pbCapturarPlantar.setEnabled(false);
                        cmbImplicado.setEnabled(true);
                        pbTransmitirImp.setEnabled(true);
                        System.gc();
                    }

                }
            } catch (FrameGrabber.Exception ex) {
                Logger.getLogger(ImagenRcx.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    class ActivarCamAnt extends Thread {

        public void run() {
            try {

                FrameGrabber grabber = new OpenCVFrameGrabber(0);
                grabber.start();
                opencv_core.IplImage img;

                OpenCVFrameConverter.ToIplImage converter = new OpenCVFrameConverter.ToIplImage();

                while (ejecutar) {
                    finalTime = (System.currentTimeMillis() - initialTime) / 1000;

                    img = converter.convert(grabber.grab());
                    canvas.setCanvasSize(grabber.getImageWidth(), grabber.getImageHeight());
                    canvas.setLocation(0, 0);

                    if (img != null) {
                        canvas.showImage(converter.convert(img));
                    }
                    if (finalTime == 30) {
                        ejecutar = false;
                        canvas.dispose();
                        pbCamaraAnt.setEnabled(true);
                        pbCapturarAnt.setEnabled(false);
                        System.gc();
                    }

                }
            } catch (FrameGrabber.Exception ex) {
                Logger.getLogger(ImagenRcx.class.getName()).log(Level.SEVERE, null, ex);
            }
        }

    }

    private class Registro {

        private String implicado;
        private String claseDoc;
        private String numDoc;
        private String nombre1;
        private String nombre2;
        private String apellido1;
        private String apellido2;
        private byte[] firma;
        private String difFirma;
        private byte[] HuellaDer;
        private String difHuellaDer;
        private byte[] HuellaIzq;
        private String difHuellaIzq;
        private byte[] HuellaPlan;
        private String difHuellaPlan;
        private String domicilio;
        private String estado;

        public Registro() {
        }

        public String getImplicado() {
            return implicado;
        }

        public void setImplicado(String implicado) {
            this.implicado = implicado;
        }

        public String getClaseDoc() {
            return claseDoc;
        }

        public void setClaseDoc(String claseDoc) {
            this.claseDoc = claseDoc;
        }

        public String getNumDoc() {
            return numDoc;
        }

        public void setNumDoc(String numDoc) {
            numDoc = numDoc.equals("null") ? "" : numDoc;
            this.numDoc = numDoc;
        }

        public String getNombre1() {
            return nombre1;
        }

        public void setNombre1(String nombre1) {
            nombre1 = nombre1.equals("null") ? "" : nombre1;
            this.nombre1 = nombre1;
        }

        public String getNombre2() {
            return nombre2;
        }

        public void setNombre2(String nombre2) {
            nombre2 = nombre2.equals("null") ? "" : nombre2;
            this.nombre2 = nombre2;
        }

        public String getApellido1() {
            return apellido1;
        }

        public void setApellido1(String apellido1) {
            apellido1 = apellido1.equals("null") ? "" : apellido1;
            this.apellido1 = apellido1;
        }

        public String getApellido2() {
            return apellido2;
        }

        public void setApellido2(String apellido2) {
            apellido2 = apellido2.equals("null") ? "" : apellido2;
            this.apellido2 = apellido2;
        }

        public byte[] getFirma() {
            return firma;
        }

        public void setFirma(byte[] firma) {
            this.firma = firma;
        }

        public String getDifFirma() {
            return difFirma;
        }

        public void setDifFirma(String difFirma) {
            this.difFirma = difFirma;
        }

        public byte[] getHuellaDer() {
            return HuellaDer;
        }

        public void setHuellaDer(byte[] HuellaDer) {
            this.HuellaDer = HuellaDer;
        }

        public String getDifHuellaDer() {
            return difHuellaDer;
        }

        public void setDifHuellaDer(String difHuellaDer) {
            this.difHuellaDer = difHuellaDer;
        }

        public byte[] getHuellaIzq() {
            return HuellaIzq;
        }

        public void setHuellaIzq(byte[] HuellaIzq) {
            this.HuellaIzq = HuellaIzq;
        }

        public String getDifHuellaIzq() {
            return difHuellaIzq;
        }

        public void setDifHuellaIzq(String difHuellaIzq) {
            this.difHuellaIzq = difHuellaIzq;
        }

        public byte[] getHuellaPlan() {
            return HuellaPlan;
        }

        public void setHuellaPlan(byte[] HuellaPlan) {
            this.HuellaPlan = HuellaPlan;
        }

        public String getDifHuellaPlan() {
            return difHuellaPlan;
        }

        public void setDifHuellaPlan(String difHuellaPlan) {
            this.difHuellaPlan = difHuellaPlan;
        }

        public String getDomicilio() {
            return domicilio;
        }

        public void setDomicilio(String domicilio) {
            this.domicilio = domicilio;
        }

        public String getEstado() {
            return estado;
        }

        public void setEstado(String estado) {
            this.estado = estado;
        }

    }

}
