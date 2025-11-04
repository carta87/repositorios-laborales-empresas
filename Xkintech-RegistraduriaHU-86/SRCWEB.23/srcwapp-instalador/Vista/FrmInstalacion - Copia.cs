using InstaladorSRCW.Control;
using System;
using System.IO;
using System.Threading.Tasks;
using System.Windows.Forms;
using System.Drawing;
using Newtonsoft.Json;

//Autor: Santiago Polo
//Fecha:  2019-10-19
namespace InstaladorSRCW
{
    /// <summary>
    /// Formulario utilizado para instalar los programas.
    /// </summary>
    public partial class FrmInstalacion : Form
    {
        private readonly Instalacion instalacion;
        private readonly Descargas descargas;

        private Boolean JavaInstalado;
        private Boolean FtrInstalado;
        private Boolean VisualCInstalado;
        private Boolean WacomDriverInstalado;
        private Boolean WacomSDKInstalado;
        private object archivo;

        /// <summary>
        /// Constructor que incializa el formulario.
        /// Se verifica el tipo de sistema operativo y se coloca el título correspondiente.
        /// Llama a los métodos VerificarProgramasInstalados(), UsuarioDesinstalaApp() y PuedeInstalarApp().
        /// </summary>
        /// <see cref="VerificarProgramasInstalados"/>
        /// <see cref="VerificarAppInstalada"/>
        /// <see cref="Instalacion.PuedeInstalarApp"/>
        public FrmInstalacion()
        {
            InitializeComponent();
            this.instalacion = new Instalacion();
            this.descargas = new Descargas();
            this.lblTipoSO.Text = "Sistema Operativo de " + (Environment.Is64BitOperatingSystem ? "64" : "32") + " Bits";
            CargarArchivo();
            VerificarProgramasInstalados();
            VerificarAppInstalada();
            CambiarEstadoBotonInstalarApp();
        }

        private void CargarArchivo()
        {
            // Leer el archivo JSON
            string json = File.ReadAllText("archivo.json");

            // Deserializar el archivo JSON en un objeto
            dynamic buttons = JsonConvert.DeserializeObject(json);

            // Crear botones dinámicamente
            int y = 50;
            foreach (var button in buttons)
            {
                var newButton = new Button();
                newButton.Text = button.nombre;
                newButton.Location = new System.Drawing.Point(50, y);
                newButton.Click += (s, e) => Instalar_Click(button);
                this.Controls.Add(newButton);
                y += 50;
            }
        }

        private void Instalar_Click(dynamic objeto)
        {
            this.JavaInstalado = this.instalacion.DescargarInstalar((objeto.nombre+""));
            if (this.JavaInstalado)
            {
                MarcarCamposYaInstalados(this.btnInstalarJava, this.lblJavaInstalado);
                if (objeto.variableEntorno)
                {
                    this.instalacion.CrearVariableEntornoJRE();
                }
                CambiarEstadoBotonInstalarApp();
            }
        }

        private void BtnJavaInstalar_Click(object sender, EventArgs e)
        {
            this.JavaInstalado = this.instalacion.DescargarInstalar("JAVA");
            if (this.JavaInstalado)
            {
                MarcarCamposYaInstalados(this.btnInstalarJava, this.lblJavaInstalado);
                this.instalacion.CrearVariableEntornoJRE();
                CambiarEstadoBotonInstalarApp();
            }
        }

        private void BtnInstalarApp_Click(object sender, EventArgs e)
        {
            if (this.instalacion.InstalarApp())
            {
                MarcarCamposYaInstalados(this.btnInstalarApp, this.lblAppInstalada);
                this.btnCrearAccesoDirecto.Enabled = true;
            }
        }

        private void BtnInstalarVisualC_Click(object sender, EventArgs e)
        {
            this.VisualCInstalado = this.instalacion.DescargarInstalar("VISUALC");
            if (this.VisualCInstalado)
            {
                MarcarCamposYaInstalados(this.btnInstalarVisualC, this.lblVisualCInstalado);
                CambiarEstadoBotonInstalarApp();
            }
        }

