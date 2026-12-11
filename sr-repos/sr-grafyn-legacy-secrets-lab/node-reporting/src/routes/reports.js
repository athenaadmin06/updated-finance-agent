const express = require('express');
const pool = require('../db');
const { summarize } = require('../services/summarizer');

const router = express.Router();
router.get('/daily', async (_req, res) => {
  const [rows] = await pool.query('SELECT * FROM daily_summary ORDER BY day DESC LIMIT 30');
  res.json(rows);
});
router.get('/daily/summary', async (_req, res) => {
  const [rows] = await pool.query('SELECT * FROM daily_summary ORDER BY day DESC LIMIT 7');
  res.json({ summary: await summarize(rows) });
});
module.exports = router;
