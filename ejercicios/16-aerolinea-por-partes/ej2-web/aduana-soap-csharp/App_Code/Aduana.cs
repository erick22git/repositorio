using System.Web.Services;
using System.Web.Services.Protocols;

public class Declaracion
{
    public bool Permitido { get; set; }
    public double Impuesto { get; set; }
    public string Observacion { get; set; }
}

[WebService(Namespace = "http://tempuri.org/")]
[WebServiceBinding(ConformsTo = WsiProfiles.BasicProfile1_1)]
public class Aduana : System.Web.Services.WebService
{
    static readonly string[] prohibidos = { "armas", "explosivos", "animales" };

    [WebMethod]
    public Declaracion VerificarEquipaje(string ci, double pesoKg, string contenido)
    {
        if (pesoKg <= 0)
            throw new SoapException("El peso debe ser mayor a 0", SoapException.ClientFaultCode);
        if (string.IsNullOrWhiteSpace(contenido))
            throw new SoapException("El contenido es obligatorio", SoapException.ClientFaultCode);

        string c = contenido.Trim().ToLower();
        foreach (string p in prohibidos)
        {
            if (c == p) return new Declaracion { Permitido = false, Impuesto = 0, Observacion = "Contenido prohibido" };
        }
        if (pesoKg > 32)
            return new Declaracion { Permitido = false, Impuesto = 0, Observacion = "Excede el peso m\u00e1ximo por pieza" };
        if (c == "electronica")
            return new Declaracion { Permitido = true, Impuesto = 50, Observacion = "Electronica: paga impuesto de Bs 50" };
        return new Declaracion { Permitido = true, Impuesto = 0, Observacion = "Sin observaciones" };
    }
}
