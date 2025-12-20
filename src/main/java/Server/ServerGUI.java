package Server;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ServerGUI {
    public static final String HOST = "localhost";
    public static final int PORT = 8098;
    public static final List<ClientHandler> CLIENT_LIST = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("Сервер запущен на порту " + PORT);
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket client = serverSocket.accept();
                System.out.println("Присоединился клиент " + client.getInetAddress() + ":" + client.getPort());
                ClientHandler clientHandler = new ClientHandler(client);
                CLIENT_LIST.add(clientHandler);
            }
        } catch (IOException e) {
            System.err.println("Ошибка сервера: " + e.getMessage());
        }
    }

    public static synchronized void broadcast(String message, ClientHandler sender) {
        System.out.println("Рассылка: " + message);
        for (int i = 0; i < CLIENT_LIST.size(); i++) {
            ClientHandler client = CLIENT_LIST.get(i);

            if (!client.send(message)) {
                CLIENT_LIST.remove(i);
                i--;
            }

        }
    }

    public static synchronized void removeClient(ClientHandler client) {
        CLIENT_LIST.remove(client);
        broadcast(client.getClientName() + " покинул чат", null);
    }
}