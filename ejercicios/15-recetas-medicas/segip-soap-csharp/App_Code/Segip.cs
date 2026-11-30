using System.Collections.Generic;
using System.Web.Services;

public class Persona
{
    public string Ci { get; set; }
    public string Nombres { get; set; }
    public string Apellidos { get; set; }
    public bool Existe { get; set; }
}

[WebService(Namespace = "http://tempuri.org/")]
[WebServiceBinding(ConformsTo = WsiProfiles.BasicProfile1_1)]
public class Segip : System.Web.Services.WebService
{
    static readonly Dictionary<string, string[]> personas = new Dictionary<string, string[]>
    {
        { "1001", new[] { "ANA", "FLORES ROJAS" } },
        { "1002", new[] { "PEDRO", "ROJAS PAZ" } },
        { "1003", new[] { "LUIS", "VARGAS CRUZ" } },
        { "1004", new[] { "CARLA", "MENDOZA SOTO" } }
    };

    [WebMethod]
    public bool verificarCI(string ci)
    {
        return ci != null && personas.ContainsKey(ci.Trim());
    }

    [WebMethod]
    public Persona obtenerPersona(string ci)
    {
        if (ci != null && personas.ContainsKey(ci.Trim()))
        {
            var p = personas[ci.Trim()];
            return new Persona { Ci = ci.Trim(), Nombres = p[0], Apellidos = p[1], Existe = true };
        }
        return new Persona { Ci = ci, Nombres = "", Apellidos = "", Existe = false };
    }
}
