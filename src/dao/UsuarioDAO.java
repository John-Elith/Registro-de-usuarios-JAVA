package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Usuario;


import javax.swing.*;

public class UsuarioDAO {
    private Connection conexion;

    public UsuarioDAO(Connection conexion){
        this.conexion = conexion;
    }

    public List<Usuario> obtenerTodos(){
        List<Usuario> lista = new ArrayList<>();

        String sql = "SELECT * FROM usuarios";

        try(PreparedStatement stmt = conexion.prepareStatement(sql)){
            ResultSet rs = stmt.executeQuery();

            while ((rs.next())){
                Usuario u = new Usuario();
                u.setId(rs.getInt("id"));
                u.setNombre(rs.getString("nombre"));
                u.setEmail(rs.getString("email"));
                lista.add(u);
            }
        }catch (SQLException e){
            e.printStackTrace();
        }

        return lista;
    }

    public boolean guardar(Usuario usuario){
        String sql = "INSERT INTO usuarios (nombre, email) VALUES (?, ?)";

        try(PreparedStatement stmt = conexion.prepareStatement(sql)){
            stmt.setString(1, usuario.getNombre());
            stmt.setString(2, usuario.getEmail());

            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;
        }catch (SQLException e){
            e.printStackTrace();
            return false;
        }
    }

    public boolean actualizar(Usuario usuario){
        String sql = "UPDATE usuarios SET nombre = ?, email = ? WHERE id = ?";

        try(PreparedStatement stmt = conexion.prepareStatement(sql)){
            stmt.setString(1, usuario.getNombre());
            stmt.setString(2, usuario.getEmail());
            stmt.setInt(3, usuario.getId());

            int filasActualizadas = stmt.executeUpdate();
            return filasActualizadas > 0;

        }catch (SQLException e){
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminar(int id){
        String sql = "DELETE FROM usuarios WHERE id = ?";

        try(PreparedStatement stmt = conexion.prepareStatement(sql)) {
            stmt.setInt(1, id);

            int filasAfectadas = stmt.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e){
            e.printStackTrace();
            return false;
        }
    }
}
