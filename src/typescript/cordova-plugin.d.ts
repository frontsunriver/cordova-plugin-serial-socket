import {
  ConnectSocketOptions,
  GlobalRequest,
  GlobalResponse,
  InitializeConnectionOptions,
  OpenSerialOptions,
  PackDataOptions,
  PackDataResult,
  ParseDataOptions,
  ParseDataResult,
  TRANS_TYPES,
  CTRL
} from './definitions';

/** Cordova exec bridge exposed as cordova.plugins.SerialSocketPlugin */
export interface SerialSocketPluginInstance {
  TRANS_TYPES: typeof TRANS_TYPES;
  CTRL: typeof CTRL;

  initializeConnection(
    options: InitializeConnectionOptions,
    success: (result?: GlobalResponse | { success?: boolean; message?: string }) => void,
    error: (message: string) => void
  ): void;

  closeConnection(
    options: { mode?: 'serial' | 'socket' },
    success: (result?: unknown) => void,
    error: (message: string) => void
  ): void;

  openSerial(options: OpenSerialOptions, success: (result: unknown) => void, error: (message: string) => void): void;
  closeSerial(success: (result: unknown) => void, error: (message: string) => void): void;
  handshake(success: (result: GlobalResponse) => void, error: (message: string) => void): void;
  executeTransaction(request: GlobalRequest, success: (result: GlobalResponse) => void, error: (message: string) => void): void;
  cancelTransaction(success: (result: unknown) => void, error: (message: string) => void): void;

  connectSocket(options: ConnectSocketOptions, success: (result: unknown) => void, error: (message: string) => void): void;
  disconnectSocket(success: (result: unknown) => void, error: (message: string) => void): void;
  socketHandshake(success: (result: GlobalResponse) => void, error: (message: string) => void): void;
  executeSocketTransaction(request: GlobalRequest, success: (result: GlobalResponse) => void, error: (message: string) => void): void;
  socketCancel(success: (result: unknown) => void, error: (message: string) => void): void;

  packData(options: PackDataOptions, success: (result: PackDataResult) => void, error: (message: string) => void): void;
  parseData(options: ParseDataOptions, success: (result: ParseDataResult) => void, error: (message: string) => void): void;
}

declare global {
  interface CordovaPlugins {
    SerialSocketPlugin: SerialSocketPluginInstance;
  }
}

export {};
