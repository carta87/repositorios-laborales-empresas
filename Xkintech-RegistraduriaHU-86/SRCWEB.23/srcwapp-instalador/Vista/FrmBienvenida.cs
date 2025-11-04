using InstaladorSRCW.Control;
using System;
using System.Windows.Forms;

//Autor: Santiago Polo
//Fecha:  2019-10-19
namespace InstaladorSRCW.Vista
{
    /// <summary>
    /// Formulario inicial de la aplicación.
    /// </summary>
    public partial class FrmBienvenida : Form
    {
        /// <summary>
        /// Constructor que inicializa el formulario.
        /// </summary>
        public FrmBienvenida()
        {
            InitializeComponent();
        }

        private void Bienvenida_Load(object sender, EventArgs e)
        {
            this.Text = Properties.Settings.Default.TITULO_INSTALADOR + " " + Properties.Settings.Default.VERSION_INSTALADOR;
            if (!Utilidades.EsAdministrador())
            {
                MessageBox.Show("Debe ejecutar este programa como administrador", "Error de permisos", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                this.btnSiguiente.Enabled = false;
            }
        }

        /// <summary>
        /// Llama al método que verifica si ya esta instaldo visual c++ y muestra el formulario
        /// de instalación.
        /// </summary>
        /// <param name="sender"></param>
        /// <param name="e"></param>
        private void BtnSiguiente_Click(object sender, EventArgs e)
        {
            ((Button)sender).Enabled = false;
            Instalacion ins = new Instalacion();
            ins.VerificarVisualC();
            FrmInstalacion inst = new FrmInstalacion();
            inst.Show();
            this.Hide();
        }
    }
}