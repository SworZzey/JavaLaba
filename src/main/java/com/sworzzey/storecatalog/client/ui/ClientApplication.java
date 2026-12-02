package com.sworzzey.storecatalog.client.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class ClientApplication extends Application {
    @Override
    public void start(Stage stage) {
        StackPane root = new StackPane(new Label("Клиент каталога"));
        Scene scene = new Scene(root, 900, 600);

        stage.setTitle("Каталог магазина — клиент");
        stage.setScene(scene);
        stage.show();
    }
}