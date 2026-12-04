package com.sworzzey.storecatalog.client.ui;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sworzzey.storecatalog.client.api.ApiClient;
import com.sworzzey.storecatalog.client.api.CatalogApiClient;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.http.HttpClient;

public class ClientApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        HttpClient httpClient = HttpClient.newHttpClient();
        ObjectMapper objectMapper = new ObjectMapper();
        ApiClient apiClient = new CatalogApiClient(httpClient, objectMapper);
        FXMLLoader fxmlLoader = new FXMLLoader(ClientApplication.class.getResource("/com/sworzzey/storecatalog/client/hello-view.fxml"));
        fxmlLoader.setControllerFactory(type -> new HelloController(apiClient));


        Scene scene = new Scene(fxmlLoader.load(), 900, 600);

        stage.setTitle("Каталог магазина — клиент");
        stage.setScene(scene);
        stage.show();
    }
}