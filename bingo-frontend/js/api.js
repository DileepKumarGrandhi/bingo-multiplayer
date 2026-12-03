window.BingoAPI = {
  async request(path, options = {}) {
    const response = await fetch(`${window.BINGO_CONFIG.API_BASE_URL}${path}`, {
      ...options,
      headers: { "Content-Type": "application/json", ...(options.headers || {}) }
    });
    const data = await response.json().catch(() => ({}));
    if (!response.ok) throw new Error(data.error || data.message || "Something went wrong.");
    return data;
  },
  createRoom(playerName) {
    return this.request("/api/rooms", { method: "POST", body: JSON.stringify({ playerName }) });
  },
  joinRoom(code, playerName) {
    return this.request(`/api/rooms/${encodeURIComponent(code)}/join`, {
      method: "POST", body: JSON.stringify({ playerName })
    });
  },
  getRoom(code) { return this.request(`/api/rooms/${encodeURIComponent(code)}`); },
  startGame(code, playerId) {
    return this.request(`/api/rooms/${encodeURIComponent(code)}/start`, {
      method: "POST", body: JSON.stringify({ playerId })
    });
  },
  drawNumber(code, playerId) {
    return this.request(`/api/rooms/${encodeURIComponent(code)}/draw`, {
      method: "POST", body: JSON.stringify({ playerId })
    });
  }
};
