using System;
using System.Collections;
using System.Collections.Generic;
using System.Data;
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
        const string REST = "http://localhost:8000/api";
        const string GRAPHQL = "http://localhost:4000/graphql";

        string token = "";
        TextBox txtEmail, txtPassword, txtCi, txtVuelo, txtPeso, txtContenido, txtCodigo, txtResultado;
        ComboBox cmbEstado;
        DataGridView dgvVuelos, dgvEquipajes;
        Label lblUsuario;

        public Form1()
        {
            InitializeComponent();
            ArmarPantalla();
        }

        void ArmarPantalla()
        {
            Text = "App Escritorio - Equipajes";
            ClientSize = new Size(820, 640);

            txtEmail = Caja("Email", 10, 10, 180, "operador@aeropuerto.bo");
            txtPassword = Caja("Password", 300, 10, 100, "password");
            txtPassword.PasswordChar = '*';
            Boton("Iniciar sesion", 520, 8, (s, e) => Ejecutar(IniciarSesion));
            lblUsuario = new Label { Location = new Point(650, 13), AutoSize = true };
            Controls.Add(lblUsuario);

            Controls.Add(new Label { Text = "Registrar equipaje (REST + Aduana SOAP)", Location = new Point(10, 45), AutoSize = true });
            txtCi = Caja("CI", 10, 68, 100, "1001");
            txtVuelo = Caja("Vuelo", 220, 68, 80, "OB-202");
            txtPeso = Caja("Peso kg", 410, 68, 60, "20");
            txtContenido = Caja("Contenido", 580, 68, 120, "ropa");
            Boton("Registrar", 10, 98, (s, e) => Ejecutar(Registrar));

            Controls.Add(new Label { Text = "Cambiar estado de un equipaje (REST)", Location = new Point(10, 135), AutoSize = true });
            txtCodigo = Caja("Etiqueta", 10, 158, 100, "EQ-0001");
            cmbEstado = new ComboBox { Location = new Point(220, 158), Width = 120, DropDownStyle = ComboBoxStyle.DropDownList };
            cmbEstado.Items.AddRange(new object[] { "embarcado", "entregado" });
            cmbEstado.SelectedIndex = 0;
            Controls.Add(cmbEstado);
            Boton("Cambiar estado", 350, 156, (s, e) => Ejecutar(CambiarEstado));

            Controls.Add(new Label { Text = "Vuelos (GraphQL)", Location = new Point(10, 195), AutoSize = true });
            Boton("Actualizar vuelos", 130, 190, (s, e) => Ejecutar(VerVuelos));
            dgvVuelos = Grilla(10, 220, 800, 150);
            dgvVuelos.SelectionChanged += (s, e) => { if (dgvVuelos.CurrentRow != null) Ejecutar(VerEquipajes); };

            Controls.Add(new Label { Text = "Equipajes del vuelo seleccionado (GraphQL)", Location = new Point(10, 378), AutoSize = true });
            dgvEquipajes = Grilla(10, 398, 800, 140);

            txtResultado = new TextBox { Multiline = true, ReadOnly = true, Location = new Point(10, 548), Size = new Size(800, 82) };
            Controls.Add(txtResultado);
        }

        TextBox Caja(string titulo, int x, int y, int ancho, string valor)
        {
            Controls.Add(new Label { Text = titulo, Location = new Point(x, y + 3), AutoSize = true });
            var t = new TextBox { Location = new Point(x + 65, y), Width = ancho, Text = valor };
            Controls.Add(t);
            return t;
        }

        void Boton(string texto, int x, int y, EventHandler accion)
        {
            var b = new Button { Text = texto, Location = new Point(x, y), Width = 120 };
            b.Click += accion;
            Controls.Add(b);
        }

        DataGridView Grilla(int x, int y, int w, int h)
        {
            var g = new DataGridView
            {
                Location = new Point(x, y), Size = new Size(w, h), ReadOnly = true, AllowUserToAddRows = false,
                SelectionMode = DataGridViewSelectionMode.FullRowSelect, MultiSelect = false,
                AutoSizeColumnsMode = DataGridViewAutoSizeColumnsMode.Fill
            };
            Controls.Add(g);
            return g;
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
                if (d.ContainsKey("message")) return d["message"].ToString();
                if (d.ContainsKey("mensaje")) return d["mensaje"].ToString();
                if (d.ContainsKey("status")) return d["status"].ToString();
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

        static string Json(object o) { return new JavaScriptSerializer().Serialize(o); }

        static Dictionary<string, object> Leer(string json)
        {
            return new JavaScriptSerializer().Deserialize<Dictionary<string, object>>(json);
        }

        Dictionary<string, object> GraphQL(string query, object variables)
        {
            var w = new WebClient { Encoding = Encoding.UTF8 };
            w.Headers["Content-Type"] = "application/json";
            var d = Leer(w.UploadString(GRAPHQL, "POST", Json(new { query, variables })));
            if (d.ContainsKey("errors"))
            {
                var primero = (Dictionary<string, object>)((ArrayList)d["errors"])[0];
                throw new Exception(primero["message"].ToString());
            }
            return (Dictionary<string, object>)d["data"];
        }

        static DataTable Tabla(ArrayList filas, params string[] columnas)
        {
            var t = new DataTable();
            foreach (var c in columnas) t.Columns.Add(c);
            foreach (Dictionary<string, object> f in filas)
            {
                var valores = new object[columnas.Length];
                for (int i = 0; i < columnas.Length; i++) valores[i] = f.ContainsKey(columnas[i]) ? f[columnas[i]] : "";
                t.Rows.Add(valores);
            }
            return t;
        }

        string IniciarSesion()
        {
            var d = Leer(Web().UploadString(REST + "/login", "POST", Json(new { email = txtEmail.Text, password = txtPassword.Text })));
            token = d["token"].ToString();
            var u = (Dictionary<string, object>)d["usuario"];
            lblUsuario.Text = u["name"] + " (" + u["role"] + ")";
            return "Sesion iniciada. " + VerVuelos();
        }

        string Registrar()
        {
            if (token == "") return "Primero inicie sesion";
            double peso;
            if (!double.TryParse(txtPeso.Text, out peso)) return "El peso debe ser un numero";
            var d = Leer(Web().UploadString(REST + "/equipajes", "POST", Json(new
            {
                ci = txtCi.Text.Trim(), vuelo = txtVuelo.Text.Trim(), peso_kg = peso, contenido = txtContenido.Text.Trim()
            })));
            txtCodigo.Text = d["codigo_etiqueta"].ToString();
            return "Equipaje registrado: " + d["codigo_etiqueta"] + Environment.NewLine
                 + "Aduana: " + d["observacion_aduana"] + Environment.NewLine
                 + "Impuesto Bs " + d["impuesto"] + "   Excedente Bs " + d["excedente"];
        }

        string CambiarEstado()
        {
            if (token == "") return "Primero inicie sesion";
            var d = Leer(Web().UploadString(REST + "/equipajes/" + txtCodigo.Text.Trim() + "/estado", "PUT",
                                            Json(new { estado = cmbEstado.Text })));
            return "Equipaje " + d["codigo_etiqueta"] + " ahora esta " + d["estado"];
        }

        string VerVuelos()
        {
            var data = GraphQL("{ vuelos { codigo origen destino fecha hora estado } }", null);
            dgvVuelos.DataSource = Tabla((ArrayList)data["vuelos"], "codigo", "origen", "destino", "fecha", "hora", "estado");
            return "Vuelos actualizados";
        }

        string VerEquipajes()
        {
            string codigo = dgvVuelos.CurrentRow.Cells["codigo"].Value.ToString();
            var data = GraphQL("query($c:String!){ vuelo(codigo:$c){ equipajes { codigo_etiqueta ci peso_kg contenido impuesto excedente estado } } }",
                               new { c = codigo });
            var vuelo = (Dictionary<string, object>)data["vuelo"];
            dgvEquipajes.DataSource = Tabla((ArrayList)vuelo["equipajes"], "codigo_etiqueta", "ci", "peso_kg", "contenido", "impuesto", "excedente", "estado");
            return "Equipajes de " + codigo;
        }
    }
}
