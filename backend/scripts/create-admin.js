// Creates an admin account directly in the database.
// Usage: npm run create-admin -- "Full Name" email password
const bcrypt = require('bcryptjs');
const pool = require('../config/db');

async function main() {
  const [fullName, email, password] = process.argv.slice(2);
  if (!fullName || !email || !password || password.length < 8) {
    console.error('Usage: npm run create-admin -- "Full Name" email password (8+ characters)');
    process.exitCode = 1;
    return;
  }

  const passwordHash = await bcrypt.hash(password, 10);
  await pool.query(
    `INSERT INTO users (full_name, email, password_hash, role)
     VALUES ($1, $2, $3, 'admin')`,
    [fullName, email, passwordHash]
  );
  console.log(`Admin created: ${email}`);
}

main()
  .catch((err) => {
    console.error(err.message);
    process.exitCode = 1;
  })
  .finally(() => pool.end());
