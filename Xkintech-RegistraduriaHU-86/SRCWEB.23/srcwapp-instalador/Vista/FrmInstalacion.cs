using InstaladorSRCW.Control;
using System;
using System.IO;
using System.Threading.Tasks;
using System.Windows.Forms;
using System.Drawing;
using Newtonsoft.Json;
using System.Collections.Generic;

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

        private dynamic Json;
        private List<Button> botones = new List<Button>();
        private List<Label> labels = new List<Label>();
        private List<string> instalados = new List<string>();

        /// <summary>
        /// Constructor que incializa el formulario.
        /// Se verifica el tipo de sistema operativo y se coloca el título correspondiente.
        /// Llama a los métodos VerificarProgramasInstalados(), UsuarioDesinstalaApp() y PuedeInstalarApp().
        /// </summary>
        /// <see cref="VerificarProgramasInstalados"/>
        /// <see cref="VerificarAppInstalada"/>
        public FrmInstalacion()
        {
            InitializeComponent();
            this.instalacion = new Instalacion();
            this.descargas = new Descargas();
            this.lblTipoSO.Text = "Sistema Operativo de " + (Environment.Is64BitOperatingSystem ? "64" : "32") + " Bits";
            if (CargarArchivo())
            {
                VerificarProgramasInstalados();
                VerificarAppInstalada();
                CambiarEstadoBotonInstalarApp();
            }
            else
            {
                btnFinalizar.Enabled = true;
            }
        }

        private bool CargarArchivo()
        {
            try
            {
                // Leer el archivo JSON
                string json = File.ReadAllText("archivo.json");

                // Deserializar el archivo JSON en un objeto
                Json = JsonConvert.DeserializeObject(json);

                int x = 30;
                int y = 140;
                foreach (var button in Json)
                {
                    var newTitle = new Label();
                    newTitle.Text = button.nombre;
                    newTitle.Location = new Point(x, y);
                    newTitle.Size = new Size(159, 25);
                    newTitle.AutoSize = true;
                    this.Controls.Add(newTitle);
                    var newButton = new Button();
                    var newLabel = new Label();
                    newLabel.Text = "No instalado";
                    newLabel.Location = new Point(x + 155, y); 
                    newLabel.Size = new Size(395, 25);
                    newLabel.BackColor = Color.Azure;
                    newLabel.BorderStyle = BorderStyle.FixedSingle;
                    newLabel.Font = new Font("Tahoma", 9.75F, FontStyle.Regular,GraphicsUnit.Point, ((byte)(0)));
                    newLabel.TextAlign = ContentAlignment.MiddleCenter;
                    this.Controls.Add(newLabel);
                    newButton.Text = "Instalar";
                    newButton.Name = button.nombre;
                    newButton.Click += (s, e) => Instalar_Click(newButton,newLabel);
                    newButton.Location = new Point(x + 567, y);
                    newButton.Size = new Size(112, 25);
                    newButton.Margin = new Padding(4);
                    this.Controls.Add(newButton);
                    botones.Add(newButton);
                    labels.Add(newLabel);
                    y += 40;
                }
                this.lblApp.Size = new Size(159, 25);
                this.lblAppInstalada.Size = new Size(395, 25);
                this.btnInstalarApp.Size = new Size(112, 25);
                this.lblApp.Location = new Point(x, y);
                this.lblAppInstalada.Location = new Point(x + 155, y);
                this.btnInstalarApp.Location = new Point(x + 567, y);
                y += 40;
                this.LibreriasAccesoDirecto.Size = new Size(159, 25);
                this.lblAccesoDirectoCreado.Size = new Size(395, 25);
                this.btnCrearAccesoDirecto.Size = new Size(112, 25);
                this.LibreriasAccesoDirecto.Location = new Point(x, y);
                this.lblAccesoDirectoCreado.Location = new Point(x + 155, y);
                this.btnCrearAccesoDirecto.Location = new Point(x + 567, y);
                y += 40;
                this.btnFinalizar.Size = new Size(112, 25);
                this.btnFinalizar.Location = new Point(x + 567, y);
                this.Size = new Size(x + 715, y+75);
            }
            catch (Exception ex)
            {
                MessageBox.Show("Error al leer el archivo de propiedades", "Error de instalador", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                return false;
            }
            return true;
        }

        private void Instalar_Click(Button boton,Label label)
        {
            dynamic objeto = BuscarJson(boton.Name);
            bool programa = this.instalacion.DescargarInstalar(objeto);
            if (programa)
            {
                MarcarCamposYaInstalados(boton, label);
                string convertir = objeto.variableEntorno;
                bool entorno = bool.Parse(convertir);
                if (entorno)
                {
                    this.instalacion.CrearVariableEntornoJRE(objeto);
                }
                instalados.Add(objeto.nombre+"");
                CambiarEstadoBotonInstalarApp();
            }
        }

        private object BuscarJson(string name)
        {
            foreach (var button in Json)
            {
                if(button.nombre == name)
                {
                    return button;
                }
            }
            return null;
        }
        
        /*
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
        */
        
        /*
        private void BtnInstalarVisualC_Click(object sender, EventArgs e)
        {
            this.VisualCInstalado = this.instalacion.DescargarInstalar("VISUALC");
            if (this.VisualCInstalado)
            {
                MarcarCamposYaInstalados(this.btnInstalarVisualC, this.lblVisualCInstalado);
                CambiarEstadoBotonInstalarApp();
            }
        }
        */
        /*
        private void BtnInstalarFutronic_Click(object sender, EventArgs e)
        {
            this.FtrInstalado = this.instalacion.DescargarInstalar("FTR");
            if (this.FtrInstalado)
            {
                MarcarCamposYaInstalados(this.btnInstalarFutronic, this.lblFutronicInstalado);
                CambiarEstadoBotonInstalarApp();
            }
        }
        */
        /*
        private void BtnInstalarWacomDriver_Click(object sender, EventArgs e)
        {
            this.WacomDriverInstalado = this.instalacion.DescargarInstalar("WACON_DRIVER");
            if (this.WacomDriverInstalado)
            {
                MarcarCamposYaInstalados(this.btnInstalarWacomDriver, this.lblWaconDriverInstalado);
                CambiarEstadoBotonInstalarApp();
            }
        }
        */
        /*
        private void BtnInstalarWaconSDK_Click(object sender, EventArgs e)
        {
            this.WacomSDKInstalado = this.instalacion.DescargarInstalar("WACON_SDK");
            if (this.WacomSDKInstalado)
            {
                MarcarCamposYaInstalados(this.btnInstalarWaconSDK, this.lblWaconSDKInstalado);
                CambiarEstadoBotonInstalarApp();
            }
        }
        */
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

            int contador = 0;
            int barra = 0;
            int progreso = (100 / botones.Count);

            foreach (var objeto in Json)
            {
                string nombre = "" + objeto.nombreInstalado;
                barra = barra + progreso;
                bool instalado = VerificarProgramaInstalado(nombre,frmEsperando, barra, contador, contador);
                if (instalado)
                {
                    instalados.Add(nombre);
                }
                contador++;
            }
            
            /*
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
            */
            frmEsperando.Invoke(new MethodInvoker(frmEsperando.Dispose));
        }

        /// <summary>
        /// Verifica si la app ya se encuentra instalada
        /// y si el usuario desea borrarla.
        /// </summary>
        /// <see cref="Instalacion.ExisteApp"/>
        /// <see cref="Instalacion.BorrarApp"/>
        /// <see cref="Instalacion.ExisteAccesoDirecto"/>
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
        /// <param name="botonId">El boton a deshabilitar.</param>
        /// <param name="labelId">El label a modificar.</param>
        private Boolean VerificarProgramaInstalado(string programa, FrmProgreso frmProgreso, int progreso, int botonId, int labelId)// Button boton, Label label)
        {
            Button boton = botones[botonId];
            Label label = labels[labelId];
            dynamic objeto = BuscarJson(boton.Name);
            string nombreInstalado = objeto.nombreInstalado;
            Task<Boolean> taskVerificando = Task.Factory.StartNew(() => this.instalacion.CheckProgramaInstalado(nombreInstalado));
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
            this.btnInstalarApp.Enabled = !this.instalacion.ExisteApp() && todoInstalado();
        }
        
        private void finalizarEstado()
        {
            if (todoInstalado())
            {
                btnFinalizar.Enabled = true;
                btnFinalizar.BackColor = Color.FromArgb(0,102,102);
                btnFinalizar.ForeColor = Color.FromArgb(255, 255, 255);
            }
        }

        private bool todoInstalado()
        {
            if (botones.Count == instalados.Count)
            {
                return true;
            }
            return false;
        }

        private void Finalizar_Click(object sender, EventArgs e)
        {
            this.Close();
        }

        private void btnInstalarApp_Click(object sender, EventArgs e)
        {
            if (this.instalacion.InstalarApp())
            {
                MarcarCamposYaInstalados(this.btnInstalarApp, this.lblAppInstalada);
                this.btnCrearAccesoDirecto.Enabled = true;
            }
        }
    }
}
