package com.sworzzey.storecatalog.client.ui;

import com.sworzzey.storecatalog.client.api.ApiClient;
import com.sworzzey.storecatalog.client.dto.NodeFillStatsDto;
import com.sworzzey.storecatalog.client.dto.NodeView;
import com.sworzzey.storecatalog.client.dto.ProductDto;
import com.sworzzey.storecatalog.client.dto.ProductType;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static com.sworzzey.storecatalog.client.dto.ProductType.WARRANTY;

public class HelloController {

    private ApiClient apiClient;
    public HelloController(ApiClient apiClient) {
        this.apiClient = apiClient;
    }
    private TreeRenderer treeRenderer = new TreeRenderer();
    private final int treeDeep = 4;

    ObservableList<ProductDto> products = FXCollections.observableArrayList();

    @FXML
    private TableView<ProductDto> productTable;

    @FXML
    private TableColumn<ProductDto, String> typeColumn;

    @FXML
    private TableColumn<ProductDto, Long> articleColumn;

    @FXML
    private TableColumn<ProductDto, String> nameColumn;

    @FXML
    private TableColumn<ProductDto, String> categoryColumn;

    @FXML
    private TableColumn<ProductDto, Double> priceColumn;

    @FXML
    private TableColumn<ProductDto, Integer> stockColumn;

    @FXML
    private TableColumn<ProductDto, Integer> warrantyColumn;

    @FXML
    private TableColumn<ProductDto, String> noteColumn;

    @FXML
    private TableColumn<ProductDto, Integer> ratingColumn;

    @FXML
    private Button btnEdit;

    @FXML
    private Button btnAdd;

    @FXML
    private Button btnDelete;


    @FXML
    private TextField txtRangeFrom;

    @FXML
    private TextField txtRangeTo;

    @FXML
    private Canvas treeCanvas;

    @FXML
    private Button btnStats;

    @FXML
    private Button btnFind;

    @FXML
    private Button btnImportCatalog;

    @FXML
    private Button btnExportCatalog;

