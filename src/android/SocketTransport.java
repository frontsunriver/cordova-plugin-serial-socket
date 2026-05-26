package com.cloudpos.serialsocket.plugin;

import android.util.Log;

import com.google.gson.Gson;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import serialutil.GlobalRequest;
import serialutil.NormalSerialPortData;
import serialutil.NormalSerialProtocol;
import serialutil.NormalSerialProtocolImpl;

public class SocketTransport {

    private static final String TAG = "SocketTransport";
    private static final int MAX_BUFF_SIZE = 1280;
    private static final Gson GSON = new Gson();

    private final NormalSerialProtocolImpl protocol = new NormalSerialProtocolImpl();
    private final ExecutorService executor = Executors.newCachedThreadPool();

    private Socket socket;
    private String ip = "192.168.203.178";
    private int port = 6031;
    private int timeout = 60 * 1000;
    private int messageSeq = 1;

    public void configure(String ip, int port, int timeoutMs) {
        if (ip != null && !ip.isEmpty()) {
            this.ip = ip;
        }
        if (port > 0) {
            this.port = port;
        }
        if (timeoutMs > 0) {
            this.timeout = timeoutMs;
        }
    }

    public String getTarget() {
        return ip + ":" + port;
    }

    public boolean connect() throws IOException {
        if (ip == null || ip.trim().isEmpty()) {
            throw new IOException("POS IP is empty. Set options.ip to the payment terminal IP (not your API server).");
        }
        disconnect();
        Log.i(TAG, "connecting to " + getTarget() + " timeoutMs=" + timeout);
        socket = new Socket();
        socket.setSoTimeout(timeout);
        SocketAddress remoteAddr = new InetSocketAddress(ip.trim(), port);
        try {
            socket.connect(remoteAddr, timeout);
        } catch (IOException e) {
            String detail = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            throw new IOException(
                    "Cannot connect to POS at " + getTarget() + " (" + detail + "). "
                            + "Confirm: (1) POS socket/cashier mode is ON, (2) IP is the terminal listening for connections, "
                            + "(3) port " + port + " is open (demo default 6031).",
                    e);
        }
        Log.i(TAG, "connected to " + getTarget());
        return socket.isConnected();
    }

    public void disconnect() {
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
            Log.e(TAG, "disconnect error", e);
        } finally {
            socket = null;
        }
    }

    public boolean isConnected() {
        return socket != null && socket.isConnected();
    }

    public interface SocketCallback {
        void onSuccess(String rawJsonContent);

        void onError(String message);
    }

    public void handshakeAsync(SocketCallback callback) {
        executor.execute(() -> runExchange(null, NormalSerialProtocol.CTRL_HANDSHAKE_REQ, callback));
    }

    public void executeTransactionAsync(GlobalRequest request, SocketCallback callback) {
        executor.execute(() -> {
            byte[] payload = GSON.toJson(request).getBytes();
            runExchange(payload, NormalSerialProtocol.CTRL_FROM_CASHIER, callback);
        });
    }

    public void cancelAsync(SocketCallback callback) {
        executor.execute(() -> runExchange(null, NormalSerialProtocol.CTRL_CANCEL_REQ, callback));
    }

    private void runExchange(byte[] payload, byte ctrl, SocketCallback callback) {
        try {
            if (!isConnected()) {
                connect();
            }
            NormalSerialPortData packed = protocol.packData(payload, messageSeq, ctrl);
            if (packed == null) {
                callback.onError("packData failed");
                return;
            }
            byte[] request = packed.generateBytes();
            byte[] responseBuffer = new byte[MAX_BUFF_SIZE];

            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            DataInputStream dis = new DataInputStream(socket.getInputStream());
            dos.write(request, 0, request.length);

            int read = dis.read(responseBuffer, 0, MAX_BUFF_SIZE);
            if (read < 0) {
                callback.onError("socket read error");
                return;
            }

            NormalSerialPortData parsed = new NormalSerialPortData();
            int parseRet = protocol.parseData(responseBuffer, read, parsed);
            if (parseRet != NormalSerialProtocol.SUCCESS) {
                callback.onError("parse error code: " + parseRet);
                return;
            }
            byte[] content = parsed.getContent();
            callback.onSuccess(content == null ? "" : new String(content));
        } catch (Exception e) {
            Log.e(TAG, "socket exchange failed", e);
            callback.onError(e.getMessage() != null ? e.getMessage() : "socket exchange failed");
        }
    }

    public byte[] buildHandshakePayload() {
        Random random = new Random();
        int randomData = random.nextInt(9999);
        return ByteUtil.int2Bytes(randomData);
    }

    public void handshakePayloadAsync(SocketCallback callback) {
        executor.execute(() -> runExchange(buildHandshakePayload(), NormalSerialProtocol.CTRL_HANDSHAKE_REQ, callback));
    }
}
