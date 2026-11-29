using System.Collections.Generic;
using System.Web.Services;
using System.Web.Services.Protocols;

public class Ficha
{
    public string Isbn { get; set; }
    public string Titulo { get; set; }
    public string Autor { get; set; }
    public string Editorial { get; set; }
    public int Anio { get; set; }
    public bool Existe { get; set; }
}

[WebService(Namespace = "http://tempuri.org/")]
[WebServiceBinding(ConformsTo = WsiProfiles.BasicProfile1_1)]
public class BibliotecaNacional : System.Web.Services.WebService
{
    static readonly Dictionary<string, Ficha> libros = new Dictionary<string, Ficha>
    {
        { "9786070000001", new Ficha { Isbn = "9786070000001", Titulo = "Sistemas Distribuidos", Autor = "Andrew Tanenbaum", Editorial = "Pearson", Anio = 2008, Existe = true } },
        { "9786070000002", new Ficha { Isbn = "9786070000002", Titulo = "Redes de Computadoras", Autor = "Andrew Tanenbaum", Editorial = "Pearson", Anio = 2012, Existe = true } },
        { "9786070000003", new Ficha { Isbn = "9786070000003", Titulo = "Ingenieria de Software", Autor = "Ian Sommerville", Editorial = "Addison Wesley", Anio = 2011, Existe = true } },
        { "9786070000004", new Ficha { Isbn = "9786070000004", Titulo = "Base de Datos", Autor = "Abraham Silberschatz", Editorial = "McGraw Hill", Anio = 2014, Existe = true } },
        { "9786070000005", new Ficha { Isbn = "9786070000005", Titulo = "Programacion en Java", Autor = "Luis Joyanes", Editorial = "McGraw Hill", Anio = 2011, Existe = true } }
    };

    [WebMethod]
    public Ficha ConsultarIsbn(string isbn)
    {
        if (isbn == null) isbn = "";
        isbn = isbn.Replace("-", "").Trim();
        if (isbn.Length != 10 && isbn.Length != 13)
        {
            throw new SoapException("El ISBN debe tener 10 o 13 digitos", SoapException.ClientFaultCode);
        }
        foreach (char c in isbn)
        {
            if (!char.IsDigit(c)) throw new SoapException("El ISBN solo debe tener numeros", SoapException.ClientFaultCode);
        }
        if (libros.ContainsKey(isbn)) return libros[isbn];
        return new Ficha { Isbn = isbn, Titulo = "", Autor = "", Editorial = "", Anio = 0, Existe = false };
    }

    [WebMethod]
    public int CantidadRegistrados()
    {
        return libros.Count;
    }
}
