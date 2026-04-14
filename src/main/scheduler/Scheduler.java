package scheduler;

import scheduler.db.ConnectionManager;
import scheduler.model.Caregiver;
import scheduler.model.Patient;
import scheduler.model.Vaccine;
import scheduler.util.Util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Date;

public class Scheduler {

    // objects to keep track of the currently logged-in user
    // Note: it is always true that at most one of currentCaregiver and
    // currentPatient is not null
    // since only one user can be logged-in at a time
    private static Caregiver currentCaregiver = null;
    private static Patient currentPatient = null;

    public static void main(String[] args) {
        // printing greetings text
        System.out.println();
        System.out.println("Welcome to the COVID-19 Vaccine Reservation Scheduling Application!");
        System.out.println("*** Please enter one of the following commands ***");
        System.out.println("> create_patient <username> <password>"); // TODO: implement create_patient (Part 1)
        System.out.println("> create_caregiver <username> <password>");
        System.out.println("> login_patient <username> <password>"); // TODO: implement login_patient (Part 1)
        System.out.println("> login_caregiver <username> <password>");
        System.out.println("> search_caregiver_schedule <date>"); // TODO: implement search_caregiver_schedule (Part 2)
        System.out.println("> reserve <date> <vaccine>"); // TODO: implement reserve (Part 2)
        System.out.println("> upload_availability <date>");
        System.out.println("> cancel <appointment_id>"); // TODO: implement cancel (extra credit)
        System.out.println("> add_doses <vaccine> <number>");
        System.out.println("> show_appointments"); // TODO: implement show_appointments (Part 2)
        System.out.println("> logout"); // TODO: implement logout (Part 2)
        System.out.println("> quit");
        System.out.println();

        // read input from user
        BufferedReader r = new BufferedReader(new InputStreamReader(System.in));
        while (true) {
            System.out.print("> ");
            String response = "";
            try {
                response = r.readLine();
            } catch (IOException e) {
                System.out.println("Please try again!");
            }
            // split the user input by spaces
            String[] tokens = response.split(" ");
            // check if input exists
            if (tokens.length == 0) {
                System.out.println("Please try again!");
                continue;
            }
            // determine which operation to perform
            String operation = tokens[0];
            if (operation.equals("create_patient")) {
                createPatient(tokens);
            } else if (operation.equals("create_caregiver")) {
                createCaregiver(tokens);
            } else if (operation.equals("login_patient")) {
                loginPatient(tokens);
            } else if (operation.equals("login_caregiver")) {
                loginCaregiver(tokens);
            } else if (operation.equals("search_caregiver_schedule")) {
                searchCaregiverSchedule(tokens);
            } else if (operation.equals("reserve")) {
                reserve(tokens);
            } else if (operation.equals("upload_availability")) {
                uploadAvailability(tokens);
            } else if (operation.equals("cancel")) {
                cancel(tokens);
            } else if (operation.equals("add_doses")) {
                addDoses(tokens);
            } else if (operation.equals("show_appointments")) {
                showAppointments(tokens);
            } else if (operation.equals("logout")) {
                logout(tokens);
            } else if (operation.equals("quit")) {
                System.out.println("Bye!");
                return;
            } else {
                System.out.println("Invalid operation name!");
            }
        }
    }

    private static void createPatient(String[] tokens) {
        // create_patient <username> <password>
        // check 1: the length for tokens need to be exactly 3 to include all
        // information (with the operation name)
        if (tokens.length != 3) {
            System.out.println("Create patient failed");
            return;
        }
        String username = tokens[1];
        String password = tokens[2];
        // check 2: check if the username has been taken already
        if (usernameExistsPatient(username)) {
            System.out.println("Username taken, try again");
            return;
        }

        if (password.length() < 8 || !mixUpLow(password) || !mixLetNum(password) || !containsSpecial(password)) {
            System.out.println(
                    "Create patient failed, please use a strong password (8+ char, at least one upper and one lower, at least one letter and one number, and at least one special character, from \"!\", \"@\", \"#\", \"?\")");
            return;
        }

        byte[] salt = Util.generateSalt();
        byte[] hash = Util.generateHash(password, salt);
        // create the patient
        try {
            Patient patient = new Patient.PatientBuilder(username, salt, hash).build();
            // save to patient information to our database
            patient.saveToDB();
            System.out.println("Created user " + username);
        } catch (SQLException e) {
            System.out.println("Create patient failed");
        }
    }

