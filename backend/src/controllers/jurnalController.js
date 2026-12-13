const db = require('../db');
const { todayWIB, adminReadOnly } = require('../utils/helpers');

async function getAll(req, res) {
    try {
        const { tanaman_id, search, kondisi } = req.query;
        const { userId, role } = req.user;

        let query = `
            SELECT j.*, t.nama AS tanaman_nama, t.user_id
            FROM jurnal_pertumbuhan j
            JOIN tanaman t ON j.tanaman_id = t.id
            WHERE 1=1
        `;
        let params = [];
        let paramIndex = 1;

        if (role !== 'admin') {
            query += ` AND t.user_id = $${paramIndex++}`;
            params.push(userId);
        }

        if (tanaman_id) {
            query += ` AND j.tanaman_id = $${paramIndex++}`;
            params.push(tanaman_id);
        }

        if (kondisi) {
            query += ` AND j.kondisi = $${paramIndex++}`;
            params.push(kondisi);
        }

        if (search) {
            query += ` AND j.catatan ILIKE $${paramIndex++}`;
            params.push(`%${search}%`);
        }

        query += ' ORDER BY j.tanggal DESC, j.created_at DESC';

        const result = await db.query(query, params);
        return res.status(200).json({
            success: true,
            message: 'Daftar jurnal pertumbuhan berhasil diambil',
            data: result.rows
        });
    } catch (err) {
        console.error('Get jurnal error:', err);
        return res.status(500).json({ success: false, message: 'Internal server error', data: null });
    }
}

module.exports = {
    getAll
};
