
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.geometry.Insets;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class CoffeeShopApp extends Application {

    private Scene s1;

    private ArrayList<CoffeeOrder> bill =
            new ArrayList<>();

    private final String FILE_NAME = "CoffeeBill.ser";

    @Override
    public void start(Stage primary) {

        Label title =
                new Label("CAMPUS COFFEE SHOP");

        title.setFont(new Font(22));

        Label nameLabel = new Label("Customer Name");

        TextField nameField = new TextField();
        nameField.setPromptText("Enter customer name");

        Label regLabel = new Label("Registration Number");

        TextField regField = new TextField();
        regField.setPromptText("Enter registration number");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");

        Button next = new Button("Next");
        Button exit = new Button("Exit");

        next.setOnAction(e -> {

            String customerName =
                    nameField.getText().trim();

            String regNo =
                    regField.getText().trim();

            if (customerName.isEmpty() ||
                    regNo.isEmpty()) {

                errorLabel.setText(
                        "Please fill all customer fields."
                );

                return;
            }

            errorLabel.setText("");

            openOrderScreen(primary, customerName, regNo);
        });

        exit.setOnAction(e -> primary.close());

        HBox buttons = new HBox(10, next, exit);

        GridPane grid = new GridPane();

        grid.setPadding(new Insets(25));
        grid.setHgap(12);
        grid.setVgap(12);

        grid.add(title, 0, 0, 2, 1);
        grid.add(nameLabel, 0, 1);
        grid.add(nameField, 1, 1);
        grid.add(regLabel, 0, 2);
        grid.add(regField, 1, 2);
        grid.add(buttons, 1, 3);
        grid.add(errorLabel, 0, 4, 2, 1);

        s1 = new Scene(grid, 650, 350);

        primary.setTitle("Campus Coffee Shop");
        primary.setScene(s1);
        primary.show();
    }

    private void openOrderScreen(
            Stage primary,
            String customerName,
            String regNo) {

        Stage sec = new Stage();

        Label customerInfo = new Label(
                "Customer: " + customerName +
                "     Registration No: " + regNo
        );

        customerInfo.setFont(new Font(15));

        Label itemLabel = new Label("Item Name");

        ComboBox<String> combo = new ComboBox<>();

        combo.getItems().addAll(
                "Cappuccino",
                "Latte",
                "Flat White"
        );

        combo.setPromptText("Select coffee");

        Label priceLabel = new Label("Unit Price");

        TextField priceField = new TextField();
        priceField.setPromptText("Enter unit price");

        Label quantityLabel = new Label("Quantity");

        TextField quantityField = new TextField();
        quantityField.setPromptText("Enter quantity");

        Label orderIdLabel = new Label("Order ID");

        TextField orderIdField = new TextField();
        orderIdField.setPromptText("Enter order ID");

        Label deleteIdLabel = new Label("Delete Order ID");

        TextField deleteIdField = new TextField();
        deleteIdField.setPromptText("Enter ID to delete");

        Label messageLabel = new Label();
        Label summaryLabel = new Label();

        Label recordsLabel =
                new Label("No records loaded yet.");

        messageLabel.setStyle("-fx-text-fill: red;");
        summaryLabel.setStyle("-fx-font-weight: bold;");

        // CREATE BUTTON
        Button create = new Button("Create");

        create.setOnAction(e -> {

            messageLabel.setText("");
            summaryLabel.setText("");

            String itemName = combo.getValue();

            if (itemName == null) {

                messageLabel.setText(
                        "Please select a coffee item."
                );

                return;
            }

            int orderId;
            double unitPrice;
            int quantity;

            try {

                orderId = Integer.parseInt(
                        orderIdField.getText().trim()
                );

                unitPrice = Double.parseDouble(
                        priceField.getText().trim()
                );

                quantity = Integer.parseInt(
                        quantityField.getText().trim()
                );

            } catch (NumberFormatException ex) {

                messageLabel.setText(
                        "Enter valid numeric values."
                );

                return;
            }

            if (orderId <= 0 ||
                    unitPrice <= 0 ||
                    quantity <= 0) {

                messageLabel.setText(
                        "Values must be greater than zero."
                );

                return;
            }

            if (findOrder(orderId) != null) {

                messageLabel.setText(
                        "Order ID already exists."
                );

                return;
            }

            CoffeeOrder order = new CoffeeOrder(
                    orderId,
                    customerName,
                    regNo,
                    itemName,
                    unitPrice,
                    quantity
            );

            bill.add(order);

            summaryLabel.setText(
                    "Order Created Successfully\n\n" + order
            );

            showRecords(recordsLabel);
        });

        // READ / LOAD BUTTON
        Button load = new Button("Load");

        load.setOnAction(e -> {

            messageLabel.setText("");
            summaryLabel.setText("");

            File file = new File(FILE_NAME);

            if (!file.exists()) {

                messageLabel.setText(
                        "No saved file found."
                );

                return;
            }

            try (ObjectInputStream in =
                    new ObjectInputStream(
                            new FileInputStream(FILE_NAME))) {

                Object data = in.readObject();

                @SuppressWarnings("unchecked")
                ArrayList<CoffeeOrder> loadedOrders =
                        (ArrayList<CoffeeOrder>) data;

                bill.clear();
                bill.addAll(loadedOrders);

                summaryLabel.setText(
                        "Orders Loaded Successfully."
                );

                showRecords(recordsLabel);

            } catch (IOException |
                     ClassNotFoundException |
                     ClassCastException ex) {

                messageLabel.setText(
                        "Unable to load: " + ex.getMessage()
                );
            }
        });

        // UPDATE BUTTON
        Button update = new Button("Update");

        update.setOnAction(e -> {

            messageLabel.setText("");
            summaryLabel.setText("");

            int orderId;
            double unitPrice;
            int quantity;

            try {

                orderId = Integer.parseInt(
                        orderIdField.getText().trim()
                );

                unitPrice = Double.parseDouble(
                        priceField.getText().trim()
                );

                quantity = Integer.parseInt(
                        quantityField.getText().trim()
                );

            } catch (NumberFormatException ex) {

                messageLabel.setText(
                        "Enter valid Order ID, price and quantity."
                );

                return;
            }

            String itemName = combo.getValue();

            if (itemName == null ||
                    unitPrice <= 0 ||
                    quantity <= 0 ||
                    orderId <= 0) {

                messageLabel.setText(
                        "Enter valid order details."
                );

                return;
            }

            CoffeeOrder existingOrder =
                    findOrder(orderId);

            if (existingOrder == null) {

                messageLabel.setText(
                        "Order ID not found."
                );

                return;
            }

            existingOrder.updateOrder(
                    itemName,
                    unitPrice,
                    quantity
            );

            if (saveToFile(messageLabel)) {

                summaryLabel.setText(
                        "Order Updated Successfully\n\n" +
                        existingOrder
                );
            }

            showRecords(recordsLabel);
        });

        // DELETE BUTTON
        Button delete = new Button("Delete");

        delete.setOnAction(e -> {

            messageLabel.setText("");
            summaryLabel.setText("");

            int id;

            try {

                id = Integer.parseInt(
                        deleteIdField.getText().trim()
                );

            } catch (NumberFormatException ex) {

                messageLabel.setText(
                        "Enter a valid Delete Order ID."
                );

                return;
            }

            CoffeeOrder order = findOrder(id);

            if (order == null) {

                messageLabel.setText(
                        "Order ID not found."
                );

                return;
            }

            bill.remove(order);

            if (saveToFile(messageLabel)) {

                summaryLabel.setText(
                        "Order Deleted Successfully."
                );
            }

            showRecords(recordsLabel);
        });

        // SAVE BUTTON
        Button save = new Button("Save");

        save.setOnAction(e -> {

            messageLabel.setText("");
            summaryLabel.setText("");

            if (saveToFile(messageLabel)) {

                summaryLabel.setText(
                        "All Orders Saved Successfully."
                );
            }
        });

        // COMPARABLE SORT
        Button sortBill = new Button("Sort Bill");

        sortBill.setOnAction(e -> {

            messageLabel.setText("");

            Collections.sort(bill);

            summaryLabel.setText(
                    "Sorted by Final Bill (Low to High)."
            );

            showRecords(recordsLabel);
        });

        // COMPARATOR SORT
        Button sortName = new Button("Sort Name");

        sortName.setOnAction(e -> {

            messageLabel.setText("");

            Comparator<CoffeeOrder> byName =
                    Comparator.comparing(
                            CoffeeOrder::getCustomerName,
                            String.CASE_INSENSITIVE_ORDER
                    );

            bill.sort(byName);

            summaryLabel.setText(
                    "Sorted by Customer Name."
            );

            showRecords(recordsLabel);
        });

        // CLEAR BUTTON
        Button clear = new Button("Clear");

        clear.setOnAction(e -> {

            combo.setValue(null);
            priceField.clear();
            quantityField.clear();
            orderIdField.clear();
            deleteIdField.clear();

            messageLabel.setText("");
            summaryLabel.setText("");
        });

        // BACK BUTTON
        Button back = new Button("Back");

        back.setOnAction(e -> {

            sec.close();
            primary.setScene(s1);
        });

        // EXIT BUTTON
        Button exit = new Button("Exit");

        exit.setOnAction(e -> sec.close());

        // GRIDPANE
        GridPane form = new GridPane();

        form.setPadding(new Insets(20));
        form.setHgap(12);
        form.setVgap(12);

        form.add(itemLabel, 0, 0);
        form.add(combo, 1, 0);

        form.add(priceLabel, 0, 1);
        form.add(priceField, 1, 1);

        form.add(quantityLabel, 0, 2);
        form.add(quantityField, 1, 2);

        form.add(orderIdLabel, 0, 3);
        form.add(orderIdField, 1, 3);

        form.add(deleteIdLabel, 0, 4);
        form.add(deleteIdField, 1, 4);

        // HBOX BUTTONS
        HBox firstRow = new HBox(
                8, create, load, update, delete
        );

        HBox secondRow = new HBox(
                8, save, sortBill, sortName,
                clear, back, exit
        );

        VBox buttonArea = new VBox(
                10, firstRow, secondRow
        );

        buttonArea.setPadding(new Insets(15));

        // DISPLAY AREA
        VBox display = new VBox(
                12, summaryLabel, recordsLabel, messageLabel
        );

        display.setPadding(new Insets(20));

        // BORDERPANE
        BorderPane border = new BorderPane();

        HBox top = new HBox(customerInfo);
        top.setPadding(new Insets(20));

        border.setTop(top);
        border.setLeft(form);
        border.setCenter(display);
        border.setBottom(buttonArea);

        Scene scene = new Scene(border, 1050, 650);

        sec.setTitle("Coffee Shop Order Management");
        sec.setScene(scene);
        sec.show();
    }

    // SEARCH ORDER BY ID
    private CoffeeOrder findOrder(int id) {

        for (CoffeeOrder order : bill) {

            if (order.getID() == id) {
                return order;
            }
        }

        return null;
    }

    // SAVE SERIALIZED FILE
    private boolean saveToFile(Label messageLabel) {

        try (ObjectOutputStream out =
                new ObjectOutputStream(
                        new FileOutputStream(FILE_NAME))) {

            out.writeObject(bill);

            return true;

        } catch (IOException ex) {

            messageLabel.setText(
                    "File Error: " + ex.getMessage()
            );

            return false;
        }
    }

    // DISPLAY ALL RECORDS
    private void showRecords(Label recordsLabel) {

        if (bill.isEmpty()) {

            recordsLabel.setText(
                    "No orders available."
            );

            return;
        }

        StringBuilder allRecords =
                new StringBuilder("ORDER RECORDS\n\n");

        for (CoffeeOrder order : bill) {

            allRecords.append(order)
                    .append("\n------------------------\n");
        }

        recordsLabel.setText(allRecords.toString());
    }

    public static void main(String[] args) {

        launch(args);
    }
}
