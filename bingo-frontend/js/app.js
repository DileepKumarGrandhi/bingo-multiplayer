(() => {
  let roomCode = null;
  let playerId = null;
  let currentRoom = null;
  let toastTimer = null;

  const $ = id => document.getElementById(id);
  const showToast = message => {
    const toast = $("toast");
    toast.textContent = message;
    toast.classList.add("show");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toast.classList.remove("show"), 2800);
  };
  const getName = () => {
    const name = $("playerName").value.trim();
    if (!name) throw new Error("Please enter your name first.");
    if (name.length > 20) throw new Error("Name must be 20 characters or fewer.");
    return name;
  };
  const enterRoom = (code, id, room) => {
    roomCode = code;
    playerId = id;
    currentRoom = room;
    $("roomCodeLabel").textContent = code;
    $("homeView").classList.add("hidden");
    $("lobbyView").classList.remove("hidden");
    BingoGame.render(room, playerId);
    BingoSocket.connect(code, updatedRoom => {
      currentRoom = updatedRoom;
      BingoGame.render(updatedRoom, playerId);
    });
  };

  $("createBtn").addEventListener("click", async () => {
    try {
      const result = await BingoAPI.createRoom(getName());
      enterRoom(result.roomCode, result.playerId, result.room);
      showToast(`Room ${result.roomCode} created. Invite your friends!`);
    } catch (error) { showToast(error.message); }
  });

  $("joinBtn").addEventListener("click", async () => {
    try {
      const code = $("roomCode").value.trim();
      if (!/^\d{4}$/.test(code)) throw new Error("Enter a valid 4-digit room code.");
      const result = await BingoAPI.joinRoom(code, getName());
      enterRoom(code, result.playerId, result.room);
      showToast("You joined the room!");
    } catch (error) { showToast(error.message); }
  });

  $("copyCodeBtn").addEventListener("click", async () => {
    try {
      await navigator.clipboard.writeText(roomCode);
      showToast("Room code copied!");
    } catch { showToast(`Share this room code: ${roomCode}`); }
  });

  $("startBtn").addEventListener("click", async () => {
    try {
      const result = await BingoAPI.startGame(roomCode, playerId);
      currentRoom = result.room;
      BingoGame.render(currentRoom, playerId);
    } catch (error) { showToast(error.message); }
  });

  $("drawBtn").addEventListener("click", async () => {
    try {
      const result = await BingoAPI.drawNumber(roomCode, playerId);
      currentRoom = result.room;
      BingoGame.render(currentRoom, playerId);
    } catch (error) { showToast(error.message); }
  });

  window.addEventListener("beforeunload", () => BingoSocket.disconnect());
})();
