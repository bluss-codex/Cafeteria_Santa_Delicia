package com.santadelicia.util;

import com.santadelicia.exception.PersistenciaException;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {

    private static final String ARCHIVO_CONFIG = "db.properties";
    private static Properties config;

    private DatabaseConnection() {
    }

    public static Connection obtener() throws PersistenciaException {
        Properties p = cargarConfiguracion();
        try {
            return DriverManager.getConnection(p.getProperty("db.url"), p.getProperty("db.user"),
                    p.getProperty("db.password", ""));
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo conectar con la base de datos. Verifique que MySQL esté activo "
                    + "y que los datos de db.properties sean correctos. Detalle: " + e.getMessage(), e);
        }
    }

    private static synchronized Properties cargarConfiguracion() throws PersistenciaException {
        if (config == null) {
            Path ruta = Path.of(ARCHIVO_CONFIG);
            if (!Files.exists(ruta)) {
                throw new PersistenciaException("No se encontró el archivo " + ARCHIVO_CONFIG + " en la carpeta del proyecto. "
                        + "rellene los datos con su informacion en db.properties al comienzo de la carpeta.");
            }
            Properties leidas = new Properties();
            try (Reader lector = Files.newBufferedReader(ruta)) {
                leidas.load(lector);
            } catch (IOException e) {
                throw new PersistenciaException("No se pudo leer " + ARCHIVO_CONFIG + ": " + e.getMessage(), e);
            }
            if (leidas.getProperty("db.url") == null || leidas.getProperty("db.user") == null) {
                throw new PersistenciaException(ARCHIVO_CONFIG + " debe definir db.url y db.user.");
            }
            config = leidas;
        }
        return config;
    }
}
