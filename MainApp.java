package gui;

import exception.InvalidLocationException;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import model.*;
import util.LocationValidator;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class MainApp extends Application {

    // --- 1. DATA MODELS, FIELDS, AND CONSTANTS ---
    private Stage primaryStage;
    private final int MAX_PHONE_LENGTH = 11;
    private Client loggedInClient;

    // --- Placeholder Constant for Image Path ---
    private static final String IMAGE_PATH_PLACEHOLDER = "C:/Users/msn/Desktop/pro3.jpg";

    // --- Mock Data Setup ---
    private List<Worker> allWorkers = new ArrayList<>();
    public BookingHistory bookingHistory = new BookingHistory();


    private ImageView createBackgroundImageView(String path, int width, int height) {

        Image image = new Image("file:" + path);
        ImageView imageView = new ImageView(image);

        imageView.setPreserveRatio(false);
        imageView.setFitWidth(width);
        imageView.setFitHeight(height);

        return imageView;
    }
    // OVERLOADED METHOD (FIX FOR ERROR)
    private ImageView createBackgroundImageView(String path) {
        return createBackgroundImageView(path, 1000, 1000);
    }

    // --- 3. CONSTRUCTOR (DATA INITIALIZATION) ---
    public MainApp() {
        // Initialize Mock Workers to ensure all services are widely available
        String lahore = LocationType.LAHORE.toString();
        String karachi = LocationType.KARACHI.toString();
        String rawalpindi = LocationType.RAWALPINDI.toString();


        // --- LAHORE Workers  ---
        allWorkers.add(new Worker("Ali Jan", "03001234567", ServiceType.ELECTRICAL.toString(), lahore));
        allWorkers.add(new Worker("Imran Electric", "03417770001", ServiceType.ELECTRICAL.toString(), lahore));
        allWorkers.add(new Worker("Naeem Wireman", "03223334445", ServiceType.ELECTRICAL.toString(), lahore));

        allWorkers.add(new Worker("Ahmad Plumber", "03331112223", ServiceType.PLUMBING.toString(), lahore));
        allWorkers.add(new Worker("Tariq Pipe", "03019998887", ServiceType.PLUMBING.toString(), lahore));

        allWorkers.add(new Worker("Usman Repair", "03451122334", ServiceType.APPLIANCE_REPAIR.toString(), lahore));
        allWorkers.add(new Worker("Hameed Repair", "03002221110", ServiceType.APPLIANCE_REPAIR.toString(), lahore));

        allWorkers.add(new Worker("Hassan HVAC", "03210009998", ServiceType.COOLING_HEATING.toString(), lahore));
        allWorkers.add(new Worker("Farooq Cooler", "03451231234", ServiceType.COOLING_HEATING.toString(), lahore));

        allWorkers.add(new Worker("Riaz Painter", "03005556667", ServiceType.PAINTING.toString(), lahore));
        allWorkers.add(new Worker("Zubair Color", "03331237890", ServiceType.PAINTING.toString(), lahore));

        allWorkers.add(new Worker("Faisal Carpenter", "03334445556", ServiceType.FURNITURE.toString(), lahore));
        allWorkers.add(new Worker("Zia Helper", "03457778889", ServiceType.OTHER.toString(), lahore));

        // --- KARACHI Workers ---
        allWorkers.add(new Worker("Zahid Khan", "03339876543", ServiceType.PLUMBING.toString(), karachi));
        allWorkers.add(new Worker("Junaid Plumber", "03001010101", ServiceType.PLUMBING.toString(), karachi));
        allWorkers.add(new Worker("Iqbal Electrician", "03011234567", ServiceType.ELECTRICAL.toString(), karachi));
        allWorkers.add(new Worker("Karim Cooler", "03219876543", ServiceType.COOLING_HEATING.toString(), karachi));
        allWorkers.add(new Worker("Nadeem AC", "03450001112", ServiceType.COOLING_HEATING.toString(), karachi));
        allWorkers.add(new Worker("Shahid Appliance", "03451234567", ServiceType.APPLIANCE_REPAIR.toString(), karachi));
        allWorkers.add(new Worker("Kamran Painter", "03339998887", ServiceType.PAINTING.toString(), karachi));


        // --- RAWALPINDI Workers ---
        allWorkers.add(new Worker("Faraz Ahmed", "03215566778", ServiceType.APPLIANCE_REPAIR.toString(), rawalpindi));
        allWorkers.add(new Worker("Bilal Furniture", "03001212121", ServiceType.FURNITURE.toString(), rawalpindi));
        allWorkers.add(new Worker("Noman Electric", "03332223334", ServiceType.ELECTRICAL.toString(), rawalpindi));

        // ====================================================================
        // --- MOCK RATINGS AND ACTIVE JOBS ---
        // ====================================================================

        // Add mock ratings for demonstration
        addMockRating(allWorkers.stream().filter(w -> w.getName().equals("Ali Jan")).findFirst().get(), RatingScore.FIVE_STAR);
        addMockRating(allWorkers.stream().filter(w -> w.getName().equals("Usman Repair")).findFirst().get(), RatingScore.FOUR_STAR);

        // 1. Job for Karachi Plumber (Zahid Khan)
        Worker karachiPlumber = allWorkers.stream().filter(w -> w.getName().equals("Zahid Khan")).findFirst().orElse(null);
        if (karachiPlumber != null) {
            JobRequest pendingJobKHI = new JobRequest(
                    new Client("Test Client KHI", "03009990000", karachiPlumber.getLocation()),
                    karachiPlumber,
                    new ServiceCategory("Plumbing Request Urgent", ServiceType.PLUMBING)
            );
            pendingJobKHI.setStatus(RequestStatus.PENDING);
            bookingHistory.addRecord(pendingJobKHI);
        }

        // 2. Job for Lahore Electrician (Ali Jan)
        Worker lahoreElectrician = allWorkers.stream().filter(w -> w.getName().equals("Ali Jan")).findFirst().orElse(null);
        if (lahoreElectrician != null) {
            JobRequest pendingJobLHR = new JobRequest(
                    new Client("Mr. Lahore Client", "03332221111", lahoreElectrician.getLocation()),
                    lahoreElectrician,
                    new ServiceCategory("Wiring Fault Check", ServiceType.ELECTRICAL)
            );
            pendingJobLHR.setStatus(RequestStatus.ACCEPTED);
            bookingHistory.addRecord(pendingJobLHR);
        }

        // 3. Job for Rawalpindi Appliance Repair (Faraz Ahmed)
        Worker rwpRepair = allWorkers.stream().filter(w -> w.getName().equals("Faraz Ahmed")).findFirst().orElse(null);
        if (rwpRepair != null) {
            JobRequest pendingJobRWP = new JobRequest(
                    new Client("Pindi Resident", "03008887776", rwpRepair.getLocation()),
                    rwpRepair,
                    new ServiceCategory("Fridge Not Working", ServiceType.APPLIANCE_REPAIR)
            );
            pendingJobRWP.setStatus(RequestStatus.PENDING);
            bookingHistory.addRecord(pendingJobRWP);
        }
    }


    // --- 4. START METHOD ---
    @Override
    public void start(Stage stage) throws Exception {
        this.primaryStage = stage;
        primaryStage.setTitle("Service Booking System");
        showWelcomeScreen();
    }


    // --- 5. SCREEN NAVIGATION METHODS ---

    // ----------------------------------------------------------------------
    // --- STAGE -1: WELCOME SCREEN ---
    // ----------------------------------------------------------------------

    private void showWelcomeScreen() {
        // --- StackPane as root to allow background image ---
        StackPane root = new StackPane();

        // --- Background image ---
        ImageView backgroundImageView = createBackgroundImageView(IMAGE_PATH_PLACEHOLDER);
        backgroundImageView.fitWidthProperty().bind(root.widthProperty());
        backgroundImageView.fitHeightProperty().bind(root.heightProperty());

        // --- VBox for content ---
        VBox contentLayout = new VBox(20); // spacing between elements
        contentLayout.setPadding(new Insets(30));
        contentLayout.setAlignment(Pos.CENTER);
        contentLayout.setMaxWidth(Double.MAX_VALUE);
        StackPane.setAlignment(contentLayout, Pos.CENTER);

        // --- Title Label ---
        Label title = new Label("Welcome to Repair Hub");
        title.setWrapText(true);
        title.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 38));
        title.setTextFill(Color.WHITE);
        title.setAlignment(Pos.CENTER);
        title.setMaxWidth(600);
        DropShadow titleShadow = new DropShadow();
        titleShadow.setColor(Color.rgb(0, 0, 0, 0.8));
        titleShadow.setRadius(15);
        titleShadow.setSpread(0.5);
        titleShadow.setOffsetX(0);
        titleShadow.setOffsetY(0);
        title.setEffect(titleShadow);

        // --- Subtitle Label ---
        Label subtitle = new Label("Your Solution for Home Services");
        subtitle.setWrapText(true);
        subtitle.setFont(Font.font("System", FontWeight.SEMI_BOLD, 20));
        subtitle.setTextFill(Color.WHITE);
        subtitle.setAlignment(Pos.CENTER);
        subtitle.setMaxWidth(600);
        DropShadow subtitleShadow = new DropShadow();
        subtitleShadow.setColor(Color.rgb(0, 0, 0, 0.8));
        subtitleShadow.setRadius(10);
        subtitleShadow.setSpread(0.5);
        subtitle.setEffect(subtitleShadow);

        // --- Start Button  ---
        Button startButton = new Button("Start Booking");

        startButton.setFont(Font.font("System", FontWeight.BOLD, 20));
        startButton.setTextFill(Color.WHITE);
        startButton.setPadding(new Insets(15, 50, 15, 50));
        startButton.setBackground(new Background(new BackgroundFill(Color.YELLOWGREEN, new CornerRadii(30), Insets.EMPTY)));
        DropShadow buttonShadow = new DropShadow();
        buttonShadow.setColor(Color.rgb(0,0,0,0.5));
        buttonShadow.setRadius(10);
        buttonShadow.setOffsetX(3);
        buttonShadow.setOffsetY(3);
        startButton.setEffect(buttonShadow);

        startButton.setOnAction(e -> {
            primaryStage.setTitle("Service Booking System - Login");
            showLoginScene();
        });

        // --- Add children to VBox ---
        contentLayout.getChildren().addAll(title, subtitle, startButton);

        // --- Add background and content to root ---
        root.getChildren().addAll(backgroundImageView, contentLayout);

        // --- Scene ---
        Scene scene = new Scene(root, 650, 550);
        primaryStage.setScene(scene);
        primaryStage.sizeToScene();
        primaryStage.show();
    }

    // ----------------------------------------------------------------------
    // --- STAGE 0: LOGIN SCREEN ---
    // ----------------------------------------------------------------------

    private ComboBox<String> userTypeComboBox;
    private TextField nameField;
    private TextField phoneField;
    private TextField locationField;
    private ComboBox<ServiceType> skillComboBox;
    private Label messageLabel;

    private void showLoginScene() {
        userTypeComboBox = new ComboBox<>();
        userTypeComboBox.getItems().addAll("Client", "Worker");
        userTypeComboBox.setPromptText("Select User Type");
        userTypeComboBox.getSelectionModel().selectFirst();
        userTypeComboBox.setPrefWidth(250);

        nameField = new TextField();
        nameField.setPromptText("Enter Full Name");
        nameField.setPrefWidth(250);

        phoneField = new TextField();
        phoneField.setPromptText("Enter Phone Number (Max 11 digits)");
        setupPhoneFieldRestriction(phoneField);
        phoneField.setPrefWidth(250);

        locationField = new TextField();
        locationField.setPromptText("Enter City (e.g., Lahore, Karachi)");
        locationField.setPrefWidth(250);

        skillComboBox = new ComboBox<>();
        skillComboBox.getItems().addAll(ServiceType.values());
        skillComboBox.setPromptText("Select Skill/Profession");
        skillComboBox.setVisible(false);
        skillComboBox.setPrefWidth(250);

        Button loginButton = new Button("Login/Create Account");
        loginButton.getStyleClass().add("login-button");
        loginButton.setOnAction(e -> handleLogin());


        messageLabel = new Label("Please select user type and enter details.");
        messageLabel.setTextFill(Color.WHITE);

        VBox formLayout = new VBox(15);
        formLayout.setPadding(new Insets(30));
        // Semi-transparent background for form readability
        formLayout.setBackground(new Background(new BackgroundFill(Color.TRANSPARENT, new CornerRadii(10), Insets.EMPTY)));
        formLayout.setAlignment(Pos.CENTER);
        formLayout.setMaxWidth(800);
        formLayout.getStyleClass().add("shadow-pane");

        Label titleLabel = new Label("Service Booking System");

        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 48));

        titleLabel.setTextFill(Color.WHITE);

        formLayout.getChildren().addAll(
                titleLabel, userTypeComboBox, nameField, phoneField, locationField, skillComboBox, loginButton, messageLabel
        );

        userTypeComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean isWorker = "Worker".equals(newVal);
            skillComboBox.setVisible(isWorker);
            skillComboBox.managedProperty().bind(skillComboBox.visibleProperty());
            messageLabel.setText("");
        });

        // --- STACKPANE SETUP FOR BACKGROUND IMAGE VIEW ---
        StackPane root = new StackPane();

        // 1. Background Image View - Use a relevant image path here
        ImageView backgroundImageView = createBackgroundImageView(IMAGE_PATH_PLACEHOLDER);
        backgroundImageView.fitWidthProperty().bind(root.widthProperty());
        backgroundImageView.fitHeightProperty().bind(root.heightProperty());


        // 2. Add ImageView and then ContentLayout
        root.getChildren().addAll(backgroundImageView, formLayout);
        root.setStyle("-fx-background-color: #ECEFF1;"); // Fallback color

        Scene scene = new Scene(root, 450, 580);
        // Login Button
        Button loginnButton = new Button("Login/Create Account");
        loginnButton.setTextFill(Color.GREEN);
        loginnButton.setFont(Font.font("System", FontWeight.BOLD, 16));
        loginnButton.setPadding(new Insets(10));
        loginnButton.setBackground(new Background(
                new BackgroundFill(Color.YELLOWGREEN, new CornerRadii(5), Insets.EMPTY)
        ));

