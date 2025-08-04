package view;
import dao.Conexion;
import dao.UsuarioDAO;
import model.Usuario;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import view.PanelEditor;
import view.PanelRenderer;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.util.List;

public class FormularioRegistro extends JFrame{
    private JTextField txtNombre;
    private JTextField txtEmail;
    private JButton btnGuardar;
    private JTable tabla;
    private JTextField txtBuscar;
    private JButton btnBuscar;
    private DefaultTableModel modelo;

    private UsuarioDAO usuarioDAO;

    public FormularioRegistro(Connection conexion){
        this.usuarioDAO = new UsuarioDAO(conexion);

        setTitle("Registro de usuarios");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panelFormulario = new JPanel(new GridLayout(3, 2, 10, 10));
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Agregar nuevo usuario"));

        panelFormulario.add(new JLabel("Nombre"));
        txtNombre = new JTextField();
        txtNombre.setPreferredSize(new Dimension(200, 25));
        panelFormulario.add(txtNombre);

        panelFormulario.add(new JLabel("Email"));
        txtEmail = new JTextField();
        txtEmail.setPreferredSize(new Dimension(200, 25));
        panelFormulario.add(txtEmail);

        btnGuardar = new JButton("Guardar");
        panelFormulario.add(btnGuardar);

        panelFormulario.setPreferredSize(new Dimension(300, panelFormulario.getPreferredSize().height));

        //Barra de búsqueda

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        txtBuscar = new JTextField();
        txtBuscar.setText("Buscar por nombre, ID o email");
        txtBuscar.setForeground(Color.GRAY);

        // Esta parte del código simula un placeholder
        txtBuscar.addFocusListener(new java.awt.event.FocusAdapter() {
                public void focusGained(java.awt.event.FocusEvent e){
                    if(txtBuscar.getText().equals("Buscar por nombre, ID o email")){
                        txtBuscar.setText("");
                        txtBuscar.setForeground(Color.BLACK);
                    }
                }

                public void focusLost(java.awt.event.FocusEvent e){
                    if(txtBuscar.getText().isEmpty()){
                        txtBuscar.setForeground(Color.GRAY);
                        txtBuscar.setText("Buscar por nombre, ID o email");
                    }
                }
        });


        btnBuscar = new JButton("🔍");
        panelBusqueda.add(txtBuscar);
        panelBusqueda.add(btnBuscar);

        panelFormulario.add(panelBusqueda);
        add(panelFormulario, BorderLayout.NORTH);


        // Tabla inferior
        modelo = new DefaultTableModel();
        modelo = new DefaultTableModel(){
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3;
            }
        };

        modelo.addColumn("ID");
        modelo.addColumn("Nombre");
        modelo.addColumn("Email");
        modelo.addColumn("Acciones");

        tabla = new JTable(modelo);
        tabla.setRowHeight(40);
        JScrollPane scroll = new JScrollPane(tabla);

        cargarUsuarios();
        btnGuardar.addActionListener((ActionEvent e) -> guardarUsuario());
        txtNombre.addActionListener((ActionEvent e) -> guardarUsuario());
        txtEmail.addActionListener((ActionEvent e) -> guardarUsuario());

        // Layout principal
        setLayout(new BorderLayout());

        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.add(panelFormulario, BorderLayout.WEST);
        panelSuperior.add(panelBusqueda, BorderLayout.CENTER);

        add(panelSuperior, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);


        btnBuscar.addActionListener(e -> buscarUsuario());
        txtBuscar.addActionListener(e -> buscarUsuario());
        setVisible(true);
    }

    // Método para guardar usuario
    private void guardarUsuario(){
        String nombre = txtNombre.getText().trim();
        String email = txtEmail.getText().trim();

        if(nombre.isEmpty() || email.isEmpty()){
            JOptionPane.showMessageDialog(this, "❌ Todos los campos son obligatorios");
            return;
        }

        if(!emailValidado(email)){
            JOptionPane.showMessageDialog(this, "❌ El email no tiene el formato correcto");
            return;
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setEmail(email);

        if(usuarioDAO.guardar(usuario)){
            JOptionPane.showMessageDialog(this, "✅ Usuario guardado.");
            txtNombre.setText("");
            txtEmail.setText("");
            cargarUsuarios(); //Esta parte recarga la tabla.
        }else{
            JOptionPane.showMessageDialog(this, "❌ Error al guardar");
        }
    }

    private void cargarUsuarios(){
        modelo.setRowCount(0); // Limpia la tabla
        List<Usuario> lista = usuarioDAO.obtenerTodos();

        for (Usuario u : lista){
            JButton btnEditar = new JButton("🖍 Editar");
            btnEditar.addActionListener(e -> abrirFormularioEdicion(u));

            JButton btnEliminar = new JButton("❌ Eliminar");
            btnEliminar.addActionListener(e -> eliminarUsuario(u.getId()));

            JPanel panelAcciones = new JPanel();
            panelAcciones.add(btnEditar);
            panelAcciones.add(btnEliminar);

            modelo.addRow(new Object[]{u.getId(), u.getNombre(), u.getEmail(), panelAcciones});
        }

        tabla.getColumn("Acciones").setCellRenderer(new PanelRenderer());
        tabla.getColumn("Acciones").setCellEditor(new PanelEditor(new JCheckBox()));
    }

    private void eliminarUsuario(int id){
        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Estás seguro de eliminar este usuario", "Confirmar", JOptionPane.YES_NO_OPTION);

        if(confirmar == JOptionPane.YES_NO_OPTION){
            if(usuarioDAO.eliminar(id)){
                // Se detiene la edición activa antes de modificar la tabla
                if(tabla.isEditing()){
                    tabla.getCellEditor().stopCellEditing();
                }
                JOptionPane.showMessageDialog(this, "✅ Usuario eliminado");
                cargarUsuarios();
            }
        }else{
            JOptionPane.showMessageDialog(this, "❌ No se pudo eliminar usuario");
        }
    }

    public void abrirFormularioEdicion(Usuario usuario){
        new FormularioEdicion(usuario, usuarioDAO, this::cargarUsuarios);
    }

    public boolean emailValidado(String email){
        String regex = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";
        return email.matches(regex);
    }

    private void buscarUsuario(){
        String termino = txtBuscar.getText().trim().toLowerCase();
        if(termino.isEmpty()){
            cargarUsuarios();
            return;
        }

        modelo.setRowCount(0);
        List<Usuario> lista = usuarioDAO.obtenerTodos();
        for(Usuario u : lista){
            String id = String.valueOf(u.getId());
            String nombre = u.getNombre().toLowerCase();
            String email = u.getEmail().toLowerCase();

            if(id.contains(termino) || nombre.contains(termino) || email.contains(termino)){
                JButton btnEditar = new JButton("🖍 Editar");
                btnEditar.addActionListener(e -> abrirFormularioEdicion(u));

                JButton btnEliminar = new JButton("❌ Eliminar");
                btnEliminar.addActionListener(e -> eliminarUsuario(u.getId()));

                JPanel panelAcciones = new JPanel();
                panelAcciones.add(btnEditar);
                panelAcciones.add(btnEliminar);

                modelo.addRow(new Object[]{u.getId(), u.getNombre(), u.getEmail(), panelAcciones});
            }
        }

        tabla.getColumn("Acciones").setCellRenderer(new PanelRenderer());
        tabla.getColumn("Acciones").setCellEditor(new PanelEditor(new JCheckBox()));
    }
}
