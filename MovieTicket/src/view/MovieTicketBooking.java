package view;

import model.DatabaseHelper; 

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.ListSelectionListener; 
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.io.File; 
import java.io.IOException;

import javax.imageio.ImageIO;
import java.util.ArrayList; 
import java.util.List;
import java.util.Map;
import java.util.Vector;




public class MovieTicketBooking extends JFrame {

    private JList<String> showtimeList;
    private JTextField nameTextField;
    private JTextField phoneTextField; 
    private JButton bookButton;
    private JTextArea bookingStatusArea;
    private JButton adminButton;

    private JPanel selectedMoviePanel;
    private String selectedMovieName;
    private final Border defaultBorder = BorderFactory.createLineBorder(Color.GRAY, 2);
    private final Border selectedBorder = BorderFactory.createLineBorder(new Color(0, 150, 255), 4);
    
    private JPanel mainPanel;
    private JPanel moviesPanel;

    private JToggleButton[][] seatGrid;
    private final Color COLOR_AVAILABLE = new Color(76, 175, 80);
    private final Color COLOR_BOOKED = new Color(244, 67, 54);
    private final Color COLOR_SELECTED = new Color(33, 150, 243);

    private JLabel priceLabel;
    private double currentTicketPrice = 0.0;

    
    public MovieTicketBooking() {
        setTitle("Movie Ticket Booking System");
        setSize(900, 700); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        mainPanel = new JPanel(new BorderLayout(10, 10)); 
        setContentPane(mainPanel);

        JPanel centerPanel = createCenterPanel();
        JPanel bottomPanel = createBottomPanel();
        
        moviesPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        moviesPanel.setBorder(BorderFactory.createTitledBorder("Step 1: Select a Movie"));


        mainPanel.add(moviesPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
    }

    public void refreshMoviesPanel(Map<String, String> movieData) {
        moviesPanel.removeAll();
        boolean isFirst = true;

        for (Map.Entry<String, String> entry : movieData.entrySet()) {
            String movieTitle = entry.getKey();
            String posterUrl = entry.getValue();
            JPanel movieCard = createMovieCard(movieTitle, posterUrl);
            moviesPanel.add(movieCard);

            if (isFirst) {
                selectMovie(movieCard, movieTitle);
                isFirst = false;
            }
        }
        
        moviesPanel.revalidate();
        moviesPanel.repaint();
    }
    
    private JPanel createMovieCard(String movieTitle, String posterUrl) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setPreferredSize(new Dimension(160, 250));
        card.setBorder(defaultBorder);
        card.setName(movieTitle); 

        JLabel posterLabel = new JLabel();
        try {
            Image posterImage = ImageIO.read(new File(posterUrl)); 
            if (posterImage != null) {
                Image scaledImage = posterImage.getScaledInstance(150, 220, Image.SCALE_SMOOTH);
                posterLabel.setIcon(new ImageIcon(scaledImage));
            } else {
                posterLabel.setText("Image not found");
            }
        } catch (IOException e) {
            posterLabel.setText("Image loading error");
            System.err.println("Could not load image: " + posterUrl + " - " + e.getMessage());
        }
        posterLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel titleLabel = new JLabel(movieTitle, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));

        card.add(posterLabel, BorderLayout.CENTER);
        card.add(titleLabel, BorderLayout.SOUTH);
        
