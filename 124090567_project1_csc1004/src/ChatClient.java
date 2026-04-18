import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatClient {
    private static final String SERVER_IP = "localhost";
    private static final int SERVER_PORT = 12345;

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_IP, SERVER_PORT);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            // 消息接收线程
            new Thread(() -> {
                try {
                    String response;
                    while ((response = in.readLine()) != null) {
                        System.out.println(response);
                    }
                } catch (IOException e) {
                    System.out.println("连接已断开");
                }
            }).start();

            // 用户输入处理
            Scanner scanner = new Scanner(System.in);
            while (true) {
                String input = scanner.nextLine();

                // 本地预处理特殊命令
                if (input.startsWith("#search ") || input.startsWith("[print-receiver]:")) {
                    out.println(input);
                } else {
                    out.println(input);
                }
            }
        } catch (IOException e) {
            System.out.println("无法连接服务器");
        }
    }
}