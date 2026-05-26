package serialutil;

import static serialutil.NormalSerialProtocol.ETX;
import static serialutil.NormalSerialProtocol.STX;
import static serialutil.NormalSerialProtocol.VERSION;

public class NormalSerialPortData {
    private byte stx = STX;
    private byte version = VERSION;
    private byte[] ctrl = new byte[4];
    private byte[] content;
    private byte etx = ETX;
    private byte bcc = 0x00;

    public byte getStx() {
        return stx;
    }

    public void setStx(byte stx) {
        this.stx = stx;
    }

    public byte getVersion() {
        return version;
    }

    public void setVersion(byte version) {
        this.version = version;
    }

    public byte[] getCtrl() {
        return ctrl;
    }

    public void setCtrl(byte[] ctrl) {
        if (ctrl != null && ctrl.length == 4) {
            System.arraycopy(ctrl, 0, this.ctrl, 0, 4);
        }
    }

    public void setCtrlByte(int byteIdx, byte data) {
        if (byteIdx >= 0 && byteIdx < 4) {
            ctrl[byteIdx] = data;
        }
    }

    public byte getCtrlByte(int byteIdx) {
        if (byteIdx >= 0 && byteIdx < 4) {
            return ctrl[byteIdx];
        }
        return 0;
    }

    public byte[] getContent() {
        return content;
    }

    public void setContent(byte[] content) {
        this.content = content;
    }

    public byte getEtx() {
        return etx;
    }

    public void setEtx(byte etx) {
        this.etx = etx;
    }

    public byte getBcc() {
        return bcc;
    }

    public void setBcc(byte bcc) {
        this.bcc = bcc;
    }

    public int getSeq() {
        return ((ctrl[2] << 8) & 0xFF00) + (ctrl[3] & 0xFF);
    }

    public byte[] generateBytes() {
        byte[] contentData = content != null ? content : new byte[0];
        byte[] dataBuffer = new byte[1 + 1 + 4 + 2 + contentData.length + 1 + 1];
        dataBuffer[0] = stx;
        dataBuffer[1] = version;
        System.arraycopy(ctrl, 0, dataBuffer, 2, 4);
        dataBuffer[6] = (byte) ((contentData.length >> 8) & 0xFF);
        dataBuffer[7] = (byte) (contentData.length & 0xFF);
        System.arraycopy(contentData, 0, dataBuffer, 8, contentData.length);
        dataBuffer[8 + contentData.length] = 0x03;

        bcc = 0;
        for (int i = 1; i < dataBuffer.length - 1; i++) {
            bcc ^= dataBuffer[i];
        }
        dataBuffer[dataBuffer.length - 1] = bcc;
        return dataBuffer;
    }
}
