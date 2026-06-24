const express = require('express');
const app = express();
const itemsRouter = require('./routes/items.routes');

app.use(express.json());

app.get("/status",(req, res) => {
    res.send({status:"ok"});
});

app.use('/items', itemsRouter);

module.exports = app;