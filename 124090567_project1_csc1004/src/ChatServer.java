import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;

public class ChatServer {
    private static final int PORT = 12345;
    private static final ConcurrentHashMap<String, ClientHandler> clients = new ConcurrentHashMap<>();
    private static final SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
    private static final String LOG_FILE = "chat_log.txt";

    public static void main(String[] args) {
        ExecutorService pool = Executors.newCachedThreadPool();

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("服务器已启动，监听端口：" + PORT);

            // 消息历史记录初始化
            List<String> history = loadChatHistory();

            while (true) {
                Socket clientSocket = serverSocket.accept();
                String userId = generateUserId(); // 提前生成ID
                ClientHandler client = new ClientHandler(clientSocket, history, userId); // 通过构造函数传递
                clients.put(userId, client);
                pool.execute(client);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 生成5位用户ID
    private static String generateUserId() {
        return String.format("%05d", new Random().nextInt(100000));
    }

    // 广播消息
    public static synchronized void broadcast(String message, String senderId) {
        // 记录到文件
        saveToFile(message);

        // 广播给所有客户端
        clients.forEach((id, client) -> {
            if (!id.equals(senderId)) {
                client.sendMessage(message);
            }
        });
    }

    // 加载历史记录
    private static List<String> loadChatHistory() {
        List<String> history = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(LOG_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                history.add(line);
            }
        } catch (IOException e) {
            System.out.println("无历史聊天记录");
        }
        return history;
    }

    // 保存消息到文件
    private static synchronized void saveToFile(String message) {
        try (PrintWriter out = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            out.println(message);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 客户端处理线程
    private static class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String userId;
        private String userName;
        private List<String> history;

        public ClientHandler(Socket socket, List<String> history, String userId) {
            this.socket = socket;
            this.history = history;
            this.userId = userId;
        }

        @Override
        public void run() {
            try {
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                // 发送历史消息
                for (String msg : history) {
                    out.println(msg);
                }

                // 获取用户名
                out.println("请输入用户名：");
                userName = in.readLine();

                // 显示欢迎信息
                String welcomeMsg = String.format("[%s] 用户 %s (%s) 加入了聊天室",
                        sdf.format(new Date()), userName, this.userId);
                broadcast(welcomeMsg, userId);

                // 消息处理循环
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    String formattedMsg = String.format("[%s] %s (%s): %s",
                            sdf.format(new Date()), userName,userId, inputLine);
                    broadcast(formattedMsg, userId);
                }
            } catch (IOException e) {
                System.out.println("用户断开连接");
            } finally {
                try {
                    socket.close();
                    clients.remove(userId);
                    String leaveMsg = String.format("[%s] 用户 %s (%s) 离开了聊天室",
                            sdf.format(new Date()), userName, userId);
                    broadcast(leaveMsg, userId);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        public void sendMessage(String message) {
            out.println(message);
        }
    }
}