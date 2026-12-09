import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.sql.*;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class DBHelper {
    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;
    private static final DateTimeFormatter IST_FORMATTER =
        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss").withZone(ZoneId.of("Asia/Kolkata"));

    static {
        Map<String, String> env = loadEnvFile(".env");
        URL = getEnvValue(env, "URL", "jdbc:mysql://localhost:3306/auction_db?serverTimezone=Asia/Kolkata");
        String userVal = getEnvValue(env, "USER", null);
        USER = userVal;
        PASSWORD = getEnvValue(env, "PASSWORD", "8723");
    }

    private static Map<String, String> loadEnvFile(String filePath) {
        Map<String, String> map = new HashMap<>();
        File file = new File(filePath);
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }
                    int eqIndex = line.indexOf('=');
                    if (eqIndex != -1) {
                        String key = line.substring(0, eqIndex).trim();
                        String val = line.substring(eqIndex + 1).trim();
                        if ((val.startsWith("\"") && val.endsWith("\"")) ||
                            (val.startsWith("'") && val.endsWith("'"))) {
                            val = val.substring(1, val.length() - 1);
                        }
                        map.put(key, val);
                    }
                }
            } catch (IOException e) {
                System.err.println("[Notice] Could not read .env file: " + e.getMessage());
            }
        }
        return map;
    }

    private static String getEnvValue(Map<String, String> fileEnv, String key, String defaultValue) {
        if (fileEnv.containsKey(key)) {
            return fileEnv.get(key);
        }
        String sysEnv = System.getenv(key);
        if (sysEnv != null && !sysEnv.isEmpty()) {
            return sysEnv;
        }
        return defaultValue;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static int saveItem(Item item) throws SQLException {
        String sql = "INSERT INTO items (name, start_price, min_increment) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, item.getName());
            stmt.setInt(2, item.getStartPrice());
            stmt.setInt(3, item.getMinIncrement());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int generatedId = rs.getInt(1);
                    item.setId(generatedId);
                    return generatedId;
                }
            }
        }
        return -1;
    }

    public static void saveBid(int itemId, Bid bid) throws SQLException {
        String sql = "INSERT INTO bids (item_id, bidder_name, amount) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, itemId);
            stmt.setString(2, bid.getBidder());
            stmt.setInt(3, bid.getAmount());
            stmt.executeUpdate();
        }
    }

    public static void saveBids(int itemId, ArrayList<Bid> bids) throws SQLException {
        String sql = "INSERT INTO bids (item_id, bidder_name, amount) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (Bid bid : bids) {
                stmt.setInt(1, itemId);
                stmt.setString(2, bid.getBidder());
                stmt.setInt(3, bid.getAmount());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    public static void saveResult(int itemId, String winner, int finalPrice) throws SQLException {
        String sql = "UPDATE items SET winner = ?, final_price = ? WHERE item_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, winner);
            stmt.setInt(2, finalPrice);
            stmt.setInt(3, itemId);
            stmt.executeUpdate();
        }
    }

    public static ArrayList<Item> getAllItems() throws SQLException {
        ArrayList<Item> list = new ArrayList<>();
        String sql = "SELECT item_id, name, start_price, min_increment, winner, final_price FROM items ORDER BY item_id";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Item item = new Item(
                    rs.getInt("item_id"),
                    rs.getString("name"),
                    rs.getInt("start_price"),
                    rs.getInt("min_increment")
                );
                item.setWinner(rs.getString("winner"));
                item.setFinalPrice(rs.getInt("final_price"));
                list.add(item);
            }
        }
        return list;
    }

    public static Item getItemById(int itemId) throws SQLException {
        String sql = "SELECT item_id, name, start_price, min_increment, winner, final_price FROM items WHERE item_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, itemId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Item item = new Item(
                        rs.getInt("item_id"),
                        rs.getString("name"),
                        rs.getInt("start_price"),
                        rs.getInt("min_increment")
                    );
                    item.setWinner(rs.getString("winner"));
                    item.setFinalPrice(rs.getInt("final_price"));
                    return item;
                }
            }
        }
        return null;
    }

    public static ArrayList<String> getBidHistory(int itemId) throws SQLException {
        ArrayList<String> list = new ArrayList<>();
        String sql = "SELECT bid_id, bidder_name, amount, placed_at FROM bids WHERE item_id = ? ORDER BY bid_id";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, itemId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int bidId = rs.getInt("bid_id");
                    String bidder = rs.getString("bidder_name");
                    int amount = rs.getInt("amount");
                    Timestamp placedAtTs = rs.getTimestamp("placed_at");
                    String placedAt = (placedAtTs != null)
                        ? IST_FORMATTER.format(placedAtTs.toInstant())
                        : "N/A";
                    list.add("#" + bidId + " | " + bidder + " bid " + amount + " (at " + placedAt + " IST)");
                }
            }
        }
        return list;
    }
}
