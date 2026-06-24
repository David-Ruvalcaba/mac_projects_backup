const express = require("express");
const http = require("http");
const cors = require("cors");
const { Server } = require("socket.io");

const app = express();
app.use(express.json());
app.use(cors({
  origin: ["http://localhost:3000", "http://localhost:5173"],
  methods: ["GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"],
  allowedHeaders: ["Content-Type", "Authorization"],
  credentials: true,
}));

const server = http.createServer(app);
const io = new Server(server, {
  cors: {
    origin: ["http://localhost:3000", "http://localhost:5173"],
    methods: ["GET", "POST"],
    credentials: true,
  }
});
// --- Digital twin store ---
/** Machine shape:
 * { id, name, station, status, tempC, rpm, lastHeartbeat, errorCode, defectsToday }
 */
const machines = new Map();
[
  { id: "M-101", name: "Body Weld A", station: "WELD-01" },
  { id: "M-102", name: "Body Weld B", station: "WELD-02" },
  { id: "M-201", name: "Paint Bot 1", station: "PAINT-01" },
  { id: "M-301", name: "Final Torque", station: "ASSY-07" }
].forEach(m => machines.set(m.id, {
  ...m,
  status: "RUNNING",
  tempC: 45,
  rpm: 1200,
  lastHeartbeat: Date.now(),
  errorCode: null,
  defectsToday: 0
}));

// --- Simple simulator ---
function jitter(val, min, max, step=1){
  const next = val + (Math.random() < 0.5 ? -step : step) * (1 + Math.random());
  return Math.max(min, Math.min(max, next));
}

function tick() {
  for (const [id, m] of machines) {
    const now = Date.now();
    const next = { ...m };
    next.tempC = jitter(m.tempC, 20, 95, 2.5);
    next.rpm   = Math.round(jitter(m.rpm, 0, 3000, 50));
    next.lastHeartbeat = now;

    // naive fault injection
    if (Math.random() < 0.01 || next.tempC > 85) {
      next.status = "FAULT";
      next.errorCode = next.tempC > 85 ? "OVERHEAT" : "UNKNOWN";
      next.defectsToday += 1;
      io.emit("event", { type: "ANOMALY", id, errorCode: next.errorCode, at: now });
    } else if (next.status === "FAULT" && Math.random() < 0.25) {
      next.status = "RUNNING";
      next.errorCode = null;
    }

    machines.set(id, next);

    // stream delta telemetry
    io.emit("telemetry", {
      id,
      tempC: next.tempC,
      rpm: next.rpm,
      status: next.status,
      errorCode: next.errorCode,
      lastHeartbeat: next.lastHeartbeat,
      defectsToday: next.defectsToday
    });
  }
}
setInterval(tick, 1000);

// REST: snapshots
app.get("/api/machines", (req, res) => {
  res.json(Array.from(machines.values()));
});

app.get("/api/machines/:id", (req, res) => {
  const m = machines.get(req.params.id);
  if (!m) return res.status(404).json({ error: "Not found" });
  res.json(m);
});

// Command endpoint: pause/resume
app.post("/api/machines/:id/command", (req, res) => {
  const m = machines.get(req.params.id);
  if (!m) return res.status(404).json({ error: "Not found" });
  const { action } = req.body;
  if (action === "pause") m.status = "PAUSED";
  if (action === "resume") m.status = "RUNNING";
  machines.set(m.id, m);
  io.emit("commandAck", { id: m.id, action, at: Date.now() });
  res.json({ ok: true });
});

io.on("connection", socket => {
  // send a full snapshot on connect (handy for initial paint)
  socket.emit("snapshot", Array.from(machines.values()));
});

const PORT = 4000;
server.listen(PORT, () => console.log(`Twin server on http://localhost:${PORT}`));