// Button click event
        loginButton.setOnAction(e -> handleLogin());

        primaryStage.setScene(scene);
        primaryStage.sizeToScene();
        primaryStage.show();
    }


    // ----------------------------------------------------------------------
    // --- STAGE 1: CLIENT DASHBOARD ---
    // ----------------------------------------------------------------------

    private void showClientDashboard(Client client) {
        VBox contentLayout = new VBox(15);
        contentLayout.setPadding(new Insets(100));
        contentLayout.setAlignment(Pos.TOP_CENTER);

        // Semi-transparent background for readability
        contentLayout.setBackground(new Background(new BackgroundFill(Color.TRANSPARENT, new CornerRadii(10), Insets.EMPTY)));

        Label title = new Label("Client Dashboard: Select Service");
        title.setFont(Font.font("System", FontWeight.BOLD, 32));
        title.setTextFill(Color.WHITE);

        ListView<ServiceType> serviceListView = new ListView<>();
        serviceListView.getItems().addAll(ServiceType.values());
        serviceListView.setPrefHeight(250);
        serviceListView.setBorder(new Border(new BorderStroke(
                Color.WHITE,
                BorderStrokeStyle.SOLID,
                new CornerRadii(4),
                new BorderWidths(4)
        )));


        Button nextButton = new Button("Next: View Workers");
        nextButton.setDisable(true);
        nextButton.setTextFill(Color.WHITE);
        nextButton.setFont(Font.font("System", FontWeight.BOLD, 16));
        nextButton.setPadding(new Insets(10, 30, 10, 30));
        nextButton.setBackground(new Background(new BackgroundFill(
                Color.YELLOWGREEN,   // Background color
                new CornerRadii(5),      // Rounded corners
                Insets.EMPTY
        )));

        serviceListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            nextButton.setDisable(newVal == null);
        });

        nextButton.setOnAction(e -> {
            ServiceType selectedType = serviceListView.getSelectionModel().getSelectedItem();
            if (selectedType != null) {
                showWorkerSelection(client, selectedType);
            }
        });

        Button logoutButton = new Button("Logout");
        logoutButton.setTextFill(Color.WHITE);
        logoutButton.setPadding(new Insets(8, 20, 8, 20));
        logoutButton.setBackground(new Background(new BackgroundFill(
                Color.RED, new CornerRadii(5),Insets.EMPTY
        )));

        logoutButton.setOnAction(e -> showLoginScene());

        contentLayout.getChildren().addAll(title, serviceListView, nextButton, new Separator(), logoutButton);

        // --- STACKPANE SETUP FOR BACKGROUND IMAGE VIEW ---
        StackPane root = new StackPane();

        // 1. Background Image View - Use a relevant image path here
        ImageView backgroundImageView = createBackgroundImageView(IMAGE_PATH_PLACEHOLDER);
        backgroundImageView.fitWidthProperty().bind(root.widthProperty());
        backgroundImageView.fitHeightProperty().bind(root.heightProperty());


        // 2. Add ImageView and then ContentLayout
        root.getChildren().addAll(backgroundImageView, contentLayout);
        root.setStyle("-fx-background-color: #E8F5E9;"); // Fallback color

        Scene scene = new Scene(root, 500, 600);
        primaryStage.setScene(scene);
        primaryStage.sizeToScene();
        primaryStage.setTitle("Client Dashboard - Select Service");
    }

    // ----------------------------------------------------------------------
    // --- STAGE 2: WORKER SELECTION ---
    // ----------------------------------------------------------------------

    private void showWorkerSelection(Client client, ServiceType category) {
        List<Worker> filteredWorkers = allWorkers.stream()
                .filter(w -> w.getLocation().equalsIgnoreCase(client.getLocation()))
                .filter(w -> w.getSkill().equalsIgnoreCase(category.toString()))
                .collect(Collectors.toList());

        VBox contentLayout = new VBox(15);
        contentLayout.setPadding(new Insets(100));
        contentLayout.setAlignment(Pos.TOP_CENTER);

        // Semi-transparent background for readability
        contentLayout.setBackground(new Background(new BackgroundFill(Color.TRANSPARENT, new CornerRadii(10), Insets.EMPTY)));

        Label title = new Label("Workers for: " + category.toString() + " (" + client.getLocation() + ")");

        title.setFont(Font.font("System", FontWeight.BOLD, 40));
        title.setTextFill(Color.WHITE);

// Add to layout
        contentLayout.getChildren().add(title);

        Button backButton = new Button("Back to Services");
        backButton.setTextFill(Color.BLACK);
        backButton.setPadding(new Insets(8, 20, 8, 20));
        backButton.setBackground(new Background(new BackgroundFill(
                Color.WHITE,new CornerRadii(5),Insets.EMPTY
        )));

        backButton.setOnAction(e -> showClientDashboard(client));

        if (filteredWorkers.isEmpty()) {
            Label noWorkers = new Label("No workers found for this service in your city.");
            noWorkers.setTextFill(Color.RED); // Deep red for error
            contentLayout.getChildren().addAll(new Separator(), noWorkers, new Separator(), backButton);
        } else {
            ListView<Worker> workerListView = new ListView<>();
            workerListView.setPrefHeight(300);
            workerListView.setBorder(new Border(new BorderStroke(
                    Color.WHITE, BorderStrokeStyle.SOLID, new CornerRadii(5), new BorderWidths(2))));


            workerListView.setCellFactory(param -> new ListCell<Worker>() {
                @Override
                protected void updateItem(Worker worker, boolean empty) {
                    super.updateItem(worker, empty);

                    if (empty || worker == null) {
                        setText(null);
                        setGraphic(null);
                        setFont(Font.getDefault()); // Reset font
                        setPadding(Insets.EMPTY);   // Reset padding
                    } else {
                        // Get average rating
                        double rating = getWorkerAverageRating(worker);
                        String ratingText = rating > 0 ? String.format("%.1f \u2B50", rating) : "No Ratings";

                        // Set custom text
                        setText("Name: " + worker.getName() +
                                " | Skill: " + worker.getSkill() +
                                " | Rating: " + ratingText);

                        // Padding (8px all around)
                        setPadding(new Insets(8));

                        // Font weight: bold if rating >= 4, normal otherwise
                        setFont(Font.font("System", rating >= 4.0 ? FontWeight.BOLD : FontWeight.NORMAL, 14));
                    }
                }

            });

            workerListView.setItems(FXCollections.observableArrayList(filteredWorkers));
            Button nextButton = new Button("Next: Book Worker");
            nextButton.setDisable(true);
            nextButton.setStyle("-fx-background-color: #FF8F00; -fx-text-fill: white; -fx-font-size: 16px; -fx-padding: 10 30; -fx-background-radius: 5;");

            workerListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                nextButton.setDisable(newVal == null);
            });

            nextButton.setOnAction(e -> {
                Worker selectedWorker = workerListView.getSelectionModel().getSelectedItem();
                if (selectedWorker != null) {
                    showBookingConfirmation(client, selectedWorker, category);
                }
            });

            contentLayout.getChildren().addAll(workerListView, nextButton, new Separator(), backButton);
        }

        // --- STACKPANE SETUP FOR BACKGROUND IMAGE VIEW ---
        StackPane root = new StackPane();

        // 1. Background Image View - Use a relevant image path here
        ImageView backgroundImageView = createBackgroundImageView(IMAGE_PATH_PLACEHOLDER);
        backgroundImageView.fitWidthProperty().bind(root.widthProperty());
        backgroundImageView.fitHeightProperty().bind(root.heightProperty());

        // 2. Add ImageView and then ContentLayout
        root.getChildren().addAll(backgroundImageView, contentLayout);
        root.setStyle("-fx-background-color: #F3E5F5;"); // Fallback color

        Scene scene = new Scene(root, 550, 650);
        primaryStage.setScene(scene);
        primaryStage.sizeToScene();
        primaryStage.setTitle("Client Dashboard - Select Worker");
    }

    // ----------------------------------------------------------------------
    // --- STAGE 3: BOOKING CONFIRMATION ---
    // ----------------------------------------------------------------------

    private void showBookingConfirmation(Client client, Worker worker, ServiceType category) {
        ServiceCategory serviceCategory = new ServiceCategory(category.toString(), category);
        JobRequest jobRequest = new JobRequest(client, worker, serviceCategory);
        jobRequest.setStatus(RequestStatus.ACCEPTED);

        VBox contentLayout = new VBox(15);
        contentLayout.setPadding(new Insets(30));
        contentLayout.setAlignment(Pos.TOP_CENTER);

        // Semi-transparent background for readability
        contentLayout.setBackground(new Background(new BackgroundFill(Color.TRANSPARENT, new CornerRadii(10), Insets.EMPTY)));

        Label title = new Label("Booking Confirmed!");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setTextFill(Color.WHITE);

        TextArea summaryArea = new TextArea();
        summaryArea.setEditable(false);
        summaryArea.setText("--- JOB DETAILS ---\n" + jobRequest.toString() + "\n\nStatus: " + jobRequest.getStatus().toString()
                + "\n\nWorker Name: " + worker.getName() + "\nWorker Phone: " + worker.getPhone()); // Added Worker details for clarity
        summaryArea.setPrefHeight(280);
        summaryArea.setBorder(new Border(new BorderStroke(
                Color.WHITE, BorderStrokeStyle.SOLID, new CornerRadii(5), new BorderWidths(2))));
        summaryArea.setFont(Font.font("System", 14));

        Button completeButton = new Button("Job Completed: Proceed to Rating");
        completeButton.setBackground(new Background(new BackgroundFill(
                Color.CYAN, new CornerRadii(5), Insets.EMPTY)));
        completeButton.setTextFill(Color.WHITE);
        completeButton.setFont(Font.font("System", FontWeight.NORMAL, 16));
        completeButton.setPadding(new Insets(10, 20, 10, 20));

        completeButton.setOnAction(e -> {
            jobRequest.setStatus(RequestStatus.COMPLETED);
            bookingHistory.addRecord(jobRequest);
            showRatingScreen(jobRequest);
        });

        Button backButton = new Button("Back to Worker Selection");
        backButton.setBackground(new Background(new BackgroundFill(
                Color.ORANGE, new CornerRadii(5), Insets.EMPTY)));
        backButton.setTextFill(Color.WHITE);

        backButton.setOnAction(e -> showWorkerSelection(client, category));

        contentLayout.getChildren().addAll(title, summaryArea, completeButton, new Separator(), backButton);

        // --- STACKPANE SETUP FOR BACKGROUND IMAGE VIEW ---
        StackPane root = new StackPane();
        ImageView backgroundImageView = createBackgroundImageView(IMAGE_PATH_PLACEHOLDER);
        backgroundImageView.fitWidthProperty().bind(root.widthProperty());
        backgroundImageView.fitHeightProperty().bind(root.heightProperty());

        // 2. Add ImageView and then ContentLayout
        root.getChildren().addAll(backgroundImageView, contentLayout);
        root.setStyle("-fx-background-color: #E0F7FA;"); // Fallback color

        Scene scene = new Scene(root, 550, 650);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Booking Confirmation");
    }
    // ----------------------------------------------------------------------
    // --- STAGE 4: RATING SCREEN ---
    // ----------------------------------------------------------------------

    private void showRatingScreen(JobRequest completedRequest) {
        VBox contentLayout = new VBox(20);
        contentLayout.setPadding(new Insets(40));
        contentLayout.setAlignment(Pos.TOP_CENTER);

        // Semi-transparent background for readability
        contentLayout.setBackground(new Background(new BackgroundFill(Color.TRANSPARENT, new CornerRadii(10), Insets.EMPTY)));

        Label title = new Label("Rate Your Worker");
        title.setFont(Font.font("System", FontWeight.BOLD, 30));
        title.setTextFill(Color.WHITE);

        Label workerLabel = new Label("Worker: " + completedRequest.getWorker().getName());
        workerLabel.setFont(Font.font("System", FontWeight.NORMAL, 22));
        workerLabel.setTextFill(Color.WHITE);

        ComboBox<RatingScore> ratingComboBox = new ComboBox<>();
        ratingComboBox.getItems().addAll(RatingScore.values());
        ratingComboBox.setPromptText("Select Star Rating");
        ratingComboBox.setPrefWidth(200);



        Button submitButton = new Button("Submit Rating & Finish");
        submitButton.setDisable(true);
        submitButton.setBackground(new Background(new BackgroundFill(
                Color.ORANGE, new CornerRadii(5), Insets.EMPTY)));
        submitButton.setTextFill(Color.WHITE);
        submitButton.setFont(Font.font("System", FontWeight.NORMAL, 18));

        ratingComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            submitButton.setDisable(newVal == null);
        });

        submitButton.setOnAction(e -> {
            RatingScore selectedRating = ratingComboBox.getValue();
            if (selectedRating != null) {
                completedRequest.setRatingScore(selectedRating);
                showFinalSummary(completedRequest);
            }
        });

        contentLayout.getChildren().addAll(title, workerLabel, ratingComboBox, submitButton);

        StackPane root = new StackPane();

        // 1. Background Image View - Use a relevant image path here
        ImageView backgroundImageView = createBackgroundImageView(IMAGE_PATH_PLACEHOLDER);
        backgroundImageView.fitWidthProperty().bind(root.widthProperty());
        backgroundImageView.fitHeightProperty().bind(root.heightProperty());

        // 2. Add ImageView and then ContentLayout
        root.getChildren().addAll(backgroundImageView, contentLayout);
        root.setStyle("-fx-background-color: #FFFDE7;"); // Fallback color

        Scene scene = new Scene(root, 480, 450);
        primaryStage.setScene(scene);
        primaryStage.sizeToScene();
        primaryStage.setTitle("Rating Submission");
    }
    // ----------------------------------------------------------------------
    // --- STAGE 5: FINAL SUMMARY ---
    // ----------------------------------------------------------------------

    private void showFinalSummary(JobRequest completedRequest) {

        // --- 1. Save Data to File ---
        saveJobToFile(completedRequest);

        VBox contentLayout = new VBox(15);
        contentLayout.setPadding(new Insets(25));
        contentLayout.setAlignment(Pos.TOP_CENTER);

        // Semi-transparent background for readability
        contentLayout.setBackground(new Background(new BackgroundFill(Color.TRANSPARENT, new CornerRadii(10), Insets.EMPTY)));

        Label title = new Label("Final Job Summary");
        title.setFont(Font.font("System", FontWeight.BOLD, 30));
        title.setTextFill(Color.WHITE);

        // --- 2. Show Success Message (Label) ---
        Label successMsg = new Label("Data has been stored successfully! (bookings.txt)");
        successMsg.setFont(Font.font("System", FontWeight.BOLD, 22));
        successMsg.setTextFill(Color.WHITE);

        TextArea summaryArea = new TextArea();
        summaryArea.setEditable(false);
        summaryArea.setText(
                "--- JOB DETAILS ---\n" +
                        completedRequest.toString() + "\n\n" +
                        "--- CLIENT DETAILS ---\n" +
                        completedRequest.getClient().toString() + "\n\n" +
                        "--- WORKER DETAILS ---\n" +
                        completedRequest.getWorker().toString() +
                        "\n\nStatus: " + completedRequest.getStatus().toString() +
                        "\n\n*** RATING GIVEN ***\n" +
                        (completedRequest.getRatingScore() != null ? completedRequest.getRatingScore().toString() : "N/A")
        );
        summaryArea.setPrefHeight(350);
        summaryArea.setStyle("-fx-border-color: #90CAF9; -fx-border-radius: 5; -fx-font-size: 13px;");

        Button newBookingButton = new Button("Start New Booking");
        newBookingButton.setBackground(new Background(new BackgroundFill(
                Color.GREEN , new CornerRadii(5), Insets.EMPTY)));

        newBookingButton.setTextFill(Color.WHITE);
        newBookingButton.setFont(Font.font("System", FontWeight.NORMAL, 15));

        newBookingButton.setOnAction(e -> showClientDashboard(completedRequest.getClient()));

        Button logoutButton = new Button("Logout");
        logoutButton.setBackground(new Background(new BackgroundFill(
                Color.RED, new CornerRadii(5), Insets.EMPTY)));
        logoutButton.setTextFill(Color.WHITE);
        logoutButton.setFont(Font.font("System", FontWeight.NORMAL, 15));

        logoutButton.setOnAction(e -> showLoginScene());

        HBox buttonBox = new HBox(15, newBookingButton, logoutButton);
        buttonBox.setAlignment(Pos.CENTER);

        contentLayout.getChildren().addAll(title, successMsg, summaryArea, new Separator(), buttonBox);

        // --- 3. Optional: Popup Alert ---
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText("Data store ho gya ha (bookings.txt)!");
        alert.show();

        // --- STACKPANE SETUP FOR BACKGROUND IMAGE VIEW ---
        StackPane root = new StackPane();

        // 1. Background Image View - Use a relevant image path here
        ImageView backgroundImageView = createBackgroundImageView(IMAGE_PATH_PLACEHOLDER);
        backgroundImageView.fitWidthProperty().bind(root.widthProperty());
        backgroundImageView.fitHeightProperty().bind(root.heightProperty());


        // 2. Add ImageView and then ContentLayout
        root.getChildren().addAll(backgroundImageView, contentLayout);
        root.setStyle("-fx-background-color: #E3F2FD;"); // Fallback color

        Scene scene = new Scene(root, 550, 700);
        primaryStage.setScene(scene);
        primaryStage.sizeToScene();
        primaryStage.setTitle("Final Summary");
    }

    // ----------------------------------------------------------------------
    // --- WORKER DASHBOARD ---
    // ----------------------------------------------------------------------

    private void showWorkerDashboard(Worker worker) {
        VBox contentLayout = new VBox(20);
        contentLayout.setAlignment(Pos.TOP_CENTER);
        contentLayout.setPadding(new Insets(30));

        // Semi-transparent background for readability
        contentLayout.setBackground(new Background(new BackgroundFill(Color.rgb(255, 255, 255, 0.85), new CornerRadii(10), Insets.EMPTY)));

        Label welcomeLabel = new Label("Welcome, " + worker.getName() + " (Worker)");
        welcomeLabel.setFont(Font.font("System", FontWeight.BOLD, 22));
        welcomeLabel.setTextFill(Color.ORANGE);

        Label citySkillLabel = new Label("Skill: " + worker.getSkill() + " | City: " + worker.getLocation());
        citySkillLabel.setFont(Font.font("System", FontWeight.NORMAL, 16));
        citySkillLabel.setTextFill(Color.GRAY);

        // --- Filter Active Jobs (PENDING ya ACCEPTED) ---
        List<JobRequest> activeJobs = bookingHistory.getHistoryList().stream()
                .filter(req -> req.getWorker().getName().equals(worker.getName()))
                .filter(req -> req.getStatus() == RequestStatus.PENDING || req.getStatus() == RequestStatus.ACCEPTED)
                .collect(Collectors.toList());

        ListView<JobRequest> activeJobsListView = new ListView<>();
        activeJobsListView.setPrefHeight(300);
        activeJobsListView.setStyle("-fx-border-color: #FFCC80; -fx-border-radius: 5;");

        if (activeJobs.isEmpty()) {
            Label noJobsLabel = new Label("Great! You currently have no active job requests.");
            noJobsLabel.setStyle("-fx-text-fill: #1B5E20; -fx-font-weight: bold; -fx-font-size: 16px;");
            activeJobsListView.setPlaceholder(noJobsLabel);
            contentLayout.getChildren().add(new Label("---"));
        } else {
            activeJobsListView.setItems(FXCollections.observableArrayList(activeJobs));
            activeJobsListView.setCellFactory(param -> new ListCell<JobRequest>() {
                @Override
                protected void updateItem(JobRequest request, boolean empty) {
                    super.updateItem(request, empty);
                    if (empty || request == null) { 
                        setText(null);
                        setStyle(null);
                    } else {
                        // Job details display
                        setText(
                                "Client Phone: " + request.getClient().getPhone() +
                                        " | Service: " + request.getServiceCategory().getName() +
                                        " | Client: " + request.getClient().getName() +
                                        " | Status: " + request.getStatus().toString()
                        );
                        // Highlight if PENDING
                        if (request.getStatus() == RequestStatus.PENDING) {
                            setStyle("-fx-background-color: #FFE0B2; -fx-padding: 8px; -fx-font-weight: bold;");
                        } else {
                            setStyle("-fx-background-color: #C8E6C9; -fx-padding: 8px;");
                        }
                    }
                }
            });

            Label jobListTitle = new Label("Your Active Job Requests (" + activeJobs.size() + ")");
            jobListTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #D84315;");
            contentLayout.getChildren().add(jobListTitle);
        }

        Button logoutButton = new Button("Logout");
        logoutButton.setStyle("-fx-background-color: #D32F2F; -fx-text-fill: white; -fx-font-size: 16px; -fx-padding: 8 20; -fx-background-radius: 5;");
        logoutButton.setOnAction(e -> showLoginScene());

        contentLayout.getChildren().addAll(welcomeLabel, citySkillLabel, new Separator(), activeJobsListView, new Separator(), logoutButton);

        // --- STACKPANE SETUP FOR BACKGROUND IMAGE VIEW ---
        StackPane root = new StackPane();

        // 1. Background Image View - Use a relevant image path here
        ImageView backgroundImageView = createBackgroundImageView(IMAGE_PATH_PLACEHOLDER);
        backgroundImageView.fitWidthProperty().bind(root.widthProperty());
        backgroundImageView.fitHeightProperty().bind(root.heightProperty());


        // 2. Add ImageView and then ContentLayout
        root.getChildren().addAll(backgroundImageView, contentLayout);
        root.setStyle("-fx-background-color: #FFF8E1;"); // Fallback color

        Scene scene = new Scene(root, 550, 700);
        primaryStage.setScene(scene);
        primaryStage.sizeToScene();
        primaryStage.setTitle("Worker Dashboard - Active Jobs");
    }


    // --- 6. UTILITY METHODS ---

    public static void main(String[] args) {
        launch(args);
    }

    private void addMockRating(Worker worker, RatingScore score) {
        JobRequest mockRequest = new JobRequest(
                new Client("Mock Client", "00000000000", worker.getLocation()),
                worker,
                new ServiceCategory("Mock Service", ServiceType.OTHER)
        );
        mockRequest.setStatus(RequestStatus.COMPLETED);
        mockRequest.setRatingScore(score);
        bookingHistory.addRecord(mockRequest);
    }

    private double getWorkerAverageRating(Worker worker) {
        List<JobRequest> historyList = bookingHistory.getHistoryList();
        long ratedJobsCount = historyList.stream()
                .filter(req -> req.getWorker().getName().equals(worker.getName()) && req.getRatingScore() != null)
                .count();

        double ratingSum = historyList.stream()
                .filter(req -> req.getWorker().getName().equals(worker.getName()) && req.getRatingScore() != null)
                .mapToInt(req -> req.getRatingScore().getScore())
                .sum();

        return ratedJobsCount > 0 ? ratingSum / ratedJobsCount : 0.0;
    }

    private void setupPhoneFieldRestriction(TextField field) {
        field.textProperty().addListener((observable, oldValue, newValue) -> {
            String cleanValue = newValue.replaceAll("[^0-9]", "");
            if (cleanValue.length() > MAX_PHONE_LENGTH) {
                cleanValue = cleanValue.substring(0, MAX_PHONE_LENGTH);
            }
            if (!newValue.equals(cleanValue)) {
                field.setText(cleanValue);
            }
        });
    }

    private void handleLogin() {
        String userType = userTypeComboBox.getValue();
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String location = locationField.getText().trim();

        if (userType == null || name.isEmpty() || phone.isEmpty() || location.isEmpty()) {
            setMessage("Error: All fields are required!", Color.RED);
            return;
        }

        if (phone.length() != MAX_PHONE_LENGTH) {
            setMessage("Error: Phone number must be exactly 11 digits.", Color.RED);
            return;
        }

        try {
            LocationType validatedLocation = LocationValidator.validate(location);

            if ("Client".equals(userType)) {
                Client newClient = new Client(name, phone, validatedLocation.toString());
                loggedInClient = newClient;
                setMessage("Client Login Successful!", Color.GREEN);
                showClientDashboard(newClient);

            } else if ("Worker".equals(userType)) {
                ServiceType skill = skillComboBox.getValue();
                if (skill == null) {
                    setMessage("Error: Please select your Skill!", Color.RED);
                    return;
                }
                Worker newWorker = new Worker(name, phone, skill.toString(), validatedLocation.toString());
                setMessage("Worker Login Successful!", Color.GREEN);
                showWorkerDashboard(newWorker);
            }
        } catch (InvalidLocationException e) {
            setMessage("Location Error: " + e.getMessage(), Color.RED);
        } catch (Exception e) {
            setMessage("An unexpected error occurred: " + e.getMessage(), Color.RED);
        }
    }

    private void setMessage(String message, Color color) {
        messageLabel.setText(message);
        messageLabel.setTextFill(color);
    }

    /**
     * Saves the completed job details to a text file.
     */
    private void saveJobToFile(JobRequest job) {
        String filename = "bookings.txt";

        // Prepare current timestamp
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
        LocalDateTime now = LocalDateTime.now();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename, true))) {
            // 'true' means append mode (purana data delete nahi hoga)

            writer.write("--------------------------------------------------");
            writer.newLine();
            writer.write("DATE: " + dtf.format(now));
            writer.newLine();
            writer.write("CLIENT: " + job.getClient().getName() + " (" + job.getClient().getPhone() + ")");
            writer.newLine();
            writer.write("WORKER: " + job.getWorker().getName() + " (" + job.getWorker().getSkill() + ")");
            writer.newLine();
            writer.write("STATUS: " + job.getStatus());
            writer.newLine();
            writer.write("RATING: " + (job.getRatingScore() != null ? job.getRatingScore().toString() : "Not Rated"));
            writer.newLine();
            writer.write("--------------------------------------------------");
            writer.newLine();

            System.out.println("Data saved to " + filename); // Console confirmation

        } catch (IOException e) {
            e.printStackTrace();
            // Show error alert if file saving fails
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("File Error");
            alert.setHeaderText("Could not save data");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }
}