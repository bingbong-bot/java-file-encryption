package com.filesecurity.ui;

import com.filesecurity.core.FileVault;
import com.filesecurity.persistence.AuditLogger;
import com.filesecurity.security.RoleBasedAccessControl;
import java.io.File;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.Map;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JavaFX main application for file encryption and security management
 */
public class MainApplication extends Application {
    private static final Logger logger = LoggerFactory.getLogger(MainApplication.class);
    private static final String USER = System.getProperty("user.name");
    private final RoleBasedAccessControl accessControl = new RoleBasedAccessControl();
    private AuditLogger auditLogger;
    private Button encryptButton;
    private Button decryptButton;

    @Override
    public void start(Stage primaryStage) {
        logger.info("Starting Java File Encryption Application");

        try {
            auditLogger = new AuditLogger(
                    Paths.get(System.getProperty("user.home"), ".file-security-audit.db").toString());
        } catch (SQLException e) {
            logger.error("Audit logging is unavailable", e);
        }

        primaryStage.setTitle("File Encryption and Security System");
        primaryStage.setWidth(900);
        primaryStage.setHeight(700);

        BorderPane root = new BorderPane();

        // Top menu bar
        MenuBar menuBar = createMenuBar();
        root.setTop(menuBar);

        // Main content area
        VBox mainContent = createMainContent();
        root.setCenter(mainContent);

        // Status bar
        Label statusBar = new Label("Ready");
        statusBar.setPadding(new Insets(10));
        statusBar.setStyle("-fx-border-color: #ccc transparent transparent transparent;");
        root.setBottom(statusBar);

        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.show();

        logger.info("Application window displayed");
    }

    /**
     * Create menu bar
     */
    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();

        // File menu
        Menu fileMenu = new Menu("File");
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(e -> System.exit(0));
        fileMenu.getItems().add(exitItem);

        // Operations menu
        Menu operationsMenu = new Menu("Operations");
        MenuItem encryptItem = new MenuItem("Encrypt File");
        MenuItem decryptItem = new MenuItem("Decrypt File");
        encryptItem.setOnAction(e -> encryptButton.fire());
        decryptItem.setOnAction(e -> decryptButton.fire());
        operationsMenu.getItems().addAll(encryptItem, decryptItem);

        // Help menu
        Menu helpMenu = new Menu("Help");
        MenuItem aboutItem = new MenuItem("About");
        aboutItem.setOnAction(e -> showAbout());
        helpMenu.getItems().add(aboutItem);