    //кнопка ДОБАВИТЬ
    @FXML
    private void onAddClicked() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/sworzzey/storecatalog/client/product-dialog.fxml")
        );

        Scene scene = new Scene(loader.load());
        Stage stage = new Stage();
        stage.setTitle("Добавление товара");
        stage.setScene(scene);
        stage.showAndWait();

        ProductDialogController controller = loader.getController();
        ProductDto newProduct = controller.getProduct();
        if (newProduct == null) {
            return;
        }
        Task<ProductDto> task = new Task<>() {
            @Override
            protected ProductDto call() throws Exception {
                return apiClient.createProduct(newProduct);
            }
        };
        task.setOnSucceeded(event -> {
            loadProducts();
        });
        task.setOnFailed(event -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText("Ошибка добавления");
            alert.setContentText("Ошибка добавления товара" + task.getException().getMessage());
            alert.showAndWait();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }


    //кнопка УДАЛИТЬ
    @FXML
    private void onDeleteClicked() {
        ProductDto selectedProduct = productTable.getSelectionModel().getSelectedItem();
        if (selectedProduct == null) {
            return;
        }
        Task<Void> task = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                apiClient.deleteProduct(selectedProduct.article());
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            loadProducts();
        });
        task.setOnFailed(event -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText("Ошибка удаления");
            alert.setContentText("Ошибка удаления товара" + task.getException().getMessage());
            alert.showAndWait();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }


    //кнопка РЕДАКТИРОВАТЬ
    @FXML
    private void onEditClicked() throws IOException {
        ProductDto selectedProduct = productTable.getSelectionModel().getSelectedItem();
        if (selectedProduct == null || selectedProduct.type() == ProductType.DISCONTINUED) {
             return;
        }
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/sworzzey/storecatalog/client/product-dialog.fxml")
        );

        Scene scene = new Scene(loader.load());
        Stage stage = new Stage();
        stage.setTitle("Редактирование товара");
        stage.setScene(scene);

        ProductDialogController controller = loader.getController();
        controller.setProduct(selectedProduct);
        stage.showAndWait();

        ProductDto changedProduct = controller.getProduct();
        if (changedProduct == null) {
            return;
        }
        Task<ProductDto> task = new Task<ProductDto>() {
            @Override
            protected ProductDto call() throws Exception {
                return apiClient.updateProduct(selectedProduct.article(), changedProduct);
            }
        };
        task.setOnSucceeded(event -> {
            loadProducts();
        });
        task.setOnFailed(event -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText("Ошибка редактирования");
            alert.setContentText("Ошибка редактирования товара" + task.getException().getMessage());
            alert.showAndWait();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }


    private void loadProducts() {
        Task<List<ProductDto>> task = new Task<>() {
            @Override
            protected List<ProductDto> call() throws Exception {
                return apiClient.getProducts();
            }
        };
        task.setOnSucceeded(event -> {
            products.setAll(task.getValue());
            loadTree();
        });
        task.setOnFailed(event -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText("Ошибка загрузки");
            alert.setContentText("Ошибка загрузки товаров по api" + task.getException().getMessage());
            alert.showAndWait();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    //кнопка НАЙТИ
    @FXML
    private void onFindClicked() throws IOException{
        TextInputDialog dialog = new TextInputDialog();

        dialog.setTitle("Поиск товара");
        dialog.setHeaderText("Найти товар по артикулу");
        dialog.setContentText("Введите артикул:");

        dialog.showAndWait().ifPresent(input -> {
            String article = input.trim();

            if (article.isEmpty()) {
                return;
            }
            Long found;
            try {
                found = Long.parseLong(article);
                if (found <= 0) {
                    new Alert(
                            Alert.AlertType.WARNING,
                            "Артикул должен быть больше нуля"
                    ).showAndWait();
                    return;
                }

                Task<Optional<ProductDto>>  task = new Task<Optional<ProductDto>>() {
                    @Override
                    protected Optional<ProductDto> call() throws Exception {
                        return apiClient.findProduct(found);
                    }
                };
                task.setOnSucceeded(event -> {
                    Optional<ProductDto> product = task.getValue();
                    if (product.isEmpty()) {
                        new Alert(
                                Alert.AlertType.WARNING,
                                "Товар с таким артикулом не найден"
                        ).showAndWait();
                        return;
                    }
                    showProductAlert(product.get());
                });
                task.setOnFailed(event -> {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Ошибка");
                    alert.setHeaderText("Ошибка запроса");
                    alert.setContentText("Не удалось найти товар" + task.getException().getMessage());
                    alert.showAndWait();
                });

                Thread thread = new Thread(task);
                thread.setDaemon(true);
                thread.start();
            } catch (NumberFormatException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Ошибка");
                alert.setHeaderText("Введите целое положительное число");
                alert.showAndWait();
            }
        });
    }


    //кнопка СТАТИСТИКА
    @FXML
    private void onStatsClicked() throws IOException {
        Task<NodeFillStatsDto> task = new Task<NodeFillStatsDto>() {
            @Override
            protected NodeFillStatsDto call() throws Exception {
                return apiClient.getStats();
            }
        };
        task.setOnSucceeded(event -> {
            showTreeStatsAlert(task.getValue());
        });
        task.setOnFailed(event -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText("Ошибка статистики");
            alert.setContentText("Не удалось получить статистику дерева" + task.getException().getMessage());
            alert.showAndWait();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }


    //ЭКСПОРТИРОВАТЬ в json или bin
    @FXML
    public void onExportCatalogClicked() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Сохранить в json или bin");
        FileChooser.ExtensionFilter jsonFilter = new FileChooser.ExtensionFilter("JSON файл", "*.json");
        FileChooser.ExtensionFilter binFilter = new FileChooser.ExtensionFilter("bin файл", "*.bin");
        fileChooser.getExtensionFilters().addAll(jsonFilter, binFilter);

        Stage stage = (Stage) btnExportCatalog.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);

        if(file == null) {
            return;
        }

        FileChooser.ExtensionFilter selectedFile = fileChooser.getSelectedExtensionFilter();
        String format;
        if (selectedFile == jsonFilter) {
            format = "json";
        } else {
            format = "bin";
        }

        Task<Void> task = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                byte[] bytes = apiClient.exportCatalog(format);
                Files.write(file.toPath(), bytes);
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("ОК");
            alert.setHeaderText("Каталог сохранен");
            alert.showAndWait();
        });
        task.setOnFailed(event -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText("Ошибка сохранения");
            alert.setContentText("Не удалось сохранить каталог" + task.getException().getMessage());
            alert.showAndWait();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }


    //ИМПОРТИРОВАТЬ из json bin
    @FXML
    public void onImportCatalogClicked() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Импортировать json или bin");
        FileChooser.ExtensionFilter jsonFilter = new FileChooser.ExtensionFilter("JSON файл", "*.json");
        FileChooser.ExtensionFilter binFilter = new FileChooser.ExtensionFilter("bin файл", "*.bin");
        fileChooser.getExtensionFilters().addAll(jsonFilter, binFilter);

        Stage stage = (Stage) btnImportCatalog.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);

        if(file == null) {
            return;
        }

        FileChooser.ExtensionFilter selectedFile = fileChooser.getSelectedExtensionFilter();

        String format;
        if (selectedFile == jsonFilter) {
            format = "json";
        } else {
            format = "bin";
        }

        Task<Void> task = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                byte[] bytes = Files.readAllBytes(file.toPath());
                apiClient.importCatalog(format, bytes);
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            loadProducts();
        });
        task.setOnFailed(event -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText("Ошибка импорта");
            alert.setContentText("Не удалось импортировать каталог" + task.getException().getMessage());
            alert.showAndWait();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }


