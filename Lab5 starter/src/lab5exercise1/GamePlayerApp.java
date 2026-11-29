package lab5exercise1;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class GamePlayerApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // GamePlayer.fxml sits next to this class in package lab5exercise1
        Parent root =
                FXMLLoader.load(getClass().getResource("GamePlayer.fxml"));

        stage.setTitle("Players and Games");
        stage.setScene(new Scene(root));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
