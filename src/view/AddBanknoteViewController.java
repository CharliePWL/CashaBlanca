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

import java.time.Year;

public class AddBanknoteViewController
{
    @FXML private ComboBox<String> countryBox;
    @FXML private ComboBox<Currency> currencyBox;
    @FXML private TextField denominationField;
    @FXML private ComboBox<Integer> yearBox;
    @FXML private TextField serialField;
    @FXML private ComboBox<String> conditionBox;
    @FXML private TextField estimatedValueField;
    @FXML private TextField signatureField;
    @FXML private TextArea noteField;
    @FXML private Label errorLabel;

    private static final String[] COUNTRY_NAMES = {"Argentina", "Denmark", "France",
            "Germany", "Italy", "Japan", "Mexico", "Spain", "United Kingdom", "United States"};
    private static final String[] COUNTRY_CODES = {"AR", "DK", "FR",
            "DE", "IT", "JP", "MX", "ES", "GB", "US"};
    private static final int FIRST_YEAR = 1900;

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
        conditionBox.setItems(FXCollections.observableArrayList("Very Good", "Good", "Fine", "Poor"));
        countryBox.setItems(FXCollections.observableArrayList(COUNTRY_NAMES));
        for (int year = Year.now().getValue(); year >= FIRST_YEAR; year--)
        {
            yearBox.getItems().add(year);
        }

        viewModel.errorMessageProperty().set("");
        errorLabel.textProperty().bind(viewModel.errorMessageProperty());

        populateFields();
    }

    private void populateFields()
    {
        viewModel.errorMessageProperty().set("");
        if (banknoteToEdit != null)
        {
            String countryName = banknoteToEdit.getCountry().getName();
            if (!countryBox.getItems().contains(countryName))
            {
                countryBox.getItems().add(countryName);
            }
            countryBox.setValue(countryName);
            currencyBox.setValue(banknoteToEdit.getCurrency());
            denominationField.setText(banknoteToEdit.getDenomination().toString());
            yearBox.setValue(banknoteToEdit.getPrintDate().getYear());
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
            countryBox.setValue(null);
            currencyBox.getSelectionModel().selectFirst();
            denominationField.setText("");
            yearBox.setValue(null);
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
            String countryName = countryBox.getValue();
            if (countryName == null)
            {
                showError("Please choose a country.");
                return;
            }
            String isoCode = "";
            for (int i = 0; i < COUNTRY_NAMES.length; i++)
            {
                if (COUNTRY_NAMES[i].equals(countryName))
                {
                    isoCode = COUNTRY_CODES[i];
                }
            }
            Country country = new Country(countryName, isoCode);

            Currency currency = currencyBox.getValue();
            double denomValue = Double.parseDouble(denominationField.getText().trim());
            Denomination denomination = new Denomination(denomValue);

            if (yearBox.getValue() == null)
            {
                showError("Please choose a print year.");
                return;
            }
            Date printDate = new Date(yearBox.getValue());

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
            showError("Denomination and estimated value must be valid numbers.");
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