package com.cloudpos.serialsocket.plugin;

import android.content.Context;
import android.util.Log;

import com.cloudpos.DeviceException;
import com.cloudpos.POSTerminal;
import com.cloudpos.serialport.SerialPortDevice;
import com.google.gson.Gson;

import org.json.JSONObject;

import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import serialutil.GlobalRequest;
import serialutil.GlobalResponse;
import serialutil.NormalSerialPortData;
import serialutil.NormalSerialProtocol;
import serialutil.NormalSerialProtocolImpl;

public class SerialSocketManager {

    private static final String TAG = "SerialSocketManager";
    private static final Gson GSON = new Gson();

    private final Context context;
    private final NormalSerialProtocolImpl protocol = new NormalSerialProtocolImpl();
    private final SocketTransport socketTransport = new SocketTransport();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private SerialPortDevice serialDevice;
    private SerialPortReader serialPortReader;
    private boolean serialOpened;
    private int baudRate = 115200;
    private int serialMode = 1;
    private int readTimeout = 6000;
    private int messageSeq = 1;

    public SerialSocketManager(Context context) {
        this.context = context.getApplicationContext();
    }

    public interface OperationCallback {
        void onSuccess(JSONObject result);

        void onError(String message);
    }

    public void openSerial(int baudRate, int mode, OperationCallback callback) {
        executor.execute(() -> {
            try {
                if (serialDevice == null) {
                    serialDevice = (SerialPortDevice) POSTerminal.getInstance(context)
                            .getDevice("cloudpos.device.serialport");
                }
                serialDevice.open(mode);
                serialDevice.changeSerialPortParams(baudRate, 8, 0, 0);
                serialPortReader = new SerialPortReader(serialDevice, readTimeout);
                serialOpened = true;
                this.baudRate = baudRate;
                this.serialMode = mode;
                callback.onSuccess(success("Serial port opened"));
            } catch (DeviceException e) {
                Log.e(TAG, "openSerial failed", e);
                callback.onError(e.getMessage() != null ? e.getMessage() : "openSerial failed");
            }
        });
    }

    public void closeSerial(OperationCallback callback) {
        executor.execute(() -> {
            try {
                if (serialDevice != null) {
                    serialDevice.close();
                }
                serialOpened = false;
                serialDevice = null;
                serialPortReader = null;
                callback.onSuccess(success("Serial port closed"));
            } catch (DeviceException e) {
                callback.onError(e.getMessage() != null ? e.getMessage() : "closeSerial failed");
            }
        });
    }

    public void handshake(OperationCallback callback) {
        executor.execute(() -> {
            try {
                ensureSerialOpen();
                Random random = new Random();
                int randomData = random.nextInt(9999);
                NormalSerialPortData packed = protocol.packData(
                        ByteUtil.int2Bytes(randomData),
                        messageSeq,
                        NormalSerialProtocol.CTRL_HANDSHAKE_REQ);
                writePacked(packed, NormalSerialProtocol.CTRL_HANDSHAKE_REQ);
                String content = readContent();
                callback.onSuccess(jsonOrMessage(content));
            } catch (Exception e) {
                callback.onError(e.getMessage() != null ? e.getMessage() : "handshake failed");
            }
        });
    }

    public void executeTransaction(GlobalRequest request, OperationCallback callback) {
        executor.execute(() -> {
            try {
                ensureSerialOpen();
                byte[] payload = GSON.toJson(request).getBytes();
                NormalSerialPortData packed = protocol.packData(
                        payload,
                        messageSeq,
                        NormalSerialProtocol.CTRL_FROM_CASHIER);
                writePacked(packed, NormalSerialProtocol.CTRL_FROM_CASHIER);
                String content = readContent();
                callback.onSuccess(parseResponseJson(content));
            } catch (Exception e) {
                callback.onError(e.getMessage() != null ? e.getMessage() : "executeTransaction failed");
            }
        });
    }

    public void cancelTransaction(OperationCallback callback) {
        executor.execute(() -> {
            try {
                ensureSerialOpen();
                NormalSerialPortData packed = protocol.packData(
                        null,
                        messageSeq,
                        NormalSerialProtocol.CTRL_CANCEL_REQ);
                writePacked(packed, NormalSerialProtocol.CTRL_CANCEL_REQ);
                callback.onSuccess(success("cancel sent"));
            } catch (Exception e) {
                callback.onError(e.getMessage() != null ? e.getMessage() : "cancelTransaction failed");
            }
        });
    }

    public void connectSocket(String ip, int port, int timeout, OperationCallback callback) {
        socketTransport.configure(ip, port, timeout);
        executor.execute(() -> {
            try {
                socketTransport.connect();
                callback.onSuccess(success("Socket connected"));
            } catch (Exception e) {
                callback.onError(e.getMessage() != null ? e.getMessage() : "connectSocket failed");
            }
        });
    }

    public void disconnectSocket(OperationCallback callback) {
        executor.execute(() -> {
            socketTransport.disconnect();
            callback.onSuccess(success("Socket disconnected"));
        });
    }

