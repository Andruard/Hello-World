package agendaDeContactos;

import java.util.ArrayList;
import java.util.Collections;

public class Agenda {
	//hace la primera letra mmayuscula y las restantes minusculas
	public String primerMayus(String a) {
		if (a == null || a.isEmpty()) {
			return "";
		}
		return a.substring(0, 1).toUpperCase() + a.substring(1).toLowerCase();
	}
	//imprime un contacto con todos su detalle
	public String imprimirDetalle(Contacto c) {
		return "Nombre: " + primerMayus(c.getNombre()) + "\nApellido: " + primerMayus(c.getApellido()) + "\nDireccion: " + c.getDireccion() +
		"\nCorreo: " + c.getCorreo() + "\nNumero: " + c.getNumero() + "\nCategoría: " + c.getCategoria();
	}
	//ordena una lista de contactos
	public void ordenarContactos(ArrayList<Contacto> lista) {
	    Collections.sort(lista, (c1, c2) -> c1.getNombre().compareToIgnoreCase(c2.getNombre()));
	}

}
