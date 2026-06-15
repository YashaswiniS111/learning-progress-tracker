const express = require('express');
const router = express.Router();
const ActivityHistory = require('../models/ActivityHistory');

// Get activity history for a user
router.get('/user/:userId', async (req, res) => {
  const history = await ActivityHistory.find({ userId: Number(req.params.userId) })
    .sort({ date: -1 }).limit(30);
  res.json(history);
});

// Log daily activity
router.post('/', async (req, res) => {
  try {
    const act = await ActivityHistory.create(req.body);
    res.status(201).json(act);
  } catch (err) {
    res.status(400).json({ error: err.message });
  }
});

module.exports = router;