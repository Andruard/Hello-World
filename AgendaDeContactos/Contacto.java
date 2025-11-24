package agendaDeContactos;

public class Contacto {
	protected String nombre, apellido, direccion, correo, categoria, numero;
	
	public Contacto(String nombre, String apellido, String numero, String correo, String categoria, String direccion) {
	    this.nombre = nombre;
	    this.apellido = apellido;
	    this.numero = numero;
	    this.correo = correo;
	    this.categoria = categoria;
	    this.direccion = direccion;
	}
	public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
}
    
	