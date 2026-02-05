package EjServidorWeb;

import java.io.*;
import java.net.*;
import java.util.*;

public class MultiWebServer {
    public static void main(String[] args) {
        int port = 6789;
        Socket connection;
        try (ServerSocket socket = new ServerSocket(port)) {
            while (true) {
                connection = socket.accept();
                Request request = new Request(connection);
                Thread thread = new Thread(request);
                thread.start();
            }
        } catch (IOException e) {
            System.out.println("Oops! Something went wrong :/");
        }

    }
}

final class Request implements Runnable {

    final static String CRLF = "\r\n";
    Socket socket;

    public Request(Socket socket) {
        this.socket = socket;
    }

    public void run() {
        try {
            manage();
        } catch (Exception e) {

        }
    }

    private void manage() throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        DataOutputStream writer = new DataOutputStream(socket.getOutputStream());
        String requestLine = reader.readLine();

        StringTokenizer splittedRLine = new StringTokenizer(requestLine);
        splittedRLine.nextToken();
        String fileName = splittedRLine.nextToken();
        fileName = "." + fileName;

        FileInputStream fis = null;
        boolean fileExists = true;
        try {
            fis = new FileInputStream(fileName);
        } catch (FileNotFoundException e) {
            fileExists = false;
        }

        String statusLine = null;
        String contentTypeLine = null;
        String bodyMessage = null;
        if (fileExists) {
            statusLine = "HTTP/1.0 200 Document Follows\r\n";
            contentTypeLine = "Content-type: " +
                    contentType(fileName) + CRLF;
        } else {
            statusLine = "HTTP/1.0 404 Not Found" + CRLF;
            contentTypeLine = "Content-Type: text/html" + CRLF;
            bodyMessage = "<HTML>" +
                    "<HEAD><TITLE>404 Not Found</TITLE></HEAD>" +
                    "<BODY><b>404</b> Not Found</BODY></HTML>";
        }

        writer.writeBytes(statusLine);

        writer.writeBytes(contentTypeLine);

        writer.writeBytes(CRLF);

        if (fileExists) {
            sendBytes(fis, writer);
            fis.close();
            socket.close();
        } else {
            writer.writeBytes(bodyMessage);
        }
    }

    private static void sendBytes(FileInputStream fis, OutputStream os) throws Exception {
        // Construye un buffer de 1KB para guardar los bytes cuando van hacia el socket.
        byte[] buffer = new byte[1024];
        int bytes = 0;

        // Copia el archivo solicitado hacia el output stream del socket.
        while ((bytes = fis.read(buffer)) != -1) {
            os.write(buffer, 0, bytes);
        }
    }

    private static String contentType(String nombreArchivo){
        if(nombreArchivo.endsWith(".htm") || nombreArchivo.endsWith(".html")) {
                return "text/html";
        }
        return "application/octet-stream";
    }

}
