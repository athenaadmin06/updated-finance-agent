module.exports = {
  db: { password: process.env.DB_PASSWORD },
  aws: {
    accessKeyId: process.env.AWS_ACCESS_KEY_ID,
    secretAccessKey: process.env.AWS_SECRET_ACCESS_KEY,
  },
  smtpPassword: 'changeme',
};
