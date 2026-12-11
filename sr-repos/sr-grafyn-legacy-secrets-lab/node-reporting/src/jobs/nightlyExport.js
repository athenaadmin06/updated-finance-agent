const { S3Client, PutObjectCommand } = require('@aws-sdk/client-s3');
const pool = require('../db');
const { aws } = require('../config');

const s3 = new S3Client({
  region: aws.region,
  credentials: { accessKeyId: aws.accessKeyId, secretAccessKey: aws.secretAccessKey },
});

async function run() {
  const [rows] = await pool.query('SELECT * FROM daily_summary WHERE day = CURDATE() - INTERVAL 1 DAY');
  await s3.send(new PutObjectCommand({
    Bucket: aws.exportBucket,
    Key: `exports/${Date.now()}.json`,
    Body: JSON.stringify(rows),
  }));
}
module.exports = { run };
