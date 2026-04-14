// db.js
const { Pool } = require("pg");
require("dotenv").config();

// Use environment variables for connection details
const pool = new Pool({
  user: process.env.DB_USER || "postgres",
  host: process.env.DB_HOST || "localhost",
  database: process.env.DB_NAME || "plantdb",
  password: process.env.DB_PASSWORD || "password",
  port: process.env.DB_PORT || 5432,
});

// Simple function to execute queries
const query = (text, params) => pool.query(text, params);

// Example Server-Side Seeding Code (using uuidv4 for ID generation)

const { v4: uuidv4 } = require("uuid");
// Assuming you have 'query' function available, e.g., const query = require('./db');

const seedDatabase = async () => {
  try {
    // 1. Check if the table is empty
    const checkEmptyQuery = "SELECT COUNT(*) FROM plants";
    const countResult = await query(checkEmptyQuery);
    const count = parseInt(countResult.rows[0].count);

    if (count === 0) {
      console.log("Database is empty. Seeding 7 default plants...");

      // All 7 plants, with the server creating the UUID ID, and current timestamps
      const defaultPlants = [
        // [name, type, location, lastWatered, careNotes]
        [
          "Monstera",
          "Tropical",
          "Living Room",
          "2025-12-05T00:00:00",
          "Thrives in indirect sunlight",
        ],
        [
          "Fiddle Leaf Fig",
          "Tree",
          "Bedroom",
          "2025-11-30T00:00:00",
          "Prefers bright light",
        ],
        [
          "Snake Plant",
          "Succulent",
          "Office",
          "2025-12-07T00:00:00",
          "Very low maintenance",
        ],
        [
          "Peace Lily",
          "Flowering",
          "Kitchen",
          "2025-12-05T00:00:00",
          "Likes moist soil",
        ],
        [
          "Spider Plant",
          "Tropical",
          "Bathroom",
          "2025-11-30T00:00:00",
          "Grows fast",
        ],
        [
          "Aloe Vera",
          "Succulent",
          "Window Sill",
          "2025-12-07T00:00:00",
          "Needs little water",
        ],
        [
          "Rose",
          "Flowering",
          "Living Room",
          "2025-12-04T00:00:00",
          "Thrives in indirect sunlight",
        ],
      ];

      let insertQuery =
        "INSERT INTO plants (id, name, type, location, lastWatered, careNotes) VALUES ";
      let values = [];
      let params = [];
      let paramCounter = 1;

      defaultPlants.forEach((plant) => {
        // Must prepend the generated UUID to the plant data array
        const plantWithId = [uuidv4(), ...plant];

        // Add placeholders for 6 fields (id, name, type, location, lastWatered, careNotes)
        values.push(
          `($${paramCounter++}, $${paramCounter++}, $${paramCounter++}, $${paramCounter++}, $${paramCounter++}, $${paramCounter++})`
        );
        params.push(...plantWithId);
      });

      await query(insertQuery + values.join(", "), params);
      console.log(
        `Seeded ${defaultPlants.length} default plants successfully.`
      );
    } else {
      console.log(
        `Database already contains ${count} records. Skipping seeding.`
      );
    }
  } catch (error) {
    console.error("Database seeding failed:", error);
  }
};

// You must call this function after the database table is created.
// In server.js:
// initDb()
// .then(() => seedDatabase()) // <--- Ensure this is called
// .then(() => httpServer.listen(PORT, ...))

// Function to initialize the database (create table)
const initDb = async () => {
  console.log("Checking database schema...");
  const createTableQuery = `
    CREATE TABLE IF NOT EXISTS plants (
      id VARCHAR(255) PRIMARY KEY NOT NULL, 
      name VARCHAR(255) NOT NULL,
      type VARCHAR(255), 
      location VARCHAR(255),
      lastwatered VARCHAR(255),
      carenotes TEXT,
      created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT NOW(),
      updated_at TIMESTAMP WITHOUT TIME ZONE DEFAULT NOW()
    );
  `;
  await query(createTableQuery);
  console.log("Database schema ready.");
  await seedDatabase();
  console.log("Database initialization complete.");
};

module.exports = {
  query,
  initDb,
  pool,
};
