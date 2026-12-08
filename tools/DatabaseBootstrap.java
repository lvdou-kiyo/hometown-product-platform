import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.DriverManager;
import java.sql.Statement;

public class DatabaseBootstrap {
    public static void main(String[] args) throws Exception {
        String password = args.length > 0 ? args[0] : "root";
        String url = "jdbc:mysql://127.0.0.1:3306/?useUnicode=true"
                + "&characterEncoding=utf8&serverTimezone=Asia/Shanghai"
                + "&useSSL=false&allowPublicKeyRetrieval=true";
        if (args.length > 1 && "inspect".equals(args[1])) {
            inspect(url, password);
            return;
        }
        execute(url, password, "docs/database/schema.sql");
        execute(url, password, "docs/database/data.sql");
        System.out.println("Database bootstrap completed.");
    }

    private static void inspect(String url, String password) throws Exception {
        try (Connection connection = DriverManager.getConnection(url, "root", password);
             Statement statement = connection.createStatement()) {
            try (ResultSet rs = statement.executeQuery(
                    "SELECT SCHEMA_NAME FROM information_schema.SCHEMATA "
                            + "WHERE SCHEMA_NAME = 'hometown_market'")) {
                System.out.println("hometown_market exists: " + rs.next());
            }
            try (ResultSet rs = statement.executeQuery(
                    "SELECT COUNT(*) FROM information_schema.TABLES "
                            + "WHERE TABLE_SCHEMA = 'hometown_market'")) {
                rs.next();
                System.out.println("hometown_market table count: " + rs.getInt(1));
            }
        }
    }

    private static void execute(String url, String password, String file) throws Exception {
        String content = new String(Files.readAllBytes(Paths.get(file)), StandardCharsets.UTF_8)
                .replaceAll("(?m)^--.*$", "");
        try (Connection connection = DriverManager.getConnection(url, "root", password);
             Statement statement = connection.createStatement()) {
            for (String sql : content.split(";")) {
                String normalized = sql.trim();
                if (!normalized.isEmpty()) {
                    statement.execute(normalized);
                }
            }
        }
        System.out.println("Executed " + file);
    }
}
