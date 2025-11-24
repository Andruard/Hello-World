package responsabilidad_social;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class Interfaz extends JFrame {

	private static final long serialVersionUID = 1L;
	private ArrayList<Beneficiarios> beneficiarios;
    private ArrayList<Insumo> insumos;
    private ArrayList<MenuDiario> menus;

    public Interfaz() {
    	setAlwaysOnTop(false);
        beneficiarios = new ArrayList<>();
        insumos = new ArrayList<>();
        menus = new ArrayList<>();

        setTitle("Sistema de Gestión de Comedores Populares");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setLayout(new GridLayout(7, 1));

        JButton btn1 = new JButton("Registrar beneficiario");
        JButton btn2 = new JButton("Listar beneficiarios");
        JButton btn3 = new JButton("Registrar insumo");
        JButton btn4 = new JButton("Listar insumos");
        JButton btn5 = new JButton("Registrar menú del día");
        JButton btn6 = new JButton("Listar menús");
        JButton btnSalir = new JButton("Salir");

        getContentPane().add(btn1);
        getContentPane().add(btn2);
        getContentPane().add(btn3);
        getContentPane().add(btn4);
        getContentPane().add(btn5);
        getContentPane().add(btn6);
        getContentPane().add(btnSalir);

        btn1.addActionListener(e -> registrarBeneficiario());
        btn2.addActionListener(e -> listarBeneficiarios());
        btn3.addActionListener(e -> registrarInsumo());
        btn4.addActionListener(e -> listarInsumos());
        btn5.addActionListener(e -> registrarMenu());
        btn6.addActionListener(e -> listarMenus());
        btnSalir.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    //metodos de la interfaz

    private void registrarBeneficiario() {
        String nombre = JOptionPane.showInputDialog("Nombre:");
        if (nombre == null) return;

        int edad = 0;
        while (true) {
            String edadStr = JOptionPane.showInputDialog("Edad:");

            if (edadStr == null) return;  // si cancela

            try {
                edad = Integer.parseInt(edadStr);
                if (edad < 0) {
                    JOptionPane.showMessageDialog(null, "La edad no puede ser negativa.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Ingrese un número válido para la edad.");
            }
        }

        String dni = "";
        while (true) {
            dni = JOptionPane.showInputDialog("DNI (7 dígitos):");

            if (dni == null) return; // Si el usuario cancela

            // Verifica que tenga exactamente 7 dígitos
            if (dni.matches("\\d{7}")) {
                break;  // DNI válido
            } else {
                JOptionPane.showMessageDialog(null, "El DNI debe tener exactamente 7 dígitos numéricos.");
            }
        }

        beneficiarios.add(new Beneficiarios(nombre, edad, dni));
        JOptionPane.showMessageDialog(null, "Beneficiario registrado.");
    }

    private void listarBeneficiarios() {
        if (beneficiarios.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay beneficiarios registrados.");
            return;
        }

        StringBuilder sb = new StringBuilder("Lista de beneficiarios:\n");
        for (Beneficiarios b : beneficiarios) {
            sb.append(b.mostrarBeneficiario()).append("\n");
        }

        JOptionPane.showMessageDialog(null, sb.toString());
    }

    private void registrarInsumo() {
        String nombre = JOptionPane.showInputDialog("Nombre del insumo:");
        if (nombre == null) return;

        int cantidad = 0;
        while (true) {
            String cantidadStr = JOptionPane.showInputDialog("Cantidad:");

            if (cantidadStr == null) return;  // si cancela

            try {
                cantidad = Integer.parseInt(cantidadStr);
                if (cantidad < 0) {
                    JOptionPane.showMessageDialog(null, "La cantidad no puede ser negativa.");
                    continue;
                }
                break; // válido
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Ingrese un número válido para la cantidad.");
            }
        }

        insumos.add(new Insumo(nombre, cantidad));
        JOptionPane.showMessageDialog(null, "Insumo registrado.");
    }

    private void listarInsumos() {
        if (insumos.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay insumos registrados.");
            return;
        }

        StringBuilder sb = new StringBuilder("Insumos:\n");
        for (Insumo i : insumos) {
            sb.append(i.mostrarInsumos()).append("\n");
        }

        JOptionPane.showMessageDialog(null, sb.toString());
    }

    private void registrarMenu() {
        String dia = JOptionPane.showInputDialog("Día:");
        if (dia == null) return;

        String entrada = JOptionPane.showInputDialog("Entrada:");
        if (entrada == null) return;

        String plato = JOptionPane.showInputDialog("Plato principal:");
        if (plato == null) return;

        String bebida = JOptionPane.showInputDialog("Bebida:");
        if (bebida == null) return;

        menus.add(new MenuDiario(dia, entrada, plato, bebida));
        JOptionPane.showMessageDialog(null, "Menú registrado.");
    }

    private void listarMenus() {
        if (menus.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay menús registrados.");
            return;
        }

        StringBuilder sb = new StringBuilder("Menús registrados:\n");
        for (MenuDiario m : menus) {
            sb.append(m.mostrarMenu()).append("\n");
        }

        JOptionPane.showMessageDialog(null, sb.toString());
    }

    public static void main(String[] args) {
        new Interfaz();
    }
}