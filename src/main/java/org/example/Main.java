package org.example;

import javax.xml.crypto.dsig.spec.XSLTTransformParameterSpec;
import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class Main {
    private static String URL;
    private static String USER;
    private static String PASSWORD;

    public static void main(String[] args) {

        // Cargar las propiedades de conexión
        loadDatabaseProperties();

        // Conectar a la base de datos
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {

            mostrarEstudiantesPorCasa(conn, "Gryffindor");

            obtenerMascotaEstudiante(conn, "Hermione", "Granger");

            mostrarNumerosEstudiantesCasa(conn);

            // insertarAsignatura(conn, "AD", "info3", true);

            modificarAulaAsignatura(conn, "Info4" , 1);

        } catch (SQLException e) {
            System.err.println("Error al conectar a la base de datos: " + e.getMessage());
        }
    }

    private static void loadDatabaseProperties() {
        Properties properties = new Properties();
        try (InputStream input = Main.class.getClassLoader().getResourceAsStream("db.properties")) {
            properties.load(input);
            URL = properties.getProperty("db.url");
            USER = properties.getProperty("db.user");
            PASSWORD = properties.getProperty("db.password");
        } catch (IOException ex) {
            System.err.println("Error al cargar el archivo de propiedades: " + ex.getMessage());
        }
    }

    // 1. Ejemplo de SQL Injection
    public static void mostrarSQLInjection(Connection conn, String username, String password) {
        try (Statement stmt = conn.createStatement()) {
            String sql = "SELECT * FROM usuarios WHERE username = '" + username + "' AND password = '" + password + "';";
            System.out.println("Ejecutando consulta vulnerable: " + sql);

            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id_usuario") +
                        " - Usuario: " + rs.getString("username") +
                        " - Contraseña: " + rs.getString("password"));
            }

            rs.close();
        } catch (SQLException e) {
            System.err.println("Error al ejecutar la consulta: " + e.getMessage());
        }
    }

    // 1. Consulta de estudiantes por casa
    public static void mostrarEstudiantesPorCasa(Connection conn, String casa) {
        try {
            String sql = "SELECT * FROM estudiante as e JOIN Casa as c on e.id_casa = c.id_casa WHERE c.nombre_casa = ?";

            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, casa);

            ResultSet rs = pstmt.executeQuery();
            System.out.println("Ejecutando consulta segura: " + sql);

            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id_estudiante") +
                        " - Nombre: " + rs.getString("nombre") +
                        " - Apellido: " + rs.getString("apellido") +
                        " - ID Casa: " + rs.getInt("id_casa") +
                        " - Año Curso " + rs.getInt("anyo_curso") +
                        " - Fecha_nacimiento: " + rs.getDate("fecha_nacimiento"));
            }

            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            System.err.println("Error al ejecutar la consulta: " + e.getMessage());
        }
    }

    // 2. Obtener la mascota de un estudiante específico
    public static void obtenerMascotaEstudiante(Connection conn, String nombre, String apellido) {
        try {
            String sql = "SELECT * FROM mascota as m JOIN estudiante as e on e.id_estudiante = m.id_estudiante WHERE m.id_estudiante = (SELECT e2.id_estudiante from estudiante as e2 where e2.nombre = ? and e2.apellido = ?)";

            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, nombre);
            pstmt.setString(2, apellido);

            ResultSet rs = pstmt.executeQuery();
            System.out.println("Ejecutando consulta segura: " + sql);

            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id_mascota") +
                        " - Nombre: " + rs.getString("nombre_mascota") +
                        " - Especie: " + rs.getString("especie") +
                        " - ID Estudiante: " + rs.getInt("id_estudiante"));
            }

            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            System.err.println("Error al ejecutar la consulta: " + e.getMessage());
        }
    }

    // 3. Número de estudiantes por casa
    public static void mostrarNumerosEstudiantesCasa(Connection conn) {
        try {
        String sql = "SELECT c.nombre_casa, count(e.*) FROM casa as c JOIN estudiante as e ON c.id_casa = e.id_casa group by c.id_casa";

            PreparedStatement pstmt = conn.prepareStatement(sql);

            ResultSet rs = pstmt.executeQuery();
            System.out.println("Ejecutando consulta segura: " + sql);

            while (rs.next()) {
                System.out.println("Casa: " + rs.getString("nombre_casa") +
                        " - count: " + rs.getInt("count"));
            }

            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            System.err.println("Error al ejecutar la consulta: " + e.getMessage());
        }
    }

    // 4. Insertar una nueva asignatura
    public static int insertarAsignatura(Connection conn, String nombre_asignatura, String aula, Boolean obligatoria) {
        int idGenerado = -1;  // Para almacenar el ID del nuevo usuario
        try {
            String sql = "INSERT INTO asignatura (nombre_asignatura, aula, obligatoria) VALUES (?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, nombre_asignatura);
            pstmt.setString(2, aula);
            pstmt.setBoolean(3, obligatoria);

            int filasAfectadas = pstmt.executeUpdate();
            System.out.println("Filas afectadas al insertar: " + filasAfectadas);

            // Obtener el ID generado
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                idGenerado = rs.getInt(1);
            }
            rs.close();
            pstmt.close();
            System.out.println("Usuario insertado con ID: " + idGenerado);
        } catch (SQLException e) {
            System.err.println("Error al insertar el usuario: " + e.getMessage());
            return -1;
        }
        return idGenerado;
    }

    // 5. Modificar el aula de una asignatura
    public static void modificarAulaAsignatura(Connection conn, String aula, int id_asignatura) {
        try {
            String sql = "UPDATE asignatura SET aula = ? WHERE id_asignatura = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, aula);
            pstmt.setInt(2, id_asignatura);

            int filasAfectadas = pstmt.executeUpdate();
            System.out.println("Filas afectadas al modificar: " + filasAfectadas);
            pstmt.close();
        } catch (SQLException e) {
            System.err.println("Error al modificar el usuario: " + e.getMessage());
        }
    }

    // 3. Ejemplo de Inserción
    public static int insertarUsuario(Connection conn, String username, String password, String email) {
        int idGenerado = -1;  // Para almacenar el ID del nuevo usuario
        try {
            String sql = "INSERT INTO usuarios (username, password, email) VALUES (?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, email);

            int filasAfectadas = pstmt.executeUpdate();
            System.out.println("Filas afectadas al insertar: " + filasAfectadas);

            // Obtener el ID generado
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                idGenerado = rs.getInt(1);
            }
            rs.close();
            pstmt.close();
            System.out.println("Usuario insertado con ID: " + idGenerado);
        } catch (SQLException e) {
            System.err.println("Error al insertar el usuario: " + e.getMessage());
            return -1;
        }
        return idGenerado;
    }

    // 4. Ejemplo de Modificación
    public static void modificarUsuario(Connection conn, String username, String nuevaPassword) {
        try {
            String sql = "UPDATE usuarios SET password = ? WHERE username = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, nuevaPassword);
            pstmt.setString(2, username);

            int filasAfectadas = pstmt.executeUpdate();
            System.out.println("Filas afectadas al modificar: " + filasAfectadas);
            pstmt.close();
        } catch (SQLException e) {
            System.err.println("Error al modificar el usuario: " + e.getMessage());
        }
    }

    // 5. Ejemplo de Borrado
    public static void borrarUsuario(Connection conn, int idUsuario) {
        try {
            String sqlBorrarUsuario = "DELETE FROM usuarios WHERE id_usuario = ?";
            PreparedStatement pstmtUsuario = conn.prepareStatement(sqlBorrarUsuario);
            pstmtUsuario.setInt(1, idUsuario);
            pstmtUsuario.executeUpdate();
            pstmtUsuario.close();

            System.out.println("Usuario y cuenta borrados con éxito.");
        } catch (SQLException e) {
            System.err.println("Error al borrar el usuario: " + e.getMessage());
        }
    }
}