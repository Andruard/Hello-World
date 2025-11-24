package responsabilidad_social;

public class Insumo {
	private String nombre;
	private int cantidad;
	
	Insumo(String nombre, int cantidad){
		this.nombre = nombre;
		this.cantidad  = cantidad;
	}
	
	public String mostrarInsumos() {
		return nombre + ": " + cantidad;
	}
}
