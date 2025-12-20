package Server;

import java.io.*;
import java.net.Socket;

public class ClientHandler extends Thread {
    private Socket socket;
    private BufferedReader reader;
    private BufferedWriter writer;
    private String clientName;

    public ClientHandler(Socket clientSocket) throws IOException {
        this.socket = clientSocket;
        this.reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        this.writer = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()));
        this.clientName = "Клиент-" + clientSocket.getPort();
        start();
    }

    @Override
    public void run() {
        String message;
        try {
            writer.write("Введите ваше имя: \n");
            writer.flush();
            clientName = reader.readLine().trim();
            writer.write("Добро пожаловать в чат, " + clientName + "!\n");
            writer.flush();

            ServerGUI.broadcast(clientName + " присоединился к чату", this);

            while (true) {
                message = reader.readLine();

                if (message == null || message.equalsIgnoreCase("/exit")) {
                    break;
                }

                if (message.trim().isEmpty()) {
                    continue;
                }

                String formattedMessage = clientName + ": " + message;
                System.out.println(formattedMessage);
                ServerGUI.broadcast(formattedMessage, this);
            }
        } catch (IOException e) {
            System.out.println("Клиент " + clientName + " отключился");
        } finally {
            try {
                ServerGUI.removeClient(this);
                socket.close();
                System.out.println("Клиент " + clientName + " отключен");
            } catch (IOException e) {
                System.err.println("Ошибка при закрытии сокета: " + e.getMessage());
            }
        }
    }

    public boolean send(String message) {
        try {
            writer.write(message + "\n");
            writer.flush();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public String getClientName() {
        return clientName;
    }
}