        private void BtnInstalarFutronic_Click(object sender, EventArgs e)
        {
            this.FtrInstalado = this.instalacion.DescargarInstalar("FTR");
            if (this.FtrInstalado)
            {
                MarcarCamposYaInstalados(this.btnInstalarFutronic, this.lblFutronicInstalado);
                CambiarEstadoBotonInstalarApp();
            }
        }

        private void BtnInstalarWacomDriver_Click(object sender, EventArgs e)
        {
            this.WacomDriverInstalado = this.instalacion.DescargarInstalar("WACON_DRIVER");
            if (this.WacomDriverInstalado)
            {
                MarcarCamposYaInstalados(this.btnInstalarWacomDriver, this.lblWaconDriverInstalado);
                CambiarEstadoBotonInstalarApp();
            }
        }

        private void BtnInstalarWaconSDK_Click(object sender, EventArgs e)
        {
            this.WacomSDKInstalado = this.instalacion.DescargarInstalar("WACON_SDK");
            if (this.WacomSDKInstalado)
            {
                MarcarCamposYaInstalados(this.btnInstalarWaconSDK, this.lblWaconSDKInstalado);
                CambiarEstadoBotonInstalarApp();
            }
        }

        private void BtnCrearAccesoDirecto_Click(object sender, EventArgs e)
        {
            var rutaApp = System.IO.Path.Combine(Properties.Settings.Default.RUTA_LOCAL,
                    Properties.Settings.Default.SRCW_APP);
            
            if (this.instalacion.CrearAccesoDirectoEscritorio(Properties.Settings.Default.SRCW_APP_ACCESO_DIRECTO,
                rutaApp, "Acceso directo SrcwApp"))
            {
                MarcarCamposYaInstalados(this.btnCrearAccesoDirecto, this.lblAccesoDirectoCreado);
                finalizarEstado();

            }
        }

        /// <summary>
        /// Verifica que programas estan instalados e inhabilita los campos de aquellos que ya lo estan.
        /// </summary>
        private void VerificarProgramasInstalados()
        {

            FrmProgreso frmEsperando = new FrmProgreso();
            frmEsperando.GetBarraProgreso().Maximum = 100;
            frmEsperando.GetBarraProgreso().Value = 0;
            Task taskCargando = Task.Factory.StartNew(frmEsperando.ShowDialog);

            /*contador=0;
             for que recorra todas las pocisiones del json
             contador=contador+(100/objeto.size())
             objeto[1].instalado = VerificarProgramaInstalado(objeto[1].nombre,
             frmEsperando, contador, this.btnInstalarJava, this.lblJavaInstalado);
            */

            this.JavaInstalado = VerificarProgramaInstalado("JAVA",
                frmEsperando,20, this.btnInstalarJava, this.lblJavaInstalado);

            this.FtrInstalado = VerificarProgramaInstalado("FTR",
                frmEsperando, 40, this.btnInstalarFutronic, this.lblFutronicInstalado);

            this.VisualCInstalado = VerificarProgramaInstalado("VISUALC",
                frmEsperando, 60, this.btnInstalarVisualC, this.lblVisualCInstalado);

            this.WacomDriverInstalado = VerificarProgramaInstalado("WACON_DRIVER",
                frmEsperando, 80, this.btnInstalarWacomDriver, this.lblWaconDriverInstalado);

            this.WacomSDKInstalado = VerificarProgramaInstalado("WACON_SDK",
                frmEsperando, 100, this.btnInstalarWaconSDK, this.lblWaconSDKInstalado);

            frmEsperando.Invoke(new MethodInvoker(frmEsperando.Dispose));
        }