        return card;
    }
    
    public void selectMovie(JPanel clickedPanel, String movieTitle) {
        if (selectedMoviePanel != null) {
            selectedMoviePanel.setBorder(defaultBorder);
        }
        clickedPanel.setBorder(selectedBorder);
        selectedMoviePanel = clickedPanel;
        selectedMovieName = movieTitle;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel showtimePanel = new JPanel(new BorderLayout());
        showtimePanel.setBorder(BorderFactory.createTitledBorder("Step 2: Select a Showtime"));
        showtimeList = new JList<>();
        showtimeList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(showtimeList);
        showtimePanel.add(scrollPane, BorderLayout.CENTER);

        JPanel seatSelectionPanel = new JPanel();
        seatSelectionPanel.setLayout(new BorderLayout(5, 5)); 
        seatSelectionPanel.setBorder(BorderFactory.createTitledBorder("Step 3: Select Your Seats"));
        
        JLabel screenLabel = new JLabel("--- SCREEN ---", SwingConstants.CENTER);
        screenLabel.setFont(new Font("Arial", Font.BOLD, 16));
        seatSelectionPanel.add(screenLabel, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(DatabaseHelper.SEAT_ROWS, DatabaseHelper.SEAT_COLS, 5, 5));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        seatGrid = new JToggleButton[DatabaseHelper.SEAT_ROWS][DatabaseHelper.SEAT_COLS];
        Font seatFont = new Font("Monospaced", Font.BOLD, 12);

        for (int i = 0; i < DatabaseHelper.SEAT_ROWS; i++) {
            for (int j = 0; j < DatabaseHelper.SEAT_COLS; j++) {
                char rowChar = (char) ('A' + i);
                String seatNumber = "" + rowChar + (j + 1);
                
                seatGrid[i][j] = new JToggleButton(seatNumber);
                seatGrid[i][j].setFont(seatFont);
                seatGrid[i][j].setMargin(new Insets(2, 2, 2, 2));
                seatGrid[i][j].setEnabled(false);
                seatGrid[i][j].setOpaque(true);
                
                seatGrid[i][j].addActionListener(e -> {
                    JToggleButton btn = (JToggleButton) e.getSource();
                    if (btn.isSelected()) {
                        btn.setBackground(COLOR_SELECTED);
                    } else {
                        btn.setBackground(COLOR_AVAILABLE);
                    }
                });
                
                gridPanel.add(seatGrid[i][j]);
            }
        }
        seatSelectionPanel.add(gridPanel, BorderLayout.CENTER);

        panel.add(showtimePanel);
        panel.add(seatSelectionPanel);

        return panel;
    }


    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel buttonPanel = new JPanel(new BorderLayout(10, 10));

        // Input panel for name and phone
        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        JLabel nameLabel = new JLabel("Your Name:");
        nameTextField = new JTextField(20); 
        inputPanel.add(nameLabel);
        inputPanel.add(nameTextField);

        JLabel phoneLabel = new JLabel("Phone Number:");
        phoneTextField = new JTextField(20);
        inputPanel.add(phoneLabel);
        inputPanel.add(phoneTextField);
        
        buttonPanel.add(inputPanel, BorderLayout.NORTH);

   
        bookButton = new JButton("Book Selected Seats"); 
        bookButton.setFont(new Font("Arial", Font.BOLD, 16));

        buttonPanel.add(bookButton, BorderLayout.CENTER);

        adminButton = new JButton("Admin"); // This button is normal
        buttonPanel.add(adminButton, BorderLayout.EAST); 
        
        priceLabel = new JLabel("Total: Rs. 0.00", SwingConstants.CENTER);
        priceLabel.setFont(new Font("Arial", Font.BOLD, 16));
        buttonPanel.add(priceLabel, BorderLayout.SOUTH);

        panel.add(buttonPanel, BorderLayout.NORTH);

        bookingStatusArea = new JTextArea(5, 30);
        bookingStatusArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(bookingStatusArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Booking Status"));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

   
    public void addMovieSelectionListener(MouseAdapter listener) {
        for (Component comp : moviesPanel.getComponents()) {
            if (comp instanceof JPanel) {
                comp.addMouseListener(listener);
            }
        }
    }
    
    public void addShowtimeSelectionListener(ListSelectionListener listener) {
        showtimeList.addListSelectionListener(listener);
    }
    
    public void addSeatGridListener(ActionListener listener) {
        for (int i = 0; i < DatabaseHelper.SEAT_ROWS; i++) {
            for (int j = 0; j < DatabaseHelper.SEAT_COLS; j++) {
                seatGrid[i][j].addActionListener(listener);
            }
        }
    }

    public void addBookTicketsListener(ActionListener listener) {
        bookButton.addActionListener(listener);
    }
    
    public void addAdminLoginListener(ActionListener listener) {
        adminButton.addActionListener(listener);
    }


   
    public String getSelectedMovieName() {
        return selectedMovieName;
    }
    
    public String getSelectedShowtime() {
        return showtimeList.getSelectedValue();
    }
    
    public String getCustomerName() {
        return nameTextField.getText();
    }

    public String getCustomerPhone() {
        return phoneTextField.getText();
    }
    
    public double getCurrentTicketPrice() {
        return currentTicketPrice;
    }
    
    public List<String> getSelectedSeats() {
        List<String> selectedSeats = new ArrayList<>();
        for (int i = 0; i < DatabaseHelper.SEAT_ROWS; i++) {
            for (int j = 0; j < DatabaseHelper.SEAT_COLS; j++) {
                if (seatGrid[i][j].isSelected()) {
                    selectedSeats.add(seatGrid[i][j].getText());
                }
            }
        }
        return selectedSeats;
    }
    

   
    public void setShowtimeList(Vector<String> showtimes) {
        showtimeList.setListData(showtimes);
    }

    public void updateSeatMap(Map<String, Boolean> seatStatus, double ticketPrice) {
        this.currentTicketPrice = ticketPrice;
        
        for (int i = 0; i < DatabaseHelper.SEAT_ROWS; i++) {
            for (int j = 0; j < DatabaseHelper.SEAT_COLS; j++) {
                JToggleButton button = seatGrid[i][j];
                String seatNumber = button.getText();
                boolean isBooked = seatStatus.getOrDefault(seatNumber, true); 

                button.setEnabled(!isBooked);
                button.setSelected(false);
                button.setBackground(isBooked ? COLOR_BOOKED : COLOR_AVAILABLE);
            }
        }
    }

    public void clearSeatMap() {
        this.currentTicketPrice = 0.0;
        for (int i = 0; i < DatabaseHelper.SEAT_ROWS; i++) {
            for (int j = 0; j < DatabaseHelper.SEAT_COLS; j++) {
                seatGrid[i][j].setEnabled(false);
                seatGrid[i][j].setSelected(false);
                seatGrid[i][j].setBackground(Color.LIGHT_GRAY);
            }
        }
        setTotalPrice(0.0);
    }

    public void setTotalPrice(double total) {
        priceLabel.setText(String.format("Total: Rs. %.2f", total));
    }
    
    public void setBookingStatus(String text) {
        bookingStatusArea.setText(text);
    }
    
    public void clearCustomerFields() {
        nameTextField.setText("");
        phoneTextField.setText(""); 
    }
    
    public void showMessageDialog(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }

    public int showAdminLoginDialog(JPanel panel, String title) {
        return JOptionPane.showConfirmDialog(this,
                panel, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    }
}