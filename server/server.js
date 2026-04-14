// server.js
const express = require("express");
const http = require("http");
const { Server } = require("socket.io");
const bodyParser = require("body-parser");
const { v4: uuidv4 } = require("uuid"); // Import UUID generator
const { initDb, query } = require("./db");
require("dotenv").config();

const app = express();
const httpServer = http.createServer(app);
const io = new Server(httpServer, {
  cors: {
    origin: "*",
    methods: ["GET", "POST", "PUT", "DELETE"],
  },
});

const PORT = process.env.PORT || 3000;
app.use(bodyParser.json());

// Function to broadcast changes
/*const broadcastChange = (event, data) => {
  io.emit(event, data);
  console.log(`Broadcasted event: ${event}`);
};*/
const broadcastChange = (event, data) => {
  const messageObject = {
    event: event,
    data: data,
  };

  // Emit the wrapped object. The client's onCustomEvent will receive this
  // object as args[0] and convert it to a string, which now contains "event" and "data".
  io.emit(event, messageObject);

  console.log(`Broadcasted event: ${event} with wrapped data.`);
};

// --- WebSocket Setup ---
io.on("connection", (socket) => {
  console.log("A client connected:", socket.id);
  socket.emit("status", { message: "Connected to Plant Sync Server" });
  socket.on("disconnect", () => {
    console.log("A client disconnected:", socket.id);
  });
});

// --- REST API Endpoints ---

app.get("/api/plants", async (req, res) => {
  try {
    const result = await query("SELECT * FROM plants ORDER BY created_at DESC");
    res.json(result.rows); // Returns all plants
  } catch (err) {
    console.error("GET /api/plants error:", err);
    res.status(500).send("Database error.");
  }
});

app.post("/api/plant", async (req, res) => {
  // Matches client: POST /plant
  // Client only sends data fields, server generates the ID
  const { name, type, location, lastwatered, carenotes } = req.body;
  const newId = uuidv4(); // Generate unique String ID
  try {
    const result = await query(
      "INSERT INTO plants (id, name, type, location, lastwatered, carenotes) VALUES ($1, $2, $3, $4, $5, $6) RETURNING *",
      [newId, name, type, location, lastwatered, carenotes]
    );
    const newPlant = result.rows[0];
    res.status(201).json(newPlant); // Returns the new plant, including the generated 'id'
    broadcastChange("plant:created", newPlant);
  } catch (err) {
    console.error("POST /api/plant error:", err);
    res.status(500).send("Creation failed.");
  }
});

app.put("/api/plant/:id", async (req, res) => {
  // Matches client: PUT /plant/{id}
  const { id } = req.params;
  const { name, type, location, lastwatered, carenotes } = req.body;
  try {
    const result = await query(
      "UPDATE plants SET name = $1, type = $2, location = $3, lastwatered = $4, carenotes = $5, updated_at = NOW() WHERE id = $6 RETURNING *",
      [name, type, location, lastwatered, carenotes, id]
    );

    if (result.rowCount === 0) return res.status(404).send("Plant not found.");

    const updatedPlant = result.rows[0];
    res.json(updatedPlant);
    broadcastChange("plant:updated", updatedPlant);
  } catch (err) {
    console.error("PUT /api/plant error:", err);
    res.status(500).send("Update failed.");
  }
});

app.delete("/api/plant/:id", async (req, res) => {
  const { id } = req.params;

  try {
    const selectResult = await query("SELECT * FROM plants WHERE id = $1", [
      id,
    ]);
    const deletedPlant = selectResult.rows[0];

    if (!deletedPlant) return res.status(404).send("Plant not found.");

    const deleteResult = await query("DELETE FROM plants WHERE id = $1", [id]);
    res.status(204).send();
    broadcastChange("plant:deleted", deletedPlant);
  } catch (err) {
    console.error("DELETE /api/plant error:", err);
    res.status(500).send("Deletion failed.");
  }
});

// Start the server after initializing the database
initDb()
  .then(() => {
    httpServer.listen(PORT, () => {
      console.log(`Server listening on port ${PORT}`);
      console.log(`WebSocket running at ws://localhost:${PORT}`);
    });
  })
  .catch((err) => {
    console.error("Failed to initialize database and start server:", err);
  });
