package view;

import model.DatabaseHelper; 

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;


public class AdminDashboard extends JFrame {

    private JTable moviesTable, showtimesTable, bookingsTable;
    private JComboBox<String> movieDropdown; 
    
    private JTextField titleField, genreField, posterUrlField, timeField;
    private JSpinner durationSpinner, priceSpinner;
    
    private JButton addMovieButton, deleteMovieButton, addShowtimeButton, deleteShowtimeButton, refreshBookingsButton;

    public AdminDashboard() {
        setTitle("Admin Dashboard");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null); 
        setSize(900, 700);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Manage Movies", createMoviesPanel());
        tabbedPane.addTab("Manage Showtimes", createShowtimesPanel());
        tabbedPane.addTab("View Bookings", createBookingsPanel());
        add(tabbedPane);
    }

    private JPanel createMoviesPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        String[] movieCols = {"ID", "Title", "Genre", "Duration (min)", "Poster URL"};
        DefaultTableModel moviesModel = new DefaultTableModel(movieCols, 0) {
            public boolean isCellEditable(int row, int column) { return false; } 
        };
        moviesTable = new JTable(moviesModel);
        mainPanel.add(new JScrollPane(moviesTable), BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 5, 5)); 
        formPanel.setBorder(BorderFactory.createTitledBorder("Add New Movie"));
        titleField = new JTextField();
        genreField = new JTextField();
        durationSpinner = new JSpinner(new SpinnerNumberModel(120, 60, 300, 1));
        posterUrlField = new JTextField(); 

        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("Genre:"));
        formPanel.add(genreField);
        formPanel.add(new JLabel("Duration:"));
        formPanel.add(durationSpinner);
        formPanel.add(new JLabel("Poster URL:")); 
        formPanel.add(posterUrlField);          

        addMovieButton = new JButton("Add Movie");
        formPanel.add(new JLabel()); // Spacer
        formPanel.add(addMovieButton);
        mainPanel.add(formPanel, BorderLayout.SOUTH);

        deleteMovieButton = new JButton("Delete Selected Movie");
        mainPanel.add(deleteMovieButton, BorderLayout.NORTH);
        return mainPanel;
    }

    private JPanel createShowtimesPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        String[] showtimeCols = {"Showtime ID", "Movie Title", "Show Time", "Price (Rs.)", "Total Seats", "Available Seats"};
        DefaultTableModel showtimesModel = new DefaultTableModel(showtimeCols, 0) {
            public boolean isCellEditable(int row, int column) { return false; } 
        };
        showtimesTable = new JTable(showtimesModel);
        mainPanel.add(new JScrollPane(showtimesTable), BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 5, 5)); 
        formPanel.setBorder(BorderFactory.createTitledBorder("Add New Showtime"));
        movieDropdown = new JComboBox<>();
        timeField = new JTextField("HH:MM AM/PM");
        priceSpinner = new JSpinner(new SpinnerNumberModel(200.00, 50.00, 1000.00, 10.00));
        JSpinner seatsSpinner = new JSpinner(
            new SpinnerNumberModel(DatabaseHelper.TOTAL_SEATS, DatabaseHelper.TOTAL_SEATS, DatabaseHelper.TOTAL_SEATS, 1)
        );
        seatsSpinner.setEnabled(false); 

        formPanel.add(new JLabel("Select Movie:"));
        formPanel.add(movieDropdown);
        formPanel.add(new JLabel("Show Time:"));
        formPanel.add(timeField);
        formPanel.add(new JLabel("Price (Rs.):"));
        formPanel.add(priceSpinner);
        formPanel.add(new JLabel("Total Seats:"));
        formPanel.add(seatsSpinner);
        formPanel.add(new JLabel("")); 
        formPanel.add(new JLabel("Seats fixed at " + DatabaseHelper.TOTAL_SEATS + " (6x10 grid)"));

        addShowtimeButton = new JButton("Add Showtime");
        formPanel.add(new JLabel()); 
        formPanel.add(addShowtimeButton);
        mainPanel.add(formPanel, BorderLayout.SOUTH);

        deleteShowtimeButton = new JButton("Delete Selected Showtime");
        mainPanel.add(deleteShowtimeButton, BorderLayout.NORTH);
        return mainPanel;
    }


    
    private JPanel createBookingsPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        String[] bookingCols = {"Booking ID", "Customer", "Phone", "Movie Title", "Show Time", "Tickets", "Total Price (Rs.)", "Booked At"};
        
        DefaultTableModel bookingsModel = new DefaultTableModel(bookingCols, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        bookingsTable = new JTable(bookingsModel); 
        mainPanel.add(new JScrollPane(bookingsTable), BorderLayout.CENTER);

        refreshBookingsButton = new JButton("Refresh Bookings");
        mainPanel.add(refreshBookingsButton, BorderLayout.NORTH);

        return mainPanel;
    }
    
    public void addAddMovieListener(ActionListener listener) {
        addMovieButton.addActionListener(listener);
    }
    
    public void addDeleteMovieListener(ActionListener listener) {
        deleteMovieButton.addActionListener(listener);
    }
    
    public void addAddShowtimeListener(ActionListener listener) {
        addShowtimeButton.addActionListener(listener);
    }
    
    public void addDeleteShowtimeListener(ActionListener listener) {
        deleteShowtimeButton.addActionListener(listener);
    }
    
    public void addRefreshBookingsListener(ActionListener listener) {
        refreshBookingsButton.addActionListener(listener);
    }
    
    public String getMovieTitle() { return titleField.getText(); }
    public String getMovieGenre() { return genreField.getText(); }
    public int getMovieDuration() { return (Integer) durationSpinner.getValue(); }
    public String getPosterUrl() { return posterUrlField.getText(); }

    public String getSelectedMovieFromDropdown() { return (String) movieDropdown.getSelectedItem(); }
    public String getShowtimeText() { return timeField.getText(); }
    public double getShowtimePrice() { return (Double) priceSpinner.getValue(); }
    
    public int getSelectedMovieIdFromTable() {
        int selectedRow = moviesTable.getSelectedRow();
        if (selectedRow != -1) {
            return (Integer) moviesTable.getValueAt(selectedRow, 0);
        }
        return -1;
    }
    
    public int getSelectedShowtimeIdFromTable() {
        int selectedRow = showtimesTable.getSelectedRow();
        if (selectedRow != -1) {
            return (Integer) showtimesTable.getValueAt(selectedRow, 0);
        }
        return -1;
    }

    public void setMoviesTable(DefaultTableModel model) {
        moviesTable.setModel(model);
    }
    
    public void setShowtimesTable(DefaultTableModel model) {
        showtimesTable.setModel(model);
    }
    
    public void setBookingsTable(DefaultTableModel model) {
        bookingsTable.setModel(model);
    }
    
    public void setMovieDropdown(DefaultComboBoxModel<String> model) {
        movieDropdown.setModel(model);
    }
    
    public void clearMovieForm() {
        titleField.setText("");
        genreField.setText("");
        posterUrlField.setText("");
        durationSpinner.setValue(120);
    }
    
    public void showMessageDialog(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }
    
    public int showConfirmDialog(String message, String title) {
        return JOptionPane.showConfirmDialog(this, message, title, JOptionPane.YES_NO_OPTION);
    }
}