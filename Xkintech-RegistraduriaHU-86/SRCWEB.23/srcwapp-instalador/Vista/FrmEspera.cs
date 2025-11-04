using System.Windows.Forms;

//Autor: Santiago Polo
//Fecha:  2019-10-19
namespace InstaladorSRCW.Vista
{
    /// <summary>
    /// Formulario que muestra una animación mientras se realiza un proceso.
    /// </summary>
    public partial class FrmEspera : Form
    {
        /// <summary>
        /// Constructor que inicializa el formulario.
        /// </summary>
        public FrmEspera()
        {
            InitializeComponent();
        }

        /// <summary>
        /// Cambia el mensaje que se muestra.
        /// </summary>
        /// <param name="mensaje">El mensaje ha mostrar.</param>
        public void SetLblTitulo(string mensaje)
        {
            this.LblTitulo.Text = mensaje;
        }

        /// <summary>
        /// Cambia el título del formulario.
        /// </summary>
        /// <param name="titulo">El titulo a mostrar.</param>
        public void SetTitulo(string titulo)
        {
            this.Text = titulo;
        }

    }
}
