package main;

import controller.BookingController;
import model.DatabaseHelper;
import view.MovieTicketBooking;

import javax.swing.*;


 
public class MainApp {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            DatabaseHelper dbHelper = new DatabaseHelper();
            DatabaseHelper.initializeDatabase(); 

            MovieTicketBooking mainView = new MovieTicketBooking();
 
            BookingController controller = new BookingController(mainView, dbHelper);

            mainView.setVisible(true);
        });
    }
}