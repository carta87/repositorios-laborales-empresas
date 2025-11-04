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
            this.lblTipoSO = new System.Windows.Forms.Label();
            this.btnFinalizar = new System.Windows.Forms.Button();
            this.lblAccesoDirectoCreado = new System.Windows.Forms.Label();
            this.btnCrearAccesoDirecto = new System.Windows.Forms.Button();
            this.lblAppInstalada = new System.Windows.Forms.Label();
            this.btnInstalarApp = new System.Windows.Forms.Button();
            this.LibreriasAccesoDirecto = new System.Windows.Forms.Label();
            this.lblApp = new System.Windows.Forms.Label();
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
            this.lblInstalacion.Size = new System.Drawing.Size(230, 36);
            this.lblInstalacion.TabIndex = 0;
            this.lblInstalacion.Text = "INSTALACIÓN";
            // 
            // lblTipoSO
            // 
            this.lblTipoSO.AutoSize = true;
            this.lblTipoSO.Font = new System.Drawing.Font("Tahoma", 11.25F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.lblTipoSO.Location = new System.Drawing.Point(252, 100);
            this.lblTipoSO.Margin = new System.Windows.Forms.Padding(4, 0, 4, 0);
            this.lblTipoSO.Name = "lblTipoSO";
            this.lblTipoSO.Size = new System.Drawing.Size(285, 23);
            this.lblTipoSO.TabIndex = 7;
            this.lblTipoSO.Text = "Sistema Operativo de xx bits";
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
            // lblAccesoDirectoCreado
            // 
            this.lblAccesoDirectoCreado.BackColor = System.Drawing.Color.Azure;
            this.lblAccesoDirectoCreado.BorderStyle = System.Windows.Forms.BorderStyle.FixedSingle;
            this.lblAccesoDirectoCreado.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Regular, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.lblAccesoDirectoCreado.Location = new System.Drawing.Point(185, 413);
            this.lblAccesoDirectoCreado.Name = "lblAccesoDirectoCreado";
            this.lblAccesoDirectoCreado.Size = new System.Drawing.Size(396, 26);
            this.lblAccesoDirectoCreado.TabIndex = 52;
            this.lblAccesoDirectoCreado.Text = "No instalado";
            this.lblAccesoDirectoCreado.TextAlign = System.Drawing.ContentAlignment.MiddleCenter;
            // 
            // btnCrearAccesoDirecto
            // 
            this.btnCrearAccesoDirecto.Enabled = false;
            this.btnCrearAccesoDirecto.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.btnCrearAccesoDirecto.Location = new System.Drawing.Point(597, 413);
            this.btnCrearAccesoDirecto.Margin = new System.Windows.Forms.Padding(4);
            this.btnCrearAccesoDirecto.Name = "btnCrearAccesoDirecto";
            this.btnCrearAccesoDirecto.Size = new System.Drawing.Size(112, 27);
            this.btnCrearAccesoDirecto.TabIndex = 48;
            this.btnCrearAccesoDirecto.Text = "Instalar";
            this.btnCrearAccesoDirecto.UseVisualStyleBackColor = true;
            this.btnCrearAccesoDirecto.Click += new System.EventHandler(this.BtnCrearAccesoDirecto_Click);
            // 
            // lblAppInstalada
            // 
            this.lblAppInstalada.BackColor = System.Drawing.Color.Azure;
            this.lblAppInstalada.BorderStyle = System.Windows.Forms.BorderStyle.FixedSingle;
            this.lblAppInstalada.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Regular, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.lblAppInstalada.Location = new System.Drawing.Point(185, 369);
            this.lblAppInstalada.Name = "lblAppInstalada";
            this.lblAppInstalada.Size = new System.Drawing.Size(396, 26);
            this.lblAppInstalada.TabIndex = 51;
            this.lblAppInstalada.Text = "No instalado";
            this.lblAppInstalada.TextAlign = System.Drawing.ContentAlignment.MiddleCenter;
            // 
            // btnInstalarApp
            // 
            this.btnInstalarApp.Enabled = false;
            this.btnInstalarApp.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.btnInstalarApp.Location = new System.Drawing.Point(597, 368);
            this.btnInstalarApp.Margin = new System.Windows.Forms.Padding(4);
            this.btnInstalarApp.Name = "btnInstalarApp";
            this.btnInstalarApp.Size = new System.Drawing.Size(112, 27);
            this.btnInstalarApp.TabIndex = 47;
            this.btnInstalarApp.Text = "Instalar";
            this.btnInstalarApp.UseVisualStyleBackColor = true;
            this.btnInstalarApp.Click += new System.EventHandler(this.btnInstalarApp_Click);
            // 
            // LibreriasAccesoDirecto
            // 
            this.LibreriasAccesoDirecto.AutoSize = true;
            this.LibreriasAccesoDirecto.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.LibreriasAccesoDirecto.Location = new System.Drawing.Point(32, 416);
            this.LibreriasAccesoDirecto.Margin = new System.Windows.Forms.Padding(4, 0, 4, 0);
            this.LibreriasAccesoDirecto.Name = "LibreriasAccesoDirecto";
            this.LibreriasAccesoDirecto.Size = new System.Drawing.Size(137, 21);
            this.LibreriasAccesoDirecto.TabIndex = 50;
            this.LibreriasAccesoDirecto.Text = "Acceso Directo";
            // 
            // lblApp
            // 
            this.lblApp.AutoSize = true;
            this.lblApp.Font = new System.Drawing.Font("Tahoma", 9.75F, System.Drawing.FontStyle.Bold, System.Drawing.GraphicsUnit.Point, ((byte)(0)));
            this.lblApp.Location = new System.Drawing.Point(31, 374);
            this.lblApp.Margin = new System.Windows.Forms.Padding(4, 0, 4, 0);
            this.lblApp.Name = "lblApp";
            this.lblApp.Size = new System.Drawing.Size(159, 21);
            this.lblApp.TabIndex = 49;
            this.lblApp.Text = "Aplicativo Cliente";
            // 
            // FrmInstalacion
            // 
            this.AutoScaleDimensions = new System.Drawing.SizeF(10F, 20F);
            this.AutoScaleMode = System.Windows.Forms.AutoScaleMode.Font;
            this.BackColor = System.Drawing.Color.White;
            this.ClientSize = new System.Drawing.Size(727, 511);
            this.Controls.Add(this.lblAccesoDirectoCreado);
            this.Controls.Add(this.btnCrearAccesoDirecto);
            this.Controls.Add(this.lblAppInstalada);
            this.Controls.Add(this.btnInstalarApp);
            this.Controls.Add(this.LibreriasAccesoDirecto);
            this.Controls.Add(this.btnFinalizar);
            this.Controls.Add(this.lblTipoSO);
            this.Controls.Add(this.panel1);
            this.Controls.Add(this.lblApp);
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
        private System.Windows.Forms.Label lblTipoSO;
        private System.Windows.Forms.Button btnFinalizar;
        private System.Windows.Forms.Label lblAccesoDirectoCreado;
        private System.Windows.Forms.Button btnCrearAccesoDirecto;
        private System.Windows.Forms.Label lblAppInstalada;
        private System.Windows.Forms.Button btnInstalarApp;
        private System.Windows.Forms.Label LibreriasAccesoDirecto;
        private System.Windows.Forms.Label lblApp;
    }
}