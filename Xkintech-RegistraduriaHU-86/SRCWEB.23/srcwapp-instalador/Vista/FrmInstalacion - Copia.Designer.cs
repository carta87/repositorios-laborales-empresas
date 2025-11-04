using System;

namespace InstaladorSRCW
{
    partial class FrmInstalacion
    {
        /// <summary>
        /// Required designer variable.
        /// </summary>
        private System.ComponentModel.IContainer components = null;

        /// <summary>
        /// Clean up any resources being used.
        /// </summary>
        /// <param name="disposing">true if managed resources should be disposed; otherwise, false.</param>
        protected override void Dispose(bool disposing)
        {
            if (disposing && (components != null))
            {
                components.Dispose();
            }
            base.Dispose(disposing);
        }

        #region Windows Form Designer generated code

        /// <summary>
        /// Required method for Designer support - do not modify
        /// the contents of this method with the code editor.
        /// </summary>
        private void InitializeComponent()
        {
            System.ComponentModel.ComponentResourceManager resources = new System.ComponentModel.ComponentResourceManager(typeof(FrmInstalacion));
            this.panel1 = new System.Windows.Forms.Panel();
            this.lblInstalacion = new System.Windows.Forms.Label();
            this.btnInstalarJava = new System.Windows.Forms.Button();
            this.lblJava = new System.Windows.Forms.Label();
            this.lblTipoSO = new System.Windows.Forms.Label();
            this.lblApp = new System.Windows.Forms.Label();
            this.lblFutronic = new System.Windows.Forms.Label();
            this.lblVisualC = new System.Windows.Forms.Label();
            this.lblWacomDriver = new System.Windows.Forms.Label();
            this.lblWacomSDK = new System.Windows.Forms.Label();
            this.LibreriasAccesoDirecto = new System.Windows.Forms.Label();
            this.lblJavaInstalado = new System.Windows.Forms.Label();
            this.lblAppInstalada = new System.Windows.Forms.Label();
            this.btnInstalarApp = new System.Windows.Forms.Button();
            this.lblVisualCInstalado = new System.Windows.Forms.Label();
            this.btnInstalarVisualC = new System.Windows.Forms.Button();
            this.lblWaconDriverInstalado = new System.Windows.Forms.Label();
            this.btnInstalarWacomDriver = new System.Windows.Forms.Button();
            this.lblFutronicInstalado = new System.Windows.Forms.Label();
            this.btnInstalarFutronic = new System.Windows.Forms.Button();
            this.lblWaconSDKInstalado = new System.Windows.Forms.Label();
            this.btnInstalarWaconSDK = new System.Windows.Forms.Button();
            this.lblAccesoDirectoCreado = new System.Windows.Forms.Label();
            this.btnCrearAccesoDirecto = new System.Windows.Forms.Button();
            this.btnFinalizar = new System.Windows.Forms.Button();
            this.panel1.SuspendLayout();
            this.SuspendLayout();
            // 
            // panel1
            // 
            this.panel1.BackColor = System.Drawing.Color.FromArgb(((int)(((byte)(0)))), ((int)(((byte)(102)))), ((int)(((byte)(102)))));
            this.panel1.Controls.Add(this.lblInstalacion);
            this.panel1.Location = new System.Drawing.Point(-8, 15);
            this.panel1.Margin = new System.Windows.Forms.Padding(4);
            this.panel1.Name = "panel1";
            this.panel1.Size = new System.Drawing.Size(736, 62);
            this.panel1.TabIndex = 2;
            // 
            // lblInstalacion
            // 
            this.lblInstalacion.AutoSize = true;
            this.lblInstalacion.BackColor = System.Drawing.Color.FromArgb(((int)(((byte)(0)))), ((int)(((byte)(102)))), ((int)(((byte)(102)))));
            this.lblInstalacion.FlatStyle = System.Windows.Forms.FlatStyle.Flat;
            this.lblInstalacion.Font = new System.Drawing.Font("Tahoma", 18F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.lblInstalacion.ForeColor = System.Drawing.Color.White;
            this.lblInstalacion.Location = new System.Drawing.Point(276, 14);
            this.lblInstalacion.Margin = new System.Windows.Forms.Padding(4, 0, 4, 0);
            this.lblInstalacion.Name = "lblInstalacion";
            this.lblInstalacion.Size = new System.Drawing.Size(185, 29);
            this.lblInstalacion.TabIndex = 0;
            this.lblInstalacion.Text = "INSTALACIÓN";
            // 
            // btnInstalarJava
            // 
            this.btnInstalarJava.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.btnInstalarJava.Location = new System.Drawing.Point(597, 136);
            this.btnInstalarJava.Margin = new System.Windows.Forms.Padding(4);
            this.btnInstalarJava.Name = "btnInstalarJava";
            this.btnInstalarJava.Size = new System.Drawing.Size(112, 27);
            this.btnInstalarJava.TabIndex = 2;
            this.btnInstalarJava.Text = "Instalar";
            this.btnInstalarJava.UseVisualStyleBackColor = true;
            this.btnInstalarJava.Click += new System.EventHandler(this.BtnJavaInstalar_Click);
            // 
            // lblJava
            // 
            this.lblJava.AutoSize = true;
            this.lblJava.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.lblJava.Location = new System.Drawing.Point(137, 141);
            this.lblJava.Margin = new System.Windows.Forms.Padding(4, 0, 4, 0);
            this.lblJava.Name = "lblJava";
            this.lblJava.Size = new System.Drawing.Size(38, 16);
            this.lblJava.TabIndex = 4;
            this.lblJava.Text = "Java";
            // 
            // lblTipoSO
            // 
            this.lblTipoSO.AutoSize = true;
            this.lblTipoSO.Font = new System.Drawing.Font("Tahoma", 11.25F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.lblTipoSO.Location = new System.Drawing.Point(252, 100);
            this.lblTipoSO.Margin = new System.Windows.Forms.Padding(4, 0, 4, 0);
            this.lblTipoSO.Name = "lblTipoSO";
            this.lblTipoSO.Size = new System.Drawing.Size(223, 18);
            this.lblTipoSO.TabIndex = 7;
            this.lblTipoSO.Text = "Sistema Operativo de xx bits";
            // 
            // lblApp
            // 
            this.lblApp.AutoSize = true;
            this.lblApp.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.lblApp.Location = new System.Drawing.Point(56, 353);
            this.lblApp.Margin = new System.Windows.Forms.Padding(4, 0, 4, 0);
            this.lblApp.Name = "lblApp";
            this.lblApp.Size = new System.Drawing.Size(120, 16);
            this.lblApp.TabIndex = 9;
            this.lblApp.Text = "Aplicativo Cliente";
            // 
            // lblFutronic
            // 
            this.lblFutronic.AutoSize = true;
            this.lblFutronic.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.lblFutronic.Location = new System.Drawing.Point(16, 226);
            this.lblFutronic.Margin = new System.Windows.Forms.Padding(4, 0, 4, 0);
            this.lblFutronic.Name = "lblFutronic";
            this.lblFutronic.Size = new System.Drawing.Size(153, 16);
            this.lblFutronic.TabIndex = 12;
            this.lblFutronic.Text = "Futronic FS 88H-Driver";
            // 
            // lblVisualC
            // 
            this.lblVisualC.AutoSize = true;
            this.lblVisualC.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.lblVisualC.Location = new System.Drawing.Point(92, 183);
            this.lblVisualC.Margin = new System.Windows.Forms.Padding(4, 0, 4, 0);
            this.lblVisualC.Name = "lblVisualC";
            this.lblVisualC.Size = new System.Drawing.Size(80, 16);
            this.lblVisualC.TabIndex = 15;
            this.lblVisualC.Text = "Visual C++";
            // 
            // lblWacomDriver
            // 
            this.lblWacomDriver.AutoSize = true;
            this.lblWacomDriver.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.lblWacomDriver.Location = new System.Drawing.Point(40, 272);
            this.lblWacomDriver.Margin = new System.Windows.Forms.Padding(4, 0, 4, 0);
            this.lblWacomDriver.Name = "lblWacomDriver";
            this.lblWacomDriver.Size = new System.Drawing.Size(130, 16);
            this.lblWacomDriver.TabIndex = 18;
            this.lblWacomDriver.Text = "Wacom-STU-Driver";
            // 
            // lblWacomSDK
            // 
            this.lblWacomSDK.AutoSize = true;
            this.lblWacomSDK.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.lblWacomSDK.Location = new System.Drawing.Point(52, 312);
            this.lblWacomSDK.Margin = new System.Windows.Forms.Padding(4, 0, 4, 0);
            this.lblWacomSDK.Name = "lblWacomSDK";
            this.lblWacomSDK.Size = new System.Drawing.Size(115, 16);
            this.lblWacomSDK.TabIndex = 21;
            this.lblWacomSDK.Text = "Wacom-STU-SDK";
            // 
            // LibreriasAccesoDirecto
            // 
            this.LibreriasAccesoDirecto.AutoSize = true;
            this.LibreriasAccesoDirecto.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.LibreriasAccesoDirecto.Location = new System.Drawing.Point(67, 396);
            this.LibreriasAccesoDirecto.Margin = new System.Windows.Forms.Padding(4, 0, 4, 0);
            this.LibreriasAccesoDirecto.Name = "LibreriasAccesoDirecto";
            this.LibreriasAccesoDirecto.Size = new System.Drawing.Size(106, 16);
            this.LibreriasAccesoDirecto.TabIndex = 27;
            this.LibreriasAccesoDirecto.Text = "Acceso Directo";
            // 
            // lblJavaInstalado
            // 
            this.lblJavaInstalado.BackColor = System.Drawing.Color.Azure;
            this.lblJavaInstalado.BorderStyle = System.Windows.Forms.BorderStyle.FixedSingle;
            this.lblJavaInstalado.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Regular, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.lblJavaInstalado.Location = new System.Drawing.Point(188, 136);
            this.lblJavaInstalado.Name = "lblJavaInstalado";
            this.lblJavaInstalado.Size = new System.Drawing.Size(396, 26);
            this.lblJavaInstalado.TabIndex = 29;
            this.lblJavaInstalado.Text = "No instalado";
            this.lblJavaInstalado.TextAlign = System.Drawing.ContentAlignment.MiddleCenter;
            // 
            // lblAppInstalada
            // 
            this.lblAppInstalada.BackColor = System.Drawing.Color.Azure;
            this.lblAppInstalada.BorderStyle = System.Windows.Forms.BorderStyle.FixedSingle;
            this.lblAppInstalada.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Regular, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.lblAppInstalada.Location = new System.Drawing.Point(188, 348);
            this.lblAppInstalada.Name = "lblAppInstalada";
            this.lblAppInstalada.Size = new System.Drawing.Size(396, 26);
            this.lblAppInstalada.TabIndex = 32;
            this.lblAppInstalada.Text = "No instalado";
            this.lblAppInstalada.TextAlign = System.Drawing.ContentAlignment.MiddleCenter;
            // 
            // btnInstalarApp
            // 
            this.btnInstalarApp.Enabled = false;
            this.btnInstalarApp.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.btnInstalarApp.Location = new System.Drawing.Point(597, 347);
            this.btnInstalarApp.Margin = new System.Windows.Forms.Padding(4);
            this.btnInstalarApp.Name = "btnInstalarApp";
            this.btnInstalarApp.Size = new System.Drawing.Size(112, 27);
            this.btnInstalarApp.TabIndex = 1;
            this.btnInstalarApp.Text = "Instalar";
            this.btnInstalarApp.UseVisualStyleBackColor = true;
            this.btnInstalarApp.Click += new System.EventHandler(this.BtnInstalarApp_Click);
            // 
            // lblVisualCInstalado
            // 
            this.lblVisualCInstalado.BackColor = System.Drawing.Color.Azure;
            this.lblVisualCInstalado.BorderStyle = System.Windows.Forms.BorderStyle.FixedSingle;
            this.lblVisualCInstalado.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Regular, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.lblVisualCInstalado.Location = new System.Drawing.Point(187, 178);
            this.lblVisualCInstalado.Name = "lblVisualCInstalado";
            this.lblVisualCInstalado.Size = new System.Drawing.Size(396, 26);
            this.lblVisualCInstalado.TabIndex = 35;
            this.lblVisualCInstalado.Text = "No instalado";
            this.lblVisualCInstalado.TextAlign = System.Drawing.ContentAlignment.MiddleCenter;
            // 
            // btnInstalarVisualC
            // 
            this.btnInstalarVisualC.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.btnInstalarVisualC.Location = new System.Drawing.Point(596, 178);
            this.btnInstalarVisualC.Margin = new System.Windows.Forms.Padding(4);
            this.btnInstalarVisualC.Name = "btnInstalarVisualC";
            this.btnInstalarVisualC.Size = new System.Drawing.Size(112, 27);
            this.btnInstalarVisualC.TabIndex = 3;
            this.btnInstalarVisualC.Text = "Instalar";
            this.btnInstalarVisualC.UseVisualStyleBackColor = true;
            this.btnInstalarVisualC.Click += new System.EventHandler(this.BtnInstalarVisualC_Click);
            // 
            // lblWaconDriverInstalado
            // 
            this.lblWaconDriverInstalado.BackColor = System.Drawing.Color.Azure;
            this.lblWaconDriverInstalado.BorderStyle = System.Windows.Forms.BorderStyle.FixedSingle;
            this.lblWaconDriverInstalado.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Regular, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.lblWaconDriverInstalado.Location = new System.Drawing.Point(188, 266);
            this.lblWaconDriverInstalado.Name = "lblWaconDriverInstalado";
            this.lblWaconDriverInstalado.Size = new System.Drawing.Size(396, 26);
            this.lblWaconDriverInstalado.TabIndex = 39;
            this.lblWaconDriverInstalado.Text = "No instalado";
            this.lblWaconDriverInstalado.TextAlign = System.Drawing.ContentAlignment.MiddleCenter;
            // 
            // btnInstalarWacomDriver
            // 
            this.btnInstalarWacomDriver.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.btnInstalarWacomDriver.Location = new System.Drawing.Point(597, 266);
            this.btnInstalarWacomDriver.Margin = new System.Windows.Forms.Padding(4);
            this.btnInstalarWacomDriver.Name = "btnInstalarWacomDriver";
            this.btnInstalarWacomDriver.Size = new System.Drawing.Size(112, 27);
            this.btnInstalarWacomDriver.TabIndex = 5;
            this.btnInstalarWacomDriver.Text = "Instalar";
            this.btnInstalarWacomDriver.UseVisualStyleBackColor = true;
            this.btnInstalarWacomDriver.Click += new System.EventHandler(this.BtnInstalarWacomDriver_Click);
            // 
            // lblFutronicInstalado
            // 
            this.lblFutronicInstalado.BackColor = System.Drawing.Color.Azure;
            this.lblFutronicInstalado.BorderStyle = System.Windows.Forms.BorderStyle.FixedSingle;
            this.lblFutronicInstalado.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Regular, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.lblFutronicInstalado.Location = new System.Drawing.Point(187, 221);
            this.lblFutronicInstalado.Name = "lblFutronicInstalado";
            this.lblFutronicInstalado.Size = new System.Drawing.Size(396, 26);
            this.lblFutronicInstalado.TabIndex = 37;
            this.lblFutronicInstalado.Text = "No instalado";
            this.lblFutronicInstalado.TextAlign = System.Drawing.ContentAlignment.MiddleCenter;
            // 
            // btnInstalarFutronic
            // 
            this.btnInstalarFutronic.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.btnInstalarFutronic.Location = new System.Drawing.Point(596, 221);
            this.btnInstalarFutronic.Margin = new System.Windows.Forms.Padding(4);
            this.btnInstalarFutronic.Name = "btnInstalarFutronic";
            this.btnInstalarFutronic.Size = new System.Drawing.Size(112, 27);
            this.btnInstalarFutronic.TabIndex = 4;
            this.btnInstalarFutronic.Text = "Instalar";
            this.btnInstalarFutronic.UseVisualStyleBackColor = true;
            this.btnInstalarFutronic.Click += new System.EventHandler(this.BtnInstalarFutronic_Click);
            // 
            // lblWaconSDKInstalado
            // 
            this.lblWaconSDKInstalado.BackColor = System.Drawing.Color.Azure;
            this.lblWaconSDKInstalado.BorderStyle = System.Windows.Forms.BorderStyle.FixedSingle;
            this.lblWaconSDKInstalado.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Regular, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.lblWaconSDKInstalado.Location = new System.Drawing.Point(188, 306);
            this.lblWaconSDKInstalado.Name = "lblWaconSDKInstalado";
            this.lblWaconSDKInstalado.Size = new System.Drawing.Size(396, 26);
            this.lblWaconSDKInstalado.TabIndex = 41;
            this.lblWaconSDKInstalado.Text = "No instalado";
            this.lblWaconSDKInstalado.TextAlign = System.Drawing.ContentAlignment.MiddleCenter;
            // 
            // btnInstalarWaconSDK
            // 
            this.btnInstalarWaconSDK.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.btnInstalarWaconSDK.Location = new System.Drawing.Point(597, 306);
            this.btnInstalarWaconSDK.Margin = new System.Windows.Forms.Padding(4);
            this.btnInstalarWaconSDK.Name = "btnInstalarWaconSDK";
            this.btnInstalarWaconSDK.Size = new System.Drawing.Size(112, 27);
            this.btnInstalarWaconSDK.TabIndex = 6;
            this.btnInstalarWaconSDK.Text = "Instalar";
            this.btnInstalarWaconSDK.UseVisualStyleBackColor = true;
            this.btnInstalarWaconSDK.Click += new System.EventHandler(this.BtnInstalarWaconSDK_Click);
            // 
            // lblAccesoDirectoCreado
            // 
            this.lblAccesoDirectoCreado.BackColor = System.Drawing.Color.Azure;
            this.lblAccesoDirectoCreado.BorderStyle = System.Windows.Forms.BorderStyle.FixedSingle;
            this.lblAccesoDirectoCreado.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Regular, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.lblAccesoDirectoCreado.Location = new System.Drawing.Point(188, 392);
            this.lblAccesoDirectoCreado.Name = "lblAccesoDirectoCreado";
            this.lblAccesoDirectoCreado.Size = new System.Drawing.Size(396, 26);
            this.lblAccesoDirectoCreado.TabIndex = 45;
            this.lblAccesoDirectoCreado.Text = "No instalado";
            this.lblAccesoDirectoCreado.TextAlign = System.Drawing.ContentAlignment.MiddleCenter;
            // 
            // btnCrearAccesoDirecto
            // 
            this.btnCrearAccesoDirecto.Enabled = false;
            this.btnCrearAccesoDirecto.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.btnCrearAccesoDirecto.Location = new System.Drawing.Point(597, 392);
            this.btnCrearAccesoDirecto.Margin = new System.Windows.Forms.Padding(4);
            this.btnCrearAccesoDirecto.Name = "btnCrearAccesoDirecto";
            this.btnCrearAccesoDirecto.Size = new System.Drawing.Size(112, 27);
            this.btnCrearAccesoDirecto.TabIndex = 8;
            this.btnCrearAccesoDirecto.Text = "Instalar";
            this.btnCrearAccesoDirecto.UseVisualStyleBackColor = true;
            this.btnCrearAccesoDirecto.Click += new System.EventHandler(this.BtnCrearAccesoDirecto_Click);
            // 
            // btnFinalizar
            // 
            this.btnFinalizar.BackColor = System.Drawing.Color.Transparent;
            this.btnFinalizar.Enabled = false;
            this.btnFinalizar.ForeColor = System.Drawing.Color.Black;
            this.btnFinalizar.Location = new System.Drawing.Point(597, 448);
            this.btnFinalizar.Name = "btnFinalizar";
            this.btnFinalizar.Size = new System.Drawing.Size(112, 35);
            this.btnFinalizar.TabIndex = 46;
            this.btnFinalizar.Text = "Finalizar";
            this.btnFinalizar.UseVisualStyleBackColor = false;
            this.btnFinalizar.Click += new System.EventHandler(this.Finalizar_Click);
            // 
            // FrmInstalacion
            // 
            this.AutoScaleDimensions = new System.Drawing.SizeF(9F, 16F);
            this.AutoScaleMode = System.Windows.Forms.AutoScaleMode.Font;
            this.BackColor = System.Drawing.Color.White;
            this.ClientSize = new System.Drawing.Size(727, 511);
            this.Controls.Add(this.btnFinalizar);
            this.Controls.Add(this.lblAccesoDirectoCreado);
            this.Controls.Add(this.btnCrearAccesoDirecto);
            this.Controls.Add(this.lblWaconSDKInstalado);
            this.Controls.Add(this.btnInstalarWaconSDK);
            this.Controls.Add(this.lblWaconDriverInstalado);
            this.Controls.Add(this.btnInstalarWacomDriver);
            this.Controls.Add(this.lblFutronicInstalado);
            this.Controls.Add(this.btnInstalarFutronic);
            this.Controls.Add(this.lblVisualCInstalado);
            this.Controls.Add(this.btnInstalarVisualC);
            this.Controls.Add(this.lblAppInstalada);
            this.Controls.Add(this.btnInstalarApp);
            this.Controls.Add(this.lblJavaInstalado);
            this.Controls.Add(this.LibreriasAccesoDirecto);
            this.Controls.Add(this.lblWacomSDK);
            this.Controls.Add(this.lblWacomDriver);
            this.Controls.Add(this.lblVisualC);
            this.Controls.Add(this.lblFutronic);
            this.Controls.Add(this.lblApp);
            this.Controls.Add(this.lblTipoSO);
            this.Controls.Add(this.lblJava);
            this.Controls.Add(this.btnInstalarJava);
            this.Controls.Add(this.panel1);
            this.Font = new System.Drawing.Font("Microsoft Sans Serif", 9.75F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.Icon = ((System.Drawing.Icon)(resources.GetObject("$this.Icon")));
            this.Margin = new System.Windows.Forms.Padding(4);
            this.Name = "FrmInstalacion";
            this.StartPosition = System.Windows.Forms.FormStartPosition.CenterScreen;
            this.Load += new System.EventHandler(this.FrmInstalacion_Load);
            this.panel1.ResumeLayout(false);
            this.panel1.PerformLayout();
            this.ResumeLayout(false);
            this.PerformLayout();

        }

        #endregion

        private System.Windows.Forms.Panel panel1;
        private System.Windows.Forms.Label lblInstalacion;
        private System.Windows.Forms.Button btnInstalarJava;
        private System.Windows.Forms.Label lblJava;
        private System.Windows.Forms.Label lblTipoSO;
        private System.Windows.Forms.Label lblFutronic;
        private System.Windows.Forms.Label lblApp;
        private System.Windows.Forms.Label lblJavaInstalado;
        private System.Windows.Forms.Label LibreriasAccesoDirecto;
        private System.Windows.Forms.Label lblWacomSDK;
        private System.Windows.Forms.Label lblWacomDriver;
        private System.Windows.Forms.Label lblVisualC;
        private System.Windows.Forms.Label lblWaconSDKInstalado;
        private System.Windows.Forms.Button btnInstalarWaconSDK;
        private System.Windows.Forms.Label lblWaconDriverInstalado;
        private System.Windows.Forms.Button btnInstalarWacomDriver;
        private System.Windows.Forms.Label lblFutronicInstalado;
        private System.Windows.Forms.Button btnInstalarFutronic;
        private System.Windows.Forms.Label lblVisualCInstalado;
        private System.Windows.Forms.Button btnInstalarVisualC;
        private System.Windows.Forms.Label lblAppInstalada;
        private System.Windows.Forms.Button btnInstalarApp;
        private System.Windows.Forms.Label lblAccesoDirectoCreado;
        private System.Windows.Forms.Button btnCrearAccesoDirecto;
        private System.Windows.Forms.Button btnFinalizar;
    }
}