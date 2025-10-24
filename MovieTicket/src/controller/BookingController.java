package controller;

import model.DatabaseHelper;
import view.AdminDashboard;
import view.MovieTicketBooking;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import java.awt.GridLayout; 
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;



public class BookingController {

    private MovieTicketBooking view;
    private DatabaseHelper model;
    
    private Map<String, Integer> currentShowtimeMap; 
    private AdminDashboard adminView;
    private AdminController adminController; 

    public BookingController(MovieTicketBooking view, DatabaseHelper model) {
        this.view = view;
        this.model = model;
        this.attachListeners();
        this.loadInitialData();
    }

    private void attachListeners() {
        view.addShowtimeSelectionListener(new ShowtimeSelectionListener());
        view.addSeatGridListener(e -> updatePriceLabel()); 
        view.addBookTicketsListener(new BookTicketsListener());
        view.addAdminLoginListener(new AdminLoginListener());
    }
    
    private void attachMovieCardListeners() {
        view.addMovieSelectionListener(new MovieSelectionListener());
    }

    private void loadInitialData() {
        refreshMainViewMovies(); 
    }
    
    public void refreshMainViewMovies() {
        Map<String, String> movieData = model.getAllMoviesAndPosters();
        view.refreshMoviesPanel(movieData);
        attachMovieCardListeners(); 
        
        if (!movieData.isEmpty()) {
            String firstMovieTitle = movieData.keySet().iterator().next();
            loadShowtimes(firstMovieTitle);
        }
    }



    class MovieSelectionListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            JPanel clickedPanel = (JPanel) e.getSource();
            String movieTitle = clickedPanel.getName();
            view.selectMovie(clickedPanel, movieTitle);
            loadShowtimes(movieTitle);
        }
    }

    class ShowtimeSelectionListener implements ListSelectionListener {
        @Override
        public void valueChanged(ListSelectionEvent e) {
            if (!e.getValueIsAdjusting()) {
                loadSeatMap();
            }
        }
    }

    
  
    class BookTicketsListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String selectedShowtime = view.getSelectedShowtime();
            String customerName = view.getCustomerName();
            String customerPhone = view.getCustomerPhone(); // <-- ADDED
            List<String> selectedSeats = view.getSelectedSeats();
            String movieName = view.getSelectedMovieName();

            if (selectedShowtime == null) {
                view.showMessageDialog("Please select a showtime.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (customerName.trim().isEmpty()) {
                view.showMessageDialog("Please enter your name.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (customerPhone.trim().isEmpty()) {
                view.showMessageDialog("Please enter your phone number.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!customerPhone.matches("\\d{10}")) {
                 view.showMessageDialog("Please enter a valid 10-digit phone number.", "Error", JOptionPane.ERROR_MESSAGE);
                 return;
            }
            
            if (selectedSeats.isEmpty()) {
                view.showMessageDialog("Please select at least one seat.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                int showtimeId = currentShowtimeMap.get(selectedShowtime); 
                Double totalPrice = model.bookTickets(showtimeId, customerName, customerPhone, selectedSeats);

                if (totalPrice != null) {
                    String successMessage = "Booking successful!\n" +
                            "Name: " + customerName + "\n" +
                            "Phone: " + customerPhone + "\n" + 
                            "Movie: " + movieName + "\n" +
                            "Seats: " + String.join(", ", selectedSeats) + "\n" +
                            String.format("Total Price: Rs. %.2f", totalPrice) + "\n" +
                            "Enjoy the show!";
                    view.setBookingStatus(successMessage);
                    view.clearCustomerFields();
                    
                 
                    loadShowtimes(movieName); 
                    loadSeatMap(); 
                } else {
                    view.setBookingStatus("Booking failed. The selected seats may have just been taken.");
                    loadSeatMap(); 
                }
            } catch (Exception ex) {
                view.showMessageDialog("An error occurred. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    class AdminLoginListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            JPanel loginPanel = new JPanel(new GridLayout(2, 2, 5, 5));
            JTextField usernameField = new JTextField();
            JPasswordField passwordField = new JPasswordField();
            loginPanel.add(new JLabel("Username:"));
            loginPanel.add(usernameField);
            loginPanel.add(new JLabel("Password:"));
            loginPanel.add(passwordField);

            int result = view.showAdminLoginDialog(loginPanel, "Admin Login");

            if (result == JOptionPane.OK_OPTION) {
                String username = usernameField.getText();
                String password = new String(passwordField.getPassword());

                if (username.equals("admin") && password.equals("admin123")) {
                    if (adminView == null || !adminView.isDisplayable()) {
                        adminView = new AdminDashboard();
                        adminController = new AdminController(adminView, model, BookingController.this);
                        adminView.setVisible(true);
                    } else {
                        adminView.toFront();
                    }
                } else {
                    view.showMessageDialog("Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void loadShowtimes(String movieTitle) {
        int movieId = model.getMovieId(movieTitle);
        if (movieId != -1) {
            currentShowtimeMap = model.getShowtimesForMovie(movieId);
            view.setShowtimeList(new Vector<>(currentShowtimeMap.keySet()));
        } else {
            currentShowtimeMap = null;
            view.setShowtimeList(new Vector<>()); 
        }
        view.clearSeatMap();
    }
    
    private void loadSeatMap() {
        String selectedShowtime = view.getSelectedShowtime();
        if (selectedShowtime == null || currentShowtimeMap == null) {
            view.clearSeatMap();
            return;
        }

        int showtimeId = currentShowtimeMap.get(selectedShowtime);
        double ticketPrice = model.getPriceForShowtime(showtimeId);
        Map<String, Boolean> seatStatus = model.getSeatMapForShowtime(showtimeId);
        
        view.updateSeatMap(seatStatus, ticketPrice);
        updatePriceLabel();
    }
    
    private void updatePriceLabel() {
        int selectedCount = view.getSelectedSeats().size();
        double price = view.getCurrentTicketPrice();
        view.setTotalPrice(selectedCount * price);
    }
}