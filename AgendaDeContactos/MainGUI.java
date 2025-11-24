package agendaDeContactos;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MainGUI {

    private JFrame frame;
    private JTabbedPane tabs;

    private final ArrayList<Contacto> contactos;
    private final ArrayList<Contacto> favoritos;
    private final ArrayList<Contacto> papelera;

    private final Agenda agenda;
    
    private JLabel lblCountContactos;
    private JLabel lblCountFavoritos;
    private JLabel lblCountPapelera;
    
    private ContactTableModel contactosModel;
    private ContactTableModel favoritosModel;
    private ContactTableModel papeleraModel;

    public MainGUI(ArrayList<Contacto> contactos, ArrayList<Contacto> favoritos, ArrayList<Contacto> papelera, Agenda agenda) {
        this.contactos = contactos;
        this.favoritos = favoritos;
        this.papelera = papelera;
        this.agenda = agenda;
        initialize();
    }

    private void initialize() {
        frame = new JFrame("Agenda de Contactos - GUI");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 600);
        frame.setLocationRelativeTo(null);

        tabs = new JTabbedPane();

        // models
        contactosModel = new ContactTableModel(contactos);
        favoritosModel = new ContactTableModel(favoritos);
        papeleraModel = new ContactTableModel(papelera);
        
        lblCountContactos = new JLabel();
        lblCountFavoritos = new JLabel();
        lblCountPapelera = new JLabel();

        tabs.addTab("Contactos", createPanel(contactosModel, contactos, favoritos, papelera, lblCountContactos));
        tabs.addTab("Favoritos", createPanel(favoritosModel, favoritos, contactos, papelera, lblCountFavoritos));
        tabs.addTab("Papelera", createPanel(papeleraModel, papelera, contactos, favoritos, lblCountPapelera));
        

        frame.getContentPane().add(tabs, BorderLayout.CENTER);

        // barra inferior con guardar/cargar
        JPanel bottom = new JPanel();
        

        frame.getContentPane().add(bottom, BorderLayout.SOUTH);

        frame.setVisible(true);
        doLoad();
        updateCounter(lblCountPapelera, papelera);
        updateCounter(lblCountFavoritos, favoritos);
        updateCounter(lblCountContactos, contactos);
        
    }

    private JPanel createPanel(ContactTableModel model, ArrayList<Contacto> origen, ArrayList<Contacto> otraLista1, ArrayList<Contacto> otraLista2, JLabel lblCounter) {
        JPanel panel = new JPanel(new BorderLayout());
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(table);

        panel.add(scroll, BorderLayout.CENTER);

        JPanel controls = new JPanel();

        JButton btnAdd = new JButton("Agregar");
        JButton btnEdit = new JButton("Editar");
        JButton btnMoveToFav = new JButton("Mover a Favoritos");
        JButton btnMoveToTrash = new JButton("Mover a Papelera");
        JButton btnRestore = new JButton("Restaurar");
        JButton btnDelete = new JButton("Eliminar permanentemente");
        JButton btnOrdenar = new JButton("Ordenar A-Z");

        controls.add(btnAdd);
        controls.add(btnEdit);
        controls.add(btnMoveToFav);
        controls.add(btnMoveToTrash);
        controls.add(btnRestore);
        controls.add(btnDelete);
        controls.add(btnOrdenar);

        // Estado inicial de botones según la pestaña
        boolean esPapelera = (origen == papelera);
        boolean esFavoritos = (origen == favoritos);

        // ajustar visibilidad
        btnMoveToFav.setVisible(!esFavoritos && !esPapelera);
        btnMoveToTrash.setVisible(!esPapelera);
        btnRestore.setVisible(esPapelera || esFavoritos);
        btnDelete.setVisible(esPapelera);

        // agrega un contacto nuevo
        btnAdd.addActionListener(e -> {
            Contacto nuevo = showContactDialog(null);
            if (nuevo != null) {
                origen.add(nuevo);
                agenda.ordenarContactos(origen);
                model.fireTableDataChanged();
                updateCounter(lblCounter, origen);
                doSave();
            }
        });

        // edita un contacto
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(frame, "Seleccione un contacto para editar");
                return;
            }
            Contacto c = origen.get(row);
            Contacto editado = showContactDialog(c);
            if (editado != null) {
                // actualizar campos
                c.setNombre(editado.getNombre());
                c.setApellido(editado.getApellido());
                c.setNumero(editado.getNumero());
                c.setCorreo(editado.getCorreo());
                c.setCategoria(editado.getCategoria());
                c.setDireccion(editado.getDireccion());
                agenda.ordenarContactos(origen);
                model.fireTableDataChanged();
                doSave();
            }
        });

        // mueve a favoritos
        btnMoveToFav.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(frame, "Seleccione un contacto"); return; }
            Contacto c = origen.remove(row);
            favoritos.add(c);
            agenda.ordenarContactos(favoritos);
            model.fireTableDataChanged();
            // actualizar otra pestaña
            favoritosModel.fireTableDataChanged();
            updateCounter(lblCountFavoritos, favoritos);
            updateCounter(lblCountContactos, contactos);
            doSave();
        });

        // mueve a la papelera
        btnMoveToTrash.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(frame, "Seleccione un contacto"); return; }
            Contacto c = origen.remove(row);
            papelera.add(c);
            model.fireTableDataChanged();
            papeleraModel.fireTableDataChanged();
            doSave();
            updateCounter(lblCountPapelera, papelera);
            updateCounter(lblCountFavoritos, favoritos);
            updateCounter(lblCountContactos, contactos);
        });

        // restaura a contactos desde favoritos y papelera
        btnRestore.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(frame, "Seleccione un contacto"); return; }
            Contacto c = origen.remove(row);
            // restaurar a contactos principales
            contactos.add(c);
            agenda.ordenarContactos(contactos);
            contactosModel.fireTableDataChanged();
            model.fireTableDataChanged();
            doSave();
            updateCounter(lblCountContactos, contactos);
            updateCounter(lblCountPapelera, papelera);
        });

        // borra permanente solo se activa en la papelera
        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(frame, "Seleccione un contacto"); return; }
            int confirm = JOptionPane.showConfirmDialog(frame, "Eliminar permanentemente este contacto?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                origen.remove(row);
                model.fireTableDataChanged();
                updateCounter(lblCountPapelera, papelera);
                doSave();
            }
        });
        
        //ordena alfabeticamente la lista
        btnOrdenar.addActionListener(e -> {
            agenda.ordenarContactos(origen);
            model.fireTableDataChanged();
        });

        panel.add(controls, BorderLayout.NORTH);

        // detalle al hacer click / seleccion
        JTextArea detalle = new JTextArea(6, 40);
        detalle.setEditable(false);
        detalle.setLineWrap(true);
        detalle.setWrapStyleWord(true);
        panel.add(new JScrollPane(detalle), BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                int row = table.getSelectedRow();
                if (row == -1) {
                    detalle.setText("");
                    return;
                }
                Contacto c = origen.get(row);
                detalle.setText(agenda.imprimirDetalle(c));
            }
        });
        updateCounter(lblCounter, origen);

        panel.add(lblCounter, BorderLayout.WEST);

        return panel;
    }
    //actualiza el conteo de los contactos del label ubicado a la izquierda
    private void updateCounter(JLabel lbl, List<Contacto> lista) {
        lbl.setText("Hay: " + lista.size() + "\n contactos");
    }

    //metodo usado para agregar un contacto nuevo
    private Contacto showContactDialog(Contacto original) {
        JTextField tfNombre = new JTextField();
        JTextField tfApellido = new JTextField();
        JTextField tfNumero = new JTextField();
        JTextField tfCorreo = new JTextField();
        JTextField tfCategoria = new JTextField();
        JTextField tfDireccion = new JTextField();

        if (original != null) {
            tfNombre.setText(original.getNombre());
            tfApellido.setText(original.getApellido());
            tfNumero.setText(original.getNumero());
            tfCorreo.setText(original.getCorreo());
            tfCategoria.setText(original.getCategoria());
            tfDireccion.setText(original.getDireccion());
        }

        JPanel p = new JPanel(new GridLayout(0, 1));
        p.add(new JLabel("Nombre:")); p.add(tfNombre);
        p.add(new JLabel("Apellido:")); p.add(tfApellido);
        p.add(new JLabel("Número (7 o 9 dígitos):")); p.add(tfNumero);
        p.add(new JLabel("Correo:")); p.add(tfCorreo);
        p.add(new JLabel("Categoría:")); p.add(tfCategoria);
        p.add(new JLabel("Dirección:")); p.add(tfDireccion);

        int result = JOptionPane.showConfirmDialog(frame, p, original == null ? "Nuevo contacto" : "Editar contacto", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            // validar número
            String numero = tfNumero.getText().trim();
            if (!numero.matches("[0-9]+") || !(numero.length() == 7 || numero.length() == 9)) {
                JOptionPane.showMessageDialog(frame, "El número debe contener solo dígitos y tener 7 o 9 dígitos");
                return null;
            }
            String nombre = agenda.primerMayus(tfNombre.getText().trim());
            String apellido = agenda.primerMayus(tfApellido.getText().trim());
            String correo = tfCorreo.getText().trim();
            String categoria = tfCategoria.getText().trim(); 
            String direccion = tfDireccion.getText().trim();
            
            JOptionPane.showMessageDialog(frame, "Contacto registrado exitosamente");
            return new Contacto(nombre, apellido, numero, correo, categoria, direccion);
        }
        return null;
    }
    //metodo que guarda todo en la base de datos luego de eliminar todo primero
    public static void saveAllToDB(List<Contacto> contactos,
                               List<Contacto> favoritos,
                               List<Contacto> papelera) throws SQLException {

    String sql = "INSERT INTO contactos (tipo, nombre, apellido, numero, correo, categoria, direccion) " +
                 "VALUES (?, ?, ?, ?, ?, ?, ?)";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        // Limpia todo antes de insertar
        conn.prepareStatement("DELETE FROM contactos").executeUpdate();

        // CONTACTOS NORMALES
        for (Contacto c : contactos) {
            ps.setString(1, "C");
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getApellido());
            ps.setString(4, c.getNumero());
            ps.setString(5, c.getCorreo());
            ps.setString(6, c.getCategoria());
            ps.setString(7, c.getDireccion());
            ps.addBatch();
        }

        // FAVORITOS
        for (Contacto c : favoritos) {
            ps.setString(1, "F");
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getApellido());
            ps.setString(4, c.getNumero());
            ps.setString(5, c.getCorreo());
            ps.setString(6, c.getCategoria());
            ps.setString(7, c.getDireccion());
            ps.addBatch();
        }

        // PAPELERA
        for (Contacto c : papelera) {
            ps.setString(1, "P");
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getApellido());
            ps.setString(4, c.getNumero());
            ps.setString(5, c.getCorreo());
            ps.setString(6, c.getCategoria());
            ps.setString(7, c.getDireccion());
            ps.addBatch();
        }

        ps.executeBatch();
    }
}
    //guarda todo en la base datos y usa un try and catch para validacion de errores
    private void doSave() {
        try {
            saveAllToDB(contactos, favoritos, papelera);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Error al guardar en MySQL: " + ex.getMessage());
        }
    }
    //metodo usado para cargar todos los datos de la base de datos a las listas del programa
    public static void loadAllFromDB(List<Contacto> contactos,
                                 List<Contacto> favoritos,
                                 List<Contacto> papelera) throws SQLException {

    String sql = "SELECT tipo, nombre, apellido, numero, correo, categoria, direccion FROM contactos";

    contactos.clear();
    favoritos.clear();
    papelera.clear();

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            String tipo = rs.getString("tipo");

            Contacto c = new Contacto(
            	    rs.getString("nombre"),
            	    rs.getString("apellido"),
            	    rs.getString("numero"),    
            	    rs.getString("correo"),
            	    rs.getString("categoria"),  
            	    rs.getString("direccion")   
            	);

            switch (tipo) {
                case "C":
                    contactos.add(c);
                    break;

                case "F":
                    favoritos.add(c);
                    break;

                case "P":
                    papelera.add(c);
                    break;
            }
        }
    }
}
    //carga los datos
    private void doLoad() {
    try {
        loadAllFromDB(contactos, favoritos, papelera);
        JOptionPane.showMessageDialog(frame, "Datos cargados desde MySQL correctamente.");
        contactosModel.fireTableDataChanged();
        favoritosModel.fireTableDataChanged();
        papeleraModel.fireTableDataChanged();
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(frame, "Error al cargar desde MySQL: " + ex.getMessage());
    }
}
    public static void main(String[] args) {
        
        ArrayList<Contacto> contactos = new ArrayList<>();
        ArrayList<Contacto> favoritos = new ArrayList<>();
        ArrayList<Contacto> papelera = new ArrayList<>();
        try {
			loadAllFromDB(contactos, favoritos, papelera);
		} catch (SQLException e) {
			e.printStackTrace();
		}

        Agenda agenda = new Agenda();
        SwingUtilities.invokeLater(() -> new MainGUI(contactos, favoritos, papelera, agenda));
    }
}
