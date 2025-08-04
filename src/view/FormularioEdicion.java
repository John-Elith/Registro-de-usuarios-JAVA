package view;

import dao.UsuarioDAO;
import model.Usuario;

import javax.swing.*;
import java.awt.*;

public class FormularioEdicion extends JFrame{
    private JTextField txtNombre;
    private JTextField txtEmail;
    private JButton btnActualizar;

    private Usuario usuario;
    private UsuarioDAO usuarioDAO;
    private Runnable refrescarTabla;

    public FormularioEdicion(Usuario usuario, UsuarioDAO usuarioDAO,
                             Runnable refrescarTabla){
        this.usuario = usuario;
        this.usuarioDAO = usuarioDAO;
        this.refrescarTabla = refrescarTabla;

        setTitle("Editar usuario");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Cierra solo esta ventana

        // Panel del formulario
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Modificar datos del usuario"));

        panel.add(new JLabel("Nombre"));
        txtNombre = new JTextField(usuario.getNombre());
        panel.add(txtNombre);

        panel.add(new JLabel("Email"));
        txtEmail = new JTextField(usuario.getEmail());
        panel.add(txtEmail);

        btnActualizar = new JButton("Actualizar");
        panel.add(new JLabel());
        panel.add(btnActualizar);

        add(panel);

        // Acción para el botón y al pulsar Enter
        btnActualizar.addActionListener(e -> actualizar());
        txtNombre.addActionListener(e -> actualizarSiCamposValidos());
        txtEmail.addActionListener(e -> actualizarSiCamposValidos());

        setVisible(true);
    }

    private void actualizarSiCamposValidos(){
        if(!txtNombre.getText().trim().isEmpty() && !txtEmail.getText().trim().isEmpty()){
            actualizar();
        }else{
            JOptionPane.showMessageDialog(this, "❌ Todos los campos deben llenarse.");
        }
    }

    private void actualizar(){
        String nuevoNombre = txtNombre.getText().trim();
        String nuevoEmail = txtEmail.getText().trim();

        if(nuevoNombre.isEmpty() || nuevoEmail.isEmpty()){
            JOptionPane.showMessageDialog(this, "❌ Todos los campos son obligatorios");
            return;
        }

        if(!emailValido(nuevoEmail)){
            JOptionPane.showMessageDialog(this, "❌ El email no tiene un formato válido.");
            return;
        }

        usuario.setNombre(nuevoNombre);
        usuario.setEmail(nuevoEmail);

        if(usuarioDAO.actualizar(usuario)){
            JOptionPane.showMessageDialog(this, "✅ Usuario actualizado.");
            refrescarTabla.run();
            dispose();
        }else{
            JOptionPane.showMessageDialog(this, "❌ Error al actualizar el usuario.");
        }
    }

    public boolean emailValido(String email){
        String regex = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";
        return email.matches(regex);
    }
}
