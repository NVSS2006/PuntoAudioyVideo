package org.project.proyectopundovideoaudio.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {

    private static final String WALLET_DIR = "C:/Users/PC/Desktop/ProyectoPuntoVideoAudio/Wallet_FM2006";
    private static final String SERVICIO = "fm2006_high";
    private static final String URL = "jdbc:oracle:thin:@" + SERVICIO + "?TNS_ADMIN=" + WALLET_DIR;

    private static final String USUARIO = "ADMIN";
    private static final String CONTRASENA = "PanQuesoJamon_2006";

    static {
        try {
            Class.forName("oracle.jdbc.OracleDriver");
            System.setProperty("oracle.net.tns_admin", WALLET_DIR);
            System.setProperty("javax.net.ssl.trustStoreType", "SSO");
            System.setProperty("javax.net.ssl.keyStoreType", "SSO");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("No se encontró el driver JDBC de Oracle: " + e.getMessage());
        }
    }

    private ConexionBD() {
    }

    public static Connection obtenerConexion() throws SQLException {
        Properties props = new Properties();
        props.setProperty("user", USUARIO);
        props.setProperty("password", CONTRASENA);
        props.setProperty("oracle.net.tns_admin", WALLET_DIR);
        return DriverManager.getConnection(URL, props);
    }
}
