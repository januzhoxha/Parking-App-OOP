package com.example.parkingapp;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ParkingApp extends Application {

    private TableView<Automjeti> table = new TableView<>();
    private ObservableList<Automjeti> data = FXCollections.observableArrayList();
    private TextField txtTarga = new TextField();
    private ComboBox<String> cmbLloji = new ComboBox<>();
    private Label lblStatus = new Label("Gati.");
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void start(Stage stage) {
        txtTarga.setPromptText("p.sh. 01-123-AB");
        cmbLloji.getItems().addAll("Veture", "Motociklete", "Elektrike");
        cmbLloji.setValue("Veture");

        Button btnShto = new Button("Regjistro Hyrjen");
        Button btnDalja = new Button("Shëno Daljen & Llogarit");
        Button btnFshi = new Button("Fshi");

        btnShto.setOnAction(e -> shtoAutomjet());
        btnDalja.setOnAction(e -> shenoDaljen());
        btnFshi.setOnAction(e -> fshiAutomjet());

        TableColumn<Automjeti, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Automjeti, String> colTarga = new TableColumn<>("Targa");
        colTarga.setCellValueFactory(new PropertyValueFactory<>("targa"));

        TableColumn<Automjeti, String> colLloji = new TableColumn<>("Lloji");
        colLloji.setCellValueFactory(new PropertyValueFactory<>("lloji"));

        TableColumn<Automjeti, String> colHyrja = new TableColumn<>("Hyrja");
        colHyrja.setCellValueFactory(new PropertyValueFactory<>("hyrja"));

        TableColumn<Automjeti, String> colDalja = new TableColumn<>("Dalja");
        colDalja.setCellValueFactory(new PropertyValueFactory<>("dalja"));

        TableColumn<Automjeti, Double> colCmimi = new TableColumn<>("Çmimi (€)");
        colCmimi.setCellValueFactory(new PropertyValueFactory<>("cmimi"));

        table.getColumns().addAll(colId, colTarga, colLloji, colHyrja, colDalja, colCmimi);
        table.setItems(data);

        HBox forma = new HBox(10, new Label("Targa:"), txtTarga, new Label("Lloji:"), cmbLloji, btnShto, btnDalja, btnFshi);
        VBox root = new VBox(12, forma, table, lblStatus);
        root.setPadding(new Insets(15));

        ngarkoTeDhenat();

        stage.setTitle("Menaxhimi i Parkingut - JavaFX & MySQL");
        stage.setScene(new Scene(root, 780, 420));
        stage.show();
    }

    private void ngarkoTeDhenat() {
        data.clear();
        String sql = "SELECT * FROM automjetet ORDER BY id DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                data.add(new Automjeti(
                        rs.getInt("id"),
                        rs.getString("targa"),
                        rs.getString("lloji"),
                        rs.getString("hyrja"),
                        rs.getString("dalja") == null ? "-" : rs.getString("dalja"),
                        rs.getDouble("cmimi")
                ));
            }
        } catch (SQLException ex) {
            lblStatus.setText("Gabim në DB: " + ex.getMessage());
        }
    }

    private void shtoAutomjet() {
        String targa = txtTarga.getText().trim();
        if (targa.isEmpty()) {
            lblStatus.setText("Shkruaj targën!");
            return;
        }
        String sql = "INSERT INTO automjetet (targa, lloji, hyrja) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, targa);
            ps.setString(2, cmbLloji.getValue());
            ps.setString(3, LocalDateTime.now().format(fmt));
            ps.executeUpdate();

            txtTarga.clear();
            lblStatus.setText("U regjistrua hyrja për " + targa);
            ngarkoTeDhenat();
        } catch (SQLException ex) {
            lblStatus.setText("Gabim gjatë shtimit: " + ex.getMessage());
        }
    }

    private void shenoDaljen() {
        Automjeti zgjedhur = table.getSelectionModel().getSelectedItem();
        if (zgjedhur == null) {
            lblStatus.setText("Zgjidh një automjet në tabelë!");
            return;
        }
        if (!zgjedhur.getDalja().equals("-")) {
            lblStatus.setText("Ky automjet ka dalë tashmë.");
            return;
        }

        LocalDateTime hyrja = LocalDateTime.parse(zgjedhur.getHyrja().replace(".0", ""), fmt);
        LocalDateTime dalja = LocalDateTime.now();
        long minuta = Duration.between(hyrja, dalja).toMinutes();
        long ore = Math.max(1, (long) Math.ceil(minuta / 60.0));

        double tarifa;
        if ("Motociklete".equals(zgjedhur.getLloji())) {
            tarifa = 1.0;
        } else if ("Elektrike".equals(zgjedhur.getLloji())) {
            tarifa = 1.5;
        } else {
            tarifa = 2.0;
        }
        double cmimiTotal = ore * tarifa;

        String sql = "UPDATE automjetet SET dalja = ?, cmimi = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, dalja.format(fmt));
            ps.setDouble(2, cmimiTotal);
            ps.setInt(3, zgjedhur.getId());
            ps.executeUpdate();

            lblStatus.setText("Dalja u regjistrua! Totali: " + cmimiTotal + " € (" + ore + " orë)");
            ngarkoTeDhenat();
        } catch (SQLException ex) {
            lblStatus.setText("Gabim gjatë përditësimit: " + ex.getMessage());
        }
    }

    private void fshiAutomjet() {
        Automjeti zgjedhur = table.getSelectionModel().getSelectedItem();
        if (zgjedhur == null) {
            lblStatus.setText("Zgjidh një rresht për ta fshirë!");
            return;
        }
        String sql = "DELETE FROM automjetet WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, zgjedhur.getId());
            ps.executeUpdate();
            lblStatus.setText("Rreshti u fshi.");
            ngarkoTeDhenat();
        } catch (SQLException ex) {
            lblStatus.setText("Gabim gjatë fshirjes: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}