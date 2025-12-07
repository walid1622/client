package client.ui;

import client.rmi.RmiClient;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import shared.Question;

import java.util.List;

public class ContestController {
    public static void openContest(String clientName, String host, List<Question> questions) throws Exception {
        Stage stage = new Stage();
        VBox root = new VBox(8);
        Label title = new Label("Contest - " + clientName);
        root.getChildren().add(title);
        RmiClient rc = new RmiClient(host);
        for (Question q : questions) {
            Label qLabel = new Label(q.getId() + ". " + q.getQuestionText());
            TextField tf = new TextField();
            Button submit = new Button("Submit");
            submit.setOnAction(ev -> {
                try {
                    rc.sendAnswer(clientName, q.getId(), tf.getText());
                } catch (Exception ex) { ex.printStackTrace(); }
            });
            root.getChildren().addAll(qLabel, tf, submit);
        }
        Scene scene = new Scene(root, 600, 500);
        stage.setScene(scene);
        stage.setTitle("SyncCenter Contest - " + clientName);
        stage.show();
    }
}
