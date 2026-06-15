const OpenAI = require('openai');
const ProgressEmbedding = require('../models/ProgressEmbedding');

const openai = new OpenAI({ apiKey: process.env.OPENAI_API_KEY });

// Generate embedding for a text query
async function generateEmbedding(text) {
  const response = await openai.embeddings.create({
    model: 'text-embedding-ada-002',
    input: text
  });
  return response.data[0].embedding;
}

// Cosine similarity between two vectors
function cosineSimilarity(a, b) {
  const dot = a.reduce((sum, ai, i) => sum + ai * b[i], 0);
  const magA = Math.sqrt(a.reduce((sum, ai) => sum + ai * ai, 0));
  const magB = Math.sqrt(b.reduce((sum, bi) => sum + bi * bi, 0));
  return dot / (magA * magB);
}

// Search embeddings by natural language query
async function semanticSearch(query, userId = null) {
  const queryEmbedding = await generateEmbedding(query);
  const filter = userId ? { userId } : {};
  const embeddings = await ProgressEmbedding.find(filter);

  const results = embeddings.map(doc => ({
    ...doc.toObject(),
    similarity: cosineSimilarity(queryEmbedding, doc.embedding)
  }));

  return results
    .sort((a, b) => b.similarity - a.similarity)
    .slice(0, 5)
    .map(({ embedding, ...rest }) => rest); // exclude raw embedding from response
}

// Store an embedding for a progress entry
async function storeEmbedding(data) {
  const text = `Course: ${data.courseTitle}. Status: ${data.status}. Score: ${data.score}. Summary: ${data.summary}`;
  const embedding = await generateEmbedding(text);
  return ProgressEmbedding.create({ ...data, embedding });
}

module.exports = { semanticSearch, storeEmbedding };