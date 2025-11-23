import javafx.application.Application;
import javafx.stage.Stage;

public class TestJavaFX extends Application {
    @Override
    public void start(Stage stage) {
        System.out.println("JavaFX fonctionne !");
        stage.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
