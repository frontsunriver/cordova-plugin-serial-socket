# cordova-plugin-serial-socket

Ionic Cordova plugin for CloudPOS **serial** and **socket** POS communication. Ports the `GlobalRequest` / `GlobalResponse` JSON transaction format and `NormalSerialProtocol` framing from the Serial&SocketDemo Android project.

## Features

- Serial port: open, handshake, execute transaction, cancel
- TCP socket: connect, handshake, execute transaction, cancel
- All transaction types: Purchase, Refund, Reversal, PreAuth, Print*, Settle, etc.
- Low-level `packData` / `parseData` helpers
- TypeScript definitions and Angular `@Injectable` wrapper

## Install

### 1. Copy CloudPOS SDK

Place `cloudpossdkV1.6.3.1_Standard.aar` in `cordova-plugin-serial-socket/libs/` (see `libs/README.md`).

### 2. Add plugin to Ionic project

```bash
cd your-ionic-app
ionic cordova plugin add ../Serial&SocketDemo240910/cordova-plugin-serial-socket
# or: npm install ../Serial&SocketDemo240910/cordova-plugin-serial-socket
ionic cordova build android
```

### 3. Angular / Ionic service (optional)

Copy or import from `src/typescript/`:

```typescript
import { SerialSocket, TRANS_TYPES } from 'cordova-plugin-serial-socket/src/typescript';
```

Register in `app.module.ts` providers if not using `providedIn: 'root'`.

## API

| Method | Description |
|--------|-------------|
| `initializeConnection({ mode, ... })` | **Recommended.** Serial: open + handshake; Socket: connect + handshake |
| `closeConnection({ mode })` | Close serial or socket by mode |
| `openSerial({ baudRate, mode })` | Open host serial (mode `1` = host) |
| `closeSerial()` | Close serial |
| `handshake()` | Serial handshake (0xF1) |
| `executeTransaction(request)` | Send JSON `GlobalRequest`, read `GlobalResponse` |
| `cancelTransaction()` | Send cancel (0xC1) |
| `connectSocket({ ip, port, timeout })` | TCP connect (default port 6031) |
| `disconnectSocket()` | Close socket |
| `socketHandshake()` | Socket handshake |
| `executeSocketTransaction(request)` | Socket purchase/other trans |
| `socketCancel()` | Socket cancel |
| `packData` / `parseData` | Protocol encode/decode |

## Transaction request format

```typescript
const request = {
  TransType: 'Purchase',
  CallerName: 'MyApp',
  TransIndexCode: 'ID' + Date.now(),
  CurrencyCode: '0156',
  TransAmount: '100',
  EnableReceipt: true
};

// Serial flow
await serialSocket.openSerial({ baudRate: 115200, mode: 1 });
await serialSocket.handshake();
const response = await serialSocket.executeTransaction(request);

// Socket flow
await serialSocket.connectSocket({ ip: '192.168.1.100', port: 6031 });
await serialSocket.socketHandshake();
const socketResponse = await serialSocket.executeSocketTransaction(request);
```

## Protocol

Framed messages: `STX(0x02) + VER(0x02) + CTRL(4) + LEN(2) + JSON + ETX(0x03) + BCC`.

| CTRL | Value |
|------|-------|
| FROM_CASHIER | 0x01 |
| FROM_POS | 0x02 |
| HANDSHAKE_REQ | 0xF1 |
| HANDSHAKE_RESP | 0xF2 |
| CANCEL_REQ | 0xC1 |
| CANCEL_RESP | 0xC2 |

## Standard Cordova format (`cordova.plugins`)

After `deviceready`, the plugin is available as **`cordova.plugins.SerialSocketPlugin`** (same pattern as `cordova.plugins.DemoPlugin`):

```javascript
document.addEventListener('deviceready', function () {
  // Serial: open port + handshake in one call
  cordova.plugins.SerialSocketPlugin.initializeConnection(
    { mode: 'serial', baudRate: 115200, serialMode: 1 },
    function (handshakeResult) {
      console.log('connected', handshakeResult);

      cordova.plugins.SerialSocketPlugin.executeTransaction(
        {
          TransType: cordova.plugins.SerialSocketPlugin.TRANS_TYPES.Purchase,
          TransIndexCode: 'ID001',
          TransAmount: '100',
          CurrencyCode: '0156',
          EnableReceipt: true
        },
        function (resp) { console.log('purchase ok', resp); },
        function (err) { console.error(err); }
      );
    },
    function (err) { console.error(err); }
  );
});
```

**Socket mode:**

```javascript
cordova.plugins.SerialSocketPlugin.initializeConnection(
  { mode: 'socket', ip: '192.168.203.178', port: 6031 },
  function (result) { /* connected + handshake */ },
  function (err) { console.error(err); }
);
```

## Angular / Ionic (callback style)

```typescript
declare const cordova: Cordova;

ngOnInit() {
  document.addEventListener('deviceready', () => this.startPos(), false);
}

startPos() {
  cordova.plugins.SerialSocketPlugin.initializeConnection(
    { mode: 'serial', baudRate: 115200, serialMode: 1 },
    (res) => console.log(res),
    (err) => console.error(err)
  );
}
```

Add `src/typescript/cordova-plugin.d.ts` to your app `tsconfig.json` `types` or `include` for `CordovaPlugins` typings.

## Angular (Promise wrapper, optional)

```typescript
await this.serialSocket.initializeConnection({ mode: 'serial', baudRate: 115200, serialMode: 1 });
```

## Platform support

- **Android only** (requires CloudPOS SDK on device)
- iOS: not implemented

## License

Apache-2.0
