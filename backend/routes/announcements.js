const express = require('express');
const pool = require('../config/db');
const authenticate = require('../middleware/auth');
const requireRole = require('../middleware/role');

const router = express.Router();

// GET /api/announcements - visible to everyone, filtered by role targeting
router.get('/', authenticate, async (req, res) => {
  try {
    const result = await pool.query(
      `SELECT a.*, u.full_name AS posted_by_name
       FROM announcements a
       JOIN users u ON a.posted_by = u.id
       WHERE a.target_role IS NULL OR a.target_role = $1
       ORDER BY a.created_at DESC`,
      [req.user.role]
    );
    res.json(result.rows);
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Failed to fetch announcements' });
  }
});

// POST /api/announcements - only teacher/admin can post
router.post('/', authenticate, requireRole('teacher', 'admin'), async (req, res) => {
  const { title, body, targetRole } = req.body;
  if (!title || !body) return res.status(400).json({ error: 'Title and body are required' });

  try {
    const result = await pool.query(
      `INSERT INTO announcements (title, body, posted_by, target_role)
       VALUES ($1, $2, $3, $4) RETURNING *`,
      [title, body, req.user.id, targetRole || null]
    );
    res.status(201).json(result.rows[0]);
  } catch (err) {
    console.error(err);
    res.status(500).json({ error: 'Failed to create announcement' });
  }
});

module.exports = router;
