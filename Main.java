package com.example;

import java.util.List;
import java.util.ArrayList;

import javafx.application.Application;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.chart.*;
import javafx.stage.Stage;

public class Main extends Application {

    private Simulation simulation = new Simulation(20);
    private int currentDay = 0;

    private Integer lockdownOffInfections = null;
    private Integer lockdownOnInfections = null;

    private BorderPane root;
    private Canvas networkCanvas;

    private Label dayLabel;
    private Label totalValue;
    private Label infectedValue;
    private Label healthyValue;
    private Label infectionRateValue;
    private TextArea reportArea;

    private Label lockdownOffResult;
    private Label lockdownOnResult;

    private CheckBox lockdownCheck;
    private Slider lockdownSlider;
    private Label lockdownStrengthLabel;

    private TextArea logArea;
    private TextArea tracingArea;

    private ComboBox<Integer> personSelector;

    private LineChart<String, Number> infectionChart;
    private XYChart.Series<String, Number> infectionSeries;

    private Timeline autoTimeline;

    private boolean started = false;
    private boolean lockdownEnabled = false;
    private double lockdownPercent = 50;

    private List<Integer> infectionHistory = new ArrayList<>();
    private StringBuilder activityHistory = new StringBuilder();

    // SIDEBAR NAVIGATION
    private Button dashboardNavButton;
    private Button simulationNavButton;
    private Button tracingNavButton;
    private Button analyticsNavButton;
    private Button policyNavButton;

    private Button activeNavButton;

    private List<Button> navigationButtons = new ArrayList<>();

    @Override
    public void start(Stage stage) {

        addInitialContacts();

        infectionHistory.add(0);

        addLog("Pandemic Spread Simulator initialized.");
        addLog("Population of 20 people created.");
        addLog("Initial interaction network generated.");
        addLog("System ready. Waiting for simulation.");

        root = new BorderPane();
        root.setStyle("-fx-background-color: #17243A;");

        root.setLeft(createSidebar());

        Node dashboard = createDashboard();

        createLiveSimulation();
        createContactTracing();
        createAnalytics();
        createPolicyComparison();

        showScreen(dashboard, dashboardNavButton);

        Scene mainScene = new Scene(root, 1200, 780);

        // SPLASH SCREEN

        Label title = new Label("PANDEMIC");
        title.setStyle(
            "-fx-text-fill: #35C98B;" +
            "-fx-font-size: 38px;" +
            "-fx-font-weight: bold;"
        );

        Label subtitle = new Label("SPREAD SIMULATOR");
        subtitle.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 27px;" +
            "-fx-font-weight: bold;"
        );

        Label description = new Label(
            "PANDEMIC MONITORING & ANALYSIS SYSTEM"
        );

        description.setStyle(
            "-fx-text-fill: #AAB8CC;" +
            "-fx-font-size: 12px;" +
            "-fx-letter-spacing: 2px;"
        );

        ProgressIndicator loading = new ProgressIndicator();
        loading.setPrefSize(42, 42);
        loading.setStyle("-fx-progress-color: #35C98B;");

        Label loadingText = new Label("INITIALIZING SIMULATION...");
        loadingText.setStyle(
            "-fx-text-fill: #35C98B;" +
            "-fx-font-size: 11px;"
        );

        VBox splashContent = new VBox(
            12, title, subtitle, description, loading, loadingText
        );

        splashContent.setAlignment(Pos.CENTER);
        splashContent.setPadding(new Insets(45));

        splashContent.setStyle(
            "-fx-background-color: rgba(20, 43, 65, 0.88);" +
            "-fx-background-radius: 22;" +
            "-fx-border-color: rgba(53, 201, 139, 0.5);" +
            "-fx-border-radius: 22;" +
            "-fx-border-width: 1.5;"
        );

        Circle circle1 = new Circle(190, Color.web("#35C98B", 0.07));
        Circle circle2 = new Circle(120, Color.web("#38BDF8", 0.09));
        Circle circle3 = new Circle(65, Color.web("#35C98B", 0.10));

        StackPane splash = new StackPane(
            circle1, circle2, circle3, splashContent
        );

        StackPane.setAlignment(circle1, Pos.TOP_LEFT);
        StackPane.setMargin(circle1, new Insets(50));

