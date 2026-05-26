package com.cloudpos.serialsocket.plugin;

import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaPlugin;
import org.apache.cordova.PluginResult;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import serialutil.GlobalRequest;

public class SerialSocketPlugin extends CordovaPlugin {

    private SerialSocketManager manager;

    @Override
    protected void pluginInitialize() {
        manager = new SerialSocketManager(cordova.getActivity());
    }

    @Override
    public boolean execute(String action, JSONArray args, CallbackContext callbackContext) throws JSONException {
        switch (action) {
            case "openSerial":
                openSerial(args.optJSONObject(0), callbackContext);
                return true;
            case "closeSerial":
                closeSerial(callbackContext);
                return true;
            case "handshake":
                handshake(callbackContext);
                return true;
            case "executeTransaction":
                executeTransaction(args.optJSONObject(0), callbackContext);
                return true;
            case "cancelTransaction":
                cancelTransaction(callbackContext);
                return true;
            case "connectSocket":
                connectSocket(args.optJSONObject(0), callbackContext);
                return true;
            case "disconnectSocket":
                disconnectSocket(callbackContext);
                return true;
            case "socketHandshake":
                socketHandshake(callbackContext);
                return true;
            case "executeSocketTransaction":
                executeSocketTransaction(args.optJSONObject(0), callbackContext);
                return true;
            case "socketCancel":
                socketCancel(callbackContext);
                return true;
            case "packData":
                packData(args.optJSONObject(0), callbackContext);
                return true;
            case "parseData":
                parseData(args.optJSONObject(0), callbackContext);
                return true;
            default:
                return false;
        }
    }

    private void openSerial(JSONObject options, CallbackContext callbackContext) {
        int baudRate = options != null ? options.optInt("baudRate", 115200) : 115200;
        int mode = options != null ? options.optInt("mode", 1) : 1;
        manager.openSerial(baudRate, mode, wrap(callbackContext));
    }

    private void closeSerial(CallbackContext callbackContext) {
        manager.closeSerial(wrap(callbackContext));
    }

    private void handshake(CallbackContext callbackContext) {
        manager.handshake(wrap(callbackContext));
    }

    private void executeTransaction(JSONObject requestJson, CallbackContext callbackContext) {
        GlobalRequest request = SerialSocketManager.requestFromJson(requestJson != null ? requestJson : new JSONObject());
        manager.executeTransaction(request, wrap(callbackContext));
    }

    private void cancelTransaction(CallbackContext callbackContext) {
        manager.cancelTransaction(wrap(callbackContext));
    }

    private void connectSocket(JSONObject options, CallbackContext callbackContext) {
        String ip = options != null ? options.optString("ip", "").trim() : "";
        int port = options != null ? options.optInt("port", 6031) : 6031;
        int timeout = options != null ? options.optInt("timeout", 60000) : 60000;
        if (ip.isEmpty()) {
            callbackContext.error("connectSocket requires options.ip (POS terminal IP).");
            return;
        }
        manager.connectSocket(ip, port, timeout, wrap(callbackContext));
    }

    private void disconnectSocket(CallbackContext callbackContext) {
        manager.disconnectSocket(wrap(callbackContext));
    }

    private void socketHandshake(CallbackContext callbackContext) {
        manager.socketHandshake(wrap(callbackContext));
    }

    private void executeSocketTransaction(JSONObject requestJson, CallbackContext callbackContext) {
        GlobalRequest request = SerialSocketManager.requestFromJson(requestJson != null ? requestJson : new JSONObject());
        manager.executeSocketTransaction(request, wrap(callbackContext));
    }

    private void socketCancel(CallbackContext callbackContext) {
        manager.socketCancel(wrap(callbackContext));
    }

    private void packData(JSONObject options, CallbackContext callbackContext) {
        cordova.getThreadPool().execute(() -> {
            try {
                JSONObject result = manager.packData(options != null ? options : new JSONObject());
                callbackContext.success(result);
            } catch (Exception e) {
                callbackContext.error(e.getMessage());
            }
        });
    }

    private void parseData(JSONObject options, CallbackContext callbackContext) {
        cordova.getThreadPool().execute(() -> {
            try {
                JSONObject result = manager.parseData(options != null ? options : new JSONObject());
                callbackContext.success(result);
            } catch (Exception e) {
                callbackContext.error(e.getMessage());
            }
        });
    }

    private SerialSocketManager.OperationCallback wrap(CallbackContext callbackContext) {
        return new SerialSocketManager.OperationCallback() {
            @Override
            public void onSuccess(JSONObject result) {
                PluginResult pluginResult = new PluginResult(PluginResult.Status.OK, result);
                callbackContext.sendPluginResult(pluginResult);
            }

            @Override
            public void onError(String message) {
                callbackContext.error(message != null ? message : "Unknown error");
            }
        };
    }
}
