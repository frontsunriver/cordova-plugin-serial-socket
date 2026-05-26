package serialutil;

import java.util.Arrays;

public class NormalSerialProtocolImpl implements NormalSerialProtocol {

    @Override
    public NormalSerialPortData packData(byte[] content, int seq, byte path) {
        if ((path == CTRL_HANDSHAKE_RESP || path == CTRL_HANDSHAKE_REQ)
                && (content == null || content.length != 4)) {
            return null;
        }

        NormalSerialPortData normalSerialPortData = new NormalSerialPortData();
        normalSerialPortData.setCtrlByte(0, path);
        normalSerialPortData.setCtrlByte(2, (byte) ((seq >> 8) & 0xFF));
        normalSerialPortData.setCtrlByte(3, (byte) (seq & 0xFF));
        normalSerialPortData.setContent(content);
        return normalSerialPortData;
    }

    @Override
    public int parseData(byte[] data, int dataLen, NormalSerialPortData normalSerialPortData) {
        int startOffset = 0;
        byte bcc = 0;
        int contentLen;

        if (data == null || data.length < dataLen || dataLen < 10) {
            return ERR_PARSE_LEN;
        }

        while (startOffset < dataLen) {
            if (data[startOffset] == STX) {
                break;
            }
            startOffset++;
        }

        if ((dataLen - startOffset) < 10) {
            return ERR_PARSE_LEN;
        }

        byte[] contentLenBytes = Arrays.copyOfRange(data, startOffset + 6, startOffset + 8);
        contentLen = ((contentLenBytes[0] << 8) & 0xFF00) + (contentLenBytes[1] & 0xFF);
        if ((contentLen + 10) > (dataLen - startOffset)) {
            return ERR_PARSE_LEN;
        }

        if (data[startOffset + 8 + contentLen] != ETX) {
            return ERR_PARSE_ETX;
        }

        for (int i = startOffset + 1; i < startOffset + 8 + contentLen + 1; i++) {
            bcc ^= data[i];
        }

        if (bcc != data[startOffset + 8 + contentLen + 1]) {
            return ERR_PARSE_BCC;
        }

        normalSerialPortData.setVersion(data[startOffset + 1]);
        normalSerialPortData.setCtrl(Arrays.copyOfRange(data, startOffset + 2, startOffset + 6));
        normalSerialPortData.setContent(Arrays.copyOfRange(data, startOffset + 8, startOffset + 8 + contentLen));
        normalSerialPortData.setBcc(bcc);
        return SUCCESS;
    }
}