        StackPane.setAlignment(circle2, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(circle2, new Insets(40));

        StackPane.setAlignment(circle3, Pos.TOP_RIGHT);
        StackPane.setMargin(circle3, new Insets(100));

        splash.setStyle(
            "-fx-background-color: linear-gradient(" +
            "to bottom right, #0B172A, #123B55, #101C2D);"
        );

        Scene splashScene = new Scene(splash, 1200, 780);

        stage.setTitle("Pandemic Spread Simulator");
        stage.setMinWidth(950);
        stage.setMinHeight(650);
        stage.setScene(splashScene);
        stage.show();

        updateStatistics();
        drawNetwork();

        PauseTransition delay = new PauseTransition(Duration.seconds(2.5));
        delay.setOnFinished(e -> stage.setScene(mainScene));
        delay.play();
    }

    // SIDEBAR

    private VBox createSidebar() {

        Label logo = new Label("PANDEMIC\nSIMULATOR");

        logo.setStyle(
            "-fx-text-fill: #35C98B;" +
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;"
        );

        Label menuTitle = new Label("MAIN MENU");

        menuTitle.setStyle(
            "-fx-text-fill: #8295AD;" +
            "-fx-font-size: 11px;"
        );

        dashboardNavButton = navButton("HOME");
        simulationNavButton = navButton("LIVE SIMULATION");
        tracingNavButton = navButton("CONTACT TRACING");
        analyticsNavButton = navButton("ANALYTICS");
        policyNavButton = navButton("POLICY COMPARISON");

        navigationButtons.clear();

        navigationButtons.add(dashboardNavButton);
        navigationButtons.add(simulationNavButton);
        navigationButtons.add(tracingNavButton);
        navigationButtons.add(analyticsNavButton);
        navigationButtons.add(policyNavButton);

        dashboardNavButton.setOnAction(e ->
            showScreen(createDashboard(), dashboardNavButton)
        );

        simulationNavButton.setOnAction(e ->
            showScreen(createLiveSimulation(), simulationNavButton)
        );

        tracingNavButton.setOnAction(e ->
            showScreen(createContactTracing(), tracingNavButton)
        );

        analyticsNavButton.setOnAction(e ->
            showScreen(createAnalytics(), analyticsNavButton)
        );

        policyNavButton.setOnAction(e ->
            showScreen(createPolicyComparison(), policyNavButton)
        );

        VBox menu = new VBox(
            12, menuTitle, dashboardNavButton, simulationNavButton,
            tracingNavButton, analyticsNavButton, policyNavButton
        );

        VBox sidebar = new VBox(30, logo, menu);

        sidebar.setPadding(new Insets(30, 18, 25, 18));
        sidebar.setPrefWidth(230);
        sidebar.setStyle("-fx-background-color: #101C2D;");

        return sidebar;
    }

    private Button navButton(String text) {

        Button button = new Button(text);

        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);

        button.setStyle(
            "-fx-background-color: #1D3048;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 14;" +
            "-fx-background-radius: 8;"
        );

