package view;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import model.Banknote;
import model.Country;
import model.Currency;
import model.Date;
import model.Denomination;

import java.util.Optional;

public class ManageCollectionViewController
{
    @FXML private TableView<Banknote> banknoteTable;
    @FXML private TableColumn<Banknote, Country> countryColumn;
    @FXML private TableColumn<Banknote, Currency> currencyColumn;
    @FXML private TableColumn<Banknote, Denomination> denominationColumn;
    @FXML private TableColumn<Banknote, Date> yearColumn;
    @FXML private TableColumn<Banknote, String> conditionColumn;
    @FXML private TableColumn<Banknote, Double> valueColumn;
    @FXML private TableColumn<Banknote, Boolean> favoriteColumn;
    @FXML private TableColumn<Banknote, Void> actionsColumn;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> sortBox;
    @FXML private ComboBox<String> filterConditionBox;
    @FXML private CheckBox favoritesOnlyBox;
    @FXML private Label statsLabel;
    @FXML private Label errorLabel;

    private BanknoteViewModel viewModel;
    private ViewHandler viewHandler;

    public ManageCollectionViewController()
    {
    }

    public void init(ViewHandler viewHandler, BanknoteViewModel viewModel)
    {
        this.viewHandler = viewHandler;
        this.viewModel = viewModel;

        setupTable();

        sortBox.setItems(FXCollections.observableArrayList(
            "None", "Country", "Year", "Denomination", "Estimated Value"));
        sortBox.getSelectionModel().selectFirst();

        filterConditionBox.setItems(FXCollections.observableArrayList(
            "All", "Very Good", "Good", "Fine", "Poor"));
        filterConditionBox.getSelectionModel().selectFirst();

        banknoteTable.setItems(viewModel.getBanknotes());
        statsLabel.textProperty().bind(viewModel.statsTextProperty());
        errorLabel.textProperty().bind(viewModel.errorMessageProperty());

        viewModel.loadAllBanknotes();
    }

    private void setupTable()
    {
        countryColumn.setCellValueFactory(new PropertyValueFactory<>("country"));
        currencyColumn.setCellValueFactory(new PropertyValueFactory<>("currency"));
        denominationColumn.setCellValueFactory(new PropertyValueFactory<>("denomination"));
        yearColumn.setCellValueFactory(new PropertyValueFactory<>("printDate"));
        conditionColumn.setCellValueFactory(new PropertyValueFactory<>("condition"));
        valueColumn.setCellValueFactory(new PropertyValueFactory<>("estimatedValue"));
        favoriteColumn.setCellValueFactory(new PropertyValueFactory<>("favorite"));

        setupActionsColumn();

        banknoteTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void setupActionsColumn()
    {
        actionsColumn.setCellFactory(param -> new TableCell<>()
        {
            private final Button favButton = new Button();
            private final Button editButton = new Button("✎");
            private final Button deleteButton = new Button("🗑");
            private final HBox actionBox = new HBox(6, favButton, editButton, deleteButton);

            {
                actionBox.setAlignment(Pos.CENTER);

                favButton.setTooltip(new Tooltip("Toggle Favorite"));
                editButton.setTooltip(new Tooltip("Edit Banknote"));
                deleteButton.setTooltip(new Tooltip("Remove Banknote"));

                String baseBtnStyle = "-fx-background-color: transparent; -fx-cursor: hand; -fx-font-size: 14px; -fx-padding: 2 5 2 5;";
                favButton.setStyle(baseBtnStyle);
                editButton.setStyle(baseBtnStyle + "-fx-text-fill: #1e293b;");
                deleteButton.setStyle(baseBtnStyle + "-fx-text-fill: #dc2626;");

                favButton.setOnAction(event -> {
                    Banknote banknote = getTableView().getItems().get(getIndex());
                    toggleFavoriteFor(banknote);
                });

                editButton.setOnAction(event -> {
                    Banknote banknote = getTableView().getItems().get(getIndex());
                    editBanknote(banknote);
                });

                deleteButton.setOnAction(event -> {
                    Banknote banknote = getTableView().getItems().get(getIndex());
                    removeBanknote(banknote);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty)
            {
                super.updateItem(item, empty);
                if (empty || getIndex() < 0 || getIndex() >= getTableView().getItems().size())
                {
                    setGraphic(null);
                }
                else
                {
                    Banknote banknote = getTableView().getItems().get(getIndex());
                    if (banknote.isFavorite())
                    {
                        favButton.setText("♥");
                        favButton.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-font-size: 14px; -fx-padding: 2 5 2 5; -fx-text-fill: #e11d48;");
                    }
                    else
                    {
                        favButton.setText("♡");
                        favButton.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-font-size: 14px; -fx-padding: 2 5 2 5; -fx-text-fill: #64748b;");
                    }
                    setGraphic(actionBox);
                }
            }
        });
    }

    private void toggleFavoriteFor(Banknote banknote)
    {
        viewModel.toggleFavorite(banknote);
        updateView();
    }

    private void editBanknote(Banknote banknote)
    {
        viewModel.selectedBanknoteProperty().set(banknote);
        viewHandler.setSelectedBanknote(banknote);
        viewHandler.openView("edit");
        banknoteTable.refresh();
    }

    private void removeBanknote(Banknote banknote)
    {
        if (confirmation(banknote))
        {
            viewModel.selectedBanknoteProperty().set(banknote);
            viewModel.removeSelectedBanknote();
            viewHandler.setSelectedBanknote(null);
            banknoteTable.refresh();
        }
    }

    @FXML private void handleSearch()
    {
        viewModel.searchBanknotes(searchField.getText());
        banknoteTable.refresh();
    }

    @FXML private void handleFilter()
    {
        viewModel.filterByCondition(filterConditionBox.getValue());
        banknoteTable.refresh();
    }

    @FXML private void handleFilterFavorites()
    {
        viewModel.filterFavoritesOnly(favoritesOnlyBox.isSelected());
        banknoteTable.refresh();
    }

    @FXML private void handleSort()
    {
        viewModel.sortBanknotes(sortBox.getValue());
        banknoteTable.refresh();
    }

    @FXML private void handleAddBanknote()
    {
        viewModel.selectedBanknoteProperty().set(null);
        viewHandler.setSelectedBanknote(null);
        viewHandler.openView("add");
        banknoteTable.refresh();
    }

    private boolean confirmation(Banknote selectedItem)
    {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Removing item {" + selectedItem.getCurrency().getCode() + ": " +
            selectedItem.getDenomination() + "}");
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && (result.get() == ButtonType.OK);
    }

    @FXML private void handleOpenConverter()
    {
        viewHandler.openView("convert");
    }

    public void updateView()
    {
        viewModel.sortBanknotes(sortBox.getValue());
        viewModel.filterByCondition(filterConditionBox.getValue());
        viewModel.filterFavoritesOnly(favoritesOnlyBox.isSelected());
        viewModel.searchBanknotes(searchField.getText());
        banknoteTable.refresh();
    }
}