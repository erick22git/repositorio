using System;
using System.Collections.Generic;
using System.Drawing;
using System.IO;
using System.Net;
using System.Text;
using System.Web.Script.Serialization;
using System.Windows.Forms;

namespace WindowsFormsApp1
{
    public partial class Form1 : Form
    {
        const string API = "http://localhost:3000/api";

        string token = "";
        bool ciValidado = false;
        TextBox txtMatricula, txtPassword, txtCi, txtNombre, txtDiagnostico, txtMedicamento, txtCantidad, txtIndicaciones, txtResultado;
        ListBox lstMedicamentos;
        Label lblMedico, lblSegip;
        readonly List<Dictionary<string, object>> medicamentos = new List<Dictionary<string, object>>();

        public Form1()
        {
            InitializeComponent();
            ArmarPantalla();
        }

        void ArmarPantalla()
        {
            Text = "Modulo del Medico - Recetas en linea";
            ClientSize = new Size(640, 560);

            txtMatricula = Caja("Matricula", 10, 10, "MED-100");
            txtPassword = Caja("Password", 10, 40, "123456");
            txtPassword.PasswordChar = '*';
            Boton("Iniciar sesion", 380, 8, (s, e) => Ejecutar(IniciarSesion));
            lblMedico = new Label { Location = new Point(380, 43), AutoSize = true };
            Controls.Add(lblMedico);

            txtCi = Caja("CI paciente", 10, 85, "");
            txtCi.TextChanged += (s, e) => { ciValidado = false; lblSegip.Text = ""; };
            Boton("Verificar en SEGIP", 380, 83, (s, e) => Ejecutar(VerificarSegip));
            lblSegip = new Label { Location = new Point(510, 88), AutoSize = true };
            Controls.Add(lblSegip);
            txtNombre = Caja("Nombre", 10, 115, "");
            txtDiagnostico = Caja("Diagnostico", 10, 145, "");

            txtMedicamento = Caja("Medicamento", 10, 185, "");
            txtCantidad = Caja("Cantidad", 10, 215, "");
            txtIndicaciones = Caja("Indicaciones", 10, 245, "");
            Boton("Agregar medicamento", 380, 213, (s, e) => Ejecutar(AgregarMedicamento));
            lstMedicamentos = new ListBox { Location = new Point(110, 280), Size = new Size(380, 80) };
            Controls.Add(lstMedicamentos);

            Boton("Emitir receta (REST)", 110, 370, (s, e) => Ejecutar(Emitir));
            Boton("Recetas del CI", 240, 370, (s, e) => Ejecutar(RecetasDelPaciente));

            txtResultado = new TextBox { Multiline = true, ReadOnly = true, ScrollBars = ScrollBars.Vertical,
                                         Location = new Point(10, 410), Size = new Size(620, 140) };
            Controls.Add(txtResultado);
        }

        TextBox Caja(string titulo, int x, int y, string valor)
        {
            Controls.Add(new Label { Text = titulo, Location = new Point(x, y + 3), AutoSize = true });
            var t = new TextBox { Location = new Point(x + 100, y), Width = 260, Text = valor };
            Controls.Add(t);
            return t;
        }

        void Boton(string texto, int x, int y, EventHandler accion)
        {
            var b = new Button { Text = texto, Location = new Point(x, y), Width = 125 };
            b.Click += accion;
            Controls.Add(b);
        }

        void Ejecutar(Func<string> accion)
        {
            try { txtResultado.Text = accion(); }
            catch (WebException ex)
            {
                var r = ex.Response as HttpWebResponse;
                if (r == null) { txtResultado.Text = "El servidor no respondio: " + ex.Message; return; }
                string cuerpo = new StreamReader(r.GetResponseStream()).ReadToEnd();
                txtResultado.Text = "Error " + (int)r.StatusCode + ": " + Mensaje(cuerpo);
            }
            catch (Exception ex) { txtResultado.Text = "Error: " + ex.Message; }
        }

