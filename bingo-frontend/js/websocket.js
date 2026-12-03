window.BingoSocket = {
  connection: null,
  connect(roomCode, onUpdate) {
    this.disconnect();
    const url = `${window.BINGO_CONFIG.WS_BASE_URL}/ws?room=${encodeURIComponent(roomCode)}`;
    this.connection = new WebSocket(url);
    this.connection.onmessage = event => {
      try {
        const message = JSON.parse(event.data);
        if (message.type === "ROOM_UPDATE") onUpdate(message.room);
      } catch (error) { console.error("Invalid WebSocket message", error); }
    };
    this.connection.onclose = () => console.info("Bingo room connection closed.");
    this.connection.onerror = () => console.warn("Bingo WebSocket connection issue.");
  },
  disconnect() {
    if (this.connection) {
      this.connection.onclose = null;
      this.connection.close();
      this.connection = null;
    }
  }
};