    public void socketHandshake(OperationCallback callback) {
        socketTransport.handshakePayloadAsync(new SocketTransport.SocketCallback() {
            @Override
            public void onSuccess(String rawJsonContent) {
                callback.onSuccess(parseResponseJson(rawJsonContent));
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    public void executeSocketTransaction(GlobalRequest request, OperationCallback callback) {
        socketTransport.executeTransactionAsync(request, new SocketTransport.SocketCallback() {
            @Override
            public void onSuccess(String rawJsonContent) {
                callback.onSuccess(parseResponseJson(rawJsonContent));
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    public void socketCancel(OperationCallback callback) {
        socketTransport.cancelAsync(new SocketTransport.SocketCallback() {
            @Override
            public void onSuccess(String rawJsonContent) {
                callback.onSuccess(jsonOrMessage(rawJsonContent));
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    public JSONObject packData(JSONObject options) throws Exception {
        String content = options.optString("content", null);
        int seq = options.optInt("seq", messageSeq);
        int ctrl = options.optInt("ctrl", NormalSerialProtocol.CTRL_FROM_CASHIER);
        byte[] bytes = null;
        if (content != null && !content.isEmpty()) {
            if (options.optBoolean("asJson", true)) {
                bytes = content.getBytes();
            } else {
                bytes = ByteUtil.hexStringToBytes(content);
            }
        }
        NormalSerialPortData packed = protocol.packData(bytes, seq, (byte) ctrl);
        if (packed == null) {
            throw new IllegalStateException("packData returned null");
        }
        JSONObject result = new JSONObject();
        result.put("hex", ByteUtil.toHexString(packed.generateBytes(), 0, packed.generateBytes().length, false));
        return result;
    }

    public JSONObject parseData(JSONObject options) throws Exception {
        String hex = options.getString("hex");
        byte[] data = ByteUtil.hexStringToBytes(hex);
        NormalSerialPortData parsed = new NormalSerialPortData();
        int code = protocol.parseData(data, data.length, parsed);
        JSONObject result = new JSONObject();
        result.put("parseCode", code);
        if (code == NormalSerialProtocol.SUCCESS) {
            byte[] content = parsed.getContent();
            result.put("content", content == null ? "" : new String(content));
            result.put("ctrl", parsed.getCtrlByte(0));
            result.put("seq", parsed.getSeq());
        }
        return result;
    }

    public static GlobalRequest requestFromJson(JSONObject json) {
        GlobalRequest request = new GlobalRequest();
        request.setTransType(json.optString("TransType", json.optString("transType", null)));
        request.setTransScheme(json.optString("TransScheme", json.optString("transScheme", null)));
        request.setCallerName(json.optString("CallerName", json.optString("callerName", null)));
        request.setTransIndexCode(json.optString("TransIndexCode", json.optString("transIndexCode", null)));
        request.setTransAmount(json.optString("TransAmount", json.optString("transAmount", null)));
        request.setOtherAmount(json.optString("OtherAmount", json.optString("otherAmount", null)));
        request.setTipAmount(json.optString("TipAmount", json.optString("tipAmount", null)));
        request.setCurrencyCode(json.optString("CurrencyCode", json.optString("currencyCode", null)));
        request.setReqTransDate(json.optString("ReqTransDate", json.optString("reqTransDate", null)));
        request.setReqTransTime(json.optString("ReqTransTime", json.optString("reqTransTime", null)));
        request.setOriTransIndexCode(json.optString("OriTransIndexCode", json.optString("oriTransIndexCode", null)));
        request.setOriTraceNum(json.optString("OriTraceNum", json.optString("oriTraceNum", null)));
        request.setOriInvoiceNum(json.optString("OriInvoiceNum", json.optString("oriInvoiceNum", null)));
        request.setOriTransId(json.optString("OriTransId", json.optString("oriTransId", null)));
        request.setOriRrn(json.optString("OriRrn", json.optString("oriRrn", null)));
        request.setEnableReceipt(json.optBoolean("EnableReceipt", json.optBoolean("enableReceipt", false)));
        request.setAppendingReceiptInfo(json.optString("AppendingReceiptInfo", json.optString("appendingReceiptInfo", null)));
        request.setSkipConfirmProcedure(json.optBoolean("SkipConfirmProcedure", json.optBoolean("skipConfirmProcedure", false)));
        return request;
    }

    private void ensureSerialOpen() throws DeviceException {
        if (!serialOpened || serialDevice == null) {
            throw new DeviceException("Serial port is not open");
        }
    }

    private void writePacked(NormalSerialPortData packed, byte sendFlag) throws DeviceException {
        byte[] bytes = packed.generateBytes();
        serialPortReader.setSendFlag(sendFlag);
        serialDevice.write(bytes, 0, bytes.length);
        Log.i(TAG, "write: " + ByteUtil.toHexString(bytes, 0, bytes.length, false));
    }

    private String readContent() throws DeviceException {
        byte[] frame = serialPortReader.readFrame();
        if (frame == null) {
            throw new DeviceException("read timeout or invalid frame");
        }
        NormalSerialPortData parsed = new NormalSerialPortData();
        int parseRet = protocol.parseData(frame, frame.length, parsed);
        if (parseRet != NormalSerialProtocol.SUCCESS) {
            throw new DeviceException("parse error: " + parseRet);
        }
        byte[] content = parsed.getContent();
        return content == null ? "" : new String(content);
    }

    private static JSONObject success(String message) {
        try {
            JSONObject json = new JSONObject();
            json.put("success", true);
            json.put("message", message);
            return json;
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    private static JSONObject jsonOrMessage(String content) {
        try {
            if (content != null && content.trim().startsWith("{")) {
                return new JSONObject(content);
            }
            JSONObject json = new JSONObject();
            json.put("raw", content);
            return json;
        } catch (Exception e) {
            try {
                JSONObject json = new JSONObject();
                json.put("raw", content);
                return json;
            } catch (Exception ex) {
                return new JSONObject();
            }
        }
    }

    private static JSONObject parseResponseJson(String content) {
        try {
            if (content == null || content.trim().isEmpty()) {
                return new JSONObject();
            }
            GlobalResponse response = GSON.fromJson(content, GlobalResponse.class);
            return new JSONObject(GSON.toJson(response));
        } catch (Exception e) {
            return jsonOrMessage(content);
        }
    }
}
