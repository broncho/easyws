const FRAMEWORK_KINDS = new Set([
  "auth",
  "auth_result",
  "heartbeat",
  "heartbeat_ack",
  "reconnect",
  "close",
  "error",
  "application",
]);

export class EasyWsClient {
  constructor(options) {
    this.url = options.url;
    this.auth = options.auth;
    this.heartbeatIntervalMs = options.heartbeatIntervalMs ?? 15000;
    this.reconnectDelayMs = options.reconnectDelayMs ?? 500;
    this.onBusiness = options.onBusiness ?? (() => {});
    this.onAuth = options.onAuth ?? (() => {});
    this.onHeartbeat = options.onHeartbeat ?? (() => {});
    this.onReconnect = options.onReconnect ?? (() => {});
    this.onError = options.onError ?? (() => {});
    this.onClose = options.onClose ?? (() => {});
    this.socket = null;
    this.sessionId = null;
    this.reconnectToken = null;
    this.subject = null;
    this.heartbeatTimer = null;
    this.closedByUser = false;
    this.reconnecting = false;
    this.pending = new Map();
  }

  connect() {
    this.closedByUser = false;
    this.openSocket(false);
  }

  send(type, payload) {
    this.sendEnvelope({
      kind: "application",
      id: crypto.randomUUID(),
      type,
      payload: payload ?? {},
    });
  }

  close() {
    this.closedByUser = true;
    this.reconnecting = false;
    this.stopHeartbeat();
    if (this.socket && this.socket.readyState === WebSocket.OPEN && this.sessionId) {
      this.sendEnvelope({ kind: "close", id: crypto.randomUUID(), payload: {} });
    }
    if (this.socket) {
      this.socket.close();
    }
  }

  openSocket(reconnecting) {
    const socket = new WebSocket(this.url);
    this.socket = socket;
    this.reconnecting = reconnecting;
    socket.addEventListener("open", () => {
      if (reconnecting && this.sessionId && this.reconnectToken) {
        this.sendEnvelope({
          kind: "reconnect",
          id: crypto.randomUUID(),
          payload: { sessionId: this.sessionId, reconnectToken: this.reconnectToken },
        });
      } else {
        this.sendEnvelope({
          kind: "auth",
          id: crypto.randomUUID(),
          payload: this.auth,
        });
      }
    });
    socket.addEventListener("message", (event) => this.onMessage(event.data));
    socket.addEventListener("close", () => {
      this.stopHeartbeat();
      const willReconnect = !this.closedByUser && this.sessionId && this.reconnectToken;
      let reason = "unexpected";
      if (this.closedByUser) {
        reason = "user";
      } else if (willReconnect) {
        reason = "reconnect";
      }
      this.onClose({ reason });
      if (willReconnect) {
        setTimeout(() => this.openSocket(true), this.reconnectDelayMs);
      }
    });
  }

  onMessage(raw) {
    const message = JSON.parse(raw);
    if (!FRAMEWORK_KINDS.has(message.kind)) {
      return;
    }
    if (message.kind === "auth_result") {
      const payload = message.payload ?? {};
      if (payload.ok) {
        this.sessionId = payload.sessionId;
        this.reconnectToken = payload.reconnectToken;
        this.subject = payload.subject;
        this.startHeartbeat();
      }
      if (this.reconnecting) {
        this.reconnecting = false;
        this.onReconnect(payload);
      } else {
        this.onAuth(payload);
      }
      return;
    }
    if (message.kind === "heartbeat_ack") {
      this.onHeartbeat(message.payload ?? {}, message);
      return;
    }
    if (message.kind === "error") {
      this.onError({
        id: message.replyTo ?? message.id,
        code: message.payload?.code,
        message: message.payload?.message,
      });
      return;
    }
    if (message.kind === "application") {
      this.onBusiness(message);
    }
  }

  sendEnvelope(envelope) {
    if (!this.socket || this.socket.readyState !== WebSocket.OPEN) {
      throw new Error("websocket is not open");
    }
    this.socket.send(JSON.stringify(envelope));
  }

  startHeartbeat() {
    this.stopHeartbeat();
    this.heartbeatTimer = setInterval(() => {
      if (this.socket && this.socket.readyState === WebSocket.OPEN) {
        this.sendEnvelope({ kind: "heartbeat", id: crypto.randomUUID(), payload: {} });
      }
    }, this.heartbeatIntervalMs);
  }

  stopHeartbeat() {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer);
      this.heartbeatTimer = null;
    }
  }
}
