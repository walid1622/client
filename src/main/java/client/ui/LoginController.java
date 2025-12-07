package client.ui;

import client.rmi.RmiClient;
import client.udp.UdpClockListener;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import shared.Question;

import java.util.List;

public class LoginController {
    @FXML public TextField tfName;
    @FXML public TextField tfHost;
    @FXML public TextField tfOffset;
    @FXML public Label lblStatus;

    @FXML
    public void onConnect(ActionEvent e) {
        try {
            String name = tfName.getText().trim();
            String host = tfHost.getText().trim();
            int offset = Integer.parseInt(tfOffset.getText().trim());
            // UDP request
            String resp = UdpClockListener.requestStartTime(host, name, offset);
            lblStatus.setText(resp);
            // RMI register and fetch questions
            RmiClient rc = new RmiClient(host);
            rc.register(name);
            List<Question> qs = rc.fetchQuestions();
            ContestController.openContest(name, host, qs);
            // close login window
            ((javafx.stage.Stage) tfName.getScene().getWindow()).close();
        } catch (Exception ex) {
            ex.printStackTrace();
            lblStatus.setText("Erreur: " + ex.getMessage());
        }
    }
}
