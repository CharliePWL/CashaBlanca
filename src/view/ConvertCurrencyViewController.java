package view;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import model.Currency;

import java.util.ArrayList;
import java.util.Locale;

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
    private String displayedRateText;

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
        displayedRateText = null;
        rateField.setText("");
        if (from != null && to != null)
        {
            try
            {
                // Locale.US: always a dot as decimal separator, which parseDouble expects
                displayedRateText = String.format(Locale.US, "%.4f",
                        viewModel.getExchangeRate(from, to));
                rateField.setText(displayedRateText);
            }
            catch (IllegalArgumentException e)
            {
                showError(e.getMessage());
            }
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
            String rateText = rateField.getText().trim();
            if (rateText.equals(displayedRateText))
            {
                // the field shows a rounded rate: saving it as-is would change the real rate
                showError("Type a new rate first.");
                return;
            }
            Currency from = fromCurrencyBox.getValue();
            Currency to = toCurrencyBox.getValue();
            double newRate = Double.parseDouble(rateText.replace(',', '.'));
            if (viewModel.updateExchangeRate(from, to, newRate))
            {
                updateRateField();
            }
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