    private static void createCaregiver(String[] tokens) {
        // create_caregiver <username> <password>
        // check 1: the length for tokens need to be exactly 3 to include all
        // information (with the operation name)
        if (tokens.length != 3) {
            System.out.println("Failed to create user.");
            return;
        }
        String username = tokens[1];
        String password = tokens[2];
        // check 2: check if the username has been taken already
        if (usernameExistsCaregiver(username)) {
            System.out.println("Username taken, try again!");
            return;
        }

        if (password.length() < 8 || !mixUpLow(password) || !mixLetNum(password) || !containsSpecial(password)) {
            System.out.println(
                    "Create caregiver failed, please use a strong password (8+ char, at least one upper and one lower, at least one letter and one number, and at least one special character, from \"!\", \"@\", \"#\", \"?\")");
            return;
        }

        byte[] salt = Util.generateSalt();
        byte[] hash = Util.generateHash(password, salt);
        // create the caregiver
        try {
            Caregiver caregiver = new Caregiver.CaregiverBuilder(username, salt, hash).build();
            // save to caregiver information to our database
            caregiver.saveToDB();
            System.out.println("Created user " + username);
        } catch (SQLException e) {
            System.out.println("Failed to create user.");
        }
    }

    private static boolean usernameExistsCaregiver(String username) {
        ConnectionManager cm = new ConnectionManager();
        Connection con = cm.createConnection();

        String selectUsername = "SELECT * FROM Caregivers WHERE Username = ?";
        try {
            PreparedStatement statement = con.prepareStatement(selectUsername);
            statement.setString(1, username);
            ResultSet resultSet = statement.executeQuery();
            // returns false if the cursor is not before the first record or if there are no
            // rows in the ResultSet.
            return resultSet.isBeforeFirst();
        } catch (SQLException e) {
            System.out.println("Error occurred when checking username");
        } finally {
            cm.closeConnection();
        }
        return true;
    }

    private static boolean usernameExistsPatient(String username) {
        ConnectionManager cm = new ConnectionManager();
        Connection con = cm.createConnection();

        String selectUsername = "SELECT * FROM Patients WHERE Username = ?";
        try {
            PreparedStatement statement = con.prepareStatement(selectUsername);
            statement.setString(1, username);
            ResultSet resultSet = statement.executeQuery();
            // returns false if the cursor is not before the first record or if there are no
            // rows in the ResultSet.
            return resultSet.isBeforeFirst();
        } catch (SQLException e) {
            System.out.println("Error occurred when checking username");
        } finally {
            cm.closeConnection();
        }
        return true;
    }

    private static void loginPatient(String[] tokens) {
        // login_patient <username> <password>
        // check 1: if someone's already logged-in, they need to log out first
        if (currentCaregiver != null || currentPatient != null) {
            System.out.println("User already logged in, try again");
            return;
        }
        // check 2: the length for tokens need to be exactly 3 to include all
        // information (with the operation name)
        if (tokens.length != 3) {
            System.out.println("Login patient failed");
            return;
        }
        String username = tokens[1];
        String password = tokens[2];

        Patient patient = null;
        try {
            patient = new Patient.PatientGetter(username, password).get();
        } catch (SQLException e) {
            System.out.println("Login patient failed");
        }
        // check if the login was successful
        if (patient == null) {
            System.out.println("Login patient failed");
        } else {
            System.out.println("Logged in as " + username);
            currentPatient = patient;
        }
    }

    private static void loginCaregiver(String[] tokens) {
        // login_caregiver <username> <password>
        // check 1: if someone's already logged-in, they need to log out first
        if (currentCaregiver != null || currentPatient != null) {
            System.out.println("User already logged in.");
            return;
        }
        // check 2: the length for tokens need to be exactly 3 to include all
        // information (with the operation name)
        if (tokens.length != 3) {
            System.out.println("Login failed.");
            return;
        }
        String username = tokens[1];
        String password = tokens[2];

        Caregiver caregiver = null;
        try {
            caregiver = new Caregiver.CaregiverGetter(username, password).get();
        } catch (SQLException e) {
            System.out.println("Login failed.");
        }
        // check if the login was successful
        if (caregiver == null) {
            System.out.println("Login failed.");
        } else {
            System.out.println("Logged in as: " + username);
            currentCaregiver = caregiver;
        }
    }

