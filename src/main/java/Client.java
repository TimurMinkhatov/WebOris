import java.io.*;
import java.net.Socket;

public class Client {
    public static void main(String[] args) {
        try {
            Socket socket = new Socket("127.0.0.1", 8098);
            System.out.println("Подключено к серверу");

            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            BufferedReader systemReader = new BufferedReader(new InputStreamReader(System.in));
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

            String namePrompt = reader.readLine();
            System.out.print(namePrompt);
            String name = systemReader.readLine();
            writer.write(name + "\n");
            writer.flush();

            Thread readerThread = new Thread(new ServerReader(socket));
            readerThread.start();

            String message;
            while ((message = systemReader.readLine()) != null) {
                writer.write(message + "\n");
                writer.flush();
            }

            socket.close();
        } catch (IOException e) {
            System.err.println("Ошибка подключения: " + e.getMessage());
        }
    }

    static class ServerReader implements Runnable {
        private Socket socket;

        public ServerReader(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                String message;
                while ((message = reader.readLine()) != null) {
                    System.out.println(message);
                }
            } catch (IOException e) {
                System.out.println("Отключено от сервера");
            }
        }
    }
}