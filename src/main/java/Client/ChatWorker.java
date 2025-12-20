package Client;

import javax.swing.*;
import java.io.*;
import java.net.Socket;
import java.util.List;

public class ChatWorker extends SwingWorker<Void, String> {
    private BufferedReader reader;
    private BufferedWriter writer;
    private JTextArea chat;
    private Socket socket;

    public ChatWorker(String host, int port, JTextArea chat) {
        this.chat = chat;
        try {
            socket = new Socket(host, port);
            publish("Подключение установлено");
            this.reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
        } catch (IOException e) {
            publish("Произошла ошибка подключения: " + e.getMessage());
        }
    }

    @Override
    protected Void doInBackground() throws Exception {
        String message;
        while ((message = reader.readLine()) != null) {
            publish(message);
        }
        return null;
    }

    @Override
    protected void process(List<String> chunks) {
        for (String message : chunks) {
            chat.append(message + "\n");
            chat.setCaretPosition(chat.getDocument().getLength());
        }
    }

    public void sendMessage(String message) {
        SwingWorker<Void, Void> sender = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                writer.write(message + "\n");
                writer.flush();
                return null;
            }
        };
        sender.execute();
    }
}