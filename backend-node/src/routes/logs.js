const express = require('express');
const router = express.Router();
const LearningLog = require('../models/LearningLog');

// Get all logs (with optional userId filter)
router.get('/', async (req, res) => {
  const filter = req.query.userId ? { userId: Number(req.query.userId) } : {};
  const logs = await LearningLog.find(filter).sort({ timestamp: -1 }).limit(50);
  res.json(logs);
});

// Create a log entry
router.post('/', async (req, res) => {
  try {
    const log = await LearningLog.create(req.body);
    res.status(201).json(log);
  } catch (err) {
    res.status(400).json({ error: err.message });
  }
});

// Get logs for a specific user and course
router.get('/user/:userId/course/:courseId', async (req, res) => {
  const logs = await LearningLog.find({
    userId: Number(req.params.userId),
    courseId: Number(req.params.courseId)
  }).sort({ timestamp: -1 });
  res.json(logs);
});

module.exports = router;