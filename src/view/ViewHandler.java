package view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Banknote;
import model.BanknoteModel;

public class ViewHandler
{
    private Scene currentScene;
    private Stage stage;
    private Stage popupStage;
    private BanknoteViewModel viewModel;
    private Banknote selectedBanknote;

    public ViewHandler(BanknoteModel modelManager)
    {
        this.viewModel = new BanknoteViewModel(modelManager);
        this.currentScene = new Scene(new Region());
    }

    public void start(Stage primaryStage)
    {
        this.stage = primaryStage;
        openView("manage");
    }

    public void openView(String id)
    {
        switch (id)
        {
            case "manage":
                if (popupStage != null)
                {
                    closePopup();
                    return;
                }
                Region mainRoot = loadManageCollectionView("ManageCollectionView.fxml");
                if (mainRoot == null)
                {
                    return;
                }
                currentScene.setRoot(mainRoot);
                String title = "";
                if (mainRoot.getUserData() != null)
                {
                    title = mainRoot.getUserData().toString();
                }
                stage.setTitle(title);
                stage.setScene(currentScene);
                stage.setWidth(mainRoot.getPrefWidth());
                stage.setHeight(mainRoot.getPrefHeight());
                stage.show();
                break;
            case "add":
                openPopup(loadAddBanknoteView("AddBanknoteView.fxml", null));
                break;
            case "edit":
                openPopup(loadAddBanknoteView("AddBanknoteView.fxml", selectedBanknote));
                break;
            case "convert":
                openPopup(loadConvertCurrencyView("ConvertCurrencyView.fxml"));
                break;
        }
    }

    public void closePopup()
    {
        if (popupStage != null)
        {
            popupStage.close();
            popupStage = null;
        }
    }

    private void openPopup(Region root)
    {
        if (root == null)
        {
            return;
        }
        popupStage = new Stage();
        popupStage.initOwner(stage);
        popupStage.initModality(Modality.WINDOW_MODAL);
        if (root.getUserData() != null)
        {
            popupStage.setTitle(root.getUserData().toString());
        }
        popupStage.setScene(new Scene(root));
        popupStage.setResizable(false);
        popupStage.showAndWait();
        popupStage = null;
        // popups share the error message: don't leave their errors on the main window
        viewModel.errorMessageProperty().set("");
    }

    public Banknote getSelectedBanknote()
    {
        return selectedBanknote;
    }

    public void setSelectedBanknote(Banknote banknote)
    {
        this.selectedBanknote = banknote;
    }

    private Region loadManageCollectionView(String fxmlFile)
    {
        try
        {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource(fxmlFile));
            Region root = loader.load();
            ManageCollectionViewController controller = loader.getController();
            controller.init(this, viewModel);
            return root;
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        return null;
    }

    private Region loadAddBanknoteView(String fxmlFile, Banknote banknoteToEdit)
    {
        try
        {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource(fxmlFile));
            Region root = loader.load();
            AddBanknoteViewController controller = loader.getController();
            controller.init(this, viewModel);
            controller.setBanknoteToEdit(banknoteToEdit);
            return root;
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        return null;
    }

    private Region loadConvertCurrencyView(String fxmlFile)
    {
        try
        {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource(fxmlFile));
            Region root = loader.load();
            ConvertCurrencyViewController controller = loader.getController();
            controller.init(this, viewModel);
            return root;
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        return null;
    }
}