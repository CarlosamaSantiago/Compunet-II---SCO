
import java.io.*;
import java.net.*;
import java.util.*;

public class SimpleWebServer {
    public static void main(String[] args) {
        int port = 6789;
        Socket connection;

        try (ServerSocket socket = new ServerSocket(port)) {
            connection = socket.accept();
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String requestLine = reader.readLine();

            StringTokenizer splittedRLine = new StringTokenizer(requestLine);
            if (splittedRLine.nextToken().equals("GET")) {
                String fileName = splittedRLine.nextToken();
                if (fileName.startsWith("/"))
                    fileName = fileName.substring(1);
                File file = new File(fileName);
                FileInputStream inputFile = new FileInputStream(fileName);
                int bytesLength = (int) file.length();
                byte[] fileInBytes = new byte[bytesLength];
                inputFile.read(fileInBytes);

                DataOutputStream writer = new DataOutputStream(connection.getOutputStream());

                writer.writeBytes("HTTP/1.0 200 Document Follows\r\n");
                if (fileName.endsWith(".jpg"))
                    writer.writeBytes("Content-Type: image/jpeg\r\n");
                if (fileName.endsWith(".gif"))
                    writer.writeBytes("Content-Type: image/gif\r\n");
                writer.writeBytes("Content-Length: " + bytesLength + "\r\n");

                
                writer.writeBytes("\r\n");

                writer.write(fileInBytes, 0, bytesLength);

                connection.close();
            } else {
                System.out.println("Bad Request Message");
            }

        } catch (IOException e) {
            System.out.println("Oops! Something went wrong :/");
        }

    }
}