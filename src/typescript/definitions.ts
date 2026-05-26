export type TransType =
  | 'Purchase'
  | 'PreAuth'
  | 'AuthCompletion'
  | 'BalanceInquiry'
  | 'Reversal'
  | 'Refund'
  | 'Settle'
  | 'GetPosInfo'
  | 'QueryTransaction'
  | 'PrintLast'
  | 'PrintTotal'
  | 'PrintDetail'
  | 'PrintParameter'
  | 'VerifyCardPan';

export interface GlobalRequest {
  TransType?: TransType | string;
  TransScheme?: string;
  CallerName?: string;
  TransIndexCode?: string;
  TransAmount?: string;
  OtherAmount?: string;
  TipAmount?: string;
  CurrencyCode?: string;
  ReqTransDate?: string;
  ReqTransTime?: string;
  OriTransIndexCode?: string;
  OriTraceNum?: string;
  OriInvoiceNum?: string;
  OriTransId?: string;
  OriRrn?: string;
  EnableReceipt?: boolean;
  AppendingReceiptInfo?: string;
  SkipConfirmProcedure?: boolean;
}

export interface GlobalResponse {
  TransType?: string;
  TransScheme?: string;
  CallerName?: string;
  TransIndexCode?: string;
  TransResult?: boolean;
  RespCode?: string;
  RespDesc?: string;
  CardNum?: string;
  EntryMode?: number;
  ExpiryDate?: string;
  CardBrand?: string;
  TransAmount?: string;
  OtherAmount?: string;
  TipAmount?: string;
  Balance?: string;
  CurrencyCode?: string;
  DccOriCurrencyCode?: string;
  DccOriAmount?: string;
  DccFee?: string;
  DccExchangeRate?: string;
  DccMarkUp?: string;
  DccFooterText?: string;
  TransDate?: string;
  TransTime?: string;
  CountryCode?: string;
  MID?: string;
  TID?: string;
  MerchantName?: string;
  MerchantAddress?: string;
  TraceNum?: string;
  TransID?: string;
  InvoiceNum?: string;
  RRN?: string;
  AuthCode?: string;
  OriTransIndexCode?: string;
  OriInvoiceNum?: string;
  OriTransId?: string;
  OriRrn?: string;
  EmvAid?: string;
  EmvAppName?: string;
  EmvCryptogram?: string;
  EmvTVR?: string;
  raw?: string;
  success?: boolean;
  message?: string;
}

export interface OpenSerialOptions {
  baudRate?: number;
  /** Cordova native serial open mode: 0=slave, 1=host, 3=cdc */
  mode?: number;
}

export interface InitializeConnectionOptions {
  /** 'serial' (default) or 'socket' */
  mode?: 'serial' | 'socket';
  baudRate?: number;
  /** Host mode etc.; named serialMode to avoid clash with connection mode */
  serialMode?: number;
  ip?: string;
  port?: number;
  timeout?: number;
}

export interface ConnectSocketOptions {
  ip: string;
  port?: number;
  timeout?: number;
}

export interface PackDataOptions {
  content?: string;
  seq?: number;
  ctrl?: number;
  asJson?: boolean;
}

export interface ParseDataOptions {
  hex: string;
}

export interface ParseDataResult {
  parseCode: number;
  content?: string;
  ctrl?: number;
  seq?: number;
}

export interface PackDataResult {
  hex: string;
}

export const TRANS_TYPES = {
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
} as const;

export const CTRL = {
  FROM_CASHIER: 1,
  FROM_POS: 2,
  HANDSHAKE_REQ: 0xf1,
  HANDSHAKE_RESP: 0xf2,
  CANCEL_REQ: 0xc1,
  CANCEL_RESP: 0xc2
} as const;