    private static void searchCaregiverSchedule(String[] tokens) {
        if (currentCaregiver == null && currentPatient == null) {
            System.out.println("Please login first");
            return;
        }

        if (tokens.length != 2) {
            System.out.println("Please try again");
            return;
        }

        String time = tokens[1];
        if (time.length() != 10 || time.indexOf("-") != 4) {
            System.out.println("Please try again");
            return;
        }
        Date date = Date.valueOf(time);

        ConnectionManager cm = new ConnectionManager();
        Connection con = cm.createConnection();

        String selectCaregiver = "SELECT Username FROM Availabilities WHERE Time = ? ORDER BY Username";
        String selectVaccine = "SELECT Name, Doses FROM Vaccines";

        try {
            PreparedStatement statement = con.prepareStatement(selectCaregiver);
            statement.setDate(1, date);
            ResultSet resultCaregiver = statement.executeQuery();

            // Caregiver part
            System.out.println("Caregivers:");

            boolean caregiverFound = false;
            while (resultCaregiver.next()) {
                String caregiver = resultCaregiver.getString(1);
                System.out.println(caregiver);
                caregiverFound = true;
            }
            if (!caregiverFound) {
                System.out.println("No caregivers available");
            }

            // Vaccine Part
            PreparedStatement statement2 = con.prepareStatement(selectVaccine);
            ResultSet resultVaccine = statement2.executeQuery();
            System.out.println("Vaccines:");

            boolean vaccineFound = false;
            while (resultVaccine.next()) {
                String vaccine = resultVaccine.getString(1);
                int dose = resultVaccine.getInt(2);
                System.out.println(vaccine + " " + dose);
                vaccineFound = true;
            }
            if (!vaccineFound) {
                System.out.println("No vaccines available");
            }

        } catch (SQLException e) {
            System.out.println("Please try again");
        } finally {
            cm.closeConnection();
        }
    }

    private static void reserve(String[] tokens) {
        // TODO: Part 2
        if (currentCaregiver == null && currentPatient == null) {
            System.out.println("Please login first");
            return;
        }

        if (currentPatient == null) {
            System.out.println("Please login as a patient");
            return;
        }

        if (tokens.length != 3) {
            System.out.println("Please try again");
            return;
        }

        String time = tokens[1];
        if (time.length() != 10 || time.indexOf("-") != 4) {
            System.out.println("Please try again");
            return;
        }
        Date date = Date.valueOf(time);
        String vaccineName = tokens[2];

        ConnectionManager cm = new ConnectionManager();
        Connection con = cm.createConnection();

        String selectAvailability = "SELECT Username FROM Availabilities WHERE Time = ? ORDER BY USERNAME LIMIT 1";
        String deleteAvailability = "DELETE FROM Availabilities WHERE Time = ? AND Username = ?";
        String selectVaccine = "SELECT Doses FROM Vaccines WHERE Name = ?";
        String updateVaccine = "UPDATE Vaccines SET Doses = Doses - 1 WHERE Name = ?";
        String makeReserve = "INSERT INTO Reservations (Time, CaregiverName, PatientName, VaccineName) VALUES (?, ?, ?, ?)";
        String getReserve = "SELECT last_insert_rowid()";

        try {
            PreparedStatement statement = con.prepareStatement(selectAvailability);
            statement.setDate(1, date);
            ResultSet resultAvailability = statement.executeQuery();

            boolean caregiverFound = false;
            String caregiver = "";
            if (resultAvailability.next()) {
                caregiver = resultAvailability.getString(1);
                caregiverFound = true;
            }
            if (!caregiverFound) {
                System.out.println("No caregiver is available");
                return;
            }

            // Vaccine Part
            PreparedStatement statementCheckVaccine = con.prepareStatement(selectVaccine);
            statementCheckVaccine.setString(1, vaccineName);
            ResultSet resultVaccine = statementCheckVaccine.executeQuery();

            boolean vaccineFound = false;
            if (resultVaccine.next()) {
                int dose = resultVaccine.getInt(1);

                if (dose > 0) {
                    vaccineFound = true;
                    PreparedStatement deleteStatement = con.prepareStatement(deleteAvailability);
                    deleteStatement.setDate(1, date);
                    deleteStatement.setString(2, caregiver);
                    deleteStatement.executeUpdate();

                    PreparedStatement updateStatement = con.prepareStatement(updateVaccine);
                    updateStatement.setString(1, vaccineName);
                    updateStatement.executeUpdate();
                }
            }
            if (!vaccineFound) {
                System.out.println("Not enough available doses");
                return;
            }

            PreparedStatement reserveStatement = con.prepareStatement(makeReserve);
            reserveStatement.setDate(1, date);
            reserveStatement.setString(2, caregiver);
            reserveStatement.setString(3, currentPatient.getUsername());
            reserveStatement.setString(4, vaccineName);
            reserveStatement.executeUpdate();

            PreparedStatement getIDStatement = con.prepareStatement(getReserve);
            ResultSet resultIDSet = getIDStatement.executeQuery();
            int id = -1;
            if (resultIDSet.next()) {
                id = resultIDSet.getInt(1);
            }

            System.out.println("Appointment ID " + id + ", Caregiver username " + caregiver);

        } catch (SQLException e) {
            System.out.println("Please try again");
        } finally {
            cm.closeConnection();
        }
    }