        return button;
    }

    private void showScreen(Node screen, Button selectedButton) {

        root.setCenter(screen);
        setActiveNavigation(selectedButton);
    }

    private void setActiveNavigation(Button selectedButton) {

        activeNavButton = selectedButton;

        for (Button button : navigationButtons) {

            if (button == activeNavButton) {

                button.setStyle(
                    "-fx-background-color: #294B63;" +
                    "-fx-text-fill: #35C98B;" +
                    "-fx-font-size: 12px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 14;" +
                    "-fx-background-radius: 8;" +
                    "-fx-border-color: transparent transparent transparent #35C98B;" +
                    "-fx-border-width: 0 0 0 4;"
                );

            } else {

                button.setStyle(
                    "-fx-background-color: #1D3048;" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 12px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 14;" +
                    "-fx-background-radius: 8;" +
                    "-fx-border-color: transparent;" +
                    "-fx-border-width: 0;"
                );
            }
        }
    }

    // COMMON DESIGN

    private VBox createScreen(String heading, String subtitle) {

        Label title = new Label(heading);

        title.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 25px;" +
            "-fx-font-weight: bold;"
        );

        Label description = new Label(subtitle);

        description.setStyle(
            "-fx-text-fill: #AAB8CC;" +
            "-fx-font-size: 13px;"
        );

        VBox header = new VBox(7, title, description);
        VBox screen = new VBox(25, header);

        screen.setPadding(new Insets(30));
        screen.setStyle("-fx-background-color: #17243A;");

        return screen;
    }

    private ScrollPane makeScrollable(VBox screen) {

        ScrollPane scroll = new ScrollPane(screen);

        scroll.setFitToWidth(true);
        scroll.setFitToHeight(false);
        scroll.setPannable(true);

        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        scroll.setStyle(
            "-fx-background: #17243A;" +
            "-fx-background-color: #17243A;"
        );

        return scroll;
    }

    private VBox createCard(String heading, Label value) {

        Label title = new Label(heading);

        title.setStyle(
            "-fx-text-fill: #AAB8CC;" +
            "-fx-font-size: 12px;"
        );

        value.setStyle(
            "-fx-text-fill: #35C98B;" +
            "-fx-font-size: 27px;" +
            "-fx-font-weight: bold;"
        );

        VBox card = new VBox(12, title, value);

        card.setPadding(new Insets(18));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefWidth(200);
        card.setMinWidth(150);
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);

        card.setStyle(
            "-fx-background-color: #263750;" +
            "-fx-background-radius: 12;"
        );

        return card;
    }

    private VBox panel(String heading, Node content) {

        Label title = new Label(heading);

        title.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 17px;" +
            "-fx-font-weight: bold;"
        );

        VBox box = new VBox(15, title, content);

        box.setPadding(new Insets(20));
        box.setStyle(
            "-fx-background-color: #263750;" +
            "-fx-background-radius: 12;"
        );

        return box;
    }

    private String buttonStyle() {

        return
            "-fx-background-color: #2878D0;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 18;" +
            "-fx-background-radius: 8;";
    }

    private Label whiteLabel(String text) {

        Label label = new Label(text);

        label.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;"
        );

        return label;
    }

    // SCREEN 1: DASHBOARD

    private Node createDashboard() {

        VBox screen = createScreen(
            "OVERVIEW DASHBOARD",
            "Monitor the current pandemic situation"
        );

        totalValue = new Label("20");
        infectedValue = new Label("0");
        healthyValue = new Label("20");
        infectionRateValue = new Label("0%");

        HBox cards = new HBox(
            12,
            createCard("TOTAL PEOPLE", totalValue),
            createCard("INFECTED", infectedValue),
            createCard("HEALTHY", healthyValue),
            createCard("INFECTION RATE", infectionRateValue)
        );

        cards.setAlignment(Pos.CENTER_LEFT);

        dayLabel = whiteLabel("SIMULATION DAY: " + currentDay);

        Label status = whiteLabel(
            "Outbreak monitoring system is ready."
        );

        Button openSimulation = new Button("OPEN LIVE SIMULATION");
        openSimulation.setStyle(buttonStyle());

        openSimulation.setOnAction(e ->
            showScreen(createLiveSimulation(), simulationNavButton)
        );

        VBox overview = panel(
            "SIMULATION STATUS",
            new VBox(15, dayLabel, status, openSimulation)
        );

        Label info = whiteLabel(
            "Use the sidebar to access simulation tools, " +
            "contact tracing and policy analysis."
        );

        VBox infoPanel = panel("QUICK INFORMATION", info);

        screen.getChildren().addAll(cards, overview, infoPanel);

        updateStatistics();

        return makeScrollable(screen);
    }

    // SCREEN 2: LIVE SIMULATION

    private Node createLiveSimulation() {

        VBox screen = createScreen(
            "LIVE SIMULATION",
            "Watch people interactions and infection spread"
        );

        networkCanvas = new Canvas(850, 470);
        drawNetwork();

        VBox networkPanel = panel(
            "PEOPLE INTERACTION NETWORK",
            networkCanvas
        );

        Button startButton = new Button("START SIMULATION");
        Button pauseButton = new Button("PAUSE");
        Button nextButton = new Button("NEXT DAY");
        Button resetButton = new Button("RESET");
        Button autoButton = new Button("AUTO RUN");

        startButton.setStyle(buttonStyle());
        pauseButton.setStyle(buttonStyle());
        nextButton.setStyle(buttonStyle());
        resetButton.setStyle(buttonStyle());
        autoButton.setStyle(buttonStyle());

        startButton.setOnAction(e -> startSimulation());
        pauseButton.setOnAction(e -> pauseSimulation());
        nextButton.setOnAction(e -> nextDay());
        resetButton.setOnAction(e -> resetSimulation());
        autoButton.setOnAction(e -> autoRun());

        HBox controls = new HBox(
            10, startButton, pauseButton, nextButton, autoButton, resetButton
        );

        controls.setAlignment(Pos.CENTER_LEFT);

        lockdownCheck = new CheckBox("LOCKDOWN MODE");
        lockdownCheck.setSelected(lockdownEnabled);

        lockdownCheck.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;"
        );

        lockdownSlider = new Slider(0, 100, lockdownPercent);
        lockdownSlider.setShowTickLabels(true);
        lockdownSlider.setShowTickMarks(true);
        lockdownSlider.setMajorTickUnit(25);

        lockdownStrengthLabel = whiteLabel(
            "Lockdown Strength: " + (int) lockdownPercent + "%"
        );

        lockdownCheck.setOnAction(e -> applyLockdown());

        lockdownSlider.valueProperty().addListener(
            (observable, oldValue, newValue) -> {

                lockdownStrengthLabel.setText(
                    "Lockdown Strength: " + newValue.intValue() + "%"
                );

                applyLockdown();
            }
        );

        simulation.setLockdown(
            lockdownEnabled, lockdownPercent / 100.0
        );

        VBox lockdownPanel = panel(
            "LOCKDOWN CONTROLS",
            new VBox(12, lockdownCheck, lockdownStrengthLabel, lockdownSlider)
        );

        logArea = new TextArea(activityHistory.toString());
        logArea.setEditable(false);
        logArea.setPrefRowCount(8);
        logArea.setPrefHeight(170);
        logArea.setMinHeight(150);
        logArea.setWrapText(true);

        logArea.setStyle(
            "-fx-control-inner-background: #111D30;" +
            "-fx-text-fill: white;"
        );

        VBox logPanel = panel("ACTIVITY LOG", logArea);

        screen.getChildren().addAll(
            networkPanel, controls, lockdownPanel, logPanel
        );

        return makeScrollable(screen);
    }

    // SIMULATION CONTROLS

    private void startSimulation() {

        if (started) {
            addLog("Simulation is already running.");
            return;
        }

        started = true;
        simulation.infectPerson(0);

        List<Integer> newlyInfected = simulation.spreadInfection(0);

        addLog(
            "Simulation started. Newly infected: " +
            newlyInfected.size()
        );

        updateStatistics();
        drawNetwork();
        updateChart();
    }

    private void pauseSimulation() {

        if (autoTimeline != null) {
            autoTimeline.stop();
        }

        addLog("Automatic simulation paused.");
    }

    private void autoRun() {

        if (!started) {
            startSimulation();
        }

        if (autoTimeline != null) {
            autoTimeline.stop();
        }

        autoTimeline = new Timeline(
            new KeyFrame(Duration.seconds(2), e -> nextDay())
        );

        autoTimeline.setCycleCount(Timeline.INDEFINITE);
        autoTimeline.play();

        addLog("Automatic simulation started.");
    }

    private void nextDay() {

        if (!started) {
            addLog("Please start simulation first.");
            return;
        }

        currentDay++;

        int[][] dailyContacts;

        if (currentDay % 2 == 1) {

            dailyContacts = new int[][] {
                {0, 8}, {8, 9}, {2, 10}, {3, 11}, {5, 12}
            };

        } else {

            dailyContacts = new int[][] {
                {1, 13}, {4, 14}, {6, 15}, {7, 16}, {9, 17}
            };
        }

        for (int[] contact : dailyContacts) {
            simulation.addContact(
                currentDay, contact[0], contact[1]
            );
        }

        List<Integer> newlyInfected =
            simulation.spreadInfection(currentDay);

        if (currentDay == 1) {

            int infections = newlyInfected.size();

            if (lockdownEnabled) {
                lockdownOnInfections = infections;
            } else {
                lockdownOffInfections = infections;
            }

            refreshPolicyComparison();
        }

        addLog(
            "Day " + currentDay +
            " completed. New infections: " +
            newlyInfected.size()
        );

        updateStatistics();
        drawNetwork();
        updateChart();
    }

    private void resetSimulation() {

        if (autoTimeline != null) {
            autoTimeline.stop();
        }

        simulation = new Simulation(20);
        currentDay = 0;
        started = false;

        lockdownEnabled = false;
        lockdownPercent = 50;

        addInitialContacts();

        infectionHistory.clear();
        infectionHistory.add(0);

        lockdownCheck.setSelected(false);
        lockdownSlider.setValue(50);

        simulation.setLockdown(false, 0.50);

        lockdownStrengthLabel.setText("Lockdown Strength: 50%");

        activityHistory.setLength(0);

        if (logArea != null) {
            logArea.clear();
        }

        addLog("Simulation reset successfully.");
        addLog("Population of 20 people restored.");
        addLog("Initial interaction network generated.");
        addLog("Ready for a new simulation.");

        updateStatistics();
        drawNetwork();
        updateChart();
    }

    private void applyLockdown() {

        if (simulation == null || lockdownCheck == null) {
            return;
        }

        lockdownEnabled = lockdownCheck.isSelected();
        lockdownPercent = lockdownSlider.getValue();

        simulation.setLockdown(
            lockdownEnabled, lockdownPercent / 100.0
        );

        addLog(
            lockdownEnabled
            ? "Lockdown policy enabled."
            : "Lockdown policy disabled."
        );
    }

    private void addInitialContacts() {

        simulation.addContact(0, 0, 1);
        simulation.addContact(0, 0, 2);
        simulation.addContact(0, 1, 3);
        simulation.addContact(0, 2, 4);
        simulation.addContact(0, 3, 5);
        simulation.addContact(0, 4, 6);
        simulation.addContact(0, 5, 7);
    }

    private int getInfectedCount() {

        int infected = 0;

        for (Person person : simulation.getPeople()) {
            if (person.getStatus().equals("Infected")) {
                infected++;
            }
        }

        return infected;
    }

