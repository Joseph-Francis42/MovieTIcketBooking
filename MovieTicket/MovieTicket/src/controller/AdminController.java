package controller;

import model.DatabaseHelper;
import view.AdminDashboard;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;


 
public class AdminController {
    
    private AdminDashboard view;
    private DatabaseHelper model;
    private BookingController mainController; 
    private Map<String, Integer> movieMap = new HashMap<>(); 

    public AdminController(AdminDashboard view, DatabaseHelper model, BookingController mainController) {
        this.view = view;
        this.model = model;
        this.mainController = mainController;
        
        this.attachListeners();
        this.loadAllAdminData();
    }
    
    private void attachListeners() {
        view.addAddMovieListener(e -> addMovie());
        view.addDeleteMovieListener(e -> deleteMovie());
        view.addAddShowtimeListener(e -> addShowtime());
        view.addDeleteShowtimeListener(e -> deleteShowtime());
        view.addRefreshBookingsListener(e -> loadBookingsTable());
    }
    
    private void loadAllAdminData() {
        loadMoviesTable();
        loadShowtimesTable();
        loadBookingsTable();
        loadMovieDropdown();
    }
    
    
    private void addMovie() {
        String title = view.getMovieTitle();
        String genre = view.getMovieGenre();
        int duration = view.getMovieDuration();
        String posterUrl = view.getPosterUrl();
        
        if (title.trim().isEmpty() || genre.trim().isEmpty() || posterUrl.trim().isEmpty()) { 
            view.showMessageDialog("All fields are required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        model.addMovie(title, genre, duration, posterUrl);
        
        view.clearMovieForm();
        loadMoviesTable();
        loadMovieDropdown();
        mainController.refreshMainViewMovies(); 
    }
    
    private void deleteMovie() {
        int movieId = view.getSelectedMovieIdFromTable();
        if (movieId == -1) {
            view.showMessageDialog("Please select a movie from the table to delete.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = view.showConfirmDialog("This will delete the movie AND all its showtimes and bookings. Are you sure?", "Confirm Deletion");
        if (confirm == JOptionPane.YES_OPTION) {
            model.deleteMovie(movieId);
            
            loadAllAdminData();
            mainController.refreshMainViewMovies(); 
        }
    }
    

    private void addShowtime() {
        String selectedMovie = view.getSelectedMovieFromDropdown();
        String time = view.getShowtimeText();
        double price = view.getShowtimePrice();
        
        if (selectedMovie == null || time.trim().isEmpty() || time.equals("HH:MM AM/PM")) {
             view.showMessageDialog("Please select a movie and enter a valid time.", "Error", JOptionPane.ERROR_MESSAGE);
             return;
        }
        
        int movieId = movieMap.get(selectedMovie);
        model.addShowtime(movieId, time, DatabaseHelper.TOTAL_SEATS, price);
        
        loadShowtimesTable();
    }
    
    private void deleteShowtime() {
        int showtimeId = view.getSelectedShowtimeIdFromTable();
        if (showtimeId == -1) {
             view.showMessageDialog("Please select a showtime from the table to delete.", "Error", JOptionPane.WARNING_MESSAGE);
             return;
        }
        
        int confirm = view.showConfirmDialog("This will delete the showtime AND all its bookings and seats. Are you sure?", "Confirm Deletion");
        if (confirm == JOptionPane.YES_OPTION) {
            model.deleteShowtime(showtimeId);
            
            loadShowtimesTable();
            loadBookingsTable();
        }
    }

    
    private DefaultTableModel buildTableModel(ResultSet rs) throws SQLException {
        var metaData = rs.getMetaData();
        int columnCount = metaData.getColumnCount();

        Vector<String> columnNames = new Vector<>();
        for (int i = 1; i <= columnCount; i++) {
            columnNames.add(metaData.getColumnName(i));
        }

        Vector<Vector<Object>> data = new Vector<>();
        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            for (int i = 1; i <= columnCount; i++) {
                row.add(rs.getObject(i));
            }
            data.add(row);
        }
        return new DefaultTableModel(data, columnNames) {
             public boolean isCellEditable(int row, int column) { return false; } 
        };
    }
    
    private void loadMoviesTable() {
        try (ResultSet rs = model.getAllMoviesForTable()) {
            view.setMoviesTable(buildTableModel(rs));
        } catch (SQLException e) {
            view.showMessageDialog("Error loading movies: " + e.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadShowtimesTable() {
        try (ResultSet rs = model.getAllShowtimesForTable()) {
            view.setShowtimesTable(buildTableModel(rs));
        } catch (SQLException e) {
            view.showMessageDialog("Error loading showtimes: " + e.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadBookingsTable() {
        try (ResultSet rs = model.getAllBookingsForTable()) {
            view.setBookingsTable(buildTableModel(rs));
        } catch (SQLException e) {
            view.showMessageDialog("Error loading bookings: " + e.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadMovieDropdown() {
        movieMap.clear();
        DefaultComboBoxModel<String> dropdownModel = new DefaultComboBoxModel<>();
        
        try (ResultSet rs = model.getAllMoviesForTable()) { 
            while (rs.next()) {
                String title = rs.getString("title");
                int id = rs.getInt("id");
                movieMap.put(title, id);
                dropdownModel.addElement(title);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        view.setMovieDropdown(dropdownModel);
    }
}
