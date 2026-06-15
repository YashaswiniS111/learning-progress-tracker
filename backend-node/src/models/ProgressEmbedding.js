const mongoose = require('mongoose');

const ProgressEmbeddingSchema = new mongoose.Schema({
  userId: { type: Number, required: true },
  courseId: { type: Number, required: true },
  courseTitle: { type: String },
  summary: { type: String },
  embedding: { type: [Number], required: true },
  status: { type: String },
  score: { type: Number },
  createdAt: { type: Date, default: Date.now }
});

module.exports = mongoose.model('ProgressEmbedding', ProgressEmbeddingSchema);