private void updateStatistics() {

    int infected = getInfectedCount();

    int total = simulation.getPeople().size();
    int healthy = total - infected;

    double rate = total == 0 ? 0 : (infected * 100.0 / total);

    if (totalValue != null) {
        totalValue.setText(String.valueOf(total));
        infectedValue.setText(String.valueOf(infected));
        healthyValue.setText(String.valueOf(healthy));
        infectionRateValue.setText(String.format("%.1f%%", rate));
    }

    if (dayLabel != null) {
        dayLabel.setText("SIMULATION DAY: " + currentDay);
    }

    updateReport();
}

    private void addLog(String message) {

        activityHistory.append(message).append("\n");

        if (logArea != null) {
            logArea.appendText(message + "\n");
            logArea.positionCaret(logArea.getLength());
        }
    }

    // SCREEN 3: CONTACT TRACING

    private Node createContactTracing() {

        VBox screen = createScreen(
            "CONTACT TRACING",
            "Explore and identify connected people"
        );

        personSelector = new ComboBox<>();

        for (int i = 0; i < 20; i++) {
            personSelector.getItems().add(i);
        }

        personSelector.setValue(0);

        Button traceButton = new Button("TRACE CONTACTS");
        Button dfsButton = new Button("DFS EXPLORATION");
        Button testButton = new Button("SELECT FOR TESTING");

        traceButton.setStyle(buttonStyle());
        dfsButton.setStyle(buttonStyle());
        testButton.setStyle(buttonStyle());

        tracingArea = new TextArea(
            "Select a person and choose an operation.\n"
        );

        tracingArea.setEditable(false);
        tracingArea.setPrefRowCount(12);
        tracingArea.setWrapText(true);

        tracingArea.setStyle(
            "-fx-control-inner-background: #111D30;" +
            "-fx-text-fill: white;"
        );

        traceButton.setOnAction(e -> {

            int id = personSelector.getValue();

            List<Integer> traced =
                simulation.traceContacts(id, currentDay);

            tracingArea.appendText(
                "\nBFS CONTACT TRACING\n" +
                "Starting person: " + id +
                "\nPeople traced: " + traced + "\n"
            );
        });

        dfsButton.setOnAction(e -> {

            int id = personSelector.getValue();

            List<Integer> explored =
                simulation.exploreContacts(id, currentDay);

            tracingArea.appendText(
                "\nDFS EXPLORATION\n" +
                "Starting person: " + id +
                "\nPeople explored: " + explored + "\n"
            );
        });

        testButton.setOnAction(e -> {

            int id = personSelector.getValue();

            List<Integer> selected =
                simulation.testContacts(id, currentDay);

            tracingArea.appendText(
                "\nTESTING POLICY\n" +
                "Selected contacts: " + selected + "\n"
            );
        });

        HBox controls = new HBox(
            12,
            whiteLabel("Select Person:"),
            personSelector,
            traceButton,
            dfsButton,
            testButton
        );

        controls.setAlignment(Pos.CENTER_LEFT);
        controls.setPadding(new Insets(10));

        VBox resultPanel = panel("TRACING RESULTS", tracingArea);

        screen.getChildren().addAll(controls, resultPanel);

        return makeScrollable(screen);
    }

    // SCREEN 4: ANALYTICS AND REPORTS

  private Node createAnalytics() {

    VBox screen = createScreen(
        "ANALYTICS & REPORTS",
        "Track infection growth over simulation days"
    );

    CategoryAxis xAxis = new CategoryAxis();
    xAxis.setLabel("SIMULATION DAY");
    xAxis.setTickLabelFill(Color.web("#D5E0EE"));
    xAxis.setTickLabelFont(
        javafx.scene.text.Font.font(12)
    );

    NumberAxis yAxis = new NumberAxis();
    yAxis.setLabel("INFECTED PEOPLE");
    yAxis.setForceZeroInRange(true);
    yAxis.setTickUnit(2);
    yAxis.setMinorTickVisible(false);
    yAxis.setTickLabelFill(Color.web("#D5E0EE"));

    infectionChart = new LineChart<>(xAxis, yAxis);

    infectionChart.setTitle("INFECTION GROWTH OVER TIME");
    infectionChart.setAnimated(true);
    infectionChart.setCreateSymbols(true);
    infectionChart.setLegendVisible(true);
    infectionChart.setPrefHeight(430);
    infectionChart.setMinHeight(430);

    infectionChart.setHorizontalGridLinesVisible(true);
    infectionChart.setVerticalGridLinesVisible(true);
    infectionChart.setAlternativeRowFillVisible(false);
    infectionChart.setAlternativeColumnFillVisible(false);

    infectionChart.setStyle(
        "-fx-background-color: #263750;" +
        "-fx-padding: 10;"
    );

    infectionSeries = new XYChart.Series<>();
    infectionSeries.setName("Infected People");

    infectionChart.getData().add(infectionSeries);

    updateChart();

    VBox chartPanel = panel(
        "OUTBREAK STATISTICS",
        infectionChart
    );

    Label note = whiteLabel(
        "The graph updates automatically when each " +
        "simulation day is completed."
    );

    note.setWrapText(true);

    reportArea = new TextArea();
    reportArea.setEditable(false);
    reportArea.setWrapText(true);
    reportArea.setPrefRowCount(6);
    reportArea.setPrefHeight(150);
    reportArea.setMinHeight(150);

    reportArea.setStyle(
        "-fx-control-inner-background: #111D30;" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 14px;"
    );

    VBox reportContent = new VBox(
        12, note, reportArea
    );
    reportContent.setMinHeight(250);
reportArea.setPrefHeight(200);

    VBox reportPanel = panel(
        "REPORT INFORMATION",
        reportContent
    );

    updateReport();

    screen.getChildren().addAll(chartPanel, reportPanel);

    return makeScrollable(screen);
}

