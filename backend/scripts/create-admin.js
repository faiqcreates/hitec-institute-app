// Creates the FIRST admin account. Run on the server: npm run create-admin
// Needs direct database access (DATABASE_URL), and refuses to run once an admin exists.
// After that, admins create accounts through POST /api/auth/register.
const readline = require('readline');
const { Writable } = require('stream');
const bcrypt = require('bcryptjs');
const { body, validationResult } = require('express-validator');
const pool = require('../config/db');

const MIN_PASSWORD_LENGTH = 12;

// Asks on the terminal without ever echoing passwords. Passwords are deliberately not
// accepted as command-line arguments, which would end up in shell history.
function createPrompter() {
  let muted = false;
  const output = new Writable({
    write(chunk, encoding, callback) {
      if (!muted) process.stdout.write(chunk, encoding);
      callback();
    },
  });
  const rl = readline.createInterface({
    input: process.stdin,
    output,
    terminal: Boolean(process.stdin.isTTY),
    historySize: 0,
  });
  const lines = rl[Symbol.asyncIterator]();

  return {
    async ask(label, { hidden = false } = {}) {
      process.stdout.write(label);
      muted = hidden;
      const { value, done } = await lines.next();
      muted = false;
      if (hidden) process.stdout.write('\n');
      if (done) throw new Error('Cancelled: no input received.');
      return value;
    },
    close: () => rl.close(),
  };
}

async function readAdminDetails() {
  const prompter = createPrompter();
  try {
    const fullName = (await prompter.ask('Full name: ')).trim();
    const email = (await prompter.ask('Email: ')).trim();

    // Same email rule as the login route, so the new account can actually log in.
    const req = { body: { fullName, email } };
    await body('fullName').notEmpty().withMessage('Full name is required.').run(req);
    await body('email').isEmail().withMessage('Email is not valid.').run(req);
    const errors = validationResult(req);
    if (!errors.isEmpty()) throw new Error(errors.array()[0].msg);

    const password = await prompter.ask(
      `Password (min ${MIN_PASSWORD_LENGTH} characters, not shown): `,
      { hidden: true }
    );
    if (password.length < MIN_PASSWORD_LENGTH) {
      throw new Error(`Password must be at least ${MIN_PASSWORD_LENGTH} characters.`);
    }
    const confirmation = await prompter.ask('Confirm password: ', { hidden: true });
    if (password !== confirmation) throw new Error('Passwords do not match.');

    return { fullName, email, password };
  } finally {
    prompter.close();
  }
}

async function adminExists(db) {
  const result = await db.query("SELECT 1 FROM users WHERE role = 'admin' LIMIT 1");
  return result.rows.length > 0;
}

const ADMIN_EXISTS_MESSAGE =
  'An admin account already exists. Log in as an admin and use POST /api/auth/register instead.';

async function insertFirstAdmin({ fullName, email, password }) {
  const passwordHash = await bcrypt.hash(password, 10);
  const client = await pool.connect();
  try {
    await client.query('BEGIN');
    // Blocks other writes to users, so two simultaneous runs can't both create an admin.
    await client.query('LOCK TABLE users IN SHARE ROW EXCLUSIVE MODE');
    if (await adminExists(client)) throw new Error(ADMIN_EXISTS_MESSAGE);
    await client.query(
      `INSERT INTO users (full_name, email, password_hash, role)
       VALUES ($1, $2, $3, 'admin')`,
      [fullName, email, passwordHash]
    );
    await client.query('COMMIT');
  } catch (err) {
    await client.query('ROLLBACK').catch(() => {});
    if (err.code === '23505') throw new Error('That email is already registered.');
    throw err;
  } finally {
    client.release();
  }
}

async function main() {
  if (await adminExists(pool)) throw new Error(ADMIN_EXISTS_MESSAGE);
  const details = await readAdminDetails();
  await insertFirstAdmin(details);
  console.log(`Admin account created for ${details.email}.`);
}

main()
  .catch((err) => {
    console.error(`Could not create admin: ${err.message || err.code || err}`);
    process.exitCode = 1;
  })
  .finally(() => pool.end());
