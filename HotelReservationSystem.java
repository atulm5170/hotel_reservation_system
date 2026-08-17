package JdbcProjects.HotelReservationSystem;

import java.sql.*;
import java.util.Scanner;


public class HotelReservationSystem {

    private static final String url = "jdbc:mysql://localhost:3306/hotel_db";
    private static final String username = "root";
    private static final String password = "atul@1234";


    public static void main(String[] args) throws ClassNotFoundException, SQLException{

        try{
            Class.forName("com.mysql.cj.jdbc.Driver");

        }catch(ClassNotFoundException e){
            System.out.println(e.getMessage());
        }

        try{
            Connection con = DriverManager.getConnection(url, username, password);

            while(true){
                System.out.println();
                System.out.println("==============Welecome To Hotel Management System============");

                Scanner sc = new Scanner(System.in);

                System.out.println("1. Reserve a Room");
                System.out.println("2. View Reservations");
                System.out.println("3. Get Room Number");
                System.out.println("4. Update Reservations");
                System.out.println("5. Delete Reservations");
                System.out.println("0. Exit");

                System.out.println("Choose Any One Option");
                int choice = sc.nextInt();

                switch(choice){
                    case 1:
                        reserveRoom(con, sc);
                        break;
                    case 2:
                        viewReservations(con);
                        break;
                    case 3:
                        getRoomNumber(con, sc);
                        break;
                    case 4:
                        updateReservation(con, sc);
                        break;
                    case 5:
                        deleteReservation(con, sc);
                        break;
                    case 0:
                        exit();
                        sc.close();
                        return;
                    default:
                        System.out.println("Invalid Choice. try Again!");
                }
            }

        }catch(SQLException e){
            System.out.println(e.getMessage());
        }catch(InterruptedException e){
            throw new RuntimeException(e);
        }
    }


    private static void reserveRoom(Connection con, Scanner sc){
        try{
            String insertQuery = "INSERT INTO reservations (guest_name, room_number, contact_number) values (?, ?, ?)";

            System.out.println("Enter Guest Name:");
            String guestName= sc.next();
            sc.nextLine();

            System.out.println("Enter Room Number:");
            int roomNumber = sc.nextInt();

            System.out.println("Enter Contact Number:");
            String contactNumber = sc.next();



            try(PreparedStatement pst = con.prepareStatement(insertQuery)){

                pst.setString(1, guestName);
                pst.setInt(2, roomNumber);
                pst.setString(3, contactNumber);

                int rowsAffected = pst.executeUpdate();
                if(rowsAffected>0){
                    System.out.println("Reservation Sucessfully");
                }else{
                    System.out.println("Reservation failed");
                }
            }

        }catch(SQLException e){
            System.out.println(e.getMessage());
        }
    }

    private static void viewReservations(Connection con) throws SQLException{
        String readQuery = "SELECT * FROM reservations;";

        try(Statement st  = con.createStatement();
        ResultSet rs  = st.executeQuery(readQuery)){

            while(rs.next()){
                int reservationId = rs.getInt("reservation_id");
                String guestName = rs.getString("guest_name");
                int roomNumber = rs.getInt("room_number");
                String contactNumber = rs.getString("contact_number");
                String reservationDate = rs.getTimestamp("reservation_date").toString();

                System.out.println();
                System.out.println("======================Reservation Details===================");
                System.out.println("Reservation Id: " + reservationId);
                System.out.println("Guest Name: " + guestName);
                System.out.println("Room Number: " + roomNumber);
                System.out.println("Contact Number: " + contactNumber);
                System.out.println("Reservation date: " + reservationDate);
                System.out.println();
            }
        }
    }

    private static void getRoomNumber(Connection con, Scanner sc){
        try{
            String sqlQuery = "SELECT room_number FROM reservations " +
                    "WHERE reservation_id = ? AND guest_name = ?;";

            System.out.println("Enter Reservation Id:");
            int reservationId = sc.nextInt();

            System.out.println("Enter Guest Name");
            String guestName = sc.next();

            try(PreparedStatement pst = con.prepareStatement(sqlQuery)) {

                pst.setInt(1, reservationId);
                pst.setString(2, guestName);

                ResultSet rs = pst.executeQuery();
                if (rs.next()) {
                    int roomNumber = rs.getInt("room_number");
                    System.out.println("Room Number for Reservation ID: " + reservationId + "and Guest " + guestName + " is " + roomNumber);
                } else {
                    System.out.println("Reservation Not Found For The Given Id and Guest name");
                }
            }

        }catch(SQLException e){
            System.out.println(e.getMessage());
        }
    }

    private static void updateReservation(Connection con, Scanner sc){
        try{
            String sqlQuery = "UPDATE reservations SET guest_name = ?, " +
                    "room_number = ?, contact_number = ? WHERE reservation_id = ?;";

            System.out.println("Enter Reservation Id To Update");
            int reservationId = sc.nextInt();
            sc.nextLine();

            if(!reservationExists(con, reservationId)){
                System.out.println("Reservation Not Found For The Given Id");
                return;
            }

            System.out.println("Enter New Guest Name");
            String newGuestName = sc.nextLine();

            System.out.println("Enter New Room Number");
            int newRoomNumber = sc.nextInt();

            System.out.println("Enter New Contact Number");
            String newContactNumber = sc.next();

            try(PreparedStatement pst = con.prepareStatement(sqlQuery)) {

                pst.setString(1, newGuestName);
                pst.setInt(2, newRoomNumber);
                pst.setString(3, newContactNumber);
                pst.setInt(4, reservationId);

                int rowsAffected = pst.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("Reservation Updation Sucessfully");
                } else {
                    System.out.println("Reservation Updation Failed!");
                }
            }
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }
    }

    private static void deleteReservation(Connection con, Scanner sc){
        try{
            String sqlQuery= "DELETE FROM reservations WHERE reservation_id = ?;";

            System.out.println("Enter Reservation Id to Delete");
            int reservationId = sc.nextInt();

            if(!reservationExists(con, reservationId)){
                System.out.println("Reservation Not found For The given id");
                return;
            }

            try(PreparedStatement pst = con.prepareStatement(sqlQuery)) {
                pst.setInt(1, reservationId);

                int rowsAffected = pst.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("Reservation Deleted Sucessfully");
                } else {
                    System.out.println("Reservation deletion Failed");
                }
            }
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }
    }

    private static boolean reservationExists(Connection con, int reservationId){
        try{
            String sqlQuery = "SELECT reservation_id FROM reservations WHERE reservation_id = ?";

            try(PreparedStatement pst = con.prepareStatement(sqlQuery)) {

                pst.setInt(1, reservationId);

                ResultSet rs = pst.executeQuery();
                return rs.next();
            }
        }catch(SQLException e){
            e.printStackTrace();
            return false;

        }
    }

    public static void exit()throws InterruptedException{
        System.out.println("Exiting System");
        int i=5;
        while(i!=0){
            System.out.print(".");
            Thread.sleep(450);
            i--;
        }
        System.out.println();
        System.out.println("ThankYou For Using Hotel Reservation System");
    }

}
