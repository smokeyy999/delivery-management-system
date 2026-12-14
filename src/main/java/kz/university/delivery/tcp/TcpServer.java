package kz.university.delivery.tcp;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

/** Spring Boot API-ден бөлек жұмыс істейтін шағын TCP демонстрациясы. */
public class TcpServer {

    private static final int PORT = 9090;

    public static void main(String[] args) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("TCP демо-сервері " + PORT + " портында тыңдап тұр.");
            while (true) {
                try (Socket client = serverSocket.accept();
                     BufferedReader input = new BufferedReader(new InputStreamReader(client.getInputStream()));
                     PrintWriter output = new PrintWriter(client.getOutputStream(), true)) {
                    String command = input.readLine();
                    String response = respond(command);
                    output.println(response);
                    System.out.println("Қабылданды: " + command + " | Жіберілді: " + response);
                }
            }
        }
    }

    private static String respond(String command) {
        if (command == null || command.isBlank()) {
            return "ҚАТЕ: команда бос.";
        }
        return switch (command.trim().toUpperCase()) {
            case "PING" -> "PONG";
            case "STATUS" -> "Жеткізу жүйесінің TCP демо-сервері жұмыс істеп тұр.";
            case "HELP" -> "Командалар: PING, STATUS, HELP";
            default -> "ҚАТЕ: белгісіз команда.";
        };
    }
}
