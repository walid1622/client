package client.rmi;

import java.rmi.Naming;
import java.util.List;
import shared.Question;
import server.rmi.ContestService;

public class RmiClient {
    private final String host;
    public RmiClient(String host) { this.host = host; }

    public List<Question> fetchQuestions() throws Exception {
        server.rmi.ContestService svc = (server.rmi.ContestService) Naming.lookup("rmi://" + host + "/ContestService");
        return svc.getQuestions();
    }

    public void register(String clientName) throws Exception {
        server.rmi.ContestService svc = (server.rmi.ContestService) Naming.lookup("rmi://" + host + "/ContestService");
        svc.registerClient(clientName);
    }

    public void sendAnswer(String clientName, int qid, String answer) throws Exception {
        server.rmi.ContestService svc = (server.rmi.ContestService) Naming.lookup("rmi://" + host + "/ContestService");
        svc.sendAnswer(clientName, qid, answer);
    }

    public int getScore(String clientName) throws Exception {
        server.rmi.ContestService svc = (server.rmi.ContestService) Naming.lookup("rmi://" + host + "/ContestService");
        return svc.getScore(clientName);
    }
}
