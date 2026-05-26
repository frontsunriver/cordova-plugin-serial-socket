package com.cloudpos.serialsocket.plugin;

import android.util.Log;

import com.cloudpos.DeviceException;
import com.cloudpos.serialport.SerialPortDevice;
import com.cloudpos.serialport.SerialPortOperationResult;

import serialutil.NormalSerialProtocol;

public class SerialPortReader {

    private static final String TAG = "SerialPortReader";
    public static final int MAX_BUFF_SIZE = 2560;

    private final SerialPortDevice device;
    private final int timeout;
    private byte sendFlag;

    public SerialPortReader(SerialPortDevice device, int timeout) {
        this.device = device;
        this.timeout = timeout;
    }

    public void setSendFlag(byte sendFlag) {
        this.sendFlag = sendFlag;
    }

    public byte[] readFrame() throws DeviceException {
        int ret;
        int length = 0;
        int lenAll = 0;
        byte[] rcv;
        byte[] rcvAll = new byte[MAX_BUFF_SIZE];
        byte[] rcvLen = new byte[2];
        byte[] rcvByte = new byte[1];
        byte bcc = 0;
        byte[] tempData = new byte[MAX_BUFF_SIZE];

        while (true) {
            SerialPortOperationResult serialPortOperationResult =
                    device.waitForRead(rcvByte.length, timeout);
            if (serialPortOperationResult == null || serialPortOperationResult.getDataLength() == 0) {
                ret = -2;
                break;
            }
            rcvByte = serialPortOperationResult.getData();
            ret = serialPortOperationResult.getDataLength();
            if (ret > 0 && rcvByte[0] == 0x02) {
                rcvAll[lenAll++] = rcvByte[0];
                break;
            }
        }

        if (ret <= 0) {
            return null;
        }

        SerialPortOperationResult serialPortOperationResult = device.waitForRead(rcvByte.length, timeout);
        rcvByte = serialPortOperationResult.getData();
        ret = serialPortOperationResult.getDataLength();
        if (ret > 0) {
            rcvAll[lenAll++] = rcvByte[0];
            bcc = rcvByte[0];
        }

        if (ret > 0) {
            for (int i = 0; i < 4; i++) {
                serialPortOperationResult = device.waitForRead(rcvByte.length, timeout);
                rcvByte = serialPortOperationResult.getData();
                ret = serialPortOperationResult.getDataLength();
                if (ret == 0) {
                    break;
                }
                if (i == 0) {
                    if ((sendFlag == NormalSerialProtocol.CTRL_HANDSHAKE_REQ
                            && rcvByte[0] != NormalSerialProtocol.CTRL_HANDSHAKE_RESP)
                            || (sendFlag == NormalSerialProtocol.CTRL_FROM_CASHIER
                            && rcvByte[0] != NormalSerialProtocol.CTRL_FROM_POS)
                            || (sendFlag == NormalSerialProtocol.CTRL_CANCEL_REQ
                            && rcvByte[0] != NormalSerialProtocol.CTRL_CANCEL_RESP)) {
                        return null;
                    }
                }
                rcvAll[lenAll++] = rcvByte[0];
                bcc ^= rcvByte[0];
            }
        }

        if (ret > 0) {
            for (int i = 0; i < 2; i++) {
                serialPortOperationResult = device.waitForRead(rcvByte.length, timeout);
                rcvByte = serialPortOperationResult.getData();
                ret = serialPortOperationResult.getDataLength();
                if (ret == 0) {
                    break;
                }
                rcvAll[lenAll++] = rcvByte[0];
                rcvLen[i] = rcvByte[0];
                bcc ^= rcvByte[0];
            }
        }

        if (ret > 0) {
            length = Integer.parseInt(ByteUtil.toHexString(rcvLen, 0, rcvLen.length, false), 16);
            Log.i(TAG, "read: length " + length);
            if (length > MAX_BUFF_SIZE - lenAll - 2) {
                System.arraycopy(rcvAll, 0, tempData, 0, MAX_BUFF_SIZE);
                rcvAll = new byte[length + 10];
                System.arraycopy(tempData, 0, rcvAll, 0, MAX_BUFF_SIZE);
            }
        }

        if (ret > 0) {
            rcv = new byte[length];
            serialPortOperationResult = device.waitForRead(rcv.length, 45000);
            rcv = serialPortOperationResult.getData();
            ret = serialPortOperationResult.getDataLength();
            if (ret != length) {
                return null;
            }
            if (length > 0) {
                for (int i = 0; i < length; i++) {
                    bcc ^= rcv[i];
                }
            }
            System.arraycopy(rcv, 0, rcvAll, lenAll, length);
            lenAll += length;
        }

        if (ret > 0) {
            for (int i = 0; i < 2; i++) {
                serialPortOperationResult = device.waitForRead(rcvByte.length, timeout);
                rcvByte = serialPortOperationResult.getData();
                ret = serialPortOperationResult.getDataLength();
                if (rcvByte[0] == 0x03 && i == 0) {
                    rcvAll[lenAll++] = rcvByte[0];
                    bcc ^= rcvByte[0];
                } else if (i == 1 && bcc == rcvByte[0]) {
                    Log.i(TAG, "read: BCC verify success");
                    rcvAll[lenAll] = rcvByte[0];
                } else {
                    return null;
                }
            }
        }

        if (ret <= 0) {
            return null;
        }

        byte[] frame = new byte[lenAll + 1];
        System.arraycopy(rcvAll, 0, frame, 0, frame.length);
        return frame;
    }
}