private void updateReport() {

    if (reportArea == null) {
        return;
    }

    int infected = getInfectedCount();

    int total = simulation.getPeople().size();
    int healthy = total - infected;

    double rate = total == 0 ? 0 : infected * 100.0 / total;

    reportArea.setText(
        "OUTBREAK REPORT\n\n" +
        "Simulation Day: " + currentDay + "\n" +
        "Total Population: " + total + "\n" +
        "Infected People: " + infected + "\n" +
        "Healthy People: " + healthy + "\n" +
        "Infection Rate: " + String.format("%.1f%%", rate)
    );
}

    private void updateChart() {

        if (infectionHistory.size() <= currentDay) {
            infectionHistory.add(0);
        }

        int infected = getInfectedCount();

        infectionHistory.set(currentDay, infected);

        if (infectionSeries == null) {
            return;
        }

        infectionSeries.getData().clear();

        for (int i = 0; i < infectionHistory.size(); i++) {

            infectionSeries.getData().add(
                new XYChart.Data<>(
                    "Day " + i,
                    infectionHistory.get(i)
                )
            );
        }
    }

    // SCREEN 5: POLICY COMPARISON

    private Node createPolicyComparison() {

        VBox screen = createScreen(
            "POLICY COMPARISON",
            "Compare lockdown effects on infection spread"
        );

        lockdownOffResult = whiteLabel("");
        lockdownOnResult = whiteLabel("");

        VBox offPanel = panel("WITHOUT LOCKDOWN", lockdownOffResult);
        VBox onPanel = panel("WITH LOCKDOWN", lockdownOnResult);

        HBox results = new HBox(20, offPanel, onPanel);

        Label instructions = whiteLabel(
            "Run the simulation with lockdown OFF, record Day 1, " +
            "then reset and run again with lockdown ON."
        );

        instructions.setWrapText(true);

        Button clearButton = new Button("CLEAR COMPARISON");
        clearButton.setStyle(buttonStyle());

        clearButton.setOnAction(e -> {

            lockdownOffInfections = null;
            lockdownOnInfections = null;

            refreshPolicyComparison();
        });

        VBox instructionPanel = panel(
            "HOW TO TEST",
            new VBox(12, instructions, clearButton)
        );

        screen.getChildren().addAll(results, instructionPanel);

        refreshPolicyComparison();

        return makeScrollable(screen);
    }

    private void refreshPolicyComparison() {

        if (lockdownOffResult != null) {

            lockdownOffResult.setText(
                lockdownOffInfections == null
                ? "Lockdown OFF: Not tested"
                : "Lockdown OFF: " + lockdownOffInfections +
                  " new infections"
            );
        }

        if (lockdownOnResult != null) {

            lockdownOnResult.setText(
                lockdownOnInfections == null
                ? "Lockdown ON: Not tested"
                : "Lockdown ON: " + lockdownOnInfections +
                  " new infections"
            );
        }
    }

    // PEOPLE NETWORK VISUALIZATION

    private void drawNetwork() {

        if (networkCanvas == null) {
            return;
        }

        GraphicsContext gc = networkCanvas.getGraphicsContext2D();

        double width = networkCanvas.getWidth();
        double height = networkCanvas.getHeight();

        gc.setFill(Color.web("#17243A"));
        gc.fillRect(0, 0, width, height);

        int count = simulation.getPeople().size();

        double[] x = new double[count];
        double[] y = new double[count];

        int columns = 5;

        for (int i = 0; i < count; i++) {

            int row = i / columns;
            int column = i % columns;

            x[i] = 90 + column * 165;
            y[i] = 65 + row * 88;
        }

        // CONTACT CONNECTIONS

        for (TemporalGraph.Interaction contact :
                simulation.getAllInteractions()) {

            int p1 = contact.getPerson1();
            int p2 = contact.getPerson2();

            if (contact.getTime() == currentDay) {
                gc.setStroke(Color.web("#38BDF8"));
                gc.setLineWidth(3);
            } else {
                gc.setStroke(Color.web("#52657A"));
                gc.setLineWidth(1.5);
            }

            gc.strokeLine(x[p1], y[p1], x[p2], y[p2]);
        }

        // PEOPLE

        for (Person person : simulation.getPeople()) {

            int id = person.getId();

            Color personColor =
                person.getStatus().equals("Infected")
                ? Color.web("#F04452")
                : Color.web("#35C98B");

            gc.setFill(personColor);

            gc.fillOval(x[id] - 9, y[id] - 22, 18, 18);

            gc.setLineWidth(5);
            gc.setStroke(personColor);

            gc.strokeLine(x[id], y[id] - 3, x[id], y[id] + 20);
            gc.strokeLine(x[id] - 13, y[id] + 5, x[id] + 13, y[id] + 5);
            gc.strokeLine(x[id], y[id] + 20, x[id] - 10, y[id] + 34);
            gc.strokeLine(x[id], y[id] + 20, x[id] + 10, y[id] + 34);

            gc.setFill(Color.WHITE);
            gc.fillText(
                "Person " + (id + 1),
                x[id] - 28,
                y[id] + 49
            );
        }

        // LEGEND

        gc.setFill(Color.web("#35C98B"));
        gc.fillOval(25, 445, 12, 12);

        gc.setFill(Color.WHITE);
        gc.fillText("Healthy", 43, 456);

        gc.setFill(Color.web("#F04452"));
        gc.fillOval(125, 445, 12, 12);

        gc.setFill(Color.WHITE);
        gc.fillText("Infected", 143, 456);
    }

    public static void main(String[] args) {
        launch(args);
    }
}