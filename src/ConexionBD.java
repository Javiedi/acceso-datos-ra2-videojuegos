import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {

    private static final String CONFIG_FILE = "config.properties";
    private static final String DEFAULT_SQLITE_URL = "jdbc:sqlite:refugio.db";
    private static final String ENV_PASSWORD_KEY = "AD_DB_PASSWORD";

    public static Connection obtenerConexion() throws SQLException, IOException {
        Properties props = cargarPropiedades();

        String url = props.getProperty("db.url", DEFAULT_SQLITE_URL).trim();
        String user = props.getProperty("db.user", "").trim();
        String password = resolverPassword(props.getProperty("db.password", "").trim());

        if (url.startsWith("jdbc:sqlite:")) {
            return DriverManager.getConnection(url);
        }

        return DriverManager.getConnection(url, user, password);
    }

    private static Properties cargarPropiedades() throws IOException {
        Properties props = new Properties();
        Path rutaConfig = Paths.get(CONFIG_FILE);

        if (Files.exists(rutaConfig)) {
            try (InputStream in = Files.newInputStream(rutaConfig)) {
                props.load(in);
            }
            return props;
        }

        try (InputStream classLoaderStream = ConexionBD.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (classLoaderStream != null) {
                props.load(classLoaderStream);
            }
        }

        return props;
    }

    private static String resolverPassword(String propPassword) {
        String envPassword = System.getenv(ENV_PASSWORD_KEY);
        if (envPassword != null && !envPassword.isBlank()) {
            return envPassword;
        }
        return propPassword;
    }

    public static void main(String[] args) {
        try (Connection conn = obtenerConexion()) {
            System.out.println("Conexión correcta a: " + conn.getMetaData().getURL());
            System.out.println("Driver JDBC: " + conn.getMetaData().getDriverName());
        } catch (Exception e) {
            System.err.println("Error de conexión: " + e.getMessage());
            e.printStackTrace();
        }
    }
}