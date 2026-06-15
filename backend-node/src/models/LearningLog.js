const mongoose = require('mongoose');

const LearningLogSchema = new mongoose.Schema({
  userId: { type: Number, required: true },
  courseId: { type: Number, required: true },
  action: { type: String, enum: ['STARTED', 'MODULE_COMPLETED', 'QUIZ_TAKEN', 'VIDEO_WATCHED', 'COMPLETED'], required: true },
  moduleNumber: { type: Number },
  description: { type: String },
  score: { type: Number },
  timestamp: { type: Date, default: Date.now }
});

module.exports = mongoose.model('LearningLog', LearningLogSchema);