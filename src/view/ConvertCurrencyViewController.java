package view;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import model.Currency;

import java.util.ArrayList;

public class ConvertCurrencyViewController
{
    @FXML private ComboBox<Currency> fromCurrencyBox;
    @FXML private ComboBox<Currency> toCurrencyBox;
    @FXML private TextField amountField;
    @FXML private TextField rateField;
    @FXML private Label resultLabel;
    @FXML private Label errorLabel;

    private BanknoteViewModel viewModel;
    private ViewHandler viewHandler;

    public ConvertCurrencyViewController()
    {
    }

    public void init(ViewHandler viewHandler, BanknoteViewModel viewModel)
    {
        this.viewHandler = viewHandler;
        this.viewModel = viewModel;

        ArrayList<Currency> currencies = viewModel.getCurrencies();
        fromCurrencyBox.setItems(FXCollections.observableArrayList(currencies));
        toCurrencyBox.setItems(FXCollections.observableArrayList(currencies));

        if (!currencies.isEmpty())
        {
            fromCurrencyBox.getSelectionModel().selectFirst();
            if (currencies.size() > 1)
            {
                toCurrencyBox.getSelectionModel().select(1);
            }
            else
            {
                toCurrencyBox.getSelectionModel().selectFirst();
            }
        }

        viewModel.errorMessageProperty().set("");
        viewModel.conversionResultProperty().set("");
        resultLabel.textProperty().bind(viewModel.conversionResultProperty());
        errorLabel.textProperty().bind(viewModel.errorMessageProperty());

        amountField.setText("");
        updateRateField();
    }

    @FXML private void handleCurrencyChanged()
    {
        viewModel.errorMessageProperty().set("");
        viewModel.conversionResultProperty().set("");
        updateRateField();
    }

    private void updateRateField()
    {
        Currency from = fromCurrencyBox.getValue();
        Currency to = toCurrencyBox.getValue();
        if (from != null && to != null)
        {
            rateField.setText(String.format("%.4f", viewModel.getExchangeRate(from, to)));
        }
    }

    @FXML private void handleConvert()
    {
        viewModel.errorMessageProperty().set("");
        try
        {
            Currency from = fromCurrencyBox.getValue();
            Currency to = toCurrencyBox.getValue();
            double amount = Double.parseDouble(amountField.getText().trim());
            viewModel.convertCurrency(amount, from, to);
        }
        catch (NumberFormatException e)
        {
            showError("Amount must be a valid number.");
        }
    }

    @FXML private void handleUpdateRate()
    {
        viewModel.errorMessageProperty().set("");
        try
        {
            Currency from = fromCurrencyBox.getValue();
            Currency to = toCurrencyBox.getValue();
            double newRate = Double.parseDouble(rateField.getText().trim());
            viewModel.updateExchangeRate(from, to, newRate);
        }
        catch (NumberFormatException e)
        {
            showError("Rate must be a valid number.");
        }
    }

    @FXML private void handleBackButton()
    {
        viewHandler.closePopup();
    }

    private void showError(String message)
    {
        viewModel.errorMessageProperty().set(message);
    }
}
