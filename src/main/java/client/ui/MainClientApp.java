package main.java.client.ui;

import client.rmi.RmiClient;
import client.udp.UdpClockListener;
import shared.Question;

import java.util.List;
import java.util.Scanner;

public class MainClientApp {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try {
            // Collecte des informations
            System.out.println("=== SyncCenter Contest - Client ===");
            System.out.print("Nom du centre (ex: CentreA): ");
            String name = scanner.nextLine().trim();

            System.out.print("Host RMI/UDP (ex: localhost): ");
            String host = scanner.nextLine().trim();

            System.out.print("Offset UTC (ex: 1 pour UTC+1): ");
            int offset = Integer.parseInt(scanner.nextLine().trim());

            // Requête UDP pour obtenir l'heure de début
            System.out.println("\n[UDP] Demande de l'heure de début...");
            String startTime = UdpClockListener.requestStartTime(host, name, offset);
            System.out.println("Serveur → " + startTime);

            // Connexion RMI et enregistrement
            System.out.println("\n[RMI] Connexion au serveur...");
            RmiClient rmiClient = new RmiClient(host);
            rmiClient.register(name);
            System.out.println("✓ Enregistrement réussi!");

            // Récupération des questions
            System.out.println("\n[RMI] Récupération des questions...");
            List<Question> questions = rmiClient.fetchQuestions();
            System.out.println("✓ " + questions.size() + " questions chargées\n");

            // Boucle de réponses
            System.out.println("=== Début du concours ===\n");
            for (Question q : questions) {
                System.out.println("Question " + q.getId() + ": " + q.getQuestionText());
                System.out.print("Votre réponse: ");
                String answer = scanner.nextLine().trim();

                // Envoi de la réponse
                rmiClient.sendAnswer(name, q.getId(), answer);
                System.out.println("✓ Réponse envoyée\n");
            }

            // Affichage du score final
            System.out.println("=== Fin du concours ===");
            int score = rmiClient.getScore(name);
            System.out.println("Votre score: " + score + "/" + questions.size());

            System.out.println("\nMerci d'avoir participé!");

        } catch (Exception e) {
            System.err.println("Erreur: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
}