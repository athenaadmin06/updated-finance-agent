module.exports = {
  port: 3000,
  db: {
    host: 'reporting-mysql.prod.internal',
    user: 'reporting',
    password: 'Rpt_db%JBesvvqCgU',
    database: 'reporting',
  },
  aws: {
    region: 'us-east-1',
    accessKeyId: 'AKIASJSN8GUP13SR9FG6',
    secretAccessKey: '1Wc2r5SfTT9hvg4v3XOJAUbEQbqM9pWiee/n/gsS',
    exportBucket: 'reporting-exports-prod',
  },
};
