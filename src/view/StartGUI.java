package view;

import javafx.application.Application;
import javafx.stage.Stage;
import model.BanknoteModel;
import model.BanknoteModelManager;
import utils.MyFileHandler;

public class StartGUI extends Application
{
    @Override
    public void start(Stage primaryStage)
    {
        BanknoteModel modelManager = new BanknoteModelManager(new MyFileHandler());
        ViewHandler viewHandler = new ViewHandler(modelManager);
        viewHandler.start(primaryStage);
    }
}
