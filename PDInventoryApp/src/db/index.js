const { Pool } = require('pg');
const config = require('../config/env');

const pool = new Pool({
    host: config.db.host,
    port: Number(config.db.port),
    user: config.db.user,
    password: config.db.password,
    database: config.db.name
});

module.exports = pool;