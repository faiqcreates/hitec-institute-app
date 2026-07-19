const express = require('express');
const pool = require('../config/db');
const authenticate = require('../middleware/auth');
const requireRole = require('../middleware/role');

const router = express.Router();

// GET /api/attendance/student/:studentId - student views own attendance; teacher/admin can view any
router.get('/student/:studentId', authenticate, async (req, res) => {
  const { studentId } = req.params;

  if (req.user.role === 'student' && req.user.id !== parseInt(studentId, 10)) {
    return res.status(403).json({ error: 'Cannot view another student\'s attendance' });
  }

  try {
    const result = await pool.query(
      `SELECT a.*, c.class_name FROM attendance a
       JOIN classes c ON a.class_id = c.id
       WHERE a.student_id = $1 ORDER BY a.date DESC`,
      [studentId]
    );
    res.json(result.rows);
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Failed to fetch attendance' });
  }
});

// POST /api/attendance - teacher marks attendance (single or bulk via array)
router.post('/', authenticate, requireRole('teacher', 'admin'), async (req, res) => {
  const { records } = req.body; // [{ studentId, classId, date, status }, ...]
  if (!Array.isArray(records) || records.length === 0) {
    return res.status(400).json({ error: 'records array is required' });
  }

  const client = await pool.connect();
  try {
    await client.query('BEGIN');
    const inserted = [];
    for (const r of records) {
      const result = await client.query(
        `INSERT INTO attendance (student_id, class_id, date, status, marked_by)
         VALUES ($1, $2, $3, $4, $5)
         ON CONFLICT (student_id, class_id, date)
         DO UPDATE SET status = EXCLUDED.status, marked_by = EXCLUDED.marked_by
         RETURNING *`,
        [r.studentId, r.classId, r.date, r.status, req.user.id]
      );
      inserted.push(result.rows[0]);
    }
    await client.query('COMMIT');
    res.status(201).json(inserted);
  } catch (err) {
    await client.query('ROLLBACK');
    console.error(err);
    res.status(500).json({ error: 'Failed to mark attendance' });
  } finally {
    client.release();
  }
});

module.exports = router;
