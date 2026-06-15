const mongoose = require('mongoose');

const ActivityHistorySchema = new mongoose.Schema({
  userId: { type: Number, required: true },
  date: { type: String, required: true },
  minutesSpent: { type: Number, default: 0 },
  modulesCompleted: { type: Number, default: 0 },
  coursesAccessed: [{ type: Number }]
});

module.exports = mongoose.model('ActivityHistory', ActivityHistorySchema);