    private static void uploadAvailability(String[] tokens) {
        // upload_availability <date>
        // check 1: check if the current logged-in user is a caregiver
        if (currentCaregiver == null) {
            System.out.println("Please login as a caregiver first!");
            return;
        }
        // check 2: the length for tokens need to be exactly 2 to include all
        // information (with the operation name)
        if (tokens.length != 2) {
            System.out.println("Please try again!");
            return;
        }
        String date = tokens[1];
        try {
            Date d = Date.valueOf(date);
            currentCaregiver.uploadAvailability(d);
            System.out.println("Availability uploaded!");
        } catch (IllegalArgumentException e) {
            System.out.println("Please enter a valid date!");
        } catch (SQLException e) {
            System.out.println("Error occurred when uploading availability");
        }
    }

    private static void cancel(String[] tokens) {
        // TODO: Extra credit
        if (currentCaregiver == null && currentPatient == null) {
            System.out.println("Please login first");
            return;
        }

        if (tokens.length != 2) {
            System.out.println("Please try again");
            return;
        }

        int idToCancel = Integer.parseInt(tokens[1]);

        ConnectionManager cm = new ConnectionManager();
        Connection con = cm.createConnection();

        String selectAppointment = "SELECT ID, VaccineName, Time, CaregiverName FROM Reservations WHERE ID = ?";
        String deleteReservation = "DELETE FROM Reservations WHERE ID = ?";
        String makeAvailability = "INSERT INTO Availabilities (Time, Username) VALUES (?, ?)";
        String updateVaccine = "UPDATE Vaccines SET Doses = Doses + 1 WHERE Name = ?";

        try {
            PreparedStatement statement = con.prepareStatement(selectAppointment);
            statement.setInt(1, idToCancel);
            ResultSet resultAppointment = statement.executeQuery();

            boolean appointmentFound = false;
            String vaccineName = "";
            Date date = null;
            String caregiverName = "";
            if (resultAppointment.next()) {
                vaccineName = resultAppointment.getString(2);
                date = resultAppointment.getDate(3);
                caregiverName = resultAppointment.getString(4);
                appointmentFound = true;
            }
            if (!appointmentFound) {
                System.out.println("Appointment ID " + idToCancel + " does not exist");
                return;
            }

            PreparedStatement statementDelete = con.prepareStatement(deleteReservation);
            statementDelete.setInt(1, idToCancel);
            statementDelete.executeUpdate();
            System.out.println("Appointment ID " + idToCancel + " has been successfully canceled");

            PreparedStatement statementAdd = con.prepareStatement(makeAvailability);
            statementAdd.setDate(1, date);
            statementAdd.setString(2, caregiverName);
            statementAdd.executeUpdate();

            PreparedStatement statementUpdate = con.prepareStatement(updateVaccine);
            statementUpdate.setString(1, vaccineName);
            statementUpdate.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Please try again");
        } finally {
            cm.closeConnection();
        }

    }

