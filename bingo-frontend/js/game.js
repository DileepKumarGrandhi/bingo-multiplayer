window.BingoGame = {
  render(room, currentPlayerId) {
    if (!room) return;
    const players = Object.values(room.players || {});
    const me = players.find(player => player.id === currentPlayerId);
    document.getElementById("playerCount").textContent = `${players.length}/10`;
    document.getElementById("playerList").innerHTML = players.map((player, index) => `
      <li><span class="avatar">${escapeHtml(player.name.charAt(0).toUpperCase())}</span>
      <span>${escapeHtml(player.name)}${player.id === currentPlayerId ? " (you)" : ""}</span>
      ${player.id === room.hostPlayerId ? '<span class="host-tag">HOST</span>' : ""}
      </li>`).join("");

    const isHost = room.hostPlayerId === currentPlayerId;
    const startBtn = document.getElementById("startBtn");
    startBtn.disabled = !isHost || players.length < 2 || room.started;
    startBtn.textContent = room.started ? "Game started" : "Start game →";
    document.getElementById("hostHint").textContent = isHost
      ? (players.length < 2 ? "Waiting for at least one more player." : "You're the host. Start when everyone is ready.")
      : "Waiting for the host to start the game.";

    if (room.started) {
      document.getElementById("lobbyView").classList.add("hidden");
      document.getElementById("gameView").classList.remove("hidden");
      document.getElementById("gameRoomCode").textContent = room.code;
      document.getElementById("playerLabel").textContent = me ? `Playing as ${me.name}` : "";
      this.renderBoard(me);
      this.renderCalled(room.calledNumbers || []);
      const latest = (room.calledNumbers || []).slice(-1)[0];
      document.getElementById("latestNumber").textContent = latest ? this.formatNumber(latest) : "—";
      document.getElementById("latestLabel").textContent = latest ? "Number called!" : "Waiting for host to draw";
      document.getElementById("calledCount").textContent = (room.calledNumbers || []).length;
      const drawBtn = document.getElementById("drawBtn");
      drawBtn.disabled = !isHost || !!room.winnerPlayerId || (room.calledNumbers || []).length >= 75;
      drawBtn.textContent = room.winnerPlayerId ? "Game over" : "Draw next number";
      document.getElementById("drawHint").textContent = isHost ? "Only you can draw numbers." : "The host is drawing numbers.";
      document.getElementById("gameStatus").textContent = room.winnerPlayerId ? "Game finished" : "Game in progress";

      const winner = players.find(player => player.id === room.winnerPlayerId);
      const banner = document.getElementById("winnerBanner");
      if (winner) {
        banner.textContent = `🎉 ${winner.name} wins! Bingo!`;
        banner.classList.remove("hidden");
      } else banner.classList.add("hidden");
    } else {
      document.getElementById("lobbyView").classList.remove("hidden");
      document.getElementById("gameView").classList.add("hidden");
    }
  },
  renderBoard(player) {
    const board = document.getElementById("bingoBoard");
    if (!player) { board.innerHTML = ""; return; }
    const marked = new Set(player.card.marked || []);
    board.innerHTML = (player.card.numbers || []).flat().map(number => {
      const free = number === 0;
      const isMarked = free || marked.has(number);
      return `<div class="bingo-cell ${free ? "free" : ""} ${isMarked ? "marked" : ""}">${free ? "FREE" : number}</div>`;
    }).join("");
  },
  renderCalled(numbers) {
    document.getElementById("calledNumbers").innerHTML = numbers.length
      ? numbers.map(number => `<span class="called-number">${this.formatNumber(number)}</span>`).join("")
      : '<span class="hint">Numbers will appear here.</span>';
  },
  formatNumber(number) {
    const letter = number <= 15 ? "B" : number <= 30 ? "I" : number <= 45 ? "N" : number <= 60 ? "G" : "O";
    return `${letter}-${number}`;
  }
};

function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, char => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
  })[char]);
}
