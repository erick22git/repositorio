using System.Collections.Generic;
using System.Web.Services;
using System.Web.Services.Protocols;

public class Resultado
{
    public bool Arraigo { get; set; }
    public string Motivo { get; set; }
}

[WebService(Namespace = "http://tempuri.org/")]
[WebServiceBinding(ConformsTo = WsiProfiles.BasicProfile1_1)]
public class Migracion : System.Web.Services.WebService
{
    static readonly Dictionary<string, string> arraigos = new Dictionary<string, string>
    {
        { "1003", "Orden judicial de arraigo" }
    };

    [WebMethod]
    public Resultado VerificarArraigo(string ci)
    {
        if (string.IsNullOrWhiteSpace(ci))
            throw new SoapException("El CI es obligatorio", SoapException.ClientFaultCode);
        foreach (char c in ci)
        {
            if (!char.IsDigit(c)) throw new SoapException("El CI debe ser numerico", SoapException.ClientFaultCode);
        }
        if (arraigos.ContainsKey(ci)) return new Resultado { Arraigo = true, Motivo = arraigos[ci] };
        return new Resultado { Arraigo = false, Motivo = "" };
    }
}
