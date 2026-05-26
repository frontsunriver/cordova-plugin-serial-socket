var exec = require('cordova/exec');

function run(success, error, action, args) {
  exec(success, error, 'SerialSocket', action, args || []);
}

function chain(success, error, steps, index) {
  if (index >= steps.length) {
    if (success) {
      success();
    }
    return;
  }
  steps[index](function (result) {
    if (index === steps.length - 1) {
      if (success) {
        success(result);
      }
    } else {
      chain(success, error, steps, index + 1);
    }
  }, error);
}

var SerialSocketPlugin = {
  TRANS_TYPES: {
    Purchase: 'Purchase',
    PreAuth: 'PreAuth',
    AuthCompletion: 'AuthCompletion',
    BalanceInquiry: 'BalanceInquiry',
    Reversal: 'Reversal',
    Refund: 'Refund',
    Settle: 'Settle',
    GetPosInfo: 'GetPosInfo',
    QueryTransaction: 'QueryTransaction',
    PrintLast: 'PrintLast',
    PrintTotal: 'PrintTotal',
    PrintDetail: 'PrintDetail',
    PrintParameter: 'PrintParameter',
    VerifyCardPan: 'VerifyCardPan'
  },

  CTRL: {
    FROM_CASHIER: 1,
    FROM_POS: 2,
    HANDSHAKE_REQ: 241,
    HANDSHAKE_RESP: 242,
    CANCEL_REQ: 193,
    CANCEL_RESP: 194
  },

  /**
   * Unified connection entry (serial or socket), same style as DemoPlugin.
   * options.mode: 'serial' (default) | 'socket'
   * Serial: { baudRate, serialMode }
   * Socket: { ip, port, timeout }
   */
  initializeConnection: function (options, success, error) {
    options = options || {};
    var mode = (options.mode || 'serial').toLowerCase();

    if (mode === 'socket') {
      chain(success, error, [
        function (next, err) {
          run(next, err, 'connectSocket', [{
            ip: options.ip,
            port: options.port || 6031,
            timeout: options.timeout || 60000
          }]);
        },
        function (next, err) {
          run(next, err, 'socketHandshake', []);
        }
      ], 0);
      return;
    }

    chain(success, error, [
      function (next, err) {
        run(next, err, 'openSerial', [{
          baudRate: options.baudRate || 115200,
          mode: options.serialMode != null ? options.serialMode : 1
        }]);
      },
      function (next, err) {
        run(next, err, 'handshake', []);
      }
    ], 0);
  },

  closeConnection: function (options, success, error) {
    options = options || {};
    var mode = (options.mode || 'serial').toLowerCase();
    if (mode === 'socket') {
      run(success, error, 'disconnectSocket', []);
    } else {
      run(success, error, 'closeSerial', []);
    }
  },

  openSerial: function (options, success, error) {
    run(success, error, 'openSerial', [options || {}]);
  },

  closeSerial: function (success, error) {
    run(success, error, 'closeSerial', []);
  },

  handshake: function (success, error) {
    run(success, error, 'handshake', []);
  },

  executeTransaction: function (request, success, error) {
    run(success, error, 'executeTransaction', [request || {}]);
  },

  cancelTransaction: function (success, error) {
    run(success, error, 'cancelTransaction', []);
  },

  connectSocket: function (options, success, error) {
    run(success, error, 'connectSocket', [options || {}]);
  },

  disconnectSocket: function (success, error) {
    run(success, error, 'disconnectSocket', []);
  },

  socketHandshake: function (success, error) {
    run(success, error, 'socketHandshake', []);
  },

  executeSocketTransaction: function (request, success, error) {
    run(success, error, 'executeSocketTransaction', [request || {}]);
  },

  socketCancel: function (success, error) {
    run(success, error, 'socketCancel', []);
  },

  packData: function (options, success, error) {
    run(success, error, 'packData', [options || {}]);
  },

  parseData: function (options, success, error) {
    run(success, error, 'parseData', [options || {}]);
  }
};

module.exports = SerialSocketPlugin;
