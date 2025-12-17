package model;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class BookingHistory implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final String HISTORY_FILE_PATH = "booking_history.ser"; // File path yahan define hoga

    private List<JobRequest> historyList;

    public BookingHistory() {
        // Constructor sirf list ko initialize karega. Loading ka kaam loadFromFile() karega.
        this.historyList = new ArrayList<>();
    }

    /**
     * Adds a new JobRequest record to the history and saves the entire list to file.
     * @param request The JobRequest to add.
     */
    public void addRecord(JobRequest request) {
        if (request != null) {

            this.historyList.add(request);
            saveToFile();
        }
    }

    public void loadFromFile() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(HISTORY_FILE_PATH))) {


            @SuppressWarnings("unchecked")
            List<JobRequest> loadedList = (List<JobRequest>) ois.readObject();
            this.historyList = loadedList;
            System.out.println("Booking history successfully loaded from " + HISTORY_FILE_PATH);

        } catch (FileNotFoundException e) {
            System.out.println("History file not found. Starting with a new, empty history.");
            // Agar file nahi milti to list empty hi rahegi.
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading booking history: " + e.getMessage());
        }
    }

    /**
     * Saves the current list of JobRequests to the file.
     */
    public void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(HISTORY_FILE_PATH))) {
            // Poori history list ko file mein save karte hain
            oos.writeObject(this.historyList);
            System.out.println("Booking history successfully saved to " + HISTORY_FILE_PATH);
        } catch (IOException e) {
            System.err.println("Error saving booking history: " + e.getMessage());
        }
    }


    /**
     * Returns an unmodifiable view of the history list.
     * @return List of JobRequest objects.
     */
    public List<JobRequest> getHistoryList() {
        return Collections.unmodifiableList(historyList);
    }

    public void clearHistory() {
        this.historyList.clear();
        saveToFile(); // History clear karne ke baad save karo
    }

    @Override
    public String toString() {
        return "Total Booking Records: " + historyList.size();
    }
}