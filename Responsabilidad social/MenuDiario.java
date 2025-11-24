package responsabilidad_social;

public class MenuDiario {
	private String dia;
	private String entrada;
	private String platoPrincipal;
	private String bebida;
	
	MenuDiario(String dia, String entrada, String platoPrincipal, String bebida){
		this.dia = dia;
		this.entrada = entrada;
		this.platoPrincipal = platoPrincipal;
		this.bebida = bebida;
	}
	
	public String mostrarMenu() {
		return dia + " -> Entrada: " + entrada + " | plato: " + platoPrincipal + " | Bebida: " + bebida;
	}

}
