import { Injectable } from '@angular/core';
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
import type { SerialSocketPluginInstance } from './cordova-plugin';

function getPlugin(): SerialSocketPluginInstance {
  if (typeof cordova === 'undefined' || !cordova.plugins?.SerialSocketPlugin) {
    throw new Error(
      'cordova.plugins.SerialSocketPlugin is not available. Wait for deviceready and install cordova-plugin-serial-socket.'
    );
  }
  return cordova.plugins.SerialSocketPlugin;
}

function promisify<T>(run: (ok: (v: T) => void, err: (e: string) => void) => void): Promise<T> {
  return new Promise((resolve, reject) => {
    run(resolve, (message) => reject(new Error(message)));
  });
}

/**
 * Optional Angular wrapper. Prefer calling cordova.plugins.SerialSocketPlugin directly
 * inside deviceready if you want the standard Cordova callback style.
 */
@Injectable({ providedIn: 'root' })
export class SerialSocket {
  readonly TRANS_TYPES = TRANS_TYPES;
  readonly CTRL = CTRL;

  /** Access native plugin: cordova.plugins.SerialSocketPlugin */
  get native(): SerialSocketPluginInstance {
    return getPlugin();
  }

  initializeConnection(options: InitializeConnectionOptions = {}): Promise<GlobalResponse | { success?: boolean; message?: string }> {
    return promisify((ok, err) => getPlugin().initializeConnection(options, ok, err));
  }

  closeConnection(options: { mode?: 'serial' | 'socket' } = {}): Promise<unknown> {
    return promisify((ok, err) => getPlugin().closeConnection(options, ok, err));
  }

  openSerial(options: OpenSerialOptions = {}): Promise<{ success: boolean; message: string }> {
    return promisify((ok, err) => getPlugin().openSerial(options, ok, err));
  }

  closeSerial(): Promise<{ success: boolean; message: string }> {
    return promisify((ok, err) => getPlugin().closeSerial(ok, err));
  }

  handshake(): Promise<GlobalResponse> {
    return promisify((ok, err) => getPlugin().handshake(ok, err));
  }

  executeTransaction(request: GlobalRequest): Promise<GlobalResponse> {
    return promisify((ok, err) => getPlugin().executeTransaction(request, ok, err));
  }

  cancelTransaction(): Promise<unknown> {
    return promisify((ok, err) => getPlugin().cancelTransaction(ok, err));
  }

  connectSocket(options: ConnectSocketOptions): Promise<{ success: boolean; message: string }> {
    return promisify((ok, err) => getPlugin().connectSocket(options, ok, err));
  }

  disconnectSocket(): Promise<{ success: boolean; message: string }> {
    return promisify((ok, err) => getPlugin().disconnectSocket(ok, err));
  }

  socketHandshake(): Promise<GlobalResponse> {
    return promisify((ok, err) => getPlugin().socketHandshake(ok, err));
  }

  executeSocketTransaction(request: GlobalRequest): Promise<GlobalResponse> {
    return promisify((ok, err) => getPlugin().executeSocketTransaction(request, ok, err));
  }

  socketCancel(): Promise<unknown> {
    return promisify((ok, err) => getPlugin().socketCancel(ok, err));
  }

  packData(options: PackDataOptions): Promise<PackDataResult> {
    return promisify((ok, err) => getPlugin().packData(options, ok, err));
  }

  parseData(options: ParseDataOptions): Promise<ParseDataResult> {
    return promisify((ok, err) => getPlugin().parseData(options, ok, err));
  }

  buildPurchaseRequest(overrides: Partial<GlobalRequest> = {}): GlobalRequest {
    return {
      TransType: TRANS_TYPES.Purchase,
      CallerName: 'IonicApp',
      TransIndexCode: 'ID' + Date.now(),
      CurrencyCode: '0156',
      TransAmount: '100',
      EnableReceipt: true,
      ...overrides
    };
  }
}
