require('dotenv').config();
const config = require('./config/env');
const app = require('./app');
const pool = require('./db');

const port = config.port;

async function init() {
    try {
        const checkDb = await pool.query('SELECT NOW()');
        console.log('Database connected:', checkDb.rows[0]);

        const server = app.listen(port);

        server.on('listening', () => {
            console.log('Server listening on:', server.address());
        });

        server.on('close', () => {
            console.log('Server closed');
        });

        server.on('error', (err) => {
            console.error('Server error:', err);
        });
    } catch (err) {
        console.error('Failed to start server:', err);
        process.exit(1);
    }
}

init();