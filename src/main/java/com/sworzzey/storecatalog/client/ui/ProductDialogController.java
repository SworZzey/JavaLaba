package com.sworzzey.storecatalog.client.ui;

import com.sworzzey.storecatalog.client.dto.ProductDto;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import static com.sworzzey.storecatalog.client.dto.ProductType.PRODUCT;
import static com.sworzzey.storecatalog.client.dto.ProductType.WARRANTY;


public class ProductDialogController {

    @FXML
    private TextField txtArticle;

    @FXML
    private TextField txtName;

    @FXML
    private TextField txtCategory;

    @FXML
    private TextField txtPrice;

    @FXML
    private TextField txtStock;

    @FXML
    private TextField txtWarranty;

    @FXML
    private TextField txtNote;

    @FXML
    private TextField txtRating;

    @FXML
    private Button btnOk;

    @FXML
    private Button btnCancel;



    private ProductDto result;

    public ProductDto getProduct() {
        return result;
    }
    public void setProduct(ProductDto product) {
        txtArticle.setEditable(false);
        txtArticle.setText(String.valueOf(product.article()));
        txtName.setText(product.name());
        txtCategory.setText(product.category());
        txtPrice.setText(String.valueOf(product.price()));
        txtStock.setText(String.valueOf(product.stock()));
        if (product.warrantyMonths() == null) {
            txtWarranty.clear();
        } else {
            txtWarranty.setText(String.valueOf(product.warrantyMonths()));
        }
        txtNote.setText(product.note());
        txtRating.setText(String.valueOf(product.rating()));
    }

    @FXML
    private void onOkClicked(){
        try {
            if (Long.parseLong(txtArticle.getText()) <= 0) {
                throw new IllegalArgumentException("Артикул должен быть больше нуля");
            }
            if (txtName.getText() == null || txtName.getText().isBlank() || txtCategory.getText() == null || txtCategory.getText().isBlank()) {
                throw new IllegalArgumentException("Заполните все обязательные поля");
            }
            if (Double.parseDouble(txtPrice.getText()) < 0 || !Double.isFinite(Double.parseDouble(txtPrice.getText()))) {
                throw new IllegalArgumentException("Укажите нормальную цену");
            }
            if (Integer.parseInt(txtRating.getText()) < 0 || Integer.parseInt(txtRating.getText()) > 5) {
                throw new IllegalArgumentException("Рейтинг может быть только от 0 до 5");
            }
            if (Integer.parseInt(txtStock.getText()) < 0) {
                throw new IllegalArgumentException("Остаток не может быть отрицательным");
            }
            ProductDto product;
            if (txtWarranty.getText().isBlank() || Integer.parseInt(txtWarranty.getText()) == 0) {
                product = new ProductDto(PRODUCT, Long.parseLong(txtArticle.getText()), txtName.getText(), txtCategory.getText(), Double.parseDouble(txtPrice.getText()), Integer.parseInt(txtStock.getText()), null, txtNote.getText(), Integer.parseInt(txtRating.getText()));
            } else {
                if (Integer.parseInt(txtWarranty.getText()) < 0) {
                    throw new IllegalArgumentException("Гарантия должна быть больше нуля");
                }
                product = new ProductDto(WARRANTY, Long.parseLong(txtArticle.getText()), txtName.getText(), txtCategory.getText(), Double.parseDouble(txtPrice.getText()), Integer.parseInt(txtStock.getText()), Integer.parseInt(txtWarranty.getText()), txtNote.getText(), Integer.parseInt(txtRating.getText()));
            }

            Stage stage = (Stage) btnOk.getScene().getWindow();
            result = product;
            stage.close();
        } catch (IllegalArgumentException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText("Некорректные данные");
            alert.setContentText("Ошибка: " + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    private void onCancelClicked() {
        Stage stage = (Stage) btnCancel.getScene().getWindow();
        stage.close();
    }

}
