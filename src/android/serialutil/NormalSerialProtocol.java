package serialutil;

public interface NormalSerialProtocol extends SerialProtocol {

    int SUCCESS = 0;
    int ERR_PARSE_STX = -1;
    int ERR_PARSE_ETX = -2;
    int ERR_PARSE_BCC = -3;
    int ERR_PARSE_LEN = -4;

    byte STX = 0x02;
    byte ETX = 0x03;
    byte VERSION = 0x02;

    byte CTRL_FROM_CASHIER = 0x01;
    byte CTRL_FROM_POS = 0x02;
    byte CTRL_HANDSHAKE_REQ = (byte) 0xF1;
    byte CTRL_HANDSHAKE_RESP = (byte) 0xF2;
    byte CTRL_CANCEL_REQ = (byte) 0xC1;
    byte CTRL_CANCEL_RESP = (byte) 0xC2;

    NormalSerialPortData packData(byte[] content, int seq, byte path);

    int parseData(byte[] data, int dataLen, NormalSerialPortData normalSerialPortData);
}
