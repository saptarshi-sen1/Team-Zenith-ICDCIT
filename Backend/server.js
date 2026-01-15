const express = require('express');
const cors = require('cors');
const bodyParser = require('body-parser');
const sqlite3 = require('sqlite3').verbose();
const path = require('path');

const app = express();
const PORT = 3000;

app.use(cors());
app.use(bodyParser.json());

// Database Setup
const dbPath = path.resolve(__dirname, 'potholes.db');
const db = new sqlite3.Database(dbPath, (err) => {
    if (err) {
        console.error('Error opening database', err);
    } else {
        console.log('Connected to SQLite database.');
        createTables();
    }
});

function createTables() {
    db.run(`CREATE TABLE IF NOT EXISTS reports (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        type TEXT,
        severity TEXT,
        latitude REAL,
        longitude REAL,
        description TEXT,
        imageUrl TEXT,
        timestamp INTEGER,
        status TEXT DEFAULT 'Pending'
    )`);
}

// Routes
app.get('/', (req, res) => {
    res.send('Pothole Detector Backend Running');
});

// GET all reports
app.get('/api/reports', (req, res) => {
    db.all("SELECT * FROM reports ORDER BY timestamp DESC", [], (err, rows) => {
        if (err) {
            res.status(500).json({ error: err.message });
            return;
        }
        res.json(rows);
    });
});

// POST new report
app.post('/api/reports', (req, res) => {
    const { type, severity, latitude, longitude, description, imageUrl, timestamp } = req.body;
    const sql = `INSERT INTO reports (type, severity, latitude, longitude, description, imageUrl, timestamp) VALUES (?, ?, ?, ?, ?, ?, ?)`;
    const params = [type, severity, latitude, longitude, description, imageUrl, timestamp || Date.now()];
    
    db.run(sql, params, function (err) {
        if (err) {
            res.status(400).json({ error: err.message });
            return;
        }
        res.json({
            message: "Report added",
            id: this.lastID
        });
    });
});

// UPDATE report status
app.patch('/api/reports/:id/status', (req, res) => {
    const { status } = req.body;
    const { id } = req.params;
    
    db.run(`UPDATE reports SET status = ? WHERE id = ?`, [status, id], function(err) {
        if (err) {
             res.status(400).json({ error: err.message });
             return;
        }
        res.json({ message: "Status updated", changes: this.changes });
    });
});

app.listen(PORT, () => {
    console.log(`Server is running on port ${PORT}`);
});
