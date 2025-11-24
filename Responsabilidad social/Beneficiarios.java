package responsabilidad_social;

public class Beneficiarios {
	private String nombre;
	private int edad;
	private String dni;
	
	Beneficiarios(String nombre, int edad, String dni){
		this.nombre = nombre;
		this.edad = edad;
		this.dni = dni;
	}
	
	public String mostrarBeneficiario() {
		return nombre + " - DNI: " + dni + " - Edad: " + edad;
	}

}
