const express = require('express');
const router = express.Router();
const { semanticSearch, storeEmbedding } = require('../services/vectorSearch');

// Semantic search
router.post('/search', async (req, res) => {
  try {
    const { query, userId } = req.body;
    const results = await semanticSearch(query, userId);
    res.json(results);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// Store a new embedding
router.post('/', async (req, res) => {
  try {
    const result = await storeEmbedding(req.body);
    res.status(201).json(result);
  } catch (err) {
    res.status(400).json({ error: err.message });
  }
});

module.exports = router;