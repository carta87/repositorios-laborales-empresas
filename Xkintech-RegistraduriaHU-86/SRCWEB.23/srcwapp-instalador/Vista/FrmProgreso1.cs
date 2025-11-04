using System;
using System.Windows.Forms;

//Autor: Santiago Polo
//Fecha:  2019-10-19
namespace InstaladorSRCW
{
    /// <summary>
    /// Formulario que muestra la barra de progreso de detección de programas instalados.
    /// </summary>
    public partial class FrmProgreso : Form
    {
        /// <summary>
        /// Constructor que inicializa el formulario.
        /// </summary>
        public FrmProgreso()
        {
            InitializeComponent();
        }

        /// <summary>
        /// 
        /// </summary>
        /// <returns></returns>
        public ProgressBar GetBarraProgreso()
        {
            return this.progressBar1;
        }

        /// <summary>
        /// 
        /// </summary>
        /// <param name="valor"></param>
        public void SetBarraProgresoValue(int valor)
        {
            this.progressBar1.Value = valor;
            this.progressBar1.PerformStep();
            this.progressBar1.Refresh();
        }
    }
}
