package POO2MLGSemana8;

import javax.swing.*;
import javax.swing.text.BadLocationException;
import javax.swing.text.Utilities;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.math.BigDecimal;

/**
 * Aplicación de escritorio en Java (Swing + JDBC) para la gestión de hoteles.
 * Semana 7: operaciones CRUD base (Consultar, Insertar, Actualizar, Borrar).
 * Semana 8 - Sprint 5: incorporación del campo "tarifa".
 * Semana 8 - Sprint 6: incorporación del campo "observación".
 */
public class HotelAppGUIUpdate3 {

    private Connection connection;
    private JFrame frame;
    private JTextField idField;
    private JTextField nombreField;
    private JTextField ubicacionField;
    private JTextField habitacionesField;
    private JTextField tarifaField;
    private JTextField observacionField; // Sprint 6

    // Constructor
    public HotelAppGUIUpdate3() {
        initialize();
        connectToDatabase();
        createGUI();
    }

    // Inicialización de la ventana principal
    private void initialize() {
        frame = new JFrame("Hotel App");
        frame.setBounds(100, 100, 900, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // Conexión a la base de datos
    private void connectToDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Configura la conexión a tu base de datos
            String url = "jdbc:mysql://localhost:3306/semana8";
            String user = "root";
            String password = "gato2281";

            connection = DriverManager.getConnection(url, user, password);
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error al conectar a la base de datos",
                    "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    // Creación de la interfaz gráfica
    private void createGUI() {

        JPanel panel = new JPanel(new GridLayout(8, 1)); // Sprint 6: 8 filas
        JPanel panel2 = new JPanel(new BorderLayout());

        frame.getContentPane().add(panel, BorderLayout.WEST);
        frame.getContentPane().add(panel2, BorderLayout.CENTER);

        // Campos de entrada
        JLabel idLabel = new JLabel("ID:");
        idField = new JTextField();
        JLabel nameLabel = new JLabel("Nombre:");
        nombreField = new JTextField();
        JLabel locationLabel = new JLabel("Ubicación:");
        ubicacionField = new JTextField();
        JLabel roomsLabel = new JLabel("Número de habitaciones:");
        habitacionesField = new JTextField();
        JLabel tarifaLabel = new JLabel("Tarifa:");
        tarifaField = new JTextField();
        JLabel observacionLabel = new JLabel("Observación:"); // Sprint 6
        observacionField = new JTextField();                  // Sprint 6

        // Botones
        JButton consultarButton = new JButton("Consultar");
        JButton insertarButton = new JButton("Insertar");
        JButton actualizarButton = new JButton("Actualizar");
        JButton borrarButton = new JButton("Borrar");

        // Área de texto para mostrar los resultados
        JTextArea resultTextArea = new JTextArea(8, 30);
        resultTextArea.setEditable(false);

        // Acción del botón Consultar
        consultarButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                consultarHoteles(resultTextArea);
            }
        });

