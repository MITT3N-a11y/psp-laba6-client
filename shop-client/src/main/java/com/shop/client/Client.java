package com.shop.client;

import com.shop.enums.Operation;
import com.shop.network.Request;
import com.shop.network.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ResourceBundle;

public class Client {
    private static final Logger logger = LogManager.getLogger(Client.class);
    private Socket socket;
    private ObjectOutputStream output;
    private ObjectInputStream input;

    public void connect() throws Exception {
        ResourceBundle bundle = ResourceBundle.getBundle("client");
        String host = bundle.getString("SERVER_HOST");
        int port = Integer.parseInt(bundle.getString("SERVER_PORT"));
        socket = new Socket(host, port);
        output = new ObjectOutputStream(socket.getOutputStream());
        input = new ObjectInputStream(socket.getInputStream());
        logger.info("Connected to server {}:{}", host, port);
    }

    public Response sendRequest(Operation operation, Object data) throws Exception {
        Request request = new Request(operation, data);
        output.writeObject(request);
        output.flush();
        return (Response) input.readObject();
    }

    public void disconnect() {
        try {
            sendRequest(Operation.DISCONNECT, null);
            socket.close();
            logger.info("Disconnected from server");
        } catch (Exception e) {
            logger.error("Error disconnecting", e);
        }
    }
}