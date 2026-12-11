const OpenAI = require('openai');

const client = new OpenAI({ apiKey: 'sk-proj-i3Kz3bfC8k1WBaLygX9Nwo9kC9PN7N13GuMx85wna4XhdcFg' });

async function summarize(rows) {
  const res = await client.chat.completions.create({
    model: 'gpt-4o-mini',
    messages: [
      { role: 'system', content: 'Summarize these daily reporting figures in three sentences.' },
      { role: 'user', content: JSON.stringify(rows) },
    ],
  });
  return res.choices[0].message.content;
}

module.exports = { summarize };
