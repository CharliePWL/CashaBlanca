package view;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import model.Banknote;
import model.Country;
import model.Currency;
import model.Date;
import model.Denomination;
import model.SpecialBanknote;
import model.StandardBanknote;

public class AddBanknoteViewController
{
    @FXML private TextField countryField;
    @FXML private ComboBox<Currency> currencyBox;
    @FXML private TextField denominationField;
    @FXML private TextField yearField;
    @FXML private TextField serialField;
    @FXML private ComboBox<String> conditionBox;
    @FXML private TextField estimatedValueField;
    @FXML private TextField signatureField;
    @FXML private TextArea noteField;
    @FXML private Label errorLabel;

    private BanknoteViewModel viewModel;
    private ViewHandler viewHandler;
    private Banknote banknoteToEdit;

    public AddBanknoteViewController()
    {
    }

    public void init(ViewHandler viewHandler, BanknoteViewModel viewModel)
    {
        this.viewHandler = viewHandler;
        this.viewModel = viewModel;

        currencyBox.setItems(FXCollections.observableArrayList(viewModel.getCurrencies()));
        conditionBox.setItems(FXCollections.observableArrayList("Uncirculated", "Fine", "Good", "Poor"));

        viewModel.errorMessageProperty().set("");
        errorLabel.textProperty().bind(viewModel.errorMessageProperty());

        populateFields();
    }

    private void populateFields()
    {
        viewModel.errorMessageProperty().set("");
        if (banknoteToEdit != null)
        {
            countryField.setText(banknoteToEdit.getCountry().getName());
            currencyBox.setValue(banknoteToEdit.getCurrency());
            denominationField.setText(banknoteToEdit.getDenomination().toString());
            yearField.setText(String.valueOf(banknoteToEdit.getPrintDate().getYear()));
            serialField.setText(banknoteToEdit.getSerialNumber());
            conditionBox.setValue(banknoteToEdit.getCondition());
            estimatedValueField.setText(String.valueOf(banknoteToEdit.getEstimatedValue()));

            if (banknoteToEdit instanceof SpecialBanknote)
            {
                SpecialBanknote special = (SpecialBanknote) banknoteToEdit;
                signatureField.setText(special.getPrintSignature());
                noteField.setText(special.getPersonalNote());
            }
            else
            {
                signatureField.setText("");
                noteField.setText("");
            }
        }
        else
        {
            countryField.setText("");
            currencyBox.getSelectionModel().selectFirst();
            denominationField.setText("");
            yearField.setText("");
            serialField.setText("");
            conditionBox.getSelectionModel().selectFirst();
            estimatedValueField.setText("");
            signatureField.setText("");
            noteField.setText("");
        }
    }

    public void setBanknoteToEdit(Banknote banknote)
    {
        this.banknoteToEdit = banknote;
        populateFields();
    }

    @FXML private void handleAddButton()
    {
        try
        {
            String countryName = countryField.getText().trim();
            String isoCode = countryName.toUpperCase();
            if (countryName.length() >= 2)
            {
                isoCode = countryName.substring(0, 2).toUpperCase();
            }
            Country country = new Country(countryName, isoCode);

            Currency currency = currencyBox.getValue();
            double denomValue = Double.parseDouble(denominationField.getText().trim());
            Denomination denomination = new Denomination(denomValue);

            int year = Integer.parseInt(yearField.getText().trim());
            Date printDate = new Date(year);

            String serial = serialField.getText().trim();
            String condition = conditionBox.getValue();
            double estimatedValue = Double.parseDouble(estimatedValueField.getText().trim());
            String signature = signatureField.getText().trim();
            String note = noteField.getText().trim();

            Banknote newBanknote;
            if (signature.isEmpty() && note.isEmpty())
            {
                newBanknote = new StandardBanknote(serial, estimatedValue, condition,
                        country, denomination, printDate, currency);
            }
            else
            {
                newBanknote = new SpecialBanknote(serial, estimatedValue, condition,
                        country, denomination, printDate, currency, signature, note);
            }

            boolean success;
            if (banknoteToEdit != null)
            {
                success = viewModel.updateBanknote(banknoteToEdit, newBanknote);
            }
            else
            {
                success = viewModel.addBanknote(newBanknote);
            }

            if (success)
            {
                viewModel.selectedBanknoteProperty().set(null);
                viewHandler.setSelectedBanknote(null);
                viewHandler.closePopup();
            }
        }
        catch (NumberFormatException e)
        {
            showError("Denomination, year, and estimated value must be valid numbers.");
        }
        catch (IllegalArgumentException e)
        {
            showError(e.getMessage());
        }
    }

    @FXML private void handleCancelButton()
    {
        viewModel.errorMessageProperty().set("");
        viewModel.selectedBanknoteProperty().set(null);
        viewHandler.setSelectedBanknote(null);
        viewHandler.closePopup();
    }

    private void showError(String message)
    {
        viewModel.errorMessageProperty().set(message);
    }
}
