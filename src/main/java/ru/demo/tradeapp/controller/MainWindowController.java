package ru.demo.tradeapp.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.event.ActionEvent;
import javafx.scene.control.*;

import ru.demo.tradeapp.model.Category;
import ru.demo.tradeapp.model.Product;
import ru.demo.tradeapp.service.CategoryService;
import ru.demo.tradeapp.service.ProductService;
import ru.demo.tradeapp.util.Manager;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class MainWindowController implements Initializable {

    private CategoryService categoryService = new CategoryService();
    private ProductService productService = new ProductService();

    @FXML
    private Button BtnBack;
    @FXML
    private ListView<Product> ListViewProducts;
    @FXML
    private Button BtnProducts;

    @FXML
    private ComboBox<Category> CmboBoxProductType;

    @FXML
    private ComboBox<String> ComboboxSort;
    @FXML
    private ComboBox<String> ComboBoxDiscountRange;

    @FXML
    private Label LabelInfo;

    @FXML
    private Label LabelUser;

    @FXML
    private TextField TextFieldSearch;

    private List<Product> allProducts; // хранить все продукты для фильтрации
    private String searchQuery = ""; // текущий текст поиска

    @FXML
    void BtnBackAction(ActionEvent event) {
        // ваш код
    }

    @FXML
    void BtnProductsAction(ActionEvent event) {
        // ваш код
    }

    @FXML
    void ComboboxDiscountRange(ActionEvent event) {
        applyFiltersAndSort();
    }

    @FXML
    void CmboBoxProductTypeAction(ActionEvent event) {
        applyFiltersAndSort();
    }

    @FXML
    void ComboboxSortAction(ActionEvent event) {
        applyFiltersAndSort();
    }

    @FXML
    void TextFieldSearchAction(ActionEvent event) {
        searchQuery = TextFieldSearch.getText().trim().toLowerCase();
        applyFiltersAndSort();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        LabelUser.setText(Manager.currentUser.getFirstName());

        List<Category> categoryList = categoryService.findAll();
        categoryList.add(0, new Category(0L, "Все"));
        ObservableList<Category> categories = FXCollections.observableArrayList(categoryList);
        CmboBoxProductType.setItems(categories);

        // Загружаем все продукты один раз
        allProducts = productService.findAll();

        loadProducts(null);

        ComboboxSort.getItems().addAll(
                "По возрастанию стоимости",
                "По убыванию стоимости"
        );

        ComboBoxDiscountRange.getItems().addAll(
                "Все диапазоны",
                "0-9,99%",
                "10-14,99%",
                "15% и более"
        );
        ComboBoxDiscountRange.setValue("Все диапазоны");
        // добавляем слушатель к полю поиска для фильтрации при вводе
        TextFieldSearch.textProperty().addListener((observable, oldValue, newValue) -> {
            searchQuery = newValue.trim().toLowerCase();
            applyFiltersAndSort();
        });
        applyFiltersAndSort();

    }

    public void loadProducts(Category category) {
        List<Product> products = allProducts;
        if (category != null && category.getCategoryId() != 0) {
            products = products.stream()
                    .filter(p -> p.getCategory().getCategoryId().equals(category.getCategoryId()))
                    .collect(Collectors.toList());
        }
        // сохраняем текущий список для дальнейшей фильтрации
        allProducts = products;
        // показываем сразу все, без сортировки и фильтрации по скидке
        ListViewProducts.getItems().setAll(products);
        ListViewProducts.setCellFactory(lv -> new ProductCell());
    }

    private void applyFiltersAndSort() {
        // получаем текущие параметры фильтрации
        String selectedSort = ComboboxSort.getValue();
        String discountRange = ComboBoxDiscountRange.getValue();
        Category selectedCategory = CmboBoxProductType.getValue();

        // начинаем с полного списка продуктов
        List<Product> filteredProducts = allProducts;

        // фильтр по названию
        if (!searchQuery.isEmpty()) {
            filteredProducts = filteredProducts.stream()
                    .filter(p -> p.getTitle().toLowerCase().contains(searchQuery))
                    .collect(Collectors.toList());
        }

        // фильтр по категории
        if (selectedCategory != null && selectedCategory.getCategoryId() != 0) {
            filteredProducts = filteredProducts.stream()
                    .filter(p -> p.getCategory().getCategoryId().equals(selectedCategory.getCategoryId()))
                    .collect(Collectors.toList());
        }

        // фильтр по диапазону скидки
        switch (discountRange) {
            case "0-9,99%":
                filteredProducts = filteredProducts.stream()
                        .filter(p -> p.getDiscountAmount() != null &&
                                p.getDiscountAmount() >= 0 && p.getDiscountAmount() <= 9.99)
                        .collect(Collectors.toList());
                break;
            case "10-14,99%":
                filteredProducts = filteredProducts.stream()
                        .filter(p -> p.getDiscountAmount() != null &&
                                p.getDiscountAmount() >= 10 && p.getDiscountAmount() <= 14.99)
                        .collect(Collectors.toList());
                break;
            case "15% и более":
                filteredProducts = filteredProducts.stream()
                        .filter(p -> p.getDiscountAmount() != null &&
                                p.getDiscountAmount() >= 15)
                        .collect(Collectors.toList());
                break;
            case "Все диапазоны":
            default:
                // ничего не фильтруем
                break;
        }

        // сортировка по цене
        if ("По возрастанию стоимости".equals(selectedSort)) {
            filteredProducts.sort((p1, p2) -> Double.compare(p1.getPriceWithDiscount(), p2.getPriceWithDiscount()));
        } else if ("По убыванию стоимости".equals(selectedSort)) {
            filteredProducts.sort((p1, p2) -> Double.compare(p2.getPriceWithDiscount(), p1.getPriceWithDiscount()));
        }


        // отображаем итоговый список
        ListViewProducts.getItems().setAll(filteredProducts);
        int displayedCount = filteredProducts.size();
        int totalCount = allProducts.size();
        LabelInfo.setText(displayedCount + " из " + totalCount);
    }
}