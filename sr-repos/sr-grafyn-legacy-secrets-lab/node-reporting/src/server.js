const express = require('express');
const config = require('./config');
const reports = require('./routes/reports');

const app = express();
app.use('/reports', reports);
app.listen(config.port, () => console.log(`reporting listening on ${config.port}`));
