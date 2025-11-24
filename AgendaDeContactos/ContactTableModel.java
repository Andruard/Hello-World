package agendaDeContactos;

import java.util.List;

import javax.swing.table.AbstractTableModel;

// Modelo de tabla simple
class ContactTableModel extends AbstractTableModel {

	private static final long serialVersionUID = 1L;
	private final String[] cols = {"Nombre","Apellido","Número","Correo","Categoría","Dirección"};
    private final List<Contacto> datos;

    public ContactTableModel(List<Contacto> datos) { this.datos = datos; }

    @Override
    public int getRowCount() { return datos.size(); }

    @Override
    public int getColumnCount() { return cols.length; }

    @Override
    public String getColumnName(int column) { return cols[column]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Contacto c = datos.get(rowIndex);
        switch (columnIndex) {
            case 0: return c.getNombre();
            case 1: return c.getApellido();
            case 2: return c.getNumero();
            case 3: return c.getCorreo();
            case 4: return c.getCategoria();
            case 5: return c.getDireccion();
        }
        return "";
    }
}     