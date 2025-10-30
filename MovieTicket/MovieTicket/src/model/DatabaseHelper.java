package model;

import java.sql.*;


import java.util.*;

public class DatabaseHelper {

    public static final int SEAT_ROWS = 6;
    public static final int SEAT_COLS = 10;
    public static final int TOTAL_SEATS = SEAT_ROWS * SEAT_COLS; // 60 Seats

    private static final String DB_URL = "jdbc:mysql://localhost:3306/movie_ticket_db";
    private static final String DB_USER = "admin";
    private static final String DB_PASSWORD = "admin123";


    public static Connection getConnection() throws SQLException {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new SQLException("MySQL JDBC Driver not found!", e);
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            
            stmt.execute("DROP TABLE IF EXISTS booking_seats");
            stmt.execute("DROP TABLE IF EXISTS seats");
            stmt.execute("DROP TABLE IF EXISTS bookings");
            stmt.execute("DROP TABLE IF EXISTS showtimes");
            stmt.execute("DROP TABLE IF EXISTS movies");



            stmt.execute("CREATE TABLE movies (" +
                         "id INT PRIMARY KEY AUTO_INCREMENT, " +
                         "title VARCHAR(255), " +
                         "genre VARCHAR(100), " +
                         "duration INT, " +
                         "poster_url VARCHAR(500))");



            stmt.execute("CREATE TABLE showtimes (" +
                         "id INT PRIMARY KEY AUTO_INCREMENT, " +
                         "movie_id INT, " +
                         "show_time VARCHAR(50), " +
                         "total_seats INT, " +
                         "available_seats INT, " +
                         "price DECIMAL(10, 2), " +
                         "FOREIGN KEY (movie_id) REFERENCES movies(id) ON DELETE CASCADE)");

            stmt.execute("CREATE TABLE bookings (" +
                         "id INT PRIMARY KEY AUTO_INCREMENT, " +
                         "showtime_id INT, " +
                         "customer_name VARCHAR(255), " +
                         "customer_phone VARCHAR(20), " +
                         "num_of_tickets INT, " +
                         "total_price DECIMAL(10, 2), " +
                         "booking_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                         "FOREIGN KEY (showtime_id) REFERENCES showtimes(id) ON DELETE CASCADE)");

            stmt.execute("CREATE TABLE seats (" +
                         "id INT PRIMARY KEY AUTO_INCREMENT, " +
                         "showtime_id INT, " +
                         "seat_number VARCHAR(10), " +
                         "is_booked BOOLEAN DEFAULT false, " +
                         "UNIQUE(showtime_id, seat_number), " +
                         "FOREIGN KEY (showtime_id) REFERENCES showtimes(id) ON DELETE CASCADE)");

            stmt.execute("CREATE TABLE booking_seats (" +
                         "booking_id INT, " +
                         "seat_number VARCHAR(10), " +
                         "FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE)");

            stmt.execute("INSERT INTO movies (title, genre, duration, poster_url) VALUES " +
                "('Inception', 'Sci-Fi', 148, 'C://Users//jobin//Downloads//ticketbooking//inception.jpeg')");
            stmt.execute("INSERT INTO movies (title, genre, duration, poster_url) VALUES " +
                "('The Dark Knight', 'Action', 152, 'C://Users//jobin//Downloads//ticketbooking//The dark knight.jpg')");
            stmt.execute("INSERT INTO movies (title, genre, duration, poster_url) VALUES " +
                "('Interstellar', 'Sci-Fi', 169, 'C://Users//jobin//Downloads//ticketbooking//interstellar.jpg')");



            
            int showtime1Id = -1;
            int showtime2Id = -1;
            int showtime3Id = -1;


            String sql1 = "INSERT INTO showtimes (movie_id, show_time, total_seats, available_seats, price) VALUES (1, '10:00 AM', "+TOTAL_SEATS+", "+TOTAL_SEATS+", 250.00)";
            stmt.executeUpdate(sql1, Statement.RETURN_GENERATED_KEYS);
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) showtime1Id = rs.getInt(1);
            }
            if (showtime1Id != -1) generateSeatsForShowtime(conn, showtime1Id, SEAT_ROWS, SEAT_COLS);


            String sql2 = "INSERT INTO showtimes (movie_id, show_time, total_seats, available_seats, price) VALUES (1, '01:00 PM', "+TOTAL_SEATS+", "+TOTAL_SEATS+", 250.00)";
            stmt.executeUpdate(sql2, Statement.RETURN_GENERATED_KEYS);
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) showtime2Id = rs.getInt(1);
            }
            if (showtime2Id != -1) generateSeatsForShowtime(conn, showtime2Id, SEAT_ROWS, SEAT_COLS);


            String sql3 = "INSERT INTO showtimes (movie_id, show_time, total_seats, available_seats, price) VALUES (2, '11:30 AM', "+TOTAL_SEATS+", "+TOTAL_SEATS+", 220.00)";
            stmt.executeUpdate(sql3, Statement.RETURN_GENERATED_KEYS);
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) showtime3Id = rs.getInt(1);
            }
            if (showtime3Id != -1) generateSeatsForShowtime(conn, showtime3Id, SEAT_ROWS, SEAT_COLS);
            
            System.out.println("Database initialized and populated with sample data.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void generateSeatsForShowtime(Connection conn, int showtimeId, int rows, int cols) throws SQLException {
        String sql = "INSERT INTO seats (showtime_id, seat_number, is_booked) VALUES (?, ?, false)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < rows; i++) {
                char rowChar = (char) ('A' + i);
                for (int j = 1; j <= cols; j++) {
                    String seatNumber = "" + rowChar + j;
                    pstmt.setInt(1, showtimeId);
                    pstmt.setString(2, seatNumber);
                    pstmt.addBatch();
                }
            }
            pstmt.executeBatch();
        }
    }

    public Map<String, String> getAllMoviesAndPosters() {
        Map<String, String> movies = new LinkedHashMap<>();
        String sql = "SELECT title, poster_url FROM movies ORDER BY title";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                movies.put(rs.getString("title"), rs.getString("poster_url"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return movies;
    }


    public Map<String, Integer> getShowtimesForMovie(int movieId) {
        Map<String, Integer> showtimes = new LinkedHashMap<>();
        String sql = "SELECT id, show_time, available_seats, price FROM showtimes WHERE movie_id = ? ORDER BY show_time";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, movieId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String time = rs.getString("show_time");
                    int seats = rs.getInt("available_seats");
                    int id = rs.getInt("id");
                    double price = rs.getDouble("price");
                    String displayString = String.format("%s - Rs. %.2f (%d seats available)", time, price, seats);
                    showtimes.put(displayString, id);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return showtimes;
    }

    public int getMovieId(String movieTitle) {
        String sql = "SELECT id FROM movies WHERE title = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, movieTitle);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
    
    public double getPriceForShowtime(int showtimeId) {
        String sql = "SELECT price FROM showtimes WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, showtimeId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("price");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public Map<String, Boolean> getSeatMapForShowtime(int showtimeId) {
        Map<String, Boolean> seatMap = new LinkedHashMap<>();
        String sql = "SELECT seat_number, is_booked FROM seats WHERE showtime_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, showtimeId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    seatMap.put(rs.getString("seat_number"), rs.getBoolean("is_booked"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return seatMap;
    }


  
    public Double bookTickets(int showtimeId, String customerName, String customerPhone, List<String> seatsToBook) {
        if (seatsToBook == null || seatsToBook.isEmpty()) {
            return null;
        }
        Connection conn = null;
        try {
            conn = getConnection();

            conn.setAutoCommit(false); 
            
            double pricePerTicket = getPriceForShowtime(showtimeId);
            if (pricePerTicket == 0.0) {
                 throw new SQLException("Invalid price, cannot book.");
            }
            double totalPrice = pricePerTicket * seatsToBook.size();


            String placeholders = String.join(",", java.util.Collections.nCopies(seatsToBook.size(), "?"));
            String checkSeatsSql = "SELECT seat_number FROM seats WHERE showtime_id = ? AND is_booked = true AND seat_number IN (" + placeholders + ") FOR UPDATE";
            try (PreparedStatement pstmt = conn.prepareStatement(checkSeatsSql)) {
                pstmt.setInt(1, showtimeId);
                for (int i = 0; i < seatsToBook.size(); i++) {
                    pstmt.setString(i + 2, seatsToBook.get(i));
                }
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) { 
                        // Seat is already taken
                        conn.rollback();
                        return null; 
                    }
                }
            }


            String updateSeatsSql = "UPDATE seats SET is_booked = true WHERE showtime_id = ? AND seat_number IN (" + placeholders + ")";
            try (PreparedStatement pstmt = conn.prepareStatement(updateSeatsSql)) {
                pstmt.setInt(1, showtimeId);
                for (int i = 0; i < seatsToBook.size(); i++) {
                    pstmt.setString(i + 2, seatsToBook.get(i));
                }
                pstmt.executeUpdate();
            }


            String updateShowtimeSql = "UPDATE showtimes SET available_seats = available_seats - ? WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateShowtimeSql)) {
                pstmt.setInt(1, seatsToBook.size());
                pstmt.setInt(2, showtimeId);
                pstmt.executeUpdate();
            }



            String insertBookingSql = "INSERT INTO bookings (showtime_id, customer_name, customer_phone, num_of_tickets, total_price) VALUES (?, ?, ?, ?, ?)";
            int bookingId = -1;
            try (PreparedStatement pstmt = conn.prepareStatement(insertBookingSql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setInt(1, showtimeId);
                pstmt.setString(2, customerName);
                pstmt.setString(3, customerPhone); 
                pstmt.setInt(4, seatsToBook.size());
                pstmt.setDouble(5, totalPrice);
                pstmt.executeUpdate();
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        bookingId = generatedKeys.getInt(1);
                    } else {
                        throw new SQLException("Creating booking failed, no ID obtained.");
                    }
                }
            }

            // 5. Link the booked seats to the booking record
            String insertBookingSeatsSql = "INSERT INTO booking_seats (booking_id, seat_number) VALUES (?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertBookingSeatsSql)) {
                for (String seat : seatsToBook) {
                    pstmt.setInt(1, bookingId);
                    pstmt.setString(2, seat);
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
            }


            conn.commit();
            return totalPrice;

        } catch (SQLException e) {
            e.printStackTrace();

            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            return null;
        } finally {

            try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } } catch (SQLException e) { e.printStackTrace(); }
        }
    }
    


    public void addMovie(String title, String genre, int duration, String posterUrl) {
        String sql = "INSERT INTO movies (title, genre, duration, poster_url) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, title);
            pstmt.setString(2, genre);
            pstmt.setInt(3, duration);
            pstmt.setString(4, posterUrl);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteMovie(int movieId) {

        String deleteMovieSql = "DELETE FROM movies WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmtMovie = conn.prepareStatement(deleteMovieSql)) {
            pstmtMovie.setInt(1, movieId);
            pstmtMovie.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addShowtime(int movieId, String showTime, int totalSeats, double price) {
        String sql = "INSERT INTO showtimes (movie_id, show_time, total_seats, available_seats, price) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = getConnection();

            conn.setAutoCommit(false); 
            
            int showtimeId = -1;
            try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setInt(1, movieId);
                pstmt.setString(2, showTime);
                pstmt.setInt(3, totalSeats);
                pstmt.setInt(4, totalSeats);

                pstmt.setDouble(5, price);
                pstmt.executeUpdate();
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        showtimeId = generatedKeys.getInt(1);
                    } else {
                        throw new SQLException("Creating showtime failed, no ID obtained.");
                    }
                }
            }
            

            generateSeatsForShowtime(conn, showtimeId, SEAT_ROWS, SEAT_COLS);
            

            conn.commit(); 
        } catch (SQLException e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
        } finally {
            try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } } catch (SQLException ex) { ex.printStackTrace(); }
        }
    }

    public void deleteShowtime(int showtimeId) {

        String deleteShowtimesSql = "DELETE FROM showtimes WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmtShowtimes = conn.prepareStatement(deleteShowtimesSql)) {
            pstmtShowtimes.setInt(1, showtimeId);
            pstmtShowtimes.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



    public ResultSet getAllMoviesForTable() throws SQLException {
        Connection conn = getConnection();
        Statement stmt = conn.createStatement();
        return stmt.executeQuery("SELECT id, title, genre, duration, poster_url FROM movies ORDER BY title");
    }

    public ResultSet getAllShowtimesForTable() throws SQLException {
        Connection conn = getConnection();
        Statement stmt = conn.createStatement();
        String sql = "SELECT s.id, m.title, s.show_time, s.price, s.total_seats, s.available_seats " +
                     "FROM showtimes s JOIN movies m ON s.movie_id = m.id " +
                     "ORDER BY m.title, s.show_time";
        return stmt.executeQuery(sql);
    }

    public ResultSet getAllBookingsForTable() throws SQLException {
        Connection conn = getConnection();
        Statement stmt = conn.createStatement();
        String sql = "SELECT b.id, b.customer_name, b.customer_phone, m.title, s.show_time, b.num_of_tickets, b.total_price, b.booking_time " +
                     "FROM bookings b " +
                     "JOIN showtimes s ON b.showtime_id = s.id " +
                     "JOIN movies m ON s.movie_id = m.id " +
                     "ORDER BY b.booking_time DESC";
        return stmt.executeQuery(sql);
    }
}