    private static void addDoses(String[] tokens) {
        // add_doses <vaccine> <number>
        // check 1: check if the current logged-in user is a caregiver
        if (currentCaregiver == null) {
            System.out.println("Please login as a caregiver first!");
            return;
        }
        // check 2: the length for tokens need to be exactly 3 to include all
        // information (with the operation name)
        if (tokens.length != 3) {
            System.out.println("Please try again!");
            return;
        }
        String vaccineName = tokens[1];
        int doses = Integer.parseInt(tokens[2]);
        Vaccine vaccine = null;
        try {
            vaccine = new Vaccine.VaccineGetter(vaccineName).get();
        } catch (SQLException e) {
            System.out.println("Error occurred when adding doses");
        }
        // check 3: if getter returns null, it means that we need to create the vaccine
        // and insert it into the Vaccines
        // table
        if (vaccine == null) {
            try {
                vaccine = new Vaccine.VaccineBuilder(vaccineName, doses).build();
                vaccine.saveToDB();
            } catch (SQLException e) {
                System.out.println("Error occurred when adding doses");
            }
        } else {
            // if the vaccine is not null, meaning that the vaccine already exists in our
            // table
            try {
                vaccine.increaseAvailableDoses(doses);
            } catch (SQLException e) {
                System.out.println("Error occurred when adding doses");
            }
        }
        System.out.println("Doses updated!");
    }

    private static void showAppointments(String[] tokens) {
        // TODO: Part 2
        if (currentCaregiver == null && currentPatient == null) {
            System.out.println("Please login first");
            return;
        }

        if (tokens.length > 1) {
            System.out.println("Please try again");
            return;
        }

        ConnectionManager cm = new ConnectionManager();
        Connection con = cm.createConnection();

        String selectAppointment = "";
        String currUser = "";
        if (currentCaregiver != null) {
            selectAppointment = "SELECT ID, VaccineName, Time, PatientName FROM Reservations WHERE CaregiverName = ? ORDER BY ID";
            currUser = currentCaregiver.getUsername();
        } else {
            selectAppointment = "SELECT ID, VaccineName, Time, CaregiverName FROM Reservations WHERE PatientName = ? ORDER BY ID";
            currUser = currentPatient.getUsername();
        }

        try {
            PreparedStatement statement = con.prepareStatement(selectAppointment);
            statement.setString(1, currUser);
            ResultSet resultAppointment = statement.executeQuery();

            boolean appointmentFound = false;
            while (resultAppointment.next()) {
                int id = resultAppointment.getInt(1);
                String vaccineName = resultAppointment.getString(2);
                String date = resultAppointment.getDate(3).toString();
                String name = resultAppointment.getString(4);
                System.out.println(id + " " + vaccineName + " " + date + " " + name);
                appointmentFound = true;
            }
            if (!appointmentFound) {
                System.out.println("No appointments scheduled");
                return;
            }

        } catch (SQLException e) {
            System.out.println("Please try again");
        } finally {
            cm.closeConnection();
        }
    }

    private static void logout(String[] tokens) {
        if (tokens.length > 1) {
            System.out.println("Please try again");
            return;
        }
        if (currentCaregiver == null && currentPatient == null) {
            System.out.println("Please login first");
        } else if (currentCaregiver != null ^ currentPatient != null) {
            currentCaregiver = null;
            currentPatient = null;
            System.out.println("Successfully logged out");
        } else {
            System.out.println("Please try again");
        }
    }

    private static boolean mixUpLow(String password) {
        boolean lower = false;
        boolean upper = false;

        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);

            if (Character.isLowerCase(c)) {
                lower = true;
            }

            if (Character.isUpperCase(c)) {
                upper = true;
            }

            if (lower && upper) {
                return true;
            }
        }
        return lower && upper;
    }

    private static boolean mixLetNum(String password) {
        boolean letter = false;
        boolean number = false;

        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);

            if (Character.isLetter(c)) {
                letter = true;
            }

            if (Character.isDigit(c)) {
                number = true;
            }

            if (letter && number) {
                return true;
            }
        }

        return letter && number;
    }

    private static boolean containsSpecial(String password) {
        if (password.contains("!") || password.contains("@") || password.contains("#") || password.contains("?")) {
            return true;
        }
        return false;
    }
}