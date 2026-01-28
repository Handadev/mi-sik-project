/* eslint-disable @typescript-eslint/no-require-imports */
// Polyfill for msw/node - Required for Jest environment
// IMPORTANT: These MUST use require() and be set BEFORE importing undici or msw

const util = require('util')
const { ReadableStream, TransformStream, WritableStream } = require('stream/web')
const { MessageChannel, MessagePort } = require('worker_threads')

// Basic polyfills required by undici
Object.assign(globalThis, {
  TextEncoder: util.TextEncoder,
  TextDecoder: util.TextDecoder,
  ReadableStream,
  TransformStream,
  WritableStream,
  MessageChannel,
  MessagePort,
})

// Fetch polyfills from undici
const undici = require('undici')
Object.assign(globalThis, {
  fetch: undici.fetch,
  Headers: undici.Headers,
  Request: undici.Request,
  Response: undici.Response,
  FormData: undici.FormData,
  File: undici.File,
})

// BroadcastChannel polyfill for MSW
class BroadcastChannelMock {
  onmessage: ((event: unknown) => void) | null = null
  postMessage() {}
  close() {}
  addEventListener() {}
  removeEventListener() {}
}

if (typeof globalThis.BroadcastChannel === 'undefined') {
  ;(globalThis as Record<string, unknown>).BroadcastChannel = BroadcastChannelMock
}

export {}