        static string Mensaje(string json)
        {
            try
            {
                var d = new JavaScriptSerializer().Deserialize<Dictionary<string, object>>(json);
                if (d.ContainsKey("mensaje")) return d["mensaje"].ToString();
                if (d.ContainsKey("message")) return d["message"].ToString();
            }
            catch { }
            return json;
        }

        WebClient Web()
        {
            var w = new WebClient { Encoding = Encoding.UTF8 };
            w.Headers["Accept"] = "application/json";
            w.Headers["Content-Type"] = "application/json";
            if (token != "") w.Headers["Authorization"] = "Bearer " + token;
            return w;
        }

        string IniciarSesion()
        {
            string r = Web().UploadString(API + "/login", "POST",
                new JavaScriptSerializer().Serialize(new { matricula = txtMatricula.Text, password = txtPassword.Text }));
            var d = new JavaScriptSerializer().Deserialize<Dictionary<string, object>>(r);
            token = d["token"].ToString();
            var m = (Dictionary<string, object>)d["medico"];
            lblMedico.Text = m["nombre"].ToString();
            return "Sesion iniciada";
        }

        string VerificarSegip()
        {
            var segip = new srSegip.SegipSoapClient();
            ciValidado = segip.verificarCI(txtCi.Text.Trim());
            lblSegip.Text = ciValidado ? "CI VALIDO" : "CI NO EXISTE";
            lblSegip.ForeColor = ciValidado ? Color.Green : Color.Red;
            return ciValidado ? "SEGIP: el CI es valido, puede emitir la receta" : "SEGIP: el CI no existe, no se puede emitir la receta";
        }

        string AgregarMedicamento()
        {
            int cantidad;
            if (txtMedicamento.Text.Trim() == "") return "Escriba el medicamento";
            if (!int.TryParse(txtCantidad.Text, out cantidad) || cantidad <= 0) return "La cantidad debe ser un numero mayor a 0";
            medicamentos.Add(new Dictionary<string, object> {
                { "nombre", txtMedicamento.Text.Trim() }, { "cantidad", cantidad }, { "indicaciones", txtIndicaciones.Text.Trim() } });
            lstMedicamentos.Items.Add(txtMedicamento.Text.Trim() + " x" + cantidad + "  " + txtIndicaciones.Text.Trim());
            txtMedicamento.Clear(); txtCantidad.Clear(); txtIndicaciones.Clear();
            return "Medicamento agregado";
        }

        string Emitir()
        {
            if (token == "") return "Primero inicie sesion";
            if (!ciValidado) return "Primero verifique el CI en el SEGIP";
            if (medicamentos.Count == 0) return "Agregue al menos un medicamento";
            var cuerpo = new { ci = txtCi.Text.Trim(), nombre = txtNombre.Text.Trim(), diagnostico = txtDiagnostico.Text.Trim(), medicamentos };
            string r = Web().UploadString(API + "/recetas", "POST", new JavaScriptSerializer().Serialize(cuerpo));
            var d = new JavaScriptSerializer().Deserialize<Dictionary<string, object>>(r);
            medicamentos.Clear();
            lstMedicamentos.Items.Clear();
            return "Receta registrada: " + d["codigo"] + Environment.NewLine + "Vence: " + d["fecha_vencimiento"];
        }

        string RecetasDelPaciente()
        {
            var lista = new JavaScriptSerializer().Deserialize<List<Dictionary<string, object>>>(
                Web().DownloadString(API + "/recetas?ci=" + Uri.EscapeDataString(txtCi.Text.Trim())));
            var sb = new StringBuilder();
            foreach (var r in lista)
                sb.AppendLine(r["codigo"] + "  " + r["fecha_emision"] + "  " + r["diagnostico"] + "  " + r["estado"]);
            return sb.Length == 0 ? "El paciente no tiene recetas" : sb.ToString();
        }
    }
}