        // Acción del botón Insertar
        insertarButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                insertarHotel();
            }
        });

        // Acción del botón Actualizar
        actualizarButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                actualizarHotel();
            }
        });

        // Acción del botón Borrar
        borrarButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                borrarHotel();
            }
        });

        // Agregar componentes al panel
        panel.add(idLabel);
        panel.add(idField);
        panel.add(nameLabel);
        panel.add(nombreField);
        panel.add(locationLabel);
        panel.add(ubicacionField);
        panel.add(roomsLabel);
        panel.add(habitacionesField);
        panel.add(tarifaLabel);
        panel.add(tarifaField);
        panel.add(observacionLabel);   // Sprint 6
        panel.add(observacionField);   // Sprint 6

        panel.add(consultarButton);
        panel.add(insertarButton);
        panel.add(actualizarButton);
        panel.add(borrarButton);

        // Añadir un MouseListener al JTextArea para detectar clics en los registros
        resultTextArea.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int offset = resultTextArea.viewToModel2D(e.getPoint());
                try {
                    int rowStart = Utilities.getRowStart(resultTextArea, offset);
                    int rowEnd = Utilities.getRowEnd(resultTextArea, offset);
                    String selectedText = resultTextArea.getText(rowStart, rowEnd - rowStart);
                    cargarDatosSeleccionados(selectedText);
                } catch (BadLocationException ex) {
                    ex.printStackTrace();
                }
            }
        });

        panel2.add(new JScrollPane(resultTextArea));

        frame.setVisible(true);
    }

    // Método para insertar un nuevo hotel
    private void insertarHotel() {
        try {
            int id = Integer.parseInt(idField.getText());
            String nombre = nombreField.getText();
            String ubicacion = ubicacionField.getText();
            int numHabitaciones = Integer.parseInt(habitacionesField.getText());
            BigDecimal tarifa = new BigDecimal(tarifaField.getText());
            String observacion = observacionField.getText(); // Sprint 6

            String sql = "INSERT INTO Hoteles (hotel_id, nombre, ubicacion, " +
                    "numero_de_habitaciones, tarifa, observacion) VALUES (" +
                    id + ", '" + nombre + "', '" + ubicacion + "', " + numHabitaciones +
                    ", " + tarifa + ", '" + observacion + "')";

            Statement statement = connection.createStatement();
            statement.executeUpdate(sql);

            JOptionPane.showMessageDialog(frame, "Hotel insertado con éxito", "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);

            // Limpiar los campos después de la inserción
            idField.setText("");
            nombreField.setText("");
            ubicacionField.setText("");
            habitacionesField.setText("");
            tarifaField.setText("");
            observacionField.setText(""); // Sprint 6

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error al insertar el hotel", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Método para consultar hoteles y mostrar los resultados en el JTextArea
    private void consultarHoteles(JTextArea resultTextArea) {
        try {
            String sql = "SELECT * FROM Hoteles";
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(sql);

            // Limpiar el JTextArea antes de mostrar nuevos resultados
            resultTextArea.setText("");

            while (resultSet.next()) {
                int hotelId = resultSet.getInt("hotel_id");
                String nombre = resultSet.getString("nombre");
                String ubicacion = resultSet.getString("ubicacion");
                int numHabitaciones = resultSet.getInt("numero_de_habitaciones");
                BigDecimal tarifa = resultSet.getBigDecimal("tarifa");
                String observacion = resultSet.getString("observacion"); // Sprint 6

                // Agregar los resultados al JTextArea
                resultTextArea.append("ID: " + hotelId + ", Nombre: " + nombre + ", Ubicación: " + ubicacion
                        + ", Número de habitaciones: " + numHabitaciones + ", Tarifa: " + tarifa
                        + ", Observación: " + observacion + "\n"); // Sprint 6
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error al consultar hoteles", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Método para cargar los datos del registro seleccionado en los campos correspondientes
    private void cargarDatosSeleccionados(String selectedText) {
        String[] parts = selectedText.split(", ");
        for (String part : parts) {
            String[] keyValue = part.split(": ");
            if (keyValue.length == 2) {
                String key = keyValue[0].trim();
                String value = keyValue[1].trim();

                switch (key) {
                    case "ID":
                        idField.setText(value);
                        break;
                    case "Nombre":
                        nombreField.setText(value);
                        break;
                    case "Ubicación":
                        ubicacionField.setText(value);
                        break;
                    case "Número de habitaciones":
                        habitacionesField.setText(value);
                        break;
                    case "Tarifa":
                        tarifaField.setText(value);
                        break;
                    case "Observación": // Sprint 6
                        observacionField.setText(value);
                        break;
                }
            }
        }
    }

    // Método para actualizar un hotel
    private void actualizarHotel() {
        try {
            int id = Integer.parseInt(idField.getText());
            String nombre = nombreField.getText();
            String ubicacion = ubicacionField.getText();
            int numHabitaciones = Integer.parseInt(habitacionesField.getText());
            BigDecimal tarifa = new BigDecimal(tarifaField.getText());
            String observacion = observacionField.getText(); // Sprint 6

            String sql = "UPDATE Hoteles SET nombre = '" + nombre + "', ubicacion = '" + ubicacion +
                    "', numero_de_habitaciones = " + numHabitaciones +
                    ", tarifa = " + tarifa + ", observacion = '" + observacion + "' " +
                    "WHERE hotel_id = " + id;

            Statement statement = connection.createStatement();
            statement.executeUpdate(sql);

            JOptionPane.showMessageDialog(frame, "Hotel actualizado con éxito", "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);

            // Limpiar los campos después de la actualización
            idField.setText("");
            nombreField.setText("");
            ubicacionField.setText("");
            habitacionesField.setText("");
            tarifaField.setText("");
            observacionField.setText(""); // Sprint 6

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error al actualizar el hotel", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Método para borrar un hotel
    private void borrarHotel() {
        try {
            int id = Integer.parseInt(idField.getText());
            String sql = "DELETE FROM Hoteles WHERE hotel_id = " + id;
            Statement statement = connection.createStatement();
            statement.executeUpdate(sql);

            JOptionPane.showMessageDialog(frame, "Hotel borrado con éxito", "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);

            // Limpiar los campos después de la eliminación
            idField.setText("");
            nombreField.setText("");
            ubicacionField.setText("");
            habitacionesField.setText("");
            tarifaField.setText("");
            observacionField.setText(""); // Sprint 6

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error al borrar el hotel", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HotelAppGUIUpdate3());
    }
}