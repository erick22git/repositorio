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
        TextBox txtEmail, txtPassword, txtResultado;
        DataGridView dgvVuelos, dgvPasajeros;
        ComboBox cmbEstado;
        Label lblUsuario;

        public Form1()
        {
            InitializeComponent();
            ArmarPantalla();
        }

        void ArmarPantalla()
        {
            Text = "App Aeropuerto - Operador";
            ClientSize = new Size(820, 600);

            Controls.Add(new Label { Text = "Email", Location = new Point(10, 13), AutoSize = true });
            txtEmail = new TextBox { Location = new Point(60, 10), Width = 180, Text = "operador@aeropuerto.bo" };
            Controls.Add(txtEmail);
            Controls.Add(new Label { Text = "Password", Location = new Point(250, 13), AutoSize = true });
            txtPassword = new TextBox { Location = new Point(315, 10), Width = 110, Text = "password", PasswordChar = '*' };
            Controls.Add(txtPassword);
            Boton("Iniciar sesion", 435, 8, (s, e) => Ejecutar(IniciarSesion));
            lblUsuario = new Label { Location = new Point(560, 13), AutoSize = true };
            Controls.Add(lblUsuario);

            Controls.Add(new Label { Text = "Vuelos (GraphQL)", Location = new Point(10, 45), AutoSize = true });
            dgvVuelos = Grilla(10, 65, 800, 170);
            dgvVuelos.SelectionChanged += (s, e) => { if (dgvVuelos.CurrentRow != null) Ejecutar(VerPasajeros); };

            Boton("Actualizar vuelos", 10, 242, (s, e) => Ejecutar(VerVuelos));
            cmbEstado = new ComboBox { Location = new Point(140, 244), Width = 120, DropDownStyle = ComboBoxStyle.DropDownList };
            cmbEstado.Items.AddRange(new object[] { "abordando", "despegado", "cancelado" });
            cmbEstado.SelectedIndex = 0;
            Controls.Add(cmbEstado);
            Boton("Cambiar estado", 270, 242, (s, e) => Ejecutar(CambiarEstado));

            Controls.Add(new Label { Text = "Pasajeros del vuelo seleccionado", Location = new Point(10, 280), AutoSize = true });
            dgvPasajeros = Grilla(10, 300, 800, 170);
            Boton("Abordar pasajero (REST)", 10, 477, (s, e) => Ejecutar(Abordar));

            txtResultado = new TextBox { Multiline = true, ReadOnly = true, Location = new Point(10, 510), Size = new Size(800, 80) };
            Controls.Add(txtResultado);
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

        void Boton(string texto, int x, int y, EventHandler accion)
        {
            var b = new Button { Text = texto, Location = new Point(x, y), Width = 120 };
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

        Dictionary<string, object> GraphQL(string query, object variables)
        {
            var w = new WebClient { Encoding = Encoding.UTF8 };
            w.Headers["Content-Type"] = "application/json";
            string r = w.UploadString(GRAPHQL, "POST", Json(new { query, variables }));
            var d = new JavaScriptSerializer().Deserialize<Dictionary<string, object>>(r);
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

        string VueloSeleccionado()
        {
            if (dgvVuelos.CurrentRow == null) throw new Exception("Seleccione un vuelo");
            return dgvVuelos.CurrentRow.Cells["codigo"].Value.ToString();
        }

        string IniciarSesion()
        {
            var d = new JavaScriptSerializer().Deserialize<Dictionary<string, object>>(
                Web().UploadString(REST + "/login", "POST", Json(new { email = txtEmail.Text, password = txtPassword.Text })));
            token = d["token"].ToString();
            var u = (Dictionary<string, object>)d["usuario"];
            lblUsuario.Text = u["name"] + " (" + u["role"] + ")";
            return "Sesion iniciada. " + VerVuelos();
        }

        string VerVuelos()
        {
            var data = GraphQL("{ vuelos { codigo ruta hora precio capacidad disponibles estado } }", null);
            dgvVuelos.DataSource = Tabla((ArrayList)data["vuelos"], "codigo", "ruta", "hora", "precio", "capacidad", "disponibles", "estado");
            return "Vuelos actualizados";
        }

        string VerPasajeros()
        {
            var data = GraphQL("query($c:String!){ vuelo(codigo:$c){ pasajeros { id ci nombre asientos estado codigo_reserva } } }",
                               new { c = VueloSeleccionado() });
            var vuelo = (Dictionary<string, object>)data["vuelo"];
            dgvPasajeros.DataSource = Tabla((ArrayList)vuelo["pasajeros"], "id", "ci", "nombre", "asientos", "estado", "codigo_reserva");
            return "Pasajeros de " + VueloSeleccionado();
        }

        string Abordar()
        {
            if (token == "") return "Primero inicie sesion";
            if (dgvPasajeros.CurrentRow == null) return "Seleccione un pasajero";
            string id = dgvPasajeros.CurrentRow.Cells["id"].Value.ToString();
            Web().UploadString(REST + "/pasajeros/" + id + "/abordar", "PUT", "{}");
            string msg = "Pasajero " + id + " abordado";
            VerPasajeros();
            return msg;
        }

        string CambiarEstado()
        {
            var data = GraphQL("mutation($c:String!,$e:String!){ cambiarEstado(codigo:$c, estado:$e){ codigo estado } }",
                               new { c = VueloSeleccionado(), e = cmbEstado.Text });
            var v = (Dictionary<string, object>)data["cambiarEstado"];
            string msg = "Vuelo " + v["codigo"] + " ahora esta " + v["estado"];
            VerVuelos();
            return msg;
        }
    }
}
