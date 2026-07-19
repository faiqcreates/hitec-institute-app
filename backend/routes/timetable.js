const express = require('express');
const pool = require('../config/db');
const authenticate = require('../middleware/auth');
const requireRole = require('../middleware/role');

const router = express.Router();

// GET /api/timetable/class/:classId
router.get('/class/:classId', authenticate, async (req, res) => {
  try {
    const result = await pool.query(
      `SELECT * FROM timetable WHERE class_id = $1
       ORDER BY
         CASE day_of_week
           WHEN 'Monday' THEN 1 WHEN 'Tuesday' THEN 2 WHEN 'Wednesday' THEN 3
           WHEN 'Thursday' THEN 4 WHEN 'Friday' THEN 5 WHEN 'Saturday' THEN 6
         END, start_time`,
      [req.params.classId]
    );
    res.json(result.rows);
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Failed to fetch timetable' });
  }
});

// POST /api/timetable - admin/teacher only
router.post('/', authenticate, requireRole('admin', 'teacher'), async (req, res) => {
  const { classId, subject, dayOfWeek, startTime, endTime, room } = req.body;
  try {
    const result = await pool.query(
      `INSERT INTO timetable (class_id, subject, day_of_week, start_time, end_time, room)
       VALUES ($1, $2, $3, $4, $5, $6) RETURNING *`,
      [classId, subject, dayOfWeek, startTime, endTime, room]
    );
    res.status(201).json(result.rows[0]);
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Failed to create timetable entry' });
  }
});

module.exports = router;