        /// <summary>
        /// Verifica si la app ya se encuentra instalada
        /// y si el usuario desea borrarla.
        /// </summary>
        /// <see cref="Instalacion.ExisteApp"/>
        /// <see cref="Instalacion.BorrarApp"/>
        /// <see cref="Instalacion.ExisteAccesoDirecto"/>
        /// <see cref="Instalacion.PuedeInstalarApp"/>
        private void VerificarAppInstalada()
        {
            if (this.instalacion.ExisteApp())
            {
                bool appBorrada = this.instalacion.BorrarApp();

                if (!appBorrada)
                {
                    MarcarCamposYaInstalados(this.btnInstalarApp, this.lblAppInstalada);
                    if (this.instalacion.ExisteAccesoDirecto())
                    {
                        MarcarCamposYaInstalados(this.btnCrearAccesoDirecto, this.lblAccesoDirectoCreado);
                    }
                    else
                    {
                        this.btnCrearAccesoDirecto.Enabled = true;
                    }
                }
                else
                {
                    CambiarEstadoBotonInstalarApp();
                }
            }
            else
            {
                CambiarEstadoBotonInstalarApp();
            }
            
        }

        /// <summary>
        /// Deshabilita el botón de instalación.
        /// Cambia el color del label y el texto a instalado.
        /// </summary>
        /// <param name="boton">El botón a deshabilitar.</param>
        /// <param name="label">El label a modificar.</param>
        private void MarcarCamposYaInstalados(Button boton, Label label)
        {
            boton.Enabled = false;
            label.BackColor = System.Drawing.Color.LightGreen;
            label.Text = "Instalado";
        }

        private void Form1_FormClosing(object sender, System.ComponentModel.CancelEventArgs e)
        {
            Application.Exit();
        }

        private void FrmInstalacion_Load(object sender, EventArgs e)
        {
            this.Text = Properties.Settings.Default.TITULO_INSTALADOR + " " + Properties.Settings.Default.VERSION_INSTALADOR;
            this.FormClosing += new FormClosingEventHandler(Form1_FormClosing);
        }

        /// <summary>
        /// Verifica que un programas este instalado y en caso de estarlo inhabilita el boton y modifica el label correspondiente.
        /// Actualiza la barra de progreso.
        /// </summary>
        /// <param name="programa">El nombre del programa.</param>
        /// <param name="frmProgreso">Una referencia a la clase FrmProgreso</param>
        /// <param name="progreso">Un entero con el valor que se le asignara a la barra de progreso.</param>
        /// <param name="boton">El boton a deshabilitar.</param>
        /// <param name="label">El label a modificar.</param>
        private Boolean VerificarProgramaInstalado(string programa, FrmProgreso frmProgreso, int progreso, Button boton, Label label)
        {
            Task<Boolean> taskVerificando = Task.Factory.StartNew(() => this.instalacion.CheckProgramaInstalado(Utilidades.GetNombreProgramaInstalado(programa)));
            taskVerificando.Wait();
            var instalado = taskVerificando.Result;
            if (instalado)
            {
                boton.Enabled = false;
                label.BackColor = System.Drawing.Color.LightGreen;
                label.Text = "Instalado";
                frmProgreso.Invoke(new MethodInvoker(() => frmProgreso.SetBarraProgresoValue(progreso)));
            }
            taskVerificando.Dispose();
            return instalado;
        }

        /// <summary>
        /// Cambia el estado del botón instalar app.
        /// </summary>
        private void CambiarEstadoBotonInstalarApp()
        {
            //recorrer el json en el campo obligatorio y hacer and para saber si ya es posible instalar la app
            this.btnInstalarApp.Enabled = !this.instalacion.ExisteApp()
                    && this.JavaInstalado
                    && this.FtrInstalado
                    && this.VisualCInstalado
                    && this.WacomDriverInstalado
                    && this.WacomSDKInstalado;
        }
        private void finalizarEstado()
        {
            if (!btnInstalarJava.Enabled && !btnInstalarApp.Enabled &&
               !btnCrearAccesoDirecto.Enabled && !btnInstalarFutronic.Enabled &&
               !btnInstalarVisualC.Enabled && !btnInstalarWacomDriver.Enabled && !btnInstalarWaconSDK.Enabled)
            {
                btnFinalizar.Enabled = true;
                btnFinalizar.BackColor = Color.FromArgb(0,102,102);
                btnFinalizar.ForeColor = Color.FromArgb(255, 255, 255);
            }
        }
        private void Finalizar_Click(object sender, EventArgs e)
        {
            this.Close();
        }
    }
}
