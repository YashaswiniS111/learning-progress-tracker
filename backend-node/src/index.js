require('dotenv').config();
const express = require('express');
const cors = require('cors');
const connectDB = require('./config/db');

const app = express();
connectDB();

app.use(cors());
app.use(express.json());

app.use('/api/logs', require('./routes/logs'));
app.use('/api/embeddings', require('./routes/embeddings'));
app.use('/api/activity', require('./routes/activity'));

app.get('/health', (req, res) => res.json({ status: 'Node.js service running' }));

const PORT = process.env.PORT || 5000;
app.listen(PORT, () => console.log(`🚀 Node.js service on port ${PORT}`));