package kz.university.delivery.tcp;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/** TcpServer серверіне қосылып, бір жол жібереді және сервер жауабын көрсетеді. */
public class TcpClient {

    private static final String HOST = "localhost";
    private static final int PORT = 9090;

    public static void main(String[] args) throws IOException {
        String message = args.length == 0 ? "PING" : String.join(" ", args);
        try (Socket socket = new Socket(HOST, PORT);
             PrintWriter output = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            output.println(message);
            System.out.println("Сервер жауабы: " + input.readLine());
        }
    }
}