//    При нажатии на диапазон
    @FXML
    public void onRangeClicked() {
        String fromStr = txtRangeFrom.getText().trim();
        String toStr = txtRangeTo.getText().trim();
        Long from;
        Long to;
        if (fromStr.isBlank() && toStr.isBlank()) {
            loadProducts();
            return;
        }
        try {
            from = Long.parseLong(fromStr);
            to = Long.parseLong(toStr);
        } catch (NumberFormatException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText("Укажите корректный диапазон");
            alert.showAndWait();
            return;
        }

        if (from > to) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText("Укажите корректный диапазон");
            alert.showAndWait();
            return;
        }

        Task<List<ProductDto>> task = new Task<List<ProductDto>>() {
            @Override
            protected List<ProductDto> call() throws Exception {
                return apiClient.getRange(from, to);
            }
        };
        task.setOnSucceeded(event -> {
            products.setAll(task.getValue());
        });
        task.setOnFailed(event -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText("Ошибка получения диапазона");
            alert.setContentText("Не удалось получить диапазон каталога" + task.getException().getMessage());
            alert.showAndWait();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }


    //Отрисовка дерева
    private void loadTree() {
        Task<NodeView> task = new Task<NodeView>() {
            @Override
            protected NodeView call() throws Exception {
                return apiClient.getSnapshot(treeDeep);
            }
        };
        task.setOnSucceeded(event -> {
            NodeView snapshot = task.getValue();
            TreeRenderer.TreeDimensions size = treeRenderer.calculateSize(snapshot);
            treeCanvas.setWidth(Math.max(size.width, 400));
            treeCanvas.setHeight(Math.max(size.height, 200));
            treeRenderer.draw(treeCanvas.getGraphicsContext2D(), snapshot);
        });
        task.setOnFailed(event -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText("Ошибка получения снимка дерева");
            alert.setContentText("Не удалось получить структуру дерева" + task.getException().getMessage());
            alert.showAndWait();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }



    private void updateSelectionButtons() {
        ProductDto selected = productTable.getSelectionModel().getSelectedItem();

        boolean hasSelection = selected != null;

        btnDelete.setDisable(!hasSelection);
        btnEdit.setDisable(!hasSelection || selected.type() == ProductType.DISCONTINUED);
    }

    //Алерт с результатом поиска
    private void showProductAlert(ProductDto product) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Информация о товаре");
        alert.setHeaderText(product.name());

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        grid.setPadding(new Insets(10, 5, 5, 5));

        grid.addRow(0, new Label("Артикул:"), new Label(String.valueOf(product.article())));
        grid.addRow(1, new Label("Название:"), new Label(product.name()));
        grid.addRow(2, new Label("Категория:"), new Label(product.category()));
        grid.addRow(3, new Label("Цена:"), new Label(String.format("%.2f ₽", product.price())));
        grid.addRow(4, new Label("Количество на складе:"), new Label(String.valueOf(product.stock())));
        if (product.type() == WARRANTY) {
            grid.addRow(
                    5,
                    new Label("Гарантия:"),
                    new Label(product.warrantyMonths() + " мес.")
            );
        }

        // Выделяем названия полей жирным
        for (int i = 0; i < grid.getChildren().size(); i += 2) {
            if (grid.getChildren().get(i) instanceof Label label) {
                label.setStyle("-fx-font-weight: bold;");
            }
        }

        alert.getDialogPane().setContent(grid);
        alert.getDialogPane().setMinWidth(350);
        alert.showAndWait();
    }

    //Алерт с результатом статистики
    private void showTreeStatsAlert(NodeFillStatsDto stats) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Статистика B-дерева");
        alert.setHeaderText("Характеристики структуры дерева");

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(12);
        grid.setPadding(new Insets(10));

        addStatRow(grid, 0, "Количество узлов:",
                String.valueOf(stats.nodeCount()));

        addStatRow(grid, 1, "Количество листьев:",
                String.valueOf(stats.leafCount()));

        addStatRow(grid, 2, "Высота дерева:",
                String.valueOf(stats.height()));

        addStatRow(grid, 3, "Средняя заполненность:",
                String.format("%.2f%%", stats.averageFillPercent()));

        VBox content = new VBox(15);
        content.setPadding(new Insets(5));
        content.getChildren().add(grid);

        Label distributionTitle = new Label("Распределение узлов по количеству ключей");
        distributionTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");

        GridPane distributionGrid = new GridPane();
        distributionGrid.setHgap(20);
        distributionGrid.setVgap(8);

        int[] distribution = stats.distribution();

        for (int i = 1; i < distribution.length; i++) {
            distributionGrid.addRow(
                    i - 1,
                    new Label(i + " ключ."),
                    new Label(String.valueOf(distribution[i]) + " узл.")
            );
        }

        content.getChildren().addAll(distributionTitle, distributionGrid);

        alert.getDialogPane().setContent(content);
        alert.getDialogPane().setMinWidth(380);
        alert.showAndWait();
    }

    private void addStatRow(
            GridPane grid,
            int row,
            String title,
            String value
    ) {
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-weight: bold;");

        Label valueLabel = new Label(value);

        grid.addRow(row, titleLabel, valueLabel);
    }

    @FXML
    public void initialize() {
        btnEdit.setDisable(true);
        btnDelete.setDisable(true);


        typeColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().type().name())
        );

        articleColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().article())
        );

        nameColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().name())
        );

        categoryColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().category())
        );

        priceColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().price())
        );

        stockColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().stock())
        );

        warrantyColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().warrantyMonths())
        );

        noteColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().note())
        );

        ratingColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(cellData.getValue().rating())
        );

        productTable.setItems(products);

        productTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldProduct, newProduct) -> {
                    updateSelectionButtons();
                }
        );
        loadProducts();
    }


}