        menuBar.getMenus().addAll(fileMenu, operationsMenu, helpMenu);
        return menuBar;
    }

    /**
     * Create main content area
     */
    private VBox createMainContent() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));

        Label title = new Label("File Encryption and Security System");
        title.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // Encryption tab
        Tab encryptTab = new Tab("Encryption", createEncryptionPanel());
        encryptTab.setClosable(false);

        // Access Control tab
        Tab accessTab = new Tab("Access Control", createAccessControlPanel());
        accessTab.setClosable(false);

        // Audit Log tab
        Tab auditTab = new Tab("Audit Logs", createAuditLogPanel());
        auditTab.setClosable(false);

        tabPane.getTabs().addAll(encryptTab, accessTab, auditTab);

        vbox.getChildren().addAll(title, tabPane);
        return vbox;
    }

    /**
     * Create encryption panel
     */
    private VBox createEncryptionPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));

        Label instructions = new Label("Select a file to encrypt or decrypt:");
        
        HBox filePanel = new HBox(10);
        TextField filePathField = new TextField();
        filePathField.setPrefWidth(400);
        filePathField.setEditable(false);
        
        Button browseButton = new Button("Browse...");
        browseButton.setPrefWidth(100);
        
        filePanel.getChildren().addAll(filePathField, browseButton);

        HBox actionPanel = new HBox(10);
        encryptButton = new Button("Encrypt");
        encryptButton.setPrefWidth(100);
        encryptButton.setStyle("-fx-padding: 10;");
        
        decryptButton = new Button("Decrypt");
        decryptButton.setPrefWidth(100);
        decryptButton.setStyle("-fx-padding: 10;");
        
        actionPanel.getChildren().addAll(encryptButton, decryptButton);

        TextArea logArea = new TextArea();
        logArea.setWrapText(true);
        logArea.setEditable(false);
        logArea.setPrefHeight(300);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password (at least 8 characters)");

        browseButton.setOnAction(e -> {
            File file = new FileChooser().showOpenDialog(browseButton.getScene().getWindow());
            if (file != null) {
                filePathField.setText(file.getAbsolutePath());
            }
        });
        encryptButton.setOnAction(e -> process(true, filePathField, passwordField, logArea));
        decryptButton.setOnAction(e -> process(false, filePathField, passwordField, logArea));

        panel.getChildren().addAll(instructions, filePanel, passwordField, actionPanel,
                new Separator(), logArea);
        return panel;
    }

    private void process(boolean encrypting, TextField pathField, PasswordField passwordField,
                         TextArea output) {
        String path = pathField.getText();
        char[] password = passwordField.getText().toCharArray();
        if (path.isEmpty() || password.length < 8) {
            output.appendText("Choose a file and enter a password of at least 8 characters.\n");
            return;
        }
        String status = "FAILURE";
        try {
            Path result = encrypting
                    ? FileVault.encrypt(Paths.get(path), password)
                    : FileVault.decrypt(Paths.get(path), password);
            status = "SUCCESS";
            output.appendText("Saved " + result + "\n");
        } catch (FileAlreadyExistsException e) {
            output.appendText("Not overwritten, file already exists: " + e.getMessage() + "\n");
        } catch (javax.crypto.AEADBadTagException e) {
            output.appendText("Wrong password, or the file was altered.\n");
        } catch (Exception e) {
            logger.error("File operation failed", e);
            output.appendText("Failed: " + e.getMessage() + "\n");
        } finally {
            passwordField.clear();
        }
        if (auditLogger != null) {
            auditLogger.logEvent(USER, encrypting ? "ENCRYPT_FILE" : "DECRYPT_FILE", path, status, "");
        }
    }

    /**
     * Create access control panel
     */
    private VBox createAccessControlPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));

        Label title = new Label("Role-Based Access Control");
        title.setStyle("-fx-font-weight: bold;");

        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("ADMIN", "USER", "VIEWER");
        roleCombo.setValue("USER");

        TextArea permissionArea = new TextArea();
        permissionArea.setWrapText(true);
        permissionArea.setEditable(false);
        permissionArea.setPrefHeight(250);
        permissionArea.setText("Permissions will be displayed here based on selected role");

        Button checkButton = new Button("Check Permissions");
        checkButton.setPrefWidth(150);

        checkButton.setOnAction(e -> permissionArea.setText(accessControl
                .getPermissions(RoleBasedAccessControl.Role.valueOf(roleCombo.getValue()))
                .toString()));

        panel.getChildren().addAll(title, 
                new Label("Select Role:"), roleCombo, 
                new Label("Permissions:"), permissionArea, 
                checkButton);
        return panel;
    }

    /**
     * Create audit log panel
     */
    private VBox createAuditLogPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));

        Label title = new Label("Audit Logs");
        title.setStyle("-fx-font-weight: bold;");

        TextArea logArea = new TextArea();
        logArea.setWrapText(true);
        logArea.setEditable(false);
        logArea.setPrefHeight(300);
        logArea.setText("No audit logs available yet");

        Button refreshButton = new Button("Refresh");
        refreshButton.setPrefWidth(100);

        HBox buttonPanel = new HBox(10);
        buttonPanel.getChildren().add(refreshButton);

        refreshButton.setOnAction(e -> {
            if (auditLogger == null) {
                logArea.setText("Audit logging is unavailable");
                return;
            }
            StringBuilder text = new StringBuilder();
            for (Map<String, Object> entry : auditLogger.getAuditLogs(USER, 100)) {
                text.append(entry.get("timestamp")).append("  ").append(entry.get("action"))
                        .append("  ").append(entry.get("status")).append("  ")
                        .append(entry.get("resource")).append('\n');
            }
            logArea.setText(text.length() == 0 ? "No audit logs available yet" : text.toString());
        });

        panel.getChildren().addAll(title, logArea, buttonPanel);
        return panel;
    }

    /**
     * Show about dialog
     */
    private void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("File Encryption and Security System");
        alert.setContentText("Version 1.0.0\n\nA secure file encryption solution with:\n" +
                "• AES-256 Encryption\n" +
                "• Role-Based Access Control\n" +
                "• Comprehensive Audit Logging");
        alert.showAndWait();
    }

    public static void main(String[] args) {
        logger.info("Java File Encryption System - Main entry point");
        launch(args);
    }
}
