using System;
using System.Collections;
using System.Collections.Generic;
using System.Drawing;
using System.IO;
using System.Net;
using System.Net.Sockets;
using System.Text;
using System.Threading;
using System.Web.Script.Serialization;
using System.Windows.Forms;

namespace WindowsFormsApp1
{
    public partial class Form1 : Form
    {
        const string GRAPHQL = "http://localhost:3000/graphql";
        const string HOST_TCP = "localhost";
        const int PUERTO_TCP = 5005;

        TextBox txtFarmacia, txtCodigo, txtCi, txtResultado;
        ListBox lstAvisos;
        Button btnVender;

        public Form1()
        {
            InitializeComponent();
            ArmarPantalla();
            EscucharAvisos();
        }

        void ArmarPantalla()
        {
            Text = "Farmacia - Venta con receta";
            ClientSize = new Size(640, 520);

            txtFarmacia = Caja("Farmacia", 10, "Farmacia Bolivia");
            txtCodigo = Caja("Codigo receta", 40, "REC-0002");
            txtCi = Caja("CI paciente", 70, "1002");

            Boton("Validar (GraphQL)", 380, 38, (s, e) => Ejecutar(Validar));
            btnVender = Boton("Vender (TCP)", 380, 68, (s, e) => Ejecutar(Vender));
            btnVender.Enabled = false;
            txtCodigo.TextChanged += (s, e) => btnVender.Enabled = false;
            txtCi.TextChanged += (s, e) => btnVender.Enabled = false;

            txtResultado = new TextBox { Multiline = true, ReadOnly = true, Location = new Point(10, 105), Size = new Size(620, 200) };
            Controls.Add(txtResultado);
            Controls.Add(new Label { Text = "Avisos en tiempo real (socket TCP)", Location = new Point(10, 315), AutoSize = true });
            lstAvisos = new ListBox { Location = new Point(10, 335), Size = new Size(620, 175) };
            Controls.Add(lstAvisos);
        }

        TextBox Caja(string titulo, int y, string valor)
        {
            Controls.Add(new Label { Text = titulo, Location = new Point(10, y + 3), AutoSize = true });
            var t = new TextBox { Location = new Point(110, y), Width = 250, Text = valor };
            Controls.Add(t);
            return t;
        }

        Button Boton(string texto, int x, int y, EventHandler accion)
        {
            var b = new Button { Text = texto, Location = new Point(x, y), Width = 140 };
            b.Click += accion;
            Controls.Add(b);
            return b;
        }

        void Ejecutar(Func<string> accion)
        {
            try { txtResultado.Text = accion(); }
            catch (Exception ex) { txtResultado.Text = "Error: " + ex.Message; }
        }

        Dictionary<string, object> GraphQL(string query, object variables)
        {
            var w = new WebClient { Encoding = Encoding.UTF8 };
            w.Headers["Content-Type"] = "application/json";
            string r = w.UploadString(GRAPHQL, "POST", new JavaScriptSerializer().Serialize(new { query, variables }));
            var d = new JavaScriptSerializer().Deserialize<Dictionary<string, object>>(r);
            if (d.ContainsKey("errors"))
                throw new Exception(((Dictionary<string, object>)((ArrayList)d["errors"])[0])["message"].ToString());
            return (Dictionary<string, object>)d["data"];
        }

        string Validar()
        {
            var data = GraphQL(
                "query($c:String!,$ci:String!){ validarReceta(codigo:$c, ci:$ci){ habilitada motivo " +
                "receta { nombre_paciente diagnostico fecha_vencimiento medicamentos { nombre cantidad indicaciones } } } }",
                new { c = txtCodigo.Text.Trim(), ci = txtCi.Text.Trim() });
            var v = (Dictionary<string, object>)data["validarReceta"];
            bool habilitada = (bool)v["habilitada"];
            btnVender.Enabled = habilitada;
            var sb = new StringBuilder();
            sb.AppendLine((habilitada ? "HABILITADA: " : "NO SE PUEDE VENDER: ") + v["motivo"]);
            if (v["receta"] != null)
            {
                var r = (Dictionary<string, object>)v["receta"];
                sb.AppendLine("Paciente: " + r["nombre_paciente"] + "   Diagnostico: " + r["diagnostico"] + "   Vence: " + r["fecha_vencimiento"]);
                foreach (Dictionary<string, object> m in (ArrayList)r["medicamentos"])
                    sb.AppendLine("  - " + m["nombre"] + " x" + m["cantidad"] + "  " + m["indicaciones"]);
            }
            return sb.ToString();
        }

        string Vender()
        {
            using (var cliente = new TcpClient(HOST_TCP, PUERTO_TCP))
            {
                var stream = cliente.GetStream();
                var escritor = new StreamWriter(stream) { AutoFlush = true };
                var lector = new StreamReader(stream);
                escritor.WriteLine("vender:" + txtCodigo.Text.Trim() + ":" + txtCi.Text.Trim() + ":" + txtFarmacia.Text.Trim().Replace(":", " "));
                string respuesta = lector.ReadLine();
                btnVender.Enabled = false;
                return respuesta.StartsWith("ok") ? "VENTA REGISTRADA: " + respuesta : "No se pudo vender: " + respuesta.Substring(6);
            }
        }

        void EscucharAvisos()
        {
            var hilo = new Thread(() =>
            {
                try
                {
                    using (var cliente = new TcpClient(HOST_TCP, PUERTO_TCP))
                    {
                        var stream = cliente.GetStream();
                        new StreamWriter(stream) { AutoFlush = true }.WriteLine("escuchar");
                        var lector = new StreamReader(stream);
                        string linea;
                        while ((linea = lector.ReadLine()) != null)
                        {
                            string texto = DateTime.Now.ToString("HH:mm:ss") + "  " + linea;
                            Invoke(new Action(() => lstAvisos.Items.Insert(0, texto)));
                        }
                    }
                }
                catch (Exception ex)
                {
                    try { Invoke(new Action(() => lstAvisos.Items.Insert(0, "Sin avisos: " + ex.Message))); } catch { }
                }
            });
            hilo.IsBackground = true;
            hilo.Start();
        }
    }
}
