package view;

import javafx.application.Application;
import javafx.stage.Stage;
import model.BanknoteModelManager;
import model.BanknoteModelManagerImpl;
import utils.MyFileHandler;

public class StartGUI extends Application
{
    @Override
    public void start(Stage primaryStage)
    {
        BanknoteModelManager modelManager = new BanknoteModelManagerImpl(new MyFileHandler());
        ViewHandler viewHandler = new ViewHandler(modelManager);
        viewHandler.start(primaryStage);
    }
}
